package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.powers.realm.worldgen.RealmLandscape.hash;

/** The empty harness. The gaolers' procession climbs above the cells, facing the hollow visor. */
final class MireHall {
	private static final Block BASALT=Blocks.POLISHED_BLACKSTONE_BRICKS, RED=Blocks.RED_NETHER_BRICKS;
	private static final Block BRASS=Blocks.CUT_COPPER.waxed().exposed(), VERDIGRIS=Blocks.CUT_COPPER.waxed().oxidized();
	private static final Block GRATE=Blocks.COPPER_GRATE.waxed().weathered(), SEAL=Blocks.CHISELED_POLISHED_BLACKSTONE;
	private static final Block RIB=Blocks.STRIPPED_DARK_OAK_WOOD, CHAIN=Blocks.IRON_CHAIN;
	private static final int[] SIDES={-1,1};
	private static final String[] VISOR={
			"    abbba    ",
			"  aaabbbaaa  ",
			" aaaaaaaaaaa ",
			"aacaaaaaaacaa",
			"a   caaac   a",
			"c v  cac  v c",
			"a    aaa    a",
			" aaaac caaaa ",
			"  caa   aac  ",
			"   aaaaaaa   ",
			"   a a a a   "
	};

	private MireHall() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-17,-17,17,17)) return;
		for (int x=c.minX;x<c.minX+16;x++) for (int z=c.minZ;z<c.minZ+16;z++) {
			int r=x*x+z*z;
			if (r>289) continue;
			int n=hash(x,z);
			Block floor=r>=224 || n%13==0?Blocks.MOSSY_STONE_BRICKS:n%5==0?Blocks.CRACKED_DEEPSLATE_BRICKS:Blocks.DEEPSLATE_BRICKS;
			if (z>=11 && Math.abs(x)<=3) {
				int u=Math.abs(x);
				boolean rune=z==14 || u==0 && z!=12 || u==2 && (z==13 || z==15);
				floor=u==3?BASALT:rune?(n%3==0?VERDIGRIS:BRASS):n%7==0?Blocks.NETHER_BRICKS:RED;
			}
			c.put(x,71,z,floor);
			if (z<=-2 && r<=156) {
				int ring=x*x+(z+6)*(z+6);
				c.put(x,82,z,BASALT);
				c.put(x,83,z,r>=133 ? SEAL : ring>=13 && ring<=20 ? BRASS :
						ring<=4?Blocks.POLISHED_BLACKSTONE:n%8==0?Blocks.NETHER_BRICKS:RED);
				if (ring==2) c.put(x,83,z,Blocks.OCHRE_FROGLIGHT);
				if (r>=133 || z==-2 && Math.abs(x)>=4) {
					c.put(x,84,z,Blocks.POLISHED_BLACKSTONE_BRICK_SLAB);
					if (Math.abs(x)==5 || x%9==0) {
						c.put(x,84,z,SEAL);
						c.put(x,85,z,Blocks.SOUL_LANTERN);
					}
				}
			}
		}
		c.put(0,83,-6,Blocks.LODESTONE);
		for (int i=0;i<12;i++) {
			int y=72+i,z=10-i;
			c.box(-3,Math.max(y-2,71),z,3,y-1,z,BASALT);
			for (int x=-2;x<=2;x++) c.stair(x,y,z,Blocks.RED_NETHER_BRICK_STAIRS,Direction.NORTH);
			for (int s:SIDES) {
				c.put(3*s,y,z,i%4==0?BRASS:BASALT);
				if (i%4==0) {
					c.box(3*s,72,z,3*s,y+1,z,SEAL);
					c.put(3*s,y+2,z,Blocks.SOUL_LANTERN);
				} else c.put(3*s,y+1,z,Blocks.POLISHED_BLACKSTONE_BRICK_SLAB);
			}
		}
		c.box(0,114,-9,0,114,12,RIB);
		for (int s:SIDES) {
			for (int z:new int[]{-9,-2,5,12}) pier(c,s,z);
			for (int z:new int[]{-8,-1,6}) {
				int x=s*(z==-8?11:13);
				c.box(x,72,z,x,77,z+4,GRATE);
				c.box(x,78,z,x,78,z+4,BASALT);
				c.box(x,79,z,x,79,z+4,Blocks.BOOKSHELF);
				c.box(x,80,z,x,80,z+4,RIB);
				c.put(x,75,z+2,Blocks.SEA_LANTERN);
				c.put(x-s,75,z+2,GRATE);
			}
			c.box(6*s,72,-7,6*s,81,-7,BASALT);
			c.box(5*s,80,-8,7*s,81,-6,SEAL);
			for (int z:new int[]{-7,-3}) {
				int x=s*(z==-7?6:8);
				c.put(x,84,z,SEAL);
				c.put(x,85,z,Blocks.SOUL_SOIL);
				c.put(x,86,z,Blocks.SOUL_FIRE);
			}
		}
		harness(c);
		books(c);
	}

	private static void pier(KingdomCanvas c,int s,int z) {
		int x=s*(z==12?8:z==-9?11:14);
		c.box(x-s,72,z-1,x+s,74,z+1,BASALT);
		c.box(x,75,z,x,101,z,RIB);
		c.box(x-s,75,z,x-s,99,z,Blocks.DARK_OAK_LOG);
		for (int y:new int[]{75,81,82,96,100}) {
			c.box(x-s,y,z-1,x+s,y,z+1,y==81?BRASS:BASALT);
			c.put(x-2*s,y,z,y==82?Blocks.CHISELED_STONE_BRICKS:SEAL);
		}
		for (int i=0;i<Math.abs(x);i++) {
			int u=x-i*s, y=102+Math.min(8,i*2)+i/3;
			c.box(u,y-2,z,u,y,z,RIB);
			c.put(u,y-1,z+1,i%3==0?BRASS:Blocks.DARK_OAK_PLANKS);
			c.put(u,y-3,z,Blocks.DARK_OAK_SLAB);
		}
		c.box(0,109,z,0,114,z,RIB);
		int h=z==12?78:z==5?84:90;
		c.box(x-3*s,h+1,z,x-3*s,105,z,CHAIN);
		c.state(x-3*s,h,z,Blocks.SOUL_LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING,true));
	}

	private static void harness(KingdomCanvas c) {
		// Project the panes past the cheekbones so both eyes read from the stairs below.
		for (int row=0;row<VISOR.length;row++) for (int x=-6;x<=6;x++) {
			int y=104-row, front=row>=7?-10:-11;
			char ch=VISOR[row].charAt(x+6);
			if (ch==' ' && (row<4 || row>=7)) continue;
			c.box(x,y,-14,x,y,-13,BASALT);
			if (ch=='v') {
				c.put(x,y,-12,Blocks.PEARLESCENT_FROGLIGHT);
				c.box(x,y,-11,x,y,-10,Blocks.STAINED_GLASS.purple());
			} else if (ch==' ') {
				c.box(x,y,-12,x,y,-11,Blocks.CONCRETE.black());
			} else {
				Block bone=ch=='b'?BRASS:ch=='c'?Blocks.CRACKED_STONE_BRICKS:
						hash(x,y)%6==0?Blocks.ANDESITE:Blocks.STONE_BRICKS;
				c.box(x,y,-12,x,y,front,bone);
			}
		}
		for (int s:SIDES) {
			c.box(5*s,104,-11,5*s,123,-11,CHAIN);
			c.box(6*s,99,-11,8*s,99,-11,BRASS);
			c.put(8*s,100,-11,Blocks.SOUL_LANTERN);
			c.put(2*s,104,-12,BRASS);
			c.box(2*s,105,-12,2*s,105,-10,SEAL);
			c.put(2*s,105,-9,Blocks.OCHRE_FROGLIGHT);
			c.put(2*s,105,-8,GRATE);
			c.put(5*s,103,-11,BRASS);
			c.box(4*s,90,-9,4*s,105,-9,CHAIN);
			c.box(3*s,89,-10,5*s,90,-8,VERDIGRIS);
			c.box(3*s,88,-10,5*s,88,-8,BRASS);
			c.box(4*s,85,-9,4*s,87,-9,BASALT);
			c.put(4*s,85,-8,SEAL);
			for (int y=85;y<=91;y++) {
				int w=y<=87?2:3;
				c.box(w*s,y,-11,w*s,y,-9,VERDIGRIS);
				c.put(w*s,y,-8,y==85 || y==91?BRASS:GRATE);
			}
			c.box(s,86,-11,s,90,-11,BASALT);
			c.put(s,89,-10,Blocks.SOUL_LANTERN);
		}
		c.box(-2,85,-9,2,85,-9,BRASS);
		c.put(0,85,-8,SEAL);
	}

	private static void books(KingdomCanvas c) {
		// A broken spiral, with loose folios drifting away from the gallery.
		for (int i=0;i<27;i++) {
			double angle=i*.39;
			int x=(int)Math.round(10*Math.cos(angle)),z=(int)Math.round(10*Math.sin(angle));
			if (z< -5 || x*x+z*z<64) continue;
			int y=82+i;
			int dx=Math.abs(x)<7?1:0,dz=1-dx;
			c.box(x-dx,y,z-dz,x+dx,y,z+dz,Blocks.BOOKSHELF);
			c.box(x-dx,y+1,z-dz,x+dx,y+1,z+dz,Blocks.DARK_OAK_SLAB);
			if (i%3==0) c.put(x,y-1,z,Blocks.OCHRE_FROGLIGHT);
			if (i%4==1) c.put(x/2+Integer.signum(x),y+2,z/2,Blocks.BOOKSHELF);
		}
	}
}
