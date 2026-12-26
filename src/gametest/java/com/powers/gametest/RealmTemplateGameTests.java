package com.powers.gametest;

import com.powers.realm.RealmLandmarkTemplates;
import com.powers.PowersEntities;
import com.powers.PowersMod;
import com.powers.mind.BodyProxyKind;
import com.powers.mind.BodyProxyManager;
import com.powers.power.crystals.CrystalPowerRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;

/** Checks the packaged NBT through Minecraft's own template reader. */
public final class RealmTemplateGameTests {
	@GameTest
	@SuppressWarnings("removal")
	public void realmReturnDoesNotRecallAnUnrelatedPartyAtTheSameEntrance(GameTestHelper helper) {
		var first = helper.makeMockServerPlayerInLevel();
		var neighbour = helper.makeMockServerPlayerInLevel();
		var origin = helper.absolutePos(new BlockPos(2, 2, 2));
		first.setPos(origin.getX() + .5, origin.getY(), origin.getZ() + .5);
		neighbour.setPos(origin.getX() + 1.5, origin.getY(), origin.getZ() + .5);
		helper.assertTrue(BodyProxyManager.start(first, BodyProxyKind.REALM)
				&& BodyProxyManager.start(neighbour, BodyProxyKind.REALM), "Could not separate parties");
		helper.runBeforeTestEnd(() -> {
			BodyProxyManager.finish(first);
			BodyProxyManager.finish(neighbour);
		});
		helper.assertTrue(com.powers.power.travel.TravelCohort.capture(helper.getLevel(), first, first)
				.companions().stream().anyMatch(member -> member.entity() == neighbour), "Neighbour not inside recall radius");
		helper.assertTrue(CrystalPowerRegistry.tryActivate(first, com.powers.PowersItems.LIGHT_CRYSTAL),
				"Could not return the first party");
		helper.assertFalse(BodyProxyManager.hasSession(first, BodyProxyKind.REALM), "First party never returned");
		helper.assertTrue(BodyProxyManager.hasSession(neighbour, BodyProxyKind.REALM), "First party pulled a stranger out");
		helper.succeed();
	}

	@GameTest
	public void realmCourtsAttackFirstVesselRegardlessOfInfection(GameTestHelper helper) {
		var vessel = helper.spawn(PowersEntities.FIRST_VESSEL, new BlockPos(3, 2, 3));
		var dark = helper.spawn(PowersEntities.DARKNESS_CREATURE, new BlockPos(1, 2, 3));
		var light = helper.spawn(PowersEntities.RADIANT_SENTINEL, new BlockPos(5, 2, 3));
		for (boolean infected : new boolean[]{true, false}) {
			if (infected) vessel.addTag(com.powers.player.SkillSystem.DARKNESS_TAG);
			else vessel.removeTag(com.powers.player.SkillSystem.DARKNESS_TAG);
			helper.assertTrue(dark.canAttack(vessel), "The infection hid the Vessel from Darkness");
			helper.assertTrue(light.canAttack(vessel), "The light accepted the Vessel as an ally");
		}
		helper.succeed();
	}

	@GameTest
	public void realmMiddleworldRejectsLethalDamageAndGuards(GameTestHelper helper) {
		var key = ResourceKey.create(Registries.DIMENSION, PowersMod.id("middleworld"));
		var level = helper.getLevel().getServer().getLevel(key);
		helper.assertTrue(level != null, "Missing Middleworld");
		var villager = EntityTypes.VILLAGER.create(level, EntitySpawnReason.EVENT);
		var dark = PowersEntities.DARKNESS_CREATURE.create(level, EntitySpawnReason.EVENT);
		helper.assertTrue(villager != null && dark != null, "Missing encounter entities");
		float health = villager.getHealth();
		for (var damage : java.util.List.of(level.damageSources().fellOutOfWorld(),
				level.damageSources().generic(), level.damageSources().mobAttack(dark),
				level.damageSources().genericKill(), com.powers.power.PowerDamage.source(dark),
				com.powers.power.PowerDamage.celestialRuin(level))) {
			helper.assertFalse(villager.hurtServer(level, damage, 1000), "Middleworld allowed damage");
			helper.assertTrue(villager.getHealth() == health, "Lost health inside Middleworld");
		}
		villager.kill(level);
		helper.assertTrue(villager.isAlive(), "Command kill hurt a villager");
		var item = new net.minecraft.world.entity.item.ItemEntity(level, 8, 65, 8,
				net.minecraft.world.item.Items.STICK.getDefaultInstance());
		helper.assertFalse(item.hurtServer(level, level.damageSources().lava(), 1000),
				"Lava destroyed an item");
		helper.assertFalse(dark.canAttack(villager), "A summoned guardian still attacks villagers");
		helper.assertFalse(com.powers.protection.PowerProtection.mayAffectBlock(level,
				new BlockPos(8, 64, -108)), "A spell could destroy the journal");
		helper.assertFalse(com.powers.realm.MiddleworldOutpostManager.protects(helper.getLevel()),
				"Protection escaped the Middleworld");
		helper.succeed();
	}

	@GameTest(maxTicks = 160)
	@SuppressWarnings("removal")
	public void realmArchivePlacesOneJournalAndOneVisitorsCopy(GameTestHelper helper) {
		var key = ResourceKey.create(Registries.DIMENSION, PowersMod.id("middleworld"));
		var level = helper.getLevel().getServer().getLevel(key);
		helper.assertTrue(level != null, "Missing Middleworld");
		var player = helper.makeMockServerPlayerInLevel();
		player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
		var desk = new BlockPos(8, 65, -108);
		level.getChunkAt(desk);
		helper.assertTrue(level.getBlockState(desk.below()).is(Blocks.LODESTONE), "The altar floor did not generate");
		player.teleportTo(level, 8.5, 65, -105.5, java.util.Set.of(), 180, 0, false);
		GameTestClock.atNormalServerRate(helper, 130);
		helper.startSequence()
				.thenWaitUntil(() -> helper.assertTrue(level.getBlockState(desk).is(Blocks.LECTERN),
						"The altar did not receive a lectern"))
				.thenIdle(25)
				.thenExecute(() -> {
					helper.assertTrue(level.getBlockState(desk).getValue(net.minecraft.world.level.block.LecternBlock.HAS_BOOK),
							"The lectern has no original");
					long copies = player.getInventory().getNonEquipmentItems().stream()
							.map(item -> item.get(net.minecraft.core.component.DataComponents.WRITTEN_BOOK_CONTENT))
							.filter(book -> book != null && book.title().raw().equals("The Eighth Shadow")).count();
					helper.assertTrue(copies == 1, "Expected one journal after two visits, found " + copies);
					float before = player.getHealth();
					player.kill(level);
					helper.assertTrue(player.isAlive() && player.getHealth() == before, "The sanctuary lost its reader");
				})
				.thenSucceed();
	}

	@GameTest
	public void everyRealmLandmarkPieceHasVolume(GameTestHelper helper) {
		var templates = helper.getLevel().getStructureTemplateManager();
		var settings = new StructurePlaceSettings();
		int count = 0;
		for (String alignment : java.util.List.of("light", "dark")) {
			for (int index = 1; index <= 6; index++) {
				var pieces = RealmLandmarkTemplates.pieces(alignment + "_memory_" + index);
				helper.assertFalse(pieces.isEmpty(), "Missing landmark " + alignment + index);
				int chests = 0;
				for (var piece : pieces) {
					var template = templates.get(piece.template()).orElseThrow();
					var size = template.getSize();
					helper.assertTrue(template.filterBlocks(BlockPos.ZERO, settings, Blocks.AIR).isEmpty(),
							"Landmark palette resolved to air in " + piece.template());
					chests += template.filterBlocks(BlockPos.ZERO, settings, Blocks.CHEST).size();
					helper.assertTrue(size.getX() > 0 && size.getY() > 0 && size.getZ() > 0
							&& size.getX() * size.getY() * size.getZ() >= piece.blocks(),
							"Invalid template volume for " + piece.template());
					count++;
				}
				helper.assertTrue(chests == 1, "Missing or duplicate chest in " + alignment + index);
			}
		}
		helper.assertTrue(count == 413, "Expected all 413 landmark pieces");
		helper.succeed();
	}
}
