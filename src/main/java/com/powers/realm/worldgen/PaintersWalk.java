package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.powers.realm.worldgen.OchreHall.BEAM;
import static com.powers.realm.worldgen.OchreHall.OCHRE;
import static com.powers.realm.worldgen.OchreHall.POST;
import static com.powers.realm.worldgen.OchreHall.STUD;
import static net.minecraft.core.Direction.WEST;
import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;

/** The same scraps of orange cloth pad the bridge rails and dry on the
 * workshop benches. Two north lights keep the colour tables out of direct sun. */
final class PaintersWalk {
	private static final Block PLANK=Blocks.ACACIA_PLANKS;
	private static final Block STONE=Blocks.CUT_SANDSTONE;
	private static final int[] SIDES={-1,1};

	private PaintersWalk() {}

	static void paint(KingdomCanvas c) {
		if (c.near(22,-29,36,13)) retainingWall(new KingdomLot(c,29,0,0));
		if (c.near(16,-4,38,4)) bridge(c);
		if (c.near(37,-12,56,13)) workshop(new KingdomLot(c,46,0,0));
	}

	// Stepped ore bins shore up the cutting. The low arches on opposite banks
	// are offset so a cart can draw up while another passes.
	private static void retainingWall(KingdomLot p) {
		for (int s:SIDES) {
			for (int z=-29;z<=13;z++) {
				int toe=Math.min(3,Math.min(z+29,13-z));
				int h=-10+toe+Math.min(3,Math.max(0,(20-Math.abs(z+3))/5));
				if (s<0 && z< -9) h--;
				int x=4*s;
				p.box(x,-13,z,6*s,h-2,z,Blocks.TUFF_BRICKS);
				p.box(x,h-1,z,6*s,h,z,Blocks.STONE_BRICKS);
				p.put(x,h,z,Blocks.POLISHED_ANDESITE);
				p.put(x,h+1,z,Blocks.STONE_BRICK_SLAB);
				p.put(3*s,-11,z,z%3==0 ? Blocks.MOSSY_COBBLESTONE : Blocks.COBBLESTONE);
				p.put(3*s,-10,z,Blocks.AIR);
				p.put(3*s,-9,z,Blocks.AIR);
				if ((z+2*s)%7==0) {
					p.box(3*s,-11,z,3*s,h,z,BEAM);
					p.put(3*s,-10,z,Blocks.POLISHED_TUFF);
					p.put(3*s,h,z,STUD);
					p.put(3*s,h+1,z,Blocks.STONE_BRICK_SLAB);
					if (Math.abs(z)>5) p.put(4*s,h+1,z,Blocks.AZALEA_LEAVES);
				} else if (Math.abs(z)>5 && (z+s)%6==0 && h> -9) {
					p.box(4*s,h+1,z,5*s,h+1,z+1,Blocks.AZALEA_LEAVES);
					p.put(4*s,h+2,z,Blocks.FLOWERING_AZALEA_LEAVES);
				}
			}
			for (int z:new int[]{s>0 ? -19 : -12, s>0 ? 8 : 5}) {
				var stall=p.at(4*s,z,s>0 ? 1 : 3);
				stall.box(-1,-11,-2,1,-11,1,Blocks.ANDESITE);
				stall.box(-1,-10,-2,1,-8,1,Blocks.AIR);
				stall.box(-2,-7,1,2,-7,1,BEAM);
				stall.box(-2,-6,1,2,-6,1,Blocks.ACACIA_SLAB);
				for (int u:new int[]{-2,2}) {
					stall.box(u,-11,1,u,-7,1,BEAM);
					stall.put(u,-8,1,STUD);
					stall.corbel(u/2,-8,1,Blocks.DARK_OAK_STAIRS,u<0 ? WEST : EAST);
				}
				stall.hanging(0,-8,1);
				stall.workstation(s,-10,-1,Blocks.BARREL);
				stall.workstation(s,-9,-1,Blocks.BARREL);
				stall.put(0,-10,-1,z>0 ? Blocks.RAW_COPPER_BLOCK : Blocks.COMPOSTER);
				stall.put(-s,-10,-1,z>0 ? Blocks.COPPER_ORE : Blocks.PUMPKIN);
			}
		}
	}

	private static void bridge(KingdomCanvas c) {
		var p=new KingdomLot(c,0,0,0);
		p.box(16,0,-3,38,0,3,Blocks.SPRUCE_PLANKS);
		var rail=Blocks.ANVIL.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,EAST);
		for (int s:SIDES) {
			int z=s*3;
			p.box(16,-1,z,38,0,z,BEAM);
			p.box(16,0,2*s,38,0,2*s,PLANK);
			for (int x=17;x<=38;x++) {
				c.state(x,1,z,rail);
				p.put(x,2,z,Blocks.CARPET.orange());
			}
			for (int x:new int[]{21,36}) {
				int d=x==21 ? 1 : -1;
				p.box(x-1,-11,z,x+1,-5,z,Blocks.STONE_BRICKS);
				p.box(x,-4,z,x,-2,z,BEAM);
				p.line(x,-6,z,x+5*d,-1,z,BEAM);
				p.line(x,-6,z,x-2*d,-2,z,OCHRE);
				p.put(x,-5,z+s,STUD);
				p.put(x+3*d,-3,z+s,STUD);
			}
		}
		for (int x:new int[]{18,27,36}) {
			p.box(x,-1,-3,x,-1,3,BEAM);
			p.box(x,6,-3,x,6,3,OCHRE);
			p.box(x,7,-2,x,7,2,Blocks.ACACIA_SLAB);
			for (int s:SIDES) {
				p.put(x,1,3*s,Blocks.STONE_BRICK_WALL);
				p.box(x,2,3*s,x,5,3*s,OCHRE);
				p.put(x,5,3*s,STUD);
				p.corbel(x,5,2*s,Blocks.ACACIA_STAIRS,s<0 ? NORTH : SOUTH);
				p.hanging(x,5,s);
				p.put(x,7,s*3,Blocks.CUT_SANDSTONE_SLAB);
			}
		}
		p.put(29,-2,0,Blocks.IRON_CHAIN);
		p.put(29,-1,0,BEAM);
		p.hanging(29,-3,0);
	}

	private static void workshop(KingdomLot p) {
		p.box(-7,-3,-10,7,-1,10,STONE);
		p.box(-7,0,-10,7,0,10,Blocks.BIRCH_PLANKS);
		p.box(-7,0,-1,2,0,1,PLANK);
		p.box(0,0,0,2,0,10,PLANK);
		for (int s:SIDES) {
			int x=7*s;
			p.box(x,1,-10,x,6,10,PLANK);
			for (int z=-10;z<=10;z+=5) {
				if (s<0 && z==0) continue;
				p.box(x,1,z,x,6,z,POST);
				p.box(x+s,0,z,x+s,2,z,STONE);
				p.put(x+s,3,z,STUD);
				p.box(x+s,4,z,x+s,6,z,BEAM);
			}
			for (int z:new int[]{-8,-3,2,7}) {
				if (s<0 && Math.abs(z)<6) continue;
				p.box(x,2,z-1,x,4,z+1,Blocks.GLASS);
				p.box(x+s,1,z-1,x+s,1,z+1,Blocks.SANDSTONE_SLAB);
			}
			p.box(-7,1,10*s,7,6,10*s,PLANK);
			p.box(-7,1,10*s,7,1,10*s,STONE);
			for (int a:new int[]{-6,-2,4,6}) p.box(a,1,10*s,a,6,10*s,POST);
			p.box(-5,2,10*s,-3,4,10*s,Blocks.STAINED_GLASS.yellow());
			p.box(0,2,10*s,2,4,10*s,Blocks.GLASS);
			p.box(-8,6,10*s,8,6,10*s,BEAM);
			p.box(-8,5,s*3,-7,5,s*3,BEAM);
			p.box(-8,1,s*3,-8,4,s*3,POST);
			p.put(-8,4,s*3,STUD);
		}
		p.box(-7,1,-2,-7,4,2,Blocks.AIR);
		p.box(-8,5,-4,-8,5,4,BEAM);
		p.box(0,1,10,2,3,10,Blocks.AIR);
		p.box(-1,0,11,3,0,13,STONE);
		p.box(-1,4,11,3,4,12,Blocks.ACACIA_SLAB);
		for (int x:new int[]{-1,3}) {
			p.box(x,1,12,x,3,12,POST);
			p.put(x,3,11,Blocks.IRON_CHAIN);
			p.hanging(x,2,11);
		}
		northLight(p,-10);
		northLight(p,0);
		trusses(p);
		loadingBay(p);
		benches(p);
		dyeFrames(p);
	}

	private static void trusses(KingdomLot p) {
		for (int s:SIDES) {
			var wall=p.at(7*s,s<0 ? -8 : -3,s<0 ? 1 : 3);
			for (int window=0;window<(s<0 ? 2 : 4);window++) {
				int u=s<0 ? window*15 : 5-window*5;
				var bay=wall.at(u,0,0);
				bay.box(-1,5,1,1,5,1,Blocks.DARK_OAK_SLAB);
				bay.corbel(-1,4,1,Blocks.ACACIA_STAIRS,EAST);
				bay.corbel(1,4,1,Blocks.ACACIA_STAIRS,WEST);
				bay.shutter(-1,2,1,Blocks.ACACIA_TRAPDOOR);
				bay.shutter(1,2,1,Blocks.ACACIA_TRAPDOOR);
				bay.put(0,1,1,STONE);
				bay.put(0,2,1,window%2==0 ? Blocks.POTTED_ORANGE_TULIP : Blocks.POTTED_AZURE_BLUET);
			}
			p.box(6*s,5,-9,6*s,5,9,BEAM);
			p.box(5*s,7,-8,5*s,7,-3,BEAM);
			p.box(5*s,7,2,5*s,7,7,BEAM);
			p.corbel(-9,4,3*s,Blocks.DARK_OAK_STAIRS,EAST);
			p.put(-9,5,3*s,STUD);
			p.put(-9,6,3*s,Blocks.DARK_OAK_SLAB);
			p.put(-9,2,3*s,STONE);
			p.put(-9,3,3*s,Blocks.LANTERN);
		}
		for (int z:new int[]{-6,4}) {
			p.box(-6,6,z,6,6,z,BEAM);
			for (int s:SIDES) {
				p.line(6*s,4,z,4*s,6,z,BEAM);
				p.line(5*s,7,z,3*s,9,z,OCHRE);
				p.put(5*s,6,z,STUD);
				p.corbel(4*s,5,z,Blocks.DARK_OAK_STAIRS,s>0 ? EAST : WEST);
			}
			p.box(0,6,z,0,9,z,OCHRE);
			p.put(0,6,z,STUD);
			p.put(0,5,z,Blocks.IRON_CHAIN);
			p.hanging(0,4,z);
		}
		p.box(-9,6,-2,-9,6,2,Blocks.DARK_OAK_SLAB);
		for (int z=-2;z<=2;z++) {
			p.stair(-8,6,z,Blocks.CUT_COPPER_STAIRS.waxed().exposed(),EAST);
			p.put(-7,7,z,z==0 ? STUD : BEAM);
		}
		p.box(-7,8,-1,-7,8,1,BEAM);
		p.put(-7,8,0,Blocks.OCHRE_FROGLIGHT);
		p.put(-7,9,0,BEAM);
	}

	private static void loadingBay(KingdomLot p) {
		var tile=Blocks.CUT_COPPER_STAIRS.waxed().exposed();
		for (int x=-7;x<=7;x++) {
			p.stair(x,6,11,tile,NORTH);
			p.corbel(x,5,11,Blocks.DARK_OAK_STAIRS,NORTH);
			p.stair(x,6,-11,tile,SOUTH);
		}
		for (int x:new int[]{-7,-2,4,7}) {
			p.box(x,-2,11,x,1,11,STONE);
			p.box(x,2,11,x,5,11,BEAM);
			p.put(x,4,11,STUD);
			p.corbel(x,5,12,Blocks.ACACIA_STAIRS,NORTH);
			p.put(x,1,12,Blocks.SANDSTONE_SLAB);
			p.box(x,1,-11,x,5,-11,BEAM);
			p.put(x,1,-11,STONE);
			p.put(x,5,-11,STUD);
		}
		p.box(-6,1,11,-3,1,11,BEAM);
		p.box(-6,2,11,-3,2,11,Blocks.GRASS_BLOCK);
		p.box(-6,3,11,-5,3,11,Blocks.AZALEA_LEAVES);
		p.put(-4,3,11,Blocks.ORANGE_TULIP);
		p.put(-3,3,11,Blocks.ALLIUM);
		for (int x=-6;x<=-3;x++) p.shutter(x,2,12,Blocks.ACACIA_TRAPDOOR);
		p.box(-1,5,11,3,5,12,BEAM);
		p.box(-1,6,12,3,6,12,Blocks.CUT_COPPER_SLAB.waxed().exposed());
		p.box(-1,5,13,3,5,13,Blocks.DARK_OAK_SLAB);
		p.box(0,6,11,2,6,11,BEAM);
		p.put(1,6,12,STUD);
		for (int x:new int[]{-1,3}) {
			p.put(x,4,12,BEAM);
			p.corbel(x,4,13,Blocks.ACACIA_STAIRS,NORTH);
			p.put(x,1,12,STONE);
		}
		p.box(5,0,11,6,0,12,STONE);
		p.workstation(5,1,11,Blocks.BARREL);
		p.workstation(6,1,11,Blocks.BARREL);
		p.workstation(5,2,11,Blocks.BARREL);
		p.put(6,2,11,Blocks.LANTERN);
		p.put(5,1,12,Blocks.COMPOSTER);
		p.put(6,1,12,Blocks.MUD_BRICK_SLAB);
		p.box(-6,1,-11,-3,1,-11,Blocks.SANDSTONE_SLAB);
		p.box(-1,1,-11,3,1,-11,Blocks.SANDSTONE_SLAB);
		for (int x:new int[]{-5,-3,0,2}) {
			p.corbel(x,5,-11,Blocks.ACACIA_STAIRS,SOUTH);
			p.at(x,-11,2).shutter(0,3,0,Blocks.ACACIA_TRAPDOOR);
		}
	}

	private static void dyeFrames(KingdomLot p) {
		// A sample still on the tenter, with its hem folded over a low stretcher.
		for (int x:new int[]{-3,2}) {
			p.box(x,1,-7,x,1,x>0 ? -6 : -5,BEAM);
			p.box(x,2,-6,x,4,-6,Blocks.DARK_OAK_FENCE);
			p.put(x,5,-6,STUD);
		}
		p.box(-2,5,-6,1,5,-6,BEAM);
		for (int x=-2;x<=1;x++) {
			int fold=x==-1 ? 1 : 0;
			p.put(x,4,-6,Blocks.WOOL.white());
			p.put(x,3,-6,fold==0 ? Blocks.WOOL.yellow() : Blocks.WOOL.white());
			p.put(x,2,-6,fold==0 ? Blocks.WOOL.orange() : Blocks.WOOL.yellow());
			p.put(x,1,-6,Blocks.WOOL.red());
		}
		p.box(-2,1,-5,0,1,-5,Blocks.CARPET.red());
		p.box(-3,1,-2,1,1,-2,Blocks.DARK_OAK_SLAB);
		p.put(-2,1,-2,Blocks.CARTOGRAPHY_TABLE);
		p.put(-2,2,-2,Blocks.FLOWER_POT);
		p.put(0,1,-2,Blocks.BARREL);
		p.put(0,2,-2,Blocks.POTTED_POPPY);
		for (int x:new int[]{3,6}) {
			p.box(x,1,7,x,4,7,Blocks.DARK_OAK_FENCE);
			p.put(x,5,7,STUD);
		}
		p.box(4,5,7,5,5,7,BEAM);
		p.box(4,3,7,4,4,7,Blocks.WOOL.yellow());
		p.box(5,2,7,5,4,7,Blocks.WOOL.orange());
		p.put(5,1,7,Blocks.COMPOSTER);
		p.box(-3,1,2,-2,1,3,Blocks.WOOL.red());
		p.put(-3,2,3,Blocks.WOOL.orange());
		p.put(-2,2,2,Blocks.CARPET.orange());
		p.put(-2,2,3,Blocks.CARPET.yellow());
		p.put(-5,2,6,Blocks.FLOWER_POT);
	}

	private static void northLight(KingdomLot p,int z) {
		p.box(-7,6,z,7,6,z,BEAM);
		p.box(-7,7,z,7,10,z,Blocks.GLASS);
		for (int x:new int[]{-7,-3,3,7}) p.box(x,7,z,x,10,z,OCHRE);
		for (int i=0;i<10;i++) {
			int h=11-i/2;
			for (int s:SIDES) {
				p.box(7*s,6,z+i,7*s,h-1,z+i,PLANK);
				p.put(8*s,h-1,z+i,BEAM);
			}
			for (int x=-8;x<=8;x++) {
				if (i%2==0) p.stair(x,h,z+i,Math.abs(x)==8 ? Blocks.DARK_OAK_STAIRS
						: Blocks.CUT_COPPER_STAIRS.waxed().exposed(),NORTH);
				else p.put(x,h,z+i,Math.abs(x)==8 ? BEAM : Blocks.CUT_COPPER.waxed().exposed());
			}
		}
		p.box(-8,11,z-1,8,11,z-1,Blocks.ACACIA_SLAB);
		for (int x:new int[]{-4,4}) {
			p.put(x,6,z+1,BEAM);
			p.put(x,5,z+1,Blocks.IRON_CHAIN);
			p.hanging(x,4,z+1);
		}
	}

	private static void benches(KingdomLot p) {
		// Pigments are ground in the north room, then washed and hung in the south.
		p.box(-5,1,-8,-5,1,-4,Blocks.DARK_OAK_PLANKS);
		p.workstation(-5,2,-8,Blocks.GRINDSTONE);
		p.put(-5,2,-6,Blocks.FLOWER_POT);
		p.put(-5,2,-4,Blocks.POTTED_ORANGE_TULIP);
		p.put(-4,1,-9,Blocks.CRAFTING_TABLE);
		p.put(-3,1,-9,Blocks.STONECUTTER);
		p.put(0,1,-9,Blocks.CARTOGRAPHY_TABLE);
		p.box(3,1,-9,5,2,-9,Blocks.BARREL);
		p.workstation(3,3,-9,Blocks.BARREL);
		p.put(5,3,-9,Blocks.LANTERN);
		p.box(5,1,-5,5,1,4,BEAM);
		Block[] cloth={Blocks.CARPET.red(),Blocks.CARPET.orange(),Blocks.CARPET.yellow(),Blocks.CARPET.lime()};
		for (int i=0;i<4;i++) {
			p.put(5,2,i*2-4,cloth[i]);
			p.put(5,2,i*2-3,cloth[i]);
		}
		p.put(5,2,4,Blocks.LANTERN);
		p.put(5,1,6,Blocks.WATER_CAULDRON);
		p.put(5,1,8,Blocks.WATER_CAULDRON);
		p.put(6,1,9,Blocks.COMPOSTER);
		p.workstation(-5,1,8,Blocks.LOOM);
		p.workstation(-4,1,8,Blocks.LOOM);
		p.box(-6,1,4,-3,1,4,Blocks.BIRCH_SLAB);
		p.box(-6,1,5,-6,2,6,Blocks.WOOL.orange());
		p.box(-5,1,5,-4,1,5,Blocks.WOOL.white());
		p.put(-4,2,5,Blocks.CARPET.orange());
	}
}
