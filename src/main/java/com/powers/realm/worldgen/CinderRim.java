package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RiftSpires.brace;
import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.WEST;

/** The fallen machine's counterpart. Its counterweights still hold the whole ring upright. */
final class CinderRim {
	private static final int AXIS=-29;
	private static final Block GLASS=Blocks.OBSIDIAN, CUT=Blocks.CRYING_OBSIDIAN;
	private static final Block FLUTE=Blocks.CHISELED_POLISHED_BLACKSTONE, PLUM=Blocks.POLISHED_BLACKSTONE;
	private static final Block PALE=Blocks.POLISHED_DIORITE, ASH=Blocks.SMOOTH_BASALT;
	// Angle from the top, projection of each stone tooth and the width of its shoulders.
	private record Key(int angle,int thrust,int base) {}
	private static final Key[] KEYS={new Key(0,3,7),new Key(19,4,6),new Key(34,2,5),
			new Key(48,4,8),new Key(67,3,6),new Key(81,2,4),new Key(98,3,7),
			new Key(120,4,8),new Key(137,2,5),new Key(156,3,7),new Key(180,4,7)};

	private CinderRim() {}

	static void paint(KingdomCanvas c) {
		for (int x=Math.max(c.minX,-38);x<=Math.min(c.minX+15,38);x++) {
			for (int y=0;y<=79;y++) {
				double dy=(y-37)*.91;
				double d2=x*x+dy*dy;
				if (d2>39*39 || d2<25*25) continue;
				double angle=Math.toDegrees(Math.atan2(Math.abs(x),dy));
				Key rib=KEYS[0];
				for (Key next:KEYS) if (Math.abs(next.angle-angle)<Math.abs(rib.angle-angle)) rib=next;
				stone(c,x,y,Math.sqrt(d2),Math.abs(angle-rib.angle),rib);
			}
		}
		var p=new KingdomLot(c,0,0,0);
		if (c.near(-5,-30,5,-28)) pendant(p);
		if (c.near(-22,-37,22,-21)) crown(p);
	}

	private static void stone(KingdomCanvas c,int x,int y,double r,double offset,Key rib) {
		double rise=rib.thrust*Math.max(0,1-offset/rib.base);
		if (r>34.6+rise) return;
		int vein=RealmLandscape.hash(x>>1,(y+(x>>1))>>2);
		boolean key=offset<2.6 && r>=26.3;
		int depth=key?7:r<26?3:r<28?5:r<30?3:r<32?6:r<34?4:2;
		Block shell=r<28?GLASS:Blocks.DEEPSLATE;
		Block face;
		if (key) {
			face=r<27?CUT:r<29?FLUTE:r<31?Blocks.CHISELED_NETHER_BRICKS:r<33?ASH:PALE;
			if (offset<1.3 && r>=29.5 && r<31) face=Blocks.GOLD_BLOCK;
		} else if (r<28.3) face=r<27.4?GLASS:Blocks.POLISHED_BLACKSTONE_BRICKS;
		else if (r<29.4) face=vein%4==1?Blocks.POLISHED_ANDESITE:ASH;
		else if (r<31.8) face=r<30.4?PLUM:r<31.2?Blocks.CRIMSON_HYPHAE:GLASS;
		else if (r<33.3) face=vein%5==0?Blocks.ANDESITE:Blocks.STONE;
		else face=vein%5==0?PALE:vein%3==0?Blocks.ANDESITE:Blocks.DIORITE;
		c.box(x,y,AXIS-depth+1,x,y,AXIS+depth-1,shell);
		for (int s:new int[]{-1,1}) {
			c.put(x,y,AXIS+s*depth,face);
			if (!key && offset<4 && r>30 && r<32) c.put(x,y,AXIS+s*(depth+1),FLUTE);
			if (key && r>33) c.put(x,y,AXIS+s*(depth-1),PALE);
		}
	}

	// The two ends have sprung apart. The exposed light clears the
	// crossing and remains visible from below the broken link.
	private static void pendant(KingdomLot p) {
		p.box(0,22,AXIS,0,64,AXIS,Blocks.IRON_CHAIN);
		p.put(0,64,AXIS,FLUTE);
		p.put(0,63,AXIS,Blocks.IRON_BARS);
		p.put(0,22,AXIS,Blocks.IRON_BARS);
		p.box(0,16,AXIS,0,19,AXIS,Blocks.IRON_CHAIN);
		p.put(0,15,AXIS,Blocks.GOLD_BLOCK);
		p.put(0,14,AXIS,Blocks.SEA_LANTERN);
		// The fork touches the cable only above the break. One tine lost its light.
		for (int side:new int[]{-1,1}) {
			for (int u=0;u<=2;u++) p.across(side*u,29,AXIS,Blocks.IRON_BARS);
			for (int y=30;y<33;y++) p.put(2*side,y,AXIS,Blocks.IRON_BARS);
			for (int u=2;u<=4;u++) p.across(side*u,33,AXIS,Blocks.IRON_BARS);
			int tip=side<0?41:39;
			p.box(4*side,34,AXIS,4*side,tip,AXIS,Blocks.IRON_CHAIN);
			p.put(4*side,tip+1,AXIS,Blocks.CUT_COPPER.waxed().unaffected());
			if (side<0) p.put(4*side,tip+2,AXIS,Blocks.END_ROD);
		}
	}

	// Bolt the paired rising hooks to opposite faces of the arch, with a
	// downward-pointing garnet suspended beneath the crown.
	private static void crown(KingdomLot p) {
		for (int side:new int[]{-1,1}) {
			int u=side;
			brace(p,PLUM,20*u,65,-29,17*u,69,-29,15*u,75,-30,16*u,79,-30,18*u,82,-30);
			brace(p,Blocks.DEEPSLATE,17*u,68,-30,14*u,72,-30,14*u,78,-30,15*u,80,-30);
			brace(p,FLUTE,16*u,70,-29,15*u,74,-29,15*u,79,-29);
			brace(p,GLASS,19*u,69,-29,17*u,73,-29,17*u,76,-29);
			p.box(14*u,74,-31,16*u,74,-28,ASH);
			p.put(15*u,74,-28,Blocks.GOLD_BLOCK);
			p.put(18*u,83,-30,Blocks.POLISHED_BLACKSTONE_WALL);
			p.box(3*u,72,-31,4*u,78,-28,PLUM);
			p.put(3*u,78,-27,Blocks.CHISELED_POLISHED_BLACKSTONE);
			p.stair(4*u,79,-28,Blocks.POLISHED_BLACKSTONE_STAIRS,u<0?EAST:WEST);
			p.box(3*u,79,-30,3*u,81,-29,GLASS);
		}
		for (int x=-3;x<=3;x++) {
			int lo=65+Math.abs(x),hi=81-Math.abs(x)*3;
			p.box(x,lo,-34,x,hi,-24,PLUM);
			p.box(x,lo+1,-24,x,hi-1,-23,x==0?GLASS:FLUTE);
			p.put(x,hi,-23,Blocks.POLISHED_BLACKSTONE_SLAB);
			if (Math.abs(x)==3) continue;
			int rise=3-Math.abs(x);
			p.box(x,69-rise,-22,x,69+rise,-22,Blocks.RED_NETHER_BRICKS);
			p.put(x,69+rise,-22,Blocks.CHISELED_NETHER_BRICKS);
			p.put(x,69-rise,-22,Blocks.CHISELED_NETHER_BRICKS);
		}
		p.box(0,68,-22,0,70,-22,Blocks.SHROOMLIGHT);
		p.box(0,68,-21,0,70,-21,Blocks.STAINED_GLASS.red());
		p.put(0,66,-21,Blocks.GOLD_BLOCK);
		p.put(0,72,-21,Blocks.GOLD_BLOCK);
		p.box(0,82,-30,0,84,-29,GLASS);
		p.put(0,85,-29,Blocks.POLISHED_BLACKSTONE_WALL);
	}
}
