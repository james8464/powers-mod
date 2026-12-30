package com.powers.power.crystals;

import com.powers.KingdomPortalBlock;
import com.powers.player.PlayerPowers;
import com.powers.power.MagicUseGate;
import com.powers.power.crystals.WaystepRules.Stop;
import com.powers.power.travel.TravelChunkLoader;
import com.powers.realm.ColourKingdom;
import com.powers.realm.VaultWake;
import com.powers.realm.worldgen.BuriedHub;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.realm.worldgen.RealmGenerator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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

import static com.powers.power.crystals.IndigoPassage.BEAM;
import static com.powers.power.crystals.IndigoPassage.GOLD;
import static com.powers.power.crystals.IndigoPassage.POOL;
import static com.powers.realm.ColourKingdom.HUB_X;
import static com.powers.realm.ColourKingdom.HUB_Z;
import static com.powers.realm.ColourKingdom.RETURN_Z;

/** Each threshold uses the ordinary asynchronous crystal travel checks, including the body tether. */
final class KingdomPassage {
	static final Stop HUB = new Stop("Rainbow Hub", HUB_X, HUB_Z, 180, ColourKingdom.HUB_FLOOR_Y);
	static final Stop LEGACY_HUB = new Stop(HUB.name(), HUB_X, HUB_Z + 16, 180);
	static final Stop HOME = new Stop("Heartway", 8, 8, 0);
	static final List<Gate> GATES = routes();
	// Keep the surface path unchanged. Only a visitor inside the shelter tests its eight panels.
	static final List<Gate> REFUGE = GATES.stream().filter(g->Math.abs(g.x-HUB_X)<=52 && Math.abs(g.z-HUB_Z)<=52)
			.map(g->g.shift(BuriedHub.CENTRE.getX()-HUB_X)).toList();
	static final Gate LAUNCH = new Gate(ColourKingdom.LAUNCH_X, ColourKingdom.LAUNCH_Z, 0xFFD06B,
			HUB, ColourKingdom.LAUNCH_FLOOR_Y);
	static final Gate WICK = new Gate(ColourKingdom.WICK_X, ColourKingdom.WICK_Z, 0xFF8220,
			HUB, ColourKingdom.WICK_FLOOR_Y);
	// A one-way passage. The lodge is neither a return trigger nor a selectable crystal stop.
	static final Stop EMBER_LODGE = new Stop("Ember Lodge", ColourKingdom.RED.x()-70, ColourKingdom.RED.z()-322, 0, 74);
	static final Gate VAULT = new Gate(ColourKingdom.BLUE.x()-70, ColourKingdom.BLUE.z()-369,
			ColourKingdom.VIOLET.colour(), EMBER_LODGE, 74,
			new Panel(ColourKingdom.BLUE.x()-70, ColourKingdom.BLUE.z()-370, Direction.Axis.X, ColourKingdom.VIOLET.ordinal()));
	private static final List<Gate> VAULT_EXIT = List.of(VAULT);
	private static final List<Gate> BEAMS = List.of(LAUNCH, WICK, BEAM, GOLD);
	// The destination pad is also the return gate. Rearm by leaving its apron, never by elapsed time.
	private static final Map<UUID, Gate> HELD = new HashMap<>();
	static final int TRIGGER = 4;
	static final int APRON = 6;
	static final int STRIKE_TICKS = 6;

	private KingdomPassage() {}

	static void forget(UUID owner) { HELD.remove(owner); IndigoPassage.forget(owner); }
	static void clear() { HELD.clear(); IndigoPassage.clear(); }

	private static Gate gateAt(Stop stop) {
		for (var gate : GATES) {
			if (gate.x == stop.x() && gate.z == stop.z() && gate.floorY == stop.floorY()) return gate;
		}
		return null;
	}

	static void arrived(UUID owner, Stop stop) {
		var gate = gateAt(stop);
		if (gate == null) forget(owner);
		else HELD.put(owner, gate);
	}

	private record Panel(int x, int z, Direction.Axis axis, int hue) {}

	record Gate(int x, int z, int tint, Stop destination, int floorY, Panel panel) {
		Gate(int x, int z, int tint, Stop destination, int floorY) { this(x,z,tint,destination,floorY,null); }

		boolean seaBeam() { return this == BEAM || this == GOLD; }
		boolean footOnly() { return this == VAULT || this == WICK || this == POOL || seaBeam(); }

		boolean triggered(double px, double py, double pz) {
			// Only the five-wide sill and the portal immediately behind it. A runner
			// can pass through the first row during the six-tick lightning strike.
			if (this == VAULT) return px >= x-2 && px < x+3 && pz >= z-1 && pz < z+1
					&& Math.abs(py - floorY - 1) < .02;
			if (this == POOL) return IndigoPassage.shaft(px,py,pz) && py < floorY+2;
			// Stand in the beam for the full strike. Skirting the stone leaves the path open.
			if (this == WICK) return Math.abs(py - floorY - 1) < .02 && near(px,py,pz,.4);
			// The whole lodestone counts, including the corners where a walker comes to rest.
			if (this == LAUNCH || seaBeam()) return px >= x && px < x + 1 && pz >= z && pz < z + 1
					&& Math.abs(py - floorY - 1) < .02;
			return near(px,py,pz,TRIGGER);
		}

		double apron() { return this == LAUNCH ? 2.75 : APRON; }

		boolean near(double px, double py, double pz, double radius) {
			double dx = px-x-.5, dz = pz-z-.5;
			// Include sprint-jumps, exclude the rooms above and below the road.
			return py >= 64.5 && py <= floorY + 3 && dx*dx+dz*dz <= radius*radius;
		}
		private Gate shift(int dx) {
			return new Gate(x+dx,z,tint,destination,floorY,new Panel(panel.x+dx,panel.z,panel.axis,panel.hue));
		}

		boolean present(ServerLevel level) {
			if (!level.hasChunk(x >> 4, z >> 4)
					|| !level.getBlockState(new BlockPos(x,floorY,z)).is(Blocks.LODESTONE)) return false;
			if (this == POOL) return level.getBlockState(new BlockPos(x,floorY+1,z)).is(Blocks.WATER);
			if (panel == null) return true;
			// The central strip and the vault’s wider sill lie in the marker’s chunk.
			int halfWidth = this == VAULT ? 2 : 0;
			var pos = new BlockPos.MutableBlockPos();
			for (int u=-halfWidth;u<=halfWidth;u++) for (int h=1;h<=3;h++) {
				var state = level.getBlockState(pos.set(panel.x+u,floorY+h,panel.z));
				if (!(state.getBlock() instanceof KingdomPortalBlock)
						|| state.getValue(KingdomPortalBlock.HUE) != panel.hue
						|| state.getValue(KingdomPortalBlock.AXIS) != panel.axis) return false;
			}
			return true;
		}
	}

	private static Gate hubGate(int x, int z, int tint, int hue, Stop destination) {
		// PrismCourt curves the portal through radii [54,56). On the diagonal (39,39)
		// is inside that band and the equal offsets select the X axis.
		int d = x != 0 && z != 0 ? 39 : 54;
		var panel = new Panel(HUB_X+Integer.signum(x)*d, HUB_Z+Integer.signum(z)*d,
				z == 0 ? Direction.Axis.Z : Direction.Axis.X, hue);
		return new Gate(HUB_X+x,HUB_Z+z,tint,destination,64,panel);
	}

	private static List<Gate> routes() {
		var gates = new ArrayList<Gate>();
		for (var k : ColourKingdom.ALL) {
			gates.add(hubGate(k.gateX(), k.gateZ(), k.colour(), k.ordinal(),
					new Stop(k.title(), k.x(), k.z()+RETURN_Z, 180)));
			gates.add(new Gate(k.x(), k.z()+RETURN_Z, k.colour(), HUB, 64,
					new Panel(k.x(), k.z()+RETURN_Z+2, Direction.Axis.X, k.ordinal())));
		}
		gates.add(hubGate(0,52,0xFEFAE5,7,HOME));
		return List.copyOf(gates);
	}

	static boolean intact(ServerLevel level, Stop stop) {
		// Old explored chunks may predate this route. Never drop a visitor at an unbuilt portal.
		if (stop.z() > -1408) return true;
		var gate = gateAt(stop);
		if (gate != null) return gate.present(level);
		// The central deck, old southern landing and lodge have no portal panels.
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
		if (gate == null || !gate.destination.equals(destination)) return false;
		if (gate.footOnly()) return gate.triggered(player.getX(),player.getY(),player.getZ())
				&& onFoot(player) && (gate != VAULT || awake(player))
				&& (gate != POOL || IndigoPassage.wet(player)) && gate.present(player.level());
		return gate.near(player.getX(),player.getY(),player.getZ(),gate.apron()) && gate.present(player.level());
	}

	static boolean onFoot(ServerPlayer player) {
		return !player.isPassenger() && !player.isVehicle() && !player.getAbilities().flying && !player.isFallFlying();
	}

	private static boolean awake(ServerPlayer player) {
		return PlayerPowers.get(player).realmMemories().contains(VaultWake.KEY);
	}

	static void tick(MinecraftServer server, Set<UUID> inTransit) {
		boolean hint = server.getTickCount() % 20 == 0;
		for (var player : server.getPlayerList().getPlayers()) {
			var id = player.getUUID();
			double x = player.getX(), y = player.getY(), z = player.getZ();
			boolean heartway = z > -1408;
			if ((heartway && !LAUNCH.near(x,y,z,9) && !BEAM.near(x,y,z,5) && !GOLD.near(x,y,z,5))
					|| !player.isAlive() || player.isSpectator()
					|| RealmAtlas.of(player.level()) != RealmAtlas.BETWEEN
					|| !(player.level().getChunkSource().getGenerator() instanceof RealmGenerator)) {
				forget(id);
				continue;
			}
			if (inTransit.contains(id)) continue;
			Gate held = HELD.get(id);
			if (held != null) {
				// Jumping, hovering or waiting out a ticket on the landing must never bounce a visitor.
				double testY = held == POOL ? y : held.floorY+1;
				if (held.footOnly() ? held.triggered(x,testY,z) : held.near(x,testY,z,held.apron())) continue;
				forget(id);
			}
			if (IndigoPassage.descending(player,server.getTickCount())) {
				// One attempt per descent, even when the sea or pool is damaged.
				if (!POOL.present(player.level()) || !IndigoPassage.wet(player)) {
					IndigoPassage.failed(player,POOL.destination,"The pool seal is broken.");
				} else if (player.hurtTime > 0 || TravelChunkLoader.busy(id)
						|| !player.level().isPositionEntityTicking(player.blockPosition())) {
					IndigoPassage.failed(player,POOL.destination,"The water will not settle.");
				} else {
					enter(player,POOL);
				}
				continue;
			}
			if (player.isPassenger() || player.isVehicle() || player.hurtTime > 0) continue;
			var routes = heartway || WICK.near(x,y,z,9) ? BEAMS : VAULT.triggered(x,y,z) ? VAULT_EXIT
					: Math.abs(x-BuriedHub.CENTRE.getX())<64 ? REFUGE : GATES;
			for (var gate : routes) {
				if (gate.footOnly() && !onFoot(player)) continue;
				if (!gate.near(x,y,z,hint ? 9 : TRIGGER) || !gate.present(player.level())) continue;
				if (!gate.triggered(x,y,z)) {
					if (!hint) continue;
					player.sendSystemMessage(Component.literal(gate.destination.name()).withColor(gate.tint),true);
				} else if (!TravelChunkLoader.busy(id) && player.level().isPositionEntityTicking(player.blockPosition())) {
					// A direct arrival can load the lodestone before the chunk can show the bolt.
					enter(player,gate);
				}
				break;
			}
		}
	}

	private static void enter(ServerPlayer player, Gate gate) {
		HELD.put(player.getUUID(), gate);
		if (gate == VAULT && !awake(player)) {
			player.sendSystemMessage(Component.literal("Brush the lapis seal in the vault to wake the watch.")
					.withColor(gate.tint), true);
			return;
		}
		// Proximity is automatic. A suppressed visitor must not take amethyst backlash.
		if (MagicUseGate.passes(player,false,"waystep")) {
			RealmWaystep.start(player,RealmAtlas.BETWEEN,gate.destination,null,null);
		} else if (gate == POOL || gate.seaBeam()) {
			IndigoPassage.failed(player,gate.destination,"The crossing is suppressed.");
		}
	}
}
