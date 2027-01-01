package com.powers.realm;

import com.powers.ImportedPackItems;
import com.powers.PowersDataComponents;
import com.powers.item.MiniportalRules;
import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.testing.TestingOverrides;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;

import java.util.Map;

/** Per-operator clearance. The switches really pulse, but a bad choice cannot reset somebody else's run. */
final class ScarletRestart {
	static final BlockPos TOP=new BlockPos(2304,83,2080), BOTTOM=new BlockPos(2304,14,2080);
	static final BlockPos RESTART=new BlockPos(2294,16,2022), TRIP=RESTART.south(4);
	static final BlockPos BENCH=new BlockPos(2314,16,2024);
	static final String ONLINE="scarlet_sun_online";
	private static final String FUSE="powers:scarlet_fuse";
	static final BlockPos SCANNER=new BlockPos(2307,16,2065);
	private static final String CLEAR="powers:scarlet_clearance", CHARGE="powers:scarlet_charge";
	private static final Map<net.minecraft.server.level.ServerLevel,Long> glow=new java.util.WeakHashMap<>();
	private static final DustParticleOptions ASH=new DustParticleOptions(0xfff9e7,1.05F);
	private static final DustParticleOptions EMBER=new DustParticleOptions(0xff381c,1.35F);
	private ScarletRestart() {}

	static void protect(Map<BlockPos,Block> blocks) {
		blocks.put(SCANNER,Blocks.POLISHED_BLACKSTONE_BUTTON);
		blocks.put(SCANNER.north(),Blocks.CHISELED_COPPER.waxed().exposed());
		blocks.put(TOP,Blocks.LODESTONE);
		blocks.put(BOTTOM,Blocks.LODESTONE);
		blocks.put(BENCH,Blocks.LODESTONE);
		for(var pos:new BlockPos[]{RESTART,TRIP}) {
			blocks.put(pos,Blocks.POLISHED_BLACKSTONE_BUTTON);
			blocks.put(pos.west(),Blocks.CHISELED_COPPER.waxed().exposed());
			blocks.put(pos.west().above(),Blocks.REDSTONE_LAMP);
		}
	}

	static boolean intact(ServerPlayer p,BlockPos source,RosePassage.Path route) {
		return source.equals(route==RosePassage.Path.UNDERCROFT?TOP:BOTTOM)
				&& p.level().getBlockState(source).is(Blocks.LODESTONE);
	}

	static boolean touch(Player who,BlockPos pos) {
		boolean lift=TOP.equals(pos) || BOTTOM.equals(pos);
		boolean bench=BENCH.equals(pos);
		if (!lift && !bench && !SCANNER.equals(pos) && !RESTART.equals(pos) && !TRIP.equals(pos)) return false;
		if (who.isSpectator() || !who.isAlive() || !who.isWithinBlockInteractionRange(pos,0)
				|| RealmAtlas.of(who.level())!=RealmAtlas.BETWEEN || !(bench || who.getMainHandItem().isEmpty())
				|| !who.level().getBlockState(pos).is(lift || bench?Blocks.LODESTONE:Blocks.POLISHED_BLACKSTONE_BUTTON)) return false;
		if (who instanceof ServerPlayer p && TideKeeper.ready(p,pos) && RealmTether.capture(p).matches(p)) {
			if (lift) RosePassage.start(p,pos,TOP.equals(pos)?RosePassage.Path.UNDERCROFT:RosePassage.Path.HEADHOUSE);
			else if (bench) charge(p);
			else operate(p,pos);
		}
		return true;
	}

	private static void operate(ServerPlayer p,BlockPos pos) {
		var level=p.level();
		var data=PlayerPowers.get(p);
		long time=level.getGameTime();
		boolean scan=pos.equals(SCANNER);
		var wall=scan?pos.north():pos.west();
		if (!level.getBlockState(wall).is(Blocks.CHISELED_COPPER.waxed().exposed())
				|| !level.getBlockState(wall.above()).is(Blocks.REDSTONE_LAMP)) return;
		var state=level.getBlockState(pos);
		if (!(state.getBlock() instanceof ButtonBlock cap) || state.getValue(ButtonBlock.POWERED)) return;
		if (!TestingOverrides.unrestricted(p.getUUID())) {
			if (data.cooldownReadyAt(FUSE)>time) { say(p,"The breaker is still hot. Wait for it to cool."); return; }
			if (!data.realmMemories().contains(WatchSignal.MEMORY)) {
				say(p,"Four signatures required. Pull the four rooftop levers in Scarlet Wood with redstone dust offhand.");
				return;
			}
			if (!scan && data.cooldownReadyAt(CLEAR)<=time) {
				say(p,"The scanner at the lift needs your handprint. Use the black button on the right before the bridge.");
				return;
			}
		}
		cap.press(state,level,pos,p);
		if (scan) {
			data.setCooldown(CLEAR,time+6000);
			say(p,"Five minutes of clearance. Follow the copper. The cracked tile marks the breaker.");
			BeaconRescue.sound(p,p.position(),SoundEvents.CONDUIT_AMBIENT_SHORT,1.4F);
			return;
		}
		data.setCooldown(CLEAR,0);
		if (pos.equals(TRIP)) {
			data.setCooldown(FUSE,time+100);
			level.sendParticles(ParticleTypes.SMOKE,p.getX(),p.getY()+1,p.getZ(),24,.5,.5,.5,.05);
			BeaconRescue.sound(p,p.position(),SoundEvents.WARDEN_HEARTBEAT,.65F);
			say(p,"Breaker tripped. Scan again by the lift. Try the copper side this time.");
			return;
		}
		if (data.discoverRealmMemory(ONLINE)) PowersPackets.syncTo(p);
		glow.put(level,time+600);
		say(p,"The sun turns again. The bench opposite can jump-start an empty Miniportal.");
	}

	private static void say(ServerPlayer p,String line) {
		p.sendSystemMessage(Component.literal("The Red Sun · "+line).withColor(0xFFB88F));
	}

	private static void charge(ServerPlayer p) {
		var data=PlayerPowers.get(p);
		var stack=p.getMainHandItem();
		if (!data.realmMemories().contains(ONLINE) && !TestingOverrides.unrestricted(p.getUUID())) {
			say(p,"Restart the core at the west console first."); return;
		}
		if (!stack.is(ImportedPackItems.item("imported_device_miniportal")) || MiniportalRules.remaining(stack)>0) {
			say(p,"Emergency winding only. Bring an empty Miniportal."); return;
		}
		long now=p.level().getGameTime();
		if (data.cooldownReadyAt(CHARGE)>now && !TestingOverrides.cooldownsDisabled(p.getUUID())) {
			say(p,"The coil is cooling. Give it another "+((data.cooldownReadyAt(CHARGE)-now+19)/20)+" seconds."); return;
		}
		stack.set(PowersDataComponents.MINIPORTAL_CHARGES,1);
		MiniportalRules.applyVisual(stack,1);
		data.setCooldown(CHARGE,now+1200);
		BeaconRescue.sound(p,p.position(),SoundEvents.CONDUIT_AMBIENT_SHORT,1.8F);
		say(p,"One charge. Enough for a way home.");
	}

	static void initialize() {
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_SERVER_TICK.register(server->{
			if (glow.isEmpty() || !com.powers.time.TemporalClocks.worldAdvances(server)) return;
			glow.entrySet().removeIf(entry->{
				var level=entry.getKey();
				if (level.getServer()!=server) return false;
				long left=entry.getValue()-level.getGameTime();
				if (left<=0) return true;
				if (left%10!=0 || !level.hasChunk(2304>>4,2020>>4)) return false;
				for (var p:level.players()) {
					if (p.distanceToSqr(2304,16,2020)>32*32 || p.getZ()>2037) continue;
					level.sendParticles(p,ASH,true,false,2304,19,2014,34,9,8,6,.015);
					level.sendParticles(p,EMBER,true,false,2304,17,2011,12,10,6,4,.02);
					level.sendParticles(p,ParticleTypes.ELECTRIC_SPARK,true,false,2304,16,2004,10,7,6,1,.02);
					if (left%80==30) BeaconRescue.sound(p,p.position(),SoundEvents.WARDEN_HEARTBEAT,.68F);
					if (left==590) BeaconRescue.sound(p,p.position(),SoundEvents.CONDUIT_AMBIENT_SHORT,.52F);
				}
				return false;
			});
		});
	}
}
