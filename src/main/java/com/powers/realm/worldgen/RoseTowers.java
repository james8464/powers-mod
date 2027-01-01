package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The tall pilot light faces the harbour. Its lower twin watches the pass. */
final class RoseTowers {
	private static final Block ASHLAR=Blocks.STONE_BRICKS;
	private static final Block TRIM=Blocks.POLISHED_DIORITE;
	private static final Block STEP=Blocks.STONE_BRICK_STAIRS;
	private static final Block RAFTER=Blocks.STRIPPED_DARK_OAK_WOOD;
	private static final int[] SIDES={-1,1};

	static void paint(KingdomLot hall) {
		for (int s:SIDES) {
			KingdomLot p=hall.at(s*16,15,0);
			if (!p.near(-5,-5,5,5)) continue;
			int top=s<0 ? 32 : 42;
			shell(p,top);
			for (int turn=0;turn<4;turn++) face(p.at(0,0,turn),top);
			stairs(p,s,top);
			if (s==1) pennant(p,top);
		}
	}

	// A split tail turns back over the main ridge. Keep it within the tower plot.
	private static void pennant(KingdomLot p,int y) {
		p.box(2,y+1,-4,2,y+2,-4,Blocks.CHISELED_STONE_BRICKS);
		p.box(2,y+3,-4,2,y+13,-4,Blocks.DARK_OAK_FENCE);
		y+=4;
		p.put(2,y+10,-4,Blocks.GOLD_BLOCK);
		p.box(1,y+5,-4,1,y+8,-4,Blocks.WOOL.white());
		p.box(-1,y+5,-4,0,y+8,-4,Blocks.WOOL.pink());
		p.box(-3,y+4,-3,-1,y+7,-3,Blocks.WOOL.pink());
		p.box(-5,y+7,-4,-3,y+7,-4,Blocks.WOOL.white());
		p.box(-4,y+4,-4,-3,y+5,-4,Blocks.WOOL.pink());
		p.put(-5,y+4,-4,Blocks.WOOL.pink());
		p.put(-2,y+6,-3,Blocks.WOOL.white());
	}

	private static void shell(KingdomLot p,int top) {
		for (int x=-5;x<=5;x++) for (int z=-5;z<=5;z++) {
			int span=Math.max(Math.abs(x),Math.abs(z)),sum=Math.abs(x)+Math.abs(z);
			if (sum>7) continue;
			if (sum==7 || span==5) {
				p.put(x,top-1,z,ASHLAR);
				p.put(x,top,z,TRIM);
				p.put(x,top+1,z,ASHLAR);
				if (sum==7 || sum==5 && span==5) {
					p.put(x,top+2,z,TRIM);
					p.put(x,top+3,z,Blocks.SMOOTH_STONE_SLAB);
				}
				continue;
			}
			p.box(x,0,z,x,3,z,Blocks.TUFF_BRICKS);
			p.box(x,4,z,x,11,z,ASHLAR);
			p.put(x,12,z,Blocks.POLISHED_ANDESITE);
			if (span<4 && sum<6) {
				p.box(x,13,z,x,top,z,Blocks.AIR);
				continue;
			}
			p.box(x,13,z,x,top-1,z,ASHLAR);
			p.put(x,top,z,Blocks.SMOOTH_STONE);
			for (int y=12;y<top;y+=10) {
				p.put(x,y,z,TRIM);
				p.put(x,y-1,z,Blocks.POLISHED_ANDESITE);
				if (sum==6) p.put(x,y+1,z,Blocks.CHISELED_STONE_BRICKS);
			}
			if (sum==6 && span==3) {
				p.box(x,4,z,x,10,z,Blocks.ANDESITE);
				p.put(x,top+1,z,Blocks.CHISELED_STONE_BRICKS);
				p.put(x,top+2,z,Blocks.LANTERN);
			}
		}
	}

	// Each lancet is inset behind two ribs and a shallow pointed hood.
	private static void face(KingdomLot f,int top) {
		for (int y=2;y<top;y+=10) {
			f.box(-1,y+2,4,1,y+6,4,Blocks.POLISHED_ANDESITE);
			f.box(0,y+2,4,0,y+6,4,Blocks.STAINED_GLASS.pink());
			f.put(0,y+5,4,Blocks.SEA_LANTERN);
			f.put(0,y+7,4,TRIM);
			f.put(0,y+1,5,Blocks.STONE_BRICK_SLAB);
			for (int s:SIDES) {
				f.box(2*s,y,5,2*s,y+6,5,y==2 ? Blocks.TUFF_BRICKS : ASHLAR);
				f.stair(2*s,y+7,5,STEP,Direction.NORTH);
				f.corbel(s,y+6,5,STEP,s<0 ? Direction.WEST : Direction.EAST);
				f.put(s,y+7,5,ASHLAR);
			}
			f.put(0,y+8,5,Blocks.CHISELED_STONE_BRICKS);
			for (int x=-1;x<=1;x++) f.corbel(x,y+7,5,STEP,Direction.NORTH);
		}
		for (int s:SIDES) f.box(s*2,0,5,s*2,1,5,Blocks.POLISHED_TUFF);
		for (int x=-2;x<=2;x++) f.corbel(x,top-2,5,STEP,Direction.NORTH);
	}

	private static void stairs(KingdomLot p,int s,int top) {
		// Recess the diagonal cheek where the gate walk meets the first landing.
		p.box(-5*s,13,-4,-5*s,16,0,Blocks.AIR);
		p.box(-5*s,12,-4,-5*s,12,0,ASHLAR);
		p.box(-5*s,12,1,-3*s,12,3,ASHLAR);
		p.box(-5*s,13,1,-3*s,16,2,Blocks.AIR);
		p.box(-3*s,13,3,-3*s,16,3,Blocks.AIR);
		p.box(-4*s,13,0,-4*s,16,0,RAFTER);
		p.box(-4*s,16,1,-4*s,16,2,RAFTER);
		p.box(-4*s,13,3,-4*s,16,3,ASHLAR);
		p.box(-3*s,13,4,-3*s,16,4,ASHLAR);
		p.box(0,13,-2,0,top,2,RAFTER);
		// The inner cheek starts above the gallery door to leave four blocks of clearance.
		for (int side:SIDES) {
			int sill=side==-s ? 17 : 13;
			p.box(3*side,sill,-2,3*side,top-1,2,Blocks.POLISHED_ANDESITE);
			for (int y=22;y<top;y+=10) {
				p.box(3*side,y,-2,3*side,y,2,RAFTER);
				p.box(3*side,Math.max(sill,y-6),0,3*side,y-2,0,Blocks.GLASS);
			}
		}
		for (int y=12;y<top;y+=5) {
			int run=(y-12)%10==0 ? -1 : 1;
			p.box(-2,y+5,3*run,2,y+5,3*run,Blocks.SPRUCE_PLANKS);
			p.put(0,y+3,2*run,Blocks.SHROOMLIGHT);
			for (int i=1;i<=5;i++) for (int w=1;w<=2;w++) {
				int x=w*s*run,z=(i-3)*run;
				p.put(x,y+i-1,z,RAFTER);
				p.stair(x,y+i,z,Blocks.SPRUCE_STAIRS,run<0 ? Direction.NORTH : Direction.SOUTH);
			}
		}
		p.box(-3,top,-2,-3,top,2,ASHLAR);
		p.box(3,top,-2,3,top,2,ASHLAR);
		p.box(-2,top,-3,2,top,-3,ASHLAR);
		p.box(-s,top,-2,-2*s,top,2,Blocks.SPRUCE_PLANKS);
		for (int x=-2;x<=2;x++) p.stair(x,top+1,4,STEP,Direction.SOUTH);
		p.box(0,top+1,-2,0,top+1,2,Blocks.DARK_OAK_FENCE);
	}
}
