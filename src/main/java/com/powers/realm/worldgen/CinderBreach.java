package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** The three lightning terminals stand forward of every overhang. The centre stays open. */
public final class CinderBreach {
	public static final BlockPos CORE=CinderBank.BASE.offset(0,14,-29);
	public static final BlockPos WEST=CinderBank.BASE.offset(-14,9,-10);
	public static final BlockPos CENTRE=CinderBank.BASE.offset(0,9,-10);
	public static final BlockPos EAST=CinderBank.BASE.offset(14,9,-10);

	private CinderBreach() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-55,-47,55,15)) return;
		apron(c);
		if (c.near(-39,-38,39,-21)) CinderRim.paint(c);
		var west=new KingdomCanvas(c.index,-c.minX-15,c.minZ,
				(x,y,z,state)->c.state(-x,y,z,state.mirror(Mirror.FRONT_BACK)));
		side(c,false);
		side(west,true);
		if (c.near(-2,-12,2,-8)) terminal(c,0);
		if (c.near(-6,-47,6,-28)) crossing(new KingdomLot(c,0,0,0));
	}

	// The fractured road carries on from the yard, crossing the east shoe
	// and cutting back into the dark dust at the foot of the gate.
	private static void apron(KingdomCanvas c) {
		for (int x=Math.max(-55,c.minX);x<=Math.min(55,c.minX+15);x++)
			for (int z=Math.max(-47,c.minZ);z<=Math.min(15,c.minZ+15);z++) {
				int a=Math.abs(x);
				if (a<=17 && z>=-24 && z<=0) continue;
				int seed=RealmLandscape.hash(x,z);
				double ash=RealmLandscape.noise(x+7,z,8),chip=RealmLandscape.noise(x,z-26,3);
				double wash=1.15*ash+.68*chip;
				double tear=Math.min(Math.abs(x+.43*(z-16)-7+wash),Math.abs(19+.69*x-z+2*wash));
				if (z> -14) tear=Math.min(tear,Math.abs(29-.42*x-z+wash));
				double edge=Math.min(55-a,z+47);
				if (edge<2+wash*2 && tear>2 && z<8) continue;
				Block rock;
				if (tear<.7) rock=Blocks.OBSIDIAN;
				else if (tear<1.3) rock=seed%6==0?Blocks.BLACKSTONE:Blocks.SMOOTH_BASALT;
				else if (edge<6+wash*3 && z<9) rock=seed%5==0?Blocks.ROOTED_DIRT:Blocks.COARSE_DIRT;
				else rock=ash>.48?Blocks.COARSE_DIRT:chip>.53?Blocks.TUFF:
							ash<-.19?Blocks.COBBLED_DEEPSLATE:z<2?Blocks.BLACKSTONE:Blocks.SMOOTH_BASALT;
				c.put(x,0,z,rock);
				if (a>=17 && a<42 && z<-39 && seed%13==0)
					c.put(x,1,z,ash<0?Blocks.COBBLED_DEEPSLATE_SLAB:Blocks.BLACKSTONE_SLAB);
			}
	}

	private static void crossing(KingdomLot p) {
		p.box(-4,0,-36,4,8,-28,Blocks.POLISHED_BLACKSTONE_BRICKS);
		p.box(-4,9,-36,4,9,-28,Blocks.RED_NETHER_BRICKS);
		p.box(0,9,-36,0,9,-28,Blocks.NETHER_BRICKS);
		p.box(-4,0,-47,4,0,-46,Blocks.COBBLED_DEEPSLATE);
		for (int z=-37;z>=-45;z--) {
			int y=z+46;
			p.box(-4,0,z,4,y-1,z,Blocks.NETHER_BRICKS);
			for (int x=-3;x<=3;x++) p.stair(x,y,z,x==0?Blocks.NETHER_BRICK_STAIRS:
					Blocks.RED_NETHER_BRICK_STAIRS,Direction.SOUTH);
			for (int x:new int[]{-4,4}) {
				p.put(x,y,z,Blocks.BLACKSTONE);
				p.stair(x,y+1,z,Blocks.POLISHED_BLACKSTONE_STAIRS,Direction.SOUTH);
			}
		}
		for (int x:new int[]{-4,4}) {
			p.box(x,10,-36,x,10,-32,Blocks.POLISHED_BLACKSTONE_SLAB);
			p.put(x,10,-36,Blocks.CHISELED_NETHER_BRICKS);
			p.put(x,11,-36,Blocks.SOUL_LANTERN);
			p.box(x,1,-46,x,2,-46,Blocks.RED_NETHER_BRICKS);
			p.put(x,3,-46,Blocks.SOUL_LANTERN);
			p.box(x,0,-42,x*5/4,2,-40,Blocks.POLISHED_BASALT);
		}
	}

	private static void side(KingdomCanvas c,boolean west) {
		if (!c.near(0,-47,55,15)) return;
		var p=new KingdomLot(c,0,0,0);
		if (c.near(0,-27,31,15)) {
			platform(c);
			if (c.near(0,-1,14,15)) stair(p);
			if (c.near(0,-27,31,-13)) gallery(p);
			if (c.near(12,-12,16,-8)) terminal(c,14);
		}
		if (c.near(17,-47,55,15)) CinderWing.paint(c,west);
	}

	private static void platform(KingdomCanvas c) {
		for (int z=Math.max(-20,c.minZ);z<=Math.min(15,c.minZ+15);z++) {
			int span=z<=-12?25:z<=-3?22:z<=1?18:z<=5?12:z<=10?9:5;
			for (int x=Math.max(0,c.minX);x<=Math.min(span,c.minX+15);x++) {
				int grain=RealmLandscape.hash(x,z);
				if (z>=11) {
					c.put(x,0,z,x==4?Blocks.RED_NETHER_BRICKS:x==5?Blocks.BLACKSTONE:x==1 && z>=13?Blocks.OBSIDIAN:
							grain%5==0?Blocks.TUFF:grain%4==0?Blocks.POLISHED_DEEPSLATE:Blocks.COBBLED_DEEPSLATE);
					continue;
				}
				int h=z>=8?10-z:z>=4?3:z>=2?6-z:5;
				c.box(x,0,z,x,h,z,Blocks.NETHER_BRICKS);
				if (z>=2) continue;
				if (x==span || z==-20 || z==-2 && x>18) {
					c.box(x,0,z,x,2,z,Blocks.BLACKSTONE);
					c.put(x,3,z,x%3==0?Blocks.CHISELED_NETHER_BRICKS:Blocks.CRACKED_NETHER_BRICKS);
					c.put(x,5,z,Blocks.POLISHED_BLACKSTONE);
				} else c.put(x,5,z,deck(x,z,grain));
			}
		}
	}

	private static Block deck(int x,int z,int grain) {
		int dx=Math.min(x,Math.abs(x-14)),r=dx+Math.abs(z+10);
		if (r==4 || r==6 && x<18 && z<=-7) return Blocks.POLISHED_BLACKSTONE;
		if (r==3) return dx==3 || dx==0?Blocks.CUT_COPPER.waxed().unaffected():Blocks.RED_NETHER_BRICKS;
		if (z==-10) return x%7==0?Blocks.CHISELED_POLISHED_BLACKSTONE:Blocks.CUT_COPPER.waxed().exposed();
		if (x==4 && z>=-6 || x+z==-2 && x<=7) return Blocks.RED_NETHER_BRICKS;
		return grain%9==0?Blocks.CRACKED_DEEPSLATE_TILES:grain%5==0?Blocks.POLISHED_DEEPSLATE:Blocks.DEEPSLATE_TILES;
	}

	private static void stair(KingdomLot p) {
		// The centre kerb is a traversable spine. The broad second flight opens
		// the aiming fan towards the two outside rods as the traveller climbs.
		for (int z=10;z>=2;z--) {
			int span=z>=8?7:10;
			int h=z>=8?11-z:z>=4?3:7-z;
			for (int x=0;x<=span;x++) {
				if (z>=4 && z<8) {
					p.put(x,h,z,x==7 || z==4?Blocks.RED_NETHER_BRICKS:Blocks.POLISHED_BLACKSTONE_BRICKS);
					continue;
				}
				boolean border=x==span || x==0 && z>=8;
				p.stair(x,h,z,border?Blocks.NETHER_BRICK_STAIRS:Blocks.RED_NETHER_BRICK_STAIRS,Direction.NORTH);
			}
		}
		for (int z=10;z>=1;z--) {
			int x=z>6?8:11,h=z>7?11-z:z>3?3:z==3?4:5;
			p.box(x,0,z,x,h,z,Blocks.RED_NETHER_BRICKS);
			p.put(x,h,z,Blocks.CHISELED_NETHER_BRICKS);
			p.stair(x,h+1,z,Blocks.NETHER_BRICK_STAIRS,Direction.NORTH);
		}
		p.box(8,1,4,10,3,7,Blocks.NETHER_BRICKS);
		p.box(8,3,4,10,3,6,Blocks.RED_NETHER_BRICKS);
		p.box(8,4,7,10,4,7,Blocks.RED_NETHER_BRICK_SLAB);
		p.box(4,1,13,4,1,15,Blocks.RED_NETHER_BRICK_SLAB);
		p.stair(4,1,12,Blocks.RED_NETHER_BRICK_STAIRS,Direction.NORTH);
		p.box(5,1,11,6,1,12,Blocks.BLACKSTONE);
		lantern(p,7,0,11);
		lantern(p,13,0,3);
		p.box(10,0,11,11,0,12,Blocks.COARSE_DIRT);
		p.put(10,1,11,Blocks.BLACKSTONE_SLAB);
		p.put(11,1,12,Blocks.BLACKSTONE_SLAB);
	}

	private static void lantern(KingdomLot p,int x,int y,int z) {
		p.box(x-1,y,z-1,x+1,y+1,z+1,Blocks.POLISHED_BLACKSTONE_BRICKS);
		p.box(x-1,y+2,z-1,x+1,y+3,z+1,Blocks.RED_NETHER_BRICKS);
		p.box(x,y+1,z+1,x,y+3,z+1,Blocks.NETHER_BRICKS);
		p.put(x,y+2,z+1,Blocks.CHISELED_NETHER_BRICKS);
		p.box(x-1,y+4,z-1,x+1,y+4,z+1,Blocks.RED_NETHER_BRICK_SLAB);
		p.put(x,y+4,z,Blocks.SMOOTH_BASALT);
		p.put(x,y+5,z,Blocks.GOLD_BLOCK);
		p.put(x,y+6,z,Blocks.NETHER_BRICK_FENCE);
		p.box(x-1,y+7,z,x+1,y+7,z,Blocks.NETHER_BRICKS);
		p.put(x,y+8,z,Blocks.RED_NETHER_BRICK_WALL);
		for (int offset:new int[]{-1,1}) {
			p.put(x+offset,y+8,z,Blocks.RED_NETHER_BRICK_SLAB);
			p.c.state(x+offset,y+6,z,Blocks.SOUL_LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING,true));
		}
	}

	private static void terminal(KingdomCanvas c,int x) {
		var p=new KingdomLot(c,x,-10,0);
		p.box(-1,5,-1,1,5,1,Blocks.IRON_BLOCK);
		p.box(-1,6,-1,1,6,1,Blocks.POLISHED_BLACKSTONE_BRICKS);
		for (int i=0;i<4;i++) {
			var face=p.at(0,0,i);
			face.put(0,6,1,Blocks.CUT_COPPER.waxed().unaffected());
			face.stair(0,7,1,Blocks.POLISHED_BLACKSTONE_STAIRS,Direction.NORTH);
			face.put(1,7,1,Blocks.RED_NETHER_BRICK_SLAB);
		}
		p.put(0,7,0,Blocks.IRON_BLOCK);
		p.put(0,8,0,Blocks.GOLD_BLOCK);
		c.state(x,9,-10,Blocks.LIGHTNING_ROD.waxed().unaffected().defaultBlockState()
				.setValue(BlockStateProperties.FACING,Direction.UP));
	}

	private static void gallery(KingdomLot p) {
		for (int z=-14;z>=-17;z--) {
			int h=-8-z;
			p.box(0,5,z,6,h-1,z,Blocks.RED_NETHER_BRICKS);
			for (int x=0;x<=5;x++) p.stair(x,h,z,x==5?Blocks.NETHER_BRICK_STAIRS:Blocks.RED_NETHER_BRICK_STAIRS,Direction.NORTH);
			p.put(6,h,z,Blocks.POLISHED_BLACKSTONE);
			p.stair(6,h+1,z,Blocks.NETHER_BRICK_STAIRS,Direction.NORTH);
		}
		for (int x=0;x<=31;x++) {
			p.box(x,8,-20,x,8,-18,Blocks.POLISHED_DEEPSLATE);
			p.box(x,9,-20,x,9,-18,x%6==0?Blocks.POLISHED_BLACKSTONE:Blocks.DEEPSLATE_TILES);
			if (x<=6) continue;
			p.box(x,9,-17,x,9,-17,Blocks.NETHER_BRICKS);
			if (x<=18) p.across(x,10,-17,Blocks.NETHER_BRICK_FENCE);
			if (x<=18 && x%6==0) {
				p.put(x,10,-17,Blocks.RED_NETHER_BRICKS);
				p.put(x,11,-17,Blocks.SOUL_LANTERN);
			}
			if (x%6==1 || x==31) {
				p.box(x-1,x>=25?0:5,-20,x,7,-18,Blocks.POLISHED_BASALT);
				p.put(x,7,-18,Blocks.CHISELED_DEEPSLATE);
			}
		}
		p.box(0,0,-27,6,8,-21,Blocks.BLACKSTONE);
		p.box(0,9,-27,6,9,-21,Blocks.POLISHED_BLACKSTONE);
		p.box(0,9,-26,4,9,-21,Blocks.RED_NETHER_BRICKS);
		p.box(0,9,-26,0,9,-21,Blocks.NETHER_BRICKS);
	}
}
