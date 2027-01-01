package com.powers.realm;

import com.powers.item.ImportedArtifactItem;
import com.powers.item.MiniportalRules;
import com.powers.realm.worldgen.RealmAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** An intact return bench can wind a single Miniportal for a long search party. */
final class RelayWinding {
	static final BlockPos CORE=new BlockPos(87,75,-4534);

	private RelayWinding() {}

	static boolean use(Player player,BlockPos pos) {
		if (!CORE.equals(pos) || RealmAtlas.of(player.level())!=RealmAtlas.BETWEEN
				|| player.isSpectator() || !player.isAlive()) return false;
		var device=player.getMainHandItem();
		if (!device.isEmpty() && (!(device.getItem() instanceof ImportedArtifactItem relic)
				|| !relic.texture().equals("device_miniportal"))) return false;
		var level=player.level();
		if (!level.hasChunk(pos.getX()>>4,pos.getZ()>>4) || !level.getBlockState(pos).is(Blocks.LODESTONE)) return false;
		if (!(player instanceof ServerPlayer operator)) return true;
		if (!operator.isWithinBlockInteractionRange(pos,0) || !FerrymanGuard.present(operator)
				|| !TideKeeper.ready(operator,pos)) return true;
		for (Direction d:Direction.Plane.HORIZONTAL) {
			var contact=pos.below().relative(d);
			if (!level.getBlockState(contact).is(Blocks.CUT_COPPER.waxed().exposed())
					|| !OrangeInquiry.siteAllowed(operator,contact))
				return tell(operator,"The return circuit is broken. Check all four copper contacts.");
		}
		var fuel=player.getOffhandItem();
		if (device.isEmpty() || !fuel.is(Items.REDSTONE_BLOCK))
			return tell(operator,"Field notes · Hold a Miniportal and carry a redstone block in your other hand. Ten crossings. Bind a Lodestone where you want to return.");
		if (MiniportalRules.remaining(device)>MiniportalRules.MAX_CHARGES)
			return tell(operator,"The coil is still hot. Use the reserve down to two charges first.");
		if (device.getCount()!=1 || player.getCooldowns().isOnCooldown(device)) return true;
		fuel.consume(1,operator);
		MiniportalRules.wind(device);
		BeaconRescue.sound(operator,Vec3.atCenterOf(pos),SoundEvents.BEACON_ACTIVATE,1.5F);
		return tell(operator,"Ten crossings stored. The first bound Lodestone in your pack sets the return point.");
	}

	private static boolean tell(ServerPlayer player,String message) {
		player.sendSystemMessage(Component.literal(message));
		return true;
	}
}
