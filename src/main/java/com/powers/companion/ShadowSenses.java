package com.powers.companion;

import com.powers.companion.combat.ShadowCombatController;
import com.powers.mind.BodyProxyManager;
import com.powers.PowersBlocks;
import com.powers.config.ResolvedPowerPolicy;
import com.powers.magic.participant.MagicParticipants;
import com.powers.player.PlayerPowers;
import com.powers.protection.ConsentKind;
import com.powers.protection.PowerProtection;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import com.powers.protection.ProtectionQuery;
import com.powers.util.BoundedEntityCandidates;
import com.powers.fx.CastPalette;
import com.powers.fx.PowerFx;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/** Shadow's owner-bound senses and short reconnaissance orders. Uses loaded terrain only. */
public final class ShadowSenses {
	private static final int RANGE = 32;
	private static final int ROCK_RANGE = 6;
	private static final int LIMIT = 64;
	// Immutable near-first stencil. Every local probe touches at most four loaded chunks.
	private static final BlockPos[] STENCIL = BlockPos.betweenClosedStream(
			new BlockPos(-ROCK_RANGE, -ROCK_RANGE, -ROCK_RANGE), new BlockPos(ROCK_RANGE, ROCK_RANGE, ROCK_RANGE))
			.filter(p -> p.distSqr(BlockPos.ZERO) <= ROCK_RANGE * ROCK_RANGE)
			.map(BlockPos::immutable).sorted(Comparator.comparingDouble(p -> p.distSqr(BlockPos.ZERO)))
			.toArray(BlockPos[]::new);
	private static final Set<String> ROCKS = Set.of("ore", "ores", "diamond", "diamonds", "iron",
			"gold", "redstone", "copper", "lapis", "coal", "emerald", "quartz", "ancient debris",
			"forces", "force", "light", "pure light", "darkness", "amethyst", "wards");
	private static final String[] BEARINGS = {"south", "southwest", "west", "northwest",
			"north", "northeast", "east", "southeast"};
	record Scout(UUID body, Vec3 destination, long expires) {}
	record Sight(LivingEntity entity, BlockPos block) {}

	private ShadowSenses() {}

	static boolean bound(ServerPlayer owner, ShadowCompanionEntity body) {
		return body != null && body.isAlive() && owner.getUUID().equals(body.ownerId())
				&& owner.isAlive() && owner.level() == body.level();
	}

	/** Resolve the first body along Shadow's own head direction, clipped by terrain. */
	public static LivingEntity sightTarget(ShadowCompanionEntity shadow) {
		return shadow == null || !shadow.isAlive() ? null : sight(shadow).entity();
	}

	static Sight sight(LivingEntity viewer) {
		ServerLevel level = (ServerLevel) viewer.level();
		Vec3 eye = viewer.getEyePosition();
		Vec3 look = viewer.getViewVector(1.0F);
		Vec3 end = eye;
		for (int step = 1; step <= RANGE; step++) {
			Vec3 next = eye.add(look.scale(step));
			if (!loaded(level, end, next)) break;
			end = next;
		}
		var wall = level.clip(new ClipContext(eye, end, ClipContext.Block.OUTLINE,
				ClipContext.Fluid.NONE, viewer));
		end = wall.getLocation();
		double best = eye.distanceToSqr(end);
		LivingEntity nearest = null;
		for (var entity : BoundedEntityCandidates.living(level, new AABB(eye, end).inflate(1), LIMIT,
				e -> e != viewer && e.isAlive() && !e.isSpectator() && !e.isInvisible() && e.isPickable())) {
			var box = entity.getBoundingBox();
			var contact = box.contains(eye) ? eye : box.clip(eye, end).orElse(null);
			if (contact == null || eye.distanceToSqr(contact) >= best) continue;
			best = eye.distanceToSqr(contact);
			nearest = entity;
		}
		return new Sight(nearest, wall.getType() == HitResult.Type.BLOCK ? wall.getBlockPos() : null);
	}

	// A diagonal ray can graze chunks outside both endpoints.
	static boolean loaded(ServerLevel level, Vec3 a, Vec3 b) {
		var first = BlockPos.containing(a);
		var last = BlockPos.containing(b);
		for (int x = Math.min(first.getX(), last.getX()) >> 4; x <= Math.max(first.getX(), last.getX()) >> 4; x++) {
			for (int z = Math.min(first.getZ(), last.getZ()) >> 4; z <= Math.max(first.getZ(), last.getZ()) >> 4; z++) {
				if (level.getChunkSource().getChunkNow(x, z) == null) return false;
			}
		}
		return true;
	}

	/** Only identify the first obstruction on a loaded, permitted sightline. */
	static String obstruction(ServerPlayer owner, ShadowCompanionEntity shadow, LivingEntity target) {
		var start = shadow.getEyePosition();
		var end = target.getEyePosition();
		if (target.level() != owner.level() || shadow.level() != owner.level()
				|| !loaded(owner.level(), start, end)) return "The trail goes cold.";
		var hit = owner.level().clip(new ClipContext(start, end, ClipContext.Block.COLLIDER,
				ClipContext.Fluid.NONE, shadow));
		if (hit.getType() != HitResult.Type.BLOCK || !observable(owner, hit.getBlockPos(), null))
			return "I’ve lost the sightline.";
		return owner.level().getBlockState(hit.getBlockPos()).getBlock().getName().getString()
				+ " blocks my view.";
	}

	/** Read one subject on demand. Even a hostile crowd cannot extend the query past 64 bodies. */
	public static String report(ServerPlayer owner, ShadowCompanionEntity shadow, String subject) {
		if (!bound(owner, shadow)) return "Call me out of the blade first.";
		String query = subject == null ? "" : subject.strip().toLowerCase(Locale.ROOT);
		if (ShadowMagicState.blockedNow(owner, shadow)) return ShadowBattleMemory.suppression(owner);
		if (query.equals("sight")) return describeSight(owner, shadow);
		var session = PrivateCompanionManager.session(owner.getUUID());
		long tick = owner.level().getServer().getTickCount();
		if (query.equals("watch report")) {
			if (session != null && session.hunt.active()) return session.hunt.report(tick);
			if (session != null && session.watch != null) return session.watch.status(owner, session);
			if (scouting(shadow)) return "I’m still scouting. I’ll tell you what I find.";
			if (session != null && session.tasks.active().isPresent()) return "I’m working on your last order.";
			return "No watch set. I’m at " + shadow.blockPosition().toShortString() + ".";
		}
		if (session != null) {
			if (tick < session.nextSense) return "Patience. My last whisper still echoes.";
			session.nextSense = tick + 5;
		}
		if (session != null && query.startsWith("marks ")) return session.hunt.mark(owner, shadow, query.substring(6), tick);
		pulse(shadow);
		if (query.endsWith(" ore")) query = query.substring(0, query.length() - 4);
		return ROCKS.contains(query) ? rock(owner, shadow, query) : hunt(owner, shadow, query);
	}

	private static void pulse(ShadowCompanionEntity shadow) {
		if (!shadow.revealed() || shadow.isInvisible()) return;
		PowerFx.rune((ServerLevel) shadow.level(), shadow.position().add(0, 0.06, 0), 1.45,
				CastPalette.DARK, 12, shadow.level().getGameTime() * 0.04);
	}

	private static String describeSight(ServerPlayer owner, ShadowCompanionEntity shadow) {
		var seen = sight(shadow);
		if (seen.entity() == owner) return "You. Did you think I’d look away?";
		if (seen.entity() != null && observable(owner, seen.entity())) {
			return "I have my eyes on " + name(seen.entity()) + ". " + bearing(shadow, seen.entity().position());
		}
		if (seen.block() != null && observable(owner, seen.block(), null)) {
			return "I see " + owner.level().getBlockState(seen.block()).getBlock().getName().getString()
					+ " at " + seen.block().toShortString() + ".";
		}
		return "Nothing I can name lies in my sight.";
	}

	static boolean observable(ServerPlayer owner, BlockPos pos, UUID target) {
		ServerLevel level = (ServerLevel) owner.level();
		return level.getWorldBorder().isWithinBounds(pos)
				&& !PowerProtection.isSafeZone(level, Vec3.atCenterOf(pos))
				&& PowerProtectionAdapters.allows(new ProtectionQuery(ProtectionAction.OBSERVE,
						level, pos, owner.getUUID(), target));
	}

	// Sensing must never spend the owner's Empyrean Jewel surcharge merely by sweeping a crowd.
	static boolean observable(ServerPlayer owner, LivingEntity target) {
		if (BodyProxyManager.isProxy(target) || target.isInvisible()
				|| target.hasEffect(net.minecraft.world.effect.MobEffects.INVISIBILITY)
				|| target.isSpectator() || !observable(owner, target.blockPosition(), target.getUUID())) return false;
		if (target instanceof ServerPlayer player) {
			return !ResolvedPowerPolicy.resolve((ServerLevel) player.level()).requireLocatorConsent()
					|| PlayerPowers.get(player).allowsConsent(ConsentKind.LOCATOR);
		}
		var participant = MagicParticipants.resolve(target);
		return participant.isEmpty() || participant.get().consentAuthority().permitsAutomatedTarget()
				|| participant.get().consentOwner().filter(player -> player == owner).isPresent();
	}

	private static String hunt(ServerPlayer owner, ShadowCompanionEntity shadow, String query) {
		boolean danger = switch (query) {
			case "", "danger", "threats", "enemies", "monsters", "hostiles" -> true;
			default -> false;
		};
		var attacker = danger ? ShadowCombatController.recentAttacker(owner) : null;
		Comparator<LivingEntity> order = Comparator.comparingDouble(shadow::distanceToSqr);
		if (danger) order = Comparator.comparingInt((LivingEntity e) -> e instanceof Mob mob && mob.getTarget() == owner
				? 0 : e == attacker ? 1 : e == shadow.getTarget() ? 2 : 3).thenComparing(order);
		var bodies = BoundedEntityCandidates.living((ServerLevel) shadow.level(),
				shadow.getBoundingBox().inflate(RANGE), LIMIT,
				e -> e != owner && e != shadow && e.isAlive() && shadow.distanceToSqr(e) <= RANGE * RANGE
						&& (danger ? e instanceof Enemy || e == attacker || e == shadow.getTarget()
								|| e instanceof Mob mob && (mob.getTarget() == owner || mob.getTarget() == shadow)
								: matches(query, e))
						&& observable(owner, e) && (!(e instanceof ServerPlayer)
								|| loaded(owner.level(), shadow.position(), e.position()) && shadow.hasLineOfSight(e)), order);
		if (bodies.isEmpty()) return "The dark brings me no such trace within thirty-two blocks.";
		var nearest = bodies.getFirst();
		if (danger) {
			var prey = nearest instanceof Mob mob ? mob.getTarget() : null;
			String intent = prey == owner ? " is coming for you." : nearest == attacker ? " struck you."
					: prey == shadow ? " is coming for me." : " is close.";
			String cover = !loaded(owner.level(), shadow.position(), nearest.position()) ? " The trail goes cold."
					: shadow.hasLineOfSight(nearest) ? "" : " " + obstruction(owner, shadow, nearest);
			int more = bodies.size() - 1;
			return name(nearest) + intent + " " + bearing(shadow, nearest.position()) + cover
					+ (more == 0 ? "" : " I sense " + more + " more.");
		}
		return "I taste " + bodies.size() + (bodies.size() == 1 ? " heartbeat. " : " heartbeats. ")
				+ "The closest belongs to " + name(nearest) + ". " + bearing(shadow, nearest.position());
	}

	private static boolean matches(String query, LivingEntity e) {
		return switch (query) {
			case "life", "creatures", "mobs", "nearby", "everything" -> true;
			case "players", "player", "people" -> e instanceof ServerPlayer;
			default -> {
				String kind = BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath().replace('_', ' ');
				yield query.equals(kind) || query.equals(kind + "s") || query.equalsIgnoreCase(name(e));
			}
		};
	}

	static String name(LivingEntity target) {
		String text = target.getName().getString().replaceAll("[\\p{Cntrl}§]", "").strip();
		return text.substring(0, Math.min(48, text.length()));
	}

	static String bearing(net.minecraft.world.entity.LivingEntity shadow, Vec3 point) {
		Vec3 delta = point.subtract(shadow.position());
		int index = Math.floorMod((int) Math.round(Math.atan2(-delta.x, delta.z) * 4 / Math.PI), 8);
		long distance = Math.round(delta.length());
		if (distance == 0) return "Right beside me.";
		String units = distance + (distance == 1 ? " block " : " blocks ");
		if (delta.horizontalDistanceSqr() < 1) {
			if (Math.abs(delta.y) < .5) return "Right beside me.";
			return units + (delta.y > 0 ? "above me." : "below me.");
		}
		return units + BEARINGS[index] + " of me"
				+ (delta.y > 2 ? ", above." : delta.y < -2 ? ", below." : ".");
	}

	private static String rock(ServerPlayer owner, ShadowCompanionEntity shadow, String query) {
		ServerLevel level = (ServerLevel) shadow.level();
		BlockPos center = shadow.blockPosition();
		var chunks = new net.minecraft.world.level.chunk.LevelChunk[4];
		int checked = 0;
		var pos = new BlockPos.MutableBlockPos();
		for (BlockPos offset : STENCIL) {
			pos.setWithOffset(center, offset);
			int x = pos.getX() >> 4;
			int z = pos.getZ() >> 4;
			// The search diameter is below a chunk width, so low bits uniquely identify each chunk.
			int slot = (x & 1) | ((z & 1) << 1);
			if ((checked & (1 << slot)) == 0) {
				chunks[slot] = level.getChunkSource().getChunkNow(x, z);
				checked |= 1 << slot;
			}
			if (chunks[slot] == null) continue;
			BlockState state = chunks[slot].getBlockState(pos);
			if (!state.isAir() && mineral(query, state) && observable(owner, pos, null)) {
				return "The dark found " + state.getBlock().getName().getString() + " at " + pos.toShortString() + ".";
			}
		}
		return "No trace within six blocks of me. Send me deeper.";
	}

	private static boolean mineral(String query, BlockState state) {
		return switch (query) {
			case "darkness" -> state.is(PowersBlocks.DARKNESS);
			case "light", "pure light" -> state.is(PowersBlocks.PURE_LIGHT);
			case "wards" -> state.is(PowersBlocks.AMETHYST_WARD);
			case "forces", "force" -> state.is(PowersBlocks.DARKNESS) || state.is(PowersBlocks.PURE_LIGHT);
			case "amethyst" -> state.is(Blocks.AMETHYST_BLOCK) || state.is(Blocks.BUDDING_AMETHYST)
					|| state.is(PowersBlocks.AMETHYST_WARD);
			case "ore", "ores" -> state.is(BlockTags.ORES) || state.is(Blocks.ANCIENT_DEBRIS);
			case "ancient debris" -> state.is(Blocks.ANCIENT_DEBRIS);
			default -> state.is(BlockTags.ORES) && BuiltInRegistries.BLOCK.getKey(state.getBlock())
					.getPath().contains(query.equals("diamonds") ? "diamond" : query);
		};
	}

	/** Move along the owner's bearing and report once from Shadow's actual stopping point. */
	public static String scout(ServerPlayer owner, ShadowCompanionEntity shadow) {
		var session = PrivateCompanionManager.session(owner.getUUID());
		if (!bound(owner, shadow) || session == null || session.body != shadow) return "Summon me first.";
		if (ShadowMagicState.blockedNow(owner, shadow)) return ShadowBattleMemory.suppression(owner);
		cancel(owner);
		ServerLevel level = (ServerLevel) owner.level();
		var look = owner.getLookAngle();
		Vec3 course = new Vec3(look.x, 0, look.z).normalize();
		if (course.lengthSqr() < 0.5) return "Give me a direction along the ground.";
		for (int distance = 24; distance >= 8; distance -= 8) {
			Vec3 destination = owner.position().add(course.scale(distance));
			if (!level.getWorldBorder().isWithinBounds(BlockPos.containing(destination))
					|| shadow.distanceToSqr(destination) > 40 * 40 || !loaded(level, shadow.position(), destination)) continue;
			if (!shadow.getNavigation().moveTo(destination.x, destination.y, destination.z, 1.25)) continue;
			pulse(shadow);
			session.scout = new Scout(shadow.getUUID(), destination, level.getServer().getTickCount() + 160L);
			return "I’ll slip ahead. If anything stirs, you’ll know.";
		}
		return "The way is sealed. Point me elsewhere.";
	}

	public static boolean scouting(ShadowCompanionEntity shadow) {
		if (shadow == null || shadow.ownerId() == null) return false;
		var session = PrivateCompanionManager.session(shadow.ownerId());
		return session != null && session.body == shadow && session.scout != null;
	}

	public static void cancel(ServerPlayer owner) {
		var session = PrivateCompanionManager.session(owner.getUUID());
		if (session == null || session.scout == null) return;
		session.scout = null;
		if (session.body != null) session.body.getNavigation().stop();
	}

	/** Called by the existing staggered companion tick. The route never owns a world ticket. */
	public static void tick(ServerPlayer owner, ShadowCompanionEntity shadow, long tick) {
		if (!scouting(shadow)) return;
		var session = PrivateCompanionManager.session(owner.getUUID());
		if (session == null || session.scout == null) return;
		var route = session.scout;
		if (!bound(owner, shadow) || !route.body().equals(shadow.getUUID()) || owner.distanceToSqr(shadow) > 48 * 48) {
			session.orders = null;
			cancel(owner);
			return;
		}
		boolean arrived = shadow.distanceToSqr(route.destination()) <= 4;
		if (!arrived && tick < route.expires() && !shadow.getNavigation().isDone()) return;
		cancel(owner);
		if (!arrived || ShadowMagicState.actionsSuppressed(shadow)) session.orders = null;
		String report = ShadowMagicState.actionsSuppressed(shadow) ? "Amethyst stole my sight."
				: hunt(owner, shadow, "danger");
		ShadowCompanionMessaging.replyPrivate(owner, (arrived ? "I reached the mark. " : "I got as far as ")
				+ (arrived ? "" : shadow.blockPosition().toShortString() + ". ") + report);
		if (ShadowCompanionStore.get(owner).stance() == ShadowStance.FOLLOW) shadow.getNavigation().moveTo(owner, 1.15);
	}
}
