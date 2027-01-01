package com.powers.entity;

import com.powers.realm.ColourKingdom;
import com.powers.realm.CouncilFavours;
import com.powers.realm.GlassLesson;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Walk a stretch of street, linger with neighbours and acknowledge visitors. */
public final class KingdomCitizen extends PathfinderMob implements KingdomNative {
	private static final EntityDataAccessor<Integer> KINGDOM =
			SynchedEntityData.defineId(KingdomCitizen.class, EntityDataSerializers.INT);
	private boolean eastWest;
	private int nextDecision;
	private int nextGreeting;
	private int lookAtId;
	private int lookUntil;

	public KingdomCitizen(EntityType<? extends KingdomCitizen> type, Level level) {
		super(type, level);
		nextDecision = random.nextInt(30);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 20)
				.add(Attributes.MOVEMENT_SPEED, .25).add(Attributes.FOLLOW_RANGE, 12);
	}

	@Override protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(KINGDOM, 0);
	}

	@Override protected net.minecraft.network.chat.Component getTypeName() {
		return net.minecraft.network.chat.Component.translatable("entity.powers.kingdom_citizen."+kingdom().id());
	}

	@Override public ColourKingdom kingdom() { return ColourKingdom.ALL.get(getEntityData().get(KINGDOM)); }

	public void settle(ColourKingdom kingdom, BlockPos home, boolean eastWest) {
		getEntityData().set(KINGDOM, kingdom.ordinal());
		this.eastWest = eastWest;
		setHomeTo(home, 11);
	}

	@Override protected void addAdditionalSaveData(ValueOutput out) {
		super.addAdditionalSaveData(out);
		out.putInt("Kingdom", kingdom().ordinal());
		out.putBoolean("EastWest", eastWest);
	}

	@Override protected void readAdditionalSaveData(ValueInput in) {
		super.readAdditionalSaveData(in);
		getEntityData().set(KINGDOM, KingdomNative.readKingdom(in).ordinal());
		eastWest = in.getBooleanOr("EastWest", false);
	}

	@Override protected void registerGoals() { goalSelector.addGoal(0, new FloatGoal(this)); }

	// Let players walk through a crowd in narrow doorways.
	@Override public boolean isPushable() { return false; }
	@Override protected void pushEntities() {}

	@Override protected InteractionResult mobInteract(Player player, InteractionHand hand) {
		boolean asking = player.getItemInHand(hand).isEmpty();
		boolean local = com.powers.realm.UnionVolunteers.visit(player, this, hand)
				|| CouncilFavours.visit(player, this, hand);
		if (!local && !asking && !GlassLesson.offer(player, this, hand)) return super.mobInteract(player, hand);
		// A deliberate question must still work if another visitor just received a wave.
		if (!local && asking && player instanceof net.minecraft.server.level.ServerPlayer visitor && hand == InteractionHand.MAIN_HAND) {
			visitor.sendSystemMessage(com.powers.realm.SevenFares.localAdvice(visitor, kingdom()));
		}
		if (level() instanceof ServerLevel && tickCount >= nextGreeting) {
			getNavigation().stop();
			acknowledge(player);
			nextDecision = tickCount + 35;
		}
		return InteractionResult.SUCCESS;
	}

	private void face(Entity other) {
		lookAtId = other.getId();
		lookUntil = tickCount + 22 + random.nextInt(14);
		nextDecision = Math.max(nextDecision, lookUntil);
	}

	private void acknowledge(Player player) {
		face(player);
		swing(InteractionHand.MAIN_HAND, getMainHandItem().getAttackAnimation());
		nextGreeting = tickCount + 140;
	}

	@Override protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		if (tickCount < lookUntil) {
			var other = level.getEntity(lookAtId);
			if (other != null && distanceToSqr(other) < 36) getLookControl().setLookAt(other, 45, 25);
			else lookUntil = tickCount;
		}
		if (tickCount < nextDecision) return;
		nextDecision = tickCount + 35 + random.nextInt(55);
		if (!getNavigation().isDone() || !hasHome()) return;
		var visitor = level.getNearestPlayer(getX(), getY(), getZ(), 64, Entity::isAlive);
		if (visitor == null) return;
		if (!visitor.isSpectator() && distanceToSqr(visitor) < 16 && tickCount >= nextGreeting
				&& random.nextBoolean() && getSensing().hasLineOfSight(visitor)) {
			acknowledge(visitor);
			return;
		}
		if (random.nextInt(4) == 0) {
			var company = level.getEntitiesOfClass(KingdomCitizen.class, getBoundingBox().inflate(4, 2, 4),
					other -> other != this && other.getNavigation().isDone() && other.tickCount >= other.lookUntil);
			if (!company.isEmpty() && getSensing().hasLineOfSight(company.getFirst())) {
				face(company.getFirst());
				company.getFirst().face(this);
			}
			return;
		}
		int along = random.nextInt(17) - 8;
		int across = random.nextInt(3) - 1;
		BlockPos home = getHomePosition();
		boolean onDuty = !level.isDarkOutside() || getMainHandItem().is(Items.LANTERN) || random.nextInt(4) == 0;
		var target = isWithinHome() && onDuty
				? home.offset(eastWest ? along : across, 0, eastWest ? across : along) : home;
		if (!isWithinHome(target)) target = home;
		double distance = blockPosition().distSqr(target);
		if (distance > 1 && distance <= 256 && pathAreaLoaded(level)) {
			getNavigation().moveTo(target.getX() + .5, target.getY(), target.getZ() + .5,
					.72 + random.nextFloat() * .32);
		}
	}

	// Vanilla pathfinding reads follow range plus eight blocks in each direction.
	private boolean pathAreaLoaded(ServerLevel level) {
		int x = getBlockX(), z = getBlockZ();
		int radius = 8 + (int) Math.ceil(getAttributeValue(Attributes.FOLLOW_RANGE));
		for (int cx = (x - radius) >> 4; cx <= (x + radius) >> 4; cx++)
			for (int cz = (z - radius) >> 4; cz <= (z + radius) >> 4; cz++)
				if (level.getChunkSource().getChunkNow(cx, cz) == null) return false;
		return true;
	}
}
