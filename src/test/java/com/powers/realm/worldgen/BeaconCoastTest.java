package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class BeaconCoastTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	// Reassemble the final chunks, including the ocean and all decoration.
	// A single pass through the coast path crosses 15 north/south seams.
	private final Map<BlockPos,BlockState[]> chunks = new HashMap<>();

	private BlockState[] read(BlockPos origin) {
		var result = new BlockState[64*256];
		int a = origin.getX(), b = origin.getZ();
		assertTrue(BeaconIsland.paint(new RealmLandscape(RealmAtlas.BETWEEN,a,b,(x,y,z,state) -> {
			if ((x&~15)!=a || (z&~15)!=b) fail("Escaped tile at "+x+", "+z);
			if (y>=48 && y<112) result[(y-48)*256+(x&15)*16+(z&15)] = state;
		},SEA_LANTERN)));
		return result;
	}

	private BlockState at(int x,int y,int z) {
		var tile = chunks.computeIfAbsent(new BlockPos(x&~15,0,z&~15),this::read);
		var state = tile[(y-48)*256+(x&15)*16+(z&15)];
		return state==null ? AIR.defaultBlockState() : state;
	}

	private BlockState at(BlockPos p) {
		return at(p.getX(),p.getY(),p.getZ());
	}

	private void headroom(int x,int y,int z) {
		var feet = new BlockPos(x,y,z);
		assertTrue(at(feet.below()).isSolidRender() || at(feet.below()).is(DIRT_PATH), feet::toString);
		assertTrue(at(feet).isAir() && at(feet.above()).isAir(), feet::toString);
	}

	@Test void summitPathWalksDownToTheBoatWithoutJumping() {
		var last = BeaconCoast.trailAt(-548);
		double[] floor = new double[3];
		for (int z=-548; z<=-326; z++) {
			var p = BeaconCoast.trailAt(z);
			assertEquals(z,p.getZ());
			assertTrue(Math.abs(last.getX()-p.getX())<=1,p::toString);
			for (int i=-1; i<=1; i++) {
				int x = p.getX()+i, y = p.getY();
				var base = at(x,y,z);
				assertTrue(base.is(DIRT_PATH) || base.is(COARSE_DIRT) || base.is(PACKED_MUD),p::toString);
				var step = at(x,y+1,z);
				boolean ramp = step.is(MUD_BRICK_SLAB) || step.is(SANDSTONE_SLAB);
				assertTrue(step.isAir() || ramp,p::toString);
				assertTrue(at(x,y+2,z).isAir() && at(x,y+3,z).isAir(),p::toString);
				double h = y+(ramp ? 1.5 : base.is(DIRT_PATH) ? 15/16. : 1);
				if (z > -548) assertTrue(Math.abs(h-floor[i+1])<=.6,p::toString);
				floor[i+1] = h;
			}
			last=p;
		}
		assertEquals(BeaconCoast.BEACH,last);
		for (int z=-322; z<=-300; z++) {
			assertTrue(at(1584,64,z).is(WATER));
			assertTrue(at(1584,65,z).isAir());
		}
		assertTrue(at(1625,70,-364).is(OAK_WOOD));
		var crown = at(1625,80,-364);
		assertTrue(crown.is(OAK_LEAVES) && crown.getValue(LeavesBlock.PERSISTENT));
	}

	@Test void twoRoutesThroughTheBridgeAndOneDryShelter() {
		for (int x=1542; x<=1590; x++) for (int z=-420; z<=-418; z++) headroom(x,69,z);
		for (int x=1563; x<=1569; x++) for (int z=-421; z<=-417; z++) {
			assertTrue(at(x,64,z).is(WATER));
			assertTrue(at(x,65,z).isAir() && at(x,66,z).isAir());
		}
		assertEquals(new BlockPos(1542,68,-424),BeaconCoast.SHELTER);
		for (int z=-440; z<=-420; z++) headroom(1542,69,z);
		for (int x=1531; x<=1552; x++) headroom(x,69,-436);
		for (int z=-440; z<=-436; z++) headroom(1552,69,z);
		for (int x=1525; x<=1559; x++) for (int z=-448; z<=-424; z++) {
			for (int y=77; y<=80; y++) assertTrue(at(x,y,z).isSolidRender());
		}
		for (int z : new int[]{-442,-438}) {
			assertEquals(BedPart.HEAD,at(1528,69,z).getValue(BlockStateProperties.BED_PART));
			assertEquals(BedPart.FOOT,at(1529,69,z).getValue(BlockStateProperties.BED_PART));
			assertTrue(at(1528,70,z).isAir() && at(1529,70,z).isAir());
		}
		assertTrue(at(BeaconShelter.EYE).is(CHISELED_COPPER.waxed().unaffected()));
		assertTrue(at(BeaconShelter.EYE.south()).isAir());
	}

	@Test void rescueShuttersTravelOverheadAndNeverCloseThePatientIn() {
		var lever = BeaconShelter.LEVER;
		assertTrue(at(lever).is(LEVER));
		assertEquals(Direction.SOUTH,at(lever).getValue(BlockStateProperties.HORIZONTAL_FACING));
		assertTrue(at(lever.north()).is(REDSTONE_LAMP));
		for (int i=1; i<=3; i++) assertTrue(at(lever.north(i).above(i)).is(REDSTONE_WIRE));
		var plate = BeaconShelter.PLATE;
		assertTrue(at(plate).is(STONE_PRESSURE_PLATE));
		assertTrue(at(plate.below()).is(REDSTONE_LAMP));
		assertTrue(at(plate.above()).isAir() && at(plate.above(2)).isAir());
		assertTrue(at(plate.above(3)).is(GLASS));
		for (int x=1549; x<=1555; x++) assertTrue(at(x,73,-440).is(REDSTONE_WIRE));
		for (int side : new int[]{-1,1}) {
			var piston = plate.offset(side*3,3,0);
			assertTrue(at(piston).is(STICKY_PISTON));
			assertEquals(side<0 ? Direction.EAST : Direction.WEST,at(piston).getValue(BlockStateProperties.FACING));
			assertTrue(at(piston.south()).is(REDSTONE_LAMP));
			assertTrue(at(plate.offset(side*2,3,0)).is(STAINED_GLASS.orange()));
			assertTrue(at(plate.offset(side,3,0)).isAir());
			for (int h=0; h<=2; h++) assertTrue(at(plate.offset(side,h,0)).isAir());
		}
	}

	@Test void sealedMoltenPocketsAndDescendingMine() {
		int lava = 0;
		for (int x=1626; x<=1684; x++) for (int z=-496; z<=-450; z++) {
			if (!at(x,52,z).is(LAVA)) continue;
			lava++;
			assertTrue(at(x,51,z).is(OBSIDIAN));
			for (var direction : Direction.Plane.HORIZONTAL) {
				var neighbour = at(x+direction.getStepX(),52,z+direction.getStepZ());
				assertTrue(neighbour.is(LAVA) || neighbour.isSolidRender());
			}
		}
		assertTrue(lava>=150);
		int[] gallery = {0,0,0,0,-1,-1,-1,0,1,2,3,4,5,5,6,6};
		for (int i=0; i<gallery.length; i++) headroom(1665+gallery[i],65-i/3,-508-i);
		assertTrue(at(1671,60,-524).is(TUFF));
		assertTrue(at(1643,93,-517).is(WOOL.orange()));
		assertTrue(at(1643,95,-517).is(WOOL.white()));
	}
}
