package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** Two owls on the open leaves. One keeps the night watch, one the day. */
final class LibraryThreshold {
	private static final Block LIMESTONE=Blocks.POLISHED_CALCITE_STAIRS, CUT=Blocks.CHISELED_QUARTZ_BLOCK;
	private static final Block ASHLAR=Blocks.POLISHED_CALCITE_BRICKS, FOLD=Blocks.POLISHED_CALCITE_SLAB;
	private static final Block WORN=Blocks.MOSSY_STONE_BRICKS, SPLIT=Blocks.CRACKED_STONE_BRICKS;
	private static final Block END=Blocks.CHISELED_STONE_BRICKS, TOE=Blocks.POLISHED_ANDESITE_STAIRS;
	private static final Block FEATHER=Blocks.STRIPPED_OAK_WOOD, BROW=Blocks.DARK_OAK_STAIRS;
	private static final Block SAP=Blocks.BIRCH_STAIRS, LID=Blocks.OAK_STAIRS;
	private static final Block GILT=Blocks.CUT_COPPER.waxed().exposed();

	private LibraryThreshold() {}

	static void paint(KingdomCanvas c) {
		var p=new KingdomLot(c,0,0,0);
		if (c.near(-10,41,10,45)) {
			for (int s:CrownLandmarks.SIDES) {
				leaf(p,s);
				jamb(p,s);
			}
			lintel(p);
		}
		for (int s:CrownLandmarks.SIDES) {
			if (p.near(10*s,44,36*s,56)) roses(p,s);
			if (p.near(8*s,55,11*s,88)) cheeks(p,s);
		}
		if (c.near(-4,63,4,78)) {
			book(p,63,-8);
			book(p,75,-16);
		}
	}

	private static void leaf(KingdomLot p,int s) {
		int x=7*s;
		boolean asleep=s<0;
		// Backing stops above the exposed gold pin at (6,5,41).
		p.box(5*s,6,42,x,9,43,FEATHER);
		p.box(8*s,6,43,8*s,7,43,FEATHER);
		p.box(x,4,42,x,5,43,Blocks.STRIPPED_SPRUCE_WOOD);
		p.corbel(5*s,5,42,LID,NORTH);
		p.put(x,4,44,END);
		p.corbel(x,4,45,TOE,NORTH);
		p.put(x,5,44,Blocks.STRIPPED_BIRCH_WOOD);
		p.corbel(x,5,45,SAP,NORTH);
		p.box(5*s,7,44,9*s,7,44,Blocks.POLISHED_BLACKSTONE);
		p.put(x,6,44,FEATHER);
		p.stair(x,6,45,LID,NORTH);
		p.put(x,7,45,Blocks.DARK_OAK_SLAB);
		p.put(x,8,44,FEATHER);
		p.put(x,9,44,Blocks.STRIPPED_BIRCH_WOOD);
		for (int d:CrownLandmarks.SIDES) {
			Direction out=d<0?WEST:EAST;
			int eye=x+d, tip=x+2*d;
			p.corbel(eye,6,44,SAP,out.getOpposite());
			p.stair(tip,6,44,LID,out.getOpposite());
			p.corbel(tip,5,44,LID,out.getOpposite());
			p.c.state(eye,8,44,Blocks.DARK_OAK_LOG.defaultBlockState()
					.setValue(BlockStateProperties.AXIS,Direction.Axis.X));
			p.put(tip,8,44,Blocks.STRIPPED_OAK_LOG);
			p.stair(eye,9,44,LID,out);
			p.stair(tip,9,44,BROW,out);
			if (asleep) {
				// Low eyelids; the old vine can still descend behind the west ear.
				p.c.state(eye,7,45,Blocks.BIRCH_SLAB.defaultBlockState()
						.setValue(BlockStateProperties.SLAB_TYPE,SlabType.TOP));
				p.corbel(eye,8,45,BROW,out);
			} else {
				p.c.state(eye,7,44,Blocks.STRIPPED_BIRCH_LOG.defaultBlockState()
						.setValue(BlockStateProperties.AXIS,Direction.Axis.Z));
				p.corbel(eye,7,45,BROW,out);
				p.corbel(tip,8,45,BROW,out.getOpposite());
			}
		}
	}

	private static void jamb(KingdomLot p,int s) {
		int x=9*s;
		Direction inward=s<0?EAST:WEST;
		p.box(x,1,41,x,10,42,ASHLAR);
		p.box(x,1,43,x,4,43,Blocks.POLISHED_TUFF);
		p.put(x,2,43,s<0?WORN:END);
		p.put(x,3,43,s<0?SPLIT:Blocks.TUFF_BRICKS);
		p.stair(x,5,43,LIMESTONE,NORTH);
		p.box(s*10,1,41,s*10,2,42,Blocks.STONE_BRICKS);
		p.put(s*10,2,42,s<0?SPLIT:END);
		p.stair(s*10,3,42,TOE,NORTH);
		p.box(s*10,3,41,s*10,9,41,Blocks.CALCITE_PILLAR);
		p.corbel(s*10,9,42,TOE,NORTH);
		p.put(s*10,10,41,CUT);
		p.put(s*10,10,42,ASHLAR);
		p.stair(s*10,11,41,LIMESTONE,inward);
		p.stair(s*10,11,42,LIMESTONE,inward);
		p.box(x,11,41,x,18,41,ASHLAR);
		p.corbel(x,14,42,LIMESTONE,inward);
		p.box(x,15,42,x,17,42,Blocks.CALCITE_PILLAR);
		p.put(x,18,42,CUT);
		p.stair(x,19,42,LIMESTONE,inward);
	}

	// A shallow, undercut open book. Keep the porter's lips and whiskers above it visible.
	private static void lintel(KingdomLot p) {
		p.box(-3,10,42,3,10,44,ASHLAR);
		p.box(-5,10,44,5,10,44,ASHLAR);
		p.put(0,10,45,CUT);
		p.corbel(0,9,44,LIMESTONE,NORTH);
		p.put(0,10,43,GILT);
		for (int s:CrownLandmarks.SIDES) {
			Direction out=s<0?WEST:EAST;
			p.put(5*s,10,43,END);
			p.put(4*s,10,44,CUT);
			p.corbel(4*s,9,43,LIMESTONE,out);
			p.corbel(4*s,9,44,LIMESTONE,out);
			p.corbel(3*s,9,44,LIMESTONE,out);
			p.stair(s,10,45,LIMESTONE,out);
			p.box(2*s,10,45,3*s,10,45,FOLD);
			p.put(2*s,11,44,FOLD);
			p.stair(3*s,11,44,LIMESTONE,out);
			p.put(4*s,11,44,FOLD);
		}
	}

	// Carve the slab rim, leaving both ranks of roses and the two-block promenade in place.
	private static void roses(KingdomLot p,int s) {
		for (int end:new int[]{10,35}) {
			int x=s*end;
			p.put(x,1,47,CUT);
			p.put(x,1,48,ASHLAR);
			p.put(x,2,47,FOLD);
			p.stair(x,2,48,LIMESTONE,NORTH);
			int dx=end==10?s:-s;
			p.stair(x+dx,1,46,LIMESTONE,SOUTH);
			p.stair(x+dx,1,49,LIMESTONE,NORTH);
			p.stair(x+2*dx,1,45,LIMESTONE,SOUTH);
			p.stair(x+2*dx,1,50,LIMESTONE,NORTH);
		}
		for (int a:new int[]{14,20,26,31}) {
			for (int z:new int[]{44,51}) {
				int x=s*a;
				p.put(x,1,z,CUT);
				p.put(x,2,z,FOLD);
				p.stair(x-1,1,z,LIMESTONE,EAST);
				p.stair(x+1,1,z,LIMESTONE,WEST);
			}
		}
		// Echo the lancets below. The rib ends land over the six-block rhythm of their piers.
		p.box(s*10,-1,55,s*36,-1,55,ASHLAR);
		for (int a=10;a<=36;a++) {
			int x=a*s;
			int offset=(a+3)%6-3;
			p.stair(x,0,55,LIMESTONE,NORTH);
			if (offset==0) {
				p.box(x,-4,55,x,-2,55,Blocks.CALCITE_PILLAR);
				p.put(x,-3,55,CUT);
				p.corbel(x,-5,55,TOE,NORTH);
				p.corbel(x,-2,56,LIMESTONE,NORTH);
				p.stair(x,-1,56,LIMESTONE,NORTH);
			} else if (Math.abs(offset)==1) p.corbel(x,-2,55,LIMESTONE,offset*s>0?WEST:EAST);
			else if (offset==-3) p.put(x,-1,55,END);
		}
	}

	// The folios are flush with the polished landings. A loose copper ribbon
	// marks a different page at each turn.
	private static void book(KingdomLot p,int z,int y) {
		for (int s:CrownLandmarks.SIDES) {
			p.box(s,y,z,3*s,y,z+3,Blocks.SMOOTH_QUARTZ);
			p.put(3*s,y,z,Blocks.POLISHED_DIORITE);
			p.put(3*s,y,z+3,Blocks.POLISHED_DIORITE);
			p.put(2*s,y,z,ASHLAR);
			p.put(2*s,y,z+3,ASHLAR);
		}
		p.box(0,y,z,0,y,z+3,Blocks.POLISHED_ANDESITE);
		p.put(0,y,z+1,CUT);
		int turn=z==63?-1:1;
		p.put(0,y,z+2,GILT);
		p.put(turn,y,z+3,GILT);
	}

	// Cover the long plain stair cheeks with the same stone as the bindery,
	// fluting only the supports directly below the existing landing lamps.
	private static void cheeks(KingdomLot p,int s) {
		Direction in=s<0?EAST:WEST;
		for (int z=Math.max(55,p.c.minZ);z<=Math.min(88,p.c.minZ+15);z++) {
			int w=z<63?8:z<75?9:10;
			int y=-Math.clamp(z-55,0,8)-Math.clamp(z-67,0,8)-Math.clamp(z-79,0,9);
			int x=s*w, toe=x+s;
			boolean pier=z==55 || z==65 || z==77 || z==88;
			if (pier) {
				p.put(x,y+1,z,CUT);
				p.box(toe,-25,z,toe,y,z,Blocks.CALCITE_PILLAR);
				p.put(toe,y,z,END);
				p.put(toe,y+1,z,ASHLAR);
				p.stair(toe,y+2,z,LIMESTONE,in);
				if (y>-20) {
					p.box(toe,-25,z,toe,-23,z,Blocks.POLISHED_TUFF);
					p.put(toe,-22,z,s<0?WORN:END);
					p.put(toe,y-2,z,Blocks.POLISHED_DIORITE);
				}
				continue;
			}
			p.put(x,y,z,Blocks.POLISHED_DIORITE);
			if (z==61 || z==68 || z==72 || z==84) p.put(x,y+1,z,ASHLAR);
			if (y>-24) {
				p.corbel(toe,y-1,z,TOE,in);
				p.stair(toe,y,z,LIMESTONE,in);
			}
			if (y<=-22) continue;
			p.box(x,-24,z,x,y-2,z,Blocks.STONE_BRICKS);
			boolean damp=s<0?z<62 || z>74:z>62 && z<69;
			p.put(x,-24,z,damp?WORN:Blocks.POLISHED_TUFF);
			if (damp && z%3!=0) p.put(x,-23,z,z%2==0?WORN:SPLIT);
			if (y>-17 && z%4==0) p.put(x,y-3,z,END);
		}
	}
}
