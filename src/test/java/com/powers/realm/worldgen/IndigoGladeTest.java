package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class IndigoGladeTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private static final ColourKingdom CITY=ColourKingdom.INDIGO;
	private final Set<Long> chunks=new HashSet<>();
	private final BlockState[][][] route=new BlockState[101][42][24];

	private BlockState state(BlockPos pos) {
		int cx=pos.getX()&~15,cz=pos.getZ()&~15;
		if (chunks.add(((long)cx<<32) | (cz&0xffffffffL))) {
			new RealmLandscape(RealmAtlas.BETWEEN,cx,cz,StoneFinish.dress(RealmAtlas.BETWEEN,(x,y,z,s)->{
				if (x<cx || x>=cx+16 || z<cz || z>=cz+16) fail("Escaped chunk at "+x+", "+z);
				int u=CITY.x()-x,d=CITY.z()-z;
				if (u>=0 && u<=100 && d>=294 && d<=335 && y>=64 && y<88) route[u][d-294][y-64]=s;
			}),Blocks.SEA_LANTERN).paint();
		}
		var s=route[CITY.x()-pos.getX()][CITY.z()-pos.getZ()-294][pos.getY()-64];
		return s==null ? Blocks.AIR.defaultBlockState() : s;
	}

	@Test
	void theWoodlandForkCanBeWalkedFromTheNorthBridgeWithoutJumping() {
		int d=299,y=71;
		for (int u=0;u<=100;u++) {
			int next=IndigoGlade.trail(u);
			assertTrue(Math.abs(next-d)<=1);
			int top=step(u,d,y);
			if (u>=6) for (int lane=Math.min(next,d)-1;lane<=Math.max(next,d)+1;lane++)
				assertEquals(top,step(u,lane,u==6 && lane==298 ? 70 : y));
			y=top;
			d=next;
		}
		assertEquals(new BlockPos(-1244,80,-3373),new BlockPos(CITY.x()-100,y,CITY.z()-d));
		for (int u=44;u<=66;u++) for (int row=318;row<=334;row++) {
			var water=new BlockPos(CITY.x()-u,77,CITY.z()-row);
			if (!state(water).is(Blocks.WATER)) continue;
			for (var side:Direction.Plane.HORIZONTAL) {
				var bank=water.relative(side);
				assertTrue(state(bank).is(Blocks.WATER) || state(bank).isSolidRender(),()->"Leak at "+bank);
			}
		}
		assertTrue(state(new BlockPos(CITY.x()-55,77,CITY.z()-326)).is(Blocks.WATER));
	}

	private int step(int u,int d,int y) {
		var p=new BlockPos(CITY.x()-u,y,CITY.z()-d);
		var floor=state(p);
		assertTrue(floor.is(Blocks.DIRT_PATH) || floor.isFaceSturdy(EmptyBlockGetter.INSTANCE,p,Direction.UP),
				()->"Missing path at "+p+" on "+floor);
		var above=state(p.above());
		if (above.getBlock() instanceof StairBlock) {
			assertTrue(above.getValue(StairBlock.HALF)==Half.BOTTOM && above.getValue(StairBlock.FACING)==Direction.WEST);
			clear(p.above(2));
			clear(p.above(3));
			clear(p.east().above(3));
			return y+1;
		}
		clear(p.above());
		clear(p.above(2));
		return y;
	}

	private void clear(BlockPos p) {
		assertTrue(state(p).getCollisionShape(EmptyBlockGetter.INSTANCE,p).isEmpty(),()->"Obstruction "+p+" on "+state(p));
	}

	@Test
	void theGladeLeavesAllTowerColumnsOpenAndRootsBothKindsOfTreeInSoil() {
		Set<BlockPos> roots=new HashSet<>(),turf=new HashSet<>(),oaks=new HashSet<>(),birches=new HashSet<>();
		for (int i=-184;i<0;i+=16) for (int j=-360;j< -276;j+=16) {
			var c=new KingdomCanvas(5,i,j,(x,y,z,s)->{
				var p=new BlockPos(x,y,z);
				if (Math.abs(x+118)<=17 && Math.abs(z+309)<=17) {
					if (y>16 && !s.isAir()) fail("Intrusion above the spire plot at "+p);
					if (y==16 && s.is(Blocks.GRASS_BLOCK)) turf.add(p);
				}
				if (s.is(Blocks.ROOTED_DIRT)) roots.add(p);
				if (s.is(Blocks.BIRCH_LOG)) birches.add(p);
				if (s.is(Blocks.OAK_LOG)) oaks.add(p);
			});
			for (int x=i;x<i+16;x++) for (int z=j;z<j+16;z++) {
				if (Math.abs(x+118)<=17 && Math.abs(z+309)<=17)
					assertTrue(IndigoGlade.terrain(c,x,z,42,RealmLandscape.hash(x,z)));
			}
			IndigoGlade.paint(c);
		}
		assertEquals(35*35,turf.size());
		assertTrue(roots.size()>=95 && !oaks.isEmpty() && !birches.isEmpty());
		for (var root:roots) {
			assertTrue(oaks.contains(root.above()) || birches.contains(root.above()));
			var c=new KingdomCanvas(5,root.getX(),root.getZ(),(x,y,z,s)->{
				if (y!=root.getY()) return;
				if (s.is(Blocks.GRASS_BLOCK)) turf.add(root);
				else turf.remove(root);
			});
			assertTrue(IndigoGlade.terrain(c,root.getX(),root.getZ(),42,RealmLandscape.hash(root.getX(),root.getZ())));
			assertTrue(turf.contains(root),()->"Detached roots at "+root);
		}
	}
}
