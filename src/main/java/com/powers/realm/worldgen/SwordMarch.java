package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.CrownLandmarks.SIDES;

/** Two sheltered footbridges on the cutwaters. At the city bank the decking
 * opens onto two stone landings either side of the old drawbridge chains. */
final class SwordMarch {
	private static final Block TIE=Blocks.STRIPPED_SPRUCE_WOOD, OAK=Blocks.DARK_OAK_WOOD;
	private static final Block CLASP=Blocks.CHISELED_COPPER.waxed().unaffected();
	private static final Block CAP=Blocks.POLISHED_ANDESITE_SLAB, RAIL=Blocks.COBBLESTONE;
	private static final Block ROOF=Blocks.COBBLESTONE_STAIRS, LIP=Blocks.STONE_BRICK_SLAB;
	private static final Block POST=Blocks.STRIPPED_DARK_OAK_LOG;

	private SwordMarch() {}

	static void paint(KingdomCanvas c) {
		if (c.near(-18,237,18,271)) {
			for (int sign:SIDES) {
				if (!c.near(sign<0?-18:4,237,sign<0?-4:18,271)) continue;
				landing(c,sign);
				walk(c,sign);
				gallery(new KingdomLot(c,8*sign,252,0),3,sign);
				gallery(new KingdomLot(c,8*sign,265,0),4,sign);
			}
			// Deliberately off the cart lane. People can ring it from any of the four sides.
			c.put(5,0,251,Blocks.GOLD_BLOCK);
			c.put(5,1,251,Blocks.BELL);
			for(int s:SIDES) {
				c.put(5+s,0,251,CLASP);
				c.put(5,0,251+s,Blocks.CUT_COPPER.waxed().unaffected());
				for (int d:SIDES) c.put(5+s,0,251+d,Blocks.STRIPPED_DARK_OAK_WOOD);
			}
		}
		if (c.near(-48,277,46,321)) pasture(c);
		if (c.near(-32,278,-6,309)) bivouac(c);
	}

	private static void landing(KingdomCanvas c,int s) {
		// The wider apron took the lamps out to the water. Remove the old
		// posts and four shutters, leaving the neighbouring draw chains intact.
		c.box(7*s,1,244,7*s,7,244,Blocks.AIR);
		c.box(7*s,6,243,7*s,6,245,Blocks.AIR);
		c.box(6*s,6,244,8*s,6,244,Blocks.AIR);
		for(int z=237;z<=247;z++) {
			int edge=Math.min(17,258-z);
			c.box(s*7,1,z,s*7,2,z,Blocks.AIR);
			if (z>=240) c.box(s*8,1,z,s*edge,2,z,Blocks.AIR);
			for(int u=7;u<=edge;u++) {
				int x=u*s;
				if (u>7) {
					// A stepped retaining wall below the stone apron, ending in a timber jetty.
					if(z<=242) {
						c.box(x,-5,z,x,-2,z,Blocks.TUFF_BRICKS);
						c.put(x,-1,z,Blocks.STONE_BRICKS);
					} else {
						c.put(x,-1,z,z==244 || u==edge ? OAK : TIE);
						if (u==edge || u==9 && z==244) c.box(x,-9,z,x,-2,z,POST);
					}
				}
				boolean trail=u==13 && z<=241 || z>=242 && u+z==254;
				c.put(x,0,z,trail ? Blocks.SMOOTH_SANDSTONE : z<242 ?
						u==edge ? Blocks.POLISHED_ANDESITE : Blocks.STONE_BRICKS :
						u==edge || z==244 ? OAK : Blocks.SPRUCE_PLANKS);
				if (z<=238 && (u==12 || u==14)) c.put(x,0,z,Blocks.CUT_COPPER.waxed().unaffected());
				if (z==237 && u==13) c.put(x,0,z,Blocks.POLISHED_BLACKSTONE);
			}
			c.put(edge*s,1,z,z<242?Blocks.STONE_BRICKS:RAIL);
			c.put(edge*s,2,z,CAP);
			if (z==241 || z==245) {
				c.put(edge*s,2,z,Blocks.CHISELED_STONE_BRICKS);
				c.put(edge*s,3,z,Blocks.LANTERN);
			}
		}
	}

	private static void walk(KingdomCanvas c,int s) {
		for(int z=248;z<=271;z++) {
			int edge=z<=269 ? 11 : 279-z;
			if (z!=258) c.box(7*s,1,z,edge*s,2,z,Blocks.AIR);
			// Leave the central lantern's octagonal base above the pier.
			if(z!=258) c.put(7*s,0,z,z%6==0 ? OAK : Blocks.SPRUCE_PLANKS);
			for(int u=8;u<=edge;u++) {
				int x=u*s;
				boolean tie=z==249 || z==255 || z==261 || z==269;
				c.put(x,0,z,u==edge || tie ? OAK : Blocks.DARK_OAK_PLANKS);
				c.put(x,-1,z,tie ? TIE : OAK);
				if(tie) {
					if(u==edge) c.box(x,-10,z,x,-2,z,POST);
					else c.put(x,-2,z,Blocks.SPRUCE_WOOD);
				}
			}
			c.put(edge*s,1,z,z==252 || z==265 ? Blocks.CHISELED_STONE_BRICKS : RAIL);
			c.put(edge*s,2,z,CAP);
			if (z==269) {
				c.put(10*s,1,z,RAIL);
				c.put(10*s,2,z,CAP);
			}
		}
	}

	private static void gallery(KingdomLot p,int half,int side) {
		if(!p.near(-4,-half-1,4,half+1)) return;
		for(int z=-half-1;z<=half+1;z++) {
			boolean gable=Math.abs(z)==half+1;
			p.put(0,9,z,TIE);
			p.put(0,10,z,Blocks.STONE_BRICKS);
			p.put(0,11,z,LIP);
			for(int s:SIDES) {
				p.put(3*s,6,z,OAK);
				for (int i=1;i<=4;i++) {
					int y=10-i;
					p.put(s*i,y-1,z,gable ? Blocks.POLISHED_ANDESITE : TIE);
					p.stair(s*i,y,z,gable?Blocks.STONE_BRICK_STAIRS:ROOF,s<0?Direction.EAST:Direction.WEST);
				}
				if (gable) {
					p.stair(s,8,z,Blocks.SPRUCE_STAIRS,s<0 ? Direction.EAST : Direction.WEST);
					p.corbel(2*s,6,z,Blocks.DARK_OAK_STAIRS,s<0 ? Direction.WEST : Direction.EAST);
					p.put(3*s,5,z,CLASP);
				}
			}
			if (gable) {
				p.put(0,9,z,CLASP);
				p.put(0,8,z,Blocks.OCHRE_FROGLIGHT);
				p.box(-1,7,z,1,7,z,TIE);
			}
		}
		for (int end:SIDES) {
			int z=end*half;
			p.box(-3,6,z,3,6,z,OAK);
			p.box(0,7,z,0,9,z,POST);
			for(int s:SIDES) {
				int x=3*s;
				p.box(x,1,z,x,2,z,Blocks.STONE_BRICKS);
				p.box(x,3,z,x,5,z,POST);
				p.put(x,5,z,CLASP);
				p.corbel(s*2,5,z,Blocks.SPRUCE_STAIRS,s<0?Direction.WEST:Direction.EAST);
				p.put(x,5,z-end,TIE);
				p.corbel(x,4,z-end,Blocks.DARK_OAK_STAIRS,end<0?Direction.NORTH:Direction.SOUTH);
				p.corbel(x,5,z-end*2,Blocks.DARK_OAK_STAIRS,end<0?Direction.NORTH:Direction.SOUTH);
				p.put(s,7,z,TIE);
				p.put(s*2,7,z,TIE);
				p.put(s,8,z,TIE);
			}
			p.hanging(0,5,z);
		}
		// The nearer span has a low signal window towards each bank. The
		// longer one has space to sit out a shower, bags under the eaves.
		p.box(-2,6,0,2,6,0,TIE);
		p.put(0,6,0,CLASP);
		p.put(0,7,0,POST);
		p.put(0,8,0,POST);
		if (half==3) {
			p.put(3*side,2,0,Blocks.POLISHED_ANDESITE);
			p.put(3*side,3,0,Blocks.LANTERN);
			for (int s:SIDES) {
				p.put(3*side,5,s,Blocks.WOOL.yellow());
				p.put(3*side,4,s,Blocks.WOOL.white());
			}
		} else {
			int x=2*side;
			for (int z=-1;z<=1;z++) p.stair(x,1,z,Blocks.SPRUCE_STAIRS,side<0?Direction.WEST:Direction.EAST);
			p.put(x,1,2*side,Blocks.DARK_OAK_SLAB);
			p.put(x,1,-2*side,Blocks.BARREL);
			p.put(x,2,-2*side,side<0?Blocks.POTTED_DANDELION:Blocks.LANTERN);
		}
	}

	// Across the road a pair of broken field walls curve towards the lone oak.
	// The pasture follows the existing ground all the way down to the backwater.
	private static void pasture(KingdomCanvas c) {
		drift(c,-36,283,10,4,Blocks.OXEYE_DAISY);
		drift(c,-11,285,3,4,Blocks.DANDELION);
		drift(c,-32,312,11,5,Blocks.AZURE_BLUET);
		drift(c,-17,311,6,3,Blocks.DANDELION);
		drift(c,17,286,9,4,Blocks.DANDELION);
		drift(c,28,291,8,5,Blocks.OXEYE_DAISY);
		drift(c,38,300,7,6,Blocks.AZURE_BLUET);
		drift(c,19,314,9,6,Blocks.OXEYE_DAISY);
		for (int x=Math.max(12,c.minX);x<=Math.min(35,c.minX+15);x++) {
			if (x>19 && x<25) continue;
			int z=x<17 ? 286 : x<28 ? 287+(x-17)/3 : 291+(x-28)/2;
			if (!c.near(x,z,x,z)) continue;
			int y=SunspireMeadow.ground(x,z,0);
			if (y<0) continue;
			c.put(x,y,z,Blocks.MOSSY_COBBLESTONE);
			if (x==12 || x==35 || x==27) c.put(x,y+1,z,Blocks.COBBLESTONE_SLAB);
			else {
				c.put(x,y+1,z,x<16 || x>31 ? Blocks.MOSSY_COBBLESTONE : RAIL);
				if (x==19 || x==25) c.put(x,y+2,z,Blocks.MOSSY_COBBLESTONE_SLAB);
				if (x==15 || x==29 || x==30) c.put(x,y+2,z,Blocks.OAK_LEAVES);
			}
		}
	}

	private static void drift(KingdomCanvas c,int cx,int cz,int width,int depth,Block flower) {
		if (!c.near(cx-width,cz-depth,cx+width,cz+depth)) return;
		for (int x=Math.max(c.minX,cx-width);x<=Math.min(c.minX+15,cx+width);x++) {
			for (int z=Math.max(c.minZ,cz-depth);z<=Math.min(c.minZ+15,cz+depth);z++) {
				double u=(x-cx)/(double)width,v=(z-cz)/(double)depth-.3*u;
				double cover=1-u*u-v*v+.45*RealmLandscape.noise(x,z,3);
				int seed=RealmLandscape.hash(x,z);
				if (cover<=.18 || seed%7==0) continue;
				int y=SunspireMeadow.ground(x,z,0);
				if (y< -1) continue;
				Block sprig=y<0 ? seed%6==0 ? Blocks.FIREFLY_BUSH : Blocks.FERN :
						cover<.56 ? Blocks.SHORT_GRASS : cover>.83 ? Blocks.BUSH : flower;
				c.put(x,y+1,z,sprig);
			}
		}
	}

	// Low tents pitch in the dry hollow west of the road. Only the occupied bank
	// is graded. The poplar and the stream behind the field kitchen keep their banks.
	private static void bivouac(KingdomCanvas c) {
		for(int x=Math.max(-31,c.minX);x<=Math.min(-6,c.minX+15);x++) {
			int trail=x>-10 ? 292 : x>-14 ? 291 : x>-18 ? 292 : x>-22 ? 294 : 295;
			for(int z=Math.max(279,c.minZ);z<=Math.min(307,c.minZ+15);z++) {
				boolean path=Math.abs(z-trail)<=1;
				boolean yard=x>=-25 && x<=-14 && z>=280 && z<=291
						|| x>=-21 && x<=-11 && z>=294 && z<=307
						|| x>=-25 && x<=-15 && z>=290 && z<=298;
				boolean cook=x<=-24 && z>=291 && z<=301;
				if(!path && !yard && !cook) continue;
				int y=x<=-25 && z>=291 ? 0 : x>=-12 && z<=294 ? 2 : 1;
				c.box(x,-1,z,x,y-1,z,Blocks.DIRT);
				c.box(x,y+1,z,x,5,z,Blocks.AIR);
				boolean fork=x>=-21 && x<=-19 && z>=289 && z<=293
						|| x>=-17 && x<=-15 && z>=293 && z<=297;
				if (path && (x==-13 || x==-25)) {
					c.put(x,y,z,Blocks.ANDESITE);
					c.stair(x,y+1,z,Blocks.COBBLESTONE_STAIRS,Direction.EAST);
				} else if (path || fork) {
					int patch=RealmLandscape.hash(x,z)%7;
					c.put(x,y,z,patch<2 ? Blocks.ANDESITE : patch<4 ? Blocks.GRAVEL : Blocks.COBBLESTONE);
				} else c.put(x,y,z,Blocks.GRASS_BLOCK);
			}
		}
		tent(new KingdomLot(c,-20,285,0),true);
		tent(new KingdomLot(c,-16,302,2),false);
		kitchen(new KingdomLot(c,-28,295,3));
		c.put(-21,2,291,Blocks.LANTERN);
		c.put(-22,2,291,Blocks.BARREL);
		c.put(-23,2,291,Blocks.HAY_BLOCK);
		c.put(-17,2,290,Blocks.POPPY);
		c.put(-18,2,290,Blocks.SHORT_GRASS);
		c.put(-20,2,297,Blocks.OXEYE_DAISY);
		c.put(-19,2,297,Blocks.SHORT_GRASS);
		c.put(-19,2,298,Blocks.HAY_BLOCK);
		// A folded tarpaulin and two feed sacks beside the first stair.
		c.put(-14,2,289,Blocks.HAY_BLOCK);
		c.put(-15,2,289,Blocks.BARREL);
		c.put(-14,3,289,Blocks.CARPET.white());
		c.put(-15,3,289,Blocks.CARPET.yellow());
		c.put(-15,2,290,Blocks.DANDELION);
		c.put(-24,2,297,Blocks.BUSH);
		c.put(-23,2,297,Blocks.OXEYE_DAISY);
		c.put(-24,2,298,Blocks.FERN);
	}

	private static void tent(KingdomLot p,boolean map) {
		if(!p.near(-5,-5,5,5)) return;
		// The scout's spare canvas is patched with the same yellow cloth as the standards.
		for(int z=-4;z<=4;z++) for(int x=-4;x<=4;x++) {
			int h=8-Math.abs(x);
			boolean hem=Math.abs(z)==4 || x==-3 && !map && z>-2 && z<2 || x==3 && map && (z==-1 || z==0);
			Block cloth=hem ? Blocks.WOOL.yellow() : Blocks.WOOL.white();
			p.put(x,h,z,cloth);
			if (x!=0 && !hem) p.stair(x,h+1,z,Blocks.SMOOTH_QUARTZ_STAIRS,x<0?Direction.EAST:Direction.WEST);
			else if (x!=0) p.put(x,h+1,z,cloth);
			if (z==-4 || Math.abs(x)==4 || z==4 && Math.abs(x)>=3)
				p.box(x,2,z,x,h-1,z,Blocks.WOOL.white());
		}
		for(int s:SIDES) {
			p.box(s*2,2,3,s*2,5,3,Blocks.SPRUCE_FENCE);
			p.put(s*2,6,3,POST);
			p.box(s*2,2,-3,s*2,5,-3,POST);
			p.box(s*2,6,-3,s*2,6,3,TIE);
			p.put(s*4,2,5,Blocks.SPRUCE_FENCE);
			p.put(s*4,3,5,Blocks.SPRUCE_SLAB);
			p.shutter(s*3,3,5,Blocks.SPRUCE_TRAPDOOR);
			p.put(s*3,4,4,Blocks.WOOL.yellow());
			p.corbel(s,6,3,Blocks.SPRUCE_STAIRS,s<0?Direction.WEST:Direction.EAST);
			p.put(s*2,5,2,TIE);
			p.corbel(s*2,4,2,Blocks.DARK_OAK_STAIRS,Direction.SOUTH);
			// The lower pole and peg anchor the canvas on either side of the repair.
			for (int z:new int[]{-3,3}) {
				p.box(s*4,2,z,s*4,3,z,TIE);
				p.put(s*5,2,z,Blocks.SPRUCE_FENCE);
				p.stair(s*5,3,z,Blocks.SPRUCE_STAIRS,s<0?Direction.EAST:Direction.WEST);
			}
			p.put(s*2,1,5,Blocks.COARSE_DIRT);
		}
		p.box(0,7,-4,0,7,5,OAK);
		p.hanging(0,6,5);
		p.box(0,5,0,0,6,0,Blocks.IRON_CHAIN);
		p.hanging(0,4,0);
		p.box(-3,1,-3,3,1,3,Blocks.SPRUCE_PLANKS);
		// A woven runner is flush with the boards so either entrance stays level.
		for (int z=-1;z<=2;z++) {
			boolean stripe=z==-1 || z==2;
			p.box(-1,1,z,1,1,z,stripe ? Blocks.WOOL.white() : map ? Blocks.WOOL.yellow() : Blocks.WOOL.lightGray());
			if (stripe) p.put(0,1,z,Blocks.WOOL.yellow());
		}
		p.box(-1,1,4,1,1,4,TIE);
		p.box(-1,5,-3,1,5,-3,Blocks.DARK_OAK_SLAB);
		p.box(-1,4,-3,1,4,-3,Blocks.STRIPPED_BIRCH_WOOD);
		p.put(0,4,-3,map?Blocks.GLAZED_TERRACOTTA.yellow():Blocks.WOOL.yellow());
		int work=map?5:-5;
		p.box(work,2,-1,work,2,1,Blocks.SPRUCE_PLANKS);
		p.put(work,3,-1,map ? Blocks.FLOWER_POT : Blocks.POTTED_FERN);
		p.put(work,3,0,Blocks.CARPET.white());
		p.put(work,3,1,map ? Blocks.POTTED_DANDELION : Blocks.CARPET.yellow());
		if(map) {
			p.box(-1,2,-3,1,2,-3,Blocks.STRIPPED_OAK_WOOD);
			p.put(-1,3,-3,Blocks.POTTED_DANDELION);
			p.workstation(1,2,-3,Blocks.CARTOGRAPHY_TABLE);
			p.workstation(0,2,-2,Blocks.LECTERN);
			p.stair(2,2,0,Blocks.SPRUCE_STAIRS,Direction.EAST);
			p.workstation(-3,2,0,Blocks.BARREL);
			p.put(-3,3,0,Blocks.LANTERN);
			p.box(-3,2,-2,-3,3,-1,Blocks.BOOKSHELF);
			p.put(0,3,-3,Blocks.CARPET.lightBlue());
			p.put(1,3,-3,Blocks.CARPET.white());
			p.put(2,2,-2,Blocks.BARREL);
			p.put(2,3,-2,Blocks.POTTED_AZURE_BLUET);
			p.workstation(3,2,1,Blocks.FLETCHING_TABLE);
			p.put(3,2,2,Blocks.SPRUCE_SLAB);
			p.stair(-2,2,1,Blocks.SPRUCE_STAIRS,Direction.WEST);
		} else {
			for (int s:SIDES) {
				p.box(s*2,2,-1,s*2,2,0,Blocks.STRIPPED_SPRUCE_WOOD);
				p.put(s*2,2,-2,Blocks.WOOL.white());
				p.put(s*2,3,-1,Blocks.CARPET.white());
				p.put(s*2,3,0,Blocks.CARPET.yellow());
				p.shutter(s*2,2,1,Blocks.SPRUCE_TRAPDOOR);
			}
			p.workstation(-1,2,-3,Blocks.BARREL);
			p.put(-1,3,-3,Blocks.POTTED_FERN);
			p.put(0,2,-3,Blocks.BOOKSHELF);
			p.put(0,3,-3,Blocks.BREWING_STAND);
			p.put(1,2,-3,Blocks.WATER_CAULDRON);
			p.put(-3,2,2,Blocks.HAY_BLOCK);
			p.workstation(3,2,2,Blocks.BARREL);
			p.put(3,3,2,Blocks.FLOWER_POT);
		}
	}

	private static void kitchen(KingdomLot p) {
		p.box(-3,0,-2,3,0,1,Blocks.SPRUCE_PLANKS);
		for(int x=-3;x<=3;x++) {
			int top=5-Math.abs(x)/2;
			p.box(x,top,-3,x,top,2,Blocks.WOOL.yellow());
			if (Math.abs(x)==2) p.box(x,top+1,-3,x,top+1,2,Blocks.WOOL.white());
		}
		for(int x:SIDES) {
			p.box(3*x,1,-2,3*x,3,-2,POST);
			p.box(3*x,1,1,3*x,3,1,POST);
			p.box(3*x,3,-1,3*x,3,0,TIE);
			p.corbel(2*x,3,1,Blocks.SPRUCE_STAIRS,x<0?Direction.WEST:Direction.EAST);
		}
		p.box(-3,4,-2,3,4,-2,TIE);
		p.box(-2,1,-2,2,1,-2,Blocks.OAK_PLANKS);
		p.workstation(-1,1,-2,Blocks.SMOKER);
		p.put(1,2,-2,Blocks.CAKE);
		p.put(2,2,-2,Blocks.POTTED_OXEYE_DAISY);
		p.put(-2,2,-2,Blocks.LANTERN);
		p.put(2,1,1,Blocks.HAY_BLOCK);
		p.put(0,2,-2,Blocks.FLOWER_POT);
		p.box(-1,2,-2,-1,6,-2,Blocks.BRICKS);
		p.put(-1,7,-2,Blocks.BRICK_SLAB);
		p.workstation(-2,1,0,Blocks.BARREL);
		p.put(-2,2,0,Blocks.CARPET.white());
		p.hanging(1,4,1);
	}
}
