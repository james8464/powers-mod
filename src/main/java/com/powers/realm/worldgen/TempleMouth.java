package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.CHISELED_QUARTZ_BLOCK;
import static net.minecraft.world.level.block.Blocks.CHISELED_STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.CONCRETE;
import static net.minecraft.world.level.block.Blocks.CUT_COPPER;
import static net.minecraft.world.level.block.Blocks.HANGING_ROOTS;
import static net.minecraft.world.level.block.Blocks.LODESTONE;
import static net.minecraft.world.level.block.Blocks.MOSSY_STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.MOSS_BLOCK;
import static net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE;
import static net.minecraft.world.level.block.Blocks.POLISHED_DIORITE;
import static net.minecraft.world.level.block.Blocks.QUARTZ_BRICKS;
import static net.minecraft.world.level.block.Blocks.QUARTZ_PILLAR;
import static net.minecraft.world.level.block.Blocks.QUARTZ_SLAB;
import static net.minecraft.world.level.block.Blocks.SEA_LANTERN;
import static net.minecraft.world.level.block.Blocks.SMOOTH_QUARTZ;
import static net.minecraft.world.level.block.Blocks.SMOOTH_QUARTZ_STAIRS;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.STONE_BRICK_SLAB;
import static net.minecraft.world.level.block.Blocks.STONE_BRICK_STAIRS;
import static net.minecraft.world.level.block.Blocks.VINE;

/** Four small windows in the old lintel, between the two lamp piers.
 * Their colours are visible from the broken compass down in the pass. */
final class TempleMouth {
	private static final Block[] WINDOWS={STAINED_GLASS.cyan(),STAINED_GLASS.red(),
			STAINED_GLASS.red(),STAINED_GLASS.lime()};
	private static final Block[] ENAMEL={CONCRETE.cyan(),CONCRETE.red(),CONCRETE.red(),CONCRETE.lime()};
	private static final int[] KEYS={-9,-4,4,9};

	private TempleMouth() {}

	static void paint(KingdomCanvas c) {
		if (c.near(-5,100,5,108)) compass(c);
		if (!c.near(-18,48,18,66)) return;
		shroud(c,-12,59);
		shroud(c,10,64);
		c.box(-14,0,48,14,17,48,QUARTZ_BRICKS);
		c.box(-3,1,48,3,9,48,AIR);
		c.box(-4,0,48,4,0,53,SMOOTH_QUARTZ);
		c.box(-3,0,49,3,0,49,POLISHED_DIORITE);
		c.box(-13,10,49,13,16,49,SMOOTH_QUARTZ);
		c.box(-10,10,50,10,10,50,CHISELED_QUARTZ_BLOCK);
		c.box(-10,11,50,10,11,50,QUARTZ_BRICKS);
		for (int i=0;i<WINDOWS.length;i++) {
			int x=KEYS[i];
			c.box(x-1,13,49,x+1,14,49,SEA_LANTERN);
			c.box(x-1,13,50,x+1,14,50,WINDOWS[i]);
			c.box(x-1,12,50,x+1,12,50,ENAMEL[i]);
			for (int side:new int[]{-2,2}) c.box(x+side,12,50,x+side,15,50,QUARTZ_PILLAR);
			for (int i2=-1;i2<=1;i2++) c.stair(x+i2,15,50,SMOOTH_QUARTZ_STAIRS,Direction.NORTH);
		}
		c.box(-1,12,50,1,15,50,QUARTZ_BRICKS);
		c.box(0,12,51,0,15,51,CHISELED_QUARTZ_BLOCK);
		c.box(-13,16,50,13,16,51,SMOOTH_QUARTZ);
		c.box(-14,17,49,14,17,52,QUARTZ_BRICKS);
		for (int x=-14;x<=14;x++) {
			int h=18+(14-Math.abs(x))/4;
			c.box(x,18,48,x,h,51,Math.abs(x)%4==2?QUARTZ_PILLAR:SMOOTH_QUARTZ);
			c.put(x,h,52,QUARTZ_SLAB);
			c.put(x,h+1,51,STONE_BRICK_SLAB);
		}
		for (int s:new int[]{-1,1}) {
			pier(c,s);
			for (int a=13;a<=18;a++) {
				int x=a*s;
				int h=12-(a-13)*2+hash(x,49)%3;
				c.box(x,0,48,x,h,49,STONE_BRICKS);
				c.box(x,0,50,x,h/2,50,MOSSY_STONE_BRICKS);
				c.stair(x,h/2+1,50,STONE_BRICK_STAIRS,Direction.NORTH);
				if (a<16) c.box(x,1,51,x,3,51,POLISHED_ANDESITE);
			}
			for (int z=51;z<=53;z++) c.put(s*4,0,z,z==52?OCHRE_FROGLIGHT:CHISELED_QUARTZ_BLOCK);
		}
	}

	private static void shroud(KingdomCanvas c,int x,int z) {
		int foot=LastMountain.approach(x,z);
		c.box(x,foot-1,z,x,foot+1,z,CHISELED_QUARTZ_BLOCK);
		c.box(x,foot+2,z,x,30,z,QUARTZ_PILLAR);
		for (Direction side:Direction.Plane.HORIZONTAL) {
			int a=x+side.getStepX(),b=z+side.getStepZ();
			int base=LastMountain.approach(a,b);
			c.put(a,base,b,MOSS_BLOCK);
			c.stair(a,base+1,b,SMOOTH_QUARTZ_STAIRS,side.getOpposite());
			var vine=VINE.defaultBlockState().setValue(switch (side.getOpposite()) {
				case NORTH -> BlockStateProperties.NORTH;
				case EAST -> BlockStateProperties.EAST;
				case WEST -> BlockStateProperties.WEST;
				default -> BlockStateProperties.SOUTH;
			},true);
			int first=Math.max(foot+2,base+2);
			for (int y=first;y<=24;y++) c.state(a,y,b,vine);
		}
	}

	private static void pier(KingdomCanvas c,int s) {
		c.box(s*4,1,49,s*5,9,49,QUARTZ_PILLAR);
		c.box(s*4,1,50,s*4,9,50,SMOOTH_QUARTZ);
		c.box(s*6,1,49,s*10,9,49,QUARTZ_BRICKS);
		for (int y=2;y<=8;y+=3) {
			c.box(s*7,y,49,s*9,y,49,CHISELED_STONE_BRICKS);
			c.put(s*8,y,49,OCHRE_FROGLIGHT);
			c.put(s*8,y,50,STAINED_GLASS.yellow());
			c.box(s*7,y-1,50,s*9,y-1,50,QUARTZ_SLAB);
		}
		c.box(s*11,0,49,s*13,16,51,SMOOTH_QUARTZ);
		c.box(s*11,0,52,s*13,2,53,POLISHED_DIORITE);
		c.box(s*11,3,52,s*13,14,52,QUARTZ_PILLAR);
		c.box(s*12,4,52,s*12,13,52,CHISELED_QUARTZ_BLOCK);
		c.box(s*11,15,52,s*13,15,53,QUARTZ_BRICKS);
		c.box(s*10,16,52,s*14,16,53,SMOOTH_QUARTZ);
		c.box(s*5,0,51,s*10,1,51,SMOOTH_QUARTZ);
		c.box(s*5,2,51,s*10,2,51,QUARTZ_SLAB);
		c.box(s*6,1,52,s*7,1,52,CHISELED_QUARTZ_BLOCK);
		c.box(s*6,2,52,s*7,2,52,OCHRE_FROGLIGHT);
		c.box(s*6,3,52,s*7,3,52,QUARTZ_SLAB);
	}

	private static void compass(KingdomCanvas c) {
		for (int x=-3;x<=3;x++) for (int z=-3;z<=3;z++) {
			int d=Math.abs(x)+Math.abs(z);
			if (d>3 || d==3 && x*z!=0 && x<0) continue;
			Block stone=d==3?MOSSY_STONE_BRICKS:d==2?STONE_BRICKS:CUT_COPPER.waxed().exposed();
			if (z==0 || x==0) stone=d==3?CHISELED_STONE_BRICKS:SMOOTH_QUARTZ;
			c.put(x,-12,z+104,stone);
		}
		c.put(0,-12,102,OCHRE_FROGLIGHT);
		c.put(0,-12,104,LODESTONE);
	}

	static void lichen(KingdomCanvas c,int x,int y,int z,int seed,int room) {
		if (seed%5!=0) return;
		c.put(x,y,z,MOSS_BLOCK);
		if (seed%3!=0) {
			c.put(x,y-1,z,HANGING_ROOTS);
			return;
		}
		int length=Math.min(room,3+seed/37%16);
		for (int i=1;i<length;i++) c.put(x,y-i,z,Blocks.CAVE_VINES_PLANT);
		c.state(x,y-length,z,Blocks.CAVE_VINES.defaultBlockState().setValue(BlockStateProperties.AGE_25,25)
				.setValue(BlockStateProperties.BERRIES,seed%7==0));
	}
}
