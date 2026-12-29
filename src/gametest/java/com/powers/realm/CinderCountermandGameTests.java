package com.powers.realm;

import com.mojang.authlib.GameProfile;
import com.powers.PowersEntities;
import com.powers.PowersItems;
import com.powers.PowersMod;
import com.powers.player.PlayerPowers;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import io.netty.channel.embedded.EmbeddedChannel;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static com.powers.realm.CinderCountermand.DECOY;
import static com.powers.realm.CinderCountermand.ENTRY;
import static com.powers.realm.CinderCountermand.GUARD;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

/** Three connections visit one generated bridge. Advance only the private encounter clock. */
public final class CinderCountermandGameTests {
	@GameTest
	public void goldenDisguiseAndFalseOrange(GameTestHelper h) {
		var server=h.getLevel().getServer();
		var level=server.getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		h.assertTrue(level!=null && level.getBlockState(ENTRY).is(Blocks.LODESTONE)
				&& level.getBlockState(DECOY).is(Blocks.NOTE_BLOCK),"Missing Cinder Court fixtures");
		for (var feet:List.of(GUARD,CinderCountermand.THRONE)) h.assertTrue(
				level.getBlockState(feet.below()).isFaceSturdy(level,feet.below(),Direction.UP)
				&& level.getBlockState(feet).isAir() && level.getBlockState(feet.above()).isAir(),"Obstructed projection at "+feet);
		var original=level.getBlockState(DECOY);
		var a=reader(h,level,"CinderBrush");
		var b=reader(h,level,"CinderSeal");
		var c=reader(h,level,"CinderLate");
		h.runBeforeTestEnd(() -> CinderCountermand.clear(server));
		a.p.setItemSlot(EquipmentSlot.HEAD,ItemStack.EMPTY);
		a.tap(ENTRY,MAIN_HAND);
		h.assertFalse(a.active(),"Three pieces counted as a disguise");
		a.p.setItemSlot(EquipmentSlot.HEAD,Items.GOLDEN_HELMET.getDefaultInstance());
		a.tap(ENTRY,OFF_HAND);
		h.assertFalse(a.active(),"Offhand accepted");
		a.p.setItemInHand(MAIN_HAND,Items.BRUSH.getDefaultInstance());
		a.tap(ENTRY,MAIN_HAND);
		h.assertFalse(a.active(),"Started with occupied main hand");
		a.p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		String claim="cinder_test";
		h.assertTrue(PowerProtectionAdapters.register(claim,0,q->q.action()!=ProtectionAction.RITUAL
				|| q.level()!=level || !DECOY.equals(q.position())),"Claim setup failed");
		try {
			a.tap(ENTRY,MAIN_HAND);
			h.assertFalse(a.active(),"Started in a protected court");
		} finally {
			PowerProtectionAdapters.unregister(claim);
		}
		h.assertTrue(a.tap(ENTRY,MAIN_HAND) && a.active() && b.tap(ENTRY,MAIN_HAND) && b.active(),"No independent clocks");
		a.p.setItemSlot(EquipmentSlot.HEAD,ItemStack.EMPTY);
		a.p.setItemInHand(MAIN_HAND,Items.BRUSH.getDefaultInstance());
		h.assertFalse(a.tap(DECOY,MAIN_HAND),"Remote brush accepted");
		a.stand(level,DECOY.above().south(2));
		b.stand(level,GUARD.south(2));
		b.p.setItemInHand(MAIN_HAND,PowersItems.ORANGE_CRYSTAL.getDefaultInstance());
		a.tap(DECOY,MAIN_HAND);
		advance(server,40);
		var ids=a.cast();
		h.assertTrue(!a.done() && a.active() && ids.size()==2 && b.cast().size()==2 && c.cast().isEmpty(),
				"Early reward or missing private visions");
		for (int id:ids) h.assertTrue(level.getEntity(id)==null && !b.cast().contains(id),"Real or shared actor");
		a.tap(DECOY,OFF_HAND);
		h.assertFalse(a.done(),"Offhand disarmed the bomb");
		h.assertTrue(a.tap(DECOY,MAIN_HAND) && a.done() && !a.active() && a.p.getMainHandItem().is(Items.BRUSH)
				&& a.p.hasEffect(MobEffects.RESISTANCE) && b.active() && !b.done(),"Brush reward failed or spread");
		for (int id:ids) h.assertTrue(a.removed(id) && !c.removed(id),"Private ghost leaked");
		b.p.setShiftKeyDown(true);
		advance(server,29);
		b.p.setShiftKeyDown(false);
		advance(server,1);
		b.p.setShiftKeyDown(true);
		advance(server,29);
		h.assertTrue(b.active() && !b.done(),"Nonconsecutive proof counted");
		advance(server,1);
		h.assertTrue(b.done() && !b.active() && b.p.hasEffect(MobEffects.RESISTANCE)
				&& b.p.getMainHandItem().is(PowersItems.ORANGE_CRYSTAL),"Failed to recognise the real stone");
		a.p.removeEffect(MobEffects.RESISTANCE);
		a.tap(DECOY,MAIN_HAND);
		h.assertFalse(a.p.hasEffect(MobEffects.RESISTANCE),"Duplicate reward");
		h.assertTrue(level.getBlockState(DECOY).equals(original),"Shared note changed");

		c.tap(ENTRY,MAIN_HAND);
		advance(server,699);
		c.tap(ENTRY,MAIN_HAND);
		h.assertTrue(c.active() && !c.blast(),"Fuse ended early");
		var before=c.p.getDeltaMovement();
		advance(server,1);
		h.assertTrue(!c.active() && !c.done() && c.blast() && !a.blast() && !b.blast()
				&& c.p.getDeltaMovement().z>before.z && level.getBlockState(DECOY).equals(original),"Incorrect expiry or public blast");
		c.tap(ENTRY,MAIN_HAND);
		h.assertTrue(c.active(),"No retry after failure");
		c.p.setItemInHand(OFF_HAND,Items.AMETHYST_SHARD.getDefaultInstance());
		advance(server,11);
		h.assertTrue(!c.active() && !c.done(),"Amethyst left a live disguise");
		c.p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		c.tap(ENTRY,MAIN_HAND);
		h.assertTrue(c.active(),"Lost retry after suppression");
		server.getPlayerList().remove(c.p);
		advance(server,1);
		h.assertFalse(c.active(),"A disconnected visitor kept a projection");
		h.succeed();
	}

	private static void advance(MinecraftServer server,int ticks) {
		for (int i=0;i<ticks;i++) CinderCountermand.tick(server);
	}

	private record Reader(ServerPlayer p,EmbeddedChannel wire) {
		void stand(ServerLevel level,BlockPos feet) {
			level.getBlockState(feet);
			p.teleportTo(level,feet.getX()+.5,feet.getY(),feet.getZ()+.5,Set.of(),180,0,false);
			p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
			p.setOnGround(true);
		}

		boolean tap(BlockPos pos,InteractionHand hand) {
			var hit=new BlockHitResult(Vec3.atCenterOf(pos),Direction.UP,pos,false);
			return UseBlockCallback.EVENT.invoker().interact(p,p.level(),hand,hit)==InteractionResult.SUCCESS;
		}

		boolean done() { return PlayerPowers.get(p).realmMemories().contains(CinderCountermand.COMPLETE); }
		boolean active() { return CinderCountermand.active(p); }

		List<Integer> cast() {
			wire.runPendingTasks();
			return wire.outboundMessages().stream().filter(ClientboundAddEntityPacket.class::isInstance)
					.map(ClientboundAddEntityPacket.class::cast).filter(packet->packet.getType()==PowersEntities.FIRST_VESSEL
							|| packet.getType()==PowersEntities.DARK_HERALD).map(ClientboundAddEntityPacket::getId).toList();
		}

		boolean removed(int id) {
			wire.runPendingTasks();
			return wire.outboundMessages().stream().anyMatch(o->o instanceof ClientboundRemoveEntitiesPacket packet
					&& packet.entityIds().contains(id));
		}

		boolean blast() {
			wire.runPendingTasks();
			return wire.outboundMessages().stream().anyMatch(o->o instanceof ClientboundLevelParticlesPacket fx
					&& fx.particle()==ParticleTypes.EXPLOSION);
		}
	}

	private static Reader reader(GameTestHelper h,ServerLevel level,String name) {
		var server=level.getServer();
		var profile=new GameProfile(UUID.randomUUID(),name);
		var cookie=CommonListenerCookie.createInitial(profile,false);
		var p=new ServerPlayer(server,server.overworld(),profile,cookie.clientInformation());
		var connection=new Connection(PacketFlow.SERVERBOUND);
		var wire=new EmbeddedChannel(connection);
		server.getPlayerList().placeNewPlayer(connection,p,cookie);
		h.runBeforeTestEnd(()->{
			if (server.getPlayerList().getPlayer(p.getUUID())==p) server.getPlayerList().remove(p);
			wire.finishAndReleaseAll();
		});
		p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		p.setGameMode(GameType.SURVIVAL);
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		p.setItemSlot(EquipmentSlot.HEAD,Items.GOLDEN_HELMET.getDefaultInstance());
		p.setItemSlot(EquipmentSlot.CHEST,Items.GOLDEN_CHESTPLATE.getDefaultInstance());
		p.setItemSlot(EquipmentSlot.LEGS,Items.GOLDEN_LEGGINGS.getDefaultInstance());
		p.setItemSlot(EquipmentSlot.FEET,Items.GOLDEN_BOOTS.getDefaultInstance());
		var reader=new Reader(p,wire);
		reader.stand(level,ENTRY.above().south());
		return reader;
	}
}
