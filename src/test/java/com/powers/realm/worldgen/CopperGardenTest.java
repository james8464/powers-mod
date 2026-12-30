package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class CopperGardenTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private static final BlockPos ORIGIN=new BlockPos(814,89,-4371);
	private final Map<Long,BlockState[]> tiles=new HashMap<>();

	private static BlockState[] tile(int a,int b) {
		var blocks=new BlockState[256*48];
		new RealmLandscape(RealmAtlas.BETWEEN,a,b,(x,y,z,state)->{
			if (((x-a|z-b)>>>4)!=0) fail("Crossed a chunk boundary at "+x+", "+y+", "+z);
			if (y>=72 && y<120) blocks[256*(y-72)+16*(z-b)+x-a]=state;
		},Blocks.SEA_LANTERN).paint();
		return blocks;
	}

	private BlockState at(int x,int y,int z) {
		var pos=ORIGIN.offset(x,y,z);
		int a=pos.getX()&~15,b=pos.getZ()&~15;
		var tile=tiles.computeIfAbsent(((long)a<<32)|(b&0xffff_ffffL),k->tile(a,b));
		var state=tile[256*(pos.getY()-72)+16*(pos.getZ()-b)+pos.getX()-a];
		return state==null ? Blocks.AIR.defaultBlockState() : state;
	}

	private void expect(int x,int y,int z,Block block) {
		var state=at(x,y,z);
		if (!state.is(block)) fail("Expected "+block+" at "+ORIGIN.offset(x,y,z)+" found "+state);
	}

	private void walk(int x,int y,int z) {
		assertTrue(at(x,y,z).isFaceSturdy(EmptyBlockGetter.INSTANCE,ORIGIN.offset(x,y,z),Direction.UP),
				()->"Missing floor at "+ORIGIN.offset(x,y,z));
		expect(x,y+1,z,Blocks.AIR);
		expect(x,y+2,z,Blocks.AIR);
	}

	@Test
	void aContinuousLaneStartsAtTheCouncilAndMeetsTheWardStair() {
		for (int z=-98;z<=-23;z++) {
			int x=CopperGarden.walk(z);
			assertTrue(Math.abs(x-CopperGarden.walk(z-1))<=1);
			for (int i=-1;i<=1;i++) walk(x+i,0,z);
		}
		assertEquals(ORIGIN.offset(3,0,-47),CopperGarden.ARRIVAL);
		expect(3,0,-47,Blocks.LODESTONE);
		for (int i=0;i<4;i++) {
			var step=at(0,i+1,-22+i);
			assertTrue(step.getBlock() instanceof StairBlock);
			assertEquals(Direction.SOUTH,step.getValue(StairBlock.FACING));
			expect(0,i+2,-22+i,Blocks.AIR);
			expect(0,i+3,-22+i,Blocks.AIR);
		}
		for (int z=-18;z<=-9;z++) walk(0,4,z);
		expect(0,5,-8,Blocks.ACACIA_DOOR);
		assertEquals(Direction.SOUTH,at(0,5,-8).getValue(DoorBlock.FACING));
		assertEquals(ORIGIN.offset(4,6,11),CopperGarden.BELL);
		expect(4,6,11,Blocks.BELL);
	}

	@Test
	void bothArmsOfTheTulipBedReachTheOfferingStone() {
		assertEquals(ORIGIN.offset(13,1,-36),CopperGarden.SEAT);
		assertEquals(ORIGIN.offset(13,0,-35),CopperGarden.STONE);
		expect(13,1,-36,Blocks.DARK_OAK_STAIRS);
		assertEquals(Direction.NORTH,at(13,1,-36).getValue(StairBlock.FACING));
		expect(13,0,-35,Blocks.CHISELED_SANDSTONE);
		walk(13,0,-35);
		for (int x=3;x<=8;x++) walk(x,0,-44);
		for (int x=8;x<=10;x++) walk(x,0,-43);
		walk(10,0,-42);
		for (int z=-42;z<=-34;z++) walk(11,0,z);
		for (int x=10;x<=13;x++) walk(x,0,-34);
		walk(10,0,-33);
		for (int x=0;x<=10;x++) walk(x,0,-32);
		expect(7,2,-38,Blocks.ORANGE_TULIP);
		expect(15,4,-36,Blocks.LANTERN);
	}

	@Test
	void theOldGroveAndCouncilFrontageRemainOpen() {
		expect(-30,0,-69,Blocks.LODESTONE);
		for (int z=-98;z<=-69;z++) walk(-30,0,z);
		for (int x=-30;x<=24;x++) walk(x,0,-98);
		for (int z=-97;z<=-91;z++) walk(24,0,z);
		expect(24,5,-106,Blocks.OAK_WOOD);
	}

	@Test
	void bothSidePathsJoinTheHerbTerracesWithoutCrossingTheWard() {
		for (int s:new int[]{-1,1}) {
			for (int x=3;x<=17;x++) walk(s*x,0,-26);
			for (int z=-25;z<=19;z++) walk(s*17,0,z);
		}
		for (int x=-17;x<=17;x++) walk(x,0,18);
		for (int x=6;x<=7;x++) {
			for (int z=19;z<=28;z++) {
				int y=z<21 ? 0 : z<25 ? 1 : 2;
				if (z!=21 && z!=25) {
					walk(x,y,z);
					continue;
				}
				var step=at(x,y,z);
				assertTrue(step.getBlock() instanceof StairBlock);
				assertEquals(Direction.SOUTH,step.getValue(StairBlock.FACING));
				expect(x,y+1,z,Blocks.AIR);
				expect(x,y+2,z,Blocks.AIR);
			}
		}
		for (int x=1;x<=13;x++) walk(x,1,24);
		expect(0,1,24,Blocks.MOSSY_COBBLESTONE_STAIRS);
		assertEquals(Direction.EAST,at(0,1,24).getValue(StairBlock.FACING));
		expect(2,2,22,Blocks.LILY_OF_THE_VALLEY);
		expect(10,2,21,Blocks.ALLIUM);
		expect(11,3,28,Blocks.OAK_LOG);
	}

	@Test
	void theCisternAndBuriedDrainHaveSolidSidesAndAClosedFloor() {
		expect(-6,0,23,Blocks.WATER);
		expect(-12,2,27,Blocks.BREWING_STAND);
		for (int x=-13;x<=-9;x++) {
			expect(x,0,23,Blocks.COPPER_GRATE.waxed().weathered());
			expect(x,-1,23,Blocks.WATER);
		}
		int water=0;
		for (int x=-13;x<=-5;x++) for (int z=22;z<=24;z++) for (int y=-1;y<=0;y++) {
			if (!at(x,y,z).is(Blocks.WATER)) continue;
			water++;
			for (Direction d:Direction.values()) {
				if (d==Direction.UP) continue;
				var next=at(x+d.getStepX(),y+d.getStepY(),z+d.getStepZ());
				assertTrue(next.is(Blocks.WATER) || next.isSolidRender(),
						"Cistern leak "+ORIGIN.offset(x,y,z)+" towards "+d);
			}
		}
		assertEquals(24,water);
	}
}
