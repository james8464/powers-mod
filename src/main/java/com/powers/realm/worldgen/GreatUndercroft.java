package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The binders enter beneath the steps. Daylight reaches the work tables through tall
 * lancets. Four galleries of presses and finished volumes support the reading floor. */
final class GreatUndercroft {
	private GreatUndercroft() {}

	private static final int[] SIDES=CrownLandmarks.SIDES;
	private static final Block IVORY=Blocks.SMOOTH_QUARTZ, GREY=Blocks.POLISHED_ANDESITE;
	private static final Block STONE=Blocks.STONE_BRICKS, PALE=Blocks.POLISHED_DIORITE;
	private static final Block GOLD=Blocks.CUT_COPPER.waxed().unaffected(), WOOD=Blocks.STRIPPED_DARK_OAK_WOOD;
	private static final Block HONEY=Blocks.OCHRE_FROGLIGHT, GLINT=Blocks.PEARLESCENT_FROGLIGHT;
	private static final Block[] LENS={Blocks.STAINED_GLASS.red(),Blocks.STAINED_GLASS.orange(),
			Blocks.STAINED_GLASS.yellow(),Blocks.STAINED_GLASS.lime(),Blocks.STAINED_GLASS.lightBlue(),
			Blocks.STAINED_GLASS.blue(),Blocks.STAINED_GLASS.purple()};

	static void paint(KingdomCanvas c) {
		c.box(-54,-25,-54,54,-25,54,Blocks.SMOOTH_STONE);
		c.box(-54,-24,-54,54,-24,54,Blocks.AIR);
		c.box(-54,-1,-54,54,-1,54,Blocks.POLISHED_CALCITE_BRICKS);
		coffers(c);
		for (int turn=0;turn<4;turn++) {
			var p=new KingdomLot(c,0,0,turn);
			if (p.near(-54,49,54,54)) face(p,turn);
			if (p.near(-39,21,39,47)) stacks(p,turn);
			if (p.near(-19,6,19,19)) bindery(p,turn);
		}
		if (!c.near(-45,-45,45,45)) return;
		for (int x=-36;x<=36;x+=18) for (int z=-36;z<=36;z+=18) {
			if (x==0 && z==0 || !c.near(x-9,z-9,x+9,z+9)) continue;
			column(new KingdomLot(c,x,z,0));
		}
		// A brass course of open pages joins the four work rooms.
		for (int d : new int[]{-4,4}) {
			c.box(d,-25,-49,d,-25,49,PALE);
			c.box(-49,-25,d,49,-25,d,PALE);
		}
		if (c.near(-8,-8,8,8)) desk(c);
	}

	private static void coffers(KingdomCanvas c) {
		// Carry the arch crowns out to the perimeter piers. The central crossing
		// hangs from its own closed frame so the catalogue desk can remain open.
		for (int i=-36;i<=36;i+=18) {
			c.box(-49,-2,i,49,-2,i,WOOD);
			c.box(i,-2,-49,i,-2,49,WOOD);
			for (int k : SIDES) {
				c.box(45*k,-25,i-1,48*k,-25,i+1,PALE);
				c.box(i-1,-25,45*k,i+1,-25,48*k,PALE);
				c.put(46*k,-25,i,GOLD);
				c.put(i,-25,46*k,GOLD);
			}
		}
		for (int i=-45;i<=45;i+=18) for (int k=-45;k<=45;k+=18) {
			if (!c.near(i-5,k-5,i+5,k+5)) continue;
			var p=new KingdomLot(c,i,k,0);
			for (int face=0;face<4;face++) {
				var edge=p.at(0,0,face);
				edge.box(-5,-1,5,5,-1,5,PALE);
				edge.box(-1,-2,1,1,-2,1,WOOD);
				edge.put(0,-3,1,GOLD);
			}
			p.put(0,-2,0,GOLD);
			p.put(0,-3,0,GLINT);
			p.put(0,-4,0,Blocks.QUARTZ_SLAB);
		}
		for (int s : SIDES) {
			c.box(-9,-4,9*s,9,-2,9*s,WOOD);
			c.box(9*s,-4,-9,9*s,-2,9,WOOD);
			c.put(0,-4,9*s,GOLD);
			c.put(9*s,-4,0,GOLD);
		}
	}

	private static void face(KingdomLot p,int turn) {
		p.box(-51,-24,50,51,-22,51,GREY);
		p.box(-51,-21,50,51,-3,50,STONE);
		p.box(-52,-2,50,52,-2,54,PALE);
		p.box(-51,-3,51,51,-3,52,Blocks.QUARTZ_BRICKS);
		for (int s : SIDES) {
			p.box(51*s,-24,50,54*s,-3,54,STONE);
			p.box(53*s,-21,54,53*s,-3,54,Blocks.QUARTZ_PILLAR);
			p.box(52*s,-23,53,52*s,-21,54,PALE);
			p.put(52*s,-5,54,GLINT);
			p.box(49*s,-21,50,50*s,-4,50,PALE);
		}
		for (int x=-48;x<=48;x+=6) {
			if (p.near(x-2,50,x+2,54)) pier(p.at(x,50,0));
			if (x==48 || !p.near(x+1,50,x+5,54)) continue;
			int u=x+3;
			var bay=p.at(u,50,0);
			if (turn==0 && Math.abs(u)==15) service(bay);
			else if (turn==0 && Math.abs(u)<10) bay.box(-2,-21,0,2,-5,0,Blocks.POLISHED_TUFF);
			else lancet(bay,Math.floorMod((x+48)/6+turn*3,7));
		}
	}

	private static void pier(KingdomLot p) {
		p.box(-1,-24,1,1,-22,4,GREY);
		p.box(-1,-21,1,1,-20,3,PALE);
		p.box(0,-19,1,0,-6,2,IVORY);
		p.box(0,-19,3,0,-6,3,Blocks.QUARTZ_PILLAR);
		p.box(-1,-5,1,1,-4,3,Blocks.QUARTZ_BRICKS);
		p.box(-1,-3,2,1,-3,4,IVORY);
		p.put(0,-4,4,Blocks.CHISELED_QUARTZ_BLOCK);
		p.stair(0,-21,4,Blocks.POLISHED_DIORITE_STAIRS,Direction.NORTH);
		for (int s : SIDES) {
			p.stair(s,-19,3,Blocks.QUARTZ_STAIRS,s<0 ? Direction.EAST : Direction.WEST);
			p.corbel(s,-6,3,Blocks.QUARTZ_STAIRS,s<0 ? Direction.EAST : Direction.WEST);
		}
	}

	private static void lancet(KingdomLot p,int hue) {
		for (int x=-2;x<=2;x++) {
			int d=Math.abs(x), top=-5-d, foot=-21+d/2;
			p.box(x,foot,0,x,top,0,LENS[hue]);
			p.put(x,foot-1,1,Blocks.QUARTZ_SLAB);
			p.put(x,top+1,1,IVORY);
			if (d==0) {
				p.put(x,top+2,1,GLINT);
				p.box(0,-14,0,0,-12,0,Blocks.GLASS);
				p.put(x,-13,1,GOLD);
			} else {
				p.corbel(x,top,1,Blocks.QUARTZ_STAIRS,x<0 ? Direction.WEST : Direction.EAST);
				if (d==1) p.put(x,-13,0,Blocks.GLASS);
			}
			// Recess light behind the border, leaving the coloured glass transparent.
			if (d==2) {
				p.box(x,foot,-1,x,top,-1,Blocks.POLISHED_CALCITE_BRICKS);
				for (int y=-18;y<=-8;y+=5) p.put(x,y,-1,GLINT);
			}
		}
		for (int x=-2;x<=2;x++) p.across(x,-16,1,Blocks.IRON_BARS);
	}

	private static void service(KingdomLot p) {
		p.box(-1,-24,0,1,-18,1,Blocks.AIR);
		p.box(-1,-25,-4,1,-25,4,Blocks.SMOOTH_STONE);
		for (int s : SIDES) {
			p.box(2*s,-24,1,2*s,-18,2,Blocks.QUARTZ_PILLAR);
			p.corbel(s,-18,1,Blocks.QUARTZ_STAIRS,s<0 ? Direction.WEST : Direction.EAST);
		}
		p.box(-2,-17,1,2,-17,2,IVORY);
		p.box(-1,-15,0,1,-7,0,Blocks.STAINED_GLASS.yellow());
		p.put(0,-6,0,GLINT);
		p.put(0,-17,3,GOLD);
		p.hanging(0,-18,3);
	}

	private static void column(KingdomLot p) {
		p.box(-2,-24,-2,2,-23,2,STONE);
		p.box(-1,-22,-1,1,-6,1,Blocks.POLISHED_CALCITE_BRICKS);
		p.box(-2,-5,-2,2,-4,2,Blocks.QUARTZ_BRICKS);
		p.box(-2,-3,-2,2,-2,2,PALE);
		for (int i=0;i<4;i++) {
			var face=p.at(0,0,i);
			face.box(0,-22,2,0,-6,2,Blocks.QUARTZ_PILLAR);
			face.put(0,-20,2,HONEY);
			face.put(0,-19,2,GOLD);
			for (int v=3;v<=9;v++) {
				int y=-3-(9-v)*(9-v)/5;
				face.box(0,y,v,0,-2,v,Blocks.POLISHED_ANDESITE);
				face.corbel(0,y-1,v,Blocks.STONE_BRICK_STAIRS,Direction.NORTH);
			}
		}
	}

	private static void stacks(KingdomLot p,int turn) {
		for (int x=-27;x<=27;x+=18) {
			if (turn%2!=0 && Math.abs(x)>9) continue;
			var shelf=p.at(x,31,0);
			if (!shelf.near(-6,-9,6,13)) continue;
			shelf.box(-5,-25,-7,5,-25,11,Blocks.SPRUCE_PLANKS);
			for (int v : new int[]{-6,0,6}) {
				shelf.box(-4,-24,v,4,-19,v,Blocks.BOOKSHELF);
				for (int u : new int[]{-5,0,5}) shelf.box(u,-24,v,u,-18,v,WOOD);
				shelf.box(-5,-18,v,5,-18,v,Blocks.DARK_OAK_SLAB);
				shelf.put(0,-17,v,Blocks.LANTERN);
			}
			shelf.box(-4,-24,10,4,-24,10,Blocks.STRIPPED_OAK_WOOD);
			shelf.workstation(-2,-24,10,turn%2==0 ? Blocks.LECTERN : Blocks.CARTOGRAPHY_TABLE);
			shelf.put(3,-23,10,Blocks.LANTERN);
			for (int u : new int[]{-3,0,3}) shelf.stair(u,-24,12,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
		}
	}

	private static void bindery(KingdomLot p,int turn) {
		p.box(-5,-25,8,5,-25,14,Blocks.DARK_OAK_PLANKS);
		p.box(-4,-24,10,4,-24,11,Blocks.STRIPPED_SPRUCE_WOOD);
		p.put(0,-23,10,Blocks.LANTERN);
		p.workstation(-2,-24,11,turn%2==0 ? Blocks.LOOM : Blocks.CARTOGRAPHY_TABLE);
		p.workstation(2,-24,11,turn%2==0 ? Blocks.LECTERN : Blocks.CRAFTING_TABLE);
		p.box(5,-24,9,5,-23,10,Blocks.BARREL);
		p.box(-5,-24,9,-5,-23,10,Blocks.BOOKSHELF);
		for (int x : new int[]{-4,4}) {
			p.box(x,-15,11,x,-2,11,Blocks.IRON_CHAIN);
			p.hanging(x,-16,11);
		}
	}

	private static void desk(KingdomCanvas c) {
		c.box(-3,-25,-3,3,-25,3,Blocks.POLISHED_TUFF);
		for (int face=0;face<4;face++) {
			var p=new KingdomLot(c,0,0,face);
			p.box(-3,-24,3,3,-24,3,WOOD);
			p.workstation(0,-24,3,Blocks.LECTERN);
			p.put(3,-23,3,Blocks.LANTERN);
			p.box(0,-12,1,0,-10,1,Blocks.STAINED_GLASS.orange());
			p.box(0,-9,1,0,-9,2,GOLD);
		}
		c.box(0,-9,0,0,-2,0,Blocks.IRON_CHAIN);
		c.box(0,-12,0,0,-10,0,HONEY);
		c.put(0,-13,0,GOLD);
	}

	static void memorial(KingdomLot p) {
		// The archivist's empty chair, with the lectern facing the stair.
		p.box(-3,0,-3,3,0,3,PALE);
		p.box(-2,1,-2,2,1,2,Blocks.QUARTZ_BRICKS);
		for (int x=-2;x<=2;x++) p.stair(x,1,3,Blocks.QUARTZ_STAIRS,Direction.NORTH);
		p.box(-1,2,-1,1,6,-1,Blocks.CHISELED_QUARTZ_BLOCK);
		p.box(0,3,0,0,5,0,GOLD);
		p.box(-1,2,0,1,2,1,Blocks.SMOOTH_QUARTZ);
		p.put(0,7,-1,GLINT);
		p.put(0,8,-1,Blocks.QUARTZ_SLAB);
		for (int s : SIDES) {
			p.box(s,3,1,s,3,1,Blocks.QUARTZ_SLAB);
			p.put(s*2,2,-2,Blocks.POTTED_POPPY);
		}
		p.at(-2,0,3).workstation(0,2,0,Blocks.LECTERN);
	}
}
