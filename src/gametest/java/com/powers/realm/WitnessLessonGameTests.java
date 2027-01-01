package com.powers.realm;

import com.powers.PowersMod;
import com.powers.gametest.RiteTestPilot;
import com.powers.player.PlayerPowers;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Set;

import static com.powers.realm.WitnessLesson.DESK;
import static com.powers.realm.WitnessLesson.POST;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

public final class WitnessLessonGameTests {
	@GameTest
	public void bothRoutesKeepTheLessonPrivate(GameTestHelper h) {
		var a=RiteTestPilot.survival(h);
		var b=RiteTestPilot.survival(h);
		var first=PlayerPowers.get(a);
		var second=PlayerPowers.get(b);
		first.discoverRealmMemory(StolenFace.COMPLETE);
		for (var pos:new BlockPos[]{POST,DESK}) {
			at(a,pos);
			if (pos.equals(POST)) {
				for (var desk:new BlockPos[]{new BlockPos(-7,65,-3134),new BlockPos(-6,65,-3139)}) {
					h.assertTrue(a.level().getBlockEntity(desk) instanceof LecternBlockEntity lectern
							&& lectern.hasBook() && lectern.getBook().has(DataComponents.WRITTEN_BOOK_CONTENT),
							"Missing witness statement at "+desk);
				}
			}
			var clue=pos.equals(POST)?pos.above():pos.east().above();
			var original=a.level().getBlockState(clue);
			var mark=a.level().getBlockState(pos);
			var before=first.realmMemories();
			h.assertTrue(RealmTether.visible(a,pos),"No view of "+pos);
			tap(a,pos,OFF_HAND);
			a.setItemInHand(MAIN_HAND,Items.STICK.getDefaultInstance());
			tap(a,pos,MAIN_HAND);
			a.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
			a.level().setBlockAndUpdate(clue,Blocks.AIR.defaultBlockState());
			try { tap(a,pos,MAIN_HAND); }
			finally { a.level().setBlockAndUpdate(clue,original); }
			String key="exile_witness_test";
			h.assertTrue(PowerProtectionAdapters.register(key,0,q->q.action()!=ProtectionAction.RITUAL
					|| !clue.equals(q.position())),"Claim conflict");
			try { tap(a,pos,MAIN_HAND); }
			finally { PowerProtectionAdapters.unregister(key); }
			h.assertTrue(first.realmMemories().equals(before),"An offhand, missing clue or ward granted the lesson");
			h.assertTrue(tap(a,pos,MAIN_HAND) && tap(a,pos,MAIN_HAND) && first.realmMemories().size()==before.size()+1
					&& mark==a.level().getBlockState(pos) && original==a.level().getBlockState(clue),"Failure or duplicate at "+pos);
			h.assertTrue(WitnessLesson.learned(first.realmMemories())==pos.equals(DESK),"Wrong unlock point");
		}
		h.assertFalse(second.realmMemories().contains(WitnessLesson.LODGE)
				|| second.realmMemories().contains(WitnessLesson.CROWN),"A bystander got a clue");
		for (var pos:new BlockPos[]{DESK,POST}) {
			at(b,pos);
			h.assertTrue(tap(b,pos,MAIN_HAND),"Reverse order blocked");
		}
		h.assertFalse(WitnessLesson.learned(second.realmMemories()),"Skipped the watch");
		second.discoverRealmMemory(StolenFace.COMPLETE);
		h.assertTrue(WitnessLesson.learned(second.realmMemories()),"Reverse order incomplete");
		h.succeed();
	}

	@GameTest
	public void theGateReadsTheRiverWithoutSpillingIt(GameTestHelper h) {
		var a=RiteTestPilot.survival(h);
		var b=RiteTestPilot.survival(h);
		var pos=GreatRegister.GATE;
		at(a,pos);
		var data=PlayerPowers.get(a);
		var floor=a.level().getBlockState(pos.below());
		h.assertTrue(RealmTether.visible(a,pos) && tap(a,pos,MAIN_HAND),"Door is silent");
		a.setItemInHand(MAIN_HAND,Items.PUFFERFISH.getDefaultInstance());
		h.assertTrue(tap(a,pos,MAIN_HAND) && a.getMainHandItem().is(Items.PUFFERFISH),"A visitor lost their fish");
		var bucket=Items.WATER_BUCKET.getDefaultInstance();
		a.setItemInHand(MAIN_HAND,bucket);
		tap(a,pos,OFF_HAND);
		String key="library_gate_test";
		h.assertTrue(PowerProtectionAdapters.register(key,0,q->q.action()!=ProtectionAction.RITUAL
				|| !pos.equals(q.position())),"Claim conflict");
		try { h.assertTrue(tap(a,pos,MAIN_HAND),"Protected bucket was free to spill"); }
		finally { PowerProtectionAdapters.unregister(key); }
		h.assertFalse(data.realmMemories().contains(GreatRegister.RIVER),"A false answer counted");
		h.assertTrue(tap(a,pos,MAIN_HAND) && tap(a,pos,MAIN_HAND) && data.realmMemories().contains(GreatRegister.RIVER)
				&& !PlayerPowers.get(b).realmMemories().contains(GreatRegister.RIVER),"Riddle did not remember one solver");
		h.assertTrue(a.getMainHandItem()==bucket && bucket.is(Items.WATER_BUCKET)
				&& a.level().getBlockState(pos.below())==floor && a.level().getFluidState(pos.south()).isEmpty(),"Gate flooded");
		h.succeed();
	}

	private static void at(ServerPlayer p,BlockPos pos) {
		var realm=p.level().getServer().getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		var stand=pos.equals(POST)?pos.offset(-1,0,-2):pos.equals(DESK)?pos.west(2):pos.offset(0,-1,2);
		realm.getBlockState(pos);
		realm.getBlockState(stand);
		p.teleportTo(realm,stand.getX()+.5,stand.getY(),stand.getZ()+.5,Set.of(),0,0,false);
		p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		p.setOnGround(true);
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
	}

	private static boolean tap(ServerPlayer p,BlockPos pos,InteractionHand hand) {
		var hit=new BlockHitResult(Vec3.atCenterOf(pos),Direction.UP,pos,false);
		return UseBlockCallback.EVENT.invoker().interact(p,p.level(),hand,hit)==InteractionResult.SUCCESS;
	}
}
