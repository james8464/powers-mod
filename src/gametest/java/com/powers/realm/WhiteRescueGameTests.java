package com.powers.realm;

import com.mojang.authlib.GameProfile;
import com.powers.PowersEntities;
import com.powers.PowersMod;
import com.powers.StillMirrorBlock;
import com.powers.player.PlayerPowers;
import com.powers.power.state.MagicShieldManager;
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
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static com.powers.realm.WhiteRescue.COMPLETE;
import static com.powers.realm.WhiteRescue.EAST;
import static com.powers.realm.WhiteRescue.GUARD;
import static com.powers.realm.WhiteRescue.WEST;
import static com.powers.realm.worldgen.StillSea.WITNESS_RETURN;
import static com.powers.realm.worldgen.StillSea.WITNESS_STONE;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

/** Follow the painted floor over the real mirror. Only the two participants should see it change. */
public final class WhiteRescueGameTests {
	private static final BlockPos FRONT=GUARD.south(5);

	@GameTest
	public void onlyTheWitnessSeesTheTideAndReplayGrantsNoSecondMend(GameTestHelper h) {
		var l=reach(h);
		var a=visitor(h,l,"WestGlass",WEST);
		var b=visitor(h,l,"QuietGlass",WEST.west());
		a.tap(WEST,MAIN_HAND);
		a.tick(3);
		h.assertTrue(a.tides()==0,"Skipped the witness's question");
		a.promise(WhiteWitness.KEEP);
		a.tap(WEST,OFF_HAND);
		a.tick(3);
		h.assertTrue(a.tides()==0,"An offhand click began the run");
		a.start(false);
		h.assertTrue(l.getBlockState(FRONT).equals(StillMirrorBlock.surface()),"A real block changed");
		a.rescue(Direction.WEST);
		a.reward(25,true);
		b.reward(5,false);
		h.assertTrue(b.updates().isEmpty() && b.guards().isEmpty(),"The onlooker saw the scene");
		h.assertTrue(a.p.getInventory().countItem(Items.BRUSH)==1,"Brush consumed");
		a.stand(WEST);
		a.p.getInventory().setSelectedSlot(1);
		a.start(false);
		a.rescue(Direction.EAST);
		a.reward(25,true);
		h.succeed();
	}

	@GameTest
	public void onlyAnAcceptedFreshOfferBuysTime(GameTestHelper h) {
		var l=reach(h);
		var a=visitor(h,l,"Runner",WEST);
		var b=visitor(h,l,"Keeper",EAST);
		a.promise(WhiteWitness.LEND);
		b.promise(WhiteWitness.KEEP);
		b.offer();
		a.tick(165);
		a.p.setShiftKeyDown(true);
		a.tap(WEST,MAIN_HAND);
		a.tick(3);
		h.assertTrue(a.tides()==0 && b.tides()==0,"An expired offer still paired two visitors");
		a.p.setShiftKeyDown(false);
		var shields=MagicShieldManager.global();
		var owner=b.p.getUUID();
		long now=l.getServer().getTickCount();
		h.runBeforeTestEnd(()->shields.remove(owner));
		shields.raise(owner,a.p.getUUID(),50,now+500,true,true);
		shields.absorb(owner,30,now);
		b.offer();
		a.start(true);
		// At ordinary speed the front would reach the guard before this runner could arrive.
		a.tick(88);
		h.assertTrue(b.tides()>0,"Helper cannot see the danger");
		a.rescue();
		a.reward(25,true);
		b.reward(5,true);
		var ward=shields.snapshot(owner,now).orElseThrow();
		h.assertTrue(ward.integrity()==40 && ward.dark() && ward.reflective() && ward.expiresAt()==now+500
				&& ward.sourceOwner().equals(a.p.getUUID()),"Wrong mend or changed ward ownership");
		h.succeed();
	}

	@GameTest
	public void releasingTheEastPostForfeitsCreditButDoesNotTrapTheRunner(GameTestHelper h) {
		var l=reach(h);
		var a=visitor(h,l,"SouthStep",WEST);
		var b=visitor(h,l,"EastStep",EAST);
		a.promise(WhiteWitness.KEEP);
		b.promise(WhiteWitness.LEND);
		b.offer();
		a.start(true);
		a.tick(43);
		h.assertTrue(b.tides()>0,"Pair never formed");
		b.p.setShiftKeyDown(false);
		a.rescue();
		a.reward(25,true);
		b.reward(5,false);
		h.succeed();
	}

	@GameTest
	public void stoneClaimsAndAmethystAreRealBarriers(GameTestHelper h) {
		var l=reach(h);
		var a=visitor(h,l,"Gatekeeper",WEST);
		a.promise(WhiteWitness.KEEP);
		var head=GUARD.above(2);
		var old=l.getBlockState(head);
		l.setBlockAndUpdate(head,Blocks.STONE.defaultBlockState());
		try { a.tap(WEST,MAIN_HAND); a.tick(3); }
		finally { l.setBlockAndUpdate(head,old); }
		h.assertTrue(a.tides()==0,"A rescue began inside a wall");
		a.start(false);
		String claim="white_rescue_guard";
		h.assertTrue(PowerProtectionAdapters.register(claim,0,q->q.action()!=ProtectionAction.RITUAL
				|| !GUARD.equals(q.position())),"Claim conflict");
		try { a.tick(12); }
		finally { PowerProtectionAdapters.unregister(claim); }
		a.reward(5,false);
		a.start(false);
		a.p.setItemInHand(OFF_HAND,new ItemStack(Items.AMETHYST_SHARD));
		a.tick(2);
		a.reward(5,false);
		h.succeed();
	}

	@GameTest
	public void missingTheGuardAllowsRetryAndExit(GameTestHelper h) {
		var l=reach(h);
		var a=visitor(h,l,"ReturnGlass",WEST);
		a.promise(WhiteWitness.LEND);
		a.start(false);
		a.tick(105);
		a.reward(5,false);
		a.start(false);
		a.p.getInventory().setSelectedSlot(2);
		a.walk(Direction.EAST,2);
		h.assertTrue(a.tap(WITNESS_RETURN,MAIN_HAND) && a.p.blockPosition().equals(WITNESS_STONE.above()),
				"The run intercepted the ordinary exit");
		a.tick(2);
		a.reward(5,false);
		h.succeed();
	}

	private record Reader(GameTestHelper h,ServerPlayer p,EmbeddedChannel wire) {
		void promise(String answer) {
			PlayerPowers.get(p).discoverRealmMemory(answer);
		}

		boolean tap(BlockPos pos,InteractionHand hand) {
			var hit=new BlockHitResult(Vec3.atCenterOf(pos).add(0,.5,0),Direction.UP,pos,false);
			return UseBlockCallback.EVENT.invoker().interact(p,p.level(),hand,hit)==InteractionResult.SUCCESS;
		}

		void offer() {
			p.setShiftKeyDown(true);
			h.assertTrue(tap(EAST,MAIN_HAND),"Missing helper interaction");
		}

		void start(boolean paired) {
			long before=tides();
			int count=guards().size();
			p.setShiftKeyDown(paired);
			h.assertTrue(tap(WEST,MAIN_HAND),"Missing brush interaction");
			p.setShiftKeyDown(false);
			tick(2);
			h.assertTrue(tides()>before && guards().size()>count,"No private front or guard after the brush");
		}

		void tick(int n) {
			for (int i=0;i<n;i++) WhiteRescue.tick(p.level().getServer());
		}

		void stand(BlockPos tile) {
			p.setPos(Vec3.atBottomCenterOf(tile.above()));
			p.setOnGround(true);
		}

		void walk(Direction direction,int blocks) {
			for (int i=0;i<4*blocks;i++) {
				p.setPos(p.position().add(direction.getStepX()*.25,0,direction.getStepZ()*.25));
				p.setOnGround(true);
				tick(1);
			}
		}

		void rescue() { rescue(null); }

		void rescue(Direction side) {
			boolean won=PlayerPowers.get(p).realmMemories().contains(COMPLETE);
			p.getInventory().setSelectedSlot(2);
			walk(Direction.EAST,2);
			walk(Direction.SOUTH,6);
			h.assertTrue(p.blockPosition().equals(GUARD.above()),"Missing the guard");
			int guard=guards().getLast();
			tick(18);
			h.assertFalse(removed(guard),"Less than one second freed the guard");
			tick(2);
			h.assertTrue(removed(guard),"Holding still on the amber tile did not free the guard");
			h.assertTrue(won==PlayerPowers.get(p).realmMemories().contains(COMPLETE),"Memory changed before return");
			if (side!=null) walk(side,2);
			walk(Direction.NORTH,6);
		}

		<T> List<T> sent(Class<T> type) {
			wire.runPendingTasks();
			wire.flushOutbound();
			return wire.outboundMessages().stream().filter(type::isInstance).map(type::cast).toList();
		}

		List<Integer> guards() {
			return sent(ClientboundAddEntityPacket.class).stream().filter(q->q.getType()==PowersEntities.RADIANT_SENTINEL)
					.map(ClientboundAddEntityPacket::getId).toList();
		}

		List<ClientboundBlockUpdatePacket> updates() {
			return sent(ClientboundBlockUpdatePacket.class).stream().filter(q->q.getPos().getY()==FRONT.getY()
							&& q.getPos().distSqr(GUARD)<=144).toList();
		}

		long tides() {
			return updates().stream().filter(q->FRONT.equals(q.getPos()) && q.getBlockState().is(Blocks.CONCRETE.black())).count();
		}

		boolean removed(int id) {
			return sent(ClientboundRemoveEntitiesPacket.class).stream().anyMatch(q->q.entityIds().contains(id));
		}

		void reward(int energy,boolean won) {
			var data=PlayerPowers.get(p);
			h.assertTrue(data.energy()==energy && data.realmMemories().stream().filter(COMPLETE::equals).count()==(won?1:0),
					p.getScoreboardName()+" got "+data.energy()+" energy and "+data.realmMemories());
			for (int id:guards()) h.assertTrue(p.level().getEntity(id)==null && removed(id),"Left a guard behind");
			for (var crest:sent(ClientboundAddEntityPacket.class))
				if (crest.getType()==net.minecraft.world.entity.EntityTypes.BLOCK_DISPLAY)
					h.assertTrue(removed(crest.getId()) && p.level().getEntity(crest.getId())==null,"A crest remained after rescue");
			var last=new HashMap<BlockPos,ClientboundBlockUpdatePacket>();
			for (var packet:updates()) last.put(packet.getPos(),packet);
			last.forEach((pos,packet)->h.assertTrue(p.level().getBlockState(pos).equals(packet.getBlockState()),
					"Unrestored floor at "+pos));
		}
	}

	private static ServerLevel reach(GameTestHelper h) {
		var l=h.getLevel().getServer().getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		h.assertTrue(l!=null && l.getBlockState(WITNESS_RETURN).is(Blocks.LODESTONE)
				&& l.getBlockState(WITNESS_STONE).is(Blocks.LODESTONE) && l.getBlockState(WEST).is(Blocks.GOLD_BLOCK)
				&& l.getBlockState(EAST).is(Blocks.GOLD_BLOCK) && l.getBlockState(GUARD).equals(StillMirrorBlock.surface())
				&& l.getBlockState(FRONT).equals(StillMirrorBlock.surface()),"Missing markers in the White Reach");
		h.runBeforeTestEnd(()->WhiteRescue.clear(l.getServer()));
		return l;
	}

	private static Reader visitor(GameTestHelper h,ServerLevel level,String name,BlockPos tile) {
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
		p.teleportTo(level,tile.getX()+.5,tile.getY()+1,tile.getZ()+.5,Set.of(),0,90,false);
		p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		p.setOnGround(true);
		p.getInventory().setSelectedSlot(2);
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		if (tile.equals(WEST)) {
			p.getInventory().setSelectedSlot(1);
			p.setItemInHand(MAIN_HAND,new ItemStack(Items.BRUSH));
		}
		var data=PlayerPowers.get(p);
		data.discoverRealmMemory(StillSeaTrial.COMPLETE);
		data.transferEnergyBalance(5);
		return new Reader(h,p,wire);
	}
}
