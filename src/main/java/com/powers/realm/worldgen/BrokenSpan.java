package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.powers.realm.worldgen.RealmLandscape.noise;

/** The floor collapsed under the cart road. Two stone ribs remain. The uphill
 * bypass still goes around the whole fracture, and there's a ladder out. */
final class BrokenSpan {
	private BrokenSpan() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(12,0,23,24)) return;
		for (int x=Math.max(13,c.minX);x<=Math.min(22,c.minX+15);x++)
			for (int z=Math.max(0,c.minZ);z<=Math.min(24,c.minZ+15);z++) {
				double rubble=noise(x,z,3);
				double reach=Math.hypot((x-17.5)/5.9,(z-11.5)/11.8)+.10*rubble;
				if (reach>1 && Math.abs(z-11)>2) continue;
				int y=37+Math.max(0,(int)Math.round(3*reach*reach+1.2*rubble));
				int top=55-(int)Math.round(4*reach*reach+1.5*noise(x-8,z,3));
				c.box(x,y+1,z,x,top,z,Blocks.AIR);
				c.put(x,y,z,rubble<-.26?Blocks.TUFF:reach>.68?Blocks.COBBLED_DEEPSLATE:Blocks.DEEPSLATE);
				c.put(x,top+1,z,rubble>.27?Blocks.MOSSY_COBBLESTONE:Blocks.TUFF);
			}
		// Carved pillars split the view beyond the walkway. Amber seams
		// light the bottoms of the fractures without live fluid at a chunk edge.
		spire(c,15,5,45);
		spire(c,20,16,46);
		spire(c,17,18,43);
		spire(c,20,7,44);
		for (int x=13;x<=22;x++) {
			int depth=Math.min(x-13,22-x);
			for (int z:new int[]{11,14}) {
				int arch=depth>=3?44:depth==2?43:depth==1?42:39;
				c.box(x,arch,z,x,44,z,Blocks.COBBLESTONE);
				c.put(x,45,z,(x==14 || x==21 || x==17 && z==14)?Blocks.MOSSY_COBBLESTONE:Blocks.COBBLESTONE);
				if (depth<3) c.put(x,arch,z,Blocks.MOSSY_STONE_BRICKS);
				if (depth==0) c.box(x,37,z,x,39,z,Blocks.COBBLED_DEEPSLATE);
			}
		}
		for (int x:new int[]{12,23}) {
			c.box(x,45,10,x,45,14,Blocks.TUFF_BRICKS);
			c.box(x,46,10,x,48,14,Blocks.AIR);
			c.put(x,46,13,Blocks.LANTERN);
		}
		// A level strip between the ribs leads west to an iron-banded ladder.
		c.box(13,37,12,22,37,13,Blocks.TUFF);
		c.box(13,38,12,22,44,13,Blocks.AIR);
		c.box(12,37,12,12,45,12,Blocks.STONE_BRICKS);
		for (int y=38;y<=45;y++)
			c.state(13,y,12,Blocks.LADDER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.EAST));
		c.put(14,37,13,Blocks.OCHRE_FROGLIGHT);
		c.put(21,37,12,Blocks.OCHRE_FROGLIGHT);
		c.put(20,43,15,Blocks.COBWEB);
		// Rock shelves break up the vertical cuts beneath the road.
		for (int x:new int[]{13,22}) for (int z=3;z<=20;z++) {
			if (z>=9 && z<=14) continue;
			double band=noise(x+8,z-14,5);
			int high=40+(int)Math.round(band*3);
			c.box(x,37,z,x,high,z,band>.32 ? Blocks.ANDESITE : Blocks.TUFF);
			c.put(x,high+1,z,band>0 ? Blocks.MOSSY_COBBLESTONE_SLAB : Blocks.TUFF_SLAB);
			if (band<-.28) c.box(x,47,z,x,52,z,Blocks.COBBLED_DEEPSLATE);
		}
	}

	private static void spire(KingdomCanvas c,int x,int z,int y) {
		c.box(x,37,z,x,y,z,Blocks.BASALT);
		c.box(x-1,37,z,x-1,y-4,z,Blocks.COBBLED_DEEPSLATE);
		c.box(x,37,z+1,x,y-3,z+1,Blocks.TUFF);
		c.put(x-1,y-4,z,Blocks.OCHRE_FROGLIGHT);
		c.put(x,y-3,z+1,Blocks.RAW_COPPER_BLOCK);
		c.put(x,y+1,z,Blocks.COBBLED_DEEPSLATE_WALL);
	}
}
