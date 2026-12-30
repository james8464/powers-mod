package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import static com.powers.realm.worldgen.PrismBench.ARRIVAL;
import static com.powers.realm.worldgen.PrismBench.LEVER;
import static com.powers.realm.worldgen.PrismBench.PAD;
import static com.powers.realm.worldgen.PrismBench.PISTON;
import static com.powers.realm.worldgen.PrismBench.chest;
import static com.powers.realm.worldgen.PrismBench.socket;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/** The lever straddles a chunk boundary and the Red chest is the first block of another. */
class PrismBenchTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private final Map<BlockPos,BlockState> cells=new HashMap<>();

	private void draw() {
		for (int x:new int[]{-16,0}) for (int z:new int[]{-3056,-3040}) {
			new RealmLandscape(RealmAtlas.BETWEEN,x,z,StoneFinish.dress(RealmAtlas.BETWEEN,(u,h,v,state)->{
				if ((u&~15)!=x || (v&~15)!=z) fail("Bench escaped chunk at "+new BlockPos(u,h,v));
				if (h>=64 && h<=72) cells.put(new BlockPos(u,h,v),state);
			}),Blocks.SEA_LANTERN).paint();
		}
	}

	private BlockState at(BlockPos p) {
		return cells.getOrDefault(p,Blocks.AIR.defaultBlockState());
	}

	private void walk(BlockPos p) {
		assertTrue(at(p).isFaceSturdy(EmptyBlockGetter.INSTANCE,p,Direction.UP),p::toString);
		for (int h=1;h<=2;h++) assertTrue(at(p.above(h)).isAir(),p::toString);
	}

	private void aim(BlockPos floor,BlockPos target) {
		var eye=Vec3.atBottomCenterOf(floor.above()).add(0,1.62,0);
		var outline=at(target).getShape(EmptyBlockGetter.INSTANCE,target);
		var point=outline.bounds().getCenter().add(target.getX(),target.getY(),target.getZ());
		assertTrue(eye.distanceTo(point)<4.5,target::toString);
		assertNotNull(outline.clip(eye,point,target),target::toString);
		for (var p:BlockPos.betweenClosed(BlockPos.containing(eye),target)) {
			// A diagonal view passes above the edge of a repeater.
			if (!p.equals(target)) assertNull(at(p).getShape(EmptyBlockGetter.INSTANCE,p).clip(eye,point,p),
					()->"Obstruction "+p+" from "+floor+" to "+target);
		}
	}

	@Test void sevenSingleLidsOpenAndFaceTheReaderInOrder() {
		draw();
		var wool=new HashSet<BlockState>();
		for (var k:ColourKingdom.ALL) {
			var lid=chest(k);
			assertEquals(new BlockPos(3,66,-3040+2*k.ordinal()),lid);
			assertTrue(at(lid).is(Blocks.CHEST) && at(lid).hasBlockEntity(),k.id());
			assertEquals(ChestType.SINGLE,at(lid).getValue(BlockStateProperties.CHEST_TYPE));
			assertEquals(Direction.WEST,at(lid).getValue(BlockStateProperties.HORIZONTAL_FACING));
			assertTrue(at(lid.above()).isAir() && at(lid.below()).is(Blocks.BIRCH_FENCE),k.id());
			for (var side:Direction.Plane.HORIZONTAL) assertFalse(at(lid.relative(side)).is(Blocks.CHEST));
			assertEquals(lid.below(2),socket(k));
			assertTrue(at(lid.west().above(k.ordinal()>=2 && k.ordinal()<=4 ? 3 : 2)).is(FerryStand.wool(k)));
			assertTrue(at(socket(k)).is(FerryStand.wool(k)) && wool.add(at(socket(k))),k.id());
			for (int steps=1;steps<=2;steps++) {
				var reader=socket(k).west(steps);
				walk(reader);
				aim(reader,lid);
			}
		}
		for (int z=-3040;z<=-3028;z++) walk(new BlockPos(2,64,z));
	}

	@Test void onlyTheCornerPistonsPointIntoThePress() {
		draw();
		assertEquals(new BlockPos(0,64,-3037),PAD);
		assertEquals(PAD.south().above(),LEVER);
		assertTrue(at(LEVER).is(Blocks.LEVER));
		assertEquals(AttachFace.WALL,at(LEVER).getValue(BlockStateProperties.ATTACH_FACE));
		assertFalse(at(LEVER).getValue(BlockStateProperties.POWERED));
		for (int x=-1;x<=1;x++) for (int z=-1;z<=1;z++) {
			var p=PAD.offset(x,0,z);
			assertTrue(at(p).is(Blocks.GOLD_BLOCK));
			if (!p.above().equals(LEVER)) walk(p);
			assertTrue(at(p.above(3)).isAir());
		}
		aim(PAD,LEVER);
		for (var d:new Direction[]{Direction.NORTH,Direction.SOUTH}) {
			var bank=PAD.relative(d,2).above();
			assertTrue(at(bank).is(Blocks.IRON_BLOCK));
			assertTrue(at(bank.above()).is(Blocks.POLISHED_BLACKSTONE_BUTTON));
			assertFalse(at(bank.above()).getValue(BlockStateProperties.POWERED));
			for (int side:new int[]{-1,1}) for (int y=0;y<=1;y++) {
				var jaw=at(bank.offset(side,y,0));
				assertTrue(jaw.is(Blocks.PISTON));
				assertEquals(d.getOpposite(),jaw.getValue(BlockStateProperties.FACING));
				assertFalse(jaw.getValue(BlockStateProperties.EXTENDED));
			}
		}
		assertTrue(at(ARRIVAL).is(Blocks.CHISELED_QUARTZ_BLOCK));
		walk(ARRIVAL);
		for (var d:new Direction[]{Direction.EAST,Direction.NORTH,Direction.SOUTH}) walk(ARRIVAL.relative(d));
		assertEquals(ARRIVAL.west().above(),PISTON);
		assertTrue(at(PISTON).is(Blocks.PISTON));
		assertFalse(at(PISTON).getValue(BlockStateProperties.EXTENDED));
		assertEquals(Direction.UP,at(PISTON).getValue(BlockStateProperties.FACING));
		assertTrue(at(PISTON.above()).isAir());
		for (int z=-3040;z<=-3027;z++) for (int x=-2;x<=3;x++)
			assertFalse(at(new BlockPos(x,65,z)).is(Blocks.REDSTONE_WIRE));
	}

	@Test void theQuartzArcBothRoadsAndTheNeighbouringSeatSurvive() {
		draw();
		for (int z=23;z<=37;z++) {
			for (int x=7;x<=9;x++) walk(new BlockPos(x,64,ColourKingdom.HUB_Z+z));
			var lane=new BlockPos(ColourKingdom.HUB_X-(int)Math.round(z*.41421356),65,ColourKingdom.HUB_Z+z);
			assertTrue(at(lane).isAir() && at(lane.above()).isAir(),lane::toString);
		}
		for (int z=30;z<=31;z++) for (int x=-2;x<=2;x++) {
			var p=new BlockPos(x,64,ColourKingdom.HUB_Z+z);
			assertTrue(at(p).is(Blocks.QUARTZ_BRICKS),p::toString);
			walk(p);
		}
		walk(new BlockPos(-5,64,-3041)); // Blue envoy
		assertTrue(at(new BlockPos(-3,65,-3030)).is(Blocks.SPRUCE_STAIRS));
	}
}
