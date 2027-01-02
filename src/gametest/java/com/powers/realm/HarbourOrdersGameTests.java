package com.powers.realm;

import com.powers.PowersMod;
import com.powers.gametest.BossControlResponseGameTests;
import com.powers.gametest.RiteTestPilot;
import com.powers.player.PlayerPowers;
import com.powers.realm.HarbourOrders.Job;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Set;

import static com.powers.realm.HarbourOrders.BAKER;
import static com.powers.realm.HarbourOrders.forCargo;
import static com.powers.realm.HarbourOrders.use;

/** Two survival connections share the actual Coppercross docks, without replacing any blocks. */
public final class HarbourOrdersGameTests {
	@GameTest(maxTicks = 100)
	public void sixStopsKeepTwoCouriersSeparate(GameTestHelper h) {
		var middle = h.getLevel().getServer().getLevel(ResourceKey.create(Registries.DIMENSION, PowersMod.id("middleworld")));
		h.assertTrue(middle != null, "Missing Middleworld");
		var first = RiteTestPilot.survival(h);
		var second = RiteTestPilot.survival(h);
		var receipts = BossControlResponseGameTests.capture(first);
		var other = BossControlResponseGameTests.capture(second);
		var hand = InteractionHand.MAIN_HAND;
		h.assertTrue(forCargo(List.of(), ItemStack.EMPTY).isEmpty()
				&& forCargo(List.of(), new ItemStack(Items.BREAD)).isEmpty(), "Assigned unrelated cargo");
		var timber = forCargo(List.of(), new ItemStack(Items.BIRCH_LOG, 2));
		h.assertTrue(timber.contains("2 more") && timber.contains(Job.TIMBER.pos.toShortString()),
				"Log substitution missed the timber order");
		var logs = new ItemStack(Items.BIRCH_LOG, 2);
		h.assertTrue(forCargo(List.of(), logs, "Where do I deliver this parcel?").equals(timber)
				&& forCargo(List.of(), logs, "Who takes timber?").equals(timber), "Lost held cargo or shortfall");
		for (var job : Job.values()) {
			String goods = switch (job) {
				case GUARD -> "cookies";
				case HONEY -> "honey bottles";
				case TIMBER -> "planks";
				case COD -> "raw cod";
				case SAIL -> "white wool";
				case FLOWERS -> "orange tulips";
			};
			var wrong = job == Job.TIMBER ? new ItemStack(Items.COOKIE) : logs;
			var route = forCargo(List.of(), wrong, "Where do I take my " + goods + "?");
			h.assertTrue(route.contains(job.pos.toShortString()) && !route.contains("more")
					&& route.equals(forCargo(List.of(), ItemStack.EMPTY, "Who wants " + goods + "?")),
					"Held stack overrode named delivery " + job);
		}
		var hoist = new BlockPos(1013, 71, -4555);
		visit(h, middle, first, hoist.south(2).below());
		h.assertTrue(middle.getBlockState(hoist).is(Blocks.LEVER)
				&& middle.getBlockState(hoist.north()).is(Blocks.REDSTONE_LAMP), "Missing dock signal");
		var grip = new BlockHitResult(Vec3.atCenterOf(hoist), Direction.SOUTH, hoist, false);
		middle.getBlockState(hoist).useWithoutItem(middle, first, grip);
		h.assertTrue(middle.getBlockState(hoist.north()).getValue(net.minecraft.world.level.block.RedstoneLampBlock.LIT), "Dark signal");
		middle.getBlockState(hoist).useWithoutItem(middle, first, grip);
		h.assertTrue(middle.getBlockState(new BlockPos(1018,70,-4553)).is(Blocks.CARTOGRAPHY_TABLE), "Missing tally office");
		for (int x=1009;x<=1010;x++) for (int z=-4558;z<=-4550;z++) {
			var step=new BlockPos(x,70,z);
			h.assertTrue(middle.getBlockState(step).isAir() && middle.getBlockState(step.above()).isAir(), "Blocked loading lane "+step);
		}
		visit(h, middle, first, BAKER.south().below());
		h.assertTrue(middle.getBlockState(BAKER).is(Blocks.BELL), "Missing baker's bell");
		first.getInventory().setSelectedSlot(0);
		first.setItemInHand(hand, new ItemStack(Items.BRUSH));
		h.assertFalse(use(first, Job.GUARD.pos), "A brush reached a distant counter");
		fillEmptySlots(first);
		h.assertTrue(click(first, BAKER, hand) == InteractionResult.SUCCESS &&
				receipts.stream().anyMatch(m -> m.content().getString().contains("Free 1 inventory slot"))
				&& first.getInventory().countItem(Items.COOKIE) == 0, "Full inventory lost the baker’s parcel");
		first.getInventory().setItem(1, ItemStack.EMPTY);
		h.assertTrue(click(first, BAKER, hand) == InteractionResult.SUCCESS && use(first, BAKER),
				"Baker failed to answer the brush");
		h.assertTrue(first.getInventory().countItem(Items.COOKIE) == 4, "Repeated pickup changed the parcel");
		h.assertTrue(second.getInventory().countItem(Items.COOKIE) == 0, "Parcel leaked to a bystander");
		// Select the parcel the baker actually issued.
		for (int slot = 0; slot < 9; slot++) {
			if (first.getInventory().getItem(slot).is(Items.COOKIE)) first.getInventory().setSelectedSlot(slot);
		}
		h.assertTrue(first.getMainHandItem().is(Items.COOKIE), "Missing parcel in empty hotbar");
		var parcel = forCargo(PlayerPowers.get(first).realmMemories(), first.getMainHandItem());
		h.assertTrue(parcel.contains(Job.GUARD.pos.toShortString()) && !parcel.contains("more"),
				"Sent a full parcel back for more cookies");

		visit(h, middle, first, Job.GUARD.pos.north());
		visit(h, middle, second, Job.GUARD.pos.south());
		h.assertTrue(middle.getBlockState(Job.GUARD.pos).is(Job.GUARD.block), "Missing guard barrel");
		second.setItemInHand(hand, new ItemStack(Items.BREAD, 4));
		second.setShiftKeyDown(true);
		h.assertFalse(use(second, Job.GUARD.pos), "Wrong food accepted");
		h.assertTrue(second.getMainHandItem().getCount() == 4, "Wrong food consumed");
		first.setShiftKeyDown(false);
		h.assertFalse(use(first, Job.GUARD.pos), "An ordinary use donated the parcel");
		first.setShiftKeyDown(true);
		h.assertFalse(use(first, Job.GUARD.pos.west()), "A nearby counter accepted the parcel");
		h.assertTrue(click(first, Job.GUARD.pos, hand) == InteractionResult.SUCCESS
				&& has(first, Job.GUARD) && first.getMainHandItem().isEmpty(),
				"Guard did not take exactly four cookies");
		h.assertFalse(has(second, Job.GUARD), "Guard credited the wrong courier");

		// The second courier does honey first. The same barrel must still accept the first courier's order.
		deliver(h, middle, second, Job.HONEY);
		h.assertFalse(has(first, Job.HONEY), "Honey receipt crossed players");
		h.assertTrue(forCargo(PlayerPowers.get(second).realmMemories(), logs, "Who takes honey?")
				.contains("already made"), "A named order ignored the courier's receipt");
		for (var job : List.of(Job.COD, Job.TIMBER, Job.SAIL, Job.FLOWERS)) {
			h.assertTrue(first.getInventory().countItem(Items.SPYGLASS) == 0, "Reward issued before " + job);
			deliver(h, middle, first, job);
		}
		finishWithHoney(h, middle, first);
		for (var job : Job.values()) {
			h.assertTrue(has(first, job), "Missing receipt " + job);
			h.assertTrue(has(second, job) == (job == Job.HONEY), "Shared ledger at " + job);
		}
		h.assertTrue(first.getInventory().countItem(Items.SPYGLASS) == 1
				&& first.getInventory().getNonEquipmentItems().stream().anyMatch(stack ->
						stack.is(Items.SPYGLASS) && stack.get(DataComponents.CUSTOM_NAME) != null),
				"Expected a single named Harbourmaster's Glass after repeat visits");
		h.assertTrue(second.getInventory().countItem(Items.SPYGLASS) == 0, "Other player received the reward");
		h.assertTrue(receipts.stream().filter(m -> m.content().getString().contains("Coppercross 6/6")).count() == 1
				&& other.stream().noneMatch(m -> m.content().getString().contains("Coppercross 6/6")),
				"Completion receipt repeated or reached the wrong player");
		visit(h, middle, first, BAKER.south().below());
		first.getInventory().setSelectedSlot(0);
		h.assertTrue(use(first, BAKER) && first.getInventory().countItem(Items.COOKIE) == 0,
				"Returning to the bell gave a completed courier another parcel");
		h.succeed();
	}

	private static void fillEmptySlots(ServerPlayer player) {
		var inventory = player.getInventory();
		for (int i = 0; i < inventory.getNonEquipmentItems().size(); i++)
			if (inventory.getItem(i).isEmpty()) inventory.setItem(i, new ItemStack(Items.DIRT, 64));
	}

	private static void finishWithHoney(GameTestHelper h, ServerLevel level, ServerPlayer player) {
		var job = Job.HONEY;
		var hand = InteractionHand.MAIN_HAND;
		visit(h, level, player, job.pos.west());
		player.setShiftKeyDown(true);
		var inventory = player.getInventory();
		player.setItemInHand(hand, new ItemStack(job.item, job.count + 1));
		fillEmptySlots(player);
		// A single free slot holds the returned bottles, but there is no room for the glass.
		inventory.setItem(35, ItemStack.EMPTY);
		h.assertTrue(click(player, job.pos, hand) == InteractionResult.SUCCESS && !has(player, job)
				&& player.getMainHandItem().getCount() == job.count + 1
				&& inventory.countItem(Items.GLASS_BOTTLE) == 0 && inventory.countItem(Items.SPYGLASS) == 0,
				"Partial room for the final delivery charged the courier or lost a reward");
		// Paying exactly frees the selected slot. The bottles must fit in the remaining stack.
		player.setItemInHand(hand, new ItemStack(job.item, job.count));
		inventory.setItem(35, new ItemStack(Items.GLASS_BOTTLE, 64 - job.count));
		h.assertTrue(click(player, job.pos, hand) == InteractionResult.SUCCESS && has(player, job)
				&& inventory.countItem(Items.GLASS_BOTTLE) == 64 && inventory.countItem(Items.SPYGLASS) == 1,
				"The exact payment slot or bottle stack was not reused");
	}

	private static void deliver(GameTestHelper h, ServerLevel level, ServerPlayer player, Job job) {
		var feet = switch (job) {
			case HONEY, SAIL -> job.pos.west();
			default -> job.pos.south();
		};
		visit(h, level, player, feet);
		h.assertTrue(level.getBlockState(job.pos).is(job.block), "Missing " + job + " at " + job.pos);
		player.setShiftKeyDown(true);
		var goods = job == Job.TIMBER ? Items.OAK_PLANKS : job.item;
		var stack = new ItemStack(goods, job.count - 1);
		player.setItemInHand(InteractionHand.MAIN_HAND, stack);
		player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(goods));
		var route = forCargo(PlayerPowers.get(player).realmMemories(), stack);
		h.assertTrue(route.contains("1 more") && route.contains(job.pos.toShortString()),
				"Wrong destination or shortage for " + job);
		h.assertTrue(use(player, job.pos) && !has(player, job) && stack.getCount() == job.count - 1,
				"Short stack credited or consumed for " + job);
		stack.grow(2);
		h.assertTrue(click(player, job.pos, InteractionHand.OFF_HAND) == InteractionResult.PASS && !has(player, job),
				"Offhand click donated the main hand for " + job);
		h.assertTrue(click(player, job.pos, InteractionHand.MAIN_HAND) == InteractionResult.SUCCESS
				&& has(player, job) && stack.getCount() == 1, "Bad quantity for " + job);
		stack.grow(job.count);
		h.assertTrue(forCargo(PlayerPowers.get(player).realmMemories(), stack).isEmpty(),
				"Recommended a completed job " + job);
		h.assertTrue(use(player, job.pos) && stack.getCount() == job.count + 1
				&& player.getOffhandItem().is(goods), "Repeat or offhand stack charged for " + job);
		if (job == Job.HONEY)
			h.assertTrue(player.getInventory().countItem(Items.GLASS_BOTTLE) == 5, "Expected five empty bottles back");
	}

	private static InteractionResult click(ServerPlayer player, BlockPos pos, InteractionHand hand) {
		var feet = player.blockPosition();
		var face = feet.getX() < pos.getX() ? Direction.WEST :
				feet.getZ() < pos.getZ() ? Direction.NORTH : Direction.SOUTH;
		var hit = new BlockHitResult(Vec3.atCenterOf(pos).add(face.getStepX() * .5, 0, face.getStepZ() * .5),
				face, pos, false);
		return UseBlockCallback.EVENT.invoker().interact(player, player.level(), hand, hit);
	}

	private static boolean has(ServerPlayer player, Job job) {
		return PlayerPowers.get(player).realmMemories().contains(job.key());
	}

	private static void visit(GameTestHelper h, ServerLevel level, ServerPlayer player, BlockPos feet) {
		h.assertTrue(level.getBlockState(feet).isAir() && level.getBlockState(feet.above()).isAir(),
				"Blocked delivery approach at " + feet);
		player.teleportTo(level, feet.getX() + .5, feet.getY(), feet.getZ() + .5, Set.of(), 180, 0, false);
		player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
	}
}
