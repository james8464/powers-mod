package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.WEST;
import static net.minecraft.world.level.block.Blocks.ANDESITE;
import static net.minecraft.world.level.block.Blocks.BLACKSTONE;
import static net.minecraft.world.level.block.Blocks.CHISELED_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.CHISELED_STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.CRACKED_STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.CUT_COPPER;
import static net.minecraft.world.level.block.Blocks.CUT_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_FENCE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_TILES;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_TILE_SLAB;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_TILE_STAIRS;
import static net.minecraft.world.level.block.Blocks.DYED_TERRACOTTA;
import static net.minecraft.world.level.block.Blocks.END_ROD;
import static net.minecraft.world.level.block.Blocks.GOLD_BLOCK;
import static net.minecraft.world.level.block.Blocks.IRON_CHAIN;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.MAGMA_BLOCK;
import static net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE;
import static net.minecraft.world.level.block.Blocks.POLISHED_DEEPSLATE;
import static net.minecraft.world.level.block.Blocks.SMOOTH_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.SMOOTH_STONE;
import static net.minecraft.world.level.block.Blocks.SPRUCE_STAIRS;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.STONE_BRICK_SLAB;
import static net.minecraft.world.level.block.Blocks.STRIPPED_DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_SPRUCE_WOOD;
import static net.minecraft.world.level.block.Blocks.TUFF;
import static net.minecraft.world.level.block.Blocks.TUFF_BRICKS;

/** A splintered sun court. The impact sheared through the eastern belfry,
 * the second and third vaults and the benches on that side of the nave. */
final class ImpactCourt {
	private static final int[] SIDES={-1,1};
	private static final int[] ARCH={120,119,118,117,116,115,114,112,110,107,104,99};
	private static final Block BRASS=CUT_COPPER.waxed().exposed();
	private static final Block HONEY=DYED_TERRACOTTA.yellow();
	private static final Block SUN=STAINED_GLASS.yellow();
	private static final Block EMBER=STAINED_GLASS.orange();
	private static final Block GLOW=OCHRE_FROGLIGHT;

	private ImpactCourt() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-39,-80,39,-32)) return;
		paving(c);
		for (int s:SIDES) {
			aisle(c,s);
			belfry(c,22*s,-43,s<0?131:127,s>0);
			belfry(c,21*s,-71,s<0?118:125,false);
		}
		if (c.near(-16,-76,16,-35)) {
			gable(c,-74,-1);
			gable(c,-38,1);
			vault(c);
			seat(c);
			fall(c);
		}
	}

	private static void paving(KingdomCanvas c) {
		for (int x=Math.max(-30,c.minX);x<=Math.min(30,c.minX+15);x++)
			for (int z=Math.max(-78,c.minZ);z<=Math.min(-32,c.minZ+15);z++) {
				int a=Math.abs(x),v=Math.abs(z+65),seed=RealmLandscape.hash(x,z);
				if (a>14 && z>-36 || z<-74 && a<12) continue;
				int radius=a*a+v*v;
				Block p=seed%6==0?CRACKED_STONE_BRICKS:STONE_BRICKS;
				if (a<13 && z<=-38) p=a%4==0 || z%4==0?POLISHED_ANDESITE:SMOOTH_STONE;
				if (radius<=49) p=radius>=36?BRASS:a==v || a*v==0?HONEY:CUT_SANDSTONE;
				else if (a<=3 && z>=-65)
					p=a==3?POLISHED_DEEPSLATE:a==2?CUT_SANDSTONE:a==0 && z%6==0?CHISELED_SANDSTONE:HONEY;
				c.put(x,92,z,p);
			}
	}

	private static void aisle(KingdomCanvas c,int s) {
		if (!c.near(s<0?-39:4,-78,s<0?-4:39,-33)) return;
		int x=14*s;
		for (int z=-74;z<=-38;z++) {
			int bay=Math.floorMod(z+74,9),u=Math.abs(bay-4);
			int h=s>0 && z>=-59 && z<=-45?96+Math.abs(z+53)+(RealmLandscape.hash(x,z)&3):114;
			c.box(x-s,93,z,x+s,95,z,TUFF_BRICKS);
			c.box(x,96,z,x,h,z,STONE_BRICKS);
			if (u<3) {
				int y=Math.min(h,110-u*u);
				c.box(x,96,z,x,y,z,bay==4?POLISHED_ANDESITE:bay==3 || bay==5?SUN:EMBER);
				c.put(x,96,z,CHISELED_STONE_BRICKS);
				c.put(x,y+1,z,CUT_SANDSTONE);
			}
			if (h==114) {
				c.box(x-s,112,z,x+s,112,z,BRASS);
				c.box(x-s,113,z,x+s,114,z,STONE_BRICKS);
			}
			if (bay!=0) continue;
			c.box(11*s,93,z-1,16*s,Math.min(h,98),z+1,TUFF_BRICKS);
			c.box(12*s,96,z-1,15*s,h,z+1,STONE_BRICKS);
			c.box(11*s,95,z,11*s,h,z,POLISHED_ANDESITE);
			c.box(10*s,95,z-1,10*s,96,z+1,CHISELED_STONE_BRICKS);
			c.put(10*s,97,z,GLOW);
			if (h<110 || z==-74 || z==-38) continue;
			// Paired flying braces meet a freestanding pier beyond the clerestory.
			for (int i=0;i<=12;i++) {
				int y=111-i/2-i*i/25;
				c.box((15+i)*s,y,z,(15+i)*s,y+1,z,STONE_BRICKS);
				c.put((15+i)*s,y+2,z,DEEPSLATE_TILE_SLAB);
				if (i<8) c.box((15+i)*s,y-6,z,(15+i)*s,y-5,z,ANDESITE);
			}
			c.box(25*s,93,z-2,29*s,98,z+2,TUFF_BRICKS);
			c.box(26*s,99,z-1,28*s,106,z+1,STONE_BRICKS);
			c.box(26*s,107,z-1,28*s,107,z+1,CHISELED_STONE_BRICKS);
			c.box(27*s,108,z,27*s,111,z,HONEY);
			c.put(27*s,112,z,GLOW);
			c.put(27*s,113,z,END_ROD);
		}
		// Read the lean of the surviving choir stalls from the centre aisle.
		for (int z=-57;z<=-42;z+=3) {
			if (s>0 && z<-45) continue;
			for (int i=5;i<=9;i++) c.stair(i*s,93,z,SPRUCE_STAIRS,net.minecraft.core.Direction.SOUTH);
			c.put(5*s,93,z,DARK_OAK_PLANKS);
			c.put(9*s,93,z,DARK_OAK_PLANKS);
			c.put(9*s,94,z,LANTERN);
		}
	}

	private static void gable(KingdomCanvas c,int z,int s) {
		for (int x=-14;x<=14;x++) {
			int a=Math.abs(x),h=128-a;
			int start=s<0 || a>7?93:110-a-a*a/8;
			c.box(x,start,z-1,x,h,z+1,STONE_BRICKS);
			if (a<=7 && s>0) {
				c.box(x,start,z-2,x,start+1,z+2,CUT_SANDSTONE);
				c.put(x,start+2,z+2,BRASS);
			}
			for (int y=107;y<=123;y++) {
				int v=Math.abs(y-115),r=a*a+v*v;
				if (r>64) continue;
				Block glass=r>=48?CHISELED_STONE_BRICKS:r>=37?CUT_SANDSTONE:
						r<5?GLOW:a==v || v*a==0?BRASS:r<20?SUN:EMBER;
				c.box(x,y,z-1,x,y,z+1,glass);
				if (r>=48) c.put(x,y,z+2*s,SMOOTH_SANDSTONE);
			}
			if (a>=8 && a<=10) {
				c.box(x,101,z+2*s,x,115,z+2*s,a==9?HONEY:CUT_SANDSTONE);
				c.put(x,100,z+2*s,BRASS);
				if (a==9) c.put(x,99,z+2*s,HONEY);
			}
			c.box(x,h,z+2*s,x,h+1,z+2*s,POLISHED_DEEPSLATE);
			c.put(x,h+2,z+2*s,BRASS);
		}
		for (int side:SIDES) {
			c.box(side*7,93,z+2*s,side*8,101,z+3*s,TUFF_BRICKS);
			c.box(side*7,97,z+3*s,side*8,100,z+3*s,POLISHED_ANDESITE);
			c.put(side*7,98,z+3*s,GLOW);
			c.box(side*7,102,z+2*s,side*8,102,z+3*s,CHISELED_STONE_BRICKS);
		}
	}

	private static void vault(KingdomCanvas c) {
		for (int x=-16;x<=16;x++) {
			int a=Math.abs(x),y=130-a;
			for (int z=-76;z<=-36;z++) {
				int strain=(x-8)*(x-8)+(z+53)*(z+53);
				int edge=strain+(RealmLandscape.hash(x,z)&31);
				if (edge<156) continue;
				if (a<=11 && (z+74)%9==0) {
					int spring=ARCH[a];
					c.box(x,spring,z,x,y-2,z,STONE_BRICKS);
					c.box(x,spring,z-1,x,spring+1,z+1,SMOOTH_SANDSTONE);
					c.put(x,spring-1,z,BRASS);
				}
				c.put(x,y-1,z,edge<188?BLACKSTONE:STRIPPED_SPRUCE_WOOD);
				if (x==0 || (z+74)%9==0) {
					c.put(x,y,z,POLISHED_DEEPSLATE);
					c.put(x,y+1,z,BRASS);
				} else if (edge>=182) c.stair(x,y,z,DEEPSLATE_TILE_STAIRS,x>0?WEST:EAST);
			}
		}
		c.box(0,110,-65,0,118,-65,IRON_CHAIN);
		c.box(-2,110,-65,2,110,-65,BRASS);
		c.box(0,110,-67,0,110,-63,BRASS);
		for (int side:SIDES) {
			c.put(2*side,109,-65,GLOW);
			c.put(0,109,-65+2*side,GLOW);
		}
	}

	private static void seat(KingdomCanvas c) {
		for (int s:SIDES) {
			c.box(4*s,93,-68,5*s,99,-66,SMOOTH_SANDSTONE);
			c.box(4*s,100,-68,5*s,100,-66,CHISELED_SANDSTONE);
			c.box(4*s,101,-68,5*s,102,-66,BRASS);
			c.box(4*s,98,-66,4*s,99,-66,GLOW);
			c.box(3*s,103,-68,4*s,104,-66,CUT_SANDSTONE);
			c.box(s,104,-68,3*s,105,-66,CUT_SANDSTONE);
			c.box(s,93,-66,s,95,-65,CUT_SANDSTONE);
			c.put(s,95,-65,CHISELED_SANDSTONE);
			c.box(2*s,93,-67,2*s,97,-67,HONEY);
			c.put(2*s,98,-67,GLOW);
			c.put(2*s,99,-67,END_ROD);
		}
		c.box(0,105,-68,0,106,-66,BRASS);
		c.put(0,105,-66,GLOW);
		c.box(0,93,-66,0,98,-66,HONEY);
		c.put(0,99,-66,CHISELED_SANDSTONE);
		c.put(0,93,-65,GOLD_BLOCK);
		// A corner of the dais gave way. Keep the central gold tile within reach.
		for (int x=1;x<=7;x++) for (int z=-67;z<=-61;z++) {
			int n=RealmLandscape.hash(x,z),dist=Math.abs(x-4)+Math.abs(z+64);
			if (dist>4 || x==1 && z<-64) continue;
			int high=93+Math.max(0,5-dist-(n&1));
			c.box(x,93,z,x,high,z,(n&2)==0?CRACKED_STONE_BRICKS:ANDESITE);
			if ((n&3)==1) c.put(x,high+1,z,STONE_BRICK_SLAB);
		}
		c.line(1,94,-62,6,98,-66,POLISHED_ANDESITE);
		c.put(2,93,-61,CHISELED_SANDSTONE);
	}

	private static void fall(KingdomCanvas c) {
		for (int x=4;x<=14;x++) for (int z=-59;z<=-46;z++) {
			int d=Math.abs(x-10)+Math.abs(z+52),seed=RealmLandscape.hash(x,z);
			if (d>5+(seed&3)) continue;
			int y=93+Math.max(0,4-d/2-(seed&3));
			c.box(x,92,z,x,y,z,d<3?BLACKSTONE:seed%2==0?TUFF:CRACKED_STONE_BRICKS);
			if (seed%5==0) c.put(x,y+1,z,DEEPSLATE_TILE_SLAB);
			if (d<=2 && seed%3==0) c.put(x,y,z,MAGMA_BLOCK);
		}
		c.line(4,94,-57,13,98,-50,STRIPPED_DARK_OAK_WOOD);
		c.line(7,95,-47,14,99,-52,STRIPPED_SPRUCE_WOOD);
	}

	private static void belfry(KingdomCanvas c,int x,int z,int crown,boolean broken) {
		if (!c.near(x-9,z-9,x+9,z+9)) return;
		for (int i=-9;i<=9;i++) for (int j=-9;j<=9;j++) {
			int a=Math.abs(i),b=Math.abs(j),u=x+i,v=z+j;
			int span=Math.max(a,b),offset=Math.min(a,b);
			int radius=Math.max(span,(a+b+3)/2);
			if (radius>9) continue;
			boolean pier=offset>=3 && radius>=6;
			boolean cut=broken && j>=-1 && i<=3;
			int top=cut?crown-5+i-j+(RealmLandscape.hash(u,v)&3):crown;
			if (radius<=8) {
				c.box(u,92,v,u,95,v,TUFF_BRICKS);
				c.put(u,96,v,CHISELED_STONE_BRICKS);
				c.put(u,97,v,STONE_BRICK_SLAB);
			}
			if (radius<=6 || radius==7 && pier) {
				if (radius>=5) {
					c.box(u,97,v,u,top,v,pier?POLISHED_ANDESITE:STONE_BRICKS);
					if (radius==6 && offset<3) {
						int head=Math.min(top-1,crown-3-offset*2);
						c.box(u,101,v,u,head,v,offset==0?HONEY:SUN);
						c.put(u,head+1,v,SMOOTH_SANDSTONE);
						for (int band=107;band<head-2;band+=7) {
							c.put(u,band,v,BRASS);
							if (offset==0) c.put(u,band+1,v,GLOW);
						}
						c.put(u,100,v,CHISELED_STONE_BRICKS);
					}
					if (radius==5 && offset<=2) c.box(u,101,v,u,top-1,v,offset==0?GLOW:SMOOTH_SANDSTONE);
					if (pier) {
						for (int band=104;band<top-4;band+=7) {
							c.put(u,band,v,CHISELED_STONE_BRICKS);
							c.put(u,band+1,v,TUFF_BRICKS);
						}
						c.put(u,99,v,CHISELED_STONE_BRICKS);
						c.put(u,top-2,v,CHISELED_STONE_BRICKS);
					}
				}
				if (!cut) c.put(u,crown-1,v,STONE_BRICKS);
			}
			if (cut) continue;
			if (radius>=6 && radius<=8) {
				int base=crown-3+(radius-6);
				c.box(u,base,v,u,crown+1,v,STONE_BRICKS);
				c.put(u,base,v,CHISELED_STONE_BRICKS);
			}
			if (radius==9) {
				c.put(u,crown,v,BRASS);
				c.put(u,crown+1,v,POLISHED_ANDESITE);
				boolean raised=offset<=1 || offset>=4 && offset<=6;
				if (raised) {
					c.box(u,crown+2,v,u,crown+3,v,STONE_BRICKS);
					c.put(u,crown+4,v,STONE_BRICK_SLAB);
				}
			}
		}
		if (broken) return;
		if (z==-43) {
			c.box(x,crown,z,x,crown+14,z,DARK_OAK_FENCE);
			for (int i=1;i<=8;i++) {
				int shift=i>=3 && i<=6?1:0;
				c.box(x-i,crown+9+shift,z,x-i,crown+13+shift,z,HONEY);
				if (i==3 || i==5) c.put(x-i,crown+11+shift,z,CUT_SANDSTONE);
				if (i==4) c.box(x-i,crown+10+shift,z,x-i,crown+12+shift,z,CUT_SANDSTONE);
			}
			c.put(x,crown+15,z,GLOW);
			return;
		}
		for (int i=-6;i<=6;i++) for (int j=-6;j<=6;j++) {
			int r=Math.max(Math.abs(i),Math.abs(j));
			int y=crown+3+(6-r)*2;
			c.box(x+i,y-2,z+j,x+i,y,z+j,Math.abs(i)==Math.abs(j)?BRASS:DEEPSLATE_TILES);
			if (r==5) c.box(x+i,crown,z+j,x+i,y-2,z+j,STONE_BRICKS);
		}
		c.box(x,crown+16,z,x,crown+18,z,BRASS);
		c.put(x,crown+19,z,GLOW);
		c.put(x,crown+20,z,END_ROD);
	}
}
