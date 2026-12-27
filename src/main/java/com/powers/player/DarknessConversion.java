package com.powers.player;

import com.powers.companion.PrivateCompanionManager;
import com.powers.fx.PowerFx;
import com.powers.item.ArtifactInventoryRuntime;
import com.powers.network.PowersPackets;
import com.powers.network.ShadowSwordPackets;
import com.powers.realm.RealmAffinity;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;

/** Both routes change the active allegiance. Each path keeps its earned ranks and separate energy pool. */
public final class DarknessConversion {
	private DarknessConversion() {}

	public static boolean infect(ServerPlayer player) {
		if (!player.isAlive() || player.isRemoved() || !player.addTag(SkillSystem.DARKNESS_TAG)) return false;
		var data = PlayerPowers.get(player);
		if (data.darknessLevel() < 1) data.setDarknessLevel(player, 1);
		finish(player, true);
		return true;
	}

	public static boolean purify(ServerPlayer player) {
		if (!player.isAlive() || player.isRemoved() || !player.removeTag(SkillSystem.DARKNESS_TAG)) return false;
		finish(player, false);
		return true;
	}

	private static void finish(ServerPlayer player, boolean dark) {
		DarkRealmExposure.reset(player);
		RealmAffinity.reconcile(player, RealmAffinity.kind(player.level()));
		PrivateCompanionManager.reconcileEligibility(player);
		ArtifactInventoryRuntime.reconcileOwnership(player);
		SkillSystem.refresh(player);
		SkillSystem.syncPathVisibility(player);
		PowersPackets.syncTo(player);
		ShadowSwordPackets.syncSelections(player);
		player.sendSystemMessage(Component.translatable(dark ? "conversion.powers.infected" : "conversion.powers.purified"));
		PowerFx.coloredBurst(player.level(), player.position().add(0, 1, 0), dark ? 0x0B0C0E : 0xFFF4BE, 24, 0.46);
		PowerFx.sound(player.level(), player.position(), dark ? SoundEvents.SCULK_CATALYST_BLOOM
				: SoundEvents.AMETHYST_BLOCK_RESONATE, 0.95f, dark ? 0.65f : 1.12f);
	}
}
