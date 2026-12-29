package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class GreatLibraryBankTest {
	static {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	// Use world Y and the two known survey points, not any of the bank's grade helpers.
	private final Map<BlockPos,BlockState[]> chunks=new HashMap<>();

	private BlockState[] paint(BlockPos origin) {
		int x=origin.getX(), z=origin.getZ();
		var cells=new BlockState[36*256];
		new RealmLandscape(RealmAtlas.BETWEEN,x,z,StoneFinish.dress(RealmAtlas.BETWEEN,(a,h,b,s)->{
			if (a<x || a>=x+16 || b<z || b>=z+16) fail("Crossed tile at "+origin);
			if (h>=64 && h<100) cells[(h-64)*256+(a-x)*16+b-z]=s;
		}),Blocks.SEA_LANTERN).paint();
		return cells;
	}

	private BlockState at(int x,int y,int z) {
		int a=x+8,b=z-3307;
		var cells=chunks.computeIfAbsent(new BlockPos(a&~15,0,b&~15),this::paint);
		var state=cells[(y-64)*256+(a&15)*16+(b&15)];
		return state==null ? Blocks.AIR.defaultBlockState() : state;
	}

	private void walk(int x,int y,int z,boolean climb) {
		var state=at(x,y,z);
		var pos=new BlockPos(x+8,y,z-3307);
		if (climb) {
			assertTrue(state.getBlock() instanceof StairBlock,pos.toString());
			assertEquals(Direction.NORTH,state.getValue(StairBlock.FACING),pos.toString());
		} else assertTrue(state.isFaceSturdy(EmptyBlockGetter.INSTANCE,pos,Direction.UP),pos.toString());
		for (int i=1;i<=3;i++) if (!at(x,y+i,z).isAir()) fail("Blocked by "+at(x,y+i,z)+" at "+pos.above(i));
	}

	@Test
	void walkFromTheNorthernRingBetweenTheFerriesToTheReadingFloor() {
		int x=-24,h=64;
		for (int n=56;n<=155;n++) {
			int target=n<90 ? -24 : n<96 ? -25 : n<101 ? -26 : n<113 ? -26+(n-98)/3
					: n<141 ? -21+(n-113)*3/4 : 0;
			boolean rise=n==93 || n==99 || n==111 || n==118 || n==125;
			if (rise) h++;
			assertTrue(Math.abs(target-x)<=1);
			for (int u=-1;u<=1;u++) walk(target+u,h,243-n,rise);
			x=target;
		}
		for (int z=87;z>=41;z--) {
			boolean rise=z>=79 || z>=67 && z<=74 || z>=55 && z<=62;
			if (rise) h++;
			for (int u=-3;u<=3;u++) walk(u,h,z,rise);
		}
		assertEquals(94,h);
	}

	@Test
	void bothServiceLanesReachTheBinderyAndTheRoseBordersFrameTheDoors() {
		for (int side : new int[]{-1,1}) {
			for (int x=0;x<=15;x++) walk(side*x,69,90,false);
			for (int z=90;z>=46;z--) walk(15*side,69,z,false);
			for (int x=0;x<=15;x++) walk(x*side,69,46,false);
			for (int x=6;x<=39;x++) walk(side*x,94,53,false);
			for (int x=13;x<=32;x++) {
				assertTrue(at(x*side,95,47).is(Blocks.ROSE_BUSH));
				assertTrue(at(x*side,96,47).is(Blocks.ROSE_BUSH));
			}
		}
		assertTrue(at(44,96,46).is(Blocks.LECTERN));
		Set<Block> panes=new HashSet<>();
		for (int x=3;x<48;x+=6) panes.add(at(x,84,-50).getBlock());
		assertTrue(panes.containsAll(Set.of(Blocks.STAINED_GLASS.red(),Blocks.STAINED_GLASS.orange(),
				Blocks.STAINED_GLASS.yellow(),Blocks.STAINED_GLASS.lime(),Blocks.STAINED_GLASS.lightBlue(),
				Blocks.STAINED_GLASS.blue(),Blocks.STAINED_GLASS.purple())));
	}
}
