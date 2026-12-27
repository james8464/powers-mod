package com.powers.realm;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;

import java.util.HashSet;

/** Exercises the production one-time settlement path on a loaded road in the test arena. */
public final class KingdomPostChecks {
	private KingdomPostChecks() {}

	public static void verify(GameTestHelper h) {
		var ids = new HashSet<String>();
		var occupied = new HashSet<BlockPos>();
		for (var post : KingdomDefenderPosts.posts()) {
			com.powers.realm.worldgen.KingdomRoadChecks.check(h, post.feet(), post.kingdom(), post.guard());
			h.assertTrue(ids.add(post.id()) && occupied.add(post.feet()), "Duplicate post " + post.id());
		}
		h.assertTrue(ids.size() == 16 * ColourKingdom.ALL.size(), "Missing gate or market posts");
		var level = h.getLevel();
		var progress = new RealmLandmarkSavedData();
		for (boolean guard : new boolean[]{true, false}) {
			var pos = h.absolutePos(new BlockPos(guard ? 2 : 6, 3, 7));
			var post = new KingdomDefenderPosts.Post(ColourKingdom.RED, pos, guard, "test_" + guard);
			level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
			level.setBlockAndUpdate(pos.above(), Blocks.STONE.defaultBlockState());
			h.assertFalse(KingdomDefenderPosts.settle(level, post, progress), "Spawned inside a wall");
			level.setBlockAndUpdate(pos.above(), Blocks.AIR.defaultBlockState());
			h.assertTrue(KingdomDefenderPosts.settle(level, post, progress), "Failed to settle a clear watch post");
			h.assertFalse(KingdomDefenderPosts.settle(level, post, progress), "Watch post populated twice");
		}
		h.assertTrue(progress.completedCount() == 2, "Missing population markers");
	}
}
