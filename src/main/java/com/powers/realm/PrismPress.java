package com.powers.realm;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.phys.AABB;

import static com.powers.realm.worldgen.PrismBench.PAD;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.ATTACH_FACE;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING;

/** Each native button powers the top pair and the iron block between the lower two.
 * The lever is a request to craft. It never latches the public press shut. */
final class PrismPress {
	private static final int[] SIDES={-1,1};

	private PrismPress() {}

	static boolean intact(ServerPlayer p) {
		var level=p.level();
		for (int s:SIDES) {
			var bank=PAD.offset(0,1,2*s);
			var cap=level.getBlockState(bank.above());
			if (!level.getBlockState(bank).is(Blocks.IRON_BLOCK) || !cap.is(Blocks.POLISHED_BLACKSTONE_BUTTON)
					|| cap.getValue(ATTACH_FACE)!=AttachFace.FLOOR || !OrangeInquiry.siteAllowed(p,bank)
					|| !OrangeInquiry.siteAllowed(p,bank.above())) return false;
			for (int x:SIDES) for (int y=0;y<=1;y++) {
				var pos=bank.offset(x,y,0);
				var jaw=level.getBlockState(pos);
				if (!jaw.is(Blocks.PISTON) || jaw.getValue(FACING)!=(s<0?Direction.SOUTH:Direction.NORTH)
						|| !OrangeInquiry.siteAllowed(p,pos) || !OrangeInquiry.siteAllowed(p,PAD.offset(x,1+y,s)))
					return false;
			}
		}
		return true;
	}

	// Keep simultaneous recipes independent. Skip the stroke if a visitor, a build,
	// or a previous stroke occupies even one of the four swept columns.
	static void closeIfClear(ServerPlayer p) {
		var level=p.level();
		for (int z:SIDES) for (int x:SIDES) {
			var toe=PAD.offset(x,1,z);
			if (!level.getBlockState(toe).isAir() || !level.getBlockState(toe.above()).isAir()) return;
			var box=new AABB(toe).expandTowards(0,1,0);
			if (!level.getEntities((Entity)null,box,e->!e.isSpectator()).isEmpty()) return;
		}
		for (int s:SIDES) {
			BlockPos pos=PAD.offset(0,2,2*s);
			var state=level.getBlockState(pos);
			if (state.getBlock() instanceof ButtonBlock cap && !state.getValue(ButtonBlock.POWERED))
				cap.press(state,level,pos,p);
		}
	}
}
