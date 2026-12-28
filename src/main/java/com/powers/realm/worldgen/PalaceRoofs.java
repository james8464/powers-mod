package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;

/** Distinct occupied roof spaces, fitted after the roof trusses and their stonework. */
final class PalaceRoofs extends CrownSculpture {
	private static final Block BEAM=Blocks.DARK_OAK_WOOD;
	private static final Block OAK=Blocks.STRIPPED_OAK_WOOD;
	private static final Block TRIM=Blocks.SMOOTH_QUARTZ;
	private static final Block GOLD=Blocks.GOLD_BLOCK;
	private static final Block BRONZE=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block JADE=Blocks.CUT_COPPER.waxed().weathered();
	private static final Block TEAL=Blocks.CUT_COPPER.waxed().oxidized();
	private static final Block SLATE=Blocks.DARK_PRISMARINE;
	private static final Block TILE=Blocks.RED_NETHER_BRICKS;

	PalaceRoofs(KingdomCanvas c) { super(c); }

	@Override void build() {
		switch(c.index) {
			case 0 -> {
				for (int s:SIDES) {
					oriel(s*33,19,19);
					oriel(s*62,50,17);
				}
				hoarding();
			}
			case 1 -> orangery();
			case 2 -> {
				for (int s:SIDES) tracery(s*36);
				carillon();
			}
			case 3 -> {
				gardenBalcony(36,37,24);
				gardenBalcony(57,34,20);
				gardenBalcony(78,31,16);
			}
			case 4 -> harbour();
			case 5 -> telescope();
			case 6 -> teaHouse();
		}
	}

	private void corbel(int x,int y,int z,Block stair,Direction look) {
		c.state(x,y,z,stair.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,look)
				.setValue(BlockStateProperties.HALF,Half.TOP));
	}

	private void pendant(int x,int y,int z,int length) {
		c.box(x,y-length+1,z,x,y,z,Blocks.IRON_CHAIN);
		c.state(x,y-length,z,Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING,true));
	}

	// Narrow arrow slits widen into shuttered projecting bays over the two main gates.
	private void oriel(int x,int z,int y) {
		if (!c.near(x-8,z+10,x+8,z+21)) return;
		for (int i=-6;i<=6;i++) {
			int d=Math.abs(i), v=z+18-Math.max(0,d-3);
			int sill=y+1, roof=y+15-d;
			Block shade=d==6 || d==3 ? BEAM : d==0 ? Blocks.STRIPPED_SPRUCE_WOOD : Blocks.SMOOTH_QUARTZ;
			c.box(x+i,y,z+12,x+i,sill,v,BEAM);
			c.box(x+i,sill+1,z+12,x+i,roof,v,shade);
			if (d!=6 && d!=3 && d!=0) {
				c.box(x+i,sill+2,z+10,x+i,y+7,v-1,c.glass);
				c.box(x+i,sill+2,v,x+i,y+7,v,Blocks.AIR);
				c.put(x+i,y+5,v-1,d==1?c.lamp:OAK);
				c.stair(x+i,sill+1,v+1,Blocks.RED_NETHER_BRICK_STAIRS,Direction.NORTH);
				corbel(x+i,y+8,v,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
			} else {
				c.box(x+i,y+1,v,x+i,y+8,v+1,BEAM);
				for (int j=0;j<5;j++) {
					c.box(x+i,y-5+j,z+12,x+i,y-5+j,Math.min(v,z+13+j),Blocks.STONE_BRICKS);
					corbel(x+i,y-5+j,Math.min(v,z+13+j)+1,Blocks.STONE_BRICK_STAIRS,Direction.NORTH);
				}
			}
			c.box(x+i,roof+1,z+10,x+i,roof+2,v+1,TILE);
			c.box(x+i,roof+1,v+2,x+i,roof+2,v+2,BEAM);
			c.put(x+i,roof,v+2,d==0 ? GOLD : OAK);
			for (int j=z+11;j<=v+1;j++) {
				if (d==0) c.put(x,roof+3,j,Blocks.RED_NETHER_BRICK_SLAB);
				else c.stair(x+i,roof+3,j,Blocks.RED_NETHER_BRICK_STAIRS,i<0?Direction.EAST:Direction.WEST);
			}
		}
		for (int s:SIDES) {
			c.box(x+s*7,y+8,z+11,x+s*7,y+9,z+16,BEAM);
			pendant(x+s*7,y+7,z+16,3);
		}
		c.box(x-1,y+9,z+19,x+1,y+10,z+19,Blocks.WOOL.red());
		c.put(x,y+10,z+20,GOLD);
	}

	// A roof over the western wall walk, with open front and firing slots between timber braces.
	private void hoarding() {
		if (!c.near(-79,33,-45,68)) return;
		int x=-62,z=50;
		// The curtain walk at y=28 intersects the western shaft. Continue the ladder through it.
		c.box(x,27,z-8,x,36,z-8,BEAM);
		c.box(x,37,z-7,x,39,z-7,Blocks.AIR);
		for (int y=27;y<=36;y++) c.state(x,y,z-7,Blocks.LADDER.defaultBlockState()
				.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.SOUTH));
		for(int i=0;i<16;i++) {
			double angle=i*Math.PI/8;
			int u=x+(int)Math.round(12*Math.cos(angle)),v=z+(int)Math.round(12*Math.sin(angle));
			c.box(u-1,37,v-1,u+1,39,v+1,Blocks.POLISHED_TUFF);
			c.box(u,40,v,u,49,v,BEAM);
			c.box(u-1,47,v-1,u+1,48,v+1,Blocks.STRIPPED_SPRUCE_WOOD);
			if(i%2==0) {
				c.box(u,42,v,u,43,v,TILE);
				c.put(u,44,v,c.lamp);
			}
		}
		course(x,41,z,12,13,Blocks.DARK_OAK_PLANKS);
		course(x,42,z,13,13,Blocks.DARK_OAK_SLAB);
		course(x,48,z,10,15,BEAM);
		for(int i=0;i<10;i++) {
			int r=16-i;
			course(x,49+i,z,r-2,r,i==0 || i==9 ? BEAM : i<4 ? TILE : Blocks.DYED_TERRACOTTA.red());
			course(x,50+i,z,r,r,Blocks.RED_NETHER_BRICK_SLAB);
			for(int s:SIDES) {
				c.stair(x+s*r,50+i,z,Blocks.DARK_OAK_STAIRS,s>0?Direction.WEST:Direction.EAST);
				c.stair(x,50+i,z+s*r,Blocks.DARK_OAK_STAIRS,s>0?Direction.NORTH:Direction.SOUTH);
			}
		}
		c.box(x,37,z,x,69,z,BEAM);
		c.box(x-7,57,z,x+7,58,z,BEAM);
		c.box(x,57,z-7,x,58,z+7,BEAM);
		for (int i=0;i<=13;i++) {
			int h=68-i/5, v=z+(int)Math.round(1.4*Math.sin(.47*i));
			for(int j=0;j<=6;j++) {
				if(i>10 && Math.abs(3-j)<i-10) continue;
				c.box(x+i,h-j,v,x+i,h-j,v+1,j==3 && i<7 || i==4 && j>0 && j<6?
						Blocks.WOOL.yellow() : i<8?Blocks.WOOL.red():Blocks.CONCRETE.red());
			}
		}
		c.put(x,70,z,GOLD);
	}

	// The roof of the old mint is now a citrus house. The axial ladder and two side aisles stay open.
	private void orangery() {
		if (!c.near(49,34,81,68)) return;
		for (int i=-12;i<=12;i++) {
			int x=65+i, d=Math.abs(i);
			int h=53-d*d/14;
			c.box(x,29,39,x,29,62,d==0?BRONZE:Blocks.QUARTZ_BRICKS);
			if (d>2) {
				c.box(x,30,40,x,31,40,Blocks.SMOOTH_SANDSTONE);
				c.box(x,30,60,x,31,60,Blocks.SMOOTH_SANDSTONE);
			}
			for(int z=37;z<=63;z++) {
				boolean truss=z==38 || z==44 || z==51 || z==58 || z==62;
				if (d==12 || d==0) {
					c.box(x,h-2,z,x,h,z,SLATE);
					c.put(x,h+1,z,d==0?Blocks.DARK_PRISMARINE_SLAB:Blocks.PRISMARINE_BRICK_SLAB);
				} else {
					Block skin=truss ? BRONZE : d>9 ? TEAL : d>7 ? JADE : Blocks.STAINED_GLASS.cyan();
					c.box(x,h-1,z,x,h,z,skin);
					if (truss) c.stair(x,h+1,z,Blocks.PRISMARINE_BRICK_STAIRS,i<0?Direction.EAST:Direction.WEST);
				}
			}
			if (d>10) continue;
			for (int z:new int[]{39,61}) {
				int bottom=d<3 && z==39?38:32;
				c.box(x,bottom,z,x,h-1,z,d%5==0 ? Blocks.QUARTZ_PILLAR : Blocks.STAINED_GLASS.orange());
				c.put(x,40,z,BRONZE);
				if (z==61) {
					c.box(x,h-2,62,x,h,63,TRIM);
					c.put(x,h+1,63,Blocks.QUARTZ_SLAB);
					if (d%5==0) c.box(x,30,62,x,h-2,62,BRONZE);
					else c.stair(x,32,62,Blocks.QUARTZ_STAIRS,Direction.NORTH);
				}
			}
		}
		for(int s:SIDES) {
			int x=65+s*10;
			for(int z : new int[]{39,44,51,58,61}) {
				c.box(x-1,30,z-1,x+1,34,z+1,Blocks.CUT_SANDSTONE);
				c.box(x,35,z,x,46,z,Blocks.QUARTZ_PILLAR);
				c.box(x-1,42,z-1,x+1,43,z+1,BRONZE);
				c.box(x,44,z,x+2*s,45,z,TEAL);
				pendant(x+2*s,43,z,4);
			}
			for(int z:new int[]{47,55}) {
				int u=65+s*6;
				c.box(u-2,30,z-2,u+2,31,z+2,Blocks.CUT_RED_SANDSTONE);
				c.box(u-1,31,z-1,u+1,31,z+1,Blocks.MOSS_BLOCK);
				c.box(u,32,z,u,38,z,Blocks.OAK_LOG);
				oval(Blocks.OAK_LEAVES,u,39,z,4,4,4);
				oval(Blocks.YELLOW_POPLAR_LEAVES,u+s,41,z+1,3,2,3);
				c.put(u,37,z+3,Blocks.SHROOMLIGHT);
			}
		}
		// Return the ladder's head hole after the terrace paving.
		c.state(65,29,43,Blocks.LADDER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.SOUTH));
		c.box(65,29,40,65,29,42,TRIM);
		c.box(64,29,44,66,29,58,Blocks.CUT_SANDSTONE);
		c.box(64,30,58,66,30,58,Blocks.SPRUCE_PLANKS);
		c.put(65,30,58,Blocks.CRAFTING_TABLE);
		c.put(66,31,58,Blocks.LANTERN);
		for(int i=-4;i<=4;i++) for(int j=-4;j<=4;j++) {
			int r=i*i+j*j;
			if(r>19)continue;
			c.put(65+i,44+j,62,r>=12?BRONZE:i==0||j==0?GOLD:Blocks.STAINED_GLASS.yellow());
			if(r<4)c.put(65+i,44+j,63,c.lamp);
		}
	}

	private void tracery(int x) {
		if (!c.near(x-12,35,x+12,46)) return;
		for(int y:new int[]{6,24}) {
			for(int i=-6;i<=6;i++) {
				int d=Math.abs(i), h=16-2*d, u=x+i;
				c.box(u,y-1,38,u,y,39,Blocks.CUT_SANDSTONE);
				if(d<=4) {
					c.box(u,y+1,37,u,y+h,37,i==0 || d==3 ? TRIM : Blocks.STAINED_GLASS.yellow());
					if(i!=0 && d!=3) {
						c.put(u,y+h-2,37,Blocks.STAINED_GLASS.orange());
						c.put(u,y+4,37,c.lamp);
					}
				}
				if(d==3 || d==6) c.box(u,y+1,38,u,y+h,38,Blocks.CHISELED_SANDSTONE);
				c.box(u,y+h,38,u,y+h+2,39,Blocks.SMOOTH_SANDSTONE);
				c.put(u,y+h+2,40,BRONZE);
				c.stair(u,y+h+3,39,Blocks.SANDSTONE_STAIRS,i>0?Direction.WEST:Direction.EAST);
				if(d<6)c.stair(u,y+h+4,39,Blocks.SANDSTONE_STAIRS,i>0?Direction.WEST:Direction.EAST);
				corbel(u,y-2,39,Blocks.SANDSTONE_STAIRS,Direction.NORTH);
			}
		}
		for(int s:SIDES) {
			int u=x+s*8;
			c.box(u-1,4,37,u+1,34,39,Blocks.CUT_SANDSTONE);
			c.box(u,1,38,u,11,41,Blocks.SANDSTONE);
			for(int y:new int[]{8,20,33}) {
				c.box(u-2,y,37,u+2,y,40,TRIM);
				c.box(u-1,y+1,38,u+1,y+1,39,BRONZE);
			}
			finial(u,35,38,10);
		}
		// Preserve both entry levels, including the original cantilevered balcony.
		c.box(x-3,1,37,x+3,8,39,Blocks.AIR);
		c.box(x-2,27,37,x+2,31,39,Blocks.AIR);
		c.box(x-3,26,37,x+3,26,39,Blocks.CUT_SANDSTONE);
	}

	// A suspended frame on the western belfry balances the clock across the nave.
	private void carillon() {
		if(!c.near(-49,28,-23,43)) return;
		for(int i=-8;i<=8;i++) {
			int h=71-i*i/9;
			c.box(-36+i,h,32,-36+i,h+1,36,BEAM);
			if(i%2==0) {
				int length=i<-4?7:i==0?10:i<6?6:4;
				c.box(-36+i,h-length,36,-36+i,h-1,36,BRONZE);
				c.put(-36+i,h-length,36,GOLD);
				c.put(-36+i,h-length-1,36,c.lamp);
			}
		}
		c.box(-36,71,33,-36,74,35,BEAM);
	}

	// A bowed tiled hood over each timber balcony. Brackets flare upward at the corners.
	private void gardenBalcony(int y,int z,int w) {
		if (!c.near(-w-3,z-6,w+3,z+7)) return;
		for (int i=-w-2;i<=w+2;i++) {
			int d=Math.abs(i);
			int up=Math.max(0,d-w+4);
			int eave=y+10+up*up/6+(y==78?-2:0);
			if (d<7) continue; // keep the centre bay and carved rose visible
			for (int j=0;j<=9;j++) {
				int h=eave+(9-j)*(9-j)/15;
				int v=z-5+j;
				boolean ridge=d==7 || d==w+2;
				c.box(i,h-1,v,i,h,v,ridge?BEAM:j>7?SLATE:TEAL);
				if (ridge) c.put(i,h+1,v,j==9 ? c.lamp : Blocks.SPRUCE_SLAB);
				else if (j==9) c.stair(i,h+1,v,Blocks.DARK_PRISMARINE_STAIRS,Direction.NORTH);
				else if (j<5) c.stair(i,h+1,v,Blocks.PRISMARINE_BRICK_STAIRS,Direction.NORTH);
			}
			if (d==8 || d==w-2) {
				c.box(i,y,z-1,i,eave-1,z-1,BEAM);
				c.box(i,y+3,z-1,i,y+4,z,OAK);
				c.box(i,eave-3,z-4,i,eave-2,z+3,Blocks.STRIPPED_SPRUCE_WOOD);
				corbel(i,eave-4,z+1,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
				pendant(i,eave-3,z+3,3);
			}
			if (d==w || d==7) {
				c.box(i,eave,z+4,i,eave+2,z+4,BEAM);
				c.put(i,eave+2,z+5,Blocks.OAK_SLAB);
			}
		}
	}

	// The sailors' balcony wraps three sides of the western bell tower. Its colour bands mark
	// the watch deck and the open doors from the stair tower land on the upper course.
	private void harbour() {
		if (!c.near(-65,-7,-27,35)) return;
		for (int s:SIDES) {
			for(int i=-10;i<=10;i++) {
				int x=-46+i, z=12+s*11;
				int a=Math.abs(i);
				int reach=6-Math.max(0,a-7);
				c.box(x,28,z,x,29,z+s*reach,SLATE);
				c.box(x,30,z,x,30,z+s*reach,Blocks.QUARTZ_BRICKS);
				c.box(x,31,z+2*s,x,35,z+4*s,Blocks.AIR);
				c.put(x,31,z+s*reach,Blocks.PRISMARINE_WALL);
				c.put(x,28,z+s*reach,JADE);
				corbel(x,27,z+s*reach,Blocks.PRISMARINE_BRICK_STAIRS,s>0?Direction.NORTH:Direction.SOUTH);
				if (a==4 || a==8) {
					c.box(x,24,z,x,27,z+s*2,Blocks.PRISMARINE_BRICKS);
					c.box(x,26,z,x,28,z+s*(reach-1),TRIM);
					c.box(x,31,z+s*reach,x,38,z+s*reach,Blocks.QUARTZ_PILLAR);
					c.put(x,33,z+s*reach,c.lamp);
					c.put(x,37,z+s*reach,BRONZE);
					c.box(x,38,z+s*2,x,39,z+s*reach,SLATE);
				}
				for(int j=0;j<=reach+1;j++) {
					int h=42-(j*2+1)/3;
					c.box(x,h-1,z+j*s,x,h,z+j*s,a==4 || a==9?SLATE:j<=2?JADE:TEAL);
					if (j==reach+1) c.put(x,h+1,z+j*s,Blocks.DARK_PRISMARINE_SLAB);
					else if(j%3!=0)c.stair(x,h+1,z+j*s,Blocks.DARK_PRISMARINE_STAIRS,s>0?Direction.NORTH:Direction.SOUTH);
				}
			}
			int v=12+17*s;
			c.box(-48,31,v,-44,31,v,Blocks.SPRUCE_PLANKS);
			c.put(-46,31,v,Blocks.CARTOGRAPHY_TABLE);
			c.put(-44,32,v,Blocks.LANTERN);
			c.box(-62,29,12+14*s,-56,30,12+14*s,SLATE);
		}
		c.box(-62,29,-2,-57,29,26,SLATE);
		c.box(-62,30,-2,-57,30,26,Blocks.QUARTZ_BRICKS);
		c.box(-62,31,-2,-62,31,26,Blocks.PRISMARINE_WALL);
		for(int z : new int[]{1,9,15,23}) {
			c.box(-63,25,z,-57,26,z,Blocks.PRISMARINE_BRICKS);
			c.box(-63,27,z,-57,28,z,TRIM);
			c.box(-62,31,z,-62,32,z,SLATE);
			c.put(-62,33,z,c.lamp);
		}
	}

	// The instrument pivots at the pair of cheeks. The flared brass lens points over the west wall.
	private void telescope() {
		if (!c.near(-85,12,-41,39)) return;
		int x=-56,z=24;
		course(x,51,z,0,7,Blocks.DEEPSLATE_BRICKS);
		course(x,52,z,0,6,BRONZE);
		course(x,53,z,0,5,Blocks.POLISHED_BLACKSTONE_BRICKS);
		for(int s:SIDES) {
			int b=z+4*s;
			c.box(x-3,54,b-1,x+3,64,b+1,Blocks.POLISHED_BLACKSTONE_BRICKS);
			c.box(x-1,54,b+s,x+1,64,b+s,BRONZE);
			oval(BRONZE,x,65,b,5,5,2);
			oval(Blocks.DEEPSLATE_TILES,x,65,b+s,4,4,2);
			oval(GOLD,x,65,b+3*s,2,2,1);
			c.put(x,65,b+4*s,c.lamp);
			c.box(x+6,51,z+6*s,x+9,51,z+6*s,BEAM);
			c.put(x+7,51,z+6*s,Blocks.CARTOGRAPHY_TABLE);
			c.put(x+9,52,z+6*s,Blocks.LANTERN);
		}
		for(int i=-11;i<=26;i++) {
			int u=x-i, v=65+(int)Math.round(.62*i);
			boolean band=i==-10 || i==-6 || i==4 || i==5 || i==13 || i==14 || i>=23;
			int r=(i<-6?1:i<0?2:i<13?3:i<23?4:5)+(band?1:0);
			for(int j=-r;j<=r;j++) {
				int h=chord(r,j);
				Block material=band?(i==4||i==13||i==24?GOLD:BRONZE)
						:i>14?Blocks.DYED_TERRACOTTA.blue():Blocks.DEEPSLATE_TILES;
				c.box(u,v-h,z+j,u,v+h,z+j,material);
				if (i==26 && Math.abs(j)<5) {
					int glass=chord(4,j);
					c.box(u,v-glass,z+j,u,v+glass,z+j,Blocks.STAINED_GLASS.lightBlue());
					c.box(u-1,v-glass,z+j,u-1,v+glass,z+j,c.glass);
					if(j==1)c.box(u-2,v+1,z+j,u-2,v+3,z+j,c.lamp);
				}
				if(!band && Math.abs(j)==r)c.put(u,v,z+j,JADE);
			}
		}
		// A low stepped platform gives the observer a view through the eyepiece.
		c.box(-49,51,21,-45,54,27,Blocks.TUFF_BRICKS);
		for(int j=0;j<4;j++) for(int u=-48;u<=-46;u++)
			c.stair(u,51+j,18+j,Blocks.POLISHED_TUFF_STAIRS,Direction.SOUTH);
		c.put(-45,55,25,Blocks.LECTERN);
		c.box(-54,51,17,-52,54,23,Blocks.AIR);
	}

	// The western end of the garden walk becomes an open-sided tea room beneath the pearly plum tiles.
	private void teaHouse() {
		if (!c.near(-82,17,-42,56)) return;
		int x=-61,z=33;
		c.box(x-12,0,z-10,x+12,0,z+10,Blocks.TUFF_BRICKS);
		c.box(x-11,1,z-9,x+11,1,z+9,Blocks.DARK_OAK_PLANKS);
		c.box(x-10,2,z-8,x+10,2,z+8,Blocks.CHERRY_PLANKS);
		c.box(x-11,3,z-9,x+11,16,z+9,Blocks.AIR);
		for(int s:SIDES) {
			for(int t:SIDES) {
				int u=x+9*s,v=z+7*t;
				c.box(u-1,2,v-1,u+1,4,v+1,Blocks.TUFF_BRICKS);
				c.box(u,5,v,u,18,v,BEAM);
				c.box(u-1,15,v-1,u+1,16,v+1,Blocks.STRIPPED_MANGROVE_WOOD);
				c.put(u,14,v,Blocks.CHERRY_PLANKS);
				c.box(u-3,17,v,u+3,18,v,BEAM);
				c.box(u,17,v-3,u,18,v+3,BEAM);
				pendant(u+2*s,16,v,4);
			}
			c.box(x-10,17,z+s*7,x+10,18,z+s*7,BEAM);
			c.box(x+s*9,17,z-8,x+s*9,18,z+8,BEAM);
			for(int i=-4;i<=4;i++) {
				int u=x+i;
				c.stair(u,1,z+s*10,Blocks.DARK_OAK_STAIRS,s>0?Direction.NORTH:Direction.SOUTH);
				c.stair(u,2,z+s*9,Blocks.CHERRY_STAIRS,s>0?Direction.NORTH:Direction.SOUTH);
			}
			for(int j=-6;j<=6;j++) {
				int u=x+9*s,v=z+j;
				c.box(u,3,v,u,4,v,BEAM);
				c.box(u,5,v,u,11,v,j%3==0?Blocks.STRIPPED_CHERRY_WOOD:Blocks.STAINED_GLASS.pink());
				c.box(u,12,v,u,16,v,Blocks.STRIPPED_SPRUCE_WOOD);
				c.put(u+s,5,v,j%3==0 ? Blocks.POTTED_ALLIUM : Blocks.CHERRY_SLAB);
				if(j%3==0) c.put(u+s,4,v,Blocks.CHERRY_PLANKS);
			}
		}
		for(int u=-15;u<=15;u++) for(int v=-13;v<=13;v++) {
			int d=Math.max(Math.abs(u)-2,Math.abs(v));
			int curl=Math.max(0,Math.abs(u)+Math.abs(v)-20);
			int h=19+Math.max(0,10-d)+curl*curl/12;
			boolean ridge=Math.abs(u)-2==Math.abs(v);
			Block tile=ridge || d==13 ? BEAM : d>10 ? Blocks.DEEPSLATE_TILES :
					d>5 ? Blocks.DYED_TERRACOTTA.purple() : Blocks.MANGROVE_PLANKS;
			c.box(x+u,h-2,z+v,x+u,h,z+v,tile);
			if (ridge) c.put(x+u,h+1,z+v,Blocks.CHERRY_SLAB);
			else if(d==13) c.put(x+u,h+1,z+v,Blocks.DARK_OAK_SLAB);
			else if(d<11 && d>1 && Math.abs(v)>Math.abs(u)-2)
				c.stair(x+u,h+1,z+v,Blocks.MANGROVE_STAIRS,v>0?Direction.NORTH:Direction.SOUTH);
		}
		c.box(x-3,30,z,x+3,30,z,BEAM);
		for(int s:SIDES) finial(x+3*s,31,z,4);
		c.box(x-5,3,z,x+5,3,z,Blocks.CHERRY_PLANKS);
		for(int i=-4;i<=4;i+=2) {
			c.put(x+i,4,z,i==0?Blocks.CAKE:Blocks.FLOWER_POT);
			for(int s:SIDES)c.stair(x+i,3,z+2*s,Blocks.SPRUCE_STAIRS,s>0?Direction.SOUTH:Direction.NORTH);
		}
		c.box(x-3,3,z-6,x+3,3,z-6,Blocks.STRIPPED_CHERRY_WOOD);
		c.put(x-3,3,z-6,Blocks.BARREL);
		c.put(x,3,z-6,Blocks.SMOKER);
		c.put(x-2,4,z-6,Blocks.POTTED_AZURE_BLUET);
		c.put(x+2,4,z-6,Blocks.LANTERN);
	}
}
