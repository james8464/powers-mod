package com.powers.realm.worldgen;

import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** The first permanent roofs outside the Yellow pickets. Local to the lower camp. */
final class CampLane {
	private static final int[] SIDES={-1,1};
	private static final Block STUD=Blocks.CHISELED_COPPER.waxed().exposed();
	private static final Block BEAM=Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block GOLD=Blocks.STAINED_GLASS_PANE.yellow();
	private CampLane() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-18,31,16,45)) return;
		fork(c);
		if (c.near(-18,32,-6,43)) joiner(plot(c,-11));
		if (c.near(5,33,16,42)) kitchen(plot(c,10));
	}

	private static KingdomLot plot(KingdomCanvas c,int x) {
		var room=new KingdomCanvas(c.index,c.minX-x,c.minZ-37,
				(a,y,b,state)->c.state(x+a,y,b+37,state));
		return new KingdomLot(room,0,0,0);
	}

	// The last riser of the northbound road is at 44. Fan out at 43, one
	// block above it. The back lane passes just outside the sentries at 30.
	private static void fork(KingdomCanvas c) {
		for (int x=Math.max(-18,c.minX);x<=Math.min(16,c.minX+15);x++) {
			int a=Math.abs(x), edge=43-Math.max(0,a-(x<0?15:12));
			for (int z=Math.max(31,c.minZ);z<=Math.min(45,c.minZ+15);z++) {
				if (x==-18 && z<=32) continue;
				int y=Math.min(0,edge-z);
				if (y<0 && (a<5 || x<=-16 || y< -2)) continue;
				int h=hash(x,z);
				boolean back=z==32 && x>=-12 && x<=11 || z==33 && x>=6 && x<=11
						|| z==31 && x>=-10 && x<=5;
				boolean branch=x>=-12 && x<=-2 && z>=42 && z<=43
						|| x>=2 && x<=11 && z>=41 && z<=42 || x>=3 && x<=6 && z==43;
				boolean road=back || branch || a<=2;
				// Dry stone under the aprons follows the turn of each bank. The
				// grasses below the lip break up the retaining course seen uphill.
				if (z>=37) {
					c.box(x,-6,z,x,y-2,z,h%5==1?Blocks.MOSSY_COBBLESTONE:Blocks.COBBLESTONE);
					c.put(x,y-1,z,z==edge?Blocks.ANDESITE:Blocks.DIRT);
				} else c.put(x,-1,z,Blocks.DIRT);
				c.box(x,y+1,z,x,3,z,Blocks.AIR);
				Block top=road ? (h%9<2?Blocks.GRAVEL:h%7==0?Blocks.ANDESITE:Blocks.COBBLESTONE)
						: y==-1 && h%4==0 ? Blocks.MOSS_BLOCK : Blocks.GRASS_BLOCK;
				c.put(x,y,z,top);
				if (!road && (y<0 || z==31 || a==4 || a==16) && h%3==0)
					c.put(x,y+1,z,h%7==0?Blocks.DANDELION:Blocks.SHORT_GRASS);
			}
		}
		c.put(-6,1,40,Blocks.POPPY);
		c.put(-5,1,40,Blocks.DANDELION);
		c.put(-5,1,41,Blocks.POPPY);
		c.put(-6,1,41,Blocks.DANDELION);
		c.put(-13,1,43,Blocks.POPPY);
		c.put(-14,1,43,Blocks.DANDELION);
		c.put(-15,1,42,Blocks.DANDELION);
		c.put(5,1,40,Blocks.POPPY);
		c.put(6,1,40,Blocks.DANDELION);
		c.put(12,1,42,Blocks.DANDELION);
		c.put(13,1,42,Blocks.POPPY);
		c.put(14,1,41,Blocks.DANDELION);
		c.put(14,1,40,Blocks.POPPY);
	}

	// Oak bent frames. The door and light sit one pace behind the projecting
	// posts. Open the straight central aisle from the fork to the back lane.
	private static void frame(KingdomLot p,int r,Block roof) {
		p.box(-r,0,-r,r,0,r,Blocks.COBBLESTONE);
		p.box(1-r,0,1-r,r-1,0,r-1,Blocks.OAK_PLANKS);
		p.box(0,0,-r,0,0,r,Blocks.STRIPPED_OAK_WOOD);
		for (int turn=0;turn<4;turn++) {
			var wall=p.at(0,0,turn);
			wall.box(-r,1,r,r,1,r,Blocks.COBBLESTONE);
			wall.box(-r,2,r,r,3,r,Blocks.OAK_PLANKS);
			wall.box(-r,4,r,r,4,r,BEAM);
			for (int s:SIDES) {
				wall.box(s*r,1,r,s*r,4,r,Blocks.OAK_LOG);
				wall.across(s*2,2,r,Blocks.GLASS_PANE);
				wall.across(s*2,3,r,GOLD);
				if ((turn&1)==0) {
					wall.box(s,1,r,s,3,r,Blocks.STRIPPED_OAK_WOOD);
					if (turn==0) {
						wall.put(s,1,r+1,Blocks.ANDESITE);
						wall.box(s,2,r+1,s,3,r+1,Blocks.OAK_LOG);
					}
					wall.corbel(s,4,r+1,Blocks.SPRUCE_STAIRS,s<0?WEST:EAST);
				} else {
					wall.corbel(s*2,3,r+1,Blocks.OAK_STAIRS,NORTH);
				}
			}
			if ((turn&1)!=0) wall.box(0,1,r,0,3,r,Blocks.OAK_LOG);
			else {
				wall.put(0,3,r,Blocks.CHISELED_STONE_BRICKS);
				for (int i=1;i<r;i++) {
					wall.box(i-r,4+i,r,r-i,4+i,r,Blocks.STRIPPED_OAK_WOOD);
					wall.put(0,4+i,r,BEAM);
				}
				wall.across(0,5,r,GOLD);
				wall.put(0,4,r+1,STUD);
				wall.hanging(0,3,r+1);
			}
		}
		YellowHouses.door(p,1,r,Blocks.OAK_DOOR);
		WardenHouse.door(p.c,0,1,-r,Blocks.SPRUCE_DOOR,SOUTH,DoorHingeSide.RIGHT);
		for (int z=-r-1;z<=r+1;z++) {
			boolean verge=Math.abs(z)>r;
			for (int i=0;i<=r;i++) for (int s:SIDES)
				p.stair(s*(r+1-i),4+i,z,verge?Blocks.SPRUCE_STAIRS:roof,s<0?EAST:WEST);
			p.put(0,4+r,z,BEAM);
			p.put(0,5+r,z,Blocks.SPRUCE_SLAB);
		}
		// The king post carries the inner lantern. See the rafters through
		// the loft rather than sealing the room with another floor.
		p.box(-r,4,0,r,4,0,BEAM);
		p.box(0,5,0,0,4+r,0,Blocks.STRIPPED_OAK_LOG);
		p.hanging(0,3,0);
	}

	private static void joiner(KingdomLot p) {
		frame(p,4,Blocks.OAK_STAIRS);
		// A small loading hatch. Timber still hangs in the sling under
		// the eaves on the sheltered side of the yard.
		p.box(-3,4,2,3,4,4,Blocks.SPRUCE_PLANKS);
		p.box(2,1,2,2,3,2,Blocks.OAK_LOG);
		var ladder=p.at(2,1,2);
		for (int y=1;y<=4;y++) ladder.workstation(0,y,0,Blocks.LADDER);
		p.box(-1,5,4,1,6,4,Blocks.AIR);
		p.put(-1,5,4,Blocks.HAY_BLOCK);
		p.workstation(1,5,4,Blocks.BARREL);
		p.box(0,7,3,0,7,6,BEAM);
		p.put(0,6,6,Blocks.IRON_CHAIN);
		p.put(0,5,6,Blocks.IRON_CHAIN);
		p.box(-1,4,6,1,4,6,Blocks.STRIPPED_OAK_WOOD);
		for (int s:SIDES) {
			p.shutter(s*2,5,5,Blocks.SPRUCE_TRAPDOOR);
			p.shutter(s*3,2,5,Blocks.OAK_TRAPDOOR);
			p.put(s*2,1,5,Blocks.SPRUCE_PLANKS);
		}
		p.put(-2,2,5,Blocks.POTTED_DANDELION);
		p.workstation(2,2,5,Blocks.GRINDSTONE);
		p.box(-3,1,-3,-3,1,3,Blocks.SPRUCE_PLANKS);
		p.put(-3,1,-2,Blocks.SMITHING_TABLE);
		p.put(-3,1,0,Blocks.CRAFTING_TABLE);
		p.at(-3,2,3).workstation(0,1,0,Blocks.STONECUTTER);
		p.put(-3,2,-3,Blocks.LANTERN);
		p.put(-2,1,-3,Blocks.BARREL);
		p.put(2,1,-3,Blocks.BOOKSHELF);
		p.put(3,1,-3,Blocks.BOOKSHELF);
		p.put(3,2,-3,Blocks.FLOWER_POT);
		p.put(3,1,-2,Blocks.WATER_CAULDRON);
		p.box(2,1,0,3,1,0,Blocks.STRIPPED_OAK_WOOD);
		p.workstation(2,2,0,Blocks.GRINDSTONE);
		p.put(3,1,2,Blocks.ANVIL);
		p.workstation(3,1,3,Blocks.BARREL);
		// Covered seasoning rack, cut faces visible at both ends.
		for (int z=-2;z<=3;z++) {
			p.put(-6,3,z,Blocks.SPRUCE_PLANKS);
			p.stair(-7,3,z,Blocks.SPRUCE_STAIRS,EAST);
			p.c.state(-5,1,z,Blocks.OAK_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS,Axis.Z));
			if (z<3) p.c.state(-6,1,z,Blocks.STRIPPED_OAK_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS,Axis.Z));
			if (z>=-1 && z<=2) p.c.state(-5,2,z,Blocks.OAK_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS,Axis.Z));
		}
		for (int z:new int[]{-2,3}) p.box(-7,1,z,-7,2,z,Blocks.SPRUCE_FENCE);
		p.put(-6,1,3,Blocks.OAK_LOG);
		p.put(-6,2,3,Blocks.LANTERN);
	}

	private static void kitchen(KingdomLot p) {
		frame(p,3,Blocks.SPRUCE_STAIRS);
		// Last season's tent fly is now a striped cover over a serving bench.
		var stall=p.at(-3,0,1);
		for (int i=-2;i<=2;i++) {
			var cloth=i%2==0?Blocks.WOOL_STAIRS.yellow():Blocks.WOOL_STAIRS.white();
			stall.stair(i,3,2,cloth,NORTH);
			stall.put(i,3,1,i%2==0?Blocks.WOOL.yellow():Blocks.WOOL.white());
		}
		for (int s:SIDES) {
			stall.box(s*2,1,2,s*2,2,2,Blocks.SPRUCE_FENCE);
			p.shutter(s*3,2,4,Blocks.SPRUCE_TRAPDOOR);
		}
		stall.put(0,2,0,Blocks.AIR);
		stall.put(0,3,0,BEAM);
		stall.box(-1,1,1,1,1,1,Blocks.SPRUCE_PLANKS);
		stall.put(-1,2,1,Blocks.POTTED_RED_MUSHROOM);
		stall.put(1,2,1,Blocks.FLOWER_POT);
		p.put(2,1,4,Blocks.STRIPPED_OAK_WOOD);
		p.put(2,2,4,Blocks.POTTED_POPPY);
		p.put(-2,1,4,Blocks.OAK_PLANKS);
		p.put(-2,2,4,Blocks.POTTED_DANDELION);
		p.workstation(-2,1,-2,Blocks.BARREL);
		p.put(-2,2,-2,Blocks.LANTERN);
		p.put(-2,1,-1,Blocks.WATER_CAULDRON);
		p.put(-2,1,0,Blocks.CRAFTING_TABLE);
		p.stair(-2,1,1,Blocks.SPRUCE_STAIRS,NORTH);
		p.put(-2,1,2,Blocks.SPRUCE_PLANKS);
		p.c.state(-2,2,2,Blocks.CAKE.defaultBlockState().setValue(BlockStateProperties.BITES,2));
		p.put(2,1,-2,Blocks.BOOKSHELF);
		p.put(2,2,-2,Blocks.POTTED_DANDELION);
		p.put(2,1,-1,Blocks.BARREL);
		p.put(1,1,0,Blocks.CARPET.yellow());
		var bed=Blocks.BED.yellow().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,SOUTH);
		p.c.state(2,1,1,bed.setValue(BlockStateProperties.BED_PART,BedPart.FOOT));
		p.c.state(2,1,2,bed.setValue(BlockStateProperties.BED_PART,BedPart.HEAD));
		// The oven projects through the east wall and carries a short flue.
		var hearth=p.at(3,0,1);
		hearth.box(-1,1,-1,1,2,0,Blocks.BRICKS);
		hearth.workstation(0,1,0,Blocks.SMOKER);
		hearth.corbel(0,2,0,Blocks.BRICK_STAIRS,NORTH);
		hearth.box(0,3,0,0,7,0,Blocks.BRICKS);
		hearth.put(0,6,0,Blocks.CHISELED_STONE_BRICKS);
		hearth.put(0,8,0,Blocks.CAMPFIRE);
		hearth.put(0,9,0,Blocks.COPPER_GRATE.waxed().exposed());
		for (int i=0;i<4;i++) hearth.at(0,0,i).shutter(0,8,1,Blocks.SPRUCE_TRAPDOOR);
		p.put(4,1,2,Blocks.AZALEA_LEAVES);
		p.put(5,1,2,Blocks.FLOWERING_AZALEA_LEAVES);
		p.put(5,1,1,Blocks.AZALEA_LEAVES);
	}
}
