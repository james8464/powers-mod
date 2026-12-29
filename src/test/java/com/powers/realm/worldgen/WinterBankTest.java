package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** Read the fully dressed Middleworld chunks, including the watch road and later woodland passes. */
class WinterBankTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private final Map<BlockPos,BlockState> blocks=new HashMap<>();
	private final Set<Long> seen=new HashSet<>();

	private static BlockPos at(int x,int h,int d) {
		return new BlockPos(ColourKingdom.YELLOW.x()+x,64+h,ColourKingdom.YELLOW.z()-d);
	}

	private BlockState state(BlockPos cell) {
		int x=cell.getX()&~15,z=cell.getZ()&~15;
		if (seen.add(((long)x<<32) | (z&0xffffffffL))) {
			new RealmLandscape(RealmAtlas.BETWEEN,x,z,StoneFinish.dress(RealmAtlas.BETWEEN,(a,y,b,s)->{
				if (a<x || a>=x+16 || b<z || b>=z+16) fail("Winter bank escaped chunk at "+a+", "+b);
				if (y<78 || y>98) return;
				var pos=new BlockPos(a,y,b);
				if (s.isAir()) blocks.remove(pos);
				else blocks.put(pos,s);
			}),Blocks.SEA_LANTERN).paint();
		}
		return blocks.getOrDefault(cell,Blocks.AIR.defaultBlockState());
	}

	private void clear(BlockPos p) {
		assertTrue(state(p).getCollisionShape(EmptyBlockGetter.INSTANCE,p).isEmpty(),()->p+" obstructed by "+state(p));
	}

	private void walk(BlockPos p) {
		assertTrue(state(p).isFaceSturdy(EmptyBlockGetter.INSTANCE,p,Direction.UP),()->"Lost footing "+p+" "+state(p));
		clear(p.above());
		clear(p.above(2));
	}

	private void stair(BlockPos p,Direction up) {
		var s=state(p);
		assertTrue(s.getBlock() instanceof StairBlock && s.getValue(StairBlock.HALF)==Half.BOTTOM
				&& s.getValue(StairBlock.FACING)==up,()->"Expected "+up+" step at "+p+", saw "+s);
		clear(p.above());
		clear(p.above(2));
		clear(p.relative(up.getOpposite()).above(2));
	}

	@Test
	void winterRoadCrossesTheSaddleAndReachesTheSouthEntrance() {
		int y=22,d=291;
		walk(at(61,y,d));
		for (int x=62;x<=224;x++) {
			int next=WinterBank.trail(x);
			assertTrue(Math.abs(d-next)<=1,"Missed track at "+x);
			if (x==70 || x==92 || x==110 || x==128) {
				boolean rising=x<110;
				assertEquals(d,next);
				for (int k=-1;k<=1;k++) stair(at(x,y+(rising?1:0),d+k),rising?Direction.EAST:Direction.WEST);
				y+=rising?1:-1;
			} else {
				walk(at(x,y,d));
				for (int k=-1;k<=1;k++) walk(at(x,y,next+k));
			}
			d=next;
		}
		assertEquals(22,y);
		assertEquals(315,d);
		for (d=316;d<=340;d++) {
			boolean rise=d==319 || d==323 || d==332 || d==336;
			if (rise) y++;
			for (int x=223;x<=225;x++) {
				if (rise) stair(at(x,y,d),Direction.NORTH);
				else walk(at(x,y,d));
			}
		}
		assertEquals(new BlockPos(1384,90,-3404),at(224,y,340));
	}

	@Test
	void iceHasAStableCentreAndShallowWaterUnderBothCoves() {
		assertEquals(new BlockPos(1341,86,-3389),at(181,22,325));
		for (int d=299;d<=325;d++) walk(at(181,22,d));
		int frozen=0,clearIce=0;
		for (int x=146;x<=214;x++) for (int d=301;d<=348;d++) {
			var pos=at(x,22,d);
			var surface=state(pos);
			if (Math.max(Math.abs(x-181),Math.abs(d-325))<=2) {
				assertTrue(surface.is(Blocks.PACKED_ICE),()->"Unstable ice at "+pos);
				walk(pos);
			}
			if (!surface.is(Blocks.ICE) && !surface.is(Blocks.PACKED_ICE)) continue;
			frozen++;
			if (surface.is(Blocks.ICE)) clearIce++;
			int depth=0;
			while (depth<4 && state(pos.below(depth+1)).is(Blocks.WATER)) depth++;
			assertTrue(depth>=1 && depth<=3,()->"Unexpected depth at "+pos);
			var bed=pos.below(depth+1);
			assertTrue(state(bed).isFaceSturdy(EmptyBlockGetter.INSTANCE,bed,Direction.UP),"Open bed at "+bed);
		}
		assertTrue(frozen>1100 && clearIce>750,"Sparse or opaque sheet "+frozen+" / "+clearIce);
	}

	@Test
	void shelterHasThreeBankedSidesAndARedCapByTheTrail() {
		for (int d=344;d<=366;d++) {
			assertTrue(state(at(211,30,d)).isSolidRender(),"Missing west bank at "+d);
			assertTrue(state(at(237,30,d)).isSolidRender(),"Missing east bank at "+d);
		}
		for (int x=212;x<=236;x++) assertTrue(state(at(x,30,366)).isSolidRender(),"Missing back at "+x);
		assertTrue(state(at(230,27,338)).is(Blocks.MUSHROOM_STEM));
		assertTrue(state(at(230,31,338)).is(Blocks.RED_MUSHROOM_BLOCK));
	}

	@Test
	void theOnlyStairLinksBothRoomsToTheClearing() {
		for (int d=341;d<=345;d++) walk(at(224,26,d));
		for (int i=0;i<11;i++) stair(at(224,26-i,346+i),Direction.SOUTH);
		for (int d=357;d<=363;d++) walk(at(224,15,d));
		for (int x=220;x<=230;x++) walk(at(x,15,360));
		var rod=com.powers.realm.SunspireDecoy.ROD;
		var button=com.powers.realm.SunspireDecoy.SWITCH;
		assertTrue(state(rod).is(Blocks.END_ROD) && state(rod.below()).is(Blocks.GOLD_BLOCK));
		assertTrue(state(button).is(Blocks.STONE_BUTTON) && state(button.east()).is(Blocks.IRON_BLOCK));
		walk(button.west().below(2));
	}
}
