package com.powers.realm.worldgen;

import com.powers.StillMirrorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static com.powers.realm.worldgen.BeyondMeadow.FOOT;
import static com.powers.realm.worldgen.BeyondMeadow.LANDING;
import static com.powers.realm.worldgen.BeyondMeadow.LAPIS;
import static com.powers.realm.worldgen.BeyondMeadow.WAYSTEP;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class BeyondMeadowTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private static void tile(int x,int z,RealmLandscape.Painter painter) {
		var land=new RealmLandscape(RealmAtlas.BETWEEN,x,z,(a,y,b,state)->{
			if (a<x || b<z || a>=x+16 || b>=z+16) fail("Meadow escaped its chunk at "+a+","+y+","+b);
			painter.set(a,y,b,state);
		},Blocks.SEA_LANTERN);
		assertTrue(BeyondMeadow.paint(land));
	}

	@Test void onlyTheMeadowReplacesTheSouthernMirror() {
		for (var realm:RealmAtlas.values()) {
			for (int z:new int[]{-3064,928,1264,1552,2448}) {
				assertFalse(BeyondMeadow.paint(new RealmLandscape(realm,0,z,
						(x,h,b,state)->fail("Changed the old sky"),Blocks.SEA_LANTERN)));
			}
			if (realm!=RealmAtlas.BETWEEN) assertFalse(BeyondMeadow.paint(new RealmLandscape(realm,0,2000,
					(x,h,b,state)->fail("Meadow in the wrong realm"),Blocks.SEA_LANTERN)));
		}
		assertEquals(1,BeyondMeadow.weight(8.5,2000.5));
		assertEquals(.5,BeyondMeadow.weight(8.5,1656.5));
		assertEquals(0,BeyondMeadow.weight(8.5,1264.5));
		var seam=new HashMap<BlockPos,BlockState>();
		tile(0,1616,(x,y,z,state)->seam.put(new BlockPos(x,y,z),state));
		var ordinary=new HashMap<BlockPos,BlockState>();
		StillSea.paint(new RealmLandscape(RealmAtlas.BETWEEN,0,1616,
				(x,y,z,state)->ordinary.put(new BlockPos(x,y,z),state),Blocks.SEA_LANTERN));
		assertEquals(ordinary,seam);
	}

	@Test void unbrokenFootingFromTheSeaPastTheThreeMarkersToTheIce() {
		var blocks=new HashMap<BlockPos,BlockState>();
		for (int z=1696;z<=2096;z+=16) for (int x=-16;x<=16;x+=16) {
			if (x!=0 && (z<1984 || z>2000)) continue;
			tile(x,z,(a,y,b,state)->{
				if (y>=64 && (Math.abs(a-8)<=1 || Math.hypot(a-8,b-2000)<=10))
					blocks.put(new BlockPos(a,y,b),state);
			});
		}
		assertEquals(new BlockPos(8,74,2000),LANDING);
		assertEquals(new BlockPos(8,74,1992),WAYSTEP);
		assertEquals(new BlockPos(8,74,1994),LAPIS);
		assertEquals(new BlockPos(8,94,2097),FOOT);
		assertTrue(blocks.get(FOOT).is(Blocks.PACKED_ICE));
		for (int x=-2;x<=18;x++) for (int z=1990;z<=2010;z++) {
			if (Math.hypot(x-8,z-2000)>10) continue;
			var pos=new BlockPos(x,74,z);
			var expected=pos.equals(LANDING)?Blocks.SEA_LANTERN:pos.equals(WAYSTEP)?Blocks.CHISELED_STONE_BRICKS:
					pos.equals(LAPIS)?Blocks.LAPIS_BLOCK:Blocks.PALE_MOSS_BLOCK;
			assertTrue(blocks.get(pos).is(expected),pos::toString);
			for (int h=1;h<=8;h++) clear(blocks,pos.above(h));
		}
		for (int x=7;x<=9;x++) {
			double previous=65;
			for (int z=1700;z<=2097;z++) {
				int y=BeyondMeadow.surface(x,z);
				var ground=new BlockPos(x,y,z);
				var floor=blocks.get(ground);
				assertTrue(floor.isSolidRender() || floor.getBlock()==StillMirrorBlock.surface().getBlock(),ground::toString);
				var step=blocks.get(ground.above());
				boolean slab=step!=null && step.hasProperty(BlockStateProperties.SLAB_TYPE)
						&& step.getValue(BlockStateProperties.SLAB_TYPE)==SlabType.BOTTOM;
				double top=y+(slab?1.5:1.);
				assertTrue(top>=previous && top-previous<=.5,()->"Requires jumping at "+ground);
				assertEquals(top,BeyondMeadow.walkHeight(z),ground::toString);
				for (int h=slab?2:1;h<=3;h++) clear(blocks,ground.above(h));
				previous=top;
			}
			assertEquals(95,previous);
			for (int z=2098;z<=2137;z++) {
				int h=BeyondMeadow.ground(x,z);
				assertEquals(h,BeyondMeadow.surface(x,z));
				assertTrue(h<(z<=2119?100:110),"Glacier blocked the ascent");
			}
		}
	}

	private static void clear(Map<BlockPos,BlockState> blocks,BlockPos pos) {
		var state=blocks.get(pos);
		assertTrue(state==null || state.isAir(),()->"Obstruction "+state+" at "+pos);
	}

	@Test void bothPoolsStayInTheirBanksAcrossChunkBoundaries() {
		assertTrue(pool(-176,1936,96,64)>1200);
		assertTrue(pool(80,1824,112,352)>3200);
	}

	private static int pool(int minX,int minZ,int width,int depth) {
		var surface=new BlockState[depth*width];
		for (int x=minX;x<minX+width;x+=16) for (int z=minZ;z<minZ+depth;z+=16)
			tile(x,z,(a,y,b,state)->{
				if (y==69) surface[(b-minZ)*width+a-minX]=state;
			});
		int blocks=0;
		int[] sides={-1,1,-width,width};
		for (int i=0;i<surface.length;i++) {
			if (surface[i]==null || !surface[i].is(Blocks.WATER)) continue;
			blocks++;
			assertTrue(i>=width && i<surface.length-width && i%width>0 && i%width<width-1,"Water reached the survey boundary");
			for (int side:sides) {
				var edge=surface[i+side];
				assertTrue(edge!=null && (edge.is(Blocks.WATER) || edge.isSolidRender()),"Open side of pool");
			}
		}
		return blocks;
	}
}
