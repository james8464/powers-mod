package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** A careening dock behind timber stop gates. The ship stands on keel blocks below street
 * level. A boarding bridge crosses the repair trench opposite the opening in her bulwark. */
final class TidehavenShipyard {
	private static final Block OAK = Blocks.DARK_OAK_WOOD;
	private static final Block BEAM = Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block BOARD = Blocks.SPRUCE_PLANKS;
	private static final Block DARK = Blocks.DARK_OAK_PLANKS;
	private static final Block GOLD = Blocks.CUT_SANDSTONE;
	private static final Block COPPER = Blocks.CUT_COPPER.waxed().weathered();
	private static final Block STONE = Blocks.STONE_BRICKS;
	private static final int[] SIDES = {-1,1};
	// Half-beam and waterline offsets from the stem to the square transom.
	private static final int[] LINES = {
			0,1,2,3,3,4,4,5,5,5,6,6,6,6,6,6,6,6,6,6,6,6,6,6,6,5,5,5,5,5,4,4,4
	};
	private final KingdomLot p;

	private TidehavenShipyard(KingdomLot p) { this.p=p; }

	static void paint(KingdomLot p) {
		if (!p.near(-23,-23,23,23)) return;
		var yard=new TidehavenShipyard(p);
		yard.basin();
		yard.stocks();
		yard.hull();
		yard.quarterdeck();
		yard.rig();
		yard.crane();
		yard.loft();
		yard.gangway();
		if (p.near(-19,-23,1,-12)) yard.sailmakers();
		if (p.near(-22,13,21,23)) yard.ropewalk();
	}

	private void basin() {
		for (int x=-23;x<=23;x++) {
			if (!p.near(x,-23,x,23)) continue;
			for (int v=-23;v<=23;v++) {
				if (!p.near(x,v,x,v)) continue;
				int seed=RealmLandscape.hash(x,v);
				boolean paved=Math.abs(v)<19 || Math.abs(x+4)<3;
				Block stone=seed%11==0 ? Blocks.MOSSY_STONE_BRICKS : seed%5==0 ? Blocks.COBBLESTONE : STONE;
				p.put(x,0,v,paved ? stone : seed%3==0 ? Blocks.COARSE_DIRT : Blocks.GRAVEL);
				if (x>19 || Math.abs(v)>10) continue;
				p.box(x,-4,v,x,0,v,stone);
				if (x==19 || Math.abs(v)==10) continue;
				p.box(x,-3,v,x,0,v,Blocks.AIR);
				if (x<=-20) {
					p.box(x,-3,v,x,-1,v,Blocks.WATER);
					if (seed%17==0) p.put(x,-4,v,Blocks.SEA_LANTERN);
				} else if (x==-19) {
					p.box(x,-4,v,x,0,v,v%4==0 ? OAK : BOARD);
					p.put(x,1,v,COPPER);
				} else if (Math.abs(v)>=8) {
					p.box(x,-3,v,x,-2,v,stone);
					p.put(x,-1,v,Blocks.POLISHED_ANDESITE);
				} else if ((x+17)%4==0) p.put(x,-4,v,Blocks.POLISHED_TUFF);
			}
		}
		for (int s : SIDES) {
			int v=s*10;
			p.box(-23,0,v,19,0,v+2*s,BOARD);
			for (int x=-19;x<=19;x+=5) {
				p.box(x,-4,v,x,1,v,OAK);
				p.put(x,2,v,x%2==0 ? Blocks.LANTERN : Blocks.DARK_OAK_SLAB);
				p.line(x,-3,v,x+3,0,v,BEAM);
			}
			p.box(-20,-4,v,-18,3,v-s,OAK);
			p.box(-20,3,v,-18,3,v-s,COPPER);
			p.put(-19,4,v,Blocks.LANTERN);
			p.line(-19,2,v,-19,0,0,BEAM);
		}
		// Stone steps cut into the east wall lead down to the keel.
		for (int i=0;i<4;i++) {
			int x=18+i;
			p.box(x,-3+i,-1,x,1,1,Blocks.AIR);
			for (int v=-1;v<=1;v++) p.stair(x,-3+i,v,Blocks.STONE_BRICK_STAIRS,Direction.EAST);
		}
	}

	private void stocks() {
		for (int x=-13;x<=13;x+=4) {
			p.box(x,-3,-3,x,-3,3,OAK);
			for (int s : SIDES) {
				int breadth=LINES[x+17];
				p.box(x,-3,5*s,x,-3,7*s,BEAM);
				p.line(x,-3,7*s,x,0,(breadth-1)*s,OAK);
			p.line(x,-2,7*s,x,1,(breadth-1)*s,BEAM);
				p.put(x,-2,6*s,Blocks.SPRUCE_SLAB);
			}
		}
		// Stock from the timber raft rests on two trestles. Joints and clamps mark the saw bench.
		for (int v : new int[]{-18,16}) {
			int u=v<0 ? 7 : -16;
			for (int dx : new int[]{0,6}) p.box(u+dx,1,v-2,u+dx,1,v+2,OAK);
			for (int j=-1;j<=1;j++) {
				p.box(u-2+j,2,v+j,u+7+j,2,v+j,j==0 ? BEAM : Blocks.STRIPPED_OAK_WOOD);
				if (v<0) p.box(u+j,3,v+j,u+7,3,v+j,BEAM);
			}
			p.workstation(u+4,1,v+3,Blocks.STONECUTTER);
			p.put(u+1,1,v+3,Blocks.CRAFTING_TABLE);
		}
		for (int i=0;i<4;i++) {
			int x=16+i;
			p.box(x,1,14,x,1+(i%3),16+i%2,i%2==0 ? Blocks.STRIPPED_OAK_WOOD : BOARD);
			p.put(x,2+(i%3),14,COPPER);
		}
		p.workstation(19,1,18,Blocks.BARREL);
		p.workstation(18,1,18,Blocks.BARREL);
	}

	private void hull() {
		if (!p.near(-23,-7,16,7)) return;
		p.box(-14,-2,0,13,-2,0,OAK);
		for (int x=-17;x<=15;x++) {
			int w=LINES[x+17], sheer=x<=-11 ? 6 : 4;
			if (!p.near(x,-7,x,7)) continue;
			for (int h=-1;h<=sheer;h++) {
				int width=w-Math.max(0,3-h)/2;
				if (width<0 || h<1 && x< -13+h || x>13+h) continue;
				Block board=h==sheer ? OAK : h==2 ? DARK : h<=0 ? COPPER : BOARD;
				if (h==-1 || h==sheer) p.box(x,h,-width,x,h,width,h==-1 ? DARK : Blocks.OAK_PLANKS);
				for (int s : SIDES) {
					int v=s*width;
					p.put(x,h,v,board);
					if (h==3 && x%4==0 && x>=-8 && x<=8) {
						p.put(x,h,v,Blocks.POLISHED_BLACKSTONE);
						p.at(x,v+s,s>0 ? 0 : 2).workstation(0,h,0,Blocks.POLISHED_BLACKSTONE_BUTTON);
					}
					if (h==1 && x%4==1) p.put(x,h,v,GOLD);
					if (x%4==0 && h<=2 && width>=3) p.put(x,h,v-s,BEAM);
				}
			}
			for (int s : SIDES) {
				int v=s*w;
				p.put(x,sheer+1,v,x%3==0 ? OAK : DARK);
				p.put(x,sheer+2,v,Blocks.SPRUCE_SLAB);
				if (x%5==0) p.put(x,sheer+1,v,p.c.roof);
			}
		}
		// Close the rising bow and give the forecastle its own pair of stairs.
		for (int x=-17;x<=-12;x++) {
			int w=LINES[x+17];
			p.box(x,-1+Math.max(0,-13-x),-w,x,4,w,BOARD);
			p.put(x,4,0,BEAM);
		}
		p.box(-11,-1,-4,-11,5,4,OAK);
		p.box(13,-1,-3,13,3,3,OAK);
		p.box(14,1,-4,15,3,4,BEAM);
		for (int s : SIDES) {
			p.line(-16,6,s,-22,10,0,OAK);
			p.line(-16,5,s,-21,9,0,GOLD);
			p.box(-11,5,s*2,-11,5,s*3,BOARD);
			for (int i=0;i<2;i++) for (int a=2;a<=3;a++)
				p.stair(-10-i,5+i,a*s,Blocks.SPRUCE_STAIRS,Direction.WEST);
			p.put(-14,8,3*s,Blocks.LANTERN);
		}
		p.put(-22,11,0,Blocks.SEA_LANTERN);
		// The open hatch provides a route into the cargo hold.
		p.box(-3,4,-2,0,4,1,Blocks.AIR);
		p.box(1,0,-2,1,4,1,OAK);
		var hatch=p.at(0,-1,1);
		for (int y=0;y<=4;y++) hatch.workstation(0,y,0,Blocks.LADDER);
		for (int x : new int[]{-9,-6,5,8,11}) {
			p.workstation(x,0,-2,Blocks.BARREL);
			p.put(x,0,2,Blocks.STRIPPED_OAK_WOOD);
			p.put(x,2,0,Blocks.SEA_LANTERN);
			p.put(x,3,0,DARK);
		}
	}

	private void quarterdeck() {
		if (!p.near(4,-7,17,7)) return;
		p.box(9,5,-4,15,8,-4,DARK);
		p.box(9,5,4,15,8,4,DARK);
		for (int x : new int[]{9,15}) p.box(x,5,-4,x,8,4,BOARD);
		p.box(9,5,-1,9,7,1,Blocks.AIR);
		for (int s : SIDES) {
			p.box(10,6,4*s,14,7,4*s,p.c.glass);
			p.box(15,6,s,15,7,3*s,p.c.glass);
			p.box(9,5,s*5,15,5,s*5,GOLD);
			p.box(8,8,s*5,16,8,s*5,COPPER);
			for (int x : new int[]{9,12,15}) {
				p.box(x,6,s*5,x,7,s*5,OAK);
				p.put(x,8,s*5,Blocks.SEA_LANTERN);
			}
			for (int i=0;i<5;i++) {
				int x=4+i;
				p.box(x,4,s*3,x,4+i,s*4,DARK);
				for (int j=3;j<=4;j++) p.stair(x,5+i,s*j,Blocks.SPRUCE_STAIRS,Direction.EAST);
			}
			p.box(9,10,s*5,16,10,s*5,BEAM);
			p.put(16,11,s*5,Blocks.LANTERN);
		}
		p.box(9,9,-5,16,9,5,BOARD);
		p.box(16,10,-4,16,10,4,DARK);
		p.box(14,5,-2,14,5,2,BEAM);
		p.put(14,6,2,Blocks.LANTERN);
		p.put(14,5,-1,Blocks.CARTOGRAPHY_TABLE);
		p.stair(12,5,-1,Blocks.DARK_OAK_STAIRS,Direction.WEST);
		p.workstation(10,10,1,Blocks.GRINDSTONE);
	}

	// The yards are braced diagonally so the two courses catch a quartering wind.
	private void rig() {
		if (!p.near(-23,-10,19,11)) return;
		mast(-8,4,31,6);
		mast(3,4,40,8);
		mast(12,9,26,4);
		stay(-22,10,0,-8,30);
		stay(-8,30,0,3,39);
		stay(3,39,0,12,25);
		stay(12,25,0,16,10);
		// Triangular headsail runs along the forestay.
		for (int i=0;i<=10;i++) {
			int bottom=12+i/3, top=13+i*13/10;
			p.box(-20+i,bottom,0,-20+i,top,0,i==10 ? p.cloth() : Blocks.WOOL.white());
			p.put(-20+i,bottom,0,p.c.accent);
		}
		sail(-8,12,21,7,false);
		sail(-8,23,28,5,false);
		sail(3,14,25,9,true);
		sail(3,27,35,6,false);
		for (int i=0;i<=7;i++) {
			int y=23-i;
			p.line(12+i,y,0,12+i,y-1,0,BEAM);
			p.box(12+i,13+i/3,0,12+i,y-2,0,i==0 ? p.cloth() : Blocks.WOOL.white());
		}
	}

	// Continuous stays, including where a rope changes direction between blocks.
	private void stay(int x,int y,int z,int end,int top) {
		int length=Math.max(Math.abs(top-y),Math.max(Math.abs(end-x),Math.abs(z)));
		int a=x,b=y,d=z;
		p.put(x,y,z,BEAM);
		for (int i=1;i<=length;i++) {
			int u=x+(end-x)*i/length, h=y+(top-y)*i/length, v=z-z*i/length;
			if (a!=u) p.put(u,b,d,BEAM);
			if (b!=h) p.put(u,h,d,BEAM);
			if (d!=v) p.put(u,h,v,BEAM);
			a=u; b=h; d=v;
		}
	}

	private void mast(int x,int floor,int top,int spread) {
		p.box(x,floor,0,x,top,0,OAK);
		p.box(x-1,floor,0,x+1,floor,0,BEAM);
		for (int s : SIDES) {
			for (int u : new int[]{-2,1}) stay(x+u,floor+1,s*Math.min(5,spread),x,top-9);
			p.put(x,floor+1,s,COPPER);
		}
		int y=top-10;
		p.box(x-1,y,-1,x+1,y,1,BOARD);
		p.box(x,y+1,0,x,top,0,BEAM);
		for (int i=1;i<=6;i++) {
			int v=i<3 ? 0 : 1;
			p.box(x+i,top-2+i/4,v,x+i,top,v,i==1 ? Blocks.WOOL.white() : p.cloth());
			if (i==3) p.put(x+i,top-1,0,p.cloth());
		}
		p.put(x,top+1,0,Blocks.END_ROD);
	}

	private void sail(int x,int low,int high,int span,boolean device) {
		for (int z=-span;z<=span;z++) {
			int u=x+Math.floorDiv(z*2,3);
			int hem=low+2-Math.abs(z)*2/span;
			p.box(u-1,high,z,u,high,z,OAK);
			int last=u;
			for (int y=high-1;y>=hem;y--) {
				int wind=(int)Math.round(2.5*Math.sin(Math.PI*(y-hem)/(high-hem)));
				int outer=u-wind, d=Math.abs(z);
				int r=d+Math.abs(y-(low+high)/2);
				Block b=d==span ? p.cloth() : y==hem || d==span-1 ? p.c.accent :
						device && r==4 ? p.cloth() : device && r<=1 ? p.c.accent : Blocks.WOOL.white();
				p.box(outer,y,z,Math.max(last,outer+1),y,z,b);
				last=outer;
			}
			if (Math.abs(z)==span) stay(u,high,z,x,high+4);
		}
	}

	private void crane() {
		if (!p.near(1,2,20,17)) return;
		p.box(10,1,11,14,2,15,STONE);
		p.box(11,3,12,13,14,14,OAK);
		p.box(12,14,4,12,15,17,BEAM);
		for (int s : SIDES) {
			p.line(12+s,6,13,12+s,14,6,OAK);
			p.line(12+s,7,13,12+s,15,6,BOARD);
			p.box(12+s,4,11,12+s,7,11,COPPER);
		}
		p.box(12,11,4,12,14,4,Blocks.IRON_CHAIN);
		p.box(11,10,3,13,10,5,BOARD);
		p.box(11,11,3,13,11,5,BEAM);
		p.box(11,12,16,13,14,17,Blocks.POLISHED_TUFF);
		p.workstation(12,3,15,Blocks.GRINDSTONE);
		p.put(12,16,13,Blocks.LANTERN);
	}

	private void loft() {
		if (!p.near(-20,-23,3,-11)) return;
		p.box(-18,1,-22,0,1,-13,STONE);
		for (int x=-18;x<=0;x+=6) {
			for (int z : new int[]{-22,-13}) {
				p.box(x,2,z,x,7,z,OAK);
				p.line(x,4,z,x+(x==0 ? -3 : 3),7,z,BEAM);
			p.line(x,5,z,x+(x==0 ? -2 : 2),7,z,OAK);
				p.put(x,3,z,Blocks.SEA_LANTERN);
			}
			p.box(x,7,-22,x,7,-13,OAK);
		}
		p.box(-18,2,-22,0,4,-22,BOARD);
		for (int z=-23;z<=-12;z++) {
			int y=Math.min(z+23,-12-z)+7;
			p.box(-19,y,z,1,y,z,BOARD);
			for (int x=-19;x<=1;x++) p.stair(x,y+1,z,p.tiles(),z< -17 ? Direction.SOUTH : Direction.NORTH);
		}
		for (int x=-17;x<0;x++) {
			p.stair(x,1,-12,Blocks.STONE_BRICK_STAIRS,Direction.NORTH);
			p.put(x,2,-21,x%5==0 ? Blocks.CRAFTING_TABLE : BOARD);
			if (x%4==0) p.put(x,3,-21,Blocks.LANTERN);
		}
	}

	private void gangway() {
		p.box(-6,5,5,-3,9,6,Blocks.AIR);
		p.box(-6,4,6,-3,4,10,BOARD);
		for (int i=1;i<=4;i++) {
			int z=15-i;
			p.box(-6,0,z,-3,i-1,z,BEAM);
			for (int x=-6;x<=-3;x++) p.stair(x,i,z,Blocks.SPRUCE_STAIRS,Direction.NORTH);
		}
		for (int x : new int[]{-7,-2}) {
			for (int z=7;z<=14;z++) {
				int h=Math.min(4,15-z);
				p.put(x,h,z,OAK);
				p.put(x,h+1,z,Blocks.SPRUCE_SLAB);
				if (z==7 || z==11 || z==14) {
					p.box(x,0,z,x,h+1,z,BEAM);
					p.put(x,h+2,z,Blocks.LANTERN);
				}
			}
		}
	}

	// The sailmaker works a diagonal seam under a row of north lights. A smaller
	// topsail hangs between the attic frames while its bolt rope dries.
	private void sailmakers() {
		for(int x=-18;x<=0;x++) {
			boolean rib=x%6==0;
			p.box(x,5,-22,x,6,-22,rib ? OAK : Blocks.GLASS);
			p.box(x,7,-22,x,7,-22,BEAM);
			p.box(x,10,-20,x,12,-20,rib ? OAK : Blocks.GLASS);
			p.put(x,13,-20,rib ? BEAM : COPPER);
			p.box(x,13,-19,x,13,-17,COPPER);
			p.box(x,14,-19,x,14,-18,Blocks.CUT_COPPER_SLAB.waxed().weathered());
			if (rib) {
				p.box(x,8,-22,x,9,-21,BEAM);
				p.line(x,8,-21,x,12,-17,OAK);
				p.box(x,6,-15,x,7,-15,Blocks.IRON_CHAIN);
				p.hanging(x,5,-15);
			} else {
				p.put(x,11,-20,Blocks.GLASS);
				p.box(x,10,-19,x,11,-19,Blocks.AIR);
			}
		}
		p.box(-17,2,-18,-10,2,-16,BOARD);
		for(int x=-17;x<=-10;x++) {
			int k=(x+17)/3;
			p.box(x,3,-18,x,3,-18+k,Blocks.CARPET.white());
			if ((x&1)==0) p.put(x,3,-18+k,Blocks.CARPET.lightBlue());
		}
		p.workstation(-10,2,-16,Blocks.LOOM);
		p.box(-8,3,-18,-8,7,-18,OAK);
		p.workstation(-8,2,-18,Blocks.BARREL);
		p.box(-8,7,-18,-1,7,-18,BEAM);
		p.box(-1,2,-18,-1,6,-18,OAK);
		for(int x=-7;x<=-2;x++) {
			p.box(x,3+(x+7)/2,-18,x,6,-18,x==-7 ? p.cloth() : Blocks.WOOL.white());
			p.put(x,6,-17,Blocks.SPRUCE_TRAPDOOR);
		}
	}

	// A narrow lane for twisting rope faces the saw pit. The central gap joins
	// the road to the gangway without crossing a working line.
	private void ropewalk() {
		for(int x=-21;x<=21;x++) {
			p.box(x,0,21,x,0,22,x%5==0 ? BEAM : BOARD);
			p.put(x,0,23,x%5==0 ? COPPER : STONE);
			if(Math.abs(x)<=6) continue;
			if(x%5==0) {
				p.box(x,1,22,x,2,22,OAK);
				p.put(x,3,22,x%2==0 ? Blocks.LANTERN : Blocks.DARK_OAK_SLAB);
			} else if (Math.abs(x)>9 && Math.abs(x)<20) {
				p.across(x,1,22,Blocks.SPRUCE_FENCE);
			}
		}
		for(int x:new int[]{4,13}) {
			p.box(x,1,19,x,4,19,OAK);
			p.box(x,3,18,x,3,20,BEAM);
			p.put(x,5,19,Blocks.LANTERN);
			p.put(x,3,20,COPPER);
		}
		for(int x=5;x<=12;x++) {
			p.across(x,3,19,Blocks.DARK_OAK_FENCE);
			p.across(x,2,19,Blocks.OAK_FENCE);
		}
		p.box(4,1,17,6,1,18,BOARD);
		p.workstation(4,2,18,Blocks.GRINDSTONE);
		p.workstation(6,2,17,Blocks.BARREL);
		p.box(-20,1,14,-20,6,14,OAK);
		p.box(-20,1,19,-20,6,19,OAK);
		p.box(-20,6,14,-20,6,19,BEAM);
		p.box(-20,5,16,-20,5,17,Blocks.IRON_CHAIN);
		p.hanging(-20,4,16);
		p.hanging(-20,4,17);
	}
}
