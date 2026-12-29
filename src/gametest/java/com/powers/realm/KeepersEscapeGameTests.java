package com.powers.realm;

import com.powers.PowersMod;
import com.powers.gametest.BossControlResponseGameTests;
import com.powers.gametest.RiteTestPilot;
import com.powers.player.PlayerPowers;
import com.powers.power.state.MagicShieldManager;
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
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.LinkedHashMap;
import java.util.Set;

import static com.powers.realm.KeepersEscape.COMPLETE;
import static com.powers.realm.KeepersEscape.KEEPER;
import static com.powers.realm.KeepersEscape.PLEA;
import static com.powers.realm.KeepersEscape.POPPY;
import static com.powers.realm.KeepersEscape.REFUGE;
import static com.powers.realm.KeepersEscape.SALLY;
import static com.powers.realm.KeepersEscape.STEADY;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

public final class KeepersEscapeGameTests {
	@GameTest(maxTicks=150)
	public void theKeeperFollowsOnlyHisEscort(GameTestHelper h) {
		var server=h.getLevel().getServer();
		var level=server.getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		h.assertTrue(level!=null && level.getBlockState(KEEPER).is(Blocks.BELL)
				&& level.getBlockState(REFUGE).is(Blocks.BELL) && level.getBlockState(SALLY).is(Blocks.GOLD_BLOCK),
				"Missing native rescue route");
		var a=RiteTestPilot.survival(h);
		var b=RiteTestPilot.survival(h);
		var own=BossControlResponseGameTests.capture(a);
		var other=BossControlResponseGameTests.capture(b);
		var log=PlayerPowers.get(a);
		var second=PlayerPowers.get(b);
		stand(a,server.overworld(),KEEPER.south(2).below());
		h.assertFalse(tap(a,KEEPER,MAIN_HAND),"Caught an Overworld bell");
		stand(a,level,KEEPER.south(2).below());
		stand(b,level,KEEPER.south(2).below().west());
		h.assertFalse(tap(a,KEEPER,OFF_HAND) || tap(a,REFUGE,MAIN_HAND),"Wrong hand or remote use");

		var cells=new LinkedHashMap<BlockPos,BlockState>();
		var shields=MagicShieldManager.global();
		h.runBeforeTestEnd(() -> shields.remove(a.getUUID()));
		for (int x:new int[]{925,929,933}) {
			var lever=new BlockPos(x,100,-3545);
			cells.put(lever,level.getBlockState(lever));
			cells.put(lever.south().above(),level.getBlockState(lever.south().above()));
		}
		try {
			cells.forEach((p,s)->level.setBlock(p,s.setValue(s.is(Blocks.LEVER)
					? BlockStateProperties.POWERED : BlockStateProperties.LIT,false),2));
			log.discoverRealmMemory(LarkspurSiege.COMPLETE);
			tap(a,KEEPER,MAIN_HAND);
			h.assertFalse(log.realmMemories().contains(PLEA),"Departed without the powered shield");
			cells.forEach((p,s)->level.setBlock(p,s.setValue(s.is(Blocks.LEVER)
					? BlockStateProperties.POWERED : BlockStateProperties.LIT,true),2));
			tap(b,KEEPER,MAIN_HAND);
			h.assertFalse(second.realmMemories().contains(PLEA),"Skipped siege");
			second.discoverRealmMemory(LarkspurSiege.COMPLETE);
			a.setItemInHand(MAIN_HAND,new ItemStack(Items.POPPY,2));
			tap(a,KEEPER,MAIN_HAND);
			h.assertTrue(a.getMainHandItem().getCount()==2 && !log.realmMemories().contains(PLEA),"Paid before the plea");
			for (var p:new ServerPlayer[]{a,b}) {
				p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
				h.assertTrue(tap(p,KEEPER,MAIN_HAND),"Missing bell hook");
				p.setItemInHand(MAIN_HAND,new ItemStack(Items.POPPY,2));
				tap(p,KEEPER,MAIN_HAND);
				tap(p,KEEPER,MAIN_HAND);
				h.assertTrue(PlayerPowers.get(p).realmMemories().contains(POPPY) && p.getMainHandItem().getCount()==1,"Wrong flower cost");
				p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
			}
			h.assertTrue(LarkspurGuardhouse.powered(level),"Escort drained the defence");
		} finally {
			cells.forEach((p,s)->level.setBlock(p,s,2));
		}

		stand(a,level,REFUGE.west(2));
		tap(a,REFUGE,MAIN_HAND);
		h.assertFalse(log.realmMemories().contains(COMPLETE),"Bypassed the rear gate");
		stand(a,level,SALLY.above().south());
		tap(a,SALLY,MAIN_HAND);
		a.setShiftKeyDown(true);
		String key="keeper_gold_claim";
		h.assertTrue(PowerProtectionAdapters.register(key,0,q->q.level()!=level || q.action()!=ProtectionAction.RITUAL
				|| !SALLY.equals(q.position())),"Conflicting test claim");
		try {
			tap(a,SALLY,MAIN_HAND);
			h.assertFalse(log.realmMemories().contains(STEADY),"Ignored crouching or protection");
		} finally {
			PowerProtectionAdapters.unregister(key);
		}
		tap(a,SALLY,MAIN_HAND);
		a.setShiftKeyDown(false);
		h.assertTrue(log.realmMemories().contains(STEADY) && !second.realmMemories().contains(STEADY),"Escorts were shared");
		stand(a,level,REFUGE.west(2));
		long tick=server.getTickCount();
		shields.raise(a.getUUID(),b.getUUID(),30,tick+450,true,true);
		shields.absorb(a.getUUID(),24,tick);
		tap(a,REFUGE,MAIN_HAND);
		tap(a,REFUGE,MAIN_HAND);
		var ward=shields.snapshot(a.getUUID(),tick).orElseThrow();
		h.assertTrue(log.realmMemories().contains(COMPLETE) && !second.realmMemories().contains(COMPLETE)
				&& ward.integrity()==26 && ward.maximum()==30 && ward.expiresAt()==tick+450
				&& ward.sourceOwner().equals(b.getUUID()) && ward.reflective() && ward.dark(),"Wrong ward or duplicate repair");
		h.startSequence().thenIdle(1).thenExecute(() -> {
			h.assertTrue(own.stream().anyMatch(m -> m.content().getString().contains("catch her"))
					&& other.stream().noneMatch(m -> m.content().getString().contains("catch her")),"Shared final memory");
			stand(b,level,SALLY.above().south());
			b.setShiftKeyDown(true);
			tap(b,SALLY,MAIN_HAND);
			b.setShiftKeyDown(false);
			stand(b,level,REFUGE.west(3));
			second.emptyEnergy();
			tap(b,REFUGE,MAIN_HAND);
			tap(b,REFUGE,MAIN_HAND);
			h.assertTrue(second.energy()==20 && second.realmMemories().contains(COMPLETE),"Missing or repeated fallback");
		}).thenSucceed();
	}

	private static void stand(ServerPlayer player,ServerLevel level,BlockPos feet) {
		player.teleportTo(level,feet.getX()+.5,feet.getY(),feet.getZ()+.5,Set.of(),0,0,false);
		player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		player.setOnGround(true);
	}

	private static boolean tap(ServerPlayer player,BlockPos pos,InteractionHand hand) {
		var hit=new BlockHitResult(Vec3.atCenterOf(pos),Direction.UP,pos,false);
		return UseBlockCallback.EVENT.invoker().interact(player,player.level(),hand,hit)==InteractionResult.SUCCESS;
	}
}
