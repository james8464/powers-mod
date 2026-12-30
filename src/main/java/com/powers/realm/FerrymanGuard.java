package com.powers.realm;

import com.powers.PowersItems;
import com.powers.PowersSounds;
import com.powers.fx.CastPalette;
import com.powers.fx.PowerFx;
import com.powers.mind.BodyProxyManager;
import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.power.ActivationCooldowns;
import com.powers.power.AmethystDampening;
import com.powers.power.MagicUseGate;
import com.powers.power.crystals.CrystalPowerRegistry;
import com.powers.power.state.MagicShieldManager;
import com.powers.protection.PowerProtection;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import com.powers.protection.ProtectionQuery;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.testing.TestingOverrides;
import com.powers.time.TemporalClocks;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.TrailParticleOption;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import static com.powers.realm.FerrymanLamp.LAMP;

/** One call under the Ferryman lends a few seconds of ordinary light wards
 * to the caller and allies on the Hub's raised platform. */
public final class FerrymanGuard {
	static final BlockPos HAND=new BlockPos(17,85,-3031);
	static final BlockPos LANDING=new BlockPos(ColourKingdom.HUB_X,ColourKingdom.HUB_FLOOR_Y,ColourKingdom.HUB_Z);
	private static final List<BlockPos> EYES=List.of(new BlockPos(22,88,-3028),new BlockPos(24,88,-3028));
	private static final int REST=600, LIFETIME=160;
	private static final Map<MinecraftServer,Long> READY=new WeakHashMap<>();

	private FerrymanGuard() {}

	/** Give the missing prerequisite before the emergency gesture. */
	public static String guide(List<String> log) {
		if (!log.contains(FerrymanLamp.MEMORY)) return FerrymanLamp.guide(log);
		return "Crouch with the Light Crystal at the lamp under the Ferryman, 21, 66, -3026. Allies stand on the Hub platform. "
				+"Friends without a team crouch too. The ward covers your bodies for eight seconds. Use the crystal in the air to return.";
	}

	static boolean use(Player player,BlockPos pos) {
		if (!LAMP.equals(pos) || !player.isShiftKeyDown() || !player.getMainHandItem().is(PowersItems.LIGHT_CRYSTAL)
				|| RealmAtlas.of(player.level())!=RealmAtlas.BETWEEN) return false;
		// Claim the gesture on both sides. A denied ritual must not start a crystal journey.
		if (player instanceof ServerPlayer p) wake(p);
		return true;
	}

	private static void wake(ServerPlayer p) {
		var level=p.level();
		var server=level.getServer();
		if (!p.isWithinBlockInteractionRange(LAMP,0) || !present(p) || !TemporalClocks.worldAdvances(server)
				|| !LoadedChunks.contains(level,LAMP) || !level.getBlockState(LAMP).is(Blocks.LANTERN)
				|| !level.getBlockState(LAMP.west()).is(Blocks.CHISELED_COPPER.waxed().exposed())
				|| !RealmTether.visible(p,LAMP)) return;
		var data=PlayerPowers.get(p);
		boolean testing=TestingOverrides.unrestricted(p.getUUID());
		if (!testing && !data.realmMemories().contains(FerrymanLamp.MEMORY)) {
			tell(p,guide(data.realmMemories()));
			return;
		}
		long now=level.getGameTime(), tick=server.getTickCount();
		var light=CrystalPowerRegistry.get(PowersItems.LIGHT_CRYSTAL);
		if (light==null) return;
		if (!TestingOverrides.cooldownsDisabled(p.getUUID()) && (now<READY.getOrDefault(server,0L)
				|| p.getCooldowns().isOnCooldown(p.getMainHandItem()) || !ActivationCooldowns.isReady(p,light))) {
			tell(p,"Let the lamp and the crystal rest.");
			return;
		}
		if (!OrangeInquiry.allowed(p,LAMP) || !permitted(p,level,p) || !bodyAllowed(p,p)
				|| !LoadedChunks.contains(level,HAND) || !level.getBlockState(HAND).is(Blocks.SEA_LANTERN)
				|| !LoadedChunks.contains(level,LANDING) || !level.getBlockState(LANDING).is(Blocks.LODESTONE)
				|| !OrangeInquiry.siteAllowed(p,HAND) || !OrangeInquiry.siteAllowed(p,LANDING)) return;
		var shields=MagicShieldManager.global();
		var group=new ArrayList<ServerPlayer>(8);
		if (!shields.active(p.getUUID(),tick)) group.add(p);
		int limit=group.size()+7;
		for (var guest:level.players()) {
			if (guest==p || !platform(guest.blockPosition()) || !KingdomAnswers.acceptsRescue(p,guest)
					|| shields.active(guest.getUUID(),tick) || !present(guest) || !permitted(p,level,guest)
					|| !bodyAllowed(p,guest)) continue;
			group.add(guest);
			if (group.size()==limit) break;
		}
		if (group.isEmpty()) {
			tell(p,"No one here needs a ward. Friends without a team can crouch on the Hub platform.");
			return;
		}
		// All recipients have a free slot on this server tick. Never repair,
		// replace or extend an existing ward, even one cast by the same player.
		if (!data.spendEnergy(p,light)) return;
		ActivationCooldowns.start(p,light,REST);
		if (!TestingOverrides.cooldownsDisabled(p.getUUID())) READY.put(server,now+REST);
		for (var target:group) {
			shields.raise(target.getUUID(),p.getUUID(),10F,tick+LIFETIME,false,false);
			PowerFx.ward(level,target.position().add(0,1,0),CastPalette.LIGHT,0,target.getId());
			if (target!=p) tell(target,"The Ferryman shelters your body for eight seconds.");
		}
		PowersPackets.syncTo(p);
		answer(p);
		tell(p,"The Ferryman raises his lamp. Eight seconds of cover.");
	}

	private static boolean platform(BlockPos feet) {
		return Math.abs(feet.getX()-LANDING.getX())<=7 && Math.abs(feet.getZ()-LANDING.getZ())<=7
				&& feet.getY()>=65 && feet.getY()<=68;
	}

	private static boolean present(ServerPlayer p) {
		return p.isAlive() && !p.isRemoved() && !p.hasDisconnected() && !p.isSpectator()
				&& p.onGround() && !p.isPassenger() && !p.isVehicle() && !p.isSleeping()
				&& !p.getAbilities().flying && !MagicUseGate.timeLocked(p) && RealmTether.capture(p).matches(p);
	}

	// The normal forcefield also intercepts blows to a travelling mind's
	// vulnerable body. Check that location without loading a remote chunk.
	private static boolean bodyAllowed(ServerPlayer caster,ServerPlayer guest) {
		var id=BodyProxyManager.bodyIdForOwner(guest.getUUID());
		if (id==null) return true;
		for (var level:caster.level().getServer().getAllLevels()) {
			if (level.getEntity(id) instanceof LivingEntity body)
				return body.isAlive() && BodyProxyManager.isProxy(body) && permitted(caster,level,body);
		}
		return false;
	}

	private static boolean permitted(ServerPlayer caster,ServerLevel level,LivingEntity target) {
		var pos=target.blockPosition();
		return LoadedChunks.contains(level,pos) && level.getWorldBorder().isWithinBounds(pos)
				&& !PowerProtection.isSafeZone(level,target.position()) && !AmethystDampening.blocksPowerImpact(target)
				&& !AmethystDampening.isDampenedAt(level,pos) && PowerProtection.mayRitual(caster,level,pos)
				&& PowerProtectionAdapters.allows(new ProtectionQuery(ProtectionAction.RITUAL,level,pos,
						caster.getUUID(),target.getUUID()));
	}

	private static void answer(ServerPlayer p) {
		var level=p.level();
		var lamp=Vec3.atCenterOf(LAMP);
		LightBenchRite.trail(p,lamp,lamp.add(.45,.8,0),CastPalette.LIGHT,8);
		PowerFx.sound(level,lamp,SoundEvents.BELL_RESONATE,.6F,.87F);
		var hand=Vec3.atCenterOf(HAND).add(0,0,-.6);
		for (var eye:EYES) {
			if (level.getBlockState(eye).is(Blocks.STAINED_GLASS.orange()) && OrangeInquiry.siteAllowed(p,eye))
				PowerFx.burst(level,Vec3.atCenterOf(eye).add(0,0,-.6),
						new TrailParticleOption(hand,CastPalette.LIGHT,12),3,.09,0);
		}
		var roof=Vec3.atCenterOf(LANDING).add(0,10,0);
		PowerFx.burst(level,hand,new TrailParticleOption(roof,CastPalette.LIGHT,24),9,.18,0);
		PowerFx.sound(level,Vec3.atCenterOf(LANDING),PowersSounds.WARD_RAISE,.72F,1.14F);
	}

	private static void tell(ServerPlayer p,String text) {
		p.sendSystemMessage(Component.literal(text).withColor(CastPalette.LIGHT),true);
	}

	/** Forget the shared lamp timer when its server shuts down. */
	public static void clear(MinecraftServer server) {
		READY.remove(server);
	}
}
