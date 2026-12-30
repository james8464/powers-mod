package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.RedstoneSide;

import static com.powers.realm.worldgen.PineCatacombs.BED;
import static com.powers.realm.worldgen.PineCatacombs.BRICK;
import static com.powers.realm.worldgen.PineCatacombs.CHIP;
import static com.powers.realm.worldgen.PineCatacombs.CUT;
import static com.powers.realm.worldgen.PineCatacombs.DARK;
import static com.powers.realm.worldgen.PineCatacombs.GREEN;
import static com.powers.realm.worldgen.PineCatacombs.PALE;
import static com.powers.realm.worldgen.PineCatacombs.SIDES;
import static com.powers.realm.worldgen.PineCatacombs.STAMP;
import static com.powers.realm.worldgen.PineCatacombs.battered;

/** Two wakes on the floor. One continues past the seal. The second curls back to the toll desk. */
final class FerryVault {
	private static final int[] CROWN={61,61,61,60,59,58,57,56,55,54,53};
	private static final Block SEA=Blocks.DARK_PRISMARINE;
	private static final Block BEAM=Blocks.STRIPPED_DARK_OAK_WOOD;
	private static final Block LAMP=Blocks.OCHRE_FROGLIGHT;
	private static final Block GRILLE=Blocks.COPPER_GRATE.waxed().weathered();
	private static final Block INK=Blocks.DEEPSLATE_BRICKS;
	private static final Block WHITE=Blocks.SMOOTH_QUARTZ;
	private static final String[] SAIL={
			"......|......",
			".....o|+.....",
			"....oo|++....",
			"...ooo|++....",
			"......|......",
			"..x#######x..",
			"~~~x#####x~~~",
			"..~~.....~~.."
	};

	private FerryVault() {}

	static void paint(KingdomLot p) {
		for (int x=-10;x<=10;x++) {
			if (!p.near(x,-10,x,10)) continue;
			int d=Math.abs(x),top=CROWN[d];
			p.box(x,49,-10,x,49,10,d>=8?BED:d==0?Blocks.SMOOTH_STONE:BRICK);
			if (d<10) p.box(x,50,-9,x,top-1,9,Blocks.AIR);
			p.box(x,top,-10,x,top,10,d<=2?PALE:DARK);
			for (int s:SIDES) p.box(x,50,s*10,x,top-1,s*10,BRICK);
			if (d==10) p.box(x,50,-10,x,top,10,CHIP);
		}
		floor(p);
		for (int z:new int[]{-7,-1,5,9}) rib(p.at(0,z,0));
		for (int s:SIDES) {
			int turn=s<0?3:1;
			panel(p.at(s*9,-4,turn),s<0);
			panel(p.at(s*9,2,turn),s>0);
		}
		mural(p);
		transfer(p);
		lamps(p);
		door(p);
	}

	private static void rib(KingdomLot p) {
		for (int s:SIDES) {
			p.box(s*8,50,0,s*9,54,0,INK);
			p.box(s*7,50,0,s*8,51,0,BED);
			p.put(8*s,52,0,CUT);
			p.put(8*s,54,0,PALE);
			for (int x=2;x<=7;x++) {
				int y=CROWN[x];
				p.put(s*x,y-1,0,x==5?PALE:INK);
				p.corbel(s*x,y-2,0,Blocks.DEEPSLATE_BRICK_STAIRS,s>0?Direction.EAST:Direction.WEST);
			}
		}
		p.box(-1,60,0,1,60,0,DARK);
		p.put(0,59,0,CUT);
	}

	private static void panel(KingdomLot p,boolean brewery) {
		p.box(-2,50,-1,2,55,0,INK);
		p.box(-1,50,-1,1,54,-1,Blocks.SEA_LANTERN);
		p.box(-1,50,0,1,54,0,Blocks.STAINED_GLASS.white());
		for (int s:SIDES) {
			p.box(2*s,50,1,2*s,53,1,battered(2*s,51,0));
			p.put(2*s,53,1,CUT);
			p.corbel(s,54,1,Blocks.DEEPSLATE_BRICK_STAIRS,s<0?Direction.WEST:Direction.EAST);
		}
		for (int n=1;n<=6;n++) {
			int top=CROWN[9-n];
			p.box(0,top-2,n,0,top-1,n,Blocks.SEA_LANTERN);
			for (int s:SIDES) p.put(s,top-1,n,INK);
		}
		p.box(-1,49,2,1,49,2,DARK);
		p.box(-1,50,2,1,50,2,BEAM);
		p.box(-1,53,1,1,53,1,Blocks.DARK_OAK_SLAB);
		if (brewery) {
			p.put(-1,50,2,Blocks.BARREL);
			p.put(0,51,2,Blocks.BREWING_STAND);
			p.put(1,51,2,Blocks.FLOWER_POT);
		} else {
			p.put(-1,50,2,Blocks.BOOKSHELF);
			p.put(0,50,2,Blocks.CARTOGRAPHY_TABLE);
			p.put(-1,51,2,Blocks.LANTERN);
			p.put(1,51,2,Blocks.POTTED_BROWN_MUSHROOM);
		}
	}

	private static void mural(KingdomLot p) {
		for (int row=0;row<SAIL.length;row++) for (int x=-6;x<=6;x++) {
			int y=58-row;
			if (y>=CROWN[Math.abs(x)]) continue;
			char mark=SAIL[row].charAt(x+6);
			Block tile=switch (mark) {
				case 'o' -> Blocks.STAINED_GLASS.orange();
				case '+' -> Blocks.STAINED_GLASS.yellow();
				case '#' -> BEAM;
				case '|' -> Blocks.STRIPPED_OAK_WOOD;
				case '~' -> GREEN;
				case 'x' -> Blocks.CUT_COPPER.waxed().exposed();
				default -> DARK;
			};
			p.put(x,y,-10,tile);
			if (mark=='o' || mark=='+') p.put(x,y,-11,LAMP);
		}
		for (int x=-3;x<=3;x++) {
			p.put(x,52,-11,LAMP);
			p.put(x,52,-10,x==0?CHIP:Blocks.STAINED_GLASS.yellow());
		}
		p.box(-6,50,-9,6,50,-9,Blocks.TUFF_BRICK_SLAB);
		p.box(-4,50,-9,4,50,-9,BEAM);
		for (int s:SIDES) {
			p.box(6*s,50,-9,6*s,54,-9,battered(6*s,51,-9));
			p.put(s*5,50,-9,PALE);
			p.put(s*5,51,-9,PALE);
			p.put(s*5,52,-9,Blocks.LANTERN);
			p.stair(5*s,49,-8,Blocks.SPRUCE_STAIRS,Direction.NORTH);
		}
	}

	// A printer's plan of the crossing set in the iron floor below the threshold.
	private static void floor(KingdomLot p) {
		p.box(-7,48,-8,7,48,8,Blocks.IRON_BLOCK);
		p.box(-7,49,-8,7,49,8,Blocks.AIR);
		for (int s:SIDES) {
			p.box(-7,49,8*s,7,49,8*s,INK);
			p.box(7*s,49,-7,7*s,49,7,INK);
			for (int n=-2;n<=2;n++) {
				p.stair(n,49,8*s,Blocks.QUARTZ_STAIRS,s<0?Direction.NORTH:Direction.SOUTH);
				p.stair(n,49,3*s,Blocks.QUARTZ_STAIRS,s<0?Direction.SOUTH:Direction.NORTH);
				p.stair(3*s,49,n,Blocks.QUARTZ_STAIRS,s<0?Direction.EAST:Direction.WEST);
			}
		}
		for (int z=-7;z<=7;z++) {
			int offset=Math.abs(z)>5?4:Math.abs(z)>3?5:6;
			p.put(-offset,48,z,SEA);
			if (z>=0) p.put(offset,48,z,SEA);
			if (z==0 || Math.abs(z)==6) {
				p.put(-offset,47,z,LAMP);
				p.put(-offset,48,z,GRILLE);
			}
		}
		p.box(4,48,-1,6,48,-1,GREEN);
		p.box(4,48,0,4,48,2,GREEN);
		p.put(6,48,0,GREEN);
	}

	private static void transfer(KingdomLot p) {
		p.box(-2,49,-2,2,49,2,Blocks.IRON_BLOCK);
		p.put(0,49,0,Blocks.LODESTONE);
		p.put(0,50,0,STAMP);
		var piston=Blocks.PISTON.defaultBlockState().setValue(BlockStateProperties.FACING,Direction.DOWN);
		for (int s:SIDES) {
			p.box(-2,54,2*s,2,54,2*s,WHITE);
			p.box(2*s,54,-1,2*s,54,1,GRILLE);
			for (int t:SIDES) {
				p.put(2*s,49,2*t,DARK);
				p.box(2*s,50,2*t,2*s,52,2*t,Blocks.GLASS);
				p.c.state(27+2*s,53,42+2*t,piston);
				p.put(2*s,54,2*t,GREEN);
			}
			p.put(0,54,2*s,Blocks.SEA_LANTERN);
		}
		// The teller's lever only lights the relay. The four jaws are three blocks above the live wire.
		p.box(-4,49,1,-4,49,6,Blocks.RED_NETHER_BRICKS);
		p.put(-4,49,6,Blocks.POLISHED_BLACKSTONE);
		p.stair(-3,49,6,Blocks.POLISHED_BLACKSTONE_STAIRS,Direction.WEST);
		p.c.state(23,50,48,Blocks.LEVER.defaultBlockState()
				.setValue(BlockStateProperties.ATTACH_FACE,AttachFace.FLOOR)
				.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.NORTH));
		var lead=Blocks.REDSTONE_WIRE.defaultBlockState()
				.setValue(BlockStateProperties.NORTH_REDSTONE,RedstoneSide.SIDE)
				.setValue(BlockStateProperties.SOUTH_REDSTONE,RedstoneSide.SIDE);
		for (int z=44;z<=47;z++) p.c.state(23,50,z,lead);
		p.put(-4,50,1,Blocks.REDSTONE_LAMP);
		p.put(-4,51,1,Blocks.STAINED_GLASS.red());
	}

	private static void lamps(KingdomLot p) {
		for (int s:SIDES) {
			int x=s*4,z=s>0?5:-7;
			p.box(x,56,z,x,57,z,Blocks.IRON_CHAIN);
			p.put(x,55,z,BEAM);
			p.put(x,54,z,LAMP);
			p.put(x,53,z,Blocks.DARK_OAK_SLAB);
			p.at(x,z,0).shutter(0,54,1,Blocks.COPPER_TRAPDOOR.waxed().exposed());
			p.at(x,z,2).shutter(0,54,1,Blocks.COPPER_TRAPDOOR.waxed().exposed());
		}
	}

	private static void door(KingdomLot p) {
		p.box(-1,50,9,1,53,10,Blocks.AIR);
		p.box(-1,54,9,1,55,10,WHITE);
		p.put(0,54,10,Blocks.SEA_LANTERN);
		p.box(-1,49,9,1,49,10,Blocks.SMOOTH_STONE);
		for (int s:SIDES) {
			p.box(s*2,50,9,s*2,54,10,Blocks.QUARTZ_PILLAR);
			p.put(s*2,51,9,GREEN);
			p.put(s*2,53,9,Blocks.CHISELED_QUARTZ_BLOCK);
			p.corbel(s,53,9,Blocks.QUARTZ_STAIRS,s<0?Direction.WEST:Direction.EAST);
			p.put(s*2,55,9,WHITE);
			p.box(s*3,50,8,s*3,51,9,BED);
			p.put(s*3,52,8,Blocks.LANTERN);
			p.box(s*2,50,11,s*2,51,11,Blocks.AIR);
			p.put(s*2,54,11,WHITE);
			p.put(s*2,53,11,Blocks.IRON_CHAIN);
			p.hanging(s*2,52,11);
			p.put(s*2,49,11,Blocks.CHISELED_QUARTZ_BLOCK);
			p.box(s*3,50,11,s*3,54,11,INK);
		}
	}
}
