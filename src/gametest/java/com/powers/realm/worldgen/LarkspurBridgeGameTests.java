package com.powers.realm.worldgen;

import com.powers.PowersMod;
import com.powers.gametest.BossControlResponseGameTests;
import com.powers.gametest.RiteTestPilot;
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
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import static com.powers.realm.worldgen.LarkspurBridge.NORTH;
import static com.powers.realm.worldgen.LarkspurBridge.SOUTH;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

/** Competing bells, denied edits and an interrupted movement on the native Middleworld crossing. */
public final class LarkspurBridgeGameTests {
	private static final BlockPos AXLE=new BlockPos(946,98,-3487);
	private static final BlockPos OUTER=SOUTH.below(2).west(2), INNER=NORTH.below(2).east(2);

	@GameTest(maxTicks=225)
	public void twoBellsOneDeck(GameTestHelper h) {
		var server=h.getLevel().getServer();
		var level=server.getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		h.assertTrue(level!=null && level.getBlockState(SOUTH).is(Blocks.BELL)
				&& level.getBlockState(NORTH).is(Blocks.BELL) && level.getBlockState(AXLE).is(Blocks.LODESTONE),
				"Missing bridge machinery");
		var south=RiteTestPilot.survival(h);
		var north=RiteTestPilot.survival(h);
		var first=BossControlResponseGameTests.capture(south);
		var second=BossControlResponseGameTests.capture(north);
		var original=new LinkedHashMap<BlockPos,BlockState>();
		var deck=new LinkedHashMap<BlockPos,BlockState>();
		for (int i=1;i<=7;i++) for (int x=-2;x<=2;x++) {
			pair(h,level,original,deck,AXLE.offset(x,8-i,0),AXLE.offset(x,0,i));
			if (Math.abs(x)==2) pair(h,level,original,deck,AXLE.offset(x,8-i,-1),AXLE.offset(x,1,i));
		}
		// Restore the generated fixture for repeat test runs in this same world.
		h.runBeforeTestEnd(() -> {
			original.forEach((pos,state) -> level.setBlock(pos,state,2));
			deck.keySet().forEach(pos -> level.setBlock(pos,Blocks.AIR.defaultBlockState(),2));
		});
		stand(south,server.overworld(),OUTER);
		h.assertFalse(tap(south,SOUTH,MAIN_HAND),"Intercepted an Overworld bell");
		stand(south,level,OUTER);
		stand(north,level,INNER);
		north.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		south.setItemInHand(MAIN_HAND,new ItemStack(Items.APPLE));
		h.assertFalse(tap(south,SOUTH,MAIN_HAND),"Occupied hand");
		south.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		h.assertFalse(tap(south,SOUTH,OFF_HAND) || tap(south,NORTH,MAIN_HAND),"Offhand or distant call");
		for (var pos:new BlockPos[]{AXLE.above(),AXLE.above(7).east(2).north(),AXLE.south(7),AXLE.south(4).above(),NORTH.below()}) {
			var saved=level.getBlockState(pos);
			try {
				level.setBlock(pos,Blocks.DIAMOND_BLOCK.defaultBlockState(),2);
				tap(south,SOUTH,MAIN_HAND);
				h.assertTrue(level.getBlockState(pos).is(Blocks.DIAMOND_BLOCK),"Replaced another build at "+pos);
			} finally {
				level.setBlock(pos,saved,2);
			}
			check(h,level,original,deck,0);
		}

		for (var pos:new BlockPos[]{SOUTH,AXLE.above(),AXLE.south(7).east(2).above()}) {
			var action=pos.equals(SOUTH) ? ProtectionAction.RITUAL : ProtectionAction.TERRAIN;
			String key="larkspur_bell_claim";
			h.assertTrue(PowerProtectionAdapters.register(key,0,q -> q.level()!=level
					|| q.action()!=action || !pos.equals(q.position())),"Claim conflict");
			try {
				tap(south,SOUTH,MAIN_HAND);
				check(h,level,original,deck,0);
			} finally {
				PowerProtectionAdapters.unregister(key);
			}
		}
		for (var pos:new BlockPos[]{AXLE.south(5).below(),AXLE.above(7)}) {
			stand(north,level,pos);
			tap(south,SOUTH,MAIN_HAND);
			check(h,level,original,deck,0);
		}
		stand(north,level,INNER);
		north.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		h.assertTrue(tap(south,SOUTH,MAIN_HAND),"South bell was not intercepted");
		h.assertTrue(tap(north,NORTH,MAIN_HAND),"North bell was not intercepted");
		check(h,level,original,deck,1);
		var snag=AXLE.south(7);
		level.setBlock(snag,Blocks.DIAMOND_BLOCK.defaultBlockState(),2);
		h.startSequence().thenIdle(7).thenExecute(() -> {
			h.assertTrue(level.getBlockState(snag).is(Blocks.DIAMOND_BLOCK),"Winch ignored obstruction");
			level.setBlock(snag,Blocks.AIR.defaultBlockState(),2);
			check(h,level,original,deck,1);
			h.assertTrue(tap(north,NORTH,MAIN_HAND) && tap(south,SOUTH,MAIN_HAND),"Other bank could not resume");
			check(h,level,original,deck,2);
		}).thenIdle(29).thenExecute(() -> {
			check(h,level,original,deck,7);
			for (int i=-5;i<=10;i++) for (int x=-1;x<=1;x++) {
				var floor=AXLE.offset(x,0,i);
				var at=Vec3.atBottomCenterOf(floor.above());
				h.assertTrue(level.getBlockState(floor).isFaceSturdy(level,floor,Direction.UP)
						&& level.noCollision(south,south.getBoundingBox().move(at.subtract(south.position()))),
						"Impassable deck at "+floor);
			}
			tap(south,SOUTH,MAIN_HAND);
			tap(north,NORTH,MAIN_HAND);
			check(h,level,original,deck,7);
			h.assertTrue(first.stream().noneMatch(p -> p.content().getString().contains("last catch"))
					&& second.stream().filter(p -> p.content().getString().contains("last catch")).count()==1,
					"Duplicate or missing latch");
		}).thenSucceed();
	}

	private static void pair(GameTestHelper h,ServerLevel level,Map<BlockPos,BlockState> original,
			Map<BlockPos,BlockState> deck,BlockPos source,BlockPos destination) {
		BlockState state=level.getBlockState(source);
		h.assertTrue(!state.isAir() && level.isEmptyBlock(destination),"Wrong initial state at "+source+" or "+destination);
		original.put(source,state);
		deck.put(destination,state);
	}

	private static void check(GameTestHelper h,ServerLevel level,Map<BlockPos,BlockState> original,
			Map<BlockPos,BlockState> deck,int down) {
		var air=Blocks.AIR.defaultBlockState();
		original.forEach((p,state) -> h.assertTrue(level.getBlockState(p)==(p.getY()>105-down ? air : state),
				"Gate changed at "+p+" for phase "+down));
		deck.forEach((p,state) -> h.assertTrue(level.getBlockState(p)==(p.getZ()<=AXLE.getZ()+down ? state : air),
				"Deck changed at "+p+" for phase "+down));
	}

	private static void stand(ServerPlayer player,ServerLevel level,BlockPos floor) {
		player.teleportTo(level,floor.getX()+.5,floor.getY()+1,floor.getZ()+.5,Set.of(),0,0,false);
		player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		player.setOnGround(true);
	}

	private static boolean tap(ServerPlayer player,BlockPos pos,InteractionHand hand) {
		var hit=new BlockHitResult(Vec3.atCenterOf(pos),Direction.SOUTH,pos,false);
		return UseBlockCallback.EVENT.invoker().interact(player,player.level(),hand,hit)==InteractionResult.SUCCESS;
	}
}
