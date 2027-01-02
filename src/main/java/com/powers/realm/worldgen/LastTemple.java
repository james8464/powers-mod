package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;

import static com.powers.realm.worldgen.RealmLandscape.noise;
import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.CHISELED_COPPER;
import static net.minecraft.world.level.block.Blocks.CHISELED_QUARTZ_BLOCK;
import static net.minecraft.world.level.block.Blocks.CHISELED_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.CHISELED_STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.CHISELED_TUFF_BRICKS;
import static net.minecraft.world.level.block.Blocks.COPPER_GRATE;
import static net.minecraft.world.level.block.Blocks.CRACKED_STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.CUT_COPPER;
import static net.minecraft.world.level.block.Blocks.CUT_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_BRICKS;
import static net.minecraft.world.level.block.Blocks.IRON_CHAIN;
import static net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.PEARLESCENT_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE;
import static net.minecraft.world.level.block.Blocks.POLISHED_TUFF;
import static net.minecraft.world.level.block.Blocks.QUARTZ_BRICKS;
import static net.minecraft.world.level.block.Blocks.QUARTZ_PILLAR;
import static net.minecraft.world.level.block.Blocks.SMOOTH_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.SMOOTH_SANDSTONE_SLAB;
import static net.minecraft.world.level.block.Blocks.SMOOTH_SANDSTONE_STAIRS;
import static net.minecraft.world.level.block.Blocks.SMOOTH_STONE;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.STONE_BRICK_SLAB;
import static net.minecraft.world.level.block.Blocks.TUFF_BRICKS;
import static net.minecraft.world.level.block.Blocks.WOOL;

/** The returning road. A low porch opens through two shafts of gold onto a fan vault. */
final class LastTemple {
	private static final int[] SIDES={-1,1};
	private static final Block LAMP=OCHRE_FROGLIGHT;
	private static final Block SEAL=CHISELED_COPPER.waxed().exposed();
	private static final Block BRONZE=CUT_COPPER.waxed().exposed();
	private static final Block SCREEN=COPPER_GRATE.waxed().weathered();

	private LastTemple() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-31,-30,31,47)) return;
		if (c.near(-25,-23,25,23)) {
			for (int x=Math.max(-25,c.minX);x<=Math.min(25,c.minX+15);x++)
				for (int z=Math.max(-23,c.minZ);z<=Math.min(23,c.minZ+15);z++) {
					int u=Math.abs(x),v=Math.abs(z);
					if (u+v>41) continue;
					if (u==25 || v==23 || u+v==41) wall(c,x,z);
					else vault(c,x,z,u,v);
				}
			for (int s:SIDES) {
				for (int t:SIDES) {
					c.box(20*s,6,19*t,20*s,11,19*t,SCREEN);
					pendant(c,15*s,9*t);
				}
				for (int z:new int[]{-14,-5,5,14}) pier(c,23*s,z,s);
				for (int x:new int[]{7,15}) {
					pier(c,(x+2)*s,-21,s);
					pier(c,x*s,21,s);
				}
				standard(c,13*s,-21,s<0);
				standard(c,11*s,21,false);
			}
			LastApse.paint(c);
		}
		for (int s:SIDES) if (c.near(s<0?-31:21,-13,s<0?-21:31,13))
			LastApse.gallery(c,s);
		if (c.near(-8,20,8,47)) passage(c);
	}

	private static void wall(KingdomCanvas c,int x,int z) {
		c.box(x,0,z,x,24,z,STONE_BRICKS);
		c.box(x,0,z,x,2,z,TUFF_BRICKS);
		c.put(x,3,z,POLISHED_ANDESITE);
		c.put(x,13,z,CUT_SANDSTONE);
		c.put(x,14,z,SMOOTH_SANDSTONE);
		c.put(x,15,z,POLISHED_TUFF);
		if (Math.abs(x)+Math.abs(z)==41) {
			c.box(x,5,z,x,12,z,DEEPSLATE_BRICKS);
			if (Math.abs(x)==21) c.box(x,6,z,x,11,z,LAMP);
		}
	}

	// A bronze boss at the junction of the ribs carries four lamps above
	// the nave. Each one casts a small pool of warm light across a side aisle.
	private static void pendant(KingdomCanvas c,int x,int z) {
		c.box(x,13,z,x,26,z,IRON_CHAIN);
		c.put(x,27,z,SEAL);
		c.put(x,12,z,CHISELED_TUFF_BRICKS);
		c.box(x,9,z,x,11,z,LAMP);
		c.put(x,8,z,SEAL);
		c.put(x,7,z,IRON_CHAIN);
		for (int d:SIDES) {
			c.put(x+d,11,z,BRONZE);
			c.put(x,11,z+d,BRONZE);
			c.box(x+d,9,z,x+d,10,z,SCREEN);
			c.box(x,9,z+d,x,10,z+d,SCREEN);
		}
	}

	private static void vault(KingdomCanvas c,int x,int z,int u,int v) {
		// The long pair of ribs spring from the outer piers. Two lesser
		// pairs divide again around the eight points of the crown.
		int r=Math.max(Math.max(u,v),(u+v)*3/4);
		int roof=32-Math.max(0,r-5)/3-Math.max(0,r-15)/2-Math.max(0,r-21)/2;
		int span=Math.max(2,r-6);
		boolean rib=u==v || u==0 || v==0 || Math.abs(2*Math.min(u,v)-span)<=1;
		int low=roof-(rib?2:0);
		Block face=rib?SMOOTH_SANDSTONE:POLISHED_TUFF;
		if (r<=8) {
			face=switch (r) {
				case 8,4 -> CHISELED_QUARTZ_BLOCK;
				case 7,2 -> BRONZE;
				case 6 -> LAMP;
				case 5 -> POLISHED_BLACKSTONE;
				case 3 -> QUARTZ_BRICKS;
				default -> PEARLESCENT_FROGLIGHT;
			};
			low=switch (r) { case 8,7,4 -> 29; case 6,5 -> 31; default -> 32; };
		} else if (r==16 || r==22) face=rib?SEAL:STONE_BRICKS;
		c.box(x,1,z,x,low-1,z,AIR);
		c.box(x,low,z,x,Math.min(35,low+4),z,rib?CUT_SANDSTONE:TUFF_BRICKS);
		c.put(x,low,z,face);
		if (r==6) c.put(x,low-1,z,STAINED_GLASS.yellow());
		if (r==0) {
			c.box(0,27,0,0,31,0,IRON_CHAIN);
			c.put(0,26,0,SEAL);
			c.put(0,25,0,LAMP);
			c.put(0,24,0,CHISELED_SANDSTONE);
		}
		Block floor=STONE_BRICKS;
		if (u>9 || v>9) {
			int ring=Math.max(Math.max(u,v),(u+v)*5/7);
			floor=switch (ring) {
				case 10,14 -> POLISHED_ANDESITE;
				case 11 -> u*v==0?SEAL:QUARTZ_BRICKS;
				case 12 -> u==v || Math.min(u,v)==5?LAMP:CUT_SANDSTONE;
				case 13 -> TUFF_BRICKS;
				case 19 -> SMOOTH_STONE;
				case 20 -> Math.min(u,v)%5==0?CHISELED_STONE_BRICKS:POLISHED_TUFF;
				default -> noise(x,z,5)>.5?CRACKED_STONE_BRICKS:STONE_BRICKS;
			};
			if (v>=13 && u<=3) floor=u==3?POLISHED_ANDESITE:STONE_BRICKS;
			if (u==15 && v==9) floor=SEAL;
		}
		c.put(x,0,z,floor);
	}

	private static void pier(KingdomCanvas c,int x,int z,int s) {
		if (!c.near(x-2,z-2,x+2,z+2)) return;
		c.box(x-1,1,z-1,x+1,2,z+1,TUFF_BRICKS);
		c.box(x-1,3,z-1,x+1,3,z+1,CHISELED_STONE_BRICKS);
		c.box(x-1,4,z-1,x+1,14,z+1,STONE_BRICKS);
		c.box(x-1,15,z-1,x+1,15,z+1,CHISELED_SANDSTONE);
		c.box(x-2,16,z-2,x+2,16,z+2,CUT_SANDSTONE);
		c.box(x-1,17,z-1,x+1,21,z+1,SMOOTH_SANDSTONE);
		boolean side=Math.abs(x)==23;
		int dx=side?-s:0,dz=side?0:-Integer.signum(z);
		int a=x+dx,b=z+dz;
		c.box(a,4,b,a,13,b,QUARTZ_PILLAR);
		c.put(a,14,b,SEAL);
		c.put(a+dx,5,b+dz,CHISELED_TUFF_BRICKS);
		c.put(a+dx,6,b+dz,LAMP);
		c.put(a+dx,7,b+dz,SMOOTH_SANDSTONE_SLAB);
		c.put(a+dx,15,b+dz,SEAL);
		c.box(a+dx,17,b+dz,a+dx,24,b+dz,CUT_SANDSTONE);
	}

	private static final Block[] DYES={WOOL.red(),WOOL.orange(),WOOL.yellow(),WOOL.lime(),WOOL.lightBlue(),WOOL.blue(),WOOL.purple()};

	// On the west side the dyed cloth has survived. The other hangings
	// preserve just the silhouette of the missing shard.
	private static void standard(KingdomCanvas c,int x,int z,boolean intact) {
		c.box(x-2,15,z,x+2,15,z,DARK_OAK_PLANKS);
		for (int s:SIDES) {
			c.box(x+2*s,16,z,x+2*s,21,z,IRON_CHAIN);
			c.put(x+2*s,15,z,SEAL);
		}
		for (int y=1;y<=14;y++) {
			Block cloth=intact?DYES[(14-y)/2]:(z<0?WOOL.white():WOOL.red());
			for (int i=-1;i<=1;i++) {
				if (y==1 && i==0) continue;
				boolean gem=Math.abs(y-8)+Math.abs(i)*2==3;
				c.put(x+i,y,z,gem?WOOL.yellow():cloth);
			}
		}
	}

	private static void passage(KingdomCanvas c) {
		for (int z=Math.max(21,c.minZ);z<=Math.min(47,c.minZ+15);z++) {
			boolean band=z==23 || z==31 || z==39 || z==46;
			int width=z>=45?4:7;
			if (z==45) {
				c.box(-6,0,z,6,16,z,STONE_BRICKS);
				c.box(-4,10,z,4,10,z,CHISELED_SANDSTONE);
			}
			for (int x=-width;x<=width;x++) {
				int i=Math.abs(x);
				if (i==width) {
					c.box(x,0,z,x,16,z,STONE_BRICKS);
					c.box(x,0,z,x,1,z,TUFF_BRICKS);
					c.put(x,2,z,POLISHED_ANDESITE);
					c.put(x,9,z,CHISELED_STONE_BRICKS);
					continue;
				}
				int h=width==4?11-i*i/8:17-i*i/8-(band?2:0);
				c.box(x,1,z,x,h-1,z,AIR);
				c.box(x,h,z,x,18,z,band?SMOOTH_SANDSTONE:STONE_BRICKS);
				if (i==0) c.put(x,h,z,band?SEAL:POLISHED_TUFF);
				c.put(x,0,z,i==width-1?POLISHED_TUFF:i==width-2?SMOOTH_STONE:STONE_BRICKS);
				if (i==width-1 && band) {
					c.box(x,1,z,x,h-1,z,SMOOTH_SANDSTONE);
					c.box(x,1,z,x,2,z,CHISELED_STONE_BRICKS);
					c.put(x,8,z,SEAL);
				}
				if (i==width-1 && (z==26 || z==35 || z==42)) {
					c.box(x,1,z,x,3,z,CUT_SANDSTONE);
					c.put(x,4,z,LAMP);
					c.put(x,5,z,SMOOTH_SANDSTONE_SLAB);
				}
				if (i==width-2 && band && width==7)
					c.state(x,10,z,SMOOTH_SANDSTONE_STAIRS.defaultBlockState()
							.setValue(BlockStateProperties.HORIZONTAL_FACING,x<0?Direction.WEST:Direction.EAST)
							.setValue(BlockStateProperties.HALF,Half.TOP));
			}
		}
		for (int s:SIDES) {
			// Light the return just inside the narrow entrance.
			c.box(6*s,11,23,6*s,18,23,CUT_SANDSTONE);
			c.box(4*s,1,44,4*s,9,44,POLISHED_ANDESITE);
			c.put(4*s,6,44,LAMP);
			int x=s*3;
			c.box(x-1,0,29,x+1,0,31,CHISELED_QUARTZ_BLOCK);
			c.box(x,0,30,x,16,30,LAMP);
			c.put(x,16,30,SEAL);
			for (int k:SIDES) {
				c.box(x+k,1,30,x+k,14,30,STAINED_GLASS.yellow());
				c.box(x,1,30+k,x,14,30+k,STAINED_GLASS.yellow());
			}
		}
		// Shallow dropped pavers follow a single broken joint. The path through the middle stays level.
		for (int[] p:new int[][]{{-4,39},{-3,39},{-3,38},{-2,37},{-2,36},{-2,35},{-1,35},{1,34},{2,34},{2,33},{3,33},{4,32}}) {
			c.put(p[0],0,p[1],STONE_BRICK_SLAB);
			c.put(p[0],-1,p[1],CRACKED_STONE_BRICKS);
			c.put(p[0],0,p[1]-1,CRACKED_STONE_BRICKS);
		}
	}
}
