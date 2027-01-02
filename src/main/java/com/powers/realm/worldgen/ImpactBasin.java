package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** A memory of Yellow. The living settlement and its bell never take blast damage. */
public final class ImpactBasin {
	private static final int X=-3200,Z=3520;
	public static final BlockPos DOCK=new BlockPos(X,96,Z+74);
	public static final BlockPos BASIN=new BlockPos(X-26,81,Z);
	public static final BlockPos SEAT=new BlockPos(X,93,Z-65);

	private static final int[][] GROVE={
			{-47,26,14},{-57,31,17},{-52,10,12},{-57,-12,18},{-51,-24,12},{-53,-35,14},
			{-46,-54,16},{-50,-73,14},{-26,-89,19},{12,-90,14},{36,-88,18},{53,-72,17},
			{49,-60,11},{61,-56,16},{68,46,13},{75,51,14},{76,57,19},{59,61,16},
			{-36,49,15},{-29,50,12},{-40,59,18},{-48,55,13},{-61,54,17},{-68,63,19},
			{-48,76,12},{-53,88,13},{-43,100,16},{-34,105,14},{-18,110,19},{-5,109,13},
			{8,109,17},{18,114,15},{25,103,14},{43,104,15},{51,91,17},{56,78,14},
			{-16,44,12},{-10,48,16},{11,47,12},{23,48,10},{34,44,15},{42,48,12}
	};

	private ImpactBasin() {}

	static boolean clear(int x,int z) {
		return x>=X-144 && x<X+144 && z>=Z-144 && z<Z+144;
	}

	static void paint(RealmLandscape land) {
		if (!clear(land.minX,land.minZ)) return;
		var c=new KingdomCanvas(2,land.minX-X,land.minZ-Z,(x,y,z,s)->land.state(X+x,y,Z+z,s));
		for (int x=c.minX;x<c.minX+16;x++) for (int z=c.minZ;z<c.minZ+16;z++) column(c,x,z);
		for (var tree:GROVE) {
			int x=tree[0],z=tree[1];
			if (!c.near(x-8,z-8,x+8,z+8)) continue;
			int seed=hash(x,z);
			int ground=height(x,z);
			if (z>=67) c.box(x,92,z,x,ground,z,Blocks.OAK_WOOD);
			SunrefugeOaks.oak(new KingdomLot(c,x,z,seed&3),ground,tree[2],seed);
		}
		if (c.near(-44,-15,-12,15)) FallenWashhouse.paint(c);
		if (c.near(-39,-80,39,-32)) ImpactCourt.paint(c);
		if (c.near(-40,53,40,96)) FallenWharf.paint(c);
		if (c.near(-11,-31,6,52)) road(c);
		if (c.near(5,-55,86,32)) fireball(c);
		if (c.near(5,-33,41,29)) causeway(c);
	}

	// The last ten seconds are still hanging above the scar. Rock tears off towards the east.
	private static void fireball(KingdomCanvas c) {
		for (int x=c.minX;x<c.minX+16;x++) for (int z=c.minZ;z<c.minZ+16;z++) {
			double u=x-32,v=z+8,a=noise(x,z,7),b=noise(x,z,3);
			double radius=22+2*a+b;
			double square=radius*radius-u*u-v*v;
			if (square<=0) continue;
			int dy=(int)Math.sqrt(square);
			int base=151+(int)(u*.29);
			int low=base-dy,high=base+dy;
			c.box(x,low,z,x,high,z,a>.3?Blocks.BASALT:b<-.18?Blocks.TUFF:Blocks.SMOOTH_BASALT);
			double fissure=Math.sin(.45*v+.19*u+3*a)+b;
			Block rind=fissure<-.6?Blocks.BLACKSTONE:fissure>.6?Blocks.DYED_TERRACOTTA.yellow():Blocks.MAGMA_BLOCK;
			c.box(x,low-2,z,x,low,z,rind);
			if (Math.abs(fissure)<.22 || u< -12 && b>0) {
				c.put(x,low-2,z,Blocks.SHROOMLIGHT);
				c.put(x,low-3,z,Blocks.STAINED_GLASS.yellow());
			}
			if (b>.27 && u>2) c.box(x,high,z,x,high+2,z,Blocks.BLACKSTONE);
		}
		for (int i=0;i<41;i++) {
			int seed=hash(i,19),x=31+(seed&15),y=139+((seed>>>5)&15),z=-26+((seed>>>12)&31);
			int length=14+((seed>>>18)&23);
			c.line(x,y,z,x+length,y+length,z-5,Blocks.MAGMA_BLOCK);
			c.line(x,y-1,z,x+length-4,y+length-5,z-5,Blocks.STAINED_GLASS.orange());
			c.put(x+length+2,y+length+2,z-6,Blocks.SHROOMLIGHT);
		}
	}

	private static void causeway(KingdomCanvas c) {
		// Two springers left hanging above the eastern burn. The centre arch is in the pit.
		for (int z=-32;z<=22;z++) {
			int x=19+Math.floorDiv(z+32,5);
			int gap=Math.abs(z+6);
			if (gap<10) continue;
			int floor=92-Math.floorDiv(z+32,7);
			for (int v=-4;v<=4;v++) {
				int u=x+v,n=hash(u,z);
				if (gap<11+(n&3)) continue;
				int depth=1+Math.min(4,Math.abs(Math.abs(z+6)-15));
				if (gap>=16 && gap<20) depth=32;
				c.box(u,Math.min(floor-1,Math.max(height(u,z),floor-depth)),z,u,floor-1,z,Math.abs(v)==4?Blocks.CHISELED_STONE_BRICKS:Blocks.TUFF_BRICKS);
				c.put(u,floor,z,v==0?Blocks.CUT_SANDSTONE:(n&2)==0?Blocks.STONE_BRICKS:Blocks.CRACKED_STONE_BRICKS);
				if (Math.abs(v)==4 && gap>14) {
					c.put(u,floor+1,z,Blocks.STONE_BRICK_SLAB);
					if (gap==18 || gap==24) {
						c.box(u,floor+1,z,u,floor+3,z,Blocks.POLISHED_ANDESITE);
						c.put(u,floor+4,z,Blocks.OCHRE_FROGLIGHT);
						c.put(u,floor+5,z,Blocks.STONE_BRICK_SLAB);
					}
				}
			}
		}
		for (int i=0;i<16;i++) {
			int x=13+i,z=-7+i/2,y=height(x,z);
			c.box(x,y,z,x,y+2,z+2,i%5==0?Blocks.POLISHED_ANDESITE:Blocks.CRACKED_STONE_BRICKS);
			if (i<10) c.put(x,y+3,z,Blocks.CUT_SANDSTONE);
		}
	}

	private static void road(KingdomCanvas c) {
		for (int z:new int[]{-30,-12,8,24,43}) for (int s:new int[]{-1,1}) {
			int x=5*s,y=roadHeight(z);
			c.box(x,y-6,z,x,y+1,z,Blocks.STONE_BRICKS);
			if (s>0 && z<43) {
				c.put(x,y+2,z,Blocks.CRACKED_STONE_BRICKS);
				c.put(x,y+1,z+1,Blocks.STONE_BRICK_SLAB);
				continue;
			}
			c.box(x,y+2,z,x,y+4,z,Blocks.POLISHED_ANDESITE);
			c.box(x-1,y+5,z-1,x+1,y+5,z+1,Blocks.STONE_BRICKS);
			c.box(x-1,y+6,z,x+1,y+6,z,Blocks.OCHRE_FROGLIGHT);
			c.box(x,y+6,z-1,x,y+6,z+1,Blocks.OCHRE_FROGLIGHT);
			c.box(x-1,y+7,z-1,x+1,y+7,z+1,Blocks.STONE_BRICK_SLAB);
			c.put(x,y+7,z,Blocks.CHISELED_STONE_BRICKS);
			c.put(x,y+8,z,Blocks.STONE_BRICK_SLAB);
		}
		for (int z=-31;z<=52;z++) {
			int y=roadHeight(z);
			boolean north=roadHeight(z+1)<y,south=roadHeight(z-1)<y;
			for (int x=-4;x<=4;x++) {
				int h=hash(x,z);
				if (Math.abs(x)==4 && (h&2)==0) continue;
				c.box(x,y-5,z,x,y-1,z,Blocks.TUFF_BRICKS);
				if (north || south) c.stair(x,y,z,Blocks.STONE_BRICK_STAIRS,north?Direction.NORTH:Direction.SOUTH);
				else c.put(x,y,z,Math.abs(x)==3?Blocks.POLISHED_ANDESITE:(h&7)==0?Blocks.CRACKED_STONE_BRICKS:Blocks.STONE_BRICKS);
			}
		}
		for (int x=-11;x<-3;x++) c.box(x,80,-2,x,80,2,Blocks.CRACKED_STONE_BRICKS);
	}

	private static int roadHeight(int z) {
		if (z<0) return 80+Math.clamp((-z-4)/2,0,12);
		return 80+Math.clamp((z-9)/2,0,16);
	}

	private static double blend(double y,double target,double distance) {
		double t=Math.clamp(distance/12.,0.,1.);
		return target+(y-target)*t*t*(3-2*t);
	}

	private static int height(int x,int z) {
		return height(x,z,noise(x,z,13),noise(x,z,5));
	}

	private static int height(int x,int z,double a,double b) {
		return height(x,z,a,b,Math.hypot(x,z)+a*7+b*2,Math.hypot(x-25,z)+a*6+3*b);
	}

	private static void column(KingdomCanvas c,int x,int z) {
		double a=noise(x,z,13),b=noise(x,z,5),d=Math.hypot(x,z)+a*7+b*2;
		if (d>=135) return;
		double r=Math.hypot(x-25,z)+a*6+3*b;
		double y=height(x,z,a,b,d,r);
		double bank=Math.max(Math.abs(x)-39,z-94)+5*a+2*b;
		boolean lake=z>=67 && bank<0;
		if (z>=67 && bank>=0 && bank<11) y=blend(y,93+Math.abs(b)*2,bank*1.1);
		int top=lake?87+(int)(a*2):(int)Math.round(y);
		if (top<=64) return;
		int h=hash(x,z);
		Block stone=r<21?Blocks.BLACKSTONE:r<42?Blocks.TUFF:Blocks.STONE;
		c.box(x,65,z,x,top-1,z,stone);
		if (z>=67 && bank>=0 && bank<11 && top>=93) {
			c.box(x,top-3,z,x,top-1,z,Blocks.DIRT);
			c.put(x,top,z,top<=94?Blocks.SAND:Blocks.GRASS_BLOCK);
			if (top>94 && (h&3)==0) c.put(x,top+1,z,Blocks.SHORT_GRASS);
			return;
		}
		if (lake) {
			c.put(x,top,z,Blocks.GRAVEL);
			c.box(x,top+1,z,x,92,z,Blocks.WATER);
			return;
		}
		boolean hot=r<29 && x>5 && z<46 && z>-31;
		Block crust=hot ? a+b*.35>.15?Blocks.OBSIDIAN:b<-.15?Blocks.MAGMA_BLOCK:Blocks.BASALT:
				r<43 && z<52 && z>-32?b>.15?Blocks.ANDESITE:a<-.2?Blocks.COARSE_DIRT:Blocks.TUFF:
				y<74?Blocks.GRAVEL:Blocks.GRASS_BLOCK;
		c.put(x,top,z,crust);
		if (hot && Math.abs(noise(x+7,z,8))<.09) {
			c.put(x,top-1,z,Blocks.SHROOMLIGHT);
			c.put(x,top,z,Blocks.STAINED_GLASS.orange());
		}
		if (crust==Blocks.GRASS_BLOCK && z>=67 && bank>11 && bank<13 && top>95)
			c.box(x,top-3,z,x,top-1,z,Blocks.DIRT);
		if (crust==Blocks.GRASS_BLOCK && Math.abs(x)>46 && (h&7)==1)
			c.put(x,top+1,z,(h&32)==0?Blocks.DANDELION:Blocks.SHORT_GRASS);
	}

	private static int height(int x,int z,double a,double b,double d,double r) {
		double y=69+Math.min(1,r*r/3100)*36+5*a+2*b;
		y=blend(y,80,Math.max(Math.abs(x+28)-16,Math.abs(z)-15));
		y=blend(y,92,Math.max(Math.abs(x)-39,Math.abs(z+56)-24));
		y=blend(y,96,Math.max(Math.abs(x)-40,Math.abs(z-75)-22));
		if (z>=-32 && z<=53) y=blend(y,roadHeight(z),Math.abs(x)-4);
		if (x<=0 && x>=-12) y=blend(y,80,Math.abs(z)-3);
		y=blend(64,y,d-116);
		return (int)Math.round(y);
	}
}
