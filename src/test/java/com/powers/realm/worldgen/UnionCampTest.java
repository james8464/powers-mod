package com.powers.realm.worldgen;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BedPart;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class UnionCampTest {
	private static final BlockPos CITY=new BlockPos(-2304,84,2112);
	private static final BlockPos POOL=CITY.offset(-88,0,-43);
	private static Map<BlockPos,BlockState> camp;

	@BeforeAll static void assemble() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		camp=draw(-112,-80);
	}

	private static Map<BlockPos,BlockState> draw(int west,int north) {
		var map=new HashMap<BlockPos,BlockState>();
		for (int a=west;a<=-52;a+=16) for (int b=north;b<=-12;b+=16) {
			int left=a,top=b;
			UnionCamp.paint(new KingdomCanvas(6,left,top,(x,y,z,state)->{
				if (((x-left|z-top)>>>4)!=0) fail("Left chunk");
				if (x< -112 || x> -52 || z< -72 || z> -12 || x*x+z*z>=138*138 || y< -2 || y>26)
					fail("Outside camp at "+new BlockPos(x,y,z));
				map.put(CITY.offset(x,y,z),state);
			}));
		}
		return map;
	}

	private static BlockState at(BlockPos pos) {
		var state=camp.get(pos);
		if (state!=null) return state;
		return pos.getY()==84 ? Blocks.GRASS_BLOCK.defaultBlockState() : Blocks.AIR.defaultBlockState();
	}

	private static void walk(BlockPos pos) {
		assertTrue(at(pos).isSolidRender(),()->"Missing platform at "+pos);
		for (int i=1;i<=3;i++) if (!at(pos.above(i)).isAir()) fail("Blocked at "+pos.above(i));
	}

	@Test void sealedPoolAndIndependentChunkCuts() {
		assertEquals(camp,draw(-121,-76));
		int wet=0;
		for (var e:camp.entrySet()) if (!e.getValue().getFluidState().isEmpty()) {
			wet++;
			assertTrue(e.getValue().is(Blocks.WATER));
			for (var d:Direction.values()) {
				if (d==Direction.UP) continue;
				var neighbour=camp.get(e.getKey().relative(d));
				assertTrue(neighbour!=null && (neighbour.is(Blocks.WATER) || neighbour.isSolidRender()),
						()->"Leaking at "+e.getKey()+" toward "+d);
			}
		}
		assertTrue(wet>600);
	}

	@Test void reachBothMarkersFromTheirPhysicalApproaches() {
		assertEquals(CITY.offset(-66,1,-44),UnionCamp.BOOK);
		assertTrue(at(UnionCamp.BOOK).is(Blocks.CARTOGRAPHY_TABLE));
		assertTrue(at(UnionCamp.BOOK.above()).isAir());
		for (int x=-52;x>=-66;x--) walk(CITY.offset(x,0,-24));
		for (int z=-24;z>=-43;z--) walk(CITY.offset(-66,0,z));
		for (int z=-12;z>=-35;z--) walk(CITY.offset(-88,0,z));
		assertEquals(POOL.above(18),UnionCamp.BELL);
		assertTrue(at(UnionCamp.BELL).is(Blocks.BELL));
		assertTrue(at(UnionCamp.BELL.below()).is(Blocks.CHISELED_POLISHED_BLACKSTONE));
		assertEquals(1,camp.values().stream().filter(s->s.is(Blocks.BELL)).count());
	}

	@Test void rotatedFieldHospitalHasMatchedBedsAndAnOpenAisle() {
		for (int z:new int[]{-21,-25}) {
			var foot=CITY.offset(-104,1,z);
			var head=foot.west();
			assertTrue(at(foot).is(Blocks.BED.green()));
			assertTrue(at(head).is(Blocks.BED.green()));
			assertEquals(BedPart.FOOT,at(foot).getValue(BlockStateProperties.BED_PART));
			assertEquals(BedPart.HEAD,at(head).getValue(BlockStateProperties.BED_PART));
			for (var end:new BlockPos[]{foot,head}) {
				assertEquals(Direction.WEST,at(end).getValue(BlockStateProperties.HORIZONTAL_FACING));
				assertTrue(at(end.above()).isAir());
			}
		}
		for (int x=-106;x<=-98;x++) for (int y=2;y<=3;y++) assertTrue(at(CITY.offset(x,y,-23)).isAir());
		assertTrue(at(CITY.offset(-104,1,-23)).isAir());
		assertTrue(at(CITY.offset(-104,0,-23)).is(Blocks.SPRUCE_PLANKS));
		assertTrue(at(CITY.offset(-108,1,-58)).is(Blocks.BLAST_FURNACE));
	}

	@Test void allThreeFiringLanesAreClearAndSignalIndependently() {
		for (int lane=-1;lane<=1;lane++) {
			var target=CITY.offset(-88+5*lane,lane==0?3:2,-68);
			assertTrue(at(target).is(Blocks.TARGET));
			assertTrue(at(target.above()).is(Blocks.REDSTONE_LAMP));
			assertTrue(!at(target.above()).getValue(BlockStateProperties.LIT));
			for (int step=1;step<=5;step++) assertTrue(at(target.south(step)).isAir());
		}
	}

	@Test void sixSingleGapJumpsBetweenThreeProtectedLadders() {
		ladder(0,7,1,5,Direction.SOUTH);
		for (int x=0;x>=-2;x--) walk(POOL.offset(x,5,5));
		jump(-2,5,5,Direction.WEST);
		jump(-4,6,4,Direction.NORTH);
		jump(-4,7,1,Direction.NORTH);
		walk(POOL.offset(-5,8,-1));
		ladder(-5,-3,9,12,Direction.SOUTH);
		walk(POOL.offset(-4,12,-4));
		jump(-3,12,-4,Direction.EAST);
		jump(0,13,-4,Direction.EAST);
		jump(3,14,-4,Direction.EAST);
		walk(POOL.offset(5,15,-3));
		ladder(5,-1,16,17,Direction.NORTH);
		for (int x=5;x>=0;x--) walk(POOL.offset(x,17,1));
		walk(POOL.offset(5,17,2));
		for (int z=3;z<=8;z++) poolBelow(POOL.offset(5,17,z));
	}

	private static void ladder(int x,int z,int low,int high,Direction face) {
		walk(POOL.offset(x,low-1,z).relative(face));
		walk(POOL.offset(x,high,z).relative(face.getOpposite()));
		for (int y=low;y<=high;y++) {
			var pos=POOL.offset(x,y,z);
			assertTrue(at(pos).is(Blocks.LADDER));
			assertEquals(face,at(pos).getValue(BlockStateProperties.HORIZONTAL_FACING));
			assertTrue(at(pos.relative(face.getOpposite())).isSolidRender());
		}
		for (int y=high+1;y<=high+3;y++) assertTrue(at(POOL.offset(x,y,z)).isAir());
	}

	private static void jump(int x,int y,int z,Direction toward) {
		var launch=POOL.offset(x,y,z);
		walk(launch);
		walk(launch.relative(toward,2).above());
		assertTrue(at(launch.above(4)).isAir());
		poolBelow(launch.relative(toward).above(4));
	}

	private static void poolBelow(BlockPos pos) {
		for (int y=pos.getY()-POOL.getY();y>0;y--)
			assertTrue(at(pos.atY(POOL.getY()+y)).isAir(),()->"Obstruction below "+pos);
		assertTrue(at(pos.atY(84)).is(Blocks.WATER) && at(pos.atY(83)).is(Blocks.WATER));
	}
}
