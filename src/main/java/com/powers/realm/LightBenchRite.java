package com.powers.realm;

import com.powers.PowersItems;
import com.powers.fx.PowerFx;
import com.powers.mind.MindSessionManager;
import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.power.ActivationCooldowns;
import com.powers.power.MagicUseGate;
import com.powers.power.crystals.CrystalPowerRegistry;
import com.powers.protection.PowerProtection;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.testing.TestingOverrides;
import com.powers.time.TemporalClocks;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.TrailParticleOption;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import static com.powers.realm.worldgen.LightBench.BLUE;
import static com.powers.realm.worldgen.LightBench.LEVER;
import static com.powers.realm.worldgen.LightBench.ORANGE;
import static com.powers.realm.worldgen.LightBench.PAD;
import static com.powers.realm.worldgen.LightBench.SIGNAL;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.ATTACH_FACE;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.EXTENDED;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.POWER;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED;

/** Borrow the colours for a moment. Neither the crystals nor the bench ever change hands. */
public final class LightBenchRite {
	public static final String COMPLETE="bellwake_borrowed_light";
	private static final String LAMP="Touch the lamp under the Ferryman at 21, 66, -3026 with an empty hand.";
	private static final String PULL="Stand on the gold and pull the floor lever with an empty hand.";
	private static final int JOIN=16, END=28;
	private static final Map<ServerPlayer,LightBenchRite> ACTIVE=new IdentityHashMap<>();
	private final ServerPlayer p;
	private boolean orange,blue;
	private int idle,age=-1;

	private LightBenchRite(ServerPlayer player) { p=player; }

	static boolean eligible(List<String> log,boolean testing) {
		return testing || log.contains(BeaconRescue.COMPLETE) && log.contains(SnowReturn.KEY);
	}

	public static String guide(List<String> log) {
		if (log.contains(COMPLETE)) return LAMP+" The bench will sing again if you lend it both colours.";
		if (!log.contains(SnowReturn.KEY)) return "Bring Second Breath back from the snow above Ash Meadow.";
		if (!log.contains(BeaconRescue.COMPLETE)) return "Bring both prisoners home from Beacon Island in The Quiet Exit.";
		return "At the Hub’s gold pad, "+PAD.toShortString()+", touch each glass with its matching crystal. "+PULL;
	}

	public static String liveGuide(ServerPlayer player) {
		var visit=ACTIVE.get(player);
		if (visit==null) return FerrymanLamp.guide(PlayerPowers.get(player).realmMemories());
		return visit.age<0?visit.next():visit.age<JOIN?"Hold still. Both notes must reach the lever.":LAMP;
	}

	private String next() {
		return !orange?"Touch the west glass with Orange.":!blue?"Touch the east glass with Blue.":PULL;
	}

	/** Claim both hands on the real switch, before either side can toggle or power the shared redstone. */
	static boolean use(Player player,InteractionHand hand,BlockPos pos) {
		boolean pull=LEVER.equals(pos),west=ORANGE.equals(pos);
		if (!pull && !west && !BLUE.equals(pos)) return false;
		var level=player.level();
		if (RealmAtlas.of(level)!=RealmAtlas.BETWEEN || !player.isWithinBlockInteractionRange(pos,0)
				|| !level.hasChunk(pos.getX()>>4,pos.getZ()>>4)
				|| !level.getBlockState(pos).is(pull?Blocks.LEVER:west?Blocks.STAINED_GLASS.orange():Blocks.STAINED_GLASS.lightBlue())) return false;
		if (hand!=InteractionHand.MAIN_HAND) return pull;
		var held=player.getMainHandItem();
		if (!pull && !held.isEmpty() && !held.is(PowersItems.ORANGE_CRYSTAL) && !held.is(PowersItems.BLUE_CRYSTAL)) return false;
		if (!(player instanceof ServerPlayer p)) return true;
		var visit=ACTIVE.get(p);
		if (visit!=null && visit.age>=0 || !present(p) || !visible(p,pos)
				|| !OrangeInquiry.allowed(p,pos) || !PowerProtection.mayRitual(p,p.level(),p.blockPosition())) return true;
		var log=PlayerPowers.get(p).realmMemories();
		boolean testing=TestingOverrides.unrestricted(p.getUUID());
		if (!eligible(log,testing)) return hint(p,guide(log));
		if (pull && !held.isEmpty()) return hint(p,"An empty hand on the lever. Keep both crystals.");
		if (held.isEmpty() && (!pull || visit==null || !visit.orange || !visit.blue))
			return hint(p,visit!=null?visit.next():log.contains(COMPLETE)?guide(log):"Touch the west glass with Orange and the east glass with Blue.");
		if (pull) {
			if (!standing(p)) return hint(p,PULL);
			if (!open(p)) return hint(p,"The circuit is silent. Check the bench and the wards.");
			visit.age=0;
			return hint(p,"Stay on the gold.");
		}
		if (!held.is(west?PowersItems.ORANGE_CRYSTAL:PowersItems.BLUE_CRYSTAL))
			return hint(p,west?"Orange fits the west glass.":"Blue fits the east glass.");
		var ability=CrystalPowerRegistry.get(held.getItem());
		if (ability==null || !TestingOverrides.cooldownsDisabled(p.getUUID()) && (p.getCooldowns().isOnCooldown(held)
				|| !ActivationCooldowns.isReady(p,ability))) return hint(p,"Let the crystal rest.");
		if (!intact(p.level())) return hint(p,"The bench needs repair.");
		if (visit==null) {
			visit=new LightBenchRite(p);
			ACTIVE.put(p,visit);
		}
		// Holding use repeats the gesture. A filled socket never starts a second note or extends the visit.
		if (west?visit.orange:visit.blue) return hint(p,visit.next());
		if (west) visit.orange=true;
		else visit.blue=true;
		visit.idle=0;
		var near=Vec3.atCenterOf(pos).add(west?.56:-.56,0,0);
		trail(p,p.getEyePosition().add(0,-.34,0),near,west?ColourKingdom.ORANGE.colour():ColourKingdom.BLUE.colour(),8);
		BeaconRescue.sound(p,near,SoundEvents.AMETHYST_BLOCK_CHIME,west?.84F:1.26F);
		return hint(p,visit.next());
	}

	static boolean visible(ServerPlayer p,BlockPos pos) {
		var level=p.level();
		var eye=p.getEyePosition();
		var target=level.getBlockState(pos).getShape(level,pos).bounds().getCenter().add(pos.getX(),pos.getY(),pos.getZ());
		return LoadedChunks.insideWorld(level,new AABB(eye,target).inflate(.01))
				&& level.clip(new ClipContext(eye,target,ClipContext.Block.OUTLINE,ClipContext.Fluid.NONE,p)).getBlockPos().equals(pos);
	}

	private static boolean present(ServerPlayer p) {
		return !p.hasDisconnected() && !p.isSpectator() && !p.isSleeping() && !p.isPassenger()
				&& RealmAtlas.of(p.level())==RealmAtlas.BETWEEN && p.position().distanceToSqr(Vec3.atCenterOf(PAD))<=100
				&& p.isAlive() && !p.isRemoved() && TemporalClocks.worldAdvances(p.level().getServer())
				&& !MindSessionManager.blocksOrdinaryMagic(p.getUUID());
	}

	static boolean overGold(double x,double y,double z) {
		return x>=PAD.getX()-1 && x<PAD.getX()+2 && z>=PAD.getZ()-1 && z<PAD.getZ()+2
				&& Math.abs(y-(PAD.getY()+1))<.02;
	}

	private static boolean standing(ServerPlayer p) {
		return p.onGround() && !p.getAbilities().flying && overGold(p.getX(),p.getY(),p.getZ())
				&& LoadedChunks.contains(p.level(),p.blockPosition()) && p.level().getBlockState(p.blockPosition().below()).is(Blocks.GOLD_BLOCK);
	}

	private static boolean intact(ServerLevel level) {
		if (!LoadedChunks.contains(level,ORANGE) || !LoadedChunks.contains(level,BLUE)
				|| !level.getBlockState(PAD).is(Blocks.GOLD_BLOCK) || !level.getBlockState(SIGNAL).is(Blocks.REDSTONE_LAMP)
				|| !level.getBlockState(ORANGE).is(Blocks.STAINED_GLASS.orange()) || !level.getBlockState(BLUE).is(Blocks.STAINED_GLASS.lightBlue())) return false;
		var lever=level.getBlockState(LEVER);
		if (!lever.is(Blocks.LEVER) || lever.getValue(ATTACH_FACE)!=AttachFace.FLOOR || lever.getValue(POWERED)) return false;
		for (var glass:List.of(ORANGE,BLUE)) {
			var piston=level.getBlockState(glass.below());
			if (!piston.is(Blocks.PISTON) || piston.getValue(FACING)!=Direction.UP || piston.getValue(EXTENDED)) return false;
			var side=glass.equals(ORANGE)?Direction.WEST:Direction.EAST;
			if (!level.getBlockState(LEVER.relative(side)).is(Blocks.REDSTONE_WIRE)
					|| !level.getBlockState(LEVER.relative(side,2)).is(Blocks.REPEATER)
					|| !level.getBlockState(LEVER.relative(side,3)).is(Blocks.REDSTONE_LAMP)) return false;
		}
		return true;
	}

	private static boolean open(ServerPlayer p) {
		if (!intact(p.level()) || !OrangeInquiry.allowed(p,LEVER)
				|| !PowerProtection.mayRitual(p,p.level(),p.blockPosition())) return false;
		for (var site:List.of(ORANGE,BLUE,PAD,p.blockPosition().below(),SIGNAL))
			if (!OrangeInquiry.siteAllowed(p,site)) return false;
		return eligible(PlayerPowers.get(p).realmMemories(),TestingOverrides.unrestricted(p.getUUID()));
	}

	public static void tick(MinecraftServer server) {
		if (ACTIVE.isEmpty()) return;
		for (var it=ACTIVE.values().iterator();it.hasNext();) {
			var visit=it.next();
			var player=visit.p;
			if (player.level().getServer()!=server) continue;
			if (server.getPlayerList().getPlayer(player.getUUID())==player && present(player)
					&& MagicUseGate.ongoingAllowed(player) && visit.step()) continue;
			it.remove();
			visit.restore();
		}
	}

	private boolean step() {
		if (age<0) return ++idle<1200;
		if (++age>=END) return false;
		if (age<=JOIN && (!standing(p) || (age==1 || age==JOIN) && !open(p))) {
			hint(p,"The colours slipped apart. Lend them to the glass again.");
			return false;
		}
		// The use acknowledgement restores the server's lever. Start our private pulse on the following tick.
		if (age==1) {
			power(LEVER);
			power(SIGNAL);
			power(LEVER.west());
			power(LEVER.east());
			BeaconRescue.sound(p,Vec3.atCenterOf(LEVER),SoundEvents.LEVER_CLICK,.74F);
		} else if (age==3) {
			for (int side:new int[]{-1,1}) {
				power(LEVER.offset(side*2,0,0));
				power(LEVER.offset(side*3,0,0));
			}
			BeaconRescue.sound(p,Vec3.atCenterOf(LEVER),SoundEvents.PISTON_EXTEND,1.28F);
		} else if (age==5 || age==8) {
			trail(p,Vec3.atCenterOf(ORANGE).add(.55,0,0),join(),ColourKingdom.ORANGE.colour(),JOIN-age);
			trail(p,Vec3.atCenterOf(BLUE).add(-.55,0,0),join(),ColourKingdom.BLUE.colour(),JOIN-age);
		} else if (age==JOIN) {
			var at=join();
			p.connection.send(new ClientboundLevelParticlesPacket(PowerFx.dust(0xFFFFFF,1.1F),false,false,at.x,at.y,at.z,.09F,.07F,.09F,0,12));
			trail(p,at,p.getEyePosition().add(0,-.36,0),0xFFFFFF,8);
			BeaconRescue.sound(p,at,SoundEvents.BEACON_POWER_SELECT,1.35F);
			boolean first=PlayerPowers.get(p).discoverRealmMemory(COMPLETE);
			if (first) PowersPackets.syncTo(p);
			p.sendSystemMessage(Component.literal((first?"Borrowed Light · Both crystals are still warm. ":"The two notes meet again. ")+LAMP).withColor(0xFFF4D6));
		}
		return true;
	}

	private static Vec3 join() { return Vec3.atCenterOf(LEVER).add(0,.24,.26); }

	static void trail(ServerPlayer p,Vec3 from,Vec3 to,int colour,int ticks) {
		p.connection.send(new ClientboundLevelParticlesPacket(new TrailParticleOption(to,colour,ticks),
				false,false,from.x,from.y,from.z,.09F,.12F,.09F,0,7));
	}

	// Only project states with unchanged collision shapes. A phantom raised piston would trap nearby players.
	private void power(BlockPos pos) {
		if (!LoadedChunks.contains(p.level(),pos) || !OrangeInquiry.siteAllowed(p,pos)) return;
		var state=p.level().getBlockState(pos);
		if (state.is(Blocks.REDSTONE_WIRE)) state=state.setValue(POWER,15);
		else if (state.is(Blocks.REDSTONE_LAMP)) state=state.setValue(LIT,true);
		else if (state.is(Blocks.LEVER) || state.is(Blocks.REPEATER)) state=state.setValue(POWERED,true);
		else return;
		p.connection.send(new ClientboundBlockUpdatePacket(pos,state));
	}

	private void restore() {
		if (age<1 || p.hasDisconnected() || RealmAtlas.of(p.level())!=RealmAtlas.BETWEEN) return;
		for (int dx=-3;dx<=3;dx++) restore(LEVER.offset(dx,0,0));
		restore(SIGNAL);
	}

	private void restore(BlockPos pos) {
		if (LoadedChunks.contains(p.level(),pos)) p.connection.send(new ClientboundBlockUpdatePacket(p.level(),pos));
	}

	private static boolean hint(ServerPlayer p,String text) {
		p.sendSystemMessage(Component.literal(text).withColor(0xFFF4D6),true);
		return true;
	}

	public static void clear(MinecraftServer server) {
		ACTIVE.values().removeIf(visit->{
			if (visit.p.level().getServer()!=server) return false;
			visit.restore();
			return true;
		});
	}
}
