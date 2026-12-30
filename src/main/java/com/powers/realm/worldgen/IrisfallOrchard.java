package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.IrisfallHouse.BARK;
import static com.powers.realm.worldgen.IrisfallHouse.PEARL;
import static com.powers.realm.worldgen.IrisfallHouse.PINK;
import static com.powers.realm.worldgen.IrisfallHouse.SIDES;
import static com.powers.realm.worldgen.IrisfallHouse.road;
import static com.powers.realm.worldgen.IrisfallHouse.walk;

/** A line of low lamps on the long stair. Beyond the last flight the
 * path divides, with the narrow gravel turn reserved for the garden. */
final class IrisfallOrchard {
	private static final Block KERB=Blocks.POLISHED_ANDESITE;
	private static final Block STONE=Blocks.STONE_BRICKS;
	private static final Block TILE=Blocks.STONE_BRICK_STAIRS;
	private static final Block BUSH=Blocks.FLOWERING_AZALEA_LEAVES;
	private static final Block BLOOM=Blocks.CHERRY_LEAVES;
	private static final int[] LAMPS={9,19,29,39,48,54};
	private static final int[] BEDS={22,23,25,26};

	private IrisfallOrchard() {}

	static void avenue(KingdomLot p) {
		for (int x=6;x<=54;x++) {
			if (!p.near(x,359,x,367)) continue;
			int y=road(x);
			boolean stair=road(x+1)>y;
			p.box(x,y-3,361,x,y-1,365,STONE);
			p.box(x,y,361,x,y,365,KERB);
			p.box(x,y,362,x,y,364,x%5==2 ? STONE : Blocks.ANDESITE);
			for (int s:SIDES) {
				int z=363+3*s;
				int depth=s>0 ? 5+Math.min(9,x/5) : 3;
				p.box(x,y-depth,z,x,y-1,z,Blocks.MOSSY_STONE_BRICKS);
				p.box(x,y-2,z,x,y,z,STONE);
				if (stair) {
					p.put(x,y+1,z-s,KERB);
					p.put(x,y+1,z,Blocks.MOSS_BLOCK);
					p.put(x,y+2,z,x%3==0 ? Blocks.AZALEA_LEAVES : x%2==0 ? Blocks.ALLIUM : Blocks.OXEYE_DAISY);
				} else {
					p.put(x,y+1,z,Blocks.MOSS_BLOCK);
					p.put(x,y+2,z,Blocks.ALLIUM);
				}
			}
			if (stair) for (int z=362;z<=364;z++) p.stair(x,y+1,z,TILE,Direction.EAST);
		}
		for (int x:LAMPS) for (int s:SIDES) {
			int y=road(x),z=363+3*s;
			var lamp=p.at(x,z,0);
			lamp.box(0,y-4,0,0,y,0,Blocks.TUFF_BRICKS);
			if (s>0) {
				lamp.box(0,y-13,1,0,y-3,1,Blocks.TUFF_BRICKS);
				lamp.stair(0,y-2,1,TILE,Direction.NORTH);
			}
			lamp(lamp,y,x==9 || x==54);
		}
	}

	private static void lamp(KingdomLot p,int y,boolean tall) {
		p.put(0,y+1,0,Blocks.CHISELED_STONE_BRICKS);
		p.put(0,y+2,0,BARK);
		if (tall) {
			p.put(0,y+3,0,Blocks.DARK_OAK_FENCE);
			y++;
		}
		p.put(0,y+3,0,PEARL);
		p.put(0,y+4,0,Blocks.CHERRY_SLAB);
		for (int i=0;i<4;i++) p.at(0,0,i).shutter(0,y+3,1,Blocks.CHERRY_TRAPDOOR);
	}

	static void garden(KingdomLot p) {
		// The short east turn leads off the broad landing, before the porch climbs.
		p.box(-5,-11,23,5,-9,27,STONE);
		p.box(-5,-8,23,5,-8,27,KERB);
		p.box(-5,-8,24,5,-8,26,Blocks.ANDESITE);
		p.box(5,-8,24,13,-8,25,Blocks.TUFF);
		p.box(12,-8,22,14,-8,24,Blocks.ANDESITE);
		p.box(13,-8,21,14,-8,23,KERB);
		p.put(13,-8,22,Blocks.SMOOTH_QUARTZ);
		p.put(14,-8,22,Blocks.CHISELED_QUARTZ_BLOCK);
		p.put(15,-8,22,Blocks.GRASS_BLOCK);
		p.put(15,-7,22,Blocks.PINK_TULIP);
		for (int x:new int[]{6,7,10,11,12}) {
			p.put(x,-8,24,x<10 ? STONE : Blocks.ANDESITE);
			p.put(x,-8,25,Blocks.COBBLESTONE);
		}
		for (int v=14;v<=24;v++) {
			int y=walk(v+338)-34;
			boolean stair=walk(v+337)>y+34;
			p.box(-4,y-3,v,4,y-1,v,STONE);
			p.box(-3,y,v,3,y,v,KERB);
			p.box(-2,y,v,2,y,v,STONE);
			p.put(0,y,v,Blocks.ANDESITE);
			if (stair) for (int x=-2;x<=2;x++) p.stair(x,y+1,v,TILE,Direction.NORTH);
			for (int s:SIDES) {
				p.put(3*s,y+1,v,stair ? KERB : Blocks.POLISHED_ANDESITE_SLAB);
				p.box(4*s,y-2,v,4*s,y+1,v,Blocks.MOSS_BLOCK);
				p.put(4*s,y+2,v,v%4==0 ? Blocks.OXEYE_DAISY : Blocks.ALLIUM);
				if (v==15 || v==20) lamp(p.at(4*s,v,0),y,false);
			}
		}
		for (int s:SIDES) {
			// A ragged retaining wall under the two beds at the top of the stairs.
			for (int x=5;x<=10;x++) {
				p.box(x*s,-8,13,x*s,-1,13,Blocks.TUFF_BRICKS);
				p.put(x*s,0,13,Blocks.STONE_BRICK_SLAB);
				int drop=x%4;
				p.box(x*s,-6,14,x*s,-1-drop,14,Blocks.MOSSY_STONE_BRICKS);
				p.put(x*s,-drop,14,x<7 ? Blocks.AZALEA_LEAVES : BUSH);
			}
			p.box(s*5,-8,17,s*5,-2,17,STONE);
			p.put(5*s,-1,17,Blocks.STONE_BRICK_SLAB);
			p.box(5*s,-8,21,s*5,-5,21,STONE);
			p.put(5*s,-4,21,Blocks.STONE_BRICK_SLAB);
		}
		flowers(p);
		if (p.near(15,16,28,29)) pond(p);
		if (p.near(4,12,23,26)) tree(p.at(11,18,0));
		if (p.near(20,21,30,32)) sapling(p.at(25,29,2));
	}

	// The rear overhang shelters a little potting bench and two troughs.
	// A worn path bends around the oriel and the foot of the east chimney.
	static void pottingBench(KingdomLot p) {
		var bay=p.at(0,-10,2);
		bay.box(-3,-2,2,3,-1,3,Blocks.TUFF_BRICKS);
		bay.box(-3,0,2,3,0,2,Blocks.SPRUCE_PLANKS);
		bay.box(-2,1,1,2,1,1,Blocks.CHERRY_PLANKS);
		bay.box(-2,2,1,2,4,1,Blocks.STRIPPED_SPRUCE_WOOD);
		bay.box(-2,1,2,2,1,2,Blocks.PALE_OAK_PLANKS);
		bay.put(-2,1,2,Blocks.COMPOSTER);
		bay.put(2,1,2,Blocks.CAULDRON);
		bay.put(-1,2,2,Blocks.FLOWER_POT);
		bay.put(1,2,2,Blocks.POTTED_CHERRY_SAPLING);
		bay.box(-3,5,2,3,5,2,BARK);
		bay.box(-2,6,2,2,6,2,PINK);
		bay.hanging(0,4,2);
		for (int s:SIDES) {
			bay.box(3*s,0,2,3*s,4,2,Blocks.CHERRY_FENCE);
			bay.box(3*s,0,2,3*s,1,2,Blocks.STONE_BRICKS);
			bay.box(4*s,-1,2,8*s,0,2,Blocks.TUFF_BRICKS);
			bay.box(5*s,1,2,7*s,1,2,Blocks.MOSS_BLOCK);
			for (int i=5;i<=7;i++) bay.shutter(i*s,1,3,Blocks.CHERRY_TRAPDOOR);
			bay.put(5*s,2,2,s<0 ? Blocks.ALLIUM : Blocks.PINK_TULIP);
			bay.put(6*s,2,2,Blocks.OXEYE_DAISY);
			bay.put(7*s,2,2,BUSH);
			bay.box(9*s,0,1,9*s,2,1,Blocks.AZALEA_LEAVES);
			bay.box(8*s,0,2,9*s,1,2,BUSH);
			bay.put(3*s,4,3,BUSH);
			bay.put(2*s,5,3,Blocks.AZALEA_LEAVES);
			bay.put(4*s,5,3,Blocks.AZALEA_LEAVES);
			p.box(10*s,-5,9,14*s,-2,11,Blocks.DIRT);
			p.box(11*s,-1,9,14*s,-1,11,Blocks.GRASS_BLOCK);
			p.box(11*s,-1,-9,13*s,-1,-9,Blocks.COARSE_DIRT);
			p.put(14*s,-1,-2,Blocks.DIRT_PATH);
			p.put(13*s,-1,7,Blocks.DIRT_PATH);
			for (int v=-12;v<=11;v++) {
				int x=(v>=-1 && v<=7 ? 14 : v<-9 ? 11 : 13)*s;
				p.put(x,-1,v,v%4==0 ? Blocks.ROOTED_DIRT : Blocks.DIRT_PATH);
				if (v==-9 || v==-2 || v==7 || v==10) p.put(x+s,-1,v,Blocks.COARSE_DIRT);
			}
			for (int i=1;i<=12;i++)
				p.put(i*s,-1,-13,i%5==1 ? Blocks.ROOTED_DIRT : Blocks.DIRT_PATH);
			p.box(12*s,0,-8,12*s,0,-6,Blocks.AZALEA_LEAVES);
			p.put(12*s,1,-7,BUSH);
			p.put(11*s,0,-6,BUSH);
			p.put(11*s,0,-5,Blocks.OXEYE_DAISY);
			p.put(14*s,0,-9,Blocks.ALLIUM);
			p.put(14*s,0,-8,Blocks.OXEYE_DAISY);
			p.put(12*s,0,8,Blocks.PINK_TULIP);
			p.put(12*s,0,9,Blocks.OXEYE_DAISY);
			p.put(11*s,0,9,Blocks.ALLIUM);
			p.box(11*s,0,10,11*s,1,10,BUSH);
			p.box(11*s,0,11,12*s,0,11,Blocks.AZALEA_LEAVES);
			p.put(14*s,0,10,Blocks.OXEYE_DAISY);
		}
	}

	private static void flowers(KingdomLot p) {
		for (int x=6;x<=15;x++) {
			p.put(x,-8,27,Blocks.MOSS_BLOCK);
			p.put(x,-7,27,x==6 || x==14 ? BUSH : x%3==0 ? Blocks.ALLIUM : Blocks.OXEYE_DAISY);
		}
		for (int v:BEDS) {
			p.put(16,-7,v,v==23 ? Blocks.AZALEA_LEAVES : Blocks.OXEYE_DAISY);
			p.put(18,-7,v+4,v==22 ? Blocks.PINK_TULIP : Blocks.OXEYE_DAISY);
		}
		p.put(10,-7,23,Blocks.PINK_PETALS);
		p.put(12,-7,21,Blocks.ALLIUM);
		p.put(15,-7,21,Blocks.OXEYE_DAISY);
		p.put(15,-7,23,Blocks.PINK_PETALS);
		p.put(9,-7,22,Blocks.AZALEA_LEAVES);
		p.put(11,-7,20,Blocks.CHERRY_LEAVES);
		p.put(14,-7,20,Blocks.PINK_PETALS);
		p.put(15,-7,19,BUSH);
		p.put(16,-7,19,BUSH);
		// A garden seat just behind the gravel turn.
		p.box(9,-8,26,12,-8,26,Blocks.TUFF_BRICKS);
		p.stair(10,-7,26,Blocks.CHERRY_STAIRS,Direction.SOUTH);
		p.stair(11,-7,26,Blocks.CHERRY_STAIRS,Direction.SOUTH);
		p.put(9,-7,26,Blocks.CHERRY_SLAB);
		p.put(12,-7,26,Blocks.CHERRY_SLAB);
		lamp(p.at(7,22,0),-8,false);
		lamp(p.at(15,26,0),-8,false);
	}

	private static void pond(KingdomLot p) {
		int[] west={21,19,18,18,17,17,18,18,19,21,22};
		int[] east={23,24,26,26,26,25,25,26,26,25,24};
		for (int r=0;r<west.length;r++) {
			int v=17+r, a=west[r], b=east[r];
			p.box(a,-11,v,b,-10,v,Blocks.CLAY);
			p.box(a,-9,v,b,-9,v,Blocks.WATER);
			p.box(a,-8,v,b,-7,v,Blocks.AIR);
			for (int x=a+1;x<b;x++) {
				if (r<2 || r>8 || x==a+1 && r<4) continue;
				p.put(x,-11,v,x==21 && r==6 ? PEARL : Blocks.TUFF);
				p.put(x,-10,v,Blocks.WATER);
			}
			p.put(b+1,-8,v,r<3 ? Blocks.MOSS_BLOCK : r<6 ? Blocks.COBBLESTONE : Blocks.MOSSY_COBBLESTONE);
			if (r==2 || r==5 || r==6) p.put(b+1,-7,v,Blocks.MOSSY_COBBLESTONE_SLAB);
		}
		p.put(19,-8,20,Blocks.LILY_PAD);
		p.put(20,-8,19,Blocks.LILY_PAD);
		p.put(24,-8,24,Blocks.LILY_PAD);
		p.put(18,-8,23,Blocks.MOSSY_COBBLESTONE_SLAB);
		p.put(18,-9,23,Blocks.COBBLESTONE);
		p.put(17,-8,24,Blocks.COBBLESTONE);
		p.put(19,-7,17,BUSH);
		p.put(23,-7,16,Blocks.OXEYE_DAISY);
		p.put(24,-7,17,Blocks.FLOWERING_AZALEA);
	}

	private static void tree(KingdomLot p) {
		Block log=Blocks.CHERRY_LOG;
		p.box(0,-8,0,0,-4,0,log);
		p.box(1,-5,0,1,-1,0,log);
		p.box(1,-1,1,1,1,1,log);
		p.box(0,-7,-1,0,-6,-1,log);
		p.put(-1,-7,0,log);
		p.put(1,-7,0,log);
		p.line(1,-3,0,-3,0,1,Blocks.CHERRY_WOOD);
		p.line(1,-2,0,6,1,3,Blocks.CHERRY_WOOD);
		p.line(1,-1,0,5,1,-2,Blocks.CHERRY_WOOD);
		p.line(5,0,2,7,0,5,Blocks.CHERRY_WOOD);
		p.line(1,1,1,3,2,2,Blocks.CHERRY_WOOD);
		crown(p,-3,1,1,3);
		crown(p,1,3,0,4);
		crown(p,4,2,-2,3);
		crown(p,5,2,3,4);
		crown(p,8,0,5,3);
		p.box(4,-2,5,4,-1,5,BLOOM);
		p.put(4,0,5,BLOOM);
		p.box(-4,-2,0,-4,0,0,BLOOM);
	}

	private static void sapling(KingdomLot p) {
		p.box(0,-8,0,0,-3,0,Blocks.CHERRY_LOG);
		p.line(0,-5,0,3,-2,2,Blocks.CHERRY_WOOD);
		p.line(0,-4,0,-2,-2,-1,Blocks.CHERRY_WOOD);
		crown(p,-2,-1,-1,2);
		crown(p,2,-1,2,3);
		crown(p,0,1,0,2);
	}

	// Uneven pads with a tuft on the sheltered side and low fringe downwind.
	private static void crown(KingdomLot p,int x,int y,int z,int r) {
		for (int j=-r;j<=r;j++) {
			int w=r-(Math.abs(j)==r ? 2 : Math.abs(j)>=r-1 ? 1 : 0);
			int off=j>0 ? 1 : 0;
			p.box(x-w+off,y,z+j,x+w,y+1,z+j,BLOOM);
			if (w>=2) {
				p.box(x-w+2,y+2,z+j,x+w-1,y+2,z+j,BLOOM);
				p.box(x-w+1,y-1,z+j,x+w-1,y-1,z+j,BLOOM);
			}
		}
	}
}
