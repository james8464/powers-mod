package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/** Walk the finished slope, including the loaded WorldEdit selections. */
class IrisfallHouseTest {
	private static final BlockPos CENTRE=new BlockPos(-1084,98,-3878);
	private static final BlockState[][][] BLOCKS=new BlockState[88][48][62];

	@BeforeAll static void build() {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
		for (int a=(CENTRE.getX()-56)&~15;a<=CENTRE.getX()+31;a+=16)
			for (int b=(CENTRE.getZ()-14)&~15;b<=CENTRE.getZ()+33;b+=16) {
				int u=a,v=b;
				var out=StoneFinish.dress(RealmAtlas.BETWEEN,(x,y,z,s)->{
					if ((x-u|z-v)>>>4!=0) fail("Out of chunk at "+x+", "+z);
					int i=x-CENTRE.getX()+56,j=y-CENTRE.getY()+36,k=z-CENTRE.getZ()+14;
					if (i>=0 && i<88 && j>=0 && j<62 && k>=0 && k<48) BLOCKS[i][k][j]=s;
				});
				new RealmLandscape(RealmAtlas.BETWEEN,a,b,out,Blocks.SEA_LANTERN).paint();
			}
	}

	private static BlockState at(int x,int y,int z) {
		var s=BLOCKS[x+56][z+14][y+36];
		return s==null ? Blocks.AIR.defaultBlockState() : s;
	}

	private static void tread(int x,int y,int z,Direction rise) {
		var pos=CENTRE.offset(x,y,z);
		if (!at(x,y,z).isFaceSturdy(EmptyBlockGetter.INSTANCE,pos,Direction.UP)) fail("Gap at "+pos);
		var sole=at(x,y+1,z);
		if (rise!=null) {
			if (!sole.is(Blocks.STONE_BRICK_STAIRS)) fail("Missing stair at "+pos.above());
			assertEquals(rise,sole.getValue(BlockStateProperties.HORIZONTAL_FACING));
			assertEquals(net.minecraft.world.level.block.state.properties.Half.BOTTOM,sole.getValue(BlockStateProperties.HALF));
		} else if (!sole.isAir() && !sole.is(Blocks.CARPET.pink()) && !sole.is(Blocks.CARPET.white())
				&& !sole.is(Blocks.CARPET.magenta())) fail("Blocked at "+pos.above()+" by "+sole);
		for (int h=2;h<=3;h++) if (!at(x,y+h,z).isAir()) fail("Low ceiling at "+pos.above(h));
	}

	@Test void aThreeWideStairTurnsOffTheAvenueAndLeadsToTheFrontAisle() {
		int lifts=0;
		for (int x=5;x<=55;x++) {
			int y=IrisfallHouse.road(x), step=IrisfallHouse.road(x+1)-y;
			assertTrue(step==0 || step==1);
			for (int z=24;z<=26;z++) tread(x-60,y-34,z,step==1 ? Direction.EAST : null);
			lifts+=step;
		}
		for (int x=-4;x<=1;x++) tread(x,-8,25,null);
		for (int v=24;v>=14;v--) {
			int y=IrisfallHouse.walk(v+338), step=IrisfallHouse.walk(v+337)-y;
			assertTrue(step==0 || step==1);
			for (int x=-2;x<=2;x++) tread(x,y-34,v,step==1 ? Direction.NORTH : null);
			lifts+=step;
		}
		assertEquals(33,lifts);
		assertEquals(CENTRE.south(13),IrisfallHouse.ENTRY);
		assertTrue(at(0,0,13).is(Blocks.CHISELED_STONE_BRICKS));
		for (int z=13;z>=7;z--) for (int x=-1;x<=1;x++) tread(x,0,z,null);
		for (int s:new int[]{-1,1}) {
			for (int x=0;x<=3;x++) tread(s*x,0,7,null);
			for (int z=7;z>=-7;z--) tread(3*s,0,z,null);
			for (int x=0;x<=3;x++) tread(s*x,0,-7,null);
		}
	}

	@Test void theLecternFacesTheCakeAndBothEnchantingTablesHaveFullBookCircles() {
		assertEquals(CENTRE.offset(0,1,-8),IrisfallHouse.LECTERN);
		assertTrue(at(0,1,-8).is(Blocks.LECTERN));
		assertEquals(Direction.SOUTH,at(0,1,-8).getValue(BlockStateProperties.HORIZONTAL_FACING));
		assertTrue(at(0,2,0).is(Blocks.CAKE));
		assertTrue(at(0,2,1).is(Blocks.CARPET.pink()));
		for (int s:new int[]{-1,1}) {
			assertTrue(at(2*s,2,-8).is(Blocks.POTTED_ALLIUM));
			assertTrue(at(6*s,1,-6).is(Blocks.ENCHANTING_TABLE));
			assertTrue(at(6*s,2,-6).isAir());
			int books=0;
			for (int x=-2;x<=2;x++) for (int z=-2;z<=2;z++) for (int y=1;y<=2;y++) {
				if (Math.max(Math.abs(x),Math.abs(z))==2 && at(6*s+x,y,-6+z).is(Blocks.BOOKSHELF)
						&& at(6*s+x/2,y,-6+z/2).isAir()) books++;
			}
			assertTrue(books>=15);
			for (int z:new int[]{-4,-1,2,4}) {
				assertTrue(at(3*s,6,z).is(Blocks.LANTERN));
				assertTrue(at(3*s,6,z).getValue(BlockStateProperties.HANGING));
				assertTrue(at(3*s,7,z).is(Blocks.STRIPPED_CHERRY_WOOD));
			}
		}
		for (int z=-4;z<=4;z++) assertTrue(at(0,20,z).is(Blocks.GLASS));
		assertTrue(at(0,8,-9).is(Blocks.PEARLESCENT_FROGLIGHT));
	}

	@Test void theGardenTurnStaysDryAndTheSpringHasNoLeaks() {
		assertEquals(CENTRE.offset(14,-8,22),IrisfallHouse.GARDEN);
		for (int x=0;x<=13;x++) tread(x,-8,25,null);
		for (int z=22;z<=25;z++) tread(13,-8,z,null);
		tread(14,-8,22,null);
		assertTrue(at(14,-8,22).is(Blocks.CHISELED_QUARTZ_BLOCK));
		assertTrue(at(15,-7,22).is(Blocks.PINK_TULIP));
		int pool=0;
		for (int x=16;x<=27;x++) for (int z=16;z<=28;z++) for (int y=-10;y<=-9;y++) {
			if (!at(x,y,z).is(Blocks.WATER)) continue;
			pool++;
			for (Direction d:Direction.values()) {
				if (d==Direction.UP) continue;
				int i=x+d.getStepX(), j=y+d.getStepY(), k=z+d.getStepZ();
				var s=at(i,j,k);
				if (!s.is(Blocks.WATER) && !s.isFaceSturdy(EmptyBlockGetter.INSTANCE,CENTRE.offset(i,j,k),d.getOpposite()))
					fail("Open pond bank at "+CENTRE.offset(i,j,k));
			}
		}
		assertTrue(pool>90);
	}
}
