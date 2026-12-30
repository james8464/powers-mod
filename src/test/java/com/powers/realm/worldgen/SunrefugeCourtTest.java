package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WoolCarpetBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static com.powers.realm.worldgen.Sunrefuge.COURT;
import static com.powers.realm.worldgen.SunrefugeCourt.THRONE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SunrefugeCourtTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private final Map<BlockPos,BlockState> scene=new HashMap<>();
	private final Set<BlockPos> chunks=new HashSet<>();

	private static BlockPos cell(int u,int h,int v) {
		return COURT.offset(v,h,-u);
	}

	private BlockState at(BlockPos pos) {
		int x=pos.getX()&~15,z=pos.getZ()&~15;
		if (chunks.add(new BlockPos(x,0,z))) new RealmLandscape(RealmAtlas.BETWEEN,x,z,
				StoneFinish.dress(RealmAtlas.BETWEEN,(a,y,b,s)->{
					assertTrue((a-x|b-z)>>>4==0);
					if (y<80) return;
					var q=new BlockPos(a,y,b);
					if (s.isAir()) scene.remove(q);
					else scene.put(q,s);
				}),Blocks.SEA_LANTERN).paint();
		return scene.getOrDefault(pos,Blocks.AIR.defaultBlockState());
	}

	private void walk(int u,int h,int v) {
		var floor=cell(u,h,v);
		var feet=at(floor.above());
		assertTrue(at(floor).isFaceSturdy(EmptyBlockGetter.INSTANCE,floor,Direction.UP)
				&& (feet.isAir() || feet.getBlock() instanceof WoolCarpetBlock) && at(floor.above(2)).isAir(),
				()->"Blocked at "+floor+" "+feet);
	}

	private void doorway(int u,int v) {
		var lower=at(cell(u,1,v));
		assertTrue(DoorBlock.isWoodenDoor(lower) && lower.getValue(DoorBlock.FACING)==Direction.EAST
				&& lower.getValue(DoorBlock.HALF)==DoubleBlockHalf.LOWER);
		assertEquals(lower.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER),at(cell(u,2,v)));
	}

	@Test void theRoyalAisleLeadsToAnExposedGoldSeat() {
		for (int v=14;v>=-4;v--) {
			if (v==7) doorway(0,v);
			else walk(0,0,v);
		}
		for (int u=-2;u<=2;u++) for (int v=-4;v<=6;v++)
			assertTrue(at(cell(u,1,v)).is(((u+v)&1)==0?Blocks.CARPET.yellow():Blocks.CARPET.white()));
		for (int i=1;i<=2;i++) {
			var pos=cell(0,i,-4-i);
			var step=at(pos);
			assertTrue(step.getBlock() instanceof StairBlock && step.getValue(StairBlock.FACING)==Direction.WEST
					&& step.getValue(StairBlock.HALF)==Half.BOTTOM);
			assertTrue(at(pos.above()).isAir() && at(pos.above(2)).isAir() && at(pos.east().above(2)).isAir());
		}
		walk(0,2,-7);
		assertEquals(new BlockPos(686,97,-3296),THRONE);
		assertTrue(at(THRONE).is(Blocks.GOLD_BLOCK) && at(THRONE.above()).isAir() && at(THRONE.above(2)).isAir());
		for (int u:new int[]{-1,1}) assertTrue(at(cell(u,3,-8)).is(Blocks.CHISELED_SANDSTONE));
	}

	@Test void bothServiceRoomsHaveTwoRoutesOut() {
		for (int s:new int[]{-1,1}) {
			for (int i=1;i<=12;i++) {
				walk(i*s,0,-2);
				walk(i*s,0,11);
			}
			for (int v=-1;v<=10;v++) {
				if (v==3) doorway(s*12,v);
				else walk(s*12,0,v);
			}
			for (int v=-3;v>=-6;v--) walk(s*12,0,v);
		}
		assertTrue(at(cell(-13,1,-5)).is(Blocks.FURNACE));
		assertTrue(at(cell(14,1,0)).is(Blocks.CARTOGRAPHY_TABLE));
		var head=at(cell(11,1,-7));
		assertTrue(head.is(Blocks.BED.yellow()) && head.getValue(BlockStateProperties.HORIZONTAL_FACING)==Direction.WEST);
	}

	@Test void gardenWallsLeaveTheEntireAscentOpen() {
		var surface=new HashSet<>();
		for (int v=15;v<=24;v++) for (int u=-2;u<=2;u++) {
			var step=cell(u,15-v,v);
			var tread=at(step);
			assertTrue(tread.getBlock() instanceof StairBlock && tread.getValue(StairBlock.FACING)==Direction.WEST);
			assertTrue(at(step.above()).isAir() && at(step.above(2)).isAir());
			surface.add(tread.getBlock());
		}
		assertTrue(surface.size()>=4);
		for (int s:new int[]{-1,1}) {
			assertTrue(at(cell(11*s,0,17)).is(Blocks.OCHRE_FROGLIGHT));
			assertTrue(at(cell(11*s,0,18)).is(Blocks.COPPER_GRATE.waxed().exposed()));
		}
		assertTrue(at(cell(-10,-6,22)).is(Blocks.OXEYE_DAISY));
		assertTrue(at(cell(10,-6,22)).is(Blocks.FERN));
	}

	@Test void wallsDoNotLeaveThePlotOrLoseAnyCoursesAtSeams() {
		var main=plot(0);
		var shifted=plot(6);
		assertEquals(main.size(),shifted.size());
		main.forEach((pos,state)->assertEquals(state,shifted.get(pos),pos::toString));
		for (int u:new int[]{-17,17}) for (int y=-8;y<=4;y++)
			assertTrue(main.containsKey(new BlockPos(u,y,20)),"Unfinished projecting pier");
		for (int u=-8;u<=8;u++) for (int v=-10;v<=6;v++) {
			int y=30;
			while (y>=8 && !main.containsKey(new BlockPos(u,y,v))) y--;
			assertTrue(y>=8,"Open roof at "+u+","+v);
		}
	}

	private static Map<BlockPos,BlockState> plot(int shift) {
		var result=new HashMap<BlockPos,BlockState>();
		for (int i=-32+shift;i<=22;i+=16) for (int j=-32+shift;j<=26;j+=16) {
			int a=i,b=j;
			SunrefugeCourt.paint(new KingdomCanvas(2,a,b,(x,y,z,s)->{
				assertTrue((x-a|z-b)>>>4==0);
				assertTrue(Math.abs(x)<=22 && z>=-19 && z<=26 && y>=-16 && y<=30);
				var pos=new BlockPos(x,y,z);
				if (s.isAir()) result.remove(pos);
				else result.put(pos,s);
			}));
		}
		return result;
	}
}
