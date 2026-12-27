package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The library's long reading wings surround a book market under the blossom trees. */
final class PetalCrown extends HighCourt {
	PetalCrown(KingdomCanvas c) {
		super(c);
	}

	@Override void build() {
		hall(35,Blocks.DARK_OAK_PLANKS);
		for (int s : SIDES) {
			tower(29*s,-61,10,80,Blocks.DARK_OAK_PLANKS);
			c.box(27*s,1,-51,31*s,5,-49,Blocks.AIR);
			readingRoom(s);
			bench(20*s,-10,Blocks.CRAFTING_TABLE);
			bench(21*s,7,Blocks.CARTOGRAPHY_TABLE);
			stall(s,36,Blocks.LOOM);
			stall(s,51,Blocks.CARTOGRAPHY_TABLE);
			stall(s,65,Blocks.LECTERN);
			grove(37*s,38,17);
			grove(49*s,57,13);
			grove(62*s,40,18);
			grove(76*s,24,13);
			grove(50*s,-56,19);
			grove(68*s,-50,16);
		}
		portico();
	}

	// A low, lantern-lit porch continues the book stalls as far as the library doors.
	private void portico() {
		if (!c.near(-36,21,36,32)) return;
		for (int x=-35;x<=35;x++) {
			int a=Math.abs(x);
			int h=12+Math.max(0,11-a);
			int gable=56-a;
			if (!c.near(x-1,21,x+1,32)) continue;
			c.box(x,0,23,x,0,30,Blocks.SPRUCE_PLANKS);
			c.box(x,h-1,23,x,h,31,Blocks.DARK_OAK_PLANKS);
			c.box(x,h-1,31,x,h+1,31,BEAM);
			if (a>11) {
				c.box(x,9,24,x,h,30,Blocks.SPRUCE_PLANKS);
				c.box(x,3,23,x,6,23,Blocks.BOOKSHELF);
				c.box(x,gable-4,23,x,gable,23,Blocks.SPRUCE_PLANKS);
				c.box(x,11,30,x,11,31,Blocks.CHERRY_PLANKS);
			}
			if (a%8==3 && a>=11) {
				c.box(x-1,1,28,x+1,2,30,STONE);
				c.box(x,3,29,x,h,29,BEAM);
				c.box(x,8,27,x,9,31,BEAM);
				lantern(x,8,31,3);
			}
			if (a<11 && a>5) c.box(x,10,30,x,h-1,30,Blocks.STRIPPED_DARK_OAK_WOOD);
		}
		for(int i=-8;i<=8;i++) for(int j=-8;j<=8;j++) {
			int d=i*i+j*j;
			if (d>72) continue;
			Block pane = d>52 ? BEAM : i==j || i==-j ? Blocks.STAINED_GLASS.pink()
					: d<9 ? Blocks.PEARLESCENT_FROGLIGHT : c.glass;
			c.box(i,39+j,22,i,39+j,23,pane);
		}
		for (int s : SIDES) {
			c.box(8*s,1,29,9*s,13,30,BEAM);
			c.box(8*s,1,29,9*s,2,30,STONE);
			c.box(11*s,7,30,34*s,7,30,BEAM);
			for (int x=15;x<=31;x+=8) {
				c.box((x-2)*s,1,27,(x+2)*s,1,27,Blocks.DARK_OAK_PLANKS);
				c.put(x*s,2,27,Blocks.LECTERN);
				c.put((x+2)*s,2,27,Blocks.LANTERN);
			}
		}
	}

	private void readingRoom(int s) {
		if (!c.near(s<0?-76:31,-36,s<0?-31:76,12)) return;
		c.box(36*s,0,-32,72*s,0,8,Blocks.SPRUCE_PLANKS);
		c.box(36*s,6,-32,72*s,6,8,Blocks.DARK_OAK_PLANKS);
		for (int x=36;x<=72;x++) {
			int a=x*s;
			int peak=30-Math.abs(x-54);
			for (int z : new int[]{-32,8}) {
				c.box(a,1,z,a,peak,z,x%6==0?BEAM:Blocks.STRIPPED_BIRCH_LOG);
				c.box(a,1,z-Integer.signum(z),a,5,z-Integer.signum(z),x%6==0?BEAM:Blocks.BOOKSHELF);
			}
			c.box(a,peak,-34,a,peak+1,10,Blocks.DARK_OAK_PLANKS);
			if (x%6==0) c.box(a,5,-32,a,5,8,BEAM);
		}
		c.box(72*s,1,-32,72*s,12,8,BEAM);
		c.box(71*s,1,-31,71*s,5,7,Blocks.BOOKSHELF);
		for (int z : new int[]{-32,8}) {
			window(54*s,z,9,24,5,false);
			for (int x=42;x<=66;x+=12) readingLight(x*s,z,false);
		}
		for (int z=-24;z<=0;z+=12) readingLight(72*s,z,true);
		for (int z=-28;z<=4;z+=8) {
			c.box(36*s,5,z,71*s,5,z,BEAM);
			for (int x=42;x<=66;x+=6) lantern(x*s,5,z,2);
			for (int x : new int[]{45,63}) c.box(x*s,1,z,x*s,5,z,BEAM);
			if (z==-12) continue;
			for (int x : new int[]{39,57}) {
				c.box(x*s,1,z-2,x*s,4,z+2,Blocks.BOOKSHELF);
				c.box(x*s,5,z-2,x*s,5,z+2,BEAM);
			}
		}
		for (int z : new int[]{-22,-2}) {
			bench(50*s,z,Blocks.LECTERN);
			bench(65*s,z,Blocks.CARTOGRAPHY_TABLE);
		}
		c.box(30*s,0,-13,70*s,0,-11,Blocks.WOOL.purple());
		c.box(33*s,1,-14,38*s,4,-10,Blocks.AIR);
		c.box(34*s,7,-14,38*s,11,-10,Blocks.AIR);
		c.box(52*s,1,7,56*s,5,8,Blocks.AIR);
		c.box(52*s,0,-10,56*s,0,8,Blocks.WOOL.magenta());
	}

	private void readingLight(int x,int z,boolean side) {
		int s=side?Integer.signum(x):Integer.signum(z);
		for (int i=-2;i<=2;i++) {
			int a=x+(side?0:i), b=z+(side?i:0);
			for (int h=2;h<=4;h++) {
				Block glass = Math.abs(i)+Math.abs(h-3)==1 ? Blocks.STAINED_GLASS.pink() : c.glass;
				c.put(a,h,b,glass);
				c.put(a-(side?s:0),h,b-(side?0:s),Blocks.AIR);
			}
		}
	}

	private void stall(int s,int z,Block station) {
		for (int i=-4;i<=4;i++) {
			int y=7-Math.abs(i)/2;
			Block fabric = Math.floorMod(i,4)<2 ? Blocks.WOOL.purple() : Blocks.WOOL.white();
			c.box(9*s,y,z+i,19*s,y,z+i,fabric);
			c.put(9*s,y-1,z+i,fabric);
		}
		for (int k : SIDES) {
			for (int x : new int[]{10,18}) c.box(x*s,1,z+k*4,x*s,5,z+k*4,BEAM);
			c.put(11*s,2,z+k*3,Blocks.LANTERN);
			c.stair(15*s,1,z+k,Blocks.SPRUCE_STAIRS,s<0?Direction.WEST:Direction.EAST);
		}
		c.box(11*s,1,z-3,11*s,1,z+3,Blocks.SPRUCE_PLANKS);
		c.put(11*s,1,z,station);
		c.box(18*s,1,z-3,18*s,3,z+3,Blocks.BOOKSHELF);
		c.put(17*s,1,z-2,Blocks.BARREL);
	}
}
