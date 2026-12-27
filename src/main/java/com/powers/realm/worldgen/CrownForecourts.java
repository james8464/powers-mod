package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The palace approaches stop short of the public avenue and leave the parade lane open. */
final class CrownForecourts {
	private final KingdomCanvas c;

	private CrownForecourts(KingdomCanvas c) { this.c = c; }

	static void paint(KingdomCanvas c) {
		if (!c.near(-48, 21, 48, 76)) return;
		var yard = new CrownForecourts(c);
		for (int side : CrownLandmarks.SIDES) yard.approach(side);
		if (c.index == 0) yard.muster();
		PalaceWalks.paint(c);
	}

	private void approach(int s) {
		// Bands of polished stone tie the city paving to the much wider palace grounds.
		for (int i = 6; i <= 42; i++) {
			int x = i*s;
			int z = 69 + Math.min(6, Math.abs(i-18)/3);
			c.box(x, 0, z, x, 0, 76, i%7==0 ? c.base : c.wall);
			c.put(x, 0, z, i%6==0 ? c.lamp : c.trim);
			c.put(x, 0, z+1, c.accent);
		}
		// A shallow fan of paving under the end of the runner. The darker edge
		// stops at grade so a player can walk off either side into the gardens.
		for (int x=6;x<=15;x++) {
			int start=66+(x-6)/2;
			c.box(x*s,0,start,x*s,0,76,c.index==3 || c.index==6 ? Blocks.SPRUCE_PLANKS :
					c.index==1 || c.index==2 ? Blocks.CUT_SANDSTONE : c.index==4 ? Blocks.PRISMARINE_BRICKS :
					Blocks.STONE_BRICKS);
			c.put(x*s,0,start,c.base);
		}
		lantern(9*s, 73);
		switch (c.index) {
			case 0 -> {
				standard(s,36);
				border(s*9,51,13,Blocks.POPPY,Blocks.OXEYE_DAISY);
				lantern(s*9, 62);
				garden(22*s, 71, Blocks.YELLOW_POPLAR_LEAVES);
				garden(42*s, 40, Blocks.YELLOW_POPLAR_LEAVES);
			}
			case 1 -> {
				// Racks for the cast bars are kept outside the sweep of the wheels.
				for (int i = 0; i < 4; i++) {
					c.box(s*(17+i*3), 1, 68, s*(18+i*3), 1+i%3, 71, c.timber);
					c.box(s*(17+i*3), 2+i%3, 68, s*(18+i*3), 2+i%3, 71, c.roof);
				}
				c.put(30*s, 1, 69, Blocks.CRAFTING_TABLE);
				lantern(14*s, 62);
			}
			case 2 -> {
				garden(13*s, 55, Blocks.AZALEA_LEAVES);
				border(s*9,36,10,Blocks.DANDELION,Blocks.OXEYE_DAISY);
				border(s*21,45,6,Blocks.DANDELION,Blocks.WHITE_TULIP);
				seats(16*s, 68);
				lantern(38*s, 60);
			}
			case 3 -> {
				garden(15*s, 65, Blocks.FLOWERING_AZALEA_LEAVES);
				border(s*9,53,12,Blocks.FERN,Blocks.AZURE_BLUET);
				border(s*14,34,9,Blocks.AZURE_BLUET,Blocks.FERN);
				seats(15*s, 52);
				lantern(10*s, 46);
			}
			case 4 -> {
				lantern(32*s, 64);
				garden(23*s, 69, Blocks.OAK_LEAVES);
				seats(39*s, 68);
			}
			case 5 -> {
				// A map reader's desk below each stair to the observation terrace.
				c.box(20*s-3, 1, 64, 20*s+3, 1, 64, c.timber);
				c.put(20*s, 1, 64, Blocks.CARTOGRAPHY_TABLE);
				seats(20*s, 67);
				lantern(12*s, 51);
				garden(33*s, 58, Blocks.PALE_OAK_LEAVES);
				border(s*9,56,11,Blocks.CORNFLOWER,Blocks.ALLIUM);
				border(s*28,45,8,Blocks.ALLIUM,Blocks.CORNFLOWER);
			}
			case 6 -> {
				garden(25*s, 63, Blocks.CHERRY_LEAVES);
				border(s*37,48,14,Blocks.PINK_TULIP,Blocks.ALLIUM);
				border(s*29,42,6,Blocks.ALLIUM,Blocks.WHITE_TULIP);
				garden(24*s, 36, Blocks.FLOWERING_AZALEA_LEAVES);
				seats(26*s, 51);
			}
		}
	}

	private void border(int x,int z,int length,Block first,Block second) {
		if (!c.near(x-2,z,x+2,z+length)) return;
		for (int j=0;j<=length;j++) {
			int width=j==0 || j==length ? 1 : 2;
			for (int i=-width;i<=width;i++) {
				int u=x+i, v=z+j;
				boolean rim=j==0 || j==length || Math.abs(i)==2;
				c.put(u,0,v,rim ? c.base : Blocks.MOSS_BLOCK);
				if (rim) {
					if (i==0 && (j==0 || j==length)) {
						c.put(u,1,v,c.base);
						c.put(u,2,v,Blocks.LANTERN);
					} else c.put(u,1,v,c.index==3 ? Blocks.SPRUCE_SLAB : Blocks.STONE_BRICK_SLAB);
				} else {
					int cluster=RealmLandscape.hash(u/2,v/3)%5;
					c.put(u,1,v,i==0 ? Blocks.AZALEA_LEAVES : cluster==1 ? Blocks.SHORT_GRASS :
							cluster<3 ? first : second);
					if (i==0 && cluster==4) c.put(u,2,v,Blocks.FLOWERING_AZALEA_LEAVES);
				}
			}
		}
	}

	private void lantern(int x,int z) {
		// A splayed foot and a narrow connection to a leaded hood.
		boolean slim=c.index==3 || c.index==6;
		c.put(x,1,z,c.base);
		for (Direction face:Direction.Plane.HORIZONTAL) c.stair(x+face.getStepX(),1,z+face.getStepZ(),
				slim ? Blocks.SPRUCE_STAIRS : Blocks.POLISHED_TUFF_STAIRS,face.getOpposite());
		c.put(x,2,z,slim ? Blocks.STRIPPED_SPRUCE_WOOD : Blocks.CHISELED_TUFF_BRICKS);
		c.box(x,3,z,x,5,z,slim ? Blocks.SPRUCE_FENCE : Blocks.DARK_OAK_FENCE);
		c.put(x,6,z,c.lamp);
		for (int i=0;i<4;i++) new KingdomLot(c,x,z,i).shutter(0,6,1,Blocks.OAK_TRAPDOOR);
		c.put(x,7,z,slim ? Blocks.DARK_OAK_SLAB : Blocks.DEEPSLATE_TILE_SLAB);
	}

	private void seats(int x, int z) {
		for (int i = -2; i <= 2; i++) c.stair(x+i, 1, z, Blocks.DARK_OAK_STAIRS, Direction.SOUTH);
		for (int s : CrownLandmarks.SIDES) {
			c.put(x+3*s, 1, z, c.trim);
			c.put(x+3*s, 2, z, c.lamp);
		}
	}

	private void garden(int x, int z, Block leaves) {
		if (!c.near(x-4,z-4,x+4,z+4)) return;
		c.box(x-3, 1, z-2, x+3, 1, z+2, c.base);
		c.box(x-2, 1, z-1, x+2, 1, z+1, Blocks.MOSS_BLOCK);
		Block bark=c.index==6 ? Blocks.CHERRY_WOOD : Blocks.OAK_WOOD;
		c.box(x,2,z,x,7,z,bark);
		for (int i:CrownLandmarks.SIDES) {
			c.put(x+3*i,2,z,Blocks.LANTERN);
			c.box(x+2*i,2,z-1,x+2*i,2,z+1,Blocks.AZALEA_LEAVES);
			c.line(x,4,z,x+2*i,7+i,z+i,bark);
		}
		for (int u=-4;u<=4;u++) for (int v=-3;v<=3;v++) {
			int d=u*u+v*v;
			if (d>17 || !c.near(x+u,z+v,x+u,z+v)) continue;
			int roll=RealmLandscape.hash(x+u,z+v);
			if (d>12 && roll%3==1) continue;
			int high=10-d/4+(roll&1);
			int low=d<6 ? 6 : 5+roll%2;
			c.box(x+u,low,z+v,x+u,high,z+v,leaves);
			if (d>=10 && roll%6==0) c.put(x+u,low-1,z+v,leaves);
		}
	}

	private void standard(int s,int z) {
		int x=s*12;
		c.box(x-1,1,z-1,x+1,2,z+1,Blocks.TUFF_BRICKS);
		c.box(x,3,z,x,12,z,Blocks.DARK_OAK_WOOD);
		c.box(x-s,10,z,x+4*s,10,z,Blocks.STRIPPED_SPRUCE_WOOD);
		c.put(x,13,z,Blocks.LANTERN);
		for (int i=1;i<=3;i++) {
			int u=x+i*s, hem=i==2 ? 4 : 5;
			c.box(u,hem,z,u,9,z,i==2 ? Blocks.WOOL.red() : c.wall);
			c.put(u,hem,z,Blocks.CUT_SANDSTONE);
		}
	}

	private void muster() {
		// West archery butts face the firing line. Leave space between lanes for fetching arrows.
		for (int s : CrownLandmarks.SIDES) {
			for (int dx = -16; dx <= 16; dx++) {
				int x = s*(28+dx);
				int half = Math.min(15, 23-Math.abs(dx));
				for (int v=53-half;v<=53+half;v++) {
					boolean worn=RealmLandscape.noise(x,v,4)>.1;
					Block earth=worn ? Blocks.COARSE_DIRT : Blocks.DIRT;
					Block stone=worn ? Blocks.ANDESITE : Blocks.STONE_BRICKS;
					c.put(x,0,v,s<0 ? earth : stone);
				}
				for (int end : CrownLandmarks.SIDES) {
					c.put(x, 0, 53+half*end, c.trim);
					c.put(x, 0, 53+(half-1)*end, c.wall);
				}
				if (Math.abs(dx) == 16) c.box(x, 0, 53-half, x, 0, 53+half, c.trim);
			}
			lantern(s*41, 64);
			seats(s*36, 66);
		}
		for (int x = -36; x <= -20; x += 8) {
			c.box(x-2, 1, 40, x+2, 4, 41, Blocks.HAY_BLOCK);
			c.box(x-2, 1, 42, x+2, 5, 42, c.wall);
			c.box(x-1, 2, 42, x+1, 4, 42, Blocks.WOOL.white());
			c.put(x, 3, 42, Blocks.TARGET);
			c.box(x-2, 5, 41, x+2, 5, 41, c.timber);
			c.put(x, 6, 41, c.lamp);
			c.box(x-2, 0, 59, x+2, 0, 59, c.timber);
			c.put(x, 0, 59, c.accent);
			for (int z = 46; z <= 56; z += 5) c.put(x, 0, z, Blocks.CUT_SANDSTONE);
		}
		c.put(-17, 1, 60, Blocks.FLETCHING_TABLE);
		// The east armourer's stall faces the butts across the processional way.
		for (int x=19;x<=39;x++) {
			boolean truss=x==21 || x==29 || x==37;
			for (int z=40;z<=52;z++) {
				int h=13-Math.abs(z-46);
				c.box(x,h-1,z,x,h,z,x==19 || x==39 ? Blocks.DARK_OAK_WOOD : c.wall);
				if (z!=46) c.stair(x,h+1,z,Blocks.RED_NETHER_BRICK_STAIRS,z>46 ? Direction.NORTH : Direction.SOUTH);
				else c.put(x,h+1,z,Blocks.DARK_OAK_SLAB);
				if (truss) c.put(x,h-2,z,Blocks.STRIPPED_SPRUCE_WOOD);
			}
			if (!truss) continue;
			c.box(x,1,42,x,8,42,Blocks.DARK_OAK_WOOD);
			c.box(x,1,50,x,8,50,Blocks.DARK_OAK_WOOD);
			c.box(x,7,41,x,7,51,Blocks.STRIPPED_SPRUCE_WOOD);
			c.box(x,1,50,x,2,50,Blocks.POLISHED_TUFF);
			c.put(x,6,51,c.lamp);
		}
		c.box(20,1,42,38,3,42,Blocks.SPRUCE_PLANKS);
		c.box(20,8,50,38,8,50,Blocks.DARK_OAK_WOOD);
		for (int x : new int[]{23,31}) {
			c.box(x,5,51,x+3,7,51,c.wall);
			c.put(x+1,5,51,Blocks.CUT_SANDSTONE);
		}
		for (int x = 23; x <= 35; x += 2) {
			c.box(x, 1, 43, x, 4+x%3, 43, Blocks.DARK_OAK_FENCE);
			c.put(x, 5+x%3, 43, IRON_POINT);
			c.stair(x, 1, 56, Blocks.DARK_OAK_STAIRS, Direction.SOUTH);
		}
		c.box(22, 2, 44, 36, 2, 44, c.timber);
		c.box(22, 1, 50, 28, 1, 50, c.timber);
		c.box(30, 1, 50, 36, 1, 50, c.timber);
		c.put(24, 1, 50, Blocks.CRAFTING_TABLE);
		c.put(34, 1, 50, Blocks.FLETCHING_TABLE);
	}

	private static final Block IRON_POINT = Blocks.POLISHED_ANDESITE;
}
