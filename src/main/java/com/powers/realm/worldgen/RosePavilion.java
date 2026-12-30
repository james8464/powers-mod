package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/** A roof over the pass. The two ends of the road meet under the hanging
 * lantern, between the spring on the uphill side and a seat in the sun. */
final class RosePavilion {
	private static final int X=-267,Y=31,Z=-316;
	private static final int[] SIDES={-1,1};
	private static final Block BASE=Blocks.POLISHED_TUFF, SLATE=Blocks.DEEPSLATE_BRICKS;
	private static final Block BLACK=Blocks.POLISHED_BLACKSTONE, TILE=Blocks.DEEPSLATE_TILES;
	private static final Block BRASS=Blocks.CUT_COPPER.waxed().unaffected(), COPPER=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block CAP=Blocks.CUT_COPPER_SLAB.waxed().exposed(), BOSS=Blocks.CHISELED_COPPER.waxed().exposed();
	private static final Block PINE=Blocks.STRIPPED_SPRUCE_WOOD, BEAM=Blocks.STRIPPED_DARK_OAK_WOOD;
	private static final Block RED=Blocks.DYED_TERRACOTTA.red(), RUST=Blocks.DYED_TERRACOTTA.orange();
	private static final Block SHADE=Blocks.RED_NETHER_BRICKS, HIP=Blocks.RED_NETHER_BRICK_SLAB;
	private static final Block WHITE=Blocks.SMOOTH_QUARTZ, FLUTE=Blocks.QUARTZ_PILLAR;
	private static final Block LAMP=Blocks.OCHRE_FROGLIGHT, LEAF=Blocks.AZALEA_LEAVES;

	private RosePavilion() {}

	static void paint(KingdomCanvas red) {
		if (!red.near(X-12,Z-12,X+12,Z+12)) return;
		var c=new KingdomCanvas(red.index,red.minX-X,red.minZ-Z,(x,y,z,state)->red.state(x+X,y+Y,z+Z,state));
		for (int x=Math.max(-12,c.minX);x<=Math.min(12,c.minX+15);x++)
			for (int z=Math.max(-12,c.minZ);z<=Math.min(12,c.minZ+15);z++) {
				int a=Math.max(Math.abs(x),Math.abs(z)),b=Math.min(Math.abs(x),Math.abs(z));
				paving(c,x,z,a,b);
				if (a>11 || a+b>15) continue;
				roof(c,x,z,a,b);
			}
		for (int d=0;d<4;d++) {
			var p=new KingdomLot(c,0,0,d);
			arch(p);
			window(p);
		}
		if (c.near(-3,-8,3,-2)) spring(new KingdomLot(c,0,-5,0));
		if (c.near(-3,4,3,8)) seat(new KingdomLot(c,0,6,0));
		if (c.near(-2,-2,2,2)) light(c);
		garden(c);
		// The service ladder hides behind the seat's right-hand standard.
		// A single hatch in the eaves opens onto the walk round the lantern.
		c.box(3,1,6,3,16,6,BEAM);
		var ladder=Blocks.LADDER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.NORTH);
		for (int y=1;y<=15;y++) c.state(3,y,5,ladder);
		c.box(3,16,5,3,18,5,Blocks.AIR);
	}

	private static void paving(KingdomCanvas c,int x,int z,int a,int b) {
		if ((a>9 || a+b>13) && Math.abs(z)>2) return;
		if (Math.abs(x)==12) c.box(x,1,z,x,3,z,Blocks.AIR);
		// The frost line along the road passes through a four-petalled compass.
		int d=x*x+z*z;
		Block stone;
		if (d<=9) stone=d==0?BOSS:b==0?d==9?BRASS:RED:d==2?RUST:WHITE;
		else if (Math.abs(z)<=2) stone=Math.abs(z)==2?Blocks.POLISHED_ANDESITE:
				a==8?Blocks.SMOOTH_STONE:Blocks.POLISHED_DIORITE;
		else stone=a+b==13 || a==9?BASE:a+b==12 || a==8?COPPER:
				x==0 || Math.abs(x)==5?Blocks.SMOOTH_STONE:Blocks.POLISHED_ANDESITE;
		c.put(x,0,z,stone);
	}

	private static void arch(KingdomLot p) {
		if (!p.near(-8,3,8,10)) return;
		for (int s:SIDES) {
			var f=p.at(s*4,7,0);
			f.box(-1,1,-1,1,1,1,BASE);
			f.box(0,2,0,0,9,0,SLATE);
			for (int d=0;d<4;d++) {
				var side=f.at(0,0,d);
				side.stair(0,2,1,Blocks.POLISHED_TUFF_STAIRS,Direction.NORTH);
				side.put(0,3,1,Blocks.CHISELED_TUFF_BRICKS);
				side.box(0,4,1,0,6,1,Blocks.DEEPSLATE_BRICK_WALL);
				side.corbel(0,7,1,Blocks.DEEPSLATE_BRICK_STAIRS,Direction.NORTH);
				side.put(0,8,1,COPPER);
			}
			f.box(-1,9,-1,1,9,1,BEAM);
			f.put(0,8,1,BOSS);
			p.put(5*s,8,6,BEAM);
			p.put(6*s,8,5,BEAM);
			p.put(6*s,7,6,BOSS);
			p.put(6*s,8,6,PINE);
			p.put(6*s,6,6,Blocks.IRON_CHAIN);
			p.hanging(6*s,5,6);
			p.box(3*s,7,7,3*s,8,7,PINE);
			p.corbel(2*s,7,7,Blocks.DARK_OAK_STAIRS,s<0?Direction.WEST:Direction.EAST);
			p.box(s,8,7,2*s,8,7,PINE);
			p.corbel(2*s,8,8,Blocks.RED_NETHER_BRICK_STAIRS,Direction.NORTH);
		}
		p.box(-3,9,7,3,9,7,BEAM);
		p.put(0,8,7,BOSS);
		p.box(-2,9,8,2,9,8,RED);
		p.put(0,9,8,RUST);
	}

	// Both roofs use the same pitch, with an extra course of flared eaves
	// on the larger skirt. The diagonal ribs follow the eight hips.
	private static void roof(KingdomCanvas c,int x,int z,int a,int b) {
		int sum=a+b;
		if (a<=8 && sum<=12 && (a>=7 || sum>=10)) c.put(x,9,z,BEAM);
		if (a<=10 && sum<=14) c.put(x,10,z,a==10 || sum==14?BLACK:a==b?PINE:BEAM);
		else c.put(x,10,z,Blocks.DEEPSLATE_TILE_SLAB);
		if (a<=10 && sum<=14) {
			if (a<=5 && sum<=8) {
				c.put(x,11,z,BEAM);
				c.put(x,14,z,BLACK);
				c.put(x,15,z,a==5 || sum==8?COPPER:Blocks.DARK_OAK_PLANKS);
				if (a==5 || sum==8) {
					c.put(x,16,z,b==3?BOSS:WHITE);
					c.put(x,17,z,b==3?CAP:Blocks.SMOOTH_QUARTZ_SLAB);
				}
			} else {
				int y=a<=6 && sum<=9?14:a<=7 && sum<=10?13:a<=8 && sum<=12?12:11;
				slope(c,x,z,y,a,b);
			}
		}
		if (a>6 || sum>9) return;
		if (a==6 || sum==9) {
			c.put(x,22,z,Blocks.DEEPSLATE_TILE_SLAB);
			return;
		}
		c.put(x,22,z,a==5 || sum==8?TILE:BEAM);
		int y=a<=1?27:a<=2 && sum<=3?26:a<=3 && sum<=4?25:a<=4 && sum<=6?24:23;
		slope(c,x,z,y,a,b);
	}

	private static void slope(KingdomCanvas c,int x,int z,int y,int a,int b) {
		boolean hip=Math.abs(5*b-2*a)<=2;
		c.put(x,y-1,z,hip?BEAM:y==11 || y==23?BLACK:SHADE);
		c.put(x,y,z,hip?SHADE:b==0 && a%2==0?RUST:RED);
		if (hip) c.put(x,y+1,z,a==10 || a==5?CAP:HIP);
	}

	private static void window(KingdomLot p) {
		if (!p.near(-3,1,3,5)) return;
		for (int s:SIDES) {
			p.put(s,16,3,WHITE);
			p.box(s,17,3,s,20,3,FLUTE);
			p.put(s,21,3,WHITE);
			p.corbel(s,21,4,Blocks.QUARTZ_STAIRS,Direction.NORTH);
			p.put(s*2,21,2,WHITE);
			p.put(s*2,20,2,COPPER);
			p.put(s*2,19,2,Blocks.IRON_CHAIN);
			p.hanging(s*2,18,2);
		}
		p.put(0,21,3,BOSS);
		p.box(-1,22,3,1,22,3,RED);
	}

	private static void light(KingdomCanvas c) {
		// The lower lamp picks out the compass beneath the dark soffit.
		c.box(0,7,0,0,9,0,Blocks.IRON_CHAIN);
		c.put(0,10,0,BOSS);
		new KingdomLot(c,0,0,0).hanging(0,6,0);
		c.put(0,16,0,BOSS);
		c.box(0,17,0,0,20,0,LAMP);
		c.put(0,21,0,BRASS);
		for (var face:Direction.Plane.HORIZONTAL) {
			int x=face.getStepX(),z=face.getStepZ();
			c.put(x,17,z,COPPER);
			c.box(x,18,z,x,19,z,Blocks.STAINED_GLASS.orange());
			c.put(x,20,z,BRASS);
		}
		c.put(0,28,0,BOSS);
		c.put(0,29,0,BRASS);
		c.put(0,30,0,Blocks.END_ROD);
	}

	private static void spring(KingdomLot p) {
		// A single enclosed header feeds the centre of a three-wide catch
		// basin. The source is boxed on four sides even across a chunk seam.
		for (int x=-2;x<=2;x++) for (int z=-2;z<=2;z++) {
			if (Math.abs(x*z)==4) continue;
			boolean rim=Math.max(Math.abs(x),Math.abs(z))==2;
			p.put(x,0,z,rim?BASE:x==z?Blocks.SEA_LANTERN:Blocks.DARK_PRISMARINE);
			p.put(x,1,z,rim?x*z==0?BOSS:COPPER:Blocks.WATER);
		}
		for (int s:SIDES) {
			p.put(2*s,2,-1,Blocks.CUT_COPPER_SLAB.waxed().weathered());
			p.put(s,2,-2,Blocks.POTTED_FERN);
			p.put(s,5,0,BOSS);
			p.box(s,6,0,s,9,0,Blocks.IRON_CHAIN);
			p.put(s,10,0,COPPER);
			p.put(0,5,s,COPPER);
			p.put(0,6,s,CAP);
		}
		p.put(0,6,0,BRASS);
		p.put(0,5,0,Blocks.WATER);
		for (int h=2;h<=4;h++) p.fallingWater(0,h,0);
	}

	private static void seat(KingdomLot p) {
		for (int x=-2;x<=2;x++) {
			p.put(x,1,1,BEAM);
			p.put(x,2,1,x==0?BOSS:PINE);
			p.put(x,3,1,Blocks.DARK_OAK_SLAB);
			p.stair(x,1,0,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
		}
		for (int s:SIDES) {
			p.put(2*s,1,0,BEAM);
			p.put(2*s,2,0,Blocks.DARK_OAK_SLAB);
			p.put(2*s,3,1,Blocks.LANTERN);
			p.box(3*s,1,1,3*s,3,1,BEAM);
		}
		p.put(0,2,2,Blocks.AZALEA_LEAVES);
		p.put(0,1,2,Blocks.FLOWERING_AZALEA_LEAVES);
	}

	private static void garden(KingdomCanvas c) {
		// The planting spills beyond the eaves at different depths. A handful
		// of clipped leaves let the red petals stand clear of the stone piers.
		for (int s:SIDES) {
			for (int z:new int[]{-5,5}) {
				c.put(9*s,0,z,Blocks.GRASS_BLOCK);
				c.put(9*s,1,z,LEAF);
				c.put(9*s,1,z+1,Blocks.FLOWERING_AZALEA_LEAVES);
				rose(c,10*s,z);
			}
			c.put(s*6,1,8,LEAF);
			c.put(s*5,1,9,LEAF);
			c.put(s*6,1,-7,Blocks.FLOWERING_AZALEA_LEAVES);
			c.put(s*3,1,-9,LEAF);
			rose(c,4*s,9);
			rose(c,6*s,-8);
		}
		for (int x=-2;x<=2;x++) {
			c.put(x,0,9,Blocks.GRASS_BLOCK);
			c.put(x,1,9,x==2?Blocks.FLOWERING_AZALEA_LEAVES:LEAF);
		}
		rose(c,-2,10);
		rose(c,1,10);
		for (int[] bud:new int[][]{{-5,-10},{7,-9},{-8,7},{9,7},{-1,11},{3,10},{-4,10}}) {
			c.put(bud[0],0,bud[1],Blocks.GRASS_BLOCK);
			c.put(bud[0],1,bud[1],Blocks.POPPY);
		}
	}

	private static void rose(KingdomCanvas c,int x,int z) {
		c.put(x,0,z,Blocks.GRASS_BLOCK);
		var bloom=Blocks.ROSE_BUSH.defaultBlockState();
		c.state(x,1,z,bloom.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.LOWER));
		c.state(x,2,z,bloom.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.UPPER));
	}
}
