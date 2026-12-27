package com.powers.companion;

import com.powers.companion.combat.ShadowCombatController;
import com.powers.power.PowerTargeting;
import com.powers.util.BoundedEntityCandidates;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/** A bounded description of the owner's view, resolved once, never a repeating area attack. */
record ShadowQuarry(String type, int count, String priority, boolean throughShadow) {
	static final int LIMIT = 12;
	private static final Set<String> MOBS = Set.of("mob", "mobs", "mob(s)", "creature", "creatures",
			"animal", "animals", "things", "everything", "ones");
	private static final Set<String> HOSTILES = Set.of("hostile", "hostiles", "hostile mobs", "hostile mob",
			"monsters", "monster", "enemies", "enemy", "threats", "threat");
	private static final Pattern VIEW = Pattern.compile(" (?:(?:that |which )?(?:i|we|you) (?:can )?(?:currently )?see"
			+ "|(?:right )?in front of (?:me|us|you)|(?:in|within) (?:my |our |your )?(?:line of )?(?:sight|view)"
			+ "|on (?:my|your) screen|over there|ahead(?: of (?:me|us|you))?|around (?:me|us)|nearby)$");
	private static final Pattern DESCRIPTION = Pattern.compile("^(?:(all|every|both|each|[0-9]{1,3}|a|an|any) )?"
			+ "(?:(closest|nearest|weakest|strongest|farthest) )?(?:(visible) )?(.+)$");

	static ShadowQuarry parse(String subject) {
		String s = subject.strip().toLowerCase(java.util.Locale.ROOT).replaceFirst("^(?:everyone|everything) hostile", "all hostiles")
				.replaceFirst("^(?:every single|all of) ", "all ")
				.replaceFirst("^(?:the )?(?:pair of|couple of) ", "two ")
				.replaceFirst("^(?:the )?(closest|nearest|weakest|strongest|farthest) (one|two|three|four|five|six|[0-9]+) ", "$2 $1 ")
				.replaceFirst("^(?:the|these|those) ", "")
				.replaceFirst("^(all|both) (?:of )?(?:the|these|those) ", "$1 ");
		var view = VIEW.matcher(s);
		boolean sight = view.find();
		boolean other = sight && view.group().matches(".*\\byou(?:r)?\\b.*");
		if (sight) s = s.substring(0, view.start());
		var parts = DESCRIPTION.matcher(ShadowAmounts.digits(s));
		if (!parts.matches()) return null;
		String type = parts.group(4);
		String quantity = parts.group(1);
		String priority = parts.group(2) == null ? "focus" : parts.group(2);
		boolean plural = type.endsWith("s") || type.equals("mob(s)") || type.equals("everything");
		// Preserve singular names (including names ending in s), aimed targets and retaliation.
		if (!sight && parts.group(3) == null && (quantity == null || Set.of("a", "an", "any").contains(quantity))
				&& (!plural || !MOBS.contains(type) && !HOSTILES.contains(type) && !pluralSpecies(type))) return null;
		int count = quantity == null ? (plural ? LIMIT : 1) : switch (quantity) {
			case "all", "every", "each" -> LIMIT;
			case "both" -> 2;
			case "a", "an", "any" -> 1;
			default -> Integer.parseInt(quantity);
		};
		return new ShadowQuarry(type, count, priority, other);
	}

	private static boolean pluralSpecies(String type) {
		if (type.contains(" and ")) {
			String[] pair = type.split(" and ", 3);
			return pair.length == 2 && pluralSpecies(pair[0]) && pluralSpecies(pair[1]);
		}
		String path = type.replace(' ', '_');
		for (var suffix : List.of("s", "es")) {
			if (path.endsWith(suffix) && path.length() > suffix.length()) {
				var id = net.minecraft.resources.Identifier.tryParse("minecraft:" + path.substring(0, path.length() - suffix.length()));
				if (id != null && net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.containsKey(id)) return true;
			}
		}
		return false;
	}

	boolean valid() {
		return count > 0 && count <= LIMIT;
	}

	private boolean matches(LivingEntity mob) {
		if (type.contains(" and ")) {
			String[] species = type.split(" and ", 3);
			if (species.length > 2) return false;
			return ShadowOrderTarget.species(mob, species[0]) || ShadowOrderTarget.species(mob, species[1]);
		}
		if (type.equals("animal") || type.equals("animals")) return mob instanceof net.minecraft.world.entity.animal.Animal;
		if (MOBS.contains(type)) return true;
		if (HOSTILES.contains(type)) return mob instanceof Enemy;
		return ShadowOrderTarget.species(mob, type);
	}

	static boolean wild(LivingEntity entity) {
		return entity instanceof Mob && !(entity instanceof ShadowCompanionEntity)
				&& !(entity instanceof OwnableEntity pet && pet.getOwnerReference() != null)
				&& !(entity instanceof AbstractHorse horse && horse.isTamed());
	}

	static boolean inView(Vec3 facing, Vec3 offset) {
		double dot = facing.dot(offset);
		return dot > 0 && dot * dot >= .5 * offset.lengthSqr();
	}

	List<LivingEntity> select(ServerPlayer owner, ShadowCompanionEntity body) {
		if (!valid()) return List.of();
		LivingEntity eye = throughShadow || ShadowSight.active(owner) ? body : owner;
		Vec3 from = eye.getEyePosition();
		Vec3 look = eye.getLookAngle();
		int range = ShadowCombatController.PURSUIT_RANGE;
		LivingEntity aimed = eye == owner ? PowerTargeting.findLivingTarget(owner, range) : ShadowSenses.sightTarget(body);
		Comparator<LivingEntity> byDistance = Comparator.comparingDouble(eye::distanceToSqr);
		Comparator<LivingEntity> rank = switch (priority) {
			case "weakest" -> Comparator.comparingDouble(LivingEntity::getHealth);
			case "strongest" -> Comparator.comparingDouble(LivingEntity::getHealth).reversed();
			case "nearest", "closest" -> byDistance;
			case "farthest" -> byDistance.reversed();
			default -> Comparator.comparingInt((LivingEntity e) -> e == aimed ? 0
					: e instanceof Mob mob && mob.getTarget() == owner ? 1 : e instanceof Enemy ? 2 : 3)
					.thenComparingDouble(e -> -look.dot(e.getBoundingBox().getCenter().subtract(from).normalize()));
		};
		return BoundedEntityCandidates.living(owner.level(), owner.getBoundingBox().inflate(range),
				ShadowCombatController.MAX_TARGET_CANDIDATES,
				e -> wild(e) && matches(e) && owner.distanceToSqr(e) <= range * range
						&& (e == aimed || inView(look, e.getBoundingBox().getCenter().subtract(from)))
						&& ShadowSenses.observable(owner, e) && eye.hasLineOfSight(e)
						&& ShadowOrderTarget.checked(owner, body, e).failure() == null,
				rank.thenComparing(byDistance).thenComparingInt(LivingEntity::getId)).stream().limit(count).toList();
	}
}
