package com.powers.spell;

import com.powers.companion.ShadowGuard;
import com.powers.power.rites.Rite;
import com.powers.power.rites.EarthRites;

import com.powers.AmethystWardBlock;
import com.powers.PowersEffects;
import com.powers.fx.CastPalette;
import com.powers.fx.PowerFx;
import com.powers.fx.AstralSign;
import com.powers.player.LastDeathRecord;
import com.powers.player.PlayerPowers;
import com.powers.power.AmethystDampening;
import com.powers.power.PowerTargeting;
import com.powers.power.abilities.DimensionalAnchorAbility;
import com.powers.power.abilities.ForcefieldAbility;
import com.powers.protection.PowerProtection;
import com.powers.progression.PowerScalingService;
import com.powers.util.BoundedEntityCandidates;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Server-authoritative effects for the active practical grimoire catalogue. */
final class SpellEffects {
	private SpellEffects() {
	}

	private static Rite focus(ServerPlayer player, SpellEffect effect) {
		var item = player.getOffhandItem();
		return switch (effect) {
			case DIMENSIONAL_ANCHOR -> item.is(net.minecraft.world.item.Items.COMPASS)
					? Rite.LODESTONE : item.is(net.minecraft.world.item.Items.ECHO_SHARD)
					? Rite.SILENCE : null;
			case HEARTH_SANCTUARY -> item.is(net.minecraft.world.item.Items.BELL)
					? Rite.REFUGE : null;
			case VERDANT_TENDING -> item.is(net.minecraft.world.item.Items.MOSS_BLOCK)
					? Rite.RECLAIM : null;
			default -> null;
		};
	}

	static boolean maintainsFocus(ServerPlayer player, SpellDefinition spell, SpellTarget target) {
		if (target.singularity()) return player.getOffhandItem().is(net.minecraft.world.item.Items.NETHER_STAR);
		var rite = target.focus();
		if (rite != focus(player, spell.effect())) return false;
		if (rite == null || rite == Rite.RECLAIM) return true;
		double range = SpellCastValues.from(PowerScalingService.unranked(spell.id())).targetRange();
		return EarthRites.aligned(player, rite, target.blockPos(), range);
	}

	static SpellTarget acquireTarget(ServerPlayer caster, SpellDefinition spell) {
		double range = SpellCastValues.from(PowerScalingService.unranked(spell.id()))
				.targetRange();
		var rite = focus(caster, spell.effect());
		if (rite != null) {
			var site = rite == Rite.RECLAIM ? caster.blockPosition()
					: EarthRites.aimedBlock(caster, Math.min(40, range));
			return site == null ? SpellTarget.missing() : new SpellTarget(null, site, null, null, true, false, rite);
		}
		return switch (spell.effect()) {
			case HEARTH_SANCTUARY -> {
				LivingEntity aimed = PowerTargeting.findLivingTarget(caster, range);
				yield aimed instanceof ServerPlayer ? SpellTarget.entity(aimed) : SpellTarget.none();
			}
			case CELESTIAL_RUIN -> celestialTarget(caster, range);
			case DIMENSIONAL_ANCHOR -> FallingOrbit.acquire(caster, range);
			case BLOOD_READING ->
					SpellTarget.entity(PowerTargeting.findLivingTarget(caster, range));
			case WARD_BREAKING_RITUAL -> SpellTarget.block(wardTarget(caster, range));
			case DISPEL -> {
				LivingEntity optional = PowerTargeting.findLivingTarget(caster, range);
				var field = SpellFieldManager.nearestDispelTarget(caster, range).orElse(null);
				if (field != null) caster.sendSystemMessage(Component.translatable(
						"spell.powers.dispel.inspect", field.displayName()), true);
				yield SpellTarget.dispel(optional, field);
			}
			default -> SpellTarget.none();
		};
	}

	static boolean execute(ServerPlayer caster, SpellDefinition spell,
			SpellTarget lockedTarget) {
		return execute(caster, spell, lockedTarget, false);
	}

	static boolean execute(ServerPlayer caster, SpellDefinition spell,
			SpellTarget lockedTarget, boolean blade) {
		if (blade && SwordSpell.selected(caster) != spell) return false;
		if (!blade && lockedTarget != null && !lockedTarget.unlocked(caster)) return false;
		ServerLevel level = (ServerLevel) caster.level();
		SpellCastValues values = SpellCastValues.from(PowerScalingService.unranked(spell.id()));
		LivingEntity target = resolveEntity(caster, lockedTarget, values.targetRange());
		BlockPos focus = lockedTarget != null && lockedTarget.blockPos() != null
				? lockedTarget.blockPos() : target != null ? target.blockPosition() : caster.blockPosition();
		if (!PowerProtection.mayRitual(caster, level, focus)) return false;
		var rite = focus(caster, spell.effect());
		if (rite != (lockedTarget == null ? null : lockedTarget.focus())) return false;
		boolean success = rite != null
				? EarthRites.invoke(caster, rite, focus, values.targetRange())
				: switch (spell.effect()) {
			case AUGURY -> augury(caster);
			case CARTOGRAPHERS_STAR -> false;
			case HEARTH_SANCTUARY -> lockedTarget != null && lockedTarget.entityId() != null
					? bestowWard(caster, target) : hearthSanctuary(caster);
			case BLOOD_READING -> bloodReading(caster, target);
			case GRAVE_RECALL -> graveRecall(caster);
			case VERDANT_TENDING -> verdantTending(caster, values);
			case CELESTIAL_RUIN -> celestialRuin(caster, lockedTarget, values.targetRange());
			case DIMENSIONAL_ANCHOR -> FallingOrbit.selected(spell, lockedTarget)
					? blockTargetValid(caster, focus, lockedTarget.hitPoint(), values.targetRange()) && (lockedTarget.singularity()
							? caster.getOffhandItem().is(net.minecraft.world.item.Items.NETHER_STAR)
							&& com.powers.power.rites.OrbitArts.castAt(caster, lockedTarget.hitPoint(),
									com.powers.player.SkillSystem.hasDarknessTag(caster))
							: FallingOrbit.start(caster, focus))
					: com.powers.entity.PlayerLikeTarget.isCompatible(target)
					&& DimensionalAnchorAbility.apply(caster, target);
			case PURIFICATION_CIRCLE -> purification(caster, values.purificationRadius(), values.potencyTier());
			case WARD_BREAKING_RITUAL -> breakWard(caster, values, lockedTarget.blockPos());
			case DISPEL -> dispel(caster, target, values.targetRange(), lockedTarget.field());
			case SOUL_COMPASS -> false;
		};
		if (success) {
			Vec3 origin = caster.position().add(0, 1, 0);
			AstralSign sign = rite == null && FallingOrbit.selected(spell, lockedTarget) ? AstralSign.ORBIT : AstralSign.of(spell.effect());
			Vec3 locus = lockedTarget != null && lockedTarget.blockPos() != null
					? Vec3.atCenterOf(focus).add(0, 0.5, 0)
					: target != null && spell.effect() != SpellEffect.DISPEL ? target.position() : caster.position();
			sign.release(caster, locus);
			PowerFx.rune(level, caster.position().add(0, 0.08, 0), 1.9 * values.fieldRadius() / 7.0,
					sign.tint(caster), 22, level.getGameTime() * 0.04);
			PowerFx.sound(level, origin, SoundEvents.EVOKER_CAST_SPELL, 1.0f, 0.9f);
		}
		return success;
	}

	private static LivingEntity resolveEntity(ServerPlayer caster, SpellTarget target, double range) {
		if (target == null || target.entityId() == null) return null;
		var entity = ((ServerLevel) caster.level()).getEntityInAnyDimension(target.entityId());
		if (!(entity instanceof LivingEntity living)) return null;
		boolean valid = SpellTargetRules.remainsValid(living.isAlive(), living.level() == caster.level(),
				caster.hasLineOfSight(living), caster.distanceToSqr(living), range);
		return valid ? living : null;
	}

	private static boolean celestialRuin(ServerPlayer caster, SpellTarget target, double range) {
		return blockTargetValid(caster, target.blockPos(), target.hitPoint(), range)
				&& CelestialRuinManager.begin(caster, target.blockPos());
	}

	private static boolean augury(ServerPlayer caster) {
		ServerLevel level = (ServerLevel) caster.level();
		AuguryReport report = AuguryReport.create(level, caster.blockPosition());
		caster.sendSystemMessage(Component.translatable("spell.powers.augury.sky",
				report.weather().name().toLowerCase(java.util.Locale.ROOT), report.moon()));
		if (report.realm().event() == com.powers.realm.RealmEventType.NONE) {
			caster.sendSystemMessage(Component.translatable("spell.powers.augury.event.unknown"));
		} else if (report.realm().active()) {
			caster.sendSystemMessage(Component.translatable("spell.powers.augury.event.active",
					eventName(report.realm().event()),
					report.realm().severityTier(), seconds(report.realm().ticksUntilTransition())));
		} else {
			caster.sendSystemMessage(Component.translatable("spell.powers.augury.event.upcoming",
					eventName(report.realm().event()),
					report.realm().severityTier(), seconds(report.realm().ticksUntilTransition())));
		}
		reportFront(caster, "block.powers.darkness", report.darknessFront());
		reportFront(caster, "block.powers.pure_light", report.pureLightFront());
		String ritualKey = switch (report.ritualWindow().safety()) {
			case PROVISIONAL_WINDOW -> report.ritualWindow().ticksUntilTransition() >= 0L
					? "spell.powers.augury.ritual.provisional_timed"
					: "spell.powers.augury.ritual.provisional_unknown";
			case EVENT_HAZARD -> "spell.powers.augury.ritual.event_hazard";
			case LOADED_FRONT_HAZARD -> "spell.powers.augury.ritual.front_hazard";
			case INDETERMINATE_SAMPLE -> "spell.powers.augury.ritual.indeterminate";
		};
		if (report.ritualWindow().ticksUntilTransition() >= 0L) {
			caster.sendSystemMessage(Component.translatable(ritualKey,
					seconds(report.ritualWindow().ticksUntilTransition())));
		} else {
			caster.sendSystemMessage(Component.translatable(ritualKey));
		}
		caster.sendSystemMessage(Component.translatable("spell.powers.augury.uncertainty"));
		PowerFx.ring(level, caster.position().add(0.0, 0.08, 0.0), 3.2,
				0xD9E9FF, 28, level.getGameTime() * 0.04);
		PowerFx.sound(level, caster.position(), SoundEvents.AMETHYST_BLOCK_CHIME, 1.0F, 1.55F);
		return true;
	}

	private static void reportFront(ServerPlayer caster, String forceName,
			com.powers.force.LoadedFrontForecast front) {
		String translationKey = frontTranslationKey(front);
		if (!front.observed()) {
			caster.sendSystemMessage(Component.translatable(translationKey,
					Component.translatable(forceName)));
			return;
		}
		caster.sendSystemMessage(Component.translatable(translationKey,
				Component.translatable(forceName), front.observedFronts(), front.nearestDistanceBlocks()));
	}

	static String frontTranslationKey(com.powers.force.LoadedFrontForecast front) {
		if (front.truncated() && !front.observed()) return "spell.powers.augury.front.incomplete";
		if (!front.observed()) return "spell.powers.augury.front.none";
		return front.truncated()
				? "spell.powers.augury.front.sampled" : "spell.powers.augury.front.observed";
	}

	private static long seconds(long ticks) {
		return (ticks + 19L) / 20L;
	}

	private static Component eventName(com.powers.realm.RealmEventType event) {
		return Component.translatable(event == com.powers.realm.RealmEventType.DARK_ECLIPSE
				? "spell.powers.augury.event.dark_eclipse" : "spell.powers.augury.event.whiteout");
	}

	private static boolean bloodReading(ServerPlayer caster, LivingEntity target) {
		if (target == null || target == caster) return false;
		if (!PowerProtection.mayLocate(caster, target)) {
			com.powers.knowledge.MagicAttemptReporter.failure(caster, "blood_reading",
					com.powers.knowledge.MagicFailureReason.CONSENT);
			return false;
		}
		if (ShadowGuard.intercept(caster, target, ShadowGuard.Threat.SCRY)) return false;
		BloodReadingReport report = BloodReadingReport.create(target);
		caster.sendSystemMessage(Component.translatable("spell.powers.blood_reading.vitals",
				target.getDisplayName(), report.health(), report.maximumHealth(), report.healthPercent()));
		caster.sendSystemMessage(Component.translatable("spell.powers.blood_reading.warding",
				report.armour(), report.alignment().name().toLowerCase(java.util.Locale.ROOT)));
		caster.sendSystemMessage(Component.translatable("spell.powers.blood_reading.effects",
				report.effectIds().isEmpty() ? "none" : String.join(", ", report.effectIds())));
		caster.sendSystemMessage(Component.translatable("spell.powers.blood_reading.trend",
				report.recentDamage(), report.recentHealing(),
				report.trend().name().toLowerCase(java.util.Locale.ROOT)));
		caster.sendSystemMessage(Component.translatable("spell.powers.blood_reading.vulnerability",
				report.forceState().name().toLowerCase(java.util.Locale.ROOT),
				report.amethystState().name().toLowerCase(java.util.Locale.ROOT)));
		ServerLevel level = (ServerLevel) caster.level();
		PowerFx.beam(level, caster.getEyePosition(), target.getEyePosition(),
				PowerFx.dust(0x9D1735, 0.8F), 12);
		PowerFx.rune(level, target.position().add(0.0, 0.1, 0.0), 1.3,
				0x9D1735, 18, level.getGameTime() * 0.05);
		return true;
	}

	private static boolean graveRecall(ServerPlayer caster) {
		LastDeathRecord death = PlayerPowers.get(caster).lastDeath();
		if (death == null || !death.retained(caster.level().getGameTime())) {
			if (death != null) PlayerPowers.get(caster).clearLastDeath();
			caster.sendSystemMessage(Component.translatable("spell.powers.grave_recall.none"));
			return false;
		}
		caster.sendSystemMessage(Component.translatable("spell.powers.grave_recall.dimension",
				death.dimension()));
		caster.sendSystemMessage(Component.translatable("spell.powers.grave_recall.coordinates",
				death.x(), death.y(), death.z()));
		death.bearing(caster.level().dimension().identifier().toString(), caster.getX(), caster.getZ())
				.ifPresent(bearing -> caster.sendSystemMessage(
				Component.translatable("spell.powers.grave_recall.bearing", Component.translatable(bearing))));
		ServerLevel level = (ServerLevel) caster.level();
		PowerFx.rune(level, caster.position().add(0.0, 0.08, 0.0), 2.0,
				0x67405B, 24, level.getGameTime() * -0.05);
		PowerFx.sound(level, caster.position(), SoundEvents.SOUL_ESCAPE.value(), 0.8F, 0.65F);
		return true;
	}

	private static boolean verdantTending(ServerPlayer caster, SpellCastValues values) {
		ServerLevel level = (ServerLevel) caster.level();
		int radius = Math.clamp((int) Math.round(values.fieldRadius()), 2, 8);
		int inspected = 0;
		int changed = 0;
		for (BlockPos candidate : BlockPos.withinManhattan(caster.blockPosition(), radius)) {
			if (inspected++ >= VerdantTendingRules.MAX_INSPECTED_BLOCKS
					|| changed >= VerdantTendingRules.MAX_CHANGED_BLOCKS) break;
			BlockPos pos = candidate.immutable();
			BlockState state = level.getBlockState(pos);
			VerdantTendingRules.Action action = VerdantTendingRules.action(state);
			if (action == VerdantTendingRules.Action.NONE
					|| !PowerProtection.mayAffectBlock(caster, level, pos)) continue;
			boolean updated = switch (action) {
				case GROW -> grow(level, pos, state);
				case HYDRATE -> level.setBlock(pos,
						state.setValue(FarmlandBlock.MOISTURE, FarmlandBlock.MAX_MOISTURE), Block.UPDATE_CLIENTS);
				case EXTINGUISH -> level.removeBlock(pos, false);
				case NONE -> false;
			};
			if (!updated) continue;
			changed++;
			if (changed <= 12) PowerFx.burst(level, Vec3.atCenterOf(pos),
					PowerFx.dust(0x65A765, 0.75F), 3, 0.25, 0.0);
		}
		if (changed == 0) return false;
		PowerFx.ring(level, caster.position().add(0.0, 0.08, 0.0), radius,
				0x65A765, 30, level.getGameTime() * 0.03);
		PowerFx.sound(level, caster.position(), SoundEvents.BONE_MEAL_USE, 1.0F, 0.85F);
		caster.sendSystemMessage(Component.translatable("spell.powers.verdant_tending.changed", changed));
		return true;
	}

	private static boolean bestowWard(ServerPlayer caster, LivingEntity target) {
		if (!(target instanceof ServerPlayer recipient) || recipient.isSpectator()
				|| recipient.isShiftKeyDown() || recipient == caster) return false;
		boolean dark = com.powers.player.SkillSystem.hasDarknessTag(caster);
		float integrity = HearthSanctuaryRules.giftIntegrity(com.powers.player.SkillSystem.effectiveLevel(caster));
		if (!ForcefieldAbility.grantWard(caster, recipient, integrity, dark)) return false;
		ServerLevel level = (ServerLevel) caster.level();
		int color = dark ? CastPalette.DARK : 0x63ECFF;
		PowerFx.beam(level, caster.getEyePosition(), recipient.position().add(0, 1, 0),
				PowerFx.dust(color, 0.8F), 32);
		PowerFx.sound(level, recipient.position(), SoundEvents.BEACON_ACTIVATE, 0.85F, dark ? 0.58F : 1.2F);
		Component message = Component.translatable(dark ? "spell.powers.hearth_sanctuary.dark"
				: "spell.powers.hearth_sanctuary.light", caster.getDisplayName(),
				recipient.getDisplayName(), Math.round(integrity));
		caster.sendSystemMessage(message);
		recipient.sendSystemMessage(message);
		return true;
	}

	private static boolean hearthSanctuary(ServerPlayer caster) {
		ServerLevel level = (ServerLevel) caster.level();
		boolean dark = com.powers.player.SkillSystem.hasDarknessTag(caster);
		int raised = ForcefieldAbility.grantWard(caster, caster, HearthSanctuaryRules.INTEGRITY, dark) ? 1 : 0;
		for (LivingEntity target : BoundedEntityCandidates.living(level,
				caster.getBoundingBox().inflate(HearthSanctuaryRules.RADIUS),
				HearthSanctuaryRules.MAX_TARGETS - 1,
				entity -> entity != caster && entity.isAlive() && !entity.isSpectator()
						&& HearthSanctuaryRules.withinRadius(entity.distanceToSqr(caster)))) {
			if (target instanceof ServerPlayer player && player.isShiftKeyDown()) continue;
			if (ForcefieldAbility.grantWard(caster, target, HearthSanctuaryRules.INTEGRITY, dark)) raised++;
		}
		if (raised == 0) return false;
		Vec3 center = caster.position().add(0.0, 0.08, 0.0);
		PowerFx.ring(level, center, HearthSanctuaryRules.RADIUS, dark ? CastPalette.DARK : 0xD8B85B,
				32, level.getGameTime() * 0.04);
		PowerFx.ring(level, center.add(0.0, 0.12, 0.0), 2.4, dark ? CastPalette.THORN : 0x5BE2D2,
				28, level.getGameTime() * -0.05);
		PowerFx.sound(level, center, SoundEvents.BEACON_ACTIVATE, 1.0F, 0.72F);
		caster.sendSystemMessage(Component.translatable("spell.powers.hearth_sanctuary.raised", raised));
		return true;
	}

	private static boolean grow(ServerLevel level, BlockPos pos, BlockState state) {
		if (!(state.getBlock() instanceof BonemealableBlock growable)
				|| !growable.isValidBonemealTarget(level, pos, state, net.minecraft.world.level.block.BonemealSource.INTERACTION)) return false;
		growable.performBonemeal(level, level.getRandom(), pos, state, net.minecraft.world.level.block.BonemealSource.INTERACTION);
		return !level.getBlockState(pos).equals(state);
	}

	private static SpellTarget celestialTarget(ServerPlayer caster, double range) {
		HitResult hit = PowerTargeting.blockRay(caster, range);
		if (!(hit instanceof BlockHitResult blockHit)) {
			return SpellTarget.missing();
		}
		BlockPos target = blockHit.getBlockPos();
		return CelestialRuinManager.canBegin(caster.level(), target) ? SpellTarget.surface(blockHit) : SpellTarget.missing();
	}

	private static boolean purification(ServerPlayer caster, double radius, int potencyTier) {
		var offhand = caster.getItemInHand(InteractionHand.OFF_HAND);
		String catalyst = BuiltInRegistries.ITEM.getKey(offhand.getItem()).toString();
		PurificationModeRules.Mode mode = PurificationModeRules.fromCatalyst(catalyst);
		boolean applied = PurificationService.apply(caster, radius, potencyTier, mode);
		if (applied) caster.sendSystemMessage(Component.translatable(
				"spell.powers.purification_circle.mode",
				mode.name().toLowerCase(java.util.Locale.ROOT)), true);
		return applied;
	}

	private static boolean breakWard(ServerPlayer caster, SpellCastValues values, BlockPos ward) {
		if (!blockTargetValid(caster, ward, null, values.targetRange())
				|| !caster.level().getBlockState(ward).is(com.powers.PowersBlocks.AMETHYST_WARD)
				|| !AmethystWardBlock.isPowered(caster.level().getBlockState(ward))) return false;
		ServerLevel level = (ServerLevel) caster.level();
		AmethystDampening.suppressWard(level, ward, values.wardSuppressionTicks());
		PowerFx.cancelled(level, Vec3.atCenterOf(ward), 0xA66CFF);
		return true;
	}

	private static BlockPos wardTarget(ServerPlayer caster, double range) {
		HitResult hit = PowerTargeting.blockRay(caster, range);
		if (!(hit instanceof BlockHitResult blockHit)) return null;
		BlockPos pos = blockHit.getBlockPos();
		return caster.level().getBlockState(pos).is(com.powers.PowersBlocks.AMETHYST_WARD)
				&& AmethystWardBlock.isPowered(caster.level().getBlockState(pos)) ? pos : null;
	}

	private static boolean blockTargetValid(ServerPlayer caster, BlockPos target, Vec3 hit, double range) {
		if (target == null) return false;
		Vec3 start = caster.getEyePosition();
		Vec3 end = hit == null ? Vec3.atCenterOf(target) : hit;
		HitResult obstruction = caster.level().clip(new ClipContext(start, end,
				ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster));
		boolean visible = obstruction.getType() == HitResult.Type.MISS
				|| obstruction instanceof BlockHitResult block && block.getBlockPos().equals(target);
		return SpellTargetRules.remainsValid(true, true, visible, start.distanceToSqr(end), range);
	}

	private static boolean dispel(ServerPlayer caster, LivingEntity target, double range,
			SpellFieldManager.DispelTarget inspectedField) {
		boolean field = SpellFieldManager.dispel(caster, range, inspectedField);
		if (target == null) return field;
		if (target != caster && !caster.isAlliedTo(target) && !offensiveAllowed(caster, target)) return field;
		for (MobEffectInstance instance : List.copyOf(target.getActiveEffects())) {
			if (!instance.getEffect().equals(PowersEffects.AMETHYST_POISONING)) {
				target.removeEffect(instance.getEffect());
			}
		}
		if (target instanceof ServerPlayer player) PlayerPowers.get(player).clearDimensionalAnchor();
		return true;
	}

	private static boolean offensiveAllowed(ServerPlayer caster, LivingEntity target) {
		return target != null && target.isAlive() && !AmethystDampening.isDampened(target)
				&& PowerProtection.mayHarm(caster, target)
				&& !SpellFieldManager.isSanctuaryProtected((ServerLevel) target.level(), target);
	}
}
