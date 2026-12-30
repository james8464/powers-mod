package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.noise;

/** The east gate road crosses a saddle at +322. A lane climbs its
 * north bank to a bee yard, the inspection house and a sail loft. */
public final class HoneyHill {
	private static final int X=322, D=62;
	private static final int[] RISE={10,13,19,20,29,31,38,40};
	private static final Block BRONZE=Blocks.CHISELED_COPPER.waxed().exposed();
	private static final BlockPos BASE=new BlockPos(ColourKingdom.ORANGE.x()+X,84,ColourKingdom.ORANGE.z()-D);

	private HoneyHill() {}

	public static BlockPos switchAt(int tier) {
		return BASE.offset(7,2+9*java.util.Objects.checkIndex(tier,3),4);
	}

	static boolean reserved(int x,int z) {
		return x>=277 && x<=374 && z<=-6 && z>=-113;
	}

	static int bend(int d) {
		if (d<=14 || d>=36) return 0;
		if (d<21) return Math.min(d-14,3);
		if (d<28) return 24-d;
		return Math.max(-3,d-36);
	}

	private static int lane(int d) {
		int h=12;
		for (int step:RISE) if (d>=step) h++;
		return h;
	}

	private static int terrace(int u) {
		return u< -17?18:u== -17?19:u<15?20:u==15?21:22;
	}

	private static double ease(double t) {
		t=Math.clamp(t,0,1);
		return t*t*(3-2*t);
	}

	private static double hill(double a,double b) {
		double w=Math.max(0,1-a*a-b*b);
		return w*w;
	}

	private static int grade(int u,int d,int wild) {
		int path=lane(d),side=Math.abs(u-bend(d));
		if (d<=42 && side<=3) return path;
		double grit=noise(u,d,5),wash=noise(u+83,d-114,13);
		// Roll through the wall of the pass rather than flattening the
		// hollow. The rough upper bank rises again behind the chimneys.
		double right=6*hill((u-23)/16.,(d-29)/12.);
		double left=5*hill((u+23)/19.,(d-24)/13.);
		double slope=path+ease((side-2)/7.)*(left+right+3*wash+1.6*grit);
		double knoll=10*hill((u+19)/29.,(d-87)/14.)+5*hill((u-18)/18.,(d-85)/13.);
		double yard=terrace(u)+knoll+ease((d-74)/11.)*(2*grit+4*wash);
		double ordinary=slope+(yard-slope)*ease((d-31)/10.);
		double lip=Math.min(Math.min((u+46)/10.,(53-u)/15.),Math.min((d-5)/11.,(114-d)/22.));
		double tie=d<=42?1-ease((side-2)/7.):0;
		return (int)Math.round(wild+(ordinary-wild)*Math.max(ease(lip),tie));
	}

	static boolean terrain(KingdomCanvas c,int x,int z,int wild,int seed) {
		if (c.index!=1 || !reserved(x,z)) return false;
		int u=x-X,d=-z;
		int h=grade(u,d,wild);
		KingdomLandscape.hillside(c,1,x,z,h,seed,false);
		int a=Math.abs(u-bend(d));
		boolean lane=d<=42 && a<=1;
		boolean cross=d>=41 && d<=45 && u>=-28 && u<=29;
		boolean approach=d>=45 && (d<=52 && Math.abs(u+22)<=1 || d<=53 && Math.abs(u-25)<=1
				|| d<=53 && Math.abs(Math.abs(u)-8)<=1);
		// Three doorsteps share the same narrow pale-stone band.
		if (lane || cross || approach) {
			boolean up=lane && h>lane(d-1);
			boolean east=cross && h>terrace(u-1);
			boolean rim=cross && (d==41 || d==45) && !approach && !lane;
			Block paving=rim?Blocks.CUT_SANDSTONE:seed%11==0?Blocks.ANDESITE:
					seed%7==0?Blocks.GRAVEL:cross?Blocks.PACKED_MUD:Blocks.COARSE_DIRT;
			c.put(x,h,z,up || east ? Blocks.SANDSTONE : paving);
			if (up || east) c.stair(x,h,z,Blocks.SMOOTH_SANDSTONE_STAIRS,up?Direction.NORTH:Direction.EAST);
			return true;
		}
		if (h>33 && (u< -37 || u>37 || d>94)) return true;
		double grass=noise(x,z,4)+.44*noise(u+24,d,13);
		boolean border=d<41 && a==2;
		boolean yard=d>46 && d<75 && (Math.abs(u)<=13 || u>=15 && u<=35 || u<=-15 && u>=-35);
		c.put(x,h,z,border && grass<-.12?Blocks.COARSE_DIRT:
				grass<-.45 && h<27?Blocks.MOSS_BLOCK:Blocks.GRASS_BLOCK);
		if (yard || d==46 || d==40 && sideStep(u)) return true;
		if (seed%7<=1 && !border) {
			Block plant=grass<-.12?Blocks.FERN:grass>.28 && seed%3!=0?Blocks.OXEYE_DAISY:
					seed%9==1?Blocks.DANDELION:Blocks.SHORT_GRASS;
			c.put(x,h+1,z,plant);
		} else if (border && seed%4==2) c.put(x,h+1,z,Blocks.SHORT_GRASS);
		return true;
	}

	private static boolean sideStep(int u) {
		return Math.abs(u+17)<3 || Math.abs(u-15)<3;
	}

	static void paint(KingdomCanvas c) {
		if (c.index!=1 || !c.near(277,-113,374,-6)) return;
		if (c.near(309,-75,335,-50)) HoneyPrison.paint(plot(c,X,D,20));
		if (c.near(285,-70,309,-49)) HoneyHomes.cottage(plot(c,X-25,59,18));
		if (c.near(335,-75,359,-50)) HoneyHomes.loft(plot(c,X+25,62,22));
		if (c.near(285,-91,360,-12)) grounds(plot(c,X,D,20));
	}

	private static KingdomLot plot(KingdomCanvas c,int x,int d,int h) {
		return new KingdomLot(new KingdomCanvas(1,c.minX-x,c.minZ+d,
				(a,y,b,state)->c.state(x+a,h+y,b-d,state)),0,0,0);
	}

	private static void grounds(KingdomLot p) {
		// Broken curbs on the downhill side give way to the two cuts
		// through the terrace. The deep grass only starts below the lip.
		for (int u=-30;u<=31;u++) {
			if (Math.abs(u)<=3 || sideStep(u)) continue;
			int y=terrace(u)-20;
			p.put(u,y,22,Math.abs(u)<8?Blocks.CUT_SANDSTONE:Blocks.TUFF_BRICKS);
			if (u==6 || u== -8 || u== -22 || u==25) {
				p.box(u,y+1,22,u,y+2,22,Blocks.CUT_RED_SANDSTONE);
				p.put(u,y+2,22,BRONZE);
				p.put(u,y+3,22,Blocks.LANTERN);
			} else if (u!=11 && u!= -24) p.put(u,y+1,22,Blocks.SMOOTH_SANDSTONE_SLAB);
			else p.put(u,y+1,22,Blocks.AIR);
		}
		for (int i=0;i<2;i++) {
			int x=i==0? -17:15;
			for (int z=8;z<=16;z++) {
				int y=terrace(x)-20;
				p.box(x,y-1,z,x,y+1,z,Blocks.CUT_SANDSTONE);
				p.put(x,y+2,z,Blocks.SMOOTH_SANDSTONE_SLAB);
				if (z==16 || z==10) {
					p.put(x,y+2,z,Blocks.CHISELED_SANDSTONE);
					p.put(x,y+3,z,Blocks.LANTERN);
				}
				p.put(x+1,y+1,z,Blocks.SMOOTH_SANDSTONE);
			}
		}
		oldTree(p,-29,34,1);
		oldTree(p,19,34,-1);
		oldTree(p,-8,-20,1);
		oldTree(p,31,-20,-1);
		// A pair of shallow washouts either side of the stair.
		for (int d:new int[]{12,20,28,36}) {
			int s=d==12 || d==36?1:-1;
			int x=bend(d)+s*3,z=D-d,y=grade(x,d,0)-20;
			p.box(x,y,z,x,y+1,z,Blocks.MOSSY_COBBLESTONE);
			p.put(x,y+2,z,d==20 || d==36?Blocks.LANTERN:Blocks.ANDESITE_SLAB);
		}
		beeYard(p.at(-3,0,0));
		forecourt(p);
	}

	private static void beeYard(KingdomLot p) {
		// Hand-tied hive stand on the warm side of the stone cottage.
		p.box(-31,-2,14,-28,-2,14,Blocks.STRIPPED_OAK_WOOD);
		p.box(-30,-1,14,-29,-1,14,Blocks.OAK_SLAB);
		p.workstation(-31,-1,14,Blocks.BEEHIVE);
		p.put(-28,-1,14,Blocks.HONEYCOMB_BLOCK);
		p.box(-32,-1,14,-32,1,14,Blocks.OAK_FENCE);
		p.box(-27,-1,14,-27,1,14,Blocks.OAK_FENCE);
		for (int x=-32;x<=-27;x++) {
			p.put(x,2,14,Blocks.ACACIA_SLAB);
			p.stair(x,1,15,Blocks.ACACIA_STAIRS,Direction.NORTH);
		}
		for (int i=0;i<5;i++) {
			p.put(-31+i,-1,16,i==2?Blocks.DANDELION:Blocks.OXEYE_DAISY);
			if (i%2==0) p.put(-33+i,-1,13,Blocks.OXEYE_DAISY);
		}
		p.put(-32,-1,15,Blocks.GRASS_BLOCK);
		p.put(-32,0,15,Blocks.OXEYE_DAISY);
	}

	private static void forecourt(KingdomLot p) {
		// Flush ironstone trays between the two entrances. The three
		// marks in the paving match the three inspection galleries.
		for (int z=11;z<=16;z++) {
			int span=z==16?2:z==15?3:4;
			p.box(-span,0,z,span,0,z,Blocks.SMOOTH_STONE);
			p.put(-span,0,z,Blocks.TUFF_BRICKS);
			p.put(span,0,z,Blocks.TUFF_BRICKS);
		}
		p.box(-3,0,13,3,0,13,Blocks.POLISHED_BLACKSTONE);
		for (int x=-2;x<=2;x+=2) {
			p.put(x,0,13,BRONZE);
			p.put(x,0,12,Blocks.CUT_COPPER.waxed().weathered());
		}
		for (int s:CrownLandmarks.SIDES) {
			p.box(5*s,1,12,5*s,1,15,Blocks.TUFF_BRICK_SLAB);
			p.box(6*s,1,12,6*s,1,14,Blocks.AZALEA_LEAVES);
			p.put(6*s,2,12,Blocks.FLOWERING_AZALEA_LEAVES);
			p.put(6*s,1,15,Blocks.OXEYE_DAISY);
			p.put(4*s,1,16,Blocks.SHORT_GRASS);
			p.put(10*s,1,14,Blocks.DANDELION);
			p.put(11*s,1,14,Blocks.OXEYE_DAISY);
			p.put(11*s,1,15,Blocks.OXEYE_DAISY);
			p.put(12*s,1,13,Blocks.SHORT_GRASS);
			p.put(13*s,1,11,Blocks.AZALEA_LEAVES);
			p.box(13*s,1,8,13*s,1,10,Blocks.OAK_LEAVES);
			p.put(13*s,2,10,Blocks.AZALEA_LEAVES);
		}
		p.box(19,3,11,21,3,11,Blocks.OAK_LEAVES);
		p.put(21,4,11,Blocks.FLOWERING_AZALEA_LEAVES);
		p.put(19,3,12,Blocks.AZALEA_LEAVES);
		p.put(19,3,13,Blocks.OXEYE_DAISY);
		p.put(20,3,13,Blocks.SHORT_GRASS);
		p.put(21,3,14,Blocks.OXEYE_DAISY);
		p.put(22,3,13,Blocks.DANDELION);
		p.box(29,3,12,32,3,12,Blocks.STRIPPED_OAK_WOOD);
		p.box(29,4,12,32,4,12,Blocks.ACACIA_SLAB);
		p.put(28,3,12,Blocks.MOSSY_COBBLESTONE);
		p.put(28,4,12,Blocks.LANTERN);
		p.put(33,3,13,Blocks.OXEYE_DAISY);
		p.put(31,3,15,Blocks.OXEYE_DAISY);
		p.put(-29,-1,13,Blocks.OXEYE_DAISY);
		p.put(-28,-1,14,Blocks.OXEYE_DAISY);
		p.put(-27,-1,14,Blocks.DANDELION);
		p.put(-26,-1,13,Blocks.OXEYE_DAISY);
		p.put(-25,-1,15,Blocks.SHORT_GRASS);
	}

	private static void oldTree(KingdomLot p,int u,int z,int lean) {
		if (!p.near(u-6,z-5,u+6,z+5)) return;
		int h=grade(u,D-z,0)-20;
		p.box(u,h+1,z,u,h+4,z,Blocks.OAK_WOOD);
		p.box(u+lean,h+4,z,u+lean,h+7,z,Blocks.OAK_WOOD);
		p.box(u,h+3,z,u-2*lean,h+3,z,Blocks.OAK_WOOD);
		p.box(u-2*lean,h+4,z,u-2*lean,h+5,z,Blocks.OAK_WOOD);
		p.box(u+lean,h+6,z,u+3*lean,h+6,z,Blocks.OAK_WOOD);
		p.box(u,h+5,z,u,h+5,z-2,Blocks.OAK_WOOD);
		for (int i=0;i<3;i++) {
			int x=u+(i==0? -2:i==1?1:3)*lean,y=h+(i==0?6:i==1?8:7),v=z-(i==1?2:0);
			for (int a=-3;a<=3;a++) for (int b=-3;b<=3;b++) {
				int r=a*a+b*b;
				if (r>9 || r>5 && (a+2*b+i)%3==0) continue;
				int t=y+(r<=5?1:0);
				p.put(x+a,t,v+b,Blocks.OAK_LEAVES);
				if (r<=7) p.put(x+a,t-1,v+b,i==0?Blocks.AZALEA_LEAVES:Blocks.OAK_LEAVES);
				if (r<2) p.put(x+a,t+1,v+b,Blocks.OAK_LEAVES);
			}
		}
	}
}
