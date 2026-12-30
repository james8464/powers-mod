package com.powers.realm.worldgen;

import com.powers.StillMirrorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.function.IntFunction;

import static com.powers.realm.worldgen.BeaconIsland.*;
import static org.junit.jupiter.api.Assertions.*;

class BeaconIslandTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	// Read the final block after terrain, trees and roads. These surveys cross
	// chunk boundaries deliberately, including negative Z on the north walk.
	private static final class Survey {
		final int x0,z0,width,depth;
		final BlockState[] tiles;

		Survey(int x0,int z0,int width,int depth) {
			this.x0=x0;
			this.z0=z0;
			this.width=width;
			this.depth=depth;
			tiles=new BlockState[width*depth*64];
			for (int x=x0&~15;x<x0+width;x+=16) for (int z=z0&~15;z<z0+depth;z+=16) read(x,z);
		}

		private int index(int x,int y,int z) { return ((z-z0)*width+x-x0)*64+y-48; }

		private void read(int a,int b) {
			assertTrue(BeaconIsland.paint(new RealmLandscape(RealmAtlas.BETWEEN,a,b,(x,y,z,state)->{
				if ((x&~15)!=a || (z&~15)!=b) fail("Write outside the owning chunk at "+x+","+y+","+z);
				if (x<x0 || x>=x0+width || z<z0 || z>=z0+depth || y<48 || y>111) return;
				tiles[index(x,y,z)]=state;
			},Blocks.SEA_LANTERN)));
		}

		BlockState at(int x,int y,int z) {
			var value=tiles[index(x,y,z)];
			return value==null?Blocks.AIR.defaultBlockState():value;
		}

		void walk(int start,int end,IntFunction<BlockPos> route,Direction forward,boolean leaves) {
			var last=route.apply(start);
			for (int i=start;i<=end;i++) {
				var p=route.apply(i);
				assertTrue(Math.abs(p.getY()-last.getY())<=1 && Math.abs(p.getX()-last.getX())<=2
						&& Math.abs(p.getZ()-last.getZ())<=2,p::toString);
				if (!leaves && p.getY()!=last.getY()) {
					var high=p.getY()>last.getY()?p:last;
					var step=at(high.getX(),high.getY(),high.getZ());
					assertInstanceOf(StairBlock.class,step.getBlock());
					assertEquals(forward,step.getValue(StairBlock.FACING));
				}
				for (int j=-1;j<=1;j++) {
					int x=p.getX()+(forward==Direction.SOUTH?j:0);
					int z=p.getZ()+(forward==Direction.SOUTH?0:j);
					var floor=at(x,p.getY(),z);
					assertTrue(!floor.isAir() && floor.getFluidState().isEmpty(),p::toString);
					if (leaves) assertTrue(floor.is(Blocks.OAK_LOG) || floor.getBlock() instanceof LeavesBlock,p::toString);
					for (int h=1;h<=3;h++) assertTrue(at(x,p.getY()+h,z).isAir(),p::toString);
				}
				last=p;
			}
		}
	}

	@Test void boatLaneLookoutAndLitWalkMeetTheGate() {
		var q=new Survey(1575,-299,50,255);
		assertEquals(new BlockPos(1584,65,-177),DOCK);
		assertEquals(DOCK,trail(-177));
		assertEquals(GATE,trail(-45));
		assertTrue(q.at(1584,65,-177).is(Blocks.DARK_OAK_PLANKS));
		for (int x=1582;x<=1586;x++) for (int z=-299;z<=-180;z++) {
			for (int y=62;y<=64;y++) assertTrue(q.at(x,y,z).getFluidState().isSourceOfType(Fluids.WATER));
			assertTrue(q.at(x,65,z).isAir());
		}
		q.walk(-177,-45,BeaconIsland::trail,Direction.SOUTH,false);
		// The glowing arch needs to be visible from the lookout. Sample
		// the player's sight line to a point six blocks above the gate.
		for (int i=0;i<528;i++) {
			double t=i/528.;
			int x=(int)Math.floor(1584.5+24*t),z=(int)Math.floor(-176.5+132*t);
			int y=(int)Math.floor(67.62+(92-67.62)*t);
			if (!q.at(x,y,z).isAir()) fail("Gate hidden at "+x+","+y+","+z);
		}
		int lamps=0;
		for (var block:q.tiles) if (block!=null && block.is(Blocks.LANTERN)) lamps++;
		assertTrue(lamps>=13);
	}

	@Test void southWatchPassesUnderAClimbFromTheWater() {
		var s=new Survey(1632,61,152,60);
		assertEquals(HINGE,patrol(1635));
		s.walk(1635,1748,BeaconIsland::patrol,Direction.WEST,false);
		s.walk(1661,1776,BeaconIsland::bough,Direction.WEST,true);
		assertEquals(new BlockPos(1776,64,98),bough(1776));
		assertTrue(s.at(1777,64,98).getFluidState().isSource());
		var high=bough(1717);
		var low=patrol(1717);
		assertTrue(Math.abs(high.getZ()-low.getZ())<=1 && high.getY()-low.getY()>=12);
	}

	@Test void eastInletHasADeepGrassBedAndASolidTunnelFace() {
		var s=new Survey(1770,26,29,14);
		int grass=0;
		for (int z=28;z<=36;z++) {
			for (int x=1770;x<=1784;x++) for (int y=57;y<=62;y++) assertTrue(s.at(x,y,z).isSolidRender());
			for (int x=1785;x<=1796;x++) {
				for (int y=58;y<=64;y++) assertTrue(s.at(x,y,z).getFluidState().isSource());
				if (s.at(x,57,z).is(Blocks.SEAGRASS) || s.at(x,58,z).is(Blocks.SEAGRASS)) grass++;
			}
		}
		assertTrue(grass>50);
	}

	@Test void theIntakeOpensOntoBothLedgesAndClimbsAllTheWayToTheLab() {
		var s=new Survey(1645,27,152,21);
		assertEquals(new BlockPos(1784,62,32),BeaconSewer.MOUTH);
		assertEquals(new BlockPos(1646,86,42),BeaconSewer.EXIT);
		for (int x=1681;x<=1784;x++) for (int z=30;z<=34;z++) {
			assertTrue(s.at(x,62,z).isSolidRender());
			for (int y=63;y<=64;y++) assertTrue(s.at(x,y,z).getFluidState().isSourceOfType(Fluids.WATER));
			if (x>=1783) assertTrue(s.at(x,65,z).isSolidRender());
			else for (int y=65;y<=66;y++) assertTrue(s.at(x,y,z).isAir());
		}
		for (int z=32;z<=42;z++) for (int x=1679;x<=1683;x++) {
			assertTrue(s.at(x,64,z).is(Blocks.WATER));
			assertTrue(s.at(x,65,z).isAir());
		}
		// Enter on either bank and round the elbow in both directions.
		for (int x=1678;x<=1782;x++) dry(s,x,29);
		for (int x=1684;x<=1782;x++) dry(s,x,35);
		for (int z=29;z<=42;z++) dry(s,1678,z);
		for (int z=35;z<=45;z++) dry(s,1684,z);
		for (int x=1672;x<=1684;x++) dry(s,x,45);
		for (int z=42;z<=45;z++) dry(s,1676,z);
		s.walk(1646,1676,BeaconSewer::stair,Direction.WEST,false);
		for (int x=1650;x<=1671;x++) for (int z=40;z<=44;z++) {
			int y=BeaconSewer.stair(x).getY();
			assertTrue(s.at(x,y-1,z).isSolidRender());
			assertEquals(Direction.WEST,s.at(x,y,z).getValue(StairBlock.FACING));
			assertTrue(s.at(x,y+1,z).isAir() && s.at(x,y+2,z).isAir());
		}
		assertTrue(s.at(1646,86,42).is(Blocks.CHISELED_STONE_BRICKS));
		for (int x=1650;x<=1654;x++) for (int z=39;z<=45;z++) {
			if (x!=1654 && z!=39 && z!=45) continue;
			assertTrue(s.at(x,86,z).isSolidRender() && !s.at(x,87,z).isAir());
		}
		int torches=0;
		for (int x=1646;x<=1784;x++) for (int y=65;y<=85;y++) for (int z=28;z<=46;z++) {
			var state=s.at(x,y,z);
			if (!state.is(Blocks.WALL_TORCH)) continue;
			var wall=state.getValue(BlockStateProperties.HORIZONTAL_FACING).getOpposite();
			assertTrue(s.at(x+wall.getStepX(),y,z+wall.getStepZ()).isSolidRender());
			torches++;
		}
		assertTrue(torches>=24);
	}

	private static void dry(Survey s,int x,int z) {
		assertTrue(s.at(x,64,z).isSolidRender());
		assertTrue(s.at(x,65,z).isAir() && s.at(x,66,z).isAir());
	}

	@Test void laboratoryPadIsClearOutsideTheTrimmedHatch() {
		var s=new Survey(1547,-45,123,107);
		for (int x=1547;x<=1669;x++) for (int z=-45;z<=61;z++) {
			if (x>=1645 && x<=1654 && z>=39 && z<=45) continue;
			assertTrue(s.at(x,86,z).is(Blocks.GRASS_BLOCK));
			for (int y=87;y<=111;y++) if (!s.at(x,y,z).isAir()) fail("Tree in laboratory at "+x+","+y+","+z);
		}
	}

	@Test void allBranchesConnectToSoilEvenAcrossChunkBoundaries() {
		var wood=new HashSet<BlockPos>();
		var open=new ArrayDeque<BlockPos>();
		for (int x=1392;x<=1808;x+=16) for (int z=-192;z<=192;z+=16) {
			BeaconOaks.paint(new RealmLandscape(RealmAtlas.BETWEEN,x,z,(a,y,b,state)->{
				var p=new BlockPos(a,y,b);
				if (state.getBlock() instanceof LeavesBlock) assertTrue(state.getValue(LeavesBlock.PERSISTENT));
				if (wood.add(p) && y<=surface(a,b)+1) open.add(p);
			},Blocks.SEA_LANTERN));
		}
		assertTrue(wood.size()>100_000);
		var steps=Direction.values();
		while (!open.isEmpty()) {
			var p=open.removeFirst();
			if (!wood.remove(p)) continue;
			for (var d:steps) {
				var n=p.relative(d);
				if (wood.contains(n)) open.addLast(n);
			}
		}
		if (!wood.isEmpty()) fail("Disconnected crown at "+wood.iterator().next());
	}

	@Test void sealedBayFadesBackToTheOldMirror() {
		assertEquals(1,weight(1608.5,-230.5));
		assertEquals(0,weight(1968.5,8.5));
		assertFalse(BeaconIsland.paint(new RealmLandscape(RealmAtlas.BETWEEN,1984,0,
				(x,y,z,state)->fail("Out of bounds"),Blocks.SEA_LANTERN)));
		assertFalse(BeaconIsland.paint(new RealmLandscape(RealmAtlas.LIGHT,1600,0,
				(x,y,z,state)->fail("Wrong realm"),Blocks.SEA_LANTERN)));
		var s=new Survey(1856,-96,112,96);
		for (int z=-95;z< -1;z++) {
			assertTrue(s.at(1856,64,z).is(Blocks.WATER));
			assertTrue(s.at(1967,64,z).is(StillMirrorBlock.surface().getBlock()));
			for (int x=1857;x<1967;x++) {
				if (!s.at(x,64,z).is(Blocks.WATER)) continue;
				for (int y=56;y<=64;y++) {
					if (!s.at(x,y,z).is(Blocks.WATER)) continue;
					if (s.at(x+1,y,z).isAir() || s.at(x-1,y,z).isAir() ||
							s.at(x,y,z-1).isAir() || s.at(x,y,z+1).isAir()) fail("Open water edge");
				}
			}
		}
	}
}
