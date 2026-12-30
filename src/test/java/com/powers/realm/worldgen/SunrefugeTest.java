package com.powers.realm.worldgen;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import org.junit.jupiter.api.Test;

import static com.powers.realm.worldgen.Sunrefuge.FORK;
import static com.powers.realm.worldgen.Sunrefuge.LANDING;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class SunrefugeTest {
	static {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	private final Map<Long,BlockState[]> chunks=new HashMap<>();

	private BlockState at(BlockPos pos) {
		int x=pos.getX()&~15,z=pos.getZ()&~15;
		var column=chunks.computeIfAbsent(((long)x<<32)|(z&0xffffffffL),key->{
			var tile=new BlockState[256*52];
			new RealmLandscape(RealmAtlas.BETWEEN,x,z,StoneFinish.dress(RealmAtlas.BETWEEN,(a,y,b,state)->{
				if ((a-x|b-z)>>>4!=0) fail("Escaped Sunrefuge chunk");
				if (y>=64 && y<116) tile[((y-64)<<8)+(b-z)*16+a-x]=state;
			}),Blocks.SEA_LANTERN).paint();
			return tile;
		});
		var state=column[((pos.getY()-64)<<8)+(pos.getZ()-z)*16+pos.getX()-x];
		return state==null?Blocks.AIR.defaultBlockState():state;
	}

	private void walk(BlockPos pos,Direction rising) {
		assertTrue(at(pos).isFaceSturdy(EmptyBlockGetter.INSTANCE,pos,Direction.UP),
				()->"Missing footing at "+pos+" "+at(pos));
		if (rising!=null) {
			var step=at(pos.above());
			assertTrue(step.getBlock() instanceof StairBlock && step.getValue(StairBlock.FACING)==rising
					&& step.getValue(StairBlock.HALF)==Half.BOTTOM,()->"Broken stair at "+pos+" "+step);
		}
		for (int h=rising==null?1:2;h<=3;h++) {
			var p=pos.above(h);
			assertTrue(at(p).getCollisionShape(EmptyBlockGetter.INSTANCE,p).isEmpty() && at(p).getFluidState().isEmpty(),
					()->"Headroom at "+p+" "+at(p));
		}
	}

	@Test void fromTheWesternWardsThroughTheOakGate() {
		assertEquals(new BlockPos(742,80,-3248),LANDING);
		assertTrue(at(LANDING).is(Blocks.LODESTONE));
		for (int z=149;z>=0;z--) {
			int x=Sunrefuge.lane(z);
			assertTrue(Math.abs(x-Sunrefuge.lane(z-1))<=1);
			int d=Math.clamp((z-52)/3,0,10);
			boolean step=z>=55 && z<=82 && (z-55)%3==0;
			for (int i=-2;i<=2;i++) walk(FORK.offset(x+i,-d,z),step?Direction.NORTH:null);
		}
		for (int s:new int[]{-1,1}) {
			assertTrue(at(FORK.offset(7*s,7,39)).is(Blocks.GOLD_BLOCK));
			assertTrue(at(FORK.offset(7*s,10,39)).is(Blocks.WOOL.white()));
			assertTrue(at(FORK.offset(7*s,2,39)).is(Blocks.LANTERN));
		}
	}

	@Test void eitherTurnAtTheSignIsWalkable() {
		for (int d=-2;d<=2;d++) {
			for (int x=1;x<=20;x++) walk(FORK.offset(x,0,d),null);
			for (int w=1;w<=34;w++) {
				int up=Math.clamp((w-8)/3,0,4)+Math.clamp(w-24,0,10);
				boolean step=w>=10 && w<=19 && (w-10)%3==0 || w>=24 && w<=33;
				walk(FORK.offset(-w,up,d),step?Direction.WEST:null);
			}
		}
	}

	@Test void neverRegradeCampOrTheBirchCut() {
		var empty=new KingdomCanvas(2,-336,-208,(x,y,z,s)->fail("Wrote into an older plot"));
		for (int x=-340;x<=-311;x++) for (int z=-203;z<=-105;z++)
			assertFalse(Sunrefuge.terrain(empty,x,z,15,3));
		for (int x=-378;x<=-274;x++) for (int z=-130;z<=-6;z++)
			assertFalse(Sunrefuge.terrain(empty,x,z,21,7));
		assertTrue(at(SunrefugeCourt.THRONE).getBlock()!=Blocks.AIR);
	}
}
