package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** The hall of seven seats. Both great stairs reach the same south-facing terrace. */
public final class UnionKeep {
	public static final BlockPos COUNCIL=new BlockPos(-2304,88,2032);
	public static final BlockPos TERRACE=new BlockPos(-2304,136,2080);
	static final Block PEARL=Blocks.POLISHED_CALCITE_BRICKS, STONE=Blocks.POLISHED_DIORITE;
	static final Block WHITE=Blocks.SMOOTH_QUARTZ, RIB=Blocks.CALCITE_PILLAR, CAP=Blocks.CHISELED_QUARTZ_BLOCK;
	static final Block GREY=Blocks.POLISHED_ANDESITE, KNEE=Blocks.POLISHED_CALCITE_STAIRS;
	static final Block STUD=Blocks.CHISELED_COPPER.waxed().unaffected(), GOLD=Blocks.CUT_COPPER.waxed().unaffected();
	static final Block JADE=Blocks.CUT_COPPER.waxed().oxidized(), WASH=Blocks.CUT_COPPER.waxed().weathered();
	static final Block LAMP=Blocks.OCHRE_FROGLIGHT, BEAM=Blocks.DARK_OAK_WOOD, HEWN=Blocks.STRIPPED_SPRUCE_WOOD;
	static final int[] SIDES={-1,1};
	static final Block[] GLASS={Blocks.STAINED_GLASS.red(),Blocks.STAINED_GLASS.orange(),
			Blocks.STAINED_GLASS.yellow(),Blocks.STAINED_GLASS.lime(),Blocks.STAINED_GLASS.cyan(),
			Blocks.STAINED_GLASS.purple(),Blocks.STAINED_GLASS.pink()};
	static final Block[] COLOURS={Blocks.CONCRETE.red(),Blocks.CONCRETE.orange(),
			Blocks.CONCRETE.yellow(),Blocks.CONCRETE.lime(),Blocks.CONCRETE.cyan(),
			Blocks.CONCRETE.purple(),Blocks.CONCRETE.pink()};

	private static final Block[] THREADS={Blocks.CARPET.red(),Blocks.CARPET.orange(),Blocks.CARPET.yellow(),
			Blocks.CARPET.lime(),Blocks.CARPET.cyan(),Blocks.CARPET.purple(),Blocks.CARPET.pink()};
	private static final int[] SHELF_FACE={-95,-95,-95,-94,-94,-93,-93,-92,-90};

	private UnionKeep() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-47,-112,47,-25)) return;
		var p=new KingdomLot(c,0,0,0);
		if (c.near(-20,-108,20,-42)) {
			nave(c);
			for (int z:new int[]{-50,-62,-74,-90}) if (c.near(-14,z-2,14,z+2)) arch(p,z);
			for (int s:SIDES) if (p.near(14*s,-94,20*s,-42)) triforium(p,s);
			if (c.near(-13,-108,13,-94)) rose(p);
			if (c.near(-12,-96,12,-72)) council(p);
			if (c.near(-8,-63,8,-49)) chandelier(p.at(0,-56,0));
		}
		if (c.near(-25,-46,25,-25)) UnionKeepPorch.paint(c);
		for (int s:SIDES) if (p.near(20*s,-93,47*s,-35)) UnionKeepWing.paint(p,s);
		UnionKeepCrown.paint(c);
	}

	static int back(int x) {
		return -104+Math.max(0,Math.abs(x)-5)*2/3;
	}

	// The north end is clipped to the apse. Under the stone terrace the same
	// twelve-foot bays can be read in the dark timber joints above the nave.
	private static void nave(KingdomCanvas c) {
		for (int x=Math.max(-20,c.minX);x<=Math.min(20,c.minX+15);x++) {
			int a=Math.abs(x),rear=back(x);
			for (int z=Math.max(rear,c.minZ);z<=Math.min(-42,c.minZ+15);z++) {
				int seam=Math.floorMod(z+50,12);
				boolean border=a==4 || a==9 || a==15;
				boolean joint=seam==0 || z==-90;
				Block floor=border?joint?STUD:a==4?GREY:STONE:joint?STONE:
						Math.floorMod(x+2*z,5)==0?Blocks.POLISHED_CALCITE:WHITE;
				if (a==4 && seam==6) floor=Blocks.SEA_LANTERN;
				c.put(x,0,z,floor);
				boolean beam=a==0 || a==11 || a==19 || joint;
				c.put(x,50,z,beam?BEAM:Math.floorMod(x,4)==0||seam%4==0?HEWN:Blocks.SPRUCE_PLANKS);
				if (beam) c.put(x,49,z,HEWN);
				c.put(x,51,z,STONE);
				c.put(x,52,z,border?GREY:PEARL);
			}
			c.box(x,1,rear,x,49,rear,a%5==0?RIB:PEARL);
			for (int y:new int[]{3,13,26,39,48}) {
				c.box(x,y,rear-1,x,y,rear+1,y==3?STONE:y==48?CAP:GREY);
			}
			if (a>=7 && a%3==1) {
				c.box(x,1,rear-2,x,48,rear-1,RIB);
				for (int y:new int[]{4,13,26,39,48}) c.put(x,y,rear-2,CAP);
				c.put(x,49,rear-1,WHITE);
				c.stair(x,50,rear-1,KNEE,SOUTH);
			}
			if (a>=11 && a<19 && a%3!=1) {
				for (int y:new int[]{6,16,29,42}) {
					c.box(x,y,rear,x,y+4,rear,Blocks.STAINED_GLASS.lightBlue());
					c.put(x,y+5,rear,STONE);
				}
			}
		}
	}

	private static void triforium(KingdomLot p,int s) {
		int x=20*s;
		p.box(x,1,-94,x,49,-42,PEARL);
		for (int h:new int[]{13,26,39}) {
			p.box(x,h,-94,x,h,-42,BEAM);
			p.box(14*s,h,-93,19*s,h,-42,Blocks.OAK_PLANKS);
			p.box(14*s,h,-93,14*s,h,-42,HEWN);
			var lane=p.at(14*s,0,1);
			for (int z=-93;z<=-42;z++) {
				int j=Math.floorMod(z+50,6);
				if (j==0 || z==-93 || z==-42) {
					p.put(14*s,h+1,z,CAP);
					if (j==0) p.put(14*s,h+2,z,Blocks.LANTERN);
					p.corbel(14*s,h-1,z,Blocks.SPRUCE_STAIRS,s>0?EAST:WEST);
				} else lane.across(z,h+1,0,Blocks.DARK_OAK_FENCE);
			}
			for (int z:new int[]{-92,-85,-79,-70,-56,-50,-43}) {
				p.box(s*18,h+1,z,s*19,h+1,z,Blocks.SPRUCE_SLAB);
				p.box(s*19,h+2,z,s*19,h+6,z,HEWN);
				p.put(s*19,h+7,z,STUD);
			}
		}
		for (int z:new int[]{-91,-85,-79,-72,-66,-58,-51}) {
			for (int y:new int[]{4,17,30,43}) {
				p.box(x,y,z-1,x,y+4,z+1,Blocks.STAINED_GLASS.lightGray());
				p.box(x,y,z,x,y+4,z,HEWN);
				p.put(x,y+5,z,LAMP);
			}
		}
		for (int h:new int[]{0,13,26,39}) {
			for (int end:new int[]{-93,-42}) {
				for (int i=15;i<=19;i++) p.across(i*s,h+1,end,Blocks.DARK_OAK_FENCE);
			}
			int gate=h%26==0?-45:-62;
			p.box(x,h+1,gate-1,x,h+6,gate+1,Blocks.AIR);
			p.box(x,h+7,gate-1,x,h+7,gate+1,HEWN);
			for (int d:SIDES) {
				p.box(x,h+1,gate+d*2,x,h+7,gate+d*2,BEAM);
				p.put(19*s,h+5,gate+d*2,STUD);
			}
		}
		p.box(x,1,-78,x,8,-74,Blocks.AIR);
		p.box(x,9,-78,x,9,-74,HEWN);
	}

	private static void arch(KingdomLot p,int z) {
		for (int s:SIDES) {
			int x=s*11;
			p.box(x-1,1,z-1,x+1,35,z+1,PEARL);
			p.box(x-2,1,z-2,x+2,2,z+2,GREY);
			p.box(x-2,3,z-1,x+2,3,z+1,STONE);
			p.box(x-1,3,z-2,x+1,3,z+2,STONE);
			for (int d:SIDES) {
				p.box(x+d*2,4,z,x+d*2,34,z,RIB);
				p.box(x,4,z+d*2,x,34,z+d*2,RIB);
				for (int y:new int[]{5,12,25,33}) {
					p.put(x+2*d,y,z,y==5?GOLD:CAP);
					p.put(x,y,z+2*d,y==5?GOLD:CAP);
				}
				p.corbel(x+d*2,35,z,KNEE,d>0?WEST:EAST);
				p.put(x+d*2,36,z,WHITE);
			}
			for (int y:new int[]{8,21,31}) {
				p.box(10*s,y,z,10*s,y+1,z,LAMP);
				p.box(9*s,y,z,9*s,y+1,z,Blocks.COPPER_GRATE.waxed().unaffected());
			}
			p.box(x-1,35,z-1,x+1,48,z+1,BEAM);
			p.box(x-2,36,z-2,x+2,37,z+2,HEWN);
		}
		for (int x=-10;x<=10;x++) {
			int a=Math.abs(x),h=47-a;
			p.box(x,h,z,x,49,z,BEAM);
			for (int d:SIDES) {
				p.put(x,h,z+d,WHITE);
				p.put(x,h+1,z+d,HEWN);
				if (a!=0) p.corbel(x,h-1,z+d,KNEE,x<0?WEST:EAST);
			}
			p.put(x,h,z,a==0?STUD:a%3==0?GOLD:HEWN);
		}
	}

	private static void chandelier(KingdomLot p) {
		p.box(0,17,0,0,49,0,Blocks.IRON_CHAIN);
		p.box(0,16,0,0,26,0,BEAM);
		for (int i=0;i<4;i++) {
			var f=p.at(0,0,i);
			f.box(0,20,0,0,20,6,HEWN);
			f.box(0,24,0,0,24,3,BEAM);
			f.box(0,25,3,0,29,3,Blocks.IRON_CHAIN);
			f.box(0,29,0,0,29,3,HEWN);
			f.line(0,26,0,0,21,5,Blocks.DARK_OAK_WOOD);
			f.line(0,25,0,0,20,5,HEWN);
			f.box(-2,20,5,2,20,5,BEAM);
			f.box(2,20,4,3,20,4,BEAM);
			f.put(3,20,3,STUD);
			f.box(0,18,6,0,19,6,Blocks.IRON_CHAIN);
			f.hanging(0,17,6);
			f.box(3,18,3,3,19,3,Blocks.IRON_CHAIN);
			f.hanging(3,17,3);
			for (int d:SIDES) {
				f.put(2*d,21,5,LAMP);
				f.put(2*d,22,5,Blocks.SPRUCE_SLAB);
				f.corbel(d,19,5,Blocks.DARK_OAK_STAIRS,d<0?EAST:WEST);
			}
		}
		p.put(0,16,0,STUD);
		p.put(0,15,0,LAMP);
		p.put(0,14,0,Blocks.DARK_OAK_FENCE);
		p.hanging(0,13,0);
	}

	private static void council(KingdomLot p) {
		for (int step=1;step<=3;step++) {
			int z=-71-step;
			for (int x=-12;x<=12;x++) {
				int a=Math.abs(x);
				if (a>13-step) continue;
				p.box(x,step,-94+a/2,x,step,z-(a>5?2:0),a>5?STONE:WHITE);
				if (a<=5) p.stair(x,step,z,KNEE,NORTH);
				else p.stair(x,step,z-2,KNEE,NORTH);
			}
		}
		p.box(-5,3,-90,5,3,-75,Blocks.OAK_PLANKS);
		p.box(-2,3,-83,2,3,-75,PEARL);
		for (int s:SIDES) {
			p.box(4*s,3,-85,4*s,3,-75,HEWN);
			p.box(5*s,4,-80,5*s,4,-78,HEWN);
			p.put(s*5,5,-80,Blocks.LANTERN);
			p.put(s*5,5,-78,Blocks.POTTED_WHITE_TULIP);
			p.put(s*3,3,-76,STUD);
		}
		library(p);
		rug(p);
		chair(p.at(0,-90,0),0);
		for (int side:SIDES) {
			chair(p.at(4*side,-89,0),side);
			chair(p.at(7*side,-86,0),2*side);
			chair(p.at(10*side,-82,side),3*side);
			// Benches for the two clerks, just outside the paths to the seats.
			p.box(7*side,4,-79,9*side,4,-79,Blocks.DARK_OAK_PLANKS);
			p.put(8*side,4,-79,Blocks.CARTOGRAPHY_TABLE);
			p.put(7*side,5,-79,Blocks.LANTERN);
			p.put(9*side,5,-79,side<0?Blocks.POTTED_RED_TULIP:Blocks.POTTED_PINK_TULIP);
			p.stair(8*side,4,-78,Blocks.SPRUCE_STAIRS,SOUTH);
		}
		p.put(0,4,-80,STUD);
	}

	private static void chair(KingdomLot p,int i) {
		int height=i==0?8:7;
		p.box(0,4,0,0,height,0,Blocks.DARK_OAK_PLANKS);
		p.stair(0,4,1,Blocks.DARK_OAK_STAIRS,NORTH);
		p.put(0,5,0,COLOURS[i+3]);
		p.put(0,6,0,COLOURS[i+3]);
		p.state(0,6,1,UnionColours.flag(i+3).defaultBlockState()
				.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING,SOUTH));
		p.put(0,height,0,i==0?STUD:Blocks.DARK_OAK_PLANKS);
		p.put(0,height+1,0,Blocks.DARK_OAK_SLAB);
		for (int s:SIDES) {
			p.box(s,4,0,s,height-1,0,Blocks.DARK_OAK_PLANKS);
			p.put(s,4,0,BEAM);
			p.put(s,6,0,BEAM);
			p.put(s,4,1,Blocks.DARK_OAK_PLANKS);
			p.put(s,5,1,Blocks.DARK_OAK_SLAB);
			p.stair(s,height,0,Blocks.DARK_OAK_STAIRS,s<0?EAST:WEST);
		}
	}

	// North to south. Each lane widens at its chair. The blank centre and
	// the flush southern edge leave visitors room to use the copper seal.
	private static final String[] WEAVE={
			".......GGG.......",
			"...YYY.GGG.BBB...",
			"...YYY.GGG.BBB...",
			"....YYY.G.BBB....",
			"OOO..YY.G.BB..III",
			"OOOO..Y.G.B..IIII",
			"RR.OOO.....III.PP",
			"RRR.OOO...III.PPP",
			"RRRRRR.....PPPPPP",
			"..RRRRR...PPPPP..",
			".....RR...PP....."
	};

	private static void rug(KingdomLot p) {
		for (int row=0;row<WEAVE.length;row++) for (int x=-8;x<=8;x++) {
			int z=row-88;
			int colour="ROYGBIP".indexOf(WEAVE[row].charAt(x+8));
			if (colour<0 && z> -79) continue;
			p.put(x,3,z,colour<0?WHITE:COLOURS[colour]);
			if (colour>=0 && z<=-80) p.put(x,4,z,THREADS[colour]);
		}
		for (int side:SIDES) {
			p.put(6*side,4,-82,Blocks.CARPET.white());
			p.put(5*side,4,-81,Blocks.CARPET.white());
			p.put(2*side,3,-82,LAMP);
			p.put(2*side,4,-82,Blocks.CARPET.white());
		}
		p.put(0,3,-82,LAMP);
		p.put(0,4,-82,Blocks.CARPET.white());
	}

	private static void library(KingdomLot p) {
		// Full-height outer bays turn toward the seats; the low central shelves
		// leave the seven panes of the lower window visible from the aisle.
		for (int x=-8;x<=8;x++) {
			int a=Math.abs(x), z=SHELF_FACE[a], high=a<3?7:a<7?9:11;
			boolean post=a==3||a==6||a==8;
			p.box(x,1,z-1,x,3,z,STONE);
			p.box(x,4,z-1,x,high,z,post?BEAM:Blocks.BOOKSHELF);
			p.box(x,high+1,z-1,x,high+1,z,HEWN);
			p.put(x,high+2,z,post?Blocks.LANTERN:Blocks.SPRUCE_SLAB);
			p.put(x,4,z,post?HEWN:Blocks.DARK_OAK_PLANKS);
			if (post) p.put(x,high,z,STUD);
		}
		for (int s:SIDES) {
			p.box(8*s,1,-89,8*s,3,-87,STONE);
			p.box(8*s,4,-89,8*s,11,-87,Blocks.BOOKSHELF);
			p.box(8*s,4,-87,8*s,11,-87,BEAM);
			p.box(8*s,12,-89,8*s,12,-87,HEWN);
			p.put(8*s,13,-87,Blocks.LANTERN);
			p.put(7*s,4,-88,Blocks.CARTOGRAPHY_TABLE);
		}
	}

	private static void rose(KingdomLot p) {
		// Both sides of the tracery follow the seven spokes of the seal.
		for (int x=-10;x<=10;x++) {
			int z=back(x);
			p.box(x,14,z,x,36,-101,PEARL);
			for (int b=-9;b<=9;b++) {
				int d=x*x+b*b,y=25+b;
				if (d>95) continue;
				int spoke=Math.floorMod((int)Math.round(Math.atan2(x,b)*7/(Math.PI*2)),7);
				if (d<6 || d>78) {
					p.box(x,y,z,x,y,-101,d<6?LAMP:WHITE);
					p.put(x,y,-100,d<6?STUD:STONE);
				} else {
					double t=Math.atan2(x,b)*7/(Math.PI*2);
					boolean seam=Math.abs(t-Math.rint(t))>.405 || d>=28&&d<=34;
					p.box(x,y,z,x,y,-101,seam?GOLD:GLASS[spoke]);
					if (!seam && d>52 && d<63) p.put(x,y,-102,LAMP);
				}
			}
			int h=46-Math.abs(x);
			p.box(x,h-1,Math.min(z,-102),x,h,-101,HEWN);
			p.put(x,h,-100,CAP);
			if (Math.abs(x)<=3) {
				int tip=14-Math.abs(x);
				p.box(x,4,-105,x,tip,-100,BEAM);
				p.box(x,5,-105,x,tip-1,-101,COLOURS[x+3]);
				p.box(x,5,-100,x,tip-1,-100,GLASS[x+3]);
				p.put(x,tip-2,-101,LAMP);
				p.put(x,tip,-99,x==0?STUD:HEWN);
			}
		}
		for (int s:SIDES) {
			p.box(10*s,1,-100,10*s,36,-99,RIB);
			p.box(11*s,1,-100,11*s,36,-99,WHITE);
			p.box(11*s,1,-100,11*s,4,-99,GREY);
			for (int y:new int[]{6,13,27,35}) {
				p.put(10*s,y,-99,CAP);
				p.put(11*s,y,-99,GOLD);
			}
			for (int i=-2;i<=2;i++) {
				int x=(7+i)*s, arch=20-2*Math.abs(i);
				if (Math.abs(i)<2) {
					p.box(x,5,back(x),x,arch-1,-101,Blocks.STAINED_GLASS.lightBlue());
					p.box(x,5,-100,x,arch-1,-100,Blocks.STAINED_GLASS.lightBlue());
					p.put(x,arch-2,-101,LAMP);
					p.put(x,12,-100,GOLD);
				} else p.box(x,4,-100,x,arch-1,-100,RIB);
				p.put(x,arch,-100,WHITE);
				p.put(x,arch+1,-100,HEWN);
				if (i!=0) p.corbel(x,arch-1,-99,KNEE,i*s<0?WEST:EAST);
				else p.put(x,arch,-99,STUD);
			}
			p.box(4*s,3,-104,4*s,12,-103,RIB);
			p.box(4*s,37,-104,4*s,42,-103,RIB);
		}
	}
}
