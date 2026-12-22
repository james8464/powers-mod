package com.powers.client;

import com.powers.hud.AbilityGlyphStyle;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Draws semantic ability sigils consistently across the HUD and artifact interfaces. */
public final class AbilityGlyphRenderer {
	private AbilityGlyphRenderer() {
	}

	public static void draw(GuiGraphicsExtractor graphics, String abilityId,
			int centerX, int centerY, int color) {
		switch (AbilityGlyphStyle.forAbility(abilityId)) {
			case EMPTY -> diamond(graphics, centerX, centerY, 2, 0xFF626874);
			case LIGHTNING -> {
				graphics.fill(centerX, centerY - 6, centerX + 2, centerY - 1, color);
				graphics.fill(centerX - 2, centerY - 1, centerX + 2, centerY + 2, color);
				graphics.fill(centerX - 2, centerY + 2, centerX, centerY + 7, color);
			}
			case FLAME -> {
				diamond(graphics, centerX, centerY + 2, 5, color);
				diamond(graphics, centerX + 1, centerY - 4, 3, color);
			}
			case AIR -> {
				for (int step = 0; step < 5; step++) {
					graphics.fill(centerX - 7 + step, centerY - 3 + step,
							centerX - 5 + step, centerY + 3 + step, color);
					graphics.fill(centerX + 5 - step, centerY - 3 + step,
							centerX + 7 - step, centerY + 3 + step, color);
				}
			}
			case TIME -> {
				graphics.fill(centerX - 5, centerY - 6, centerX + 6, centerY - 4, color);
				graphics.fill(centerX - 5, centerY + 4, centerX + 6, centerY + 6, color);
				for (int step = 0; step < 4; step++) {
					graphics.fill(centerX - 3 + step, centerY - 4 + step,
							centerX + 4 - step, centerY - 3 + step, color);
					graphics.fill(centerX - step, centerY + step,
							centerX + step + 1, centerY + step + 1, color);
				}
			}
			case FROST -> {
				graphics.fill(centerX, centerY - 7, centerX + 1, centerY + 8, color);
				graphics.fill(centerX - 7, centerY, centerX + 8, centerY + 1, color);
				for (int offset = -5; offset <= 5; offset++) {
					graphics.fill(centerX + offset, centerY + offset,
							centerX + offset + 1, centerY + offset + 1, color);
					graphics.fill(centerX + offset, centerY - offset,
							centerX + offset + 1, centerY - offset + 1, color);
				}
			}
			case SHADOW -> {
				diamond(graphics, centerX, centerY, 7, color);
				diamond(graphics, centerX + 3, centerY - 2, 6, 0xFF11131B);
			}
			case HEALING -> {
				graphics.fill(centerX - 2, centerY - 7, centerX + 3, centerY + 8, color);
				graphics.fill(centerX - 7, centerY - 2, centerX + 8, centerY + 3, color);
			}
			case SPEED -> {
				for (int arrow = -1; arrow <= 1; arrow++) {
					int y = centerY + arrow * 5;
					graphics.fill(centerX - 6, y, centerX + 5, y + 2, color);
					graphics.fill(centerX + 2, y - 2, centerX + 7, y + 4, color);
				}
			}
			case SHIELD -> {
				graphics.fill(centerX - 6, centerY - 6, centerX + 6, centerY - 4, color);
				for (int side = -1; side <= 1; side += 2) {
					int x = centerX + side * 5;
					graphics.fill(x - 1, centerY - 4, x + 1, centerY + 2, color);
					for (int i = 0; i < 5; i++) {
						int edge = x - i * side;
						graphics.fill(edge - 1, centerY + 1 + i, edge + 1, centerY + 3 + i, color);
					}
				}
			}
			case SUMMON -> {
				for (int side = -1; side <= 1; side++) {
					int x = centerX + 5 * side;
					int y = centerY + (side == 0 ? -2 : 1);
					graphics.fill(x - 2, y - 4, x + 2, y, color);
					graphics.fill(x - 2, y + 1, x + 2, y + 5, color);
				}
			}
			case GROUND -> {
				graphics.fill(centerX - 7, centerY, centerX + 7, centerY + 2, color);
				graphics.fill(centerX - 1, centerY - 5, centerX + 1, centerY + 5, color);
				for (int i = 0; i < 3; i++) {
					graphics.fill(centerX - 4 - i, centerY + 2 + i, centerX - 2 - i, centerY + 4 + i, color);
					graphics.fill(centerX + 2 + i, centerY + 2 + i, centerX + 4 + i, centerY + 4 + i, color);
				}
			}
			case CROWN -> {
				graphics.fill(centerX - 6, centerY, centerX + 6, centerY + 3, color);
				graphics.fill(centerX - 6, centerY + 4, centerX + 6, centerY + 6, color);
				for (int i = -1; i <= 1; i++) {
					int x = centerX + i * 5;
					graphics.fill(x - 1, centerY - (i == 0 ? 6 : 4), x + 1, centerY, color);
				}
			}
			case STAR -> {
				diamond(graphics, centerX, centerY, 4, color);
				graphics.fill(centerX - 1, centerY - 7, centerX + 1, centerY + 7, color);
				graphics.fill(centerX - 7, centerY - 1, centerX + 7, centerY + 1, color);
			}
			case BEAM -> {
				for (int i = -5; i <= 5; i++) {
					graphics.fill(centerX + i - 1, centerY - i - 1, centerX + i + 2, centerY - i + 2, color);
				}
				diamond(graphics, centerX + 4, centerY - 4, 3, color);
			}
			case SIZE -> {
				graphics.fill(centerX - 6, centerY + 2, centerX - 2, centerY + 6, color);
				graphics.fill(centerX, centerY - 3, centerX + 6, centerY + 6, color);
				graphics.fill(centerX - 6, centerY - 6, centerX + 6, centerY - 5, color);
			}
			case GENERIC -> {
				diamond(graphics, centerX, centerY, 6, color);
				diamond(graphics, centerX, centerY, 2, 0xFF11131B);
			}
		}
	}

	public static void diamond(GuiGraphicsExtractor graphics, int centerX, int centerY,
			int radius, int color) {
		for (int dy = -radius; dy <= radius; dy++) {
			int half = radius - Math.abs(dy);
			graphics.fill(centerX - half, centerY + dy,
					centerX + half + 1, centerY + dy + 1, color);
		}
	}
}
