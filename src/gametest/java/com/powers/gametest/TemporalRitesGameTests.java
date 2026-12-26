package com.powers.gametest;

import com.powers.power.rites.TemporalRites;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.clock.WorldClocks;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Exercise movement, lethal interception, overlapping time fields and real biome storage. */
public final class TemporalRitesGameTests {
	@SuppressWarnings("removal")
	private static ServerPlayer pilot(GameTestHelper helper, int dx) {
		return position(helper, helper.makeMockServerPlayerInLevel(), dx);
	}

	private static ServerPlayer position(GameTestHelper helper, ServerPlayer player, int dx) {
		var base = helper.absolutePos(BlockPos.ZERO);
		var origin = new BlockPos((base.getX() & ~15) + 6 + dx, 100, (base.getZ() & ~15) + 6);
		player.setGameMode(GameType.SURVIVAL);
		helper.getLevel().setBlockAndUpdate(origin.below(), Blocks.STONE.defaultBlockState());
		player.snapTo(Vec3.atBottomCenterOf(origin), 0, 0);
		return player;
	}

	private static void advance(GameTestHelper helper, int ticks) {
		for (int i = 0; i < ticks; i++) TemporalRites.tick(helper.getLevel().getServer());
	}

	@GameTest(maxTicks = 40, padding = 48)
	public void threadReturnsOnceWithoutRollingBackInventory(GameTestHelper helper) {
		var player = position(helper, RiteTestPilot.survival(helper), 0);
		var cow = helper.spawn(EntityTypes.COW, new BlockPos(1, 2, 1));
		var sheep = helper.spawn(EntityTypes.SHEEP, new BlockPos(1, 2, 2));
		try {
			Vec3 anchor = player.position();
			float health = player.getHealth();
			Vec3 pasture = anchor.add(0, 0, 3);
			Vec3 blocked = anchor.add(3, 0, 3);
			helper.getLevel().setBlockAndUpdate(BlockPos.containing(pasture).below(), Blocks.STONE.defaultBlockState());
			helper.getLevel().setBlockAndUpdate(BlockPos.containing(blocked).below(), Blocks.STONE.defaultBlockState());
			cow.snapTo(pasture, 0, 0);
			sheep.snapTo(blocked, 0, 0);
			helper.assertTrue(TemporalRites.cast(player, "rewind", false), "Mark refused");
			cow.snapTo(pasture.add(0, 0, 2), 0, 0);
			cow.setHealth(2);
			sheep.snapTo(blocked.add(0, 0, 2), 0, 0);
			helper.getLevel().setBlockAndUpdate(BlockPos.containing(blocked), Blocks.STONE.defaultBlockState());
			player.snapTo(anchor.add(3, 0, 0), 0, 0);
			player.setHealth(3);
			player.giveExperienceLevels(4);
			int levels = player.experienceLevel;
			advance(helper, 8);
			helper.assertTrue(TemporalRites.cast(player, "rewind", false), "Manual retrace refused");
			advance(helper, 17);
			helper.assertTrue(player.position().distanceToSqr(anchor) < 0.001 && player.getHealth() == health
					&& player.experienceLevel == levels && !TemporalRites.active(player, "rewind"), "Rewind state mismatch");
			helper.assertTrue(cow.position().distanceToSqr(pasture) < .001 && cow.getHealth() == 2,
					"Nearby mob did not return to its mark or regained health");
			helper.assertTrue(sheep.position().distanceToSqr(blocked) > 1,
					"Rewind forced a mob into a newly occupied block");
			helper.assertTrue(TemporalRites.cast(player, "rewind", true), "Dark mark refused");
			player.snapTo(anchor.add(2, 0, 0), 0, 0);
			helper.assertFalse(TemporalRites.preventDeath(player, player.damageSources().genericKill()), "Operator kill intercepted");
			// Fabric ALLOW_DEATH runs in the damage pipeline. Calling die directly skips it.
			player.setPermanentlyInvulnerable(false);
			player.setInvulnerableTime(0);
			player.damageCooldownTime = 0;
			player.hurtServer(helper.getLevel(), player.damageSources().generic(), 500);
			helper.assertTrue(player.isAlive() && player.getHealth() == health
					&& player.position().distanceToSqr(anchor) < 0.001 && !TemporalRites.active(player, "rewind"),
					"Death hook did not return the marked body exactly once: health=" + player.getHealth()
							+ " mark=" + TemporalRites.active(player, "rewind") + " position=" + player.position());
		} finally {
			TemporalRites.clear(player.getUUID());
			cow.discard();
			sheep.discard();
		}
		helper.succeed();
	}

	@GameTest(maxTicks = 40, padding = 48)
	public void twoRunnersReleaseOnlyTheirOwnStasis(GameTestHelper helper) {
		var first = pilot(helper, 0);
		var second = pilot(helper, 3);
		var target = helper.spawn(EntityTypes.COW, new BlockPos(1, 2, 1));
		target.snapTo(first.position().add(1.5, 0, 2), 0, 0);
		Vec3 velocity = new Vec3(0.2, 0.1, -0.5);
		target.setDeltaMovement(velocity);
		var arrow = helper.spawn(EntityTypes.ARROW, new BlockPos(1, 2, 2));
		// The outer field now catches shots before they enter the old ten-block radius.
		arrow.snapTo(first.position().add(1.5, 1.4, 12), 0, 0);
		arrow.setDeltaMovement(velocity);
		double baseline = first.getAttributeValue(Attributes.MOVEMENT_SPEED);
		try {
			helper.assertTrue(TemporalRites.cast(first, "stillstride", false)
					&& TemporalRites.cast(second, "stillstride", true), "Overlapping runners refused");
			int age = target.tickCount;
			helper.getLevel().tickNonPassenger(target);
			int shotAge = arrow.tickCount;
			helper.getLevel().tickNonPassenger(arrow);
			helper.assertTrue(TemporalRites.suspended(arrow) && arrow.tickCount == shotAge
					&& arrow.getDeltaMovement().lengthSqr() == 0, "Arrow advanced inside the shutter");
			helper.assertTrue(TemporalRites.suspended(target) && target.tickCount == age
					&& !TemporalRites.suspended(second) && first.getAttributeValue(Attributes.MOVEMENT_SPEED) > baseline * 4,
					"Stillstride did not freeze only the mob");
			TemporalRites.clear(first.getUUID());
			helper.assertTrue(TemporalRites.suspended(target) && first.getAttributeValue(Attributes.MOVEMENT_SPEED) == baseline,
					"Leaving one field released both or leaked speed");
			TemporalRites.cast(second, "stillstride", false);
			helper.assertTrue(!TemporalRites.suspended(target) && target.getDeltaMovement().equals(velocity)
					&& !TemporalRites.suspended(arrow) && arrow.getDeltaMovement().equals(velocity),
					"Last release did not restore momentum");
		} finally {
			TemporalRites.clear(first.getUUID());
			TemporalRites.clear(second.getUUID());
			target.discard();
			arrow.discard();
		}
		helper.succeed();
	}

	@GameTest(maxTicks = 40, padding = 48)
	public void hourTideRespectsPausedClockAndStopsOnDemand(GameTestHelper helper) {
		var player = pilot(helper, 0);
		var manager = player.level().clockManager();
		var clock = player.level().registryAccess().lookupOrThrow(Registries.WORLD_CLOCK).getOrThrow(WorldClocks.OVERWORLD);
		boolean paused = manager.getInstance(clock).isPaused();
		long ticks = manager.getInstance(clock).totalTicks();
		float rate = manager.getInstance(clock).rate();
		try {
			manager.setPaused(clock, true);
			helper.assertFalse(TemporalRites.cast(player, "quickening", false), "Overrode paused daylight");
			manager.setPaused(clock, false);
			helper.assertTrue(TemporalRites.cast(player, "quickening", false), "Clock rejected");
			advance(helper, 60);
			long accelerated = manager.getInstance(clock).totalTicks();
			helper.assertTrue(accelerated > ticks + 500 && TemporalRites.cast(player, "quickening", false),
					"Daylight did not accelerate or release");
			advance(helper, 20);
			helper.assertTrue(manager.getInstance(clock).totalTicks() == accelerated
					&& manager.getInstance(clock).rate() == rate, "Time kept advancing or changed rate");
			helper.assertTrue(TemporalRites.cast(player, "quickening", true), "Dark quickening refused");
			advance(helper, 240);
			helper.assertTrue(manager.getInstance(clock).totalTicks() == accelerated + 24000
					&& !TemporalRites.active(player, "quickening"), "Hour Tide did not complete exactly one day");
			helper.assertTrue(TemporalRites.cast(player, "quickening", false), "Repeat channel refused");
			manager.setPaused(clock, true);
			advance(helper, 1);
			helper.assertTrue(!TemporalRites.active(player, "quickening")
					&& manager.getInstance(clock).totalTicks() == accelerated + 24000, "Ignored a pause during the channel");
		} finally {
			TemporalRites.clear(player.getUUID());
			manager.setTotalTicks(clock, ticks);
			manager.setPaused(clock, paused);
		}
		helper.succeed();
	}

	@GameTest(maxTicks = 40, padding = 48)
	public void worldweaveMutatesAndMendsOnlyBiomeData(GameTestHelper helper) {
		var player = pilot(helper, 0);
		var level = player.level();
		BlockPos origin = player.blockPosition();
		var original = level.getBiome(origin);
		boolean dark = original.is(Biomes.CHERRY_GROVE);
		try {
			helper.assertTrue(TemporalRites.cast(player, "rewrite", dark), "Weave refused");
			advance(helper, 40);
			helper.assertTrue(level.getBiome(origin).is(dark ? Biomes.PALE_GARDEN : Biomes.CHERRY_GROVE)
					&& level.getBlockState(origin.below()).is(Blocks.STONE), "Wrong biome or structure mutation");
			helper.assertTrue(TemporalRites.cast(player, "rewrite", dark), "Undo refused");
			advance(helper, 40);
			helper.assertTrue(level.getBiome(origin).equals(original) && !TemporalRites.active(player, "rewrite"),
					"Biome restoration did not finish");
			player.setShiftKeyDown(true);
			boolean desert = original.is(Biomes.SNOWY_PLAINS);
			helper.assertTrue(TemporalRites.cast(player, "rewrite", desert), "Seasonal weave refused");
			player.setShiftKeyDown(false);
			advance(helper, 40);
			helper.assertTrue(level.getBiome(origin).is(desert ? Biomes.DESERT : Biomes.SNOWY_PLAINS)
					&& level.getBlockState(origin.below()).is(Blocks.STONE), "Seasonal weave rewrote a block or lost alignment");
			helper.assertTrue(TemporalRites.cast(player, "rewrite", !desert), "Seasonal mend refused");
			advance(helper, 40);
			helper.assertTrue(level.getBiome(origin).equals(original), "Seasonal restoration failed");
		} finally {
			TemporalRites.clear(player.getUUID());
		}
		helper.succeed();
	}
}
