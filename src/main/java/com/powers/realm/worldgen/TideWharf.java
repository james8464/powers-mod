package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Tidehaven's sail loft, dry goods quay and twin treadwheel loading crane.
 * Deck height matches the cart road on the old west pier. */
final class TideWharf {
	private static final Block PILE = Blocks.DARK_OAK_WOOD;
	private static final Block BEAM = Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block RIM = Blocks.STRIPPED_OAK_WOOD;
	private static final Block BAND = Blocks.CUT_COPPER.waxed().weathered();
	private static final Block ROPE = Blocks.DARK_OAK_FENCE;
	private static final int[] SIDES = {-1,1};

	private TideWharf() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(85,243,140,282)) return;
		// A small wet slip separates the two piers. The crossing joins the original cart lane.
		deck(c,85,243,139,254);
		deck(c,110,255,139,277);
		deck(c,103,270,109,276);
		for (int x : new int[]{87,95,103,110,117,124,132,139}) {
			for (int z : new int[]{244,254}) pile(c,x,z,false);
			if (x>=110) {
				pile(c,x,264,x==139);
				pile(c,x,277,x==110 || x==132);
			}
		}
		for (int x : new int[]{103,109}) {
			pile(c,x,270,false);
			pile(c,x,276,false);
		}
		if (c.near(86,243,107,255)) loft(c);
		if (c.near(116,249,131,282)) crane(c);
		if (c.near(110,245,138,276)) stores(c);
	}

	private static void deck(KingdomCanvas c,int left,int front,int right,int back) {
		c.box(left,0,front,right,0,back,Blocks.SPRUCE_PLANKS);
		for (int x : new int[]{left,right}) c.box(x,-1,front,x,0,back,PILE);
		for (int z : new int[]{front,back}) c.box(left,-1,z,right,0,z,BEAM);
		for (int z=front+4;z<back;z+=5) {
			c.box(left,-1,z,right,-1,z,PILE);
			c.box(left,0,z,right,0,z,BEAM);
		}
	}

	private static void pile(KingdomCanvas c,int x,int z,boolean beacon) {
		c.box(x,-12,z,x,1,z,PILE);
		c.put(x,-2,z,BAND);
		c.put(x,2,z,Blocks.SPRUCE_SLAB);
		if (!beacon) return;
		c.box(x,2,z,x,4,z,ROPE);
		c.put(x,5,z,BAND);
		c.put(x,6,z,Blocks.LANTERN);
	}

	private static void loft(KingdomCanvas c) {
		// The ridge drops in a shallow saddle between the timber trusses.
		for (int x : new int[]{88,96,105}) {
			for (int z : new int[]{244,252}) {
				c.box(x,1,z,x,6,z,PILE);
				c.put(x,2,z,BAND);
				c.put(x,5,z,BEAM);
				c.line(x,4,z,x,7,248,BEAM);
			}
			c.box(x,6,243,x,6,253,PILE);
			c.box(x,7,248,x,10,248,PILE);
			c.box(x,4,248,x,5,248,Blocks.IRON_CHAIN);
			c.state(x,3,248,Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING,true));
		}
		for (int z : new int[]{244,252}) c.box(87,6,z,106,6,z,BEAM);
		c.box(87,9,248,106,9,248,PILE);
		for (int x=87;x<=106;x++) {
			int sag=x>=91 && x<=93 || x>=99 && x<=102 ? 1 : 0;
			Block canvas=(x-87)%5<2 ? Blocks.WOOL.cyan() : Blocks.WOOL.white();
			for (int z=243;z<=253;z++) {
				int span=Math.abs(z-248);
				int y=10-Math.min(3,span*3/4)-sag;
				c.put(x,y,z,canvas);
				if (span==5 && canvas==Blocks.WOOL.cyan()) c.put(x,y-1,z,Blocks.WOOL.blue());
			}
		}
		for (int x : new int[]{89,92,98}) {
			Block roll=x==92 ? Blocks.WOOL.blue() : x==98 ? Blocks.WOOL.lightBlue() : Blocks.WOOL.white();
			c.box(x,1,244,x+1,2,247,roll);
			c.box(x,1,245,x+1,2,245,BEAM);
		}
		c.box(100,1,250,104,1,251,Blocks.DARK_OAK_PLANKS);
		c.put(101,1,251,Blocks.CRAFTING_TABLE);
		c.put(103,1,251,Blocks.CARTOGRAPHY_TABLE);
		c.put(104,2,250,Blocks.LANTERN);
		c.stair(102,1,249,Blocks.SPRUCE_STAIRS,Direction.NORTH);
	}

	private static void crane(KingdomCanvas c) {
		c.box(119,1,260,127,1,268,Blocks.STONE_BRICKS);
		c.box(120,2,261,126,2,267,Blocks.POLISHED_ANDESITE);
		c.box(122,3,263,124,27,265,PILE);
		for (int h : new int[]{3,10,17,25}) c.box(122,h,263,124,h,265,BAND);
		c.box(123,28,264,123,31,264,ROPE);
		c.put(123,32,264,Blocks.LANTERN);
		for (int s : SIDES) {
			int x=123+s;
			c.line(x,2,264+4*s,x,10,264,BEAM);
			c.line(x,4,264,x,16,264+11*s,PILE);
			stay(c,x,251,16);
			stay(c,x,280,20);
			// Lower chord and the four triangular struts of the rising jib.
			c.box(x,15,251,x,15,275,BEAM);
			c.line(x,15,275,x,19,281,BEAM);
			for (int dz=1;dz<=13;dz+=4) {
				c.line(x,15,264+dz,x,17+dz/5,267+dz,PILE);
			}
		}
		for (int z=250;z<=281;z++) {
			int y=16+Math.max(0,z-261)/5;
			c.box(122,y,z,124,y,z,z%5==0 ? BAND : RIM);
			if (z>261 && (z-261)%5==0) c.box(122,y-1,z,124,y-1,z,PILE);
		}
		// Stone ballast held in a timber cage over the landward end.
		c.box(121,12,250,125,15,253,Blocks.STONE_BRICKS);
		c.box(121,11,250,125,11,253,Blocks.DARK_OAK_PLANKS);
		for (int x : new int[]{121,125}) for (int z : new int[]{250,253}) c.box(x,12,z,x,16,z,PILE);
		c.box(116,9,264,130,9,264,PILE);
		for (int s : SIDES) wheel(c,123+5*s);
		c.box(123,11,280,123,19,280,Blocks.IRON_CHAIN);
		c.put(123,10,280,BAND);
		for (int s : SIDES) {
			int x=123+2*s;
			c.box(123,9,280,x,9,280,BEAM);
			c.box(x,5,280,x,8,280,Blocks.IRON_CHAIN);
		}
		c.box(121,4,278,125,4,282,Blocks.DARK_OAK_PLANKS);
		parcel(c,122,5,279,Blocks.WOOL.cyan());
	}

	// A descending stair rounds each step of the stays and joins both ends to the jib.
	private static void stay(KingdomCanvas c,int x,int z,int height) {
		int span=Math.abs(z-264), step=Integer.signum(z-264), previous=25;
		for (int i=1;i<=span;i++) {
			int y=25-i*(25-height)/span;
			int at=264+step*i;
			c.put(x,y,at,Blocks.DARK_OAK_PLANKS);
			if (y<previous) c.stair(x,previous,at,Blocks.DARK_OAK_STAIRS,step>0 ? Direction.NORTH : Direction.SOUTH);
			previous=y;
		}
	}

	private static void wheel(KingdomCanvas c,int x) {
		for (int y=-5;y<=5;y++) for (int z=-5;z<=5;z++) {
			int r=y*y+z*z;
			if (r>30) continue;
			if (r>=20) {
				c.put(x,9+y,264+z,y==0 || z==0 ? BAND : RIM);
				c.put(x+(x<123 ? 1 : -1),9+y,264+z,BEAM);
			} else if (r<3 || y==0 || z==0 || Math.abs(y)==Math.abs(z)) {
				c.put(x,9+y,264+z,r<3 ? BAND : BEAM);
			}
		}
	}

	private static void parcel(KingdomCanvas c,int x,int y,int z,Block cloth) {
		c.box(x,y,z,x+2,y+2,z+2,RIM);
		c.box(x+1,y,z,x+1,y+2,z+2,PILE);
		c.box(x,y,z+1,x+2,y+2,z+1,cloth);
	}

	private static void stores(KingdomCanvas c) {
		parcel(c,112,1,246,Blocks.WOOL.white());
		parcel(c,115,1,246,Blocks.WOOL.blue());
		parcel(c,113,4,246,Blocks.WOOL.cyan());
		for (int z : new int[]{257,260,267}) parcel(c,134,1,z,Blocks.WOOL.blue());
		parcel(c,134,4,259,Blocks.WOOL.white());
		// A short rack of spare spars and a hawser wound on a capstan.
		for (int z : new int[]{251,254}) c.box(132,1,z,137,1,z,PILE);
		for (int x=133;x<=136;x++) c.box(x,2,249,x,2,256,BEAM);
		c.box(134,3,249,135,3,256,RIM);
		for (int z : new int[]{251,254}) c.box(132,2,z,137,3,z,PILE);
		c.box(113,1,263,115,1,265,Blocks.DARK_OAK_PLANKS);
		c.box(113,2,263,115,3,265,Blocks.HAY_BLOCK);
		c.box(113,4,263,115,4,265,Blocks.DARK_OAK_PLANKS);
		c.box(114,5,262,114,5,266,BEAM);
	}
}
