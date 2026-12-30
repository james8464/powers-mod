package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RefugeTableTest {
	private static Map<BlockPos,BlockState> scene;

	@BeforeAll static void setup() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		scene=paint(0);
	}

	private static Map<BlockPos,BlockState> paint(int shift) {
		var centre=BuriedHub.CENTRE;
		int west=((centre.getX()-25)&~15)-centre.getX()-shift;
		int north=((centre.getZ()-83)&~15)-centre.getZ()-shift;
		var result=new HashMap<BlockPos,BlockState>();
		for (int a=west;a<=13;a+=16) for (int b=north;b<=-61;b+=16) {
			int u=a,v=b;
			RefugeTable.paint(new KingdomCanvas(2,a,b,(x,y,z,state)->{
				var pos=new BlockPos(x,y,z);
				assertTrue((x-u|z-v)>>>4==0 && x>=-25 && x<=13 && z>=-83 && z<=-61 && y>=0 && y<=21,pos::toString);
				if (state.isAir()) result.remove(pos);
				else result.put(pos,state);
			}));
		}
		return result;
	}

	private static BlockState at(int x,int y,int z) {
		return scene.getOrDefault(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState());
	}

	private static void walk(int x,int z) {
		var floor=new BlockPos(x,0,z);
		assertTrue(at(x,0,z).isFaceSturdy(EmptyBlockGetter.INSTANCE,floor,Direction.UP),floor::toString);
		for (int y=1;y<=3;y++) assertTrue(at(x,y,z).isAir(),floor::toString);
	}

	@Test void aCookCanReachTheHearthFromTheStreetAndTheServingPorch() {
		assertEquals(new BlockPos(-8292,65,-3143),RefugeTable.SMOKER);
		var smoker=at(-12,1,-79);
		assertTrue(smoker.is(Blocks.SMOKER) && smoker.hasBlockEntity());
		assertEquals(Direction.SOUTH,smoker.getValue(BlockStateProperties.HORIZONTAL_FACING));
		assertFalse(smoker.getValue(BlockStateProperties.LIT));
		assertTrue(at(-12,2,-79).isAir());
		for (int z=-78;z<=-61;z++) for (int x=-13;x<=-11;x++) walk(x,z);
		for (int x=-12;x<=13;x++) for (int z=-72;z<=-70;z++) walk(x,z);
		for (int z=-83;z<=-61;z++) walk(11,z);
		assertTrue(at(-18,1,-76).is(Blocks.CRAFTING_TABLE));
		assertTrue(at(-18,1,-78).is(Blocks.WATER_CAULDRON));
	}

	@Test void thereIsAnEmptyPlaceAtTheUncutCake() {
		assertEquals(new BlockPos(-8278,66,-3132),RefugeTable.CAKE);
		for (int z=-67;z<=-61;z++) walk(2,z);
		assertTrue(at(2,2,-68).is(Blocks.CAKE));
		assertEquals(0,at(2,2,-68).getValue(BlockStateProperties.BITES));
		assertEquals(4,at(6,2,-68).getValue(BlockStateProperties.BITES));
		for (int x=-3;x<=8;x++) {
			var place=at(x,2,-68);
			if (place.isAir()) continue;
			assertTrue(at(x,1,-68).isFaceSturdy(EmptyBlockGetter.INSTANCE,new BlockPos(x,1,-68),Direction.UP));
			if (place.is(Blocks.CANDLE)) assertTrue(place.getValue(BlockStateProperties.LIT));
		}
		assertEquals(4,scene.values().stream().filter(s->s.is(Blocks.CANDLE)).count());
	}

	@Test void raftersFlueAndGardenStayConnectedAcrossChunkSeams() {
		var shifted=paint(7);
		assertEquals(scene.size(),shifted.size());
		var remaining=new HashSet<>(scene.keySet());
		var queue=new ArrayDeque<BlockPos>();
		scene.forEach((pos,state)->{
			assertEquals(state,shifted.get(pos),pos::toString);
			assertTrue(state.getFluidState().isEmpty() && !state.is(Blocks.FIRE));
			if (pos.getY()<=1) {
				remaining.remove(pos);
				queue.add(pos);
			}
		});
		while (!queue.isEmpty()) {
			var pos=queue.remove();
			for (var side:Direction.values()) {
				var neighbour=pos.relative(side);
				if (remaining.remove(neighbour)) queue.add(neighbour);
			}
		}
		assertTrue(remaining.isEmpty(),()->"Unattached ornament at "+remaining.iterator().next());
	}
}
