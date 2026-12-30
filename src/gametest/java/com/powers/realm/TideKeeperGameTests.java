package com.powers.realm;

import com.powers.PowersItems;
import com.powers.PowersMod;
import com.powers.gametest.RiteTestPilot;
import com.powers.player.PlayerPowers;
import com.powers.power.AmethystDampening;
import com.powers.power.travel.TravelChunkLoader;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import com.powers.realm.worldgen.ReefLanding;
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
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Set;

import static com.powers.realm.TideKeeper.EMERALD;
import static com.powers.realm.TidePassage.JETTY;
import static com.powers.realm.worldgen.CanopyCourt.LEVER;
import static com.powers.realm.worldgen.SeaCavern.BUTTON;
import static com.powers.realm.worldgen.SeaTemple.CHEST;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

/** Exercise the registered click callback against the generated blocks, including shape occlusion. */
public final class TideKeeperGameTests {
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

	private static boolean green(ServerPlayer p) {
		return p.getMainHandItem().is(PowersItems.GREEN_CRYSTAL);
	}

	private static void altar(ServerPlayer p) {
		stand(p,EMERALD.south(2).east());
	}

	@GameTest
	public void theLibraryLeverOpensOnlyForItsOwnVisitor(GameTestHelper h) {
		var l=middle(h,LEVER,ReefLanding.SPAWN);
		var feet=LEVER.north(2).below();
		var p=visitor(h,l,feet);
		var watcher=visitor(h,l,feet.east());
		h.assertFalse(tap(p,LEVER,MAIN_HAND),"Ordinary lamp switch stolen");
		p.setShiftKeyDown(true);
		h.assertFalse(tap(p,LEVER,OFF_HAND),"Offhand request");
		p.setItemInHand(MAIN_HAND,Items.STICK.getDefaultInstance());
		h.assertFalse(tap(p,LEVER,MAIN_HAND),"Used a tool");
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		touch(h,p,LEVER);
		h.assertTrue(p.blockPosition().equals(ReefLanding.SPAWN.above()) && p.getXRot()==-16,
				"Missed landing "+p.position()+", eye="+p.getEyePosition()+", "+TravelChunkLoader.diagnostics());
		h.assertTrue(watcher.blockPosition().equals(feet.east()),"Travelled by proximity");
		h.assertTrue(p.getHealth()==20 && p.fallDistance==0 && !p.isPassenger(),"Harm on arrival");
		h.succeed();
	}

	@GameTest
	public void aBrokenOrBlockedLandingLeavesTheReaderInTheLibrary(GameTestHelper h) {
		var mark=ReefLanding.SPAWN;
		var l=middle(h,LEVER,mark);
		var feet=LEVER.north(2).below();
		var p=visitor(h,l,feet);
		p.setShiftKeyDown(true);
		for (var changed:List.of(mark,mark.above(),mark.above(2),LEVER.north())) {
			var s=l.getBlockState(changed);
			try {
				l.setBlock(changed,Blocks.OBSIDIAN.defaultBlockState(),Block.UPDATE_CLIENTS);
				touch(h,p,LEVER);
				h.assertTrue(p.blockPosition().equals(feet),"Ignored "+changed);
			} finally {
				l.setBlock(changed,s,Block.UPDATE_CLIENTS);
				TravelChunkLoader.cancel(l.getServer(),p.getUUID());
			}
		}
		var trip=new TidePassage(p,LEVER,p.position(),RealmTether.capture(p),false);
		h.assertTrue(trip.valid(),"Restored library still blocked");
		p.setItemInHand(OFF_HAND,Items.AMETHYST_SHARD.getDefaultInstance());
		h.assertFalse(trip.valid(),"Amethyst during load");
		p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		AmethystDampening.update(p);
		stand(p,feet.east());
		h.assertFalse(trip.valid(),"Movement during load");
		h.succeed();
	}

	@GameTest
	public void eachOratoryKeepsItsOwnNameAndGreenIsPersonal(GameTestHelper h) {
		var l=middle(h,CHEST);
		var first=visitor(h,l,EMERALD.south(2).east());
		touch(h,first,CHEST);
		h.assertFalse(green(first),"No memory");
		for (var name:TideKeeper.Name.ALL) {
			var p=name==TideKeeper.Name.CHART ? first : visitor(h,l,EMERALD.west(3));
			var pos=name.pos;
			var feet=switch (name) {
				case CHART -> pos.north(2);
				case BELL -> pos.east(2).below();
				case WATER -> pos.south(2).below();
				case BOAT -> pos.west(2).below();
			};
			stand(p,feet);
			h.assertTrue(l.noCollision(p,p.getBoundingBox()),"Pilot inside the furniture at "+feet);
			touch(h,p,pos);
			var data=PlayerPowers.get(p);
			h.assertTrue(data.realmMemories().contains(name.key),"Unread "+name+" at "+pos+" from "+feet);
			altar(p);
			touch(h,p,CHEST);
			h.assertTrue(green(p) && data.realmMemories().contains(TideKeeper.GIFT),"Lost gift "+name);
			p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
			touch(h,p,CHEST);
			h.assertTrue(p.getMainHandItem().isEmpty(),"Duplicate Green for "+name);
			stand(p,EMERALD.east(4+name.ordinal()));
		}
		h.assertTrue(l.getBlockState(CHEST).is(Blocks.CHEST),"Damaged common chest");
		h.succeed();
	}

	@GameTest
	public void theKeeperAllowsAnEarlyExitAndNeverTakesTheStone(GameTestHelper h) {
		var l=middle(h,CHEST,JETTY);
		var p=visitor(h,l,EMERALD.south(2).east());
		var other=visitor(h,l,EMERALD.west(2).south());
		var cargo=Items.BUCKET.getDefaultInstance();
		p.setItemInHand(MAIN_HAND,cargo);
		h.assertFalse(tap(p,EMERALD,MAIN_HAND),"Stole an ordinary interaction");
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		touch(h,p,EMERALD);
		h.assertTrue(p.blockPosition().equals(JETTY.above()) && !green(p),"Early exit at "+p.position());
		var gift=new ItemStack(PowersItems.GREEN_CRYSTAL);
		other.setItemInHand(MAIN_HAND,gift);
		touch(h,other,EMERALD);
		h.assertTrue(green(other) && other.getMainHandItem()==gift && other.getHealth()==20,"Stone or health lost");
		h.assertTrue(Math.abs(other.getX()-p.getX())==1 && other.getZ()==p.getZ() && other.getY()==68,
				"Joined party overlapped or left jetty "+other.position());
		var third=visitor(h,l,EMERALD.south(2).east());
		touch(h,third,EMERALD);
		h.assertTrue(third.getX()-p.getX()==p.getX()-other.getX() && third.getY()==68,"Missed last space");
		var fourth=visitor(h,l,EMERALD.south(2).west());
		touch(h,fourth,EMERALD);
		h.assertTrue(fourth.blockPosition().equals(EMERALD.south(2).west()),"Overflow onto an occupied jetty");
		h.succeed();
	}

	@GameTest
	public void aDiversCharmNeverReplacesEquipmentOrSpillsToOthers(GameTestHelper h) {
		var l=middle(h,BUTTON);
		var feet=BUTTON.east(2).below();
		var p=visitor(h,l,feet);
		var other=visitor(h,l,feet.south());
		var sandals=Items.LEATHER_BOOTS.getDefaultInstance();
		var slot=net.minecraft.world.entity.EquipmentSlot.FEET;
		p.setItemSlot(slot,sandals);
		p.setItemInHand(OFF_HAND,Items.AMETHYST_SHARD.getDefaultInstance());
		touch(h,p,BUTTON);
		h.assertFalse(p.hasEffect(MobEffects.DOLPHINS_GRACE),"Suppressed visitor gained speed");
		p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		AmethystDampening.update(p);
		var wall=l.getBlockState(BUTTON.west());
		l.setBlock(BUTTON.west(),Blocks.CALCITE.defaultBlockState(),Block.UPDATE_CLIENTS);
		try {
			touch(h,p,BUTTON);
			h.assertFalse(p.hasEffect(MobEffects.DOLPHINS_GRACE),"No carved stone");
		} finally {
			l.setBlock(BUTTON.west(),wall,Block.UPDATE_CLIENTS);
		}
		touch(h,p,BUTTON);
		var grace=p.getEffect(MobEffects.DOLPHINS_GRACE);
		h.assertTrue(grace!=null && grace.getDuration()==1800 && p.hasEffect(MobEffects.WATER_BREATHING),"Diver’s charm missing");
		touch(h,p,BUTTON);
		p.removeEffect(MobEffects.WATER_BREATHING);
		touch(h,p,BUTTON);
		h.assertTrue(p.hasEffect(MobEffects.WATER_BREATHING),"Existing speed blocked the gift of breath");
		h.assertTrue(p.getItemBySlot(slot)==sandals && grace==p.getEffect(MobEffects.DOLPHINS_GRACE)
				&& !other.hasEffect(MobEffects.WATER_BREATHING),"Refreshed, displaced equipment or buffed onlooker");
		h.succeed();
	}

	@GameTest
	public void anAmethystOrClaimedShrineCannotBeSiphoned(GameTestHelper h) {
		var l=middle(h,CHEST,JETTY);
		var p=visitor(h,l,EMERALD.south(2).east());
		var data=PlayerPowers.get(p);
		data.discoverRealmMemory(TideKeeper.Name.BELL.key);
		p.setItemInHand(OFF_HAND,Items.AMETHYST_SHARD.getDefaultInstance());
		touch(h,p,CHEST);
		h.assertFalse(green(p) || data.realmMemories().contains(TideKeeper.GIFT),"Suppressed gift");
		p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		AmethystDampening.update(p);
		for (var marker:List.of(EMERALD,EMERALD.above(),CHEST,JETTY)) {
			String key="test_tide_keeper";
			h.assertTrue(PowerProtectionAdapters.register(key,0,q->!p.getUUID().equals(q.actor())
					|| !q.position().equals(marker) || q.action()!=ProtectionAction.RITUAL),"Claim refused");
			try {
				if (marker!=JETTY) {
					touch(h,p,CHEST);
					h.assertFalse(green(p) || data.realmMemories().contains(TideKeeper.GIFT),"Gave away claimed gift at "+marker);
				}
				touch(h,p,EMERALD);
				h.assertTrue(p.blockPosition().equals(EMERALD.south(2).east()),"Crossed a travel claim "+marker);
			} finally {
				PowerProtectionAdapters.unregister(key);
				TravelChunkLoader.cancel(l.getServer(),p.getUUID());
			}
		}
		touch(h,p,CHEST);
		h.assertTrue(green(p),"Unclaimed gift lost");
		h.succeed();
	}
}
