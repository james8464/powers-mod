package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The councillors cross the glass tide gauge. Two smaller gables shelter the chart room and the seed library. */
final class StiltCouncil {
	private static final Block OAK=Blocks.DARK_OAK_WOOD, PALE=Blocks.STRIPPED_OAK_WOOD;
	private static final Block STRUT=Blocks.STRIPPED_SPRUCE_WOOD, CAP=Blocks.CHISELED_COPPER.waxed().exposed();
	private static final Block LEAF=Blocks.AZALEA_LEAVES, LIGHT=Blocks.SEA_LANTERN;
	private static final Block GLASS=Blocks.STAINED_GLASS.lime(), GREEN=Blocks.DYED_TERRACOTTA.green();
	private static final Block TRIM=Blocks.DARK_OAK_STAIRS, TILE=Blocks.DARK_PRISMARINE_STAIRS;
	private static final int[] SIDES={-1,1};
	private static final int[] RIDGE={34,32,29,26,24,22,20,19,18,17,17,18};
	private static final int[] PORCH={23,21,19,17,16,15,15};

	private StiltCouncil() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(423,402,457,438)) return;
		var p=new KingdomLot(c,440,420,0).at(0,0,1);
		deck(p);
		for(int s:SIDES) {
			for(int z:new int[]{-12,-6,0,6,12}) {
				int x=8*s;
				p.box(x,6,z,x,18,z,OAK);
				p.box(x-s,6,z,x-s,7,z,PALE);
				p.put(x-s,8,z,CAP);
				p.line(x,13,z,4*s,17,z,STRUT);
				p.line(x,17,z,0,25,z,OAK);
				p.box(x,16,z,0,16,z,STRUT);
				p.put(4*s,16,z,CAP);
				if (z%12==0) pendant(p,4*s,15,z);
			}
			var end=p.at(0,12*s,s>0?0:2);
			pediment(end,s<0);
			var bay=p.at(8*s,0,s>0?3:1);
			sideRoom(bay,s<0);
			veranda(p,s);
		}
		roof(p,RIDGE,-15,15);
		seat(p);
		p.workstation(0,6,0,Blocks.LECTERN);
	}

	private static void deck(KingdomLot p) {
		p.box(-11,5,-14,11,5,14,Blocks.OAK_PLANKS);
		p.box(-5,5,15,5,5,17,Blocks.OAK_PLANKS);
		for(int x:new int[]{-8,-4,0,4,8}) {
			p.box(x,4,-14,x,4,14,OAK);
			for (int z:new int[]{-12,-6,0,6,12}) {
				if (x!=0 && Math.abs(x)!=8 && Math.abs(z)!=12) continue;
				p.box(x,-12,z,x,4,z,OAK);
				p.put(x,2,z,STRUT);
				p.box(x,4,z,0,4,z,OAK);
			}
		}
		for(int x=-2;x<=2;x++) {
			int d=Math.abs(x);
			p.box(x,4,-6,x,4,17,d==0?Blocks.DARK_PRISMARINE:Blocks.PRISMARINE_BRICKS);
			p.box(x,5,-6,x,5,17,d==2?OAK:GLASS);
			for(int z=-6;z<=16;z+=4) {
				if (d==2) p.put(x,5,z,CAP);
				if (d==0) p.put(x,4,z,LIGHT);
			}
		}
	}

	private static void veranda(KingdomLot p,int s) {
		for(int z:new int[]{-12,12}) {
			p.box(8*s,5,z,11*s,5,z,STRUT);
			p.line(8*s,2,z,10*s,4,z,PALE);
			p.box(10*s,6,z,10*s,7,z,STRUT);
			p.put(10*s,8,z,Blocks.LANTERN);
		}
		p.box(4*s,-12,16,4*s,10,16,OAK);
		p.put(4*s,6,16,CAP);
		p.box(4*s,11,16,4*s,11,12,Blocks.SMOOTH_SANDSTONE);
		p.corbel(4*s,10,15,Blocks.SMOOTH_SANDSTONE_STAIRS,Direction.SOUTH);
		p.put(4*s,12,16,Blocks.SMOOTH_SANDSTONE_SLAB);
		p.hanging(4*s,10,13);
		for(int z:new int[]{-9,9}) {
			p.box(8*s,6,z-2,8*s,7,z+2,PALE);
			p.box(8*s,8,z-2,8*s,13,z+2,Blocks.STAINED_GLASS.green());
			p.box(8*s,14,z-2,8*s,16,z+2,GREEN);
			p.box(7*s,7,z-2,7*s,7,z+2,Blocks.SPRUCE_SLAB);
			p.box(9*s,7,z-2,9*s,7,z+2,LEAF);
			p.put(9*s,8,z,Blocks.FLOWERING_AZALEA_LEAVES);
			for(int k:new int[]{-1,1}) p.box(8*s,8,z+k,8*s,13,z+k,STRUT);
			p.box(8*s,17,z-3,8*s,18,z+3,STRUT);
		}
	}

	private static void pendant(KingdomLot p,int x,int y,int z) {
		p.box(x,y-1,z,x,y,z,Blocks.IRON_CHAIN);
		p.put(x,y-2,z,LIGHT);
		p.topSlab(x,y-3,z,Blocks.DARK_OAK_SLAB);
	}

	private static void roof(KingdomLot p,int[] heights,int start,int end) {
		for(int s:SIDES) for(int i=1;i<heights.length;i++) {
			int x=i*s, y=heights[i], low=i+1==heights.length?y-1:Math.min(y-1,heights[i+1]-1);
			for(int z=start;z<=end;z++) {
				boolean trim=z==start||z==end||i==heights.length-1;
				p.box(x,low,z,x,y-1,z,trim?OAK:Blocks.MOSS_BLOCK);
				p.stair(x,y,z,trim?TRIM:TILE,s<0?Direction.EAST:Direction.WEST);
				if(!trim && Math.abs(z)%6==0) p.put(x,low,z,STRUT);
			}
		}
		int y=heights[0];
		p.box(0,heights[1]-1,start,0,y,end,OAK);
		p.box(0,y+1,start,0,y+1,end,Blocks.DARK_OAK_SLAB);
		for(int z:new int[]{start,end}) {
			p.put(0,y+1,z,CAP);
			p.put(0,y+2,z,Blocks.DARK_OAK_FENCE);
			p.put(0,y+3,z,Blocks.LANTERN);
		}
	}

	private static void pediment(KingdomLot p,boolean rear) {
		for(int x=-8;x<=8;x++) {
			int d=Math.abs(x);
			p.box(x,16,0,x,RIDGE[d]-1,0,GREEN);
			p.put(x,16,1,OAK);
			if (rear) p.box(x,6,0,x,15,0,d%4==0?OAK:d==2?GLASS:GREEN);
			else if (d>=5) {
				p.box(x,6,0,x,15,0,d==6?Blocks.STAINED_GLASS.green():OAK);
				p.box(x,6,1,x,8,1,PALE);
			}
			if(d<=4) {
				p.box(x,19+d,0,x,27-d,0,GLASS);
				p.put(x,18+d,1,PALE);
				p.put(x,28-d,1,PALE);
			}
			if(d>=6) for(int y=15;y>=10-(x+8)%5;y--) p.vine(x,y,1);
		}
		for(int s:SIDES) {
			p.line(s*5,12,1,s*2,15,1,STRUT);
			p.line(s*7,17,1,0,31,1,OAK);
			p.box(s*5,16,2,s*8,16,2,LEAF);
			p.put(s*6,17,2,Blocks.FLOWERING_AZALEA_LEAVES);
		}
		p.put(0,23,0,LIGHT);
		p.put(0,23,1,CAP);
	}

	private static void sideRoom(KingdomLot p,boolean library) {
		p.box(-6,5,0,6,5,9,Blocks.SPRUCE_PLANKS);
		for(int s:SIDES) {
			p.box(s*5,6,1,s*5,15,7,GREEN);
			p.box(s*5,8,2,s*5,12,5,GLASS);
			p.box(s*5,-12,7,s*5,15,7,OAK);
			p.box(s*5,4,0,s*5,4,9,STRUT);
			p.box(s*4,6,2,s*4,9,5,library?Blocks.BOOKSHELF:Blocks.BARREL);
			p.box(s*4,10,2,s*4,10,5,Blocks.DARK_OAK_SLAB);
			p.stair(s*2,6,3,TRIM,s<0?Direction.WEST:Direction.EAST);
			p.box(s*3,6,3,s*3,6,4,PALE);
			p.put(s*3,7,4,library?Blocks.POTTED_FERN:Blocks.LANTERN);
		}
		for(int x=-4;x<=4;x++) {
			int d=Math.abs(x);
			p.box(x,6,7,x,PORCH[d]-1,7,d==3?OAK:GREEN);
			if(d<=2) p.box(x,9,7,x,16-d,7,GLASS);
			p.put(x,8,8,LEAF);
			p.put(x,13,8,STRUT);
			if(d>1) for(int y=12;y>=9;y--) p.vine(x,y,8);
		}
		p.box(-5,13,3,5,13,3,STRUT);
		pendant(p,0,12,3);
		p.workstation(0,6,6,library?Blocks.COMPOSTER:Blocks.CARTOGRAPHY_TABLE);
		roof(p,PORCH,-1,9);
	}

	private static void seat(KingdomLot p) {
		p.box(-5,6,-11,5,6,-7,OAK);
		for(int x=-5;x<=5;x++) p.stair(x,6,-6,TRIM,Direction.NORTH);
		for(int s:SIDES) {
			p.box(s*2,7,-10,s*2,13,-10,PALE);
			p.box(s*2,7,-9,s*2,7,-8,STRUT);
			p.put(s*2,8,-8,CAP);
			p.box(s*4,7,-9,s*4,8,-9,CAP);
			p.put(s*4,9,-9,LIGHT);
			for(int z:new int[]{-3,1,5,9}) {
				p.box(s*5,6,z,s*5,6,z+2,Blocks.SPRUCE_PLANKS);
				for(int i=0;i<3;i++) p.stair(s*4,6,z+i,TRIM,s<0?Direction.WEST:Direction.EAST);
				p.put(s*5,7,z+1,Blocks.CARPET.green());
			}
		}
		p.box(-1,7,-10,1,10,-10,Blocks.WOOL.green());
		for(int x=-1;x<=1;x++) p.stair(x,7,-9,TRIM,Direction.NORTH);
		p.box(-2,13,-10,2,13,-10,STRUT);
		p.put(0,12,-10,Blocks.EMERALD_BLOCK);
		p.put(0,12,-11,LIGHT);
		for(int s:SIDES) {
			p.box(2*s,8,-13,2*s,14,-13,Blocks.STAINED_GLASS.green());
			p.box(3*s,8,-11,3*s,14,-11,STRUT);
			p.box(2*s,14,-11,3*s,14,-11,CAP);
			p.put(2*s,13,-11,LIGHT);
			p.put(2*s,11,-11,LIGHT);
			p.put(2*s,9,-11,LIGHT);
		}
	}
}
