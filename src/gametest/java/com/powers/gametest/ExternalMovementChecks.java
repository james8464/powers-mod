package com.powers.gametest;

import com.powers.player.PlayerPowers;
import com.powers.power.AbilityActivationService;
import com.powers.power.abilities.FlightAbility;
import com.powers.power.abilities.SuperSpeedAbility;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.List;
import java.util.function.BiConsumer;

/** Real grants acquired in mid-flight, in the reverse order to the baseline toggle check. */
final class ExternalMovementChecks {
	private ExternalMovementChecks() { }

	static void run(GameTestHelper h, ServerPlayer player, BiConsumer<ServerPlayer, String> command) {
		var data = PlayerPowers.get(player);
		data.setSlots(player, List.of("powers:flight", "powers:super_speed", "powers:speed_burst"));
		var flight = new FlightAbility();
		var server = player.level().getServer();
		h.runBeforeTestEnd(() -> {
			SuperSpeedAbility.clear(server, player.getUUID());
			FlightAbility.restore(player);
		});
		double base = player.getAttributeValue(Attributes.MOVEMENT_SPEED);
		h.assertTrue(flight.activateToggleOn(player, data) && player.getAbilities().mayfly,
				"Flight did not start in survival");
		player.getAbilities().flying = true;
		player.onUpdateAbilities();
		h.assertTrue(new SuperSpeedAbility().activate(player, data), "Overdrive did not start");
		command.accept(player, "everlastingabilities abilities add @s everlastingabilities:special/flight 1");
		command.accept(player, "everlastingabilities abilities add @s everlastingabilities:effect/speed 1");
		h.runAfterDelay(28, () -> {
			h.assertTrue(player.hasEffect(MobEffects.SPEED), "Everlasting did not apply Speed");
			double both = player.getAttributeValue(Attributes.MOVEMENT_SPEED);
			SuperSpeedAbility.clear(server, player.getUUID());
			double external = player.getAttributeValue(Attributes.MOVEMENT_SPEED);
			h.assertTrue(player.hasEffect(MobEffects.SPEED) && both > external && external > base,
					"Overdrive did not preserve the other movement bonus");
			h.assertTrue(player.getAbilities().flying, "Hover lost before Flight was toggled off");
			flight.activateToggleOff(player, data);
			h.assertTrue(player.getAbilities().mayfly && player.getAbilities().flying,
					"Ending Flight dropped a pilot who had gained Everlasting flight");
			removeFlight(player);
		});
		h.runAfterDelay(55, () -> {
			h.assertTrue(!player.getAbilities().mayfly && !player.getAbilities().flying,
					"Flight permission persisted after both sources expired");
			command.accept(player, "everlastingabilities abilities add @s everlastingabilities:special/flight 1");
		});
		h.runAfterDelay(74, () -> {
			h.assertTrue(player.getAbilities().mayfly, "Second external flight grant failed");
			h.assertTrue(AbilityActivationService.activate(player, flight, flight.id().toString())
					== AbilityActivationService.Result.ACTIVATED, "Second Flight toggle failed");
			player.getAbilities().flying = true;
			removeFlight(player);
		});
		h.runAfterDelay(91, () -> {
			h.assertTrue(player.getAbilities().mayfly && player.getAbilities().flying,
					"Ending Everlasting flight broke POWERS hover");
			AbilityActivationService.activate(player, flight, flight.id().toString());
			h.assertTrue(!player.getAbilities().mayfly && !player.getAbilities().flying,
					"Second Flight permission stayed active after both sources expired");
			h.succeed();
		});
	}

	/** Use the real removal API. EA 2.5.10's remove command skips level-change notification. */
	private static void removeFlight(ServerPlayer player) {
		try {
			String root = "org.cyclops.everlastingabilities.";
			var mod = Class.forName(root + "EverlastingAbilitiesInstance").getField("MOD").get(null);
			var helpers = Class.forName(root + "IEverlastingAbilitiesModBase")
					.getMethod("getAbilityHelpers").invoke(mod);
			var api = Class.forName(root + "helper.IAbilityHelpers");
			var store = (java.util.Optional<?>) api.getMethod("getEntityAbilityStore", net.minecraft.world.entity.Entity.class)
					.invoke(helpers, player);
			var abilities = (java.util.Collection<?>) Class.forName(root + "api.capability.IAbilityStore")
					.getMethod("getAbilities").invoke(store.orElseThrow());
			var ability = Class.forName(root + "api.Ability");
			var flight = Class.forName(root + "ability.AbilityTypeSpecialFlight");
			for (Object grant : abilities) {
				if (!flight.isInstance(ability.getMethod("getAbilityType").invoke(grant))) continue;
				api.getMethod("removePlayerAbility", net.minecraft.world.entity.player.Player.class,
						ability, boolean.class, boolean.class).invoke(helpers, player, grant, true, true);
				return;
			}
			throw new AssertionError("Everlasting flight missing before its removal");
		} catch (ReflectiveOperationException e) {
			throw new AssertionError("Everlasting Abilities API changed", e);
		}
	}
}
