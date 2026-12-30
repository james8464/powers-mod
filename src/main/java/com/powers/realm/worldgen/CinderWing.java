package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.RedstoneSide;

import static com.powers.realm.worldgen.RiftSpires.brace;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** The two surviving covered passages run through the feet of the counterweights. */
final class CinderWing {
	private static final Block BASALT=Blocks.POLISHED_BASALT, STONE=Blocks.POLISHED_DEEPSLATE;
	private static final Block ASH=Blocks.COBBLED_DEEPSLATE, SILVER=Blocks.POLISHED_DIORITE;
	private static final Block INK=Blocks.POLISHED_BLACKSTONE, SHADE=Blocks.POLISHED_BLACKSTONE_BRICKS;
	private static final Block WINE=Blocks.NETHER_BRICKS, RED=Blocks.RED_NETHER_BRICKS;
	private static final Block FLUTE=Blocks.CHISELED_NETHER_BRICKS, KEY=Blocks.CHISELED_POLISHED_BLACKSTONE;
	private static final Block STAIR=Blocks.POLISHED_BLACKSTONE_STAIRS, GRATE=Blocks.COPPER_GRATE.waxed().exposed();
	private static final Block BRASS=Blocks.CUT_COPPER.waxed().unaffected(), GOLD=Blocks.GOLD_BLOCK;

	private CinderWing() {}

	static void paint(KingdomCanvas c,boolean west) {
		var p=new KingdomLot(c,0,0,0);
		if (c.near(17,-25,33,-7)) arcade(p);
		if (c.near(18,-29,40,-5)) shoulder(p,west);
		if (c.near(27,-43,54,-9)) buttress(p,west);
		if (c.near(20,-10,47,10)) wreck(p,west);
	}

	private static void arcade(KingdomLot p) {
		p.box(17,0,-24,31,15,-21,STONE);
		p.box(17,0,-16,31,14,-12,SHADE);
		p.box(17,14,-21,31,16,-15,WINE);
		p.box(18,15,-15,30,15,-12,INK);
		p.box(32,0,-22,33,15,-16,BASALT);
		p.box(32,10,-20,32,12,-18,INK);
		p.put(32,11,-19,Blocks.CHISELED_COPPER.waxed().weathered());
		for (int x:new int[]{17,22,26,31}) {
			p.box(x,10,-21,x,14,-21,BASALT);
			p.box(x,13,-20,x,14,-18,RED);
			p.put(x,13,-19,KEY);
			p.put(x,10,-21,KEY);
			p.corbel(x,12,-20,STAIR,NORTH);
			p.corbel(x,12,-18,STAIR,SOUTH);
			p.box(x,1,-11,x,13,-11,STONE);
			p.box(x,1,-10,x,9,-10,BASALT);
			p.put(x,5,-10,FLUTE);
			p.stair(x,10,-10,STAIR,NORTH);
			p.put(x,12,-11,KEY);
			p.stair(x,14,-11,Blocks.NETHER_BRICK_STAIRS,NORTH);
		}
		for (int x:new int[]{19,24,29}) {
			p.box(x-1,10,-21,x+1,12,-21,WINE);
			p.put(x,11,-21,Blocks.SEA_LANTERN);
			p.shutter(x,11,-20,Blocks.IRON_TRAPDOOR);
			p.box(x-1,10,-17,x+1,10,-17,RED);
			p.box(x-1,11,-17,x+1,12,-12,Blocks.AIR);
			p.box(x-1,13,-17,x+1,13,-12,BASALT);
			p.put(x,13,-12,FLUTE);
			for (int i=-1;i<=1;i++) p.across(x+i,11,-17,Blocks.IRON_BARS);
			p.box(x-1,7,-12,x+1,8,-12,Blocks.SHROOMLIGHT);
			p.box(x-1,7,-11,x+1,8,-11,GRATE);
			p.box(x-1,6,-11,x+1,6,-11,RED);
			p.box(x-1,9,-11,x+1,9,-11,INK);
		}
	}

	// Fluted winter plum on the sloping face. The brass core runs up the inside
	// of the groove and turns in under the stone lip, above the rain slits.
	private static void shoulder(KingdomLot p,boolean west) {
		for (int y=16;y<=52;y++) {
			int shift=y-16,cx=24+Math.min(6,(shift+2)/4)-Math.max(0,(shift-25)/2);
			int front=-11-(shift*shift/115),breadth=shift<11?5:shift<23?4:shift<31?3:2;
			for (int dx=-breadth;dx<=breadth;dx++) {
				int x=cx+dx,a=Math.abs(dx);
				int z=front+(a==0?0:a==1?2:a==breadth?0:1);
				p.box(x,y,-23,x,y,z-1,a<3?INK:BASALT);
				Block face=a==breadth?STONE:a==1?WINE:a==2?Blocks.CRIMSON_HYPHAE:SHADE;
				if (a==0) face=y%7==0?Blocks.CHISELED_COPPER.waxed().unaffected():y==52?KEY:GOLD;
				else if (y==23 || y==35 || y==46) face=a==1?BRASS:FLUTE;
				p.put(x,y,z,face);
				if (a==1 && y%7==0) p.put(x,y,z+1,Blocks.RAW_GOLD_BLOCK);
				if (a==3 && y<=37) p.put(x,y,z+1,ASH);
			}
		}
		// Parallel plum ribs, one broken differently on each side.
		brace(p,BASALT,19,13,-10,19,18,-10,21,25,-11,22,30,-13,21,35,-15);
		brace(p,SHADE,20,16,-10,22,25,-11,23,30,-13,22,34,-15);
		brace(p,Blocks.OBSIDIAN,21,35,-15,22,38,-16,23,43,-18,24,46,-21);
		brace(p,WINE,29,16,-11,33,23,-11,35,31,-14,35,36,-17,33,42,-18);
		if (west) {
			brace(p,BASALT,33,37,-17,35,44,-18,35,49,-20,38,57,-23);
			brace(p,INK,35,41,-17,36,46,-18,36,51,-20,38,54,-22);
			p.box(35,49,-20,36,49,-18,KEY);
			p.put(36,49,-17,BRASS);
			p.put(38,58,-23,Blocks.POLISHED_BLACKSTONE_WALL);
		} else {
			brace(p,BASALT,33,42,-18,36,45,-19,37,49,-21);
			brace(p,INK,34,40,-18,35,43,-19,38,45,-20,39,48,-20);
			p.box(36,44,-20,37,45,-18,Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS);
			p.put(37,46,-18,Blocks.BLACKSTONE_SLAB);
		}
		brace(p,BRASS,24,4,-7,24,8,-8,24,12,-10,24,16,-11);
		brace(p,GOLD,24,5,-6,24,9,-7,24,13,-9,24,16,-10);
	}

	// The rear stone legs arch away from the rim. One has folded outwards
	// and the short remnant of its cable still hangs over the empty shoe.
	private static void buttress(KingdomLot p,boolean west) {
		p.box(29,0,-38,40,2,-25,ASH);
		p.box(32,2,-34,38,12,-27,STONE);
		p.box(32,2,-35,38,6,-34,INK);
		for (int x:new int[]{33,37}) {
			p.box(x,0,-40,x,7,-35,BASALT);
			p.box(x,8,-39,x,13,-35,ASH);
			p.box(x,14,-37,x,19,-33,STONE);
			p.put(x,7,-40,KEY);
			p.put(x,13,-39,FLUTE);
			p.put(x,19,-37,Blocks.CHISELED_DEEPSLATE);
		}
		p.box(34,1,-40,36,12,-40,WINE);
		p.box(34,1,-41,36,3,-41,RED);
		p.box(33,12,-40,37,12,-37,INK);
		p.box(34,6,-41,36,8,-41,GRATE);
		p.box(34,6,-40,36,8,-40,Blocks.SEA_LANTERN);
		p.box(35,0,-42,35,1,-42,STONE);
		for (int i=0;i<=13;i++) {
			int x=37+i, top=26-i-(i<4?0:(i-4)/2);
			if (west && i>=5 && i<=11) continue;
			p.box(x,top-3,-32,x,top,-27,STONE);
			p.box(x,top,-33,x,top,-26,INK);
			p.stair(x,top+1,-31,STAIR,WEST);
			p.stair(x,top+1,-28,STAIR,WEST);
			p.put(x,top-2,-27,i%4==0?SILVER:Blocks.STONE);
			p.put(x,top-2,-32,WINE);
		}
		p.box(47,0,-33,52,3,-26,ASH);
		p.box(48,3,-32,51,8,-27,BASALT);
		p.box(49,3,-33,50,6,-26,INK);
		p.put(50,7,-26,KEY);
		p.box(35,12,-32,37,24,-27,BASALT);
		p.box(35,21,-30,37,26,-27,STONE);
		if (west) {
			p.box(41,14,-27,41,19,-27,Blocks.IRON_CHAIN);
			p.put(41,13,-27,Blocks.RAW_GOLD_BLOCK);
			p.box(42,0,-24,48,1,-22,ASH);
			p.box(44,2,-23,47,2,-22,INK);
			p.put(43,2,-24,FLUTE);
			p.put(45,3,-23,Blocks.COBBLED_DEEPSLATE_SLAB);
			p.put(49,1,-21,Blocks.BLACKSTONE_SLAB);
		} else {
			p.box(42,2,-24,51,3,-22,STONE);
			p.box(42,0,-24,43,2,-22,BASALT);
			p.box(49,0,-26,51,2,-22,SHADE);
			p.put(46,4,-23,Blocks.SOUL_LANTERN);
			p.box(46,5,-23,46,10,-23,Blocks.IRON_CHAIN);
			p.box(46,11,-27,46,12,-23,WINE);
			p.box(46,11,-27,46,14,-27,BASALT);
		}
	}

	// The lead has been ripped out of its chase. Expose disconnected,
	// unpowered dust at each break, without making a route to the rods.
	private static void wreck(KingdomLot p,boolean west) {
		p.box(22,0,-9,26,4,-5,INK);
		p.box(23,4,-7,25,4,-6,BRASS);
		p.box(27,0,-8,34,1,-6,STONE);
		p.box(27,2,-8,34,2,-6,WINE);
		var lead=Blocks.REDSTONE_WIRE.defaultBlockState().setValue(BlockStateProperties.EAST_REDSTONE,RedstoneSide.SIDE)
				.setValue(BlockStateProperties.WEST_REDSTONE,RedstoneSide.SIDE);
		for (int x=26;x<=34;x++) {
			p.put(x,3,-7,x==26 || x==33?GOLD:BRASS);
			p.put(x,3,-6,FLUTE);
			if (x==34) p.put(x,4,-7,Blocks.REDSTONE_LAMP);
			else if (x>26 && x!=30) p.c.state(x,4,-7,lead);
		}
		p.box(34,0,-5,35,2,-3,ASH);
		brace(p,WINE,34,1,-4,38,1,-4,41,2,-5);
		p.box(39,0,-6,43,1,-4,INK);
		p.box(41,1,-6,42,3,-4,Blocks.CRACKED_NETHER_BRICKS);
		if (west) {
			p.box(36,0,0,39,1,4,Blocks.TUFF);
			p.put(37,2,1,Blocks.RAW_GOLD_BLOCK);
			p.box(38,2,2,40,2,2,Blocks.COPPER_GRATE.waxed().weathered());
			p.stair(38,2,3,Blocks.COBBLED_DEEPSLATE_STAIRS,NORTH);
			p.put(36,2,4,Blocks.COBBLED_DEEPSLATE_SLAB);
			p.put(34,1,5,Blocks.STONE_SLAB);
		} else {
			p.box(41,4,-5,42,6,-5,BASALT);
			p.box(42,5,-6,42,6,-4,ASH);
			p.put(41,7,-5,KEY);
			p.put(42,7,-5,Blocks.TUFF_SLAB);
			p.box(24,1,-2,25,1,3,STONE);
			p.box(24,2,0,25,2,2,INK);
			p.put(25,3,1,FLUTE);
			p.put(24,3,0,Blocks.POLISHED_BLACKSTONE_SLAB);
			p.put(23,1,2,Blocks.COBBLED_DEEPSLATE);
		}
	}
}
