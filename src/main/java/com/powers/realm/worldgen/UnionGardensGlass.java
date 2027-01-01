package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.WEST;

/** A palm house with two lower apses. The west bed has begun to push through the floor. */
final class UnionGardensGlass {
	private static final int[] SIDES={-1,1};
	private static final int[] SPAN={19,19,18,18,17,16,14,13,11,9};
	private static final Block TILE=Blocks.POLISHED_CALCITE_BRICKS, CAP=Blocks.POLISHED_CALCITE_STAIRS;
	private static final Block PIER=Blocks.CALCITE_PILLAR, FOOT=Blocks.POLISHED_TUFF;
	private static final Block IRON=Blocks.CUT_COPPER.waxed().oxidized(), SEA=Blocks.CUT_COPPER.waxed().weathered();
	private static final Block CURL=Blocks.CUT_COPPER_STAIRS.waxed().oxidized(), BRASS=Blocks.CHISELED_COPPER.waxed().exposed();
	private static final Block PETAL=Blocks.STAINED_GLASS.pink(), MILK=Blocks.STAINED_GLASS.white();
	private static final Block LAMP=Blocks.OCHRE_FROGLIGHT, BLOOM=Blocks.FLOWERING_AZALEA_LEAVES;

	private UnionGardensGlass() {}

	static void paint(KingdomLot p) {
		p.box(-9,0,-11,9,0,11,TILE);
		p.box(-8,0,-10,8,0,10,Blocks.SMOOTH_STONE);
		p.box(-2,0,-10,2,0,11,TILE);
		p.box(-8,0,-2,8,0,2,TILE);
		for (int s:SIDES) {
			p.box(3*s,0,-10,3*s,0,10,SEA);
			p.box(-8,0,3*s,8,0,3*s,SEA);
			p.box(9*s,1,-11,9*s,2,11,FOOT);
			p.box(9*s,3,-11,9*s,8,11,Blocks.GLASS);
			p.box(9*s,8,-11,9*s,8,11,IRON);
			for (int z:new int[]{-11,-6,0,6,11}) {
				p.box(9*s,1,z,9*s,9,z,IRON);
				p.box(8*s,1,z,8*s,7,z,PIER);
				p.put(8*s,1,z,FOOT);
				p.put(8*s,7,z,BRASS);
				p.corbel(7*s,7,z,CAP,s<0?WEST:EAST);
			}
			front(p.at(0,s*11,s<0?2:0),s==1);
		}
		for (int z=-11;z<=11;z++) {
			boolean rib=z==0 || Math.abs(z)==6 || Math.abs(z)==11;
			for (int x=-9;x<=9;x++) {
				int a=Math.abs(x),y=SPAN[a],upper=a==0?y:SPAN[a-1];
				Block skin=rib?IRON:a==0 || a==6?SEA:a==8 && z%3!=0?PETAL:Blocks.GLASS;
				p.box(x,y,z,x,upper,z,skin);
				if (rib && a>0) p.corbel(x,y-1,z,CURL,x<0?EAST:WEST);
				if (rib && a==4) p.put(x,y,z,BRASS);
			}
			if (rib) {
				p.box(-8,9,z,8,9,z,IRON);
				p.box(-1,9,z,1,9,z,SEA);
				p.put(0,9,z,BRASS);
				for (int s:SIDES) {
					p.box(5*s,10,z,5*s,15,z,SEA);
					p.box(2*s,14,z,5*s,14,z,IRON);
					p.corbel(6*s,10,z,CURL,s<0?EAST:WEST);
				}
			}
		}
		lantern(p);
		for (int s:SIDES) {
			apse(p.at(9*s,0,s<0?1:3),s<0);
			for (int z:new int[]{-6,6}) basket(p.at(5*s,z,0),s);
		}
		workspace(p);
	}

	private static void front(KingdomLot p,boolean entrance) {
		p.box(-9,1,0,9,2,0,TILE);
		for (int x=-8;x<=8;x++) {
			int h=SPAN[Math.abs(x)];
			p.box(x,3,0,x,h-1,0,Math.abs(x)==4?MILK:Blocks.GLASS);
			p.put(x,8,0,PETAL);
			if (x%4==0) p.put(x,8,1,BRASS);
		}
		for (int s:SIDES) {
			for (int x:new int[]{3,7,9}) {
				p.box(x*s,1,1,x*s,8,1,PIER);
				p.put(x*s,1,1,FOOT);
				p.put(x*s,7,1,BRASS);
				p.box(x*s,8,1,x*s,SPAN[x]-1,1,IRON);
			}
			p.box(4*s,2,1,6*s,2,1,Blocks.POLISHED_CALCITE_SLAB);
			p.box(4*s,7,1,6*s,7,1,SEA);
			p.corbel(4*s,6,1,CAP,s<0?EAST:WEST);
			p.corbel(6*s,6,1,CAP,s<0?WEST:EAST);
			p.put(5*s,3,1,PETAL);
			p.put(5*s,6,1,PETAL);
			p.box(s,11,1,2*s,11,1,IRON);
			p.box(s,15,1,2*s,15,1,IRON);
			p.box(2*s,12,1,2*s,14,1,IRON);
			p.put(s,13,1,LAMP);
			p.put(s,13,2,PETAL);
			p.put(3*s,14,2,BRASS);
		}
		p.box(0,10,1,0,16,1,SEA);
		p.put(0,13,1,BRASS);
		p.put(0,12,1,LAMP);
		p.put(0,14,1,LAMP);
		p.put(0,12,2,PETAL);
		p.put(0,14,2,PETAL);
		p.box(-8,9,1,8,9,1,IRON);
		if (!entrance) {
			p.box(-2,2,0,2,3,0,MILK);
			p.box(0,3,1,0,8,1,IRON);
			return;
		}
		p.box(-2,1,0,2,6,0,Blocks.AIR);
		p.box(-1,7,0,1,7,0,Blocks.AIR);
		p.box(-2,0,1,2,0,4,TILE);
		p.box(-2,0,3,2,0,3,SEA);
		for (int s:SIDES) {
			p.box(3*s,1,3,3*s,5,3,PIER);
			p.put(3*s,1,3,FOOT);
			p.put(3*s,5,3,BRASS);
			p.box(3*s,6,1,3*s,6,4,IRON);
			p.corbel(2*s,6,3,CURL,s>0?EAST:WEST);
			p.hanging(3*s,5,4);
			for (int i=1;i<=3;i++) {
				int h=10-i;
				p.box(s*i,h,1,s*i,h,4,SEA);
				p.stair(s*i,h,4,CURL,s<0?EAST:WEST);
				if (i<3) p.box(s*i,h,2,s*i,h,3,PETAL);
			}
		}
		p.box(0,9,1,0,9,4,BRASS);
		p.put(0,8,4,LAMP);
		p.put(0,7,4,Blocks.IRON_CHAIN);
		p.hanging(0,6,4);
	}

	private static void lantern(KingdomLot p) {
		p.box(-2,19,-2,2,19,2,IRON);
		for (int i=0;i<4;i++) {
			var face=p.at(0,0,i);
			face.box(-1,20,2,1,21,2,PETAL);
			face.box(2,19,2,2,22,2,SEA);
			face.box(-2,22,2,2,22,2,IRON);
			for (int x=-2;x<=2;x++) face.stair(x,23,2,CURL,NORTH);
			for (int x=-1;x<=1;x++) face.stair(x,24,1,CURL,NORTH);
		}
		p.box(0,20,0,0,22,0,LAMP);
		p.box(-1,23,-1,1,23,1,SEA);
		p.put(0,24,0,BRASS);
		p.put(0,25,0,Blocks.GOLD_BLOCK);
		p.put(0,26,0,Blocks.IRON_BARS);
		p.box(0,15,0,0,18,0,Blocks.IRON_CHAIN);
		p.box(0,13,0,0,14,0,LAMP);
		p.put(0,12,0,BRASS);
		p.box(0,6,0,0,8,0,Blocks.IRON_CHAIN);
		p.hanging(0,5,0);
	}

	private static void apse(KingdomLot p,boolean old) {
		for (int z=0;z<=8;z++) {
			int w=z<=5?5:10-z;
			p.box(-w,0,z,w,0,z,TILE);
			for (int x=-w;x<=w;x++) {
				int a=Math.abs(x);
				int y=11-(a<2?0:a-1)-Math.max(0,z-5);
				boolean seam=z==0 || z==5 || x==0;
				if (a==w || z>=6 && a==w-1 || z==8) {
					p.box(x,1,z,x,2,z,FOOT);
					p.box(x,3,z,x,y,z,seam?SEA:Blocks.GLASS);
					p.put(x,5,z,a==0?BRASS:PETAL);
				}
				// The outside pane returns one block up against the next higher course.
				int top=(a>=2 || z>5)?y+1:y;
				p.box(x,y,z,x,top,z,seam?IRON:a==5?SEA:Blocks.GLASS);
			}
		}
		p.box(-3,1,-1,3,6,0,Blocks.AIR);
		for (int x:new int[]{-3,3}) {
			p.box(x,1,1,x,6,1,PIER);
			p.put(x,6,1,BRASS);
			p.hanging(x,5,2);
			p.put(x,6,2,SEA);
		}
		p.box(-2,1,6,2,1,6,Blocks.SPRUCE_PLANKS);
		p.put(-2,2,6,Blocks.POTTED_OAK_SAPLING);
		p.put(1,2,6,old?Blocks.POTTED_WITHER_ROSE:Blocks.POTTED_FERN);
		p.put(2,2,6,Blocks.LANTERN);
		p.box(-4,1,2,-4,1,4,Blocks.BARREL);
		p.box(4,1,2,4,1,4,Blocks.STRIPPED_OAK_WOOD);
		p.put(4,2,3,old?Blocks.FLOWER_POT:Blocks.BREWING_STAND);
		p.put(3,1,4,Blocks.WATER_CAULDRON);
		if (old) {
			p.put(-1,0,6,Blocks.OBSIDIAN);
			p.line(0,0,5,1,0,3,Blocks.POLISHED_BLACKSTONE);
			p.line(1,0,3,1,0,0,Blocks.BLACKSTONE);
			p.put(1,1,5,Blocks.DEAD_BUSH);
			p.put(1,0,5,Blocks.COARSE_DIRT);
		}
	}

	private static void basket(KingdomLot p,int s) {
		p.box(0,6,0,0,8,0,Blocks.IRON_CHAIN);
		p.put(0,5,0,Blocks.MOSS_BLOCK);
		p.put(0,4,0,BRASS);
		p.hanging(0,3,0);
		for (int t=0;t<4;t++) {
			var lip=p.at(0,0,t);
			lip.put(0,5,1,t%2==0?BLOOM:Blocks.AZALEA_LEAVES);
			lip.shutter(0,4,1,Blocks.SPRUCE_TRAPDOOR);
			lip.vine(0,5,2);
		}
		p.put(s,6,0,BLOOM);
	}

	private static void workspace(KingdomLot p) {
		for (int s:SIDES) {
			p.box(4*s,1,-9,7*s,1,-6,Blocks.MOSS_BLOCK);
			p.box(3*s,1,-10,7*s,1,-10,Blocks.POLISHED_CALCITE_SLAB);
			p.box(4*s,2,-9,5*s,2,-8,Blocks.AZALEA_LEAVES);
			p.put(5*s,3,-9,BLOOM);
			p.put(4*s,2,-6,Blocks.PINK_TULIP);
			p.put(6*s,2,-7,Blocks.ALLIUM);
			p.put(7*s,2,-9,Blocks.FERN);
			p.box(4*s,1,7,7*s,1,9,Blocks.MOSS_BLOCK);
			p.put(4*s,2,7,Blocks.AZALEA);
			p.put(6*s,2,8,Blocks.FLOWERING_AZALEA);
			p.put(5*s,2,9,Blocks.OXEYE_DAISY);
			p.box(6*s,3,9,6*s,6,9,Blocks.AZALEA_LEAVES);
			p.put(6*s,2,9,BLOOM);
			p.put(6*s,6,10,Blocks.FLOWERING_AZALEA_LEAVES);
		}
		p.box(-2,1,-9,2,1,-9,Blocks.STRIPPED_OAK_WOOD);
		p.put(-2,2,-9,Blocks.POTTED_ALLIUM);
		p.put(2,2,-9,Blocks.POTTED_AZURE_BLUET);
		p.put(0,1,-9,Blocks.CRAFTING_TABLE);
		p.put(-1,2,-9,Blocks.LANTERN);
		p.put(1,2,-9,Blocks.FLOWER_POT);
		p.box(-1,0,-1,1,0,1,SEA);
		p.put(0,0,0,BRASS);
		p.put(0,1,0,Blocks.CARTOGRAPHY_TABLE);
		p.put(0,2,0,Blocks.POTTED_PINK_TULIP);
	}
}
