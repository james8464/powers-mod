package com.powers.realm;

import com.mojang.authlib.GameProfile;
import com.powers.PowersMod;
import com.powers.player.PlayerPowers;
import com.powers.power.AbilityActivationService;
import com.powers.power.AmethystDampening;
import com.powers.power.PowerTargeting;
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
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static com.powers.realm.worldgen.CinderBank.BASE;
import static com.powers.realm.worldgen.CinderBreach.CENTRE;
import static com.powers.realm.worldgen.CinderBreach.EAST;
import static com.powers.realm.worldgen.CinderBreach.WEST;
import static com.powers.realm.worldgen.CinderYard.HORN;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

public final class CinderSignalGameTests {
	private static final BlockPos PAD=BASE.offset(0,6,-1);
	private static final BlockPos RINGER=HORN.west(2).below();

	@GameTest
	public void twoVisitorsGroundTheBreachWithoutEnrollingTheStreet(GameTestHelper h) {
		var level=court(h);
		var a=visitor(h,level,-2);
		var b=visitor(h,level,0);
		var guest=visitor(h,level,2);
		int energy=PlayerPowers.get(a.p).energy();
		guest.tap(MAIN_HAND,false);
		h.assertFalse(guest.cast(CENTRE),"Airborne ringing counted");
		guest.tap(OFF_HAND);
		h.assertFalse(guest.cast(CENTRE),"Offhand enrolled a passer-by");
		guest.p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		guest.tap(MAIN_HAND);
		guest.p.setItemInHand(OFF_HAND,new ItemStack(Items.PUFFERFISH));
		h.assertFalse(guest.cast(CENTRE),"Bringing the fish after ringing worked");
		guest.p.setItemInHand(MAIN_HAND,new ItemStack(Items.STICK));
		guest.tap(MAIN_HAND);
		guest.p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		h.assertFalse(guest.cast(CENTRE),"Occupied main hand started the signal");
		h.assertTrue(a.tap(MAIN_HAND) && b.tap(MAIN_HAND),"Two visitors could not ring the bell");
		h.assertTrue(a.shown() && b.shown() && !guest.shown(),"The veil did not follow consent");
		h.assertFalse(a.cast(WEST),"A side strike counted first");
		h.assertFalse(guest.cast(CENTRE),"Passer-by contributed after others rang");
		h.assertTrue(a.cast(CENTRE),"Centre rod did not open the circuit");
		h.assertFalse(b.cast(CENTRE.below()),"The centre counted twice via its gold base");
		h.assertTrue(b.cast(WEST.below()),"Second visitor did not share centre progress");
		h.assertFalse(a.cast(WEST),"A repeated west strike counted");
		h.assertFalse(a.done() || b.done() || guest.done(),"Early completion");
		h.assertTrue(a.cast(EAST),"Last rod failed");
		advance(level);
		h.assertTrue(a.done() && b.done() && !guest.done(),"Wrong recipients of shared completion");
		h.assertFalse(a.cast(CENTRE),"A completed circuit stayed armed");
		h.assertTrue(a.flashes()==3 && b.flashes()==3 && guest.flashes()==0,"Missing, duplicate or public lightning");
		h.assertTrue(a.cleared() && b.cleared(),"A bolt or part of the veil survived completion");
		h.assertTrue(PlayerPowers.get(a.p).energy()==energy
				&& PlayerPowers.get(a.p).cooldownReadyAt("powers:lightning_strike")==0,
				"The signal consumed a real lightning cast");
		h.assertTrue(level.getEntitiesOfClass(LightningBolt.class,new AABB(CENTRE).inflate(25)).isEmpty(),
				"Live lightning reached the court");
		h.succeed();
	}

	@GameTest
	public void wardsAndBrokenSupportsCancelTheSignal(GameTestHelper h) {
		var level=court(h);
		var a=visitor(h,level,-1);
		var b=visitor(h,level,1);
		String claim="cinder_bell_claim_test";
		h.assertTrue(PowerProtectionAdapters.register(claim,0,q->q.action()!=ProtectionAction.RITUAL
				|| !HORN.equals(q.position())),"Claim conflict");
		try {
			a.tap(MAIN_HAND);
		} finally {
			PowerProtectionAdapters.unregister(claim);
		}
		h.assertFalse(a.cast(CENTRE),"Bell claim failed to veto enrolment");
		h.assertTrue(a.tap(MAIN_HAND) && a.cast(CENTRE),"Failed to recover after claim");
		var support=level.getBlockState(HORN.below());
		try {
			level.setBlockAndUpdate(HORN.below(),Blocks.STONE.defaultBlockState());
			advance(level);
		} finally {
			level.setBlockAndUpdate(HORN.below(),support);
		}
		h.assertTrue(a.cleared() && !a.cast(WEST),"Replacing the pedestal preserved the old circuit");
		h.assertTrue(a.tap(MAIN_HAND) && !a.cast(WEST) && a.cast(CENTRE),"Retry retained the first hit");
		a.p.getInventory().setItem(7,new ItemStack(Items.AMETHYST_SHARD));
		advance(level);
		a.p.getInventory().setItem(7,ItemStack.EMPTY);
		AmethystDampening.update(a.p);
		h.assertTrue(a.cleared() && !a.cast(EAST),"An interrupted visitor resumed without ringing");
		h.assertTrue(b.tap(MAIN_HAND) && b.cast(CENTRE),"Could not start a solo attempt");
		level.getServer().getPlayerList().remove(b.p);
		advance(level);
		b=visitor(h,level,1);
		h.assertTrue(a.tap(MAIN_HAND) && !a.cast(EAST),"A solo traveller left progress behind on logout");
		h.assertTrue(b.tap(MAIN_HAND) && b.cast(CENTRE.below())
				&& a.cast(EAST),"Could not retry with the east rod first");
		b.stand(BASE.offset(0,1,60));
		h.assertFalse(CinderSignal.inCourt(b.p),"Court extended past the road");
		advance(level);
		h.assertTrue(a.cast(WEST) && a.done() && !b.done(),"Absent partner earned credit or cancelled the other player");
		h.succeed();
	}

	private static void advance(ServerLevel level) {
		for (int i=0;i<20;i++) CinderSignal.tick(level.getServer());
	}

	private static ServerLevel court(GameTestHelper h) {
		var server=h.getLevel().getServer();
		var level=server.getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		h.runBeforeTestEnd(()->CinderSignal.clear(server));
		// Load the approach, the three terminals and the first chunk of the arch behind the centre.
		for (var pos:List.of(HORN,PAD,WEST,EAST,CENTRE,CENTRE.north(10),BASE.south(60))) level.getChunkAt(pos);
		h.assertTrue(level.getBlockState(HORN).is(Blocks.BELL)
				&& level.getBlockState(HORN.below()).is(Blocks.CHISELED_POLISHED_BLACKSTONE),"Missing signal bell");
		for (var pos:List.of(WEST,CENTRE,EAST)) h.assertTrue(
				level.getBlockState(pos).is(Blocks.LIGHTNING_ROD.waxed().unaffected())
				&& level.getBlockState(pos.below()).is(Blocks.GOLD_BLOCK),"Missing terminal "+pos);
		return level;
	}

	private static Visitor visitor(GameTestHelper h,ServerLevel level,int side) {
		var server=level.getServer();
		var id=UUID.randomUUID();
		var profile=new GameProfile(id,"cinder-"+id.toString().substring(0,8));
		var cookie=CommonListenerCookie.createInitial(profile,false);
		var p=new ServerPlayer(server,server.overworld(),profile,cookie.clientInformation());
		var connection=new Connection(PacketFlow.SERVERBOUND);
		var wire=new EmbeddedChannel(connection);
		server.getPlayerList().placeNewPlayer(connection,p,cookie);
		h.runBeforeTestEnd(()->{
			if (server.getPlayerList().getPlayer(id)==p) server.getPlayerList().remove(p);
			wire.finishAndReleaseAll();
		});
		p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		p.setGameMode(GameType.SURVIVAL);
		PlayerPowers.get(p).setSlots(p,List.of("powers:lightning_strike","powers:flight","powers:fireball"));
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		p.setItemInHand(OFF_HAND,new ItemStack(Items.PUFFERFISH));
		var guest=new Visitor(h,level,p,BASE.offset(side,1,37),wire);
		guest.stand(guest.road);
		return guest;
	}

	private record Visitor(GameTestHelper h,ServerLevel level,ServerPlayer p,BlockPos road,EmbeddedChannel wire) {
		void stand(BlockPos feet) {
			p.teleportTo(level,feet.getX()+.5,feet.getY(),feet.getZ()+.5,Set.of(),180,0,false);
			p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
			p.setOnGround(true);
		}

		boolean tap(InteractionHand hand) { return tap(hand,true); }

		boolean tap(InteractionHand hand,boolean grounded) {
			stand(grounded?RINGER:RINGER.above());
			p.setOnGround(grounded);
			h.assertTrue(RealmTether.visible(p,HORN),"Belfry blocks the west approach");
			var hit=new BlockHitResult(Vec3.atCenterOf(HORN),Direction.WEST,HORN,false);
			var result=UseBlockCallback.EVENT.invoker().interact(p,level,hand,hit);
			stand(road);
			return result==InteractionResult.SUCCESS;
		}

		boolean cast(BlockPos pos) {
			stand(PAD);
			h.assertTrue(CinderSignal.inCourt(p),"Unprotected firing pad");
			var aim=Vec3.atCenterOf(pos).subtract(p.getEyePosition());
			p.setYRot((float)Math.toDegrees(Math.atan2(-aim.x,aim.z)));
			p.setXRot((float)-Math.toDegrees(Math.atan2(aim.y,aim.horizontalDistance())));
			var hit=PowerTargeting.raycast(p,aim.length()+1);
			h.assertTrue(hit instanceof BlockHitResult block && hit.getType()==HitResult.Type.BLOCK
					&& block.getBlockPos().equals(pos),"Blocked shot at "+pos+" by "+hit);
			var power=PlayerPowers.get(p).getPower(0);
			var result=AbilityActivationService.activate(p,power.ability(),power.id().toString());
			stand(road);
			return result==AbilityActivationService.Result.ACTIVATED;
		}

		<T> List<T> sent(Class<T> type) {
			wire.runPendingTasks();
			wire.flushOutbound();
			return wire.outboundMessages().stream().filter(type::isInstance).map(type::cast).toList();
		}

		boolean shown() {
			return sent(ClientboundAddEntityPacket.class).stream().anyMatch(q->q.getType()==EntityTypes.BLOCK_DISPLAY);
		}

		long flashes() {
			return sent(ClientboundAddEntityPacket.class).stream().filter(q->q.getType()==EntityTypes.LIGHTNING_BOLT).count();
		}

		boolean cleared() {
			var gone=sent(ClientboundRemoveEntitiesPacket.class);
			return sent(ClientboundAddEntityPacket.class).stream()
					.filter(q->q.getType()==EntityTypes.LIGHTNING_BOLT || q.getType()==EntityTypes.BLOCK_DISPLAY)
					.allMatch(q->level.getEntity(q.getId())==null && gone.stream().anyMatch(r->r.entityIds().contains(q.getId())));
		}

		boolean done() { return PlayerPowers.get(p).realmMemories().contains(CinderSignal.COMPLETE); }
	}
}
