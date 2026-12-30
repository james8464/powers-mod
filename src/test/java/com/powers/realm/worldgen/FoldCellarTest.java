package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static com.powers.realm.worldgen.FoldCellar.HATCH;
import static com.powers.realm.worldgen.FoldCellar.LECTERN;
import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.UP;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FoldCellarTest {
	private static final BlockPos FLOOR=new BlockPos(76,50,-3091);
	private static final Map<BlockPos,BlockState> CELLS=new HashMap<>();
	private static final Set<BlockPos> FIXTURES=new HashSet<>();

	@BeforeAll static void room() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		var factory=RealmChunkWriterTest.factory();
		for (int x:new int[]{64,80}) for (int z:new int[]{-3104,-3088}) {
			var chunk=RealmChunkWriterTest.chunk(factory,new ChunkPos(x>>4,z>>4));
			try (var writer=new RealmChunkWriter(chunk)) {
				new RealmLandscape(RealmAtlas.BETWEEN,x,z,StoneFinish.dress(RealmAtlas.BETWEEN,writer),Blocks.SEA_LANTERN).paint();
			}
			for (var pos:chunk.getBlockEntitiesPos()) {
				if (pos.getY()<50 || pos.getY()>=64 || pos.getX()<66 || pos.getX()>84
						|| pos.getZ()<-3099 || pos.getZ()>-3083) continue;
				assertEquals("DUMMY",chunk.getBlockEntityNbt(pos).getStringOr("id",""));
				FIXTURES.add(pos.immutable());
			}
			for (var pos:BlockPos.betweenClosed(x,50,z,x+15,68,z+15))
				CELLS.put(pos.immutable(),chunk.getBlockState(pos));
		}
	}

	private static BlockState at(BlockPos p) {
		return CELLS.get(p);
	}

	private static void walk(BlockPos floor) {
		assertTrue(at(floor).isFaceSturdy(EmptyBlockGetter.INSTANCE,floor,UP),floor::toString);
		var feet=at(floor.above());
		assertTrue(feet.isAir() || feet.is(Blocks.CARPET.pink()) || feet.is(Blocks.CARPET.magenta())
				|| feet.is(Blocks.CARPET.white()),floor::toString);
		assertTrue(at(floor.above(2)).isAir() && at(floor.above(3)).isAir(),floor::toString);
	}

	@Test void ladderMeetsTheTopHatchBetweenChestAndSignWithoutBreakingThePigletRun() {
		assertEquals(new BlockPos(80,64,-3087),HATCH);
		var lid=at(HATCH);
		assertTrue(lid.is(Blocks.SPRUCE_TRAPDOOR));
		assertFalse(lid.getValue(TrapDoorBlock.OPEN));
		assertEquals(Half.TOP,lid.getValue(TrapDoorBlock.HALF));
		assertEquals(EAST,lid.getValue(TrapDoorBlock.FACING));
		assertTrue(at(HATCH.above()).isAir() && at(HATCH.above(2)).isAir());
		walk(HATCH.west());
		walk(HATCH.east());
		assertTrue(at(HATCH.north().above()).is(Blocks.BARREL));
		assertTrue(at(HATCH.north().above(2)).is(Blocks.POTTED_ORANGE_TULIP));
		assertTrue(at(FerryFold.DIAL).is(Blocks.LAPIS_BLOCK));
		assertTrue(at(FerryFold.SIGN).is(Blocks.BIRCH_WALL_SIGN));
		for (int x=73;x<=87;x++) walk(new BlockPos(x,64,-3086));
		for (int n=1;n<=13;n++) {
			var rung=HATCH.below(n);
			assertTrue(at(rung).is(Blocks.LADDER),rung::toString);
			assertEquals(lid.getValue(TrapDoorBlock.FACING),at(rung).getValue(LadderBlock.FACING));
			assertTrue(at(rung.west()).isFaceSturdy(EmptyBlockGetter.INSTANCE,rung.west(),EAST),rung::toString);
		}
	}

	@Test void fromTheLastRungToTheRunnerStageAndPantryAcrossFourChunks() {
		walk(FLOOR.offset(4,0,5));
		for (int x=4;x>=0;x--) walk(FLOOR.offset(x,0,6));
		for (int z=6;z>=0;z--) walk(FLOOR.offset(0,0,z));
		assertTrue(at(FLOOR.above()).is(Blocks.CARPET.pink()));
		for (int x=-1;x<=1;x++) {
			var step=FLOOR.offset(x,1,-1);
			assertTrue(at(step).is(Blocks.BIRCH_STAIRS));
			assertEquals(NORTH,at(step).getValue(StairBlock.FACING));
			assertTrue(at(step.above()).isAir() && at(step.above(2)).isAir());
			for (int z=-2;z>=-5;z--) walk(FLOOR.offset(x,1,z));
		}
		assertTrue(at(FLOOR.offset(0,1,-4)).is(Blocks.HONEYCOMB_BLOCK));
		walk(LECTERN.south().below());
		assertEquals(new BlockPos(78,52,-3095),LECTERN);
		assertTrue(at(LECTERN).is(Blocks.LECTERN));
		assertEquals(SOUTH,at(LECTERN).getValue(LecternBlock.FACING));
		assertFalse(at(LECTERN).getValue(LecternBlock.HAS_BOOK));
		assertEquals(Set.of(LECTERN,FLOOR.offset(-9,1,-2),FLOOR.offset(-9,1,-4)),FIXTURES);
		for (int z:new int[]{-2,-4}) {
			var barrel=FLOOR.offset(-9,1,z);
			assertTrue(at(barrel).is(Blocks.BARREL));
			assertEquals(EAST,at(barrel).getValue(BlockStateProperties.FACING));
			walk(barrel.east().below());
		}
	}
}
