package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static com.powers.realm.worldgen.FurnaceReach.*;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class FurnaceReachTest {
	private static final int W=192,D=224;
	private static final BlockState[] cells=new BlockState[W*D*120];

	@BeforeAll static void build() {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
		// Capture the real grid. The door and the middle of the bridge run along
		// a chunk seam, so neither neighbouring chunk may repair the other.
		for (int a=-96;a<96;a+=16) for (int b=-104;b<120;b+=16) {
			int i=Math.clamp(0,a,a+15),j=Math.clamp(0,b,b+15);
			if (i*i+j*j>115*115) continue;
			tile(X+a,Z+b);
		}
	}

	private static void tile(int a,int b) {
		boolean[] rock=new boolean[256];
		var l=new RealmLandscape(RealmAtlas.BETWEEN,a,b,(x,y,z,state)->{
			if (((x-a|z-b)>>>4)!=0) fail("Escaped the chunk at "+x+" "+y+" "+z);
			if (y==-32 && state.is(BEDROCK)) rock[(x-a)*16+z-b]=true;
			if (y>=56 && y<=175) cells[index(x-X,y,z-Z)]=state;
		},SEA_LANTERN);
		assertTrue(paint(l));
		for (boolean floor:rock) assertTrue(floor,"Lost sea bed");
	}

	private static int index(int x,int y,int z) {
		return ((y-56)*D+z+104)*W+x+96;
	}

	private static BlockState at(int x,int y,int z) {
		var state=cells[index(x,y,z)];
		return state==null ? AIR.defaultBlockState() : state;
	}

	private static void expect(int x,int y,int z,Block block) {
		if (!at(x,y,z).is(block)) fail("Expected "+block+" at "+new BlockPos(x,y,z)+", saw "+at(x,y,z));
	}

	@Test void paleShrineKeepsItsEscapeStoneAndAllFourPillars() {
		assertEquals(new BlockPos(-3200,65,1018),LANDING);
		assertEquals(new BlockPos(-3203,66,968),SURVEY);
		assertEquals(new BlockPos(-3200,83,890),DOOR);
		assertEquals(new BlockPos(-3200,82,860),LAB);
		expect(0,65,98,LODESTONE);
		for (int x=-1;x<=1;x++) for (int z=97;z<=99;z++) {
			if (x!=0 || z!=98) expect(x,65,z,SMOOTH_QUARTZ);
			for (int y=66;y<=69;y++) expect(x,y,z,AIR);
		}
		for (int s:new int[]{-1,1}) for (int t:new int[]{-1,1}) {
			expect(3*s,67,98+t*3,QUARTZ_PILLAR);
			expect(2*s,69,98+t*3,QUARTZ_STAIRS);
			expect(s,70,98+t*3,SMOOTH_QUARTZ_STAIRS);
		}
		expect(-3,69,104,CRYING_OBSIDIAN);
		expect(4,67,103,CRYING_OBSIDIAN);
		expect(2,68,104,AIR);
	}

	@Test void threeCanWalkTheWholeRouteUntilTheSingleDoor() {
		int rise=0;
		for (int z=98;z>=-29;z--) {
			int u=FurnaceCauseway.path(z),y=FurnaceCauseway.deck(z);
			assertTrue(Math.abs(u-FurnaceCauseway.path(z+1))<=1);
			int step=y-FurnaceCauseway.deck(z+1);
			assertTrue(step==0 || step==1);
			rise+=step;
			for (int x=u-1;x<=u+1;x++) {
				var block=at(x,y,z);
				if (step==1) {
					assertTrue(block.getBlock() instanceof StairBlock,"Missing stair at "+new BlockPos(x,y,z));
					assertEquals(Direction.NORTH,block.getValue(StairBlock.FACING));
				} else if (!block.isFaceSturdy(EmptyBlockGetter.INSTANCE,new BlockPos(x,y,z),Direction.UP))
					fail("Gap at "+new BlockPos(x,y,z));
				assertFalse(block.is(MAGMA_BLOCK));
				for (int h=1;h<=3;h++) expect(x,y+h,z,AIR);
			}
		}
		assertEquals(17,rise);
		expect(-3,66,48,POLISHED_BLACKSTONE_BUTTON);
		assertEquals(Direction.EAST,at(-3,66,48).getValue(BlockStateProperties.HORIZONTAL_FACING));
		assertEquals(AttachFace.WALL,at(-3,66,48).getValue(BlockStateProperties.ATTACH_FACE));
		expect(-2,66,48,AIR);
		expect(-4,66,48,CHISELED_COPPER.waxed().exposed());
		expect(0,82,-30,POLISHED_BLACKSTONE);
		expect(0,83,-30,DARK_OAK_DOOR);
		var door=at(0,83,-30);
		assertEquals(DoubleBlockHalf.LOWER,door.getValue(DoorBlock.HALF));
		assertFalse(door.getValue(DoorBlock.OPEN));
		assertEquals(door.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER),at(0,84,-30));
	}

	@Test void threeFallsAreBankedAllTheWayToTheLake() {
		expect(-49,72,-13,LAVA);
		expect(48,72,-23,LAVA);
		expect(51,72,5,LAVA);
		expect(49,72,5,STAINED_GLASS.orange());
		expect(48,72,5,AIR);
		int high=0,sea=0;
		var sides=new Direction[]{Direction.WEST,Direction.NORTH,Direction.EAST,Direction.SOUTH,Direction.DOWN};
		for (int z=-67;z<=55;z++) for (int x=-84;x<=84;x++) for (int y=57;y<=135;y++) {
			if (z<=-31 && Math.abs(x)<=30 && y>=83) continue; // laboratory fittings
			var state=at(x,y,z);
			if (!state.is(LAVA)) continue;
			assertTrue(state.getFluidState().isSource());
			if (y==57) sea++;
			else high++;
			for (var d:sides) {
				int a=x+d.getStepX(),b=y+d.getStepY(),c=z+d.getStepZ();
				var side=at(a,b,c);
				if (!side.is(LAVA) && !side.isFaceSturdy(EmptyBlockGetter.INSTANCE,new BlockPos(a,b,c),d.getOpposite()))
					fail("Open side of the lava at "+new BlockPos(x,y,z)+" towards "+d+", found "+side);
			}
		}
		assertTrue(sea>3000 && high>450,"Lake "+sea+", vents "+high);
		expect(0,57,23,LAVA);
		expect(-8,57,23,LAVA);
		expect(8,57,23,LAVA);
	}

	@Test void theMasonryLeavesTheLibraryItsWholeRoom() {
		var air=new BlockState[61*59*26];
		for (int a=-32;a<=16;a+=16) for (int b=-104;b<=-24;b+=16) {
			int west=a,north=b;
			FurnaceFortress.paint(new KingdomCanvas(0,a,b,(x,y,z,state)->{
				if (((x-west|z-north)>>>4)!=0) fail("Fortress wrote past a chunk");
				if (Math.abs(x)<=30 && z>=-89 && z<=-31 && y>=82 && y<=107)
					air[((y-82)*59+z+89)*61+x+30]=state;
			}));
		}
		for (int k=0;k<air.length;k++) {
			boolean lining=k<61*59 || k>=61*59*25;
			if (air[k]==null || !air[k].is(lining ? POLISHED_BLACKSTONE : AIR))
				fail("Unexpected wall at "+new BlockPos(k%61-30,k/(61*59)+82,k/61%59-89)+": "+air[k]);
		}
	}

	@Test void theApproachStaysUnderRockAndOutOfTheSeaHaze() {
		for (int z=-29;z<=98;z++) {
			boolean roof=false;
			for (int y=FurnaceCauseway.deck(z)+5;y<=175;y++)
				if (!at(FurnaceCauseway.path(z),y,z).isAir()) { roof=true; break; }
			assertTrue(roof,"Tunnel exposed near "+z);
		}
		assertEquals(1,weight(LANDING.getX()+.5,LANDING.getZ()+.5));
		assertEquals(0,weight(PinkGlen.SHEEP.getX()+.5,PinkGlen.SHEEP.getZ()+.5));
		assertFalse(paint(new RealmLandscape(RealmAtlas.DARK,X,Z,(x,y,z,s)->fail("Crossed dimensions"),SEA_LANTERN)));
		assertFalse(paint(new RealmLandscape(RealmAtlas.BETWEEN,X+256,Z,(x,y,z,s)->fail("Escaped island"),SEA_LANTERN)));
	}
}
