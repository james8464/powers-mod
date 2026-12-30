package com.powers.power.rites;

import com.powers.companion.ShadowCompanionEntity;
import com.powers.fx.PowerFx;
import com.powers.fx.VisualLightning;
import com.powers.mind.BodyProxyManager;
import com.powers.power.AmethystDampening;
import com.powers.power.abilities.ProjectileControl;
import com.powers.power.state.EntityFreezeController;
import com.powers.power.state.GlobalTimeStopManager;
import com.powers.power.state.MagicShieldManager;
import com.powers.protection.PowerProtection;
import com.powers.spell.SpellFieldManager;
import com.powers.util.BoundedEntityCandidates;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

/** A physical focus is the duration, line-of-sight and counterplay boundary. */
final class AnchoredRite extends EarthRites.Working {
	private final Vec3 center;
	private final AABB area;
	private final int radius;
	private final boolean dark;
	private int supply, age;

	AnchoredRite(ServerPlayer p, Rite rite, BlockPos origin, boolean dark) {
		super(p, rite, origin, rite == Rite.REFUGE ? 1200 : rite == Rite.LODESTONE ? 320 : 400);
		this.dark = dark;
		center = Vec3.atCenterOf(origin);
		radius = (rite == Rite.SILENCE ? 7 : 6) + rank;
		area = new AABB(origin).inflate(radius);
		supply = rite == Rite.REFUGE ? 32 + 8 * rank : 2 + rank / 3;
	}

	static String anchorName(Rite rite) {
		return switch (rite) {
			case REFUGE -> "a bell";
			case LODESTONE -> "a lodestone";
			case SILENCE -> "an amethyst block";
			default -> throw new IllegalArgumentException(rite.key);
		};
	}

	static boolean matches(ServerLevel level, BlockPos pos, Rite rite) {
		if (!LoadedChunks.contains(level, pos)) return false;
		var state = level.getBlockState(pos);
		return switch (rite) {
			case REFUGE -> state.is(Blocks.BELL);
			case LODESTONE -> state.is(Blocks.LODESTONE);
			case SILENCE -> state.is(Blocks.AMETHYST_BLOCK);
			default -> false;
		};
	}

	@Override boolean step(ServerPlayer owner) {
		if (!matches(level, origin, rite) || PowerProtection.isSafeZone(level, center)
				|| !PowerProtection.mayRitual(owner, level, origin) || owner.distanceToSqr(center) > 64 * 64
				|| rite != Rite.SILENCE && AmethystDampening.isDampenedAt(level, origin)) return false;
		if (age == 0) {
			if (rite == Rite.REFUGE) ring(owner);
			else PowerFx.sound(level, center, SoundEvents.AMETHYST_BLOCK_CHIME, 1.5f, rite == Rite.SILENCE ? .5f : 1.15f);
		}
		if (age % 10 == 0) PowerFx.burst(level, center.add(0, .65, 0),
				rite == Rite.REFUGE ? ParticleTypes.WAX_ON : rite == Rite.LODESTONE ? ParticleTypes.ELECTRIC_SPARK
						: ParticleTypes.SCULK_SOUL, 4, .34, .04);
		if (rite == Rite.REFUGE && age % 20 == 0) shelter(owner);
		if (rite == Rite.LODESTONE && age % 2 == 0) deflect(owner);
		age++;
		return true;
	}

	private void ring(ServerPlayer player) {
		if (level.getBlockState(origin).getBlock() instanceof BellBlock bell)
			bell.attemptToRing(player, level, origin, player.getDirection());
		PowerFx.burst(level, center.add(0, .35, 0), dark ? ParticleTypes.SMOKE : ParticleTypes.WAX_ON, 12, .45, .15);
	}

	boolean spent() { return supply <= 0 && rite != Rite.REFUGE; }

	boolean strike(ServerPlayer player, ServerPlayer owner) {
		if (!matches(level, origin, rite) || !PowerProtection.mayRitual(player, level, origin)
				|| PowerProtection.isSafeZone(level, center)
				|| SpellFieldManager.firstHarmfulRayIntercept(level, player.getUUID(),
						player.getEyePosition(), center).isPresent()) return false;
		if (rite == Rite.REFUGE) {
			supply = Math.min(32 + 8 * rank, supply + 24);
			ring(player);
			PowerFx.sound(level, center, SoundEvents.BELL_RESONATE, 1.6f, 1.3f);
		} else {
			if (player != owner && (player.isAlliedTo(owner) || !player.canHarmPlayer(owner)
					|| !PowerProtection.mayHarm(player, owner))) return false;
			--supply;
			PowerFx.sound(level, center, spent() ? SoundEvents.BEACON_DEACTIVATE : SoundEvents.AMETHYST_BLOCK_CHIME, 1.2f, 1);
		}
		VisualLightning.spawn(level, center);
		return true;
	}

	boolean suppresses(UUID source, LivingEntity target) {
		if (source.equals(target.getUUID()) || target.distanceToSqr(center) > radius * radius
				|| !matches(level, origin, rite) || target.isSpectator() || !target.isAlive()
				|| BodyProxyManager.isProxy(target) || EntityFreezeController.isFrozen(target)
				|| target instanceof ShadowCompanionEntity shadow
				&& (!shadow.revealed() || source.equals(shadow.ownerId()))) return false;
		var caster = level.getServer().getPlayerList().getPlayer(source);
		return caster != null && caster.level() == level && caster.isAlive() && !caster.isSpectator()
				&& !caster.isAlliedTo(target) && (!(target instanceof ServerPlayer p) || !p.isCreative() && caster.canHarmPlayer(p))
				&& PowerProtection.mayHarm(caster, target) && !SpellFieldManager.isSanctuaryProtected(level, target)
				&& !MagicShieldManager.global().active(target.getUUID(), level.getServer().getTickCount())
				&& SpellFieldManager.firstHarmfulRayIntercept(level, source, center,
						target.getBoundingBox().getCenter()).isEmpty();
	}

	private void shelter(ServerPlayer owner) {
		if (supply <= 0) return;
		int links = 0;
		var shields = MagicShieldManager.global();
		int tick = level.getServer().getTickCount();
		for (var target : BoundedEntityCandidates.living(level, area, 48,
				t -> t.isAlive() && !t.isSpectator() && t.distanceToSqr(center) <= radius * radius
						&& (t instanceof Villager || t instanceof ServerPlayer && !t.isShiftKeyDown()))) {
			if (PowerProtection.isSafeZone(level, target.position()) || !PowerProtection.mayRitual(owner, level, target.blockPosition())
					|| AmethystDampening.isDampened(target)) continue;
			var id = target.getUUID();
			float spent;
			if (target instanceof Villager && !shields.active(id, tick)) {
				spent = Math.min(supply, 8 + rank);
				if (!shields.raise(id, owner.getUUID(), spent, tick + 100, false, dark)) continue;
			} else spent = shields.mend(id, tick, dark, Math.min(supply, 2 + rank / 3));
			if (spent <= 0) continue;
			supply -= (int) Math.ceil(spent);
			if (!target.isInvisible()) {
				PowerFx.burst(level, target.getEyePosition(), dark ? ParticleTypes.SMOKE : ParticleTypes.WAX_ON, 4, .45, .02);
				if (links < 4 && target.distanceToSqr(center) > 1) {
					// One beam packet replaces five separate viewer searches.
					PowerFx.beam(level, center, target.getBoundingBox().getCenter(),
							PowerFx.dust(dark ? 0x171717 : 0xffd87a, .74f), 10);
					links++;
				}
			}
			if (supply <= 0) break;
		}
	}

	private void deflect(ServerPlayer owner) {
		if (GlobalTimeStopManager.isStopped(level.getServer())) return;
		for (var arrow : BoundedEntityCandidates.ofClass(level, Arrow.class, area, 32,
				a -> ProjectileControl.available(a) && !a.isNoPhysics()
						&& a.getDeltaMovement().lengthSqr() > .01
						&& a.distanceToSqr(center) <= radius * radius)) {
			var from = arrow.position();
			if (!SingularityBounds.loaded(level, from, center) || PowerProtection.isSafeZone(level, from)
					|| !PowerProtection.mayRitual(owner, level, arrow.blockPosition())
					|| SpellFieldManager.firstHarmfulRayIntercept(level, owner.getUUID(), from, center).isPresent()) continue;
			var hit = level.clip(new ClipContext(from, center, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, arrow));
			if (hit.getType() == HitResult.Type.BLOCK && !hit.getBlockPos().equals(origin)) continue;
			double speed = Math.min(2, arrow.getDeltaMovement().length());
			arrow.setDeltaMovement(center.subtract(from).normalize().scale(speed));
			arrow.syncVelocity = true;
			if (age % 6 == 0) PowerFx.burst(level, from, ParticleTypes.ELECTRIC_SPARK, 2, .09, .01);
		}
	}
}
