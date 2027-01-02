package com.powers.entity;

import com.powers.fx.CastPalette;
import com.powers.PowersSounds;
import com.powers.animation.CastingHand;
import com.powers.animation.CastingPose;
import com.powers.animation.CastingPoseService;
import com.powers.animation.CastingStyle;
import com.powers.boss.FirstVesselCombat;
import com.powers.boss.FirstVesselPhase;
import com.powers.boss.FirstVesselPowerCatalogue;
import com.powers.boss.FirstVesselRules;
import com.powers.boss.FirstVesselEncounterSnapshot;
import com.powers.boss.FirstVesselTacticalPlanner;
import com.powers.boss.BossReactionRules;
import com.powers.boss.BossReactionTarget;
import com.powers.companion.LoreDialogueContext;
import com.powers.companion.LoreDialogueEngine;
import com.powers.companion.DialogueProviderRuntime;
import com.powers.fx.PowerFx;
import com.powers.player.PlayerPowers;
import com.powers.power.AmethystDampening;
import com.powers.power.artifact.ArtifactFieldManager;
import com.powers.item.artifact.ArtifactAlignment;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.HashMap;
import java.util.Map;

/**
 * Player-shaped tactical raid boss whose adapters mirror the innate powers.
 * The planner inspects a maximum of 24 actions on a ten-tick cadence and all
 * area queries use the same hard entity cap.
 */
public final class FirstVessel extends AbstractPlayerLikeMob implements BossReactionTarget {
	private static final int RECONSTITUTION_TICKS = 100;
	private final ServerBossEvent bossEvent = new ServerBossEvent(getUUID(),
			Component.translatable("entity.powers.first_vessel"),
			BossEvent.BossBarColor.WHITE, BossEvent.BossBarOverlay.NOTCHED_20);
	private final Map<String, Integer> lastActionAt = new HashMap<>();
	private final FirstVesselTacticalPlanner planner = new FirstVesselTacticalPlanner();
	private final LoreDialogueEngine dialogue = new LoreDialogueEngine();
	private FirstVesselPhase phase = FirstVesselPhase.AWAKENING;
	private int lastCastAt = -1_000;
	private String previousAction = "none";
	private int scaledPlayers;
	private float effectiveMaximumHealth = FirstVesselRules.BASE_HEALTH;
	private float effectiveHealth = FirstVesselRules.BASE_HEALTH;
	// Server-thread scope: wards see the real hit, not the vanilla-health adapter's reduced amount.
	private float incomingWardDamage = Float.NaN;
	private boolean reconstitutionUsed;
	private int reconstitutionTicks;
	private float reconstitutionDamage;
	private boolean lastFirmamentUsed;
	private long lastBossReactionAt = Long.MIN_VALUE;

	private FirstVesselWindup windup;
	private java.util.UUID previousTarget;
	private final FirstVesselMelee melee = new FirstVesselMelee();
	private final FirstVesselThunderGoal thunder = new FirstVesselThunderGoal(this);

	public FirstVessel(EntityType<? extends Monster> type, Level level) {
		super(type, level);
		goalSelector.addGoal(1, thunder);
		setPersistenceRequired();
		setCustomName(Component.translatable("entity.powers.first_vessel"));
		setCustomNameVisible(true);
		setCanPickUpLoot(false);
		bossEvent.setDarkenScreen(true).setPlayBossMusic(true).setCreateWorldFog(true);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes()
				// Layer custom vitality above vanilla's clamp so the boss retains its authored health.
				.add(Attributes.MAX_HEALTH, 1_024.0)
				.add(Attributes.ARMOR, 16.0)
				.add(Attributes.ARMOR_TOUGHNESS, 16.0)
				.add(Attributes.ATTACK_DAMAGE, 36.0)
				.add(Attributes.ATTACK_KNOCKBACK, 2.0)
				.add(Attributes.ATTACK_SPEED, 4.0)
				.add(Attributes.MOVEMENT_SPEED, 0.33)
				.add(Attributes.FOLLOW_RANGE, 96.0)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.8);
	}

	@Override
	public BossReactionRules.BossKind bossReactionKind() {
		return BossReactionRules.BossKind.FIRST_VESSEL;
	}

	@Override
	public long lastBossReactionAt() { return lastBossReactionAt; }

	@Override
	public void markBossReaction(long tick) { lastBossReactionAt = tick; }

	@Override
	protected void registerTargetGoals() {
		targetSelector.addGoal(1, new HurtByTargetGoal(this));
		targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this,
				Player.class, 5, true, false,
				(target, level) -> target instanceof Player player
						&& !player.isCreative() && !player.isSpectator()));
	}

	@Override
	protected boolean usesSharedRangedCombat() {
		return false;
	}

	@Override
	public boolean doHurtTarget(ServerLevel level, net.minecraft.world.entity.Entity target) {
		return melee.ready(this, target, level, bossEvent, phase.name(),
				windup != null || reconstitutionTicks > 0 || investigatingThunder())
				&& super.doHurtTarget(level, target);
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		updateBossState(level);
		if (melee.blocksPlanning(this, bossEvent, phase.name()) || investigatingThunder()) return;
		if (windup != null) {
			if (tickCount < windup.releaseTick) {
				// Hold the casting stance without cancelling knockback or other external movement.
				getNavigation().stop();
				return;
			}
			showPhase();
			var cast = windup;
			windup = null;
			if (cast.technique != null) {
				String technique = cast.technique;
				if ("world_suture".equals(technique)) FirstVesselCombat.worldSuture(level, this);
				else FirstVesselCombat.lastFirmament(level, this);
				previousTarget = null;
				lastCastAt = tickCount;
				return;
			}
			LivingEntity target = getTarget();
			var action = cast.action;
			boolean warned = target != null && target.getUUID().equals(cast.target);
			boolean answered = warned && target instanceof ServerPlayer defender
					&& (com.powers.realm.KingdomAnswers.answer(level, this, defender, action.powerId())
					|| cast.stolen && FirstVesselSight.answer(level, this, defender, action.powerId(), cast.takeoff));
			if (answered) CastingPoseService.clear(this);
			else if (warned && cast.stolen && target instanceof ServerPlayer archer)
				FirstVesselSight.returnShot(level,this,archer,action.powerId());
			if (answered || warned && FirstVesselCombat.cast(level, this, target, action, phase)) {
				lastActionAt.put(action.powerId(), tickCount);
				previousAction = action.powerId();
				previousTarget = target.getUUID();
				lastCastAt = tickCount;
			}
			return;
		}
		if (reconstitutionTicks > 0) {
			tickReconstitution(level);
			return;
		}
		double healthRatio = effectiveHealthRatio();
		if (FirstVesselRules.shouldBeginReconstitution(healthRatio, reconstitutionUsed)) {
			beginReconstitution(level);
			return;
		}
		LivingEntity target = getTarget();
		if (target == null || !target.isAlive()) return;
		if (phase != FirstVesselPhase.AWAKENING && tickCount % 240 == 0) {
			beginTechniqueTelegraph(level, "world_suture");
			return;
		}
		if (phase == FirstVesselPhase.LAST_COVENANT && healthRatio < 0.15
				&& !lastFirmamentUsed) {
			lastFirmamentUsed = true;
			beginTechniqueTelegraph(level, "last_firmament");
			return;
		}
		if (tickCount % 260 == 0 && target instanceof ServerPlayer player
				&& castStolenPower(level, player)) return;
		if (!FirstVesselRules.planningTick(tickCount)
				|| !FirstVesselRules.canPlan(phase, tickCount - lastCastAt, previousAction)) return;
		// Vanilla MeleeAttackGoal cannot start before world tick 20. Give it
		// one selector update before a close-range opening cast can lock it out.
		if (level.getGameTime() < 23 && isWithinMeleeAttackRange(target) && hasLineOfSight(target)) return;
		castFromDeck(level, target);
	}

	private void updateBossState(ServerLevel level) {
		if (scaledPlayers == 0) updatePlayerScaling(level);
		float ratio = effectiveHealthRatio();
		bossEvent.setProgress(Math.clamp(ratio, 0.0F, 1.0F));
		FirstVesselPhase nextPhase = FirstVesselRules.phase(ratio);
		if (nextPhase != phase) {
			phase = nextPhase;
			if (windup == null) showPhase();
			else if (windup.technique != null) windup.showSeals(bossEvent);
			FirstVesselDialogue.announce(this, level, "boss.powers.first_vessel.phase_"
					+ phase.name().toLowerCase(java.util.Locale.ROOT));
			announceLore(level, "phase_" + phase.name().toLowerCase(java.util.Locale.ROOT));
			FirstVesselCombat.sevenfoldStep(level, this);
		}
		if (!hasEffect(net.minecraft.world.effect.MobEffects.RESISTANCE)
				&& getAttribute(Attributes.SCALE).getBaseValue() != 1.0) {
			getAttribute(Attributes.SCALE).setBaseValue(1.0);
		}
	}

	private void showPhase() {
		bossEvent.setColor(phase == FirstVesselPhase.LAST_COVENANT
				? BossEvent.BossBarColor.RED : BossEvent.BossBarColor.WHITE);
		bossEvent.setName(Component.translatable("boss.powers.first_vessel.phase."
				+ phase.name().toLowerCase(java.util.Locale.ROOT)));
	}

	private void updatePlayerScaling(ServerLevel level) {
		int players = FirstVesselEncounterSnapshot.participants(this, level);
		if (players == 0) return;
		float ratio = effectiveHealthRatio();
		effectiveMaximumHealth = (float) (FirstVesselRules.BASE_HEALTH
				* FirstVesselRules.playerScale(players));
		effectiveHealth = Math.max(1.0F, effectiveMaximumHealth * ratio);
		scaledPlayers = players;
	}

	private boolean castFromDeck(ServerLevel level, LivingEntity target) {
		var deck = FirstVesselPowerCatalogue.deck(phase);
		boolean sameExchange = target.getUUID().equals(previousTarget) && tickCount - lastCastAt <= 80;
		var decision = planner.choose(deck,
				FirstVesselEncounterSnapshot.capture(this, level, target,
						effectiveHealthRatio(), sameExchange ? previousAction : "none"), tickCount,
				lastActionAt, CombatCombinations.chilled(target), CombatCombinations.wardIntegrity(level, target) > 0);
		if (decision == null) return false;
		// The movement goal already walks around cover. Never advertise a cast that cannot reach.
		if (decision.action().requiresSight() && !getSensing().hasLineOfSight(target)) return false;
		if (!FirstVesselRules.ready(phase, tickCount - lastCastAt, sameExchange ? previousAction : "none",
				decision.action().powerId(), CombatCombinations.chilled(target))) return false;
		windup = FirstVesselWindup.aim(this, level, bossEvent, decision.action(), false);
		return true;
	}
	private void beginTechniqueTelegraph(ServerLevel level, String technique) {
		windup = FirstVesselWindup.technique(this, level, bossEvent, technique);
	}

	/** Only the primary hit of an aimed strike can break one seal. */
	public void breakStormSeal(ServerLevel level) {
		if (windup == null || !isAlive() || level != level() || !windup.interrupt(this, level, bossEvent)) return;
		windup = null;
		lastCastAt = tickCount;
		showPhase();
	}

	private boolean castStolenPower(ServerLevel level, ServerPlayer target) {
		var action = FirstVesselPowerCatalogue.stolenPower(PlayerPowers.get(target).getSlotIds(),
				lastActionAt, tickCount, hasLineOfSight(target));
		if (action == null) return false;
		FirstVesselDialogue.announce(this, level, "boss.powers.first_vessel.power_theft");
		windup = FirstVesselWindup.aim(this, level, bossEvent, action, true);
		return true;
	}

	/** Committed attacks and recovery keep their existing counters. */
	public boolean investigateThunder(ServerLevel level, Vec3 point) {
		return windup == null && reconstitutionTicks == 0 && !melee.committed()
				&& !FirstVesselRules.shouldBeginReconstitution(effectiveHealthRatio(), reconstitutionUsed)
				&& thunder.listen(level, point);
	}

	public boolean investigatingThunder() { return thunder.canUse(); }

	private void beginReconstitution(ServerLevel level) {
		reconstitutionUsed = true;
		reconstitutionTicks = RECONSTITUTION_TICKS;
		reconstitutionDamage = 0.0F;
		FirstVesselDialogue.announce(this, level, "boss.powers.first_vessel.reconstitution");
		PowerFx.sound(level, position(), PowersSounds.DARK_WHISPER, 2.0F, 0.4F);
		CastingPoseService.start(this, CastingPose.CHANNEL, CastingStyle.FIRST_VESSEL,
				CastingHand.BOTH, RECONSTITUTION_TICKS);
	}

	private void tickReconstitution(ServerLevel level) {
		setDeltaMovement(0.0, 0.0, 0.0);
		boolean suppressed = reconstitutionTicks % 5 == 0
				&& (AmethystDampening.isDampenedAt(level, blockPosition())
				|| ArtifactFieldManager.contains(level, position(), ArtifactAlignment.LIGHT));
		if (suppressed || FirstVesselRules.channelInterrupted(
				reconstitutionDamage, effectiveMaximumHealth)) {
			reconstitutionTicks = 0;
			CastingPoseService.clear(this);
			FirstVesselDialogue.announce(this, level, "boss.powers.first_vessel.interrupted");
			PowerFx.cancelled(level, position().add(0, 1, 0), CastPalette.THORN);
			return;
		}
		if (reconstitutionTicks % 5 == 0) {
			double progress = 1.0 - reconstitutionTicks / (double) RECONSTITUTION_TICKS;
			PowerFx.rune(level, position(), 2.5 + progress * 5.5, CastPalette.DARK,
					28, level.getGameTime() * 0.09);
			PowerFx.spiral(level, position(), 1.8, 6.0, CastPalette.THORN, 24, progress * Math.PI * 2.0);
		}
		if (--reconstitutionTicks == 0) {
			CastingPoseService.clear(this);
			heal(effectiveMaximumHealth * 0.25F);
			FirstVesselDialogue.announce(this, level, "boss.powers.first_vessel.restored");
			PowerFx.burst(level, position().add(0, 1, 0),
					com.powers.PowersParticles.ECLIPSE, 6, 0.7, 0.02);
		}
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		if (amount <= 0.0F || effectiveHealth <= 0.0F) return false;
		if (getHealth() <= 1.5F && effectiveHealth > 1.0F) setHealth(getMaxHealth());
		float beforeLayer = getHealth();
		float safeAmount = Math.min(amount, Math.max(0.5F, beforeLayer - 1.0F));
		boolean hurt;
		float previousWardDamage = incomingWardDamage;
		incomingWardDamage = amount;
		try {
			hurt = super.hurtServer(level, source, safeAmount);
		} finally {
			incomingWardDamage = previousWardDamage;
		}
		if (!hurt) return false;
		thunder.cancel();
		float layerLoss = Math.max(0.0F, beforeLayer - getHealth());
		float effectiveLoss = safeAmount > 0.0F && amount > safeAmount
				? layerLoss * amount / safeAmount : layerLoss;
		if (layerLoss > 0) effectiveLoss += com.powers.realm.HeartStaff.strike(this, source);
		effectiveLoss = Math.max(0.01F, effectiveLoss);
		effectiveHealth = Math.max(0.0F, effectiveHealth - effectiveLoss);
		if (reconstitutionTicks > 0) reconstitutionDamage = com.powers.realm.HeartArmour.channelPressure(
				this, source, reconstitutionDamage + effectiveLoss);
		if (effectiveHealth <= 0.0F) {
			setHealth(Math.max(1.0F, getHealth()));
			super.hurtServer(level, source, Float.MAX_VALUE);
		} else if (getHealth() <= 1.0F) {
			setHealth(Math.min(getMaxHealth(), effectiveHealth));
		}
		return true;
	}

	/** Supplies the shared ward hook with the current unscaled hit, including nested-call restoration. */
	public float incomingWardDamage(float fallback) {
		return Float.isFinite(incomingWardDamage) ? incomingWardDamage : fallback;
	}
	@Override
	public void heal(float amount) {
		if (amount <= 0.0F) return;
		effectiveHealth = Math.min(effectiveMaximumHealth, effectiveHealth + amount);
		super.heal(Math.min(amount, getMaxHealth() - getHealth()));
	}

	/** A public wind-up, without the target, the deck or any future action. */
	public record Telegraph(String power, int seals, boolean requiresSight) {}

	public Telegraph telegraph() {
		if (reconstitutionTicks > 0) return new Telegraph("reconstitution", 0, false);
		return windup == null || tickCount >= windup.releaseTick ? null : windup.read();
	}

	public float effectiveHealth() { return effectiveHealth; }

	public float effectiveMaximumHealth() { return effectiveMaximumHealth; }

	private float effectiveHealthRatio() { return effectiveHealth / Math.max(1.0F, effectiveMaximumHealth); }

	@Override
	public void startSeenByPlayer(ServerPlayer player) {
		super.startSeenByPlayer(player);
		bossEvent.addPlayer(player);
	}

	@Override
	public void stopSeenByPlayer(ServerPlayer player) {
		super.stopSeenByPlayer(player);
		bossEvent.removePlayer(player);
	}

	private void announceLore(ServerLevel level, String milestone) {
		FirstVesselDialogue.announceLore(this, level, dialogue, new LoreDialogueContext(
				level.dimension().identifier().getPath(), effectiveHealthRatio() < 0.35,
				false, phase.ordinal() * 4, "both", previousAction, false, true, milestone));
	}

	@Override
	public void die(DamageSource source) {
		if (level() instanceof ServerLevel level) {
			announceLore(level, "defeated");
			for (var player : level.players()) {
				if (player.distanceToSqr(this) <= 128.0 * 128.0) com.powers.realm.Bellwake.homecoming(player);
			}
			PowerFx.rune(level, position(), 16.0, CastPalette.THORN, 64, 0.0);
			PowerFx.spiral(level, position(), 8.0, 20.0, CastPalette.INK, 64, 0.0);
			PowerFx.burst(level, position().add(0, 1, 0), com.powers.PowersParticles.ECLIPSE,
					32, 3.0, 0.16);
			PowerFx.sound(level, position(), net.minecraft.sounds.SoundEvents.END_PORTAL_SPAWN,
					3.0F, 0.55F);
		}
		dialogue.forget(getUUID());
		DialogueProviderRuntime.forget(getUUID());
		bossEvent.removeAllPlayers();
		super.die(source);
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putInt("PowersFirstVesselPhase", phase.ordinal());
		output.putBoolean("PowersFirstVesselReconstitution", reconstitutionUsed);
		output.putBoolean("PowersFirstVesselFirmament", lastFirmamentUsed);
		output.putFloat("PowersFirstVesselHealth", effectiveHealth);
		output.putFloat("PowersFirstVesselMaxHealth", effectiveMaximumHealth);
		output.putInt("PowersFirstVesselScaledPlayers", scaledPlayers);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		int storedPhase = Math.clamp(input.getIntOr("PowersFirstVesselPhase", 0),
				0, FirstVesselPhase.values().length - 1);
		phase = FirstVesselPhase.values()[storedPhase];
		reconstitutionUsed = input.getBooleanOr("PowersFirstVesselReconstitution", false);
		lastFirmamentUsed = input.getBooleanOr("PowersFirstVesselFirmament", false);
		effectiveMaximumHealth = FirstVesselRules.sanitizeMaximum(
				input.getFloatOr("PowersFirstVesselMaxHealth", FirstVesselRules.BASE_HEALTH));
		effectiveHealth = FirstVesselRules.sanitizeHealth(input.getFloatOr(
				"PowersFirstVesselHealth", effectiveMaximumHealth), effectiveMaximumHealth);
		scaledPlayers = Math.clamp(input.getIntOr("PowersFirstVesselScaledPlayers",
				effectiveMaximumHealth > FirstVesselRules.BASE_HEALTH ? 1 : 0),
				0, FirstVesselRules.MAX_CANDIDATES);
		showPhase();
		bossEvent.setProgress(effectiveHealthRatio());
	}
}
