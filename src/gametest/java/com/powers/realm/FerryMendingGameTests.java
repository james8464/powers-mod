package com.powers.realm;

import com.powers.PowersMod;
import com.powers.gametest.RiteTestPilot;
import com.powers.player.PlayerPowers;
import com.powers.power.AmethystDampening;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Set;

import static com.powers.realm.FerryMending.MENDED;
import static com.powers.realm.FerryMending.PANE;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

public final class FerryMendingGameTests {
	@GameTest
	public void oneSharedPaneRemembersEachMender(GameTestHelper h) {
		var l=h.getLevel().getServer().getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		h.assertTrue(l!=null,"Missing Middleworld");
		l.getChunkAt(PANE);
		var original=l.getBlockState(PANE);
		h.assertTrue(PANE.equals(new BlockPos(-4325,52,-582)) && original.is(Blocks.CRACKED_STONE_BRICKS),
				"Missing fracture in the ferry mural at "+PANE+" found "+original);
		var aisle=PANE.offset(0,-3,3);
		var a=visitor(h,l,aisle);
		var b=visitor(h,l,aisle.east());
		var breaks=PlayerBlockBreakEvents.BEFORE.invoker();
		h.assertFalse(breaks.beforeBlockBreak(l,a,PANE,original,null),"A visitor could mine the crack");
		h.assertTrue(breaks.beforeBlockBreak(l,a,PANE,Blocks.BRICKS.defaultBlockState(),null),"A replacement could not be removed");
		var first=PlayerPowers.get(a);
		var late=PlayerPowers.get(b);
		try {
			first.discoverRealmMemory(CopperWardVisit.COMPLETE);
			denied(h,a,MAIN_HAND,"Skipped the crossing");
			first.discoverRealmMemory(LastCrossing.OPENED);
			late.discoverRealmMemory(LastCrossing.OPENED);
			denied(h,b,MAIN_HAND,"Skipped the ward");

			var stone=a.getMainHandItem();
			a.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
			a.setItemInHand(OFF_HAND,stone);
			denied(h,a,OFF_HAND,"Offhand repaired the mural");
			denied(h,a,MAIN_HAND,"Empty main hand repaired the mural");
			a.setItemInHand(OFF_HAND,Items.AMETHYST_SHARD.getDefaultInstance());
			a.setItemInHand(MAIN_HAND,stone);
			denied(h,a,MAIN_HAND,"Amethyst allowed the repair");
			a.setItemInHand(OFF_HAND,ItemStack.EMPTY);
			h.assertFalse(AmethystDampening.update(a),"Amethyst did not clear");
			for (var action:List.of(ProtectionAction.RITUAL,ProtectionAction.TERRAIN)) {
				String key="ferry_mending_claim";
				h.assertTrue(PowerProtectionAdapters.register(key,0,q->q.action()!=action || !PANE.equals(q.position())),
						"Cannot register mural claim");
				try { denied(h,a,MAIN_HAND,"Ignored "+action+" veto"); }
				finally { PowerProtectionAdapters.unregister(key); }
			}

			l.setBlock(PANE,Blocks.BRICKS.defaultBlockState(),Block.UPDATE_CLIENTS);
			h.assertTrue(l.getBlockState(PANE).is(Blocks.BRICKS),"Could not stage a player replacement");
			denied(h,a,MAIN_HAND,"Overwrote player masonry");
			l.setBlock(PANE,original,Block.UPDATE_CLIENTS);
			h.assertTrue(tap(a,MAIN_HAND) && first.realmMemories().contains(MENDED)
					&& l.getBlockState(PANE).is(Blocks.STAINED_GLASS.orange()),"Failed to mend the generated mural");
			h.assertFalse(late.realmMemories().contains(MENDED),"A nearby visitor inherited the repair");
			denied(h,b,MAIN_HAND,"A finished window skipped the bedside visit");
			h.assertFalse(breaks.beforeBlockBreak(l,a,PANE,l.getBlockState(PANE),null),"The new pane can be mined");
			var after=first.realmMemories();
			tap(a,MAIN_HAND);
			h.assertTrue(first.realmMemories().equals(after) && a.getMainHandItem()==stone && stone.getCount()==7,
					"Repeat use duplicated credit or changed the original stone");
			late.discoverRealmMemory(CopperWardVisit.COMPLETE);
			h.assertFalse(late.realmMemories().contains(MENDED),"The ward awarded the repair without a touch");
			h.assertTrue(tap(b,MAIN_HAND) && late.realmMemories().contains(MENDED)
					&& b.getMainHandItem().is(Items.COBBLESTONE) && b.getMainHandItem().getCount()==7
					&& first.realmMemories().equals(after) && l.getBlockState(PANE).is(Blocks.STAINED_GLASS.orange()),
					"Late visitor could not independently remember the same window");
		} finally {
			l.setBlockAndUpdate(PANE,original);
		}
		h.succeed();
	}

	private static ServerPlayer visitor(GameTestHelper h,ServerLevel l,BlockPos feet) {
		var p=RiteTestPilot.survival(h);
		p.teleportTo(l,feet.getX()+.5,feet.getY(),feet.getZ()+.5,Set.of(),180,-30,false);
		p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		p.setOnGround(true);
		h.assertTrue(l.getBlockState(feet.below()).is(Blocks.IRON_BLOCK) && l.getBlockState(feet).isAir()
				&& l.getBlockState(feet.above()).isAir() && RealmTether.visible(p,PANE),"Blocked sightline from "+feet);
		var data=PlayerPowers.get(p);
		data.discoverRealmMemory(LastCrossing.WITNESS);
		data.discoverRealmMemory(LastCrossing.VOICE);
		data.discoverRealmMemory(CopperWardVisit.STONE_MEMORY);
		p.setItemInHand(MAIN_HAND,new ItemStack(Items.COBBLESTONE,7));
		return p;
	}

	private static void denied(GameTestHelper h,ServerPlayer p,InteractionHand hand,String why) {
		var before=p.level().getBlockState(PANE);
		var held=p.getMainHandItem().is(Items.COBBLESTONE)?MAIN_HAND:OFF_HAND;
		tap(p,hand);
		h.assertTrue(p.level().getBlockState(PANE)==before && !PlayerPowers.get(p).realmMemories().contains(MENDED)
				&& p.getItemInHand(held).is(Items.COBBLESTONE) && p.getItemInHand(held).getCount()==7,why);
	}

	private static boolean tap(ServerPlayer p,InteractionHand hand) {
		var hit=new BlockHitResult(Vec3.atCenterOf(PANE).add(0,0,.5),Direction.SOUTH,PANE,false);
		return UseBlockCallback.EVENT.invoker().interact(p,p.level(),hand,hit)==InteractionResult.SUCCESS;
	}
}
