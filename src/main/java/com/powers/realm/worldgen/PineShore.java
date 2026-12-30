package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.powers.realm.worldgen.PineRing.WATER;

/** Shoreline elevations above the tarn. A letter gives the same rise
 * as its place in the alphabet, starting at zero, with a moss cap. */
final class PineShore {
	private static final String[] SPIT={
			"..c1.",
			".4dc.",
			"fg4b1",
			"5h63a",
			"g7651",
			"g753.",
			"ee3c0",
			".c2b.",
			"..1.."
	};
	private static final String[] EAST={
			"............10...",
			"..........11cb..0",
			"........0ceecb11.",
			"........b3fe4c0..",
			".....0bc23356311.",
			"....1d3446hh74d21",
			"....1d3568i86e321",
			"....2124g88g442a.",
			"..10.0cc5fe3c21..",
			"....1be433dc1....",
			"...0bcd43c2....0.",
			".....1221..0.....",
			".0.01a..........."
	};
	private static final String[] COLLAR={
			"....1...",
			"..1332..",
			"0b3e4d21",
			".355fc2.",
			".1c4320.",
			"..2b0..."
	};
	private static final String[] DOGLEG={
			".b2...0.....",
			"b33c11..1...",
			"b3e4420.c21.",
			".d4553c23421",
			"..24544dd3c.",
			"....3c21211.",
			"....2...0..."
	};
	private static final String[] POINT={
			"..10.0......",
			"..c2211.....",
			"1cd4d3cc1...",
			"22de65e4321.",
			"..255e4543b.",
			"...4f644c11.",
			"...3e42d10..",
			"....2b1....."
	};
	private static final String[] SLIP={
			"....01320",
			"...b13451",
			".0b24ff41",
			".b2357fd.",
			".1346ig1.",
			"023554d..",
			"1c23e4c..",
			".20c33...",
			"..0.01..."
	};

	private PineShore() {}

	static void paint(KingdomCanvas c) {
		if (c.near(-64,7,-49,31)) range(c);
		if (c.near(-41,61,-27,79)) windfall(c);
		if (c.near(58,29,74,41)) easternFace(c);
		if (c.near(-19,31,-15,39)) headland(c);
		ledge(c,-51,39,COLLAR);
		ledge(c,-53,-7,DOGLEG);
		ledge(c,-24,80,POINT);
		ledge(c,37,8,SLIP);
		ledge(c,24,79,COLLAR);
		ledge(c,47,66,DOGLEG);
		ledge(c,55,51,POINT);
		ledge(c,-33,50,COLLAR);
		ledge(c,-48,58,SLIP);
		ledge(c,-67,-23,POINT);
		ledge(c,29,-12,DOGLEG);
		if (c.near(-52,-20,71,86)) shallows(c);
	}

	private static void ledge(KingdomCanvas c,int left,int north,String[] heights) {
		int first=Math.max(c.minZ-north,0),last=Math.min(c.minZ+15-north,heights.length-1);
		if (first>last || c.minX>left+heights[0].length()-1 || c.minX+15<left) return;
		for (int j=first;j<=last;j++) {
			String row=heights[j];
			for (int i=Math.max(c.minX-left,0);i<row.length() && left+i<=c.minX+15;i++) {
				char ch=row.charAt(i);
				if (ch=='.') continue;
				int x=left+i,z=north+j;
				if (PineRing.reserved(x,z)) continue;
				boolean moss=ch>='a';
				int h=WATER+ch-(moss?'a':'0'),floor=PineRing.ground(x,z);
				if (h<=floor) continue;
				for (int y=floor+1;y<=h;y++) {
					int seam=x+3*y-2*z;
					var stone=y<=WATER?Blocks.TUFF:y==h && moss?Blocks.MOSS_BLOCK:
							seam%13==0?Blocks.MOSSY_COBBLESTONE:
							Math.floorMod(seam,16)<7?Blocks.ANDESITE:Blocks.STONE;
					c.put(x,y,z,stone);
				}
				if (moss && h>WATER) c.put(x,h+1,z,(i+j)%5==0?Blocks.FERN:Blocks.MOSS_CARPET);
			}
		}
	}

	private static void headland(KingdomCanvas c) {
		ledge(c,-19,31,SPIT);
		c.stair(-15,77,35,Blocks.ANDESITE_STAIRS,Direction.WEST);
		c.stair(-16,79,36,Blocks.MOSSY_COBBLESTONE_STAIRS,Direction.WEST);
		c.put(-15,76,37,Blocks.MOSSY_COBBLESTONE_SLAB);
		c.put(-17,82,35,Blocks.MOSS_CARPET);
	}

	private static void easternFace(KingdomCanvas c) {
		ledge(c,58,29,EAST);
		c.stair(62,77,35,Blocks.MOSSY_COBBLESTONE_STAIRS,Direction.EAST);
		c.stair(61,76,39,Blocks.ANDESITE_STAIRS,Direction.EAST);
		c.put(64,79,35,Blocks.ANDESITE_SLAB);
		c.put(66,82,35,Blocks.MOSSY_COBBLESTONE_SLAB);
		// A thin root pries apart the tall slab.
		c.box(70,81,35,71,81,35,Blocks.SPRUCE_WOOD);
		c.box(71,80,35,71,80,36,Blocks.SPRUCE_WOOD);
		c.box(71,78,36,71,79,36,Blocks.SPRUCE_WOOD);
	}

	private static void windfall(KingdomCanvas c) {
		// The root plate caught on the bank. The low tip sits in the
		// water with just the pale ends of two broken branches showing.
		c.box(-37,77,75,-37,78,77,Blocks.SPRUCE_WOOD);
		c.put(-37,79,77,Blocks.SPRUCE_LOG);
		c.put(-38,78,76,Blocks.ROOTED_DIRT);
		c.put(-38,79,76,Blocks.MOSS_CARPET);
		c.put(-36,77,76,Blocks.SPRUCE_WOOD);
		c.put(-36,78,76,Blocks.MOSS_CARPET);
		var trunk=Blocks.SPRUCE_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS,Direction.Axis.Z);
		for (int z=71;z<=75;z++) c.state(-37,77,z,trunk);
		c.box(-37,76,71,-36,76,72,Blocks.SPRUCE_WOOD);
		for (int z=66;z<=71;z++) c.state(-36,76,z,trunk);
		c.box(-36,75,64,-36,75,66,Blocks.SPRUCE_WOOD);
		c.box(-35,75,65,-34,75,65,Blocks.SPRUCE_WOOD);
		c.put(-34,76,65,Blocks.SPRUCE_LOG);
		c.put(-37,76,68,Blocks.SPRUCE_WOOD);
		c.put(-37,77,68,Blocks.SPRUCE_LOG);
		c.put(-36,77,73,Blocks.SPRUCE_WOOD);
		c.put(-36,78,73,Blocks.MOSS_CARPET);
		c.put(-37,78,74,Blocks.MOSS_CARPET);
		c.put(-37,78,75,Blocks.MOSS_CARPET);
	}

	// A short practice lane on the west bank. The marker log lies
	// fourteen blocks from the target, level with the shingle.
	private static void range(KingdomCanvas c) {
		var p=new KingdomLot(c,-56,13,0);
		p.box(-1,78,-1,1,80,-1,Blocks.STRIPPED_SPRUCE_WOOD);
		p.box(0,78,0,0,80,0,Blocks.SPRUCE_WOOD);
		p.put(0,79,0,Blocks.TARGET);
		p.box(-1,80,0,1,80,0,Blocks.DARK_OAK_SLAB);
		for (int s:CrownLandmarks.SIDES) {
			p.stair(s,78,0,Blocks.SPRUCE_STAIRS,Direction.NORTH);
			p.shutter(s,79,0,Blocks.SPRUCE_TRAPDOOR);
		}
		p.put(-2,78,-1,Blocks.MOSSY_COBBLESTONE);
		p.put(-2,79,-1,Blocks.LANTERN);
		p.put(2,77,-1,Blocks.TUFF);
		p.put(2,78,-1,Blocks.SPRUCE_SLAB);
		for (int z=14;z<=28;z++) for (int x=-57;x<=-55;x++) {
			int y=PineRing.ground(x,z);
			c.put(x,y+1,z,Blocks.AIR);
			if (x== -56 && z!=17 && z!=24) c.put(x,y,z,z<18?Blocks.COARSE_DIRT:Blocks.GRAVEL);
		}
		for (int x=-56;x<=-55;x++) c.state(x,76,27,Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState()
				.setValue(BlockStateProperties.AXIS,Direction.Axis.X));
		c.put(-57,77,27,Blocks.SPRUCE_LOG);
		c.put(-58,78,27,Blocks.MOSSY_COBBLESTONE_SLAB);
	}

	private static void shallows(KingdomCanvas c) {
		reeds(c,-52,19,2);
		reeds(c,-52,20,3);
		reeds(c,-52,24,1);
		reeds(c,-52,25,2);
		reeds(c,-50,35,2);
		reeds(c,-34,45,3);
		reeds(c,-34,44,1);
		reeds(c,57,20,2);
		reeds(c,60,25,3);
		reeds(c,-26,78,1);
		reeds(c,-26,79,2);
		reeds(c,38,74,2);
		reeds(c,34,78,3);
		reeds(c,34,77,1);
		reeds(c,20,83,2);

		// Float leaves in the sheltered coves, away from open water.
		if (c.near(-51,12,-35,39)) {
			pool(c,-48,17,true);
			pool(c,-47,17,false);
			pool(c,-48,19,true);
			pool(c,-45,20,true);
			pool(c,-46,26,false);
			pool(c,-45,25,true);
			pool(c,-42,28,false);
			pool(c,-39,32,true);
			pool(c,-38,33,true);
			pool(c,-38,35,false);
			pool(c,-41,35,true);
		}
		if (c.near(32,16,59,31)) {
			pool(c,51,23,true);
			pool(c,54,22,true);
			pool(c,53,24,false);
			pool(c,55,26,true);
			pool(c,49,21,false);
			pool(c,42,20,true);
			pool(c,40,19,true);
			pool(c,39,17,false);
		}
		if (c.near(-42,47,-18,72)) {
			pool(c,-34,50,true);
			pool(c,-34,54,false);
			pool(c,-35,53,true);
			pool(c,-39,56,false);
			pool(c,-40,54,true);
			pool(c,-39,63,false);
			pool(c,-33,64,false);
			pool(c,-30,67,true);
			pool(c,-31,68,true);
			pool(c,-31,70,false);
		}
	}

	private static void reeds(KingdomCanvas c,int x,int z,int height) {
		if (!c.near(x,z,x,z) || PineRing.ground(x,z)!=WATER) return;
		c.put(x,WATER-1,z,Blocks.SANDSTONE);
		c.put(x,WATER,z,Blocks.SAND);
		c.box(x,WATER+1,z,x,WATER+height,z,Blocks.SUGAR_CANE);
	}

	private static void pool(KingdomCanvas c,int x,int z,boolean lily) {
		if (!c.near(x,z,x,z)) return;
		int bed=PineRing.ground(x,z);
		if (bed>=WATER) return;
		if (lily) c.put(x,WATER+1,z,Blocks.LILY_PAD);
		else c.put(x,bed+1,z,Blocks.SEAGRASS);
	}
}
