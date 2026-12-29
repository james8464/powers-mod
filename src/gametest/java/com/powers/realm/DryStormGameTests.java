package com.powers.realm;

import com.mojang.authlib.GameProfile;
import com.powers.PowersMod;
import com.powers.player.PlayerPowers;
import com.powers.player.SkillSystem;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import io.netty.channel.embedded.EmbeddedChannel;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static com.powers.realm.DryStorm.COMPLETE;
import static com.powers.realm.DryStorm.LAMP;
import static com.powers.realm.DryStorm.TABLE;
import static com.powers.realm.DryStorm.WICK;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

/** Both readers stand together. Test the actual brush callback and each connection's outbound packets. */
public final class DryStormGameTests {
	@GameTest(maxTicks = 300)
	public void twoReadersHearTheirOwnStorm(GameTestHelper h) {
		var server = h.getLevel().getServer();
		var middle = server.getLevel(ResourceKey.create(Registries.DIMENSION, PowersMod.id("middleworld")));
		h.assertTrue(middle != null, "Missing Middleworld");
		middle.getChunkAt(LAMP);
		middle.getChunkAt(TABLE);
		h.assertTrue(middle.getBlockState(LAMP).is(Blocks.RED_MUSHROOM_BLOCK)
				&& middle.getBlockState(LAMP.below()).is(Blocks.END_ROD)
				&& middle.getBlockState(LAMP.below(2)).is(Blocks.END_ROD)
				&& middle.getBlockState(TABLE).is(Blocks.CARTOGRAPHY_TABLE), "Missing lamp or chart desk");
		var a = connect(h,"WickReaderA");
		var b = connect(h,"WickReaderB");
		var lampFeet = LAMP.below(2).south(2);
		var tableFeet = TABLE.south();
		for (var feet : List.of(lampFeet, lampFeet.south(), tableFeet, tableFeet.south()))
			h.assertTrue(middle.isEmptyBlock(feet) && middle.isEmptyBlock(feet.above())
					&& middle.getBlockState(feet.below()).isSolidRender(), "Blocked approach " + feet);

		a.remember(TempleDoor.ECHO);
		a.stand(server.overworld(),lampFeet);
		h.assertTrue(a.use(LAMP,MAIN_HAND) == InteractionResult.PASS, "Overworld brush intercepted");
		a.stand(middle,tableFeet);
		a.use(TABLE,MAIN_HAND);
		h.assertTrue(a.count(COMPLETE) == 0 && a.thunder() == 0, "Desk bypassed the lamp");
		a.stand(middle,lampFeet);
		b.stand(middle,lampFeet.south());
		b.use(LAMP,MAIN_HAND);
		h.assertTrue(b.count(WICK) == 0 && b.lines("Wick House") == 0, "Reader without the echo got the map");
		h.assertTrue(a.use(TABLE,MAIN_HAND) == InteractionResult.PASS, "Desk reached from Ember Lodge");
		a.player.setItemInHand(OFF_HAND,new ItemStack(Items.BRUSH));
		h.assertTrue(a.use(LAMP,OFF_HAND) == InteractionResult.PASS, "Offhand read a main-hand rubbing");
		a.player.setItemInHand(OFF_HAND,new ItemStack(Items.AMETHYST_SHARD));
		a.use(LAMP,MAIN_HAND);
		a.player.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		h.assertTrue(a.count(WICK) == 0, "Suppressed reader took the map");

		var stem = LAMP.below(2);
		var original = middle.getBlockState(stem);
		try {
			middle.setBlockAndUpdate(stem,Blocks.STONE.defaultBlockState());
			h.assertTrue(a.use(LAMP,MAIN_HAND) == InteractionResult.PASS && a.count(WICK) == 0,
					"Lamp with a missing rod still answered");
		} finally {
			middle.setBlockAndUpdate(stem,original);
		}
		a.twice(h,LAMP);
		h.assertTrue(a.count(WICK) == 1 && a.lines("Wick House") == 1 && b.lines("Wick House") == 0
				&& b.count(WICK) == 0, "Shared or repeated map clue");
		b.remember(TempleDoor.ECHO);
		b.remember(HarbourOrders.Job.GUARD.key());
		b.twice(h,LAMP);
		h.assertTrue(b.count(WICK) == 1 && b.lines("Wick House") == 1 && a.lines("Wick House") == 1,
				"One reader exhausted the lamp or received the other's clue");

		a.stand(middle,tableFeet);
		b.stand(middle,tableFeet.south());
		a.player.setItemInHand(MAIN_HAND,new ItemStack(Items.PAPER));
		h.assertTrue(a.use(TABLE,MAIN_HAND) == InteractionResult.PASS, "Ordinary cartography use intercepted");
		a.player.setItemInHand(MAIN_HAND,new ItemStack(Items.BRUSH));
		String claim = "dry_storm_desk_test";
		h.assertTrue(PowerProtectionAdapters.register(claim,0,q -> q.action() != ProtectionAction.RITUAL
				|| q.level() != middle || !TABLE.equals(q.position())), "Claim already installed");
		try {
			a.use(TABLE,MAIN_HAND);
		} finally {
			PowerProtectionAdapters.unregister(claim);
		}
		h.assertTrue(a.thunder() == 0 && a.count(COMPLETE) == 0 && a.lines("black nail") == 0,
				"The shipwright spoke inside a denied claim");
		boolean raining = middle.isRaining(), storm = middle.isThundering();
		a.twice(h,TABLE);
		h.assertTrue(a.count(COMPLETE) == 1 && a.lines(HarbourOrders.BAKER.toShortString()) == 1,
				"First reader missed the bakery");
		h.assertTrue(b.count(COMPLETE) == 0 && b.thunder() == 0 && b.lines("black nail") == 0
				&& b.lines("Coppercross") == 0, "The bystander heard the first account");
		b.twice(h,TABLE);
		h.assertTrue(b.lines(HarbourOrders.Job.HONEY.pos.toShortString()) == 1
				&& b.lines(HarbourOrders.BAKER.toShortString()) == 0, "Second reader received the first reader's route");
		for (var reader : List.of(a,b)) {
			h.assertTrue(reader.count(COMPLETE) == 1 && reader.thunder() == 1 && reader.lines("black nail") == 1
					&& reader.lines("Coppercross") == 1, "Missing, repeated or shared rumble, story or route");
			var brush = reader.player.getMainHandItem();
			h.assertTrue(brush.is(Items.BRUSH) && brush.getDamageValue() == 0
					&& reader.player.getHealth() == reader.player.getMaxHealth() && !SkillSystem.hasDarknessTag(reader.player),
					"Reading cost a brush, hurt or infected the reader");
		}
		h.assertTrue(middle.isRaining() == raining && middle.isThundering() == storm
				&& middle.getEntitiesOfClass(LightningBolt.class,new AABB(TABLE).inflate(8)).isEmpty()
				&& DryStorm.intact(middle,LAMP) && DryStorm.intact(middle,TABLE), "A memory altered the world");
		h.succeed();
	}

	private record Reader(ServerPlayer player, EmbeddedChannel channel) {
		void stand(ServerLevel level, BlockPos feet) {
			player.teleportTo(level,feet.getX()+.5,feet.getY(),feet.getZ()+.5,Set.of(),180,0,false);
			player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		}

		InteractionResult use(BlockPos pos, InteractionHand hand) {
			var hit = new BlockHitResult(Vec3.atCenterOf(pos).add(0,0,.5),Direction.SOUTH,pos,false);
			return UseBlockCallback.EVENT.invoker().interact(player,player.level(),hand,hit);
		}

		void twice(GameTestHelper h, BlockPos pos) {
			for (int i=0; i<2; i++)
				h.assertTrue(use(pos,MAIN_HAND) == InteractionResult.SUCCESS, "Brush missed " + pos);
		}

		void remember(String key) { PlayerPowers.get(player).discoverRealmMemory(key); }
		long count(String key) { return PlayerPowers.get(player).realmMemories().stream().filter(key::equals).count(); }

		long lines(String fragment) {
			channel.runPendingTasks();
			return channel.outboundMessages().stream().filter(packet -> packet instanceof ClientboundSystemChatPacket chat
					&& chat.content().getString().contains(fragment)).count();
		}

		long thunder() {
			channel.runPendingTasks();
			return channel.outboundMessages().stream().filter(packet -> packet instanceof ClientboundSoundPacket sound
					&& sound.getSound().value() == SoundEvents.LIGHTNING_BOLT_THUNDER && sound.getSource() == SoundSource.BLOCKS
					&& sound.getX() == TABLE.getX()+.5 && sound.getY() == TABLE.getY()-.5 && sound.getZ() == TABLE.getZ()+.5).count();
		}
	}

	private static Reader connect(GameTestHelper h, String name) {
		var server = h.getLevel().getServer();
		var profile = new GameProfile(UUID.randomUUID(),name);
		var cookie = CommonListenerCookie.createInitial(profile,false);
		var player = new ServerPlayer(server,server.overworld(),profile,cookie.clientInformation());
		var connection = new Connection(PacketFlow.SERVERBOUND);
		var channel = new EmbeddedChannel(connection);
		server.getPlayerList().placeNewPlayer(connection,player,cookie);
		h.runBeforeTestEnd(() -> {
			server.getPlayerList().remove(player);
			channel.finishAndReleaseAll();
		});
		player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		player.setGameMode(GameType.SURVIVAL);
		player.setItemInHand(MAIN_HAND,new ItemStack(Items.BRUSH));
		return new Reader(player,channel);
	}
}
