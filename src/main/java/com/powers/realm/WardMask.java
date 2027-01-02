package com.powers.realm;

import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.testing.TestingOverrides;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import java.util.Map;
import java.util.WeakHashMap;

/** One clock per visitor. The life mask never changes invisibility or team membership. */
final class WardMask {
	static final BlockPos COIL=new BlockPos(2315,15,2072), HEART=new BlockPos(2362,-15,2068);
	static final String MEMORY="scarlet_quiet_ward";
	private static final String REUSE="powers:quiet_ward";
	private static final Map<ServerPlayer,Long> CHARGES=new WeakHashMap<>();

	private WardMask() {}

	static boolean touch(Player who,BlockPos pos) {
		boolean coil=COIL.equals(pos);
		if (!coil && !HEART.equals(pos)) return false;
		if (!who.getMainHandItem().isEmpty() || !who.getOffhandItem().is(Items.REDSTONE)
				|| !who.isAlive() || who.isSpectator() || RealmAtlas.of(who.level())!=RealmAtlas.BETWEEN
				|| !who.isWithinBlockInteractionRange(pos,0) || !who.level().getBlockState(pos).is(Blocks.LODESTONE)) return false;
		if (!(who instanceof ServerPlayer p) || !TideKeeper.ready(p,pos) || !RealmTether.capture(p).matches(p)) return true;
		var data=PlayerPowers.get(p);
		long now=p.level().getGameTime();
		boolean test=TestingOverrides.unrestricted(p.getUUID());
		if (!test && !data.realmMemories().contains(ClockRescue.MEMORY)) {
			hint(p,"The pump needs the repaired drive from West Mill.");
		} else if (coil) {
			CHARGES.put(p,now+600);
			BeaconRescue.sound(p,p.position(),SoundEvents.WARDEN_HEARTBEAT,1.4F);
			hint(p,"Thirty seconds before it hears your pulse. Take the east stairs. Touch the stone before the glass heart.");
		} else {
			Long end=CHARGES.remove(p);
			if (!test && !data.realmMemories().contains(MEMORY) && (end==null || now>=end)) {
				hint(p,"The heart hears you. Mask your pulse at the coil above with dust offhand.");
				return true;
			}
			if (data.discoverRealmMemory(MEMORY)) {
				PowersPackets.syncTo(p);
				hint(p,"The glass slows the curse. It cannot kill its source. Dust offhand will now foil one falling shadow per pursuit.");
			}
			if (!p.hasEffect(MobEffects.WITHER) && !p.hasEffect(MobEffects.POISON)) {
				hint(p,"Your blood is clean. Return here with dust for poison or decay.");
			} else if (!TestingOverrides.cooldownsDisabled(p.getUUID()) && data.cooldownReadyAt(REUSE)>now) {
				hint(p,"The pump is cooling. "+((data.cooldownReadyAt(REUSE)-now+19)/20)+"s left.");
			} else {
				p.removeEffect(MobEffects.WITHER);
				p.removeEffect(MobEffects.POISON);
				if (!TestingOverrides.cooldownsDisabled(p.getUUID())) data.setCooldown(REUSE,now+1200);
				BeaconRescue.sound(p,p.position(),SoundEvents.BELL_RESONATE,.85F);
				hint(p,"The heart drew out the poison and decay. The pump needs one minute.");
			}
		}
		return true;
	}

	private static void hint(ServerPlayer p,String line) {
		p.sendSystemMessage(Component.literal("Quiet Ward · "+line).withColor(0xffbc97));
	}
}
