package com.powers.realm;

import com.mojang.authlib.GameProfile;
import com.powers.PowersItems;
import com.powers.PowersMod;
import com.powers.player.PlayerPowers;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import io.netty.channel.embedded.EmbeddedChannel;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.TrailParticleOption;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static com.powers.realm.ColourKingdom.ALL;
import static com.powers.realm.ColourKingdom.BLUE;
import static com.powers.realm.ColourKingdom.ORANGE;
import static com.powers.realm.ColourKingdom.RED;
import static com.powers.realm.ColourKingdom.VIOLET;
import static com.powers.realm.worldgen.PrismBench.ARRIVAL;
import static com.powers.realm.worldgen.PrismBench.LEVER;
import static com.powers.realm.worldgen.PrismBench.PAD;
import static com.powers.realm.worldgen.PrismBench.PISTON;
import static com.powers.realm.worldgen.PrismBench.chest;
import static com.powers.realm.worldgen.PrismBench.socket;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

/** Real Hub geometry and two Survival inventories. All clicks enter the ordinary block callback. */
public final class PrismFusionGameTests {
	@GameTest(maxTicks=160)
	public void theNotesAndThePriceBelongToOneVisitor(GameTestHelper h) {
		var level=hub(h);
		var lever=level.getBlockState(LEVER);
		var piston=level.getBlockState(PISTON);
		var a=visitor(h,level,"FirstPrism");
		var b=visitor(h,level,"LastPrism");
		var log=List.copyOf(PlayerPowers.get(a.p).realmMemories());
		var bag=a.p.getInventory();
		bag.setItem(8,new ItemStack(PowersItems.RED_CRYSTAL));
		for (int i=9;i<bag.getNonEquipmentItems().size();i++) bag.setItem(i,new ItemStack(Items.DIRT,64));
		bag.setItem(7,new ItemStack(Items.NETHER_STAR,3));
		a.stand(socket(RED).west(2));
		a.tap(chest(RED),BLUE.ordinal());
		h.assertTrue(a.heard("Red Crystal") && a.use(chest(RED),OFF_HAND),"Wrong colour or offhand fell through");
		a.tap(chest(RED).below(),RED.ordinal());
		h.assertTrue(a.chimes()==0 && a.heard("Aim at the chest"),"Touched the post instead of a latch");
		a.note(RED);
		a.note(RED);
		h.assertTrue(a.chimes()==1 && b.chimes()==0,"Duplicate or public chime");
		for (var k:ALL) if (k!=RED && k!=VIOLET) a.note(k);
		b.note(VIOLET);
		a.pull();
		b.pull();
		h.assertTrue(a.chimes()==6 && b.chimes()==1 && a.heard("Violet is still silent")
				&& !a.converged() && !b.converged(),"Pooled the two visits");
		for (var k:ALL) h.assertTrue(bag.getItem(k.ordinal()).is(KingdomAnswers.stone(k)),"Deposited "+k);
		a.note(VIOLET);
		a.pull();
		a.pull();
		h.assertTrue(bag.getItem(0).is(PowersItems.RAINBOW_CRYSTAL) && bag.getItem(0).getCount()==1
				&& bag.getItem(7).is(Items.NETHER_STAR) && bag.getItem(7).getCount()==2
				&& bag.getItem(8).is(PowersItems.RED_CRYSTAL),"Full pack lost the spare or consumed a second star");
		for (int i=1;i<=6;i++) h.assertTrue(bag.getItem(i).isEmpty(),"Unspent colour "+i);
		for (int i=9;i<36;i++) h.assertTrue(bag.getItem(i).is(Items.DIRT) && bag.getItem(i).getCount()==64,"Lost cargo "+i);
		h.assertTrue(a.chimes()==7 && a.converged() && !b.converged() && a.heard("one Rainbow Crystal")
				&& log.equals(PlayerPowers.get(a.p).realmMemories()),"Delivery, projection privacy or memory changed");
		for (var k:ALL.reversed()) b.note(k);
		var other=b.p.getInventory();
		b.p.setItemInHand(OFF_HAND,other.getItem(BLUE.ordinal()).copy());
		other.setItem(BLUE.ordinal(),ItemStack.EMPTY);
		b.pull();
		h.assertTrue(b.converged() && b.chimes()==7 && b.p.getMainHandItem().is(PowersItems.RAINBOW_CRYSTAL)
				&& b.p.getOffhandItem().isEmpty(),"A single star or carried offhand colour was mishandled");
		h.assertTrue(lever.equals(level.getBlockState(LEVER)) && piston.equals(level.getBlockState(PISTON)),
				"Changed the public apparatus");
		for (var k:ALL) h.assertTrue(level.getBlockEntity(chest(k)) instanceof ChestBlockEntity box && box.isEmpty(),
				"Shared inventory received "+k);
		h.assertTrue(level.getEntitiesOfClass(ItemEntity.class,new AABB(PAD).inflate(13)).isEmpty(),"Dropped the reward");
		h.succeed();
	}

	@GameTest(maxTicks=160)
	public void guardsRecheckEverySocketAndEveryIngredientAtPayment(GameTestHelper h) {
		var level=hub(h);
		var a=visitor(h,level,"ColdPrism");
		var bag=a.p.getInventory();
		a.stand(PAD);
		h.assertFalse(a.use(chest(VIOLET),MAIN_HAND),"Accepted a remote contact");
		a.p.setItemInHand(OFF_HAND,new ItemStack(Items.AMETHYST_SHARD));
		a.note(RED);
		a.p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		var wall=chest(ORANGE).west();
		var before=level.getBlockState(wall);
		try {
			level.setBlockAndUpdate(wall,Blocks.STONE.defaultBlockState());
			a.note(ORANGE);
		} finally {
			level.setBlockAndUpdate(wall,before);
		}
		h.assertTrue(a.chimes()==0,"A contact passed through amethyst or stone");
		for (var k:ALL) a.note(k);
		h.assertTrue(a.chimes()==7,"Did not recover from an interrupted reading");
		a.stand(PAD);
		a.tap(LEVER,0);
		h.assertTrue(a.heard("Nether Star in your main hand"),"Unclear payment");
		bag.setSelectedSlot(7);
		h.assertTrue(a.use(LEVER,OFF_HAND),"An offhand click powered the lever");
		a.stand(PAD.east());
		a.tap(LEVER,7);
		a.stand(PAD);
		a.p.setOnGround(false);
		a.tap(LEVER,7);
		h.assertTrue(a.p.getMainHandItem().is(Items.NETHER_STAR),"Pulled from iron, in midair or with offhand");
		a.p.getEnderChestInventory().setItem(0,bag.getItem(4).copy());
		bag.setItem(4,ItemStack.EMPTY);
		a.pull();
		h.assertTrue(a.heard("Bring the Blue Crystal") && a.p.getEnderChestInventory().getItem(0).is(PowersItems.BLUE_CRYSTAL),
				"Reached into private storage");
		bag.setItem(4,a.p.getEnderChestInventory().getItem(0).copy());
		a.p.getEnderChestInventory().setItem(0,ItemStack.EMPTY);
		var claim="prism-"+UUID.randomUUID();
		h.assertTrue(PowerProtectionAdapters.register(claim,0,q->q.action()!=ProtectionAction.RITUAL
				|| q.level()!=level || !q.position().equals(chest(VIOLET))),"Claim registration failed");
		try {
			a.pull();
		} finally {
			PowerProtectionAdapters.unregister(claim);
		}
		bag.setItem(12,new ItemStack(Items.AMETHYST_SHARD));
		a.pull();
		bag.setItem(12,ItemStack.EMPTY);
		h.assertTrue(!a.converged() && a.p.getMainHandItem().is(Items.NETHER_STAR),"Charged despite a claim or amethyst");
		for (var k:ALL) h.assertTrue(bag.getItem(k.ordinal()).is(KingdomAnswers.stone(k)),"Failed payment took "+k);
		a.pull();
		h.assertTrue(a.converged() && a.p.getMainHandItem().is(PowersItems.RAINBOW_CRYSTAL),"Cannot retry a safe payment");
		h.succeed();
	}

	@GameTest(maxTicks=400)
	public void customStackSizesCannotLoseOrDuplicateTheOutput(GameTestHelper h) {
		var level=hub(h);
		for (var pos:List.of(PAD,PAD.west(1))) {
			int x=pos.getX()>>4,z=pos.getZ()>>4;
			if (level.setChunkForced(x,z,true)) h.runBeforeTestEnd(()->level.setChunkForced(x,z,false));
		}
		com.powers.gametest.GameTestClock.atNormalServerRate(h,1,45);
		h.startSequence().thenWaitUntil(()->h.assertTrue(level.isPositionEntityTicking(PAD)
				&& level.isPositionEntityTicking(PAD.west()),"Waiting for both halves of the press"))
				.thenExecute(()->testStackedPayment(h,level));
	}

	private static void testStackedPayment(GameTestHelper h,ServerLevel level) {
		var a=visitor(h,level,"FullPrism");
		var bag=a.p.getInventory();
		for (var k:ALL) {
			var stack=bag.getItem(k.ordinal());
			stack.set(DataComponents.MAX_STACK_SIZE,8);
			stack.setCount(2);
			a.note(k);
		}
		bag.setItem(7,new ItemStack(Items.NETHER_STAR,2));
		for (int i=8;i<36;i++) bag.setItem(i,new ItemStack(Items.DIRT,64));
		a.pull();
		h.assertTrue(a.heard("Clear one inventory slot") && !a.converged() && bag.getItem(7).getCount()==2,
				"No room, but the bench charged for a crystal");
		for (var k:ALL) h.assertTrue(bag.getItem(k.ordinal()).getCount()==2,"Partial payment "+k);
		bag.setItem(35,ItemStack.EMPTY);
		a.pull();
		h.assertTrue(a.converged() && bag.getItem(35).is(PowersItems.RAINBOW_CRYSTAL)
				&& bag.getItem(7).getCount()==1,"Failed to reuse the only free slot");
		for (var k:ALL) {
			var stone=bag.getItem(k.ordinal());
			h.assertTrue(stone.is(KingdomAnswers.stone(k)) && stone.getCount()==1 && stone.getMaxStackSize()==8,
					"Damaged an unspent custom crystal");
		}
		// The block events are native server events, including retraction.
		h.runAfterDelay(6,()->checkJaws(h,level,true));
		h.runAfterDelay(32,()->{
			checkJaws(h,level,false);
			var neighbour=visitor(h,level,"Neighbour");
			neighbour.stand(PAD.offset(1,0,1));
			PrismPress.closeIfClear(a.p);
			checkJaws(h,level,false);
			h.succeed();
		});
	}

	private static void checkJaws(GameTestHelper h,ServerLevel level,boolean pressed) {
		for (int z:new int[]{-1,1}) {
			var cap=level.getBlockState(PAD.offset(0,2,z*2));
			h.assertTrue(cap.getValue(net.minecraft.world.level.block.ButtonBlock.POWERED)==pressed,"Unsafe pulse "+cap);
			for (int x:new int[]{-1,1}) for (int y=1;y<=2;y++) {
				var head=level.getBlockState(PAD.offset(x,y,z));
				h.assertTrue(pressed?head.is(Blocks.PISTON_HEAD):head.isAir(),"Jaw at "+x+","+y+","+z+" was "+head);
			}
		}
		h.assertTrue(level.getBlockState(PAD.above()).isAir() && level.getBlockState(PAD.above(2)).isAir(),
				"Press entered the player's space");
	}

	private static ServerLevel hub(GameTestHelper h) {
		var level=h.getLevel().getServer().getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		h.assertTrue(level!=null,"Missing Middleworld");
		for (var p:List.of(PAD.west(),PAD,ARRIVAL)) level.getChunk(p.getX()>>4,p.getZ()>>4);
		h.assertTrue(level.getBlockState(PAD).is(Blocks.GOLD_BLOCK) && level.getBlockState(LEVER).is(Blocks.LEVER),
				"Missing fusion platform");
		return level;
	}

	private record Visitor(GameTestHelper h,ServerPlayer p,EmbeddedChannel wire) {
		void stand(BlockPos floor) {
			p.setPos(Vec3.atBottomCenterOf(floor.above()));
			p.setOnGround(true);
		}
		void note(ColourKingdom k) {
			stand(socket(k).west(2));
			tap(chest(k),k.ordinal());
		}
		void pull() {
			stand(PAD);
			tap(LEVER,7);
		}
		void tap(BlockPos pos,int slot) {
			p.getInventory().setSelectedSlot(slot);
			h.assertTrue(use(pos,MAIN_HAND),"Fell through at "+pos);
		}
		boolean use(BlockPos pos,InteractionHand hand) {
			var hit=new BlockHitResult(Vec3.atCenterOf(pos),pos.equals(LEVER)?Direction.UP:Direction.WEST,pos,false);
			return UseBlockCallback.EVENT.invoker().interact(p,p.level(),hand,hit)==InteractionResult.SUCCESS;
		}
		<T> List<T> sent(Class<T> type) {
			wire.runPendingTasks();
			wire.flushOutbound();
			return wire.outboundMessages().stream().filter(type::isInstance).map(type::cast).toList();
		}
		boolean heard(String phrase) {
			return sent(ClientboundSystemChatPacket.class).stream().anyMatch(q->q.content().getString().contains(phrase));
		}
		long chimes() {
			return sent(ClientboundSoundPacket.class).stream().filter(q->q.getSound().value()==SoundEvents.AMETHYST_BLOCK_CHIME).count();
		}
		boolean converged() {
			var trails=sent(ClientboundLevelParticlesPacket.class).stream().map(ClientboundLevelParticlesPacket::particle)
					.filter(TrailParticleOption.class::isInstance).map(TrailParticleOption.class::cast).toList();
			var target=Vec3.atCenterOf(ARRIVAL).add(0,1.25,0);
			return ALL.stream().allMatch(k->trails.stream().anyMatch(t->t.color()==k.colour() && t.target().distanceToSqr(target)<.001));
		}
	}

	private static Visitor visitor(GameTestHelper h,ServerLevel level,String name) {
		var server=level.getServer();
		var profile=new GameProfile(UUID.randomUUID(),name);
		var cookie=CommonListenerCookie.createInitial(profile,false);
		var p=new ServerPlayer(server,server.overworld(),profile,cookie.clientInformation());
		var connection=new Connection(PacketFlow.SERVERBOUND);
		var wire=new EmbeddedChannel(connection);
		server.getPlayerList().placeNewPlayer(connection,p,cookie);
		h.runBeforeTestEnd(()->{
			if (server.getPlayerList().getPlayer(p.getUUID())==p) server.getPlayerList().remove(p);
			wire.finishAndReleaseAll();
		});
		p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		p.setGameMode(GameType.SURVIVAL);
		p.teleportTo(level,PAD.getX()+.5,PAD.getY()+1,PAD.getZ()+.5,Set.of(),0,25,false);
		p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		for (var k:ALL) p.getInventory().setItem(k.ordinal(),new ItemStack(KingdomAnswers.stone(k)));
		p.getInventory().setItem(7,new ItemStack(Items.NETHER_STAR));
		return new Visitor(h,p,wire);
	}
}
