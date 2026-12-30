package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Sunspire's buried parliament, north of the court cistern. Four circuits
 * overlook a single debating floor. The open book stair comes out in the west. */
final class SunHall {
	static final int[] BOTH={-1,1};
	static final Block WHITE=Blocks.SMOOTH_QUARTZ, CREAM=Blocks.POLISHED_CALCITE_BRICKS;
	static final Block FLUTE=Blocks.QUARTZ_PILLAR, SEAL=Blocks.CHISELED_QUARTZ_BLOCK;
	static final Block DARK=Blocks.DEEPSLATE_TILES, EDGE=Blocks.POLISHED_BLACKSTONE;
	static final Block INK=Blocks.CONCRETE.black(), ASH=Blocks.TUFF_BRICKS, SILL=Blocks.POLISHED_TUFF;
	static final Block SILVER=Blocks.POLISHED_ANDESITE, LIGHT=Blocks.OCHRE_FROGLIGHT, MOON=Blocks.PEARLESCENT_FROGLIGHT;
	static final Block GOLD=Blocks.GOLD_BLOCK, BRASS=Blocks.CUT_COPPER.waxed().unaffected();
	static final Block BOSS=Blocks.CHISELED_COPPER.waxed().unaffected();
	static final Block STEP=Blocks.QUARTZ_STAIRS, LIP=Blocks.SMOOTH_QUARTZ_SLAB;
	private static final Block YELLOW=Blocks.STAINED_GLASS.yellow(), HONEY=Blocks.STAINED_GLASS.orange();
	private static final Block SHADE=Blocks.DEEPSLATE_BRICKS, CROWN=Blocks.POLISHED_BLACKSTONE_BRICK_SLAB;

	private SunHall() {}

	static void paint(KingdomCanvas city) {
		if (!city.near(-77,-201,52,-31)) return;
		if (city.near(-52,-201,52,-97)) {
			var c=new KingdomCanvas(2,city.minX,city.minZ+149,(x,y,z,b)->city.state(x,y-65,z-149,b));
			var centre=new KingdomLot(c,0,0,0);
			for (int x=Math.max(c.minX,-52);x<=Math.min(52,c.minX+15);x++)
				for (int z=Math.max(c.minZ,-52);z<=Math.min(52,c.minZ+15);z++) shell(c,x,z);
			for (int turn=0;turn<4;turn++) {
				var wall=centre.at(0,0,turn);
				if (wall.near(-49,38,49,50)) gallery(wall,turn);
			}
			if (c.near(-20,-42,20,-32)) meridian(c,centre);
			SunFlights.paint(c,centre);
		}
		SunHallGates.paint(city);
	}

	// Native ground stops 29 below street level. Remove only the rock above
	// that line. Continue the bedrock underneath and up the four outside faces.
	private static void shell(KingdomCanvas c,int x,int z) {
		int a=Math.abs(x),b=Math.abs(z),r=Math.max(a,b),t=Math.min(a,b);
		if (r==52) {
			c.box(x,-13,z,x,36,z,Blocks.BEDROCK);
			return;
		}
		c.put(x,-13,z,Blocks.BEDROCK);
		if (r>=50) {
			c.box(x,-12,z,x,60,z,ASH);
			return;
		}
		c.box(x,36,z,x,58,z,Blocks.AIR);
		ceiling(c,x,z,a,b,r,t);
		if (r<=26 && SunFlights.basin(c,x,z)) return;
		c.box(x,-12,z,x,-2,z,Blocks.DEEPSLATE);
		c.put(x,-1,z,SILL);
		int diagonal=(a+b)%9;
		Block face=r>=40 ? promenade(r,t) : diagonal==0 && (a-b)%9==0 ? BOSS :
				diagonal==0 || (a-b)%9==0 ? SILVER : Blocks.SMOOTH_STONE;
		if (r>=28 && r<=37 && (a%12==0 && b%12==0 || a==0 && b==33 || b==0 && a==33)) face=LIGHT;
		c.put(x,0,z,face);
		if (r<40) return;
		for (int h=15;h<=45;h+=15) {
			c.put(x,h-2,z,r==40 ? DARK : ASH);
			c.put(x,h-1,z,r==40 || r==41 ? WHITE : SILL);
			c.put(x,h,z,promenade(r,t));
		}
	}

	private static Block promenade(int r,int t) {
		int bay=Math.abs(t%12-6);
		if (r==40 || r==49) return WHITE;
		if (r==41 || r==47) return bay==6 ? GOLD : SILVER;
		if (r==44) return bay==6 ? LIGHT : bay==5 ? BOSS : Blocks.CUT_SANDSTONE;
		if (r>47) return SILL;
		return bay==0 ? Blocks.SMOOTH_STONE : Blocks.POLISHED_DIORITE;
	}

	// A black coffered vault, with a pierced oculus borne on eight shallow
	// ribs. The underside of each ring is stepped to catch the adjacent light.
	private static void ceiling(KingdomCanvas c,int x,int z,int a,int b,int r,int t) {
		c.put(x,59,z,INK);
		if (r>37) {
			c.put(x,58,z,r==40 || t%12==6 ? SILL : DARK);
			return;
		}
		int spoke=Math.min(t,r-t);
		int radius=(int)Math.round(Math.sqrt(a*a+b*b));
		if (radius<=18) {
			int rise=radius<=5 ? 1 : radius<13 ? 2 : radius<17 ? 3 : 4;
			Block face=switch(radius) {
				case 0,3,12 -> LIGHT;
				case 1,4,18 -> BRASS;
				case 5,16 -> WHITE;
				case 14,15 -> spoke==0 ? BOSS : DARK;
				default -> spoke==0 ? GOLD : spoke==1 ? DARK : INK;
			};
			c.box(x,59-rise,z,x,58,z,face);
		} else if (spoke<=1) {
			int h=57-Math.max(0,r-25)/3;
			c.box(x,h,z,x,58,z,spoke==0 ? EDGE : DARK);
			if (spoke==0) c.put(x,h-1,z,r%9==0 ? LIGHT : CROWN);
		} else if (radius==23 || r==36) c.put(x,58,z,SILL);
		else if (a%12==6 && b%12==6) c.put(x,58,z,MOON);
	}

	private static void gallery(KingdomLot p,int turn) {
		for (int x=-42;x<=42;x+=12) {
			if (!p.near(x-3,38,x+3,49)) continue;
			for (int y=0;y<=45;y+=15) pier(p.at(x,0,0),y);
		}
		for (int x=-36;x<=36;x+=12) {
			if (!p.near(x-5,39,x+5,50)) continue;
			for (int y=0;y<=45;y+=15) {
				var bay=p.at(x,0,0);
				arc(bay,y);
				boolean door=turn==0 && x==12 && y==45 || turn==1 && x==36 && y==15;
				if (door) continue;
				boolean gilt=Math.abs(x)==24 || x==0;
				if (y==0) {
					panel(bay,y,gilt);
					furnishings(bay,x,turn);
				} else {
					lights(bay,y,gilt);
					gallerySeats(bay,y,x,turn);
				}
			}
		}
		for (int y=15;y<=45;y+=15) for (int x=-40;x<=40;x++) {
			int a=Math.abs(x);
			boolean stairs=turn==0 && (y==15 || y==45) && (Math.abs(a-24)<=4 || y==15 && Math.abs(a-12)<=4);
			boolean crossing=turn%2==1 && (y==30 && Math.abs((turn==1?x:-x)-20)<=3
					|| y==45 && Math.abs((turn==1?x:-x)+12)<=2);
			boolean seat=turn==2 && y==15 && a<=4;
			if (stairs || crossing || seat || turn==2 && y>=30 && a<=16) continue;
			rail(p,x,y,40);
		}
	}

	static void rail(KingdomLot p,int x,int y,int z) {
		// Flush lights keep the coping below eye level. Even crouching
		// visitors can see over every bay, even where two rails line up.
		int d=Math.abs(x)%6;
		p.put(x,y+1,z,d==0 ? LIGHT : d==1 || d==5 ? SEAL : WHITE);
		if (d==0) p.put(x,y,z,BOSS);
	}

	private static void pier(KingdomLot p,int y) {
		for (int z:new int[]{41,48}) {
			p.box(-1,y+1,z-1,1,y+2,z+1,SILL);
			p.box(-1,y+3,z-1,1,y+3,z+1,WHITE);
			p.box(-1,y+4,z-1,1,y+10,z+1,ASH);
			p.box(0,y+4,z-1,0,y+10,z-1,FLUTE);
			p.box(0,y+4,z+1,0,y+10,z+1,FLUTE);
			p.box(-1,y+11,z-1,1,y+11,z+1,WHITE);
			p.put(0,y+3,z-1,BOSS);
			p.put(0,y+11,z-1,GOLD);
			p.box(-2,y+12,z-1,2,y+12,z+1,SILL);
			p.box(-1,y+13,z-1,1,y+13,z+1,EDGE);
			if (z==41) {
				p.put(0,y+4,39,Blocks.CHISELED_TUFF_BRICKS);
				p.box(0,y+5,39,0,y+7,39,LIGHT);
				p.put(0,y+8,39,SEAL);
				for (int s:BOTH) p.corbel(s,y+10,39,STEP,s<0 ? Direction.EAST : Direction.WEST);
			}
		}
		p.box(-1,y+12,43,1,y+12,46,DARK);
	}

	private static void arc(KingdomLot p,int y) {
		for (int i=-4;i<=4;i++) {
			int d=Math.abs(i),fall=d==4 ? 4 : d==3 ? 2 : d==2 ? 1 : 0;
			p.box(i,y+12-fall,40,i,y+12,42,ASH);
			p.put(i,y+12-fall,40,d==0 ? BOSS : WHITE);
			p.put(i,y+12-fall,39,d==0 ? GOLD : LIP);
			if (d>0) p.corbel(i,y+11-fall,40,STEP,i>0 ? Direction.EAST : Direction.WEST);
		}
		p.box(0,y+11,41,0,y+9,41,Blocks.IRON_CHAIN);
		p.hanging(0,y+8,41);
	}

	private static void panel(KingdomLot p,int y,boolean gilt) {
		for (int i=-4;i<=4;i++) {
			int a=Math.abs(i);
			int crown=11-a*a/4;
			p.box(i,y+1,49,i,y+12,49,SILL);
			if (a>3) continue;
			p.box(i,y+2,48,i,y+crown,48,EDGE);
			if (a<=2) {
				p.box(i,y+3,48,i,y+crown-1,48,LIGHT);
				p.box(i,y+3,47,i,y+crown-1,47,a==0 ? HONEY : YELLOW);
				p.put(i,y+6,47,gilt ? BRASS : DARK);
				if (a==0) p.put(i,y+6,47,gilt ? GOLD : LIGHT);
			}
			p.put(i,y+crown,47,a==0 ? BOSS : WHITE);
			p.put(i,y+2,47,WHITE);
		}
		for (int s:BOTH) {
			p.box(3*s,y+2,47,3*s,y+9,47,FLUTE);
			p.box(s,y+3,47,s,y+9,47,BRASS);
			p.put(3*s,y+10,47,SEAL);
		}
	}

	// The clerk's stair arrives among the open books. The next circuit
	// weighs petitions. Above that the sun rises over the public entrance.
	// Each screen has a glowing backing and a projecting brass tracery.
	private static final String[] BOOK={
			".........",
			"..gg.gg..",
			".gwwgwwg.",
			".gwagawg.",
			".gwwgwwg.",
			".gwagawg.",
			".gwwgwwg.",
			".gggoggg.",
			"....g...."
	};
	private static final String[] BALANCE={
			"....o....",
			"....g....",
			".gggoggg.",
			".a..g..a.",
			"a.a.g.a.a",
			"ooo.g.ooo",
			".g..g..g.",
			"...gog...",
			"..ggggg.."
	};
	private static final String[] DAYBREAK={
			"....g....",
			".a..o..a.",
			"..g...g..",
			"...ggg...",
			"go.gog.og",
			"...ggg...",
			"..g...g..",
			".a..o..a.",
			"....g...."
	};

	private static void lights(KingdomLot p,int h,boolean gilt) {
		String[] drawing=h==15 ? BOOK : h==30 ? BALANCE : DAYBREAK;
		for (int i=-4;i<=4;i++) {
			int a=Math.abs(i);
			p.box(i,h+1,49,i,h+12,49,SILL);
			int crown=11-a*a/5;
			p.box(i,h+2,48,i,h+crown,48,DARK);
			for (int row=0;row<drawing.length;row++) {
				int y=h+11-row;
				char cell=drawing[row].charAt(i+4);
				if (cell=='.') continue;
				Block face=switch (cell) {
					case 'w' -> Blocks.GLASS;
					case 'o' -> LIGHT;
					case 'a' -> gilt ? HONEY : YELLOW;
					default -> gilt ? GOLD : BRASS;
				};
				p.put(i,y,48,cell=='w' || cell=='a' ? MOON : EDGE);
				p.put(i,y,47,face);
			}
			p.put(i,h+2,48,WHITE);
			if (a==4) p.put(i,h+1,48,SEAL);
		}
	}

	private static void gallerySeats(KingdomLot p,int h,int x,int turn) {
		boolean desk=Math.floorMod(x/12+turn,2)==0;
		if (h==15) {
			// Leave the books and the reading lamps behind the aisle.
			for (int side:BOTH) {
				p.box(3*side,h+1,46,4*side,h+4,47,Blocks.BOOKSHELF);
				p.box(3*side,h+5,46,4*side,h+5,47,Blocks.DARK_OAK_SLAB);
				p.put(2*side,h+1,46,Blocks.STRIPPED_DARK_OAK_WOOD);
				p.put(2*side,h+2,46,Blocks.LANTERN);
			}
			p.at(0,46,2).workstation(0,h+1,0,Blocks.LECTERN);
		} else if (h==30 && desk) {
			p.box(-3,h+1,46,3,h+1,46,Blocks.STRIPPED_DARK_OAK_WOOD);
			p.at(0,46,2).workstation(0,h+1,0,Blocks.CARTOGRAPHY_TABLE);
			p.put(-3,h+2,46,Blocks.LANTERN);
			p.put(3,h+2,46,Blocks.POTTED_DANDELION);
			for (int side:BOTH) p.stair(side*2,h+1,47,Blocks.DARK_OAK_STAIRS,Direction.SOUTH);
		} else {
			for (int u=-2;u<=2;u++) p.stair(u,h+1,47,Blocks.DARK_OAK_STAIRS,Direction.SOUTH);
			for (int side:BOTH) {
				p.put(3*side,h+1,47,Blocks.STRIPPED_OAK_WOOD);
				p.put(3*side,h+2,47,h==45 && side<0 ? Blocks.POTTED_DANDELION : Blocks.LANTERN);
			}
		}
	}

	private static void furnishings(KingdomLot p,int x,int turn) {
		// The delegates sit under the lower windows. Each corner has a desk
		// for proposals, a shelf for sealed decisions and a lamp to read by.
		if (x==0) return;
		if (Math.abs(x)==36) {
			p.box(-3,1,47,3,1,47,Blocks.STRIPPED_DARK_OAK_WOOD);
			p.at(0,47,2).workstation(0,1,0,turn%2==0 ? Blocks.LECTERN : Blocks.CARTOGRAPHY_TABLE);
			p.put(-3,2,47,Blocks.LANTERN);
			p.put(3,2,47,Blocks.POTTED_DANDELION);
			p.box(-4,1,46,-4,3,47,Blocks.BOOKSHELF);
			return;
		}
		for (int u=-2;u<=2;u++) p.stair(u,1,47,Blocks.DARK_OAK_STAIRS,Direction.SOUTH);
		for (int s:BOTH) {
			p.put(3*s,1,47,Blocks.STRIPPED_OAK_WOOD);
			p.put(3*s,2,47,Blocks.LANTERN);
		}
	}

	// The high sun sits in front of the north arcade like a great suspended
	// seal. Its gold centre catches the light through the upper crossing.
	private static void meridian(KingdomCanvas c,KingdomLot p) {
		for (int x=Math.max(-16,c.minX);x<=Math.min(16,c.minX+15);x++) {
			int a=Math.abs(x);
			int low=21+a/4;
			c.box(x,low,-40,x,58,-38,EDGE);
			c.box(x,low,-37,x,57,-37,a==16 ? BRASS : INK);
			for (int h=low;h<=56;h++) {
				int b=Math.abs(h-37),d=a+b;
				if (d>16 && !(a==0 || b==0)) continue;
				Block plate=switch(d) {
					case 16 -> BOSS;
					case 14 -> DARK;
					case 0,1,2 -> LIGHT;
					case 3,4 -> GOLD;
					default -> d<7 ? EDGE : WHITE;
				};
				if (d==11 || d==15) plate=MOON;
				if (a==0 || b==0) plate=d>6 ? GOLD : plate;
				if (a==b && d>=6) plate=SEAL;
				c.put(x,h,-36,plate);
				if (d==11 || d==15 || d<=3) c.put(x,h,-35,plate);
			}
			if (a==16) {
				c.box(x,0,-36,x,57,-36,SILL);
				for (int z:new int[]{-35,-37}) c.box(x,1,z,x,57,z,FLUTE);
				for (int y=0;y<=45;y+=15) c.put(x,y+4,-35,LIGHT);
			}
		}
		for (int s:BOTH) {
			p.box(16*s,1,-34,16*s,4,-34,ASH);
			p.box(16*s,5,-34,16*s,6,-34,WHITE);
			p.put(16*s,7,-34,Blocks.LANTERN);
		}
	}
}
