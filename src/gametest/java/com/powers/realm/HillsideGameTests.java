package com.powers.realm;

import com.powers.PowersMod;
import com.powers.PowersItems;
import net.minecraft.world.item.Items;
import com.powers.realm.worldgen.HoneyHill;
import static com.powers.realm.worldgen.PineRing.LANDING;
import static com.powers.realm.worldgen.OrangeGallery.LECTERN;
import static com.powers.realm.worldgen.OrangeGallery.ROSE;
import static com.powers.realm.worldgen.CoppercrossMine.GRAVEL;
import com.powers.gametest.RiteTestPilot;
import com.powers.player.PlayerPowers;
import com.powers.power.travel.TravelChunkLoader;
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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Set;

import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

public final class HillsideGameTests {
	private static ServerLevel middle(GameTestHelper h,BlockPos... anchors) {
		var level=h.getLevel().getServer().getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		h.assertTrue(level!=null,"No Middleworld");
		for (var pos:anchors) level.getChunkAt(pos);
		return level;
	}

	private static ServerPlayer visitor(GameTestHelper h,ServerLevel l,BlockPos feet) {
		l.getChunkAt(feet);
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
	public void bullseyeAndMooringLeaveBothStudentsAnExit(GameTestHelper h) {
		var bull=new BlockPos(83,88,-4523);
		var floor=bull.offset(0,-2,7);
		var l=middle(h,bull,floor,LANDING);
		var p=visitor(h,l,bull.south(3).below());
		h.assertTrue(l.getBlockState(bull).is(Blocks.TARGET),"Backstop "+l.getBlockState(bull));
		h.assertTrue(l.getBlockState(floor).is(Blocks.CUT_COPPER.waxed().exposed()),"Archery line "+l.getBlockState(floor));
		touch(h,p,bull);
		h.assertTrue(p.blockPosition().equals(LANDING.above()),"Missed the jetty "+p.position());
		p.setOnGround(true);
		touch(h,p,LANDING);
		h.assertTrue(p.blockPosition().equals(floor.above()),"Missed the range "+p.position());
		h.succeed();
	}

	@GameTest
	public void aBrushAndThreeLocksOpenOrangeForOnlyOneVisitor(GameTestHelper h) {
		var l=middle(h,LECTERN,ROSE,GRAVEL,HoneyHill.switchAt(0),ChamberGifts.ORANGE);
		var p=visitor(h,l,LECTERN.south(2));
		var guest=visitor(h,l,LECTERN.south(2).east());
		var shelf=com.powers.realm.worldgen.OrangeGallery.BOOKSHELF;
		h.assertTrue(l.getBlockState(LECTERN).is(Blocks.LECTERN),"No lectern "+l.getBlockState(LECTERN));
		h.assertTrue(l.getBlockState(shelf).is(Blocks.BOOKSHELF),"No shelf "+l.getBlockState(shelf));
		h.assertTrue(RealmTether.visible(p,LECTERN),"No sight "+p.position()+" to "+LECTERN);
		h.assertTrue(TideKeeper.ready(p,LECTERN),"Blocked");
		touch(h,p,LECTERN);
		h.assertTrue(PlayerPowers.get(p).realmMemories().contains("copper_ransom"),"No note");
		var brush=Items.BRUSH.getDefaultInstance();
		p.setItemInHand(MAIN_HAND,brush);
		stand(p,ROSE.north(2));
		touch(h,p,ROSE);
		stand(p,GRAVEL.above().east(2));
		h.assertTrue(PlayerPowers.get(p).realmMemories().contains("copper_under_rose"),"No roots");
		touch(h,p,GRAVEL);
		h.assertTrue(PlayerPowers.get(p).realmMemories().contains("copper_drift"),"No gravel");
		h.assertTrue(l.getBlockState(GRAVEL).is(Blocks.GRAVEL),"Second visitor lost the clue");
		stand(p,ROSE.north(2));
		p.setShiftKeyDown(true);
		touch(h,p,ROSE);
		touch(h,p,ROSE);
		h.assertTrue(p.getInventory().countItem(Items.COOKED_PORKCHOP)==1 && p.getMainHandItem()==brush,
				"Lunch or brush error. "+CopperHunt.guide(PlayerPowers.get(p).realmMemories()));
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		p.setShiftKeyDown(false);
		var low=HoneyHill.switchAt(0);
		stand(p,low.east(2).below());
		touch(h,p,low);
		h.assertFalse(l.getBlockState(low).getValue(net.minecraft.world.level.block.LeverBlock.POWERED),"Skipped two latches");
		for (int n=2;n>=0;n--) {
			var pos=HoneyHill.switchAt(n);
			stand(p,pos.east(2).below());
			stand(guest,pos.east(2).below());
			touch(h,guest,pos);
			if (n==1) {
				p.setItemInHand(OFF_HAND,Items.AMETHYST_SHARD.getDefaultInstance());
				touch(h,p,pos);
				h.assertFalse(l.getBlockState(pos).getValue(net.minecraft.world.level.block.LeverBlock.POWERED),"Dampened switch");
				p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
				com.powers.power.AmethystDampening.update(p);
			}
			touch(h,p,pos);
			h.assertTrue(l.getBlockState(pos).getValue(net.minecraft.world.level.block.LeverBlock.POWERED),"Missed switch "+n);
		}
		h.assertTrue(PlayerPowers.get(p).realmMemories().contains(CopperHunt.COMPLETE)
				&& !PlayerPowers.get(guest).realmMemories().contains(CopperHunt.COMPLETE),"Personal stamp");
		stand(p,ChamberGifts.ORANGE.east(2).above());
		touch(h,p,ChamberGifts.ORANGE);
		touch(h,p,ChamberGifts.ORANGE);
		h.assertTrue(p.getInventory().countItem(PowersItems.ORANGE_CRYSTAL)==1,"Orange missing or duplicated");
		h.succeed();
	}
}
