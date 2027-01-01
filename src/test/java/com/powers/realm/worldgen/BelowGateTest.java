package com.powers.realm.worldgen;

import com.powers.KingdomPortalBlock;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class BelowGateTest {
	private static Map<BlockPos,BlockState> cave;

	@BeforeAll static void survey() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		cave=paint(128,-80);
	}

	private static Map<BlockPos,BlockState> paint(int a,int b) {
		var map=new HashMap<BlockPos,BlockState>();
		for (int i=a;i<=181;i+=16) for (int j=b;j<=-4;j+=16) {
			int u=i,v=j;
			BelowGate.paint(new KingdomCanvas(5,u,v,(x,y,z,state)->{
				boolean hall=x>=130 && x<=181 && z>=-72 && z<=-35 && y>=67 && y<=89;
				boolean stair=x>=169 && x<=175 && z>=-34 && z<=-4 && y>=68 && y<=103;
				if ((x-u|z-v)>>>4!=0 || !hall && !stair) fail("Outside the vault at "+new BlockPos(x,y,z));
				map.put(new BlockPos(x,y,z),state);
			}));
		}
		return map;
	}

	private static BlockState at(int x,int y,int z) {
		return cave.getOrDefault(new BlockPos(x,y,z),Blocks.STONE.defaultBlockState());
	}

	private static void clear(int x,int y,int z) {
		for (int i=1;i<=3;i++) assertTrue(at(x,y+i,z).isAir(),new BlockPos(x,y+i,z)::toString);
	}

	@Test void excavatesTheSameVaultAcrossChunkSeams() {
		var other=paint(119,-73);
		assertEquals(cave.size(),other.size());
		cave.forEach((pos,state)->assertEquals(state,other.get(pos),pos::toString));
		for (var type:new net.minecraft.world.level.block.Block[]{Blocks.CAVE_VINES,Blocks.PEARLESCENT_FROGLIGHT,
				Blocks.DIORITE,Blocks.WATER}) assertTrue(cave.values().stream().anyMatch(s->s.is(type)),type::toString);
	}

	@Test void stairsDescendNorthToTheTurnThenTheLanding() {
		for (int x=170;x<=174;x++) {
			assertTrue(at(x,97,-4).isSolidRender());
			clear(x,97,-4);
			for (int i=1;i<=29;i++) {
				int y=98-i,z=-4-i;
				var step=at(x,y,z);
				assertTrue(step.getBlock() instanceof StairBlock);
				assertEquals(Direction.SOUTH,step.getValue(StairBlock.FACING));
				clear(x,y,z);
				if (i<=9) assertTrue(at(x,103,z).isAir());
			}
			for (int z=-34;z>=-39;z--) flat(x,z);
		}
		for (int x=172;x>=150;x--) {
			int z=-50+(x-150)/2;
			for (int d=-1;d<=1;d++) flat(x,z+d);
		}
		for (int z=-50;z>=-60;z--) for (int x=149;x<=151;x++) flat(x,z);
	}

	private static void flat(int x,int z) {
		assertTrue(at(x,68,z).isSolidRender(),new BlockPos(x,68,z)::toString);
		clear(x,68,z);
	}

	@Test void passageHasTheTwoCornerStonesAndAClockSocket() {
		assertEquals(new BlockPos(150,68,-60),BelowGate.KEY);
		assertEquals(new BlockPos(150,68,-54),BelowGate.LANDING);
		for (int x=149;x<=151;x++) {
			assertTrue(at(x,68,-60).is(Blocks.CHISELED_STONE_BRICKS));
			assertTrue(at(x,69,-60).isAir());
		}
		assertTrue(cave.get(BelowGate.LANDING).is(Blocks.LODESTONE));
		for (int x=147;x<=153;x++) {
			boolean edge=x==147 || x==153;
			assertTrue(at(x,76,-61).is(edge?Blocks.REDSTONE_BLOCK:Blocks.COBBLESTONE));
			for (int y=69;y<=75;y++) {
				var s=at(x,y,-61);
				if (edge) assertTrue(s.is(Blocks.COBBLESTONE));
				else {
					assertEquals(Direction.Axis.X,s.getValue(NetherPortalBlock.AXIS));
					if (s.getBlock() instanceof KingdomPortalBlock) assertEquals(0,s.getValue(KingdomPortalBlock.HUE).intValue());
					else assertTrue(s.is(Blocks.NETHER_PORTAL));
				}
			}
		}
	}
}
