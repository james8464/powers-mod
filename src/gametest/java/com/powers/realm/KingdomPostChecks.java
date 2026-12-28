package com.powers.realm;

import com.powers.PowersEntities;
import com.powers.entity.KingdomCitizen;
import com.powers.entity.KingdomMerchant;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.AABB;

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
		var shop = h.absolutePos(new BlockPos(6, 3, 7));
		var vendor = level.getEntitiesOfClass(KingdomMerchant.class, new AABB(shop)).getFirst();
		h.assertTrue(vendor.kingdom() == ColourKingdom.RED && !vendor.getOffers().isEmpty()
						&& vendor.getVillagerData().profession().is(VillagerProfession.WEAPONSMITH),
				"Emberwatch merchant lost its stock or profession");

		var corner = h.absolutePos(new BlockPos(4, 3, 7));
		var home = new KingdomPopulation.Home(ColourKingdom.BLUE, corner, true, false, "citizen_test", 8);
		level.setBlockAndUpdate(corner.below(), Blocks.STONE.defaultBlockState());
		level.setBlockAndUpdate(corner, Blocks.STONE.defaultBlockState());
		h.assertFalse(KingdomPopulation.settle(level, home, progress), "Founded a household in a wall");
		level.setBlockAndUpdate(corner, Blocks.AIR.defaultBlockState());
		h.assertTrue(KingdomPopulation.settle(level, home, progress), "Empty address failed to settle");
		var citizen = level.getEntitiesOfClass(KingdomCitizen.class, new AABB(corner)).getFirst();
		var out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, level.registryAccess());
		citizen.saveWithoutId(out);
		var copy = PowersEntities.KINGDOM_CITIZEN.create(level, EntitySpawnReason.LOAD);
		copy.load(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), out.buildResult()));
		h.assertTrue(copy.kingdom() == ColourKingdom.BLUE && copy.getHomePosition().equals(corner)
						&& copy.getMainHandItem().is(KingdomPopulation.cargo(home)) && !copy.isPushable(),
				"Resident lost their skin, home, delivery or passability on reload");
		citizen.discard();
		h.assertFalse(KingdomPopulation.settle(level, home, progress), "Founded the same household twice");
		h.assertTrue(progress.completedCount() == 3, "Missing population markers");
	}
}
