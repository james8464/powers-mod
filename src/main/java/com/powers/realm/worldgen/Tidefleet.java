package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;

import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.BARREL;
import static net.minecraft.world.level.block.Blocks.BOOKSHELF;
import static net.minecraft.world.level.block.Blocks.BRICKS;
import static net.minecraft.world.level.block.Blocks.CARTOGRAPHY_TABLE;
import static net.minecraft.world.level.block.Blocks.COBBLESTONE;
import static net.minecraft.world.level.block.Blocks.CRAFTING_TABLE;
import static net.minecraft.world.level.block.Blocks.CUT_COPPER;
import static net.minecraft.world.level.block.Blocks.CUT_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_FENCE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_SLAB;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_STAIRS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.DARK_PRISMARINE;
import static net.minecraft.world.level.block.Blocks.DARK_PRISMARINE_STAIRS;
import static net.minecraft.world.level.block.Blocks.ICE;
import static net.minecraft.world.level.block.Blocks.IRON_CHAIN;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.SHROOMLIGHT;
import static net.minecraft.world.level.block.Blocks.SNOW_BLOCK;
import static net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_SLAB;
import static net.minecraft.world.level.block.Blocks.SPRUCE_STAIRS;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.STRIPPED_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_SPRUCE_WOOD;
import static net.minecraft.world.level.block.Blocks.WOOL;

/** Tidehaven's deep-water trader. All stations on the hull use x fore, z starboard,
 * the street as datum, and a waterline two blocks below the cargo quay. */
final class Tidefleet {
	private static final Block RIB=DARK_OAK_WOOD, TAR=DARK_OAK_PLANKS, TEAK=STRIPPED_SPRUCE_WOOD;
	private static final Block DECK=SPRUCE_PLANKS, GILT=CUT_SANDSTONE, COPPER=CUT_COPPER.waxed().weathered();
	private static final Block INK=WOOL.blue(), WAVE=WOOL.cyan(), ICE=WOOL.lightBlue();
	private static final int[] SIDES={-1,1};
	private static final String[] ANCHOR={
			"....###....","...##.##...","...##.##...","....###....",".....#.....",
			".#########.",".....#.....",".....#.....",".....#.....","##...#...##",
			"###..#..###",".###.#.###.","...#####...",".....#....."
	};

	private Tidefleet() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(48,240,152,320)) return;
		var ship=new KingdomLot(c,94,303,0);
		if (ship.near(-44,-15,57,15)) {
			hull(ship);
			cabin(ship);
			fittings(ship);
			rig(ship);
		}
		if (ship.near(-35,-63,9,-9)) quay(ship);
		TideWharf.paint(c);
	}

	// Full-bodied amidships, raked bow and a high, tucked-in stern beneath the gallery.
	private static int beam(int x) {
		if (x<=-32) return 8+(x+38)/4;
		if (x<=-22) return 10+(x+32)/6;
		if (x<=16) return 11;
		if (x<=25) return 10-(x-17)/6;
		if (x<=33) return 8-(x-26)/3;
		return Math.max(0,5-(x-34)*2/3);
	}

	private static void hull(KingdomLot p) {
		for(int x=-38;x<=42;x++) {
			if (!p.near(x,-13,x,13)) continue;
			int w=beam(x), end=Math.max(0,Math.max((-30-x)/2,(x-32)/2));
			int keel=-9+end*2;
			int sheer=x>22?Math.min(3,(x-21)/4):0;
			for(int y=keel;y<=6;y++) {
				int cut=y<0?switch (y-keel) {case 0->11; case 1->8; case 2->6; case 3->4; case 4->3; case 5,6->2; default->1;}:0;
				int d=Math.max(0,w-cut);
				Block skin=y==keel || y==-2 || y==0 || y==5 ? RIB : y<-2 ? COPPER :
						y==1 ? GILT : y==6 ? DECK : TEAK;
				if(y<=1 || y==6 || d<4) p.box(x,y,-d,x,y,d,skin);
				else for(int s:SIDES) p.box(x,y,(d-1)*s,x,y,d*s,skin);
			}
			for(int s:SIDES) {
				int z=w*s;
				p.box(x,6,z,x,7+sheer,z,TAR);
				p.put(x,7+sheer,z,DARK_PRISMARINE);
				p.put(x,8+sheer,z,SPRUCE_SLAB);
				if (w<6) continue;
				p.put(x,5,z+s,GILT);
				if(x%5==0) {
					p.box(x,0,z+s,x,5,z+s,RIB);
					p.corbel(x,6,z+s,DARK_OAK_STAIRS,s>0?Direction.NORTH:Direction.SOUTH);
				} else if(x>-32 && x<30 && (Math.floorMod(x,5)==2 || Math.floorMod(x,5)==3)) {
					p.box(x,3,z-s,x,4,z-s,SHROOMLIGHT);
					p.box(x,3,z,x,4,z,STAINED_GLASS.orange());
				}
			}
		}
		p.box(-38,1,-7,-38,6,7,TAR);
		p.box(-39,-5,0,-39,4,0,RIB);
		p.box(-41,-5,0,-40,-1,0,TAR);
		p.box(31,2,-5,31,5,5,TEAK);
		// Raised forecastle with twin flights, leaving the anchor capstan on the centreline.
		for(int x=29;x<=41;x++) {
			int d=beam(x);
			p.box(x,7,-d,x,9,d,DECK);
			for(int s:SIDES) p.put(x,10,s*d,DARK_OAK_SLAB);
		}
		for(int s:SIDES) {
			for(int n=0;n<3;n++) for(int v=3;v<=5;v++) {
				if(n>0)p.box(26+n,7,v*s,26+n,6+n,v*s,TAR);
				p.stair(26+n,7+n,v*s,SPRUCE_STAIRS,Direction.EAST);
			}
			p.box(32,10,2*s,32,12,2*s,RIB);
			p.box(33,10,2*s,34,10,2*s,IRON_CHAIN);
			p.put(32,13,2*s,LANTERN);
		}
		p.box(32,11,-3,32,11,3,STRIPPED_OAK_WOOD);
		p.line(34,10,0,55,20,0,TEAK);
		p.line(35,10,0,55,19,0,RIB);
		p.line(41,4,0,54,18,0,DARK_OAK_FENCE);
		p.put(55,21,0,LANTERN);
	}

	private static void cabin(KingdomLot p) {
		if (!p.near(-41,-12,-13,12)) return;
		for(int x=-38;x<=-23;x++) {
			int w=beam(x)-1;
			p.box(x,12,-w-1,x,12,w+1,DECK);
			for(int s:SIDES) {
				boolean column=Math.floorMod(x,4)==1 || x==-38 || x==-23;
				int z=w*s;
				p.box(x,7,z,x,11,z,column?RIB:TEAK);
				if(!column) p.box(x,8,z,x,10,z,STAINED_GLASS.orange());
				// Dormer eaves and a miniature balcony running past the stern cabins.
				p.box(x,8,z+s,x,8,z+s,GILT);
				p.box(x,11,z+s,x,11,z+s,BRICKS);
				p.stair(x,11,z+2*s,DARK_PRISMARINE_STAIRS,s>0?Direction.NORTH:Direction.SOUTH);
				p.put(x,12,z+s,DARK_PRISMARINE);
				p.put(x,13,z+s,column?RIB:DARK_OAK_SLAB);
			}
		}
		for(int z=-7;z<=7;z++) {
			int a=Math.abs(z);
			p.box(-38,7,z,-38,11,z,a==0 || a%3==1 ? RIB : STAINED_GLASS.yellow());
			p.box(-40,7,z,-38,7,z,TAR);
			p.box(-40,8,z,-40,8,z,GILT);
			p.box(-40,11,z,-38,11,z,DARK_PRISMARINE);
			if(a%3==1) {
				p.box(-40,8,z,-40,11,z,TEAK);
				p.stair(-41,6,z,DARK_OAK_STAIRS,Direction.EAST);
			}
		}
		p.box(-23,7,-10,-23,11,10,TEAK);
		p.box(-23,7,-1,-23,10,1,AIR);
		p.box(-35,7,-6,-35,9,-5,BOOKSHELF);
		p.box(-37,7,-3,-37,8,3,BOOKSHELF);
		p.box(-34,7,-1,-32,7,1,SPRUCE_SLAB);
		p.put(-33,7,0,CARTOGRAPHY_TABLE);
		p.put(-33,8,0,LANTERN);
		p.workstation(-28,7,5,BARREL);
		p.workstation(-28,8,5,BARREL);
		p.hanging(-29,11,0);
		for(int s:SIDES) {
			p.box(-37,13,6*s,-37,15,6*s,RIB);
			p.put(-37,16,6*s,LANTERN);
			for(int n=0;n<6;n++) for(int v=4;v<=5;v++) {
				if(n>0)p.box(-17-n,7,v*s,-17-n,6+n,v*s,TAR);
				p.stair(-17-n,7+n,v*s,SPRUCE_STAIRS,Direction.WEST);
			}
		}
		// The wheel stands on the quarterdeck, well clear of the mizzen.
		p.box(-25,13,-1,-25,14,1,TAR);
		p.box(-25,15,-2,-25,15,2,TEAK);
		p.box(-25,14,0,-25,17,0,TEAK);
		p.put(-25,15,0,GILT);
		for(int s:SIDES) {
			p.put(-25,16,s,DARK_OAK_SLAB);
			p.put(-25,14,s,STRIPPED_OAK_WOOD);
		}
	}

	private static void fittings(KingdomLot p) {
		if (!p.near(-29,-10,28,10)) return;
		for(int x : new int[]{-26,-18,-10,0,13,24}) for(int s:SIDES) {
			int z=s*7;
			p.box(x,2,z,x+2,3,z,SPRUCE_PLANKS);
			p.workstation(x,2,z-s,BARREL);
			p.workstation(x+1,2,z-s,BARREL);
			p.workstation(x+1,3,z-s,BARREL);
			p.hanging(x,5,z-3*s);
		}
		// The hold opens through the deck between the main and fore masts.
		p.box(5,6,-2,10,6,2,AIR);
		for(int x=5;x<=10;x++) for(int s:SIDES) p.put(x,7,3*s,DARK_OAK_SLAB);
		for(int n=0;n<5;n++) for(int z=-1;z<=1;z++)
			p.stair(6+n,2+n,z,SPRUCE_STAIRS,Direction.EAST);
		p.box(11,2,-2,11,5,2,SPRUCE_PLANKS);
		p.box(-10,7,5,-7,8,7,STRIPPED_OAK_WOOD);
		for(int x:new int[]{-10,-7}) p.box(x,7,5,x,8,7,DARK_OAK_WOOD);
		p.workstation(15,7,-5,BARREL);
		p.workstation(16,7,-5,BARREL);
		p.workstation(16,8,-5,BARREL);
		p.put(16,9,-5,LANTERN);
	}

	private static void rig(KingdomLot p) {
		// The highest yard carries the harbour pennant. Headsails draw the eye to the bowsprit.
		mast(p,-29,42,12);
		mast(p,-2,68,6);
		mast(p,21,53,6);
		sail(p,-29,19,32,8,false);
		sail(p,-29,34,40,5,false);
		sail(p,-2,15,35,14,true);
		sail(p,-2,38,52,11,false);
		sail(p,-2,55,63,7,false);
		sail(p,21,15,30,9,false);
		sail(p,21,33,45,8,false);
		sail(p,21,47,51,5,false);
		// Stays curve towards the deck with the spars at their high points.
		p.line(-38,12,0,-29,42,0,RIB);
		p.line(-29,42,0,-18,49,0,RIB);
		p.line(-18,49,0,-2,66,0,RIB);
		p.line(-2,66,0,11,56,0,RIB);
		p.line(11,56,0,21,53,0,RIB);
		p.line(21,53,0,55,20,0,RIB);
		p.line(21,43,0,46,16,0,RIB);
		// Cut a curved foot into the jib to keep it clear of the foredeck.
		for(int x=32;x<=52;x++) {
			int top=72-x, low=16+(52-x)*(52-x)/55;
			int z=1+(x-32)*(52-x)/34;
			if(top<=low) continue;
			p.box(x,low,z,x,top,z,WOOL.white());
			p.put(x,top,z,ICE);
			p.box(x,low,z,x,low+1,z,WAVE);
		}
		for(int x=32;x<=52;x++) {
			int z=1+(x-32)*(52-x)/34;
			p.put(x,73-x,z,STRIPPED_OAK_WOOD);
		}
		for(int i=1;i<=17;i++) {
			int z=i<=4 ? 0:i<=9 ? 1:i<=13 ? 2:1;
			int y=68-Math.min(2,i/6), width=i>13 ? (17-i)/2 : 3;
			p.box(-2-i,y-width,z,-2-i,y,z,i<=3?GILT:WAVE);
			if(i>=4 && i<=13) p.put(-2-i,y-1,z,WOOL.white());
		}
	}

	private static void mast(KingdomLot p,int x,int h,int base) {
		p.box(x-1,base+1,-1,x+1,h-27,1,TEAK);
		p.box(x,base+1,0,x,h,0,RIB);
		for(int y=base+3;y<h-26;y+=9) p.box(x-1,y,-1,x+1,y,1,RIB);
		int nest=h-17;
		p.box(x-2,nest,-2,x+2,nest,2,TAR);
		p.box(x-1,nest-1,-1,x+1,nest-1,1,TEAK);
		for(int side:SIDES) {
			p.box(x-2,nest+1,side*2,x+2,nest+1,side*2,SPRUCE_SLAB);
			p.box(x+2*side,nest+1,-2,x+2*side,nest+1,2,SPRUCE_SLAB);
			int attachment=x==-29?8:10;
			for(int i=-3;i<=3;i+=3)
				p.line(x+i,base+1,side*attachment,x,nest,side,RIB);
			p.put(x,nest+2,2*side,LANTERN);
		}
		p.box(x,h-3,0,x,h-2,0,GILT);
	}

	private static void sail(KingdomLot p,int x,int foot,int top,int half,boolean crest) {
		if (!p.near(x-half-1,-1,x+half+1,10)) return;
		p.box(x-half-1,top,1,x+half+1,top,1,TEAK);
		p.line(x-half-1,top,1,x,top+3,0,RIB);
		p.line(x+half+1,top,1,x,top+3,0,RIB);
		for(int u=-half;u<=half;u++) {
			int rise=(int)Math.round((half*half-u*u)*3.0/(half*half));
			int bottom=foot+rise;
			int prev=2;
			for(int y=bottom;y<top;y++) {
				double t=(top-y)/(double)(top-bottom);
				int taper=(int)(t*half/7);
				if(Math.abs(u)>half-taper) continue;
				int z=1+(int)Math.round((.18*half+.55*rise)*4*t*(1-t)+1.5*t);
				int row=top-y;
				int a=Math.abs(u);
				Block b=WOOL.white();
				if (a==half-taper || row==1) b=ICE;
				else if (y==bottom || y==bottom+1) b=WAVE;
				else if (a%6==4 && row>1) b=SNOW_BLOCK;
				if(crest && a<=5 && row>=3 && row<3+ANCHOR.length && ANCHOR[row-3].charAt(u+5)=='#') b=INK;
				p.box(x+u,y,prev,x+u,y,z,b);
				prev=z;
			}
		}
		for(int side:SIDES) p.line(x+half*side,foot,2,x+half*side,top,1,STRIPPED_OAK_WOOD);
	}

	private static void quay(KingdomLot p) {
		// Main causeway, head of the pier, projecting bollards and a six-rise gangplank.
		p.box(-18,0,-63,-10,0,-19,DECK);
		p.box(-34,0,-33,8,0,-18,DECK);
		for(int s:SIDES) {
			int x=-14+4*s;
			p.box(x,0,-63,x,0,-34,TEAK);
			for(int z=-61;z<=-34;z+=8) {
				p.box(x,-12,z,x,1,z,RIB);
				p.put(x,2,z,SPRUCE_SLAB);
				p.line(x,-3,z,x-s,0,z+2,TEAK);
			}
		}
		for(int x=-34;x<=8;x+=7) {
			p.box(x,0,-33,x,0,-18,TEAK);
			for(int z:new int[]{-33,-18}) {
				if(x>=-17 && x<=-11) continue;
				p.box(x,-12,z,x,1,z,RIB);
				p.put(x,2,z,SPRUCE_SLAB);
			}
		}
		for(int s:SIDES) {
			int x=s<0?-34:8;
			p.box(x,-1,-33,x,-1,-18,RIB);
			p.box(x,0,-33,x,0,-18,TEAK);
			p.box(x,1,-25,x,5,-25,DARK_OAK_FENCE);
			p.put(x,6,-25,LANTERN);
		}
		for(int i=0;i<6;i++) {
			int z=-18+i;
			p.box(-16,i-1,z,-12,i,z,TEAK);
			for(int x=-15;x<=-13;x++) p.stair(x,i+1,z,SPRUCE_STAIRS,Direction.SOUTH);
			for (int s:SIDES) {
				int x=-14+s*2;
				p.put(x,i+1,z,RIB);
				p.put(x,i+2,z,DARK_OAK_FENCE);
			}
		}
		p.box(-16,6,-12,-12,6,-10,DECK);
		p.box(-15,7,-12,-13,11,-10,AIR);
		for(int s:SIDES) p.box(-14+s*2,7,-12,-14+s*2,7,-11,RIB);
		// Three parcels wait for the hoist. The space through the middle is for carts.
		for(int x=-31;x<=-27;x++) {
			p.box(x,1,-30,x,3,-28,STRIPPED_OAK_WOOD);
			if (x==-30 || x==-28) p.box(x,1,-30,x,3,-28,TAR);
		}
		for(int x=-6;x<=-3;x++) for(int z=-24;z<=-22;z++) {
			p.workstation(x,1,z,BARREL);
			if(x<-3) p.workstation(x,2,z,BARREL);
		}
		for(int z=-30;z<=-27;z++) p.box(-8,1,z,-6,z<-28?3:2,z,z==-30?WAVE:WOOL.white());
		p.workstation(-26,1,-27,BARREL);
		p.put(-25,1,-27,CRAFTING_TABLE);
		p.put(-25,2,-27,LANTERN);
		// Timber derrick with a geared drum, diagonal braces and a suspended pallet.
		p.box(1,1,-29,5,2,-25,STONE_BRICKS);
		p.box(2,3,-28,4,16,-26,RIB);
		p.box(2,15,-32,4,16,-15,TEAK);
		p.line(3,6,-26,3,14,-18,RIB);
		p.line(3,7,-28,3,14,-31,RIB);
		p.box(1,5,-27,5,6,-26,STRIPPED_OAK_WOOD);
		p.box(2,7,-28,4,7,-26,COPPER);
		p.box(2,16,-32,4,17,-30,COBBLESTONE);
		p.box(3,10,-16,3,14,-16,IRON_CHAIN);
		p.box(2,8,-17,4,9,-15,STRIPPED_OAK_WOOD);
		p.box(2,7,-17,4,7,-15,DARK_OAK_SLAB);
	}
}
