package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class BlackAssizeTest {
	private static BlockState[] room;

	@BeforeAll static void open() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		room=paint(-32,-72);
	}

	private static int index(int x,int y,int z) {
		return ((x+22)*51+z+66)*34+y+4;
	}

	private static BlockState[] paint(int left,int back) {
		var area=new BlockState[45*51*34];
		for (int a=left;a<=22;a+=16) for (int b=back;b<=-16;b+=16) {
			int u=a,v=b;
			BlackAssize.paint(new KingdomCanvas(0,u,v,(x,y,z,state)->{
				if ((x-u|z-v)>>>4!=0 || Math.abs(x)>22 || y< -4 || y>29 || z< -66 || z> -16)
					fail("Outside the cut or owning chunk at "+new BlockPos(x,y,z));
				area[index(x,y,z)]=state;
			}));
		}
		return area;
	}

	// The hall is excavated in solid rock. A missed cut must never pass as air.
	private static BlockState at(int x,int y,int z) {
		var state=room[index(x,y,z)];
		return state==null?Blocks.DEEPSLATE.defaultBlockState():state;
	}

	@Test void completeGateAndOakAisleLeadToTheReachableSeal() {
		assertEquals(new BlockPos(-3200,17,861),BlackAssize.SEAL);
		for (int x=-3;x<=3;x++) {
			assertTrue(at(x,0,-16).is(Blocks.POLISHED_BLACKSTONE_BRICKS));
			for (int y=1;y<=9;y++) assertTrue(at(x,y,-16).isAir() && at(x,y,-17).isAir());
		}
		for (int x=-2;x<=2;x++) for (int z=-16;z>=-58;z--) {
			int height=z<=-21 && z>=-55?1:0;
			walk(x,height,z,z==-21?Direction.NORTH:z==-55?Direction.SOUTH:null);
		}
		assertTrue(at(0,1,-59).is(Blocks.CHISELED_POLISHED_BLACKSTONE));
		assertTrue(at(0,4,-62).is(Blocks.POLISHED_BLACKSTONE_STAIRS));
		assertTrue(at(0,1,-38).is(Blocks.RED_NETHER_BRICKS));
		assertTrue(at(0,1,-42).is(Blocks.NETHER_WART_BLOCK));
		assertTrue(at(-6,1,-24).is(Blocks.DARK_OAK_STAIRS));
	}

	@Test void bothRaisedGalleriesHaveTwoOpenStairsAndAPassageUnderneath() {
		for (int s:new int[]{-1,1}) for (int u=15;u<=17;u++) {
			int x=u*s;
			for (int z=-19;z>=-63;z--) {
				int y=Math.min(7,Math.min(-19-z,z+63));
				Direction rise=y==0?null:z>=-26?Direction.NORTH:z<=-56?Direction.SOUTH:null;
				walk(x,y,z,rise);
			}
			for (int z=-28;z>=-54;z--) walk(x,0,z,null);
		}
	}

	private static void walk(int x,int y,int z,Direction rise) {
		var p=new BlockPos(x,y,z);
		var floor=at(x,y,z);
		assertFalse(floor.isAir() || floor.is(Blocks.DEEPSLATE),p::toString);
		if (rise!=null) {
			assertTrue(floor.getBlock() instanceof StairBlock,p::toString);
			assertEquals(rise,floor.getValue(StairBlock.FACING));
			assertEquals(Half.BOTTOM,floor.getValue(StairBlock.HALF));
		}
		for (int i=1;i<=3;i++) assertTrue(at(x,y+i,z).isAir(),p::toString);
	}

	@Test void theFallIsLitGlassAndEveryPaneCanBeSeenFromTheTable() {
		for (int x=-1;x<=1;x++) for (int y=11;y<=16;y++) {
			var pane=at(x,y,-65);
			assertTrue(pane.is(Blocks.STAINED_GLASS.orange()) || pane.is(Blocks.STAINED_GLASS.yellow()));
			assertTrue(at(x,y,-66).getLightEmission()>=14);
			for (int k=0;k<260;k++) {
				double t=k/264.;
				var q=BlockPos.containing(.5+x*t,3.62+(y+.5-3.62)*t,-31.5-33*t);
				assertTrue(at(q.getX(),q.getY(),q.getZ()).isAir(),q::toString);
			}
		}
		for (var state:room) if (state!=null)
			assertTrue(state.getFluidState().isEmpty() && !state.is(Blocks.FIRE));
	}

	@Test void movingChunkEdgesAcrossTheRibsDoesNotLoseAnyCarving() {
		var split=paint(-23,-67);
		for (int x=-22;x<=22;x++) for (int z=-66;z<=-16;z++) for (int y=-4;y<=29;y++) {
			int i=index(x,y,z);
			if (room[i]!=split[i]) fail("Split detail at "+new BlockPos(x,y,z));
		}
	}
}
