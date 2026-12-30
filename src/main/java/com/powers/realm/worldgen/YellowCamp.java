package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.noise;

/** A field company on the saddle above the west road. Local origin 834, 85, -3136. */
final class YellowCamp {
	private static final int X=-326, Z=-72, BASE=21;
	private static final int[] SIDES={-1,1};
	private static final Block SOCKET=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block BEAM=Blocks.STRIPPED_SPRUCE_WOOD;
	private YellowCamp() {}

	static boolean reserved(int x,int z) {
		return x>=X-52 && x<=X+52 && z>=Z-58 && z<=-6;
	}

	private static double ease(double d) {
		double t=Math.clamp(d,0,1);
		return t*t*(3-2*t);
	}

	// The shoulder fades into the original ridge before the moat, the west borough
	// and the chalk shelf to the north. The city road remains at its own grade.
	static boolean terrain(KingdomCanvas c,int x,int z,int wild,int seed) {
		int u=x-X,v=z-Z,a=Math.abs(u),d=-z;
		if (a>=45 || d<6 || d>=122) return false;
		boolean upper=v<=-13;
		int h=BASE+(upper?1:0);
		double outside=Math.max(a-26,Math.abs(v)-31);
		double rough=noise(x,z,6)+.25*noise(z,x,3);
		double yard=1-ease(outside/19.);
		double fork=(1-ease((a-4)/12.))*ease((v-25)/6.);
		int ramp=14+Math.clamp((d-8)/3,0,7);
		double blend=Math.max(yard,fork)*ease((d-5)/5.);
		if (blend<=0) return false;
		double ledge=h+fork*(ramp-h);
		double back=4*blend*(1-blend);
		int y=(int)Math.round(wild+(ledge-wild)*blend+back*(rough*2.4+Quarry.relief(2,x,z)*4));
		if (v>31 && a<=4) y=ramp;
		KingdomLandscape.hillside(c,2,x,z,y,seed,false);
		boolean road=v>=-26 && (a<=2 || v>=23 && a<=3);
		boolean ring=a>=18 && a<=20 && Math.abs(v)<=22 || Math.abs(v)==22 && a<=22;
		boolean lane=Math.abs(v)<=22 && (a<=4 || Math.abs(v)==11 && a<=20);
		if (road || ring || lane) {
			Block surface=rough<-.48 ? Blocks.COARSE_DIRT : seed%11<2 ? Blocks.ANDESITE : Blocks.GRAVEL;
			if (!road && (rough>.15 || seed%5==0)) surface=Blocks.COARSE_DIRT;
			c.put(x,y,z,surface);
			if (v==-12 || v>31 && d>=10 && d<=28 && (d-10)%3==0)
				c.stair(x,y+1,z,Blocks.COBBLESTONE_STAIRS,Direction.NORTH);
		} else if (outside<=0) {
			boolean worn=rough<-.34 || a==5 && seed%5!=0;
			c.put(x,y,z,worn?Blocks.COARSE_DIRT:rough>.48?Blocks.MOSS_BLOCK:Blocks.GRASS_BLOCK);
			if (!worn && (a>=24 || Math.abs(v)>=29 && a>6) && seed%4==0)
				c.put(x,y+1,z,seed%17<3?Blocks.OXEYE_DAISY:Blocks.SHORT_GRASS);
		} else if (rough>.38 && outside>2 && a>5) {
			if (outside>6 && rough>.7) {
				c.put(x,y,z,Blocks.TUFF);
				c.put(x,y+1,z,seed%4==0 ? Blocks.MOSSY_COBBLESTONE_SLAB : Blocks.ANDESITE);
			} else {
				c.put(x,y,z,Blocks.MOSS_BLOCK);
				c.put(x,y+1,z,seed%5==0 ? Blocks.FERN : Blocks.SHORT_GRASS);
			}
		}
		return true;
	}

	private static KingdomCanvas tier(KingdomCanvas land,int height) {
		return new KingdomCanvas(land.index,land.minX-X,land.minZ-Z,
				(x,y,z,state)->land.state(X+x,BASE+height+y,Z+z,state));
	}

	static void paint(KingdomCanvas land) {
		if (!land.near(X-26,Z-32,X+26,-6)) return;
		var lower=tier(land,0);
		var upper=tier(land,1);
		var field=new KingdomLot(lower,0,0,0);
		var high=new KingdomLot(upper,0,0,0);
		for (int s:SIDES) {
			// Two staggered marker posts on the approach and sockets for the sentries.
			int v=s>0?52:61,y=s>0?-3:-6;
			field.box(s*3,y,v,s*3,y+2,v,Blocks.COBBLESTONE);
			field.put(s*3,y+3,v,BEAM);
			field.put(s*3,y+4,v,Blocks.LANTERN);
			field.workstation(s*3,y+3,v+1,Blocks.WALL_BANNER.yellow());
			socket(field,s*3,30);
		}
		socket(field,-2,-5);
		// The north row is one riser higher. The centre stair lines up with the command tent.
		for (int u=-17;u<=17;u++) if (Math.abs(u)>=5) {
			field.put(u,1,-13,Math.abs(u)%5==0?Blocks.TUFF_BRICKS:Blocks.MOSSY_COBBLESTONE);
			field.put(u,0,-12,Blocks.COBBLESTONE);
		}
		enclosure(field,high);
		entrance(field);
		CampTents.pitch(field,high);
		muster(field);
		CampLockup.paint(lower);
		ExileSeat.paint(lower);
		CampLane.paint(lower);
	}

	private static void socket(KingdomLot p,int x,int z) {
		p.put(x,-1,z,SOCKET);
		p.put(x,0,z,Blocks.POLISHED_ANDESITE);
		p.box(x,1,z,x,3,z,Blocks.AIR);
	}

	private static void enclosure(KingdomLot p,KingdomLot high) {
		for (int a=-18;a<=18;a++) {
			if (Math.abs(a)>5) bay(p,a,27);
			bay(high,a,-27);
		}
		for (int s:SIDES) {
			var low=p.at(s*22,0,s<0?1:3);
			var top=high.at(s*22,0,s<0?1:3);
			for (int z=-20;z<=20;z++) bay(z<=-13?top:low,-s*z,0);
			// Turn the fence out to the tower's outer cheek. The patrol can then
			// turn across the end of each row and walk straight into the doorway.
			for (int end:SIDES) {
				var deck=end<0?high:p;
				for (int x=23;x<=24;x++) bay(deck,s*x,end*20);
				for (int z=20;z<=23;z++) bay(end<0?top:low,-s*end*z,3);
			}
			tower(p.at(s*22,27,2),s<0?Watch.SHADE:Watch.HOIST);
			tower(high.at(s*22,-27,0),s<0?Watch.FLAGS:Watch.LANTERN);
		}
	}

	private static void bay(KingdomLot p,int u,int v) {
		int n=Math.abs(u);
		p.put(u,0,v,Blocks.TUFF_BRICKS);
		p.put(u,1,v,n%7<2?Blocks.MOSSY_COBBLESTONE:Blocks.COBBLESTONE);
		if (u%5==0 || (n==12 || n==13) && v==0) {
			p.box(u,2,v,u,3,v,Blocks.COBBLESTONE);
			p.put(u,4,v,Blocks.STONE_BRICK_SLAB);
		} else {
			p.across(u,2,v,Blocks.IRON_BARS);
			p.across(u,3,v,Blocks.IRON_BARS);
		}
	}

	private static void entrance(KingdomLot p) {
		for (int s:SIDES) {
			p.box(s*4,0,26,s*5,5,28,Blocks.COBBLESTONE);
			p.box(s*4,1,29,s*5,2,29,Blocks.TUFF_BRICKS);
			p.box(s*4,3,29,s*4,7,29,BEAM);
			p.workstation(s*4,6,30,Blocks.WALL_BANNER.yellow());
			p.put(5*s,3,29,Blocks.LANTERN);
			p.box(s*4,6,26,s*5,7,28,Blocks.STONE_BRICKS);
			p.corbel(3*s,5,28,Blocks.STONE_BRICK_STAIRS,s<0?Direction.WEST:Direction.EAST);
			p.put(s*5,8,28,Blocks.CHISELED_STONE_BRICKS);
			p.put(s*5,9,28,Blocks.STONE_BRICK_SLAB);
			p.box(3*s,6,27,3*s,7,28,Blocks.STONE_BRICKS);
			p.hanging(s*2,5,28);
		}
		p.box(-3,6,26,3,6,28,Blocks.STRIPPED_DARK_OAK_WOOD);
		p.box(-2,7,26,2,7,28,Blocks.SPRUCE_SLAB);
		p.put(0,6,28,SOCKET);
		p.box(0,7,28,0,9,28,BEAM);
		p.workstation(0,9,29,Blocks.WALL_BANNER.yellow());
		p.put(0,10,28,Blocks.LANTERN);
	}

	private enum Watch {
		SHADE(11), HOIST(13), FLAGS(14), LANTERN(12);
		final int height;
		Watch(int height) { this.height=height; }
	}

	private static void tower(KingdomLot p,Watch watch) {
		if (!p.near(-4,-5,4,4)) return;
		int h=watch.height;
		p.box(-3,0,-3,3,0,3,Blocks.TUFF_BRICKS);
		p.box(-2,0,-2,2,0,2,Blocks.OAK_PLANKS);
		p.box(-2,1,-2,2,h+2,2,Blocks.AIR);
		for (int t=0;t<4;t++) {
			var wall=p.at(0,0,t);
			wall.box(-3,1,3,3,3,3,Blocks.COBBLESTONE);
			wall.box(-3,4,3,3,h-2,3,Blocks.STONE_BRICKS);
			wall.box(-2,5,3,2,5,3,Blocks.CUT_SANDSTONE);
			wall.box(-3,h-1,3,3,h-1,3,BEAM);
			wall.box(-3,h,4,3,h,4,Blocks.TUFF_BRICKS);
			for (int u=-3;u<=3;u++) {
				if (u%2!=0) {
					wall.corbel(u,h-1,4,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
					wall.put(u,h+1,4,Blocks.COBBLESTONE);
					wall.put(u,h+2,4,Blocks.STONE_BRICKS);
					wall.put(u,h+3,4,Blocks.STONE_BRICK_SLAB);
				} else wall.put(u,h+1,4,Blocks.ANDESITE);
				if (u==-2 || u==3) wall.put(u,2,3,Blocks.MOSSY_COBBLESTONE);
			}
			for (int s:SIDES) {
				wall.box(s*2,1,4,s*2,3,4,Blocks.TUFF_BRICKS);
				wall.put(s*2,4,4,Blocks.CHISELED_TUFF_BRICKS);
				wall.stair(s*2,5,4,Blocks.COBBLESTONE_STAIRS,Direction.NORTH);
				wall.box(s*2,6,3,s*2,h-2,3,BEAM);
				wall.box(s*2,h-3,4,s*2,h-2,4,Blocks.STRIPPED_DARK_OAK_WOOD);
				wall.put(s*2,h-1,4,SOCKET);
				if (t==0) {
					wall.box(s*2,h-5,4,s*2,h-3,4,Blocks.WOOL.yellow());
					wall.put(s*2,h-6,4,Blocks.WOOL.white());
				}
				wall.box(s,6,3,s,h-3,3,Blocks.SMOOTH_SANDSTONE);
				wall.shutter(s,h-5,4,Blocks.SPRUCE_TRAPDOOR);
				wall.shutter(s,h-4,4,Blocks.SPRUCE_TRAPDOOR);
			}
			if (t!=2) {
				// A hooded arrow slit with the light set back inside the shaft.
				wall.across(0,h-5,3,Blocks.IRON_BARS);
				wall.across(0,h-4,3,Blocks.IRON_BARS);
				wall.put(0,h-3,3,Blocks.CHISELED_SANDSTONE);
				wall.put(0,h-3,2,Blocks.OCHRE_FROGLIGHT);
				wall.put(0,h-6,4,Blocks.STONE_BRICK_SLAB);
				wall.corbel(0,h-3,4,Blocks.SMOOTH_SANDSTONE_STAIRS,Direction.NORTH);
			} else {
				wall.box(0,5,4,0,h-2,4,BEAM);
				wall.workstation(0,h-3,5,Blocks.WALL_BANNER.yellow());
				wall.workstation(0,h-5,5,Blocks.WALL_BANNER.yellow());
			}
		}
		p.box(-3,h,-3,3,h,3,Blocks.SPRUCE_PLANKS);
		for (int s:SIDES) {
			for (int v:SIDES) {
				p.box(s*3,4,v*3,s*3,h-2,v*3,Blocks.POLISHED_TUFF);
				p.put(s*3,h-2,v*3,Blocks.CHISELED_STONE_BRICKS);
				p.put(s*3,h-1,v*3,BEAM);
			}
			p.box(2*s,h,-3,2*s,h,3,BEAM);
			p.box(s*4,h,s*4,s*4,h+2,s*4,Blocks.STONE_BRICKS);
			p.box(-s*4,h,s*4,-s*4,h+2,s*4,Blocks.STONE_BRICKS);
			p.put(s*4,h+3,s*4,Blocks.LANTERN);
			p.put(-s*4,h+3,s*4,Blocks.STONE_BRICK_SLAB);
		}
		p.box(-1,1,3,1,3,3,Blocks.AIR);
		p.box(-1,4,3,1,4,3,BEAM);
		p.put(0,4,4,Blocks.CHISELED_SANDSTONE);
		for (int s:SIDES) {
			p.put(s,3,4,BEAM);
			p.put(s,4,4,BEAM);
			p.hanging(s,2,4);
		}
		p.box(0,1,-3,0,h,-3,BEAM);
		for (int y=1;y<=h;y++) p.workstation(0,y,-2,Blocks.LADDER);
		p.workstation(-2,1,0,Blocks.BARREL);
		p.put(-2,2,0,Blocks.LANTERN);
		p.put(2,1,-1,Blocks.HAY_BLOCK);
		// The ladder and both central sight lines remain open at standing height.
		p.put(2,h+1,-2,watch==Watch.HOIST?Blocks.SMITHING_TABLE:Blocks.CARTOGRAPHY_TABLE);
		p.put(2,h+2,-2,Blocks.LANTERN);
		p.put(3,h+1,-2,Blocks.SPRUCE_SLAB);
		switch (watch) {
			case SHADE -> shade(p,h);
			case HOIST -> hoist(p,h);
			case FLAGS -> signal(p,h);
			case LANTERN -> beacon(p,h);
		}
	}

	// The west road is exposed to the afternoon sun. Leave a folded blanket
	// and a small seat under the striped fly.
	private static void shade(KingdomLot p,int h) {
		for (int v:new int[]{-2,2}) {
			p.box(-2,h+1,v,-2,h+4,v,BEAM);
			p.box(-3,h+4,v,-1,h+4,v,Blocks.STRIPPED_OAK_WOOD);
		}
		p.box(-2,h+4,-1,-2,h+4,1,BEAM);
		for (int v=-3;v<=3;v++) {
			boolean edge=Math.abs(v)==2;
			p.put(-2,h+5,v,edge?Blocks.WOOL.white():Blocks.WOOL.yellow());
			for (int s:SIDES) p.stair(-2+s,h+5,v,edge?Blocks.WOOL_STAIRS.white():Blocks.WOOL_STAIRS.yellow(),
					s<0?Direction.EAST:Direction.WEST);
		}
		p.stair(-3,h+1,1,Blocks.SPRUCE_STAIRS,Direction.WEST);
		p.put(-3,h+1,-1,Blocks.OAK_PLANKS);
		p.put(-3,h+2,-1,Blocks.CARPET.yellow());
		p.hanging(-1,h+3,2);
	}

	// A timber jib reaches past the rear parapet. The suspended crate stays
	// above the entrance so the two reverse banners remain visible.
	private static void hoist(KingdomLot p,int h) {
		p.box(-2,h+1,1,-2,h+5,1,BEAM);
		p.box(-2,h+5,-5,-2,h+5,2,Blocks.STRIPPED_DARK_OAK_WOOD);
		p.box(-2,h+3,0,-2,h+4,0,BEAM);
		p.corbel(-2,h+4,-1,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
		p.put(-2,h+5,-5,SOCKET);
		p.box(-2,h-2,-5,-2,h+4,-5,Blocks.IRON_CHAIN);
		p.box(-3,h-3,-5,-2,h-3,-5,Blocks.STRIPPED_OAK_WOOD);
		p.put(-3,h-2,-5,Blocks.HAY_BLOCK);
		p.put(-2,h+1,2,Blocks.OAK_PLANKS);
		p.workstation(-2,h+2,2,Blocks.GRINDSTONE);
		p.put(-2,h+1,3,Blocks.HAY_BLOCK);
		p.hanging(-2,h+4,2);
	}

	private static void signal(KingdomLot p,int h) {
		p.box(-2,h+1,2,-2,h+4,2,BEAM);
		p.box(-2,h+5,2,-2,h+9,2,Blocks.STRIPPED_OAK_WOOD);
		p.put(-2,h+6,2,SOCKET);
		p.put(-2,h+10,2,Blocks.LANTERN);
		p.box(-1,h+7,2,2,h+9,2,Blocks.WOOL.yellow());
		p.box(0,h+7,2,0,h+9,2,Blocks.WOOL.white());
		p.put(3,h+9,2,Blocks.WOOL.yellow());
		p.put(3,h+7,2,Blocks.WOOL.yellow());
		p.put(2,h+8,2,Blocks.AIR);
		p.box(-3,h+1,-2,-2,h+1,-2,Blocks.SPRUCE_SLAB);
		p.put(-3,h+1,-1,Blocks.OAK_PLANKS);
		p.put(-3,h+2,-1,Blocks.CARPET.white());
		p.put(-3,h+1,-3,Blocks.WOOL.yellow());
	}

	// The lamp has a copper rain cap and an open gallery beneath it.
	private static void beacon(KingdomLot p,int h) {
		p.box(-2,h+1,2,-2,h+3,2,BEAM);
		p.box(-3,h+4,1,-1,h+4,3,SOCKET);
		p.box(-2,h+5,2,-2,h+6,2,Blocks.OCHRE_FROGLIGHT);
		for (int s:SIDES) for (int v:SIDES)
			p.box(-2+s,h+5,2+v,-2+s,h+6,2+v,Blocks.DARK_OAK_FENCE);
		p.box(-3,h+7,1,-1,h+7,3,Blocks.CUT_COPPER_SLAB.waxed().weathered());
		p.put(-2,h+7,2,Blocks.CUT_COPPER.waxed().weathered());
		p.put(-2,h+8,2,Blocks.CUT_COPPER_SLAB.waxed().weathered());
		p.put(-3,h+1,-2,Blocks.CUT_COPPER.waxed().weathered());
		p.put(-2,h+1,-2,Blocks.COPPER_GRATE.waxed().exposed());
		p.put(-3,h+2,-2,Blocks.COPPER_LANTERN.waxed().exposed());
	}

	private static void muster(KingdomLot p) {
		p.put(2,1,0,Blocks.CARTOGRAPHY_TABLE);
		p.workstation(2,1,-1,Blocks.BARREL);
		p.put(2,2,-1,Blocks.LANTERN);
		p.put(3,1,0,Blocks.SPRUCE_SLAB);
		p.put(3,1,-1,Blocks.SPRUCE_SLAB);
		p.put(4,1,0,Blocks.OAK_FENCE);
		p.put(4,2,0,Blocks.OAK_FENCE);
		p.put(4,3,0,Blocks.OAK_FENCE);
		p.put(4,4,0,Blocks.LANTERN);
		p.put(-3,1,0,Blocks.WATER_CAULDRON);
		p.put(-3,1,1,Blocks.CAULDRON);
		p.put(-4,1,1,Blocks.BARREL);
		p.put(-4,2,1,Blocks.POTTED_DANDELION);
	}
}
