package com.powers.realm;

import com.powers.PowersEntities;
import com.powers.PowersItems;
import com.powers.PowersWeapons;
import com.powers.player.SkillSystem;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import net.minecraft.world.effect.MobEffects;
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
		observer.setItemInHand(InteractionHand.OFF_HAND,PowersWeapons.weapon("lycanbane").getDefaultInstance());
		observer.setShiftKeyDown(true);
		StarSight.tick(observer);
		h.assertFalse(near.hasEffect(MobEffects.GLOWING),"An unbound blade marked a target");
		observer.addTag(SkillSystem.DARKNESS_TAG);
		observer.setShiftKeyDown(false);
		StarSight.tick(observer);
		h.assertFalse(near.hasEffect(MobEffects.GLOWING),"Standing sight was public");
		observer.setShiftKeyDown(true);
		String key="star_sight_claim";
		h.assertTrue(PowerProtectionAdapters.register(key,0,q->q.action()!=ProtectionAction.DAMAGE),"Register claim");
		try {
			StarSight.tick(observer);
			h.assertFalse(near.hasEffect(MobEffects.GLOWING),"Ignored target protection");
		} finally {
			PowerProtectionAdapters.unregister(key);
		}
		var shard=new ItemStack(Items.AMETHYST_SHARD);
		observer.getInventory().setItem(8,shard);
		StarSight.tick(observer);
		h.assertFalse(near.hasEffect(MobEffects.GLOWING),"A shard allowed public sight");
		observer.getInventory().setItem(8,ItemStack.EMPTY);
		StarSight.tick(observer);
		var outline=near.getEffect(MobEffects.GLOWING);
		h.assertTrue(outline!=null && outline.getDuration()==60 && near.isInvisible(),"No three-second outline");
		h.assertFalse(far.hasEffect(MobEffects.GLOWING) || friend.hasEffect(MobEffects.GLOWING)
				|| shadow.hasEffect(MobEffects.GLOWING) || sheep.hasEffect(MobEffects.GLOWING),"Marked a bystander");
		near.removeEffect(MobEffects.GLOWING);
		observer.removeTag(SkillSystem.DARKNESS_TAG);
		observer.setShiftKeyDown(false);
		observer.setItemInHand(InteractionHand.OFF_HAND,ItemStack.EMPTY);
		// Aim up above the test enclosure. The entire 40-block beam stays
		// in one loaded column, independent of surrounding tests and walls.
		var sky=start.above(32);
		var shutter=sky.above(16);
		var saved=h.getLevel().getBlockState(shutter);
		var nearStart=near.position();
		var farStart=far.position();
		stand(observer,h.getLevel(),sky,0,-90);
		stand(friend,h.getLevel(),sky.east(),0,-90);
		raise(observer);
		raise(friend);
		try {
			far.setPos(observer.position().add(0,40,0));
			h.assertTrue(StarSight.nearest(observer)==null,"Ordinary sight reached beyond 24");
			observer.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(Items.WRITTEN_BOOK));
			h.assertTrue(StarSight.nearest(observer)==null,"An unrelated book worked as an Index");
			var loan=IndexOfNight.copy();
			friend.setItemInHand(InteractionHand.OFF_HAND,loan);
			other.clear();
			StarSight.tick(friend);
			h.assertTrue(!learned(friend) && other.isEmpty(),"The Index skipped the observatory lesson");
			friend.setItemInHand(InteractionHand.OFF_HAND,ItemStack.EMPTY);
			observer.setItemInHand(InteractionHand.OFF_HAND,loan);
			h.assertTrue(StarSight.nearest(observer)==far,"A borrowed Index failed at the 40-block limit");

			near.setPos(observer.position().add(0,0,6));
			h.assertTrue(StarSight.nearest(observer)==near,"Long sight displaced an off-axis near monster");
			near.setPos(nearStart);
			far.setPos(observer.position().add(0,40.1,0));
			h.assertTrue(StarSight.nearest(observer)==null,"Beyond the long range limit");
			far.setPos(observer.position().add(4,32,0));
			h.assertTrue(StarSight.nearest(observer)==null,"Long sight scanned beside the ray");
			far.setPos(observer.position().add(0,36,0));
			h.getLevel().setBlockAndUpdate(shutter,Blocks.STONE.defaultBlockState());
			h.assertTrue(StarSight.nearest(observer)==null,"Long sight worked through stone");
			h.getLevel().setBlockAndUpdate(shutter,saved);

			readings.clear();
			observer.getInventory().setItem(7,new ItemStack(Items.AMETHYST_SHARD));
			StarSight.tick(observer);
			h.assertTrue(readings.isEmpty(),"The Index bypassed amethyst");
			observer.getInventory().setItem(7,ItemStack.EMPTY);
			AmethystDampening.update(observer);
			StarSight.tick(observer);
			h.assertTrue(readings.stream().filter(packet->packet.overlay()
					&& packet.content().getString().contains("Long sight · 36 blocks above")).count()==1,
					"Expected one precise private long bearing");
			h.assertTrue(other.stream().noneMatch(packet->packet.content().getString().contains("Long sight"))
					&& far.isInvisible() && IndexOfNight.isCopy(observer.getOffhandItem()),"Exposed or consumed the loan");
		} finally {
			observer.getInventory().setItem(7,ItemStack.EMPTY);
			observer.setItemInHand(InteractionHand.OFF_HAND,ItemStack.EMPTY);
			friend.setItemInHand(InteractionHand.OFF_HAND,ItemStack.EMPTY);
			h.getLevel().setBlockAndUpdate(shutter,saved);
			near.setPos(nearStart);
			far.setPos(farStart);
			stand(observer,h.getLevel(),start,0,0);
			stand(friend,h.getLevel(),start.south(),0,0);
		}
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
