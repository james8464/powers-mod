package com.powers.realm;

import com.mojang.serialization.JsonOps;
import com.powers.PowersMod;
import com.powers.gametest.BossControlResponseGameTests;
import com.powers.gametest.RiteTestPilot;
import com.powers.player.PlayerPowers;
import com.powers.power.crystals.RealmWaystep;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Set;

import static com.powers.realm.TempleDoor.CENTRE;
import static com.powers.realm.TempleDoor.PAD;

/** The real lintel stays in place and the floor serves every later traveller. */
public final class TempleDoorGameTests {
	@GameTest(maxTicks = 300)
	public void twoTravellersOpenOnlyTheOriginalDoor(GameTestHelper h) {
		var server = h.getLevel().getServer();
		var middle = server.getLevel(ResourceKey.create(Registries.DIMENSION, PowersMod.id("middleworld")));
		h.assertTrue(middle != null, "Missing Middleworld");
		var first = RiteTestPilot.survival(h);
		var second = RiteTestPilot.survival(h);
		var messages = BossControlResponseGameTests.capture(first);
		var progress = server.overworld().getDataStorage().computeIfAbsent(RealmLandmarkSavedData.TYPE);
		var dimension = middle.dimension().identifier().toString();
		middle.getChunkAt(PAD);
		var panel = new HashMap<BlockPos,BlockState>();
		for (int z=-3; z<=3; z++) for (int y=-3; y<=3; y++) {
			var pos = CENTRE.offset(0,y,z);
			var state = middle.getBlockState(pos);
			h.assertTrue(state.is(pos.equals(CENTRE) ? Blocks.CHISELED_QUARTZ_BLOCK : Blocks.SMOOTH_STONE),
					"Missing generated temple panel at " + pos);
			panel.put(pos,state);
		}
		var lintel = CENTRE.above(4);
		h.assertTrue(middle.getBlockState(lintel).is(Blocks.REDSTONE_LAMP)
				&& middle.getBlockState(PAD).is(Blocks.LODESTONE), "Missing lintel or pressure stone");
		stand(first,middle,PAD);
		TempleRite.step(first);
		h.assertFalse(progress.isComplete(dimension,TempleDoor.KEY), "Door opened without a lodge arrival");
		PlayerPowers.get(first).discoverRealmMemory(RealmWaystep.EMBER_ARRIVAL);
		stand(first,middle,PAD.east());
		TempleRite.step(first);
		stand(first,middle,PAD);
		first.getAbilities().flying = true;
		TempleRite.step(first);
		first.getAbilities().flying = false;
		first.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(Items.AMETHYST_SHARD));
		TempleRite.step(first);
		first.setItemInHand(InteractionHand.OFF_HAND,ItemStack.EMPTY);
		h.assertFalse(progress.isComplete(dimension,TempleDoor.KEY), "An adjacent, flying or suppressed visitor opened the door");

		var corner = CENTRE.south(3).above(3);
		for (var pos : new BlockPos[]{corner, CENTRE, lintel, PAD}) {
			var saved = middle.getBlockState(pos);
			try {
				middle.setBlockAndUpdate(pos,Blocks.GOLD_BLOCK.defaultBlockState());
				TempleRite.step(first);
				h.assertTrue(middle.getBlockState(pos).is(Blocks.GOLD_BLOCK)
						&& !progress.isComplete(dimension,TempleDoor.KEY), "Tampering consumed the door at " + pos);
			} finally {
				middle.setBlockAndUpdate(pos,saved);
			}
		}
		String claim = "temple_door_test";
		h.assertTrue(PowerProtectionAdapters.register(claim,0,q -> q.action()!=ProtectionAction.TERRAIN
				|| q.level()!=middle || !corner.equals(q.position())), "Test claim already registered");
		try {
			TempleRite.step(first);
			h.assertFalse(progress.isComplete(dimension,TempleDoor.KEY), "One claimed corner must protect the whole panel");
		} finally {
			PowerProtectionAdapters.unregister(claim);
		}
		panel.forEach((pos,state) -> h.assertTrue(middle.getBlockState(pos).equals(state), "Partial edit at " + pos));

		stand(second,middle,PAD);
		PlayerPowers.get(second).discoverRealmMemory(RealmWaystep.EMBER_ARRIVAL);
		TempleRite.step(first);
		TempleRite.step(second);
		TempleRite.step(first);
		h.assertTrue(messages.stream().filter(m -> m.content().getString().contains("The stone gives way")).count()==1,
				"The gate did not answer exactly once");
		panel.keySet().forEach(pos -> h.assertTrue(middle.isEmptyBlock(pos), "Stone remains at " + pos));
		var threshold = Vec3.atBottomCenterOf(CENTRE.below(3));
		h.assertTrue(middle.noCollision(first,first.getBoundingBox().move(threshold.subtract(first.position())))
				&& middle.getBlockState(lintel).is(Blocks.REDSTONE_LAMP)
				&& middle.getBlockState(PAD).is(Blocks.LODESTONE), "Blocked threshold or missing mechanism");
		stand(second,middle,CENTRE.below(4));
		TempleRite.step(second);
		h.assertFalse(PlayerPowers.get(second).realmMemories().contains(TempleDoor.ECHO),"Premature echo at entrance");
		PlayerPowers.get(first).discoverRealmMemory(TempleRite.COMPLETE);
		stand(first,middle,CENTRE.below(4).north(3));
		TempleRite.step(first);
		TempleRite.step(first);
		h.assertTrue(messages.stream().filter(m -> m.content().getString().contains("I heard the door shut")).count()==1
						&& !PlayerPowers.get(second).realmMemories().contains(TempleDoor.ECHO),
				"Missed, duplicated or shared closing door");
		panel.keySet().forEach(pos -> h.assertTrue(middle.isEmptyBlock(pos), "The echo trapped a traveller"));
		stand(first,middle,PAD);
		stand(second,middle,PAD);
		var codec = RealmLandmarkSavedData.CODEC;
		var save = codec.encodeStart(JsonOps.INSTANCE,progress).getOrThrow();
		h.assertTrue(codec.parse(JsonOps.INSTANCE,save).getOrThrow().isComplete(dimension,TempleDoor.KEY),
				"World lost its temple opening on reload");
		panel.forEach(middle::setBlockAndUpdate);
		TempleRite.step(second);
		panel.forEach((pos,state) -> h.assertTrue(middle.getBlockState(pos).equals(state), "Rebuilt wall erased at " + pos));
		h.succeed();
	}

	private static void stand(ServerPlayer player, ServerLevel level, BlockPos floor) {
		player.teleportTo(level,floor.getX()+.5,floor.getY()+1,floor.getZ()+.5,Set.of(),90,0,false);
		player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		player.setOnGround(true);
	}
}
