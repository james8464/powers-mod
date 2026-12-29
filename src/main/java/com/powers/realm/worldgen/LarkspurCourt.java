package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;
import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.ANDESITE;
import static net.minecraft.world.level.block.Blocks.BARREL;
import static net.minecraft.world.level.block.Blocks.BOOKSHELF;
import static net.minecraft.world.level.block.Blocks.CAKE;
import static net.minecraft.world.level.block.Blocks.CARPET;
import static net.minecraft.world.level.block.Blocks.CHISELED_STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.CHISELED_TUFF_BRICKS;
import static net.minecraft.world.level.block.Blocks.COBBLESTONE;
import static net.minecraft.world.level.block.Blocks.CRACKED_STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_FENCE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_LOG;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_STAIRS;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_BRICKS;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_BRICK_SLAB;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_BRICK_STAIRS;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_TILE_STAIRS;
import static net.minecraft.world.level.block.Blocks.DYED_CANDLE;
import static net.minecraft.world.level.block.Blocks.FLOWER_POT;
import static net.minecraft.world.level.block.Blocks.GLASS_PANE;
import static net.minecraft.world.level.block.Blocks.GOLD_BLOCK;
import static net.minecraft.world.level.block.Blocks.IRON_BARS;
import static net.minecraft.world.level.block.Blocks.IRON_CHAIN;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.LECTERN;
import static net.minecraft.world.level.block.Blocks.MOSSY_COBBLESTONE;
import static net.minecraft.world.level.block.Blocks.MOSSY_STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE;
import static net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE_STAIRS;
import static net.minecraft.world.level.block.Blocks.POTTED_DANDELION;
import static net.minecraft.world.level.block.Blocks.SMOOTH_STONE;
import static net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_SLAB;
import static net.minecraft.world.level.block.Blocks.SPRUCE_STAIRS;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS_PANE;
import static net.minecraft.world.level.block.Blocks.STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.STONE_BRICK_SLAB;
import static net.minecraft.world.level.block.Blocks.STONE_BRICK_STAIRS;
import static net.minecraft.world.level.block.Blocks.STRIPPED_DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_OAK_LOG;
import static net.minecraft.world.level.block.Blocks.TORCH;
import static net.minecraft.world.level.block.Blocks.TUFF_BRICKS;
import static net.minecraft.world.level.block.Blocks.TUFF_BRICK_WALL;
import static net.minecraft.world.level.block.Blocks.WALL_BANNER;
import static net.minecraft.world.level.block.Blocks.WALL_TORCH;
import static net.minecraft.world.level.block.Blocks.WOOL;
import static net.minecraft.world.level.block.Blocks.WOOL_SLAB;

/** Sunspire's winter hall. The tower path slips past the left side of the high table. */
final class LarkspurCourt {
	private static final int[] SIDES={-1,1};
	private static final int[] TRUSSES={-7,-12,-17,-22,-27};
	private static final Block BEAM=STRIPPED_DARK_OAK_WOOD, SUN=WOOL.yellow(), GOLD=STAINED_GLASS.yellow();

	private LarkspurCourt() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-14,-28,14,-3)) return;
		var p=new KingdomLot(c,0,0,0);
		floor(p);
		p.box(-12,1,-28,12,15,-28,STONE_BRICKS);
		p.box(-12,1,-4,12,15,-4,STONE_BRICKS);
		for (int s:SIDES) {
			arcade(p,s);
			feast(p,s);
		}
		roof(p);
		porch(p);
		highSeat(p);
		stair(p);
	}

	private static void floor(KingdomLot p) {
		p.box(-14,0,-28,14,0,-3,STONE_BRICKS);
		p.box(-12,0,-27,12,0,-5,ANDESITE);
		p.box(-8,0,-25,8,0,-5,SMOOTH_STONE);
		p.box(-2,0,-20,2,0,-3,POLISHED_ANDESITE);
		p.box(-2,1,-20,2,1,-5,CARPET.yellow());
		for (int s:SIDES) {
			p.box(3*s,0,-20,3*s,0,-4,TUFF_BRICKS);
			p.box(4*s,0,-20,7*s,0,-7,SPRUCE_PLANKS);
			for (int z:TRUSSES) {
				p.put(3*s,0,z,CHISELED_STONE_BRICKS);
				if (z>=-20) {
					p.put(2*s,0,z,OCHRE_FROGLIGHT);
					p.put(2*s,1,z,CARPET.orange());
				}
			}
		}
	}

	// Four deep niches between the piers. The galleries carry the timber frame above.
	private static void arcade(KingdomLot p,int s) {
		int x=13*s;
		p.box(x,1,-28,x,3,-4,COBBLESTONE);
		p.box(x,4,-28,x,7,-4,STONE_BRICKS);
		p.box(x,8,-28,x,15,-4,TUFF_BRICKS);
		p.box(9*s,9,-27,12*s,9,-5,SPRUCE_PLANKS);
		p.box(8*s,9,-27,9*s,9,-5,BEAM);
		for (int z=-27;z<=-7;z++) p.at(8*s,z,1).across(0,10,0,DARK_OAK_FENCE);
		for (int z:TRUSSES) {
			// Paired carved supports leave an uninterrupted stair channel between them.
			p.box(x,1,z,14*s,9,z,STONE_BRICKS);
			p.box(14*s,1,z,14*s,2,z,MOSSY_STONE_BRICKS);
			p.put(14*s,6,z,CHISELED_STONE_BRICKS);
			p.stair(14*s,10,z,STONE_BRICK_STAIRS,s<0?EAST:WEST);
			p.box(x,10,z,x,15,z,DARK_OAK_LOG);
			for (int col:new int[]{9*s,12*s}) {
				p.box(col,1,z,col,2,z,TUFF_BRICKS);
				p.box(col,3,z,col,7,z,POLISHED_ANDESITE);
				p.put(col,3,z,CHISELED_STONE_BRICKS);
				p.put(col,7,z,CHISELED_TUFF_BRICKS);
				p.put(col,8,z,STONE_BRICKS);
				if (z>-27) p.stair(col,1,z-1,STONE_BRICK_STAIRS,SOUTH);
				p.stair(col,1,z+1,STONE_BRICK_STAIRS,NORTH);
				p.corbel(col,8,z-1,STONE_BRICK_STAIRS,SOUTH);
				p.corbel(col,8,z+1,STONE_BRICK_STAIRS,NORTH);
			}
			p.box(9*s,9,z,12*s,9,z,BEAM);
			p.at(8*s,z,s<0?3:1).workstation(0,5,0,WALL_TORCH);
			p.put(8*s,8,z,BEAM);
			p.put(8*s,10,z,CHISELED_STONE_BRICKS);
			p.put(8*s,11,z,TORCH);
			if (z==-27) continue;
			for (int d=1;d<=4;d++) {
				int v=z-d;
				boolean centre=d==2 || d==3;
				p.box(x,2,v,x,5,v,centre?COBBLESTONE:ANDESITE);
				if (d==1 || d==2) p.put(x,1,v,MOSSY_COBBLESTONE);
				p.put(x,6,v,centre?CRACKED_STONE_BRICKS:STONE_BRICKS);
				if (centre) {
					p.put(x,10,v,CHISELED_STONE_BRICKS);
					for (int h=11;h<=14;h++) p.at(x,v,1).across(0,h,0,
							h==11 || h==14?STAINED_GLASS_PANE.yellow():GLASS_PANE);
					p.corbel(x,15,v,STONE_BRICK_STAIRS,s<0?WEST:EAST);
				}
				p.c.state(8*s,8,v,IRON_CHAIN.defaultBlockState().setValue(BlockStateProperties.AXIS,Direction.Axis.Z));
			}
			p.box(8*s,6,z-2,8*s,7,z-2,SUN);
			p.c.state(8*s,5,z-2,WOOL_SLAB.yellow().defaultBlockState().setValue(BlockStateProperties.SLAB_TYPE,SlabType.TOP));
		}
		// The west recesses hold the overflow benches and a spare keg.
		if (s<0) for (int z:new int[]{-9,-14,-19,-24}) {
			p.stair(-12,1,z,SPRUCE_STAIRS,WEST);
			p.stair(-12,1,z-1,SPRUCE_STAIRS,WEST);
			p.at(-12,z,3).workstation(0,2,2,BARREL);
			p.put(-10,1,z,SPRUCE_PLANKS);
		}
	}

	private static void feast(KingdomLot p,int s) {
		int x=6*s;
		for (int z=-19;z<=-8;z++) {
			if (z==-14 || z==-13) continue;
			p.put(x,1,z,z==-8 || z==-15 || z==-19 || z==-12?STRIPPED_OAK_LOG:OAK_PLANKS);
			if (z%2==0 || z==-19 || z==-15) {
				p.put(x-1,1,z,SPRUCE_SLAB);
				p.put(x+1,1,z,SPRUCE_SLAB);
			}
		}
		p.put(x,2,s<0?-11:-9,CAKE);
		p.put(x,2,s<0?-18:-16,CAKE);
		p.put(x,2,s<0?-9:-11,POTTED_DANDELION);
		p.put(x,2,s<0?-16:-18,FLOWER_POT);
		for (int z:new int[]{-8,-12,-15,-19}) {
			p.c.state(x,2,z,DYED_CANDLE.red().defaultBlockState().setValue(BlockStateProperties.LIT,true)
					.setValue(BlockStateProperties.CANDLES,z==-12 || z==-15?3:1));
		}
	}

	// This flight rises south from the dais aisle. Its landing leads across the entry bridge.
	private static void stair(KingdomLot p) {
		p.box(10,9,-13,11,9,-9,AIR);
		for (int i=0;i<9;i++) {
			if (i>0) p.box(10,i,-17+i,11,i,-17+i,BEAM);
			for (int x=10;x<=11;x++) p.stair(x,1+i,-17+i,SPRUCE_STAIRS,SOUTH);
		}
		for (int z=-13;z<=-9;z++) {
			if (z!=-12) p.at(9,z,1).across(0,10,0,DARK_OAK_FENCE);
		}
		p.box(9,10,-14,11,10,-14,BEAM);
		p.put(9,11,-14,LANTERN);
		p.put(11,11,-14,LANTERN);
	}

	private static void porch(KingdomLot p) {
		p.box(-2,1,-4,2,7,-3,AIR);
		p.box(-4,9,-4,4,10,-3,STONE_BRICKS);
		p.box(-4,10,-3,4,10,-3,POLISHED_ANDESITE);
		for (int x=-2;x<=2;x++) {
			if (x%2==0) p.put(x,8,-4,IRON_BARS);
			else p.put(x,8,-4,BEAM);
		}
		p.put(0,9,-3,CHISELED_STONE_BRICKS);
		p.box(-8,9,-6,8,9,-5,SPRUCE_PLANKS);
		for (int x=-7;x<=7;x++) p.across(x,10,-6,DARK_OAK_FENCE);
		for (int s:SIDES) {
			p.put(8*s,10,-6,DARK_OAK_LOG);
			p.put(8*s,11,-6,LANTERN);
			for (int x:new int[]{3,10}) {
				p.box(x*s,1,-3,x*s,14,-3,STONE_BRICKS);
				p.put(x*s,3,-3,CHISELED_TUFF_BRICKS);
				p.put(x*s,8,-3,CHISELED_STONE_BRICKS);
				p.put(x*s,12,-3,GOLD_BLOCK);
				p.stair(x*s,15,-3,STONE_BRICK_STAIRS,NORTH);
			}
			p.box(4*s,1,-5,7*s,4,-5,BOOKSHELF);
			p.box(4*s,5,-5,7*s,5,-5,BEAM);
			p.box(4*s,6,-5,7*s,7,-5,BOOKSHELF);
			p.box(4*s,1,-6,5*s,1,-6,SPRUCE_PLANKS);
			p.put(5*s,2,-6,LANTERN);
			p.at(4*s,-6,2).workstation(0,1,0,LECTERN);
			p.box(3*s,1,-5,3*s,8,-5,DARK_OAK_LOG);
			p.corbel(3*s,8,-6,DARK_OAK_STAIRS,SOUTH);
			p.box(3*s,5,-6,3*s,7,-6,SUN);
			p.box(6*s,6,-27,6*s,7,-27,SUN);
			p.box(6*s,2,-4,7*s,7,-4,COBBLESTONE);
			p.box(6*s,5,-4,7*s,6,-4,GOLD);
			p.box(5*s,4,-3,8*s,4,-3,STONE_BRICK_SLAB);
			p.put(5*s,4,-3,CHISELED_STONE_BRICKS);
			p.put(5*s,5,-3,LANTERN);
		}
		// Amber transom, its inner light visible under the arms of the front truss.
		for (int x=-2;x<=2;x++) {
			if (x%2!=0) p.box(x,11,-4,x,15,-4,DARK_OAK_LOG);
			else p.box(x,11,-4,x,15,-4,GOLD);
		}
	}

	private static void highSeat(KingdomLot p) {
		p.box(-7,1,-28,-5,5,-28,AIR);
		p.box(-7,6,-28,-5,6,-28,BEAM);
		p.box(-4,1,-27,4,2,-23,POLISHED_ANDESITE);
		p.box(-4,1,-22,4,1,-22,STONE_BRICKS);
		for (int x=-4;x<=4;x++) {
			p.stair(x,1,-21,STONE_BRICK_STAIRS,NORTH);
			p.stair(x,2,-22,POLISHED_ANDESITE_STAIRS,NORTH);
			if (Math.abs(x)<=1) p.put(x,3,-23,CARPET.yellow());
		}
		p.box(-1,3,-26,1,4,-26,STONE_BRICKS);
		p.stair(0,3,-25,POLISHED_ANDESITE_STAIRS,NORTH);
		p.put(0,5,-26,CHISELED_STONE_BRICKS);
		for (int s:SIDES) {
			p.put(s,3,-25,STONE_BRICKS);
			p.put(s,4,-25,STONE_BRICK_SLAB);
			p.stair(s,5,-26,STONE_BRICK_STAIRS,s>0?WEST:EAST);
			p.box(3*s,3,-27,3*s,7,-27,STONE_BRICKS);
			p.put(3*s,7,-27,CHISELED_STONE_BRICKS);
			p.put(3*s,8,-27,LANTERN);
			p.workstation(3*s,6,-26,WALL_BANNER.yellow());
			p.put(4*s,3,-23,TUFF_BRICK_WALL);
			p.put(4*s,4,-23,TORCH);
		}
		for (int m:new int[]{-4,0,4}) {
			int top=m==0?20:17;
			for (int i=-1;i<=1;i++) {
				int x=m+i,cap=top-Math.abs(i);
				p.put(x,7,-28,GOLD_BLOCK);
				p.box(x,8,-28,x,cap,-28,GOLD);
				if (i==0) {
					p.put(x,8,-28,OCHRE_FROGLIGHT);
					p.put(x,cap-1,-28,OCHRE_FROGLIGHT);
					p.put(x,cap,-28,GOLD_BLOCK);
				} else p.corbel(x,cap,-27,STONE_BRICK_STAIRS,i<0?WEST:EAST);
				p.put(x,12,-28,STAINED_GLASS.orange());
			}
		}
		for (int x:new int[]{-6,-2,2,6}) {
			p.box(x,8,-27,x,16,-27,POLISHED_ANDESITE);
			p.put(x,12,-27,CHISELED_STONE_BRICKS);
		}
	}

	// Project the eaves beyond the side buttresses. The darker boarding is continuous
	// below the slate so the timberwork reads from inside, even in the steep gables.
	private static void roof(KingdomLot p) {
		for (int x=-14;x<=14;x++) {
			int a=Math.abs(x),top=a<=10 ? 27-a : 17-(a-10)/2;
			for (int z=-28;z<=-3;z++) {
				boolean edge=z==-28 || z==-3;
				boolean brace=z==-4 || z==-7 || z==-12 || z==-17 || z==-22 || z==-27;
				if ((z==-4 || z==-28) && top>=17)
					p.box(x,16,z,x,top-1,z,a<3?ANDESITE:STONE_BRICKS);
				p.put(x,top-1,z,edge || brace ? BEAM : DARK_OAK_PLANKS);
				if (x==0) {
					p.put(0,top,z,edge ? CHISELED_STONE_BRICKS : DEEPSLATE_BRICKS);
					p.put(0,top+1,z,edge ? STONE_BRICK_SLAB : DEEPSLATE_BRICK_SLAB);
				} else {
					Block tile=edge?STONE_BRICK_STAIRS:a>=10?DEEPSLATE_BRICK_STAIRS:DEEPSLATE_TILE_STAIRS;
					if (a==11 || a==13) p.put(x,top,z,edge?STONE_BRICKS:DEEPSLATE_BRICKS);
					else p.stair(x,top,z,tile,x<0?EAST:WEST);
					if (edge && z==-3 && a<11) p.corbel(x,top-2,z,DARK_OAK_STAIRS,x<0?EAST:WEST);
				}
			}
		}
		for (int z:TRUSSES) {
			if (z==-27) continue;
			p.box(-12,15,z,12,15,z,BEAM);
			p.box(-5,20,z,5,20,z,SPRUCE_PLANKS);
			p.box(0,20,z,0,25,z,DARK_OAK_LOG);
			for (int s:SIDES) {
				p.box(9*s,10,z,9*s,16,z,DARK_OAK_LOG);
				p.box(5*s,15,z,5*s,21,z,BEAM);
				for (int i=1;i<=3;i++) {
					p.put((9-i)*s,11+i,z,BEAM);
					p.corbel((9-i)*s,10+i,z,DARK_OAK_STAIRS,s<0?WEST:EAST);
					p.put((5+i)*s,15+i,z,SPRUCE_PLANKS);
					p.put((5-i)*s,15+i,z,BEAM);
				}
			}
		}
		for (int s:SIDES) {
			for (int z:new int[]{-10,-20}) dormer(p.at(0,z,s>0?3:1));
			p.box(5*s,16,-3,5*s,20,-3,DARK_OAK_LOG);
			p.box(2*s,17,-4,2*s,21,-4,BEAM);
			p.box(3*s,17,-4,3*s,19,-4,SUN);
		}
		p.box(-7,16,-3,7,16,-3,BEAM);
		p.box(0,18,-4,0,22,-4,GOLD);
		p.box(-1,19,-4,1,21,-4,GOLD);
		p.put(0,20,-4,OCHRE_FROGLIGHT);
		for (int z:new int[]{-10,-19}) {
			p.box(0,11,z,0,25,z,IRON_CHAIN);
			p.box(-2,10,z,2,10,z,BEAM);
			p.box(0,10,z-1,0,10,z+1,BEAM);
			p.put(0,10,z,GOLD_BLOCK);
			for (int s:SIDES) {
				p.hanging(2*s,9,z);
				p.hanging(0,9,z+s);
			}
		}
	}

	private static void dormer(KingdomLot p) {
		for (int x=-2;x<=2;x++) {
			int cap=22-Math.abs(x);
			for (int z=5;z<=10;z++) {
				if (27-z>cap) continue;
				if (Math.abs(x)<=1 && z<=9)
					p.box(x,17,z,x,cap-1,z,x==0?AIR:BEAM);
				p.put(x,cap-1,z,DARK_OAK_PLANKS);
				if (x==0) p.put(0,cap,z,DEEPSLATE_BRICKS);
				else p.stair(x,cap,z,z==10?STONE_BRICK_STAIRS:DEEPSLATE_TILE_STAIRS,x<0?EAST:WEST);
			}
		}
		p.box(0,17,9,0,18,9,STONE_BRICKS);
		p.box(0,19,9,0,20,9,GOLD);
		p.put(0,18,10,STONE_BRICK_SLAB);
	}
}
