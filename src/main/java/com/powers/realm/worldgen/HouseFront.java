package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Street bays are arranged around a through door. The projecting joinery sits outside the plaster,
 * leaving two blocks for a showcase, an arcade or an upstairs gallery. */
final class HouseFront {
	private HouseFront() {}

	static Block pot(int colour) {
		return switch (colour) {
			case 0 -> Blocks.POTTED_POPPY;
			case 1 -> Blocks.POTTED_ORANGE_TULIP;
			case 2 -> Blocks.POTTED_DANDELION;
			case 3 -> Blocks.POTTED_FERN;
			case 4 -> Blocks.POTTED_BLUE_ORCHID;
			case 5 -> Blocks.POTTED_CORNFLOWER;
			default -> Blocks.POTTED_ALLIUM;
		};
	}

	static void wall(KingdomLot p, int w, int y, int side, int seed, boolean overhang) {
		HouseStyle m=HouseStyle.of(p);
		boolean street=side==0;
		p.box(-w,y+1,0,w,y+5,0,y==0 ? m.lower() : m.upper());
		p.box(-w,y+1,0,w,y+1,0,y==0 ? m.foot() : m.timber());
		p.box(-w,y+6,0,w,y+6,0,m.post());
		if (overhang) {
			p.box(-w,y+6,1,w,y+6,1,m.timber());
			if (p.c.index==3) {
				p.box(-w,y+6,1,-w+2,y+6,1,Blocks.OAK_LEAVES);
				p.box(w-1,y+6,1,w,y+6,1,Blocks.AZALEA_LEAVES);
			}
			for (int x=-w; x<=w; x+=2) p.corbel(x,y+5,1,m.stair(),Direction.NORTH);
		}
		if (!street) {
			// Light the stair landing with a tall paired window, keep a solid flue wall behind the hearth.
			int count=Math.max(2,(2*w+2)/5);
			for (int i=0; i<count; i++) {
				int start=-w+2*w*i/count, end=-w+2*w*(i+1)/count;
				pier(p,start,y,m);
				if (side==2 && i==0 || side==3 && i==count-1 && y==0 || side==1 && i>0 && (seed+i)%4==0) {
					infill(p,start+1,end-1,y,seed+side,m);
				} else recess(p,start+1,end-1,y,seed+side+i,m);
			}
			pier(p,w,y,m);
			return;
		}
		int door=w<5 || seed%3==0 ? 0 : (seed%2==0 ? 1 : -1);
		int left=door-2, right=door+2;
		pier(p,-w,y,m);
		pier(p,w,y,m);
		pier(p,left,y,m);
		pier(p,right,y,m);
		bay(p,-w+1,left-1,y,seed,m);
		bay(p,right+1,w-1,y,seed+2,m);
		threshold(p.at(door,0,0),y,m);
		if (y>0) {
			balcony(p,w,y,seed,m);
		} else if (p.c.index==1 || p.c.index==2) {
			arcade(p,w,seed,m);
		} else {
			canopy(p.at(door,0,0),seed,m);
		}
	}

	// The kitchen flue and cupboard wall have no glazing. Weathering rises from
	// the plinth, pulling the stone courses from the WorldEdit wash towards the corner.
	private static void infill(KingdomLot p,int a,int b,int y,int seed,HouseStyle m) {
		if (!p.near(a,0,b,1)) return;
		Block face=switch(p.c.index) {
			case 0 -> Blocks.GRANITE;
			case 1 -> Blocks.CUT_SANDSTONE;
			case 2 -> Blocks.SANDSTONE;
			case 3 -> Blocks.STRIPPED_SPRUCE_WOOD;
			case 4 -> Blocks.CALCITE;
			case 5 -> Blocks.POLISHED_TUFF;
			default -> Blocks.DARK_OAK_PLANKS;
		};
		for(int x=a;x<=b;x++) {
			int edge=StoneAtlas.tone(seed+x,15+y*3,seed);
			p.put(x,y+1,1,y==0 ? m.foot() : m.post());
			if (y==0) {
				p.box(x,2,0,x,Math.clamp(5-edge,2,4),0,face);
				p.stair(x,2,1,m.stair(),Direction.NORTH);
			} else {
				int brace=y+2+3*(x-a)/Math.max(1,b-a);
				p.put(x,brace,0,m.post());
				if(x<b) p.put(x,brace+1,0,m.post());
			}
		}
		if(y==0 && b>a) {
			p.box(a,4,1,b,4,1,m.slab());
			p.shutter(b,3,1,m.screen());
		}
	}

	private static void pier(KingdomLot p, int x, int y, HouseStyle m) {
		// Flush posts keep infill visible at a glancing angle. Only caps and plinths project.
		p.box(x,y+1,0,x,y+5,0,m.post());
		p.put(x,y+1,1,y==0 ? m.foot() : m.post());
		p.stair(x,y+2,1,m.stair(),Direction.NORTH);
		p.corbel(x,y+5,1,m.stair(),Direction.NORTH);
	}

	private static void recess(KingdomLot p, int a, int b, int y, int seed, HouseStyle m) {
		int left=a+(b-a>=3 ? 1 : 0), right=b-(b-a>=3 ? 1 : 0);
		for (int x=a; x<=b; x++) {
			if (x<left || x>right) {
				for (int h=2; h<=4; h++) p.shutter(x,y+h,1,m.screen());
				continue;
			}
			p.across(x,y+2,0,Blocks.GLASS_PANE);
			p.across(x,y+3,0,Blocks.GLASS_PANE);
			p.across(x,y+4,0,m.transom());
			p.corbel(x,y+1,1,m.stair(),Direction.NORTH);
		}
		if (right-left>=1) {
			switch(p.c.index) {
				case 0,5 -> {
					p.corbel(left,y+4,1,m.stair(),Direction.WEST);
					p.corbel(right,y+4,1,m.stair(),Direction.EAST);
					if (p.c.index==5 && right-left==2) p.across(left+1,y+4,1,Blocks.IRON_BARS);
				}
				case 1,2 -> {
					p.box(left,y+4,1,right,y+4,1,m.slab());
					if (seed%2==0) p.put(right,y+1,1,Blocks.CHISELED_SANDSTONE);
				}
				case 4 -> {
					for(int x=left;x<=right;x++) p.stair(x,y+4,1,m.tile(),Direction.NORTH);
					if ((seed&1)==0) p.put(left,y+1,1,Blocks.CUT_COPPER.waxed().weathered());
				}
				case 6 -> {
					for(int x=left;x<=right;x++) p.across(x,y+2,0,Blocks.STAINED_GLASS_PANE.white());
					p.box(left,y+4,1,right,y+4,1,Blocks.CHERRY_SLAB);
				}
			}
		}
		if (seed%3==0) p.put(left,y+2,1,pot(p.c.index));
		if (seed%4==1 && (p.c.index==3 || p.c.index==6)) {
			p.box(a,y+5,1,b,y+5,1,p.c.index==3 ? Blocks.OAK_LEAVES : Blocks.CHERRY_LEAVES);
			p.box(a,y+3,1,a,y+4,1,Blocks.FLOWERING_AZALEA_LEAVES);
		}
	}

	private static void bay(KingdomLot p, int a, int b, int y, int seed, HouseStyle m) {
		if (a>b) return;
		if (b-a>=5) {
			int middle=(a+b)/2;
			pier(p,middle,y,m);
			bay(p,a,middle-1,y,seed,m);
			bay(p,middle+1,b,y,seed+1,m);
		} else if (y>0 && b>a && (seed%2==0 ? a>2 : b< -2)) {
			oriel(p,a,b,y,m);
		} else if (y==0 && b>a && seed%3!=0) {
			counter(p,a,b,m);
		} else {
			recess(p,a,b,y,seed,m);
		}
	}

	private static void oriel(KingdomLot p, int a, int b, int y, HouseStyle m) {
		// The window stands a block outside the room, supported by paired brackets.
		p.box(a,y+1,0,b,y+1,1,m.timber());
		p.box(a,y+2,0,b,y+4,0,Blocks.AIR);
		for (int x=a; x<=b; x++) {
			p.corbel(x,y,2,m.stair(),Direction.NORTH);
			p.shutter(x,y+1,2,m.screen());
			p.across(x,y+2,1,Blocks.GLASS_PANE);
			p.across(x,y+3,1,Blocks.GLASS_PANE);
			p.across(x,y+4,1,m.transom());
			p.stair(x,y+5,2,m.tile(),Direction.NORTH);
		}
		p.box(a-1,y+1,1,a-1,y+4,1,m.post());
		p.box(b+1,y+1,1,b+1,y+4,1,m.post());
		p.box(a,y+5,1,b,y+5,1,m.post());
		p.put(b,y+2,0,pot(p.c.index));
	}

	private static void counter(KingdomLot p, int a, int b, HouseStyle m) {
		p.box(a,1,0,b,1,1,m.timber());
		p.box(a,2,0,b,3,0,Blocks.AIR);
		p.box(a,4,1,b,4,1,m.timber());
		for (int x=a; x<=b; x++) {
			p.across(x,4,0,m.transom());
			p.shutter(x,1,2,m.screen());
			if (p.c.index!=1 && p.c.index!=2) p.stair(x,4,2,m.tile(),Direction.NORTH);
		}
		p.put(a,2,1,Blocks.LANTERN);
		if (p.c.index==3 || p.c.index==6) {
			p.put(b,2,1,pot(p.c.index));
		} else if (p.c.index==0) {
			p.workstation(b,2,1,Blocks.GRINDSTONE);
		} else if (p.c.index==2) {
			p.put(b,2,1,Blocks.CAKE);
		} else {
			p.workstation(b,1,1,p.c.index==1 ? Blocks.LOOM : p.c.index==4 ? Blocks.BARREL : Blocks.CARTOGRAPHY_TABLE);
		}
	}

	private static void threshold(KingdomLot p, int y, HouseStyle m) {
		p.box(-1,y+1,0,1,y+3,0,Blocks.AIR);
		for (int x=-1; x<=1; x++) p.across(x,y+4,0,m.transom());
		p.box(-1,y+5,0,1,y+5,0,m.post());
		p.corbel(-1,y+3,0,m.stair(),Direction.WEST);
		p.corbel(1,y+3,0,m.stair(),Direction.EAST);
		p.put(0,y+5,1,m.timber());
	}

	private static void balcony(KingdomLot p, int w, int y, int seed, HouseStyle m) {
		int a=seed%2==0 ? -w+1 : -2;
		int b=seed%2==0 ? 2 : w-1;
		p.box(a,y,1,b,y,1,m.post());
		for (int x=a; x<=b; x++) {
			p.corbel(x,y,2,m.stair(),Direction.NORTH);
			if (x==a || x==b || x==0) {
				p.put(x,y+1,2,m.timber());
				p.corbel(x,y-1,2,m.stair(),Direction.NORTH);
			} else p.across(x,y+1,2,p.c.index==5 ? Blocks.IRON_BARS : Blocks.SPRUCE_FENCE);
		}
		p.put(a,y+2,2,pot(p.c.index));
		p.put(b,y+2,2,Blocks.LANTERN);
		if (p.c.index==3 || p.c.index==6) {
			p.box(a,y+1,2,a+1,y+1,2,Blocks.FLOWERING_AZALEA_LEAVES);
			p.put(a,y+2,2,Blocks.AZALEA_LEAVES);
			p.box(a,y-1,2,a,y,2,Blocks.OAK_LEAVES);
		}
		// The gallery and the matching trade floor share an independent canopy.
		// Narrow balconies retain an open view across the road.
		if (b-a<5 || (seed+y/6)%3==1) return;
		switch (p.c.index) {
			case 0,5 -> {
				// Projecting king-post truss with two corner braces.
				p.box(a,y+5,1,b,y+5,2,m.post());
				p.box(0,y+4,2,0,y+5,2,m.timber());
				p.box(a+1,y+2,2,a+1,y+5,2,m.post());
				p.box(b-1,y+2,2,b-1,y+5,2,m.post());
				p.corbel(a+2,y+4,2,m.stair(),Direction.WEST);
				p.corbel(b-2,y+4,2,m.stair(),Direction.EAST);
				p.put(0,y+1,2,p.c.index==0 ? Blocks.STRIPPED_OAK_WOOD : Blocks.CHISELED_TUFF_BRICKS);
				if (p.c.index==0) {
					p.box(a+1,y+2,2,a+1,y+3,2,Blocks.RED_NETHER_BRICKS);
					p.box(b-1,y+2,2,b-1,y+3,2,Blocks.RED_NETHER_BRICKS);
				}
			}
			case 1,2 -> {
				// A striped, scalloped sun shade set into the balcony lintel.
				for(int x=a;x<=b;x++) {
					Block dye=(x-a)%3==0 ? Blocks.WOOL.white() : p.cloth();
					p.box(x,y+5,1,x,y+5,2,dye);
					if ((x-a)%3!=0) p.put(x,y+4,2,dye);
				}
			}
			case 3,6 -> {
				p.box(a,y+1,2,a,y+5,2,m.post());
				p.box(a,y+5,1,a+3,y+5,2,m.timber());
				p.box(a+1,y+4,2,a+2,y+4,2,Blocks.FLOWERING_AZALEA_LEAVES);
				p.box(a,y+3,2,a+1,y+3,2,p.c.index==6 ? Blocks.CHERRY_LEAVES : Blocks.AZALEA_LEAVES);
				p.put(a+1,y+2,2,Blocks.FLOWERING_AZALEA_LEAVES);
			}
			case 4 -> {
				// A split signal flag, visible from the quay between the rails.
				p.box(a+1,y+5,1,b-1,y+5,2,m.post());
				p.box(a+1,y+3,2,a+2,y+4,2,Blocks.WOOL.white());
				p.box(a+2,y+3,2,a+3,y+4,2,p.cloth());
				p.put(a+1,y+2,2,Blocks.WOOL.white());
				p.put(a+3,y+2,2,p.cloth());
			}
		}
	}

	private static void arcade(KingdomLot p, int w, int seed, HouseStyle m) {
		for (int s=-1; s<=1; s+=2) {
			p.put(s*w,1,2,m.foot());
			p.box(s*w,2,2,s*w,4,2,p.c.index==1 ? Blocks.QUARTZ_PILLAR : m.post());
			p.corbel(s*(w-1),4,2,m.stair(),s<0 ? Direction.WEST : Direction.EAST);
		}
		p.box(-w,5,1,w,5,2,m.post());
		for (int x=-w; x<=w; x++) {
			if (seed%2==0) p.put(x,5,2,Math.abs(x)%3==0 ? p.cloth() : Blocks.WOOL.white());
			else p.stair(x,5,2,m.tile(),Direction.NORTH);
		}
	}

	private static void canopy(KingdomLot p, int seed, HouseStyle m) {
		if (p.c.index==5 || p.c.index==0) {
			p.box(-2,4,1,2,4,1,m.post());
			for (int x=-2; x<=2; x++) {
				int y=6-Math.abs(x);
				p.put(x,y,1,m.timber());
				if (x==0) p.put(x,y,2,m.roof());
				else p.stair(x,y,2,m.tile(),x<0 ? Direction.EAST : Direction.WEST);
			}
			p.hanging(0,3,1);
		} else {
			p.box(-2,5,1,2,5,1,m.post());
			p.box(-2,5,2,2,5,2,m.slab());
			for (int s=-1; s<=1; s+=2) p.corbel(s*2,4,2,m.stair(),Direction.NORTH);
			if (p.c.index==6) for (int x=-1;x<=1;x++) p.topSlab(x,4,2,Blocks.CHERRY_SLAB);
			else if (p.c.index==3) p.box(-1,5,2,1,5,2,Blocks.OAK_LEAVES);
			// The eaves can replace the top block with a corbel. Give this lantern its own bracket.
			int hook=seed%2==0 ? -1 : 1;
			p.put(hook,4,1,m.post());
			p.hanging(hook,3,1);
		}
	}
}
