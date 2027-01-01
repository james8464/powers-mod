package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import com.powers.realm.WatchPost;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** Check the assembled district, including terrain, the pass road and actual chunk seams. */
class NorthPassTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private final Map<BlockPos,BlockState> cells=new HashMap<>();

	@Test
	void rangeOakKeepsTheEntranceAndLastTargetClear() {
		visit(WatchPost.ACADEMY);
		assertTrue(at(89,23,-294).is(Blocks.OAK_LOG));
		assertTrue(at(89,22,-294).is(Blocks.MOSS_BLOCK));
		assertTrue(at(85,31,-293).is(Blocks.RED_POPLAR_LEAVES));
		for(int z=-296;z<=-293;z++) for(int x=85;x<=87;x++) {
			assertTrue(at(x,23,z)==null || at(x,23,z).is(Blocks.POPPY) || at(x,23,z).is(Blocks.FERN));
			assertNull(at(x,24,z));
		}
		assertTrue(at(81,24,-307).is(Blocks.TARGET));
	}

	@Test
	void chainLabHasTwoExitsAndOneBrokenChain() {
		visit(WatchPost.ACADEMY);
		for(int x=85;x<=88;x++) for(int z=-312;z<=-311;z++) {
			assertNull(at(x,11,z));
			assertNull(at(x,12,z));
		}
		for(int i=0;i<8;i++) {
			for(int z=-312;z<=-311;z++) {
				var stair=at(89+i,10-i,z);
				assertTrue(stair.is(Blocks.DARK_OAK_STAIRS));
				assertEquals(Direction.WEST,stair.getValue(BlockStateProperties.HORIZONTAL_FACING));
				for(int h=1;h<=3;h++) assertNull(at(89+i,10-i+h,z));
			}
			assertTrue(at(83,3+i,-320).is(Blocks.LADDER));
		}
		assertTrue(at(83,11,-320).is(Blocks.DARK_OAK_TRAPDOOR));
		assertTrue(at(85,3,-320).is(Blocks.IRON_DOOR));
		assertNull(at(91,5,-318));
		for(int[] offset:new int[][]{{2,0},{0,2},{0,-2}})
			assertTrue(at(93+offset[0],5,-318+offset[1]).is(Blocks.IRON_CHAIN));
	}

	@Test
	void returnStairDescendsUnderTheRangeWithoutClosingAnyLane() {
		visit(WatchPost.ACADEMY);
		for (int i=0;i<6;i++) {
			assertTrue(at(86,22-i,-298-i).is(Blocks.POLISHED_TUFF_STAIRS));
			assertTrue(at(83-i,16-i,-305).is(Blocks.POLISHED_TUFF_STAIRS));
			for (int h=1;h<=3;h++) {
				assertNull(at(86,22-i+h,-298-i));
				assertNull(at(83-i,16-i+h,-305));
			}
		}
		for(int x=72;x<=77;x++) assertNull(at(x,11,-305));
		for(int z=-318;z<=-305;z++) {
			assertNull(at(72,11,z));
			assertNull(at(72,12,z));
		}
		assertTrue(at(75,11,-318).is(Blocks.IRON_DOOR));
		assertTrue(at(79,11,-318).is(Blocks.LODESTONE));
		for (int x:new int[]{69,75,81}) assertTrue(at(x,24,-307).is(Blocks.TARGET));
	}

	@Test
	void theSignalSchoolConnectsTheLibraryCircuitBenchAndRelayWalk() {
		var walk=visit(WatchPost.ACADEMY);
		assertTrue(walk.contains(new BlockPos(79,22,-331)),"Access to the meadow lever");
		assertTrue(at(78,23,-331).is(Blocks.LEVER));
		for(int x : new int[]{75,73,71}) {
			assertTrue(at(x,23,-331).is(Blocks.REDSTONE_LAMP));
			assertTrue(at(x,23,-332).is(Blocks.NOTE_BLOCK));
			assertNull(at(x,24,-332),"Note block muffled");
			assertTrue(at(x+1,23,-331).is(Blocks.REPEATER));
			assertTrue(walk.contains(new BlockPos(x,22,-330)),"Circuit service path");
		}
		assertTrue(walk.contains(new BlockPos(72,22,-318)),"Reading tables");
		assertTrue(walk.contains(new BlockPos(67,30,-318)),"Stacks gallery");
		// Check both levels and the southern pier across the chunk boundary.
		assertTrue(at(84,36,-318).is(Blocks.STAINED_GLASS.white()));
		assertTrue(at(83,36,-318).is(Blocks.OCHRE_FROGLIGHT));
		assertTrue(at(84,27,-318).is(Blocks.STAINED_GLASS.red()));
		for(int side : new int[]{-1,1}) {
			assertTrue(at(84,36,-318+4*side).is(Blocks.STAINED_GLASS.orange()));
			assertTrue(at(84,27,-318+3*side).is(Blocks.STAINED_GLASS.white()));
			assertNull(at(85,36,-318+2*side),"Exterior beam hides the upper light");
			assertTrue(at(87,31,-318+6*side).is(Blocks.LANTERN));
			assertTrue(at(84,33,-318+4*side).is(Blocks.BOOKSHELF));
			assertTrue(walk.contains(new BlockPos(83,30,-318+4*side)),"Gallery aisle");
		}
		assertTrue(walk.contains(new BlockPos(61,54,-318)),"Relay walk");
		assertTrue(walk.contains(new BlockPos(71,54,-318)),"Treatment plate");
		assertTrue(walk.contains(new BlockPos(69,54,-318)),"Assistant");
		assertTrue(at(71,55,-318).is(Blocks.POLISHED_BLACKSTONE_PRESSURE_PLATE));
		assertTrue(at(69,55,-320).is(Blocks.CHISELED_COPPER.waxed().unaffected()));
		assertTrue(at(69,55,-322).is(Blocks.WATER_CAULDRON));
		assertEquals(3,at(69,55,-322).getValue(BlockStateProperties.LEVEL_CAULDRON));
		assertNull(at(69,57,-314),"Backrest covers window");
		assertTrue(walk.contains(new BlockPos(69,54,-321)),"Wash basin");
		assertTrue(walk.contains(new BlockPos(70,54,-316)),"Waiting bench");
		assertTrue(walk.contains(new BlockPos(74,54,-319)),"Night register");
		for(int x : new int[]{68,74}) {
			assertTrue(at(x,60,-318).is(Blocks.CHISELED_COPPER.waxed().unaffected()));
			for(int side : new int[]{-1,1})
				assertTrue(at(x,58,-318+side*2).is(Blocks.LANTERN));
		}
		assertTrue(walk.contains(new BlockPos(57,46,-314)),"No way out of the ward");
		assertTrue(at(58,47,-314).is(Blocks.POLISHED_BLACKSTONE_PRESSURE_PLATE));
		assertTrue(open(new BlockPos(58,48,-314)));
		for (int x=54;x<=57;x++) {
			assertTrue(at(x,47,-314).is(Blocks.REDSTONE_WIRE));
			assertTrue(walk.contains(new BlockPos(x,46,-314)),"Blocked indicator at "+x);
		}
		for (int x:new int[]{54,56}) assertTrue(at(x,46,-314).is(Blocks.REDSTONE_LAMP));
		for(int x=53;x<=57;x+=2) {
			assertTrue(walk.contains(new BlockPos(x,46,-318)),"Bench "+x);
			assertTrue(at(x,48,-319).is(Blocks.LEVER));
			assertTrue(at(x,48,-320).is(Blocks.REDSTONE_LAMP));
			assertTrue(at(x,48,-321).is(Blocks.REPEATER));
			assertTrue(at(x,48,-322).is(Blocks.REDSTONE_LAMP));
		}
	}

	@Test
	void aKeeperCanWalkToTheLoftFiveHiveFacesAndBothMillLandings() {
		var walk=visit(WatchPost.MILL);
		assertTrue(walk.contains(new BlockPos(29,21,-302)),"Cottage loft");
		assertTrue(walk.contains(new BlockPos(60,29,-321)),"Millstones");
		assertTrue(walk.contains(new BlockPos(60,45,-341)),"Hoist");
		assertTrue(walk.contains(new BlockPos(60,53,-325)),"Driving gear");
		int count=0;
		for(var e:cells.entrySet()) {
			var hive=e.getValue();
			if(!hive.is(Blocks.BEEHIVE)) continue;
			var pos=e.getKey();
			assertEquals(5,hive.getValue(BlockStateProperties.LEVEL_HONEY));
			assertTrue(cells.get(pos.below()).is(Blocks.CAMPFIRE));
			var face=pos.relative(hive.getValue(BlockStateProperties.HORIZONTAL_FACING));
			assertTrue(walk.contains(face.below()),"Blocked hive "+pos);
			count++;
		}
		assertEquals(5,count);
	}

	@Test
	void theSunBatteryLeavesAnAisleBetweenAllFourConsolesAndTheLiveCell() {
		var post=WatchPost.BATTERY;
		var walk=visit(post);
		for(int x:new int[]{-7,7}) for(int z:new int[]{-6,6}) {
			assertTrue(walk.contains(local(post,x,0,z-2*Integer.signum(z))));
			assertTrue(cells.get(local(post,x,2,z-1)).is(Blocks.DAYLIGHT_DETECTOR));
		}
		assertTrue(cells.get(local(post,0,14,0)).is(Blocks.OCHRE_FROGLIGHT));
	}

	@Test
	void theOakWardHasAnOpenUpperLandingAndRealWorkbenchBlocks() {
		var post=WatchPost.HOSPICE;
		var walk=visit(post);
		assertTrue(walk.contains(local(post,0,6,-5)),"Upper ward");
		assertTrue(cells.get(local(post,11,1,10)).is(Blocks.CHEST));
		assertTrue(cells.get(local(post,-18,2,6)).is(Blocks.BREWING_STAND));
		assertTrue(cells.get(local(post,15,1,-8)).is(Blocks.SMOKER));
	}

	@Test
	void thePierCrossesDeepWaterAllTheWayToTheEmptyBerth() {
		var post=WatchPost.ORCHID;
		var walk=visit(post);
		assertTrue(walk.contains(local(post,2,0,-5)),"Unmarked berth");
		assertTrue(cells.get(local(post,11,-1,2)).is(Blocks.WATER));
		for(int x:new int[]{-8,-6,-4,4,6,8}) assertTrue(cells.get(local(post,x,1,-3)).is(Blocks.BLUE_ORCHID));
		assertTrue(cells.get(local(post,-2,1,-6)).is(Blocks.BLUE_ORCHID));
		assertTrue(cells.get(local(post,2,0,-6)).is(Blocks.SEA_LANTERN));
	}

	@Test
	void aKeeperCanCrossTheSuspensionBridgeAndClimbOutOntoTheParapet() {
		var post=WatchPost.BEACON;
		var walk=visit(post);
		for(int x=-41;x<=-18;x++) assertTrue(walk.contains(local(post,x,0,33)));
		assertNull(cells.get(local(post,-29,-8,33)),"The bridge must span open air");
		for(int floor=1;floor<=4;floor++)
			assertTrue(walk.contains(local(post,1,8*floor,1)),"Lantern floor "+floor);
		assertTrue(walk.contains(local(post,0,32,10)),"Outer gallery");
	}

	@Test
	void bothTheCouncilLecternAndTheArchiveAreReachableWithoutClimbingALadder() {
		var post=WatchPost.COUNCIL;
		var walk=visit(post);
		assertTrue(cells.get(local(post,0,1,0)).is(Blocks.LECTERN));
		assertTrue(walk.contains(local(post,0,0,1)),"Council");
		assertTrue(walk.contains(local(post,17,8,3)),"East stair");
		assertTrue(walk.contains(local(post,0,8,-6)),"West gallery");
	}

	private static BlockPos local(WatchPost post,int x,int y,int z) {
		return new BlockPos(post.x+x,post.height+y,post.z+z);
	}

	private BlockState at(int x,int y,int z) {
		return cells.get(new BlockPos(x,y,z));
	}

	private Set<BlockPos> visit(WatchPost post) {
		ColourKingdom k=post.kingdom();
		int side=Integer.signum(post.x);
		int west=side>0?-8:-104,east=side>0?120:-8;
		for(int a=west;a<=east;a+=16) for(int b=-360;b<=-280;b+=16) {
			int tx=k.x()+a,tz=k.z()+b;
			new RealmLandscape(RealmAtlas.BETWEEN,tx,tz,(x,y,z,state)->{
				if (x<tx || x>=tx+16 || z<tz || z>=tz+16) fail("Neighbouring chunk write");
				if (y<64 || (x-k.x())*side<4 || z>k.z()-281) return;
				var key=new BlockPos(x-k.x(),y-64,z-k.z());
				if(state.isAir()) cells.remove(key);
				else cells.put(key,state);
			},Blocks.SEA_LANTERN).paint();
		}
		var unsupported=new java.util.ArrayList<BlockPos>();
		cells.forEach((pos,state)->{
			if (state.is(Blocks.LANTERN) || state.is(Blocks.SOUL_LANTERN)) {
				var support=state.getValue(BlockStateProperties.HANGING) ? pos.above() : pos.below();
				var face=state.getValue(BlockStateProperties.HANGING) ? Direction.DOWN : Direction.UP;
				var base=cells.get(support);
				if(base==null || !base.isFaceSturdy(EmptyBlockGetter.INSTANCE,support,face,
						net.minecraft.world.level.block.SupportType.CENTER)) unsupported.add(pos);
			}
		});
		assertTrue(unsupported.isEmpty(),post+" lanterns over air "+unsupported);
		var queue=new ArrayDeque<BlockPos>();
		var seen=new HashSet<BlockPos>();
		queue.add(new BlockPos(side*5,OuterWards.streetHeight(k.ordinal(),2,post.turn),-post.turn));
		while(!queue.isEmpty()) {
			var here=queue.removeFirst();
			if(!seen.add(here)) continue;
			for(var direction:Direction.Plane.HORIZONTAL) {
				var next=here.relative(direction);
				var up=cells.get(next.above());
				if (up!=null && up.getBlock() instanceof StairBlock && up.getValue(StairBlock.HALF)==Half.BOTTOM
						&& up.getValue(StairBlock.FACING)==direction) next=next.above();
				else {
					var floor=cells.get(next);
					if(floor==null || !floor.isFaceSturdy(EmptyBlockGetter.INSTANCE,next,Direction.UP)) continue;
				}
				if(open(next.above()) && open(next.above(2))) queue.add(next);
			}
		}
		var plate=post.plate.offset(-k.x(),-64,-k.z());
		assertTrue(seen.contains(plate),"Unreachable lore plate "+post.plate+" from "+post.turn);
		assertTrue(cells.get(plate).is(Blocks.CUT_COPPER.waxed().exposed()));
		assertNull(cells.get(plate.above()));
		return seen;
	}

	private boolean open(BlockPos p) {
		var state=cells.get(p);
		return state==null || state.getCollisionShape(EmptyBlockGetter.INSTANCE,p).isEmpty()
				|| state.is(Blocks.CARPET.white()) || state.is(Blocks.CARPET.green())
				|| state.is(Blocks.CARPET.red()) || state.is(Blocks.CARPET.orange());
	}
}
