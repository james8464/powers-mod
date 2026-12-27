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
			tower(46*s,12,11,80,Blocks.DARK_PRISMARINE);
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
