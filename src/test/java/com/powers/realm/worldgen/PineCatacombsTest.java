package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.RedstoneSide;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/** Walk the clipped, dressed terrain. No independent copy of the maze defines the solution. */
class PineCatacombsTest {
	private static final BlockPos ORIGIN=new BlockPos(-4352,0,-614);
	private static final BlockState[][][] SITE=new BlockState[58][95][43];

	@BeforeAll static void survey() {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
		for (int a=-16;a<=49;a+=16) for (int b=22;b<=124;b+=16) {
			int left=ORIGIN.getX()+a,north=ORIGIN.getZ()+b;
			var out=StoneFinish.dress(RealmAtlas.BETWEEN,(x,y,z,s)->{
				if ((x-left|z-north)>>>4!=0) fail("Escaped chunk at "+x+", "+z);
				int i=x-ORIGIN.getX()+8,j=z-ORIGIN.getZ()-30,k=y-47;
				if (i>=0 && i<58 && j>=0 && j<95 && k>=0 && k<43) SITE[i][j][k]=s;
			});
			new RealmLandscape(RealmAtlas.BETWEEN,left,north,out,Blocks.SEA_LANTERN).paint();
		}
	}

	private static BlockState at(int x,int y,int z) {
		var s=SITE[x+8][z-30][y-47];
		return s==null?Blocks.AIR.defaultBlockState():s;
	}

	private static void walk(int x,int y,int z,Direction up) {
		var pos=ORIGIN.offset(x,y,z);
		if (!at(x,y,z).isFaceSturdy(EmptyBlockGetter.INSTANCE,pos,Direction.UP))
			fail("Missing floor at "+pos+" "+at(x,y,z));
		if (up!=null) {
			var stair=at(x,y+1,z);
			if (!(stair.getBlock() instanceof StairBlock)) fail("Missing stair at "+pos.above());
			assertEquals(up,stair.getValue(BlockStateProperties.HORIZONTAL_FACING));
			assertEquals(Half.BOTTOM,stair.getValue(BlockStateProperties.HALF));
		}
		for (int h=up==null?1:2;h<=3;h++) if (!at(x,y+h,z).isAir())
			fail("Blocked at "+pos.above(h)+" "+at(x,y+h,z));
	}

	@Test void twentyEightStepsConnectTheOldDockToTheCell() {
		assertEquals(new BlockPos(-4352,77,-509),PineCatacombs.ENTRY);
		assertTrue(at(0,77,97).is(Blocks.LODESTONE));
		assertTrue(at(0,77,105).is(Blocks.CHISELED_STONE_BRICKS));
		int h=77;
		for (int z=97;z<=120;z++) {
			boolean step=z>=108 && z<=117;
			if (step) h--;
			for (int x=-1;x<=1;x++) walk(x,h,z,step?Direction.NORTH:null);
		}
		for (int x=0;x<=18;x++) {
			boolean step=x>=4 && x<=13;
			if (step) h--;
			for (int z=119;z<=121;z++) walk(x,h,z,step?Direction.WEST:null);
		}
		for (int z=120;z>=104;z--) {
			boolean step=z>=109 && z<=116;
			if (step) h--;
			for (int x=17;x<=19;x++) walk(x,h,z,step?Direction.SOUTH:null);
		}
		assertEquals(49,h);
		assertEquals(new BlockPos(-4325,49,-510),PineCatacombs.ARRIVAL);
		assertTrue(at(27,49,104).is(Blocks.CHISELED_COPPER.waxed().exposed()));
		assertTrue(at(27,48,104).is(Blocks.LODESTONE));
		for (int x=18;x<=28;x++) for (int z=103;z<=105;z++) walk(x,h,z,null);
	}

	private static boolean clear(int x,int z) {
		for (int a=x-1;a<=x+1;a++) for (int b=z-1;b<=z+1;b++) {
			if (!at(a,50,b).isAir() || !at(a,51,b).isAir()) return false;
			if (!at(a,49,b).isFaceSturdy(EmptyBlockGetter.INSTANCE,ORIGIN.offset(a,49,b),Direction.UP)) return false;
		}
		return true;
	}

	@Test void keepingTheRightWallFromTheCellFindsTheLoneTorchAndTheArch() {
		int x=27,z=104;
		var facing=Direction.WEST;
		var bends=new ArrayList<BlockPos>();
		for (int i=0;i<130 && (x!=27 || z!=52);i++) {
			var next=facing.getClockWise();
			int rejected=0;
			while (!clear(x+next.getStepX(),z+next.getStepZ())) {
				next=next.getCounterClockWise();
				if (++rejected==4) fail("Sealed at "+x+", "+z);
			}
			if (next!=facing) bends.add(new BlockPos(x,49,z));
			facing=next;
			x+=facing.getStepX();
			z+=facing.getStepZ();
		}
		assertEquals(List.of(new BlockPos(18,49,104),new BlockPos(18,49,92),new BlockPos(33,49,92),
				new BlockPos(33,49,77),new BlockPos(45,49,77),new BlockPos(45,49,60),
				new BlockPos(27,49,60)),bends);
		assertEquals(27,x);
		assertEquals(52,z);
		assertTrue(clear(15,92) && clear(18,88) && clear(29,77) && clear(33,73) && clear(21,60));
	}

	@Test void exactlyOneFlameIsMissingItsTwin() {
		assertEquals(new BlockPos(-4324,52,-559),PineCatacombs.TORCH);
		int lamps=0;
		for (int x=-6;x<=47;x++) for (int z=50;z<=123;z++) for (int y=50;y<=85;y++) {
			var s=at(x,y,z);
			if (!s.is(Blocks.REDSTONE_WALL_TORCH)) continue;
			lamps++;
			var f=s.getValue(BlockStateProperties.HORIZONTAL_FACING);
			assertTrue(s.getValue(BlockStateProperties.LIT));
			assertTrue(at(x-f.getStepX(),y,z-f.getStepZ()).is(Blocks.CHISELED_STONE_BRICKS));
			if (y==80 && z==103) {
				assertTrue(Math.abs(x)==2 && f==Direction.NORTH);
				continue;
			}
			var opposite=at(x+2*f.getStepX(),y,z+2*f.getStepZ());
			if (PineCatacombs.TORCH.equals(ORIGIN.offset(x,y,z))) {
				assertEquals(Direction.WEST,f);
				assertTrue(opposite.isAir());
			} else {
				assertTrue(opposite.is(Blocks.REDSTONE_WALL_TORCH));
				assertEquals(f.getOpposite(),opposite.getValue(BlockStateProperties.HORIZONTAL_FACING));
			}
		}
		assertEquals(27,lamps);
	}

	@Test void sixWindowsAndASingleCrackShareTheBacklight() {
		for (int x=24;x<=30;x++) {
			assertTrue(at(x,52,31).is(Blocks.OCHRE_FROGLIGHT));
			assertTrue(at(x,52,32).is(x==27?Blocks.CRACKED_STONE_BRICKS:Blocks.STAINED_GLASS.yellow()));
			assertTrue(at(x,53,32).is(Blocks.STRIPPED_DARK_OAK_WOOD));
		}
		walk(27,48,35,null);
	}

	@Test void theIronLandingAndControlsStayDryBelowTheLake() {
		assertEquals(new BlockPos(-4341,80,-550),PineCatacombs.BENCH);
		assertTrue(at(11,80,64).is(Blocks.CHISELED_COPPER.waxed().exposed()));
		assertTrue(at(12,75,65).is(Blocks.WATER));
		for (int x=16;x<=38;x++) for (int z=31;z<=53;z++) {
			assertTrue(PineRing.ground(x,z)>63);
			assertFalse(at(x,62,z).isAir());
			for (int y=48;y<=62;y++) if (!at(x,y,z).getFluidState().isEmpty())
				fail("Wet chamber at "+ORIGIN.offset(x,y,z));
		}
		for (int x=26;x<=28;x++) {
			walk(x,49,52,null);
			walk(x,49,51,null);
			walk(x,48,50,Direction.SOUTH);
			for (int z=46;z<50;z++) walk(x,48,z,null);
			walk(x,48,45,Direction.NORTH);
			walk(x,49,44,null);
			walk(x,49,43,null);
		}
		assertEquals(new BlockPos(-4325,50,-572),PineCatacombs.SEAL);
		assertTrue(at(27,50,42).is(Blocks.CHISELED_COPPER.waxed().exposed()));
		assertTrue(at(27,49,42).is(Blocks.LODESTONE));
		for (int s:new int[]{-1,1}) for (int t:new int[]{-1,1}) {
			int x=27+s*2,z=42+t*2;
			assertTrue(at(x,50,z).is(Blocks.GLASS) && at(x,52,z).is(Blocks.GLASS));
			var piston=at(x,53,z);
			assertTrue(piston.is(Blocks.PISTON) && !piston.getValue(BlockStateProperties.EXTENDED));
			assertEquals(Direction.DOWN,piston.getValue(BlockStateProperties.FACING));
		}
		assertTrue(at(20,51,38).is(Blocks.BREWING_STAND) && at(34,51,44).is(Blocks.BREWING_STAND));
		assertEquals(new BlockPos(-4329,50,-566),PineCatacombs.SWITCH);
		walk(24,48,48,Direction.WEST);
		assertTrue(at(23,49,48).is(Blocks.POLISHED_BLACKSTONE));
		var lever=at(23,50,48);
		assertTrue(lever.is(Blocks.LEVER));
		assertEquals(AttachFace.FLOOR,lever.getValue(BlockStateProperties.ATTACH_FACE));
		assertEquals(Direction.NORTH,lever.getValue(BlockStateProperties.HORIZONTAL_FACING));
		for (int z=44;z<=47;z++) {
			var lead=at(23,50,z);
			assertTrue(lead.is(Blocks.REDSTONE_WIRE));
			assertEquals(RedstoneSide.SIDE,lead.getValue(BlockStateProperties.NORTH_REDSTONE));
			assertEquals(RedstoneSide.SIDE,lead.getValue(BlockStateProperties.SOUTH_REDSTONE));
		}
		assertTrue(at(23,50,43).is(Blocks.REDSTONE_LAMP));
	}
}
