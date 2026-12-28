package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.fail;

class HouseApproachesTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	@Test
	void everyHouseAndGardenHasAnOpenThresholdThroughTheStreetDressing() {
		for (var k:ColourKingdom.ALL) for (int side=0;side<4;side++) {
			var chunks=new HashMap<Long,BlockState[]>();
			int seed=17*k.ordinal()+31*side;
			int[] frontages={
					-(side==0 ? 101 : 101+(seed+3)%3), -134, -176, -192, -210,
					side==0 ? 108 : 108+(seed+29)%2, 122, 175, 189
			};
			for(int z:frontages) approach(chunks,k,side,z);
			if (side!=0) {
				approach(chunks,k,side,-152);
				approach(chunks,k,side,156);
			}
		}
	}

	private static void approach(Map<Long,BlockState[]> chunks,ColourKingdom k,int side,int signedDistance) {
		for(int offset=3;offset<=11;offset++) {
			int x=offset*Integer.signum(signedDistance), z=Math.abs(signedDistance);
			for(int turn=0;turn<side;turn++) {
				int old=x;
				x=-z;
				z=old;
			}
			int a=k.x()+x,b=k.z()+z,west=a&~15,north=b&~15;
			long key=((long)west<<32)|(north&0xffffffffL);
			var chunk=chunks.computeIfAbsent(key,unused->{
				var out=new BlockState[3*256];
				new RealmLandscape(RealmAtlas.BETWEEN,west,north,(u,v,w,state)->{
					int y=v-RealmLandscape.FLOOR;
					if(y>=0 && y<=2) out[(u-west)+16*(w-north)+256*y]=state;
				},Blocks.SEA_LANTERN).paint();
				return out;
			});
			for(int h=0;h<=2;h++) {
				var state=chunk[(a-west)+16*(b-north)+256*h];
				if (h==0 ? state==null || state.isAir() || state.is(Blocks.WATER)
						: state!=null && !state.isAir() && !state.getCollisionShape(
								net.minecraft.world.level.EmptyBlockGetter.INSTANCE,net.minecraft.core.BlockPos.ZERO).isEmpty())
					fail(k+" side "+side+" address "+signedDistance+" at "+offset+","+h+" = "+state);
			}
		}
	}
}
