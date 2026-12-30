package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;

import static com.powers.realm.worldgen.RealmLandscape.noise;

/** West of the Birch Hollow cut. Heights here are measured from the lower fork. */
public final class Sunrefuge {
	public static final BlockPos FORK=new BlockPos(742,80,-3296);
	public static final BlockPos LANDING=FORK.south(48);
	public static final BlockPos MARKET=FORK.east(44);
	public static final BlockPos COURT=FORK.offset(-48,14,0);
	private static final int X=-418,Z=-232,Y=16;

	private Sunrefuge() {}

	static boolean reserved(int x,int z) {
		int u=x-X,v=z-Z;
		return u>=-109 && u<=85 && v>=-71 && v<=86;
	}

	private static double ease(double t) {
		t=Math.clamp(t,0.,1.);
		return t*t*(3-2*t);
	}

	private static int distance(int x,int z,int left,int right,int back,int front) {
		return Math.max(0,Math.max(Math.max(left-x,x-right),Math.max(back-z,z-front)));
	}

	// The path curves out of the brook gardens. The last flight is straight.
	static int lane(int z) {
		return -(int)Math.round(22*ease((z-50)/33.));
	}

	private static int road(int z) {
		return -Math.clamp(Math.floorDiv(z-52,3),0,10);
	}

	private static int climb(int x) {
		return Math.clamp(Math.floorDiv(-x-8,3),0,4);
	}

	private static double blend(int x,int z) {
		// Leave the birch cut at x=78..107, z>=29 exactly as it was.
		double near=Math.max(0,Math.min(Math.max(x-76,z-27),x-64));
		double far=Math.max(0,Math.min(87-x,Math.max(78-x,29-z)));
		double east=near==0?1:ease(far/(near+far));
		double outer=ease((x+103)/22.)*east*ease((z+65)/22.);
		double shoulder=1-ease((z-48)/34.);
		double approach=(1-ease((Math.abs(x-lane(z))-14)/10.))*(1-ease((z-82)/4.));
		return outer*Math.max(approach,shoulder);
	}

	static int ground(int x,int z) {
		if (x>=-67 && x<=-22 && Math.abs(z)<=22)
			return 14-Math.clamp(x+34,0,10)-Math.clamp(Math.abs(z)-15,0,6);
		if (x>=12 && x<=76 && Math.abs(z)<=27 || x>=-9 && x<=10 && z>=-26 && z<=15) return 0;
		if (Math.abs(z)<=3 && x>=-21 && x<=11) return climb(x);
		int centre=lane(z);
		if (z>=0 && Math.abs(x-centre)<=4) return road(z);
		if (Math.abs(x)<=14 && Math.abs(z-34)<=4) return 0;
		double ripple=4*noise(x,z,14)+1.6*noise(x+7,z,6)+.64*noise(x-19,z,3);
		double ridge=ease((-x+3)/52.)*(15+Math.max(0,13-Math.abs(z+30)*.47));
		double height=3+ridge+ripple+Math.max(0,-z-29)*.62;
		double hill=ease(distance(x,z,-67,-22,-22,22)/14.);
		double cheek=14-Math.clamp(x+34,0,10)-Math.clamp(Math.abs(z)-15,0,6);
		height=cheek+hill*(height-cheek);
		double yard=ease(distance(x,z,12,76,-27,27)/12.);
		double tower=ease(distance(x,z,-9,10,-26,15)/11.);
		height*=Math.min(yard,tower);
		if (x>=-21 && x<=11) {
			double step=ease((Math.abs(z)-3)/9.);
			height=climb(x)+(height-climb(x))*step;
		}
		if (z>=0) {
			double bend=ease((Math.abs(x-centre)-4)/14.);
			height=road(z)+(height-road(z))*bend;
		}
		height*=ease(distance(x,z,-14,14,30,38)/8.);
		return (int)Math.round(height);
	}

	private static boolean lot(int x,int z) {
		return x>=-67 && x<=-22 && Math.abs(z)<=22
				|| x>=12 && x<=76 && Math.abs(z)<=27
				|| x>=-9 && x<=10 && z>=-26 && z<=15;
	}

	static boolean terrain(KingdomCanvas c,int x,int z,int wild,int seed) {
		int u=x-X,v=z-Z;
		if (u< -102 || u>86 || v< -64 || v>85) return false;
		double weight=blend(u,v);
		if (weight<=0) return false;
		int y=height(u,v,wild,weight);
		KingdomLandscape.hillside(c,2,x,z,y,seed,false);
		int span=Math.abs(u-lane(v));
		boolean north=v>=0 && span<=3;
		boolean fork=u>=-21 && u<12 && Math.abs(v)<=2;
		if (north || fork) {
			c.put(x,y-1,z,Blocks.COBBLESTONE);
			c.put(x,y,z,paver(u,v,north?span:Math.abs(v),seed));
			if (north && v>=55 && road(v)<road(v-1))
				c.stair(x,y+1,z,Blocks.ANDESITE_STAIRS,Direction.NORTH);
			if (fork && climb(u)<climb(u-1))
				c.stair(x,y+1,z,Blocks.ANDESITE_STAIRS,Direction.WEST);
			return true;
		}
		if (weight<1 && u>64 && v>=-45 && v<=48 && y>Y+2) {
			chalk(c,x,z,u,v,y,seed);
			return true;
		}
		if (weight<.12) return true;
		boolean plot=lot(u,v);
		double worn=noise(x-7,z,5);
		int drop=0;
		if (!plot && weight==1) {
			drop=y-Y-Math.min(Math.min(ground(u-1,v),ground(u+1,v)),Math.min(ground(u,v+1),ground(u,v-1)));
		}
		if (drop>=3) {
			c.box(x,y-drop,z,x,y,z,worn<-.22?Blocks.TUFF:worn>.33?Blocks.COBBLESTONE:Blocks.ANDESITE);
			c.put(x,y,z,Blocks.MOSS_BLOCK);
			return true;
		}
		c.put(x,y-1,z,Blocks.DIRT);
		c.put(x,y,z,plot?Blocks.GRASS_BLOCK:worn<-.48?Blocks.PODZOL:worn>.51?Blocks.MOSS_BLOCK:Blocks.GRASS_BLOCK);
		if (plot || span<=5 && v>=0 || v>=26 && v<=41 && Math.abs(u)<=18) return true;
		if (seed%5==0 && worn>-.48)
			c.put(x,y+1,z,worn>.25?Blocks.FERN:seed%7==0?Blocks.OXEYE_DAISY:seed%7==2?Blocks.DANDELION:Blocks.SHORT_GRASS);
		return true;
	}

	// Recess the chalk in broad pockets rather than cutting a straight
	// retaining wall behind the market. The old ridge is untouched at the lip.
	private static int height(int x,int z,int wild,double weight) {
		double y=wild+(Y+ground(x,z)-wild)*weight;
		if (x>64 && weight<1) {
			double wrinkle=noise(x,z,7)*5+noise(x-31,z,3)*2;
			y+=weight*(1-weight)*4*wrinkle;
		}
		return (int)Math.round(y);
	}

	private static int shoulder(int x,int z) {
		double t=blend(x,z);
		if (t==1) return Y+ground(x,z);
		int raw=(int)Math.round(KingdomLandscape.ridgeHeight(1160,-3064,false,x+X,z+Z));
		return height(x,z,raw,t);
	}

	private static void chalk(KingdomCanvas c,int x,int z,int u,int v,int y,int seed) {
		int foot=shoulder(u-1,v);
		if (v>=28) foot=Math.min(foot,shoulder(u,v-1));
		double band=noise(u+5,v-17,8)*5+v*.14;
		for (int h=Math.min(foot,y-2);h<=y;h++) {
			double bed=h-band;
			Block stone=bed<21?Blocks.ANDESITE:bed<28?Blocks.STONE:
					bed<31?Blocks.DIORITE:bed<42?Blocks.CALCITE:bed<45?Blocks.STONE:Blocks.DIORITE;
			if (stone==Blocks.CALCITE && noise(v,h,4)>.23) stone=Blocks.DIORITE;
			c.put(x,h,z,stone);
		}
		if (y-foot<=2 || seed%9==0) {
			c.put(x,y,z,Blocks.MOSS_BLOCK);
			if (seed%3==0) c.put(x,y+1,z,seed%5==0?Blocks.FLOWERING_AZALEA_LEAVES:Blocks.FERN);
		}
	}

	private static Block paver(int x,int z,int side,int seed) {
		double scuff=noise(x+3,z-7,4)+.27*noise(x,z,2);
		if (side==3) return scuff>.36?Blocks.COBBLESTONE:scuff<-.32?Blocks.MOSSY_COBBLESTONE:Blocks.POLISHED_ANDESITE;
		if (side==2 && seed%7<2) return Blocks.COBBLESTONE;
		return scuff<-.43?Blocks.GRAVEL:scuff<-.11?Blocks.ANDESITE:scuff<.31?Blocks.STONE:
				scuff<.6?Blocks.STONE_BRICKS:Blocks.DIORITE;
	}

	static void paint(KingdomCanvas city) {
		if (!city.near(X-86,Z-50,X+80,Z+148)) return;
		var c=new KingdomCanvas(2,city.minX-X,city.minZ-Z,(x,y,z,s)->city.state(x+X,y+Y,z+Z,s));
		if (c.near(-25,82,-19,148)) brook(c);
		if (c.near(-86,-50,80,81)) SunrefugeOaks.paint(c);
		if (c.near(-18,24,18,43)) SunrefugeGate.paint(c);
		if (c.near(-2,46,2,50)) {
			c.put(0,0,48,Blocks.LODESTONE);
			for (int s:new int[]{-1,1}) {
				c.put(s,0,48,Blocks.SMOOTH_SANDSTONE);
				c.put(0,0,48+s,Blocks.SMOOTH_SANDSTONE);
				c.put(2*s,0,48,Blocks.CUT_COPPER.waxed().unaffected());
			}
		}
		if (c.near(-67,-22,-22,22)) SunrefugeCourt.paint(new KingdomCanvas(2,-c.minZ-15,c.minX+48,
				(x,y,z,s)->c.state(z-48,y+14,-x,s.rotate(Rotation.COUNTERCLOCKWISE_90))));
		if (c.near(12,-27,76,27)) SunrefugeMarket.paint(new KingdomCanvas(2,c.minX-44,c.minZ,
				(x,y,z,s)->c.state(x+44,y,z,s)));
		if (c.near(-17,-26,10,22)) SunrefugeWatch.paint(c);
	}

	// Reuse the unbuilt five blocks between the two closes. Leave the old
	// footbridge and the rainwater channel at x=-16 untouched.
	private static void brook(KingdomCanvas c) {
		for (int z=Math.max(83,c.minZ);z<=Math.min(148,c.minZ+15);z++) {
			for (int d=-2;d<=2;d++) {
				int x=d-22;
				c.box(x,-13,z,x,-11,z,Blocks.COBBLESTONE);
				c.put(x,-10,z,paver(x,z,Math.abs(d),RealmLandscape.hash(x,z)));
				c.box(x,-9,z,x,-6,z,Blocks.AIR);
			}
		}
	}
}
