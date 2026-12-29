package com.powers.gametest;

import com.powers.PowersBlocks;
import com.powers.PowersEntities;
import com.powers.force.LivingForceBlock;
import com.powers.realm.RealmAffinity;
import com.powers.realm.RealmKind;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.effect.MobEffects;
import com.powers.force.ForceGrowth;
import com.powers.force.LivingForceKind;
import com.powers.force.LivingForceManager;
import com.powers.spell.PurificationService;
import com.powers.spell.PurificationModeRules;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.RotatedPillarBlock;
import com.powers.AmethystWardBlock;
import com.powers.entity.DarknessCreature;
import com.powers.force.FactionInvasionManager;
import com.powers.force.ForceContainmentManager;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

/** Live-world spreading coverage kept separate for unambiguous test discovery. */
public final class LivingForceGameTests {
	public LivingForceGameTests() {
	}

	@GameTest(maxTicks = 40)
	public void darknessRandomTickSpreadsIntoOrdinaryBlocks(GameTestHelper helper) {
		BlockPos center = new BlockPos(1, 1, 1);
		helper.setBlock(center, PowersBlocks.DARKNESS);
		for (var direction : net.minecraft.core.Direction.values()) {
			helper.setBlock(center.relative(direction), Blocks.STONE);
		}
		for (int tick = 1; tick <= 12; tick++) {
			helper.runAtTickTime(tick, () -> {
				for (int i = 0; i < 8; i++) helper.randomTick(center);
			});
		}
		helper.runAtTickTime(20, () -> {
			long spread = java.util.Arrays.stream(net.minecraft.core.Direction.values())
					.filter(direction -> helper.getBlockState(center.relative(direction)).is(PowersBlocks.DARKNESS))
					.count();
			helper.assertTrue(spread > 0, "Darkness did not spread during repeated random ticks");
			assertCavityFrontier(helper);
			helper.succeed();
		});
	}

	private static void assertCavityFrontier(GameTestHelper helper) {
		BlockPos cavity = new BlockPos(2, 2, 2);
		BlockPos face = cavity.east();
		helper.setBlock(cavity, Blocks.AIR);
		for (Direction direction : Direction.values()) {
			helper.setBlock(cavity.relative(direction), PowersBlocks.DARKNESS);
			if (direction != Direction.WEST) helper.setBlock(face.relative(direction), PowersBlocks.DARKNESS);
		}
		BlockPos worldFace = helper.absolutePos(face);
		helper.assertTrue(LivingForceManager.isNearForce(helper.getLevel(), worldFace, 0, LivingForceKind.DARKNESS),
				"Exposed face was missing from the Darkness frontier");
		helper.setBlock(cavity, PowersBlocks.DARKNESS);
		helper.assertFalse(LivingForceManager.isNearForce(helper.getLevel(), worldFace, 0, LivingForceKind.DARKNESS),
				"Filling a sealed cavity left an interior cell on the frontier");
		helper.setBlock(cavity, Blocks.AIR);
		helper.assertTrue(LivingForceManager.isNearForce(helper.getLevel(), worldFace, 0, LivingForceKind.DARKNESS),
				"Opening a sealed cavity failed to expose its neighbouring cell");
	}

	@GameTest(maxTicks = 40)
	public void pureLightRandomTickSpreadsIntoOrdinaryBlocks(GameTestHelper helper) {
		BlockPos center = new BlockPos(1, 1, 1);
		helper.setBlock(center, PowersBlocks.PURE_LIGHT);
		for (var direction : net.minecraft.core.Direction.values()) {
			helper.setBlock(center.relative(direction), Blocks.STONE);
		}
		for (int tick = 1; tick <= 12; tick++) {
			helper.runAtTickTime(tick, () -> {
				for (int i = 0; i < 8; i++) helper.randomTick(center);
			});
		}
		helper.runAtTickTime(20, () -> {
			long spread = java.util.Arrays.stream(net.minecraft.core.Direction.values())
					.filter(direction -> helper.getBlockState(center.relative(direction))
							.is(PowersBlocks.PURE_LIGHT))
					.count();
			helper.assertTrue(spread > 0, "Pure Light did not spread during repeated random ticks");
			helper.succeed();
		});
	}

	@GameTest(maxTicks = 40)
	public void poweredAmethystCeremonyCrystallisesLivingForce(GameTestHelper helper) {
		BlockPos ward = new BlockPos(8, 2, 8);
		helper.setBlock(ward.below(), Blocks.REDSTONE_BLOCK);
		helper.setBlock(ward, PowersBlocks.AMETHYST_WARD);
		helper.setBlock(ward.offset(2, 0, 0), Blocks.AMETHYST_BLOCK);
		helper.setBlock(ward.offset(-2, 0, 0), Blocks.AMETHYST_BLOCK);
		helper.setBlock(ward.offset(0, 0, 2), Blocks.AMETHYST_BLOCK);
		helper.setBlock(ward.offset(0, 0, -2), Blocks.AMETHYST_BLOCK);
		BlockPos infection = ward.offset(3, 0, 0);
		helper.setBlock(infection, PowersBlocks.DARKNESS);
		BlockPos absoluteWard = helper.absolutePos(ward);
		helper.assertTrue(AmethystWardBlock.isPowered(helper.getBlockState(ward)),
				"Test ceremony ward lost its redstone state");
		helper.assertTrue(ForceContainmentManager.isCeremony(helper.getLevel(), absoluteWard),
				"Four cardinal crystals did not complete the ceremony");
		ForceContainmentManager.request(helper.getLevel(), absoluteWard);
		helper.runAfterDelay(8, () -> {
			helper.assertBlockPresent(Blocks.AMETHYST_BLOCK, infection);
			helper.succeed();
		});
	}

	@GameTest(environment = "powers:invasion_isolated", maxTicks = 460)
	@SuppressWarnings("removal")
	public void opposedLivingForceOpensABoundedFactionInvasion(GameTestHelper helper) {
		FactionInvasionManager.clear();
		var player = helper.makeMockServerPlayerInLevel();
		BlockPos local = new BlockPos(8, 2, 8);
		BlockPos absolute = helper.absolutePos(local);
		player.setGameMode(GameType.SURVIVAL);
		player.setPos(absolute.getX() + 0.5, absolute.getY(), absolute.getZ() + 0.5);
		helper.setBlock(local.offset(1, 0, 0), PowersBlocks.DARKNESS);
		helper.runAfterDelay(420, () -> {
			var invaders = helper.getLevel().getEntitiesOfClass(DarknessCreature.class,
					player.getBoundingBox().inflate(32.0), entity -> entity.temporaryGuardian());
			try {
				helper.assertTrue(!invaders.isEmpty(), "Nearby Darkness never manifested a Hollowed patrol");
				helper.assertTrue(invaders.size() <= 3, "Faction invasion exceeded its local cap");
			} finally {
				invaders.forEach(DarknessCreature::discard);
				FactionInvasionManager.clear();
			}
			helper.succeed();
		});
	}

	@GameTest(padding = 48)
	public void purifiedGroundRemembersOnlyTheTerrainDarknessTook(GameTestHelper helper) {
		var caster = RiteTestPilot.survival(helper);
		var level = helper.getLevel();
		var root = new BlockPos(2, 3, 2);
		var pos = helper.absolutePos(root);
		caster.setPos(pos.getX() + .5, pos.getY() + 1, pos.getZ() + .5);
		var original = Blocks.OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X);
		helper.setBlock(root, original);
		var nativeLog = level.getBlockState(pos);
		helper.setBlock(root.east(), PowersBlocks.DARKNESS);
		helper.setBlock(root.west(), Blocks.CHEST);
		helper.assertFalse(ForceGrowth.blight(level, caster, helper.absolutePos(root.west())), "Blight consumed an inventory");
		helper.assertTrue(ForceGrowth.blight(level, caster, pos), "Could not seed a log");
		helper.assertBlockPresent(PowersBlocks.DARKNESS, root);
		var chunk = level.getChunkAt(pos);
		var saved = net.minecraft.world.level.chunk.storage.SerializableChunkData.copyOf(level, chunk).write();
		helper.assertTrue(saved.toString().contains("powers:force_growth"), "Infection absent from chunk save");
		PurificationService.apply(caster, 8, 0, PurificationModeRules.Mode.CLEANSE);
		helper.assertBlockPresent(PowersBlocks.DARKNESS, root);
		PurificationService.apply(caster, 8, 0, PurificationModeRules.Mode.CORRUPTION_RELIEF);
		helper.assertTrue(level.getBlockState(pos) == nativeLog, "Purification lost the orientation of the log");
		helper.assertBlockPresent(Blocks.CHEST, root.west());
		helper.assertBlockPresent(PowersBlocks.DARKNESS, root.east());
		helper.assertTrue(ForceGrowth.blight(level, caster, pos), "Second blight failed");
		helper.setBlock(root, Blocks.GOLD_BLOCK);
		helper.setBlock(root, PowersBlocks.DARKNESS);
		PurificationService.apply(caster, 8, 3, PurificationModeRules.Mode.CORRUPTION_RELIEF);
		helper.assertBlockPresent(PowersBlocks.DARKNESS, root);
		helper.succeed();
	}

	@GameTest(padding = 48)
	public void brokenForceBranchesRetreatAndRespectPoweredWards(GameTestHelper helper) {
		for (var force : java.util.List.of(PowersBlocks.DARKNESS, PowersBlocks.PURE_LIGHT)) {
			var origin = new BlockPos(3, 4, 3);
			var branch = origin.east();
			var tip = branch.east();
			var ward = origin.south(3);
			helper.setBlock(ward.below(), Blocks.REDSTONE_BLOCK);
			helper.setBlock(ward, PowersBlocks.AMETHYST_WARD);
			helper.setBlock(origin, force);
			helper.setBlock(branch, Blocks.DIRT);
			helper.setBlock(tip, Blocks.STONE);
			for (int i = 0; i < 96; i++) helper.randomTick(origin);
			helper.assertBlockPresent(Blocks.DIRT, branch);
			helper.setBlock(ward, Blocks.AIR);
			helper.setBlock(ward.below(), Blocks.AIR);
			for (int i = 0; i < 192 && !helper.getBlockState(branch).is(force); i++) helper.randomTick(origin);
			helper.assertBlockPresent(force, branch);
			for (int i = 0; i < 192 && !helper.getBlockState(tip).is(force); i++) helper.randomTick(branch);
			helper.assertBlockPresent(force, tip);
			helper.setBlock(origin, Blocks.AIR);
			helper.randomTick(branch);
			helper.assertBlockPresent(Blocks.DIRT, branch);
			helper.randomTick(tip);
			helper.assertBlockPresent(Blocks.STONE, tip);
		}
		assertQuarantineWindow(helper);
		helper.succeed();
	}

	private static void assertQuarantineWindow(GameTestHelper helper) {
		var level = helper.getLevel();
		var sill = new BlockPos(3, 1, 5);
		var top = sill.above(3);
		var source = top.east();
		helper.setBlock(sill, Blocks.GOLD_BLOCK);
		helper.setBlock(sill.above(), Blocks.GLASS);
		helper.setBlock(sill.above(2), Blocks.STAINED_GLASS.orange());
		helper.setBlock(top, Blocks.TINTED_GLASS);
		for (int i = 1; i <= 3; i++) {
			helper.assertFalse(ForceGrowth.blight(level, null, helper.absolutePos(sill.above(i))),
					"Darkness seeded a sealed glass block at height " + i);
		}
		helper.setBlock(top.above(), Blocks.GLASS);
		helper.assertTrue(ForceGrowth.blight(level, null, helper.absolutePos(top.above())),
				"Gold protected glass four blocks up");
		helper.setBlock(top.above(), Blocks.AIR);
		helper.setBlock(top.below(), Blocks.AIR);
		helper.assertTrue(ForceGrowth.blight(level, null, helper.absolutePos(top)), "Gold bridged an air gap");
		helper.setBlock(top, Blocks.TINTED_GLASS);
		helper.setBlock(top.below(), Blocks.STAINED_GLASS.orange());

		helper.setBlock(source, PowersBlocks.DARKNESS);
		for (int i = 0; i < 96; i++) helper.randomTick(source);
		helper.assertBlockPresent(Blocks.TINTED_GLASS, top);
		helper.assertBlockPresent(PowersBlocks.DARKNESS, source);
		helper.setBlock(sill, Blocks.STONE);
		for (int i = 0; i < 192 && !helper.getBlockState(top).is(PowersBlocks.DARKNESS); i++) helper.randomTick(source);
		helper.assertBlockPresent(PowersBlocks.DARKNESS, top);
		helper.setBlock(sill, Blocks.GOLD_BLOCK);
		helper.randomTick(top);
		helper.assertBlockPresent(PowersBlocks.DARKNESS, top);
		helper.setBlock(source, Blocks.AIR);
		helper.randomTick(top);
		helper.assertBlockPresent(Blocks.TINTED_GLASS, top);
		helper.assertTrue(ForceGrowth.seed(level, null, helper.absolutePos(top), LivingForceKind.PURE_LIGHT),
				"The gold sill suppressed Pure Light");
	}

	@GameTest
	public void naturalRealmStoneNeverEntersTheFrontier(GameTestHelper helper) {
		BlockPos origin = new BlockPos(2, 2, 2);
		int clashes = LivingForceManager.diagnostics().activeClashes();
		for (LivingForceKind force : LivingForceKind.values()) {
			var state = LivingForceBlock.terrain(force);
			helper.assertTrue(state.is(force.block()) && !state.isRandomlyTicking(), "Natural stone ticked");
			helper.assertTrue(LivingForceKind.from(state) == null, "Terrain registered as living force");
			helper.assertTrue(LivingForceKind.from(force.block().defaultBlockState()) == force, "Placed stone lost its force");
			helper.setBlock(origin, state);
			helper.setBlock(origin.above(), Blocks.STONE);
			helper.setBlock(origin.east(), LivingForceBlock.terrain(force == LivingForceKind.DARKNESS
					? LivingForceKind.PURE_LIGHT : LivingForceKind.DARKNESS));
			for (int i = 0; i < 80; i++) helper.randomTick(origin);
			helper.assertBlockPresent(Blocks.STONE, origin.above());
			helper.assertFalse(LivingForceManager.isNearForce(helper.getLevel(), helper.absolutePos(origin), 1, force),
					"Natural stone supplied an aura");
		}
		helper.assertTrue(clashes == LivingForceManager.diagnostics().activeClashes(), "Terrain caused a clash");
		helper.succeed();
	}

	@GameTest
	@SuppressWarnings("removal")
	public void nativeStrengthFollowsAllegianceAndLeavesNoModifiers(GameTestHelper h) {
		var player = h.makeMockServerPlayerInLevel();
		for (var being : java.util.List.of(player,
				h.spawn(PowersEntities.RADIANT_SENTINEL, new BlockPos(1, 2, 1)),
				h.spawn(PowersEntities.DARKNESS_CREATURE, new BlockPos(3, 2, 1)),
				h.spawn(PowersEntities.FIRST_VESSEL, new BlockPos(4, 2, 1)),
				h.spawn(PowersEntities.DARK_HERALD, new BlockPos(5, 2, 1)),
				h.spawn(PowersEntities.LIGHT_HERALD, new BlockPos(6, 2, 1)),
				h.spawn(PowersEntities.SHADOW_COMPANION, new BlockPos(7, 2, 1)))) {
			double damage = being.getAttributeValue(Attributes.ATTACK_DAMAGE);
			double armor = being.getAttributeValue(Attributes.ARMOR);
			double poise = being.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
			boolean dark = RealmAffinity.dark(being);
			RealmKind home = dark ? RealmKind.DARK : RealmKind.LIGHT;
			RealmAffinity.reconcile(being, home);
			RealmAffinity.reconcile(being, home);
			h.assertTrue(Math.abs(being.getAttributeValue(Attributes.ATTACK_DAMAGE) - damage * 1.2) < .001, "Melee stack or missing boost");
			h.assertTrue(being.getAttributeValue(Attributes.ARMOR) == armor + 4, "Missing armor");
			h.assertTrue(being.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE) >= poise, "Lost poise");
			RealmAffinity.reconcile(being, dark ? RealmKind.LIGHT : RealmKind.DARK);
			h.assertTrue(being.getAttributeValue(Attributes.ATTACK_DAMAGE) == damage, "Enemy realm granted strength");
			RealmAffinity.reconcile(being, home);
			RealmAffinity.reconcile(being, null);
			h.assertTrue(being.getAttributeValue(Attributes.ARMOR) == armor
					&& being.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE) == poise, "Home bonuses followed traveller");
		}
		double base = player.getAttributeValue(Attributes.ATTACK_DAMAGE);
		RealmAffinity.reconcile(player, RealmKind.LIGHT);
		player.addTag(com.powers.player.SkillSystem.DARKNESS_TAG);
		RealmAffinity.reconcile(player, RealmKind.LIGHT);
		h.assertTrue(player.getAttributeValue(Attributes.ATTACK_DAMAGE) == base, "Infection kept Light buffs");
		RealmAffinity.reconcile(player, RealmKind.DARK);
		h.assertTrue(player.getAttributeValue(Attributes.ATTACK_DAMAGE) > base, "Tagged player had no home buff");
		h.succeed();
	}

	@GameTest(maxTicks = 80)
	@SuppressWarnings("removal")
	public void aVisibleShadowBelongsToDarknessAndAHiddenOneIgnoresBothForces(GameTestHelper h) {
		var pos = new BlockPos(2, 2, 2);
		var owner = h.makeMockServerPlayerInLevel();
		owner.snapTo(net.minecraft.world.phys.Vec3.atCenterOf(h.absolutePos(pos.west())));
		var shadow = h.spawn(PowersEntities.SHADOW_COMPANION, pos.above());
		shadow.setNoAi(true);
		shadow.setRevealed(true);
		shadow.setNoGravity(true);
		h.setBlock(pos, PowersBlocks.DARKNESS);
		h.runAtTickTime(25, () -> {
			h.assertTrue(owner.hasEffect(MobEffects.WITHER), "Control never received a Darkness pulse");
			h.assertTrue(shadow.isAlive() && shadow.revealed() && !shadow.hasEffect(MobEffects.WITHER), "Darkness harmed visible Shadow");
			shadow.setRevealed(false);
			h.setBlock(pos, Blocks.AIR);
			h.setBlock(pos, PowersBlocks.PURE_LIGHT);
		});
		h.runAtTickTime(50, () -> {
			h.assertTrue(shadow.isAlive() && !shadow.hasEffect(MobEffects.WITHER) && !shadow.hasEffect(MobEffects.REGENERATION),
					"Ambient effects reached a hidden Shadow");
			h.succeed();
		});
	}
}
