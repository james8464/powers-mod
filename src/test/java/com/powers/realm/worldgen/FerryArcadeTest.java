package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HangingMossBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FerryArcadeTest {
	private static final Map<BlockPos,BlockState> SUPPORT=new HashMap<>();

	@BeforeAll static void draw() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		for (int x=-56;x<56;x+=16) for (int z=-56;z<56;z+=16) {
			int left=x,top=z;
			FerryArcade.paint(new KingdomCanvas(2,x,z,(a,y,b,state)->{
				int r=a*a+b*b;
				assertTrue(a>=left && a<left+16 && b>=top && b<top+16);
				assertTrue(r>=47*47 && r<55*55 && y>0 && y<32);
				assertFalse(state.hasBlockEntity() || !state.getFluidState().isEmpty());
				assertNull(SUPPORT.put(new BlockPos(a,y,b),state));
			}).finished());
		}
	}

	@Test void theChannelRestsOnAnUnbrokenCourseExceptAtTheTwoSprings() {
		for (int x=-54;x<=54;x++) for (int z=-54;z<=54;z++) {
			int square=x*x+z*z;
			if (square<47*47 || square>=55*55) continue;
			var cap=new BlockPos(x,31,z);
			if (x*z<0 && Math.abs(Math.abs(x)-20)<=2 && Math.abs(Math.abs(z)-47)<=2) {
				for (int y=0;y<31;y++) assertNull(SUPPORT.get(cap.below(y)));
			} else assertTrue(SUPPORT.get(cap).isSolidRender(),cap::toString);
		}
		for (int s:new int[]{1,-1}) for (int z=42;z<=44;z++) {
			for (int y=1;y<=28;y++) assertNull(SUPPORT.get(new BlockPos(s*20,y,-z*s)));
			for (int x=19;x<=21;x++) for (int y=12;y<=17;y++)
				assertNull(SUPPORT.get(new BlockPos(s*x,y,-z*s)));
		}
	}

	@Test void eachSmallerArchHasAnOpenOculusAndASevenWideWalk() {
		for (int i=0;i<8;i++) {
			double angle=(i+.5)*Math.PI/4,a=Math.sin(angle),b=Math.cos(angle);
			for (int r=47;r<55;r++) for (int t=-3;t<=3;t++) {
				int x=(int)Math.round(a*r+b*t), z=(int)Math.round(-b*r+a*t);
				for (int y=1;y<=8;y++) {
					var p=new BlockPos(x,y,z);
					assertNull(SUPPORT.get(p),p::toString);
				}
				if (t==0) assertNull(SUPPORT.get(new BlockPos(x,25,z)));
			}
		}
		int tips=0;
		for (var e:SUPPORT.entrySet()) if (e.getValue().is(Blocks.PALE_HANGING_MOSS)) {
			var pos=e.getKey();
			assertTrue(pos.getY()>=7);
			var above=SUPPORT.get(pos.above());
			assertTrue(above.is(Blocks.MOSS_BLOCK) || above.is(Blocks.PALE_HANGING_MOSS),pos::toString);
			var below=SUPPORT.get(pos.below());
			boolean tip=e.getValue().getValue(HangingMossBlock.TIP);
			assertEquals(tip,below==null,pos::toString);
			if (tip) tips++;
		}
		assertTrue(tips>=8);
	}

	@Test void theNewHaunchesMeetTheVaultsWithoutCoveringOldWork() {
		var glass=new Block[8];
		Arrays.fill(glass,Blocks.GLASS);
		for (int left=-56;left<56;left+=16) for (int top=-56;top<56;top+=16) {
			var c=new KingdomCanvas(2,left,top,(x,y,z,state)->{
				if (y<=2 && (state.is(Blocks.SHORT_GRASS) || state.is(Blocks.TALL_GRASS)
						|| state.is(Blocks.OXEYE_DAISY))) return;
				var p=new BlockPos(x,y,z);
				assertFalse(SUPPORT.containsKey(p),()->"Replaced "+state+" at "+p);
			});
			LastFerryman.paint(c);
			SkyFerry.paint(c);
			FerryArches.jewels(c,glass,glass);
			for (int x=left;x<left+16;x++) for (int z=top;z<top+16;z++) {
				double r=Math.hypot(x,z);
				if (r<47 || r>=55) continue;
				double spoke=Math.atan2(x,-z)*4/Math.PI;
				int gate=(int)Math.round(spoke);
				int offset=(int)Math.round((spoke-gate)*41.6),u=Math.abs(offset),d=(int)r-49;
				int spring=24-Math.max(0,u-1)/2-Math.max(0,u-3)-Math.max(0,u-6);
				PrismRelief.carve(c,x,z,offset,d,spring,HearthVillage.hue(gate),Blocks.CALCITE,Blocks.GLASS);
				FerryArches.face(c,x,z,u,d,spring-2,Blocks.CALCITE);
				if (u<=8 && d==5) {
					PrismCourt.portal(c,x,z,0,Direction.Axis.X,spring-2,u==8);
					assertTrue(SUPPORT.containsKey(new BlockPos(x,spring-1,z)));
				}
				if (u<=4 && d>=-1 && d<=2)
					assertTrue(SUPPORT.containsKey(new BlockPos(x,28,z)));
			}
		}
	}
}
