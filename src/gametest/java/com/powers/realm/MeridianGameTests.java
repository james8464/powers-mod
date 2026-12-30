package com.powers.realm;

import com.powers.PowersMod;
import com.powers.gametest.RiteTestPilot;
import com.powers.player.PlayerPowers;
import com.powers.power.AmethystDampening;
import com.powers.power.travel.TravelChunkLoader;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import com.powers.realm.worldgen.Meridian.Dial;
import net.minecraft.world.damagesource.DamageSource;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Set;

import static com.powers.realm.worldgen.LastOrchard.STONE;
import static com.powers.realm.worldgen.Meridian.LANDING;
import static com.powers.realm.worldgen.MeridianOffice.DESK;
import static com.powers.realm.worldgen.WatchmakerCottage.DIAL;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

public final class MeridianGameTests {
	@GameTest
	public void aFeatherTakesTheOtherBranchOfThePendulum(GameTestHelper h) {
		var level=middleworld(h);
		var p=RiteTestPilot.survival(h);
		h.runBeforeTestEnd(()->TravelChunkLoader.cancel(level.getServer(),p.getUUID()));
		level.getChunkAt(LANDING);
		level.getChunkAt(HiddenSupper.RETURN);
		stand(p,level,DIAL.west(3).below(3),-90);
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		p.setItemInHand(OFF_HAND,new ItemStack(Items.FEATHER));
		stay(h,p,DIAL,"Walking opened the dial");
		p.setShiftKeyDown(true);
		var trip=new RosePassage(p,DIAL,p.position(),RealmTether.capture(p),RosePassage.Path.MERIDIAN);
		h.assertTrue(trip.valid(),"Clock face missing");
		p.setItemInHand(OFF_HAND,new ItemStack(Items.CLOCK));
		h.assertFalse(trip.valid(),"Swapped the feather while chunks were loading");
		p.setItemInHand(OFF_HAND,new ItemStack(Items.FEATHER));
		String claim="gallery_landing";
		h.assertTrue(PowerProtectionAdapters.register(claim,0,q->q.action()!=ProtectionAction.RITUAL
				|| !LANDING.equals(q.position())),"Claim registration");
		try { stay(h,p,DIAL,"Destination claim ignored"); }
		finally { PowerProtectionAdapters.unregister(claim); }
		cross(h,p,DIAL,LANDING);
		stay(h,p,LANDING,"Left holding feather");
		p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		cross(h,p,LANDING,HiddenSupper.RETURN);
		h.succeed();
	}

	@GameTest
	public void aMissedBellDoesNotEraseAnEarlierRingerOrSpoilTheirFriend(GameTestHelper h) {
		var room=middleworld(h);
		var one=RiteTestPilot.survival(h);
		var two=RiteTestPilot.survival(h);
		var data=PlayerPowers.get(one);
		stand(one,room,DESK.south(2),180);
		one.setItemInHand(MAIN_HAND,new ItemStack(Items.COMPASS));
		h.assertFalse(tap(one,DESK,MAIN_HAND,Direction.SOUTH),"WorldEdit navigation tool must pass through");
		for (var p:new ServerPlayer[]{one,two}) p.setItemInHand(MAIN_HAND,new ItemStack(Items.FEATHER));
		stand(one,room,DESK.south(2),180);
		h.assertTrue(tap(one,DESK,MAIN_HAND,Direction.SOUTH),"No ledger");
		stand(one,room,STONE.west(2).below(),-90);
		h.assertTrue(tap(one,STONE,MAIN_HAND,Direction.WEST) && !data.realmMemories().contains(MeridianTrial.LEARNED),"Early lesson");
		ring(h,room,one,Dial.WEST);
		h.assertTrue(data.realmMemories().isEmpty(),"Wrong start");
		one.getInventory().setItem(9,Items.AMETHYST_SHARD.getDefaultInstance());
		ring(h,room,one,Dial.SOUTH);
		h.assertTrue(data.realmMemories().isEmpty(),"Dampened player rang bell");
		one.getInventory().setItem(9,ItemStack.EMPTY);
		AmethystDampening.update(one);
		ring(h,room,one,Dial.SOUTH);
		ring(h,room,one,Dial.SOUTH);
		ring(h,room,one,Dial.EAST);
		ring(h,room,two,Dial.WEST);
		h.assertTrue(MeridianTrial.next(data.realmMemories())==1 && PlayerPowers.get(two).realmMemories().isEmpty(),"Shared cue");
		ring(h,room,two,Dial.SOUTH);
		ring(h,room,one,Dial.WEST);
		ring(h,room,one,Dial.EAST);
		ring(h,room,one,Dial.NORTH);
		h.assertTrue(MeridianTrial.next(data.realmMemories())==4 && !data.realmMemories().contains(MeridianTrial.LEARNED),"Need stone");
		stand(one,room,STONE.west(2).below(),-90);
		h.assertFalse(tap(one,STONE,OFF_HAND,Direction.WEST) || data.realmMemories().contains(MeridianTrial.LEARNED),"Wrong hand");
		tap(one,STONE,MAIN_HAND,Direction.WEST);
		tap(one,STONE,MAIN_HAND,Direction.WEST);
		h.assertTrue(data.realmMemories().contains(MeridianTrial.LEARNED) && data.realmMemories().size()==5,"Stone unreachable");
		h.assertTrue(MeridianTrial.next(PlayerPowers.get(two).realmMemories())==1,"Both players learned it");
		h.succeed();
	}

	private static void ring(GameTestHelper h,ServerLevel level,ServerPlayer p,Dial dial) {
		level.getChunkAt(dial.bell);
		var front=dial.side.getOpposite();
		stand(p,level,dial.bell.relative(front,3).below(),dial.side.toYRot());
		h.assertTrue(tap(p,dial.bell,MAIN_HAND,front),"Bell unreachable at "+dial.bell+" / "+level.getBlockState(dial.bell)+" log="+PlayerPowers.get(p).realmMemories());
	}

	@GameTest
	public void aFeatherCatchesOneFallWithoutSpendingTheRemainingSeconds(GameTestHelper h) {
		var p=RiteTestPilot.survival(h);
		var level=h.getLevel();
		h.runBeforeTestEnd(()->BorrowedSeconds.clear(level.getServer()));
		stand(p,level,h.absolutePos(new BlockPos(3,3,3)),0);
		p.setItemInHand(OFF_HAND,new ItemStack(Items.CLOCK));
		p.setItemInHand(MAIN_HAND,new ItemStack(Items.FEATHER));
		p.setShiftKeyDown(true);
		var data=PlayerPowers.get(p);
		data.discoverRealmMemory(BorrowedSeconds.LEARNED);
		cast(p);
		h.assertTrue(data.cooldownReadyAt(BorrowedSeconds.READY)==0,"Untrained cast spent a minute");
		data.discoverRealmMemory(MeridianTrial.LEARNED);
		cast(p);
		damage(h,p,p.damageSources().generic(),true);
		damage(h,p,p.damageSources().fall(),false);
		cast(p);
		damage(h,p,p.damageSources().fall(),true);
		damage(h,p,p.damageSources().onFire(),false);
		h.assertTrue(data.cooldownReadyAt(BorrowedSeconds.READY)==level.getGameTime()+1200,"Clock cooldown");
		h.succeed();
	}

	private static void cast(ServerPlayer p) {
		UseItemCallback.EVENT.invoker().interact(p,p.level(),MAIN_HAND);
	}

	@GameTest
	public void aGiftedLandingNeedsConsentAndCanBeSmothered(GameTestHelper h) {
		var p=RiteTestPilot.survival(h);
		var ally=RiteTestPilot.survival(h);
		var level=h.getLevel();
		h.runBeforeTestEnd(()->BorrowedSeconds.clear(level.getServer()));
		var feet=h.absolutePos(new BlockPos(3,3,3));
		stand(p,level,feet,-90);
		stand(ally,level,feet.east(2),90);
		p.setItemInHand(MAIN_HAND,new ItemStack(Items.CLOCK));
		p.setItemInHand(OFF_HAND,new ItemStack(Items.FEATHER));
		PlayerPowers.get(p).discoverRealmMemory(MeridianTrial.LEARNED);
		p.setShiftKeyDown(true);
		lend(p,ally);
		damage(h,ally,ally.damageSources().fall(),true);
		ally.setShiftKeyDown(true);
		lend(p,ally);
		damage(h,ally,ally.damageSources().wither(),true);
		damage(h,ally,ally.damageSources().fall(),false);
		damage(h,ally,ally.damageSources().fall(),true);
		var data=PlayerPowers.get(p);
		data.setCooldown(BorrowedSeconds.READY,0);
		lend(p,ally);
		h.assertTrue(data.cooldownReadyAt(BorrowedSeconds.READY)>0,"Could not renew");
		ally.getInventory().setItem(9,Items.AMETHYST_SHARD.getDefaultInstance());
		AmethystDampening.update(ally);
		damage(h,ally,ally.damageSources().fall(),true);
		h.succeed();
	}

	private static void damage(GameTestHelper h,ServerPlayer p,DamageSource source,boolean expected) {
		// Probe each source independently of the previous vanilla hit in this tick.
		p.setInvulnerableTime(0);
		p.damageCooldownTime=0;
		float health=p.getHealth();
		var hit=p.hurtServer(p.level(),source,2);
		h.assertTrue(hit==expected && (expected ? p.getHealth()<health : p.getHealth()==health),
				"Wrong health change from "+source+" (expected damage "+expected+")");
	}

	private static void lend(ServerPlayer p,ServerPlayer ally) {
		UseEntityCallback.EVENT.invoker().interact(p,p.level(),MAIN_HAND,ally,null);
	}

	private static ServerLevel middleworld(GameTestHelper h) {
		return h.getLevel().getServer().getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
	}

	private static void stand(ServerPlayer p,ServerLevel level,BlockPos feet,float yaw) {
		level.getChunkAt(feet);
		p.teleportTo(level,feet.getX()+.5,feet.getY(),feet.getZ()+.5,Set.of(),yaw,3,false);
		p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		p.setOnGround(true);
		p.setShiftKeyDown(false);
	}

	private static boolean tap(ServerPlayer p,BlockPos pos,InteractionHand hand,Direction side) {
		var hit=new BlockHitResult(Vec3.atCenterOf(pos).relative(side,.5),side,pos,false);
		return UseBlockCallback.EVENT.invoker().interact(p,p.level(),hand,hit)==InteractionResult.SUCCESS;
	}

	private static void stay(GameTestHelper h,ServerPlayer p,BlockPos pos,String reason) {
		var start=p.position();
		tap(p,pos,MAIN_HAND,Direction.UP);
		h.assertTrue(start.equals(p.position()),reason);
	}

	private static void cross(GameTestHelper h,ServerPlayer p,BlockPos from,BlockPos to) {
		h.assertTrue(tap(p,from,MAIN_HAND,from.equals(DIAL)?Direction.WEST:Direction.UP) && to.above().equals(p.blockPosition()),
				"Wrong landing from "+from+" at "+p.position());
		p.setOnGround(true);
		p.setShiftKeyDown(false);
	}
}
