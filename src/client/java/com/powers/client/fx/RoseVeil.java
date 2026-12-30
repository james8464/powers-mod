package com.powers.client.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.powers.PowersMod;
import com.powers.player.RosePassageSync;
import com.powers.realm.worldgen.RoseGate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.function.Function;

/** A traveller's own reflection in the violet lens. Drawn in the opening at world depth. */
final class RoseVeil {
	private static final BlockPos SILL = RoseGate.TRIGGER;
	private static final BlockPos LINTEL = SILL.above(8);
	private static final AABB WINDOW = new AABB(Vec3.atLowerCornerOf(SILL.offset(-3, 1, 0)),
			Vec3.atLowerCornerOf(SILL.offset(4, 8, 1)));
	private static final Identifier FLOW = PowersMod.id("block/kingdom_portal_white_ebb");
	private static final Identifier STILL = Identifier.withDefaultNamespace("block/white_wool");

	private RoseVeil() {}

	static void submit(Minecraft client, SubmitNodeCollector collector, Vec3 eye, double time, double scale) {
		var player = client.player;
		var level = client.level;
		if (player == null || level == null || !nearby(player.position()) || SILL.distToCenterSqr(eye) > 80*80
				|| !player.isAlive() || !RosePassageSync.offered(player)
				|| !level.hasChunk(SILL.getX() >> 4, SILL.getZ() >> 4)) return;
		var frustum = client.gameRenderer.mainCamera().getCullFrustum();
		if (frustum != null && !frustum.isVisible(WINDOW)) return;
		// Both jambs lie in this chunk. Snapshot the opening here, never read the level during drawing.
		long cells = aperture(level.getChunkAt(SILL)::getBlockState);
		if (cells == 0) return;
		var atlas = client.getAtlasManager().getAtlasOrThrow(AtlasIds.BLOCKS);
		var tile = atlas.getSprite(scale < .45 ? STILL : FLOW);
		float u0 = tile.getU0(), u1 = tile.getU1(), v0 = tile.getV0(), v1 = tile.getV1();
		float x = (float)(WINDOW.minX - eye.x), y = (float)(WINDOW.minY - eye.y);
		float z = (float)(SILL.getZ() + .5 - eye.z);
		collector.submitCustomGeometry(new PoseStack(), RenderTypes.translucentMovingBlock(),
				(pose, out) -> draw(out, x, y, z, cells, time, scale, u0, u1, v0, v1));
	}

	static boolean nearby(Vec3 feet) {
		return SILL.distToCenterSqr(feet) <= 60*60;
	}

	// A seven-bit row per course, from the three black stones to the pearl above.
	static long aperture(Function<BlockPos, BlockState> read) {
		if (!read.apply(SILL).is(Blocks.CHISELED_POLISHED_BLACKSTONE)
				|| !read.apply(LINTEL).is(Blocks.PEARLESCENT_FROGLIGHT)) return 0;
		var p = SILL.mutable();
		long cells = 0;
		for (int row = 0; row < 7; row++) {
			int w = Math.min(3, 4 - Math.abs(row - 3));
			for (int x = -w; x <= w; x++)
				if (read.apply(p.set(SILL.getX() + x, SILL.getY() + row + 1, SILL.getZ())).isAir())
					cells |= 1L << (row*7 + x + 3);
		}
		return cells;
	}

	static void draw(VertexConsumer out, float x, float y, float z, long cells, double time, double scale,
			float u0, float u1, float v0, float v1) {
		int face = z <= 0 ? 1 : -1;
		float du = (u1-u0)/3, dv = (v1-v0)/3;
		// Centre a current on the lit glass. The rolled edge catches a little more light.
		for (long bits = cells; bits != 0; bits &= bits - 1) {
			int i = Long.numberOfTrailingZeros(bits), a = i%7, b = i/7;
			float u = u0 + du*((a+1)%3), v = v1 - dv*((b+1)%3);
			quad(out, x+a, y+b, z, 1, face, colour(a,b), colour(a+1,b), colour(a+1,b+1), colour(a,b+1),
					u, u+du, v, v-dv);
		}
		if (scale < .45) return;
		// A few grains of pollen rise on the current. Keep even the corners inside unblocked cells.
		for (int i = 0; i < (scale < .8 ? 3 : 5); i++) {
			double phase = ((time + i*37) % 181)/181;
			double rise = Math.sin(phase*Math.PI);
			float a = (float)(3.5 + (.86 + rise*1.63)*Math.sin(i*2.4 + phase*4));
			float b = (float)(.16 + phase*6.68), r = (float)(.03 + .027*rise);
			if (!open(cells, a-r, b-r) || !open(cells, a+r, b-r)
					|| !open(cells, a-r, b+r) || !open(cells, a+r, b+r)) continue;
			int c = (int)(235*rise) << 24 | 0xffefd7;
			quad(out, x+a-r, y+b-r, z+face*.03f, 2*r, face, c,c,c,c, u0,u1,v1,v0);
		}
	}

	private static boolean open(long cells, float a, float b) {
		return (cells & (1L << ((int)b*7 + (int)a))) != 0;
	}

	private static int colour(int x, int y) {
		int rim = Math.min(16, (x-3)*(x-4) + (y-3)*(y-4));
		return (138+4*rim) << 24 | 0xff0000 | (86+5*rim) << 8 | (155+3*rim);
	}

	private static void quad(VertexConsumer out, float x, float y, float z, float side, int face,
			int bl, int br, int tr, int tl, float u0, float u1, float v0, float v1) {
		vertex(out, x, y, z, face, bl, u0, v0);
		if (face > 0) vertex(out, x+side, y, z, face, br, u1, v0);
		else vertex(out, x, y+side, z, face, tl, u0, v1);
		vertex(out, x+side, y+side, z, face, tr, u1, v1);
		if (face > 0) vertex(out, x, y+side, z, face, tl, u0, v1);
		else vertex(out, x+side, y, z, face, br, u1, v0);
	}

	private static void vertex(VertexConsumer out, float x, float y, float z, int face, int argb, float u, float v) {
		out.addVertex(x,y,z).setColor(argb).setUv(u,v).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(0,0,face);
	}
}
