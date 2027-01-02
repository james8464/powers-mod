package com.powers.realm;

import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.phys.EntityHitResult;
import com.powers.PowersMod;
import com.powers.PowersBlocks;
import com.powers.power.AmethystDampening;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import com.powers.realm.worldgen.ScarletWood;
import com.powers.realm.worldgen.ScarletStudy;
import com.powers.realm.worldgen.ScarletLodge;
import com.powers.realm.worldgen.UnionBunker;
import com.powers.gametest.RiteTestPilot;
import com.powers.player.PlayerPowers;
import com.powers.power.travel.TravelChunkLoader;
import com.powers.realm.worldgen.Meridian.Dial;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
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
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Set;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.LeverBlock;

import static com.powers.realm.worldgen.UnionCamp.BELL;
import static com.powers.realm.worldgen.UnionCity.LANDING;
import static com.powers.realm.worldgen.UnionKeep.COUNCIL;
import static com.powers.realm.worldgen.UnionWall.MARKER;
import static com.powers.realm.worldgen.UnionSluice.SWITCH;
import static com.powers.realm.worldgen.WatchmakerCottage.DIAL;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

public final class UnionWatchGameTests {
	@GameTest
	public void skyVaultCarriesTimeOnlyToWillingCallers(GameTestHelper h) {
		var level=middleworld(h);
		var p=RiteTestPilot.survival(h);
		var ally=RiteTestPilot.survival(h);
		var stone=BorrowedSeconds.VAULT;
		stand(p,level,stone.south(2),180);
		var data=PlayerPowers.get(p);
		p.setItemInHand(MAIN_HAND,new ItemStack(Items.CLOCK));
		h.assertTrue(tap(p,stone,MAIN_HAND,Direction.SOUTH),"Vault stone missing");
		h.assertFalse(data.realmMemories().contains(BorrowedSeconds.RELAY),"Skipped lessons");
		data.discoverRealmMemory(BorrowedSeconds.LEARNED);
		data.discoverRealmMemory(WardMask.MEMORY);
		tap(p,stone,MAIN_HAND,Direction.SOUTH);
		h.assertTrue(data.realmMemories().contains(BorrowedSeconds.RELAY),"Clock failed to attune");
		for(int z=1;z<=46;z++) {
			var feet=stone.south(z);
			h.assertTrue(level.getBlockState(feet.below()).isFaceSturdy(level,feet.below(),Direction.UP),"Floor "+feet);
			h.assertTrue(level.getBlockState(feet).isAir() && level.getBlockState(feet.above()).isAir(),"Blocked "+feet);
		}
		stand(ally,level,stone.south(36),180);
		ally.setItemInHand(OFF_HAND,new ItemStack(Items.REDSTONE));
		p.setItemInHand(MAIN_HAND,new ItemStack(Items.COMPASS));
		p.setItemInHand(OFF_HAND,new ItemStack(Items.CLOCK));
		p.setShiftKeyDown(true);
		var use=UseItemCallback.EVENT.invoker();
		var decay=level.damageSources().wither();
		use.interact(p,level,MAIN_HAND);
		h.assertFalse(BorrowedSeconds.holds(ally,decay),"No consent");
		ally.setShiftKeyDown(true);
		use.interact(p,level,MAIN_HAND);
		h.assertTrue(BorrowedSeconds.holds(ally,decay),"No distant stay");
		h.assertFalse(BorrowedSeconds.holds(ally,level.damageSources().fall()),"Gave a free Last Chime");
		h.assertTrue(data.cooldownReadyAt(BorrowedSeconds.READY)>level.getGameTime(),"Clock not spent");
		// The truce would mask a broken damage hook. Repeat in an ordinary survival world.
		var field=h.getLevel();
		var spot=h.absolutePos(new BlockPos(2,3,2));
		stand(p,field,spot,0);
		stand(ally,field,spot.south(32),180);
		p.setShiftKeyDown(true);
		ally.setShiftKeyDown(true);
		h.assertFalse(BorrowedSeconds.holds(ally,field.damageSources().wither()),"Crossed dimensions with a stay");
		data.setCooldown(BorrowedSeconds.READY,0);
		use.interact(p,field,MAIN_HAND);
		float health=ally.getHealth();
		ally.setInvulnerableTime(0);
		ally.damageCooldownTime=0;
		h.assertFalse(ally.hurtServer(field,field.damageSources().wither(),2),"Wither reached the caller");
		ally.setInvulnerableTime(0);
		ally.damageCooldownTime=0;
		h.assertTrue(ally.getHealth()==health && ally.hurtServer(field,field.damageSources().fall(),2)
				&& ally.getHealth()<health,"Fresh fall must bypass the relay");
		h.succeed();
	}

	@GameTest
	public void vacantChairPrioritisesWoundsWithoutBreakingConsent(GameTestHelper h) {
		var level=middleworld(h);
		var p=RiteTestPilot.survival(h);
		var near=RiteTestPilot.survival(h);
		var far=RiteTestPilot.survival(h);
		var desk=WatchSignal.DESK;
		stand(p,level,desk.south(2),180);
		stand(near,level,desk.south(4),180);
		stand(far,level,desk.south(10),180);
		var data=PlayerPowers.get(p);
		p.setItemInHand(MAIN_HAND,new ItemStack(Items.PAPER));
		h.assertTrue(tap(p,desk,MAIN_HAND,Direction.SOUTH),"Missing register");
		h.assertFalse(data.realmMemories().contains(WatchSignal.CALL),"Skipped pursuit");
		data.discoverRealmMemory(TowerPursuit.MEMORY);
		tap(p,desk,MAIN_HAND,Direction.SOUTH);
		h.assertTrue(data.realmMemories().contains(WatchSignal.CALL),"Could not read register");
		p.setItemInHand(MAIN_HAND,new ItemStack(Items.COMPASS));
		for(var player:java.util.List.of(p,near,far)) {
			player.setShiftKeyDown(true);
			player.setItemInHand(OFF_HAND,new ItemStack(Items.REDSTONE));
		}
		far.setHealth(3);
		h.assertTrue(WatchSignal.answer(p)==near,"Ordinary compass changed");
		p.setItemInHand(OFF_HAND,new ItemStack(Items.REDSTONE_TORCH));
		h.assertTrue(WatchSignal.answer(p)==far,"Missed urgent call");
		var result=net.fabricmc.fabric.api.event.player.UseItemCallback.EVENT.invoker().interact(p,level,MAIN_HAND);
		h.assertTrue(result==InteractionResult.SUCCESS && data.cooldownReadyAt("powers:scarlet_watch")>level.getGameTime(),"No reading");
		far.setShiftKeyDown(false);
		h.assertTrue(WatchSignal.answer(p)==near,"Consent ignored");
		var use=net.fabricmc.fabric.api.event.player.UseEntityCallback.EVENT.invoker();
		var suit=new ItemStack(Items.IRON_CHESTPLATE);
		var charge=com.powers.PowersDataComponents.HEART_CHARGES;
		suit.set(charge,2);
		p.setItemSlot(EquipmentSlot.CHEST,suit);
		p.setItemSlot(EquipmentSlot.HEAD,new ItemStack(Items.IRON_HELMET));
		p.setItemSlot(EquipmentSlot.LEGS,new ItemStack(Items.IRON_LEGGINGS));
		p.setItemSlot(EquipmentSlot.FEET,new ItemStack(Items.IRON_BOOTS));
		near.addEffect(new MobEffectInstance(MobEffects.WITHER,200));
		near.addEffect(new MobEffectInstance(MobEffects.POISON,200));
		use.interact(p,level,MAIN_HAND,near,null);
		h.assertTrue(near.hasEffect(MobEffects.WITHER),"Bypassed compass cooldown");
		data.setCooldown("powers:scarlet_watch",0);
		near.setShiftKeyDown(false);
		use.interact(p,level,MAIN_HAND,near,null);
		h.assertTrue(near.hasEffect(MobEffects.WITHER),"Treated without consent");
		near.setShiftKeyDown(true);
		use.interact(p,level,MAIN_HAND,near,null);
		h.assertTrue(!near.hasEffect(MobEffects.WITHER) && near.hasEffect(MobEffects.POISON)
				&& suit.getOrDefault(charge,0)==1,"Expected only Wither to be drawn into a single fuse");
		data.setCooldown("powers:scarlet_watch",0);
		use.interact(p,level,MAIN_HAND,near,null);
		h.assertTrue(suit.getOrDefault(charge,0)==1,"Spent a second fuse on a healthy target");
		h.succeed();
	}

	@GameTest
	public void greenCouncilSharesTheKeeperGiftButOnlyTheCallerHoldsTheTide(GameTestHelper h) {
		var level=middleworld(h);
		for (int step=0;step<127;step++) {
			var feet=step<89 ? new BlockPos(1511+step,70,-1492) : new BlockPos(1579,70,-1493-(step-89));
			level.getChunkAt(feet);
			h.assertTrue(level.getBlockState(feet.below()).isFaceSturdy(level,feet.below(),Direction.UP)
					&& level.getBlockState(feet).isAir() && level.getBlockState(feet.above()).isAir(),"Blocked "+feet);
		}
		var p=RiteTestPilot.survival(h);
		var other=RiteTestPilot.survival(h);
		var data=PlayerPowers.get(p);
		for (int round=0;round<3;round++) {
			if (round==1) data.discoverRealmMemory(BorrowedSeconds.LEARNED);
			stand(p,level,TideKeeper.BREAKER.south(2),180);
			p.setItemInHand(MAIN_HAND,new ItemStack(Items.CLOCK));
			h.assertTrue(tap(p,TideKeeper.BREAKER,MAIN_HAND,Direction.SOUTH),"Missing north stone");
			h.assertTrue(p.getMainHandItem().is(Items.CLOCK),"Clock lost");
			for(var actor:java.util.List.of(other,p)) {
				stand(actor,level,TideKeeper.COUNCIL.west(2),-90);
				actor.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
				h.assertTrue(tap(actor,TideKeeper.COUNCIL,MAIN_HAND,Direction.WEST),"Missing lectern");
				h.assertTrue(actor.getMainHandItem().is(com.powers.PowersItems.GREEN_CRYSTAL)==(actor==p && round==1),"Incorrect gift "+round);
			}
		}
		h.assertTrue(data.realmMemories().contains(TideKeeper.GIFT),"Separate keeper records");
		h.succeed();
	}

	@GameTest(maxTicks=240)
	public void templePlatesRequireAllSevenAndReturnTheCrystalInHand(GameTestHelper h) {
		var level=middleworld(h);
		var p=RiteTestPilot.survival(h);
		var bag=p.getInventory();
		var star=new ItemStack(Items.NETHER_STAR,2);
		var press=com.powers.realm.worldgen.PrismBench.PAD;
		stand(p,level,press.above(),180);
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		p.setItemInHand(OFF_HAND,star);
		var trip=new RosePassage(p,press,p.position(),RealmTether.capture(p),RosePassage.Path.LAST_MOUNTAIN);
		h.assertFalse(trip.valid(),"Star alone");
		for (var k:ColourKingdom.ALL) bag.setItem(9+k.ordinal(),new ItemStack(KingdomAnswers.stone(k)));
		h.assertTrue(trip.valid(),"No route for seven crystals");
		h.runBeforeTestEnd(()->TravelChunkLoader.cancel(level.getServer(),p.getUUID()));
		var valley=com.powers.realm.worldgen.LastMountain.LANDING;
		level.getChunkAt(valley);
		cross(h,p,press,valley);
		p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		for (var k:ColourKingdom.ALL) {
			var plate=com.powers.realm.worldgen.HeroEngine.socket(k).above();
			stand(p,level,plate.offset(1,0,1),135);
			int slot=9+k.ordinal();
			p.setItemInHand(MAIN_HAND,bag.getItem(slot));
			bag.setItem(slot,ItemStack.EMPTY);
			h.assertTrue(tap(p,plate,MAIN_HAND,Direction.UP),"No plate "+k);
			h.assertTrue(p.getMainHandItem().is(KingdomAnswers.stone(k)),"Deposited colour");
			bag.setItem(slot,p.getMainHandItem());
			p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		}
		stand(p,level,LastMantle.SEAT.above(),0);
		p.setItemInHand(MAIN_HAND,star);
		var last=bag.removeItemNoUpdate(15);
		tap(p,LastMantle.SWITCH,MAIN_HAND,Direction.UP);
		h.assertTrue(p.getMainHandItem().is(Items.NETHER_STAR),"Paid without Violet");
		bag.setItem(15,last);
		tap(p,LastMantle.SWITCH,MAIN_HAND,Direction.UP);
		h.assertTrue(p.getMainHandItem().is(com.powers.PowersItems.RAINBOW_CRYSTAL),"No fused crystal");
		h.assertTrue(bag.getItem(9).is(Items.NETHER_STAR) && bag.getItem(9).getCount()==1,"Lost spare star");
		for (int i=10;i<=15;i++) h.assertTrue(bag.getItem(i).isEmpty(),"Unspent colour "+i);
		h.succeed();
	}

	@GameTest(maxTicks=600)
	public void firstHourGroveWindsOnlyAfterVictoryAndExpires(GameTestHelper h) {
		var level=middleworld(h);
		var p=RiteTestPilot.survival(h);
		var wound=com.powers.realm.worldgen.LastScar.WOUND;
		var arch=com.powers.realm.worldgen.DawnShore.ARCH;
		var grove=com.powers.realm.worldgen.DawnShore.GROVE;
		level.getChunkAt(wound.north());
		level.getChunkAt(grove);
		stand(p,level,wound.west(2).above(),-90);
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		p.setItemInHand(OFF_HAND,new ItemStack(Items.CLOCK));
		h.assertFalse(FirstHour.intact(p,wound,RosePassage.Path.HOUR_GROVE),"Skipped the echo");
		PlayerPowers.get(p).discoverRealmMemory(LastStand.WON);
		h.assertTrue(TideKeeper.ready(p,wound) && FerrymanGuard.present(p),"Blocked scar");
		h.assertTrue(new RosePassage(p,wound,p.position(),RealmTether.capture(p),RosePassage.Path.HOUR_GROVE).valid(),
				"Invalid source "+level.getBlockState(p.blockPosition().below())+" "+p.getMainHandItem());
		h.assertTrue(RealmTether.landing(p,grove,net.minecraft.world.level.block.Blocks.LODESTONE)!=null,"No landing");
		h.assertTrue(tap(p,wound,MAIN_HAND,Direction.UP),"No outbound passage");
		h.runAfterDelay(50,()->{
			h.assertTrue(p.distanceToSqr(Vec3.atBottomCenterOf(grove.above()))<5,"Wrong grove "+p.position());
			stand(p,level,grove.above(),180);
			p.setItemInHand(MAIN_HAND,p.getOffhandItem());
			p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
			level.getChunkAt(arch);
			tap(p,grove,MAIN_HAND,Direction.UP);
			p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
			h.assertTrue(FirstHour.intact(p,arch,RosePassage.Path.FIRST_HOUR),"No dial");
			h.runAfterDelay(410,()->{
				h.assertFalse(FirstHour.intact(p,arch,RosePassage.Path.FIRST_HOUR),"Rift stayed open");
				h.succeed();
			});
		});
	}

	@GameTest(maxTicks=500)
	public void firstHourCrossingKeepsBothPacksAndOnlyClosesForTheTraveller(GameTestHelper h) {
		var level=middleworld(h);
		var p=RiteTestPilot.survival(h);
		var friend=RiteTestPilot.survival(h);
		var scar=com.powers.realm.worldgen.DawnShore.ARCH;
		var path=RosePassage.Path.FIRST_HOUR;
		var data=PlayerPowers.get(p);
		var crystal=new ItemStack(com.powers.PowersItems.RAINBOW_CRYSTAL);
		var clock=new ItemStack(Items.CLOCK);
		var spark=FirstHour.SPARK;
		var shore=FirstHour.SHORE;
		level.getChunkAt(scar.north());
		level.getChunkAt(shore);
		stand(p,level,scar.south(2).above(),180);
		p.setItemInHand(MAIN_HAND,clock);
		tap(p,scar,MAIN_HAND,Direction.UP);
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		data.discoverRealmMemory(LastStand.WON);
		h.assertFalse(FirstHour.intact(p,scar,path),"Clock wound before victory");
		p.setItemInHand(MAIN_HAND,clock);
		tap(p,scar,MAIN_HAND,Direction.UP);
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		p.getInventory().setItem(12,clock);
		p.setItemInHand(OFF_HAND,crystal);
		h.assertFalse(FirstHour.intact(p,scar,path),"Carried an exposed relic through time");
		p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		p.getInventory().setItem(13,crystal);
		stand(friend,level,spark.south(2).above(),180);
		PlayerPowers.get(friend).discoverRealmMemory(LastStand.WON);
		friend.setItemInHand(MAIN_HAND,crystal.copy());
		tap(friend,spark,MAIN_HAND,Direction.UP);
		h.assertFalse(PlayerPowers.get(friend).realmMemories().contains(FirstHour.CLOSED),"Walking in completed the loop");
		friend.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		h.assertFalse(FirstHour.intact(friend,scar,path),"A stranger borrowed the rift");
		h.assertTrue(FirstHour.intact(p,scar,path),"Clock did not wind");
		tap(p,scar,MAIN_HAND,Direction.UP);
		h.runAfterDelay(45,()->{
			h.assertTrue(p.distanceToSqr(Vec3.atBottomCenterOf(shore.above()))<5,"Wrong shore "+p.position());
			h.assertFalse(FirstHour.intact(p,scar,path),"Arrival kept the rift open");
			h.assertTrue(p.getInventory().getItem(12)==clock && p.getInventory().getItem(13)==crystal,"Lost inventory");
			stand(p,level,spark.south(2).above(),180);
			tap(p,spark,MAIN_HAND,Direction.UP);
			h.assertFalse(data.realmMemories().contains(FirstHour.CLOSED),"Lit without crystal");
			p.setItemInHand(MAIN_HAND,p.getInventory().removeItemNoUpdate(13));
			tap(p,spark,MAIN_HAND,Direction.UP);
			tap(p,spark,MAIN_HAND,Direction.UP);
			h.assertTrue(data.realmMemories().stream().filter(FirstHour.CLOSED::equals).count()==1
					&& p.getMainHandItem()==crystal,"Wrong final memory or lost crystal");
			stand(p,level,shore.above(),0);
			p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
			p.getInventory().setItem(13,crystal);
			level.getChunkAt(com.powers.realm.worldgen.LastMountain.LANDING);
			tap(p,shore,MAIN_HAND,Direction.UP);
			h.runAfterDelay(45,()->{
				h.assertTrue(p.distanceToSqr(Vec3.atBottomCenterOf(com.powers.realm.worldgen.LastMountain.LANDING.above()))<5,"No return "+p.position());
				h.succeed();
			});
		});
	}

	@GameTest(maxTicks=320)
	public void whiteScarLuresOneEchoAndRewardsOnlyTheBearer(GameTestHelper h) {
		var level=middleworld(h);
		var p=RiteTestPilot.survival(h);
		var other=RiteTestPilot.survival(h);
		var crystal=new ItemStack(com.powers.PowersItems.RAINBOW_CRYSTAL);
		var charger=HeartStaff.CRADLE;
		stand(p,level,charger.north(2),0);
		var staff=new ItemStack(Items.BLAZE_ROD);
		var fuse=com.powers.PowersDataComponents.HEART_CHARGES;
		p.setItemInHand(MAIN_HAND,staff);
		p.setItemInHand(OFF_HAND,new ItemStack(Items.REDSTONE_BLOCK));
		PlayerPowers.get(p).discoverRealmMemory(WardMask.MEMORY);
		tap(p,charger,MAIN_HAND,Direction.NORTH);
		h.assertTrue(HeartStaff.matches(staff),"Staff missing");
		p.setItemInHand(OFF_HAND,crystal);
		var seat=LastMantle.SEAT;
		stand(p,level,seat.above(),0);
		tap(p,LastMantle.SWITCH,MAIN_HAND,Direction.UP);
		h.assertTrue(staff.getOrDefault(fuse,0)==6,"Skipped receiver");
		stand(p,level,LastMantle.CHEST.west(2).below(),-90);
		p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		p.setItemInHand(MAIN_HAND,crystal);
		h.assertTrue(tap(p,LastMantle.CHEST,MAIN_HAND,Direction.WEST),"No receiver");
		p.setItemInHand(MAIN_HAND,staff);
		p.setItemInHand(OFF_HAND,crystal);
		stand(p,level,seat.above(),0);
		tap(p,LastMantle.SWITCH,MAIN_HAND,Direction.UP);
		tap(p,LastMantle.SWITCH,MAIN_HAND,Direction.UP);
		h.assertTrue(staff.getOrDefault(fuse,0)==5 && p.getOffhandItem()==crystal,"Wrong ritual charge");
		var scar=com.powers.realm.worldgen.LastScar.WOUND;
		var fall=LastStand.FALL;
		level.getChunkAt(fall);
		stand(p,level,scar.west(2).above(),-90);
		level.getChunkAt(scar.north());
		h.assertTrue(TideKeeper.ready(p,scar),"Blocked sight "+level.getBlockState(scar.above()));
		h.assertTrue(FerrymanGuard.present(p) && LastMantle.lit(p) && HeartStaff.ready(p,staff),"Inactive mantle");
		h.assertTrue(tap(p,scar,MAIN_HAND,Direction.UP),"No scar");
		tap(p,scar,MAIN_HAND,Direction.UP);
		var actors=level.getEntitiesOfClass(CurseEcho.class,new net.minecraft.world.phys.AABB(scar).inflate(24));
		h.assertTrue(actors.size()==1 && !actors.getFirst().shouldBeSaved(),"Missing or duplicate echo "+actors.size());
		var echo=actors.getFirst();
		h.assertFalse(echo.hurtServer(level,level.damageSources().playerAttack(p),1),"Air strike");
		stand(p,level,fall.south(7).below(2),180);
		p.setShiftKeyDown(true);
		for (int n=0;n<95;n++) {
			var v=echo.getEyePosition().subtract(p.getEyePosition());
			p.setYRot((float)Math.toDegrees(Math.atan2(-v.x,v.z)));
			p.setXRot((float)-Math.toDegrees(Math.atan2(v.y,v.horizontalDistance())));
			LastStand.tick(level.getServer());
		}
		h.assertTrue(echo.distanceToSqr(Vec3.atBottomCenterOf(fall))<.1,"Still aloft "+echo.position());
		stand(p,level,fall.south(2).below(),180);
		stand(other,level,fall.east(2),90);
		other.setItemInHand(MAIN_HAND,staff.copy());
		h.assertFalse(echo.hurtServer(level,level.damageSources().playerAttack(other),5),"Stolen finish");
		p.attack(echo);
		h.assertTrue(echo.isRemoved() && staff.getOrDefault(fuse,0)==4 && PlayerPowers.get(p).realmMemories().contains(LastStand.WON)
				&& !PlayerPowers.get(other).realmMemories().contains(LastStand.WON),"Wrong reward");
		stand(p,level,LastMantle.CHEST.west(2).below(),-90);
		p.setItemInHand(OFF_HAND,new ItemStack(Items.REDSTONE_BLOCK));
		tap(p,LastMantle.CHEST,MAIN_HAND,Direction.WEST);
		h.assertTrue(staff.getOrDefault(fuse,0)==6 && p.getOffhandItem().isEmpty(),"Recharge missing");
		h.succeed();
	}

	@GameTest(maxTicks=260)
	public void lastMantleSpendsOneFuseAndGuardsWillingAllies(GameTestHelper h) {
		var level=middleworld(h);
		var p=RiteTestPilot.survival(h);
		var ally=RiteTestPilot.survival(h);
		var press=com.powers.realm.worldgen.PrismBench.PAD;
		var foot=com.powers.realm.worldgen.LastMountain.LANDING;
		var crystal=new ItemStack(com.powers.PowersItems.RAINBOW_CRYSTAL);
		stand(p,level,press.above(),180);
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		p.setItemInHand(OFF_HAND,crystal);
		var trip=new RosePassage(p,press,p.position(),RealmTether.capture(p),RosePassage.Path.LAST_MOUNTAIN);
		h.assertTrue(trip.valid(),"Press inaccessible");
		p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		h.assertFalse(trip.valid(),"Lost crystal in transit");
		h.runBeforeTestEnd(()->TravelChunkLoader.cancel(level.getServer(),p.getUUID()));
		level.getChunkAt(foot);
		p.setItemInHand(OFF_HAND,crystal);
		cross(h,p,press,foot);
		p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		h.assertTrue(new RosePassage(p,foot,p.position(),RealmTether.capture(p),RosePassage.Path.HUB_PRESS).valid(),"Missing return");
		cross(h,p,foot,press);
		for (var k:ColourKingdom.ALL) {
			var socket=com.powers.realm.worldgen.HeroEngine.socket(k);
			level.getChunkAt(socket);
			h.assertTrue(level.getBlockState(socket).is(Blocks.SEA_LANTERN),"Dark socket "+k);
		}
		var charger=HeartStaff.CRADLE;
		stand(p,level,charger.north(2),0);
		var staff=new ItemStack(Items.BLAZE_ROD);
		var fuse=com.powers.PowersDataComponents.HEART_CHARGES;
		p.setItemInHand(MAIN_HAND,staff);
		p.setItemInHand(OFF_HAND,new ItemStack(Items.REDSTONE_BLOCK));
		PlayerPowers.get(p).discoverRealmMemory(WardMask.MEMORY);
		tap(p,charger,MAIN_HAND,Direction.NORTH);
		h.assertTrue(HeartStaff.matches(staff),"Staff missing");
		p.setItemInHand(OFF_HAND,crystal);
		var seat=LastMantle.SEAT;
		stand(p,level,seat.above(),0);
		tap(p,LastMantle.SWITCH,MAIN_HAND,Direction.UP);
		h.assertTrue(staff.getOrDefault(fuse,0)==6,"Skipped receiver");
		stand(p,level,LastMantle.CHEST.west(2).below(),-90);
		p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		p.setItemInHand(MAIN_HAND,crystal);
		h.assertTrue(tap(p,LastMantle.CHEST,MAIN_HAND,Direction.WEST),"No receiver");
		p.setItemInHand(MAIN_HAND,staff);
		p.setItemInHand(OFF_HAND,crystal);
		stand(p,level,seat.above(),0);
		tap(p,LastMantle.SWITCH,MAIN_HAND,Direction.UP);
		tap(p,LastMantle.SWITCH,MAIN_HAND,Direction.UP);
		h.assertTrue(staff.getOrDefault(fuse,0)==5 && p.getOffhandItem()==crystal,"Wrong ritual charge");
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		stand(ally,level,seat.west(3).below(),-90);
		p.setShiftKeyDown(true);
		h.assertFalse(HeartStaff.ward(ally),"Unwanted rescue");
		ally.setShiftKeyDown(true);
		p.setItemInHand(MAIN_HAND,new ItemStack(Items.AMETHYST_SHARD));
		h.assertFalse(HeartStaff.ward(ally),"Dampened mantle");
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		AmethystDampening.update(p);
		h.assertTrue(HeartStaff.ward(ally),"Failed to rescue");
		for (int i=0;i<6;i++) h.assertTrue(HeartStaff.ward(p),"Early exhaustion "+i);
		h.assertFalse(HeartStaff.ward(p),"Extra colour");
		h.succeed();
	}

	@GameTest(maxTicks=220)
	public void staffTradesVesselDamageForPersonalCover(GameTestHelper h) throws ReflectiveOperationException {
		var level=middleworld(h);
		var p=RiteTestPilot.survival(h);
		var stone=HeartStaff.CRADLE;
		for (int z=2078;z<=2134;z++) {
			var floor=new BlockPos(2402,-16-Math.clamp(z-2087,0,10),z);
			level.getChunkAt(floor);
			h.assertFalse(level.getBlockState(floor).isAir(),"Missing step "+floor);
			for (int i=1;i<=2;i++) h.assertTrue(level.getBlockState(floor.above(i)).isAir(),"Blocked "+floor.above(i));
		}
		stand(p,level,stone.north(2),0);
		var staff=new ItemStack(Items.BLAZE_ROD,1);
		var fuel=new ItemStack(Items.REDSTONE_BLOCK,2);
		var charge=com.powers.PowersDataComponents.HEART_CHARGES;
		p.setItemInHand(MAIN_HAND,staff);
		p.setItemInHand(OFF_HAND,fuel);
		tap(p,stone,MAIN_HAND,Direction.NORTH);
		h.assertFalse(staff.has(charge),"Skipped the ward");
		staff.grow(1);
		PlayerPowers.get(p).discoverRealmMemory(WardMask.MEMORY);
		tap(p,stone,MAIN_HAND,Direction.NORTH);
		h.assertFalse(staff.has(charge),"Charged an entire stack");
		staff.shrink(1);
		tap(p,stone,MAIN_HAND,Direction.NORTH);
		tap(p,stone,MAIN_HAND,Direction.NORTH);
		h.assertTrue(HeartStaff.matches(staff) && staff.getMaxStackSize()==1 && staff.getOrDefault(charge,0)==6
				&& fuel.getCount()==1,"Cradle cost or refill "+level.getBlockState(stone));
		var field=h.getLevel();
		var spot=new BlockPos(2,2,2);
		stand(p,field,h.absolutePos(spot.south(2)),180);
		var boss=h.spawn(com.powers.PowersEntities.FIRST_VESSEL,spot);
		var hit=field.damageSources().playerAttack(p);
		float start=boss.effectiveHealth();
		boss.hurtServer(field,hit,5);
		h.assertTrue(start-boss.effectiveHealth()>=100 && boss.hasEffect(MobEffects.WEAKNESS)
				&& staff.getOrDefault(charge,0)==5,"Failed to weaken the Vessel");
		boss.setInvulnerableTime(0);
		boss.hurtServer(field,hit,6);
		h.assertTrue(staff.getOrDefault(charge,0)==5,"Paid twice during Weakness");
		var friend=RiteTestPilot.survival(h);
		stand(friend,field,h.absolutePos(spot.south(2).east()),180);
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		p.setItemInHand(OFF_HAND,staff);
		var freeze=com.powers.boss.FirstVesselCombat.class.getDeclaredMethod("freeze",ServerLevel.class,
				com.powers.entity.FirstVessel.class,net.minecraft.world.entity.LivingEntity.class);
		freeze.setAccessible(true);
		freeze.invoke(null,field,boss,p);
		h.assertTrue(!p.hasEffect(MobEffects.SLOWNESS) && !p.hasEffect(MobEffects.MINING_FATIGUE)
				&& friend.hasEffect(MobEffects.SLOWNESS) && staff.getOrDefault(charge,0)==4,"Shared protection or double charge");
		p.setItemInHand(MAIN_HAND,new ItemStack(Items.AMETHYST_SHARD));
		h.assertFalse(HeartStaff.ward(p) || staff.getOrDefault(charge,0)!=4,"Amethyst bypassed");
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		com.powers.power.AmethystDampening.update(p);
		for (int i=0;i<4;i++) h.assertTrue(HeartStaff.ward(p),"Early exhaustion");
		h.assertFalse(HeartStaff.ward(p),"Seventh charge");
		stand(p,level,stone.north(2),0);
		p.setItemInHand(OFF_HAND,fuel);
		p.setItemInHand(MAIN_HAND,staff);
		tap(p,stone,MAIN_HAND,Direction.NORTH);
		h.assertTrue(staff.getOrDefault(charge,0)==6 && fuel.isEmpty(),"Recharge failed");
		boss.discard();
		h.succeed();
	}

	@GameTest
	public void forgeBladeBreaksOnlyTheCrystalBackedChannel(GameTestHelper h) throws ReflectiveOperationException {
		var level=middleworld(h);
		var p=RiteTestPilot.survival(h);
		var stone=HeartArmour.SOUTH;
		var lever=HeartArmour.SWITCH;
		level.getChunkAt(lever);
		stand(p,level,stone.above(),0);
		var state=level.getBlockState(lever);
		var blade=new ItemStack(Items.IRON_SWORD);
		var charge=com.powers.PowersDataComponents.HEART_CHARGES;
		blade.setDamageValue(12);
		p.setItemInHand(MAIN_HAND,blade);
		p.setItemInHand(OFF_HAND,new ItemStack(Items.REDSTONE_BLOCK,2));
		PlayerPowers.get(p).discoverRealmMemory(WardMask.MEMORY);
		try {
			level.setBlock(lever,state.setValue(BlockStateProperties.POWERED,true),3);
			tap(p,stone,MAIN_HAND,Direction.UP);
			tap(p,stone,MAIN_HAND,Direction.UP);
			h.assertTrue(blade.getOrDefault(charge,0)==6 && blade.getDamageValue()==12 && p.getOffhandItem().getCount()==1,"Blade cost or durability");
		} finally { level.setBlock(lever,state,3); }
		var field=h.getLevel();
		var spot=new BlockPos(2,2,2);
		stand(p,field,h.absolutePos(spot.south(2)),180);
		var zombie=h.spawn(EntityTypes.ZOMBIE,spot);
		var hit=field.damageSources().playerAttack(p);
		zombie.hurtServer(field,hit,2);
		h.assertFalse(zombie.hasEffect(MobEffects.WEAKNESS),"Unarmed circuit");
		p.setShiftKeyDown(true);
		zombie.setInvulnerableTime(0);
		zombie.hurtServer(field,hit,3);
		h.assertTrue(zombie.hasEffect(MobEffects.WEAKNESS) && !zombie.getEffect(MobEffects.WEAKNESS).isVisible() && blade.getOrDefault(charge,0)==5,"Missing or visible weakness");
		zombie.setInvulnerableTime(0);
		zombie.hurtServer(field,hit,4);
		h.assertTrue(blade.getOrDefault(charge,0)==5,"Paid twice for the same effect");
		zombie.discard();
		var boss=h.spawn(com.powers.PowersEntities.FIRST_VESSEL,spot);
		var begin=boss.getClass().getDeclaredMethod("beginReconstitution",ServerLevel.class);
		var tick=boss.getClass().getDeclaredMethod("tickReconstitution",ServerLevel.class);
		begin.setAccessible(true);
		tick.setAccessible(true);
		begin.invoke(boss,field);
		boss.hurtServer(field,hit,2);
		tick.invoke(boss,field);
		h.assertTrue(boss.telegraph()!=null && blade.getOrDefault(charge,0)==5,"Cancelled without a crystal");
		p.setItemInHand(OFF_HAND,new ItemStack(com.powers.PowersItems.RAINBOW_CRYSTAL));
		boss.setInvulnerableTime(0);
		boss.hurtServer(field,hit,3);
		tick.invoke(boss,field);
		h.assertTrue(boss.telegraph()==null && blade.getOrDefault(charge,0)==4 && !p.getOffhandItem().isEmpty(),"Channel survived a charged strike");
		boss.discard();
		h.succeed();
	}

	@GameTest
	public void heartForgeRetainsTheSuitAndSpendsSixCharges(GameTestHelper h) {
		var level=middleworld(h);
		var p=RiteTestPilot.survival(h);
		var stone=HeartArmour.NORTH;
		var lever=HeartArmour.SWITCH;
		level.getChunkAt(lever);
		stand(p,level,stone.above(),0);
		var state=level.getBlockState(lever);
		var power=net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED;
		h.assertTrue(state.is(Blocks.LEVER) && !state.getValue(power),"Missing cold switch");
		h.assertTrue(level.getBlockState(HeartArmour.SOUTH).is(Blocks.LODESTONE),"Missing second booth");
		var chest=new ItemStack(Items.IRON_CHESTPLATE);
		var charge=com.powers.PowersDataComponents.HEART_CHARGES;
		chest.setDamageValue(21);
		p.setItemSlot(EquipmentSlot.CHEST,chest);
		p.setItemSlot(EquipmentSlot.HEAD,new ItemStack(Items.IRON_HELMET));
		p.setItemSlot(EquipmentSlot.LEGS,new ItemStack(Items.IRON_LEGGINGS));
		p.setItemSlot(EquipmentSlot.FEET,new ItemStack(Items.IRON_BOOTS));
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		p.setItemInHand(OFF_HAND,new ItemStack(Items.REDSTONE_BLOCK,2));
		PlayerPowers.get(p).discoverRealmMemory(WardMask.MEMORY);
		h.assertTrue(tap(p,stone,MAIN_HAND,Direction.UP) && !chest.has(charge),"Cold core charged armour");
		level.setBlock(lever,state.setValue(power,true),3);
		try {
			tap(p,stone,MAIN_HAND,Direction.UP);
			tap(p,stone,MAIN_HAND,Direction.UP);
			h.assertTrue(chest.getOrDefault(charge,0)==6 && chest.getDamageValue()==21 && p.getOffhandItem().getCount()==1,"Infusion failed or cost twice");
			p.setItemSlot(EquipmentSlot.HEAD,ItemStack.EMPTY);
			var decay=level.damageSources().wither();
			h.assertFalse(HeartArmour.absorb(p,decay),"Incomplete set");
			p.setItemSlot(EquipmentSlot.HEAD,new ItemStack(Items.IRON_HELMET));
			h.assertFalse(HeartArmour.absorb(p,level.damageSources().fall()),"Cancelled fall");
			// Leave the truce for actual damage. The charged chestplate travels with its carrier.
			stand(p,h.getLevel(),h.absolutePos(new BlockPos(2,3,2)),0);
			var before=p.getHealth();
			for(int i=0;i<6;i++) {
				p.setInvulnerableTime(0);
				p.damageCooldownTime=0;
				h.assertFalse(p.hurtServer(h.getLevel(),h.getLevel().damageSources().wither(),2),"Lost fuse "+i);
				h.assertTrue(chest.getOrDefault(charge,-1)==5-i && p.getHealth()==before,"Wrong charge count "+i);
			}
			p.setInvulnerableTime(0);
			p.damageCooldownTime=0;
			h.assertTrue(p.hurtServer(h.getLevel(),h.getLevel().damageSources().wither(),2) && p.getHealth()<before,"Spent suit still blocked damage");
			h.assertFalse(HeartArmour.absorb(p,decay),"Seventh fuse");
		} finally { level.setBlock(lever,state,3); }
		h.succeed();
	}

	@GameTest
	public void quietWardNeedsFalsePulseThenPurgesOnlyDecayAndPoison(GameTestHelper h) {
		var level=middleworld(h);
		var p=RiteTestPilot.survival(h);
		var data=PlayerPowers.get(p);
		var heart=WardMask.HEART;
		var coil=WardMask.COIL;
		data.discoverRealmMemory(ClockRescue.MEMORY);
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		p.setItemInHand(OFF_HAND,new ItemStack(Items.REDSTONE));
		stand(p,level,heart.west(2),-90);
		h.assertTrue(tap(p,heart,MAIN_HAND,Direction.WEST),"Heart missing");
		h.assertTrue(!data.realmMemories().contains(WardMask.MEMORY),"Skipped mask");
		stand(p,level,coil.north(2),0);
		h.assertTrue(tap(p,coil,MAIN_HAND,Direction.NORTH),"Coil missing");
		stand(p,level,heart.west(2),-90);
		var venom=net.minecraft.world.effect.MobEffects.POISON;
		var decay=net.minecraft.world.effect.MobEffects.WITHER;
		var speed=net.minecraft.world.effect.MobEffects.SPEED;
		for (var effect:java.util.List.of(venom,decay,speed))
			h.assertTrue(p.addEffect(new net.minecraft.world.effect.MobEffectInstance(effect,200)),"Effect missing");
		tap(p,heart,MAIN_HAND,Direction.WEST);
		h.assertTrue(data.realmMemories().contains(WardMask.MEMORY),"Mask missed");
		h.assertTrue(!p.hasEffect(venom) && !p.hasEffect(decay) && p.hasEffect(speed),"Incorrect treatment");
		p.addEffect(new net.minecraft.world.effect.MobEffectInstance(decay,200));
		tap(p,heart,MAIN_HAND,Direction.WEST);
		h.assertTrue(p.hasEffect(decay),"Pump ignored recharge");
		h.succeed();
	}

	@GameTest(maxTicks=800)
	public void towerPursuitNeedsTheLiftAndCoverThenRepelsOnce(GameTestHelper h) {
		var level=middleworld(h);
		var p=RiteTestPilot.survival(h);
		var data=PlayerPowers.get(p);
		var scan=ScarletRestart.SCANNER;
		var map=TowerPursuit.MAP;
		var street=ScarletWood.LANDING.above();
		// Instant fixture teleports do not maintain player tickets while the mock
		// connection waits for chunk acknowledgements. Keep both sight lines loaded.
		for (var site:java.util.List.of(street,map)) {
			int cx=site.getX()>>4,cz=site.getZ()>>4;
			if (level.setChunkForced(cx,cz,true)) h.runBeforeTestEnd(()->level.setChunkForced(cx,cz,false));
		}
		h.runBeforeTestEnd(()->TravelChunkLoader.cancel(level.getServer(),p.getUUID()));
		stand(p,level,scan.south(2).below(),180);
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		p.setItemInHand(OFF_HAND,new ItemStack(Items.CLOCK));
		data.discoverRealmMemory(ClockRescue.MEMORY);
		h.assertTrue(TideKeeper.ready(p,scan),"Scanner obstructed");
		h.assertTrue(tap(p,scan,MAIN_HAND,Direction.SOUTH),"Scanner missed clock");
		stand(p,level,ScarletRestart.BOTTOM.above(),0);
		level.getChunkAt(ScarletRestart.TOP);
		cross(h,p,ScarletRestart.BOTTOM,ScarletRestart.TOP);
		h.assertTrue(!TowerPursuit.exposed(p,p.position()),"Lift has no roof");
		stand(p,level,street,180);
		h.assertTrue(TowerPursuit.exposed(p,p.position()),"Landing lost its sky");
		h.runAfterDelay(55,()->{
			h.assertTrue(TowerPursuit.tracking(p),"Pursuit lost outdoors at "+p.blockPosition());
			stand(p,level,map.south(2),180);
			h.assertTrue(TideKeeper.ready(p,map),"Obstructed table");
			h.assertTrue(!TowerPursuit.exposed(p,p.position()),"Lodge has no cover");
			h.assertTrue(tap(p,map,MAIN_HAND,Direction.SOUTH),"Missing tower console");
			h.assertTrue(!data.realmMemories().contains(TowerPursuit.MEMORY),"Early clearance");
		});
		h.runAfterDelay(630,()->{
			stand(p,level,map.south(2),180);
			h.assertTrue(TowerPursuit.tracking(p),"Pursuit ended before relay");
			h.assertTrue(TideKeeper.ready(p,map),"Relay inaccessible");
			var mob=EntityTypes.ZOMBIE.create(level,EntitySpawnReason.COMMAND);
			mob.setPos(p.position().add(-1,0,1));
			h.assertTrue(level.addFreshEntity(mob),"Missing intruder");
			try {
				tap(p,map,MAIN_HAND,Direction.SOUTH);
				h.assertTrue(data.realmMemories().contains(TowerPursuit.MEMORY),"Did not survive pursuit");
				h.assertTrue(mob.getDeltaMovement().z>0,"No pulse");
				mob.setDeltaMovement(Vec3.ZERO);
				tap(p,map,MAIN_HAND,Direction.SOUTH);
				h.assertTrue(mob.getDeltaMovement().equals(Vec3.ZERO),"Double pulse");
			} finally { mob.discard(); }
			h.succeed();
		});
	}

	@GameTest(maxTicks=400)
	public void repairedMillSharesTheLastFuseWithTheCore(GameTestHelper h) {
		var level=middleworld(h);
		var p=RiteTestPilot.survival(h);
		var dock=com.powers.realm.worldgen.WestMill.LANDING;
		var socket=com.powers.realm.worldgen.WestMill.SOCKET;
		var bench=ScarletRestart.BENCH;
		var data=PlayerPowers.get(p);
		h.runBeforeTestEnd(()->TravelChunkLoader.cancel(level.getServer(),p.getUUID()));
		stand(p,level,bench.above(),180);
		level.getChunkAt(dock);
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		p.setItemInHand(OFF_HAND,new ItemStack(Items.CLOCK));
		stay(h,p,bench,"Bypassed the alarm");
		data.discoverRealmMemory(ScarletAlarm.MEMORY);
		cross(h,p,bench,dock);
		stand(p,level,socket.south(2),180);
		p.setItemInHand(MAIN_HAND,new ItemStack(Items.REDSTONE,2));
		tap(p,socket,MAIN_HAND,Direction.SOUTH);
		h.assertTrue(!data.realmMemories().contains(ClockRescue.MEMORY),"Spent dust without crouching");
		p.setShiftKeyDown(true);
		for(int i=0;i<2;i++) h.assertTrue(tap(p,socket,MAIN_HAND,Direction.SOUTH),"Socket unavailable");
		h.assertTrue(data.realmMemories().contains(ClockRescue.MEMORY) && p.getMainHandItem().getCount()==1,"Repair cost");
		stand(p,level,dock.above(),90);
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		cross(h,p,dock,bench);
		var dial=com.powers.realm.worldgen.ExchangeRoad.DIAL;
		stand(p,level,dial.above(),90);
		for(var key:java.util.List.of(WatchSignal.MEMORY,ScarletRestart.ONLINE,ScarletRestart.ECHO)) data.discoverRealmMemory(key);
		p.setItemInHand(OFF_HAND,new ItemStack(Items.REDSTONE));
		stay(h,p,dial,"Unexpected travel");
		stand(p,level,ScarletRestart.BOTTOM.above(),180);
		var mob=EntityTypes.ZOMBIE.create(level,EntitySpawnReason.COMMAND);
		mob.setPos(p.position().add(0,0,-1));
		h.assertTrue(level.addFreshEntity(mob),"Missing attacker");
		try {
			var contact=new EntityHitResult(p);
			for(int i=0;i<11;i++) {
				var arrow=new Arrow(EntityTypes.ARROW,level);
				arrow.setOwner(mob);
				h.assertTrue(ScarletScreen.intercept(arrow,contact),"Lost charge "+i);
			}
			// The pilot has just joined and crossed dimensions in the same tick.
			// Let the attack reach the damage event instead of testing spawn immunity.
			p.setInvulnerableTime(0);
			p.damageCooldownTime=0;
			var health=p.getHealth();
			var attack=level.damageSources().mobAttack(mob);
			h.assertTrue(!p.hurtServer(level,attack,3) && p.getHealth()==health,"Last fuse did not absorb melee");
			h.assertTrue(mob.getDeltaMovement().z<0,"Attacker did not recoil");
			var last=new Arrow(EntityTypes.ARROW,level);
			last.setOwner(mob);
			h.assertTrue(!ScarletScreen.intercept(last,contact),"Extra charge after melee");
			p.setInvulnerableTime(0);
			p.damageCooldownTime=0;
			mob.setDeltaMovement(Vec3.ZERO);
			h.assertTrue(!p.hurtServer(level,attack,3) && p.getHealth()==health,"Spent watch broke the Middleworld truce");
			h.assertTrue(mob.getDeltaMovement().equals(Vec3.ZERO),"Another recoil after the last fuse");
		} finally { mob.discard(); }
		h.succeed();
	}

	@GameTest(maxTicks=300)
	public void fourthSignalRequiresDiversionAndLiftPerPlayer(GameTestHelper h) {
		var level=middleworld(h);
		var p=RiteTestPilot.survival(h);
		var q=RiteTestPilot.survival(h);
		var scale=com.powers.realm.worldgen.MarketSpur.SCALE;
		var dial=com.powers.realm.worldgen.ExchangeRoad.DIAL;
		var trip=ScarletRestart.TRIP;
		var data=PlayerPowers.get(p);
		h.runBeforeTestEnd(()->TravelChunkLoader.cancel(level.getServer(),p.getUUID()));
		for(var who:java.util.List.of(p,q)) {
			stand(who,level,dial.above(),180);
			who.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
			who.setItemInHand(OFF_HAND,new ItemStack(Items.COMPASS));
			PlayerPowers.get(who).discoverRealmMemory(FetterRescue.MEMORY);
			who.setShiftKeyDown(true);
			h.assertTrue(tap(who,dial,MAIN_HAND,Direction.UP),"Missing rose dial");
		}
		level.getChunkAt(com.powers.realm.worldgen.MarketSpur.BELL);
		stand(p,level,scale.above(),90);
		h.assertTrue(!ScarletAlarm.covered(p),"Early market shield");
		h.assertTrue(tap(p,scale,MAIN_HAND,Direction.UP),"Missing scale");
		stand(p,level,trip.east(2).below(),90);
		tap(p,trip,MAIN_HAND,Direction.EAST);
		h.assertTrue(!data.realmMemories().contains(ScarletAlarm.MEMORY),"Skipped the lift");
		stand(p,level,ScarletRestart.TOP.above(),180);
		level.getChunkAt(ScarletRestart.BOTTOM);
		cross(h,p,ScarletRestart.TOP,ScarletRestart.BOTTOM);
		for(var who:java.util.List.of(p,q)) {
			stand(who,level,trip.east(2).below(),90);
			h.assertTrue(tap(who,trip,MAIN_HAND,Direction.EAST),"Missing breaker");
		}
		h.assertTrue(data.realmMemories().contains(ScarletAlarm.MEMORY) && ScarletAlarm.covered(p),"Core not linked");
		h.assertTrue(!ScarletAlarm.covered(q),"Second player got another operator’s clearance");
		h.assertTrue(!level.getBlockState(trip).getValue(BlockStateProperties.POWERED),"Tripped original breaker");
		stand(p,level,scale.above(),90);
		h.assertTrue(ScarletAlarm.covered(p),"No market shield");
		h.succeed();
	}

	@GameTest(maxTicks=300)
	public void fetterExchangeChargesOnceAndLeavesAnExit(GameTestHelper h) {
		var level=middleworld(h);
		var p=RiteTestPilot.survival(h);
		var altar=ScarletRestart.ALTAR;
		var gate=com.powers.realm.worldgen.FetterBasin.LANDING;
		var clock=com.powers.realm.worldgen.FetterBasin.CRADLE;
		var eye=com.powers.realm.worldgen.LensHill.EYE;
		h.runBeforeTestEnd(()->TravelChunkLoader.cancel(level.getServer(),p.getUUID()));
		stand(p,level,altar.above(),180);
		level.getChunkAt(gate);
		level.getChunkAt(eye);
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		p.setItemInHand(OFF_HAND,new ItemStack(Items.ECHO_SHARD,2));
		var data=PlayerPowers.get(p);
		stay(h,p,altar,"Skipped Twin Veil");
		data.discoverRealmMemory(QuietCrossing.MEMORY);
		cross(h,p,altar,gate);
		p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		cross(h,p,gate,altar);
		stand(p,level,clock.above(),180);
		p.setItemInHand(OFF_HAND,new ItemStack(Items.COMPASS));
		stay(h,p,clock,"Skipped exchange");
		p.setItemInHand(OFF_HAND,new ItemStack(Items.ECHO_SHARD,2));
		stay(h,p,clock,"Prompt moved player");
		h.assertTrue(!data.realmMemories().contains(FetterRescue.MEMORY),"Spent without consent");
		p.setShiftKeyDown(true);
		stay(h,p,clock,"Exchange moved player");
		stay(h,p,clock,"Repeat moved player");
		h.assertTrue(data.realmMemories().contains(FetterRescue.MEMORY) && p.getOffhandItem().getCount()==1,"Wrong cost");
		p.setShiftKeyDown(false);
		p.setItemInHand(OFF_HAND,new ItemStack(Items.COMPASS));
		cross(h,p,clock,eye);
		h.succeed();
	}

	@GameTest(maxTicks=300)
	public void silentWalkChecksTheGateThenVeilsAWillingPartner(GameTestHelper h) {
		var level=middleworld(h);
		var p=RiteTestPilot.survival(h);
		var q=RiteTestPilot.survival(h);
		var eye=com.powers.realm.worldgen.LensHill.EYE;
		var landing=com.powers.realm.worldgen.Mire.LANDING;
		var altar=ScarletRestart.ALTAR;
		h.runBeforeTestEnd(()->TravelChunkLoader.cancel(level.getServer(),p.getUUID()));
		stand(p,level,eye.above(),180);
		level.getChunkAt(landing);
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		p.setItemInHand(OFF_HAND,new ItemStack(Items.SPYGLASS));
		var data=PlayerPowers.get(p);
		stay(h,p,eye,"Skipped the four watches");
		data.discoverRealmMemory(ScarletScreen.MEMORY);
		cross(h,p,eye,landing);
		stand(p,level,altar.above(),180);
		stay(h,p,altar,"Visor moved player");
		h.assertTrue(!data.realmMemories().contains(QuietCrossing.MEMORY),"Skipped the entry arch");
		stand(p,level,landing.above(),180);
		cross(h,p,landing,eye);
		cross(h,p,eye,landing);
		stand(p,level,new BlockPos(3200,72,2126),180);
		h.startSequence().thenExecuteAfter(2,()->{
			stand(p,level,altar.above(),180);
			p.setSprinting(true);
			stay(h,p,altar,"Sprinting moved the player");
			h.assertTrue(!data.realmMemories().contains(QuietCrossing.MEMORY),"Sprinting did not break the walk");
			p.setSprinting(false);
			stand(p,level,landing.above(),180);
			cross(h,p,landing,eye);
			cross(h,p,eye,landing);
			stand(p,level,new BlockPos(3200,72,2126),180);
		}).thenExecuteAfter(2,()->{
			stand(p,level,altar.above(),180);
			stay(h,p,altar,"Visor moved player");
			h.assertTrue(data.realmMemories().contains(QuietCrossing.MEMORY),"Walk did not register");
			stand(q,level,altar.east(2).above(),180);
			p.setItemInHand(MAIN_HAND,new ItemStack(Items.ECHO_SHARD));
			p.setShiftKeyDown(true);
			q.setItemInHand(OFF_HAND,new ItemStack(Items.SPYGLASS));
			var use=UseItemCallback.EVENT.invoker();
			use.interact(p,level,MAIN_HAND);
			h.assertTrue(p.hasEffect(MobEffects.INVISIBILITY) && !q.hasEffect(MobEffects.INVISIBILITY),"Veiled a bystander or missed caster");
			p.removeEffect(MobEffects.INVISIBILITY);
			q.setShiftKeyDown(true);
			use.interact(p,level,MAIN_HAND);
			h.assertTrue(!p.hasEffect(MobEffects.INVISIBILITY),"Ignored recovery");
			data.setCooldown(QuietCrossing.REUSE,0);
			use.interact(p,level,MAIN_HAND);
			h.assertTrue(q.hasEffect(MobEffects.INVISIBILITY) && p.hasEffect(MobEffects.INVISIBILITY),"Partner missed the veil");
			h.assertTrue(PlayerPowers.get(q).cooldownReadyAt(QuietCrossing.REUSE)>level.getGameTime(),"Partner can chain casts");
		}).thenSucceed();
	}

	@GameTest
	public void roseExchangeSharesTwelveShotsAndKeepsPlayerArrows(GameTestHelper h) {
		var level=middleworld(h);
		var p=RiteTestPilot.survival(h);
		var q=RiteTestPilot.survival(h);
		var dial=com.powers.realm.worldgen.ExchangeRoad.DIAL;
		stand(p,level,dial.above(),180);
		stand(q,level,dial.east(2).above(),180);
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		p.setItemInHand(OFF_HAND,new ItemStack(Items.REDSTONE));
		var data=PlayerPowers.get(p);
		data.discoverRealmMemory(WatchSignal.MEMORY);
		data.discoverRealmMemory(ScarletRestart.ONLINE);
		stay(h,p,dial,"Relay moved player");
		h.assertTrue(!data.realmMemories().contains(ScarletScreen.MEMORY),"Tuned without reading visor");
		data.discoverRealmMemory(ScarletRestart.ECHO);
		stay(h,p,dial,"Relay moved player");
		h.assertTrue(data.realmMemories().contains(ScarletScreen.MEMORY),"No tuning");
		var mob=EntityTypes.SKELETON.create(level,EntitySpawnReason.COMMAND);
		mob.setPos(p.position().add(0,0,2));
		h.assertTrue(level.addFreshEntity(mob),"Missing archer");
		try {
			var hit=new EntityHitResult(q);
			var friendly=new Arrow(EntityTypes.ARROW,level);
			friendly.setOwner(p);
			h.assertTrue(!ScarletScreen.intercept(friendly,hit) && friendly.isAlive(),"Blocked player shot");
			for(int i=0;i<12;i++) {
				var target=i%2==0?q:p;
				var shot=new Arrow(EntityTypes.ARROW,level) {
					void strike() { hitTargetOrDeflectSelf(new EntityHitResult(target)); }
				};
				shot.setPos(target.getEyePosition());
				shot.setOwner(mob);
				shot.setDeltaMovement(0,0,-2);
				float health=target.getHealth();
				shot.strike();
				h.assertTrue(shot.isRemoved() && health==target.getHealth(),"Missed hostile shot "+i);
			}
			stay(h,p,dial,"Reload moved player");
			var last=new Arrow(EntityTypes.ARROW,level);
			last.setOwner(mob);
			h.assertTrue(!ScarletScreen.intercept(last,hit),"Immediate reload or extra charge");
		} finally { mob.discard(); }
		h.succeed();
	}

	@GameTest
	public void mireNeedsPowerAndCompassButReturnIsFree(GameTestHelper h) {
		var level=middleworld(h);
		var p=RiteTestPilot.survival(h);
		var bench=ScarletRestart.BENCH;
		var landing=com.powers.realm.worldgen.Mire.LANDING;
		var altar=ScarletRestart.ALTAR;
		h.runBeforeTestEnd(()->TravelChunkLoader.cancel(level.getServer(),p.getUUID()));
		stand(p,level,bench.above(),180);
		level.getChunkAt(landing);
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		p.setItemInHand(OFF_HAND,new ItemStack(Items.COMPASS));
		stay(h,p,bench,"Unpowered coil transported player");
		var data=PlayerPowers.get(p);
		data.discoverRealmMemory(ScarletRestart.ONLINE);
		p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		stay(h,p,bench,"Coil tracked without compass");
		p.setItemInHand(OFF_HAND,new ItemStack(Items.COMPASS));
		cross(h,p,bench,landing);
		p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		cross(h,p,landing,bench);
		stand(p,level,altar.above(),180);
		stay(h,p,altar,"Visor moved player");
		h.assertTrue(!data.realmMemories().contains(ScarletRestart.ECHO),"Read without compass");
		p.setItemInHand(OFF_HAND,new ItemStack(Items.COMPASS));
		stay(h,p,altar,"Reading moved player");
		h.assertTrue(data.realmMemories().contains(ScarletRestart.ECHO),"No pulse reading");
		h.succeed();
	}

	@GameTest
	public void buriedLiftChecksItsLandingAndReturnsToTheLodge(GameTestHelper h) {
		var level=middleworld(h);
		var player=RiteTestPilot.survival(h);
		var top=ScarletRestart.TOP;
		var bottom=ScarletRestart.BOTTOM;
		h.runBeforeTestEnd(()->TravelChunkLoader.cancel(level.getServer(),player.getUUID()));
		stand(player,level,top.above(),180);
		player.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		h.assertTrue(level.getBlockState(bottom).is(Blocks.LODESTONE),"No lower lift stop");
		var obstruction=bottom.above(2);
		var air=level.getBlockState(obstruction);
		level.setBlock(obstruction,Blocks.STONE.defaultBlockState(),2);
		try {
			stay(h,player,top,"Stepped into a blocked lift car");
		} finally {
			level.setBlock(obstruction,air,2);
		}
		cross(h,player,top,bottom);
		cross(h,player,bottom,top);
		h.succeed();
	}

	@GameTest
	public void theLetterSharesTheClockWithoutStealingTheOtherJourneys(GameTestHelper h) {
		var level=middleworld(h);
		var p=RiteTestPilot.survival(h);
		h.runBeforeTestEnd(()->TravelChunkLoader.cancel(level.getServer(),p.getUUID()));
		level.getChunkAt(LANDING);
		level.getChunkAt(HiddenSupper.RETURN);
		stand(p,level,DIAL.west(3).below(3),-90);
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		p.setItemInHand(OFF_HAND,new ItemStack(Items.PAPER));
		stay(h,p,DIAL,"Missing crouch");
		p.setShiftKeyDown(true);
		var trip=new RosePassage(p,DIAL,p.position(),RealmTether.capture(p),RosePassage.Path.UNION);
		h.assertTrue(trip.valid(),"Dial refuses paper");
		p.setItemInHand(OFF_HAND,new ItemStack(Items.FEATHER));
		h.assertFalse(trip.valid(),"Swapped the letter for a feather mid-crossing");
		p.setItemInHand(OFF_HAND,new ItemStack(Items.PAPER));
		cross(h,p,DIAL,LANDING);
		stay(h,p,LANDING,"Returned with hands full");
		p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		cross(h,p,LANDING,HiddenSupper.RETURN);
		h.succeed();
	}

	@GameTest
	public void poppyCrossingChecksBothHandsAndTheReturnStone(GameTestHelper h) {
		var level=middleworld(h);
		var p=RiteTestPilot.survival(h);
		h.runBeforeTestEnd(()->TravelChunkLoader.cancel(level.getServer(),p.getUUID()));
		level.getChunkAt(ScarletWood.LANDING);
		stand(p,level,LANDING.above(),180);
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		p.setItemInHand(OFF_HAND,new ItemStack(Items.POPPY));
		stay(h,p,LANDING,"Missing crouch");
		p.setShiftKeyDown(true);
		var trip=new RosePassage(p,LANDING,p.position(),RealmTether.capture(p),RosePassage.Path.SCARLET);
		h.assertTrue(trip.valid(),"Poppy refused");
		p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		h.assertFalse(trip.valid(),"Lost poppy in transit");
		p.setItemInHand(OFF_HAND,new ItemStack(Items.POPPY));
		cross(h,p,LANDING,ScarletWood.LANDING);
		stay(h,p,ScarletWood.LANDING,"Poppy returned");
		p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		cross(h,p,ScarletWood.LANDING,LANDING);
		h.succeed();
	}

	@GameTest
	public void onlyTheReaderCanFinishTheFifthNote(GameTestHelper h) {
		var p=RiteTestPilot.survival(h);
		var other=RiteTestPilot.survival(h);
		var log=PlayerPowers.get(p);
		var bell=UnionBunker.BELL;
		paper(h,p,bell,bell.south(2).below());
		h.assertFalse(log.realmMemories().contains(UnionWatch.SEAL),"Skipped the study");
		paper(h,p,ScarletStudy.RECORD,ScarletStudy.RECORD.east(2));
		paper(h,p,ScarletLodge.NOTE,ScarletLodge.NOTE.south(2));
		paper(h,p,UnionBunker.TABLE,UnionBunker.TABLE.south(2));
		paper(h,other,bell,bell.south(2).below());
		h.assertFalse(PlayerPowers.get(other).realmMemories().contains(UnionWatch.SEAL),"Shared unlock");
		paper(h,p,bell,bell.south(2).below());
		h.assertTrue(log.realmMemories().contains(UnionWatch.SEAL),"Missing fifth note "+log.realmMemories());
		h.succeed();
	}

	@GameTest(maxTicks=300)
	public void pressurePlateInTheSignalSchoolReleasesTheWiderWard(GameTestHelper h) {
		var level=middleworld(h);
		var plate=new BlockPos(66,111,-4530);
		var stair=new BlockPos(56,111,-4533);
		var reader=RiteTestPilot.survival(h);
		stand(reader,level,stair,-90);
		level.getChunkAt(plate);
		h.assertTrue(level.getBlockState(plate.below()).is(PowersBlocks.AMETHYST_WARD),"Wrong ward");
		h.assertTrue(level.getBlockState(plate).is(Blocks.POLISHED_BLACKSTONE_PRESSURE_PLATE),"Missing switch");
		h.assertTrue(AmethystDampening.isDampenedAt(level,plate),"No passive field");
		h.assertFalse(AmethystDampening.isDampenedAt(level,stair),"Passive field reached the stairs");
		int x=plate.getX()>>4,z=plate.getZ()>>4;
		if (level.setChunkForced(x,z,true)) h.runBeforeTestEnd(()->level.setChunkForced(x,z,false));
		com.powers.gametest.GameTestClock.atNormalServerRate(h,1,299);
		// A stationary pilot sends no movement packet. Deliver the same
		// collision to the vanilla plate, leaving release to its scheduled tick.
		h.startSequence().thenWaitUntil(()->h.assertTrue(level.isPositionEntityTicking(plate),"Waiting for the laboratory"))
				.thenExecute(()->{
					stand(reader,level,plate,90);
					level.getBlockState(plate).entityInside(level,plate,reader,InsideBlockEffectApplier.NOOP,false);
					h.assertTrue(level.getBlockState(plate).getValue(BlockStateProperties.POWERED),"Inactive plate");
					h.assertTrue(AmethystDampening.findPoweredWard(level,stair).filter(plate.below()::equals).isPresent(),"No power on stairs");
					for (var lamp:java.util.List.of(plate.north(),plate.south(),plate.west(2).below(),plate.west(4).below()))
						h.assertTrue(level.getBlockState(lamp).getValue(BlockStateProperties.LIT),"Dark lamp");
					stand(reader,level,stair,90);
				}).thenExecuteAfter(36,()->{
					h.assertFalse(AmethystDampening.isDampenedAt(level,stair),"Leaving the plate did not clear the field");
					for (var lamp:java.util.List.of(plate.north(),plate.south(),plate.west(2).below(),plate.west(4).below()))
						h.assertFalse(level.getBlockState(lamp).getValue(BlockStateProperties.LIT),"Lamp stayed on");
					h.succeed();
				});
	}

	@GameTest
	public void openCellSuppressesMagicWithoutTrappingTheWatch(GameTestHelper h) {
		var level=middleworld(h);
		var cell=UnionBunker.CELL;
		for (int x=-1;x<=1;x++) for (int z=-1;z<=1;z++) level.getChunkAt(cell.offset(x*16,0,z*16));
		h.assertTrue(AmethystDampening.isDampenedAt(level,cell),"Missing suppression");
		for (var safe: java.util.List.of(cell.south(8),UnionBunker.TABLE,UnionBunker.BELL)) {
			level.getChunkAt(safe);
			h.assertFalse(AmethystDampening.isDampenedAt(level,safe),"Dampening escaped cell "+safe);
		}
		h.succeed();
	}

	private static void paper(GameTestHelper h,ServerPlayer p,BlockPos marker,BlockPos feet) {
		stand(p,middleworld(h),feet,180);
		p.level().getChunkAt(marker);
		p.setItemInHand(MAIN_HAND,new ItemStack(Items.PAPER));
		h.assertTrue(tap(p,marker,MAIN_HAND,Direction.SOUTH),"Missed "+marker);
	}

	@GameTest
	public void theBellSpeaksOnlyForTheReaderOnTheTower(GameTestHelper h) {
		var p=RiteTestPilot.survival(h);
		var other=RiteTestPilot.survival(h);
		var data=PlayerPowers.get(p);
		paper(h,p,BELL,BELL.south(2));
		h.assertFalse(data.realmMemories().contains(UnionWatch.HIGH),"Skipped the gate");
		paper(h,p,MARKER,MARKER.south(2).below());
		h.assertTrue(data.realmMemories().contains(UnionWatch.PASS),"Missing assignment");
		paper(h,p,COUNCIL,COUNCIL.south(3));
		h.assertFalse(data.realmMemories().contains(UnionWatch.OATH),"Skipped patrol");
		paper(h,p,BELL,BELL.south(2));
		h.assertTrue(data.realmMemories().contains(UnionWatch.HIGH),"No bell report");
		paper(h,p,COUNCIL,COUNCIL.south(3));
		h.assertTrue(data.realmMemories().contains(UnionWatch.OATH) && !PlayerPowers.get(other).realmMemories().contains(UnionWatch.OATH),"Wrong signatory");
		h.succeed();
	}

	@GameTest
	public void theLowerPatrolWorksEvenWhenSomeoneAlreadyThrewTheSwitch(GameTestHelper h) {
		for (int i=0;i<2;i++) {
			var p=RiteTestPilot.survival(h);
			var data=PlayerPowers.get(p);
			paper(h,p,MARKER,MARKER.south(2).below());
			paper(h,p,SWITCH,SWITCH.south(2).below());
			h.assertTrue(p.level().getBlockState(SWITCH).getValue(LeverBlock.POWERED),"Sluice dark");
			h.assertTrue(p.level().getBlockState(SWITCH.north().west()).getValue(RedstoneLampBlock.LIT),"Missing light");
			h.assertTrue(data.realmMemories().contains(UnionWatch.LOW),"Missing witness "+i);
			paper(h,p,COUNCIL,COUNCIL.south(3));
			h.assertTrue(data.realmMemories().contains(UnionWatch.OATH),"Could not finish without climbing");
		}
		h.succeed();
	}

	private static void cast(ServerPlayer p) {
		p.setItemInHand(MAIN_HAND,new ItemStack(Items.PAPER));
		p.setItemInHand(OFF_HAND,new ItemStack(Items.BELL));
		p.setShiftKeyDown(true);
		UseItemCallback.EVENT.invoker().interact(p,p.level(),MAIN_HAND);
	}

	@GameTest(padding=45)
	public void strangersOptInAndTheBellDoesNotOverrideAnExistingWard(GameTestHelper h) {
		var p=RiteTestPilot.survival(h);
		var ally=RiteTestPilot.survival(h);
		var idle=RiteTestPilot.survival(h);
		var distant=RiteTestPilot.survival(h);
		var at=h.absolutePos(new BlockPos(2,2,2));
		for (var q:new ServerPlayer[]{p,ally,idle,distant}) stand(q,h.getLevel(),at,180);
		stand(ally,h.getLevel(),at.south(2),180);
		stand(idle,h.getLevel(),at.east(2),180);
		stand(distant,h.getLevel(),at.west(13),180);
		ally.setShiftKeyDown(true);
		distant.setShiftKeyDown(true);
		ally.addEffect(new MobEffectInstance(MobEffects.ABSORPTION,900,3));
		cast(p);
		h.assertFalse(p.hasEffect(MobEffects.SPEED),"Untrained bell");
		var data=PlayerPowers.get(p);
		data.discoverRealmMemory(UnionWatch.OATH);
		cast(p);
		h.assertTrue(ally.hasEffect(MobEffects.SPEED) && ally.getEffect(MobEffects.ABSORPTION).getAmplifier()==3,"Stomped previous effect");
		h.assertTrue(p.hasEffect(MobEffects.SPEED) && p.getAbsorptionAmount()==4,"Wrong temporary hearts");
		h.assertFalse(idle.hasEffect(MobEffects.SPEED) || distant.hasEffect(MobEffects.SPEED),"Unwanted recipient");
		idle.setShiftKeyDown(true);
		cast(p);
		h.assertFalse(idle.hasEffect(MobEffects.SPEED),"No recovery");
		data.clearCooldown(RallyBell.ID);
		p.getInventory().add(new ItemStack(Items.AMETHYST_SHARD));
		cast(p);
		h.assertFalse(idle.hasEffect(MobEffects.SPEED),"Carried suppressor");
		h.succeed();
	}

	private static ServerLevel middleworld(GameTestHelper h) {
		return h.getLevel().getServer().getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
	}

	private static void stand(ServerPlayer p,ServerLevel level,BlockPos feet,float yaw) {
		level.getChunkAt(feet);
		p.teleportTo(level,feet.getX()+.5,feet.getY(),feet.getZ()+.5,Set.of(),yaw,3,false);
		p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		p.hasChangedDimension();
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
