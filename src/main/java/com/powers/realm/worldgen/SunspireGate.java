package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

/** The low river gate has one cart arch and two footways. Stairs in the two guardrooms
 * double back under the sentry walk, leaving the view of the city open over the parapet. */
final class SunspireGate {
	private SunspireGate() {}

	static void paint(KingdomLot wall) {
		for (int s : CrownLandmarks.SIDES) {
			if (!wall.near(27*s,232,218*s,239)) continue;
			for (int d=27;d<=218;d++) {
				if (Math.abs(d-79)<=9 || Math.abs(d-157)<=9 || !wall.near(s*d,232,s*d,239)) continue;
				int offset=Math.floorMod(d-32,12);
				int x=s*d;
				// Keep the embrasures and the dark slot under the coping open.
				if (offset!=6) {
					wall.box(x,3,234,x,4,234,Blocks.POLISHED_ANDESITE);
					wall.box(x,5,233,x,8,233,Blocks.STONE_BRICKS);
					wall.put(x,9,233,Blocks.SMOOTH_STONE);
				}
				wall.put(x,11,234,Blocks.POLISHED_ANDESITE);
				wall.put(x,13,234,Blocks.STONE_BRICKS);
				if (d%4<2) wall.put(x,14,234,Blocks.SMOOTH_STONE);
				if (offset==0) rib(wall.at(x,234,0));
			}
		}
		if (wall.near(-26,221,26,239)) gateway(wall.at(0,229,0));
	}

	private static void rib(KingdomLot p) {
		p.box(-1,1,0,1,3,3,Blocks.POLISHED_DIORITE);
		p.box(-1,4,0,1,12,1,Blocks.QUARTZ_BRICKS);
		p.box(0,2,2,0,14,2,Blocks.QUARTZ_PILLAR);
		p.box(0,13,0,0,15,1,Blocks.SMOOTH_QUARTZ);
		for (int s : CrownLandmarks.SIDES) {
			p.stair(s,4,3,Blocks.POLISHED_DIORITE_STAIRS,Direction.NORTH);
			p.stair(s,5,2,Blocks.QUARTZ_STAIRS,Direction.NORTH);
			p.corbel(s,11,2,Blocks.QUARTZ_STAIRS,Direction.NORTH);
			p.put(s,12,2,Blocks.SMOOTH_QUARTZ);
			p.stair(s,13,1,Blocks.QUARTZ_STAIRS,s<0 ? Direction.EAST : Direction.WEST);
		}
		p.box(0,1,3,0,4,3,Blocks.QUARTZ_BRICKS);
		p.stair(0,5,3,Blocks.QUARTZ_STAIRS,Direction.NORTH);
		p.put(0,12,3,Blocks.CHISELED_QUARTZ_BLOCK);
		p.put(0,15,2,Blocks.QUARTZ_SLAB);
		p.box(0,16,0,0,16,1,Blocks.QUARTZ_SLAB);
	}

	private static void gateway(KingdomLot p) {
		// This replaces the first eight blocks of each standard curtain.
		p.box(-26,1,-6,26,16,6,Blocks.AIR);
		p.box(-26,11,-6,26,11,6,Blocks.STONE_BRICKS);
		p.box(-26,12,-6,26,12,6,Blocks.POLISHED_ANDESITE);
		for (int s : CrownLandmarks.SIDES) {
			p.box(7*s,1,-6,10*s,10,6,Blocks.STONE_BRICKS);
			p.box(16*s,1,-6,17*s,10,6,Blocks.STONE_BRICKS);
			p.box(16*s,0,-6,26*s,0,6,Blocks.POLISHED_ANDESITE);
			p.box(26*s,1,-6,26*s,10,6,Blocks.STONE_BRICKS);
			p.box(26*s,1,-1,26*s,5,1,Blocks.AIR);
			p.box(16*s,1,-1,17*s,4,1,Blocks.AIR);
			for (int z : new int[]{-4,4}) {
				p.box(6*s,1,z,6*s,7,z,Blocks.STRIPPED_DARK_OAK_WOOD);
				p.corbel(5*s,7,z,Blocks.DARK_OAK_STAIRS,s<0 ? Direction.WEST : Direction.EAST);
				p.box(5*s,6,z,5*s,6,z,Blocks.IRON_CHAIN);
				p.hanging(5*s,5,z);
			}
		}
		for (int turn=0;turn<4;turn+=2) {
			var face=p.at(0,0,turn);
			arch(face,6,10);
			for (int s : CrownLandmarks.SIDES) {
				arch(face.at(13*s,0,0),2,7);
				face.box(18*s,1,6,25*s,10,6,Blocks.STONE_BRICKS);
				for (int x : new int[]{19,22,23}) {
					face.box(x*s,4,6,x*s,7,6,Blocks.IRON_BARS);
					face.put(x*s,3,7,Blocks.POLISHED_ANDESITE_SLAB);
				}
				for (int d : new int[]{8,17,25}) rib(face.at(s*d,6,0));
			}
			parapet(face);
		}
		for (int s : CrownLandmarks.SIDES) guardroom(p,s);
		// Recessed portcullis, hauled up clear of the carriageway.
		p.box(-6,8,3,6,8,3,Blocks.DARK_OAK_WOOD);
		for (int x=-4;x<=4;x+=2) p.box(x,7,3,x,7,3,Blocks.IRON_BARS);
		p.put(0,11,8,Blocks.GOLD_BLOCK);
		p.put(0,12,8,Blocks.CHISELED_QUARTZ_BLOCK);
		p.put(0,13,8,Blocks.QUARTZ_SLAB);
	}

	private static void arch(KingdomLot p,int width,int height) {
		for (int x=-width;x<=width;x++) {
			int spring=height-Math.max(0,Math.abs(x)-width/2);
			p.box(x,spring,0,x,10,6,Blocks.STONE_BRICKS);
			p.box(x,spring,6,x,spring+1,7,Blocks.SMOOTH_STONE);
			if (Math.abs(x)>width/2) {
				Direction out=x<0 ? Direction.WEST : Direction.EAST;
				p.corbel(x,spring-1,7,Blocks.POLISHED_ANDESITE_STAIRS,out);
				p.corbel(x,spring-1,5,Blocks.STONE_BRICK_STAIRS,out);
			}
		}
		p.put(0,height,7,Blocks.CHISELED_QUARTZ_BLOCK);
	}

	private static void parapet(KingdomLot p) {
		for (int x=-26;x<=26;x++) {
			p.put(x,12,7,Blocks.SMOOTH_STONE);
			p.put(x,13,6,Blocks.STONE_BRICKS);
			if (Math.abs(x)%4<2) {
				p.corbel(x,11,7,Blocks.POLISHED_ANDESITE_STAIRS,Direction.NORTH);
				p.box(x,14,6,x,15,6,Blocks.POLISHED_ANDESITE);
				p.put(x,16,6,Blocks.STONE_BRICK_SLAB);
			} else p.put(x,14,6,Blocks.SMOOTH_STONE_SLAB);
		}
		for (int s : CrownLandmarks.SIDES) for (int d : new int[]{8,17,25}) {
			p.box(d*s,15,6,d*s,15,7,Blocks.SMOOTH_QUARTZ);
			p.put(d*s,16,7,Blocks.LANTERN);
			p.put(d*s,16,6,Blocks.QUARTZ_SLAB);
		}
	}

	private static void guardroom(KingdomLot p,int s) {
		p.box(19*s,6,2,23*s,6,3,Blocks.SPRUCE_PLANKS);
		for (int x=0;x<=1;x++) for (int i=0;i<6;i++) {
			p.stair((22+x)*s,1+i,i-4,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
			p.stair((19+x)*s,7+i,1-i,Blocks.SPRUCE_STAIRS,Direction.NORTH);
			if (i>=2) p.box((19+x)*s,8+i,1-i,(19+x)*s,9+i,1-i,Blocks.AIR);
		}
		p.box(21*s,1,-4,21*s,10,1,Blocks.STRIPPED_SPRUCE_WOOD);
		p.box(21*s,10,-4,21*s,10,4,Blocks.SPRUCE_WOOD);
		p.hanging(21*s,9,3);
		p.put(18*s,1,4,Blocks.BARREL);
		p.put(18*s,2,4,Blocks.LANTERN);
		p.put(19*s,1,4,s<0 ? Blocks.FLETCHING_TABLE : Blocks.CARTOGRAPHY_TABLE);
		p.put(25*s,1,-4,Blocks.CRAFTING_TABLE);
		p.put(25*s,2,-4,Blocks.LANTERN);
	}
}
