package com.powers.power.crystals;

import com.powers.StillMirrorBlock;
import com.powers.power.AmethystDampening;
import com.powers.power.crystals.KingdomPassage.Gate;
import com.powers.power.crystals.WaystepRules.Stop;
import com.powers.realm.ColourKingdom;
import com.powers.realm.worldgen.StillSea;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Blocks;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** A walk-in pool is an exit. Only a descent through the high cloud opens the road. */
final class IndigoPassage {
	static final Stop SEA = new Stop("Still Sea", 8, 928, 180);
	static final Stop FOOT = new Stop("Indigo Tower", -1247, -3373, 90, 80);
	static final Stop GALLERY = new Stop("Indigo Tower Gallery", -1262, -3366, 180, 240);
	static final Gate POOL = new Gate(-1262, -3373, ColourKingdom.INDIGO.colour(), SEA, 80);
	static final Gate BEAM = new Gate(StillSea.RETURN_STONE.getX(), StillSea.RETURN_STONE.getZ(),
			ColourKingdom.INDIGO.colour(), FOOT, StillSea.RETURN_STONE.getY());
	static final Gate GOLD = new Gate(StillSea.LESSON_STONE.getX(), StillSea.LESSON_STONE.getZ(),
			0xFFD06B, GALLERY, StillSea.LESSON_STONE.getY());
	private static final Set<UUID> DESCENDING = new HashSet<>();
	private static final int CLOUD = 221;

	private IndigoPassage() {}

	static void forget(UUID id) { DESCENDING.remove(id); }
	static void clear() { DESCENDING.clear(); }

	static boolean shaft(double x, double y, double z) {
		return y >= POOL.floorY()+1 && y < 241 && Math.abs(x-POOL.x()-.5) < 4.5
				&& Math.abs(z-POOL.z()-.5) < 4.5;
	}

	/** The cloud is local to summit visitors. A descent needs no ticket until splashdown. */
	static boolean descending(ServerPlayer player, int tick) {
		double x = player.getX(), y = player.getY(), z = player.getZ();
		UUID id = player.getUUID();
		if (y >= CLOUD-8 && y < 255 && tick % 5 == 0 && Math.abs(x-POOL.x()) < 13
				&& Math.abs(z-POOL.z()) < 13 && POOL.present(player.level())) {
			player.connection.send(new ClientboundLevelParticlesPacket(ParticleTypes.PORTAL,true,false,
					POOL.x()+.5,CLOUD,POOL.z()+.5,1.1F,1.45F,1.1F,.6F,94));
			player.connection.send(new ClientboundLevelParticlesPacket(ParticleTypes.PORTAL,true,false,
					POOL.x()+.5,CLOUD+12,POOL.z()+.5,1.18F,1.6F,1.18F,.45F,23));
		}
		if (!shaft(x,y,z) || !KingdomPassage.onFoot(player)) {
			if (!DESCENDING.isEmpty()) forget(id);
		} else if (y >= CLOUD) {
			DESCENDING.add(id);
		} else if (y < POOL.floorY()+2) {
			return DESCENDING.remove(id);
		}
		return false;
	}

	static boolean wet(ServerPlayer player) {
		BlockPos feet = player.blockPosition();
		return player.level().hasChunk(feet.getX() >> 4,feet.getZ() >> 4)
				&& player.level().getBlockState(feet).is(Blocks.WATER);
	}

	// The beam and landing straddle a chunk boundary. Never send a jumper to an old
	// or damaged sea without its way back, and never force a neighbouring chunk.
	static boolean seaReady(ServerLevel level) {
		return BEAM.present(level) && level.getBlockState(StillSea.RETURN_STONE.above()).isAir()
				&& level.getBlockState(StillSea.RETURN_STONE.above(2)).isAir()
				&& level.hasChunk(SEA.x() >> 4, SEA.z() >> 4)
				&& level.getBlockState(new BlockPos(SEA.x(), SEA.floorY(), SEA.z())).is(StillMirrorBlock.surface().getBlock());
	}

	static void failed(ServerPlayer player, Stop stop, String cause) {
		if (AmethystDampening.isDampened(player)) cause = "Amethyst silences the crossing.";
		String exit = stop.equals(SEA) ? " Leave the pool to the south." : " Step away from the beam to retry.";
		player.sendSystemMessage(Component.literal(cause + exit).withColor(0xC3B6F3),true);
	}

	static void sparks(ServerPlayer player, boolean arriving) {
		player.connection.send(new ClientboundLevelParticlesPacket(ParticleTypes.ELECTRIC_SPARK,true,false,
				player.getX(),player.getY()+.65,player.getZ(),.45F,.45F,.45F,.035F,18));
		player.connection.send(new ClientboundSoundPacket(
				BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.AMETHYST_BLOCK_CHIME),
				SoundSource.BLOCKS,player.getX(),player.getY(),player.getZ(),.65F,arriving ? 1.4F : .72F,
				player.getRandom().nextLong()));
	}
}
