package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class StreetInteriorsTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	@Test
	void allSevenTradesOpenOnTheAvenueAndHaveAnAccessibleLoft() {
		for (var k:ColourKingdom.ALL) {
			var room=new HashMap<BlockPos,BlockState>();
			for(int x=-24;x<=-4;x+=16) for(int z=88;z<=108;z+=16) {
				new RealmLandscape(RealmAtlas.BETWEEN,k.x()+x,k.z()+z,(a,y,b,s)->{
					int u=101+k.z()-b, v=a-k.x()+16;
					if (Math.abs(u)<=7 && v>=-8 && v<=12 && y>=64)
						room.put(new BlockPos(u,y-64,v),s);
				},Blocks.SEA_LANTERN).paint();
			}
			for(int v=1;v<=12;v++) clear(room,0,0,v);
			for(int v=1;v<=6;v++) clear(room,0,6,v);
			for(int u=-4;u<=-3;u++) {
				clear(room,u,0,4);
				for(int y=1;y<=6;y++) {
					assertTrue(room.get(new BlockPos(u,y,4-y)).is(Blocks.SPRUCE_STAIRS),k.id());
					clear(room,u,y,4-y);
				}
				clear(room,u,6,-3);
			}
			var fixture=switch(k) {
				case RED -> Blocks.ANVIL;
				case ORANGE -> Blocks.LOOM;
				case YELLOW -> Blocks.HONEYCOMB_BLOCK;
				case GREEN -> Blocks.POTTED_FERN;
				case BLUE -> Blocks.CARTOGRAPHY_TABLE;
				case INDIGO -> Blocks.CHISELED_COPPER.waxed().exposed();
				case VIOLET -> Blocks.LECTERN;
			};
			assertTrue(room.entrySet().stream().anyMatch(e -> e.getKey().getY()<6 && e.getValue().is(fixture)),k.id());
			assertTrue(room.entrySet().stream().anyMatch(e -> e.getKey().getY()>6 && e.getValue().is(Blocks.CARPET.white())),k.id());
		}
	}

	@Test
	void watchRoomsKeepTheWallPassageAndStairLandingsClear() {
		for (int city=0;city<7;city++) for(int r:new int[]{7,8,9}) {
			var writes=new HashSet<BlockPos>();
			for(int x=-16;x<=0;x+=16) for (int z=-16;z<=0;z+=16) {
				var canvas=new KingdomCanvas(city,x,z,(a,b,c,s)->{
					if (!s.isAir()) writes.add(new BlockPos(a,b,c));
				});
				GuardQuarters.fit(new KingdomLot(canvas,0,0,0),r,city);
			}
			assertTrue(writes.stream().noneMatch(v->v.getY()>=13 && v.getY()<=15 && Math.abs(v.getZ())<=1));
			assertTrue(writes.stream().noneMatch(v->Math.abs(v.getX())<=3 && Math.abs(v.getZ())<=4));
		}
	}

	private static void clear(Map<BlockPos,BlockState> room,int x,int y,int z) {
		var pos=new BlockPos(x,y,z);
		var floor=room.get(pos);
		assertNotNull(floor,pos.toString());
		if(!floor.is(Blocks.SPRUCE_STAIRS)) assertTrue(floor.isFaceSturdy(EmptyBlockGetter.INSTANCE,pos,Direction.UP),pos.toString());
		for(int h=1;h<=2;h++) {
			var above=room.get(pos.above(h));
			if (above!=null && !above.isAir()) fail("Blocked by "+above+" at "+pos.above(h));
		}
	}
}
