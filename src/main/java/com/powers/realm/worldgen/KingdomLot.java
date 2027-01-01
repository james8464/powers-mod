package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

/** A turned building plot. Positive local Z points towards its street frontage. */
final class KingdomLot {
	final KingdomCanvas c;
	private final int ox, oz, rotation, eastX, eastZ;

	KingdomLot(KingdomCanvas c, int x, int z, int rotation) {
		this.c = c;
		this.ox = x;
		this.oz = z;
		this.rotation = rotation & 3;
		eastX = switch (this.rotation) { case 0 -> 1; case 2 -> -1; default -> 0; };
		eastZ = switch (this.rotation) { case 1 -> 1; case 3 -> -1; default -> 0; };
	}

	private int x(int u, int v) { return ox + u * eastX - v * eastZ; }
	private int z(int u, int v) { return oz + u * eastZ + v * eastX; }

	KingdomLot at(int u, int v, int turns) {
		return new KingdomLot(c, x(u, v), z(u, v), rotation + turns);
	}

	boolean near(int u1, int v1, int u2, int v2) {
		int a = x(u1, v1), b = x(u2, v2), d = z(u1, v1), e = z(u2, v2);
		return c.near(Math.min(a, b), Math.min(d, e), Math.max(a, b), Math.max(d, e));
	}

	void put(int u, int y, int v, Block b) { c.put(x(u,v), y, z(u,v), b); }

	void state(int u,int y,int v,BlockState state) {
		Rotation turn=switch(rotation) {
			case 1 -> Rotation.CLOCKWISE_90;
			case 2 -> Rotation.CLOCKWISE_180;
			case 3 -> Rotation.COUNTERCLOCKWISE_90;
			default -> Rotation.NONE;
		};
		c.state(x(u,v),y,z(u,v),state.rotate(turn));
	}

	/** A source is placed separately at the spring. The drop below it must not generate more sources. */
	void fallingWater(int u, int y, int v) {
		c.state(x(u,v), y, z(u,v), Blocks.WATER.defaultBlockState().setValue(BlockStateProperties.LEVEL, 8));
	}

	void workstation(int u, int y, int v, Block block) {
		var state = block.defaultBlockState();
		Direction front = rotate(Direction.SOUTH);
		if (block == Blocks.GRINDSTONE) state = state.setValue(BlockStateProperties.ATTACH_FACE, AttachFace.FLOOR);
		if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
			state = state.setValue(BlockStateProperties.HORIZONTAL_FACING, front);
		} else if (state.hasProperty(BlockStateProperties.FACING)) {
			state = state.setValue(BlockStateProperties.FACING, front);
		}
		c.state(x(u,v), y, z(u,v), state);
	}

	void box(int u1, int y1, int v1, int u2, int y2, int v2, Block b) {
		c.box(x(u1,v1), y1, z(u1,v1), x(u2,v2), y2, z(u2,v2), b);
	}

	void line(int u1, int y1, int v1, int u2, int y2, int v2, Block b) {
		c.line(x(u1,v1), y1, z(u1,v1), x(u2,v2), y2, z(u2,v2), b);
	}

	private Direction rotate(Direction face) {
		for (int i=0; i<rotation; i++) face=face.getClockWise();
		return face;
	}

	void stair(int u, int y, int v, Block b, Direction face) {
		c.stair(x(u,v),y,z(u,v),b,rotate(face));
	}

	void corbel(int u, int y, int v, Block stair, Direction facing) {
		c.state(x(u,v),y,z(u,v),stair.defaultBlockState()
				.setValue(BlockStateProperties.HORIZONTAL_FACING,rotate(facing))
				.setValue(BlockStateProperties.HALF,Half.TOP));
	}

	// Direct chunk writes do not send neighbour updates. Connect the full window or rail by hand.
	void across(int u, int y, int v, Block pane) {
		var state=pane.defaultBlockState();
		if ((rotation&1)==0) state=state.setValue(BlockStateProperties.EAST,true).setValue(BlockStateProperties.WEST,true);
		else state=state.setValue(BlockStateProperties.NORTH,true).setValue(BlockStateProperties.SOUTH,true);
		c.state(x(u,v),y,z(u,v),state);
	}

	void topSlab(int u,int y,int v,Block slab) {
		state(u,y,v,slab.defaultBlockState().setValue(BlockStateProperties.SLAB_TYPE,SlabType.TOP));
	}

	void shutter(int u, int y, int v, Block trapdoor) {
		c.state(x(u,v),y,z(u,v),trapdoor.defaultBlockState()
				.setValue(BlockStateProperties.HORIZONTAL_FACING,rotate(Direction.SOUTH))
				.setValue(BlockStateProperties.OPEN,true));
	}

	void vine(int u,int y,int v) {
		var side=switch (rotate(Direction.NORTH)) {
			case EAST -> BlockStateProperties.EAST;
			case WEST -> BlockStateProperties.WEST;
			case SOUTH -> BlockStateProperties.SOUTH;
			default -> BlockStateProperties.NORTH;
		};
		c.state(x(u,v),y,z(u,v),Blocks.VINE.defaultBlockState().setValue(side,true));
	}

	void hanging(int u, int y, int v) {
		c.state(x(u,v),y,z(u,v),Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING,true));
	}

	Block cloth() {
		return switch (c.index) {
			case 0 -> Blocks.WOOL.red();
			case 1 -> Blocks.WOOL.orange();
			case 2 -> Blocks.WOOL.yellow();
			case 3 -> Blocks.WOOL.green();
			case 4 -> Blocks.WOOL.blue();
			case 5 -> Blocks.WOOL.purple();
			default -> Blocks.WOOL.magenta();
		};
	}

	Block tiles() {
		return switch (c.index) {
			case 0 -> Blocks.RED_NETHER_BRICK_STAIRS;
			case 1 -> Blocks.BRICK_STAIRS;
			case 2 -> Blocks.SANDSTONE_STAIRS;
			case 3 -> Blocks.WARPED_STAIRS;
			case 4 -> Blocks.DARK_PRISMARINE_STAIRS;
			case 5 -> Blocks.DEEPSLATE_TILE_STAIRS;
			default -> Blocks.PURPUR_STAIRS;
		};
	}
}
