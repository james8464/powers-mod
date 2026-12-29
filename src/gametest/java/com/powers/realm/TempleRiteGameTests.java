package com.powers.realm;

import com.powers.PowersMod;
import com.powers.gametest.BossControlResponseGameTests;
import com.powers.gametest.RiteTestPilot;
import com.powers.player.PlayerPowers;
import com.powers.power.crystals.RealmWaystep;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Set;

import static com.powers.realm.TempleRite.COMPLETE;
import static com.powers.realm.TempleRite.DAIS;
import static com.powers.realm.TempleRite.feet;
import static com.powers.realm.TempleRite.key;

/** Two empty-handed travellers use the generated pedestals in different orders. */
public final class TempleRiteGameTests {
	@GameTest(maxTicks = 1200)
	public void twoTravellersEarnTheirOwnSevenColours(GameTestHelper h) {
		var server = h.getLevel().getServer();
		var middle = server.getLevel(ResourceKey.create(Registries.DIMENSION, PowersMod.id("middleworld")));
		h.assertTrue(middle != null, "Missing Middleworld");
		var first = RiteTestPilot.survival(h);
		var second = RiteTestPilot.survival(h);
		var lessons = BossControlResponseGameTests.capture(first);
		var order = List.of(ColourKingdom.VIOLET, ColourKingdom.ORANGE, ColourKingdom.GREEN,
				ColourKingdom.RED, ColourKingdom.INDIGO, ColourKingdom.BLUE, ColourKingdom.YELLOW);
		var start = feet(order.getFirst());
		var last = feet(order.getLast());
		PlayerPowers.get(first).discoverRealmMemory(RealmWaystep.EMBER_ARRIVAL);
		enter(first, server.overworld(), start);
		visit(first, start);
		h.assertTrue(colours(first) == 0, "A matching coordinate in the Overworld granted a colour");

		checkStone(h, middle, DAIS, Blocks.QUARTZ_BLOCK);
		for (var colour : order) checkStone(h, middle, feet(colour), TempleRite.colour(colour));
		enter(second, middle, last);
		visit(second, last);
		h.assertTrue(colours(second) == 0, "A visitor without the Ember Lodge crossing received a lesson");
		PlayerPowers.get(second).discoverRealmMemory(RealmWaystep.EMBER_ARRIVAL);
		visit(second, last);
		h.assertTrue(copies(second, key(order.getLast())) == 1, "The second traveller could not start on yellow");

		enter(first, middle, start);
		first.setPos(Vec3.atCenterOf(start));
		first.setOnGround(false);
		TempleRite.step(first);
		h.assertTrue(colours(first) == 0, "Passing over the stone without landing granted a colour");
		first.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.AMETHYST_SHARD));
		visit(first, start);
		h.assertTrue(colours(first) == 0, "Carried amethyst allowed a colour");
		first.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
		for (var colour : order.subList(0, 6)) {
			visit(first, feet(colour));
			visit(first, feet(colour));
			h.assertTrue(copies(first, key(colour)) == 1, "Missing or repeated lesson for " + colour);
		}
		// Together they have all seven. Neither may finish on the other's discoveries.
		h.assertTrue(colours(first) == 6 && colours(second) == 1, "Shared pedestal progress");
		visit(first, DAIS);
		incomplete(h, first, "Six colours borrowed the seventh");
		visit(first, start);
		visit(second, DAIS);
		incomplete(h, second, "One colour borrowed six");

		visit(first, last);
		h.assertTrue(colours(first) == 7, "Another reader exhausted the last pedestal");
		incomplete(h, first, "Visiting the last colour replaced the altar step");
		visit(second, feet(ColourKingdom.BLUE));
		first.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.AMETHYST_SHARD));
		visit(first, DAIS);
		incomplete(h, first, "Amethyst allowed the final rite");
		first.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
		finish(h, first);
		incomplete(h, second, "The first traveller's reward leaked");
		for (var colour : order.reversed()) visit(second, feet(colour));
		h.assertTrue(colours(second) == 7, "A completed rite sealed the temple to the next traveller");
		visit(first, last);
		finish(h, second);
		for (var colour : order) {
			var expected = KingdomAnswers.lesson(colour);
			h.assertTrue(lessons.stream().filter(m -> expected.equals(m.content())).count() == 1,
					"Missing, repeated or shared counterspell lesson for " + colour);
		}
		h.succeed();
	}

	private static void checkStone(GameTestHelper h, ServerLevel level, BlockPos pos, Block trim) {
		level.getChunkAt(pos);
		h.assertTrue(level.getBlockState(pos.below()).is(Blocks.SMOOTH_STONE)
				&& level.getBlockState(pos.below().east()).is(trim)
				&& level.isEmptyBlock(pos) && level.isEmptyBlock(pos.above()), "Blocked or missing pedestal " + pos);
	}

	private static void enter(ServerPlayer player, ServerLevel level, BlockPos pos) {
		player.teleportTo(level, pos.getX() + .5, pos.getY(), pos.getZ() + .5, Set.of(), 0, 0, false);
		player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
	}

	private static void visit(ServerPlayer player, BlockPos pos) {
		player.setPos(Vec3.atBottomCenterOf(pos));
		player.setOnGround(true);
		TempleRite.step(player);
	}

	private static long copies(ServerPlayer player, String key) {
		return PlayerPowers.get(player).realmMemories().stream().filter(key::equals).count();
	}

	private static long colours(ServerPlayer player) {
		return ColourKingdom.ALL.stream().mapToLong(k -> copies(player, key(k))).sum();
	}

	private static void incomplete(GameTestHelper h, ServerPlayer player, String reason) {
		h.assertTrue(copies(player, COMPLETE) == 0 && !player.hasEffect(MobEffects.ABSORPTION), reason);
	}

	private static void finish(GameTestHelper h, ServerPlayer player) {
		visit(player, DAIS);
		var effect = player.getEffect(MobEffects.ABSORPTION);
		h.assertTrue(copies(player, COMPLETE) == 1 && effect != null && effect.getDuration() == 2400
				&& !effect.isVisible() && effect.showIcon(),
				"Expected a personal completion and two minutes of absorption");
		player.removeEffect(MobEffects.ABSORPTION);
		visit(player, DAIS);
		h.assertTrue(copies(player, COMPLETE) == 1 && !player.hasEffect(MobEffects.ABSORPTION),
				"Standing on the altar again renewed the reward");
	}
}
