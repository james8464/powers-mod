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
		for (int i = -5; i <= 5; i++) {
			Block stripe = Math.floorMod(i+seed,4) < 2 ? p.cloth() : Blocks.WOOL.white();
			p.box(i,6,-4,i,6,-1,stripe);
			p.box(i,5,0,i,5,3,stripe);
			if ((i & 1) == 0) p.put(i,4,3,stripe);
		}
		p.box(-4,1,2,4,1,2,Blocks.DARK_OAK_PLANKS);
		p.box(-4,1,-3,2,1,-3,Blocks.SPRUCE_PLANKS);
		for (int x = -3; x <= 1; x++) {
			Block wares = switch (Math.floorMod(seed+x,7)) {
				case 0 -> Blocks.MELON;
				case 1 -> Blocks.PUMPKIN;
				case 2 -> Blocks.HAY_BLOCK;
				case 3 -> Blocks.BOOKSHELF;
				case 4 -> Blocks.HONEYCOMB_BLOCK;
				case 5 -> p.cloth();
				default -> c.accent;
			};
			p.put(x,2,-3,wares);
			if (x % 2 != 0) p.put(x,2,2,wares);
		}
		p.put(3,1,0,seed % 2 == 0 ? Blocks.LOOM : Blocks.CRAFTING_TABLE);
	}

	static void bazaar(KingdomLot p, int style) {
		var c = p.c;
		for (int z = -22; z<=22; z++) {
			if (!p.near(-6,z,6,z)) continue;
			int bend = (int)Math.round(Math.sin((style+z)*.21)*1.6);
			for (int x = -3; x<=3; x++) {
				int grain = RealmLandscape.hash(x+style,z);
				p.put(bend+x,0,z,grain%3==0 ? Blocks.GRAVEL : Blocks.COARSE_DIRT);
			}
		}
		for (int s = -1; s <= 1; s += 2) {
			for (int i = -1; i <= 1; i++) {
				int z = 14*i + s * (style % 3 - 1);
				if (i==s && (style+s)%3==0) tree(p,11*s,z,style+5,5);
				else stall(p.at((10 + (i&1))*s, z, s > 0 ? 1 : 3), style + 7 + i + s*2);
			}
			KingdomLot rear = p.at(19*s, 0, s > 0 ? 1 : 3);
			rear.box(-15,0,-1,15,0,1,Blocks.COARSE_DIRT);
			for (int i = -1; i <= 1; i++) {
				rear.box(11*i-2,1,-2,11*i+2,1,-1,c.timber);
				rear.box(11*i-1,2,-2,11*i+1,2,-1,Blocks.HAY_BLOCK);
			}
			int z = 7*s;
			if (!p.near(-10,z,10,z)) continue;
			for (int x = -10; x <= 10; x++) {
				int h = 8 + x*x/30;
				p.put(x,h,z,Blocks.IRON_CHAIN);
				if (Math.abs(x) == 10) p.box(x,1,z,x,h,z,c.timber);
				else if (x % 4 == 0) p.put(x,h-1,z,c.lamp);
				else if (x % 2 == 0) p.put(x,h-1,z,p.cloth());
			}
		}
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
		var c = p.c;
		fountain(p,4);
		for (int i = 0; i < 4; i++) {
			KingdomLot b = p.at(0,0,i);
			if (!b.near(4,4,22,22)) continue;
			b.box(5,0,5,21,0,21,Blocks.MOSS_BLOCK);
			tree(b, 10, 10, style+i, 4);
			tree(b, 17, 17, style+i+1, 4);
			for (int j = 6; j <= 20; j++) {
				b.put(j,1,5,(i+j) % 3 == 0 ? Blocks.ALLIUM : Blocks.AZURE_BLUET);
				b.put(21,1,j,Blocks.FLOWERING_AZALEA_LEAVES);
				if (j % 4 == 0) b.put(j,1,21,Blocks.AZALEA_LEAVES);
			}
			b.box(6,0,16,11,0,19,Blocks.WATER);
			b.box(6,-1,16,11,-1,19,c.trim);
			for (int x = 8; x <= 12; x++) b.stair(x,1,4,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
			b.put(7,1,4,c.trim);
			b.put(7,2,4,Blocks.LANTERN);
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
		for (int i = 0; i < 2; i++) {
			KingdomLot bench = p.at(8+10*i,11,0);
			bench.box(-3,0,-7,3,0,7,c.base);
			bench.box(-2,1,-5,2,1,-5,Blocks.SMITHING_TABLE);
			bench.put(0,1,0,Blocks.ANVIL);
			bench.box(-2,1,4,2,1,6,c.trim);
			bench.box(-1,1,5,1,1,5,Blocks.WATER);
			bench.box(-3,1,-6,-3,8,-6,c.timber);
			bench.box(-3,8,-6,-3,8,3,c.timber);
			bench.box(-3,5,3,-3,7,3,Blocks.IRON_CHAIN);
			bench.put(-3,4,3,c.lamp);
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
			KingdomLot crane = p.at(13*s,11*s,s > 0 ? 1 : 3);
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
		p.box(-2,6,-14,-2,8,-10,p.cloth());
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
