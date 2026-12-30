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
import net.minecraft.world.level.block.state.properties.Half;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class SeaCavernTest {
	private static final int PLANE=69*47;

	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private final BlockState[] cave=capture(-88,136);

	// Keep one empty cell on each side so horizontal neighbours in the
	// support test never wrap round the box.
	private static int index(int x,int y,int z) {
		return (y+9)*PLANE+(z-138)*69+x+85;
	}

	private static BlockState[] capture(int left,int north) {
		var cells=new BlockState[PLANE*48];
		for (int x=left;x<=-18;x+=16) for (int z=north;z<=183;z+=16) {
			int a=x,b=z;
			SeaCavern.paint(new KingdomCanvas(3,a,b,(u,y,v,state)->{
				if ((u-a|v-b)>>>4!=0 || u< -84 || u> -18 || v<139 || v>183 || y< -9 || y>38)
					fail("Outside the cave plot at "+u+", "+y+", "+v);
				if (state.isAir() || y>0 && !state.getFluidState().isEmpty())
					fail("Disturbed the waterline with "+state);
				if (state.hasBlockEntity() || state.is(Blocks.AMETHYST_BLOCK))
					fail("Unsafe deposit "+state);
				cells[index(u,y,v)]=state;
			}));
		}
		return cells;
	}

	private BlockState at(int x,int y,int z) {
		var block=cave[index(x,y,z)];
		return block!=null ? block : (y<=0 ? Blocks.WATER : Blocks.AIR).defaultBlockState();
	}

	private void expect(int x,int y,int z,Block expected) {
		var state=at(x,y,z);
		if (!state.is(expected)) fail("Expected "+expected+" at "+x+", "+y+", "+z+" found "+state);
	}

	private void floor(int x,int y,int z) {
		assertTrue(at(x,y,z).isFaceSturdy(EmptyBlockGetter.INSTANCE,new BlockPos(x,y,z),Direction.UP),
				()->"Missing floor at "+x+", "+y+", "+z);
	}

	@Test
	void followTheQuartzToASingleExposedButton() {
		int[][] lanes={
				{-18,-37,156},{-38,-40,157},{-41,-43,158},{-44,-47,159},{-48,-50,160},
				{-51,-53,161},{-54,-55,162},{-56,-58,163},{-59,-62,164},{-63,-67,165}
		};
		for (var leg:lanes) {
			for (int x=leg[0];x>=leg[1];x--) for (int z=leg[2]-1;z<=leg[2]+1;z++) {
				floor(x,2,z);
				for (int y=3;y<=6;y++) expect(x,y,z,Blocks.AIR);
			}
		}
		for (int[] lamp:new int[][]{{-22,155},{-29,155},{-37,155},{-46,158},{-57,162},{-65,164}})
			expect(lamp[0],2,lamp[1],Blocks.SEA_LANTERN);
		assertEquals(new BlockPos(3092,68,173),SeaCavern.BUTTON);
		int count=0;
		for (var state:cave) if (state!=null && state.is(Blocks.POLISHED_BLACKSTONE_BUTTON)) count++;
		assertEquals(1,count);
		expect(-68,4,165,Blocks.POLISHED_BLACKSTONE_BUTTON);
		var state=at(-68,4,165);
		assertEquals(AttachFace.WALL,state.getValue(BlockStateProperties.ATTACH_FACE));
		assertEquals(Direction.EAST,state.getValue(BlockStateProperties.HORIZONTAL_FACING));
		assertFalse(state.getValue(BlockStateProperties.POWERED));
		expect(-69,4,165,Blocks.CHISELED_QUARTZ_BLOCK);
		assertTrue(at(-69,4,165).isFaceSturdy(EmptyBlockGetter.INSTANCE,SeaCavern.BUTTON.west(),Direction.EAST));
	}

	private void climb(int x,int z,Direction uphill) {
		for (int i=0;i<2;i++) {
			int v=z+uphill.getStepZ()*i;
			var state=at(x,1+i,v);
			assertTrue(state.getBlock() instanceof StairBlock && state.getValue(StairBlock.FACING)==uphill
					&& state.getValue(StairBlock.HALF)==Half.BOTTOM);
			floor(x,i,v);
			for (int y=2+i;y<=4+i;y++) expect(x,y,v,Blocks.AIR);
		}
		int top=z+uphill.getStepZ()*2;
		floor(x,2,top);
		for (int y=3;y<=4;y++) expect(x,y,top,Blocks.AIR);
	}

	@Test
	void diveThroughTheSouthTunnelAndExitEachPoolWithoutBreakingStone() {
		for (int x=-58;x<=-56;x++) {
			for (int z=168;z<=183;z++) for (int y=-4;y<=2;y++)
				expect(x,y,z,y<=0 ? Blocks.WATER : Blocks.AIR);
			climb(x,167,Direction.NORTH);
		}
		for (int x=-47;x<=-46;x++) climb(x,154,Direction.SOUTH);
		for (int x=-24;x<=-23;x++) climb(x,160,Direction.NORTH);
	}

	@Test
	void everyOutcropAndQuartzRibIsSupportedOnEitherChunkAlignment() {
		var tiles=capture(-96,128);
		int[] queue=new int[tiles.length];
		int count=0,tail=0;
		for (int i=0;i<tiles.length;i++) {
			if (cave[i]!=tiles[i]) fail("Section missing on a chunk cut at "+i);
			if (tiles[i]==null) continue;
			count++;
			if (i<PLANE) {
				queue[tail++]=i;
				tiles[i]=null;
			}
		}
		int[] offsets={1,-1,69,-69,PLANE,-PLANE};
		for (int head=0;head<tail;head++) for (int offset:offsets) {
			int j=queue[head]+offset;
			if (j<0 || j>=tiles.length || tiles[j]==null) continue;
			queue[tail++]=j;
			tiles[j]=null;
		}
		assertEquals(count,tail,"Disconnected section over water");
	}
}
