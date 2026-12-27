package com.powers.companion;

import com.powers.PowersSounds;
import com.powers.fx.PowerFx;
import com.powers.player.PlayerPowers;
import com.powers.power.travel.SafeDestinationResolver;
import com.powers.power.travel.TravelChunkLoader;
import com.powers.power.travel.TravelKind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/** Resolve exact online names, load one destination, then recheck the entire group before moving anyone. */
record ShadowPassage(List<String> subjects, String destination) {
	private static final int[] LANDINGS = {12, 7, 11, 13, 17, 6, 8, 16, 18, 2, 10, 14, 22, 1, 3, 5, 9, 15, 19, 21, 23, 0, 4, 20, 24};
	private static final Pattern MOVE = Pattern.compile(
			"^(?:teleport|tp|take|bring|pull|summon|warp|move|carry|transport|send|put|get) (.+?) (?:back )?(?:(?:over )?(?:to|at|next to|beside) )?(?:the )?(?:coordinates? |coords? |position )?(here|me|my (?:side|location|position)|(?:(?:my |the )?(?:place|waypoint|mark) [a-z0-9_ -]{1,32})|[a-z0-9_]{1,16}|-?\\d{1,8}(?:(?:, *| +)-?\\d{1,8}){2})(?: (?:using|through|with|via) (?:the |your )?darkness)?$");

	static ShadowPassage parse(String text) {
		var move = MOVE.matcher(text);
		if (!move.matches()) return null;
		if (!text.matches("^(?:teleport|warp|tp) .*") && !text.contains(" to ") && !text.contains(" at ")
				&& !text.contains(" beside ") && !text.endsWith(" here")) return null;
		var people = List.of(move.group(1).replaceFirst("^(?:players? |both )", "").split(", *(?:and )?| and "));
		if (people.size() > 8 || people.stream().anyMatch(name -> !name.matches("[a-z0-9_]{1,16}"))) return null;
		return new ShadowPassage(people, move.group(2).replaceAll(", *", " "));
	}

	static void begin(ServerPlayer owner, ShadowPassage move, ShadowOrders orders) {
		var server = owner.level().getServer();
		var target = owner.level();
		Vec3 destination;
		if (move.destination().matches("-?\\d+ -?\\d+ -?\\d+")) {
			String[] coords = move.destination().split(" ");
			destination = new Vec3(Integer.parseInt(coords[0]) + 0.5, Integer.parseInt(coords[1]),
					Integer.parseInt(coords[2]) + 0.5);
		} else {
			String key = move.destination().replaceFirst("^(?:my |the )?(?:place|waypoint|mark) ", "");
			var person = find(owner, move.destination());
			var mark = ShadowCompanionStore.get(owner).places().find(key);
			if (person != null && mark.isPresent() && key.equals(move.destination()) && person != owner) {
				orders.fail(owner, "There’s both a player and a mark named " + key + ". Say “to waypoint " + key + "” for the mark.");
				return;
			}
			if (person != null) {
				target = person.level();
				destination = person.position();
			} else if (mark.isPresent()) {
				var place = mark.get();
				target = server.getLevel(ResourceKey.create(Registries.DIMENSION, Identifier.parse(place.dimension())));
				if (target == null) {
					orders.fail(owner, "The realm holding that mark is gone.");
					return;
				}
				destination = Vec3.atBottomCenterOf(place.position());
			} else {
				orders.fail(owner, "I can’t find a player or a mark called " + key + ".");
				return;
			}
		}
		List<ServerPlayer> group = new ArrayList<>();
		for (String name : move.subjects()) {
			var subject = find(owner, name);
			if (subject == null || !ready(subject) ||
					!SafeDestinationResolver.validatePreload(subject, target, destination, TravelKind.COMPANION).allowed()) {
				orders.fail(owner, "I can’t move " + name + " there. Check their name, tether and realm.");
				return;
			}
			if (!group.contains(subject)) group.add(subject);
		}
		var level = target;
		orders.loading = true;
		if (TravelChunkLoader.busy(owner.getUUID()) || !TravelChunkLoader.request(owner.getUUID(), target,
				BlockPos.containing(destination), "shadow_passage", (current, id) -> {
					var session = PrivateCompanionManager.session(id);
					if (session == null || session.orders != orders || current.getPlayerList().getPlayer(id) != owner) return;
					if (ShadowMagicState.blockedNow(owner, session.body)) {
						orders.fail(owner, ShadowBattleMemory.suppression(owner));
						return;
					}
					if (!ShadowOrders.privileged(owner) || !PrivateCompanionManager.eligible(owner) || !owner.isAlive()) {
						orders.fail(owner, "The passage closed before the crossing.");
						return;
					}
					List<Vec3> positions = new ArrayList<>();
					for (var subject : group) {
						if (!subject.isAlive() || subject.isRemoved() || PlayerPowers.get(subject).mindBody() != null || current.getPlayerList().getPlayer(subject.getUUID()) != subject) {
							orders.fail(owner, "I lost someone before the crossing. Everyone stayed behind.");
							return;
						}
						Vec3 spot = null;
						for (int i = 0; i < 25; i++) {
							// Visit the centre, the eight neighbours, then the outer ring.
						int k = LANDINGS[i];
							Vec3 candidate = destination.add(k % 5 - 2, 0, k / 5 - 2);
							if (!positions.contains(candidate) && SafeDestinationResolver.validate(
									subject, level, candidate, TravelKind.COMPANION).allowed()) {
								spot = candidate;
								break;
							}
						}
						if (spot == null) {
							orders.fail(owner, "No safe footing for all of you there. Give me clear ground.");
							return;
						}
						positions.add(spot);
					}
					for (int i = 0; i < group.size(); i++) {
						var subject = group.get(i);
						var spot = positions.get(i);
						if (!subject.teleportTo(level, spot.x, spot.y, spot.z, Set.of(),
								subject.getYRot(), subject.getXRot(), false)) {
							orders.fail(owner, "The passage closed after " + i + " crossings.");
							return;
						}
						subject.resetFallDistance();
						PowerFx.sound(level, spot, PowersSounds.RIFT_OPEN, 0.55F, 0.68F);
					}
					orders.loading = false;
					String first = group.getFirst() == owner ? "You’re" : group.getFirst().getScoreboardName() + " is";
					String others = group.size() == 1 ? "" : " The others crossed beside you.";
					if (group.size() > 1 && group.getFirst() != owner) others = " The others crossed alongside.";
					ShadowCompanionMessaging.replyPrivate(owner, first + " at "
							+ BlockPos.containing(positions.getFirst()).toShortString() + "." + others);
				}, (current, id) -> orders.fail(owner, "The far side didn’t open in time."))) {
			orders.fail(owner, "Another crossing is underway. Let it finish first.");
		} else if (orders.loading) ShadowCompanionMessaging.replyPrivate(owner, "Opening a path through the dark.");
	}

	private static boolean ready(ServerPlayer player) {
		return player.isAlive() && !player.isRemoved() && PlayerPowers.get(player).mindBody() == null
				&& !TravelChunkLoader.busy(player.getUUID());
	}

	private static ServerPlayer find(ServerPlayer owner, String name) {
		if (name.matches("here|me|my (?:side|location|position)")) return owner;
		for (var player : owner.level().getServer().getPlayerList().getPlayers()) {
			if (player.getScoreboardName().equalsIgnoreCase(name)) return player;
		}
		return null;
	}
}
