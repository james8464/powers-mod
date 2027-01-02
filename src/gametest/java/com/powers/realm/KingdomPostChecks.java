package com.powers.realm;

import com.powers.PowersEntities;
import com.powers.entity.KingdomCitizen;
import com.powers.entity.KingdomDefender;
import com.powers.entity.KingdomMerchant;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.AABB;

import java.util.HashMap;
import java.util.HashSet;

/** Exercises the production one-time settlement path on a loaded road in the test arena. */
public final class KingdomPostChecks {
	private KingdomPostChecks() {}

	public static void verify(GameTestHelper h) {
		birchFold(h);
		var ids = new HashSet<String>();
		var occupied = new HashSet<BlockPos>();
		for (var post : KingdomDefenderPosts.posts()) {
			com.powers.realm.worldgen.KingdomRoadChecks.check(h, post.feet(), post.kingdom(), post.guard());
			h.assertTrue(ids.add(post.id()) && occupied.add(post.feet()), "Duplicate post " + post.id());
		}
		h.assertTrue(ids.size() == 16 * ColourKingdom.ALL.size() + 13, "Missing town or sentry posts");
		h.assertTrue(ids.contains("yellow_border_west") && ids.contains("yellow_border_east")
				&& ids.contains("yellow_border_map"), "Missing Yellow border watch");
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
		larkspur(h, progress, corner);
		h.assertTrue(ids.contains("canopy_float_west") && ids.contains("canopy_float_east"), "Missing river watch");
		var quay = new KingdomDefenderPosts.Post(ColourKingdom.GREEN, corner, true, "quay_test", true);
		h.assertTrue(KingdomDefenderPosts.settle(level, quay, progress), "A vacant copper socket rejected the river watch");
		var sentry = level.getEntitiesOfClass(KingdomDefender.class, new AABB(corner)).getFirst();
		h.assertTrue(sentry.kingdom() == ColourKingdom.GREEN && sentry.getHomePosition().equals(corner)
				&& sentry.getHomeRadius() == 6 && sentry.isPersistenceRequired()
				&& sentry.getMainHandItem().is(Items.TRIDENT) && sentry.getOffhandItem().isEmpty()
				&& sentry.getDropChances().byEquipment(EquipmentSlot.MAINHAND) == 0, "Incorrect river watch");
		sentry.discard();
		h.assertFalse(KingdomDefenderPosts.settle(level, quay, progress), "Quay sentry duplicated");
		h.assertTrue(ids.contains("irisfall_fault_west") && ids.contains("irisfall_fault_east"), "Missing fault watch");
		for (boolean sentryPost : new boolean[]{false, true}) {
			var post = new KingdomDefenderPosts.Post(ColourKingdom.VIOLET, corner, true, "violet_test_" + sentryPost, sentryPost);
			h.assertTrue(KingdomDefenderPosts.settle(level, post, progress), "Violet guard missing");
			var guard = level.getEntitiesOfClass(KingdomDefender.class, new AABB(corner)).getFirst();
			var shield = guard.getOffhandItem();
			if (sentryPost) {
				h.assertTrue(shield.is(Items.SHIELD) && shield.get(DataComponents.BASE_COLOR) == DyeColor.MAGENTA
						&& guard.getDropChances().byEquipment(EquipmentSlot.OFFHAND) == 0, "Fault watch lost its shield");
			} else h.assertTrue(shield.isEmpty(), "Ordinary Violet patrol gained a shield");
			guard.discard();
			h.assertFalse(KingdomDefenderPosts.settle(level, post, progress), "Violet guard duplicated");
		}
	}

	private static void birchFold(GameTestHelper h) {
		var level = h.getLevel();
		var gate = h.absolutePos(new BlockPos(4,3,6));
		var area = new AABB(gate.offset(-3,0,-5)).expandTowards(6,1,5);
		var progress = new RealmLandmarkSavedData();
		var before = new HashMap<BlockPos,BlockState>();
		try {
			for (int x=-3;x<=3;x++) for (int z=-5;z<=0;z++) {
				var p = gate.offset(x,0,z);
				before.put(p.below(),level.getBlockState(p.below()));
				before.put(p,level.getBlockState(p));
				level.setBlock(p.below(),Blocks.GRASS_BLOCK.defaultBlockState(),2);
				if (Math.abs(x)==3 || z==-5 || z==0) level.setBlock(p,Blocks.BIRCH_FENCE.defaultBlockState(),2);
			}
			level.setBlock(gate.offset(0,-1,-4),Blocks.WATER_CAULDRON.defaultBlockState(),2);
			level.setBlock(gate.offset(-1,-1,-4),Blocks.HAY_BLOCK.defaultBlockState(),2);
			var shut = Blocks.BIRCH_FENCE_GATE.defaultBlockState();
			level.setBlock(gate,shut.setValue(BlockStateProperties.OPEN,true),2);
			h.assertTrue(KingdomDefenderPosts.pigs(level,progress,gate,2)==0,"Pigs arrived through an open gate");
			level.setBlock(gate,shut,2);
			level.setBlock(gate.west(),Blocks.AIR.defaultBlockState(),2);
			h.assertTrue(KingdomDefenderPosts.pigs(level,progress,gate,2)==0,"Broken birch rail accepted");
			level.setBlock(gate.west(),Blocks.BIRCH_FENCE.defaultBlockState(),2);
			h.assertTrue(KingdomDefenderPosts.pigs(level,progress,gate,1)==1 && progress.completedCount()==1,
					"Pig settlement ignored budget");
			h.assertTrue(KingdomDefenderPosts.pigs(level,progress,gate,2)==1 && progress.completedCount()==2,
					"Missing second permanent pig");
			var pigs = level.getEntitiesOfClass(Pig.class,area);
			h.assertTrue(pigs.size()==2 && pigs.stream().allMatch(Pig::isPersistenceRequired),"Wrong inhabitants");
			pigs.forEach(Pig::discard);
			h.assertTrue(KingdomDefenderPosts.pigs(level,progress,gate,2)==0,"Migrated pigs were replaced");
		} finally {
			level.getEntitiesOfClass(Pig.class,area).forEach(Pig::discard);
			before.forEach((pos,state)->level.setBlock(pos,state,2));
		}
	}

	private static void larkspur(GameTestHelper h, RealmLandmarkSavedData progress, BlockPos corner) {
		var level = h.getLevel();
		var post = new KingdomDefenderPosts.Post(ColourKingdom.YELLOW, corner, true, "larkspur_test", true);
		level.setBlockAndUpdate(corner.below(2), Blocks.STONE.defaultBlockState());
		h.assertFalse(KingdomDefenderPosts.settle(level, post, progress), "Founded a keep watch in an old chunk");
		level.setBlockAndUpdate(corner.below(2), Blocks.CUT_COPPER.waxed().exposed().defaultBlockState());
		h.assertTrue(KingdomDefenderPosts.settle(level, post, progress), "No watch at the restored footing");
		var guard = level.getEntitiesOfClass(KingdomDefender.class, new AABB(corner)).getFirst();
		h.assertTrue(guard.kingdom() == ColourKingdom.YELLOW && guard.getHomePosition().equals(corner)
				&& guard.getHomeRadius() == 6 && guard.isPersistenceRequired()
				&& guard.getMainHandItem().is(Items.GOLDEN_SWORD) && guard.getOffhandItem().isEmpty()
				&& guard.getDropChances().byEquipment(EquipmentSlot.MAINHAND) == 0, "Incorrect gate watch");
		guard.discard();
		h.assertFalse(KingdomDefenderPosts.settle(level, post, progress), "Gate watch duplicated");

		var door = corner.north(2);
		var scout = new KingdomPopulation.Home(ColourKingdom.YELLOW, corner, false, false,
				"neighbour_yellow_scout", 1, new KingdomPopulation.Workshop(door, Items.SPYGLASS, true));
		level.setBlockAndUpdate(corner.below(), Blocks.ANDESITE.defaultBlockState());
		level.setBlockAndUpdate(door.below(), Blocks.STONE_BRICKS.defaultBlockState());
		var lower = Blocks.SPRUCE_DOOR.defaultBlockState();
		level.setBlock(door, lower, 2);
		level.setBlock(door.above(), lower.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER), 2);
		h.assertFalse(KingdomPopulation.settle(level, scout, progress), "Scout founded without a market");
		level.setBlockAndUpdate(door.above(2), Blocks.STAINED_GLASS.yellow().defaultBlockState());
		h.assertTrue(KingdomPopulation.settle(level, scout, progress), "No scout at the market");
		var citizen = level.getEntitiesOfClass(KingdomCitizen.class, new AABB(corner)).getFirst();
		var out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, level.registryAccess());
		citizen.saveWithoutId(out);
		var copy = PowersEntities.KINGDOM_CITIZEN.create(level, EntitySpawnReason.LOAD);
		copy.load(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), out.buildResult()));
		h.assertTrue(copy.kingdom() == ColourKingdom.YELLOW && copy.getHomePosition().equals(corner)
				&& copy.isPersistenceRequired() && copy.getMainHandItem().is(Items.SPYGLASS)
				&& copy.getItemBySlot(EquipmentSlot.CHEST).is(Items.LEATHER_CHESTPLATE)
				&& copy.getDropChances().byEquipment(EquipmentSlot.CHEST) == 0, "Scout lost its kit on reload");
		citizen.discard();
		h.assertFalse(KingdomPopulation.settle(level, scout, progress), "Scout duplicated");
		h.assertTrue(progress.completedCount() == 5, "Missing Larkspur markers");
		level.setBlock(door.above(2), Blocks.AIR.defaultBlockState(), 2);
		level.setBlock(door.above(), Blocks.AIR.defaultBlockState(), 2);
		level.setBlock(door, Blocks.AIR.defaultBlockState(), 2);
		level.setBlock(door.below(), Blocks.AIR.defaultBlockState(), 2);
	}
}
