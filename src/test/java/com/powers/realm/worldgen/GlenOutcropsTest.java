package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class GlenOutcropsTest {
	private static final int W=161,H=90;
	private static final Map<Integer,BlockState> rock=new HashMap<>();

	@BeforeAll static void sample() {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
		// Real local offsets for the glen centred at -1900,920.
		capture(-84,-88,rock);
	}

	private static int cell(int x,int y,int z) {
		return ((z+80)*W+x+80)*H+y;
	}

	private static void capture(int left,int north,Map<Integer,BlockState> data) {
		for (int a=left;a<=80;a+=16) for (int b=north;b<=80;b+=16) {
			int u=a,v=b;
			GlenOutcrops.paint(new KingdomCanvas(6,u,v,(x,y,z,s)->{
				if ((x-u|z-v)>>>4!=0 || Math.abs(x)>80 || Math.abs(z)>80 || y<14 || y>=H)
					fail("Cut outside cliff at "+x+", "+y+", "+z);
				if (x>=-39 && x<=-23 && z>=-38 && z<=-22 && y<=25
						|| Math.abs(x)<=15 && z>=-52 && z<=36
						|| x>=16 && x<=42 && z>=-10 && z<=26)
					fail("Overlap with spring, arch, meadow or fox cover at "+x+", "+y+", "+z);
				if (!s.getFluidState().isEmpty() || s.hasBlockEntity() || s.getBlock() instanceof FallingBlock)
					fail("Unsafe material "+s);
				if (s.getBlock() instanceof LeavesBlock && !s.getValue(LeavesBlock.PERSISTENT))
					fail("Decaying needles");
				data.put(cell(x,y,z),s);
			}));
		}
	}

	@Test void reliefTravelsAcrossSeamsWithoutTouchingTheCopse() {
		var shifted=new HashMap<Integer,BlockState>();
		capture(-96,-96,shifted);
		if (!rock.equals(shifted)) fail("The shape of the cliff depends on a chunk boundary");
		for (int a=-84;a<=80;a+=16) for (int b=-88;b<=80;b+=16)
			GlenCopse.paint(new KingdomCanvas(6,a,b,(x,y,z,s)->{
				if (Math.abs(x)<=80 && Math.abs(z)<=80 && rock.containsKey(cell(x,y,z)))
					fail("Tree clipped at "+x+", "+y+", "+z);
			}));
	}

	private static boolean soft(BlockState state) {
		return state.isAir() || state.is(Blocks.FERN) || state.is(Blocks.FLOWERING_AZALEA)
				|| state.is(Blocks.PALE_HANGING_MOSS) || state.is(Blocks.HANGING_ROOTS) || state.is(Blocks.GLOW_LICHEN);
	}

	@Test void everyMossTailHasARootAndOneTip() {
		int ends=0;
		for (var entry:rock.entrySet()) {
			var block=entry.getValue();
			if (!block.is(Blocks.PALE_HANGING_MOSS)) continue;
			int pos=entry.getKey();
			var above=rock.get(pos+1);
			var below=rock.get(pos-1);
			assertTrue(above!=null && (above.is(Blocks.PALE_HANGING_MOSS) || above.is(Blocks.ROOTED_DIRT)));
			boolean tip=below==null || !below.is(Blocks.PALE_HANGING_MOSS);
			assertEquals(tip,block.getValue(BlockStateProperties.TIP));
			if (tip) ends++;
		}
		assertTrue(ends>=10);
	}

	@Test void bothHollowsAreAccessibleButNotTheOutsideSlope() {
		// Follow real cave floors below the overhangs. Allow a one-block
		// gap, diagonal hops and unlimited drops, even across the pool.
		boolean[] solid=new boolean[W*W*H],seen=new boolean[solid.length];
		for (int x=-80;x<=80;x++) for (int z=-80;z<=80;z++) {
			int top=PinkGlen.surface(x,z);
			for (int i=0;i<=top;i++) solid[cell(x,i,z)]=true;
		}
		rock.forEach((i,s)->solid[i]=!soft(s));
		var queue=new ArrayDeque<Integer>();
		queue.add(cell(0,14,0));
		seen[queue.element()]=true;
		while (!queue.isEmpty()) {
			int p=queue.remove(),x=p/H%W-80,z=p/H/W-80;
			if (Math.abs(x)==80 || Math.abs(z)==80) fail("Sheep escape at "+x+", "+p%H+", "+z);
			for (int a=-1;a<=1;a++) for (int b=-1;b<=1;b++) {
				int n=p+(a+b*W)*H;
				if (solid[n+1] && solid[n+2]) continue;
				if (solid[n+1]) n++;
				while (!solid[n]) n--;
				if (!seen[n]) {
					seen[n]=true;
					queue.add(n);
				}
			}
		}
		assertTrue(seen[cell(66,20,-2)]);
		assertTrue(seen[cell(-64,19,6)]);
		assertTrue(seen[cell(0,19,-47)]);
		assertTrue(seen[cell(0,14,32)]);
	}
}
