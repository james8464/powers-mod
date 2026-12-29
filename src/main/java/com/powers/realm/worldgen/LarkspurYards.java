package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import static com.powers.realm.worldgen.RealmLandscape.noise;
import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** The household's riding school and the shaded spring walk opposite. Keep coordinates. */
final class LarkspurYards {
	private LarkspurYards() {}

	private static final int[] SIDES={-1,1};
	private static final Block BEAM=Blocks.STRIPPED_DARK_OAK_WOOD;

	static void paint(KingdomCanvas c) {
		var p=new KingdomLot(c,0,0,0);
		if (c.near(17,-25,30,6)) {
			close(p,1);
			ring(p);
			stables(p);
			saddlery(p);
		}
		if (c.near(-30,-25,-17,6)) {
			close(p,-1);
			arcade(p);
			spring(p.at(-21,-12,0));
			garden(p);
		}
	}

	private static void close(KingdomLot p,int side) {
		int start=side>0?17:-30;
		wall(p.at(start,-25,0),13,25*side-start);
		wall(p.at(start,6,0),13,25*side-start);
		wall(p.at(30*side,-25,1),31,-5);
		wall(p.at(17*side,-25,1),31,25);
		for (int x=17;x<=26;x++) for (int z=-25;z<=6;z++) {
			if (x<24 && Math.abs(z)>1) continue;
			double seam=noise(x*side,z,4);
			p.put(x*side,0,z,seam>.36 ? Blocks.ANDESITE : seam<-.3 ? Blocks.MOSSY_COBBLESTONE : Blocks.COBBLESTONE);
		}
	}

	private static void wall(KingdomLot p,int width,int gate) {
		for (int a=0;a<=width;a++) {
			int distance=Math.abs(a-gate);
			if (distance<=1) {
				p.put(a,5,0,BEAM);
				p.put(a,6,0,Blocks.STONE_BRICK_SLAB);
				if (distance==1) p.corbel(a,4,0,Blocks.DARK_OAK_STAIRS,a<gate?WEST:EAST);
				else p.put(a,5,0,Blocks.CHISELED_STONE_BRICKS);
			} else if (distance==2 || a==0 || a==width || a%5==0) {
				int top=distance==2 ? 5 : 3;
				p.box(a,1,0,a,top,0,Blocks.STONE_BRICKS);
				p.put(a,1,0,Blocks.MOSSY_STONE_BRICKS);
				p.put(a,top,0,Blocks.CHISELED_STONE_BRICKS);
				p.put(a,top+1,0,distance==2 ? Blocks.LANTERN : Blocks.STONE_BRICK_SLAB);
			} else {
				p.put(a,1,0,a%3==1 ? Blocks.MOSSY_COBBLESTONE : Blocks.COBBLESTONE);
				p.put(a,2,0,Blocks.STONE_BRICKS);
				p.put(a,3,0,Blocks.ANDESITE_SLAB);
			}
		}
	}

	// White boards mark the long side. Hooves wear two darker tracks into the sand.
	private static void ring(KingdomLot p) {
		for (int x=23;x<=29;x++) for (int z=-23;z<=-4;z++) {
			double wear=noise(x,z,3);
			boolean rut=x==24 || x==28 || z==-22 || z==-5;
			p.put(x,0,z,rut && wear>-.4 ? Blocks.DYED_TERRACOTTA.brown() :
					wear>.42 ? Blocks.COARSE_DIRT : wear<-.35 ? Blocks.SAND : Blocks.PACKED_MUD);
		}
		for (int z=-23;z<=-4;z++) {
			if (z==-23 || z==-18 || z==-12 || z==-7 || z==-4) {
				p.put(29,1,z,Blocks.STRIPPED_BIRCH_LOG);
				p.put(29,2,z,Blocks.SMOOTH_QUARTZ_SLAB);
				p.put(30,3,z,Blocks.STONE_BRICKS);
				p.at(29,z,1).workstation(0,3,0,Blocks.WALL_BANNER.yellow());
			} else p.put(29,1,z,Blocks.BIRCH_SLAB);
		}
		for (int z:new int[]{-23,-4}) for (int x:new int[]{23,27,28}) p.put(x,1,z,Blocks.BIRCH_SLAB);
		// A mounting block and a shady wash rail between the gates.
		p.box(19,1,3,19,1,4,Blocks.SPRUCE_PLANKS);
		p.stair(20,1,3,Blocks.SPRUCE_STAIRS,WEST);
		p.box(18,1,5,21,1,5,Blocks.HAY_BLOCK);
		p.box(18,2,5,19,2,5,Blocks.HAY_BLOCK);
		p.put(19,3,5,Blocks.CARPET.yellow());
		p.put(22,1,4,Blocks.COMPOSTER);
		for (int z=1;z<=4;z++) {
			p.put(29,1,z,Blocks.SPRUCE_FENCE);
			if (z==1 || z==4) {
				p.box(29,1,z,29,4,z,Blocks.DARK_OAK_LOG);
				p.corbel(28,4,z,Blocks.SPRUCE_STAIRS,EAST);
			} else {
				trough(p,28,z);
				p.at(28,z,1).workstation(0,3,0,Blocks.TRIPWIRE_HOOK);
				p.box(29,2,z,29,4,z,Blocks.SPRUCE_PLANKS);
			}
		}
		p.box(28,5,0,29,5,5,Blocks.SPRUCE_SLAB);
		for (int z=0;z<=5;z++) p.stair(27,5,z,Blocks.DARK_OAK_STAIRS,EAST);
		p.hanging(28,4,2);
	}

	private static void trough(KingdomLot p,int x,int z) {
		p.c.state(x,1,z,Blocks.WATER_CAULDRON.defaultBlockState().setValue(BlockStateProperties.LEVEL_CAULDRON,3));
	}

	private static void stables(KingdomLot p) {
		p.box(17,1,-24,17,5,-4,Blocks.SPRUCE_PLANKS);
		for (int z=-24;z<=-4;z+=5) {
			p.box(17,1,z,22,1,z,Blocks.SPRUCE_PLANKS);
			for (int x=18;x<22;x++) p.across(x,2,z,Blocks.SPRUCE_FENCE);
			p.box(17,5,z,22,5,z,BEAM);
			for (int x:new int[]{17,22}) {
				p.box(x,1,z,x,5,z,Blocks.DARK_OAK_LOG);
				p.put(x,1,z,Blocks.COBBLESTONE);
			}
			p.put(23,5,z,BEAM);
			p.hanging(23,4,z);
			if (z==-4) break;
			p.box(18,0,z+1,21,0,z+4,Blocks.COARSE_DIRT);
			p.box(22,5,z+1,22,5,z+4,BEAM);
			p.box(18,5,z+1,20,5,z+4,Blocks.SPRUCE_PLANKS);
			p.box(17,3,z+2,17,4,z+3,Blocks.STAINED_GLASS.yellow());
			p.corbel(22,4,z+1,Blocks.SPRUCE_STAIRS,NORTH);
			p.corbel(22,4,z+4,Blocks.SPRUCE_STAIRS,SOUTH);
			if (z==-9) continue;
			for (int i=1;i<=4;i++) {
				var front=p.at(22,z+i,3);
				if (i==2 || i==3) front.workstation(0,1,0,Blocks.SPRUCE_FENCE_GATE);
				else front.across(0,1,0,Blocks.SPRUCE_FENCE);
			}
			trough(p,18,z+1);
			p.put(18,1,z+4,Blocks.HAY_BLOCK);
			p.put(19,0,z+3,Blocks.HAY_BLOCK);
			p.put(21,0,z+1,Blocks.HAY_BLOCK);
			p.put(18,4,z+1,Blocks.IRON_CHAIN);
			p.hanging(18,3,z+1);
		}
		for (int z=-24;z<=-4;z++) {
			p.stair(17,6,z,Blocks.DEEPSLATE_TILE_STAIRS,EAST);
			p.stair(18,7,z,Blocks.DEEPSLATE_TILE_STAIRS,EAST);
			p.stair(19,8,z,Blocks.DEEPSLATE_TILE_STAIRS,EAST);
			p.put(20,8,z,Blocks.DEEPSLATE_TILES);
			p.put(20,9,z,Blocks.DEEPSLATE_TILE_SLAB);
			for (int i=0;i<3;i++) p.stair(23-i,6+i,z,Blocks.DEEPSLATE_TILE_STAIRS,WEST);
			if (z==-24 || z==-4) {
				p.box(18,6,z,22,6,z,Blocks.OAK_PLANKS);
				p.box(19,7,z,21,7,z,Blocks.OAK_PLANKS);
				p.box(20,6,z,20,7,z,Blocks.OCHRE_FROGLIGHT);
			}
		}
	}

	private static void saddlery(KingdomLot p) {
		// The farrier works by the south door. A row of coloured saddle blankets dries over the rack.
		p.box(18,0,-8,21,0,-5,Blocks.STONE_BRICKS);
		p.box(18,1,-8,18,1,-5,Blocks.SPRUCE_PLANKS);
		p.at(18,-8,3).workstation(0,1,0,Blocks.BARREL);
		p.at(18,-7,3).workstation(0,2,0,Blocks.GRINDSTONE);
		p.put(18,2,-5,Blocks.LANTERN);
		p.put(20,1,-8,Blocks.ANVIL);
		p.put(21,1,-8,Blocks.SMITHING_TABLE);
		p.box(18,2,-4,21,4,-4,Blocks.SPRUCE_PLANKS);
		for (int x=18;x<=21;x++) {
			p.at(x,-5,2).workstation(0,3,0,Blocks.TRIPWIRE_HOOK);
			p.put(x,1,-3,Blocks.OAK_LOG);
			p.put(x,2,-3,switch (x) {
				case 18 -> Blocks.CARPET.brown();
				case 19 -> Blocks.CARPET.yellow();
				case 20 -> Blocks.CARPET.white();
				default -> Blocks.CARPET.orange();
			});
		}
	}

	// Pale stone arches give way to a green copper lean-to. Keep the west walk open behind them.
	private static void arcade(KingdomLot p) {
		p.box(-30,1,-23,-30,5,-3,Blocks.TUFF_BRICKS);
		p.box(-29,0,-23,-27,0,-3,Blocks.POLISHED_ANDESITE);
		for (int z=-23;z<=-3;z++) {
			p.stair(-30,7,z,Blocks.DEEPSLATE_TILE_STAIRS,EAST);
			p.box(-29,7,z,-28,7,z,Blocks.CUT_COPPER.waxed().weathered());
			p.put(-27,6,z,Blocks.CUT_COPPER.waxed().weathered());
			p.put(-26,6,z,Blocks.CUT_COPPER_SLAB.waxed().weathered());
			p.put(-27,5,z,Blocks.STONE_BRICKS);
			p.put(-30,6,z,Blocks.STONE_BRICKS);
			p.put(-28,0,z,Blocks.SMOOTH_STONE);
		}
		for (int z=-23;z<=-3;z+=5) {
			p.box(-30,1,z,-30,5,z,Blocks.STONE_BRICKS);
			p.box(-29,6,z,-28,6,z,BEAM);
			p.box(-27,1,z,-27,4,z,Blocks.POLISHED_ANDESITE);
			p.put(-27,1,z,Blocks.MOSSY_STONE_BRICKS);
			p.put(-27,4,z,Blocks.CHISELED_STONE_BRICKS);
			if (z==-3) break;
			p.corbel(-27,4,z+1,Blocks.STONE_BRICK_STAIRS,NORTH);
			p.corbel(-27,4,z+4,Blocks.STONE_BRICK_STAIRS,SOUTH);
			p.box(-30,2,z+2,-30,4,z+3,Blocks.STAINED_GLASS.yellow());
			p.put(-29,6,z+2,Blocks.IRON_CHAIN);
			p.hanging(-29,5,z+2);
			if (z==-18 || z==-8) {
				p.stair(-29,1,z+2,Blocks.SPRUCE_STAIRS,WEST);
				p.stair(-29,1,z+3,Blocks.SPRUCE_STAIRS,WEST);
				p.put(-29,1,z+4,Blocks.SPRUCE_PLANKS);
				p.put(-29,2,z+4,z==-18 ? Blocks.POTTED_FERN : Blocks.POTTED_CORNFLOWER);
			}
			if (z!=-13) {
				p.box(-27,6,z+1,-27,6,z+3,Blocks.AZALEA_LEAVES);
				p.put(-27,5,z+3,Blocks.FLOWERING_AZALEA_LEAVES);
			}
		}
	}

	private static void spring(KingdomLot p) {
		// A single spring drops into a fully walled basin. The return channel sits in the north pier.
		p.box(-2,0,-2,2,0,2,Blocks.PRISMARINE);
		p.put(0,0,0,Blocks.SEA_LANTERN);
		for (int x=-2;x<=2;x++) for (int z=-2;z<=2;z++) {
			if (Math.max(Math.abs(x),Math.abs(z))==2)
				p.put(x,1,z,Math.abs(x*z)==4 ? Blocks.CHISELED_STONE_BRICKS : Blocks.POLISHED_ANDESITE);
			else p.put(x,1,z,Blocks.WATER);
		}
		p.box(0,1,-1,0,4,-1,Blocks.STONE_BRICKS);
		p.put(0,3,-1,Blocks.CHISELED_STONE_BRICKS);
		p.put(0,4,0,Blocks.WATER);
		p.put(0,4,1,Blocks.CHISELED_STONE_BRICKS);
		for (int s:SIDES) {
			p.put(s,4,0,Blocks.POLISHED_ANDESITE);
			p.put(s,5,0,Blocks.STONE_BRICK_SLAB);
			p.put(s*2,2,-2,Blocks.LANTERN);
			p.stair(s*2,1,-3,Blocks.MOSSY_STONE_BRICK_STAIRS,SOUTH);
			p.stair(s*2,1,3,Blocks.MOSSY_STONE_BRICK_STAIRS,NORTH);
		}
		p.box(0,5,-1,0,5,1,Blocks.STONE_BRICK_SLAB);
		p.put(0,5,0,Blocks.CHISELED_STONE_BRICKS);
		p.put(0,6,0,Blocks.LANTERN);
		p.fallingWater(0,3,0);
		p.fallingWater(0,2,0);
	}

	private static void garden(KingdomLot p) {
		// The returning path bends round the orchard and narrows behind the spring.
		for (int z=-23;z<=-4;z++) {
			p.put(-18,0,z,z%4==0 ? Blocks.GRAVEL : Blocks.MOSSY_COBBLESTONE);
			if (z!=-16 && z!=-8 && z!=-4) continue;
			for (int x=-23;x<=-19;x++) p.put(x,0,z,x%3==0 ? Blocks.ANDESITE : Blocks.GRAVEL);
		}
		p.box(-23,1,-24,-19,1,-24,Blocks.OAK_LEAVES);
		p.box(-22,2,-24,-20,2,-24,Blocks.FLOWERING_AZALEA_LEAVES);
		p.box(-23,1,-21,-23,1,-19,Blocks.AZALEA_LEAVES);
		p.box(-23,1,-7,-23,1,-5,Blocks.OAK_LEAVES);
		p.box(-29,1,-24,-27,1,-24,Blocks.FLOWERING_AZALEA_LEAVES);
		orchard(p);
		for (int z:new int[]{-7,-6,-5}) p.stair(-19,1,z,Blocks.SPRUCE_STAIRS,EAST);
		for (int x=-22;x<=-20;x++) {
			p.put(x,1,-7,x==-21 ? Blocks.CORNFLOWER : Blocks.OXEYE_DAISY);
			p.put(x,1,-5,x==-20 ? Blocks.PINK_TULIP : Blocks.WHITE_TULIP);
		}
		for (int[] patch:new int[][]{{-22,-23},{-19,-21},{-22,-17},{-21,-15},{-22,-3},{-19,-3},{-28,5}})
			bloom(p,patch[0],patch[1],patch[0]%2==0 ? Blocks.PEONY : Blocks.ROSE_BUSH);
		p.put(-20,1,-17,Blocks.LILY_OF_THE_VALLEY);
		p.put(-23,1,-18,Blocks.CORNFLOWER);
		p.put(-19,1,-18,Blocks.OXEYE_DAISY);
		p.put(-22,1,-6,Blocks.LILY_OF_THE_VALLEY);
		p.put(-20,1,-6,Blocks.CORNFLOWER);
		// A gardener's bench by the south gate with baskets, a watering barrel and fresh cuttings.
		p.box(-29,0,0,-27,0,3,Blocks.GRAVEL);
		p.box(-29,1,0,-29,1,3,Blocks.SPRUCE_PLANKS);
		p.put(-29,2,0,Blocks.LANTERN);
		p.put(-29,2,1,Blocks.POTTED_AZALEA);
		p.put(-29,2,2,Blocks.FLOWER_POT);
		p.put(-29,2,3,Blocks.POTTED_FERN);
		p.put(-29,1,4,Blocks.COMPOSTER);
		trough(p,-28,4);
		p.box(-23,1,5,-18,1,5,Blocks.AZALEA_LEAVES);
		p.box(-20,2,5,-18,2,5,Blocks.FLOWERING_AZALEA_LEAVES);
		p.box(-23,1,2,-23,1,4,Blocks.OAK_LEAVES);
		p.box(-18,1,2,-18,1,4,Blocks.OAK_LEAVES);
		for (int x=-22;x<=-19;x++) {
			p.put(x,1,4,x%2==0 ? Blocks.ORANGE_TULIP : Blocks.RED_TULIP);
			p.put(x,1,3,x%2==0 ? Blocks.CORNFLOWER : Blocks.OXEYE_DAISY);
			p.put(x,1,2,x%2==0 ? Blocks.WHITE_TULIP : Blocks.PINK_TULIP);
		}
	}

	private static void bloom(KingdomLot p,int x,int z,Block plant) {
		p.put(x,1,z,plant);
		p.c.state(x,2,z,plant.defaultBlockState().setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.UPPER));
	}

	private static void orchard(KingdomLot p) {
		// A pollarded cacao tree. Each ripe pod has a real log to grow back on.
		bough(p,-20,6,-21,2);
		bough(p,-23,6,-20,2);
		bough(p,-20,7,-18,2);
		bough(p,-21,8,-20,3);
		p.put(-21,0,-20,Blocks.ROOTED_DIRT);
		p.box(-21,1,-20,-21,7,-20,Blocks.JUNGLE_LOG);
		p.box(-22,4,-20,-22,5,-20,Blocks.JUNGLE_LOG);
		p.box(-20,4,-20,-20,6,-20,Blocks.JUNGLE_LOG);
		p.box(-20,5,-19,-20,6,-19,Blocks.JUNGLE_LOG);
		pod(p,-21,2,-19,NORTH);
		pod(p,-22,3,-20,EAST);
		pod(p,-20,4,-21,SOUTH);
		pod(p,-22,4,-19,NORTH);
		pod(p,-19,5,-19,WEST);
	}

	private static void bough(KingdomLot p,int x,int y,int z,int r) {
		for (int a=-r;a<=r;a++) for (int b=-r;b<=r;b++) {
			int d=a*a+b*b;
			if (d>r*r) continue;
			int depth=d<=2 ? 1 : 0;
			p.box(x+a,y-depth,z+b,x+a,y+depth,z+b,Blocks.JUNGLE_LEAVES);
			if (noise(x+a,z+b,2)>.33) p.put(x+a,y+depth,z+b,Blocks.FLOWERING_AZALEA_LEAVES);
		}
	}

	private static void pod(KingdomLot p,int x,int y,int z,Direction trunk) {
		p.c.state(x,y,z,Blocks.COCOA.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,trunk)
				.setValue(BlockStateProperties.AGE_2,2));
	}
}
