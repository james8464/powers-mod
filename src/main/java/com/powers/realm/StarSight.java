package com.powers.realm;

import com.powers.PowerStatusEffects;
import com.powers.PowersItems;
import com.powers.item.ArtifactWeaponManager;
import com.powers.item.ShadowSwordItem;
import com.powers.item.artifact.ArtifactAlignment;
import com.powers.entity.PlayerLikeTarget;
import com.powers.fx.PowerFx;
import com.powers.mind.BodyProxyManager;
import com.powers.mind.MindSessionManager;
import com.powers.player.PlayerPowers;
import com.powers.power.AmethystDampening;
import com.powers.power.MagicUseGate;
import com.powers.protection.PowerProtection;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.util.BoundedEntityCandidates;
import com.powers.util.LoadedChunks;
import com.powers.util.PowerMessages;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Follow the old brass meridian. A learned sighting stays private unless
 * the observer crouches with an attuned Shadow Sword in the other hand. */
public final class StarSight {
	public static final String COMPLETE="bellwake_star_sight";
	static final BlockPos STATION=new BlockPos(-397,131,-4565);
	private static final BlockPos LENS=new BlockPos(-401,135,-4565);
	private static final BlockPos WINDOW=new BlockPos(-437,152,-4565);
	private static final int NEAR=24, FAR=40, WIDTH=3, CAP=32;
	private static final EntityTypeTest<Entity,Mob> MOBS=EntityTypeTest.forClass(Mob.class);
	private static final String[] COMPASS={"north","northeast","east","southeast","south","southwest","west","northwest"};
	private StarSight() {}

	/** Called on the same five-tick cadence as crystal sight. A raised glass
	 * gets one sample a second. Neither idle players nor closed glasses scan. */
	public static void tick(ServerPlayer p) {
		if (!p.getUseItem().is(Items.SPYGLASS) || p.getTicksUsingItem()%20>=5 || p.isSpectator()
				|| !MagicUseGate.ongoingAllowed(p) || MindSessionManager.blocksOrdinaryMagic(p.getUUID())) return;
		var lens=p.getOffhandItem();
		if (lens.is(PowersItems.DARK_CRYSTAL) || lens.is(PowersItems.LIGHT_CRYSTAL)) return;
		var data=PlayerPowers.get(p);
		if (SecondColour.observe(p,data)) return;
		if (!data.realmMemories().contains(COMPLETE)) {
			if (!p.onGround() || !p.blockPosition().below().equals(STATION)
					|| RealmAtlas.of(p.level())!=RealmAtlas.BETWEEN) return;
			if (!aligned(p.getEyePosition(),p.getLookAngle())) {
				PowerMessages.overlay(p,Component.literal("Face west. Centre the blue eyepiece on the far window."));
				return;
			}
			if (open(p.level()) && OrangeInquiry.allowed(p,STATION) && data.discoverRealmMemory(COMPLETE)) {
				PowerFx.sighting(p,Vec3.atCenterOf(LENS));
				p.sendSystemMessage(Component.literal("Star sight · The stars went out one by one. The watch traced the gaps and found an army crossing the pass.\n"
						+"Raise a plain spyglass anywhere to track the nearest invisible monster in clear sight within 24 blocks.").withColor(0xFFC46B));
			}
			return;
		}
		if (AmethystDampening.blocksPowerImpact(p) || PowerProtection.isSafeZone(p.level(),p.position())) return;
		var threat=nearest(p);
		if (threat==null) return;
		PowerFx.sighting(p,threat.position().add(0,threat.getBbHeight()*.70,0));
		String name=p.distanceToSqr(threat)>NEAR*NEAR?"Long sight":"Star sight";
		// Use the same sighting. The off-hand blade trades the Index's reach for a shared outline.
		if (p.isShiftKeyDown() && lens.getItem() instanceof ShadowSwordItem
				&& ArtifactWeaponManager.authorized(p,ArtifactAlignment.DARKNESS)
				&& !threat.hasEffect(MobEffects.GLOWING)
				&& PowerProtection.hostileTarget(p,threat) && PowerProtection.mayHarm(p,threat)
				&& threat.addEffect(PowerStatusEffects.hidden(MobEffects.GLOWING,60,0,false,false),p)) name="Exposed";
		PowerMessages.overlay(p,Component.literal(name+" · "+bearing(threat.position().subtract(p.position()))));
	}

	// Test both planes. The player may stand anywhere on the stone, including
	// either edge, so a hard-coded yaw and pitch would give false negatives.
	static boolean aligned(Vec3 eye,Vec3 look) {
		return look.x<0 && crosses(eye,look,LENS,.79) && crosses(eye,look,WINDOW,1.85);
	}

	private static boolean crosses(Vec3 eye,Vec3 look,BlockPos plane,double radius) {
		var centre=Vec3.atCenterOf(plane);
		double t=(centre.x-eye.x)/look.x;
		return t>0 && eye.add(look.scale(t)).distanceToSqr(centre)<=radius*radius;
	}

	private static boolean open(ServerLevel level) {
		if (!level.getBlockState(STATION).is(Blocks.LODESTONE)) return false;
		var pos=new BlockPos.MutableBlockPos();
		for (int west=1;west<=40;west++) {
			int x=STATION.getX()-west;
			if ((west==1 || (x&15)==15) && !level.hasChunk(x>>4,STATION.getZ()>>4)) return false;
			pos.set(x,133+(int)(.62+.47*west),STATION.getZ());
			var state=level.getBlockState(pos);
			if (west==4 ? !state.is(Blocks.STAINED_GLASS.lightBlue()) :
					west==28 || west==40 ? !state.is(Blocks.GLASS) : !state.isAir()) return false;
		}
		return true;
	}

	private static boolean hidden(Mob m) {
		return m instanceof Enemy && !PlayerLikeTarget.isCompatible(m) && m.isAlive() && m.isPickable()
				&& (m.isInvisible() || m.hasEffect(MobEffects.INVISIBILITY));
	}

	static Mob nearest(ServerPlayer p) {
		// Preserve the near scan's full inspection budget and priority. Only an
		// unanswered sighting can spend what remains along the glass's axis.
		var close=BoundedEntityCandidates.collectBatch(p.level(),MOBS,p.getBoundingBox().inflate(NEAR),CAP,StarSight::hidden);
		var mob=pick(p,close.candidates(),null);
		int left=CAP-close.inspected();
		if (mob!=null || left<=0 || !IndexOfNight.isCopy(p.getOffhandItem())) return mob;
		var eye=p.getEyePosition();
		var look=p.getLookAngle();
		var strip=new AABB(eye.add(look.scale(NEAR-WIDTH)),eye.add(look.scale(FAR))).inflate(WIDTH+.01);
		return pick(p,BoundedEntityCandidates.collect(p.level(),MOBS,strip,left,StarSight::hidden),look);
	}

	// Range uses the same feet-to-feet measurement as the bearing. Aim uses
	// the two sets of eyes, including when the player looks straight up.
	static boolean focused(double distanceSq,Vec3 offset,Vec3 look) {
		if (!(distanceSq>NEAR*NEAR && distanceSq<=FAR*FAR)) return false;
		double forward=offset.dot(look);
		return forward>0 && forward*forward>=(offset.lengthSqr()-WIDTH*WIDTH)*look.lengthSqr();
	}

	private static Mob pick(ServerPlayer p,List<Mob> candidates,Vec3 look) {
		Mob result=null;
		double limit=look==null?NEAR*NEAR:FAR*FAR;
		var eye=p.getEyePosition();
		for (Mob mob:candidates) {
			double d=p.distanceToSqr(mob);
			if (d>limit || p.isAlliedTo(mob) || BodyProxyManager.isProxy(mob)
					|| AmethystDampening.blocksPowerImpact(mob)) continue;
			var at=mob.getEyePosition();
			if (look!=null && !focused(d,at.subtract(eye),look)) continue;
			if (!LoadedChunks.insideWorld(p.level(),new AABB(eye,at).inflate(.01))
					|| !p.hasLineOfSight(mob) || !PowerProtection.mayContinueLocate(p,mob,null)) continue;
			result=mob;
			limit=d;
		}
		return result;
	}

	static String bearing(Vec3 offset) {
		String vertical=offset.y>=3 ? "above" : offset.y<=-3 ? "below" : "";
		int eighth=(int)Math.round(Math.atan2(offset.x,-offset.z)*4/Math.PI);
		String where=offset.horizontalDistanceSqr()<1 ? (vertical.isEmpty() ? "beside you" : vertical)
				: COMPASS[eighth&7]+(vertical.isEmpty() ? "" : " and "+vertical);
		int d=Math.max(1,(int)Math.ceil(offset.length()));
		return d+(d==1 ? " block " : " blocks ")+where;
	}
}
