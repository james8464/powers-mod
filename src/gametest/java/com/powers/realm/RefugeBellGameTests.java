package com.powers.realm;

import com.powers.PowersMod;
import com.powers.gametest.RiteTestPilot;
import com.powers.player.PlayerPowers;
import com.powers.power.AmethystDampening;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import com.powers.realm.worldgen.Sunrefuge;
import com.powers.testing.TestingOverrides;
import java.util.Set;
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
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignTextSlot;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import static com.powers.realm.worldgen.SunrefugeCourt.THRONE;
import static com.powers.realm.worldgen.SunrefugeWatch.BELL;
import static com.powers.realm.worldgen.SunrefugeWatch.LEDGER;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

public final class RefugeBellGameTests {
	private static boolean tap(ServerPlayer p,BlockPos pos) {
		var hit=new BlockHitResult(Vec3.atCenterOf(pos),Direction.SOUTH,pos,false);
		return UseBlockCallback.EVENT.invoker().interact(p,p.level(),MAIN_HAND,hit)==InteractionResult.SUCCESS;
	}

	private static ServerLevel refuge(GameTestHelper h) {
		var level=h.getLevel().getServer().getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		for (var pos:new BlockPos[]{Sunrefuge.FORK,LEDGER,BELL,THRONE}) level.getChunkAt(pos);
		return level;
	}

	private static void stand(ServerPlayer p,ServerLevel level,BlockPos feet) {
		level.getChunkAt(feet);
		p.teleportTo(level,feet.getX()+.5,feet.getY(),feet.getZ()+.5,Set.of(),180,0,false);
		p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		p.setOnGround(true);
	}

	@GameTest
	public void bothNamesMustBeReadBeforeTheWatchTakesBread(GameTestHelper h) {
		var l=refuge(h);
		for (int s:new int[]{-1,1}) {
			var pos=Sunrefuge.FORK.offset(s,s<0?4:3,-3);
			l.getChunkAt(pos);
			h.assertTrue(l.getBlockEntity(pos) instanceof SignBlockEntity sign && sign.isWaxed()
					&& sign.getText(SignTextSlot.FRONT).getMessages(false).get(1).getString()
					.equals(s<0?"King's Castle":"Town Square"),"Blank or unwaxed board "+pos);
		}
		var p=RiteTestPilot.survival(h);
		var data=PlayerPowers.get(p);
		stand(p,l,THRONE.east());
		var bread=new ItemStack(Items.BREAD,3);
		p.setItemInHand(MAIN_HAND,bread);
		h.assertTrue(tap(p,THRONE) && bread.getCount()==3 && !data.realmMemories().contains(RefugeBell.HOME),"Skipped roll");
		stand(p,l,LEDGER.south(2));
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		p.setItemInHand(OFF_HAND,Items.AMETHYST_SHARD.getDefaultInstance());
		tap(p,LEDGER);
		h.assertFalse(data.realmMemories().contains(RefugeBell.READ),"Amethyst bypassed");
		p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		AmethystDampening.update(p);
		h.assertTrue(tap(p,LEDGER) && data.realmMemories().contains(RefugeBell.READ),"Could not read the roll");
		stand(p,l,THRONE.east());
		p.setItemInHand(MAIN_HAND,Items.BREAD.getDefaultInstance());
		tap(p,THRONE);
		h.assertFalse(data.realmMemories().contains(RefugeBell.HOME),"One loaf fed both people");
		p.setItemInHand(MAIN_HAND,bread);
		String key="refuge_gold";
		h.assertTrue(PowerProtectionAdapters.register(key,0,q->q.action()!=ProtectionAction.RITUAL || !THRONE.equals(q.position())),"Claim");
		try {
			tap(p,THRONE);
			h.assertTrue(bread.getCount()==3 && !data.realmMemories().contains(RefugeBell.HOME),"Took bread through a claim");
		} finally { PowerProtectionAdapters.unregister(key); }
		h.assertTrue(tap(p,THRONE) && data.realmMemories().contains(RefugeBell.HOME) && bread.getCount()==1,"Payment failed");
		bread.grow(2);
		tap(p,THRONE);
		h.assertTrue(bread.getCount()==3,"Took a second payment");
		h.succeed();
	}

	@GameTest
	public void aCrouchedStrangerCanAcceptCoverButCannotBorrowTheBell(GameTestHelper h) {
		var l=refuge(h);
		var p=RiteTestPilot.survival(h);
		var friend=RiteTestPilot.survival(h);
		var guest=RiteTestPilot.survival(h);
		for (var who:new ServerPlayer[]{p,friend,guest}) {
			stand(who,l,BELL.offset(who==p?0:who==friend?-1:1,-1,2));
			who.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
			who.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		}
		var data=PlayerPowers.get(p);
		friend.setShiftKeyDown(true);
		h.assertFalse(tap(friend,BELL) || friend.hasEffect(MobEffects.RESISTANCE),"Bypassed the lesson");
		data.discoverRealmMemory(RefugeBell.HOME);
		h.assertFalse(tap(p,BELL),"Intercepted vanilla bell");
		p.setShiftKeyDown(true);
		h.assertTrue(tap(p,BELL) && p.hasEffect(MobEffects.RESISTANCE) && friend.hasEffect(MobEffects.RESISTANCE)
				&& !guest.hasEffect(MobEffects.RESISTANCE),"Missed a listener or recruited a stranger");
		p.removeEffect(MobEffects.RESISTANCE);
		friend.removeEffect(MobEffects.RESISTANCE);
		h.assertFalse(tap(p,BELL) || p.hasEffect(MobEffects.RESISTANCE),"Repeated before recovery");
		data.clearCooldown(RefugeBell.RECOVERY);
		friend.setItemInHand(MAIN_HAND,Items.AMETHYST_SHARD.getDefaultInstance());
		h.assertTrue(tap(p,BELL) && !friend.hasEffect(MobEffects.RESISTANCE),"A warded listener received cover");
		TestingOverrides.setUnrestricted(p.getUUID(),true);
		try {
			h.assertTrue(tap(p,BELL),"Testing retained cooldown");
			p.setItemInHand(OFF_HAND,Items.STICK.getDefaultInstance());
			h.assertFalse(tap(p,BELL),"Occupied off hand rang bell");
		} finally { TestingOverrides.clear(p.getUUID()); }
		p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		data.clearCooldown(RefugeBell.RECOVERY);
		p.removeEffect(MobEffects.RESISTANCE);
		var feet=h.absolutePos(new BlockPos(2,6,4));
		var local=feet.north(2).above();
		var home=h.getLevel();
		home.setBlockAndUpdate(local.below(),Blocks.STONE.defaultBlockState());
		home.setBlockAndUpdate(local,Blocks.BELL.defaultBlockState());
		stand(p,home,feet);
		p.setShiftKeyDown(true);
		h.assertTrue(tap(p,local) && p.hasEffect(MobEffects.RESISTANCE),"A village bell refused the learned skill");
		h.succeed();
	}
}
