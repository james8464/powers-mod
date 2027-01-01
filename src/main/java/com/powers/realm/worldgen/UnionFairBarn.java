package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.powers.realm.worldgen.UnionWardTimber.BEAM;
import static com.powers.realm.worldgen.UnionWardTimber.BOARD;
import static com.powers.realm.worldgen.UnionWardTimber.BOTH;
import static com.powers.realm.worldgen.UnionWardTimber.COPPER;
import static com.powers.realm.worldgen.UnionWardTimber.CUT;
import static com.powers.realm.worldgen.UnionWardTimber.GLASS;
import static com.powers.realm.worldgen.UnionWardTimber.LIP;
import static com.powers.realm.worldgen.UnionWardTimber.OAK;
import static com.powers.realm.worldgen.UnionWardTimber.POST;
import static com.powers.realm.worldgen.UnionWardTimber.SILL;
import static com.powers.realm.worldgen.UnionWardTimber.SLAB;
import static com.powers.realm.worldgen.UnionWardTimber.STEP;
import static com.powers.realm.worldgen.UnionWardTimber.TRIM;
import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** A passing place for empty carts, a hay loft and the cider press at the north end of the fair. */
final class UnionFairBarn {
	private static final Block RED=Blocks.DYED_TERRACOTTA.red(), CREAM=Blocks.DYED_TERRACOTTA.white();
	private static final int[] ROOF={21,20,19,18,17,16,15,13,11,10,9};
	private UnionFairBarn() {}

	static void paint(KingdomLot yard) {
		var p=yard.at(76,70,2);
		p.box(-9,0,-20,9,0,0,SILL);
		p.box(-8,0,-19,8,0,-1,BOARD);
		p.box(-2,0,-20,2,0,0,Blocks.PACKED_MUD);
		for (int s:BOTH) {
			p.box(9*s,1,-20,9*s,8,0,RED);
			p.box(9*s,1,-20,9*s,2,0,CUT);
			p.box(3*s,7,-19,8*s,7,-1,BOARD);
			for (int z=0;z>=-20;z-=5) {
				p.box(9*s,1,z,9*s,9,z,POST);
				p.box(3*s,1,z,3*s,14,z,POST);
				p.box(3*s,6,z,9*s,6,z,BEAM);
				p.box(3*s,6,z,3*s,7,z,COPPER);
				p.box(3*s,10,z,3*s,11,z,BEAM);
				if (z<0) {
					var f=p.at(s*9,z+2,s<0?1:3);
					f.across(0,4,0,GLASS);
					f.across(0,5,0,GLASS);
				}
			}
			for (int z:new int[]{-5,-10,-15}) {
				p.box(4*s,1,z,8*s,2,z,BOARD);
				for (int x=4;x<=8;x++) p.across(x*s,3,z,Blocks.SPRUCE_FENCE);
			}
			for (int z:new int[]{-3,-8,-13,-18}) {
				p.put(7*s,1,z,Blocks.HAY_BLOCK);
				p.put(8*s,1,z,Blocks.WATER_CAULDRON);
				p.put(7*s,1,z-1,Blocks.HAY_BLOCK);
				if (z< -8) p.put(7*s,2,z,Blocks.HAY_BLOCK);
			}
		}
		for (int z=-5;z>=-15;z-=5) {
			p.box(-8,12,z,8,12,z,BEAM);
			p.box(0,9,z,0,11,z,Blocks.IRON_CHAIN);
			p.hanging(0,8,z);
		}
		for (int x=-10;x<=10;x++) {
			int a=Math.abs(x),h=ROOF[a];
			for (int z=-22;z<=2;z++) {
				p.box(x,h-1,z,x,h,z,BEAM);
				if (a==0) p.put(x,h+1,z,LIP);
				else p.stair(x,h,z,z==2 || z==-22?TRIM:STEP,x<0?EAST:WEST);
			}
			if (a<=9) {
				for (int z:new int[]{0,-20}) p.box(x,a<3?7:1,z,x,h-1,z,a==3 || a==9?POST:RED);
			}
		}
		for (int t:new int[]{0,2}) {
			var face=p.at(0,t==0?0:-20,t);
			face.box(-9,7,0,9,7,0,BEAM);
			for (int s:BOTH) {
				face.box(4*s,1,1,7*s,6,1,BOARD);
				face.box(4*s,2,1,7*s,2,1,BEAM);
				face.box(4*s,5,1,7*s,5,1,BEAM);
				face.line(4*s,2,1,7*s,5,1,POST);
				face.box(s*3,1,1,s*3,7,1,BEAM);
				face.put(s*3,7,2,COPPER);
				face.put(s*3,5,2,BEAM);
				face.put(s*3,6,2,Blocks.LANTERN);
				face.line(s*6,11,1,s*1,16,1,CREAM);
				face.line(s*6,12,1,s*1,17,1,CREAM);
				face.box(s*4,8,0,s*4,10,0,Blocks.STAINED_GLASS.yellow());
			}
			face.box(-2,9,0,2,13,0,CREAM);
			face.box(-1,10,0,1,12,0,Blocks.STAINED_GLASS.orange());
			face.put(0,11,0,Blocks.OCHRE_FROGLIGHT);
			face.box(0,8,1,0,17,1,BEAM);
			face.box(-3,14,1,3,14,1,BEAM);
		}
		p.box(-3,7,-19,3,7,-16,BOARD);
		p.box(-7,8,-18,-5,10,-12,Blocks.HAY_BLOCK);
		p.box(-6,11,-17,-5,11,-14,Blocks.HAY_BLOCK);
		p.box(4,8,-14,6,9,-11,Blocks.HAY_BLOCK);
		p.box(4,1,-3,4,8,-3,BEAM);
		for (int y=1;y<=7;y++) p.state(4,y,-2,Blocks.LADDER.defaultBlockState()
				.setValue(BlockStateProperties.HORIZONTAL_FACING,SOUTH));
		p.put(5,8,-3,Blocks.LANTERN);
		paddock(yard);
	}

	private static void paddock(KingdomLot p) {
		for (int z=73;z<=85;z++) {
			for (int x:new int[]{89,100}) p.at(x,z,1).across(0,1,0,Blocks.OAK_FENCE);
		}
		for (int z:new int[]{73,85}) {
			for (int x=90;x<100;x++) p.across(x,1,z,Blocks.OAK_FENCE);
			for (int x:new int[]{89,100}) {
				p.put(x,1,z,POST);
				p.put(x,2,z,SLAB);
			}
		}
		p.put(94,1,73,Blocks.OAK_FENCE_GATE);
		p.box(91,1,83,94,1,83,Blocks.HAY_BLOCK);
		p.box(92,2,83,93,2,83,Blocks.HAY_BLOCK);
		p.box(98,1,80,98,1,83,Blocks.WATER_CAULDRON);
		p.box(90,0,74,96,0,75,Blocks.COARSE_DIRT);
		p.put(98,1,76,Blocks.DANDELION);
	}

	static void press(KingdomLot p) {
		p.box(-10,0,-6,10,0,4,CUT);
		p.box(-9,0,-5,9,0,3,BOARD);
		for (int x:new int[]{-9,-3,3,9}) {
			for (int z:new int[]{-5,3}) p.box(x,1,z,x,6,z,POST);
			p.box(x,6,-5,x,6,3,BEAM);
			p.hanging(x,5,1);
		}
		p.box(-10,6,-5,10,6,-5,BEAM);
		p.box(-10,6,3,10,6,3,BEAM);
		for (int z=-7;z<=5;z++) {
			int y=7+Math.min(z+7,5-z);
			p.box(-11,y,z,11,y,z,BEAM);
			for (int x=-11;x<=11;x++) p.stair(x,y+1,z,Math.abs(x)==11?TRIM:STEP,z< -1?SOUTH:NORTH);
		}
		p.box(-2,1,-3,2,1,1,SILL);
		p.box(-2,2,-2,2,2,0,RED);
		p.box(-2,3,-2,2,3,0,BEAM);
		p.box(0,4,-1,0,12,-1,POST);
		p.box(-4,5,-1,4,5,-1,OAK);
		p.box(-8,1,-4,-6,1,-4,Blocks.BARREL);
		p.box(5,1,2,8,1,2,BOARD);
		p.put(6,2,2,Blocks.CAKE);
		p.put(8,2,2,Blocks.POTTED_AZURE_BLUET);
		p.box(-7,1,0,-6,1,1,Blocks.HAY_BLOCK);
	}

	static void grove(KingdomLot p) {
		maypole(p.at(34,90,0));
		for (int[] cell:new int[][]{{20,86,1},{25,94,2},{47,88,0},{53,95,3}}) {
			var tree=p.at(cell[0],cell[1],cell[2]);
			tree.box(0,1,0,0,7,0,Blocks.OAK_LOG);
			tree.box(0,4,0,3,4,0,Blocks.OAK_WOOD);
			tree.box(-2,5,0,-2,6,0,Blocks.OAK_WOOD);
			tree.box(-2,6,-1,1,6,1,Blocks.OAK_WOOD);
			tree.box(-3,7,-2,2,8,2,Blocks.OAK_LEAVES);
			tree.box(-2,9,-1,1,9,1,Blocks.AZALEA_LEAVES);
			tree.box(2,5,-2,4,6,1,Blocks.OAK_LEAVES);
			tree.box(3,5,1,4,6,1,Blocks.FLOWERING_AZALEA_LEAVES);
			tree.box(-4,6,-1,-3,7,2,Blocks.OAK_LEAVES);
			tree.hanging(1,3,0);
			tree.put(2,1,-1,Blocks.OXEYE_DAISY);
			tree.put(-1,1,2,Blocks.POPPY);
			tree.put(0,1,3,Blocks.DANDELION);
		}
	}

	private static void maypole(KingdomLot p) {
		p.box(-1,0,-1,1,0,1,CUT);
		p.box(0,1,0,0,12,0,POST);
		p.put(0,13,0,Blocks.GOLD_BLOCK);
		for (int t=0;t<4;t++) {
			var f=p.at(0,0,t);
			Block colour=switch (t) {
				case 0 -> Blocks.WOOL.lime();
				case 1 -> Blocks.WOOL.orange();
				case 2 -> Blocks.WOOL.pink();
				default -> Blocks.WOOL.cyan();
			};
			f.line(0,11,0,0,6,5,colour);
			f.line(0,10,0,0,5,5,colour);
			f.box(0,1,5,0,4,5,Blocks.OAK_FENCE);
			f.box(0,5,5,1,5,5,BEAM);
			f.hanging(1,4,5);
			f.box(-1,1,7,1,1,7,SLAB);
		}
	}
}
