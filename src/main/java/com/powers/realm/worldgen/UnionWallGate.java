package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.powers.realm.worldgen.UnionWall.BEAM;
import static com.powers.realm.worldgen.UnionWall.CAP;
import static com.powers.realm.worldgen.UnionWall.CLOTH;
import static com.powers.realm.worldgen.UnionWall.FIELD;
import static com.powers.realm.worldgen.UnionWall.GLASS;
import static com.powers.realm.worldgen.UnionWall.GOLD;
import static com.powers.realm.worldgen.UnionWall.GREY;
import static com.powers.realm.worldgen.UnionWall.IRON;
import static com.powers.realm.worldgen.UnionWall.KEY;
import static com.powers.realm.worldgen.UnionWall.LIGHT;
import static com.powers.realm.worldgen.UnionWall.LIP;
import static com.powers.realm.worldgen.UnionWall.OAK;
import static com.powers.realm.worldgen.UnionWall.RIB;
import static com.powers.realm.worldgen.UnionWall.SEAM;
import static com.powers.realm.worldgen.UnionWall.SIDES;
import static com.powers.realm.worldgen.UnionWall.SILVER;
import static com.powers.realm.worldgen.UnionWall.STUD;
import static com.powers.realm.worldgen.UnionWall.TEAL;
import static com.powers.realm.worldgen.UnionWall.TOE;

/** The open leaves turn into the barrel vault. The guard desks look into the city. */
final class UnionWallGate {
	private static final Block STEP=Blocks.SMOOTH_QUARTZ_STAIRS;
	private static final int[] ARCH={19,19,18,18,17,16,14};

	private UnionWallGate() {}

	static void paint(KingdomLot p) {
		if (!p.near(-24,-16,24,13)) return;
		road(p);
		for (int s:SIDES) {
			p.box(s*7,1,-8,s*9,23,8,FIELD);
			p.box(s*7,1,-8,s*9,3,8,GREY);
			p.box(s*7,9,-8,s*9,10,8,SILVER);
			p.box(s*7,12,-8,s*9,12,8,LIP);
			leaf(p,s);
			guard(p,s);
			yard(p,s);
		}
		for (int x=-6;x<=6;x++) {
			int h=ARCH[Math.abs(x)];
			p.box(x,h,-8,x,23,8,FIELD);
			for (int z=-6;z<=6;z+=6) {
				p.box(x,h-1,z,x,h,z,LIP);
				if (x!=0 && h!=ARCH[Math.abs(x)-1]) p.corbel(x,h-2,z,STEP,x>0 ? Direction.EAST : Direction.WEST);
			}
		}
		p.box(-9,24,-8,9,24,8,Blocks.SMOOTH_STONE);
		// An iron grille is held above a full eleven-block carriage clearance.
		for (int x=-5;x<=5;x++) {
			p.put(x,15,-3,BEAM);
			p.box(x,16,-3,x,18,-3,Blocks.DARK_OAK_FENCE);
			if ((x&1)==0) {
				p.put(x,15,-3,STUD);
				p.put(x,14,-3,Blocks.IRON_BARS);
			}
		}
		for (int s:SIDES) {
			p.box(3*s,14,1,3*s,17,1,Blocks.IRON_CHAIN);
			p.hanging(3*s,13,1);
		}
		facade(p,true);
		facade(p.at(0,0,2),false);
		windlass(p);
		p.put(7,2,9,STUD);
	}

	private static void road(KingdomLot p) {
		p.box(-6,0,-11,6,0,10,Blocks.STONE_BRICKS);
		p.box(-2,0,-11,2,0,10,Blocks.SMOOTH_STONE);
		for (int s:SIDES) {
			p.box(4*s,0,-11,4*s,0,10,GREY);
			p.box(5*s,0,-11,5*s,0,10,SILVER);
			for (int z=-9;z<=9;z+=6) p.put(4*s,0,z,KEY);
		}
		p.box(-5,0,-8,5,0,-8,LIP);
		p.box(-5,0,8,5,0,8,LIP);
		p.put(0,0,-8,KEY);
		p.put(0,0,8,KEY);
	}

	private static void leaf(KingdomLot p,int s) {
		int x=s*6;
		var stud=Blocks.OAK_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS,Direction.Axis.X);
		p.box(x,1,0,x,11,6,Blocks.OAK_PLANKS);
		for (int z=0;z<=6;z++) {
			int top=12+Math.min(3,(6-z)*2/3);
			p.box(x,12,z,x,top,z,OAK);
			p.put(x,top,z,BEAM);
			p.put(x,3+z,z,OAK);
			if (z==0 || z==6) p.box(x,1,z,x,top,z,BEAM);
			for (int y=2;y<=10;y+=4) {
				p.put(x,y,z,Blocks.DARK_OAK_PLANKS);
				if ((z&1)==0) p.state(x,y,z,stud);
			}
		}
		p.box(x,1,7,x,12,7,Blocks.OAK_LOG);
		for (int y=2;y<=10;y+=4) p.put(x,y,7,STUD);
		p.put(x,5,1,Blocks.CHISELED_DEEPSLATE);
		p.put(x,4,1,GOLD);
	}

	private static void guard(KingdomLot p,int s) {
		int x=7*s;
		p.box(x,0,-6,10*s,0,-1,Blocks.SPRUCE_PLANKS);
		p.box(x,1,-6,10*s,5,-1,Blocks.AIR);
		p.box(x,1,-6,x,5,-6,BEAM);
		p.box(x,1,-1,x,5,-1,BEAM);
		p.box(x,5,-5,x,5,-2,OAK);
		p.box(x,1,-3,x,1,-2,Blocks.SPRUCE_PLANKS);
		p.put(x,2,-2,Blocks.LANTERN);
		p.workstation(8*s,1,-2,s>0 ? Blocks.CARTOGRAPHY_TABLE : Blocks.FLETCHING_TABLE);
		p.stair(9*s,1,-2,Blocks.SPRUCE_STAIRS,s>0 ? Direction.EAST : Direction.WEST);
		p.box(8*s,1,-6,9*s,2,-6,Blocks.BOOKSHELF);
		p.put(8*s,3,-6,s>0 ? Blocks.POTTED_CORNFLOWER : Blocks.POTTED_POPPY);
		p.put(9*s,3,-6,Blocks.LANTERN);
		p.put(8*s,1,-1,Blocks.BARREL);
		p.put(9*s,1,-1,Blocks.CRAFTING_TABLE);
		p.box(6*s,8,-6,6*s,9,-1,SILVER);
		p.box(6*s,7,-5,6*s,7,-2,Blocks.DARK_OAK_SLAB);
		p.box(6*s,10,-4,6*s,12,-4,RIB);
	}

	private static void yard(KingdomLot p,int s) {
		p.box(6*s,0,-13,21*s,0,-11,Blocks.STONE_BRICKS);
		p.box(18*s,0,-14,20*s,0,-10,SILVER);
		p.box(8*s,0,-12,16*s,0,-12,Blocks.SMOOTH_STONE);
		p.box(12*s,1,-10,15*s,1,-10,Blocks.SPRUCE_SLAB);
		p.box(12*s,1,-9,15*s,1,-9,BEAM);
		for (int x=12;x<=15;x++) p.stair(s*x,2,-9,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
		p.put(s*11,1,-10,Blocks.BARREL);
		p.put(s*11,2,-10,Blocks.LANTERN);
		p.put(s*16,1,-10,Blocks.BARREL);
		p.put(s*16,2,-10,Blocks.POTTED_OXEYE_DAISY);
		p.box(13*s,1,-14,16*s,1,-14,Blocks.AZALEA_LEAVES);
		p.put(s*14,1,-15,Blocks.FLOWERING_AZALEA_LEAVES);
		p.put(s*15,1,-15,Blocks.AZALEA_LEAVES);
		p.put(s*15,2,-14,Blocks.FLOWERING_AZALEA_LEAVES);
		p.box(21*s,0,-13,23*s,0,-10,Blocks.MOSS_BLOCK);
		p.put(22*s,1,-12,Blocks.WHITE_TULIP);
		p.put(23*s,1,-11,Blocks.OXEYE_DAISY);
		p.put(22*s,1,-10,s<0 ? Blocks.POPPY : Blocks.CORNFLOWER);
	}

	private static void facade(KingdomLot p,boolean south) {
		for (int s:SIDES) {
			p.box(7*s,1,9,9*s,3,9,TOE);
			p.box(7*s,4,9,9*s,11,9,SILVER);
			p.box(8*s,1,10,9*s,2,10,GREY);
			p.stair(8*s,3,10,Blocks.POLISHED_DIORITE_STAIRS,Direction.NORTH);
			p.stair(9*s,3,10,Blocks.POLISHED_DIORITE_STAIRS,Direction.NORTH);
			p.box(8*s,4,10,8*s,11,10,RIB);
			p.box(7*s,10,9,9*s,11,11,LIP);
			p.put(8*s,11,11,KEY);
			p.put(8*s,10,11,SEAM);
			p.box(8*s,7,11,8*s,9,11,Blocks.IRON_CHAIN);
			p.hanging(8*s,6,11);
			p.box(7*s,12,9,8*s,20,9,RIB);
			p.box(7*s,12,10,7*s,13,10,LIP);
			p.put(7*s,14,10,KEY);
			p.box(9*s,13,9,9*s,22,9,BEAM);
			p.box(9*s,16,10,9*s,21,10,CLOTH[south==(s>0) ? 6 : 0]);
			p.put(9*s,21,10,STUD);
			p.put(9*s,18,10,Blocks.WOOL.white());
			p.put(9*s,15,10,GOLD);
		}
		for (int x=-6;x<=6;x++) {
			int h=ARCH[Math.abs(x)];
			p.box(x,h,9,x,22,9,SILVER);
			p.box(x,h,10,x,h+1,10,LIP);
			p.put(x,h+2,10,SEAM);
			if (x==0 || Math.abs(x)==4) p.put(x,h,10,KEY);
			if (Math.abs(x)>=4) p.corbel(x,h-1,10,STEP,x>0 ? Direction.EAST : Direction.WEST);
		}
		p.box(-9,23,9,9,24,9,LIP);
		for (int x=-9;x<=9;x++) {
			if (x%3==0) p.corbel(x,23,10,STEP,Direction.NORTH);
			p.put(x,24,10,FIELD);
			p.put(x,25,10,GREY);
			if (x%3!=0) p.put(x,26,10,CAP);
		}
		p.put(0,20,11,Blocks.GOLD_BLOCK);
		p.put(0,21,11,LIGHT);
		p.put(0,22,11,KEY);
		for (int s:SIDES) {
			p.put(s,21,11,STUD);
			p.put(s,22,11,LIP);
		}
		lanternGallery(p,south);
	}

	private static void lanternGallery(KingdomLot p,boolean south) {
		p.box(-9,25,7,9,25,7,BEAM);
		for (int x=-8;x<=8;x+=2) {
			p.box(x,26,7,x,33,7,BEAM);
			p.put(x,26,8,STUD);
			p.corbel(x,32,8,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
			p.put(x,33,8,OAK);
		}
		for (int i=0;i<7;i++) {
			int x=2*i-6;
			p.box(x,27,7,x,31,7,GLASS[south ? i : 6-i]);
			p.put(x,30,6,LIGHT);
			p.put(x,31,8,KEY);
			p.put(x,27,8,Blocks.POLISHED_DIORITE_SLAB);
		}
		for (int x=-9;x<=9;x+=2) {
			if (Math.abs(x)==9) p.box(x,26,7,x,32,7,OAK);
			else {
				p.box(x,26,7,x,32,7,FIELD);
				p.box(x,27,8,x,31,8,RIB);
				p.put(x,32,8,SILVER);
			}
		}
		p.box(-9,33,7,9,33,9,BEAM);
		p.box(-9,34,8,9,34,9,IRON);
		for (int x=-9;x<=9;x++) {
			p.stair(x,34,10,Blocks.DEEPSLATE_TILE_STAIRS,Direction.NORTH);
			for (int i=0;i<=7;i++) {
				int y=i<=2 ? 35+i : 38+(i-3)/2;
				p.put(x,y,8-i,x%4==0 ? SEAM : TEAL);
				p.stair(x,y,9-i,Blocks.DEEPSLATE_TILE_STAIRS,Direction.NORTH);
			}
		}
	}

	private static void windlass(KingdomLot p) {
		p.box(-9,33,-6,9,33,6,Blocks.OAK_PLANKS);
		p.box(-9,40,0,9,40,0,IRON);
		p.box(-9,41,0,9,41,0,SEAM);
		for (int x=-8;x<=8;x+=4) {
			p.box(x,32,-6,x,32,6,BEAM);
			p.put(x,42,0,STUD);
			if (x%8==0) {
				p.box(x,30,0,x,31,0,Blocks.IRON_CHAIN);
				p.hanging(x,29,0);
			}
		}
		for (int s:SIDES) {
			p.box(6*s,24,-6,9*s,24,6,Blocks.SMOOTH_STONE);
			p.box(5*s,25,-5,5*s,28,-5,BEAM);
			p.box(2*s,25,-5,2*s,28,-5,BEAM);
			p.put(2*s,28,-4,STUD);
			p.put(5*s,28,-4,STUD);
			p.box(2*s,28,-5,5*s,28,-5,OAK);
			p.box(3*s,25,-5,3*s,27,-5,Blocks.IRON_CHAIN);
			p.box(4*s,25,-5,4*s,27,-5,Blocks.IRON_CHAIN);
			p.box(3*s,25,5,6*s,25,5,Blocks.SPRUCE_PLANKS);
			p.put(4*s,25,5,s>0 ? Blocks.CARTOGRAPHY_TABLE : Blocks.CRAFTING_TABLE);
			p.put(6*s,26,5,Blocks.LANTERN);
			p.stair(4*s,25,4,Blocks.SPRUCE_STAIRS,Direction.NORTH);
			p.put(7*s,25,5,Blocks.BARREL);
		}
	}
}
