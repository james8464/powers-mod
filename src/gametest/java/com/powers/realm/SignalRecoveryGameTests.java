package com.powers.realm;

import com.powers.PowersMod;
import com.powers.gametest.BossControlResponseGameTests;
import com.powers.gametest.RiteTestPilot;
import com.powers.power.AmethystDampening;
import com.powers.protection.PowerProtectionAdapters;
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
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Set;

import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

public final class SignalRecoveryGameTests {
	private static final BlockPos PLATE=new BlockPos(79,119,-4534);
	private static final BlockPos CONSOLE=new BlockPos(77,119,-4536);
	private static final BlockPos AISLE=PLATE.west(2);

	@GameTest(maxTicks=300)
	public void firstPassageRequiresBothSealsAndReturnsTheGroup(GameTestHelper h) {
		var level=school(h);
		var lab=new BlockPos(102,67,-4530);
		var town=com.powers.realm.worldgen.FirstHearth.LANDING;
		for(var site:List.of(lab,town)) {
			level.getChunkAt(site);
			int x=site.getX()>>4,z=site.getZ()>>4;
			if(level.setChunkForced(x,z,true)) h.runBeforeTestEnd(()->level.setChunkForced(x,z,false));
		}
		com.powers.gametest.GameTestClock.atNormalServerRate(h,1,299);
		h.startSequence().thenWaitUntil(()->h.assertTrue(level.isPositionEntityTicking(lab)
				&& level.isPositionEntityTicking(town),"Waiting for both seals")).thenExecute(()->{
			var player=visitor(h,level,lab);
			var passenger=visitor(h,level,lab.east());
			var device=com.powers.ImportedPackItems.item("imported_device_miniportal").getDefaultInstance();
			player.setItemInHand(MAIN_HAND,device);
			player.setItemInHand(OFF_HAND,ItemStack.EMPTY);
			h.assertTrue(com.powers.item.FirstPassage.destination(player)==null,"Route without the key");
			player.setItemInHand(OFF_HAND,new ItemStack(Items.REDSTONE));
			Runnable travel=()->{
				player.getCooldowns().removeCooldown(player.getCooldowns().getCooldownGroup(device));
				device.getItem().use(level,player,MAIN_HAND);
			};
			var seal=level.getBlockState(town.below());
			h.assertTrue(seal.is(Blocks.CHISELED_COPPER.waxed().exposed()),"Missing town seal");
			var oldFloor=level.getBlockState(lab.below());
			level.setBlock(lab.below(),Blocks.STONE.defaultBlockState(),Block.UPDATE_CLIENTS);
			try {
				travel.run();
				h.assertTrue(player.blockPosition().equals(lab) && com.powers.item.MiniportalRules.remaining(device)==2,
						"Missing departure seal spent a charge");
			} finally {
				level.setBlock(lab.below(),oldFloor,Block.UPDATE_CLIENTS);
			}
			level.setBlock(town.below(),Blocks.STONE.defaultBlockState(),Block.UPDATE_CLIENTS);
			h.runBeforeTestEnd(()->level.setBlock(town.below(),seal,Block.UPDATE_CLIENTS));
			travel.run();
			h.startSequence().thenIdle(12).thenExecute(()->{
				h.assertTrue(player.blockPosition().equals(lab) && com.powers.item.MiniportalRules.remaining(device)==2,
						"Broken receiving seal must not spend a charge");
				level.setBlock(town.below(),seal,Block.UPDATE_CLIENTS);
				var space=level.getBlockState(town);
				level.setBlock(town,Blocks.STONE.defaultBlockState(),Block.UPDATE_CLIENTS);
				try {
					travel.run();
					h.assertTrue(player.blockPosition().equals(lab) && com.powers.item.MiniportalRules.remaining(device)==2,
							"Obstructed landing spent a charge");
				} finally {
					level.setBlock(town,space,Block.UPDATE_CLIENTS);
				}
				travel.run();
			}).thenWaitUntil(()->h.assertTrue(player.blockPosition().equals(town)
					&& passenger.blockPosition().equals(town.east()) && com.powers.item.MiniportalRules.remaining(device)==1,
					"Outbound route failed from "+player.blockPosition())).thenExecute(travel)
					.thenWaitUntil(()->h.assertTrue(player.blockPosition().equals(lab) && passenger.blockPosition().equals(lab.east())
							&& com.powers.item.MiniportalRules.remaining(device)==0 && player.getOffhandItem().is(Items.REDSTONE),
							"Return must preserve the key and use the last charge")).thenSucceed();
		});
	}

	@GameTest(maxTicks=300)
	public void returnBenchOpensBothWaysAndSpendsOneBlockPerWinding(GameTestHelper h) {
		var level=school(h);
		var core=RelayWinding.CORE;
		level.getChunkAt(core);
		int cx=core.getX()>>4,cz=core.getZ()>>4;
		if (level.setChunkForced(cx,cz,true)) h.runBeforeTestEnd(()->level.setChunkForced(cx,cz,false));
		com.powers.gametest.GameTestClock.atNormalServerRate(h,1,299);
		h.startSequence().thenWaitUntil(()->h.assertTrue(level.isPositionEntityTicking(core),"Waiting for vault"))
				.thenExecute(()->{
					var player=visitor(h,level,core.west(2));
					var service=core.offset(6,-8,-2);
					for(var side:List.of(Direction.EAST,Direction.WEST)) {
						var handle=service.above().south().relative(side);
						for(boolean open:new boolean[]{true,false}) {
							level.getBlockState(handle).useWithoutItem(level,player,
									new BlockHitResult(Vec3.atCenterOf(handle),side,handle,false));
							h.assertTrue(level.getBlockState(service).getValue(BlockStateProperties.OPEN)==open
									&& level.getBlockState(service.above()).getValue(BlockStateProperties.OPEN)==open,
									"Counterweight service door jammed at "+handle);
							if(open) h.assertTrue(level.getBlockState(service.above().south(2))
									.getValue(BlockStateProperties.LIT),"Service lamp failed");
						}
					}
					var door=core.west(4);
					for (var lever:List.of(door.above().south().west(),door.above().south().east())) {
						for (boolean open:new boolean[]{true,false}) {
							level.getBlockState(lever).useWithoutItem(level,player,
									new BlockHitResult(Vec3.atCenterOf(lever),Direction.UP,lever,false));
							h.assertTrue(level.getBlockState(door).getValue(BlockStateProperties.OPEN)==open
									&& level.getBlockState(door.above()).getValue(BlockStateProperties.OPEN)==open,
									"Return door jammed at "+lever+" expected "+open);
						}
					}
					var device=com.powers.ImportedPackItems.item("imported_device_miniportal").getDefaultInstance();
					player.setItemInHand(MAIN_HAND,device);
					player.setItemInHand(OFF_HAND,new ItemStack(Items.REDSTONE_BLOCK,2));
					Runnable wind=()->h.assertTrue(UseBlockCallback.EVENT.invoker().interact(player,level,MAIN_HAND,
							new BlockHitResult(Vec3.atCenterOf(core),Direction.WEST,core,false))==InteractionResult.SUCCESS,
							"Bench did not handle the device");
					var contact=core.below().south();
					var old=level.getBlockState(contact);
					try {
						level.setBlock(contact,Blocks.STONE.defaultBlockState(),Block.UPDATE_CLIENTS);
						wind.run();
						h.assertTrue(player.getOffhandItem().getCount()==2,"Charged across a broken contact");
					} finally {
						level.setBlock(contact,old,Block.UPDATE_CLIENTS);
					}
					player.getInventory().add(new ItemStack(Items.AMETHYST_SHARD));
					wind.run();
					h.assertTrue(player.getOffhandItem().getCount()==2,"Amethyst failed");
					player.getInventory().clearContent();
					AmethystDampening.update(player);
					h.assertTrue(!AmethystDampening.isDampened(player),"Failed to clear amethyst");
					player.setItemInHand(MAIN_HAND,device);
					player.setItemInHand(OFF_HAND,new ItemStack(Items.REDSTONE_BLOCK,2));
					wind.run();
					wind.run();
					h.assertTrue(com.powers.item.MiniportalRules.remaining(player.getMainHandItem().copy())==10
							&& player.getOffhandItem().getCount()==1,"Charges "+com.powers.item.MiniportalRules.remaining(device)+" with fuel "+player.getOffhandItem().getCount());
					var anchor=com.powers.ImportedPackItems.item("imported_artifact_lodestone").getDefaultInstance();
					var end=core.south(4);
					level.getChunkAt(end.south(2));
					anchor.set(com.powers.PowersDataComponents.TRAVEL_ANCHOR,new com.powers.item.TravelAnchorData(
							level.dimension().identifier(),end.getX(),end.getY(),end.getZ(),"Bench"));
					player.getInventory().add(anchor);
					var left=visitor(h,level,core.west(2).north());
					var right=visitor(h,level,core.west(2).south());
					var distant=visitor(h,level,core.east(3));
					// A fifth visitor inside the radius would land in the cartographer’s desk.
					var blocked=visitor(h,level,core.west(2).south(2));
					h.assertTrue(level.getBlockState(end.south(2)).is(Blocks.STRIPPED_DARK_OAK_WOOD),"Missing desk");
					device.getItem().use(level,player,MAIN_HAND);
					h.startSequence().thenWaitUntil(()->h.assertTrue(player.blockPosition().equals(end)
							&& left.blockPosition().equals(end.north()) && right.blockPosition().equals(end.south())
							&& distant.blockPosition().equals(core.east(3))
							&& blocked.blockPosition().equals(core.west(2).south(2))
							&& com.powers.item.MiniportalRules.remaining(device)==9,
							"Arrival at "+end+" with "+com.powers.item.MiniportalRules.remaining(device)
							+" charges. Caster, north, south, distant, blocked: "
							+List.of(player,left,right,distant,blocked).stream().map(p->p.blockPosition()).toList())).thenSucceed();
				});
	}

	@GameTest(maxTicks=300)
	public void signalSchoolMeadowRelaysLightInOrderAndReset(GameTestHelper h) {
		var level=school(h);
		var handle=new BlockPos(86,87,-4547);
		int x=handle.getX()>>4,z=handle.getZ()>>4;
		level.getChunkAt(handle);
		if (level.setChunkForced(x,z,true)) h.runBeforeTestEnd(()->level.setChunkForced(x,z,false));
		com.powers.gametest.GameTestClock.atNormalServerRate(h,1,299);
		h.startSequence().thenWaitUntil(()->h.assertTrue(level.isPositionEntityTicking(handle),"Waiting for meadow"))
				.thenExecute(()->{
					var player=visitor(h,level,handle.east());
					player.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
					Runnable flip=()->level.getBlockState(handle).useWithoutItem(level,player,
							new BlockHitResult(Vec3.atCenterOf(handle),Direction.UP,handle,false));
					checkRelays(h,level,handle,0);
					flip.run();
					h.startSequence().thenIdle(5).thenExecute(()->checkRelays(h,level,handle,1))
							.thenIdle(8).thenExecute(()->checkRelays(h,level,handle,2))
							.thenIdle(8).thenExecute(()->checkRelays(h,level,handle,3))
							.thenExecute(flip).thenIdle(26).thenExecute(()->checkRelays(h,level,handle,0))
							.thenExecute(flip).thenIdle(22).thenExecute(()->checkRelays(h,level,handle,3))
							.thenExecute(flip).thenIdle(26).thenExecute(()->checkRelays(h,level,handle,0))
							.thenSucceed();
				});
	}

	private static void checkRelays(GameTestHelper h,ServerLevel level,BlockPos handle,int lit) {
		for (int i=0;i<3;i++) {
			var lamp=handle.west(3+2*i);
			var light=level.getBlockState(lamp);
			var note=level.getBlockState(lamp.north());
			h.assertTrue(light.is(Blocks.REDSTONE_LAMP) && light.getValue(BlockStateProperties.LIT)==(i<lit),
					"Expected "+lit+" lamps, found "+light+" at "+lamp);
			h.assertTrue(note.is(Blocks.NOTE_BLOCK) && note.getValue(BlockStateProperties.POWERED)==(i<lit)
					&& level.isEmptyBlock(lamp.north().above()),"Note "+i+" did not follow its lamp at stage "+lit);
		}
	}

	@GameTest(maxTicks=300)
	public void aPatientCanTreatThemselvesButCannotWasteDustAtFullHealth(GameTestHelper h) {
		var level=school(h);
		whenReady(h,level,()->{
			var patient=visitor(h,level,PLATE);
			patient.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
			var reader=BossControlResponseGameTests.capture(patient);
			var bystander=BossControlResponseGameTests.capture(visitor(h,level,AISLE.west()));
			var desk=PLATE.offset(3,0,-2);
			patient.setPos(Vec3.atBottomCenterOf(PLATE.east(2)));
			var read=new BlockHitResult(Vec3.atCenterOf(desk),Direction.WEST,desk,false);
			h.assertTrue(UseBlockCallback.EVENT.invoker().interact(patient,level,MAIN_HAND,read)==InteractionResult.SUCCESS,
					"Missing night register");
			patient.setPos(Vec3.atBottomCenterOf(PLATE));
			h.assertTrue(tap(patient),"Missing console instructions");
			for (String text:List.of("Night register","Morning shift","Stand on the black plate")) {
				h.assertTrue(reader.stream().anyMatch(m->!m.overlay() && m.content().getString().contains(text)),
						"Reader cannot scroll back to "+text);
				h.assertTrue(bystander.stream().noneMatch(m->m.content().getString().contains(text)),
						"Shared a private reading with the room");
			}
			patient.setItemInHand(MAIN_HAND,new ItemStack(Items.REDSTONE,2));
			press(h,level,patient);
			patient.setHealth(patient.getMaxHealth()-1);
			h.assertTrue(tap(patient),"Console missed the main-hand click");
			h.assertTrue(patient.getHealth()==patient.getMaxHealth() && dust(patient)==1,"Last half heart cost more than one dust");
			tap(patient);
			h.assertTrue(patient.getHealth()==patient.getMaxHealth() && dust(patient)==1,"Full health consumed a second dust");
			h.succeed();
		});
	}

	@GameTest(maxTicks=300)
	public void consentAndBothInventoriesMatterBeforeAnyDustIsSpent(GameTestHelper h) {
		var level=school(h);
		whenReady(h,level,()->{
			var medic=visitor(h,level,AISLE);
			var patient=visitor(h,level,PLATE);
			press(h,level,patient);
			refused(h,medic,patient,"A stranger healed a standing patient");
			patient.setShiftKeyDown(true);
			for (var player:List.of(medic,patient)) {
				player.setItemInHand(OFF_HAND,Items.AMETHYST_SHARD.getDefaultInstance());
				refused(h,medic,patient,"Carried amethyst failed to suppress the machine");
				player.setItemInHand(OFF_HAND,ItemStack.EMPTY);
				AmethystDampening.update(player);
			}
			var second=visitor(h,level,PLATE);
			second.setShiftKeyDown(true);
			refused(h,medic,patient,"The machine chose a patient from a crowd");
			h.assertTrue(second.getHealth()==10,"The second player received treatment on a shared plate");
			second.setPos(Vec3.atBottomCenterOf(AISLE.west(2)));
			h.assertTrue(tap(medic),"No response from the treatment console");
			h.assertTrue(patient.getHealth()==18 && dust(medic)==1,"Expected four hearts for one dust");
			h.assertTrue(medic.getHealth()==10 && dust(patient)==2,"The console charged or healed the wrong person");
			h.succeed();
		});
	}

	@GameTest(maxTicks=300)
	public void theCircuitRequiresAnIntactUnclaimedStationAndAnOperatorWithinReach(GameTestHelper h) {
		var level=school(h);
		whenReady(h,level,()->{
			var medic=visitor(h,level,AISLE);
			var patient=visitor(h,level,PLATE);
			patient.setShiftKeyDown(true);
			press(h,level,patient);
			String key="signal_recovery_test";
			for (var pos:List.of(CONSOLE,PLATE)) {
				h.assertTrue(PowerProtectionAdapters.register(key,0,q->!pos.equals(q.position())),"Could not register station claim");
				try {
					refused(h,medic,patient,"Ignored claim at "+pos);
				} finally {
					PowerProtectionAdapters.unregister(key);
				}
			}
			for (var pos:List.of(CONSOLE,PLATE.below(),AISLE.north().above())) {
				var old=level.getBlockState(pos);
				try {
					level.setBlock(pos,Blocks.STONE.defaultBlockState(),Block.UPDATE_CLIENTS);
					refused(h,medic,patient,"Ignored broken circuit or obstruction at "+pos);
				} finally {
					level.setBlock(pos,old,Block.UPDATE_CLIENTS);
				}
			}
			medic.setPos(Vec3.atBottomCenterOf(AISLE.west(6)));
			refused(h,medic,patient,"Out-of-reach treatment");
			medic.setPos(Vec3.atBottomCenterOf(AISLE));
			h.assertTrue(tap(medic) && patient.getHealth()==18 && dust(medic)==1,"Station did not recover");
			h.succeed();
		});
	}

	private static void whenReady(GameTestHelper h,ServerLevel level,Runnable visit) {
		int x=PLATE.getX()>>4,z=PLATE.getZ()>>4;
		if (level.setChunkForced(x,z,true)) h.runBeforeTestEnd(()->level.setChunkForced(x,z,false));
		com.powers.gametest.GameTestClock.atNormalServerRate(h,1,299);
		h.startSequence().thenWaitUntil(()->h.assertTrue(level.isPositionEntityTicking(PLATE),"Waiting for the loft"))
				.thenExecute(visit);
	}

	private static ServerLevel school(GameTestHelper h) {
		var level=h.getLevel().getServer().getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		h.assertTrue(level!=null,"Missing Middleworld");
		level.getChunkAt(PLATE);
		h.assertTrue(level.getBlockState(PLATE).is(Blocks.POLISHED_BLACKSTONE_PRESSURE_PLATE)
				&& level.getBlockState(PLATE.below()).is(Blocks.REDSTONE_LAMP),"Missing treatment plate");
		h.assertTrue(level.getBlockState(CONSOLE).is(Blocks.CHISELED_COPPER.waxed().unaffected()),"Missing copper console");
		return level;
	}

	private static ServerPlayer visitor(GameTestHelper h,ServerLevel level,BlockPos pos) {
		var player=RiteTestPilot.survival(h);
		player.teleportTo(level,pos.getX()+.5,pos.getY(),pos.getZ()+.5,Set.of(),180,20,false);
		player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		player.setOnGround(true);
		player.setShiftKeyDown(false);
		player.setHealth(10);
		player.setItemInHand(MAIN_HAND,new ItemStack(Items.REDSTONE,2));
		return player;
	}

	private static void press(GameTestHelper h,ServerLevel level,ServerPlayer patient) {
		level.getBlockState(PLATE).entityInside(level,PLATE,patient,InsideBlockEffectApplier.NOOP,false);
		h.assertTrue(level.getBlockState(PLATE).getValue(BlockStateProperties.POWERED)
				&& level.getBlockState(PLATE.below()).getValue(BlockStateProperties.LIT),"Plate did not light the floor");
	}

	private static boolean tap(ServerPlayer player) {
		var hit=new BlockHitResult(Vec3.atCenterOf(CONSOLE).relative(Direction.SOUTH,.5),Direction.SOUTH,CONSOLE,false);
		return UseBlockCallback.EVENT.invoker().interact(player,player.level(),MAIN_HAND,hit)==InteractionResult.SUCCESS;
	}

	private static int dust(ServerPlayer player) {
		return player.getMainHandItem().getCount();
	}

	private static void refused(GameTestHelper h,ServerPlayer medic,ServerPlayer patient,String reason) {
		tap(medic);
		h.assertTrue(medic.getHealth()==10 && patient.getHealth()==10 && dust(medic)==2 && dust(patient)==2,reason);
	}
}
