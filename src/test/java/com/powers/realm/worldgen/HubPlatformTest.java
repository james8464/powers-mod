package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static com.powers.realm.ColourKingdom.HUB_FLOOR_Y;
import static com.powers.realm.ColourKingdom.HUB_X;
import static com.powers.realm.ColourKingdom.HUB_Z;
import static org.junit.jupiter.api.Assertions.*;

class HubPlatformTest {
	static {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	@Test
	void finishedDeckHasEightExitsAndRoomForEveryArrival() {
		Map<BlockPos,BlockState> cells=new HashMap<>();
		for (int x=-16;x<=16;x+=16) for (int z=HUB_Z-24;z<=HUB_Z+8;z+=16) {
			new RealmLandscape(RealmAtlas.BETWEEN,x,z,(wx,y,wz,state) -> {
				if (y>=64 && y<=82) cells.put(new BlockPos(wx,y,wz),state);
			},Blocks.SEA_LANTERN).paint();
		}
		var origin=new BlockPos(HUB_X,HUB_FLOOR_Y,HUB_Z);
		var air=Blocks.AIR.defaultBlockState();
		assertTrue(cells.get(origin).is(Blocks.LODESTONE));
		for (int x=-4;x<=4;x++) for (int z=-4;z<=4;z++) {
			var pos=origin.offset(x,0,z);
			assertTrue(cells.get(pos).isFaceSturdy(EmptyBlockGetter.INSTANCE,pos,Direction.UP),pos::toString);
			for (int y=1;y<=8;y++) assertTrue(cells.getOrDefault(pos.above(y),air).isAir(),pos::toString);
		}
		for (var dir:Direction.Plane.HORIZONTAL) {
			for (int r=7;r<=9;r++) {
				var edge=origin.relative(dir,r).below(r-7);
				for (int i=-3;i<=3;i++) {
					var pos=edge.relative(dir.getClockWise(),i);
					var stair=cells.get(pos);
					assertTrue(stair.is(Blocks.COBBLESTONE_STAIRS) || stair.is(Blocks.STONE_BRICK_STAIRS));
					assertEquals(dir.getOpposite(),stair.getValue(BlockStateProperties.HORIZONTAL_FACING));
					for (int y=1;y<=3;y++) assertTrue(cells.getOrDefault(pos.above(y),air).isAir());
				}
				var corner=edge.relative(dir.getClockWise(),r);
				assertTrue(cells.get(corner).isFaceSturdy(EmptyBlockGetter.INSTANCE,corner,Direction.UP));
				for (int y=1;y<=3;y++) assertTrue(cells.getOrDefault(corner.above(y),air).isAir());
			}
		}
	}
}
