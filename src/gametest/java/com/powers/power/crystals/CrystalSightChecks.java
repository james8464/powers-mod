package com.powers.power.crystals;

import com.powers.power.PowerTargeting;
import com.powers.player.PlayerPowers;
import com.powers.protection.ConsentKind;
import net.minecraft.world.item.Items;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public final class CrystalSightChecks {
	private CrystalSightChecks() {}

	public static void checkConsent(GameTestHelper h, ServerPlayer p, ServerPlayer peer) {
		var data = PlayerPowers.get(peer);
		data.setConsent(ConsentKind.LOCATOR, false);
		h.assertTrue(CrystalSight.read(p, false) == null, "Lens ignored a locator opt-out");
		peer.setInvisible(true);
		h.assertTrue(CrystalSight.read(p, true) == null, "Revealed an unwilling player");
		data.setConsent(ConsentKind.LOCATOR, true);
		h.assertTrue(CrystalSight.read(p, true) == peer, "Consenting target stayed hidden");
		peer.setItemInHand(InteractionHand.OFF_HAND, Items.AMETHYST_SHARD.getDefaultInstance());
		h.assertTrue(CrystalSight.read(p, true) == null, "Amethyst in offhand did not block darkness");
		peer.setInvisible(false);
		h.assertTrue(CrystalSight.read(p, false) == null, "Amethyst in offhand did not block light");
		peer.setItemInHand(InteractionHand.OFF_HAND, net.minecraft.world.item.ItemStack.EMPTY);
		h.assertTrue(CrystalSight.read(p, false) == peer, "Sight did not recover");
	}

	public static void verify(GameTestHelper h, ServerPlayer player, Mob subject) {
		h.assertTrue(CrystalSight.read(player, false) == subject, "Life reading missed visible subject");
		subject.setTarget(null);
		h.assertTrue(CrystalSight.read(player, true) == null, "Darkness marked a non-pursuing subject");
		subject.setTarget(player);
		h.assertTrue(CrystalSight.read(player, true) == subject, "Missed attacker");
		subject.setTarget(null);
		subject.setInvisible(true);
		h.assertTrue(CrystalSight.read(player, true) == subject, "Missed hidden target");
		h.assertTrue(CrystalSight.read(player, false) == null, "Life reading exposed hidden target");
		player.setYRot(180);
		h.assertTrue(CrystalSight.read(player, true) == null, "Revealed a subject behind the glass");
		player.setYRot(0);
		h.setBlock(new BlockPos(3, 4, 4), Blocks.STONE);
		h.setBlock(new BlockPos(3, 5, 4), Blocks.STONE);
		h.assertTrue(CrystalSight.read(player, true) == null, "Leaked a hidden target through a wall");
		h.setBlock(new BlockPos(3, 4, 4), Blocks.AIR);
		h.setBlock(new BlockPos(3, 5, 4), Blocks.AIR);
		h.assertTrue(subject.isInvisible(), "Lens stripped a mob's concealment");
		subject.setInvisible(false);

		var shot = new LargeFireball(h.getLevel(), player, Vec3.ZERO, 1);
		shot.setPos(player.getEyePosition().add(0, -.4, 2));
		h.getLevel().addFreshEntity(shot);
		try {
			h.assertTrue(PowerTargeting.raycast(player, 16) instanceof EntityHitResult hit && hit.getEntity() == shot,
					"Deflection ray lost the fireball");
			h.assertTrue(CrystalSight.read(player, false) == subject, "Own fireball blocked a living-only ray");
			shot.setOwner(subject);
			h.assertTrue(CrystalSight.read(player, false) == null, "Shot of another caster was ignored");
		} finally {
			shot.discard();
		}
	}
}
