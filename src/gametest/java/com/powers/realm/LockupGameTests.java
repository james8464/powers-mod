package com.powers.realm;

import com.powers.PowersMod;
import com.powers.gametest.RiteTestPilot;
import com.powers.player.PlayerPowers;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Set;

import static com.powers.realm.Lockup.DESK;
import static com.powers.realm.Lockup.EAST;
import static com.powers.realm.Lockup.MAP;
import static com.powers.realm.Lockup.TARGET;
import static com.powers.realm.Lockup.WEST;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

public final class LockupGameTests {
	@GameTest(maxTicks = 300)
	public void twoPrisonersOneTarget(GameTestHelper h) {
		var level = h.getLevel().getServer().getLevel(ResourceKey.create(Registries.DIMENSION, PowersMod.id("middleworld")));
		var cuff = Blocks.CUT_COPPER.waxed().exposed();
		h.assertTrue(level != null && level.getBlockState(WEST).is(cuff) && level.getBlockState(EAST).is(cuff)
				&& level.getBlockState(DESK).is(Blocks.LECTERN) && level.getBlockState(TARGET).is(Blocks.TARGET)
				&& level.getBlockState(MAP).is(Blocks.CARTOGRAPHY_TABLE), "Missing lockup or muster table");
		var a = RiteTestPilot.survival(h);
		var b = RiteTestPilot.survival(h);
		for (var p : List.of(a, b)) p.getInventory().setSelectedSlot(8);
		inspect(a, level, WEST);
		inspect(a, level, WEST);
		inspect(b, level, EAST);
		inspect(a, level, DESK);
		h.assertFalse(log(a).contains(Lockup.READY) || log(b).contains(Lockup.READY),
				"Repeated or shared statement completed the pair");
		inspect(a, level, EAST);
		inspect(a, level, DESK);
		inspect(a, level, DESK);
		var bag = a.getInventory();
		h.assertTrue(log(a).containsAll(List.of(Lockup.FIRST, Lockup.SECOND, Lockup.READY))
				&& bag.countItem(Items.STICK) == 4 && bag.countItem(Items.STRING) == 3
				&& bag.countItem(Items.FLINT) == 1 && bag.countItem(Items.FEATHER) == 1, "Missing or duplicated kit");
		inspect(b, level, DESK);
		h.assertFalse(log(b).contains(Lockup.READY), "Shared desk unlocked the second visitor");

		// Both archers reach the same target. The block's redstone pulse is never proof of ownership.
		stand(a, level, DESK.east(2).south());
		fire(h, b);
		h.assertTrue(level.getBlockState(TARGET).getValue(BlockStateProperties.POWER) > 0
				&& !log(a).contains(Lockup.FREED) && !log(b).contains(Lockup.FREED), "Another bow opened the lock");
		inspect(b, level, MAP);
		stand(a, level, DESK.east(2));
		a.setItemInHand(OFF_HAND, Items.AMETHYST_SHARD.getDefaultInstance());
		fire(h, a);
		a.setItemInHand(OFF_HAND, ItemStack.EMPTY);
		stand(a, level, DESK.east(4));
		fire(h, a);
		h.assertFalse(log(a).contains(Lockup.FREED) || log(b).contains(Lockup.HOME), "Suppression or firing line bypass");
		stand(a, level, DESK.east(2));
		fire(h, a);
		h.assertTrue(log(a).contains(Lockup.FREED) && !log(a).contains(Lockup.HOME)
				&& !log(b).contains(Lockup.FREED), "A real west-face hit did not free only the shooter's pair");
		inspect(a, level, MAP);
		var returned = List.copyOf(log(a));
		var speed = a.getEffect(MobEffects.SPEED);
		h.assertTrue(speed != null && speed.getDuration() == 2400 && speed.getAmplifier() == 0
				&& !b.hasEffect(MobEffects.SPEED), "Missing or shared camp reward");
		a.removeEffect(MobEffects.SPEED);
		inspect(a, level, MAP);
		h.assertTrue(returned.contains(Lockup.HOME) && returned.equals(log(a)) && !a.hasEffect(MobEffects.SPEED)
				&& !log(b).contains(Lockup.HOME),
				"Missing, repeated or shared homecoming");
		inspect(b, level, WEST);
		inspect(b, level, DESK);
		fire(h, b);
		h.assertTrue(log(b).contains(Lockup.FREED), "Reverse order or previously used target locked out another archer");
		h.succeed();
	}

	private static List<String> log(ServerPlayer p) { return PlayerPowers.get(p).realmMemories(); }

	private static void stand(ServerPlayer p, ServerLevel level, BlockPos feet) {
		level.getBlockState(feet);
		p.teleportTo(level, feet.getX()+.5, feet.getY(), feet.getZ()+.5, Set.of(), -90, 0, false);
		p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		p.setOnGround(true);
	}

	private static void inspect(ServerPlayer p, ServerLevel level, BlockPos pos) {
		var side = pos.equals(DESK) ? Direction.EAST : Direction.SOUTH;
		stand(p, level, pos.relative(side, 2));
		p.setItemInHand(MAIN_HAND, pos.equals(WEST) || pos.equals(EAST) ? Items.BRUSH.getDefaultInstance() : ItemStack.EMPTY);
		var point = Vec3.atCenterOf(pos).add(.5 * side.getStepX(), 0, .5 * side.getStepZ());
		UseBlockCallback.EVENT.invoker().interact(p, level, MAIN_HAND, new BlockHitResult(point, side, pos, false));
	}

	private static void fire(GameTestHelper h, ServerPlayer p) {
		p.setItemInHand(MAIN_HAND, Items.BOW.getDefaultInstance());
		var arrow = new Arrow(EntityTypes.ARROW, p.level());
		arrow.setOwner(p);
		arrow.setPos(p.getEyePosition().add(.7, -.1, 0));
		arrow.setDeltaMovement(2.65, .12, 0);
		h.assertTrue(p.level().addFreshEntity(arrow), "Could not launch the arrow");
		try {
			for (int i = 0; i < 7 && !arrow.isRemoved(); i++) arrow.tick();
		} finally {
			arrow.discard();
		}
	}
}
