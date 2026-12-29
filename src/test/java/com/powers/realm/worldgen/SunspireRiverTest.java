package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/** Inspect final Middleworld chunks, including the later bridges, planting and river meadow. */
class SunspireRiverTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private final Map<BlockPos, BlockState[]> tiles=new HashMap<>();

	private BlockState[] paint(BlockPos tile) {
		var cells=new BlockState[24*256];
		int a=tile.getX(), b=tile.getZ();
		new RealmLandscape(RealmAtlas.BETWEEN,a,b,(x,y,z,state) -> {
			if (x<a || x>=a+16 || z<b || z>=b+16) fail("Crossed tile at "+tile);
			if (y>=59 && y<=82) cells[(y-59)*256+(x-a)*16+z-b]=state;
		},Blocks.SEA_LANTERN).paint();
		return cells;
	}

	private BlockState block(int x,int y,int z) {
		int a=ColourKingdom.YELLOW.x()+x, b=ColourKingdom.YELLOW.z()+z;
		var tile=new BlockPos(a & ~15,0,b & ~15);
		var state=tiles.computeIfAbsent(tile,this::paint)[(y+5)*256+(a&15)*16+(b&15)];
		return state==null ? Blocks.AIR.defaultBlockState() : state;
	}

	private void walk(int x,int y,int z) {
		var floor=block(x,y,z);
		if (!floor.isFaceSturdy(EmptyBlockGetter.INSTANCE,BlockPos.ZERO,Direction.UP)
				|| !block(x,y+1,z).isAir() || !block(x,y+2,z).isAir()) fail("No path at "+new BlockPos(x,y,z));
	}

	private void climb(int x,int y,int z,Direction face) {
		var step=block(x,y,z);
		if (!(step.getBlock() instanceof StairBlock) || step.getValue(StairBlock.FACING)!=face
				|| !block(x,y+1,z).isAir() || !block(x,y+2,z).isAir()) fail("Blocked stair at "+new BlockPos(x,y,z));
	}

	@Test
	void swimFromTheMoatToTheCityAndClimbTheWallStair() {
		for (int z=254;z>=223;z--) {
			int lane=32+Math.clamp((z-230)/2,0,10);
			for (int x=lane-1;x<=lane+1;x++) {
				for (int y=-3;y<=-2;y++) assertTrue(block(x,y,z).is(Blocks.WATER),"No water at "+new BlockPos(x,y,z));
				for (int y=-1;y<=1;y++) assertTrue(block(x,y,z).isAir(),"Blocked swim at "+new BlockPos(x,y,z));
			}
		}
		for (int x=30;x<=34;x++) {
			climb(x,-1,222,Direction.NORTH);
			climb(x,0,221,Direction.NORTH);
		}
		for (int x=30;x<=36;x++) walk(x,0,220);
		for (int i=0;i<12;i++) climb(37+i,i+1,220,Direction.EAST);
		walk(49,12,220);
	}

	@Test
	void riverGateKeepsThreeArchwaysAndTheWalkAcrossTheBreachOpen() {
		for (int x=-4;x<=4;x++) for (int z=238;z<=276;z++) walk(x,0,z);
		assertTrue(block(0,0,250).is(Blocks.OAK_PLANKS));
		for (int x=-26;x<=38;x++) walk(x,12,229);
		for (int s : new int[]{-1,1}) {
			for (int z=221;z<=237;z++) {
				walk(s*13,0,z);
				walk(0,0,z);
				assertTrue(block(s*18,18,z).isAir(),"Tower hides the skyline");
			}
			for (int i=0;i<6;i++) {
				climb(22*s,i+1,225+i,Direction.SOUTH);
				climb(20*s,i+7,230-i,Direction.NORTH);
			}
			for (int x=20;x<=22;x++) walk(x*s,6,231);
			walk(20*s,12,224);
		}
		for (int y=1;y<=12;y++) assertTrue(block(28,y,236).is(Blocks.SCAFFOLDING));
		for (int z=235;z>=229;z--) walk(28,12,z);
		assertTrue(block(32,12,229).is(Blocks.SPRUCE_PLANKS));
		assertTrue(block(44,7,236).is(Blocks.QUARTZ_PILLAR));
	}
}
