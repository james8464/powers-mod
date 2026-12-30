package com.powers.realm;

import com.powers.PowersItems;
import com.powers.mind.BodyProxyKind;
import com.powers.mind.BodyProxyManager;
import com.powers.mind.MindSessionManager;
import com.powers.player.PlayerPowers;
import com.powers.power.MagicUseGate;
import com.powers.power.crystals.RealmWaystep;
import com.powers.power.travel.SafeDestinationResolver;
import com.powers.power.travel.TravelChunkLoader;
import com.powers.power.travel.TravelKind;
import com.powers.protection.PowerProtection;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/** A southward step off the balcony, with the real pool underneath if the crossing fails. */
public final class SnowReturn {
	public static final String KEY = "bellwake_snow_return";
	public static final BlockPos STEP = new BlockPos(8,169,2227);
	private static final BlockPos HUB = new BlockPos(ColourKingdom.HUB_X,ColourKingdom.HUB_FLOOR_Y+1,ColourKingdom.HUB_Z);
	private static final String ROUTE = "snow_return";
	private static final Map<UUID,SnowReturn> ACTIVE = new HashMap<>();

	private final ServerPlayer player;
	private final UUID session, body;
	private int readyAt = -1;
	private boolean stepped, airborne;
	private double lastY;

	private SnowReturn(ServerPlayer p) {
		player = p;
		session = MindSessionManager.activeFor(p.getUUID()).map(MindSessionManager.Session::id).orElse(null);
		body = BodyProxyManager.bodyIdForOwner(p.getUUID());
	}

	/** Claim the gesture on both sides so the Blue crystal never casts a second action. */
	public static boolean use(Player player, InteractionHand hand, BlockPos pos) {
		if (!STEP.equals(pos) || hand != InteractionHand.MAIN_HAND || !player.isAlive() || player.isSpectator()
				|| !(player.getMainHandItem().isEmpty() || player.getMainHandItem().is(PowersItems.BLUE_CRYSTAL))
				|| RealmAtlas.of(player.level()) != RealmAtlas.BETWEEN || !player.isWithinBlockInteractionRange(pos,0)
				|| !stair(player)) return false;
		if (!(player instanceof ServerPlayer p)) return true;
		var id = p.getUUID();
		if (ACTIVE.containsKey(id)) return true;
		if (!SummitTable.knows(p)) return hint(p,"Find the hanging weight below the dining room first.");
		if (TravelChunkLoader.busy(id) || RealmWaystep.channeling(id)) return hint(p,"Let the other crossing finish.");
		var trip = new SnowReturn(p);
		var level = p.level();
		var eye = p.getEyePosition();
		var top = Vec3.atCenterOf(STEP).add(0,.49,.25);
		if (!deck(p) || !p.onGround() || !LoadedChunks.insideWorld(level,new AABB(eye,top))
				|| !level.clip(new ClipContext(eye,top,ClipContext.Block.OUTLINE,ClipContext.Fluid.NONE,p))
						.getBlockPos().equals(STEP)) return hint(p,"Stand on the balcony and touch the oak step.");
		if (!trip.allowed() || !trip.live() || !SafeDestinationResolver.validatePreload(p,level,
				Vec3.atBottomCenterOf(HUB),TravelKind.CRYSTAL).allowed()) return hint(p,"The way is sealed. Stay on the deck.");
		ACTIVE.put(id,trip);
		if (!LoadedChunks.contains(level,HUB)) hint(p,"Wait on the balcony for the Hub’s answering chime.");
		TravelChunkLoader.request(id,level,HUB,ROUTE,trip::ready,trip::failed);
		return true;
	}

	private static boolean stair(Player p) {
		var level = p.level();
		if (!level.hasChunk(STEP.getX() >> 4,STEP.getZ() >> 4)) return false;
		var tread = level.getBlockState(STEP);
		return tread.is(Blocks.DARK_OAK_STAIRS) && tread.getValue(StairBlock.FACING) == Direction.SOUTH
				&& tread.getValue(StairBlock.HALF) == Half.BOTTOM
				&& level.getBlockState(STEP.west()).is(Blocks.PALE_OAK_FENCE)
				&& level.getBlockState(STEP.east()).is(Blocks.PALE_OAK_FENCE);
	}

	// The motion-blocking heightmap includes fluids. The water itself must
	// be the first surface under a walker or a sprint-jumper. Read only the
	// two already loaded chunks, including the deeper end beyond the shelf.
	private static boolean pool(ServerLevel level) {
		var cell = new BlockPos.MutableBlockPos();
		for (int z=2228; z<=2248; z++) {
			var chunk = level.getChunkSource().getChunkNow(STEP.getX() >> 4,z >> 4);
			if (chunk == null) return false;
			for (int x=3; x<=13; x++) {
				if (chunk.getHeight(Heightmap.Types.MOTION_BLOCKING,x,z) != 125
						|| !chunk.getBlockState(cell.set(x,125,z)).is(Blocks.WATER)
						|| !chunk.getBlockState(cell.set(x,124,z)).is(Blocks.WATER)
						|| z <= 2236 && !chunk.getBlockState(cell.set(x,123,z)).is(Blocks.PACKED_ICE)) return false;
			}
		}
		return true;
	}

	private boolean live() {
		var p = player;
		var id = p.getUUID();
		if (p.hasDisconnected() || p.isSpectator() || p.isSleeping() || p.isPassenger() || p.isVehicle()
				|| p.getAbilities().flying || p.isFallFlying() || p.hurtTime > 0 || !MagicUseGate.ongoingAllowed(p)
				|| RealmAtlas.of(p.level()) != RealmAtlas.BETWEEN || RealmWaystep.channeling(id)) return false;
		// A command visitor has no tether. A crystal visitor must retain the
		// same live session and physical body for the whole crossing.
		var active = MindSessionManager.activeFor(id).orElse(null);
		var saved = PlayerPowers.get(p).mindBody();
		if (!Objects.equals(body,BodyProxyManager.bodyIdForOwner(id))) return false;
		if (session == null) return active == null && body == null && saved == null;
		return active != null && session.equals(active.id()) && active.kind() == MindSessionManager.Kind.REALM
				&& body != null && saved != null && saved.proxyKind() == BodyProxyKind.REALM;
	}

	private boolean allowed() {
		var p = player;
		return SummitTable.knows(p) && stair(p) && OrangeInquiry.allowed(p,STEP)
				&& PowerProtection.mayRitual(p,p.level(),p.blockPosition())
				&& SafeDestinationResolver.validateExact(p,p.level(),Vec3.atCenterOf(STEP),TravelKind.CRYSTAL).allowed()
				&& SafeDestinationResolver.validateExact(p,p.level(),p.position(),TravelKind.CRYSTAL).allowed();
	}

	private Vec3 landing() {
		var level = player.level();
		if (!LoadedChunks.contains(level,HUB) || !OrangeInquiry.siteAllowed(player,HUB)) return null;
		var target = RealmWaystep.hubLanding(player);
		if (target == null) return null;
		var feet = BlockPos.containing(target);
		return HUB.equals(feet) || OrangeInquiry.siteAllowed(player,feet) ? target : null;
	}

	private static boolean deck(ServerPlayer p) {
		return p.getX() >= 6 && p.getX() < 11 && p.getZ() >= 2224 && p.getZ() < 2228.31
				&& p.getY() >= 168.98 && p.getY() <= 170.02;
	}

	private static boolean step(ServerPlayer p) {
		return p.onGround() && p.getX() >= 8 && p.getX() < 9 && p.getZ() >= 2227 && p.getZ() < 2228.31
				&& p.getY() >= 169.48 && p.getY() <= 170.02;
	}

	private void ready(MinecraftServer server, UUID id) {
		if (ACTIVE.get(id) != this) return;
		if (server.getPlayerList().getPlayer(id) != player || !TravelChunkLoader.owns(id,ROUTE)
				|| !live() || !deck(player) || !player.onGround() || !allowed() || !pool(player.level()) || landing() == null) {
			clear(id);
			if (server.getPlayerList().getPlayer(id) == player) hint(player,"No safe crossing. Stay on the deck.");
			return;
		}
		readyAt = server.getTickCount();
		stepped = step(player);
		lastY = player.getY();
		player.connection.send(new ClientboundSoundPacket(SoundEvents.NOTE_BLOCK_CHIME,SoundSource.BLOCKS,
				8.5,170,2227.5,.85F,1.18F,player.getRandom().nextLong()));
		hint(player,"The Hub answers! Step onto the stair and leap south.");
	}

	private void failed(MinecraftServer server, UUID id) {
		if (ACTIVE.remove(id,this) && server.getPlayerList().getPlayer(id) == player && !player.hasDisconnected())
			hint(player,"The wind died. Touch the step to try again.");
	}

	public static void tick(MinecraftServer server) {
		if (ACTIVE.isEmpty()) return;
		for (var trip : List.copyOf(ACTIVE.values())) {
			var p = trip.player;
			var id = p.getUUID();
			if (p.level().getServer() != server || ACTIVE.get(id) != trip) continue;
			if (server.getPlayerList().getPlayer(id) != p || !TravelChunkLoader.owns(id,ROUTE) || !trip.live()) {
				clear(id);
				continue;
			}
			if (trip.readyAt < 0) {
				if (!deck(p)) clear(id);
				continue;
			}
			if (server.getTickCount()-trip.readyAt >= TravelChunkLoader.MAX_FOLLOWUP_TICKS) {
				if (deck(p)) hint(p,"The chime fades. Touch the step to try again.");
				clear(id);
			} else if (!trip.advance(server)) clear(id);
		}
	}

	// Read actual server positions. A player can walk off or take a running jump,
	// but walking past the rail, rising, hovering or reaching the water never counts.
	private boolean advance(MinecraftServer server) {
		var p = player;
		double y = p.getY(), z = p.getZ();
		boolean falling = y < lastY && !p.onGround();
		lastY = y;
		if (p.onGround()) {
			if (airborne) return false;
			stepped = step(p);
		}
		if (!stepped) return deck(p);
		if (p.getX() < 3 || p.getX() >= 14 || z < 2227 || z >= 2249 || y <= 126 || y > 175) return false;
		if (!airborne && !p.onGround() && z >= 2228) {
			airborne = true;
			// The plunge itself takes about 28 ticks. Give a late jump one
			// fresh lease without issuing another cue or fetching a cold chunk.
			if (server.getTickCount()-readyAt > 24 && (!LoadedChunks.contains(p.level(),HUB)
					|| !TravelChunkLoader.request(p.getUUID(),p.level(),HUB,ROUTE,
							(current,id) -> readyAt = current.getTickCount(),this::failed))) return false;
		}
		if (!airborne || !falling || y > 154 || z < 2228) return true;
		var target = allowed() ? landing() : null;
		if (target == null || p.teleport(new TeleportTransition(p.level(),target,Vec3.ZERO,
				180,-6,TeleportTransition.DO_NOTHING)) == null || p.distanceToSqr(target) > .01) {
			hint(p,"The crossing closed. Look for the lamps on the east bank.");
			return false;
		}
		p.setDeltaMovement(Vec3.ZERO);
		p.resetFallDistance();
		if (PlayerPowers.get(p).discoverRealmMemory(KEY))
			p.sendSystemMessage(Component.literal("You land in the Rainbow Hub. A moment later, the stair creaks.\n"
					+"Second Breath · Crouch-use Blue in your main hand. Aim at a teammate below half health within ten blocks. "
					+"Without teams, both crouch.").withColor(0xBEEBFF));
		return false;
	}

	public static void clear(UUID id) {
		var trip = ACTIVE.remove(id);
		if (trip != null && TravelChunkLoader.owns(id,ROUTE)) TravelChunkLoader.cancel(trip.player.level().getServer(),id);
	}

	public static void clearAll() {
		for (var id : List.copyOf(ACTIVE.keySet())) clear(id);
	}

	private static boolean hint(ServerPlayer p, String line) {
		p.sendSystemMessage(Component.literal(line).withColor(0xBEEBFF),true);
		return true;
	}
}
