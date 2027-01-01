package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import static net.minecraft.world.level.block.Blocks.ACACIA_DOOR;
import static net.minecraft.world.level.block.Blocks.ACACIA_PLANKS;
import static net.minecraft.world.level.block.Blocks.ACACIA_SLAB;
import static net.minecraft.world.level.block.Blocks.ACACIA_STAIRS;
import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.AZALEA_LEAVES;
import static net.minecraft.world.level.block.Blocks.BRICKS;
import static net.minecraft.world.level.block.Blocks.CARPET;
import static net.minecraft.world.level.block.Blocks.CHISELED_RED_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.CUT_COPPER;
import static net.minecraft.world.level.block.Blocks.CUT_RED_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_STAIRS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_TRAPDOOR;
import static net.minecraft.world.level.block.Blocks.GLASS;
import static net.minecraft.world.level.block.Blocks.GLAZED_TERRACOTTA;
import static net.minecraft.world.level.block.Blocks.GOLD_BLOCK;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.OAK_FENCE;
import static net.minecraft.world.level.block.Blocks.OAK_LEAVES;
import static net.minecraft.world.level.block.Blocks.OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.POLISHED_DIORITE;
import static net.minecraft.world.level.block.Blocks.POLISHED_GRANITE;
import static net.minecraft.world.level.block.Blocks.QUARTZ_PILLAR;
import static net.minecraft.world.level.block.Blocks.RED_NETHER_BRICKS;
import static net.minecraft.world.level.block.Blocks.RED_NETHER_BRICK_SLAB;
import static net.minecraft.world.level.block.Blocks.RED_NETHER_BRICK_STAIRS;
import static net.minecraft.world.level.block.Blocks.SMOOTH_QUARTZ;
import static net.minecraft.world.level.block.Blocks.SMOOTH_QUARTZ_SLAB;
import static net.minecraft.world.level.block.Blocks.SMOOTH_QUARTZ_STAIRS;
import static net.minecraft.world.level.block.Blocks.SMOOTH_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_STAIRS;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.STRIPPED_ACACIA_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_SPRUCE_WOOD;
import static net.minecraft.world.level.block.Blocks.VINE;
import static net.minecraft.world.level.block.Blocks.WALL_TORCH;

/** Coppercross council hall. The feast downstairs is still laid. Upstairs somebody
 * pulled every drawer, even the ones in the bedchamber, and left the ledger stand bare. */
final class WardenHouse {
	static final Block TIMBER=STRIPPED_DARK_OAK_WOOD, WHITE=SMOOTH_QUARTZ;
	static final Block AMBER=STAINED_GLASS.orange(), LIGHT=OCHRE_FROGLIGHT;
	static final Block CLOTH=CARPET.orange();
	private static final int[] SIDES={-1,1};

	private WardenHouse() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-16,-14,16,14)) return;
		var hall=new KingdomLot(c,0,0,0);
		c.box(-13,0,-10,12,0,9,OAK_PLANKS);
		c.box(-12,1,-9,11,17,8,AIR);
		c.box(-12,12,-9,11,12,8,SPRUCE_PLANKS);
		c.box(-12,18,-9,11,18,8,OAK_PLANKS);
		// The facade is even so the paired doors face straight down the aisle.
		for (int s:SIDES) {
			var end=s>0 ? hall.at(0,9,0) : hall.at(-1,-10,2);
			wall(end,-13,12);
			for (int u:new int[]{-13,-7,6,12}) pier(end,u);
			for (int u:new int[]{-11,8}) lights(end,u);
			var flank=s>0 ? hall.at(12,-1,3) : hall.at(-13,0,1);
			wall(flank,-10,9);
			for (int u:new int[]{-8,-3,2,7}) lights(flank,u);
			for (int u:new int[]{-10,-5,0,5,9}) pier(flank,u);
		}
		amberWindow(c,hall);
		roof(c);
		porch(c,hall);
		SealHouse.doorstep(hall);
		WardenRooms.paint(c,hall);
	}

	private static void wall(KingdomLot side,int a,int b) {
		if (!side.near(a,0,b,2)) return;
		side.box(a,0,0,b,1,0,POLISHED_GRANITE);
		side.box(a,2,0,b,17,0,OAK_PLANKS);
		for (int y:new int[]{6,12,17}) {
			side.box(a,y,0,b,y,0,TIMBER);
			side.box(a,y,1,b,y,1,y==17 ? DARK_OAK_PLANKS : ACACIA_SLAB);
		}
	}

	private static void pier(KingdomLot side,int u) {
		side.box(u,0,1,u,1,1,POLISHED_DIORITE);
		side.box(u,2,1,u,16,1,QUARTZ_PILLAR);
		for (int y:new int[]{2,6,12,16}) side.put(u,y,1,WHITE);
		side.corbel(u,16,2,SMOOTH_QUARTZ_STAIRS,Direction.NORTH);
		side.put(u,17,1,STRIPPED_OAK_WOOD);
	}

	private static void lights(KingdomLot side,int u) {
		if (!side.near(u-1,0,u+2,1)) return;
		for (int y:new int[]{2,8,14}) {
			for (int x=u;x<=u+1;x++) {
				side.box(x,y,0,x,y+1,0,GLASS);
				side.put(x,y+2,0,y==8 ? AMBER : STAINED_GLASS.yellow());
				side.put(x,y-1,1,SMOOTH_QUARTZ_SLAB);
				side.corbel(x,y+3,1,SPRUCE_STAIRS,x==u ? Direction.WEST : Direction.EAST);
			}
			side.shutter(u-1,y,1,DARK_OAK_TRAPDOOR);
			side.shutter(u+2,y,1,DARK_OAK_TRAPDOOR);
		}
	}

	// A fan of honey glass over the end of the table. The mullions continue past the gallery.
	private static void amberWindow(KingdomCanvas c,KingdomLot h) {
		if (!c.near(-6,-11,5,-8)) return;
		for (int x=-6;x<=5;x++) {
			int a=radius(x), top=11-Math.max(0,a-1);
			c.box(x,1,-10,x,11,-10,STRIPPED_SPRUCE_WOOD);
			c.box(x,2,-11,x,11,-11,AIR);
			if (a<5) {
				for (int y=2;y<=top;y++) {
					Block pane=y==top || y==6 || a==2 && y<7 ? TIMBER
							: y==top-1 || a==4 ? AMBER : STAINED_GLASS.yellow();
					if (y>=7 && a+Math.abs(9-y)==2) pane=LIGHT;
					c.put(x,y,-10,pane);
				}
				c.put(x,top,-11,CUT_RED_SANDSTONE);
				c.put(x,1,-11,WHITE);
			}
			if (a==0 || a==3) c.box(x,14,-10,x,16,-10,AMBER);
		}
		for (int x:new int[]{-6,5}) {
			c.box(x,1,-9,x,11,-9,TIMBER);
			h.corbel(x,10,-8,DARK_OAK_STAIRS,Direction.NORTH);
		}
	}

	static int radius(int n) { return n<0 ? -1-n : n; }

	// Cross-gable roof. The taller east-west ridge carries the rain past the porch.
	private static void roof(KingdomCanvas c) {
		for (int z=Math.max(-12,c.minZ);z<=Math.min(11,c.minZ+15);z++) {
			int r=radius(z), y=27-Math.min(10,r);
			for (int x=Math.max(-15,c.minX);x<=Math.min(14,c.minX+15);x++) {
				int u=radius(x);
				if (z>=0 && u<=6 && 26-u>y) continue;
				if (u==12 && y>18) {
					c.box(x,18,z,x,y-1,z,r==2 || r==7 ? TIMBER : OAK_PLANKS);
					if (r<=1) c.box(x,20,z,x,23,z,AMBER);
				}
				c.put(x,y-1,z,u>=13 || r>=10 ? DARK_OAK_PLANKS : ACACIA_PLANKS);
				if (r==0) c.put(x,y,z,RED_NETHER_BRICKS);
				else c.stair(x,y,z,u==14 ? RED_NETHER_BRICK_STAIRS : ACACIA_STAIRS,
						z<0 ? Direction.SOUTH : Direction.NORTH);
			}
		}
		c.box(-15,28,-1,14,28,0,ACACIA_SLAB);
		for (int x=-7;x<=6;x++) {
			int r=radius(x), y=26-r;
			for (int z=r+1;z<=13;z++) {
				if (z==11) c.box(x,18,z,x,y-1,z,r==5 ? TIMBER : STRIPPED_ACACIA_WOOD);
				c.put(x,y-1,z,z==13 || r==6 ? DARK_OAK_PLANKS : ACACIA_PLANKS);
				c.stair(x,y,z,z==13 ? RED_NETHER_BRICK_STAIRS : ACACIA_STAIRS,
						x<0 ? Direction.EAST : Direction.WEST);
			}
		}
		// Brass weather vane above the gable, with the broad end toward the harbour.
		c.box(-1,27,11,0,27,11,RED_NETHER_BRICK_SLAB);
		c.box(0,27,11,0,29,11,OAK_FENCE);
		c.box(-2,29,11,1,29,11,CUT_COPPER.waxed().exposed());
		c.put(1,30,11,CUT_COPPER.waxed().exposed());
		c.put(-2,30,11,GOLD_BLOCK);
	}

	private static void porch(KingdomCanvas c,KingdomLot h) {
		// The south road meets the apron flush. A band of light leads to the paired doors.
		c.box(-7,1,10,6,2,14,AIR);
		c.box(-7,0,10,6,0,14,POLISHED_GRANITE);
		c.box(-5,0,10,4,0,14,SMOOTH_SANDSTONE);
		c.box(-2,0,9,1,0,14,CUT_RED_SANDSTONE);
		c.box(-6,1,10,5,17,11,STRIPPED_ACACIA_WOOD);
		c.box(-4,1,11,3,6,11,BRICKS);
		c.box(-2,1,9,1,4,10,AIR);
		c.box(-5,6,10,4,6,11,TIMBER);
		// The two deep bays above the door belong to the gallery and the warden's room.
		c.box(-4,7,9,3,11,10,AIR);
		c.box(-4,12,9,3,12,10,SPRUCE_PLANKS);
		c.box(-4,13,9,3,17,10,AIR);
		c.box(-6,18,9,5,18,10,OAK_PLANKS);
		for (int x:new int[]{-6,5}) c.box(x,19,8,x,20,11,TIMBER);
		for (int x=-6;x<=5;x++) {
			int r=radius(x);
			int top=switch (r) { case 0,1 -> 10; case 2 -> 9; case 3 -> 8; default -> 6; };
			if (r<5) {
				c.put(x,top,12,RED_NETHER_BRICKS);
				c.stair(x,top+1,12,RED_NETHER_BRICK_STAIRS,x<0 ? Direction.EAST : Direction.WEST);
				if (r==4) c.box(x,1,12,x,top,12,RED_NETHER_BRICKS);
				if (r<4) {
					c.box(x,1,11,x,top-1,11,CUT_RED_SANDSTONE);
					c.box(x,Math.max(1,7-r),12,x,top-1,12,CUT_RED_SANDSTONE);
					if (r<=1) c.box(x,1,11,x,5,11,BRICKS);
					if (r==2) c.box(x,1,11,x,3,11,BRICKS);
				}
			}
			if (r==1 || r==2) {
				c.box(x,8,11,x,10,11,AMBER);
				c.box(x,14,11,x,16,11,GLASS);
				c.put(x,17-r+1,11,AMBER);
				c.put(x,13,12,SMOOTH_QUARTZ_SLAB);
			}
			if (r<5) c.put(x,12,12,r==0 ? CHISELED_RED_SANDSTONE : DARK_OAK_PLANKS);
			if (r==5) {
				c.box(x,0,12,x,2,12,WHITE);
				c.box(x,3,12,x,16,12,QUARTZ_PILLAR);
				c.box(x,17,12,x,19,12,WHITE);
				h.corbel(x,18,13,SMOOTH_QUARTZ_STAIRS,Direction.NORTH);
			}
			if (r==3 || r==4) c.box(x,10,12,x,17,12,r==3 ? TIMBER : ACACIA_PLANKS);
			// A quartered roundel over the shutters.
			if (r<=3) for (int y=18;y<=23;y++) {
				int band=r+Math.abs(21-y);
				if (band<=3) c.put(x,y,12,band==3 ? RED_NETHER_BRICKS : band==2 ? WHITE
						: y==21 ? LIGHT : GLAZED_TERRACOTTA.orange());
			}
		}
		for (int s:SIDES) {
			int x=s<0 ? -1 : 0;
			door(c,x,1,11,ACACIA_DOOR,Direction.NORTH,s<0 ? DoorHingeSide.LEFT : DoorHingeSide.RIGHT);
			c.put(x,3,11,LIGHT);
			c.put(x+s,3,11,AMBER);
			for (int z=12;z<=14;z++) c.put(x+2*s,0,z,z==13 ? LIGHT : CHISELED_RED_SANDSTONE);
			c.put(x+2*s,3,12,CHISELED_RED_SANDSTONE);
			h.workstation(x+2*s,3,13,WALL_TORCH);
			c.box(x+5*s,0,13,x+5*s,1,13,BRICKS);
			c.put(x+5*s,2,13,LANTERN);
			c.put(x+4*s,9,12,SPRUCE_PLANKS);
			h.hanging(x+4*s,8,12);
			c.box(x+3*s,13,10,x+3*s,16,10,TIMBER);
		}
		// Two wall torches and three higher lights recall the five lost night watches.
		for (int x:new int[]{-4,3}) {
			c.put(x,5,12,RED_NETHER_BRICKS);
			h.workstation(x,5,13,WALL_TORCH);
		}
		for (int x=-1;x<=0;x++) {
			c.put(x,5,12,RED_NETHER_BRICKS);
			c.put(x,6,13,DARK_OAK_PLANKS);
		}
		h.hanging(0,5,13);
		ivy(c,-7,11,3,10,Direction.NORTH);
		ivy(c,12,11,6,14,Direction.NORTH);
		ivy(c,-15,-5,2,9,Direction.EAST);
		ivy(c,14,4,9,15,Direction.WEST);
		ivy(c,-15,5,7,14,Direction.EAST);
	}

	private static void ivy(KingdomCanvas c,int x,int z,int low,int high,Direction face) {
		var vine=VINE.defaultBlockState().setValue(face==Direction.NORTH ? BlockStateProperties.NORTH
				: face==Direction.EAST ? BlockStateProperties.EAST : BlockStateProperties.WEST,true);
		for (int y=low;y<=high;y++) c.state(x,y,z,vine);
		int dx=face==Direction.NORTH ? (x<0 ? -1 : 1) : 0;
		int dz=face==Direction.NORTH ? 0 : 1;
		c.put(x+dx,high,z+dz,OAK_LEAVES);
		c.put(x+dx,high-1,z+dz,AZALEA_LEAVES);
		c.put(x,high+1,z,OAK_LEAVES);
	}

	static void door(KingdomCanvas c,int x,int y,int z,Block block,Direction facing,DoorHingeSide hinge) {
		var state=block.defaultBlockState().setValue(DoorBlock.FACING,facing).setValue(DoorBlock.HINGE,hinge);
		c.state(x,y,z,state);
		c.state(x,y+1,z,state.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER));
	}
}
