package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** The public workings below the south pass. In the mine survey U runs west from the
 * road, V north from its 314th stone. All heights refer to the top solid block. */
public final class CoppercrossMine {
	static final int TURN=314;
	private static final BlockPos FORK=new BlockPos(ColourKingdom.ORANGE.x(),RealmLandscape.FLOOR,
			ColourKingdom.ORANGE.z()+TURN);
	public static final BlockPos ENTRY=FORK.offset(-27,9,3);
	public static final BlockPos GRAVEL=FORK.offset(-91,-7,4);

	private static final Block RUST=Blocks.DYED_TERRACOTTA.orange();
	private static final Block OCHRE=Blocks.DYED_TERRACOTTA.yellow();
	private static final Block CLAY=Blocks.TERRACOTTA;
	private static final Block SILT=Blocks.PACKED_MUD;

	private CoppercrossMine() {}

	static boolean reserved(int x,int z) {
		return x<=-6 && x>=-117 && z>=288 && z<=375;
	}

	private static double ease(double f) {
		double t=Math.clamp(f,0,1);
		return t*t*(3-2*t);
	}

	// The twin sandstone prows stand back from the road. The saddle between them
	// carries a narrow, grated air shaft through to the winding house.
	private static int bluff(int u,int v,int wild,double grain) {
		int inset=Math.min(Math.min(117-u,26-v),v+61);
		double lip=25+2*noise(u-37,v,7)+grain-Math.clamp(Math.abs(v+4)*.46,0,9);
		double wall=ease((u-lip)/6);
		double bench=9+2.4*noise(u,v,7)+.32*Math.abs(v+3);
		double comb=Quarry.relief(1,-u,TURN-v);
		double crest=37+10*comb+5*noise(u,v,14)+3*grain;
		crest+=10*ease((18-Math.hypot(u-38,v+17))/15);
		crest+=8*ease((22-Math.hypot(u-56,v-6))/18);
		double high=Math.max(30,crest);
		double rim=Math.max(Math.abs(u-80),Math.abs(v+31));
		high=31+(high-31)*ease((rim-5)/8);
		double y=bench+(high-bench)*wall;
		double t=ease(inset/13.)*ease((u-6)/10.);
		y=wild+(y-wild)*t;
		if (u<=27) {
			double approach=ease((Math.abs(v-line(u))-3)/5.);
			double notch=ease((u-22)/5.);
			y=9+(y-9)*Math.max(approach,notch);
		}
		return (int)Math.round(y);
	}

	private static void bed(KingdomCanvas c,int x,int z,int low,int high,int y,Block layer) {
		if (low<=y) c.box(x,low,z,x,Math.min(y,high),z,layer);
	}

	static boolean terrain(KingdomCanvas c,int x,int z,int wild,int seed) {
		if (c.index!=1 || !reserved(x,z)) return false;
		int u=-x,v=TURN-z;
		double grain=noise(u+8,v,4);
		int y=bluff(u,v,wild,grain);
		int seam=(int)Math.round(2.6*noise(u,v,12)+grain+(u-63)*.08+v*.042);
		c.put(x,-29,z,Blocks.BEDROCK);
		bed(c,x,z,-28,seam-11,y,Blocks.DEEPSLATE);
		bed(c,x,z,seam-10,seam-7,y,Blocks.TUFF);
		bed(c,x,z,seam-6,seam+1,y,grain<-.14?Blocks.ANDESITE:Blocks.STONE);
		bed(c,x,z,seam+2,seam+2,y,grain>.22?Blocks.GRANITE:Blocks.ANDESITE);
		bed(c,x,z,seam+3,seam+10,y,Blocks.STONE);
		bed(c,x,z,seam+11,seam+13,y,grain<-.32?Blocks.STONE:Blocks.GRANITE);
		bed(c,x,z,seam+14,seam+16,y,CLAY);
		bed(c,x,z,seam+17,seam+18,y,grain>.2?RUST:Blocks.RED_SANDSTONE);
		bed(c,x,z,seam+19,seam+23,y,CLAY);
		bed(c,x,z,seam+24,seam+25,y,OCHRE);
		bed(c,x,z,seam+26,seam+32,y,grain>.38?Blocks.SANDSTONE:CLAY);
		bed(c,x,z,seam+33,seam+35,y,grain<-.24?Blocks.RED_SANDSTONE:RUST);
		bed(c,x,z,seam+36,seam+41,y,CLAY);
		bed(c,x,z,seam+42,seam+43,y,Blocks.SANDSTONE);
		bed(c,x,z,seam+44,y,y,grain<-.18?OCHRE:CLAY);
		if (y<=14 || grain+noise(u-9,v+3,8)>.61) {
			boolean grass=y<=10 && grain<-.34;
			c.put(x,y,z,grass?Blocks.GRASS_BLOCK:grain>.46?SILT:Blocks.COARSE_DIRT);
			if (seed%7==0 && u>9 && Math.abs(v-line(u))>8 && grain<.4)
				c.put(x,y+1,z,grass?Blocks.SHORT_GRASS:Blocks.SHORT_DRY_GRASS);
		} else if (seed%23==0 && grain<-.2 && y>=seam+14 && u>36) {
			c.put(x,y,z,CLAY);
			c.put(x,y+1,z,Blocks.DEAD_BUSH);
		}
		return true;
	}

	static void paint(KingdomCanvas c) {
		if (c.index!=1 || !c.near(-104,296,-6,364)) return;
		var p=new KingdomLot(c,0,TURN,2);
		for (int x=c.minX;x<c.minX+16;x++) for (int z=c.minZ;z<c.minZ+16;z++) {
			int u=-x,v=TURN-z;
			if (u>=6 && u<=104 && v<=18 && v>=-50) hollow(p,u,v);
		}
		if (p.near(6,-8,50,4)) for (int u=6;u<=49;u++) {
			int y=first(u),v=line(u);
			for (int b=-1;b<=(v<line(u-1)?2:1);b++) {
				tread(p,u,y,v+b,y<first(u-1)?Direction.WEST:null);
			}
		}
		if (p.near(47,-23,49,-3)) for (int v=-3;v>=-23;v--)
			for (int u=47;u<=49;u++) tread(p,u,bend(v),v,bend(v)<bend(v+1)?Direction.SOUTH:null);
		if (p.near(48,-23,71,-21)) for (int u=48;u<=71;u++)
			for (int v=-23;v<=-21;v++) tread(p,u,lower(u),v,lower(u)<lower(u-1)?Direction.WEST:null);
		if (p.near(69,-22,71,-3)) for (int v=-22;v<=-3;v++)
			for (int u=69;u<=71;u++) tread(p,u,-4,v,null);
		if (p.near(70,-5,93,-3)) for (int u=70;u<=93;u++)
			for (int v=-5;v<=-3;v++) tread(p,u,spur(u),v,spur(u)<spur(u-1)?Direction.WEST:null);
		CopperPithead.paint(p);
		MineWinder.paint(p);
	}

	private static int line(int u) { return -Math.clamp((u-12)/3,0,3); }
	private static int first(int u) { return 9-Math.clamp((u-28)/2,0,5); }
	private static int bend(int v) { return 4-Math.clamp((-v-8)/2,0,4); }
	private static int lower(int u) { return -Math.clamp((u-50)/2,0,4); }
	private static int spur(int u) { return -4-Math.clamp((u-74)/2,0,3); }

	private static void tread(KingdomLot p,int u,int y,int v,Direction stair) {
		double wear=noise(u,v,4)+noise(v,u,2)*.46;
		Block tile=y>=8 ? wear<-.3?SILT:wear>.22?Blocks.COBBLESTONE:Blocks.COARSE_DIRT
				: wear<-.38?Blocks.TUFF:wear>.26?Blocks.ANDESITE:Blocks.STONE;
		p.put(u,y-1,v,Blocks.STONE);
		p.put(u,y,v,stair==null?tile:Blocks.COBBLESTONE);
		p.box(u,y+1,v,u,y+4,v,Blocks.AIR);
		if (stair!=null) p.stair(u,y+1,v,Blocks.COBBLESTONE_STAIRS,stair);
	}

	// Pocket centres follow the old seam rather than the walking line. Paired cuts
	// leave the west wall of the winding room broken into two blind headings.
	private record Pocket(int u,int v,int width,int depth,int floor,int height) {}
	private static final Pocket[] POCKETS={
			new Pocket(32,-2,10,8,7,12),new Pocket(42,0,11,9,4,14),
			new Pocket(43,7,9,7,4,12),new Pocket(50,-5,7,8,4,10),
			new Pocket(47,-20,8,8,0,13),new Pocket(54,-23,8,6,0,10),
			new Pocket(63,-21,8,12,-4,19),new Pocket(74,-27,13,14,-4,24),
			new Pocket(81,-32,12,13,-4,21),new Pocket(91,-37,9,5,-3,10),
			new Pocket(87,-22,10,6,-4,11),new Pocket(71,-6,6,7,-4,8),
			new Pocket(88,-4,10,7,-7,10),new Pocket(92,0,5,6,-7,8)
	};

	private static void hollow(KingdomLot p,int u,int v) {
		double cut=noise(u+29,v,4),chip=noise(u-3,v+7,2);
		int floor=99,roof=-99;
		for (var room:POCKETS) {
			int dx=u-room.u,dz=v-room.v;
			if (Math.abs(dx)>room.width+2 || Math.abs(dz)>room.depth+2) continue;
			double a=(dx+cut*1.3)/room.width,b=(dz+chip*.8)/room.depth;
			double edge=1-a*a-b*b+.08*chip;
			if (edge<=0) continue;
			int ledge=Math.max(0,(int)(2.5-8*edge+cut));
			floor=Math.min(floor,room.floor+ledge);
			roof=Math.max(roof,room.floor+3+(int)((room.height-3)*Math.sqrt(edge)+2*cut+chip));
		}
		if (u<=49 && Math.abs(v-line(u))<=5.8+cut+chip*.7) {
			int w=Math.abs(v-line(u)),y=first(u);
			floor=Math.min(floor,y+Math.max(0,w-4));
			roof=Math.max(roof,y+11-w*w/5+(int)(2*cut+chip));
		}
		if (v<=-5 && v>=-22 && Math.abs(u-48)<=3.8+cut) {
			floor=Math.min(floor,bend(v));
			roof=Math.max(roof,bend(v)+8-Math.abs(u-48)+(int)(2*chip));
		}
		if (u>=48 && u<=72 && Math.abs(v+22)<=4.4+chip) {
			floor=Math.min(floor,lower(u));
			roof=Math.max(roof,lower(u)+8+(int)(2*cut));
		}
		if (v>=-22 && v<=-4 && Math.abs(u-70)<=3.6+cut) {
			floor=Math.min(floor,-4);
			roof=Math.max(roof,3-Math.abs(u-70)+(int)(2*chip));
		}
		if (u>=70 && u<=93 && Math.abs(v+4)<=3.6+chip) {
			floor=Math.min(floor,spur(u));
			roof=Math.max(roof,spur(u)+7-Math.abs(v+4)+(int)(2*cut));
		}
		if (roof<=floor) return;
		int r=(u-63)*(u-63)*4+(v+22)*(v+22);
		if (r<83+cut*12) floor=-14+r/23;
		Block crust=cut<-.39?Blocks.TUFF:chip>.36?Blocks.ANDESITE:Blocks.STONE;
		if (floor>=4) crust=chip>.38?Blocks.COARSE_DIRT:cut>.17?SILT:Blocks.GRANITE;
		if (u<28) p.box(u,0,v,u,floor-1,v,Blocks.ANDESITE);
		p.put(u,floor,v,crust);
		p.box(u,floor+1,v,u,roof,v,Blocks.AIR);
		if (r<=54 && (hash(u,v)&7)==0) p.put(u,floor,v,Blocks.DEEPSLATE_COPPER_ORE);
		if (floor>=-4 && chip<-.43 && hash(u,v)%4==0)
			p.put(u,floor+1,v,floor>0?Blocks.RED_SANDSTONE_SLAB:Blocks.TUFF_SLAB);
	}
}
