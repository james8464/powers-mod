package com.powers.realm;

import com.powers.PowersMod;
import com.powers.gametest.RiteTestPilot;
import com.powers.power.state.MagicShieldManager;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.LinkedHashMap;
import java.util.Set;

import static com.powers.realm.LarkspurGuardhouse.STONE;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

/** Two keepers, three actual redstone circuits and one private transaction at a time. */
public final class LarkspurGuardhouseGameTests {
	private static final BlockPos WEST=new BlockPos(925,100,-3545), CENTRE=WEST.east(4), EAST=WEST.east(8);

	@GameTest(maxTicks=150)
	public void threeCellsMendOnlyThePaidDamagedWard(GameTestHelper h) {
		var server=h.getLevel().getServer();
		var level=server.getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		h.assertTrue(level!=null && level.getBlockState(STONE).is(Blocks.LODESTONE),"Missing guardhouse lodestone");
		var a=RiteTestPilot.survival(h);
		var b=RiteTestPilot.survival(h);
		var shields=MagicShieldManager.global();
		var before=new LinkedHashMap<BlockPos,BlockState>();
		for (var p:new BlockPos[]{WEST,CENTRE,EAST}) {
			h.assertTrue(level.getBlockState(p).is(Blocks.LEVER) && level.getBlockState(p.south()).is(Blocks.GOLD_BLOCK)
					&& level.getBlockState(p.south().above()).is(Blocks.REDSTONE_LAMP)
					&& !level.getBlockState(p).getValue(BlockStateProperties.POWERED),"Missing idle cell at "+p);
			for (var block:new BlockPos[]{p,p.east(),p.west(),p.south(),p.south().above()})
				before.put(block,level.getBlockState(block));
		}
		h.runBeforeTestEnd(() -> {
			shields.remove(a.getUUID());
			shields.remove(b.getUUID());
			before.forEach((p,s) -> level.setBlock(p,s,2));
		});
		for (int x=1;x<=15;x++) for (int z=-1;z<=1;z++) {
			var floor=STONE.offset(x,-2,z);
			var feet=Vec3.atBottomCenterOf(floor.above());
			boolean panel=z==0 && (x==3 || x==7 || x==11);
			h.assertTrue(level.getBlockState(floor).is(panel?Blocks.TINTED_GLASS:Blocks.IRON_BLOCK)
					&& (!panel || level.getBlockState(floor.below()).is(Blocks.POLISHED_BLACKSTONE))
					&& level.getBlockState(floor).isFaceSturdy(level,floor,net.minecraft.core.Direction.UP)
					&& level.noCollision(a,a.getBoundingBox().move(feet.subtract(a.position()))),"Blocked aisle at "+floor);
		}

		stand(a,server.overworld(),STONE);
		h.assertFalse(tap(a,STONE,MAIN_HAND),"Caught a different dimension");
		stand(a,level,EAST);
		stand(b,level,WEST);
		h.assertFalse(tap(a,EAST,OFF_HAND) || tap(a,STONE,MAIN_HAND),"Offhand or remote activation");
		var claim="guardhouse_lever_claim";
		h.assertTrue(PowerProtectionAdapters.register(claim,0,q -> q.level()!=level
				|| q.action()!=ProtectionAction.TERRAIN || !EAST.equals(q.position())),"Claim conflict");
		try {
			tap(a,EAST,MAIN_HAND);
			h.assertFalse(level.getBlockState(EAST).getValue(BlockStateProperties.POWERED),"Claimed lever moved");
		} finally {
			PowerProtectionAdapters.unregister(claim);
		}
		h.assertTrue(LarkspurGuardhouse.liveCells(level)==0,"Idle battery showed glass");
		power(h,a,EAST);
		h.assertTrue(LarkspurGuardhouse.liveCells(level)==1 && !LarkspurGuardhouse.powered(level),
				"First cell should only show a narrow arc");
		power(h,b,WEST);
		h.assertTrue(LarkspurGuardhouse.liveCells(level)==2 && !LarkspurGuardhouse.powered(level),
				"Two cells should only show a wider arc");
		long now=server.getTickCount();
		h.assertTrue(shields.raise(a.getUUID(),b.getUUID(),20,now+600,true,true),"Failed to lend ward");
		shields.absorb(a.getUUID(),16,now);
		var original=shields.snapshot(a.getUUID(),now);
		stand(a,level,STONE);
		a.setItemInHand(MAIN_HAND,new ItemStack(Items.GOLD_INGOT,3));
		tap(a,STONE,MAIN_HAND);
		h.assertTrue(a.getMainHandItem().getCount()==3 && original.equals(shields.snapshot(a.getUUID(),now)),"Two cells paid");
		power(h,b,CENTRE);
		h.assertTrue(LarkspurGuardhouse.powered(level),"Three live cells failed to raise the dome");
		stand(b,level,STONE);
		b.setItemInHand(MAIN_HAND,new ItemStack(Items.GOLD_INGOT));
		tap(b,STONE,MAIN_HAND);
		h.assertTrue(b.getMainHandItem().getCount()==1 && !shields.active(b.getUUID(),now),"Created a new ward");
		h.assertFalse(tap(a,STONE,OFF_HAND),"Offhand repair");

		claim="guardhouse_terminal_claim";
		h.assertTrue(PowerProtectionAdapters.register(claim,0,q -> q.level()!=level
				|| q.action()!=ProtectionAction.RITUAL || !STONE.equals(q.position())),"Claim conflict");
		try {
			tap(a,STONE,MAIN_HAND);
		} finally {
			PowerProtectionAdapters.unregister(claim);
		}
		level.setBlock(CENTRE.south(),Blocks.STONE.defaultBlockState(),2);
		h.assertTrue(LarkspurGuardhouse.liveCells(level)==0,"Broken circuit still projected an arc");
		tap(a,STONE,MAIN_HAND);
		level.setBlock(CENTRE.south(),before.get(CENTRE.south()),2);
		h.assertTrue(a.getMainHandItem().getCount()==3 && original.equals(shields.snapshot(a.getUUID(),now)),
				"Denied or disconnected terminal took gold");
		h.assertTrue(tap(a,STONE,MAIN_HAND),"Terminal callback absent");
		var repaired=shields.snapshot(a.getUUID(),now).orElseThrow();
		h.assertTrue(repaired.integrity()==16 && repaired.maximum()==20 && repaired.sourceOwner().equals(b.getUUID())
				&& repaired.expiresAt()==now+600 && repaired.reflective() && repaired.dark()
				&& a.getMainHandItem().getCount()==2,"Gift changed owner, duration, traits or repair amount");
		tap(a,STONE,MAIN_HAND);
		tap(a,STONE,MAIN_HAND);
		h.assertTrue(a.getMainHandItem().getCount()==1 && shields.snapshot(a.getUUID(),now).orElseThrow().integrity()==20,
				"Excess payment or integrity");
		shields.raise(b.getUUID(),17,now+300);
		shields.absorb(b.getUUID(),2,now);
		tap(b,STONE,MAIN_HAND);
		h.assertTrue(b.getMainHandItem().isEmpty() && shields.snapshot(b.getUUID(),now).orElseThrow().integrity()==17,
				"Personal Light repair failed");
		stand(b,level,WEST);
		tap(b,WEST,MAIN_HAND);
		h.assertFalse(LarkspurGuardhouse.powered(level),"Lingering lamp held the dome up");
		h.assertTrue(LarkspurGuardhouse.liveCells(level)==2,"Cooling lamp obscured the surviving arc");
		shields.absorb(a.getUUID(),5,now);
		tap(a,STONE,MAIN_HAND);
		h.assertTrue(a.getMainHandItem().getCount()==1 && shields.snapshot(a.getUUID(),now).orElseThrow().integrity()==15,
				"A cooling lamp kept the circuit live");
		power(h,b,WEST);
		a.setItemInHand(OFF_HAND,new ItemStack(Items.AMETHYST_SHARD));
		tap(a,STONE,MAIN_HAND);
		h.assertTrue(a.getMainHandItem().getCount()==1,"Amethyst failed to suppress payment");
		h.succeed();
	}

	private static void power(GameTestHelper h,ServerPlayer keeper,BlockPos lever) {
		var level=keeper.level();
		stand(keeper,level,lever);
		h.assertTrue(tap(keeper,lever,MAIN_HAND) && level.getBlockState(lever).getValue(BlockStateProperties.POWERED)
				&& level.getBlockState(lever.south().above()).getValue(BlockStateProperties.LIT),"No live redstone at "+lever);
	}

	private static void stand(ServerPlayer player,ServerLevel level,BlockPos target) {
		var p=target.equals(STONE)?target.east(2):target.north(2);
		player.teleportTo(level,p.getX()+.5,p.getY()-1,p.getZ()+.5,Set.of(),0,0,false);
		player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		player.setOnGround(true);
	}

	private static boolean tap(ServerPlayer player,BlockPos pos,InteractionHand hand) {
		var hit=new BlockHitResult(Vec3.atCenterOf(pos),pos.equals(STONE)?Direction.EAST:Direction.NORTH,pos,false);
		return UseBlockCallback.EVENT.invoker().interact(player,player.level(),hand,hit)==InteractionResult.SUCCESS;
	}
}
