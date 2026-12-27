package com.powers.companion;

import com.powers.companion.combat.ShadowPowerAction;
import com.powers.player.PlayerPowers;
import com.powers.power.ActivationCooldowns;
import com.powers.power.PowerEnergy;
import com.powers.power.AmethystDampening;
import com.powers.power.state.MagicShieldManager;
import com.powers.testing.TestingOverrides;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;

import java.util.Locale;

/** Last two distinct successful combat actions, scoped to this manifestation. No entity retention. */
final class ShadowBattleMemory {
	private ShadowPowerAction previous;
	private ShadowPowerAction last;
	private long lastTick;
	private int count;
	private String reason = "";

	void cast(ShadowPowerAction action, long now) {
		cast(action, now, "");
	}

	void cast(ShadowPowerAction action, long now, String why) {
		reason = why;
		if (!recent(now) || now - lastTick > 200) {
			previous = last = null;
			count = 0;
		}
		if (last != null && !action.id().equals(last.id())) previous = last;
		last = action;
		lastTick = now;
		count++;
	}

	private boolean recent(long now) {
		return last != null && now >= lastTick && now - lastTick <= 1200;
	}

	void describe(StringBuilder scene, long now) {
		if (recent(now)) scene.append(" recent successful casts=").append(count)
				.append(" latest=").append(last.id()).append(" seconds ago=").append((now - lastTick) / 20);
	}

	private static String name(ShadowPowerAction action) {
		return action.id().replace("powers:", "").replace('_', ' ');
	}

	String recall(long now) {
		if (!recent(now)) return "I haven’t cast anything in combat lately. If you want a demonstration, pick a fight.";
		String line = previous == null ? "I used " + name(last) : "I followed " + name(previous) + " with " + name(last);
		if (previous == null) {
			String specific = switch (last.id()) {
				case "lightning_strike" -> "I called down lightning. I like it when the whole valley hears the warning.";
				case "forcefield" -> "I raised a ward. Even I can’t win a fight if we’re both dead.";
				case "fireball" -> "I threw a fireball. Subtlety seemed wasted on them.";
				default -> "";
			};
			if (!specific.isEmpty()) return specific;
		}
		return line + switch (last.intent()) {
			case DEFENSE -> " to buy us a little breathing room.";
			case MOBILITY -> " to get a better angle.";
			case CONTROL -> " to keep them where I wanted them.";
			case RECOVERY -> " to keep the fight going.";
			case SUMMON -> ". I thought we could use some less valuable bodies.";
			case TERRAIN -> " to change the ground under them.";
			case OFFENSE -> " to hurt them. You’ll have to judge the damage.";
		};
	}

	static String topic(String question) {
		String q = question.strip().toLowerCase(Locale.ROOT).replace('’', (char) 39).replaceAll("[?.!]+$", "");
		if (q.matches(".*\\b(?:can.t|cannot|won.t|unable to|stopped|blocked|suppress\\w*|not working|no longer|weak|weaker)\\b.*")
				&& q.matches(".*\\b(?:cast|magic|powers?|abilities|spells?|ward|i|we|you)\\b.*")) return "blocked";
		return switch (q) {
			case "what's suppressing me", "what's blocking my powers", "where's the amethyst",
					"what's draining us", "why am i powerless" -> "blocked";
			case "how are you holding up", "how hurt are you", "are you hurt", "can you still fight",
					"how badly are you hurt", "are you okay", "are you ok" -> "condition";
			case "why did you use that", "why did you cast that", "why that power", "why that spell",
					"why did you pick that", "why did you choose that", "why did you do that" -> "reason";
			case "what did you do", "what did you just do", "what did you use", "what did you cast",
					"how did we do", "what happened in that fight", "what happened back there",
					"what happened", "how did you do that", "what was that move" -> "recall";
			case "what should i use", "what should i cast", "what's the play",
					"how do we win", "how should we fight", "what's our next move", "what's my best move",
					"what do you recommend", "what would you do", "any tactical advice" -> "plan";
			case "who are you fighting", "where's your target", "who are you after" -> "target";
			case "where are they", "where did they go", "where is he", "where is she",
					"are they still alive", "is he still alive", "is she still alive", "can you still see them" -> "mark";
			default -> "";
		};
	}

	static String amethystQuestion(String question, java.util.List<ShadowConversationMemory.Turn> history) {
		String q = question.toLowerCase(Locale.ROOT);
		if (!q.matches(".*\\b(?:block|stop|suppress|prevent|disable|cancel)\\w*\\b.*")) return "";
		if (!q.contains("amethyst")) {
			if (history.isEmpty() || !q.matches(".*\\b(?:it|that|this)\\b.*")) return "";
			var last = history.getLast();
			if (!(last.owner() + " " + last.shadow()).toLowerCase(Locale.ROOT).contains("amethyst")) return "";
		}
		if (q.matches(".*\\blightning\\b.*"))
			return "Amethyst stops us calling lightning. A storm can still strike you. I wouldn’t test the difference.";
		if (q.matches(".*\\b(?:forcefield|shield|ward)\\b.*"))
			return "Amethyst stops a fresh cast. A forcefield already in place holds until it breaks or you dismiss it.";
		return "";
	}

	// A registry name supplies no tactical advice. Measure range only for a real choice of weapons.
	static String weaponChoice(String question, java.util.function.DoubleSupplier visibleDistance) {
		String q = question.toLowerCase(Locale.ROOT);
		if (!q.matches(".*\\b(?:or|versus|vs|over|prefer|instead|better|choose|pick|rather|between)\\b.*")) return "";
		var melee = java.util.regex.Pattern.compile("\\b(sword|axe|mace|blade)\\b").matcher(q);
		var ranged = java.util.regex.Pattern.compile("\\b(bow|crossbow)\\b").matcher(q);
		if (!melee.find() || !ranged.find()) return "";
		String blade = melee.group(), bow = ranged.group();
		double distance = visibleDistance.getAsDouble();
		if (distance >= 0 && distance <= 3)
			return "Use the " + blade + ". They’re close enough to hit you while you line up a shot.";
		if (distance > 3)
			return "I’d open with the " + bow + ". They’re " + Math.round(distance)
					+ " blocks out. Make them pay for every step.";
		return (q.matches(".*\\b(rain|raining|storm|weather)\\b.*") ? "Rain doesn’t decide it. " : "")
				+ "I’d draw the " + bow + " while they’re crossing open ground and switch to the " + blade
				+ " the moment they get close.";
	}

	static String suppression(ServerPlayer owner) {
		if (AmethystDampening.hasAmethystItem(owner))
			return "You’re carrying amethyst. Stow it in a chest. Even your off hand will keep us bound.";
		if (com.powers.power.rites.EarthRites.silenced(owner)) return "Someone laid a silence on you. We have to wait it out.";
		var ward = AmethystDampening.findPoweredWard(owner.level(), owner.blockPosition());
		if (ward.isPresent()) return "A powered ward is choking us. " + ShadowSenses.bearing(owner, net.minecraft.world.phys.Vec3.atCenterOf(ward.get())).replace(" me", " you")
				+ " Cut its redstone or get twenty blocks clear.";
		if (AmethystDampening.isDampened(owner)) return "There’s amethyst within six blocks of you. It may be behind stone. Move.";
		return "I’m too close to amethyst. Call me back once you’re clear.";
	}

	String answer(ServerPlayer owner, ShadowCompanionEntity body, String question) {
		String choice = weaponChoice(question, () -> {
			var aimed = com.powers.power.PowerTargeting.findLivingTarget(owner, 32);
			return aimed != null && ShadowSenses.observable(owner, aimed) && owner.hasLineOfSight(aimed)
					? owner.distanceTo(aimed) : -1;
		});
		if (!choice.isBlank()) return choice;
		String topic = topic(question);
		if (topic.isEmpty()) return "";
		long now = owner.level().getServer().getTickCount();
		if ("reason".equals(topic)) return !recent(now) ? "" : reason.isEmpty() ? recall(now) : reason;
		if ("recall".equals(topic)) return recent(now) || question.toLowerCase(Locale.ROOT).contains("cast") ? recall(now) : "";
		if (body == null || !body.isAlive() || body.level() != owner.level()) return "";
		if (topic.equals("plan") || topic.equals("blocked") || topic.equals("condition")) {
			if (ShadowMagicState.blockedNow(owner, body)) return suppression(owner);
			if (topic.equals("blocked")) return "";
			if (topic.equals("condition")) {
				String condition = body.getHealth() < 8 ? "I’m bleeding. Keep them off me for a moment."
						: body.getHealth() < body.getMaxHealth() ? "I’ve had worse." : "They haven’t left a mark.";
				return condition + " " + (int) Math.ceil(body.getHealth() / 2.0) + " hearts. "
						+ (body.energy() < 600 ? "Stay close. I need your strength." : "I have enough strength to fight.");
			}
		}
		if ("mark".equals(topic)) {
			var session = PrivateCompanionManager.session(owner.getUUID());
			if (session == null || session.lastOrderTarget == null) return "";
			if (owner.level().getEntity(session.lastOrderTarget) instanceof net.minecraft.world.entity.LivingEntity mark
					&& mark.isAlive() && body.distanceToSqr(mark) <= 32 * 32
					&& ShadowSenses.observable(owner, mark) && body.hasLineOfSight(mark)) {
				return mark.getName().getString() + " is still breathing. " + ShadowSenses.bearing(body, mark.position())
						+ (com.powers.entity.CombatCombinations.chilled(mark) ? " Now’s your chance. Break the ice." : "");
			}
			return "I’ve lost sight of them. I won’t promise you a corpse until I see one.";
		}
		var enemy = body.getTarget();
		boolean seen = enemy != null && enemy.isAlive() && enemy.level() == body.level()
				&& body.hasLineOfSight(enemy) && ShadowSenses.observable(owner, enemy);
		String mark = seen ? ShadowScene.label(BuiltInRegistries.ENTITY_TYPE.getKey(enemy.getType())).replace('_', ' ') : "";
		if ("target".equals(topic)) return seen ? "I’m after the " + mark + ". " + ShadowSenses.bearing(body, enemy.position())
				: "I haven’t got a clear look at anyone I could put a blade through.";
		if (owner.getAirSupply() < 60) return "Surface. Whatever’s down there can wait until you have air.";
		if (owner.isOnFire()) return "Put yourself out first. I have plans for you and they require skin.";
		var ward = MagicShieldManager.global().snapshot(owner.getUUID(), now);
		if (ward.isPresent() && ward.get().integrity() < ward.get().maximum() * .25)
			return "Your ward has less than a quarter left. Get behind something solid before the next hit.";
		boolean hurt = owner.getHealth() <= owner.getMaxHealth() * .4;
		var data = PlayerPowers.get(owner);
		String best = "";
		int score = 0;
		for (int slot = 0; slot < PlayerPowers.SLOT_COUNT; slot++) {
			var power = data.getPower(slot);
			if (power == null || data.isToggleActive(power.id().toString())
					|| !ActivationCooldowns.isReady(owner, power.ability())) continue;
			if (!TestingOverrides.energyDisabled(owner.getUUID()) && data.energy() < PowerEnergy.cost(owner, power.ability())) continue;
			String id = power.id().getPath();
			boolean shatter = seen && (id.equals("energy_beam") || id.equals("thunderclap") && owner.distanceToSqr(enemy) < 36)
					&& com.powers.entity.CombatCombinations.chilled(enemy);
			int value = shatter ? 9 : switch (id) {
				case "forcefield" -> ward.isPresent() ? 0 : hurt ? 12 : 4;
				case "plant_healing_acceleration", "double_health" -> hurt ? 10 : 0;
				case "thunderclap", "telekinesis", "breezy_bash" -> seen && owner.distanceToSqr(enemy) < 36 ? 8 : 0;
				case "lightning_strike", "energy_beam", "void_beam", "fireball", "ice_manipulation" -> seen ? 6 : 0;
				default -> 0;
			};
			if (value > score) {
				score = value;
				best = shatter ? "The " + mark + " is frozen. Use " + id.replace('_', ' ') + " now, before it thaws." : switch (id) {
					case "forcefield" -> "Raise your forcefield before you give them a clean shot.";
					case "plant_healing_acceleration" -> "Crouch and use your healing pulse. No glory in bleeding out.";
					case "double_health" -> "Use Double Health and find cover. Give yourself time to heal.";
					default -> "Use " + id.replace('_', ' ') + " on the " + mark + (value == 8
							? " before it pins you down." : ". Take the shot from cover.");
				};
			}
		}
		if (!best.isEmpty()) return best;
		if (hurt) return "Break their line of sight and heal. You’re worth more to me alive.";
		if (seen) return "The " + mark + " is " + ShadowSenses.bearing(body, enemy.position()) + " Make it turn its back on one of us.";
		return "";
	}
}
