package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** The grain hoist occupies the lean-to. The returning sail clears the reefing gallery by two blocks. */
final class UnionCommonsMill {
	private static final Block OAK=Blocks.STRIPPED_OAK_WOOD, POST=Blocks.DARK_OAK_LOG, JOIST=Blocks.SPRUCE_WOOD;
	private static final Block DECK=Blocks.SPRUCE_PLANKS, FRAME=Blocks.DARK_OAK_WOOD, STRUT=Blocks.DARK_OAK_STAIRS;
	private static final Block CREAM=Blocks.SMOOTH_SANDSTONE, TRIM=Blocks.CUT_SANDSTONE, TOE=Blocks.TUFF_BRICKS;
	private static final Block BAND=Blocks.POLISHED_ANDESITE, STUD=Blocks.CHISELED_COPPER.waxed().exposed();
	private static final Block RED=Blocks.RED_NETHER_BRICKS, SLATE=Blocks.DEEPSLATE_TILES;
	private static final int[] SIDES={-1,1};

	private UnionCommonsMill() {}

	static void paint(KingdomLot p) {
		if (!p.near(-14,-8,14,11)) return;
		if (p.near(-8,-8,8,10)) {
			drum(p,6,0,6);
			drum(p,5,7,13);
			drum(p,4,14,23);
			gallery(p);
			for (int i=0;i<4;i++) face(p.at(0,0,i),i);
			cap(p);
			engine(p);
		}
		if (p.near(-13,-7,-5,3)) loading(p);
		if (p.near(-14,8,14,11)) sails(p);
	}

	private static int chord(int x,int r) {
		return Math.min(r,r+r/2-Math.abs(x));
	}

	private static void drum(KingdomLot p,int r,int floor,int top) {
		for (int x=-r;x<=r;x++) {
			int n=chord(x,r);
			if (!p.near(x,-n,x,n)) continue;
			p.box(x,floor,-n,x,floor,n,DECK);
			for (int z=-n;z<=n;z++) {
				int a=Math.max(Math.abs(x),Math.abs(z)),b=Math.min(Math.abs(x),Math.abs(z));
				if (a!=r && a+b!=r+r/2) continue;
				boolean post=b==r/2 || a+b>r && a!=r && a==b;
				if (floor==0) {
					p.box(x,0,z,x,2,z,TOE);
					p.box(x,3,z,x,5,z,Blocks.STONE_BRICKS);
					p.put(x,6,z,BAND);
				} else {
					p.put(x,floor,z,FRAME);
					p.box(x,floor+1,z,x,top,z,post ? POST : CREAM);
					if (!post) p.put(x,floor+1,z,TRIM);
					if (floor==14) p.put(x,19,z,JOIST);
				}
				p.put(x,top,z,JOIST);
			}
		}
	}

	private static void face(KingdomLot p,int face) {
		Block pane=Blocks.STAINED_GLASS.yellow();
		for (int s:SIDES) {
			p.box(3*s,1,7,3*s,2,7,TOE);
			p.box(3*s,3,7,3*s,6,7,POST);
			p.put(3*s,4,7,STUD);
			p.corbel(3*s,6,8,STRUT,Direction.NORTH);
			p.stair(s,14,5,Blocks.SMOOTH_SANDSTONE_STAIRS,Direction.NORTH);
			p.stair(2*s,14,5,STRUT,Direction.NORTH);
			p.put(s,17,5,OAK);
			p.put(s,18,5,FRAME);
			p.corbel(s,22,5,STRUT,Direction.NORTH);
		}
		if (face==0 || face==1) {
			p.box(-1,1,6,1,4,6,Blocks.AIR);
			p.box(-1,0,6,1,0,7,BAND);
			p.box(-2,5,7,2,5,7,FRAME);
			for (int s:SIDES) {
				p.box(2*s,1,7,2*s,4,7,POST);
				p.corbel(s,4,7,STRUT,s>0 ? Direction.EAST : Direction.WEST);
				p.put(2*s,5,8,OAK);
				p.hanging(2*s,4,8);
			}
		} else {
			p.box(-1,2,6,1,4,6,pane);
			p.box(0,2,6,0,4,6,POST);
			p.box(-1,1,7,1,1,7,BAND);
			p.box(-1,2,7,1,2,7,Blocks.FLOWERING_AZALEA_LEAVES);
		}
		if (face==0) {
			p.box(-1,8,5,1,11,5,Blocks.AIR);
			p.box(-1,12,6,1,12,6,JOIST);
		} else {
			p.box(-1,9,5,1,11,5,pane);
			p.box(0,9,5,0,11,5,FRAME);
			p.box(-1,8,6,1,8,6,JOIST);
			p.box(-1,12,6,1,12,6,Blocks.SPRUCE_SLAB);
		}
		p.box(0,16,4,0,18,4,pane);
		p.put(0,15,5,JOIST);
		p.put(0,19,5,STUD);
		p.box(-2,23,5,2,23,5,FRAME);
		p.put(0,21,4,pane);
		if (face!=0) {
			p.put(0,22,5,Blocks.IRON_CHAIN);
			p.hanging(0,21,5);
		}
	}

	private static void gallery(KingdomLot p) {
		for (int x=-8;x<=8;x++) {
			int n=chord(x,8);
			p.box(x,7,-n,x,7,n,DECK);
			for (int z=-n;z<=n;z++) {
				int a=Math.max(Math.abs(x),Math.abs(z)),b=Math.min(Math.abs(x),Math.abs(z));
				if (a!=8 && a+b!=12) continue;
				p.put(x,7,z,FRAME);
				if (b==4 || a==b || b==0) {
					p.put(x,8,z,JOIST);
					if (b==4) p.put(x,9,z,Blocks.LANTERN);
				} else if (a!=8) p.put(x,8,z,Blocks.SPRUCE_SLAB);
				else p.at(x,z,Math.abs(z)==8?0:1).across(0,8,0,Blocks.SPRUCE_FENCE);
			}
		}
	}

	private static void cap(KingdomLot p) {
		// A low dark bell roof with a red return and a projecting hood over the windshaft.
		int[] reach={6,5,5,4,4,3,2,1};
		for (int i=0;i<reach.length;i++) {
			int r=reach[i],y=24+i;
			for (int x=-r;x<=r;x++) {
				int n=chord(x,r);
				p.box(x,y,-n,x,y,n,i==1 || i==5 ? RED : SLATE);
				p.put(x,y,n,i==0 ? FRAME : x==0 ? RED : SLATE);
				p.put(x,y,-n,i==0 ? FRAME : x==0 ? RED : SLATE);
			}
		}
		for (int x=-3;x<=3;x++) {
			int h=26-Math.abs(x);
			p.box(x,22,5,x,h,6,Math.abs(x)==3 ? POST : OAK);
			p.box(x,h,5,x,h,7,FRAME);
			p.put(x,h+1,7,Blocks.RED_NETHER_BRICK_SLAB);
		}
		p.box(0,32,0,0,35,0,Blocks.DARK_OAK_FENCE);
		p.put(0,36,0,Blocks.LANTERN);
		p.box(-2,34,0,2,34,0,STUD);
		p.put(2,35,0,Blocks.CUT_COPPER.waxed().exposed());
		p.put(2,33,0,Blocks.CUT_COPPER.waxed().exposed());
	}

	private static void engine(KingdomLot p) {
		p.box(-1,1,-1,1,1,1,Blocks.STONE_BRICKS);
		p.box(-1,2,0,1,2,0,BAND);
		p.box(0,2,-1,0,2,1,BAND);
		p.workstation(0,1,1,Blocks.BARREL);
		p.put(1,3,0,Blocks.HOPPER);
		p.box(0,2,0,0,22,0,POST);
		p.box(0,22,1,0,22,10,JOIST);
		for (int y:new int[]{4,18}) {
			p.box(-2,y,0,2,y,0,OAK);
			p.box(0,y,-2,0,y,2,OAK);
			p.put(0,y,0,STUD);
			for (int x:SIDES) for (int z:SIDES) p.put(x,y,z,JOIST);
		}
		p.box(-1,21,1,1,23,1,OAK);
		p.box(-2,22,1,2,22,1,JOIST);
		p.put(0,22,1,STUD);
		p.box(1,4,0,1,9,0,Blocks.OAK_LOG);
		p.put(1,10,0,Blocks.HOPPER);
		p.put(1,11,0,Blocks.BARREL);
		p.box(-4,1,2,-4,1,3,Blocks.BARREL);
		p.put(-4,2,3,Blocks.LANTERN);
		p.workstation(3,1,2,Blocks.GRINDSTONE);
		p.put(4,1,1,Blocks.CRAFTING_TABLE);
		p.box(2,1,-3,3,1,-2,Blocks.HAY_BLOCK);
		p.put(3,2,-3,Blocks.HAY_BLOCK);
		p.put(2,2,-2,Blocks.LANTERN);
		p.box(3,8,0,3,8,2,DECK);
		p.put(3,9,0,Blocks.LANTERN);
		p.workstation(3,8,1,Blocks.LOOM);
		p.box(-3,8,1,-3,9,2,Blocks.WOOL.white());
		p.put(2,15,1,Blocks.BARREL);
		p.put(2,16,1,Blocks.LANTERN);
		// The ladder passes through the two meal floors to the shaft bearing.
		p.box(-2,1,-3,-2,19,-3,FRAME);
		p.box(-3,19,-2,2,19,0,DECK);
		p.put(0,19,0,POST);
		p.put(-3,20,-1,Blocks.LANTERN);
		var rung=Blocks.LADDER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.SOUTH);
		for (int y=1;y<=19;y++) p.state(-2,y,-2,rung);
	}

	private static void loading(KingdomLot p) {
		p.box(-12,0,-5,-6,0,1,Blocks.PACKED_MUD);
		p.box(-12,1,-5,-6,2,-5,TOE);
		p.box(-12,3,-5,-6,4,-5,OAK);
		for (int x:new int[]{-12,-8}) {
			p.box(x,1,-5,x,5,-5,POST);
			p.box(x,1,1,x,5,1,POST);
			p.put(x,4,1,STUD);
		}
		for (int x=-13;x<=-7;x++) {
			p.box(x,5,-5,x,5,1,JOIST);
			p.box(x,6,-6,x,6,2,Blocks.DARK_OAK_SLAB);
			p.put(x,6,-1,Blocks.SPRUCE_SLAB);
		}
		p.box(-12,1,-4,-9,1,-3,Blocks.HAY_BLOCK);
		p.put(-12,2,-4,Blocks.HAY_BLOCK);
		p.put(-11,2,-4,Blocks.HAY_BLOCK);
		p.put(-12,1,-2,Blocks.BARREL);
		p.workstation(-11,1,0,Blocks.GRINDSTONE);
		p.box(-10,3,1,-10,4,1,Blocks.IRON_CHAIN);
		p.hanging(-10,2,1);
		p.box(-9,4,-4,-9,4,0,POST);
		p.put(-9,3,-2,Blocks.HOPPER);
		p.put(-9,2,-2,Blocks.BARREL);
		p.put(-9,1,-2,DECK);
	}

	// Pitch the leading spar 1:2. The canvas trails the thick timber, tapering at the outer batten.
	private static void sails(KingdomLot p) {
		for (int turn=0;turn<4;turn++) {
			for (int rise=1;rise<=14;rise++) {
				int edge=rise/2, width=rise<4 ? 0 : rise<7 ? 3 : rise<13 ? 4 : 3;
				boolean batten=rise==4 || rise==9 || rise==14;
				for (int dx=0;dx<=width;dx++) {
					Block cloth=rise==13 ? Blocks.WOOL.red() : dx==width ? Blocks.WOOL.lightGray() : Blocks.WOOL.white();
					sail(p,turn,edge-dx,rise,10,dx==0 ? FRAME : cloth);
					if (batten || dx==0) sail(p,turn,edge-dx,rise,11,dx==0 && batten ? STUD : OAK);
				}
				if ((rise&1)==0) {
					sail(p,turn,edge-1,rise,11,JOIST);
					sail(p,turn,edge-1,rise,10,FRAME);
				}
			}
		}
		p.box(-1,21,10,1,23,11,JOIST);
		p.put(0,22,11,STUD);
		for (int s:SIDES) {
			p.put(s,22,11,FRAME);
			p.put(0,22+s,11,FRAME);
		}
	}

	private static void sail(KingdomLot p,int q,int x,int y,int z,Block b) {
		for (int n=0;n<q;n++) {
			int t=x;
			x=-y;
			y=t;
		}
		p.put(x,22+y,z,b);
	}
}
