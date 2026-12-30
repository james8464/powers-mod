package com.powers.realm;

import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.testing.TestingOverrides;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/** Three applicants for two repair jobs. Each gives the visitor a different proof of their trade. */
public final class GlassProof {
	static final BlockPos STAMP=new BlockPos(848,78,-4516), LANDING=new BlockPos(6,94,-3273), DOOR=new BlockPos(3,97,-3273);
	static final String KEY="bellwake_two_makers";
	private static final String VISIT="Find the copper compass at "+STAMP.toShortString()+" on Orange’s high street. Stand on the copper and touch it empty-handed.";
	private static final String TEST="Face west. Look at each maker with an empty hand for a second. Then aim at the one who made nothing and hold crouch.";
	private static final String PATH="Crouch and touch the compass at "+STAMP.toShortString()+" or the inside gate at "+DOOR.toShortString()
			+" empty-handed to travel between Coppercross and the Great Library.";
	private static final String[] LABEL={"Left","Middle","Right"};
	private static final Map<ServerPlayer,GlassProof> ACTIVE=new IdentityHashMap<>();
	private final RealmTether tether;
	private final GlassFigures figures;
	private final int thief;
	private int age,seen,last=-1,focus,accuse,closing;

	private GlassProof(ServerPlayer p) {
		tether=RealmTether.capture(p);
		figures=new GlassFigures(p);
		thief=p.getRandom().nextInt(3);
	}

	public static String guide(List<String> log,boolean here) {
		if (log.contains(KEY)) return PATH;
		return here?TEST:VISIT+" "+TEST;
	}

	static BlockPos post(int i) { return STAMP.offset(-4,1,(1-i)*3); }

	static boolean crossing(ServerPlayer p,BlockPos pos,RosePassage.Path path) {
		boolean out=path==RosePassage.Path.READING_ROOM;
		return (out ? STAMP : DOOR).equals(pos) && (PlayerPowers.get(p).realmMemories().contains(KEY)
				|| TestingOverrides.unrestricted(p.getUUID()))
				&& p.level().getBlockState(pos).is(out ? Blocks.CHISELED_COPPER.waxed().unaffected()
				: Blocks.CHISELED_COPPER.waxed().oxidized());
	}

	static boolean use(Player who,BlockPos pos) {
		boolean street=pos.equals(STAMP);
		if ((!street && !pos.equals(DOOR)) || !who.getMainHandItem().isEmpty() || who.isSpectator()
				|| !who.isAlive() || RealmAtlas.of(who.level())!=RealmAtlas.BETWEEN
				|| !who.isWithinBlockInteractionRange(pos,0)) return false;
		if (!(who instanceof ServerPlayer p)) return true;
		if (!LoadedChunks.contains(p.level(),pos) || !p.level().getBlockState(pos).is(street?
				Blocks.CHISELED_COPPER.waxed().unaffected():Blocks.CHISELED_COPPER.waxed().oxidized())) return false;
		if (!FerrymanGuard.present(p) || !TideKeeper.ready(p,pos)) return true;
		boolean done=PlayerPowers.get(p).realmMemories().contains(KEY);
		if ((done || TestingOverrides.unrestricted(p.getUUID())) && p.isShiftKeyDown()) {
			var trial=ACTIVE.remove(p);
			if (trial!=null) trial.figures.clear();
			RosePassage.start(p,pos,street?RosePassage.Path.READING_ROOM:RosePassage.Path.HIGH_STREET);
		} else if (!street) {
			say(p,(done?"The mason set my hinges. The joiner carved my smile. ":
					"Two of them came to mend me. A third came to steal the key. "+VISIT+" ")+VaultIndex.DOWN);
		} else if (done) say(p,PATH);
		else if (!onMark(p)) say(p,VISIT);
		else if (ACTIVE.containsKey(p)) say(p,TEST);
		else if (!clearStreet(p)) say(p,"The street is blocked. Make room for three makers west of the compass.");
		else {
			var trial=new GlassProof(p);
			ACTIVE.put(p,trial);
			for (int i=0;i<3;i++) trial.figures.citizen(i,post(i));
			say(p,"Two jobs, three applicants. Keep your feet on the copper. "+TEST);
		}
		return true;
	}

	private static boolean onMark(ServerPlayer p) {
		return p.blockPosition().equals(STAMP.above()) && p.onGround() && !p.isPassenger() && !p.isVehicle()
				&& !p.getAbilities().flying && !p.isSleeping() && !p.isSpectator() && p.hurtTime==0;
	}

	// Check each bay before showing the line and again before enclosing a suspect.
	private static boolean clearStreet(ServerPlayer p) {
		var level=p.level();
		if (!LoadedChunks.contains(level,STAMP) || !level.getBlockState(STAMP).is(Blocks.CHISELED_COPPER.waxed().unaffected())
				|| !OrangeInquiry.allowed(p,STAMP) || !OrangeInquiry.siteAllowed(p,p.blockPosition())) return false;
		for (int i=0;i<3;i++) {
			var feet=post(i);
			if (!LoadedChunks.contains(level,feet) || !level.getBlockState(feet.below()).isSolidRender()
					|| !OrangeInquiry.siteAllowed(p,feet) || !OrangeInquiry.siteAllowed(p,feet.above(2))) return false;
			for (var b:BlockPos.betweenClosed(feet.offset(-1,0,-1),feet.offset(1,2,1)))
				if (!LoadedChunks.contains(level,b) || !level.getBlockState(b).isAir()) return false;
		}
		return true;
	}

	public static void tick(MinecraftServer server) {
		if (ACTIVE.isEmpty()) return;
		for (var it=ACTIVE.entrySet().iterator();it.hasNext();) {
			var entry=it.next();
			var p=entry.getKey();
			if (p.level().getServer()!=server) continue;
			var trial=entry.getValue();
			if (server.getPlayerList().getPlayer(p.getUUID())==p && !p.hasDisconnected() && p.isAlive() && !p.isRemoved()
					&& RealmAtlas.of(p.level())==RealmAtlas.BETWEEN && onMark(p) && ++trial.age<=900
					&& trial.tether.matches(p) && (trial.age%10!=0 || clearStreet(p)) && trial.step(p)) continue;
			it.remove();
			trial.figures.clear();
		}
	}

	private int looking(ServerPlayer p) {
		if (!p.getMainHandItem().isEmpty() || p.isUsingItem()) return -1;
		var eye=p.getEyePosition();
		var ray=eye.add(p.getLookAngle().scale(7));
		for (int i=0;i<3;i++) {
			var hit=new AABB(post(i)).expandTowards(0,1.1,0).inflate(.16,0,.16).clip(eye,ray);
			if (hit.isPresent() && LoadedChunks.insideWorld(p.level(),new AABB(eye,hit.get()))
					&& p.level().clip(new ClipContext(eye,hit.get(),ClipContext.Block.OUTLINE,ClipContext.Fluid.NONE,p))
					.getType()==HitResult.Type.MISS) return i;
		}
		return -1;
	}

	private boolean step(ServerPlayer p) {
		if (closing>0) {
			if (--closing==18) {
				figures.vanish(thief);
				BeaconRescue.sound(p,Vec3.atCenterOf(post(thief)),SoundEvents.GLASS.breakSound().orElseThrow().value(),.72F);
			}
			return closing>0;
		}
		int i=looking(p);
		if (last!=i) {
			last=i;
			focus=accuse=0;
		}
		if (i<0) return true;
		if (!p.isShiftKeyDown()) {
			accuse=0;
			if ((seen & 1<<i)==0 && ++focus>=15) {
				if (!clearStreet(p)) return false;
				seen|=1<<i;
				boolean brick=i==(thief+1)%3;
				if (i!=thief) figures.craft(post(i),brick);
				BeaconRescue.sound(p,Vec3.atCenterOf(post(i)),i==thief?SoundEvents.FIRE_EXTINGUISH:
						(brick?SoundEvents.STONE:SoundEvents.WOOD).placeSound().orElseThrow().value(),i==thief?.66F:1.16F);
				say(p,LABEL[i]+(i==thief?" · An empty hand. The air hisses.":brick?" · A brick lintel.":" · A beam with two tenons.")
						+(seen==7?" Hold crouch on the impostor.":""));
			}
			return true;
		}
		focus=0;
		if (seen!=7 || ++accuse<15) return true;
		if (!clearStreet(p)) return false;
		if (i!=thief) {
			say(p,"Look above that one. A maker signed the work. Touch the copper to try again.");
			return false;
		}
		figures.cage(post(i));
		BeaconRescue.sound(p,Vec3.atCenterOf(post(i)),SoundEvents.GLASS.placeSound().orElseThrow().value(),.73F);
		closing=50;
		if (PlayerPowers.get(p).discoverRealmMemory(KEY)) PowersPackets.syncTo(p);
		say(p,"Glass shuts on the thief. The two makers leave a key in the copper. "+PATH);
		return true;
	}

	private static void say(ServerPlayer p,String line) {
		p.sendSystemMessage(Component.literal("The third maker · ").withColor(0xFFAE60)
				.append(Component.literal(line).withColor(0xF4E4CC)));
	}

	public static void clear(MinecraftServer server) {
		ACTIVE.entrySet().removeIf(e->{
			if (e.getKey().level().getServer()!=server) return false;
			e.getValue().figures.clear();
			return true;
		});
	}
}
