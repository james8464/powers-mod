package com.powers.realm.worldgen;

import com.powers.PowersMod;
import com.powers.fx.PowerFx;
import com.powers.power.MagicUseGate;
import com.powers.protection.PowerProtection;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import com.powers.protection.ProtectionQuery;
import com.powers.time.TemporalClocks;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.WeakHashMap;

/** The face above the axle feeds the deck one course at a time. Both positions of
 * every stone share one chunk. Their actual states are also the restart record. */
public final class LarkspurBridge {
	private static final BlockPos ORIGIN=new BlockPos(946,98,-3513);
	public static final BlockPos SOUTH=ORIGIN.offset(3,2,35), NORTH=ORIGIN.offset(-3,2,22);
	private static final BlockPos AXLE=ORIGIN.offset(0,0,26);
	private static final BlockState ASHLAR=Blocks.STONE_BRICK_SLAB.defaultBlockState()
			.setValue(BlockStateProperties.SLAB_TYPE,SlabType.DOUBLE);
	private static final BlockState BRASS=Blocks.CUT_COPPER.waxed().exposed().defaultBlockState();
	private static final BlockState AIR=Blocks.AIR.defaultBlockState();
	private static final int FLAGS=Block.UPDATE_CLIENTS | Block.UPDATE_SUPPRESS_DROPS
			| Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SKIP_ON_PLACE;
	private static final int STEP=4;
	private static final Map<MinecraftServer,Integer> BUSY=new WeakHashMap<>();
	private record Stone(BlockPos up,BlockPos down,BlockState material) {}
	private static final Stone[][] COURSES=courses();

	private LarkspurBridge() {}

	private static Stone[][] courses() {
		var rows=new Stone[7][7];
		for (int i=0;i<rows.length;i++) {
			int y=7-i;
			for (int x=-2;x<=2;x++) {
				int diamond=Math.abs(x)+Math.abs(y-4);
				BlockState state=diamond==0 ? Blocks.CHISELED_STONE_BRICKS.defaultBlockState()
						: diamond==1 ? Blocks.CUT_SANDSTONE.defaultBlockState()
						: Math.abs(x)==2 && y%3==1 ? BRASS : ASHLAR;
				rows[i][x+2]=new Stone(AXLE.offset(x,y,0),AXLE.offset(x,0,i+1),state);
			}
			for (int side:new int[]{-1,1}) {
				var cap=(i%3==0 ? Blocks.POLISHED_ANDESITE_SLAB : Blocks.STONE_BRICK_SLAB).defaultBlockState();
				rows[i][side==-1?5:6]=new Stone(AXLE.offset(side*2,y,-1),AXLE.offset(side*2,1,i+1),cap);
			}
		}
		return rows;
	}

	static void paint(KingdomCanvas c) {
		if (!c.near(-4,21,4,36)) return;
		c.box(-4,1,21,4,11,36,Blocks.AIR);
		c.box(-4,-7,27,4,0,33,Blocks.AIR);
		for (int s:new int[]{-1,1}) {
			int head=s<0?26:34;
			for (int i=0;i<(s<0?6:3);i++) {
				int z=head+s*i;
				c.box(-3,-8,z,3,-2,z,Blocks.STONE_BRICKS);
				c.box(-3,-1,z,3,-1,z,Blocks.POLISHED_TUFF);
				c.box(-3,0,z,3,0,z,Blocks.STONE_BRICKS);
				for (int edge:new int[]{-1,1}) {
					c.put(edge*2,0,z,i==0 ? Blocks.CHISELED_STONE_BRICKS : Blocks.POLISHED_ANDESITE);
					c.put(edge*3,1,z,Blocks.STONE_BRICK_SLAB);
					if (i==0 || i==2) {
						c.box(edge*4,-8,z,edge*4,-1,z,Blocks.TUFF_BRICKS);
						c.put(edge*4,0,z,Blocks.POLISHED_ANDESITE_SLAB);
					}
				}
			}
			pier(c,s);
			int z=s<0?22:35;
			c.put(s*3,1,z,Blocks.GOLD_BLOCK);
			c.put(s*3,2,z,Blocks.BELL);
			c.put(-s*3,1,z,Blocks.CHISELED_STONE_BRICKS);
			c.put(-s*3,2,z,Blocks.LANTERN);
		}
		c.box(-2,0,26,2,0,26,Blocks.POLISHED_ANDESITE);
		c.put(0,0,26,Blocks.LODESTONE);
		c.put(0,0,34,Blocks.CHISELED_STONE_BRICKS);
		c.box(-3,9,26,3,9,26,Blocks.STRIPPED_DARK_OAK_WOOD);
		c.box(-2,10,26,2,10,26,Blocks.STONE_BRICK_SLAB);
		c.put(0,9,26,Blocks.OCHRE_FROGLIGHT);
		c.put(0,10,26,Blocks.CHISELED_STONE_BRICKS);
		for (int s:new int[]{-1,1}) {
			c.state(s*2,9,26,BRASS);
			c.put(s,10,26,Blocks.CUT_SANDSTONE);
			c.stair(s*2,10,26,Blocks.STONE_BRICK_STAIRS,s<0?Direction.EAST:Direction.WEST);
		}
		for (var row:COURSES) for (var stone:row) {
			var p=stone.up.subtract(ORIGIN);
			c.state(p.getX(),p.getY(),p.getZ(),stone.material);
		}
	}

	private static void pier(KingdomCanvas c,int s) {
		int x=3*s;
		c.box(x,1,25,x,8,26,Blocks.STONE_BRICKS);
		c.box(x,1,26,x,8,26,Blocks.STRIPPED_DARK_OAK_WOOD);
		c.box(x,1,34,x,3,34,Blocks.STRIPPED_DARK_OAK_WOOD);
		for (int y:new int[]{1,4,8}) c.state(x,y,26,BRASS);
		c.put(x,2,34,Blocks.CHISELED_STONE_BRICKS);
		c.put(x,4,34,Blocks.STONE_BRICKS);
		c.put(x,5,34,Blocks.LANTERN);
		c.put(x,9,26,Blocks.CHISELED_STONE_BRICKS);
		c.put(x,10,26,Blocks.CUT_SANDSTONE);
		c.put(x,11,26,Blocks.LANTERN);
		c.state(x,6,27,Blocks.WALL_BANNER.yellow().defaultBlockState()
				.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.SOUTH));
		c.state(x,6,24,Blocks.WALL_BANNER.yellow().defaultBlockState()
				.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.NORTH));
		// The chain runs over a row of iron pins, dropping lower towards the outer bank.
		var chain=Blocks.IRON_CHAIN.defaultBlockState().setValue(BlockStateProperties.AXIS,Direction.Axis.Z);
		for (int z:new int[]{28,32}) {
			int y=z==28?7:5;
			c.state(4*s,y+1,z,BRASS);
			c.put(4*s,y,z,Blocks.IRON_CHAIN);
			c.state(4*s,y-1,z,BRASS);
		}
		c.state(4*s,8,27,chain);
		for (int z=29;z<=31;z++) c.state(4*s,6,z,chain);
		c.state(4*s,4,33,chain);
		c.put(x,6,25,Blocks.CUT_SANDSTONE);
		c.state(4*s,8,26,BRASS);
		c.state(4*s,4,34,BRASS);
	}

	/** Called by the main-hand block-use hook on both sides. */
	public static boolean use(Player player,BlockPos pos) {
		if ((!SOUTH.equals(pos) && !NORTH.equals(pos)) || !player.getMainHandItem().isEmpty()
				|| !player.isAlive() || player.isSpectator() || !player.isWithinBlockInteractionRange(pos,0)
				|| RealmAtlas.of(player.level())!=RealmAtlas.BETWEEN || !bell(player.level(),pos)) return false;
		if (player instanceof ServerPlayer caller) {
			var server=caller.level().getServer();
			if (server.getTickCount()>BUSY.getOrDefault(server,-1)) advance(caller,pos,-1);
		}
		return true;
	}

	private static boolean bell(Level level,BlockPos pos) {
		return level.hasChunk(pos.getX()>>4,pos.getZ()>>4) && level.getBlockState(pos).is(Blocks.BELL)
				&& level.getBlockState(pos.below()).is(Blocks.GOLD_BLOCK);
	}

	private static void advance(ServerPlayer caller,BlockPos bell,int expected) {
		var level=caller.level();
		var server=level.getServer();
		if (RealmAtlas.of(level)!=RealmAtlas.BETWEEN || !caller.isAlive() || caller.isSpectator()
				|| caller.isRemoved() || caller.hasDisconnected() || MagicUseGate.timeLocked(caller)
				|| !TemporalClocks.worldAdvances(server) || caller.position().distanceToSqr(Vec3.atCenterOf(AXLE))>24*24
				|| !LoadedChunks.contains(level,NORTH) || !LoadedChunks.contains(level,SOUTH)
				|| !LoadedChunks.contains(level,AXLE) || !bell(level,SOUTH) || !bell(level,NORTH)
				|| !level.getBlockState(AXLE).is(Blocks.LODESTONE)
				|| !level.getBlockState(AXLE.south(8)).is(Blocks.CHISELED_STONE_BRICKS)) return;
		int phase=phase(level);
		if (expected>=0 && expected!=phase) return;
		if (phase==COURSES.length) {
			hint(caller,"The crossing is open.");
			return;
		}
		if (phase<0) {
			hint(caller,"The winch is jammed. Check the stones and the landing.");
			return;
		}
		if (!level.getWorldBorder().isWithinBounds(bell) || PowerProtection.isSafeZone(level,caller.position())
				|| PowerProtection.isSafeZone(level,Vec3.atCenterOf(bell)) || !PowerProtection.mayRitual(caller,level,bell)) return;
		// Check the full remaining span before starting and again at each catch.
		for (int i=phase;i<COURSES.length;i++) for (var stone:COURSES[i]) {
			if (!allowed(caller,level,stone.up) || !allowed(caller,level,stone.down)) {
				hint(caller,"The bridge is protected.");
				return;
			}
		}
		// Include feet resting on the last supported block, and only the unbuilt part of the gap.
		var raised=new AABB(AXLE.offset(-2,1,-1)).expandTowards(4,6.1-phase,1);
		var gap=new AABB(AXLE.offset(-2,0,phase+1)).expandTowards(4,1,6-phase);
		if (occupied(level,raised) || occupied(level,gap)) {
			hint(caller,"Clear the gate and the gap, then ring again.");
			return;
		}
		if (!lower(level,COURSES[phase])) {
			hint(caller,"The catch held. Check the stones before ringing again.");
			return;
		}
		if (expected<0) PowerFx.sound(level,Vec3.atCenterOf(bell),SoundEvents.BELL_BLOCK,.9F,.8F);
		var lip=Vec3.atBottomCenterOf(AXLE.above().south(phase+1));
		PowerFx.sound(level,lip,SoundEvents.PISTON_EXTEND,.45F,.62F+phase*.055F);
		PowerFx.burst(level,lip,new BlockParticleOption(ParticleTypes.BLOCK,ASHLAR),5,.33,.06);
		if (phase+1==COURSES.length) {
			PowerFx.sound(level,lip,SoundEvents.IRON_TRAPDOOR_CLOSE,1F,.54F);
			caller.sendSystemMessage(Component.literal("The last catch holds. Larkspur’s bridge is open."));
			return;
		}
		var id=caller.getUUID();
		var next=PowersMod.scheduleDelayed(server,STEP,id,level.dimension(),id,"larkspur_bridge",(current,task) -> {
			var actor=current.getPlayerList().getPlayer(task.subjectId());
			if (actor!=null) advance(actor,bell,phase+1);
		});
		if (next.accepted()) BUSY.put(server,server.getTickCount()+STEP);
		else hint(caller,"The winch stopped. Ring again.");
	}

	private static boolean occupied(ServerLevel level,AABB box) {
		return !level.getEntitiesOfClass(Entity.class,box,e -> e.isAlive() && !e.isSpectator()).isEmpty();
	}

	private static boolean allowed(ServerPlayer caller,ServerLevel level,BlockPos pos) {
		return level.getWorldBorder().isWithinBounds(pos) && !PowerProtection.isSafeZone(level,Vec3.atCenterOf(pos))
				&& PowerProtectionAdapters.allows(new ProtectionQuery(ProtectionAction.TERRAIN,level,pos,caller.getUUID(),null));
	}

	private static int phase(ServerLevel level) {
		int done=0;
		for (int i=0;i<COURSES.length;i++) {
			boolean down=level.getBlockState(COURSES[i][0].up).isAir();
			if (down && done!=i) return -1;
			if (down) done++;
			for (int x=-1;x<=1;x++) for (int y=1;y<=2;y++)
				if (!level.isEmptyBlock(AXLE.offset(x,y,i+1))) return -1;
			for (var stone:COURSES[i]) {
				if (level.getBlockState(stone.up)!=(down ? AIR : stone.material)
						|| level.getBlockState(stone.down)!=(down ? stone.material : AIR)) return -1;
			}
		}
		return done;
	}

	private static boolean lower(ServerLevel level,Stone[] row) {
		// Retire all seven originals before installing the first new block. On veto,
		// never restore a source while its counterpart still occupies the landing.
		int moved=0;
		for (;moved<row.length;moved++) {
			var s=row[moved];
			if (level.getBlockState(s.up)!=s.material || level.getBlockState(s.down)!=AIR
					|| !level.setBlock(s.up,AIR,FLAGS)) break;
		}
		int placed=0;
		if (moved==row.length) for (;placed<row.length;placed++) {
			var s=row[placed];
			if (level.getBlockState(s.up)!=AIR || level.getBlockState(s.down)!=AIR
					|| !level.setBlock(s.down,s.material,FLAGS)) break;
		}
		if (placed==row.length) return true;
		for (int i=0;i<moved;i++) {
			var s=row[i];
			if (i<placed && level.getBlockState(s.down)==s.material) level.setBlock(s.down,AIR,FLAGS);
			if (level.getBlockState(s.up)==AIR && level.getBlockState(s.down)!=s.material) level.setBlock(s.up,s.material,FLAGS);
		}
		return false;
	}

	private static void hint(ServerPlayer player,String text) {
		player.sendSystemMessage(Component.literal(text),true);
	}
}
