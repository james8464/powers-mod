package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Public places. Market booths, cranes and pavilions are entered at grade. */
final class KingdomCourts {
	private KingdomCourts() {}

	static void stall(KingdomLot p, int seed) {
		if (!p.near(-5,-4,5,4)) return;
		var c = p.c;
		p.box(-4,0,-3,4,0,3,Blocks.SPRUCE_PLANKS);
		for (int s = -1; s <= 1; s += 2) {
			p.box(4*s,1,-3,4*s,6,-3,c.timber);
			p.box(4*s,1,2,4*s,5,2,c.timber);
			p.put(4*s,2,3,c.lamp);
		}
		var m=HouseStyle.of(p);
		for (int i = -5; i <= 5; i++) {
			if (seed%3==0) {
				int h=8-Math.abs(i)/2;
				p.box(i,h,-4,i,h,3,m.roof());
				p.box(i,h+1,-4,i,h+1,3,m.ridge());
				p.put(i,h,3,m.post());
				p.box(i,5,2,i,h-1,2,m.upper());
				p.put(i,5,3,m.post());
			} else {
				Block stripe=Math.floorMod(i+seed,4)<2?p.cloth():Blocks.WOOL.white();
				p.box(i,6,-4,i,6,-1,stripe);
				p.box(i,5,0,i,5,3,stripe);
				if ((i & 1) == 0) p.put(i,4,3,stripe);
			}
		}
		if (seed%3==0) {
			p.box(-4,6,-3,4,6,-3,m.timber());
			p.box(0,7,-3,0,8,-3,m.post());
		}
		p.box(-4,1,2,4,1,2,Blocks.DARK_OAK_PLANKS);
		p.box(-4,1,-3,2,1,-3,Blocks.SPRUCE_PLANKS);
		MarketWares.display(p,seed);
	}

	static void tree(KingdomLot p, int x, int z, int seed, int r) {
		if (!p.near(x-r,z-r,x+r,z+r)) return;
		int h = r*2 + 2 + seed%4;
		Block leaves = switch (p.c.index) {
			case 0 -> Blocks.OAK_LEAVES;
			case 1 -> seed%3==1 ? Blocks.YELLOW_POPLAR_LEAVES : Blocks.OAK_LEAVES;
			case 2 -> Blocks.YELLOW_POPLAR_LEAVES;
			case 4 -> seed%2==0 ? Blocks.BIRCH_LEAVES : Blocks.SPRUCE_LEAVES;
			case 5 -> Blocks.FLOWERING_AZALEA_LEAVES;
			case 6 -> Blocks.CHERRY_LEAVES;
			default -> seed % 2 == 0 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.AZALEA_LEAVES;
		};
		int lean = seed%2==0 ? -1 : 1;
		// An offset fork, a rough moss bank and individual fruit below the crown.
		p.box(x,1,z,x,h/2+1,z,Blocks.OAK_LOG);
		p.box(x+lean,h/2,z,x+lean,h,z,Blocks.OAK_LOG);
		if (r>=4) {
			p.box(x+lean,1,z,x+lean,3,z,Blocks.OAK_LOG);
			p.box(x,1,z+1,x,2,z+1,Blocks.OAK_LOG);
		}
		for (int i = 0; i < 4; i++) {
			KingdomLot b = p.at(x,z,i);
			int fork = h-5+(seed+i)%3;
			b.line(0,fork,0,r-2,h-1,0,Blocks.OAK_WOOD);
			b.box(0,fork,0,1,fork+1,0,Blocks.OAK_WOOD);
			b.put(1,0,1,Blocks.MOSS_BLOCK);
			b.put(1,1,1,i%2==0 ? Blocks.SHORT_GRASS : p.c.index==0 ? Blocks.POPPY : Blocks.AZURE_BLUET);
			if ((seed+i)%3==0) {
				b.put(2,1,0,Blocks.MOSSY_COBBLESTONE);
				b.put(2,2,0,Blocks.MOSS_CARPET);
			}
		}
		for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) {
			int u=x+dx, v=z+dz;
			if (!p.near(u,v,u,v)) continue;
			int hash = RealmLandscape.hash(seed+dx,dz);
			int edge = r*r - dx*dx - dz*dz + hash%7-2;
			if (edge<0) continue;
			int top = h+(int)Math.sqrt(edge) + (dx*lean>1 ? 1 : 0);
			if (r>=4) top += (int)Math.round(1.1*Math.cos(.92*dx+.62*dz+seed) + .78*Math.sin(dz+seed));
			int low = h-1-edge/11-hash%3;
			Block crown = p.c.index==0 && hash%4==0 ? Blocks.AZALEA_LEAVES : leaves;
			p.box(u,low,v,u,top,v,crown);
			if (p.c.index==0 && hash%15==1 && edge<r*r-2) p.put(u,low-1,v,Blocks.RED_MUSHROOM_BLOCK);
			else if (hash%9==2) p.box(u,low-2,v,u,low-1,v,crown);
		}
	}

	static void fountain(KingdomLot p, int r) {
		if (!p.near(-r,-r,r,r)) return;
		var c = p.c;
		for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) {
			int d = x*x + z*z;
			if (d > r*r + r) continue;
			p.put(x,0,z,d % 3 == 1 ? c.lamp : c.base);
			p.put(x,1,z,d > r*r-r ? c.trim : Blocks.WATER);
		}
		// A glazed column down to the basin keeps flowing water updates local.
		p.box(0,1,0,0,5,0,c.trim);
		p.box(-1,4,0,1,4,0,c.glass);
		p.box(0,4,-1,0,4,1,c.glass);
		p.put(0,5,0,c.lamp);
		p.put(0,6,0,c.accent);
	}

	static void orchard(KingdomLot p, int style) {
		var m=HouseStyle.of(p);
		var garden=p.at(0,0,style%4);
		// The nursery faces the afternoon sun. A raised frame lets growers work
		// down the centre without trampling either of the two potting beds.
		var house=garden.at(-10,-12,0);
		house.box(-9,0,-7,9,0,7,m.foot());
		for (int s:CrownLandmarks.SIDES) {
			house.box(s*9,1,-7,s*9,5,7,Blocks.GLASS);
			house.box(-9,1,s*7,9,5,s*7,Blocks.GLASS);
			house.box(-9,1,s*7,9,1,s*7,m.foot());
			house.box(s*9,1,-7,s*9,1,7,m.foot());
			house.box(s*2,1,-5,s*6,1,5,Blocks.MOSS_BLOCK);
			for (int x=2;x<=6;x++) {
				for (int v=-5;v<=5;v++) {
					if (v==0 || v==3) house.put(x*s,2,v,Blocks.MOSS_CARPET);
					else house.put(x*s,2,v,x%2==0 ? (v<0 ? Blocks.FERN : Blocks.AZALEA) :
							p.c.index==6 ? Blocks.ALLIUM : Blocks.AZURE_BLUET);
				}
			}
			for (int z=-7;z<=7;z++) {
				boolean rib=Math.abs(z)==7 || z%4==0;
				if (rib) house.box(9*s,1,z,9*s,5,z,m.post());
				for (int x=0;x<=9;x++) {
					int h=10-x/2;
					house.put(s*x,h,z,rib || x==0 ? m.post() : x==9 ? m.roof() : Blocks.GLASS);
					if (Math.abs(z)==7 && h>6) house.box(s*x,6,z,s*x,h-1,z,x==0 ? m.post() : p.c.glass);
				}
			}
			house.box(s*2,1,7,s*2,5,7,m.post());
			house.box(s*9,6,-7,s*9,6,7,m.post());
		}
		house.box(-1,1,7,1,4,7,Blocks.AIR);
		house.box(-2,5,7,2,5,7,m.post());
		house.box(-1,1,-6,1,1,-6,m.timber());
		house.workstation(-1,1,-6,Blocks.COMPOSTER);
		house.put(0,2,-6,HouseFront.pot(p.c.index));
		house.put(1,1,-6,Blocks.WATER_CAULDRON);
		house.box(0,7,0,0,9,0,Blocks.IRON_CHAIN);
		house.hanging(0,6,0);
		tree(garden,11,-13,style,7);
		tree(garden,-16,5,style+1,5);
		tree(garden,-11,16,style+2,5);
		tree(garden,17,16,style+3,5);
		VillageFronts.bench(garden.at(-5,7,3));
		for (int x=1;x<=20;x++) for (int z=-3;z<=19;z++) {
			if (!garden.near(x,z,x,z)) continue;
			double d=Math.hypot((x-10)*.87,z-7)+1.4*Math.sin(.64*x+.23*z)+.6*Math.cos(z*.72);
			if (d>8.6) continue;
			int key=RealmLandscape.hash(x+style,z);
			if (d<6) {
				garden.put(x,-1,z,key%8==0 ? p.c.lamp : Blocks.CLAY);
				garden.put(x,0,z,Blocks.WATER);
				if (d>4 && key%6==0) garden.put(x,1,z,Blocks.LILY_PAD);
			} else {
				garden.put(x,0,z,Blocks.MOSS_BLOCK);
				if (d>7.6 && key%3==0) garden.put(x,1,z,Blocks.FLOWERING_AZALEA_LEAVES);
				else if (key%4==0) garden.put(x,1,z,Blocks.FERN);
			}
		}
		garden.box(-18,0,-1,9,0,1,Blocks.PACKED_MUD);
		garden.box(-11,0,-5,-9,0,1,Blocks.PACKED_MUD);
		garden.box(7,0,-1,11,0,9,Blocks.SPRUCE_PLANKS);
		garden.box(7,1,-1,11,2,9,Blocks.AIR);
		for (int x=7;x<=11;x+=4) {
			garden.box(x,0,9,x,1,9,m.post());
			garden.put(x,2,9,Blocks.LANTERN);
		}
	}

	static void foundry(KingdomLot p, int style) {
		var c = p.c;
		KingdomBuildings.house(p.at(11,-11,0), 7, 7, 2, style);
		KingdomBuildings.house(p.at(-12,12,2), 6, 6, 1, style+1);
		KingdomLot kiln = p.at(-11,-10,0);
		if (kiln.near(-9,-10,9,10)) {
			for (int y = 1; y <= 25; y++) {
				int r = y <= 8 ? 6 : Math.max(2, 6 - (y-7)/2);
				Block b = y % 6 == 0 ? c.trim : y % 4 == 0 ? Blocks.DEEPSLATE_BRICKS : Blocks.BRICKS;
				kiln.box(-r,y,-r,r,y,r,b);
			}
			kiln.box(-3,26,-3,3,27,3,c.base);
			kiln.box(-1,27,-1,1,27,1,Blocks.BLACKSTONE);
			kiln.box(-3,1,6,3,4,6,Blocks.BLACKSTONE);
			kiln.box(-2,1,6,2,3,6,Blocks.SHROOMLIGHT);
			kiln.box(-2,1,7,2,3,7,Blocks.COPPER_GRATE.waxed().weathered());
			for (int s = -1; s <= 1; s += 2) {
				kiln.box(5*s,1,7,5*s,7,7,c.base);
				kiln.box(7*s,1,-4,8*s,2,0,Blocks.COAL_BLOCK);
			}
			kiln.box(-6,7,7,6,7,9,c.trim);
		}
		// Tap the casting floor under a separate raised roof so the chimney
		// clears the trusses. The crane can lower finished ingots at the front.
		GuildCourt.artisans(p.at(12,12,2),HouseStyle.of(p));
		for (int x=-3;x<=2;x++) {
			p.box(x,0,-18,x,0,17,Blocks.POLISHED_TUFF);
			if (x==-2 || x==1) p.box(x,0,-18,x,0,17,Blocks.DEEPSLATE_BRICKS);
		}

	}

	static void tiltyard(KingdomLot p, int style) {
		var c = p.c;
		p.box(-12,0,-19,12,0,19,Blocks.COARSE_DIRT);
		for (int s = -1; s <= 1; s += 2) {
			for (int i = 0; i < 5; i++) {
				p.box((13+i)*s,1,-16,(13+i)*s,i+1,16,c.base);
				for (int z = -16; z <= 16; z++) {
					p.stair((13+i)*s,2+i,z,Blocks.SPRUCE_STAIRS,s == 1 ? Direction.EAST : Direction.WEST);
				}
			}
			for (int z = -16; z <= 16; z += 8) {
				p.box(18*s,1,z,18*s,11,z,c.timber);
				p.box(18*s,9,z,12*s,9,z,c.trim);
				p.put(12*s,8,z,c.lamp);
			}
			for (int x = 12; x <= 19; x++) {
				int h = 10+(x-12)/3;
				p.box(x*s,h,-16,x*s,h,16,p.cloth());
			}
			for (int i = 0; i < 3; i++) {
				int x = (5 + 5*i)*s;
				p.box(x,1,19*s,x,3,19*s,c.timber);
				p.put(x,3,19*s,Blocks.TARGET);
			}
			p.box(7*s,1,-11,7*s,1,11,Blocks.HAY_BLOCK);
		}
		// The judges sit above the west stand under a gabled canopy. A
		// service stair runs down behind the seating instead of onto the course.
		var box=p.at(-16,0,3);
		var m=HouseStyle.of(p);
		box.box(-6,7,-4,6,7,4,m.post());
		box.box(-5,8,-3,5,12,3,Blocks.AIR);
		for (int s:CrownLandmarks.SIDES) {
			for (int z=-3;z<=3;z+=6) box.box(6*s,8,z,6*s,14,z,m.post());
			box.box(6*s,14,-3,6*s,14,3,m.post());
			box.box(-6,14,3*s,6,14,3*s,m.post());
			box.stair(3*s,8,-1,m.stair(),Direction.NORTH);
			box.put(s,8,-1,p.cloth());
			box.put(s,9,-1,Blocks.LANTERN);
		}
		box.box(-5,8,3,5,8,3,m.timber());
		box.box(-1,8,-3,1,11,-2,m.post());
		box.box(0,9,-2,0,11,-2,p.cloth());
		box.stair(0,8,-1,m.stair(),Direction.NORTH);
		for (int x=-7;x<=7;x++) {
			int y=15+(7-Math.abs(x))/2;
			box.box(x,y,-4,x,y,4,m.roof());
			box.box(x,y+1,-4,x,y+1,4,m.ridge());
			box.put(x,y,4,m.post());
		}
		for (int j=0;j<7;j++) {
			if (j<6) box.box(j+7,1,-4,j+7,6-j,-3,m.foot());
			for (int v=-4;v<=-3;v++) box.stair(j+7,7-j,v,m.stair(),Direction.WEST);
			box.box(j+7,8-j,-4,j+7,10-j,-3,Blocks.AIR);
		}
	}

	static void wharf(KingdomLot p, int style) {
		var c = p.c;
		p.box(-8,0,-21,8,0,21,Blocks.SPRUCE_PLANKS);
		p.box(-5,-1,-20,5,-1,20,Blocks.PRISMARINE);
		p.box(-5,0,-20,5,0,20,Blocks.WATER);
		p.box(-8,0,-2,8,0,2,c.timber);
		for (int s = -1; s <= 1; s += 2) {
			KingdomBuildings.house(p.at(15*s,-12*s,s > 0 ? 1 : 3),6,5,2+style%2,style+s+2);
			for (int z = -18; z <= 18; z += 6) {
				if (z == 0) continue;
				p.box(6*s,1,z,6*s,2,z,c.timber);
				p.put(6*s,3,z,c.lamp);
			}
			if (s<0) {
				// A low timber sail loft fronts the work barge, opposite the yard crane.
				KingdomCourts.stall(p.at(-13,-12,3),style+4);
				MarketWares.stock(p.at(-18,-12,3),0,style);
				continue;
			}
			KingdomLot crane = p.at(13,11,1);
			crane.box(-1,1,-1,1,12,1,c.timber);
			crane.box(0,12,-4,0,12,11,c.timber);
			crane.line(0,4,0,0,12,8,c.timber);
			crane.box(0,7,11,0,11,11,Blocks.IRON_CHAIN);
			crane.box(-1,5,10,1,6,12,Blocks.STRIPPED_OAK_WOOD);
			crane.box(-1,10,-4,1,11,-3,c.base);
			crane.put(0,13,0,c.lamp);
			crane.box(-5,1,-5,-3,2,-1,Blocks.HAY_BLOCK);
		}
		// One cargo barge tied up to the north quay.
		p.box(-4,1,-16,0,1,-7,Blocks.DARK_OAK_PLANKS);
		p.box(-3,1,-17,-1,1,-6,c.timber);
		p.box(-4,2,-16,-4,2,-7,c.timber);
		p.box(0,2,-16,0,2,-7,c.timber);
		p.box(-2,2,-15,-2,9,-15,c.timber);
		p.box(-2,9,-16,-2,9,-8,c.timber);
		for (int z=-14;z<=-8;z++) {
			int x=z<=-13 || z>=-9 ? -2 : -1;
			p.box(x,5+Math.abs(z+11)/2,z,x,8,z,p.cloth());
			p.put(x,8,z,Blocks.WOOL.white());
			if (x==-1) p.put(x,9,z,c.timber);
		}
		p.box(-3,2,-10,-2,2,-8,Blocks.STRIPPED_OAK_WOOD);
		p.put(-3,3,-9,Blocks.LANTERN);
		for (int x=-6;x<=6;x++) {
			int a=Math.abs(x);
			for (int s:CrownLandmarks.SIDES) {
				if (a>=4) {
					p.box(x,1,2*s,x,2,2*s,c.timber);
					if (a==4) p.put(x,3,2*s,Blocks.LANTERN);
				} else p.across(x,1,2*s,Blocks.SPRUCE_FENCE);
			}
		}
		p.put(-2,10,-15,c.lamp);
	}

	static void orrery(KingdomLot p, int style) {
		var c = p.c;
		for (int turn = 0; turn < 4; turn++) {
			KingdomLot t = p.at(0,0,turn);
			KingdomBuildings.house(t.at(15,15,2),5,5,1+(style+turn)%2,style+turn);
			t.box(-1,1,11,1,2,13,c.base);
			t.box(0,3,12,0,8,12,c.trim);
			t.put(0,9,12,c.lamp);
		}
		if (!p.near(-11,-11,11,11)) return;
		p.box(-3,1,-3,3,2,3,c.base);
		p.box(-1,3,-1,1,13,1,c.trim);
		p.box(-2,12,-2,2,15,2,Blocks.GLOWSTONE);
		for (int i = 0; i < 96; i++) {
			double a = i*Math.PI/48;
			int x = (int)Math.round(Math.sin(a)*10), v = (int)Math.round(Math.cos(a)*10);
			p.put(x,14+v,0,i % 8 == 0 ? c.lamp : c.accent);
			p.put(0,14+x,v,Blocks.CHISELED_COPPER.waxed().exposed());
			p.put(x,14+x/3,v,i % 12 == 0 ? c.lamp : c.trim);
		}
	}
}
