package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;

import static net.minecraft.world.level.block.Blocks.ANDESITE;
import static net.minecraft.world.level.block.Blocks.AZALEA_LEAVES;
import static net.minecraft.world.level.block.Blocks.CHISELED_STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.COBBLESTONE;
import static net.minecraft.world.level.block.Blocks.FLOWERING_AZALEA_LEAVES;
import static net.minecraft.world.level.block.Blocks.MOSSY_COBBLESTONE;
import static net.minecraft.world.level.block.Blocks.MOSSY_STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.MOSS_BLOCK;
import static net.minecraft.world.level.block.Blocks.OAK_LEAVES;
import static net.minecraft.world.level.block.Blocks.OXEYE_DAISY;
import static net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE;
import static net.minecraft.world.level.block.Blocks.POLISHED_TUFF;
import static net.minecraft.world.level.block.Blocks.SEA_LANTERN;
import static net.minecraft.world.level.block.Blocks.SHORT_GRASS;
import static net.minecraft.world.level.block.Blocks.SMOOTH_STONE;
import static net.minecraft.world.level.block.Blocks.STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.STONE_BRICK_SLAB;
import static net.minecraft.world.level.block.Blocks.TUFF_BRICKS;
import static net.minecraft.world.level.block.Blocks.WOOL;

/** The eight ferry doors set into one pale curtain wall. The raised gardens and carved
 * stems leave an open arcade between neighbouring colours, all the way to the village. */
final class PrismRelief {
	private PrismRelief() {}

	private static final Block[] PETALS={WOOL.red(),WOOL.orange(),WOOL.yellow(),WOOL.lime(),
			WOOL.lightBlue(),WOOL.blue(),WOOL.magenta(),WOOL.white()};

	static void carve(KingdomCanvas c,int x,int z,int offset,int d,int spring,int hue,Block stone,Block glass) {
		int u=Math.abs(offset);
		if (u<9) {
			// Three offset orders. A continuous coloured lining hides the sides of the obsidian frame.
			if(d< -3 || d>7) return;
			int under=spring+Math.max(0,1-d);
			if(d>=0) {
				c.box(x,under,z,x,31,z,STONE_BRICKS);
				c.put(x,under,z,d==0 || d==3 ? POLISHED_ANDESITE : ANDESITE);
				if (d>=4 && d<=6) c.put(x,spring-1,z,stone);
			} else {
				c.box(x,under,z,x,under+2,z,d==-2 ? ANDESITE : SMOOTH_STONE);
				c.put(x,under+3,z,STONE_BRICK_SLAB);
			}
			if (d==4 || d==3) c.put(x,spring-2,z,d==4 ? stone : glass);
			if (u==8 && d>=-2) {
				c.box(x,1,z,x,under,z,d==3 ? glass : d==4 ? stone : d==-1 ? SMOOTH_STONE : STONE_BRICKS);
				c.box(x,1,z,x,3,z,TUFF_BRICKS);
			}
			if (d==-3 && u<=1) {
				c.box(x,26,z,x,29,z,CHISELED_STONE_BRICKS);
				c.put(x,27,z,u==0 ? SEA_LANTERN : stone);
			}
		} else if (u>=17) {
			if(d<0 || d>7) return;
			int arch=16-Math.max(0,20-u)*2;
			c.box(x,arch,z,x,31,z,STONE_BRICKS);
			c.put(x,arch,z,d%3==0 ? POLISHED_ANDESITE : MOSSY_STONE_BRICKS);
			if (d==0 || d==7) for(int y=arch+2;y<=30;y++) {
				c.put(x,y,z,stonework(x,y,z));
			}
		} else {
			int face=u==9 || u==16 ? -3 : u==10 || u==15 ? -2 : 0;
			if (d>=face && d<=7) {
				c.box(x,1,z,x,31,z,STONE_BRICKS);
				c.box(x,1,z,x,3,z,TUFF_BRICKS);
				if (d==face || d==7) for(int y=3;y<=30;y++) {
					c.put(x,y,z,face==-3 ? SMOOTH_STONE : stonework(x,y,z));
				}
				if (d==face && u==9) {
					c.box(x,6,z,x,24,z,stone);
					c.put(x,25,z,SEA_LANTERN);
				}
				if (d==face && u==16) c.box(x,11,z,x,27,z,POLISHED_ANDESITE);
			}
			if(d<face && d>=face-2 && u<=10) {
				c.box(x,1,z,x,3+face-d,z,POLISHED_TUFF);
				c.put(x,4+face-d,z,STONE_BRICK_SLAB);
			}
		}
		if(d>=-1 && d<=8) {
			c.put(x,30,z,ANDESITE);
			c.put(x,31,z,STONE_BRICKS);
			c.put(x,32,z,d<=0 || d>=7 ? POLISHED_ANDESITE : SMOOTH_STONE);
			if (d==0 || d==7) {
				c.put(x,33,z,STONE_BRICK_SLAB);
				if (u%4<2) {
					c.box(x,33,z,x,34,z,STONE_BRICKS);
					c.put(x,35,z,STONE_BRICK_SLAB);
				}
			}
		}
		if(u>=9 && u<=16 && d>=-8 && d<=0) {
			garden(c,x,z,offset,d,hue,stone,glass);
		}
	}

	private static Block stonework(int x,int y,int z) {
		double moss=RealmLandscape.noise(x+y/3,z-y,5)+.2*RealmLandscape.noise(x,z+y,2);
		return moss>.37 ? y<8 ? MOSSY_COBBLESTONE : MOSSY_STONE_BRICKS :
				moss<-.4 ? ANDESITE : moss<.13 ? COBBLESTONE : STONE_BRICKS;
	}

	// A climbing rose trained up each jamb. The two stems part at different heights,
	// with a mix of open flowers and buds. Petals stand clear of the green espalier.
	private static void garden(KingdomCanvas c,int x,int z,int offset,int d,int hue,Block stone,Block glass) {
		int u=Math.abs(offset),seed=RealmLandscape.hash(x,z);
		if(d< -5) {
			c.put(x,0,z,MOSS_BLOCK);
			c.put(x,1,z,d==-6 ? AZALEA_LEAVES : seed%4==0 ? OXEYE_DAISY : SHORT_GRASS);
			if(d==-6 && u!=16) c.put(x,2,z,seed%6==0 ? FLOWERING_AZALEA_LEAVES : OAK_LEAVES);
			return;
		}
		int high=offset<0 ? 20+hue%4 : 24-(hue+1)%5;
		int fork=offset<0 ? 10-hue%3 : 12+hue%3;
		for (int y=1;y<=high+3;y++) {
			int stalk=13+(int)Math.round(1.48*Math.sin((y+2*hue+offset/9)*.36));
			if(d>=-4 && d<=-2 && y<=high && Math.abs(stalk-u)<= (d==-4 ? 0 : 1)) {
				c.put(x,y,z,d==-2 ? MOSS_BLOCK : OAK_LEAVES);
			}
			if(d>=-4 && (y==fork-3 || y==high-4) && u>=11 && u<=15)
				c.put(x,y,z,d==-4 ? AZALEA_LEAVES : MOSS_BLOCK);
			int a=Math.abs(u-(offset<0 ? 12 : 14)), b=Math.abs(y-high);
			int e=Math.abs(u-(offset<0 ? 14 : 11)), f=Math.abs(y-fork);
			if(b>f) { a=e; b=f; }
			if(a*a+b*b>6 || d==0) continue;
			if(d==-5 && a+b>1) continue;
			Block petal=d==-5 ? glass : d==-4 && a+b<2 ? SEA_LANTERN :
					d==-4 && a*b>0 ? PETALS[hue] : stone;
			c.put(x,y,z,petal);
		}
	}
}
