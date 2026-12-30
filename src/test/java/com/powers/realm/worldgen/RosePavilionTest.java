package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class RosePavilionTest {
	private static final BlockPos PASS=new BlockPos(-259,95,-4532);
	private static final BlockState[][][] TILE=new BlockState[27][27][31];

	@BeforeAll
	static void draw() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		for (int cx=-272;cx<=-256;cx+=16) for (int cz=-4544;cz<=-4528;cz+=16) chunk(cx,cz);
	}

	private static void chunk(int cx,int cz) {
		new RealmLandscape(RealmAtlas.BETWEEN,cx,cz,StoneFinish.dress(RealmAtlas.BETWEEN,(x,y,z,s)->{
			if (x<cx || x>=cx+16 || z<cz || z>=cz+16) fail("Pavilion escaped chunk");
			int u=x-PASS.getX(),v=z-PASS.getZ(),h=y-PASS.getY();
			if (Math.abs(u)<=13 && Math.abs(v)<=13 && h>=0 && h<=30) TILE[u+13][v+13][h]=s;
		}),Blocks.SEA_LANTERN).paint();
	}

	private BlockState at(int x,int y,int z) {
		var state=TILE[x+13][z+13][y];
		return state==null?Blocks.AIR.defaultBlockState():state;
	}

	private void walk(int x,int y,int z) {
		var floor=PASS.offset(x,y,z);
		assertTrue(at(x,y,z).isFaceSturdy(EmptyBlockGetter.INSTANCE,floor,Direction.UP),floor::toString);
		for (int i=1;i<=3;i++) if (!at(x,y+i,z).isAir()) fail("Blocked at "+floor.above(i));
	}

	@Test
	void bothRoadsJoinUnderTheRoofAndTheUpperLanternCanBeCircledOnFoot() {
		for (int x=-13;x<=13;x++) for (int z=-2;z<=2;z++) walk(x,0,z);
		for (int z=3;z<=4;z++) walk(3,0,z);
		for (int y=1;y<=15;y++) {
			var rung=at(3,y,5);
			assertTrue(rung.is(Blocks.LADDER));
			assertEquals(Direction.NORTH,rung.getValue(BlockStateProperties.HORIZONTAL_FACING));
			assertTrue(at(3,y,6).isFaceSturdy(EmptyBlockGetter.INSTANCE,PASS.offset(3,y,6),Direction.NORTH));
		}
		for (int y=16;y<=18;y++) assertTrue(at(3,y,5).isAir());
		for (int side:new int[]{-1,1}) {
			for (int i=-3;i<=3;i++) {
				walk(i,15,4*side);
				walk(4*side,15,i);
			}
			for (int corner:new int[]{-1,1}) walk(3*side,15,3*corner);
		}
		assertTrue(at(0,19,0).is(Blocks.OCHRE_FROGLIGHT));
		assertTrue(at(0,30,0).is(Blocks.END_ROD));
	}

	@Test
	void theHeaderAndPoolConfineWaterOffTheRoad() {
		for (int y=1;y<=5;y++) {
			var stream=at(0,y,-5);
			assertTrue(stream.is(Blocks.WATER));
			assertEquals(y==1 || y==5?0:8,stream.getValue(BlockStateProperties.LEVEL));
		}
		for (var d:Direction.Plane.HORIZONTAL) {
			int x=d.getStepX(),z=d.getStepZ();
			assertTrue(at(x,5,-5+z).isFaceSturdy(EmptyBlockGetter.INSTANCE,PASS.offset(x,5,-5+z),d.getOpposite()));
			for (int i=-1;i<=1;i++) {
				int u=x*2+z*i,v=-5+z*2+x*i;
				assertTrue(at(u,1,v).isFaceSturdy(EmptyBlockGetter.INSTANCE,PASS.offset(u,1,v),d.getOpposite()));
			}
		}
		for (int x=-1;x<=1;x++) for (int z=-6;z<=-4;z++) {
			assertTrue(at(x,1,z).is(Blocks.WATER));
			assertTrue(at(x,0,z).isFaceSturdy(EmptyBlockGetter.INSTANCE,PASS.offset(x,0,z),Direction.UP));
		}
	}
}
