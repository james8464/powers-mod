package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import org.junit.jupiter.api.Test;

import java.util.BitSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class SunspireTerrainTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	// Empty perimeter on each axis prevents flood-fill wrapping from one face to another.
	private static final int STRIDE=256, SLICE=STRIDE*104;

	private static int cell(int x,int y,int z) {
		return (x+106)*SLICE+(z+124)*STRIDE+y;
	}

	@Test
	void bothFeetSupportOneConnectedArchClearOfTheChoirAndStreets() {
		var rock=new BitSet();
		int[] peak=new int[3],feet=new int[2];
		for (int x=-104;x<=104;x+=16) for (int z=-136;z<=-24;z+=16) {
			int west=x,north=z;
			SunspireArch.paint(new KingdomCanvas(2,x,z,(a,y,b,s)->{
				if (a<west || a>=west+16 || b<north || b>=north+16) fail("Escaped chunk");
				int u=Math.abs(a);
				if (u>104 || b< -122 || b> -24 || y<1 || y+64>319) fail("Escaped arch footprint");
				boolean foot=u>=77 && u<=84 && b>=-74 && b<=-54;
				if (!foot && y<18) fail("Low rock at "+a+", "+y+", "+b);
				if (y==1) feet[a<0 ? 0 : 1]++;
				if (y>peak[1]) {
					peak[0]=a;
					peak[1]=y;
					peak[2]=b;
				}
				rock.set(cell(a,y,b));
			}));
			var buildings=new KingdomCanvas(2,x,z,(a,y,b,s)->{
				if (y>0 && b>=-122 && b<=-24 && !s.isAir() && rock.get(cell(a,y,b)))
					fail("Rock through "+s+" at "+a+", "+y+", "+b);
			});
			KingdomStreets.paint(buildings.finished());
			CrownLandmarks.paint(buildings.finished());
			KingdomGardens.plant(buildings);
		}
		assertTrue(peak[1]>=203 && peak[1]<=217 && Math.abs(peak[0]+10)<12 && Math.abs(peak[2]+65)<12);
		assertTrue(feet[0]>80 && feet[1]>80);
		assertTrue(rock.get(cell(0,150,-70)));
		int[] queue=new int[rock.cardinality()];
		int[] moves={-1,1,-STRIDE,STRIDE,-SLICE,SLICE};
		int first=rock.nextSetBit(0);
		queue[0]=first;
		rock.clear(first);
		int tail=1;
		for (int i=0;i<tail;i++) for (int step:moves) {
			int next=queue[i]+step;
			if (!rock.get(next)) continue;
			rock.clear(next);
			queue[tail++]=next;
		}
		assertEquals(queue.length,tail,"Detached stone above Sunspire");
	}

	@Test
	void finishedMeadowKeepsTheBankLowAndTheCausewayGraded() {
		var city=ColourKingdom.YELLOW;
		int[] count=new int[4];
		for (int x=-120;x<=104;x+=16) for (int z=264;z<=360;z+=16) {
			int west=city.x()+x,north=city.z()+z;
			new RealmLandscape(RealmAtlas.BETWEEN,west,north,(wx,wy,wz,s)->{
				int a=wx-city.x(),u=Math.abs(a),b=wz-city.z(),y=wy-64;
				if (u>110 || b<277 || b>364 || y< -2 && u>5) return;
				if (y>18) fail("Broken south sightline at "+a+", "+y+", "+b);
				if (u<=5) {
					int road=OuterWards.streetHeight(2,0,b);
					if (y==road) count[0]++;
					if (y>road) assertTrue(y==road+1 && u<2 && s.getBlock() instanceof StairBlock);
					assertFalse(s.is(Blocks.WATER));
				} else if (s.is(Blocks.WATER) && y==-2) count[1]++;
				else if (s.is(Blocks.GRASS_BLOCK)) count[2]++;
				else if (s.is(Blocks.OAK_LOG)) count[3]++;
			},Blocks.SEA_LANTERN).paint();
		}
		assertEquals(11*88,count[0]);
		assertTrue(count[1]>1500 && count[1]<3500);
		assertTrue(count[2]>13000);
		assertTrue(count[3]>40 && count[3]<130);
	}
}
