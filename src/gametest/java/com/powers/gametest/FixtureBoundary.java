package com.powers.gametest;

import net.minecraft.gametest.framework.GameTestBatch;
import net.minecraft.gametest.framework.GameTestBatchListener;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Entity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** The vanilla embedded players otherwise stay connected and keep every previous arena ticking. */
public final class FixtureBoundary implements GameTestBatchListener {
	private final MinecraftServer server;
	private final Set<UUID> existing = new HashSet<>();

	public FixtureBoundary(MinecraftServer server) {
		this.server = server;
	}

	@Override
	public void testBatchStarting(GameTestBatch batch) {
		existing.clear();
		for (var level : server.getAllLevels()) {
			for (var entity : level.getAllEntities()) existing.add(entity.getUUID());
		}
	}

	@Override
	public void testBatchFinished(GameTestBatch batch) {
		var players = server.getPlayerList();
		for (var player : List.copyOf(players.getPlayers())) {
			if (!existing.contains(player.getUUID())) players.remove(player);
		}
		var leftovers = new ArrayList<Entity>();
		for (var level : server.getAllLevels()) {
			for (var entity : level.getAllEntities()) {
				if (!existing.contains(entity.getUUID())) leftovers.add(entity);
			}
		}
		leftovers.forEach(Entity::discard);
		// Expiring fields can otherwise change potency and duration in an adjacent arena.
		com.powers.magic.runtime.MagicRuntime.global().clearAll();
	}
}
