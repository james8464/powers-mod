package com.powers.realm;

import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.power.MagicUseGate;
import com.powers.realm.worldgen.LensHill;
import com.powers.realm.worldgen.Mire;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.testing.TestingOverrides;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import com.powers.PowerStatusEffects;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import java.util.Comparator;
import java.util.Map;
import java.util.WeakHashMap;

/** A quiet return to the Hush. Failed walks never take away the ordinary exit. */
final class QuietCrossing {
	static final String MEMORY="scarlet_quiet_return", REUSE="powers:twin_veil";
	private static final Map<ServerPlayer,QuietCrossing> WALKS=new WeakHashMap<>();
	private final long end;
	private boolean gate;

	private QuietCrossing(long now) { end=now+2400; }

	private static boolean open(ServerPlayer p) {
		return TestingOverrides.unrestricted(p.getUUID()) || PlayerPowers.get(p).realmMemories().contains(ScarletScreen.MEMORY);
	}

	static boolean touch(Player who,BlockPos pos) {
		boolean enter=LensHill.EYE.equals(pos);
		boolean read=ScarletRestart.ALTAR.equals(pos);
		if (!enter && !read && !Mire.LANDING.equals(pos)) return false;
		if (!who.getMainHandItem().isEmpty() || who.isSpectator() || !who.isAlive()
				|| !enter && !who.getOffhandItem().is(Items.SPYGLASS)
				|| RealmAtlas.of(who.level())!=RealmAtlas.BETWEEN || !who.isWithinBlockInteractionRange(pos,0)
				|| !who.level().getBlockState(pos).is(Blocks.LODESTONE)) return false;
		if (who instanceof ServerPlayer p && TideKeeper.ready(p,pos) && RealmTether.capture(p).matches(p)) {
			if (read) finish(p);
			else if (enter && !open(p)) hint(p,"Tune the Rose Exchange west of the lodge first.");
			else if (enter && !p.getOffhandItem().is(Items.SPYGLASS)) hint(p,"Place a spyglass in your other hand. Leave the lightning here.");
			else RosePassage.start(p,pos,enter?RosePassage.Path.QUIET:RosePassage.Path.KEEP);
		}
		return true;
	}

	static boolean intact(ServerPlayer p,BlockPos source,RosePassage.Path path) {
		return p.getOffhandItem().is(Items.SPYGLASS) && p.level().getBlockState(source).is(Blocks.LODESTONE)
				&& (path==RosePassage.Path.QUIET ? LensHill.EYE.equals(source) && open(p) : Mire.LANDING.equals(source));
	}

	static void arrive(ServerPlayer p,boolean start) {
		if (start) WALKS.put(p,new QuietCrossing(p.level().getGameTime()));
		else WALKS.remove(p);
	}

	private boolean walking(ServerPlayer p) {
		return p.isAlive() && !p.isRemoved() && !p.hasDisconnected() && !p.isSpectator() && !p.isPassenger()
				&& !p.isSprinting() && !p.getAbilities().flying && !p.isFallFlying() && p.hurtTime==0
				&& RealmAtlas.of(p.level())==RealmAtlas.BETWEEN && p.level().getGameTime()<end
				&& Math.abs(p.getX()-3200.5)<75 && p.getZ()>2080 && p.getZ()<2290;
	}

	static void initialize() {
		ServerTickEvents.END_SERVER_TICK.register(server->{
			if (WALKS.isEmpty() || !com.powers.time.TemporalClocks.worldAdvances(server)) return;
			WALKS.entrySet().removeIf(entry->{
				var p=entry.getKey();
				var walk=entry.getValue();
				if (p.level().getServer()!=server) return false;
				if (!walk.walking(p)) {
					if (!p.hasDisconnected()) hint(p,"The visor stirred. Return via the southern landing with a spyglass offhand and try again.");
					return true;
				}
				if (!walk.gate && Math.abs(p.getX()-3200.5)<=4 && p.getZ()>=2123 && p.getZ()<2138
						&& p.getY()>=71 && p.getY()<76 && p.onGround()) {
					walk.gate=true;
					hint(p,"The writing fades underfoot. Climb the red stairs and touch the visor with your spyglass offhand.");
				}
				return false;
			});
		});
		UseItemCallback.EVENT.register((who,level,hand)->{
			if (hand!=InteractionHand.MAIN_HAND || !who.isShiftKeyDown() || who.isSpectator()
					|| !who.getMainHandItem().is(Items.ECHO_SHARD) || !who.getOffhandItem().is(Items.SPYGLASS))
				return InteractionResult.PASS;
			if (who instanceof ServerPlayer p) veil(p);
			return InteractionResult.SUCCESS;
		});
	}

	private static void finish(ServerPlayer p) {
		var walk=WALKS.get(p);
		if (walk==null || !walk.walking(p) || !walk.gate) {
			hint(p,"Start at Glass Keep. Walk through the lower arch and up the stairs without sprinting, flying or taking a hit.");
			return;
		}
		WALKS.remove(p);
		if (PlayerPowers.get(p).discoverRealmMemory(MEMORY)) PowersPackets.syncTo(p);
		hint(p,"The visor sleeps. Twin Veil learned. Crouch and use an echo shard with a spyglass offhand. To enter the armour, put the shard offhand and touch the visor empty-handed.");
	}

	private static boolean eligible(ServerPlayer p) {
		return p.isAlive() && !p.isSpectator() && !p.hasEffect(MobEffects.INVISIBILITY)
				&& MagicUseGate.ongoingAllowed(p) && OrangeInquiry.allowed(p,p.blockPosition())
				&& (TestingOverrides.cooldownsDisabled(p.getUUID()) || PlayerPowers.get(p).cooldownReadyAt(REUSE)<=p.level().getGameTime());
	}

	private static void veil(ServerPlayer p) {
		if (!TestingOverrides.unrestricted(p.getUUID()) && !PlayerPowers.get(p).realmMemories().contains(MEMORY)) {
			hint(p,"Learn Twin Veil at Glass Keep in Scarlet Wood."); return;
		}
		if (!eligible(p) || !MagicUseGate.passes(p,false,REUSE)) {
			hint(p,"The veil needs a clear signal and a minute between casts."); return;
		}
		var partner=p.level().players().stream().filter(q->q!=p && p.distanceToSqr(q)<=16 && q.isShiftKeyDown()
				&& q.getOffhandItem().is(Items.SPYGLASS) && KingdomAnswers.acceptsRescue(p,q)
				&& p.hasLineOfSight(q) && eligible(q))
				.min(Comparator.comparingDouble((ServerPlayer q)->p.distanceToSqr(q)).thenComparing(ServerPlayer::getUUID));
		if (hide(p)) partner.ifPresent(QuietCrossing::hide);
	}

	private static boolean hide(ServerPlayer p) {
		if (!p.addEffect(PowerStatusEffects.hidden(MobEffects.INVISIBILITY,240,0,false,true))) return false;
		if (!TestingOverrides.cooldownsDisabled(p.getUUID())) PlayerPowers.get(p).setCooldown(REUSE,p.level().getGameTime()+1200);
		hint(p,"Twelve seconds. Armour and held items still show.");
		return true;
	}

	private static void hint(ServerPlayer p,String line) {
		p.sendSystemMessage(Component.literal("Glass Keep · "+line).withColor(0xffc6a0));
	}
}
