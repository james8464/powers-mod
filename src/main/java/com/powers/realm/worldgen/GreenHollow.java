package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.SlabType;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** The trader built around a spring. The old west parlour projects past the newer shop front. */
public final class GreenHollow {
	public static final BlockPos TRADE=GoneRoad.TRADE;
	private static final Block POST=Blocks.SPRUCE_LOG, BEAM=Blocks.STRIPPED_SPRUCE_WOOD, BOARD=Blocks.OAK_PLANKS;
	private static final Block LIME=Blocks.STAINED_GLASS_PANE.lime(), PLASTER=Blocks.DYED_TERRACOTTA.white();
	private static final Block TOE=Blocks.TUFF_BRICKS, STONE=Blocks.STONE_BRICKS, MOSS=Blocks.MOSSY_STONE_BRICKS;
	private static final Block TILE=Blocks.DARK_PRISMARINE_STAIRS, FLASH=Blocks.DARK_PRISMARINE;
	private static final Block KNEE=Blocks.SPRUCE_STAIRS, CAP=Blocks.DARK_OAK_SLAB, BRACE=Blocks.DARK_OAK_STAIRS;
	private static final Block LEAF=Blocks.AZALEA_LEAVES, BLOOM=Blocks.FLOWERING_AZALEA_LEAVES;
	private static final int[] SIDES={-1,1};
	private static final int[] HIGH={105,104,102,101,99,98,97,96,96,96};
	private static final int[] LOW={103,102,100,98,97,96};

	private GreenHollow() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-20,-32,20,10)) return;
		var p=new KingdomLot(c,0,0,0);
		garden(p);
		if (p.near(-11,-16,9,5)) {
			house(p);
			loft(p.at(4,-1,0));
			porch(p);
			parlour(p);
			trade(p);
		}
	}

	private static void house(KingdomLot p) {
		p.box(-8,88,-14,7,89,0,TOE);
		p.box(-7,89,-13,6,89,-1,BOARD);
		for (int z:new int[]{0,-14}) {
			p.box(-8,90,z,7,95,z,Blocks.STRIPPED_OAK_WOOD);
			for (int x:new int[]{-8,-2,2,7}) p.box(x,90,z,x,95,z,POST);
			p.box(-8,95,z,7,95,z,BEAM);
			for (int x:new int[]{-5,4}) if (z!=0 || x>0) window(p.at(x,z,z==0?0:2),1,4);
		}
		for (int side:SIDES) {
			var end=p.at(side<0?-8:7,-7,side<0?1:3);
			end.box(-6,90,0,6,95,0,BOARD);
			for (int x:new int[]{-6,-2,2,6}) {
				end.box(x,90,0,x,96,0,POST);
				end.box(x,89,1,x,90,1,TOE);
				end.box(x,91,1,x,94,1,BEAM);
				end.corbel(x,95,1,BRACE,NORTH);
			}
			for (int x:new int[]{-4,4}) window(end.at(x,0,0),1,3);
			gable(end,7,HIGH);
			if (side>0) window(end,1,4);
		}
		for (int x:new int[]{-6,-1,5}) {
			p.box(x,95,-13,x,95,-1,BEAM);
			for (int i=0;i<=5;i++) {
				p.put(x,96+i,-13+i,BEAM);
				p.put(x,96+i,-1-i,BEAM);
			}
			p.box(x,96,-7,x,103,-7,POST);
		}
		roof(p.at(0,-7,1),-9,10,HIGH);
		// Only the exposed tiles of the cross gable extend to the valley.
		p.box(-7,88,0,-1,89,2,TOE);
		p.box(-6,89,0,-2,89,1,BOARD);
		p.box(-6,90,0,-2,94,0,Blocks.AIR);
		for (int x:new int[]{-7,-1}) p.box(x,90,0,x,95,2,POST);
		p.box(-6,90,2,-2,95,2,BOARD);
		var face=p.at(-4,2,0);
		window(face,2,4);
		gable(face,3,LOW);
		for (int u=-5;u<=5;u++) {
			int z=2;
			while (z>-5 && HIGH[6+z]<LOW[Math.abs(u)]) z--;
			roofColumn(face,u,z-2,2,LOW);
		}
	}

	// The drying loft vents over the herb beds. Its little ridge dies into the main slope.
	private static void loft(KingdomLot p) {
		p.box(-1,97,-2,1,100,0,PLASTER);
		p.box(-1,97,0,1,97,0,BEAM);
		for (int side:SIDES) {
			p.box(side,98,0,side,100,0,POST);
			p.corbel(side,97,1,BRACE,NORTH);
			p.shutter(side,98,1,Blocks.SPRUCE_TRAPDOOR);
			for(int z=-2;z<=1;z++) {
				p.stair(2*side,100,z,TILE,side<0?EAST:WEST);
				p.stair(side,101,z,TILE,side<0?EAST:WEST);
			}
		}
		p.box(0,98,0,0,99,0,LIME);
		p.put(0,98,-1,Blocks.SHROOMLIGHT);
		p.put(0,97,1,Blocks.SPRUCE_SLAB);
		p.box(0,101,-2,0,101,1,BEAM);
		p.box(0,102,-3,0,102,1,Blocks.DARK_PRISMARINE_SLAB);
		p.put(0,100,1,Blocks.CHISELED_COPPER.waxed().oxidized());
	}

	private static void window(KingdomLot p,int width,int height) {
		for (int x=-width;x<=width;x++) for (int y=91;y<91+height;y++)
			p.across(x,y,0,x==0 && width>1?Blocks.STAINED_GLASS_PANE.green():LIME);
		p.box(-width,90,1,width,90,1,BEAM);
		for (int x:new int[]{-width,width}) {
			p.put(x,91,1,x<0?Blocks.POTTED_FERN:Blocks.POTTED_AZURE_BLUET);
			p.corbel(x,89,1,KNEE,NORTH);
		}
	}

	private static void gable(KingdomLot p,int width,int[] height) {
		p.box(-width,95,0,width,95,1,BEAM);
		for (int u=-width;u<=width;u++) {
			int a=Math.abs(u),top=height[a]-1;
			if (top<96) continue;
			p.box(u,96,0,u,top,0,a==0 || a==3?POST:PLASTER);
			if (a==1) for (int y=96;y<=top-2;y++) p.across(u,y,0,LIME);
			if (a==2) p.put(u,97,1,BEAM);
			p.put(u,top,1,BEAM);
		}
		p.put(0,98,1,Blocks.CHISELED_COPPER.waxed().oxidized());
		p.hanging(0,97,1);
	}

	private static void roof(KingdomLot p,int start,int end,int[] heights) {
		for (int x=1-heights.length;x<heights.length;x++) roofColumn(p,x,start,end,heights);
	}

	private static void roofColumn(KingdomLot p,int x,int start,int end,int[] heights) {
		if (!p.near(x,start,x,end)) return;
		int a=Math.abs(x),y=heights[a];
		for (int z=start;z<=end;z++) {
			boolean hem=z==end || z==start;
			p.put(x,y-1,z,hem?Blocks.DARK_OAK_WOOD:BEAM);
			if (a==0) {
				p.put(x,y,z,FLASH);
				p.put(x,y+1,z,hem?Blocks.CHISELED_COPPER.waxed().oxidized():Blocks.DARK_PRISMARINE_SLAB);
			} else {
				if (heights[a-1]-y==2) p.put(x,y,z,FLASH);
				p.stair(x,Math.max(y,heights[a-1]-1),z,TILE,x<0?EAST:WEST);
			}
		}
	}

	private static void porch(KingdomLot p) {
		p.box(-1,88,1,2,89,4,STONE);
		p.box(0,89,1,1,89,4,BOARD);
		for (int x=0;x<=1;x++) p.stair(x,89,5,Blocks.STONE_BRICK_STAIRS,NORTH);
		for (int x:new int[]{-1,2}) {
			p.put(x,89,5,MOSS);
			p.put(x,90,5,Blocks.STONE_BRICK_WALL);
			p.put(x,91,5,Blocks.LANTERN);
			p.box(x,90,4,x,94,4,POST);
			p.put(x,90,4,TOE);
			p.corbel(x,93,3,BRACE,SOUTH);
		}
		p.box(-1,94,4,2,94,4,BEAM);
		for (int x=0;x<=3;x++) {
			p.box(x,95,1,x,95,4,FLASH);
			p.stair(x,94,5,TILE,NORTH);
		}
		p.hanging(2,93,5);
		p.box(1,90,0,1,94,0,POST);
		p.box(0,92,0,0,93,0,Blocks.STAINED_GLASS.lime());
		p.put(0,94,0,BEAM);
		var door=Blocks.SPRUCE_DOOR.defaultBlockState().setValue(DoorBlock.FACING,SOUTH);
		p.state(0,90,0,door);
		p.state(0,91,0,door.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER));
		for (int y=91;y<=94;y++) {
			p.vine(7,y,1);
			if (y>=93) p.vine(6,y,1);
			p.vine(-7,y,3);
		}
		p.put(-7,95,3,BEAM);
		p.put(7,95,1,BEAM);
		p.put(6,95,1,BEAM);
	}

	private static void parlour(KingdomLot p) {
		var fireplace=p.at(-8,-7,1);
		fireplace.box(-1,89,0,1,105,2,STONE);
		for (int y:new int[]{89,94,99,104,106}) fireplace.box(-1,y,0,1,y,2,TOE);
		fireplace.put(0,106,1,Blocks.CAMPFIRE);
		fireplace.put(0,107,1,Blocks.COPPER_GRATE.waxed().oxidized());
		fireplace.box(-2,89,-2,2,89,0,TOE);
		fireplace.box(-1,90,-1,1,93,0,STONE);
		fireplace.put(0,90,-1,Blocks.CAMPFIRE);
		fireplace.put(0,91,-1,Blocks.AIR);
		fireplace.box(-1,92,-1,1,92,-1,Blocks.POLISHED_TUFF);
		fireplace.put(0,93,-1,Blocks.POTTED_BLUE_ORCHID);
		for (int side:SIDES) fireplace.put(side,93,-1,Blocks.LANTERN);
		p.stair(-3,90,-7,Blocks.BIRCH_STAIRS,EAST);
		for (int z:new int[]{-8,-6}) p.at(-3,z,z==-8?0:2).shutter(0,90,0,Blocks.BIRCH_TRAPDOOR);
		p.box(-6,90,-8,-4,90,-6,Blocks.CARPET.green());
		p.put(-5,90,-7,Blocks.CARPET.lime());
		p.box(-7,90,-2,-7,94,-1,Blocks.BOOKSHELF);
		p.box(-6,90,1,-2,90,1,Blocks.BIRCH_SLAB);
		p.put(-2,90,1,BEAM);
		p.put(-2,91,1,Blocks.LANTERN);
		p.put(-6,90,1,BEAM);
		p.put(-6,91,1,Blocks.POTTED_LILY_OF_THE_VALLEY);
		p.box(-6,90,-1,-3,90,0,Blocks.CARPET.green());
		p.put(-5,90,-2,Blocks.SPRUCE_FENCE);
		p.state(-5,91,-2,Blocks.SPRUCE_SLAB.defaultBlockState().setValue(BlockStateProperties.SLAB_TYPE,SlabType.TOP));
		p.put(-5,92,-2,Blocks.FLOWER_POT);
	}

	private static void trade(KingdomLot p) {
		for (int x=-1;x<=1;x++) for (int z=-8;z<=-3;z++)
			p.put(x,90,z,x==0 && z!=-8 && z!=-3?Blocks.CARPET.lime():Blocks.CARPET.green());
		p.box(-3,90,-10,3,90,-10,BEAM);
		p.workstation(TRADE.getX(),TRADE.getY(),TRADE.getZ(),Blocks.BARREL);
		p.put(-2,91,-10,Blocks.LANTERN);
		p.put(3,91,-10,Blocks.POTTED_FERN);
		p.workstation(2,90,-10,Blocks.LECTERN);
		p.box(-3,90,-13,3,93,-13,Blocks.BOOKSHELF);
		p.box(-2,91,-13,2,92,-13,Blocks.AIR);
		p.put(1,91,-13,Blocks.POTTED_CACTUS);
		p.put(-1,91,-13,Blocks.LANTERN);
		p.box(6,90,-12,6,90,-5,BEAM);
		p.put(6,91,-11,Blocks.CAKE);
		p.put(6,91,-7,Blocks.POTTED_CORNFLOWER);
		p.put(6,90,-5,Blocks.CRAFTING_TABLE);
		p.put(6,90,-6,Blocks.CARTOGRAPHY_TABLE);
		for (int x:new int[]{-1,5}) {
			p.box(x,93,-6,x,94,-6,Blocks.IRON_CHAIN);
			p.hanging(x,92,-6);
		}
		p.box(-7,90,-13,-6,91,-12,Blocks.HAY_BLOCK);
		p.workstation(-5,90,-13,Blocks.CHEST);
		p.box(-5,93,-13,-4,93,-13,CAP);
		p.put(5,90,-2,Blocks.BOOKSHELF);
		p.put(5,91,-2,Blocks.POTTED_BAMBOO);
	}

	private static void garden(KingdomLot p) {
		// The flagstones take a dogleg round the seed beds to the spring behind the house.
		for (int z=6;z<=10;z++) for (int x=-1;x<=1;x++) path(p,x,z);
		for (int x=2;x<=12;x++) {
			int z=x<6?7:x<10?6:5;
			path(p,x,z);
			path(p,x,z+1);
		}
		for (int z=-22;z<=4;z++) {
			int x=z<-16?11:z<-7?12:11;
			path(p,x,z);
			path(p,x+1,z);
		}
		for (int x=5;x<=10;x++) path(p,x,-22);
		for (int x=4;x<=8;x++) {
			p.put(x,89,3,x==6?BLOOM:LEAF);
			if (x>4 && x<8) p.put(x,89,2,x==6?Blocks.OXEYE_DAISY:Blocks.AZURE_BLUET);
		}
		for (int x=-9;x<=-4;x++) {
			p.put(x,89,5,x==-6?BLOOM:LEAF);
			if (x<-6) p.put(x,90,5,LEAF);
		}
		for (int x=-15;x<=-11;x++) {
			p.stair(x,89,4,KNEE,NORTH);
			p.put(x,88,5,Blocks.COARSE_DIRT);
		}
		for (int x:new int[]{-15,-11}) {
			p.put(x,89,4,POST);
			p.put(x,90,4,x==-15?Blocks.LANTERN:Blocks.POTTED_FERN);
		}
		for (int z=-14;z<=-6;z++) {
			p.put(18,89,z,LEAF);
			if (z%3==0) p.put(18,90,z,BLOOM);
			for (int x=15;x<=16;x++) {
				p.put(x,88,z,Blocks.ROOTED_DIRT);
				p.put(x,89,z,z<-11?Blocks.FERN:z<-8?Blocks.ALLIUM:Blocks.LILY_OF_THE_VALLEY);
			}
			for (int x:new int[]{14,17}) p.put(x,89,z,Blocks.SPRUCE_SLAB);
		}
		p.put(15,89,-4,Blocks.COMPOSTER);
		p.put(16,89,-4,Blocks.WATER_CAULDRON);
		spring(p.at(-2,-23,0));
		oak(p.at(-15,-3,0));
		oak(p.at(-13,-24,2));
		oak(p.at(14,-25,1));
	}

	private static void path(KingdomLot p,int x,int z) {
		int n=RealmLandscape.hash(x,z);
		p.put(x,88,z,n%5==0?Blocks.GRAVEL:n%3==0?Blocks.COARSE_DIRT:Blocks.PACKED_MUD);
	}

	private static void spring(KingdomLot p) {
		int[] left={-2,-4,-5,-5,-6,-5,-4,-1},right={1,2,4,5,5,4,2,1};
		for (int i=0;i<left.length;i++) {
			int z=i-4;
			for (int x=left[i];x<=right[i];x++) {
				int n=RealmLandscape.hash(x,z);
				p.put(x,87,z,n%3==0?Blocks.GRAVEL:Blocks.CLAY);
				p.put(x,88,z,Blocks.WATER);
				if (x==left[i] || x==right[i]) {
					p.put(x,88,z,n%2==0?Blocks.MOSS_BLOCK:Blocks.ANDESITE);
					if (i%3==0) p.put(x,89,z,Blocks.MOSSY_COBBLESTONE_SLAB);
				}
			}
		}
		p.put(-3,89,-1,Blocks.LILY_PAD);
		p.put(-2,89,0,Blocks.LILY_PAD);
		p.put(1,89,1,Blocks.LILY_PAD);
		p.box(-3,89,-5,1,90,-5,Blocks.MOSSY_COBBLESTONE);
		p.box(-2,91,-5,-1,91,-5,Blocks.MOSS_BLOCK);
		p.put(-1,92,-5,Blocks.FERN);
		p.box(3,89,-1,6,89,0,Blocks.SPRUCE_SLAB);
		for (int z:new int[]{-2,1}) {
			p.box(4,87,z,4,89,z,POST);
			p.put(4,90,z,z>0?Blocks.LANTERN:CAP);
		}
	}

	private static void oak(KingdomLot p) {
		if (!p.near(-5,-5,5,5)) return;
		p.box(0,88,0,0,95,0,Blocks.OAK_LOG);
		p.box(1,93,0,2,93,0,Blocks.OAK_WOOD);
		p.box(2,94,0,2,95,0,Blocks.OAK_LOG);
		p.box(-2,92,1,0,92,1,Blocks.OAK_WOOD);
		p.box(0,94,-2,0,94,-1,Blocks.OAK_WOOD);
		for (int i=0;i<4;i++) {
			var side=p.at(0,0,i);
			side.put(0,89,1,Blocks.OAK_WOOD);
			side.put(0,88,2,Blocks.ROOTED_DIRT);
			side.put(1,89,1,i==2?BLOOM:LEAF);
		}
		bough(p,-2,93,1);
		bough(p,2,95,0);
		bough(p,0,95,-2);
		bough(p,0,97,0);
		for (int y=91;y<=95;y++) p.vine(2,y,3);
	}

	private static void bough(KingdomLot p,int u,int y,int v) {
		for (int x=-2;x<=2;x++) for (int z=-2;z<=2;z++) {
			int r=x*x+z*z;
			if (r>5) continue;
			if (r>0) p.put(u+x,y,v+z,Blocks.OAK_LEAVES);
			if (r<=4) p.put(u+x,y+1,v+z,Blocks.OAK_LEAVES);
			if (r<=1) p.put(u+x,y+2,v+z,Blocks.OAK_LEAVES);
		}
	}
}
