package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.world.level.block.Block;

import static com.powers.realm.worldgen.RealmLandscape.FLOOR;
import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;
import static net.minecraft.world.level.block.Blocks.BEDROCK;
import static net.minecraft.world.level.block.Blocks.BIRCH_LEAVES;
import static net.minecraft.world.level.block.Blocks.CHERRY_LEAVES;
import static net.minecraft.world.level.block.Blocks.CHERRY_LOG;
import static net.minecraft.world.level.block.Blocks.DIRT;
import static net.minecraft.world.level.block.Blocks.GRASS_BLOCK;
import static net.minecraft.world.level.block.Blocks.GRAVEL;
import static net.minecraft.world.level.block.Blocks.OAK_LEAVES;
import static net.minecraft.world.level.block.Blocks.MOSS_BLOCK;
import static net.minecraft.world.level.block.Blocks.OAK_LOG;
import static net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE;
import static net.minecraft.world.level.block.Blocks.POPPY;
import static net.minecraft.world.level.block.Blocks.PRISMARINE;
import static net.minecraft.world.level.block.Blocks.SHORT_GRASS;
import static net.minecraft.world.level.block.Blocks.SNOW_BLOCK;
import static net.minecraft.world.level.block.Blocks.STONE;
import static net.minecraft.world.level.block.Blocks.STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.WATER;

/** The outer Middleworld is continuous with the old atlas. No player-triggered construction jobs. */
final class KingdomLandscape {
	private static final int RADIUS = 472;
	private KingdomLandscape() {}

	static boolean paint(RealmLandscape land) {
		if (land.realm != RealmAtlas.BETWEEN || land.minZ > -1408) return false;
		if (contains(land, ColourKingdom.HUB_X, ColourKingdom.HUB_Z)) {
			draw(land, ColourKingdom.HUB_X, ColourKingdom.HUB_Z, null);
			return true;
		}
		for (var k : ColourKingdom.ALL) {
			if (contains(land, k.x(), k.z())) {
				draw(land, k.x(), k.z(), k);
				return true;
			}
		}
		return false;
	}

	private static boolean contains(RealmLandscape land, int x, int z) {
		// All centres are at the same offset inside their chunk.
		return land.minX >= x-RADIUS && land.minX < x+RADIUS && land.minZ >= z-RADIUS && land.minZ < z+RADIUS;
	}

	private static void draw(RealmLandscape land, int cx, int cz, ColourKingdom k) {
		var c = new KingdomCanvas(k == null ? 2 : k.ordinal(), land.minX-cx, land.minZ-cz,
				(x,y,z,state) -> land.state(cx+x, FLOOR+y, cz+z, state));
		boolean hub = k == null;
		for (int x=c.minX; x<c.minX+16; x++) for (int z=c.minZ; z<c.minZ+16; z++) {
			int r = Math.max(Math.abs(x),Math.abs(z));
			int cross = Math.min(Math.abs(x),Math.abs(z));
			int seed = hash(x+cx,z+cz);
			if (r <= (hub ? 81 : 240)) {
				Block turf = hub ? GRASS_BLOCK : streetGround(c,x,z,seed);
				column(c,x,z,0,turf);
			} else if (!hub && r <= 276) {
				int y = r < 245 || r >= 271 ? 0 : -7 - seed%3;
				column(c,x,z,y,y < 0 ? GRAVEL : c.base);
				if (y < 0) c.box(x,y+1,z,x,-2,z,WATER);
				if (cross <= 8) bridge(c,x,z,r,cross);
			} else {
				int inner = hub ? 81 : 276;
				double n = noise(cx+x,cz+z,38);
				double rise = Math.clamp((r-inner)/53.0,0,1) * Math.clamp((cross-8)/27.0,0,1);
				double ridge = hub ? Math.max(0,1 - Math.abs(Math.hypot(x,z)-151)/73)
						: Math.max(0,1-Math.abs(r-351-n*20)/72);
				double hills = 13 + n*16 + noise(cx+x,cz+z,10)*5 + ridge*(hub ? 48 : 33);
				double blend = Math.clamp((r-408)/58.0,0,1);
				int y = (int)Math.round(hills*rise*(1-blend) + (blend == 0 ? 0 : blend*(land.height(cx+x,cz+z)-FLOOR)));
				Block cap = y > 46 ? (hub || c.index == 4 ? SNOW_BLOCK : STONE) : GRASS_BLOCK;
				if (!hub && cross <= 5 && r <= 398) cap = cross == 5 ? c.base : GRAVEL;
				column(c,x,z,y,cap);
				if (cross > 12 && r < 407 && cap == GRASS_BLOCK && seed%13==1)
					c.put(x,y+1,z,seed%29<3 ? POPPY : SHORT_GRASS);
			}
		}
		if (hub) PrismCourt.paint(c);
		else if (c.near(-240,-240,240,240)) {
			KingdomStreets.paint(c);
			CrownLandmarks.paint(c);
			PrismCourt.gate(c,0,ColourKingdom.RETURN_Z,0,1,c.accent,c.glass);
		}
		woodland(c,hub);
	}

	// A strip of planting lies outside the built lots. Warm limestone, gardens and salt-stained
	// quays remain visible between the paved public streets instead of one continuous dark plaza.
	private static Block streetGround(KingdomCanvas c,int x,int z,int seed) {
		double weather = noise(x,z,11) + noise(x,z,4)*.32;
		if (Math.abs(x)>90 || Math.abs(z)>84) {
			if (weather > .42) return c.index == 3 || c.index == 6 ? MOSS_BLOCK : GRASS_BLOCK;
		}
		return switch (c.index) {
			case 0 -> weather < -.48 ? POLISHED_ANDESITE : seed%9 == 0 ? STONE_BRICKS : c.base;
			case 1 -> weather < -.25 ? net.minecraft.world.level.block.Blocks.PACKED_MUD
					: seed%7 == 0 ? DIRT : net.minecraft.world.level.block.Blocks.MUD_BRICKS;
			case 2 -> weather > .18 ? GRASS_BLOCK : seed%6 == 0 ? net.minecraft.world.level.block.Blocks.SANDSTONE
					: net.minecraft.world.level.block.Blocks.SMOOTH_SANDSTONE;
			case 3 -> weather > -.35 ? GRASS_BLOCK : MOSS_BLOCK;
			case 4 -> weather < -.45 ? POLISHED_ANDESITE : PRISMARINE;
			case 5 -> weather < -.32 ? POLISHED_ANDESITE : c.base;
			default -> weather < -.45 ? net.minecraft.world.level.block.Blocks.CALCITE : GRASS_BLOCK;
		};
	}

	private static void column(KingdomCanvas c, int x, int z, int y, Block cap) {
		c.put(x,-29,z,BEDROCK);
		c.box(x,-28,z,x,y-4,z,STONE);
		c.box(x,y-3,z,x,y-1,z,cap == GRASS_BLOCK ? DIRT : c.base);
		c.put(x,y,z,cap);
	}

	private static void bridge(KingdomCanvas c, int x, int z, int r, int cross) {
		int pier = Math.abs((r-244)%14 - 7);
		c.put(x,0,z,cross == 6 ? c.trim : cross < 6 ? STONE_BRICKS : c.wall);
		if (cross == 7) {
			c.box(x,Math.min(-1,2-pier*2),z,x,1,z,c.base);
			if (pier == 7) {
				c.box(x,2,z,x,5,z,c.wall);
				c.put(x,6,z,c.lamp);
				c.put(x,7,z,c.roof);
			}
		}
		if (cross <= 6 && pier > 5) c.box(x,-10,z,x,-1,z,c.base);
	}

	// Tree centres are on a world-stable grid. Every owning chunk paints its own part of the crown.
	private static void woodland(KingdomCanvas c,boolean hub) {
		for (int i=Math.floorDiv(c.minX-12,12);i*12<c.minX+21;i++) {
			for (int j=Math.floorDiv(c.minZ-12,12);j*12<c.minZ+21;j++) {
				int seed = hash(i,j);
				int x = i*12+seed%7, z = j*12+(seed/11)%7;
				int r = Math.max(Math.abs(x),Math.abs(z));
				if (!c.near(x-4,z-4,x+4,z+4) || Math.min(Math.abs(x),Math.abs(z)) < 17
						|| r < (hub ? 66 : 281) || r > (hub ? 76 : 296) || seed%4==0) continue;
				if (hub && Math.abs(Math.abs(x)-Math.abs(z))<=6) continue;
				boolean blossom = !hub && c.index == 6 || seed%9==0;
				Block leaf = blossom ? CHERRY_LEAVES : seed%2==0 ? BIRCH_LEAVES : OAK_LEAVES;
				// Root reaches through the raised banks outside the moat.
				int h = (hub ? 6 : 15)+seed%6;
				for (int n=-3;n<=2;n++) {
					int width = n==2 ? 1 : n>0 || n==-3 ? 2 : 3;
					c.box(x-width,h+n,z-width+1,x+width,h+n,z+width-1,leaf);
					c.box(x-width+1,h+n,z-width,x+width-1,h+n,z+width,leaf);
				}
				c.box(x,1,z,x,h,z,blossom ? CHERRY_LOG : OAK_LOG);
			}
		}
	}
}
