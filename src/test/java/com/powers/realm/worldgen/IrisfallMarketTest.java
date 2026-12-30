package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/** Inspect the completed district, including the original WorldEdit cliff
 * and the avenue, so a change in the terrain cannot seal the arcade. */
class IrisfallMarketTest {
	private static final BlockPos ORIGIN=new BlockPos(-1171,64,-3957);
	private static final BlockState[][][] QUAY=new BlockState[53][27][41];

	@BeforeAll static void capture() {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
		for (int a=(ORIGIN.getX()-14)&~15;a<=ORIGIN.getX()+38;a+=16)
			for (int b=(ORIGIN.getZ()-14)&~15;b<=ORIGIN.getZ()+26;b+=16) {
				int u=a,v=b;
				var out=StoneFinish.dress(RealmAtlas.BETWEEN,(x,y,z,s)->{
					if ((x-u|z-v)>>>4!=0) fail("Out of chunk at "+x+", "+z);
					int i=x-ORIGIN.getX()+14,j=y-ORIGIN.getY(),k=z-ORIGIN.getZ()+14;
					if (i>=0 && i<53 && j>=0 && j<27 && k>=0 && k<41) QUAY[i][j][k]=s;
				});
				new RealmLandscape(RealmAtlas.BETWEEN,a,b,out,Blocks.SEA_LANTERN).paint();
			}
	}

	private static BlockState at(int x,int y,int z) {
		var state=QUAY[x+14][y][z+14];
		return state==null?Blocks.AIR.defaultBlockState():state;
	}

	private static void walk(int x,int z) {
		var pos=ORIGIN.offset(x,0,z);
		if (!at(x,0,z).isFaceSturdy(EmptyBlockGetter.INSTANCE,pos,Direction.UP)) fail("Missing floor at "+pos);
		for (int y=1;y<=3;y++) if (!at(x,y,z).isAir()) fail("Obstruction at "+pos.above(y)+" "+at(x,y,z));
	}

	@Test void theClockGalleryHasAContinuousServiceLadderAndTheBridgeStaysClear() {
		for (int y=1;y<=8;y++) {
			var rung=at(14,y,24);
			assertTrue(rung.is(Blocks.LADDER),()->"Ladder gap "+rung);
			assertEquals(Direction.SOUTH,rung.getValue(BlockStateProperties.HORIZONTAL_FACING));
			assertTrue(at(14,y,23).is(Blocks.STRIPPED_DARK_OAK_WOOD));
		}
		for (int x=8;x<=14;x++) for (int y=9;y<=10;y++) {
			assertTrue(at(x,y,22).isAir(),"Gallery "+x+" "+y);
			assertTrue(at(x,8,22).isFaceSturdy(EmptyBlockGetter.INSTANCE,ORIGIN.offset(x,8,22),Direction.UP));
		}
		assertTrue(at(8,12,16).is(Blocks.PEARLESCENT_FROGLIGHT));
		for (int z=-14;z<=17;z++) for (int u=-5;u<=5;u++) walk(27+u,z);
		assertTrue(at(27,0,-4).is(Blocks.PEARLESCENT_FROGLIGHT));
	}

	@Test void allThreeLandingLanesReachTheSouthBridgeWithoutJumping() {
		assertEquals(ORIGIN,IrisfallMarket.CENTRE);
		assertTrue(at(0,0,0).is(Blocks.PURPUR_PILLAR));
		for (int x=-1;x<=1;x++) for (int z=-12;z<=21;z++) walk(x,z);
		for (int x=0;x<=27;x++) for (int z=19;z<=21;z++) walk(x,z);
		for (int z=-12;z<=21;z++) walk(27,z);
		for (int x=-12;x<=12;x++) for (int z=-2;z<=2;z++) walk(x,z);
	}

	private static void button(BlockPos pos,int x,int z) {
		assertEquals(ORIGIN.offset(x,1,z),pos);
		var state=at(x,1,z);
		Direction face=z<0?Direction.SOUTH:Direction.NORTH;
		assertTrue(state.is(Blocks.POLISHED_BLACKSTONE_BUTTON));
		assertEquals(face,state.getValue(BlockStateProperties.HORIZONTAL_FACING));
		assertEquals(AttachFace.WALL,state.getValue(BlockStateProperties.ATTACH_FACE));
		assertTrue(at(x,1,z-face.getStepZ()).is(Blocks.POLISHED_CALCITE));
		walk(x,z+face.getStepZ());
	}

	@Test void eachButtonIsVisibleFromTheLaneWithARealBackAndFreeApproach() {
		button(IrisfallMarket.FLOWERS,-7,-4);
		button(IrisfallMarket.POTIONS,7,-4);
		button(IrisfallMarket.COOKIES,-7,4);
		button(IrisfallMarket.SALMON,8,4);
		button(IrisfallMarket.PUFFER,6,4);
		// Both entrances beside each counter and the working aisle behind it.
		for (int side:new int[]{-1,1}) for (int row:new int[]{-1,1}) {
			for (int x:new int[]{4,10}) for (int z=3;z<=7;z++) walk(x*side,z*row);
			for (int x=4;x<=10;x++) walk(x*side,7*row);
		}
		assertTrue(at(-8,2,-5).is(Blocks.POTTED_WHITE_TULIP));
		assertTrue(at(8,2,-5).is(Blocks.BREWING_STAND));
		assertTrue(at(-5,2,5).is(Blocks.CAKE));
		assertTrue(at(9,1,5).is(Blocks.PACKED_ICE));
	}

	@Test void fourLanternsHangFromEachPinkCap() {
		for (int[] post:new int[][]{{-13,0},{13,0},{-3,16},{3,16}}) {
			assertTrue(at(post[0],6,post[1]).is(Blocks.WOOL.pink()));
			for (Direction d:Direction.Plane.HORIZONTAL) {
				int x=post[0]+d.getStepX(),z=post[1]+d.getStepZ();
				assertTrue(at(x,4,z).is(Blocks.LANTERN));
				assertTrue(at(x,4,z).getValue(BlockStateProperties.HANGING));
				assertTrue(at(x,5,z).is(Blocks.DARK_OAK_PLANKS));
			}
		}
	}
}
