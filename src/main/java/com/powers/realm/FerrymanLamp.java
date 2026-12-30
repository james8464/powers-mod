package com.powers.realm;

import com.powers.magic.fx.MagicFxEvent;
import com.powers.network.MagicFxPackets;
import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.power.MagicUseGate;
import com.powers.protection.PowerProtection;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.testing.TestingOverrides;
import com.powers.util.LoadedChunks;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

/** Three short calls and one long one. Only the reader sees the answering lights in the stone. */
public final class FerrymanLamp {
	static final BlockPos LAMP=new BlockPos(21,66,-3026);
	public static final String MEMORY="bellwake_lamp_at_noon";
	public static final String DIAL="ferryman_sundial";
	private static final int GOLD=0xFFD875;
	private static final Map<ServerPlayer,Integer> ECHOES=new IdentityHashMap<>();
	private static final Map<ServerPlayer,Long> BEARINGS=new WeakHashMap<>();
	private static final String[] HEADINGS={"south","southwest","west","northwest","north","northeast","east","southeast"};
	private static final List<BlockPos> LIGHTS=List.of(
			new BlockPos(24,64,-3025),new BlockPos(25,64,-3024),new BlockPos(25,64,-3023));

	private FerrymanLamp() {}

	static MemorySite next(List<String> memories) {
		for (var site: RealmLayout.sites(RealmKind.LIGHT)) if (!memories.contains(site.id())) return site;
		return null;
	}

	public static String guide(List<String> log) {
		if (!log.contains(MEMORY)) return LightBenchRite.guide(log);
		var target=next(log);
		String stop=target==null?"You have all six. At 280, -2 turn north to the Sunbird above the palace gate.":
				"Your next Light memory lies at "+target.x()+", "+target.z()+".";
		return stop+" In the Concord, crouch and use a clock in the air. I’ll keep watch.";
	}

	static boolean use(Player player,BlockPos pos) {
		if (!LAMP.equals(pos) || !player.getMainHandItem().isEmpty() || player.isSpectator() || !player.isAlive()) return false;
		var level=player.level();
		if (RealmAtlas.of(level)!=RealmAtlas.BETWEEN || !player.isWithinBlockInteractionRange(pos,0)
				|| !level.hasChunk(pos.getX()>>4,pos.getZ()>>4) || !level.getBlockState(pos).is(Blocks.LANTERN)
				|| !level.getBlockState(pos.west()).is(Blocks.CHISELED_COPPER.waxed().exposed())) return false;
		if (!(player instanceof ServerPlayer p) || ECHOES.containsKey(p)) return true;
		if (!LightBenchRite.visible(p,pos) || !OrangeInquiry.allowed(p,pos)
				|| !PowerProtection.mayRitual(p,p.level(),p.blockPosition())) return true;
		var data=PlayerPowers.get(p);
		var log=data.realmMemories();
		if (!log.contains(LightBenchRite.COMPLETE) && !TestingOverrides.unrestricted(p.getUUID())) {
			p.sendSystemMessage(Component.literal(LightBenchRite.guide(log)).withColor(GOLD),true);
			return true;
		}
		if (data.discoverRealmMemory(MEMORY)) PowersPackets.syncTo(p);
		ECHOES.put(p,0);
		var target=next(log);
		var words=Component.literal("The lamp at noon · ").append(bearing(target,RealmLayout.ENTRY_X,RealmLayout.ENTRY_Z))
				.append(" from the Concord landing. Return to your body and use Light. In the Concord, crouch and use a clock in the air.");
		p.sendSystemMessage(words.withColor(GOLD));
		return true;
	}

	public static void tick(MinecraftServer server) {
		if (ECHOES.isEmpty()) return;
		for (var it=ECHOES.entrySet().iterator();it.hasNext();) {
			var entry=it.next();
			var p=entry.getKey();
			if (p.level().getServer()!=server) continue;
			int t=entry.getValue();
			if (p.hasDisconnected() || p.isRemoved() || RealmAtlas.of(p.level())!=RealmAtlas.BETWEEN) {
				it.remove();
				continue;
			}
			if (t>=43 || !p.isAlive() || p.isSpectator() || !p.position().closerThan(Vec3.atCenterOf(LAMP),10)
					|| !MagicUseGate.ongoingAllowed(p) || !LoadedChunks.contains(p.level(),LAMP)
					|| !p.level().getBlockState(LAMP).is(Blocks.LANTERN)) {
				for (var tile:LIGHTS) show(p,tile,false);
				it.remove();
				continue;
			}
			if (t<24 && t%8==0) pulse(p,LIGHTS.get(t/8),false);
			if (t<24 && t%8==4) show(p,LIGHTS.get(t/8),false);
			if (t==24) for (var tile:LIGHTS) pulse(p,tile,true);
			entry.setValue(t+1);
		}
	}

	private static void pulse(ServerPlayer p,BlockPos tile,boolean last) {
		if (!show(p,tile,true)) return;
		var foot=Vec3.atCenterOf(tile).add(0,.61,0);
		if (last) LightBenchRite.trail(p,foot,foot.add(0,1.5,0),GOLD,16);
		else LightBenchRite.trail(p,Vec3.atCenterOf(LAMP),foot,GOLD,6);
		if (!last || tile.equals(LIGHTS.getLast()))
			BeaconRescue.sound(p,foot,SoundEvents.AMETHYST_BLOCK_CHIME,last?.72F:1.32F);
	}

	private static boolean show(ServerPlayer player,BlockPos pos,boolean lit) {
		var level=player.level();
		if (!LoadedChunks.contains(level,pos)) return false;
		var state=level.getBlockState(pos);
		if (lit && (!state.is(Blocks.ANDESITE) || !OrangeInquiry.siteAllowed(player,pos))) return false;
		player.connection.send(new ClientboundBlockUpdatePacket(pos,lit ? Blocks.OCHRE_FROGLIGHT.defaultBlockState() : state));
		return true;
	}

	static void initialize() {
		UseItemCallback.EVENT.register((p,level,hand) -> {
			if (hand!=InteractionHand.MAIN_HAND || !p.isShiftKeyDown() || !p.getMainHandItem().is(Items.CLOCK)
					|| RealmAtlas.of(level)!=RealmAtlas.LIGHT || p.isSpectator()) return InteractionResult.PASS;
			if (p instanceof ServerPlayer reader) point(reader);
			return InteractionResult.SUCCESS;
		});
	}

	static boolean point(ServerPlayer p) {
		if (!p.isAlive() || p.isSpectator() || RealmAtlas.of(p.level())!=RealmAtlas.LIGHT
				|| !p.isShiftKeyDown() || !p.getMainHandItem().is(Items.CLOCK)) return false;
		long now=p.level().getGameTime();
		if (now<BEARINGS.getOrDefault(p,0L)) return false;
		var log=PlayerPowers.get(p).realmMemories();
		if (!log.contains(MEMORY) && !TestingOverrides.unrestricted(p.getUUID()) || !OrangeInquiry.allowed(p,p.blockPosition())) return false;
		BEARINGS.put(p,now+20);
		var target=next(log);
		double dx=(target==null?RealmLayout.PALACE_X:target.x())+.5-p.getX(), dz=(target==null?RealmLayout.PALACE_Z:target.z())+.5-p.getZ();
		var direction=new Vec3(dx,0,dz).normalize();
		var hand=p.position().add(0,.85,0);
		var tip=hand.add(direction.scale(Math.min(6,Math.hypot(dx,dz))));
		LightBenchRite.trail(p,hand,tip,GOLD,15);
		// Keep the route private. Ordinary clients still receive the chime, trail and compass reading.
		var cue=MagicFxEvent.interaction(Long.MIN_VALUE+now,DIAL,"block.amethyst_block.chime",
				p.getX()+dx,65,p.getZ()+dz,GOLD,0x994c21,0,1);
		MagicFxPackets.sendTo(p,new MagicFxPackets.MagicFxPayload(cue));
		BeaconRescue.sound(p,hand,SoundEvents.AMETHYST_BLOCK_CHIME,1.1F);
		p.sendSystemMessage(bearing(target,p.getX(),p.getZ()).withColor(GOLD),true);
		return true;
	}

	static MutableComponent bearing(MemorySite target,double x,double z) {
		int tx=target==null?RealmLayout.PALACE_X:target.x(),tz=target==null?RealmLayout.PALACE_Z:target.z();
		var name=target==null ? Component.literal("Palace approach") : Component.translatable("realm.powers.landmark."
				+target.landmarkType().name().toLowerCase(Locale.ROOT));
		double dx=tx+.5-x,dz=tz+.5-z;
		long distance=Math.round(Math.hypot(dx,dz));
		if (distance==0) return name.append(" · here");
		String heading=HEADINGS[Math.floorMod(Math.round(Math.atan2(-dx,dz)*4/Math.PI),8)];
		return name.append(" · "+distance+" blocks "+heading+" ("+tx+", "+tz+")");
	}

	public static void clear(MinecraftServer server) {
		ECHOES.keySet().removeIf(p->p.level().getServer()==server);
		BEARINGS.keySet().removeIf(p->p.level().getServer()==server);
	}
}
