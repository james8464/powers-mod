package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** The spring disappears into a fan of charcoal below the eastern birch stand.
 * Coordinates, including heights, are relative to the terminal's grass floor. */
public final class CinderBank {
	public static final BlockPos BASE=new BlockPos(-7384,84,-3072);
	public static final BlockPos LANDING=BASE.offset(0,5,115);
	static final int WATER=-4;
	private static final int EDGE=221, BLEND=165;

	private CinderBank() {}

	static boolean woodland(int x,int z) {
		int a=x-BASE.getX(),b=z-BASE.getZ(),r=EDGE+16;
		return Math.abs(a)<r && Math.abs(b)<r && a*a+b*b<r*r;
	}

	static boolean terminal(int x,int z) {
		return Math.abs(x)<=55 && z>=-47 && z<=61;
	}

	static int street(int z) {
		return -Math.clamp((z-62)/5,0,3)+Math.clamp((z-87)/3,0,8);
	}

	private static double ease(double t) {
		t=Math.clamp(t,0.,1.);
		return t*t*(3-2*t);
	}

	// The spring fills a broad scour on the outside of a double bend. East
	// of the ford the stream bed rises, then vanishes between the rock teeth.
	private static double course(int x) {
		return 86+9*Math.sin(x*.061)-6*Math.sin(x*.113)
				+14*ease((-x-44)/22.)-10*ease((x-35)/31.);
	}

	private static double run(int x,int z) {
		double end=Math.max(0,Math.max(-110-x,x-65));
		return Math.hypot(z-course(x),end)-5.3-2.3*Math.sin((x+6)*.065)
				-6*ease((18-Math.abs(x+32))/15.)-1.65*noise(x,z,7);
	}

	// Positive values lie inside the burn. One arm follows the dry channel,
	// another reaches southwest across the bank towards the arriving player.
	static double burn(int x,int z) {
		double cut=77+8*Math.sin(z*.037)+6*Math.sin(z*.097);
		double plume=33-Math.hypot((x-cut)*1.13,Math.max(0,Math.abs(z+6)-67)*1.4);
		double wash=18-Math.hypot(z-course(x),Math.max(0,Math.abs(x-33)-29));
		double spit=7-Math.hypot(x+.71*z-92,Math.max(0,Math.abs(z-111)-20));
		return Math.max(Math.max(wash,plume),spit)+9*noise(x-22,z,16)+2.3*noise(x+4,z,4);
	}

	static int surface(int x,int z) {
		if (terminal(x,z)) return 0;
		if (z>=62 && z<=119 && Math.abs(x)<=4) return street(z);
		double rough=noise(x,z,24), chip=noise(x+11,z-15,8);
		double y=5+11*noise(x-9,z-11,46)+5*rough+1.9*chip;
		// Opposing scarps. A narrow, split crest bounds the charcoal slope;
		// below the west lip the stream has undercut a much gentler spur.
		double rib=x-105-.26*z+rough*9;
		y+=Math.max(0,31-.77*Math.abs(rib)-.37*Math.abs(z+10));
		y+=Math.max(0,26-.84*Math.abs(x+81-.47*z)-.56*Math.abs(z+64));
		y+=Math.max(0,13-.37*Math.abs(x+65)-.61*Math.abs(z-80));
		y+=Math.max(0,22-.54*Math.abs(z+96+.28*x)-.31*Math.abs(x-4));
		y=Math.max(-2,y);
		if (z>48 && z<149 && x>=-162 && x<=102) {
			double d=run(x,z);
			double bed=-3+chip*.83+6*ease(x/66.)-5*ease((-x-9)/18.);
			double shore=d<0?bed+(bed< -4?(-4-bed)*ease((d+4)/4.):0):Math.max(-4,bed)+.42*d;
			if (d<17) y=shore+(y-shore)*ease((d-1)/16.);
		}
		double dx=Math.max(0,Math.abs(x)-55),dz=Math.max(0,Math.abs(z-7)-54);
		y*=ease(Math.hypot(dx,dz)/(14+5*rough+2*chip));
		if (z>=62 && z<134 && Math.abs(x)<17) {
			double influence=(1-ease((Math.abs(x)-4)/13.))*(1-ease((z-119)/15.));
			y+=(street(z)-y)*influence;
		}
		return (int)Math.round(y);
	}

	private static int height(RealmLandscape land,int x,int z) {
		int r=x*x+z*z;
		if (r<=BLEND*BLEND) return surface(x,z);
		int wild=land.height(BASE.getX()+x,BASE.getZ()+z)-BASE.getY();
		if (r>=EDGE*EDGE) return wild;
		double weight=ease((EDGE-Math.sqrt(r))/(EDGE-BLEND));
		return wild+(int)Math.round((surface(x,z)-wild)*weight);
	}

	static boolean paint(RealmLandscape land) {
		if (land.realm!=RealmAtlas.BETWEEN) return false;
		int ox=BASE.getX(),oz=BASE.getZ(),a=land.minX-ox,b=land.minZ-oz;
		if (a>=EDGE || b>=EDGE || a+15<=-EDGE || b+15<=-EDGE) return false;
		int u=Math.clamp(0,a,a+15),v=Math.clamp(0,b,b+15);
		if (u*u+v*v>=EDGE*EDGE) return false;
		var c=new KingdomCanvas(5,a,b,(x,y,z,state)->land.state(ox+x,BASE.getY()+y,oz+z,state));
		int[] heights=new int[18*18];
		for (int i=0;i<heights.length;i++) heights[i]=height(land,a-1+i%18,b-1+i/18);
		boolean wild=false;
		for (int x=a;x<a+16;x++) for (int z=b;z<b+16;z++) {
			if (x*x+z*z>=EDGE*EDGE) {
				wild|=land.naturalColumn(ox+x,oz+z);
				continue;
			}
			int k=19+x-a+18*(z-b);
			int toe=Math.min(Math.min(heights[k-1],heights[k+1]),Math.min(heights[k-18],heights[k+18]));
			column(c,x,z,heights[k],toe);
		}
		if (wild) RealmWilds.plant(land);
		if (c.near(-165,-165,165,165)) CinderWood.paint(c);
		if (c.near(-55,-47,55,15)) CinderBreach.paint(c);
		if (c.near(-55,16,55,61)) CinderYard.paint(c);
		return true;
	}

	private static void column(KingdomCanvas c,int x,int z,int y,int toe) {
		int bottom=1-BASE.getY(),seed=hash(x,z);
		c.put(x,bottom,z,Blocks.BEDROCK);
		c.box(x,bottom+1,z,x,y-4,z,Blocks.STONE);
		c.box(x,y-3,z,x,y-1,z,Blocks.DIRT);
		if (terminal(x,z)) {
			c.put(x,0,z,Blocks.GRASS_BLOCK);
			return;
		}
		if (z>=62 && z<=119 && Math.abs(x)<=4) {
			road(c,x,y,z,seed);
			return;
		}
		double grain=noise(x+21,z,6);
		boolean valley=x*x+z*z<=BLEND*BLEND;
		if (valley && y<WATER) {
			c.box(x,y-2,z,x,y-1,z,Blocks.SANDSTONE);
			c.put(x,y,z,grain<-.39?Blocks.CLAY:grain>.48?Blocks.GRAVEL:Blocks.SAND);
			c.box(x,y+1,z,x,WATER,z,Blocks.WATER);
			if (y<WATER-1 && seed%29==0) c.put(x,y+1,z,Blocks.SEAGRASS);
			return;
		}
		double fire=burn(x,z);
		double d=z>=55 && z<=140 && valley?run(x,z):99;
		if (d<3 && x< -12 && fire<1) {
			c.box(x,y-2,z,x,y-1,z,Blocks.SANDSTONE);
			c.put(x,y,z,grain<-.35?Blocks.CLAY:grain>.55?Blocks.GRAVEL:Blocks.SAND);
			return;
		}
		if (fire>0 || d<0 || y-toe>=3) {
			Block base=fire>8?Blocks.DEEPSLATE:grain<-.4?Blocks.TUFF:Blocks.ANDESITE;
			c.box(x,Math.min(y-2,toe),z,x,y-1,z,base);
			Block skin=grain<-.21?Blocks.GRAVEL:grain>.27?Blocks.TUFF:Blocks.ANDESITE;
			if (fire>5) skin=grain>.48?Blocks.POLISHED_BASALT:grain<-.33?
					Blocks.BLACKSTONE:seed%8==0?Blocks.COAL_BLOCK:Blocks.COBBLED_DEEPSLATE;
			if (fire>11 && Math.abs(noise(x+z,z,6))<.09) skin=Blocks.OBSIDIAN;
			c.put(x,y,z,skin);
			return;
		}
		Block cap=fire> -3?Blocks.COARSE_DIRT:grain<-.61?Blocks.PODZOL:grain>.54?Blocks.MOSS_BLOCK:Blocks.GRASS_BLOCK;
		c.put(x,y,z,cap);
		if (valley && fire< -3 && seed%6==0 && cap!=Blocks.PODZOL) {
			c.put(x,y+1,z,grain>.4?Blocks.FERN:seed%47<3?Blocks.OXEYE_DAISY:Blocks.SHORT_GRASS);
		}
	}

	private static void road(KingdomCanvas c,int x,int y,int z,int seed) {
		boolean ford=z>=77 && z<=89;
		int lane=z<66 || z>106?0:z<83?-1:1;
		int d=Math.abs(x-lane);
		double wear=noise(x+6,z,5);
		c.put(x,y-1,z,Blocks.COBBLESTONE);
		Block cap;
		if (x==0 && z==115) cap=Blocks.LODESTONE;
		else if (z<66 && Math.abs(x)<=2 && wear+.16*(z-62)<.38)
			cap=x==0?Blocks.CUT_RED_SANDSTONE:seed%4==0?Blocks.CRACKED_STONE_BRICKS:Blocks.POLISHED_DIORITE;
		else if (ford) {
			double seam=z-84+x*.53+wear*2;
			cap=Math.abs(seam)<.8?Blocks.BLACKSTONE:Math.abs(seam)<2?Blocks.COBBLED_DEEPSLATE:
					wear<-.4?Blocks.GRAVEL:wear>.35?Blocks.TUFF:Blocks.STONE;
		} else if (d>=3+wear) cap=x>0 && z<112?Blocks.COARSE_DIRT:Blocks.GRASS_BLOCK;
		else cap=wear>.42?Blocks.ANDESITE:seed%5==0?Blocks.COARSE_DIRT:Blocks.PACKED_MUD;
		c.put(x,y,z,cap);
		if (street(z-1)>y) c.stair(x,y+1,z,x<0?Blocks.MOSSY_COBBLESTONE_STAIRS:Blocks.COBBLESTONE_STAIRS,Direction.NORTH);
		else if (street(z+1)>y) c.stair(x,y+1,z,x>1?Blocks.COBBLED_DEEPSLATE_STAIRS:Blocks.STONE_STAIRS,Direction.SOUTH);
	}
}
