package com.powers.realm.worldgen;

import com.powers.PowerStatusEffects;
import com.powers.power.travel.SafeDestinationResolver;
import com.powers.power.travel.TravelKind;
import com.powers.fx.PowerFx;
import com.powers.power.AmethystDampening;
import com.powers.power.state.GlobalTimeStopManager;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Successful spells open the district observatory to everyone. Descent is always free. */
public final class ResonantGate {
	private static final Map<RealmAtlas.District, Long> OPEN = new HashMap<>();
	private static final Set<UUID> HELD = new HashSet<>();
	static final int ROAD = 64;
	static final int DECK = 104;
	static final int DURATION = 1800;

	private ResonantGate() {}

	static void generate(RealmAtlas realm, ChunkAccess chunk) {
		var p = RealmPalette.of(realm);
		var pos = new BlockPos.MutableBlockPos();
		for (var d : realm.districts()) {
			int ox = chunk.getPos().getMinBlockX() - d.gateX();
			int oz = chunk.getPos().getMinBlockZ() - d.gateZ();
			if (ox > 7 || oz > 7 || ox < -22 || oz < -22) continue;
			for (int x = Math.max(-7, ox); x <= Math.min(7, ox + 15); x++) {
				for (int z = Math.max(-7, oz); z <= Math.min(7, oz + 15); z++) {
					int r = Math.max(Math.abs(x), Math.abs(z)), sum = Math.abs(x) + Math.abs(z);
					if (sum > 10) continue;
					boolean rim = r == 7 || sum == 10;
					boolean column = sum == 9 && r == 6;
					int wx = x + d.gateX(), wz = z + d.gateZ();
					Block sigil = r == 0 ? Blocks.LODESTONE : sum == 2 ? p.lamp() : p.carving();
					if (sum <= 2) chunk.setBlockState(pos.set(wx, ROAD, wz), sigil.defaultBlockState(), 0);
					int base = r <= 1 ? -7 : rim ? -2 : r < 4 ? -4 : -1;
					for (int h = base; h <= (column ? 8 : rim ? 1 : 0); h++) {
						Block block;
						if (h == 0 && sum <= 2) block = sigil;
						else if (h == 0) block = rim ? p.trim() : x == 0 || z == 0 ? p.seam() : p.marble();
						else if (column && h > 0) block = h == 7 || h == 2 ? p.lamp() : h == 8 ? p.finial() : p.pillar();
						else if (h > 0) block = p.lens();
						else block = h == base ? sum % 3 == 0 ? p.lamp() : p.trim() : p.paving();
						chunk.setBlockState(pos.set(wx, DECK + h, wz), block.defaultBlockState(), 0);
					}
					if (r == 6 && sum <= 9 || sum == 9 && r < 6) {
						chunk.setBlockState(pos.set(wx, DECK + 6, wz),
								(sum % 3 == 0 ? p.lamp() : p.carving()).defaultBlockState(), 0);
					}
				}
			}
		}
	}

	static RealmAtlas.District district(RealmAtlas atlas, int x, int z) {
		for (var d : atlas.districts()) {
			if (d.contains(x, z) || Math.hypot(x - d.gateX(), z - d.gateZ()) <= 32) return d;
		}
		return null;
	}

	public static void cast(ServerPlayer player) {
		var realm = RealmAtlas.of(player.level());
		if (realm != RealmAtlas.BETWEEN || !(player.level().getChunkSource().getGenerator() instanceof RealmGenerator)) return;
		var site = district(realm, player.getBlockX(), player.getBlockZ());
		if (site == null) return;
		long now = player.level().getGameTime();
		OPEN.put(site, now + DURATION);
		player.sendSystemMessage(Component.translatable("realm.powers.gate_awakens", site.name(), site.gateX(), site.gateZ()));
		PowerFx.sound(player.level(), player.position(), SoundEvents.AMETHYST_BLOCK_RESONATE, 0.85f, 1.3f);
	}

	static boolean available(boolean descending, long tick, long until) {
		return descending || tick < until && until - tick <= DURATION;
	}

	public static void tick(MinecraftServer server) {
		if (server.getTickCount() % 4 != 0) return;
		for (var player : server.getPlayerList().getPlayers()) {
			if (!player.isShiftKeyDown()) HELD.remove(player.getUUID());
			ServerLevel level = player.level();
			var realm = RealmAtlas.of(level);
			if (realm == null || player.isSpectator() || !player.isAlive()) continue;
			// An existing save can still have a traveller on a legacy observation deck.
			if (realm != RealmAtlas.BETWEEN && player.getY() < DECK) continue;
			for (var site : realm.districts()) {
				double dx = player.getX() - site.gateX() - 0.5, dz = player.getZ() - site.gateZ() - 0.5;
				if (dx * dx + dz * dz > 64) continue;
				boolean down = player.getY() > 85;
				int y = down ? DECK : ROAD;
				if (Math.abs(player.getY() - y - 1) > 2 || !level.hasChunk(site.gateX() >> 4, site.gateZ() >> 4)) break;
				var pad = new BlockPos(site.gateX(), y, site.gateZ());
				if (!level.getBlockState(pad).is(Blocks.LODESTONE)) break;
				long now = level.getGameTime();
				boolean active = available(down, now, OPEN.getOrDefault(site, 0L));
				Vec3 center = Vec3.atBottomCenterOf(pad.above());
				if (server.getTickCount() % 20 == 0) {
					PowerFx.rune(level, center, active ? 1.75 : 0.9, tint(realm), 12, now * 0.05);
					if (!HELD.contains(player.getUUID())) player.sendSystemMessage(Component.translatable(
							down ? "realm.powers.gate_down" : active ? "realm.powers.gate_up" : "realm.powers.gate_sleep"), true);
				}
				if (!active || dx * dx + dz * dz > 2.25 || !player.isShiftKeyDown() || player.isPassenger()
						|| player.isVehicle() || !GlobalTimeStopManager.mayAct(player)
						|| !down && AmethystDampening.isDampened(player) || !HELD.add(player.getUUID())) break;
				var dest = new BlockPos(site.gateX(), down ? ROAD : DECK, site.gateZ());
				Vec3 target = Vec3.atBottomCenterOf(dest.above());
				if (!level.getBlockState(dest).is(Blocks.LODESTONE)
						|| !SafeDestinationResolver.validateExact(player, level, player.position(), TravelKind.CRYSTAL).allowed()
						|| !SafeDestinationResolver.validateExact(player, level, target, TravelKind.CRYSTAL).allowed()
						|| !level.noCollision(player, player.getBoundingBox().move(target.subtract(player.position())))
						|| !level.getFluidState(dest.above()).isEmpty() || !level.getFluidState(dest.above(2)).isEmpty()) break;
				target = openLanding(player, target);
				if (target == null) break;
				if (!player.teleportTo(level, target.x, target.y, target.z, Set.of(), player.getYRot(), player.getXRot(), false)) break;
				player.setDeltaMovement(Vec3.ZERO);
				player.resetFallDistance();
				player.addEffect(PowerStatusEffects.hidden(MobEffects.SLOW_FALLING, 240, 0, true, true));
				PowerFx.beam(level, center, target, PowerFx.dust(tint(realm), 1.45F), 36);
				PowerFx.rune(level, target, 3.2, tint(realm), 28, 0);
				PowerFx.sound(level, target, SoundEvents.AMETHYST_BLOCK_CHIME, 1.1f, down ? 0.7f : 1.6f);
				break;
			}
		}
	}

	/** The central destination must pass its travel checks before searching the same nine-stone pad. */
	public static Vec3 openLanding(ServerPlayer player, Vec3 center) {
		var level = player.level();
		for (int i = 0; i < 9; i++) {
			Vec3 point = padPosition(center, i);
			if (level.players().stream().anyMatch(other -> other != player && !other.isSpectator()
					&& other.distanceToSqr(point) < .9)) continue;
			var feet = BlockPos.containing(point);
			if (!level.hasChunk(feet.getX() >> 4, feet.getZ() >> 4)
					|| !level.getBlockState(feet).isAir() || !level.getBlockState(feet.above()).isAir()
					|| !level.getBlockState(feet.below()).isFaceSturdy(level, feet.below(), net.minecraft.core.Direction.UP)
					|| !SafeDestinationResolver.validateExact(player, level, point, TravelKind.CRYSTAL).allowed()) continue;
			return point;
		}
		return null;
	}

	static Vec3 padPosition(Vec3 center, int index) {
		int tile = (4 + index * 2) % 9;
		return center.add(tile % 3 - 1, 0, tile / 3 - 1);
	}

	private static int tint(RealmAtlas realm) {
		return switch (realm) {
			case LIGHT -> 0xFFE795;
			case DARK -> 0x27292C;
			case BETWEEN -> 0x82E6E2;
		};
	}

	public static void forget(UUID player) { HELD.remove(player); }

	public static void clear() {
		OPEN.clear();
		HELD.clear();
	}
}
