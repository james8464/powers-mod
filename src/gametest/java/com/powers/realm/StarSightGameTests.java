package com.powers.realm;

import com.powers.PowersEntities;
import com.powers.PowersItems;
import com.powers.PowersMod;
import com.powers.gametest.BossControlResponseGameTests;
import com.powers.gametest.RiteTestPilot;
import com.powers.player.PlayerPowers;
import com.powers.power.AmethystDampening;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import java.util.Set;

import static com.powers.realm.StarSight.STATION;

/** Read the actual optical bench, then take its lesson back to the test arena. */
public final class StarSightGameTests {
	@GameTest(maxTicks=1200,padding=28)
	public void onlyTheObserverLearnsTheHiddenBearing(GameTestHelper h) {
		var server=h.getLevel().getServer();
		var middle=server.getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		h.assertTrue(middle!=null,"Missing Middleworld");
		var observer=RiteTestPilot.survival(h);
		var friend=RiteTestPilot.survival(h);
		var readings=BossControlResponseGameTests.capture(observer);
		var other=BossControlResponseGameTests.capture(friend);
		for (int west=0;west<=48;west+=16) middle.getChunkAt(STATION.west(west));
		var lens=STATION.west(4).above(4);
		h.assertTrue(middle.getBlockState(STATION).is(Blocks.LODESTONE)
				&& middle.getBlockState(lens).is(Blocks.STAINED_GLASS.lightBlue()),"Missing ocular");

		stand(observer,middle,STATION.above(),90,-25.17F);
		stand(friend,middle,STATION.above().east(),90,-25.17F);
		StarSight.tick(observer);
		h.assertTrue(!learned(observer),"A naked eye learned the sight");
		raise(observer);
		raise(friend);
		StarSight.tick(friend);
		h.assertTrue(!learned(friend),"Shared observer position");
		observer.setYRot(80);
		StarSight.tick(observer);
		h.assertTrue(!learned(observer),"Looking beside the lens earned the sight");
		observer.setYRot(90);
		observer.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(Items.AMETHYST_SHARD));
		StarSight.tick(observer);
		h.assertTrue(!learned(observer),"Amethyst allowed calibration");
		observer.setItemInHand(InteractionHand.OFF_HAND,ItemStack.EMPTY);
		AmethystDampening.update(observer);
		var before=middle.getBlockState(lens);
		try {
			middle.setBlockAndUpdate(lens,Blocks.STONE.defaultBlockState());
			StarSight.tick(observer);
			h.assertTrue(!learned(observer),"A plugged telescope worked");
		} finally {
			middle.setBlockAndUpdate(lens,before);
		}
		StarSight.tick(observer);
		StarSight.tick(observer);
		h.assertTrue(learned(observer) && !learned(friend) && readings.stream().filter(packet->
				packet.content().getString().contains("The stars went out")).count()==1,"Expected one private lesson");

		var start=h.absolutePos(new BlockPos(3,3,1));
		stand(observer,h.getLevel(),start,0,0);
		stand(friend,h.getLevel(),start.south(),0,0);
		raise(observer);
		raise(friend);
		friend.setInvisible(true);
		var sheep=h.spawn(EntityTypes.SHEEP,new BlockPos(3,3,2));
		sheep.setInvisible(true);
		var shadow=h.spawn(PowersEntities.SHADOW_COMPANION,new BlockPos(3,3,3));
		shadow.setInvisible(true);
		var near=h.spawn(EntityTypes.ZOMBIE,new BlockPos(3,3,5));
		var far=h.spawn(EntityTypes.SKELETON,new BlockPos(3,3,7));
		near.setPos(observer.position().add(0,0,4));
		far.setPos(observer.position().add(0,0,6));
		h.assertTrue(StarSight.nearest(observer)==null,"Revealed a player, companion, animal or visible monster");
		far.setInvisible(true);
		h.assertTrue(StarSight.nearest(observer)==far,"No hidden monster");
		near.setInvisible(true);
		h.assertTrue(StarSight.nearest(observer)==near,"Did not choose nearest");
		var wall=start.south(2).above();
		var old=h.getLevel().getBlockState(wall);
		try {
			h.getLevel().setBlockAndUpdate(wall,Blocks.STONE.defaultBlockState());
			h.assertTrue(StarSight.nearest(observer)==null,"Read through a solid wall");
		} finally {
			h.getLevel().setBlockAndUpdate(wall,old);
		}

		readings.clear();
		other.clear();
		StarSight.tick(friend);
		observer.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(PowersItems.LIGHT_CRYSTAL));
		StarSight.tick(observer);
		observer.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(Items.AMETHYST_SHARD));
		StarSight.tick(observer);
		h.assertTrue(readings.isEmpty(),"Competed with crystal sight or bypassed amethyst");
		observer.setItemInHand(InteractionHand.OFF_HAND,ItemStack.EMPTY);
		StarSight.tick(observer);
		h.assertTrue(readings.stream().anyMatch(packet->packet.overlay()
				&& packet.content().getString().contains("4 blocks south")),"No private bearing");
		h.assertTrue(other.stream().noneMatch(packet->packet.content().getString().contains("Star sight"))
				&& near.isInvisible() && far.isInvisible(),"Sighting exposed a target to other viewers");
		h.succeed();
	}

	private static boolean learned(ServerPlayer p) {
		return PlayerPowers.get(p).realmMemories().contains(StarSight.COMPLETE);
	}

	private static void stand(ServerPlayer p,ServerLevel level,BlockPos feet,float yaw,float pitch) {
		p.stopUsingItem();
		p.teleportTo(level,feet.getX()+.5,feet.getY(),feet.getZ()+.5,Set.of(),yaw,pitch,false);
		p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		p.setOnGround(true);
	}

	private static void raise(ServerPlayer p) {
		p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.SPYGLASS));
		p.startUsingItem(InteractionHand.MAIN_HAND);
	}
}
