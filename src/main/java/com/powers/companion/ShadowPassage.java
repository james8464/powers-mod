package com.powers.companion;

import com.powers.PowersSounds;
import com.powers.fx.PowerFx;
import com.powers.player.PlayerPowers;
import com.powers.power.travel.SafeDestinationResolver;
import com.powers.power.travel.TravelChunkLoader;
import com.powers.power.travel.TravelKind;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/** Resolve exact online names, load one destination, then recheck the entire group before moving anyone. */
record ShadowPassage(List<String> subjects, String destination) {
	private static final Pattern MOVE = Pattern.compile(
			"^(?:teleport|tp|take|bring|pull|summon|warp|move|carry|transport|send|put|get) (.+?) (?:back )?(?:(?:over )?(?:to|at|next to|beside) )?(?:the )?(?:coordinates? |coords? |position )?(here|me|my (?:side|location|position)|[a-z0-9_]{1,16}|-?\\d{1,8}(?:,? +-?\\d{1,8}){2})(?: (?:using|through|with|via) (?:the |your )?darkness)?$");

	static ShadowPassage parse(String text) {
		var move = MOVE.matcher(text);
		if (!move.matches()) return null;
		if (!text.matches("^(?:teleport|warp|tp) .*") && !text.contains(" to ") && !text.contains(" at ")
				&& !text.contains(" beside ") && !text.endsWith(" here")) return null;
		var people = List.of(move.group(1).replaceFirst("^(?:players? |both )", "").split(", *(?:and )?| and "));
		if (people.size() > 8 || people.stream().anyMatch(name -> !name.matches("[a-z0-9_]{1,16}"))) return null;
		return new ShadowPassage(people, move.group(2).replace(",", ""));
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
			var person = find(owner, move.destination());
			if (person == null) {
				orders.fail(owner, "I don’t see " + move.destination() + " online.");
				return;
			}
			target = person.level();
			destination = person.position();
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
							int k = (i + 12) % 25;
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
					ShadowCompanionMessaging.replyPrivate(owner, "Across the dark. " + String.join(", ", move.subjects())
							+ " reached " + BlockPos.containing(positions.getFirst()).toShortString() + ".");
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
