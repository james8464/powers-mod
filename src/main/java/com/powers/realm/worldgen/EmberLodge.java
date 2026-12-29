package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;

/** A one-way gatehouse. The old receiver still powers its two pilot lamps. Leave a clear
 * sight line from the arrival tile through the open doors and out onto the south path. */
final class EmberLodge {
	private static final Block STONE = Blocks.STONE_BRICKS;
	private static final Block STEP = Blocks.STONE_BRICK_STAIRS;
	private static final Block POST = Blocks.DARK_OAK_LOG;
	private static final Block BEAM = Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block OAK = Blocks.OAK_PLANKS;
	private static final Block DARK = Blocks.DARK_OAK_PLANKS;
	private static final Block RIM = Blocks.DARK_OAK_STAIRS;
	private static final Block TILE = Blocks.RED_NETHER_BRICK_STAIRS;
	private static final Block RED = Blocks.RED_NETHER_BRICKS;
	private static final Block SHADE = Blocks.DARK_OAK_TRAPDOOR;
	private static final int[] SIDES = {-1,1};
	private final KingdomCanvas c;
	private final KingdomLot lodge;

	private EmberLodge(KingdomCanvas c) {
		this.c=c;
		lodge=new KingdomLot(c,0,0,0);
	}

	static void paint(KingdomCanvas c) {
		if (c.near(-14,-13,14,13)) new EmberLodge(c).build();
	}

	private void build() {
		// Cross gable at the west, longer roof over the stores. Their inner slopes meet the main ridge.
		if (c.near(-14,-8,-5,6)) chamber();
		if (c.near(4,-12,14,9)) kitchen();
		if (c.near(-6,-9,6,9)) receivingRoom();
		if (c.near(-13,5,13,13)) approach();
	}

	/** Local Z follows the ridge. Closed gables sit one course behind the verge. */
	private void roof(KingdomLot p,int r,int north,int south,int base,boolean cross) {
		for (int u=-r; u<=r; u++) {
			int d=Math.abs(u), y=base+r-d;
			Direction in=u<0 ? Direction.EAST : Direction.WEST;
			p.box(u,y-1,north,u,y-1,south,d==r ? BEAM : DARK);
			for (int v=north; v<=south; v++) {
				if (d==0) p.put(u,y,v,DARK);
				else p.stair(u,y,v,d==r || v==north || v==south ? RIM : TILE,in);
			}
			for (int v : new int[]{north+1,south-1}) {
				if (cross && v==north+1) continue;
				if (d<=r-2) {
					p.box(u,base,v,u,y-2,v,d==0 || d==r-2 ? POST : Blocks.BRICKS);
					p.corbel(u,y-1,v+(v==south-1 ? 1 : -1),RIM,in);
				}
				p.put(u,y-1,v,BEAM);
			}
		}
		p.box(0,base+r+1,north,0,base+r+1,south,Blocks.DARK_OAK_SLAB);
		for (int v : new int[]{north,south}) {
			p.put(0,base+r+1,v,BEAM);
			p.put(0,base+r+2,v,Blocks.DARK_OAK_FENCE);
		}
	}

	private void window(KingdomLot p) {
		p.box(-1,1,0,1,1,0,Blocks.POLISHED_ANDESITE);
		for (int x=-1; x<=1; x++) {
			p.across(x,2,0,Blocks.GLASS_PANE);
			p.across(x,3,0,x==0 ? Blocks.STAINED_GLASS_PANE.red() : Blocks.GLASS_PANE);
		}
		p.box(-1,1,1,1,1,1,Blocks.STONE_BRICK_SLAB);
		p.box(-1,4,1,1,4,1,BEAM);
		for (int i : SIDES) {
			p.shutter(i*2,2,1,SHADE);
			p.shutter(i*2,3,1,SHADE);
			p.corbel(i,3,1,RIM,i<0 ? Direction.WEST : Direction.EAST);
		}
	}

	private void door(int x,int z,Direction direction,boolean open,DoorHingeSide hinge) {
		var state=Blocks.DARK_OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING,direction)
				.setValue(DoorBlock.HINGE,hinge).setValue(DoorBlock.OPEN,open);
		c.state(x,1,z,state);
		c.state(x,2,z,state.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER));
	}

	/** A recessed light boxed on its exposed faces, with no flame near the timber. */
	private void sconce(int x,int z,int y,int inwardX,int inwardZ) {
		c.put(x,y,z,Blocks.SHROOMLIGHT);
		lodge.at(x,z,inwardX<0 ? 1 : 3).shutter(0,y,1,SHADE);
		lodge.at(x,z,inwardZ<0 ? 2 : 0).shutter(0,y,1,SHADE);
		c.state(x,y-1,z,SHADE.defaultBlockState().setValue(BlockStateProperties.HALF,Half.TOP));
	}

	private void receivingRoom() {
		c.box(-5,0,-7,5,0,7,Blocks.NETHER_BRICKS);
		c.box(-4,0,-6,4,0,6,RED);
		c.box(-4,1,-6,4,5,6,Blocks.AIR);
		c.box(-5,6,-7,5,6,7,Blocks.DYED_TERRACOTTA.red());
		for (int s : SIDES) {
			c.box(s*5,1,-7,s*5,5,7,STONE);
			c.box(-5,1,s*7,5,5,s*7,STONE);
			c.box(-5,5,s*7,5,6,s*7,BEAM);
			c.box(-4,5,s*5,4,5,s*5,BEAM);
		}
		// Both door leaves cut into the same south wall.
		for (int s : SIDES) {
			for (int z : new int[]{-7,-1,5,7}) c.box(s*5,1,z,s*5,6,z,POST);
			for (int t : SIDES) sconce(s*4,t*6,4,-s,-t);
			c.box(s*3,1,7,s*3,6,7,POST);
			c.box(s*4,2,7,s*4,4,7,c.glass);
			c.box(s*2,1,7,s*2,3,7,BEAM);
			lodge.corbel(s,3,7,RIM,s<0 ? Direction.WEST : Direction.EAST);
			door(s,7,Direction.SOUTH,true,s<0 ? DoorHingeSide.RIGHT : DoorHingeSide.LEFT);
		}
		c.box(0,1,7,0,3,7,Blocks.AIR);
		c.box(-2,4,7,2,4,7,POST);
		c.box(-5,1,1,-5,3,3,BEAM);
		door(-5,2,Direction.EAST,false,DoorHingeSide.RIGHT);
		for (int z : new int[]{-3,2}) {
			c.box(5,1,z-1,5,3,z+1,Blocks.AIR);
			c.box(5,4,z-1,5,4,z+1,BEAM);
		}
		roof(lodge,6,-8,8,7,false);
		c.box(-1,8,7,1,9,7,c.glass);
		c.put(0,9,7,Blocks.SHROOMLIGHT);
		c.box(-1,7,8,1,7,8,Blocks.SPRUCE_SLAB);
		for (int s : SIDES) c.box(2*s,7,8,2*s,9,8,POST);
		window(lodge.at(0,-7,2));
		receiver();
	}

	private void receiver() {
		c.box(-2,0,-3,2,0,-3,Blocks.CHISELED_NETHER_BRICKS);
		c.box(-2,4,-3,2,4,-3,Blocks.REDSTONE_BLOCK);
		c.box(-2,5,-3,2,5,-3,Blocks.NETHER_BRICK_SLAB);
		for (int s : SIDES) {
			int x=2*s;
			c.box(x,1,-3,x,3,-3,Blocks.REDSTONE_BLOCK);
			c.box(x,1,-2,x,1,-2,Blocks.NETHER_BRICKS);
			c.stair(x,2,-2,TILE,Direction.NORTH);
			c.state(x,3,-3,Blocks.REDSTONE_LAMP.defaultBlockState().setValue(BlockStateProperties.LIT,true));
			c.box(x,1,-4,x,1,-4,Blocks.NETHER_BRICKS);
			c.stair(x,2,-4,TILE,Direction.SOUTH);
		}
		for (int z=3; z<=4; z++) c.stair(-4,1,z,Blocks.SPRUCE_STAIRS,Direction.WEST);
		lodge.workstation(4,1,4,Blocks.BARREL);
		c.put(4,2,4,Blocks.POTTED_CRIMSON_FUNGUS);
	}

	private void chamber() {
		c.box(-12,0,-6,-5,0,4,DARK);
		c.box(-11,0,-5,-6,0,3,Blocks.RED_NETHER_BRICKS);
		c.box(-11,1,-5,-6,4,3,Blocks.AIR);
		c.box(-12,1,-6,-12,4,4,STONE);
		for (int z : new int[]{-6,4}) {
			c.box(-12,1,z,-6,4,z,STONE);
			window(lodge.at(-9,z,z==4 ? 0 : 2));
		}
		for (int z : new int[]{-6,-3,2,4}) c.box(-12,1,z,-12,5,z,POST);
		window(lodge.at(-12,0,1));
		c.box(-12,5,-6,-6,5,4,Blocks.DYED_TERRACOTTA.red());
		roof(lodge.at(-5,-1,1),7,1,8,6,true);
		// The fitted daybed cannot change spawn in Middleworld. Folded blanket and two pillows.
		c.box(-10,1,-5,-9,2,-5,BEAM);
		c.box(-10,1,-4,-9,1,-2,Blocks.WOOL.red());
		c.box(-10,2,-4,-9,2,-4,Blocks.CARPET.white());
		c.box(-10,2,-3,-9,2,-2,Blocks.CARPET.red());
		for (int x=-10; x<=-9; x++) lodge.shutter(x,1,-1,SHADE);
		c.box(-11,1,-4,-11,2,-4,Blocks.END_ROD);
		c.put(-11,3,-4,Blocks.RED_MUSHROOM_BLOCK);
		c.put(-8,1,-4,OAK);
		c.put(-8,2,-4,Blocks.POTTED_RED_TULIP);
		c.box(-6,1,-4,-6,3,-2,Blocks.BOOKSHELF);
		lodge.at(-6,-2,1).workstation(0,1,0,Blocks.BARREL);
		c.box(-9,1,0,-7,1,2,Blocks.CARPET.red());
		c.box(-11,1,2,-11,2,3,BEAM);
		lodge.at(-11,2,3).workstation(0,1,0,Blocks.CHEST);
		c.put(-11,2,2,Blocks.AIR);
		c.put(-11,3,3,Blocks.POTTED_FERN);
		sconce(-6,-5,4,-1,1);
		sconce(-6,3,4,-1,-1);
	}

	private void kitchen() {
		c.box(5,0,-10,12,0,7,BEAM);
		c.box(6,0,-9,11,0,6,OAK);
		c.box(6,1,-9,11,5,6,Blocks.AIR);
		for (int z : new int[]{-10,-5,7}) c.box(5,1,z,12,5,z,STONE);
		c.box(5,1,-10,5,5,-7,STONE);
		c.box(12,1,-10,12,5,7,STONE);
		for (int z : new int[]{-10,-5,0,7}) c.box(12,1,z,12,5,z,POST);
		c.box(5,5,-10,12,5,7,BEAM);
		c.box(6,1,-5,7,3,-5,Blocks.AIR);
		window(lodge.at(12,3,3));
		window(lodge.at(9,7,0));
		window(lodge.at(12,-7,3));
		roof(lodge.at(9,0,0),5,-11,8,6,false);
		c.box(6,1,-9,6,2,-7,Blocks.CRIMSON_PLANKS);
		for (int z : new int[]{-9,-7}) lodge.at(6,z,3).workstation(0,1,0,Blocks.BARREL);
		c.box(8,1,-9,10,1,-8,Blocks.REDSTONE_BLOCK);
		c.box(9,2,-9,10,2,-8,Blocks.CRIMSON_HYPHAE);
		c.put(10,3,-9,Blocks.REDSTONE_BLOCK);
		c.box(10,1,-7,11,1,-6,Blocks.CRIMSON_PLANKS);
		lodge.workstation(9,1,-6,Blocks.CHEST);
		lodge.hanging(8,4,-7);
		// The brick hood narrows to a capped flue above the lower ridge.
		c.box(11,1,-3,12,4,-1,Blocks.BRICKS);
		for (int z=-3; z<=-1; z++) {
			lodge.at(11,z,1).workstation(0,1,0,z==-2 ? Blocks.SMOKER : Blocks.FURNACE);
			lodge.at(11,z,1).corbel(0,3,1,Blocks.BRICK_STAIRS,Direction.NORTH);
		}
		c.box(11,5,-3,12,13,-2,Blocks.BRICKS);
		for (int y : new int[]{10,13}) c.box(11,y,-3,12,y,-2,STONE);
		c.box(11,14,-3,12,14,-2,Blocks.BRICK_SLAB);
		c.put(11,14,-3,Blocks.CAMPFIRE);
		c.box(11,1,1,11,1,5,BEAM);
		c.put(11,1,2,Blocks.WATER_CAULDRON);
		c.put(11,1,4,Blocks.CRAFTING_TABLE);
		c.put(11,2,5,Blocks.POTTED_AZURE_BLUET);
		c.box(7,1,4,9,1,5,OAK);
		c.put(8,2,4,Blocks.CAKE);
		for (int x : new int[]{7,9}) c.stair(x,1,3,Blocks.SPRUCE_STAIRS,Direction.NORTH);
		lodge.hanging(8,4,4);
	}

	private void approach() {
		c.box(-3,1,8,3,3,13,Blocks.AIR);
		c.box(-3,0,8,3,0,10,STONE);
		c.box(-1,0,8,1,0,13,Blocks.POLISHED_ANDESITE);
		for (int s : SIDES) {
			int x=s*3;
			c.put(x,1,10,Blocks.MOSSY_STONE_BRICKS);
			c.box(x,2,10,x,4,10,POST);
			c.box(x,4,7,x,4,10,BEAM);
			lodge.corbel(x,3,9,RIM,Direction.SOUTH);
			lodge.corbel(2*s,3,10,RIM,s<0 ? Direction.WEST : Direction.EAST);
			lodge.hanging(x,3,8);
			c.put(x,4,11,BEAM);
			lodge.hanging(x,3,11);
			c.box(2*s,0,11,2*s,0,13,Blocks.COBBLESTONE);
		}
		c.box(-3,4,10,3,4,10,BEAM);
		for (int x=-4; x<=4; x++) {
			c.put(x,6,8,DARK);
			c.stair(x,6,9,TILE,Direction.NORTH);
			c.put(x,5,9,RED);
			c.stair(x,5,10,TILE,Direction.NORTH);
			if (Math.abs(x)!=3) c.put(x,4,11,Blocks.DARK_OAK_SLAB);
		}
		// A pair of short rose walks. The west walk turns the corner to the bedroom window.
		for (int s : SIDES) {
			int z=s<0 ? 6 : 9;
			c.box(6*s,0,z,12*s,0,z+1,Blocks.GRASS_BLOCK);
			c.box(6*s,1,z,12*s,1,z,Blocks.AZALEA_LEAVES);
			for (int n : new int[]{6,11}) {
				int x=s*n;
				c.box(x,1,z,x,4,z,Blocks.SPRUCE_FENCE);
				c.put(x,3,z+1,Blocks.AIR);
				var flower=Blocks.ROSE_BUSH.defaultBlockState();
				c.state(x,1,z+1,flower);
				c.state(x,2,z+1,flower.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.UPPER));
				c.put(x,4,z+1,Blocks.FLOWERING_AZALEA_LEAVES);
			}
			c.box(6*s,5,z,11*s,5,z,BEAM);
			c.box(6*s,4,z,7*s,4,z,Blocks.OAK_LEAVES);
			c.box(10*s,4,z,11*s,4,z,Blocks.FLOWERING_AZALEA_LEAVES);
			c.put(s*10,3,z,Blocks.AZALEA_LEAVES);
			c.put(s*9,1,z+1,Blocks.OXEYE_DAISY);
		}
	}
}
