package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;

import static com.powers.realm.worldgen.RealmLandscape.noise;
import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.ANDESITE;
import static net.minecraft.world.level.block.Blocks.AZURE_BLUET;
import static net.minecraft.world.level.block.Blocks.CLAY;
import static net.minecraft.world.level.block.Blocks.COARSE_DIRT;
import static net.minecraft.world.level.block.Blocks.FERN;
import static net.minecraft.world.level.block.Blocks.GRAVEL;
import static net.minecraft.world.level.block.Blocks.MOSSY_COBBLESTONE;
import static net.minecraft.world.level.block.Blocks.MOSS_CARPET;
import static net.minecraft.world.level.block.Blocks.MOSS_BLOCK;
import static net.minecraft.world.level.block.Blocks.MUD;
import static net.minecraft.world.level.block.Blocks.SHORT_GRASS;
import static net.minecraft.world.level.block.Blocks.WATER;

/** The long view from the high court passes over both fish landings all the way to the plunge pool. */
public final class CanopyRiver {
	public static final BlockPos SPLASH=new BlockPos(ColourKingdom.GREEN.x()+336,66,ColourKingdom.GREEN.z()+416);
	private static final int[] RISE={4,5,6,7,7,8,9,10,10,11,12,12,13,14,15,15,16,17,18,18,19,20,20,20};
	private CanopyRiver() {}

	static boolean reserved(int x,int z) {
		return x>205 && x<442 && z>186 && z<499 && Math.max(x,z)>276;
	}

	// Leave the old moat's waterline continuous through the crook of the bend.
	static boolean undercroft(KingdomCanvas c,int x,int z,int bottom,int seed) {
		if (x<245 || z<242) return false;
		int roof=surface(x,z,0);
		if (roof<6) return false;
		KingdomLandscape.hillside(c,3,x,z,roof,seed,false);
		if (bottom<0) {
			c.put(x,bottom,z,GRAVEL);
			c.box(x,bottom+1,z,x,-2,z,WATER);
			int vault=3+Math.max(0,6-Math.abs(Math.max(x,z)-258));
			vault=Math.min(roof-4,vault);
			c.box(x,-1,z,x,vault,z,AIR);
			c.put(x,vault+1,z,seed%7<3?MOSSY_COBBLESTONE:ANDESITE);
		}
		return true;
	}

	private static double edge(int x,int z) {
		double court=Math.min(x-244,z-241);
		double apron=Math.min(Math.min((x-210)/3.,(437-x)/3.25),Math.min((z-188)/4.,(496-z)/2.));
		double join=Math.max(x,z)-276;
		return Math.min(apron,Math.max(court,join*.54));
	}

	private static double mix(double a,double b,double t) {
		t=Math.clamp(t,0,1);
		return a+(b-a)*t*t*(3-2*t);
	}

	static boolean terrain(KingdomCanvas c,int x,int z,int wild,int seed) {
		double reach=edge(x,z);
		if (reach<=0) return false;
		int top=surface(x,z,wild);
		KingdomLandscape.hillside(c,3,x,z,top,seed,false);
		if (top<=2 && wet(x,z)) {
			double bed=noise(x,z,6);
			Block bottom=bed>.52?CLAY:bed<-.5?MUD:bed>.04?GRAVEL:ANDESITE;
			c.put(x,top,z,bottom);
			if (top<2) c.box(x,top+1,z,x,2,z,WATER);
		} else if (top<=5 && wet(x,z)) {
			double sand=noise(x,z,5);
			Block cap=sand>.52?COARSE_DIRT:sand>-.25?GRAVEL:seed%9==0?MOSSY_COBBLESTONE:ANDESITE;
			if (top==3 && !built(x,z)) {
				// The flood line exposes mud and roots between gravel bars.
				double damp=noise(x+14,z+49,4);
				if (damp<.25) cap=damp<-.42?MUD:damp<-.15?MOSSY_COBBLESTONE:MOSS_BLOCK;
				c.put(x,top,z,cap);
				c.put(x,top-1,z,damp>.18?ANDESITE:MUD);
				if (seed%5==0 && damp<-.15) c.put(x,top+1,z,MOSS_CARPET);
				else if (seed%3==0 && cap==MOSS_BLOCK) c.put(x,top+1,z,FERN);
			} else if (top==3 || sand>.13) c.put(x,top,z,cap);
		} else if (!built(x,z) && top>=4 && seed%7==0) {
			c.put(x,top+1,z,seed%19==0?AZURE_BLUET:seed%5==1?FERN:SHORT_GRASS);
		}
		return true;
	}

	private static boolean wet(int x,int z) {
		return z>=303 && z<=456 && Math.abs(x-336)<=42;
	}

	private static boolean built(int x,int z) {
		return x>=259 && x<=356 && z>=253 && z<290
				|| x>=311 && x<=361 && z>=304 && z<=324
				|| x>=331 && x<=341 && z>=286 && z<=333;
	}

	static int stair(int z) {
		return RISE[Math.clamp(311-z,0,RISE.length-1)];
	}

	static int surface(int x,int z,int wild) {
		int a=x-336, radius=Math.abs(a), back=Math.abs(z-416);
		if (radius<=12 && back<=12) return -11;
		if (z>=256 && z<=290 && x>=261 && x<=296) return 16;
		if (z>=256 && z<=288 && x>=317 && x<=355) return 20;
		if (z>=288 && z<=311 && radius<=2) return stair(z);
		if (x>=311 && x<=361 && z>=304 && z<=324 && radius>=7) return z<=306?2-2*(z-304):-4;
		double reach=edge(x,z);
		double small=noise(x,z,5), wear=noise(x+29,z-16,13);
		double broad=noise(x-48,z,27);
		double high=14+7*broad+3*wear+small*1.7;
		double hill=Math.clamp((312-z)/23.,0,1);
		double crown=16+4*Math.clamp((x-296)/21.,0,1);
		int court=Math.max(Math.max(0,261-x),Math.max(x-355,Math.max(256-z,z-288)));
		double garden=mix(crown,high,court/14.);
		double land=garden;
		if (z>288) {
			double lake=Math.hypot((a-1)*.86,(z-416)*.81)-22;
			double curve=2.7*Math.sin((z-319)*.067)+.8*Math.sin(z*.15);
			double channel=Math.max(Math.abs(a-curve)-10.3,Math.max(324-z,z-404));
			double reachPool=Math.hypot(a*.75,(z-324)*1.04)-20.8;
			double bank=Math.min(lake,Math.min(channel,reachPool))+2.15*wear+small;
			double incline=Math.max(0,bank-1);
			double cliff=3+incline*.68+Math.max(0,incline-4)*(.47+.25*broad)+small*.8;
			double edgeHeight=mix(Math.min(cliff,high+3),high,(incline-12)/12);
			double bed=2+Math.max(-13,Math.min(0,bank*.89-1.2+small));
			land=bank<0?bed:edgeHeight;
			// A gravel bar on the inside of the last bend divides the landing from the side channel.
			double island=5.2-Math.hypot((a+14)*1.07,(z-397)*.78)+small*.34;
			if (island>-3) land=Math.max(land,Math.min(4.4,2+island*.8));
			int rim=Math.max(radius,back)-12;
			if (rim<12) land=Math.min(land,-11+rim*1.36);
			if (z<=314) {
				double promontory=stair(z)-.6+small*.66;
				double foot=z<=303?8:Math.max(2,8-(z-303)*.69);
				if (radius<=6 && z>=311) land=Math.min(land,-3);
				if (z<=310) land=mix(land,promontory,(foot+2-radius)/3.);
				land=mix(land,garden,hill*hill);
			}
		}
		// Vary the shoulder along the contour. The cliff behind the court used to read as
		// alternating dirt and stone stripes where sixty blocks rose in sixteen columns.
		double blend=Math.clamp(reach/16.,0,1);
		double fold=blend*(1-blend)*4;
		blend=Math.clamp(blend+fold*(wear*.17+small*.065),0,1);
		return (int)Math.round(mix(wild,land,blend));
	}

	static void paint(KingdomCanvas c) {
		if (!c.near(208,185,440,498)) return;
		RiverGarden.paint(c);
		CanopyWood.paint(c);
		RiverSteps.paint(c);
		RiverWatch.paint(c);
		CanopyCourt.paint(c);
		RiverMarket.paint(c);
	}
}
