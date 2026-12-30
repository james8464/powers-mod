package com.powers.realm.worldgen;

import com.powers.StillMirrorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class PinkGlenTest {
	private static final int X=-1900,Z=920;
	private final Map<Long,BlockState[]> chunks=new HashMap<>();

	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private static BlockState[] tile(int a,int b) {
		var data=new BlockState[256*96];
		var land=new RealmLandscape(RealmAtlas.BETWEEN,a,b,(x,y,z,state)->{
			if ((x-a|z-b)>>>4!=0) fail("Escaped the glen chunk at "+x+", "+y+", "+z);
			if (y>=64 && y<160) data[(y-64)*256+(z-b)*16+x-a]=state;
		},Blocks.SEA_LANTERN);
		assertTrue(PinkGlen.paint(land));
		return data;
	}

	private BlockState at(int x,int y,int z) {
		int a=(X+x)&~15,b=(Z+z)&~15;
		long key=((long)a<<32)|(b&0xffff_ffffL);
		var state=chunks.computeIfAbsent(key,k->tile(a,b))[y*256+(Z+z-b)*16+X+x-a];
		return state==null ? Blocks.AIR.defaultBlockState() : state;
	}

	private void expect(int x,int y,int z,Block block) {
		var state=at(x,y,z);
		if (!state.is(block)) fail("Expected "+block+" at "+x+", "+y+", "+z+" found "+state);
	}

	private void safe(BlockPos feet) {
		int x=feet.getX()-X,y=feet.getY()-64,z=feet.getZ()-Z;
		expect(x,y-1,z,Blocks.GRASS_BLOCK);
		expect(x,y,z,Blocks.AIR);
		expect(x,y+1,z,Blocks.AIR);
	}

	@Test
	void animalsHaveGrassAndClearanceAndTheFoxesHaveShade() {
		expect(0,14,32,Blocks.LODESTONE);
		for (int x=-1;x<=1;x++) {
			expect(x,15,32,Blocks.AIR);
			expect(x,16,32,Blocks.AIR);
		}
		safe(PinkGlen.SHEEP);
		safe(PinkGlen.EWE);
		safe(PinkGlen.LAMB);
		for (var feet:new BlockPos[]{PinkGlen.FOX,PinkGlen.KIT}) {
			safe(feet);
			var branch=at(feet.getX()-X,feet.getY()-64+2,feet.getZ()-Z);
			assertTrue(branch.is(Blocks.SPRUCE_LEAVES) && branch.getValue(LeavesBlock.PERSISTENT));
		}
		for (int x=0;x<=11;x++) for (int z=-1;z<=1;z++) {
			expect(x,14,z,Blocks.GRASS_BLOCK);
			for (int y=15;y<=17;y++) expect(x,y,z,Blocks.AIR);
			if (x>=9) assertFalse(at(x,18,z).isAir());
		}
		int tulips=0,peonies=0;
		for (int x=-10;x<=19;x++) for (int z=-9;z<=11;z++) {
			int y=PinkGlen.surface(x,z);
			var state=at(x,y+1,z);
			if (state.is(Blocks.PINK_TULIP)) tulips++;
			if (state.is(Blocks.PEONY)) {
				peonies++;
				expect(x,y,z,Blocks.GRASS_BLOCK);
				expect(x,y+2,z,Blocks.PEONY);
				assertEquals(DoubleBlockHalf.UPPER,at(x,y+2,z).getValue(BlockStateProperties.DOUBLE_BLOCK_HALF));
			}
		}
		assertTrue(tulips>=50 && peonies>=10);
	}

	@Test
	void followTheGrassAndFiveShallowRisersToTheMouth() {
		for (int x=-15;x<=15;x++) for (int z=-52;z<=-28;z++)
			assertEquals(19,PinkGlen.surface(x,z));
		for (int x=-2;x<=2;x++) {
			int y=14;
			for (int z=34;z>=-28;z--) {
				boolean step=z==-12 || z==-16 || z==-19 || z==-23 || z==-26;
				if (step) y++;
				assertEquals(y,PinkGlen.surface(x,z));
				var floor=at(x,y,z);
				if (step) {
					assertTrue(floor.getBlock() instanceof StairBlock && floor.getValue(StairBlock.FACING)==Direction.NORTH);
					expect(x,y-1,z,Blocks.STONE);
					expect(x,y+2,z+1,Blocks.AIR);
				} else {
					assertTrue(floor.is(Blocks.DIRT_PATH) || floor.isFaceSturdy(EmptyBlockGetter.INSTANCE,BlockPos.ZERO,Direction.UP),
							()->"Gap on the way to Violet at "+floor);
				}
				for (int dy=1;dy<=3;dy++) expect(x,y+dy,z,Blocks.AIR);
			}
		}
	}

	@Test
	void grazingRangeClosesAtTheRockEvenWithDiagonalJumps() {
		// Flood the terrain without trees or the gate. Allow diagonal
		// one-block jumps and unlimited drops, even across the stream.
		int width=161;
		int[] queue=new int[width*width],ground=new int[queue.length];
		boolean[] seen=new boolean[queue.length];
		for (int i=0;i<ground.length;i++) ground[i]=PinkGlen.surface(i%width-80,i/width-80);
		queue[0]=queue.length/2;
		seen[queue[0]]=true;
		int size=1;
		for (int head=0;head<size;head++) {
			int p=queue[head];
			if (Math.abs(p%width-80)==80 || Math.abs(p/width-80)==80) fail("The flock can reach the outer slope");
			for (int a=-1;a<=1;a++) for (int b=-1;b<=1;b++) {
				int next=p+a+b*width;
				if (!seen[next] && ground[next]<=ground[p]+1) {
					seen[next]=true;
					queue[size++]=next;
				}
			}
		}
		assertTrue(size>9000);
		for (var pos:new BlockPos[]{PinkGlen.EWE,PinkGlen.LAMB,PinkGlen.LANDING,RoseGate.TRIGGER,PinkGlen.FOX})
			assertTrue(seen[(pos.getZ()-Z+80)*width+pos.getX()-X+80]);
	}

	@Test
	void aSingleSpringFeedsAContainedOneBlockDeepStreamAndPool() {
		expect(-32,18,-16,Blocks.OAK_WOOD);
		expect(-27,24,-31,Blocks.COAL_ORE);
		assertTrue(PinkGlen.surface(-38,-43)>45);
		expect(-30,18,-30,Blocks.WATER);
		assertTrue(at(-30,18,-30).getFluidState().isSource());
		for (var d:Direction.Plane.HORIZONTAL) {
			var wall=at(-30+d.getStepX(),18,-30+d.getStepZ());
			assertTrue(wall.isFaceSturdy(EmptyBlockGetter.INSTANCE,BlockPos.ZERO,d.getOpposite()));
		}
		for (int y=14;y<=17;y++) assertTrue(at(-30,y,-30).getFluidState().isFalling());
		int water=0;
		for (int x=-40;x<=-7;x++) for (int z=-37;z<=42;z++) {
			var fluid=at(x,13,z).getFluidState();
			if (fluid.isEmpty()) continue;
			water++;
			assertTrue(fluid.isSource());
			assertTrue(at(x,12,z).isFaceSturdy(EmptyBlockGetter.INSTANCE,BlockPos.ZERO,Direction.UP));
			for (var d:Direction.Plane.HORIZONTAL) {
				var next=at(x+d.getStepX(),13,z+d.getStepZ());
				assertTrue(next.getFluidState().isSource() || next.isFaceSturdy(EmptyBlockGetter.INSTANCE,BlockPos.ZERO,d.getOpposite()));
			}
		}
		assertTrue(water>=350);
	}

	@Test
	void onlyTheWesternIsletCanReplaceTheMirror() {
		assertEquals(1.,PinkGlen.weight(X+.5,Z+.5));
		assertEquals(0.,PinkGlen.weight(X+221,Z));
		assertEquals(0.,PinkGlen.weight(8,920));
		assertEquals(StillMirrorBlock.surface(),at(176,0,0));
		assertFalse(PinkGlen.paint(new RealmLandscape(RealmAtlas.BETWEEN,0,912,
				(x,y,z,s)->fail("Touched the lesson reach"),Blocks.SEA_LANTERN)));
		assertFalse(PinkGlen.paint(new RealmLandscape(RealmAtlas.LIGHT,X&~15,Z&~15,
				(x,y,z,s)->fail("Touched another realm"),Blocks.SEA_LANTERN)));
	}
}
