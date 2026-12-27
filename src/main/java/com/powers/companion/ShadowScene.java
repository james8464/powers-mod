package com.powers.companion;

import com.powers.PowersMod;
import com.powers.player.PlayerPowers;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** On-demand server-thread snapshot. Only the resulting text may cross to the dialogue worker. */
final class ShadowScene {
	private ShadowScene() {}

	static String capture(ServerPlayer owner) {
		var level = owner.level();
		var session = PrivateCompanionManager.session(owner.getUUID());
		var body = session == null ? null : session.body;
		if (body != null && (!body.isAlive() || body.level() != level
				|| !owner.getUUID().equals(body.ownerId()))) body = null;

		var powers = PlayerPowers.get(owner);
		var scene = new StringBuilder(512)
				.append("Realm=").append(label(level.dimension().identifier()))
				.append(" time=").append(dayPart(level.getDefaultClockTime()))
				.append(" weather=").append(level.isThundering() ? "thunder" : level.isRaining() ? "rain" : "clear")
				.append("\nYour ally (the player): HP=").append(health(owner))
				.append(" energy=").append(powers.energy()).append('/').append(powers.energyCapacity())
				.append(" darkness rank=").append(powers.darknessLevel())
				.append(" armor=").append(owner.getArmorValue())
				.append(" main hand=").append(item(owner.getMainHandItem()))
				.append(" off hand=").append(item(owner.getOffhandItem()))
				.append(" looking at=").append(sight(owner, owner, body));
		com.powers.power.state.MagicShieldManager.global().snapshot(owner.getUUID(), level.getServer().getTickCount())
				.ifPresent(ward -> scene.append(" ward=").append((int) Math.ceil(ward.integrity()))
						.append('/').append(Math.round(ward.maximum())).append(ward.dark() ? " dark" : " light"));
		if (owner.getHealth() <= owner.getMaxHealth() * 0.3F) scene.append(" critically hurt");
		if (owner.hurtTime > 0) scene.append(" taking damage");
		if (owner.isOnFire()) scene.append(" burning");
		if (owner.getAirSupply() < 60) scene.append(" low air");
		if (owner.getLastHurtByMob() != null && owner.tickCount - owner.getLastHurtByMobTimestamp() < 100) {
			scene.append(" recently attacked");
		}
		var data = ShadowCompanionStore.get(owner);
		scene.append("\nYou (Shadow): stance=").append(data.stance().serializedName());
		if (body == null) return scene.append(" absent, no sight").toString();
		scene.append(body.revealed() ? " revealed" : " private")
				.append(" HP=").append(health(body))
				.append(" energy=").append(body.energy()).append('/').append(ShadowCompanionRules.MAX_ENERGY)
				.append(" looking at=").append(sight(owner, body, body))
				.append(" task=").append(task(session.tasks));
		session.battle.describe(scene, level.getServer().getTickCount());
		String hunt = session.hunt.report(level.getServer().getTickCount());
		if (!hunt.isEmpty()) scene.append(session.hunt.active() ? " hunt=" : " last hunt result=").append(hunt);
		if (ShadowMagicState.actionsSuppressed(body)) scene.append(" magic suppressed");
		if (ShadowSenses.scouting(body)) scene.append(" scouting");
		if (ShadowConjurationManager.active(owner.getUUID())) scene.append(" conjuring");
		var target = body.getTarget();
		if (target != null && target.isAlive() && target.level() == level) {
			scene.append(" combat target=").append(subject(owner, target, body));
		}
		return scene.toString();
	}

	private static String health(LivingEntity entity) {
		return (int) Math.ceil(entity.getHealth()) + "/" + Math.round(entity.getMaxHealth());
	}

	private static String sight(ServerPlayer owner, LivingEntity viewer, ShadowCompanionEntity body) {
		var seen = ShadowSenses.sight(viewer);
		if (seen.entity() != null) return subject(owner, seen.entity(), body);
		if (seen.block() == null || !ShadowSenses.observable(owner, seen.block(), null)) return "unclear";
		return label(BuiltInRegistries.BLOCK.getKey(owner.level().getBlockState(seen.block()).getBlock()));
	}

	private static String subject(ServerPlayer owner, LivingEntity target, ShadowCompanionEntity body) {
		if (target == owner) return "owner";
		if (target == body) return "Shadow";
		if (!ShadowSenses.observable(owner, target)) return "unclear";
		return label(BuiltInRegistries.ENTITY_TYPE.getKey(target.getType()));
	}

	private static String item(ItemStack stack) {
		if (stack.isEmpty()) return "empty";
		String name = label(BuiltInRegistries.ITEM.getKey(stack.getItem()));
		return switch (name) {
			case "lycanbane" -> "shadow_sword";
			default -> name;
		};
	}

	// Never include player names, item components, task subjects, or arbitrary dimension IDs.
	static String label(Identifier id) {
		if (id == null || !(id.getNamespace().equals("minecraft") || id.getNamespace().equals(PowersMod.MOD_ID))) {
			return "unknown";
		}
		String path = id.getPath();
		if (path.isEmpty() || path.length() > 48) return "unknown";
		for (int i = 0; i < path.length(); i++) {
			char c = path.charAt(i);
			if (c != '_' && (c < 'a' || c > 'z')) return "unknown";
		}
		return path;
	}

	static String task(ShadowTaskController tasks) {
		var step = tasks.progress();
		return step.totalSteps() == 0 ? "idle" : step.goal() + "/" + step.stepId();
	}

	static String dayPart(long clock) {
		int time = Math.floorMod(clock, 24_000);
		if (time < 1_000 || time >= 23_000) return "dawn";
		if (time < 12_000) return "day";
		return time < 13_000 ? "dusk" : "night";
	}
}
