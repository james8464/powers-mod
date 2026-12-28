package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The two halves of a guild share the first floor above the cart entrance.
 * Arms, cloth, grain, herbs, sails, charts and printed books each have their own work court. */
final class GuildCourt {
	private GuildCourt() {}

	static void build(KingdomLot p, int style) {
		var m=HouseStyle.of(p);
		int shift=p.c.index==1 || p.c.index==4 || p.c.index==6 ? 2 : -1;
		int high=p.c.index==3 || p.c.index==5 || p.c.index==0 ? 4 : 3;
		int z=-10+shift;
		HousePlan.SALTBOX.raise(p.at(-13,z,3),9,7,high,style+2);
		HousePlan.LOGGIA.raise(p.at(13,z,1),7,7,2,style+5);
		bridge(p.at(0,z,0),m,style);
		// The passage bends towards the loading yard. Keep a two-block strip around both leaves.
		for (int v=-23;v<=23;v++) {
			int u=Math.clamp((v-1)/3,0,3);
			if (!p.near(u-3,v,u+3,v)) continue;
			for (int i=-3;i<=3;i++) {
				int d=Math.abs(i);
				p.put(u+i,0,v,d==3 ? m.foot() : d==2 ? Blocks.COBBLESTONE :
						RealmLandscape.hash(u+i,v)%5==0 ? Blocks.GRAVEL : Blocks.PACKED_MUD);
			}
		}
		p.box(-6,0,z-1,6,0,z+1,m.foot());
		artisans(p.at(-12,12,3),m);
		if ((style&1)==0) {
			HousePlan.TWIN.raise(p.at(15,13,1),7,5,1,style+4);
			KingdomCourts.tree(p,17,2,style,3);
		} else {
			KingdomCourts.tree(p,15,15,style,6);
			KingdomCourts.stall(p.at(13,4,1),style);
			VillageFronts.bench(p.at(10,17,1));
		}
	}

	private static void bridge(KingdomLot p, HouseStyle m, int style) {
		if (!p.near(-6,-4,6,4)) return;
		p.box(-6,6,-3,6,6,3,m.timber());
		p.box(-6,7,-1,6,10,1,Blocks.AIR);
		for (int s : CrownLandmarks.SIDES) {
			var face=p.at(0,3*s,s==1 ? 0 : 2);
			face.box(-6,6,0,6,7,0,m.post());
			face.box(-6,11,0,6,11,0,m.post());
			for (int x=-6;x<=6;x++) {
				int a=Math.abs(x);
				if (a%5==0) {
					face.box(x,7,0,x,11,0,m.post());
					face.put(x,7,1,m.timber());
					face.corbel(x,10,1,m.stair(),Direction.NORTH);
				} else {
					if (p.c.index==0 || p.c.index==5 || p.c.index==4) {
						face.across(x,8,0,Blocks.GLASS_PANE);
						face.across(x,9,0,Blocks.GLASS_PANE);
					}
					face.across(x,10,0,m.transom());
					face.shutter(x,7,1,m.screen());
				}
				if (a>=4) {
					face.box(x,9-a,0,x,5,0,m.post());
					face.corbel(x,8-a,0,m.stair(),x<0 ? Direction.WEST : Direction.EAST);
				}
			}
			face.box(0,4,0,0,5,0,Blocks.IRON_CHAIN);
			face.hanging(0,3,0);
			for (int x : new int[]{-5,5}) {
				face.box(x,1,0,x,2,0,m.foot());
				face.box(x,3,0,x,5,0,m.post());
				face.box(x,7,-1,x,10,-1,m.post());
			}
		}
		for (int v=-4;v<=4;v++) {
			int y=12+(4-Math.abs(v))/(p.c.index==2 || p.c.index==1 ? 2 : 1);
			p.box(-5,y-1,v,5,y-1,v,m.roof());
			for (int x=-5;x<=5;x++) {
				if (v==0 || p.c.index==2 || p.c.index==1) p.put(x,y,v,m.ridge());
				else p.stair(x,y,v,m.tile(),v<0 ? Direction.SOUTH : Direction.NORTH);
			}
		}
		p.box(-5,11,-3,-5,11,3,m.post());
		p.box(5,11,-3,5,11,3,m.post());
		p.box(0,11,-3,0,11,3,m.post());
		p.hanging(0,10,0);
		for (int x=-3;x<=3;x++) {
			p.put(x,7,-2,style%2==0 ? Blocks.BOOKSHELF : m.timber());
			p.stair(x,7,2,m.stair(),Direction.SOUTH);
		}
		p.put(0,8,-2,HouseFront.pot(p.c.index));
		if (p.c.index==1 || p.c.index==2) {
			// Pleated blinds let the cloth guild shade the gallery in the afternoon.
			for(int x=-4;x<=4;x++) {
				int hem=Math.abs(x)==4 ? 7 : 9;
				p.box(x,hem,4,x,10,4,(x&1)==0 ? p.cloth() : Blocks.WOOL.white());
				p.put(x,11,4,m.timber());
			}
		} else {
			// A central bay over the lane doubles as the guild's shop window.
			p.box(-2,6,3,2,6,4,m.post());
			for(int s:CrownLandmarks.SIDES) {
				p.box(2*s,7,3,2*s,11,4,m.post());
				p.corbel(s*2,5,4,m.stair(),Direction.NORTH);
				p.box(s*2,12,1,s*2,12,4,m.timber());
			}
			p.box(-1,7,3,1,10,3,Blocks.AIR);
			for(int x=-1;x<=1;x++) {
				p.shutter(x,7,4,m.screen());
				p.across(x,8,4,Blocks.GLASS_PANE);
				p.across(x,9,4,Blocks.GLASS_PANE);
				p.across(x,10,4,m.transom());
				p.put(x,11,4,m.post());
				p.put(x,7,3,m.timber());
			}
			p.workstation(0,8,3,switch(p.c.index) {
				case 0 -> Blocks.ANVIL;
				case 3 -> Blocks.POTTED_OAK_SAPLING;
				case 4 -> Blocks.DEAD_BRAIN_CORAL_BLOCK;
				case 5 -> Blocks.CHISELED_COPPER.waxed().exposed();
				default -> Blocks.LECTERN;
			});
			for(int x=-3;x<=3;x++) {
				int h=15-Math.abs(x);
				p.box(x,h-1,1,x,h-1,4,m.post());
				for(int z=1;z<=4;z++) {
					if(x==0) p.put(x,h,z,m.ridge());
					else p.stair(x,h,z,m.tile(),x<0 ? Direction.EAST : Direction.WEST);
				}
			}
		}
	}

	/** An open-sided workshop. The long shaft spans the quenching floor, cloth frame,
	 * press or sail cutting table. Smaller fixtures fit between the staggered uprights. */
	static void artisans(KingdomLot p, HouseStyle m) {
		if (!p.near(-8,-8,8,7)) return;
		p.box(-7,0,-7,7,0,6,m.foot());
		p.box(-6,0,-6,6,0,5,p.c.index==0 ? Blocks.POLISHED_ANDESITE : Blocks.SPRUCE_PLANKS);
		p.box(-7,1,-7,7,7,-7,m.lower());
		p.box(-7,8,-7,7,8,-7,m.post());
		for (int x=-7;x<=7;x+=7) {
			for (int z=-7;z<=5;z+=6) {
				if (x==0 && z>=-1) continue;
				p.box(x,1,z,x,2,z,m.foot());
				p.box(x,3,z,x,8,z,m.post());
				for (int s:CrownLandmarks.SIDES) {
					p.corbel(x,7,z+s,m.stair(),s<0 ? Direction.SOUTH : Direction.NORTH);
					if (Math.abs(x+s)<7) p.corbel(x+s,7,z,m.stair(),x<0 ? Direction.WEST : Direction.EAST);
				}
			}
		}
		for (int z=-7;z<=5;z+=6) {
			p.box(-7,8,z,7,8,z,m.post());
			p.line(-7,8,z,0,12,z,m.timber());
			p.line(0,12,z,7,8,z,m.timber());
			p.box(0,8,z,0,12,z,m.post());
			p.hanging(0,7,z);
		}
		for (int s:CrownLandmarks.SIDES) {
			p.box(7*s,1,-6,7*s,2,-2,m.lower());
			p.box(7*s,8,-7,7*s,8,6,m.post());
			p.box(s,1,-6,6*s,1,-6,m.timber());
			p.box(s,4,-6,6*s,4,-6,m.slab());
			for (int x=2;x<=5;x++) {
				p.across(x*s,3,-7,Blocks.GLASS_PANE);
				p.across(x*s,4,-7,m.transom());
			}
			p.box(s*4,3,4,s*4,7,4,Blocks.IRON_CHAIN);
			p.box(s*4,8,4,s*4,8,5,m.post());
			p.put(s*4,2,4,p.c.index==0 ? Blocks.IRON_BLOCK : p.cloth());
			p.put(s*4,1,4,m.timber());
		}
		workingRoof(p,m);
		p.workstation(-6,1,-6,Blocks.CRAFTING_TABLE);
		p.workstation(6,1,-6,Blocks.BARREL);
		p.box(-5,1,-3,-2,1,1,m.timber());
		p.box(3,1,-4,5,1,0,m.timber());
		switch (p.c.index) {
			case 0 -> {
				p.box(-6,1,-6,-2,7,-5,Blocks.BRICKS);
				p.box(-5,7,-6,-3,15,-5,Blocks.BRICKS);
				p.box(-5,16,-6,-3,16,-5,Blocks.CHISELED_TUFF_BRICKS);
				for (int x=-5;x<=-3;x++) {
					p.workstation(x,1,-5,Blocks.BLAST_FURNACE);
					p.put(x,2,-5,Blocks.SHROOMLIGHT);
					p.shutter(x,2,-4,Blocks.IRON_TRAPDOOR);
				}
				p.put(-3,2,-1,Blocks.ANVIL);
				p.workstation(4,2,-3,Blocks.GRINDSTONE);
				p.box(3,1,-1,5,1,-1,Blocks.WATER_CAULDRON);
			}
			case 1,4 -> {
				for (int s:CrownLandmarks.SIDES) p.box(5*s,2,-3,5*s,7,-3,m.post());
				p.box(-5,7,-3,5,7,-3,m.post());
				for (int x=-4;x<=4;x++) {
					int hem=p.c.index==1 ? 3+Math.abs(x)%2 : 6-(x+4)/2;
					p.box(x,hem,-3,x,6,-3,p.c.index==4 ? Blocks.WOOL.white() : p.cloth());
					if (p.c.index==1 && x%3==0) p.put(x,5,-3,Blocks.WOOL.white());
				}
				p.workstation(-4,2,0,Blocks.LOOM);
				p.box(3,2,-1,5,2,0,p.c.index==1 ? Blocks.WATER_CAULDRON : Blocks.WOOL.white());
			}
			case 2,3 -> {
				p.box(-6,1,-6,-4,4,-6,p.c.index==2 ? Blocks.HAY_BLOCK : Blocks.OAK_LOG);
				p.box(-5,2,-2,-2,2,0,p.c.index==2 ? Blocks.HONEYCOMB_BLOCK : Blocks.MOSS_BLOCK);
				for (int x=-5;x<=-2;x++) p.put(x,3,-1,p.c.index==2 ? Blocks.CAKE : Blocks.FLOWERING_AZALEA);
				p.workstation(5,2,-2,p.c.index==2 ? Blocks.COMPOSTER : Blocks.FLETCHING_TABLE);
				p.put(3,2,-1,HouseFront.pot(p.c.index));
			}
			case 5,6 -> {
				p.box(1,1,-6,5,5,-6,Blocks.BOOKSHELF);
				p.box(-5,2,-2,-2,2,0,Blocks.CARPET.white());
				p.workstation(-3,2,1,Blocks.LECTERN);
				p.workstation(3,1,-1,Blocks.CARTOGRAPHY_TABLE);
				p.box(4,2,-3,4,5,-3,m.post());
				p.box(4,5,-3,4,5,-1,m.post());
				p.box(4,3,-1,4,4,-1,Blocks.IRON_CHAIN);
				p.put(4,2,-1,p.c.index==5 ? Blocks.CHISELED_COPPER.waxed().exposed() : Blocks.POLISHED_BLACKSTONE);
			}
		}
	}

	// Light and ventilation suit the work beneath. The smith needs an open
	// ridge, the sail loft a high slot, the herb benches a broad band of glass.
	private static void workingRoof(KingdomLot p,HouseStyle m) {
		int city=p.c.index;
		for (int x=-8;x<=8;x++) {
			int a=Math.abs(x);
			int h=switch(city) {
				case 0 -> 9+Math.min(6,8-a);
				case 1 -> 10+(8-a)/2+(a==8 ? 1 : 0);
				case 2 -> 9+(8-a)*2/3;
				case 3 -> 9+(8-a);
				case 4 -> 10+Math.max(0,(9-Math.abs(x-1))*2/3);
				case 5 -> 9+(8-a)+(a<=1 ? 1 : 0);
				default -> 9+(8-a)*2/3+(a==8 ? 2 : a==7 ? 1 : 0);
			};
			boolean glass=switch(city) {
				case 0,1 -> false;
				case 3 -> a>0 && a<=5;
				case 4 -> x==-2 || x==-1;
				case 5 -> a==2 || a==3;
				default -> a==2;
			};
			for(int z=-8;z<=6;z++) {
				boolean truss=z==-7 || z==-1 || z==5;
				Block cover=truss || a==0 || a==8 ? m.post() : glass ? Blocks.GLASS : m.roof();
				if(city==1 && !truss && a!=0) cover=a==3 || a==7 ? Blocks.WOOL.white() : p.cloth();
				p.put(x,h,z,cover);
				if (truss) p.box(x,9+(7-Math.min(a,7))*4/7,z,x,h,z,m.post());
				if(glass && !truss) continue;
				if((city==3 || city==5 || city==0) && a>0 && a<8)
					p.stair(x,h+1,z,m.tile(),x<0 ? Direction.EAST : Direction.WEST);
				else p.put(x,h+1,z,m.ridge());
			}
			p.put(x,h-1,6,m.post());
			if (a==8 || a==0 || a==5) p.box(x,8,5,x,h-1,5,m.post());
		}
		if (city==0 || city==2 || city==4 || city==5) {
			int deck=switch(city) { case 0 -> 15; case 2 -> 14; case 4 -> 16; default -> 18; };
			int d=city==0 ? 4 : 2;
			for(int s:CrownLandmarks.SIDES) {
				p.box(s,deck,-d,s,deck+2,d,m.post());
				for (int z=1-d;z<d;z++) p.put(s,deck+1,z,city==0 ? Blocks.IRON_BARS : p.c.glass);
				p.box(s*2,deck+3,-d-1,s*2,deck+3,d+1,m.roof());
				p.box(s,deck+4,-d-1,s,deck+4,d+1,m.roof());
			}
			p.box(0,deck+4,-d-1,0,deck+4,d+1,m.post());
			p.box(0,deck+5,-d-1,0,deck+5,d+1,m.ridge());
			p.box(0,deck+1,-d,0,deck+3,-d,m.post());
			p.box(0,deck+1,d,0,deck+3,d,m.post());
		}
	}
}
