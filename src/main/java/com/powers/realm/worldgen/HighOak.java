package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ScaffoldingBlock;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.SlabType;


import static net.minecraft.world.level.block.Blocks.AZALEA_LEAVES;
import static net.minecraft.world.level.block.Blocks.CHISELED_COPPER;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_LEAVES;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.FLOWERING_AZALEA_LEAVES;
import static net.minecraft.world.level.block.Blocks.MANGROVE_SLAB;
import static net.minecraft.world.level.block.Blocks.MOSS_BLOCK;
import static net.minecraft.world.level.block.Blocks.MOSS_CARPET;
import static net.minecraft.world.level.block.Blocks.OAK_LEAVES;
import static net.minecraft.world.level.block.Blocks.OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.SHROOMLIGHT;
import static net.minecraft.world.level.block.Blocks.SPRUCE_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_SPRUCE_WOOD;

/** The living trunk carries the court and both routes into the crown. */
final class HighOak {
	private HighOak() {}
	private static final int[] SIDES={-1,1};
	private static final Block BARK=DARK_OAK_WOOD, FIR=STRIPPED_SPRUCE_WOOD;
	private static final Block STUD=CHISELED_COPPER.waxed().weathered();
	static void grow(KingdomLot p) {
		crown(p);
		trunk(p.c);
		bark(p);
	}

	// Each digit is the depth of a spray, from the thin tips to the heavy fork.
	// The break along one edge lets the underside catch the light.
	private static final String[] FAN={
			"....12...1...",
			"...12321231..",
			".21334444321.",
			"124556665412.",
			"2334677764211",
			".23466776532.",
			"..24566644321",
			"121334543321.",
			".1122332..1..",
			"...1..21.....",
			".......1....."
	};
	private static final String[] SPRAY={
			"....21...",
			"..123311.",
			".12345321",
			"234455421",
			"12334421.",
			"..121321.",
			".....11.."
	};

	private static void foliage(KingdomLot p,int y,String[] leaf,Block top) {
		int w=leaf[0].length()/2,h=leaf.length/2;
		if (!p.near(-w,-h,w,h)) return;
		for (int z=-h;z<=h;z++) for (int x=-w;x<=w;x++) {
			int n=leaf[z+h].charAt(x+w)-'0';
			if (n<1) continue;
			int peak=y+n/2+(x>1 && z<0?1:0);
			p.box(x,peak-n+1,z,x,peak,z,top);
			if (n>=4) p.put(x,peak-n+1,z,DARK_OAK_LEAVES);
		}
	}

	private static void crown(KingdomLot p) {
		// A wind-swept crown in three stories. Short low branches frame the
		// walk in from the east, with a gap over the ridge of the bridge.
		foliage(p.at(-3,1,0),73,FAN,OAK_LEAVES);
		foliage(p.at(4,-3,3),71,FAN,AZALEA_LEAVES);
		foliage(p.at(-10,-5,2),69,FAN,OAK_LEAVES);
		foliage(p.at(-12,6,1),65,FAN,DARK_OAK_LEAVES);
		foliage(p.at(4,7,2),67,FAN,OAK_LEAVES);
		foliage(p.at(11,7,0),64,SPRAY,AZALEA_LEAVES);
		foliage(p.at(-3,11,3),63,FAN,OAK_LEAVES);
		foliage(p.at(6,-12,0),63,FAN,DARK_OAK_LEAVES);
		foliage(p.at(-5,-15,1),61,FAN,OAK_LEAVES);
		foliage(p.at(-14,-13,0),58,FAN,AZALEA_LEAVES);
		foliage(p.at(-14,-2,1),57,FAN,OAK_LEAVES);
		foliage(p.at(12,-6,3),58,FAN,OAK_LEAVES);
		foliage(p.at(13,11,0),57,FAN,OAK_LEAVES);
		foliage(p.at(12,17,2),54,SPRAY,AZALEA_LEAVES);
		foliage(p.at(-8,14,2),55,FAN,AZALEA_LEAVES);
		foliage(p.at(-12,19,1),52,SPRAY,OAK_LEAVES);
		foliage(p.at(15,-13,1),45,SPRAY,AZALEA_LEAVES);
		foliage(p.at(-17,6,2),41,SPRAY,OAK_LEAVES);
		foliage(p.at(-12,-15,3),34,SPRAY,OAK_LEAVES);
		foliage(p.at(12,9,3),32,SPRAY,AZALEA_LEAVES);
		var c=p.c;
		limb(c,-3,54,1,4, -2,61,2,4, -4,67,2,3, -3,72,1,1);
		limb(c,-3,65,1,2, 2,68,-1,2, 4,71,-3,1);
		limb(c,-3,64,2,2, -7,65,-1,2, -10,69,-5,1);
		limb(c,-3,62,2,2, -9,63,4,1, -12,65,6,1);
		limb(c,-2,61,2,2, 3,64,5,2, 5,67,7,1);
		limb(c,3,64,5,1, 7,63,7,1, 11,64,7,1);
		limb(c,-3,59,2,2, -4,60,8,2, -3,63,11,1);
		limb(c,-3,57,1,3, 2,58,-5,3, 3,59,-9,2, 6,63,-12,1);
		limb(c,-2,58,-1,3, -6,57,-8,2, -7,59,-13,2, -5,61,-15,1);
		limb(c,-7,58,-12,2, -11,57,-14,1, -14,58,-13,1);
		limb(c,-8,44,-7,3, -12,51,-5,2, -14,57,-2,1);
		limb(c,6,39,-7,3, 9,48,-8,2, 9,55,-6,2, 12,58,-6,1);
		limb(c,6,38,5,3, 9,46,8,2, 11,50,9,2, 13,57,11,1);
		limb(c,11,50,9,1, 12,51,14,1, 12,54,17,1);
		limb(c,-5,39,5,3, -7,45,9,2, -7,51,11,2, -8,55,14,1);
		limb(c,-7,49,11,2, -10,49,16,1, -12,52,19,1);
		limb(c,7,36,-5,2, 13,40,-9,2, 15,45,-13,1);
		limb(c,-7,32,0,3, -12,37,4,2, -17,41,6,1);
		limb(c,-6,27,-7,3, -9,30,-12,2, -12,34,-15,1);
		limb(c,6,24,3,2, 10,28,4,2, 12,32,9,1);
		// A few tails hang below the drip line.
		for (int[] t:new int[][]{{14,58,-5,8},{15,57,11,6},{-10,55,14,8},{-15,57,-3,5},
				{12,32,10,6},{15,45,-13,8},{-17,41,5,6}}) {
			c.box(t[0],t[1]-t[3],t[2],t[0],t[1],t[2],AZALEA_LEAVES);
			c.put(t[0],t[1]-t[3],t[2],FLOWERING_AZALEA_LEAVES);
		}
	}

	// Taper a limb through control points (x,y,z,r). Clip each section before
	// writing so a distant crown never walks the volume of the central bole.
	private static void limb(KingdomCanvas c,int... knots) {
		for (int i=4;i<knots.length;i+=4) {
			int x=knots[i-4],y=knots[i-3],z=knots[i-2],r=knots[i-1];
			int dx=knots[i]-x,dy=knots[i+1]-y,dz=knots[i+2]-z;
			int steps=Math.max(Math.abs(dx),Math.max(Math.abs(dy),Math.abs(dz)));
			for (int j=i==4?0:1;j<=steps;j++) {
				float t=(float)j/steps;
				int a=x+Math.round(dx*t),b=y+Math.round(dy*t),d=z+Math.round(dz*t);
				int s=r+Math.round((knots[i+3]-r)*t);
				if (!c.near(a-s,d-s,a+s,d+s)) continue;
				for (int u=-s;u<=s;u++) for (int v=-s;v<=s;v++) {
					int h=s*s-u*u-v*v;
					if (h<0) continue;
					int half=(int)Math.sqrt(h);
					c.box(a+u,Math.max(16,b-half),d+v,a+u,b+half,d+v,s==1?OAK_WOOD:BARK);
				}
			}
		}
	}

	private static void trunk(KingdomCanvas c) {
		// Fluted heartwood pinches at mid-height then flares into the eaves.
		for (int x=Math.max(c.minX,-12);x<=Math.min(c.minX+15,12);x++)
			for (int z=Math.max(c.minZ,-14);z<=Math.min(c.minZ+15,10);z++) {
				double d=Math.hypot(x,(z+2)*.92);
				if (d>12) continue;
				if (d<=9) c.box(x,16,z,x,43,z,BARK);
				else {
					c.box(x,16,z,x,16+(int)((12-d)*3),z,BARK);
					if (d<11) c.box(x,43,z,x,43-(int)((11-d)*4),z,BARK);
				}
			}
		limb(c,-5,40,-5,4, -8,26,-7,2, -9,19,-12,2, -14,16,-15,1);
		limb(c,-8,25,-7,2, -12,19,-6,2, -15,16,-8,1);
		limb(c,-10,42,0,2, -8,32,1,2, -10,21,0,3, -15,16,4,1);
		limb(c,-5,38,5,3, -7,24,4,2, -7,19,8,2, -12,16,12,1);
		limb(c,-2,35,6,2, 0,20,8,2, -3,16,16,1);
		limb(c,7,41,5,3, 6,29,4,2, 6,21,7,3, 11,16,14,1);
		limb(c,8,32,0,2, 9,21,3,3, 14,18,5,2, 17,16,8,1);
		limb(c,8,40,-4,3, 7,27,-6,2, 10,21,-5,3, 17,16,-5,1);
		limb(c,5,38,-8,3, 5,22,-11,2, 10,16,-16,1);
		limb(c,-1,41,-11,2, 1,25,-11,1, -2,19,-13,2, -1,16,-16,1);
		for (int[] root:new int[][]{{-12,-11},{-14,1},{-10,11},{-2,14},{8,13},{15,7},{16,-6},{7,-14}}) {
			int x=root[0],z=root[1];
			c.put(x,16,z,MOSS_BLOCK);
			c.put(x,17,z,AZALEA_LEAVES);
			c.put(x,18,z,MOSS_CARPET);
		}
	}

	// Orange bracket fungi grow in shelves on two old cuts in the bark.
	// Their illuminated undersides are visible from the low road.
	private static void bark(KingdomLot p) {
		var east=p.at(9,0,3);
		east.box(-1,26,0,0,32,0,SPRUCE_WOOD);
		east.box(1,30,0,1,35,0,STRIPPED_DARK_OAK_WOOD);
		east.box(2,33,0,2,37,0,SPRUCE_WOOD);
		bracket(east.at(-1,0,0),27);
		bracket(east.at(2,0,0),33);
		east.box(0,27,2,0,29,2,AZALEA_LEAVES);
		east.put(0,30,2,MOSS_CARPET);
		east.box(1,36,1,2,37,1,OAK_LEAVES);
		east.put(2,35,1,FLOWERING_AZALEA_LEAVES);
		var south=p.at(0,7,0);
		south.box(-1,23,0,-1,35,0,SPRUCE_WOOD);
		south.box(0,30,0,0,38,0,STRIPPED_DARK_OAK_WOOD);
		south.box(1,35,0,1,39,0,SPRUCE_WOOD);
		bracket(south,31);
		bracket(south.at(-3,-1,0),26);
		south.box(-3,26,2,-2,27,2,AZALEA_LEAVES);
		south.box(-3,24,2,-3,25,2,FLOWERING_AZALEA_LEAVES);
		south.box(1,34,1,2,36,1,OAK_LEAVES);
		south.box(2,31,1,2,33,1,AZALEA_LEAVES);
	}

	private static void bracket(KingdomLot p,int y) {
		p.box(-1,y,1,1,y,1,MANGROVE_SLAB);
		p.put(0,y,1,SHROOMLIGHT);
		p.put(0,y,2,MANGROVE_SLAB);
	}

}
