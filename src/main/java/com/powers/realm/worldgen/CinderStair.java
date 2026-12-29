package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The sentry box conceals the first flight. Across the hanging lamps, barred galleries
 * give glimpses of the patrol rooms one landing before their doors come into reach. */
final class CinderStair {
	private CinderStair() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-7,55,52,98)) return;
		if (c.near(11,65,34,97)) {
			shaft(c);
			vault(c);
			for (int level=1;level<=4;level++) {
				landing(c,level);
				flight(c,level);
			}
			pendant(c);
		}
		CinderWatch.paint(c);
		if (c.near(9,69,24,73)) post(c);
		if (c.near(-6,55,23,77)) threshold(c);
	}

	private static void post(KingdomCanvas c) {
		// The original bench on the north side and the street lantern stay in place.
		var p=new KingdomLot(c,11,71,1);
		p.box(-1,0,-1,1,0,1,Blocks.SMOOTH_STONE);
		for (int i=0;i<11;i++) {
			int x=13+i;
			c.box(x,-11,69,x,-i-1,73,Blocks.STONE_BRICKS);
			c.box(x,1-i,70,x,5-i,72,Blocks.AIR);
			for (int z=70;z<=72;z++)
				c.stair(x,-i,z,z==71 ? Blocks.POLISHED_DIORITE_STAIRS : Blocks.STONE_BRICK_STAIRS,Direction.WEST);
			for (int z : new int[]{69,73}) {
				c.box(x,-i,z,x,1-i,z,Blocks.POLISHED_ANDESITE);
				if (i<6 || i==10) c.box(x,2-i,z,x,5-i,z,Blocks.STONE_BRICKS);
				else {
					c.box(x,2-i,z,x,-1,z,Blocks.TUFF_BRICKS);
					if (i>=8) c.box(x,2-i,z,x,-5,z,Blocks.COPPER_GRATE.waxed().exposed());
				}
				if (i%4==2) c.box(x,1-i,z,x,4-i,z,Blocks.CHISELED_TUFF_BRICKS);
			}
			c.box(x,5-i,69,x,5-i,73,Blocks.STONE_BRICKS);
			c.box(x,6-i,70,x,6-i,72,Blocks.POLISHED_ANDESITE);
			if (i==2 || i==6 || i==10) c.put(x,5-i,71,Blocks.OCHRE_FROGLIGHT);
		}
		for (int s : CrownLandmarks.SIDES) {
			p.box(s*2,1,-1,s*2,5,0,Blocks.STONE_BRICKS);
			p.box(s*2,1,0,s*2,5,0,Blocks.QUARTZ_PILLAR);
			p.put(s*2,6,0,Blocks.QUARTZ_SLAB);
			p.corbel(s,4,0,Blocks.QUARTZ_STAIRS,s<0 ? Direction.WEST : Direction.EAST);
			p.stair(s,6,0,Blocks.POLISHED_DIORITE_STAIRS,s<0 ? Direction.EAST : Direction.WEST);
		}
		p.box(-1,5,-1,1,5,0,Blocks.SMOOTH_QUARTZ);
		p.box(0,6,-1,0,6,0,Blocks.CHISELED_QUARTZ_BLOCK);
		p.box(0,7,-1,0,7,0,Blocks.SMOOTH_STONE_SLAB);
		p.put(0,5,1,Blocks.OCHRE_FROGLIGHT);
		p.put(-2,1,1,Blocks.GOLD_BLOCK);
		p.put(-2,2,1,Blocks.GILDED_BLACKSTONE);
		p.put(-2,3,1,Blocks.CHISELED_COPPER.waxed().unaffected());
		p.put(-2,4,1,Blocks.GOLD_BLOCK);
		p.put(-2,5,1,Blocks.POLISHED_BLACKSTONE_SLAB);
		p.shutter(-2,3,2,Blocks.SPRUCE_TRAPDOOR);
		p.put(2,1,1,Blocks.CHISELED_STONE_BRICKS);
		p.put(2,2,1,Blocks.LANTERN);
	}

	private static void shaft(KingdomCanvas c) {
		// Carry the original bedrock seam around the outside of the stairwell.
		c.box(11,-57,65,34,-57,97,Blocks.BEDROCK);
		c.box(11,-56,65,34,-56,97,Blocks.DEEPSLATE);
		c.box(11,-55,65,34,-55,97,Blocks.POLISHED_BLACKSTONE_BRICKS);
		c.box(11,-4,65,34,-4,97,Blocks.STONE_BRICKS);
		c.box(13,-54,67,31,-5,95,Blocks.AIR);
		c.box(32,-54,66,32,-5,96,Blocks.TUFF_BRICKS);
		for (int s : CrownLandmarks.SIDES) {
			int x=s<0 ? 11 : 34, z=s<0 ? 65 : 97;
			c.box(x,-56,65,x,-29,97,Blocks.BEDROCK);
			c.box(11,-56,z,34,-29,z,Blocks.BEDROCK);
			c.box(x-s,-54,66,x-s,-5,96,Blocks.TUFF_BRICKS);
			c.box(12,-54,z-s,33,-5,z-s,Blocks.TUFF_BRICKS);
			for (int anchor : new int[]{67,75,81,87,95}) {
				int west=s<0 ? 13 : 31;
				c.box(west,-54,anchor,west,-5,anchor,Blocks.POLISHED_TUFF);
				c.box(west,-54,anchor,west,-44,anchor,Blocks.POLISHED_BLACKSTONE);
			}
			for (int anchor : new int[]{15,22,29}) {
				c.box(anchor,-54,z-2*s,anchor,-5,z-2*s,Blocks.POLISHED_TUFF);
				c.box(anchor,-54,z-2*s,anchor,-44,z-2*s,Blocks.POLISHED_BLACKSTONE);
			}
		}
		for (int y=-11;y>=-55;y-=11) {
			Block band=y>=-22 ? Blocks.POLISHED_ANDESITE : Blocks.CHISELED_POLISHED_BLACKSTONE;
			for (int z : new int[]{67,95}) c.box(13,y+5,z,31,y+5,z,band);
			for (int x : new int[]{13,31}) {
				c.box(x,y+5,67,x,y+5,95,band);
				for (int z : new int[]{75,81,87}) {
					c.put(x,y+3,z,Blocks.SHROOMLIGHT);
					c.put(x,y+2,z,Blocks.CHISELED_TUFF_BRICKS);
					c.put(x,y+4,z,Blocks.CHISELED_TUFF_BRICKS);
				}
			}
		}
	}

	private static void vault(KingdomCanvas c) {
		// Three purlins span the bay arches. Each rib widens towards the wall shoes.
		for (int x : new int[]{16,22,28}) c.box(x,-5,67,x,-5,95,Blocks.POLISHED_TUFF);
		for (int z : new int[]{67,75,81,87,95}) {
			var p=new KingdomLot(c,22,z,0);
			p.box(-9,-5,0,9,-5,0,Blocks.DEEPSLATE_BRICKS);
			for (int s : CrownLandmarks.SIDES) {
				Direction out=s<0 ? Direction.WEST : Direction.EAST;
				p.corbel(3*s,-6,0,Blocks.DEEPSLATE_BRICK_STAIRS,out);
				p.box(4*s,-6,0,9*s,-6,0,Blocks.DEEPSLATE_BRICKS);
				p.corbel(6*s,-7,0,Blocks.DEEPSLATE_BRICK_STAIRS,out);
				p.box(7*s,-7,0,9*s,-7,0,Blocks.DEEPSLATE_BRICKS);
				p.corbel(8*s,-8,0,Blocks.DEEPSLATE_BRICK_STAIRS,out);
				p.put(9*s,-8,0,Blocks.CHISELED_TUFF_BRICKS);
				p.put(6*s,-6,0,Blocks.CHISELED_COPPER.waxed().exposed());
			}
			p.put(0,-5,0,Blocks.CUT_COPPER.waxed().exposed());
		}
	}

	private static void landing(KingdomCanvas c,int level) {
		int y=-11*level, dir=level%2==1 ? 1 : -1;
		var p=new KingdomLot(c,22,81-dir*10,dir>0 ? 0 : 2);
		Block floor=level<3 ? Blocks.POLISHED_ANDESITE : Blocks.POLISHED_TUFF;
		p.box(-9,y-1,-4,9,y-1,4,Blocks.TUFF_BRICKS);
		p.box(-9,y,-4,9,y,4,floor);
		p.box(-5,y,0,5,y,0,Blocks.CUT_COPPER.waxed().unaffected());
		p.box(5,y,0,5,y,4,Blocks.CUT_COPPER.waxed().unaffected());
		if (level>1) p.box(-5,y,0,-5,y,4,Blocks.CUT_COPPER.waxed().unaffected());
		for (int x : new int[]{-8,-2,2,8}) {
			p.box(x,y-4,4,x,y+1,4,Blocks.POLISHED_TUFF);
			p.put(x,y+2,4,Blocks.LANTERN);
			p.put(x,y-2,3,Blocks.POLISHED_TUFF);
			p.corbel(x,y-2,2,Blocks.TUFF_BRICK_STAIRS,Direction.SOUTH);
			p.corbel(x,y-3,3,Blocks.TUFF_BRICK_STAIRS,Direction.SOUTH);
		}
		for (int x=-1;x<=1;x++) p.across(x,y+1,4,Blocks.IRON_BARS);
		if (level==1) for (int x=-7;x<=-3;x++) p.across(x,y+1,4,Blocks.IRON_BARS);
		for (int x : new int[]{-7,0,7}) {
			p.put(x,y+4,-4,Blocks.SHROOMLIGHT);
			p.put(x,y+3,-4,Blocks.CHISELED_TUFF_BRICKS);
			p.put(x,y+2,-4,Blocks.GILDED_BLACKSTONE);
		}
	}

	private static void flight(KingdomCanvas c,int level) {
		boolean south=level%2==1;
		int x=south ? 27 : 17;
		Direction face=south ? Direction.NORTH : Direction.SOUTH;
		for (int i=0;i<11;i++) {
			int y=-11*level-i, z=south ? 76+i : 86-i;
			c.box(x-3,y-2,z,x+3,y-1,z,Blocks.TUFF_BRICKS);
			for (int u=-2;u<=2;u++) {
				Block tread=level<=2 ? Blocks.STONE_BRICK_STAIRS : Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS;
				c.stair(x+u,y,z,u==0 ? Blocks.CUT_COPPER_STAIRS.waxed().unaffected() : tread,face);
			}
			for (int u : new int[]{x-3,x+3}) {
				c.box(u,y,z,u,y+1,z,Blocks.POLISHED_TUFF);
				if (i==1 || i==9) c.put(u,y+2,z,Blocks.LANTERN);
			}
		}
	}

	private static void pendant(KingdomCanvas c) {
		c.box(22,-49,81,22,-5,81,Blocks.IRON_CHAIN);
		for (int h : new int[]{-9,-20,-31,-42}) {
			for (int side=0;side<4;side++) {
				var p=new KingdomLot(c,22,81,side);
				p.box(0,h-1,1,0,h+1,1,Blocks.CUT_COPPER.waxed().exposed());
				p.box(0,h-4,1,0,h-2,1,Blocks.STAINED_GLASS.orange());
				p.put(0,h,2,Blocks.CHISELED_POLISHED_BLACKSTONE);
				p.hanging(0,h-1,2);
				p.put(0,h-5,1,Blocks.POLISHED_BLACKSTONE_SLAB);
			}
			c.box(22,h-4,81,22,h-2,81,Blocks.OCHRE_FROGLIGHT);
			c.put(22,h-5,81,Blocks.GILDED_BLACKSTONE);
		}
		c.put(22,-50,81,Blocks.SHROOMLIGHT);
		c.box(20,-55,79,24,-55,83,Blocks.POLISHED_BLACKSTONE);
		c.put(22,-55,81,Blocks.CHISELED_POLISHED_BLACKSTONE);
	}

	private static void threshold(KingdomCanvas c) {
		// Line the dogleg independently of the shaft. The vault joints meet at z=54/55.
		c.box(-6,-57,55,5,-44,77,Blocks.BEDROCK);
		c.box(4,-57,65,12,-44,77,Blocks.BEDROCK);
		c.box(-5,-56,55,4,-45,76,Blocks.TUFF_BRICKS);
		c.box(4,-56,66,12,-45,76,Blocks.TUFF_BRICKS);
		c.box(-4,-54,55,3,-46,75,Blocks.AIR);
		c.box(3,-54,67,13,-46,75,Blocks.AIR);
		c.box(12,-54,77,12,-44,77,Blocks.TUFF_BRICKS);
		c.box(12,-44,65,12,-44,76,Blocks.TUFF_BRICKS);
		c.box(-4,-55,55,3,-55,75,Blocks.POLISHED_BLACKSTONE_BRICKS);
		c.box(3,-55,67,13,-55,75,Blocks.POLISHED_BLACKSTONE_BRICKS);
		c.box(-2,-55,55,2,-55,73,Blocks.POLISHED_ANDESITE);
		c.box(2,-55,69,19,-55,73,Blocks.POLISHED_ANDESITE);
		c.box(0,-55,55,0,-55,71,Blocks.GOLD_BLOCK);
		c.box(1,-55,71,17,-55,71,Blocks.CUT_COPPER.waxed().unaffected());
		c.box(17,-55,72,17,-55,75,Blocks.CUT_COPPER.waxed().unaffected());
		for (int z : new int[]{56,61,66}) arch(new KingdomLot(c,0,z,0));
		for (int x : new int[]{4,10}) arch(new KingdomLot(c,x,71,1));
		// A broken solar disc facing the last stair, glimpsed through the return arch.
		for (int u=-3;u<=3;u++) for (int h=-3;h<=3;h++) {
			int r=u*u+h*h;
			if (r>10) continue;
			c.put(-5,h-50,71+u,r>=8 ? Blocks.POLISHED_BLACKSTONE :
					u==0 || h==0 ? Blocks.OCHRE_FROGLIGHT : Blocks.GILDED_BLACKSTONE);
			if (r<8) c.put(-4,h-50,71+u,Blocks.COPPER_GRATE.waxed().exposed());
		}
		for (int x : new int[]{7,12}) for (int z : new int[]{67,75}) {
			c.box(x,-54,z,x,-46,z,Blocks.POLISHED_TUFF);
			c.put(x,-52,z,Blocks.CHISELED_TUFF_BRICKS);
			c.put(x,-47,z,Blocks.CHISELED_TUFF_BRICKS);
			c.put(x,-49,z,Blocks.SHROOMLIGHT);
		}
		for (int s : CrownLandmarks.SIDES) {
			c.box(2*s,-53,75,2*s,-47,75,Blocks.POLISHED_DEEPSLATE);
			c.put(2*s,-50,75,Blocks.SHROOMLIGHT);
			c.box(2*s,-51,74,2*s,-49,74,Blocks.COPPER_GRATE.waxed().exposed());
		}
	}

	private static void arch(KingdomLot p) {
		for (int s : CrownLandmarks.SIDES) {
			p.box(3*s,-54,0,3*s,-46,0,Blocks.DEEPSLATE_BRICKS);
			p.put(3*s,-54,0,Blocks.CHISELED_POLISHED_BLACKSTONE);
			p.put(3*s,-49,0,Blocks.GILDED_BLACKSTONE);
			p.corbel(2*s,-48,0,Blocks.DEEPSLATE_BRICK_STAIRS,s<0 ? Direction.WEST : Direction.EAST);
			p.put(2*s,-47,0,Blocks.DEEPSLATE_BRICKS);
			p.put(2*s,-46,0,Blocks.DEEPSLATE_BRICKS);
			p.corbel(s,-46,0,Blocks.DEEPSLATE_BRICK_STAIRS,s<0 ? Direction.WEST : Direction.EAST);
		}
		p.put(0,-45,0,Blocks.OCHRE_FROGLIGHT);
	}
}
