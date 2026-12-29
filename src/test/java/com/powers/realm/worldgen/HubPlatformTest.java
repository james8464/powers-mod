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
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.properties.StairsShape;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static com.powers.realm.ColourKingdom.HUB_FLOOR_Y;
import static com.powers.realm.ColourKingdom.HUB_X;
import static com.powers.realm.ColourKingdom.HUB_Z;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class HubPlatformTest {
	static {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	// Heights relative to the copper compass. Use the actual seams, dressing and order of placement.
	private final Map<BlockPos,BlockState> cells=new HashMap<>();

	private void draw(int cx,int cz) {
		new RealmLandscape(RealmAtlas.BETWEEN,cx,cz,StoneFinish.dress(RealmAtlas.BETWEEN,(x,y,z,s)->{
			if (x<cx || x>=cx+16 || z<cz || z>=cz+16) fail("Hub escaped its chunk");
			if (y>=63 && y<=120) cells.put(new BlockPos(x-HUB_X,y-64,z-HUB_Z),s);
		}),Blocks.SEA_LANTERN).paint();
	}

	private BlockState at(BlockPos p) {
		return cells.getOrDefault(p,Blocks.AIR.defaultBlockState());
	}

	private void clear(BlockPos p) {
		assertTrue(at(p).isAir(),()->"Blocked by "+at(p)+" at "+p);
	}

	private void solid(BlockPos p) {
		assertTrue(at(p).isFaceSturdy(EmptyBlockGetter.INSTANCE,p,Direction.UP),()->"Unsupported at "+p);
	}

	@Test
	void finishedDeckHasEightExitsAndRoomForEveryArrival() {
		for (int x=-40;x<40;x+=16) for (int z=-40;z<40;z+=16) draw(HUB_X+x,HUB_Z+z);
		assertEquals(67,HUB_FLOOR_Y);
		assertTrue(at(new BlockPos(0,3,0)).is(Blocks.LODESTONE));
		for (int y=4;y<=55;y++) clear(new BlockPos(0,y,0));
		for (int x=-7;x<=7;x++) for (int z=-7;z<=7;z++) deck(x,z);
		for (var kingdom:ColourKingdom.ALL) {
			var pos=new BlockPos(kingdom.markerX(),0,kingdom.markerZ());
			assertTrue(at(pos).is(Blocks.CUT_COPPER.waxed().exposed()),kingdom.id());
			clear(pos.above());
			clear(pos.above(2));
		}
		for (var dir:Direction.Plane.HORIZONTAL) for (int i=8;i<=16;i++) {
			var straight=BlockPos.ZERO.relative(dir,i);
			var diagonal=straight.relative(dir.getClockWise(),i);
			for (var p:new BlockPos[]{straight,diagonal,diagonal.relative(dir)}) {
				solid(p);
				clear(p.above());
				clear(p.above(2));
			}
		}
		gardens();
		raisedEdging();
		paving();
		gateApproaches();
	}

	private void gateApproaches() {
		int flags=0,cobbles=0,damp=0,breaks=0;
		for (int x=-37;x<=37;x++) for (int z=-37;z<=37;z++) {
			double r=Math.hypot(x,z);
			if (r<24 || r>=38) continue;
			int a=Math.abs(x),b=Math.abs(z);
			double edge=Math.min(Math.min(a,b),Math.abs(a-b)/Math.sqrt(2));
			if (edge>=4.6) continue;
			var p=new BlockPos(x,0,z);
			var stone=at(p);
			if (edge<=2) {
				solid(p);
				clear(p.above());
				clear(p.above(2));
			}
			if (stone.hasProperty(BlockStateProperties.SLAB_TYPE)) {
				assertEquals(SlabType.BOTTOM,stone.getValue(BlockStateProperties.SLAB_TYPE));
				solid(p.below());
				clear(p.above());
				breaks++;
			}
			if (stone.is(Blocks.STONE_BRICKS)) flags++;
			if (stone.is(Blocks.COBBLESTONE)) cobbles++;
			if (stone.is(Blocks.MOSSY_STONE_BRICKS) || stone.is(Blocks.MOSSY_COBBLESTONE)) damp++;
		}
		assertTrue(flags>cobbles && cobbles>damp && damp>100);
		assertTrue(breaks>0 && breaks<40);
	}

	private void raisedEdging() {
		for (var road:Direction.Plane.HORIZONTAL) for (int side:new int[]{-1,1}) {
			for (int i=12;i<=19;i++) {
				var p=BlockPos.ZERO.relative(road,i).relative(road.getClockWise(),5*side);
				solid(p);
				if (i==12) {
					assertEquals(road.getClockWise().getAxis(),at(p).getValue(BlockStateProperties.AXIS));
					clear(p.above());
				}
				else {
					var kerb=at(p.above());
					assertTrue(kerb.is(Blocks.OAK_SLAB),p::toString);
					assertEquals(SlabType.BOTTOM,kerb.getValue(BlockStateProperties.SLAB_TYPE));
				}
				clear(p.above(2));
			}
		}
		// Even cutting the corner diagonally, a sunken board cannot meet a raised sill.
		for (int x=-18;x<=18;x++) for (int z=-18;z<=18;z++) {
			var p=new BlockPos(x,0,z);
			if (!at(p).hasProperty(BlockStateProperties.SLAB_TYPE) || Math.hypot(x,z)>19) continue;
			for (int u=-1;u<=1;u++) for (int v=-1;v<=1;v++)
				assertTrue(!at(p.offset(u,1,v)).is(Blocks.OAK_SLAB),p::toString);
		}
	}

	private void paving() {
		int grey=0,moss=0,drains=0;
		for (int x=-18;x<=18;x++) for (int z=-18;z<=18;z++) {
			int a=Math.max(Math.abs(x),Math.abs(z));
			if (a<=7 || Math.hypot(x,z)>19) continue;
			var p=new BlockPos(x,0,z);
			var s=at(p);
			if (a==8) solid(p); // A dip here would leave a full block up to the oak sill.
			if (s.is(Blocks.STONE_BRICKS)) grey++;
			if (s.is(Blocks.MOSSY_STONE_BRICKS)) moss++;
			if (!s.is(Blocks.COPPER_GRATE.waxed().exposed())) continue;
			assertTrue(at(p.below()).is(Blocks.POLISHED_BLACKSTONE));
			solid(p);
			clear(p.above());
			clear(p.above(2));
			drains++;
		}
		assertTrue(grey>=300 && moss>=16);
		assertEquals(5,drains);
		// Follow the grain of one repair on each side of the east and south chunk seams.
		assertEquals(Direction.Axis.X,at(new BlockPos(-6,0,-11)).getValue(BlockStateProperties.AXIS));
		assertEquals(Direction.Axis.Z,at(new BlockPos(9,0,3)).getValue(BlockStateProperties.AXIS));
		for (var p:new BlockPos[]{new BlockPos(-5,0,-10),new BlockPos(10,0,4),new BlockPos(4,0,11)}) {
			assertTrue(at(p).is(Blocks.OAK_SLAB));
			assertEquals(SlabType.BOTTOM,at(p).getValue(BlockStateProperties.SLAB_TYPE));
			clear(p.above(2));
		}
	}

	private void deck(int x,int z) {
		int a=Math.max(Math.abs(x),Math.abs(z)),b=Math.min(Math.abs(x),Math.abs(z));
		var p=new BlockPos(x,0,z);
		solid(p);
		if (a==7) {
			var sill=at(p.above());
			assertTrue(sill.is(Blocks.OAK_SLAB) && sill.getValue(BlockStateProperties.SLAB_TYPE)==SlabType.BOTTOM);
		} else solid(p.above());
		if (a<=2) solid(p.above(2));
		if (a<=1) {
			solid(p.above(3));
			for (int y=4;y<=11;y++) clear(p.above(y));
			sightlines(x,z);
			return;
		}
		if (a==6 && b==4) {
			assertTrue(at(p.above(2)).is(Blocks.CHISELED_STONE_BRICKS));
			for (int y=3;y<=7;y++) {
				var s=at(p.above(y));
				assertTrue(s.is(Blocks.COBBLESTONE_WALL) || s.is(Blocks.MOSSY_COBBLESTONE_WALL));
			}
			solid(p.above(8));
			return;
		}
		if (a<=3) {
			var s=at(p.above(5-a));
			assertTrue(s.getBlock() instanceof StairBlock && s.getValue(StairBlock.HALF)==Half.BOTTOM,p::toString);
			var inward=s.getValue(StairBlock.FACING);
			var upper=p.relative(inward);
			if (a==b) {
				var shape=s.getValue(StairBlock.SHAPE);
				assertTrue(shape==StairsShape.OUTER_LEFT || shape==StairsShape.OUTER_RIGHT);
				upper=upper.relative(shape==StairsShape.OUTER_LEFT?inward.getCounterClockWise():inward.getClockWise());
			} else assertEquals(StairsShape.STRAIGHT,s.getValue(StairBlock.SHAPE));
			assertEquals(a-1,Math.max(Math.abs(upper.getX()),Math.abs(upper.getZ())));
		}
		for (int y=a<=3?6-a:2;y<=6;y++) clear(p.above(y));
		if (Math.abs(x)==3 && Math.abs(z)==2) {
			assertTrue(at(p.above(8)).is(Blocks.LANTERN));
			assertTrue(at(p.above(9)).is(Blocks.IRON_CHAIN));
			solid(p.above(10));
		}
	}

	// Trace through the canopy from every occupied square. FerryClockTest separately checks the dial.
	private void sightlines(int dx,int dz) {
		int[][] clock={{0,39,-15},{-5,41,-12},{7,42,-11},{8,43,-11},
				{0,44,-6},{6,44,-7},{10,42,-10},{10,40,-15},{10,37,-20},{6,36,-23},
				{0,35,-24},{-6,36,-23},{-10,37,-20},{-10,40,-15},{-10,42,-10},{-6,44,-7}};
		for (var target:clock) for (int i=0;i<128;i++) {
			double t=i/512.,y=5.62+(target[1]+.5-5.62)*t;
			if (y>=12) break;
			clear(BlockPos.containing(.5+dx+(target[0]-dx)*t,y,.5+dz+(target[2]-dz)*t));
		}
	}

	private void gardens() {
		int pits=0,grass=0;
		for (int x=-18;x<=18;x++) for (int z=-18;z<=18;z++) {
			if (Math.hypot(x,z)>19) continue;
			var p=new BlockPos(x,0,z);
			if (at(p).hasProperty(BlockStateProperties.SLAB_TYPE)) {
				assertEquals(SlabType.BOTTOM,at(p).getValue(BlockStateProperties.SLAB_TYPE));
				solid(p.below());
				clear(p.above());
				pits++;
			} else solid(p);
			if (!at(p.above()).is(Blocks.TALL_GRASS)) continue;
			assertTrue(at(p).is(Blocks.GRASS_BLOCK) || at(p).is(Blocks.MOSS_BLOCK));
			assertEquals(at(p.above()).setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.UPPER),at(p.above(2)));
			grass++;
		}
		assertTrue(pits>=8 && grass>=8);
	}
}
