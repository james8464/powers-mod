package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;
import static net.minecraft.world.level.block.Blocks.BLACKSTONE;
import static net.minecraft.world.level.block.Blocks.CHISELED_COPPER;
import static net.minecraft.world.level.block.Blocks.CHISELED_TUFF_BRICKS;
import static net.minecraft.world.level.block.Blocks.COPPER_GRATE;
import static net.minecraft.world.level.block.Blocks.CUT_COPPER;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_TILES;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_TILE_SLAB;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_TILE_STAIRS;
import static net.minecraft.world.level.block.Blocks.IRON_BARS;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE;
import static net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE_STAIRS;
import static net.minecraft.world.level.block.Blocks.POLISHED_DEEPSLATE;
import static net.minecraft.world.level.block.Blocks.POLISHED_DEEPSLATE_STAIRS;
import static net.minecraft.world.level.block.Blocks.POLISHED_TUFF;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;

/** Fresh water for the shelter. Two stills share the west return line.
 * Heights are measured from the laboratory floor. The upper deck is at 36. */
final class BeaconCondensers {
	private static final Block PIPE=CUT_COPPER.waxed().exposed(), SHEET=CUT_COPPER.waxed().weathered();
	private static final Block OLD=CUT_COPPER.waxed().oxidized(), NUT=CHISELED_COPPER.waxed().exposed();
	private static final Block GRATE=COPPER_GRATE.waxed().weathered(), SCREEN=COPPER_GRATE.waxed().exposed();
	private static final Block CAST=POLISHED_DEEPSLATE, BAND=DEEPSLATE_TILES, LIP=DEEPSLATE_TILE_SLAB;
	private static final int[] BOTH={-1,1};

	private BeaconCondensers() {}

	static void paint(KingdomCanvas c,KingdomLot p) {
		if (c.near(-44,-43,-6,-18)) northFeed(p);
		if (c.near(-27,19,7,43)) southFeed(p);
		if (c.near(-32,-24,-17,-5)) {
			drum(p.at(-26,-16,0),true);
			gantry(p);
		}
		if (c.near(-22,16,-9,26)) drum(p.at(-16,21,1),false);
		if (c.near(-31,-10,-22,23)) returnLine(p);
		if (c.near(-26,-26,26,26)) skylight(c);
		if (c.near(-21,-29,31,27)) apron(p);
		if (c.near(15,9,34,26)) intake(p);
		if (c.near(-10,-28,4,-24)) breather(p);
	}

	// The low intake turns into the foot of the stack, not into open air.
	// Beside it, the high line follows the north wall up to the first vessel.
	private static void northFeed(KingdomLot p) {
		p.box(-39,14,-40,-38,15,-37,PIPE);
		p.box(-42,14,-38,-39,15,-37,PIPE);
		p.box(-40,13,-39,-37,13,-38,CAST);
		p.box(-41,14,-39,-41,16,-36,BAND);
		p.box(-37,13,-42,-37,16,-41,CAST);
		p.put(-37,15,-43,NUT);
		p.box(-38,16,-41,-36,16,-41,LIP);
		// Sister connection on the other side of the fan.
		p.box(-9,13,-40,-6,16,-40,CAST);
		p.box(-8,14,-40,-7,15,-40,PIPE);
		p.box(-11,13,-42,-11,16,-41,CAST);
		p.put(-11,15,-43,NUT);

		p.box(-37,19,-36,-36,20,-32,PIPE);
		p.box(-36,19,-32,-35,20,-20,PIPE);
		p.box(-36,20,-21,-35,42,-20,PIPE);
		p.box(-35,41,-21,-29,42,-20,PIPE);
		for (int y : new int[]{22,29,35,40}) {
			p.box(-37,y,-22,-34,y,-19,CAST);
			p.box(-36,y,-21,-35,y,-20,SHEET);
			p.put(-37,y,-20,NUT);
		}
		p.box(-33,41,-22,-33,42,-19,BAND);
		p.box(-33,43,-21,-33,43,-20,LIP);
		p.box(-33,37,-21,-33,40,-20,CAST);
		p.corbel(-34,40,-20,DEEPSLATE_TILE_STAIRS,EAST);
	}

	// A narrower return shoulder takes the weight of the feed on the south wall.
	private static void southFeed(KingdomLot p) {
		p.box(3,13,40,6,16,40,CAST);
		p.box(4,14,40,5,15,40,PIPE);
		p.box(1,13,41,1,16,42,CAST);
		p.put(1,15,43,NUT);
		p.box(-24,16,40,-23,27,41,SHEET);
		p.box(-24,26,31,-23,27,41,SHEET);
		p.box(-24,26,31,-23,41,32,PIPE);
		p.box(-24,40,20,-23,41,32,PIPE);
		p.box(-23,40,20,-21,41,21,PIPE);
		for (int y : new int[]{18,23,27}) {
			p.box(-25,y,39,-22,y,42,BAND);
			p.put(-24,y,42,NUT);
		}
		for (int y : new int[]{30,35,39}) {
			p.box(-25,y,30,-22,y,33,CAST);
			p.put(-23,y,33,NUT);
		}
		p.box(-25,25,36,-22,28,36,BAND);
		p.box(-24,28,36,-23,28,36,LIP);
		p.box(-24,37,27,-23,39,27,CAST);
		p.box(-25,40,27,-22,41,27,CAST);
		p.box(-24,42,27,-23,42,27,LIP);
		p.corbel(-24,39,28,DEEPSLATE_TILE_STAIRS,NORTH);
	}

	// The cross section is laid out by course. Wide riveted hoops sit proud
	// of the copper jacket and continue all the way down to the two saddles.
	private static final int[] LARGE={1,3,3,4,4,4,3,3,1}, SMALL={1,2,3,3,3,2,1};

	private static void drum(KingdomLot p,boolean large) {
		int[] shape=large?LARGE:SMALL;
		int length=large?6:4, radius=shape.length/2, centre=38+radius;
		for (int z=-length;z<=length;z++) {
			boolean hoop=Math.abs(z)==length-2;
			for (int h=0;h<shape.length;h++) {
				int y=38+h, w=shape[h];
				Block skin=h==0?CAST:h<radius?OLD:h==radius && !large?PIPE:SHEET;
				if (Math.abs(z)==length) skin=CAST;
				if (hoop) {
					skin=BAND;
					w++;
				}
				p.box(-w,y,z,w,y,z,skin);
				if (hoop && h==radius) for (int s:BOTH) p.put(s*w,y,z,NUT);
			}
			if (hoop) {
				p.box(-radius,37,z,radius,37,z,CAST);
				p.box(-2,centre+radius+1,z,2,centre+radius+1,z,LIP);
				for (int s:BOTH) {
					p.box(s*radius,38,z,s*radius,centre-1,z,CAST);
					p.stair(s*(radius+1),37,z,POLISHED_DEEPSLATE_STAIRS,s<0?EAST:WEST);
				}
			}
		}
		// Inspection glass in the dished end, lit from inside the chamber.
		for (int s:BOTH) {
			int end=s*(length+1);
			for (int k=-radius+1;k<radius;k++) {
				int w=shape[k+radius]-1;
				p.box(-w,centre+k,end,w,centre+k,end,PIPE);
			}
			p.box(-1,centre-1,end,1,centre+1,end,CAST);
			p.put(0,centre,end,s==1?OCHRE_FROGLIGHT:NUT);
			if (s==1) p.put(0,centre,end+1,SCREEN);
		}
		int high=centre+radius;
		p.box(-1,high+1,-1,1,high+1,1,CAST);
		p.box(0,high+2,0,0,high+3,0,PIPE);
		p.box(-1,high+3,0,1,high+3,0,NUT);
		p.box(-1,high+4,0,1,high+4,0,LIP);
	}

	// Two clear treads right up to the service grate. Sight glass and lamps
	// stay outside the line of travel, including at both landings.
	private static void gantry(KingdomLot p) {
		var rail=p.at(-18,0,3);
		for (int i=0;i<5;i++) {
			int z=-7-i, y=37+i;
			for (int x=-20;x<=-19;x++) {
				p.stair(x,y,z,POLISHED_ANDESITE_STAIRS,NORTH);
				if (i>0) p.put(x,y-1,z,CAST);
			}
			p.put(-18,y,z,BAND);
			rail.across(-z,y+1,0,IRON_BARS);
			p.put(-21,y,z,BAND);
		}
		p.box(-21,41,-23,-18,41,-12,CAST);
		p.box(-20,41,-22,-19,41,-12,GRATE);
		for (int z : new int[]{-22,-17,-12}) {
			p.box(-19,37,z,-19,40,z,CAST);
			p.box(-19,37,z-1,-19,37,z+1,BAND);
			p.corbel(-20,40,z,DEEPSLATE_TILE_STAIRS,EAST);
			p.corbel(-18,40,z,DEEPSLATE_TILE_STAIRS,WEST);
			p.box(-21,41,z,-18,41,z,CAST);
		}
		for (int z=-22;z<=-12;z++) rail.across(-z,42,0,IRON_BARS);
		for (int x=-21;x<=-18;x++) p.across(x,42,-23,IRON_BARS);
		for (int z : new int[]{-22,-12}) {
			p.put(-18,42,z,CHISELED_TUFF_BRICKS);
			p.put(-18,43,z,LANTERN);
		}
		p.box(-22,42,-17,-21,44,-15,CAST);
		p.box(-21,42,-16,-21,44,-16,STAINED_GLASS.lightBlue());
		p.put(-22,43,-16,OCHRE_FROGLIGHT);
		p.put(-21,44,-17,NUT);
	}

	// A high manifold links the two vessels. People can still walk under it.
	private static void returnLine(KingdomLot p) {
		p.box(-28,40,-10,-27,41,20,PIPE);
		p.box(-28,40,20,-24,41,21,PIPE);
		for (int z:new int[]{-6,2,14,19}) {
			p.box(-29,37,z,-29,40,z,CAST);
			p.box(-29,39,z,-27,39,z,BAND);
			p.box(-29,40,z,-26,41,z,BAND);
			p.box(-28,42,z,-27,42,z,LIP);
			p.put(-26,41,z,NUT);
			p.corbel(-28,38,z,POLISHED_DEEPSLATE_STAIRS,WEST);
		}
		// Valve head, caged relief vent and rain hood.
		p.box(-29,40,7,-26,43,10,SHEET);
		p.box(-29,42,7,-26,42,10,BAND);
		for (int z:new int[]{7,10}) {
			p.box(-29,37,z,-29,39,z,CAST);
			p.box(-30,37,z,-28,37,z,BAND);
			p.corbel(-28,39,z,DEEPSLATE_TILE_STAIRS,WEST);
		}
		p.box(-29,44,7,-26,44,10,GRATE);
		p.box(-28,44,8,-27,44,9,BLACKSTONE);
		p.box(-30,45,6,-25,45,11,LIP);
		p.box(-29,45,7,-26,45,10,CAST);
		p.box(-28,46,8,-27,46,9,NUT);
	}

	// The inner glazing course overlaps the outer lip without covering the winch,
	// sighting vanes and the existing lanterns on the brick curb untouched.
	private static void skylight(KingdomCanvas c) {
		for (int x=Math.max(c.minX,-25);x<=Math.min(c.minX+15,25);x++)
			for (int z=Math.max(c.minZ,-25);z<=Math.min(c.minZ+15,25);z++) {
				int a=Math.abs(x),b=Math.abs(z), r=a+b;
				if (r<=12 && r%3==0) {
					boolean rib=a==0 || b==0 || a==b;
					c.put(x,36+(15-r)/3,z,rib?CAST:STAINED_GLASS.lightGray());
				}
				if (r==24) c.put(x,36,z,Math.min(a,b)%6==0?NUT:CAST);
				if (r==25 && Math.min(a,b)<=2) c.put(x,36,z,POLISHED_TUFF);
			}
	}

	// The rain channels run flush with the deck, stepping around the feet
	// of the intakes. A bolted access cover marks the branch to the sea.
	private static void apron(KingdomLot p) {
		p.box(-20,36,-25,20,36,-25,POLISHED_TUFF);
		p.box(18,36,-29,20,36,-25,POLISHED_ANDESITE);
		p.box(9,36,-26,17,36,-26,GRATE);
		p.box(-19,36,-26,-10,36,-26,GRATE);
		p.put(17,36,-26,NUT);
		p.box(28,36,-14,29,36,16,POLISHED_TUFF);
		p.box(29,36,-13,29,36,13,GRATE);
		p.box(29,36,-10,31,36,-4,CAST);
		p.box(29,36,-9,31,36,-5,SCREEN);
		p.box(30,36,-9,30,36,-5,PIPE);
		p.put(30,36,-10,NUT);
		p.put(30,36,-4,NUT);
		p.box(-20,36,26,24,36,26,POLISHED_TUFF);
		p.box(-19,36,26,-8,36,26,GRATE);
		p.box(9,36,26,22,36,26,GRATE);
		p.box(8,36,21,11,36,25,CAST);
		p.box(9,36,22,10,36,24,SCREEN);
		p.put(8,36,23,NUT);
		p.put(11,36,23,NUT);
	}

	private static void intake(KingdomLot p) {
		// A pair of low fan boxes share a trunk over the east wall.
		p.box(26,37,18,34,39,19,SHEET);
		p.box(31,38,17,31,40,20,CAST);
		p.box(31,37,17,31,37,20,BAND);
		p.box(33,36,18,34,38,19,PIPE);
		for (int z:new int[]{13,21}) {
			int x=z==13?24:21;
			p.box(x-4,37,z-3,x+4,37,z+3,BAND);
			p.box(x-3,38,z-3,x+3,39,z+3,CAST);
			p.box(x-4,38,z-2,x+4,39,z+2,SHEET);
			p.box(x-4,39,z-1,x+4,39,z+1,BLACKSTONE);
			p.box(x+2,37,Math.min(18,z),27,39,Math.max(19,z),SHEET);
			for (int j=-2;j<=2;j+=2) {
				p.box(x-3,40,z+j,x+3,40,z+j,GRATE);
				for (int u=-3;u<=3;u++) p.stair(x+u,40,z+j-1,DEEPSLATE_TILE_STAIRS,SOUTH);
			}
			for (int s:BOTH) p.box(x+4*s,40,z-2,x+4*s,40,z+2,LIP);
			p.put(x-3,39,z,OCHRE_FROGLIGHT);
		}
	}

	private static void breather(KingdomLot p) {
		p.box(-9,37,-27,3,37,-25,CAST);
		p.box(-8,38,-27,2,38,-25,SHEET);
		p.box(-8,39,-27,2,39,-25,LIP);
		for (int x=-7;x<=1;x++) {
			p.put(x,38,-27,GRATE);
			p.put(x,38,-25,GRATE);
			p.put(x,38,-26,BLACKSTONE);
		}
		for (int x:new int[]{-8,-3,2}) {
			p.box(x,37,-27,x,39,-25,BAND);
			p.box(x,40,-27,x,40,-25,LIP);
		}
	}
}
