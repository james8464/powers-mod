package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.SignalGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.EnchantingTableBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.RedstoneSide;
import net.minecraft.world.level.material.FluidState;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class LibraryVaultTest {
	private static final Map<BlockPos,BlockState> CELLS=new HashMap<>();

	static {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		for (int x:new int[]{0,16}) for (int z:new int[]{-3344,-3328}) {
			new RealmLandscape(RealmAtlas.BETWEEN,x,z,StoneFinish.dress(RealmAtlas.BETWEEN,(a,y,b,state)->{
				if (a<x || a>=x+16 || b<z || b>=z+16) fail("Escaped chunk at "+a+", "+b);
				if (a>=8 && a<=24 && b>=-3341 && b<=-3323 && y>=69 && y<=98)
					CELLS.put(new BlockPos(a,y,b),state);
			}),Blocks.SEA_LANTERN).paint();
		}
	}

	private static BlockState at(BlockPos p) {
		return CELLS.getOrDefault(p,Blocks.AIR.defaultBlockState());
	}

	private static void expect(BlockPos pos,Block block) {
		assertTrue(at(pos).is(block),()->"Expected "+block+" at "+pos+", got "+at(pos));
	}

	private static void walk(BlockPos p) {
		var shape=at(p).getCollisionShape(EmptyBlockGetter.INSTANCE,p);
		assertTrue(!shape.isEmpty() && shape.max(Direction.Axis.Y)==1,p::toString);
		for (int h=1;h<=2;h++) expect(p.above(h),Blocks.AIR);
	}

	@Test
	void bothTreadsClearTheReadingFloorAndTheUndercroftShelving() {
		walk(new BlockPos(9,94,-3324));
		for (int z=-3323;z>=-3337;z--) walk(new BlockPos(8,94,z));
		for (int x=9;x<=10;x++) for (int i=0;i<=10;i++) {
			var p=new BlockPos(x,94-i,-3325-i);
			expect(p,Blocks.DARK_OAK_STAIRS);
			assertEquals(Direction.SOUTH,at(p).getValue(StairBlock.FACING));
			assertEquals(Half.BOTTOM,at(p).getValue(StairBlock.HALF));
			walk(p);
			expect(p.north().above(2),Blocks.AIR);
		}
		for (int x=9;x<=12;x++) walk(new BlockPos(x,83,-3336));
		expect(new BlockPos(8,95,-3338),Blocks.CHEST);
		expect(new BlockPos(17,77,-3338),Blocks.LANTERN);
		for (int x=12;x<=22;x++) for (int z=-3340;z<=-3329;z++) {
			for (int y=78;y<=80;y++) expect(new BlockPos(x,y,z),Blocks.AIR);
		}
	}

	@Test
	void bothLeavesHavePowerThroughTheLintelAndIndependentExitPlates() {
		var lever=new BlockPos(12,85,-3337);
		assertEquals(lever,LibraryVault.LEVER);
		expect(lever,Blocks.LEVER);
		assertEquals(AttachFace.WALL,at(lever).getValue(BlockStateProperties.ATTACH_FACE));
		assertEquals(Direction.WEST,at(lever).getValue(BlockStateProperties.HORIZONTAL_FACING));
		assertFalse(at(lever).getValue(BlockStateProperties.POWERED));
		expect(lever.east(),Blocks.CHISELED_QUARTZ_BLOCK);
		expect(lever.east().above(),Blocks.REDSTONE_WIRE);
		assertEquals(RedstoneSide.UP,at(lever.east().above()).getValue(BlockStateProperties.SOUTH_REDSTONE));
		expect(lever.east().above(2),Blocks.AIR);
		for (int i=1;i<=2;i++) {
			var lower=lever.east().south(i).below();
			expect(lower,Blocks.IRON_DOOR);
			assertEquals(Direction.WEST,at(lower).getValue(DoorBlock.FACING));
			assertEquals(i==1?DoorHingeSide.RIGHT:DoorHingeSide.LEFT,at(lower).getValue(DoorBlock.HINGE));
			assertEquals(DoubleBlockHalf.LOWER,at(lower).getValue(DoorBlock.HALF));
			assertEquals(at(lower).setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER),at(lower.above()));
			expect(lower.above(2),Blocks.POLISHED_DIORITE);
			expect(lower.above(3),Blocks.REDSTONE_WIRE);
			assertEquals(RedstoneSide.SIDE,at(lower.above(3)).getValue(BlockStateProperties.NORTH_REDSTONE));
			expect(lower.east(),Blocks.STONE_PRESSURE_PLATE);
			expect(lower.east().above(),Blocks.AIR);
			assertTrue(at(lower.east().below()).isSolidRender());
			walk(lower.west().below());
			walk(lower.east(2).below());
		}
	}

	// Only the switch and the wire powers change. Read all direct and indirect
	// signals through the actual generated blocks using vanilla signal rules.
	private static final class Circuit implements SignalGetter {
		private final Map<BlockPos,BlockState> inputs=new HashMap<>();
		@Override public BlockState getBlockState(BlockPos p) { return inputs.getOrDefault(p,at(p)); }
		@Override public BlockEntity getBlockEntity(BlockPos p) { return null; }
		@Override public FluidState getFluidState(BlockPos p) { return getBlockState(p).getFluidState(); }
		@Override public int getHeight() { return 384; }
		@Override public int getMinY() { return -64; }
	}

	@Test
	void jambAndLintelConductAndEitherPlateWorksWhenTheSwitchIsOff() {
		var signals=new Circuit();
		var lever=LibraryVault.LEVER;
		var near=lever.east().south();
		var far=near.south();
		assertFalse(signals.hasNeighborSignal(near));
		assertFalse(signals.hasNeighborSignal(far));
		signals.inputs.put(lever,at(lever).setValue(BlockStateProperties.POWERED,true));
		assertTrue(signals.hasNeighborSignal(near));
		var rise=lever.east().above();
		int power=signals.getBestNeighborSignal(rise);
		assertEquals(15,power);
		for (var wire:new BlockPos[]{rise,near.above(2),far.above(2)}) {
			assertTrue(at(wire.below()).isFaceSturdy(signals,wire.below(),Direction.UP));
			signals.inputs.put(wire,at(wire).setValue(BlockStateProperties.POWER,power--));
		}
		assertTrue(signals.hasNeighborSignal(far));
		for (var door:new BlockPos[]{near.below(),far.below()}) {
			signals.inputs.clear();
			assertFalse(signals.hasNeighborSignal(door));
			var plate=door.east();
			signals.inputs.put(plate,at(plate).setValue(BlockStateProperties.POWERED,true));
			assertTrue(signals.hasNeighborSignal(door));
		}
	}

	@Test
	void carvedIndexAndEnchanterFaceTheTwoClearAisles() {
		for (int x=15;x<=21;x++) walk(new BlockPos(x,83,-3336));
		for (int z=-3335;z<=-3334;z++) walk(new BlockPos(21,83,z));
		assertEquals(new BlockPos(23,85,-3334),LibraryVault.MARKER);
		expect(LibraryVault.MARKER,Blocks.CHISELED_DEEPSLATE);
		expect(LibraryVault.MARKER.west(),Blocks.AIR);
		expect(LibraryVault.MARKER.west().above(),Blocks.AIR);
		expect(LibraryVault.MARKER.west().above(2),Blocks.REDSTONE_WALL_TORCH);
		var book=new BlockPos(18,84,-3331);
		expect(book,Blocks.ENCHANTING_TABLE);
		for (int i=1;i<=5;i++) walk(book.below().north(i));
		int shelves=0;
		for (var delta:EnchantingTableBlock.BOOKSHELF_OFFSETS) {
			if (!at(book.offset(delta)).is(Blocks.BOOKSHELF)) continue;
			expect(book.offset(delta.getX()/2,delta.getY(),delta.getZ()/2),Blocks.AIR);
			shelves++;
		}
		assertEquals(15,shelves);
	}

	@Test
	void fiveColoursCarryFromTheSealedLightWellAcrossTheFloor() {
		var glass=Blocks.STAINED_GLASS;
		var colours=Set.<Block>of(glass.lime(),glass.pink(),glass.cyan(),glass.purple(),glass.yellow());
		var floor=new HashSet<Block>();
		var panes=new HashSet<Block>();
		for (int x=16;x<=18;x++) for (int y=85;y<=88;y++) {
			var p=new BlockPos(x,y,-3339);
			if (!at(p).is(Blocks.GLASS)) panes.add(at(p).getBlock());
			expect(p.north(),Blocks.AIR);
			assertTrue(at(p.north(2)).isSolidRender());
		}
		for (int x=16;x<=20;x++) for (int z=-3338;z<=-3335;z++) {
			var block=at(new BlockPos(x,83,z)).getBlock();
			if (colours.contains(block)) floor.add(block);
		}
		assertEquals(colours,panes);
		assertEquals(colours,floor);
	}
}
