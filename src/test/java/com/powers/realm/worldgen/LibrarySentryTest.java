package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class LibrarySentryTest {
	static {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	private static Map<BlockPos,BlockState> carved(int left,int back) {
		var cells=new HashMap<BlockPos,BlockState>();
		for (int x=left;x<=10;x+=16) for (int z=back;z<=47;z+=16) {
			int u=x,v=z;
			LibrarySentry.paint(new KingdomCanvas(2,u,v,(a,y,b,s)->{
				if (a<u || a>=u+16 || b<v || b>=v+16) fail("Outside library chunk");
				if (y<1 || a< -20 || a>10 || b<34 || b>47) fail("Outside sentry bounds");
				cells.put(new BlockPos(a,y,b),s);
			}));
		}
		return cells;
	}

	@Test
	void carvingSurvivesSeamsAtTheEyesAndTheBreach() {
		var cut=carved(-24,27);
		assertEquals(cut,carved(-30,21)); // X -14 and 2, Z 37
		assertEquals(cut,carved(-32,28)); // X 0, Z 44
		for (var entry:cut.entrySet()) {
			var p=entry.getKey();
			if (p.getX()>=-4 && p.getX()<=4) assertTrue(p.getZ()>41 && p.getY()>8,p::toString);
			if (entry.getValue().is(Blocks.CAVE_VINES)) {
				assertEquals(25,entry.getValue().getValue(BlockStateProperties.AGE_25));
				assertTrue(cut.get(p.above()).is(Blocks.CAVE_VINES_PLANT),p::toString);
			}
		}
	}

	private final Map<BlockPos,BlockState> cells=new HashMap<>();

	private void draw(int x,int z) {
		new RealmLandscape(RealmAtlas.BETWEEN,x,z,StoneFinish.dress(RealmAtlas.BETWEEN,(a,y,b,s)->{
			if (a<x || a>=x+16 || b<z || b>=z+16) fail("Escaped entrance chunk");
			if (y>=94 && y<=117) cells.put(new BlockPos(a,y,b),s);
		}),Blocks.SEA_LANTERN).paint();
	}

	private BlockState at(int x,int y,int z) {
		return cells.getOrDefault(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState());
	}

	@Test
	void eastSealAndOpenGatesAreReachableFromTheTerrace() {
		for (int x=-16;x<=16;x+=16) for (int z=-3280;z<=-3264;z+=16) draw(x,z);
		var seal=Blocks.CHISELED_COPPER.waxed().weathered();
		assertEquals(1,cells.values().stream().filter(s->s.is(seal)).count());
		assertTrue(at(13,96,-3265).is(seal));
		assertTrue(at(13,95,-3265).is(Blocks.CHISELED_STONE_BRICKS));
		assertTrue(at(13,97,-3265).is(Blocks.LANTERN));
		for (int z=-3264;z<=-3262;z++) for (int y=95;y<=97;y++) assertTrue(at(13,y,z).isAir());
		for (int x=4;x<=12;x++) for (int z=-3271;z<=-3260;z++)
			for (int y=95;y<=102;y++) assertTrue(at(x,y,z).isAir());
		for (int x:new int[]{5,6,10,11}) {
			assertTrue(at(x,110,-3263).is(Blocks.PEARLESCENT_FROGLIGHT));
			assertTrue(at(x,110,-3262).isAir());
		}
		assertTrue(at(8,110,-3260).is(Blocks.OAK_STAIRS));
	}

	@Test
	void twoWalkersCanCrossTheRedWindowWithoutJumping() {
		for (int z=-3280;z<=-3264;z+=16) draw(-16,z);
		for (int x=-6;x<=-5;x++) for (int z=-3264;z>=-3274;z--) {
			int d=Math.abs(z+3270);
			int y=d<=2?96:d==3?95:94;
			var stone=at(x,y,z);
			var pos=new BlockPos(x,y,z);
			if (d==2 || d==3) {
				assertTrue(stone.getBlock() instanceof StairBlock,pos::toString);
				assertEquals(z> -3270?Direction.NORTH:Direction.SOUTH,stone.getValue(StairBlock.FACING));
			} else assertTrue(stone.isFaceSturdy(EmptyBlockGetter.INSTANCE,pos,Direction.UP),pos::toString);
			for (int i=1;i<=3;i++) assertTrue(at(x,y+i,z).isAir(),pos::toString);
		}
		for (int y=97;y<=105;y++) for (int x=-10;x<=-2;x++)
			assertEquals(y<=99 && (x==-6 || x==-5),at(x,y,-3270).isAir());
		assertTrue(at(-7,97,-3270).is(Blocks.STAINED_GLASS_PANE.red()));
		assertTrue(at(-4,97,-3270).is(Blocks.STAINED_GLASS_PANE.red()));
	}
}
