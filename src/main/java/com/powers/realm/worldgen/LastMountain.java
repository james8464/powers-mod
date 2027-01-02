package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** Two arêtes close around a hanging valley. The temple sits inside the
 * headwall, with the old processional stair exposed by the retreating ice. */
public final class LastMountain {
	public static final BlockPos CENTRE=new BlockPos(-9208,84,-3064);
	public static final BlockPos LANDING=CENTRE.offset(0,-12,104);
	private static final int EDGE=246;
	private static final int[] STEPS={55,58,61,65,70,74,77,80,86,89,94,98};

	private LastMountain() {}

	static boolean woodland(int x,int z) {
		int dx=x-CENTRE.getX(),dz=z-CENTRE.getZ(),r=EDGE+16;
		return Math.abs(dx)<r && Math.abs(dz)<r && dx*dx+dz*dz<r*r;
	}

	static boolean paint(RealmLandscape land) {
		if (land.realm!=RealmAtlas.BETWEEN) return false;
		int ox=CENTRE.getX(),oz=CENTRE.getZ(),a=land.minX-ox,b=land.minZ-oz;
		if (a>=EDGE || a+15<=-EDGE || b>=EDGE || b+15<=-EDGE) return false;
		int u=Math.clamp(0,a,a+15),v=Math.clamp(0,b,b+15);
		if (u*u+v*v>=EDGE*EDGE) return false;
		var c=new KingdomCanvas(2,a,b,(x,y,z,s)->land.state(ox+x,CENTRE.getY()+y,oz+z,s));
		boolean wild=false;
		for (int x=a;x<a+16;x++) for (int z=b;z<b+16;z++) {
			double r=Math.hypot(x,z);
			if (r>=EDGE) wild|=land.naturalColumn(ox+x,oz+z);
			else column(c,x,z,r,land);
		}
		if (wild) RealmWilds.plant(land);
		LastTemple.paint(c);
		HeroEngine.paint(c);
		TempleMouth.paint(c);
		LastOverhang.pillars(c);
		LastScar.paint(c);
		return true;
	}

	private static double ease(double t) {
		t=Math.clamp(t,0.,1.);
		return t*t*(3-2*t);
	}

	private static double summit(double x,double z,double slope) {
		return slope*Math.sqrt(x*x+z*z);
	}

	private static double ridge(int x,int z) {
		double i=x+9*noise(x,z,39)+2*noise(x,z,8);
		double j=z+11*noise(z,x,43)+3*noise(z,x,11);
		double west=Math.max(131-summit(i+53,j+31,.94),104-summit((i+75)*1.4,j-61,.88));
		double east=Math.max(119-summit(i-79,j+7,.91),82-summit((i-58)*1.4,j-89,1.14));
		double spur=79-summit(i-4,j-12,.69);
		return Math.max(Math.max(west,east),spur);
	}

	static int approach(int x,int z) {
		int y=0;
		for (int step:STEPS) if (z>=step) y--;
		if (Math.abs(x)<=3) return y;
		double side=ease((Math.abs(x)-3)/17.);
		double drift=3*noise(x,z,16)+1.3*noise(z,x,5);
		double off=Math.abs(x+side*(6*Math.sin(z*.09)+drift));
		double slope=off*(.37+Math.max(0,off-16)*.042)+drift
				+2.7*noise(x,z,8)+1.1*noise(z,x,3)+Math.max(0,off-9)*.29*noise(x+31,z,14);
		return y+(int)Math.round(side*slope*ease((z-51)/9.));
	}

	private static void column(KingdomCanvas c,int x,int z,double r,RealmLandscape land) {
		int seed=hash(x,z),a=Math.abs(x);
		double grain=noise(x,z,5),crags=11*noise(x,z,22)+4*grain+noise(z,x,3);
		double peak=Math.max(-14+crags*.43,ridge(x,z)+crags);
		double blend=ease((r-158)/88.);
		if (blend>0) peak+=blend*(land.height(x+CENTRE.getX(),z+CENTRE.getZ())-84-peak);
		// The rock shelf covering the nave feathers into the spurs, even at the buried corners.
		double shelf=ease((66-a)/31.)*ease((z+66)/31.)*ease((101-z)/32.);
		peak+=shelf*Math.max(0,51+crags*.5-peak);
		int top=(int)Math.round(peak);
		int h=top;
		if (z>=48 && z<=154 && a<66) {
			double opening=ease((66-a)/30.)*ease((154-z)/39.);
			int path=approach(x,z);
			if (a<=3 && z<=110) h=path;
			else h-=(int)Math.round(opening*Math.max(0,top-path));
		}
		c.put(x,-83,z,Blocks.BEDROCK);
		int base=Math.min(h-5,Math.max(-21,h-30));
		c.box(x,-82,z,x,base,z,Blocks.STONE);
		strata(c,x,z,base+1,h-1,grain);
		boolean track=a<=3 && z>=48 && z<=107;
		if (track) stair(c,x,h,z,seed,grain);
		else if (!LastOverhang.drift(c,x,h,z,grain)) finish(c,x,h,z,seed,grain);
		if (h<top && z<=82) {
			double brow=69+6*noise(x,z,14)+grain*2+Math.min(a,19)*.32;
			int roof=(int)Math.round(27-Math.max(0,a-10)*.88+grain*3+Math.max(0,z-brow+6)*1.25);
			if (z<=brow && top>roof+2) {
				// A thin, chipped lip grades back into the massif. Leave deeper ice
				// behind the ridge line instead of shearing the mountain off at the brow.
				double lip=ease((brow-z)/21.);
				int cap=(int)Math.round(roof+2+Math.max(0,top-roof-2)*lip);
				top=Math.max(h+1,Math.min(top,cap));
				int low=Math.max(h+1,roof);
				strata(c,x,z,low,top-1,grain);
				finish(c,x,top,z,seed,grain);
				if (a<=27 && z>=49) LastOverhang.cliff(c,x,z,h,low,top,brow-z,grain,seed);
				else if (low>h+4 && (a>11 || z+3>brow)) TempleMouth.lichen(c,x,low,z,seed,low-h-3);
			}
		}
	}

	// Beds follow the same shallow tilt on both sides of the valley.
	private static void strata(KingdomCanvas c,int x,int z,int y,int top,double grain) {
		int shift=(int)Math.floor(x*.16-z*.08+grain*1.5+noise(x,z,30)*4);
		while (y<=top) {
			int band=Math.floorMod(y+shift,23);
			int end=band<3?3:band<9?9:band<13?13:23;
			Block rock=band<3?Blocks.TUFF:band<9?Blocks.STONE:band<13?Blocks.ANDESITE:Blocks.STONE;
			c.box(x,y,z,x,Math.min(top,y+end-band-1),z,rock);
			y+=end-band;
		}
	}

	private static void stair(KingdomCanvas c,int x,int h,int z,int seed,double grain) {
		double lane=Math.sin(z*.18)*.95+grain*.65;
		if (z>=55 && z<=98 && h<approach(x,z-1) && Math.abs(x-lane)<2.05) {
			c.stair(x,h+1,z,seed%7==0?Blocks.MOSSY_STONE_BRICK_STAIRS:Blocks.STONE_BRICK_STAIRS,Direction.NORTH);
			c.put(x,h,z,Blocks.STONE_BRICKS);
			return;
		}
		boolean worn=z<54 || z<100 && Math.abs(x-lane)<=1.2+grain;
		if (worn) c.put(x,h,z,z>57 && grain<-.12?Blocks.GRAVEL:seed%5==0?Blocks.CRACKED_STONE_BRICKS:
				z>76 && seed%3!=0?Blocks.DIRT_PATH:Blocks.STONE_BRICKS);
		else {
			c.box(x,h-2,z,x,h-1,z,Blocks.DIRT);
			c.put(x,h,z,Blocks.GRASS_BLOCK);
		}
	}

	private static void finish(KingdomCanvas c,int x,int h,int z,int seed,double grain) {
		double frost=h+9*noise(z,x,24)+5*grain;
		if (frost>45) {
			c.box(x,h-(frost>62?3:1),z,x,h,z,Blocks.SNOW_BLOCK);
		} else if (frost>23 || h>1 && grain<-.25 || z<75 && grain<-.49) {
			c.put(x,h,z,grain<-.52?Blocks.ANDESITE:Blocks.STONE);
		} else {
			c.box(x,h-2,z,x,h-1,z,Blocks.DIRT);
			c.put(x,h,z,Blocks.GRASS_BLOCK);
			if (seed%4!=0) return;
			double patch=noise(x-17,z,8);
			c.put(x,h+1,z,patch>.49?Blocks.POPPY:patch<-.52?Blocks.DANDELION:grain>.48?Blocks.FERN:Blocks.SHORT_GRASS);
		}
	}
}
