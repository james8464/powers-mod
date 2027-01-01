package com.powers.realm.worldgen;

import com.powers.StillMirrorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** A walled city on the old river terrace. The grain road runs straight to the council. */
public final class UnionCity {
	public static final BlockPos CENTRE=new BlockPos(-2304,84,2112);
	public static final BlockPos LANDING=CENTRE.south(221);
	static final int EDGE=436;

	private UnionCity() {}

	public static double weight(double x,double z) {
		double dx=x-CENTRE.getX(),dz=z-CENTRE.getZ();
		if (Math.abs(dx)>=EDGE || Math.abs(dz)>=EDGE) return 0;
		return ease((EDGE-Math.hypot(dx,dz))/82);
	}

	static boolean paint(RealmLandscape land) {
		if (land.realm!=RealmAtlas.BETWEEN) return false;
		int a=land.minX-CENTRE.getX(),b=land.minZ-CENTRE.getZ();
		if (a>=EDGE || b>=EDGE || a+15<=-EDGE || b+15<=-EDGE) return false;
		var c=new KingdomCanvas(1,a,b,(x,y,z,s)->land.state(CENTRE.getX()+x,CENTRE.getY()+y,CENTRE.getZ()+z,s));
		for (int x=a;x<a+16;x++) for (int z=b;z<b+16;z++) {
			double r=Math.hypot(x,z);
			if (r>=EDGE) StillSea.column(land,CENTRE.getX()+x,CENTRE.getZ()+z,72);
			else column(c,x,z,r);
		}
		UnionWoods.paint(c);
		UnionRoad.paint(c);
		UnionForegate.paint(c);
		UnionKeep.paint(c);
		UnionTreasury.paint(c);
		UnionWard.paint(c);
		UnionFair.paint(c);
		UnionCommons.paint(c);
		UnionGardens.paint(c);
		UnionSluice.paint(c);
		UnionCamp.paint(c);
		UnionWall.paint(c);
		UnionBunker.paint(c);
		return true;
	}

	static double ease(double t) {
		t=Math.clamp(t,0,1);
		return t*t*(3-2*t);
	}

	static int height(int x,int z,double r) {
		if (r<169 || Math.abs(x)<=11 && z>0 && z<=235 || x>=70 && x<=90 && z>=176 && z<=196) return 0;
		double wet=ease((EDGE-r)/74);
		double grit=noise(x,z,12), roll=noise(x-43,z,46), ridge=noise(x,z+37,127);
		double rise=92+ridge*46+roll*23+grit*6+noise(x,z,6)*2;
		double west=ease((Math.abs(x)-98)/107.0);
		double hill=ease((157-z)/112.0);
		double bowl=ease((r-169)/105);
		double pass=Math.max(west,hill);
		double fields=(.8+roll)*7+grit*2;
		double terraces=bowl*(pass*rise+(1-pass)*fields);
		if (z>168) {
			terraces*=Math.max(ease((z-235)/66.0),ease((Math.abs(x)-11)/52.0));
			terraces*=ease(Math.max(Math.abs(x-80)-10,Math.abs(z-186)-10)/20.0);
		}
		if (terraces>17) terraces+=ease((terraces-17)/43)*UnionRidge.relief(x,z);
		return (int)Math.round(wet*(20+terraces)-20);
	}

	private static void column(KingdomCanvas c,int x,int z,double r) {
		int seed=hash(x,z);
		c.put(x,-116,z,Blocks.BEDROCK);
		if (UnionFields.plant(c,x,z,seed)) return;
		int y=height(x,z,r);
		if (y<=-20) {
			c.put(x,-115,z,Blocks.CONCRETE.white());
			c.state(x,-20,z,StillMirrorBlock.surface());
			return;
		}
		c.box(x,-28,z,x,y-4,z,Blocks.STONE);
		c.box(x,y-3,z,x,y-1,z,Blocks.DIRT);
		if (r<169) {
			c.put(x,0,z,Blocks.GRASS_BLOCK);
			return;
		}
		double strata=y+5*noise(x,z,13)+14*noise(x,z,38);
		if (strata>27) {
			UnionRidge.stone(c,x,y,z,strata);
			return;
		}
		if (y< -14) {
			c.put(x,y,z,y< -17?Blocks.SMOOTH_SANDSTONE:Blocks.SANDSTONE);
			return;
		}
		int u=Math.abs(x);
		c.put(x,y,z,Blocks.GRASS_BLOCK);
		if (seed%7==0 && !(z<235 && u<13) && Math.hypot(x-80,z-186)>17)
			c.put(x,y+1,z,switch(seed%31) {
				case 0 -> Blocks.POPPY;
				case 3 -> Blocks.CORNFLOWER;
				case 7 -> Blocks.OXEYE_DAISY;
				default -> Blocks.SHORT_GRASS;
			});
	}
}
