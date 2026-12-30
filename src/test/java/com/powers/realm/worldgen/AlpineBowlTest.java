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
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/** Follow the finished roads, including bends that change direction on a riser.
 * The plazas themselves are the responsibility of the individual buildings. */
class AlpineBowlTest {
	static {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	private final Map<BlockPos,BlockState[]> tiles=new HashMap<>();

	private BlockState[] draw(BlockPos tile) {
		var cells=new BlockState[55*256];
		int a=tile.getX(), b=tile.getZ();
		new RealmLandscape(RealmAtlas.BETWEEN,a,b,StoneFinish.dress(RealmAtlas.BETWEEN,(x,y,z,state)->{
			if (x<a || x>=a+16 || z<b || z>=b+16) fail("Crossed chunk at "+tile);
			if (y>=79 && y<=133) cells[(y-79)*256+(x-a)*16+z-b]=state;
		}),Blocks.SEA_LANTERN).paint();
		return cells;
	}

	private BlockState at(int u,int h,int n) {
		int x=ColourKingdom.RED.x()-u, z=ColourKingdom.RED.z()-n;
		var data=tiles.computeIfAbsent(new BlockPos(x&~15,0,z&~15),this::draw);
		var state=data[(h-15)*256+(x&15)*16+(z&15)];
		return state==null ? Blocks.AIR.defaultBlockState() : state;
	}

	private record Step(int u,int n) {
		AlpineTracks.Tread tread() { return AlpineTracks.at(u,n); }

		// Edge height in half blocks. A traveller can also turn across a tread.
		int edge(Direction face) {
			var t=tread();
			return t.y()*2+(t.up()==null || t.up()==face.getOpposite() ? 0 : t.up()==face ? 2 : 1);
		}
	}

	private void verify(Step p) {
		var tread=p.tread();
		int y=tread.y();
		var actual=at(p.u,y,p.n);
		assertTrue(actual.isFaceSturdy(EmptyBlockGetter.INSTANCE,BlockPos.ZERO,Direction.UP),p::toString);
		if (tread.up()!=null) {
			var stair=at(p.u,++y,p.n);
			assertTrue(stair.getBlock() instanceof StairBlock,()->p+" missing stair, got "+stair);
			assertEquals(tread.up(),stair.getValue(StairBlock.FACING),p::toString);
		}
		for (int i=1;i<=3;i++) {
			var above=at(p.u,y+i,p.n);
			if (!above.isAir()) fail("Blocked at "+p+" by "+above);
		}
	}

	private void walk(Step start,Step... gates) {
		var queue=new ArrayDeque<Step>();
		var seen=new HashSet<Step>();
		queue.add(start);
		while (!queue.isEmpty()) {
			var here=queue.removeFirst();
			if (!seen.add(here)) continue;
			verify(here);
			for (var face : Direction.Plane.HORIZONTAL) {
				var next=new Step(here.u-face.getStepX(),here.n-face.getStepZ());
				if (next.tread()!=null && next.tread().walk()
						&& Math.abs(here.edge(face)-next.edge(face.getOpposite()))<=1) queue.add(next);
			}
		}
		for (Step gate : gates) assertTrue(seen.contains(gate),()->start+" cannot reach "+gate);
	}

	@Test
	void passTownMarketMillAndObservatoryAreReachableWithoutJumping() {
		var fork=at(124,23,304);
		assertTrue(fork.is(Blocks.DIRT_PATH) || fork.isFaceSturdy(EmptyBlockGetter.INSTANCE,BlockPos.ZERO,Direction.UP));
		walk(new Step(124,305),new Step(177,345),new Step(239,354),new Step(254,316));
		walk(new Step(267,395),new Step(276,395));
		walk(new Step(280,316),new Step(312,273),new Step(314,373),new Step(325,333),new Step(385,349));
		for (int n=347;n<=351;n++) {
			assertEquals(63,AlpineTracks.at(385,n).y());
			assertTrue(at(385,64,n).isAir());
		}
	}

	@Test
	void theFlourRoadTurnsOnAnUnbrokenGrassyBank() {
		for (int u=290;u<=298;u++) {
			int last=-1;
			for (int n=274;n>=268;n--) {
				int top=36;
				while (top>15 && !at(u,top,n).isSolidRender()) top--;
				assertTrue(last<0 || Math.abs(last-top)<=5,"Bank step at "+u+","+n+" from "+last+" to "+top);
				last=top;
			}
		}
	}

	@Test
	void exposedPinesHaveRootsOnTheBendAndMillBank() {
		for (Step p : new Step[]{new Step(143,347),new Step(151,339),new Step(163,338),
				new Step(296,213),new Step(299,222),new Step(299,258),new Step(291,263)}) {
			int y=16;
			while (y<79 && !at(p.u,y,p.n).is(Blocks.SPRUCE_LOG)) y++;
			assertTrue(y<79,"No trunk at "+p);
			assertTrue(at(p.u,y-1,p.n).is(Blocks.ROOTED_DIRT),"No root at "+p);
			assertTrue(at(p.u,y-2,p.n).is(Blocks.ROOTED_DIRT),"No subsoil at "+p);
			if (y>18) assertTrue(at(p.u,y-4,p.n).isFaceSturdy(
					EmptyBlockGetter.INSTANCE,BlockPos.ZERO,Direction.UP),"No bank beneath "+p);
		}
	}

	@Test
	void theNorthPeakKeepsItsRockFacesBeneathTheSnow() {
		int x=ColourKingdom.RED.x()-352,z=ColourKingdom.RED.z()-470;
		var column=new BlockState[225];
		new RealmLandscape(RealmAtlas.BETWEEN,x&~15,z&~15,StoneFinish.dress(RealmAtlas.BETWEEN,(a,y,b,state)->{
			if (a==x && b==z && y>=64 && y<64+column.length) column[y-64]=state;
		}),Blocks.SEA_LANTERN).paint();
		int peak=column.length-1;
		while (peak>0 && (column[peak]==null || column[peak].isAir())) peak--;
		assertTrue(peak>170 && column[peak].is(Blocks.SNOW_BLOCK),"Missing north snowcap");
		int warm=0,cold=0;
		for (int h=0;h<=peak;h++) {
			var s=column[h];
			assertTrue(s!=null && !s.isAir(),"Gap in the mountain at "+h);
			if (h<86 && (s.is(Blocks.SANDSTONE) || s.is(Blocks.SMOOTH_SANDSTONE) || s.is(Blocks.DRIPSTONE_BLOCK))) warm++;
			if (h>100 && h<170 && (s.is(Blocks.TUFF) || s.is(Blocks.DEEPSLATE) || s.is(Blocks.STONE) || s.is(Blocks.ANDESITE))) cold++;
		}
		assertTrue(warm>=4 && cold>55,"Lost the warm foot or the dark rock face");
	}

	@Test
	void springHoldsWaterBeneathTheCopperSpans() {
		assertTrue(at(361,24,349).is(Blocks.WATER));
		for (int u=344;u<=378;u++) for (int n=319;n<=378;n++) {
			if (!at(u,24,n).is(Blocks.WATER)) continue;
			for (var face : Direction.Plane.HORIZONTAL) {
				var side=at(u-face.getStepX(),24,n-face.getStepZ());
				assertTrue(side.is(Blocks.WATER) || side.isFaceSturdy(EmptyBlockGetter.INSTANCE,BlockPos.ZERO,face.getOpposite()));
			}
		}
	}
}
