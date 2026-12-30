package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** The old cartway west of the tulip bridge. Survey distances u and d run west and north. */
final class OrangeAvenue {
	private OrangeAvenue() {}

	static boolean reserved(int x,int z) {
		return x<=-197 && x>=-411 && z<=-257 && z>=-360;
	}

	// The rise comes in short flights as the road passes two buttresses and
	// the old grass bank. Both branch landings sit entirely between risers.
	private static int road(int u) {
		if (u<216) return 5;
		if (u<218) return 6;
		if (u<225) return 7;
		if (u<231) return 8;
		if (u<232) return 9;
		if (u<238) return 10;
		if (u<244) return 11;
		return u<=282?12:u<292?13:u<346?14:15;
	}

	// The outer landing turns a little earlier to fit the second pair of foundations.
	private static int level(int u,int d) {
		return u>=289 && u<292 && Math.abs(d-300)>=7?14:road(u);
	}

	private static double ease(double t) {
		t=Math.clamp(t,0.,1.);
		return t*t*(3-2*t);
	}

	private static boolean drive(int u) {
		return Math.abs(u-266)<=1 || Math.abs(u-300)<=1 || Math.abs(u-332)<=1;
	}

	private static boolean lane(int u) {
		return u==253 || u==280 || u==316 || u==346;
	}

	// Foundations extend under the eaves. Rear walks are d277 and d325.
	private static boolean lot(int u,int d) {
		if (u>=348 && u<=376 && d>=284 && d<=316) return true;
		return (Math.abs(u-266)<=11 || Math.abs(u-300)<=11 || Math.abs(u-332)<=11)
				&& (d>=278 && d<=290 || d>=310 && d<=324);
	}

	static boolean terrain(KingdomCanvas c,int x,int z,int wild,int seed) {
		int u=-x,d=-z;
		if (u<204 || u>403 || d<265 || d>352) return false;
		// A small rocky spit rounds the last buttress and hides the cut edge of the hill.
		if (u>=242 && u<=252 && d>=325 && d<=348) {
			double ledge=ease((u-242+noise(x,z,5)*2)/10.);
			int top=(int)Math.round(2+ledge*10*ease((348-d)/22.));
			if (top>4) {
				KingdomLandscape.hillside(c,1,x,z,top,seed,false);
				c.box(x,2,z,x,top-1,z,noise(x,z,5)>.1?Blocks.TUFF:Blocks.ANDESITE);
				c.put(x,top,z,top<7?Blocks.SANDSTONE:seed%4==0?Blocks.MOSS_BLOCK:Blocks.GRASS_BLOCK);
				if (top>=7 && seed%3==0) c.put(x,top+1,z,Blocks.SHORT_GRASS);
				return true;
			}
		}
		if (u<252 && d>304 || u<212 && (d<298 || d>302)) return false;
		if (u<252 && d<298 && (d<277 || d<298-(u-211))) return false;

		// Leave the original quay and island water north of the sea wall. At the top,
		// round the hill back into the ridge beyond the rear walks and the manor.
		int ground=level(u,d), edge=Math.abs(d-300);
		double bank=ease((d-326)/26.);
		if (d<277) bank=ease((277-d)/Math.clamp(u-277,1.,12.));
		if (u<252 && d<296) bank=ease((296-d)/Math.max(1.,Math.min(19,u-211)))*ease((252-u)/12.);
		bank=Math.max(bank,ease((u-381)/22.));
		if (bank>=1) return false;
		double wind=noise(x,z,6),roll=noise(x-9,z,13);
		double hill=wild+(wind*7+roll*4)*4*(1-bank);
		// The last return faces a little sand cove below the north footpath.
		if (u<271 && d>326) hill+=(4-hill)*ease((271-u)/19.)*ease((352-d)/14.);
		int y=(int)Math.round(ground+(hill-ground)*bank);
		boolean garden=u<250 && d<295 || u>348 && (d<282 || d>318);
		if (garden) y+=(int)Math.round((wind*1.4+roll)*ease((edge-5)/6.)*(1-bank));
		if (u>=220 && u<=244 && d>=281 && d<=296) {
			int step=bankWalk(u,d);
			if (step>0) {
				KingdomLandscape.hillside(c,1,x,z,step,seed,false);
				boolean climb=bankWalk(u,d-1)>step;
				c.put(x,step-1,z,Blocks.COBBLESTONE);
				c.put(x,step,z,climb || d==289?Blocks.STONE_BRICKS:wind>-.22?Blocks.ANDESITE:Blocks.COBBLESTONE);
				if (climb) c.stair(x,step+1,z,wind<-.2?Blocks.COBBLESTONE_STAIRS:
						Blocks.STONE_BRICK_STAIRS,Direction.SOUTH);
				return true;
			}
			if (d<296) y=bankHeight(u,d,y,wind,roll);
		}
		y=AmberCavern.rim(x,z,y);
		KingdomLandscape.hillside(c,1,x,z,y,seed,false);
		if (bank>.68 && y>19) return true;

		boolean walk=u>=253 && u<=346 && (d==277 || d==325);
		boolean alley=lane(u) && d>=277 && d<=325 || Math.abs(u-316)<=1 && edge<=9;
		boolean crossing=drive(u) && edge<=9;
		int kerb=u<224?3:u<243?4:5;
		boolean street=u<=347 && edge<kerb;
		if (street || walk || alley || crossing) {
			Block cap=street?paving(u,d,kerb):walk || alley?sideRoad(u,d,wind)
					:edge==9?Blocks.SMOOTH_STONE:wind>.28?Blocks.POLISHED_DIORITE:Blocks.DIORITE;
			boolean step=street && road(u+1)>y || walk && level(u+1,d)>y;
			c.put(x,y-1,z,Blocks.COBBLESTONE);
			c.put(x,y,z,step?Blocks.STONE_BRICKS:cap);
			if (step) {
				Block stair=edge==kerb-1?Blocks.POLISHED_ANDESITE_STAIRS:
						edge<2 && wind<-.22?Blocks.COBBLESTONE_STAIRS:Blocks.STONE_BRICK_STAIRS;
				c.stair(x,y+1,z,stair,Direction.WEST);
			}
			return true;
		}
		if (edge==kerb && u>=212 && u<=347) {
			c.put(x,y,z,wind<-.48?Blocks.CRACKED_STONE_BRICKS:Blocks.STONE_BRICKS);
			if (road(u+1)==y && road(u-1)==y) {
				Block stone=roll<-.45 && wind<0?Blocks.MOSSY_STONE_BRICK_SLAB:
						wind>.38?Blocks.ANDESITE_SLAB:Blocks.STONE_BRICK_SLAB;
				c.put(x,y+1,z,stone);
			}
			return true;
		}
		if (lot(u,d)) {
			c.put(x,y,z,Blocks.GRASS_BLOCK);
			return true;
		}
		// Low turf swells between the gates. Keep the sightline and all three drives open.
		if (u>=255 && u<=343 && edge>=6 && edge<=8 && wind+roll*.5>.28) y++;
		if (u>=220 && u<=242 && d>=284 && d<=295) {
			boolean outcrop=wind+.44*roll<-.3 && d<294;
			c.put(x,y-2,z,outcrop?Blocks.TUFF:Blocks.GRANITE);
			c.put(x,y-1,z,outcrop?Blocks.MOSSY_COBBLESTONE:Blocks.ROOTED_DIRT);
		}
		c.put(x,y,z,wind<-.56 ? Blocks.MOSS_BLOCK:Blocks.GRASS_BLOCK);
		if (seed%5<2 && u>=212 && (u>=252 || d<297)) {
			Block flower=wind>.23?Blocks.OXEYE_DAISY:roll<-.18?Blocks.ORANGE_TULIP:Blocks.AZURE_BLUET;
			c.put(x,y+1,z,seed%11<(wind>.22 || roll<-.21 ? 4:1)?flower:Blocks.SHORT_GRASS);
		}
		return true;
	}

	// From the lower cartway, up the south bank and back down two courses
	// higher on the same street. The turn at the top is three blocks wide.
	private static final int[] EAST={8,8,9,10,10,11,12,13};
	private static final int[] WEST={10,10,10,11,11,12,13,13};

	private static int bankWalk(int u,int d) {
		if (d>=287 && d<=289 && u>=227 && u<=236) return 13;
		if (d<290 || d>296) return 0;
		return u>=227 && u<=229?EAST[296-d]:u>=234 && u<=236?WEST[296-d]:0;
	}

	private static int bankHeight(int u,int d,int previous,double wind,double roll) {
		double width=7.8+1.5*wind;
		double depth=6.7+roll;
		double crest=ease((d-281)/6.)*ease((297-d)/7.);
		double side=ease((width-Math.abs(u-231-.28*(d-289)))/5.);
		double descent=ease((296-d)/depth)*ease((d-280)/8.);
		double shoulder=road(u)+(13-road(u))*descent+(wind+roll)*crest;
		double weight=side*ease((d-281)/4.);
		return (int)Math.round(previous+(shoulder-previous)*weight);
	}

	// A worn wheel track bends around the rain channel and straightens at
	// each doorway. Repairs follow the same seam across adjacent stones.
	private static Block paving(int u,int d,int kerb) {
		int side=d-300,edge=Math.abs(side);
		if (Math.abs(u-316)<=4 && edge<=4) return crossing(u-316,side);
		if (drive(u) || lane(u)) return edge==kerb-1 ? Blocks.POLISHED_ANDESITE:
				edge<=1?Blocks.STONE_BRICKS:Blocks.ANDESITE;
		int drift=u>=224 && u<238 || u>=271 && u<279 || u>=303 && u<311?1:
				u>=249 && u<258 || u>=286 && u<295 || u>=322 && u<329?-1:0;
		int track=Math.abs(side-drift);
		double wear=noise(u,d,4)+noise(u+13,d,2)*.34;
		if (edge==kerb-1 && kerb>3)
			return wear<-.35?Blocks.ANDESITE:Blocks.POLISHED_ANDESITE;
		if (track<=1) return wear<-.16?Blocks.COBBLESTONE:
				wear>.48?Blocks.CRACKED_STONE_BRICKS:Blocks.STONE_BRICKS;
		if (track==2 && wear<-.28) return Blocks.COBBLESTONE;
		return wear<-.53?Blocks.MOSSY_COBBLESTONE:wear>.28?Blocks.STONE_BRICKS:Blocks.ANDESITE;
	}

	// An old compass of setts where the two workshops face the orchard cut.
	private static Block crossing(int u,int d) {
		if (u==-4 && d==0) return Blocks.CHISELED_COPPER.waxed().unaffected();
		int a=Math.abs(u),b=Math.abs(d),r=a+b;
		if (r==0) return Blocks.POLISHED_ANDESITE;
		if (r==4) return a==0 || b==0?Blocks.CHISELED_STONE_BRICKS:Blocks.SMOOTH_STONE;
		if (r==3 && a*b!=0) return Blocks.POLISHED_ANDESITE;
		if (r>=7) return Blocks.COBBLESTONE;
		return r==1 || r==5?Blocks.ANDESITE:Blocks.STONE_BRICKS;
	}

	private static Block sideRoad(int u,int d,double wear) {
		if (d==277 || d==325) return wear<-.24?Blocks.COBBLESTONE:Blocks.ANDESITE;
		if (Math.abs(d-300)<=6) return Blocks.STONE_BRICKS;
		return wear>.35?Blocks.ANDESITE:wear<-.25?Blocks.COBBLESTONE:Blocks.PACKED_MUD;
	}

	static void paint(KingdomCanvas c) {
		if (!c.near(-381,-326,-204,-275)) return;
		seaWall(c);
		southWall(c);
		if (c.near(-237,-292,-226,-285)) overlook(c);
		for (Oak t:OAKS) if (c.near(-t.u-9,-t.d-9,-t.u+9,-t.d+9)) tree(c,t);
		if (c.near(-340,-308,-257,-292)) beds(c);
		fronts(c,266,12,0);
		fronts(c,300,14,1);
		fronts(c,332,14,2);
		OrangeYards.paint(c);
		if (c.near(-376,-316,-348,-284)) {
			WardenHouse.paint(new KingdomCanvas(c.index,-315-c.minZ,c.minX+362,
					(a,h,b,state)->c.state(b-362,15+h,-300-a,state.rotate(Rotation.COUNTERCLOCKWISE_90))));
		}
	}

	private static void overlook(KingdomCanvas c) {
		c.box(-233,10,-290,-230,13,-290,Blocks.ANDESITE);
		c.box(-233,14,-290,-230,16,-290,Blocks.AIR);
		for (int x=-232;x<=-231;x++) c.stair(x,14,-290,Blocks.SPRUCE_STAIRS,Direction.NORTH);
		c.put(-230,14,-290,Blocks.STRIPPED_OAK_WOOD);
		c.put(-233,14,-290,Blocks.STRIPPED_OAK_WOOD);
		c.put(-230,15,-290,Blocks.POTTED_ORANGE_TULIP);
		c.put(-233,15,-290,Blocks.LANTERN);

		// Dry stone at the exposed lip, turf covering its two low returns.
		for (int u=227;u<=236;u++) {
			int span=Math.min(u-227,236-u);
			c.box(-u,15,-286,-u,16,-286,Blocks.AIR);
			c.box(-u,10,-286,-u,12,-286,span==1?Blocks.MOSSY_COBBLESTONE:Blocks.ANDESITE);
			c.put(-u,13,-286,span<2?Blocks.GRASS_BLOCK:Blocks.STONE_BRICKS);
			c.put(-u,14,-286,span==0?Blocks.OXEYE_DAISY:span==1?Blocks.SHORT_GRASS:Blocks.ANDESITE_SLAB);
		}
	}

	private static void beds(KingdomCanvas c) {
		// The dyer's tulips face the shaded white flowers on the opposite walk.
		deck(c,262,293,12,Blocks.ORANGE_TULIP,Blocks.ORANGE_TULIP,Blocks.POPPY);
		deck(c,269,307,12,Blocks.AZURE_BLUET,Blocks.OXEYE_DAISY,Blocks.OXEYE_DAISY,Blocks.AZURE_BLUET);
		deck(c,294,293,14,Blocks.ALLIUM,Blocks.AZURE_BLUET,Blocks.ALLIUM);
		deck(c,303,307,14,Blocks.ORANGE_TULIP,Blocks.OXEYE_DAISY);
		deck(c,324,293,14,Blocks.POPPY,Blocks.RED_TULIP,Blocks.ORANGE_TULIP,Blocks.ORANGE_TULIP);
		c.put(-269,13,-306,Blocks.STRIPPED_SPRUCE_WOOD);
		c.put(-269,14,-306,Blocks.LANTERN);
		c.put(-296,15,-294,Blocks.STRIPPED_SPRUCE_WOOD);
		c.put(-296,16,-294,Blocks.POTTED_FERN);
		c.put(-327,15,-294,Blocks.STRIPPED_SPRUCE_WOOD);
		c.put(-327,16,-294,Blocks.LANTERN);
	}

	private static void deck(KingdomCanvas c,int u,int d,int y,Block... flowers) {
		int edge=d<300?d+1:d-1;
		for (int i=0;i<flowers.length;i++) {
			int x=-u-i;
			c.put(x,y,-d,Blocks.ROOTED_DIRT);
			c.put(x,y+1,-d,i==0?Blocks.MOSS_BLOCK:Blocks.GRASS_BLOCK);
			c.put(x,y+2,-d,flowers[i]);
			c.put(x,y,-edge,Blocks.STRIPPED_SPRUCE_WOOD);
			c.put(x,y+1,-edge,d<300?Blocks.ACACIA_SLAB:Blocks.SPRUCE_SLAB);
			c.put(x,y+2,-edge,Blocks.AIR);
		}
	}

	private static void fronts(KingdomCanvas c,int u,int floor,int address) {
		if (c.near(-u-10,-322,-u+10,-310)) {
			OrangeNeighbours.paint(new KingdomCanvas(c.index,c.minX+u,c.minZ+310,
					(x,y,z,state)->c.state(x-u,floor+y,z-310,state)),address);
		}
		if (c.near(-u-10,-290,-u+10,-278)) {
			OrangeRow.paint(new KingdomCanvas(c.index,-u-c.minX-15,-305-c.minZ,
					(x,y,z,state)->c.state(-u-x,floor+y,-290-z,state.rotate(Rotation.CLOCKWISE_180))),address);
		}
	}

	// From the water the climb reads as a succession of recessed flood arches.
	// The central grate sits a full block behind the limestone reveal.
	private static void seaWall(KingdomCanvas c) {
		if (!c.near(-252,-326,-212,-304)) return;
		for (int u=212;u<=252;u++) {
			int x=-u,y=road(u),bay=(u-212)%10,side=Math.abs(bay-5);
			int spring=road(u-bay+1)-1;
			int rise=spring-Math.max(0,side-1);
			c.box(x,-5,-304,x,y,-304,Blocks.STONE_BRICKS);
			c.box(x,-5,-305,x,2,-305,Blocks.TUFF_BRICKS);
			if (side==5) {
				c.box(x,-5,-306,x,4,-305,Blocks.POLISHED_TUFF);
				c.box(x,5,-305,x,y,-305,Blocks.SMOOTH_SANDSTONE);
				c.put(x,y,-306,Blocks.CHISELED_SANDSTONE);
				c.put(x,y+1,-305,Blocks.SMOOTH_STONE_SLAB);
			} else if (side>=4 || spring<6) {
				c.box(x,3,-305,x,y,-305,side==4?Blocks.CUT_SANDSTONE:Blocks.STONE_BRICKS);
			} else {
				c.box(x,3,-304,x,rise-1,-304,side<=1?Blocks.DEEPSLATE_TILES:Blocks.POLISHED_TUFF);
				if (side<=1) c.box(x,4,-305,x,rise-1,-305,Blocks.IRON_BARS);
				c.box(x,rise,-305,x,y,-305,Blocks.STONE_BRICKS);
				c.put(x,rise,-305,side==0?Blocks.CHISELED_SANDSTONE:Blocks.SMOOTH_SANDSTONE);
				if (side==0) c.put(x,3,-305,Blocks.OCHRE_FROGLIGHT);
			}
			c.put(x,y,-305,Blocks.POLISHED_ANDESITE);
			if (side==5) {
				c.put(x,y+1,-304,Blocks.CHISELED_STONE_BRICKS);
				c.put(x,y+2,-304,Blocks.LANTERN);
			} else c.put(x,y+1,-304,Blocks.STONE_BRICK_SLAB);
		}
		// The wall wraps around the headland, west of the bridge. Shallow buttresses meet the tide.
		for (int d=305;d<=325;d++) {
			boolean pier=(d-305)%5==0;
			c.box(-252,-5,-d,-252,4,-d,Blocks.TUFF_BRICKS);
			c.box(-252,5,-d,-252,11,-d,pier?Blocks.SMOOTH_SANDSTONE:Blocks.STONE_BRICKS);
			if (pier) {
				c.box(-251,-5,-d,-251,7,-d,Blocks.POLISHED_TUFF);
				c.put(-251,8,-d,Blocks.CUT_SANDSTONE);
				c.put(-251,9,-d,Blocks.SMOOTH_STONE_SLAB);
			}
			c.put(-252,12,-d,Blocks.POLISHED_ANDESITE);
			c.put(-252,13,-d,pier?Blocks.CHISELED_STONE_BRICKS:Blocks.STONE_BRICK_SLAB);
		}
	}

	// The south service walk overlooks the moat until the ridge rises to meet it.
	private static void southWall(KingdomCanvas c) {
		if (!c.near(-282,-277,-244,-275)) return;
		for (int u=244;u<=282;u++) {
			int top=u<253?3+u-244:12;
			boolean pier=(u-253)%7==0;
			c.box(-u,0,-276,-u,top,-276,pier?Blocks.POLISHED_ANDESITE:Blocks.STONE_BRICKS);
			c.box(-u,0,-276,-u,Math.min(4,top),-276,Blocks.TUFF_BRICKS);
			if (pier) {
				c.box(-u,0,-275,-u,top-3,-275,Blocks.POLISHED_TUFF);
				c.put(-u,top-2,-275,Blocks.CHISELED_STONE_BRICKS);
				c.put(-u,top-1,-275,Blocks.STONE_BRICK_SLAB);
			}
			c.put(-u,top+1,-276,pier?Blocks.CHISELED_STONE_BRICKS:Blocks.STONE_BRICK_SLAB);
			if (pier) c.put(-u,top+2,-276,Blocks.LANTERN);
		}
	}

	// Root, fork height, reach along the street and reach across the street.
	private record Oak(int u,int d,int fork,int lean,int reach) {}
	private static final Oak[] OAKS={
			new Oak(221,295,6, 2,3),new Oak(237,295,8,-4,5),new Oak(247,295,5, 3,4),
			new Oak(258,306,7, 4,5),new Oak(260,294,5,-3,3),new Oak(273,293,8, 4,6),
			new Oak(279,306,6,-4,4),new Oak(287,294,7,-3,5),new Oak(291,307,8,-3,4),
			new Oak(306,294,7, 1,3),new Oak(309,307,8,-3,4),new Oak(322,293,8, 3,5),
			new Oak(325,307,10,-4,3),new Oak(337,293,9,-3,3),new Oak(340,307,11,-2,3)
	};

	private static void tree(KingdomCanvas c,Oak t) {
		int u=t.u,d=t.d,y=level(u,d),towards=Integer.signum(300-d);
		int top=y+t.fork,tip=d+towards*t.reach;
		int w=t.fork>6?4:3;
		tuft(c,u+t.lean,top+1,tip,w,Blocks.OAK_LEAVES);
		tuft(c,u-t.lean,top+2,d+towards,w-1,Blocks.AZALEA_LEAVES);
		tuft(c,u-t.lean/2,top+3,tip+towards,3,Blocks.OAK_LEAVES);
		tuft(c,u,top+4,d+towards*2,w,t.fork==7?Blocks.BIRCH_LEAVES:Blocks.OAK_LEAVES);

		c.box(-u,y-2,-d,-u,y,-d,Blocks.ROOTED_DIRT);
		c.box(-u,y+1,-d,-u,top+2,-d,Blocks.OAK_LOG);
		int crook=u+Integer.signum(t.lean);
		c.box(-crook,top-2,-d,-crook,top,-d,Blocks.OAK_WOOD);
		c.line(-crook,top-1,-d,-u-t.lean,top+1,-tip,Blocks.OAK_WOOD);
		c.line(-u,top,-d,-u+t.lean,top+2,-d-towards,Blocks.OAK_WOOD);
		c.line(-u,top+1,-d,-u+t.lean/2,top+3,-tip,Blocks.OAK_WOOD);
		c.line(-u,top+2,-d,-u,top+4,-d-2*towards,Blocks.OAK_WOOD);
	}

	private static void tuft(KingdomCanvas c,int u,int top,int d,int w,Block leaf) {
		for (int a=-w;a<=w;a++) for (int b=-w;b<=w;b++) {
			int x=u+a,z=d+b;
			if (x>=327 && Math.abs(z-300)<Math.min(6,(x-325)/3) || x>=348 || x>=252 && (z<=292 || z>=308)) continue;
			if (Math.abs(x-316)<=4 && Math.abs(z-300)<=4) continue;
			if (z>300 && x>=329 && x<=335 && top<28) continue;
			int seed=hash(x+top,z);
			double r=w+.42*noise(x,z,3)+(seed%5-2)*.18;
			double n=1-(a*a+b*b)/(r*r);
			if (n<=0) continue;
			int h=(int)Math.round(Math.sqrt(n)*(w-1));
			int low=Math.max(level(x,z)+4,top-h-(seed%9==0?1:0));
			if (low<=top+h) c.box(-x,low,-z,-x,top+h,-z,leaf);
		}
	}
}
