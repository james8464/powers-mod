package com.powers.realm;

import com.mojang.authlib.GameProfile;
import com.powers.PowerStatusEffects;
import com.powers.PowersMod;
import com.powers.entity.KingdomCitizen;
import com.powers.player.PlayerPowers;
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
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static com.powers.realm.CouncilFavours.BENCH;
import static com.powers.realm.CouncilFavours.BRICK;
import static com.powers.realm.CouncilFavours.COMPLETE;
import static com.powers.realm.CouncilFavours.EAST_SEAT;
import static com.powers.realm.CouncilFavours.GROVE;
import static com.powers.realm.CouncilFavours.LEDGER;
import static com.powers.realm.CouncilFavours.MELON;
import static com.powers.realm.CouncilFavours.OAK;
import static com.powers.realm.CouncilFavours.PORCH;
import static com.powers.realm.CouncilFavours.STALL;
import static com.powers.realm.CouncilFavours.WEST_SEAT;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

/** Two readers can answer differently without changing the waiting neighbours for each other. */
public final class CouncilFavoursGameTests {
	@GameTest(maxTicks=300)
	public void fourSmallFavours(GameTestHelper h) {
		var server=h.getLevel().getServer();
		var level=server.getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		h.assertTrue(level!=null && level.getBlockState(LEDGER).is(Blocks.LECTERN)
				&& level.getBlockState(GROVE).is(Blocks.LODESTONE),"Missing hall or grove");
		var homes=List.of(PORCH, STALL, OAK, BENCH);
		for (var pos:homes) {
			int x=pos.getX()>>4, z=pos.getZ()>>4;
			if (level.setChunkForced(x,z,true)) h.runBeforeTestEnd(() -> level.setChunkForced(x,z,false));
		}
		for (var pos:homes) for (int dx=-2;dx<=2;dx++) for (int dz=-2;dz<=2;dz++)
			level.getChunkAt(pos.offset(dx*16,0,dz*16));
		h.startSequence().thenWaitUntil(() -> h.assertTrue(homes.stream().allMatch(level::isPositionEntityTicking),
				"Residents' streets failed to load")).thenExecute(() -> visit(h,level));
	}

	private void visit(GameTestHelper h,ServerLevel level) {
		var server=level.getServer();
		var progress=new RealmLandmarkSavedData();
		var porch=settle(h,level,progress,PORCH);
		var flower=settle(h,level,progress,STALL);
		var quiet=settle(h,level,progress,OAK);
		var clerk=settle(h,level,progress,BENCH);
		var a=reader(h,"Bramble");
		var b=reader(h,"Rowan");
		a.stand(server.overworld(),LEDGER.south());
		h.assertFalse(a.tap(LEDGER,MAIN_HAND),"Overworld interaction intercepted");
		a.stand(level,GROVE.above());
		h.assertTrue(a.tap(GROVE,MAIN_HAND) && !a.log().contains(COMPLETE)
				&& !a.p.hasEffect(MobEffects.SPEED),"Early reward");
		a.stand(level,BENCH.west());
		a.ask(clerk);
		h.assertFalse(a.log().contains(CouncilFavours.RETURN),"Unseen invitation delivered");
		a.stand(level,PORCH.north());
		a.ask(porch);
		h.assertTrue(a.lines("forked one")==1 && b.lines("forked one")==0,"A question was lost or leaked");
		a.p.setItemInHand(OFF_HAND,new ItemStack(Items.STICK));
		a.p.interactOn(porch,OFF_HAND,Vec3.ZERO);
		a.hold(Items.WHITE_TULIP);
		a.ask(porch);
		h.assertFalse(a.log().contains(CouncilFavours.STICK) || a.log().contains(CouncilFavours.WHITE),
				"Offhand or wrong resident completed a favour");
		a.p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		a.hold(Items.STICK);
		a.ask(porch);
		a.ask(porch);
		h.assertTrue(a.log().contains(CouncilFavours.STICK) && a.lines("catapult")==1 && a.held(Items.STICK)
				&& !b.log().contains(CouncilFavours.STICK),"Stick taken, shared or repeated");
		a.stand(level,STALL.south());
		b.stand(level,STALL.south(2));
		a.hold(Items.WHITE_TULIP);
		b.hold(Items.ORANGE_TULIP);
		a.ask(flower);
		b.ask(flower);
		h.assertTrue(a.held(Items.WHITE_TULIP) && b.held(Items.ORANGE_TULIP)
				&& a.log().contains(CouncilFavours.WHITE) && !a.log().contains(CouncilFavours.ORANGE)
				&& b.log().contains(CouncilFavours.ORANGE) && !b.log().contains(CouncilFavours.WHITE),
				"Flower was taken or the answers crossed");
		a.hold(Items.ORANGE_TULIP);
		a.ask(flower);
		h.assertFalse(a.log().contains(CouncilFavours.ORANGE),"Second flower overwrote the first answer");
		a.clear();
		ledger(h,level,a,b);
		a.stand(level,OAK.east());
		a.ask(quiet);
		h.assertFalse(a.log().contains(CouncilFavours.QUIET),"Standing counted as crouching");
		a.p.setShiftKeyDown(true);
		a.ask(quiet);
		a.p.setShiftKeyDown(false);
		h.assertTrue(a.log().contains(CouncilFavours.QUIET),"Quiet missed");
		a.stand(level,BENCH.west());
		a.ask(clerk);
		h.assertTrue(a.log().contains(CouncilFavours.RETURN) && a.lines("grove lodestone")==1,
				"Invitation failed to point toward grove");
		reward(h,level,a,b);

		// A different order, after the first reader has already finished.
		b.clear();
		b.stand(level,LEDGER.south());
		h.assertTrue(b.tap(LEDGER,MAIN_HAND),"First reader used up the ledger");
		b.stand(level,BENCH.west());
		b.ask(clerk);
		b.stand(level,OAK.east());
		b.p.setShiftKeyDown(true);
		b.ask(quiet);
		b.p.setShiftKeyDown(false);
		b.stand(level,PORCH.north());
		b.hold(Items.STICK);
		b.ask(porch);
		b.clear();
		b.stand(level,GROVE.above());
		h.assertTrue(b.tap(GROVE,MAIN_HAND) && b.log().contains(COMPLETE) && b.lines("Orange petals")==1
				&& a.lines("Orange petals")==0,"Second player lost their own ending");
		emptyStreets(h,level,List.of(porch,flower,quiet,clerk));
		h.succeed();
	}

	private static void emptyStreets(GameTestHelper h,ServerLevel level,List<KingdomCitizen> neighbours) {
		var late=reader(h,"Sparrow");
		late.stand(level,PORCH.north());
		late.hold(Items.STICK);
		h.assertTrue(late.tap(BRICK,MAIN_HAND) && !late.log().contains(CouncilFavours.STICK),
				"A fixture spoke over a present neighbour");
		neighbours.forEach(KingdomCitizen::discard);
		h.assertFalse(late.tap(BRICK,OFF_HAND),"Offhand comparison");
		late.hold(Items.WHITE_TULIP);
		h.assertFalse(late.tap(BRICK,MAIN_HAND),"Compared a flower against the stick");
		late.hold(Items.STICK);
		h.assertTrue(late.tap(BRICK,MAIN_HAND) && late.held(Items.STICK)
				&& late.log().contains(CouncilFavours.STICK),"Empty porch missed the stick");
		late.stand(level,STALL.west(4));
		late.hold(Items.WHITE_TULIP);
		String claim="council_empty_stall";
		h.assertTrue(PowerProtectionAdapters.register(claim,0,q -> q.action()!=ProtectionAction.RITUAL
				|| q.level()!=level || !STALL.equals(q.position())),"Claim conflict");
		try {
			late.tap(MELON,MAIN_HAND);
			h.assertFalse(late.log().contains(CouncilFavours.WHITE),"The stall bypassed its home claim");
		} finally {
			PowerProtectionAdapters.unregister(claim);
		}
		h.assertTrue(late.tap(MELON,MAIN_HAND) && late.held(Items.WHITE_TULIP)
				&& late.log().contains(CouncilFavours.WHITE),"Missing choice at the melon");
		late.hold(Items.ORANGE_TULIP);
		late.tap(MELON,MAIN_HAND);
		h.assertFalse(late.log().contains(CouncilFavours.ORANGE),"Replaced the first answer");
		late.stand(level,WEST_SEAT.south(2));
		late.p.setShiftKeyDown(true);
		h.assertFalse(late.tap(WEST_SEAT,MAIN_HAND),"Quiet accepted an occupied hand");
		late.clear();
		late.p.setShiftKeyDown(false);
		h.assertFalse(late.tap(WEST_SEAT,MAIN_HAND),"Standing counted at the empty bench");
		late.p.setShiftKeyDown(true);
		h.assertTrue(late.tap(WEST_SEAT,MAIN_HAND) && late.log().contains(CouncilFavours.QUIET),"Missed the empty bench");
		late.p.setShiftKeyDown(false);
		late.stand(level,BENCH);
		late.tap(EAST_SEAT,MAIN_HAND);
		h.assertFalse(late.log().contains(CouncilFavours.RETURN),"Skipped the ledger");
		late.stand(level,LEDGER.south());
		late.tap(LEDGER,MAIN_HAND);
		h.assertFalse(late.tap(EAST_SEAT,MAIN_HAND),"Invited the clerk from the attic");
		late.stand(level,BENCH);
		h.assertTrue(late.tap(EAST_SEAT,MAIN_HAND) && late.log().contains(CouncilFavours.RETURN),"No place for the invitation");
		late.stand(level,GROVE.above());
		h.assertTrue(late.tap(GROVE,MAIN_HAND) && late.log().contains(COMPLETE)
				&& late.p.hasEffect(MobEffects.SPEED),"Missing neighbours blocked a late arrival");
	}

	private static void ledger(GameTestHelper h,ServerLevel level,Reader a,Reader b) {
		h.assertFalse(a.tap(LEDGER,MAIN_HAND),"Remote use intercepted");
		a.stand(level,LEDGER.south());
		a.p.setItemInHand(OFF_HAND,new ItemStack(Items.WRITABLE_BOOK));
		h.assertFalse(a.tap(LEDGER,MAIN_HAND),"Offhand book blocked");
		a.p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		h.assertFalse(a.tap(LEDGER,OFF_HAND),"Offhand read the roll");
		var desk=level.getBlockState(LEDGER);
		try {
			level.setBlockAndUpdate(LEDGER,desk.setValue(LecternBlock.HAS_BOOK,true));
			h.assertFalse(a.tap(LEDGER,MAIN_HAND),"Real book blocked");
		} finally {
			level.setBlockAndUpdate(LEDGER,desk);
		}
		a.p.setItemInHand(OFF_HAND,new ItemStack(Items.AMETHYST_SHARD));
		a.tap(LEDGER,MAIN_HAND);
		a.p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		h.assertFalse(a.log().contains(CouncilFavours.READ),"Suppression bypass");
		h.assertTrue(a.tap(LEDGER,MAIN_HAND) && a.log().contains(CouncilFavours.READ)
				&& !b.log().contains(CouncilFavours.READ),"Ledger clue missing or shared");
	}

	private static void reward(GameTestHelper h,ServerLevel level,Reader a,Reader b) {
		a.stand(level,GROVE.above());
		b.stand(level,GROVE.above().south());
		var stone=level.getBlockState(GROVE);
		try {
			level.setBlockAndUpdate(GROVE,Blocks.STONE.defaultBlockState());
			h.assertFalse(a.tap(GROVE,MAIN_HAND),"Broken lodestone answered");
		} finally {
			level.setBlockAndUpdate(GROVE,stone);
		}
		String claim="grove_test";
		h.assertTrue(PowerProtectionAdapters.register(claim,0,q -> q.action()!=ProtectionAction.RITUAL
				|| q.level()!=level || !GROVE.equals(q.position())),"Claim conflict");
		try {
			a.tap(GROVE,MAIN_HAND);
			h.assertFalse(a.log().contains(COMPLETE) || a.p.hasEffect(MobEffects.SPEED),"Protected gift taken");
		} finally {
			PowerProtectionAdapters.unregister(claim);
		}
		a.p.addEffect(PowerStatusEffects.hidden(MobEffects.SPEED,400,2,false,true));
		a.tap(GROVE,MAIN_HAND);
		h.assertFalse(a.log().contains(COMPLETE),"Existing effect wasted the gift");
		a.p.removeEffect(MobEffects.SPEED);
		h.assertTrue(a.tap(GROVE,MAIN_HAND) && a.log().contains(COMPLETE)
				&& !b.log().contains(COMPLETE) && !b.p.hasEffect(MobEffects.SPEED),"Grove reward missing or shared");
		var speed=a.p.getEffect(MobEffects.SPEED);
		h.assertTrue(speed!=null && speed.getAmplifier()==0 && speed.getDuration()==2400,"Wrong reward");
		a.p.removeEffect(MobEffects.SPEED);
		a.tap(GROVE,MAIN_HAND);
		h.assertFalse(a.p.hasEffect(MobEffects.SPEED),"Grove paid twice");
	}

	private static KingdomCitizen settle(GameTestHelper h,ServerLevel level,RealmLandmarkSavedData progress,BlockPos feet) {
		var home=KingdomPopulation.streets(ColourKingdom.ORANGE).stream().filter(site -> site.feet().equals(feet))
				.findFirst().orElseThrow();
		level.getBlockState(feet);
		var box=new AABB(feet);
		var before=level.getEntitiesOfClass(KingdomCitizen.class,box);
		h.assertTrue(KingdomPopulation.settle(level,home,progress),"Blocked home at "+feet);
		h.assertFalse(KingdomPopulation.settle(level,home,progress),"Resident doubled at "+feet);
		var resident=level.getEntitiesOfClass(KingdomCitizen.class,box).stream()
				.filter(r -> !before.contains(r)).findFirst().orElseThrow();
		h.runBeforeTestEnd(resident::discard);
		h.assertTrue(resident.getHomePosition().equals(feet)
				&& resident.getMainHandItem().is(KingdomPopulation.cargo(home)),"Wrong home or cargo");
		return resident;
	}

	private record Reader(ServerPlayer p,EmbeddedChannel wire) {
		void stand(ServerLevel level,BlockPos feet) {
			level.getBlockState(feet);
			p.teleportTo(level,feet.getX()+.5,feet.getY(),feet.getZ()+.5,Set.of(),180,0,false);
			p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		}
		void ask(KingdomCitizen resident) { p.interactOn(resident,MAIN_HAND,Vec3.ZERO); }
		void clear() { p.setItemInHand(MAIN_HAND,ItemStack.EMPTY); }
		void hold(Item item) { p.setItemInHand(MAIN_HAND,new ItemStack(item,2)); }
		boolean held(Item item) { return p.getMainHandItem().is(item) && p.getMainHandItem().getCount()==2; }
		List<String> log() { return PlayerPowers.get(p).realmMemories(); }
		boolean tap(BlockPos pos,InteractionHand hand) {
			var hit=new BlockHitResult(Vec3.atCenterOf(pos).add(0,.5,0),Direction.UP,pos,false);
			return UseBlockCallback.EVENT.invoker().interact(p,p.level(),hand,hit)==InteractionResult.SUCCESS;
		}
		long lines(String text) {
			wire.runPendingTasks();
			return wire.outboundMessages().stream().filter(pk -> pk instanceof ClientboundSystemChatPacket chat
					&& chat.content().getString().contains(text)).count();
		}
	}

	private static Reader reader(GameTestHelper h,String name) {
		var server=h.getLevel().getServer();
		var profile=new GameProfile(UUID.randomUUID(),name);
		var cookie=CommonListenerCookie.createInitial(profile,false);
		var p=new ServerPlayer(server,server.overworld(),profile,cookie.clientInformation());
		var connection=new Connection(PacketFlow.SERVERBOUND);
		var wire=new EmbeddedChannel(connection);
		server.getPlayerList().placeNewPlayer(connection,p,cookie);
		h.runBeforeTestEnd(() -> {
			server.getPlayerList().remove(p);
			wire.finishAndReleaseAll();
		});
		p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		p.setGameMode(GameType.SURVIVAL);
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		return new Reader(p,wire);
	}
}
