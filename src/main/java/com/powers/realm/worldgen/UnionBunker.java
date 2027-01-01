package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** The camp's wartime command. Local zero is the floor beneath the map. */
public final class UnionBunker {
	public static final BlockPos ENTRANCE=new BlockPos(-2373,84,2072);
	public static final BlockPos TABLE=new BlockPos(-2394,64,2053);
	public static final BlockPos CELL=new BlockPos(-2361,64,2030);
	public static final BlockPos BELL=new BlockPos(-2394,65,2040);

	private static final Block HEWN=Blocks.STONE_BRICKS, TRIM=Blocks.POLISHED_ANDESITE;
	private static final Block LOW=Blocks.TUFF_BRICKS, KEY=Blocks.CHISELED_STONE_BRICKS;
	private static final Block STEP=Blocks.STONE_BRICK_STAIRS, POST=Blocks.DARK_OAK_WOOD;
	private static final Block BEAM=Blocks.STRIPPED_SPRUCE_WOOD, DECK=Blocks.SPRUCE_PLANKS;
	private static final Block BRASS=Blocks.CHISELED_COPPER.waxed().unaffected();
	private static final Block WHITE=Blocks.WOOL.white(), LIGHT=Blocks.OCHRE_FROGLIGHT;
	private static final int[] SIDES={-1,1};

	private UnionBunker() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-126,-88,-51,-38)) return;
		var local=new KingdomCanvas(c.index,c.minX+90,c.minZ+59,(x,y,z,b)->c.state(x-90,y-21,z-59,b));
		var p=new KingdomLot(local,0,0,0);
		if (p.near(-14,-17,14,16)) hall(p);
		if (p.near(-5,-23,5,-13)) recess(p);
		for (int side:SIDES) {
			var wing=p.at(14*side,0,side);
			if (wing.near(-9,-22,9,2)) wing(wing,side>0);
		}
		if (p.near(-2,15,22,21)) passage(p);
		if (p.near(27,-29,39,-8)) cell(p.at(33,-23,0));
	}

	private static void hall(KingdomLot p) {
		p.box(-14,0,-17,14,14,-17,HEWN);
		p.box(-14,0,16,14,14,16,HEWN);
		for (int side:SIDES) p.box(side*14,0,-16,side*14,14,15,HEWN);
		p.box(-13,0,-16,13,0,15,DECK);
		for (int x=-13;x<=13;x++) {
			int d=Math.abs(x);
			int h=13-Math.max(0,d-6)-Math.max(0,d-11);
			p.box(x,1,-16,x,h,15,Blocks.AIR);
			p.box(x,h+1,-16,x,14,15,HEWN);
			if (d==4 || d==10) p.box(x,0,-16,x,0,15,POST);
			if (d==5) p.box(x,0,-16,x,0,15,BEAM);
			if (d>6) p.box(x,h+1,-16,x,h+1,15,TRIM);
		}
		for (int z=-12;z<=12;z+=6) {
			p.box(-13,0,z,13,0,z,BEAM);
			p.box(-6,12,z,6,13,z,HEWN);
			p.put(0,12,z,KEY);
			for (int s:SIDES) {
				for (int d=6;d<=11;d++) {
					int y=18-d;
					p.put(s*d,y,z,HEWN);
					p.corbel(s*d,y-1,z,STEP,s>0 ? EAST : WEST);
				}
				if (z!=0) pier(p.at(s*11,z,s));
			}
		}
		for (int s:SIDES) {
			for (int z:new int[]{-9,-3,3,9}) {
				var bay=p.at(13*s,z,s);
				bay.box(-2,1,0,2,2,0,LOW);
				bay.box(-2,3,0,2,3,0,TRIM);
				bay.box(-2,4,0,2,4,0,Blocks.CRACKED_STONE_BRICKS);
				if (Math.abs(z)==9) stores(bay);
				else {
					bay.box(-2,1,1,2,1,1,BEAM);
					bay.box(-1,2,0,1,2,0,LIGHT);
					for (int i=-1;i<=1;i++) bay.across(i,2,1,Blocks.IRON_BARS);
				}
			}
			for (int x:new int[]{-8,8}) {
				var end=p.at(x,s<0?-16:15,s<0?0:2);
				end.box(-2,1,0,2,8,0,LOW);
				end.box(-1,3,0,1,7,0,Blocks.WOOL.lightGray());
				end.box(0,3,0,0,7,0,WHITE);
				end.box(-1,6,0,1,6,0,WHITE);
				end.box(-2,8,1,2,8,1,BRASS);
				end.box(-2,1,1,2,1,1,BEAM);
				end.put(0,2,1,Blocks.LANTERN);
			}
		}
		command(p);
	}

	private static void pier(KingdomLot p) {
		p.box(-1,1,-2,1,2,0,LOW);
		p.box(0,2,-2,0,7,0,TRIM);
		p.box(-1,6,-1,1,7,0,HEWN);
		p.put(0,6,0,KEY);
		p.workstation(0,5,1,Blocks.WALL_BANNER.white());
		p.corbel(0,2,1,STEP,NORTH);
		p.put(0,3,1,Blocks.LANTERN);
	}

	private static void stores(KingdomLot p) {
		for (int s:SIDES) p.box(s*2,1,1,s*2,5,1,POST);
		for (int y:new int[]{1,4}) {
			p.box(-1,y-1,1,1,y-1,1,BEAM);
			for (int s:SIDES) p.workstation(s,y,1,Blocks.CHEST);
			p.workstation(0,y,1,Blocks.BARREL);
		}
		p.box(-2,6,1,2,6,1,POST);
		p.put(-2,5,2,Blocks.COBWEB);
	}

	private static void command(KingdomLot p) {
		p.box(-3,0,-3,3,0,3,POST);
		p.box(-2,0,-2,2,0,2,BEAM);
		p.box(-2,1,-1,2,1,0,Blocks.STRIPPED_OAK_WOOD);
		p.put(0,1,0,Blocks.CARTOGRAPHY_TABLE);
		p.box(-1,2,-1,1,2,-1,Blocks.CARPET.white());
		for (int s:SIDES) {
			p.put(2*s,1,0,BRASS);
			p.put(2*s,2,0,s<0 ? Blocks.LANTERN : Blocks.FLOWER_POT);
			p.workstation(3*s,1,-1,s<0 ? Blocks.LECTERN : Blocks.FLETCHING_TABLE);
			p.box(3*s,0,-12,3*s,0,-4,WHITE);
			p.put(3*s,0,-8,BRASS);
		}
		p.put(0,1,-13,Blocks.STONE);
		p.workstation(0,2,-13,Blocks.BELL);
		for (int r=0;r<4;r++) {
			var arm=p.at(0,0,r);
			arm.box(-2,8,-3,2,8,-3,POST);
			arm.box(0,9,-3,0,r%2==0 ? 13 : 11,-3,Blocks.IRON_CHAIN);
			arm.put(0,8,-3,BRASS);
			arm.hanging(0,7,-3);
			arm.put(3,8,-3,LIGHT);
			arm.put(3,9,-3,BRASS);
			arm.put(3,7,-3,Blocks.IRON_CHAIN);
			arm.hanging(3,6,-3);
		}
	}

	private static void recess(KingdomLot p) {
		p.box(-5,0,-23,5,6,-17,LOW);
		p.box(-4,1,-22,4,5,-16,Blocks.AIR);
		p.box(-4,0,-22,4,0,-16,BEAM);
		p.box(-5,1,-15,5,8,-15,HEWN);
		p.box(-4,2,-15,4,7,-15,TRIM);
		p.box(-2,3,-15,2,7,-15,WHITE);
		p.box(0,3,-15,0,6,-15,BRASS);
		p.box(-1,5,-15,1,5,-15,BRASS);
		for (int s:SIDES) {
			p.box(s*4,1,-15,s*4,8,-15,LOW);
			p.workstation(4*s,6,-14,Blocks.WALL_BANNER.white());
			p.box(3*s,1,-22,3*s,3,-21,Blocks.BOOKSHELF);
		}
		p.box(4,1,-15,4,2,-15,Blocks.AIR);
		p.at(4,-15,1).workstation(0,2,0,Blocks.WALL_BANNER.white());
		p.put(0,1,-22,KEY);
		p.put(0,2,-22,Blocks.REDSTONE_LAMP);
		p.state(0,2,-21,Blocks.LEVER.defaultBlockState()
			.setValue(BlockStateProperties.ATTACH_FACE,AttachFace.WALL)
			.setValue(BlockStateProperties.HORIZONTAL_FACING,SOUTH));
		p.workstation(-1,1,-22,Blocks.LECTERN);
		p.put(-4,5,-22,Blocks.COBWEB);
		p.box(-4,1,-19,-4,1,-17,POST);
		p.put(-4,2,-18,Blocks.LANTERN);
	}

	private static void wing(KingdomLot p,boolean bunks) {
		p.box(-9,0,-22,9,8,-1,HEWN);
		p.box(-8,1,-21,8,7,-2,Blocks.AIR);
		p.box(-8,0,-21,8,0,-2,DECK);
		p.box(-3,1,-2,3,5,2,Blocks.AIR);
		p.box(-3,0,-2,3,0,2,BEAM);
		p.box(-3,6,-2,3,6,2,LOW);
		p.put(0,5,1,KEY);
		for (int s:SIDES) {
			p.box(4*s,1,-2,4*s,6,2,TRIM);
			p.corbel(3*s,5,2,STEP,s>0?EAST:WEST);
			p.box(3*s,0,-21,3*s,0,-3,POST);
		}
		for (int z=-3;z>=-18;z-=5) {
			p.box(-8,6,z,8,7,z,POST);
			p.box(-8,0,z,8,0,z,BEAM);
			for (int s:SIDES) {
				p.box(7*s,1,z,7*s,5,z,BEAM);
				p.corbel(6*s,5,z,Blocks.SPRUCE_STAIRS,s>0?EAST:WEST);
				p.hanging(3*s,5,z);
				if (z==-18) continue;
				var bay=p.at(8*s,z-2,s);
				if (bunks) berth(bay);
				else stores(bay);
			}
		}
		if (bunks) {
			p.box(-3,1,-21,3,1,-21,BEAM);
			p.put(0,2,-21,Blocks.LANTERN);
			p.workstation(0,4,-21,Blocks.WALL_BANNER.white());
			p.workstation(2,1,-21,Blocks.LOOM);
			p.workstation(-2,1,-21,Blocks.CRAFTING_TABLE);
			p.box(-1,1,-14,1,1,-10,DECK);
			p.put(0,2,-12,Blocks.LANTERN);
			for (int s:SIDES) p.stair(s*2,1,-12,Blocks.SPRUCE_STAIRS,s>0?EAST:WEST);
		} else forge(p);
	}

	private static void berth(KingdomLot p) {
		var bed=Blocks.BED.white().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,NORTH);
		p.box(-1,1,0,1,3,0,BEAM);
		for (int s:SIDES) {
			p.state(s,1,1,bed.setValue(BlockStateProperties.BED_PART,BedPart.HEAD));
			p.state(s,1,2,bed.setValue(BlockStateProperties.BED_PART,BedPart.FOOT));
		}
		p.workstation(0,1,1,Blocks.BARREL);
		p.put(0,2,1,Blocks.LANTERN);
		p.box(-2,4,0,1,4,2,Blocks.SPRUCE_SLAB);
		p.put(0,3,0,WHITE);
	}

	private static void forge(KingdomLot p) {
		p.box(-3,1,-21,3,5,-20,LOW);
		for (int i=-1;i<=1;i++) {
			p.workstation(i,1,-20,Blocks.FURNACE);
			p.put(i,2,-20,LIGHT);
			p.across(i,2,-19,Blocks.IRON_BARS);
			p.corbel(i,3,-19,STEP,NORTH);
		}
		p.box(-1,4,-20,1,7,-20,Blocks.DEEPSLATE_BRICKS);
		p.put(0,4,-20,KEY);
		p.box(-2,1,-12,2,1,-11,BEAM);
		p.workstation(0,1,-11,Blocks.SMITHING_TABLE);
		p.workstation(-2,2,-12,Blocks.GRINDSTONE);
		p.put(2,2,-11,Blocks.LANTERN);
		p.put(-3,1,-17,Blocks.ANVIL);
		p.put(3,1,-17,Blocks.WATER_CAULDRON);
		p.box(5,1,-21,7,1,-20,Blocks.COAL_BLOCK);
		p.put(7,2,-21,Blocks.COAL_BLOCK);
		p.put(7,3,-21,Blocks.COBWEB);
	}

	/** A two-block opening at the east end of the screen leaves an escape on foot. */
	private static void cell(KingdomLot p) {
		p.box(-6,0,-6,6,6,6,HEWN);
		p.box(-5,1,-5,5,5,5,Blocks.AIR);
		p.box(-5,0,-5,5,0,5,Blocks.POLISHED_DIORITE);
		for (int x=-4;x<=4;x+=2) for (int z=-4;z<=4;z+=2)
			p.put(x,0,z,Blocks.IRON_BLOCK);
		for (int s:SIDES) {
			p.put(s*2,0,0,Blocks.AMETHYST_BLOCK);
			p.box(s*6,1,-5,s*6,1,5,LOW);
			p.box(s*6,5,-5,s*6,5,5,TRIM);
			for (int z:new int[]{-4,1,5}) {
				p.box(s*5,1,z,s*5,5,z,TRIM);
				p.put(s*5,2,z,KEY);
				p.corbel(s*4,5,z,STEP,s>0?EAST:WEST);
			}
			p.box(s*3,1,-6,s*5,2,-6,LOW);
			p.put(s*3,3,-6,Blocks.CRACKED_STONE_BRICKS);
			p.box(s*3,5,-4,s*3,5,5,TRIM);
			p.put(s*3,4,-3,Blocks.IRON_CHAIN);
			p.hanging(s*3,3,-3);
		}
		p.box(-2,1,-6,2,1,-6,Blocks.POLISHED_TUFF);
		p.box(-5,5,-6,5,5,-6,TRIM);
		p.put(-2,2,-6,Blocks.CRACKED_STONE_BRICKS);
		p.put(2,4,-6,Blocks.CRACKED_STONE_BRICKS);
		var bed=Blocks.BED.gray().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,NORTH);
		p.state(-3,1,-5,bed.setValue(BlockStateProperties.BED_PART,BedPart.HEAD));
		p.state(-3,1,-4,bed.setValue(BlockStateProperties.BED_PART,BedPart.FOOT));
		p.put(4,1,-5,Blocks.WATER_CAULDRON);
		p.box(-5,0,7,6,5,13,LOW);
		p.box(-4,1,7,5,4,12,Blocks.AIR);
		p.box(-4,0,7,5,0,12,TRIM);
		p.box(-4,1,6,1,4,6,Blocks.GLASS);
		p.box(2,1,6,2,4,6,Blocks.IRON_BLOCK);
		p.box(3,1,6,4,3,6,Blocks.AIR);
		p.box(3,0,6,4,0,6,Blocks.IRON_BLOCK);
		p.box(-1,0,13,2,4,13,HEWN);
		p.box(0,1,13,1,3,15,Blocks.AIR);
		p.box(0,0,13,1,0,15,BEAM);
		p.box(0,4,13,1,4,15,TRIM);
		p.box(-2,5,10,2,5,10,Blocks.PEARLESCENT_FROGLIGHT);
	}

	private static void passage(KingdomLot p) {
		p.box(-2,0,17,22,5,21,LOW);
		p.box(-1,1,18,21,4,20,Blocks.AIR);
		p.box(-1,1,15,1,4,18,Blocks.AIR);
		p.box(-1,0,18,21,0,20,DECK);
		for (int x=2;x<=18;x+=4) {
			p.box(x,4,18,x,4,20,BEAM);
			p.box(x,1,18,x,3,18,POST);
			p.box(x,1,20,x,3,20,POST);
			p.hanging(x,3,19);
		}
		p.box(20,5,18,22,18,20,HEWN);
		p.box(21,1,18,21,18,18,BEAM);
		for (int y=1;y<=20;y++) p.workstation(21,y,19,Blocks.LADDER);
		p.state(21,21,19,Blocks.SPRUCE_TRAPDOOR.defaultBlockState()
			.setValue(BlockStateProperties.HORIZONTAL_FACING,SOUTH).setValue(BlockStateProperties.HALF,Half.TOP));
	}
}
