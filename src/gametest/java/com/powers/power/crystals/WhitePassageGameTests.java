package com.powers.power.crystals;

import com.powers.PowersMod;
import com.powers.StillMirrorBlock;
import com.powers.gametest.RiteTestPilot;
import com.powers.player.PlayerPowers;
import com.powers.power.travel.TravelChunkLoader;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import com.powers.realm.StillSeaTrial;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Set;

import static com.powers.realm.worldgen.StillSea.WITNESS_RETURN;
import static com.powers.realm.worldgen.StillSea.WITNESS_STONE;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

/** Exercise the actual two lodestones and main-hand block interaction on the generated sea. */
public final class WhitePassageGameTests {
	@GameTest(maxTicks = 300)
	public void brushOutAndEmptyHandBack(GameTestHelper h) {
		var level = h.getLevel().getServer().getLevel(ResourceKey.create(Registries.DIMENSION, PowersMod.id("middleworld")));
		h.assertTrue(level != null && level.getBlockState(WITNESS_STONE).is(Blocks.LODESTONE)
				&& level.getBlockState(WITNESS_RETURN).is(Blocks.LODESTONE), "Missing crossing stones");
		var a = RiteTestPilot.survival(h);
		var b = RiteTestPilot.survival(h);
		var start = WITNESS_STONE.above().north(2);
		stand(a, level, start);
		stand(b, level, start.east(2));
		a.setItemInHand(MAIN_HAND, Items.BRUSH.getDefaultInstance());
		h.assertTrue(tap(a, WITNESS_STONE, MAIN_HAND) && a.blockPosition().equals(start), "Skipped the trial");
		PlayerPowers.get(a).discoverRealmMemory(StillSeaTrial.COMPLETE);
		h.assertFalse(tap(a, WITNESS_STONE, OFF_HAND) || tap(a, WITNESS_RETURN, MAIN_HAND)
				|| tap(a, WITNESS_STONE.east(), MAIN_HAND), "Offhand or unrelated use intercepted");
		a.setItemInHand(MAIN_HAND, ItemStack.EMPTY);
		h.assertFalse(tap(a, WITNESS_STONE, MAIN_HAND), "Entered without a brush");
		a.setItemInHand(MAIN_HAND, Items.BRUSH.getDefaultInstance());
		a.setItemInHand(OFF_HAND, Items.AMETHYST_SHARD.getDefaultInstance());
		h.assertTrue(tap(a, WITNESS_STONE, MAIN_HAND) && a.blockPosition().equals(start), "Suppressed entry");
		a.setItemInHand(OFF_HAND, ItemStack.EMPTY);
		claimed(h, a, WITNESS_STONE, WITNESS_RETURN);

		// Do not send someone to an old sea with no way back, or into a low ceiling.
		var original = level.getBlockState(WITNESS_RETURN);
		var head = level.getBlockState(WITNESS_RETURN.above(2));
		try {
			level.setBlock(WITNESS_RETURN, StillMirrorBlock.surface(), 3);
			h.assertTrue(tap(a, WITNESS_STONE, MAIN_HAND) && a.blockPosition().equals(start), "Missing return stone ignored");
			level.setBlock(WITNESS_RETURN, original, 3);
			level.setBlock(WITNESS_RETURN.above(2), Blocks.STONE.defaultBlockState(), 3);
			h.assertTrue(tap(a, WITNESS_STONE, MAIN_HAND) && a.blockPosition().equals(start), "Obstructed landing");
		} finally {
			level.setBlock(WITNESS_RETURN, original, 3);
			level.setBlock(WITNESS_RETURN.above(2), head, 3);
		}
		a.setDeltaMovement(.15, 0, .2);
		h.assertTrue(tap(a, WITNESS_STONE, MAIN_HAND) && a.blockPosition().equals(WITNESS_RETURN.above())
				&& a.getMainHandItem().is(Items.BRUSH) && b.blockPosition().equals(start.east(2))
				&& a.getDeltaMovement().lengthSqr() < 1e-6, "Journey consumed the brush, kept momentum or moved a neighbour");
		h.assertFalse(tap(a, WITNESS_RETURN, MAIN_HAND), "Held brush immediately reversed the trip");
		a.setItemInHand(MAIN_HAND, ItemStack.EMPTY);
		a.setItemInHand(OFF_HAND, Items.AMETHYST_SHARD.getDefaultInstance());
		claimed(h, a, WITNESS_RETURN, WITNESS_STONE);
		h.assertTrue(tap(a, WITNESS_RETURN, MAIN_HAND) && a.blockPosition().equals(WITNESS_STONE.above())
				&& a.getOffhandItem().is(Items.AMETHYST_SHARD), "Amethyst stranded the witness");

		// A walker can leave without the trial. Give them space beside the first traveller.
		stand(b, level, WITNESS_RETURN.above().north());
		b.setItemInHand(OFF_HAND, Items.AMETHYST_SHARD.getDefaultInstance());
		h.assertTrue(tap(b, WITNESS_RETURN, MAIN_HAND) && b.blockPosition().distSqr(WITNESS_STONE.above()) <= 2
				&& !a.blockPosition().equals(b.blockPosition()) && !TravelChunkLoader.busy(b.getUUID())
				&& !PlayerPowers.get(b).realmMemories().contains(StillSeaTrial.COMPLETE), "Walker's exit failed or shared progress");
		h.succeed();
	}

	private static void claimed(GameTestHelper h, ServerPlayer p, BlockPos from, BlockPos to) {
		var key = "white_passage_test";
		var feet = p.blockPosition();
		h.assertTrue(PowerProtectionAdapters.register(key, 0, q -> q.action() != ProtectionAction.PORTAL
				|| q.level() != p.level() || !q.position().equals(to.above())), "Claim conflict");
		try {
			h.assertTrue(tap(p, from, MAIN_HAND) && p.blockPosition().equals(feet) && !TravelChunkLoader.busy(p.getUUID()),
					"Crossed a claimed landing at " + to);
		} finally {
			PowerProtectionAdapters.unregister(key);
		}
	}

	private static boolean tap(ServerPlayer player, BlockPos pos, InteractionHand hand) {
		var hit = new BlockHitResult(Vec3.atCenterOf(pos).add(0, .5, 0), Direction.UP, pos, false);
		return UseBlockCallback.EVENT.invoker().interact(player, player.level(), hand, hit) == InteractionResult.SUCCESS;
	}

	private static void stand(ServerPlayer p, ServerLevel level, BlockPos feet) {
		p.teleportTo(level, feet.getX()+.5, feet.getY(), feet.getZ()+.5, Set.of(), 0, 0, false);
		p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		p.getInventory().setSelectedSlot(1);
		p.setOnGround(true);
	}
}
