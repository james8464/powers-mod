package com.powers.client.screen;

import com.powers.power.rites.Rite;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Hand-placed strokes in a 17-pixel tile. No sprite atlas or per-frame vector allocation. */
final class RiteGlyph {
	private RiteGlyph() {}

	private static final int[][][] PATHS = {
		{{0,-4,4,0,0,4,-4,0,0,-4},{0,-8,0,-6},{0,6,0,8},{-8,0,-6,0},{6,0,8,0},{-5,-5,-4,-4},{4,4,5,5},{-5,5,-4,4},{4,-4,5,-5}},
		{{1,-7,-4,-5,-6,-1,-5,3,-2,6,3,6,7,2,2,3,-1,1,-2,-3,1,-7},{4,-5,4,-1},{2,-3,6,-3}},
		{{-6,-6,6,-6},{-6,6,6,6},{-4,-5,-4,-3,4,3,4,5},{4,-5,4,-3,-4,3,-4,5},{-2,4,2,4}},
		{{-6,-2,-3,-5,2,-5,6,-1,6,2,2,6,-2,6,-4,4},{-6,-6,-6,-2,-2,-2},{0,-2,0,1,3,3}},
		{{0,7,0,-2},{-1,3,-6,0,-7,-5,-2,-4,0,-1,3,-6,7,-7,6,-2,1,2},{-5,6,-2,5,2,5,5,6}},
		{{-6,-6,0,0,-6,6},{0,-6,6,0,0,6},{-8,0,-4,0}},
		{{2,-8,-5,1,0,1,-2,8,6,-2,1,-2,2,-8},{-6,-5,-4,-4},{5,4,7,5}},
		{{-7,-2,-6,3,-2,7,2,7,6,3,7,-2},{-3,3,-4,0,-3,-5},{0,2,0,-7},{3,3,4,-1,4,-5}},
		{{-8,0,-3,-4,3,-4,8,0,3,4,-3,4,-8,0},{0,-2,2,0,0,2,-2,0,0,-2},{-3,6,-4,8},{3,6,4,8}},
		{{0,-6,-6,0,0,6,2,4},{-3,0,0,-3},{0,1,1,0},{4,-5,5,-5},{4,1,4,2},{7,-2,7,-2},{6,5,6,5}},
		{{-3,-7,3,-7,3,-2,0,0,-3,-2,-3,-7},{-7,7,-5,2,0,0,5,2,7,7},{0,0,0,6},{-5,7,5,7}}
	};

	static void draw(GuiGraphicsExtractor g, Rite rite, int x, int y, int color) {
		for (int[] stroke : PATHS[rite.ordinal()]) {
			for (int i = 2; i < stroke.length; i += 2) {
				line(g, x + stroke[i-2], y + stroke[i-1], x + stroke[i], y + stroke[i+1], color);
			}
		}
	}

	static void line(GuiGraphicsExtractor g, int x, int y, int x1, int y1, int color) {
		int dx = Math.abs(x1 - x), dy = Math.abs(y1 - y);
		int sx = Integer.compare(x1, x), sy = Integer.compare(y1, y);
		int err = dx - dy;
		while (true) {
			g.fill(x, y, x + 1, y + 1, color);
			if (x == x1 && y == y1) return;
			int e = 2 * err;
			if (e > -dy) { err -= dy; x += sx; }
			if (e < dx) { err += dx; y += sy; }
		}
	}
}
