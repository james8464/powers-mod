package com.powers.companion;

import com.mojang.authlib.GameProfile;
import com.powers.companion.combat.ShadowCombatController;
import com.powers.entity.AbstractPlayerLikeMob;
import com.powers.entity.PlayerLikeTarget;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.UUID;

/** Real unarmed player-shaped body for one Darkness user's persistent Shadow. */
public final class ShadowCompanionEntity extends AbstractPlayerLikeMob implements PlayerLikeTarget {
	private static final String OWNER_KEY = "PowersShadowOwner";
	private static final String ENERGY_KEY = "PowersShadowEnergy";
	private static final String REVEALED_KEY = "PowersShadowRevealed";
	private static final EntityDataAccessor<ResolvableProfile> PROFILE =
			SynchedEntityData.defineId(ShadowCompanionEntity.class,
					EntityDataSerializers.RESOLVABLE_PROFILE);
	private static final EntityDataAccessor<Boolean> REVEALED =
			SynchedEntityData.defineId(ShadowCompanionEntity.class, EntityDataSerializers.BOOLEAN);

	private UUID ownerId;
	private UUID orderedTarget;
	private int stoodDownAt = -100;
	private int energy = ShadowCompanionRules.MAX_ENERGY;

	/** A combat order lasts only while this body retains that target. */
	public void orderAttack(LivingEntity target) {
		setTarget(target);
		orderedTarget = target == null ? null : target.getUUID();
		if (target != null) stoodDownAt = -100;
	}

	/** A stop has to survive the next AI pulse. A fresh hit can break the ceasefire. */
	void endHunt(boolean guardOwner) {
		orderAttack(null);
		getNavigation().stop();
		stoodDownAt = guardOwner ? -100 : tickCount;
	}

	public boolean standingDown() {
		return tickCount - stoodDownAt < 100;
	}

	public boolean followingAttackOrder() {
		if (getTarget() == null || !getTarget().getUUID().equals(orderedTarget)) orderedTarget = null;
		return orderedTarget != null;
	}

	public ShadowCompanionEntity(EntityType<? extends Monster> type, Level level) {
		super(type, level);
		setConstitution();
		setHealth(getMaxHealth());
		setCanPickUpLoot(false);
		addTag(com.powers.player.SkillSystem.DARKNESS_TAG);
	}

	/** The owner stores the persistent identity. A chunk must never resurrect an earlier projection. */
	@Override
	public boolean shouldBeSaved() {
		return false;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(PROFILE, ResolvableProfile.createUnresolved("Shadow"));
		builder.define(REVEALED, false);
	}

	/** Binds one newly created body to its owner and persistent state. */
	public void configure(ServerPlayer owner, ShadowCompanionData data) {
		ownerId = owner.getUUID();
		energy = ShadowCompanionRules.energy(data.energy());
		getEntityData().set(PROFILE, ResolvableProfile.createResolved(owner.getGameProfile()));
		setCustomName(Component.literal("Shadow of " + owner.getScoreboardName()));
		setCustomNameVisible(false);
		setPersistenceRequired();
		setRevealed(data.revealed());
	}

	// The shared player-shaped mob defaults belong to the summoned guardians, not Shadow.
	private void setConstitution() {
		getAttribute(Attributes.MAX_HEALTH).setBaseValue(20.0);
		getAttribute(Attributes.ARMOR).setBaseValue(20.0);
		getAttribute(Attributes.ARMOR_TOUGHNESS).setBaseValue(12.0);
		getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(0.8);
	}

	public UUID ownerId() {
		return ownerId;
	}

	@Override
	public String testingUsername() {
		return getName().getString();
	}

	/** Profile synchronized to the renderer for the owner's current wide/slim skin. */
	public GameProfile ownerProfile() {
		return getEntityData().get(PROFILE).partialProfile();
	}

	public boolean revealed() {
		return getEntityData().get(REVEALED);
	}

	/** Keep one identity and health pool while the physical body is withdrawn. */
	public void setRevealed(boolean revealed) {
		getEntityData().set(REVEALED, revealed);
		var presentation = ShadowCompanionRules.presentation(revealed);
		if (!revealed) {
			setLastHurtByMob(null);
			if (!followingAttackOrder()) {
				setTarget(null);
				getNavigation().stop();
			}
			stopRiding();
			ejectPassengers();
			clearFire();
			setTicksFrozen(0);
			setAirSupply(getMaxAirSupply());
			setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
			for (var effect : java.util.List.copyOf(getActiveEffects())) {
				if (!effect.getEffect().value().isBeneficial()) removeEffect(effect.getEffect());
			}
		}
		resetFallDistance();
		setInvisible(!presentation.globallyVisible() || hasEffect(MobEffects.INVISIBILITY));
		noPhysics = !presentation.collidable();
		setNoGravity(!presentation.collidable() || ownerId != null
				&& com.powers.companion.combat.ShadowPowerRuntime.active(ownerId, "flight"));
		setPermanentlyInvulnerable(!presentation.externallyVulnerable());
	}

	// Vanilla targeting, projectiles and pressure plates consult different predicates.
	// The owner can still give orders to the same session through its private handle.
	@Override public boolean isSpectator() { return !revealed(); }
	@Override public boolean isAttackable() { return revealed() && super.isAttackable(); }
	@Override public boolean isPickable() { return revealed() && super.isPickable(); }
	@Override public boolean canBeHitByProjectile() { return revealed() && super.canBeHitByProjectile(); }
	@Override public boolean canBeCollidedWith(Entity other) { return revealed() && super.canBeCollidedWith(other); }
	@Override public boolean canBeLeashed() { return revealed() && super.canBeLeashed(); }
	@Override protected boolean canRide(Entity vehicle) { return revealed() && super.canRide(vehicle); }
	@Override protected boolean canAddPassenger(Entity rider) { return revealed() && super.canAddPassenger(rider); }
	@Override public boolean canUsePortal(boolean passengers) { return revealed() && super.canUsePortal(passengers); }
	@Override public boolean canPickUpLoot() { return revealed() && super.canPickUpLoot(); }
	@Override public boolean isIgnoringBlockTriggers() { return !revealed() || super.isIgnoringBlockTriggers(); }
	@Override public boolean isPreventingPlayerRest(ServerLevel level, Player player) {
		return revealed() && super.isPreventingPlayerRest(level, player);
	}
	@Override public boolean isSilent() { return !revealed() || super.isSilent(); }
	@Override public boolean dampensVibrations() { return !revealed() || super.dampensVibrations(); }
	@Override public boolean isCurrentlyGlowing() { return revealed() && super.isCurrentlyGlowing(); }
	@Override public void setInvisible(boolean value) { super.setInvisible(value || !revealed()); }
	@Override public void setNoGravity(boolean value) { super.setNoGravity(value || !revealed()); }
	@Override protected boolean isAffectedByBlocks() { return revealed() && super.isAffectedByBlocks(); }
	@Override public boolean isAffectedByFluids() { return revealed() && super.isAffectedByFluids(); }
	@Override public boolean isPushedByFluid() { return revealed() && super.isPushedByFluid(); }
	@Override public boolean canBreatheUnderwater() { return !revealed() || super.canBreatheUnderwater(); }
	@Override public boolean fireImmune() { return !revealed() || super.fireImmune(); }
	@Override public void setRemainingFireTicks(int ticks) { super.setRemainingFireTicks(revealed() ? ticks : 0); }
	@Override public boolean canFreeze() { return revealed() && super.canFreeze(); }
	@Override public void setTicksFrozen(int ticks) { super.setTicksFrozen(revealed() ? ticks : 0); }
	@Override public boolean ignoreExplosion(Explosion explosion) { return !revealed() || super.ignoreExplosion(explosion); }
	@Override public boolean isPushedByExplosions() { return revealed() && super.isPushedByExplosions(); }
	@Override public void push(Entity other) { if (revealed()) super.push(other); }
	@Override public void push(double x, double y, double z) { if (revealed()) super.push(x, y, z); }
	@Override protected void pushEntities() { if (revealed()) super.pushEntities(); }
	@Override public void knockback(double strength, double x, double z, DamageSource source,
			float damage, boolean force) {
		if (revealed()) super.knockback(strength, x, z, source, damage, force);
	}
	@Override public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		if (!revealed()) return false;
		if (!source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_RESISTANCE)) amount *= 0.60F;
		if (!super.hurtServer(level, source, amount)) return false;
		// A projectile’s causing entity is its shooter. Do not chase arrows or abandon a live order.
		if (isAlive() && ownerId != null && source.getEntity() instanceof LivingEntity attacker
				&& level.getEntity(ownerId) instanceof ServerPlayer owner
				&& !ShadowWatch.busy(this) && !ShadowSenses.scouting(this)
				&& !ShadowConjurationManager.active(ownerId)
				&& !(followingAttackOrder() && ShadowCombatController.canPursue(owner, this, getTarget()))
				&& ShadowCombatController.canPursue(owner, this, attacker)) {
			stoodDownAt = -100;
			// Holding position allows ranged retaliation without waking the vanilla melee chase.
			if (ShadowCompanionStore.get(owner).stance() != ShadowStance.STAY) setTarget(attacker);
			getLookControl().setLookAt(attacker, 60, 60);
		}
		return true;
	}
	@Override public boolean isAffectedByPotions() { return revealed() && super.isAffectedByPotions(); }
	@Override public boolean addEffect(MobEffectInstance effect, Entity source) {
		return (revealed() || source == this) && super.addEffect(effect, source);
	}
	@Override public void forceAddEffect(MobEffectInstance effect, Entity source) {
		if (revealed() || source == this) super.forceAddEffect(effect, source);
	}

	public int energy() {
		return energy;
	}

	public void setEnergy(int value) {
		energy = ShadowCompanionRules.energy(value);
	}

	@Override
	protected void registerTargetGoals() {
		// The bounded Shadow combat controller owns targets and tactical decisions.
	}

	@Override
	protected boolean wandersWhenIdle() {
		// A random MOVE goal can replace a live route or take Shadow away from a guard post.
		return false;
	}

	@Override
	protected boolean usesSharedRangedCombat() {
		return false;
	}

	@Override
	public boolean canAttack(LivingEntity target) {
		return ownerId != null && !ownerId.equals(target.getUUID()) && super.canAttack(target);
	}

	@Override
	public boolean isPushable() {
		return revealed() && super.isPushable();
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		if (ownerId == null || tickCount % 10 != 0 || getTarget() != null) return;
		ServerPlayer owner = level.getServer().getPlayerList().getPlayer(ownerId);
		if (owner == null || owner.level() != level || !owner.isAlive()) return;
		if (ShadowWatch.busy(this) || ShadowSenses.scouting(this) || ShadowCompanionStore.get(owner).stance() != ShadowStance.FOLLOW) return;
		if (ShadowCompanionRules.shouldFollow(distanceToSqr(owner))) {
			getNavigation().moveTo(owner, 1.15);
		}
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		if (ownerId != null) output.putString(OWNER_KEY, ownerId.toString());
		output.putInt(ENERGY_KEY, energy);
		output.putBoolean(REVEALED_KEY, revealed());
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		setConstitution();
		if (getHealth() > getMaxHealth()) setHealth(getMaxHealth());
		String owner = input.getStringOr(OWNER_KEY, "");
		try {
			ownerId = owner.isBlank() ? null : UUID.fromString(owner);
		} catch (IllegalArgumentException ignored) {
			ownerId = null;
		}
		if (ownerId != null) getEntityData().set(PROFILE, ResolvableProfile.createUnresolved(ownerId));
		setEnergy(input.getIntOr(ENERGY_KEY, ShadowCompanionRules.MAX_ENERGY));
		setRevealed(input.getBooleanOr(REVEALED_KEY, false));
	}
}
