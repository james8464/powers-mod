package com.powers.realm;

import com.powers.PowersMod;
import com.powers.gametest.RiteTestPilot;
import com.powers.mind.MindBodyState;
import com.powers.player.PlayerPowers;
import com.powers.power.AmethystDampening;
import com.powers.power.state.EntityFreezeController;
import com.powers.power.travel.TravelChunkLoader;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import com.powers.util.LoadedChunks;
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
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static com.powers.realm.worldgen.BirchHollow.ANCHOR;
import static com.powers.realm.worldgen.BirchHollow.LAMP;
import static com.powers.realm.worldgen.CanopyRiver.SPLASH;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

/** Real server pilots have no input client. Feed the hull positions that client would own after launch. */
public final class CanopyPassageGameTests {
	@GameTest(maxTicks=300)
	public void twoBoatsTakeSeparateDropsAndKeepTheirOwnCrews(GameTestHelper h) {
		var level=channel(h);
		// Entity ticking needs a two-chunk apron at both ends. A headless server can
		// spend its entire tick budget before the generation workers finish those neighbours.
		for (var pos:List.of(LAMP,SPLASH)) {
			for (int i=-2;i<=2;i++) for (int j=-2;j<=2;j++)
				level.getChunk((pos.getX()>>4)+i,(pos.getZ()>>4)+j);
		}
		h.startSequence()
				.thenWaitUntil(()->h.assertTrue(level.isPositionEntityTicking(LAMP) && level.isPositionEntityTicking(SPLASH),
						"Mooring ticking="+level.isPositionEntityTicking(LAMP)+", pool ticking="+level.isPositionEntityTicking(SPLASH)))
				.thenExecute(()->crossTogether(h,level))
				.thenSucceed();
	}

	private static void crossTogether(GameTestHelper h,ServerLevel level) {
		var left=crew(h,level,-1.1,true);
		h.assertTrue(level.getEntity(left.boat.getUUID())==left.boat,"The departure chunk has no entity tracking");
		var right=crew(h,level,1.1,false);
		var onlooker=visitor(h,level);
		var bank=onlooker.position();
		var boatId=left.boat.getUUID();
		var helm=left.helm;
		var guest=left.guest;
		guest.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,230,1));
		var effect=guest.getEffect(MobEffects.SLOW_FALLING);
		h.assertFalse(tap(guest,OFF_HAND),"Offhand gave consent");
		h.assertTrue(tap(helm,MAIN_HAND) && tap(helm,MAIN_HAND),"Pilot missed the lamp");
		tick(level,24);
		left.still(h,"One tap signed for two");
		h.assertTrue(tap(guest,MAIN_HAND) && tap(right.helm,MAIN_HAND),"Second rider or solo tap missed");
		tick(level,11);
		left.still(h,"Early launch");
		right.still(h,"Solo launch before the brace");
		tick(level,1);
		for (var crew:List.of(left,right)) {
			var hull=crew.boat;
			h.assertTrue(hull.getY()==148 && Math.abs(hull.getX()-SPLASH.getX()-.5)==3
					&& hull.getZ()==SPLASH.getZ()+.5,"Unsafe drop point "+hull.position()+" "+TravelChunkLoader.diagnostics());
			h.assertTrue(Math.abs(hull.getYRot())==180 && hull.getDeltaMovement().z<-.1 && hull.getDeltaMovement().y<-.1,
					"Missing northbound momentum");
			h.assertTrue(crew.helm.getVehicle()==hull && crew.helm.distanceToSqr(hull)<4
					&& hull.getControllingPassenger()==crew.helm && TravelChunkLoader.busy(crew.helm.getUUID()),"Lost driver or ticket");
		}
		h.assertTrue(left.boat.getX()!=right.boat.getX(),"Merged boats");
		h.assertTrue(level.getEntity(boatId)==left.boat,"Lost boat identity "+level.getEntity(boatId)+" "+left.boat);
		h.assertTrue(left.boat.getPassengers().equals(List.of(helm,guest)),"Passengers "+left.boat.getPassengers());
		h.assertTrue(guest.getVehicle()==left.boat,"Lost passenger");
		h.assertTrue(helm.getXRot()==21 && guest.getXRot()==21 && right.helm.getXRot()==21,"A rider still faces the lamp");
		h.assertTrue(guest.distanceToSqr(left.boat)<4,"Guest at "+guest.position()+" instead of "+left.boat.position());
		h.assertTrue(right.boat.getPassengers().equals(List.of(right.helm)),"Lost second driver");
		h.assertFalse(TravelChunkLoader.busy(guest.getUUID()),"Double ticket");
		h.assertTrue(bank.equals(onlooker.position()) && !onlooker.isPassenger(),"An observer travelled");
		var third=crew(h,level,0,false);
		third.agree(h);
		tick(level,12);
		third.still(h,"A third boat dropped on top of another crew");
		h.assertFalse(TravelChunkLoader.busy(third.helm.getUUID()),"Crowded lake retained a third lease");
		left.land();
		tick(level,1);
		h.assertTrue(!TravelChunkLoader.busy(helm.getUUID()) && TravelChunkLoader.busy(right.helm.getUUID()),
				"First splash lost the other crew's lease");
		right.land();
		tick(level,1);
		h.assertTrue(!TravelChunkLoader.busy(right.helm.getUUID()) && guest.getEffect(MobEffects.SLOW_FALLING)==effect
				&& !helm.hasEffect(MobEffects.SLOW_FALLING) && helm.getHealth()==helm.getMaxHealth()
				&& guest.getHealth()==guest.getMaxHealth() && guest.getVehicle()==left.boat,"Altered health, potion or final seats");
	}

	@GameTest
	public void consentBelongsToTheseSeatsAndThisMooring(GameTestHelper h) {
		var level=channel(h);
		var crew=crew(h,level,0,true);
		var guest=crew.guest;
		h.assertTrue(tap(guest,MAIN_HAND),"Passenger missed the light");
		tick(level,121);
		tap(crew.helm,MAIN_HAND);
		tick(level,16);
		crew.still(h,"Expired consent survived");
		guest.setPos(guest.position().add(1.8,0,0));
		tick(level,1);
		crew.boat.positionRider(guest);
		tap(guest,MAIN_HAND);
		tick(level,16);
		crew.still(h,"One rider moved away and back");
		tap(crew.helm,MAIN_HAND);
		var start=crew.boat.position();
		crew.move(start.add(0,0,1.35));
		tick(level,1);
		crew.move(start);
		tick(level,16);
		crew.still(h,"Away from the mooring");
		crew.agree(h);
		tick(level,8);
		guest.stopRiding();
		tick(level,10);
		crew.still(h,"Dismount turned a paired crossing into a solo one");
		var replacement=visitor(h,level);
		board(h,replacement,crew.boat);
		tap(crew.helm,MAIN_HAND);
		tick(level,16);
		crew.still(h,"New passenger inherited a vote");
		tap(replacement,MAIN_HAND);
		tick(level,12);
		h.assertTrue(crew.boat.getY()==148 && replacement.getVehicle()==crew.boat
				&& guest.getZ()< -3200 && !guest.isPassenger(),"New consenting pair failed or carried old guest");
		crew.land();
		tick(level,1);
		h.succeed();
	}

	@GameTest
	public void theSkyStaysClosedToAnUnsafePoolOrAStolenTicket(GameTestHelper h) {
		var cold=h.getLevel().getServer().getLevel(Level.END);
		h.assertTrue(cold!=null && !LoadedChunks.contains(cold,SPLASH) && !CanopyPassage.deepWater(cold)
				&& !LoadedChunks.contains(cold,SPLASH),"An unloaded pool was synchronously opened");
		var level=channel(h);
		var crew=crew(h,level,0,true);
		for (var changed:List.of(SPLASH.below(9),SPLASH.east(3).above(20),ANCHOR,LAMP.below())) {
			var state=level.getBlockState(changed);
			try {
				level.setBlock(changed,Blocks.OBSIDIAN.defaultBlockState(),Block.UPDATE_CLIENTS);
				crew.agree(h);
				tick(level,14);
				crew.still(h,"Broken descent or obstructed gate "+changed);
				h.assertFalse(TravelChunkLoader.busy(crew.helm.getUUID()),"Rejected descent kept its lease");
			} finally {
				level.setBlock(changed,state,Block.UPDATE_CLIENTS);
			}
		}
		crew.agree(h);
		tick(level,4);
		var server=level.getServer();
		var id=crew.guest.getUUID();
		h.assertTrue(TravelChunkLoader.request(id,level,LAMP,"other_crossing",(s,o)->{},(s,o)->{}),"Replacement refused");
		tick(level,16);
		crew.still(h,"A second journey started");
		h.assertTrue(TravelChunkLoader.owns(id,"other_crossing"),"The boat cancelled another travel request");
		TravelChunkLoader.cancel(server,id);
		crew.agree(h);
		tick(level,12);
		h.assertTrue(crew.boat.getY()==148,"Restored route failed");
		CanopyPassage.clear(server);
		h.assertFalse(TravelChunkLoader.busy(crew.helm.getUUID()),"Shutdown stranded a travel lease");
		h.succeed();
	}

	@GameTest
	public void bothPassengersMustBeFreeToTravelAtLaunch(GameTestHelper h) {
		var level=channel(h);
		var crew=crew(h,level,0,true);
		var guest=crew.guest;
		for (var marker:List.of(LAMP,SPLASH)) {
			crew.agree(h);
			tick(level,6);
			String key="canopy_ferry";
			h.assertTrue(PowerProtectionAdapters.register(key,0,q->!guest.getUUID().equals(q.actor())
					|| !q.position().equals(marker) || q.action()!=(marker==LAMP?ProtectionAction.RITUAL:ProtectionAction.PORTAL)),
					"Claim registration failed");
			try {
				tick(level,12);
				crew.still(h,"Ignored a claim for the second passenger at "+marker);
			} finally {
				PowerProtectionAdapters.unregister(key);
			}
		}
		crew.agree(h);
		guest.setItemInHand(OFF_HAND,Items.AMETHYST_SHARD.getDefaultInstance());
		tick(level,14);
		crew.still(h,"Suppression after voting");
		guest.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		AmethystDampening.update(guest);
		crew.agree(h);
		var powers=PlayerPowers.get(guest);
		powers.setMindBody(new MindBodyState("minecraft:overworld",0,64,0,0,0,"survival","realm"));
		tick(level,14);
		powers.setMindBody(null);
		crew.still(h,"Orphaned return body");
		crew.agree(h);
		var freeze=UUID.randomUUID();
		EntityFreezeController.claim(guest,freeze);
		try {
			tick(level,14);
			crew.still(h,"Frozen passenger");
		} finally {
			EntityFreezeController.release(freeze,List.of(guest.getUUID()));
		}
		crew.agree(h);
		crew.boat.setLeashedTo(guest,true);
		tick(level,14);
		crew.still(h,"A lead was torn away");
		crew.boat.removeLeash();
		crew.agree(h);
		tick(level,12);
		h.assertTrue(crew.boat.getY()==148 && guest.getVehicle()==crew.boat,"Crew still blocked after releases");
		crew.land();
		tick(level,1);
		h.succeed();
	}

	@GameTest
	public void theCurrentCannotTakeCargoOrAnUnwillingCreature(GameTestHelper h) {
		var level=channel(h);
		var crew=crew(h,level,0,false);
		var pig=EntityTypes.PIG.create(level,EntitySpawnReason.COMMAND);
		h.assertTrue(pig!=null,"No passenger");
		pig.setPos(crew.boat.position());
		h.assertTrue(level.addFreshEntity(pig),"No pig");
		h.runBeforeTestEnd(pig::discard);
		h.assertTrue(pig.startRiding(crew.boat,true,false),"Pig could not board");
		crew.agree(h);
		tick(level,16);
		crew.still(h,"Carried an unwilling creature");
		h.assertTrue(pig.getVehicle()==crew.boat,"Ejected an unwilling creature");
		var chest=EntityTypes.OAK_CHEST_BOAT.create(level,EntitySpawnReason.COMMAND);
		h.assertTrue(chest!=null,"No cargo boat");
		chest.snapTo(crew.boat.position().add(1.75,0,0),180,0);
		h.assertTrue(level.addFreshEntity(chest),"Cargo boat spawn failed");
		h.runBeforeTestEnd(chest::discard);
		var sailor=visitor(h,level);
		sailor.setPos(chest.position());
		h.assertTrue(sailor.startRiding(chest,true,false),"Could not board cargo boat");
		tap(sailor,MAIN_HAND);
		tick(level,16);
		h.assertTrue(chest.getY()<60 && sailor.getVehicle()==chest && !TravelChunkLoader.busy(sailor.getUUID()),
				"Cargo boat crossed or opened a ticket");
		h.succeed();
	}

	@GameTest
	public void dismountProtectionEndsWithTheOriginalDescent(GameTestHelper h) {
		var level=channel(h);
		var crew=crew(h,level,0,true);
		crew.agree(h);
		tick(level,12);
		h.assertTrue(crew.boat.getY()==148,"Missing launch");
		var guest=crew.guest;
		guest.stopRiding();
		guest.setPos(crew.boat.position().add(.5,-8,0));
		guest.setOnGround(false);
		guest.fallDistance=9;
		tick(level,1);
		h.assertTrue(guest.fallDistance==0 && !guest.hasEffect(MobEffects.SLOW_FALLING),"Lost dismount guard or added a potion");
		crew.land();
		guest.setPos(guest.getX(),83,guest.getZ());
		guest.fallDistance=20;
		tick(level,1);
		h.assertTrue(guest.fallDistance==0,"First splash ended the other rider’s descent");
		guest.setPos(guest.getX(),66,guest.getZ());
		tick(level,1);
		guest.setPos(guest.getX(),83,guest.getZ());
		guest.fallDistance=7;
		tick(level,1);
		h.assertTrue(guest.fallDistance==7 && !TravelChunkLoader.busy(crew.helm.getUUID()),"Lingering fall immunity or ticket");
		h.succeed();
	}

	private static ServerLevel channel(GameTestHelper h) {
		var server=h.getLevel().getServer();
		var level=server.getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		h.assertTrue(level!=null,"Missing Middleworld");
		for (var point:List.of(LAMP,SPLASH)) {
			int x=point.getX()>>4, z=point.getZ()>>4;
			if (level.setChunkForced(x,z,true)) h.runBeforeTestEnd(()->level.setChunkForced(x,z,false));
			level.getChunkAt(point);
		}
		h.assertTrue(level.getBlockState(LAMP).is(Blocks.SEA_LANTERN) && level.getBlockState(LAMP.below(5)).is(Blocks.WATER)
				&& CanopyPassage.deepWater(level),"Missing canal or clear deep water at "+SPLASH);
		h.runBeforeTestEnd(()->CanopyPassage.clear(server));
		return level;
	}

	private record Crew(Boat boat,ServerPlayer helm,ServerPlayer guest) {
		void agree(GameTestHelper h) {
			h.assertTrue(tap(helm,MAIN_HAND) && (guest==null || tap(guest,MAIN_HAND)),"Missed the sea lantern");
		}

		void move(Vec3 to) {
			boat.setPos(to);
			for (var rider:boat.getPassengers()) boat.positionRider(rider);
		}

		void land() { move(new Vec3(boat.getX(),66.54,boat.getZ()-1.6)); }

		void still(GameTestHelper h,String reason) {
			h.assertTrue(boat.getY()<60 && boat.getZ()< -3200 && helm.getVehicle()==boat,reason);
		}
	}

	private static Crew crew(GameTestHelper h,ServerLevel level,double x,boolean pair) {
		var boat=EntityTypes.OAK_BOAT.create(level,EntitySpawnReason.COMMAND);
		h.assertTrue(boat!=null,"No boat");
		boat.snapTo(LAMP.getX()+.5+x,58.6,LAMP.getZ()+.5,180,0);
		h.assertTrue(level.addFreshEntity(boat),"Missing boat");
		h.runBeforeTestEnd(boat::discard);
		var driver=visitor(h,level);
		board(h,driver,boat);
		var passenger=pair?visitor(h,level):null;
		if (passenger!=null) board(h,passenger,boat);
		for (var rider:boat.getPassengers()) boat.positionRider(rider);
		return new Crew(boat,driver,passenger);
	}

	private static ServerPlayer visitor(GameTestHelper h,ServerLevel level) {
		var p=RiteTestPilot.survival(h);
		h.runBeforeTestEnd(()->TravelChunkLoader.cancel(level.getServer(),p.getUUID()));
		p.teleportTo(level,LAMP.getX()+4.5,60,LAMP.getZ()+.5,Set.of(),180,-70,false);
		p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		p.getInventory().setSelectedSlot(1);
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		return p;
	}

	private static void board(GameTestHelper h,ServerPlayer p,Boat hull) {
		p.setPos(hull.position());
		h.assertTrue(p.startRiding(hull,true,false),"Could not board");
		hull.positionRider(p);
		p.setOnGround(false);
	}

	private static boolean tap(ServerPlayer p,InteractionHand hand) {
		var hit=new BlockHitResult(Vec3.atCenterOf(LAMP).add(0,-.5,0),Direction.DOWN,LAMP,false);
		return UseBlockCallback.EVENT.invoker().interact(p,p.level(),hand,hit)==InteractionResult.SUCCESS;
	}

	private static void tick(ServerLevel level,int count) {
		while (count-->0) CanopyPassage.tick(level.getServer());
	}
}
