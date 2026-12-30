package com.powers.power.crystals;

import com.mojang.authlib.GameProfile;
import com.powers.PowerStatusEffects;
import com.powers.config.PowersConfigLoader;
import com.powers.gametest.RiteTestPilot;
import com.powers.player.PlayerPowers;
import com.powers.player.SkillSystem;
import com.powers.power.ActivationCooldowns;
import com.powers.power.AmethystDampening;
import com.powers.power.abilities.VesselPossessionAbility;
import com.powers.protection.ConsentKind;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import com.powers.realm.SnowReturn;
import com.powers.testing.TestingOverrides;
import io.netty.channel.embedded.EmbeddedChannel;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.players.NameAndId;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

import static com.powers.PowersItems.BLUE_CRYSTAL;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

/** Exercise the ordinary Blue item, including the mode selection it must leave available. */
public final class SecondBreathGameTests {
	// The ten-block ray must clear the test structure’s enclosing barrier wall.
	private static final BlockPos START=new BlockPos(3,32,1);

	@GameTest(padding=32)
	public void breatheOnceAcrossARealRejoin(GameTestHelper h) {
		var profile=new GameProfile(UUID.randomUUID(),"BlueRescuer");
		var p=join(h,profile,false);
		var ally=friend(h,p,10);
		var data=PlayerPowers.get(p);
		data.discoverRealmMemory(SnowReturn.KEY);
		int energy=data.energy(), mode=blue().selectedIndex(p);
		ally.setHealth(3);
		ally.setAirSupply(1);
		ally.setRemainingFireTicks(80);
		h.assertTrue(p.distanceToSqr(ally)==100 && p.hasLineOfSight(ally),"Obstructed ten-block fixture");
		press(p);
		if (ally.getHealth()!=7) {
			var hit=com.powers.power.PowerTargeting.raycast(p,10);
			h.fail("Rescue restored wrong health "+ally.getHealth()+" at "+ally.position()+" from "+p.position()
					+" distance "+p.distanceToSqr(ally)+" sight "+p.hasLineOfSight(ally)+" mode "+blue().selectedIndex(p)
					+" energy "+data.energy()+" effects "+ally.getActiveEffects()+" hit "+hit+" at "+hit.getLocation());
		}
		h.assertTrue(!ally.isOnFire(),"Ally still burning for "+ally.getRemainingFireTicks());
		h.assertTrue(ally.getAirSupply()==ally.getMaxAirSupply(),"Ally air "+ally.getAirSupply()+"/"+ally.getMaxAirSupply());
		h.assertTrue(ally.hasEffect(MobEffects.SPEED) && ally.getEffect(MobEffects.SPEED).getDuration()==80
				&& ally.hasEffect(MobEffects.WATER_BREATHING) && !ally.hasEffect(MobEffects.REGENERATION)
				&& !ally.hasEffect(MobEffects.RESISTANCE),"Unexpected rescue effects "+ally.getActiveEffects());
		h.assertTrue(data.energy()==energy-20 && blue().selectedIndex(p)==mode
				&& ActivationCooldowns.remainingTicks(p,blue())==240 && !p.getCooldowns().isOnCooldown(p.getMainHandItem()),
				"Payment, mode or Blue recovery changed");
		p.setItemInHand(MAIN_HAND,BLUE_CRYSTAL.getDefaultInstance());
		blocked(h,p,ally);
		p.setYRot(180);
		p.setHealth(3);
		cycle(h,p,ally);
		h.assertTrue(p.getHealth()==3,"Blue granted self-healing");
		long deadline=data.cooldownReadyAt(blue().id().toString());
		p.level().getServer().getPlayerList().remove(p);
		var back=join(h,profile,true);
		var restored=PlayerPowers.get(back);
		h.assertTrue(restored.realmMemories().contains(SnowReturn.KEY),"Snow crossing failed to persist");
		if (PowersConfigLoader.get().persistCooldowns()) {
			h.assertTrue(restored.cooldownReadyAt(blue().id().toString())==deadline,"Rejoining wiped or extended recovery");
			blocked(h,back,ally);
		}
		restored.setCooldown(blue().id().toString(),back.level().getGameTime());
		ally.addEffect(PowerStatusEffects.hidden(MobEffects.SPEED,200,2,true,true));
		ally.addEffect(PowerStatusEffects.hidden(MobEffects.WATER_BREATHING,400,0,true,true));
		press(back);
		h.assertTrue(ally.getHealth()==10 && ally.getEffect(MobEffects.SPEED).getAmplifier()==2
				&& ally.getEffect(MobEffects.WATER_BREATHING).getDuration()==400,"Lost half-health cap or stronger potion");
		h.succeed();
	}

	@GameTest(padding=32)
	public void aimAndConsentLeaveBlueUsable(GameTestHelper h) {
		var p=prepare(h,RiteTestPilot.survival(h));
		var ally=friend(h,p,5);
		var data=PlayerPowers.get(p);
		cycle(h,p,ally); // No memory.
		data.discoverRealmMemory(SnowReturn.KEY);
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		p.setItemInHand(OFF_HAND,BLUE_CRYSTAL.getDefaultInstance());
		var mode=blue().selectedIndex(p);
		BLUE_CRYSTAL.use(p.level(),p,OFF_HAND);
		h.assertTrue(blue().selectedIndex(p)!=mode && ally.getHealth()==4,"Off hand stole a rescue");
		p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		p.setItemInHand(MAIN_HAND,BLUE_CRYSTAL.getDefaultInstance());
		ally.setHealth(10);
		cycle(h,p,ally);
		ally.setHealth(4);
		ally.setShiftKeyDown(false);
		cycle(h,p,ally);
		ally.setShiftKeyDown(true);
		ally.setInvisible(true);
		cycle(h,p,ally);
		ally.setInvisible(false);
		ally.setPos(p.position().add(0,0,10.01));
		cycle(h,p,ally);
		ally.setPos(p.position().add(0,0,5));
		var wall=p.blockPosition().above().south(2);
		var old=p.level().getBlockState(wall);
		p.level().setBlockAndUpdate(wall,Blocks.STONE.defaultBlockState());
		try {
			cycle(h,p,ally);
		} finally {
			p.level().setBlockAndUpdate(wall,old);
		}
		var board=p.level().getServer().getScoreboard();
		String suffix=p.getUUID().toString().substring(0,10);
		var team=board.addPlayerTeam("bt"+suffix);
		var other=board.addPlayerTeam("br"+suffix);
		try {
			board.addPlayerToTeam(ally.getScoreboardName(),team);
			board.addPlayerToTeam(p.getScoreboardName(),other);
			cycle(h,p,ally);
			board.addPlayerToTeam(p.getScoreboardName(),team);
			ally.setShiftKeyDown(false);
			press(p);
			h.assertTrue(ally.getHealth()==8,"Standing teammate could not accept a rescue");
			ally.setLastHurtByMob(p);
			cycle(h,p,ally);
		} finally {
			board.removePlayerTeam(team);
			board.removePlayerTeam(other);
		}
		h.succeed();
	}

	@GameTest(padding=32)
	public void aDreamStillReturnsForFree(GameTestHelper h) {
		var p=prepare(h,RiteTestPilot.survival(h));
		var ally=friend(h,p,4);
		var data=PlayerPowers.get(p);
		data.discoverRealmMemory(SnowReturn.KEY);
		data.setSkillLevel(p,SkillSystem.MAX_LEVEL);
		data.forceRestoreEnergy();
		PlayerPowers.get(ally).setConsent(ConsentKind.DREAMWALK,true);
		var floor=p.blockPosition().below();
		var old=p.level().getBlockState(floor);
		p.level().setBlockAndUpdate(floor,Blocks.STONE.defaultBlockState());
		try {
			p.setShiftKeyDown(false);
			blue().selectMode(p,blue().modeIds().indexOf("dreamwalking"));
			press(p);
			h.assertTrue(VesselPossessionAbility.isDreamwalking(p.getUUID()) && !ActivationCooldowns.isReady(p,blue()),
					"Standing Blue use did not start a dream");
			p.setShiftKeyDown(true);
			int energy=data.energy();
			press(p);
			h.assertTrue(!VesselPossessionAbility.isDreamwalking(p.getUUID()) && ally.getHealth()==4
					&& data.energy()==energy && p.gameMode()==GameType.SURVIVAL,"Blue stranded or charged a dreamer");
		} finally {
			VesselPossessionAbility.stopDreamwalking(p);
			p.level().setBlockAndUpdate(floor,old);
		}
		h.succeed();
	}

	@GameTest(padding=32)
	public void blockedBreathsNeverChargeOrChangeMode(GameTestHelper h) {
		var p=prepare(h,RiteTestPilot.survival(h));
		var ally=friend(h,p,6);
		var data=PlayerPowers.get(p);
		TestingOverrides.setUnrestricted(p.getUUID(),true);
		h.runBeforeTestEnd(()->TestingOverrides.clear(p.getUUID()));
		data.transferEnergyBalance(0);
		press(p);
		h.assertTrue(ally.getHealth()==8 && data.energy()==0 && ActivationCooldowns.isReady(p,blue())
				&& !data.realmMemories().contains(SnowReturn.KEY),"Testing required the crossing or permanently granted it");
		TestingOverrides.clear(p.getUUID());
		data.discoverRealmMemory(SnowReturn.KEY);
		data.transferEnergyBalance(19);
		blocked(h,p,ally);
		data.forceRestoreEnergy();
		var timers=p.getCooldowns();
		timers.addCooldown(p.getMainHandItem(),20);
		blocked(h,p,ally);
		timers.removeCooldown(timers.getCooldownGroup(p.getMainHandItem()));
		for (var owner:new ServerPlayer[]{p,ally}) {
			owner.setItemInHand(OFF_HAND,Items.AMETHYST_SHARD.getDefaultInstance());
			blocked(h,p,ally);
			owner.setItemInHand(OFF_HAND,ItemStack.EMPTY);
			AmethystDampening.update(owner);
		}
		String claim="second_breath";
		h.assertTrue(PowerProtectionAdapters.register(claim,0,q->q.action()!=ProtectionAction.RITUAL
				|| !ally.blockPosition().equals(q.position())),"Claim conflict");
		try {
			blocked(h,p,ally);
		} finally {
			PowerProtectionAdapters.unregister(claim);
		}
		h.assertTrue(ActivationCooldowns.isReady(p,blue()),"Failed attempt armed Blue");
		press(p);
		h.assertTrue(ally.getHealth()==10,"Rescue did not recover after restrictions were lifted");
		h.succeed();
	}

	private static ModeCrystalAbility blue() {
		return (ModeCrystalAbility)CrystalPowerRegistry.get(BLUE_CRYSTAL);
	}

	private static void press(ServerPlayer p) {
		BLUE_CRYSTAL.use(p.level(),p,MAIN_HAND);
	}

	private static void cycle(GameTestHelper h,ServerPlayer p,ServerPlayer ally) {
		check(h,p,ally,true);
	}

	private static void blocked(GameTestHelper h,ServerPlayer p,ServerPlayer ally) {
		check(h,p,ally,false);
	}

	private static void check(GameTestHelper h,ServerPlayer p,ServerPlayer ally,boolean cycle) {
		int mode=blue().selectedIndex(p);
		var data=PlayerPowers.get(p);
		int energy=data.energy();
		long deadline=data.cooldownReadyAt(blue().id().toString());
		float health=ally.getHealth();
		press(p);
		h.assertTrue(ally.getHealth()==health && data.energy()==energy && (blue().selectedIndex(p)!=mode)==cycle
				&& data.cooldownReadyAt(blue().id().toString())==deadline,
				(cycle?"Miss stole selection":"Blocked aid charged or changed selection")+" at "+p.blockPosition());
	}

	private static ServerPlayer prepare(GameTestHelper h,ServerPlayer p) {
		var start=h.absolutePos(START);
		p.level().getChunkAt(start.south(11));
		p.snapTo(Vec3.atBottomCenterOf(start),0,0);
		p.setNoGravity(true);
		p.setShiftKeyDown(true);
		p.setItemInHand(MAIN_HAND,BLUE_CRYSTAL.getDefaultInstance());
		return p;
	}

	private static ServerPlayer friend(GameTestHelper h,ServerPlayer caster,double distance) {
		var ally=RiteTestPilot.survival(h);
		ally.snapTo(caster.position().add(0,0,distance),180,0);
		ally.setNoGravity(true);
		ally.setShiftKeyDown(true);
		ally.setHealth(4);
		return ally;
	}

	/** Reconnect from the persisted player file using a newly constructed player and wire. */
	private static ServerPlayer join(GameTestHelper h,GameProfile profile,boolean returning) {
		var level=h.getLevel();
		var server=level.getServer();
		var players=server.getPlayerList();
		var cookie=CommonListenerCookie.createInitial(profile,false);
		var p=new ServerPlayer(server,level,profile,cookie.clientInformation());
		if (returning) {
			var saved=players.loadPlayerData(new NameAndId(profile)).orElseThrow();
			p.load(TagValueInput.create(ProblemReporter.DISCARDING,level.registryAccess(),saved));
		}
		var connection=new Connection(PacketFlow.SERVERBOUND);
		var wire=new EmbeddedChannel(connection);
		players.placeNewPlayer(connection,p,cookie);
		h.runBeforeTestEnd(()->{
			if (players.getPlayer(p.getUUID())==p) players.remove(p);
			wire.finishAndReleaseAll();
		});
		p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		p.setGameMode(GameType.SURVIVAL);
		return prepare(h,p);
	}
}
