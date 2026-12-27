package com.powers.power.crystals;

import com.powers.fx.PowerFx;
import com.powers.power.MagicUseGate;
import com.powers.power.crystals.WaystepRules.Stop;
import com.powers.realm.ColourKingdom;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.realm.worldgen.RealmGenerator;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;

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
	static final Stop HUB = new Stop("Rainbow Hub", HUB_X, HUB_Z + 16, -142);
	static final Stop HOME = new Stop("Heartway", 8, 8, 0);
	static final List<Gate> GATES = routes();
	private static final Map<UUID, Attempt> ATTEMPTS = new HashMap<>();
	private static final int FEEDBACK_TICKS = 60;

	private KingdomPassage() {}

	static void forget(UUID owner) { ATTEMPTS.remove(owner); }
	static void clear() { ATTEMPTS.clear(); }

	// A fresh crouch can retry immediately, but a hint must not replace the crossing's actionbar result.
	private static final class Attempt {
		boolean held = true;
		int lastActive;

		Attempt(int tick) { lastActive = tick; }
	}

	record Gate(int x, int z, int tint, Stop destination) {
		boolean near(double px, double py, double pz, double radius) {
			double dx = px-x-.5, dz = pz-z-.5;
			return Math.abs(py-65) < 1 && dx*dx+dz*dz <= radius*radius;
		}
		boolean present(ServerLevel level) {
			return level.hasChunk(x >> 4, z >> 4) && level.getBlockState(new BlockPos(x,64,z)).is(Blocks.LODESTONE);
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
				&& level.getBlockState(new BlockPos(stop.x(),64,stop.z())).is(Blocks.LODESTONE);
	}

	static boolean onThreshold(ServerPlayer player, Stop destination) {
		for (Gate gate : GATES) {
			if (gate.destination.equals(destination) && gate.near(player.getX(),player.getY(),player.getZ(),1.7)
					&& gate.present(player.level())) return true;
		}
		return false;
	}

	static void tick(MinecraftServer server, Set<UUID> inTransit) {
		int now = server.getTickCount();
		for (var player : server.getPlayerList().getPlayers()) {
			var id = player.getUUID();
			var attempt = ATTEMPTS.get(id);
			boolean crossing = inTransit.contains(id);
			if (attempt != null) {
				if (!player.isShiftKeyDown()) attempt.held = false;
				if (crossing) attempt.lastActive = now;
				if (!attempt.held && now - attempt.lastActive >= FEEDBACK_TICKS) {
					forget(id);
					attempt = null;
				}
			}
			if (crossing || player.getZ() > -1408 || !player.isAlive() || player.isSpectator()
					|| RealmAtlas.of(player.level()) != RealmAtlas.BETWEEN
					|| !(player.level().getChunkSource().getGenerator() instanceof RealmGenerator)) continue;
			for (var gate : GATES) {
				if (!gate.near(player.getX(),player.getY(),player.getZ(),9) || !gate.present(player.level())) continue;
				boolean ready = gate.near(player.getX(),player.getY(),player.getZ(),1.7);
				if (ready && player.isShiftKeyDown() && (attempt == null || !attempt.held)) {
					ATTEMPTS.put(id, new Attempt(now));
					if (MagicUseGate.passes(player,true,"waystep")) {
						RealmWaystep.start(player,RealmAtlas.BETWEEN,gate.destination,null,null);
					}
					break;
				}
				if (now%20==0) {
					if (attempt == null) {
						String hint = ready ? "Crouch to cross" : "Stand on the lodestone";
						player.sendSystemMessage(Component.literal(gate.destination.name()+" · "+hint).withColor(gate.tint),true);
					}
					var at = new net.minecraft.world.phys.Vec3(gate.x+.5,65.1,gate.z+.5);
					player.level().sendParticles(player, PowerFx.dust(gate.tint,1.4F),false,false,
							at.x,at.y+1,at.z,14,.7,.96,.7,.015);
				}
				break;
			}
		}
	}
}
