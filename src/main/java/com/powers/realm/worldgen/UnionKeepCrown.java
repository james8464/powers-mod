package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.UnionKeep.BEAM;
import static com.powers.realm.worldgen.UnionKeep.CAP;
import static com.powers.realm.worldgen.UnionKeep.GLASS;
import static com.powers.realm.worldgen.UnionKeep.GOLD;
import static com.powers.realm.worldgen.UnionKeep.GREY;
import static com.powers.realm.worldgen.UnionKeep.HEWN;
import static com.powers.realm.worldgen.UnionKeep.JADE;
import static com.powers.realm.worldgen.UnionKeep.KNEE;
import static com.powers.realm.worldgen.UnionKeep.LAMP;
import static com.powers.realm.worldgen.UnionKeep.PEARL;
import static com.powers.realm.worldgen.UnionKeep.RIB;
import static com.powers.realm.worldgen.UnionKeep.SIDES;
import static com.powers.realm.worldgen.UnionKeep.STONE;
import static com.powers.realm.worldgen.UnionKeep.STUD;
import static com.powers.realm.worldgen.UnionKeep.WASH;
import static com.powers.realm.worldgen.UnionKeep.WHITE;
import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.WEST;

/** The low water window can be visited from the terrace. The fluted drum
 * above it takes the weight of the lantern and the four copper hips. */
final class UnionKeepCrown {
	private static final Block SLATE=Blocks.POLISHED_DEEPSLATE;
	private static final Block ROOF=Blocks.CUT_COPPER_STAIRS.waxed().oxidized();
	private static final Block AZURE=Blocks.STAINED_GLASS.lightBlue();
	private static final Block PANEL=Blocks.COPPER_GRATE.waxed().oxidized();

	private UnionKeepCrown() {}

	static void paint(KingdomCanvas c) {
		var p=new KingdomLot(c,0,0,0);
		if (c.near(-16,-97,16,-65)) {
			var lamp=p.at(0,-81,0);
			arcade(lamp);
			jewels(lamp);
			if (lamp.near(-10,-10,10,10)) needle(lamp);
		}
		for (int s:SIDES) {
			if (p.near(15*s,-110,32*s,-87)) escort(p.at(24*s,-98,0),s);
			if (p.near(10*s,-99,25*s,-86)) arch(p,s);
			if (p.near(37*s,-83,47*s,-71)) turret(p.at(s*42,-77,0),s);
		}
	}

	private static void course(KingdomLot p,int y,int r,Block surface,Block seam) {
		for (int x=-r;x<=r;x++) {
			int w=Math.min(r,r+(r+1)/2-Math.abs(x));
			p.box(x,y,-w,x,y,w,x==0?seam:surface);
			if (w<r || w==r&&Math.abs(x)==(r+1)/2) {
				p.put(x,y,w,seam);
				p.put(x,y,-w,seam);
			}
		}
		p.box(-r,y,0,r,y,0,seam);
	}

	private static void arcade(KingdomLot p) {
		course(p,52,15,STONE,GREY);
		for (int turn=0;turn<4;turn++) {
			var f=p.at(0,0,turn);
			f.box(-7,53,7,7,77,7,PEARL);
			for (int s:SIDES) {
				int u=s*8;
				f.box(u-2,53,11,u+2,55,15,GREY);
				f.box(u-1,56,12,u+1,71,14,PEARL);
				f.box(u,56,15,u,70,15,RIB);
				f.box(u,57,12,u,70,12,WHITE);
				f.box(u-2,72,11,u+2,74,15,WHITE);
				f.put(u,69,15,CAP);
				f.corbel(u,71,16,KNEE,NORTH);
				f.put(u,72,16,STUD);
				f.box(10*s,55,10,12*s,74,12,PEARL);
				f.box(10*s,53,10,12*s,54,12,STONE);
				f.box(11*s,58,12,11*s,69,12,GLASS[turn+1]);
				f.put(11*s,64,11,LAMP);
			}
			for (int x=-6;x<=6;x++) {
				int h=75-Math.abs(x);
				f.box(x,h,12,x,76,14,PEARL);
				f.put(x,h,15,x==0?STUD:WHITE);
				if (x!=0) f.corbel(x,h-1,15,KNEE,x<0?WEST:EAST);
			}
			if (turn==0) water(f);
			else {
				for (int x=-4;x<=4;x++) {
					int a=Math.abs(x);
					f.box(x,55+a,7,x,74-a,7,a==4?RIB:GLASS[x+3]);
					if (a!=4) f.put(x,65,6,LAMP);
				}
			}
		}
		course(p,77,15,BEAM,STUD);
		course(p,78,16,WHITE,GOLD);
		course(p,79,15,STONE,JADE);
		for (int i=0;i<4;i++) course(p,80+i,14-i,JADE,i%2==0?GOLD:WASH);
	}

	private static void water(KingdomLot p) {
		// The six faces of the vertical channel are sealed, including the sill
		// under the water. The lamps shine through the column from the rear.
		p.box(-2,53,8,2,55,8,STONE);
		p.box(-2,74,8,2,75,8,CAP);
		for (int s:SIDES) {
			p.box(2*s,56,8,2*s,73,8,RIB);
			p.box(2*s,55,9,2*s,74,9,JADE);
			for (int y:new int[]{56,65,73}) p.put(2*s,y,9,STUD);
		}
		p.box(-1,56,9,1,73,9,AZURE);
		p.box(-1,56,7,1,73,7,Blocks.PRISMARINE_BRICKS);
		for (int y:new int[]{57,61,66,70,73}) p.box(-1,y,7,1,y,7,Blocks.SEA_LANTERN);
		p.box(-1,56,8,1,73,8,Blocks.WATER);
	}

	private static void jewels(KingdomLot p) {
		for (int turn=0;turn<4;turn++) {
			var f=p.at(0,0,turn);
			f.box(-6,84,10,6,109,10,PEARL);
			for (int x=-5;x<=5;x++) {
				int a=Math.abs(x),h=10-2*a;
				f.box(x,96-h,10,x,96+h,10,GLASS[(x+7+turn*2)%7]);
				f.box(x,96-h,9,x,96+h,9,WHITE);
				if (a<5) f.put(x,96,9,LAMP);
				for (int s:SIDES) {
					f.box(x,96+s*(h+1),11,x,96+s*(h+2),11,WHITE);
					f.put(x,96+s*(h+2),12,a==0?STUD:JADE);
				}
			}
			for (int s:SIDES) {
				f.box(6*s,84,6,9*s,109,9,STONE);
				f.box(7*s,84,9,7*s,109,10,RIB);
				f.box(6*s,84,11,6*s,109,11,RIB);
				f.box(9*s,88,9,9*s,104,9,GOLD);
				f.box(7*s,106,8,9*s,108,10,WHITE);
				f.put(8*s,109,9,STUD);
			}
		}
		course(p,110,11,BEAM,GOLD);
		course(p,111,12,STONE,JADE);
		course(p,112,11,JADE,SLATE);
	}

	private static void needle(KingdomLot p) {
		for (int y=113;y<=127;y++) {
			int r=Math.max(3,10-(y-113)/2);
			course(p,y,r,y<118?JADE:WASH,y==120?GOLD:WHITE);
		}
		course(p,128,4,SLATE,GOLD);
		for (int i=0;i<4;i++) {
			var f=p.at(0,0,i);
			f.box(2,129,2,2,136,2,WHITE);
			f.box(0,129,2,0,136,2,GLASS[2]);
			f.put(2,134,2,STUD);
		}
		p.box(0,129,0,0,136,0,LAMP);
		course(p,137,4,GOLD,WHITE);
		for (int i=0;i<9;i++) course(p,138+i,3-i/3,JADE,i==6?WHITE:WASH);
		p.box(0,147,0,0,155,0,SLATE);
		p.put(0,148,0,STUD);
		p.put(0,154,0,LAMP);
		p.put(0,155,0,Blocks.GOLD_BLOCK);
		p.box(-2,151,0,2,151,0,GOLD);
		p.put(-2,152,0,WHITE);
		p.put(2,150,0,WHITE);
	}

	private static void escort(KingdomLot p,int s) {
		// These northern towers spring from the ground, not the roof.
		for (int i=0;i<4;i++) {
			var f=p.at(0,0,i);
			f.box(-4,0,4,4,6,4,GREY);
			f.box(-4,7,4,4,64,4,PEARL);
			for (int x:new int[]{-3,3}) {
				f.box(x,1,5,x,63,5,RIB);
				f.box(x,1,6,x,5,6,STONE);
				f.stair(x,6,6,KNEE,NORTH);
				for (int y:new int[]{6,15,28,41,54,62}) f.put(x,y,5,CAP);
			}
			for (int y:new int[]{8,21,34,47}) {
				f.box(-1,y,4,1,y+8,4,AZURE);
				f.box(0,y,4,0,y+8,4,HEWN);
				f.put(0,y+7,4,LAMP);
				f.box(-2,y-1,5,2,y-1,5,STONE);
				f.box(-3,y+9,5,3,y+9,5,GOLD);
			}
			f.box(-3,66,3,3,73,3,GLASS[s<0?5:1]);
			f.box(3,66,3,3,74,3,RIB);
			f.box(0,66,3,0,73,3,PANEL);
			f.put(0,71,2,LAMP);
		}
		course(p,64,5,BEAM,STUD);
		course(p,65,6,WHITE,GOLD);
		course(p,74,5,STONE,HEWN);
		int top=s<0?94:89;
		for (int y=75;y<=top;y++) {
			int r=1+(top-y)*5/(top-75);
			course(p,y,r,y<81?JADE:WASH,y==75?WHITE:SLATE);
		}
		p.box(0,top+1,0,0,top+5,0,GOLD);
		p.put(0,top+5,0,LAMP);
	}

	private static void arch(KingdomLot p,int s) {
		for (int d=0;d<=10;d++) {
			int x=s*(12+d),z=-90-d/2,low=71-d;
			p.box(x,low,z-1,x,low+3,z+1,WHITE);
			p.put(x,low,z+2,STONE);
			p.put(x,low+4,z,GOLD);
			p.box(x,low-12,z-1,x,low-11,z+1,RIB);
			if (d%3==0) p.box(x,low-10,z,x,low-1,z,HEWN);
		}
		// Root the return buttress in the north wall of the side chamber.
		for (int z=-93;z<=-87;z++) {
			int h=19+(z+93)*4;
			p.box(23*s,0,z,25*s,h,z,STONE);
			p.box(23*s,h,z,25*s,h+1,z,WHITE);
			p.put(24*s,h+2,z,STUD);
		}
	}

	private static void turret(KingdomLot p,int s) {
		for (int i=0;i<4;i++) {
			var f=p.at(0,0,i);
			f.box(-3,0,3,3,43,3,PEARL);
			f.box(3,0,3,3,44,3,STONE);
			f.box(-1,0,4,1,5,4,GREY);
			f.box(0,6,4,0,43,4,RIB);
			for (int y:new int[]{7,19,31}) {
				f.box(-2,y,3,2,y+6,3,AZURE);
				f.put(0,y+1,4,STUD);
				f.box(-3,y+7,4,3,y+7,4,STONE);
			}
			f.box(3,46,3,3,55,3,RIB);
			f.box(-3,55,3,3,55,3,BEAM);
			f.hanging(0,54,3);
			f.corbel(3,54,4,KNEE,NORTH);
		}
		course(p,44,4,GREY,GOLD);
		course(p,45,5,WHITE,HEWN);
		for (int y=56;y<=68;y++) course(p,y,5-(y-56)/3,JADE,y==56?GOLD:WHITE);
		p.box(0,69,0,0,73,0,BEAM);
		p.box(s,70,0,2*s,72,0,GLASS[s<0?4:3]);
		p.put(0,74,0,STUD);
	}
}
