package com.powers.realm;

import com.powers.PowersItems;
import com.powers.PowersMod;
import com.powers.gametest.BossControlResponseGameTests;
import com.powers.gametest.RiteTestPilot;
import com.powers.player.PlayerPowers;
import com.powers.power.ActivationCooldowns;
import com.powers.power.AmethystDampening;
import com.powers.power.PowerEnergy;
import com.powers.power.crystals.CrystalPowerRegistry;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import com.powers.protection.ProtectionQuery;
import com.powers.testing.TestingOverrides;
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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BellBlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

import static com.powers.realm.CopperWardVisit.COMPLETE;
import static com.powers.realm.CopperWardVisit.STONE_MEMORY;
import static com.powers.realm.worldgen.CopperGarden.BELL;
import static com.powers.realm.worldgen.CopperGarden.SEAT;
import static com.powers.realm.worldgen.CopperGarden.STONE;
import static com.powers.realm.worldgen.PineCatacombs.SEAL;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

public final class CopperWardVisitGameTests {
	private static final BlockPos AISLE=BELL.north(2).below();

	@GameTest
	public void sixKnocksAndOnePrivateAnswer(GameTestHelper h) {
		var l=ward(h);
		var p=visitor(h,l,STONE.above());
		var friend=visitor(h,l,AISLE.east());
		var declined=visitor(h,l,AISLE.west());
		var claimed=visitor(h,l,AISLE.north());
		var suppressed=visitor(h,l,AISLE.east(2));
		var outside=visitor(h,l,AISLE.north(6));
		var mine=BossControlResponseGameTests.capture(p);
		var theirs=BossControlResponseGameTests.capture(friend);
		var data=PlayerPowers.get(p);
		h.assertFalse(tap(p,STONE,OFF_HAND),"Offhand started the visit");
		h.assertTrue(tap(p,STONE,MAIN_HAND) && !has(p,STONE_MEMORY),"Skipped the crossing");
		data.discoverRealmMemory(LastCrossing.OPENED);
		p.setItemInHand(MAIN_HAND,Items.STICK.getDefaultInstance());
		h.assertFalse(tap(p,STONE,MAIN_HAND) || has(p,STONE_MEMORY),"A full hand took the gift");
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		h.assertTrue(tap(p,STONE,MAIN_HAND) && has(p,STONE_MEMORY),"Empty hand missed the inscription");
		var gift=p.getMainHandItem();
		h.assertTrue(gift.is(Items.COBBLESTONE) && gift.getCount()==1 && gift.get(DataComponents.CUSTOM_NAME)!=null,
				"The keepsake should be one named vanilla cobblestone");
		p.getInventory().setSelectedSlot(2);
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		h.assertTrue(tap(p,STONE,MAIN_HAND) && p.getInventory().countItem(Items.COBBLESTONE)==1,
				"Reading twice copied the stone");
		p.getInventory().setSelectedSlot(1);
		stand(p,AISLE);
		declined.setShiftKeyDown(false);
		suppressed.setItemInHand(OFF_HAND,Items.AMETHYST_SHARD.getDefaultInstance());
		friend.setHealth(friend.getMaxHealth()-1);
		int energy=data.energy();
		var orange=CrystalPowerRegistry.get(PowersItems.ORANGE_CRYSTAL);
		deny(h,q->claimed.getUUID().equals(q.target()),()->{
			h.assertTrue(tap(p,BELL,MAIN_HAND) && has(p,COMPLETE),"Missed the bedside bell");
			h.assertTrue(tap(p,BELL,MAIN_HAND),"The stone could be placed on a second click");
		});
		h.assertTrue(l.getBlockEntity(BELL) instanceof BellBlockEntity bell && bell.shaking,"Silent patient bell");
		h.assertTrue(p.getHealth()==14 && friend.getHealth()==friend.getMaxHealth() && p.getMainHandItem()==gift
				&& gift.getCount()==1 && data.energy()==energy && ActivationCooldowns.isReady(p,orange),
				"Wrong first heal, cost, cooldown or gift");
		for (var guest:List.of(declined,claimed,suppressed,outside))
			h.assertTrue(guest.getHealth()==10,"The visit bypassed consent, suppression, claims or the ward door");
		h.assertTrue(!has(friend,STONE_MEMORY) && !has(friend,COMPLETE)
				&& mine.stream().filter(m->m.content().getString().contains("splinter of the crystal")).count()==1
				&& theirs.stream().noneMatch(m->m.content().getString().contains("splinter of the crystal")),
				"The echo repeated or leaked to a guest");
		l.getChunkAt(SEAL);
		stand(p,STONE.above());
		p.getInventory().setSelectedSlot(2);
		p.setShiftKeyDown(false);
		tap(p,STONE,MAIN_HAND);
		h.assertTrue(p.blockPosition().equals(STONE.above()),"A standing visitor left the garden");
		p.setShiftKeyDown(true);
		deny(h,q->SEAL.equals(q.position()),()->tap(p,STONE,MAIN_HAND));
		h.assertTrue(p.blockPosition().equals(STONE.above()),"Return trip ignored a warded destination");
		h.assertTrue(tap(p,STONE,MAIN_HAND) && p.blockPosition().equals(SEAL.above()),"The healed visitor could not go back");
		h.assertTrue(p.getInventory().countItem(Items.COBBLESTONE)==1,"The return trip lost the keepsake");
		h.succeed();
	}

	@GameTest
	public void replacementStoneAndOnlyEffectivePaidCalls(GameTestHelper h) {
		var p=visitor(h,ward(h),AISLE);
		p.setShiftKeyDown(false);
		var data=PlayerPowers.get(p);
		data.discoverRealmMemory(LastCrossing.OPENED);
		var cobble=new ItemStack(Items.COBBLESTONE,23);
		p.setItemInHand(MAIN_HAND,cobble);
		h.assertTrue(tap(p,BELL,MAIN_HAND) && !has(p,COMPLETE),"A stranger skipped the bench");
		data.discoverRealmMemory(STONE_MEMORY);
		p.setHealth(p.getMaxHealth());
		h.assertTrue(tap(p,BELL,MAIN_HAND) && has(p,COMPLETE) && p.getMainHandItem()==cobble && cobble.getCount()==23,
				"The ordinary stone failed, or a healthy visitor was locked out");
		var orange=CrystalPowerRegistry.get(PowersItems.ORANGE_CRYSTAL);
		int full=data.energy(),cost=PowerEnergy.cost(p,orange);
		var crystal=PowersItems.ORANGE_CRYSTAL.getDefaultInstance();
		p.setItemInHand(MAIN_HAND,crystal);
		h.assertTrue(tap(p,BELL,MAIN_HAND) && data.energy()==full && ActivationCooldowns.isReady(p,orange),
				"An unnecessary call cast Orange or spent energy");
		p.setHealth(7);
		h.assertTrue(tap(p,BELL.below(),MAIN_HAND) && p.getHealth()==7 && data.energy()==full
				&& ActivationCooldowns.isReady(p,orange),"Orange cast on the bedside cabinet");
		p.getCooldowns().addCooldown(crystal,20);
		h.assertTrue(tap(p,BELL,MAIN_HAND) && p.getHealth()==7 && data.energy()==full,"Bypassed the item timer");
		p.getCooldowns().removeCooldown(p.getCooldowns().getCooldownGroup(crystal));
		data.drainEnergy(full);
		h.assertTrue(tap(p,BELL,MAIN_HAND) && p.getHealth()==7 && ActivationCooldowns.isReady(p,orange),
				"A failed payment healed the visitor or started a timer");
		data.restoreEnergy();
		int before=data.energy();
		h.assertTrue(tap(p,BELL,MAIN_HAND) && tap(p,BELL,MAIN_HAND) && p.getHealth()==11
				&& p.getMainHandItem()==crystal && cost>0 && data.energy()==before-cost
				&& ActivationCooldowns.remainingTicks(p,orange)==600,"Wrong Orange price, duration or repeat heal");
		h.succeed();
	}

	@GameTest
	public void testingSkipsTheCrossingButCannotReachThroughWallsOrOverrideClaims(GameTestHelper h) {
		var l=ward(h);
		var p=visitor(h,l,STONE.above());
		TestingOverrides.setUnrestricted(p.getUUID(),true);
		try {
			l.getChunkAt(SEAL);
			h.assertTrue(tap(p,STONE,MAIN_HAND) && p.blockPosition().equals(SEAL.above())
					&& !has(p,STONE_MEMORY) && !has(p,COMPLETE),"Testing did not unlock the crouching shortcut");
			stand(p,STONE.above());
			p.setShiftKeyDown(false);
			p.setItemInHand(OFF_HAND,Items.AMETHYST_SHARD.getDefaultInstance());
			tap(p,STONE,MAIN_HAND);
			p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
			AmethystDampening.update(p);
			for (var pos:List.of(STONE,SEAT)) deny(h,q->pos.equals(q.position()),()->tap(p,STONE,MAIN_HAND));
			h.assertFalse(has(p,STONE_MEMORY),"Ignored amethyst or a claim at the bench");
			h.assertTrue(tap(p,STONE,MAIN_HAND) && has(p,STONE_MEMORY),"Testing did not unlock the visit");
			tap(p,BELL,MAIN_HAND);
			stand(p,AISLE);
			for (var pos:List.of(BELL,BELL.below(),AISLE))
				deny(h,q->pos.equals(q.position()),()->tap(p,BELL,MAIN_HAND));
			for (var pos:List.of(BELL.north(),BELL.below())) {
				var old=l.getBlockState(pos);
				try {
					l.setBlock(pos,Blocks.STONE.defaultBlockState(),Block.UPDATE_CLIENTS);
					tap(p,BELL,MAIN_HAND);
				} finally {
					l.setBlock(pos,old,Block.UPDATE_CLIENTS);
				}
			}
			h.assertTrue(!has(p,COMPLETE) && p.getHealth()==10,"Reached a distant, hidden, claimed or broken bell");
			h.assertTrue(tap(p,BELL,MAIN_HAND) && has(p,COMPLETE) && p.getHealth()==14,"Failed to recover");
		} finally {
			TestingOverrides.clear(p.getUUID());
		}
		h.succeed();
	}

	private static ServerLevel ward(GameTestHelper h) {
		var l=h.getLevel().getServer().getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		h.assertTrue(l!=null,"Missing Middleworld");
		for (var pos:List.of(STONE,SEAT,BELL,BELL.east(2))) l.getChunkAt(pos);
		h.assertTrue(l.getBlockState(STONE).is(Blocks.CHISELED_SANDSTONE)
				&& l.getBlockEntity(BELL) instanceof BellBlockEntity,"Missing bench or bell");
		return l;
	}

	private static ServerPlayer visitor(GameTestHelper h,ServerLevel l,BlockPos feet) {
		var p=RiteTestPilot.survival(h);
		l.getChunkAt(feet);
		p.teleportTo(l,feet.getX()+.5,feet.getY(),feet.getZ()+.5,Set.of(),0,0,false);
		p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		p.getInventory().setSelectedSlot(1);
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		stand(p,feet);
		p.setHealth(10);
		return p;
	}

	private static void stand(ServerPlayer p,BlockPos feet) {
		p.setPos(Vec3.atBottomCenterOf(feet));
		p.setOnGround(true);
		p.setShiftKeyDown(true);
	}

	private static boolean has(ServerPlayer p,String key) {
		return PlayerPowers.get(p).realmMemories().contains(key);
	}

	private static boolean tap(ServerPlayer p,BlockPos pos,InteractionHand hand) {
		var hit=new BlockHitResult(Vec3.atCenterOf(pos),pos.equals(STONE)?Direction.UP:Direction.NORTH,pos,false);
		return UseBlockCallback.EVENT.invoker().interact(p,p.level(),hand,hit)==InteractionResult.SUCCESS;
	}

	private static void deny(GameTestHelper h,Predicate<ProtectionQuery> guard,Runnable action) {
		String key="copper_ward_visit_test";
		h.assertTrue(PowerProtectionAdapters.register(key,0,q->q.action()!=ProtectionAction.RITUAL || !guard.test(q)),
				"Cannot register ward claim");
		try { action.run(); }
		finally { PowerProtectionAdapters.unregister(key); }
	}
}
