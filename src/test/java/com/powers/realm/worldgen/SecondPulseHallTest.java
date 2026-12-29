package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class SecondPulseHallTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private final Map<BlockPos,BlockState> blocks=new HashMap<>();
	private final Set<Long> chunks=new HashSet<>();

	private BlockState at(BlockPos pos) {
		int x=pos.getX()&~15,z=pos.getZ()&~15;
		if (chunks.add(((long)x<<32)|(z&0xffffffffL))) {
			new RealmLandscape(RealmAtlas.BETWEEN,x,z,StoneFinish.dress(RealmAtlas.BETWEEN,(a,y,b,state)->{
				if (a<x || b<z || a>=x+16 || b>=z+16) fail("Escaped Sunspire chunk");
				if (y>=54 && y<=68) blocks.put(new BlockPos(a,y,b),state);
			}),Blocks.SEA_LANTERN).paint();
		}
		return blocks.getOrDefault(pos,Blocks.AIR.defaultBlockState());
	}

	private void clear(BlockPos pos) {
		assertTrue(at(pos).getCollisionShape(EmptyBlockGetter.INSTANCE,pos).isEmpty(),
				()->"Blocked at "+pos+" by "+at(pos));
	}

	private void walk(BlockPos floor) {
		assertTrue(at(floor).isFaceSturdy(EmptyBlockGetter.INSTANCE,floor,Direction.UP)
				|| at(floor).is(Blocks.DIRT_PATH),()->"No footing at "+floor+" "+at(floor));
		clear(floor.above());
		clear(floor.above(2));
	}

	@Test
	void fromFerryRoadToBothStationsAndPatientBed() {
		for (int x=1160;x<=1172;x++) walk(new BlockPos(x,64,-2928));
		for (int z=-2928;z<=-2925;z++) walk(new BlockPos(1171,64,z));
		assertTrue(at(new BlockPos(1172,65,-2925)).is(Blocks.LECTERN));
		for (int i=0;i<10;i++) {
			var step=new BlockPos(1173+i,64-i,-2928);
			var tread=at(step);
			assertTrue(tread.getBlock() instanceof StairBlock && tread.getValue(StairBlock.FACING)==Direction.WEST
					&& tread.getValue(StairBlock.HALF)==Half.BOTTOM,()->"Missing west tread at "+step);
			clear(step.above());
			clear(step.above(2));
			clear(step.above(3));
		}
		for (int x=1183;x<=1194;x++) walk(new BlockPos(x,54,-2928));
		for (int z=-2933;z<=-2925;z++) walk(new BlockPos(1192,54,z));
		for (int z:new int[]{-2931,-2925}) walk(new BlockPos(1193,54,z));
		assertTrue(at(new BlockPos(1192,54,-2933)).is(Blocks.LAPIS_BLOCK));
		assertTrue(at(new BlockPos(1194,55,-2931)).is(Blocks.GOLD_BLOCK));
		assertTrue(at(new BlockPos(1194,55,-2925)).is(Blocks.OBSIDIAN));
		assertTrue(at(new BlockPos(1195,56,-2928)).is(Blocks.REDSTONE_BLOCK));
	}
}
