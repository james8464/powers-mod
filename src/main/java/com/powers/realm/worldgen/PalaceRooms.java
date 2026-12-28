package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.powers.realm.worldgen.CrownLandmarks.SIDES;

/** The work done in front of each throne. The five-wide carpet and the side doors stay clear. */
final class PalaceRooms {
	private final KingdomCanvas c;
	private static final Block OAK=Blocks.DARK_OAK_WOOD, BEECH=Blocks.STRIPPED_OAK_WOOD;
	private static final Block BRONZE=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block WHITE=Blocks.SMOOTH_QUARTZ;

	PalaceRooms(KingdomCanvas c) { this.c=c; }

	void furnish() {
		switch (c.index) {
			case 0 -> banquet();
			case 1 -> assayers();
			case 2 -> choir();
			case 3 -> conservatory();
			case 4 -> shipwright();
			case 5 -> chartRoom();
			case 6 -> loomRoom();
		}
	}

	private void candles(int x,int y,int z,int n) {
		c.state(x,y,z,Blocks.CANDLE.defaultBlockState().setValue(BlockStateProperties.CANDLES,n)
				.setValue(BlockStateProperties.LIT,true));
	}

	private void seat(int x, int z) {
		c.stair(x,1,z,Blocks.DARK_OAK_STAIRS,x<0 ? Direction.WEST : Direction.EAST);
	}

	private void mat(int x,int z,int w,int length,Block edge,Block field) {
		c.box(x-w,0,z,x+w,0,z+length,edge);
		c.box(x-w+1,0,z+1,x+w-1,0,z+length-1,field);
		for (int s : SIDES) for (int i : new int[]{z+1,z+length-1}) c.put(x+w*s,0,i,c.lamp);
	}

	private void banquet() {
		for (int s : SIDES) {
			int x=s*8;
			mat(x,-24,3,19,Blocks.STRIPPED_SPRUCE_WOOD,Blocks.WOOL.red());
			for (int i=0;i<=16;i++) {
				int z=-23+i;
				c.put(x,1,z,i%4==0 ? OAK : Blocks.SPRUCE_PLANKS);
				if (i%4==0) {
					c.put(x,2,z,Blocks.POLISHED_BLACKSTONE_WALL);
					candles(x,3,z,i==8 ? 4 : 2);
					c.put(x+2*s,1,z,OAK);
					c.put(x+2*s,2,z,Blocks.DARK_OAK_SLAB);
				} else {
					seat(x+2*s,z);
					c.put(x,2,z,i%4==2 ? (i==6 || i==14 ? Blocks.CAKE : Blocks.FLOWER_POT)
							: Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE);
				}
			}
			c.box(x-2,1,4,x+2,1,5,Blocks.DARK_OAK_PLANKS);
			c.put(x+2*s,1,5,Blocks.BARREL);
			c.put(x-2*s,1,5,s>0 ? Blocks.SMOKER : Blocks.CRAFTING_TABLE);
			c.put(x,2,4,s>0 ? Blocks.MELON : Blocks.PUMPKIN);
			c.put(x+s,2,4,Blocks.CAKE);
			c.put(x+2*s,2,5,Blocks.LANTERN);
		}
		// A banked hearth, screened on the three sides closest to the benches.
		for (int z=-3;z<=1;z++) {
			c.box(-12,1,z,-11,6,z,Blocks.BRICKS);
			c.box(-12,6,z,-10,6,z,Blocks.POLISHED_BLACKSTONE_BRICKS);
			c.box(-12,7,z,-10,7,z,Blocks.BRICK_SLAB);
			if (z==-3 || z==1) c.box(-10,1,z,-10,5,z,Blocks.POLISHED_TUFF);
			else {
				c.put(-10,1,z,Blocks.POLISHED_BLACKSTONE_BRICKS);
				c.put(-10,2,z,Blocks.SHROOMLIGHT);
				c.put(-9,1,z,Blocks.IRON_BARS);
			}
		}
		c.box(-11,3,-2,-10,4,0,Blocks.POLISHED_BLACKSTONE_BRICKS);
		c.box(-10,5,-3,-9,5,1,Blocks.POLISHED_TUFF);
		c.put(-9,6,-1,Blocks.POTTED_POPPY);
		candles(-9,6,1,3);
	}

	private void assayers() {
		for (int s : SIDES) {
			int x=9*s;
			mat(x,-24,3,15,BRONZE,Blocks.DYED_TERRACOTTA.orange());
			for (int z : new int[]{-22,-13,4}) {
				c.put(x,1,z-1,Blocks.BARREL);
				c.put(x,1,z+1,Blocks.STRIPPED_SPRUCE_WOOD);
				c.put(x,1,z,z==4 ? Blocks.SMITHING_TABLE : s<0 ? Blocks.CRAFTING_TABLE : Blocks.CARTOGRAPHY_TABLE);
				c.put(x,2,z+1,Blocks.LANTERN);
				c.put(x,2,z-1,z==4 ? Blocks.GOLD_BLOCK : Blocks.FLOWER_POT);
				seat(x+2*s,z);
			}
			// Sloping linen awnings over the merchants' desks, slung from a copper crossbar.
			for (int z : new int[]{-24,-11}) {
				c.box(x+s,1,z,x+s,7,z,BEECH);
				c.box(x-2*s,6,z,x+s,6,z,BRONZE);
				c.put(x-2*s,5,z,c.lamp);
			}
			for (int z=-24;z<=-11;z++) for(int i=0;i<4;i++) {
				c.put(x+s*(1-i),8-i/2,z,(z+24)%5<2 ? Blocks.WOOL.orange() : Blocks.WOOL.white());
				if (i==3) c.put(x-2*s,6,z,z%3==0 ? BRONZE : Blocks.SMOOTH_SANDSTONE_SLAB);
				if (i==1) c.put(x,7,z,BRONZE);
			}
		}
		// Two unequal weighing pans. Leave a gap around the pivot so the silhouette reads from the carpet.
		for (int s:SIDES) {
			int x=s*9;
			c.box(x-1,1,-4,x+1,2,-2,Blocks.CUT_RED_SANDSTONE);
			c.box(x,3,-3,x,8,-3,BRONZE);
			c.put(x,9,-3,c.lamp);
			c.box(x,7,-6,x,7,0,OAK);
			for (int t:SIDES) {
				int z=-3+t*3, y=t*s<0 ? 3 : 4;
				c.box(x,y+1,z,x,6,z,Blocks.IRON_CHAIN);
				c.box(x-1,y,z-1,x+1,y,z+1,BRONZE);
				c.put(x+s,y+1,z,t*s<0 ? Blocks.RAW_COPPER_BLOCK : Blocks.GOLD_BLOCK);
			}
		}
	}

	private void choir() {
		for (int s:SIDES) {
			int x=s*11;
			mat(9*s,-24,3,14,Blocks.CUT_SANDSTONE,Blocks.WOOL.yellow());
			// Two ranks of flue pipes with individual feet, mouths and gilded caps.
			for (int i=-5;i<=5;i++) {
				int z=i-17, h=13+Math.abs(i)*2+(i==0 ? 6 : 0);
				c.box(x,1,z,x,4,z,OAK);
				c.box(x,5,z,x,h,z,i%2==0 ? WHITE : Blocks.QUARTZ_PILLAR);
				c.put(x,7,z,BRONZE);
				c.put(x,h,z,Blocks.GOLD_BLOCK);
				c.put(x,h+1,z,Blocks.QUARTZ_SLAB);
				c.put(x-s,4,z,Blocks.CHISELED_SANDSTONE);
				if (i%2==0) c.box(x-s,5,z,x-s,10+Math.abs(i),z,Blocks.CUT_SANDSTONE);
			}
			c.box(9*s,1,-19,9*s,1,-15,Blocks.NOTE_BLOCK);
			// Keep the air above each note block clear so the keyboards play.
			c.box(10*s,1,-19,10*s,1,-15,OAK);
			c.box(10*s,2,-19,10*s,2,-15,Blocks.QUARTZ_SLAB);
			for (int i : new int[]{-19,-17,-16}) c.put(10*s,2,i,Blocks.POLISHED_BLACKSTONE_SLAB);
			c.stair(7*s,1,-17,Blocks.SPRUCE_STAIRS,s<0 ? Direction.EAST : Direction.WEST);
			for (int z : new int[]{-7,-2,4,9}) {
				for (int i=7;i<11;i++) c.stair(i*s,1,z,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
				c.put(11*s,1,z,OAK);
				candles(11*s,2,z,z==9 ? 4 : 2);
			}
			c.put(7*s,1,-9,Blocks.LECTERN);
		}
	}

	private void conservatory() {
		for (int s:SIDES) {
			int x=9*s;
			for (int z : new int[]{-23,-10,3}) {
				c.box(x-2,1,z,x+2,1,z+5,Blocks.MOSS_BLOCK);
				for (int d : SIDES) {
					c.box(x+2*d,1,z,x+2*d,1,z+5,Blocks.SPRUCE_SLAB);
					c.box(x+d,2,z+1,x+d,4,z+1,Blocks.OAK_FENCE);
					c.box(x+d,2,z+4,x+d,4,z+4,Blocks.OAK_FENCE);
					c.box(x+d,5,z,x+d,5,z+5,Blocks.DARK_OAK_PLANKS);
					for (int i=1;i<=4;i++) {
						Block pot=i==2 ? Blocks.POTTED_OAK_SAPLING : i==4 ? Blocks.POTTED_FERN : Blocks.POTTED_DANDELION;
						c.put(x+d,2,z+i,i==1 || i==4 ? Blocks.OAK_FENCE : pot);
						c.put(x+d,6,z+i,(s*i+z)%3==0 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.AZALEA_LEAVES);
					}
				}
				c.box(x,1,z+1,x,1,z+4,Blocks.WATER);
				c.put(x,1,z,Blocks.COMPOSTER);
				c.put(x,1,z+5,Blocks.BARREL);
				c.put(x,2,z+5,Blocks.LANTERN);
				c.box(x,5,z,x,5,z+5,Blocks.SPRUCE_SLAB);
				c.put(x,5,z+3,Blocks.VERDANT_FROGLIGHT);
			}
		}
	}

	private void shipwright() {
		// The port side of a cutter, supported by two cradles. Its keel rises toward the bow.
		for (int i=-8;i<=8;i++) {
			int z=i-13, rise=i*i/24;
			int w=2-Math.max(0,Math.abs(i)-6);
			if (i==-5 || i==4) c.box(-12,1,z,-6,1,z,OAK);
			c.box(-9,2+rise,z,-9,3+rise,z,OAK);
			c.box(-9-w,3+rise,z,-9+w,3+rise,z,Blocks.SPRUCE_PLANKS);
			for (int s:SIDES) {
				c.put(-9+s*w,4+rise,z,Blocks.DARK_OAK_PLANKS);
				c.put(-9+s*w,5+rise,z,Blocks.DARK_OAK_SLAB);
			}
		}
		c.box(-9,4,-15,-9,16,-15,BEECH);
		c.box(-9,14,-20,-9,14,-10,OAK);
		for (int j=-4;j<=4;j++) {
			int z=-15+j;
			for (int h=7+Math.abs(j)/2;h<=13;h++) {
				int x=-8+(h-7)*(13-h)/5;
				c.box(-8,h,z,x,h,z,h==11 || j==0 ? Blocks.WOOL.lightBlue() : Blocks.WOOL.white());
				if (h==13) c.put(-8,14,z,OAK);
			}
		}
		c.box(-9,15,-15,-9,16,-11,Blocks.WOOL.cyan());
		for (int z : new int[]{-22,-12,1,8}) {
			c.box(8,1,z-2,9,1,z+2,Blocks.SPRUCE_PLANKS);
			c.put(8,1,z,Blocks.CARTOGRAPHY_TABLE);
			c.put(8,2,z+1,Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE);
			c.put(9,2,z-2,Blocks.LANTERN);
			c.put(9,2,z+2,Blocks.FLOWER_POT);
			seat(11,z);
		}
	}

	private void chartRoom() {
		for (int s:SIDES) {
			int x=s*9;
			mat(x,-23,3,17,Blocks.DEEPSLATE_TILES,Blocks.WOOL.blue());
			for (int z:new int[]{-22,-7,5}) {
				c.box(x,1,z-1,x,1,z+1,Blocks.BOOKSHELF);
				c.put(x,1,z,Blocks.CARTOGRAPHY_TABLE);
				c.put(x,2,z+1,Blocks.LECTERN);
				candles(x,2,z-1,3);
				seat(x+2*s,z);
			}
			c.box(x-1,1,-16,x+1,2,-12,Blocks.CHISELED_DEEPSLATE);
			c.box(x,3,-14,x,9,-14,Blocks.POLISHED_BLACKSTONE_WALL);
			// A cross section through two offset celestial globes, one showing the polar axis.
			int h=s==1 ? 10 : 9;
			for (int a=-5;a<=5;a++) for (int b=-5;b<=5;b++) {
				int r=a*a+b*b;
				if (r>=18 && r<=29) c.put(x,h+a,-14+b,BRONZE);
				if (r<=10) {
					int t=r<5 ? 2 : 1;
					c.box(x-t,h+a,-14+b,x+t,h+a,-14+b,a==s*b ? c.lamp : Blocks.STAINED_GLASS.blue());
				}
				if (a==b*s && r<32) c.put(x,h+a,-14+b,Blocks.GOLD_BLOCK);
			}
			c.put(x,h+5,-14,c.lamp);
		}
	}

	private void loomRoom() {
		for (int s:SIDES) {
			int x=s*9;
			for (int z:new int[]{-20,-9,4}) {
				Block yarn=z==-20 ? Blocks.WOOL.pink() : z==-9 ? Blocks.WOOL.magenta() : Blocks.WOOL.purple();
				c.box(x,1,z-3,x,1,z+3,Blocks.CHERRY_PLANKS);
				for (int t:SIDES) {
					c.box(x,2,z+t*3,x,7,z+t*3,OAK);
					c.put(x,8,z+t*3,Blocks.CHERRY_SLAB);
					c.put(x,2,z+t*2,Blocks.FLOWER_POT);
				}
				c.box(x,7,z-2,x,7,z+2,BEECH);
				for (int i=-2;i<=2;i++) {
					int drop=3+Math.floorMod(z+i*s,3);
					c.box(x,drop,z+i,x,6,z+i,yarn);
					c.put(x,6-Math.abs(i),z+i,Blocks.WOOL.white());
				}
				c.put(x,1,z,Blocks.LOOM);
				seat(x+2*s,z);
				c.put(x+2*s,1,z+2,Blocks.BARREL);
				c.put(x+2*s,2,z+2,z==4 ? Blocks.POTTED_ALLIUM : Blocks.LANTERN);
			}
		}
	}
}
