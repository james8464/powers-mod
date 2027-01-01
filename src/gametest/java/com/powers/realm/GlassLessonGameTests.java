package com.powers.realm;

import com.mojang.authlib.GameProfile;
import com.powers.PowersEntities;
import com.powers.PowersMod;
import com.powers.entity.KingdomCitizen;
import com.powers.player.PlayerPowers;
import com.powers.player.SkillSystem;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import io.netty.channel.embedded.EmbeddedChannel;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.TrailParticleOption;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static com.powers.realm.GlassLesson.BELL;
import static com.powers.realm.GlassLesson.EAST;
import static com.powers.realm.GlassLesson.WEST;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

/** The register and both traces belong to each reader, even in a shared room. */
public final class GlassLessonGameTests {
	private static void regroup(GameTestHelper h,ServerLevel level,Reader a,Reader b) {
		var post=new BlockPos(801,87,-4566);
		h.assertTrue(level.getBlockState(post).is(Blocks.LODESTONE),"Missing trail marker");
		var hit=new BlockHitResult(Vec3.atCenterOf(post).add(0,.5,0),Direction.UP,post,false);
		for (var reader:List.of(a,b)) {
			reader.stand(level,post.west(reader==a?1:2));
			var player=reader.player;
			player.setItemInHand(MAIN_HAND,new ItemStack(Items.COMPASS));
			h.assertFalse(reader.tap(post,MAIN_HAND),"A ritual swallowed a compass use");
			var result=player.gameMode.useItemOn(player,level,player.getMainHandItem(),MAIN_HAND,hit);
			h.assertTrue(result.consumesAction(),"The compass could not bind");
		}
		for (var reader:List.of(a,b)) {
			var tracker=reader.player.getMainHandItem().get(DataComponents.LODESTONE_TRACKER);
			h.assertTrue(tracker!=null && tracker.target().filter(GlobalPos.of(level.dimension(),post)::equals).isPresent(),
					"Both compasses must point to the same Middleworld post");
			h.assertTrue(!GlassLesson.started(reader.log()) && reader.energy()==0,"Binding advanced the investigation");
			reader.player.setItemInHand(MAIN_HAND,new ItemStack(Items.BRUSH));
		}
	}

	@GameTest(maxTicks=300)
	public void twoReadersTraceTheRescue(GameTestHelper h) {
		var server=h.getLevel().getServer();
		var wood=server.getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		h.assertTrue(wood!=null && wood.getBlockState(BELL).is(Blocks.BELL),"Missing quarantine bell");
		for (var pos:List.of(WEST,EAST)) h.assertTrue(wood.getBlockState(pos).is(Blocks.CHISELED_POLISHED_BLACKSTONE),
				"Missing floor mark at "+pos);
		var a=reader(h,"FirstPorter");
		var b=reader(h,"LastPorter");
		regroup(h,wood,a,b);
		a.stand(server.overworld(),BELL.below().south());
		h.assertFalse(a.tap(BELL,MAIN_HAND),"Overworld brush intercepted");
		a.stand(wood,BELL.below().south());
		b.stand(wood,BELL.below().south(2));
		a.player.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		h.assertFalse(a.tap(BELL,MAIN_HAND),"Ordinary bell use intercepted");
		a.player.setItemInHand(MAIN_HAND,new ItemStack(Items.BRUSH));
		a.player.setItemInHand(OFF_HAND,new ItemStack(Items.BRUSH));
		h.assertFalse(a.tap(BELL,OFF_HAND) || a.tap(WEST,MAIN_HAND),"Offhand or remote rubbing");
		a.player.setItemInHand(OFF_HAND,new ItemStack(Items.AMETHYST_SHARD));
		a.tap(BELL,MAIN_HAND);
		a.player.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		h.assertTrue(!GlassLesson.started(a.log()) && a.rings()==0,"Suppressed visitor heard the bell");
		a.twice(h,BELL);
		h.assertTrue(a.rings()==1 && b.rings()==0 && a.lines("solid gold block")==1
				&& b.lines("Night register")==0 && !GlassLesson.started(b.log()),"Bell or lesson leaked or repeated");

		a.stand(wood,WEST.above().south());
		b.stand(wood,WEST.above());
		String claim="glass_floor_test";
		h.assertTrue(PowerProtectionAdapters.register(claim,0,q -> q.action()!=ProtectionAction.RITUAL
				|| q.level()!=wood || !WEST.equals(q.position())),"Claim conflict");
		try {
			a.tap(WEST,MAIN_HAND);
		} finally {
			PowerProtectionAdapters.unregister(claim);
		}
		h.assertTrue(a.traces(WEST)==0 && a.lines("loom thread")==0,"Denied mark answered");
		a.twice(h,WEST);
		h.assertTrue(a.traces(WEST)==2 && a.traces(EAST)==0 && b.traces(WEST)==0
				&& a.lines("loom thread")==1 && b.lines("loom thread")==0 && a.energy()==0,
				"Trace repeated, shared or paid early");
		a.stand(wood,EAST.above().south());
		b.stand(wood,EAST.above());
		b.twice(h,EAST);
		h.assertTrue(a.traces(EAST)==0 && b.lines("spoon")==1 && b.rings()==0,
				"Floor clue needed a prerequisite or reached the wrong reader");
		a.twice(h,EAST);
		h.assertTrue(a.energy()==40 && b.energy()==0,"Reward escaped its reader");
		b.stand(wood,WEST.above().south());
		b.twice(h,WEST);
		h.assertTrue(b.energy()==0,"Two floor marks bypassed the register");
		var weaver=resident(h,wood,"weaver");
		b.stand(wood,weaver.getHomePosition().south());
		b.player.setItemInHand(MAIN_HAND,new ItemStack(Items.APPLE));
		b.player.interactOn(weaver,MAIN_HAND,Vec3.ZERO);
		h.assertTrue(b.player.getMainHandItem().is(Items.APPLE) && !b.log().contains(GlassLesson.SUPPER),
				"Offered supper before learning the register");
		b.player.setItemInHand(MAIN_HAND,new ItemStack(Items.BRUSH));
		b.stand(wood,BELL.below().south());
		b.twice(h,BELL);
		for (var reader:List.of(a,b)) {
			h.assertTrue(reader.rings()==1 && reader.traces(WEST)==2 && reader.traces(EAST)==2
					&& reader.lines("Both neighbours survived")==1 && reader.lines("Hold an apple")==1 && reader.energy()==40
					&& GlassLesson.guide(reader.log()).contains("cannot cure")
					&& !SkillSystem.hasDarknessTag(reader.player) && reader.player.getMainHandItem().getDamageValue()==0,
					"Non-private, renewable or hazardous lesson");
		}
		h.assertTrue(wood.getBlockState(BELL).is(Blocks.BELL)
				&& wood.getBlockState(WEST).is(Blocks.CHISELED_POLISHED_BLACKSTONE)
				&& wood.getBlockState(EAST).is(Blocks.CHISELED_POLISHED_BLACKSTONE),"Rubbing altered the house");
		supper(h,wood,a,b,weaver,resident(h,wood,"baker"));
		h.succeed();
	}

	private static KingdomCitizen resident(GameTestHelper h,ServerLevel level,String name) {
		var home=KingdomPopulation.streets(ColourKingdom.ORANGE).stream()
				.filter(site -> site.id().equals("neighbour_orange_"+name)).findFirst().orElseThrow();
		level.getBlockState(home.feet());
		var citizen=PowersEntities.KINGDOM_CITIZEN.create(level,EntitySpawnReason.STRUCTURE);
		h.assertTrue(KingdomDefenderPosts.place(level,home.feet(),citizen),"Blocked address for "+name);
		citizen.settle(home.kingdom(),home.feet(),home.eastWest());
		citizen.setItemInHand(MAIN_HAND,new ItemStack(KingdomPopulation.cargo(home)));
		h.assertTrue(level.addFreshEntity(citizen),"No citizen at "+home.feet());
		h.runBeforeTestEnd(citizen::discard);
		return citizen;
	}

	private static void supper(GameTestHelper h,ServerLevel level,Reader a,Reader b,KingdomCitizen weaver,KingdomCitizen baker) {
		var home=weaver.getHomePosition();
		a.stand(level,home.south());
		a.player.setItemInHand(MAIN_HAND,new ItemStack(Items.APPLE,2));
		a.player.setItemInHand(OFF_HAND,new ItemStack(Items.APPLE));
		a.player.interactOn(weaver,OFF_HAND,Vec3.ZERO);
		weaver.settle(ColourKingdom.ORANGE,home.east(2),true);
		a.player.interactOn(weaver,MAIN_HAND,Vec3.ZERO);
		weaver.settle(ColourKingdom.ORANGE,home,true);
		h.assertTrue(!a.log().contains(GlassLesson.SUPPER) && a.player.getMainHandItem().getCount()==2
				&& a.player.getOffhandItem().is(Items.APPLE),"Offhand or unrelated neighbour took the apple");

		for (var reader:List.of(a,b)) {
			var inventory=reader.player.getInventory();
			for (int i=0;i<inventory.getNonEquipmentItems().size();i++)
				if (inventory.getItem(i).isEmpty()) inventory.setItem(i,new ItemStack(Items.DIRT,64));
		}
		var pack=a.player.getInventory();
		a.player.interactOn(weaver,MAIN_HAND,Vec3.ZERO);
		h.assertTrue(!a.log().contains(GlassLesson.SUPPER) && a.lines("Make room")==1
				&& a.player.getMainHandItem().getCount()==2 && pack.countItem(Items.ORANGE_TULIP)==0,"Full pack lost payment");
		pack.setItem(35,new ItemStack(Items.ORANGE_TULIP,63));
		a.player.interactOn(weaver,MAIN_HAND,Vec3.ZERO);
		h.assertTrue(a.log().contains(GlassLesson.SUPPER) && a.player.getMainHandItem().getCount()==1
				&& pack.countItem(Items.ORANGE_TULIP)==64 && a.lines("Weaver ·")==1 && b.lines("Weaver ·")==0
				&& !b.log().contains(GlassLesson.SUPPER),"Tulip failed to stack or private hand-off leaked");
		a.stand(level,baker.getHomePosition().north());
		a.player.interactOn(baker,MAIN_HAND,Vec3.ZERO);
		h.assertTrue(a.player.getMainHandItem().is(Items.APPLE) && pack.countItem(Items.ORANGE_TULIP)==64
				&& a.lines("already sent supper")==1,"Second household accepted another payment");
		b.stand(level,baker.getHomePosition().north(2));
		b.player.setItemInHand(MAIN_HAND,new ItemStack(Items.APPLE));
		b.player.interactOn(baker,MAIN_HAND,Vec3.ZERO);
		h.assertTrue(b.log().contains(GlassLesson.SUPPER) && b.player.getMainHandItem().is(Items.ORANGE_TULIP)
				&& b.lines("Baker ·")==1 && a.lines("Baker ·")==0 && b.lines("gazebo pot")==1,
				"Second reader could not reuse the apple slot or received another reader’s reply");
	}

	private record Reader(ServerPlayer player,EmbeddedChannel wire) {
		void stand(ServerLevel level,BlockPos feet) {
			level.getBlockState(feet);
			player.teleportTo(level,feet.getX()+.5,feet.getY(),feet.getZ()+.5,Set.of(),180,0,false);
			player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		}

		boolean tap(BlockPos pos,InteractionHand hand) {
			var hit=new BlockHitResult(Vec3.atCenterOf(pos).add(0,.5,0),Direction.UP,pos,false);
			return UseBlockCallback.EVENT.invoker().interact(player,player.level(),hand,hit)==InteractionResult.SUCCESS;
		}

		void twice(GameTestHelper h,BlockPos pos) {
			h.assertTrue(tap(pos,MAIN_HAND) && tap(pos,MAIN_HAND),"Brush missed "+pos);
		}

		int energy() { return PlayerPowers.get(player).energy(); }
		List<String> log() { return PlayerPowers.get(player).realmMemories(); }

		long lines(String text) {
			wire.runPendingTasks();
			return wire.outboundMessages().stream().filter(p -> p instanceof ClientboundSystemChatPacket chat
					&& chat.content().getString().contains(text)).count();
		}

		long rings() {
			wire.runPendingTasks();
			return wire.outboundMessages().stream().filter(p -> p instanceof ClientboundSoundPacket sound
					&& sound.getSound().value()==SoundEvents.BELL_BLOCK
					&& BlockPos.containing(sound.getX(),sound.getY(),sound.getZ()).equals(BELL)).count();
		}

		long traces(BlockPos pos) {
			wire.runPendingTasks();
			return wire.outboundMessages().stream().filter(p -> p instanceof ClientboundLevelParticlesPacket fx
					&& fx.particle() instanceof TrailParticleOption t && t.duration()==34
					&& BlockPos.containing(fx.x(),fx.y(),fx.z()).equals(pos.above())
					&& BlockPos.containing(t.target()).equals(pos.above(2))).count();
		}
	}

	private static Reader reader(GameTestHelper h,String name) {
		var server=h.getLevel().getServer();
		var profile=new GameProfile(UUID.randomUUID(),name);
		var cookie=CommonListenerCookie.createInitial(profile,false);
		var player=new ServerPlayer(server,server.overworld(),profile,cookie.clientInformation());
		var connection=new Connection(PacketFlow.SERVERBOUND);
		var wire=new EmbeddedChannel(connection);
		server.getPlayerList().placeNewPlayer(connection,player,cookie);
		h.runBeforeTestEnd(() -> {
			server.getPlayerList().remove(player);
			wire.finishAndReleaseAll();
		});
		player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		player.setGameMode(GameType.SURVIVAL);
		player.setItemInHand(MAIN_HAND,new ItemStack(Items.BRUSH));
		PlayerPowers.get(player).emptyEnergy();
		return new Reader(player,wire);
	}
}
