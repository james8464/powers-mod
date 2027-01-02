package com.powers.realm;

import com.powers.PowersMod;
import com.powers.gametest.RiteTestPilot;
import com.powers.player.PlayerPowers;
import com.powers.power.AmethystDampening;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import com.powers.realm.worldgen.Sunrefuge;
import com.powers.realm.worldgen.ImpactBasin;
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

	@GameTest(maxTicks=300)
	public void onlyTheReturningRescuerCanShareFireCover(GameTestHelper h) {
		var l=refuge(h);
		var p=RiteTestPilot.survival(h);
		var other=RiteTestPilot.survival(h);
		var data=PlayerPowers.get(p);
		var dock=ImpactBasin.DOCK;
		var home=Sunrefuge.LANDING;
		for (var pos:new BlockPos[]{dock,home,ImpactBasin.BASIN,ImpactBasin.SEAT}) l.getChunkAt(pos);
		stand(p,l,home.above());
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		p.setItemInHand(OFF_HAND,Items.CLOCK.getDefaultInstance());
		h.assertTrue(tap(p,home),"The landing did not intercept the clock "+p.blockPosition());
		h.assertTrue(p.blockPosition().equals(home.above()),"Skipped the night watch "+p.position());
		data.discoverRealmMemory(RefugeBell.HOME);
		h.assertTrue(tap(p,home) && p.blockPosition().equals(dock.above()),"Missed the ferry "+p.position());
		for (int z=-64;z<=74;z++) {
			int y=z<0?80+Math.clamp((-z-4)/2,0,12):80+Math.clamp((z-9)/2,0,16);
			var floor=new BlockPos(-3200,y,3520+z);
			l.getChunkAt(floor);
			h.assertFalse(l.getBlockState(floor).isAir(),"No floor "+floor);
			for (int i=1;i<=2;i++) h.assertTrue(l.getBlockState(floor.above(i)).isAir(),"Blocked at "+floor.above(i));
		}
		stand(p,l,ImpactBasin.SEAT.south());
		h.assertTrue(tap(p,ImpactBasin.SEAT) && !data.realmMemories().contains(RefugeBell.CROWN),"Skipped survivor");
		stand(p,l,ImpactBasin.BASIN.east());
		p.setItemInHand(OFF_HAND,Items.AMETHYST_SHARD.getDefaultInstance());
		tap(p,ImpactBasin.BASIN);
		h.assertFalse(data.realmMemories().contains(RefugeBell.WATER),"Amethyst bypassed");
		p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		AmethystDampening.update(p);
		h.assertTrue(tap(p,ImpactBasin.BASIN) && data.realmMemories().contains(RefugeBell.WATER),"No rescue "+l.getBlockState(ImpactBasin.BASIN)+" ready="+TideKeeper.ready(p,ImpactBasin.BASIN)+" visible="+RealmTether.visible(p,ImpactBasin.BASIN));
		stand(p,l,ImpactBasin.SEAT.south());
		h.assertTrue(tap(p,ImpactBasin.SEAT) && data.realmMemories().contains(RefugeBell.CROWN)
				&& !data.realmMemories().contains(RefugeBell.FIRE),"Missing helmet or early reward");
		stand(p,l,dock.above());
		h.assertTrue(tap(p,dock) && p.blockPosition().equals(home.above()) && data.realmMemories().contains(RefugeBell.FIRE),"No return");
		stand(p,l,BELL.offset(0,-1,2));
		stand(other,l,BELL.offset(1,-1,2));
		p.setShiftKeyDown(true);
		other.setShiftKeyDown(true);
		other.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		other.igniteForSeconds(5);
		h.assertTrue(tap(p,BELL) && p.hasEffect(MobEffects.FIRE_RESISTANCE) && other.hasEffect(MobEffects.FIRE_RESISTANCE)
				&& !other.isOnFire() && !PlayerPowers.get(other).realmMemories().contains(RefugeBell.FIRE),"Fire cover or ownership");
		h.succeed();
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
