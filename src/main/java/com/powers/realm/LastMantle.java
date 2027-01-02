package com.powers.realm;

import com.powers.PowersItems;
import com.powers.power.AmethystDampening;
import com.powers.power.MagicUseGate;
import com.powers.realm.worldgen.LastMountain;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.Map;
import java.util.WeakHashMap;

/** The receiver reads a crystal in place. A shared chest never owns a player's relic. */
final class LastMantle {
	static final BlockPos SEAT=LastMountain.CENTRE.above(2);
	static final BlockPos CHEST=SEAT.east(20);
	static final BlockPos SWITCH=SEAT.south(3);
	private static final Map<ServerPlayer,Seal> SEALS=new WeakHashMap<>();
	private static final Map<ServerPlayer,RealmTether> TUNED=new WeakHashMap<>();
	private record Seal(long until,int colours) {}

	private LastMantle() {}

	static boolean touch(Player who,BlockPos pos) {
		if ((!pos.equals(CHEST) && !pos.equals(SWITCH)) || RealmAtlas.of(who.level())!=RealmAtlas.BETWEEN
				|| !who.isWithinBlockInteractionRange(pos,0) || who.isSpectator()
				|| !who.level().getBlockState(pos).is(pos.equals(CHEST)?Blocks.CHEST:Blocks.LEVER)) return false;
		if (!(who instanceof ServerPlayer p) || !TideKeeper.ready(p,pos) || !FerrymanGuard.present(p)
				|| AmethystDampening.hasAmethystItem(p)) return true;
		var main=p.getMainHandItem();
		if (pos.equals(CHEST)) {
			if (HeartStaff.matches(main)) {
				if (!com.powers.player.PlayerPowers.get(p).realmMemories().contains(LastStand.WON)
						&& !com.powers.testing.TestingOverrides.unrestricted(p.getUUID()))
					return tell(p,"Break the echo at the white scar to unlock recharging.");
				return HeartStaff.charge(p,pos,main);
			}
			if (!main.is(PowersItems.RAINBOW_CRYSTAL)) return tell(p,"Touch the chest with the Rainbow Crystal. Keep it in your hand.");
			TUNED.put(p,RealmTether.capture(p));
			BeaconRescue.sound(p,Vec3.atCenterOf(pos),SoundEvents.BEACON_ACTIVATE,1.2F);
			return tell(p,"Stand on gold. Use the lever with the Redstone Staff and the crystal offhand.");
		}
		if (!RealmTether.capture(p).equals(TUNED.get(p))) return tell(p,"Touch the east chest with your Rainbow Crystal first.");
		if (!p.blockPosition().equals(SEAT.above())) return tell(p,"Stand on the raised gold block.");
		if (!HeartStaff.ready(p,main) || !p.getOffhandItem().is(PowersItems.RAINBOW_CRYSTAL))
			return tell(p,"Hold a charged Redstone Staff and the Rainbow Crystal offhand.");
		if (!LoadedChunks.contains(p.level(),CHEST) || !p.level().getBlockState(CHEST).is(Blocks.CHEST)
				|| !p.level().getBlockState(SEAT).is(Blocks.GOLD_BLOCK) || !OrangeInquiry.siteAllowed(p,CHEST)
				|| !OrangeInquiry.siteAllowed(p,SEAT)) return tell(p,"The receiver or pedestal is blocked.");
		if (active(p)!=null) return tell(p,"Your colours are still burning.");
		TUNED.remove(p);
		HeartStaff.spend(p,main,"The circuit closes.");
		com.powers.fx.VisualLightning.spawn(p.level(),p.position());
		SEALS.put(p,new Seal(p.level().getGameTime()+6000,7));
		BeaconRescue.sound(p,p.position(),SoundEvents.BEACON_POWER_SELECT,.7F);
		for (var k:ColourKingdom.ALL)
			LightBenchRite.trail(p,Vec3.atCenterOf(com.powers.realm.worldgen.HeroEngine.socket(k)).add(0,.7,0),
					p.getEyePosition(),k.colour(),16);
		return tell(p,"Seven colours, five minutes. Take the staff to the white scar on the east bank.");
	}

	static boolean lit(ServerPlayer p) { return active(p)!=null; }

	private static Seal active(ServerPlayer p) {
		var seal=SEALS.get(p);
		if (seal!=null && p.level().getGameTime()>=seal.until()) {
			SEALS.remove(p);
			return null;
		}
		return seal;
	}

	static boolean rescue(ServerPlayer target) {
		return !SEALS.isEmpty() && target.level().players().stream()
				.filter(p->SEALS.containsKey(p) && p.distanceToSqr(target)<=64 && KingdomAnswers.acceptsRescue(p,target))
				.sorted(Comparator.comparingDouble((ServerPlayer p)->p.distanceToSqr(target)).thenComparing(ServerPlayer::getUUID))
				.anyMatch(p->p.hasLineOfSight(target) && cover(p,target));
	}

	static boolean cover(ServerPlayer p,ServerPlayer target) {
		var seal=active(p);
		if (seal==null || !p.isHolding(PowersItems.RAINBOW_CRYSTAL) || !p.isAlive() || p.isSpectator()
				|| !MagicUseGate.ongoingAllowed(p) || AmethystDampening.hasAmethystItem(p)
				|| !OrangeInquiry.siteAllowed(p,p.blockPosition()) || !OrangeInquiry.siteAllowed(target,target.blockPosition())) return false;
		int left=seal.colours()-1;
		if (left==0) SEALS.remove(p);
		else SEALS.put(p,new Seal(seal.until(),left));
		var k=ColourKingdom.ALL.get(left);
		LightBenchRite.trail(p,p.getEyePosition().add(0,.5,0),target.position().add(0,.7,0),k.colour(),8);
		BeaconRescue.sound(target,target.position(),SoundEvents.BELL_RESONATE,.8F+left*.1F);
		if (p!=target) tell(target,p.getScoreboardName()+" caught the binding.");
		return tell(p,k.colourName()+" took the binding. "+left+" colours left.");
	}

	private static boolean tell(ServerPlayer p,String text) {
		p.sendSystemMessage(Component.literal("Last Mantle · "+text).withColor(0xffdf93),true);
		return true;
	}
}
