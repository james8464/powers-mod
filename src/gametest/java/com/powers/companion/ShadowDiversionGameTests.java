package com.powers.companion;

import com.powers.PowersWeapons;
import com.powers.player.PlayerPowers;
import com.powers.player.SkillSystem;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Explicitly run the staggered companion pulses in a loaded test arena. */
public final class ShadowDiversionGameTests {
	private static ServerPlayer setup(GameTestHelper helper) {
		for (int x = 0; x <= 13; x++) for (int z = 0; z <= 7; z++)
			helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
		var owner = com.powers.gametest.RiteTestPilot.survival(helper);
		owner.setPos(Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(10, 1, 4))));
		owner.setYRot(-90);
		owner.setYHeadRot(-90);
		owner.addTag(SkillSystem.DARKNESS_TAG);
		com.powers.player.PlayerPowers.get(owner).setDarknessLevel(owner, 8);
		owner.getInventory().add(PowersWeapons.weapon("lycanbane").getDefaultInstance());
		PrivateCompanionManager.handleChat(owner, "shadow, reveal yourself");
		PrivateCompanionManager.tickPlayer(owner, helper.getLevel().getServer().getTickCount());
		return owner;
	}

	private static void clearArena(GameTestHelper helper, ServerPlayer owner, ShadowCompanionEntity body) {
		for (int x = 1; x <= 12; x++) for (int z = 1; z <= 6; z++) for (int y = 1; y <= 3; y++)
			helper.setBlock(new BlockPos(x, y, z), Blocks.AIR);
		owner.setPos(Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(2, 1, 2))));
		body.setPos(Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(2, 1, 5))));
	}
	@GameTest(padding=48)
	public void exchangeTradesTwoSafePositionsOnce(GameTestHelper h) {
		var owner=setup(h);
		try {
			var body=PrivateCompanionManager.session(owner.getUUID()).body;
			clearArena(h,owner,body);
			body.setEnergy(1800);
			var first=owner.position();
			var second=body.position();
			var data=PlayerPowers.get(owner);
			h.assertTrue(PrivateCompanionManager.handleChat(owner,"Shadow, swap places"),"Order leaked");
			h.assertTrue(owner.position().equals(second) && body.position().equals(first),
					"Wrong positions after exchange "+owner.position()+" / "+body.position());
			h.assertTrue(body.energy()==1800-ShadowExchange.COST && data.cooldownReadyAt(ShadowExchange.KEY)>owner.level().getGameTime(),
					"Missing energy or recovery");
			PrivateCompanionManager.handleChat(owner,"Shadow, switch positions with me");
			h.assertTrue(owner.position().equals(second) && body.position().equals(first)
					&& body.energy()==1800-ShadowExchange.COST,"Cooldown did not protect the swap");
		} finally { PrivateCompanionManager.dismiss(owner); }
		h.succeed();
	}

	@GameTest(padding=48)
	public void exchangeNeedsBothLandingsAndAVisibleBody(GameTestHelper h) {
		var owner=setup(h);
		try {
			var body=PrivateCompanionManager.session(owner.getUUID()).body;
			clearArena(h,owner,body);
			body.setEnergy(1800);
			var first=owner.position();
			var second=body.position();
			Runnable refused=()->{
				PrivateCompanionManager.handleChat(owner,"Shadow, trade places");
				h.assertTrue(owner.position().equals(first) && body.position().equals(second)
						&& body.energy()==1800 && PlayerPowers.get(owner).cooldownReadyAt(ShadowExchange.KEY)<=owner.level().getGameTime(),
						"Rejected exchange moved someone or charged energy");
			};
			PrivateCompanionManager.setVisibility(owner,false);
			refused.run();
			PrivateCompanionManager.setVisibility(owner,true);
			var support=new BlockPos(2,0,5);
			h.setBlock(support,Blocks.AIR);
			refused.run();
			h.setBlock(support,Blocks.STONE);
			var wall=new BlockPos(2,2,3);
			h.setBlock(wall,Blocks.STONE);
			refused.run();
			h.setBlock(wall,Blocks.AIR);
			var sheep=h.spawn(EntityTypes.SHEEP,new BlockPos(2,1,2));
			refused.run();
			sheep.discard();
			String key="exchange_reverse";
			h.assertTrue(com.powers.protection.PowerProtectionAdapters.register(key,0,q->
					q.action()!=com.powers.protection.ProtectionAction.PORTAL || !owner.blockPosition().equals(q.position())),
					"Fixture claim conflict");
			try { refused.run(); } finally { com.powers.protection.PowerProtectionAdapters.unregister(key); }
			PrivateCompanionManager.handleChat(owner,"Shadow, trade places");
			h.assertTrue(owner.position().equals(second) && body.position().equals(first),"Cleared route stayed blocked");
		} finally { PrivateCompanionManager.dismiss(owner); }
		h.succeed();
	}

	@GameTest(padding=48)
	public void exchangeChecksDistanceEnergyAndAmethystBeforeCommitting(GameTestHelper h) {
		var owner=setup(h);
		try {
			var body=PrivateCompanionManager.session(owner.getUUID()).body;
			clearArena(h,owner,body);
			var start=owner.position();
			var end=body.position();
			body.setEnergy(ShadowExchange.COST-1);
			String order="Shadow, swap with me";
			PrivateCompanionManager.handleChat(owner,order);
			h.assertTrue(owner.position().equals(start) && body.energy()==ShadowExchange.COST-1,"Borrowed energy");
			body.setEnergy(ShadowExchange.COST);
			body.setPos(start.add(10,0,1));
			PrivateCompanionManager.handleChat(owner,order);
			h.assertTrue(owner.position().equals(start) && body.energy()==ShadowExchange.COST,"Exceeded ten blocks");
			body.setPos(end);
			owner.getInventory().setItem(7,net.minecraft.world.item.Items.AMETHYST_SHARD.getDefaultInstance());
			PrivateCompanionManager.handleChat(owner,order);
			h.assertTrue(owner.position().equals(start) && body.position().equals(end)
					&& body.energy()==ShadowExchange.COST && PlayerPowers.get(owner).cooldownReadyAt(ShadowExchange.KEY)==0,
					"An amethyst shard permitted or charged an exchange");
		} finally { PrivateCompanionManager.dismiss(owner); }
		h.succeed();
	}

	@GameTest(padding=48)
	public void divertsOnlyCurrentVisibleAttackers(GameTestHelper h) {
		var owner=setup(h);
		try {
			var body=PrivateCompanionManager.session(owner.getUUID()).body;
			clearArena(h,owner,body);
			body.setEnergy(1800);
			var unseen=h.spawn(EntityTypes.ZOMBIE,new BlockPos(3,1,3));
			unseen.setTarget(owner);
			unseen.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.INVISIBILITY,400));
			var idle=h.spawn(EntityTypes.ZOMBIE,new BlockPos(3,1,1));
			var first=h.spawn(EntityTypes.ZOMBIE,new BlockPos(4,1,2));
			var others=new java.util.ArrayList<net.minecraft.world.entity.Mob>();
			for (int x=5;x<=10;x++) {
				var mob=h.spawn(EntityTypes.ZOMBIE,new BlockPos(x,1,3));
				mob.setTarget(owner);
				others.add(mob);
			}
			var sheep=h.spawn(EntityTypes.SHEEP,new BlockPos(4,1,5));
			sheep.setTarget(owner);
			first.setTarget(owner);
			h.assertTrue(first.getTarget()==owner,"Fixture needs a vulnerable owner");
			var data=PlayerPowers.get(owner);
			h.assertTrue(PrivateCompanionManager.handleChat(owner,"Shadow, can you draw their fire?"),"Leaked order");
			h.assertTrue(first.getTarget()==body && body.energy()==1600 && data.cooldownReadyAt(ShadowDiversion.KEY)>owner.level().getGameTime(),
					"Nearest attacker did not turn, or missing price. Energy "+body.energy());
			h.assertTrue(unseen.getTarget()==owner && idle.getTarget()==null && sheep.getTarget()==owner && others.stream().allMatch(e->e.getTarget()==owner),"Neutral or extra targets");
			data.discoverRealmMemory("assize_retreat");
			PrivateCompanionManager.handleChat(owner,"Shadow, get them off me");
			h.assertTrue(body.energy()==1600 && others.stream().allMatch(e->e.getTarget()==owner),"Ignored recovery");
			data.clearCooldown(ShadowDiversion.KEY);
			PrivateCompanionManager.handleChat(owner,"Shadow, take the heat off me");
			h.assertTrue(body.energy()==1400 && others.stream().filter(e->e.getTarget()==body).count()==5
					&& others.getLast().getTarget()==owner,"Advanced order failed to stop at five");
		} finally { PrivateCompanionManager.dismiss(owner); }
		h.succeed();
	}

	@GameTest(padding=48)
	public void hiddenSuppressedAndBlockedCannotDrawOrPay(GameTestHelper h) {
		var owner=setup(h);
		try {
			var body=PrivateCompanionManager.session(owner.getUUID()).body;
			clearArena(h,owner,body);
			body.setEnergy(1500);
			var mob=h.spawn(EntityTypes.ZOMBIE,new BlockPos(7,1,2));
			mob.setTarget(owner);
			String order="Shadow, distract my attackers";
			body.setEnergy(100);
			PrivateCompanionManager.handleChat(owner,order);
			h.assertTrue(mob.getTarget()==owner && body.energy()==100,"Spent unavailable energy");
			body.setEnergy(1500);
			PrivateCompanionManager.handleChat(owner,"Shadow, hide yourself");
			PrivateCompanionManager.handleChat(owner,order);
			h.assertTrue(!body.revealed() && mob.getTarget()==owner,"Hidden mind touched the arena");
			PrivateCompanionManager.handleChat(owner,"Shadow, reveal yourself");
			h.assertTrue(body.revealed(),"Guard did not return");
			for (int y=1;y<=3;y++) h.setBlock(new BlockPos(5,y,2),Blocks.STONE);
			PrivateCompanionManager.handleChat(owner,order);
			h.assertTrue(mob.getTarget()==owner,"Pulled through a wall");
			for (int y=1;y<=3;y++) h.setBlock(new BlockPos(5,y,2),Blocks.AIR);
			owner.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.AMETHYST_SHARD));
			PrivateCompanionManager.handleChat(owner,order);
			h.assertTrue(mob.getTarget()==owner && body.energy()==1500 && PlayerPowers.get(owner).cooldownReadyAt(ShadowDiversion.KEY)==0,"Suppression or wasted cost");
		} finally { PrivateCompanionManager.dismiss(owner); }
		h.succeed();
	}
	@GameTest(padding=48)
	public void aSpecificOrderLeavesTheCloserSkeletonAlone(GameTestHelper h) {
		var owner=setup(h);
		try {
			var body=PrivateCompanionManager.session(owner.getUUID()).body;
			clearArena(h,owner,body);
			body.setEnergy(1500);
			var close=h.spawn(EntityTypes.SKELETON,new BlockPos(3,1,3));
			var far=h.spawn(EntityTypes.ZOMBIE,new BlockPos(6,1,2));
			close.setTarget(owner);
			far.setTarget(owner);
			PrivateCompanionManager.handleChat(owner,"Shadow, please get these zombies off me");
			h.assertTrue(close.getTarget()==owner && far.getTarget()==body,"Failed to respect the named species");
		} finally { PrivateCompanionManager.dismiss(owner); }
		h.succeed();
	}
}
