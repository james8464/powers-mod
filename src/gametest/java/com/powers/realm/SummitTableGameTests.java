package com.powers.realm;

import com.powers.PowersMod;
import com.powers.gametest.BossControlResponseGameTests;
import com.powers.gametest.RiteTestPilot;
import com.powers.player.PlayerPowers;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Set;

import static com.powers.realm.SummitTable.*;
import static net.minecraft.world.InteractionHand.*;
import static net.minecraft.world.InteractionResult.SUCCESS;

public final class SummitTableGameTests {
	@GameTest(maxTicks=250)
	public void twoQuestionsAtTheEmptyPlace(GameTestHelper h) {
		var server=h.getLevel().getServer();
		var level=server.getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		h.assertTrue(level!=null && level.getBlockState(FLOWER).is(Blocks.POTTED_WHITE_TULIP)
				&& level.getBlockState(STONE).is(Blocks.LODESTONE),"Missing flower or bearing");
		var a=RiteTestPilot.survival(h);
		var b=RiteTestPilot.survival(h);
		var mine=BossControlResponseGameTests.capture(a);
		var other=BossControlResponseGameTests.capture(b);
		stand(a,level,STONE.north());
		h.assertTrue(tap(a,STONE,MAIN_HAND) && !knows(a),"Skipped the table");
		h.assertFalse(tap(a,FLOWER,MAIN_HAND),"Used from another floor");
		stand(a,level,FLOWER.north(3).below());
		h.assertTrue(tap(a,FLOWER,MAIN_HAND) && !has(a,WEST) && !has(a,EAST),"Credited the carpet");
		var west=FLOWER.west(3);
		var east=FLOWER.east(3);
		stand(a,level,west);
		stand(b,level,east);
		h.assertFalse(tap(a,FLOWER,OFF_HAND),"Offhand tap");
		a.setItemInHand(MAIN_HAND,Items.STICK.getDefaultInstance());
		h.assertFalse(tap(a,FLOWER,MAIN_HAND),"Wrong tool");
		a.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		a.setItemInHand(OFF_HAND,Items.AMETHYST_SHARD.getDefaultInstance());
		tap(a,FLOWER,MAIN_HAND);
		h.assertFalse(has(a,WEST),"Dampened visitor");
		a.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		var id="summit_blocked_bench";
		h.assertTrue(PowerProtectionAdapters.register(id,0,q->q.action()!=ProtectionAction.RITUAL
				|| !west.below().equals(q.position())),"Claim conflict");
		try {
			tap(a,FLOWER,MAIN_HAND);
			h.assertFalse(has(a,WEST),"Denied bench answered");
		} finally {
			PowerProtectionAdapters.unregister(id);
		}
		mine.clear();
		other.clear();
		h.assertTrue(tap(a,FLOWER,MAIN_HAND) && has(a,WEST) && !has(a,EAST)
				&& !has(b,WEST) && !has(b,EAST) && other.isEmpty()
				&& mine.stream().anyMatch(q->q.content().getString().contains("winter")),"The west voice reached the wrong guest");
		h.assertTrue(tap(b,FLOWER,MAIN_HAND) && has(b,EAST) && !has(b,WEST)
				&& other.stream().anyMatch(q->q.content().getString().contains("strongest")),"East bench missed its guest");
		stand(b,level,STONE.north(2));
		h.assertTrue(tap(b,STONE,MAIN_HAND) && !knows(b),"Shared table progress");
		stand(a,level,east);
		var chair=level.getBlockState(east.below());
		try {
			level.setBlock(east.below(),Blocks.STONE.defaultBlockState(),2);
			tap(a,FLOWER,MAIN_HAND);
			h.assertFalse(has(a,EAST),"Broken bench answered");
		} finally {
			level.setBlock(east.below(),chair,2);
		}
		h.assertTrue(tap(a,FLOWER,MAIN_HAND) && has(a,EAST),"Second question missed");
		stand(a,level,STONE.north());
		h.assertTrue(tap(a,STONE,MAIN_HAND) && knows(a) && !knows(b),"Bearing missed or shared");
		tap(a,STONE,MAIN_HAND);
		h.assertTrue(PlayerPowers.get(a).realmMemories().stream().filter(BEARING::equals).count()==1
				&& level.getBlockState(FLOWER).is(Blocks.POTTED_WHITE_TULIP),"Duplicated discovery or consumed the flower");
		h.succeed();
	}

	private static boolean has(ServerPlayer p,String key) {
		return PlayerPowers.get(p).realmMemories().contains(key);
	}

	private static boolean tap(ServerPlayer p,BlockPos pos,InteractionHand hand) {
		return UseBlockCallback.EVENT.invoker().interact(p,p.level(),hand,
				new BlockHitResult(Vec3.atCenterOf(pos),Direction.UP,pos,false))==SUCCESS;
	}

	private static void stand(ServerPlayer p,ServerLevel level,BlockPos feet) {
		p.teleportTo(level,feet.getX()+.5,feet.getY(),feet.getZ()+.5,Set.of(),0,0,false);
		p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
	}
}
