package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** At the front of the blank, the oak still has leaves on its downhill side. */
public final class LastScar {
	public static final BlockPos WOUND=LastMountain.CENTRE.offset(7,-5,72);
	private static final Block BLANK=Blocks.CONCRETE.white();
	private static final Block LIGHT=Blocks.PEARLESCENT_FROGLIGHT;
	private static final Block SKIN=Blocks.STAINED_GLASS.white();

	// Read from the temple towards the pass. Each column follows the existing
	// slope. The two long fingers meet at the broken tree, leaving turf between.
	// X marks the erased bank, + the luminous cuts and . the translucent fringe.
	private static final String[] FRONT={
			"                  .",
			"               . +X.",
			"             .. .XX+",
			"              +XXX. .",
			"          .  .XX+XX",
			"      .  ++XXX+XXXX.",
			"   *+XXXXXXXXXXXX+",
			"    .+X+XXXXXXX+X.  .",
			"       .  +XXXXX+XXX.",
			"          . .+XXXX+.",
			"           .XXXXXX.",
			"         .+XXX+XXX  .",
			"          XX+XX  +X+",
			"       . +XX.    .XX.",
			"        +X+   . .+X+",
			"       .XX+    +XXX",
			"        .X. .+XXXX.",
			"     .  +XXXXX+XX  .",
			"      .+XXXXXX+XX+",
			"       XX+XXX.  .XX",
			"      +X. .+XX   .",
			"    .+X.   .X+",
			"      .     +",
			"           ."
	};

	private LastScar() {}

	static void paint(KingdomCanvas c) {
		LastChain.paint(c);
		if (c.near(-20,77,-5,96)) ink(c);
		// The lower sheet spills below the old fault. Leave the walked stair intact.
		if (c.near(4,80,19,96)) spill(c);
		if (!c.near(4,65,24,98)) return;
		for (int z=Math.max(66,c.minZ);z<Math.min(66+FRONT.length,c.minZ+16);z++) {
			var row=FRONT[z-66];
			for (int x=Math.max(4,c.minX);x<Math.min(4+row.length(),c.minX+16);x++) {
				char mark=row.charAt(x-4);
				if (mark==' ') continue;
				int y=LastMountain.approach(x,z);
				c.put(x,y+1,z,Blocks.AIR);
				if (mark=='.') {
					c.put(x,y-1,z,LIGHT);
					c.put(x,y,z,SKIN);
				} else {
					c.box(x,y-3,z,x,y-1,z,BLANK);
					c.put(x,y,z,mark=='*'?Blocks.CALCITE:mark=='+'?LIGHT:BLANK);
				}
			}
		}
		// Keep the west bank clear for the first strike.
		c.box(4,-4,72,7,-3,72,Blocks.AIR);
		birch(c,12,68,7);
		oak(c,18,70,9,1);
		stump(c);
		oak(c,10,83,7,-1);
		birch(c,14,91,9);
		oak(c,8,94,6,1);
		scrub(c,8,69);
		scrub(c,10,87);
	}

	// Read down the valley. The core lights the faces of the steps as well
	// as the turf. Keep an island of grass beneath the last standing birch.
	private static final String[] SPILL={
			"       +XX+",
			"     +XXXXXX",
			"   .+XXXXXXX+  .",
			"  +XXXX+XXXXX+",
			"  +XXXXXXXXXXXX",
			"   XXXXXXXXXXXX+",
			"  +XXXXXXXXXXX+",
			"  XXXXXXXXXX+",
			" +XXXXXXXXXX",
			" +XXXXXXX+  .",
			"   +XXXXX  .",
			"    +XXX+",
			"  .  +XXX+",
			"     +XXXXX+",
			"      +XX+  .",
			"       +X",
			"        ."
	};

	private static void spill(KingdomCanvas c) {
		for (int i=0;i<SPILL.length;i++) {
			int z=80+i;
			if (z<c.minZ || z>=c.minZ+16) continue;
			for (int j=0;j<SPILL[i].length();j++) {
				int x=j+4;
				char cut=SPILL[i].charAt(j);
				if (cut==' ' || x<c.minX || x>=c.minX+16) continue;
				int y=LastMountain.approach(x,z);
				c.box(x,y-3,z,x,y-1,z,LIGHT);
				c.put(x,y,z,cut=='.'?SKIN:cut=='+'?BLANK:LIGHT);
				c.put(x,y+1,z,Blocks.AIR);
			}
		}
	}

	// A high, split crown and two lower lobes. Read west to east,
	// with the highest facets all on a common datum above the hollow.
	private static final String[] CROWN={
			"  4565",
			" 346766",
			" 4678875  3",
			" 56789863",
			"45678875332",
			"4566764354",
			" 3455444663",
			"   44435642",
			"      334",
			"        3",
			"",
			" 4   4",
			"   4553",
			"  457763 2",
			"   566543",
			"  445432",
			"   33  23",
			"    4",
			"       2",
			"   3"
	};

	private static void ink(KingdomCanvas c) {
		for (int z=Math.max(77,c.minZ);z<Math.min(77+CROWN.length,c.minZ+16);z++) {
			var row=CROWN[z-77];
			for (int x=Math.max(-20,c.minX);x<Math.min(-20+row.length(),c.minX+16);x++) {
				char facet=row.charAt(x+20);
				if (facet==' ') continue;
				int ground=LastMountain.approach(x,z);
				int cap=Math.max(ground+1,facet-'0'-7);
				c.box(x,ground,z,x,cap-1,z,Blocks.OBSIDIAN);
				c.put(x,cap,z,facet=='3'||facet=='6'?Blocks.CRYING_OBSIDIAN:Blocks.OBSIDIAN);
			}
		}
		// Smaller blisters break away from the bank towards the road.
		blister(c,-8,86,3);
		blister(c,-9,92,2);
		blister(c,-6,90,1);
		// Two seams inside the broken edges.
		c.put(-14,-3,80,Blocks.CRYING_OBSIDIAN);
		c.put(-13,-3,80,Blocks.STAINED_GLASS.purple());
		c.put(-13,-4,81,Blocks.STAINED_GLASS.purple());
		c.put(-12,-4,83,Blocks.CRYING_OBSIDIAN);
		c.put(-12,-3,83,Blocks.STAINED_GLASS.purple());
		c.put(-14,-5,90,Blocks.CRYING_OBSIDIAN);
		c.put(-14,-4,90,Blocks.STAINED_GLASS.purple());
		c.put(-13,-7,91,Blocks.STAINED_GLASS.purple());
	}

	private static void blister(KingdomCanvas c,int x,int z,int r) {
		int base=LastMountain.approach(x,z);
		for (int u=-r;u<=r;u++) for (int v=-r;v<=r;v++) {
			int q=r*r-u*u-v*v;
			if (q<0) continue;
			int y=LastMountain.approach(x+u,z+v);
			int h=Math.max(y+1,base+1+(int)Math.sqrt(q));
			c.box(x+u,y,z+v,x+u,h-1,z+v,Blocks.OBSIDIAN);
			c.put(x+u,h,z+v,u==1 && v<=0?Blocks.CRYING_OBSIDIAN:Blocks.OBSIDIAN);
		}
	}

	private static void birch(KingdomCanvas c,int x,int z,int height) {
		int ground=LastMountain.approach(x,z),h=ground+height;
		c.box(x-2,h-2,z-1,x+2,h-1,z+1,Blocks.BIRCH_LEAVES);
		c.box(x-1,h-2,z-2,x+1,h-1,z+2,Blocks.BIRCH_LEAVES);
		c.box(x-1,h,z-1,x+1,h,z+1,Blocks.BIRCH_LEAVES);
		c.box(x,h+1,z-1,x,h+1,z+1,Blocks.BIRCH_LEAVES);
		c.box(x-1,h+1,z,x+1,h+1,z,Blocks.BIRCH_LEAVES);
		c.put(x-2,h-3,z+1,Blocks.BIRCH_LEAVES);
		c.put(x+1,h-2,z+2,Blocks.AIR);
		c.box(x,ground+1,z,x,h-1,z,Blocks.BIRCH_LOG);
	}

	private static void oak(KingdomCanvas c,int x,int z,int height,int lean) {
		int ground=LastMountain.approach(x,z),h=ground+height;
		int b=x+lean;
		c.box(b-2,h-1,z-1,b+2,h+1,z+1,Blocks.OAK_LEAVES);
		c.box(b-1,h-1,z-2,b+1,h,z+2,Blocks.OAK_LEAVES);
		c.box(b-1,h+2,z-1,b+1,h+2,z,Blocks.OAK_LEAVES);
		c.box(x-1,h-2,z+1,x+1,h-1,z+3,Blocks.OAK_LEAVES);
		c.box(x-2*lean,h-3,z-1,x,h-2,z+1,Blocks.OAK_LEAVES);
		c.put(x-2*lean,h-4,z,Blocks.OAK_LEAVES);
		c.put(x,h-3,z+2,Blocks.OAK_LEAVES);
		c.box(x,ground+1,z,x,h-2,z,Blocks.OAK_LOG);
		c.box(b,h-2,z,b,h,z,Blocks.OAK_WOOD);
		c.box(x,h-2,z+1,x,h-2,z+2,Blocks.OAK_WOOD);
	}

	private static void stump(KingdomCanvas c) {
		int y=LastMountain.approach(14,78);
		c.box(14,y+1,78,14,y+2,78,BLANK);
		c.put(14,y+3,78,LIGHT);
		c.box(14,y+4,78,14,y+5,78,Blocks.STRIPPED_OAK_LOG);
		c.box(12,y+5,78,13,y+5,78,Blocks.OAK_WOOD);
		c.box(11,y+5,77,12,y+6,79,Blocks.OAK_LEAVES);
		c.put(11,y+4,78,Blocks.OAK_LEAVES);
		c.box(13,y+6,77,13,y+6,79,SKIN);
		c.put(14,y+6,78,BLANK);
		c.put(13,y+7,78,SKIN);
	}

	private static void scrub(KingdomCanvas c,int x,int z) {
		int y=LastMountain.approach(x,z);
		c.put(x-1,LastMountain.approach(x-1,z)+1,z,Blocks.OAK_LEAVES);
		c.put(x,y+1,z,Blocks.FLOWERING_AZALEA_LEAVES);
		c.put(x,y+2,z,Blocks.OAK_LEAVES);
		int edge=LastMountain.approach(x+1,z);
		c.put(x+1,edge+1,z,BLANK);
		c.put(x+1,edge+2,z,SKIN);
	}
}
