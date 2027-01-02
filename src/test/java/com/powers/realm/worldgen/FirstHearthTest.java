package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

class FirstHearthTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private Map<BlockPos,BlockState> draw(int x0,int z0) {
		var map=new HashMap<BlockPos,BlockState>();
		for(int a=x0;a<=116;a+=16) for(int b=z0;b<=36;b+=16) {
			int left=a,north=b;
			FirstHearth.build(new KingdomCanvas(0,left,north,(x,y,z,state)->{
				assertTrue(x>=left && x<left+16 && z>=north && z<north+16);
				map.put(new BlockPos(x,y,z),state);
			}));
		}
		return map;
	}

	@Test void theSettlementSurvivesDifferentChunkCuts() {
		var map=draw(0,-48);
		var moved=draw(-7,-39);
		assertEquals(map.size(),moved.size());
		map.forEach((pos,state)->assertEquals(state,moved.get(pos),pos::toString));
		assertTrue(map.get(new BlockPos(88,86,0)).is(Blocks.CHISELED_COPPER.waxed().exposed()));
		assertTrue(map.get(new BlockPos(70,84,19)).is(Blocks.WATER));
		assertTrue(map.get(new BlockPos(70,85,19)).isAir());
		assertTrue(map.get(new BlockPos(71,90,-21)).is(Blocks.CRAFTING_TABLE));
		assertTrue(map.get(new BlockPos(103,95,-26)).is(Blocks.CHISELED_STONE_BRICKS));
	}

	@Test void chairCanBeReachedThroughTheVillageArcade() {
		var blocks=new java.util.HashMap<BlockPos,BlockState>();
		for(int x=16;x<=48;x+=16) for(int z=-32;z<=16;z+=16) {
			var c=new KingdomCanvas(0,x,z,(a,b,d,state)->blocks.put(new BlockPos(a,b,d),state));
			FirstHearth.build(c);
			PetitionWalk.paint(c);
			VacantChair.paint(c);
		}
		assertTrue(blocks.get(new BlockPos(42,89,-19)).is(Blocks.LECTERN));
		for(int z=-18;z<=28;z++) {
			var floor=new BlockPos(42,84+Math.clamp(-z,0,4)+Math.clamp(z-17,0,3),z);
			assertFalse(blocks.get(floor).isAir(),floor.toString());
			for(int dy=1;dy<=2;dy++) {
				var head=blocks.get(floor.above(dy));
				assertTrue(head==null || head.isAir(),floor+" blocked by "+head);
			}
		}
	}

	@Test void bothRutsAndTheLodgePathStayWalkable() {
		for(int z=-11;z<=10;z++) {
			int x=88+(int)Math.round(Math.clamp(z*.66,-6.,6.));
			int y=ScarletWood.grade(x,z);
			assertTrue(Math.abs(y-ScarletWood.grade(x,z-1))<=1);
		}
		for(int x=61;x<=115;x++) {
			int z=(int)Math.round(1.6*Math.sin((x-88)*.24));
			assertEquals(86,ScarletWood.grade(x,z),"Old high street at "+x);
		}
		for(int x=4;x<=61;x++) {
			double t=Math.clamp((x-19)/42.,0,1);
			int z=x<18?20:(int)Math.round(19-19*t*t*(3-2*t)+1.4*Math.sin((x-60)*.21));
			assertTrue(Math.abs(ScarletWood.grade(x,z)-ScarletWood.grade(x-1,z))<=1,"Path at "+x);
		}
	}
}
