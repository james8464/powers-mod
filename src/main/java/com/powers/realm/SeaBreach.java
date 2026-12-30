package com.powers.realm;

import com.powers.realm.worldgen.SeaDesk;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Five seconds on the Still Sea. The reflection hangs on for a quarter second longer. */
final class SeaBreach {
	private static final Vec3 SURFACE=Vec3.atBottomCenterOf(SeaDesk.BREACH.above());
	private final ServerPlayer reader;
	private final GlassFigures[] sky=new GlassFigures[7], reflection=new GlassFigures[7];
	private boolean closed;

	SeaBreach(ServerPlayer reader) {
		this.reader=reader;
	}

	void step(int age) {
		if (closed) return;
		if (age>=100 || reader.hasDisconnected()) {
			clear();
			return;
		}
		if (age>=70) {
			if (age<=94 && (age-70)%4==0) drop(sky,6-(age-70)/4);
			if (age>=75 && (age-75)%4==0) drop(reflection,6-(age-75)/4);
			if (age==82) sound(SoundEvents.BEACON_DEACTIVATE,.62F,0);
			return;
		}

		Block ink=Blocks.CONCRETE.black();
		switch (age) {
			case 1 -> {
				pair(0,ink,0,0,0,1.48,.13,1.83);
				sound(SoundEvents.WARDEN_HEARTBEAT,.82F,0);
			}
			case 6 -> pair(1,Blocks.BLACKSTONE,-.08,.1,.04,1.27,.48,1.41);
			case 9 -> pair(1,ink,0,.55,0,1.03,1.69,1.18);
			case 12 -> pair(2,ink,-.05,2.22,.07,.95,2.17,1.11);
			case 15 -> pair(2,ink,-.11,4.37,.03,.91,1.7,.97);
			case 18 -> pair(3,ink,-.09,6.04,.12,.78,1.41,.74);
			case 20 -> {
				pair(3,ink,-.13,7.43,.28,.6,.52,.4);
				pair(3,Blocks.SMOOTH_BASALT,.05,5.22,-.56,.35,1.57,.45);
				sound(SoundEvents.SCULK_BLOCK_SPREAD,.53F,-1);
			}
			// A narrow split in the shaft, visible along the long axis of the desk.
			case 23 -> pair(3,ink,0,3.39,.66,.42,.51,.63);
			case 26 -> pair(3,ink,.04,3.86,.96,.33,1.44,.29);
			case 29 -> pair(3,ink,.07,5.26,1.11,.22,.7,.24);

			// One branch cuts towards the desks. The two longer ones turn across the horizon.
			case 32 -> pair(4,ink,.14,0,-1.28,.59,.29,1.57);
			case 34 -> pair(4,ink,-.18,0,1.27,.68,.37,1.84);
			case 36 -> pair(4,Blocks.BLACKSTONE,1.2,0,.11,1.57,.26,.47);
			case 38 -> {
				pair(4,ink,.74,0,-1.9,1.18,.22,.39);
				sound(SoundEvents.SCULK_BLOCK_SPREAD,.8F,-3);
			}
			case 40 -> pair(4,ink,-.9,0,2.04,1.46,.33,.42);
			case 42 -> pair(5,ink,1.16,0,-2.73,.35,.19,1.74);
			case 44 -> pair(5,ink,1.83,0,.85,.42,.21,1.27);
			case 46 -> pair(5,ink,-1.47,0,2.85,.37,.24,1.64);
			case 48 -> pair(5,Blocks.BLACKSTONE,1.15,.18,-3.41,.29,.67,.31);
			case 50 -> {
				pair(5,ink,2.79,0,1.3,1.83,.15,.36);
				sound(SoundEvents.SCULK_BLOCK_SPREAD,.64F,3);
			}
			case 52 -> pair(6,ink,-1.08,0,3.55,.98,.19,.24);
			case 54 -> pair(6,ink,1.16,0,-4.02,.26,.13,1.07);
			case 56 -> pair(6,ink,3.58,0,1.64,.28,.12,.67);
			case 58 -> pair(6,ink,-.72,0,4.02,.24,.14,1.04);
			case 60 -> {
				pair(6,ink,-.71,.12,4.41,.17,.54,.23);
				sound(SoundEvents.WARDEN_HEARTBEAT,1.06F,0);
			}
		}
	}

	// X and Z are centred, Y measures from the top face of the mirror to the foot of each fragment.
	private void pair(int layer,Block block,double x,double y,double z,double w,double h,double d) {
		if (sky[layer]==null) {
			sky[layer]=new GlassFigures(reader);
			reflection[layer]=new GlassFigures(reader);
		}
		Vec3 foot=SURFACE.add(x-w/2,y,z-d/2);
		sky[layer].piece(foot,block,(float)w,(float)h,(float)d);
		reflection[layer].piece(foot.add(0,-2*y-h,0),block,(float)w,(float)h,(float)d);
	}

	private void sound(SoundEvent effect,float pitch,double z) {
		// The witness can stand beyond the vanilla attenuation radius. Carry the sound
		// along the same bearing as the fracture without broadcasting to the other seat.
		Vec3 eye=reader.getEyePosition();
		Vec3 ray=SURFACE.add(0,1,z).subtract(eye);
		BeaconRescue.sound(reader,eye.add(ray.scale(Math.min(1,4/Math.max(1,ray.length())))),effect,pitch);
	}

	private static void drop(GlassFigures[] group,int i) {
		if (group[i]!=null) group[i].clear();
		group[i]=null;
	}

	void clear() {
		closed=true;
		for (int i=0;i<sky.length;i++) {
			drop(sky,i);
			drop(reflection,i);
		}
	}
}
