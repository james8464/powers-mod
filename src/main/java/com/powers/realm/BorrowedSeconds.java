package com.powers.realm;

import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.power.MagicUseGate;
import com.powers.protection.PowerProtection;
import com.powers.realm.worldgen.FerryFold;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.testing.TestingOverrides;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/** The watchmaker held the wound at the instant of injury. The patient could still run. */
public final class BorrowedSeconds {
	static final BlockPos VAULT=new BlockPos(2368,-8,2009);
	static final String RELAY="scarlet_sky_vault";
	static final String LEARNED="bellwake_borrowed_seconds", READY="powers:borrowed_seconds";
	private static final String LESSON="Take a clock to the birch pig pen east of the Hub. Touch the lapis at "+FerryFold.DIAL.toShortString()+" with the clock.";
	private static final String USE="Crouch and use a clock on a teammate. Unteamed friends must both crouch. For yourself, crouch and use the clock in your off hand with the other empty.";
	private static final Map<ServerPlayer,Stay> ACTIVE=new IdentityHashMap<>();
	private static final int WINDOW=200, EXTRA=100;
	private record Stay(ServerLevel level,RealmTether tether,long until,boolean seconds,long chimeUntil) {
		boolean valid(ServerPlayer p) {
			return level.getGameTime()<until && p.level()==level && present(p) && tether.matches(p)
					&& MagicUseGate.ongoingAllowed(p) && OrangeInquiry.allowed(p,p.blockPosition());
		}
	}

	private BorrowedSeconds() {}

	private static String duration(List<String> log) {
		return log.contains(Vanished.DIAL_MEMORY)?"fifteen seconds":"ten seconds";
	}

	public static String guide(List<String> log) {
		return log.contains(LEARNED)?USE+" You have "+duration(log)+" to reach safety. A fresh blow will still land.":LESSON;
	}

	static boolean wind(Player who,BlockPos pos) {
		if (VAULT.equals(pos) && who.getMainHandItem().is(Items.CLOCK) && !who.isSpectator()
				&& RealmAtlas.of(who.level())==RealmAtlas.BETWEEN && who.isWithinBlockInteractionRange(pos,0)
				&& who.level().getBlockState(pos).is(Blocks.LODESTONE)) {
			if (who instanceof ServerPlayer p && present(p) && TideKeeper.ready(p,pos) && RealmTether.capture(p).matches(p)) {
				var data=PlayerPowers.get(p);
				var log=data.realmMemories();
				if (!TestingOverrides.unrestricted(p.getUUID()) && !log.contains(LEARNED)) tell(p,LESSON);
				else if (!TestingOverrides.unrestricted(p.getUUID()) && !log.contains(WardMask.MEMORY))
					tell(p,"Mask your pulse at the Quiet Ward first.");
				else {
					if (data.discoverRealmMemory(RELAY)) PowersPackets.syncTo(p);
					tell(p,"Crouch and use a compass with a clock offhand. The weakest caller crouching with dust offhand gets your time.");
				}
			}
			return true;
		}
		if (!FerryFold.DIAL.equals(pos) || !who.getMainHandItem().is(Items.CLOCK) || who.isSpectator()
				|| RealmAtlas.of(who.level())!=RealmAtlas.BETWEEN || !who.isWithinBlockInteractionRange(pos,0)
				|| !who.level().hasChunk(pos.getX()>>4,pos.getZ()>>4) || !who.level().getBlockState(pos).is(Blocks.LAPIS_BLOCK))
			return false;
		if (who instanceof ServerPlayer p && FerrymanGuard.present(p) && TideKeeper.ready(p,pos)) {
			if (PlayerPowers.get(p).discoverRealmMemory(LEARNED)) {
				PowersPackets.syncTo(p);
				tell(p,"The keeper stopped the fever. The little one ran straight out of the pen.");
			}
			tell(p,"Hold off burning, Wither, freezing, drowning or starvation for "+duration(PlayerPowers.get(p).realmMemories())+". "+USE);
			BeaconRescue.sound(p,p.position(),SoundEvents.AMETHYST_BLOCK_CHIME,1.3F);
		}
		return true;
	}

	static void initialize() {
		UseEntityCallback.EVENT.register((who,level,hand,target,hit)->{
			if (!(target instanceof Player) || hand!=InteractionHand.MAIN_HAND || !who.getMainHandItem().is(Items.CLOCK)
					|| !who.isShiftKeyDown() || who.isSpectator()) return InteractionResult.PASS;
			if (who instanceof ServerPlayer p && target instanceof ServerPlayer ally) lend(p,ally,false);
			return InteractionResult.SUCCESS;
		});
		// A clock in the main hand still finds the Ferryman in the Light Realm.
		UseItemCallback.EVENT.register((who,level,hand)->{
			if (!who.isShiftKeyDown() || !who.getOffhandItem().is(Items.CLOCK) || who.isSpectator()) return InteractionResult.PASS;
			if (hand==InteractionHand.MAIN_HAND && who.getMainHandItem().is(Items.COMPASS)) {
				if (who instanceof ServerPlayer p) relay(p);
				return InteractionResult.SUCCESS;
			}
			if (hand==InteractionHand.OFF_HAND && !who.getMainHandItem().isEmpty()
					|| hand==InteractionHand.MAIN_HAND && !who.getMainHandItem().is(Items.FEATHER)) return InteractionResult.PASS;
			if (who instanceof ServerPlayer p) lend(p,p,false);
			return InteractionResult.SUCCESS;
		});
	}

	private static boolean present(ServerPlayer p) {
		return p.isAlive() && !p.hasDisconnected() && !p.isRemoved() && !p.isSpectator() && !p.isSleeping();
	}

	private static void relay(ServerPlayer p) {
		var data=PlayerPowers.get(p);
		if (!TestingOverrides.unrestricted(p.getUUID()) && !data.realmMemories().contains(RELAY)) {
			tell(p,"Carry a clock through the north gallery of the Quiet Ward to the Sky Vault.");
			return;
		}
		if (!present(p) || !MagicUseGate.ongoingAllowed(p) || !OrangeInquiry.allowed(p,p.blockPosition())) return;
		if (!TestingOverrides.cooldownsDisabled(p.getUUID()) && data.cooldownReadyAt(READY)>p.level().getGameTime()) {
			tell(p,"The spring is still winding.");
			return;
		}
		var patient=WatchSignal.caller(p,true);
		if (patient==null) tell(p,"No call within 192 blocks. Crouch with redstone dust offhand to call.");
		else if (lend(p,patient,true)) tell(p,"Your time went to "+patient.getName().getString()+".");
	}

	private static boolean lend(ServerPlayer p,ServerPlayer ally,boolean relay) {
		if (!present(p) || !present(ally) || p.level()!=ally.level() || !p.isShiftKeyDown()
				|| p!=ally && (!KingdomAnswers.acceptsRescue(p,ally)
				|| !relay && (!p.isWithinEntityInteractionRange(ally,0) || !p.hasLineOfSight(ally)))) return false;
		var data=PlayerPowers.get(p);
		boolean free=TestingOverrides.unrestricted(p.getUUID());
		var log=data.realmMemories();
		boolean seconds=free || log.contains(LEARNED);
		boolean feather=(p==ally?p.getMainHandItem():p.getOffhandItem()).is(Items.FEATHER);
		boolean chime=feather && (free || log.contains(MeridianTrial.LEARNED));
		if (feather && !chime) return tell(p,"Read the four clocks in the House of Hours before trusting the feather.");
		if (!chime && !seconds) return tell(p,LESSON);
		if (!MagicUseGate.passes(p,false,READY) || !OrangeInquiry.allowed(p,p.blockPosition())
				|| !RealmTether.capture(p).matches(p) || !PowerProtection.mayRitual(p,p.level(),ally.blockPosition())) return false;
		long now=p.level().getGameTime();
		boolean timed=!TestingOverrides.cooldownsDisabled(p.getUUID());
		if (timed && data.cooldownReadyAt(READY)>now)
			return tell(p,"The spring needs "+((data.cooldownReadyAt(READY)-now+19)/20)+" more seconds.");
		var old=ACTIVE.get(ally);
		if (old!=null && old.valid(ally)) return tell(p,"The hands have already stopped.");
		if (!(p.level() instanceof ServerLevel level)) return false;
		// Only the environmental ward gains time. A feather always buys one landing in ten seconds.
		long until=now+WINDOW+(seconds && log.contains(Vanished.DIAL_MEMORY)?EXTRA:0);
		var stay=new Stay(level,RealmTether.capture(ally),until,seconds,chime?now+WINDOW:Long.MIN_VALUE);
		if (!stay.valid(ally)) return false;
		ACTIVE.put(ally,stay);
		HiddenSupper.share(p,ally);
		// Closing the loop saves time only when lending the ward to someone else.
		if (timed) data.setCooldown(READY,now+(p!=ally && seconds && log.contains(FirstHour.CLOSED)?600:1200));
		PowersPackets.syncTo(p);
		BeaconRescue.sound(ally,ally.position(),SoundEvents.BELL_RESONATE,1.6F);
		String cover=seconds?"Get clear in "+duration(log)+". Fresh blows still hurt.":"";
		String fall=chime?"Last Chime · One landing in ten seconds.":"";
		tell(ally,seconds && chime?cover+" "+fall:seconds?cover:fall);
		if (p!=ally) tell(p,ally.getName().getString()+" has "+(seconds?duration(log):"ten seconds")+".");
		return true;
	}

	private static boolean tell(ServerPlayer p,String line) {
		p.sendSystemMessage(Component.literal("Borrowed seconds · "+line).withColor(0x9CDDF0));
		return false;
	}

	/** Last Chime spends exactly one fall. Keep any time left on the environmental ward. */
	public static boolean holds(ServerPlayer p,DamageSource source) {
		if (ACTIVE.isEmpty() || source.getEntity()!=null || source.getDirectEntity()!=null) return false;
		var stay=ACTIVE.get(p);
		if (stay==null) return false;
		boolean landing=source.is(DamageTypes.FALL) && stay.level.getGameTime()<stay.chimeUntil;
		if (!landing && !(stay.seconds && (source.is(DamageTypes.ON_FIRE) || source.is(DamageTypes.WITHER)
				|| source.is(DamageTypes.FREEZE) || source.is(DamageTypes.DROWN) || source.is(DamageTypes.STARVE)))) return false;
		if (!stay.valid(p)) {
			ACTIVE.remove(p);
			return false;
		}
		if (landing) {
			if (stay.seconds) ACTIVE.put(p,new Stay(stay.level,stay.tether,stay.until,true,Long.MIN_VALUE));
			else ACTIVE.remove(p);
			BeaconRescue.sound(p,p.position(),SoundEvents.BELL_RESONATE,.76F);
			tell(p,"The ground rang like a bell. The next fall is yours.");
		}
		return true;
	}

	public static void tick(MinecraftServer server) {
		if (ACTIVE.isEmpty()) return;
		ACTIVE.entrySet().removeIf(e->{
			var stay=e.getValue();
			if (stay.level.getServer()!=server) return false;
			var p=e.getKey();
			if (!stay.valid(p)) {
				if (present(p)) tell(p,"The clock is running again.");
				return true;
			}
			long left=stay.until-stay.level.getGameTime();
			if (left<=60 && left%20==0) BeaconRescue.sound(p,p.position(),SoundEvents.AMETHYST_BLOCK_CHIME,.7F+left/100F);
			return false;
		});
	}

	public static void clear(MinecraftServer server) {
		ACTIVE.values().removeIf(stay->stay.level.getServer()==server);
	}
}
