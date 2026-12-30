package com.powers.realm.worldgen;

import com.powers.StillMirrorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.util.HashMap;
import java.util.Map;

import static com.powers.realm.worldgen.StillwaterHollow.CENTRE;
import static com.powers.realm.worldgen.StillwaterHollow.WATER;
import static com.powers.realm.worldgen.StillwaterHollow.ground;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class StillwaterHollowTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private final Map<Long,BlockState[]> chunks=new HashMap<>();

	private static BlockState[] tile(int a,int b) {
		var data=new BlockState[352*256];
		var land=new RealmLandscape(RealmAtlas.BETWEEN,a,b,(x,y,z,state)->{
			if (((x-a|z-b)>>>4)!=0 || y< -32 || y>=320) fail("Outside chunk at "+x+", "+y+", "+z);
			data[(y+32)*256+(z-b)*16+x-a]=state;
		},Blocks.SEA_LANTERN);
		assertTrue(StillwaterHollow.paint(land));
		return data;
	}

	private BlockState at(int x,int y,int z) {
		int u=CENTRE.getX()+x,v=CENTRE.getZ()+z,a=u&~15,b=v&~15;
		var tile=chunks.computeIfAbsent(((long)a<<32)|(b&0xffff_ffffL),k->tile(a,b));
		var state=tile[(y+32)*256+(v-b)*16+u-a];
		return state==null ? Blocks.AIR.defaultBlockState() : state;
	}

	private void expect(int x,int y,int z,Block block) {
		var state=at(x,y,z);
		if (!state.is(block)) fail("Expected "+block+" at "+x+", "+y+", "+z+" found "+state);
	}

	@Test
	void landingHasAnUnbrokenGrassyApproachToDeepWater() {
		assertEquals(new BlockPos(-5418,75,-657),StillwaterHollow.LANDING);
		expect(62,75,143,Blocks.LODESTONE);
		for (int x=61;x<=63;x++) for (int z=142;z<=144;z++) {
			assertEquals(75,ground(x,z));
			expect(x,76,z,Blocks.AIR);
			expect(x,77,z,Blocks.AIR);
		}
		int previous=75,shore=0;
		for (int z=142;z>=70;z--) {
			int y=ground(62,z);
			assertTrue(Math.abs(previous-y)<=1);
			if (y<WATER) {
				shore=z+1;
				expect(62,WATER,z,Blocks.WATER);
				break;
			}
			expect(62,y,z,Blocks.GRASS_BLOCK);
			expect(62,y+1,z,Blocks.AIR);
			expect(62,y+2,z,Blocks.AIR);
			previous=y;
		}
		assertTrue(shore>=90 && shore<=108);
		int bed=ground(23,-24);
		assertTrue(WATER-bed>=45);
		for (int y=bed+1;y<=WATER;y++) expect(23,y,-24,Blocks.WATER);
	}

	@Test
	void theSeatBackAndApproachSurviveTheChunkBoundary() {
		assertEquals(new BlockPos(-5584,76,-796),StillwaterHollow.SEAT);
		expect(-104,76,4,Blocks.POLISHED_BLACKSTONE_STAIRS);
		assertEquals(Direction.WEST,at(-104,76,4).getValue(StairBlock.FACING));
		expect(-105,77,4,Blocks.CHISELED_POLISHED_BLACKSTONE);
		for (int x=-103;x<=-101;x++) {
			expect(x,75,4,Blocks.GRASS_BLOCK);
			expect(x,76,4,Blocks.AIR);
			expect(x,77,4,Blocks.AIR);
		}
		for (int x=-103;x< -84;x++) assertTrue(Math.abs(ground(x,4)-ground(x+1,4))<=1);
		assertTrue(ground(-83,4)<WATER);
	}

	@Test
	void threeSummitsAndTheCutInTheWesternRidgeStayAboveTheTreeLine() {
		for (var p:new int[][]{{83,-222},{-210,-37},{-82,212}}) {
			int x=p[0],z=p[1],top=ground(x,z);
			assertTrue(top>225 && top<300);
			expect(x,-32,z,Blocks.BEDROCK);
			for (int y=-31;y<=top;y++) assertFalse(at(x,y,z).isAir());
		}
		assertTrue(ground(-200,-67)-ground(-209,-53)>25);
		for (int i=0;i<64;i++) {
			double a=i*Math.PI/32;
			int crest=0;
			for (int r=180;r<=260;r++) crest=Math.max(crest,
					ground((int)Math.round(r*Math.cos(a)),(int)Math.round(r*Math.sin(a))));
			assertTrue(crest>120);
		}
	}

	@Test
	void theSeafloorAtMirrorHeightIsStillUnderwater() {
		int z=100;
		while (z>0 && ground(62,z)>64) z--;
		assertEquals(64,ground(62,z));
		expect(62,65,z,Blocks.WATER);
		assertFalse(at(62,64,z).is(StillMirrorBlock.surface().getBlock()));
		assertEquals(StillMirrorBlock.surface(),at(337,64,0));
		assertEquals(1,StillwaterHollow.weight(CENTRE.getX(),CENTRE.getZ()));
		assertEquals(0,StillwaterHollow.weight(CENTRE.getX()+366,CENTRE.getZ()));
		var outside=new RealmLandscape(RealmAtlas.BETWEEN,CENTRE.getX()+380,CENTRE.getZ(),(x,y,v,s)->fail(),Blocks.SEA_LANTERN);
		assertFalse(StillwaterHollow.paint(outside));
	}
}
