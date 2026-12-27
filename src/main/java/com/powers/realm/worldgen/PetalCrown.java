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
			tower(29*s,-61,10,s<0 ? 80 : 70,Blocks.DARK_OAK_PLANKS);
			c.box(27*s,1,-51,31*s,5,-49,Blocks.AIR);
			readingRoom(s);
			bench(20*s,-10,Blocks.CRAFTING_TABLE);
			bench(21*s,7,Blocks.CARTOGRAPHY_TABLE);
			stall(s,36+s,Blocks.LOOM);
			stall(s,51,Blocks.CARTOGRAPHY_TABLE);
			stall(s,65-s,Blocks.LECTERN);
			grove(37*s,38,17);
			grove(49*s,57,13);
			grove(62*s,40,18);
			grove(76*s,24,13);
			grove(50*s,-56,19);
			grove(68*s,-50,16);
		}
		IrisfallWings.paint(this);
		portico();
		rose();
		for (int s : SIDES) {
			flowerBay(s);
			gardenWalk(s);
		}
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

	/** Recess the rose within an oak frame. Two lower chords carry the planted sill. */
	private void rose() {
		if (!c.near(-16,22,16,34)) return;
		for (int i=-10;i<=10;i++) for (int j=-10;j<=10;j++) {
			int d=i*i+j*j;
			if (d>110) continue;
			int u=Math.abs(i), v=Math.abs(j);
			boolean petal = Math.abs(u-4)+v<=3 || Math.abs(v-4)+u<=3
					|| (u-4)*(u-4)+(v-4)*(v-4)<=5;
			Block pane=d>90 ? BEAM : d>=74 ? Blocks.STRIPPED_SPRUCE_WOOD
					: d<=4 ? c.lamp : petal ? Blocks.STAINED_GLASS.pink() : c.glass;
			c.box(i,39+j,22,i,39+j,d>90 ? 27 : d>=74 ? 26 : 23,pane);
			if ((u==v || i==0 || j==0) && d>=72) c.put(i,39+j,27,c.lamp);
		}
		for (int s : SIDES) {
			for (int i=0;i<=15;i++) {
				int u=s*i, y=56-i;
				c.box(u,y-1,24,u,y+1,28,BEAM);
				c.box(u,y,29,u,y+1,29,Blocks.CHERRY_PLANKS);
				c.box(u,y-2,28,u,y-2,29,i%4==1 ? c.lamp : BEAM);
				if (i<=12) {
					c.box(u,27,23,u,28,28,BEAM);
					c.box(u,29,27,u,29,28,Blocks.MOSS_BLOCK);
					c.put(u,30,28,i%5==0 ? Blocks.PINK_TULIP : Blocks.FLOWERING_AZALEA);
					if (i%4==0) lantern(u,27,28,3);
				}
			}
			c.box(12*s,13,23,13*s,42,25,BEAM);
			c.line(12*s,18,26,4*s,26,26,Blocks.CHERRY_PLANKS);
			c.line(12*s,20,26,19*s,27,26,BEAM);
			c.box(9*s,2,31,9*s,15,32,Blocks.STRIPPED_SPRUCE_WOOD);
			c.line(9*s,9,32,2*s,16,32,BEAM);
			c.line(9*s,10,32,2*s,17,32,Blocks.CHERRY_PLANKS);
			lantern(6*s,12,32,4);
		}
		finial(0,57,27,6);
	}

	// Tall projecting reading bays with a shingle hood over the market and hanging blossoms.
	private void flowerBay(int s) {
		int x=22*s;
		if (!c.near(x-10,11,x+10,34)) return;
		for (int i=-9;i<=9;i++) {
			int a=x+i,y=39-Math.abs(i);
			c.box(a,13,27,a,y,27,Math.abs(i)%4==0 ? BEAM : Blocks.STRIPPED_OAK_WOOD);
			c.box(a,y,12,a,y+1,30,c.roof);
			c.box(a,y-1,30,a,y+2,30,BEAM);
			c.box(a,14,22,a,14,29,Blocks.SPRUCE_PLANKS);
			c.put(a,15,29,Blocks.DARK_OAK_FENCE);
			if (Math.abs(i)==9) c.box(a,14,22,a,y,27,BEAM);
			else if (Math.abs(i)<6) c.box(a,15,22,a,27,26,Blocks.AIR);
			if (Math.abs(i)==7) {
				c.box(a,13,28,a,y,28,BEAM);
				c.line(a,24,29,x,31,29,BEAM);
				lantern(a,31,30,5);
			}
			int drop=Math.floorMod(RealmLandscape.hash(a,29),5);
			c.box(a,14-drop,31,a,14,31,drop>1 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.CHERRY_LEAVES);
			c.put(a,14,30,BEAM);
		}
		window(x,27,16,33,5,false);
		c.box(x-5,15,28,x+5,15,28,Blocks.CHERRY_PLANKS);
		c.put(x,16,28,Blocks.LANTERN);
		finial(x,40,28,6);
	}

	private void gardenWalk(int s) {
		for (int z=39;z<=56;z++) {
			c.box(32*s,0,z,36*s,0,z,z%4==0 ? BEAM : Blocks.CHERRY_PLANKS);
			if ((z-39)%5!=0) continue;
			for (int x : new int[]{31,37}) c.box(x*s,1,z,x*s,7,z,BEAM);
			c.box(30*s,7,z,38*s,7,z,BEAM);
			lantern(34*s,7,z,2);
		}
		for (int i=0;i<=6;i++) {
			int x=(31+i)*s;
			c.box(x,8,38,x,8,56,i%3==0 ? BEAM : Blocks.FLOWERING_AZALEA_LEAVES);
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
			if (station==Blocks.CARTOGRAPHY_TABLE) y+=2-Math.abs(i)/2;
			Block fabric = Math.floorMod(i,4)<2 ? Blocks.WOOL.purple() : Blocks.WOOL.white();
			if (station==Blocks.LOOM) fabric=i%3==0 ? Blocks.WOOL.pink() : Blocks.WOOL.magenta();
			if (station==Blocks.CARTOGRAPHY_TABLE) fabric=Math.abs(i)==4 ? BEAM : Blocks.CHERRY_PLANKS;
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
		if (station==Blocks.LOOM) {
			c.box(13*s,1,z-3,15*s,2,z-3,Blocks.WOOL.pink());
			c.put(13*s,3,z-3,Blocks.WOOL.magenta());
		} else if (station==Blocks.CARTOGRAPHY_TABLE) {
			c.box(13*s,1,z+3,17*s,4,z+3,BEAM);
			c.box(14*s,2,z+2,16*s,3,z+2,Blocks.BOOKSHELF);
		} else {
			c.box(12*s,1,z-3,12*s,3,z-2,Blocks.BOOKSHELF);
			c.put(11*s,2,z+2,Blocks.POTTED_ALLIUM);
		}
	}
}
