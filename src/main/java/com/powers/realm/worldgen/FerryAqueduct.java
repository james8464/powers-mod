package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BubbleColumnBlock;

/** The old mill race. Each gate has a stone bow above the towpaths and a lamp over the water. */
final class FerryAqueduct {
	private static final Block ASH=Blocks.POLISHED_ANDESITE, PALE=Blocks.POLISHED_DIORITE;
	private static final Block BED=Blocks.SMOOTH_STONE, CARVED=Blocks.CHISELED_STONE_BRICKS;
	private static final Block BRASS=Blocks.CHISELED_COPPER.waxed().exposed();
	private static final Block DRAIN=Blocks.COPPER_GRATE.waxed().weathered();
	private static final Block[] LENS={Blocks.STAINED_GLASS.red(),Blocks.STAINED_GLASS.orange(),
			Blocks.STAINED_GLASS.yellow(),Blocks.STAINED_GLASS.lime(),Blocks.STAINED_GLASS.lightBlue(),
			Blocks.STAINED_GLASS.blue(),Blocks.STAINED_GLASS.purple(),Blocks.GLASS};
	private static final int[] SIDES={-1,1};

	// Read from the arch to the middle of the bay. Paired stones carry a
	// projecting cap, wider joints take a copper weep hole or a lamp.
	private static final String[] BAYS={
			"...mm..d..m.l..mm..d..", "...l..mm...d..m...l.mm",
			"....d...m.l.m..d...mm.", "...m.m..l..mm..l..d...",
			"...mm...l...d...mm..l.", "....d..m.m..l...d.m...",
			"...l...mm..d..l...mm..", "...m...d...l..mm..d.m."
	};

	private FerryAqueduct() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-54,-54,54,54)) return;
		for (int x=c.minX;x<c.minX+16;x++) for (int z=c.minZ;z<c.minZ+16;z++) {
			int r=x*x+z*z;
			if (r<47*47 || r>=55*55) continue;
			if (x==20 && z==-47 || x==-20 && z==47) {
				var up=Blocks.BUBBLE_COLUMN.defaultBlockState().setValue(BubbleColumnBlock.DRAG_DOWN,false);
				for (int y=32;y<=34;y++) c.state(x,y,z,up);
				continue;
			}
			c.put(x,32,z,BED);
			if (4*r>=99*99 && 4*r<105*105) {
				c.box(x,33,z,x,34,z,Blocks.WATER);
				continue;
			}
			// Both paths need more than sqrt(2) blocks of radial width to
			// remain edge-connected on the diagonals. Only the outside course
			// is pierced. Every face touching water stays a full cube.
			boolean inner=r<51*51;
			int ax=Math.abs(x),az=Math.abs(z);
			int lane=nearestGate(x,z,ax,az);
			int along=(lane&1)==0 ? Math.min(ax,az) : (int)Math.round(Math.abs(ax-az)/Math.sqrt(2));
			int hue=HearthVillage.hue(lane);
			if (r>=48*48 && r<54*54) {
				c.put(x,33,z,Blocks.STONE_BRICKS);
				boolean lift=Math.abs(Math.abs(x)-20)<=1 && Math.abs(Math.abs(z)-47)<=3 && x*z<0;
				c.put(x,34,z,lift?BRASS:along==0?CARVED:inner?BED:ASH);
			} else {
				int flank=(lane+(inner?0:3))%8;
				char bay=BAYS[flank].charAt(along);
				parapet(c,x,z,bay,hue,inner,along);
			}
		}
		for (int i=0;i<4;i++) {
			var p=new KingdomLot(c,0,0,i);
			if (p.near(-1,-54,1,-47)) bow(p,HearthVillage.hue(i*2));
			if (p.near(33,-39,39,-33)) corner(p,HearthVillage.hue(i*2+1));
		}
	}

	// A spoke owns the arc up to the bisector at 22.5 degrees.
	private static int nearestGate(int x,int z,int ax,int az) {
		double tangent=Math.sqrt(2)-1;
		if (ax<az*tangent) return z<0 ? 0 : 4;
		if (az<ax*tangent) return x>0 ? 2 : 6;
		if (z<0) return x>0 ? 1 : 7;
		return x>0 ? 3 : 5;
	}

	private static void parapet(KingdomCanvas c,int x,int z,char bay,int hue,boolean inner,int along) {
		boolean lamp=bay=='l', drain=bay=='d', merlon=bay=='m';
		c.put(x,33,z,drain?DRAIN:merlon?CARVED:ASH);
		c.put(x,34,z,drain?Blocks.OCHRE_FROGLIGHT:PALE);
		c.put(x,35,z,lamp?Blocks.SEA_LANTERN:drain?CARVED:BED);
		if (along<2) return;
		if (lamp) {
			c.put(x,36,z,LENS[hue]);
			c.put(x,37,z,Blocks.POLISHED_DIORITE_SLAB);
		} else if (merlon) {
			c.put(x,36,z,PALE);
			c.put(x,37,z,Blocks.POLISHED_ANDESITE_SLAB);
		} else c.put(x,36,z,inner?Blocks.SMOOTH_STONE_SLAB:Blocks.POLISHED_DIORITE_SLAB);
	}

	// The skewbacks carry two inverted steps. The centre is only one stone
	// thick so the water between successive lamps stays open to the sky.
	private static void bow(KingdomLot p,int hue) {
		for (int s:SIDES) {
			int z=s<0?-54:-47;
			var face=s<0?Direction.NORTH:Direction.SOUTH;
			post(p,0,z,hue);
			for (int x:SIDES) {
				p.put(x,35,z,ASH);
				p.put(x,36,z,PALE);
				p.stair(x,37,z,Blocks.POLISHED_DIORITE_STAIRS,x<0?Direction.EAST:Direction.WEST);
			}
			p.corbel(0,38,z-s,Blocks.POLISHED_ANDESITE_STAIRS,face);
			p.put(0,39,z-s,PALE);
			p.corbel(0,39,z-s*2,Blocks.POLISHED_DIORITE_STAIRS,face);
			p.put(0,40,z-s*2,BED);
			p.put(0,40,z-s*3,CARVED);
		}
		p.put(0,39,-51,Blocks.IRON_CHAIN);
		p.hanging(0,38,-51);
		p.put(0,41,-51,Blocks.POLISHED_DIORITE_SLAB);
		p.put(0,41,-50,Blocks.POLISHED_DIORITE_SLAB);
	}

	// A diagonal is a sequence of one- and two-stone courses. The light sits
	// on the narrowest course and the fork at each end reaches both piers.
	private static void corner(KingdomLot p,int hue) {
		for (int x=33;x<=39;x++) for (int v=Math.max(33,x-1);v<=Math.min(39,x+1);v++) {
			int rise=5-Math.abs(x+v-72);
			if (rise<0) continue;
			int z=-v;
			switch (rise) {
				case 0 -> post(p,x,z,hue);
				case 1 -> p.box(x,38,z,x,39,z,PALE);
				case 2 -> p.put(x,39,z,ASH);
				case 3 -> p.box(x,39,z,x,40,z,BED);
				case 4 -> p.put(x,40,z,PALE);
				case 5 -> {
					p.put(x,40,z,CARVED);
					p.put(x,41,z,Blocks.SMOOTH_STONE_SLAB);
					p.put(x,39,z,Blocks.IRON_CHAIN);
					p.hanging(x,38,z);
				}
			}
		}
	}

	private static void post(KingdomLot p,int x,int z,int hue) {
		p.put(x,35,z,BRASS);
		p.put(x,36,z,Blocks.SEA_LANTERN);
		p.put(x,37,z,LENS[hue]);
		p.put(x,38,z,CARVED);
		p.put(x,39,z,Blocks.SMOOTH_STONE_SLAB);
	}
}
