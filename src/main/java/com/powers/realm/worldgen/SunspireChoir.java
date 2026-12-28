package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import static net.minecraft.world.level.block.Blocks.CUT_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.DYED_TERRACOTTA;
import static net.minecraft.world.level.block.Blocks.END_ROD;
import static net.minecraft.world.level.block.Blocks.GOLD_BLOCK;
import static net.minecraft.world.level.block.Blocks.SANDSTONE;
import static net.minecraft.world.level.block.Blocks.SANDSTONE_SLAB;
import static net.minecraft.world.level.block.Blocks.SMOOTH_QUARTZ;
import static net.minecraft.world.level.block.Blocks.SMOOTH_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.TUFF_BRICKS;

/** Stone flyers carry two levels of thrust out over the library roofs. The east end
 * opens into a fan of gilded finials, with daylight visible between the ribs. */
final class SunspireChoir extends CrownSculpture {
	private static final Block HONEY=CUT_SANDSTONE;
	private static final Block PALE=SMOOTH_SANDSTONE;
	private static final Block OCHRE=DYED_TERRACOTTA.yellow();

	SunspireChoir(KingdomCanvas c) { super(c); }

	@Override void build() {
		for (int s:SIDES) {
			if (!c.near(s<0?-85:2,-50,s<0?-2:85,23)) continue;
			bay(s,-40,41,66);
			bay(s,-24,s<0?59:52,78);
			bay(s,-8,47,72);
			bay(s,8,s<0?39:48,65);
			// The lowers are paired around the high crossing rather than centred on the main roof.
			spire(s*37,-24,65,4,s<0?39:28);
			spire(79*s,-24,s<0?69:62,4,s<0?43:30);
			for (int z:new int[]{-40,-8,8}) spire(s*37,z,47,2,19);
		}
	}

	private void bay(int side,int z,int spring,int end) {
		if (!c.near(side<0?-85:2,z-7,side<0?-2:85,z+7)) return;
		int u=side*79;
		// The foot widens as it meets the curtain wall, keeping the desk aisle underneath clear.
		for (int y=1;y<=spring+11;y++) {
			int r=y<=6?5:y<24?4:y<spring?3:2;
			Block stone=y<8?TUFF_BRICKS:y<20?SANDSTONE:y<spring?HONEY:PALE;
			c.box(u-r,y,z-r,u+r,y,z+r,stone);
			c.box(u+r*side,y,z-1,u+r*side,y,z+1,PALE);
			if (y==7 || y==21 || y==spring-4 || y==spring+6) {
				c.box(u-r-1,y,z-r-1,u+r+1,y,z+r+1,HONEY);
				c.box(u-r-1,y+1,z-r-1,u+r+1,y+1,z+r+1,SMOOTH_QUARTZ);
			}
		}
		if (z!=-24) spire(u,z,spring+10,3,17);
		for (int i=0;i<=68;i++) {
			int x=(79-i)*side;
			int y=spring+(end-spring)*i/68;
			int fall=i<17?(17-i)*(17-i)/21:0;
			// The thin upper arch is deeply recessed. Colonnets pick up the lower arch's spandrel.
			c.box(x,y-fall,z-1,x,y+3,z+1,HONEY);
			c.box(x,y+3,z-2,x,y+3,z+2,PALE);
			c.box(x,y+4,z-1,x,y+4,z+1,OCHRE);
			c.put(x,y+5,z,SANDSTONE_SLAB);
			if (i%6==0) {
				c.box(x,y-10,z,x,y-1,z,SMOOTH_SANDSTONE);
				c.put(x,y-1,z+1,c.lamp);
				c.put(x,y-1,z-1,c.lamp);
				c.put(x,y+5,z,GOLD_BLOCK);
				c.put(x,y+6,z,END_ROD);
			}
			int h=y-13+Math.max(0,6-Math.abs(i-26)/5);
			if (i<6 && h<36) continue;
			c.box(x,h,z-1,x,h+3,z+1,PALE);
			c.box(x,h,z-2,x,h,z+2,HONEY);
			c.put(x,h-1,z,SANDSTONE_SLAB);
		}
	}

	private void spire(int x,int z,int y,int r,int height) {
		if (!c.near(x-r-1,z-r-1,x+r+1,z+r+1)) return;
		for (int j=0;j<=height;j++) {
			int w=j<10?r:Math.max(1,r-(j-10)*(r+1)/(height-9));
			Block tile=j<10?SMOOTH_QUARTZ:j<15?OCHRE:j<height-5?HONEY:GOLD_BLOCK;
			course(x,y+j,z,0,w,tile);
			for (int s:SIDES) {
				Block edge=j<2 || j==9?HONEY:j<9?c.glass:j%5==0?GOLD_BLOCK:OCHRE;
				c.put(x+w*s,y+j,z,edge);
				c.put(x,y+j,z+w*s,edge);
			}
			if (j==10 || j==0) course(x,y+j,z,w,w+1,PALE);
			if (j==4) c.put(x,y+j,z,c.lamp);
		}
		c.box(x,y+height+1,z,x,y+height+3,z,GOLD_BLOCK);
		c.put(x,y+height+4,z,END_ROD);
	}
}
