package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** The joiners use one set of mouldings. The pitches and the spans belong to the individual houses. */
final class UnionWardTimber {
	static final int[] BOTH={-1,1};
	static final Block BEAM=Blocks.STRIPPED_SPRUCE_WOOD, POST=Blocks.SPRUCE_LOG, LIME=Blocks.DYED_TERRACOTTA.white();
	static final Block OAK=Blocks.STRIPPED_OAK_WOOD, BOARD=Blocks.OAK_PLANKS, CHALK=Blocks.CALCITE;
	static final Block SILL=Blocks.COBBLESTONE, CUT=Blocks.STONE_BRICKS, STEP=Blocks.SPRUCE_STAIRS;
	static final Block TRIM=Blocks.DARK_OAK_STAIRS, SLAB=Blocks.SPRUCE_SLAB, LIP=Blocks.DARK_OAK_SLAB;
	static final Block COPPER=Blocks.CHISELED_COPPER.waxed().exposed(), GLASS=Blocks.GLASS_PANE;
	static final Block RED=Blocks.DYED_TERRACOTTA.red(), AMBER=Blocks.STAINED_GLASS_PANE.yellow();
	static final Block HONEY=Blocks.DYED_TERRACOTTA.yellow(), BRICK=Blocks.BRICKS;

	private UnionWardTimber() {}

	static void roof(KingdomLot p,int[] rise,int from,int to,Block tile,Block board) {
		for (int x=1-rise.length;x<rise.length;x++) {
			int d=Math.abs(x),y=rise[d];
			for (int z=from;z<=to;z++) {
				boolean edge=z==from || z==to;
				p.put(x,y-1,z,edge?Blocks.STRIPPED_DARK_OAK_WOOD:board);
				if (d==0) {
					p.put(x,y,z,edge?COPPER:BEAM);
					p.put(x,y+1,z,edge?Blocks.DARK_OAK_FENCE:LIP);
					continue;
				}
				int high=Math.max(y,rise[d-1]-1);
				if (high>y) p.box(x,y,z,x,high-1,z,edge?BEAM:board);
				p.stair(x,high,z,edge || d==rise.length-1?TRIM:tile,x<0?EAST:WEST);
			}
		}
	}

	static void gable(KingdomLot p,int base,int[] rise,Block fill) {
		for (int x=2-rise.length;x<rise.length-1;x++) {
			int top=rise[Math.abs(x)]-1;
			if (base<=top) p.box(x,base,0,x,top,0,fill);
		}
		p.box(2-rise.length,base,0,rise.length-2,base,0,BEAM);
		p.box(0,base,0,0,rise[0]-1,0,POST);
	}

	static void window(KingdomLot p,int floor,int width,Block glass) {
		for (int x=0;x<width;x++) {
			p.across(x,floor+2,0,glass);
			p.across(x,floor+3,0,glass);
			p.put(x,floor+1,1,SLAB);
		}
		for (int x:new int[]{-1,width}) {
			p.shutter(x,floor+2,1,Blocks.SPRUCE_TRAPDOOR);
			p.shutter(x,floor+3,1,Blocks.SPRUCE_TRAPDOOR);
		}
	}

	static void door(KingdomLot p,int x,int z,Block block,boolean right) {
		var leaf=block.defaultBlockState().setValue(DoorBlock.FACING,SOUTH)
				.setValue(DoorBlock.HINGE,right?DoorHingeSide.RIGHT:DoorHingeSide.LEFT);
		p.c.state(x,1,z,leaf);
		p.c.state(x,2,z,leaf.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER));
		p.put(x,3,z,Blocks.STAINED_GLASS.yellow());
	}

	static void bed(KingdomLot p,int x,int y,int z,Block cloth) {
		var state=cloth.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,NORTH);
		p.c.state(x,y,z-1,state.setValue(BlockStateProperties.BED_PART,BedPart.HEAD));
		p.c.state(x,y,z,state.setValue(BlockStateProperties.BED_PART,BedPart.FOOT));
	}

	// The stair runs north from the hall. Its soffit encloses a triangular store.
	static void flight(KingdomLot p,int x,int z) {
		for (int i=0;i<6;i++) {
			if (i>0) p.box(x,1,z-i,x,i,z-i,BOARD);
			p.stair(x,i+1,z-i,STEP,NORTH);
			p.box(x,i+2,z-i,x,i+4,z-i,Blocks.AIR);
		}
	}

	static void chimney(KingdomLot p,int x,int z,int top) {
		p.box(x,1,z,x,top-1,z,SILL);
		for (int y=7;y<=top-3;y+=5) p.put(x,y,z,CUT);
		p.put(x,top-3,z,Blocks.CHISELED_STONE_BRICKS);
		p.put(x,top-2,z,BRICK);
		for (int t=0;t<4;t++) {
			var face=p.at(x,z,t);
			face.corbel(0,top-2,1,Blocks.STONE_BRICK_STAIRS,NORTH);
			face.put(0,top-1,1,Blocks.BRICK_SLAB);
		}
		p.put(x,top-1,z,BRICK);
		p.put(x,top,z,Blocks.CAMPFIRE);
		for (int t=0;t<4;t++) p.at(x,z,t).shutter(0,top,1,Blocks.IRON_TRAPDOOR);
	}

	static void rack(KingdomLot p,int x,int z,Block peg) {
		p.box(x,1,z,x,2,z,Blocks.BARREL);
		p.put(x+1,1,z,Blocks.BARREL);
		p.put(x+1,2,z,peg);
		p.box(x,3,z,x+1,3,z,SLAB);
	}
}
