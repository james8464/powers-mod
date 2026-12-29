package com.powers.power.crystals;

import com.powers.mind.BodyProxyManager;
import com.powers.mind.MindSessionManager;
import com.powers.player.PlayerPowers;
import com.powers.power.AmethystDampening;
import com.powers.power.MagicUseGate;
import com.powers.power.travel.SafeDestinationResolver;
import com.powers.power.travel.TravelChunkLoader;
import com.powers.power.travel.TravelKind;
import com.powers.protection.PowerProtection;
import com.powers.realm.StillSeaTrial;
import com.powers.realm.WhiteWitness;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Objects;
import java.util.UUID;

import static com.powers.realm.worldgen.StillSea.WITNESS_RETURN;
import static com.powers.realm.worldgen.StillSea.WITNESS_STONE;

/** Two fixed stops on the same sea. Opening a memory is magic. Walking out costs nothing. */
public final class WhitePassage {
	private WhitePassage() {}

	/** HarbourOrders dispatches main-hand use on both client and server. */
	public static boolean use(Player player, BlockPos pos) {
		boolean returning = WITNESS_RETURN.equals(pos);
		if ((!returning && !WITNESS_STONE.equals(pos)) || !touching(player, pos, returning)) return false;
		if (!(player instanceof ServerPlayer p)) return true;
		if (!returning && !PlayerPowers.get(p).realmMemories().contains(StillSeaTrial.COMPLETE))
			return tell(p, "Dive from Indigo Tower. Face your reflection on the Still Sea with an empty hand.");
		var id = p.getUUID();
		if (TravelChunkLoader.busy(id) || RealmWaystep.channeling(id))
			return tell(p, "Let the crossing settle for a few seconds, then try again.");
		var trip = new Crossing(returning, p.getId(), MindSessionManager.activeFor(id)
				.map(MindSessionManager.Session::id).orElse(null), BodyProxyManager.bodyIdForOwner(id));
		var level = p.level();
		if (!trip.allowed(p) || !SafeDestinationResolver.validatePreload(p, level,
				Vec3.atBottomCenterOf(trip.to().above()), TravelKind.CRYSTAL).allowed())
			return tell(p, "The passage is sealed.");
		if (LoadedChunks.contains(level, trip.to())) trip.land(p);
		else {
			tell(p, "Stay by the stone and keep your hand as it is.");
			TravelChunkLoader.request(id, level, trip.to(), "white_passage", trip::ready, (server, owner) -> {
				var current = server.getPlayerList().getPlayer(owner);
				if (current != null && current.getId() == trip.entity()) tell(current, "The horizon faded. Try the stone again.");
			});
		}
		return true;
	}

	private static boolean touching(Player p, BlockPos pos, boolean returning) {
		return (returning ? p.getMainHandItem().isEmpty() : p.getMainHandItem().is(Items.BRUSH))
				&& p.isAlive() && !p.isSpectator() && RealmAtlas.of(p.level()) == RealmAtlas.BETWEEN
				&& p.isWithinBlockInteractionRange(pos, 0) && p.level().hasChunk(pos.getX() >> 4, pos.getZ() >> 4)
				&& p.level().getBlockState(pos).is(Blocks.LODESTONE);
	}

	private record Crossing(boolean returning, int entity, UUID session, UUID body) {
		BlockPos from() { return returning ? WITNESS_RETURN : WITNESS_STONE; }
		BlockPos to() { return returning ? WITNESS_STONE : WITNESS_RETURN; }

		boolean allowed(ServerPlayer p) {
			var id = p.getUUID();
			var active = MindSessionManager.activeFor(id).orElse(null);
			var saved = PlayerPowers.get(p).mindBody();
			if (p.isRemoved() || p.hasDisconnected() || !KingdomPassage.onFoot(p) || p.hurtTime > 0
					|| MagicUseGate.timeLocked(p) || RealmWaystep.channeling(id)
					|| !Objects.equals(session, active == null ? null : active.id())
					|| !Objects.equals(body, BodyProxyManager.bodyIdForOwner(id))
					|| !WaystepRules.tetherIntact(active == null ? null : active.kind(), body != null,
						saved == null ? null : saved.proxyKind())) return false;
			var level = p.level();
			var eye = p.getEyePosition();
			// Aim just below the top face. A ray to the centre can clip the neighbouring mirror.
			var point = Vec3.atCenterOf(from()).add(0, .49, 0);
			return LoadedChunks.insideWorld(level, new AABB(eye, point))
					&& level.clip(new ClipContext(eye, point, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, p))
							.getBlockPos().equals(from())
					&& (returning || MagicUseGate.passes(p, false, "white_passage")
							&& !AmethystDampening.isDampenedAt(level, from()))
					&& PowerProtection.mayRitual(p, level, from())
					&& PowerProtection.mayRitual(p, level, p.blockPosition())
					&& SafeDestinationResolver.validateExact(p, level, p.position(), TravelKind.CRYSTAL).allowed();
		}

		void ready(MinecraftServer server, UUID owner) {
			var p = server.getPlayerList().getPlayer(owner);
			if (p == null || p.getId() != entity) return;
			if (touching(p, from(), returning) && (returning || PlayerPowers.get(p).realmMemories()
					.contains(StillSeaTrial.COMPLETE)) && allowed(p)) land(p);
			else tell(p, "The crossing slipped away. Try again at the stone.");
		}

		void land(ServerPlayer p) {
			var level = p.level();
			var stop = new WaystepRules.Stop(returning ? "Still Sea" : "White Reach",
					to().getX(), to().getZ(), returning ? 180 : 0, to().getY());
			var landing = LoadedChunks.contains(level, to()) && level.getBlockState(to()).is(Blocks.LODESTONE)
					&& PowerProtection.mayRitual(p, level, to()) ? RealmWaystep.landing(p, stop) : null;
			if (landing == null || p.teleport(new TeleportTransition(level, landing, Vec3.ZERO,
					stop.yaw(), 0, TeleportTransition.DO_NOTHING)) == null) {
				tell(p, "The far stone is missing, occupied or blocked.");
				return;
			}
			p.setDeltaMovement(Vec3.ZERO);
			p.resetFallDistance();
			IndigoPassage.sparks(p, true);
			WhiteWitness.arrived(p, returning);
		}
	}

	private static boolean tell(ServerPlayer p, String text) {
		p.sendSystemMessage(Component.literal(text).withColor(0xD1EAFB), true);
		return true;
	}
}
