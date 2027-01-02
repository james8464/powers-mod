package com.powers.realm;

import com.powers.PowersItems;
import com.powers.PowersMod;
import com.powers.realm.worldgen.FerryStand;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.time.TemporalClocks;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Map;
import java.util.WeakHashMap;

import static com.powers.realm.worldgen.PrismBench.ARRIVAL;
import static com.powers.realm.worldgen.PrismBench.LEVER;
import static com.powers.realm.worldgen.PrismBench.PAD;
import static com.powers.realm.worldgen.PrismBench.PISTON;
import static com.powers.realm.worldgen.PrismBench.chest;
import static com.powers.realm.worldgen.PrismBench.socket;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.ATTACH_FACE;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.CHEST_TYPE;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.EXTENDED;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED;

/** The chests remember notes, never items. Only the last click touches the visitor's own pack. */
public final class PrismFusion {
	private static final Map<ServerPlayer,Visit> VISITS=new WeakHashMap<>();
	private static final String READY="Stand on the central gold block. Use the lever with a Nether Star to fuse all seven crystals.";
	private static final long WINDOW=2400;

	private PrismFusion() {}

	record Visit(RealmTether tether,int notes,long until) {
		boolean current(RealmTether actor,long now) { return now<until && tether.equals(actor); }
		boolean heard(ColourKingdom k) { return (notes & (1<<k.ordinal()))!=0; }
		Visit add(ColourKingdom k,long now) {
			return heard(k)?this:new Visit(tether,notes | (1<<k.ordinal()),now+WINDOW);
		}
		ColourKingdom missing() {
			for (var k:ColourKingdom.ALL) if (!heard(k)) return k;
			return null;
		}
	}

	public static String guide(ServerPlayer player) {
		var visit=player==null ? null : VISITS.get(player);
		if (visit==null || !visit.current(RealmTether.capture(player),player.level().getGameTime()))
			return "Find the gold pad at 0, 64, -3037 in the Hub. Touch each chest with its own colour. Keep all seven crystals and a Nether Star.";
		var k=visit.missing();
		if (k==null) return READY;
		return Integer.bitCount(visit.notes)+"/7. You still need "+k.colourName()+". Touch the chest at "+chest(k).toShortString()
				+" with that crystal. The bench forgets you after two minutes without a new colour.";
	}

	static ColourKingdom colour(BlockPos pos) {
		int dz=pos.getZ()-PAD.getZ()+3;
		return pos.getX()==PAD.getX()+3 && pos.getY()==PAD.getY()+2 && dz>=0 && dz<=12 && dz%2==0
				?ColourKingdom.ALL.get(dz/2):null;
	}

	/** Claim the same targets on both sides before chest, lever, offhand or crystal handling. */
	static boolean use(Player player,InteractionHand hand,BlockPos pos) {
		int x=pos.getX()-PAD.getX(),z=pos.getZ()-PAD.getZ(),y=pos.getY()-PAD.getY();
		if (x< -2 || x>3 || z< -4 || z>10 || y<0 || y>5) return false;
		var level=player.level();
		if (RealmAtlas.of(level)!=RealmAtlas.BETWEEN || !level.hasChunk(pos.getX()>>4,pos.getZ()>>4)
				|| !player.isWithinBlockInteractionRange(pos,0)) return false;
		if (PAD.equals(pos) && hand==InteractionHand.MAIN_HAND && RosePassage.use(player,pos)) return true;
		if (PAD.equals(pos) && player.getMainHandItem().isEmpty() && player.getOffhandItem().is(Items.NETHER_STAR)) {
			if (player instanceof ServerPlayer p) hint(p,"For Last Mountain, carry all seven colours with your Nether Star offhand. Check the central gold block.");
			return true;
		}
		boolean pull=pos.equals(LEVER);
		var k=colour(pos);
		boolean latch=k!=null && level.getBlockState(pos).is(Blocks.CHEST);
		if (x==0 && y==2 && Math.abs(z)==2 && level.getBlockState(pos).is(Blocks.POLISHED_BLACKSTONE_BUTTON)) {
			if (player instanceof ServerPlayer p) hint(p,"The press answers the lever on the inside of the gold pad.");
			return true;
		}
		boolean lever=pull && level.getBlockState(pos).is(Blocks.LEVER);
		// Aiming low can hit the rod, the colour itself or the rim of the lever.
		boolean miss=x==3 || y<=1 && (Math.abs(z)<=2 || x>=0 && z>=6 && z<=8);
		if (!latch && !lever && !(miss && (PowersItems.isCrystal(player.getMainHandItem())
				|| PowersItems.isCrystal(player.getOffhandItem())))) return false;
		if (!(player instanceof ServerPlayer p) || !p.isAlive() || p.isRemoved() || p.hasDisconnected()
				|| p.isSpectator() || p.isSleeping() || p.isPassenger() || p.containerMenu!=p.inventoryMenu
				|| !p.containerMenu.getCarried().isEmpty() || !TemporalClocks.worldAdvances(level.getServer())
				|| level.getServer().getPlayerList().getPlayer(p.getUUID())!=p) return true;
		if (hand!=InteractionHand.MAIN_HAND) return hint(p,"Use your main hand at the fusion bench.");
		if (PAD.equals(pos) && p.getMainHandItem().is(PowersItems.RAINBOW_CRYSTAL))
			return hint(p,"Last Mountain · Move the Rainbow Crystal offhand. Touch the middle gold block with an empty hand.");
		if (!latch && !lever) return hint(p,"Aim at the chest above the matching colour.");
		if (!RealmTether.visible(p,pos) || !OrangeInquiry.allowed(p,pos)
				|| !OrangeInquiry.siteAllowed(p,p.blockPosition())) return true;
		var tether=RealmTether.capture(p);
		if (!tether.matches(p)) return true;
		long now=level.getGameTime();
		var visit=VISITS.get(p);
		if (visit==null || !visit.current(tether,now)) {
			VISITS.remove(p);
			visit=new Visit(tether,0,now);
		}
		if (lever) return finish(p,visit);
		if (!p.getMainHandItem().is(KingdomAnswers.stone(k)))
			return hint(p,"Touch this chest with the "+k.colourName()+" Crystal in your main hand. Any order.");
		if (!intact(p,k)) return hint(p,"The "+k.colourName()+" socket is blocked.");
		var next=visit.add(k,now);
		if (next!=visit) {
			VISITS.put(p,next);
			var lip=Vec3.atCenterOf(pos).add(-.54,0,0);
			LightBenchRite.trail(p,p.getEyePosition().add(0,-.32,0),lip,k.colour(),8);
			BeaconRescue.sound(p,lip,SoundEvents.AMETHYST_BLOCK_CHIME,.65F+.1F*Integer.bitCount(next.notes));
		}
		var missing=next.missing();
		return hint(p,missing==null?"7/7 · "+READY:k.colourName()+" · "+Integer.bitCount(next.notes)
				+"/7. Keep your crystals. "+missing.colourName()+" is still silent.");
	}

	private static boolean intact(ServerPlayer p,ColourKingdom k) {
		var level=p.level();
		var pos=chest(k);
		if (!LoadedChunks.contains(level,pos)) return false;
		var state=level.getBlockState(pos);
		return state.is(Blocks.CHEST) && state.getValue(CHEST_TYPE)==ChestType.SINGLE
				&& state.getValue(HORIZONTAL_FACING)==Direction.WEST && level.getBlockState(pos.above()).isAir()
				&& level.getBlockState(pos.below()).is(Blocks.BIRCH_FENCE) && level.getBlockState(socket(k)).is(FerryStand.wool(k))
				&& OrangeInquiry.siteAllowed(p,pos) && OrangeInquiry.siteAllowed(p,socket(k));
	}

	private static boolean ready(ServerPlayer p) {
		var level=p.level();
		if (!LoadedChunks.contains(level,PAD.west(2)) || !LoadedChunks.contains(level,PAD)
				|| !LoadedChunks.contains(level,ARRIVAL) || !OrangeInquiry.siteAllowed(p,PAD)
				|| !OrangeInquiry.siteAllowed(p,ARRIVAL) || !OrangeInquiry.siteAllowed(p,PISTON)
				|| !level.getBlockState(ARRIVAL).is(Blocks.CHISELED_QUARTZ_BLOCK)) return false;
		var lever=level.getBlockState(LEVER);
		var piston=level.getBlockState(PISTON);
		if (!lever.is(Blocks.LEVER) || lever.getValue(POWERED) || lever.getValue(ATTACH_FACE)!=AttachFace.WALL
				|| lever.getValue(HORIZONTAL_FACING)!=Direction.NORTH || !piston.is(Blocks.PISTON)
				|| piston.getValue(FACING)!=Direction.UP || piston.getValue(EXTENDED)) return false;
		if (!PrismPress.intact(p)) return false;
		for (int x=-1;x<=1;x++) for (int z=-1;z<=1;z++)
			if (!level.getBlockState(PAD.offset(x,0,z)).is(Blocks.GOLD_BLOCK)) return false;
		for (var k:ColourKingdom.ALL) if (!intact(p,k)) return false;
		return true;
	}

	private static boolean finish(ServerPlayer p,Visit visit) {
		var missing=visit.missing();
		if (missing!=null) return hint(p,"Match a crystal to each chest, in any order. "+missing.colourName()+" is still silent.");
		if (!p.getMainHandItem().is(Items.NETHER_STAR)) return hint(p,"Hold a Nether Star in your main hand and pull the lever from the gold.");
		if (!p.onGround() || p.getAbilities().flying || !p.blockPosition().equals(PAD.above())
				|| Math.abs(p.getY()-PAD.getY()-1)>.02) return hint(p,READY);
		if (!ready(p)) return hint(p,"Check the sockets, the receiving stone and the wards.");
		var error=exchange(p,false);
		if (error!=null) return hint(p,error);
		VISITS.remove(p);
		p.inventoryMenu.broadcastChanges();
		PrismPress.closeIfClear(p);
		var focus=Vec3.atCenterOf(ARRIVAL).add(0,1.25,0);
		for (var k:ColourKingdom.ALL)
			LightBenchRite.trail(p,Vec3.atCenterOf(chest(k)).add(-.54,0,0),focus,k.colour(),12);
		BeaconRescue.sound(p,focus,SoundEvents.BEACON_POWER_SELECT,1.28F);
		return hint(p,"Seven colours, one Rainbow Crystal. Hold it offhand. Touch the central gold empty-handed for Last Mountain.");
	}

	static boolean carriesSeven(Player player) {
		for (var k:ColourKingdom.ALL) if (find(player.getInventory(),KingdomAnswers.stone(k))<0) return false;
		return true;
	}

	private static int find(Inventory pack,Item stone) {
		for (int i=0;i<pack.getNonEquipmentItems().size();i++) if (pack.getItem(i).is(stone)) return i;
		return pack.getItem(Inventory.SLOT_OFFHAND).is(stone)?Inventory.SLOT_OFFHAND:-1;
	}

	// Match the server's recipe on copies. Plan the entire exchange before changing any slot.
	// A full bag still works: spend a single star in place, or reuse a vacated crystal slot.
	static String exchange(ServerPlayer p,boolean inHand) {
		var pack=p.getInventory();
		int[] slots=new int[8];
		int star=pack.getSelectedSlot();
		if (!pack.getItem(star).is(Items.NETHER_STAR)) return READY;
		slots[7]=star;
		int destination=pack.getItem(star).getCount()==1?star:-1;
		for (var k:ColourKingdom.ALL) {
			int slot=find(pack,KingdomAnswers.stone(k));
			if (slot<0) return "Bring the "+k.colourName()+" Crystal back to the bench. Nothing was spent.";
			slots[k.ordinal()]=slot;
			if ((destination<0 || destination==Inventory.SLOT_OFFHAND) && pack.getItem(slot).getCount()==1) destination=slot;
		}
		if (destination<0) destination=pack.getFreeSlot();
		if (destination<0) return "Clear one inventory slot. Nothing was spent.";
		var copies=new ArrayList<ItemStack>(9);
		for (int slot:slots) copies.add(pack.getItem(slot).copyWithCount(1));
		copies.add(ItemStack.EMPTY);
		var input=CraftingInput.of(3,3,copies);
		var holder=p.level().getServer().getRecipeManager().byKey(
				ResourceKey.create(Registries.RECIPE,PowersMod.id("rainbow_crystal"))).orElse(null);
		String unavailable="This world’s Rainbow Crystal recipe doesn’t fit the bench. Nothing was spent.";
		if (holder==null || !(holder.value() instanceof ShapelessRecipe recipe) || !recipe.matches(input,p.level())
				|| recipe.getRemainingItems(input).stream().anyMatch(s->!s.isEmpty())) return unavailable;
		var result=recipe.assemble(input);
		if (!result.is(PowersItems.RAINBOW_CRYSTAL) || result.getCount()!=1) return unavailable;
		for (int slot:slots) {
			var stack=pack.getItem(slot);
			pack.setItem(slot,stack.getCount()==1?ItemStack.EMPTY:stack.copyWithCount(stack.getCount()-1));
		}
		if (inHand && destination!=star) {
			pack.setItem(destination,pack.getItem(star));
			destination=star;
		}
		pack.setItem(destination,result);
		pack.setChanged();
		return null;
	}

	private static boolean hint(ServerPlayer p,String text) {
		p.sendSystemMessage(Component.literal(text).withColor(0xFFE7AB),true);
		return true;
	}
}
