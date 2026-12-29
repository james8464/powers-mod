package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** Follow the finished walking surface across chunk boundaries. Heights in half blocks. */
class LarkspurTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private final Map<BlockPos,BlockState> blocks=new HashMap<>();
	private final Set<Long> seen=new HashSet<>();

	private static BlockPos at(int u,int h,int d) {
		return new BlockPos(ColourKingdom.YELLOW.x()-u,64+h,ColourKingdom.YELLOW.z()-d);
	}

	private BlockState state(BlockPos cell) {
		int x=cell.getX()&~15,z=cell.getZ()&~15;
		if (seen.add(((long)x<<32) | (z&0xffffffffL))) {
			new RealmLandscape(RealmAtlas.BETWEEN,x,z,StoneFinish.dress(RealmAtlas.BETWEEN,(a,y,b,s)->{
				if (a<x || a>=x+16 || b<z || b>=z+16) fail("Larkspur escaped chunk at "+a+", "+b);
				if (y<65 || y>110) return;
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

	// Derive the next height from generated blocks independently of the road's gradient.
	private int next(int u,int d,int previous) {
		var p=at(u,previous/2+1,d);
		var s=state(p);
		if (s.getBlock() instanceof SlabBlock) {
			assertEquals(SlabType.BOTTOM,s.getValue(SlabBlock.TYPE),p.toString());
			assertTrue(state(p.below()).isFaceSturdy(EmptyBlockGetter.INSTANCE,p.below(),Direction.UP),p.toString());
			clear(p.above());
			clear(p.above(2));
			return previous/2*2+1;
		}
		if (previous%2==0) p=p.below();
		walk(p);
		var block=state(p).getBlock();
		assertTrue(block==Blocks.COBBLESTONE || block==Blocks.MOSSY_COBBLESTONE || block==Blocks.ANDESITE,
				"Missing paving at "+p+" ("+block+")");
		return 2*(p.getY()-64);
	}

	@Test
	void fiveWalkingLinesStayConnectedFromTheOldRoadToTheKeep() {
		for (int line=-2;line<=2;line++) {
			int d=291+line;
			int y=OuterWards.streetHeight(2,2,d);
			walk(at(5,y,d));
			int h=2*y;
			for (int u=6;u<=214;u++) {
				int bend=Larkspur.meadow(u)+line;
				assertTrue(Math.abs(bend-d)<=1);
				h=next(u,d,h);
				if (bend!=d) h=next(u,bend,h);
				d=bend;
			}
			assertEquals(26,h);
			assertEquals(300+line,d);
			for (int u=212;u<=216;u++) assertEquals(26,next(u,d,h));
			for (d=303;d<=408;d++) h=next(214+line,d,h);
			assertEquals(68,h);
		}
		assertEquals(new BlockPos(946,98,-3472),at(214,34,408));
	}

	@Test
	void everyShopHasThreeApproachLinesAndWalkableStairsToBothFloors() {
		shop(233,333,17,1);
		shop(195,349,20,-1);
		shop(234,373,24,1);
		shop(194,390,29,-1);
	}

	private void shop(int u,int d,int y,int f) {
		var up=f==1 ? Direction.WEST : Direction.EAST;
		for (int offset=-1;offset<=1;offset++) {
			for (int a=214;a!=u-8*f;a+=f) assertEquals(y*2,next(a,d+offset,y*2));
			walk(at(u-8*f,y,d+offset));
			walk(at(u-7*f,y,d+offset));
			stair(at(u-6*f,y+1,d+offset),up);
			walk(at(u-5*f,y+1,d+offset));
		}
		var door=at(u-4*f,y+2,d);
		assertInstanceOf(DoorBlock.class,state(door).getBlock());
		assertEquals(DoubleBlockHalf.LOWER,state(door).getValue(DoorBlock.HALF));
		assertEquals(up,state(door).getValue(DoorBlock.FACING));
		assertEquals(state(door).setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER),state(door.above()));
		assertTrue(state(door.below()).isFaceSturdy(EmptyBlockGetter.INSTANCE,door.below(),Direction.UP));
		var floor=at(u-3*f,y+1,d);
		assertTrue(state(floor).is(Blocks.OAK_PLANKS));
		for (int i=0;i<=3;i++) walk(at(u-3*f,y+1,d-i*f));
		for (int i=0;i<5;i++) stair(at(u-f*(2-i),y+2+i,d-3*f),up);
		var landing=at(u+3*f,y+6,d-3*f);
		assertTrue(state(landing).is(Blocks.OAK_PLANKS));
		walk(landing);
	}

	@Test
	void commonConnectsTheOldWayToBothJettyAndKitchen() {
		for (int u=216;u<=218;u++) walk(at(u,13,300));
		for (int d=301;d<=303;d++) walk(at(218,13,d));
		for (int u=219;u<=223;u++) walk(at(u,13,303));
		stair(at(224,13,303),Direction.EAST);
		for (int u=225;u<=226;u++) walk(at(u,12,303));
		stair(at(227,12,303),Direction.EAST);
		for (int d=300;d<=311;d++) walk(at(228,11,d));
		stair(at(230,12,300),Direction.WEST);
		for (int u=231;u<=233;u++) walk(at(u,12,300));
		assertTrue(state(at(221,14,300)).is(Blocks.WATER));
		assertTrue(state(at(221,16,300)).is(Blocks.IRON_CHAIN));
	}
}
