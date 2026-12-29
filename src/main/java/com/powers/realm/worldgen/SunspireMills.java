package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Two mills carried by the great piers of the grain markets. Local south looks out over the gate. */
final class SunspireMills {
	private static final Block OAK=Blocks.DARK_OAK_WOOD;
	private static final Block BEAM=Blocks.STRIPPED_DARK_OAK_WOOD;
	private static final Block FIR=Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block BRASS=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block RIVET=Blocks.CHISELED_COPPER.waxed().exposed();
	private static final Block TILE=Blocks.DEEPSLATE_TILES;
	private static final Block LIGHT=Blocks.OCHRE_FROGLIGHT;
	private static final int[] SIDES=CrownLandmarks.SIDES;

	private SunspireMills() {}

	static void paint(KingdomLot p,boolean east) {
		if (!p.near(-15,-10,15,11)) return;
		int hub=east?43:46, brake=east?33:35;
		if (p.near(-8,-10,8,8)) {
			exchange(p,east?1:-1);
			tier(p,11,19,6,east?10:11,true,east);
			tier(p,19,27,6,east?9:10,false,east);
			tier(p,27,brake,5,east?8:9,false,east);
			tier(p,brake,hub-4,5,8,false,east);
			gallery(p);
			cap(p,hub,east);
			works(p,brake,hub,east?1:-1);
		}
		sails(p,hub,east);
	}

	private static void exchange(KingdomLot p,int hand) {
		// Replace only the middle canvas bay. The two gate trusses, scales, and
		// the five clear blocks along the cart lane remain in use.
		p.box(-5,8,-6,5,13,6,Blocks.AIR);
		for (int s:SIDES) {
			for (int t:SIDES) {
				int x=5*s,z=5*t;
				p.box(x,1,z,x,2,z,Blocks.POLISHED_TUFF);
				p.box(x,3,z,x,10,z,OAK);
				p.box(x,8,z,x,8,z,BRASS);
				p.corbel(s*4,7,z,Blocks.DARK_OAK_STAIRS,s<0?Direction.WEST:Direction.EAST);
				p.box(s*4,8,z,s*4,10,z,BEAM);
				p.line(s*4,8,z,s*2,10,z,BEAM);
				p.box(x,8,t*4,x,10,t*4,BEAM);
				p.corbel(x,7,t*4,Blocks.DARK_OAK_STAIRS,t<0?Direction.NORTH:Direction.SOUTH);
			}
			p.box(-6,10,5*s,6,10,5*s,OAK);
			p.box(5*s,10,-6,5*s,10,6,OAK);
			p.box(3*s,9,-5,3*s,10,5,BEAM);
			p.box(3*s,6,0,3*s,8,0,Blocks.IRON_CHAIN);
			p.hanging(3*s,5,0);
		}
		p.box(-5,10,0,5,10,0,OAK);
		// A bagging chute over the counter and a lantern beside the service ladder.
		p.box(-1,1,4,1,1,5,Blocks.SPRUCE_PLANKS);
		p.box(0,4,4,0,10,4,FIR);
		p.put(0,4,4,RIVET);
		p.workstation(0,2,4,Blocks.BARREL);
		p.put(-hand,2,5,Blocks.WOOL.white());
		p.put(hand,2,4,Blocks.FLOWER_POT);
		p.put(-4*hand,1,-4,Blocks.BARREL);
		p.put(-4*hand,2,-4,Blocks.LANTERN);
		p.box(-3*hand,1,-5,-2*hand,1,-4,Blocks.HAY_BLOCK);
		p.put(-3*hand,2,-5,Blocks.HAY_BLOCK);
		p.hanging(2*hand,8,-3);
		p.box(2*hand,9,-3,2*hand,10,-3,BEAM);
	}

	// A clipped square has straight bays for the windows and short diagonal
	// returns. A course of dark sills bears each successive, narrower storey.
	private static void tier(KingdomLot p,int floor,int top,int r,int cut,boolean stone,boolean east) {
		for (int x=-r;x<=r;x++) for (int z=-r;z<=r;z++) {
			int a=Math.max(Math.abs(x),Math.abs(z)),b=Math.abs(x)+Math.abs(z);
			if (b>cut || !p.near(x,z,x,z)) continue;
			boolean wall=a==r || b==cut;
			p.put(x,floor,z,wall?OAK:z%4==0?FIR:Blocks.SPRUCE_PLANKS);
			if (!wall) continue;
			boolean post=a==r && b==cut || b==cut && x*x==z*z;
			for (int y=floor+1;y<top;y++) {
				Block face;
				if (post || y==top-1) face=BEAM;
				else if (stone) face=y<=13?Blocks.POLISHED_TUFF:y<=15?Blocks.TUFF_BRICKS:Blocks.STONE_BRICKS;
				else if (floor==19) face=east?Blocks.SMOOTH_SANDSTONE:Blocks.CUT_SANDSTONE;
				else face=east?Blocks.SPRUCE_PLANKS:FIR;
				p.put(x,y,z,face);
			}
			p.put(x,top,z,OAK);
		}
		for (int turn=0;turn<4;turn++) {
			var f=p.at(0,0,turn);
			if (!f.near(-5,r,5,r+1)) continue;
			// The old pair of weighing scales is tied into the east mill's west wall.
			if (stone && east && turn==1) {
				f.box(-5,13,r,5,13,r,Blocks.STRIPPED_OAK_WOOD);
				continue;
			}
			int w=cut-r;
			for (int s:SIDES) {
				int offset=east || stone?1:2;
				for (int y=floor+2;y<=top-3;y++)
					f.put(s*offset,y,r,y==top-3?Blocks.STAINED_GLASS.yellow():Blocks.GLASS);
				f.shutter(s*(offset+1),floor+2,r+1,Blocks.SPRUCE_TRAPDOOR);
				f.shutter(s*(offset+1),floor+3,r+1,Blocks.SPRUCE_TRAPDOOR);
				if (stone) {
					f.box(s*w,floor+1,r+1,s*w,top-3,r+1,Blocks.POLISHED_TUFF);
					f.stair(s*w,top-2,r+1,Blocks.TUFF_BRICK_STAIRS,Direction.NORTH);
				} else {
					f.box(s*w,floor,r+1,s*w,top-1,r+1,OAK);
					f.line(s*w,floor+1,r+1,s*(w-2),floor+3,r+1,BEAM);
					f.put(s*w,top-1,r+1,RIVET);
				}
			}
			f.box(0,floor+1,r,0,top-1,r,BEAM);
			f.box(-2,floor+1,r+1,2,floor+1,r+1,stone?Blocks.STONE_BRICK_SLAB:Blocks.SPRUCE_SLAB);
			f.box(-2,top-2,r+1,2,top-2,r+1,BEAM);
			for (int x=-2;x<=2;x++) f.stair(x,top-1,r+1,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
		}
	}

	private static void gallery(KingdomLot p) {
		for (int x=-8;x<=8;x++) for (int z=-8;z<=8;z++) {
			int a=Math.max(Math.abs(x),Math.abs(z)),b=Math.abs(x)+Math.abs(z);
			if (a<6 && b<=8 || b>12) continue;
			boolean rim=a==8 || b==12;
			p.put(x,27,z,rim?OAK:Blocks.SPRUCE_PLANKS);
			if (rim) {
				boolean support=a==8 && (b==12 || b==8);
				if (support) p.put(x,28,z,FIR);
				else if (a==8) p.at(x,z,Math.abs(x)==8?1:0).across(0,28,0,Blocks.DARK_OAK_FENCE);
				else p.put(x,28,z,OAK);
				p.put(x,29,z,support?BRASS:Blocks.DARK_OAK_SLAB);
			}
		}
		for (int turn=0;turn<4;turn++) {
			var q=p.at(0,0,turn);
			for (int s:SIDES) {
				q.box(3*s,26,6,3*s,26,8,OAK);
				q.corbel(3*s,25,7,Blocks.SPRUCE_STAIRS,Direction.NORTH);
				q.put(3*s,26,8,RIVET);
				q.put(s*4,30,8,Blocks.LANTERN);
			}
		}
		p.box(-1,28,5,1,30,6,Blocks.AIR);
		p.box(-1,31,5,1,31,6,OAK);
	}

	// The east cap turns under a flared shingle bell. The western mill carries
	// a long boat roof, open at the stern for its sack hoist.
	private static void cap(KingdomLot p,int hub,boolean east) {
		// The last tier ends at the sill. Carry a continuous floor to the brake
		// wheel before the spindle and ladder are let through it in works().
		p.box(-4,hub-4,-4,4,hub-4,4,Blocks.SPRUCE_PLANKS);
		p.box(-4,hub-4,1,4,hub-4,1,FIR);
		for (int turn=0;turn<4;turn++) {
			var f=p.at(0,0,turn);
			f.box(-5,hub-4,5,5,hub+1,5,BEAM);
			f.box(-6,hub-4,5,6,hub-4,6,TILE);
			for (int s:SIDES) {
				f.box(4*s,hub-3,6,4*s,hub+1,6,OAK);
				f.put(4*s,hub,6,RIVET);
				f.box(s*2,hub-2,5,s*3,hub,5,Blocks.STAINED_GLASS.yellow());
				f.box(s*2,hub-3,6,s*3,hub-3,6,Blocks.DARK_OAK_SLAB);
				f.line(5*s,hub,6,3*s,hub+2,6,OAK);
			}
			f.box(-6,hub+1,6,6,hub+1,6,OAK);
		}
		for (int x=-7;x<=7;x++) for (int z=-7;z<=7;z++) {
			int ax=Math.abs(x),az=Math.abs(z),a=Math.max(ax,az);
			int rank=east?Math.max(a,(ax+az+1)*2/3):ax;
			if (rank>7) continue;
			int rise=(east?BELL:KEEL)[rank];
			int y=hub+rise;
			boolean verge=east?rank==7:ax==7 || az==7;
			p.box(x,y-1,z,x,y,z,verge?OAK:TILE);
			if (east) {
				if (rank<=1) p.put(x,y+1,z,BRASS);
				else if (rank==7 || rank==5) p.put(x,y+1,z,Blocks.DEEPSLATE_TILE_SLAB);
			} else {
				if (x==0) p.put(x,y+1,z,BRASS);
				else p.stair(x,y+1,z,az==7?Blocks.DARK_OAK_STAIRS:Blocks.DEEPSLATE_TILE_STAIRS,
						x<0?Direction.EAST:Direction.WEST);
				if (az==5) {
					p.box(x,hub+1,z,x,y-1,z,ax==0 || ax==4?OAK:Blocks.SPRUCE_PLANKS);
					if (ax==1) p.box(x,hub+2,z,x,hub+3,z,Blocks.GLASS);
				}
			}
		}
		if (east) {
			p.box(0,hub+9,0,0,hub+12,0,Blocks.DARK_OAK_FENCE);
			p.box(-2,hub+11,0,1,hub+11,0,BRASS);
			p.put(2,hub+11,0,Blocks.WOOL.yellow());
			p.put(2,hub+10,0,Blocks.WOOL.yellow());
			p.put(0,hub+13,0,Blocks.LANTERN);
		} else {
			p.box(0,hub-3,-5,0,hub-1,-5,Blocks.AIR);
			p.box(-1,hub-4,-7,1,hub-4,-5,OAK);
			for (int side:SIDES) {
				p.put(side,hub-3,-6,OAK);
				p.put(side,hub-3,-7,FIR);
				p.put(side,hub-2,-7,BRASS);
			}
			p.put(0,hub-3,-7,Blocks.DARK_OAK_FENCE_GATE);
			p.box(0,hub,-10,0,hub,-4,OAK);
			p.put(0,hub,-10,RIVET);
			p.box(0,hub-13,-10,0,hub-1,-10,Blocks.IRON_CHAIN);
			p.box(0,hub-15,-10,0,hub-14,-10,Blocks.HAY_BLOCK);
			p.put(0,hub-16,-10,Blocks.SPRUCE_SLAB);
			p.line(0,hub+2,-6,0,hub+1,-9,BEAM);
		}
	}
	private static final int[] BELL={7,7,6,5,4,3,3,2};
	private static final int[] KEEL={7,7,6,5,4,3,2,2};

	private static void works(KingdomLot p,int brake,int hub,int hand) {
		// Flour falls to the sifting bench below the stones.
		p.box(-2,12,3,2,12,4,Blocks.SPRUCE_PLANKS);
		p.box(-1,13,3,1,13,3,Blocks.BIRCH_TRAPDOOR);
		p.workstation(-2,13,3,Blocks.BARREL);
		p.put(2,13,3,Blocks.LANTERN);
		p.box(0,14,3,0,18,3,FIR);
		p.line(0,16,3,0,18,1,FIR);
		p.box(4,12,-2,4,12,0,Blocks.WOOL.white());
		p.box(4,13,-2,4,13,-1,Blocks.WOOL.white());
		p.workstation(-4,12,-1,Blocks.CRAFTING_TABLE);
		p.workstation(-4,12,0,Blocks.BARREL);
		p.workstation(-4,13,0,Blocks.BARREL);
		p.put(-4,12,1,Blocks.COMPOSTER);

		// A fixed bedstone and a lighter runner, with the rynd crossing the eye.
		for (int x=-2;x<=2;x++) for (int z=-2;z<=2;z++) {
			int depth=x*x+z*z;
			if (depth>5) continue;
			p.put(x,20,z,Blocks.POLISHED_ANDESITE);
			p.put(x,21,z,depth>=4?Blocks.POLISHED_DIORITE_SLAB:Blocks.POLISHED_DIORITE);
		}
		p.box(-1,22,0,1,22,0,RIVET);
		p.box(0,22,0,0,hub-1,0,BEAM);
		p.workstation(4*hand,20,0,Blocks.GRINDSTONE);
		p.put(-4*hand,20,0,Blocks.BARREL);
		p.put(-4*hand,21,0,Blocks.LANTERN);
		p.box(0,24,1,0,26,1,FIR);
		p.box(-1,26,1,1,26,3,FIR);
		p.put(0,23,1,RIVET);

		// Sack loft opens directly onto the reefing stage.
		for (int s:SIDES) {
			p.box(s*3,28,-2,s*3,28,1,Blocks.HAY_BLOCK);
			p.box(s*3,29,-2,s*3,29,s==hand?0:-1,Blocks.HAY_BLOCK);
			for (int z=-1;z<=1;z++)
				p.at(4*s,z,s>0?3:1).shutter(0,28,0,Blocks.SPRUCE_TRAPDOOR);
			p.put(3*s,28,2,Blocks.BARREL);
		}
		p.put(0,28,2,Blocks.COMPOSTER);
		p.put(hand,28,2,Blocks.HAY_BLOCK);
		p.workstation(-hand*3,brake+1,-1,Blocks.LECTERN);
		p.box(-2,brake+2,0,2,brake+2,0,OAK);
		p.box(0,brake+2,-2,0,brake+2,2,OAK);
		p.put(0,brake+2,0,RIVET);
		p.put(3,brake+1,2,Blocks.BARREL);
		p.put(3,brake+2,2,Blocks.LANTERN);

		// Brake wheel at the head, engaged with the spindle at the back.
		for (int x=-3;x<=3;x++) for (int y=-3;y<=3;y++) {
			int d=x*x+y*y;
			if (d>=8 && d<=11) p.put(x,hub+y,1,x*y==0?BRASS:OAK);
			else if (x==0 || y==0) p.put(x,hub+y,1,FIR);
		}
		p.box(0,hub,0,0,hub,9,OAK);
		for (int y:new int[]{11,19,27,brake,hub-4}) {
			p.box(-3*hand,y-1,-2,3*hand,y-1,-2,BEAM);
			p.hanging(-3*hand,y-2,-2);
			p.box(0,y-1,2,3,y-1,2,BEAM);
			p.hanging(2,y-2,2);
		}
		// One service ladder with an open landing at every floor.
		p.box(2*hand,1,-5,2*hand,hub-2,-5,OAK);
		for (int y=1;y<=hub-3;y++) p.workstation(2*hand,y,-4,Blocks.LADDER);
	}

	// One quarter of each wheel, from throat to tip. The reefed cloth bellies
	// behind a dark leading spar, with a pale seam and an ochre trailing edge.
	private static final String[] BIAS={
			"   ##", "    ##", "     ##", "     y##", "     yY##",
			"     yYY##", "     yYYY##", "     yYYYY##", "     yYYYYY##",
			"      yYYYYW##", "       yYYWW#","        yWW#", "         yy"
	};
	private static final String[] REACH={
			"   #", "   ##", "    #", "   y#", "  yY##",
			" yYYY#"," yYYY#"," yYYY##","  yYYY#","  yYYY#",
			"  yYYY##","   yYYY#","   yWWW#","   yyYy#"
	};

	private static void sails(KingdomLot p,int hub,boolean east) {
		if (!p.near(-14,8,14,11)) return;
		var cloth=east?BIAS:REACH;
		for (int i=0;i<cloth.length;i++) for (int j=0;j<cloth[i].length();j++) {
			char cell=cloth[i].charAt(j);
			if (cell==' ') continue;
			int u=j-3,v=i+1;
			for (int turn=0;turn<4;turn++) {
				Block material=switch (cell) {
					case '#' -> OAK;
					case 'y' -> Blocks.CONCRETE.yellow();
					case 'W' -> Blocks.WOOL.white();
					default -> Blocks.WOOL.yellow();
				};
				p.put(u,hub+v,9,material);
				if (cell=='#') p.put(u,hub+v,10,i==2 || i==8?RIVET:BEAM);
				else if (i==5 || i==10) p.put(u,hub+v,8,FIR);
				int t=u;
				u=-v;
				v=t;
			}
		}
		for (int x=-2;x<=2;x++) for (int y=-2;y<=2;y++) {
			int d=x*x+y*y;
			if (d>4) continue;
			p.box(x,hub+y,8,x,hub+y,9,OAK);
			p.put(x,hub+y,10,d==4?RIVET:d==2?BRASS:Blocks.GOLD_BLOCK);
		}
		p.put(0,hub,11,LIGHT);
	}
}
