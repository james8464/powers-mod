package com.powers.power.rites;

import com.powers.config.ResolvedPowerPolicy;
import com.powers.fx.PowerFx;
import com.powers.player.PlayerPowers;
import com.powers.power.PowerDamage;
import com.powers.power.abilities.ControlResistance;
import com.powers.power.abilities.ForcefieldAbility;
import com.powers.protection.ConsentKind;
import com.powers.protection.PowerProtection;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import com.powers.protection.ProtectionQuery;
import com.powers.spell.SpellFieldManager;
import com.powers.util.BoundedEntityCandidates;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

/** A travelling fracture follows exposed soil up and down steps, stopping at masonry. */
final class Fault extends EarthRites.Working {
	private static final int MAX_HITS = 24;
	private final Set<UUID> struck = new HashSet<>();
	private final boolean shockOnly;
	private final Vec3 from, forward, side;
	private int distance, remaining, y;
	private final Random grain;
	private double drift;
	private BlockPos last, pending;

	Fault(ServerPlayer p) {
		super(p, Rite.SUNDERING, p.blockPosition().below(), 80);
		shockOnly = p.isShiftKeyDown();
		from = p.position();
		grain = new Random(origin.asLong() ^ Long.rotateLeft(level.getGameTime(), 13));
		forward = Vec3.directionFromRotation(0, p.getYRot());
		side = new Vec3(-forward.z, 0, forward.x);
		y = origin.getY();
		remaining = ScarMemory.budget(24 + 12 * rank);
	}

	@Override boolean step(ServerPlayer p) {
		if (pending == null && distance >= 10 + rank * 3) return false;
		if (!shockOnly && (remaining <= 0 || !ResolvedPowerPolicy.resolve(level).allowTerrainDamage())) return false;
		if (!SingularityBounds.permitted(level, p, Vec3.atCenterOf(origin))) return false;
		if (distance == 0 && !ScarMemory.natural(level.getBlockState(origin))) return false;
		// A bounded walk follows the cast bearing. Fill the elbow of each diagonal
		// step first, so a fracture cannot skip over the corner of a wall.
		BlockPos pos = pending;
		if (pos == null) do {
			distance++;
			drift = distance == 1 ? 0 : distance == 2 ? .75
					: Math.clamp(drift * .83 + (grain.nextDouble() - .5) * 1.35, -1.65, 1.65);
			var head = from.add(forward.scale(distance)).add(side.scale(drift));
			pos = BlockPos.containing(head.x, y, head.z);
		} while (distance == 1 && pos.equals(origin));
		var prev = last == null ? origin : last;
		int dx = pos.getX() - prev.getX(), dz = pos.getZ() - prev.getZ();
		if (dx == 0 && dz == 0) return true;
		if (Math.abs(dx) + Math.abs(dz) > 1) {
			boolean xFirst = Math.abs(dx) > Math.abs(dz)
					|| Math.abs(dx) == Math.abs(dz) && Math.abs(forward.x) > Math.abs(forward.z);
			var elbow = prev.offset(xFirst ? Integer.signum(dx) : 0, 0, xFirst ? 0 : Integer.signum(dz));
			// A paid first step must never be reported as failed if the next cell is blocked.
			pending = pos;
			return advance(p, elbow, 1 + rank / 6);
		}
		pending = null;
		if (!advance(p, pos.atY(y), 2 + rank / 4)) return false;
		if (!shockOnly && rank >= 6 && distance >= 3 && remaining > 0) {
			// Shallow shelves alternate along the two banks. Keep the same
			// excavation budget and a single combat check at the spine.
			int phase = (distance - 3) % 5;
			int bank = ((distance - 3) / 5 & 1) == 0 ? 1 : -1;
			if (phase < 3) {
				shelf(p, bank, phase == 1 && rank >= 8 ? 2 : 1);
				if (phase == 0 && rank == 10) shelf(p, -bank, 1);
			}
		}
		return true;
	}

	private void shelf(ServerPlayer caster, int bank, int width) {
		boolean alongX = Math.abs(side.x) >= Math.abs(side.z);
		var top = last;
		for (int i = 0; i < width && remaining > 0; i++) {
			top = top.offset(alongX ? bank : 0, 0, alongX ? 0 : bank);
			if (!LoadedChunks.contains(level, top) || !level.getBlockState(top.above()).isAir()
					|| !cut(caster, top, 1)) break;
		}
	}

	private boolean advance(ServerPlayer caster, BlockPos pos, int depth) {
		if (pos.getX() == origin.getX() && pos.getZ() == origin.getZ()
				|| !LoadedChunks.contains(level, pos)) return false;
		if (!level.getBlockState(pos.above()).isAir()) pos = pos.above();
		else if (level.getBlockState(pos).isAir()) pos = pos.below();
		if (!level.getBlockState(pos.above()).isAir()) return false;
		if (shockOnly) {
			var state = level.getBlockState(pos);
			if (!ScarMemory.natural(state) || !shockAllowed(caster, pos)) return false;
			surface(pos, state);
		} else if (!cut(caster, pos, depth)) return false;
		shake(caster, pos);
		last = pos;
		y = pos.getY();
		return true;
	}

	// Shock mode does not edit terrain, but still respects territorial claims.
	private boolean shockAllowed(ServerPlayer caster, BlockPos pos) {
		var center = Vec3.atCenterOf(pos);
		return SingularityBounds.permitted(level, caster, center)
				&& PowerProtectionAdapters.allows(new ProtectionQuery(ProtectionAction.TERRAIN,
						level, pos, caster.getUUID(), null))
				&& SpellFieldManager.firstHarmfulRayIntercept(level, caster.getUUID(),
						caster.getEyePosition(), center).isEmpty();
	}

	private void shake(ServerPlayer caster, BlockPos pos) {
		if (struck.size() >= MAX_HITS) return;
		var crest = Vec3.atBottomCenterOf(pos.above()).add(0, .12, 0);
		double radius = 1.2 + .055 * rank;
		var bounds = AABB.ofSize(crest, 2 * radius, 1.5, 2 * radius);
		int tick = level.getServer().getTickCount();
		for (var target : BoundedEntityCandidates.living(level, bounds, 16,
				t -> t != caster && (t instanceof ServerPlayer || t.getType().getCategory() == MobCategory.MONSTER)
						&& t.onGround() && !t.isPassenger() && !struck.contains(t.getUUID())
						&& Math.abs(t.getY() - crest.y) < .72 && t.distanceToSqr(crest) <= radius * radius)) {
			if (!caster.isAlive() || caster.level() != level || struck.size() >= MAX_HITS) break;
			var body = target.getBoundingBox().getCenter();
			var support = target.blockPosition().below();
			if (!CombatImpact.allowed(caster, target) || ForcefieldAbility.wardOwner(target, tick) != null
					|| !pos.equals(support) && !shockAllowed(caster, support)
					|| !SingularityBounds.loaded(level, caster.getEyePosition(), target.getEyePosition())
					|| !caster.hasLineOfSight(target) || !SingularityBounds.loaded(level, crest, body)
					|| level.clip(new ClipContext(crest, body, ClipContext.Block.COLLIDER,
							ClipContext.Fluid.NONE, caster)).getType() != HitResult.Type.MISS) continue;
			struck.add(target.getUUID());
			boolean control = canLift(caster, target);
			if (!caster.isAlive() || caster.level() != level) break;
			var resistance = ControlResistance.outcome(target);
			if (control && resistance == ControlResistance.Outcome.FULL && target.isUsingItem()) {
				var use = target.getUseItem().getUseAnimation();
				if (use == ItemUseAnimation.BOW || use == ItemUseAnimation.CROSSBOW || use == ItemUseAnimation.BLOCK)
					target.stopUsingItem();
			}
			// PvP damage and forced movement have separate permissions. Vanilla
			// damage can itself add knockback, so preserve existing motion on denial.
			var before = target.getDeltaMovement();
			if (!target.hurtServer(level, PowerDamage.source(caster), 4 + .65f * rank)
					|| !target.isAlive() || target.level() != level) continue;
			var lift = ControlResistance.adjustImpulse(new Vec3(0, .42 + .028 * rank, 0), resistance);
			var box = target.getBoundingBox().move(lift);
			boolean launch = control && SingularityBounds.loaded(level, box) && level.noBlockCollision(target, box);
			target.setDeltaMovement(launch ? before.add(lift) : before);
			target.syncVelocity = true;
		}
	}

	private boolean canLift(ServerPlayer caster, LivingEntity target) {
		if (SpellFieldManager.blocksForcedMovement(level, target, caster.getUUID())) return false;
		if (target instanceof ServerPlayer player) {
			var policy = ResolvedPowerPolicy.resolve(level);
			if (policy.requireTeleportConsent() && !policy.hostileForcedMovement()
					&& !PlayerPowers.get(player).allowsConsent(ConsentKind.TELEPORT)) return false;
		}
		return PowerProtection.mayForceMove(caster, target);
	}

	private void surface(BlockPos top, BlockState state) {
		level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state),
				top.getX() + .5, top.getY() + 1.04, top.getZ() + .5, shockOnly ? 8 : 13, .36, .12, .36, .19);
		if (distance % 3 == 1 && pending == null && !top.equals(last)) {
			var sounds = state.getSounds(level);
			var cue = shockOnly ? sounds.stepSound() : sounds.breakSound();
			PowerFx.sound(level, Vec3.atCenterOf(top), cue.map(net.minecraft.core.Holder::value)
					.orElse(SoundEvents.SCULK_CLICKING), 1.25f, .56f + grain.nextFloat() * .22f);
		}
	}

	private boolean cut(ServerPlayer caster, BlockPos top, int depth) {
		int removed = 0;
		for (int i = 0; i < depth && remaining > 0; i++) {
			var pos = top.below(i);
			if (!caster.isAlive() || caster.level() != level || !ScarMemory.permitted(caster, pos)) break;
			var state = level.getBlockState(pos);
			if (!ScarMemory.natural(state) || state.getDestroySpeed(level, pos) < 0) break;
			// One surface crumble per step. Buried layers still notify neighbours and
			// sculk, without broadcasting a full break sound and 64 fragments per cell.
			if (!level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState())) break;
			level.gameEvent(GameEvent.BLOCK_DESTROY, pos, GameEvent.Context.of(caster, state));
			ScarMemory.record(level, pos, state);
			remaining--;
			if (removed++ == 0) surface(top, state);
		}
		return removed > 0;
	}
}
