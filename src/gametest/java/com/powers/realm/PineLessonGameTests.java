package com.powers.realm;

import com.mojang.authlib.GameProfile;
import com.powers.PowersMod;
import com.powers.PowersWeapons;
import com.powers.item.ArtifactWeaponManager;
import com.powers.item.artifact.ArtifactAlignment;
import com.powers.player.PlayerPowers;
import com.powers.power.AbilityActivationService;
import com.powers.power.AmethystDampening;
import com.powers.power.PowerRegistry;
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
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LightningBolt;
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

import static com.powers.power.AbilityActivationService.Result.ACTIVATED;
import static com.powers.realm.worldgen.PineRing.BUTTON;
import static com.powers.realm.worldgen.PineRing.CENTRE;
import static com.powers.realm.worldgen.PineRing.station;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

/** Exercise both standard lightning inputs against the generated court on separate Survival connections. */
public final class PineLessonGameTests {
	@GameTest
	public void twoStudentsShareTheCourtButNeverTheThunder(GameTestHelper h) {
		var level=court(h);
		var a=student(h,level,"PineWest",-1);
		var b=student(h,level,"PineEast",1);
		var start=level.getBlockState(BUTTON);
		var data=PlayerPowers.get(a.p);
		int energy=data.energy();
		h.assertTrue(a.tap(OFF_HAND) && !a.ink(0) && !a.cast(0),"Offhand or a stray key started a drill");
		h.assertTrue(a.tap(MAIN_HAND) && a.ink(0) && !b.ink(0),"The first mark was missing or public");
		h.assertTrue(!a.cast(1) && a.ink(0) && a.heard("Missed"),"A wrong stone counted");
		b.stand(station(0).above().east().south());
		float health=b.p.getHealth();
		h.assertTrue(!a.cast(0) && a.heard("in the way") && b.p.getHealth()==health
				&& a.bolts().isEmpty() && a.ink(0),"A visitor was struck or ignored");
		b.stand(BUTTON.north(2).east());
		h.assertTrue(b.tap(MAIN_HAND) && b.ink(0),"No separate attempt for second visitor");
		h.assertTrue(a.cast(0) && !a.cast(0) && a.bolts().size()==1 && b.bolts().isEmpty()
				&& b.ink(0) && a.restored(0),"Repeated key, leaked bolt or shared target");
		h.assertTrue(b.cast(0) && !a.p.hasEffect(MobEffects.ABSORPTION) && !b.p.hasEffect(MobEffects.ABSORPTION)
				&& b.p.getHealth()==health,"Practice activated a Concord pulse");
		advance(level,8);
		h.assertTrue(a.ink(1) && b.ink(1) && a.removed() && b.removed(),"Marks did not move after the flash");
		b.p.setShiftKeyDown(true);
		h.assertTrue(b.tap(MAIN_HAND) && b.restored(1) && a.ink(1),"Stopping disturbed the other visitor");
		b.p.setShiftKeyDown(false);
		for (int i=1;i<5;i++) {
			h.assertTrue(a.ink(i) && !a.done() && a.cast(i) && a.restored(i),"Failed on mark "+i);
			advance(level,8);
		}
		h.assertTrue(a.done() && !b.done() && !a.cast(4) && a.bolts().size()==5 && a.removed(),
				"Completion, extra bolt or lingering flash");
		h.assertTrue(data.energy()==energy && data.cooldownReadyAt("powers:lightning_strike")==0,
				"Practice spent energy or created a real cooldown");
		data.setSkillLevel(a.p,5);
		h.assertTrue(a.tap(MAIN_HAND),"Could not practise again");
		a.p.setItemInHand(MAIN_HAND,PowersWeapons.weapon("heavenly_partisan").getDefaultInstance());
		h.assertTrue(ArtifactWeaponManager.select(a.p,ArtifactAlignment.LIGHT,"innate/lightning_strike",-1),
				"Could not select sword lightning");
		for (int i=0;i<5;i++) {
			a.look(i);
			h.assertTrue(ArtifactWeaponManager.activateSelected(a.p,ArtifactAlignment.LIGHT)==ACTIVATED
					&& a.restored(i),"Sword strike failed on "+i);
			advance(level,8);
		}
		h.assertTrue(a.bolts().size()==10 && a.removed() && data.realmMemories().stream()
				.filter(PineLesson.COMPLETE::equals).count()==1,"A replay duplicated the reward or leaked a bolt");
		for (int i=0;i<10;i++) {
			var packet=a.bolts().get(i);
			var expected=Vec3.atBottomCenterOf(station(i%5).above());
			h.assertTrue(expected.distanceToSqr(packet.getX(),packet.getY(),packet.getZ())<.001
					&& level.getEntity(packet.getId())==null,"Strike hit the roof or entered the server at "+i);
			h.assertTrue(level.getBlockState(station(i%5)).is(Blocks.CHISELED_STONE_BRICKS)
					&& level.getBlockState(station(i%5).above()).isAir(),"A target became physical");
		}
		h.assertTrue(level.getBlockState(BUTTON).equals(start) && level.getEntitiesOfClass(LightningBolt.class,
				new AABB(CENTRE).inflate(30)).isEmpty(),"Powered button or live lightning in the court");
		h.succeed();
	}

	@GameTest
	public void wardsTimeoutAndDepartureEraseTheInk(GameTestHelper h) {
		var level=court(h);
		var server=level.getServer();
		var a=student(h,level,"PineRain",0);
		a.p.setItemInHand(OFF_HAND,new ItemStack(Items.AMETHYST_SHARD));
		h.assertTrue(a.tap(MAIN_HAND) && !a.ink(0),"A shard allowed the drill");
		a.p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		AmethystDampening.update(a.p);
		h.assertTrue(a.tap(MAIN_HAND) && a.ink(0),"A removed shard still blocked the drill");
		String id="pine_private_claim";
		h.assertTrue(PowerProtectionAdapters.register(id,0,q->q.action()!=ProtectionAction.RITUAL
				|| !station(0).equals(q.position())),"Claim conflict");
		try {
			h.assertTrue(!a.cast(0) && a.restored(0) && a.bolts().isEmpty(),"A claim did not interrupt an aim");
		} finally {
			PowerProtectionAdapters.unregister(id);
		}
		h.assertTrue(a.tap(MAIN_HAND) && a.ink(0),"Did not recover after claim removal");
		advance(level,1199);
		h.assertTrue(a.ink(0) && a.tap(MAIN_HAND),"Expired early");
		advance(level,1);
		h.assertTrue(a.restored(0) && a.heard("Time.") && !a.cast(0),"A held button extended the minute");
		h.assertTrue(a.tap(MAIN_HAND) && a.cast(0),"Failed retry");
		a.stand(CENTRE.above().south(22));
		advance(level,1);
		h.assertTrue(a.removed() && !PineLesson.inRing(a.p) && AbilityActivationService.activationRoute(a.p,
				PowerRegistry.get("lightning_strike").ability())==AbilityActivationService.ActivationRoute.CAST,
				"Leaving did not restore normal lightning");
		a.stand(CENTRE.offset(16,17,0));
		h.assertFalse(PineLesson.inRing(a.p),"The sloping roof counted as inside the court");
		a.stand(BUTTON.north(2));
		h.assertTrue(a.tap(MAIN_HAND) && a.ink(0) && !a.done(),"A cancelled attempt retained progress");
		PineLesson.clear(server);
		h.assertTrue(a.restored(0) && !a.cast(0),"Clear retained a private tile");
		h.assertTrue(a.tap(MAIN_HAND) && a.ink(0),"Fresh lesson before disconnect");
		a.stand(CENTRE.above().south(22));
		server.getPlayerList().remove(a.p);
		advance(level,1);
		h.assertFalse(PineLesson.inRing(a.p),"An old session still owns a target after logout");
		h.succeed();
	}

	private static ServerLevel court(GameTestHelper h) {
		var server=h.getLevel().getServer();
		var level=server.getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		h.assertTrue(level!=null && level.getBlockState(CENTRE).is(Blocks.POLISHED_ANDESITE)
				&& level.getBlockState(BUTTON).is(Blocks.STONE_BUTTON),"Missing the Pine Ring entrance");
		for (int i=0;i<5;i++) h.assertTrue(level.getBlockState(station(i)).is(Blocks.CHISELED_STONE_BRICKS),
				"Missing station "+i);
		// The ray from the west starting spot spans both chunks either side of the northern mark.
		level.getBlockState(station(2).west());
		h.runBeforeTestEnd(()->PineLesson.clear(server));
		return level;
	}

	private static void advance(ServerLevel level,int ticks) {
		for (int i=0;i<ticks;i++) PineLesson.tick(level.getServer());
	}

	private record Student(ServerPlayer p,EmbeddedChannel wire) {
		void stand(BlockPos feet) {
			p.teleportTo(p.level(),feet.getX()+.5,feet.getY(),feet.getZ()+.5,Set.of(),180,15,false);
			p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
			p.setOnGround(true);
		}

		boolean tap(InteractionHand hand) {
			var hit=new BlockHitResult(Vec3.atCenterOf(BUTTON),Direction.UP,BUTTON,false);
			return UseBlockCallback.EVENT.invoker().interact(p,p.level(),hand,hit)==InteractionResult.SUCCESS;
		}

		void look(int i) {
			var aim=Vec3.atBottomCenterOf(station(i).above()).subtract(p.getEyePosition());
			p.setYRot((float)Math.toDegrees(Math.atan2(-aim.x,aim.z)));
			p.setXRot((float)-Math.toDegrees(Math.atan2(aim.y,aim.horizontalDistance())));
		}

		boolean cast(int i) {
			look(i);
			var power=PlayerPowers.get(p).getPower(0);
			return AbilityActivationService.activate(p,power.ability(),power.id().toString())==ACTIVATED;
		}

		boolean done() { return PlayerPowers.get(p).realmMemories().contains(PineLesson.COMPLETE); }

		<T> List<T> sent(Class<T> type) {
			wire.runPendingTasks();
			wire.flushOutbound();
			return wire.outboundMessages().stream().filter(type::isInstance).map(type::cast).toList();
		}

		boolean heard(String words) {
			return sent(ClientboundSystemChatPacket.class).stream().anyMatch(q->q.content().getString().contains(words));
		}

		List<ClientboundAddEntityPacket> bolts() {
			return sent(ClientboundAddEntityPacket.class).stream().filter(q->q.getType()==EntityTypes.LIGHTNING_BOLT).toList();
		}

		boolean removed() {
			var gone=sent(ClientboundRemoveEntitiesPacket.class);
			return bolts().stream().allMatch(q->gone.stream().anyMatch(r->r.entityIds().contains(q.getId())));
		}

		boolean ink(int i) { return shows(i,Blocks.CHISELED_POLISHED_BLACKSTONE); }
		boolean restored(int i) { return shows(i,Blocks.CHISELED_STONE_BRICKS); }

		private boolean shows(int i,Block stone) {
			var updates=sent(ClientboundBlockUpdatePacket.class).stream().filter(q->q.getPos().equals(station(i))).toList();
			return !updates.isEmpty() && updates.getLast().getBlockState().is(stone);
		}
	}

	private static Student student(GameTestHelper h,ServerLevel level,String name,int side) {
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
		PlayerPowers.get(p).setSlots(p,List.of("powers:lightning_strike","powers:flight","powers:fireball"));
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		var at=BUTTON.north(2).offset(side,0,0);
		p.teleportTo(level,at.getX()+.5,at.getY(),at.getZ()+.5,Set.of(),180,15,false);
		p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		p.setOnGround(true);
		return new Student(p,wire);
	}
}
