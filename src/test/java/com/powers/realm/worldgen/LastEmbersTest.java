package com.powers.realm.worldgen;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.WoolCarpetBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import org.junit.jupiter.api.Test;

import static com.powers.realm.worldgen.ScarBasin.CENTRE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LastEmbersTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private static final BlockPos MASON=CENTRE.offset(35,0,-83);
	private static final BlockPos HALL=CENTRE.offset(-34,0,-83);
	private static final BlockPos HOME=CENTRE.offset(-83,0,34);
	private static final List<BlockPos> LOTS=List.of(MASON,HALL,HOME);

	private static Map<BlockPos,BlockState> paint(int offset) {
		var map=new HashMap<BlockPos,BlockState>();
		for (var origin:LOTS) {
			for (int i=((origin.getX()-14)&~15)-offset;i<=origin.getX()+14;i+=16)
				for (int j=((origin.getZ()-14)&~15)-offset;j<=origin.getZ()+14;j+=16) {
					int left=i, north=j;
					LastEmbers.paint(new RealmLandscape(RealmAtlas.BETWEEN,left,north,(x,y,z,state)->{
						assertTrue(x>=left && x<left+16 && z>=north && z<north+16,"Cross-chunk write");
						int dx=x-origin.getX(),dz=z-origin.getZ();
						assertTrue(y>=92 && dx*dx+dz*dz<=196,"Outside plot at "+x+","+y+","+z);
						assertTrue(state.getFluidState().isEmpty() && !state.is(Blocks.FIRE) && !state.is(Blocks.SOUL_FIRE));
						var pos=new BlockPos(x,y,z);
						if (state.isAir()) map.remove(pos);
						else map.put(pos,state);
					},Blocks.SEA_LANTERN));
				}
		}
		return map;
	}

	@Test void brokenEavesAndTheHangingWeightRemainAttachedAcrossSeams() {
		var build=paint(0);
		var shifted=paint(7);
		assertEquals(build.size(),shifted.size());
		var loose=new HashSet<>(build.keySet());
		var attached=new ArrayDeque<BlockPos>();
		build.forEach((pos,state)->{
			assertEquals(state,shifted.get(pos),pos::toString);
			if (pos.getY()<=93) {
				attached.add(pos);
				loose.remove(pos);
			}
		});
		while (!attached.isEmpty()) {
			var pos=attached.remove();
			for (var direction:Direction.values()) {
				var next=pos.relative(direction);
				if (loose.remove(next)) attached.add(next);
			}
		}
		assertTrue(loose.isEmpty(),()->"Floating fragment "+loose.iterator().next());
	}

	// Walk the installed terrain too. A rim tree, portal or fragment must not grow through a doorway.
	private final Map<BlockPos,BlockState> scene=new HashMap<>();
	private final HashSet<BlockPos> chunks=new HashSet<>();

	private BlockState at(BlockPos pos) {
		int left=pos.getX()&~15,north=pos.getZ()&~15;
		if (chunks.add(new BlockPos(left,0,north))) {
			new RealmLandscape(RealmAtlas.BETWEEN,left,north,(x,y,z,state)->{
				if (y<92) return;
				var cell=new BlockPos(x,y,z);
				if (state.isAir()) scene.remove(cell);
				else scene.put(cell,state);
			},Blocks.SEA_LANTERN).paint();
		}
		return scene.getOrDefault(pos,Blocks.AIR.defaultBlockState());
	}

	private void walk(BlockPos floor) {
		var feet=at(floor.above());
		assertTrue(at(floor).isSolidRender() && (feet.isAir() || feet.getBlock() instanceof WoolCarpetBlock)
				&& at(floor.above(2)).isAir(),()->"Blocked at "+floor+" by "+feet);
	}

	@Test void fourWaysThroughTheStoneAndOneWayThroughTheHall() {
		for (int x=-8;x<=8;x++) walk(MASON.east(x));
		for (int z=-5;z<=10;z++) {
			walk(MASON.south(z));
			walk(HALL.south(z));
		}
		assertEquals(at(HALL.south()),at(MASON));
		assertTrue(at(MASON).is(Blocks.CHISELED_COPPER.waxed().weathered()));
		assertTrue(at(MASON.offset(-1,40,1)).is(Blocks.BLACKSTONE));
		for (int z=2;z<=5;z++) assertTrue(at(MASON.offset(-1,40,z)).isAir());
		assertTrue(at(MASON.offset(8,17,6)).is(Blocks.IRON_CHAIN));
		assertTrue(at(MASON.offset(-10,41,3)).getLightEmission()>0);
		for (int y=3;y<=5;y++) assertTrue(at(HALL.offset(-5,y,6)).isAir());
		assertTrue(at(HALL.offset(-6,1,-6)).is(Blocks.STONECUTTER));
	}

	@Test void theThreeSpursLeadPastTheNewWorkAreas() {
		for (int i=11;i<=17;i++) {
			walk(MASON.offset(-4,0,i));
			walk(HALL.offset(4,0,i));
			walk(HOME.offset(i,0,-4));
		}
		assertTrue(at(MASON.offset(8,0,6)).is(Blocks.CHISELED_COPPER.waxed().weathered()));
		walk(MASON.offset(8,0,6));
		assertTrue(at(HALL.offset(11,2,2)).is(Blocks.STONECUTTER));
		walk(HALL.offset(11,0,3));
		assertTrue(at(HOME.offset(5,2,10)).is(Blocks.WHITE_TULIP));
		assertTrue(at(HOME.offset(9,1,-8)).is(Blocks.GRINDSTONE));
		walk(HOME.offset(6,0,6));
	}

	@Test void theCottageFacesTheCraterAndSheltersTheWholeRoom() {
		var sill=HOME.offset(5,0,-1);
		var door=at(sill.above());
		assertTrue(door.is(Blocks.SPRUCE_DOOR) && door.getValue(DoorBlock.FACING)==Direction.EAST);
		assertEquals(door.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER),at(sill.above(2)));
		for (int x=-2;x<=10;x++) if (x!=5) walk(HOME.offset(x,0,-1));
		for (int z=-9;z<=-1;z++) walk(HOME.offset(1,0,z));
		var bed=at(HOME.offset(-4,1,-2));
		assertTrue(bed.is(Blocks.BED.orange()) && bed.getValue(BlockStateProperties.HORIZONTAL_FACING)==Direction.WEST
				&& bed.getValue(BlockStateProperties.BED_PART)==BedPart.HEAD);
		assertEquals(bed.setValue(BlockStateProperties.BED_PART,BedPart.FOOT),at(HOME.offset(-3,1,-2)));
		for (int x=-4;x<=4;x++) for (int z=-3;z<=5;z++) {
			int y=16;
			while (y>=6 && at(HOME.offset(x,y,z)).isAir()) y--;
			assertTrue(y>=6,"Missing roof at "+x+","+z);
		}
	}
}
