package com.powers.item;

import com.powers.realm.worldgen.FirstHearth;
import com.powers.realm.worldgen.RealmAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/** A single factory route. No player history is recorded on the device or in the world. */
public final class FirstPassage {
	private static final BlockPos LAB=new BlockPos(102,67,-4530);

	private FirstPassage() {}

	public static BlockPos destination(Player player) {
		if(!player.getOffhandItem().is(Items.REDSTONE) || RealmAtlas.of(player.level())!=RealmAtlas.BETWEEN)
			return null;
		var here=player.blockPosition();
		if(LAB.equals(here)) return FirstHearth.LANDING;
		return FirstHearth.LANDING.equals(here)?LAB:null;
	}

	static boolean intact(Player player,BlockPos feet) {
		var level=player.level();
		return level.hasChunk(feet.getX()>>4,feet.getZ()>>4)
				&& level.getBlockState(feet.below()).is(Blocks.CHISELED_COPPER.waxed().exposed());
	}
}
