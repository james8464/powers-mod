package com.powers.realm;

import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.power.state.MagicShieldManager;
import com.powers.protection.PowerProtection;
import com.powers.realm.worldgen.RealmAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.TrailParticleOption;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** An escort kept in the traveller's memory. Neither departure nor arrival changes the town's defences. */
public final class KeepersEscape {
	static final BlockPos KEEPER=new BlockPos(936,100,-3549);
	static final BlockPos SALLY=new BlockPos(961,98,-3550);
	static final BlockPos REFUGE=new BlockPos(934,93,-3568);
	static final String PLEA="bellwake_keeper_plea", POPPY="bellwake_keeper_poppy", STEADY="bellwake_keeper_sally";
	public static final String COMPLETE="bellwake_keeper_refuge";

	private KeepersEscape() {}

	public static boolean started(List<String> log) {
		return log.contains(PLEA);
	}

	public static String guide(List<String> log) {
		if (!log.contains(LarkspurSiege.COMPLETE)) return "Win the siege at Larkspur’s two cannons on the south wall first.";
		if (!started(log)) return "Light all three cells. Use the bridge keeper’s bell at "+KEEPER.toShortString()+" with an empty main hand.";
		if (!log.contains(POPPY)) return "Keep the three cells lit and offer one poppy to the bell at "+KEEPER.toShortString()+".";
		if (!log.contains(STEADY)) return "Head east to the rear gate. Crouch and use the gold floor tile at "+SALLY.toShortString()
				+" with an empty main hand to steady the charge.";
		if (!log.contains(COMPLETE)) return "Go northwest to the refuge. Use the bell at "+REFUGE.toShortString()+" with an empty main hand.";
		return "The keeper is safe. The survivor remembered why his brother let go of the rope.";
	}

	/** HarbourOrders filters the hand. Claim identical gestures on both sides to keep each bell private. */
	public static boolean use(Player player,BlockPos pos) {
		boolean start=KEEPER.equals(pos), gate=SALLY.equals(pos);
		if (!start && !gate && !REFUGE.equals(pos)) return false;
		var level=player.level();
		var held=player.getMainHandItem();
		if ((!held.isEmpty() && !(start && held.is(Items.POPPY))) || !player.isAlive() || player.isSpectator()
				|| RealmAtlas.of(level)!=RealmAtlas.BETWEEN || !player.isWithinBlockInteractionRange(pos,0)
				|| !level.hasChunk(pos.getX()>>4,pos.getZ()>>4)) return false;
		if (!level.getBlockState(gate ? pos : pos.below()).is(Blocks.GOLD_BLOCK)
				|| !gate && !level.getBlockState(pos).is(Blocks.BELL)) return false;
		if (!(player instanceof ServerPlayer p) || !OrangeInquiry.allowed(p,pos)
				|| !PowerProtection.mayRitual(p,p.level(),p.blockPosition())) return true;
		var data=PlayerPowers.get(p);
		var log=data.realmMemories();
		if (!log.contains(LarkspurSiege.COMPLETE) || log.contains(COMPLETE)) return tell(p,guide(log));

		String story;
		BlockPos next;
		if (start && !log.contains(POPPY)) {
			if (!LarkspurGuardhouse.powered(level)) return tell(p,"The shield is cold. Switch on the three cells along the south wall.");
			if (!started(log)) {
				if (!held.isEmpty()) return tell(p,guide(log));
				if (!data.discoverRealmMemory(PLEA)) return true;
				story="I saw my brother drop the rope. He wore a poppy on his coat. Bring me one and I’ll leave this post.";
				next=KEEPER;
			} else {
				if (held.isEmpty() || !data.discoverRealmMemory(POPPY)) return tell(p,guide(log));
				held.shrink(1);
				story="I can carry one spark of the shield. It’s already biting my fingers.";
				next=SALLY.above();
			}
		} else if (gate && log.contains(POPPY) && !log.contains(STEADY)) {
			if (!p.isShiftKeyDown() || !data.discoverRealmMemory(STEADY)) return tell(p,guide(log));
			story="There. The sparks have stopped. Hear that bell beyond the wall? Someone made it through.";
			next=REFUGE;
		} else if (REFUGE.equals(pos) && log.contains(STEADY) && data.discoverRealmMemory(COMPLETE)) {
			signal(p,pos,pos);
			return tell(p,"The woman by the fire remembers what I couldn’t. He dropped the rope to catch her. They both made it across. "+reward(p));
		} else return tell(p,guide(log));

		signal(p,pos,next);
		return tell(p,story+" "+guide(data.realmMemories()));
	}

	// An echo on the escort's shoulder. Never create a mob or send a tracking
	// packet to bystanders. A stopped or dampened player keeps their place.
	static void trace(net.minecraft.server.level.ServerLevel level) {
		if (!com.powers.time.TemporalClocks.worldAdvances(level.getServer())) return;
		for (var p:level.players()) {
			if (p.isSpectator() || !p.isAlive() || KEEPER.distToCenterSqr(p.position())>48*48) continue;
			var log=PlayerPowers.get(p).realmMemories();
			if (!log.contains(POPPY) || log.contains(COMPLETE) || com.powers.power.AmethystDampening.blocksPowerImpact(p)
					|| com.powers.mind.MindSessionManager.blocksOrdinaryMagic(p.getUUID())) continue;
			boolean steady=log.contains(STEADY);
			var goal=steady?REFUGE:SALLY.above();
			var from=p.position().add(0,.72,0);
			var to=from.add(Vec3.atCenterOf(goal).subtract(from).normalize().scale(1.7)).add(0,.29,0);
			p.connection.send(new ClientboundLevelParticlesPacket(new TrailParticleOption(to,steady?0xFFE9A2:0xFFAC29,18),
					false,false,from.x,from.y,from.z,.22F,.14F,.22F,0,steady?1:3));
		}
	}

	private static String reward(ServerPlayer p) {
		var shields=MagicShieldManager.global();
		long now=p.level().getServer().getTickCount();
		var ward=shields.snapshot(p.getUUID(),now).orElse(null);
		float mended=ward==null ? 0 : shields.mend(p.getUUID(),now,ward.dark(),20);
		var data=PlayerPowers.get(p);
		int before=data.energy();
		if (mended==0) data.regenerateEnergy(20);
		PowersPackets.syncTo(p);
		if (mended>0) return "The last spark mends your forcefield.";
		return data.energy()>before ? "The last spark restores "+(data.energy()-before)+" energy." : "The last spark lights the refuge.";
	}

	private static void signal(ServerPlayer p,BlockPos pos,BlockPos next) {
		var at=Vec3.atCenterOf(pos);
		var target=at.add(Vec3.atCenterOf(next).subtract(at).normalize().scale(3)).add(0,1,0);
		p.connection.send(new ClientboundLevelParticlesPacket(new TrailParticleOption(target,0xFFD26A,24),
				true,false,at.x,at.y+.56,at.z,.18F,.1F,.18F,0,8));
		p.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.BELL_BLOCK),
				SoundSource.BLOCKS,at.x,at.y,at.z,.58F,pos.equals(SALLY)?.72F:1.16F,p.getRandom().nextLong()));
	}

	private static boolean tell(ServerPlayer p,String line) {
		p.sendSystemMessage(Component.literal("Bridge keeper · "+line).withColor(0xFFDA83));
		return true;
	}
}
