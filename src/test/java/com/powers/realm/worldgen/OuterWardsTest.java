package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.junit.jupiter.api.Test;

import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

/** Check the final terrain, including cliffs, foliage and quay cuts, at all 28 approaches. */
class OuterWardsTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	@Test
	void everyPassReachesBothRowsOfShopsWithoutAJump() {
		for(var k:ColourKingdom.ALL) for(int side=0;side<4;side++) {
			int dx=side==1 ? -1 : side==3 ? 1 : 0;
			int dz=side==2 ? -1 : side==0 ? 1 : 0;
			int clock=0,low=99,high=-99;
			int road=side;
			int[] heights=new int[501];
			Block[] blocks=new Block[501*9*4];
			for(int r=280;r<=504;r+=16) {
				int x=k.x()+dx*r, z=k.z()+dz*r;
				int tx=(x-dx)&~15, tz=(z-dz)&~15;
				new RealmLandscape(RealmAtlas.BETWEEN,tx,tz,(a,y,b,state)->{
					assertTrue(a>=tx && b>=tz && a<tx+16 && b<tz+16);
					int u=(a-k.x())*dz-(b-k.z())*dx;
					int v=(a-k.x())*dx+(b-k.z())*dz;
					if(Math.abs(u)>4 || v<277 || v>500) return;
					y-=OuterWards.streetHeight(k.ordinal(),road,v);
					if(y<64) return;
					if(y<68) blocks[(v*9+u+4)*4+y-64]=state.getBlock();
					if(u==0 && !state.isAir()) heights[v]=Math.max(heights[v],y-64);
				},Blocks.SEA_LANTERN).paint();
			}
			for(int v=277;v<=500;v++) {
				int h0=OuterWards.streetHeight(k.ordinal(),side,v);
				low=Math.min(low,h0);
				high=Math.max(high,h0);
				int past=OuterWards.streetHeight(k.ordinal(),side,v-1);
				int future=OuterWards.streetHeight(k.ordinal(),side,v+1);
				assertTrue(Math.abs(h0-past)<=1);
				for(int u=-4;u<=4;u++) {
					int cell=(v*9+u+4)*4;
					if(blocks[cell]==null || !blocks[cell].defaultBlockState().isSolidRender())
						fail("Missing road at "+k+" "+side+" "+u+" "+v);
					boolean step=Math.abs(u)<2 && Math.max(past,future)>h0;
					if(step) assertInstanceOf(net.minecraft.world.level.block.StairBlock.class,blocks[cell+1]);
					for(int h=step?2:1;h<=3;h++) if(blocks[cell+h]!=null && blocks[cell+h]!=Blocks.AIR)
						fail("Obstruction at "+k+" "+side+" "+u+" "+v+" "+blocks[cell+h]);
				}
				if(v>=400 && heights[v]>=65) clock++;
			}
			assertTrue(high-low>=5);
			if(clock>0) assertTrue(clock<=2,"More than one municipal clock on a road");
		}
	}

	@Test
	void oneBelfryPerKingdomWithTwoFacesAndAnOpenThroat() {
		for(var k:ColourKingdom.ALL) {
			Block lamp=new KingdomCanvas(k.ordinal(),0,0,(x,y,z,s)->{}).lamp;
			var tops=new HashSet<String>();
			var dials=new HashSet<String>();
			for(int axis=-1;axis<=1;axis+=2) for(int r=424;r<472;r+=16) for(int turn=0;turn<2;turn++) {
				int x=turn==0 ? 0 : axis*r,z=turn==1 ? 0 : axis*r;
				var c=new KingdomCanvas(k.ordinal(),x-8,z-8,(a,y,b,state)->{
					y-=OuterWards.surface(k.ordinal(),a,b);
					if(y==67 && state.is(Blocks.GOLD_BLOCK)) tops.add(a+","+b);
					if(y==25 && state.is(lamp)) dials.add(a+","+b);
				});
				OuterWards.paint(c);
			}
			assertEquals(1,tops.size(),k.id());
			assertTrue(dials.size()>=2,k.id());
		}
	}
}
