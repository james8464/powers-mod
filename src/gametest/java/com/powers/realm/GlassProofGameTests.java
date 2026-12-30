package com.powers.realm;

import com.mojang.authlib.GameProfile;
import com.powers.PowersEntities;
import com.powers.PowersMod;
import com.powers.player.PlayerPowers;
import com.powers.realm.worldgen.LibraryVault;
import com.powers.testing.TestingOverrides;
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
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static com.powers.realm.GlassProof.DOOR;
import static com.powers.realm.GlassProof.STAMP;
import static com.powers.realm.GlassProof.LANDING;
import static net.minecraft.world.InteractionHand.MAIN_HAND;

/** Make the deduction from the packets alone, as a player would. */
public final class GlassProofGameTests {
	@GameTest
	public void onlyTheAccuserGetsTheKey(GameTestHelper h) {
		var l=street(h);
		var a=reader(h,l,"Mason");
		var b=reader(h,l,"Joiner");
		var floor=l.getBlockState(STAMP);
		a.use(STAMP);
		h.assertTrue(a.drawn()==3 && b.drawn()==0,"Line was not private "+a.drawn()+"/"+b.drawn());
		int empty=a.inspect(h);
		h.assertTrue(a.drawn()==9 && b.drawn()==0,"A third proof appeared or leaked");
		a.look(empty);
		a.p.setShiftKeyDown(true);
		a.tick(14);
		h.assertFalse(a.solved(),"Accepted before a sustained accusation");
		a.tick(1);
		h.assertTrue(a.solved() && !b.solved() && a.drawn()==18,"Glass, clue or privacy lost");
		for (var id:a.images()) h.assertTrue(l.getEntity(id)==null,"Solid display added to the street");
		a.tick(32);
		h.assertTrue(a.gone()==1,"Cell should still be visible after the impostor vanishes");
		a.tick(18);
		h.assertTrue(a.gone()==18 && b.gone()==0 && l.getBlockState(STAMP)==floor,"Remnants at the crossing");
		b.use(STAMP);
		int honest=(b.inspect(h)+1)%3;
		b.look(honest);
		b.p.setShiftKeyDown(true);
		b.tick(15);
		h.assertTrue(!b.solved() && b.gone()==9,"Wrong choice rewarded or left images behind");
		b.p.setShiftKeyDown(false);
		b.use(STAMP);
		h.assertTrue(b.drawn()==12,"No retry");
		GlassProof.clear(l.getServer());
		h.assertTrue(b.gone()==12,"Shutdown left an actor in the street");
		h.succeed();
	}

	@GameTest
	public void barriersAndClaimsEndTheHearing(GameTestHelper h) {
		var l=street(h);
		var a=reader(h,l,"Builder");
		var wall=STAMP.offset(-2,2,0);
		var obstacle=GlassProof.post(1).above();
		l.setBlockAndUpdate(obstacle,Blocks.STONE.defaultBlockState());
		try { a.use(STAMP); }
		finally { l.setBlockAndUpdate(obstacle,Blocks.AIR.defaultBlockState()); }
		h.assertTrue(a.drawn()==0,"Trial started inside a wall");
		a.use(STAMP);
		a.look(1);
		l.setBlockAndUpdate(wall,Blocks.STONE.defaultBlockState());
		try { a.tick(20); }
		finally { l.setBlockAndUpdate(wall,Blocks.AIR.defaultBlockState()); }
		h.assertTrue(a.drawn()==3 && a.hints()==0,"Read a trade through stone "+a.drawn()+"/"+a.hints());
		int missing=a.inspect(h);
		a.look(missing);
		a.p.setShiftKeyDown(true);
		a.tick(14);
		String key="maker_ward";
		h.assertTrue(PowerProtectionAdapters.register(key,0,q->q.action()!=ProtectionAction.RITUAL
				|| !GlassProof.post(missing).equals(q.position())),"Claim unavailable");
		try { a.tick(1); }
		finally { PowerProtectionAdapters.unregister(key); }
		h.assertTrue(!a.solved() && a.gone()==9,"Late claim did not cancel");
		a.p.setShiftKeyDown(false);
		a.use(STAMP);
		a.p.setPos(Vec3.atBottomCenterOf(STAMP.above().east()));
		a.tick(1);
		h.assertTrue(a.gone()==12,"Leaving kept the hearing open");
		h.succeed();
	}

	@GameTest
	public void theDoorRemembersItsOwnWitness(GameTestHelper h) {
		var l=street(h);
		l.getChunkAt(LANDING);
		var a=reader(h,l,"Alder");
		a.p.setShiftKeyDown(true);
		a.use(STAMP);
		h.assertTrue(a.p.blockPosition().equals(STAMP.above()),"Newcomer bypassed the hearing");
		GlassProof.clear(l.getServer());
		PlayerPowers.get(a.p).discoverRealmMemory(GlassProof.KEY);
		var cover=LANDING.above();
		l.setBlockAndUpdate(cover,Blocks.STONE.defaultBlockState());
		try { a.use(STAMP); }
		finally { l.setBlockAndUpdate(cover,Blocks.AIR.defaultBlockState()); }
		h.assertTrue(a.p.blockPosition().equals(STAMP.above()),"Visitor crossed into a blocked landing");
		a.use(STAMP);
		h.assertTrue(a.p.blockPosition().equals(LANDING.above()),"Library crossing failed");
		a.p.setOnGround(true);
		a.p.setShiftKeyDown(true);
		a.use(DOOR);
		h.assertTrue(a.p.blockPosition().equals(STAMP.above()),"Gate did not take the witness home");
		h.succeed();
	}

	@GameTest
	public void theCarvingNeedsTorchlight(GameTestHelper h) {
		var l=street(h);
		var stone=LibraryVault.MARKER;
		l.getChunkAt(stone);
		var a=reader(h,l,"Glazier");
		var b=reader(h,l,"Scribe");
		var off=InteractionHand.OFF_HAND;
		var torch=new ItemStack(Items.TORCH);
		a.p.teleportTo(l,21.5,84,-3333.5,Set.of(),-90,3,false);
		a.p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		a.p.setOnGround(true);
		var powers=PlayerPowers.get(a.p);
		a.use(stone);
		h.assertTrue(a.notes("Scratches")==1 && !powers.realmMemories().contains(VaultIndex.KEY),"Missing torch clue");
		a.p.setItemInHand(MAIN_HAND,torch);
		a.use(stone);
		a.p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		a.p.setItemInHand(off,torch);
		String key="carving_ward";
		h.assertTrue(PowerProtectionAdapters.register(key,0,q->q.action()!=ProtectionAction.RITUAL
				|| !stone.equals(q.position())),"Claim unavailable");
		try { a.use(stone); }
		finally { PowerProtectionAdapters.unregister(key); }
		h.assertFalse(powers.realmMemories().contains(VaultIndex.KEY),"Wrong hand or claim accepted");
		a.use(stone);
		a.p.setItemInHand(off,ItemStack.EMPTY);
		a.use(stone);
		h.assertTrue(powers.realmMemories().contains(VaultIndex.KEY) && torch.getCount()==1
				&& a.notes("glazier")==1 && a.notes("solid gold")==2,"Inscription did not persist");
		h.assertTrue(b.notes("gold sill")==0 && !PlayerPowers.get(b.p).realmMemories().contains(VaultIndex.KEY),"Notes leaked");
		h.succeed();
	}

	@GameTest
	public void aTestVisitLeavesNoKey(GameTestHelper h) {
		var l=street(h);
		l.getChunkAt(LANDING);
		var a=reader(h,l,"Tourist");
		var id=a.p.getUUID();
		TestingOverrides.setUnrestricted(id,true);
		try {
			a.p.setShiftKeyDown(true);
			a.use(STAMP);
			h.assertTrue(a.p.blockPosition().equals(LANDING.above()) && !a.solved(),"Test trip failed or issued a real key");
		} finally {
			TestingOverrides.clear(id);
		}
		a.p.setOnGround(true);
		a.p.setShiftKeyDown(true);
		a.use(DOOR);
		h.assertTrue(a.p.blockPosition().equals(LANDING.above()),"Unrestricted access persisted");
		h.succeed();
	}

	private static ServerLevel street(GameTestHelper h) {
		var l=h.getLevel().getServer().getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		l.getChunkAt(STAMP);
		l.getChunkAt(GlassProof.post(0).south());
		l.getChunkAt(GlassProof.post(2));
		h.runBeforeTestEnd(()->GlassProof.clear(l.getServer()));
		return l;
	}

	private record Reader(ServerPlayer p,EmbeddedChannel wire) {
		void use(BlockPos pos) {
			var hit=new BlockHitResult(Vec3.atCenterOf(pos),Direction.UP,pos,false);
			UseBlockCallback.EVENT.invoker().interact(p,p.level(),MAIN_HAND,hit);
		}

		void look(int index) {
			var v=Vec3.atCenterOf(GlassProof.post(index).above()).subtract(p.getEyePosition());
			p.setYRot((float)Math.toDegrees(Math.atan2(-v.x,v.z)));
			p.setXRot((float)-Math.toDegrees(Math.atan2(v.y,Math.hypot(v.x,v.z))));
		}

		void tick(int n) {
			for (int i=0;i<n;i++) GlassProof.tick(p.level().getServer());
		}

		boolean solved() { return PlayerPowers.get(p).realmMemories().contains(GlassProof.KEY); }

		int inspect(GameTestHelper h) {
			int missing=-1;
			for (int i=0;i<3;i++) {
				look(i);
				int prev=drawn();
				tick(15);
				if (drawn()==prev) missing=i;
			}
			h.assertTrue(missing>=0 && hints()==3,"Need three testimonies");
			return missing;
		}

		long notes(String phrase) {
			return sent(ClientboundSystemChatPacket.class).stream().filter(q->q.content().getString().contains(phrase)).count();
		}

		int hints() {
			return (int)sent(ClientboundSystemChatPacket.class).stream().filter(q->
					q.content().getString().matches(".*(Left|Right|Middle) · .*")).count();
		}

		<T> List<T> sent(Class<T> type) {
			wire.runPendingTasks();
			return wire.outboundMessages().stream().filter(type::isInstance).map(type::cast).toList();
		}

		List<Integer> images() {
			return sent(ClientboundAddEntityPacket.class).stream().filter(q->q.getType()==PowersEntities.KINGDOM_CITIZEN
					|| q.getType()==EntityTypes.BLOCK_DISPLAY).map(ClientboundAddEntityPacket::getId).toList();
		}

		int drawn() { return images().size(); }

		int gone() {
			var removed=sent(ClientboundRemoveEntitiesPacket.class);
			return (int)images().stream().filter(id->removed.stream().anyMatch(pkt->pkt.entityIds().contains(id.intValue()))).count();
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
		var reader=new Reader(p,wire);
		p.teleportTo(level,STAMP.getX()+.5,79,STAMP.getZ()+.5,Set.of(),90,0,false);
		p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		p.setOnGround(true);
		return reader;
	}
}
