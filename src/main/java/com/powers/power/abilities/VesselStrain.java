package com.powers.power.abilities;

import com.powers.companion.ShadowCompanionEntity;
import com.powers.entity.DarknessCreature;
import com.powers.entity.FirstVessel;
import com.powers.entity.PowerTestActor;
import com.powers.entity.RealmHerald;
import com.powers.mind.BodyProxyManager;
import com.powers.player.PlayerPowers;
import com.powers.player.SkillSystem;
import com.powers.realm.RealmKind;
import com.powers.util.PowerMessages;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

import java.util.UUID;

/** A corrupt mind pushes back through its tether. The cost belongs to the abandoned body. */
final class VesselStrain {
	private long nextPulse;
	private boolean warned;

	VesselStrain(long start) {
		nextPulse = start;
	}

	// First occupied tick, then once per second. Never catch up by charging several times at once.
	void tick(ServerPlayer controller, LivingEntity host, UUID session, long now) {
		if (now < nextPulse) return;
		nextPulse = now + 20;
		float loss = damage(controller.getMaxHealth(), percent(host));
		if (loss == 0) {
			warned = false;
			return;
		}
		if (!warned) {
			PowerMessages.sendImportant(controller, "ability.powers.vessel_strain", 2);
			warned = true;
		}
		BodyProxyManager.strain(controller, session, loss);
	}

	static float percent(LivingEntity host) {
		if (host instanceof FirstVessel) return 15;
		if (host instanceof RealmHerald herald && herald.realmKind() == RealmKind.DARK) return 10;
		if (host instanceof ShadowCompanionEntity) return 10;
		if (host instanceof DarknessCreature) return 5;
		if (!host.entityTags().contains(SkillSystem.DARKNESS_TAG)) return 0;
		if (host instanceof ServerPlayer player) return playerPercent(PlayerPowers.get(player).darknessLevel());
		if (host instanceof PowerTestActor actor) return playerPercent(actor.profile().rank());
		return 5;
	}

	static float playerPercent(int level) {
		return 2.5f + 0.5f * Math.clamp(level, 0, SkillSystem.DARKNESS_MAX_LEVEL);
	}

	static float damage(float health, float percent) {
		if (!Float.isFinite(health) || health <= 0 || !Float.isFinite(percent)) return 0;
		return health * (Math.clamp(percent, 0f, 15f) / 100f);
	}
}
