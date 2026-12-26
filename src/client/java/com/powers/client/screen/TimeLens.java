package com.powers.client.screen;

import com.powers.client.ClientSuperSpeedComfort;
import com.powers.client.fx.FxAccessibility;
import com.powers.power.rites.Rite;
import com.powers.power.rites.RitePulse;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Peripheral seconds marks at rest. In motion their reflections stretch in the direction of travel. */
final class TimeLens {
	private TimeLens() {}

	static void render(GuiGraphicsExtractor g, Minecraft mc, int mask, boolean dark) {
		boolean stride = (mask & RitePulse.bit(Rite.STILLSTRIDE)) != 0;
		boolean clock = (mask & RitePulse.bit(Rite.QUICKENING)) != 0;
		boolean speed = ClientSuperSpeedComfort.active() || stride;
		if ((!speed && !clock) || FxAccessibility.reducedMotion(mc)) return;
		double time = mc.player.tickCount + mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
		double scale = FxAccessibility.effectScale(mc);
		int w = mc.getWindow().getGuiScaledWidth(), h = mc.getWindow().getGuiScaledHeight();
		int cx = w / 2, cy = h / 2;
		double motion = Math.clamp(mc.player.getDeltaMovement().horizontalDistance() * 1.4, 0, 1);
		int tint = dark ? 0x06070a : speed ? 0x9de7ff : 0xffce71;
		for (int i = 0; i < 52; i++) {
			double a = Math.TAU * i / 52 + (clock ? time * .004 : 0);
			double ux = Math.cos(a), uy = Math.sin(a);
			double edge = Math.min(cx / Math.max(.001, Math.abs(ux)), cy / Math.max(.001, Math.abs(uy)));
			double phase = (time * .038 + i * .618034) % 1;
			double fall = Math.sin(phase * Math.PI);
			double start = edge * (.92 + .08 * phase);
			double length = (i % 4 == 0 ? 6 : 2) + (speed ? 28 * motion * fall : 0);
			if (!clock && !stride && motion < .08) continue;
			int opacity = (int) (scale * (22 + 104 * fall * (i % 4 == 0 ? 1 : .55)));
			if (opacity < 1) continue;
			int color = opacity << 24 | tint;
			RiteGlyph.line(g, cx + (int) (ux * start), cy + (int) (uy * start),
					cx + (int) (ux * (start - length)), cy + (int) (uy * (start - length)), color);
		}
	}
}
