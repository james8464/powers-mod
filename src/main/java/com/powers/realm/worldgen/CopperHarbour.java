package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.powers.realm.worldgen.RealmLandscape.noise;

/** West of Coppercross's north bridge. The cut, the quay and the offshore garden
 * are all part of the terrain pass, including the sea floor under the cutter. */
final class CopperHarbour {
	private static final int QUAY=5;
	private CopperHarbour() {}

	static boolean reserved(int x,int z) {
		return x<=-6 && x>=-273 && z<=-277 && z>=-379;
	}

	private static int ramp(int n,int run,int rise) {
		return (Math.clamp(n,0,run)*rise+run/2)/run;
	}

	// The climb and the turns alternate. No diagonal stair lips at either landing.
	private static int street(int u) {
		int start=OuterWards.streetHeight(1,2,285);
		return start+ramp(u-7,8,6-start)+ramp(u-21,12,5)-ramp(u-66,20,6);
	}

	private static int bend(int u) {
		return 285+ramp(u-33,13,6)+ramp(u-56,9,6)-ramp(u-115,11,8)+ramp(u-158,27,11);
	}

	private static double box(int u,int d,int a,int b,int m,int n) {
		return Math.max(Math.max(a-u,u-b),Math.max(m-d,d-n));
	}

	private static double ease(double t) {
		t=Math.clamp(t,0,1);
		return t*t*(3-2*t);
	}

	private static double inlet(int u,int d,double surf) {
		// Narrow in the east behind the fish hall, opening into a deeper roadstead.
		double north=357+11*ease((u-130)/38.)+surf*6;
		double south=305+surf*6+24*ease((145-u)/24.0);
		double shore=Math.min(Math.min(d-south,north-d),Math.min(u-82+surf*6,249-u+surf*11));
		double cut=Math.min(shore,Math.hypot(u-201,d-341)-14+surf*2);
		return Math.max(cut,Math.min(10,Math.min(d-308,362-d))-Math.max(0,Math.abs(u-161)-9));
	}

	static boolean terrain(KingdomCanvas c,int x,int z,int wild,int seed) {
		if (!reserved(x,z)) return false;
		int u=-x,d=-z;
		double surf=noise(x,z,12)+.45*noise(x,z,5);
		double water=inlet(u,d,surf);
		int road=street(u),axis=bend(u);
		double lane=Math.max(Math.abs(d-axis)-4,u-206);
		// A front apron runs the full length of each working building.
		double apron=Math.min(box(u,d,38,64,290,329),box(u,d,89,121,297,329));
		apron=Math.min(apron,box(u,d,124,147,289,312));
		apron=Math.min(apron,box(u,d,149,153,289,302));
		apron=Math.min(apron,box(u,d,12,21,279,288));
		double garden=Math.hypot(u-201,d-341)-11.7+surf;
		if (Math.abs(u-201)<=2 && d>=330 && d<=341) garden=-1;
		double land=Math.min(Math.min(lane,apron),garden);
		double outer=Math.min(Math.min(d-276,380-d),Math.min(u-5,274-u));
		double cut=Math.max(ease(1-land/Math.min(22,outer)),ease(1+water/Math.min(26,outer)));
		if (d>369) cut*=ease((380-d)*.1);
		// Grade the saddle before either building is stamped. Blending back to the
		// original ridge between overlapping lots left a single-block fin of rock.
		if (u<100 && d>=288) {
			double saddle=ease((u-6)/16.)*ease((100-u)/19.)*ease((380-d)/16.);
			cut=Math.max(cut,saddle);
		}
		if (cut==0) return false;
		double level=road+Math.max(-1,Math.min(1,surf))*ease(land/7)*3.4;
		if (water>=-4) level=QUAY-Math.clamp(Math.floor((water+1.5)*.76),0,9);
		if (u>=65 && u<90 && d<353) {
			double valley=ease((u-63)/11.)*ease((94-u)/12.)*ease((352-d)/14.);
			cut=Math.max(cut,valley);
			level+=2*valley*ease(land/10);
		}
		if (u>=89 && u<=121 && d>=330 && d<=337)
			level=Math.min(level,QUAY-Math.min(8,2+(d-330)*2));
		if (land<=0) level=road;
		int y=(int)Math.round(wild+(level-wild)*cut);
		if (u<84 && d>=288 && upper(c,u,d,y,seed)) return true;
		KingdomLandscape.hillside(c,1,x,z,y,seed,false);
		boolean beach=water>=-4 && land>0;
		if (beach) {
			Block sand=surf<-.30 ? Blocks.CALCITE : surf>.37 ? Blocks.SANDSTONE : Blocks.SAND;
			c.put(x,y,z,y<=QUAY-6 ? surf<0 ? Blocks.GRAVEL : Blocks.CLAY : sand);
			if (y<=QUAY-2) c.box(x,y+1,z,x,QUAY-1,z,Blocks.WATER);
			if (y==QUAY && seed%5==0 && u>180) {
				c.put(x,y,z,Blocks.GRASS_BLOCK);
				c.put(x,y+1,z,Blocks.SHORT_GRASS);
			}
			return true;
		}
		if (land>0 && cut<.65) {
			if (y>=QUAY && y<31 && surf<.33) {
				c.put(x,y,z,Blocks.GRASS_BLOCK);
				if (seed%7==0) c.put(x,y+1,z,Blocks.SHORT_GRASS);
			}
			return true;
		}
		int edge=Math.abs(d-axis);
		boolean branch=(Math.abs(u-51)<=2 && d>=axis && d<=306)
				|| (Math.abs(u-105)<=2 && d>=axis && d<=318)
				|| (Math.abs(u-114)<=2 && d>=axis && d<=314)
				|| (Math.abs(u-136)<=2 && d>=axis && d<=295)
				|| (Math.abs(u-151)<=2 && d>=axis && d<=302)
				|| (Math.abs(u-201)<=2 && d>=axis && d<=304);
		if (edge<=2 && u<=203 || branch) {
			double wear=noise(u,d,3);
			c.put(x,y,z,wear<-.32 ? Blocks.COBBLESTONE : wear>.25 ? Blocks.STONE_BRICKS :
					!branch && edge==2 ? Blocks.POLISHED_ANDESITE : Blocks.STONE);
			if (d>axis+2 && d<=318 && Math.abs(u-105)<=2) {
				int rut=Math.abs(u-105);
				c.put(x,y,z,rut==2 ? Blocks.TUFF_BRICKS : rut==1 && wear<.32 ?
						Blocks.GRAVEL : Blocks.ANDESITE);
			}
			if (street(u+1)>y) c.stair(x,y+1,z,Blocks.STONE_BRICK_STAIRS,Direction.WEST);
			if (street(u-1)>y) c.stair(x,y+1,z,Blocks.STONE_BRICK_STAIRS,Direction.EAST);
		} else {
			c.put(x,y,z,surf>.59 && garden>0 ? Blocks.MOSS_BLOCK : Blocks.GRASS_BLOCK);
			if (apron>0 && garden>0 && seed%5==0)
				c.put(x,y+1,z,surf>.34 ? Blocks.ORANGE_TULIP : surf<-.43 ? Blocks.OXEYE_DAISY : Blocks.SHORT_GRASS);
		}
		return true;
	}

	// Behind the tower the public stair follows the white outcrop. Keep the
	// turn onto the gate walk level so a player can reach the feast without jumping.
	private static int climb(int d) {
		return street(30)+ramp(d-293,14,7)+ramp(d-311,17,27-street(30)-7);
	}

	private static boolean upper(KingdomCanvas c,int u,int d,int low,int seed) {
		double landing=ease((d-328)/4.);
		double road=ease((u-6)/(21-6*landing)) * ease((39-u)/6.);
		double court=ease((u-6)/15.)*ease((84-u)/23.)*landing;
		double blend=Math.max(road,court)*ease((380-d)/3.);
		if (blend<=0) return false;
		double seam=noise(u,d,5);
		int y=(int)Math.round(low+(climb(d)-low)*blend+seam*9*blend*(1-blend));
		KingdomLandscape.hillside(c,1,-u,-d,y,seed,false);
		boolean paving=Math.abs(u-30)<=2 && d<=333 || u>=30 && u<=43 && d>=332 && d<=334;
		if (paving) {
			if (d==332 && u>=34) {
				boolean pier=(u-34)%4==0;
				c.box(-u,y-7,-d,-u,y-1,-d,pier ? Blocks.TUFF_BRICKS : Blocks.STONE_BRICKS);
				c.put(-u,y-1,-d,pier ? Blocks.CHISELED_STONE_BRICKS : Blocks.POLISHED_ANDESITE);
			}
			double wear=noise(u,d,2)+seam*.45;
			boolean edge=Math.abs(u-30)==2 && d<332;
			c.put(-u,y,-d,edge ? Blocks.POLISHED_ANDESITE : wear>.28 ? Blocks.GRAVEL :
					wear<-.3 ? Blocks.COBBLESTONE : wear<0 ? Blocks.ANDESITE : Blocks.STONE_BRICKS);
			if (climb(d+1)>y) c.stair(-u,y+1,-d,edge ? Blocks.POLISHED_ANDESITE_STAIRS :
					wear<-.34 ? Blocks.COBBLESTONE_STAIRS : wear>.17 ? Blocks.ANDESITE_STAIRS :
					Blocks.STONE_BRICK_STAIRS,Direction.NORTH);
			if (d==333 && Math.abs(u-41)<=2) c.put(-u,y,-d,Blocks.OAK_PLANKS);
			return true;
		}
		if (d>=377 && u>=17 && u<=65) {
			// A battered curtain wall backs onto the lower street of the old town.
			int bay=Math.floorMod(u-17,6);
			int top=bay==0 ? 27-(d-377)*5 : y;
			c.box(-u,-6,-d,-u,top,-d,bay==0 ? Blocks.POLISHED_TUFF : Blocks.STONE_BRICKS);
			for (int h=0;h<=top;h+=6) c.put(-u,h,-d,bay==0 ? Blocks.CHISELED_STONE_BRICKS : Blocks.TUFF_BRICKS);
			c.put(-u,top,-d,Blocks.POLISHED_ANDESITE);
			return true;
		}
		for (int h=y-7;h<=y;h++) c.put(-u,h,-d,seam*3+h-y< -4 ? Blocks.DIORITE :
				seam<-.23 ? Blocks.SMOOTH_SANDSTONE : Blocks.CALCITE);
		if (d<=334 && y>=12 && Math.abs(u-30)<=5) {
			if (seam>.18) {
				c.put(-u,y,-d,Blocks.GRASS_BLOCK);
				if (seed%3==0) c.put(-u,y+1,-d,Blocks.SHORT_GRASS);
			} else if (Math.abs(u-30)==3) c.put(-u,y,-d,Blocks.ANDESITE);
		} else if (blend>=.99 || seam>.07 || y<12) {
			c.put(-u,y,-d,Blocks.GRASS_BLOCK);
			if (blend<.99 && seed%5==0) c.put(-u,y+1,-d,Blocks.SHORT_GRASS);
		}
		return true;
	}

	private static KingdomCanvas site(KingdomCanvas c,int x,int y,int z) {
		return new KingdomCanvas(c.index,c.minX-x,c.minZ-z,(a,h,b,s)->c.state(a+x,h+y,b+z,s));
	}

	static void paint(KingdomCanvas c) {
		if (!c.near(-221,-378,-6,-277)) return;
		RoseHall.paint(site(c,-41,27,-355));
		for (int d:new int[]{298,310,324}) light(c,-27,climb(d),-d);
		CarpentersTower.paint(site(c,-51,11,-316));
		HarbourHall.paint(site(c,-105,QUAY,-324));
		if (c.near(-102,-314,-98,-306)) handcart(new KingdomLot(c,-100,-311,0));
		QuayBakehouse.paint(site(c,-136,QUAY,-302));
		CoppercrossCutter.paint(site(c,-161,QUAY,-335));
		TulipGazebo.paint(site(c,-201,QUAY,-341));
		jetty(site(c,-151,QUAY,-335));
		span(site(c,-201,QUAY,-315));
		outpost(site(c,-17,6,-282));
		HarbourGardens.plant(c);
		for (int u:new int[]{10,31,43,57,72,88,108,124,143,158,181,196}) {
			int d=bend(u)+(u==10 || u==43 || u==88 || u==158 ? 4 : -4);
			light(c,-u,street(u),-d);
		}
	}

	// A load of ice waits off the east rut. The shafts point down to the high road.
	private static void handcart(KingdomLot p) {
		p.box(-1,6,-2,1,6,1,Blocks.SPRUCE_PLANKS);
		p.box(-1,7,-2,1,7,-2,Blocks.BARREL);
		p.box(0,7,-1,1,7,0,Blocks.PACKED_ICE);
		p.put(1,8,-1,Blocks.PACKED_ICE);
		p.put(-1,7,-1,Blocks.BARREL);
		p.put(-1,8,-2,Blocks.LANTERN);
		for (int s:new int[]{-1,1}) {
			p.put(2*s,6,0,Blocks.DARK_OAK_WOOD);
			p.put(2*s,7,0,Blocks.CHISELED_COPPER.waxed().unaffected());
			p.put(2*s,8,0,Blocks.DARK_OAK_SLAB);
			for (int z:new int[]{-1,1}) {
				p.stair(2*s,6,z,Blocks.DARK_OAK_STAIRS,z>0 ? Direction.NORTH : Direction.SOUTH);
				p.corbel(2*s,7,z,Blocks.DARK_OAK_STAIRS,z>0 ? Direction.NORTH : Direction.SOUTH);
			}
			p.box(s,6,2,s,6,4,Blocks.SPRUCE_SLAB);
			p.put(s,7,1,Blocks.SPRUCE_SLAB);
		}
	}

	private static void light(KingdomCanvas c,int x,int y,int z) {
		if (!c.near(x-1,z-1,x+1,z+1)) return;
		c.put(x,y+1,z,Blocks.ANVIL);
		c.put(x,y+2,z,Blocks.CHISELED_COPPER.waxed().unaffected());
		c.box(x,y+3,z,x,y+5,z,Blocks.ACACIA_FENCE);
		c.put(x,y+6,z,c.lamp);
		c.box(x-1,y+7,z,x+1,y+7,z,Blocks.QUARTZ_BRICKS);
		c.box(x,y+7,z-1,x,y+7,z+1,Blocks.QUARTZ_BRICKS);
		c.put(x,y+8,z,Blocks.SMOOTH_QUARTZ_SLAB);
		var lantern=Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING,true);
		for (var side:Direction.Plane.HORIZONTAL)
			c.state(x+side.getStepX(),y+6,z+side.getStepZ(),lantern);
	}

	private static void jetty(KingdomCanvas c) {
		if (!c.near(-1,-11,3,34)) return;
		c.box(-1,0,-11,2,0,34,Blocks.OAK_PLANKS);
		c.box(-1,1,-11,2,1,34,Blocks.AIR);
		c.box(-1,0,-11,-1,0,34,Blocks.STRIPPED_SPRUCE_WOOD);
		c.box(2,0,-11,2,0,34,Blocks.STRIPPED_SPRUCE_WOOD);
		for (int z:new int[]{-11,-8,-2,2,6,9,16,24,32}) {
			for (int x:new int[]{-1,2}) c.box(x,-10,z,x,1,z,Blocks.DARK_OAK_LOG);
			c.box(-1,-1,z,2,-1,z,Blocks.DARK_OAK_WOOD);
		}
		c.put(2,2,-11,Blocks.LANTERN);
		c.put(2,2,16,Blocks.LANTERN);
		c.put(2,1,-5,Blocks.BARREL);
		c.put(2,1,-6,Blocks.BARREL);
		c.put(2,2,-5,Blocks.BARREL);
		c.put(2,1,12,Blocks.CRAFTING_TABLE);
	}

	private static void span(KingdomCanvas c) {
		if (!c.near(-6,-16,6,16)) return;
		var p=new KingdomLot(c,0,0,0);
		var rail=p.at(0,0,1);
		for (int z=-15;z<=15;z++) {
			int distance=Math.abs(z),y=Math.clamp(12-distance,0,3);
			c.box(-2,y,z,2,y,z,Blocks.OAK_PLANKS);
			c.box(-2,y+1,z,2,y+1,z,Blocks.AIR);
			if (distance>=10 && distance<=12) {
				for (int x=-2;x<=2;x++) c.stair(x,y+1,z,
						Math.abs(x)==2 ? Blocks.SPRUCE_STAIRS : Blocks.OAK_STAIRS,
						z>0 ? Direction.NORTH : Direction.SOUTH);
			}
			if (distance==9 || distance==5 || distance==0)
				c.box(-2,y,z,2,y,z,Blocks.STRIPPED_SPRUCE_WOOD);
			for (int x:new int[]{-3,3}) {
				c.put(x,y,z,Blocks.DARK_OAK_WOOD);
				if (distance>=10) {
					c.put(x,y-1,z,Blocks.STRIPPED_SPRUCE_WOOD);
					if (x>0 || z<13) c.put(x,y+1,z,Blocks.SPRUCE_SLAB);
					if (distance==12) {
						c.box(x,-10,z,x,0,z,Blocks.DARK_OAK_LOG);
						light(c,x,0,z);
					}
				} else if (distance==9 || distance==5 || distance==0) {
					c.put(x,4,z,Blocks.STRIPPED_SPRUCE_WOOD);
					c.put(x,5,z,distance==5 ? Blocks.LANTERN : Blocks.DARK_OAK_SLAB);
				} else rail.across(z,4,-x,Blocks.SPRUCE_FENCE);
			}
		}
		for (int turn:new int[]{0,2}) trestle(p.at(0,0,turn));
	}

	// The stone shoes stand outside the tideway. Three full blocks of air
	// above the central channel let a mounted boat pass at either rail.
	private static void trestle(KingdomLot p) {
		for (int s:new int[]{-1,1}) {
			int x=3*s;
			p.box(x,-10,9,x,3,9,Blocks.DARK_OAK_LOG);
			p.box(x,-9,8,x,-1,10,Blocks.TUFF_BRICKS);
			p.box(x,-8,8,4*s,-1,9,Blocks.TUFF_BRICKS);
			p.box(x,-1,8,4*s,-1,9,Blocks.POLISHED_TUFF);
			p.put(4*s,0,9,Blocks.CHISELED_STONE_BRICKS);
			p.stair(4*s,0,8,Blocks.STONE_BRICK_STAIRS,Direction.SOUTH);
			p.put(x,0,9,Blocks.CHISELED_COPPER.waxed().weathered());
			p.put(x,2,9,Blocks.CHISELED_COPPER.waxed().exposed());
			for (int i=0;i<3;i++) {
				p.put(x,i,8-i,Blocks.STRIPPED_SPRUCE_WOOD);
				p.corbel(x,i,7-i,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
			}
			p.box(x,2,7,x,2,8,Blocks.SPRUCE_PLANKS);
			p.put(x,1,8,Blocks.SPRUCE_PLANKS);
			p.corbel(x,2,4,Blocks.DARK_OAK_STAIRS,Direction.SOUTH);
			p.topSlab(x,2,5,Blocks.DARK_OAK_SLAB);
			p.put(4*s,2,9,Blocks.DARK_OAK_WOOD);
			p.hanging(4*s,1,9);
		}
		p.box(-2,2,9,2,2,9,Blocks.STRIPPED_SPRUCE_WOOD);
		p.box(-2,2,5,2,2,5,Blocks.DARK_OAK_WOOD);
	}

	private static void outpost(KingdomCanvas c) {
		if (!c.near(-4,-5,4,4)) return;
		c.box(-4,0,-2,4,0,3,Blocks.POLISHED_TUFF);
		for (int x:new int[]{-3,3}) for (int z:new int[]{-1,2}) {
			c.box(x,1,z,x,5,z,Blocks.STRIPPED_DARK_OAK_WOOD);
			c.put(x,1,z,Blocks.CHISELED_STONE_BRICKS);
			c.put(x,5,z,Blocks.POLISHED_ANDESITE);
		}
		c.box(-3,1,2,3,3,2,Blocks.STONE_BRICKS);
		c.box(-2,2,2,2,3,2,Blocks.IRON_BARS);
		for (int x=-4;x<=4;x++) {
			int y=6-Math.max(0,Math.abs(x)-1);
			c.box(x,y,-2,x,y,3,Blocks.DEEPSLATE_TILES);
			c.box(x,y+1,-2,x,y+1,3,Blocks.DEEPSLATE_TILE_SLAB);
		}
		c.put(0,5,-1,Blocks.OCHRE_FROGLIGHT);
		c.box(-1,4,-1,1,4,-1,Blocks.STRIPPED_SPRUCE_WOOD);
		c.box(-2,1,0,2,1,0,Blocks.SPRUCE_PLANKS);
		c.put(-2,2,0,Blocks.LANTERN);
		c.put(2,2,0,Blocks.POTTED_FERN);
		c.put(0,1,0,Blocks.BARREL);
	}
}
