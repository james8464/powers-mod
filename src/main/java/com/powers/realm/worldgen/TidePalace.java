package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

/** The two great blue turrets flank a timbered sandstone court with covered garden walks. */
final class TidePalace extends HighCourt {
	TidePalace(KingdomCanvas c) {
		super(c);
	}

	@Override void build() {
		hall(34,c.roof);
		for (int s : SIDES) {
			tower(46*s,12,11,s<0 ? 60 : 80,Blocks.DARK_PRISMARINE);
			tower(43*s,-43,8,40,c.roof);
			walk(s);
			garden(s);
			bench(24*s,-18,Blocks.CARTOGRAPHY_TABLE);
			bench(24*s,-32,Blocks.CRAFTING_TABLE);
			for (int z=-45;z<=17;z++) {
				c.box(8*s,0,z,10*s,0,z,Blocks.WOOL.blue());
				if (z%6==0) c.put(9*s,0,z,Blocks.WOOL.lightBlue());
			}
			for (int z=-26;z<=14;z+=8) {
				c.box(12*s,0,z,13*s,0,z+2,Blocks.GRASS_BLOCK);
				c.put(12*s,1,z,Blocks.CORNFLOWER);
				c.put(13*s,1,z+1,Blocks.BLUE_ORCHID);
				c.put(12*s,1,z+2,Blocks.CORNFLOWER);
			}
		}
		waterGarden();
		seaPorch();
		roofLights();
		new TideLoggia(c).build();
	}

	// A projecting loggia catches the paths around the two pools.
	private void seaPorch() {
		if (!c.near(-35,22,35,37)) return;
		for (int s : SIDES) {
			for (int x : new int[]{8,20,32}) {
				int u=s*x;
				c.box(u-2,0,27,u+2,0,34,Blocks.PRISMARINE_BRICKS);
				c.box(u-1,1,31,u+1,15,33,Blocks.QUARTZ_PILLAR);
				c.box(u-2,1,30,u+2,3,34,c.trim);
				c.box(u-2,13,30,u+2,14,34,c.base);
				c.box(u-1,14,23,u+1,15,34,c.wall);
				c.line(u,9,31,u,14,26,c.base);
				c.put(u,6,34,c.lamp);
				c.put(u,7,34,Blocks.PRISMARINE_BRICK_SLAB);
				lantern(u,14,27,4);
			}
			for (int x : new int[]{14,26}) {
				arch(s*x,10,32,6,false,c.wall);
				c.box(s*(x-4),0,23,s*(x+4),0,33,Blocks.CUT_SANDSTONE);
				for (int i=-5;i<=5;i++) {
					int u=s*x+i;
					c.put(u,17,34,Math.abs(i)%4==0 ? c.lamp : c.wall);
					c.put(u,18,34,Blocks.PRISMARINE_WALL);
				}
				for (int u : new int[]{x-3,x+3}) {
					c.put(u*s,1,31,Blocks.CUT_SANDSTONE);
					c.put(u*s,2,31,Blocks.POTTED_FLOWERING_AZALEA);
				}
			}
			for (int u=0;u<=34;u++) {
				int x=u*s;
				int peak=19+Math.max(0,10-u);
				if (u>=10) {
					c.box(x,16,23,x,16,34,c.trim);
					c.box(x,17,23,x,17,33,Blocks.QUARTZ_BRICKS);
					c.box(x,18,24,x,18,31,c.roof);
				} else {
					c.box(x,peak-1,23,x,peak,34,c.roof);
					c.box(x,peak-2,34,x,peak,35,c.trim);
					c.put(x,peak-1,36,c.wall);
				}
			}
			c.box(9*s,16,32,9*s,20,34,c.wall);
			finial(9*s,20,34,5);
			for (int i=1;i<10;i++) {
				int y=30-i;
				if (i%3==0) lantern(i*s,22-i,33,3);
				c.box(i*s,22-i,32,i*s,y-3,33,i%3==0 ? c.wall : c.glass);
			}
		}
		arch(0,13,32,8,false,c.wall);
		c.box(0,21,32,0,27,33,c.wall);
		finial(0,29,34,8);
	}

	// Gabled windows set into the copper roof; the glazing follows the vent all the way through.
	private void roofLights() {
		for (int s : SIDES) for (int z : new int[]{-38,-14,10}) {
			if (!c.near(s*22-10,z-7,s*22+10,z+7)) continue;
			for (int i=-6;i<=6;i++) {
				int y=55-Math.abs(i);
				c.box(29*s,37,z+i,29*s,y,z+i,Math.abs(i)==6 ? c.trim : c.wall);
				c.box(12*s,y,z+i,31*s,y+1,z+i,c.roof);
				c.box(30*s,y-1,z+i,31*s,y+1,z+i,c.trim);
				if (Math.abs(i)==6) c.box(17*s,39,z+i,29*s,y,z+i,c.wall);
				if (Math.abs(i)<4) c.box(21*s,40,z+i,28*s,46,z+i,Blocks.AIR);
			}
			window(29*s,z,40,51,4,true);
			c.box(30*s,39,z-4,30*s,39,z+4,c.base);
			finial(30*s,56,z,5);
		}
	}

	private void waterGarden() {
		for (int s : SIDES) {
			for (int i=18;i<=62;i++) {
				if (!c.near(i*s,26,i*s,67)) continue;
				for (int z=26;z<=67;z++) {
					double d=Math.hypot((i-40)/22.0,(z-46)/20.0) + .14*RealmLandscape.noise(i*s,z,8);
					if (d>1 || Math.hypot(i-28,z-43)<5 || Math.hypot(i-48,z-54)<5) continue;
					int seed=RealmLandscape.hash(i*s,z);
					if (Math.abs(i-46)<=2) {
						c.put(i*s,0,z,Blocks.SPRUCE_PLANKS);
						if (i!=46 && Math.abs(i-46)==2 && z%7==0) {
							c.put(i*s,1,z,Blocks.STRIPPED_SPRUCE_LOG);
							c.put(i*s,2,z,Blocks.LANTERN);
						}
					} else if (d>.85) c.put(i*s,0,z,seed%3==0 ? Blocks.SAND : Blocks.GRAVEL);
					else {
						c.put(i*s,0,z,Blocks.WATER);
						if (seed%41==1) c.put(i*s,1,z,Blocks.LILY_PAD);
					}
				}
			}
			for (int x : new int[]{8,21,32}) {
				int h=63-x;
				c.box(x*s-1,2,24,x*s+1,h,26,Blocks.QUARTZ_BRICKS);
				c.box(x*s-2,1,23,x*s+2,4,27,Blocks.DARK_PRISMARINE);
				for (int y=10; y<h-3; y+=10) {
					c.box(x*s-2,y,24,x*s+2,y,27,Blocks.PRISMARINE_BRICKS);
					c.put(x*s,y+1,27,Blocks.SEA_LANTERN);
				}
				finial(x*s,h,25,5);
			}
		}
	}

	private void walk(int s) {
		c.box(36*s,0,-34,48*s,0,0,Blocks.BIRCH_PLANKS);
		for (int x=35;x<=49;x++) {
			int y=15-Math.abs(x-42);
			c.box(x*s,y,-35,x*s,y+1,1,c.roof);
		}
		for (int z=-33;z<=-1;z+=8) {
			for (int x : new int[]{36,48}) {
				c.box(x*s,1,z,x*s,9,z,Blocks.OAK_WOOD);
				c.box(x*s,1,z,x*s,2,z,STONE);
			}
			c.box(36*s,9,z,48*s,9,z,Blocks.OAK_WOOD);
			lantern(42*s,9,z,3);
			c.box(35*s,1,z-1,35*s,2,z+1,Blocks.BOOKSHELF);
		}
		c.box(40*s,1,1,44*s,5,1,Blocks.AIR);
		c.box(41*s,1,-35,45*s,5,-35,Blocks.AIR);
		c.box(33*s,1,-17,36*s,5,-13,Blocks.AIR);
		for (int z : new int[]{-12,-25}) {
			c.box(47*s,1,z-2,47*s,1,z+2,Blocks.OAK_PLANKS);
			for (int i=-1;i<=1;i++) c.stair(46*s,1,z+i,Blocks.OAK_STAIRS,s==1?Direction.WEST:Direction.EAST);
			c.put(47*s,2,z,Blocks.LANTERN);
		}
	}

	private void garden(int s) {
		for (int i=0;i<6;i++) {
			int x=s*(65+(i*5)%10);
			int z=-58+21*i;
			grove(x,z,15+(i*7)%10);
		}
		grove(28*s,43,17);
		grove(48*s,54,14);
		for (int z=27;z<=63;z++) {
			for (int x=10;x<=17;x++) {
				int seed=RealmLandscape.hash(x*s,z);
				c.put(x*s,0,z,x==10 || x==17 ? STONE : Blocks.GRASS_BLOCK);
				if (x>10 && x<17 && seed%3==0) c.put(x*s,1,z,seed%2==0?Blocks.CORNFLOWER:Blocks.BLUE_ORCHID);
			}
			if (z%9==0) {
				c.put(10*s,1,z,Blocks.CHISELED_STONE_BRICKS);
				c.put(10*s,2,z,Blocks.LANTERN);
			}
		}
	}
}
