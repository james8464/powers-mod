package com.powers.realm;

import com.powers.PowersMod;
import com.powers.gametest.RiteTestPilot;
import com.powers.player.PlayerPowers;
import com.powers.power.AmethystDampening;
import com.powers.power.travel.TravelChunkLoader;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import com.powers.player.RosePassageSync;
import com.powers.realm.worldgen.IrisfallMarket;
import com.powers.realm.worldgen.PinkGlen;
import com.powers.realm.worldgen.RoseGate;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Set;

import static com.powers.realm.worldgen.PinkGlen.FLOWER;
import static com.powers.realm.worldgen.PinkGlen.LANDING;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

/** Actual landscape, Survival visitors, dropped items and private opening. */
public final class GlenGameTests {
	private static ServerLevel middle(GameTestHelper h,BlockPos... anchors) {
		var level=h.getLevel().getServer().getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		h.assertTrue(level!=null,"No Middleworld");
		for (var pos:anchors) level.getChunkAt(pos);
		return level;
	}

	private static ServerPlayer visitor(GameTestHelper h,ServerLevel l,BlockPos feet) {
		var p=RiteTestPilot.survival(h);
		h.runBeforeTestEnd(()->TravelChunkLoader.cancel(l.getServer(),p.getUUID()));
		p.teleportTo(l,feet.getX()+.5,feet.getY(),feet.getZ()+.5,Set.of(),0,0,false);
		p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		p.setOnGround(true);
		return p;
	}

	private static void stand(ServerPlayer p,BlockPos feet) {
		p.level().getChunkAt(feet);
		p.setPos(Vec3.atBottomCenterOf(feet));
		p.setOnGround(true);
	}

	private static boolean tap(ServerPlayer p,BlockPos pos,InteractionHand hand) {
		var hit=new BlockHitResult(Vec3.atCenterOf(pos),Direction.UP,pos,false);
		return UseBlockCallback.EVENT.invoker().interact(p,p.level(),hand,hit)==InteractionResult.SUCCESS;
	}

	private static void touch(GameTestHelper h,ServerPlayer p,BlockPos pos) {
		h.assertTrue(tap(p,pos,MAIN_HAND),"Missed "+pos+" from "+p.position()+" facing "+p.level().getBlockState(pos));
	}

	@GameTest
	public void onlyTheClockBearerCrossesFromRoseLanding(GameTestHelper h) {
		var dial=RosePassage.DIAL;
		var meadow=RosePassage.Path.BEYOND.destination;
		var home=RosePassage.Path.ROSE.destination;
		var level=middle(h,dial,meadow,home);
		var start=dial.north(2);
		var p=visitor(h,level,start);
		var friend=visitor(h,level,start.west());
		h.assertFalse(tap(p,dial,MAIN_HAND),"Free ride");
		p.setItemInHand(OFF_HAND,Items.CLOCK.getDefaultInstance());
		h.assertFalse(tap(p,dial,OFF_HAND),"Wrong hand");
		p.getInventory().setItem(12,Items.AMETHYST_SHARD.getDefaultInstance());
		touch(h,p,dial);
		h.assertTrue(p.blockPosition().equals(start),"Dampened crossing");
		p.getInventory().clearContent();
		p.setItemInHand(OFF_HAND,Items.CLOCK.getDefaultInstance());
		AmethystDampening.update(p);
		touch(h,p,dial);
		h.assertTrue(p.blockPosition().equals(meadow.above()),"Missed the snow route "+p.position());
		h.assertTrue(friend.blockPosition().equals(start.west()),"Moved the companion");
		p.setOnGround(true);
		touch(h,p,meadow);
		h.assertTrue(p.blockPosition().equals(home.above()) && p.getOffhandItem().is(Items.CLOCK),"Missed the garden");
		h.succeed();
	}

	@GameTest
	public void stillSeaFlowerAndLodestoneLeaveTheCompanionBehind(GameTestHelper h) {
		var l=middle(h,FLOWER,LANDING);
		var p=visitor(h,l,FLOWER.south(2).above());
		var other=visitor(h,l,FLOWER.east(2).above());
		h.assertFalse(tap(p,FLOWER,OFF_HAND),"Offhand crossing");
		p.setItemInHand(MAIN_HAND,Items.STICK.getDefaultInstance());
		h.assertFalse(tap(p,FLOWER,MAIN_HAND),"Stole ordinary interaction");
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		touch(h,p,FLOWER.south());
		h.assertTrue(p.blockPosition().equals(LANDING.above()),"Missed glen "+p.position());
		h.assertTrue(other.blockPosition().equals(FLOWER.east(2).above()),"Moved companion");
		p.setOnGround(true);
		touch(h,p,LANDING);
		h.assertTrue(p.blockPosition().equals(FLOWER.above()),"Missed sea "+p.position());
		h.assertFalse(RosePassageSync.offered(p),"Opened without sheep");
		h.succeed();
	}

	private static ItemEntity drop(ServerLevel l,ServerPlayer p,BlockPos at) {
		var item=new ItemEntity(l,at.getX()+.5,at.getY(),at.getZ()+.5,new ItemStack(Items.DYE.pink(),3),0,0,0);
		if (p!=null) item.setThrower(p);
		item.setPickUpDelay(200);
		l.addFreshEntity(item);
		for (int i=0;i<20;i++) item.tick();
		return item;
	}

	@GameTest
	public void theSheepWaitsForSpaceAndRemembersOnlyTheThrower(GameTestHelper h) {
		var pen=PinkGlen.SHEEP;
		var l=middle(h,pen,LANDING);
		var p=visitor(h,l,pen.south());
		var friend=visitor(h,l,pen.east(5));
		Sheep sheep=EntityTypes.SHEEP.create(l,net.minecraft.world.entity.EntitySpawnReason.STRUCTURE);
		sheep.setUUID(GlenFlock.PINK);
		h.assertTrue(KingdomDefenderPosts.place(l,pen,sheep) && l.addFreshEntity(sheep),"No meadow");
		sheep.setColor(DyeColor.WHITE);
		sheep.setSheared(true);
		sheep.setPos(Vec3.atBottomCenterOf(LANDING.above()));
		GlenFlock.tend(l,sheep);
		h.assertTrue(sheep.blockPosition().closerThan(pen,3) && sheep.getColor()==DyeColor.PINK
				&& !sheep.isSheared() && sheep.hasHome(),"The lost guide did not return");
		p.setItemInHand(MAIN_HAND,Items.LEAD.getDefaultInstance());
		h.assertTrue(UseEntityCallback.EVENT.invoker().interact(p,l,MAIN_HAND,sheep,null)==InteractionResult.SUCCESS,
				"Another visitor could still walk away with the only guide");
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		var loose=drop(l,null,pen.west());
		var far=drop(l,friend,pen.west(4));
		var dye=drop(l,p,pen.east());
		GlenFlock.offer(l,sheep);
		h.assertTrue(dye.getItem().getCount()==3 && !RosePassageSync.offered(p),"A chase worked");
		stand(p,pen.south(5));
		p.setItemInHand(OFF_HAND,Items.AMETHYST_SHARD.getDefaultInstance());
		GlenFlock.offer(l,sheep);
		h.assertFalse(RosePassageSync.offered(p),"Amethyst in pack");
		p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		AmethystDampening.update(p);
		String key="test_pink_grass";
		h.assertTrue(PowerProtectionAdapters.register(key,0,q->!dye.blockPosition().equals(q.position())
				|| q.action()!=ProtectionAction.RITUAL),"Claim refused");
		try {
			GlenFlock.offer(l,sheep);
			h.assertFalse(RosePassageSync.offered(p),"Claim bypassed");
		} finally {
			PowerProtectionAdapters.unregister(key);
		}
		GlenFlock.offer(l,sheep);
		GlenFlock.offer(l,sheep);
		h.assertTrue(RosePassageSync.offered(p) && PlayerPowers.get(p).realmMemories().contains(GlenFlock.OFFERING),
				"No offering, owner="+dye.getOwner()+" ground="+dye.onGround()+" age="+dye.getAge());
		h.assertFalse(RosePassageSync.offered(friend) || PlayerPowers.get(friend).realmMemories().contains(GlenFlock.OFFERING),
				"Companion received someone else’s passage");
		h.assertTrue(loose.getItem().getCount()==3 && dye.getItem().getCount()==2,"Did not take exactly one owned dye");
		far.discard();
		dye.discard();
		loose.discard();
		sheep.discard();
		h.succeed();
	}

	@GameTest
	public void threeLanesCheckEachVisitorAndNeverFallbackThroughAMissingFloor(GameTestHelper h) {
		var gate=RoseGate.TRIGGER;
		var stone=IrisfallMarket.CENTRE;
		var l=middle(h,gate,stone);
		var p=visitor(h,l,gate.above());
		RosePassage.start(p,gate,RosePassage.Path.MARKET);
		h.assertTrue(p.blockPosition().equals(gate.above()),"Admitted without invitation");
		PlayerPowers.get(p).discoverRealmMemory(GlenFlock.OFFERING);
		var trip=new RosePassage(p,gate,p.position(),RealmTether.capture(p),RosePassage.Path.MARKET);
		h.assertTrue(trip.valid(),"Threshold not open");
		for (var blocked:List.of(gate.above(),gate.above(8),stone,stone.above(),stone.above(2))) {
			var state=l.getBlockState(blocked);
			try {
				l.setBlock(blocked,Blocks.OBSIDIAN.defaultBlockState(),Block.UPDATE_CLIENTS);
				RosePassage.start(p,gate,RosePassage.Path.MARKET);
				h.assertTrue(p.blockPosition().equals(gate.above()),"Ignored obstruction at "+blocked);
			} finally {
				l.setBlock(blocked,state,Block.UPDATE_CLIENTS);
				TravelChunkLoader.cancel(l.getServer(),p.getUUID());
			}
		}
		stand(p,gate.above().south());
		h.assertFalse(trip.valid(),"Stepped away while loading");
		stand(p,gate.above());
		p.setItemInHand(MAIN_HAND,Items.AMETHYST_SHARD.getDefaultInstance());
		h.assertFalse(trip.valid(),"Amethyst at the gate");
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		AmethystDampening.update(p);
		for (int i:new int[]{0,-1,1,2}) {
			var lane=gate.offset(i==2?0:i,0,0);
			var guest=i==0 ? p : visitor(h,l,lane.above());
			if (i!=0) PlayerPowers.get(guest).discoverRealmMemory(GlenFlock.OFFERING);
			RosePassage.start(guest,lane,RosePassage.Path.MARKET);
			var expected=i==2 ? lane.above() : stone.offset(i,1,0);
			h.assertTrue(guest.blockPosition().equals(expected),"Lane "+i+" expected "+expected+", got "+guest.position());
		}
		h.succeed();
	}
}
