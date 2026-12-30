package com.powers.spell;

import com.powers.gametest.LastBellGameTests;
import com.powers.power.state.MagicShieldManager;
import com.powers.power.rites.Rite;
import com.powers.power.rites.RiteCasting;
import com.powers.power.rites.ScarMemory;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** The same floor and focus must survive the channel. Wards counter the pull without paying damage. */
@SuppressWarnings("removal")
public final class FallingOrbitGameTests {
	@GameTest
	public void anchorRejectsCatalystSwitchesAndRetargeting(GameTestHelper helper) {
		var caster = com.powers.gametest.RiteTestPilot.survival(helper);
		var pos = new BlockPos(3, 1, 3);
		helper.setBlock(pos, Blocks.LODESTONE);
		helper.setBlock(pos.east(), Blocks.LODESTONE);
		var start = Vec3.atCenterOf(helper.absolutePos(pos)).add(0, 1, 0);
		caster.snapTo(start, 0, 90);
		caster.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.COMPASS));
		var spell = SpellRegistry.defaults().forTexture("book_grimoire_deep").spells().getFirst();
		var locked = SpellEffects.acquireTarget(caster, spell);
		helper.assertTrue(locked.focus() == Rite.LODESTONE, "Wrong focus");
		helper.assertFalse(locked.unlocked(caster), "Focus bypassed the rank gate");
		caster.setItemInHand(InteractionHand.MAIN_HAND, com.powers.PowersWeapons.weapon("lycanbane").getDefaultInstance());
		caster.addTag(com.powers.player.SkillSystem.DARKNESS_TAG);
		var dark = com.powers.item.artifact.ArtifactAlignment.DARKNESS;
		var anchor = SpellCastingManager.registry().forTexture("book_grimoire_deep").spells().getFirst();
		helper.assertTrue(com.powers.item.ArtifactWeaponManager.select(caster, dark, "spell/dimensional_anchor", -1),
				"First infection cannot equip anchor");
		try {
			helper.assertFalse(SpellEffects.execute(caster, anchor, locked), "Book inherited blade permission");
			helper.assertTrue(SpellEffects.execute(caster, anchor, locked, true), "Blade lost catalyst permission");
		} finally {
			RiteCasting.clear(caster.getUUID());
			caster.removeTag(com.powers.player.SkillSystem.DARKNESS_TAG);
			caster.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
		}
		caster.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
		helper.assertTrue(SpellEffects.maintainsFocus(caster, spell, locked), "Initial focus was lost");
		caster.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.ECHO_SHARD));
		helper.assertFalse(SpellEffects.maintainsFocus(caster, spell, locked), "Lost focus went unnoticed");
		helper.assertFalse(SpellEffects.execute(caster, spell, locked), "Catalyst switched during channel");
		caster.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.COMPASS));
		caster.setPos(start.add(1, 0, 0));
		helper.assertFalse(SpellEffects.maintainsFocus(caster, spell, locked), "Switched anchors");
		helper.assertFalse(SpellEffects.execute(caster, spell, locked), "Retargeted during channel");
		caster.setPos(start);
		try {
			helper.assertTrue(SpellEffects.execute(caster, spell, locked), "Magnetism failed");
		} finally {
			RiteCasting.clear(caster.getUUID());
		}
		var wild = SpellRegistry.defaults().forTexture("book_grimoire_wild").spells();
		try {
			caster.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.BELL));
			var hearth = wild.getLast();
			var wrong = SpellEffects.acquireTarget(caster, hearth);
			helper.assertFalse(SpellEffects.maintainsFocus(caster, hearth, wrong), "A lodestone became a bell");
			helper.setBlock(pos.below(), Blocks.STONE);
			helper.setBlock(pos, Blocks.BELL);
			var bell = SpellEffects.acquireTarget(caster, hearth);
			helper.assertTrue(bell.focus() == Rite.REFUGE && SpellEffects.maintainsFocus(caster, hearth, bell)
					&& SpellEffects.execute(caster, hearth, bell), "Bell focus failed");
			RiteCasting.clear(caster.getUUID());
			caster.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.ECHO_SHARD));
			// Cast above the test structure so its barrier roof cannot intercept the ray.
			var amethyst = helper.absolutePos(pos).atY(104);
			caster.level().setBlockAndUpdate(amethyst, Blocks.AMETHYST_BLOCK.defaultBlockState());
			caster.setPos(Vec3.atCenterOf(amethyst).add(0, 9, 0));
			var echo = SpellEffects.acquireTarget(caster, spell);
			helper.assertTrue(echo.focus() == Rite.SILENCE && amethyst.equals(echo.blockPos()), "Wrong site " + echo);
			helper.assertTrue(SpellEffects.maintainsFocus(caster, spell, echo), "Echo shard lost its lock");
			helper.assertTrue(SpellEffects.execute(caster, spell, echo), "Echo shard focus failed");
			RiteCasting.clear(caster.getUUID());
			caster.setPos(start);
			caster.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.MOSS_BLOCK));
			helper.setBlock(pos, Blocks.AIR);
			ScarMemory.record(caster.level(), helper.absolutePos(pos), Blocks.DIRT.defaultBlockState());
			var tending = wild.get(1);
			var moss = SpellEffects.acquireTarget(caster, tending);
			helper.assertTrue(moss.focus() == Rite.RECLAIM && SpellEffects.execute(caster, tending, moss)
					&& helper.getBlockState(pos).is(Blocks.DIRT), "Moss did not restore the soil");
		} finally {
			RiteCasting.clear(caster.getUUID());
		}
		helper.succeed();
	}

	@GameTest
	public void fallingOrbitLocksFocusAndDistinguishesWardsAndArchers(GameTestHelper helper) {
		var level = helper.getLevel();
		var caster = helper.makeMockServerPlayerInLevel();
		var pos = new BlockPos(3, 1, 3);
		helper.setBlock(pos, Blocks.STONE);
		var floor = helper.absolutePos(pos);
		caster.setPos(Vec3.atCenterOf(floor).add(0, 1, 0));
		caster.setXRot(90);
		caster.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.ENDER_PEARL));
		var spell = SpellRegistry.defaults().forTexture("book_grimoire_deep").spells().getFirst();
		var aim = SpellEffects.acquireTarget(caster, spell);
		helper.assertTrue(FallingOrbit.selected(spell, aim) && floor.equals(aim.blockPos()), "No locked orbit");
		caster.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
		helper.assertFalse(SpellEffects.execute(caster, spell, aim), "Missing catalyst bypassed channel");
		caster.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.ENDER_PEARL));
		helper.assertTrue(SpellEffects.execute(caster, spell, aim), "Legal orbit failed");
		var skeleton = helper.spawn(EntityTypes.SKELETON, pos.offset(2, 1, 0));
		var warded = helper.spawn(EntityTypes.ZOMBIE, pos.offset(-2, 1, 0));
		var cow = helper.spawn(EntityTypes.COW, pos.offset(0, 1, 2));
		var arrow = helper.spawn(EntityTypes.ARROW, pos.offset(1, 1, 1));
		var friendly = helper.spawn(EntityTypes.ARROW, pos.offset(1, 1, -1));
		arrow.setOwner(skeleton);
		friendly.setOwner(caster);
		var speed = new Vec3(.6, 0, 0);
		arrow.setDeltaMovement(speed);
		friendly.setDeltaMovement(speed);
		var held = LastBellGameTests.pausedArrow(helper, skeleton, Vec3.atCenterOf(floor).add(-1, 1.9, 1));
		var flight = held.getDeltaMovement();
		MagicShieldManager.global().raise(warded.getUUID(), 40, Long.MAX_VALUE);
		try {
			var orbit = FallingOrbit.active(caster.getUUID());
			orbit.pulse(caster, false);
			helper.assertTrue(skeleton.getDeltaMovement().lengthSqr() > .01, "Hostile mob escaped pull");
			helper.assertTrue(warded.getDeltaMovement().equals(Vec3.ZERO) && cow.getDeltaMovement().equals(Vec3.ZERO),
					"Ward or passive animal dragged");
			helper.assertTrue(friendly.getDeltaMovement().equals(speed) && !arrow.getDeltaMovement().equals(speed),
					"Wrong projectile allegiance");
			helper.assertTrue(held.getDeltaMovement().equals(flight), "Orbit pulled a suspended arrow");
			orbit.pulse(caster, true);
			helper.assertTrue(arrow.getDeltaMovement().y < 0 && arrow.getOwner() == skeleton, "Shot stolen or relaunched");
			helper.assertTrue(held.getDeltaMovement().equals(flight), "Orbit dropped a suspended arrow");
		} finally {
			MagicShieldManager.global().remove(warded.getUUID());
			SpellCastingManager.clear(caster);
		}
		helper.assertTrue(FallingOrbit.active(caster.getUUID()) == null, "Orbit leaked");
		caster.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.NETHER_STAR));
		var locked = SpellEffects.acquireTarget(caster, spell);
		helper.assertTrue(locked.singularity() && floor.equals(locked.blockPos()), "Star did not lock the floor");
		helper.assertFalse(SpellEffects.execute(caster, spell, aim), "Substitution upgraded an orbit into a singularity");
		caster.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.ENDER_PEARL));
		helper.assertFalse(SpellEffects.execute(caster, spell, locked), "Missing star allowed destructive cast");
		caster.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.NETHER_STAR));
		caster.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
		try {
			helper.assertTrue(SpellEffects.execute(caster, spell, locked), "Grimoire failed to open the singularity");
			helper.assertFalse(SpellEffects.execute(caster, spell, locked), "Duplicate star released the singularity");
		} finally {
			var server = caster.level().getServer();
			for (var well : com.powers.power.rites.HorizonSavedData.get(server).wells()) {
				if (well.caster().equals(caster.getUUID())) com.powers.power.rites.OrbitArts.dismiss(server, well.id());
			}
		}
		helper.succeed();
	}
}
