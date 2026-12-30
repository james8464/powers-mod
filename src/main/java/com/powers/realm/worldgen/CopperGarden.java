package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** The garden walk passes between Council Hall and the orchard, then divides
 * around a bed of orange tulips. The east fork pauses under the waiting tree. */
public final class CopperGarden {
	private static final int X=-346,Z=-155,Y=25;
	private static final BlockPos ORIGIN=new BlockPos(ColourKingdom.ORANGE.x()+X,RealmLandscape.FLOOR+Y,ColourKingdom.ORANGE.z()+Z);
	public static final BlockPos ARRIVAL=ORIGIN.offset(3,0,-47);
	public static final BlockPos SEAT=ORIGIN.offset(13,1,-36);
	public static final BlockPos STONE=ORIGIN.offset(13,0,-35);
	public static final BlockPos BELL=ORIGIN.offset(4,6,11);

	private CopperGarden() {}

	static boolean reserved(int x,int z) {
		int a=x-X,b=z-Z;
		return a>=-28 && a<=38 && b>=-95 && b<=48
				&& (b> -60 || a<=4) && (b> -45 || a>=-5);
	}

	private static double ease(double t) {
		t=Math.clamp(t,0.,1.);
		return t*t*(3-2*t);
	}

	static int walk(int z) {
		if (z< -81) return 0;
		if (z< -71) return -1;
		if (z< -63) return 0;
		if (z< -59) return 1;
		if (z< -55) return 2;
		return z< -43 ? 3 : z< -39 ? 2 : z< -35 ? 1 : 0;
	}

	private static double loop(int x,int z) {
		double arc=Math.abs(Math.hypot((x-4)*.78,z+38)-6.5);
		if (x<4) return Math.min(Math.abs(z+44),Math.abs(z+32));
		return arc;
	}

	static boolean terrain(KingdomCanvas c,int x,int z,int previous,int seed) {
		if (!reserved(x,z)) return false;
		int u=x-X,v=z-Z,side=Math.abs(u-walk(v));
		double yard=WardHerbs.edge(u,v);
		int lane=Math.max(side-3,v+27);
		int oak=Math.max(Math.abs(u-14)-5,Math.abs(v+38)-6);
		double bank=Math.hypot(u-4,(v+36)*1.28)-13;
		double lip=Math.min(Math.min(yard,lane),Math.min(oak,bank));
		// The old hall and the grove keep their own ground right up to the
		// foundations. Blend outward into the grade already supplied by the pass.
		int clearance=Math.min(Math.max(5-u,v+60),Math.max(u+6,v+45));
		clearance=Math.min(clearance,Math.min(Math.min(u+29,39-u),49-v));
		double blend=ease(lip/Math.min(clearance,17));
		if (blend>=1) return false;
		double tuft=noise(u+1,v+2,4),roll=noise(x,z,9);
		int court=(u-3)*(u-3)+(v+47)*(v+47);
		double arc=u>=0 && v<=-29 ? loop(u,v) : 99;
		boolean pause=u>=11 && u<=14 && v>=-35 && v<=-33 || u>=10 && u<=11 && v>=-40 && v<=-34;
		boolean paving=v<=-27 && (side<=2 || court<=9 || arc<=1.4 || pause);
		double room=Math.min(Math.min(yard,oak),Math.min(lane,arc-1.5));
		double lift=ease(room/6)*(2+tuft+2.4*roll+1.7*ease((-u-5)/8.));
		int y=paving ? Y : Y+(int)Math.round(lift+(previous-Y-lift)*blend+roll*8*blend*(1-blend));
		KingdomLandscape.hillside(c,1,x,z,y,seed,false);
		if (v>=-24 && yard>0 && WardHerbs.bank(c,x,y,z,blend,tuft,roll,seed)) return true;
		if (paving) {
			boolean trim=side==2 && arc>2 && court>9 || side>2 && arc>1.05 && court>9;
			stone(c,x,z,trim,tuft,seed);
		} else if (blend<.82 || roll>0 && blend<.95) {
			c.put(x,y-1,z,Blocks.DIRT);
			c.put(x,y,z,tuft<-.46 && room>2 ? Blocks.MOSS_BLOCK : Blocks.GRASS_BLOCK);
			if (yard<=0 || oak<=0 || lane<=0 || v<=-60 || blend>.8) return true;
			if (room>=3 && tuft<-.42) c.put(x,y+1,z,seed%6==1 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.AZALEA_LEAVES);
			else if (seed%6<=1) c.put(x,y+1,z,tuft>.45 ? Blocks.ORANGE_TULIP : Blocks.SHORT_GRASS);
		}
		return true;
	}

	private static void stone(KingdomCanvas c,int x,int z,boolean edge,double tuft,int seed) {
		if (edge && seed%5!=0) {
			c.state(x,Y,z,Blocks.SMOOTH_STONE_SLAB.defaultBlockState().setValue(BlockStateProperties.SLAB_TYPE,SlabType.TOP));
			return;
		}
		Block block=tuft<-.25 ? Blocks.COBBLESTONE : tuft>.32 ? Blocks.STONE_BRICKS :
				seed%5==0 ? Blocks.POLISHED_ANDESITE : Blocks.ANDESITE;
		c.put(x,Y,z,block);
	}

	static void paint(KingdomCanvas c) {
		if (!c.near(X-19,Z-95,X+25,Z+33)) return;
		var local=new KingdomCanvas(1,c.minX-X,c.minZ-Z,(x,y,z,state)->c.state(X+x,Y+y,Z+z,state));
		if (local.near(-19,-26,19,33)) WardHerbs.paint(local);
		if (c.near(X-15,Z-26,X+15,Z+17)) {
			var plot=new KingdomCanvas(1,X-c.minX-15,Z-c.minZ-15,
					(x,y,z,state)->c.state(X-x,Y+y,Z-z,state.rotate(Rotation.CLOCKWISE_180)));
			CopperWard.paint(new KingdomLot(plot,0,0,0));
		}
		if (local.near(-15,-95,25,-12)) {
			var p=new KingdomLot(local,0,0,0);
			verge(p);
			if (local.near(-14,-49,22,-12)) flowerbeds(p);
			if (local.near(9,-47,25,-29)) waitingTree(p.at(13,-36,0));
		}
	}

	private static void verge(KingdomLot p) {
		for (int z=-95;z<=-27;z++) {
			int x=walk(z);
			for (int s:new int[]{-1,1}) {
				if (s>0 && z>=-51 && z<=-30) continue;
				int n=hash(s*13,z);
				Block plant=n%6==0 ? Blocks.ORANGE_TULIP : n%3==0 ? Blocks.SHORT_GRASS :
						n%7==0 ? Blocks.MOSSY_COBBLESTONE_SLAB : Blocks.AIR;
				if (plant!=Blocks.AIR) p.put(x+s*3,1,z,plant);
			}
		}
		for (int z:new int[]{-91,-66,-51,-29}) lamp(p.at(walk(z)+3,z,0));
		for (int z:new int[]{-78,-57,-41,-28}) lamp(p.at(walk(z)-3,z,2));
		p.put(3,0,-47,Blocks.LODESTONE);
		for (int d:new int[]{-1,1}) {
			p.put(3+d,0,-47,Blocks.POLISHED_ANDESITE);
			p.put(3,0,-47+d,Blocks.POLISHED_ANDESITE);
			p.put(3+2*d,0,-47,Blocks.CUT_SANDSTONE);
			p.put(3,0,-47+2*d,Blocks.CUT_SANDSTONE);
		}
	}

	private static void lamp(KingdomLot p) {
		p.put(0,1,0,Blocks.CHISELED_RED_SANDSTONE);
		p.put(0,2,0,Blocks.COBBLESTONE_WALL);
		p.box(0,3,0,0,4,0,Blocks.STRIPPED_ACACIA_LOG);
		p.put(0,5,0,Blocks.GOLD_BLOCK);
		p.put(0,6,0,Blocks.DARK_OAK_SLAB);
		p.put(-1,5,0,Blocks.STRIPPED_DARK_OAK_WOOD);
		p.hanging(-1,4,0);
	}

	private static void flowerbeds(KingdomLot p) {
		// The old edging survives in short runs where the grass hasn't grown over it.
		p.box(5,0,-40,8,0,-35,Blocks.GRASS_BLOCK);
		p.box(5,1,-40,8,2,-35,Blocks.AIR);
		p.box(5,1,-39,5,1,-36,Blocks.SMOOTH_STONE_SLAB);
		p.box(6,1,-40,8,1,-40,Blocks.MOSSY_COBBLESTONE_SLAB);
		p.put(7,1,-35,Blocks.STONE_BRICK_SLAB);
		p.put(8,1,-35,Blocks.COBBLESTONE_SLAB);
		p.box(7,1,-38,8,1,-37,Blocks.GRASS_BLOCK);
		p.put(8,2,-37,Blocks.SHORT_GRASS);
		p.put(7,2,-38,Blocks.ORANGE_TULIP);
		p.put(8,2,-38,Blocks.ORANGE_TULIP);
		p.put(6,1,-37,Blocks.WHITE_TULIP);
		p.put(6,1,-38,Blocks.SHORT_GRASS);
		for (int x:new int[]{6,7,8}) p.put(x,1,-39,Blocks.ORANGE_TULIP);
		p.put(13,0,-35,Blocks.CHISELED_SANDSTONE);

		// Low beds beside the open approach keep the view from the ward clear.
		for (int x=-13;x<=-8;x++) {
			int z=-22+(x+13)/2;
			p.put(x,1,z,Blocks.MOSSY_COBBLESTONE_SLAB);
			p.put(x,1,z+1,x==-11 ? Blocks.OXEYE_DAISY : Blocks.ORANGE_TULIP);
			p.put(x,1,z+2,x%3==0 ? Blocks.SHORT_GRASS : Blocks.AZALEA_LEAVES);
		}
		p.box(9,1,-24,10,1,-24,Blocks.SMOOTH_STONE_SLAB);
		p.box(11,1,-23,13,1,-23,Blocks.COBBLESTONE_SLAB);
		p.box(10,1,-22,12,1,-22,Blocks.GRASS_BLOCK);
		p.box(12,1,-21,13,1,-21,Blocks.GRASS_BLOCK);
		for (int x=10;x<=12;x++) p.put(x,2,-22,x==12 ? Blocks.SHORT_GRASS : Blocks.ORANGE_TULIP);
		p.put(12,2,-21,Blocks.WHITE_TULIP);
		p.put(9,1,-23,Blocks.FERN);
		p.put(9,1,-22,Blocks.SHORT_GRASS);
		p.put(13,2,-21,Blocks.ORANGE_TULIP);
	}

	private static void waitingTree(KingdomLot p) {
		Block bark=Blocks.OAK_WOOD;
		// The low limb follows the old boundary wall before it turns over the seat.
		crown(p,0,8,-2,4,3);
		crown(p,3,9,1,4,4);
		crown(p,7,9,-3,5,4);
		crown(p,3,12,-4,4,4);
		crown(p,0,10,-7,3,3);
		crown(p,6,11,-7,3,3);
		p.box(4,1,-3,4,7,-3,Blocks.OAK_LOG);
		p.box(4,2,-4,4,8,-4,bark);
		p.box(3,1,-3,3,4,-3,bark);
		p.box(4,1,-5,4,2,-4,bark);
		p.put(5,1,-3,bark);
		p.put(3,1,-2,bark);
		p.box(3,4,-2,3,5,-2,bark);
		p.box(0,6,-2,3,6,-2,bark);
		p.box(0,7,-3,0,8,-2,bark);
		p.box(2,6,-1,2,6,1,bark);
		p.box(2,7,1,3,8,1,bark);
		p.box(4,6,-3,7,6,-3,bark);
		p.box(7,7,-3,7,9,-3,bark);
		p.box(3,8,-4,3,11,-4,bark);
		p.box(0,8,-5,6,8,-5,bark);
		p.box(0,8,-7,0,9,-6,bark);
		p.box(6,8,-7,6,10,-6,bark);
		p.put(2,5,0,Blocks.IRON_CHAIN);
		p.hanging(2,4,0);

		p.box(-1,0,-1,1,0,0,Blocks.ROOTED_DIRT);
		p.stair(0,1,0,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
		p.put(-1,1,0,Blocks.DARK_OAK_SLAB);
		p.put(1,1,0,Blocks.SPRUCE_SLAB);
		p.box(-1,1,-1,1,1,-1,Blocks.AZALEA_LEAVES);
		p.put(0,2,-1,Blocks.FLOWERING_AZALEA_LEAVES);
		p.put(2,1,0,Blocks.ROOTED_DIRT);
		p.put(2,2,0,Blocks.ORANGE_TULIP);
		p.put(3,1,0,Blocks.COBBLESTONE_SLAB);
		p.put(3,1,1,Blocks.ORANGE_TULIP);
		p.put(4,1,1,Blocks.SHORT_GRASS);
	}

	private static void crown(KingdomLot p,int x,int y,int z,int width,int depth) {
		if (!p.near(x-width,z-depth,x+width,z+depth)) return;
		for (int a=-width;a<=width;a++) for (int b=-depth;b<=depth;b++) {
			int seed=hash(x+a,y+z+b);
			double rim=1-a*a/(double)(width*width)-b*b/(double)(depth*depth);
			if (rim<-.05 || rim<.18 && seed%3==0) continue;
			int lo=y-(rim>.4 ? 2 : 1),hi=y+(rim>.63 ? 2 : rim>.3 ? 1 : 0);
			p.box(x+a,lo,z+b,x+a,hi,z+b,Blocks.OAK_LEAVES);
			if (rim<.4 && seed%8==0) p.put(x+a,lo-1,z+b,Blocks.AZALEA_LEAVES);
		}
	}
}
