package com.powers.realm;

import com.powers.PowersItems;
import com.powers.entity.FirstVessel;
import com.powers.fx.PowerFx;
import com.powers.player.PlayerPowers;
import com.powers.power.MagicUseGate;
import com.powers.testing.TestingOverrides;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;

/** Each throne teaches its bearer how to call one stolen gift back to its stone. */
public final class KingdomAnswers {
	private KingdomAnswers() {}

	public static String gift(ColourKingdom k) {
		return switch (k) {
			case RED -> "fireball";
			case ORANGE -> "breezy_bash";
			case YELLOW -> "lightning_strike";
			case GREEN -> "plant_healing_acceleration";
			case BLUE -> "ice_manipulation";
			case INDIGO -> "energy_drain";
			case VIOLET -> "telekinesis";
		};
	}

	public static ColourKingdom kingdom(String power) {
		for (var k : ColourKingdom.ALL) if (gift(k).equals(power)) return k;
		return null;
	}

	private static Item stone(ColourKingdom k) {
		return switch (k) {
			case RED -> PowersItems.RED_CRYSTAL;
			case ORANGE -> PowersItems.ORANGE_CRYSTAL;
			case YELLOW -> PowersItems.YELLOW_CRYSTAL;
			case GREEN -> PowersItems.GREEN_CRYSTAL;
			case BLUE -> PowersItems.BLUE_CRYSTAL;
			case INDIGO -> PowersItems.INDIGO_CRYSTAL;
			case VIOLET -> PowersItems.VIOLET_CRYSTAL;
		};
	}

	static Component lesson(ColourKingdom k) {
		return Component.translatable("boss.powers.first_vessel.lesson",
				Component.translatable("power.powers."+gift(k)),Component.translatable("item.powers."+k.id()+"_crystal")).withColor(k.colour());
	}

	/** Called once at release, after checking the locked target. A successful parry
	 * commits the boss's cast interval, with no projectile, splash or healing. */
	public static boolean answer(ServerLevel level,FirstVessel boss,ServerPlayer player,String power) {
		if (!player.isShiftKeyDown() || !player.isAlive() || player.isSpectator() || player.isCreative()
				|| boss.level()!=level || player.level()!=level || !boss.isAlive() || boss.distanceToSqr(player)>32*32)
			return false;
		var k=kingdom(power);
		if (k==null) return false;
		Item item=stone(k);
		var stone=player.getMainHandItem().is(item)?player.getMainHandItem():player.getOffhandItem();
		if (!stone.is(item) || !TestingOverrides.unrestricted(player.getUUID())
				&& !PlayerPowers.get(player).realmMemories().contains(SevenFares.key(k))) return false;
		boolean cooldown=!TestingOverrides.cooldownsDisabled(player.getUUID());
		if (cooldown && player.getCooldowns().isOnCooldown(stone) || !player.hasLineOfSight(boss)
				|| !MagicUseGate.passes(player,false,"kingdom_answer")) return false;

		if (cooldown) player.getCooldowns().addCooldown(stone,200);
		PowerFx.beam(level,boss.getEyePosition(),player.getEyePosition().add(0,-.4,0),PowerFx.dust(k.colour(),.72F),12);
		PowerFx.sound(level,player.position(),SoundEvents.AMETHYST_BLOCK_CHIME,.84F,.73F+.11F*k.ordinal());
		player.sendSystemMessage(Component.translatable("boss.powers.first_vessel.answered",k.title(),
				Component.translatable("power.powers."+power)).withColor(k.colour()),true);
		return true;
	}
}
