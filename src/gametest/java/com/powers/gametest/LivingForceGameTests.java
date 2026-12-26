package com.powers.gametest;

import com.powers.PowersBlocks;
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
		helper.succeed();
	}
}
