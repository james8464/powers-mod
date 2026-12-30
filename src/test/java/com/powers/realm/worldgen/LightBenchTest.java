package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.RedstoneSide;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static com.powers.realm.worldgen.LightBench.*;
import static org.junit.jupiter.api.Assertions.*;

class LightBenchTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private final Map<BlockPos,BlockState> cells=new HashMap<>();

	// The lever and the west wire lie in different chunks. Exercise the actual
	// Hub pass, including the flower verge under the bench and the final stone finish.
	private void draw(int a,int b) {
		new RealmLandscape(RealmAtlas.BETWEEN,a,b,StoneFinish.dress(RealmAtlas.BETWEEN,(x,y,z,s)->{
			if ((x&~15)!=a || (z&~15)!=b) fail("Escaped chunk at "+x+", "+z);
			if (y>=64 && y<=78) cells.put(new BlockPos(x,y,z),s);
		}),Blocks.SEA_LANTERN).paint();
	}

	private BlockState at(BlockPos p) {
		return cells.getOrDefault(p,Blocks.AIR.defaultBlockState());
	}

	private void walk(BlockPos floor) {
		assertTrue(at(floor).isFaceSturdy(EmptyBlockGetter.INSTANCE,floor,Direction.UP),floor::toString);
		for (int i=1;i<=2;i++) assertTrue(at(floor.above(i)).isAir(),floor::toString);
	}

	private void aim(Vec3 eye,BlockPos p) {
		var target=Vec3.atCenterOf(p);
		if (p.equals(LEVER)) target=target.add(0,-.25,0);
		assertTrue(eye.distanceTo(target)<4.5,p::toString);
		for (int i=0;i<=128;i++) {
			var cell=BlockPos.containing(eye.lerp(target,i/128.));
			if (!p.equals(cell)) assertTrue(at(cell).isAir(),()->"Obstruction at "+cell+" looking at "+p);
		}
	}

	@Test void everyPlaceOnTheGoldReachesBothLensesAndTheSwitch() {
		for (int a : new int[]{-16,0}) for (int b : new int[]{-3104,-3088}) draw(a,b);
		assertEquals(new BlockPos(0,64,-3095),PAD);
		for (int x=-1;x<=1;x++) for (int z=-1;z<=1;z++) {
			var floor=PAD.offset(x,0,z);
			assertTrue(at(floor).is(Blocks.GOLD_BLOCK));
			walk(floor);
			assertTrue(at(floor.above(3)).isAir());
			var eye=Vec3.atBottomCenterOf(floor.above()).add(0,1.62,0);
			aim(eye,ORANGE);
			aim(eye,BLUE);
			aim(eye,LEVER);
		}
		// Approach from the Red road. Keep the diagonal crossing behind
		// Orange open, along with both adjacent village envoy pitches.
		for (int x=0;x<=ColourKingdom.HUB_X;x++) walk(PAD.south(2).east(x));
		for (int z=-3098;z<=-3093;z++) {
			for (int x=7;x<=9;x++) walk(new BlockPos(x,64,z));
			int i=(int)Math.round((ColourKingdom.HUB_Z-z)*.41421356);
			var lane=new BlockPos(ColourKingdom.HUB_X-i,65,z);
			assertTrue(at(lane).isAir() && at(lane.above()).isAir(),()->lane+" has "+at(lane)+" with "+at(lane.above())+" above");
		}
		for (int x : new int[]{-6,3}) walk(new BlockPos(x,64,-3087));
	}

	@Test void aSingleColdSwitchFeedsTwoOutwardLinesAcrossTheSeam() {
		draw(0,-3104);
		draw(-16,-3104);
		assertEquals(new BlockPos(0,65,-3097),LEVER);
		assertTrue(at(LEVER).is(Blocks.LEVER));
		assertEquals(AttachFace.FLOOR,at(LEVER).getValue(BlockStateProperties.ATTACH_FACE));
		assertEquals(Direction.NORTH,at(LEVER).getValue(BlockStateProperties.HORIZONTAL_FACING));
		assertFalse(at(LEVER).getValue(BlockStateProperties.POWERED));
		assertTrue(at(SIGNAL).is(Blocks.REDSTONE_LAMP) && !at(SIGNAL).getValue(BlockStateProperties.LIT));
		for (int s : new int[]{-1,1}) {
			var socket=s<0 ? ORANGE : BLUE;
			assertEquals(PAD.offset(3*s,2,0),socket);
			assertTrue(at(socket).is(s<0 ? Blocks.STAINED_GLASS.orange() : Blocks.STAINED_GLASS.lightBlue()));
			assertTrue(at(socket.below(2)).is(Blocks.IRON_BLOCK));
			var seat=at(socket.below());
			assertTrue(seat.is(Blocks.PISTON) && seat.getValue(BlockStateProperties.FACING)==Direction.UP);
			assertFalse(seat.getValue(BlockStateProperties.EXTENDED));
			for (int y=1;y<=12;y++) assertTrue(at(socket.above(y)).isAir());
			var dust=at(LEVER.offset(s,0,0));
			assertTrue(dust.is(Blocks.REDSTONE_WIRE) && dust.getValue(BlockStateProperties.POWER)==0);
			assertEquals(RedstoneSide.SIDE,dust.getValue(BlockStateProperties.EAST_REDSTONE));
			assertEquals(RedstoneSide.SIDE,dust.getValue(BlockStateProperties.WEST_REDSTONE));
			var relay=at(LEVER.offset(2*s,0,0));
			assertTrue(relay.is(Blocks.REPEATER) && !relay.getValue(BlockStateProperties.POWERED));
			assertEquals(s<0 ? Direction.EAST : Direction.WEST,relay.getValue(BlockStateProperties.HORIZONTAL_FACING));
			var lamp=LEVER.offset(3*s,0,0);
			assertTrue(at(lamp).is(Blocks.REDSTONE_LAMP) && !at(lamp).getValue(BlockStateProperties.LIT));
			assertTrue(at(lamp.south()).is(Blocks.COPPER_GRATE.waxed().exposed()));
		}
	}
}
