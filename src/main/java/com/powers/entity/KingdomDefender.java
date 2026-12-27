package com.powers.entity;

import com.powers.PowerStatusEffects;
import com.powers.PowersEffects;
import com.powers.fx.PowerFx;
import com.powers.fx.VisualLightning;
import com.powers.mind.BodyProxyManager;
import com.powers.power.AmethystDampening;
import com.powers.power.PowerDamage;
import com.powers.power.abilities.ControlResistance;
import com.powers.protection.PowerProtection;
import com.powers.realm.ColourKingdom;
import com.powers.realm.MiddleworldOutpostManager;
import com.powers.spell.SpellFieldManager;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** A citizen with the guardians' flanking and cover tactics. Never classified as a monster by iron golems. */
public final class KingdomDefender extends PathfinderMob {
	private static final EntityDataAccessor<Integer> KINGDOM =
			SynchedEntityData.defineId(KingdomDefender.class, EntityDataSerializers.INT);
	private int meleeUntil;
	private int nextCast;

	public KingdomDefender(EntityType<? extends KingdomDefender> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 48).add(Attributes.ARMOR, 9)
				.add(Attributes.ATTACK_DAMAGE, 6).add(Attributes.MOVEMENT_SPEED, .32)
				.add(Attributes.FOLLOW_RANGE, 26).add(Attributes.KNOCKBACK_RESISTANCE, .35);
	}

	@Override protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(KINGDOM, 0);
	}

	public ColourKingdom kingdom() { return ColourKingdom.ALL.get(getEntityData().get(KINGDOM)); }
	public void setKingdom(ColourKingdom kingdom) { getEntityData().set(KINGDOM, kingdom.ordinal()); }
	boolean shouldCloseIn() { return tickCount < meleeUntil; }

	@Override protected Component getTypeName() {
		return Component.translatable("entity.powers.kingdom_defender." + kingdom().id());
	}

	@Override protected void addAdditionalSaveData(ValueOutput out) {
		super.addAdditionalSaveData(out);
		out.putInt("Kingdom", kingdom().ordinal());
	}

	@Override protected void readAdditionalSaveData(ValueInput in) {
		super.readAdditionalSaveData(in);
		int id = in.getIntOr("Kingdom", 0);
		setKingdom(id >= 0 && id < ColourKingdom.ALL.size() ? ColourKingdom.ALL.get(id) : ColourKingdom.RED);
	}

	@Override protected void registerGoals() {
		goalSelector.addGoal(0, new FloatGoal(this));
		goalSelector.addGoal(1, new MoveTowardsRestrictionGoal(this, 1.15));
		goalSelector.addGoal(2, new CombatFlankGoal(this));
		goalSelector.addGoal(2, new GuardianTacticalGoal(this));
		goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.16, true));
		goalSelector.addGoal(5, new RandomStrollGoal(this, .78, 120));
		goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 10));
		goalSelector.addGoal(7, new RandomLookAroundGoal(this));
		targetSelector.addGoal(1, new HurtByTargetGoal(this));
		targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Mob.class, 8,
				true, false, (target, level) -> isThreat(target)));
	}

	private boolean isThreat(LivingEntity target) {
		if (!(target instanceof Mob mob) || !(mob instanceof Enemy) || isAlliedTo(mob)
				|| BodyProxyManager.isProxy(mob)) return false;
		if (mob instanceof AbstractPlayerLikeMob other && (other.guardianOwner() != null
				|| !(other instanceof DarknessCreature || other instanceof RealmHerald || other instanceof FirstVessel)))
			return false;
		return !(mob instanceof NeutralMob) || mob.getTarget() instanceof KingdomDefender
				|| mob.getTarget() instanceof Villager || mob.getTarget() instanceof Player;
	}

	/** Preserve the Middleworld truce for players, villagers, pets, terrain and all unrelated sources. */
	public static boolean blocksDamage(Entity victim, Entity attacker) {
		if (!MiddleworldOutpostManager.protects(victim.level())) return false;
		if (attacker instanceof KingdomDefender guard && victim instanceof Mob mob)
			return !guard.isThreat(mob);
		if (victim instanceof KingdomDefender guard && attacker instanceof Mob mob)
			return !guard.isThreat(mob);
		return true;
	}

	@Override public boolean canAttack(LivingEntity target) {
		if (target == null || !target.isAlive() || target.level() != level() || !super.canAttack(target)
				|| !isWithinHome(target.blockPosition()) || isAlliedTo(target)) return false;
		if (level() instanceof ServerLevel level && (PowerProtection.isSafeZone(level, target.position())
				|| SpellFieldManager.isSanctuaryProtected(level, target))) return false;
		return isThreat(target) || target instanceof Player player && !MiddleworldOutpostManager.protects(level())
				&& !player.isCreative() && !player.isSpectator() && getLastHurtByMob() == player
				&& tickCount - getLastHurtByMobTimestamp() < 160;
	}

	@Override protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		LivingEntity target = getTarget();
		if (target == null) {
			if (tickCount % 80 == 0 && getHealth() < getMaxHealth()) heal(1);
			return;
		}
		if (!canAttack(target)) {
			setTarget(null);
			return;
		}
		if (tickCount < nextCast) return;
		nextCast = tickCount + 8;
		if (distanceToSqr(target) > 20 * 20 || !getSensing().hasLineOfSight(target)
				|| PowerProtection.isSafeZone(level, position())) return;
		if (AmethystDampening.blocksPowerImpact(target)
				|| AmethystDampening.isDampened(this) || AmethystDampening.isDampenedAt(level, blockPosition())
				|| AmethystDampening.isDampenedAt(level, target.blockPosition())) {
			meleeUntil = nextCast = tickCount + 20;
			return;
		}

		// A single target means a visitor crossing the path cannot intercept the shot.
		nextCast = tickCount + 40 + random.nextInt(12);
		getLookControl().setLookAt(target, 45, 45);
		swing(InteractionHand.MAIN_HAND, getMainHandItem().getAttackAnimation());
		if (kingdom() == ColourKingdom.YELLOW) {
			VisualLightning.spawn(level, target.position());
			target.hurtServer(level, new PowerDamage.Lightning(this), 10);
			return;
		}
		PowerFx.beam(level, getEyePosition().add(0, -.36, 0), target.getEyePosition(),
				PowerFx.dust(kingdom().colour(), .84F), 10);
		if (!target.hurtServer(level, PowerDamage.source(this), 7) || !target.isAlive()) return;
		boolean control = ControlResistance.outcome(target) == ControlResistance.Outcome.FULL
				&& !SpellFieldManager.blocksForcedMovement(level, target, getUUID());
		switch (kingdom()) {
			case RED -> {
				target.igniteForSeconds(3);
				PowerFx.sound(level, position(), SoundEvents.BLAZE_SHOOT.value(), .65F, 1.32F);
			}
			case ORANGE -> {
				if (CombatCombinations.chilled(target)) CombatCombinations.shatter(level, this, target);
				else CombatCombinations.impulse(level, this, target, .85);
				PowerFx.sound(level, target.position(), SoundEvents.GENERIC_EXPLODE.value(), .55F, 1.29F);
			}
			case GREEN -> {
				if (control) target.addEffect(PowerStatusEffects.hidden(MobEffects.SLOWNESS, 33, 4, false, true));
				heal(3);
				PowerFx.sound(level, target.position(), SoundEvents.BONE_MEAL_USE, .85F, .76F);
			}
			case BLUE -> {
				if (target.isOnFire()) target.clearFire();
				CombatCombinations.chill(target);
				PowerFx.sound(level, target.position(), SoundEvents.GLASS.breakSound().orElseThrow().value(), .65F, 1.5F);
			}
			case INDIGO -> {
				target.addEffect(PowerStatusEffects.hidden(MobEffects.WEAKNESS, 65, 1, false, true));
				if (control) target.addEffect(PowerStatusEffects.hidden(PowersEffects.AMETHYST_POISONING, 26, 0, false, true));
				PowerFx.sound(level, target.position(), SoundEvents.AMETHYST_BLOCK_CHIME, .82F, .68F);
			}
			case VIOLET -> {
				if (control) target.addEffect(PowerStatusEffects.hidden(MobEffects.LEVITATION, 24, 1, false, true));
				PowerFx.sound(level, target.position(), SoundEvents.EVOKER_CAST_SPELL, .74F, 1.47F);
			}
		}
	}
}
