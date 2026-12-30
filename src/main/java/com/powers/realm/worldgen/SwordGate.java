package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.CrownLandmarks.SIDES;

/** The point rests on the south arch's keystone. Both faces are worked, since the hilt
 * is also seen from the palace road and from the sentry walk directly under it. */
final class SwordGate {
	private static final Block GOLD=Blocks.GOLD_BLOCK, SUN=Blocks.OCHRE_FROGLIGHT;
	private static final Block PALE=Blocks.SMOOTH_SANDSTONE, WHITE=Blocks.SMOOTH_QUARTZ;
	private static final Block BLADE=Blocks.CONCRETE.yellow(), AMBER=Blocks.STAINED_GLASS.yellow();
	private static final Block BRONZE=Blocks.CUT_COPPER.waxed().unaffected();
	private static final Block STUD=Blocks.CHISELED_COPPER.waxed().unaffected();
	private static final Block DARK=Blocks.POLISHED_BLACKSTONE, BASALT=Blocks.POLISHED_BASALT;

	private SwordGate() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-26,217,26,240)) return;
		for (int s:SIDES) {
			if (c.near(s*9-7,217,s*9+7,236)) gateStreet(c,s);
			var door=new KingdomLot(c,13*s,236,0);
			if (door.near(-4,-5,4,3)) lightwell(door,s);
			if (c.near(21*s-4,235,21*s+4,240)) standard(new KingdomLot(c,21*s,238,0));
		}
		if (!c.near(-18,230,18,240)) return;
		var p=new KingdomLot(c,0,235,0);
		point(p);
		quillons(p);
		grip(p);
	}

	// The side streets turn just inside the three projecting buttresses. The east
	// turn also passes the guard at (5,218). The copper studs never stand proud.
	private static void gateStreet(KingdomCanvas c,int s) {
		for (int z=217;z<=219;z++) {
			int end=12+z-217;
			for (int i=2;i<=end;i++) {
				Block course=z==218 ? PALE : i<7 ? Blocks.CUT_SANDSTONE : Blocks.STONE_BRICKS;
				c.put(s*i,0,z,i==end ? Blocks.POLISHED_ANDESITE : course);
				c.put(s*i,1,z,Blocks.AIR);
			}
		}
		for (int z=220;z<=236;z++) {
			boolean rib=z==225 || z==233;
			for (int d=-2;d<=2;d++) {
				int x=(13+d)*s;
				Block course=Math.abs(d)==2 ? Blocks.POLISHED_ANDESITE : d==0 ?
						PALE : rib ? STUD : z<223 ? Blocks.CUT_SANDSTONE : Blocks.STONE_BRICKS;
				c.put(x,0,z,course);
				if (z<223) c.put(x,1,z,Blocks.AIR);
			}
		}
		c.put(12*s,0,219,PALE);
		c.put(13*s,0,219,PALE);
		c.put(13*s,0,229,s<0 ? WHITE : DARK);
		c.put(13*s,0,235,DARK);
		c.put(15*s,0,229,Blocks.CUT_SANDSTONE);

		// Vaults frame the duty window opposite each guardroom. The lamp sits
		// a block behind its grille so the alcove reads in shadow at noon.
		for (int z:new int[]{225,232}) {
			for (int d:SIDES) {
				int x=(13+d*2)*s;
				c.put(x,1,z,Blocks.POLISHED_DIORITE);
				c.box(x,2,z,x,4,z,Blocks.QUARTZ_PILLAR);
				c.put(x,5,z,STUD);
				c.put(x,6,z,DARK);
				new KingdomLot(c,x,z,0).corbel(-d*s,5,0,Blocks.POLISHED_DIORITE_STAIRS,
						d*s<0 ? Direction.WEST : Direction.EAST);
			}
			c.box(12*s,6,z,14*s,6,z,Blocks.POLISHED_DIORITE);
			c.put(13*s,6,z,Blocks.CHISELED_QUARTZ_BLOCK);
		}
		for (int z=226;z<=231;z++) {
			c.put(13*s,7,z,Blocks.SMOOTH_STONE);
			c.put(10*s,1,z,Blocks.POLISHED_ANDESITE);
			c.put(10*s,5,z,Blocks.QUARTZ_BRICKS);
		}
		c.box(9*s,2,228,9*s,4,230,SUN);
		c.box(10*s,2,228,10*s,4,230,Blocks.COPPER_GRATE.waxed().unaffected());
		c.put(10*s,3,229,s<0 ? Blocks.CHISELED_QUARTZ_BLOCK : Blocks.CHISELED_POLISHED_BLACKSTONE);
		// The last copper strip is visible straight through the passage.
		c.box(13*s,6,227,13*s,6,230,BRONZE);
		c.box(13*s,6,228,13*s,6,229,SUN);
		c.put(13*s,5,228,AMBER);
		c.put(13*s,5,229,AMBER);
	}

	// The two open arches sit behind three courses of limestone, dark basalt and light.
	// Their shutters are pulled back, leaving three clear files from each threshold.
	private static void lightwell(KingdomLot p,int side) {
		for (int s:SIDES) {
			p.box(3*s,1,-3,3*s,8,1,Blocks.STONE_BRICKS);
			p.box(3*s,1,2,3*s,2,3,Blocks.POLISHED_DIORITE);
			p.box(3*s,3,2,3*s,8,2,Blocks.QUARTZ_PILLAR);
			p.stair(3*s,3,3,Blocks.QUARTZ_STAIRS,Direction.NORTH);
			p.corbel(3*s,8,3,Blocks.QUARTZ_STAIRS,Direction.NORTH);
			p.box(2*s,1,-2,2*s,6,0,BASALT);
			p.box(2*s,1,-1,2*s,5,-1,SUN);
			p.box(2*s,1,0,2*s,5,0,AMBER);
			p.box(2*s,1,1,2*s,1,1,STUD);
			p.box(2*s,2,1,2*s,5,1,Blocks.GILDED_BLACKSTONE);
			p.put(2*s,6,1,BRONZE);
			p.box(2*s,6,-2,2*s,6,0,GOLD);
			p.corbel(s,6,0,Blocks.POLISHED_BLACKSTONE_STAIRS,s<0?Direction.WEST:Direction.EAST);
			p.box(s,0,-2,s,0,2,BRONZE);
		}
		p.box(-1,7,-3,1,8,0,DARK);
		p.box(-1,7,0,1,7,0,SUN);
		p.box(-1,7,1,1,7,1,AMBER);
		p.box(-2,8,1,2,8,2,WHITE);
		p.box(-3,9,0,3,9,3,Blocks.POLISHED_DIORITE_SLAB);
		p.put(0,8,2,STUD);
		// Dawn and dusk seals, identifiable even with colour filters.
		p.put(0,8,3,side<0 ? Blocks.CHISELED_QUARTZ_BLOCK : Blocks.CHISELED_POLISHED_BLACKSTONE);
		p.put(0,0,0,Blocks.CHISELED_STONE_BRICKS);
		for (int u=-2;u<=2;u++) {
			int y=10+2-Math.abs(u);
			p.box(u,10,1,u,y,1,Blocks.POLISHED_DIORITE);
			p.stair(u,y+1,1,Blocks.QUARTZ_STAIRS,u<0 ? Direction.EAST : Direction.WEST);
		}
		p.put(0,13,1,GOLD);
		p.put(0,14,1,Blocks.QUARTZ_SLAB);
	}

	// The poles are fastened to the two outer flutes, clear of the guardroom windows.
	private static void standard(KingdomLot p) {
		for(int s:SIDES) {
			p.box(s*4,14,-3,s*4,14,0,Blocks.DARK_OAK_WOOD);
			p.put(s*4,14,0,STUD);
		}
		p.box(-3,14,0,3,14,0,Blocks.STRIPPED_SPRUCE_WOOD);
		for(int x=-2;x<=2;x++) {
			int fold=Math.abs(x);
			for(int y=4-fold;y<=13;y++) {
				boolean seam=y==5-fold || y==12;
				boolean sun=Math.abs(y-9)+fold==2;
				Block cloth=sun || seam ? Blocks.WOOL.white() : fold==2 ?
						Blocks.WOOL.yellow() : x==-1 ? Blocks.DYED_TERRACOTTA.yellow() : BLADE;
				p.put(x,y,0,cloth);
			}
		}
		p.put(0,9,0,SUN);
	}

	private static void point(KingdomLot p) {
		p.box(-1,12,-2,1,13,1,BASALT);
		p.box(-2,13,-1,2,13,1,Blocks.CHISELED_POLISHED_BLACKSTONE);
		p.box(0,12,1,0,13,1,GOLD);
		for (int s:SIDES) {
			p.box(s*3,13,-1,s*6,14,0,Blocks.POLISHED_DIORITE);
			for(int u=2;u<=6;u++) {
				int top=14+(u-2)*2;
				p.box(u*s,14,-1,u*s,top,1,Blocks.QUARTZ_PILLAR);
				p.put(u*s,top,1,STUD);
				p.put(u*s,top+1,0,WHITE);
				p.stair(u*s,top+1,1,Blocks.QUARTZ_STAIRS,Direction.NORTH);
			}
			p.box(s*6,13,-2,s*7,19,-1,Blocks.POLISHED_DIORITE);
			p.put(s*6,24,0,SUN);
			p.put(s*6,25,0,Blocks.QUARTZ_SLAB);
		}
		for(int y=13;y<=43;y++) {
			int w=y<15 ? 0 : y<18 ? 1 : y<21 ? 2 : y<26 ? 3 : y<39 ? 4 : 5;
			for(int x=-w;x<=w;x++) {
				int d=w-Math.abs(x);
				int depth=Math.min(2,d);
				p.box(x,y,-depth,x,y,depth,d==1 && w>2 ? BLADE : GOLD);
				if (x==0 && w>=2) {
					int notch=Math.abs(y-30);
					boolean light=notch==0 || notch==5 || notch==10;
					p.box(0,y,-1,0,y,1,light ? SUN : BRONZE);
					for (int face:SIDES) p.put(0,y,face*2,light ? AMBER : notch==1 || notch==4 ? STUD : BRONZE);
				}
			}
			for(int s:SIDES) {
				if (y==14 || y==17 || y==20 || y==25 || y==38)
					p.corbel((w+1)*s,y,0,Blocks.SMOOTH_SANDSTONE_STAIRS,s<0?Direction.EAST:Direction.WEST);
				if (y>=28 && y<=32) {
					int span=3-Math.abs(y-30);
					p.box(span*s,y,-1,span*s,y,1,GOLD);
					for(int face:SIDES) p.put(span*s,y,2*face,STUD);
				}
			}
		}
	}

	// A swept guard with upswept wing tips, stepped feathers beneath, and a deep sun boss.
	private static void quillons(KingdomLot p) {
		for(int s:SIDES) {
			for (int i=3;i<=17;i++) {
				int low=i<8 ? 39 : i<13 ? 39-(i-7) : 34+(i-12);
				int high=i<=8 ? 46-(i-3)/2 : i<=13 ? 43-(i-8)/2 : 41+(i-13);
				int x=s*i;
				for (int y=low;y<=high;y++) {
					int edge=Math.min(y-low,high-y);
					int width=edge==0 || i==17 ? 1 : 2;
					p.box(x,y,-width,x,y,width,edge==0 ? GOLD : edge==1 ? BRONZE : BLADE);
				}
				if (i>=6 && i<=14) {
					int height=41-(i-6)/2;
					for (int f:SIDES) p.put(x,height,2*f,i%3==0 ? SUN : GOLD);
				}
				p.stair(x,high+1,0,Blocks.SMOOTH_SANDSTONE_STAIRS,(i<13)==(s>0)?Direction.WEST:Direction.EAST);
			}
			p.box(17*s,39,-1,17*s,46,1,GOLD);
			p.box(18*s,42,0,18*s,48,0,BRONZE);
			p.put(18*s,49,0,PALE);
			for(int f:SIDES) {
				p.put(17*s,44,f,SUN);
				p.put(17*s,44,2*f,AMBER);
			}
		}
		jewel(p,43,6);
	}

	private static void jewel(KingdomLot p,int height,int radius) {
		for(int x=-radius;x<=radius;x++) for(int v=-radius;v<=radius;v++) {
			int r=Math.abs(x)+Math.abs(v);
			if (r>radius) continue;
			int d=radius-r,y=height+v;
			int depth=Math.min(radius-1,2+d);
			p.box(x,y,-depth,x,y,depth,d==0 ? DARK : d==1 ? GOLD : d==2 ? BRONZE : SUN);
			if (d>2) for (int face:SIDES) p.put(x,y,face*depth,r==0 ? SUN : AMBER);
		}
	}

	private static void grip(KingdomLot p) {
		for (int y=48;y<=59;y++) {
			boolean collar=y<=49 || y>=58;
			int r=collar?2:1;
			p.box(-r,y,-r,r,y,r,collar ? GOLD : Blocks.STRIPPED_DARK_OAK_WOOD);
			for (int f:SIDES) {
				for (int x=-1;x<=1;x++) {
					int fall=(y+f*x)%4;
					if (!collar && fall==0) p.put(x,y,2*f,BRONZE);
				}
				if (collar) p.put(0,y,2*f,STUD);
			}
		}
		jewel(p,62,4);
		p.put(0,67,0,GOLD);
		p.put(0,68,0,Blocks.END_ROD);
	}
}
