package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** The old road bends round the mooring. A pair of high lanterns marks
 * the threshold from the low shore, even through the fallen branches. */
final class PineWalk {
	private static final int[] SIDES={-1,1};
	private static final int[] STEPS={29,30,31,32,37,38,39,44,83,84};
	private static final int[] TRESTLES={27,35,42,50,59,70,78,86};
	private static final Block POST=Blocks.STRIPPED_SPRUCE_LOG;
	private static final Block BEAM=Blocks.STRIPPED_DARK_OAK_WOOD;
	private static final Block STUD=Blocks.CHISELED_COPPER.waxed().exposed();
	private static final Block PALE=Blocks.SMOOTH_QUARTZ;

	private PineWalk() {}

	static int deck(int z) {
		int h=77;
		for (int step:STEPS) if (z<=step) h++;
		return h;
	}

	static int axis(int z) {
		return Math.clamp(Math.min(z-49,83-z)/2,0,6);
	}

	static void paint(KingdomCanvas c) {
		for (int z=Math.max(20,c.minZ);z<=Math.min(91,c.minZ+15);z++) {
			int x=axis(z),y=deck(z);
			boolean step=y>deck(z+1);
			for (int i=-2;i<=2;i++) {
				int a=Math.abs(i);
				if (z<=27) {
					c.put(x+i,y-1,z,Blocks.POLISHED_ANDESITE);
					c.put(x+i,y,z,a==2 ? PALE : z==23 ? Blocks.SMOOTH_STONE : Blocks.STONE_BRICKS);
				} else if (step) {
					Block stair=z>=37 ? (a==2?Blocks.DARK_OAK_STAIRS:Blocks.SPRUCE_STAIRS)
							: (a==2?Blocks.SMOOTH_QUARTZ_STAIRS:Blocks.STONE_BRICK_STAIRS);
					c.put(x+i,y-1,z,z>=37 ? BEAM : Blocks.POLISHED_ANDESITE);
					c.stair(x+i,y,z,stair,NORTH);
				} else {
					Block plank=z<=35 ? (a==2 ? PALE : Blocks.STONE_BRICKS)
							: a==2 ? Blocks.DARK_OAK_PLANKS : z==55 || z==74 ? BEAM : Blocks.SPRUCE_PLANKS;
					c.put(x+i,y,z,plank);
				}
			}
			for (int s:SIDES) {
				int edge=x+s*3;
				c.put(edge,y,z,z<=26 ? PALE : BEAM);
				if (z>27) rail(c,edge,y,z,s);
				if (z<36) c.box(edge,y-2,z,edge,y-1,z,Blocks.POLISHED_ANDESITE);
				else if (z<=83) c.put(edge,y-1,z,BEAM);
			}
		}
		for (int z:TRESTLES) if (c.near(-6,z-4,11,z+4)) trestle(c,z);
		if (c.near(-8,20,8,28)) gate(new KingdomLot(c,0,23,0));
		if (c.near(9,62,12,70)) mooring(c);
		if (c.near(-6,89,6,102)) landing(new KingdomLot(c,0,97,0));
	}

	// One extra outer post carries both rails where the walk changes bearing.
	private static void rail(KingdomCanvas c,int x,int y,int z,int s) {
		if (s>0 && z>=64 && z<=68) return;
		boolean n=s*(axis(z-1)-axis(z))>0,t=s*(axis(z+1)-axis(z))>0;
		boolean outside=n || t;
		fence(c,x,y+1,z,!n,!t,outside && s<0,outside && s>0);
		if (!outside) return;
		c.put(x+s,y,z,BEAM);
		fence(c,x+s,y+1,z,n,t,s>0,s<0);
	}

	private static void fence(KingdomCanvas c,int x,int y,int z,boolean n,boolean s,boolean w,boolean e) {
		c.state(x,y,z,Blocks.SPRUCE_FENCE.defaultBlockState()
				.setValue(BlockStateProperties.NORTH,n).setValue(BlockStateProperties.SOUTH,s)
				.setValue(BlockStateProperties.WEST,w).setValue(BlockStateProperties.EAST,e));
	}

	private static void trestle(KingdomCanvas c,int z) {
		int x=axis(z),y=deck(z);
		var p=new KingdomLot(c,x,z,0);
		p.box(-3,y-1,0,3,y-1,0,BEAM);
		for (int s:SIDES) {
			int u=3*s,ground=PineRing.ground(x+u,z);
			if (ground<y-2) p.box(u,ground,0,u,y-2,0,POST);
			p.put(u,y-1,0,STUD);
			p.put(u,y,0,BEAM);
			p.put(u,y+1,0,POST);
			if (z==35 || z==50 && s<0 || z==70 && s>0 || z==86) {
				p.put(u,y+2,0,Blocks.LANTERN);
			} else p.put(u,y+2,0,Blocks.SPRUCE_SLAB);
			if (y>=81) {
				p.box(4*s,PineRing.ground(x+4*s,z),0,4*s,77,0,Blocks.MOSSY_COBBLESTONE);
				p.stair(4*s,78,0,Blocks.COBBLESTONE_STAIRS,s>0 ? WEST : EAST);
				p.line(u,y-4,0,0,y-1,0,BEAM);
				for (int d:SIDES) {
					p.line(u,y-5,0,u,y-2,3*d,BEAM);
					p.corbel(4*s,y-2,d,Blocks.SPRUCE_STAIRS,s>0 ? WEST : EAST);
				}
				p.line(4*s,y-1,-1,4*s,y-1,1,BEAM);
				p.put(4*s,y-2,0,STUD);
			}
		}
	}

	private static void gate(KingdomLot p) {
		// The inner cheeks meet the glass before it turns into the crown.
		p.box(-3,86,-3,3,86,3,Blocks.POLISHED_ANDESITE);
		for (int s:SIDES) {
			int x=4*s;
			p.box(x,76,-2,6*s,85,2,Blocks.TUFF_BRICKS);
			p.box(3*s,84,1,7*s,86,2,Blocks.POLISHED_ANDESITE);
			p.box(x,86,-2,6*s,87,2,Blocks.QUARTZ_BRICKS);
			p.box(x,88,-2,5*s,92,1,PALE);
			p.box(3*s,88,-2,3*s,92,1,Blocks.QUARTZ_PILLAR);
			p.box(x,88,2,x,93,2,Blocks.QUARTZ_PILLAR);
			p.put(x,88,2,Blocks.CHISELED_QUARTZ_BLOCK);
			p.put(x,92,2,STUD);
			p.box(5*s,88,2,5*s,90,2,Blocks.SMOOTH_STONE);
			p.stair(5*s,91,2,Blocks.QUARTZ_STAIRS,NORTH);
			p.box(6*s,88,0,6*s,89,1,PALE);
			p.stair(6*s,90,1,Blocks.SMOOTH_QUARTZ_STAIRS,s<0 ? EAST : WEST);
			p.box(3*s,92,-2,5*s,93,2,Blocks.QUARTZ_BLOCK);
			p.box(2*s,93,-2,4*s,94,2,PALE);
			p.corbel(2*s,92,0,Blocks.QUARTZ_STAIRS,s<0 ? WEST : EAST);
			p.corbel(s,93,0,Blocks.QUARTZ_STAIRS,s<0 ? WEST : EAST);
			p.box(s,94,-3,3*s,95,1,Blocks.QUARTZ_BLOCK);
			p.box(2*s,95,1,2*s,95,3,BEAM);
			p.put(2*s,95,3,STUD);
			p.put(2*s,94,3,Blocks.IRON_CHAIN);
			p.hanging(2*s,93,3);
			p.stair(3*s,96,1,Blocks.QUARTZ_STAIRS,s<0 ? EAST : WEST);
			p.stair(4*s,95,1,Blocks.QUARTZ_STAIRS,s<0 ? EAST : WEST);
			p.stair(5*s,94,1,Blocks.QUARTZ_STAIRS,s<0 ? EAST : WEST);
			p.box(3*s,88,2,3*s,89,4,PALE);
			p.stair(3*s,90,2,Blocks.QUARTZ_STAIRS,NORTH);
			p.put(3*s,89,4,Blocks.CHISELED_QUARTZ_BLOCK);
			p.put(3*s,88,5,POST);
		}
		p.box(-1,94,-3,1,96,2,PALE);
		p.box(-2,96,-2,2,96,1,Blocks.SMOOTH_QUARTZ_SLAB);
		p.put(0,94,2,Blocks.CHISELED_QUARTZ_BLOCK);
		p.put(0,95,2,Blocks.OCHRE_FROGLIGHT);
		p.put(0,95,3,Blocks.COPPER_GRATE.waxed().exposed());
		p.put(0,96,2,STUD);
	}

	private static void mooring(KingdomCanvas c) {
		// Leave the lake ladder open. The sheltered bench faces the last flight.
		c.box(9,79,63,11,79,69,Blocks.SPRUCE_PLANKS);
		c.box(11,78,63,11,78,69,BEAM);
		for (int z:new int[]{63,69}) {
			c.box(11,PineRing.ground(11,z),z,11,80,z,POST);
			c.put(11,81,z,z==63 ? Blocks.LANTERN : Blocks.SPRUCE_SLAB);
			fence(c,9,80,z,z==63,z==69,false,true);
			fence(c,10,80,z,false,false,true,true);
		}
		c.box(11,PineRing.ground(11,65),65,11,79,65,POST);
		for (int y=76;y<=79;y++) c.state(12,y,65,Blocks.LADDER.defaultBlockState()
				.setValue(BlockStateProperties.HORIZONTAL_FACING,EAST));
		c.stair(10,80,68,Blocks.DARK_OAK_STAIRS,SOUTH);
		c.stair(11,80,68,Blocks.DARK_OAK_STAIRS,SOUTH);
		c.put(11,80,67,Blocks.SPRUCE_TRAPDOOR);
		c.put(11,80,64,STUD);
	}

	private static void landing(KingdomLot p) {
		for (int z=-7;z<=4;z++) {
			int w=Math.abs(z)>=4 ? 2 : Math.abs(z)==3 ? 3 : 4;
			for (int x=-w;x<=w;x++) {
				int d=Math.max(Math.abs(x),Math.abs(z));
				p.put(x,77,z,d<=1 ? Blocks.SMOOTH_STONE : d==2 ? Blocks.POLISHED_ANDESITE
						: (x+z)%5==1 ? Blocks.MOSSY_STONE_BRICKS : Blocks.STONE_BRICKS);
			}
		}
		p.put(0,77,0,Blocks.LODESTONE);
		for (int s:SIDES) {
			p.box(s*3,77,-6,s*3,78,-6,BEAM);
			p.put(3*s,79,-6,Blocks.SPRUCE_SLAB);
			p.box(4*s,78,-2,4*s,78,2,Blocks.MOSSY_COBBLESTONE);
			p.put(4*s,79,0,Blocks.POLISHED_ANDESITE_SLAB);
			p.box(3*s,78,3,3*s,79,3,POST);
			p.put(3*s,80,3,Blocks.LANTERN);
			p.stair(3*s,78,2,Blocks.STONE_BRICK_STAIRS,SOUTH);
			p.stair(2*s,78,3,Blocks.STONE_BRICK_STAIRS,s<0 ? WEST : EAST);
		}
	}
}
