package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.SlabType;

/** The lower hall is a public place. The gallery leads to sleeping berths and a room for the recorders. */
final class CouncilRooms {
	private static final int[] SIDES={-1,1};
	private static final Block FRAME=Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block TRIM=Blocks.STRIPPED_DARK_OAK_WOOD;
	private static final Block RUG=Blocks.CARPET.orange();

	private CouncilRooms() {}

	static void paint(KingdomCanvas c) {
		var p=new KingdomLot(c,0,0,0);
		for (int s:SIDES) {
			c.box(s*7,8,-12,s*14,8,12,Blocks.BIRCH_PLANKS);
			c.box(-6,8,s*7,6,8,s*12,Blocks.BIRCH_PLANKS);
			for (int i=-7;i<=7;i++) {
				p.at(s*7,0,1).across(i,9,0,Blocks.SPRUCE_FENCE);
				p.across(i,9,s*7,Blocks.SPRUCE_FENCE);
				c.put(s*7,8,i,TRIM);
				c.put(i,8,s*7,TRIM);
			}
			for (int z:new int[]{-7,7}) {
				c.box(s*7,1,z,s*7,15,z,FRAME);
				c.box(s*7,8,z,s*7,9,z,TRIM);
				c.put(s*7,12,z,TRIM);
				p.corbel(s*6,7,z,Blocks.DARK_OAK_STAIRS,s<0?Direction.WEST:Direction.EAST);
				p.corbel(s*6,14,z,Blocks.DARK_OAK_STAIRS,s<0?Direction.WEST:Direction.EAST);
				c.put(s*6,11,z,Blocks.OCHRE_FROGLIGHT);
				c.box(s*6,12,z,s*6,13,z,Blocks.IRON_CHAIN);
				c.box(s*7,15,-7,s*7,15,7,TRIM);
				c.box(-7,15,z,7,15,z,TRIM);
			}
		}
		hearth(c,p);
		counter(c);
		council(c,p);
		readingCorner(c,p);
		gallery(c,p);
		staircase(c,p);
		attic(c,p);
	}

	private static void staircase(KingdomCanvas c,KingdomLot p) {
		// Ascend south, cross in front of the big back window and turn north up the other flight.
		c.box(8,8,-4,10,8,2,Blocks.AIR);
		c.box(-11,16,-3,-9,16,3,Blocks.AIR);
		for (int n=0;n<8;n++) {
			int z=n-4;
			for (int i=8;i<=10;i++) {
				c.stair(i,n+1,z,Blocks.OAK_STAIRS,Direction.SOUTH);
				c.stair(-i-1,n+9,-z-1,Blocks.OAK_STAIRS,Direction.NORTH);
				if (n!=0) {
					p.corbel(i,n,z,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
					p.corbel(-i-1,n+8,-z-1,Blocks.DARK_OAK_STAIRS,Direction.SOUTH);
				}
			}
			for (int x:new int[]{7,11}) {
				c.put(x,n+1,z,FRAME);
				c.put(x,n+2,z,Blocks.OAK_FENCE);
				c.put(-x-1,n+9,-z-1,FRAME);
				c.put(-x-1,n+10,-z-1,Blocks.OAK_FENCE);
			}
		}
		for (int i=-4;i<=3;i++) {
			p.at(11,0,1).across(i,9,0,Blocks.SPRUCE_FENCE);
			p.at(-12,0,1).across(i,17,0,Blocks.SPRUCE_FENCE);
			p.at(-8,0,1).across(i,17,0,Blocks.SPRUCE_FENCE);
		}
		for (int x=8;x<=10;x++) {
			p.across(x,9,-5,Blocks.SPRUCE_FENCE);
			p.across(-x-1,17,4,Blocks.SPRUCE_FENCE);
		}
		for (int x:new int[]{9,-10}) {
			c.put(x,10,11,Blocks.LANTERN);
			c.put(x,9,11,Blocks.BARREL);
		}
	}

	private static void hearth(KingdomCanvas c,KingdomLot p) {
		if (!c.near(-15,-6,-7,6)) return;
		c.box(-14,0,-3,-10,0,3,Blocks.POLISHED_ANDESITE);
		c.box(-14,1,-3,-14,7,3,Blocks.BRICKS);
		c.box(-13,1,-1,-13,1,1,Blocks.CAMPFIRE);
		for (int z=-1;z<=1;z++) p.at(-12,0,3).across(z,1,0,Blocks.IRON_BARS);
		c.box(-14,5,-2,-12,5,2,Blocks.BRICKS);
		c.box(-14,6,-2,-13,7,2,Blocks.POLISHED_GRANITE);
		c.box(-11,5,-3,-11,5,3,Blocks.DARK_OAK_SLAB);
		for (int s:SIDES) {
			c.box(-13,1,2*s,-12,5,2*s,Blocks.BRICKS);
			p.corbel(-12,4,s,Blocks.BRICK_STAIRS,s<0?Direction.NORTH:Direction.SOUTH);
			for (int n=0;n<5;n++) {
				int x=-14+n%3;
				var timber=n>=3?Blocks.STRIPPED_OAK_LOG:Blocks.SPRUCE_LOG;
				c.state(x,1+n/3,s*4,timber.defaultBlockState().setValue(BlockStateProperties.AXIS,Direction.Axis.X));
			}
			c.box(-13,1,s*5,-12,1,s*5,Blocks.SPRUCE_SLAB);
			c.put(-11,1,s*2,Blocks.POLISHED_GRANITE);
			c.put(-11,2,s*2,Blocks.POLISHED_GRANITE_SLAB);
			p.corbel(-11,4,s*2,Blocks.BRICK_STAIRS,Direction.WEST);
			p.corbel(-12,6,s*2,Blocks.POLISHED_GRANITE_STAIRS,Direction.WEST);
			c.put(-13,4,s,Blocks.IRON_CHAIN);
			c.put(-13,3,s,Blocks.IRON_CHAIN);
			for (int z=0;z<=2;z++) c.stair(-9,1,s*z,Blocks.SPRUCE_STAIRS,Direction.EAST);
			c.put(-9,1,3*s,FRAME);
			c.put(-9,2,3*s,Blocks.LANTERN);
		}
	}

	private static void counter(KingdomCanvas c) {
		if (!c.near(-14,8,14,12)) return;
		var marble=Blocks.SMOOTH_QUARTZ_SLAB.defaultBlockState().setValue(BlockStateProperties.SLAB_TYPE,SlabType.TOP);
		for (int x=-5;x<=5;x++) {
			c.put(x,0,11,Blocks.OCHRE_FROGLIGHT);
			c.state(x,1,11,marble);
			c.put(x,1,12,Blocks.BIRCH_PLANKS);
			if ((x&1)==0) c.put(x,2,11,Blocks.CAKE);
		}
		for (int s:SIDES) {
			c.box(6*s,1,12,8*s,4,12,Blocks.BOOKSHELF);
			c.put(6*s,1,11,Blocks.NOTE_BLOCK);
			c.put(7*s,1,11,Blocks.CRAFTING_TABLE);
			c.put(8*s,1,11,Blocks.BARREL);
			c.put(8*s,2,11,Blocks.LANTERN);
			c.box(6*s,5,12,8*s,5,12,Blocks.OAK_SLAB);
			c.put(5*s,2,12,Blocks.POTTED_ORANGE_TULIP);
			c.box(11*s,1,9,13*s,1,9,Blocks.SPRUCE_SLAB);
			c.box(11*s,1,11,13*s,1,11,Blocks.OAK_PLANKS);
			for (int x=11;x<=13;x++) c.stair(x*s,1,12,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
			c.put(11*s,2,11,Blocks.LANTERN);
			c.put(13*s,2,11,Blocks.FLOWER_POT);
		}
	}

	private static void candles(KingdomCanvas c,int x,int y,int z,int count) {
		c.state(x,y,z,Blocks.CANDLE.defaultBlockState().setValue(BlockStateProperties.CANDLES,count)
				.setValue(BlockStateProperties.LIT,true));
	}

	// The low shelf is a landing. Leave its top and the strip south of it open.
	private static void readingCorner(KingdomCanvas c,KingdomLot p) {
		if (!c.near(3,-12,10,-8)) return;
		c.box(5,1,-12,9,4,-12,Blocks.BOOKSHELF);
		c.box(4,5,-12,10,5,-12,TRIM);
		for (int x:new int[]{4,10}) {
			c.box(x,1,-12,x,4,-12,FRAME);
			c.put(x,1,-11,Blocks.BARREL);
			c.put(x,2,-11,x==4?Blocks.POTTED_AZALEA:Blocks.LANTERN);
			p.corbel(x,5,-11,Blocks.SPRUCE_STAIRS,Direction.NORTH);
		}
		for (int x=5;x<=9;x++) {
			c.put(x,1,-11,Blocks.BOOKSHELF);
			c.put(x,2,-11,x==7?Blocks.BOOKSHELF:Blocks.OAK_SLAB);
			c.put(x,5,-11,Blocks.DARK_OAK_SLAB);
		}
		candles(c,7,3,-11,3);
		c.put(5,1,-10,Blocks.ENCHANTING_TABLE);
		c.put(6,1,-10,Blocks.BOOKSHELF);
		c.put(7,1,-10,Blocks.CRAFTING_TABLE);
		p.workstation(8,1,-10,Blocks.CHEST);
		c.stair(9,1,-10,Blocks.SPRUCE_STAIRS,Direction.NORTH);
	}

	private static void council(KingdomCanvas c,KingdomLot p) {
		// Full lengths of dark boards show between the orange panels. A flush maple-coloured
		// border carries the line of the doors all the way to the counter.
		c.box(-6,0,-10,6,0,8,Blocks.SPRUCE_PLANKS);
		for (int x:new int[]{-6,-1,0,6}) c.box(x,0,-10,x,0,8,Blocks.STRIPPED_ACACIA_WOOD);
		for (int z=-6;z<=7;z++) for (int x=1;x<=6;x++) {
			if (((z+6)/3+(x-1)/3)%2==0) c.put(x,1,z,RUG);
			else c.put(x,0,z,Blocks.DARK_OAK_PLANKS);
		}
		c.box(-5,1,-8,-3,1,-6,RUG);
		c.box(-5,1,6,-3,1,8,RUG);
		c.box(-4,1,-11,-3,1,-10,Blocks.CARPET.white());
		c.box(-4,1,-9,-3,1,-9,RUG);
		c.box(3,1,-11,3,1,-10,Blocks.CARPET.orange());
		// A long bench table on the hearth side leaves a direct line from the entrance to the counter.
		for (int z=-3;z<=3;z++) {
			c.stair(-5,1,z,Blocks.OAK_STAIRS,Direction.WEST);
			c.put(-3,1,z,Math.abs(z)==3?FRAME:Blocks.OAK_PLANKS);
			if (Math.abs(z)==2) c.put(-3,2,z,Blocks.LANTERN);
			if (Math.abs(z)!=3) c.stair(-1,1,z,Blocks.OAK_STAIRS,Direction.EAST);
		}
		c.put(-3,2,0,Blocks.POTTED_OXEYE_DAISY);
		// Space for the clerk at the end of the table. The extra plate is still clean.
		c.stair(-3,1,5,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
		c.put(-3,2,3,Blocks.BIRCH_PRESSURE_PLATE);
		c.put(-3,2,-1,Blocks.FLOWER_POT);
		for (int s:SIDES) {
			// Two copper-bound yokes hang clear of the gallery sightline.
			for (int x:new int[]{-2,2}) {
				c.box(x,12,s*3,x,15,s*3,Blocks.IRON_CHAIN);
				c.put(x,11,s*3,Blocks.CUT_COPPER.waxed().exposed());
				p.hanging(x,10,s*3);
				c.stair(x/2,11,s*3,Blocks.DARK_OAK_STAIRS,x<0?Direction.WEST:Direction.EAST);
			}
			c.put(0,11,s*3,TRIM);
			c.put(0,10,s*3,Blocks.IRON_CHAIN);
			p.hanging(0,9,s*3);
			c.box(11*s,1,-12,14*s,2,-12,Blocks.BARREL);
			c.put(11*s,3,-12,Blocks.LANTERN);
			if (s<0) {
				c.box(-9,1,-12,-6,1,-12,Blocks.SPRUCE_SLAB);
				c.put(-5,1,-12,Blocks.OAK_PLANKS);
				c.put(-5,2,-12,Blocks.POTTED_AZALEA);
				c.put(-8,1,-11,Blocks.WOOL.white());
				c.put(-8,2,-11,Blocks.CARPET.orange());
				c.put(-9,1,-11,Blocks.LOOM);
			}
			c.box(4*s,9,-11,6*s,10,-11,Blocks.BOOKSHELF);
			c.put(4*s,11,-11,Blocks.LANTERN);
			for (int z:new int[]{-11,11}) c.box(12*s,9,z,13*s,9,z,Blocks.OAK_SLAB);
		}
	}

	private static void gallery(KingdomCanvas c,KingdomLot p) {
		for (int s:SIDES) {
			// Deep joists break the broad, pale underside of the balcony into bays.
			for (int i:new int[]{-11,-7,7,11}) {
				c.box(i,7,8*s,i,7,12*s,FRAME);
				c.box(i,15,8*s,i,15,12*s,FRAME);
			}
			for (int z:new int[]{-7,7}) {
				c.box(s*8,7,z,s*14,7,z,FRAME);
				c.box(s*8,15,z,s*14,15,z,FRAME);
				c.put(s*7,10,z,Blocks.CUT_COPPER.waxed().exposed());
				c.put(s*7,2,z,Blocks.STRIPPED_DARK_OAK_WOOD);
				p.corbel(s*7,7,z-Integer.signum(z),Blocks.SPRUCE_STAIRS,z<0?Direction.NORTH:Direction.SOUTH);
			}
			c.box(10*s,9,-12,13*s,10,-12,Blocks.BOOKSHELF);
			c.box(10*s,11,-12,13*s,11,-12,Blocks.SPRUCE_SLAB);
			c.put(10*s,9,-11,Blocks.BARREL);
			c.put(10*s,10,-11,s<0?Blocks.POTTED_FERN:Blocks.LANTERN);
			c.box(9*s,9,-10,12*s,9,-9,RUG);
			c.box(12*s,9,8,13*s,9,8,Blocks.OAK_PLANKS);
			c.put(13*s,10,8,s<0?Blocks.POTTED_WHITE_TULIP:Blocks.POTTED_ORANGE_TULIP);
			c.stair(12*s,9,7,Blocks.SPRUCE_STAIRS,Direction.NORTH);
		}
		// The cloth merchants tally skeins beneath the south window.
		c.box(-4,9,11,4,9,11,Blocks.SPRUCE_PLANKS);
		c.put(-4,9,11,Blocks.LOOM);
		c.put(4,9,11,Blocks.CARTOGRAPHY_TABLE);
		c.put(3,10,11,Blocks.POTTED_AZURE_BLUET);
		candles(c,-3,10,11,2);
		c.put(-1,10,11,Blocks.CARPET.white());
		c.put(0,10,11,RUG);
		c.stair(-2,9,10,Blocks.OAK_STAIRS,Direction.NORTH);
		c.stair(1,9,10,Blocks.OAK_STAIRS,Direction.NORTH);
		for (int x=-7;x<=7;x++) c.put(x,9,9,Math.abs(x)%4==2?Blocks.CARPET.white():RUG);
	}

	private static void attic(KingdomCanvas c,KingdomLot p) {
		sunweave(c);
		// Interrupted ties carry the loft lanterns, leaving the side windows exposed.
		for (int z:new int[]{-8,0,8}) {
			c.box(-10,22,z,10,22,z,FRAME);
			for (int s:SIDES) {
				c.box(s*7,22,z,s*7,25,z,TRIM);
				c.put(s*7,22,z,Blocks.CUT_COPPER.waxed().exposed());
				p.corbel(s*6,23,z,Blocks.DARK_OAK_STAIRS,s<0?Direction.WEST:Direction.EAST);
				for (int n=0;n<3;n++) {
					c.put(s*(10+n),22-n,z,FRAME);
					c.put(s*(6-n),24+n,z,TRIM);
				}
				c.box(s*4,27,z,s*4,29,z,TRIM);
				c.box(s*4,20,z,s*4,21,z,Blocks.IRON_CHAIN);
				p.hanging(s*4,19,z);
			}
		}
		for (int s:SIDES) {
			bank(c,0,s*11,true,s>0?3:8);
			bank(c,s*13,0,false,s>0?10:1);
			c.box(s*5,17,4,s*8,17,9,Blocks.CARPET.white());
			c.box(s*6,17,5,s*7,17,8,RUG);
			var bed=Blocks.BED.orange().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.SOUTH);
			for (int x:new int[]{s*6,s*7}) {
				c.state(x,17,7,bed.setValue(BlockStateProperties.BED_PART,BedPart.FOOT));
				c.state(x,17,8,bed.setValue(BlockStateProperties.BED_PART,BedPart.HEAD));
			}
			c.box(s*5,17,9,s*8,17,9,FRAME);
			c.put(s*5,17,8,Blocks.BARREL);
			c.put(s*5,18,8,Blocks.LANTERN);
			c.box(s*5,18,9,s*8,18,9,Blocks.OAK_SLAB);
			for (int x:new int[]{s*5,s*8}) {
				c.box(x,17,9,x,20,9,TRIM);
				c.box(x,17,5,x,20,5,Blocks.SPRUCE_FENCE);
				c.box(x,21,5,x,21,9,Blocks.SPRUCE_SLAB);
				c.put(x,20,6,Blocks.WOOL.orange());
			}
			c.box(s*6,21,5,s*7,21,9,Blocks.WOOL.white());
			c.box(s*6,20,9,s*7,20,9,Blocks.WOOL.orange());
			c.box(s*6,17,-10,s*9,17,-10,Blocks.SPRUCE_PLANKS);
			c.put(s*8,17,-10,Blocks.CRAFTING_TABLE);
			c.put(s*8,18,-10,Blocks.POTTED_WHITE_TULIP);
			c.put(s*6,18,-10,Blocks.LANTERN);
			c.put(s*9,17,-10,s<0?Blocks.CARTOGRAPHY_TABLE:Blocks.LOOM);
			c.stair(s*7,17,-8,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
			c.box(s*9,17,-12,s*12,18,-12,Blocks.BOOKSHELF);
			c.box(s*9,19,-12,s*12,19,-12,Blocks.SPRUCE_SLAB);
			c.box(s*10,17,9,s*12,17,9,Blocks.SPRUCE_PLANKS);
			c.put(s*10,18,9,Blocks.POTTED_FERN);
			c.put(s*11,18,9,s<0?Blocks.CARPET.yellow():RUG);
			c.put(s*12,18,9,Blocks.LANTERN);
			int x=s<0?-12:11;
			for (int i=0;i<=1;i++) c.state(x+i,17,-9,Blocks.CHEST.defaultBlockState()
					.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.SOUTH)
					.setValue(BlockStateProperties.CHEST_TYPE,i==0?ChestType.LEFT:ChestType.RIGHT));
		}
		for (int x=-2;x<=2;x++) {
			c.put(x,17,-7,Math.abs(x)==2?Blocks.BARREL:Blocks.OAK_PLANKS);
			if (Math.abs(x)==2) c.put(x,18,-7,Blocks.LANTERN);
		}
		p.workstation(0,17,-7,Blocks.LECTERN);
		c.box(-1,17,-6,1,17,-5,RUG);
		c.put(-1,18,-7,Blocks.BIRCH_PRESSURE_PLATE);
		c.put(1,18,-7,Blocks.FLOWER_POT);
		c.box(6,17,-2,7,17,1,Blocks.DARK_OAK_PLANKS);
		c.put(6,17,-2,Blocks.CARTOGRAPHY_TABLE);
		c.put(7,17,1,Blocks.BARREL);
		candles(c,7,18,1,3);
		c.put(6,18,0,Blocks.CARPET.white());
		c.put(7,18,-1,Blocks.FLOWER_POT);
		c.stair(8,17,-1,Blocks.OAK_STAIRS,Direction.EAST);
		c.stair(6,17,2,Blocks.OAK_STAIRS,Direction.SOUTH);
	}

	// Carry the fanlight through the timber floor and the council's woven sun.
	private static void sunweave(KingdomCanvas c) {
		for (int i:new int[]{-8,-5,5,8}) {
			c.box(-13,16,i,13,16,i,FRAME);
			c.box(i,16,-12,i,16,12,FRAME);
		}
		for (int x=-4;x<=4;x++) for (int z=-4;z<=4;z++) {
			int a=Math.abs(x),b=Math.abs(z),r=a+b;
			if (r>6) continue;
			Block wool=r<=1?Blocks.CARPET.yellow():r==6 || a==4 || b==4?
					Blocks.CARPET.brown():a==b || a==0 || b==0?Blocks.CARPET.white():RUG;
			c.put(x,17,z,wool);
		}
	}

	// All twelve keys have clearance and a wooden sounding board. Each bench starts in a different register.
	private static void bank(KingdomCanvas c,int x,int z,boolean alongX,int pitch) {
		for (int i=-4;i<=4;i++) {
			int a=alongX?x+i:x,b=alongX?z:z+i;
			if (Math.abs(i)<=1) {
				c.state(a,17,b,Blocks.NOTE_BLOCK.defaultBlockState()
						.setValue(BlockStateProperties.NOTEBLOCK_INSTRUMENT,NoteBlockInstrument.BASS)
						.setValue(BlockStateProperties.NOTE,pitch+(i+1)*4));
			} else {
				c.box(a,17,b,a,18,b,Blocks.BOOKSHELF);
				if (Math.abs(i)==4) {
					c.put(a,19,b,TRIM);
					c.put(a,20,b,Blocks.LANTERN);
				} else c.put(a,19,b,Blocks.DARK_OAK_SLAB);
			}
		}
	}
}
