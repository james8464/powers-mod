package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WoolCarpetBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class UnionWardTest {
	private static Map<BlockPos,BlockState> district;

	private static boolean plot(int x,int z) {
		return x>=-116 && x<=-12 && z>=10 && z<=103 && x*x+z*z<138*138;
	}

	private static Map<BlockPos,BlockState> draw(int startX,int startZ) {
		var out=new HashMap<BlockPos,BlockState>();
		for (int i=startX;i<=-12;i+=16) for (int j=startZ;j<=103;j+=16) {
			int a=i,b=j;
			UnionWard.paint(new KingdomCanvas(0,a,b,(x,y,z,s)->{
				var pos=new BlockPos(x,y,z);
				if (!plot(x,z) || y<=-7 || ((x-a|z-b)>>>4)!=0) fail("Outside this plot or chunk at "+pos);
				if (s.isAir()) out.remove(pos);
				else out.put(pos,s);
			}));
		}
		return out;
	}

	@BeforeAll static void prepare() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		district=draw(-128,0);
	}

	private static BlockState at(BlockPos p) {
		return district.getOrDefault(p,(p.getY()==0?Blocks.GRASS_BLOCK:Blocks.AIR).defaultBlockState());
	}

	private static boolean clear(BlockPos p) {
		var state=at(p);
		return state.isAir() || state.getBlock() instanceof DoorBlock || state.getBlock() instanceof WoolCarpetBlock
				|| state.getFluidState().isEmpty() && state.getCollisionShape(EmptyBlockGetter.INSTANCE,p).isEmpty();
	}

	private static Set<BlockPos> walkFromEast() {
		var seen=new HashSet<BlockPos>();
		var todo=new ArrayDeque<BlockPos>();
		var entrance=new BlockPos(-12,0,46);
		seen.add(entrance);
		todo.add(entrance);
		while (!todo.isEmpty()) {
			var last=todo.remove();
			for (var d:Direction.Plane.HORIZONTAL) for (int rise=-1;rise<=1;rise++) {
				var next=last.relative(d).above(rise);
				if (!plot(next.getX(),next.getZ()) || next.getY()<0 || next.getY()>6 || seen.contains(next)) continue;
				boolean stair=at(next).getBlock() instanceof StairBlock;
				if (!stair && !at(next).isFaceSturdy(EmptyBlockGetter.INSTANCE,next,Direction.UP)) continue;
				if (rise!=0 && !stair && !(at(last).getBlock() instanceof StairBlock)) continue;
				if (clear(next.above()) && clear(next.above(2))) {
					todo.add(next);
					seen.add(next);
				}
			}
		}
		return seen;
	}

	private static void reachable(Set<BlockPos> seen,BlockPos fixture) {
		for (var side:Direction.Plane.HORIZONTAL) {
			if (seen.contains(fixture.relative(side).below())) return;
		}
		fail("No usable spot by "+fixture+" "+at(fixture));
	}

	private static void station(Set<BlockPos> seen,int x,int z,Block item) {
		var pos=new BlockPos(x,1,z);
		assertTrue(at(pos).is(item),pos::toString);
		reachable(seen,pos);
	}

	@Test void sevenThresholdsLeadToTheirTradesAndToEveryBed() {
		var seen=walkFromEast();
		for (int i=-2;i<=2;i++) for (var road:new BlockPos[]{new BlockPos(-12,0,46+i),new BlockPos(-62+i,0,10)}) {
			assertTrue(at(road).is(Blocks.STONE_BRICKS) && seen.contains(road),road::toString);
		}
		for (int[] door:new int[][]{{-100,34},{-77,31},{-46,35},{-20,33},{-94,53},{-72,59},{-39,58}}) {
			var threshold=new BlockPos(door[0],0,door[1]);
			assertTrue(seen.contains(threshold),threshold::toString);
		}
		station(seen,-95,22,Blocks.SMOKER);
		station(seen,-78,17,Blocks.LOOM);
		station(seen,-53,18,Blocks.SMOKER);
		station(seen,-27,19,Blocks.WATER_CAULDRON);
		station(seen,-100,63,Blocks.BLAST_FURNACE);
		station(seen,-77,66,Blocks.STONECUTTER);
		station(seen,-38,71,Blocks.CRAFTING_TABLE);
		int beds=0;
		for (var entry:district.entrySet()) {
			var bed=entry.getValue();
			if (!(bed.getBlock() instanceof BedBlock) || bed.getValue(BedBlock.PART)!=BedPart.FOOT) continue;
			var foot=entry.getKey();
			var head=foot.relative(bed.getValue(BedBlock.FACING));
			assertTrue(at(head).is(bed.getBlock()) && at(head).getValue(BedBlock.PART)==BedPart.HEAD,head::toString);
			assertTrue(at(foot.above()).isAir() && at(head.above()).isAir(),foot::toString);
			reachable(seen,foot);
			beds++;
		}
		assertEquals(13,beds);
	}

	@Test void theRoofsRemainAttachedAndEightChimneysCanBreathe() {
		var loose=new HashSet<>(district.keySet());
		var todo=new ArrayDeque<BlockPos>();
		int flues=0;
		for (var entry:district.entrySet()) {
			var p=entry.getKey();
			if (p.getY()<=1) {
				todo.add(p);
				loose.remove(p);
			}
			if (entry.getValue().is(Blocks.CAMPFIRE)) {
				assertTrue(p.getY()>12 && at(p.below()).is(Blocks.BRICKS));
				assertTrue(entry.getValue().getValue(BlockStateProperties.LIT));
				for (int i=1;i<=6;i++) assertTrue(at(p.above(i)).isAir(),p::toString);
				flues++;
			}
		}
		while (!todo.isEmpty()) {
			var from=todo.remove();
			for (var d:Direction.values()) {
				var pos=from.relative(d);
				if (loose.remove(pos)) todo.add(pos);
			}
		}
		assertTrue(loose.isEmpty(),()->"Loose fittings "+loose.stream().limit(6).toList());
		assertEquals(8,flues);
	}

	@Test void lightReachesTheGlazedLoftsAndPassageGatesHaveClearSwingSpace() {
		for (var opening:new BlockPos[]{new BlockPos(-92,13,28),new BlockPos(-69,15,23),
				new BlockPos(-47,13,15),new BlockPos(-29,14,63),new BlockPos(-79,10,68)}) {
			assertTrue(at(opening).is(Blocks.GLASS),opening::toString);
			assertTrue(at(opening.above()).is(Blocks.GLASS));
		}
		assertTrue(at(new BlockPos(-46,26,27)).is(Blocks.OCHRE_FROGLIGHT));
		assertTrue(at(new BlockPos(-20,16,27)).is(Blocks.OCHRE_FROGLIGHT));
		assertTrue(at(new BlockPos(-92,17,61)).is(Blocks.OCHRE_FROGLIGHT));
		for (var pos:new BlockPos[]{new BlockPos(-21,1,70),new BlockPos(-34,1,81),
				new BlockPos(-26,1,39),new BlockPos(-77,1,56)}) {
			var gate=at(pos);
			assertTrue(gate.is(Blocks.SPRUCE_FENCE_GATE),pos::toString);
			var out=gate.getValue(BlockStateProperties.HORIZONTAL_FACING);
			for (var step:new BlockPos[]{pos.relative(out),pos.relative(out.getOpposite())})
				assertTrue(clear(step) && clear(step.above()),step::toString);
		}
	}

	@Test void rotatedKitchensAndGardenEdgesStayIntactAcrossChunkCuts() {
		var shifted=draw(-119,-5);
		assertEquals(district.size(),shifted.size());
		district.forEach((pos,s)->assertEquals(s,shifted.get(pos),pos::toString));
	}
}
