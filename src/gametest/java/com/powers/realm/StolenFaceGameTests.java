package com.powers.realm;

import com.mojang.authlib.GameProfile;
import com.powers.PowersEntities;
import com.powers.PowersItems;
import com.powers.PowersMod;
import com.powers.entity.KingdomCitizen;
import com.powers.player.PlayerPowers;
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
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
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

import static com.powers.realm.CinderCountermand.DECOY;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

/** Two connected survival players share the same cells and inspect their own prisoners. */
public final class StolenFaceGameTests {
	private static final BlockPos WEST=new BlockPos(1150,37,-3129), EAST=new BlockPos(1170,37,-3129);
	private static final List<BlockPos> CELLS=List.of(WEST,EAST);

	@GameTest
	public void twoFacesOnlyOneBreath(GameTestHelper h) {
		var server=h.getLevel().getServer();
		var level=server.getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		h.assertTrue(level!=null && level.getBlockState(DECOY).is(Blocks.NOTE_BLOCK),"Missing fuse");
		var note=level.getBlockState(DECOY);
		for (var feet:CELLS) {
			var panel=level.getBlockState(feet.above().south());
			h.assertTrue(panel.is(feet.equals(WEST)?Blocks.STAINED_GLASS.yellow():Blocks.TINTED_GLASS),"Wrong window "+feet);
			var spot=feet.south(3);
			h.assertTrue(level.getBlockState(spot.below()).isFaceSturdy(level,spot.below(),Direction.UP)
					&& level.getBlockState(spot).isAir() && level.getBlockState(spot.above()).isAir(),"No vantage point "+spot);
		}
		var a=reader(h,level,"FirstGlass");
		var b=reader(h,level,"SecondGlass");
		h.runBeforeTestEnd(()->StolenFace.clear(server));
		a.tap(MAIN_HAND);
		h.assertTrue(!a.active() && a.images().isEmpty(),"Skipped countermand");
		for (var visitor:List.of(a,b)) PlayerPowers.get(visitor.p).discoverRealmMemory(CinderCountermand.COMPLETE);
		a.tap(OFF_HAND);
		a.p.setItemInHand(MAIN_HAND,new ItemStack(Items.SPYGLASS));
		a.tap(MAIN_HAND);
		h.assertFalse(a.active(),"Offhand or occupied hand started the encounter");
		a.p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		h.assertTrue(a.tap(MAIN_HAND) && a.active() && b.images().isEmpty(),"First encounter missing or shared");
		var first=a.checkPair(h,level);
		var fake=StolenFace.impostor(a.p);
		var human=other(fake);
		a.inspect(level,human);
		a.p.stopUsingItem();
		tick(server,10);
		h.assertTrue(a.clues()==0,"A lowered glass found the answer");
		a.p.startUsingItem(MAIN_HAND);
		a.p.setItemInHand(OFF_HAND,new ItemStack(PowersItems.LIGHT_CRYSTAL));
		tick(server,10);
		h.assertTrue(a.clues()==0,"Crystal sight counted as a plain glass");
		a.p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		var obstacle=human.south(2).above();
		var old=level.getBlockState(obstacle);
		try {
			level.setBlock(obstacle,Blocks.STONE.defaultBlockState(),Block.UPDATE_CLIENTS);
			tick(server,10);
			h.assertTrue(a.active() && a.clues()==0,"Read through solid rock");
		} finally {
			level.setBlock(obstacle,old,Block.UPDATE_CLIENTS);
		}
		tick(server,9);
		a.p.setYRot(0);
		tick(server,1);
		a.look(human);
		tick(server,9);
		h.assertTrue(a.clues()==0,"Disjoint sightings counted");
		tick(server,1);
		h.assertTrue(a.clue(human,true) && b.clues()==0,"Breath missing or public");
		a.p.setShiftKeyDown(true);
		tick(server,15);
		h.assertTrue(a.active() && !a.done(),"Accused someone before checking both cells");
		a.inspect(level,fake);
		tick(server,10);
		h.assertTrue(a.clue(fake,false) && b.clues()==0,"Smoke missing or public");
		a.p.stopUsingItem();

		h.assertTrue(b.tap(MAIN_HAND) && b.active(),"Second reader could not start");
		var second=b.checkPair(h,level);
		h.assertTrue(first.stream().noneMatch(second::contains),"Shared image IDs");
		var wrong=other(StolenFace.impostor(b.p));
		b.inspect(level,StolenFace.impostor(b.p));
		tick(server,10);
		b.inspect(level,wrong);
		tick(server,10);
		b.p.setShiftKeyDown(true);
		tick(server,15);
		h.assertTrue(!b.active() && b.removed(second) && !b.done() && a.active() && !a.removed(first),
				"Wrong accusation awarded a memory or closed the other projection");

		a.inspect(level,fake);
		a.p.setShiftKeyDown(true);
		tick(server,14);
		a.p.setShiftKeyDown(false);
		tick(server,1);
		a.p.setShiftKeyDown(true);
		tick(server,14);
		h.assertTrue(a.active() && !a.done(),"Interrupted crouch earned a memory");
		tick(server,1);
		h.assertTrue(!a.active() && a.removed(first) && a.done() && !b.done(),"Exposure was not private");
		h.assertTrue(a.p.getMainHandItem().is(Items.SPYGLASS),"Lost the instrument");
		a.home(level);
		a.tap(MAIN_HAND);
		h.assertTrue(!a.active() && a.images().size()==2,"A learned counter reopened the cells");

		b.home(level);
		h.assertTrue(b.tap(MAIN_HAND) && b.active(),"Could not retry");
		var retry=b.images();
		b.stand(level,CinderCountermand.GUARD);
		tick(server,1);
		h.assertTrue(!b.active() && b.removed(retry) && !b.done() && a.done(),"Images followed the visitor");
		b.home(level);
		b.p.setItemInHand(OFF_HAND,new ItemStack(Items.AMETHYST_SHARD));
		b.tap(MAIN_HAND);
		h.assertFalse(b.active(),"Amethyst let a new pair appear");
		h.assertTrue(level.getBlockState(DECOY).equals(note),"Shared note block changed");
		h.succeed();
	}

	private static BlockPos other(BlockPos fake) { return WEST.equals(fake)?EAST:WEST; }

	private static void tick(MinecraftServer server,int ticks) {
		for (int i=0;i<ticks;i++) StolenFace.tick(server);
	}

	private record Reader(ServerPlayer p,EmbeddedChannel wire) {
		void stand(ServerLevel level,BlockPos feet) {
			p.stopUsingItem();
			p.setShiftKeyDown(false);
			level.getBlockState(feet);
			p.teleportTo(level,feet.getX()+.5,feet.getY(),feet.getZ()+.5,Set.of(),180,0,false);
			p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
			p.setOnGround(true);
		}

		boolean tap(InteractionHand hand) {
			var pos=DECOY;
			var hit=new BlockHitResult(Vec3.atCenterOf(pos),Direction.UP,pos,false);
			return UseBlockCallback.EVENT.invoker().interact(p,p.level(),hand,hit)==InteractionResult.SUCCESS;
		}

		void home(ServerLevel level) {
			stand(level,DECOY.above().south(2));
			p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		}

		void inspect(ServerLevel level,BlockPos feet) {
			stand(level,feet.south(3));
			p.setItemInHand(MAIN_HAND,new ItemStack(Items.SPYGLASS));
			p.startUsingItem(MAIN_HAND);
			look(feet);
		}

		void look(BlockPos feet) {
			var v=Vec3.atCenterOf(feet.above().south()).subtract(p.getEyePosition());
			p.setYRot((float)Math.toDegrees(Math.atan2(-v.x,v.z)));
			p.setXRot((float)-Math.toDegrees(Math.atan2(v.y,Math.hypot(v.x,v.z))));
		}

		boolean done() { return PlayerPowers.get(p).realmMemories().contains(StolenFace.COMPLETE); }
		boolean active() { return StolenFace.impostor(p)!=null; }

		private <T> List<T> sent(Class<T> type) {
			wire.runPendingTasks();
			return wire.outboundMessages().stream().filter(type::isInstance).map(type::cast).toList();
		}

		List<Integer> images() {
			return sent(ClientboundAddEntityPacket.class).stream().filter(q->q.getType()==PowersEntities.KINGDOM_CITIZEN)
					.map(ClientboundAddEntityPacket::getId).toList();
		}

		List<Integer> checkPair(GameTestHelper h,ServerLevel level) {
			var ids=images();
			h.assertTrue(ids.size()==2 && !ids.getFirst().equals(ids.getLast())
					&& CELLS.contains(StolenFace.impostor(p)),"Missing two different projections");
			for (var feet:CELLS) {
				h.assertTrue(level.getEntitiesOfClass(KingdomCitizen.class,new AABB(feet).inflate(1)).isEmpty(),
						"Spawned a real citizen");
				h.assertTrue(sent(ClientboundAddEntityPacket.class).stream().anyMatch(q->ids.contains(q.getId())
						&& Vec3.atBottomCenterOf(feet).distanceToSqr(q.getX(),q.getY(),q.getZ())<.01),"Missing cell "+feet);
			}
			for (int id:ids) h.assertTrue(level.getEntity(id)==null
					&& sent(ClientboundSetEntityDataPacket.class).stream().anyMatch(q->q.id()==id
					&& q.packedItems().stream().anyMatch(it->Integer.valueOf(ColourKingdom.YELLOW.ordinal()).equals(it.value()))),
					"Image is real or missing its Yellow appearance");
			return ids;
		}

		boolean removed(List<Integer> ids) {
			var gone=sent(ClientboundRemoveEntitiesPacket.class);
			return ids.stream().allMatch(id->gone.stream().anyMatch(q->q.entityIds().contains(id.intValue())));
		}

		long clues() {
			return sent(ClientboundLevelParticlesPacket.class).stream()
					.filter(q->q.particle()==ParticleTypes.SNOWFLAKE || q.particle()==ParticleTypes.SMOKE).count();
		}

		boolean clue(BlockPos feet,boolean living) {
			return sent(ClientboundLevelParticlesPacket.class).stream().anyMatch(q->q.particle()==
					(living?ParticleTypes.SNOWFLAKE:ParticleTypes.SMOKE) && Math.abs(q.x()-feet.getX()-.5)<1);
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
		reader.home(level);
		return reader;
	}
}
