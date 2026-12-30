package com.powers.realm;

import com.powers.player.PlayerPowers;
import com.powers.protection.PowerProtection;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.WeakHashMap;

import static com.powers.realm.worldgen.BeaconShelter.EYE;

/** Two voices by the spring. Only visitors who brought both home can hear them. */
final class BeaconSalmon {
	static final String MEMORY="bellwake_lucky_salmon";
	private static final Map<ServerPlayer,Long> NEXT=new WeakHashMap<>();

	private BeaconSalmon() {}

	static boolean use(Player player,BlockPos pos) {
		if (!EYE.equals(pos) || !player.getMainHandItem().isEmpty() || !player.isAlive() || player.isSpectator()) return false;
		var level=player.level();
		if (RealmAtlas.of(level)!=RealmAtlas.BETWEEN || !player.isWithinBlockInteractionRange(pos,0)
				|| !level.hasChunk(pos.getX()>>4,pos.getZ()>>4)
				|| !level.getBlockState(pos).is(Blocks.CHISELED_COPPER.waxed().unaffected())
				|| !level.getBlockState(pos.below()).is(Blocks.CALCITE)) return false;
		if (!(player instanceof ServerPlayer p)) return true;
		long now=level.getGameTime();
		if (now<NEXT.getOrDefault(p,0L)) return true;
		var data=PlayerPowers.get(p);
		if (!data.realmMemories().contains(BeaconRescue.COMPLETE)) return true;
		var from=p.getEyePosition();
		var to=Vec3.atCenterOf(pos);
		if (!LoadedChunks.insideWorld(p.level(),new AABB(from,to).inflate(.01))
				|| !level.clip(new ClipContext(from,to,ClipContext.Block.OUTLINE,ClipContext.Fluid.NONE,p)).getBlockPos().equals(pos)
				|| !OrangeInquiry.allowed(p,pos) || !PowerProtection.mayRitual(p,p.level(),p.blockPosition())) return true;

		NEXT.put(p,now+100);
		data.discoverRealmMemory(MEMORY);
		p.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.SALMON_FLOP),
				SoundSource.AMBIENT,pos.getX()+.5,pos.getY()-2,pos.getZ()+1.5,.34F,1.08F,p.getRandom().nextLong()));
		p.sendSystemMessage(Component.literal("“I kept that salmon in my pocket for luck. It slapped my knee the whole way out.”")
				.withColor(0xFFBC86).append(Component.literal("\n“Reckon it saved our lives. Only one of us who knew which way to swim.”")
						.withColor(0xFFE8C2)));
		return true;
	}
}
