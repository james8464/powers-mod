package com.powers.realm;

import com.powers.PowersMod;
import com.powers.companion.ShadowCompanionEntity;
import com.powers.entity.DarknessCreature;
import com.powers.entity.FirstVessel;
import com.powers.entity.RadiantSentinel;
import com.powers.entity.RealmHerald;
import com.powers.player.SkillSystem;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;

/** Native guardians and aligned players draw strength directly from their own realm. */
public final class RealmAffinity {
	private static final Identifier HOME = PowersMod.id("home_realm");
	private static final AttributeModifier STRIKE = new AttributeModifier(HOME, .20, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
	private static final AttributeModifier ARMOR = new AttributeModifier(HOME, 4, AttributeModifier.Operation.ADD_VALUE);
	private static final AttributeModifier POISE = new AttributeModifier(HOME, .15, AttributeModifier.Operation.ADD_VALUE);

	private RealmAffinity() {}

	/** A summoned Shadow and the First Vessel carry Darkness even without a player tag. */
	public static boolean dark(LivingEntity entity) {
		return entity instanceof DarknessCreature || entity instanceof FirstVessel || entity instanceof ShadowCompanionEntity
				|| entity instanceof RealmHerald herald && herald.realmKind() == RealmKind.DARK
				|| entity.entityTags().contains(SkillSystem.DARKNESS_TAG);
	}

	/** Returns the mindscape occupying this level, or null outside the opposed realms. */
	public static RealmKind kind(Level level) {
		var id = level.dimension().identifier();
		if (!id.getNamespace().equals(PowersMod.MOD_ID)) return null;
		return switch (id.getPath()) {
			case "light_realm" -> RealmKind.LIGHT;
			case "dark_realm" -> RealmKind.DARK;
			default -> null;
		};
	}

	/** Reconcile on entity load and player allegiance changes. No scans or permanent base attribute edits. */
	public static void reconcile(LivingEntity entity, RealmKind kind) {
		boolean active = kind != null && (dark(entity) ? kind == RealmKind.DARK
				: kind == RealmKind.LIGHT && (entity instanceof ServerPlayer
						|| entity instanceof RadiantSentinel || entity instanceof RealmHerald));
		set(entity.getAttribute(Attributes.ATTACK_DAMAGE), STRIKE, active);
		set(entity.getAttribute(Attributes.ARMOR), ARMOR, active);
		set(entity.getAttribute(Attributes.KNOCKBACK_RESISTANCE), POISE, active);
	}

	private static void set(AttributeInstance attribute, AttributeModifier modifier, boolean active) {
		if (attribute == null || attribute.hasModifier(HOME) == active) return;
		if (active) attribute.addTransientModifier(modifier);
		else attribute.removeModifier(HOME);
	}
}
