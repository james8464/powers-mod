package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.Test;

import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;

/** Measure the road bed in both directions. Check the actual foreground after
 * foundations, walls, streets, guild details and planting have all been painted. */
class StreetCutTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	@Test
	void cartWheelsShareTheCentreGradeAndTheResidentAddressesStayFixed() {
		for (int city=0;city<7;city++) for (int side=0;side<4;side++) {
			for (int radius:new int[]{91,155}) for (int u=-214;u<=214;u++) {
				int x=u,z=radius;
				for (int r=0;r<side;r++) {
					int old=x;
					x=-z;
					z=old;
				}
				int h=StreetCut.front(city,side,u,radius);
				assertEquals(InnerTerraces.height(city,x,z),h);
				assertTrue(Math.abs(h-StreetCut.front(city,side,u+1,radius))<=1);
				if (Math.min(Math.abs(Math.abs(u)-91),Math.abs(Math.abs(u)-155))<2) continue;
				for (int v : new int[]{radius-1,radius+1}) {
					if (StreetCut.front(city,side,u,v)!=h) fail("Banked centre "+city+"/"+side+" at "+u+","+v);
				}
			}
		}
	}

	@Test
	void everyFlightReachesItsLandingInBothDirections() {
		int[] turns={0,1,2,3,0,2,1};
		for (var k : ColourKingdom.ALL) {
			var tile=new HashMap<Long,BlockState[]>();
			int city=k.ordinal(),side=turns[city];
			for (int u=121;u<=125;u++) for (int v=147;v<=154;v++) {
				int x=u,z=v;
				for (int r=0;r<side;r++) {
					int old=x;
					x=-z;
					z=old;
				}
				int h=StreetCut.front(city,side,u,v);
				int prev=StreetCut.front(city,side,u,v-1);
				int next=StreetCut.front(city,side,u,v+1);
				String label=k+" entrance "+u+","+v;
				assertTrue(Math.abs(prev-h)<=1 && Math.abs(next-h)<=1,label);
				int ax=(k.x()+x)&~15,az=(k.z()+z)&~15;
				BlockState[] blocks=tile.computeIfAbsent((long)ax<<32 | az&0xffffffffL,key->{
					BlockState[] states=new BlockState[40*256];
					new RealmLandscape(RealmAtlas.BETWEEN,ax,az,(dx,y,dz,state) -> {
						int i=y-RealmLandscape.FLOOR+19;
						if (i>=0 && i<40) states[i*256+(dx-ax)*16+dz-az]=state;
					},Blocks.SEA_LANTERN).paint();
					return states;
				});
				int i=(h+19)*256+(k.x()+x-ax)*16+k.z()+z-az;
				assertNotNull(blocks[i],label);
				if (h>prev || h>next) {
					Direction facing=h>prev ? Direction.SOUTH : Direction.NORTH;
					for (int n=0;n<side;n++) facing=facing.getClockWise();
					assertTrue(blocks[i].getBlock() instanceof StairBlock,label+" "+blocks[i]);
					assertEquals(facing,blocks[i].getValue(StairBlock.FACING),label);
				} else assertTrue(blocks[i].isSolidRender(),label);
				for (int head=1;head<=2;head++) {
					var above=blocks[i+head*256];
					assertTrue(above==null || above.isAir(),label+" blocked by "+above);
				}
			}
		}
	}
}
