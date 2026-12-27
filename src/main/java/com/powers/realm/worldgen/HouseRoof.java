package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Street silhouettes follow local trades, from dyers' drying terraces to dockside hoists. */
final class HouseRoof {
	private HouseRoof() {}

	static void build(KingdomLot p, int w, int d, int y, int seed) {
		int colour=p.c.index;
		// The attic floor closes the house and ties the two long walls together.
		p.box(-w+1,y,-d+1,w-1,y,d-1,Blocks.SPRUCE_PLANKS);
		if (colour==1 && seed%4!=0) {
			KingdomBuildings.flight(p,w,y-6);
			terrace(p,w,d,y);
		} else {
			if (colour==2 || colour==3 && seed%2==1) hip(p,w,d,y);
			else gable(p,w,d,y,seed);
			for (int x=-w+2; x<=w-2; x+=5) {
				for (int z=-d+2; z<=d-2; z+=5) p.put(x,y,z,p.c.lamp);
			}
		}
		chimney(p,w,d,y,colour);
	}

	private static void terrace(KingdomLot p, int w, int d, int y) {
		// Pale coping, orange pilasters and a striped, open-sided shade pavilion.
		for (int side=0; side<4; side++) {
			int width=side%2==0 ? w : d;
			KingdomLot edge=p.at(0,0,side).at(0,side%2==0 ? d : w,0);
			edge.box(-width,y+1,0,width,y+1,0,Blocks.SMOOTH_QUARTZ);
			edge.box(-width,y+1,1,width,y+1,1,Blocks.SANDSTONE_SLAB);
			for (int x=-width; x<=width; x++) {
				if (x!=width && x!=-width && x%4!=0) continue;
				edge.put(x,y+1,0,p.c.accent);
				edge.put(x,y+2,0,Blocks.CHISELED_SANDSTONE);
				edge.put(x,y+3,0,Blocks.QUARTZ_SLAB);
			}
		}
		// Leave the west side free for the last stair and a two-block landing.
		KingdomLot shade=p.at(1,1,0);
		for (int s=-1; s<=1; s+=2) {
			shade.box(2*s,y+1,-2,2*s,y+4,-2,Blocks.OAK_FENCE);
			shade.box(2*s,y+1,2,2*s,y+4,2,Blocks.OAK_FENCE);
			shade.box(2*s,y+4,-2,2*s,y+4,2,Blocks.OAK_PLANKS);
		}
		for (int z=-2; z<=2; z++) {
			Block b=z%2==0 ? p.cloth() : Blocks.WOOL.white();
			shade.box(-1,y+6,z,1,y+6,z,b);
			for (int s=-1; s<=1; s+=2) shade.box(2*s,y+5,z,3*s,y+5,z,b);
		}
		shade.put(0,y+5,0,p.c.lamp);
		shade.box(-1,y+1,-2,1,y+1,-2,Blocks.OAK_PLANKS);
		shade.put(1,y+2,-2,HouseFront.pot(1));
	}

	private static void hip(KingdomLot p, int w, int d, int y) {
		boolean garden=p.c.index==3;
		Block edge=garden ? Blocks.DARK_OAK_STAIRS : Blocks.SPRUCE_STAIRS;
		Block fill=garden ? Blocks.DARK_PRISMARINE : Blocks.HAY_BLOCK;
		int height=Math.min(w,d)+1;
		for (int i=0; i<=height; i++) {
			int a=w+1-i, b=d+1-i, h=y+i;
			if (i==height) {
				p.box(-a,h,-b,a,h,b,p.c.timber);
				p.box(-a,h+1,-b,a,h+1,b,p.c.roof);
				break;
			}
			for (int s=-1; s<=1; s+=2) {
				p.box(-a,h,b*s,a,h,b*s,fill);
				p.box(a*s,h,-b,a*s,h,b,fill);
				for (int x=-a; x<=a; x++) {
					Block stair=i==0 || Math.abs(x)==a ? edge : p.tiles();
					p.stair(x,h+1,b*s,stair,s>0 ? Direction.NORTH : Direction.SOUTH);
				}
				for (int z=1-b; z<b; z++)
					p.stair(a*s,h+1,z,i==0 ? edge : p.tiles(),s>0 ? Direction.WEST : Direction.EAST);
			}
		}
		// A projecting hayloft interrupts the long slope.
		p.box(-2,y+1,d-3,2,y+3,d,HouseFront.frame(p.c.index));
		p.box(-1,y+1,d,1,y+2,d,Blocks.GLASS);
		p.put(0,y+2,d,p.c.lamp);
		for (int x=-2; x<=2; x++) {
			int h=y+5-Math.abs(x);
			p.box(x,y+3,d-2,x,h,d,p.c.timber);
			if (x==0) p.box(x,h,d-2,x,h,d+1,p.c.roof);
			else for (int z=d-2; z<=d+1; z++) p.stair(x,h,z,edge,x<0 ? Direction.EAST : Direction.WEST);
		}
	}

	private static int rise(int i, int colour) {
		return switch (colour) {
			case 0 -> i+Math.max(0,i-2)/2;
			case 4 -> i+Math.min(3,i);
			case 6 -> i==0 ? 1 : i;
			default -> i;
		};
	}

	private static void gable(KingdomLot p, int w, int d, int y, int seed) {
		int colour=p.c.index;
		Block frame=HouseFront.frame(colour);
		Block panel=HouseFront.panel(colour,seed+1);
		Block verge=switch (colour) {
			case 0 -> Blocks.DARK_OAK_STAIRS;
			case 4 -> Blocks.QUARTZ_STAIRS;
			case 6 -> Blocks.CHERRY_STAIRS;
			default -> Blocks.SPRUCE_STAIRS;
		};
		int prev=y-1;
		for (int i=0; i<=w+1; i++) {
			int h=y+rise(i,colour), a=w+1-i;
			for (int s=-1; s<=1; s+=2) {
				int end=s*d;
				if (i>0) {
					int bottom=i==1 ? y+1 : prev+1;
					p.box(-a,bottom,end,a,h,end,panel);
					p.box(0,bottom,end,0,h,end,frame);
				}
				int x=s*a;
				if (a==0 && s>0 || !p.near(x,-d-1,x,d+1)) continue;
				p.box(x,Math.min(prev+1,h),-d-1,x,h,d+1,p.c.roof);
				for (int z=-d-1; z<=d+1; z++) {
					boolean edge=Math.abs(z)==d+1;
					boolean rib=colour==0 && z%4==0;
					if (edge || rib) p.box(x,Math.min(prev+1,h),z,x,h,z,frame);
					if (edge && colour==5) {
						p.box(x,h+1,z,x,h+2,z,Blocks.STONE_BRICKS);
						p.put(x,h+3,z,Blocks.SMOOTH_STONE_SLAB);
					} else if (a==0) {
						p.put(x,h+1,z,frame);
						if (edge) p.put(x,h+2,z,Blocks.LANTERN);
						else p.put(x,h+2,z,Blocks.DARK_OAK_SLAB);
					} else {
						p.stair(x,h+1,z,edge || rib ? verge : p.tiles(),s<0 ? Direction.EAST : Direction.WEST);
					}
				}
			}
			prev=h;
		}
		for (int s=-1; s<=1; s+=2) {
			KingdomLot face=p.at(0,d*s,s<0 ? 2 : 0);
			face.box(-w+1,y+1,1,w-1,y+1,1,frame);
			for (int a=-1; a<=1; a+=2) {
				face.box(a,y+1,0,a,y+3,0,Blocks.GLASS);
				face.put(a,y+3,0,p.c.glass);
				face.put(2*a,y+2,1,frame);
				face.stair(2*a,y+3,1,verge,a<0 ? Direction.EAST : Direction.WEST);
				face.put(a,y+2,1,HouseFront.pot(colour));
			}
			face.box(-1,y+4,1,1,y+4,1,frame);
			face.put(0,y+3,1,p.c.lamp);
			face.put(0,y+2,1,frame);
			if (colour==4) {
				face.box(0,y+6,0,0,y+6,1,Blocks.SPRUCE_LOG);
				face.box(0,y+4,1,0,y+5,1,Blocks.IRON_CHAIN);
			}
		}
		if (colour==4) {
			p.put(0,y+6,d+2,Blocks.SPRUCE_LOG);
			p.box(0,y+3,d+2,0,y+5,d+2,Blocks.IRON_CHAIN);
			p.put(0,y+2,d+2,p.c.lamp);
		}
	}

	private static void chimney(KingdomLot p, int w, int d, int y, int colour) {
		int x=w-2, z=1-d, h=y+(colour==4 ? 10 : 7);
		Block brick=colour==5 ? Blocks.STONE_BRICKS : Blocks.BRICKS;
		p.box(x,1,z,x+1,h,z,brick);
		p.box(x,h-2,z,x+1,h-2,z,Blocks.STONE_BRICKS);
		p.box(x,h+1,z,x+1,h+1,z,Blocks.POLISHED_ANDESITE);
		p.put(x,h+2,z,Blocks.FLOWER_POT);
		p.put(x+1,h+2,z,Blocks.FLOWER_POT);
	}
}
