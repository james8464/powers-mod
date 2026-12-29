package com.powers.realm;

import com.powers.mind.MindSessionManager;
import com.powers.player.PlayerPowers;
import com.powers.power.AmethystDampening;
import com.powers.power.MagicUseGate;
import com.powers.protection.PowerProtection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** The two rubbings and their thunder belong to the reader. Neither site changes. */
public final class DryStorm {
	static final BlockPos LAMP = new BlockPos(-73,77,-4542);
	static final BlockPos TABLE = new BlockPos(-24,75,-4538);
	static final String WICK = "bellwake_dry_wick";
	static final String COMPLETE = "bellwake_dry_storm";

	private DryStorm() {}

	static boolean site(BlockPos pos) {
		return LAMP.equals(pos) || TABLE.equals(pos);
	}

	static boolean intact(Level level, BlockPos pos) {
		if (!level.hasChunk(pos.getX() >> 4,pos.getZ() >> 4)) return false;
		if (TABLE.equals(pos)) return level.getBlockState(pos).is(Blocks.CARTOGRAPHY_TABLE);
		return LAMP.equals(pos) && level.getBlockState(pos).is(Blocks.RED_MUSHROOM_BLOCK)
				&& level.getBlockState(pos.below()).is(Blocks.END_ROD)
				&& level.getBlockState(pos.below(2)).is(Blocks.END_ROD);
	}

	public static String guide(List<String> log) {
		if (!log.contains(TempleDoor.ECHO)) return TempleRite.guide(log);
		if (!log.contains(WICK)) return "The Dry Storm · Brush the red mushroom lamp in the bedroom at Ember Lodge, "
				+ LAMP.toShortString() + ".";
		if (!log.contains(COMPLETE)) return "The Dry Storm · An orange thumbprint marks a map under the shade. "
				+ "Go east to the inventor’s Wick House at -21, 75, -4527. Brush the cartography table at "
				+ TABLE.toShortString() + ".";
		return "The Dry Storm · The Orange shipwright’s log\nThunder under my desk. Clear sky. "
				+ "I pulled one black nail from the ferry and the Darkness left the keel. "
				+ "By the time I dropped the nail it had reached my wrist.";
	}

	/** HarbourOrders checks the main-hand brush, dimension, reach and original blocks on both sides. */
	static void brush(ServerPlayer player, BlockPos pos) {
		var data = PlayerPowers.get(player);
		var log = data.realmMemories();
		boolean table = TABLE.equals(pos);
		if (!log.contains(TempleDoor.ECHO) || log.contains(COMPLETE) || table != log.contains(WICK)) return;
		var level = player.level();
		if (MindSessionManager.blocksOrdinaryMagic(player.getUUID()) || MagicUseGate.timeLocked(player)
				|| AmethystDampening.update(player) || AmethystDampening.isDampenedAt(level,pos)
				|| !level.getWorldBorder().isWithinBounds(pos) || PowerProtection.isSafeZone(level,player.position())
				|| PowerProtection.isSafeZone(level,Vec3.atCenterOf(pos)) || !PowerProtection.mayRitual(player,level,pos)
				|| !data.discoverRealmMemory(table ? COMPLETE : WICK)) return;
		if (table) {
			var below = Vec3.atCenterOf(TABLE.below());
			player.connection.send(new ClientboundSoundPacket(
					BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.LIGHTNING_BOLT_THUNDER),
					SoundSource.BLOCKS,below.x,below.y,below.z,.52F,1.45F,player.getRandom().nextLong()));
		}
		player.sendSystemMessage(Component.literal(guide(data.realmMemories())).withColor(ColourKingdom.ORANGE.colour()));
		if (table) BellwakeCampaign.note(player,"Coppercross · " + HarbourOrders.next(log));
	}
}
