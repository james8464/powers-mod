package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertSame;

class KingdomMasonryTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	@Test
	void firedClayTimberAndOrientedDetailsKeepTheirOwnMaterialAndState() {
		var fixed = java.util.List.of(Blocks.DYED_TERRACOTTA.red().defaultBlockState(),
				Blocks.DYED_TERRACOTTA.yellow().defaultBlockState(),Blocks.DARK_OAK_PLANKS.defaultBlockState(),
				Blocks.SPRUCE_PLANKS.defaultBlockState(),Blocks.CUT_COPPER.waxed().exposed().defaultBlockState(),
				Blocks.SANDSTONE_STAIRS.defaultBlockState().setValue(StairBlock.FACING,Direction.EAST));
		for (var k:ColourKingdom.ALL) for (var state:fixed) {
			for (int y=1;y<=94;y++) assertSame(state,KingdomMasonry.shade(k.ordinal(),13,y,-19,state));
		}
	}

	@Test
	void onlyLowStoneCanBeDampAndUpperLimestoneDriesToQuartz() {
		var brick=Blocks.STONE_BRICKS.defaultBlockState();
		var limestone=Blocks.CALCITE.defaultBlockState();
		for (var k:ColourKingdom.ALL) for (int x=-80;x<=80;x++) {
			int city=k.ordinal();
			assertSame(Blocks.SMOOTH_QUARTZ,KingdomMasonry.shade(city,x,58,23,limestone).getBlock());
			assertSame(brick,KingdomMasonry.shade(city,x,18,-17,brick));
			KingdomMasonry.finish(city,(u,y,z,state)->assertSame(brick,state)).set(x,0,0,brick);
		}
	}
}
