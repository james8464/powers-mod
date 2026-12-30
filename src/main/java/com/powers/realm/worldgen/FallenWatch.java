package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Scavengers have shored up the surviving west jamb. Both runs of ladder face
 * the sheltered side, with a full landing between them and a view back to the White road. */
final class FallenWatch {
	private static final Block LOG=Blocks.DARK_OAK_WOOD, WOOD=Blocks.STRIPPED_SPRUCE_WOOD, BOARD=Blocks.SPRUCE_PLANKS;
	private static final Block PLATE=Blocks.CUT_COPPER.waxed().weathered(), RIVET=Blocks.CHISELED_COPPER.waxed().exposed();
	private static final Block RAIL=Blocks.SPRUCE_FENCE, PALE=Blocks.POLISHED_DIORITE;
	private static final Block CHAR=Blocks.COBBLED_DEEPSLATE, DUST=Blocks.CRACKED_STONE_BRICKS;

	private FallenWatch() {}

	static void paint(KingdomCanvas c) {
		if (c.near(-83,3,-78,17)) {
			scaffold(c);
			winch(c);
		}
		if (c.near(-19,-92,-4,-78)) red(c);
		if (c.near(-24,78,-13,87)) hearth(c,-18,82,false);
		if (c.near(14,78,36,95)) garden(c);
	}

	private static void scaffold(KingdomCanvas c) {
		c.box(-80,0,4,-78,0,6,Blocks.POLISHED_TUFF);
		c.put(-79,0,5,PLATE);
		c.put(-78,0,5,PALE);
		for (int z=4;z<=16;z++) {
			int west=z<8? -82: -81;
			c.box(west,9,z,-78,9,z,z==4 || z==8 || z==14?WOOD:BOARD);
			if (z>=7 && z<=13) c.box(-81,17,z,-78,17,z,z%3==1?WOOD:BOARD);
		}
		for (int z:new int[]{4,8,14,16}) c.box(-81,8,z,-78,8,z,LOG);
		c.box(-81,8,4,-81,8,16,WOOD);
		c.box(-78,8,6,-78,8,16,LOG);
		for (int z:new int[]{7,13}) {
			c.box(-78,0,z,-78,18,z,LOG);
			c.box(-81,0,z,-81,18,z,LOG);
			c.box(-81,16,z,-78,16,z,WOOD);
			for (int x:new int[]{-81,-78}) {
				c.put(x,1,z,Blocks.CHISELED_TUFF_BRICKS);
				c.put(x,2,z,Blocks.MOSSY_STONE_BRICKS);
				c.put(x,6,z,PLATE);
				c.put(x,14,z,RIVET);
				c.put(x,19,z,Blocks.SPRUCE_SLAB);
			}
		}
		// Long diagonal braces outside the walk. Keep the east side of the first ladder open.
		c.box(-81,1,4,-81,8,4,WOOD);
		c.box(-81,1,16,-81,9,16,WOOD);
		for (int d=0;d<5;d++) {
			c.box(-78,3+d,8+d,-78,4+d,8+d,WOOD);
			c.box(-81,11+d,12-d,-81,12+d,12-d,WOOD);
		}
		c.box(-81,16,7,-81,16,13,LOG);
		c.box(-78,16,7,-78,16,13,LOG);
		c.box(-80,0,5,-80,9,5,LOG);
		c.box(-80,9,12,-80,17,12,LOG);
		var rung=Blocks.LADDER.defaultBlockState();
		for (int y=1;y<=9;y++) c.state(-79,y,5,rung.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.EAST));
		for (int y=10;y<=17;y++) c.state(-80,y,11,rung.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.NORTH));
		var p=new KingdomLot(c,0,0,0);
		for (int x=-81;x<=-78;x++) {
			p.across(x,10,4,RAIL);
			p.across(x,10,16,RAIL);
			for (int z:new int[]{7,13}) if (x>-81 && x< -78) p.across(x,18,z,RAIL);
		}
		for (int x:new int[]{-81,-78}) {
			var rail=p.at(x,0,1);
			for (int z=8;z<13;z++) rail.across(z,18,0,RAIL);
			for (int z=5;z<16;z++) {
				if (z==7 || z==13 || x==-81 && z>=8 && z<=12) continue;
				rail.across(z,10,0,RAIL);
			}
		}
		p.put(-79,10,15,Blocks.CARTOGRAPHY_TABLE);
		p.put(-79,11,15,Blocks.LANTERN);
		p.box(-80,10,14,-80,10,15,Blocks.WOOL.lightGray());
		p.put(-80,11,15,Blocks.CARPET.blue());
		p.put(-80,11,14,Blocks.SPRUCE_TRAPDOOR);
		p.hanging(-79,7,4);
		p.put(-79,16,9,Blocks.IRON_CHAIN);
		p.hanging(-79,15,9);
	}

	private static void winch(KingdomCanvas c) {
		c.box(-79,18,13,-79,22,13,LOG);
		c.box(-79,22,10,-79,22,16,WOOD);
		c.box(-80,22,10,-80,22,11,PLATE);
		c.put(-79,21,14,LOG);
		c.put(-79,22,16,RIVET);
		c.put(-79,23,13,Blocks.DARK_OAK_SLAB);
		c.box(-79,12,16,-79,21,16,Blocks.IRON_CHAIN);
		c.put(-79,11,16,PLATE);
		c.put(-79,20,13,RIVET);
		c.put(-79,21,12,Blocks.STRIPPED_DARK_OAK_WOOD);
		c.put(-79,18,8,Blocks.LANTERN);
	}

	// The missing red crown lies on its side with the dark joint exposed.
	private static void red(KingdomCanvas c) {
		hearth(c,-14,-83,true);
		c.box(-10,0,-90,-4,0,-88,DUST);
		c.box(-10,1,-90,-9,2,-88,Blocks.TUFF_BRICKS);
		c.box(-9,2,-89,-8,3,-88,PALE);
		c.box(-8,1,-89,-6,1,-88,Blocks.POLISHED_BLACKSTONE);
		c.box(-8,2,-89,-6,2,-89,Blocks.CONCRETE.red());
		c.put(-7,2,-88,Blocks.STAINED_GLASS.red());
		c.put(-7,3,-89,Blocks.COBBLESTONE_SLAB);
		c.put(-6,2,-88,RIVET);
		c.box(-6,1,-90,-4,1,-90,LOG);
		c.put(-5,1,-89,Blocks.MOSSY_COBBLESTONE);
		c.put(-4,1,-88,Blocks.COBBLESTONE_SLAB);
		c.put(-9,3,-90,PLATE);
		c.put(-9,4,-89,Blocks.CRACKED_STONE_BRICKS);
		c.put(-10,3,-89,Blocks.TUFF_SLAB);
		c.box(-10,4,-81,-10,5,-81,LOG);
		c.box(-10,5,-81,-8,5,-81,WOOD);
		c.box(-8,3,-81,-8,4,-81,Blocks.IRON_CHAIN);
		c.put(-8,2,-81,Blocks.STAINED_GLASS.red());
	}

	// A burned socket still smoulders below a walkable grille. The two
	// surviving fires are ordinary, non-signal campfires with no hay below.
	private static void hearth(KingdomCanvas c,int x,int z,boolean soul) {
		int[] left={-1,-3,-4,-5,-4,-4,-2,-2};
		int[] right={2,3,5,4,4,2,1,0};
		for (int row=0;row<left.length;row++) for (int u=left[row];u<=right[row];u++) {
			int v=row-3,r=u*u+v*v;
			Block floor=r<4?Blocks.BLACKSTONE:r<=7?CHAR:
					u+v==3 || v==-2?PALE:(2*u+v)%3==0?DUST:Blocks.TUFF;
			c.put(x+u,0,z+v,floor);
			if (r>5 && r<14 && (u*3+v)%5==0)
				c.put(x+u,1,z+v,u>0?Blocks.POLISHED_TUFF_SLAB:Blocks.COBBLESTONE_SLAB);
		}
		c.box(x-1,-2,z-1,x+1,-1,z+1,CHAR);
		c.put(x,-1,z,soul?Blocks.SOUL_CAMPFIRE:Blocks.CAMPFIRE);
		c.put(x,0,z,Blocks.COPPER_GRATE.waxed().exposed());
		c.put(x-3,1,z+1,DUST);
		c.put(x-3,2,z+1,Blocks.STONE_BRICK_SLAB);
		c.put(x-4,1,z+1,LOG);
		c.put(x-4,1,z,WOOD);
		c.put(x-4,1,z-1,CHAR);
		c.put(x+3,1,z+1,soul?Blocks.RED_NETHER_BRICK_SLAB:Blocks.COBBLESTONE_SLAB);
	}

	// A chipped quartz seat and one bank of flowers sheltered behind the White arch.
	// The roots heaved two courses out of the pavement as the trunk bent outwards.
	private static void garden(KingdomCanvas c) {
		int[] left={17,16,15,14,15,15,18,17,19,21};
		int[] right={21,24,26,27,28,27,27,29,28,26};
		for (int j=0;j<left.length;j++) for (int x=left[j];x<=right[j];x++) {
			int z=78+j;
			boolean border=x==left[j] || x==right[j];
			int d=x-z+60;
			c.put(x,0,z,border?FallenApron.paver(x,z):Math.abs(d)<1?DUST:
					d<0 && j<5?PALE:x+j==25?Blocks.ROOTED_DIRT:Blocks.MOSS_BLOCK);
		}
		c.box(17,1,82,20,1,82,Blocks.MOSSY_STONE_BRICKS);
		c.box(17,2,82,19,2,82,Blocks.SMOOTH_QUARTZ_SLAB);
		c.put(20,2,82,Blocks.MOSS_CARPET);
		c.put(16,1,82,Blocks.CHISELED_QUARTZ_BLOCK);
		c.put(16,2,82,Blocks.LANTERN);
		for (int x=17;x<=19;x++) c.stair(x,1,81,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
		c.put(20,1,81,Blocks.DARK_OAK_SLAB);
		c.put(21,1,81,Blocks.CRACKED_STONE_BRICKS);
		c.put(21,2,81,Blocks.SPRUCE_SLAB);
		c.box(21,1,82,23,1,82,Blocks.ROOTED_DIRT);
		c.put(21,2,82,Blocks.AZALEA_LEAVES);
		c.put(21,1,83,Blocks.FLOWERING_AZALEA_LEAVES);
		c.put(20,1,83,Blocks.AZALEA_LEAVES);
		for (int[] seed:new int[][]{{15,81},{16,80},{22,80},{23,80},{24,80},{19,84},{21,84},{24,86},{26,85}}) {
			int x=seed[0],z=seed[1];
			c.put(x,0,z,Blocks.GRASS_BLOCK);
			c.put(x,1,z,x==16 || x==23 || z==84?Blocks.POPPY:x%2==0?Blocks.OXEYE_DAISY:Blocks.FERN);
		}
		c.put(27,1,82,Blocks.COBBLESTONE_SLAB);
		c.put(28,1,83,Blocks.MOSSY_COBBLESTONE);
		c.put(29,1,83,Blocks.QUARTZ_SLAB);
		c.box(29,1,84,31,1,84,Blocks.SMOOTH_QUARTZ);
		c.put(30,2,84,RIVET);
		c.put(30,1,85,Blocks.STONE_BRICK_SLAB);
		branch(c,24,1,83, 25,5,84, 28,8,87, 30,10,91);
		branch(c,25,1,83, 26,5,84, 27,7,87);
		branch(c,24,3,83, 23,2,83, 22,1,83);
		branch(c,24,2,83, 24,1,81);
		branch(c,26,5,85, 30,7,85, 33,8,86);
		branch(c,27,7,87, 26,8,90, 27,8,92);
		branch(c,28,8,87, 31,11,88, 33,12,90);
		branch(c,30,10,91, 33,10,93);
		c.put(24,2,83,WOOD);
		c.put(27,7,86,WOOD);
		c.put(33,13,90,Blocks.SPRUCE_SLAB);
		c.box(27,7,91,27,7,93,Blocks.SPRUCE_LEAVES);
		c.box(26,8,92,29,8,93,Blocks.SPRUCE_LEAVES);
		c.box(28,7,93,28,7,94,Blocks.SPRUCE_LEAVES);
		c.box(31,7,86,34,7,87,Blocks.SPRUCE_LEAVES);
		c.box(33,8,87,35,8,87,Blocks.SPRUCE_LEAVES);
		c.put(35,8,88,Blocks.SPRUCE_LEAVES);
		c.box(30,9,91,33,9,93,Blocks.SPRUCE_LEAVES);
		c.box(32,10,94,34,10,94,Blocks.SPRUCE_LEAVES);
		c.box(33,8,93,33,8,95,Blocks.SPRUCE_LEAVES);
		c.put(31,8,92,Blocks.OAK_LEAVES);
	}

	private static void branch(KingdomCanvas c,int... bend) {
		int u=bend[0],h=bend[1],v=bend[2];
		for (int i=3;i<bend.length;i+=3) {
			int x=u,y=h,z=v;
			int a=bend[i]-x,b=bend[i+1]-y,d=bend[i+2]-z;
			int steps=Math.max(Math.abs(a),Math.max(Math.abs(b),Math.abs(d)));
			for (int j=1;j<=steps;j++) {
				double t=(double)j/steps;
				int tx=x+(int)Math.round(t*a),ty=y+(int)Math.round(t*b),tz=z+(int)Math.round(t*d);
				c.box(u,h,v,tx,h,tz,LOG);
				c.put(tx,ty,tz,LOG);
				u=tx; h=ty; v=tz;
			}
		}
	}
}
