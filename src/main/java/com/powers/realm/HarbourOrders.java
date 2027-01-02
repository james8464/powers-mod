package com.powers.realm;

import com.powers.fx.PowerFx;
import com.powers.player.PlayerPowers;
import com.powers.power.state.GlobalTimeStopManager;
import com.powers.protection.PowerProtection;
import com.powers.realm.worldgen.RealmAtlas;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.regex.Pattern;

/** Coppercross keeps a separate tally for each courier. The harbour can be worked in any order. */
public final class HarbourOrders {
	private static final String PICKUP = "coppercross_baker";
	public static final BlockPos BAKER = at(-132,7,-295);
	static final BlockPos TRADER = at(-356,28,-310), QUAY_CHEST = at(-115,6,-332);
	static final String NOTE = "coppercross_tulip_note", STEMS = "coppercross_tulip_stems";

	private HarbourOrders() {}

	private static BlockPos at(int x,int height,int z) {
		return new BlockPos(ColourKingdom.ORANGE.x()+x,64+height,ColourKingdom.ORANGE.z()+z);
	}

	public enum Job {
		GUARD("guard",-17,7,-282,Blocks.BARREL,Items.COOKIE,4,"cookies","guard barrel","One for each watchman.","cookies?"),
		HONEY("honey",33,16,-297,Blocks.BARREL,Items.HONEY_BOTTLE,5,"honey bottles",
				"barrel under the Bee Yard candle","Five jars for the winter. Take your bottles back.","honey|bottles?"),
		TIMBER("timber",-61,12,-308,Blocks.STONECUTTER,Items.SPRUCE_LOG,4,"logs or planks",
				"tower stonecutter","That will shore up the signal stair.","logs?|planks?|timber"),
		COD("cod",-95,12,-328,Blocks.SMOKER,Items.COD,3,"raw cod","market smoker","Salt the tails for the crossing.","cod|fish"),
		SAIL("sail",-158,7,-334,Blocks.BARREL,Items.WOOL.white(),4,"white wool",
				"barrel under the cutter’s lantern","Enough to patch the jib before the tide turns.","wool"),
		FLOWERS("flowers",-201,7,-341,Blocks.DECORATED_POT,Items.ORANGE_TULIP,10,"orange tulips",
				"gazebo pot","Now the fleet can spot home from the water.","flowers?|tulips?");

		private static final Job[] ALL = values();
		public final BlockPos pos;
		public final Block block;
		public final Item item;
		public final int count;
		private final String key, instruction, receipt;
		private final Pattern cargo;

		Job(String id,int x,int y,int z,Block block,Item item,int count,String goods,String place,String receipt,String names) {
			pos=at(x,y,z);
			this.block=block;
			this.item=item;
			this.count=count;
			this.receipt=receipt;
			cargo=Pattern.compile("\\b(?:"+names+")\\b",Pattern.CASE_INSENSITIVE);
			key="coppercross_"+id;
			instruction="Hold "+count+" "+goods+" in one main-hand stack. Crouch and use the "+place+" at "+pos.toShortString()+".";
		}

		public String key() { return key; }

		private boolean accepts(ItemStack held) {
			return this==TIMBER ? held.is(ItemTags.LOGS) || held.is(ItemTags.PLANKS) : held.is(item);
		}
	}

	public static String next(List<String> log) {
		for (var job : Job.ALL) if (!log.contains(job.key)) return directions(job,log);
		return "All six deliveries are in. The Harbourmaster’s Glass is yours.";
	}

	/** A named delivery takes precedence. Only a matching stack can establish a shortfall. */
	public static String forCargo(List<String> log,ItemStack held,String question) {
		for (var job : Job.ALL) {
			if (!job.cargo.matcher(question).find()) continue;
			if (log.contains(job.key)) return "You already made that delivery. "+next(log);
			return job.accepts(held) ? forCargo(log,held) : directions(job,log);
		}
		return forCargo(log,held);
	}

	public static String forCargo(List<String> log,ItemStack held) {
		if (held.isEmpty()) return "";
		for (var job : Job.ALL) {
			if (!job.accepts(held) || log.contains(job.key)) continue;
			int shortfall=job.count-held.getCount();
			return shortfall>0 ? "You need "+shortfall+" more. "+directions(job,log) : job.instruction;
		}
		return "";
	}

	private static String directions(Job job,List<String> log) {
		if (job==Job.GUARD) return (log.contains(PICKUP) ? "Crafted cookies work too. "
				: "Use a brush on the baker’s bell at "+BAKER.toShortString()+" for four cookies. ")+job.instruction;
		if (job==Job.FLOWERS) return job.instruction+" Pick them on the island or bring them from home."
				+(log.contains(STEMS) ? "" : " "+tulipTrail(log));
		return job.instruction;
	}

	public static String tulipTrail(List<String> log) {
		if (log.contains(Job.FLOWERS.key)) return "Your tulips are at the gazebo. "+next(log);
		if (log.contains(STEMS)) return Job.FLOWERS.instruction;
		if (log.contains(NOTE)) return "Brush the chest beside two barrels on the quay behind the fish market at "
				+QUAY_CHEST.toShortString()+".";
		return "For three tulips, brush the crafting table by the potted tulip upstairs in the Warden’s hall at "
				+TRADER.toShortString()+".";
	}

	// The chest is a landmark. Neither open its inventory nor change it for other visitors.
	private static void tulips(ServerPlayer player,BlockPos pos) {
		if (!OrangeInquiry.allowed(player,pos) || !PowerProtection.mayRitual(player,player.level(),player.blockPosition())) return;
		var data=PlayerPowers.get(player);
		var log=data.realmMemories();
		String line="";
		if (!log.contains(Job.FLOWERS.key)) {
			if (TRADER.equals(pos) && data.discoverRealmMemory(NOTE)) {
				line="A folded note · I meant to ask you downstairs. Too many faces at that table. "
						+"I saved three orange tulips for the fleet. ";
			} else if (QUAY_CHEST.equals(pos) && log.contains(NOTE) && !log.contains(STEMS)) {
				var stems=new ItemStack(Job.FLOWERS.item,3);
				if (!roomFor(player,0,stems,false) || !data.discoverRealmMemory(STEMS)) return;
				player.getInventory().placeItemBackInInventory(stems,Prediction.SERVER_ONLY);
				player.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.CHEST_OPEN),
						SoundSource.BLOCKS,pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5,.5F,1.12F,player.getRandom().nextLong()));
				line="Three orange tulips wrapped in the trader’s tally. Add seven of your own. ";
			}
		}
		tell(player,line+tulipTrail(data.realmMemories()));
	}

	// A client predicting placement of the wool or the planks would obscure the drop-off.
	// Claim the same gestures on both sides, and award goods only on the server.
	public static void initialize() {
		FerrymanLamp.initialize();
		BorrowedSeconds.initialize();
		RallyBell.initialize();
		WatchSignal.initialize();
		ScarletRestart.initialize();
		QuietCrossing.initialize();
		TowerPursuit.initialize();
		LastStand.initialize();
		FirstHour.initialize();
		BrokenMinute.initialize();
		UnionSeal.initialize();
		HearthLine.initialize();
		GlenFlock.initialize();
		CrossingFixtures.initialize();
		UseBlockCallback.EVENT.register((player,level,hand,hit) -> {
			var pos=hit.getBlockPos();
			if (PineLesson.use(player,hand,pos) || LightBenchRite.use(player,hand,pos) || PrismFusion.use(player,hand,pos)) return InteractionResult.SUCCESS;
			if (hand!=InteractionHand.MAIN_HAND) return BeaconRescue.switchAt(player,pos) || LastCrossing.switchAt(player,pos) ? InteractionResult.SUCCESS : InteractionResult.PASS;
			if (FirstHour.touch(player,pos) || LastStand.touch(player,pos) || TempleFusion.touch(player,pos) || LastMantle.touch(player,pos) || HeartStaff.touch(player,pos) || HeartArmour.touch(player,pos) || WardMask.touch(player,pos) || TowerPursuit.touch(player,pos) || ClockRescue.touch(player,pos) || ScarletAlarm.touch(player,pos) || FetterRescue.touch(player,pos) || QuietCrossing.touch(player,pos) || ScarletScreen.touch(player,pos) || ScarletRestart.touch(player,pos) || WatchSignal.touch(player,pos) || UnionWatch.touch(player,pos) || LastRetreat.touch(player,pos) || MeridianTrial.touch(player,pos) || HiddenSupper.touch(player,pos) || HearthLine.touch(player,pos) || BorrowedSeconds.wind(player,pos) || CinderSignal.use(player,pos) || IndexOfNight.use(player,pos) || Blackcap.use(player,pos) || RefugeBell.use(player,pos) || ReturnShot.use(player,pos) || GlassProof.use(player,pos) || ScarPassage.use(player,pos) || VaultIndex.use(player,pos) || WitnessLesson.use(player,pos)
					|| OrangeInquiry.use(player,pos) || GlassLesson.use(player,pos) || SunspireDecoy.use(player,pos)
					|| WhiteRescue.use(player,pos) || com.powers.power.crystals.WhitePassage.use(player,pos) || CinderCountermand.use(player,hand,pos)
					|| GreatRegister.gate(player,pos) || GreatRegister.use(player,hand,pos) || ExileRecord.use(player,hand,pos)
					|| SwordWatch.use(player,pos) || CouncilFavours.use(player,hand,pos) || PigTrail.use(player,pos)
					|| BeaconRescue.use(player,pos) || BeaconSalmon.use(player,pos)
					|| FerrymanGuard.use(player,pos) || FerrymanLamp.use(player,pos)
					|| BrokenMinute.touch(player,pos) || MeadowGuide.use(player,pos) || SummitTable.use(player,pos) || SnowReturn.use(player,hand,pos)
					|| CanopyPassage.use(player,hand,pos) || TideKeeper.use(player,pos) || RosePassage.use(player,pos) || IrisfallPromise.use(player,pos)
					|| LastCrossing.use(player,pos) || SignalRecovery.use(player,pos) || RelayWinding.use(player,pos) || CopperWardVisit.use(player,pos) || FerryMending.use(player,pos)
					|| CopperHunt.use(player,pos) || LensLesson.use(player,pos) || Lockup.use(player,pos) || SecondPulse.use(player,pos) || CrystalLedger.use(player,pos) || EmberRescue.use(player,pos) || ChamberGifts.use(player,pos) || KeepersEscape.use(player,pos)
					|| LarkspurSiege.use(player,pos) || LarkspurGuardhouse.use(player,pos)
					|| com.powers.realm.worldgen.LarkspurBridge.use(player,pos)) return InteractionResult.SUCCESS;
			boolean handled=player instanceof ServerPlayer server ? use(server,pos) : matches(player,pos);
			return handled ? InteractionResult.SUCCESS : InteractionResult.PASS;
		});
	}

	private static boolean matches(Player player,BlockPos pos) {
		if (pos.getZ()>-4480 || pos.getZ()<-4570) return false;
		boolean storm=DryStorm.site(pos);
		if (!storm && !TRADER.equals(pos) && (pos.getX()<950 || pos.getX()>1200)) return false;
		var held=player.getMainHandItem();
		boolean brush=held.is(Items.BRUSH);
		if (!brush && (!player.isShiftKeyDown() || held.isEmpty())) return false;
		if (!player.isAlive() || player.isSpectator() || RealmAtlas.of(player.level())!=RealmAtlas.BETWEEN
				|| !player.isWithinBlockInteractionRange(pos,0)) return false;
		if (storm) return brush && DryStorm.intact(player.level(),pos);
		if (TRADER.equals(pos) || QUAY_CHEST.equals(pos)) return brush && player.level().hasChunk(pos.getX()>>4,pos.getZ()>>4)
				&& player.level().getBlockState(pos).is(TRADER.equals(pos) ? Blocks.CRAFTING_TABLE : Blocks.CHEST);
		if (brush && BAKER.equals(pos)) return player.level().getBlockState(pos).is(Blocks.BELL);
		for (var job : Job.ALL)
			if (job.pos.equals(pos)) return (brush || job.accepts(held)) && player.level().getBlockState(pos).is(job.block);
		return false;
	}

	public static boolean use(ServerPlayer player,BlockPos pos) {
		if (!matches(player,pos)) return false;
		if (GlobalTimeStopManager.rejectIfStopped(player)) return true;
		if (DryStorm.site(pos)) {
			DryStorm.brush(player,pos);
			return true;
		}
		if (TRADER.equals(pos) || QUAY_CHEST.equals(pos)) {
			tulips(player,pos);
			return true;
		}
		var held=player.getMainHandItem();
		boolean brush=held.is(Items.BRUSH);
		var data=PlayerPowers.get(player);
		var log=data.realmMemories();
		if (BAKER.equals(pos)) {
			if (!log.contains(Job.GUARD.key) && !log.contains(PICKUP)) {
				var parcel=new ItemStack(Items.COOKIE,Job.GUARD.count);
				if (!roomFor(player,0,parcel,false) || !data.discoverRealmMemory(PICKUP)) return true;
				player.getInventory().placeItemBackInInventory(parcel,Prediction.SERVER_ONLY);
				PowerFx.sound(player.level(),Vec3.atCenterOf(pos),SoundEvents.BELL_BLOCK,.55F,1.25F);
			}
			tell(player,next(data.realmMemories()));
			return true;
		}
		for (var job : Job.ALL) {
			if (!job.pos.equals(pos)) continue;
			if (log.contains(job.key)) tell(player,next(log)+(brush && job==Job.FLOWERS?"\n"+OrangeInquiry.guide(log):""));
			else if (brush || held.getCount()<job.count) tell(player,directions(job,log));
			else {
				int done=1;
				for (var entry : Job.ALL) if (log.contains(entry.key)) done++;
				boolean last=done==Job.ALL.length;
				var bottles=job==Job.HONEY ? new ItemStack(Items.GLASS_BOTTLE,job.count) : ItemStack.EMPTY;
				if (!roomFor(player,job.count,bottles,last) || !data.discoverRealmMemory(job.key)) return true;
				held.shrink(job.count);
				if (last) {
					var glass=new ItemStack(Items.SPYGLASS);
					glass.set(DataComponents.CUSTOM_NAME,Component.literal("Harbourmaster’s Glass"));
					player.getInventory().placeItemBackInInventory(glass,Prediction.SERVER_ONLY);
				}
				if (!bottles.isEmpty()) player.getInventory().placeItemBackInInventory(bottles,Prediction.SERVER_ONLY);
				PowerFx.sound(player.level(),Vec3.atCenterOf(pos),SoundEvents.EXPERIENCE_ORB_PICKUP,.45F,.75F+.14F*done);
				tell(player,"Coppercross "+done+"/6 · "+job.receipt+"\n"+next(data.realmMemories())
						+(job==Job.FLOWERS?"\n"+OrangeInquiry.guide(log):""));
			}
			return true;
		}
		return false;
	}

	// Check the inventory after payment. Cookies or bottles can merge, the spyglass needs its own slot.
	private static boolean roomFor(ServerPlayer player,int payment,ItemStack goods,boolean glass) {
		if (goods.isEmpty() && !glass) return true;
		int free=0, remaining=goods.getCount();
		var held=player.getMainHandItem();
		for (var stack : player.getInventory().getNonEquipmentItems()) {
			if (stack.isEmpty() || stack==held && stack.getCount()==payment) free++;
			else if (remaining>0 && ItemStack.isSameItemSameComponents(stack,goods))
				remaining-=Math.max(0,stack.getMaxStackSize()-stack.getCount());
		}
		int missing=(glass ? 1 : 0)+(remaining>0 ? Math.ceilDiv(remaining,goods.getMaxStackSize()) : 0)-free;
		if (missing<=0) return true;
		tell(player,"Free "+missing+" inventory "+(missing==1 ? "slot" : "slots")+" and try again. Nothing was taken.");
		return false;
	}

	private static void tell(ServerPlayer player,String line) {
		player.sendSystemMessage(Component.literal(line).withColor(ColourKingdom.ORANGE.colour()));
	}
}
