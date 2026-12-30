package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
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

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/** Survey the completed Yellow terrain at real chunk seams. Each stair check
 * follows the route in both directions, including headroom on the approach. */
class SunHallTest {
	static {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	private final Map<BlockPos,BlockState[]> chunks=new HashMap<>();

	private BlockState[] draw(BlockPos corner) {
		int a=corner.getX(),b=corner.getZ();
		var cells=new BlockState[96*256];
		new RealmLandscape(RealmAtlas.BETWEEN,a,b,StoneFinish.dress(RealmAtlas.BETWEEN,(x,y,z,s)->{
			if (x<a || x>=a+16 || z<b || z>=b+16) fail("Escaped chunk at "+corner);
			if (y>=-16 && y<80) cells[(y+16)*256+(x-a)*16+z-b]=s;
		}),Blocks.SEA_LANTERN).paint();
		return cells;
	}

	private BlockState at(int x,int y,int z) {
		int u=ColourKingdom.YELLOW.x()+x,v=ColourKingdom.YELLOW.z()+z;
		var tile=chunks.computeIfAbsent(new BlockPos(u&~15,0,v&~15),this::draw);
		var state=tile[(y+80)*256+(u&15)*16+(v&15)];
		return state==null ? Blocks.AIR.defaultBlockState() : state;
	}

	private void clear(int x,int y,int z) {
		var state=at(x,y,z);
		if (!state.isAir()) fail("Blocked at "+new BlockPos(x,y,z)+" by "+state);
	}

	private void walk(int x,int y,int z) {
		var state=at(x,y,z);
		var shape=state.getCollisionShape(EmptyBlockGetter.INSTANCE,BlockPos.ZERO);
		if (shape.isEmpty() || shape.max(Direction.Axis.Y)!=1) fail("Bad floor "+state+" at "+new BlockPos(x,y,z));
		clear(x,y+1,z);
		clear(x,y+2,z);
	}

	private void tread(int x,int y,int z,Direction high) {
		var step=at(x,y,z);
		if (!(step.getBlock() instanceof StairBlock) || step.getValue(StairBlock.HALF)!=Half.BOTTOM
				|| step.getValue(StairBlock.FACING)!=high) fail("Wrong tread at "+new BlockPos(x,y,z)+" "+step);
		walk(x,y,z);
		clear(x-high.getStepX(),y+2,z-high.getStepZ());
	}

	@Test void lancetAndReadingAisleReachSeparateGalleries() {
		for (int x=10;x<=14;x++) {
			for (int n=55;n<=76;n++) walk(x,0,-n);
			for (int i=0;i<20;i++) tread(x,-i,-77-i,Direction.SOUTH);
			for (int n=97;n<=105;n++) walk(x,-20,-n);
		}
		for (int z=-36;z<=-34;z++) {
			walk(-57,0,z);
			for (int i=0;i<11;i++) tread(-58-i,-i,z,Direction.EAST);
			for (int x=-69;x>=-72;x--) walk(x,-11,z);
		}
		int h=-11;
		for (int n=36;n<=113;n++) {
			int flight=(n-40)%22;
			boolean stair=n>=40 && n<97 && flight<13;
			for (int x=-72;x<=-70;x++)
				if (stair) tread(x,h,-n,Direction.SOUTH); else walk(x,h,-n);
			if (stair) h--;
		}
		assertEquals(-50,h);
		for (int x=-71;x<=-44;x++) for (int z=-114;z<=-112;z++) walk(x,h,z);
		assertTrue(at(-74,-36,-80).is(Blocks.LECTERN));
		assertTrue(at(-70,1,-35).is(Blocks.CARTOGRAPHY_TABLE));
	}

	@Test void fourContinuousCircuitsTwoReturnsAndTwoCrossings() {
		for (int h=-65;h<=-20;h+=15) for (int i=-44;i<=44;i++) {
			walk(i,h,-105);
			walk(i,h,-193);
			walk(-44,h,i-149);
			walk(44,h,i-149);
		}
		for (int s:new int[]{-1,1}) for (int u=-3;u<=3;u++) {
			int x=s*24+u,returnX=s*12+u;
			for (int i=0;i<15;i++) {
				tread(x,-20-i,-110-i,Direction.SOUTH);
				tread(returnX,-35-i,-124+i,Direction.NORTH);
				tread(x,-50-i,-110-i,Direction.SOUTH);
			}
			for (int z=-109;z<=-105;z++) {
				walk(x,-20,z);
				walk(returnX,-50,z);
				walk(x,-50,z);
			}
			for (int z=-129;z<=-125;z++) {
				walk(x,-35,z);
				walk(returnX,-35,z);
			}
			walk(x,-65,-125);
		}
		for (int x=-44;x<=44;x++) {
			walk(x,-35,-129);
			walk(x,-20,-161);
		}
		for (int z=-193;z<=-178;z++) walk(0,-50,z);
	}

	@Test void bothFloorsUnderTheMeridianRemainAccessible() {
		for (int side:new int[]{-1,1}) for (int z=-151;z<=-147;z++) {
			for (int x=44;x>=25;x--) walk(side*x,-65,z);
			for (int x=24;x>=15;x--) tread(side*x,x-89,z,side<0 ? Direction.WEST : Direction.EAST);
			for (int x=14;x>=0;x--) walk(side*x,-75,z);
		}
		assertTrue(at(0,-75,-149).is(Blocks.GOLD_BLOCK));
		assertTrue(at(0,-28,-184).is(Blocks.OCHRE_FROGLIGHT));
		assertTrue(at(18,-57,-167).is(Blocks.PEARLESCENT_FROGLIGHT));
		assertTrue(at(0,-78,-149).is(Blocks.BEDROCK));
	}

	@Test void firstViewAcrossTheWellClearsTheCopingAndTheBridge() {
		// From the public stair, check the actual centre line and its two neighbours.
		for (int x=11;x<=13;x++) {
			for (int h:new int[]{-20,-35,-50,-65}) {
				clear(x,h+2,-109);
				clear(x,h+3,-109);
			}
			for (int z=-163;z<=-159;z++) clear(x,-18,z);
			for (int z=-132;z<=-126;z++) clear(x,-33,z);
		}
		for (int x=-1;x<=1;x++) {
			clear(x,-63,-124);
			clear(x,-63,-174);
			clear(x,-48,-176);
		}
	}

	@Test void theRecordGalleryAndTheJudgesHaveDistinctStations() {
		assertTrue(at(0,-49,-103).is(Blocks.LECTERN));
		assertTrue(at(0,-34,-103).is(Blocks.CARTOGRAPHY_TABLE));
		assertTrue(at(0,-19,-102).getBlock() instanceof StairBlock);
		for (int s:new int[]{-1,1}) {
			for (int y=-65;y<=-50;y++) {
				var state=at(s*8,y,-178);
				assertTrue(!state.isAir(),"Open support at "+y);
			}
		}
		for (int x=-3;x<=3;x++) for (int y=-64;y<=-58;y++) clear(x,y,-178);
	}

	@Test void bothRoutesStayAboveOrBesideTheExistingCistern() {
		for (int a=-88;a<56;a+=16) for (int b=-216;b< -24;b+=16) {
			int minX=a,minZ=b;
			SunHall.paint(new KingdomCanvas(2,a,b,(x,y,z,state)->{
				if (x<minX || x>=minX+16 || z<minZ || z>=minZ+16) fail("Crossed chunk");
				if (x< -77 || x>52 || z< -201 || z> -31 || y< -78 || y>11)
					fail("Escaped palace "+new BlockPos(x,y,z));
				if (z>=-81 && Math.abs(x)<=61 && y<=-5)
					fail("Touched Cinder Court at "+new BlockPos(x,y,z));
				if (Math.abs(x)<7 && y>=-4) fail("Interrupted the public avenue");
			}));
		}
	}
}
