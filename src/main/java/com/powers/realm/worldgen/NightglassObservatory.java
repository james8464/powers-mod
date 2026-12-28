package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.hash;

/** The mapmakers' house. A trunnion-mounted glass points through the open east shutter.
 * Two flights rise behind the bookcases to the chart room and the observing floor. */
final class NightglassObservatory {
	private static final Block INK = Blocks.DEEPSLATE_TILES, SLATE = Blocks.DEEPSLATE_BRICKS;
	private static final Block LIMESTONE = Blocks.CALCITE, ASH = Blocks.TUFF_BRICKS;
	private static final Block IVORY = Blocks.SMOOTH_QUARTZ, OAK = Blocks.DARK_OAK_WOOD;
	private static final Block BLUE = Blocks.DYED_TERRACOTTA.blue(), LAPIS = Blocks.LAPIS_BLOCK;
	private static final Block BRASS = Blocks.GOLD_BLOCK, BRONZE = Blocks.CUT_COPPER.waxed().exposed();
	private static final Block LENS = Blocks.STAINED_GLASS.lightBlue(), LIGHT = Blocks.SEA_LANTERN;
	private static final Block OCHRE = Blocks.HONEYCOMB_BLOCK;
	private static final int[] SIDES = {-1,1};

	private NightglassObservatory() {}

	static void paint(KingdomLot p) {
		if (!p.near(-23,-23,23,23)) return;
		forecourt(p);
		KingdomLot tower = p.at(-3,-3,0);
		if (tower.near(-17,-17,17,19)) {
			drum(tower);
			for (int i=0;i<4;i++) facade(tower.at(0,0,i),i==0);
			door(tower);
			charts(tower);
			instruments(tower);
			stairs(tower);
			dome(tower);
			mount(tower);
		}
		telescope(tower);
		workshop(p.at(16,12,0));
		if (p.near(10,6,22,19)) optics(p.at(16,12,0));
		armillary(p.at(-16,15,0));
	}

	private static void forecourt(KingdomLot p) {
		for (int x=-22;x<=22;x++) {
			if (!p.near(x,-22,x,23)) continue;
			for (int z=-22;z<=23;z++) {
				if (!p.near(x,z,x,z)) continue;
				int edge=Math.max(Math.abs(x),Math.abs(z)), seed=hash(x,z);
				int walk=Math.abs(x+Math.min(3,Math.max(0,22-z)));
				boolean street=(z>=10 && (walk<6 || Math.abs(z-19)<3)) || Math.abs(x-17)<3;
				Block stone=seed%7==0 ? Blocks.COBBLESTONE : seed%3==0 ? ASH : Blocks.ANDESITE;
				if (street) {
					p.put(x,0,z,walk==5 || z==21 && walk>5 ? SLATE : stone);
					if (z>16 && walk==4) p.put(x,0,z,z%4==0 ? LIGHT : LIMESTONE);
				} else if (edge>=18 || x>10 || z>=10) {
					int h = z>10 || x>12 ? 0 : Math.max(0,(edge-17+seed%4)/3);
					p.box(x,0,z,x,h,z,h>0 ? stone : Blocks.MOSS_BLOCK);
					if (h>0) p.put(x,h+1,z,Blocks.SNOW);
					else if (seed%4==0) p.put(x,1,z,seed%3==0 ? Blocks.CORNFLOWER : Blocks.FERN);
				}
			}
		}
		for (int i=-18;i<=18;i+=6) {
			p.box(i-3,1,-21,i+3,2,-21,ASH);
			p.box(i,1,-21,i,4,-21,SLATE);
			p.put(i,5,-21,LIGHT);
			p.put(i,6,-21,Blocks.DEEPSLATE_TILE_SLAB);
		}
		fir(p.at(-19,-16,0),16);
		fir(p.at(-12,-19,0),11);
		fir(p.at(-19,5,0),13);
		fir(p.at(15,-18,0),17);
		fir(p.at(19,-11,0),12);
	}

	private static void fir(KingdomLot p,int h) {
		if (!p.near(-4,-4,4,4)) return;
		p.box(0,1,0,0,h,0,Blocks.SPRUCE_LOG);
		for (int y=4;y<=h+1;y++) {
			int r=Math.min(4,Math.max(0,(h+2-y)/3-(y%3==0?1:0)));
			for (int i=-r;i<=r;i++) for (int j=-r;j<=r;j++) {
				if (i==0 && j==0 && y<=h || i*i+j*j>r*(r+1)) continue;
				p.put(i,y,j,Blocks.SPRUCE_LEAVES);
				if ((hash(i+y,j)&3)==0) p.put(i,y+1,j,Blocks.SNOW);
			}
		}
	}

	private static void drum(KingdomLot p) {
		for (int x=-16;x<=16;x++) {
			if (!p.near(x,-16,x,16)) continue;
			for (int z=-16;z<=16;z++) {
				if (!p.near(x,z,x,z)) continue;
				int r=Math.max(Math.abs(x),Math.abs(z)), d=Math.abs(x)+Math.abs(z);
				if (d<=22 && r<=15) {
					p.box(x,0,z,x,2,z,hash(x,z)%3==0?Blocks.POLISHED_TUFF:ASH);
					p.put(x,3,z,SLATE);
					if (d>=16 || r>=11) p.put(x,22,z,INK);
				}
				if (x*x+z*z<=250) p.put(x,23,z,r>13?BRONZE:Blocks.STRIPPED_SPRUCE_WOOD);
				if (r>13 || d>19) continue;
				for (int y : new int[]{3,13}) {
					p.put(x,y,z,(r==11 || d==17) ? OAK : y==3?Blocks.SMOOTH_STONE:Blocks.SPRUCE_PLANKS);
					if (r==13 || d==19) p.box(x,y+1,z,x,y+9,z,LIMESTONE);
					if (r==12 || d==18) p.put(x,y+9,z,OAK);
				}
			}
		}
	}

	/** Flat lancets alternate with cut corners. A dressed diagonal buttress ties each pair together. */
	private static void facade(KingdomLot p,boolean entrance) {
		if (!p.near(-7,5,16,16)) return;
		for (int y : new int[]{3,13}) {
			p.box(-6,y,13,6,y,14,SLATE);
			for (int i=6;i<=13;i++) {
				int z=19-i;
				p.box(i,y,z,i+1,y,z+1,SLATE);
				if (i>7 && i<12) {
					int top=y+7-(i==8 || i==11 ? 2:0);
					p.box(i,y+2,z,i,top,z,Blocks.STAINED_GLASS.blue());
					p.put(i,top+1,z,BRONZE);
					p.put(i,y+1,z+1,ASH);
					p.put(i+1,y+1,z,ASH);
					p.put(i,y+4,z,i%2==0 ? LIGHT : LENS);
				}
			}
			for (int x : new int[]{-4,0,4}) {
				if (entrance && y==3 && x==0) continue;
				for (int i=-2;i<=2;i++) {
					int top=y+8-Math.abs(i)*2;
					int u=x+i;
					if (Math.abs(i)<2) {
						p.box(u,y+2,13,u,top,13,Blocks.STAINED_GLASS.blue());
						p.put(u,y+4-Math.abs(i),13,i==0 ? LIGHT : LENS);
						p.put(u,top,13,LENS);
					} else p.box(u,y+1,13,u,y+8,14,ASH);
					p.box(u,top+1,14,u,top+2,14,Math.abs(i)==2 ? SLATE : INK);
					p.put(u,y+1,14,Blocks.POLISHED_TUFF);
				}
				p.put(x,y+9,15,BRONZE);
			}
			p.box(-6,y+9,13,6,y+9,14,INK);
		}
		for (int x : new int[]{6,13}) {
			int z=19-x;
			p.box(x-1,1,z-1,x+1,22,z+1,SLATE);
			p.box(x-1,1,z-1,x+2,4,z+2,ASH);
			p.box(x+1,5,z+1,x+1,21,z+1,Blocks.POLISHED_BASALT);
			for (int y : new int[]{5,12,21}) {
				p.box(x-1,y,z-1,x+2,y,z+2,INK);
				p.put(x+2,y+1,z+2,LIGHT);
				p.put(x+2,y+2,z+2,Blocks.DEEPSLATE_BRICK_SLAB);
			}
		}
	}

	private static void door(KingdomLot p) {
		if (!p.near(-9,11,9,19)) return;
		p.box(-2,4,12,2,8,15,Blocks.AIR);
		p.box(-1,9,13,1,9,13,Blocks.AIR);
		for (int x=-5;x<=5;x++) {
			int d=Math.abs(x);
			int h=14-d;
			p.box(x,h,13,x,h+1,18,INK);
			p.put(x,h,18,d%2==0?BRONZE:SLATE);
			p.box(x,h-2,17,x,h-1,17,OAK);
			p.put(x,h-2,18,d==0?LIGHT:LIMESTONE);
			for (int j=1;j<=3;j++) {
				int z=19-j;
				if (j>1) p.box(x,1,z,x,j-1,z,ASH);
				if (d<5) p.stair(x,j,z,Blocks.POLISHED_TUFF_STAIRS,Direction.NORTH);
				else p.box(x,j,z,x,j+1,z,SLATE);
			}
		}
		for (int s : SIDES) {
			p.box(s*4,3,15,s*4,10,16,Blocks.QUARTZ_PILLAR);
			p.box(s*4,4,17,s*4,8,17,SLATE);
			p.put(s*4,9,17,Blocks.LANTERN);
			p.box(s*7,10,16,s*7,20,16,Blocks.WOOL.blue());
			p.box(s*8,12,16,s*8,20,16,Blocks.WOOL.blue());
			p.put(s*7,15,16,IVORY);
			p.box(s*6,21,15,s*9,21,16,OAK);
		}
	}

	private static void charts(KingdomLot p) {
		if (!p.near(-12,-12,12,12)) return;
		// Chart mosaic with a north-pointing needle and an offset winter constellation.
		for (int x=-5;x<=5;x++) for (int z=-5;z<=5;z++) {
			int d=x*x+z*z;
			if (d>30) continue;
			boolean wind=Math.abs(x)==Math.abs(z) || x==0 || z==0;
			p.put(x,3,z,d>=20 ? BRONZE : x==0 && z<0 ? BRASS : wind ? IVORY : LAPIS);
		}
		for (int y : new int[]{3,13}) {
			for (int i=-5;i<=5;i++) {
				p.box(-12,y+1,i,-12,y+7,i,i%5==0 ? OAK:Blocks.BOOKSHELF);
				p.box(-11,y+3,i,-11,y+3,i,Blocks.DARK_OAK_SLAB);
				if (i%4==0) p.put(-11,y+4,i,Blocks.LANTERN);
				if (y==3) p.box(i,4,-12,i,7,-12,i%3==0?OAK:Blocks.BOOKSHELF);
			}
			p.box(-8,y+1,-4,-7,y+1,3,Blocks.DARK_OAK_PLANKS);
			p.workstation(-7,y+1,0,Blocks.CARTOGRAPHY_TABLE);
			p.workstation(-7,y+1,-2,Blocks.LECTERN);
			p.put(-8,y+2,3,Blocks.LANTERN);
			p.put(-8,y+2,-3,Blocks.POTTED_BLUE_ORCHID);
			p.stair(-5,y+1,0,Blocks.SPRUCE_STAIRS,Direction.EAST);
			p.box(0,y+6,0,0,y+9,0,Blocks.IRON_CHAIN);
			p.box(-2,y+6,0,2,y+6,0,BRONZE);
			p.box(0,y+6,-2,0,y+6,2,BRONZE);
			for (int k : SIDES) {
				p.put(k*2,y+5,0,LIGHT);
				p.put(0,y+5,k*2,LIGHT);
			}
		}
		p.box(-2,14,-3,3,14,3,OAK);
		for (int i=-2;i<=3;i++) for (int j=-3;j<=3;j++) {
			p.put(i,14,j,(i*j+3*i-j)%4==0?Blocks.MOSS_BLOCK:Blocks.WOOL.lightBlue());
		}
		for (int x : new int[]{-3,4}) {
			p.put(x,14,3,Blocks.BARREL);
			p.put(x,15,3,Blocks.LANTERN);
			p.put(x,14,-3,Blocks.CARTOGRAPHY_TABLE);
		}
	}

	private static void instruments(KingdomLot p) {
		// A plan chest tucked beneath the first flight; drafting supplies by the north window.
		p.box(6,4,-4,9,5,-2,Blocks.SPRUCE_PLANKS);
		for (int j=-4;j<=-2;j++) {
			p.put(6,4,j,Blocks.BARREL);
			p.put(6,5,j,Blocks.BARREL);
			p.put(6,6,j,Blocks.DARK_OAK_SLAB);
		}
		p.box(7,6,-4,9,6,-4,Blocks.BOOKSHELF);
		p.put(8,7,-4,Blocks.LANTERN);
		p.box(-4,4,-10,3,4,-10,Blocks.SPRUCE_PLANKS);
		p.put(-4,5,-10,Blocks.POTTED_FERN);
		p.put(3,5,-10,Blocks.LANTERN);
		p.workstation(0,4,-10,Blocks.CARTOGRAPHY_TABLE);
		p.stair(0,4,-8,Blocks.DARK_OAK_STAIRS,Direction.SOUTH);
		for (int s : SIDES) {
			p.box(s*5,12,-10,s*5,12,10,OAK);
			p.box(-10,12,s*5,10,12,s*5,OAK);
		}
		// Engraved altitude scale below the swing of the barrel and deck lights on the hour marks.
		for (int x=0;x<=15;x++) for (int z=-13;z<=13;z++) {
			if (!p.near(x,z,x,z)) continue;
			int d=x*x+z*z;
			if (d>224) continue;
			if (d>=181 && d<=211) {
				int mark=(int)Math.round(24*Math.atan2(z,x)/Math.PI);
				p.put(x,23,z,mark%4==0 ? LIGHT : BRONZE);
			} else if (d>=77 && d<=94) p.put(x,23,z,BRASS);
			else if (Math.abs(z)==x || z==0) p.put(x,23,z,OAK);
		}
		for (int s : SIDES) {
			p.box(4,24,s*10,8,24,s*10,OAK);
			p.put(4,25,s*10,Blocks.LANTERN);
			p.put(6,24,s*10,Blocks.CARTOGRAPHY_TABLE);
			p.put(8,25,s*10,Blocks.FLOWER_POT);
			p.stair(6,24,s*8,Blocks.SPRUCE_STAIRS,s>0 ? Direction.NORTH:Direction.SOUTH);
		}
	}

	private static void stairs(KingdomLot p) {
		for (int i=0;i<2;i++) {
			KingdomLot a=p.at(0,0,-i);
			if (!a.near(5,-9,10,7)) continue;
			int y=3+i*10;
			a.box(6,y+10,-9,9,y+10,-5,Blocks.SPRUCE_PLANKS);
			a.box(i==0 ? 6 : 8,y+10,-4,9,y+10,-1,Blocks.AIR);
			for (int j=1;j<=10;j++) {
				int z=5-j;
				a.box(i==0 ? 6 : 8,y+j-1,z,9,y+j-1,z,OAK);
				for (int x=i==0 ? 6 : 8;x<=9;x++) a.stair(x,y+j,z,Blocks.SPRUCE_STAIRS,Direction.NORTH);
				a.put(10,y+j,z,Blocks.DARK_OAK_FENCE);
				a.put(10,y+j+1,z,Blocks.DARK_OAK_SLAB);
				if (j%4==1 && (i==0 || j<9)) {
					a.box(i==0 ? 5 : 7,y+j-1,z,i==0 ? 5 : 7,y+j+1,z,OAK);
					a.put(i==0 ? 5 : 7,y+j+2,z,Blocks.LANTERN);
				}
			}
		}
	}

	private static void dome(KingdomLot p) {
		for (int x=-16;x<=16;x++) for (int z=-16;z<=16;z++) {
			int d=x*x+z*z;
			if (d>264 || !p.near(x,z,x,z)) continue;
			boolean slit=x>=-4 && Math.abs(z)<=7;
			if (d>=210) {
				p.put(x,24,z,INK);
				if (!slit) p.put(x,25,z,BRONZE);
			}
			if (slit) continue;
			// Bound the inner and outer surface independently to keep the steep sides watertight.
			int top=25+(int)Math.sqrt(264-d);
			int bottom=25+(int)Math.sqrt(Math.max(0,213-d));
			boolean edge=x==-5 && Math.abs(z)<=8 || Math.abs(z)==8 && x>=-4;
			boolean rib=x==0 || z==0 || Math.abs(x)==Math.abs(z);
			p.box(x,bottom,z,x,top,z,edge ? BRONZE : rib ? SLATE : d<67 ? LAPIS : BLUE);
			if (rib || edge) p.put(x,top+1,z,edge||d<10 ? BRASS:BRONZE);
			if (bottom==25 && hash(x,z)%11==0) p.put(x,26,z,LIGHT);
		}
	}

	private static void mount(KingdomLot p) {
		if (!p.near(-7,-8,8,8)) return;
		for (int s : SIDES) {
			int z=6*s;
			p.box(-5,24,z-1,5,24,z+1,SLATE);
			for (int j=-1;j<=1;j++) {
				p.line(-4,25,z+j,0,34,z+j,OAK);
				p.line(4,25,z+j,0,34,z+j,OAK);
				p.box(-1,30,z+j,1,34,z+j,BRONZE);
			}
			p.box(-1,33,0,1,35,z,BRASS);
			for (int i=-3;i<=3;i++) for (int j=-3;j<=3;j++) {
				int d=i*i+j*j;
				if (d<=11) p.put(i,34+j,z+s,d<2 ? LIGHT : d<6 ? INK : BRONZE);
			}
			p.line(-6,25,z,-1,32,z,Blocks.IRON_CHAIN);
			p.put(-6,24,z,Blocks.STONECUTTER);
		}
	}

	// Work in the orthogonal 3:4:5 frame of the lens. A single solid sweep avoids holes at the collars.
	private static void telescope(KingdomLot p) {
		if (!p.near(-13,-6,25,6)) return;
		for (int x=-13;x<=25;x++) for (int z=-6;z<=6;z++) {
			if (!p.near(x,z,x,z)) continue;
			for (int y=-11;y<=21;y++) {
				int along=4*x+3*y, off=4*y-3*x;
				if (along< -70 || along>130) continue;
				int r=along< -49 ? 7 : along< -25 ? 11 : along<38 ? 16 : along<90 ? 20 : 24;
				int d=off*off+25*z*z;
				boolean cuff=along< -64 || Math.abs(along+45)<6 || Math.abs(along+24)<5
						|| Math.abs(along-35)<6 || Math.abs(along-86)<6 || along>=112;
				if (d>(r+(cuff?5:0))*(r+(cuff?5:0))) continue;
				Block metal=cuff ? along>=119 && along<125 ? INK : BRASS : along< -25 ? OAK : BRONZE;
				if (!cuff && (z==0 || Math.abs(off)<3)) metal=OCHRE;
				if (along>=119 && d<410) metal=along<124 ? LIGHT : d<145 ? LENS : Blocks.STAINED_GLASS.blue();
				if (along<=-66 && d<=25) metal=LENS;
				p.put(x,y+34,z,metal);
			}
		}
	}

	private static void armillary(KingdomLot p) {
		if (!p.near(-5,-5,5,5)) return;
		p.box(-3,1,-3,3,1,3,ASH);
		p.box(-2,2,-2,2,2,2,INK);
		p.box(0,3,0,0,10,0,BRONZE);
		for (int i=0;i<80;i++) {
			double angle=i*Math.PI/40;
			int x=(int)Math.round(4*Math.sin(angle)), y=(int)Math.round(4*Math.cos(angle));
			p.put(x,7+y,0,BRASS);
			p.put(0,7+y,x,BRONZE);
			p.put(x,7+x/2,y,IVORY);
		}
		p.put(0,7,0,LIGHT);
	}

	private static void workshop(KingdomLot p) {
		if (!p.near(-6,-6,6,6)) return;
		p.box(-5,0,-5,5,0,5,Blocks.SPRUCE_PLANKS);
		p.box(-5,1,-5,5,7,-5,Blocks.STRIPPED_SPRUCE_WOOD);
		p.box(-4,2,-5,4,5,-5,LENS);
		p.box(-4,1,-4,4,1,-4,Blocks.SPRUCE_PLANKS);
		p.workstation(-3,1,-4,Blocks.GRINDSTONE);
		p.workstation(0,1,-4,Blocks.SMITHING_TABLE);
		p.put(2,1,-4,Blocks.CRAFTING_TABLE);
		p.put(4,2,-4,Blocks.LANTERN);
		for (int s : SIDES) {
			for (int k : new int[]{-5,0,5}) {
				p.box(5*s,1,k,5*s,7,k,OAK);
				p.box(5*s,1,k,5*s,2,k,ASH);
				p.line(5*s,5,k,2*s,8,k,OAK);
				p.line(5*s,7,k,0,12,k,OAK);
			}
			p.box(5*s,7,-6,5*s,7,6,OAK);
			p.put(4*s,1,2,Blocks.BARREL);
			p.put(4*s,1,3,Blocks.BARREL);
			p.put(4*s,2,3,Blocks.LANTERN);
		}
		for (int x=-6;x<=6;x++) {
			int y=13-Math.abs(x);
			p.box(x,y,-6,x,y,6,x%3==0 ? SLATE:BLUE);
			p.box(x,y-1,6,x,y+1,6,OAK);
			if (Math.abs(x)<6) p.stair(x,y+1,5,Blocks.DEEPSLATE_TILE_STAIRS,x<0?Direction.EAST:Direction.WEST);
		}
		p.box(0,9,4,0,12,4,Blocks.IRON_CHAIN);
		p.put(0,8,4,LIGHT);
	}

	// A bench-mounted test lens faces the brass pinhole across the room. The gable
	// repeats the same stepped aperture so the optician can align it from outside.
	private static void optics(KingdomLot p) {
		for(int x=-4;x<=4;x++) {
			int h=12-Math.abs(x);
			p.box(x,7,5,x,h,5,BLUE);
			p.put(x,7,6,OAK);
			for(int y=7;y<=11;y++) {
				int d=x*x+(y-9)*(y-9);
				if(d<=8) p.put(x,y,5,d>=5 ? BRONZE : d==0 ? LIGHT : LENS);
			}
			if(x%3==0) p.corbel(x,6,6,Blocks.DEEPSLATE_BRICK_STAIRS,Direction.NORTH);
			p.stair(x,h+2,6,Blocks.DEEPSLATE_TILE_STAIRS,x<0 ? Direction.EAST : Direction.WEST);
		}
		p.box(-4,1,-1,4,1,-1,Blocks.STRIPPED_SPRUCE_WOOD);
		p.box(-4,2,-1,-4,4,-1,BRONZE);
		p.put(-4,3,-1,LIGHT);
		p.put(-3,3,-1,Blocks.IRON_BARS);
		for(int z=-2;z<=0;z++) for(int y=2;y<=4;y++)
			p.put(1,y,z,y==3 && z==-1 ? LENS : BRONZE);
		p.put(1,1,-2,OAK);
		p.put(1,1,0,OAK);
		p.box(4,2,-2,4,4,0,IVORY);
		p.put(4,3,-1,BRASS);
		p.workstation(-1,1,1,Blocks.LECTERN);
		for(int s:SIDES) {
			p.box(5*s,1,1,5*s,2,4,ASH);
			p.box(5*s,3,1,5*s,5,4,LENS);
			p.box(5*s,6,1,5*s,6,4,OAK);
			p.at(s*5,2,s<0 ? 1 : 3).shutter(0,4,1,Blocks.DARK_OAK_TRAPDOOR);
		}
	}
}
