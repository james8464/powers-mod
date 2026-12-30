package com.powers.realm;

import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.power.MagicUseGate;
import com.powers.power.PowerTargeting;
import com.powers.realm.worldgen.CinderBank;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import static com.powers.realm.worldgen.CinderBreach.CENTRE;
import static com.powers.realm.worldgen.CinderBreach.EAST;
import static com.powers.realm.worldgen.CinderBreach.WEST;
import static com.powers.realm.worldgen.CinderYard.HORN;

/** One open circuit per bank. The bell lets a second visitor share the first visitor's unfinished strikes. */
public final class CinderSignal {
	static final String COMPLETE="cinder_bank_severed";
	private static final List<BlockPos> RODS=List.of(WEST,CENTRE,EAST);
	private static final int ALL=7, WINDOW=1800;
	private static final Map<ServerLevel,CinderSignal> COURTS=new IdentityHashMap<>();
	private final Map<ServerPlayer,Caller> callers=new IdentityHashMap<>();
	private int age,mask;

	private CinderSignal() {}

	private record Caller(RealmTether tether,CinderVeil veil) {}

	public static String guide(boolean here,boolean exit) {
		if (!here) return "Take a pufferfish to Blackcap Bend. Hold it off hand. Crouch and touch the arrival stone with your empty hand.";
		if (exit) return "Go south through the ford. Crouch and touch the lodestone at "+CinderBank.LANDING.toShortString()+" with both hands empty.";
		return "Pufferfish off hand. Each of you touch the bell at "+HORN.toShortString()+" with an empty hand. Take the red steps. Strike the centre rod with Lightning Strike, then both flanks.";
	}

	private static boolean within(ServerPlayer p) {
		return RealmAtlas.of(p.level())==RealmAtlas.BETWEEN && p.distanceToSqr(Vec3.atCenterOf(CENTRE))<=56*56;
	}

	/** A held cast cannot turn into a live strike when the last conductor falls. */
	public static boolean inCourt(ServerPlayer p) {
		return within(p) && LoadedChunks.contains(p.level(),CENTRE) && p.level().getBlockState(CENTRE.below()).is(Blocks.GOLD_BLOCK);
	}

	private static void say(ServerPlayer p,String line) {
		p.sendSystemMessage(Component.literal("Cinder Bank · "+line).withColor(0xFFC58E));
	}

	private String next() {
		return switch (mask) {
			case 0 -> "Use Lightning Strike on the centre rod or its gold base.";
			case 2 -> "The sky is through. Strike the west and east rods to break the circuit.";
			case 3 -> "One link left. Strike the east rod.";
			case 6 -> "One link left. Strike the west rod.";
			default -> "The last link snapped. The forest can heal now.";
		};
	}

	static boolean use(Player who,BlockPos pos) {
		if (!HORN.equals(pos) || !who.getMainHandItem().isEmpty() || who.isSpectator()
				|| !who.getOffhandItem().is(Items.PUFFERFISH) || !who.isWithinBlockInteractionRange(pos,0)
				|| RealmAtlas.of(who.level())!=RealmAtlas.BETWEEN || !who.level().hasChunk(pos.getX()>>4,pos.getZ()>>4)
				|| !who.level().getBlockState(pos).is(Blocks.BELL)) return false;
		if (!(who instanceof ServerPlayer p) || !(p.level() instanceof ServerLevel level)) return true;
		if (!FerrymanGuard.present(p) || !TideKeeper.ready(p,pos) || !within(p) || !works(p)) {
			say(p,"The watch cannot answer. Check the bell, three gold plinths and nearby wards.");
			return true;
		}
		var trial=COURTS.computeIfAbsent(level,k->new CinderSignal());
		if (trial.mask==ALL || trial.callers.containsKey(p)) {
			say(p,trial.next());
			return true;
		}
		if (trial.callers.size()>=16) {
			say(p,"The watch is full. Wait for the next bell.");
			return true;
		}
		var veil=new CinderVeil(p);
		trial.callers.put(p,new Caller(RealmTether.capture(p),veil));
		BeaconRescue.sound(p,Vec3.atCenterOf(HORN),SoundEvents.BELL_BLOCK,.7F);
		veil.show(trial.mask);
		say(p,"Climb the red stairs. "+trial.next()+" Each ally must ring in. "+((WINDOW-trial.age+19)/20)+" seconds left.");
		return true;
	}

	private static boolean works(ServerPlayer p) {
		var level=p.level();
		if (!LoadedChunks.contains(level,HORN) || !level.getBlockState(HORN).is(Blocks.BELL)
				|| !level.getBlockState(HORN.below()).is(Blocks.CHISELED_POLISHED_BLACKSTONE)
				|| !OrangeInquiry.allowed(p,HORN)) return false;
		for (var rod:RODS) {
			if (!LoadedChunks.contains(level,rod) || !level.getBlockState(rod.below()).is(Blocks.GOLD_BLOCK)
					|| !OrangeInquiry.siteAllowed(p,rod) || !OrangeInquiry.siteAllowed(p,rod.below())) return false;
			var state=level.getBlockState(rod);
			if (!state.is(Blocks.LIGHTNING_ROD.waxed().unaffected()) || state.getValue(BlockStateProperties.FACING)!=Direction.UP)
				return false;
		}
		return true;
	}

	private void prune(boolean checkSite) {
		callers.entrySet().removeIf(e->{
			var p=e.getKey();
			if (!p.hasDisconnected() && !p.isRemoved() && p.isAlive() && !p.isSpectator() && !p.isSleeping()
					&& !p.isPassenger() && !p.isVehicle() && within(p) && e.getValue().tether.matches(p)
					&& MagicUseGate.ongoingAllowed(p) && (!checkSite || works(p))) return false;
			e.getValue().veil.clear();
			return true;
		});
	}

	/** Both sword and slotted casts reach this path after ordinary access checks. */
	public static boolean aim(ServerPlayer player) {
		var trial=COURTS.get(player.level());
		if (trial==null || !trial.callers.containsKey(player)) {
			say(player,"Ring the watch bell with a pufferfish in your off hand to join.");
			return false;
		}
		if (trial.mask==ALL) return false;
		trial.prune(true);
		if (!trial.callers.containsKey(player)) return false;
		var eye=player.getEyePosition();
		double range=0;
		for (var rod:RODS) {
			var bounds=new AABB(rod).expandTowards(0,-1,0);
			if (bounds.clip(eye,eye.add(player.getLookAngle().scale(64))).isPresent()) {
				range=Math.min(64,eye.distanceTo(Vec3.atCenterOf(rod))+1.75);
				break;
			}
		}
		if (range==0) {
			say(player,trial.next());
			return false;
		}
		var end=eye.add(player.getLookAngle().scale(range));
		if (!LoadedChunks.insideWorld(player.level(),new AABB(eye,end).inflate(.01))) return false;
		var hit=PowerTargeting.raycast(player,range);
		if (hit instanceof BlockHitResult block && hit.getType()==HitResult.Type.BLOCK) {
			var at=block.getBlockPos();
			for (int i=0;i<RODS.size();i++) {
				var rod=RODS.get(i);
				int bit=1<<i;
				if ((!at.equals(rod) && !at.equals(rod.below())) || (bit!=2 && trial.mask==0) || (trial.mask&bit)!=0) continue;
				trial.strike(rod,bit);
				return true;
			}
		}
		say(player,hit.getType()==HitResult.Type.ENTITY?"Your shot is blocked. Find a clear angle.":trial.next());
		return false;
	}

	private void strike(BlockPos rod,int bit) {
		mask|=bit;
		for (var e:callers.entrySet()) {
			var player=e.getKey();
			var veil=e.getValue().veil;
			veil.show(mask);
			veil.strike(rod);
			say(player,next());
			if (mask==ALL && PlayerPowers.get(player).discoverRealmMemory(COMPLETE)) PowersPackets.syncTo(player);
		}
		if (mask==ALL) age=0;
	}

	private void dismiss() {
		for (var caller:callers.values()) caller.veil.clear();
		callers.clear();
	}

	public static void tick(MinecraftServer server) {
		if (COURTS.isEmpty()) return;
		COURTS.entrySet().removeIf(e->{
			if (e.getKey().getServer()!=server) return false;
			var trial=e.getValue();
			trial.prune(++trial.age%10==0);
			if (trial.callers.isEmpty()) return true;
			for (var caller:trial.callers.values()) caller.veil.tick();
			if (trial.age<(trial.mask==ALL?16:WINDOW)) return false;
			if (trial.mask!=ALL) for (var p:trial.callers.keySet()) say(p,"The watch has ended. Ring again to try another crossing.");
			trial.dismiss();
			return true;
		});
	}

	public static void clear(MinecraftServer server) {
		COURTS.entrySet().removeIf(e->{
			if (e.getKey().getServer()!=server) return false;
			e.getValue().dismiss();
			return true;
		});
	}
}
