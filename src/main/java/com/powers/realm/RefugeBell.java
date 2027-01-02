package com.powers.realm;

import com.powers.PowerStatusEffects;
import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.power.MagicUseGate;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.realm.worldgen.ImpactBasin;
import com.powers.testing.TestingOverrides;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.phys.AABB;

import static com.powers.realm.worldgen.Sunrefuge.LANDING;
import static com.powers.realm.worldgen.SunrefugeCourt.THRONE;
import static com.powers.realm.worldgen.SunrefugeWatch.BELL;
import static com.powers.realm.worldgen.SunrefugeWatch.LEDGER;

/** The night watch leaves a place for two strangers. An ordinary bell carries their warning home. */
public final class RefugeBell {
	static final String READ="refuge_night_roll", HOME="refuge_two_places", RECOVERY="powers:refuge_bell";
	private static final String ROAD="West of Sunspire, go north from 720, 71, -3147, through the oaks to 742, 81, -3248.";
	private static final String FIND="At the fork, go straight to the bell. Just inside the door on the left, go downstairs. Read the empty lectern at 741, 72, -3301.";
	private static final String LOAVES="Climb the west hill. Use the gold seat at 686, 97, -3296 with two loaves in your main hand.";
	private static final String SKILL="Crouch and ring any bell with both hands empty. You and visible teammates within 12 blocks gain Resistance I for 15 seconds. Unteamed friends can crouch to join you. Once a minute.";
	static final String WATER="refuge_water", CROWN="refuge_helmet", FIRE="refuge_fire_watch";
	private static final String ROAD_BACK="Use the lodestone at 742, 80, -3248 with a clock offhand and an empty main hand to see the last day of Yellow.";
	private static final String SHELTER="Your bell now puts out fires and gives everyone under cover ten seconds of fire resistance.";
	private RefugeBell() {}

	public static String guide(List<String> log,boolean directions) {
		if (directions) return ROAD+" "+FIND;
		if (log.contains(HOME)) return SKILL+" "+(log.contains(FIRE)?SHELTER:ROAD_BACK);
		return log.contains(READ)?LOAVES:ROAD+" "+FIND;
	}

	static boolean use(Player player,BlockPos pos) {
		if (pos.equals(ImpactBasin.DOCK) || pos.equals(ImpactBasin.SEAT) || pos.equals(ImpactBasin.BASIN)
				|| pos.equals(LANDING) && player.getOffhandItem().is(Items.CLOCK)) return wreck(player,pos);
		boolean site=LANDING.equals(pos) || THRONE.equals(pos) || LEDGER.equals(pos) || BELL.equals(pos);
		boolean empty=player.getMainHandItem().isEmpty();
		boolean signal=empty && player.getOffhandItem().isEmpty() && player.isShiftKeyDown();
		if ((!site && !signal) || player.isSpectator() || !player.isAlive() || !player.isWithinBlockInteractionRange(pos,0)
				|| !player.level().hasChunk(pos.getX()>>4,pos.getZ()>>4)) return false;
		var state=player.level().getBlockState(pos);
		boolean local=site && RealmAtlas.of(player.level())==RealmAtlas.BETWEEN;
		if (state.getBlock() instanceof BellBlock bell) {
			if (!empty || !(player instanceof ServerPlayer p)) return false;
			var log=PlayerPowers.get(p).realmMemories();
			if (signal && (log.contains(HOME) || TestingOverrides.unrestricted(p.getUUID()))) return ring(p,pos,bell);
			if (local && BELL.equals(pos) && TideKeeper.ready(p,pos)) line(p,guide(log,false));
			return false;
		}
		if (!local || !empty && !(THRONE.equals(pos) && player.getMainHandItem().is(Items.BREAD))) return false;
		boolean roll=LEDGER.equals(pos) && state.is(Blocks.LECTERN) && !state.getValue(LecternBlock.HAS_BOOK);
		boolean seat=THRONE.equals(pos) && state.is(Blocks.GOLD_BLOCK);
		if (!seat && !roll && !(LANDING.equals(pos) && state.is(Blocks.LODESTONE))) return false;
		if (!(player instanceof ServerPlayer p) || !FerrymanGuard.present(p) || !TideKeeper.ready(p,pos)) return true;
		var data=PlayerPowers.get(p);
		var log=data.realmMemories();
		if (log.contains(HOME)) return line(p,guide(log,false));
		if (roll) {
			if (data.discoverRealmMemory(READ)) PowersPackets.syncTo(p);
			return line(p,"Two travellers came in under one name. The clerk cut their ration in half. The baker struck out the line and wrote two names. "+LOAVES);
		}
		if (!log.contains(READ)) return line(p,FIND);
		if (!seat || player.getMainHandItem().getCount()<2) return line(p,LOAVES);
		if (data.discoverRealmMemory(HOME)) {
			p.getMainHandItem().consume(2,p);
			PowersPackets.syncTo(p);
			line(p,(log.contains(Lockup.HOME)?"The pair you freed stand watch over two more. ":"The bell calls twice. Two places are set. ")+SKILL+" "+ROAD_BACK);
		}
		return true;
	}

	static boolean crossing(ServerPlayer p,BlockPos pos,boolean outward) {
		return (outward?LANDING:ImpactBasin.DOCK).equals(pos) && p.level().getBlockState(pos).is(Blocks.LODESTONE)
				&& (!outward || p.getOffhandItem().is(Items.CLOCK) && (PlayerPowers.get(p).realmMemories().contains(HOME)
				|| TestingOverrides.unrestricted(p.getUUID())));
	}

	private static boolean wreck(Player player,BlockPos pos) {
		if (RealmAtlas.of(player.level())!=RealmAtlas.BETWEEN || !player.getMainHandItem().isEmpty()
				|| player.isSpectator() || !player.isAlive() || !player.isWithinBlockInteractionRange(pos,0)) return false;
		if (!(player instanceof ServerPlayer p)) return true;
		if (!FerrymanGuard.present(p) || !TideKeeper.ready(p,pos)) return true;
		var data=PlayerPowers.get(p);
		var log=data.realmMemories();
		if (pos.equals(ImpactBasin.DOCK)) {
			RosePassage.start(p,pos,RosePassage.Path.SAFE_SHORE);
			return true;
		}
		if (!log.contains(HOME) && !TestingOverrides.unrestricted(p.getUUID())) return line(p,FIND);
		if (pos.equals(LANDING)) {
			RosePassage.start(p,pos,RosePassage.Path.LAST_DAY);
			return true;
		}
		if (log.contains(FIRE)) return line(p,SHELTER);
		boolean water=pos.equals(ImpactBasin.BASIN);
		if (!p.level().getBlockState(pos).is(water?Blocks.WATER_CAULDRON:Blocks.GOLD_BLOCK))
			return line(p,water?"The basin is dry. Fill it with water.":"The seat is gone.");
		if (!water && !log.contains(WATER)) return line(p,"Someone is knocking under the rafters. Search the washhouse west of the crossing first.");
		if (data.discoverRealmMemory(water?WATER:CROWN)) {
			PowersPackets.syncTo(p);
			BeaconRescue.sound(p,p.position(),water?net.minecraft.sounds.SoundEvents.BUCKET_FILL:net.minecraft.sounds.SoundEvents.BELL_RESONATE,.8F);
		}
		return line(p,water?"A hand catches your wrist. ‘The trough kept the sparks off me. I can walk.’ You point south to the ferry. Check the gold seat in the north hall.":
				"Under the stone, a dented helmet. No king. Take word to the ferry. Touch the lodestone on the south pier.");
	}

	static void report(ServerPlayer p) {
		var data=PlayerPowers.get(p);
		if (data.realmMemories().contains(CROWN) && data.realmMemories().contains(WATER) && data.discoverRealmMemory(FIRE)) {
			PowersPackets.syncTo(p);
			line(p,"The washer has taken the night watch. "+SHELTER);
		}
	}

	private static boolean ring(ServerPlayer p,BlockPos pos,BellBlock bell) {
		var level=p.level();
		var data=PlayerPowers.get(p);
		long now=level.getGameTime();
		boolean timed=!TestingOverrides.cooldownsDisabled(p.getUUID());
		if (timed && data.cooldownReadyAt(RECOVERY)>now) return false;
		if (!FerrymanGuard.present(p) || !TideKeeper.ready(p,pos) || !MagicUseGate.passes(p,false,RECOVERY)
				|| !bell.attemptToRing(p,level,pos,Direction.NORTH)) return false;
		if (timed) data.setCooldown(RECOVERY,now+1200);
		boolean fire=data.realmMemories().contains(FIRE) || TestingOverrides.unrestricted(p.getUUID());
		cover(p,fire);
		int friends=0;
		for (var q:level.getEntitiesOfClass(ServerPlayer.class,new AABB(pos).inflate(12))) {
			if (q==p || !q.isAlive() || q.isSpectator() || q.hasDisconnected()
					|| q.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(pos))>144
					|| !KingdomAnswers.acceptsRescue(p,q) || !p.hasLineOfSight(q)
					|| !MagicUseGate.ongoingAllowed(q) || !OrangeInquiry.allowed(q,q.blockPosition())) continue;
			cover(q,fire);
			friends++;
		}
		PowersPackets.syncTo(p);
		p.sendSystemMessage(Component.literal("Refuge Bell · "+(friends+1)+" under cover").withColor(0xFFE387),true);
		return true;
	}

	private static void cover(ServerPlayer p,boolean fire) {
		if (fire) {
			p.clearFire();
			p.addEffect(PowerStatusEffects.hidden(MobEffects.FIRE_RESISTANCE,200,0,true,true));
		}
		p.addEffect(PowerStatusEffects.hidden(MobEffects.RESISTANCE,300,0,true,true));
	}

	private static boolean line(ServerPlayer p,String message) {
		p.sendSystemMessage(Component.literal("Night watch · "+message).withColor(0xFFE387));
		return true;
	}
}
