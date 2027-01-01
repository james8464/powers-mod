package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import static com.powers.realm.worldgen.UnionWardTimber.BEAM;
import static com.powers.realm.worldgen.UnionWardTimber.BOARD;
import static com.powers.realm.worldgen.UnionWardTimber.BOTH;
import static com.powers.realm.worldgen.UnionWardTimber.BRICK;
import static com.powers.realm.worldgen.UnionWardTimber.COPPER;
import static com.powers.realm.worldgen.UnionWardTimber.CUT;
import static com.powers.realm.worldgen.UnionWardTimber.GLASS;
import static com.powers.realm.worldgen.UnionWardTimber.POST;
import static com.powers.realm.worldgen.UnionWardTimber.SILL;
import static com.powers.realm.worldgen.UnionWardTimber.SLAB;
import static com.powers.realm.worldgen.UnionWardTimber.STEP;
import static com.powers.realm.worldgen.UnionWardTimber.TRIM;
import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** Five workshops. The broad flights are kept against the right wall,
 * leaving the entrance open for each craft's own counter. */
final class UnionFairHouse {
	private static final Block IRON=Blocks.POLISHED_DEEPSLATE;
	private static final Block CREAM=Blocks.DYED_TERRACOTTA.white();
	private static final Block ROSE=Blocks.DYED_TERRACOTTA.pink(), MINT=Blocks.DYED_TERRACOTTA.lime();
	private static final Block SKY=Blocks.CONCRETE.cyan(), HONEY=Blocks.DYED_TERRACOTTA.yellow();
	private static final Block SUN=Blocks.WOOL.orange(), BERRY=Blocks.WOOL.magenta();

	private UnionFairHouse() {}

	static void chandler(KingdomLot p) {
		home(p,6,13,MINT);
		cover(p,13,new int[]{22,21,19,17,15,14,13,12},STEP,BEAM);
		awning(p,-5,-1,BERRY);
		boxWindow(p,3,6);
		chimney(p,-4,-6,18);
		p.box(-4,1,-4,-1,1,-4,BEAM);
		p.box(-4,2,-4,-2,2,-4,Blocks.STAINED_GLASS.yellow());
		p.put(-1,2,-4,Blocks.LANTERN);
		for (int x=-5;x<=0;x++) {
			p.put(x,1,-11,BOARD);
			p.put(x,2,-11,x%2==0?Blocks.LANTERN:Blocks.FLOWER_POT);
			p.put(x,3,-11,SLAB);
		}
		p.put(-2,1,-8,Blocks.CRAFTING_TABLE);
		p.box(-5,7,-2,-3,7,-2,BOARD);
		p.put(-5,8,-2,Blocks.LANTERN);
		p.stair(-3,7,-3,STEP,NORTH);
		sleep(p,13,Blocks.BED.lime());
	}

	static void player(KingdomLot p) {
		home(p,7,16,ROSE);
		// A separate little gable over the instrument window interrupts the main ridge.
		cover(p,16,new int[]{21,20,19,17,16,15,14,13,12},Blocks.DEEPSLATE_TILE_STAIRS,IRON);
		oriel(p.at(-3,1,0),HONEY);
		awning(p,1,6,SUN);
		p.box(-6,1,-10,-2,1,-10,BEAM);
		p.box(-6,2,-10,-6,4,-10,Blocks.BOOKSHELF);
		p.put(-4,2,-10,Blocks.JUKEBOX);
		p.put(-2,2,-10,Blocks.LANTERN);
		// Three free pitch blocks over three timbres. No loops or automatic playback.
		p.put(-5,0,-5,BOARD);
		p.put(-4,0,-5,Blocks.CLAY);
		p.put(-3,0,-5,Blocks.GLASS);
		p.box(-5,1,-5,-3,1,-5,Blocks.NOTE_BLOCK);
		for (int x:new int[]{-4,-2,0}) p.stair(x,1,-3,STEP,SOUTH);
		p.box(-6,7,-7,-5,7,-4,Blocks.CARPET.pink());
		p.box(5,7,-14,6,9,-14,Blocks.BOOKSHELF);
		p.workstation(5,7,-12,Blocks.LECTERN);
		sleep(p,16,Blocks.BED.pink());
	}

	static void ribbon(KingdomLot p) {
		home(p,5,14,HONEY);
		cover(p,14,new int[]{21,19,17,15,14,13,12},Blocks.DARK_OAK_STAIRS,BEAM);
		awning(p,-4,4,SUN);
		p.box(-4,1,-5,-1,1,-5,BEAM);
		p.put(-4,1,-5,Blocks.LOOM);
		p.put(-3,2,-5,Blocks.WOOL.lime());
		p.put(-2,2,-5,BERRY);
		p.put(-1,2,-5,Blocks.LANTERN);
		p.box(-4,1,-12,-4,1,-11,Blocks.WATER_CAULDRON);
		p.box(-4,3,-12,-4,3,-9,SLAB);
		p.box(-1,1,-12,1,1,-12,BOARD);
		p.put(1,1,-12,Blocks.BARREL);
		p.put(0,2,-12,Blocks.POTTED_ORANGE_TULIP);
		p.box(-4,7,-4,-4,8,-3,Blocks.WOOL.cyan());
		p.put(-4,7,-2,Blocks.LOOM);
		p.hanging(0,11,-4);
		p.box(0,12,-4,0,19,-4,Blocks.IRON_CHAIN);
		sleep(p,14,Blocks.BED.orange());
	}

	static void tea(KingdomLot p) {
		home(p,8,14,SKY);
		cover(p,14,new int[]{23,22,20,18,17,16,15,14,13,12},STEP,POST);
		oriel(p.at(4,1,0),MINT);
		awning(p,-7,-1,BERRY);
		chimney(p,-6,-8,18);
		p.box(-7,1,-6,-3,1,-6,BEAM);
		p.box(-7,1,-5,-7,1,-2,BOARD);
		p.put(-6,1,-6,Blocks.SMOKER);
		p.put(-4,2,-6,Blocks.CAKE);
		p.put(-3,2,-6,Blocks.FLOWER_POT);
		p.put(-6,1,-10,Blocks.WATER_CAULDRON);
		p.put(-5,1,-10,Blocks.CRAFTING_TABLE);
		for (int z:new int[]{-11,-4}) {
			p.box(5,1,z,6,1,z,BOARD);
			p.put(6,2,z,Blocks.FLOWER_POT);
			p.stair(5,1,z-1,STEP,NORTH);
			p.stair(5,1,z+1,STEP,SOUTH);
		}
		p.box(4,7,-10,6,7,-10,BEAM);
		p.put(6,8,-10,Blocks.LANTERN);
		p.box(5,7,-4,6,9,-4,Blocks.BOOKSHELF);
		sleep(p,14,Blocks.BED.cyan());
	}

	static void charts(KingdomLot p) {
		home(p,6,16,MINT);
		cover(p,16,new int[]{20,19,18,16,15,14,13,12},Blocks.DEEPSLATE_BRICK_STAIRS,IRON);
		boxWindow(p,-3,6);
		boxWindow(p,3,6);
		awning(p,-5,-1,SUN);
		chimney(p,-4,-5,18);
		p.box(-5,1,-14,-5,4,-9,Blocks.BOOKSHELF);
		p.box(-3,1,-9,0,1,-7,BOARD);
		p.put(-2,1,-8,Blocks.CARTOGRAPHY_TABLE);
		p.put(0,2,-9,Blocks.LANTERN);
		p.stair(-2,1,-10,STEP,NORTH);
		p.workstation(-4,1,-3,Blocks.LECTERN);
		p.box(-4,7,-4,-1,7,-3,Blocks.CARPET.cyan());
		p.put(4,7,-12,Blocks.CARTOGRAPHY_TABLE);
		sleep(p,16,Blocks.BED.yellow());
		// Glazed roof lantern with a small brass compass on the ridge.
		p.box(-2,19,-13,2,20,-9,BEAM);
		p.box(-1,20,-12,1,21,-10,Blocks.STAINED_GLASS.yellow());
		p.put(0,20,-11,Blocks.OCHRE_FROGLIGHT);
		p.box(-1,22,-12,1,22,-10,BEAM);
		p.box(0,23,-11,0,25,-11,POST);
		p.box(-2,24,-11,2,24,-11,COPPER);
	}

	private static void home(KingdomLot p,int r,int depth,Block paint) {
		p.box(-r,0,-depth,r,0,0,CUT);
		p.box(1-r,0,1-depth,r-1,0,-1,BOARD);
		p.box(-r,6,-depth-1,r,6,1,BOARD);
		for (int x:new int[]{-r,r}) {
			p.box(x,1,-depth,x,5,0,CUT);
			p.box(x,7,-depth-1,x,11,1,CREAM);
			for (int z:new int[]{-depth,-depth+5,-5,0}) {
				p.box(x,1,z,x,12,z,POST);
				p.box(x,1,z,x,2,z,SILL);
				p.put(x,6,z,COPPER);
			}
			for (int z:new int[]{-3,3-depth}) {
				var g=p.at(x,z,x<0?1:3);
				for (int y:new int[]{2,3,8,9,10}) g.across(0,y,0,GLASS);
				g.put(0,1,1,SLAB);
			}
		}
		for (int t:BOTH) {
			var f=t>0?p:p.at(0,-depth,2);
			f.box(-r,1,0,r,5,0,CUT);
			f.box(-r,6,1,r,6,1,BEAM);
			f.box(-r,7,1,r,11,1,paint);
			for (int x:new int[]{-r,-1,1,r}) {
				f.box(x,1,0,x,5,0,POST);
				f.box(x,7,1,x,12,1,BEAM);
				f.corbel(x,5,1,TRIM,NORTH);
				f.put(x,6,2,COPPER);
			}
			for (int x:new int[]{-3,3}) {
				for (int y:new int[]{2,3,4}) f.across(x,y,0,GLASS);
				for (int y:new int[]{8,9,10}) f.across(x,y,1,GLASS);
				f.put(x,1,1,SLAB);
				f.put(x,7,2,SLAB);
				for (int s:BOTH) {
					f.shutter(x+s,3,1,Blocks.SPRUCE_TRAPDOOR);
					f.shutter(x+s,9,2,Blocks.DARK_OAK_TRAPDOOR);
				}
			}
			f.box(-r,11,1,r,11,1,BEAM);
			f.put(1,5,1,BEAM);
			f.hanging(1,4,1);
		}
		p.state(0,1,0,Blocks.OAK_DOOR.defaultBlockState()
				.setValue(BlockStateProperties.HORIZONTAL_FACING,SOUTH)
				.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.LOWER));
		p.state(0,2,0,Blocks.OAK_DOOR.defaultBlockState()
				.setValue(BlockStateProperties.HORIZONTAL_FACING,SOUTH)
				.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.UPPER));
		p.put(0,3,0,Blocks.STAINED_GLASS.yellow());
		p.put(0,1,1,Blocks.AIR);
		for (int i=1;i<=6;i++) {
			int z=-2-i;
			p.box(3,1,z,3,i,z,BOARD);
			p.stair(3,i,z,STEP,NORTH);
			p.box(3,i+1,z,3,i+3,z,Blocks.AIR);
			p.put(2,i,z,BEAM);
			p.put(2,i+1,z,Blocks.SPRUCE_FENCE);
		}
		for (int z=-2;z>=-depth+1;z-=5) {
			p.box(1-r,5,z,2,5,z,BEAM);
			p.box(1-r,11,z,r-1,11,z,BEAM);
			p.hanging(0,4,z);
			p.hanging(0,10,z);
		}
	}

	private static void sleep(KingdomLot p,int depth,Block linen) {
		int z=3-depth;
		var bed=linen.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,NORTH);
		p.state(-2,7,z,bed.setValue(BlockStateProperties.BED_PART,BedPart.FOOT));
		p.state(-2,7,z-1,bed.setValue(BlockStateProperties.BED_PART,BedPart.HEAD));
		p.put(-3,7,z-1,BOARD);
		p.put(-3,8,z-1,Blocks.LANTERN);
		p.put(-1,7,z-1,BOARD);
		p.put(-1,8,z-1,Blocks.POTTED_AZURE_BLUET);
		p.box(-2,7,z+1,0,7,z+2,Blocks.CARPET.white());
	}

	private static void cover(KingdomLot p,int depth,int[] rise,Block tile,Block under) {
		int r=rise.length-1;
		for (int x=-r;x<=r;x++) {
			int a=Math.abs(x),y=rise[a];
			if (a<r) for (int z:new int[]{1,-depth-1}) {
				p.box(x,12,z,x,y-1,z,a==0?POST:CREAM);
				p.put(x,y-1,z,BEAM);
				if (a==1 && y>=16) p.box(x,13,z,x,15,z,Blocks.STAINED_GLASS.yellow());
				if (a==2) p.box(x,12,z,x,15,z,BEAM);
			}
			for (int z=-depth-2;z<=2;z++) {
				boolean end=z==2 || z==-depth-2;
				int top=a==0?y:Math.max(y,rise[a-1]-1);
				p.box(x,y-1,z,x,top-1,z,end?POST:under);
				if (a==0) p.put(x,top,z,end?COPPER:BEAM);
				else p.stair(x,top,z,end || a==r?TRIM:tile,x<0?EAST:WEST);
			}
		}
	}

	private static void boxWindow(KingdomLot p,int x,int floor) {
		p.box(x-1,floor,2,x+1,floor,2,BEAM);
		p.box(x-1,floor+1,2,x+1,floor+1,2,BOARD);
		for (int d=-1;d<=1;d++) {
			p.across(x+d,floor+2,2,GLASS);
			p.across(x+d,floor+3,2,GLASS);
			p.stair(x+d,floor+4,2,TRIM,NORTH);
		}
	}

	private static void oriel(KingdomLot p,Block fill) {
		p.box(-2,6,1,2,6,2,BEAM);
		p.box(-2,7,1,2,10,2,fill);
		for (int x=-2;x<=2;x++) {
			int y=14-Math.abs(x);
			p.box(x,11,0,x,y-1,2,x==0?BEAM:CREAM);
			p.box(x,y-1,1,x,y-1,3,BEAM);
			for (int z=1;z<=3;z++) if (x!=0) p.stair(x,y,z,TRIM,x<0?EAST:WEST);
			if (Math.abs(x)<2) for (int h=8;h<=10;h++) p.across(x,h,2,GLASS);
		}
	}

	private static void awning(KingdomLot p,int from,int to,Block tint) {
		for (int x=from;x<=to;x++) {
			Block cloth=(x&1)==0?Blocks.WOOL.white():tint;
			p.box(x,5,1,x,5,2,cloth);
			p.box(x,4,2,x,4,4,cloth);
			if ((x&1)==0) p.put(x,3,4,cloth);
		}
		for (int x:new int[]{from,to}) if (Math.abs(x)>1) {
			p.box(x,1,4,x,3,4,Blocks.OAK_FENCE);
			p.put(x,4,4,BEAM);
		}
	}

	private static void chimney(KingdomLot p,int x,int z,int height) {
		p.box(x,1,z,x,height-1,z,BRICK);
		p.box(x,height-2,z,x,height-2,z+1,Blocks.BRICK_SLAB);
		p.put(x,height-1,z,Blocks.CHISELED_STONE_BRICKS);
		p.put(x,height,z,Blocks.CAMPFIRE);
		for (int i=0;i<4;i++) p.at(x,z,i).shutter(0,height,1,Blocks.IRON_TRAPDOOR);
		p.put(x,1,z+1,Blocks.FURNACE);
		p.box(x,2,z+1,x,3,z+1,BRICK);
		p.put(x,2,z+2,Blocks.IRON_BARS);
	}
}
