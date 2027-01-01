package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.UnionWardTimber.BEAM;
import static com.powers.realm.worldgen.UnionWardTimber.BOTH;
import static com.powers.realm.worldgen.UnionWardTimber.COPPER;
import static com.powers.realm.worldgen.UnionWardTimber.CUT;
import static com.powers.realm.worldgen.UnionWardTimber.LIP;
import static com.powers.realm.worldgen.UnionWardTimber.OAK;
import static com.powers.realm.worldgen.UnionWardTimber.POST;
import static com.powers.realm.worldgen.UnionWardTimber.SILL;
import static com.powers.realm.worldgen.UnionWardTimber.STEP;
import static com.powers.realm.worldgen.UnionWardTimber.TRIM;
import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** The warm quarter. The dray road forks at the well. A lane behind the smithy
 * serves the orchard and the sawyers without sending wagons through the square. */
final class UnionWard {
	private UnionWard() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-116,10,-12,103)) return;
		paving(c);
		if (c.near(-112,13,-85,39)) UnionWardShops.bakehouse(south(c,-98,26));
		if (c.near(-82,11,-66,36)) UnionWardShops.draper(south(c,-74,23));
		if (c.near(-57,11,-32,40)) UnionWardInn.paint(south(c,-45,25));
		if (c.near(-30,12,-13,40)) UnionWardShops.herbalist(south(c,-22,26));
		if (c.near(-110,47,-85,72)) UnionWardWorks.smith(north(c,-97,59));
		if (c.near(-82,55,-63,80)) UnionWardWorks.wheelwright(north(c,-73,66));
		if (c.near(-54,53,-22,79)) UnionWardHouse.paint(north(c,-38,65));
		if (c.near(-60,43,-52,51)) well(new KingdomLot(c,-56,47,0));
		UnionWardYards.paint(c);
		UnionWardPatios.paint(c);
	}

	// Turn the canvas, including directional states, so even the stair flights
	// and halves of beds can be laid out in the joiner's street coordinates.
	private static KingdomLot south(KingdomCanvas c,int x,int z) {
		return new KingdomLot(new KingdomCanvas(c.index,c.minX-x,c.minZ-z,
				(u,h,v,state)->c.state(x+u,h,z+v,state)),0,0,0);
	}

	private static KingdomLot north(KingdomCanvas c,int x,int z) {
		return new KingdomLot(new KingdomCanvas(c.index,x-c.minX-15,z-c.minZ-15,
				(u,h,v,state)->c.state(x-u,h,z-v,state.rotate(Rotation.CLOCKWISE_180))),0,0,0);
	}

	private static final int[][] STREET={
			{-12,46,-21,46,-35,44,-44,45,-52,42,-57,41,-64,45,-71,47,-81,44,-97,42,-107,44,-111,48},
			{-62,10,-62,16,-61,21,-62,29,-61,41,-62,48,-59,55,-58,63,-59,75,-55,83},
			{-100,34,-100,42},{-77,31,-77,45},{-46,35,-45,44},{-20,33,-20,46},
			{-94,53,-94,42},{-72,59,-72,47},{-39,58,-39,45}
	};
	private static final int[][] LANE={
			{-84,15,-84,33,-86,42,-83,53,-84,68,-83,76,-76,83,-65,85,-54,83,-41,86,-30,84,-20,79,-17,68,-18,46},
			{-111,48,-112,58,-109,66,-100,73,-84,75},
			{-55,83,-53,92,-45,97,-35,98},
			{-74,84,-78,93,-72,99},
			{-18,48,-27,50,-35,47},{-31,44,-31,23,-33,16},
			{-59,55,-52,51,-46,46},{-64,46,-70,51,-74,49}
	};

	private static void paving(KingdomCanvas c) {
		// Clip each length to this tile. The squared distance to the nearest
		// centre line also forms the worn shoulder at each bend and junction.
		float[] band=new float[256];
		for (int[] lane:LANE) stripe(c,band,lane,2.05);
		for (int[] path:STREET) stripe(c,band,path,3.05);
		for (int x=Math.max(-116,c.minX);x<=Math.min(-12,c.minX+15);x++)
			for (int z=Math.max(10,c.minZ);z<=Math.min(103,c.minZ+15);z++) {
				if (x*x+z*z>=138*138) continue;
				float depth=band[(x-c.minX)*16+z-c.minZ];
				int r=(x+56)*(x+56)+(z-47)*(z-47);
				if (depth<=0 && r>77) continue;
				int seed=hash(x,z);
				Block finish;
				if (x==-12 && Math.abs(z-46)<=2 || z==10 && Math.abs(x+62)<=2) finish=CUT;
				else if (x==-12 || z==10) continue;
				else if (r<68) {
					finish=r<17?Blocks.POLISHED_ANDESITE:r<29 || r>=56?CUT:seed%5==0?Blocks.ANDESITE:SILL;
				} else if (depth>2) finish=seed%4==0?Blocks.ANDESITE:SILL;
				else if (depth>1) finish=seed%7==0?Blocks.MOSSY_COBBLESTONE:seed%3==0?Blocks.STONE:SILL;
				else if (depth>.38) finish=seed%5<2?Blocks.ANDESITE:seed%4==0?Blocks.PACKED_MUD:CUT;
				else if (seed%5==0) finish=Blocks.COARSE_DIRT;
				else if (seed%5==1) finish=Blocks.MOSSY_COBBLESTONE;
				else continue;
				c.put(x,0,z,finish);
			}
	}

	private static void stripe(KingdomCanvas c,float[] band,int[] points,double width) {
		for (int i=2;i<points.length;i+=2) {
			int a=points[i-2],b=points[i-1],u=points[i],v=points[i+1],dx=u-a,dz=v-b;
			int x0=Math.max(c.minX,Math.min(a,u)-3),x1=Math.min(c.minX+15,Math.max(a,u)+3);
			int z0=Math.max(c.minZ,Math.min(b,v)-3),z1=Math.min(c.minZ+15,Math.max(b,v)+3);
			double length2=dx*dx+dz*dz;
			for (int x=x0;x<=x1;x++) for (int z=z0;z<=z1;z++) {
				double t=Math.clamp(((x-a)*dx+(z-b)*dz)/length2,0,1);
				double du=x-a-t*dx,dv=z-b-t*dz;
				int index=(x-c.minX)*16+z-c.minZ;
				band[index]=Math.max(band[index],(float)(width-Math.sqrt(du*du+dv*dv)));
			}
		}
	}

	private static void well(KingdomLot p) {
		// A raised lip and shallow stone bottom let a fallen visitor jump out.
		p.box(-2,-1,-2,2,-1,2,CUT);
		p.box(-2,0,-2,2,0,2,SILL);
		p.box(-1,0,-1,1,0,1,Blocks.WATER);
		for (int turn=0;turn<4;turn++) {
			var rim=p.at(0,0,turn);
			rim.put(-2,1,2,Blocks.MOSSY_STONE_BRICKS);
			rim.put(2,0,3,COPPER);
			rim.put(1,1,2,Blocks.STONE_BRICK_SLAB);
			rim.put(-1,1,2,Blocks.STONE_BRICK_SLAB);
			if ((turn&1)==0) rim.put(0,1,2,Blocks.SMOOTH_STONE_SLAB);
		}
		for (int s:BOTH) {
			p.box(s*2,1,0,s*2,6,0,POST);
			p.put(s*2,1,0,Blocks.CHISELED_STONE_BRICKS);
			p.box(s*2,6,-2,s*2,6,2,BEAM);
			p.box(s*2,4,-1,s*2,4,1,OAK);
			p.shutter(s*2,4,2,Blocks.SPRUCE_TRAPDOOR);
			p.hanging(s*2,5,s*2);
			p.corbel(s,5,0,STEP,s<0?WEST:EAST);
			for (int x=-3;x<=3;x++) {
				p.stair(x,6,s*3,TRIM,s<0?SOUTH:NORTH);
				p.stair(x,7,s*2,STEP,s<0?SOUTH:NORTH);
				p.put(x,7,s,BEAM);
				p.stair(x,8,s,Math.abs(x)==3?TRIM:STEP,s<0?SOUTH:NORTH);
			}
		}
		p.box(-3,8,0,3,8,0,BEAM);
		p.box(-3,9,0,3,9,0,LIP);
		p.box(-2,6,0,2,6,0,OAK);
		p.box(0,3,0,0,5,0,Blocks.IRON_CHAIN);
		p.put(0,2,0,Blocks.CAULDRON);
		p.put(3,1,1,Blocks.BARREL);
		p.put(3,2,1,Blocks.FLOWER_POT);
	}
}
