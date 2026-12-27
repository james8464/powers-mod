package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The wheel tracks drift around banks of grass. The centre stays clear for two passing carts. */
final class VillageWays {
	private VillageWays() {}

	static void road(KingdomLot p, int start, int end, int side) {
		int seed = 37*p.c.index + side*113;
		for (int z = start; z <= end; z++) {
			if (!p.near(-9,z,9,z)) continue;
			double bend = switch (p.c.index) {
				case 4 -> -.65;
				case 3,6 -> offset(seed,z)*1.14;
				default -> offset(seed,z)*.64;
			};
			double spread = 2.6 + .85*Math.sin(z*.213+seed) + (Math.abs(z-124)<5 || Math.abs(z-201)<5 ? 1 : 0);
			for (int x = -9; x <= 9; x++) {
				if (!p.near(x,z,x,z) || side==0 && x*x+(z-156)*(z-156)<=25) continue;
				int grain = RealmLandscape.hash(x+seed,z);
				double d = Math.abs(x-bend);
				if (Math.abs(x)<=2 || d < spread+(grain%5)*.17) {
					boolean worn = Math.abs(x)>=3 && d>=3 && d<=4 && grain%4!=0
							&& p.c.index==3 && Math.abs(z-124)>5 && Math.abs(z-135)>3
							&& Math.abs(z-201)>5 && z<215;
					Block surface=trail(p.c.index,grain,d);
					if (p.c.index==1 || p.c.index==2) {
						// All sandstone variants share a top texture. Use a lighter centre
						// between the cart ruts, then earth-toned pavers at the edge.
						double track=d+.35*RealmLandscape.noise(seed+x,z,4);
						boolean joint=(z+side)%17==0;
						if (track>2.7) surface=track>3.3 ? Blocks.PACKED_MUD : Blocks.MUD_BRICKS;
						else if (joint && d<2.3) surface=Blocks.STRIPPED_BIRCH_WOOD;
						else if (track>1.2 && track<2 && grain%7!=0) surface=Blocks.STRIPPED_BIRCH_WOOD;
					} else if (p.c.index==4 && z%6==0) surface=Blocks.STRIPPED_SPRUCE_WOOD;
					else if (p.c.index==5 && z%13==0) surface=Blocks.POLISHED_TUFF;
					else if (p.c.index==6 && grain%11==0) surface=Blocks.STONE_BRICKS;
					p.put(x,0,z,worn ? Blocks.DIRT_PATH : surface);
				} else if (d < spread+1.8 || Math.abs(x)<=6) {
					p.put(x,0,z,grain%5 < 2 ? Blocks.COARSE_DIRT : grass(p.c.index,grain));
				}
			}
		}
	}

	private static double offset(int seed, int t) {
		return 1.48*Math.sin((t+seed)*.083) + .81*Math.cos((2*seed+t)*.19);
	}

	private static Block grass(int index, int grain) {
		if (index==4 && grain%4==0) return Blocks.GRAVEL;
		if (index==3 || grain%9==0) return Blocks.MOSS_BLOCK;
		return Blocks.GRASS_BLOCK;
	}

	private static Block trail(int index, int grain, double d) {
		// Stone paved towns, rutted earth, planks and snow-country flagstones wear differently.
		boolean track = Math.abs(d-1.48)<.45 && grain%6!=0;
		return switch (index) {
			case 0 -> track ? Blocks.ANDESITE : switch (grain%13) {
				case 0,1 -> Blocks.COBBLESTONE;
				case 2 -> Blocks.CRACKED_STONE_BRICKS;
				case 3,4 -> Blocks.POLISHED_ANDESITE;
				default -> Blocks.STONE_BRICKS;
			};
			case 1 -> track ? Blocks.CUT_SANDSTONE : grain%5==1 ? Blocks.SANDSTONE : Blocks.SMOOTH_SANDSTONE;
			case 2 -> track ? Blocks.SMOOTH_SANDSTONE : grain%7<=2 ? Blocks.CUT_SANDSTONE : Blocks.SANDSTONE;
			case 3 -> track ? Blocks.COARSE_DIRT : grain%5==0 ? Blocks.MOSSY_COBBLESTONE : Blocks.ROOTED_DIRT;
			case 4 -> d>2.4 ? Blocks.DARK_OAK_PLANKS : grain%11==1 ? Blocks.STRIPPED_SPRUCE_WOOD : Blocks.SPRUCE_PLANKS;
			case 5 -> track ? Blocks.POLISHED_TUFF : grain%8==0 ? Blocks.DEEPSLATE_BRICKS : Blocks.TUFF_BRICKS;
			default -> track ? Blocks.POLISHED_ANDESITE : grain%8==0 ? Blocks.COBBLESTONE : Blocks.STONE;
		};
	}

	static void lane(KingdomLot q, int radius, int s, int seed) {
		if (!q.near(s*14,radius-6,s*214,radius+6)) return;
		for (int x = 14; x <= 214; x++) {
			if (!q.near(x*s,radius-6,x*s,radius+6)) continue;
			double bend = offset(seed,x);
			int rough = RealmLandscape.hash(seed,x);
			for (int u = -4; u <= 4; u++) {
				int grain = RealmLandscape.hash(x*s,seed+u);
				double distance = Math.abs(u-bend);
				if (distance < 1.56 + (rough%5 + grain%8)*.1) {
					q.put(x*s,0,radius+u,trail(q.c.index,grain,distance));
				} else if (distance < 3.6) {
					q.put(x*s,0,radius+u,grass(q.c.index,grain));
				}
			}
		}
		// Let the cross streets, doors and portal keep their full clearance.
		for (int d = 35+seed%17; d < 211; d += 19 + RealmLandscape.hash(seed,d)%13) {
			if (Math.abs(d-91)<10 || Math.abs(d-155)<10) continue;
			int edge = radius==91 ? 1 : (d%2==0 ? 1 : -1);
			int z = radius + 5*edge;
			if (!q.near(d*s-3,z-1,d*s+3,z+1)) continue;
			if (d%3 == 0) {
				q.put(d*s,1,z,q.c.base);
				q.box(d*s,2,z,d*s,3,z,Blocks.DARK_OAK_FENCE);
				q.put(d*s,4,z,Blocks.LANTERN);
			} else {
				for (int j = -2; j <= 2; j++) {
					int u = d*s+j;
					q.put(u,0,z,Blocks.MOSS_BLOCK);
					Block shrub = j==1 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.AZALEA_LEAVES;
					q.put(u,1,z,j==-2 ? Blocks.ALLIUM : shrub);
					if (j==0 && d%2==0) q.put(u,2,z,shrub);
				}
			}
		}
	}
}
