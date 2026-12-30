package com.powers.realm;

import com.powers.PowersItems;
import com.powers.entity.FirstVessel;
import com.powers.fx.PowerFx;
import com.powers.player.PlayerPowers;
import com.powers.power.ActivationCooldowns;
import com.powers.power.MagicUseGate;
import com.powers.power.crystals.CrystalAbilityCatalog;
import com.powers.power.crystals.CrystalPowerRegistry;
import com.powers.power.crystals.ModeCrystalAbility;
import com.powers.protection.PowerProtection;
import com.powers.testing.TestingOverrides;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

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

	public static Item stone(ColourKingdom k) {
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

	private static final Map<String,List<String>> MODES = CrystalAbilityCatalog.defaults();

	// Indigo and Violet have different positions on the wheel and in the kingdom list.
	static String mode(ColourKingdom k) {
		return MODES.get(k.id()+"_crystal").getFirst();
	}

	/** At release the locked target has first refusal. Only a fused stone can intervene
	 * for another player. The first successful answer spends the whole cast. */
	public static boolean answer(ServerLevel level, FirstVessel boss, ServerPlayer target, String power) {
		var k = kingdom(power);
		if (k == null || boss.level()!=level || !boss.isAlive() || target.level()!=level
				|| !participant(target,boss)
				|| !com.powers.boss.FirstVesselCombat.canReachWithGift(level,target,power)) return false;
		if (target.isShiftKeyDown() && recall(boss,target,target,k)) return true;

		return level.players().stream()
				.filter(p -> p.distanceToSqr(target)<=64
						&& p.isHolding(PowersItems.RAINBOW_CRYSTAL) && acceptsRescue(p,target))
				.sorted(Comparator.comparingDouble((ServerPlayer p) -> p.distanceToSqr(target))
						.thenComparing(ServerPlayer::getUUID))
				.anyMatch(p -> participant(p,boss) && p.hasLineOfSight(target) && recall(boss,p,target,k));
	}

	private static boolean participant(ServerPlayer player, FirstVessel boss) {
		return player.isAlive() && !player.isSpectator() && !player.isCreative()
				&& player.distanceToSqr(boss)<=32*32 && player.hasLineOfSight(boss);
	}

	/** The rescuer always crouches. Outside a team, the recipient must join them. */
	public static boolean acceptsRescue(ServerPlayer player, ServerPlayer target) {
		return player!=target && player.isShiftKeyDown()
				&& (player.isAlliedTo(target) || player.getTeam()==null && target.getTeam()==null && target.isShiftKeyDown())
				&& !hurtBy(player,target) && !hurtBy(target,player);
	}

	private static boolean hurtBy(ServerPlayer victim, ServerPlayer attacker) {
		return victim.getLastHurtByPlayer()==attacker || victim.getLastHurtByMob()==attacker
				&& victim.tickCount-victim.getLastHurtByMobTimestamp()<100;
	}

	private static ItemStack ready(ServerPlayer player, Item item) {
		var hand = player.getMainHandItem().is(item) ? player.getMainHandItem() : player.getOffhandItem();
		return hand.is(item) && (TestingOverrides.cooldownsDisabled(player.getUUID())
				|| !player.getCooldowns().isOnCooldown(hand)) ? hand : ItemStack.EMPTY;
	}

	private static boolean recall(FirstVessel boss, ServerPlayer player, ServerPlayer target, ColourKingdom k) {
		boolean testing = TestingOverrides.unrestricted(player.getUUID());
		var log = PlayerPowers.get(player).realmMemories();
		var held = player==target ? ready(player,stone(k)) : ItemStack.EMPTY;
		boolean reverse=false;
		if (held.isEmpty() && player==target) {
			var other=SecondColour.opposite(k,log);
			if (other!=null && (TestingOverrides.cooldownsDisabled(player.getUUID())
					|| !player.getCooldowns().isOnCooldown(stone(k).getDefaultInstance()))) {
				held=ready(player,stone(other));
				reverse=!held.isEmpty();
			}
		}
		if (!held.isEmpty()) {
			if (!testing && !log.contains(SevenFares.key(k))) return false;
		} else {
			held = ready(player,PowersItems.RAINBOW_CRYSTAL);
			if (held.isEmpty() || !testing && SevenFares.next(log).isPresent()
					|| !(CrystalPowerRegistry.get(PowersItems.RAINBOW_CRYSTAL) instanceof ModeCrystalAbility wheel)
					|| !mode(k).equals(wheel.selectedActionId(player))
					|| !ActivationCooldowns.isReady(player,wheel)
					|| !ActivationCooldowns.isReady(player,wheel.selectedAbility(player))) return false;
		}
		var level = player.level();
		if (player!=target && (!PowerProtection.mayRitual(player,level,player.blockPosition())
				|| !PowerProtection.mayRitual(player,level,target.blockPosition()))) return false;
		if (!MagicUseGate.passes(player,false,"kingdom_answer")) return false;
		if (reverse && (!PowerProtection.mayRitual(player,level,player.blockPosition())
				|| !PowerProtection.mayRitual(player,level,boss.blockPosition()))) return false;
		if (!TestingOverrides.cooldownsDisabled(player.getUUID())) {
			player.getCooldowns().addCooldown(held,200);
			if (reverse) player.getCooldowns().addCooldown(stone(k).getDefaultInstance(),200);
		}

		var light = PowerFx.dust(k.colour(),.72F);
		var hand = player.getEyePosition().add(0,-.4,0);
		PowerFx.beam(level,boss.getEyePosition(),hand,light,12);
		PowerFx.sound(level,player.position(),SoundEvents.AMETHYST_BLOCK_CHIME,.84F,.73F+.11F*k.ordinal());
		if (player!=target) {
			PowerFx.beam(level,hand,target.getEyePosition().add(0,-.4,0),light,8);
			target.sendSystemMessage(Component.empty().append(player.getName()).append(" caught ")
					.append(Component.translatable("power.powers."+gift(k))).append(" for you.").withColor(k.colour()),true);
		}
		player.sendSystemMessage(Component.translatable("boss.powers.first_vessel.answered",k.title(),
				Component.translatable("power.powers."+gift(k))).withColor(k.colour()),true);
		return true;
	}
}
