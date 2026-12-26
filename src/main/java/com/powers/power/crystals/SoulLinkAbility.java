package com.powers.power.crystals;

import com.powers.fx.CastPalette;
import com.powers.PowersMod;
import com.powers.fx.PowerFx;
import com.powers.magic.runtime.CastScalingContext;
import com.powers.magic.runtime.CastSource;
import com.powers.magic.runtime.ServerCastLifecycle;
import com.powers.mind.BodyProxyManager;
import com.powers.mind.MindSessionFeedback;
import com.powers.mind.MindSessionManager;
import com.powers.player.PlayerPowers;
import com.powers.power.Ability;
import com.powers.power.PowerDamage;
import com.powers.power.AmethystDampening;
import com.powers.power.MagicUseGate;
import com.powers.power.SoulLinkMath;
import com.powers.power.damage.LayeredDamageLedger;
import com.powers.power.damage.LayeredDamageResolver;
import com.powers.protection.PowerProtection;
import com.powers.spell.SpellFieldManager;
import com.powers.util.BoundedEntityCandidates;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Soul Link: the Violet Crystal's power of empathy turned lethal. You bind
 * the souls of up to eight foes - whatever one suffers, all of them suffer.
 * Damage one linked enemy and every other bound soul takes the same wound.
 */
public class SoulLinkAbility extends Ability {
	// the link holds for 200 ticks = 10 seconds, reaches 15 blocks and binds up to eight souls
	private static final int DURATION_TICKS = 200;
	private static final int COOLDOWN_TICKS = 2400;
	private static final int RADIUS = 15;
	private static final float MIRROR_CAP_PER_TARGET = 20.0F;
	private static final Map<UUID, MirrorBaseline> MIRROR_BASELINES = new HashMap<>();

	// lastHealth is remembered each tick so fresh wounds can be measured
	private record Link(LivingEntity entity, float lastHealth, float remainingMirrorCap) {
	}

	private record ActiveLink(UUID sessionId, CastSource castSource, int ticksLeft,
			List<Link> links, double damageMultiplier, int color) {
	}

	private record MirrorBaseline(float health, long tick) { }

	// one active link per caster, keyed by uuid so a logged-off player can be dropped
	private static final Map<UUID, ActiveLink> ACTIVE = new HashMap<>();

	public SoulLinkAbility() {
		super(PowersMod.id("soul_link"),
				Component.translatable("ability.powers.soul_link"),
				COOLDOWN_TICKS, false, false);
	}

	@Override
	public boolean activate(ServerPlayer player, PlayerPowers.PlayerPowersData data) {
		// one link at a time: a second use while linked does nothing
		if (ACTIVE.containsKey(player.getUUID())) {
			return false;
		}
		ServerLevel level = (ServerLevel) player.level();
		double radius = scaledRange(player, RADIUS);
		int maxLinks = SoulLinkMath.maximumLinks();
		List<Link> links = new ArrayList<>();
		Set<UUID> linkedIdentities = new HashSet<>();
		for (LivingEntity target : BoundedEntityCandidates.living(level,
				AABB.ofSize(player.position().add(0, 1, 0), radius * 2, radius * 2, radius * 2),
				128,
				 e -> e.isAlive() && !e.isSpectator() && e != player && !player.isAlliedTo(e)
						 && !BodyProxyManager.mindIdentity(e).equals(player.getUUID())
						 && e.distanceToSqr(player) <= radius * radius
						 && !AmethystDampening.isDampened(e)
						 && PowerProtection.mayHarm(player, e)
						 && !SpellFieldManager.isSanctuaryProtected(level, e))) {
			if (!linkedIdentities.add(BodyProxyManager.mindIdentity(target))) continue;
			links.add(new Link(target, target.getHealth(), MIRROR_CAP_PER_TARGET));
			if (links.size() >= maxLinks) {
				break;
			}
		}
		if (links.isEmpty()) {
			return false;
		}
		UUID sessionId = UUID.randomUUID();
		List<MindSessionManager.Participant> participants = new ArrayList<>(links.size() + 1);
		participants.add(new MindSessionManager.Participant(player.getUUID(), MindSessionManager.Role.OWNER));
		for (Link link : links) {
			participants.add(new MindSessionManager.Participant(BodyProxyManager.mindIdentity(link.entity()),
					link.entity() instanceof com.powers.companion.ShadowCompanionEntity
							? MindSessionManager.Role.SHADOW : MindSessionManager.Role.TARGET));
		}
		// Report an existing mind conflict even if only one candidate remains, without reserving it.
		boolean canMirror = links.size() >= 2;
		var kind = MindSessionManager.Kind.SOUL_LINK;
		var admission = canMirror ? MindSessionManager.acquire(sessionId, kind, player.getUUID(), participants)
				: MindSessionManager.preflight(sessionId, kind, player.getUUID(), participants);
		if (!admission.accepted()) {
			List<LivingEntity> candidates = new ArrayList<>(links.size() + 1);
			candidates.add(player);
			for (Link link : links) candidates.add(link.entity());
			MindSessionFeedback.refuse(player, "soul_link", MindSessionManager.Kind.SOUL_LINK,
					admission, candidates);
			return false;
		}
		if (!canMirror) return false;
		Vec3 previous = player.getEyePosition();
		for (Link link : links) {
			PowerFx.coloredBurst(level, link.entity().position().add(0, 1, 0), 0x9C27B0, 10, 0.5);
			PowerFx.beam(level, previous, link.entity().getEyePosition(), PowerFx.dust(0x9C27B0, 0.75F), 12);
			previous = link.entity().getEyePosition();
		}
		ACTIVE.put(player.getUUID(), new ActiveLink(sessionId, CastScalingContext.currentSource(),
				scaledDuration(player, DURATION_TICKS), links,
				scaling(player).potencyMultiplier(), CastPalette.corrupted() ? CastPalette.DARK : 0x9C27B0));
		PowerFx.coloredBurst(level, player.position().add(0, 1, 0), 0x9C27B0, 24, 1.2);
		PowerFx.sound(level, player.position(), SoundEvents.EVOKER_CAST_SPELL, 1.0f, 0.9f);
		return true;
	}

	/** Called every server tick while links are active; mirrors wounds between souls. */
	public static void tickAll(MinecraftServer server) {
		long now = server.getTickCount();
		MIRROR_BASELINES.entrySet().removeIf(entry -> now - entry.getValue().tick() > 1L);
		Iterator<Map.Entry<UUID, ActiveLink>> it = ACTIVE.entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry<UUID, ActiveLink> entry = it.next();
			ServerPlayer caster = server.getPlayerList().getPlayer(entry.getKey());
			ActiveLink active = entry.getValue();

			// caster logged off or died, so the link dies with them
			if (!MagicUseGate.ongoingAllowed(caster) || !ServerCastLifecycle.mayContinue(
					caster, active.castSource(), false)) {
				MindSessionManager.release(active.sessionId());
				it.remove();
				continue;
			}

			List<Link> updated = new ArrayList<>();
			LivingEntity wounded = null;
			float damage = 0.0f;
			for (Link link : active.links()) {
				LivingEntity entity = link.entity();
				// Remove invalid members so stale entities cannot retain link authority.
				if (!entity.isAlive() || entity.isRemoved() || entity.level() != caster.level()
						|| entity.isSpectator() || caster.isAlliedTo(entity)
						|| AmethystDampening.isDampened(entity)
						|| !PowerProtection.mayHarm(caster, entity)
						|| SpellFieldManager.isSanctuaryProtected((ServerLevel) caster.level(), entity)) {
					MindSessionManager.removeParticipant(active.sessionId(), BodyProxyManager.mindIdentity(entity));
					continue;
				}
				// Retain only the largest fresh wound so one tick transfers damage once.
				MirrorBaseline mirror = MIRROR_BASELINES.get(entity.getUUID());
				float suffered = SoulLinkMath.woundAfterMirror(link.lastHealth(),
						mirror == null ? null : mirror.health(), entity.getHealth());
				if (suffered > damage) {
					damage = suffered;
					wounded = entity;
				}
				updated.add(new Link(entity, entity.getHealth(), link.remainingMirrorCap()));
			}
			if (damage > 0) {
				ServerLevel level = (ServerLevel) caster.level();
				Map<UUID, Float> appliedThisPass = new HashMap<>();
				// the biggest wound is shared: every other bound soul takes the same hit
				for (Link link : updated) {
					LivingEntity entity = link.entity();
					// the wounded soul itself doesn't take its own wound twice
					if (entity != null && entity != wounded) {
						LayeredDamageResolver.MirrorDecision mirror = LayeredDamageResolver.mirror(
								damage, active.damageMultiplier(), link.remainingMirrorCap());
						float mirrored = mirror.forwardedDamage();
						if (mirrored <= 0.0F) continue;
						float beforeMirror = entity.getHealth();
						entity.hurtServer(level, PowerDamage.source(caster), mirrored);
						float applied = LayeredDamageResolver.health(beforeMirror, entity.getHealth());
						appliedThisPass.put(entity.getUUID(), applied);
						LayeredDamageLedger.global().recordMirror(mirror, applied);
						MIRROR_BASELINES.put(entity.getUUID(),
								new MirrorBaseline(entity.getHealth(), now));
						PowerFx.coloredBurst(level, entity.position().add(0, 1, 0), active.color(), 6, 0.4);
					}
				}
				// Mirror damage happened after the first snapshot pass. Refresh every
				// survivor now so mirrored wounds cannot be mistaken for new wounds
				// and bounce around the link again on the next server tick.
				List<Link> postMirror = new ArrayList<>();
				for (Link link : updated) {
					if (link.entity().isAlive() && !link.entity().isRemoved()) {
						// Consume only health actually removed after shield/event interception.
						float spent = appliedThisPass.getOrDefault(link.entity().getUUID(), 0.0F);
						postMirror.add(new Link(link.entity(), link.entity().getHealth(),
								SoulLinkMath.remainingCap(link.remainingMirrorCap(), spent)));
					}
				}
				updated = postMirror;
			}
			if (server.getTickCount() % 20 == 0 && updated.size() > 1) {
				ServerLevel level = (ServerLevel) caster.level();
				Vec3 previous = caster.getEyePosition();
				for (Link link : updated) {
					PowerFx.beam(level, previous, link.entity().getEyePosition(),
							PowerFx.dust(active.color(), 0.65F), 8);
					previous = link.entity().getEyePosition();
				}
				var topology = Component.translatable("crystal.powers.soul_link.status", updated.size());
				for (Link link : updated) {
					topology.append(Component.literal("  ")).append(Component.translatable(
							"crystal.powers.soul_link.target", link.entity().getDisplayName(),
							Math.round(link.remainingMirrorCap())));
				}
				caster.sendSystemMessage(topology, true);
			}

			// A lone survivor can no longer mirror wounds and should be free to start another session.
			int left = active.ticksLeft() - 1;
			if (left <= 0 || updated.size() < 2) {
				MindSessionManager.release(active.sessionId());
				it.remove();
			} else {
				entry.setValue(new ActiveLink(active.sessionId(), active.castSource(), left,
						updated, active.damageMultiplier(), active.color()));
			}
		}
	}

	/** drop one caster's link when they log off */
	public static void clear(UUID player) {
		ActiveLink active = ACTIVE.remove(player);
		if (active != null) MindSessionManager.release(active.sessionId());
	}

	/** Unweaves every active link containing the purified soul. */
	public static void clearLinksTouching(UUID entityId) {
		Iterator<Map.Entry<UUID, ActiveLink>> iterator = ACTIVE.entrySet().iterator();
		while (iterator.hasNext()) {
			Map.Entry<UUID, ActiveLink> entry = iterator.next();
			if (entry.getKey().equals(entityId) || entry.getValue().links().stream()
					.anyMatch(link -> BodyProxyManager.mindIdentity(link.entity()).equals(entityId))) {
				MindSessionManager.release(entry.getValue().sessionId());
				iterator.remove();
			}
		}
	}

	/** release every link on server stop */
	public static void clearAll() {
		for (ActiveLink active : ACTIVE.values()) MindSessionManager.release(active.sessionId());
		ACTIVE.clear();
		MIRROR_BASELINES.clear();
	}

	/** Bounded owner-facing topology/cap state sourced from the authoritative links. */
	public static List<SoulLinkSnapshot> snapshots() {
		return ACTIVE.entrySet().stream().map(entry -> new SoulLinkSnapshot(entry.getKey(),
				entry.getValue().ticksLeft(), entry.getValue().links().stream()
						.map(link -> new TargetCap(link.entity().getUUID(), link.remainingMirrorCap())).toList()))
				.toList();
	}

	public record TargetCap(UUID target, float remainingMirrorDamage) { }
	public record SoulLinkSnapshot(UUID owner, int ticksLeft, List<TargetCap> topology) { }
}
