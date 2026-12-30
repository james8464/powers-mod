package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The White road. Its compass still points to the little platform left in mid-air. */
final class BrokenCauseway {
	private BrokenCauseway() {}
	private static final Block EDGE=Blocks.POLISHED_ANDESITE, INK=Blocks.POLISHED_BLACKSTONE;
	private static final Block BRASS=Blocks.CUT_COPPER.waxed().exposed(), PATINA=Blocks.CUT_COPPER.waxed().weathered();
	private static final Block BOSS=Blocks.CHISELED_COPPER.waxed().exposed(), PALE=Blocks.POLISHED_DIORITE;
	private static final Block RIB=Blocks.TUFF_BRICKS, CHIP=Blocks.CRACKED_STONE_BRICKS, SOOT=Blocks.COBBLED_DEEPSLATE;
	private static final Block CUT=Blocks.STRIPPED_SPRUCE_WOOD, LOG=Blocks.DARK_OAK_WOOD;
	private static final int[] WEST={7,8,8,9,9,11,12,14,14,16,17,16,13,11,8,7,7,6,6,5,4,3,2,2};
	private static final int[] EAST={8,8,9,9,9,10,12,13,14,15,15,14,13,13,13,11,9,7,7,6,6,6,4,4};

	static void paint(KingdomCanvas c) {
		if (c.near(-17,50,15,75)) {
			run(c);
			lights(c);
			breakwater(c);
		}
		if (c.near(-30,-42,-17,-30)) pier(c,-24,-36,-18);
		if (c.near(13,-47,26,-34)) pier(c,19,-41,-7);
		if (c.near(-11,-68,-3,-58)) crane(c);
	}

	private static void run(KingdomCanvas c) {
		for (int d=0;d<WEST.length;d++) {
			int z=75-d;
			for (int x=Math.max(-WEST[d],c.minX);x<=Math.min(EAST[d],c.minX+15);x++) {
				if (z<c.minZ || z>c.minZ+15) continue;
				int b=Math.abs(x),r=Math.min(x+WEST[d],EAST[d]-x);
				int length=2+Math.max(0,7-Math.abs(z-61))-b/2;
				boolean joist=b==4 || x==1 && z<=58;
				if (length>1) {
					c.box(x,-length,z,x,-1,z,joist?SOOT:r==0?RIB:Blocks.TUFF);
					c.put(x,-length,z,joist?LOG:SOOT);
				} else c.put(x,-1,z,LOG);
				if (z==54 || z==59) c.put(x,-2,z,r==0?PATINA:CUT);
				Block slab=FallenApron.paver(x,z);
				if (b==3 && (z>69 || z<62)) slab=x>0 && d>14?PATINA:BRASS;
				if (b==4) slab=z>=58?EDGE:LOG;
				if (b==5 && z>61) slab=RIB;
				if (r==0 && z<63) slab=LOG;
				if (z<=54) slab=joist?CUT:LOG;
				// Two nested diamonds, cut across by one diagonal slip.
				int axis=Math.abs(z-66);
				int cut=2*x+z-63;
				if (b+axis<=6 && b<=4) {
					slab=switch(b+axis) {
						case 0 -> BOSS;
						case 1,4 -> INK;
						case 2 -> BRASS;
						case 3 -> PALE;
						case 5 -> Blocks.QUARTZ_BRICKS;
						default -> EDGE;
					};
					if (cut>=0 && cut<=1) slab=cut==0?SOOT:CHIP;
				}
				if (x==0 && (z>=73 || z<=59 && z>54)) slab=PALE;
				c.put(x,0,z,slab);
			}
		}
		// Exposed sleepers left hanging at the sheared end.
		c.box(2,-1,50,2,-1,53,LOG);
		c.box(3,-2,51,3,-1,52,CUT);
		c.box(-3,-3,54,-3,-1,55,LOG);
		c.box(-3,-11,54,-3,-4,54,Blocks.IRON_CHAIN);
		c.box(-3,-3,53,-1,-3,53,CUT);
	}

	private static void lights(KingdomCanvas c) {
		for (int side:new int[]{-1,1}) {
			var p=new KingdomLot(c,side*6,67,0);
			p.box(-1,1,-1,1,1,1,RIB);
			p.box(-1,2,0,1,2,0,EDGE);
			p.box(0,2,-1,0,2,1,PALE);
			p.put(0,2,0,BOSS);
			p.put(0,3,0,Blocks.CHISELED_TUFF_BRICKS);
			p.stair(0,1,2,Blocks.STONE_BRICK_STAIRS,Direction.NORTH);
			p.stair(side,1,2,Blocks.MOSSY_STONE_BRICK_STAIRS,Direction.NORTH);
			if (side<0) {
				p.box(0,4,0,0,6,0,LOG);
				p.put(0,7,0,BOSS);
				p.box(1,7,0,2,7,0,CUT);
				p.put(2,6,0,Blocks.IRON_CHAIN);
				p.hanging(2,5,0);
				p.corbel(1,6,0,Blocks.DARK_OAK_STAIRS,Direction.WEST);
				p.put(0,8,0,Blocks.POLISHED_TUFF_SLAB);
				p.put(-1,7,0,Blocks.DARK_OAK_SLAB);
			} else {
				p.put(0,4,0,CUT);
				p.box(2,1,-1,6,1,-1,LOG);
				p.put(7,1,-1,PATINA);
				p.put(7,1,0,Blocks.IRON_CHAIN);
				p.put(7,1,1,Blocks.LANTERN);
				p.put(4,2,-1,Blocks.SPRUCE_SLAB);
			}
			// A worn kerb splits and runs into the dais.
			int edge=side*4;
			for (int z=59;z<=65;z++)
				if (side<0 || z!=62) c.put(edge,1,z,z==60?CHIP:Blocks.STONE_BRICK_SLAB);
			c.box(edge,1,57,edge,side<0?2:3,57,RIB);
			c.put(edge,side<0?3:4,57,side<0?Blocks.MOSSY_STONE_BRICK_SLAB:BOSS);
		}
	}

	private static void breakwater(KingdomCanvas c) {
		// One section of balustrade catches a sprint straight from the gate.
		var rail=new KingdomLot(c,0,55,0);
		for (int x=-2;x<=2;x++) rail.across(x,1,0,Blocks.DARK_OAK_FENCE);
		rail.box(-3,1,0,-3,2,0,LOG);
		rail.put(-3,3,0,Blocks.SPRUCE_SLAB);
		rail.put(3,1,0,CUT);
		rail.put(3,2,0,PATINA);
		rail.put(4,1,0,Blocks.DARK_OAK_SLAB);
		// A collapsed section of seating. Three short backs survived.
		for (int x=-14;x<=-9;x++) {
			c.put(x,1,66,x< -10?RIB:CHIP);
			c.stair(x,1,67,Blocks.POLISHED_ANDESITE_STAIRS,Direction.NORTH);
			if (x>=-12 && x<=-10) c.put(x,2,66,Blocks.STONE_BRICK_SLAB);
		}
		c.put(-14,2,66,Blocks.MOSS_BLOCK);
		c.put(-14,3,66,Blocks.AZALEA);
		c.box(-12,1,64,-10,1,64,Blocks.MOSSY_COBBLESTONE);
		c.put(-10,2,64,Blocks.MOSSY_STONE_BRICK_SLAB);
		c.put(-15,1,65,Blocks.COBBLESTONE_SLAB);
		c.box(-9,1,65,-8,1,65,Blocks.STONE_BRICK_SLAB);
		c.box(8,1,62,10,1,63,Blocks.MOSSY_STONE_BRICKS);
		c.put(8,1,64,Blocks.COBBLESTONE_SLAB);
		c.put(9,2,63,Blocks.CHISELED_STONE_BRICKS);
		c.put(10,2,63,Blocks.STONE_BRICK_SLAB);
		c.put(11,1,63,Blocks.MOSS_BLOCK);
		c.put(11,2,63,Blocks.AZALEA_LEAVES);
		c.put(12,1,62,Blocks.MOSSY_COBBLESTONE_SLAB);
	}

	// Below the missing crossing, the two broken bearings rise from separate
	// shelves. Slopes run under the plinths instead of exposing flat bottoms.
	private static void pier(KingdomCanvas c,int x,int z,int top) {
		for (int a=-6;a<=6;a++) for (int b=-6;b<=6;b++) {
			int u=x+a,v=z+b;
			if (!c.near(u,v,u,v)) continue;
			int r=Math.max(Math.abs(a),Math.abs(b)),span=Math.abs(a)+Math.abs(b);
			if (span>8) continue;
			int low=ScarBasin.surface(u,v)-92;
			boolean rib=a==0 || b==0;
			int high=r<3?top+Math.floorDiv(a*2-b,3):r==3?top-(rib?2:6):top-9-5*(r-4);
			if (low>=high || r>4 && !rib) continue;
			c.box(u,low,v,u,high,v,rib?SOOT:r>=4?Blocks.TUFF:RIB);
			if (low<top-14 && high>=top-14) c.put(u,top-14,v,rib?BOSS:EDGE);
			if (low<top-8 && high>=top-8) c.put(u,top-8,v,rib?CUT:CHIP);
			if (r==2 && low<top-4) c.box(u,top-4,v,u,high,v,rib?CUT:EDGE);
			c.put(u,high,v,rib?LOG:(span&1)==0?CHIP:Blocks.COBBLESTONE_SLAB);
		}
		if (top>-10) {
			c.box(x,-11,z-6,x,-10,z+6,LOG);
			c.box(x,-11,z+7,x,-10,z+7,CUT);
			c.box(x,-19,z+6,x,-12,z+6,Blocks.IRON_CHAIN);
			c.box(x-3,-16,z,x+3,-16,z,PATINA);
		}
	}

	private static void crane(KingdomCanvas c) {
		var p=new KingdomLot(c,-7,-62,0);
		p.box(-1,1,-1,1,1,1,RIB);
		p.box(0,2,0,0,8,0,LOG);
		p.box(0,7,0,4,7,0,CUT);
		p.put(0,7,0,BOSS);
		p.corbel(1,6,0,Blocks.DARK_OAK_STAIRS,Direction.WEST);
		p.put(4,7,0,BRASS);
		p.box(4,3,0,4,6,0,Blocks.IRON_CHAIN);
		p.put(4,2,0,BOSS);
		p.put(0,9,0,Blocks.SPRUCE_SLAB);
	}
}
