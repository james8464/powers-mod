package com.powers.fx;

import com.powers.player.SkillSystem;
import com.powers.spell.SpellEffect;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/** Stable wire signs shared by spell channels, completed constellations and artifact rites. */
public enum AstralSign {
	COMPASS(1, 0x78D4FF, 1.9),
	EYE(2, 0xD5A1FF, 2.1),
	STAR(3, 0xFFD178, 2.3),
	COMET(4, 0xFF895D, 4.8),
	ANCHOR(5, 0x8985FF, 1.7),
	SUN(6, 0xFFFFAF, 3.2),
	BREACH(7, 0xD873FF, 2.5),
	UNBIND(8, 0x77F6EC, 2.2),
	PULSE(9, 0xFF546D, 1.6),
	HOURGLASS(10, 0xCE93CC, 2.1),
	SPROUT(11, 0x92EF77, 2.7),
	HEARTH(12, 0xFFB54E, 2.6),
	HERALD(13, 0xFFF3A8, 3.5),
	SEAL(14, 0xEEC169, 4.8),
	BOND(15, 0xFFBA57, 1.8),
	DAWN(16, 0xFF882F, 3.4),
	GATE(17, 0x96EDFF, 1.6),
	DOME(18, 0x69DEFF, 4.4),
	PHOENIX(19, 0xFFAC54, 2.5),
	HOST(20, 0xFFE184, 4.9),
	ORBIT(21, 0x63F4EE, 2.4);

	private static final AstralSign[] SIGNS = values();
	private final int id;
	private final int color;
	private final double radius;

	AstralSign(int id, int color, double radius) {
		this.id = id;
		this.color = color;
		this.radius = radius;
	}

	public static AstralSign of(SpellEffect effect) {
		return switch (effect) {
			case SOUL_COMPASS -> COMPASS;
			case AUGURY -> EYE;
			case CARTOGRAPHERS_STAR -> STAR;
			case CELESTIAL_RUIN -> COMET;
			case DIMENSIONAL_ANCHOR -> ANCHOR;
			case PURIFICATION_CIRCLE -> SUN;
			case WARD_BREAKING_RITUAL -> BREACH;
			case DISPEL -> UNBIND;
			case BLOOD_READING -> PULSE;
			case GRAVE_RECALL -> HOURGLASS;
			case VERDANT_TENDING -> SPROUT;
			case HEARTH_SANCTUARY -> HEARTH;
		};
	}

	// A negative phase inverts the orbit and enables the corrupting branches.
	public double phase(boolean dark) {
		return dark ? -id : id;
	}

	public static AstralSign decode(double phase) {
		for (AstralSign sign : SIGNS) if (sign.id == Math.abs(phase)) return sign;
		return null;
	}

	/** Only the larger rituals paint the sky beyond the local chart. */
	public boolean skyVisible() {
		return switch (this) {
			case COMET, BREACH, SUN, HOURGLASS, STAR, HEARTH, UNBIND, SPROUT, EYE,
					HERALD, SEAL, DAWN, DOME, PHOENIX, HOST -> true;
			case COMPASS, ANCHOR, PULSE, BOND, GATE, ORBIT -> false;
		};
	}

	public double viewRange() {
		return skyVisible() ? 128.0 : 48.0;
	}

	public int tint(ServerPlayer caster) {
		return SkillSystem.hasDarknessTag(caster) ? CastPalette.DARK : color;
	}

	public void channel(ServerPlayer caster) {
		emit(caster, caster.position(), true);
	}

	public void release(ServerPlayer caster, Vec3 point) {
		emit(caster, point, false);
	}

	public void sustain(net.minecraft.server.level.ServerLevel level, Vec3 center, boolean dark, boolean ongoing) {
		ServerFxTransport.astral(level, center, this, ongoing, dark, radius, dark ? CastPalette.DARK : color);
	}

	private void emit(ServerPlayer caster, Vec3 point, boolean channel) {
		boolean dark = SkillSystem.hasDarknessTag(caster);
		// Signed vertical span distinguishes renewable channels from one-shot blooms.
		ServerFxTransport.astral(caster.level(), point, this, channel, dark,
				channel ? 1.7 : radius, dark ? CastPalette.DARK : color);
	}
}
