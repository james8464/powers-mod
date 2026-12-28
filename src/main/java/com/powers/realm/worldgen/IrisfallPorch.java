package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.CrownLandmarks.SIDES;
import static com.powers.realm.worldgen.RealmLandscape.hash;

/** A flowering lantern, a public reading veranda and the covered walk between the archive towers.
 * The street vendors rent the low bays on either side of the arrival avenue. */
final class IrisfallPorch {
	private static final Block BEAM=Blocks.DARK_OAK_WOOD, CEDAR=Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block PINK=Blocks.CHERRY_PLANKS, PLUM=Blocks.DYED_TERRACOTTA.purple();
	private static final Block PLASTER=Blocks.SMOOTH_SANDSTONE, SHADE=Blocks.DARK_OAK_PLANKS;
	private static final Block TILE=Blocks.DEEPSLATE_TILES, SLAB=Blocks.DARK_OAK_SLAB;
	private static final Block LAMP=Blocks.OCHRE_FROGLIGHT, BRICK=Blocks.TUFF_BRICKS;
	private static final Block BLOSSOM=Blocks.CHERRY_LEAVES, LEAF=Blocks.FLOWERING_AZALEA_LEAVES;
	private static final Block PETAL=Blocks.STAINED_GLASS.pink(), VIOLET=Blocks.STAINED_GLASS.purple();
	private final HighCourt hall;
	private final KingdomCanvas c;

	IrisfallPorch(HighCourt hall) {
		this.hall=hall;
		c=hall.c;
	}

	void build() {
		arcade();
		flower();
		bay();
		lantern();
		bookshop();
		market();
		skywalk();
	}

	private void arcade() {
		if (!c.near(-37,21,37,39)) return;
		for (int x=-35;x<=35;x++) {
			int d=Math.abs(x);
			c.box(x,0,23,x,0,34,d%8==4?BEAM:Blocks.SPRUCE_PLANKS);
			c.box(x,11,23,x,12,34,BEAM);
			c.put(x,11,35,PINK);
			c.put(x,12,35,SHADE);
			if (d<11) {
				c.box(x,10,22,x,15,34,Blocks.AIR);
				int h=20-d*d/12;
				c.box(x,h,22,x,h+1,36,SHADE);
				c.box(x,h-1,36,x,h+2,37,BEAM);
				c.put(x,h,38,PINK);
				c.put(x,h+1,38,Blocks.CHERRY_SLAB);
				c.box(x,h-3,33,x,h-2,34,CEDAR);
				if (d>6) c.box(x,12,32,x,h-2,33,BEAM);
			} else {
				c.put(x,13,34,Blocks.SPRUCE_SLAB);
				c.box(x,14,22,x,14,31,Blocks.SPRUCE_PLANKS);
				c.box(x,15,31,x,15,32,SHADE);
				if (d%2==0) c.put(x,16,32,Blocks.DARK_OAK_FENCE);
				c.put(x,17,32,SLAB);
				if (d%6==0) pendant(x,11,34,5);
			}
		}
		for (int s : SIDES) {
			for (int i=10;i<=34;i+=8) {
				int x=i*s;
				c.box(x-1,1,30,x+1,3,32,BRICK);
				c.box(x,4,31,x,12,31,BEAM);
				c.box(x,5,32,x,10,32,CEDAR);
				c.box(x-1,10,31,x+1,11,32,PINK);
				hall.brace(x,8,31,x-3*s,11,31,BEAM);
				hall.brace(x,8,31,x+3*s,11,31,BEAM);
				c.box(x,10,29,x,11,35,BEAM);
				c.box(x,1,33,x,2,33,BRICK);
				c.put(x,3,33,Blocks.LANTERN);
			}
			c.box(8*s,1,33,9*s,14,35,BEAM);
			c.box(8*s,3,36,8*s,12,36,CEDAR);
			c.line(8*s,8,35,s,15,35,PINK);
			c.line(8*s,9,35,s,16,35,BEAM);
			c.box(6*s,17,33,6*s,17,37,BEAM);
			pendant(6*s,17,37,6);
			c.box(8*s,1,33,10*s,2,36,BRICK);
			for (int i=14;i<=30;i+=8) {
				c.box((i-2)*s,1,28,(i+2)*s,1,28,Blocks.SPRUCE_PLANKS);
				c.put(i*s,1,28,Blocks.LECTERN);
				c.put((i+2)*s,2,28,Blocks.LANTERN);
				c.box((i-2)*s,1,23,(i+2)*s,5,23,Blocks.BOOKSHELF);
			}
		}
	}

	/** A backlit cherry blossom, with each petal picked out in two shades of stained glass. */
	private void flower() {
		if (!c.near(-17,20,17,36)) return;
		for (int x=-14;x<=14;x++) {
			if (!c.near(x,20,x,34)) continue;
			for (int j=-14;j<=14;j++) {
				int r=x*x+j*j;
				if (r>191) continue;
				int y=39+j;
				double petal=Math.cos(5*Math.atan2(x,j));
				Block b=r<7?LAMP:r<18?PINK:r>159?BEAM:r>135?CEDAR:
						r>115?PETAL:petal>.2 && r<88+petal*22 ? PETAL:VIOLET;
				c.box(x,y,22,x,y,r>159?30:r>135?28:24,b);
				if (r<18 || petal>.18 && r<100 || r>115 && r<135) c.put(x,y,21,Blocks.PEARLESCENT_FROGLIGHT);
				if (petal<-.84 && r>22 && r<=115) c.put(x,y,25,BEAM);
				if (r>135 && r<159 && petal>.8) c.put(x,y,29,PINK);
			}
		}
		for (int i=-16;i<=16;i++) {
			int d=Math.abs(i), y=58-d+Math.max(0,d-12);
			c.box(i,y-1,23,i,y+1,31,PLUM);
			c.box(i,y-2,31,i,y+1,32,BEAM);
			c.put(i,y,33,PINK);
			c.put(i,y+1,33,Blocks.CHERRY_SLAB);
			c.box(i,24,23,i,25,31,SHADE);
			c.put(i,24,32,PINK);
			if (d<14) {
				c.put(i,26,30,Blocks.MOSS_BLOCK);
				c.put(i,27,30,d%4==1?Blocks.ALLIUM:Blocks.FLOWERING_AZALEA);
				c.box(i,24-hash(i,15)%4,33,i,24,33,d<6 ? LEAF:BLOSSOM);
			}
			if (d%5==1) pendant(i,24,31,3);
		}
		for (int s : SIDES) {
			c.box(s*13,13,27,s*14,46,29,BEAM);
			c.box(s*13,20,30,s*13,46,30,CEDAR);
			c.line(s*13,17,31,s*6,24,31,PINK);
			c.line(s*13,18,31,s*6,25,31,BEAM);
		}
		hall.finial(0,59,29,6);
	}

	private void bay() {
		if (!c.near(12,13,36,36)) return;
		for (int x=14;x<=34;x++) {
			int d=Math.abs(x-24), y=36-d+d*d/20;
			c.box(x,15,27,x,y,27,d%4==0 ? BEAM:PLASTER);
			c.box(x,y,15,x,y+1,33,PLUM);
			c.box(x,y-1,33,x,y+1,34,BEAM);
			c.put(x,y,35,PINK);
			c.put(x,y+1,35,Blocks.CHERRY_SLAB);
			if (d==10) c.box(x,15,22,x,y,27,BEAM);
			if (d<8) c.box(x,15,22,x,25,26,Blocks.AIR);
			if (d>8) c.box(x,12,31,x,14,32,CEDAR);
			if (d%4==0) {
				c.box(x,15,28,x,y-1,28,CEDAR);
				hall.brace(x,y-6,29,x,y-1,33,BEAM);
				c.box(x,y-2,27,x,y-1,34,BEAM);
				pendant(x,y-2,34,5);
			}
			c.box(x,13-hash(x,17)%3,35,x,13,35,d<5?LEAF:BLOSSOM);
			c.put(x,13,34,BEAM);
		}
		for (int i=0;i<2;i++) {
			int x=20+i*8;
			hall.window(x,27,17,31,4,false);
			c.box(x-3,16,28,x+3,16,29,BEAM);
			c.box(x-3,17,29,x+3,17,29,LEAF);
			c.put(x,18,29,Blocks.LANTERN);
		}
		hall.brace(16,22,29,22,28,29,BEAM);
		hall.brace(32,22,29,26,28,29,BEAM);
		c.box(28,32,19,30,45,21,BRICK);
		c.box(27,44,18,31,44,22,BEAM);
		c.put(29,46,20,SLAB);
	}

	private void lantern() {
		int x=-24,z=25;
		if (!c.near(-36,13,-12,37)) return;
		for (int i=-10;i<=10;i++) for (int j=-10;j<=10;j++) {
			int d=i*i+j*j;
			if (d>110 || !c.near(x+i,z+j,x+i,z+j)) continue;
			int a=x+i,v=z+j;
			if (d<81) {
				c.put(a,14,v,SHADE);
				c.box(a,15,v,a,31,v,Blocks.AIR);
				continue;
			}
			boolean stud=i==0 || j==0 || Math.abs(Math.abs(i)-Math.abs(j))<=1;
			c.box(a,15,v,a,36,v,stud?BEAM:PLASTER);
			if (!stud && d<100) {
				c.box(a,18,v,a,30,v,Math.abs(i+j)%3==0 ? PETAL:VIOLET);
				c.put(a,25,v,PINK);
			}
			if (!stud && d>=100) c.box(a,18,v,a,30,v,Blocks.AIR);
		}
		for (int y : new int[]{14,16,31,34}) hall.course(x,y,z,8,11,y==16?PINK:BEAM);
		for (int i=0;i<8;i++) {
			double angle=i*Math.PI/4;
			int u=x+(int)Math.round(Math.sin(angle)*10),v=z+(int)Math.round(Math.cos(angle)*10);
			c.box(u,14,v,u,34,v,BEAM);
			c.box(u,28,v,u,32,v,CEDAR);
			// Stepped tie beams meet the centre post edge to edge even on the diagonals.
			int lastX=u,lastZ=v;
			for (int j=1;j<=10;j++) {
				int tx=u+(x-u)*j/10,tz=v+(z-v)*j/10;
				c.box(lastX,32-j/5,lastZ,tx,32-(j-1)/5,tz,BEAM);
				lastX=tx;
				lastZ=tz;
			}
			c.box(u,14,v,u,16,v,BLOSSOM);
		}
		c.box(x+7,15,z-1,x+11,20,z+1,Blocks.AIR);
		c.box(x-9,30,z,x+9,30,z,BEAM);
		c.box(x,30,z-9,x,30,z+9,BEAM);
		hall.chandelier(x,30,z,8);
		cap(x,z,35,12,24);
	}

	private void cap(int x,int z,int y,int r,int rise) {
		for (int h=0;h<=rise;h++) {
			int radius=Math.max(1,(int)Math.round(r*Math.pow(1-h/(double)rise,1.5)));
			hall.course(x,y+h,z,Math.max(0,radius-2),radius,h<2 ? BEAM:h==3 ? PINK:h<7 ? PLUM:SHADE);
			for (int s : SIDES) {
				c.put(x+radius*s,y+h,z,BEAM);
				c.put(x,y+h,z+radius*s,BEAM);
				if (radius<4) continue;
				int i=radius*7/10, j=CrownLandmarks.chord(radius,i);
				for (int t : SIDES) c.put(x+i*s,y+h,z+j*t,h==4?PINK:BEAM);
			}
		}
		hall.finial(x,y+rise,z,6);
	}

	private void pendant(int x,int y,int z,int drop) {
		c.box(x,y-drop+1,z,x,y-1,z,Blocks.IRON_CHAIN);
		c.put(x,y-drop,z,LAMP);
		c.put(x,y-drop-1,z,SLAB);
	}

	private void bookshop() {
		if (!c.near(-31,36,-10,68)) return;
		c.box(-28,0,39,-13,0,66,Blocks.SPRUCE_PLANKS);
		c.box(-28,1,40,-28,9,65,CEDAR);
		for (int x=-30;x<=-11;x++) {
			int y=15-Math.abs(x+21)*2/3;
			c.box(x,y,37,x,y+1,68,Math.abs(x+21)>7 ? BEAM:PLUM);
			for (int z : new int[]{37,47,58,68}) {
				c.box(x,y-1,z,x,y+2,z,BEAM);
				c.put(x,y,z-1,PINK);
			}
			for (int z : new int[]{39,66}) {
				c.box(x,8,z,x,y-1,z,Math.abs(x)%4==0 ? BEAM:PLASTER);
			}
		}
		for (int z : new int[]{39,47,57,65}) {
			c.box(-14,1,z,-14,11,z,BEAM);
			c.box(-28,1,z,-28,10,z,BEAM);
			c.box(-28,9,z,-13,9,z,BEAM);
			c.line(-14,6,z,-17,9,z,PINK);
			pendant(-14,9,z,4);
			c.box(-14,1,z,-14,2,z,BRICK);
			if (z==65) continue;
			c.box(-27,1,z+1,-27,6,z+7,Blocks.BOOKSHELF);
			c.box(-16,1,z+2,-16,1,z+6,Blocks.DARK_OAK_PLANKS);
			c.put(-16,1,z+4,z==47 ? Blocks.CARTOGRAPHY_TABLE:Blocks.LECTERN);
			c.put(-16,2,z+2,Blocks.LANTERN);
			c.stair(-19,1,z+4,Blocks.SPRUCE_STAIRS,Direction.WEST);
			c.box(-26,1,z+4,-23,4,z+4,Blocks.BOOKSHELF);
		}
		for (int z=37;z<=67;z++) {
			c.box(-13,8,z,-11,8,z,SHADE);
			c.put(-11,9,z,Blocks.CHERRY_SLAB);
			if ((z-38)%10<=3) c.box(-11,7-hash(z,12)%3,z,-11,8,z,LEAF);
		}
	}

	private void market() {
		if (!c.near(10,37,28,70)) return;
		// An open-sided loom stand and a much smaller writing desk, separated by a resting oak.
		for (int j=-5;j<=5;j++) {
			int z=45+j;
			for (int x=12;x<=25;x++) {
				int y=6+(x-12)/4+Math.abs(j)/4;
				Block fabric=Math.abs(j)==5 ? BEAM:Math.abs(j)==4 ? PINK : PLUM;
				c.put(x,y,z,fabric);
				if ((x-12)%4==0 || Math.abs(j)>=4) c.put(x,y-1,z,fabric);
				if (x==12) c.put(x,y-1,z,j%3==0?PINK:fabric);
			}
			c.box(14,1,z,14,1,z,Blocks.SPRUCE_PLANKS);
			c.box(23,1,z,23,2,z,BEAM);
			if (j%3==0) c.put(23,3,z,Blocks.WOOL.pink());
		}
		for (int t : SIDES) {
			c.box(13,1,45+5*t,13,7,45+5*t,BEAM);
			c.box(24,1,45+5*t,24,10,45+5*t,BEAM);
			c.box(13,1,62+4*t,13,8,62+4*t,BEAM);
			c.box(21,1,62+4*t,21,8,62+4*t,BEAM);
			c.box(13,8,62+4*t,21,8,62+4*t,BEAM);
			c.put(14,2,45+3*t,Blocks.LANTERN);
			c.put(14,2,62+3*t,Blocks.LANTERN);
		}
		c.put(14,1,45,Blocks.LOOM);
		c.box(20,1,40,21,3,41,Blocks.WOOL.white());
		c.box(20,1,42,21,2,43,Blocks.WOOL.purple());
		c.put(17,1,49,Blocks.BARREL);
		c.box(14,1,59,14,1,65,SHADE);
		c.put(14,1,62,Blocks.LECTERN);
		c.box(21,1,59,21,4,65,Blocks.BOOKSHELF);
		for (int i=12;i<=22;i++) {
			c.box(i,9,57,i,9,67,i%4==1 ? BEAM:LEAF);
			if (i%3==0) c.box(i,7,57,i,9,57,BLOSSOM);
		}
		c.box(13,1,53,24,1,53,BRICK);
		c.box(13,2,53,24,2,53,LEAF);
		c.box(18,1,54,22,1,54,Blocks.SPRUCE_SLAB);
	}

	private void skywalk() {
		if (!c.near(-43,-75,43,-47)) return;
		// Both tower stairs meet at the fifth landing. Corbels spring from the previous floor.
		for (int x=-20;x<=20;x++) {
			int d=Math.abs(x), y=48-d*d/30;
			c.box(x,49,-64,x,50,-58,SHADE);
			c.box(x,51,-63,x,55,-59,Blocks.AIR);
			for (int s : SIDES) {
				int z=-61+3*s;
				c.box(x,y,z,x,y+2,z,BEAM);
				c.put(x,y+1,z+s,CEDAR);
				if (d%5==0) {
					c.box(x,y,z,x,57,z,BEAM);
					c.put(x,52,z+s,LAMP);
				}
				c.put(x,51,z,Blocks.DARK_OAK_FENCE);
				c.put(x,52,z,PINK);
			}
			for (int z=-5;z<=5;z++) {
				int h=60-Math.abs(z);
				c.box(x,h,-61+z,x,h+1,-61+z,d%8==0?BEAM:PLUM);
				if (Math.abs(z)==5) c.put(x,h,-61+z,PINK);
			}
		}
		int x=-29;
		c.box(x-13,81,-75,x+13,108,-47,Blocks.AIR);
		for (int i=-8;i<=8;i++) {
			for (int s : SIDES) {
				int a=x+8*s;
				c.box(a,81,-61+i,a,94,-61+i,i%4==0 ? BEAM:PETAL);
				c.box(x+i,81,-61+8*s,x+i,94,-61+8*s,i%4==0 ? BEAM:PETAL);
			}
		}
		for (int y : new int[]{83,92}) {
			c.box(x-10,y,-71,x+10,y+1,-51,BEAM);
			c.box(x-7,y,-68,x+7,y+1,-54,Blocks.AIR);
			c.box(x-11,y+2,-72,x+11,y+2,-50,PINK);
			c.box(x-7,y+2,-68,x+7,y+2,-54,Blocks.AIR);
		}
		c.box(x-8,94,-61,x+8,94,-61,BEAM);
		c.box(x,94,-69,x,94,-53,BEAM);
		hall.chandelier(x,94,-61,5);
		cap(x,-61,95,14,28);
	}
}
