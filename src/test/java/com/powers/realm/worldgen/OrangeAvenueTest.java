package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WoolCarpetBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** Follow the real street across chunk seams, including the rotated council house. */
class OrangeAvenueTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private static final BlockPos ORIGIN=new BlockPos(ColourKingdom.ORANGE.x(),64,ColourKingdom.ORANGE.z());
	private final Map<BlockPos,BlockState> blocks=new HashMap<>();
	private final Set<Long> generated=new HashSet<>();

	private static BlockPos street(int u,int y,int d) {
		return ORIGIN.offset(-u,y,-d);
	}

	private BlockState at(BlockPos pos) {
		int x=pos.getX()&~15,z=pos.getZ()&~15;
		if (generated.add(((long)x<<32) | (z&0xffffffffL))) {
			new RealmLandscape(RealmAtlas.BETWEEN,x,z,(a,y,b,state)->{
				if (a<x || b<z || a>=x+16 || b>=z+16) fail("Avenue escaped its chunk");
				if (y<69 || y>95) return;
				var cell=new BlockPos(a,y,b);
				if (state.isAir()) blocks.remove(cell);
				else blocks.put(cell,state);
			},Blocks.SEA_LANTERN).paint();
		}
		return blocks.getOrDefault(pos,Blocks.AIR.defaultBlockState());
	}

	private void ground(BlockPos floor) {
		var base=at(floor);
		assertTrue(base.isSolidRender() || base.is(Blocks.DIRT_PATH),()->"Bad floor "+base+" at "+floor);
	}

	private void walk(BlockPos floor) {
		ground(floor);
		var feet=at(floor.above());
		assertTrue((feet.isAir() || feet.getBlock() instanceof WoolCarpetBlock) && at(floor.above(2)).isAir(),
				()->"Obstruction above "+floor+" "+feet+" / "+at(floor.above(2)));
	}

	private void door(BlockPos sill,Direction axis) {
		ground(sill);
		var lower=at(sill.above());
		assertTrue(DoorBlock.isWoodenDoor(lower) && lower.getValue(DoorBlock.HALF)==DoubleBlockHalf.LOWER
				&& lower.getValue(DoorBlock.FACING).getAxis()==axis.getAxis(),()->"Bad door at "+sill+" "+lower);
		assertEquals(lower.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER),at(sill.above(2)),"Door at "+sill);
	}

	private void tread(BlockPos pos,Direction ascent) {
		var step=at(pos);
		assertTrue(step.getBlock() instanceof StairBlock && step.getValue(StairBlock.FACING)==ascent
				&& step.getValue(StairBlock.HALF)==Half.BOTTOM,()->"Bad "+ascent+" tread at "+pos+" "+step);
		assertTrue(at(pos.above()).isAir() && at(pos.above(2)).isAir(),"Blocked stair at "+pos);
		// The player's back still overlaps the last block as their feet rise half a block.
		var behind=pos.relative(ascent.getOpposite()).above(2);
		assertTrue(at(behind).isAir(),()->"Low beam at "+behind+" "+at(behind));
	}

	@Test
	void fiveLanesClimbFromTheQuayToThePorchWithoutJumping() {
		for (int d=298;d<=302;d++) {
			int y=5;
			for (int u=201;u<=347;u++) {
				var floor=street(u,y,d);
				if (at(floor.above()).getBlock() instanceof StairBlock) {
					ground(floor);
					tread(floor.above(),Direction.WEST);
					y++;
				} else walk(floor);
				if (u==266 || u==300 || u==332) assertEquals(u==266?12:14,y,"Drive at "+u);
			}
			assertEquals(15,y);
			walk(street(348,y,d));
		}
	}

	@Test
	void sixHousesHaveClearApproachesWorkingDoorsAndInteriorLight() {
		for (int u:new int[]{266,300,332}) for (int side:new int[]{-1,1}) {
			int y=u==266?12:14;
			for (int i=0;i<=9;i++) walk(street(u,y,300+i*side));
			var sill=street(u,y,300+10*side);
			var inward=side>0?Direction.NORTH:Direction.SOUTH;
			door(sill,inward);
			walk(sill.relative(inward));
			walk(sill.relative(inward,2));
			assertTrue(lit(sill,inward),"No interior light inside "+sill);
		}
	}

	@Test
	void upperCrossingIsLevelWithAFreeVolumeAboveTheCompass() {
		for (int u=312;u<=320;u++) for (int d=296;d<=304;d++) {
			var floor=street(u,14,d);
			assertTrue(at(floor).isSolidRender(),"Uneven paving at "+floor);
			for (int j=1;j<=8;j++) assertTrue(at(floor.above(j)).isAir(),"Covered crossing at "+floor.above(j));
		}
		assertTrue(at(new BlockPos(848,78,-4516)).is(Blocks.CHISELED_COPPER.waxed().unaffected()));
		assertTrue(at(new BlockPos(844,78,-4516)).is(Blocks.POLISHED_ANDESITE));
		for (int u=315;u<=317;u++) for (int d=291;d<=309;d++) walk(street(u,14,d));
		for (int u:new int[]{267,301,333}) for (int d:new int[]{295,305}) walk(street(u,u==267?12:14,d));
		for (int u=295;u<=305;u++) for (int d=308;d<=309;d++)
			for (int y=17;y<=22;y++) assertTrue(at(street(u,y,d)).isAir(),"Crowded eaves at "+street(u,y,d));
	}

	@Test
	void threeWideStairsReconnectTheBankBenchToBothLandings() {
		for (int row=0;row<2;row++) for (int u=227+row*7;u<=229+row*7;u++) {
			int y=row==0?8:10;
			for (int d=298;d>=290;d--) {
				var floor=street(u,y,d);
				ground(floor);
				if (at(floor.above()).getBlock() instanceof StairBlock) {
					tread(floor.above(),Direction.SOUTH);
					y++;
				} else walk(floor);
			}
			assertEquals(13,y);
		}
		for (int u=227;u<=236;u++) for (int d=287;d<=289;d++) walk(street(u,13,d));
		assertTrue(at(street(233,15,290)).is(Blocks.LANTERN));
		assertTrue(at(street(296,16,294)).is(Blocks.POTTED_FERN));
	}

	private boolean lit(BlockPos sill,Direction inward) {
		for (int i=2;i<=10;i++) for (int x=-8;x<=8;x++) for (int y=1;y<=5;y++)
			if (at(sill.relative(inward,i).offset(x,y,0)).getLightEmission()>=10) return true;
		return false;
	}

	@Test
	void towerStairHasTwoClearLanesAndAnOpenUpperLanding() {
		var sill=street(300,14,310);
		for (int x=0;x>=-7;x--) walk(sill.offset(x,0,-2));
		for (int x=-7;x<=-6;x++) for (int i=1;i<=6;i++)
			tread(sill.offset(x,i,-2-i),Direction.NORTH);
		for (int x=-7;x<=0;x++) walk(sill.offset(x,6,-9));
		for (int z=-8;z<=-5;z++) walk(sill.offset(0,6,z));
	}

	@Test
	void theApothecaryHasTwoStairLanesAndAWorkingBalcony() {
		var sill=street(300,14,290);
		for (int z=2;z<=5;z++) walk(sill.offset(0,0,z));
		for (int x=1;x<=5;x++) walk(sill.offset(-x,0,5));
		for (int z=6;z<=9;z++) walk(sill.offset(-5,0,z));
		for (int z=8;z<=9;z++) for (int i=1;i<=6;i++)
			tread(sill.offset(i-5,i,z),Direction.EAST);
		for (int z=5;z<=9;z++) walk(sill.offset(2,6,z));
		for (int x=-4;x<=1;x++) walk(sill.offset(x,6,5));
		walk(sill.offset(-4,6,4));
		door(sill.offset(-4,6,3),Direction.NORTH);
		walk(sill.offset(-4,6,2));
	}

	@Test
	void workshopsLeaveBothServiceLanesAndEachCrossStreetWalkable() {
		for (int u:new int[]{253,280,316,346}) for (int d=277;d<=325;d++) {
			walk(street(u,u<283?12:u<346?14:15,d));
		}
		for (int d:new int[]{277,325}) {
			int y=12;
			for (int u=253;u<=346;u++) {
				var floor=street(u,y,d);
				if (at(floor.above()).getBlock() instanceof StairBlock) {
					tread(floor.above(),Direction.WEST);
					y++;
				} else walk(floor);
			}
			assertEquals(15,y);
		}
	}

	// Counterclockwise quarter turn. Both stair flights now rise west.
	private static BlockPos hall(int x,int y,int z) {
		return street(362,15,300).offset(z,y,-x);
	}

	@Test
	void thePaintersAccountSurvivesTheTurnIntoTheHall() {
		for (int x=-2;x<=1;x++) {
			assertTrue(at(hall(x,13,-9)).is(Blocks.DARK_OAK_PLANKS));
			assertTrue(at(hall(x,16,-9)).is(Blocks.DARK_OAK_PLANKS));
		}
		for (int x=-1;x<=0;x++) {
			assertTrue(at(hall(x,15,-9)).isAir());
			assertTrue(at(hall(x,15,-10)).is(Blocks.STRIPPED_BIRCH_WOOD));
		}
		for (int z=-3;z<=3;z++) if (z!=0) walk(hall(0,12,z));
		for (int x:new int[]{-1,1}) {
			assertTrue(at(hall(x,13,0)).is(Blocks.DARK_OAK_SLAB));
			assertTrue(at(hall(x,14,0)).is(x<0?Blocks.CARPET.white():Blocks.CARPET.black()));
		}
		assertTrue(at(hall(-4,2,12)).is(Blocks.POTTED_WHITE_TULIP));
		assertTrue(at(hall(-4,1,12)).is(Blocks.BARREL));
		for (int x=-2;x<=1;x++) for (int z=12;z<=14;z++) walk(hall(x,0,z));
		for (int x=-2;x<=0;x++) walk(hall(x,12,9));
		assertTrue(at(hall(0,13,10)).is(Blocks.WATER_CAULDRON));
	}

	@Test
	void bothCouncilFlightsReachTheLecternViaTheAnteroom() {
		for (int x=-1;x<=0;x++) {
			for (int z=14;z>=7;z--) {
				if (z==11) door(hall(x,0,z),Direction.WEST);
				else walk(hall(x,0,z));
			}
		}
		for (int x=-2;x>=-11;x--) walk(hall(x,0,7));
		for (int x=-11;x<=-10;x++) {
			walk(hall(x,0,6));
			for (int i=1;i<=6;i++) tread(hall(x,i,6-i),Direction.WEST);
			walk(hall(x,6,-1));
			for (int i=1;i<=6;i++) tread(hall(x,6+i,-1-i),Direction.WEST);
		}
		for (int x=-11;x<=-7;x++) walk(hall(x,12,-8));
		for (int z=-7;z<=-4;z++) {
			if (z==-5) door(hall(-7,12,z),Direction.EAST);
			else walk(hall(-7,12,z));
		}
		for (int x=-6;x<=0;x++) walk(hall(x,12,-4));
		for (int z=-3;z<=-1;z++) walk(hall(0,12,z));
		var lectern=hall(0,13,0);
		assertTrue(at(lectern).is(Blocks.LECTERN) && at(lectern.above()).isAir(),"Missing or covered lectern");
	}
}
