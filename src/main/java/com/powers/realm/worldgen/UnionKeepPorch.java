package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;

import static com.powers.realm.worldgen.UnionKeep.BEAM;
import static com.powers.realm.worldgen.UnionKeep.CAP;
import static com.powers.realm.worldgen.UnionKeep.COLOURS;
import static com.powers.realm.worldgen.UnionKeep.GLASS;
import static com.powers.realm.worldgen.UnionKeep.GOLD;
import static com.powers.realm.worldgen.UnionKeep.GREY;
import static com.powers.realm.worldgen.UnionKeep.HEWN;
import static com.powers.realm.worldgen.UnionKeep.KNEE;
import static com.powers.realm.worldgen.UnionKeep.LAMP;
import static com.powers.realm.worldgen.UnionKeep.PEARL;
import static com.powers.realm.worldgen.UnionKeep.RIB;
import static com.powers.realm.worldgen.UnionKeep.SIDES;
import static com.powers.realm.worldgen.UnionKeep.STONE;
import static com.powers.realm.worldgen.UnionKeep.STUD;
import static com.powers.realm.worldgen.UnionKeep.WHITE;
import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.WEST;

/** A fan of coloured stone joins the two seven-light jambs under the balcony. */
final class UnionKeepPorch {
	private UnionKeepPorch() {}

	static void paint(KingdomCanvas c) {
		var p=new KingdomLot(c,0,0,0);
		for (int z=Math.max(-41,c.minZ);z<=Math.min(-25,c.minZ+15);z++) {
			int width=Math.min(20,12+(-25-z)/2);
			for (int x=-width;x<=width;x++) {
				int a=Math.abs(x);
				p.put(x,0,z,a==5?GREY:a==width?STONE:(a+z)%4==0?Blocks.POLISHED_CALCITE:WHITE);
				if (a==4 && z%4==0) p.put(x,0,z,Blocks.SEA_LANTERN);
			}
		}
		if (c.near(-6,-36,6,-25)) portal(p);
		for (int s:SIDES) if (p.near(5*s,-43,21*s,-25)) {
			pier(p,s);
			cloister(p,s);
		}
		if (c.near(-14,-35,14,-25)) pediment(p);
		terrace(p);
	}

	private static void portal(KingdomLot p) {
		for (int x=-5;x<=5;x++) {
			int a=Math.abs(x),low=16-a;
			p.box(x,low,-34,x,23,-29,PEARL);
			p.box(x,low,-28,x,low+1,-28,WHITE);
			p.box(x,low,-35,x,low+1,-35,STONE);
			p.box(x,low,-33,x,low,-30,HEWN);
			p.put(x,low,-27,a==0?STUD:STONE);
			if (a>0) p.corbel(x,low-1,-27,KNEE,x<0?WEST:EAST);
			p.box(x,24,-33,x,46,-32,PEARL);
		}
		for (int s:SIDES) {
			p.box(3*s,13,-31,3*s,14,-31,GOLD);
			p.box(3*s,11,-31,3*s,12,-31,Blocks.IRON_CHAIN);
			p.hanging(3*s,10,-31);
			p.box(5*s,1,-35,5*s,11,-28,PEARL);
			openLeaf(p,s);
		}
	}

	// Seen end-on from the avenue, the two gate leaves unfold into a
	// pair of full-height, cross-braced oak panels on the way through.
	private static void openLeaf(KingdomLot p,int s) {
		int x=5*s;
		var peg=Blocks.DARK_OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS,Direction.Axis.X);
		var rail=Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS,Direction.Axis.Z);
		p.box(x,1,-34,x,10,-26,Blocks.STRIPPED_OAK_LOG);
		for (int k=0;k<9;k++) {
			int z=-34+k;
			p.put(x,1+k,z,HEWN);
			p.put(x,9-k,z,HEWN);
			for (int y:new int[]{1,5,9,10}) p.state(x,y,z,rail);
			if (k%4==0) {
				p.box(x,1,z,x,10,z,BEAM);
				for (int y:new int[]{1,5,9}) p.state(x,y,z,peg);
			}
		}
		for (int y:new int[]{2,8}) {
			p.box(x,y,-28,x,y,-26,GOLD);
			p.put(x,y,-25,STUD);
			p.put(x,y,-34,STUD);
		}
		for (int y=3;y<=7;y++) p.shutter(x,y,-25,Blocks.SPRUCE_TRAPDOOR);
		p.put(x,10,-26,CAP);
		p.stair(x,11,-26,KNEE,NORTH);
	}

	private static void pediment(KingdomLot p) {
		for (int x=-14;x<=14;x++) {
			int a=Math.abs(x), top=43-a, foot=a<=5?17:a<=11?24:26;
			p.box(x,foot,-31,x,top-1,-27,BEAM);
			p.box(x,top,-31,x,top,-26,HEWN);
			p.box(x,top-1,-26,x,top-1,-25,WHITE);
			if (a!=0) {
				p.stair(x,top,-25,KNEE,x<0?EAST:WEST);
				p.corbel(x,top-2,-25,Blocks.DARK_OAK_STAIRS,x<0?WEST:EAST);
			}
			p.put(x,top-3,-26,a%4==0?STUD:HEWN);
			p.put(x,foot,-26,a==0||a==12?GOLD:HEWN);
			if (a>11) continue;
			// Spokes widen with the angle from the copper pin, tapering
			// at both corners where they meet the carved shoulders.
			int base=Math.max(18+(3*a+3)/4,foot+1);
			int high=37-Math.max(0,a-3);
			for (int y=base;y<=high;y++) {
				double ray=Math.toDegrees(Math.atan2(x,y-17.0))/13;
				int band=Math.clamp(3+(int)Math.round(ray),0,6);
				boolean seam=y>=27 && Math.abs(ray-Math.rint(ray))>.42;
				p.put(x,y,-27,seam?BEAM:y==high-1?LAMP:COLOURS[band]);
				if (!seam) p.put(x,y,-26,GLASS[band]);
			}
			p.put(x,high+1,-26,a%3==0?GOLD:HEWN);
		}
		for (int s:SIDES) {
			p.box(s*13,25,-32,s*13,27,-27,BEAM);
			p.box(s*13,23,-27,s*13,24,-27,Blocks.IRON_CHAIN);
			p.hanging(s*13,22,-27);
			p.put(13*s,26,-26,STUD);
			p.line(5*s,16,-26,1*s,16,-26,HEWN);
			p.line(5*s,15,-26,2*s,15,-26,BEAM);
			p.line(2*s,16,-26,6*s,20,-26,HEWN);
			p.put(5*s,19,-26,STUD);
		}
		p.box(0,16,-26,0,18,-26,GOLD);
		p.put(0,17,-25,STUD);
		p.put(0,43,-25,CAP);
		p.put(0,44,-26,LAMP);
		p.put(0,45,-26,Blocks.POLISHED_CALCITE_SLAB);
	}

	private static void pier(KingdomLot p,int s) {
		int x=9*s;
		p.box(6*s,1,-35,12*s,4,-27,STONE);
		p.box(6*s,5,-35,12*s,29,-28,PEARL);
		p.box(6*s,30,-36,11*s,45,-32,PEARL);
		for (int d:SIDES) {
			int post=x+d*3;
			p.box(post,1,-28,post,3,-25,GREY);
			p.box(post,4,-28,post,20,-26,RIB);
			p.put(post,3,-25,CAP);
			p.put(post,20,-26,GOLD);
			p.stair(post,21,-26,KNEE,NORTH);
			p.box(post,21,-29,post,28,-27,WHITE);
			p.stair(post,29,-27,KNEE,NORTH);
			p.box(post,30,-32,post,36,-31,STONE);
			p.stair(post,37,-31,KNEE,NORTH);
			p.box(x+2*d,4,-28,x+2*d,22,-27,WHITE);
			p.box(x+2*d,22,-27,x+2*d,24,-27,BEAM);
			p.box(x+2*d,25,-29,x+2*d,28,-27,WHITE);
			p.put(x+2*d,25,-26,STUD);
		}
		p.box(x-1,3,-27,x+1,4,-27,Blocks.AIR);
		for (int i=0;i<7;i++) {
			int h=3+i*2;
			p.box(x-1,h,-28,x+1,h+1,-28,COLOURS[i]);
			p.box(x,h,-27,x,h+1,-27,GLASS[i]);
		}
		p.box(x-1,2,-27,x+1,2,-27,WHITE);
		p.box(x-1,17,-27,x+1,17,-27,BEAM);
		p.box(x-1,18,-28,x+1,23,-28,LAMP);
		p.box(x-1,18,-27,x+1,23,-27,Blocks.STAINED_GLASS.yellow());
		p.box(x,18,-26,x,23,-26,Blocks.COPPER_GRATE.waxed().unaffected());
		p.box(x-1,24,-28,x+1,24,-27,BEAM);
		p.put(x,25,-27,STUD);
		for (int i=0;i<4;i++) {
			p.box(x-2,27+i,-28-i,x+2,27+i,-28-i,STONE);
			p.corbel(x,25+i,-27-i,KNEE,NORTH);
		}
		p.box(x,30,-32,x,43,-32,RIB);
		p.box(x,39,-33,x,46,-33,BEAM);
	}

	private static void cloister(KingdomLot p,int s) {
		// Side arcades let a visitor turn off the forecourt before the threshold.
		p.box(13*s,13,-42,19*s,14,-36,STONE);
		p.box(13*s,15,-42,19*s,23,-38,HEWN);
		p.box(13*s,24,-42,19*s,44,-39,PEARL);
		for (int i:new int[]{13,17}) {
			int x=i*s,z=i==13?-34:-39;
			p.box(x-1,1,z-1,x+1,3,z+1,GREY);
			p.box(x,4,z,x,11,z,RIB);
			p.box(x-1,12,z-1,x+1,13,z+1,WHITE);
			p.box(x,13,z-2,x,14,z+1,STONE);
			p.box(x,15,z-4,x,29,z-3,RIB);
			p.box(x,16,z-3,x,22,z-3,Blocks.STAINED_GLASS.lightBlue());
			p.put(x,19,z-4,LAMP);
			p.box(x,31,z-3,x,39,z-3,RIB);
			p.put(x,37,z-3,CAP);
		}
		for (int x=14;x<=18;x++) {
			p.box(x*s,17,-38,x*s,20,-38,GLASS[x-14]);
			p.put(x*s,21,-38,HEWN);
		}
		p.box(15*s,14,-36,15*s,14,-34,BEAM);
		p.box(15*s,10,-34,15*s,13,-34,Blocks.IRON_CHAIN);
		p.hanging(15*s,9,-34);
		p.box(19*s,0,-41,20*s,12,-40,PEARL);
		p.box(18*s,1,-40,18*s,10,-40,RIB);
		p.put(18*s,11,-40,CAP);
	}

	private static void terrace(KingdomLot p) {
		for (int x=-24;x<=24;x++) {
			int a=Math.abs(x),lip=-29-Math.min(13,a*a/32);
			p.box(x,51,-42,x,51,lip,STONE);
			p.box(x,52,-42,x,52,lip,a==4?GREY:PEARL);
			p.put(x,53,lip,a<=2?Blocks.GLASS:WHITE);
			int span=-29-Math.min(13,(a+1)*(a+1)/32);
			if (span<lip) p.box(x,53,span+1,x,53,lip,WHITE);
			if (a==5 || a==12 || a==17 || a==21) {
				p.put(x,53,lip,CAP);
				p.put(x,54,lip,Blocks.LANTERN);
			}
			p.put(x,51,lip,a%4==0?STUD:GOLD);
			p.box(x,48,lip-2,x,50,lip-1,PEARL);
			p.corbel(x,50,lip,KNEE,NORTH);
			if (a<=20) {
				p.box(x,45,lip-4,x,47,lip-3,a%4==0?BEAM:WHITE);
				p.box(x,48,lip-4,x,49,lip-3,STONE);
				if (a%4==0) p.corbel(x,47,lip-2,KNEE,NORTH);
			}
		}
		p.box(-2,52,-34,2,52,-30,WHITE);
		p.put(0,52,-32,Blocks.LODESTONE);
	}
}
