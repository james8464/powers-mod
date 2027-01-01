package com.powers.realm;

import com.powers.PowersMod;
import com.powers.gametest.RiteTestPilot;
import com.powers.player.PlayerPowers;
import com.powers.power.AmethystDampening;
import com.powers.power.travel.TravelChunkLoader;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import com.powers.testing.TestingOverrides;
import java.util.Set;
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
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import static com.powers.realm.ScarPassage.VAULT;
import static com.powers.realm.worldgen.FallenCourt.RETURN;
import static com.powers.realm.worldgen.LibraryVault.MARKER;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

import static com.powers.realm.worldgen.RiverWorks.LANDING;
import static com.powers.realm.worldgen.RiverWorks.COVER;
import static com.powers.realm.worldgen.RiverArch.ALTAR;
import static com.powers.realm.worldgen.RiverArch.WEST_KEY;
import static com.powers.realm.worldgen.RiverArch.EAST_KEY;
import static com.powers.realm.worldgen.RiverYard.BUTTON;
import static com.powers.power.abilities.EnergyDrainRules.EARTHED;

import static com.powers.realm.worldgen.RiverWorks.*;

public final class BlackcapGameTests {
	@GameTest
	public void vanishedClockRequiresTheWickAndHasAFreeExit(GameTestHelper h) {
		var l=banks(h);
		var p=reader(h,l);
		var socket=Vanished.SOCKET;
		for(var pos:new BlockPos[]{socket,socket.south(3),Vanished.COURT,Vanished.DIAL,Vanished.DIAL.south(2),Vanished.GATE}) l.getChunkAt(pos);
		stand(p,socket.south(3).above());
		var clock=new ItemStack(Items.CLOCK);
		p.setItemInHand(OFF_HAND,clock);
		p.setShiftKeyDown(true);
		stay(h,p,socket,"Entered before the chandler");
		var data=PlayerPowers.get(p);
		data.discoverRealmMemory(Vanished.WICK);
		p.setShiftKeyDown(false);
		stay(h,p,socket,"Entered standing");
		p.setShiftKeyDown(true);
		var wall=socket.south().above();
		var original=l.getBlockState(wall);
		try {
			l.setBlockAndUpdate(wall,Blocks.STONE.defaultBlockState());
			stay(h,p,socket,"Crossed through a wall");
		} finally {
			l.setBlockAndUpdate(wall,original);
		}
		h.assertTrue(tap(p,socket) && p.blockPosition().equals(Vanished.COURT.above()),"No causeway");
		stand(p,Vanished.DIAL.south(2));
		p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		p.setItemInHand(MAIN_HAND,clock);
		h.assertTrue(tap(p,Vanished.DIAL) && data.realmMemories().contains(Vanished.DIAL_MEMORY),"No dial");
		var visitor=reader(h,l);
		stand(visitor,Vanished.COURT.above());
		h.assertTrue(tap(visitor,Vanished.COURT) && visitor.blockPosition().equals(Vanished.GATE.above()),"No exit");
		h.succeed();
	}

	@GameTest
	public void vanishedStreetKeepsBothReadersAndBothReturnsSeparate(GameTestHelper h) {
		var l=banks(h);
		var p=reader(h,l);
		var other=reader(h,l);
		for(var at:new BlockPos[]{TRADE,TRADE.south(2),REPORT,REPORT.south(2),EMPTY,FULL,SHOP,SHOP.north(2)}) l.getChunkAt(at);
		var data=PlayerPowers.get(p);
		var paper=new ItemStack(Items.PAPER);
		p.setItemInHand(MAIN_HAND,paper);
		stand(p,REPORT.south(2));
		h.assertTrue(tap(p,REPORT) && !data.realmMemories().contains(Vanished.NAME),"Skipped the missing receipt");
		stand(p,TRADE.south(2));
		h.assertTrue(tap(p,TRADE) && data.realmMemories().contains(Vanished.RECEIPT),"Green Hollow barrel");
		stand(p,REPORT.south(2));
		h.assertTrue(tap(p,REPORT) && data.realmMemories().contains(Vanished.NAME),"No report");
		stand(other,EMPTY.above());
		stay(h,other,EMPTY,"Shared report");
		stand(p,EMPTY.above());
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		p.setItemInHand(OFF_HAND,paper);
		stay(h,p,EMPTY,"Crossed with full hands");
		p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		h.assertTrue(tap(p,EMPTY) && p.blockPosition().equals(FULL.above()),"No earlier street");
		stand(p,SHOP.north(2).below());
		p.setItemInHand(MAIN_HAND,paper);
		h.assertTrue(tap(p,SHOP) && data.realmMemories().contains(Vanished.WICK),"Chandler refused the receipt");
		stand(other,FULL.above());
		h.assertTrue(tap(other,FULL) && other.blockPosition().equals(EMPTY.above()),"Visitor trapped");
		h.succeed();
	}

	private static ServerLevel banks(GameTestHelper h) {
		var l=h.getLevel().getServer().getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		for (var pos:new BlockPos[]{LANDING,RETURN,RETURN.west(),COVER,BUTTON,Blackcap.LAMP,ALTAR,VAULT,WEST_KEY,EAST_KEY,
				WEST_KEY.offset(0,10,-13),EAST_KEY.offset(0,10,-13)}) l.getChunkAt(pos);
		return l;
	}

	private static void stand(ServerPlayer p,BlockPos feet) {
		p.teleportTo(p.level(),feet.getX()+.5,feet.getY(),feet.getZ()+.5,Set.of(),180,0,false);
		p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		p.setShiftKeyDown(false);
		p.setOnGround(true);
	}

	@GameTest
	public void changingTheLensClosesOnlyTheRiverBranch(GameTestHelper h) {
		var level=banks(h);
		var p=reader(h,level);
		stand(p,RETURN.above());
		p.setShiftKeyDown(true);
		p.setItemInHand(OFF_HAND,Items.SPYGLASS.getDefaultInstance());
		var trip=new RosePassage(p,RETURN,p.position(),RealmTether.capture(p),RosePassage.Path.BEND);
		h.assertTrue(trip.valid(),"Start on the white arch");
		p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		h.assertFalse(trip.valid(),"Changed the lens");
		p.setItemInHand(OFF_HAND,Items.SPYGLASS.getDefaultInstance());
		cross(h,p,RETURN,LANDING,180);
		p.setItemInHand(OFF_HAND,Items.AMETHYST_SHARD.getDefaultInstance());
		stay(h,p,LANDING,"Amethyst did not close return");
		p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		com.powers.power.AmethystDampening.update(p);
		cross(h,p,LANDING,RETURN,180);
		cross(h,p,RETURN,VAULT,-90);
		h.succeed();
	}

	private static void flip(ServerPlayer p,BlockPos pos) {
		var l=p.level();
		var hit=new BlockHitResult(Vec3.atCenterOf(pos),pos.equals(BUTTON)?Direction.WEST:Direction.SOUTH,pos,false);
		l.getBlockState(pos).useWithoutItem(l,p,hit);
	}

	private static void elapse(ServerPlayer p,int ticks) {
		for (int i=0;i<ticks;i++) Blackcap.tick(p.level().getServer());
	}

	@GameTest
	public void aRealLampAndBothKeysAreNeededToEarthTheLine(GameTestHelper h) {
		var level=banks(h);
		var p=reader(h,level);
		h.runBeforeTestEnd(()->Blackcap.clear(level.getServer()));
		var data=PlayerPowers.get(p);
		stand(p,COVER.above());
		deny(h,p,COVER,ProtectionAction.RITUAL,COVER);
		h.assertFalse(data.realmMemories().contains(Blackcap.SEEN),"Ignored lookout claim");
		h.assertTrue(tap(p,COVER) && data.realmMemories().contains(Blackcap.SEEN),"Lookout missing");
		stand(p,BUTTON.west(2).below());
		h.assertFalse(tap(p,BUTTON),"Swallowed regular button");
		elapse(p,3);
		h.assertFalse(data.realmMemories().contains(Blackcap.SIGNAL),"Signal without power");
		tap(p,BUTTON);
		flip(p,BUTTON);
		elapse(p,3);
		h.assertTrue(data.realmMemories().contains(Blackcap.SIGNAL),"Button never reached lamp "+level.getBlockState(Blackcap.LAMP));
		stand(p,ALTAR.south());
		p.setShiftKeyDown(true);
		p.setItemInHand(OFF_HAND,Blocks.LIGHTNING_ROD.waxed().oxidized().asItem().getDefaultInstance());
		flip(p,WEST_KEY);
		tap(p,ALTAR);
		elapse(p,82);
		h.assertFalse(data.realmMemories().contains(EARTHED),"Used a single lever");
		flip(p,EAST_KEY);
		h.assertTrue(Blackcap.connected(p),"Open circuit");
		tap(p,ALTAR);
		elapse(p,39);
		p.setShiftKeyDown(false);
		elapse(p,1);
		p.setShiftKeyDown(true);
		elapse(p,42);
		h.assertFalse(data.realmMemories().contains(EARTHED),"Ignored the release");
		tap(p,ALTAR);
		elapse(p,79);
		h.assertFalse(data.realmMemories().contains(EARTHED),"Early lesson");
		elapse(p,1);
		h.assertTrue(data.realmMemories().contains(EARTHED),"Missed lesson");
		p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		cross(h,p,ALTAR,VAULT,-90);
		h.succeed();
	}

	private static ServerPlayer reader(GameTestHelper h,ServerLevel level) {
		var p=RiteTestPilot.survival(h);
		h.runBeforeTestEnd(()->TravelChunkLoader.cancel(level.getServer(),p.getUUID()));
		p.teleportTo(level,20.5,84,-3333.5,Set.of(),-90,0,false);
		p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		p.setOnGround(true);
		p.setShiftKeyDown(true);
		return p;
	}

	private static boolean tap(ServerPlayer p,BlockPos pos) {
		var hit=new BlockHitResult(Vec3.atCenterOf(pos),pos.equals(MARKER)?Direction.WEST:Direction.UP,pos,false);
		return UseBlockCallback.EVENT.invoker().interact(p,p.level(),MAIN_HAND,hit)==InteractionResult.SUCCESS;
	}

	private static void stay(GameTestHelper h,ServerPlayer p,BlockPos pos,String reason) {
		var at=p.position();
		tap(p,pos);
		h.assertTrue(at.equals(p.position()),reason);
	}

	private static void deny(GameTestHelper h,ServerPlayer p,BlockPos source,ProtectionAction mode,BlockPos blocked) {
		String key="scar_passage_ward";
		h.assertTrue(PowerProtectionAdapters.register(key,0,q->q.action()!=mode || !blocked.equals(q.position())),"Claim registration");
		try { stay(h,p,source,"Ignored "+mode+" claim at "+blocked); }
		finally { PowerProtectionAdapters.unregister(key); }
	}

	private static void cross(GameTestHelper h,ServerPlayer p,BlockPos from,BlockPos target,int yaw) {
		h.assertTrue(tap(p,from) && target.above().equals(p.blockPosition()),"Wrong landing leaving "+from+" at "+p.position());
		h.assertTrue(Math.abs(Math.IEEEremainder(p.getYRot()-yaw,360))<.01,"Visitor facing away");
		p.setOnGround(true);
		p.setShiftKeyDown(false);
	}
}
