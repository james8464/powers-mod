package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.CrownLandmarks.SIDES;
import static com.powers.realm.worldgen.HighCourt.BEAM;
import static com.powers.realm.worldgen.RealmLandscape.hash;

/** The library's two trades share the upper reading walk. The east conservatory grows dyes;
 * high side windows in the west bring daylight to the illuminators' benches. */
final class IrisfallWings {
	private static final Block PINK = Blocks.CHERRY_PLANKS, PLUM = Blocks.DYED_TERRACOTTA.purple();
	private static final Block PLASTER = Blocks.CALCITE, CEDAR = Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block BRICK = Blocks.TUFF_BRICKS, SLATE = Blocks.DEEPSLATE_TILES;
	private static final Block BLOOM = Blocks.FLOWERING_AZALEA_LEAVES, GLASS = Blocks.STAINED_GLASS.pink();
	private static final Block FRAME = Blocks.STRIPPED_DARK_OAK_WOOD;
	private static final Block RIB = Blocks.CHERRY_PLANKS;
	private final HighCourt court;
	private final KingdomCanvas c;

	private IrisfallWings(HighCourt court) {
		this.court = court;
		c = court.c;
	}

	static void paint(HighCourt court) {
		KingdomCanvas c=court.c;
		if (!(c.near(-85,-40,-36,19) || c.near(36,-40,85,19))) return;
		IrisfallWings wing=new IrisfallWings(court);
		for (int s : SIDES) {
			if (!c.near(s<0?-85:36,-40,s<0?-36:85,19)) continue;
			wing.end(54*s,8,1);
			wing.end(54*s,-32,-1);
			wing.gallery(s);
			wing.roof(s);
		}
		if (c.near(53,-34,85,10)) wing.glasshouse();
		if (c.near(-85,-36,-49,12)) wing.scriptorium();
	}

	private void end(int x,int z,int s) {
		if (!c.near(x-18,z-8,x+18,z+8)) return;
		// Framing continues around the entire gable, with a recessed screen behind the porch.
		for (int u=-18;u<=18;u++) {
			int a=x+u, d=Math.abs(u), y=30-d;
			c.box(a,y-1,z+2*s,a,y+2,z+3*s,BEAM);
			c.put(a,y,z+4*s,d%4==0 ? c.lamp : PINK);
			c.put(a,y+1,z+4*s,Blocks.DARK_OAK_SLAB);
			if (d>2 || s<0) {
				c.box(a,1,z+s,a,1,z+2*s,BRICK);
				c.put(a,2,z+s,Blocks.POLISHED_TUFF);
				c.box(a,6,z+s,a,6,z+2*s,BEAM);
			}
			if (d%6==3) {
				c.box(a,1,z+s,a,y-1,z+2*s,BEAM);
				c.box(a,1,z+s,a,3,z+2*s,BRICK);
				c.put(a,7,z+2*s,PINK);
				c.put(a,12,z+2*s,PINK);
			}
			if (d>=10 && d<=14) {
				int h=15-2*Math.abs(d-12);
				c.box(a,8,z,a,h,z,d%2==0 ? c.glass : Blocks.STAINED_GLASS.pink());
				c.put(a,h+1,z+s,BEAM);
				c.put(a,h+2,z+s,BEAM);
				c.put(a,7,z+s,Blocks.SPRUCE_PLANKS);
			}
		}
		for (int side : SIDES) {
			for (int u : new int[]{6,12}) {
				int a=x+u*side;
				c.box(a-2,2,z+2*s,a+2,2,z+2*s,Blocks.MOSS_BLOCK);
				c.box(a-2,3,z+2*s,a+2,3,z+2*s,BLOOM);
				c.box(a-2,2,z+3*s,a+2,2,z+3*s,Blocks.DARK_OAK_SLAB);
				c.put(a,4,z+2*s,Blocks.CHERRY_LEAVES);
			}
			court.brace(x+15*side,7,z+2*s,x+9*side,13,z+2*s,CEDAR);
			court.brace(x+9*side,15,z+2*s,x+4*side,21,z+2*s,BEAM);
			court.brace(x+3*side,22,z+2*s,x,25,z+2*s,PINK);
			court.brace(x+8*side,21,z+3*s,x+4*side,25,z+3*s,BEAM);
		}
		court.finial(x,31,z+2*s,6);
		if (s==1) porch(x,z);
		else {
			c.box(x-6,1,z-4,x+6,1,z-3,BRICK);
			c.box(x-5,2,z-4,x+5,2,z-3,Blocks.MOSS_BLOCK);
			for (int i=-5;i<=5;i++) c.put(x+i,3,z-4,i%3==0?BLOOM:Blocks.ALLIUM);
		}
	}

	private void porch(int x,int z) {
		for (int u=-6;u<=6;u++) {
			int y=12-Math.abs(u), a=x+u;
			c.box(a,y,z+1,a,y+1,z+7,PLUM);
			c.box(a,y-1,z+7,a,y+2,z+7,BEAM);
			c.put(a,y,z+8,Math.abs(u)==6 ? c.lamp : PINK);
			c.box(a,0,z+1,a,0,z+8,Math.abs(u)==6 ? BRICK:Blocks.ANDESITE);
			if (Math.abs(u)<=2) c.box(a,1,z-1,a,5,z+6,Blocks.AIR);
		}
		for (int s : SIDES) {
			int a=x+5*s;
			c.box(a,1,z+5,a,7,z+5,BEAM);
			c.box(a-1,1,z+4,a+1,2,z+6,BRICK);
			court.brace(a,4,z+5,x+s,8,z+5,CEDAR);
			c.box(a,6,z+2,a,6,z+7,BEAM);
			court.lantern(a,6,z+7,3);
		}
		c.box(x-4,7,z+5,x+4,7,z+5,BEAM);
		court.lantern(x,7,z+5,2);
	}

	private void gallery(int s) {
		// A direct stair means the reading level can be reached without going through the nave.
		for (int i=1;i<=6;i++) {
			int z=-14-i;
			c.box(48*s,1,z,51*s,6,z,Blocks.AIR);
			if (i>1) c.box(48*s,1,z,51*s,i-1,z,CEDAR);
			for (int u=48;u<=51;u++) c.stair(u*s,i,z,Blocks.SPRUCE_STAIRS,Direction.NORTH);
			c.box(47*s,1,z,47*s,i,z,BEAM);
			c.box(52*s,1,z,52*s,i,z,BEAM);
		}
		for (int z=-30;z<=6;z+=6) {
			for (int u : new int[]{44,64}) {
				int a=u*s;
				c.box(a,7,z,a,20,z,BEAM);
				c.box(a,9,z,a,9,z,PINK);
				court.brace(a,13,z,(u-5)*s,18,z,CEDAR);
				court.brace(a,13,z,(u+5)*s,18,z,CEDAR);
				c.box(a-1,7,z-1,a+1,7,z+1,BRICK);
			}
			c.box(43*s,18,z,65*s,18,z,BEAM);
			court.brace(44*s,18,z,54*s,28,z,BEAM);
			court.brace(64*s,18,z,54*s,28,z,BEAM);
			c.box(54*s,19,z,54*s,29,z,CEDAR);
			court.lantern(54*s,18,z,6);
			if (z==-12 || z==-30 || z==6) continue;
			int a=60*s;
			c.box(a,7,z-2,a,7,z+2,Blocks.SPRUCE_PLANKS);
			c.put(a,7,z,s<0 ? Blocks.LECTERN:Blocks.CARTOGRAPHY_TABLE);
			c.put(a,8,z-2,Blocks.LANTERN);
			c.stair(a-2*s,7,z,Blocks.DARK_OAK_STAIRS,s>0 ? Direction.WEST : Direction.EAST);
			c.box(40*s,7,z-2,40*s,11,z+2,Blocks.BOOKSHELF);
		}
	}

	private void roof(int s) {
		for (int x=36;x<=72;x++) {
			int y=30-Math.abs(x-54);
			for (int z=-31;z<=7;z+=9) {
				c.box(x*s,y+1,z,x*s,y+2,z,BEAM);
				if ((x-54)%6==0) c.put(x*s,y+3,z,Blocks.DARK_OAK_SLAB);
			}
		}
		c.box(54*s,31,-35,54*s,32,11,BEAM);
		for (int z=-31;z<=7;z+=2) c.put(54*s,33,z,Blocks.DARK_OAK_SLAB);
		for (int z : new int[]{-23,0}) {
			// Dormers on the courtyard side light the stair and the rows of shelves.
			for (int i=-4;i<=4;i++) {
				int y=25-Math.abs(i);
				c.box(40*s,y,z+i,51*s,y+1,z+i,PLUM);
				c.box(40*s,y-1,z+i,40*s,y+2,z+i,BEAM);
				c.box(41*s,17,z+i,41*s,y,z+i,Math.abs(i)==4 ? BEAM:PLASTER);
				if (Math.abs(i)==4) c.box(41*s,17,z+i,45*s,y,z+i,CEDAR);
				if (Math.abs(i)<3) c.box(42*s,17,z+i,49*s,y-1,z+i,Blocks.AIR);
			}
			court.window(41*s,z,18,24,3,true);
			c.box(40*s,17,z-3,40*s,17,z+3,BEAM);
			court.finial(41*s,26,z,4);
		}
	}

	private void glasshouse() {
		// Retain the stone lower wall; replace the upper roof slope with a cherry-ribbed lantern.
		for (int x=59;x<=72;x++) {
			int h=84-x;
			for (int z=-29;z<=5;z++) {
				boolean seam=(z+29)%4==0 || x%7==0 || z==5;
				c.box(x,h,z,x,h+1,z,seam?FRAME:GLASS);
			}
		}
		c.box(72,0,-29,84,0,5,Blocks.MUD_BRICKS);
		for (int z=-29;z<=5;z++) {
			boolean truss=(z+29)%5==0 || z==5;
			for (int x=72;x<=84;x++) {
				int d=Math.abs(x-78), y=21-d*(d+1)/5;
				if (z==-29 || z==5 || x==84) {
					c.box(x,1,z,x,3,z,BRICK);
					c.box(x,4,z,x,y,z,(x==84 ? truss : x%4==0) ? FRAME:GLASS);
					c.put(x,4,z,RIB);
					c.put(x,11,z,RIB);
				}
				c.box(x,y,z,x,y+2,z,truss || d==0 || d==6 || z==5 ? FRAME:GLASS);
				if (truss && d==0) c.put(x,y+3,z,RIB);
			}
			if (truss) {
				c.box(85,1,z,85,14,z,FRAME);
				c.box(85,1,z,85,4,z,BRICK);
				c.put(85,10,z,c.lamp);
				c.put(85,11,z,RIB);
				c.put(85,15,z,Blocks.DARK_OAK_SLAB);
				c.box(72,13,z,84,13,z,RIB);
				court.lantern(78,13,z,5);
			} else {
				c.box(84,5,z,84,10,z,GLASS);
				c.put(85,3,z,CEDAR);
				c.put(85,4,z,hash(85,z)%3==0?BLOOM:Blocks.AZALEA_LEAVES);
				c.put(85,14,z,Blocks.CHERRY_SLAB);
				c.box(84,12,z,84,13,z,GLASS);
			}
		}
		c.box(71,1,-14,73,5,-10,Blocks.AIR);
		c.box(76,1,5,80,6,5,Blocks.AIR);
		c.box(76,0,6,80,0,10,Blocks.ANDESITE);
		for (int x : new int[]{74,82}) {
			c.box(x,1,6,x,8,6,RIB);
			c.box(x-1,1,6,x+1,2,7,BRICK);
			c.put(x,3,7,Blocks.LANTERN);
		}
		court.arch(78,6,6,4,false,FRAME);
		for (int i=-6;i<=6;i++) {
			int peak=21-Math.abs(i)*3/2;
			c.box(78+i,peak,6,78+i,peak+1,8,PLUM);
			c.box(78+i,peak-1,8,78+i,peak+1,8,FRAME);
			c.put(78+i,peak,9,RIB);
			if (Math.abs(i)>4) continue;
			c.box(78+i,12,5,78+i,peak-2,5,Math.abs(i)%3==0 ? CEDAR:GLASS);
			c.put(78+i,11,6,BEAM);
		}
		for (int s : SIDES) {
			int x=78+5*s;
			c.box(x,3,6,x,15,6,BEAM);
			c.box(x,8,7,x,13,7,RIB);
			court.brace(x,8,7,x-4*s,12,7,BEAM);
			court.lantern(x,13,8,6);
		}
		for (int z : new int[]{-25,-19,-6,0}) inkBed(z);
	}

	private void inkBed(int z) {
		for (int i=-2;i<=2;i++) {
			c.box(74,1,z+i,76,1,z+i,BRICK);
			c.box(75,2,z+i,75,2,z+i,Blocks.MOSS_BLOCK);
			c.put(75,3,z+i,(i&1)==0 ? Blocks.ALLIUM:Blocks.CORNFLOWER);
			c.box(81,1,z+i,82,1,z+i,CEDAR);
			c.put(81,2,z+i,i==0?Blocks.WATER_CAULDRON:Blocks.POTTED_PINK_TULIP);
		}
		c.box(82,2,z-2,82,6,z-2,BEAM);
		c.box(82,2,z+2,82,6,z+2,BEAM);
		c.box(82,6,z-2,82,6,z+2,BEAM);
		c.box(82,5,z-1,82,5,z+1,BLOOM);
		c.put(82,4,z-1,Blocks.AZALEA_LEAVES);
		c.put(82,4,z+1,BLOOM);
		c.put(76,2,z,Blocks.BREWING_STAND);
	}

	private void scriptorium() {
		for (int z : new int[]{-26,-12,2}) {
			int e=z==-12 ? 8:6, top=z==-12 ? 38:29, front=z==-12 ? -81:-76;
			for (int j=-e;j<=e;j++) {
				int y=top-2*Math.abs(j), v=z+j;
				int back=Math.min(-54,y-84);
				c.box(front-2,y,v,back,y+2,v,Math.abs(j)%4==0 ? BEAM:PLUM);
				c.box(front-3,y-1,v,front-3,y+2,v,BEAM);
				c.box(front-4,y,v,front-4,y+1,v,j%3==0 ? PINK:CEDAR);
				c.box(front,1,v,front,y-1,v,Math.abs(j)%4==0 ? BEAM : PLASTER);
				c.box(front,1,v,-72,2,v,BRICK);
				c.box(front,6,v,-72,6,v,BEAM);
				c.box(front-1,6,v,front-1,6,v,CEDAR);
				if (Math.abs(j)==e) {
					c.box(front,1,v,-72,y,v,BEAM);
					c.box(-72,11,v,back,y,v,CEDAR);
					continue;
				}
				c.box(front+1,3,v,-72,5,v,Blocks.AIR);
				c.box(front+1,7,v,-72,y-1,v,Blocks.AIR);
				c.box(-72,11,v,back-1,y-1,v,Blocks.AIR);
				if (y>30) c.box(-54,30,v,-54,y,v,Math.abs(j)==2 ? c.glass:BEAM);
			}
			court.window(front,z,9,top-5,e-2,true);
			for (int dir : SIDES) {
				int offset=z+dir*(e-1);
				c.box(front-1,1,offset,front-1,top-2*e,offset,BEAM);
				c.box(front-2,1,offset-1,front,3,offset+1,BRICK);
				court.brace(front-1,top-2*e-4,offset,front-1,top-e-1,z+dir*2,CEDAR);
				c.box(front-2,8,offset,front-2,14,offset,Blocks.CHERRY_PLANKS);
				court.lantern(front-2,8,offset,4);
			}
			c.box(front-2,7,z-e+2,front-1,7,z+e-2,Blocks.SPRUCE_PLANKS);
			c.box(front-2,8,z-e+2,front-2,8,z+e-2,BLOOM);
			c.box(front,3,z-2,front,5,z+2,c.glass);
			c.box(front+1,7,z-3,front+1,7,z+3,Blocks.SPRUCE_PLANKS);
			c.put(front+1,7,z,Blocks.LECTERN);
			c.put(front+1,8,z-3,Blocks.LANTERN);
			c.stair(front+3,7,z,Blocks.DARK_OAK_STAIRS,Direction.EAST);
			court.finial(front-2,top+2,z,5);
		}
	}
}
