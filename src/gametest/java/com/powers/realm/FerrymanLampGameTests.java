package com.powers.realm;

import com.powers.PowersMod;
import com.powers.gametest.RiteTestPilot;
import com.powers.player.PlayerPowers;
import com.powers.power.AmethystDampening;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import com.powers.testing.TestingOverrides;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Set;

import static com.powers.realm.FerrymanLamp.LAMP;
import static com.powers.realm.FerrymanLamp.MEMORY;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

/** The inset light points towards a real visit. It cannot substitute for one. */
public final class FerrymanLampGameTests {
	private static final Vec3 AISLE=new Vec3(24.5,65,-3025.5);

	@GameTest
	public void onlyTheReaderGetsTheBearing(GameTestHelper h) {
		var hub=hub(h);
		var reader=visitor(h,hub);
		var other=visitor(h,hub);
		var data=PlayerPowers.get(reader);
		data.discoverRealmMemory(LightBenchRite.COMPLETE);
		data.transferEnergyBalance(5);
		var untouched=log(other);
		var expected=new ArrayList<>(log(reader));
		expected.add(MEMORY);
		var before=new HashMap<BlockPos,BlockState>();
		for (var pos:BlockPos.betweenClosed(LAMP.offset(-1,-2,-1),LAMP.offset(3,2,1)))
			before.put(pos.immutable(),hub.getBlockState(pos));

		h.assertTrue(tap(reader,MAIN_HAND) && log(reader).equals(expected),"Missing immediate lamp memory or unearned site");
		h.assertTrue(data.energy()==5 && reader.getMainHandItem().isEmpty(),"Guide paid a discovery reward");
		h.assertTrue(reader.level()==hub && AISLE.equals(reader.position()),"Guide moved the reader");
		h.assertTrue(untouched.equals(log(other)) && other.level()==hub && AISLE.equals(other.position()),
				"Visitor beside the reader shared the bearing");
		tap(reader,MAIN_HAND);
		h.assertTrue(log(reader).equals(expected) && data.energy()==5,"Second click duplicated progress");
		before.forEach((pos,state)->h.assertTrue(hub.getBlockState(pos).equals(state),"Guide changed "+pos));

		var sites=RealmLayout.sites(RealmKind.LIGHT);
		h.assertTrue(sites.getFirst().equals(FerrymanLamp.next(log(reader))),"Lamp counted as the first visit");
		data.discoverRealmMemory(sites.get(2).id());
		data.discoverRealmMemory(RealmLayout.sites(RealmKind.DARK).getFirst().id());
		for (var site:sites) {
			if (log(reader).contains(site.id())) continue;
			h.assertTrue(site.equals(FerrymanLamp.next(log(reader))),"Wrong unread Light landmark "+site);
			data.discoverRealmMemory(site.id());
		}
		h.assertTrue(FerrymanLamp.next(log(reader))==null,"Invented another stop after the last site");
		h.succeed();
	}

	@GameTest
	public void theLampNeedsTheReadersOwnBorrowedLight(GameTestHelper h) {
		var hub=hub(h);
		var tester=visitor(h,hub);
		var locked=visitor(h,hub);
		TestingOverrides.setUnrestricted(tester.getUUID(),true);
		try {
			TestingOverrides.setAll(locked.getUUID(),true);
			var prior=log(locked);
			tap(locked,MAIN_HAND);
			h.assertTrue(prior.equals(log(locked)) && !log(locked).contains(MEMORY),"Cost overrides unlocked a bearing");
			var expected=new ArrayList<>(log(tester));
			expected.add(MEMORY);
			h.assertTrue(tap(tester,MAIN_HAND) && expected.equals(log(tester)) && !log(tester).contains(LightBenchRite.COMPLETE),
					"Unrestricted test failed or fabricated a bench visit");
			h.assertTrue(log(locked).equals(prior),"Testing override leaked to a second player");
		} finally {
			TestingOverrides.clear(locked.getUUID());
			TestingOverrides.clear(tester.getUUID());
		}
		h.succeed();
	}

	@GameTest
	public void noReadingThroughStoneOrAcrossAClaim(GameTestHelper h) {
		var hub=hub(h);
		var p=visitor(h,hub);
		PlayerPowers.get(p).discoverRealmMemory(LightBenchRite.COMPLETE);
		tap(p,OFF_HAND);
		h.assertFalse(log(p).contains(MEMORY),"Offhand triggered the guide");
		p.setItemInHand(MAIN_HAND,new ItemStack(Items.BRUSH));
		denied(h,p,"Held brush");
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		p.setGameMode(GameType.SPECTATOR);
		denied(h,p,"Spectator");
		p.setGameMode(GameType.SURVIVAL);
		p.setPos(AISLE.add(6,0,0));
		denied(h,p,"Out of reach");
		p.setPos(AISLE);
		p.setOnGround(true);
		p.setItemInHand(OFF_HAND,new ItemStack(Items.AMETHYST_SHARD));
		denied(h,p,"Amethyst");
		p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		h.assertFalse(AmethystDampening.update(p),"Suppression persisted after removing the shard");

		for (var protectedBlock:List.of(LAMP,p.blockPosition())) {
			String claim="ferryman_lamp_claim";
			h.assertTrue(PowerProtectionAdapters.register(claim,0,q->q.level()!=hub || q.action()!=ProtectionAction.RITUAL
					|| !protectedBlock.equals(q.position())),"Failed to install the test claim");
			try {
				denied(h,p,"Claim on "+protectedBlock);
			} finally {
				PowerProtectionAdapters.unregister(claim);
			}
		}
		for (var changed:List.of(LAMP.east(),LAMP.west(),LAMP)) {
			var original=hub.getBlockState(changed);
			try {
				h.assertTrue(hub.setBlock(changed,Blocks.STONE.defaultBlockState(),Block.UPDATE_CLIENTS),
						"Could not set up obstruction at "+changed);
				denied(h,p,"Obstruction or missing fixture at "+changed);
			} finally {
				hub.setBlock(changed,original,Block.UPDATE_CLIENTS);
			}
		}
		h.assertTrue(tap(p,MAIN_HAND) && log(p).contains(MEMORY),"Restored lamp failed from the east aisle");
		h.succeed();
	}

	@GameTest
	public void borrowedClockReadsOnlyInLight(GameTestHelper h) {
		var middle=hub(h);
		var p=visitor(h,middle);
		var clock=new ItemStack(Items.CLOCK);
		p.setItemInHand(MAIN_HAND,clock);
		p.setShiftKeyDown(true);
		h.assertTrue(UseItemCallback.EVENT.invoker().interact(p,middle,MAIN_HAND)==InteractionResult.PASS,"Stole an ordinary clock");
		var light=h.getLevel().getServer().getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("light_realm")));
		h.assertTrue(light!=null,"Missing Concord");
		light.getChunk(0,0);
		p.teleportTo(light,8.5,67,8.5,Set.of(),-90,0,false);
		p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		p.setShiftKeyDown(true);
		h.assertFalse(FerrymanLamp.point(p),"Without a lamp reading");
		var data=PlayerPowers.get(p);
		data.discoverRealmMemory(MEMORY);
		p.setShiftKeyDown(false);
		h.assertFalse(FerrymanLamp.point(p),"Standing with clock");
		p.setShiftKeyDown(true);
		p.setItemInHand(OFF_HAND,new ItemStack(Items.AMETHYST_SHARD));
		h.assertFalse(FerrymanLamp.point(p),"Dampened clock");
		p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		var origin=p.position();
		var before=log(p);
		h.assertTrue(UseItemCallback.EVENT.invoker().interact(p,light,MAIN_HAND)==InteractionResult.SUCCESS
				&& !FerrymanLamp.point(p),"Clock not handled or throttled");
		h.assertTrue(p.getMainHandItem()==clock && origin.equals(p.position()) && before.equals(log(p)),
				"A bearing changed the item, moved the reader or awarded discovery");
		var site=FerrymanLamp.next(before);
		h.assertTrue(site!=null && FerrymanLamp.bearing(site,8.5,8.5).getString().contains("28 blocks east"),"Wrong origin");
		h.assertTrue(FerrymanLamp.bearing(null,280.5,-1.5).getString().contains("here"),"Palace route");
		h.succeed();
	}

	private static ServerLevel hub(GameTestHelper h) {
		var hub=h.getLevel().getServer().getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		h.assertTrue(hub!=null,"Missing Middleworld");
		hub.getChunk(LAMP.getX()>>4,LAMP.getZ()>>4);
		h.assertTrue(LAMP.equals(new BlockPos(21,66,-3026)) && hub.getBlockState(LAMP).is(Blocks.LANTERN)
				&& hub.getBlockState(LAMP.west()).is(Blocks.CHISELED_COPPER.waxed().exposed())
				&& hub.getBlockState(LAMP.east()).isAir(),"The Ferryman's original niche is missing or obstructed");
		return hub;
	}

	private static ServerPlayer visitor(GameTestHelper h,ServerLevel hub) {
		var player=RiteTestPilot.survival(h);
		player.teleportTo(hub,AISLE.x,AISLE.y,AISLE.z,Set.of(),90,4,false);
		player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		player.getInventory().setSelectedSlot(1);
		player.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		player.setOnGround(true);
		return player;
	}

	private static List<String> log(ServerPlayer p) { return PlayerPowers.get(p).realmMemories(); }

	private static boolean tap(ServerPlayer p,InteractionHand hand) {
		var hit=new BlockHitResult(Vec3.atCenterOf(LAMP),Direction.EAST,LAMP,false);
		return UseBlockCallback.EVENT.invoker().interact(p,p.level(),hand,hit)==InteractionResult.SUCCESS;
	}

	private static void denied(GameTestHelper h,ServerPlayer p,String condition) {
		var prior=log(p);
		tap(p,MAIN_HAND);
		h.assertTrue(log(p).equals(prior) && !log(p).contains(MEMORY),condition+" unlocked the guide");
	}
}
