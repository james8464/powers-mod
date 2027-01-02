package com.powers.realm.worldgen;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ScarletWoodTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}
	@Test void descentConnectsReceptionToBothObservationGalleries() {
		var cells=new java.util.HashMap<net.minecraft.core.BlockPos,net.minecraft.world.level.block.state.BlockState>();
		for (int a=0;a<=112;a+=16) for (int b=-64;b<=-32;b+=16) {
			var c=new KingdomCanvas(0,a,b,(x,y,z,s)->cells.put(new net.minecraft.core.BlockPos(x,y,z),s));
			ScarletEngine.paint(c);
			WardDescent.paint(c);
			QuietWard.paint(c);
			HeartForge.paint(c);
		}
		java.util.function.Consumer<net.minecraft.core.BlockPos> walk=pos->{
			assertNotNull(cells.get(pos),pos.toString());
			assertFalse(cells.get(pos).isAir(),pos.toString());
			for(int dy=1;dy<=2;dy++) {
				var head=cells.get(pos.above(dy));
				assertTrue(head==null || head.isAir() || head.getBlock() instanceof net.minecraft.world.level.block.DoorBlock,
						"Blocked "+pos.above(dy)+" by "+head);
			}
		};
		for(int x=4;x<=11;x++) walk.accept(new net.minecraft.core.BlockPos(x,14,-42));
		walk.accept(new net.minecraft.core.BlockPos(10,14,-43));
		for(int x=10;x<=57;x++) walk.accept(new net.minecraft.core.BlockPos(x,Math.clamp(26-x,-16,14),-44));
		for(int side:new int[]{-1,1}) {
			for(int z=0;z<=13;z++) walk.accept(new net.minecraft.core.BlockPos(50,-16,-44+side*z));
			for(int x=51;x<=75;x++) walk.accept(new net.minecraft.core.BlockPos(x,Math.min(-9,x-66),-44+side*13));
		}
		for(int z=-57;z<=-31;z++) walk.accept(new net.minecraft.core.BlockPos(75,-9,z));
		for(int x=72;x<=98;x++) walk.accept(new net.minecraft.core.BlockPos(x,-16,-44));
		for(int z=-54;z<=-34;z++) walk.accept(new net.minecraft.core.BlockPos(98,-16,z));
		for(int z:new int[]{-54,-34}) {
			for(int x=98;x<=104;x++) walk.accept(new net.minecraft.core.BlockPos(x,-16,z));
			assertTrue(cells.get(new net.minecraft.core.BlockPos(104,-16,z)).is(net.minecraft.world.level.block.Blocks.LODESTONE));
		}
	}

	@Test void walkFromCloisterToClockAcrossChunkEdges() {
		var blocks=new java.util.HashMap<net.minecraft.core.BlockPos,net.minecraft.world.level.block.state.BlockState>();
		for(int x0=-16;x0<=0;x0+=16) for(int z0=-48;z0<=48;z0+=16) {
			FetterBasin.landmarks(new KingdomCanvas(0,x0,z0,(x,y,z,s)->{
				if(Math.abs(x)<=1 && y>=80 && y<=89) blocks.put(new net.minecraft.core.BlockPos(x,y,z),s);
			}));
		}
		for(int z=62;z>=-46;z--) for(int x=-1;x<=1;x++) {
			int y=80+Math.clamp((-z-27)/2,0,6);
			var floor=new net.minecraft.core.BlockPos(x,y,z);
			assertEquals(80,FetterBasin.grade(x,z));
			if(y>80 || z==62 && x==0) assertNotNull(blocks.get(floor),"missing step "+floor);
			for(int h=1;h<=3;h++) {
				var state=blocks.get(floor.above(h));
				assertTrue(state==null || state.isAir(),"blocked at "+floor.above(h));
			}
		}
	}
	@Test void scalesAreReachableFromTheRoseDial() {
		for(int x=-172;x<=-108;x++) assertEquals(93,ScarletWood.grade(x,-12),"market approach "+x);
		var blocked=new java.util.HashSet<net.minecraft.core.BlockPos>();
		for(int start=-176;start<=-144;start+=16) {
			var canvas=new KingdomCanvas(0,start,-16,(x,y,z,state)->{
				if(x< -172 || z!=-12 || y<94 || y>96) return;
				var at=new net.minecraft.core.BlockPos(x,y,z);
				if(state.isAir()) blocked.remove(at);
				else blocked.add(at);
			});
			MarketSpur.paint(canvas);
		}
		assertTrue(blocked.isEmpty(),"blocked market aisle "+blocked);
	}
	@Test void westMillAisleConnectsTheSocketToTheClock() {
		var cells=new java.util.HashMap<net.minecraft.core.BlockPos,net.minecraft.world.level.block.state.BlockState>();
		for(int a=-128;a<=-48;a+=16) {
			// Meridian starts at Z 2056, eight blocks into its chunk.
			WestMill.paint(new KingdomCanvas(1,a,-8,(x,y,z,s)->{
				if(y>=0 && y<=3 && (z==0 || x==-112 && z>=-3 && z<0))
					cells.put(new net.minecraft.core.BlockPos(x,y,z),s);
			}));
		}
		for(int x=-112;x<=-39;x++) {
			var floor=new net.minecraft.core.BlockPos(x,0,0);
			assertNotNull(cells.get(floor),"missing deck "+x);
			for(int y=1;y<=3;y++) {
				var head=cells.get(floor.above(y));
				assertTrue(head==null || head.isAir(),"blocked at "+floor.above(y));
			}
		}
		assertTrue(cells.get(WestMill.SOCKET.subtract(Meridian.CENTRE)).is(net.minecraft.world.level.block.Blocks.CHISELED_COPPER.waxed().exposed()));
		assertTrue(cells.get(WestMill.LANDING.subtract(Meridian.CENTRE)).is(net.minecraft.world.level.block.Blocks.LODESTONE));
	}
	@Test void walkingRoutesAndShore() {
		assertEquals(83,ScarletWood.grade(0,54));
		int last=83;
		for (int x=0;x>=-58;x--) {
			int z=54+(int)Math.round(4*Math.sin(Math.PI*x/29));
			int y=ScarletWood.grade(x,z);
			assertTrue(y>=last && y<=last+1);
			last=y;
		}
		assertEquals(93,last);
		for(int z=18;z<=54;z++) assertEquals(83,ScarletWood.grade((int)Math.round(3*Math.sin(Math.PI*(z-18)/36)),z));
		for (int x=-136;x<=136;x++) for(int z=-136;z<=136;z++)
			if (Math.abs(Math.hypot(x,z)-135)<=1) assertTrue(ScarletWood.grade(x+24,z+132)>=78);
	}
	@Test void everyStepToTheHushIsWalkable() {
		int previous=Mire.LANDING.getY();
		for (int z=154;z>=17;z--) {
			int x=(int)Math.round(Mire.centreline(z));
			int y=Mire.grade(x,z);
			assertTrue(Math.abs(previous-y)<=1,"cliff at "+z);
			for(int dx=-2;dx<=2;dx++) assertEquals(y,Mire.grade(x+dx,z));
			previous=y;
		}
		assertEquals(71,previous);
	}
	@Test void exchangeRoadMeetsTheCourtWithoutCliffs() {
		int previous=83;
		for(int x=-25;x>=-81;x--) {
			int z=ExchangeRoad.lane(x),y=ScarletWood.grade(x,z);
			assertTrue(Math.abs(previous-y)<=1,"step at "+x);
			for(int a=-3;a<=3;a++) assertEquals(y,ScarletWood.grade(x,z+a));
			previous=y;
		}
		assertEquals(93,previous);
		for(int x=-5;x<=5;x++) for(int z=-5;z<=5;z++)
			assertEquals(92,ScarletWood.grade(x-65,z+5));
	}
	@Test void shotCoverageStopsAtTheLastWatchAndExcludesTheLab() {
		var centre=ScarletWood.CENTRE;
		assertTrue(com.powers.realm.ScarletScreen.inside(centre.east(144)));
		assertFalse(com.powers.realm.ScarletScreen.inside(centre.east(145)));
		assertFalse(com.powers.realm.ScarletScreen.inside(centre.below(6)));
		assertTrue(com.powers.realm.ScarletScreen.inside(ExchangeRoad.DIAL));
		for(var post:WoodWatch.values()) assertTrue(com.powers.realm.ScarletScreen.inside(post.lever));
	}
	@Test void orchardStepsStayOnGradeAcrossEveryTurn() {
		assertEquals(132,ScarletWood.grade(24,-149));
		int y=132;
		for(int b=14;b<=101;b++) {
			int height=LensStair.height(b);
			assertTrue(y==height || y==height+1);
			for(int dx=-3;dx<=3;dx++)
				assertEquals(height,ScarletWood.grade(24+LensStair.axis(b)+dx,b-149),"stair "+b);
			y=height;
		}
		assertEquals(83,y);
	}
}
