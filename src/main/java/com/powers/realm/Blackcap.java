package com.powers.realm;

import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.realm.worldgen.FallenCourt;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.testing.TestingOverrides;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import static com.powers.power.abilities.EnergyDrainRules.EARTHED;
import static com.powers.realm.worldgen.RiverArch.ALTAR;
import static com.powers.realm.worldgen.RiverArch.EAST_KEY;
import static com.powers.realm.worldgen.RiverArch.WEST_KEY;
import static com.powers.realm.worldgen.RiverWorks.COVER;
import static com.powers.realm.worldgen.RiverWorks.LANDING;
import static com.powers.realm.worldgen.RiverYard.BUTTON;

/** The operators are gone. The observer on the hill recorded how they shut the gate. */
public final class Blackcap {
	static final String SEEN="blackcap_lookout", SIGNAL="blackcap_signal";
	static final BlockPos LAMP=BUTTON.offset(8,4,0);
	static final String OUT="Crouch and touch the ruined Hub lodestone at -5584, 92, -2978 with a spyglass in your off hand and an empty main hand. Bring a lightning rod.";
	static final String TRAIL="Follow the river path north across the bridge. Take the west spur. Touch the mossy stone brick under the oak at -6530, 98, -3032 with an empty hand.";
	private static final String WIRE="Back at the road turn north. Press the black button on the east side of the yard at -6491, 88, -3078.";
	private static final String SWITCH="Up the red stairs, switch on both levers. Stand on the iron tile at -6504, 105, -3153. Touch the white carving with your main hand empty and a lightning rod in your off hand. Stay crouched for four seconds.";
	private static final String GROUND="Earth the line · Crouch on solid ground with a lightning rod in your off hand to break an incoming Energy Drain in four ticks instead of eight. Crouch and touch the carving with both hands empty for the Library.";
	private static final Map<ServerPlayer,Blackcap> ACTIVE=new IdentityHashMap<>();
	private final RealmTether tether;
	private final boolean button;
	private final GlassFigures[] curtain;
	private int age;

	private Blackcap(ServerPlayer p,boolean button) {
		this.button=button;
		tether=RealmTether.capture(p);
		curtain=button?null:new GlassFigures[WIDTH.length];
	}

	public static String guide(List<String> log,boolean here,boolean exit) {
		if (here && exit) return "Head south. Touch the lodestone at -6496, 94, -2930 empty-handed. It leads to the ruined Hub.";
		if (!here) return log.contains(EARTHED)?GROUND+" "+OUT:OUT;
		if (log.contains(EARTHED)) return GROUND;
		return log.contains(SIGNAL)?SWITCH:log.contains(SEEN)?WIRE:TRAIL;
	}

	static boolean intact(ServerPlayer p,BlockPos from,RosePassage.Path route) {
		if (route==RosePassage.Path.ARCHIVE) return from.equals(ALTAR) && p.isShiftKeyDown() && p.getOffhandItem().isEmpty()
				&& (PlayerPowers.get(p).realmMemories().contains(EARTHED) || TestingOverrides.unrestricted(p.getUUID()))
				&& p.level().getBlockState(from).is(Blocks.CHISELED_QUARTZ_BLOCK) && connected(p);
		if (!p.level().getBlockState(from).is(Blocks.LODESTONE)) return false;
		if (route==RosePassage.Path.RIM) return from.equals(LANDING);
		return route==RosePassage.Path.BEND && from.equals(FallenCourt.RETURN) && p.isShiftKeyDown() && p.getOffhandItem().is(Items.SPYGLASS);
	}

	static boolean use(Player who,BlockPos pos) {
		boolean yard=BUTTON.equals(pos), home=LANDING.equals(pos), altar=ALTAR.equals(pos);
		if ((!yard && !home && !altar && !COVER.equals(pos)) || who.isSpectator() || !who.isAlive()
				|| !who.getMainHandItem().isEmpty() || RealmAtlas.of(who.level())!=RealmAtlas.BETWEEN
				|| !who.isWithinBlockInteractionRange(pos,0) || !who.level().hasChunk(pos.getX()>>4,pos.getZ()>>4)) return false;
		var state=who.level().getBlockState(pos);
		if (!state.is(yard?Blocks.POLISHED_BLACKSTONE_BUTTON:home?Blocks.LODESTONE:altar?Blocks.CHISELED_QUARTZ_BLOCK:Blocks.MOSSY_STONE_BRICKS)) return false;
		if (!(who instanceof ServerPlayer p)) return !yard;
		if (home) {
			RosePassage.start(p,pos,RosePassage.Path.RIM);
			return true;
		}
		if (ACTIVE.containsKey(p) || !FerrymanGuard.present(p) || !TideKeeper.ready(p,pos)) return !yard;
		var data=PlayerPowers.get(p);
		var memories=data.realmMemories();
		boolean free=TestingOverrides.unrestricted(p.getUUID());
		if (yard) {
			if (!free && !memories.contains(SEEN)) say(p,TRAIL);
			else if (memories.contains(SIGNAL)) say(p,SWITCH);
			else if (!state.getValue(BlockStateProperties.POWERED)) ACTIVE.put(p,new Blackcap(p,true));
			// Vanilla must actually power the wire and switch on the lamp.
			return false;
		}
		if (!altar) {
			if (memories.contains(EARTHED)) {
				say(p,GROUND);
				return true;
			}
			if (data.discoverRealmMemory(SEEN)) PowersPackets.syncTo(p);
			say(p,"The lookout scratched a diagram into the stone. Two bright lines run into the breach. A third runs through his hand into the ground. "+WIRE);
		} else if (memories.contains(EARTHED) && !p.isShiftKeyDown()) say(p,GROUND);
		else if (!free && !memories.contains(SIGNAL)) say(p,memories.contains(SEEN)?WIRE:TRAIL);
		else if (!connected(p)) say(p,"Both top lamps must be lit. Check the gold steps and the levers at either side of the altar.");
		else if ((free || memories.contains(EARTHED)) && p.getOffhandItem().isEmpty() && p.isShiftKeyDown())
			RosePassage.start(p,pos,RosePassage.Path.ARCHIVE);
		else if (!stance(p)) say(p,SWITCH);
		else {
			ACTIVE.put(p,new Blackcap(p,false));
			BeaconRescue.sound(p,Vec3.atCenterOf(ALTAR),SoundEvents.BEACON_ACTIVATE,.56F);
			RosePassage.hint(p,"Keep the rod low. Stay crouched.");
		}
		return true;
	}

	static boolean connected(ServerPlayer p) {
		for (var key:List.of(WEST_KEY,EAST_KEY)) {
			var cap=key.offset(0,10,-13);
			if (!LoadedChunks.contains(p.level(),key) || !LoadedChunks.contains(p.level(),cap)) return false;
			var lever=p.level().getBlockState(key);
			if (!lever.is(Blocks.LEVER) || !lever.getValue(BlockStateProperties.POWERED)
					|| !p.level().getBlockState(key.north()).is(Blocks.GOLD_BLOCK) || !lit(p,cap)
					|| !OrangeInquiry.allowed(p,key) || !OrangeInquiry.allowed(p,cap)) return false;
		}
		return true;
	}

	private static boolean lit(ServerPlayer p,BlockPos pos) {
		var light=p.level().getBlockState(pos);
		return light.is(Blocks.REDSTONE_LAMP) && light.getValue(BlockStateProperties.LIT);
	}

	private static boolean stance(ServerPlayer p) {
		return p.isShiftKeyDown() && p.onGround() && p.getMainHandItem().isEmpty()
				&& p.blockPosition().equals(ALTAR.south()) && p.level().getBlockState(ALTAR.south().below()).is(Blocks.IRON_BLOCK)
				&& Items.LIGHTNING_ROD.asList().contains(p.getOffhandItem().getItem());
	}

	private boolean advance(ServerPlayer p) {
		age++;
		if (!tether.matches(p) || !FerrymanGuard.present(p) || RealmAtlas.of(p.level())!=RealmAtlas.BETWEEN) return false;
		if (button) {
			if (age<2) return true;
			var l=p.level();
			if (!LoadedChunks.contains(l,BUTTON) || !LoadedChunks.contains(l,LAMP) || !p.isWithinBlockInteractionRange(BUTTON,0)
					|| !p.getMainHandItem().isEmpty() || !TideKeeper.ready(p,BUTTON) || !OrangeInquiry.allowed(p,LAMP)) return false;
			var buttonState=l.getBlockState(BUTTON);
			if (buttonState.is(Blocks.POLISHED_BLACKSTONE_BUTTON) && buttonState.getValue(BlockStateProperties.POWERED) && lit(p,LAMP)) {
				if (PlayerPowers.get(p).discoverRealmMemory(SIGNAL)) PowersPackets.syncTo(p);
				say(p,"The yard answers. "+SWITCH);
			} else say(p,"The lamp stayed dark. Check the line and press the button again.");
			return false;
		}
		if (!LoadedChunks.contains(p.level(),ALTAR) || p.hurtTime>0 || !stance(p) || !p.level().getBlockState(ALTAR).is(Blocks.CHISELED_QUARTZ_BLOCK)
				|| !TideKeeper.ready(p,ALTAR) || !connected(p)) {
			RosePassage.hint(p,"The current slipped away. Try the carving again.");
			return false;
		}
		if (age<=36 && age%4==0) open(p,age/4-1);
		if (age>=64 && age%2==0) withdraw((age-64)/2);
		if (age==36) BeaconRescue.sound(p,Vec3.atCenterOf(ALTAR),SoundEvents.WARDEN_STEP,.61F);
		if (age%20==0 && age<80) RosePassage.hint(p,"Keep the rod low · "+(4-age/20));
		if (age<80) return true;
		if (PlayerPowers.get(p).discoverRealmMemory(EARTHED)) PowersPackets.syncTo(p);
		BeaconRescue.sound(p,Vec3.atCenterOf(ALTAR),SoundEvents.BEACON_DEACTIVATE,.87F);
		say(p,GROUND);
		return false;
	}

	// Segments follow the inward teeth of the masonry. Nothing collides with the party or writes to the chunk.
	private static final int[] RISE={13,18,23,27,32,44,48,51,55,57};
	private static final int[] WIDTH={4,4,4,9,11,9,7,5,4};
	// A shallow skirt runs behind the two gold conductors so the sky does not shine through them.
	private static final int[] SKIRT={9,10,11,13,15,13,10,8,6};

	private void withdraw(int row) {
		if (curtain[row]!=null) curtain[row].clear();
		curtain[row]=null;
	}

	private void clear() {
		if (!button) for (int i=0;i<curtain.length;i++) withdraw(i);
	}

	private void open(ServerPlayer p,int step) {
		int i=WIDTH.length-1-step;
		var layer=new GlassFigures(p);
		curtain[i]=layer;
		var low=Vec3.atBottomCenterOf(ALTAR).add(0,RISE[i]-13,-4.24);
		int radius=WIDTH[i];
		layer.piece(low.add(-SKIRT[i]-.5,0,-.85),Blocks.CONCRETE.black(),SKIRT[i]*2+1,RISE[i+1]-RISE[i],.34F);
		layer.piece(low.add(-radius-.5,0,0),Blocks.CONCRETE.black(),radius*2+1,RISE[i+1]-RISE[i],.39F);
		for (int s:new int[]{-1,1}) {
			int tooth=1+Math.floorMod(i+s,3);
			layer.piece(low.add(s*(radius-.38)-.5,0,.36),Blocks.BLACKSTONE,1,tooth,.28F);
			layer.piece(low.add(s*(radius-1.2)-.3,0,.39),Blocks.TINTED_GLASS,.6F,tooth+.85F,.15F);
		}
	}

	private static void say(ServerPlayer p,String text) {
		p.sendSystemMessage(Component.literal("Blackcap Bend · "+text).withColor(0xB4CFE7));
	}

	public static void tick(MinecraftServer server) {
		if (ACTIVE.isEmpty()) return;
		ACTIVE.entrySet().removeIf(e->{
			var request=e.getValue();
			if (e.getKey().level().getServer()!=server || request.advance(e.getKey())) return false;
			request.clear();
			return true;
		});
	}

	public static void clear(MinecraftServer server) {
		ACTIVE.entrySet().removeIf(e->{
			if (e.getKey().level().getServer()!=server) return false;
			e.getValue().clear();
			return true;
		});
	}
}
