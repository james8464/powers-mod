package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Join the raised seats to the public floor while leaving the survey routes open below.
 * The organ faces north. The dome and the stair out of the sun court face south. */
final class CourtSeats extends CrownWing {
	private static final Block EMBER=Blocks.SHROOMLIGHT;
	private static final Block IRON=Blocks.POLISHED_BLACKSTONE;
	private static final Block ASH=Blocks.CHISELED_DEEPSLATE;
	private static final Block VEIN=Blocks.GILDED_BLACKSTONE;
	private static final Block RED=Blocks.RED_NETHER_BRICKS;
	private static final Block SUN=Blocks.OCHRE_FROGLIGHT;
	private static final Block INLAY=Blocks.CHISELED_QUARTZ_BLOCK;
	private static final Block BLUE=Blocks.WOOL.blue();

	private final boolean dark;

	private CourtSeats(KingdomCanvas c,boolean dark) {
		super(c);
		this.dark=dark;
	}

	static void place(RealmLandscape land,boolean dark) {
		int x=land.minX-SovereignCourt.X,z=land.minZ-SovereignCourt.Z;
		if (x>12 || x+15< -12 || z>(dark ? 138 : 28) || z+15<(dark ? 109 : -6)) return;
		var canvas=new KingdomCanvas(dark ? 5 : 2,x,z,(u,y,v,b)->
				land.state(u+SovereignCourt.X,64+y,v+SovereignCourt.Z,b));
		new CourtSeats(canvas,dark).build();
	}

	@Override void build() {
		if (dark) {
			undercroft();
			choir();
		} else {
			sunStair();
			coronation();
		}
	}

	// The aisle previously cut a five-wide slot through the choir. A tile vault
	// now carries the upper carpet. Two stair flights still rise on either side.
	private void undercroft() {
		for (int z=114;z<=136;z++) {
			int bay=(z-114)%5;
			for (int x=-2;x<=2;x++) {
				int a=Math.abs(x);
				c.put(x,5,z,a==2 ? RED : a==0 && bay==0 ? VEIN : Blocks.WOOL.red());
				if (a==2 || bay==0 && a>0) c.put(x,4,z,bay==0 ? ASH : IRON);
				if (a==0 && bay==0) c.put(x,4,z,VEIN);
				if (a==1 && bay!=0) c.put(x,4,z,Blocks.POLISHED_BLACKSTONE_BRICK_SLAB);
				if (a==2) c.put(x,0,z,bay==0?ASH:Blocks.POLISHED_BLACKSTONE_BRICKS);
				if (a==1) c.put(x,0,z,bay==2?VEIN:RED);
				if (a==0) c.put(x,0,z,bay==0?IRON:Blocks.DYED_TERRACOTTA.red());
			}
			for (int s:SIDES) {
				int x=s*3;
				c.box(x,1,z,x,3,z,bay==0 ? ASH : BLACK);
				if (bay==0) {
					c.put(x,1,z,Blocks.POLISHED_BLACKSTONE_BRICKS);
					c.put(x,3,z,VEIN);
				} else if (bay==2 || bay==3) {
					// Pairs of recessed burial niches, one bank sealed.
					boolean sealed=z>=135 && s>0;
					c.put(x,1,z,Blocks.CHISELED_POLISHED_BLACKSTONE);
					if (sealed) c.put(x,2,z,IRON);
					else new KingdomLot(c,x,z,1).across(0,2,0,Blocks.IRON_BARS);
					c.put(4*s,2,z,sealed?VEIN:bay==2?EMBER:RED);
					c.put(x,3,z,RED);
					c.put(2*s,4,z,bay==2?VEIN:ASH);
				} else {
					c.put(x,2,z,Blocks.POLISHED_BASALT);
				}
			}
		}
		// One covered light at the blind end of the passage below the organ.
		c.box(-2,1,137,2,4,137,ASH);
		c.box(0,2,137,0,3,137,EMBER);
		for (int s:SIDES) {
			c.put(s,2,137,VEIN);
			c.box(7*s,1,110,8*s,2,112,BLACK);
			c.box(7*s,3,111,7*s,4,111,ASH);
			c.put(7*s,5,111,EMBER);
			c.put(7*s,6,111,Blocks.POLISHED_BLACKSTONE_SLAB);
		}
	}

	private void choir() {
		// Leave breathing room in front of the organ. Two banks of black
		// pinions fold around a carved seat, each tipped with a slit of fire.
		c.box(-3,6,131,3,10,134,AIR);
		for (int s:SIDES) {
			for (int i=0;i<4;i++) {
				int x=s*(4+2*i), z=133-i*2, high=16+i*4;
				brace(s*3,8,z,x,high-3,z,BLACK);
				c.box(s*3,7,z,s*3,9,133,IRON);
				c.box(x,high-5,z,x,high,z,IRON);
				c.box(x,high-4,z-1,x,high-1,z-1,RED);
				c.put(x,high-2,z-2,EMBER);
				c.put(x,high+1,z,VEIN);
				c.put(x,high+2,z,Blocks.POLISHED_BLACKSTONE_WALL);
			}
			c.box(3*s,6,128,3*s,13,131,BLACK);
			c.box(3*s,10,127,3*s,12,127,RED);
			c.put(3*s,13,127,VEIN);
			c.box(2*s,6,128,2*s,7,131,IRON);
			c.put(2*s,7,128,VEIN);
			c.put(2*s,8,128,Blocks.POLISHED_BLACKSTONE_SLAB);
			for (int z=120;z<=126;z+=3) {
				c.put(4*s,6,z,ASH);
				c.put(4*s,7,z,Blocks.POLISHED_BLACKSTONE_WALL);
				c.put(4*s,8,z,EMBER);
				c.put(4*s,9,z,Blocks.RED_NETHER_BRICK_SLAB);
			}
		}
		for (int x=-2;x<=2;x++) {
			int a=Math.abs(x),h=15-a*2;
			c.box(x,6,131,x,h,132,BLACK);
			c.box(x,6,130,x,h-2,130,a==2 ? ASH : Blocks.WOOL.red());
			c.put(x,h-1,130,VEIN);
			c.box(x,h,131,x,h+3,131,IRON);
			c.put(x,h+4,131,Blocks.POLISHED_BLACKSTONE_WALL);
			if (a<2) c.stair(x,6,129,Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS,Direction.SOUTH);
		}
		c.put(0,12,130,EMBER);
		c.put(0,12,129,Blocks.STAINED_GLASS.red());
		// A split crown worked into the seat back. One tooth is missing on the right.
		for (int s:SIDES) {
			c.box(s,8,129,s,10,129,Blocks.RED_NETHER_BRICK_WALL);
			c.put(s,11,129,VEIN);
			c.put(s*2,10,129,Blocks.CHISELED_POLISHED_BLACKSTONE);
			c.put(s*2,11,129,Blocks.POLISHED_BLACKSTONE_WALL);
			c.put(s*2,12,129,s<0?VEIN:Blocks.POLISHED_BLACKSTONE_SLAB);
			c.box(s*3,10,126,s*3,12,126,Blocks.IRON_BARS);
		}
		c.put(0,9,129,Blocks.CHISELED_POLISHED_BLACKSTONE);
		c.put(0,10,129,VEIN);
		c.put(0,11,129,IRON);
	}

	// Two low flights meet a wide landing over the crypt. A single broad
	// flight continues to the throne. Walkers can pass below without ducking.
	private void sunStair() {
		for (int z=7;z<=26;z++) {
			int h=z<14 ? 21-z : z<20 ? 7 : 27-z;
			for (int x=-6;x<=6;x++) {
				int a=Math.abs(x);
				if (a<3 && z>19) continue;
				if (a>=3) {
					// Keep the blue lancets and their lanterns below the landing.
					int base=a<=5 && z<=18 ? 6 : 1;
					c.box(x,base,z,x,h,z,a==6 ? INLAY : IVORY);
					c.box(x,h+1,z,x,15,z,AIR);
				} else {
					c.box(x,7,z,x,h,z,IVORY);
				}
				if (z>=14 && z<=19) {
					c.put(x,h,z,z==14 || z==19 ? GOLD : a==5 ? DARK : a==4 ? INLAY : BLUE);
				} else {
					Block b=a==6 || a==3 && z>=20 ? Blocks.DARK_PRISMARINE_STAIRS : Blocks.QUARTZ_STAIRS;
					c.stair(x,h,z,b,Direction.NORTH);
				}
			}
			for (int s:SIDES) {
				int x=7*s;
				c.box(x,1,z,x,h,z,IVORY);
				c.put(x,h+1,z,GOLD);
				c.put(x,h+2,z,Blocks.SMOOTH_QUARTZ_SLAB);
				if (z==7 || z==14 || z==19 || z==25) {
					c.box(x,h+2,z,x,h+3,z,INLAY);
					c.put(x,h+4,z,SUN);
					c.put(x,h+5,z,Blocks.QUARTZ_SLAB);
				}
			}
		}
	}

	private void coronation() {
		// A sunburst in a lapis setting. The rim projects from the tall
		// backing, with the spindle and the tips picked out in gold.
		for (int x=-6;x<=6;x++) {
			int a=Math.abs(x);
			c.box(x,14,-5,x,26,-5,a==6 ? GOLD : BLUE);
			for (int dy=-6;dy<=6;dy++) {
				int r=CourtStone.radius(x,dy);
				if (r>6) continue;
				boolean ray=x==0 || dy==0 || a==Math.abs(dy);
				Block glass=r==6 ? GOLD : r<=2 ? SUN : ray ? INLAY : Blocks.STAINED_GLASS.cyan();
				c.put(x,25+dy,-4,glass);
				if (r==6 && ray) c.put(x,25+dy,-3,SUN);
			}
			if (a<=4) {
				c.put(x,14,0,a==0 ? SUN : a==3 ? GOLD : IVORY);
				if (a<=1) c.stair(x,15,-1,Blocks.QUARTZ_STAIRS,Direction.NORTH);
				c.box(x,15,-3,x,18+a,-3,INLAY);
				c.box(x,15,-2,x,17+a,-2,a<2 ? BLUE : GOLD);
				c.put(x,18+a,-2,a==0 ? SUN : INLAY);
			}
		}
		for (int s:SIDES) {
			c.put(s,18,-1,Blocks.CHISELED_QUARTZ_BLOCK);
			c.box(s,19,-1,s,21,-1,Blocks.QUARTZ_PILLAR);
			c.put(s,22,-1,GOLD);
			c.box(2*s,15,-1,2*s,16,1,DARK);
			c.put(2*s,16,1,INLAY);
			c.put(2*s,17,1,Blocks.QUARTZ_SLAB);
			for (int i=0;i<4;i++) {
				int x=(6+i)*s,z=5-3*i,y=19+i*3;
				c.box(5*s,15,z,x,16,z,IVORY);
				c.box(x,17,z,x,y,z,Blocks.QUARTZ_PILLAR);
				c.put(x,y-1,z,GOLD);
				c.put(x,y+1,z,SUN);
				c.put(x,y+2,z,Blocks.END_ROD);
			}
		}
	}
}
