package com.powers.realm;

import com.powers.PowersItems;
import com.powers.PowersMod;
import com.powers.gametest.RiteTestPilot;
import com.powers.player.PlayerPowers;
import com.powers.power.AmethystDampening;
import com.powers.power.crystals.RealmWaystep;
import com.powers.power.travel.TravelChunkLoader;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Set;

import static com.powers.realm.SnowReturn.STEP;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

/** The real ledge, two connected survival players and the live Hub platform. */
public final class SnowReturnGameTests {
	private static final BlockPos HUB = new BlockPos(8,68,-3064);

	@GameTest(maxTicks = 200)
	public void brokenMinuteKeepsTheEscapePersonal(GameTestHelper h) {
		var level=summit(h);
		var hill=RosePassage.Path.BREAK.destination;
		var home=RosePassage.Path.MEND.destination;
		level.getChunkAt(home);
		level.getChunkAt(hill);
		var a=visitor(h,level);
		var b=visitor(h,level);
		PlayerPowers.get(a).discoverRealmMemory(SummitTable.BEARING);
		a.setItemInHand(OFF_HAND,Items.CLOCK.getDefaultInstance());
		h.assertTrue(tap(a,MAIN_HAND) && a.blockPosition().equals(hill.above()),"Wrong arrival "+a.position());
		h.assertTrue(b.getZ()<2230 && !returned(a),"Shared departure or premature reward");
		a.setOnGround(true);
		a.setShiftKeyDown(true);
		var hit=new BlockHitResult(Vec3.atCenterOf(hill),Direction.UP,hill,false);
		UseBlockCallback.EVENT.invoker().interact(a,level,MAIN_HAND,hit);
		h.assertTrue(a.blockPosition().equals(home.above()) && !returned(a),"Early exit lost or earned the reward");
		var sea=hill.atY(64);
		level.getChunkAt(sea);
		a.setShiftKeyDown(false);
		a.setPos(Vec3.atBottomCenterOf(sea.above()));
		a.setOnGround(true);
		h.assertTrue(BrokenMinute.touch(a,sea) && a.blockPosition().equals(hill.above()),"Mirror retry failed");
		a.setOnGround(true);
		var idle=BrokenMinute.begin(a);
		for (int i=1;i<60;i++) h.assertFalse(idle.tick(a),"Wave arrived ahead of time");
		h.assertTrue(idle.tick(a) && !returned(a),"Standing still beat the wave");
		var run=BrokenMinute.begin(a);
		for (int z=60;z>=-60;z--) {
			int x=z<=-30 && z>=-48?(int)Math.round(1.6*Math.sin((z+30)*Math.PI/18)):0;
			var floor=new BlockPos(-3200+x,com.powers.realm.worldgen.FractureRoad.floor(z),2880+z);
			level.getChunkAt(floor);
			h.assertFalse(level.getBlockState(floor).isAir(),"Missing floor "+floor);
			for (int y=1;y<=3;y++) h.assertTrue(level.getBlockState(floor.above(y)).isAir(),"Blocked "+floor.above(y));
			a.setPos(Vec3.atBottomCenterOf(floor.above()));
			for (int i=0;i<4;i++) h.assertFalse(run.tick(a),"Caught a runner at "+floor);
		}
		var end=com.powers.realm.worldgen.FractureRoad.END;
		h.assertTrue(BrokenMinute.touch(a,end) && a.blockPosition().equals(home.above()),"Escape missed the garden");
		h.assertTrue(returned(a) && !returned(b),"Second Breath was missing or shared");
		h.succeed();
	}

	@GameTest(maxTicks = 200)
	public void eachVisitorMustStepThenFallAndGetsTheirOwnPlaceOnTheHub(GameTestHelper h) {
		var level = summit(h);
		var a = visitor(h,level);
		var b = visitor(h,level);
		h.assertTrue(tap(a,MAIN_HAND) && !busy(a),"Crossed without finding the Last Bearing");
		PlayerPowers.get(a).discoverRealmMemory(SummitTable.BEARING);
		h.assertFalse(tap(a,OFF_HAND),"An offhand interaction opened a second passage");
		a.setItemInHand(MAIN_HAND,Items.STICK.getDefaultInstance());
		h.assertFalse(tap(a,MAIN_HAND),"A tool was mistaken for a crystal");
		a.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		arm(h,a);
		move(a,169.8,2228.8,false);
		h.assertTrue(!busy(a) && !returned(a),"Missing the step counted as a leap");

		deck(a);
		arm(h,a);
		move(a,170,2227.75,true);
		move(a,171.1,2228.4,false);
		h.assertTrue(busy(a) && a.getZ()>2228 && !returned(a),"The ascent triggered the return");
		h.assertTrue(tap(b,MAIN_HAND) && !busy(b) && !returned(b),"The bystander borrowed a bearing");
		PlayerPowers.get(b).discoverRealmMemory(SummitTable.BEARING);
		b.setItemInHand(MAIN_HAND,PowersItems.BLUE_CRYSTAL.getDefaultInstance());
		arm(h,b);
		move(b,169.5,2227.1,true);
		move(b,170,2227.7,true);
		fall(b);
		h.assertTrue(returned(b) && RealmWaystep.onHubPlatform(b) && !busy(b) && !returned(a) && busy(a),
				"One visitor's step moved both players or closed the other passage");
		h.assertTrue(b.getMainHandItem().is(PowersItems.BLUE_CRYSTAL)
				&& b.getInventory().countItem(PowersItems.BLUE_CRYSTAL)==1,"Blue was spent or copied");
		move(a,170.15,2229.7,false);
		move(a,158.1,2233.1,false);
		h.assertTrue(!returned(a) && busy(a),"The jump ended before the plunge");
		fall(a);
		h.assertTrue(returned(a) && RealmWaystep.onHubPlatform(a) && !busy(a) && a.getMainHandItem().isEmpty()
				&& !a.getBoundingBox().intersects(b.getBoundingBox()),"The two landings overlapped or were interrupted "+a.position()+" and "+b.position()
				+" busy "+busy(a)+" key "+returned(a)+" indexed "+level.players().contains(b)+" on pad "+RealmWaystep.onHubPlatform(a)
				+" next "+RealmWaystep.hubLanding(a));
		h.assertTrue(a.getDeltaMovement().lengthSqr()<1e-6 && a.fallDistance==0,"The fall followed the player");
		deck(a);
		arm(h,a);
		move(a,170,2227.8,true);
		fall(a);
		h.assertTrue(RealmWaystep.onHubPlatform(a) && PlayerPowers.get(a).realmMemories().stream()
				.filter(SnowReturn.KEY::equals).count()==1,"Repeated crossing lost the route or repeated its milestone");
		h.succeed();
	}

	@GameTest(maxTicks = 200)
	public void claimsSuppressionWithdrawalAndReplacementDuringTheJump(GameTestHelper h) {
		var level = summit(h);
		var a = visitor(h,level);
		var id = a.getUUID();
		PlayerPowers.get(a).discoverRealmMemory(SummitTable.BEARING);
		var water = STEP.south(2).below(44);
		var old = level.getBlockState(STEP);
		var source = level.getBlockState(water);
		try {
			level.setBlock(STEP,Blocks.AIR.defaultBlockState(),2);
			h.assertFalse(tap(a,MAIN_HAND) || busy(a),"Missing stair counted as a takeoff");
			level.setBlock(STEP,old,2);
			level.setBlock(water,Blocks.PACKED_ICE.defaultBlockState(),2);
			h.assertTrue(tap(a,MAIN_HAND) && !busy(a),"Invited a leap into a frozen pool");
		} finally {
			level.setBlock(STEP,old,2);
			level.setBlock(water,source,2);
		}
		String key = "snow_return_origin";
		h.assertTrue(PowerProtectionAdapters.register(key,0,q -> !id.equals(q.actor())
				|| q.action()!=ProtectionAction.RITUAL || !STEP.equals(q.position())),"Claim overlap");
		try {
			h.assertTrue(tap(a,MAIN_HAND) && !busy(a),"An origin claim failed to stop the leap");
		} finally {
			PowerProtectionAdapters.unregister(key);
		}
		arm(h,a);
		move(a,170,2227.75,true);
		h.assertTrue(PowerProtectionAdapters.register(key,0,q -> !id.equals(q.actor())
				|| q.action()!=ProtectionAction.PORTAL || !HUB.equals(q.position())),"Claim overlap");
		try {
			fall(a);
			h.assertTrue(!busy(a) && !returned(a) && a.getZ()>2228,"Did not recheck the destination");
		} finally {
			PowerProtectionAdapters.unregister(key);
		}
		deck(a);
		arm(h,a);
		move(a,170,2227.75,true);
		move(a,161,2232,false);
		a.setItemInHand(OFF_HAND,Items.AMETHYST_SHARD.getDefaultInstance());
		fall(a);
		h.assertTrue(!busy(a) && !returned(a) && a.getZ()>2228,"Ignored a shard collected at takeoff");
		a.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		AmethystDampening.update(a);
		deck(a);
		arm(h,a);
		move(a,169,2223.5,true);
		h.assertTrue(!busy(a) && !returned(a),"Walking back to the house kept the jump armed");
		deck(a);
		arm(h,a);
		h.assertTrue(TravelChunkLoader.request(id,level,STEP,"replacement",(server,owner)->{},
				(server,owner)->{}),"Could not start replacement journey");
		SnowReturn.tick(level.getServer());
		h.assertTrue(TravelChunkLoader.owns(id,"replacement"),"Abandoned leap cancelled a different journey");
		TravelChunkLoader.cancel(level.getServer(),id);
		arm(h,a);
		// One visitor hesitates, then jumps late. The other never leaves the deck.
		var b = visitor(h,level);
		PlayerPowers.get(b).discoverRealmMemory(SummitTable.BEARING);
		arm(h,b);
		h.runAfterDelay(44,()->{
			h.assertTrue(busy(b),"Before launch "+b.position()+" "+b.isAlive()+" deck="+a.position()+" "+TravelChunkLoader.diagnostics());
			move(b,170,2227.8,true);
			move(b,170.4,2228.4,false);
			h.assertTrue(busy(b),"Ticket lost at launch "+b.position()+" "+TravelChunkLoader.diagnostics());
		});
		h.runAfterDelay(TravelChunkLoader.MAX_FOLLOWUP_TICKS+3,()->{
			h.assertTrue(busy(b),"Lost in flight "+b.position()+" "+TravelChunkLoader.diagnostics());
			fall(b);
			h.assertTrue(returned(b) && RealmWaystep.onHubPlatform(b),"Late arrival failed "+b.position()+" "+TravelChunkLoader.diagnostics());
			h.assertFalse(busy(a) || returned(a),"Unspent leap outlived its ticket");
			move(a,170,2227.75,true);
			fall(a);
			h.assertFalse(returned(a),"An expired passage remained usable");
			h.succeed();
		});
	}

	private static ServerLevel summit(GameTestHelper h) {
		var level = h.getLevel().getServer().getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		h.assertTrue(level != null,"Missing Middleworld");
		level.getChunkAt(STEP);
		level.getChunkAt(STEP.south(21));
		level.getChunkAt(HUB);
		h.assertTrue(level.getBlockState(STEP).is(Blocks.DARK_OAK_STAIRS)
				&& level.getBlockState(STEP.south().below(44)).is(Blocks.WATER)
				&& level.getBlockState(HUB.below()).is(Blocks.LODESTONE),"Missing step, pool or Hub");
		return level;
	}

	private static ServerPlayer visitor(GameTestHelper h, ServerLevel level) {
		var p = RiteTestPilot.survival(h);
		h.runBeforeTestEnd(()->{
			SnowReturn.clear(p.getUUID());
			TravelChunkLoader.cancel(level.getServer(),p.getUUID());
		});
		p.teleportTo(level,8.5,169,2226.5,Set.of(),0,35,false);
		p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		p.getInventory().setSelectedSlot(1);
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		deck(p);
		return p;
	}

	private static boolean returned(ServerPlayer p) {
		return PlayerPowers.get(p).realmMemories().contains(SnowReturn.KEY);
	}

	private static boolean busy(ServerPlayer p) {
		return TravelChunkLoader.busy(p.getUUID());
	}

	private static boolean tap(ServerPlayer p, InteractionHand hand) {
		var hit = new BlockHitResult(Vec3.atCenterOf(STEP).add(0,.5,.25),Direction.UP,STEP,false);
		return UseBlockCallback.EVENT.invoker().interact(p,p.level(),hand,hit)==InteractionResult.SUCCESS;
	}

	private static void arm(GameTestHelper h, ServerPlayer p) {
		h.assertTrue(tap(p,MAIN_HAND) && busy(p) && tap(p,MAIN_HAND) && busy(p)
				&& p.getZ()>2224,"No ready crossing or repeated click started travel");
	}

	private static void deck(ServerPlayer p) {
		p.setPos(8.5,169,2226.5);
		p.setOnGround(true);
		p.setDeltaMovement(Vec3.ZERO);
	}

	private static void move(ServerPlayer p, double y, double z, boolean grounded) {
		p.setPos(8.5,y,z);
		p.setOnGround(grounded);
		SnowReturn.tick(p.level().getServer());
	}

	private static void fall(ServerPlayer p) {
		p.fallDistance=16F;
		p.setDeltaMovement(0,-1.5,.2);
		move(p,153.75,2235.75,false);
	}
}
