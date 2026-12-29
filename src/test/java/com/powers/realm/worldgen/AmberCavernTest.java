package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class AmberCavernTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private static final BlockPos ORIGIN=new BlockPos(872,0,-4572);
	private final Map<Long,BlockState[]> chunks=new HashMap<>();

	// Read the finished kingdom, including the harbour water and avenue overlays.
	private BlockState at(BlockPos cell) {
		int x=cell.getX()&~15,z=cell.getZ()&~15;
		var column=chunks.computeIfAbsent(((long)x<<32) | (z&0xffffffffL),key->{
			var chunk=new BlockState[256*128];
			new RealmLandscape(RealmAtlas.BETWEEN,x,z,StoneFinish.dress(RealmAtlas.BETWEEN,(a,y,b,state)->{
				if (a<x || b<z || a>=x+16 || b>=z+16) fail("Cavern escaped its chunk");
				if (y>=0 && y<128) chunk[(y<<8)+(b-z)*16+a-x]=state;
			}),Blocks.SEA_LANTERN).paint();
			return chunk;
		});
		var state=column[(cell.getY()<<8)+(cell.getZ()-z)*16+cell.getX()-x];
		return state==null ? Blocks.AIR.defaultBlockState() : state;
	}

	private void clear(BlockPos cell) {
		var s=at(cell);
		assertTrue(s.getCollisionShape(EmptyBlockGetter.INSTANCE,cell).isEmpty() && s.getFluidState().isEmpty(),
				()->"Obstruction at "+cell+" "+s);
	}

	private void path(int x,int y,int z) {
		var floor=ORIGIN.offset(x,y,z);
		assertTrue(at(floor).isFaceSturdy(EmptyBlockGetter.INSTANCE,floor,Direction.UP),
				()->"Missing path at "+floor+" "+at(floor));
		clear(floor.above());
		clear(floor.above(2));
	}

	private void step(int x,int y,int z,Direction up) {
		var pos=ORIGIN.offset(x,y,z);
		var tread=at(pos);
		assertTrue(tread.getBlock() instanceof StairBlock && tread.getValue(StairBlock.FACING)==up
				&& tread.getValue(StairBlock.HALF)==Half.BOTTOM,()->"Bad tread at "+pos+" "+tread);
		clear(pos.above());
		clear(pos.above(2));
		clear(pos.relative(up.getOpposite()).above(2));
	}

	@Test
	void bothSpansHaveHeadroomAndTheUndercroftHasAnExit() {
		for (int x=12;x<=23;x++) for (int z:new int[]{11,14}) path(x,45,z);
		for (int x=14;x<=22;x++) {
			path(x,37,12);
			for (int y=38;y<=46;y++) clear(ORIGIN.offset(x,y,12));
		}
		for (int y=38;y<=45;y++) {
			var p=ORIGIN.offset(13,y,12);
			assertTrue(at(p).is(Blocks.LADDER));
			assertTrue(at(p.west()).isFaceSturdy(EmptyBlockGetter.INSTANCE,p.west(),Direction.EAST));
		}
		path(12,45,12);
		for (int x=12;x<=23;x++) for (int z=0;z<=24;z++) {
			var base=ORIGIN.offset(x,35,z);
			assertTrue(at(base).is(Blocks.BEDROCK),()->"Exposed void at "+base);
			assertTrue(at(base.above()).isFaceSturdy(EmptyBlockGetter.INSTANCE,base.above(),Direction.UP));
		}
	}

	@Test
	void theRearLaneAndBothTravelDirectionsHaveAnUnbrokenDryRoute() {
		path(8,76,31);
		for (int i=0;i<12;i++) step(8,77+i,30-i,Direction.NORTH);
		for (int z=18;z>=13;z--) path(8,88,z);
		for (int x=7;x>=5;x--) path(x,88,13);
		for (int i=0;i<14;i++) step(4-i,88-i,13,Direction.EAST);
		for (int x=-10;x>=-12;x--) path(x,74,13);
		for (int z=12;z>=11;z--) path(-12,74,z);
		for (int i=0;i<19;i++) step(-12,74-i,10-i,Direction.SOUTH);
		for (int z=-9;z>=-11;z--) path(-12,55,z);
		for (int x=-11;x<=-9;x++) path(x,55,-11);
		for (int i=0;i<12;i++) step(-8+i,55-i,-11,Direction.WEST);
		for (int x=4;x<=9;x++) path(x,43,-11);
		for (int z=-12;z>=-21;z--) path(9,43,z);
		for (int z:new int[]{-21,11}) {
			step(10,44,z,Direction.EAST);
			step(11,45,z,Direction.EAST);
			for (int x=12;x<=25;x++) path(x,45,z);
		}
		for (int z=-20;z<=21;z++) path(25,45,z);
		for (int x=26;x<=70;x++) path(x,45,21);
		for (int x:new int[]{34,41}) {
			assertTrue(at(ORIGIN.offset(x,46,21)).is(Blocks.STONE_PRESSURE_PLATE));
			for (int z:new int[]{20,22}) assertTrue(at(ORIGIN.offset(x,45,z)).is(Blocks.REDSTONE_LAMP));
		}
		assertTrue(at(new BlockPos(943,45,-4551)).is(Blocks.LODESTONE));
		assertTrue(at(new BlockPos(943,46,-4551)).is(Blocks.STAINED_GLASS.orange()));
	}

	@Test
	void eachIslandHasHeadroomAndLavaCannotCrossTheChunkEdge() {
		for (int z=-10;z<=-3;z++) path(5,43,z);
		for (int x=0;x<=5;x++) path(x,43,-3);
		for (int x=0;x<=9;x++) path(x,43,11);
		for (int i=0;i<3;i++) for (int dx=0;dx<=1;dx++) for (int dz=0;dz<=1;dz++) {
			int x=(i==1?1:-1)+dx,z=4*i+dz;
			path(x,43,z);
			var tile=at(ORIGIN.offset(x,43,z));
			assertTrue(tile.is(Blocks.OBSIDIAN) || tile.is(Blocks.CRYING_OBSIDIAN));
		}
		for (int x:new int[]{-7,6}) {
			for (int z=1;z<=8;z++) path(x,41,z);
			step(x,42,9,Direction.SOUTH);
			step(x,43,10,Direction.SOUTH);
			path(x,43,11);
		}
		int sources=0;
		for (int x=-8;x<=7;x++) for (int z=-4;z<=11;z++) {
			var pos=ORIGIN.offset(x,40,z);
			if (!at(pos).is(Blocks.LAVA)) continue;
			sources++;
			for (var dir:Direction.values()) {
				if (dir==Direction.UP) continue;
				var adjacent=pos.relative(dir);
				assertEquals(864,adjacent.getX()&~15);
				assertEquals(-4576,adjacent.getZ()&~15);
				assertTrue(at(adjacent).is(Blocks.LAVA)
						|| at(adjacent).isFaceSturdy(EmptyBlockGetter.INSTANCE,adjacent,dir.getOpposite()),
						()->"Uncontained lava at "+pos+" towards "+dir);
			}
			assertTrue(at(ORIGIN.offset(x,35,z)).is(Blocks.BEDROCK));
		}
		assertTrue(sources>55);
	}

	@Test
	void aDoubleSealLooksIntoTheOriginalHarbourWithoutOpeningItsFloor() {
		int clear=0;
		for (int x=51;x<=61;x++) for (int z=15;z<=26;z++) {
			var base=ORIGIN.offset(x,59,z);
			for (int i=0;i<2;i++) {
				var cell=base.above(i);
				assertTrue(at(cell).isFaceSturdy(EmptyBlockGetter.INSTANCE,cell,Direction.UP)
						&& at(cell).getFluidState().isEmpty(),()->"Hole at "+cell);
			}
			for (int y=61;y<=68;y++) {
				var water=ORIGIN.offset(x,y,z);
				assertTrue(at(water).is(Blocks.WATER),()->"Harbour cut at "+water+" "+at(water));
			}
			if (at(base).is(Blocks.GLASS) && at(base.above()).is(Blocks.GLASS)) clear++;
		}
		assertTrue(clear>=80,"Patches hid the harbour");
	}
}
