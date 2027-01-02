package com.powers.realm;

import com.powers.PowersMod;
import com.powers.gametest.RiteTestPilot;
import com.powers.player.PlayerPowers;
import com.powers.power.AmethystDampening;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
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
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Set;

import static com.powers.realm.BorrowedSeconds.LEARNED;
import static com.powers.realm.BorrowedSeconds.READY;
import static com.powers.realm.worldgen.FerryFold.DIAL;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

public final class BorrowedSecondsGameTests {
	@GameTest
	public void firstHourHalvesOnlyTheLendersSpring(GameTestHelper h) {
		var hub=fold(h);
		var p=visitor(h,hub,0);
		var ally=visitor(h,hub,2);
		learn(h,p);
		field(h,p,0);
		field(h,ally,2);
		var data=PlayerPowers.get(p);
		data.discoverRealmMemory(FirstHour.CLOSED);
		p.setShiftKeyDown(true);
		ally.setShiftKeyDown(true);
		h.assertTrue(lend(p,ally) && held(ally) && !held(p),"No loan");
		h.assertTrue(ready(p)==h.getLevel().getGameTime()+600 && ready(ally)==0,"Loan did not rewind");
		data.setCooldown(READY,0);
		p.setItemInHand(OFF_HAND,p.getMainHandItem());
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		h.assertTrue(use(p,OFF_HAND) && held(p) && ready(p)==h.getLevel().getGameTime()+1200,"Discounted self ward");
		h.succeed();
	}

	@GameTest
	public void healthyPartnersCanBorrowTimeButNotArmour(GameTestHelper h) {
		var level=h.getLevel();
		var hub=fold(h);
		var p=visitor(h,hub,0);
		var ally=visitor(h,hub,2);
		p.setShiftKeyDown(true);
		ally.setShiftKeyDown(true);
		lend(p,ally);
		h.assertFalse(held(ally) || ready(p)>0,"An untrained visitor lent time");
		p.setShiftKeyDown(false);
		learn(h,p);
		wind(p,MAIN_HAND);
		h.assertTrue(PlayerPowers.get(p).realmMemories().stream().filter(LEARNED::equals).count()==1
				&& !learned(ally),"The lesson duplicated or spread to a neighbour");
		field(h,p,0);
		field(h,ally,2);
		var source=ally.damageSources();
		p.setShiftKeyDown(true);
		ally.setShiftKeyDown(false);
		lend(p,ally);
		h.assertFalse(held(ally) || ready(p)>0,"Standing stranger was enrolled");
		ally.setShiftKeyDown(true);
		h.assertTrue(ally.getHealth()==ally.getMaxHealth() && p.getHealth()==p.getMaxHealth(),"Unhealthy fixture");
		h.assertTrue(lend(p,ally) && held(ally) && !held(p),"Two healthy, willing visitors could not prepare");
		h.assertTrue(ready(p)==level.getGameTime()+1200 && ready(ally)==0 && p.getMainHandItem().is(Items.CLOCK),
				"The wrong player paid or the clock was lost");
		ally.setShiftKeyDown(false);
		for (var loss:List.of(source.onFire(),source.wither(),source.freeze(),source.drown(),source.starve()))
			damage(h,ally,loss,false);
		var zombie=EntityTypes.ZOMBIE.create(level,EntitySpawnReason.COMMAND);
		h.assertTrue(zombie!=null,"No attacker");
		zombie.setPos(ally.position().add(0,0,1));
		damage(h,ally,source.mobAttack(zombie),true);
		damage(h,ally,source.inFire(),true);
		damage(h,ally,source.lava(),true);
		damage(h,ally,source.wither(),false);
		damage(h,p,p.damageSources().wither(),true);
		h.succeed();
	}

	@GameTest
	public void theSelfClockExpiresBeforeItsSpringCanRewind(GameTestHelper h) {
		var level=h.getLevel();
		var hub=fold(h);
		var p=visitor(h,hub,0);
		learn(h,p);
		field(h,p,0);
		p.setShiftKeyDown(true);
		use(p,MAIN_HAND);
		h.assertFalse(held(p),"Ordinary main-hand clock cast on self");
		p.setItemInHand(OFF_HAND,p.getMainHandItem());
		p.setItemInHand(MAIN_HAND,new ItemStack(Items.STICK));
		use(p,OFF_HAND);
		h.assertFalse(held(p),"Occupied main hand allowed self-cast");
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		p.setShiftKeyDown(false);
		use(p,OFF_HAND);
		h.assertFalse(held(p) || ready(p)>0,"An ordinary click wound the clock");
		p.setShiftKeyDown(true);
		var server=level.getServer();
		var data=(ServerLevelData)server.overworld().getLevelData();
		long start=level.getGameTime();
		try {
			h.assertTrue(use(p,OFF_HAND) && held(p) && ready(p)==start+1200,"Healthy visitor could not self-cast");
			data.setGameTime(start+199);
			BorrowedSeconds.tick(server);
			damage(h,p,p.damageSources().onFire(),false);
			data.setGameTime(start+200);
			BorrowedSeconds.tick(server);
			damage(h,p,p.damageSources().onFire(),true);
			data.setGameTime(start+1199);
			use(p,OFF_HAND);
			h.assertFalse(held(p),"Cooldown ended a tick early");
			data.setGameTime(start+1200);
			h.assertTrue(use(p,OFF_HAND) && held(p) && ready(p)==start+2400,"Cooldown did not end at one minute");
		} finally {
			BorrowedSeconds.clear(server);
			data.setGameTime(start);
		}
		h.succeed();
	}

	@GameTest
	public void theDialsFiveExtraSecondsBelongToTheLender(GameTestHelper h) {
		var hub=fold(h);
		var keeper=visitor(h,hub,0);
		learn(h,keeper);
		field(h,keeper,0);
		var friend=visitor(h,hub,0);
		learn(h,friend);
		field(h,friend,2);
		var log=PlayerPowers.get(keeper);
		log.discoverRealmMemory(Vanished.DIAL_MEMORY);
		log.discoverRealmMemory(MeridianTrial.LEARNED);
		h.assertTrue(BorrowedSeconds.guide(log.realmMemories()).contains("fifteen seconds")
				&& BorrowedSeconds.guide(PlayerPowers.get(friend).realmMemories()).contains("ten seconds"),"Wrong dial hints");
		keeper.setItemInHand(OFF_HAND,new ItemStack(Items.FEATHER));
		keeper.setShiftKeyDown(true);
		friend.setShiftKeyDown(true);
		var level=h.getLevel();
		var server=level.getServer();
		var data=(ServerLevelData)server.overworld().getLevelData();
		long start=level.getGameTime();
		try {
			h.assertTrue(lend(keeper,friend) && lend(friend,keeper) && held(friend) && held(keeper),"Could not exchange wards");
			h.assertTrue(ready(keeper)==start+1200 && ready(friend)==start+1200,"The dial changed the spring cooldown");
			data.setGameTime(start+200);
			BorrowedSeconds.tick(server);
			h.assertTrue(!held(keeper) && held(friend),"Applied the recipient's memory instead of the lender's");
			h.assertFalse(BorrowedSeconds.holds(friend,friend.damageSources().fall()),"Last Chime outlived ten seconds");
			data.setGameTime(start+299);
			BorrowedSeconds.tick(server);
			damage(h,friend,friend.damageSources().wither(),false);
			data.setGameTime(start+300);
			BorrowedSeconds.tick(server);
			damage(h,friend,friend.damageSources().wither(),true);
		} finally {
			BorrowedSeconds.clear(server);
			data.setGameTime(start);
		}
		h.succeed();
	}

	@GameTest
	public void aClaimOrShardCannotSpendTheSpring(GameTestHelper h) {
		var level=h.getLevel();
		var hub=fold(h);
		var p=visitor(h,hub,0);
		var ally=visitor(h,hub,2);
		wind(p,OFF_HAND);
		h.assertFalse(learned(p),"Offhand clicked through to the lesson");
		shard(p,true);
		wind(p,MAIN_HAND);
		shard(p,false);
		h.assertFalse(learned(p),"Amethyst allowed the lesson");
		String id="borrowed_seconds_claim";
		h.assertTrue(PowerProtectionAdapters.register(id,0,q->q.action()!=ProtectionAction.RITUAL
				|| !DIAL.equals(q.position())),"Dial claim conflict");
		try {
			wind(p,MAIN_HAND);
			h.assertFalse(learned(p),"Learned at protected lapis");
		} finally {
			PowerProtectionAdapters.unregister(id);
		}
		learn(h,p);
		field(h,p,0);
		field(h,ally,2);
		ally.setShiftKeyDown(true);
		p.setShiftKeyDown(true);
		h.assertTrue(PowerProtectionAdapters.register(id,0,q->q.action()!=ProtectionAction.RITUAL
				|| !ally.blockPosition().equals(q.position())),"Patient claim conflict");
		try {
			lend(p,ally);
			h.assertFalse(held(ally) || ready(p)>0,"Crossed a claim or spent the spring");
		} finally {
			PowerProtectionAdapters.unregister(id);
		}
		for (var player:List.of(p,ally)) {
			shard(player,true);
			lend(p,ally);
			shard(player,false);
			h.assertFalse(held(ally) || ready(p)>0,"Suppression spent the spring");
		}
		h.assertTrue(lend(p,ally) && held(ally),"Wards remained after removal");
		shard(ally,true);
		BorrowedSeconds.tick(level.getServer());
		shard(ally,false);
		h.assertFalse(held(ally),"Removed shard resumed an interrupted stay");
		damage(h,ally,ally.damageSources().wither(),true);
		h.succeed();
	}

	private static ServerLevel fold(GameTestHelper h) {
		var server=h.getLevel().getServer();
		var level=server.getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		level.getChunkAt(DIAL);
		h.assertTrue(level.getBlockState(DIAL).is(Blocks.LAPIS_BLOCK),"Missing watch key");
		h.runBeforeTestEnd(()->BorrowedSeconds.clear(server));
		return level;
	}

	private static ServerPlayer visitor(GameTestHelper h,ServerLevel level,int west) {
		var p=RiteTestPilot.survival(h);
		var feet=DIAL.south(2).west(west).below();
		p.teleportTo(level,feet.getX()+.5,feet.getY(),feet.getZ()+.5,Set.of(),180,3,false);
		p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		p.hasChangedDimension();
		p.setOnGround(true);
		p.setItemInHand(MAIN_HAND,new ItemStack(Items.CLOCK));
		p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		return p;
	}

	// The truce already prevents damage in the Hub. Use the learned ability outside it.
	private static void field(GameTestHelper h,ServerPlayer p,int offset) {
		var feet=h.absolutePos(new BlockPos(2+offset,3,3));
		p.teleportTo(h.getLevel(),feet.getX()+.5,feet.getY(),feet.getZ()+.5,Set.of(),-90,0,false);
		p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		p.hasChangedDimension();
		p.setOnGround(true);
	}

	private static void shard(ServerPlayer p,boolean equipped) {
		p.getInventory().setItem(7,equipped ? new ItemStack(Items.AMETHYST_SHARD) : ItemStack.EMPTY);
		AmethystDampening.update(p);
	}

	private static boolean wind(ServerPlayer p,InteractionHand hand) {
		var hit=new BlockHitResult(Vec3.atCenterOf(DIAL),Direction.SOUTH,DIAL,false);
		return UseBlockCallback.EVENT.invoker().interact(p,p.level(),hand,hit)==InteractionResult.SUCCESS;
	}

	private static boolean lend(ServerPlayer p,ServerPlayer ally) {
		return UseEntityCallback.EVENT.invoker().interact(p,p.level(),MAIN_HAND,ally,null)==InteractionResult.SUCCESS;
	}

	private static boolean use(ServerPlayer p,InteractionHand hand) {
		return UseItemCallback.EVENT.invoker().interact(p,p.level(),hand)==InteractionResult.SUCCESS;
	}

	private static void damage(GameTestHelper h,ServerPlayer p,DamageSource source,boolean expected) {
		// Probe each source independently of the previous vanilla hit in this tick.
		p.setInvulnerableTime(0);
		p.damageCooldownTime=0;
		float health=p.getHealth();
		var hit=p.hurtServer(p.level(),source,2);
		h.assertTrue(hit==expected && (expected ? p.getHealth()<health : p.getHealth()==health),
				"Wrong health change from "+source+" (expected damage "+expected+")");
	}

	private static void learn(GameTestHelper h,ServerPlayer p) {
		h.assertTrue(wind(p,MAIN_HAND) && learned(p),"Clock at the lapis did not teach the lesson");
	}

	private static boolean learned(ServerPlayer p) { return PlayerPowers.get(p).realmMemories().contains(LEARNED); }
	private static boolean held(ServerPlayer p) { return BorrowedSeconds.holds(p,p.damageSources().wither()); }
	private static long ready(ServerPlayer p) { return PlayerPowers.get(p).cooldownReadyAt(READY); }
}
