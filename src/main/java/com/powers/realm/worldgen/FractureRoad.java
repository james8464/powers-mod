package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The wrong return. Fragments of three journeys hang above an empty stretch of mirror. */
public final class FractureRoad {
	private static final int X=-3200,Z=2880;
	public static final BlockPos START=new BlockPos(X,136,Z+60);
	public static final BlockPos END=new BlockPos(X,154,Z-60);
	private static final Block[] BANDS={Blocks.CONCRETE.red(),Blocks.CONCRETE.orange(),Blocks.CONCRETE.yellow(),
			Blocks.CONCRETE.lime(),Blocks.CONCRETE.lightBlue(),Blocks.CONCRETE.blue(),Blocks.CONCRETE.purple()};

	private FractureRoad() {}

	static boolean clear(int x,int z) {
		return x>=X-64 && x<X+80 && z>=Z-96 && z<Z+96;
	}

	static void paint(RealmLandscape land) {
		if (!clear(land.minX,land.minZ)) return;
		var c=new KingdomCanvas(5,land.minX-X,land.minZ-Z,(x,y,z,s)->land.state(X+x,y,Z+z,s));
		FractureHill.paint(c);
		FractureHouse.paint(c);
		FractureClock.paint(c);
		if (c.near(-5,-4,5,35)) climb(c);
		if (c.near(-15,-76,15,-30)) exit(c);
	}

	public static int floor(int z) {
		return 136+Math.clamp(36-z,0,6)+Math.clamp(24-z,0,6)+Math.clamp(10-z,0,6);
	}

	private static void climb(KingdomCanvas c) {
		for (int z=-4;z<=35;z++) {
			int y=floor(z);
			boolean step=y>floor(z+1);
			for (int x=-2;x<=2;x++) {
				int wear=RealmLandscape.hash(x,z);
				c.box(x,y-2-(wear&1),z,x,y-1,z,Math.abs(x)<2?Blocks.TUFF_BRICKS:Blocks.ANDESITE);
				if (step) c.stair(x,y,z,Blocks.STONE_BRICK_STAIRS,Direction.NORTH);
				else c.put(x,y,z,x==0?Blocks.POLISHED_ANDESITE:wear%3==0?Blocks.CRACKED_STONE_BRICKS:Blocks.STONE_BRICKS);
			}
			if (z==28 || z==14 || z==1) for (int s:new int[]{-1,1}) {
				c.box(3*s,y-5,z,3*s,y+1,z,Blocks.STONE_BRICKS);
				c.put(3*s,y+2,z,Blocks.SEA_LANTERN);
				c.put(3*s,y+3,z,Blocks.STONE_BRICK_SLAB);
				c.line(3*s,y-4,z,0,y-7,z,Blocks.COBBLESTONE);
				c.box(0,y-8,z,0,y-1,z,Blocks.TUFF_BRICKS);
			}
		}
	}

	private static void exit(KingdomCanvas c) {
		// A glass ribbon leads into the only intact floor of the colour tower.
		for (int z=-48;z<=-30;z++) {
			int shift=(int)Math.round(1.6*Math.sin((z+30)*Math.PI/18));
			for (int x=-2;x<=2;x++) {
				c.put(x+shift,154,z,Math.abs(x)==2?Blocks.STAINED_GLASS.magenta():Blocks.STAINED_GLASS.purple());
				if (Math.abs(x)==2 && z%4==0) c.put(x+shift,153,z,Blocks.PEARLESCENT_FROGLIGHT);
			}
		}
		for (int x=-14;x<=14;x++) for (int v=-14;v<=14;v++) {
			double radius=Math.hypot(x,v);
			if (radius>13.7) continue;
			int z=v-60;
			int shade=(int)((Math.atan2(v,x)+Math.PI)*7/(2*Math.PI))%7;
			int drop=(int)(.57*(14-radius))+(RealmLandscape.hash(x,v)&3);
			c.box(x,151-drop,z,x,152,z,Blocks.STONE_BRICKS);
			c.put(x,153,z,radius<5?Blocks.OBSIDIAN:Blocks.CALCITE);
			c.put(x,154,z,radius<4?Blocks.STAINED_GLASS.black():
					radius<5?Blocks.SEA_LANTERN:radius<6 || radius>12?BANDS[shade]:
					radius<6.8 || radius>11.5?Blocks.QUARTZ_BRICKS:
					Math.abs(x)==Math.abs(v)?Blocks.CHISELED_QUARTZ_BLOCK:
					radius>9 && radius<10?Blocks.CALCITE:Blocks.SMOOTH_QUARTZ);
		}
		for (int s:new int[]{-1,1}) for (int v:new int[]{-9,0,9}) {
			int x=s*(v==0?12:9),z=v-60;
			int top=164+s*(v/3)+(v==0?9:0);
			c.box(x-1,154,z-1,x+1,top,z+1,Blocks.QUARTZ_PILLAR);
			c.box(x-1,156,z-1,x+1,top-2,z+1,Blocks.STONE_BRICKS);
			c.box(x-s,156,z,x-s,top-1,z,Blocks.SMOOTH_QUARTZ);
			c.box(x,top-1,z,x,top+3,z,Blocks.CALCITE);
			c.box(x,143,z,x,153,z,Blocks.POLISHED_ANDESITE);
			c.put(x-s,157,z,Blocks.OCHRE_FROGLIGHT);
			if (v==0) for (int j=0;j<7;j++) {
				c.box(x-1,top-4+j,z-1,x+1,top-4+j,z+1,BANDS[j]);
			}
		}
		arcade(c);
		for (int i=-3;i<=3;i++) {
			c.put(i,153,-60,Blocks.SEA_LANTERN);
			c.put(0,153,i-60,Blocks.SEA_LANTERN);
		}
		c.put(0,154,-60,Blocks.CHISELED_QUARTZ_BLOCK);
	}

	private static void arcade(KingdomCanvas c) {
		for (int s:new int[]{-1,1}) {
			for (int v:new int[]{-9,0,9}) {
				int x=s*(v==0?12:9),z=v-60;
				int cap=v==0?168:162+s*(v/3);
				for (int a=-1;a<=1;a++) {
					c.box(x-s,156,z+a,x-s,cap,z+a,Blocks.QUARTZ_PILLAR);
					c.box(x-2*s,155,z+a,x-2*s,156,z+a,Blocks.QUARTZ_BRICKS);
					c.put(x-2*s,cap,z+a,Blocks.CHISELED_QUARTZ_BLOCK);
					c.put(x-2*s,cap+1,z+a,Blocks.QUARTZ_SLAB);
				}
				c.box(x-2*s,157,z,x-2*s,cap-1,z,Blocks.SMOOTH_QUARTZ);
				c.put(x-2*s,158,z,Blocks.OCHRE_FROGLIGHT);
				c.put(x-2*s,159,z,Blocks.CHISELED_QUARTZ_BLOCK);
				for (int a:new int[]{-1,1}) {
					c.box(x+s,155,z+a,x+s,cap,z+a,Blocks.QUARTZ_BRICKS);
					int depth=3+(RealmLandscape.hash(x,z+a)&3);
					c.box(x+s,153-depth,z+a,x+s,154,z+a,Blocks.CALCITE);
					c.put(x+s,152-depth,z+a,Blocks.END_ROD);
				}
			}
			// The west springer has torn free, leaving just the first two courses.
			for (int v=-9;v<=9;v++) {
				int span=Math.min(Math.abs(v),9-Math.abs(v));
				if (s<0 && v>1 && v<8) continue;
				int x=s*(12-Math.round(Math.abs(v)/3f)),z=-60+v;
				int y=159+Math.min(span,2)*2+Math.max(0,span-2);
				c.box(x-1,y,z,x+1,y+1,z,Blocks.QUARTZ_BRICKS);
				c.put(x-s,y,z,Blocks.SMOOTH_QUARTZ);
				c.put(x,y+2,z,Blocks.SMOOTH_QUARTZ_SLAB);
				if (span==4) {
					c.put(x,y-1,z,Blocks.OCHRE_FROGLIGHT);
					c.put(x,y-2,z,Blocks.END_ROD);
				}
			}
			for (int i=0;i<=9;i++) {
				int x=s*(9-i),z=-69-Math.min(3,i/2);
				if (s>0 && i>6) continue;
				int y=159+Math.min(i,3)*2+Math.min(4,Math.max(0,i-3));
				c.box(x,y,z-1,x,y+2,z+1,Blocks.QUARTZ_BRICKS);
				c.put(x,y,z+1,Blocks.SMOOTH_QUARTZ);
				c.put(x,y+1,z+1,BANDS[(x+9)*7/19]);
				c.put(x,y+3,z,Blocks.QUARTZ_SLAB);
				if (i==5 || i==8) {
					c.box(x,y-3,z,x,y-1,z,Blocks.IRON_CHAIN);
					c.put(x,y-4,z,Blocks.SEA_LANTERN);
					c.put(x,y-5,z,Blocks.END_ROD);
				}
			}
		}
	}
}
