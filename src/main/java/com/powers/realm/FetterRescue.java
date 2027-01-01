package com.powers.realm;

import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.realm.worldgen.FetterBasin;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.testing.TestingOverrides;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/** The clock holds one echo for each captive. Substitutions belong to the visitor. */
final class FetterRescue {
	static final String MEMORY="fetter_apprentice";

	private FetterRescue() {}

	private static boolean known(ServerPlayer p,String key) {
		return TestingOverrides.unrestricted(p.getUUID()) || PlayerPowers.get(p).realmMemories().contains(key);
	}

	static boolean intact(ServerPlayer p,BlockPos pos,RosePassage.Path path) {
		if (!p.level().getBlockState(pos).is(Blocks.LODESTONE)) return false;
		return switch(path) {
			case BASIN -> ScarletRestart.ALTAR.equals(pos) && p.getOffhandItem().is(Items.ECHO_SHARD) && known(p,QuietCrossing.MEMORY);
			case VISOR -> FetterBasin.LANDING.equals(pos);
			case ESCAPE -> FetterBasin.CRADLE.equals(pos) && p.getOffhandItem().is(Items.COMPASS) && known(p,MEMORY);
			default -> false;
		};
	}

	static boolean touch(Player who,BlockPos pos) {
		boolean enter=ScarletRestart.ALTAR.equals(pos) && who.getOffhandItem().is(Items.ECHO_SHARD);
		boolean exit=FetterBasin.LANDING.equals(pos);
		if (!enter && !exit && !FetterBasin.CRADLE.equals(pos)) return false;
		if (!who.getMainHandItem().isEmpty() || who.isSpectator() || !who.isAlive()
				|| RealmAtlas.of(who.level())!=RealmAtlas.BETWEEN || !who.isWithinBlockInteractionRange(pos,0)
				|| !who.level().getBlockState(pos).is(Blocks.LODESTONE)) return false;
		if (!(who instanceof ServerPlayer p) || !TideKeeper.ready(p,pos) || !RealmTether.capture(p).matches(p)) return true;
		if (exit) RosePassage.start(p,pos,RosePassage.Path.VISOR);
		else if (!known(p,QuietCrossing.MEMORY)) hint(p,"Learn Twin Veil at Glass Keep first.");
		else if (enter) RosePassage.start(p,pos,RosePassage.Path.BASIN);
		else if (intact(p,pos,RosePassage.Path.ESCAPE)) RosePassage.start(p,pos,RosePassage.Path.ESCAPE);
		else if (PlayerPowers.get(p).realmMemories().contains(MEMORY)) hint(p,"Compass offhand. The clock can send you both to Glass Keep.");
		else if (!p.isShiftKeyDown() || !p.getOffhandItem().is(Items.ECHO_SHARD))
			hint(p,"The apprentice needs a substitute. Crouch and touch the dial to leave one echo shard from your off hand.");
		else if (PlayerPowers.get(p).discoverRealmMemory(MEMORY)) {
			if (!TestingOverrides.unrestricted(p.getUUID())) p.getOffhandItem().consume(1,p);
			PowersPackets.syncTo(p);
			BeaconRescue.sound(p,p.position(),SoundEvents.AMETHYST_BLOCK_RESONATE,.55F);
			hint(p,"The shard ticks in their place. Touch again with a compass offhand for Glass Keep, or walk south to return to the Hush. Crouch with the compass at the Rose Exchange to trace the fourth signal.");
		}
		return true;
	}

	private static void hint(ServerPlayer p,String line) {
		p.sendSystemMessage(Component.literal("Fetter Basin · "+line).withColor(0xffc6a0));
	}
}
