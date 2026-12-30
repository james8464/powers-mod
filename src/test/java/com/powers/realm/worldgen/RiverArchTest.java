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
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static com.powers.realm.worldgen.RiverWorks.ARCH;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RiverArchTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private final Map<BlockPos,BlockState> scene=new HashMap<>();
	private final Set<BlockPos> chunks=new HashSet<>();

	private BlockState at(int u,int y,int v) {
		var pos=ARCH.offset(u,y,v);
		int x=pos.getX()&~15,z=pos.getZ()&~15;
		if (chunks.add(new BlockPos(x,0,z))) new RealmLandscape(RealmAtlas.BETWEEN,x,z,
				StoneFinish.dress(RealmAtlas.BETWEEN,(a,h,b,s)->{
					assertTrue((a-x|b-z)>>>4==0);
					if (h<92) return;
					scene.put(new BlockPos(a,h,b),s);
				}),Blocks.SEA_LANTERN).paint();
		return scene.getOrDefault(pos,Blocks.AIR.defaultBlockState());
	}

	private void walk(int u,int y,int v) {
		var floor=ARCH.offset(u,y,v);
		assertTrue(at(u,y,v).isFaceSturdy(EmptyBlockGetter.INSTANCE,floor,Direction.UP)
				&& at(u,y+1,v).isAir() && at(u,y+2,v).isAir(),floor::toString);
	}

	@Test void upTheEntireFlightToTheCarvedTop() {
		for (int x=-3;x<=3;x++) {
			walk(x,0,27);
			for (int z=26;z>=15;z--) {
				int y=27-z;
				var step=at(x,y,z);
				assertTrue(step.getBlock() instanceof StairBlock && step.getValue(StairBlock.FACING)==Direction.NORTH
						&& step.getValue(StairBlock.HALF)==Half.BOTTOM);
				assertTrue(at(x,y+1,z).isAir() && at(x,y+2,z).isAir());
			}
			walk(x,12,14);
		}
		for (int z=13;z>=3;z--) walk(0,12,z);
		assertEquals(new BlockPos(-6504,105,-3154),RiverArch.ALTAR);
		assertTrue(at(0,13,2).is(Blocks.CHISELED_QUARTZ_BLOCK) && at(0,14,2).isAir());
	}

	@Test void theTwoOpenCircuitsHaveAContinuousPoweredRouteToSeparateLamps() {
		for (int side:new int[]{-1,1}) {
			int x=5*side;
			assertEquals(ARCH.offset(x,14,7),side<0?RiverArch.WEST_KEY:RiverArch.EAST_KEY);
			walk(x,12,8);
			var key=at(x,14,7);
			assertTrue(key.is(Blocks.LEVER) && !key.getValue(BlockStateProperties.POWERED)
					&& key.getValue(BlockStateProperties.ATTACH_FACE)==AttachFace.WALL
					&& key.getValue(BlockStateProperties.HORIZONTAL_FACING)==Direction.SOUTH);
			assertTrue(at(x,14,6).is(Blocks.GOLD_BLOCK));
			assertTrue(at(6*side,14,6).is(Blocks.REDSTONE_LAMP));
			for (int i=0;i<=10;i++) {
				int y=14+i,z=5-i;
				assertTrue(at(x,y-1,z).is(Blocks.GOLD_BLOCK) && at(x,y+1,z).isAir());
				var lead=at(x,y,z);
				assertTrue(lead.is(Blocks.REDSTONE_WIRE));
				assertEquals(RedstoneSide.SIDE,lead.getValue(BlockStateProperties.SOUTH_REDSTONE));
				assertEquals(i==10?RedstoneSide.SIDE:RedstoneSide.UP,lead.getValue(BlockStateProperties.NORTH_REDSTONE));
			}
			assertTrue(at(x,24,-6).is(Blocks.REDSTONE_LAMP) && !at(x,24,-6).getValue(BlockStateProperties.LIT));
		}
	}

	@Test void eachScaffoldIsClimbableFromBothGroundAndGallery() {
		for (int s:new int[]{-1,1}) {
			int top=s<0?76:60;
			for (int x=1;x<29;x++) walk(x*s,12,10);
			for (int z=11;z<=19;z++) walk(29*s,0,z);
			for (int y=1;y<=top;y++) {
				var rung=at(29*s,y,10);
				assertTrue(rung.is(Blocks.LADDER) && rung.getValue(BlockStateProperties.HORIZONTAL_FACING)==Direction.SOUTH);
				assertTrue(at(29*s,y,9).isFaceSturdy(EmptyBlockGetter.INSTANCE,ARCH.offset(29*s,y,9),Direction.SOUTH));
			}
			for (int y=12;y<=top;y+=16) walk(29*s,y,11);
		}
	}

	@Test void noCutCablesOrClosedPortalWhenTheChunkOriginMoves() {
		var first=plot(0);
		var shifted=plot(7);
		assertEquals(first.size(),shifted.size());
		first.forEach((pos,state)->assertEquals(state,shifted.get(pos),pos::toString));
		assertTrue(first.get(new BlockPos(-30,89,10)).is(Blocks.LANTERN));
		assertTrue(first.get(new BlockPos(30,59,4)).is(Blocks.IRON_CHAIN));
		for (int y=18;y<=70;y++) for (int z=-9;z<=8;z++)
			assertTrue(!first.containsKey(new BlockPos(0,y,z)));
		// The open plane behind the altar widens above the two live runs of dust.
		for (int y=13;y<=65;y++) {
			int r=y<=26?4:y<=31?9:y<=43?11:y<=47?9:y<=50?7:y<=54?5:y<=56?4:y==57?3:1;
			for (int x=-r;x<=r;x++) {
				var cell=new BlockPos(x,y,-2);
				assertTrue(!first.containsKey(cell),cell::toString);
			}
		}
	}

	private static Map<BlockPos,BlockState> plot(int shift) {
		var result=new HashMap<BlockPos,BlockState>();
		for (int i=-48+shift;i<=37;i+=16) for (int j=-48+shift;j<=27;j+=16) {
			int a=i,b=j;
			RiverArch.paint(new KingdomCanvas(5,a,b,(x,y,z,s)->{
				assertTrue((x-a|z-b)>>>4==0);
				assertTrue(Math.abs(x)<=37 && Math.abs(z)<=27 && y>=0 && y<=90);
				var pos=new BlockPos(x,y,z);
				if (s.isAir()) result.remove(pos);
				else result.put(pos,s);
			}));
		}
		return result;
	}
}
