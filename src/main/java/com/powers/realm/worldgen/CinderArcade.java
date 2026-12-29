package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.CinderCourt.ASH;
import static com.powers.realm.worldgen.CinderCourt.BRASS;
import static com.powers.realm.worldgen.CinderCourt.CHAR;
import static com.powers.realm.worldgen.CinderCourt.GLASS;
import static com.powers.realm.worldgen.CinderCourt.GOLD;
import static com.powers.realm.worldgen.CinderCourt.GRATE;
import static com.powers.realm.worldgen.CinderCourt.INK;
import static com.powers.realm.worldgen.CinderCourt.LIGHT;
import static com.powers.realm.worldgen.CinderCourt.LIP;
import static com.powers.realm.worldgen.CinderCourt.PALE;
import static com.powers.realm.worldgen.CinderCourt.SIDES;
import static com.powers.realm.worldgen.CinderCourt.STONE;
import static com.powers.realm.worldgen.CinderCourt.roof;

/** The iron ribs and six occupied cells of the court.
 * These aisles end at the deep transverse cut under the throne. */
final class CinderArcade {
	private static final Block KNOT=Blocks.CHISELED_DEEPSLATE;
	private static final Block OAK=Blocks.DARK_OAK_PLANKS;

	private CinderArcade() {}

	static void paint(KingdomCanvas c,int s) {
		if (!c.near(s<0?-56:-2,-35,s<0?2:56,43)) return;
		c.box(27*s,-43,-31,55*s,-41,20,INK);
		c.box(27*s,-40,-31,55*s,-40,20,ASH);
		c.box(36*s,-40,-31,39*s,-40,20,PALE);
		for (int z=-31;z<=20;z++) {
			c.put(37*s,-40,z,z%4==0 ? BRASS : STONE);
			if (z>=13 || z>=-20 && z<=-15) continue;
			c.put(27*s,-40,z,PALE);
			c.put(27*s,-39,z,LIP);
		}
		for (int z=-31;z<=17;z+=16) {
			pier(c,s,z);
			truss(c,s,z);
			if (z<17) {
				bay(c,s,z+8);
				room(c,s,z+8);
			}
		}
		truss(c,s,38);
	}

	private static void pier(KingdomCanvas c,int s,int z) {
		if (!c.near(32*s-5,z-5,32*s+5,z+5)) return;
		int x=s*32;
		for (int y=-93;y<=roof(32);y++) {
			boolean lip=y==-74 || y==-55 || y==-47 || y==-40 || y==-27 || y==-24 || y==-20;
			int w=lip ? 4 : y< -69 || y>=-23 ? 3 : 2;
			for (int u=-w;u<=w;u++) {
				int depth=w-Math.max(0,Math.abs(u)-w/2);
				c.box(x+u,y,z-depth,x+u,y,z+depth,lip ? STONE : ASH);
			}
			for (int d:SIDES) {
				for (int u:SIDES) {
					c.put(x+u,y,z+d*w,lip ? PALE : INK);
					c.put(x+d*w,y,z+u,lip ? PALE : INK);
				}
				c.put(x+w*d,y,z,lip ? KNOT : STONE);
				c.put(x,y,z+w*d,lip ? KNOT : STONE);
			}
		}
		for (int y:new int[]{-65,-52,-36,-31}) {
			c.box(29*s,y,z,29*s,y+2,z,LIGHT);
			c.box(28*s,y,z,28*s,y+2,z,GRATE);
			for (int d:SIDES) {
				c.box(28*s,y,z+d,29*s,y+2,z+d,INK);
				c.box(28*s,y+d*2+1,z-1,29*s,y+d*2+1,z+1,BRASS);
			}
		}
		c.box(28*s,-23,z-2,36*s,roof(28),z+2,CHAR);
		c.box(27*s,-23,z-1,35*s,-22,z+1,PALE);
		c.put(27*s,-22,z,GOLD);
	}

	// Dark transverse ribs, a lighter chamfer, and a short pendant on the ridge.
	private static void truss(KingdomCanvas c,int s,int z) {
		if (!c.near(s<0?-34:-2,z-2,s<0?2:34,z+2)) return;
		for (int u=s<0?1:0;u<=33;u++) {
			int x=s*u,top=roof(u);
			int base=top-2-Math.max(0,u-19)/3;
			c.box(x,base,z-1,x,top,z+1,INK);
			c.box(x,base,z-1,x,base,z+1,u%9==0 ? BRASS : STONE);
			c.put(x,base-1,z,u%9==0 ? LIGHT : PALE);
		}
		if (s<0) return;
		c.box(-2,-10,z-2,2,-8,z+2,CHAR);
		c.box(-1,-11,z-1,1,-10,z+1,BRASS);
		c.box(0,-16,z,0,-12,z,Blocks.IRON_CHAIN);
		c.box(-1,-17,z-1,1,-17,z+1,INK);
		c.box(0,-19,z,0,-18,z,LIGHT);
		for (int d:SIDES) {
			c.box(d,-19,z,d,-18,z,GLASS);
			c.box(0,-19,z+d,0,-18,z+d,GLASS);
		}
		c.put(0,-20,z,BRASS);
	}

	private static void bay(KingdomCanvas c,int s,int z) {
		if (!c.near(s<0?-45:0,z-8,s<0?0:45,z+8)) return;
		// Diagonals disappear into the haunch of each arch.
		for (int u=0;u<29;u++) {
			int off=(u+2)/4;
			for (int d:SIDES) {
				c.box(s*u,roof(u)-1,z+d*off,s*u,roof(u),z+d*off,STONE);
				if (u%8==0) c.put(s*u,roof(u)-2,z+d*off,u==0 ? LIGHT : BRASS);
			}
		}
		for (int i=-7;i<=7;i++) {
			int a=Math.abs(i),v=z+i;
			int upper=-19-a*(a+2)/6,lower=-45-a*(a+3)/5;
			if (v<=12) {
				int top=-49-a*a/3;
				c.box(39*s,-74,v,39*s,-44,v,a>=6 ? INK : CHAR);
				c.box(38*s,top,v,38*s,-44,v,ASH);
				c.put(38*s,top,v,a==0 ? BRASS : STONE);
				if (a==3 || a==4) {
					c.box(39*s,-64,v,39*s,top-2,v,a==3 ? LIGHT : INK);
					c.box(38*s,-64,v,38*s,top-2,v,a==3 ? GLASS : STONE);
				}
				if (a>=6) c.box(38*s,-74,v,38*s,-45,v,INK);
			}
			c.box(30*s,upper,v,34*s,-16,v,ASH);
			c.box(30*s,lower,v,34*s,-43,v,INK);
			for (int y:new int[]{upper,lower}) {
				c.box(29*s,y,v,30*s,y+2,v,a==0 ? BRASS : STONE);
				c.put(29*s,y,v,a==0 ? LIGHT : PALE);
			}
			// Recess the light behind two bevels and a tall black grille.
			int h=-25-a/3;
			if (a<=2) {
				c.box(41*s,-31-a,v,43*s,roof(41),v,ASH);
				c.put(41*s,-31-a,v,a==0 ? GOLD : PALE);
				continue;
			}
			c.box(41*s,-40,v,43*s,roof(41),v,a==3 || a==7 ? STONE : INK);
			if (a==5) {
				c.box(42*s,-37,v,42*s,h,v,LIGHT);
				c.box(41*s,-37,v,41*s,h,v,GLASS);
				for (int y=-36;y<=h;y+=4) c.put(40*s,y,v,GRATE);
			} else if (a==4 || a==6) {
				c.box(40*s,-38,v,40*s,h,v,ASH);
				for (int y:new int[]{-38,h}) c.put(40*s,y,v,PALE);
			}
		}
	}

	// A bailiff's desk, an armourer's bench, the candles of the missing.
	// Across the water are the choir, kitchen and seal library.
	private static void room(KingdomCanvas c,int s,int z) {
		if (!c.near(49*s-8,z-8,49*s+8,z+8)) return;
		for (int d:SIDES) {
			c.box(41*s,-39,z+8*d,56*s,-21,z+8*d,INK);
			c.box(44*s,-39,z+7*d,55*s,-38,z+7*d,OAK);
			c.box(45*s,-39,z+7*d,45*s,-30,z+7*d,Blocks.STRIPPED_DARK_OAK_WOOD);
			c.box(54*s,-39,z+7*d,54*s,-30,z+7*d,Blocks.STRIPPED_DARK_OAK_WOOD);
			c.put(45*s,-36,z+6*d,Blocks.LANTERN);
			c.put(45*s,-37,z+6*d,BRASS);
			c.box(48*s,-31,z+3*d,48*s,roof(48),z+3*d,Blocks.IRON_CHAIN);
			new KingdomLot(c,0,0,0).hanging(48*s,-32,z+3*d);
		}
		c.box(45*s,-40,z-5,53*s,-40,z+5,OAK);
		c.box(46*s,-40,z-4,51*s,-40,z+4,Blocks.STRIPPED_SPRUCE_WOOD);
		c.box(56*s,-37,z-3,56*s,-34,z+3,BRASS);
		c.box(56*s,-36,z-2,56*s,-35,z+2,LIGHT);
		c.box(55*s,-36,z-2,55*s,-35,z+2,GRATE);
		Direction inward=s<0 ? Direction.EAST : Direction.WEST;
		if (s<0 && z==9) {
			c.box(-50,-39,z-3,-49,-39,z+3,OAK);
			c.put(-49,-39,z,Blocks.CARTOGRAPHY_TABLE);
			c.put(-49,-38,z-3,Blocks.LANTERN);
			c.put(-49,-38,z+2,Blocks.POTTED_RED_TULIP);
			c.stair(-51,-39,z,Blocks.SPRUCE_STAIRS,inward.getOpposite());
			for (int i=-4;i<=3;i++) c.put(-55,-39,z+i,Blocks.BARREL);
		} else if (s<0 && z==-7) {
			c.box(-55,-39,z-3,-53,-34,z+3,INK);
			c.box(-52,-39,z-4,-52,-39,z+4,ASH);
			c.box(-53,-38,z-1,-53,-37,z+1,LIGHT);
			c.box(-52,-38,z-1,-52,-37,z+1,GRATE);
			c.put(-52,-38,z-3,Blocks.LAVA_CAULDRON);
			c.put(-49,-39,z+3,Blocks.SMITHING_TABLE);
			c.put(-49,-39,z+2,Blocks.ANVIL);
			c.put(-46,-39,z-4,Blocks.GRINDSTONE);
		} else if (s<0) {
			for (int i=-2;i<=2;i++) {
				int top=-37-Math.abs(i);
				c.box(-55,-39,z+2*i,-53,top,z+2*i,STONE);
				c.put(-53,top,z+2*i,KNOT);
				c.put(-54,top+1,z+2*i,Blocks.LANTERN);
			}
			c.box(-49,-39,z-4,-49,-39,z+4,Blocks.SPRUCE_SLAB);
			c.put(-48,-39,z-2,Blocks.FLOWER_POT);
		} else if (z==-23) {
			for (int i:new int[]{46,49,52}) for (int j=-5;j<=5;j++) {
				if (Math.abs(j)>1) c.stair(i,-39,z+j,Blocks.DARK_OAK_STAIRS,Direction.WEST);
			}
			c.put(54,-39,z,Blocks.LECTERN);
			c.put(54,-39,z-2,Blocks.JUKEBOX);
			c.put(54,-39,z+2,Blocks.JUKEBOX);
		} else if (z==-7) {
			c.box(54,-39,z-5,55,-39,z+5,Blocks.BRICKS);
			for (int i=-3;i<=-1;i++) c.put(54,-39,z+i,Blocks.SMOKER);
			c.put(54,-38,z+4,Blocks.WATER_CAULDRON);
			c.box(48,-39,z-3,49,-39,z+3,Blocks.SPRUCE_PLANKS);
			c.put(49,-38,z,Blocks.CAKE);
			c.put(48,-38,z+2,Blocks.LANTERN);
			c.put(48,-38,z-2,Blocks.POTTED_BROWN_MUSHROOM);
		} else {
			for (int i:new int[]{-6,-5,5,6}) c.box(47,-39,z+i,53,-35,z+i,Blocks.BOOKSHELF);
			c.box(53,-39,z-3,54,-39,z+3,OAK);
			c.put(53,-39,z,Blocks.LECTERN);
			c.put(53,-38,z+2,Blocks.LANTERN);
			c.put(53,-38,z-2,Blocks.POTTED_FERN);
			c.put(51,-39,z,Blocks.SPRUCE_SLAB);
		}
	}
}
