package com.powers.power.crystals;

import com.powers.power.MagicUseGate;
import com.powers.power.crystals.WaystepRules.Stop;
import com.powers.power.travel.TravelChunkLoader;
import com.powers.realm.ColourKingdom;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.realm.worldgen.RealmGenerator;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static com.powers.realm.ColourKingdom.HUB_X;
import static com.powers.realm.ColourKingdom.HUB_Z;
import static com.powers.realm.ColourKingdom.RETURN_Z;

/** Each threshold uses the ordinary asynchronous crystal travel checks, including the body tether. */
final class KingdomPassage {
	static final Stop HUB = new Stop("Rainbow Hub", HUB_X, HUB_Z, 180, ColourKingdom.HUB_FLOOR_Y);
	static final Stop LEGACY_HUB = new Stop(HUB.name(), HUB_X, HUB_Z + 16, 180);
	static final Stop HOME = new Stop("Heartway", 8, 8, 0);
	static final List<Gate> GATES = routes();
	static final Gate LAUNCH = new Gate(ColourKingdom.LAUNCH_X, ColourKingdom.LAUNCH_Z, 0xFFD06B,
			HUB, ColourKingdom.LAUNCH_FLOOR_Y);
	private static final List<Gate> HEARTWAY = List.of(LAUNCH);
	// The destination pad is also the return gate. Rearm by leaving its apron, never by elapsed time.
	private static final Map<UUID, Gate> HELD = new HashMap<>();
	static final int TRIGGER = 4;
	static final int APRON = 6;
	static final int STRIKE_TICKS = 6;

	private KingdomPassage() {}

	static void forget(UUID owner) { HELD.remove(owner); }
	static void clear() { HELD.clear(); }

	static void arrived(UUID owner, Stop stop) {
		for (var gate : GATES) {
			if (gate.x == stop.x() && gate.z == stop.z()) {
				HELD.put(owner, gate);
				return;
			}
		}
		forget(owner);
	}

	record Gate(int x, int z, int tint, Stop destination, int floorY) {
		Gate(int x, int z, int tint, Stop destination) { this(x,z,tint,destination,64); }

		boolean triggered(double px, double py, double pz) {
			// The garden launch is a single deliberate footstep, not a proximity portal.
			if (this == LAUNCH) return px >= x && px < x + 1 && pz >= z && pz < z + 1
					&& Math.abs(py - floorY - 1) < .02;
			return near(px,py,pz,TRIGGER);
		}

		double apron() { return this == LAUNCH ? 2.75 : APRON; }

		boolean near(double px, double py, double pz, double radius) {
			double dx = px-x-.5, dz = pz-z-.5;
			// Include sprint-jumps, exclude the rooms above and below the road.
			return py >= 64.5 && py <= floorY + 3 && dx*dx+dz*dz <= radius*radius;
		}
		boolean present(ServerLevel level) {
			return level.hasChunk(x >> 4, z >> 4) && level.getBlockState(new BlockPos(x,floorY,z)).is(Blocks.LODESTONE);
		}
	}

	private static List<Gate> routes() {
		var gates = new ArrayList<Gate>();
		for (var k : ColourKingdom.ALL) {
			gates.add(new Gate(HUB_X+k.gateX(), HUB_Z+k.gateZ(), k.colour(),
					new Stop(k.title(), k.x(), k.z()+RETURN_Z, 180)));
			gates.add(new Gate(k.x(), k.z()+RETURN_Z, k.colour(), HUB));
		}
		gates.add(new Gate(HUB_X,HUB_Z+52,0xFEFAE5,HOME));
		return List.copyOf(gates);
	}

	static boolean intact(ServerLevel level, Stop stop) {
		// Old explored chunks may predate this route. Never drop a visitor at an unbuilt portal.
		if (stop.z() > -1408) return true;
		return level.hasChunk(stop.x() >> 4,stop.z() >> 4)
				&& level.getBlockState(new BlockPos(stop.x(),stop.floorY(),stop.z())).is(Blocks.LODESTONE);
	}

	// Old saves put a pool here. A broken modern lodestone must never redirect a crossing.
	static boolean oldPool(ServerLevel level) {
		var stone = new BlockPos(HUB_X, 64, HUB_Z);
		return level.hasChunk(HUB_X >> 4, HUB_Z >> 4) && level.getBlockState(stone.above(3)).isAir()
				&& level.getBlockState(stone).is(Blocks.SEA_LANTERN)
				&& level.getBlockState(stone.above()).is(Blocks.WATER)
				&& level.getBlockState(stone.above(2)).is(Blocks.WATER);
	}

	// Look back at the colour the traveller just came through, even on an off-centre landing.
	static float facing(UUID owner, Vec3 arrival) {
		var source = HELD.get(owner);
		if (source != null && source.destination.equals(HUB)) {
			for (var k : ColourKingdom.ALL) {
				if (k.x() == source.x && k.z() + RETURN_Z == source.z) {
					return WaystepRules.yaw(HUB_X + k.gateX() + .5 - arrival.x, HUB_Z + k.gateZ() + .5 - arrival.z);
				}
			}
		}
		return HUB.yaw();
	}

	static boolean onThreshold(ServerPlayer player, Stop destination) {
		Gate gate = HELD.get(player.getUUID());
		return gate != null && gate.destination.equals(destination)
				&& gate.near(player.getX(),player.getY(),player.getZ(),gate.apron()) && gate.present(player.level());
	}

	static void tick(MinecraftServer server, Set<UUID> inTransit) {
		boolean hint = server.getTickCount() % 20 == 0;
		for (var player : server.getPlayerList().getPlayers()) {
			var id = player.getUUID();
			boolean heartway = player.getZ() > -1408;
			if ((heartway && !LAUNCH.near(player.getX(),player.getY(),player.getZ(),9)) || !player.isAlive() || player.isSpectator()
					|| RealmAtlas.of(player.level()) != RealmAtlas.BETWEEN
					|| !(player.level().getChunkSource().getGenerator() instanceof RealmGenerator)) {
				if (!HELD.isEmpty()) forget(id);
				continue;
			}
			if (inTransit.contains(id)) continue;
			double x = player.getX(), y = player.getY(), z = player.getZ();
			Gate held = HELD.get(id);
			if (held != null) {
				// Jumping, hovering or waiting out a ticket on the landing must never bounce a visitor.
				if (held.near(x,held.floorY+1,z,held.apron())) continue;
				forget(id);
			}
			if (player.isPassenger() || player.isVehicle() || player.hurtTime > 0) continue;
			for (var gate : heartway ? HEARTWAY : GATES) {
				if (!gate.near(x,y,z,hint ? 9 : TRIGGER) || !gate.present(player.level())) continue;
				if (!gate.triggered(x,y,z)) {
					if (!hint) continue;
					player.sendSystemMessage(Component.literal(gate.destination.name()).withColor(gate.tint),true);
				} else if (!TravelChunkLoader.busy(id) && player.level().isPositionEntityTicking(player.blockPosition())) {
					// A direct arrival can load the lodestone before the chunk can show the bolt.
					HELD.put(id, gate);
					// Proximity is automatic. A suppressed visitor must not take amethyst backlash.
					if (MagicUseGate.passes(player,false,"waystep")) {
						RealmWaystep.start(player,RealmAtlas.BETWEEN,gate.destination,null,null);
					}
				}
				break;
			}
		}
	}
}
