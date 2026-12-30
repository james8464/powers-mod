package com.powers.realm.worldgen;

import com.powers.StillMirrorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import static com.powers.realm.worldgen.RealmLandscape.FLOOR;
import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** A little hanging valley in a folded island, west of the Still Sea.
 * The landing is the block beneath the player. SHEEP is a feet position. */
public final class PinkGlen {
	private static final int X=-1900,Z=920,RIM=220;
	public static final BlockPos FLOWER=new BlockPos(43,FLOOR,928);
	public static final BlockPos LANDING=new BlockPos(X,78,Z+32);
	public static final BlockPos SHEEP=new BlockPos(X,79,Z);
	public static final BlockPos EWE=SHEEP.offset(-3,0,3);
	public static final BlockPos LAMB=SHEEP.offset(4,0,-3);
	public static final BlockPos FOX=new BlockPos(X+24,86,Z+12);
	public static final BlockPos KIT=FOX.east(4);
	private static final int[] STREAM={-30,-29,-27,-23,-21,-20,-16,-15,-17,-20,-19,
			-16,-13,-12,-13,-16,-19,-20,-19,-20,-23,-24};
	private PinkGlen() {}

	// A single cherry flower lies flush with the mirror on the walk to Indigo's lesson.
	static boolean inlay(RealmLandscape l,int x,int z) {
		var tile=petal(x,z);
		if (tile==null) return false;
		l.put(x,FLOOR,z,tile);
		return true;
	}

	public static Block petal(int x,int z) {
		int a=Math.abs(x-FLOWER.getX()),b=Math.abs(z-FLOWER.getZ());
		if (a>2 || b>2 || a+b>3) return null;
		return a+b==0 ? Blocks.PURPUR_PILLAR : a+b==1 ? Blocks.PEARLESCENT_FROGLIGHT
				: a*b==0 ? Blocks.CHERRY_PLANKS : a==b ? Blocks.PURPUR_BLOCK : Blocks.CONCRETE.pink();
	}

	private static double ease(double v) {
		double t=Math.clamp(v,0,1);
		return t*t*(3-2*t);
	}

	public static double weight(double x,double z) {
		double a=x-X-.5,b=z-Z-.5;
		if (Math.abs(a)>=RIM || Math.abs(b)>=RIM) return 0;
		return ease((RIM-Math.sqrt(a*a+b*b))/44);
	}

	static boolean paint(RealmLandscape land) {
		int a=land.minX-X,b=land.minZ-Z;
		if (land.realm!=RealmAtlas.BETWEEN || a>RIM || b>RIM || a+15< -RIM || b+15< -RIM) return false;
		int dx=Math.clamp(0,a,a+15),dz=Math.clamp(0,b,b+15);
		if (dx*dx+dz*dz>RIM*RIM) return false;
		var c=new KingdomCanvas(6,a,b,(x,y,z,state)->land.state(X+x,FLOOR+y,Z+z,state));
		for (int x=a;x<a+16;x++) for (int z=b;z<b+16;z++) {
			column(land,c,x,z);
		}
		if (c.near(-2,30,2,34)) {
			c.put(0,14,32,Blocks.LODESTONE);
			for (int s : new int[]{-1,1}) {
				c.put(s,14,32,Blocks.MOSSY_STONE_BRICKS);
				c.put(0,14,32+s,Blocks.MOSSY_STONE_BRICKS);
				c.put(s,14,32+s,Blocks.PURPUR_BLOCK);
				c.put(s,14,32-s,Blocks.PURPUR_BLOCK);
			}
		}
		if (dx*dx+dz*dz<=150*150) GlenCopse.paint(c);
		if (c.near(-39,-38,-23,-22)) spring(c);
		if (c.near(-15,-52,15,-28)) RoseGate.paint(c);
		GlenOutcrops.paint(c);
		return true;
	}

	private static void mirror(RealmLandscape l,int x,int z) {
		// Pick complete two-block beds in the transition to the still sea.
		int u=x&~1,v=z&~1;
		double t=ease((Math.hypot(u,v)-176)/41);
		if (t==1 || hash(u,v+39)<t*Integer.MAX_VALUE) {
			StillSea.column(l,X+x,Z+z,48);
			return;
		}
		l.put(X+x,-32,Z+z,Blocks.BEDROCK);
		l.put(X+x,-31,Z+z,Blocks.CONCRETE.lightBlue());
		l.state(X+x,FLOOR,Z+z,StillMirrorBlock.surface());
	}

	private static double hill(double x,double z) {
		double n=Math.max(0,1-x*x-z*z);
		return n*n;
	}

	// At sixty-eight the glen meets a continuous scarp. Even in the two
	// low saddles, no break in the rock is small enough for a sheep to
	// wander out. Further ridges have separate crests and bedding angles.
	private static double contour(int x,int z) {
		double rim=Math.hypot(x*1.08,z+3)+noise(x+83,z-156,19)*8+noise(x,z,7)*3;
		if (x>=-59 && x<=-21 && z<=-31 && z>=-59) {
			double toe=-31-z-(x+34)*(x+34)/74.+noise(x+12,z,8)*2.5;
			double depth=Math.min(Math.min(-x-21,x+59),Math.min(z+59,toe));
			rim=Math.max(rim,68+depth*1.8);
		}
		return rim;
	}

	private static int cliff(int x,int z,double r) {
		double fault=noise(x+290,z,9);
		double west=23*hill((x+61)/41.,(z+41)/55.)+8*hill((x+73)/29.,(z-28)/36.)
				+16*hill((x+36)/22.,(z+44)/21.);
		double north=37*hill((x-7)/59.,(z+82)/34.)+19*hill((x+27)/27.,(z+75)/30.);
		double east=24*hill((x-65)/34.,(z+12)/50.)+12*hill((x-55)/33.,(z-51)/39.);
		double south=11*hill((x+19)/58.,(z-72)/26.);
		double cap=28+Math.max(Math.max(west,east),Math.max(north,south))+4*fault+3*noise(x,z-91,29);
		double height=cap-4*Math.clamp(1-(r-68)/5,0,1);
		// Low ledges of turf break up the high wall, with the next
		// fault a few steps back from the lip of the last.
		if (r<71 && cap>39) height-=8;
		if (r<77+fault*3 && cap>51) height-=9;
		double shore=164-Math.hypot(x,z)+noise(x+35,z,33)*10+noise(x,z+193,11)*5;
		if (shore<=0) return 0;
		return Math.max(1,(int)Math.round(Math.max(27,height)*ease(shore/66)));
	}

	// Signed distance to the stream. The spring and the lee pool widen
	// independently, while the shallow runs in between remain fordable.
	private static double brook(int x,int z) {
		if (x>=-6 || x<=-43 || z< -39 || z>44) return 99;
		double s=Math.clamp((z+30)/3.,0,STREAM.length-1);
		int i=Math.min(STREAM.length-2,(int)s);
		double u=STREAM[i]+(s-i)*(STREAM[i+1]-STREAM[i]);
		double bed=Math.abs(x-u)-1.75+Math.max(0,Math.max(-30-z,z-33));
		double pool=Math.hypot((x+23)*1.06,(z-30)*.88)-8;
		double eye=Math.hypot(x+29,z+27)-4.8;
		return Math.min(Math.min(bed,pool),eye)+noise(x-125,z,4)*.9;
	}

	private static int route(int z) {
		return z<=-26 ? 19 : z<=-23 ? 18 : z<=-19 ? 17 : z<=-16 ? 16 : z<=-12 ? 15 : 14;
	}

	private static int meadow(int x,int z,double r,double stream) {
		if (stream<0) return 12;
		if (stream<1.3) return 13;
		if (x>=-5 && x<=15 && Math.abs(z)<=5) return 14;
		if (Math.abs(x)<=3 && z>=-28 && z<=35) return route(z);
		double hump=5*hill((x-27)/21.,(z-16)/26.)+4*hill((x+21)/22.,(z-52)/20.);
		double shoulder=6*ease((r-33)/33);
		double base=14+(hump+shoulder+noise(x+731,z,16)*2.6+noise(x,z,5)*.8)*ease((stream-1.3)/9);
		// The arch stands on a tongue of grassy rock. Round its shoulders
		// into the hill, keeping the forecourt and the sheep's view clear.
		double offset=Math.max(Math.abs(x)-15,Math.abs(z+40)-12);
		double plate=ease((offset+1)/9);
		if (offset<=0) return 19;
		double side=ease((Math.abs(x)-3)/8.);
		if (z>=-28 && z<=35) base=route(z)+(base-route(z))*side;
		return (int)Math.round(Math.clamp(19+(base-19)*plate,14,22));
	}

	/** Local block at the top of the soil, excluding water and vegetation. */
	static int surface(int x,int z) {
		if (x*x+z*z>184*184) return 0;
		double r=contour(x,z);
		return r>=68 ? cliff(x,z,r) : meadow(x,z,r,brook(x,z));
	}

	private static void column(RealmLandscape l,KingdomCanvas c,int x,int z) {
		int y=surface(x,z);
		if (y<=0) {
			mirror(l,x,z);
			return;
		}
		int seed=hash(x-316,z+409);
		c.put(x,-96,z,Blocks.BEDROCK);
		c.box(x,-95,z,x,Math.min(13,y-4),z,Blocks.STONE);
		if (y>17) strata(c,x,z,y,seed);
		c.box(x,y-2,z,x,y-1,z,Blocks.DIRT);
		c.put(x,y-3,z,y>24 ? Blocks.STONE : Blocks.DIRT);
		if (y<=3) {
			c.put(x,y,z,seed%7==0 ? Blocks.CLAY : Blocks.GRAVEL);
			return;
		}
		double stream=brook(x,z);
		if (y==12 && stream<0) {
			c.put(x,12,z,seed%3==0 ? Blocks.CLAY : seed%4==0 ? Blocks.DIRT : Blocks.GRAVEL);
			c.put(x,13,z,seed%9==0 ? Blocks.SEAGRASS : Blocks.WATER);
			return;
		}
		if (y==13 && stream<1.3) {
			c.put(x,y,z,seed%3==0 ? Blocks.CLAY : seed%2==0 ? Blocks.MOSS_BLOCK : Blocks.GRAVEL);
			return;
		}
		if (Math.abs(x-26)<=3 && Math.abs(z-12)<=1 || Math.abs(x)<=15 && Math.abs(z+40)<=12 || Math.abs(x)<=3 && Math.abs(z-32)<=3
				|| x>=-4 && x<=16 && Math.abs(z)<=4) {
			c.put(x,y,z,Blocks.GRASS_BLOCK);
			return;
		}
		if (path(c,x,y,z,seed)) return;
		c.put(x,y,z,Blocks.GRASS_BLOCK);
		if (Math.abs(x)<=3 && z>=-28 && z<=35) return;
		if (x>=-39 && x<=-23 && z>=-38 && z<=-22) return;
		flowers(c,x,y,z,seed);
	}

	private static void strata(KingdomCanvas c,int x,int z,int top,int h) {
		if (top<=24) {
			c.box(x,14,z,x,top-4,z,Blocks.STONE);
			return;
		}
		// Thick pale beds tilt against thin, broken bands of tuff. The
		// erosion line is continuous across the two faces of every spur.
		int fold=(int)Math.round(noise(x,z+555,9)*4+noise(x,z+691,3)*1.6+x*.13);
		for (int y=14;y<=top-4;y++) {
			int course=Math.floorMod(y+fold,21);
			Block b=switch (course) {
				case 0,1 -> Blocks.TUFF;
				case 2 -> h%5==0 ? Blocks.MOSSY_COBBLESTONE : Blocks.TUFF;
				case 8,9,10 -> Blocks.ANDESITE;
				case 11 -> x<0 ? Blocks.STONE : Blocks.DIORITE;
				case 17,18 -> z< -40 && x>13 && course==17 ? Blocks.DIORITE : Blocks.ANDESITE;
				default -> Blocks.STONE;
			};
			c.put(x,y,z,b);
		}
	}

	private static boolean path(KingdomCanvas c,int x,int y,int z,int h) {
		if (z< -27 || z>34 || x< -6 || x>8) return false;
		if (Math.abs(x)<=2 && route(z)>route(z+1)) {
			c.put(x,y-1,z,Blocks.STONE);
			c.stair(x,y,z,h%3==0 ? Blocks.MOSSY_COBBLESTONE_STAIRS : h%5==0 ? Blocks.ANDESITE_STAIRS : Blocks.COBBLESTONE_STAIRS,Direction.NORTH);
			return true;
		}
		int centre=z< -10 ? 0 : z<0 ? -2 : z<9 ? 1 : z<15 ? 2 : z<22 ? 4 : z<26 ? 3 : 1;
		int dx=Math.abs(x-centre);
		if (dx>=3 || dx==2 && h%4!=0 || dx==1 && h%6==0) return false;
		c.put(x,y,z,h%5==0 ? Blocks.ROOTED_DIRT : h%7==1 ? Blocks.COARSE_DIRT : Blocks.DIRT_PATH);
		return true;
	}

	private static void flowers(KingdomCanvas c,int x,int y,int z,int h) {
		double bank=hill((x-9)/12.,(z-7)/5.)+hill((x+7)/5.,(z+2)/9.)+hill((x-16)/9.,(z+7)/4.);
		double patch=noise(x-113,z+21,6);
		if (bank>.1 && h%5<3) {
			if (bank>.36 && h%7<2) peony(c,x,y,z);
			else c.put(x,y+1,z,h%4==0 ? Blocks.OXEYE_DAISY : Blocks.PINK_TULIP);
		} else if (h%71==0 && patch>.25) c.put(x,y+1,z,Blocks.AZURE_BLUET);
		else if (h%89==0 && patch<-.25) c.put(x,y+1,z,Blocks.DANDELION);
		else if (h%100<23+patch*30) c.put(x,y+1,z,y>=26 && h%3==1 ? Blocks.FERN : Blocks.SHORT_GRASS);
	}

	private static void peony(KingdomCanvas c,int x,int y,int z) {
		c.put(x,y+1,z,Blocks.PEONY);
		c.state(x,y+2,z,Blocks.PEONY.defaultBlockState().setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.UPPER));
	}

	private static void spring(KingdomCanvas c) {
		// Two thin seams show where the stream has cut through the wall.
		c.box(-28,23,-31,-27,23,-31,Blocks.COAL_ORE);
		c.put(-27,24,-31,Blocks.COAL_ORE);
		c.box(-37,25,-33,-35,25,-33,Blocks.COAL_ORE);
		c.put(-36,24,-33,Blocks.COAL_ORE);
		c.box(-38,20,-33,-34,21,-32,Blocks.DIRT);
		c.box(-38,22,-33,-34,22,-32,Blocks.GRASS_BLOCK);
		c.box(-38,21,-31,-36,21,-31,Blocks.MOSS_BLOCK);
		c.put(-37,23,-32,Blocks.FERN);
		c.put(-36,22,-31,Blocks.MOSS_CARPET);
		c.box(-36,19,-32,-34,19,-32,Blocks.COBBLESTONE);
		c.box(-34,13,-32,-32,17,-30,Blocks.STONE);
		c.box(-33,13,-31,-32,18,-28,Blocks.TUFF);
		c.box(-34,14,-31,-33,16,-29,Blocks.MOSSY_COBBLESTONE);
		c.box(-27,13,-31,-26,16,-29,Blocks.STONE);
		c.box(-26,13,-30,-24,14,-28,Blocks.ANDESITE);
		c.put(-26,15,-29,Blocks.MOSS_BLOCK);
		c.put(-32,19,-29,Blocks.AZALEA_LEAVES);
		c.put(-33,19,-29,Blocks.FLOWERING_AZALEA_LEAVES);
		c.box(-31,19,-33,-29,20,-31,Blocks.AIR);
		c.box(-30,21,-32,-29,21,-31,Blocks.AIR);
		c.box(-31,18,-33,-29,18,-32,Blocks.ANDESITE);
		c.box(-31,19,-34,-29,20,-34,Blocks.DEEPSLATE);
		c.box(-28,18,-31,-28,21,-30,Blocks.STONE);
		c.box(-29,18,-31,-29,18,-29,Blocks.MOSSY_COBBLESTONE);
		c.box(-31,18,-31,-31,18,-29,Blocks.ANDESITE);
		c.box(-32,21,-31,-31,21,-30,Blocks.MOSS_BLOCK);
		c.box(-32,22,-31,-28,22,-30,Blocks.ANDESITE);
		c.put(-31,21,-31,Blocks.MOSSY_COBBLESTONE);
		c.put(-29,23,-30,Blocks.MOSS_CARPET);
		c.put(-30,18,-31,Blocks.STONE);
		c.put(-30,18,-29,Blocks.MOSS_BLOCK);
		c.put(-30,18,-30,Blocks.WATER);
		var p=new KingdomLot(c,0,0,0);
		for (int y=14;y<=17;y++) p.fallingWater(-30,y,-30);
		c.put(-30,13,-30,Blocks.WATER);
	}
}
