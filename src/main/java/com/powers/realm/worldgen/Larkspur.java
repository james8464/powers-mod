package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** Sunspire's west meadows and the climb to Larkspur. u west, d north. */
final class Larkspur {
	private Larkspur() {}

	private record Lot(int u,int d,int y,int facing) {
		int edge(int a,int b) { return Math.max(Math.abs(u-a)-8,Math.abs(d-b)-9); }
		boolean drive(int a,int b) {
			return Math.abs(d-b)<=1 && (a-214)*facing>=0 && (u-a)*facing>=9;
		}
	}
	private static final Lot[] LOTS={
			new Lot(233,333,17,1), new Lot(195,349,20,-1),
			new Lot(234,373,24,1), new Lot(194,390,29,-1)
	};

	static boolean reserved(int x,int z) {
		return x<=0 && x>=-315 && z<=-275 && z>=-532 && (x<=-149 || z>=-368);
	}

	private static double ease(double t) {
		t=Math.clamp(t,0.,1.);
		return t*t*(3-2*t);
	}

	private static int ramp(int n,int run,int rise) {
		return (Math.clamp(n,0,run)*rise+run/2)/run;
	}

	// Two shallow bends in the open meadow, then a long view up the street.
	static int meadow(int u) {
		return 291+ramp(u-17,32,9)-ramp(u-53,38,6)+ramp(u-97,40,11)-ramp(u-150,41,5);
	}

	// In half blocks. Leave a full landing at the turn, across each driveway and at the gate.
	private static int level(int u,int d) {
		if (u<=8 && d==289) return 5; // The southern edge meets a lower course of the old road.
		if (u<202 || d<=300) return 6+ramp(u-13,43,8)+ramp(u-65,53,4)+ramp(u-129,68,8);
		return 26+ramp(d-305,24,8)+ramp(d-336,9,6)+ramp(d-353,16,8)
				+ramp(d-376,11,10)+ramp(d-393,12,10);
	}

	private static int verge(int u,int d) {
		int meadow=Math.min(Math.abs(d-meadow(u)),Math.abs(d-meadow(u-1)));
		return Math.min(Math.max(meadow,u-214),Math.max(Math.abs(u-214),Math.max(300-d,d-408)));
	}

	private static int keep(int u,int d) { return Math.max(Math.abs(u-214),Math.abs(d-449))-40; }

	private static double weight(int u,int d,int verge) {
		double south=ease((d-276)/14.);
		double west=ease((306-u)/40.);
		double field=ease((361-d)/26.)*ease((u-5)/22.);
		double village=ease((u-149)/25.)*ease((531-d)/39.);
		return Math.max(Math.min(1-ease((verge-2)/11.),ease((u-5)/9.)),south*west*Math.max(field,village));
	}

	private static int ground(int u,int d,int verge) {
		double roll=noise(u,d,19),pocket=noise(u+11,d,7);
		double ridge=4+.045*u+3.1*roll+1.4*pocket+3*noise(u,d,42);
		double high=13+21*ease((d-294+7*roll)/128.)+3.7*roll+1.1*pocket;
		double y=ridge+(high-ridge)*ease((u-139)/43.);
		y+=(34-y)*(1-ease(keep(u,d)/13.));
		for (Lot lot:LOTS) {
			int edge=lot.edge(u,d);
			if (edge<=0) return lot.y;
			if (edge<7) y+=(lot.y-y)*(1-ease(edge/7.));
		}
		// A low bank, cut back into each front garden for a level path to its door.
		if (verge<10) {
			double shoulder=level(u,d)*.5+(d>=314 && u>=207 && u<=221 ? .85 : .28);
			y+=(shoulder-y)*(1-ease((verge-3)/7.));
		}
		return (int)Math.round(y);
	}

	static boolean terrain(KingdomCanvas c,int x,int z,int wild,int seed) {
		int u=-x,d=-z;
		if (u<6 || u>=306 || d<=276 || d>=531 || u<=149 && d>=361) return false;
		int verge=verge(u,d);
		int road=verge<=2 && d<=408 ? level(u,d) : -1;
		boolean bare=keep(u,d)<=0;
		for (Lot lot:LOTS) {
			if (lot.drive(u,d)) road=lot.y*2;
			if (lot.edge(u,d)<=0) bare=true;
		}
		if (road>=0) {
			int y=road/2;
			KingdomLandscape.hillside(c,2,x,z,y,seed,false);
			double wear=noise(u,d,5)+noise(x,z,13)*.46+(verge==2 ? .27 : 0);
			boolean moss=wear>.42;
			c.put(x,y,z,moss ? Blocks.MOSSY_COBBLESTONE : wear<-.58 ? Blocks.ANDESITE : Blocks.COBBLESTONE);
			if (road%2==1) c.put(x,y+1,z,moss ? Blocks.MOSSY_COBBLESTONE_SLAB : Blocks.COBBLESTONE_SLAB);
			return true;
		}
		double w=weight(u,d,verge);
		if (w<=0) return false;
		int y=keep(u,d)<=0 ? 34 : (int)Math.round(wild+w*(ground(u,d,verge)-wild));
		if (!bare && LarkspurBluff.terrain(c,x,z,y,seed)) return true;
		if (!bare && LarkspurRefuge.terrain(c,x,z,y,seed)) return true;
		KingdomLandscape.hillside(c,2,x,z,y,seed,false);
		if (!bare && y>=29 && w<.93) return true;
		c.put(x,y-1,z,Blocks.DIRT);
		c.put(x,y,z,Blocks.GRASS_BLOCK);
		if (bare) return true;
		if (d>=317 && d<=404 && Math.abs(u-214)==3) {
			// Expose masonry under the turf. Break the hedges around the side paths.
			c.put(x,y-1,z,seed%4==0 ? Blocks.MOSSY_COBBLESTONE : Blocks.COBBLESTONE);
			if (seed%3!=1) c.put(x,y+1,z,Blocks.CORNFLOWER);
		} else if (seed%3==0) {
			double patch=noise(u+57,d,5);
			if (patch>.55) c.put(x,y+1,z,seed%5==1 ? Blocks.OXEYE_DAISY : Blocks.CORNFLOWER);
			else if (patch<-.61) c.put(x,y+1,z,seed%4==2 ? Blocks.POPPY : Blocks.DANDELION);
			else if (seed%4==1 && d<315 && verge>3) {
				c.put(x,y+1,z,Blocks.TALL_GRASS);
				c.state(x,y+2,z,Blocks.TALL_GRASS.defaultBlockState().setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.UPPER));
			} else c.put(x,y+1,z,Blocks.SHORT_GRASS);
		}
		return true;
	}

	static void paint(KingdomCanvas c) {
		LarkspurBluff.paint(c);
		LarkspurRefuge.paint(c);
		if (!c.near(-272,-408,-16,-282)) return;
		for (int[] oak:ORCHARD) {
			int u=oak[0],d=oak[1];
			if (c.near(-u-6,-d-6,-u+6,-d+6)) oak(c,u,d,oak[2]);
		}
		if (!c.near(-242,-408,-186,-312)) return;
		for (int[] hedge:HEDGES) {
			int u=214+hedge[0];
			for (int d=hedge[1];d<=hedge[2];d++) {
				int y=ground(u,d,verge(u,d));
				c.put(-u,y+1,-d,Blocks.OAK_LEAVES);
				if (d>hedge[1] && d<hedge[2] && noise(u,d,4)>.46)
					c.put(-u,y+2,-d,Blocks.FLOWERING_AZALEA_LEAVES);
			}
		}
		for (int d:LIGHTS) lamp(c,Math.abs(d),Integer.signum(d));
		for (int i=0;i<LOTS.length;i++) {
			Lot lot=LOTS[i];
			int x=-lot.u,z=-lot.d,f=lot.facing;
			if (!c.near(x-8,z-9,x+8,z+9)) continue;
			int a=f>0 ? z-c.minZ-15 : c.minZ-z;
			int b=f>0 ? c.minX-x : x-c.minX-15;
			var turn=f>0 ? Rotation.COUNTERCLOCKWISE_90 : Rotation.CLOCKWISE_90;
			YellowHouses.paint(new KingdomCanvas(c.index,a,b,
					(i1,h,k,s)->c.state(x+f*k,lot.y+h,z-f*i1,s.rotate(turn))),i);
		}
	}

	// Short runs of clipped box. The crooks of the lampposts reach over the flowers.
	private static final int[][] HEDGES={
			{4,316,324},{-5,325,338},{5,337,344},{-4,354,359},{4,358,368},
			{-5,371,381},{4,379,383},{5,389,395},{-4,396,401}
	};
	private static final int[] LIGHTS={315,-323,330,-345,356,-365,376,-387,398,-404};

	private static void lamp(KingdomCanvas c,int d,int s) {
		int u=214+4*s,x=-u,z=-d,y=ground(u,d,4);
		c.put(x,y+1,z,Blocks.MOSSY_COBBLESTONE);
		c.box(x,y+2,z,x,y+4,z,Blocks.DARK_OAK_FENCE);
		var fence=Blocks.DARK_OAK_FENCE.defaultBlockState();
		var inward=s>0 ? BlockStateProperties.EAST : BlockStateProperties.WEST;
		var outward=s>0 ? BlockStateProperties.WEST : BlockStateProperties.EAST;
		c.state(x,y+5,z,fence.setValue(inward,true));
		c.state(x+s,y+5,z,fence.setValue(inward,true).setValue(outward,true));
		c.state(x+2*s,y+5,z,fence.setValue(outward,true));
		c.state(x+2*s,y+4,z,Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING,true));
	}

	// Keep a clear view uphill from the bend. The little orchard leans into the hollow.
	private static final int[][] ORCHARD={
			{27,315,9},{33,309,8},{54,290,10},{61,292,8},{79,312,8},{103,307,9},
			{105,316,11},{123,292,9},{146,319,11},{159,313,8},{167,321,9},
			{176,295,10},{192,290,8},{199,313,10},{223,312,11},{233,309,8},
			{245,317,9},{250,328,11},{255,337,9},{236,352,9},{226,350,11},
			{179,325,10},{174,353,8},{178,365,10},{190,370,9},{201,369,8},
			{249,383,12},{241,396,10},{225,398,8},{262,398,11},{265,390,8}
	};

	private static void oak(KingdomCanvas c,int u,int d,int height) {
		int x=-u,z=-d,y=ground(u,d,verge(u,d)),top=y+height;
		int lean=hash(x,z)%2==0 ? 1 : -1;
		crown(c,x+3*lean,top-2,z+1,3);
		crown(c,x-2*lean,top-1,z-2,3);
		crown(c,x,top,z,4);
		c.line(x,top-5,z,x+3*lean,top-2,z+1,Blocks.OAK_WOOD);
		c.line(x,top-4,z,x-2*lean,top-1,z-2,Blocks.OAK_WOOD);
		c.put(x,y,z,Blocks.ROOTED_DIRT);
		c.box(x,y+1,z,x,top,z,Blocks.OAK_LOG);
	}

	private static void crown(KingdomCanvas c,int x,int y,int z,int r) {
		for (int a=-r;a<=r;a++) for (int b=-r;b<=r;b++) {
			int seed=hash(x+a,z+b);
			double depth=r*r-a*a-b*b+seed%5-2;
			if (depth<=0) continue;
			int h=(int)(Math.sqrt(depth)*.72);
			c.box(x+a,y-h,z+b,x+a,y+h,z+b,Blocks.OAK_LEAVES);
		}
	}
}
