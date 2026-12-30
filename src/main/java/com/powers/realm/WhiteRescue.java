package com.powers.realm;

import com.powers.PowersBlocks;
import com.powers.PowersEntities;
import com.powers.StillMirrorBlock;
import com.powers.mind.MindSessionManager;
import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.power.AmethystDampening;
import com.powers.power.MagicUseGate;
import com.powers.power.state.MagicShieldManager;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.realm.worldgen.StillSea;
import com.powers.testing.TestingOverrides;
import com.powers.time.TemporalClocks;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

/** A second ending to the witness's account, visible only to the people who chose it. */
public final class WhiteRescue {
	public static final String COMPLETE="bellwake_white_rescue";
	private static final BlockPos HOME=StillSea.WITNESS_RETURN;
	static final BlockPos WEST=HOME.west(2), EAST=HOME.east(2), GUARD=HOME.south(6);
	private static final Vec3 LIGHT=Vec3.atBottomCenterOf(GUARD.above());
	private static final List<WhiteRescue> ACTIVE=new ArrayList<>();
	private static final String PAIR="Runner holds a brush on west gold. Helper crouches on east gold at 10, 64, 1256, taps it empty-handed and stays crouched. Runner crouches and brushes west gold.";
	private static final String FETCH="Run south to 8, 65, 1262. Hold still empty-handed for one second.";
	private static final String RETURN="Run north to the line between the gold blocks with an empty hand.";
	private static final int HOLD=20, STEP=20, MAX_ASSIST=160;
	// Each new row grows out of the previous row. Stop short of the exit inlay.
	private static final int[][] BRANCHES={
			{0},{0,-1},{-1,0,1},{-2,-1,1,2},{-3,-2,0,1,2},{-3,-1,0,2,3},
			{-4,-3,-1,0,1,3},{-4,-2,-1,1,2,3},{-3,-2,0,1,3},{-3,-1,0,1,2}
	};
	private static final BlockPos ROOT=HOME.south(BRANCHES.length+1);

	private final Visitor runner;
	private Visitor helper;
	private int invite,elapsed,assist,held,rows,sentinel;
	private Vec3 anchor;

	private WhiteRescue(ServerPlayer player,ServerPlayer friend) {
		runner=new Visitor(player);
		if (friend!=null) {
			helper=new Visitor(friend);
			invite=160;
		}
	}

	private static boolean heard(List<String> log) {
		return log.contains(WhiteWitness.KEEP) || log.contains(WhiteWitness.LEND);
	}

	public static String guide(List<String> log) {
		if (!heard(log)) return WhiteWitness.guide(log);
		return (log.contains(COMPLETE)?"You brought the guard home. To help again, stand":"Stand")
				+" on west gold at 6, 64, 1256 and brush it to go alone. "+FETCH+" "+RETURN+" With a friend · "+PAIR;
	}

	private static boolean standing(ServerPlayer p,BlockPos floor) {
		return p.onGround() && Math.abs(p.getY()-StillSea.PLANE)<.05 && floor.equals(p.blockPosition().below());
	}

	private static boolean present(ServerPlayer p) {
		var server=p.level().getServer();
		return !p.hasDisconnected() && !p.isRemoved() && p.isAlive() && !p.isSpectator() && !p.isSleeping()
				&& !p.isPassenger() && !p.isVehicle() && !p.isFallFlying() && !p.getAbilities().flying
				&& RealmAtlas.of(p.level())==RealmAtlas.BETWEEN && HOME.distToCenterSqr(p.position())<14*14
				&& server.getPlayerList().getPlayer(p.getUUID())==p && TemporalClocks.worldAdvances(server)
				&& !MindSessionManager.blocksOrdinaryMagic(p.getUUID()) && MagicUseGate.ongoingAllowed(p)
				&& !AmethystDampening.blocksPowerImpact(p);
	}

	private record Visitor(ServerPlayer player,RealmTether tether,GlassFigures crests) {
		Visitor(ServerPlayer p) { this(p,RealmTether.capture(p),new GlassFigures(p)); }

		// Lift the leading edge in broken steps. Leave the path between the arms clear.
		void crest(BlockPos pos,int row,int dx) {
			if (row>0 && (Math.abs(dx)<2 || (row+dx)%3==0)) return;
			var at=Vec3.atBottomCenterOf(pos.above()).add(-.48,-.01,-.48);
			crests.piece(at,PowersBlocks.DARKNESS,.96F,row==0?.92F:(row+dx)%2==0?.48F:.77F,.96F);
		}

		boolean live() { return present(player) && tether.matches(player); }

		boolean allowed(BlockPos pad) {
			var level=player.level();
			var feet=player.blockPosition();
			return LoadedChunks.contains(level,pad) && level.getBlockState(pad).is(Blocks.GOLD_BLOCK)
					&& LoadedChunks.contains(level,HOME) && level.getBlockState(HOME).is(Blocks.LODESTONE)
					&& LoadedChunks.contains(level,feet) && OrangeInquiry.allowed(player,feet)
					&& OrangeInquiry.siteAllowed(player,feet.below()) && OrangeInquiry.siteAllowed(player,pad)
					&& OrangeInquiry.siteAllowed(player,HOME) && mirror(GUARD) && mirror(GUARD.south());
		}

		boolean mirror(BlockPos pos) {
			var level=player.level();
			return LoadedChunks.contains(level,pos) && level.getBlockState(pos).is(StillMirrorBlock.surface().getBlock())
					&& level.getBlockState(pos.above()).isAir() && level.getBlockState(pos.above(2)).isAir()
					&& OrangeInquiry.siteAllowed(player,pos) && OrangeInquiry.siteAllowed(player,pos.above());
		}
	}

	private static WhiteRescue visit(ServerPlayer p) {
		for (var run:ACTIVE) if (run.runner.player==p || run.helper!=null && run.helper.player==p) return run;
		return null;
	}

	/** HarbourOrders dispatches main-hand uses. Neither gold tile owns the central exit. */
	static boolean use(Player player,BlockPos pos) {
		boolean west=WEST.equals(pos);
		if (!west && !EAST.equals(pos)) return false;
		var held=player.getMainHandItem();
		var level=player.level();
		if ((!held.isEmpty() && !(west && held.is(Items.BRUSH))) || RealmAtlas.of(level)!=RealmAtlas.BETWEEN
				|| !player.isWithinBlockInteractionRange(pos,0) || !level.hasChunk(pos.getX()>>4,pos.getZ()>>4)
				|| !level.getBlockState(pos).is(Blocks.GOLD_BLOCK)) return false;
		if (!(player instanceof ServerPlayer p) || !present(p) || !RealmTether.visible(p,pos)
				|| !OrangeInquiry.allowed(p,pos) || !OrangeInquiry.siteAllowed(p,p.blockPosition())) return true;
		var log=PlayerPowers.get(p).realmMemories();
		if (!heard(log) && !TestingOverrides.unrestricted(p.getUUID())) return hint(p,WhiteWitness.guide(log));
		var run=visit(p);
		if (run!=null && (!west || run.invite==0 || run.runner.player!=p)) return true;
		if (!standing(p,pos) || held.isEmpty() && west)
			return hint(p,west?"Stand on west gold and brush it. Crouch to accept a helper.":"Crouch on east gold. Tap it empty-handed to help.");
		if (!west) return offer(p);
		if (p.isShiftKeyDown()) {
			if (run==null || !run.waiting()) return hint(p,"Ask a friend to crouch on east gold and tap it empty-handed.");
		} else {
			// Standing use always belongs to the solo reader, even with an offer outstanding.
			if (run!=null) {
				ACTIVE.remove(run);
				hint(run.helper.player,"The runner chose to go alone.");
			}
			run=new WhiteRescue(p,null);
			ACTIVE.add(run);
		}
		if (!run.start()) {
			ACTIVE.remove(run);
			return hint(p,"The mirror is blocked or warded. Check the gold, the exit and the amber square.");
		}
		return true;
	}

	private static boolean offer(ServerPlayer p) {
		if (!p.isShiftKeyDown()) return hint(p,"Crouch and tap east gold when the runner holds a brush on west gold.");
		ServerPlayer candidate=null;
		for (var other:p.level().getServer().getPlayerList().getPlayers()) {
			if (other.level()!=p.level() || !standing(other,WEST) || !other.getMainHandItem().is(Items.BRUSH)
					|| other.isInvisibleTo(p) || p.isInvisibleTo(other) || !present(other) || !p.hasLineOfSight(other)
					|| !heard(PlayerPowers.get(other).realmMemories()) && !TestingOverrides.unrestricted(other.getUUID())) continue;
			if (candidate!=null) return hint(p,"One runner at a time on the west gold.");
			candidate=other;
		}
		if (candidate==null || visit(candidate)!=null) return hint(p,"Wait for your runner to hold a brush on west gold.");
		ACTIVE.add(new WhiteRescue(candidate,p));
		hint(candidate,p.getGameProfile().name()+" offers to hold back the dark. Crouch and brush west gold within 8 seconds to accept.");
		return hint(p,"Stay crouched. The runner has 8 seconds to crouch and brush west gold.");
	}

	private boolean holding() {
		var p=helper.player;
		return standing(p,EAST) && p.isShiftKeyDown() && p.getMainHandItem().isEmpty();
	}

	private boolean waiting() {
		return runner.live() && helper.live() && standing(runner.player,WEST)
				&& runner.player.getMainHandItem().is(Items.BRUSH) && holding()
				&& !runner.player.isInvisibleTo(helper.player) && !helper.player.isInvisibleTo(runner.player);
	}

	private boolean start() {
		if (!runner.live() || !runner.allowed(WEST)
				|| helper!=null && (!helper.allowed(EAST) || !runner.player.hasLineOfSight(helper.player))) return false;
		if (!spread()) return false;
		invite=0;
		sentinel=runner.player.level().getNextEntityId();
		// Leave the lit square free of even client-side collision.
		var figure=new ClientboundAddEntityPacket(sentinel,UUID.randomUUID(),LIGHT.x,LIGHT.y,LIGHT.z+1.1,
				0,180,PowersEntities.RADIANT_SENTINEL,0,Vec3.ZERO,180);
		see(p->{
			p.connection.send(figure);
			p.connection.send(new ClientboundBlockUpdatePacket(GUARD,Blocks.OCHRE_FROGLIGHT.defaultBlockState()));
		});
		line(runner.player,(helper==null?"Five seconds to lift the light. ":"Your friend is holding the dark back. ")+FETCH+" Then return to the gold line.");
		hint(runner.player,FETCH);
		if (helper!=null) line(helper.player,"Stay crouched on east gold with an empty hand until the light comes home. You can buy four seconds.");
		return true;
	}

	private boolean step() {
		if (invite>0) {
			if (--invite>0 && waiting()) return true;
			if (helper.live()) hint(helper.player,"The offer has ended. Tap the gold to offer again.");
			return false;
		}
		if (!runner.live()) return false;
		var p=runner.player;
		boolean check=++elapsed%10==0;
		if (check && !runner.allowed(WEST)) return false;
		if (helper!=null && (!helper.live() || !holding() || check && !helper.allowed(EAST))) release();

		// Spend a bounded delay on alternate ticks. Releasing the post never resets the clock.
		if (helper!=null && assist<MAX_ASSIST) assist++;
		int age=elapsed-assist/2;
		int edge=ROOT.getZ()-age/STEP;
		if (edge<=HOME.getZ()+1 || edge<=GUARD.getZ() && (sentinel!=0 || p.blockPosition().getZ()>=edge)) {
			see(q->line(q,"The dark reached the light. Brush west gold to try again. The lodestone still takes you home."));
			return false;
		}
		if (age>=rows*STEP && !spread()) return false;
		if (sentinel!=0) return fetch();

		var feet=p.blockPosition();
		if (Math.abs(feet.getX()-HOME.getX())<=2 && feet.getZ()>=HOME.getZ() && feet.getZ()<=HOME.getZ()+1
				&& standing(p,feet.below()) && p.getMainHandItem().isEmpty()) {
			if (!runner.allowed(WEST)) return false;
			reward(p);
			if (helper!=null && assist>=HOLD && helper.allowed(EAST)) reward(helper.player);
			return false;
		}
		if (check) {
			var from=p.position().add(0,.85,0);
			LightBenchRite.trail(p,from,Vec3.atCenterOf(HOME).add(0,.65,0),0xFFDA78,12);
			if (elapsed%STEP==0) hint(p,RETURN);
		}
		return true;
	}

	private boolean fetch() {
		var p=runner.player;
		if (!standing(p,GUARD) || !p.getMainHandItem().isEmpty()) {
			held=0;
			anchor=null;
		} else if (anchor==null || anchor.distanceToSqr(p.position())>.08*.08) {
			anchor=p.position();
			held=1;
			hint(p,"Stay still for one second.");
		} else if (++held>=HOLD) {
			if (!runner.allowed(WEST)) return false;
			see(q->{
				hide(q);
				LightBenchRite.trail(q,LIGHT.add(0,1,1),LIGHT.add(0,1,0),0xFFE395,10);
				BeaconRescue.sound(q,LIGHT,SoundEvents.AMETHYST_BLOCK_CHIME,1.22F);
			});
			sentinel=0;
			hint(p,RETURN);
		}
		return true;
	}

	private boolean spread() {
		var head=ROOT.north(rows);
		for (int dx:BRANCHES[rows]) {
			var pos=head.offset(dx,0,0);
			if (!runner.mirror(pos)) return false;
			if (helper!=null && !helper.mirror(pos)) {
				if (invite>0) return false;
				release();
			}
		}
		for (int dx:BRANCHES[rows]) {
			var pos=head.offset(dx,0,0);
			var packet=new ClientboundBlockUpdatePacket(pos,Blocks.CONCRETE.black().defaultBlockState());
			see(p->p.connection.send(packet));
			runner.crest(pos,rows,dx);
			if (helper!=null) helper.crest(pos,rows,dx);
		}
		rows++;
		var tip=Vec3.atBottomCenterOf(head.above()).add(0,.12,0);
		see(p->{
			BeaconRescue.sound(p,tip,SoundEvents.SCULK_BLOCK_SPREAD,.64F+.04F*rows);
			if (rows>1) LightBenchRite.trail(p,tip.add(0,0,1),tip,0x080A0F,8);
			if (helper!=null && assist<MAX_ASSIST)
				LightBenchRite.trail(p,Vec3.atBottomCenterOf(EAST.above()).add(0,.6,0),tip,0xFFDE83,13);
		});
		if (rows>1 && sentinel!=0 && held==0)
			hint(runner.player,"South to 8, 65, 1262 · Hold still empty-handed for 1 second");
		return true;
	}

	private void see(Consumer<ServerPlayer> action) {
		action.accept(runner.player);
		if (helper!=null) action.accept(helper.player);
	}

	private void release() {
		dismiss(helper.player);
		helper=null;
		hint(runner.player,"The dark is moving at full speed.");
	}

	private static void reward(ServerPlayer player) {
		var data=PlayerPowers.get(player);
		BeaconRescue.sound(player,player.position(),SoundEvents.BEACON_ACTIVATE,1.19F);
		String result="You brought the guard home.";
		if (data.discoverRealmMemory(COMPLETE)) {
			var shields=MagicShieldManager.global();
			long now=player.level().getServer().getTickCount();
			var ward=shields.snapshot(player.getUUID(),now).orElse(null);
			if (ward!=null && shields.mend(player.getUUID(),now,ward.dark(),20)>0)
				result+=" The last light mends your forcefield.";
			else {
				int before=data.energy();
				data.regenerateEnergy(20);
				if (data.energy()>before) result+=" The last light restores "+(data.energy()-before)+" energy.";
			}
			PowersPackets.syncTo(player);
		}
		line(player,result+" Use the lodestone empty-handed to leave.");
	}

	private static boolean hint(ServerPlayer p,String text) {
		p.sendSystemMessage(Component.literal(text).withColor(0xFFE195),true);
		return true;
	}

	private static void line(ServerPlayer p,String text) {
		p.sendSystemMessage(Component.literal(text).withColor(0xC5EBFF));
	}

	private static void restore(ServerPlayer p,BlockPos pos) {
		if (LoadedChunks.contains(p.level(),pos)) p.connection.send(new ClientboundBlockUpdatePacket(p.level(),pos));
	}

	private void hide(ServerPlayer p) {
		p.connection.send(new ClientboundRemoveEntitiesPacket(sentinel));
		restore(p,GUARD);
	}

	private void dismiss(ServerPlayer p) {
		if (rows==0 || p.hasDisconnected() || RealmAtlas.of(p.level())!=RealmAtlas.BETWEEN) return;
		(p==runner.player?runner:helper).crests.clear();
		if (sentinel!=0) hide(p);
		for (int i=0;i<rows;i++)
			for (int dx:BRANCHES[i]) restore(p,ROOT.offset(dx,0,-i));
	}

	public static void tick(MinecraftServer server) {
		if (!ACTIVE.isEmpty()) ACTIVE.removeIf(run->{
			if (run.runner.player.level().getServer()!=server || run.step()) return false;
			run.see(run::dismiss);
			return true;
		});
	}

	public static void clear(MinecraftServer server) {
		ACTIVE.removeIf(run->{
			if (run.runner.player.level().getServer()!=server) return false;
			run.see(run::dismiss);
			return true;
		});
	}
}
