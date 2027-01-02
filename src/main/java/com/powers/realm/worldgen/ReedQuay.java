package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** The fish auction faces the netmaker across the raised walk. */
final class ReedQuay {
	private static final Block PILE=Blocks.DARK_OAK_WOOD, BEAM=Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block PLANK=Blocks.OAK_PLANKS, EDGE=Blocks.DARK_OAK_STAIRS;
	private static final Block CLIP=Blocks.CHISELED_COPPER.waxed().weathered();
	private static final Block TILE=Blocks.DARK_PRISMARINE_STAIRS, TRIM=Blocks.DARK_OAK_SLAB;
	private static final Block GLASS=Blocks.STAINED_GLASS.lime(), PLASTER=Blocks.DYED_TERRACOTTA.green();
	private static final int[] SIDES={-1,1};

	private ReedQuay() {}

	static void paint(KingdomCanvas c) {
		var quay=new KingdomLot(c,398,420,0);
		if(quay.near(-16,-32,16,-5)) auction(quay.at(0,-18,0));
		if(quay.near(-16,5,16,32)) netmaker(quay.at(3,18,2));
	}

	private static void pier(KingdomLot p,int left,int right,int back,int front) {
		p.box(left,5,back,right,5,front,PLANK);
		int[] posts=left<0?new int[]{left,0,right}:new int[]{left,right};
		for(int x:posts) p.box(x,4,back,x,5,front,BEAM);
		for(int z:back<0?new int[]{back,0,front}:new int[]{back,front}) {
			p.box(left,4,z,right,5,z,BEAM);
			for(int x:posts) {
				p.box(x,-13,z,x,5,z,PILE);
				p.put(x,2,z,CLIP);
				for(int side:SIDES) if(x+side>=left && x+side<=right)
					p.corbel(x+side,4,z,EDGE,side<0?Direction.EAST:Direction.WEST);
			}
		}
	}

	private static void gable(KingdomLot p,int w,int depth,int sill) {
		int peak=sill+w;
		for(int z=-depth-2;z<=depth+2;z++) {
			boolean rim=Math.abs(z)==depth+2;
			p.box(0,peak-1,z,0,peak+1,z,PILE);
			p.put(0,peak+2,z,rim?CLIP:TRIM);
			for(int s:SIDES) {
				for(int i=1;i<=w+2;i++) {
					int x=s*i, y=peak+1-i;
					p.put(x,y-1,z,rim?PILE:Blocks.DARK_PRISMARINE);
					p.stair(x,y,z,rim?EDGE:i==w+2?Blocks.WARPED_STAIRS:TILE,s<0?Direction.EAST:Direction.WEST);
					if(Math.abs(z)==depth && i<=w) p.box(x,sill-1,z,x,y-1,z,PLASTER);
				}
				if(Math.abs(z)==depth) {
					p.box(0,sill-1,z,0,peak,z,PILE);
					p.box(0,sill-1,z,w*s,sill-1,z,BEAM);
					p.line(0,sill,z,s*(w/2),sill+w/2,z,BEAM);
					p.box(s,sill+1,z,s,peak-2,z,GLASS);
				}
			}
		}
		for(int s:SIDES) {
			for(int z:new int[]{-depth,0,depth}) {
				p.box(w*s,-13,z,w*s,sill-1,z,PILE);
				p.put(w*s,3,z,CLIP);
				p.line(w*s,sill-3,z,(w-3)*s,sill,z,BEAM);
				p.box(0,sill-1,z,w*s,sill-1,z,PILE);
				p.put(w*s,sill-2,z,CLIP);
			}
			for(int z:new int[]{-depth+2,depth-2}) {
				p.box(s*(w+1),sill-3,z-1,s*(w+1),sill-3,z+1,Blocks.AZALEA_LEAVES);
				for(int y=sill-4;y>=sill-6;y--) p.put(s*(w+1),y,z,Blocks.OAK_LEAVES);
			}
			p.box(s*w,sill-2,-depth,s*w,sill-2,depth,PILE);
			p.box(s*w,sill-2,depth+1,s*w,sill-2,depth+2,BEAM);
			p.hanging(s*w,sill-3,depth+2);
			for(int i=0;i<4+(s>0?2:0);i++) p.vine(s*w,sill-3-i,depth+1);
		}
		p.box(0,sill+1,depth+1,0,sill+1,depth+2,PILE);
		p.put(0,sill,depth+2,Blocks.IRON_CHAIN);
		p.hanging(0,sill-1,depth+2);
	}

	private static void lanternTower(KingdomLot p) {
		for(int s:SIDES) for(int t:SIDES) {
			p.box(2*s,20,2*t,2*s,28,2*t,PILE);
			p.put(2*s,25,2*t,CLIP);
			p.put(2*s,28,2*t,BEAM);
		}
		p.box(-2,23,-2,2,23,2,BEAM);
		p.box(-1,24,-1,1,27,1,Blocks.OCHRE_FROGLIGHT);
		for(int s:SIDES) {
			p.box(2*s,24,-1,2*s,27,1,GLASS);
			p.box(-1,24,2*s,1,27,2*s,GLASS);
			p.box(2*s,24,0,2*s,27,0,PILE);
			p.box(0,24,2*s,0,27,2*s,PILE);
		}
		p.box(-3,28,-3,3,28,3,PILE);
		for(int i=2;i>=0;i--) p.box(-i,31-i,-i,i,31-i,i,i==0?CLIP:Blocks.DARK_PRISMARINE);
		p.box(0,32,0,0,34,0,Blocks.DARK_OAK_FENCE);
		p.box(1,33,0,3,34,0,Blocks.WOOL.lime());
		p.put(3,33,0,Blocks.AIR);
	}

	private static void auction(KingdomLot p) {
		pier(p,-12,12,-10,10);
		pier(p,-5,5,10,13);
		gable(p,8,8,14);
		lanternTower(p);
		for(int s:SIDES) {
			for(int z:new int[]{-6,6}) {
				p.box(s*11,6,z,s*11,9,z,BEAM);
				p.box(s*8,10,z,s*11,10,z,PILE);
				p.hanging(s*10,9,z);
			}
			for(int z=-7;z<=7;z++) {
				Block stripe=Math.floorMod(z,4)<2?(s<0?Blocks.WOOL.lime():Blocks.WOOL.cyan()):Blocks.WOOL.white();
				p.box(s*9,12,z,s*10,12,z,stripe);
				p.box(s*10,11,z,s*12,11,z,stripe);
				p.put(s*12,10,z,stripe);
			}
			// Ice trays rest on the central trestles. The two outer lanes lead to the boats.
			for(int z:new int[]{-4,3}) {
				p.box(s*3,6,z-2,s*5,6,z+2,Blocks.SPRUCE_PLANKS);
				p.box(s*4,7,z-1,s*4,7,z+1,Blocks.PACKED_ICE);
				for(int i=-1;i<=1;i++) {
					p.put(s*3,7,z+i,Blocks.SPRUCE_TRAPDOOR);
					p.put(s*5,7,z+i,TRIM);
				}
				p.put(s*4,7,z-2,Blocks.BARREL);
				p.put(s*4,7,z+2,Blocks.LANTERN);
			}
			p.box(s*8,6,-8,s*2,10,-8,BEAM);
			p.box(s*3,7,-8,s*6,9,-8,Blocks.STAINED_GLASS.lightBlue());
			p.box(s*3,6,-7,s*6,6,-7,Blocks.BARREL);
			p.workstation(s*4,7,-7,s<0?Blocks.SMOKER:Blocks.CRAFTING_TABLE);
			p.put(s*5,7,-7,Blocks.POTTED_FERN);
			p.put(s*11,6,10,PILE);
			p.put(s*11,7,10,Blocks.LANTERN);
			p.box(s*4,6,10,s*4,8,10,BEAM);
			p.put(s*4,9,10,Blocks.AZALEA_LEAVES);
		}
		p.box(-2,12,0,2,12,0,BEAM);
		for(int s:SIDES) {
			p.put(s*2,11,0,Blocks.IRON_CHAIN);
			p.hanging(s*2,10,0);
		}
		p.box(-1,6,-9,1,6,-7,Blocks.SPRUCE_PLANKS);
		p.stair(0,6,-6,Blocks.SPRUCE_STAIRS,Direction.NORTH);
		p.workstation(0,7,-7,Blocks.LECTERN);
	}

	private static void netmaker(KingdomLot p) {
		pier(p,-10,10,-9,9);
		pier(p,-3,3,9,13);
		pier(p,10,16,-6,6);
		gable(p,6,7,15);
		p.box(3,18,-4,4,26,-3,Blocks.TUFF_BRICKS);
		p.box(2,22,-5,5,22,-2,Blocks.POLISHED_TUFF_SLAB);
		p.box(3,24,-4,4,24,-3,CLIP);
		p.box(2,26,-5,5,26,-2,Blocks.DEEPSLATE_BRICK_SLAB);
		p.put(3,26,-4,Blocks.POLISHED_TUFF);
		p.put(3,27,-4,Blocks.FLOWER_POT);
		p.put(4,26,-3,Blocks.POLISHED_TUFF);
		p.put(4,27,-3,Blocks.FLOWER_POT);
		for(int s:SIDES) {
			p.box(-5,6,s*7,5,13,s*7,PLASTER);
			p.box(s*6,6,-7,s*6,12,7,PLASTER);
			for(int z:new int[]{-7,0,7}) p.box(s*6,6,z,s*6,13,z,PILE);
			for(int z:new int[]{-4,4}) {
				p.box(s*6,7,z-1,s*6,9,z+1,GLASS);
				p.box(s*7,6,z-1,s*7,6,z+1,Blocks.MOSS_BLOCK);
				p.put(s*7,7,z,s<0?Blocks.POPPY:Blocks.FERN);
				p.box(s*7,10,z-1,s*7,10,z+1,TRIM);
			}
			p.box(-5,11,s*7,5,11,s*7,BEAM);
			p.box(s*2,6,7,s*2,10,8,BEAM);
			p.box(s*3,7,7,s*4,9,7,GLASS);
			p.box(s*3,6,8,s*4,6,8,Blocks.SPRUCE_PLANKS);
			p.put(s*3,7,8,Blocks.POTTED_FERN);
			p.shutter(s*5,8,8,Blocks.SPRUCE_TRAPDOOR);
			p.box(s*2,6,10,s*2,9,10,PILE);
			p.hanging(s*2,9,11);
			p.box(s*4,6,-6,s*4,8,-6,Blocks.BOOKSHELF);
			p.stair(s*2,6,-4,EDGE,s<0?Direction.WEST:Direction.EAST);
			p.box(s*3,6,-5,s*3,6,-3,Blocks.SPRUCE_PLANKS);
			p.put(s*3,7,-5,Blocks.LANTERN);
			p.box(s*3,11,-2,s*3,13,-2,Blocks.IRON_CHAIN);
			p.put(s*3,14,-2,PILE);
			p.hanging(s*3,10,-2);
		}
		p.box(-1,6,7,1,9,7,Blocks.AIR);
		p.box(-3,10,8,3,10,11,Blocks.DARK_PRISMARINE);
		p.box(-3,6,-7,3,10,-7,BEAM);
		p.box(-2,7,-7,2,9,-7,GLASS);
		p.box(-1,6,-6,1,6,5,Blocks.CARPET.lime());
		var bed=Blocks.BED.green().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.SOUTH);
		p.state(4,6,5,bed.setValue(BlockStateProperties.BED_PART,BedPart.FOOT));
		p.state(4,6,6,bed.setValue(BlockStateProperties.BED_PART,BedPart.HEAD));
		p.put(5,6,6,Blocks.BARREL);
		p.put(5,7,6,Blocks.LANTERN);
		p.workstation(-5,6,2,Blocks.LOOM);
		p.workstation(-5,6,3,Blocks.BARREL);
		p.workstation(5,6,3,Blocks.CRAFTING_TABLE);
		p.box(6,6,-3,6,8,-2,Blocks.AIR);
		p.box(7,6,-3,7,8,-2,Blocks.AIR);
		p.box(-6,14,-2,6,14,-2,PILE);
		// Net frames face the water. Leave the lower ropes off the walkway.
		for(int z:new int[]{-5,4}) {
			p.box(11,6,z,11,11,z,PILE);
			p.box(15,6,z,15,11,z,PILE);
			p.box(11,11,z,15,11,z,BEAM);
			for(int x=12;x<=14;x++) p.box(x,8+Math.abs(x-13),z,x,10,z,Blocks.COBWEB);
			p.put(11,12,z,Blocks.LANTERN);
			p.put(15,12,z,Blocks.LANTERN);
		}
		p.box(14,6,-1,15,6,1,Blocks.BARREL);
		p.put(14,7,0,Blocks.LOOM);
	}
}
