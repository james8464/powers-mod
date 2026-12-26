package com.powers.config;

import com.powers.spell.HeavenfallTerrainFixture;
import com.powers.thermal.ThermalWorldService;
import com.powers.thermal.ThermalInfluence;
import com.powers.protection.PowerProtection;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionDecision;
import com.powers.protection.ProtectionAction;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.Map;

/** Live-level proof for deterministic scoped policy resolution and denial precedence. */
public final class PowerPolicyGameTests {
	@GameTest(maxTicks = 20)
	public void liveDimensionPolicyOverridesWorldWithoutBypassingDenials(GameTestHelper helper) {
		String world = helper.getLevel().getServer().getWorldData().getLevelName();
		String dimension = helper.getLevel().dimension().identifier().toString();
		PowerPolicyPatch worldPatch = patch(false, false);
		PowerPolicyPatch dimensionPatch = patch(true, null);
		PowersConfig config = PowersConfig.defaults().withPolicyOverrides(
				new PowerPolicyOverrides(Map.of(world, worldPatch),
						Map.of(dimension, dimensionPatch)));

		ResolvedPowerPolicy policy = ResolvedPowerPolicy.resolve(config, helper.getLevel());
		helper.assertTrue(policy.allowTerrainDamage(),
				"The live dimension did not override its matching world policy");
		helper.assertTrue(!policy.requireLocatorConsent(),
				"A field absent from the dimension patch did not fall back to its world policy");
		helper.assertTrue(policy.source(ResolvedPowerPolicy.Field.ALLOW_TERRAIN_DAMAGE).scope()
				== ResolvedPowerPolicy.Scope.DIMENSION,
				"The live resolved source did not identify the dimension override");
		helper.assertTrue(PowerProtection.blockDecision(policy, true, false, true)
				== ProtectionDecision.DENY_SAFE_ZONE,
				"A scoped allow bypassed the absolute safe-zone denial");
		helper.assertTrue(PowerProtection.blockDecision(policy, false, false, false)
				== ProtectionDecision.DENY_ADAPTER,
				"A scoped allow bypassed the external protection denial");
		helper.succeed();
	}

	@GameTest(maxTicks = 20)
	@SuppressWarnings("removal")
	public void runtimeConfigDiagnosticsAndObserveAdapterRemainAuthoritative(GameTestHelper helper) {
		String world = helper.getLevel().getServer().getWorldData().getLevelName();
		String dimension = helper.getLevel().dimension().identifier().toString();
		BlockPos adapterTargetPosition = helper.absolutePos(new BlockPos(2, 2, 2));
		BlockPos safeTargetPosition = helper.absolutePos(new BlockPos(6, 2, 2));
		var caster = helper.makeMockServerPlayerInLevel();
		var adapterTarget = EntityTypes.ZOMBIE.create(helper.getLevel(), EntitySpawnReason.TRIGGERED);
		var safeTarget = EntityTypes.ZOMBIE.create(helper.getLevel(), EntitySpawnReason.TRIGGERED);
		helper.assertTrue(adapterTarget != null && safeTarget != null, "Test targets could not spawn");
		adapterTarget.setPos(Vec3.atCenterOf(adapterTargetPosition));
		safeTarget.setPos(Vec3.atCenterOf(safeTargetPosition));
		helper.getLevel().addFreshEntity(adapterTarget);
		helper.getLevel().addFreshEntity(safeTarget);
		String config = """
				{
				  "schemaVersion": 4,
				  "safeZones": [{"dimension":"%s","x":%d,"y":%d,"z":%d,"radius":3}],
				  "policyOverrides": {
				    "worlds": {"%s":{"allowTerrainDamage":false}},
				    "dimensions": {"%s":{"allowTerrainDamage":true}}
				  }
				}
				""".formatted(dimension, safeTargetPosition.getX(), safeTargetPosition.getY(),
				safeTargetPosition.getZ(), world, dimension);
		AutoCloseable installed = PowersConfigLoader.installForGameTest(config);
		boolean registered = PowerProtectionAdapters.register("net007_observe_fixture", 2_000,
				query -> query.action() != ProtectionAction.OBSERVE
						|| !adapterTarget.getUUID().equals(query.target()));
		try {
			helper.assertTrue(registered, "The live OBSERVE adapter fixture did not register");
			ResolvedPowerPolicy runtime = ResolvedPowerPolicy.resolve(helper.getLevel());
			helper.assertTrue(runtime.allowTerrainDamage(),
					"The runtime resolver did not apply the loaded dimension override");
			helper.assertTrue(!PowerProtection.mayLocate(caster, adapterTarget),
					"A named mob bypassed the registered OBSERVE adapter");
			PowerProtectionAdapters.unregister("net007_observe_fixture");
			helper.assertTrue(!PowerProtection.mayLocate(caster, safeTarget),
					"A named mob bypassed its configured safe zone");
			String diagnostic = String.join("\n", PowerPolicyDiagnostics.lines(helper.getLevel().getServer()));
			helper.assertTrue(diagnostic.contains("terrainDamage=true@dimension:" + dimension),
					"The runtime diagnostic omitted the effective dimension source");
			helper.succeed();
		} finally {
			PowerProtectionAdapters.unregister("net007_observe_fixture");
			try {
				installed.close();
			} catch (Exception failure) {
				throw new IllegalStateException("Could not restore the GameTest config", failure);
			}
		}
	}

	@GameTest(maxTicks = 20)
	@SuppressWarnings("removal")
	public void heavenfallHonorsBothTerrainSwitchesAndClaims(GameTestHelper helper) {
		var level = helper.getLevel();
		var roof = helper.absolutePos(new BlockPos(2, 4, 2));
		var owner = helper.makeMockServerPlayerInLevel();
		var source = roof.atY(level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE,
				roof.getX(), roof.getZ()) + 2);
		for (boolean global : new boolean[]{false, true}) {
			for (boolean ritual : new boolean[]{false, true}) {
				String config = """
						{"schemaVersion":4,"allowTerrainDamage":%s,"celestialRuinTerrainDamage":%s}
						""".formatted(global, ritual);
				AutoCloseable installed = PowersConfigLoader.installForGameTest(config);
				try {
					// Restrict the real spiral search to one column, outside any test enclosure.
					level.setBlockAndUpdate(source, Blocks.SMOOTH_SANDSTONE.defaultBlockState());
					var allow = new java.util.concurrent.atomic.AtomicBoolean();
					helper.assertTrue(PowerProtectionAdapters.register("heavenfall_charge", 2_000,
							q -> q.action() != ProtectionAction.TERRAIN || allow.get() && source.equals(q.position())),
							"Missing charge claim fixture");
					try {
						HeavenfallTerrainFixture.lift(owner, source, 100);
						helper.assertTrue(level.getBlockState(source).is(Blocks.SMOOTH_SANDSTONE), "Charge breached claim");
						allow.set(true);
						HeavenfallTerrainFixture.lift(owner, source, 101);
						helper.assertTrue(level.getBlockState(source).is(Blocks.SMOOTH_SANDSTONE), "Charge modified terrain before lock");
						HeavenfallTerrainFixture.lift(owner, source, 100);
						helper.assertTrue(level.getBlockState(source).isAir() == (global && ritual), "Charge terrain policy mismatch");
						level.setBlockAndUpdate(source, Blocks.CHEST.defaultBlockState());
						HeavenfallTerrainFixture.lift(owner, source, 100);
						helper.assertTrue(level.getBlockState(source).is(Blocks.CHEST), "Charge stole a block entity");
					} finally {
						PowerProtectionAdapters.unregister("heavenfall_charge");
						level.setBlockAndUpdate(source, Blocks.AIR.defaultBlockState());
					}
					for (int i = 0; i < 4; i++) level.setBlockAndUpdate(roof.below(i), Blocks.BRICKS.defaultBlockState());
					boolean registered = PowerProtectionAdapters.register("heavenfall_claim", 2_000,
							query -> query.action() != ProtectionAction.TERRAIN || !roof.equals(query.position()));
					helper.assertTrue(registered, "Missing Heavenfall claim fixture");
					try {
						HeavenfallTerrainFixture.strike(level, roof);
						helper.assertTrue(level.getBlockState(roof).is(Blocks.BRICKS), "Claimed roof was removed");
					} finally {
						PowerProtectionAdapters.unregister("heavenfall_claim");
					}
					for (int i = 0; i < 4; i++) level.setBlockAndUpdate(roof.below(i), Blocks.BRICKS.defaultBlockState());
					boolean burn = HeavenfallTerrainFixture.bowl(level, roof.below(3));
					if (global && ritual) {
						helper.assertTrue(level.getBlockState(roof).isAir(), "Core failed to open");
						helper.assertTrue(!level.getBlockState(roof.below(3)).is(Blocks.BRICKS)
								&& !level.getBlockState(roof.below(3)).isAir(), "Missing scorched floor");
						helper.assertTrue(level.getBlockState(roof.below(2)).is(Blocks.SOUL_FIRE) == burn,
								"Fire disagrees with the impact seam");
						var foundation = roof.below(3);
						level.setBlockAndUpdate(foundation, Blocks.BEDROCK.defaultBlockState());
						level.setBlockAndUpdate(foundation.above(), Blocks.BRICKS.defaultBlockState());
						HeavenfallTerrainFixture.bowl(level, foundation);
						helper.assertTrue(level.getBlockState(foundation).is(Blocks.BEDROCK)
								&& !level.getBlockState(foundation.above()).isAir()
								&& !level.getBlockState(foundation.above()).is(Blocks.BRICKS),
								"The crater should fuse its lowest replaceable layer and keep bedrock");
					} else {
						helper.assertTrue(level.getBlockState(roof.below(3)).is(Blocks.BRICKS),
								"Disabled terrain changed the floor");
					}
					for (int i = 0; i < 4; i++) level.setBlockAndUpdate(roof.below(i), Blocks.BRICKS.defaultBlockState());
					HeavenfallTerrainFixture.strike(level, roof);
					if (global && ritual) {
						helper.assertTrue(level.getBlockState(roof).isAir(), "Positive control failed to excavate");
					} else {
						for (int i = 0; i < 4; i++) {
							helper.assertTrue(level.getBlockState(roof.below(i)).is(Blocks.BRICKS),
									"Disabled terrain damage changed a protected build");
						}
					}
				} finally {
					try {
						installed.close();
					} catch (Exception failure) {
						throw new IllegalStateException("Could not restore the GameTest config", failure);
					}
				}
			}
		}
		helper.succeed();
	}

	@GameTest
	@SuppressWarnings("removal")
	public void heatFusesExposedSedimentWithoutIgnitionOrClaimBypass(GameTestHelper helper) {
		var level = helper.getLevel();
		var pos = helper.absolutePos(new BlockPos(2, 2, 2));
		var caster = helper.makeMockServerPlayerInLevel();
		var allow = new java.util.concurrent.atomic.AtomicBoolean();
		helper.assertTrue(PowerProtectionAdapters.register("heat_fixture", 2_000,
				q -> q.action() != ProtectionAction.TERRAIN || allow.get() && pos.equals(q.position())),
				"Could not install claim");
		try {
			level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
			level.setBlockAndUpdate(pos.above(), Blocks.AIR.defaultBlockState());
			for (var original : java.util.List.of(Blocks.SAND, Blocks.RED_SAND, Blocks.CLAY)) {
				var product = original == Blocks.CLAY ? Blocks.TERRACOTTA : Blocks.GLASS;
				for (var cause : new ThermalInfluence[]{ThermalInfluence.FIREBALL, ThermalInfluence.INFERNO}) {
					level.setBlockAndUpdate(pos, original.defaultBlockState());
					allow.set(false);
					helper.assertFalse(ThermalWorldService.applySurface(caster, level, pos.above(), cause), "Claim bypass");
					HeavenfallTerrainFixture.bowl(level, pos);
					helper.assertTrue(level.getBlockState(pos).is(original), "Claimed sediment changed");
					allow.set(true);
					helper.assertTrue(ThermalWorldService.applySurface(caster, level, pos.above(), cause), "Heat ignored sediment");
					helper.assertTrue(level.getBlockState(pos).is(product), "Wrong product");
				}
				level.setBlockAndUpdate(pos, original.defaultBlockState());
				HeavenfallTerrainFixture.bowl(level, pos);
				helper.assertTrue(level.getBlockState(pos).is(product) && level.getBlockState(pos.above()).isAir(),
						"Vitrified floor was replaced or ignited");
			}
			level.setBlockAndUpdate(pos, Blocks.BARRIER.defaultBlockState());
			HeavenfallTerrainFixture.bowl(level, pos);
			helper.assertTrue(level.getBlockState(pos).is(Blocks.BARRIER), "Unbreakable terrain was fused");
		} finally {
			PowerProtectionAdapters.unregister("heat_fixture");
		}
		helper.succeed();
	}

	private static PowerPolicyPatch patch(Boolean terrain, Boolean locatorConsent) {
		return new PowerPolicyPatch(terrain, null, null, null, locatorConsent,
				null, null, null, null, null, null);
	}
}
