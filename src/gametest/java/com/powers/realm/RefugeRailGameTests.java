package com.powers.realm;

import com.powers.PowersMod;
import com.powers.gametest.RiteTestPilot;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.vehicle.minecart.Minecart;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Set;

import static com.powers.realm.worldgen.RefugeRail.NORTH_STOP;
import static com.powers.realm.worldgen.RefugeRail.SOUTH_STOP;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED;

public final class RefugeRailGameTests {
	@GameTest(maxTicks=1800)
	public void oneHandLaidCartStopsAndReturnsWithItsRider(GameTestHelper h) {
		var level=h.getLevel().getServer().getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		h.assertTrue(level!=null,"Missing Middleworld");
		int x=NORTH_STOP.getX()>>4;
		for (int b=NORTH_STOP.getZ()>>4;b<=SOUTH_STOP.getZ()>>4;b++) {
			int z=b;
			if (level.setChunkForced(x,z,true)) h.runBeforeTestEnd(()->level.setChunkForced(x,z,false));
			level.getChunk(x,z);
		}
		// Accelerated ticks can expire while the cavern edges are still generating.
		for (int a=x-2;a<=x+2;a++) for (int b=(NORTH_STOP.getZ()>>4)-2;b<=(SOUTH_STOP.getZ()>>4)+2;b++)
			level.getChunk(a,b);
		var run=new Run(h,level);
		h.startSequence()
				.thenWaitUntil(()->h.assertTrue(level.isPositionEntityTicking(NORTH_STOP)
						&& level.isPositionEntityTicking(SOUTH_STOP),"Waiting for both platforms"))
				.thenExecute(run::board)
				.thenExecuteAfter(5,()->run.stopped(NORTH_STOP))
				.thenExecute(()->run.switchRail(NORTH_STOP,true))
				.thenWaitUntil(()->run.departed(NORTH_STOP))
				.thenExecute(()->run.switchRail(NORTH_STOP,false))
				.thenWaitUntil(()->run.stopped(SOUTH_STOP))
				.thenExecuteAfter(8,()->run.stopped(SOUTH_STOP))
				.thenExecute(()->run.switchRail(SOUTH_STOP,true))
				.thenWaitUntil(()->run.departed(SOUTH_STOP))
				.thenExecute(()->run.switchRail(SOUTH_STOP,false))
				.thenWaitUntil(()->run.stopped(NORTH_STOP))
				.thenExecuteAfter(8,()->run.stopped(NORTH_STOP))
				.thenSucceed();
	}

	private static final class Run {
		final GameTestHelper h;
		final ServerLevel level;
		ServerPlayer rider;
		Minecart cart;

		Run(GameTestHelper h,ServerLevel level) {
			this.h=h;
			this.level=level;
		}

		void board() {
			for (var stop:List.of(NORTH_STOP,SOUTH_STOP)) {
				h.assertTrue(level.getBlockState(stop).is(Blocks.POWERED_RAIL)
						&& !level.getBlockState(stop).getValue(POWERED),"Missing brake at "+stop);
				for (var pos:List.of(stop,stop.east().above(),signal(stop))) {
					var state=level.getBlockState(pos);
					h.runBeforeTestEnd(()->level.setBlock(pos,state,Block.UPDATE_CLIENTS));
				}
			}
			rider=RiteTestPilot.survival(h);
			var feet=NORTH_STOP.west();
			rider.teleportTo(level,feet.getX()+.5,feet.getY(),feet.getZ()+.5,Set.of(),-90,45,false);
			rider.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
			rider.setOnGround(true);
			rider.setItemInHand(MAIN_HAND,new ItemStack(Items.MINECART));
			var area=new AABB(NORTH_STOP).inflate(.5);
			h.assertTrue(level.getEntitiesOfClass(Minecart.class,area).isEmpty(),"Cart supplied at the platform");
			use(NORTH_STOP);
			var found=level.getEntitiesOfClass(Minecart.class,area);
			h.assertTrue(found.size()==1 && rider.getMainHandItem().isEmpty(),"Survival placement consumed the wrong amount");
			cart=found.getFirst();
			h.runBeforeTestEnd(cart::discard);
			cart.interact(rider,MAIN_HAND,Vec3.ZERO);
			h.assertTrue(rider.getVehicle()==cart,"Cannot board the placed cart");
		}

		private static BlockPos signal(BlockPos stop) {
			return stop.east().relative(stop.equals(NORTH_STOP)?Direction.NORTH:Direction.SOUTH);
		}

		private void use(BlockPos pos) {
			var hit=new BlockHitResult(Vec3.atBottomCenterOf(pos).add(0,.125,0),Direction.UP,pos,false);
			h.assertTrue(rider.distanceToSqr(hit.getLocation())<16,"Out of reach at "+rider.position());
			var result=rider.gameMode.useItemOn(rider,level,rider.getMainHandItem(),MAIN_HAND,hit);
			h.assertTrue(result.consumesAction(),"Use failed at "+pos+" with "+result);
		}

		void switchRail(BlockPos stop,boolean on) {
			var handle=stop.east().above();
			use(handle);
			h.assertTrue(level.getBlockState(handle).getValue(POWERED)==on
					&& level.getBlockState(stop).getValue(POWERED)==on,"Lever failed to drive rail at "+stop);
			if (on) h.assertTrue(level.getBlockState(signal(stop)).getValue(LIT),"Signal stayed dark");
		}

		void departed(BlockPos stop) {
			h.assertTrue(Math.abs(cart.getZ()-stop.getZ()-.5)>1.25,"Cart failed to start from "+stop+" at "+cart.position());
		}

		void stopped(BlockPos stop) {
			h.assertTrue(cart.blockPosition().equals(stop) && cart.getDeltaMovement().horizontalDistanceSqr()<1e-6,
					"Expected brake at "+stop+", got "+cart.position()+" moving "+cart.getDeltaMovement());
			h.assertTrue(cart.isAlive() && rider.getVehicle()==cart && rider.getHealth()==rider.getMaxHealth(),"Lost or hurt rider");
			h.assertFalse(level.getBlockState(signal(stop)).getValue(LIT),"Signal still green at idle stop");
		}
	}
}
