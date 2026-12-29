package com.powers.realm;

import com.powers.fx.PowerFx;
import com.powers.mind.MindSessionManager;
import com.powers.player.PlayerPowers;
import com.powers.power.AmethystDampening;
import com.powers.power.MagicUseGate;
import com.powers.power.crystals.RealmWaystep;
import com.powers.protection.PowerProtection;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import com.powers.protection.ProtectionQuery;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.sounds.SoundSource;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** The lodge remembers its traveller. The mountain only opens once, for everyone. */
public final class TempleDoor {
	static final String KEY = "ember_temple_open";
	static final String ECHO = "bellwake_eighth_step";
	static final BlockPos PAD = new BlockPos(-146, 90, -4519);
	static final BlockPos CENTRE = PAD.west(3).above(4);
	private static final BlockPos[] PANEL = BlockPos.betweenClosedStream(
			CENTRE.north(3).below(3), CENTRE.south(3).above(3)).map(BlockPos::immutable).toArray(BlockPos[]::new);
	private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_SUPPRESS_DROPS
			| Block.UPDATE_SKIP_ON_PLACE | Block.UPDATE_KNOWN_SHAPE;

	private TempleDoor() {}

	/** The closing door is a memory. A late party member can still get out. */
	static void crossing(ServerPlayer player) {
		var level=player.level();
		var pos=player.blockPosition();
		if (pos.getY()!=PAD.getY()+1 || Math.abs(pos.getZ()-CENTRE.getZ())>3
				|| RealmAtlas.of(level)!=RealmAtlas.BETWEEN || !player.isAlive() || player.isSpectator()
				|| !player.onGround() || player.getAbilities().flying || player.isPassenger() || player.isVehicle()) return;
		var data=PlayerPowers.get(player);
		if (!data.realmMemories().contains(TempleRite.COMPLETE) || data.realmMemories().contains(ECHO)
				|| !LoadedChunks.contains(level,pos) || !level.isEmptyBlock(pos)
				|| !level.getBlockState(pos.below()).is(Blocks.SMOOTH_QUARTZ) || MagicUseGate.timeLocked(player)
				|| MindSessionManager.blocksOrdinaryMagic(player.getUUID()) || AmethystDampening.update(player)
				|| AmethystDampening.isDampenedAt(level,pos) || !data.discoverRealmMemory(ECHO)) return;
		var behind=Vec3.atCenterOf(CENTRE.west(3));
		player.connection.send(new ClientboundSoundPacket(
				BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.PISTON_CONTRACT),SoundSource.BLOCKS,
				behind.x,behind.y,behind.z,.8F,.55F,player.getRandom().nextLong()));
		player.sendSystemMessage(Component.literal("I heard the door shut. I looked back. Daylight still reached the altar.")
				.withColor(0xECA889));
		player.sendSystemMessage(Component.literal(SevenFares.journal(data.realmMemories())));
		BellwakeCampaign.note(player,DryStorm.guide(data.realmMemories()));
	}

	static void visit(ServerPlayer player) {
		if (!player.blockPosition().equals(PAD.above()) || player.getY() != PAD.getY()+1
				|| !player.onGround() || !player.isAlive() || player.isRemoved() || player.isSpectator()
				|| player.getAbilities().flying || player.isFallFlying() || player.isPassenger() || player.isVehicle()) return;
		var level = player.level();
		// The complete door, lintel and pressure stone share one chunk.
		if (RealmAtlas.of(level) != RealmAtlas.BETWEEN || !LoadedChunks.contains(level,PAD)
				|| !level.getBlockState(PAD).is(Blocks.LODESTONE)
				|| !PlayerPowers.get(player).realmMemories().contains(RealmWaystep.EMBER_ARRIVAL)) return;
		var progress = level.getServer().overworld().getDataStorage().computeIfAbsent(RealmLandmarkSavedData.TYPE);
		String dimension = level.dimension().identifier().toString();
		if (progress.isComplete(dimension,KEY) || !level.getBlockState(CENTRE.above(4)).is(Blocks.REDSTONE_LAMP)
				|| MagicUseGate.timeLocked(player) || MindSessionManager.blocksOrdinaryMagic(player.getUUID())
				|| AmethystDampening.update(player) || AmethystDampening.isDampenedAt(level,CENTRE)
				|| PowerProtection.isSafeZone(level,player.position()) || !PowerProtection.mayRitual(player,level,PAD)
				|| !open(level,player)) return;
		progress.complete(dimension,KEY);
		PowerFx.sound(level,Vec3.atCenterOf(PAD),SoundEvents.PISTON_CONTRACT,.8F,.65F);
		PowerFx.sound(level,Vec3.atCenterOf(CENTRE),SoundEvents.VAULT_OPEN_SHUTTER,1.3F,.55F);
		player.sendSystemMessage(Component.literal("The stone gives way. Stand on the grey centre of each colour. Their thrones hold the counterspells.")
				.withColor(0xECA889));
	}

	private static Block original(BlockPos pos) {
		return pos.equals(CENTRE) ? Blocks.CHISELED_QUARTZ_BLOCK : Blocks.SMOOTH_STONE;
	}

	// Middleworld disallows ordinary terrain damage. This fixed mechanism still
	// respects each claim, and validates every stone before moving the first one.
	private static boolean open(ServerLevel level, ServerPlayer player) {
		for (var pos : PANEL) {
			if (!level.getBlockState(pos).is(original(pos)) || !level.getWorldBorder().isWithinBounds(pos)
					|| PowerProtection.isSafeZone(level,Vec3.atCenterOf(pos))
					|| !PowerProtectionAdapters.allows(new ProtectionQuery(
							ProtectionAction.TERRAIN,level,pos,player.getUUID(),null))) return false;
		}
		for (int i=0; i<PANEL.length; i++) {
			var pos = PANEL[i];
			if (level.getBlockState(pos).is(original(pos)) && level.setBlock(pos,Blocks.AIR.defaultBlockState(),FLAGS)) continue;
			// A placement veto must not leave a partial door or overwrite a replacement.
			for (int j=0; j<i; j++) if (level.isEmptyBlock(PANEL[j]))
				level.setBlock(PANEL[j],original(PANEL[j]).defaultBlockState(),FLAGS);
			return false;
		}
		return true;
	}
}
