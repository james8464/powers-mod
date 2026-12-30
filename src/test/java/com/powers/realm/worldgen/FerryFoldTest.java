package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static com.powers.realm.worldgen.FerryFold.DIAL;
import static com.powers.realm.worldgen.FerryFold.SIGN;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FerryFoldTest {
	static {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	@Test void theSailLoftLaneServesTheLapisKeyThePigGateAndTheChest() {
		assertEquals(new BlockPos(86,66,-3088),DIAL);
		var lane=new HashMap<BlockPos,String>();
		for (int x=73;x<=87;x++) lane.put(new BlockPos(x,65,-3086),"Piglet lane");
		for (int x=82;x<=87;x++) for (int z=-3087;z<=-3085;z++)
			lane.put(new BlockPos(x,65,z),"Clock apron");
		lane.put(new BlockPos(83,65,-3088),"Gate");
		lane.put(new BlockPos(79,65,-3087),"Feed chest");
		lane.put(SIGN.south().below(),"Sign");
		KingdomPopulationTerrain.check(lane);
		var key=KingdomPopulationTerrain.doorway(DIAL);
		assertTrue(key[0].is(Blocks.CHISELED_TUFF_BRICKS) && key[1].is(Blocks.LAPIS_BLOCK));
		var chest=KingdomPopulationTerrain.doorway(new BlockPos(79,65,-3088));
		assertTrue(chest[1].is(Blocks.CHEST) && chest[2].isAir());
		assertEquals(Direction.SOUTH,chest[1].getValue(BlockStateProperties.HORIZONTAL_FACING));
	}

	@Test void aFreshHubCarriesTheWaxedClueOnlyOnTheRightBoard() {
		assertEquals(new BlockPos(81,66,-3088),SIGN);
		var pos=new ChunkPos(SIGN.getX()>>4,SIGN.getZ()>>4);
		var chunk=RealmChunkWriterTest.chunk(RealmChunkWriterTest.factory(),pos);
		try (var writer=new RealmChunkWriter(chunk)) {
			new RealmLandscape(RealmAtlas.BETWEEN,pos.getMinBlockX(),pos.getMinBlockZ(),writer,Blocks.SEA_LANTERN).paint();
		}
		var board=chunk.getBlockState(SIGN);
		assertTrue(board.is(Blocks.BIRCH_WALL_SIGN));
		assertEquals(Direction.SOUTH,board.getValue(BlockStateProperties.HORIZONTAL_FACING));
		var data=chunk.getBlockEntityNbt(SIGN);
		assertNotNull(data);
		assertEquals("minecraft:sign",data.getStringOr("id",""));
		assertTrue(data.getBooleanOr("is_waxed",false));
		var lines=data.read("front_text",SignText.CODEC).orElseThrow().getMessages(false);
		assertTrue(lines.get(2).getString().contains("clock") && lines.get(3).getString().contains("lapis"));
		assertFalse(FerryFold.inscribe(new CompoundTag(),board,SIGN.getX()+1,SIGN.getY(),SIGN.getZ()));
		assertFalse(FerryFold.inscribe(new CompoundTag(),board.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.WEST),
				SIGN.getX(),SIGN.getY(),SIGN.getZ()));
	}

	@Test void theFourChunkCornerKeepsTheColoursAnchoredAndTheJumpClear() {
		var blocks=new HashMap<BlockPos,BlockState>();
		for (int x:new int[]{72,56}) for (int z:new int[]{-24,-40}) paint(blocks,x,z);
		var whole=new HashMap<BlockPos,BlockState>();
		paint(whole,64,-32);
		assertEquals(whole,blocks);
		var flags=Blocks.WALL_BANNER;
		var order=java.util.List.of(flags.red(),flags.orange(),flags.yellow(),flags.lime(),flags.lightBlue(),flags.blue(),flags.purple());
		for (int i=0;i<order.size();i++) {
			var pos=new BlockPos(72+i,4,-27);
			var flag=blocks.get(pos);
			assertTrue(flag.is(order.get(i)));
			assertEquals(Direction.SOUTH,flag.getValue(BlockStateProperties.HORIZONTAL_FACING));
			assertTrue(blocks.get(pos.north()).isSolidRender());
		}
		assertTrue(blocks.get(new BlockPos(73,2,-25)).is(Blocks.OAK_PLANKS));
		var gate=new BlockPos(75,1,-25);
		assertTrue(blocks.get(gate).is(Blocks.BIRCH_FENCE_GATE));
		for (int y=0;y<=3;y++) for (int z=-1;z<=2;z++) {
			if (z==0 && y==0) continue;
			var pos=gate.offset(0,y,z);
			assertTrue(blocks.getOrDefault(pos,Blocks.AIR.defaultBlockState()).isAir(),pos::toString);
		}
	}

	private static void paint(Map<BlockPos,BlockState> blocks,int left,int top) {
		FerryFold.paint(new KingdomCanvas(1,left,top,(x,y,z,state)->{
			assertTrue(x>=left && x<left+16 && z>=top && z<top+16);
			assertTrue(x>=65 && x<=79 && z>=-30 && z<=-21);
			blocks.put(new BlockPos(x,y,z),state);
		}));
	}
}
