package com.powers.realm;

import com.powers.PowersEntities;
import com.powers.fx.PowerFx;
import com.powers.power.state.GlobalTimeStopManager;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.time.TemporalClocks;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.PositionPath;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** The seven silhouettes exist only on nearby clients. No mob ticks, loot, targets or saved bodies. */
public final class TempleFlight {
	private static final Map<MinecraftServer,TempleFlight> ACTIVE = new IdentityHashMap<>();
	private static final Vec3 CENTRE = Vec3.atBottomCenterOf(TempleRite.DAIS);
	private static final double AISLE = -161, EXIT = -151.5;
	private final List<Shade> cast = new ArrayList<>(7);
	private final Set<ServerPlayer> viewers = new HashSet<>();
	private final ServerLevel level;
	private int age;

	private TempleFlight(ServerLevel level) {
		this.level=level;
		// The nearest pair break first, followed by the two wings and finally the west watch.
		for (var k : List.of(ColourKingdom.GREEN,ColourKingdom.BLUE,ColourKingdom.INDIGO,ColourKingdom.YELLOW,
				ColourKingdom.ORANGE,ColourKingdom.VIOLET,ColourKingdom.RED)) {
			var from=Vec3.atBottomCenterOf(TempleRite.feet(k));
			cast.add(new Shade(level.getNextEntityId(),from,81+cast.size()*6));
		}
	}

	static boolean playing(MinecraftServer server) {
		return ACTIVE.containsKey(server);
	}

	public static boolean release(ServerPlayer player) {
		var level=player.level();
		var server=level.getServer();
		if (ACTIVE.containsKey(server) || RealmAtlas.of(level)!=RealmAtlas.BETWEEN
				|| !player.blockPosition().equals(TempleRite.DAIS) || !player.isAlive() || player.isSpectator()
				|| !GlobalTimeStopManager.mayAct(player)) return false;
		for (var k : ColourKingdom.ALL) if (!LoadedChunks.contains(level,TempleRite.feet(k))) return false;
		var flight=new TempleFlight(level);
		ACTIVE.put(server,flight);
		flight.audience();
		return true;
	}

	public static void tick(MinecraftServer server) {
		var flight=ACTIVE.get(server);
		if (flight==null) return;
		flight.audience();
		if (!flight.viewers.isEmpty() && TemporalClocks.worldAdvances(server) && ++flight.age%3==0) flight.advance();
		if (flight.cast.isEmpty() || flight.viewers.isEmpty()) ACTIVE.remove(server);
	}

	public static void clear(MinecraftServer server) {
		var flight=ACTIVE.remove(server);
		if (flight!=null) flight.viewers.forEach(flight::dismiss);
	}

	private boolean nearby(ServerPlayer player) {
		return player.level()==level && player.isAlive() && !player.hasDisconnected()
				&& player.position().distanceToSqr(CENTRE)<=40*40;
	}

	private void audience() {
		viewers.removeIf(player -> {
			if (nearby(player)) return false;
			dismiss(player);
			return true;
		});
		for (var player : level.players()) {
			if (!nearby(player) || !viewers.add(player)) continue;
			for (var shade : cast) player.connection.send(shade.spawn());
		}
	}

	private void dismiss(ServerPlayer player) {
		if (!player.hasDisconnected()) player.connection.send(new ClientboundRemoveEntitiesPacket(
				cast.stream().mapToInt(s -> s.id).toArray()));
	}

	private void advance() {
		if (age==81) PowerFx.sound(level,CENTRE,SoundEvents.PHANTOM_FLAP,.7F,.58F);
		for (var it=cast.iterator(); it.hasNext();) {
			var shade=it.next();
			if (age<=shade.start) continue;
			if (shade.move(level,age-shade.start)) {
				var step=new ClientboundEntityPositionSyncPacket(shade.id,PositionPath.of(shade.pos),
						shade.yaw,0,shade.yaw,true);
				for (var player : viewers) player.connection.send(step);
			} else {
				var p=shade.pos;
				var motes=new ClientboundLevelParticlesPacket(PowerFx.dust(0x100F14,1.2F),true,false,
						p.x,p.y+.85,p.z,.22F,.5F,.22F,0,14);
				var gone=new ClientboundRemoveEntitiesPacket(shade.id);
				for (var player : viewers) {
					player.connection.send(gone);
					player.connection.send(motes);
				}
				it.remove();
			}
		}
	}

	private static final class Shade {
		final int id, start;
		final UUID uuid=UUID.randomUUID();
		final Vec3 from;
		Vec3 pos;
		float yaw;

		Shade(int id,Vec3 from,int start) {
			this.id=id;
			this.start=start;
			this.from=pos=from;
			yaw=heading(CENTRE);
		}

		float heading(Vec3 to) {
			return (float)Math.toDegrees(Math.atan2(pos.x-to.x,to.z-pos.z));
		}

		ClientboundAddEntityPacket spawn() {
			return new ClientboundAddEntityPacket(id,uuid,pos.x,pos.y,pos.z,0,yaw,
					PowersEntities.DARKNESS_CREATURE,0,Vec3.ZERO,yaw);
		}

		boolean move(ServerLevel level,int ticks) {
			double x=from.x+.34*(ticks<6 ? ticks*ticks/12.0 : ticks-3);
			if (x>=EXIT) return false;
			double t=Math.min(1,(x-from.x)/(AISLE-from.x));
			// The last runner skirts the altar while the other six narrow to the doorway.
			double side=from.z-CENTRE.z;
			double z=CENTRE.z+(side==0 ? 4.5*Math.sin(Math.PI*t) : side*(1-.74*t*t*(3-2*t)));
			var floor=BlockPos.containing(x,91,z);
			if (!LoadedChunks.contains(level,floor)) return false;
			var shape=level.getBlockState(floor).getCollisionShape(level,floor);
			var next=new Vec3(x,91+(shape.isEmpty() ? 0 : shape.max(Direction.Axis.Y)),z);
			yaw=heading(next);
			pos=next;
			return true;
		}
	}
}
