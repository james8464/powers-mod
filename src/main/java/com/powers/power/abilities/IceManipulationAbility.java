package com.powers.power.abilities;

import com.powers.PowerStatusEffects;
import com.powers.PowersMod;
import com.powers.PowersSounds;
import com.powers.fx.PowerFx;
import com.powers.fx.VisualScarRules;
import com.powers.fx.VisualScarService;
import com.powers.player.PlayerPowers;
import com.powers.power.Ability;
import com.powers.power.AmethystDampening;
import com.powers.power.PowerDamage;
import com.powers.power.PowerTargeting;
import com.powers.protection.PowerProtection;
import com.powers.spell.SpellFieldManager;
import com.powers.thermal.ThermalBlockPlan;
import com.powers.thermal.ThermalInfluence;
import com.powers.thermal.ThermalOutcome;
import com.powers.thermal.ThermalTransition;
import com.powers.thermal.ThermalWorldService;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.LinkedHashMap;
import java.util.Map;

/** An ice ray extinguishes fire, chills bodies and freezes the exposed face of natural terrain. */
public final class IceManipulationAbility extends Ability {
	public IceManipulationAbility() {
		super(PowersMod.id("ice_manipulation"), Component.translatable("ability.powers.ice_manipulation"),
				100, false);
	}

	@Override
	public boolean activate(ServerPlayer player, PlayerPowers.PlayerPowersData data) {
		ServerLevel level = player.level();
		Vec3 origin = player.getEyePosition();
		HitResult hit = PowerTargeting.raycast(player, Math.min(64, scaledRange(player, 32.0)));
		Vec3 end = hit.getLocation();
		if (SpellFieldManager.firstHarmfulRayIntercept(level, player.getUUID(), origin, end).isPresent()
				|| Double.isFinite(EnergyBeamRayResolver.safeZoneDistance(level, origin, end))) return false;
		LivingEntity target = hit instanceof EntityHitResult contact
				&& contact.getEntity() instanceof LivingEntity living ? living : null;
		if (target != null && (AmethystDampening.isDampened(target)
				|| !PowerProtection.mayHarm(player, target)
				|| SpellFieldManager.isSanctuaryProtected(level, target))) return false;
		float damage = scaledPotency(player, 8.0f);
		if (target != null && ForcefieldAbility.wardOwner(target, level.getServer().getTickCount()) != null) {
			// Even the shattering bolt stops at the shell and cannot freeze the wearer.
			target.hurtServer(level, PowerDamage.source(player), damage);
			beam(level, origin, end, false);
			return true;
		}

		Map<BlockPos, ThermalBlockPlan> mutations = new LinkedHashMap<>();
		double dist = origin.distanceTo(end);
		Vec3 dir = end.subtract(origin).normalize();
		BlockPos previous = null;
		for (double d = 0; d < dist; d += .5) {
			BlockPos pos = BlockPos.containing(origin.add(dir.scale(d)));
			if (pos.equals(previous)) continue;
			previous = pos;
			if (!LoadedChunks.contains(level, pos)) break;
			var state = level.getBlockState(pos);
			if (state.hasBlockEntity() || !state.getFluidState().isEmpty() && !(state.getBlock() instanceof LiquidBlock)) continue;
			ThermalWorldService.plan(level, pos, ThermalInfluence.ICE).ifPresent(plan -> mutations.put(pos, plan));
		}
		BlockPos support = target != null ? target.blockPosition().below()
				: hit instanceof BlockHitResult block ? block.getBlockPos() : null;
		Direction face = hit instanceof BlockHitResult blockHit ? blockHit.getDirection() : Direction.UP;
		if (support != null && hit.getType() != HitResult.Type.MISS) {
			int radius = Math.clamp((int) scaledRange(player, 1.6), 1, 3);
			planRime(level, support, face, radius, mutations);
		}
		// Validate every original block before the first mutation or the first point of damage.
		for (ThermalBlockPlan change : mutations.values()) {
			if (!ThermalWorldService.authorized(player, level, change)) return false;
		}
		if (target != null && target.hurtServer(level, PowerDamage.source(player), damage) && target.isAlive()) {
			target.clearFire();
			BrittleArmorManager.apply(target);
			target.addEffect(PowerStatusEffects.hidden(MobEffects.SLOWNESS, scaledDuration(player, 120), 4, false, true));
			target.addEffect(PowerStatusEffects.hidden(MobEffects.WEAKNESS, scaledDuration(player, 100), 1, false, true));
			if (target.canFreeze()) {
				// Vanilla thaws twice as fast as it freezes. Sustain full frost before it starts to recede.
				int freeze = target.getTicksRequiredToFreeze() + 2 * scaledDuration(player, 50);
				target.setTicksFrozen(Math.max(target.getTicksFrozen(), freeze));
			}
		}
		if (support != null && hit.getType() != HitResult.Type.MISS) {
			VisualScarService.request(level, player, support, face,
					VisualScarRules.Impact.ICE, level.getServer().getTickCount());
		}
		for (ThermalBlockPlan mutation : mutations.values()) ThermalWorldService.commit(level, mutation);
		beam(level, origin, end, hit.getType() != HitResult.Type.MISS);
		return true;
	}

	/** Walk one exposed plane. Hidden cells, waterlogged builds and inventories are never replaced. */
	private static void planRime(ServerLevel level, BlockPos center, Direction face, int radius,
			Map<BlockPos, ThermalBlockPlan> plan) {
		for (int u = -radius; u <= radius; u++) {
			for (int v = -radius; v <= radius; v++) {
				if (u * u + v * v > radius * radius) continue;
				BlockPos pos = switch (face.getAxis()) {
					case X -> center.offset(0, v, u);
					case Y -> center.offset(u, 0, v);
					case Z -> center.offset(u, v, 0);
				};
				BlockPos surface = pos.relative(face);
				if (!LoadedChunks.contains(level, pos) || !LoadedChunks.contains(level, surface)
						|| !level.getWorldBorder().isWithinBounds(pos)
						|| !level.getBlockState(surface).getCollisionShape(level, surface).isEmpty()) continue;
				BlockState state = level.getBlockState(pos);
				if (state.hasBlockEntity() || state.isAir() || state.getDestroySpeed(level, pos) < 0) continue;
				if (state.getBlock() instanceof LiquidBlock) {
					ThermalWorldService.plan(level, pos, ThermalInfluence.ICE).ifPresent(p -> plan.putIfAbsent(pos, p));
				} else if (state.getFluidState().isEmpty() && (state.is(BlockTags.BASE_STONE_OVERWORLD)
						|| state.is(BlockTags.BASE_STONE_NETHER) || state.is(BlockTags.DIRT)
						|| state.is(BlockTags.GRASS_BLOCKS) || state.is(BlockTags.SAND)
						|| state.is(Blocks.GRAVEL) || state.is(Blocks.CLAY)
						|| state.is(Blocks.COBBLESTONE))) {
					plan.putIfAbsent(pos, new ThermalBlockPlan(pos, state,
							new ThermalTransition(ThermalInfluence.ICE, ThermalWorldService.classify(state),
									ThermalOutcome.FREEZE), Blocks.ICE.defaultBlockState()));
				}
			}
		}
	}

	private static void beam(ServerLevel level, Vec3 origin, Vec3 end, boolean impact) {
		PowerFx.beam(level, origin, end, PowerFx.dust(0xB0EEFF, 1.05F), 38);
		PowerFx.sound(level, origin, PowersSounds.FROST_WIND, 1.1F, 1F);
		int drifts = Math.min(7, (int) (origin.distanceTo(end) / 2));
		for (int i = 1; i <= drifts; i++) {
			PowerFx.clarityBurst(level, origin.lerp(end, i / (drifts + 1.0)),
					ParticleTypes.SNOWFLAKE, 4, .19, .045);
		}
		if (impact) {
			PowerFx.burst(level, end, new BlockParticleOption(ParticleTypes.BLOCK, Blocks.ICE.defaultBlockState()),
					15, .23, .13);
			PowerFx.burst(level, end, ParticleTypes.SNOWFLAKE, 22, .72, .11);
			PowerFx.sound(level, end, SoundEvents.GLASS.breakSound().orElseThrow().value(), .72F, .76F);
		}
	}
}
