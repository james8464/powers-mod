package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** Fluted heartwood, broad swamp knees and the lock set into the south scar. */
final class MireTrunk {
	private static final Block BARK=Blocks.DARK_OAK_WOOD, RIDGE=Blocks.SPRUCE_WOOD, CUT=Blocks.STRIPPED_DARK_OAK_WOOD;
	private static final Block RUST=Blocks.MANGROVE_WOOD, IRON=Blocks.DEEPSLATE_TILES, STONE=Blocks.TUFF_BRICKS;
	private static final Block BRONZE=Blocks.CUT_COPPER.waxed().exposed(), VERDIGRIS=Blocks.CUT_COPPER.waxed().weathered();
	private static final Block GRILLE=Blocks.COPPER_GRATE.waxed().oxidized();
	private static final int[] VAULT={88,87,86,85,83,81,79};
	// Each run follows a separate bank. Two outer knees split off their parents above the mud.
	// Knots are x, z, ridge elevation and half-width.
	private static final int[][] ROOTS={
			{-10,18,101,6, -13,28,84,6, -23,36,80,4, -20,46,75,3, -24,59,69,1},
			{-20,35,79,3, -32,39,74,2, -38,48,69,1},
			{-18,11,96,6, -29,12,85,7, -39,22,76,5, -49,21,78,3, -61,29,69,1},
			{-20,-4,111,6, -26,-8,89,7, -42,-6,77,5, -52,-12,73,3, -62,-11,70,1},
			{-15,-15,91,5, -21,-28,84,7, -34,-38,75,4, -42,-36,70,1},
			{-4,-20,105,6, -9,-33,82,5, -6,-43,79,4, -12,-50,73,3, -10,-61,69,1},
			{10,-18,92,6, 11,-33,80,6, 22,-41,76,3, 28,-55,69,1},
			{17,-11,106,6, 28,-18,89,6, 39,-18,80,5, 47,-29,78,4, 59,-36,69,1},
			{20,3,98,6, 33,4,84,7, 44,-3,79,5, 53,4,74,3, 62,2,70,1},
			{15,15,94,6, 30,21,83,7, 35,33,76,4, 49,43,69,1},
			{33,26,78,4, 44,25,76,3, 51,28,69,1},
			{9,19,109,5, 12,30,88,5, 19,41,77,4, 14,51,74,3, 16,64,69,1}
	};

	private MireTrunk() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-65,-65,65,65)) return;
		for (int x=c.minX;x<c.minX+16;x++) for (int z=c.minZ;z<c.minZ+16;z++) {
			int rr=x*x+z*z;
			if (rr<=289 || rr>65*65) continue;
			if (rr<=27*27) shell(c,x,z,Math.sqrt(rr));
			if (rr>=20*20 && (z<14 || Math.abs(x)>6)) root(c,x,z);
		}
		if (!c.near(-29,-29,29,33)) return;
		shelves(c,-17,87,16,5);
		shelves(c,13,99,17,4);
		shelves(c,-8,115,19,3);
		shelves(c,21,91,-10,5);
		shelves(c,-19,101,-12,6);
		shelves(c,3,80,-22,5);
		if (c.near(-11,17,11,33)) door(c);
	}

	private static void shell(KingdomCanvas c,int x,int z,double radius) {
		double angle=Math.atan2(z,x);
		double lobe=1.4*Math.sin(7*angle)+.85*Math.cos(13*angle);
		for (int y=71;y<=123;y++) {
			double t=(124-y)/53.;
			double grain=Math.cos(24*angle+.11*y+Math.sin(.21*y+4*angle));
			double edge=21+2*t+Math.min(1,5*t)*(lobe+.8*grain);
			if (radius>edge || z>=14 && Math.abs(x)<VAULT.length && y<VAULT[Math.abs(x)]) continue;
			Block wood=grain>.48 ? RIDGE : grain<-.78 && lobe<0 ? RUST : BARK;
			c.put(x,y,z,radius<18.6 ? CUT : wood);
		}
	}

	// Sample the high envelope once so the shallower forks cannot overwrite a taller parent.
	private static void root(KingdomCanvas c,int x,int z) {
		double top=68, flank=0;
		for (int[] run:ROOTS) for (int i=4;i<run.length;i+=4) {
			int dx=run[i]-run[i-4], dz=run[i+1]-run[i-3];
			int a=x-run[i-4], b=z-run[i-3];
			if (Math.abs(2*a-dx)>Math.abs(dx)+14 || Math.abs(2*b-dz)>Math.abs(dz)+14) continue;
			double t=Math.clamp((double)(a*dx+b*dz)/(dx*dx+dz*dz),0,1);
			double w=run[i-1]+t*(run[i+3]-run[i-1]);
			double d=((a-t*dx)*(a-t*dx)+(b-t*dz)*(b-t*dz))/(w*w);
			if (d>=1) continue;
			double h=run[i-2]+t*(run[i+2]-run[i-2]);
			double crest=68+(h-68)*(1-d);
			if (crest>top) {
				top=crest;
				flank=d;
			}
		}
		if (top<69) return;
		double moss=noise(x,z,6);
		int y=(int)Math.round(top+.9*noise(x,z,3));
		Block bark=flank<.11 ? RIDGE : flank>.71 ? RUST : BARK;
		c.box(x,68,z,x,y,z,bark);
		if (y<86 && moss>-.12) {
			c.put(x,y,z,Blocks.MOSS_BLOCK);
			int seed=hash(x,z);
			if (y>70 && seed%13==0) c.put(x,y+1,z,Blocks.FERN);
			else if (moss>.27) c.put(x,y+1,z,Blocks.MANGROVE_LEAVES);
		}
	}

	private static void shelves(KingdomCanvas c,int x,int y,int z,int size) {
		for (int i=0;i<3;i++) {
			int r=size-i;
			double scale=19/Math.hypot(x,z);
			c.line((int)Math.round(x*scale),y,(int)Math.round(z*scale),x,y,z,Blocks.BROWN_MUSHROOM_BLOCK);
			for (int a=-r;a<=r;a++) for (int b=-r;b<=r;b++) {
				int d=a*a+b*b;
				if (d>r*r || (x+a)*(x+a)+(z+b)*(z+b)<20*20) continue;
				c.put(x+a,y,z+b,d>(r-1)*(r-1) ? Blocks.MUSHROOM_STEM : Blocks.BROWN_MUSHROOM_BLOCK);
				if (d<(r-1)*(r-1)) c.put(x+a,y-1,z+b,d<3 ? Blocks.SHROOMLIGHT : Blocks.MUSHROOM_STEM);
			}
			x+=Integer.signum(z)*2;
			z-=Integer.signum(x)*2;
			y+=3;
		}
	}

	private static void door(KingdomCanvas c) {
		for (int z=17;z<=31;z++) for (int x=-5;x<=5;x++) {
			int a=Math.abs(x);
			Block tile=a>3 ? STONE : a==3 ? IRON : a==0 || z==19 || z==27 ? BRONZE : Blocks.RED_NETHER_BRICKS;
			if (z==23 && a<=2) tile=a==1 ? VERDIGRIS : IRON;
			if (x*x+z*z>289 && (z<=27 || z+a<=31+hash(x,z)%2)) c.put(x,71,z,tile);
		}
		for (int x=-6;x<=6;x++) {
			int h=VAULT[Math.abs(x)];
			c.box(x,h,18,x,h+4,27,IRON);
			c.box(x,h,19,x,h,27,CUT);
			for (int z:new int[]{19,23,27}) c.box(x,h,z,x,h+1,z,BRONZE);
			c.box(x,h+2,28,x,h+4,28,STONE);
			c.put(x,h+3,29,VERDIGRIS);
			c.put(x,h+4,29,Blocks.DEEPSLATE_TILE_SLAB);
		}
		for (int s:new int[]{-1,1}) {
			c.box(7*s,70,18,9*s,81,28,IRON);
			c.box(6*s,71,18,6*s,78,27,CUT);
			for (int z:new int[]{19,23,27}) {
				c.box(6*s,72,z,6*s,78,z,STONE);
				c.put(6*s,78,z,BRONZE);
				c.put(6*s,75,z,Blocks.OCHRE_FROGLIGHT);
				c.put(5*s,75,z,GRILLE);
			}
			c.box(6*s,69,28,9*s,74,31,STONE);
			c.box(7*s,75,29,8*s,83,30,Blocks.POLISHED_DEEPSLATE);
			c.box(6*s,82,28,9*s,82,31,VERDIGRIS);
			c.box(7*s,83,29,8*s,84,30,Blocks.CHISELED_TUFF_BRICKS);
			c.box(7*s,81,32,7*s,82,32,BRONZE);
			c.box(7*s,78,32,7*s,80,32,Blocks.IRON_CHAIN);
			c.state(7*s,77,32,Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING,true));
		}
		// A broken key hanging from a bronze eye.
		for (int x=-4;x<=4;x++) for (int y=89;y<=97;y++) {
			int d=Math.abs(x)+Math.abs(y-93);
			if (d>4) continue;
			c.box(x,y,19,x,y,28,IRON);
			c.put(x,y,29,d==4 ? VERDIGRIS : d==3 ? BRONZE : Blocks.OCHRE_FROGLIGHT);
			if (d<3) c.put(x,y,30,x==0 ? IRON : GRILLE);
		}
		c.box(0,86,29,0,89,29,BRONZE);
		c.put(1,86,29,BRONZE);
	}
}
