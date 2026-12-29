package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;

import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.BARREL;
import static net.minecraft.world.level.block.Blocks.BELL;
import static net.minecraft.world.level.block.Blocks.CHISELED_POLISHED_BLACKSTONE;
import static net.minecraft.world.level.block.Blocks.CUT_COPPER;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_SLAB;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_STAIRS;
import static net.minecraft.world.level.block.Blocks.FLOWER_POT;
import static net.minecraft.world.level.block.Blocks.GLASS;
import static net.minecraft.world.level.block.Blocks.GOLD_BLOCK;
import static net.minecraft.world.level.block.Blocks.GRAVEL;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.LECTERN;
import static net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS;
import static net.minecraft.world.level.block.Blocks.POTTED_FERN;
import static net.minecraft.world.level.block.Blocks.SEA_LANTERN;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.STRIPPED_DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.WALL_TORCH;

/** A quarantine ward cut into the clearing. Its only opening is the covered stair. */
final class GlassHouse {
	private GlassHouse() {}

	// The lip is at +1. Three clear courses rise directly off the gold sill.
	// A step through a half-vault always overlaps the next strip of glass.
	private static final int[] VAULT={11,11,11,11,10,10,9,8,7,6,4};
	private static final Block BRASS=CUT_COPPER.waxed().unaffected();
	private static final Block DARK=POLISHED_BLACKSTONE_BRICKS;
	private static final Block OAK=STRIPPED_DARK_OAK_WOOD;

	static void paint(KingdomCanvas raw) {
		if (!raw.near(-388,-385,-364,-361)) return;
		var c=new KingdomCanvas(raw.index,raw.minX+376,raw.minZ+373,
				(x,y,z,state)->raw.state(x-376,y+26,z-373,state));
		for(int x=Math.max(-10,c.minX);x<=Math.min(10,c.minX+15);x++) {
			for(int z=Math.max(-10,c.minZ);z<=Math.min(10,c.minZ+15);z++) {
				int r=(int)Math.round(Math.sqrt(x*x+z*z));
				if (r<=10) section(c,x,z,r);
			}
		}
		admission(c);
		dutyDesk(c);
	}

	private static void section(KingdomCanvas c,int x,int z,int r) {
		int dx=Math.abs(x),dz=Math.abs(z);
		if (r==10) {
			c.box(x,-5,z,x,1,z,GOLD_BLOCK);
			c.box(x,2,z,x,4,z,GLASS);
			return;
		}
		// The paired black footprints can be read from either side. No natural infection source.
		c.put(x,-5,z,dx==4 && z==-2 ? CHISELED_POLISHED_BLACKSTONE : GOLD_BLOCK);
		c.box(x,-4,z,x,0,z,AIR);
		if (r==0 || (dx+dz==1) || (r==8 && (dx==0 || dz==0) && z<0))
			c.put(x,-5,z,r==0 ? SEA_LANTERN : OCHRE_FROGLIGHT);
		if (dx==4 && (z==-1 || z==-3)) c.put(x,-5,z,DARK);
		int crown=VAULT[r],spring=VAULT[r+1];
		Block pane=dx+dz==0 ? STAINED_GLASS.yellow() : GLASS;
		c.box(x,spring,z,x,crown,z,pane);
	}

	private static void admission(KingdomCanvas c) {
		if (!c.near(-3,7,3,12)) return;
		var frame=new KingdomLot(c,0,0,0);
		for(int z=8;z<=12;z++) {
			int y=z-12;
			for(int x=-1;x<=1;x++) {
				c.box(x,-5,z,x,y-1,z,DARK);
				c.stair(x,y,z,POLISHED_BLACKSTONE_BRICK_STAIRS,Direction.SOUTH);
				c.box(x,y+1,z,x,y+3,z,AIR);
			}
			for(int side:new int[]{-2,2}) {
				c.box(side,-5,z,side,y,z,POLISHED_BLACKSTONE_BRICKS);
				c.box(side,y+1,z,side,1,z,z==8 || z==11 ? OAK : GOLD_BLOCK);
				c.put(side,y,z,z==9 || z==12 ? OCHRE_FROGLIGHT : BRASS);
			}
		}
		for(int x=-1;x<=1;x++) c.put(x,2,10,OAK);
		for (int side:new int[]{-1,1}) {
			int x=side*2;
			c.box(x,1,10,x,2,10,OAK);
			c.put(x,2,11,BRASS);
			c.put(x,3,11,LANTERN);
			c.put(x,1,12,DARK_OAK_SLAB);
			c.box(x,-4,7,x,-2,7,OAK);
			c.put(x,-1,7,CHISELED_POLISHED_BLACKSTONE);
			frame.corbel(x,-2,6,DARK_OAK_STAIRS,Direction.SOUTH);
			frame.at(x,7,2).workstation(0,-3,1,WALL_TORCH);
		}
		// A dark lintel from the chamber frames the only way out even after sunset.
		c.box(-2,-1,7,2,-1,7,OAK);
		c.box(-2,0,8,2,0,8,DARK_OAK_PLANKS);
		c.box(-2,1,9,2,1,9,OAK);
		c.put(0,-1,7,OCHRE_FROGLIGHT);
	}

	private static void dutyDesk(KingdomCanvas c) {
		if (!c.near(-6,9,6,12)) return;
		var desk=new KingdomLot(c,0,0,0);
		for(int side:new int[]{-1,1}) {
			c.box(side*3,0,10,side*5,0,11,POLISHED_ANDESITE);
			c.box(side*3,0,12,side*5,0,12,GRAVEL);
			c.put(side*4,1,10,DARK);
			c.put(side*5,1,10,BRASS);
		}
		desk.workstation(4,2,10,BELL);
		desk.workstation(-4,2,10,LECTERN);
		desk.workstation(-5,1,10,BARREL);
		c.put(-5,2,10,POTTED_FERN);
		c.put(5,2,10,FLOWER_POT);
	}
}
