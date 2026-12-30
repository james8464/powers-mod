package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class FerryArchesTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private final Map<BlockPos,BlockState> blocks=new HashMap<>();

	@Test
	void pairedJewelsVisibleFromArrivalAndPortalPlanesUnbroken() {
		for (int x=-56;x<=56;x+=16) for (int z=-56;z<=56;z+=16)
			PrismCourt.paint(new KingdomCanvas(2,x,z,(a,y,b,s)->{
				if(y<1 || y>26) return;
				var p=new BlockPos(a,y,b);
				if (s.isAir()) blocks.remove(p);
				else blocks.put(p,s);
			}));
		for (int turn=0;turn<4;turn++) {
			var front=rotate(0,23,-51,turn);
			for (int y=1;y<=21;y++) assertNull(blocks.get(rotate(0,y,-51,turn)));
			for (int y=20;y<=26;y++) assertNull(blocks.get(rotate(0,y,-44,turn)));
			for (int side:new int[]{-1,1}) {
				assertSame(blocks.get(front).getBlock(),blocks.get(rotate(side*6,5,-51,turn)).getBlock());
				assertTrue(blocks.get(rotate(side*6,1,-51,turn)).is(Blocks.POLISHED_TUFF));
			}
			var corner=rotate(36,23,-37,turn);
			for (int side:new int[]{-1,1}) {
				checkJewel(rotate(10*side,10,-40,turn),front);
				checkJewel(rotate(side<0?18:37,10,side<0?-37:-18,turn),corner);
			}
		}
		for(int x=-55;x<=55;x++) for(int z=-55;z<=55;z++) {
			double radius=Math.hypot(x,z);
			if(radius<54 || radius>=56) continue;
			double spoke=Math.atan2(x,-z)*4/Math.PI;
			int u=Math.abs((int)Math.round((spoke-Math.round(spoke))*41.6));
			if(u>7) continue;
			int top=22-Math.max(0,u-1)/2-Math.max(0,u-3)-Math.max(0,u-6);
			assertTrue(blocks.get(new BlockPos(x,top,z)).is(Blocks.OBSIDIAN));
			for(int y=1;y<top;y++) {
				var p=new BlockPos(x,y,z);
				var portal=blocks.get(p);
				assertInstanceOf(NetherPortalBlock.class,portal.getBlock(),p::toString);
				assertEquals(Math.abs(x)>Math.abs(z)?Direction.Axis.Z:Direction.Axis.X,
						portal.getValue(NetherPortalBlock.AXIS),p::toString);
			}
		}
	}

	private static BlockPos rotate(int x,int y,int z,int turns) {
		for (int i=0;i<turns;i++) {
			int temp=x;
			x=-z;
			z=temp;
		}
		return new BlockPos(x,y,z);
	}

	private void checkJewel(BlockPos centre, BlockPos crest) {
		assertTrue(blocks.get(centre).is(Blocks.SEA_LANTERN));
		assertSame(blocks.get(crest).getBlock(),blocks.get(centre.above(3)).getBlock());
		assertSame(blocks.get(crest).getBlock(),blocks.get(centre.below(3)).getBlock());
		assertNull(blocks.get(centre.below(4)));
		assertNull(blocks.get(centre.above(4)));
		// The landing's roof posts can hide a complete pair at diagonal gates.
		for(int step=0;step<=512;step++) {
			double t=step/512.;
			var p=BlockPos.containing(.5+centre.getX()*t,5.62+(10.5-5.62)*t,.5+centre.getZ()*t);
			if (blocks.containsKey(p)) {
				assertTrue(p.distManhattan(centre)<=2,()->centre+" hidden by "+blocks.get(p)+" at "+p);
				return;
			}
		}
		fail("No jewel at "+centre);
	}
}
