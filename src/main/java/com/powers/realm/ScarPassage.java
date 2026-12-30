package com.powers.realm;

import com.powers.player.PlayerPowers;
import com.powers.realm.worldgen.FallenCourt;
import com.powers.realm.worldgen.LibraryVault;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.testing.TestingOverrides;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

final class ScarPassage {
	static final BlockPos VAULT=LibraryVault.MARKER.offset(-3,-2,0);

	private ScarPassage() {}

	static boolean invoked(ServerPlayer p) {
		return p.isShiftKeyDown() && p.getOffhandItem().is(Items.TORCH)
				&& (PlayerPowers.get(p).realmMemories().contains(VaultIndex.KEY)
				|| TestingOverrides.unrestricted(p.getUUID()));
	}

	// RosePassage checks the empty main hand, line of sight, tether and both
	// travel sites again after loading. Only the outbound leg needs the torch.
	static boolean intact(ServerPlayer p,BlockPos pos,RosePassage.Path path) {
		if (path==RosePassage.Path.FALLEN_COURT)
			return LibraryVault.MARKER.equals(pos) && p.level().getBlockState(pos).is(Blocks.CHISELED_DEEPSLATE) && invoked(p);
		return path==RosePassage.Path.VAULT && FallenCourt.RETURN.equals(pos) && p.level().getBlockState(pos).is(Blocks.LODESTONE);
	}

	static boolean use(Player who,BlockPos pos) {
		if (!FallenCourt.RETURN.equals(pos) || !who.getMainHandItem().isEmpty() || who.isSpectator()
				|| !who.isAlive() || RealmAtlas.of(who.level())!=RealmAtlas.BETWEEN
				|| !who.isWithinBlockInteractionRange(pos,0) || !who.level().hasChunk(pos.getX()>>4,pos.getZ()>>4)
				|| !who.level().getBlockState(pos).is(Blocks.LODESTONE)) return false;
		if (who instanceof ServerPlayer p) RosePassage.start(p,pos,who.isShiftKeyDown() && who.getOffhandItem().is(Items.SPYGLASS)
				?RosePassage.Path.BEND:RosePassage.Path.VAULT);
		return true;
	}
}
