package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.BARREL;
import static net.minecraft.world.level.block.Blocks.BOOKSHELF;
import static net.minecraft.world.level.block.Blocks.BRICKS;
import static net.minecraft.world.level.block.Blocks.CALCITE;
import static net.minecraft.world.level.block.Blocks.CARPET;
import static net.minecraft.world.level.block.Blocks.CHISELED_STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.CRAFTING_TABLE;
import static net.minecraft.world.level.block.Blocks.CUT_COPPER;
import static net.minecraft.world.level.block.Blocks.CUT_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_SLAB;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_STAIRS;
import static net.minecraft.world.level.block.Blocks.DECORATED_POT;
import static net.minecraft.world.level.block.Blocks.FLOWER_POT;
import static net.minecraft.world.level.block.Blocks.GLASS;
import static net.minecraft.world.level.block.Blocks.GLASS_PANE;
import static net.minecraft.world.level.block.Blocks.IRON_CHAIN;
import static net.minecraft.world.level.block.Blocks.JUNGLE_PLANKS;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.LIGHTNING_ROD;
import static net.minecraft.world.level.block.Blocks.LOOM;
import static net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.POTTED_FERN;
import static net.minecraft.world.level.block.Blocks.POTTED_ORANGE_TULIP;
import static net.minecraft.world.level.block.Blocks.POTTED_POPPY;
import static net.minecraft.world.level.block.Blocks.SMOOTH_QUARTZ;
import static net.minecraft.world.level.block.Blocks.SMOOTH_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.SMOOTH_STONE;
import static net.minecraft.world.level.block.Blocks.SPRUCE_DOOR;
import static net.minecraft.world.level.block.Blocks.SPRUCE_FENCE;
import static net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_SLAB;
import static net.minecraft.world.level.block.Blocks.SPRUCE_STAIRS;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.STONECUTTER;
import static net.minecraft.world.level.block.Blocks.STRIPPED_ACACIA_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_SPRUCE_WOOD;
import static net.minecraft.world.level.block.Blocks.WOOL;

/** The boatwright's inland studio. The high roof leaves the gallery clear of supporting posts. */
final class WickHouse {
	private static final int[] SIDES={-1,1};
	private static final Block BEAM=STRIPPED_SPRUCE_WOOD, PALE=WOOL.white(), TRIM=DARK_OAK_PLANKS;
	private static final Block AMBER=STAINED_GLASS.orange(), GLOW=OCHRE_FROGLIGHT;

	private WickHouse() {}

	static void paint(KingdomCanvas city) {
		if (!city.near(-41,-331,-17,-310)) return;
		var c=new KingdomCanvas(0,city.minX+29,city.minZ+320,(x,y,z,state)->city.state(x-29,y+10,z-320,state));
		for (int x=-11;x<=11;x++) for (int z=-9;z<=9;z++) {
			int a=Math.abs(x), b=Math.abs(z);
			if (a>10 || b>8 || a+b>16) continue;
			boolean wall=a==10 || b==8 || a+b>=15;
			c.put(x,0,z,wall ? SMOOTH_SANDSTONE : a==9 || b==7 || a+b==14 ? STRIPPED_ACACIA_WOOD : JUNGLE_PLANKS);
			if (wall) {
				c.put(x,1,z,a+b>=14 ? CALCITE : SMOOTH_SANDSTONE);
				c.box(x,2,z,x,7,z,PALE);
				c.put(x,8,z,BEAM);
			} else {
				c.box(x,1,z,x,8,z,AIR);
				c.put(x,8,z,(x==-5 || x==2 || z==-5 || z==5) ? TRIM : AIR);
			}
			c.put(x,9,z,DARK_OAK_PLANKS);
		}
		doorway(c);
		glasshouse(c);
		for (int s : SIDES) {
			// Recessed, warm panels beside the entrance. Full-height plaster at the corners.
			for (int x : new int[]{4*s,6*s}) {
				c.box(x,2,8,x,5,8,STAINED_GLASS.white());
				c.put(x,6,8,AMBER);
				c.put(x,1,9,SPRUCE_PLANKS);
				c.put(x,6,9,SPRUCE_SLAB);
				c.put(x,2,9,x*s==4 ? POTTED_ORANGE_TULIP : POTTED_FERN);
			}
			for (int z : new int[]{-4,4}) {
				c.box(10*s,3,z,10*s,6,z,STAINED_GLASS.white());
				c.box(11*s,2,z-1,11*s,2,z+1,SPRUCE_SLAB);
				c.put(10*s,7,z,AMBER);
				c.put(10*s,2,z,CUT_SANDSTONE);
				c.put(11*s,2,z,SPRUCE_PLANKS);
				c.put(11*s,3,z,z>0 ? POTTED_FERN : POTTED_POPPY);
				c.box(11*s,6,z-1,11*s,6,z+1,SPRUCE_SLAB);
			}
			// Paired knee braces support the eaves beside the broad plaster panel.
			for (int z : new int[]{-6,-2,2,6}) {
				c.box(11*s,7,z,11*s,8,z,BEAM);
				new KingdomLot(c,0,0,0).corbel(11*s,6,z,SPRUCE_STAIRS,s<0?Direction.EAST:Direction.WEST);
			}
			// The two returns are also the jambs of a high arch into the dining room.
			c.box(2,1,5*s,2,7,7*s,PALE);
			c.box(2,5,4*s,2,7,4*s,PALE);
			c.box(2,6,3*s,2,7,3*s,PALE);
			c.box(2,7,0,2,7,2*s,PALE);
			c.put(2,1,5*s,GLOW);
			c.put(2,0,4*s,WOOL.orange());
		}
		roof(c);
		WickInterior.paint(c);
		loft(c);
	}

	private static void glasshouse(KingdomCanvas c) {
		// The shipwright winters her cuttings against the warm back of the hearth.
		var room=new KingdomLot(c,0,0,0);
		for (int x=-6;x<=5;x++) {
			boolean post=x==-6 || x==-1 || x==5;
			c.box(x,0,-11,x,0,-9,SMOOTH_SANDSTONE);
			c.box(x,1,-11,x,1,-11,post ? BRICKS : CUT_SANDSTONE);
			if(post) c.box(x,2,-11,x,3,-11,BEAM);
			else {
				room.across(x,2,-11,GLASS_PANE);
				room.across(x,3,-11,GLASS_PANE);
			}
			c.put(x,4,-11,post ? BEAM : SPRUCE_SLAB);
			c.put(x,4,-10,post ? TRIM : GLASS);
			c.put(x,5,-9,post ? BEAM : GLASS);
			c.put(x,5,-10,post ? SPRUCE_SLAB : AIR);
			c.put(x,6,-9,post ? SPRUCE_SLAB : AIR);
			c.put(x,1,-9,SPRUCE_PLANKS);
		}
		for (int x : new int[]{-6,5}) {
			c.box(x,1,-10,x,3,-9,GLASS);
			c.put(x,4,-9,BEAM);
		}
		c.box(-5,2,-8,-3,3,-8,GLASS);
		c.put(-5,2,-9,POTTED_FERN);
		c.put(-4,2,-9,POTTED_ORANGE_TULIP);
		c.put(-2,2,-9,LANTERN);
		c.put(0,2,-9,FLOWER_POT);
		c.put(1,2,-9,POTTED_FERN);
		c.put(2,1,-9,BARREL);
		c.put(3,2,-9,POTTED_POPPY);
		c.box(2,1,-11,2,3,-11,AIR);
		for(int x : new int[]{1,3}) c.box(x,1,-11,x,3,-11,BEAM);
		c.put(2,4,-11,TRIM);
		room.hanging(2,3,-11);
	}

	private static void doorway(KingdomCanvas c) {
		// Small entrance below the much taller amber light.
		c.box(-1,1,8,1,4,9,SPRUCE_PLANKS);
		c.box(0,1,8,0,3,9,AIR);
		c.put(0,0,9,SMOOTH_STONE);
		for(int s : SIDES) {
			c.box(2*s,1,8,2*s,5,8,BEAM);
			c.put(s,1,9,STRIPPED_DARK_OAK_WOOD);
			c.stair(2*s,4,9,SPRUCE_STAIRS,s<0 ? Direction.EAST : Direction.WEST);
			c.stair(s,5,9,SPRUCE_STAIRS,s<0 ? Direction.EAST : Direction.WEST);
		}
		c.put(0,5,9,SPRUCE_PLANKS);
		c.put(0,6,9,SPRUCE_SLAB);
		c.put(0,3,9,GLOW);
		var door=SPRUCE_DOOR.defaultBlockState().setValue(DoorBlock.FACING,Direction.NORTH);
		c.state(0,1,9,door);
		c.state(0,2,9,door.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER));
	}

	/** The lifted ends of the roof follow a pair of sheer lines, like the ribs of a boat. */
	private static void roof(KingdomCanvas c) {
		int[] profile={17,17,17,18,18,19,19,20,20,19,18,17,16,15,14,14,14,13,12,12,11,10,10,11,12};
		for (int x=-12;x<=12;x++) {
			int a=Math.abs(x), top=profile[x+12];
			for (int z=-10;z<=10;z++) {
				int b=Math.abs(z);
				if (a+b>19) continue;
				boolean verge=b==10 || a==12 || a+b==19;
				int y=top+(b==10 ? 1 : 0);
				if (a<=10 && b<=8 && a+b<=16) {
					boolean outer=a==10 || b==8 || a+b>=15;
					if (outer) c.box(x,10,z,x,top-1,z,PALE);
					c.put(x,top-1,z,x%4==0 || b==6 ? TRIM : SPRUCE_PLANKS);
				}
				c.put(x,y,z,verge ? TRIM : x==-6 || x==6 ? BEAM : SPRUCE_PLANKS);
				if (verge) c.put(x,y-1,z,TRIM);
				int left=x==-12 ? y : profile[x+11],right=x==12 ? y : profile[x+13];
				if (top<left || top<right)
					c.stair(x,y+1,z,verge ? DARK_OAK_STAIRS : SPRUCE_STAIRS,top<left ? Direction.WEST : Direction.EAST);
				else if (top!=left || top!=right) c.put(x,y+1,z,verge ? DARK_OAK_SLAB : SPRUCE_SLAB);
			}
		}
		// Glazed transom spans the floors. Warm glass at the edges and a clear vertical light.
		for (int s : SIDES) {
			for (int u=-4;u<=4;u++) {
				int b=Math.abs(u);
				c.put(u,6+b,9*s,CALCITE);
				c.put(u,14-b,9*s,SMOOTH_QUARTZ);
				if (b>=3) continue;
				for (int y=7+b;y<=13-b;y++)
					c.put(u,y,8*s,b==2 || y==7+b || y==13-b ? AMBER : STAINED_GLASS.yellow());
			}
			// A pair of low gable returns carries each projecting tip.
			for (int x : new int[]{-7,6}) {
				int y=profile[x+12];
				c.box(x,y-4,8*s,x,y-1,8*s,BEAM);
				c.box(x,y-2,9*s,x,y,9*s,TRIM);
				c.put(x,y-3,9*s,SPRUCE_SLAB);
				c.put(x,y-4,9*s,IRON_CHAIN);
				c.state(x,y-5,9*s,LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING,true));
			}
		}
		// A carpenter's lantern above the drawing floor, with a shallow square cap.
		for (int x=-7;x<=-3;x++) for (int z=-2;z<=2;z++) {
			boolean corner=Math.abs(x+5)==2 && Math.abs(z)==2;
			if (corner) c.box(x,19,z,x,23,z,BEAM);
			else {
				c.put(x,20,z,SMOOTH_SANDSTONE);
				c.put(x,21,z,AMBER);
				c.put(x,22,z,STAINED_GLASS.yellow());
				c.put(x,23,z,BEAM);
			}
		}
		c.box(-6,21,-1,-4,22,1,GLOW);
		// Daylight through the cupola reaches the inside as well.
		c.box(-6,18,-1,-4,20,1,STAINED_GLASS.yellow());
		c.box(-8,24,-3,-2,24,3,TRIM);
		c.box(-7,25,-2,-3,25,2,SPRUCE_SLAB);
		c.box(-6,25,-1,-4,25,1,SPRUCE_PLANKS);
		c.put(-5,26,0,CUT_COPPER.waxed().exposed());
		c.put(-5,27,0,LIGHTNING_ROD.waxed().unaffected());
		c.box(5,8,-7,5,17,-7,BRICKS);
		c.put(5,18,-7,CHISELED_STONE_BRICKS);
		c.put(5,19,-7,DECORATED_POT);
	}

	private static void loft(KingdomCanvas c) {
		// Leave a full landing on each end. The highest tread replaces the last floor block.
		for (int x=-7;x<=-6;x++) for (int i=0;i<9;i++) {
			int z=3-i;
			if (i>0) c.box(x,1,z,x,i,z,SPRUCE_PLANKS);
			c.box(x,i+1,z,x,11,z,AIR);
			c.stair(x,i+1,z,SPRUCE_STAIRS,Direction.NORTH);
			if (i<5) c.put(x,9,z,TRIM);
		}
		var rail=SPRUCE_FENCE.defaultBlockState();
		for (int x : new int[]{-8,-5}) for (int z=-4;z<=-1;z++)
			c.state(x,10,z,rail.setValue(BlockStateProperties.NORTH,z>-4).setValue(BlockStateProperties.SOUTH,z<-1)
					.setValue(x==-8 ? BlockStateProperties.EAST : BlockStateProperties.WEST,z==-1));
		var lot=new KingdomLot(c,0,0,0);
		for(int x=-7;x<=-6;x++) lot.across(x,10,-1,SPRUCE_FENCE);
		// A shipwright's patterns and a model hull on trestles.
		for (int x=-2;x<=2;x++) {
			if (Math.abs(x)==2) c.put(x,10,-1,SPRUCE_FENCE);
			c.put(x,11,-1,STRIPPED_OAK_WOOD);
			if (Math.abs(x)==2) c.stair(x,12,-1,SPRUCE_STAIRS,x<0 ? Direction.WEST : Direction.EAST);
		}
		lot.across(0,12,-1,SPRUCE_FENCE);
		lot.across(0,13,-1,SPRUCE_FENCE);
		c.state(0,14,-1,rail.setValue(BlockStateProperties.WEST,true));
		c.put(0,15,-1,SPRUCE_FENCE);
		c.put(-1,12,-1,SPRUCE_SLAB);
		c.put(1,12,-1,SPRUCE_SLAB);
		// Offcuts and a pair of copper nails on the work mat.
		c.box(-3,9,-2,3,9,0,STRIPPED_DARK_OAK_WOOD);
		c.box(-2,9,-1,2,9,-1,STRIPPED_SPRUCE_WOOD);
		c.put(-2,10,0,CARPET.orange());
		c.put(-1,10,0,CARPET.brown());
		c.put(-3,10,0,STONECUTTER);
		c.put(-1,13,-1,PALE);
		c.put(-1,14,-1,WOOL.orange());
		c.put(1,13,-1,PALE);
		c.box(-7,10,5,-3,10,5,BEAM);
		c.put(-6,11,5,BOOKSHELF);
		c.put(-3,11,5,LANTERN);
		c.stair(-5,10,3,SPRUCE_STAIRS,Direction.NORTH);
		c.put(3,10,-6,LOOM);
		c.put(4,10,-6,BARREL);
		c.put(4,11,-6,LANTERN);
		c.put(-8,10,-6,LANTERN);
		c.box(3,10,4,4,10,5,CARPET.orange());
		c.box(5,10,-4,5,10,4,SPRUCE_PLANKS);
		c.box(5,11,-4,5,12,4,BEAM);
		for (int z : new int[]{-3,0,3}) {
			lot.at(5,z,1).workstation(0,10,0,BARREL);
			lot.at(5,z,1).workstation(0,11,0,BARREL);
		}
		lot.at(4,3,1).workstation(0,10,0,CRAFTING_TABLE);
		c.put(4,11,3,LANTERN);
		c.box(-3,10,-7,2,10,-7,STRIPPED_OAK_WOOD);
		c.box(-2,11,-7,1,11,-7,CARPET.cyan());
		c.put(-3,11,-7,POTTED_FERN);
		c.put(2,11,-7,LANTERN);
		c.box(-5,10,1,-5,10,2,CARPET.blue());
		c.put(-7,11,5,POTTED_POPPY);
		c.put(-4,11,5,CARPET.white());
		// Planked doors beneath the flight, visible across the table.
		for(int z=-4;z<=-1;z++) lot.at(-6,z,3).workstation(0,1,0,BARREL);
		lot.at(-6,-4,3).workstation(0,2,0,BARREL);
		lot.at(-6,-1,3).workstation(0,2,0,BARREL);
		c.box(-6,2,-3,-6,2,-2,BOOKSHELF);
	}
}
