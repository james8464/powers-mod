package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/** The final chunk painter, including masonry finishes. The moving span has a separate live test. */
class LarkspurCircuitTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private static final BlockPos KEEP = new BlockPos(946, 98, -3513);
	private final Set<Long> generated = new HashSet<>();
	private final BlockState[][][] blocks = new BlockState[73][77][22];

	private BlockState state(BlockPos pos) {
		int cx = pos.getX() & ~15, cz = pos.getZ() & ~15;
		if (generated.add(((long)cx << 32) | (cz & 0xffffffffL))) {
			new RealmLandscape(RealmAtlas.BETWEEN, cx, cz, StoneFinish.dress(RealmAtlas.BETWEEN, (a, b, d, state) -> {
				if (a < cx || a >= cx + 16 || d < cz || d >= cz + 16) fail("Keep escaped chunk at " + a + ", " + d);
				int x = a - KEEP.getX(), y = b - KEEP.getY(), z = d - KEEP.getZ();
				if (Math.abs(x) <= 36 && y >= -1 && y <= 20 && z >= -36 && z <= 40)
					blocks[x + 36][z + 36][y + 1] = state;
			}), Blocks.SEA_LANTERN).paint();
		}
		var s = blocks[pos.getX() - KEEP.getX() + 36][pos.getZ() - KEEP.getZ() + 36][pos.getY() - KEEP.getY() + 1];
		return s == null ? Blocks.AIR.defaultBlockState() : s;
	}

	@Test
	void bothBanksTheGreatHallAndTheCurtainWallsRemainWalkable() {
		assertAll(this::procession, this::battery, this::walls, () -> flank(-1), () -> flank(1));
	}

	private void procession() {
		for (int z = 40; z >= 34; z--) walk(0, 1, z);
		for (int z = 25; z >= -20; z--) walk(0, 1, z);
		for (int y = 1; y <= 2; y++) {
			var stair = KEEP.offset(0, y, -20 - y);
			var s = state(stair);
			assertTrue(s.getBlock() instanceof StairBlock && s.getValue(StairBlock.HALF) == Half.BOTTOM
					&& s.getValue(StairBlock.FACING) == Direction.NORTH, () -> "Dais step " + stair + " is " + s);
			clear(stair.above());
			clear(stair.above(2));
			clear(stair.south().above(2));
		}
		walk(0, 3, -23);
		walk(0, 3, -24);
	}

	private void battery() {
		// Pass the west sentry and use the side opening behind the high seat.
		for (int x = 0; x >= -6; x--) walk(x, 1, -20);
		for (int z = -21; z >= -34; z--) walk(-6, 1, z);
		for (int x = -7; x >= -23; x--) walk(x, 1, -34);
		for (int x = -21; x <= -13; x += 4) {
			walk(x, 1, -33);
			var lever = KEEP.offset(x, 2, -32);
			var s = state(lever);
			assertTrue(s.is(Blocks.LEVER) && s.getValue(BlockStateProperties.HORIZONTAL_FACING) == Direction.NORTH
					&& state(lever.south()).is(Blocks.GOLD_BLOCK) && state(lever.south().above()).is(Blocks.REDSTONE_LAMP),
					() -> "Unreachable battery control " + lever);
		}
		assertTrue(state(KEEP.offset(-24, 2, -34)).is(Blocks.LODESTONE), "Missing receiving stone");
	}

	private void walls() {
		for (int x = -34; x <= 34; x++) {
			walk(x, 18, -34);
			walk(x, 18, 18);
		}
	}

	private void flank(int sign) {
		for (int x = 1; x <= 25; x++) walk(sign * x, 1, 9);
		for (int z = 8; z >= -27; z--) walk(sign * 25, 1, z);
		for (int x = 26; x <= 34; x++) walk(sign * x, 1, -27);
		walk(sign * 34, 1, -28);
		for (int z = -33; z <= 17; z++) walk(sign * 34, 18, z);
		socket(sign * 3, 1, 39);
		socket(sign * 4, 1, -20);
		socket(sign * 14, 18, 25);
	}

	private void socket(int x, int y, int z) {
		walk(x, y, z);
		var feet = KEEP.offset(x, y, z);
		assertTrue(state(feet.below(2)).is(Blocks.CUT_COPPER.waxed().exposed())
				&& state(feet.below()).isSolidRender() && state(feet).isAir() && state(feet.above()).isAir(),
				() -> "Missing guard footing or blocked post at " + feet);
	}

	private void walk(int x, int y, int z) {
		var feet = KEEP.offset(x, y, z);
		var floor = feet.below();
		assertTrue(state(floor).isFaceSturdy(EmptyBlockGetter.INSTANCE, floor, Direction.UP),
				() -> "Lost support at " + floor + " on " + state(floor));
		// A carpet leaves enough room for the full 1.8-block player in a two-block opening.
		var shape = state(feet).getCollisionShape(EmptyBlockGetter.INSTANCE, feet);
		assertTrue(shape.isEmpty() || shape.max(Direction.Axis.Y) <= .125,
				() -> "Blocked stride at " + feet + " by " + state(feet));
		clear(feet.above());
	}

	private void clear(BlockPos p) {
		assertTrue(state(p).getCollisionShape(EmptyBlockGetter.INSTANCE, p).isEmpty(),
				() -> "Blocked headroom at " + p + " by " + state(p));
	}
}
