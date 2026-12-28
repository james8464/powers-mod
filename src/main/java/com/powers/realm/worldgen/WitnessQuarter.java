package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;

import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.ALLIUM;
import static net.minecraft.world.level.block.Blocks.ANDESITE;
import static net.minecraft.world.level.block.Blocks.AZALEA_LEAVES;
import static net.minecraft.world.level.block.Blocks.BOOKSHELF;
import static net.minecraft.world.level.block.Blocks.BRICKS;
import static net.minecraft.world.level.block.Blocks.CALCITE;
import static net.minecraft.world.level.block.Blocks.CARTOGRAPHY_TABLE;
import static net.minecraft.world.level.block.Blocks.CHERRY_LEAVES;
import static net.minecraft.world.level.block.Blocks.CHERRY_WOOD;
import static net.minecraft.world.level.block.Blocks.COARSE_DIRT;
import static net.minecraft.world.level.block.Blocks.COBBLESTONE;
import static net.minecraft.world.level.block.Blocks.CRACKED_STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.CUT_COPPER;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_SLAB;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.DARK_PRISMARINE;
import static net.minecraft.world.level.block.Blocks.DARK_PRISMARINE_SLAB;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_BRICKS;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_TILES;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_TILE_SLAB;
import static net.minecraft.world.level.block.Blocks.DIORITE;
import static net.minecraft.world.level.block.Blocks.FERN;
import static net.minecraft.world.level.block.Blocks.FLETCHING_TABLE;
import static net.minecraft.world.level.block.Blocks.FLOWERING_AZALEA_LEAVES;
import static net.minecraft.world.level.block.Blocks.GRASS_BLOCK;
import static net.minecraft.world.level.block.Blocks.GRAVEL;
import static net.minecraft.world.level.block.Blocks.HAY_BLOCK;
import static net.minecraft.world.level.block.Blocks.IRON_CHAIN;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.MOSSY_COBBLESTONE;
import static net.minecraft.world.level.block.Blocks.MOSS_BLOCK;
import static net.minecraft.world.level.block.Blocks.OAK_FENCE;
import static net.minecraft.world.level.block.Blocks.OAK_LEAVES;
import static net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.OXEYE_DAISY;
import static net.minecraft.world.level.block.Blocks.PALE_OAK_LEAVES;
import static net.minecraft.world.level.block.Blocks.PINK_TULIP;
import static net.minecraft.world.level.block.Blocks.POLISHED_CALCITE_BRICKS;
import static net.minecraft.world.level.block.Blocks.POLISHED_CALCITE_SLAB;
import static net.minecraft.world.level.block.Blocks.POLISHED_TUFF;
import static net.minecraft.world.level.block.Blocks.POLISHED_TUFF_SLAB;
import static net.minecraft.world.level.block.Blocks.PRISMARINE_BRICKS;
import static net.minecraft.world.level.block.Blocks.PRISMARINE_WALL;
import static net.minecraft.world.level.block.Blocks.PURPUR_BLOCK;
import static net.minecraft.world.level.block.Blocks.ROOTED_DIRT;
import static net.minecraft.world.level.block.Blocks.SEA_LANTERN;
import static net.minecraft.world.level.block.Blocks.SHORT_GRASS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_FENCE;
import static net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_SLAB;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.STONE;
import static net.minecraft.world.level.block.Blocks.STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.STRIPPED_BIRCH_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_SPRUCE_WOOD;
import static net.minecraft.world.level.block.Blocks.TUFF;
import static net.minecraft.world.level.block.Blocks.TUFF_BRICKS;
import static net.minecraft.world.level.block.Blocks.WOOL;

/** The old roads bend around the orchard and the loom court. Positive local Z is north. */
final class WitnessQuarter {
	private static final Block RIB = STRIPPED_DARK_OAK_WOOD;
	private static final Block WARM = STRIPPED_SPRUCE_WOOD;
	private static final Block STONE = POLISHED_TUFF;
	private static final Block MINT = CUT_COPPER.waxed().oxidized();
	private static final Block OLD = CUT_COPPER.waxed().weathered();
	private static final Block BRASS = CUT_COPPER.waxed().exposed();
	private static final Block SHADE = DARK_PRISMARINE;
	private static final Block LENS = STAINED_GLASS.lightBlue();

	private WitnessQuarter() {}

	static void ground(CourtStone c,int u,int v,int dx,int dz,int style) {
		int x=c.x(),z=c.z(), seed=RealmLandscape.hash(x,z);
		double wear=RealmLandscape.noise(x,z,6)+.25*RealmLandscape.noise(x,z,3);
		int d=Math.min(Math.abs(u-88),Math.min(Math.abs(u-50),Math.abs(u-130)));
		double side=d+RealmLandscape.noise(x,z,12)*1.8;
		double bend=20-Math.abs(dz)+RealmLandscape.noise(x+13,z,11)*1.2;
		double road=Math.min(side,bend);
		boolean avenue=Math.abs(v)<=5;
		boolean doorstep=Math.abs(dx)<=2 && Math.abs(dz)>=9;
		Block paving;
		if (avenue) {
			paving=Math.abs(v)==5 ? SHADE : Math.abs(v)==4 ? PRISMARINE_BRICKS :
					Math.abs(v)==3 && u%9==0 ? SEA_LANTERN : wear<-.38 ? DIORITE : POLISHED_CALCITE_BRICKS;
		} else if (road<2.4 || doorstep) {
			paving=wear<-.38 ? TUFF : wear<-.12 ? COBBLESTONE : wear>.36 ? ANDESITE :
					seed%5==0 ? CRACKED_STONE_BRICKS : STONE_BRICKS;
		} else if (road<3.3+wear*.5) paving=wear<0 ? MOSSY_COBBLESTONE : GRAVEL;
		else paving=wear<-.32 ? MOSS_BLOCK : wear>.55 ? COARSE_DIRT : GRASS_BLOCK;
		c.foundation(paving);
		if (avenue || doorstep || road<=3.15) return;
		boolean yard=Math.abs(dx)>=13 || Math.abs(dz)>=14;
		if (yard || style==6 && Math.abs(dz)>=11) {
			if (Math.abs(dx)==15 && dz==-10) {
				c.set(1,TUFF_BRICKS);
				c.shaft(2,4,SPRUCE_FENCE);
				c.set(5,OCHRE_FROGLIGHT);
				c.set(6,DARK_PRISMARINE_SLAB);
			} else if (wear>.17 && Math.abs(v)>7) {
				int h=wear>.62 ? 2 : 1;
				c.state(1, RealmWilds.persistent(AZALEA_LEAVES));
				if (h==2) c.state(2,RealmWilds.persistent(seed%5==0 ? FLOWERING_AZALEA_LEAVES : OAK_LEAVES));
			} else if (paving!=GRAVEL && seed%4!=0) {
				c.set(1,seed%9==0 ? PINK_TULIP : wear<-.48 ? FERN : seed%7==0 ? OXEYE_DAISY : SHORT_GRASS);
			}
		}
	}

	// Limbs split at different heights. Use overlapping, trailing sprays of blossom rather than a solid cap.
	private static final int[][] BRANCHES = {
			{-6,11,-1,4}, {-3,15,-3,4}, {2,19,0,4}, {6,16,2,4}, {3,11,4,3}, {-3,14,3,3}
	};

	static void orchard(CourtStone c,int x,int z,int style) {
		if ((style&1)!=0) x=-x;
		int dx=Math.abs(x), dz=Math.abs(z), r=dx*dx+dz*dz;
		int seed=RealmLandscape.hash(c.x(),c.z());
		int rise=(style%3)*2;
		Block bark=style%3==0 ? DARK_OAK_WOOD : CHERRY_WOOD;
		Block leaf=style%3==1 ? PALE_OAK_LEAVES : CHERRY_LEAVES;
		if (r<=19) {
			c.set(0,r<=7 ? ROOTED_DIRT : MOSS_BLOCK);
			if (dx<=1 || dz<=1 || dx==dz) c.shaft(1,Math.max(1,6-dx-dz),bark);
			else if (seed%2==0) c.state(1,RealmWilds.persistent(FLOWERING_AZALEA_LEAVES));
		}
		if (dx<=1 && dz<=1) c.shaft(3,8+rise,bark);
		for (int[] limb:BRANCHES) {
			int u=limb[0], h=limb[1]+rise, v=limb[2], width=limb[3];
			if (dx<=Math.abs(u)+1 && dz<=Math.abs(v)+1) {
				for (int i=0;i<=h-6-rise;i++) {
					double t=i/(double)(h-6-rise);
					if (Math.abs(x-Math.round(u*t*t))+(int)Math.abs(z-Math.round(v*t))<=(t<.7?1:0))
						c.shaft(6+rise+i,7+rise+i,bark);
				}
			}
			int d=(x-u)*(x-u)+(z-v)*(z-v);
			int reach=width*width+2-d-seed%4;
			if (reach<0) continue;
			int lo=h-reach/10-(reach<=5 && seed%3==0 ? 2+seed%4 : 0);
			int hi=h+reach/5;
			for (int y=lo;y<=hi;y++) c.state(y,RealmWilds.persistent(leaf));
			if (x==u && z==v) {
				c.shaft(h-4,h-2,IRON_CHAIN);
				c.set(h-5,OCHRE_FROGLIGHT);
				c.set(h-6,DARK_OAK_SLAB);
			}
		}
	}

	static void market(CourtStone c,int x,int z) {
		int a=Math.abs(x), b=Math.abs(z);
		if (a<=3 && b<=4) {
			int d=a*a+b*b;
			if (d<=14) {
				c.set(0,d<9 ? SEA_LANTERN : PRISMARINE_BRICKS);
				c.set(1,d<9 ? LENS : POLISHED_CALCITE_SLAB);
				if (d==0) {
					c.shaft(2,4,PRISMARINE_WALL);
					c.set(5,SEA_LANTERN);
					c.set(6,DARK_PRISMARINE_SLAB);
				}
			}
		}
		if (a<4 || b>11) return;
		int lane=a-8, width=Math.abs(lane);
		int eave=x<0 ? 9 : 12;
		int peak=eave+6-width-(width==4 ? 1 : 0);
		boolean post=b==8 || z==1;
		if (b<=9 && width<=3) {
			c.set(0,width==3 ? RIB : SPRUCE_PLANKS);
			if (post && width==3) {
				c.shaft(1,eave+2,RIB);
				c.shaft(1,2,TUFF_BRICKS);
				c.set(eave,BRASS);
			} else if (b==8 && width<3) {
				c.shaft(eave-1,peak-2,STRIPPED_BIRCH_WOOD);
				c.set(eave-1,RIB);
				if (lane==0) c.shaft(eave,peak-1,RIB);
				if (width==1) c.shaft(eave,eave+2,STAINED_GLASS.orange());
			} else if (width==3 && !post) {
				c.set(eave-1,WARM);
				if (lane>0) {
					c.shaft(1,3,SPRUCE_PLANKS);
					c.shaft(4,6,z%3==0 ? OAK_FENCE : LENS);
				} else if (b<=6 && b>=2) {
					c.set(1,SPRUCE_PLANKS);
					c.set(2,SPRUCE_SLAB);
					if (b==3) c.set(2,x<0 ? CARTOGRAPHY_TABLE : FLETCHING_TABLE);
				}
			}
			if (lane==1 && b<=6 && b>=3) {
				c.shaft(1,b%3+1,x<0 ? BOOKSHELF : z<0 ? HAY_BLOCK : WOOL.magenta());
			}
			if (post) c.set(eave-1,RIB);
		}
		if (b==10 && lane==0) {
			c.shaft(eave-2,peak-2,IRON_CHAIN);
			c.set(eave-3,OCHRE_FROGLIGHT);
		}
		if (b==9 && width<=3) {
			c.set(eave-1,WARM);
			c.shaft(eave-3+(a%2),eave-2,x<0 ? WOOL.magenta() : WOOL.cyan());
		}
		c.set(peak-1,RIB);
		c.set(peak,b>=10 || width==0 ? DEEPSLATE_TILES : x<0 ? PURPUR_BLOCK : MINT);
		if (a==4 && b<=8) {
			c.set(eave-2,Math.floorMod(z,4)<2 ? WOOL.white() : x<0 ? WOOL.purple() : WOOL.cyan());
			c.set(eave-1,SPRUCE_SLAB);
		}
	}

	static void house(CourtStone c,int x,int z,int style) {
		int a=Math.abs(x), b=Math.abs(z);
		int eave=style==3 ? 9 : style==5 ? 12 : 10;
		Block roof=style==5 ? DEEPSLATE_TILES : style==3 ? OLD : MINT;
		Block trim=style==5 ? DEEPSLATE_BRICKS : SHADE;
		Block plaster=style==3 ? STRIPPED_BIRCH_WOOD : style==5 ? CALCITE : POLISHED_CALCITE_BRICKS;
		// Hand-shaped bellcast verge with generous eaves and a timber frame below.
		int peak=eave+12-a-Math.min(a,3)+(a>=9 ? a-9 : 0);
		if (a<=8 && b<=9) {
			c.set(0,SPRUCE_PLANKS);
			if (a==8 || b==9) {
				boolean beam=a==8 ? b==9 || b==4 || b==0 : a==0 || a==4;
				c.shaft(1,b==9 ? peak-1 : eave,beam ? RIB : plaster);
				c.set(1,TUFF_BRICKS);
				c.set(2,STONE);
				c.set(eave-1,RIB);
				c.set(6,WARM);
				if (!beam) {
					c.shaft(3,5,LENS);
					if (eave>=10) c.shaft(7,eave-2,STAINED_GLASS.yellow());
				}
				if (b==9) {
					if (a<=1) {
						c.shaft(1,4,AIR);
						c.set(5,OCHRE_FROGLIGHT);
					}
					if (a<=2) c.shaft(eave+1,eave+4,a==0 ? RIB : STAINED_GLASS.orange());
					if (a==1) c.shaft(eave+5,eave+6,STAINED_GLASS.orange());
					if (a<=4) c.set(eave+5-a,RIB);
				}
			} else {
				if (a==7 && b<=3) {
					c.shaft(1,3,BOOKSHELF);
					c.set(4,SPRUCE_SLAB);
				}
				if (a==5 && b==7) c.set(1,x<0 ? CARTOGRAPHY_TABLE : FLETCHING_TABLE);
				// Tables sit along the side walls, leaving a full-width route between the doors.
				if (a>=3 && a<=5 && b==3) {
					c.set(1,a==4 && x<0 ? CARTOGRAPHY_TABLE:STRIPPED_SPRUCE_WOOD);
					if(a==5) c.set(2,z>0?LANTERN:WOOL.white());
				}
				if (a==4 && (b==2 || b==4)) c.set(1,DARK_OAK_SLAB);
				if (a==6 && b>=5 && b<=7) {
					c.set(1,RIB);
					c.set(2,b==7 ? WOOL.white() : style==3 ? WOOL.yellow() : WOOL.cyan());
				}
				if(a==7 && b>=5 && b<=7) {
					c.shaft(1,3,BOOKSHELF);
					c.set(4,SPRUCE_SLAB);
				}
				if(a==6 && b==4) {
					c.shaft(1,eave-2,RIB);
					c.set(5,BRASS);
				}
				if(a==3 && b==7) {
					c.set(1,STRIPPED_SPRUCE_WOOD);
					c.set(2,LANTERN);
				}
				if (b==4) c.set(eave-1,RIB);
				if (b==4 && a==0) {
					c.shaft(5,eave-2,IRON_CHAIN);
					c.set(4,OCHRE_FROGLIGHT);
				}
			}
		}
		if (a<=10 && b<=11) {
			c.set(peak-1,RIB);
			c.set(peak,b>=10 || a==0 ? trim : roof);
			if (a==0 && b<11) c.set(peak+1,style==5 ? DEEPSLATE_TILE_SLAB : DARK_PRISMARINE_SLAB);
			if (a==10 && (b==3 || b==8)) {
				c.shaft(peak-4,peak-2,IRON_CHAIN);
				c.set(peak-5,OCHRE_FROGLIGHT);
				c.set(peak-6,DARK_OAK_SLAB);
			}
		}
		// Cross gables frame the door. The entry stays open through the whole plot.
		if (b>=10 && a<=4) {
			c.set(0,a==4 ? STONE : SPRUCE_PLANKS);
			if (a==3 && b==12) {
				c.shaft(1,6,RIB);
				c.set(1,TUFF_BRICKS);
				c.set(2,POLISHED_TUFF);
			}
			int hood=9-a;
			c.set(hood-1,WARM);
			c.set(hood,b==13 ? trim : roof);
			if (b==12 && a<=3) {
				c.set(5,RIB);
				if (a==0) c.state(4,LANTERN.defaultBlockState().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HANGING,true));
			}
			if (b==10 && a==4) c.shaft(1,eave+3,RIB);
			if (b==10 && a<=3) {
				c.set(eave,RIB);
				if (a==2) c.shaft(eave+1,eave+3,WARM);
			}
		}
		if ((a==9 && b<=9) || (b==10 && a>=5 && a<=8)) {
			int axis=a==9 ? b : a;
			if (axis==0 || axis==4 || axis>=8) {
				c.shaft(1,eave-1,RIB);
				c.set(1,TUFF_BRICKS);
				c.set(2,STONE);
				c.set(6,BRASS);
			} else {
				c.set(2,DARK_OAK_SLAB);
				c.set(6,SPRUCE_SLAB);
				if (axis==2 || axis==6) {
					c.set(2,ROOTED_DIRT);
					c.set(3,style==5 ? ALLIUM : PINK_TULIP);
				}
				if (axis==1 || axis==5) c.state(3,RealmWilds.persistent(AZALEA_LEAVES));
			}
		}
		if (a==11 && b<=9) {
			if (b==1 || b==8) {
				c.shaft(1,2,STONE);
				c.set(3,LANTERN);
			} else if (b==4 || b==5) {
				c.set(1,MOSS_BLOCK);
				c.state(2,RealmWilds.persistent(FLOWERING_AZALEA_LEAVES));
			}
		}
		if (x>=4 && x<=5 && z>=3 && z<=4) {
			c.shaft(peak-1,eave+12,style==5 ? TUFF_BRICKS : BRICKS);
			c.set(eave+11,STONE);
			c.set(eave+13,POLISHED_TUFF_SLAB);
		}
	}
}
