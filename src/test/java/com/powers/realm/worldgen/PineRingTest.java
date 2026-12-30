package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class PineRingTest {
	private static final BlockState[] CELLS=new BlockState[64*128*49];

	@BeforeAll
	static void build() {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
		for (int x=-32;x<32;x+=16) for (int z=-26;z<102;z+=16) tile(x,z);
	}

	private static void tile(int a,int b) {
		int left=PineRing.CENTRE.getX()+a,north=PineRing.CENTRE.getZ()+b;
		var land=new RealmLandscape(RealmAtlas.BETWEEN,left,north,(x,y,z,state)->{
			if (((x-left|z-north)>>>4)!=0) fail("Escaped chunk at "+x+", "+y+", "+z);
			if (y>=65 && y<=113) CELLS[index(x-left+a,y,z-north+b)]=state;
		},Blocks.SEA_LANTERN);
		assertTrue(PineRing.paint(land));
	}

	private static int index(int x,int y,int z) {
		return ((y-65)*128+z+26)*64+x+32;
	}

	private static BlockState at(int x,int y,int z) {
		var state=CELLS[index(x,y,z)];
		return state==null ? Blocks.AIR.defaultBlockState() : state;
	}

	private static void expect(int x,int y,int z,Block block) {
		var state=at(x,y,z);
		if (!state.is(block)) fail("Expected "+block+" at "+x+", "+y+", "+z+" found "+state);
	}

	private static void solid(int x,int y,int z) {
		if (!at(x,y,z).isFaceSturdy(EmptyBlockGetter.INSTANCE,new BlockPos(x,y,z),Direction.UP))
			fail("Missing floor at "+x+", "+y+", "+z);
	}

	@Test
	void markedTilesAndButtonRemainUsableAcrossChunks() {
		assertEquals(new BlockPos(-4352,88,-597),PineRing.BUTTON);
		expect(0,87,17,Blocks.CHISELED_STONE_BRICKS);
		expect(0,88,17,Blocks.STONE_BUTTON);
		var button=at(0,88,17);
		assertEquals(AttachFace.FLOOR,button.getValue(BlockStateProperties.ATTACH_FACE));
		assertEquals(Direction.NORTH,button.getValue(BlockStateProperties.HORIZONTAL_FACING));
		assertFalse(button.getValue(BlockStateProperties.POWERED));
		expect(0,87,0,Blocks.POLISHED_ANDESITE);
		for (int i=0;i<5;i++) {
			var p=PineRing.station(i).subtract(PineRing.CENTRE);
			assertEquals(0,p.getY());
			expect(p.getX(),87,p.getZ(),Blocks.CHISELED_STONE_BRICKS);
		}
		for (int x=-12;x<=12;x++) for (int z=-12;z<=12;z++) {
			solid(x,87,z);
			for (int y=88;y<=100;y++) expect(x,y,z,Blocks.AIR);
		}
	}

	@Test
	void stoneAndTimberRoadClimbsAllTheWayFromTheLodestone() {
		assertEquals(new BlockPos(-4352,77,-517),PineRing.LANDING);
		expect(0,77,97,Blocks.LODESTONE);
		int steps=0;
		for (int z=97;z>=18;z--) {
			int mid=PineWalk.axis(z),h=PineWalk.deck(z);
			assertTrue(Math.abs(mid-PineWalk.axis(z+1))<=1);
			boolean up=h>PineWalk.deck(z+1);
			if (up) steps++;
			for (int x=mid-2;x<=mid+2;x++) {
				if (up) {
					assertTrue(at(x,h,z).getBlock() instanceof StairBlock);
					assertEquals(Direction.NORTH,at(x,h,z).getValue(StairBlock.FACING));
				} else solid(x,h,z);
				for (int y=h+1;y<=h+3;y++) expect(x,y,z,Blocks.AIR);
			}
		}
		assertEquals(10,steps);
		for (int x:new int[]{-2,2}) {
			expect(x,93,26,Blocks.LANTERN);
			assertTrue(at(x,93,26).getValue(BlockStateProperties.HANGING));
			expect(x,94,26,Blocks.IRON_CHAIN);
		}
	}

	@Test
	void swimmersCanClimbBackOntoTheJetty() {
		expect(12,75,65,Blocks.WATER);
		for (int y=76;y<=79;y++) {
			expect(12,y,65,Blocks.LADDER);
			assertEquals(Direction.EAST,at(12,y,65).getValue(BlockStateProperties.HORIZONTAL_FACING));
			expect(11,y,65,Blocks.STRIPPED_SPRUCE_LOG);
		}
		for (int x=8;x<=12;x++) for (int y=80;y<=81;y++) expect(x,y,65,Blocks.AIR);
	}

	@Test
	void glassVaultCoversTheCourtAndTheRidgeConcealsItFromSeaLevel() {
		for (int x=-19;x<=19;x++) for (int z=-19;z<=19;z++) {
			if (x*x+z*z>19*19) continue;
			int y=110;
			while (y>90 && at(x,y,z).isAir()) y--;
			expect(x,y,z,Blocks.GLASS);
		}
		expect(0,110,0,Blocks.GLASS);
		expect(21,88,0,Blocks.SMOOTH_QUARTZ_SLAB);
		expect(22,89,0,Blocks.CHISELED_QUARTZ_BLOCK);
		expect(22,90,0,Blocks.GLASS);
		for (int i=0;i<32;i++) {
			double angle=i*Math.PI/16;
			int crest=0;
			for (int r=95;r<=140;r++) crest=Math.max(crest,PineRing.ground(
					(int)Math.round(r*Math.cos(angle)),(int)Math.round(r*Math.sin(angle))));
			assertTrue(crest>100);
		}
		var p=PineRing.CENTRE;
		assertEquals(1,PineRing.weight(p.getX()+.5,p.getZ()+.5));
		assertEquals(0,PineRing.weight(p.getX()+187,p.getZ()));
		var reject=new RealmLandscape(RealmAtlas.DARK,p.getX(),p.getZ(),(x,y,z,s)->fail(),Blocks.SEA_LANTERN);
		assertFalse(PineRing.paint(reject));
	}
}
