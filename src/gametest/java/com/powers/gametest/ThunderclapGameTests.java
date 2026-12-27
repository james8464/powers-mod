package com.powers.gametest;

import com.powers.PowersEntities;
import com.powers.PowersWeapons;
import com.powers.entity.FirstVessel;
import com.powers.item.ArtifactWeaponManager;
import com.powers.item.artifact.ArtifactAlignment;
import com.powers.player.PlayerPowers;
import com.powers.player.SkillSystem;
import com.powers.power.AbilityActivationService;
import com.powers.power.abilities.CombatTerrainImpact;
import com.powers.power.abilities.CombatTerrainRules;
import com.powers.power.abilities.ThunderclapAbility;
import com.powers.power.abilities.ThunderclapEnvironment;
import com.powers.power.abilities.ThunderclapRules;
import com.powers.protection.PowerProtectionAdapters;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Live proof for rank-wide fragile terrain work and enclosure-gated directional echo. */
public final class ThunderclapGameTests {
	private static final String CLAIM_FIXTURE = "pwr011_claim_fixture";

	@GameTest(padding = 48)
	public void stoneCoverStopsThePressureWave(GameTestHelper h) {
		var caster = RiteTestPilot.survival(h);
		caster.snapTo(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(3, 3, 1))), 0, 0);
		var open = h.spawn(PowersEntities.POWER_TEST_ACTOR, new BlockPos(2, 3, 6));
		var covered = h.spawn(PowersEntities.POWER_TEST_ACTOR, new BlockPos(5, 3, 6));
		for (int y = 2; y <= 5; y++) {
			for (int x = 4; x <= 6; x++) h.setBlock(new BlockPos(x, y, 4), Blocks.STONE);
		}
		float health = covered.getHealth();
		h.assertTrue(new ThunderclapAbility().activate(caster, PlayerPowers.get(caster)), "Clap refused");
		h.assertTrue(covered.getHealth() == health && covered.getDeltaMovement().equals(Vec3.ZERO),
				"Clap punched through stone");
		h.assertTrue(open.getHealth() < health, "Exposed bystander was missed");
		h.succeed();
	}

	@GameTest
	public void darknessArtifactThunderclapHitsEveryBoss(GameTestHelper helper) {
		verifyArtifactThunderclap(helper, ArtifactAlignment.DARKNESS, "lycanbane");
	}

	@GameTest
	public void lightArtifactThunderclapHitsEveryBoss(GameTestHelper helper) {
		verifyArtifactThunderclap(helper, ArtifactAlignment.LIGHT, "heavenly_partisan");
	}

	@SuppressWarnings("removal")
	private static void verifyArtifactThunderclap(GameTestHelper helper, ArtifactAlignment alignment, String weapon) {
		var caster = helper.makeMockServerPlayerInLevel();
		caster.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
		var origin = helper.absolutePos(new BlockPos(4, 4, 2));
		caster.snapTo(origin.getX() + 0.5, 100, origin.getZ() + 0.5, 0, 0);
		var data = PlayerPowers.get(caster);
		if (alignment == ArtifactAlignment.DARKNESS) caster.addTag(SkillSystem.DARKNESS_TAG);
		data.setSkillLevel(caster, 1);
		data.setDarknessLevel(caster, 1);
		caster.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, PowersWeapons.weapon(weapon).getDefaultInstance());
		data.forceRestoreEnergy();
		int energy = data.energy();
		var bosses = java.util.List.of(
				helper.spawn(PowersEntities.LIGHT_HERALD, new BlockPos(3, 4, 6)),
				helper.spawn(PowersEntities.DARK_HERALD, new BlockPos(4, 4, 6)),
				helper.spawn(PowersEntities.FIRST_VESSEL, new BlockPos(5, 4, 6)));
		for (int i = 0; i < bosses.size(); i++) {
			bosses.get(i).setNoAi(true);
			bosses.get(i).setPos(caster.getX() + (i - 1) * 2, caster.getY(), caster.getZ() + 6);
		}
		var initialHealth = bosses.stream().map(ThunderclapGameTests::vitality).toList();
		helper.assertTrue(ArtifactWeaponManager.select(caster, alignment, "innate/thunderclap", -1),
				"Artifact refused Thunderclap selection");
		helper.assertTrue(ArtifactWeaponManager.activateSelected(caster, alignment)
				== AbilityActivationService.Result.ACTIVATED && data.energy() < energy,
				"Artifact Thunderclap did not activate and spend energy");
		for (int i = 0; i < bosses.size(); i++) {
			var boss = bosses.get(i);
			helper.assertTrue(vitality(boss) < initialHealth.get(i), "Thunderclap did not damage " + boss.getType());
		}
		helper.succeed();
	}

	private static double vitality(net.minecraft.world.entity.Mob boss) {
		return boss instanceof FirstVessel vessel ? vessel.effectiveHealth() : boss.getHealth();
	}

	@GameTest(maxTicks = 40)
	@SuppressWarnings("removal")
	public void terrainAndCaveEchoStayBoundedAtEveryRank(GameTestHelper helper) {
		var level = helper.getLevel();
		var caster = helper.makeMockServerPlayerInLevel();
		BlockPos floorOrigin = helper.absolutePos(new BlockPos(8, 2, 1));
		Vec3 release = Vec3.atCenterOf(helper.absolutePos(new BlockPos(8, 5, 1)));
		Vec3 forward = new Vec3(0.0, 0.0, 1.0);

		BlockPos protectedGlass = floorOrigin.offset(-1, 0, 3);
		BlockPos forbiddenBedrock = floorOrigin.offset(0, 0, 4);
		prepareGlassFloor(helper, floorOrigin);
		level.setBlock(forbiddenBedrock, Blocks.BEDROCK.defaultBlockState(), Block.UPDATE_ALL);
		helper.assertTrue(PowerProtectionAdapters.register(CLAIM_FIXTURE, 2_000,
				query -> query.position() == null || !query.position().equals(protectedGlass)),
				"The Thunderclap claim fixture did not register");
		try {
			for (int rank = 0; rank <= 10; rank++) {
				int removed = CombatTerrainImpact.thunderclap(
						level, caster, release, forward, 10.0, rank);
				helper.assertTrue(removed > 0,
						"Thunderclap rank " + rank + " did not break tagged fragile terrain");
				helper.assertTrue(removed <= CombatTerrainRules.thunderclapBudget(rank),
						"Thunderclap rank " + rank + " exceeded its hard terrain budget");
				helper.assertTrue(level.getBlockState(protectedGlass).is(Blocks.GLASS),
						"Thunderclap bypassed the active claim provider");
				helper.assertTrue(level.getBlockState(forbiddenBedrock).is(Blocks.BEDROCK),
						"Thunderclap broke a forbidden block");
				prepareGlassFloor(helper, floorOrigin);
				level.setBlock(forbiddenBedrock, Blocks.BEDROCK.defaultBlockState(), Block.UPDATE_ALL);
			}

			BlockPos front = helper.absolutePos(new BlockPos(8, 5, 7));
			BlockPos left = helper.absolutePos(new BlockPos(3, 5, 1));
			BlockPos ceiling = helper.absolutePos(new BlockPos(8, 9, 1));
			for (int dz = 2; dz <= 14; dz++) {
				level.setBlock(helper.absolutePos(new BlockPos(8, 5, dz)),
						Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
			}
			level.setBlock(front, Blocks.STONE.defaultBlockState(), Block.UPDATE_ALL);
			level.setBlock(left, Blocks.STONE.defaultBlockState(), Block.UPDATE_ALL);
			level.setBlock(ceiling, Blocks.STONE.defaultBlockState(), Block.UPDATE_ALL);
			ThunderclapEnvironment.EchoProbe cave = ThunderclapEnvironment.probe(
					level, release, forward);
			helper.assertTrue(cave.echo() == ThunderclapRules.Echo.CAVE,
					"A forward cave reflection did not produce its directional echo");
			level.setBlock(front, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
			helper.assertTrue(ThunderclapEnvironment.probe(level, release, forward).echo()
					== ThunderclapRules.Echo.NONE,
					"An open forward path produced a false cave echo");
			helper.succeed();
		} finally {
			PowerProtectionAdapters.unregister(CLAIM_FIXTURE);
		}
	}

	private static void prepareGlassFloor(GameTestHelper helper, BlockPos origin) {
		for (int dx = -6; dx <= 6; dx++) {
			for (int dz = 2; dz <= 11; dz++) {
				helper.getLevel().setBlock(origin.offset(dx, 0, dz),
						Blocks.GLASS.defaultBlockState(), Block.UPDATE_ALL);
			}
		}
	}
}
