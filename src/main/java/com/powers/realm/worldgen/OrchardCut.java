package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The back lane climbs under two old trees. The low limb at the crest frames the council doors. */
final class OrchardCut {
	// Each bend lands on a level tread. Row zero meets the alley behind the houses.
	private static final int[] LINE={6,6,6,6,7,7,7,7,6,6,5,5,4,4,3,3,3,3,2,2,1,1,0,0};
	private static final Block BARK=Blocks.OAK_WOOD;
	private static final Block LEAF=Blocks.OAK_LEAVES;

	private OrchardCut() {}

	static boolean terrain(KingdomCanvas c,int x,int z,int previous,int seed) {
		int row=z+277;
		if (row<1 || row>=LINE.length) return false;
		int side=x+322-LINE[row], edge=Math.abs(side);
		if (edge>=8 || x<-325) return false;
		int rise=14+row/2;
		double bank=RealmLandscape.noise(x-2,z,5);
		int shelf=edge<2?0:Math.clamp((int)Math.round((edge-1)*.77+bank),0,3);
		double mix=Math.max((edge-4)/4.,Math.max((4-row)/4.,(row-19)/5.));
		if (x<-323) mix=Math.max(mix,(-x-323)/3.);
		double fade=edge<=1?0:Math.clamp(mix,0.,1.);
		int y=rise+shelf+(int)Math.round((previous-rise-shelf)*fade);
		if (row>=22 && edge<=3) y=25;
		KingdomLandscape.hillside(c,1,x,z,y,seed,false);
		if (edge<=1) {
			boolean step=row<22 && (row&1)==1;
			boolean paved=row>17 || row<4 || side<0 && row>=8 && row<=10;
			Block surface=paved?seed%3==0?Blocks.ANDESITE:Blocks.COBBLESTONE:
					seed%4==0?Blocks.COARSE_DIRT:Blocks.PACKED_MUD;
			c.put(x,y,z,surface);
			if (step) c.stair(x,y+1,z,paved?Blocks.COBBLESTONE_STAIRS:
					side==1 && row<12?Blocks.MOSSY_COBBLESTONE_STAIRS:Blocks.MUD_BRICK_STAIRS,Direction.SOUTH);
			return true;
		}
		c.put(x,y-1,z,shelf>=2 && bank>.14?Blocks.MOSSY_COBBLESTONE:Blocks.ROOTED_DIRT);
		c.put(x,y,z,bank<-.18?Blocks.MOSS_BLOCK:Blocks.GRASS_BLOCK);
		if (edge==2 && y>=rise+1 && row<21 && row>2) {
			c.put(x,y-1,z,row<8?Blocks.COBBLESTONE:Blocks.MOSSY_COBBLESTONE);
			if (seed%5==0) c.put(x,y,z,Blocks.MOSSY_STONE_BRICKS);
		}
		if (row==21 && side==2) c.put(x,y+1,z,Blocks.POPPY);
		else if (edge<=4 && row<21 && row>3 && seed%3==0)
			c.put(x,y+1,z,bank>.12?Blocks.AZALEA_LEAVES:seed%2==0?Blocks.FERN:Blocks.SHORT_GRASS);
		return true;
	}

	static void paint(KingdomCanvas canvas) {
		if (!canvas.near(-326,-276,-306,-254)) return;
		var c=new KingdomCanvas(canvas.index,canvas.minX+322,canvas.minZ+277,
				(x,y,z,state)->canvas.state(x-322,y,z-277,state));
		// A forked tree above the first bend. The lower fork follows the climb.
		crown(c,10,25,7,4,LEAF);
		crown(c,7,23,6,3,LEAF);
		crown(c,11,24,10,3,Blocks.AZALEA_LEAVES);
		crown(c,13,23,6,3,LEAF);
		c.box(10,16,6,10,25,6,Blocks.OAK_LOG);
		c.box(9,17,7,9,20,7,BARK);
		c.box(9,20,6,10,20,7,BARK);
		c.box(7,21,6,10,21,6,BARK);
		c.box(7,22,6,7,23,6,BARK);
		c.box(10,23,6,13,23,6,BARK);
		c.box(10,22,6,10,22,10,BARK);
		c.box(10,22,10,11,23,10,BARK);
		// Birch and a broken dry-stone edge on the inside of the hairpin.
		crown(c,1,29,10,3,Blocks.BIRCH_LEAVES);
		crown(c,3,27,11,3,Blocks.BIRCH_LEAVES);
		c.box(1,17,10,1,29,10,Blocks.BIRCH_LOG);
		c.box(1,26,10,3,26,10,Blocks.BIRCH_WOOD);
		c.put(3,26,11,Blocks.BIRCH_WOOD);
		c.box(3,19,10,3,20,10,Blocks.MOSSY_STONE_BRICKS);
		c.put(3,21,10,Blocks.COBBLESTONE_SLAB);
		c.box(2,20,12,2,21,12,Blocks.COBBLESTONE);
		c.put(2,22,12,Blocks.MOSSY_COBBLESTONE_SLAB);
		// A former pollard gives cover on the last landing. Three shoots carry its crown.
		crown(c,-1,32,16,3,LEAF);
		crown(c,1,31,18,3,LEAF);
		crown(c,4,30,17,3,Blocks.AZALEA_LEAVES);
		crown(c,6,33,17,4,LEAF);
		c.box(6,21,17,6,33,17,Blocks.OAK_LOG);
		c.box(5,23,17,5,26,17,BARK);
		c.box(0,21,16,0,31,16,Blocks.OAK_LOG);
		c.box(-1,30,16,0,30,16,BARK);
		c.box(0,28,16,0,28,18,BARK);
		c.box(0,28,18,1,29,18,BARK);
		c.box(3,28,17,6,28,17,BARK);
		c.put(4,29,17,BARK);
		c.put(6,26,16,Blocks.IRON_CHAIN);
		c.put(6,27,16,BARK);
		new KingdomLot(c,6,16,0).hanging(0,25,0);
		// The poppy and the doors must both be visible from the top step.
		for (int row=1;row<LINE.length;row++) {
			int top=15+row/2;
			c.box(LINE[row]-1,top+1,row,LINE[row]+1,top+3,row,Blocks.AIR);
		}
	}

	private static void crown(KingdomCanvas c,int x,int y,int z,int r,Block leaf) {
		for (int a=-r;a<=r;a++) for (int b=-r;b<=r;b++) {
			int u=x+a,v=z+b;
			if (v<1 || v>23 || u<-4 || u>16) continue;
			int edge=r*r-a*a-b*b;
			int drift=Math.floorMod(7*u+v*13+u*v,5);
			if (edge<=drift-2) continue;
			int low=edge>r && drift==1?2:edge>=r?1:0;
			c.box(u,y-low,v,u,y+(edge>r?1:0),v,leaf);
		}
	}
}
