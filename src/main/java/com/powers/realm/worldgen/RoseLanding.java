package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

import java.util.HashMap;

import static net.minecraft.world.level.block.Blocks.ALLIUM;
import static net.minecraft.world.level.block.Blocks.AZALEA_LEAVES;
import static net.minecraft.world.level.block.Blocks.AZURE_BLUET;
import static net.minecraft.world.level.block.Blocks.BIRCH_PLANKS;
import static net.minecraft.world.level.block.Blocks.BIRCH_STAIRS;
import static net.minecraft.world.level.block.Blocks.CHERRY_LEAVES;
import static net.minecraft.world.level.block.Blocks.CHERRY_LOG;
import static net.minecraft.world.level.block.Blocks.CHERRY_PLANKS;
import static net.minecraft.world.level.block.Blocks.CHERRY_STAIRS;
import static net.minecraft.world.level.block.Blocks.CHERRY_WOOD;
import static net.minecraft.world.level.block.Blocks.COARSE_DIRT;
import static net.minecraft.world.level.block.Blocks.COMPOSTER;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_SLAB;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_STAIRS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE;
import static net.minecraft.world.level.block.Blocks.DIRT;
import static net.minecraft.world.level.block.Blocks.DRIPSTONE_BLOCK;
import static net.minecraft.world.level.block.Blocks.FLOWERING_AZALEA_LEAVES;
import static net.minecraft.world.level.block.Blocks.FLOWER_POT;
import static net.minecraft.world.level.block.Blocks.GRANITE;
import static net.minecraft.world.level.block.Blocks.GRASS_BLOCK;
import static net.minecraft.world.level.block.Blocks.HANGING_ROOTS;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.MOSS_BLOCK;
import static net.minecraft.world.level.block.Blocks.PEARLESCENT_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.POTTED_FERN;
import static net.minecraft.world.level.block.Blocks.ROOTED_DIRT;
import static net.minecraft.world.level.block.Blocks.SHORT_GRASS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_LOG;
import static net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_SLAB;
import static net.minecraft.world.level.block.Blocks.STRIPPED_CHERRY_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.TUFF;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.AXIS;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.DOUBLE_BLOCK_HALF;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HALF;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HANGING;

/** The last inhabited fragment west of the school desks. Local zero is the parlour floor. */
final class RoseLanding {
	static final int X=-112, Y=80, Z=888;

	private RoseLanding() {}

	// Keep complete two-block memory cells around the house and on the walk from the board.
	static boolean clear(int x,int z) {
		return x>=-136 && x< -84 && z>=866 && z<932;
	}

	static void paint(RealmLandscape land) {
		int a=land.minX-X,b=land.minZ-Z;
		if (a>18 || a+15< -18 || b>32 || b+15< -16) return;
		var tiles=new HashMap<BlockPos,BlockState>();
		var c=new KingdomCanvas(6,a,b,(x,y,z,s)->tiles.put(new BlockPos(X+x,Y+y,Z+z),s));
		garden(c);
		kitchenYard(c);
		clockBench(new KingdomLot(c,6,11,2));
		westRail(new KingdomLot(c,-6,11,0));
		stairs(c);
		RoseHouse.paint(c);
		tiles.forEach((p,s)->{
			if (s.isAir()) return;
			int x=p.getX(), y=p.getY(), z=p.getZ();
			land.state(x,y,z,s);
			// The lowest riser touches the mirror. Leave the walkable glass intact.
			if (y>StillSea.PLANE) {
				var echo=reflect(s);
				if (echo!=null) land.state(x,2*StillSea.PLANE-1-y,z,echo);
			}
		});
	}

	private static BlockState reflect(BlockState s) {
		// Keep the silhouette under glass without unsupported plants or a second usable entrance.
		if (s.is(GRASS_BLOCK)) return DIRT.defaultBlockState();
		if (s.is(Blocks.GRINDSTONE) || s.is(Blocks.LODESTONE)) return TUFF.defaultBlockState();
		if (s.getBlock() instanceof DoorBlock) return DARK_OAK_PLANKS.defaultBlockState();
		if (s.getBlock() instanceof FlowerPotBlock || s.getBlock() instanceof CarpetBlock
				|| s.hasBlockEntity() || s.hasProperty(DOUBLE_BLOCK_HALF) || s.is(AZURE_BLUET)
				|| s.is(HANGING_ROOTS) || s.is(ALLIUM) || s.is(SHORT_GRASS)) return null;
		if (s.hasProperty(HALF)) return s.setValue(HALF,s.getValue(HALF)==Half.TOP?Half.BOTTOM:Half.TOP);
		if (s.hasProperty(SlabBlock.TYPE)) {
			var type=s.getValue(SlabBlock.TYPE);
			if (type!=SlabType.DOUBLE) return s.setValue(SlabBlock.TYPE,type==SlabType.TOP?SlabType.BOTTOM:SlabType.TOP);
		}
		if (s.hasProperty(HANGING)) return s.cycle(HANGING);
		return s;
	}

	private static void stairs(KingdomCanvas c) {
		for (int z=32;z>=15;z--) {
			boolean rest=z==24 || z==23;
			int y=z>=25?17-z:rest?-8:15-z;
			int edge=rest?4:2;
			for (int x=1-edge;x<edge;x++) {
				if (rest) c.put(x,y,z,Math.abs(x)==3?CHERRY_PLANKS:BIRCH_PLANKS);
				else c.stair(x,y,z,x==0?BIRCH_STAIRS:CHERRY_STAIRS,Direction.NORTH);
				if (y> -15) c.put(x,y-1,z,STRIPPED_DARK_OAK_WOOD);
			}
			for (int x:new int[]{-edge,edge}) {
				c.put(x,y,z,DARK_OAK_WOOD);
				if (rest || z==32 || z==15) {
					c.put(x,y+1,z,STRIPPED_CHERRY_WOOD);
					c.put(x,y+2,z,z==23?LANTERN:PEARLESCENT_FROGLIGHT);
					if (z!=23) c.put(x,y+3,z,DARK_OAK_SLAB);
				} else c.put(x,y+1,z,DARK_OAK_SLAB);
			}
		}
	}

	// Guests work facing the sea. The dial can also be read from the lower stairs.
	private static void clockBench(KingdomLot p) {
		if (!p.near(-2,-1,2,1)) return;
		p.box(-2,0,-1,2,0,0,SPRUCE_PLANKS);
		p.box(-2,1,0,2,1,0,STRIPPED_DARK_OAK_WOOD);
		p.put(0,1,0,Blocks.LODESTONE);
		p.workstation(-2,2,0,Blocks.GRINDSTONE);
		p.put(2,2,0,LANTERN);
		p.box(-2,1,-1,2,1,-1,DARK_OAK_WOOD);
		for (int s:new int[]{-1,1}) {
			p.box(s*2,2,-1,s*2,3,-1,STRIPPED_CHERRY_WOOD);
			p.put(s*2,4,-1,DARK_OAK_WOOD);
			p.corbel(s*2,4,0,DARK_OAK_STAIRS,Direction.NORTH);
		}
		p.box(-1,2,-1,1,4,-1,Blocks.QUARTZ_BLOCK);
		for (int s:new int[]{-1,1}) for (int y:new int[]{2,4})
			p.put(s,y,-1,Blocks.CUT_COPPER.waxed().exposed());
		p.put(0,4,-1,DARK_OAK_WOOD);
		p.put(1,3,-1,DARK_OAK_WOOD);
		p.put(0,3,-1,Blocks.OCHRE_FROGLIGHT);
		p.box(-2,5,-1,2,5,0,SPRUCE_SLAB);
	}

	private static void westRail(KingdomLot p) {
		for (int x=-2;x<=2;x++) {
			p.put(x,0,0,Blocks.OAK_LOG);
			if (x%2==0) p.put(x,1,0,Blocks.OAK_LOG);
			else p.across(x,1,0,Blocks.OAK_FENCE);
		}
		p.put(-2,2,0,LANTERN);
		p.put(2,2,0,SPRUCE_SLAB);
	}

	// Hand-cut banks. The long spur on the east supports the old cherry, the west has sheared off.
	private static final int[][] BANK={
			{-13,-4,2},{-12,-6,6},{-11,-8,7},{-10,-9,7},{-9,-9,10},{-8,-11,11},
			{-7,-12,11},{-6,-12,12},{-5,-12,12},{-4,-11,12},{-3,-11,11},{-2,-10,12},
			{-1,-11,13},{0,-11,12},{1,-12,12},{2,-12,13},{3,-13,14},{4,-13,14},
			{5,-13,15},{6,-12,15},{7,-12,15},{8,-11,14},{9,-11,13},{10,-9,14},
			{11,-8,13},{12,-7,10},{13,-5,6},{14,-3,4}
	};

	// A potting bench under the kitchen window, with the winter fuel stacked against the flue.
	private static void kitchenYard(KingdomCanvas c) {
		c.box(0,1,-7,0,3,-7,STRIPPED_DARK_OAK_WOOD);
		c.box(6,1,-7,6,3,-7,STRIPPED_DARK_OAK_WOOD);
		c.box(0,4,-7,6,4,-6,SPRUCE_PLANKS);
		c.box(-1,4,-8,7,4,-8,DARK_OAK_SLAB);
		c.box(1,1,-6,3,1,-6,SPRUCE_PLANKS);
		c.put(1,2,-6,POTTED_FERN);
		c.put(2,2,-6,FLOWER_POT);
		c.put(3,2,-6,LANTERN);
		for (int x=4;x<=5;x++) for (int y=1;y<=2;y++)
			c.state(x,y,-6,SPRUCE_LOG.defaultBlockState().setValue(AXIS,Direction.Axis.Z));
		c.put(7,1,-7,COMPOSTER);
		c.box(1,0,-8,6,0,-7,COARSE_DIRT);
		c.box(7,0,-8,9,0,-8,ROOTED_DIRT);
		c.box(9,0,-7,9,0,3,COARSE_DIRT);
		c.box(8,0,4,9,0,5,ROOTED_DIRT);
		c.box(7,0,6,8,0,7,COARSE_DIRT);
		c.box(6,0,7,6,0,9,ROOTED_DIRT);
		c.box(4,0,10,6,0,11,COARSE_DIRT);
		for (int x:new int[]{-7,-4}) {
			c.box(x-1,1,-10,x+1,1,-7,SPRUCE_SLAB);
			c.box(x,1,-9,x,1,-8,GRASS_BLOCK);
			c.put(x,2,-9,x==-7?ALLIUM:AZURE_BLUET);
			c.put(x,2,-8,x==-7?AZURE_BLUET:ALLIUM);
		}
		c.box(-10,1,-7,-10,3,-7,DARK_OAK_WOOD);
		c.box(-10,1,-3,-10,2,-3,DARK_OAK_WOOD);
		c.box(-10,3,-6,-10,3,-3,SPRUCE_SLAB);
		c.box(-11,1,-6,-11,2,-4,AZALEA_LEAVES);
		c.box(-11,3,-6,-11,3,-5,FLOWERING_AZALEA_LEAVES);
		c.box(-12,1,-5,-12,1,-3,MOSS_BLOCK);
		c.put(-12,2,-4,AZURE_BLUET);
		// Eroded shelves and hanging roots break the silhouette against the mirror.
		for (int[] tip:new int[][]{{-12,4,3},{-10,8,1},{-6,11,2},{-5,13,4},
				{3,14,2},{7,13,2},{11,11,4},{14,6,2},{13,2,3},{10,-7,2},{5,-11,2}}) {
			int x=tip[0],z=tip[1],d=tip[2];
			c.box(x,-d,z,x,-1,z,MOSS_BLOCK);
			c.put(x,0,z,FLOWERING_AZALEA_LEAVES);
			c.put(x,-d-1,z,ROOTED_DIRT);
			c.put(x,-d-2,z,HANGING_ROOTS);
		}
		c.box(11,1,-3,12,1,2,MOSS_BLOCK);
		c.box(12,2,-1,12,2,1,AZALEA_LEAVES);
		c.put(11,2,-3,ALLIUM);
		c.put(11,2,-1,SHORT_GRASS);
		c.box(-11,1,1,-10,1,4,MOSS_BLOCK);
		c.box(-11,2,2,-11,2,3,FLOWERING_AZALEA_LEAVES);
		c.put(-10,2,4,ALLIUM);
	}

	private static void garden(KingdomCanvas c) {
		for (var row:BANK) {
			int z=row[0];
			for (int x=row[1];x<=row[2];x++) {
				int lip=Math.min(x-row[1],row[2]-x);
				int depth=2+Math.min(3,lip)+Math.max(0,5-(Math.abs(x+4)+Math.abs(z-1))/2)
						+Math.max(0,4-(Math.abs(x-8)+Math.abs(z-5))/2);
				for (int y=1;y<=depth;y++) {
					c.put(x,-y,z,y==1?DIRT:y<4?GRANITE:y<6?TUFF:y==depth && (lip+z)%3==0?DRIPSTONE_BLOCK:DEEPSLATE);
				}
				c.put(x,0,z,z>=6 && Math.abs(x)<=1 ? (z==10 || z==14?CHERRY_PLANKS:BIRCH_PLANKS):GRASS_BLOCK);
			}
		}
		for (int x:new int[]{-3,3}) {
			c.box(x,1,12,x,1,14,FLOWERING_AZALEA_LEAVES);
			c.box(x,1,8,x,1,9,AZALEA_LEAVES);
			c.put(x,1,10,ALLIUM);
			c.put(x,1,11,AZURE_BLUET);
		}
		c.box(-9,1,8,-6,1,8,AZALEA_LEAVES);
		c.box(-10,1,6,-10,1,8,FLOWERING_AZALEA_LEAVES);
		c.stair(-8,1,9,DARK_OAK_STAIRS,Direction.NORTH);
		c.stair(-7,1,9,DARK_OAK_STAIRS,Direction.NORTH);
		c.put(-6,1,9,CHERRY_PLANKS);
		c.put(-6,2,9,LANTERN);
		c.box(11,1,6,11,4,6,CHERRY_LOG);
		c.box(12,4,6,12,7,6,CHERRY_WOOD);
		c.box(9,4,6,10,4,6,CHERRY_WOOD);
		c.box(9,5,6,9,6,8,CHERRY_WOOD);
		c.box(12,6,3,12,6,5,CHERRY_WOOD);
		for (int[] crown:new int[][]{{9,7,9,3},{13,8,6,4},{12,7,3,3},{11,9,6,3}}) {
			int r=crown[3];
			for (int x=-r;x<=r;x++) for (int z=-r;z<=r;z++) {
				int d=x*x+z*z;
				if (d>r*r+1) continue;
				c.box(crown[0]+x,crown[1]-(d>=r*r?1:0),crown[2]+z,
						crown[0]+x,crown[1]+(d<r*r-2?1:0),crown[2]+z,CHERRY_LEAVES);
			}
		}
		c.put(8,1,8,SHORT_GRASS);
		c.put(10,1,9,ALLIUM);
		c.put(11,1,8,AZURE_BLUET);
	}
}
