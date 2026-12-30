package com.powers.realm;

import com.mojang.authlib.GameProfile;
import com.powers.PowersMod;
import com.powers.player.PlayerPowers;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import com.powers.realm.worldgen.LensVault;
import io.netty.channel.embedded.EmbeddedChannel;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.TrailParticleOption;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static com.powers.realm.CinderCountermand.ENTRY;
import static com.powers.realm.worldgen.LensVault.DESK;
import static com.powers.realm.worldgen.LensVault.socket;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

public final class LensLessonGameTests {
	@GameTest
	public void privateImagesAndFuse(GameTestHelper h) {
		var server=h.getLevel().getServer();
		var level=server.getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		h.assertTrue(level!=null && level.getBlockState(DESK).is(LensVault.COUNTER),"No vault cross");
		for (var k:ColourKingdom.ALL) {
			level.getBlockState(socket(k));
			h.assertTrue(LensVault.intact(level,k),"Missing "+k+" pedestal");
		}
		var a=reader(h,level,"FirstLens");
		var b=reader(h,level,"LastLens");
		h.runBeforeTestEnd(()->{
			LensLesson.clear(server);
			CinderCountermand.clear(server);
		});
		a.stand(server.overworld(),DESK.above());
		h.assertFalse(a.tap(DESK,MAIN_HAND),"Wrong dimension");
		a.stand(level,DESK.above().west(7));
		h.assertFalse(a.tap(DESK,MAIN_HAND),"Read from too far away");
		a.stand(level,DESK.above());
		h.assertFalse(a.tap(DESK,OFF_HAND),"Offhand started lesson");
		a.p.setItemInHand(MAIN_HAND,new ItemStack(Items.BRUSH));
		h.assertFalse(a.tap(DESK,MAIN_HAND),"Started with a tool");
		a.p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		h.assertTrue(a.tap(DESK,MAIN_HAND),"Missing desk interaction");
		var first=a.images();
		h.assertTrue(first.size()==7 && b.images().isEmpty(),"Not seven private images");
		for (int i=0;i<7;i++) {
			var image=first.get(i);
			var k=ColourKingdom.ALL.get(i);
			var aim=Vec3.atBottomCenterOf(socket(k)).add(0,2.15,0);
			h.assertTrue(aim.distanceToSqr(image.getX(),image.getY(),image.getZ())<.001
					&& level.getEntity(image.getId())==null && a.shows(image.getId(),k),"Missing or physical "+k+" image");
		}
		h.assertTrue(level.getEntitiesOfClass(ItemEntity.class,new AABB(DESK).inflate(12,6,5)).isEmpty(),"Real dropped crystals");
		advance(server,12);
		h.assertTrue(a.beats().equals(ColourKingdom.ALL) && b.beats().isEmpty() && a.chimes()==1 && b.chimes()==0,
				"First beat missing, early or public");
		advance(server,1);
		var right=a.answer(h);
		h.assertTrue(a.chimes()==2 && a.tap(DESK,MAIN_HAND) && a.read(right)
				&& !b.read(right) && b.beats().isEmpty(),"Written and audible readings disagree or leaked");

		h.assertTrue(b.tap(DESK,MAIN_HAND),"Second lesson refused");
		var second=b.images();
		h.assertTrue(second.size()==7 && second.stream().noneMatch(q->first.stream().anyMatch(r->q.getId()==r.getId())),
				"Viewers shared an image");
		b.aim(level,ColourKingdom.GREEN);
		b.tap(socket(ColourKingdom.GREEN),MAIN_HAND);
		h.assertFalse(b.done() || b.dismissed(second),"Early brush decided the lesson");
		advance(server,13);
		var other=b.answer(h);
		var wrong=ColourKingdom.ALL.get((other.ordinal()+1)%7);
		b.aim(level,wrong);
		h.assertTrue(b.tap(socket(wrong),MAIN_HAND) && b.dismissed(second) && !b.done()
				&& !a.dismissed(first),"Incorrect brush rewarded or dismissed another reader");
		a.aim(level,right);
		h.assertFalse(a.tap(socket(right),OFF_HAND) || a.done(),"Offhand disarmed the fuse");
		h.assertTrue(a.tap(socket(right),MAIN_HAND) && a.dismissed(first) && a.done()
				&& a.p.getMainHandItem().is(Items.BRUSH) && !b.done(),"Winning brush failed or leaked");
		h.assertTrue(a.seconds()==45 && b.seconds()==35,"Wrong personal fuse lengths");
		interruptions(h,level,b);
		h.assertTrue(a.done() && !b.done() && a.seconds()==45,"Result changed after another reader retried");
		for (var k:ColourKingdom.ALL) h.assertTrue(LensVault.intact(level,k),"Changed "+k+" pedestal");
		fuses(h,level,a,b);
		h.succeed();
	}

	private static void interruptions(GameTestHelper h,ServerLevel level,Reader b) {
		var server=level.getServer();
		var images=b.restart(h,level);
		advance(server,13);
		var copy=b.answer(h);
		b.aim(level,copy);
		var claimed=socket(copy);
		String claim="lens_lesson_mount";
		h.assertTrue(PowerProtectionAdapters.register(claim,0,q->q.action()!=ProtectionAction.RITUAL
				|| q.level()!=level || !claimed.equals(q.position())),"Claim setup");
		try {
			b.tap(socket(copy),MAIN_HAND);
			h.assertTrue(!b.done() && b.dismissed(images),"Brushed a claimed mount");
		} finally {
			PowerProtectionAdapters.unregister(claim);
		}
		images=b.restart(h,level);
		advance(server,13);
		copy=b.answer(h);
		b.aim(level,copy);
		b.p.setItemInHand(OFF_HAND,new ItemStack(Items.AMETHYST_SHARD));
		b.tap(socket(copy),MAIN_HAND);
		h.assertTrue(!b.done() && b.dismissed(images),"Amethyst failed during a lesson");
		b.p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		images=b.restart(h,level);
		var cap=socket(ColourKingdom.BLUE).above();
		var original=level.getBlockState(cap);
		try {
			level.setBlock(cap,Blocks.AIR.defaultBlockState(),Block.UPDATE_CLIENTS);
			advance(server,1);
			h.assertTrue(b.dismissed(images),"Images survived a broken case");
			b.tap(DESK,MAIN_HAND);
			h.assertTrue(b.images().size()==7,"Started despite broken case");
		} finally {
			level.setBlock(cap,original,Block.UPDATE_CLIENTS);
		}
		images=b.restart(h,level);
		advance(server,599);
		h.assertFalse(b.dismissed(images),"Early timeout");
		advance(server,1);
		h.assertTrue(b.dismissed(images) && !b.done(),"Stale or rewarded timeout");
		images=b.restart(h,level);
		b.stand(level,LensVault.CHEST.east());
		advance(server,1);
		h.assertTrue(b.dismissed(images),"Images followed into the workroom");
	}

	private static void fuses(GameTestHelper h,ServerLevel level,Reader a,Reader b) {
		var server=level.getServer();
		for (var r:List.of(a,b)) {
			r.p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
			r.stand(level,ENTRY.above().south());
			h.assertTrue(r.tap(ENTRY,MAIN_HAND) && CinderCountermand.active(r.p),"Missing Cinder trial");
		}
		for (int age=1;age<=900;age++) {
			CinderCountermand.tick(server);
			if (age==699 || age==700 || age==899 || age==900)
				h.assertTrue(CinderCountermand.active(a.p)==(age<900) && CinderCountermand.active(b.p)==(age<700),
						"Wrong fuse at tick "+age);
		}
	}

	private static void advance(MinecraftServer server,int ticks) {
		for (int i=0;i<ticks;i++) LensLesson.tick(server);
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

		List<ClientboundAddEntityPacket> restart(GameTestHelper h,ServerLevel level) {
			stand(level,DESK.above());
			p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
			wire.runPendingTasks();
			wire.outboundMessages().removeIf(packet -> packet instanceof ClientboundLevelParticlesPacket
					|| packet instanceof ClientboundAddEntityPacket || packet instanceof ClientboundRemoveEntitiesPacket);
			h.assertTrue(tap(DESK,MAIN_HAND) && images().size()==7,"No fresh images on retry");
			return images();
		}

		void aim(ServerLevel level,ColourKingdom colour) {
			stand(level,socket(colour).below().south(2));
			p.setItemInHand(MAIN_HAND,new ItemStack(Items.BRUSH));
		}

		boolean done() { return PlayerPowers.get(p).realmMemories().contains(LensLesson.COMPLETE); }
		int seconds() { return LensLesson.seconds(PlayerPowers.get(p).realmMemories()); }

		private <T> List<T> sent(Class<T> type) {
			wire.runPendingTasks();
			return wire.outboundMessages().stream().filter(type::isInstance).map(type::cast).toList();
		}

		List<ClientboundAddEntityPacket> images() {
			return sent(ClientboundAddEntityPacket.class).stream().filter(q->q.getType()==EntityTypes.ITEM).toList();
		}

		boolean shows(int id,ColourKingdom k) {
			return sent(ClientboundSetEntityDataPacket.class).stream().anyMatch(q->q.id()==id
					&& q.packedItems().stream().anyMatch(v->v.value() instanceof ItemStack stack && stack.is(KingdomAnswers.stone(k))));
		}

		boolean dismissed(List<ClientboundAddEntityPacket> views) {
			var gone=sent(ClientboundRemoveEntitiesPacket.class);
			return views.stream().allMatch(view->gone.stream().anyMatch(q->q.entityIds().contains(view.getId())));
		}

		boolean read(ColourKingdom k) {
			return sent(ClientboundSystemChatPacket.class).stream().anyMatch(q->q.content().getString().contains(k.colourName()+" ··"));
		}

		long chimes() {
			return sent(ClientboundSoundPacket.class).stream().filter(q->q.getSound().value()==net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_CHIME).count();
		}

		List<ColourKingdom> beats() {
			var packets=sent(ClientboundLevelParticlesPacket.class);
			var seen=new java.util.ArrayList<ColourKingdom>();
			for (var q:packets) if (q.particle() instanceof TrailParticleOption trail)
				for (var k:ColourKingdom.ALL) if (trail.color()==k.colour()
						&& Math.abs(q.x()-socket(k).getX()-.5)<.01 && Math.abs(q.z()-socket(k).getZ()-.5)<.01) seen.add(k);
			return seen;
		}

		ColourKingdom answer(GameTestHelper h) {
			var signals=beats();
			h.assertTrue(signals.size()==8 && signals.subList(0,7).equals(ColourKingdom.ALL),"Missing second beat");
			return signals.getLast();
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
		reader.stand(level,DESK.above().east());
		return reader;
	}
}
