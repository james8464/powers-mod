package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Working roofs of the seven east-bank shops. Each rises from the same party wall at y=12. */
final class HouseCrowns {
	private HouseCrowns() {}

	static void build(KingdomLot p,HouseStyle m) {
		if (!p.near(-6,-7,6,10)) return;
		p.box(-6,12,-7,6,12,7,m.post());
		p.box(-5,12,-6,5,12,6,m.roof());
		switch (p.c.index) {
			case 0 -> belfry(p,m);
			case 1 -> dome(p,m);
			case 2 -> oast(p,m);
			case 3 -> nursery(p,m);
			case 4 -> signal(p,m);
			case 5 -> rose(p,m);
			case 6 -> pavilion(p,m);
		}
	}

	private static void belfry(KingdomLot p,HouseStyle m) {
		for (int x=-6;x<=6;x++) {
			int y=13+Math.min(4,6-Math.abs(x));
			p.box(x,y-1,-7,x,y-1,7,m.roof());
			p.box(x,12,6,x,y-1,6,m.upper());
			for(int z=-7;z<=7;z++) {
				if (Math.abs(x)>2) p.stair(x,y,z,m.tile(),x<0 ? Direction.EAST : Direction.WEST);
			}
		}
		for (int x=-3;x<=3;x++) {
			int h=17-Math.abs(x);
			p.put(x,h,7,m.post());
			p.put(x,h-1,7,m.post());
			if (Math.abs(x)==1) p.across(x,14,7,m.transom());
		}
		p.box(0,13,7,0,16,7,m.post());
		p.put(0,14,8,Blocks.OCHRE_FROGLIGHT);
		p.put(0,13,8,Blocks.DARK_OAK_SLAB);
		p.put(0,15,8,Blocks.DARK_OAK_SLAB);
		var turret=p.at(-1,2,0);
		for (int turn=0;turn<4;turn++) {
			var wall=turret.at(0,0,turn);
			wall.box(-3,13,3,3,17,3,Blocks.BRICKS);
			wall.box(-3,17,4,3,17,4,m.timber());
			wall.box(-3,18,3,-3,23,3,m.post());
			wall.box(-3,18,4,-3,19,4,m.foot());
			wall.box(-3,23,3,3,23,3,m.post());
			wall.box(-3,24,3,3,24,3,m.timber());
			wall.box(-2,18,3,2,22,3,Blocks.AIR);
			wall.corbel(-2,22,3,m.stair(),Direction.WEST);
			wall.corbel(2,22,3,m.stair(),Direction.EAST);
			for (int i=0;i<=4;i++) wall.box(-4+i,25+i,4-i,4-i,25+i,4-i,m.roof());
			wall.box(-4,24,4,4,24,4,m.post());
			wall.put(0,15,4,m.post());
			wall.put(0,14,4,Blocks.OCHRE_FROGLIGHT);
		}
		turret.box(-3,23,0,3,23,0,m.post());
		turret.box(0,21,0,0,22,0,Blocks.IRON_CHAIN);
		turret.put(0,20,0,Blocks.RAW_GOLD_BLOCK);
		turret.box(-1,19,-1,1,19,1,Blocks.CUT_COPPER.waxed().exposed());
		turret.put(0,18,0,Blocks.POLISHED_BLACKSTONE_WALL);
		turret.box(0,30,0,0,31,0,m.post());
		turret.put(0,32,0,Blocks.LANTERN);
	}

	private static void dome(KingdomLot p,HouseStyle m) {
		// The niches are open at the copper spring line. Eight stone ribs
		// fold over it and converge under a small hollow finial.
		Block patina=Blocks.CUT_COPPER.waxed().weathered();
		int[] widths={5,5,5,5,5,4,4,3,2,1};
		for (int k=0;k<widths.length;k++) {
			int a=widths[k], b=k+1==widths.length ? 0 : widths[k+1];
			for (int z=-a;z<=a;z++) for(int x=-a;x<=a;x++) {
				int r=x*x+z*z;
				if (r>a*a+a || r<(b-1)*(b-1)) continue;
				boolean rib=x==0 || z==0 || Math.abs(x)==Math.abs(z);
				Block material=k<3 ? rib ? m.post() : k==0 ? m.timber() : p.c.glass
						: rib ? m.timber() : k<5 ? patina : m.roof();
				p.put(x,13+k,z,material);
			}
		}
		for(int s:CrownLandmarks.SIDES) {
			p.box(5*s,13,7,5*s,14,7,m.post());
			p.put(5*s,15,7,Blocks.CHISELED_SANDSTONE);
			p.put(5*s,16,7,Blocks.LANTERN);
			p.box(5*s,13,-6,5*s,16,-6,m.post());
			p.put(5*s,17,-6,m.ridge());
			p.box(s*3,13,6,s*5,13,6,m.timber());
		}
		p.box(0,23,0,0,24,0,m.post());
		p.put(0,25,0,Blocks.OCHRE_FROGLIGHT);
		p.put(0,26,0,m.ridge());
	}

	private static void oast(KingdomLot p,HouseStyle m) {
		// Narrow timber cowl, with a single vent open behind the wind vane.
		for (int x=-6;x<=6;x++) for (int z=-7;z<=7;z++) {
			int r=Math.max(Math.abs(x),Math.abs(z));
			int cut=Math.max(r,(Math.abs(x)+Math.abs(z)+1)*2/3);
			if (cut>5) {
				p.put(x,13,z,m.ridge());
				continue;
			}
			p.put(x,13,z,m.roof());
			if (cut>=4) {
				p.box(x,14,z,x,16,z,Math.abs(x)==3 || Math.abs(z)==3 ? m.post() : m.upper());
				if (x==0 || z==0) p.put(x,15,z,m.transom());
			}
			int y=17+Math.min(6,5-cut+(cut<3 ? 1 : 0));
			p.box(x,y-1,z,x,y,z,m.roof());
			p.put(x,y+1,z,m.ridge());
		}
		for (int s:CrownLandmarks.SIDES) {
			p.box(s*3,14,5,s*3,16,5,m.post());
			p.corbel(s*2,16,5,m.stair(),s<0 ? Direction.WEST : Direction.EAST);
			p.box(s*4,14,3,s*4,16,3,m.post());
			p.box(s*4,13,4,s*4,16,4,m.timber());
			p.put(s*4,17,4,m.roof());
			p.put(s*4,18,4,m.ridge());
			p.box(s*3,13,6,s*4,13,6,m.post());
			p.put(s*3,14,6,Blocks.LANTERN);
		}
		p.box(-2,14,5,2,14,5,m.timber());
		for(int i=-1;i<=1;i++) p.across(i,15,5,m.transom());
		p.box(-1,22,-1,1,25,1,Blocks.CALCITE);
		p.box(0,23,1,0,24,1,Blocks.DARK_OAK_PLANKS);
		p.box(-1,26,-1,1,26,1,m.post());
		p.box(0,27,0,0,29,0,Blocks.OAK_FENCE);
		p.box(-2,28,0,2,28,0,Blocks.OAK_PLANKS);
		p.put(-2,29,0,p.cloth());
		p.put(-2,27,0,p.cloth());
		p.put(2,28,0,Blocks.HONEYCOMB_BLOCK);
	}

	private static void nursery(KingdomLot p,HouseStyle m) {
		// Asymmetric greenhouse with a glazed north pitch and a mossy lee side.
		for(int z=-7;z<=8;z++) {
			int h=19-Math.abs(z+1)*2/3;
			for (int x=-6;x<=6;x++) {
				boolean rib=x%3==0 || z==8 || z==-7 || z==-1;
				p.box(x,h-1,z,x,h,z,rib ? m.post() : z<0 ? m.roof() : Blocks.GLASS);
				if (Math.abs(x)==5) p.box(x,13,z,x,h-1,z,m.upper());
				if (z< -1 || Math.abs(x)==6) p.put(x,h+1,z,m.ridge());
			}
		}
		p.box(-5,12,8,5,13,8,m.post());
		p.box(-4,13,7,4,14,7,Blocks.GLASS);
		for (int x=-4;x<=4;x++) {
			p.put(x,13,8,x==-3 || x==2 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.AZALEA_LEAVES);
			if(x<-1 || x>2) p.box(x,x==-3 ? 9 : 11,8,x,12,8,x<0 ? Blocks.OAK_LEAVES : Blocks.AZALEA_LEAVES);
		}
		p.box(5,9,8,5,13,8,Blocks.SPRUCE_LOG);
		p.box(-5,10,8,-5,13,8,Blocks.SPRUCE_LOG);
		p.box(-1,12,7,1,12,7,Blocks.OCHRE_FROGLIGHT);
	}

	private static void signal(KingdomLot p,HouseStyle m) {
		// White stepped wharf gable wraps a two-colour mast and a look-out platform.
		for (int x=-6;x<=6;x++) {
			int h=14+2*((6-Math.abs(x))/2);
			p.box(x,13,7,x,h,7,m.upper());
			p.box(x,h,8,x,h+1,8,m.timber());
			p.put(x,h+2,8,m.ridge());
			p.box(x,13,-6,x,h,-6,m.upper());
			p.box(x,h-2,-7,x,h-1,7,m.roof());
			if(Math.abs(x)<5) p.put(x,h,6,m.post());
			if(Math.abs(x)<=2) {
				p.across(x,15,7,m.transom());
				p.across(x,16,7,Blocks.GLASS_PANE);
			}
		}
		p.box(-3,18,-3,3,18,1,m.post());
		p.box(-3,19,-3,3,19,1,Blocks.SPRUCE_PLANKS);
		p.box(-1,18,-1,-1,30,-1,Blocks.DARK_OAK_LOG);
		p.box(-5,24,-1,3,24,-1,m.timber());
		p.box(-5,21,-1,-4,23,-1,Blocks.WOOL.white());
		p.box(1,22,-1,3,23,-1,p.cloth());
		p.put(3,21,-1,p.cloth());
		p.put(3,23,-1,Blocks.WOOL.white());
		p.box(-1,28,-1,3,29,-1,Blocks.WOOL.red());
		p.box(1,28,-1,2,28,-1,Blocks.WOOL.white());
		p.put(4,28,-1,Blocks.WOOL.red());
		p.put(-1,31,-1,Blocks.LANTERN);
	}

	private static void rose(KingdomLot p,HouseStyle m) {
		for (int x=-6;x<=6;x++) {
			int h=14+((6-Math.abs(x))*3)/2;
			p.box(x,12,7,x,h,7,m.foot());
			p.box(x,12,-6,x,h,-6,m.foot());
			p.box(x,h-1,-7,x,h,8,m.roof());
			for(int z=-7;z<=8;z++) {
				if (x==0) p.put(x,h+1,z,m.ridge());
				else p.stair(x,h+1,z,z==8 ? m.stair() : m.tile(),x<0 ? Direction.EAST : Direction.WEST);
			}
			p.box(x,h-1,8,x,h,8,m.timber());
		}
		for (int x=-4;x<=4;x++) for (int y=-4;y<=4;y++) {
			int r=x*x+y*y;
			if (r>20) continue;
			if(r>=14) {
				p.put(x,15+y,9,Blocks.CHISELED_POLISHED_BLACKSTONE);
				p.put(x,15+y,8,m.timber());
			} else {
				p.put(x,15+y,7,Blocks.SEA_LANTERN);
				p.put(x,15+y,8,x==0 || y==0 ? Blocks.STAINED_GLASS.lightBlue() : p.c.glass);
				if (Math.abs(x)==Math.abs(y)) p.put(x,15+y,9,m.post());
			}
		}
		for (int s:CrownLandmarks.SIDES) {
			p.box(5*s,12,8,5*s,18,8,m.post());
			p.box(5*s,13,9,5*s,15,9,Blocks.CHISELED_TUFF_BRICKS);
			p.box(5*s,19,8,5*s,20,8,Blocks.DEEPSLATE_BRICK_WALL);
			p.put(5*s,21,8,Blocks.SEA_LANTERN);
			p.put(5*s,22,8,m.ridge());
		}
		for (int s:CrownLandmarks.SIDES) {
			p.box(s*5,9,9,s*5,12,9,m.foot());
			p.put(s*5,16,9,m.timber());
			p.put(s*5,17,9,m.ridge());
			p.box(s*5,18,8,s*5,18,9,m.foot());
			p.put(s*5,19,9,m.slab());
			p.put(s*3,17,9,Blocks.CHISELED_COPPER.waxed().exposed());
			p.put(s*3,13,9,Blocks.CHISELED_COPPER.waxed().exposed());
		}
		p.put(0,15,9,Blocks.CHISELED_COPPER.waxed().exposed());
	}

	private static void pavilion(KingdomLot p,HouseStyle m) {
		// Two sloping, swept eaves turn up at different heights over the entrance.
		for(int tier=0;tier<=1;tier++) {
			int y=12+5*tier, w=6-2*tier, d=7-2*tier;
			for (int x=-w;x<=w;x++) for(int z=-d;z<=d;z++) {
				int edge=Math.min(w-Math.abs(x),d-Math.abs(z));
				int lift=Math.max(0,Math.abs(x)+Math.abs(z)-w-d+2);
				if (edge>=3) {
					p.put(x,y+2,z,m.roof());
					if(tier==0 && edge==3) p.box(x,y+2,z,x,y+5,z,m.timber());
				} else {
					int h=y+lift+Math.max(0,edge-1);
					p.box(x,h-1,z,x,h,z,edge==0 ? m.post() : m.roof());
					p.put(x,h+1,z,edge==0 ? Blocks.CHERRY_SLAB : m.ridge());
				}
			}
			for(int s:CrownLandmarks.SIDES) {
				p.box(s*w,y,w+1,s*w,y+2,w+1,m.post());
				p.put(s*w,y+3,d,m.ridge());
			}
		}
		p.box(-2,20,0,2,20,0,m.post());
		p.box(-2,21,0,2,21,0,m.ridge());
		p.box(-1,15,4,1,16,4,Blocks.STAINED_GLASS.white());
		p.put(0,16,5,Blocks.CHERRY_TRAPDOOR);
	}
}
