package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class CampLockupTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private final Map<BlockPos,BlockState> blocks=new HashMap<>();

	private void generate() {
		for (int x=832;x<=848;x+=16) for (int z=-3152;z<=-3136;z+=16) {
			int left=x,north=z;
			new RealmLandscape(RealmAtlas.BETWEEN,x,z,StoneFinish.dress(RealmAtlas.BETWEEN,(a,y,b,state)->{
				if (a<left || a>=left+16 || b<north || b>=north+16) fail("Lockup escaped its chunk");
				if (y>=73 && y<=89) blocks.put(new BlockPos(a,y,b),state);
			}),Blocks.SEA_LANTERN).paint();
		}
	}

	private BlockState at(BlockPos pos) {
		return blocks.getOrDefault(pos,Blocks.AIR.defaultBlockState());
	}

	private BlockState expect(int x,int y,int z,Block block) {
		var pos=new BlockPos(x,y,z);
		assertTrue(at(pos).is(block),()->"Expected "+block+" got "+at(pos)+" at "+pos);
		return at(pos);
	}

	private void clear(BlockPos pos) {
		assertTrue(at(pos).getCollisionShape(EmptyBlockGetter.INSTANCE,pos).isEmpty()
				&& at(pos).getFluidState().isEmpty(),()->"Blocked at "+pos+" by "+at(pos));
	}

	private void walk(int x,int y,int z) {
		var pos=new BlockPos(x,y,z);
		assertTrue(at(pos).isFaceSturdy(EmptyBlockGetter.INSTANCE,pos,Direction.UP),()->"Missing floor at "+pos);
		clear(pos.above());
		clear(pos.above(2));
	}

	@Test
	void fromMusterStreetToBothGaolsAndBackToTheMarker() {
		generate();
		for (int x=834;x<840;x++) walk(x,85,-3125);
		for (int z=-3126;z<=-3125;z++) {
			for (int i=0;i<11;i++) {
				var step=new BlockPos(840+i,85-i,z);
				var state=at(step);
				assertTrue(state.getBlock() instanceof StairBlock && state.getValue(StairBlock.FACING)==Direction.WEST
						&& state.getValue(StairBlock.HALF)==Half.BOTTOM,()->"Missing tread at "+step);
				for (int j=1;j<=3;j++) clear(step.above(j));
			}
		}
		for (int z=-3125;z>=-3143;z--) walk(851,74,z);
		expect(851,74,-3127,Blocks.LODESTONE);
		for (int x=837;x<851;x++) walk(x,74,-3143);
		for (int z=-3142;z<=-3139;z++) walk(837,74,z);
		for (int x:new int[]{839,847}) expect(x,75,-3144,Blocks.CUT_COPPER.waxed().exposed());
		for (int x:new int[]{841,845}) {
			for (int z:new int[]{-3144,-3146}) expect(x,75,z,Blocks.STONE_PRESSURE_PLATE);
			for (int y=75;y<=76;y++) assertTrue(expect(x,y,-3145,Blocks.IRON_DOOR)
					.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF)==(y==75?DoubleBlockHalf.LOWER:DoubleBlockHalf.UPPER));
			for (int side:new int[]{-1,1}) expect(x+side,76,-3144,Blocks.REDSTONE_WALL_TORCH);
			walk(x,74,-3147);
		}
	}

	@Test
	void visitorCanSeeThePrisonerAndShootAcrossTheSealedPool() {
		generate();
		expect(832,74,-3139,Blocks.CHISELED_POLISHED_BLACKSTONE);
		walk(832,74,-3139);
		for (int x=832;x<853;x++) expect(x,76,-3139,Blocks.AIR);
		expect(836,75,-3139,Blocks.LECTERN);
		expect(836,75,-3138,Blocks.CRAFTING_TABLE);
		assertTrue(expect(836,75,-3140,Blocks.HOPPER).getValue(HopperBlock.FACING)==Direction.NORTH);
		expect(836,75,-3141,Blocks.BARREL);
		expect(853,76,-3139,Blocks.TARGET);
		for (int side:new int[]{-1,1}) {
			expect(853,76,-3139+side,Blocks.REDSTONE_LAMP);
			expect(853,76,-3139+3*side,Blocks.POLISHED_BLACKSTONE_BUTTON);
		}
		for (int x=840;x<=845;x++) for (int z=-3141;z<=-3138;z++) {
			var cell=new BlockPos(x,74,z);
			assertTrue(!at(cell).getFluidState().isEmpty(),()->"Lost water at "+cell);
			for (var d:Direction.values()) if (d!=Direction.UP) {
				var adjacent=cell.relative(d);
				assertTrue((adjacent.getX()>>4)==(x>>4) && (adjacent.getZ()>>4)==(z>>4)
						&& (!at(adjacent).getFluidState().isEmpty()
						|| at(adjacent).isFaceSturdy(EmptyBlockGetter.INSTANCE,adjacent,d.getOpposite())),
						()->"Unsealed water at "+cell+" towards "+d);
			}
		}
	}
}
