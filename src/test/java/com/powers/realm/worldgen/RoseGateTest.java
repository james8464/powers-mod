package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class RoseGateTest {
	private static final int WIDTH=33,LAYER=WIDTH*27;
	private static BlockState[] gate;

	@BeforeAll static void setup() {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
		// Pink Glen's real chunk grid, relative to the meadow's centre.
		gate=capture(-20,-56);
	}

	private static int index(int x,int y,int z) {
		return (y+1)*LAYER+(z+13)*WIDTH+x+16;
	}

	private static BlockState[] capture(int left,int north) {
		var result=new BlockState[29*LAYER];
		for (int a=left;a<=15;a+=16) for (int b=north;b<=-28;b+=16) {
			int u=a,v=b;
			RoseGate.paint(new KingdomCanvas(6,a,b,(x,y,z,s)->{
				if ((x-u|z-v)>>>4!=0 || Math.abs(x)>15 || z< -52 || z> -28 || y<19 || y>45)
					fail("Outside the gate at "+x+", "+y+", "+z);
				if (s.hasBlockEntity() || s.getBlock() instanceof FallingBlock || !s.getFluidState().isEmpty())
					fail("Unsafe detail "+s);
				result[index(x,y-19,z+40)]=s;
			}));
		}
		return result;
	}

	private static BlockState at(int x,int y,int z) {
		var state=gate[index(x,y,z)];
		return state==null?Blocks.AIR.defaultBlockState():state;
	}

	@Test void theMeadowLeadsOntoThreeLevelStones() {
		assertEquals(new BlockPos(-1900,83,873),RoseGate.TRIGGER);
		for (int z=-8;z<=12;z++) {
			int w=z<=-7?1:2;
			for (int x=-w;x<=w;x++) {
				var pos=new BlockPos(x,0,z);
				assertTrue(at(x,0,z).isFaceSturdy(EmptyBlockGetter.INSTANCE,pos,Direction.UP),"Gap at "+pos);
				if (z==-7) assertTrue(at(x,0,z).is(Blocks.CHISELED_POLISHED_BLACKSTONE));
				for (int y=1;y<=4;y++) if (!at(x,y,z).isAir()) fail("Blocked at "+pos.above(y));
			}
		}
	}

	@Test void theFieldFitsTheSevenRowsOfTheWoolRim() {
		int[] widths={3,5,7,7,7,5,3};
		for (int y=1;y<=7;y++) {
			int end=widths[y-1]/2;
			assertTrue(at(-end-1,y,-7).is(Blocks.WOOL.pink()));
			assertTrue(at(end+1,y,-7).is(Blocks.WOOL.pink()));
			for (int x=-end;x<=end;x++) {
				for (int z=-8;z<=-6;z++) if (!at(x,y,z).isAir()) fail("Clipped field "+new BlockPos(x,y,z));
				assertTrue(at(x,y,-9).is(Blocks.STAINED_GLASS.magenta()) || at(x,y,-9).is(Blocks.STAINED_GLASS.purple()));
			}
		}
		assertTrue(at(0,8,-7).is(Blocks.PEARLESCENT_FROGLIGHT));
	}

	@Test void theBellAndBothEarsStayAttachedAcrossSeams() {
		var other=capture(-16,-64);
		int[] queue=new int[other.length];
		int n=0,solid=0;
		for (int i=0;i<other.length;i++) {
			if (gate[i]!=other[i]) fail("Chunk seam changed sculpture at "+i);
			if (other[i]==null || other[i].isAir()) continue;
			solid++;
			if (i<2*LAYER) {
				queue[n++]=i;
				other[i]=null;
			}
		}
		int[] offsets={1,-1,WIDTH,-WIDTH,LAYER,-LAYER};
		for (int i=0;i<n;i++) for (int d:offsets) {
			int j=queue[i]+d;
			if (other[j]==null || other[j].isAir()) continue;
			queue[n++]=j;
			other[j]=null;
		}
		assertEquals(solid,n,"Detached part");
		assertTrue(at(-14,7,8).is(Blocks.OCHRE_FROGLIGHT));
		assertTrue(at(-5,13,8).is(Blocks.PEARLESCENT_FROGLIGHT));
		assertTrue(at(5,14,8).is(Blocks.PEARLESCENT_FROGLIGHT));
	}
}
