package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The seven companies maintain one unbroken patrol walk. South is the only carriage gate. */
public final class UnionWall {
	public static final BlockPos MARKER=new BlockPos(-2297,86,2277);

	static final Block ASH=Blocks.TUFF_BRICKS, TOE=Blocks.POLISHED_TUFF, FIELD=Blocks.POLISHED_CALCITE_BRICKS;
	static final Block SILVER=Blocks.POLISHED_DIORITE, LIP=Blocks.SMOOTH_QUARTZ, RIB=Blocks.CALCITE_PILLAR;
	static final Block KEY=Blocks.CHISELED_QUARTZ_BLOCK, CAP=Blocks.SMOOTH_QUARTZ_SLAB, GREY=Blocks.POLISHED_ANDESITE;
	static final Block SEAM=Blocks.CUT_COPPER.waxed().weathered(), TEAL=Blocks.CUT_COPPER.waxed().oxidized();
	static final Block STUD=Blocks.CHISELED_COPPER.waxed().exposed(), IRON=Blocks.DEEPSLATE_TILES;
	static final Block GOLD=Blocks.CUT_COPPER.waxed().unaffected(), LIGHT=Blocks.OCHRE_FROGLIGHT;
	static final Block OAK=Blocks.STRIPPED_OAK_WOOD, BEAM=Blocks.DARK_OAK_WOOD;
	static final Block[] GLASS={Blocks.STAINED_GLASS.red(),Blocks.STAINED_GLASS.orange(),Blocks.STAINED_GLASS.yellow(),
			Blocks.STAINED_GLASS.lime(),Blocks.STAINED_GLASS.cyan(),Blocks.STAINED_GLASS.purple(),
			Blocks.STAINED_GLASS.pink()};
	static final Block[] CLOTH={Blocks.WOOL.red(),Blocks.WOOL.orange(),Blocks.WOOL.yellow(),Blocks.WOOL.lime(),
			Blocks.WOOL.cyan(),Blocks.WOOL.purple(),Blocks.WOOL.pink()};
	static final int[] SIDES={-1,1};

	private UnionWall() {}

	enum Watch {
		GATE(9), KEEP(8), NEEDLE(8), LANTERN(7);
		final int radius;
		Watch(int radius) { this.radius=radius; }
	}

	// Bearings, rather than rounded increments, keep opposite approaches on the same streets.
	private record Post(int x,int z,int turn,Watch watch,int company) {}
	private static final Post[] POSTS={
			new Post(-19,155,0,Watch.GATE,0),new Post(19,155,0,Watch.GATE,6),
			new Post(-60,144,0,Watch.LANTERN,0),new Post(-110,110,1,Watch.NEEDLE,0),
			new Post(-144,60,1,Watch.LANTERN,1),new Post(-156,0,1,Watch.KEEP,1),
			new Post(-144,-60,1,Watch.LANTERN,2),new Post(-110,-110,2,Watch.NEEDLE,2),
			new Post(-60,-144,2,Watch.LANTERN,3),new Post(0,-156,2,Watch.KEEP,3),
			new Post(60,-144,2,Watch.LANTERN,3),new Post(110,-110,2,Watch.NEEDLE,4),
			new Post(144,-60,3,Watch.LANTERN,4),new Post(156,0,3,Watch.KEEP,5),
			new Post(144,60,3,Watch.LANTERN,5),new Post(110,110,3,Watch.NEEDLE,6),
			new Post(60,144,0,Watch.LANTERN,6)
	};

	static void paint(KingdomCanvas c) {
		if (!c.near(-172,-172,172,175)) return;
		int x=Math.clamp(0,c.minX,c.minX+15), z=Math.clamp(0,c.minZ,c.minZ+15);
		int a=Math.max(Math.abs(c.minX),Math.abs(c.minX+15)), b=Math.max(Math.abs(c.minZ),Math.abs(c.minZ+15));
		if (a*a+b*b<140*140 || x*x+z*z>172*172) return;
		for (int u=c.minX;u<c.minX+16;u++) for (int v=c.minZ;v<c.minZ+16;v++) {
			if (v>140 && Math.abs(u)<=10) continue;
			int rr=u*u+v*v;
			if (rr>=149*149 && rr<=163*163) curtain(c,u,v,Math.sqrt(rr)-156);
		}
		for (Post p:POSTS) {
			int width=p.watch.radius+2;
			if (c.near(p.x-width,p.z-width,p.x+width,p.z+width))
				UnionWallTower.paint(c,p.x,p.z,p.turn,p.watch,p.company);
		}
		if (c.near(-29,140,29,170)) UnionWallGate.paint(new KingdomLot(c,0,156,0));
	}

	// Sixty-four bays. Measure along the arc so the piers neither bunch nor stretch at 45 degrees.
	private static void curtain(KingdomCanvas c,int x,int z,double offset) {
		double d=Math.abs(offset);
		if (d>=6.8) return;
		int course=(int)Math.round(Math.atan2(x,z)*(512/Math.PI));
		int bay=Math.abs(((course+8)&15)-8);
		boolean outer=offset>0;
		Direction face=Math.abs(x)>Math.abs(z) ? (x>0 ? Direction.WEST : Direction.EAST)
				: (z>0 ? Direction.NORTH : Direction.SOUTH);
		if (!outer) face=face.getOpposite();
		if (d<3.35) {
			int tide=(int)Math.round(1.7*RealmLandscape.noise(x,z,10)+RealmLandscape.noise(z,x,4));
			c.box(x,0,z,x,2,z,TOE);
			if (tide> -3) c.box(x,3,z,x,5+tide,z,ASH);
			c.box(x,6+tide,z,x,9+tide,z,Blocks.STONE_BRICKS);
			c.box(x,10+tide,z,x,18,z,FIELD);
			c.box(x,19,z,x,21,z,SILVER);
			if (bay==8 && d>1.1) {
				c.box(x,12,z,x,16,z,TOE);
				c.box(x,13,z,x,15,z,d<2.5 ? LIGHT : Blocks.STAINED_GLASS.yellow());
			}
			c.box(x,22,z,x,23,z,Blocks.STONE_BRICKS);
			c.put(x,24,z,d>2.25 ? GREY : bay==0 ? SILVER : Blocks.SMOOTH_STONE);
			return;
		}

		if (d<4.8) {
			c.box(x,0,z,x,2,z,TOE);
			c.stair(x,3,z,Blocks.POLISHED_TUFF_STAIRS,face);
			int spring=bay<=2 ? 4 : 18-Math.max(0,6-bay);
			c.box(x,spring,z,x,20,z,FIELD);
			c.put(x,spring,z,bay==8 ? KEY : SILVER);
			c.put(x,21,z,GREY);
			c.box(x,22,z,x,23,z,SILVER);
			c.put(x,24,z,LIP);
			c.put(x,25,z,FIELD);
			if ((course&3)!=2) {
				c.put(x,26,z,LIP);
				c.put(x,27,z,bay==0 ? KEY : CAP);
			}
			if (bay==0) c.put(x,28,z,Blocks.LANTERN);
			return;
		}

		if (bay<=2) {
			int top=bay==0 ? 22 : bay==1 ? 16 : 6;
			c.box(x,0,z,x,3,z,TOE);
			c.box(x,4,z,x,6,z,ASH);
			if (top>6) {
				c.box(x,7,z,x,top,z,d>5.95 ? RIB : SILVER);
				c.put(x,7,z,GREY);
				c.put(x,8,z,LIP);
				c.put(x,top,z,bay==0 ? STUD : KEY);
			}
			c.stair(x,top+1,z,Blocks.SMOOTH_QUARTZ_STAIRS,face);
		} else if (d<5.8 && (bay&3)!=2) {
			c.box(x,22,z,x,23,z,LIP);
			c.put(x,24,z,Blocks.POLISHED_DIORITE_SLAB);
		}
	}
}
