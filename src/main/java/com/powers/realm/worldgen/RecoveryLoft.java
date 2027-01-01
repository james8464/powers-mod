package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** A red-glass operating theatre on the east relay walk, above the reading room. */
final class RecoveryLoft {
	private static final Block OAK=Blocks.DARK_OAK_WOOD;
	private static final Block BASE=Blocks.DEEPSLATE_BRICKS;
	private static final Block TRIM=Blocks.POLISHED_TUFF;
	private static final Block CUT=Blocks.CHISELED_TUFF_BRICKS;
	private static final Block RIM=Blocks.RED_NETHER_BRICKS;
	private static final Block GLASS=Blocks.STAINED_GLASS.red();
	private static final Block WHITE=Blocks.SMOOTH_QUARTZ;
	private static final Block COPPER=Blocks.CHISELED_COPPER.waxed().unaffected();
	private static final Block LIGHT=Blocks.OCHRE_FROGLIGHT;
	private static final int[] SIDES={-1,1};

	private RecoveryLoft() {}

	static void build(KingdomLot p) {
		// Timber bents carry the long sides through the old pitched roof.
		for (int s:SIDES) {
			int z=5*s;
			for (int x:new int[]{13,18,23}) {
				p.box(x,15,z,x,31,z,OAK);
				p.box(x,17,z+s,x,21,z+s,BASE);
				p.put(x,22,z+s,CUT);
				p.put(x,28,z,COPPER);
				for (int j=1;j<=2;j++) {
					if (x+j<=23) p.box(x+j,28+j,z,x+j,30,z,OAK);
					if (x-j>=13) p.box(x-j,28+j,z,x-j,30,z,OAK);
				}
				p.box(x,30,z+s,x,32,z+s,TRIM);
				p.put(x,31,z+s,CUT);
			}
			p.box(13,31,z,23,31,z,BASE);
			p.box(13,30,z,23,30,z,Blocks.DARK_OAK_SLAB);
			p.box(13,26,z,23,26,z,OAK);
			for (int x:new int[]{15,21}) {
				p.box(x,27,z,x,28,z,Blocks.IRON_CHAIN);
				p.put(x,29,z,OAK);
				p.put(x,26,z,LIGHT);
			}
		}
		powerHouse(p);
		p.box(13,31,-4,23,31,4,OAK);
		p.box(13,32,-5,23,32,5,TRIM);
		p.box(14,32,-4,22,32,4,Blocks.SMOOTH_STONE);
		p.box(9,32,-1,17,32,1,WHITE);
		p.box(9,32,0,17,32,0,RIM);
		p.box(9,33,-1,14,37,1,Blocks.AIR);
		for (int s:SIDES) {
			front(p,s);
			end(p,s);
		}
		roof(p);
		station(p);
	}

	// A ceramic drum sits between copper rings. Its feet straddle the library ridge.
	private static void powerHouse(KingdomLot p) {
		for (int s:SIDES) {
			for (int x:new int[]{13,23}) {
				int z=5*s;
				p.box(x-1,18,z,x+1,23,z,BASE);
				p.box(x-1,24,z,x+1,24,z,TRIM);
				p.box(x,19,z+s,x,26,z+s,Blocks.TUFF_BRICKS);
				p.put(x,25,z+s,CUT);
				p.put(x,27,z+s,Blocks.POLISHED_TUFF_SLAB);
				p.box(x,20,z+2*s,x,22,z+2*s,BASE);
				p.box(x,14,z+2*s,x,19,z+2*s,Blocks.TUFF_BRICKS);
				p.stair(x,23,z+2*s,Blocks.DEEPSLATE_BRICK_STAIRS,s>0 ? Direction.NORTH : Direction.SOUTH);
				p.box(x,21,4*s,x,30,4*s,TRIM);
			}
			p.box(13,23,4*s,23,23,4*s,BASE);
			p.box(14,24,4*s,22,24,4*s,Blocks.POLISHED_TUFF_SLAB);
			p.box(23,20,3*s,23,29,3*s,OAK);
			p.box(23,23,0,23,23,5*s,BASE);
			p.box(23,30,0,23,30,5*s,BASE);
			for (int j=1;j<=3;j++) {
				p.box(23,26+j,(4-j)*s,23,29,(4-j)*s,OAK);
				p.put(23,24+j,(4-j)*s,Blocks.IRON_BARS);
			}
			p.box(22,22,4*s,22,30,4*s,OAK);
		}
		for (int x=-3;x<=3;x++) for (int z=-3;z<=3;z++) {
			int r=Math.abs(x)+Math.abs(z);
			if (r>4) continue;
			for (int h=0;h<=8;h++) {
				if (h%4!=0 && (r>3 || Math.max(Math.abs(x),Math.abs(z))==3)) continue;
				Block b=h%4==0 ? Blocks.CUT_COPPER.waxed().exposed() : h%2==0 ?
						(Math.abs(x)==1 || Math.abs(z)==1 ? LIGHT : GLASS) : RIM;
				p.put(18+x,22+h,z,b);
			}
		}
	}

	private static void front(KingdomLot p,int s) {
		int z=s*5;
		p.box(13,33,z,23,38,z,Blocks.CALCITE);
		for (int x:new int[]{13,18,23}) {
			p.box(x,33,z,x,38,z,OAK);
			p.box(x,33,z+s,x,34,z+s,BASE);
			p.put(x,35,z+s,CUT);
			p.put(x,36,z+s,Blocks.TUFF_BRICK_WALL);
			p.put(x,37,z+s,TRIM);
		}
		for (int x:new int[]{14,19}) {
			p.box(x,33,z,x+3,33,z,RIM);
			p.box(x+1,34,z,x+2,36,z,Blocks.STAINED_GLASS.white());
			p.box(x+1,37,z,x+2,37,z,GLASS);
			p.box(x,33,z+s,x+3,33,z+s,Blocks.POLISHED_TUFF_SLAB);
			p.corbel(x,36,z+s,Blocks.DARK_OAK_STAIRS,Direction.WEST);
			p.corbel(x+3,36,z+s,Blocks.DARK_OAK_STAIRS,Direction.EAST);
			p.box(x,37,z+s,x+3,37,z+s,OAK);
			p.box(x,38,z,x+3,38,z,RIM);
		}
		p.box(10,33,2*s,12,33,2*s,TRIM);
		p.put(12,34,2*s,Blocks.LANTERN);
	}

	private static void end(KingdomLot p,int s) {
		int x=18+5*s;
		for (int z=-4;z<=4;z++) {
			int a=Math.abs(z);
			p.box(x,33,z,x,42-a,z,Blocks.TUFF_BRICKS);
			p.put(x,38,z,OAK);
			if (a<3) p.box(x,39,z,x,42-a,z,a==0 ? LIGHT : GLASS);
			if (a==3) p.box(x,33,z,x,37,z,Blocks.POLISHED_ANDESITE);
			if (a<2 && s<0) p.box(x,33,z,x,36-a,z,Blocks.AIR);
			if (s>0 && a<3) p.box(x,34,z,x,36,z,a==0 ? GLASS : Blocks.STAINED_GLASS.yellow());
		}
		p.box(x,37,-2,x,37,2,RIM);
		p.put(x,37,0,COPPER);
	}

	private static void roof(KingdomLot p) {
		for (int z=-7;z<=7;z++) {
			int h=44-Math.abs(z);
			for (int x=12;x<=24;x++) {
				if (z==0) p.put(x,h,z,BASE);
				else p.stair(x,h,z,x==12 || x==24 ? Blocks.DEEPSLATE_BRICK_STAIRS :
						Blocks.RED_NETHER_BRICK_STAIRS,z>0 ? Direction.NORTH : Direction.SOUTH);
				if (Math.abs(z)<6) p.put(x,h-1,z,x==18 ? OAK : RIM);
			}
		}
		for (int x:new int[]{12,18,24}) {
			p.put(x,45,0,CUT);
			p.put(x,46,0,Blocks.TUFF_BRICK_WALL);
			p.put(x,47,0,Blocks.LANTERN);
		}
	}

	private static void station(KingdomLot p) {
		// The north-west corner stays open for a seated operator or a lone patient.
		p.box(17,32,-2,20,32,2,WHITE);
		p.put(18,32,0,Blocks.REDSTONE_LAMP);
		p.put(18,33,0,Blocks.POLISHED_BLACKSTONE_PRESSURE_PLATE);
		p.put(16,33,-2,COPPER);
		for (int s:SIDES) {
			if (s>0) p.put(18,33,s,Blocks.REDSTONE_LAMP);
			if (s>0) p.box(18,34,s,18,35,s,Blocks.STAINED_GLASS.yellow());
			p.put(18,36,s,TRIM);
			p.put(19,33,s,CUT);
			p.box(19,34,s,19,36,s,WHITE);
			p.box(18,37,s,18,40,s,Blocks.IRON_CHAIN);
		}
		p.put(19,33,0,Blocks.REDSTONE_LAMP);
		p.box(19,34,0,19,35,0,GLASS);
		p.put(18,36,0,LIGHT);
		p.put(19,36,0,COPPER);
		p.box(18,41,-2,18,41,2,OAK);
		p.put(15,33,-2,TRIM);
		p.put(15,34,-2,Blocks.BREWING_STAND);
		p.box(22,33,-4,22,36,-2,Blocks.BOOKSHELF);
		p.workstation(21,33,-2,Blocks.LECTERN);
		p.box(22,33,2,22,34,4,Blocks.BOOKSHELF);
		p.put(22,35,2,Blocks.LANTERN);
		p.box(20,33,-1,21,33,1,Blocks.CARPET.red());
		fixtures(p);
	}

	private static void fixtures(KingdomLot p) {
		// Wash up at the north window. The sterile tray and linen press flank the bowl.
		p.box(14,33,-4,14,36,-4,OAK);
		p.box(15,33,-4,19,33,-4,WHITE);
		p.put(15,33,-4,COPPER);
		p.state(16,33,-4,Blocks.WATER_CAULDRON.defaultBlockState()
				.setValue(BlockStateProperties.LEVEL_CAULDRON,3));
		p.put(17,34,-4,Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE);
		p.put(18,33,-4,COPPER);
		p.put(18,34,-4,Blocks.FLOWER_POT);
		p.put(19,34,-4,Blocks.POTTED_FERN);
		p.box(20,33,-4,20,34,-4,Blocks.STRIPPED_SPRUCE_WOOD);
		p.put(20,35,-4,Blocks.WOOL.white());
		p.put(20,36,-4,Blocks.CARPET.red());
		p.box(14,37,-4,20,37,-4,OAK);
		for (int x:new int[]{15,19}) {
			p.corbel(x,36,-4,Blocks.DARK_OAK_STAIRS,x==15?Direction.WEST:Direction.EAST);
		}
		p.put(17,36,-4,Blocks.IRON_CHAIN);
		p.hanging(17,35,-4);

		// A worn runner under the waiting bench, a single flower at the window.
		p.box(15,32,3,19,32,4,Blocks.SPRUCE_PLANKS);
		p.box(16,33,2,18,33,2,Blocks.CARPET.red());
		for (int x=16;x<=18;x++) {
			p.stair(x,33,3,Blocks.DARK_OAK_STAIRS,Direction.SOUTH);
			p.put(x,33,4,OAK);
			p.put(x,34,4,Blocks.WOOL_SLAB.red());
		}
		for (int x:new int[]{15,19}) {
			p.put(x,33,3,Blocks.SPRUCE_SLAB);
			p.put(x,33,4,OAK);
		}
		p.put(15,34,4,Blocks.POTTED_POPPY);
		p.put(19,34,4,Blocks.LANTERN);

		// Two timber ties with knee braces. A copper collar marks each king post.
		for (int x:new int[]{15,21}) {
			p.box(x,38,-4,x,38,4,OAK);
			p.box(x,39,0,x,42,0,Blocks.STRIPPED_SPRUCE_WOOD);
			p.put(x,38,0,COPPER);
			for (int s:SIDES) {
				p.put(x,37,4*s,OAK);
				p.corbel(x,37,3*s,Blocks.DARK_OAK_STAIRS,s>0?Direction.SOUTH:Direction.NORTH);
				p.put(x,39,3*s,OAK);
				p.put(x,40,2*s,OAK);
				p.put(x,41,s,OAK);
				p.put(x,37,2*s,Blocks.IRON_CHAIN);
				p.hanging(x,36,2*s);
			}
		}
	}
}
