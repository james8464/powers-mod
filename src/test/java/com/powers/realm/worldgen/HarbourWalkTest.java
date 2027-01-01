package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** Walk the finished structures with two blocks of headroom and no jumping. */
class HarbourWalkTest {
	static {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}
	private final Map<BlockPos,BlockState> cells=new HashMap<>();

	@Test
	void boardTheFerryAndReachEveryDeckFromTheSamePlank() {
		for (int x=-40;x<48;x+=16) for (int z=-40;z<12;z+=16) {
			var tile=new KingdomCanvas(2,x,z,(a,y,b,state)->{
				if (y>=100) cells.put(new BlockPos(a,y,b),state);
			});
			SkyFerry.paint(tile);
		}
		var seen=walk(new BlockPos(18,100,-5));
		assertTrue(seen.contains(new BlockPos(18,100,-13)),"Entrance");
		assertTrue(seen.contains(new BlockPos(25,137,-18)),()->"Top gallery. Reached "+top(seen));
		assertTrue(seen.contains(new BlockPos(-10,106,-14)),"Pilot's loft");
		assertTrue(seen.contains(new BlockPos(33,100,-9)),"Galley");
	}

	@Test
	void hubLodgesEachHaveAFrontDoorAndClearStairs() {
		int[][] homes={{14,-71,0,6,5},{71,-15,1,7,0},{71,13,1,5,5},{14,71,2,6,5},
				{-71,14,3,6,0},{-71,-14,3,6,5},{-14,-71,0,5,0},{-13,71,2,5,0}};
		for (var h:homes) {
			cells.clear();
			for (int x=-10;x<=10;x++) for (int z=-10;z<=10;z++)
				cells.put(new BlockPos(h[0]+x,0,h[1]+z),Blocks.GRASS_BLOCK.defaultBlockState());
			for (int x=h[0]-11;x<h[0]+11;x+=16) for (int z=h[1]-11;z<h[1]+11;z+=16)
				PrismCourt.paint(new KingdomCanvas(2,x,z,(u,y,v,state)->{
					if (Math.abs(u-h[0])<=10 && Math.abs(v-h[1])<=10) cells.put(new BlockPos(u,y,v),state);
				}).finished());
			Direction forward=Direction.SOUTH;
			for (int i=0;i<h[2];i++) forward=forward.getClockWise();
			var centre=new BlockPos(h[0],0,h[1]);
			var seen=walk(centre.relative(forward,h[3]+3));
			assertTrue(seen.contains(centre.relative(forward,2)),"Blocked entry at "+centre);
			if (h[4]>0) assertTrue(seen.contains(centre.above(h[4])),"Blocked loft at "+centre+" reached "+top(seen));
		}
	}

	@Test
	void theCompassAndReturnsAreCompleteAcrossChunkEdges() {
		var silhouettes=new HashSet<Set<BlockPos>>();
		for (var kingdom:ColourKingdom.ALL) {
			int x=kingdom.markerX(),z=kingdom.markerZ();
			PrismCourt.paint(new KingdomCanvas(2,x,z,(u,y,v,s)->cells.put(new BlockPos(u,y,v),s)));
			assertTrue(cells.get(new BlockPos(x,0,z)).is(Blocks.CUT_COPPER.waxed().exposed()));
			cells.clear();
			for (int a=-24;a<=8;a+=16) for (int b=-8;b<=8;b+=16) {
				var tile=new KingdomCanvas(kingdom.ordinal(),a,b,(u,y,v,s)->cells.put(new BlockPos(u,y,v),s));
				PrismCourt.gate(tile,0,0);
			}
			assertTrue(cells.get(BlockPos.ZERO).is(Blocks.LODESTONE));
			var outline=new HashSet<BlockPos>();
			for (var p:cells.keySet()) {
				if (p.getY()>14) outline.add(p);
				if (p.getY()>=1 && p.getY()<=3 && Math.abs(p.getX())<=4 && p.getZ()!=2)
					assertTrue(open(p),kingdom+" obstructed path "+p);
			}
			assertTrue(outline.size()>70 && silhouettes.add(outline),kingdom.title());
		}
	}

	@Test
	void walkFromEachWoodlandApproachToItsSignal() {
		for(var tower:WoodWatch.values()) {
			cells.clear();
			int x=tower.x,z=tower.z,y=tower.y;
			for(int a=x-12;a<=x+12;a++) for(int b=z-12;b<=z+12;b++)
				cells.put(new BlockPos(a,ScarletWood.grade(a,b),b),Blocks.GRASS_BLOCK.defaultBlockState());
			for(int a=x-12;a<=x+12;a+=16) for(int b=z-12;b<=z+12;b+=16)
				WoodWatch.build(new KingdomCanvas(0,a,b,(u,h,v,s)->cells.put(new BlockPos(u,h,v),s)));
			int dir=z>0?-1:1;
			var bottom=walk(new BlockPos(x,y,z+dir*10));
			var upper=bottom;
			if (tower==WoodWatch.MILL) {
				var ladder=new BlockPos(x-3,y,z+1);
				assertTrue(bottom.contains(ladder.east()),"Access to mill ladder");
				for(int h=1;h<=24;h++) assertTrue(cells.get(ladder.above(h)).is(Blocks.LADDER));
				upper=walk(ladder.above(24).east());
			}
			var goal=new BlockPos(x,tower.deck,z+dir);
			assertTrue(upper.contains(goal),tower+" reached only "+top(upper));
			assertTrue(cells.get(new BlockPos(x,tower.deck+2,z)).is(Blocks.LEVER));
		}
	}

	@Test
	void bothLiftStopsHaveAServiceExitAndTheBridgeReachesBothMachines() {
		for (int x=-16;x<16;x+=16) for(int z=-112;z< -16;z+=16) {
			var tile=new KingdomCanvas(0,x,z,(a,y,b,state)->cells.put(new BlockPos(a,y,b),state));
			ScarletLift.paint(tile);
			ScarletEngine.paint(tile);
		}
		for(int h:new int[]{14,83}) {
			var stop=new BlockPos(0,h,-32);
			assertTrue(cells.get(stop).is(Blocks.LODESTONE));
			var access=walk(stop);
			assertTrue(access.contains(stop.west(3)),"Ladder blocked on floor "+h);
			if(h==83) assertTrue(access.contains(stop.south(7)),"Front arch");
			else {
				assertTrue(access.contains(new BlockPos(3,14,-45)),"Scanner");
				assertTrue(access.contains(new BlockPos(-8,14,-90)),"Restart switch");
				assertTrue(access.contains(new BlockPos(-8,14,-86)),"Breaker");
				assertTrue(access.contains(new BlockPos(8,14,-88)),"Emergency winding bench");
			}
		}
		for(int h=15;h<=83;h++) assertTrue(cells.get(new BlockPos(-4,h,-32)).is(Blocks.LADDER));
	}

	private static int top(Set<BlockPos> seen) {
		return seen.stream().mapToInt(BlockPos::getY).max().orElse(-1);
	}

	private Set<BlockPos> walk(BlockPos origin) {
		var reached=new HashSet<BlockPos>();
		var queue=new ArrayDeque<BlockPos>();
		queue.add(origin);
		while (!queue.isEmpty()) {
			BlockPos pos=queue.removeFirst();
			if (!reached.add(pos)) continue;
			for (var dir:Direction.Plane.HORIZONTAL) {
				var next=pos.relative(dir);
				var rise=cells.get(next.above());
				if (rise!=null && rise.getBlock() instanceof StairBlock
						&& rise.getValue(StairBlock.HALF)==Half.BOTTOM && rise.getValue(StairBlock.FACING)==dir) {
					next=next.above();
				} else {
					var floor=cells.get(next);
					if (floor==null || !floor.isFaceSturdy(EmptyBlockGetter.INSTANCE,next,Direction.UP)) continue;
				}
				if (open(next.above()) && open(next.above(2))) queue.add(next);
			}
		}
		return reached;
	}

	private boolean open(BlockPos pos) {
		var state=cells.get(pos);
		return state==null || state.isAir() || state.getCollisionShape(EmptyBlockGetter.INSTANCE,pos).isEmpty()
				|| state.is(Blocks.CARPET.red()) || state.is(Blocks.CARPET.orange()) || state.is(Blocks.CARPET.yellow())
				|| state.is(Blocks.CARPET.lime()) || state.is(Blocks.CARPET.lightBlue()) || state.is(Blocks.CARPET.blue())
				|| state.is(Blocks.CARPET.purple()) || state.is(Blocks.CARPET.white()) || state.is(Blocks.CARPET.cyan());
	}
}
