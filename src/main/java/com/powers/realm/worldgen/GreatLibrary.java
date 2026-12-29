package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The eight lights over the Hub. All dimensions are relative to the reading floor. */
final class GreatLibrary {
	private GreatLibrary() {}

	private static final Block BASE=Blocks.POLISHED_TUFF, GREY=Blocks.POLISHED_ANDESITE;
	private static final Block STONE=Blocks.STONE_BRICKS, ASHLAR=Blocks.POLISHED_CALCITE_BRICKS;
	private static final Block CARVING=Blocks.CHISELED_STONE_BRICKS, FLUTE=Blocks.QUARTZ_PILLAR;
	private static final Block IVORY=Blocks.SMOOTH_QUARTZ, LEAF=Blocks.CHISELED_QUARTZ_BLOCK;
	private static final Block INK=Blocks.STRIPPED_DARK_OAK_WOOD, WOOD=Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block OAK=Blocks.STRIPPED_OAK_WOOD, BRASS=Blocks.CUT_COPPER.waxed().unaffected();
	private static final Block STUD=Blocks.CHISELED_COPPER.waxed().unaffected(), GOLD=Blocks.GOLD_BLOCK;
	private static final Block LAMP=Blocks.OCHRE_FROGLIGHT, PEARL=Blocks.PEARLESCENT_FROGLIGHT;
	private static final Block STEPS=Blocks.STONE_BRICK_STAIRS, PALE=Blocks.QUARTZ_STAIRS;
	private static final Block[] COLOUR={Blocks.STAINED_GLASS.red(),Blocks.STAINED_GLASS.orange(),
			Blocks.STAINED_GLASS.yellow(),Blocks.STAINED_GLASS.lime(),Blocks.STAINED_GLASS.lightBlue(),
			Blocks.STAINED_GLASS.blue(),Blocks.STAINED_GLASS.purple(),Blocks.STAINED_GLASS.black()};
	private static final int[] SIDES=CrownLandmarks.SIDES, TIERS={13,25,39};

	static void paint(KingdomCanvas c) {
		if (!c.near(-51,-41,51,41)) return;
		for (int turn=0;turn<4;turn++) {
			var front=new KingdomLot(c,0,0,turn);
			if (front.near(-41,36,41,41)) wall(front,turn);
			if (turn%2==1 && front.near(-39,42,39,51)) terrace(front,turn==1);
		}
		GreatStacks.paint(c);
		roof(c);
		for (int turn=0;turn<4;turn++) {
			var f=new KingdomLot(c,0,0,turn);
			if (f.near(-22,21,22,36)) trusses(f,turn==0?14:7);
			if (!f.near(-41,31,41,41)) continue;
			if (turn%2==0) dormer(f,turn==0);
			else for (int s:SIDES) dormer(f.at(14*s,0,0),false);
			for (int s:SIDES) {
				spire(f.at(7*s,39,0),turn%2==0?13:9);
				spire(f.at(21*s,39,0),9);
				spire(f.at(35*s,39,0),12);
			}
			spire(f.at(39,39,0),17);
		}
	}

	// Reading seats under clipped evergreens. The walk between the seats and
	// the parapet stays level through the brass inlays.
	private static void terrace(KingdomLot f,boolean west) {
		for (int z:new int[]{45,50}) f.box(-39,0,z,39,0,z,GREY);
		for (int centre:new int[]{-28,0,28}) {
			var seat=f.at(centre,42,0);
			if (!seat.near(-6,0,6,9)) continue;
			for (int u=-6;u<=6;u++) for (int z=3;z<=8;z++) {
				int d=Math.abs(u)+Math.min(Math.abs(z-5),Math.abs(z-6));
				if (d<=3) seat.put(u,0,z,d==3?BRASS:d==2?ASHLAR:d==1?GREY:LEAF);
			}
			seat.box(-3,1,0,3,1,0,GREY);
			for (int i=-2;i<=2;i++) seat.stair(i,1,1,Blocks.SPRUCE_STAIRS,Direction.NORTH);
			for (int s:SIDES) {
				int x=s*5, height=centre==0?6:s*centre<0?4:5;
				seat.put(3*s,1,1,IVORY);
				seat.put(3*s,2,1,s<0?Blocks.LANTERN:west?Blocks.POTTED_FERN:Blocks.POTTED_POPPY);
				seat.box(x-1,1,0,x+1,1,2,Blocks.QUARTZ_SLAB);
				seat.put(x,1,1,Blocks.MOSS_BLOCK);
				seat.box(x,2,1,x,height,1,Blocks.SPRUCE_LEAVES);
				for (int dir:SIDES) {
					seat.box(x+dir,2,1,x+dir,height-2,1,Blocks.SPRUCE_LEAVES);
					seat.box(x,2,1+dir,x,height-2,1+dir,Blocks.SPRUCE_LEAVES);
				}
				seat.put(x+s,2,1,west?Blocks.FLOWERING_AZALEA_LEAVES:Blocks.AZALEA_LEAVES);
			}
		}
	}

	// Carry the upper book galleries into the drum. The wider south arch leaves
	// a clear view up from the classroom, even through the chamfers of the ring.
	private static void trusses(KingdomLot f,int spacing) {
		f.box(-21,41,21,21,41,21,INK);
		for (int x=-21;x<=21;x++) {
			int d=Math.min(21-Math.abs(x),Math.abs(Math.abs(x)-spacing));
			int rise=Math.min(6,(d*3+1)/2);
			f.box(x,42+rise,21,x,50,21,WOOD);
			f.put(x,42+rise,21,d==0?STUD:INK);
			if (d==2) f.put(x,46,21,LAMP);
		}
		for (int side:SIDES) for (int x:new int[]{spacing*side,21*side}) {
			if (!f.near(x-1,21,x+1,36)) continue;
			f.box(x-1,41,21,x+1,42,22,INK);
			for (int z=21;z<=36;z++) {
				int b=50-Math.max(0,z-27);
				int a=Math.min(b,41+Math.min(2*(z-21),36-z));
				f.box(x,a,z,x,b,z,INK);
				f.put(x,a,z,z==26?BRASS:OAK);
				if (z==25 || z==31) {
					f.put(x,a-1,z,Blocks.IRON_CHAIN);
					f.hanging(x,a-2,z);
				}
			}
		}
	}

	private static void wall(KingdomLot f,int turn) {
		for (int bay=-2;bay<=2;bay++) {
			int x=14*bay;
			if (f.near(x-6,36,x+6,41)) window(f.at(x,0,0),turn,bay);
		}
		for (int s:SIDES) {
			for (int col=7;col<=35;col+=14)
				if (f.near(s*col-2,36,s*col+2,41)) pier(f.at(s*col,0,0),col==7 && turn==0);
		}
		// Bind the two returns into a deeper square corner. Each face owns its right corner.
		if (f.near(36,36,41,41)) {
			f.box(36,0,36,39,40,39,STONE);
			for (int y:TIERS) f.box(36,y-1,36,40,y,40,GREY);
			var corner=f.at(39,39,0);
			for (int face:new int[]{0,3}) {
				var q=corner.at(0,0,face);
				q.box(-1,1,1,1,39,1,GREY);
				q.box(0,1,2,0,39,2,FLUTE);
				for (int y:TIERS) {
					q.box(-1,y-2,2,1,y,2,IVORY);
					q.put(0,y-1,2,LEAF);
				}
			}
			f.box(36,40,36,40,40,40,IVORY);
		}
		if (turn==0 && f.near(-8,36,8,41)) gates(f);
	}

	// A pair of slender shafts carries the outer arches. The projecting toes
	// step back twice to leave the lit stone between the shafts in deep shadow.
	private static void pier(KingdomLot p,boolean gate) {
		p.box(-1,0,36,1,40,38,STONE);
		p.box(-1,0,39,1,38,39,GREY);
		p.box(-1,0,40,1,2,41,BASE);
		p.box(0,2,40,0,37,40,ASHLAR);
		p.box(0,2,41,0,8,41,GREY);
		p.stair(0,9,41,STEPS,Direction.NORTH);
		for (int s:SIDES) {
			p.box(s,3,40,s,38,40,FLUTE);
			p.stair(s,3,41,Blocks.POLISHED_ANDESITE_STAIRS,Direction.NORTH);
			p.box(s,2,36,s,38,36,WOOD);
		}
		for (int y:TIERS) {
			p.box(-1,y-1,36,1,y,36,INK);
			p.box(-1,y-2,40,1,y,40,IVORY);
			p.box(-1,y,41,1,y,41,ASHLAR);
			p.put(0,y-1,41,LEAF);
			p.put(0,y-3,40,LAMP);
			p.box(0,y-3,41,0,y-2,41,Blocks.STONE_BRICK_WALL);
			for (int s:SIDES) {
				p.corbel(s,y-1,41,PALE,Direction.NORTH);
				p.stair(s,y+1,41,PALE,Direction.NORTH);
				if (!gate || y>13) p.corbel(2*s,y-1,40,STEPS,s<0?Direction.EAST:Direction.WEST);
			}
		}
		p.box(-1,39,37,1,40,40,IVORY);
		p.put(0,40,41,CARVING);
	}

	// Half profiles of the three concentric pointed arches. Each change of
	// pitch is closed by the course above, including the inside of the reveal.
	private static final int[] HEAD={37,36,35,33,31,28,26};
	private static void window(KingdomLot p,int turn,int bay) {
		boolean portal=turn==0 && bay==0;
		int design=Math.floorMod(turn+bay,3);
		for (int x=-6;x<=6;x++) {
			int a=Math.abs(x),head=HEAD[a];
			if (!p.near(x,36,x,41)) continue;
			p.box(x,0,36,x,2,39,BASE);
			p.stair(x,1,40,Blocks.POLISHED_ANDESITE_STAIRS,Direction.NORTH);
			p.put(x,2,39,GREY);
			p.stair(x,3,39,STEPS,Direction.NORTH);
			if (a<=4) {
				for (int y=3;y<=head;y++) glass(p,x,y,design,portal);
			} else {
				p.box(x,3,36,x,head,38,a==5?WOOD:STONE);
				if (a==5) {
					p.box(x,3,37,x,head,37,INK);
					p.box(x,4,38,x,head,38,OAK);
				}
			}
			// Springing stones behind a darker fillet and an undercut white hood.
			p.box(x,head+1,36,x,40,38,STONE);
			p.box(x,head+1,36,x,Math.min(39,head+3),37,INK);
			p.box(x,head+1,38,x,head+2,38,OAK);
			p.box(x,head+3,38,x,head+4,38,IVORY);
			p.box(x,head+3,39,x,head+4,39,ASHLAR);
			if (a>0) {
				Direction inward=x<0?Direction.EAST:Direction.WEST;
				p.corbel(x,head+2,39,PALE,inward.getOpposite());
				p.stair(x,head+5,39,PALE,inward);
			}
			for (int y:TIERS) {
				if (y==39) continue;
				p.box(x,y,36,x,y,37,INK);
				p.put(x,y,38,a==0 || a==4?STUD:WOOD);
				if (a<5) p.put(x,y-1,38,Blocks.DARK_OAK_SLAB);
			}
			p.box(x,39,36,x,40,37,ASHLAR);
			p.put(x,40,38,GREY);
			p.corbel(x,39,39,STEPS,Direction.NORTH);
			p.put(x,40,39,a%2==0?CARVING:ASHLAR);
			p.put(x,40,40,Blocks.POLISHED_ANDESITE_SLAB);
		}
	}

	// Folded leaves, barley ears and lamp flames in paired lancets. The rose
	// above them turns into a prism in the gate bay.
	private static final String[][] PANELS={
			{"ryyr#ryyr","rooo#ooor","ocyh#hyco","oyco#ocyo","hsoy#yosh","yoys#syoy","scho#ohcs","ryyc#cyyr","r#r###r#r"},
			{"oyyo#oyyo","ohoo#ooho","yocr#rcoy","coys#syoc","yyho#ohyy","ryco#ocyr","oyhs#shyo","ryyo#oyyr","r#r###r#r"},
			{"rcyr#rycr","royc#cyor","rysh#hsyr","oyyh#hyyo","soyo#oyos","chso#oshc","yyoc#coyy","ryyc#cyyr","r#r###r#r"}
	};
	private static final String[] ROSE={"rcoo#oocr","royy#yyor","ryo###oyr","ro#ych#or","y#chshc#y",
			"o#ysysy#o","y#chshc#y","ro#ych#or","ryo###oyr","royy#yyor","rroyhyorr","rroohoorr"};
	private static void glass(KingdomLot p,int x,int y,int design,boolean portal) {
		if (portal && y<=13) return;
		int row=y<14?y-3:y-14;
		char mark=y>=26 ? ROSE[y-26].charAt(x+4) : row>=9?'#':PANELS[(design+(y<14?0:1))%3][row].charAt(x+4);
		boolean spectrum=portal && Math.abs(x)<=3;
		Block colour=switch (mark) {
			case 'r' -> COLOUR[0];
			case 'o' -> COLOUR[1];
			case 'c' -> Blocks.STAINED_GLASS.pink();
			case 's' -> Blocks.STAINED_GLASS.white();
			default -> COLOUR[2];
		};
		if (spectrum) colour=COLOUR[x+3];
		if (mark=='#' && !(spectrum && x==0 && y<23)) {
			p.box(x,y,36,x,y,37,INK);
			p.put(x,y,38,x==0?WOOD:BRASS);
		} else {
			p.put(x,y,37,colour);
			if (mark=='s' || mark=='h' || y==3 || y==14 || y==37) p.put(x,y,36,spectrum?PEARL:LAMP);
		}
	}

	// Folded paired gates. Their studded leaves stay open against the returns,
	// with the same coffered oak pattern on the tall street-facing panels.
	private static void gates(KingdomLot p) {
		for (int x=-4;x<=4;x++) {
			int a=Math.abs(x),h=14-a-(a==4?1:0);
			p.box(x,1,36,x,h,41,Blocks.AIR);
			for (int z=36;z<=41;z++) {
				boolean light=(a==3 && z%2==1) || a==0 && z==37;
				p.put(x,0,z,light?PEARL:a==4?GREY:(a+z)%5==0?ASHLAR:IVORY);
				p.put(x,h+1,z,z==37 || z==40?WOOD:INK);
				p.put(x,h+2,z,z==36 || z==41?LEAF:OAK);
			}
			p.box(x,h+3,38,x,h+4,40,STONE);
			p.put(x,h+3,41,IVORY);
			if (a>0) p.stair(x,h+4,41,PALE,x<0?Direction.EAST:Direction.WEST);
			else {
				p.put(x,h+4,41,LEAF);
				p.put(x,h+5,41,GOLD);
			}
		}
		for (int s:SIDES) {
			for (int u=0;u<=3;u++) for (int y=1;y<=11;y++) {
				int h=(y-1)%5;
				Block timber=h==0 || u==0 || u==3?INK:u==(h<3?1:2)?OAK:WOOD;
				if (h==0 && (u==0 || u==3)) timber=STUD;
				p.put(s*(5+u),y,41,timber);
				p.put(s*5,y,40-u,timber);
			}
			// Hinged oak panels are set inside the walnut moulding on both returns.
			for (int h:new int[]{3,8}) {
				p.put(s*7,h,40,LAMP);
				p.shutter(s*7,h,41,Blocks.OAK_TRAPDOOR);
				p.shutter(s*6,h+1,41,Blocks.SPRUCE_TRAPDOOR);
				p.put(s*6,h,38,LAMP);
				p.at(s*5,38,s).shutter(0,h,0,Blocks.OAK_TRAPDOOR);
			}
			p.box(5*s,1,36,5*s,12,36,INK);
			p.put(5*s,5,39,BRASS);
			p.put(s*6,5,41,GOLD);
			p.box(s*5,12,40,s*8,12,41,INK);
			p.put(s*5,13,41,LEAF);
			p.box(s*4,9,37,s*4,9,40,WOOD);
			p.box(s*3,10,38,s*3,11,38,Blocks.IRON_CHAIN);
			p.hanging(s*3,9,38);
		}
	}

	// The finials grow from the end of a clustered pier. Slit windows in
	// the little belfries shine both inwards and out across the terraces.
	private static void spire(KingdomLot p,int h) {
		if (!p.near(-2,-2,2,2)) return;
		int ledge=40+h-7;
		p.box(-1,40,-1,1,ledge,1,ASHLAR);
		for (int n=0;n<4;n++) {
			var f=p.at(0,0,n);
			f.box(0,41,1,0,ledge,1,GREY);
			f.put(0,41,2,CARVING);
			f.stair(0,42,2,STEPS,Direction.NORTH);
			f.box(1,42,1,1,ledge+1,1,FLUTE);
			if (h>9) {
				f.box(0,ledge-2,1,0,ledge-1,1,LAMP);
				f.box(0,ledge-2,2,0,ledge-1,2,Blocks.STONE_BRICK_WALL);
			}
			f.put(0,ledge+1,1,LEAF);
			f.stair(0,ledge+2,1,PALE,Direction.NORTH);
			f.put(1,ledge+2,1,Blocks.QUARTZ_SLAB);
		}
		p.box(0,ledge+1,0,0,ledge+3,0,FLUTE);
		p.put(0,ledge+4,0,BRASS);
		p.box(0,ledge+5,0,0,ledge+6,0,Blocks.DIORITE_WALL);
		p.put(0,ledge+7,0,Blocks.END_ROD);
	}

	private static void roof(KingdomCanvas c) {
		for (int x=Math.max(c.minX,-39);x<=Math.min(c.minX+15,39);x++)
			for (int z=Math.max(c.minZ,-39);z<=Math.min(c.minZ+15,39);z++) {
				double r=Math.hypot(x,z);
				if (r>=21) attic(c,x,z,r);
				if (r<23.5) dome(c,x,z,r);
			}
	}

	// The slope continues inside. Carved timber ribs climb from the gallery
	// piers and turn into a coffered soffit just short of the open drum.
	private static void attic(KingdomCanvas c,int x,int z,double r) {
		int ax=Math.abs(x),az=Math.abs(z),a=Math.max(ax,az),b=Math.min(ax,az);
		boolean hip=a==b, rib=hip || b==7 || b==21 || b==35;
		int h=52-Math.max(0,a-27);
		if (a>=37) h=42;
		if (r<23.5) {
			c.box(x,48,z,x,51,z,INK);
			c.put(x,49,z,r<22?OAK:WOOD);
			c.put(x,52,z,r>=22.5?CARVING:IVORY);
		} else {
			c.put(x,h-1,z,rib?INK:WOOD);
			c.put(x,h,z,hip?GREY:STONE);
		}
		if (rib && a<37) {
			c.put(x,h-2,z,INK);
			if (a%7==0) c.put(x,h-3,z,LAMP);
		}
		// Four glazed lanterns over the crossing of the timber ribs. Keep
		// their copper kerbs low so the drum stands clear from street level.
		int lantern=Math.abs(ax-21)+Math.abs(az-21);
		if (lantern<=4) {
			if (lantern==4) c.put(x,53,z,Blocks.CUT_COPPER_SLAB.waxed().exposed());
			else {
				c.put(x,52,z,lantern==3?IVORY:LAMP);
				c.put(x,53,z,lantern==3?GREY:COLOUR[2]);
				c.put(x,54,z,lantern==3?Blocks.STONE_BRICK_SLAB:ax==21 || az==21?BRASS:COLOUR[1]);
				if (lantern==0) c.put(x,55,z,LEAF);
			}
		} else if (a==39) {
			c.put(x,41,z,GREY);
			c.put(x,42,z,Blocks.STONE_BRICK_SLAB);
		} else if (hip || a==27) c.put(x,h+1,z,hip?Blocks.QUARTZ_SLAB:Blocks.POLISHED_ANDESITE_SLAB);
		else if (a>27) {
			Direction face=ax>az?(x<0?Direction.EAST:Direction.WEST):(z<0?Direction.SOUTH:Direction.NORTH);
			c.stair(x,h+1,z,rib?Blocks.CUT_COPPER_STAIRS.waxed().exposed():STEPS,face);
		}
	}

	// A hooded peak cuts into the hipped roof. The southern rose has seven
	// parallel lights. The smaller side pairs use amber in place of the prism.
	private static void dormer(KingdomLot p,boolean south) {
		int span=south?6:4, peak=south?54:50;
		if (!p.near(-span,31,span,40)) return;
		for (int x=-span;x<=span;x++) {
			int a=Math.abs(x),h=peak-a-a/3;
			p.box(x,41,37,x,h-1,38,ASHLAR);
			p.box(x,41,39,x,h-1,39,a==span?GREY:STONE);
			if (a==span) p.box(x,42,32,x,h,37,STONE);
			p.box(x,h-1,32,x,h,40,a==0?BRASS:GREY);
			p.put(x,h,40,IVORY);
			if (a==0) {
				p.put(0,h+1,40,LEAF);
				p.put(0,h+2,40,Blocks.END_ROD);
			} else for (int z=32;z<=40;z++)
				p.stair(x,h+1,z,z==40?PALE:STEPS,x<0?Direction.EAST:Direction.WEST);
			int centre=south?46:44;
			for (int y=42;y<h-1;y++) {
				int d=x*x+(y-centre)*(y-centre);
				if (d<=(south?12:5)) {
					p.put(x,y,38,south?PEARL:LAMP);
					p.put(x,y,39,south?COLOUR[x+3]:COLOUR[1+((x+y+2)&1)]);
					if (x==0 && y==centre) p.put(x,y,40,GOLD);
				} else if (d<=(south?19:10)) {
					p.put(x,y,39,INK);
					p.put(x,y,40,ASHLAR);
				}
			}
		}
	}

	// Eight gores share a continuous skin. Each column reaches the tangent of
	// the next one out, so even the near-vertical lower glass closes over seams.
	private static void dome(KingdomCanvas c,int x,int z,double r) {
		double angle=Math.atan2(x,-z)*4/Math.PI;
		int section=(int)Math.round(angle);
		double distance=(.5-Math.abs(angle-section))*r*Math.PI/4;
		boolean rib=distance<.63;
		Block glass=COLOUR[Math.floorMod(section-1,8)];
		if (r>=21) {
			c.put(x,53,z,ASHLAR);
			c.box(x,54,z,x,55,z,distance<1.6?FLUTE:r<22?PEARL:glass);
			c.put(x,56,z,IVORY);
			c.put(x,57,z,rib?LEAF:BRASS);
		}
		if (r>22.5) return;
		int top=56+(int)Math.round(Math.sqrt(22.5*22.5-r*r));
		int low=56+(int)Math.round(Math.sqrt(Math.max(0,22.5*22.5-(r+1)*(r+1))));
		Block shell=r<=3.5?PEARL:r<=4.5?IVORY:rib?ASHLAR:glass;
		c.box(x,Math.max(58,low),z,x,Math.max(58,top),z,shell);
		if (rib && r>4.5) {
			c.put(x,top+1,z,r>21?LEAF:IVORY);
			if (r<21 && top%6==0) c.put(x,low,z,PEARL);
		}
		if (r>4.5) return;
		if (r>=3.5) c.put(x,79,z,BRASS);
		else if (r>=2.5) {
			c.put(x,79,z,IVORY);
			c.put(x,80,z,Blocks.QUARTZ_SLAB);
		} else if (x==0 || z==0) {
			c.box(x,79,z,x,81,z,PEARL);
			c.put(x,82,z,IVORY);
			if (r==0) {
				c.put(0,83,0,GOLD);
				c.put(0,84,0,PEARL);
				c.put(0,85,0,Blocks.END_ROD);
			}
		} else c.box(x,79,z,x,81,z,Blocks.STAINED_GLASS.white());
	}
}
