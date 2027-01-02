package com.powers.realm;

import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.realm.worldgen.WoodWatch;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeverBlock;

import java.util.Comparator;
import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/** A pulse can outlive its source chunk. Only the four most recent transmissions are retained. */
final class WatchSignal {
	static final BlockPos DESK=new BlockPos(2346,89,2093);
	static final String CALL="scarlet_steward";
	static final String MEMORY="scarlet_four_watches";
	private static final WoodWatch[] POSTS=WoodWatch.values();
	private static final DustParticleOptions SPARK=new DustParticleOptions(0xf6301c,1.1F);
	private record Pulse(UUID owner,long until) {}
	private static final Map<ServerLevel,EnumMap<WoodWatch,Pulse>> signals=new WeakHashMap<>();

	private WatchSignal() {}

	static void protect(Map<BlockPos,Block> blocks) {
		blocks.put(DESK,Blocks.LECTERN);
		for (var post:POSTS) {
			blocks.put(post.lever,Blocks.LEVER);
			blocks.put(post.lever.below(),Blocks.REDSTONE_LAMP);
			blocks.put(post.lever.below(2),Blocks.CHISELED_COPPER.waxed().exposed());
		}
	}

	static boolean touch(Player who,BlockPos pos) {
		if (DESK.equals(pos) && who.getMainHandItem().is(Items.PAPER) && !who.isSpectator() && who.isAlive()
				&& RealmAtlas.of(who.level())==RealmAtlas.BETWEEN && who.isWithinBlockInteractionRange(pos,0)
				&& who.level().getBlockState(pos).is(Blocks.LECTERN)) {
			if (who instanceof ServerPlayer p && TideKeeper.ready(p,pos) && RealmTether.capture(p).matches(p)) {
				var data=PlayerPowers.get(p);
				if (!data.realmMemories().contains(TowerPursuit.MEMORY) && !com.powers.testing.TestingOverrides.unrestricted(p.getUUID()))
					say(p,"The register is closed. Finish the pursuit at the lodge map table first.");
				else {
					if (data.discoverRealmMemory(CALL)) PowersPackets.syncTo(p);
					say(p,"The steward left the chair empty to answer the sick. Crouch and use a compass with a redstone torch offhand to hear the weakest call first.");
				}
			}
			return true;
		}
		if (!who.getMainHandItem().isEmpty() || who.isSpectator() || !who.isAlive()) return false;
		for (var post:POSTS) {
			if (!post.lever.equals(pos)) continue;
			if (RealmAtlas.of(who.level())!=RealmAtlas.BETWEEN || !who.isWithinBlockInteractionRange(pos,0)
					|| !who.level().getBlockState(pos).is(Blocks.LEVER)) return false;
			if (who instanceof ServerPlayer p && TideKeeper.ready(p,pos) && RealmTether.capture(p).matches(p)) send(p,post);
			return true;
		}
		return false;
	}

	private static void send(ServerPlayer p,WoodWatch post) {
		var level=p.level();
		var pos=post.lever;
		if (!level.getBlockState(pos.below()).is(Blocks.REDSTONE_LAMP)
				|| !level.getBlockState(pos.below(2)).is(Blocks.CHISELED_COPPER.waxed().exposed())) return;
		var state=level.getBlockState(pos);
		if (!(state.getBlock() instanceof LeverBlock lever)) return;
		lever.pull(state,level,pos,p);
		var live=signals.computeIfAbsent(level,k->new EnumMap<>(WoodWatch.class));
		long now=level.getGameTime();
		live.values().removeIf(pulse->pulse.until()<now);
		boolean held=p.getOffhandItem().is(Items.REDSTONE);
		live.put(post,new Pulse(p.getUUID(),now+(held?12000:60)));
		level.sendParticles(SPARK,pos.getX()+.5,pos.getY()+1,pos.getZ()+.5,42,.85,1.1,.85,.04);
		BeaconRescue.sound(p,p.position(),SoundEvents.BELL_RESONATE,.65F+.18F*live.size());
		if (live.size()<POSTS.length) {
			say(p,live.size()+" of four watches. "+(held?"Dust holds this signal for ten minutes.":"Three seconds. Carry redstone dust offhand to hold a signal."));
			return;
		}
		var owners=live.values().stream().map(Pulse::owner).distinct().toList();
		live.clear();
		for (var id:owners) {
			var reader=id.equals(p.getUUID())?p:level.getServer().getPlayerList().getPlayer(id);
			if (reader==null || reader.level()!=level || !reader.isAlive() || reader.isSpectator()) continue;
			if (PlayerPowers.get(reader).discoverRealmMemory(MEMORY)) PowersPackets.syncTo(reader);
			BeaconRescue.sound(reader,reader.position(),SoundEvents.BELL_RESONATE,1.7F);
			say(reader,"Four voices on one moving point. Crouch and use a compass with redstone dust offhand to hear a call for help.");
		}
	}

	static void initialize() {
		UseEntityCallback.EVENT.register((who,level,hand,target,hit)->{
			if (!(target instanceof Player) || hand!=InteractionHand.MAIN_HAND || !who.isShiftKeyDown()
					|| who.isSpectator() || !who.getMainHandItem().is(Items.COMPASS)
					|| !who.getOffhandItem().is(Items.REDSTONE_TORCH)) return InteractionResult.PASS;
			if (who instanceof ServerPlayer p && target instanceof ServerPlayer patient) read(p,patient);
			return InteractionResult.SUCCESS;
		});
		UseItemCallback.EVENT.register((who,level,hand)->{
			if (hand!=InteractionHand.MAIN_HAND || who.isSpectator() || !who.isShiftKeyDown()
					|| !who.getMainHandItem().is(Items.COMPASS) || !(who.getOffhandItem().is(Items.REDSTONE) || who.getOffhandItem().is(Items.REDSTONE_TORCH)))
				return InteractionResult.PASS;
			if (who instanceof ServerPlayer p) read(p,null);
			return InteractionResult.SUCCESS;
		});
	}

	static ServerPlayer answer(ServerPlayer p) {
		return caller(p,false);
	}

	static ServerPlayer caller(ServerPlayer p,boolean relay) {
		Comparator<ServerPlayer> order=Comparator.comparingDouble((ServerPlayer q)->p.distanceToSqr(q)).thenComparing(ServerPlayer::getUUID);
		if (relay || p.getOffhandItem().is(Items.REDSTONE_TORCH))
			order=Comparator.comparingDouble((ServerPlayer q)->q.getHealth()/q.getMaxHealth()).thenComparing(order);
		return p.level().players().stream()
				.filter(q->q!=p && q.isAlive() && !q.isSpectator() && !q.isInvisibleTo(p)
						&& p.distanceToSqr(q)<=192*192 && KingdomAnswers.acceptsRescue(p,q)
						&& (!relay && q.getHealth()<q.getMaxHealth() || q.isShiftKeyDown() && q.getOffhandItem().is(Items.REDSTONE))
						&& (p.isAlliedTo(q) || q.getOffhandItem().is(Items.REDSTONE))
						&& OrangeInquiry.siteAllowed(p,q.blockPosition()))
				.min(order)
				.orElse(null);
	}

	private static void read(ServerPlayer p,ServerPlayer patient) {
		var data=PlayerPowers.get(p);
		boolean triage=p.getOffhandItem().is(Items.REDSTONE_TORCH);
		if (triage && !data.realmMemories().contains(CALL) && !com.powers.testing.TestingOverrides.unrestricted(p.getUUID())) {
			say(p,"Use paper at the empty chair’s lectern, 2346, 89, 2093, after the pursuit.");
			return;
		}
		if (!triage && !data.realmMemories().contains(MEMORY) && !com.powers.testing.TestingOverrides.unrestricted(p.getUUID())) {
			say(p,"Climb the four watches in Scarlet Wood. Pull each lever empty-handed with dust in your other hand.");
			return;
		}
		String key="powers:scarlet_watch";
		long now=p.level().getGameTime();
		boolean timed=!com.powers.testing.TestingOverrides.cooldownsDisabled(p.getUUID());
		if (timed && data.cooldownReadyAt(key)>now || !p.isAlive() || !OrangeInquiry.allowed(p,p.blockPosition())
				|| !com.powers.power.MagicUseGate.ongoingAllowed(p) || !com.powers.power.MagicUseGate.passes(p,false,key)) return;
		if (patient!=null) {
			if (p.level()!=patient.level() || !patient.isAlive() || patient.isSpectator() || patient.isInvisibleTo(p)
					|| p.distanceToSqr(patient)>9 || !p.hasLineOfSight(patient)
					|| !patient.isShiftKeyDown() || !patient.getOffhandItem().is(Items.REDSTONE)
					|| !KingdomAnswers.acceptsRescue(p,patient) || !OrangeInquiry.siteAllowed(p,patient.blockPosition())) {
				say(p,"Move within three blocks. Your patient must crouch with dust offhand.");
				return;
			}
			if (HeartArmour.drawDecay(p,patient) && timed) data.setCooldown(key,now+60);
			return;
		}
		if (timed) data.setCooldown(key,now+60);
		var q=answer(p);
		if (q==null) {
			say(p,"No answer within 192 blocks. To call for help, crouch with redstone dust offhand.");
			return;
		}
		var d=q.position().subtract(p.position());
		int sector=Math.floorMod((int)Math.round(Math.atan2(d.x,-d.z)*4/Math.PI),8);
		String bearing=d.horizontalDistance()<3?"nearby":DIRECTIONS[sector];
		if (triage || data.realmMemories().contains(ScarletRestart.ECHO)) {
			String pulse=q.getHealth()<=q.getMaxHealth()*.25F?"failing":q.getHealth()<q.getMaxHealth()?"wounded":"steady";
			bearing+=" · pulse "+pulse;
		}
		say(p,q.getName().getString()+" · "+bearing+", "+Math.round(d.length())+" blocks"+(d.y>5?", above you.":d.y< -5?", below you.":"."));
		BeaconRescue.sound(p,p.position(),SoundEvents.BELL_RESONATE,1.2F);
	}

	private static final String[] DIRECTIONS={"north","northeast","east","southeast","south","southwest","west","northwest"};

	private static void say(ServerPlayer p,String s) {
		p.sendSystemMessage(Component.literal("Scarlet Wood · "+s).withColor(0xFFD790));
	}
}
