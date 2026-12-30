package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ScaffoldingBlock;

import static com.powers.realm.worldgen.OchreHall.BEAM;
import static com.powers.realm.worldgen.OchreHall.STUD;
import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.WEST;

final class SunsetMural {
	// Sun beyond the saddle, with a streak of its reflection in the inlet.
	private static final String[] INLET={
			"PPPPPOOOOOOPPP",
			"POOOOOOOYYOOOP",
			"OOOOWOOYSSYOOO",
			"YYYWGWOYSSYYYY",
			"YYWWGGWYYYYOOG",
			"YGDDGGGGYOOOGD",
			"GDDGGGGGGOOGDD",
			"DGGGTTTYYYTGDD",
			"DDTTGTTTYYTTTG",
			"GTTTTOYTTYYTTT",
			"TTGTTTTTYTTTTG"
	};
	private static final int[] SIDES={-1,1};

	private SunsetMural() {}

	static void paint(KingdomCanvas c) {
		var p=new KingdomLot(c,0,0,0);
		if (c.near(-10,12,11,18)) arch(p);
		if (c.near(-13,-17,14,11)) studio(p);
		if (c.near(-10,-12,11,12)) scaffold(c,p);
	}

	private static Block pigment(char colour) {
		return switch (colour) {
			case 'P' -> Blocks.DYED_TERRACOTTA.magenta();
			case 'O' -> Blocks.DYED_TERRACOTTA.orange();
			case 'Y' -> Blocks.CONCRETE.yellow();
			case 'S' -> Blocks.OCHRE_FROGLIGHT;
			case 'W' -> Blocks.CALCITE;
			case 'D' -> Blocks.DYED_TERRACOTTA.blue();
			case 'G' -> Blocks.DARK_PRISMARINE;
			default -> Blocks.PRISMARINE_BRICKS;
		};
	}

	private static void arch(KingdomLot p) {
		p.box(-8,1,17,9,14,17,BEAM);
		for (int row=0;row<INLET.length;row++) for (int i=0;i<14;i++)
			p.put(i-6,13-row,17,pigment(INLET[row].charAt(i)));
		p.box(-7,2,16,8,2,16,Blocks.POLISHED_ANDESITE);
		p.box(-6,2,15,7,2,15,Blocks.STONE_BRICK_SLAB);
		for (int s:SIDES) {
			int x=s<0 ? -8 : 9;
			p.box(x-s,1,15,x+s,2,17,Blocks.STONE_BRICKS);
			p.box(x,3,15,x,9,17,Blocks.POLISHED_ANDESITE);
			p.box(x-s,3,16,x-s,10,16,Blocks.STONE_BRICKS);
			p.box(x-s,9,15,x+s,9,16,Blocks.STONE_BRICKS);
			p.put(x,9,15,Blocks.CHISELED_STONE_BRICKS);
			p.box(x,3,14,x,4,14,Blocks.CHISELED_STONE_BRICKS);
			p.put(x,5,14,Blocks.LANTERN);
			for (int i=0;i<=7;i++) {
				int h=switch(i) { case 0 -> 11; case 1 -> 12; case 2 -> 13; case 3,4 -> 14; default -> 15; };
				int a=x-i*s;
				p.box(a,h-1,15,a,h,16,Blocks.STONE_BRICKS);
				p.stair(a,h+1,15,Blocks.STONE_BRICK_STAIRS,s<0 ? EAST : WEST);
				p.corbel(a,h-2,15,Blocks.POLISHED_ANDESITE_STAIRS,s<0 ? WEST : EAST);
			}
			p.put(x-8*s,14,15,Blocks.CHISELED_STONE_BRICKS);
			p.put(x-8*s,15,15,STUD);
			p.put(x-8*s,16,15,Blocks.POLISHED_ANDESITE_SLAB);
			p.put(x-3*s,1,16,Blocks.STONE_BRICKS);
		}
	}

	private static void studio(KingdomLot p) {
		var desk=p.at(0,-17,0);
		for (int x=-8;x<=-3;x++) desk.workstation(x,1,0,Blocks.BARREL);
		desk.put(-6,2,0,Blocks.BOOKSHELF);
		desk.put(-8,2,0,Blocks.LANTERN);
		desk.put(-3,2,0,Blocks.POTTED_ORANGE_TULIP);
		desk.workstation(-5,1,1,Blocks.LECTERN);
		desk.put(-5,3,0,Blocks.BIRCH_PLANKS);
		desk.shutter(-5,3,1,Blocks.BIRCH_TRAPDOOR);
		desk.box(-6,4,0,-4,4,0,Blocks.DARK_OAK_SLAB);

		// The inlaid sun on the floor lines up with the one over the inlet.
		for (int x=-4;x<=5;x++) for (int z=-5;z<=5;z++) {
			int r=Math.min(Math.abs(x),Math.abs(x-1))+Math.abs(z);
			if (r>5 || r==4) continue;
			p.put(x,0,z,r==5 ? Blocks.ACACIA_PLANKS : r==3 ? BEAM : r==2 ? STUD
					: r==1 ? Blocks.BIRCH_PLANKS : Blocks.OCHRE_FROGLIGHT);
		}
		for (int s:SIDES) {
			int x=s<0 ? -7 : 8;
			for (int d:SIDES) {
				p.box(x,1,d*3,x,1,d*5,Blocks.SPRUCE_SLAB);
				p.stair(x,1,d*3,Blocks.ACACIA_STAIRS,s<0 ? WEST : EAST);
				p.put(x,1,d*6,BEAM);
				p.put(x,2,d*6,Blocks.LANTERN);
			}
		}
		// A stretcher on trestles and a stack of timber under the west gallery.
		p.box(-13,1,-7,-12,1,-3,BEAM);
		p.box(-13,2,-6,-13,2,-3,Blocks.STRIPPED_ACACIA_WOOD);
		p.put(-12,2,-6,Blocks.STONECUTTER);
		p.box(5,1,-16,8,1,-16,Blocks.BIRCH_PLANKS);
		p.put(5,2,-16,Blocks.LANTERN);
		p.put(6,2,-16,Blocks.CARPET.orange());
		p.workstation(8,2,-16,Blocks.GRINDSTONE);
		p.put(9,1,-16,Blocks.CRAFTING_TABLE);
		p.put(-12,1,10,Blocks.CARTOGRAPHY_TABLE);
		p.put(-12,2,10,Blocks.LANTERN);
		p.put(-12,1,9,Blocks.WATER_CAULDRON);
	}

	private static void scaffold(KingdomCanvas c,KingdomLot p) {
		for (int x:new int[]{-9,10}) {
			for (int z=-12;z<=12;z++) {
				tower(c,x,z,Math.abs(Math.floorMod(z,8)-4));
			}
			int post=x<0 ? -10 : 11;
			var rail=p.at(post,0,1);
			for (int z=-15;z<=15;z++) {
				if (z%4==0) continue;
				rail.across(z,9,0,Blocks.DARK_OAK_FENCE);
			}
		}
		for (int z:new int[]{-12,12}) for (int x=-8;x<10;x++) {
			int gap=Math.min(Math.min(x+9,10-x),Math.min(Math.abs(x+4),Math.abs(x-5)));
			tower(c,x,z,gap);
		}
	}

	private static void tower(KingdomCanvas c,int x,int z,int gap) {
		var bamboo=Blocks.SCAFFOLDING.defaultBlockState().setValue(ScaffoldingBlock.DISTANCE,gap)
				.setValue(ScaffoldingBlock.BOTTOM,gap>0);
		if (gap==0) for (int y=1;y<=16;y++) c.state(x,y,z,bamboo);
		else {
			c.state(x,8,z,bamboo);
			c.state(x,16,z,bamboo);
		}
	}
}
