package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** Four keepers of the hours, carried on the outside returns of the palace walls. */
final class MeridianBelfries {
	private static final Block FOOT=Blocks.POLISHED_BLACKSTONE_BRICKS, INK=Blocks.POLISHED_BLACKSTONE;
	private static final Block TILE=Blocks.DEEPSLATE_TILES, BEAM=Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block POST=Blocks.SPRUCE_WOOD, STONE=Blocks.POLISHED_GRANITE;
	private static final Block COPPER=Blocks.CUT_COPPER.waxed().unaffected(), BROWN=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block JADE=Blocks.CUT_COPPER.waxed().oxidized(), GREEN=Blocks.CUT_COPPER.waxed().weathered();
	private static final Block CAP=Blocks.CHISELED_COPPER.waxed().unaffected(), GRATE=Blocks.COPPER_GRATE.waxed().exposed();
	private static final Block SHINE=Blocks.OCHRE_FROGLIGHT, GOLD=Blocks.GOLD_BLOCK;
	private static final Block RIB=Blocks.CUT_COPPER_STAIRS.waxed().oxidized();
	private static final int[] SIDES={-1,1};

	private MeridianBelfries() {}

	static void paint(KingdomCanvas c) {
		for (int turn=0;turn<4;turn++) {
			var p=new KingdomLot(c,0,0,turn).at(33,33,0);
			if (!p.near(-10,-10,10,10)) continue;
			shoe(p);
			switch (turn) {
				case 0 -> greatBell(p);
				case 1 -> pendulum(p);
				case 2 -> twins(p);
				case 3 -> windlass(p);
			}
		}
	}

	// In the turned frame the two positive half-axes point out over the mirror.
	// On the other side each course meets the actual pitch of the hip.
	private static void shoe(KingdomLot p) {
		for (int x=-6;x<=6;x++) for (int z=-6;z<=6;z++) {
			if (Math.abs(x)+Math.abs(z)>9) continue;
			int d=Math.max(x,z);
			int lo=d< -2?61+(5-d)*2/3:d>5?63:60;
			if (x>=-2 && z>=-2 && d<=3) {
				p.box(x,53,z,x,56,z,x+z==5?POST:STONE);
				p.box(x,57,z,x,59,z,FOOT);
			}
			p.box(x,lo,z,x,67,z,Blocks.BRICKS);
		}
		for (int i:new int[]{0,3}) {
			var f=p.at(0,0,i);
			for (int x:new int[]{-3,0,3}) {
				f.box(x,55,4,x,61,5,BEAM);
				f.put(x,56,5,STONE);
				f.put(x,57,5,CAP);
				f.box(x,60,6,x,64,6,INK);
				f.corbel(x,59,6,Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS,NORTH);
				f.corbel(x,63,7,Blocks.SPRUCE_STAIRS,NORTH);
				f.put(x,64,7,COPPER);
				f.put(x,65,7,JADE);
				f.put(x,65,6,BEAM);
			}
			for (int x:new int[]{-2,-1,1,2}) {
				f.box(x,61,5,x,64,5,SHINE);
				f.box(x,61,6,x,64,6,GRATE);
			}
		}
		step(p,66,7,FOOT,BEAM);
		step(p,67,7,BEAM,COPPER);
		step(p,68,6,Blocks.SPRUCE_PLANKS,INK);
		// Two steps enter from the inward copper roof beside the hip rafter.
		p.stair(-8,67,-2,Blocks.SPRUCE_STAIRS,EAST);
		p.stair(-7,68,-2,Blocks.SPRUCE_STAIRS,EAST);
	}

	// An eight-sided shingled course with raised meridian ribs.
	private static void step(KingdomLot p,int y,int r,Block body,Block rib) {
		for (int x=-r;x<=r;x++) {
			int n=Math.min(r,r+(r+1)/2-Math.abs(x));
			p.box(x,y,-n,x,y,n,x==0?rib:body);
		}
		p.box(-r,y,0,r,y,0,rib);
	}

	private static void posts(KingdomLot p,int radius,int head) {
		for (int i=0;i<4;i++) {
			var face=p.at(0,0,i);
			int u=radius;
			face.put(u,68,u,FOOT);
			face.box(u,69,u,u,71,u,FOOT);
			face.box(u,72,u,u,head-1,u,POST);
			face.put(u,72,u,CAP);
			face.put(u,head-2,u,GREEN);
			face.box(-u,head,u,u,head,u,BEAM);
			for (int s:SIDES) {
				face.box(s*u,69,u-1,s*u,70,u-1,STONE);
				face.stair(s*u,71,u-1,Blocks.POLISHED_GRANITE_STAIRS,SOUTH);
				face.corbel(s*u,head-1,u+1,Blocks.SPRUCE_STAIRS,NORTH);
				face.put(s*u,head,u+1,CAP);
				face.corbel(s*(u-1),head-2,u,Blocks.SPRUCE_STAIRS,s>0?EAST:WEST);
				face.put(s*(u-1),head-1,u,BEAM);
				face.corbel(s*(u-2),head-1,u,Blocks.SPRUCE_STAIRS,s>0?EAST:WEST);
			}
		}
	}

	private static void greatBell(KingdomLot p) {
		posts(p,4,85);
		// The little service bell and its telltale lamp share the lever's support.
		p.box(-1,69,4,2,69,4,BEAM);
		p.workstation(0,70,4,Blocks.BELL);
		p.put(1,70,4,COPPER);
		p.put(2,70,4,Blocks.REDSTONE_LAMP);
		p.state(1,70,5,Blocks.LEVER.defaultBlockState()
				.setValue(BlockStateProperties.ATTACH_FACE,AttachFace.WALL)
				.setValue(BlockStateProperties.HORIZONTAL_FACING,SOUTH));
		p.box(-4,84,0,4,85,0,INK);
		p.box(0,81,0,0,83,0,BEAM);
		for (int s:SIDES) {
			p.box(s*2,80,0,s*2,83,0,Blocks.IRON_CHAIN);
			p.box(s*4,82,0,s*4,84,0,BROWN);
			p.put(s*5,83,0,CAP);
		}
		step(p,81,1,INK,CAP);
		step(p,80,2,BROWN,GOLD);
		for (int y=77;y<=79;y++) step(p,y,2,COPPER,y==78?SHINE:BROWN);
		step(p,76,3,GOLD,COPPER);
		step(p,75,3,BROWN,INK);
		p.put(0,74,0,INK);
		p.put(0,73,0,SHINE);
		step(p,86,7,FOOT,BROWN);
		step(p,87,8,JADE,COPPER);
		for (int y=88;y<=91;y++) step(p,y,94-y,GREEN,JADE);
		step(p,92,3,BEAM,GOLD);
		for (int i=0;i<4;i++) {
			var f=p.at(0,0,i);
			f.box(2,93,2,2,99,2,POST);
			f.box(0,94,2,0,98,2,Blocks.STAINED_GLASS.orange());
			f.put(0,93,2,GRATE);
			f.put(0,99,2,COPPER);
			f.corbel(2,99,3,Blocks.SPRUCE_STAIRS,NORTH);
		}
		p.box(0,93,0,0,99,0,SHINE);
		step(p,100,4,INK,BROWN);
		int[] radii={5,4,3,3,2,2,2,1,1,1};
		for (int i=0;i<radii.length;i++) step(p,101+i,radii[i],i<4?JADE:GREEN,i==0?COPPER:JADE);
		p.box(0,111,0,0,117,0,INK);
		p.put(0,111,0,CAP);
		p.put(0,117,0,GOLD);
		p.box(-4,114,0,5,114,0,COPPER);
		for (int y:new int[]{113,115}) {
			p.box(-5,y,0,-3,y,0,JADE);
			p.put(4,y,0,GOLD);
		}
		p.put(5,114,0,GOLD);
	}

	private static void pendulum(KingdomLot p) {
		posts(p,5,83);
		p.box(-4,82,0,4,83,0,POST);
		for (int s:SIDES) {
			p.box(s*4,69,s*4,s*4,83,s*4,BEAM);
			p.box(s*5,81,-4,s*5,82,4,INK);
			p.box(s*5,73,-5,s*5,73,5,JADE);
			p.box(0,79,s,0,82,s,Blocks.IRON_CHAIN);
			p.box(1,76,s,1,79,s,Blocks.IRON_CHAIN);
		}
		p.box(1,75,0,1,79,0,BROWN);
		p.box(0,79,0,0,81,0,BROWN);
		for (int i=-3;i<=3;i++) {
			int w=Math.abs(i)==3?1:Math.abs(i)==2?2:3;
			p.box(1-w,73+i,-1,1+w,73+i,1,BROWN);
			if (w>=2) p.box(2-w,73+i,-1,w,73+i,1,COPPER);
		}
		for (int s:SIDES) {
			p.box(-1,73,s*2,3,73,s*2,GOLD);
			p.box(1,71,s*2,1,75,s*2,GOLD);
			p.put(1,73,s*2,SHINE);
		}
		step(p,84,8,FOOT,COPPER);
		int[] radii={9,7,6,5,5,6,6,5,4,3,2,1};
		for (int i=0;i<radii.length;i++)
			step(p,85+i,radii[i],i==0?JADE:i<5?GREEN:BROWN,i<5?COPPER:JADE);
		p.box(0,97,0,0,101,0,INK);
		p.put(0,98,0,GOLD);
		p.put(0,101,0,SHINE);
	}

	private static void twins(KingdomLot p) {
		// Two narrow chime racks share one suspended timber roof.
		posts(p,4,81);
		for (int s:SIDES) {
			p.box(s*4,80,-4,s*4,81,4,INK);
			p.box(s*3,71,-4,s*3,80,-4,BEAM);
			p.box(s*3,71,4,s*3,80,4,BEAM);
			p.box(s*3,69,-4,s*3,70,4,FOOT);
			p.box(s*3,71,-3,s*3,71,3,COPPER);
			for (int z=-2;z<=2;z+=2) {
				int bottom=73+(z+2)/2+(s>0?0:1);
				p.box(s*4,bottom,z,s*4,79,z,BROWN);
				p.put(s*4,79,z,INK);
				p.put(s*4,bottom,z,GOLD);
				p.put(s*4,bottom-1,z,SHINE);
			}
			for (int i=0;i<4;i++) {
				p.box(-7,82+i,s*(6-i),7,82+i,s*(6-i),TILE);
				for (int x=-7;x<=7;x++) p.stair(x,83+i,s*(6-i),x%4==0?RIB:
						Blocks.DEEPSLATE_TILE_STAIRS,s<0?SOUTH:NORTH);
			}
			turret(p.at(s*4,0,0),s<0?110:103);
		}
		p.box(-1,81,-4,1,81,4,BEAM);
		p.box(-1,82,-3,1,84,3,TILE);
		p.box(-1,85,-2,1,86,2,JADE);
		p.box(-1,87,0,1,87,0,BROWN);
	}

	private static void turret(KingdomLot p,int tip) {
		step(p,82,3,FOOT,COPPER);
		for (int i=0;i<4;i++) {
			var f=p.at(0,0,i);
			f.box(-2,83,2,2,89,2,Blocks.BRICKS);
			f.box(2,83,2,2,89,2,BEAM);
			f.box(0,85,2,0,88,2,SHINE);
			f.box(0,85,3,0,88,3,GRATE);
			f.box(-2,89,3,2,89,3,COPPER);
		}
		step(p,90,4,INK,JADE);
		for (int y=91;y<tip-3;y++) {
			int r=y<94?3:y<(tip+89)/2?2:1;
			step(p,y,r,TILE,y==tip-5?COPPER:GREEN);
		}
		p.box(0,tip-3,0,0,tip,0,INK);
		p.put(0,tip-2,0,SHINE);
		p.put(0,tip,0,GOLD);
	}

	private static void windlass(KingdomLot p) {
		posts(p,4,82);
		p.box(-5,74,0,5,78,0,POST);
		p.box(-5,76,-1,5,76,1,BEAM);
		for (int s:SIDES) {
			p.box(s*5,69,0,s*5,81,0,INK);
			p.box(s*4,69,0,s*4,81,0,BEAM);
			p.box(s*4,82,-4,s*4,82,4,POST);
			p.box(s*3,75,-1,s*3,77,1,BROWN);
			p.box(s*3,74,0,s*3,78,0,COPPER);
			p.put(s*6,76,0,CAP);
			spool(p,s);
		}
		step(p,83,7,INK,COPPER);
		step(p,84,7,JADE,GREEN);
		step(p,85,5,GREEN,COPPER);
		for (int i=0;i<4;i++) {
			var f=p.at(0,0,i);
			f.box(-3,86,3,3,88,3,Blocks.STAINED_GLASS.orange());
			f.box(3,86,3,3,88,3,POST);
			f.box(0,86,3,0,88,3,COPPER);
			f.box(5,85,5,5,89,5,INK);
			f.put(5,86,5,JADE);
			f.put(5,88,5,SHINE);
			f.put(5,90,5,CAP);
		}
		p.box(-1,86,-1,1,88,1,SHINE);
		step(p,89,5,INK,JADE);
		step(p,90,4,JADE,COPPER);
		step(p,91,3,JADE,COPPER);
		step(p,92,2,GREEN,BROWN);
		step(p,93,1,INK,GOLD);
		p.box(0,94,0,0,96,0,INK);
		p.put(0,97,0,CAP);
	}

	private static void spool(KingdomLot p,int s) {
		// Only the cheeks and spokes of the cable drum are solid.
		for (int z=-4;z<=4;z++) for (int y=-4;y<=4;y++) {
			int d=y*y+z*z;
			if (d>=12 && d<=21) p.put(2*s,76+y,z,JADE);
			else if (d<12 && (z==0 || y==0 || Math.abs(z)==Math.abs(y)))
				p.put(2*s,76+y,z,BEAM);
			if (d>=12 && d<=17) p.put(3*s,76+y,z,BROWN);
		}
		p.box(s,74,-2,s,78,2,COPPER);
		p.box(s,73,0,s,79,0,INK);
		p.box(s,76,-3,s,76,3,INK);
	}
}
