package com.powers.realm;

import com.powers.PowersItems;
import com.powers.PowersMod;
import com.powers.gametest.RiteTestPilot;
import com.powers.mind.BodyProxyKind;
import com.powers.mind.BodyProxyManager;
import com.powers.player.PlayerPowers;
import com.powers.power.ActivationCooldowns;
import com.powers.power.AmethystDampening;
import com.powers.power.PowerEnergy;
import com.powers.power.crystals.CrystalPowerRegistry;
import com.powers.power.state.MagicShieldManager;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import com.powers.protection.ProtectionQuery;
import com.powers.testing.TestingOverrides;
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
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

import static com.powers.realm.FerrymanGuard.HAND;
import static com.powers.realm.FerrymanGuard.LANDING;
import static com.powers.realm.FerrymanLamp.LAMP;
import static com.powers.realm.FerrymanLamp.MEMORY;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

/** Real Hub, real interaction callback and the vanilla bolt tick used by storms. */
public final class FerrymanGuardGameTests {
	private static final BlockPos AISLE=LAMP.east(3).below();

	@GameTest
	public void oneCallBuysTwoBoltsOrEightSeconds(GameTestHelper h) {
		var level=hub(h);
		var caller=visitor(h,level,AISLE);
		var friend=visitor(h,level,LANDING.above());
		var other=visitor(h,level,AISLE.south());
		ready(caller);
		ready(other);
		// A same-tick dimension change precedes the entity section becoming
		// visible to a natural lightning strike. Wait for the actual visitors.
		h.runAfterDelay(6,()->{
			h.assertTrue(level.getEntitiesOfClass(ServerPlayer.class,friend.getBoundingBox()).contains(friend),"Friend still arriving");
			caller.setShiftKeyDown(true);
			friend.setShiftKeyDown(true);
			other.setShiftKeyDown(true);
			checkBolts(h,level,caller,friend,other);
			h.succeed();
		});
	}

	private static void checkBolts(GameTestHelper h, ServerLevel level, ServerPlayer caller, ServerPlayer friend, ServerPlayer other) {
		var data=PlayerPowers.get(caller);
		int energy=data.energy();
		var held=caller.getMainHandItem();
		var light=CrystalPowerRegistry.get(held.getItem());
		int cost=PowerEnergy.cost(caller,light);
		var shields=MagicShieldManager.global();
		long tick=level.getServer().getTickCount();
		h.assertTrue(tap(caller,MAIN_HAND),"The lamp did not claim the rescue");
		h.assertTrue(data.energy()==energy-cost && cost>0 && ActivationCooldowns.remainingTicks(caller,light)==600
				&& caller.getMainHandItem()==held && caller.blockPosition().equals(AISLE),"Wrong cost, timer or travel");
		var lent=shields.snapshot(friend.getUUID(),tick).orElseThrow();
		h.assertTrue(lent.maximum()==10 && lent.integrity()==10 && lent.expiresAt()==tick+160
				&& lent.sourceOwner().equals(caller.getUUID()) && !lent.dark() && !lent.reflective(),"Wrong lent ward");
		int reserve=PlayerPowers.get(other).energy();
		h.assertTrue(tap(other,MAIN_HAND) && PlayerPowers.get(other).energy()==reserve
				&& !shields.active(other.getUUID(),tick) && ActivationCooldowns.isReady(other,light),
				"A second caster bypassed the shared lamp timer or paid on cooldown");
		friend.setRemainingFireTicks(-1);
		float health=friend.getHealth();
		for (int n=1;n<=2;n++) {
			var bolt=new LightningBolt(EntityTypes.LIGHTNING_BOLT,level);
			bolt.setPos(friend.position());
			bolt.tick();
			bolt.tick();
			h.assertTrue(friend.getHealth()==health && friend.getRemainingFireTicks()==-1
					&& !level.getBlockState(friend.blockPosition()).is(Blocks.FIRE),"Bolt "+n+" left "+friend.getHealth()
					+" health from "+health+", fire ticks "+friend.getRemainingFireTicks()+", feet "
					+level.getBlockState(friend.blockPosition())+", integrity "+shields.snapshot(friend.getUUID(),tick));
			h.assertTrue(shields.snapshot(friend.getUUID(),tick).map(w->w.integrity()).orElse(0F)==10-n*5,
					"Two flashes should cost one impact");
			h.assertTrue(tap(caller,MAIN_HAND) && data.energy()==energy-cost,"Holding use spent a second charge");
		}
		h.assertTrue(!shields.active(friend.getUUID(),tick) && shields.active(caller.getUUID(),tick+159)
				&& !shields.active(caller.getUUID(),tick+160),"Broken or expired ward survived");
	}

	@GameTest
	public void lockedBlockedOrUnpaidCallsDoNotSpendOrCast(GameTestHelper h) {
		var level=hub(h);
		var p=visitor(h,level,AISLE);
		p.setItemInHand(MAIN_HAND,new ItemStack(PowersItems.LIGHT_CRYSTAL));
		var light=CrystalPowerRegistry.get(PowersItems.LIGHT_CRYSTAL);
		var data=PlayerPowers.get(p);
		int full=data.energy();
		h.assertFalse(tap(p,OFF_HAND),"Offhand activated the lamp");
		h.assertTrue(tap(p,MAIN_HAND) && !data.realmMemories().contains(MEMORY),"Skipped the lamp reading");
		data.discoverRealmMemory(MEMORY);
		p.setShiftKeyDown(false);
		h.assertFalse(FerrymanGuard.use(p,LAMP),"Ordinary crystal gesture stolen");
		p.setShiftKeyDown(true);
		p.setItemInHand(OFF_HAND,new ItemStack(Items.AMETHYST_SHARD));
		tap(p,MAIN_HAND);
		p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		h.assertFalse(AmethystDampening.update(p),"Amethyst persisted");
		for (var pos:List.of(LAMP.east(),HAND,LANDING)) {
			var before=level.getBlockState(pos);
			try {
				level.setBlock(pos,Blocks.STONE.defaultBlockState(),Block.UPDATE_CLIENTS);
				tap(p,MAIN_HAND);
			} finally {
				level.setBlock(pos,before,Block.UPDATE_CLIENTS);
			}
		}
		for (var pos:List.of(LAMP,AISLE,HAND,LANDING))
			denying(h,q->pos.equals(q.position()),()->tap(p,MAIN_HAND));
		h.assertTrue(full==data.energy() && ActivationCooldowns.isReady(p,light)
				&& !MagicShieldManager.global().active(p.getUUID(),level.getServer().getTickCount()),
				"Suppression, a broken marker or a claim still allowed a rescue");
		var shields=MagicShieldManager.global();
		long tick=level.getServer().getTickCount();
		shields.raise(p.getUUID(),12,tick+20);
		denying(h,q->q.target()!=null && !q.target().equals(p.getUUID()),()->tap(p,MAIN_HAND));
		h.assertTrue(data.energy()==full && ActivationCooldowns.isReady(p,light)
				&& shields.snapshot(p.getUUID(),tick).orElseThrow().expiresAt()==tick+20,
				"An empty rescue spent energy, extended a ward or started the cooldown");
		shields.remove(p.getUUID());
		ActivationCooldowns.start(p,light,15);
		tap(p,MAIN_HAND);
		h.assertTrue(ActivationCooldowns.remainingTicks(p,light)==15 && !shields.active(p.getUUID(),tick),
				"The lamp ignored the crystal's own cooldown");
		ActivationCooldowns.restore(p,light,0);
		data.drainEnergy(full);
		tap(p,MAIN_HAND);
		h.assertTrue(data.energy()==0 && ActivationCooldowns.isReady(p,light)
				&& !MagicShieldManager.global().active(p.getUUID(),level.getServer().getTickCount()),"No energy paid");
		data.restoreEnergy();
		h.assertTrue(tap(p,MAIN_HAND) && !ActivationCooldowns.isReady(p,light),"Failure poisoned the next valid call");
		h.succeed();
	}

	@GameTest
	public void theCallerCannotReplaceAnExistingWardOrIgnoreConsentOrProxyClaims(GameTestHelper h) {
		var level=hub(h);
		var caller=visitor(h,level,AISLE);
		ready(caller);
		var old=visitor(h,level,LANDING.above());
		var declined=visitor(h,level,LANDING.above().east());
		declined.setShiftKeyDown(false);
		var claimed=visitor(h,level,LANDING.above().west());
		var outside=visitor(h,level,LANDING.east(8).below(2));
		var silenced=visitor(h,level,LANDING.above().south());
		silenced.setItemInHand(OFF_HAND,new ItemStack(Items.AMETHYST_SHARD));
		var traveller=RiteTestPilot.survival(h);
		var origin=traveller.level();
		var home=h.absolutePos(new BlockPos(3,2,3));
		origin.getChunkAt(home);
		traveller.setPos(Vec3.atBottomCenterOf(home));
		h.assertTrue(BodyProxyManager.start(traveller,BodyProxyKind.REALM),"No real body for the traveller");
		var body=BodyProxyManager.bodyIdForOwner(traveller.getUUID());
		try {
			stand(h,level,traveller,LANDING.above().north());
			var shields=MagicShieldManager.global();
			long tick=level.getServer().getTickCount();
			shields.raise(old.getUUID(),caller.getUUID(),20,tick+20,false,false);
			shields.absorb(old.getUUID(),16,tick);
			var prior=shields.snapshot(old.getUUID(),tick);
			denying(h,q->body.equals(q.target()) || claimed.getUUID().equals(q.target()),()->tap(caller,MAIN_HAND));
			h.assertTrue(shields.active(caller.getUUID(),tick) && prior.equals(shields.snapshot(old.getUUID(),tick)),
					"Did not reach the caller or replaced a damaged ward");
			for (var p:List.of(declined,claimed,traveller,silenced,outside))
				h.assertFalse(shields.active(p.getUUID(),tick),"Ward bypassed consent, range, suppression or a claim");
			TestingOverrides.setUnrestricted(caller.getUUID(),true);
			h.assertTrue(tap(caller,MAIN_HAND) && shields.active(traveller.getUUID(),tick)
					&& shields.active(claimed.getUUID(),tick),"An unclaimed realm visitor could not receive help");
			h.assertFalse(shields.active(declined.getUUID(),tick),"Testing bypassed someone else's consent");
			// The Hub is peaceful. The body back home is genuinely vulnerable.
			var remote=(LivingEntity)origin.getEntity(body);
			h.assertTrue(remote!=null && remote.isAlive(),"Lost the physical body");
			float health=remote.getHealth();
			remote.setRemainingFireTicks(-1);
			var bolt=new LightningBolt(EntityTypes.LIGHTNING_BOLT,origin);
			bolt.setPos(remote.position());
			bolt.tick();
			bolt.tick();
			h.assertTrue(remote.getHealth()==health && remote.getRemainingFireTicks()==-1
					&& shields.snapshot(traveller.getUUID(),tick).orElseThrow().integrity()==5,
					"A real strike at home was not grounded once against the shared ward");
		} finally {
			BodyProxyManager.finish(traveller);
			TestingOverrides.clear(caller.getUUID());
		}
		h.succeed();
	}

	private static ServerLevel hub(GameTestHelper h) {
		var server=h.getLevel().getServer();
		var level=server.getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		h.assertTrue(level!=null,"Missing Middleworld");
		level.getChunkAt(LAMP);
		level.getChunkAt(LANDING);
		h.assertTrue(level.getBlockState(LAMP).is(Blocks.LANTERN) && level.getBlockState(HAND).is(Blocks.SEA_LANTERN)
				&& level.getBlockState(LANDING).is(Blocks.LODESTONE),"Lamp, statue or platform is missing");
		FerrymanGuard.clear(server);
		h.runBeforeTestEnd(()->FerrymanGuard.clear(server));
		return level;
	}

	private static void denying(GameTestHelper h,Predicate<ProtectionQuery> denied,Runnable action) {
		String key="ferryman_guard_test";
		h.assertTrue(PowerProtectionAdapters.register(key,0,q->q.action()!=ProtectionAction.RITUAL || !denied.test(q)),
				"Claim hook missing");
		try { action.run(); }
		finally { PowerProtectionAdapters.unregister(key); }
	}

	private static void ready(ServerPlayer p) {
		PlayerPowers.get(p).discoverRealmMemory(MEMORY);
		p.setItemInHand(MAIN_HAND,new ItemStack(PowersItems.LIGHT_CRYSTAL));
	}

	private static ServerPlayer visitor(GameTestHelper h,ServerLevel level,BlockPos feet) {
		var p=RiteTestPilot.survival(h);
		stand(h,level,p,feet);
		return p;
	}

	private static void stand(GameTestHelper h,ServerLevel level,ServerPlayer p,BlockPos feet) {
		h.runBeforeTestEnd(()->MagicShieldManager.global().remove(p.getUUID()));
		level.getChunkAt(feet);
		p.teleportTo(level,feet.getX()+.5,feet.getY(),feet.getZ()+.5,Set.of(),90,4,false);
		p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		p.getInventory().setSelectedSlot(1);
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		p.setOnGround(true);
		p.setShiftKeyDown(true);
	}

	private static boolean tap(ServerPlayer p,InteractionHand hand) {
		var hit=new BlockHitResult(Vec3.atCenterOf(LAMP),Direction.EAST,LAMP,false);
		return UseBlockCallback.EVENT.invoker().interact(p,p.level(),hand,hit)==InteractionResult.SUCCESS;
	}
}
