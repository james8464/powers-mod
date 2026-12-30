package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.powers.realm.worldgen.IrisfallHouse.BARK;
import static com.powers.realm.worldgen.IrisfallHouse.MILK;
import static com.powers.realm.worldgen.IrisfallHouse.OAK;
import static com.powers.realm.worldgen.IrisfallHouse.PEARL;
import static com.powers.realm.worldgen.IrisfallHouse.PINK;
import static com.powers.realm.worldgen.IrisfallHouse.PLUM;
import static com.powers.realm.worldgen.IrisfallHouse.SIDES;

/** There are eight places, one cake and two working book circles. */
final class IrisfallChamber {
	private static final Block ROSE=Blocks.WOOL.pink();
	private static final Block SNOW=Blocks.WOOL.white();
	private static final Block PETAL=Blocks.CARPET.pink();

	private IrisfallChamber() {}

	static void paint(KingdomLot p) {
		library(p);
		hanging(p);
		table(p);
		for (int s:SIDES) {
			// Floor lights under the rose and ivory lozenges at the aisle edges.
			for (int z=-3;z<=6;z++) for (int x=3;x<=5;x++) {
				int i=(z+3)%4;
				Block rug=i==1 || i==3 ? x==4 ? PETAL : Blocks.CARPET.white()
						: x==4 ? Blocks.CARPET.magenta() : PETAL;
				if (i==2 && x==4) p.put(4*s,0,z,PEARL);
				if (x==4 || z>-3 && z<6) p.put(x*s,1,z,rug);
			}
			p.box(7*s,1,-4,8*s,1,-1,Blocks.BOOKSHELF);
			p.box(7*s,2,-4,7*s,2,-1,Blocks.DARK_OAK_SLAB);
			p.put(7*s,2,-3,Blocks.CRAFTING_TABLE);
			p.put(7*s,2,-2,Blocks.LANTERN);
			p.box(6*s,1,7,8*s,1,8,Blocks.DARK_OAK_PLANKS);
			p.box(6*s,2,7,8*s,2,8,Blocks.PALE_OAK_SLAB);
			p.put(6*s,2,7,s<0 ? Blocks.POTTED_ALLIUM : Blocks.POTTED_CHERRY_SAPLING);
			p.put(7*s,2,8,Blocks.LANTERN);
			p.put(5*s,1,8,Blocks.BOOKSHELF);
			p.put(4*s,1,8,Blocks.CHERRY_SLAB);
			p.box(3*s,1,9,3*s,5,9,OAK);
			p.put(3*s,2,9,Blocks.CHISELED_TUFF_BRICKS);
			p.box(s*2,1,9,s*2,1,10,Blocks.CARPET.magenta());
		}
	}

	private static void library(KingdomLot p) {
		p.box(-3,1,-9,3,4,-9,PLUM);
		p.box(-2,2,-9,2,3,-9,Blocks.BOOKSHELF);
		p.box(-3,4,-9,3,4,-9,PINK);
		p.box(-3,1,-8,3,1,-8,MILK);
		p.workstation(0,1,-8,Blocks.LECTERN);
		for (int s:SIDES) {
			p.put(2*s,2,-8,Blocks.POTTED_ALLIUM);
			p.put(3*s,1,-8,Blocks.CHISELED_QUARTZ_BLOCK);
			p.put(3*s,2,-8,Blocks.LANTERN);
			p.box(3*s,2,-9,3*s,5,-9,BARK);
			p.box(4*s,1,-8,8*s,3,-8,Blocks.BOOKSHELF);
			p.box(4*s,4,-8,8*s,4,-8,OAK);
			for (int x:new int[]{4,8}) {
				int end=x==4 ? -5 : -6;
				p.box(x*s,1,-7,x*s,2,end,Blocks.BOOKSHELF);
				p.box(x*s,3,-7,x*s,3,end,Blocks.CHERRY_SLAB);
				p.box(x*s,3,-8,x*s,5,-8,OAK);
			}
			p.put(6*s,0,-6,Blocks.GLAZED_TERRACOTTA.magenta());
			p.put(6*s,1,-6,Blocks.ENCHANTING_TABLE);
			p.put(6*s,1,-4,PETAL);
			p.put(5*s,1,-4,Blocks.CARPET.white());
		}
	}

	private static void hanging(KingdomLot p) {
		// A folded rose banner behind the speaker. Two cream pendants
		// hang lower and a little further into the room over the books.
		String[] ribbon={"..p.p..",".pwrpp.","pwprppp","ppppppp",".ppppp.","..ppp..","...p..."};
		for (int row=0;row<ribbon.length;row++) for (int x=-3;x<=3;x++) {
			char stitch=ribbon[row].charAt(x+3);
			if (stitch!='.') p.put(x,11-row,-9,stitch=='w' ? SNOW : stitch=='r' ? Blocks.WOOL.magenta() : ROSE);
		}
		p.put(0,8,-9,PEARL);
		p.put(0,8,-8,Blocks.STAINED_GLASS.pink());
		for (int s:SIDES) {
			p.box(s,12,-9,s,16,-9,Blocks.IRON_CHAIN);
			p.put(s,17,-9,OAK);
			p.box(6*s,7,-7,6*s,9,-7,Blocks.IRON_CHAIN);
			p.box(5*s,10,-7,6*s,10,-7,BARK);
			p.box(5*s,6,-7,7*s,6,-7,SNOW);
			p.put(5*s,7,-7,SNOW);
			p.put(7*s,7,-7,SNOW);
			p.put(6*s,5,-7,ROSE);
			int x=s*3;
			p.box(x,7,-5,x,7,5,OAK);
			for (int z:new int[]{-5,5}) {
				p.box(x,8,z,x,10,z,Blocks.IRON_CHAIN);
				p.put(x,7,z,PLUM);
			}
			for (int z:new int[]{-4,-1,2,4}) {
				p.put(x,7,z,PINK);
				p.hanging(x,6,z);
			}
			p.corbel(x,6,-5,Blocks.CHERRY_STAIRS,Direction.SOUTH);
			p.corbel(x,6,5,Blocks.CHERRY_STAIRS,Direction.NORTH);
		}
	}

	private static void table(KingdomLot p) {
		p.box(-1,1,-2,1,1,4,Blocks.PALE_OAK_PLANKS);
		p.box(0,1,-2,0,1,4,PINK);
		p.box(0,2,-2,0,2,4,PETAL);
		p.put(0,2,0,Blocks.CAKE);
		p.put(0,2,2,Blocks.POTTED_WHITE_TULIP);
		for (int z:new int[]{-2,4}) {
			p.put(0,1,z,ROSE);
			p.put(0,2,z,Blocks.CARPET.white());
			for (int s:SIDES) p.put(s,1,z,OAK);
		}
		for (int s:SIDES) {
			for (int z=-2;z<=4;z+=2) {
				p.stair(s*2,1,z,Blocks.DARK_OAK_STAIRS,s<0 ? Direction.WEST : Direction.EAST);
				if (z==4 && s>0) continue;
				p.put(s,2,z,Blocks.BIRCH_PRESSURE_PLATE);
			}
			int z=s<0 ? 3 : -1;
			p.c.state(s,2,z,Blocks.CANDLE.defaultBlockState().setValue(BlockStateProperties.CANDLES,s<0 ? 2 : 3)
					.setValue(BlockStateProperties.LIT,true));
		}
	}
}
