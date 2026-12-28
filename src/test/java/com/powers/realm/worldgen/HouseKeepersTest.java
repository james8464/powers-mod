package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HouseKeepersTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	@Test
	void allSevenFamiliesCanReachTheirTradeAndTheUpperGalleryFromTheAvenue() {
		var rooflines=new HashSet<String>();
		for (var kingdom:ColourKingdom.ALL) {
			var room=house(kingdom);
			for(int z=-3;z<=13;z++) walk(room,0,0,z);
			for(int x=-4;x<=0;x++) {
				walk(room,x,0,4);
				walk(room,x,6,-3);
			}
			for(int x=-4;x<=-3;x++) {
				for(int h=1;h<=6;h++) {
					walk(room,x,h,4-h);
					var stair=room.get(new BlockPos(x,h,4-h));
					assertTrue(stair.is(Blocks.SPRUCE_STAIRS),kingdom.id());
					assertEquals(Direction.EAST,stair.getValue(StairBlock.FACING),kingdom.id());
				}
			}
			for(int z=-3;z<=7;z++) walk(room,0,6,z);
			assertTrue(room.get(new BlockPos(3,8,-4)).is(Blocks.CARPET.white()),kingdom.id());
			var tool=switch (kingdom) {
				case RED -> Blocks.ANVIL;
				case ORANGE -> Blocks.LOOM;
				case YELLOW -> Blocks.BEEHIVE;
				case GREEN -> Blocks.POTTED_OAK_SAPLING;
				case BLUE -> Blocks.BARREL;
				case INDIGO -> Blocks.LODESTONE;
				case VIOLET -> Blocks.LECTERN;
			};
			assertTrue(room.entrySet().stream().anyMatch(e -> e.getKey().getY()<5 && e.getKey().getZ()>=0
					&& e.getValue().is(tool)),kingdom.id());
			int[] top=new int[13];
			room.forEach((pos,state)->{
				int i=pos.getX()+6;
				if(!state.isAir() && pos.getZ()<=9) top[i]=Math.max(top[i],pos.getY());
			});
			assertTrue(rooflines.add(Arrays.toString(top)),kingdom.id());
		}
	}

	private static Map<BlockPos,BlockState> house(ColourKingdom k) {
		var room=new HashMap<BlockPos,BlockState>();
		for (int x=-8;x<=23;x+=16) for (int z=104;z<=128;z+=16) {
			new RealmLandscape(RealmAtlas.BETWEEN,k.x()+x,k.z()+z,(a,y,b,s)->{
				int u=b-k.z()-122, v=k.x()+16-a;
				if (Math.abs(u)<=6 && v>=-7 && v<=13 && y>=64)
					room.put(new BlockPos(u,y-64,v),s);
			},Blocks.SEA_LANTERN).paint();
		}
		return room;
	}

	private static void walk(Map<BlockPos,BlockState> room,int x,int y,int z) {
		var foot=new BlockPos(x,y,z);
		assertNotNull(room.get(foot),foot::toString);
		assertTrue(!room.get(foot).isAir(),foot::toString);
		for (int dy=1;dy<=2;dy++) {
			var state=room.get(foot.above(dy));
			assertTrue(state==null || state.isAir(),foot+" blocked by "+state);
		}
	}
}
