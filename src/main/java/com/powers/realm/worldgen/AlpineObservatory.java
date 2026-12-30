package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** The high instrument above Emberwatch. The brass line runs east to west, from
 * a single observer's station through two lenses to an opening in the drum. */
final class AlpineObservatory {
	private static final int X=-418, Y=63, Z=-349;
	private static final Block SLATE=Blocks.POLISHED_TUFF, MORTAR=Blocks.STONE_BRICKS;
	private static final Block GREY=Blocks.POLISHED_ANDESITE, PALE=Blocks.POLISHED_DIORITE;
	private static final Block MARBLE=Blocks.SMOOTH_QUARTZ, FLUTE=Blocks.QUARTZ_PILLAR;
	private static final Block ROSE=Blocks.CHISELED_STONE_BRICKS, SEAL=Blocks.CHISELED_QUARTZ_BLOCK;
	private static final Block OAK=Blocks.DARK_OAK_WOOD, RAIL=Blocks.STRIPPED_DARK_OAK_WOOD;
	private static final Block PINE=Blocks.STRIPPED_SPRUCE_WOOD, INK=Blocks.POLISHED_BLACKSTONE;
	private static final Block BRASS=Blocks.CUT_COPPER.waxed().unaffected(), STUD=Blocks.CHISELED_COPPER.waxed().unaffected();
	private static final Block COPPER=Blocks.CUT_COPPER.waxed().exposed(), TEAL=Blocks.CUT_COPPER.waxed().weathered();
	private static final Block LIGHT=Blocks.OCHRE_FROGLIGHT, PEARL=Blocks.PEARLESCENT_FROGLIGHT, GOLD=Blocks.GOLD_BLOCK;
	private static final Block LENS=Blocks.STAINED_GLASS.lightBlue(), MILK=Blocks.STAINED_GLASS.white();
	private static final Block BRIM=Blocks.CUT_COPPER_SLAB.waxed().exposed();
	private static final int[] SIDES={-1,1};
	private AlpineObservatory() {}

	static void paint(KingdomCanvas red) {
		if (!red.near(X-32,Z-32,X+32,Z+32)) return;
		var c=new KingdomCanvas(red.index,red.minX-X,red.minZ-Z,(x,y,z,state)->red.state(x+X,y+Y,z+Z,state));
		for (int x=Math.max(-32,c.minX);x<=Math.min(32,c.minX+15);x++)
			for (int z=Math.max(-32,c.minZ);z<=Math.min(32,c.minZ+15);z++) {
				double r=Math.hypot(x,z);
				if (r>32 && !(x==32 && Math.abs(z)<=2)) continue;
				double azimuth=Math.atan2(x,-z);
				// Sixteen bearings. Each one looks out between a pair of piers.
				double turn=azimuth*8/Math.PI;
				double arc=Math.abs(turn-Math.round(turn))*10;
				paving(c,x,z,r,arc);
				if (r>=18 && r<=24.75) balcony(c,x,z,r,arc);
				if (r>=24 && r<=29.6) arcade(c,x,z,r,arc);
				if (r<=28) glass(c,x,z,r,azimuth);
			}
		for (int rot=0;rot<4;rot++) {
			var side=new KingdomLot(c,0,0,rot);
			for (int s:SIDES) {
				pier(side.at(5*s,26,0),false);
				pier(side.at(15*s,22,0),true);
			}
		}
		if (c.near(-31,-4,-23,4)) port(c);
		if (c.near(-5,-5,5,5)) corona(c);
		for (int s:SIDES) {
			if (c.near(-5,15*s-6,12,15*s+6)) stair(c,s);
			if (c.near(-16,13*s-5,-6,13*s+5)) study(new KingdomLot(c,-11,13*s,s>0?2:0),s>0);
		}
		if (c.near(9,-5,21,5)) station(c);
		if (c.near(-9,-9,8,9)) bearing(c);
		if (c.near(-17,-6,9,6)) telescope(c);
		gardens(c);
	}

	private static void paving(KingdomCanvas c,int x,int z,double r,double arc) {
		int a=Math.max(Math.abs(x),Math.abs(z)),b=Math.min(Math.abs(x),Math.abs(z));
		boolean path=x>0 && b==Math.abs(z) && b<=2;
		double east=Math.min(b,(a-b)*.707);
		Block floor=path?b==2?COPPER:PALE
				:r>=30.5?SLATE:r>=29?GREY:r>=28.4?BRASS:r>=25?MORTAR
				:r>=23.75?GREY:r>=19?PALE:r>=18.2?RAIL
				:r>=17.4?BRASS:r>=16?arc<.35?GOLD:INK
				:r+east*2.8<16?east<.5?BRASS:PALE:r<12?GREY:Blocks.SMOOTH_STONE;
		c.put(x,0,z,floor);
		if (path || r<30.6) return;
		if (r<31.6) {
			c.put(x,1,z,arc>4?ROSE:GREY);
			c.put(x,2,z,arc>4?BRIM:Blocks.POLISHED_ANDESITE_SLAB);
		}
	}

	private static void balcony(KingdomCanvas c,int x,int z,double r,double arc) {
		boolean inner=r<19.3, outer=r>=23.35;
		c.put(x,11,z,inner || outer?RAIL:r<20 || r>22.6?PINE:Blocks.SPRUCE_PLANKS);
		if (arc>4 || inner || outer) c.put(x,10,z,arc>4?OAK:RAIL);
		if (inner && x>=-4 && x<=-1) return; // landings at both ends of the stair
		if (!inner && !outer) {
			if (arc<.31 && r>20.3 && r<21.6) c.put(x,11,z,LIGHT);
			return;
		}
		boolean post=arc>4.35;
		c.put(x,12,z,post?PINE:Blocks.SPRUCE_PLANKS);
		c.put(x,13,z,post?BRIM:Blocks.DARK_OAK_SLAB);
		if (inner && arc>4.5) c.put(x,10,z,STUD);
	}

	private static void arcade(KingdomCanvas c,int x,int z,double r,double arc) {
		// The keystone sits above the open path. Close the haunch gradually
		// towards the stone capitals, with wood on the gallery side.
		int spring=16+(int)Math.round(Math.sqrt(Math.max(0,25-arc*arc)));
		if (r>=25 && r<=28.2) {
			c.box(x,spring,z,x,23,z,r<25.8?RAIL:MORTAR);
			c.put(x,spring,z,arc<.48?STUD:r<26?PINE:MARBLE);
			if (arc<.5 && r>=26 && r<27) {
				c.put(x,spring-1,z,Blocks.IRON_CHAIN);
				new KingdomLot(c,0,0,0).hanging(x,spring-2,z);
			}
		}
		if (r>=24.8 && r<28.85) {
			c.put(x,23,z,RAIL);
			c.put(x,24,z,COPPER);
			c.put(x,25,z,arc<.4?LIGHT:arc>3.8?ROSE:PALE);
			c.put(x,26,z,RAIL);
			c.put(x,27,z,arc>3.8?STUD:OAK);
		} else if (r>=28.85) c.put(x,24,z,BRIM);
	}

	private static void pier(KingdomLot p,boolean corner) {
		if (!p.near(-2,-2,2,2)) return;
		p.box(-1,1,-1,1,22,1,corner?MORTAR:GREY);
		for (int n=0;n<4;n++) {
			var f=p.at(0,0,n);
			f.box(-1,1,2,1,2,2,SLATE);
			f.put(0,2,2,ROSE);
			for (int i=-1;i<=1;i++) {
				f.stair(i,3,2,Blocks.POLISHED_ANDESITE_STAIRS,Direction.NORTH);
				f.corbel(i,16,2,Blocks.STONE_BRICK_STAIRS,Direction.NORTH);
			}
			f.box(0,4,1,0,15,1,FLUTE);
			f.box(0,6,2,0,9,2,Blocks.DIORITE_WALL);
			f.put(0,5,2,SEAL);
			f.put(0,10,2,BRASS);
			f.box(-1,11,1,1,11,2,COPPER);
			f.box(-1,17,2,1,18,2,PALE);
			f.put(0,17,2,SEAL);
			f.put(0,18,2,LIGHT);
			f.box(-1,19,2,1,19,2,GREY);
		}
	}

	// Eight ribs sweep up from alternate springs. Four shallow counter
	// ribs cross them at bronze knots. Vary the pitch with latitude, not height,
	// to keep each ribbon continuous over the shoulder of the vault.
	private static void glass(KingdomCanvas c,int x,int z,double r,double angle) {
		if (r>27.5) return;
		int top=skin(r), low=skin(r+1);
		for (int y=low;y<=top;y++) {
			double t=Math.asin(Math.min(1,(y-27)/27.5));
			double sweep=(angle-.73*t)*4;
			double primary=r*.25*Math.abs(Math.cos(sweep));
			double brace=r*.5*Math.abs(Math.sin((angle+.48*t)*2));
			boolean knot=primary<1 && brace<.9;
			Block panel=primary<.57?COPPER:primary<1.48?OAK:brace<.7?TEAL:
					y<=29 || Math.min(primary,brace)<1.85?Blocks.GLASS:MILK;
			c.put(x,y,z,knot?STUD:panel);
			if (y==top && primary<.85 && r>3.5) c.put(x,y+1,z,knot?GOLD:BRIM);
			if (y==low && knot && r>4) c.put(x,y-1,z,LIGHT);
		}
	}

	private static int skin(double r) {
		return 27+(int)Math.round(Math.sqrt(Math.max(0,27.5*27.5-r*r)));
	}

	private static void corona(KingdomCanvas c) {
		for (int x=-5;x<=5;x++) for (int z=-5;z<=5;z++) {
			int d=x*x+z*z;
			if (d>25) continue;
			c.put(x,55,z,d>16?BRASS:d>8?GOLD:PEARL);
			if (d<=10) c.put(x,56,z,d>=8?BRIM:MARBLE);
		}
		for (int n=0;n<4;n++) {
			var p=new KingdomLot(c,0,0,n);
			p.box(1,57,0,1,59,0,GOLD);
			p.put(2,57,0,STUD);
			p.stair(2,58,0,Blocks.CUT_COPPER_STAIRS.waxed().unaffected(),Direction.WEST);
			p.put(1,60,0,BRIM);
		}
		c.box(0,57,0,0,61,0,GOLD);
		c.put(0,62,0,PEARL);
		c.put(0,63,0,Blocks.END_ROD);
	}

	private static void stair(KingdomCanvas c,int s) {
		// The mirrored stairs leave the meridian clear. The short landing
		// hooks behind the top step, on the open side of the balustrade.
		c.box(-4,11,14*s,-1,11,20*s,Blocks.SPRUCE_PLANKS);
		for (int x:new int[]{-5,0}) c.box(x,11,17*s,x,12,18*s,RAIL);
		c.box(-5,11,13*s,-5,12,17*s,RAIL);
		c.box(-4,11,13*s,0,12,13*s,OAK);
		for (int i=0;i<=10;i++) {
			int x=10-i;
			c.box(x,i,13*s,x,i,17*s,i%5==0?OAK:RAIL);
			for (int z=14;z<=16;z++) c.stair(x,i+1,z*s,z==15?Blocks.SPRUCE_STAIRS:Blocks.DARK_OAK_STAIRS,Direction.WEST);
			for (int z:new int[]{13*s,17*s}) {
				c.box(x,i+1,z,x,i+2,z,RAIL);
				c.stair(x,i+3,z,Blocks.DARK_OAK_STAIRS,Direction.WEST);
				if (i%5==0) {
					c.box(x,1,z,x,i+1,z,OAK);
					c.put(x,i+2,z,STUD);
					c.put(x,i+3,z,Blocks.LANTERN);
				}
			}
		}
	}

	// A surveyor's desk on the north side, the optician's workbench opposite.
	private static void study(KingdomLot p,boolean glass) {
		if (!p.near(-4,-3,4,3)) return;
		p.box(-4,0,-3,4,0,2,RAIL);
		p.box(-3,0,-2,3,0,2,Blocks.SPRUCE_PLANKS);
		p.box(-3,1,-2,3,1,-2,PINE);
		p.box(-3,1,-1,-3,2,1,Blocks.BOOKSHELF);
		p.box(3,1,-1,3,1,1,RAIL);
		for (int s:SIDES) {
			p.box(3*s,2,-2,3*s,5,-2,OAK);
			p.put(3*s,4,-2,STUD);
			p.box(3*s,5,-2,3*s,5,0,RAIL);
			p.hanging(3*s,4,0);
			p.workstation(s*2,1,-2,Blocks.BARREL);
		}
		p.box(-3,5,-2,3,5,-2,RAIL);
		p.box(-2,3,-2,2,3,-2,Blocks.BOOKSHELF);
		p.box(-2,3,-1,2,3,-1,Blocks.DARK_OAK_SLAB);
		p.put(0,2,-2,glass?LENS:Blocks.POTTED_FERN);
		p.workstation(3,2,0,glass?Blocks.GRINDSTONE:Blocks.LECTERN);
		p.workstation(1,1,-2,glass?Blocks.CRAFTING_TABLE:Blocks.CARTOGRAPHY_TABLE);
		p.stair(0,1,1,Blocks.DARK_OAK_STAIRS,Direction.SOUTH);
		p.put(-3,3,1,Blocks.FLOWER_POT);
	}

	private static void station(KingdomCanvas c) {
		for (int i=0;i<4;i++) {
			int x=20-i;
			c.box(x,0,-3,x,i,3,SLATE);
			for (int z=-2;z<=2;z++) c.stair(x,i+1,z,Math.abs(z)==2?
					Blocks.CUT_COPPER_STAIRS.waxed().exposed():Blocks.POLISHED_DIORITE_STAIRS,Direction.WEST);
			for (int s:SIDES) {
				c.box(x,i+1,s*3,x,i+1,s*3,GREY);
				c.stair(x,i+2,s*3,Blocks.STONE_BRICK_STAIRS,Direction.WEST);
			}
		}
		c.box(10,1,-4,16,4,4,MORTAR);
		c.box(10,3,-4,16,3,4,COPPER);
		c.box(10,4,-3,16,4,3,PALE);
		for (int s:SIDES) {
			c.box(10,5,s*4,16,5,s*4,RAIL);
			c.box(10,6,s*4,16,6,s*4,BRIM);
			c.box(10,5,2*s,10,5,3*s,RAIL);
			c.put(10,6,3*s,Blocks.LANTERN);
			c.box(11,4,2*s,15,4,2*s,COPPER);
			c.put(13,4,s,GOLD);
			c.put(13+s,4,0,GOLD);
		}
		c.put(13,4,0,Blocks.LODESTONE);
		c.put(10,4,0,PEARL);
		c.box(10,5,-1,10,5,1,Blocks.POLISHED_ANDESITE_SLAB);
	}

	// A pivoting fork over a graduated azimuth circle. The two wheels turn
	// about the same transverse pin, outside the clear aperture of the tube.
	private static void bearing(KingdomCanvas c) {
		for (int x=-8;x<=6;x++) for (int z=-7;z<=7;z++) {
			int r=(x+1)*(x+1)+z*z;
			if (r>49) continue;
			c.put(x,1,z,r>36?SLATE:GREY);
			c.put(x,2,z,r>36?(r%2==0?BRIM:Blocks.POLISHED_ANDESITE_SLAB):r>24?INK:RAIL);
			if (r<=24) c.put(x,3,z,r>16?BRASS:INK);
			if (r<=10) c.put(x,4,z,TEAL);
		}
		for (int side:SIDES) {
			var f=new KingdomLot(c,-1,0,side<0?2:0);
			f.box(-3,3,3,3,5,5,OAK);
			f.box(-2,5,4,2,12,5,COPPER);
			f.box(-1,6,6,1,10,6,BRASS);
			f.box(-1,9,5,1,13,5,INK);
			f.box(0,13,3,0,13,7,OAK);
			for (int x=-4;x<=4;x++) for (int y=-4;y<=4;y++) {
				int d=x*x+y*y;
				if (d>18) continue;
				if (d>=10) f.put(x,13+y,6,x*y==0?STUD:RAIL);
				else if (x==0 || y==0 || Math.abs(x)==Math.abs(y)) f.put(x,13+y,6,BRASS);
			}
			f.put(0,13,7,GOLD);
			f.put(0,13,8,STUD);
			f.put(3,11,7,Blocks.STRIPPED_OAK_WOOD);
			f.put(3,11,8,COPPER);
			f.box(0,4,1,0,7,3,RAIL);
			f.line(0,7,1,0,10,4,OAK);
		}
	}

	// At x=13 normal standing eyes are 6.62 above datum. Four blocks west
	// is the ocular at 8.50. Keep that ray open through every barrel section.
	private static void telescope(KingdomCanvas c) {
		for (int x=Math.max(-16,c.minX);x<=Math.min(9,c.minX+15);x++) {
			double axis=8.50+(9-x)*.47;
			double radius=x>=7?1.52:x>=4?2.13:x>=-4?3.05:x>=-11?3.6:4.18;
			boolean band=x==9 || x==6 || x==3 || x==1 || x==-3 || x==-6 || x==-12 || x==-15;
			for (int y=(int)axis-6;y<=axis+6;y++) for (int z=-5;z<=5;z++) {
				double radial=Math.hypot(z,(y+.5-axis)*.905);
				if (radial>radius+(band?.48:0)) continue;
				Block material;
				if (radial<Math.max(.89,radius-1.13)) {
					if (x==9) material=LENS;
					else if (x==-15) material=radial<1?Blocks.GLASS:radial<2?LENS:Blocks.STAINED_GLASS.cyan();
					else material=Blocks.AIR;
				} else if (band) material=radial>radius-.22?(x==9 || x==-15?GOLD:BRASS):INK;
				else if (x>=7 || x==-16) material=INK;
				else if (Math.abs(z)<1 && y>axis || Math.abs(z)>=3 && Math.abs(y+.5-axis)<1) material=TEAL;
				else material=x>1?BRASS:COPPER;
				c.put(x,y,z,material);
			}
		}
	}

	private static void port(KingdomCanvas c) {
		// A west light between the two columns admits daylight along the optical axis.
		for (int z=-3;z<=3;z++) for (int y=22;y<=29;y++) {
			int d=(y-25)*(y-25)+z*z;
			if (d>13) continue;
			if (d<=6) {
				c.box(-30,y,z,-24,y,z,Blocks.AIR);
				c.put(-27,y,z,d<=2?Blocks.GLASS:LENS);
			} else c.box(-28,y,z,-25,y,z,d>=11?OAK:BRASS);
		}
	}

	// The plants are counterweights for the shutters. Ring chains hang from
	// the underside of the glass, with mature vines trailing over the lips.
	private static void gardens(KingdomCanvas c) {
		basket(c,-14,28,-12,8);
		basket(c,-3,34,-18,12);
		basket(c,11,24,-15,6);
		basket(c,17,33,-6,11);
		basket(c,14,29,11,10);
		basket(c,5,25,18,7);
		basket(c,-9,36,17,13);
		basket(c,-17,30,8,9);
	}

	private static void basket(KingdomCanvas c,int x,int y,int z,int drop) {
		if (!c.near(x-3,z-3,x+3,z+3)) return;
		int top=skin(Math.hypot(x,z)+1);
		c.put(x,top-1,z,STUD);
		c.box(x,y+5,z,x,top-2,z,Blocks.IRON_CHAIN);
		c.box(x-2,y+4,z,x+2,y+4,z,RAIL);
		c.box(x,y+4,z-2,x,y+4,z+2,RAIL);
		c.put(x,y+4,z,BRASS);
		c.box(x-1,y-1,z-1,x+1,y-1,z+1,RAIL);
		c.put(x,y-1,z,LIGHT);
		c.put(x,y-2,z,BRIM);
		for (int u=-3;u<=3;u++) for (int v=-3;v<=3;v++) {
			int d=u*u+v*v, a=x+u,b=z+v;
			if (d>10) continue;
			int grain=RealmLandscape.hash(a,b);
			if (d<=5) {
				c.put(a,y,b,d<=2?Blocks.MOSS_BLOCK:OAK);
				c.put(a,y+1,b,grain%3==0?Blocks.FLOWERING_AZALEA_LEAVES:Blocks.AZALEA_LEAVES);
				if (d<=2 && grain%3==0) c.put(a,y+2,b,Blocks.OAK_LEAVES);
				if (d==4) {
					c.put(a,y,b,STUD);
					c.put(a,y+1,b,RAIL);
					c.box(a,y+2,b,a,y+3,b,Blocks.IRON_CHAIN);
				}
			} else if (d==8 || d==9 && grain%3!=0) {
				c.put(a,y,b,Blocks.AZALEA_LEAVES);
				if (d==8) c.put(a,y+1,b,Blocks.FLOWERING_AZALEA_LEAVES);
				if (grain%5==0) c.put(a,y-1,b,Blocks.HANGING_ROOTS);
				else vine(c,a,y-1,b,2+grain%(drop-1));
			}
		}
	}

	private static void vine(KingdomCanvas c,int x,int y,int z,int length) {
		for (int i=0;i<length-1;i++) c.state(x,y-i,z,Blocks.CAVE_VINES_PLANT.defaultBlockState()
				.setValue(BlockStateProperties.BERRIES,i%5==2));
		c.state(x,y-length+1,z,Blocks.CAVE_VINES.defaultBlockState()
				.setValue(BlockStateProperties.AGE_25,25).setValue(BlockStateProperties.BERRIES,true));
	}
}
