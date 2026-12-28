package com.powers.power.crystals;

import com.powers.PowersItems;
import com.powers.audio.LayeredAudioCue;
import com.powers.audio.LayeredAudioService;
import com.powers.fx.PowerFx;
import com.powers.entity.FirstVessel;
import com.powers.mind.BodyProxyManager;
import com.powers.player.SkillSystem;
import com.powers.power.AmethystDampening;
import com.powers.power.MagicUseGate;
import com.powers.power.PowerTargeting;
import com.powers.protection.PowerProtection;
import com.powers.testing.TestingOverrides;
import com.powers.util.BoundedEntityCandidates;
import com.powers.util.PowerMessages;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Items;

import java.util.Comparator;

/** Couples a vanilla spyglass to a crystal in the other hand. Never changes a subject's effects. */
public final class CrystalSight {
	private CrystalSight() {}

	/** Called after the normal amethyst check. No scan or session for players without a raised glass. */
	public static void tick(ServerPlayer viewer) {
		if (!viewer.getUseItem().is(Items.SPYGLASS) || viewer.isSpectator()) return;
		var lens = viewer.getOffhandItem();
		boolean dark = lens.is(PowersItems.DARK_CRYSTAL);
		if (!dark && !lens.is(PowersItems.LIGHT_CRYSTAL)) return;
		int age = viewer.getTicksUsingItem();
		if (age < 5 || age % 10 >= 5 || !MagicUseGate.ongoingAllowed(viewer)) return;
		if (dark && !SkillSystem.hasDarknessTag(viewer) && !TestingOverrides.unrestricted(viewer.getUUID())) return;

		var target = read(viewer, dark);
		if (target == null) return;
		if (age < 15) {
			LayeredAudioService.privateCue(viewer, viewer.getEyePosition(),
					dark ? LayeredAudioCue.DARK_WHISPER : LayeredAudioCue.LIGHT_CHORUS, .21F, dark ? .86F : 1.2F);
		}
		int range = (int) Math.ceil(viewer.distanceTo(target));
		if (dark) {
			var mark = target.position().add(0, target.getBbHeight() * .70, 0);
			PowerFx.sighting(viewer, mark);
			String kind = hidden(target) ? "veiled" : "pursuit";
			PowerMessages.overlay(viewer, Component.translatable("crystal.powers.sight." + kind,
					target.getDisplayName(), range));
		} else {
			float hp = target instanceof FirstVessel vessel ? vessel.effectiveHealth() : target.getHealth();
			float max = target instanceof FirstVessel vessel ? vessel.effectiveMaximumHealth() : target.getMaxHealth();
			PowerMessages.overlay(viewer, Component.translatable("crystal.powers.sight.pulse",
					target.getDisplayName(), (int) Math.ceil(hp), (int) Math.ceil(max), range));
		}
	}

	static LivingEntity read(ServerPlayer viewer, boolean dark) {
		if (!dark) {
			var subject = PowerTargeting.findLivingTarget(viewer, 48);
			return subject != null && !hidden(subject) && permitted(viewer, subject) ? subject : null;
		}
		var eye = viewer.getEyePosition();
		var look = viewer.getLookAngle();
		// Restrict the search to the glass's forward arc, including elevated and airborne attackers.
		var box = viewer.getBoundingBox().expandTowards(look.scale(32)).inflate(5);
		var candidates = BoundedEntityCandidates.living(viewer.level(), box, 48,
				e -> e != viewer && e.isAlive() && e.isPickable() && !e.isSpectator()
						&& (hidden(e) || e instanceof Mob mob && mob.getTarget() == viewer)
						&& viewer.distanceToSqr(e) <= 32 * 32
						&& e.getEyePosition().subtract(eye).normalize().dot(look) > .986,
				Comparator.comparingDouble(viewer::distanceToSqr));
		for (var subject : candidates) {
			if (permitted(viewer, subject)) return subject;
		}
		return null;
	}

	private static boolean hidden(LivingEntity subject) {
		return subject.isInvisible() || subject.hasEffect(MobEffects.INVISIBILITY);
	}

	private static boolean permitted(ServerPlayer viewer, LivingEntity subject) {
		// A passive inspection must never spend a jewel to override denied locator consent.
		return !BodyProxyManager.isProxy(subject) && viewer.hasLineOfSight(subject)
				&& !AmethystDampening.blocksPowerImpact(subject)
				&& PowerProtection.mayContinueLocate(viewer, subject, null);
	}
}
