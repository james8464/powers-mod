package com.powers;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.portal.TeleportTransition;

/** The visible gateway. KingdomPassage owns travel, including return trips and cooldowns. */
public final class KingdomPortalBlock extends NetherPortalBlock {
	public static final IntegerProperty HUE = IntegerProperty.create("hue", 0, 7);
	private static final DustParticleOptions[] MOTES = {
			new DustParticleOptions(0xff5040, .8F), new DustParticleOptions(0xff902b, .8F),
			new DustParticleOptions(0xffde41, .8F), new DustParticleOptions(0x47dc67, .8F),
			new DustParticleOptions(0x38dcf7, .8F), new DustParticleOptions(0x7f92ff, .8F),
			new DustParticleOptions(0xe878f7, .8F), new DustParticleOptions(0xf6fbf9, .8F)
	};

	public KingdomPortalBlock(Properties properties) {
		super(properties);
		registerDefaultState(defaultBlockState().setValue(HUE, 0));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(HUE);
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks,
			BlockPos pos, Direction side, BlockPos neighborPos, BlockState neighbor, RandomSource random) {
		// The obsidian rim follows a curve, outside vanilla rectangle limits.
		return state;
	}

	@Override
	protected boolean skipRendering(BlockState state, BlockState neighbor, Direction side) {
		return neighbor.is(this) || super.skipRendering(state, neighbor, side);
	}

	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		// Never spawn Nether visitors.
	}

	@Override
	protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity,
			InsideBlockEffectApplier effects, boolean moving) {
		// Never enter the vanilla portal timer.
	}

	@Override
	public TeleportTransition getPortalDestination(ServerLevel level, Entity entity, BlockPos pos) {
		return null;
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		int hue = state.getValue(HUE);
		// Each block in a large arch can receive a display tick.
		if (random.nextInt(1500) == 0) {
			level.playLocalSound(pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5,
					SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, .42F, .75F + hue * .08F, false);
		}
		if (random.nextInt(12) != 0) return;
		boolean alongX = state.getValue(AXIS) == Direction.Axis.X;
		double face = random.nextBoolean() ? 1.04 : -.04;
		double offset = random.nextDouble();
		level.addParticle(MOTES[hue], pos.getX() + (alongX ? offset : face), pos.getY() + random.nextDouble(),
				pos.getZ() + (alongX ? face : offset), 0, .012, 0);
	}
}
