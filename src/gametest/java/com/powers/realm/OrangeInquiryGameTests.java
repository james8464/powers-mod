package com.powers.realm;

import com.powers.PowerStatusEffects;
import com.powers.PowersMod;
import com.powers.gametest.BossControlResponseGameTests;
import com.powers.gametest.RiteTestPilot;
import com.powers.player.PlayerPowers;
import com.powers.player.SkillSystem;
import com.powers.power.AbilityActivationService;
import com.powers.power.PowerRegistry;
import com.powers.power.abilities.ForcefieldAbility;
import com.powers.power.state.MagicShieldManager;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Set;

import static com.powers.realm.OrangeInquiry.COMPLETE;
import static com.powers.realm.OrangeInquiry.LECTERN;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;
import static net.minecraft.world.InteractionResult.SUCCESS;

/** Walk the generated avenue as two independent visitors. Use Fabric's actual main-hand callback. */
public final class OrangeInquiryGameTests {
	private static final BlockPos WEAVER=new BlockPos(894,77,-4526);
	private static final BlockPos BAKER=new BlockPos(828,79,-4506);

	@GameTest(maxTicks=300)
	public void twoWitnessesOneSeal(GameTestHelper h) {
		var server=h.getLevel().getServer();
		var middle=server.getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		h.assertTrue(middle!=null,"Missing Middleworld");
		h.assertTrue(middle.getBlockState(LECTERN).is(Blocks.LECTERN),"Missing Warden’s lectern");
		var a=RiteTestPilot.survival(h);
		var b=RiteTestPilot.survival(h);
		var mine=BossControlResponseGameTests.capture(a);
		var other=BossControlResponseGameTests.capture(b);
		stand(a,server.overworld(),WEAVER.south(2));
		h.assertFalse(click(a,WEAVER,MAIN_HAND),"Overworld door intercepted");
		stand(a,middle,WEAVER.south(2));
		stand(b,middle,WEAVER.south(3));
		a.setShiftKeyDown(false);
		h.assertFalse(click(a,WEAVER,MAIN_HAND),"Normal door use intercepted");
		a.setShiftKeyDown(true);
		a.setItemInHand(MAIN_HAND,new ItemStack(Items.APPLE));
		h.assertFalse(click(a,WEAVER,MAIN_HAND),"An apple passed for a bare hand");
		a.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		h.assertFalse(click(a,WEAVER,OFF_HAND) || click(a,BAKER,MAIN_HAND),"Offhand or remote knock");
		checkBrokenDoor(h,a,middle);
		a.setItemInHand(OFF_HAND,new ItemStack(Items.AMETHYST_SHARD));
		click(a,WEAVER,MAIN_HAND);
		a.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		h.assertFalse(OrangeInquiry.started(log(a)),"Invalid knock was credited");
		h.assertTrue(click(a,WEAVER.above(),MAIN_HAND) && click(a,WEAVER,MAIN_HAND)
				&& !middle.getBlockState(WEAVER).getValue(DoorBlock.OPEN)
				&& lines(mine,"Weaver ·")==1 && lines(other,"Weaver ·")==0
				&& !OrangeInquiry.started(log(b)),"Door opened, repeated or shared its answer");
		stand(a,middle,LECTERN.east(2));
		h.assertFalse(click(a,LECTERN,MAIN_HAND),"Normal lectern use intercepted");
		a.setItemInHand(MAIN_HAND,new ItemStack(Items.BRUSH));
		click(a,LECTERN,MAIN_HAND);
		h.assertTrue(!log(a).contains(COMPLETE) && OrangeInquiry.guide(log(a)).contains("One more"),
				"Two halves counted as two neighbours");

		stand(a,middle,BAKER.north(2));
		h.assertTrue(click(a,BAKER,MAIN_HAND) && lines(mine,"Baker ·")==1
				&& OrangeInquiry.guide(log(a)).contains(LECTERN.toShortString()),"Nonadjacent pair missed the lectern");
		stand(a,middle,LECTERN.east(2));
		stand(b,middle,LECTERN.east(3));
		a.setItemInHand(MAIN_HAND,new ItemStack(Items.BRUSH));
		a.addEffect(PowerStatusEffects.hidden(MobEffects.WITHER,60,0,true,true));
		String id="test_orange_inquiry";
		h.assertTrue(PowerProtectionAdapters.register(id,0,q -> q.action()!=ProtectionAction.RITUAL
				|| q.level()!=middle || !LECTERN.equals(q.position())),"Claim conflict");
		try {
			click(a,LECTERN,MAIN_HAND);
		} finally {
			PowerProtectionAdapters.unregister(id);
		}
		h.assertTrue(a.hasEffect(MobEffects.WITHER) && !log(a).contains(COMPLETE),"Denied claim granted the blessing");
		h.assertTrue(click(a,LECTERN,MAIN_HAND) && log(a).contains(COMPLETE) && !a.hasEffect(MobEffects.WITHER)
				&& a.hasEffect(MobEffects.RESISTANCE) && a.getEffect(MobEffects.RESISTANCE).getDuration()==1200
				&& lines(mine,"ferry nail")==1 && lines(other,"ferry nail")==0
				&& !b.hasEffect(MobEffects.RESISTANCE) && !log(b).contains(COMPLETE),"Missing or shared revelation");
		a.removeEffect(MobEffects.RESISTANCE);
		click(a,LECTERN,MAIN_HAND);
		h.assertTrue(!a.hasEffect(MobEffects.RESISTANCE) && lines(mine,"ferry nail")==1
				&& OrangeInquiry.guide(log(a)).contains("Emberwatch") && a.getMainHandItem().getDamageValue()==0,
				"Rereading cost durability, lost the account or renewed the reward");

		for (var door:List.of(new BlockPos(860,79,-4506),new BlockPos(828,79,-4526),
				new BlockPos(860,79,-4526),new BlockPos(894,77,-4506),BAKER,WEAVER)) {
			stand(b,middle,door.getZ()==-4506?door.north(2):door.south(2));
			h.assertTrue(click(b,door,MAIN_HAND) && click(b,door.above(),MAIN_HAND)
					&& !middle.getBlockState(door).getValue(DoorBlock.OPEN),"Missing or opened door "+door);
		}
		for (String voice:List.of("Citrus grower","Apothecary","Clockmaker","Painter","Baker","Weaver"))
			h.assertTrue(lines(other,voice+" ·")==1,"Missing or duplicated "+voice);
		stand(b,middle,LECTERN.east(2));
		b.setItemInHand(MAIN_HAND,new ItemStack(Items.BRUSH));
		h.assertTrue(click(b,LECTERN,MAIN_HAND) && log(b).contains(COMPLETE) && b.hasEffect(MobEffects.RESISTANCE)
				&& lines(other,"ferry nail")==1 && lines(mine,"ferry nail")==1
				&& middle.getBlockState(LECTERN).is(Blocks.LECTERN),"First visitor exhausted the account");
		h.succeed();
	}

	@GameTest(maxTicks=300)
	public void theHallSheltersItsGuests(GameTestHelper h) {
		var server=h.getLevel().getServer();
		var level=server.getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		h.assertTrue(level!=null && level.getBlockState(LECTERN).is(Blocks.LECTERN),"Missing hall");
		var caster=RiteTestPilot.survival(h);
		var data=PlayerPowers.get(caster);
		data.setSlots(caster,List.of("powers:forcefield","powers:flight","powers:double_health"));
		var messages=BossControlResponseGameTests.capture(caster);
		var floor=RiteTestPilot.survival(h);
		var gallery=RiteTestPilot.survival(h);
		var room=RiteTestPilot.survival(h);
		var near=RiteTestPilot.survival(h);
		var outside=RiteTestPilot.survival(h);
		var guests=List.of(floor,gallery,room,near,outside);
		var shields=MagicShieldManager.global();
		h.runBeforeTestEnd(() -> {
			for (var guest:guests) ForcefieldAbility.clear(guest.getUUID());
			ForcefieldAbility.clear(caster.getUUID());
		});
		place(caster,level,LECTERN.east());
		place(floor,level,new BlockPos(805,80,-4516));
		place(gallery,level,new BlockPos(805,86,-4524));
		place(room,level,LECTERN.west(3));
		place(near,level,LECTERN.east(2));
		place(outside,level,new BlockPos(810,80,-4516));
		long tick=server.getTickCount();
		field(h,caster,true);
		h.assertTrue(shields.active(near.getUUID(),tick) && !shields.active(floor.getUUID(),tick),
				"Unsolved case changed ordinary sharing "+level.players().size()+" players "+caster.position()+" "+near.position()+" active "+shields.activeOwners(tick).size());
		field(h,caster,false);
		ForcefieldAbility.clear(near.getUUID());
		data.discoverRealmMemory(COMPLETE);
		place(caster,level,LECTERN.east(3));
		field(h,caster,true);
		h.assertFalse(shields.active(floor.getUUID(),tick),"Hall opened away from the desk");
		field(h,caster,false);
		ForcefieldAbility.clear(near.getUUID());
		place(caster,level,LECTERN.east());

		floor.setShiftKeyDown(true);
		gallery.setItemInHand(OFF_HAND,new ItemStack(Items.AMETHYST_SHARD));
		room.setGameMode(GameType.SPECTATOR);
		String id="test_hall_shelter";
		h.assertTrue(PowerProtectionAdapters.register(id,0,q -> q.action()!=ProtectionAction.RITUAL
				|| q.level()!=level || !near.getUUID().equals(q.target())),"Claim conflict");
		try {
			field(h,caster,true);
			for (var guest:guests) h.assertFalse(shields.active(guest.getUUID(),tick),
					"Protected, outside or unwilling guest received a field at "+guest.blockPosition());
			h.assertTrue(lines(messages,"seal shelters")==0,"Empty shelter reported success");
			field(h,caster,false);
		} finally {
			PowerProtectionAdapters.unregister(id);
		}

		floor.setShiftKeyDown(false);
		gallery.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		room.setGameMode(GameType.SURVIVAL);
		h.assertTrue(ForcefieldAbility.grantWard(near,near,400,true),"Missing independent ward");
		var stronger=shields.snapshot(near.getUUID(),tick);
		field(h,caster,true);
		var light=shields.snapshot(caster.getUUID(),tick).orElseThrow();
		for (var guest:List.of(floor,gallery,room))
			h.assertTrue(shields.snapshot(guest.getUUID(),tick).orElseThrow().equals(light),
					"Different strength, alignment or expiry on "+guest.blockPosition());
		h.assertTrue(!light.dark() && light.sourceOwner().equals(caster.getUUID())
				&& lines(messages,"seal shelters 3 guests")==1 && !shields.active(outside.getUUID(),tick)
				&& stronger.equals(shields.snapshot(near.getUUID(),tick)),"Wrong count, porch included or ward replaced");
		place(outside,level,new BlockPos(804,80,-4516));
		field(h,caster,false);
		h.assertTrue(!shields.active(outside.getUUID(),tick) && shields.active(floor.getUUID(),tick),
				"Dismissal recast the shelter or took a guest's field");
		caster.addTag(SkillSystem.DARKNESS_TAG);
		field(h,caster,true);
		var dark=shields.snapshot(outside.getUUID(),tick).orElseThrow();
		h.assertTrue(dark.dark() && dark.equals(shields.snapshot(caster.getUUID(),tick).orElseThrow())
				&& lines(messages,"seal shelters 1 guest.")==1 && shields.snapshot(floor.getUUID(),tick).orElseThrow().equals(light)
				&& stronger.equals(shields.snapshot(near.getUUID(),tick)),"Wrong donor or duplicate grants on a dark recast");
		h.succeed();
	}

	private static void place(ServerPlayer player,ServerLevel level,BlockPos pos) {
		stand(player,level,pos);
		player.setShiftKeyDown(false);
		player.setOnGround(true);
	}

	private static void field(GameTestHelper h,ServerPlayer player,boolean raising) {
		var data=PlayerPowers.get(player);
		if (raising) {
			data.clearCooldown("powers:forcefield");
			data.forceRestoreEnergy();
		}
		int before=data.energy();
		var result=AbilityActivationService.activate(player,PowerRegistry.get("forcefield").ability(),"powers:forcefield");
		h.assertTrue(result==AbilityActivationService.Result.ACTIVATED && (raising?data.energy()<before:data.energy()==before),
				"Unexpected Forcefield payment or activation "+result+" at "+player.blockPosition());
	}

	private static void checkBrokenDoor(GameTestHelper h,ServerPlayer a,ServerLevel level) {
		var lower=level.getBlockState(WEAVER);
		var upper=level.getBlockState(WEAVER.above());
		int flags=Block.UPDATE_CLIENTS | Block.UPDATE_SUPPRESS_DROPS | Block.UPDATE_SKIP_ON_PLACE | Block.UPDATE_KNOWN_SHAPE;
		try {
			level.setBlock(WEAVER,lower.setValue(DoorBlock.OPEN,true),flags);
			level.setBlock(WEAVER.above(),upper.setValue(DoorBlock.OPEN,true),flags);
			h.assertFalse(click(a,WEAVER,MAIN_HAND),"Open door answered");
			level.setBlock(WEAVER,lower,flags);
			level.setBlock(WEAVER.above(),Blocks.AIR.defaultBlockState(),flags);
			h.assertFalse(click(a,WEAVER,MAIN_HAND),"Half a door answered");
		} finally {
			level.setBlock(WEAVER,lower,flags);
			level.setBlock(WEAVER.above(),upper,flags);
		}
	}

	private static void stand(ServerPlayer player,ServerLevel level,BlockPos feet) {
		level.getBlockState(feet);
		player.teleportTo(level,feet.getX()+.5,feet.getY(),feet.getZ()+.5,Set.of(),180,0,false);
		player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		player.setShiftKeyDown(true);
		player.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
	}

	private static boolean click(ServerPlayer player,BlockPos pos,InteractionHand hand) {
		var face=LECTERN.equals(pos)?Direction.EAST:pos.getZ()==-4506?Direction.NORTH:Direction.SOUTH;
		var point=Vec3.atCenterOf(pos).add(face.getStepX()*.5,0,face.getStepZ()*.5);
		return UseBlockCallback.EVENT.invoker().interact(player,player.level(),hand,
				new BlockHitResult(point,face,pos,false))==SUCCESS;
	}

	private static List<String> log(ServerPlayer player) {
		return PlayerPowers.get(player).realmMemories();
	}

	private static long lines(List<ClientboundSystemChatPacket> messages,String part) {
		return messages.stream().filter(packet -> packet.content().getString().contains(part)).count();
	}
}
