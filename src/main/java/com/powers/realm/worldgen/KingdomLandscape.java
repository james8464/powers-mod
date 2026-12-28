package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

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
import static net.minecraft.world.level.block.Blocks.POPPY;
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
		var town = !hub && c.near(-240,-240,240,240) ? new int[256] : null;
		for (int x=c.minX; x<c.minX+16; x++) for (int z=c.minZ; z<c.minZ+16; z++) {
			int r = Math.max(Math.abs(x),Math.abs(z));
			int cross = Math.min(Math.abs(x),Math.abs(z));
			int seed = hash(x+cx,z+cz);
			if (r <= (hub ? 81 : 240)) {
				Block turf = hub ? GRASS_BLOCK : streetGround(c,x,z,seed);
				int height = hub ? 0 : terrace(c.index,x,z);
				if (town != null) town[index(x,z)] = height;
				column(c,x,z,height,turf);
			} else if (!hub && c.index==4 && bay(x,z)>0) {
				int y=-3-(int)Math.min(10,bay(x,z));
				column(c,x,z,y,y< -9?GRAVEL:Blocks.SANDSTONE);
				c.box(x,y+1,z,x,-2,z,WATER);
			} else if (!hub && r <= 276) {
				double bank = noise(x+cx,z+cz,18)*3.4+noise(x,z,6);
				int y = r < 245+bank || r>=271+bank ? 0 : -4-(int)Math.min(6,Math.abs(4*bank));
				column(c,x,z,y,y < 0 ? GRAVEL : c.base);
				if (y < 0) c.box(x,y+1,z,x,-2,z,WATER);
			} else {
				double hills = ridgeHeight(cx,cz,hub,x,z);
				double blend = Math.clamp((r-408)/58.0,0,1);
				int y = (int)Math.round(hills*(1-blend) + (blend == 0 ? 0 : blend*(land.height(cx+x,cz+z)-FLOOR)));
				Block cap = !hub && c.index==4 && y<=2 && bay(x,z)>-12 ? (seed%12==0 ? GRAVEL : Blocks.SANDSTONE) : y > 46 ? (c.index == 4 || y>72 ? SNOW_BLOCK : STONE) : GRASS_BLOCK;
				if (!hub && cross <= 5 && r <= 398) cap = cross == 5 ? c.base : GRAVEL;
				column(c,x,z,y,cap);
				if (cross > 12 && r < 407 && cap == GRASS_BLOCK && seed%13==1)
					c.put(x,y+1,z,seed%29<3 ? POPPY : SHORT_GRASS);
			}
		}
		if (hub) PrismCourt.paint(c.finished());
		else if (town != null) {
			boolean[] used=new boolean[256];
			var streets = new KingdomCanvas(c.index,c.minX,c.minZ,(x,y,z,state) -> {
				int cell=index(x,z);
				if (y>=0 && y<=3) used[cell]=true;
				land.state(cx+x, FLOOR+y+town[cell], cz+z, state);
			});
			KingdomStreets.paint(streets.finished());
			verges(c,town,used,cx,cz);
			CrownLandmarks.paint(c.finished());
			PrismCourt.gate(c,0,ColourKingdom.RETURN_Z,0,1,c.accent,c.glass);
			KingdomGardens.plant(c);
		}
		if (!hub) for (int side=0;side<4;side++) {
			var road=new KingdomLot(c,0,0,side);
			if (road.near(-11,241,11,276)) bridge(road);
		}
		woodland(c,hub,cx,cz);
		Coastlines.town(c,hub);
		if (hub) SkyFerry.paint(c);
		else if (c.index==4) Tidefleet.paint(c);
	}

	// Only untouched turf takes ground cover. Doorsteps, canal banks and all paved cells stay bare.
	private static void verges(KingdomCanvas c,int[] town,boolean[] used,int cx,int cz) {
		for (int x=c.minX;x<c.minX+16;x++) for (int z=c.minZ;z<c.minZ+16;z++) {
			int d=Math.min(Math.abs(x),Math.abs(z)), r=Math.max(Math.abs(x),Math.abs(z));
			int cell=index(x,z);
			if (used[cell] || d<24 || r<87 || r>=217) continue;
			int seed=hash(x+cx,z+cz);
			double density=noise(x+cx,z+cz,6)+noise(x,z,14)*.6;
			if (density<-.15 || seed%8>2+density*3) continue;
			Block turf=streetGround(c,x,z,seed);
			if (turf!=GRASS_BLOCK && turf!=MOSS_BLOCK && turf!=DIRT) continue;
			int y=town[cell]+1;
			if (density>.64 && seed%3!=1) {
				Block leaves=c.index==5 ? Blocks.SPRUCE_LEAVES :
						c.index==6 && seed%4==0 ? CHERRY_LEAVES : Blocks.AZALEA_LEAVES;
				c.box(x,y,z,x,y+(density>.9 && seed%2==0 ? 1 : 0),z,leaves);
			} else c.put(x,y,z,seed%7==1 ? KingdomGardens.flower(c.index) :
					seed%5==1 ? Blocks.FERN : SHORT_GRASS);
		}
	}

	private static int index(int x, int z) {
		return (x & 15) * 16 + (z & 15);
	}

	// Each pair of houses sits on a level shelf. Change grade only in the gaps between lots.
	static int terrace(int colour, int x, int z) {
		int a=Math.abs(x), b=Math.abs(z), d=Math.min(a,b), r=Math.max(a,b);
		if (d<=24 || r<=86 || r>=217) return 0;
		int seed = hash(x < 0 ? -17 : 13, (z < 0 ? -19 : 29) + colour);
		int first = seed%3;
		int ridge = 3 + (seed/8)%5;
		int elevation = Math.min(first + Math.max(0,d-87), ridge);
		int edge = Math.min(Math.min(d-24,(r-86)/2),217-r);
		return (colour==4 || seed%7==0 ? -1 : 1) * Math.min(edge,elevation);
	}

	private static double bay(int x,int z) {
		if (x<0 || x>264 || z<195 || z>461) return -64;
		if (x>=48 && x<=156 && z>=288 && z<=320) return 10;
		double lip=16*noise(x,z,29)+5*noise(x,z,9);
		return Math.min(Math.min(z-244,405-z),Math.min(x-31,192-x)-lip*.79);
	}

	private static double ridgeHeight(int cx,int cz,boolean hub,int x,int z) {
		int r = Math.max(Math.abs(x),Math.abs(z)), cross = Math.min(Math.abs(x),Math.abs(z));
		double n = noise(cx+x,cz+z,38);
		double rise = Math.clamp((r-(hub?81:276))/(hub?24.0:43.0),0,1);
		if (!hub) rise *= Math.clamp((cross-8)/27.0,0,1);
		double ridge = hub ? Math.max(0,1 - Math.abs(Math.hypot(x,z)-125-n*17)/61)
				: Math.max(0,1-Math.abs(r-351-n*20)/72);
		double flank = noise(cx+x,cz+z,109);
		double shelf = noise(cx+x,cz+z,19);
		double crag = Math.max(0, .48+flank+.30*shelf);
		double rock = (12 + n*14 + shelf*6 + noise(cx+x,cz+z,6)*2 + ridge*(19+crag*55))*rise;
		// Ease the hills down to the waterline. Use the same grade for trees and ground.
		if (!hub && cx==ColourKingdom.BLUE.x() && cz==ColourKingdom.BLUE.z()) {
			double coast=Math.clamp(-bay(x,z)/47.0,0,1);
			rock*=coast*coast*(3-2*coast);
		}
		return Math.max(0,rock + Math.sin(rock*.76)*Math.min(1.65,crag*1.9));
	}

	private static Block streetGround(KingdomCanvas c,int x,int z,int seed) {
		double weather = noise(x,z,11) + noise(x,z,4)*.32;
		if (weather > -.32) return c.index == 3 && weather>.48 ? MOSS_BLOCK : GRASS_BLOCK;
		return switch (c.index) {
			case 1 -> seed%7 == 0 ? DIRT : Blocks.COARSE_DIRT;
			case 2 -> weather < -.66 ? Blocks.SANDSTONE : Blocks.DIRT;
			case 3,6 -> MOSS_BLOCK;
			case 4 -> seed%4==0 ? GRAVEL : Blocks.SAND;
			case 5 -> weather < -.67 ? Blocks.ANDESITE : GRASS_BLOCK;
			default -> seed%8==0 ? Blocks.MOSSY_COBBLESTONE : MOSS_BLOCK;
		};
	}

	private static void column(KingdomCanvas c, int x, int z, int y, Block cap) {
		c.put(x,-29,z,BEDROCK);
		c.box(x,-28,z,x,y-4,z,STONE);
		c.box(x,y-3,z,x,y-1,z,cap == GRASS_BLOCK ? DIRT : c.base);
		c.put(x,y,z,cap);
	}

	/** Two arches carry the carts across the moat. The central pier divides the current
	 * and projects beyond the parapets to form a pair of lamp bays. */
	private static void bridge(KingdomLot p) {
		var c=p.c;
		Block stone=KingdomRamparts.stone(p);
		boolean timber=c.index==3 || c.index==4 || c.index==6;
		Block paving=timber ? Blocks.SPRUCE_PLANKS : c.index==1 || c.index==2 ?
				Blocks.SMOOTH_SANDSTONE : c.index==5 ? Blocks.POLISHED_TUFF : Blocks.ANDESITE;
		for (int z=241;z<=276;z++) {
			if (!p.near(-11,z-1,11,z+1)) continue;
			int mid=Math.abs(258-z), span=Math.min(mid,Math.abs(mid-14));
			int arch=span==0 ? 10 : span==1 ? 8 : span==2 ? 5 : span==3 ? 3 : span<6 ? 2 : 1;
			int width=mid<=1 ? 10 : mid<=2 ? 9 : mid==3 ? 8 : 7;
			p.box(-7,-arch,z,7,-1,z,stone);
			p.box(-6,0,z,6,0,z,paving);
			for (int s:CrownLandmarks.SIDES) {
				p.put(5*s,0,z,timber ? Blocks.DARK_OAK_PLANKS : stone);
				p.put(6*s,0,z,c.base);
				p.box(7*s,-arch,z,7*s,0,z,c.base);
				p.put(7*s,-arch,z,stone);
				if (width>7) {
					p.box(8*s,mid<=1 ? -10 : -arch,z,s*width,0,z,c.base);
					p.put(s*width,0,z,stone);
				}
				int x=width*s;
				if (span==0) {
					p.box(x,1,z,x,2,z,Blocks.CHISELED_TUFF_BRICKS);
					p.box(x,3,z,x,mid==0 ? 7 : 5,z,Blocks.DARK_OAK_FENCE);
					int head=mid==0 ? 8 : 6;
					p.put(x,head,z,c.lamp);
					for (int i=0;i<4;i++) p.at(x,z,i).shutter(0,head,1,Blocks.OAK_TRAPDOOR);
					p.put(x,head+1,z,timber ? Blocks.DARK_OAK_SLAB : Blocks.DEEPSLATE_TILE_SLAB);
				} else if (span==1 || width!=7 || mid==4 || span>=6) {
					p.put(x,1,z,stone);
					p.put(x,2,z,Blocks.POLISHED_TUFF_SLAB);
					if (mid>=2 && mid<=4) p.put(x+s,1,z,stone);
				} else p.at(x,z,1).across(0,1,0,Blocks.IRON_BARS);
			}
		}
	}

	// Tree centres are on a world-stable grid. Every owning chunk paints its own part of the crown.
	private static void woodland(KingdomCanvas c,boolean hub,int cx,int cz) {
		for (int i=Math.floorDiv(c.minX-12,12);i*12<c.minX+21;i++) {
			for (int j=Math.floorDiv(c.minZ-12,12);j*12<c.minZ+21;j++) {
				int seed = hash(i,j);
				int x = i*12+seed%7, z = j*12+(seed/11)%7;
				int r = Math.max(Math.abs(x),Math.abs(z));
				if (!c.near(x-4,z-4,x+4,z+4) || Math.min(Math.abs(x),Math.abs(z)) < 17
						|| r < (hub ? 86 : 281) || r > (hub ? 168 : 395) || seed%7==0) continue;
				if (!hub && c.index==4 && bay(x,z)>-6 && z>244) continue;
				int ground = (int)Math.round(ridgeHeight(cx,cz,hub,x,z));
				if (ground >= 46) continue;
				boolean blossom = !hub && c.index == 6 || seed%9==0;
				Block leaf = blossom ? CHERRY_LEAVES : seed%2==0 ? BIRCH_LEAVES : OAK_LEAVES;
				// Root reaches through the raised banks outside the moat.
				int h = ground + 6 + seed%7;
				for (int n=-3;n<=2;n++) {
					int width = n==2 ? 1 : n>0 || n==-3 ? 2 : 3;
					c.box(x-width,h+n,z-width+1,x+width,h+n,z+width-1,leaf);
					c.box(x-width+1,h+n,z-width,x+width-1,h+n,z+width,leaf);
				}
				c.box(x,ground+1,z,x,h,z,blossom ? CHERRY_LOG : OAK_LOG);
			}
		}
	}
}
