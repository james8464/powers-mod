package com.powers.realm;

import com.powers.fx.PowerFx;
import com.powers.mind.BodyProxyKind;
import com.powers.mind.BodyProxyManager;
import com.powers.mind.MindSessionManager;
import com.powers.player.PlayerPowers;
import com.powers.power.MagicUseGate;
import com.powers.power.crystals.RealmWaystep;
import com.powers.power.state.EntityFreezeController;
import com.powers.power.state.GlobalTimeStopManager;
import com.powers.power.travel.SafeDestinationResolver;
import com.powers.power.travel.TravelChunkLoader;
import com.powers.power.travel.TravelKind;
import com.powers.protection.PowerProtection;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.time.TemporalClocks;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import static com.powers.realm.worldgen.BirchHollow.ANCHOR;
import static com.powers.realm.worldgen.BirchHollow.LAMP;
import static com.powers.realm.worldgen.CanopyRiver.SPLASH;

/** A one-way crossing. The hull and the people in it stay the same entities, even in flight. */
public final class CanopyPassage {
	private static final String ROUTE="canopy_drop";
	private static final String LOST="The current let go. Hold still under the lamp and try again.";
	private static final String CLOSED="The far pool is closed. Your boat stays here.";
	static final int DROP=82;
	private static final int WINDOW=120, BRACE=12, FLIGHT_LIMIT=100;
	private static final Map<Boat,CanopyPassage> ACTIVE=new IdentityHashMap<>();
	private final Boat boat;
	private final ServerLevel level;
	private final Vec3 start;
	private final Rider helm,guest;
	private int waiting,brace=-1,flight;
	private boolean loading,splashed;
	private BlockPos lane;

	private CanopyPassage(Boat boat,ServerPlayer driver,ServerPlayer other) {
		this.boat=boat;
		level=driver.level();
		start=boat.position();
		helm=new Rider(driver);
		guest=other==null?null:new Rider(other);
	}

	// The hanging lantern is within reach of both seats. Only the hand of the
	// actual passenger can sign for that seat. Dismounting cancels the crossing.
	static boolean use(Player player,InteractionHand hand,BlockPos pos) {
		if (hand!=InteractionHand.MAIN_HAND || !LAMP.equals(pos) || !player.getMainHandItem().isEmpty()
				|| player.isSpectator() || !player.isAlive() || RealmAtlas.of(player.level())!=RealmAtlas.BETWEEN
				|| !player.isWithinBlockInteractionRange(pos,0) || !player.level().hasChunk(pos.getX()>>4,pos.getZ()>>4)
				|| !player.level().getBlockState(pos).is(Blocks.SEA_LANTERN)) return false;
		if (!(player instanceof ServerPlayer p)) return true;
		if (!(p.getVehicle() instanceof Boat hull) || hull.getClass()!=Boat.class || !visible(p))
			return hint(p,"Row a plain boat under this light. Each rider touches it with an empty hand to cross to Green.");
		var trip=ACTIVE.get(hull);
		if (trip==null) {
			var seats=hull.getPassengers();
			if (seats.isEmpty() || seats.size()>2 || !(seats.getFirst() instanceof ServerPlayer driver)
					|| seats.size()==2 && !(seats.getLast() instanceof ServerPlayer))
				return hint(p,"Only one or two riders. Leave cargo and creatures ashore.");
			trip=new CanopyPassage(hull,driver,seats.size()==2?(ServerPlayer)seats.getLast():null);
		}
		if (trip.lane!=null || trip.loading || trip.brace>=0) return true;
		var rider=trip.helm.p==p?trip.helm:trip.guest;
		if (rider==null || rider.p!=p || !trip.together()) {
			trip.end(LOST);
			return hint(p,LOST);
		}
		if (rider.agreed) return true;
		if (!trip.open()) {
			trip.end("");
			return hint(p,"The boat cannot cross. Check for wards, leads or another crossing.");
		}
		ACTIVE.put(hull,trip);
		rider.agreed=true;
		BeaconRescue.sound(p,Vec3.atCenterOf(LAMP),SoundEvents.AMETHYST_BLOCK_CHIME,rider==trip.helm?.9F:1.2F);
		if (!trip.helm.agreed || trip.guest!=null && !trip.guest.agreed) {
			trip.tell("Green’s lake lies below the clouds. Both riders must tap the lamp empty-handed. Keep still.");
		} else {
			trip.brace=0;
			trip.tell("Stay seated. Look down for the lake.");
		}
		return true;
	}

	private static boolean visible(ServerPlayer p) {
		var eye=p.getEyePosition();
		var lamp=Vec3.atCenterOf(LAMP);
		return LoadedChunks.insideWorld(p.level(),new AABB(eye,lamp).inflate(.01))
				&& p.level().clip(new ClipContext(eye,lamp,ClipContext.Block.OUTLINE,ClipContext.Fluid.NONE,p))
						.getBlockPos().equals(LAMP);
	}

	private boolean together() {
		var server=level.getServer();
		if (boat.isRemoved() || boat.level()!=level || boat.isPassenger() || boat.getLeashData()!=null
				|| boat.isNoGravity() || boat.getHurtTime()>0 || EntityFreezeController.isFrozen(boat)
				|| GlobalTimeStopManager.isStopped(server) || !TemporalClocks.worldAdvances(server)
				|| boat.position().distanceToSqr(start)>.81 || !underLamp(boat.position())
				|| boat.getControllingPassenger()!=helm.p) return false;
		var seats=boat.getPassengers();
		return seats.size()==(guest==null?1:2) && seats.getFirst()==helm.p && helm.present(this,loading)
				&& (guest==null || seats.getLast()==guest.p && guest.present(this,false));
	}

	static boolean underLamp(Vec3 pos) {
		double dx=pos.x-LAMP.getX()-.5,dz=pos.z-LAMP.getZ()-.5;
		return dx*dx+dz*dz<=4 && pos.y>=LAMP.getY()-5 && pos.y<LAMP.getY()-3.9;
	}

	private boolean open() {
		var wet=BlockPos.containing(boat.getX(),LAMP.getY()-5,boat.getZ());
		return LoadedChunks.contains(level,LAMP) && LoadedChunks.contains(level,wet)
				&& level.getBlockState(LAMP).is(Blocks.SEA_LANTERN)
				&& level.getBlockState(ANCHOR).is(Blocks.CHISELED_COPPER.waxed().weathered())
				&& level.getBlockState(wet).is(Blocks.WATER) && Leashable.leashableLeashedTo(boat).isEmpty()
				&& helm.open(boat) && (guest==null || guest.open(boat));
	}

	public static void tick(MinecraftServer server) {
		if (ACTIVE.isEmpty()) return;
		// An already-loaded destination resolves synchronously and can close the voyage here.
		for (var trip:List.copyOf(ACTIVE.values()))
			if (trip.level.getServer()==server) trip.step();
	}

	private void step() {
		if (lane!=null) {
			fall();
			return;
		}
		if (!together() || ++waiting>WINDOW+BRACE+TravelChunkLoader.DEFAULT_BUDGET.waitTicks()+2) {
			end(LOST);
			return;
		}
		if (loading) return;
		if (brace<0) {
			if (waiting>=WINDOW) end("The second hand never came. Touch the light to begin again.");
			return;
		}
		if (++brace<BRACE) return;
		if (!open()) { end(LOST); return; }
		loading=true;
		if (!TravelChunkLoader.request(helm.id,level,SPLASH,ROUTE,(server,id)->launch(),(server,id)->end(CLOSED))) end(CLOSED);
	}

	private void launch() {
		if (ACTIVE.get(boat)!=this) return;
		if (!loading || !TravelChunkLoader.owns(helm.id,ROUTE) || !together() || !open() || !deepWater(level)) {
			end(CLOSED);
			return;
		}
		// Two crews can come through together. Never stack hulls on the same trajectory.
		for (var slot:List.of(SPLASH.west(3),SPLASH.east(3))) {
			if (!clearLane(slot) || !helm.permitted(slot) || guest!=null && !guest.permitted(slot)) continue;
			var destination=Vec3.atBottomCenterOf(slot.above(DROP));
			var velocity=new Vec3(0,-.12,-.14);
			if (boat.teleport(new TeleportTransition(level,destination,velocity,180,0,TeleportTransition.DO_NOTHING))!=boat) break;
			// Looking up at the lamp would leave the lake behind the rider's head.
			helm.lookDown();
			if (guest!=null) guest.lookDown();
			lane=slot;
			boat.resetFallDistance();
			PowerFx.burst(level,start,ParticleTypes.SPLASH,14,.46,.08);
			PowerFx.sound(level,start,SoundEvents.BOAT_PADDLE_WATER,.85F,.7F);
			PowerFx.sound(level,destination,SoundEvents.TRIDENT_RIPTIDE_1.value(),.7F,.86F);
			return;
		}
		end(CLOSED);
	}

	// The entire safety pool lies inside one chunk. Check height and actual
	// water columns only at commitment, never generate a neighbour or load it synchronously.
	static boolean deepWater(ServerLevel level) {
		var chunk=level.getChunkSource().getChunkNow(SPLASH.getX()>>4,SPLASH.getZ()>>4);
		if (chunk==null || !LoadedChunks.insideWorld(level,new AABB(
				Vec3.atCenterOf(SPLASH.offset(-6,-11,-6)),Vec3.atCenterOf(SPLASH.offset(6,48,6))).inflate(.49))) return false;
		var cell=new BlockPos.MutableBlockPos();
		for (int x=SPLASH.getX()-6;x<=SPLASH.getX()+6;x++) for (int z=SPLASH.getZ()-6;z<=SPLASH.getZ()+6;z++) {
			if (chunk.getHeight(Heightmap.Types.WORLD_SURFACE,x,z)!=SPLASH.getY()) return false;
			for (int y=SPLASH.getY();y>SPLASH.getY()-12;y--) {
				var state=chunk.getBlockState(cell.set(x,y,z));
				if (!state.is(Blocks.WATER) || !state.getFluidState().isSource()) return false;
			}
		}
		return true;
	}

	private boolean clearLane(BlockPos slot) {
		for (var trip:ACTIVE.values())
			if (trip.level==level && slot.equals(trip.lane) && !trip.splashed) return false;
		var path=new AABB(Vec3.atCenterOf(slot).add(-2.45,-.25,-5.5),Vec3.atCenterOf(slot).add(2.45,DROP+3,2.45));
		return level.getEntities(boat,path,e->!e.isSpectator() && (e instanceof LivingEntity || e instanceof AbstractBoat)).isEmpty();
	}

	private void fall() {
		var pos=boat.position();
		boolean near=boat.level()==level && !boat.isRemoved() && overLake(pos);
		if (!splashed && near && pos.y<=SPLASH.getY()+1.05) {
			var wet=BlockPos.containing(pos.x,SPLASH.getY(),pos.z);
			if (LoadedChunks.contains(level,wet) && level.getBlockState(wet).is(Blocks.WATER)) {
				splashed=true;
				var at=new Vec3(pos.x,SPLASH.getY()+1,pos.z);
				PowerFx.burst(level,at,ParticleTypes.SPLASH,46,1.14,.19);
				PowerFx.sound(level,at,SoundEvents.PLAYER_SPLASH_HIGH_SPEED,1,.89F);
				release();
			}
		}
		boolean falling=helm.falling(this);
		if (guest!=null) falling|=guest.falling(this);
		if (!falling || ++flight>=FLIGHT_LIMIT) end("");
	}

	private static boolean overLake(Vec3 pos) {
		double dx=pos.x-SPLASH.getX()-.5,dz=pos.z-SPLASH.getZ()-.5;
		return dx*dx+dz*dz<=16*16 && pos.y<=SPLASH.getY()+DROP+3 && pos.y>=SPLASH.getY()-3;
	}

	private void end(String reason) {
		if (!ACTIVE.remove(boat,this)) return;
		release();
		if (!reason.isEmpty()) tell(reason);
	}

	private void release() {
		if (!loading) return;
		loading=false;
		if (TravelChunkLoader.owns(helm.id,ROUTE)) TravelChunkLoader.cancel(level.getServer(),helm.id);
	}

	public static void clear(MinecraftServer server) {
		for (var trip:List.copyOf(ACTIVE.values())) if (trip.level.getServer()==server) trip.end("");
	}

	private void tell(String line) {
		hint(helm.p,line);
		if (guest!=null) hint(guest.p,line);
	}

	private static boolean hint(ServerPlayer p,String line) {
		if (!p.hasDisconnected() && !p.isRemoved()) p.sendSystemMessage(Component.literal(line).withColor(0xC6F5D2),true);
		return true;
	}

	private static final class Rider {
		final ServerPlayer p;
		final UUID id,session,body;
		final Vec3 origin;
		boolean agreed,finished;

		Rider(ServerPlayer player) {
			p=player;
			id=p.getUUID();
			session=MindSessionManager.activeFor(id).map(MindSessionManager.Session::id).orElse(null);
			body=BodyProxyManager.bodyIdForOwner(id);
			origin=p.position();
		}

		boolean present(CanopyPassage route,boolean loading) {
			if (p.level()!=route.level || route.level.getServer().getPlayerList().getPlayer(id)!=p
					|| p.hasDisconnected() || p.isSpectator() || p.isSleeping() || p.hurtTime>0 || p.fishing!=null
					|| p.getVehicle()!=route.boat || p.isVehicle() || !MagicUseGate.ongoingAllowed(p)
					|| p.distanceToSqr(origin)>1.44 || p.distanceToSqr(route.boat)>4
					|| RealmWaystep.channeling(id) || TravelChunkLoader.busy(id) && !(loading && TravelChunkLoader.owns(id,ROUTE))) return false;
			var current=MindSessionManager.activeFor(id).orElse(null);
			var saved=PlayerPowers.get(p).mindBody();
			if (!Objects.equals(body,BodyProxyManager.bodyIdForOwner(id))) return false;
			return session==null ? current==null && body==null && saved==null
					: current!=null && session.equals(current.id()) && current.kind()==MindSessionManager.Kind.REALM
					&& body!=null && saved!=null && saved.proxyKind()==BodyProxyKind.REALM;
		}

		boolean open(Boat boat) {
			return visible(p) && Leashable.leashableLeashedTo(p).isEmpty()
					&& OrangeInquiry.allowed(p,LAMP) && PowerProtection.mayRitual(p,p.level(),p.blockPosition())
					&& safe(p.position()) && safe(boat.position()) && safe(Vec3.atCenterOf(LAMP))
					&& SafeDestinationResolver.validatePreload(p,p.level(),Vec3.atCenterOf(SPLASH),TravelKind.CRYSTAL).allowed();
		}

		private boolean safe(Vec3 point) {
			return SafeDestinationResolver.validateExact(p,p.level(),point,TravelKind.CRYSTAL).allowed()
					&& OrangeInquiry.siteAllowed(p,BlockPos.containing(point));
		}

		boolean permitted(BlockPos slot) {
			return safe(Vec3.atCenterOf(SPLASH)) && safe(Vec3.atBottomCenterOf(slot.above(DROP)))
					&& safe(Vec3.atCenterOf(slot)) && safe(Vec3.atBottomCenterOf(slot.above()))
					&& safe(Vec3.atCenterOf(slot.north(2))) && safe(Vec3.atBottomCenterOf(slot.north(2).above()));
		}

		void lookDown() {
			p.forceSetRotation(180,false,21,false);
			p.resetFallDistance();
		}

		// A broken boat or voluntary dismount can put one rider in free fall.
		// Track that descent once, without giving either passenger a status effect.
		boolean falling(CanopyPassage trip) {
			if (finished) return false;
			if (p.level()!=trip.level || p.hasDisconnected() || p.isRemoved() || !p.isAlive() || !overLake(p.position())
					|| p.isPassenger() && p.getVehicle()!=trip.boat || p.isFallFlying() || p.getAbilities().flying
					|| p.getVehicle()==trip.boat && trip.splashed
					|| !p.isPassenger() && (p.onGround() || p.isInWater() || p.getY()<=SPLASH.getY()+1.1)) {
				finished=true;
				return false;
			}
			if (!p.isPassenger()) p.resetFallDistance();
			return true;
		}
	}
}
