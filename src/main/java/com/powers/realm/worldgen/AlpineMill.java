package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Three ranges meet at the stair turret. The flour goes east, the wagons go south. */
final class AlpineMill {
	static final int[] SIGNS={-1,1};
	static final Block OAK=Blocks.STRIPPED_OAK_WOOD, BEAM=Blocks.STRIPPED_SPRUCE_WOOD;
	static final Block DARK=Blocks.DARK_OAK_WOOD, BOARD=Blocks.SPRUCE_PLANKS;
	static final Block WHITE=Blocks.SMOOTH_QUARTZ, CREAM=Blocks.CALCITE, TRIM=Blocks.POLISHED_TUFF;
	static final Block STONE=Blocks.TUFF_BRICKS, RIB=Blocks.DEEPSLATE_TILES, CAP=Blocks.DEEPSLATE_TILE_SLAB;
	static final Block TILE=Blocks.DYED_TERRACOTTA.orange(), COPPER=Blocks.CUT_COPPER.waxed().unaffected();
	static final Block BLOOM=Blocks.OCHRE_FROGLIGHT, BRACE=Blocks.DARK_OAK_STAIRS;
	static final Block PINK=Blocks.STAINED_GLASS.pink(), CORAL=Blocks.STAINED_GLASS.red();

	private AlpineMill() {}

	static boolean terrain(KingdomCanvas c,int x,int z,int y,int seed) {
		return AlpineHarvest.terrain(c,x,z,y,seed);
	}

	static void paint(KingdomCanvas raw) {
		AlpineHarvest.paint(raw);
		if (!raw.near(-393,-292,-313,-254)) return;
		var c=new KingdomCanvas(0,raw.minX+353,raw.minZ+273,(x,y,z,s)->raw.state(x-353,y+32,z-273,s));
		var axis=new KingdomLot(c,0,0,0);
		arcade(axis.at(0,0,3),40,7);
		arcade(axis.at(0,0,1),18,6);
		arcade(axis,19,7);
		if (c.near(10,-19,34,-5)) granary(axis.at(22,-12,0));
		if (c.near(-10,-10,10,10)) tower(c,axis);
		if (c.near(-40,-14,-14,15))
			ScarletSails.paint(new KingdomCanvas(0,c.minX+27,c.minZ,(x,y,z,s)->c.state(x-27,y,z,s)));
		if (c.near(-37,8,-8,18)) loading(axis.at(-27,0,0));
		if (c.near(7,7,37,18)) yard(axis);
		MillRegistry.paint(axis);
	}

	private static void loading(KingdomLot p) {
		// Barrows leave a curved track under the south window. A small shelter
		// for dry sacks sits off to one side of the sail's sweep.
		for (int x=-9;x<=18;x++) {
			int v=13+(x*x)/78;
			for (int z=-1;z<=1;z++) p.put(x,0,z+v,RealmLandscape.hash(x,z)%3==0
					?Blocks.COARSE_DIRT:Blocks.GRAVEL);
		}
		for (int s:SIGNS) {
			p.box(6*s,1,11,8*s,1,11,Blocks.OAK_LEAVES);
			p.box(7*s,1,10,8*s,1,10,Blocks.FLOWERING_AZALEA_LEAVES);
			p.put(6*s,2,11,Blocks.FLOWERING_AZALEA_LEAVES);
		}
		p.box(11,0,8,18,0,13,TRIM);
		for (int x:new int[]{11,18}) {
			p.box(x,1,8,x,6,8,BEAM);
			p.box(x,1,13,x,4,13,BEAM);
			p.box(x,4,8,x,4,13,DARK);
		}
		p.box(11,4,13,18,4,13,OAK);
		p.hanging(12,3,13);
		for (int z=8;z<=13;z++) {
			int y=5+(13-z)/2;
			p.box(10,y,z,19,y,z,Blocks.BRICKS);
			if (z%2==0) p.box(10,y+1,z,19,y+1,z,Blocks.BRICK_SLAB);
		}
		p.box(12,1,9,14,2,10,Blocks.HAY_BLOCK);
		p.box(12,3,9,13,3,9,Blocks.HAY_BLOCK);
		p.put(15,1,9,Blocks.BARREL);
		p.put(17,1,10,Blocks.BARREL);
		p.put(17,1,11,Blocks.COMPOSTER);
	}

	private static void arcade(KingdomLot p,int end,int bay) {
		if (!p.near(-6,7,6,end)) return;
		for (int v=7;v<=end;v++) {
			p.box(-5,0,v,5,0,v,STONE);
			p.box(-3,0,v,3,0,v,Blocks.POLISHED_DIORITE);
			p.box(-1,0,v,1,0,v,v%bay==2 ? Blocks.CUT_SANDSTONE : Blocks.SMOOTH_SANDSTONE);
			boolean post=v>=9 && (v-9)%bay==0;
			for (int s:SIGNS) {
				int x=4*s;
				p.put(x,7,v,DARK);
				p.put(x,8,v,BEAM);
				p.put(5*s,7,v,RIB);
				p.put(6*s,7,v,CAP);
				if (!post) continue;
				p.box(x,1,v,x,2,v,STONE);
				p.box(x,3,v,x,6,v,WHITE);
				p.put(x,6,v,OAK);
				p.put(5*s,1,v,TRIM);
				p.corbel(5*s,6,v,BRACE,s>0?Direction.WEST:Direction.EAST);
				p.corbel(3*s,6,v,BRACE,s>0?Direction.EAST:Direction.WEST);
				for (int d:SIGNS) {
					p.corbel(x,6,v+d,BRACE,d>0?Direction.NORTH:Direction.SOUTH);
					p.stair(x,1,v+d,Blocks.TUFF_BRICK_STAIRS,d>0?Direction.NORTH:Direction.SOUTH);
				}
			}
			if (post) {
				p.box(-3,7,v,3,7,v,BEAM);
				p.put(0,6,v,Blocks.IRON_CHAIN);
				p.hanging(0,5,v);
			}
			for (int x=-5;x<=5;x++) {
				int e=5-Math.abs(x),tip=end-v,t=Math.min(e,tip);
				int y=8+t;
				if (tip==e || t==5) {
					p.put(x,y,v,RIB);
					p.put(x,y+1,v,CAP);
				} else {
					p.put(x,y-1,v,Blocks.BRICKS);
					p.stair(x,y,v,Blocks.BRICK_STAIRS,e<tip ?
							(x>0?Direction.WEST:Direction.EAST):Direction.NORTH);
				}
			}
		}
	}

	// An octagonal wall is one continuous skin, including its diagonal piers.
	static void course(KingdomCanvas c,int radius,int bottom,int top,Block b,boolean fill) {
		int bevel=radius+(radius+1)/2;
		for (int x=Math.max(-radius,c.minX);x<=Math.min(radius,c.minX+15);x++) {
			int depth=Math.min(radius,bevel-Math.abs(x));
			if (fill || Math.abs(x)==radius) c.box(x,bottom,-depth,x,top,depth,b);
			else for (int s:SIGNS) c.box(x,bottom,s*depth,x,top,s*depth,b);
		}
	}

	static void bonnet(KingdomCanvas c,int y,int radius) {
		for (int i=0;i<radius;i++) {
			int w=radius-i;
			course(c,w,y+i-1,y+i-1,i==0 ? DARK : TILE,false);
			course(c,w,y+i,y+i,i==0 || i==radius-1 ? RIB : i%3==0 ? COPPER : TILE,false);
			for (int s:SIGNS) for (int d:SIGNS) {
				int b=(w+1)/2;
				c.put(w*s,y+i,b*d,RIB);
				c.put(b*s,y+i,w*d,RIB);
				if (i==0) c.put(w*s,y+i+1,b*d,CAP);
			}
		}
		c.box(0,y+radius-1,0,0,y+radius+1,0,RIB);
		c.put(0,y+radius+2,0,Blocks.GOLD_BLOCK);
		c.box(0,y+radius+3,0,0,y+radius+5,0,Blocks.IRON_BARS);
	}

	private static void tower(KingdomCanvas c,KingdomLot axis) {
		course(c,8,0,0,Blocks.POLISHED_DIORITE,true);
		course(c,8,1,2,STONE,false);
		course(c,8,3,7,CREAM,false);
		course(c,8,8,9,DARK,false);
		course(c,8,9,9,BOARD,true);
		course(c,8,10,16,WHITE,false);
		course(c,8,17,17,BEAM,false);
		course(c,9,18,18,BOARD,true);
		for (int side=0;side<4;side++) {
			var p=axis.at(0,0,side);
			for (int d:SIGNS) {
				p.box(d*4,1,8,d*4,17,8,BEAM);
				p.box(d*4,1,9,d*4,2,9,TRIM);
				p.box(d*3,1,8,d*3,6,8,WHITE);
				p.box(d*3,7,8,d*3,8,8,BEAM);
				p.corbel(d*2,6,8,BRACE,d<0?Direction.WEST:Direction.EAST);
				p.box(d*4,15,9,d*4,17,9,DARK);
				p.box(d*3,10,9,d*3,11,9,DARK);
				p.put(d*4,14,9,COPPER);
			}
			if (side!=2) p.box(-2,1,8,2,5,8,Blocks.AIR);
			else {
				p.box(-2,3,8,2,5,8,PINK);
				p.box(0,3,8,0,5,8,OAK);
			}
			p.box(-1,6,8,1,6,8,OAK);
			p.box(-2,11,8,2,15,8,PINK);
			p.box(-2,15,8,2,15,8,CORAL);
			p.box(-2,10,9,2,10,9,OAK);
			p.box(-3,16,9,3,16,9,BEAM);
			p.box(0,11,8,0,15,8,OAK);
			p.put(0,16,9,BLOOM);
			for (int d:SIGNS) for (int y=12;y<=15;y++) p.shutter(3*d,y,9,Blocks.SPRUCE_TRAPDOOR);
			p.box(6,1,6,6,18,6,TRIM);
			p.box(6,4,6,6,15,6,Blocks.QUARTZ_PILLAR);
			p.put(6,10,6,COPPER);
			p.put(6,16,6,BLOOM);
		}
		c.box(-4,9,-5,4,9,-4,Blocks.AIR);
		for (int i=0;i<9;i++) {
			for (int z=-5;z<=-4;z++) {
				c.put(4-i,i,z,BEAM);
				c.stair(4-i,i+1,z,Blocks.SPRUCE_STAIRS,Direction.WEST);
			}
			if (i>=2) c.put(4-i,i+1,-3,DARK);
		}
		for (int x=-4;x<=4;x++) {
			axis.across(x,10,-3,Blocks.DARK_OAK_FENCE);
			axis.across(x,10,-6,Blocks.DARK_OAK_FENCE);
		}
		c.box(5,10,-5,5,10,-4,DARK);
		for (int x:new int[]{-4,4}) {
			c.put(x,10,-3,DARK);
			c.put(x,11,-3,Blocks.LANTERN);
			c.box(x,10,3,x,11,5,Blocks.BOOKSHELF);
		}
		for (int i=0;i<2;i++) {
			int y=i==0 ? 8 : 17;
			c.box(-2,y,0,2,y,0,DARK);
			c.box(0,y,-2,0,y,2,DARK);
			for (int s:SIGNS) {
				axis.hanging(2*s,y-1,0);
				axis.hanging(0,y-1,2*s);
			}
		}
		c.put(0,0,0,Blocks.CHISELED_SANDSTONE);
		c.box(-2,10,4,2,10,4,BEAM);
		c.put(0,10,4,Blocks.CARTOGRAPHY_TABLE);
		c.put(2,11,4,Blocks.POTTED_RED_TULIP);
		c.put(-2,11,4,Blocks.LANTERN);
		axis.stair(0,10,3,BRACE,Direction.NORTH);
		bonnet(c,19,10);
	}

	private static void granary(KingdomLot p) {
		p.box(-10,0,-5,10,0,5,BOARD);
		for (int s:SIGNS) {
			p.box(-10,1,5*s,10,8,5*s,CREAM);
			p.box(10*s,1,-5,10*s,8,5,WHITE);
			p.box(-10,1,5*s,10,1,5*s,STONE);
			p.box(10*s,1,-5,10*s,1,5,STONE);
			p.box(-11,8,s*6,11,8,s*6,DARK);
			for (int x=-10;x<=10;x+=5) {
				p.box(x,1,5*s,x,8,5*s,BEAM);
				if (x==10) continue;
				p.box(x+2,3,5*s,x+3,6,5*s,PINK);
				p.box(x+2,5,5*s,x+3,5,5*s,OAK);
			}
			for (int j=0;j<=6;j++) {
				int r=6-j;
				p.box(-10,8+j,s*r,10,8+j,s*r,TILE);
				p.box(-11,8+j,s*r,-11,9+j,s*r,RIB);
				p.box(11,8+j,s*r,11,9+j,s*r,RIB);
				if (r>0) for (int x=-10;x<=10;x++)
					p.stair(x,9+j,s*r,Blocks.ACACIA_STAIRS,s<0?Direction.SOUTH:Direction.NORTH);
				p.box(s*10,8+j,-r,s*10,8+j,r,r<=1?DARK:BEAM);
			}
			p.box(10*s,9,-1,10*s,11,1,PINK);
			p.box(10*s,9,0,10*s,11,0,OAK);
			p.box(10*s,3,-2,10*s,5,2,Blocks.STAINED_GLASS.orange());
		}
		p.box(-11,15,0,11,15,0,RIB);
		p.box(-12,16,0,12,16,0,CAP);
		p.box(-3,1,5,-1,5,5,Blocks.AIR);
		p.box(-4,6,5,0,6,5,DARK);
		for (int x=-5;x<=5;x+=5) {
			p.box(x,8,-5,x,8,5,BEAM);
			p.box(x,6,0,x,7,0,Blocks.IRON_CHAIN);
			p.hanging(x,5,0);
		}
		// The threshing floor, bundled sheaves, the tally man's counter.
		for (int x:new int[]{-9,-8,-6,-5,2,3}) {
			p.box(x,1,-4,x,2,-3,Blocks.HAY_BLOCK);
			p.put(x,3,-4,Blocks.HAY_BLOCK);
			p.put(x,1,-2,Blocks.HAY_BLOCK);
		}
		p.box(-9,1,3,-6,2,4,Blocks.BARREL);
		p.box(6,1,-2,6,1,3,BEAM);
		p.put(6,1,-1,Blocks.CRAFTING_TABLE);
		p.put(6,2,2,Blocks.LANTERN);
		p.put(8,1,3,Blocks.CHEST);
		p.put(8,1,2,Blocks.BARREL);
		p.put(8,1,-3,Blocks.COMPOSTER);
		p.workstation(2,1,4,Blocks.GRINDSTONE);
	}

	private static void yard(KingdomLot p) {
		p.box(10,0,9,34,0,16,Blocks.COARSE_DIRT);
		for (int x:new int[]{10,18,26,34}) {
			p.box(x,1,9,x,2,9,BEAM);
			p.put(x,3,9,x==10 || x==34?Blocks.LANTERN:Blocks.SPRUCE_SLAB);
		}
		for (int x=11;x<34;x++) if ((x-10)%8!=0 && (x<20 || x>23))
			p.across(x,1,9,Blocks.SPRUCE_FENCE);
		for (int x:new int[]{12,13,14,16,29,30,31}) {
			p.box(x,1,11,x,2,13,Blocks.HAY_BLOCK);
			p.put(x,3,12,Blocks.HAY_BLOCK);
		}
		p.box(23,2,12,26,2,14,BOARD);
		for (int x:new int[]{23,26}) for (int z:new int[]{12,14}) p.workstation(x,1,z,Blocks.GRINDSTONE);
		for (int x=18;x<=22;x++) for (int z:new int[]{12,14}) p.across(x,2,z,Blocks.SPRUCE_FENCE);
		p.box(24,3,12,26,3,14,Blocks.HAY_BLOCK);
		p.put(24,4,13,Blocks.HAY_BLOCK);
	}
}
