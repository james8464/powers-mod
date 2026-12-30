package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** A piece of spring carried into the clock court. The heavy eastern end hangs below the glass. */
public final class LastOrchard {
	public static final BlockPos STONE=Meridian.CENTRE.offset(66,3,0);
	private static final Block OAK=Blocks.OAK_WOOD, WILLOW=Blocks.DARK_OAK_WOOD, BIRCH=Blocks.BIRCH_WOOD;
	private static final Block SALLOW=Blocks.DARK_OAK_LEAVES, SUNLIT=Blocks.AZALEA_LEAVES;
	private static final Block ROCK=Blocks.MOSSY_COBBLESTONE, LIP=Blocks.MOSSY_COBBLESTONE_SLAB;
	private static final Block[] FLOWERS={Blocks.CORNFLOWER,Blocks.DANDELION,Blocks.WHITE_TULIP,Blocks.ORANGE_TULIP};
	// X, two shorelines, keel offset, depth below the reflective plane.
	private static final int[][] SECTION={
			{39,-4, 4, 0, 4},{43,-5, 6, 1, 4},{46,-9, 6,-2, 5},
			{51,-12,11,-1,6},{56,-10,16, 8,6},{60,-14,18, 9,8},
			{64,-17,16, 1,9},{67,-18,17,-4,9},{71,-16,15,-5,10},
			{75,-20,14,-1,9},{79,-18,17, 4,9},{82,-13,17, 5,7},
			{85,-11,12, 1,8},{88,-12, 8,-1,6},{91,-8, 3,-3,4},{94,-5,-3,-4,2}
	};
	// Patches align with the sunny openings in the trees. A few flowers have
	// escaped onto the gravel verge and the shelves below the birches.
	private static final int[][] SEED={
			{45,-4,0},{49,4,2},{51,5,2},{55,-5,3},{59,-6,1},{61,3,0},
			{65,5,0},{69,-4,2},{73,-8,1},{76,8,3},{78,8,3},{83,-2,0},
			{71,11,1},{67,9,1},{62,-11,0},{53,10,3},{79,-13,2},{86,7,1}
	};

	private LastOrchard() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(39,-22,94,22)) return;
		for (int x=Math.max(39,c.minX);x<=Math.min(c.minX+15,94);x++) {
			int i=1;
			while (SECTION[i][0]<x) i++;
			int[] a=SECTION[i-1],b=SECTION[i];
			double t=(double)(x-a[0])/(b[0]-a[0]);
			int north=mix(a,b,t,1)+(int)Math.round(1.6*noise(x,-37,3));
			int south=mix(a,b,t,2)+(int)Math.round(1.7*noise(x,23,4));
			int spine=mix(a,b,t,3),depth=mix(a,b,t,4);
			for (int z=Math.max(c.minZ,north);z<=Math.min(south,c.minZ+15);z++)
				section(c,x,z,Math.min(94-x,Math.min(z-north,south-z)),spine,depth);
		}
		var p=new KingdomLot(c,0,0,0);
		if (c.near(48,-7,64,7)) {
			lamp(p.at(50,-4,0),ground(50,-4),false);
			lamp(p.at(61,5,2),ground(61,5),true);
		}
		if (c.near(48,2,70,22)) willow(p);
		if (c.near(63,-7,87,15)) bentOak(p);
		birch(p,54,-8,-1,9);
		birch(p,66,-13,1,12);
		birch(p,73,-14,-1,15);
		birch(p,80,-10,1,11);
		birch(p,85,-6,-1,8);
		birch(p,82,9,1,12);
		if (c.near(63,-3,72,3)) stone(p);
	}

	private static int mix(int[] a,int[] b,double t,int i) {
		return (int)Math.round(a[i]+t*(b[i]-a[i]));
	}

	private static int ground(int x,int z) {
		if (x<=65 && Math.abs(z)<=3) return x<55?0:1;
		if (x>=66 && x<=71 && Math.abs(z)<=3) return 1;
		double back=4.2-Math.hypot((x-74)*.42,(z+12)*.55);
		double root=3.7-Math.hypot((x-59)*.46,(z-12)*.57);
		double glade=3.3-Math.hypot((x-82)*.45,(z-6)*.38);
		double bank=Math.max(Math.max(back,root),Math.max(glade,x>54 && x<86?1:0));
		return Math.clamp((int)Math.round(bank+.83*noise(x,z,6)+.22*noise(x+10,z,3)),0,5);
	}

	private static void section(KingdomCanvas c,int x,int z,int edge,int spine,int depth) {
		int y=ground(x,z),seed=hash(x,z);
		double split=noise(x-19,z,4);
		int drop=(int)Math.round(Math.min(depth-Math.abs(spine-z)*.26,1.3+edge*1.25)+1.6*split);
		int low=-Math.clamp(drop,1,10);
		int slant=(int)Math.round(noise(x+2,z+8,7)*2);
		for (int h=low;h<y;h++) {
			int seam=h+slant;
			Block b=h==y-1?Blocks.DIRT:h>=-1?Blocks.ROOTED_DIRT:seam<=-8?Blocks.DEEPSLATE:
					seam<=-5?Blocks.TUFF:seam==-4?Blocks.ANDESITE:split>.26?ROCK:Blocks.STONE;
			c.put(x,h,z,b);
		}
		if (edge<=2 && seed%5==0 && low>=-5) {
			c.put(x,low,z,Blocks.ROOTED_DIRT);
			c.put(x,low-1,z,Blocks.HANGING_ROOTS);
		}
		if (x<=65 && Math.abs(z)<=1) {
			if (x==55) c.stair(x,1,z,z==0?Blocks.STONE_BRICK_STAIRS:
					Blocks.MOSSY_COBBLESTONE_STAIRS,Direction.EAST);
			else c.put(x,y,z,seed%9<3?Blocks.PACKED_MUD:seed%9==3?Blocks.COBBLESTONE:
					seed%9==4?Blocks.GRAVEL:seed%9<7?Blocks.COARSE_DIRT:Blocks.ANDESITE);
			return;
		}
		if (x<=64 && Math.abs(z)==2 && seed%5<2) {
			c.put(x,y,z,seed%2==0?Blocks.GRAVEL:Blocks.COARSE_DIRT);
			return;
		}
		if (edge==0 && split>.14) {
			c.put(x,y,z,split>.4?ROCK:Blocks.ANDESITE);
			if (seed%3==1) c.put(x,y+1,z,LIP);
			return;
		}
		c.put(x,y,z,split<-.36?Blocks.MOSS_BLOCK:Blocks.GRASS_BLOCK);
		if (x>=65 && x<=71 && Math.abs(z)<=2) return;
		for (int[] seedBed:SEED) {
			int dx=x-seedBed[0],dz=z-seedBed[1];
			if (dx*dx+dz*dz>4 || (dx!=0 || dz!=0) && seed%5>1) continue;
			c.put(x,y+1,z,FLOWERS[seedBed[2]]);
			return;
		}
		if (seed%29==1) c.put(x,y+1,z,FLOWERS[seed/13%4]);
		else if (seed%5==0 || split<-.3 && seed%3==0)
			c.put(x,y+1,z,split<-.35?Blocks.FERN:Blocks.SHORT_GRASS);
	}

	private static void lamp(KingdomLot p,int y,boolean tall) {
		int cap=y+(tall?6:5);
		p.put(0,y,0,Blocks.POLISHED_TUFF);
		p.put(0,y+1,0,ROCK);
		p.box(0,y+2,0,0,cap,0,Blocks.STRIPPED_SPRUCE_LOG);
		p.put(0,y+2,0,Blocks.SPRUCE_LOG);
		p.box(0,cap,-1,0,cap,2,Blocks.DARK_OAK_WOOD);
		p.corbel(0,cap-1,1,Blocks.SPRUCE_STAIRS,Direction.NORTH);
		p.put(0,cap+1,0,Blocks.SPRUCE_SLAB);
		p.put(0,cap+1,1,Blocks.SPRUCE_SLAB);
		p.put(0,cap-1,2,Blocks.IRON_CHAIN);
		p.hanging(0,cap-2,2);
		p.at(0,0,2).shutter(0,y+1,1,Blocks.SPRUCE_TRAPDOOR);
	}

	// A single crooked slab rests on the earlier stones. The young tree
	// is planted in an earthen hump behind it, below a living oak limb.
	private static void stone(KingdomLot p) {
		p.box(66,1,-1,70,1,1,Blocks.GRASS_BLOCK);
		p.box(67,2,-1,69,2,1,Blocks.GRASS_BLOCK);
		p.put(68,3,0,Blocks.OAK_SAPLING);
		p.put(67,3,-1,Blocks.WHITE_TULIP);
		p.put(69,3,1,Blocks.CORNFLOWER);
		p.put(70,2,0,Blocks.DANDELION);
		p.put(67,2,-2,Blocks.CORNFLOWER);
		p.put(68,2,2,Blocks.ORANGE_TULIP);
		p.put(66,2,-1,LIP);
		p.stair(66,2,1,Blocks.MOSSY_COBBLESTONE_STAIRS,Direction.NORTH);
		p.put(66,2,0,Blocks.COBBLESTONE);
		p.put(66,3,0,ROCK);
		p.put(66,4,0,LIP);
	}

	// Draw the trunk as joined bends, including the short horizontal wood
	// where a change of direction would otherwise leave two corners touching.
	private static void branch(KingdomLot p,Block wood,int... points) {
		for (int i=3;i<points.length;i+=3) {
			int x=points[i-3],y=points[i-2],z=points[i-1];
			int a=points[i]-x,b=points[i+1]-y,d=points[i+2]-z;
			int count=Math.max(Math.abs(a),Math.max(Math.abs(b),Math.abs(d)));
			int u=x,h=y,v=z;
			for (int j=1;j<=count;j++) {
				double t=(double)j/count;
				int tx=x+(int)Math.round(a*t),ty=y+(int)Math.round(b*t),tz=z+(int)Math.round(d*t);
				p.box(u,h,v,tx,h,tz,wood);
				p.put(tx,ty,tz,wood);
				u=tx; h=ty; v=tz;
			}
		}
	}

	private static void spray(KingdomLot p,int x,int y,int z,int rx,int rz,Block leaves) {
		if (!p.near(x-rx,z-rz,x+rx,z+rz)) return;
		for (int u=-rx;u<=rx;u++) for (int v=-rz;v<=rz;v++) {
			int seed=hash(x+u,z+v-y);
			double f=1-(double)(u*u)/(rx*rx)-(double)(v*v)/(rz*rz);
			if (f<.04*(seed%5-2)) continue;
			int up=f>.61?2:f>.27?1:0;
			int down=f>.4?1:0;
			if (leaves==SALLOW && f<.44) {
				// A rippled curtain, broken into long weeping strands at the tips.
				down=1+seed%4;
				if (v==rz || u==-rx) down+=2;
			}
			int low=y-down;
			if (x+u<=71 && Math.abs(z+v)<=2) low=Math.max(low,6);
			p.box(x+u,low,z+v,x+u,y+up+(seed%6==0?1:0),z+v,leaves);
			if (leaves==SALLOW && down>2 && seed%2==0)
				p.put(x+u,low,z+v,Blocks.OAK_LEAVES);
		}
	}

	private static void willow(KingdomLot p) {
		spray(p,54,10,11,4,4,SALLOW);
		spray(p,56,12,16,4,4,SALLOW);
		spray(p,60,13,11,5,4,SALLOW);
		spray(p,63,11,7,4,3,SALLOW);
		spray(p,64,11,14,4,4,SALLOW);
		spray(p,57,14,13,4,4,Blocks.OAK_LEAVES);
		p.box(59,2,12,60,8,13,WILLOW);
		p.box(59,7,11,60,11,12,WILLOW);
		branch(p,WILLOW,59,5,13, 57,3,14, 55,2,15, 55,-1,15);
		branch(p,WILLOW,60,6,13, 61,4,14, 63,1,15, 63,0,15);
		branch(p,WILLOW,59,6,12, 58,4,11, 57,2,8);
		branch(p,WILLOW,60,5,12, 61,3,11, 63,1,10);
		branch(p,WILLOW,59,7,12, 56,9,12, 54,10,11);
		branch(p,WILLOW,59,8,13, 58,11,14, 56,12,16);
		branch(p,WILLOW,60,10,11, 60,13,11, 57,14,13);
		branch(p,WILLOW,60,9,11, 61,11,8, 63,11,7);
		branch(p,WILLOW,60,8,12, 62,10,14, 64,11,14);
	}

	private static void bentOak(KingdomLot p) {
		spray(p,69,8,0,4,3,Blocks.OAK_LEAVES);
		spray(p,72,10,-3,4,3,Blocks.OAK_LEAVES);
		spray(p,77,12,2,5,4,Blocks.OAK_LEAVES);
		spray(p,81,10,5,4,3,SUNLIT);
		spray(p,73,14,2,5,4,SUNLIT);
		spray(p,74,12,7,4,4,Blocks.OAK_LEAVES);
		p.box(76,1,3,77,6,4,OAK);
		p.box(75,5,2,76,9,3,OAK);
		branch(p,OAK,76,4,3, 74,2,2, 72,1,2);
		branch(p,OAK,76,4,4, 75,3,6, 74,1,7);
		branch(p,OAK,77,4,3, 79,3,2, 81,1,2);
		branch(p,OAK,76,6,3, 73,7,1, 71,6,0, 68,6,0, 67,8,0);
		branch(p,OAK,75,7,2, 74,9,-1, 72,10,-3);
		branch(p,OAK,76,8,3, 77,12,2, 75,13,1, 73,14,2);
		branch(p,OAK,77,6,3, 79,9,3, 81,10,5);
		branch(p,OAK,75,9,3, 75,10,5, 74,12,7);
		p.put(75,6,2,Blocks.STRIPPED_OAK_WOOD);
	}

	private static void birch(KingdomLot p,int x,int z,int hand,int height) {
		if (!p.near(x-7,z-6,x+7,z+6)) return;
		int h=ground(x,z),tip=h+height;
		int lean=height>=11?2*hand:hand,side=height%2==0?1:-1;
		spray(p,x+lean,tip,z,3,3,Blocks.BIRCH_LEAVES);
		spray(p,x+lean+hand,tip-2,z+2*side,3,3,Blocks.BIRCH_LEAVES);
		spray(p,x-2*hand,tip-3,z-side,2,3,Blocks.BIRCH_LEAVES);
		p.put(x,h,z,Blocks.ROOTED_DIRT);
		p.box(x,h+1,z,x,tip-3,z,Blocks.BIRCH_LOG);
		branch(p,BIRCH,x,tip-3,z, x+lean,tip-2,z, x+lean,tip,z);
		branch(p,BIRCH,x+lean,tip-2,z, x+lean+hand,tip-2,z+2*side);
		branch(p,BIRCH,x,tip-5,z, x-2*hand,tip-3,z-side);
	}
}
