package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FerryMasonryTest {
	private static final Map<BlockPos,BlockState> COURT=new HashMap<>();

	@BeforeAll
	static void ring() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		for (int x=-56;x<=56;x+=16) for (int z=-56;z<=56;z+=16)
			PrismCourt.paint(new KingdomCanvas(2,x,z,(a,y,b,s)->{
				if (a*a+b*b>=38*38 && a*a+b*b<56*56 && y<=28)
					COURT.put(new BlockPos(a,y,b),s);
			}).finished());
	}

	@Test
	void distinctInnerBandsBehindThreeRecedingStoneOrders() {
		var tints=new HashSet<Block>();
		for (int turn=0;turn<4;turn++) {
			tints.add(at(turn,1,24,-50).getBlock());
			tints.add(at(turn,36,24,-36).getBlock());
			expect(turn,1,25,-49,Blocks.POLISHED_ANDESITE);
			expect(turn,1,26,-48,Blocks.POLISHED_DIORITE);
			expect(turn,1,27,-47,Blocks.SMOOTH_STONE);
			expect(turn,35,25,-35,Blocks.POLISHED_ANDESITE);
			expect(turn,34,27,-34,Blocks.POLISHED_DIORITE);
			expect(turn,34,27,-33,Blocks.SMOOTH_STONE);
			expect(turn,0,26,-48,Blocks.SEA_LANTERN);
			expect(turn,35,26,-35,Blocks.SEA_LANTERN);
			for (int y=1;y<=20;y++) {
				for (int z=-53;z<=-46;z++) expect(turn,0,y,z,Blocks.AIR);
				for (int x=33;x<=38;x++) expect(turn,x,y,-x,Blocks.AIR);
			}
		}
		assertEquals(8,tints.size());
	}

	@Test
	void everyLampIsBackedAndTheHangersMissTheGemTips() {
		for (int turn=0;turn<4;turn++) {
			for (int s:new int[]{-1,1}) {
				expect(turn,8*s,9,-50,Blocks.SEA_LANTERN);
				expect(turn,9*s,10,-48,Blocks.VINE);
				expect(turn,8*s,8,-48,Blocks.POLISHED_ANDESITE_STAIRS);
				hang(turn,10*s,-40,0,-1);
			}
			expect(turn,28,9,-41,Blocks.SEA_LANTERN);
			expect(turn,41,9,-28,Blocks.SEA_LANTERN);
			expect(turn,27,10,-39,Blocks.VINE);
			expect(turn,39,10,-27,Blocks.VINE);
			hang(turn,18,-37,0,-1);
			hang(turn,37,-18,1,0);
		}
	}

	private static void hang(int turn,int x,int z,int a,int b) {
		expect(turn,x,10,z,Blocks.SEA_LANTERN);
		expect(turn,x,14,z,Blocks.AIR);
		for (int y=12;y<=14;y++) expect(turn,x+a,y,z+b,Blocks.IRON_CHAIN);
		if (turn==1 && x==37) {
			expect(0,18,11,38,Blocks.CHISELED_COPPER.waxed().exposed());
			expect(0,18,15,38,Blocks.POLISHED_DIORITE);
		} else expect(turn,x+a,15,z+b,Blocks.CUT_COPPER.waxed().weathered());
	}

	private static void expect(int turn,int x,int y,int z,Block block) {
		assertTrue(at(turn,x,y,z).is(block),()->"Turn "+turn+" at "+new BlockPos(x,y,z)+
				" expected "+block+" got "+at(turn,x,y,z));
	}

	private static BlockState at(int turn,int x,int y,int z) {
		for (int i=0;i<turn;i++) {
			int old=x;
			x=-z;
			z=old;
		}
		return COURT.getOrDefault(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState());
	}
}
