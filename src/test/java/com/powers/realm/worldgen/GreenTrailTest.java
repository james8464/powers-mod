package com.powers.realm.worldgen;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static com.powers.realm.worldgen.RiverWorks.YARD;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class GreenTrailTest {
	private static Map<BlockPos,BlockState> bend;

	@BeforeAll static void survey() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		bend=paint(-8,-112);
	}

	private static Map<BlockPos,BlockState> paint(int startX,int startZ) {
		var grid=new HashMap<BlockPos,BlockState>();
		for (int a=startX;a<=114;a+=16) for (int b=startZ;b<=-24;b+=16) {
			int u=YARD.getX()+a,v=YARD.getZ()+b;
			var land=new RealmLandscape(RealmAtlas.BETWEEN,u,v,(x,y,z,state)->{
				if ((x-u|z-v)>>>4!=0) fail("Leaked at "+new BlockPos(x,y,z));
				int i=x-YARD.getX(),j=z-YARD.getZ();
				if (i<3 || i>114 || j< -102 || j> -24 || y<85) return;
				var pos=new BlockPos(i,y,j);
				if (state.isAir()) grid.remove(pos);
				else grid.put(pos,state);
			},Blocks.SEA_LANTERN);
			assertTrue(RiverWorks.paint(land));
		}
		return grid;
	}

	private static BlockState at(int x,int y,int z) {
		return bend.getOrDefault(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState());
	}

	@Test void staggeredChunksLeaveTheSameHillside() {
		var other=paint(-2,-105);
		assertEquals(bend.size(),other.size());
		bend.forEach((pos,state)->assertEquals(state,other.get(pos),pos::toString));
	}

	@Test void fromTheNorthRoadToTheGate() {
		int last=-35,steps=0;
		assertFalse(at(3,86,last).isAir());
		assertTrue(at(3,87,last).isAir());
		for (int x=4;x<=83;x++) {
			int z=GreenTrail.lane(x),y=86+steps;
			assertTrue(Math.abs(z-last)<=1);
			boolean stair=x==66 || x==73;
			for (int j=z-1;j<=z+1;j++) {
				assertEquals(y,RiverWorks.surface(x,j));
				var base=at(x,y,j);
				assertTrue(base.is(Blocks.COARSE_DIRT) || base.is(Blocks.PACKED_MUD) || base.is(Blocks.GRAVEL));
				if (stair) assertEquals(Direction.EAST,at(x,y+1,j).getValue(StairBlock.FACING));
				for (int i=stair?2:1;i<=3;i++) assertTrue(at(x,y+i,j).isAir(),new BlockPos(x,y+i,j)::toString);
			}
			if (stair) steps++;
			last=z;
		}
		assertEquals(-40,last);
		for (int x=82;x<=84;x++) for (int z=last;z>=-45;z--) {
			assertTrue(at(x,88,z).is(Blocks.COARSE_DIRT));
			for (int y=89;y<=91;y++) assertTrue(at(x,y,z).isAir());
		}
	}

	@Test void counterAndCottageSitOnAClearTerrace() {
		assertEquals(new BlockPos(-6421,90,-3138),RiverWorks.TRADE);
		assertTrue(at(83,90,-66).is(Blocks.BARREL));
		assertEquals(Direction.SOUTH,at(83,90,-66).getValue(BlockStateProperties.FACING));
		for (int x=63;x<=103;x++) for (int z=-88;z<=-46;z++) {
			assertEquals(88,RiverWorks.surface(x,z));
			for (int y=89;y<=120;y++) {
				var s=at(x,y,z);
				assertFalse(s.is(Blocks.DARK_OAK_LEAVES) || s.is(Blocks.MUSHROOM_STEM),new BlockPos(x,y,z)::toString);
			}
		}
		assertTrue(bend.values().stream().anyMatch(s->s.is(Blocks.BIRCH_LEAVES)));
		assertTrue(bend.values().stream().anyMatch(s->s.is(Blocks.RED_MUSHROOM_BLOCK)));
		assertTrue(bend.values().stream().anyMatch(s->s.is(Blocks.BROWN_MUSHROOM_BLOCK)));
	}
}
