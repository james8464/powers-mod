package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Each roof follows the work beneath. A split seed, the ribs of a hull, an instrument
 * with a hinged cover, and the turned corners of a silk canopy. */
final class GardenGables extends CrownWing {
	private static final Block BARK=Blocks.STRIPPED_MANGROVE_WOOD;
	private static final Block PINK=Blocks.CHERRY_PLANKS;
	private static final Block ROSE=Blocks.FLOWERING_AZALEA_LEAVES;
	private static final Block LEAF=Blocks.AZALEA_LEAVES;
	private static final Block SILVER=Blocks.POLISHED_ANDESITE;
	private static final Block BLUE=Blocks.DYED_TERRACOTTA.blue();

	GardenGables(KingdomCanvas c) { super(c); }

	@Override void build() {
		switch(c.index) {
			case 3 -> nursery();
			case 4 -> slipway();
			case 5 -> planetarium();
			case 6 -> silks();
		}
	}

	private void nursery() {
		if(!c.near(-80,33,-34,76))return;
		int x=-57;
		// The south-facing glass is split into two light wells under the old bough.
		for(int s:SIDES) {
			int u=x+6*s;
			for(int i=-4;i<=4;i++) {
				int d=Math.abs(i);
				int h=29-d-d*d/3;
				c.box(u+i,19,58,u+i,h,63,d==4?OAK:Blocks.STAINED_GLASS.lime());
				if(d<4) c.box(u+i,19,58,u+i,h-2,61,AIR);
				c.box(u+i,h,58,u+i,h+1,65,SEA);
				c.box(u+i,h,64,u+i,h+1,65,ASH);
				c.put(u+i,h+2,65,i==0?BRASS:Blocks.DARK_PRISMARINE_SLAB);
				c.put(u+i,19,64,PINE);
				if(d==0||d==3) c.box(u+i,19,64,u+i,h-1,64,OAK);
			}
			for(int dx:SIDES) {
				int a=u+dx*3;
				brace(a,10,61,a,18,65,OAK);
				c.box(a,17,63,a,18,66,PINE);
				lamp(a,16,66,5+dx*s);
				c.put(a,19,66,ROSE);
			}
			oval(LEAF,u,19,65,3,1,1);
			oval(ROSE,u+s,20,65,2,1,1);
			for(int j=0;j<4;j++) {
				int a=u+s*(2-j);
				c.box(a,17-(j+1)*(j+1)%5,66,a,19,66,LEAF);
			}
			// Shelters for the potted seedlings on either side of the western gate.
			int a=x+5*s;
			c.box(a-1,0,67,a+1,0,71,Blocks.MOSSY_COBBLESTONE);
			c.box(a,1,67,a,7,67,OAK);
			brace(a,4,67,a,7,70,PINE);
			c.box(a-1,2,68,a+1,2,70,Blocks.SPRUCE_SLAB);
			for(int j:new int[]{68,70}) {
				c.box(a-1,1,j,a+1,1,j,PINE);
				c.box(a-1,2,j,a+1,2,j,Blocks.SPRUCE_PLANKS);
				c.put(a,3,j,Blocks.POTTED_FERN);
				c.put(a+s,3,j,j==68?Blocks.POTTED_OAK_SAPLING:Blocks.POTTED_ALLIUM);
			}
			c.box(a-2,7,67,a+2,7,71,LEAF);
			c.box(a,8,66,a+s*2,8,70,ROSE);
			lamp(a-s,6,71,3);
			c.box(x+s*4,1,51,x+s*4,1,56,PINE);
			for(int z=51;z<=56;z++) {
				c.put(x+4*s,2,z,z%3==0 ? Blocks.COMPOSTER:Blocks.MOSS_BLOCK);
				if(z%3!=0) c.put(x+4*s,3,z,z%2==0 ? Blocks.AZALEA:Blocks.FERN);
			}
			brace(x+7*s,5,53,x+4*s,9,53,OAK);
			c.box(x+6*s,6,51,x+6*s,6,55,OAK);
			c.box(x+5*s,7,51,x+5*s,7,55,LEAF);
		}
		// A cut section under the lens marks the oldest growth ring in the tree.
		course(x,0,54,0,3,OAK);
		course(x,0,54,0,2,ASH);
		course(x,0,54,1,1,PINE);
		c.put(x,0,54,Blocks.OCHRE_FROGLIGHT);
		c.box(x-2,11,52,x+2,12,56,Blocks.STAINED_GLASS.lime());
		course(x,10,54,2,3,PINE);
		course(x,9,54,2,2,BRASS);
		c.put(x,10,54,Blocks.SHROOMLIGHT);
		c.box(x,7,54,x,9,54,Blocks.IRON_CHAIN);
		c.put(x,6,54,BRASS);
		course(x,5,54,0,1,Blocks.STAINED_GLASS.yellow());
		c.put(x,5,54,c.lamp);
	}

	private void slipway() {
		if(!c.near(-63,27,-15,74))return;
		int x=-39;
		// White ribs follow the breaking wave beyond its front gable. The roundel
		// houses the shipyard's compass in a recess behind the polished lip.
		for(int i=-9;i<=9;i++)for(int j=-9;j<=9;j++) {
			int r=i*i+j*j;
			if(r>83) continue;
			int u=x+i,h=30+j;
			Block b=r>69?IVORY:r>54?BRASS:r>45?DARK:Blocks.STAINED_GLASS.lightBlue();
			c.box(u,h,60,u,h,r>54?65:62,b);
			if(r<=45) {
				int a=Math.abs(i),d=Math.abs(j);
				if(a+d+Math.min(a,d)*3<=6) c.box(u,h,63,u,h,64,j<0?IVORY:SEA);
				else if(a==d&&a<=3) c.put(u,h,63,GOLD);
			}
		}
		c.box(x,30,63,x,30,66,GOLD);
		c.put(x,30,67,c.lamp);
		for(int s:SIDES) {
			for(int j=0;j<=12;j++) {
				int h=9+chord(12,j);
				int u=x+s*j;
				c.box(u,h-1,63,u,h+1,65,DARK);
				c.put(u,h,66,j%3==0?BRASS:IVORY);
				if(j%3==0)c.put(u,h+1,66,Blocks.QUARTZ_SLAB);
			}
			int u=x+12*s;
			c.box(u-1,0,63,u+1,4,66,Blocks.PRISMARINE_BRICKS);
			c.box(u,5,64,u,22,65,Blocks.QUARTZ_PILLAR);
			c.box(u-1,10,63,u+1,11,66,PATINA);
			c.put(u,12,66,c.lamp);
			c.box(u,15,64,u,18,68,PINE);
			brace(u,11,65,u,15,68,PINE);
			c.box(u,9,68,u,14,68,Blocks.IRON_CHAIN);
			c.box(u-1,7,68,u+1,8,68,BRASS);
			c.put(u,7,69,c.lamp);
			c.box(u-1,6,67,u+1,6,69,Blocks.DARK_PRISMARINE_SLAB);
			c.box(u-1,0,69,u+1,0,71,MORTAR);
			c.box(u-1,1,69,u+1,1,71,OAK);
			c.put(u,2,70,Blocks.BARREL);
			c.put(u+s,2,71,Blocks.BARREL);
			c.put(u,3,70,Blocks.LANTERN);
			for(int z=35;z<=57;z++) {
				int width=4-Math.max(0,Math.abs(z-46)-7)*4/5;
				int h=4+(z-46)*(z-46)/42;
				c.put(x+s*width,h+1,z,z>46?PINE:Blocks.SPRUCE_PLANKS);
				if(z%3==0) {
					brace(x,h,z,x+s*width,h+2,z,OAK);
					c.box(x+s*width,h+2,z,x+s*width,h+4,z,PINE);
					c.put(x+s*width,h+4,z,BRASS);
				}
				c.put(x+s*6,0,z,z%4==1 ? BRASS : PINE);
				c.put(x+s*5,0,z,z%4==1 ? Blocks.DARK_OAK_PLANKS:Blocks.SPRUCE_PLANKS);
				if(z>46&&z<54)c.put(x+s*2,0,z,DARK);
			}
			c.box(x+s*5,1,57,x+s*5,4,57,Blocks.SPRUCE_FENCE);
			c.put(x+s*5,5,57,Blocks.LANTERN);
			c.box(x+s*9,1,58,x+s*10,2,59,Blocks.BARREL);
			c.put(x+s*10,3,58,Blocks.CRAFTING_TABLE);
			c.put(x+s*9,3,59,Blocks.LANTERN);
		}
		// A gangway reaches the keel from the east. Its rail ends short of the deck.
		for(int j=0;j<5;j++) for(int z=47;z<=49;z++) {
			int u=x+8-j;
			c.box(u,0,z,u,j,z,OAK);
			c.stair(u,j+1,z,Blocks.SPRUCE_STAIRS,Direction.WEST);
			if(z==47) c.put(u,j+2,z,Blocks.DARK_OAK_FENCE);
			if(j==4)c.box(u,j+2,z,u,j+4,z,AIR);
		}
		c.box(x+3,5,47,x+3,5,49,Blocks.SPRUCE_PLANKS);
		c.box(x,5,48,x+2,5,49,Blocks.SPRUCE_PLANKS);
		c.box(x,5,40,x,5,42,OAK);
		c.box(x-1,6,40,x+1,6,40,PINE);
		c.put(x,7,40,Blocks.CARTOGRAPHY_TABLE);
		c.put(x-1,7,40,Blocks.LANTERN);
	}


	private void planetarium() {
		if(!c.near(30,29,76,76))return;
		int x=53,z=51;
		// A meridian on the north wall links the chart desks to the upper telescope.
		for(int i=-7;i<=7;i++) {
			int d=Math.abs(i);
			int h=13-d/2;
			c.box(x+i,h,z-12,x+i,14,z-10,d==7?MORTAR:BLACK);
			c.put(x+i,h,z-9,d%2==0?BRASS:SILVER);
			if(d==6)c.box(x+i,1,z-10,x+i,h,z-10,Blocks.POLISHED_BASALT);
		}
		for(int s:SIDES) {
			c.box(x+5*s,0,55,x+8*s,0,59,BLUE);
			c.box(x+6*s,1,56,x+6*s,3,58,Blocks.BOOKSHELF);
			c.box(x+5*s,3,56,x+5*s,3,58,Blocks.DARK_OAK_SLAB);
			c.put(x+6*s,4,57,Blocks.LANTERN);
			c.put(x+5*s,1,57,Blocks.LECTERN);
			c.stair(x+4*s,1,58,Blocks.SPRUCE_STAIRS,s>0?Direction.EAST:Direction.WEST);
			for(int t:SIDES) {
				int u=x+9*s,v=z+9*t;
				c.box(u-1,16,v-1,u+1,17,v+1,MORTAR);
				c.put(u,18,v,BRASS);
				c.put(u,19,v,Blocks.CANDLE);
			}
			// Flanking chart windows project through the base of the blue drum.
			int u=x+s*10;
			for(int i=-4;i<=4;i++) {
				int d=Math.abs(i),h=19-d;
				c.box(u+i,4,62,u+i,5,67,BLACK);
				c.box(u+i,6,62,u+i,h,66,d==4?MORTAR:d==0?SILVER:Blocks.STAINED_GLASS.blue());
				c.box(u+i,7,62,u+i,h-2,65,AIR);
				c.box(u+i,h,61,u+i,h+1,68,BLACK);
				c.box(u+i,h+1,67,u+i,h+2,68,BRASS);
				c.put(u+i,10,67,d==0?c.lamp:SILVER);
				c.stair(u+i,5,68,Blocks.DEEPSLATE_TILE_STAIRS,Direction.NORTH);
				if(d==3)c.box(u+i,0,63,u+i,h,67,Blocks.POLISHED_BASALT);
				if(d==0)c.box(u,19,68,u,24,68,BRASS);
			}
			c.put(u,25,68,c.lamp);
			for(int j=1;j<=4;j++) {
				c.box(u-1,j,62,u+1,j,62+j,MORTAR);
				c.put(u,j,63+j,BRASS);
			}
		}
		// A quadrant with a plumb line. The scale stands clear of the slit and the stairs.
		for(int i=0;i<=10;i++) {
			int y=chord(10,i);
			int near=i==10?0:chord(10,i+1);
			c.box(53+i,16+near,46,53+i,16+y,46,BRASS);
			c.put(53+i,16+y,47,i%2==0?GOLD:IVORY);
		}
		c.box(53,16,46,53,26,46,OAK);
		c.box(53,16,46,63,16,46,OAK);
		c.box(59,17,47,59,24,47,Blocks.IRON_CHAIN);
		c.put(59,17,47,GOLD);
	}

	private void silks() {
		if(!c.near(33,36,69,76))return;
		int x=51;
		// Overhanging gable and open sliding screens leave the central weaving aisle free.
		for(int i=-13;i<=13;i++) {
			int d=Math.abs(i),u=x+i;
			int h=11+Math.max(0,7-d)+Math.max(0,d-8)*(d-8)/5;
			c.box(u,h,64,u,h+1,71,OAK);
			c.box(u,h,71,u,h+1,72,BARK);
			c.put(u,h+2,72,PINK);
			if(d==0)c.box(u,h+2,64,u,h+2,71,Blocks.CHERRY_SLAB);
			else c.stair(u,h+2,72,Blocks.MANGROVE_STAIRS,(d<8)==(i>0)?Direction.WEST:Direction.EAST);
			if(d<=6) {
				c.box(u,10,69,u,h,70,i%3==0?OAK:Blocks.STAINED_GLASS.pink());
				c.box(u,10,71,u,11,71,PINK);
				if(d<3)c.put(u,9,71,Blocks.WOOL.magenta());
			}
		}
		for(int s:SIDES) {
			int u=x+s*7;
			c.box(u-1,0,68,u+1,2,70,Blocks.POLISHED_DEEPSLATE);
			c.box(u,3,69,u,13,69,BARK);
			c.box(u-1,8,68,u+1,9,70,OAK);
			c.box(u-1,9,66,u+1,10,71,PINK);
			c.box(u,10,63,u,11,71,OAK);
			c.box(u,8,69,u-s*7,9,69,BARK);
			c.put(u,5,70,BRASS);
			brace(u,5,69,u-s*3,8,69,OAK);
			lamp(u+s*2,10,71,4);
			for(int i=0;i<=3;i++) {
				int a=x+s*(3+i);
				c.box(a,1,65,a,8,65,i==0||i==3?BARK:Blocks.STAINED_GLASS.pink());
				c.put(a,3,65,OAK);
				c.put(a,6,65,PINK);
				c.put(a,2,65,PINK);
				c.box(a,7,70,a,8,70,i==0?Blocks.WOOL.white():Blocks.WOOL.magenta());
				c.put(a,6,70,i==1?GOLD:Blocks.WOOL.pink());
			}
			// Loom uprights trap the warp against a horizontal roller at shoulder level.
			for(int z:new int[]{51,55,59}) {
				int a=x+4*s;
				c.box(a-1,1,z-1,a+1,4,z-1,BARK);
				c.box(a-1,2,z-1,a+1,3,z-1,z==51?Blocks.WOOL.magenta():z==55?Blocks.WOOL.pink():Blocks.WOOL.purple());
				c.put(a,3,z-1,Blocks.WOOL.white());
				c.put(a-s,2,z-1,Blocks.WOOL.white());
				c.put(a,4,z,PINK);
				c.put(a,5,z-1,Blocks.CHERRY_SLAB);
			}
			c.box(x+6*s,1,60,x+6*s,3,61,PINK);
			c.put(x+6*s,4,60,Blocks.POTTED_ALLIUM);
			c.put(x+6*s,4,61,Blocks.LANTERN);
			for(int h:new int[]{20,30,40}) {
				int w=14-(h-20)*3/10;
				c.box(x+s*w,h-7,55,x+s*w,h-4,55,BARK);
				c.put(x+s*w,h-3,55,GOLD);
			}
		}
	}
}
