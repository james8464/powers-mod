package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;
import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;
import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.BASALT;
import static net.minecraft.world.level.block.Blocks.BLACKSTONE;
import static net.minecraft.world.level.block.Blocks.BLACKSTONE_SLAB;
import static net.minecraft.world.level.block.Blocks.CHISELED_COPPER;
import static net.minecraft.world.level.block.Blocks.CHISELED_NETHER_BRICKS;
import static net.minecraft.world.level.block.Blocks.CHISELED_POLISHED_BLACKSTONE;
import static net.minecraft.world.level.block.Blocks.CHISELED_QUARTZ_BLOCK;
import static net.minecraft.world.level.block.Blocks.COBBLED_DEEPSLATE;
import static net.minecraft.world.level.block.Blocks.COBBLED_DEEPSLATE_SLAB;
import static net.minecraft.world.level.block.Blocks.CRACKED_DEEPSLATE_BRICKS;
import static net.minecraft.world.level.block.Blocks.CRACKED_NETHER_BRICKS;
import static net.minecraft.world.level.block.Blocks.CRYING_OBSIDIAN;
import static net.minecraft.world.level.block.Blocks.CUT_COPPER;
import static net.minecraft.world.level.block.Blocks.CUT_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_BRICKS;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_TILES;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_TILE_SLAB;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_TILE_STAIRS;
import static net.minecraft.world.level.block.Blocks.GILDED_BLACKSTONE;
import static net.minecraft.world.level.block.Blocks.IRON_BARS;
import static net.minecraft.world.level.block.Blocks.IRON_CHAIN;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.LODESTONE;
import static net.minecraft.world.level.block.Blocks.MAGMA_BLOCK;
import static net.minecraft.world.level.block.Blocks.NETHER_BRICKS;
import static net.minecraft.world.level.block.Blocks.NETHER_BRICK_SLAB;
import static net.minecraft.world.level.block.Blocks.NETHER_BRICK_STAIRS;
import static net.minecraft.world.level.block.Blocks.OBSIDIAN;
import static net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.PEARLESCENT_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.POLISHED_BASALT;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE_BUTTON;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE_SLAB;
import static net.minecraft.world.level.block.Blocks.QUARTZ_BRICKS;
import static net.minecraft.world.level.block.Blocks.QUARTZ_PILLAR;
import static net.minecraft.world.level.block.Blocks.QUARTZ_SLAB;
import static net.minecraft.world.level.block.Blocks.QUARTZ_STAIRS;
import static net.minecraft.world.level.block.Blocks.RED_NETHER_BRICKS;
import static net.minecraft.world.level.block.Blocks.RED_NETHER_BRICK_SLAB;
import static net.minecraft.world.level.block.Blocks.RED_NETHER_BRICK_STAIRS;
import static net.minecraft.world.level.block.Blocks.SHROOMLIGHT;
import static net.minecraft.world.level.block.Blocks.SMOOTH_BASALT;
import static net.minecraft.world.level.block.Blocks.SMOOTH_QUARTZ;
import static net.minecraft.world.level.block.Blocks.SMOOTH_QUARTZ_SLAB;
import static net.minecraft.world.level.block.Blocks.SMOOTH_QUARTZ_STAIRS;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.TUFF;

/** Follow the cut in the old mine around one dogleg. The intact bridge is
 * considerably newer than the remains of the toll house on the near shore. */
final class FurnaceCauseway {
	private static final int[] SIDES={-1,1};
	private static final int[] PIERS={44,30,17,4,-10,-20};
	private static final int[] STEPS={40,38,36,34,27,25,23,21,14,12,10,8,2,0,-2,-4,-18};
	private static final Block BRASS=CUT_COPPER.waxed().exposed();
	private static final Block SOCKET=CHISELED_COPPER.waxed().exposed();

	private FurnaceCauseway() {}

	static void paint(KingdomCanvas c) {
		var p=new KingdomLot(c,0,0,0);
		if (c.near(-11,45,17,108)) {
			tunnel(c);
			if (c.near(-9,89,9,107)) landing(p);
			for (int z:new int[]{90,80,69,56}) if (c.near(-8,z-2,12,z+2)) timber(p.at(path(z),z,0),z);
			if (c.near(5,63,16,78)) blockedDrift(p.at(6,69,0));
		}
		if (c.near(-12,40,12,54)) ruin(p);
		if (c.near(-8,-21,8,45)) bridge(c,p);
	}

	static int path(int z) {
		if (z>=84 || z<55) return 0;
		int s=Math.min(14,Math.min(84-z,z-54));
		return (int)Math.round(6*FurnaceReach.ease(s/14.));
	}

	static int deck(int z) {
		int y=65;
		for (int step:STEPS) if (z<=step) y++;
		return y;
	}

	private static void tunnel(KingdomCanvas c) {
		for (int z=Math.max(45,c.minZ);z<=Math.min(106,c.minZ+15);z++) {
			int axis=path(z);
			for (int x=c.minX;x<c.minX+16;x++) {
				int a=Math.abs(x-axis);
				double fold=noise(x-17,z,5),stone=noise(x+9,z,3);
				double half=4+fold+stone*.55;
				double end=Math.sqrt(x*x+(z-98)*(z-98));
				if (z>=89) half=Math.max(half,8.1-end+a+stone*.5);
				if (z>=102) half=8.1-end+a+stone*.5;
				if (z<=55) half+=.68*(55-z);
				if (a>half && (z>53 || a>10)) continue;
				int roof=69+(int)Math.round(Math.max(0,half-a)*.76+fold);
				if (a<=2) roof=Math.max(roof,71);
				if (z<=53) roof=Math.max(roof,79);
				if (z<=49) roof=91;
				c.box(x,66,z,x,roof,z,AIR);
				int shift=hash(x+42,z);
				Block floor=stone<-.38 ? DEEPSLATE : fold>.12 ? BASALT : SMOOTH_BASALT;
				boolean cut=a<=1 || z<=52 && a<=4;
				if (cut) floor=shift%8==1 ? CRACKED_DEEPSLATE_BRICKS : DEEPSLATE_TILES;
				if (z>=55 && a==2) floor=POLISHED_BLACKSTONE;
				c.box(x,57,z,x,64,z,BLACKSTONE);
				c.put(x,65,z,floor);
				if (a>2 && half-a<1.1 && z>55 && z<88) {
					if (stone<-.16) c.put(x,66,z,BLACKSTONE_SLAB);
					if (stone>.5) c.put(x,66,z,TUFF);
				}
				if (z>55 && z<89 && shift%5==0 && a>=2) c.put(x,roof,z,DEEPSLATE);
			}
		}
	}

	// A pale refuge under the mine. The square of light at its centre is
	// visible down the last straight stretch of tunnel on the return journey.
	private static void landing(KingdomLot p) {
		var room=p.at(0,98,0);
		for (int x=-7;x<=7;x++) for (int z=-7;z<=7;z++) {
			int u=Math.abs(x),v=Math.abs(z);
			if (u+v>11) continue;
			int edge=Math.max(u,v),corner=Math.min(u,v);
			int crown=76-Math.max(0,edge-4)-Math.max(0,u+v-9);
			room.box(x,66,z,x,crown,z,AIR);
			room.put(x,crown+1,z,u+v>9 ? DEEPSLATE : BLACKSTONE);
			Block tile=edge>4 ? DEEPSLATE_TILES : edge==4 ? POLISHED_BLACKSTONE
					: edge==3 ? QUARTZ_BRICKS : u+v==2 && edge==2 ? PEARLESCENT_FROGLIGHT : SMOOTH_QUARTZ;
			if (edge==3 && (corner==0 || corner==3)) tile=CHISELED_QUARTZ_BLOCK;
			if (edge==4 && corner==0) tile=BRASS;
			room.put(x,65,z,tile);
		}
		room.put(0,65,0,LODESTONE);
		for (int s:SIDES) {
			for (int d:SIDES) {
				int x=3*s,z=3*d;
				room.box(x,66,z,x,71,z,QUARTZ_PILLAR);
				room.put(x,66,z,CHISELED_QUARTZ_BLOCK);
				room.put(x,70,z,CUT_SANDSTONE);
				room.put(x,71,z,CHISELED_QUARTZ_BLOCK);
				room.put(x,72,z,SMOOTH_QUARTZ_SLAB);
				room.stair(4*s,66,z,QUARTZ_STAIRS,s<0 ? EAST : WEST);
				room.stair(x,66,d*4,QUARTZ_STAIRS,d<0 ? SOUTH : NORTH);
				room.box(s*6,66,d*3,s*6,68,d*3,POLISHED_BASALT);
				room.put(s*6,69,d*3,BLACKSTONE_SLAB);
			}
			room.box(6*s,66,-2,6*s,66,2,BLACKSTONE);
			room.box(6*s,67,-1,6*s,67,1,DEEPSLATE_TILE_SLAB);
		}
		for (int i=0;i<4;i++) {
			var side=room.at(0,0,i);
			side.box(-2,71,3,2,71,3,SMOOTH_QUARTZ);
			side.box(-2,72,3,2,72,3,QUARTZ_SLAB);
			side.put(0,71,3,CHISELED_QUARTZ_BLOCK);
			for (int s:SIDES) {
				side.corbel(2*s,69,3,QUARTZ_STAIRS,s<0 ? WEST : EAST);
				side.put(2*s,70,3,SMOOTH_QUARTZ);
				side.corbel(s,70,3,SMOOTH_QUARTZ_STAIRS,s<0 ? WEST : EAST);
			}
		}
		room.box(-2,71,-2,2,71,2,QUARTZ_BRICKS);
		room.box(-1,71,-1,1,71,1,SMOOTH_QUARTZ);
		room.put(0,71,0,PEARLESCENT_FROGLIGHT);
		room.put(0,72,0,CHISELED_QUARTZ_BLOCK);
		// The eastern jamb has snapped off. Its fallen lintel lies in the
		// scree behind the right-hand columns. The frame cannot ignite.
		room.box(-3,66,6,2,66,6,OBSIDIAN);
		room.box(-3,67,6,-3,70,6,OBSIDIAN);
		room.put(-3,69,6,CRYING_OBSIDIAN);
		room.put(-2,70,6,OBSIDIAN);
		room.put(-1,70,6,GILDED_BLACKSTONE);
		room.put(-3,71,6,BLACKSTONE_SLAB);
		room.put(2,67,6,OBSIDIAN);
		room.box(3,66,5,5,66,5,OBSIDIAN);
		room.put(4,67,5,CRYING_OBSIDIAN);
		room.put(5,66,4,COBBLED_DEEPSLATE);
		room.put(5,67,5,BLACKSTONE_SLAB);
		room.box(-4,66,5,-3,66,5,COBBLED_DEEPSLATE);
		room.put(-3,67,5,COBBLED_DEEPSLATE_SLAB);
	}

	private static void timber(KingdomLot p,int z) {
		for (int s:SIDES) {
			p.box(3*s,65,0,3*s,71,0,POLISHED_BASALT);
			p.put(3*s,66,0,CHISELED_POLISHED_BLACKSTONE);
			p.put(3*s,70,0,BRASS);
			p.corbel(2*s,69,0,NETHER_BRICK_STAIRS,s>0?EAST:WEST);
			p.box(2*s,70,0,3*s,71,0,NETHER_BRICKS);
			p.box(3*s,66,-1,3*s,66,1,DEEPSLATE_TILES);
			p.stair(3*s,67,1,DEEPSLATE_TILE_STAIRS,NORTH);
			p.stair(3*s,67,-1,DEEPSLATE_TILE_STAIRS,SOUTH);
			p.put(2*s,65,0,SOCKET);
			if ((z>=80)==(s==1)) {
				p.put(2*s,69,0,BRASS);
				p.hanging(2*s,68,0);
			}
		}
		p.box(-2,70,0,2,71,0,RED_NETHER_BRICKS);
		p.put(0,70,0,CHISELED_NETHER_BRICKS);
	}

	private static void blockedDrift(KingdomLot p) {
		p.box(4,65,-3,10,70,3,BLACKSTONE);
		p.box(4,66,-2,8,69,2,AIR);
		p.box(5,66,-2,6,66,2,DEEPSLATE);
		p.box(7,66,-2,8,67,0,TUFF);
		p.box(6,66,1,8,68,2,BASALT);
		p.put(7,68,0,MAGMA_BLOCK);
		p.put(8,68,-1,SHROOMLIGHT);
		p.box(4,66,-2,4,69,-2,POLISHED_BASALT);
		p.box(4,66,2,4,69,2,POLISHED_BASALT);
		p.box(4,69,-1,4,69,1,BRASS);
		for (int z=-1;z<=1;z++) for (int y=66;y<=68;y++) p.at(4,z,1).across(0,y,0,IRON_BARS);
	}

	private static void ruin(KingdomLot p) {
		for (int s:SIDES) {
			int foot=5*s;
			p.box(4*s,57,46,7*s,65,51,BASALT);
			p.box(4*s,65,46,6*s,66,50,POLISHED_BLACKSTONE_BRICKS);
			p.box(4*s,67,47,6*s,s<0?72:69,49,NETHER_BRICKS);
			p.box(foot,67,46,foot,s<0?71:68,50,POLISHED_BASALT);
			p.box(4*s,67,48,4*s,s<0?72:69,48,RED_NETHER_BRICKS);
			p.stair(foot,67,51,NETHER_BRICK_STAIRS,NORTH);
			p.put(foot,66,51,CHISELED_POLISHED_BLACKSTONE);
			p.put(foot,68,50,SOCKET);
			p.put(4*s,67,50,CHISELED_POLISHED_BLACKSTONE);
			p.put(4*s,68,50,LANTERN);
			p.box(7*s,66,48,9*s,66,48,COBBLED_DEEPSLATE);
			p.put(7*s,67,48,DEEPSLATE_BRICKS);
			p.put(8*s,67,48,COBBLED_DEEPSLATE_SLAB);
		}
		p.box(-6,72,47,-3,73,49,RED_NETHER_BRICKS);
		p.box(-4,74,47,-2,74,49,NETHER_BRICKS);
		p.box(-3,73,48,-2,75,48,POLISHED_BASALT);
		p.put(-1,75,48,CRACKED_NETHER_BRICKS);
		p.corbel(-3,71,48,NETHER_BRICK_STAIRS,WEST);
		p.corbel(-2,72,48,RED_NETHER_BRICK_STAIRS,WEST);
		p.box(-2,69,49,-2,73,49,IRON_CHAIN);
		p.hanging(-2,68,49);
		p.box(4,70,47,5,70,48,CRACKED_NETHER_BRICKS);
		p.put(5,71,48,BLACKSTONE_SLAB);
		p.put(4,71,48,CHISELED_NETHER_BRICKS);
		p.put(3,66,49,RED_NETHER_BRICKS);
		p.stair(3,67,49,NETHER_BRICK_STAIRS,EAST);
		p.put(3,66,50,NETHER_BRICK_SLAB);
		p.put(-4,66,48,SOCKET);
		p.c.state(-3,66,48,POLISHED_BLACKSTONE_BUTTON.defaultBlockState()
				.setValue(BlockStateProperties.ATTACH_FACE,AttachFace.WALL).setValue(BlockStateProperties.HORIZONTAL_FACING,EAST));
	}

	private static void bridge(KingdomCanvas c,KingdomLot p) {
		for (int z=Math.max(-20,c.minZ);z<=Math.min(44,c.minZ+15);z++) {
			int y=deck(z);
			boolean step=y>deck(z+1);
			int distance=100;
			for (int v:PIERS) distance=Math.min(distance,Math.abs(z-v));
			int arch=distance<=2 ? 57 : Math.max(57,y-3-(7-distance)*(7-distance)/2);
			int width=distance<2 ? 5 : 4;
			c.box(-width,arch,z,width,y-1,z,NETHER_BRICKS);
			c.box(-width,arch,z,width,arch,z,BLACKSTONE);
			c.box(-width,y-2,z,width,y-2,z,RED_NETHER_BRICKS);
			c.box(-width,y+1,z,width,y+6,z,AIR);
			for (int x=-width;x<=width;x++) {
				int a=Math.abs(x);
				boolean red=a==2 || a==1 && distance==0;
				Block floor=red ? RED_NETHER_BRICKS : a>=3 ? POLISHED_BLACKSTONE
						: hash(x,z)%13==0 ? CRACKED_NETHER_BRICKS : NETHER_BRICKS;
				if (a<=2 && step) c.stair(x,y,z,red ? RED_NETHER_BRICK_STAIRS : NETHER_BRICK_STAIRS,NORTH);
				else c.put(x,y,z,floor);
			}
			if (distance==0) c.put(0,y,z,CHISELED_NETHER_BRICKS);
			for (int s:SIDES) {
				int x=width*s;
				c.put(x,y-1,z,CHISELED_POLISHED_BLACKSTONE);
				c.put(x,y,z,POLISHED_BLACKSTONE_BRICKS);
				c.put(x,y+1,z,distance==3 ? RED_NETHER_BRICK_SLAB : NETHER_BRICK_SLAB);
				if (distance==2) c.put(x,y+1,z,NETHER_BRICKS);
				if (distance==4) c.put(3*s,y,z,BRASS);
				if (distance>=3) {
					c.put(x,arch,z,SMOOTH_BASALT);
					c.put(x,arch+1,z,POLISHED_BLACKSTONE_BRICKS);
				}
			}
		}
		for (int z:PIERS) if (p.near(-8,z-3,8,z+3)) pier(p.at(0,z,0),z);
	}

	private static void pier(KingdomLot p,int z) {
		int y=deck(z);
		for (int s:SIDES) {
			int x=5*s;
			p.box(x,57,-1,x,y-1,1,POLISHED_BASALT);
			p.box(6*s,57,0,6*s,y-3,0,BASALT);
			p.box(6*s,58,0,6*s,60,0,BLACKSTONE);
			p.put(6*s,y-2,0,CHISELED_POLISHED_BLACKSTONE);
			p.corbel(6*s,y-1,0,NETHER_BRICK_STAIRS,s>0?WEST:EAST);
			p.box(x,y,-1,x,y+1,1,RED_NETHER_BRICKS);
			p.put(x,y+1,0,SOCKET);
			p.put(x,y,0,GILDED_BLACKSTONE);
			p.put(4*s,y,0,CHISELED_POLISHED_BLACKSTONE);
			p.put(3*s,y,0,BRASS);
			p.put(2*s,y,0,CHISELED_NETHER_BRICKS);
			p.put(4*s,y-1,0,OCHRE_FROGLIGHT);
			if (z==4 || z==30) {
				p.box(x,y+2,0,x,y+4,0,POLISHED_BASALT);
				p.put(x,y+3,0,SHROOMLIGHT);
				p.put(x,y+4,0,BRASS);
				p.put(x,y+5,0,CHISELED_POLISHED_BLACKSTONE);
				p.put(x,y+6,0,POLISHED_BLACKSTONE_SLAB);
				p.put(x,y+3,1,STAINED_GLASS.orange());
				p.put(x,y+3,-1,STAINED_GLASS.orange());
				p.put(4*s,y+3,0,IRON_BARS);
				p.put(6*s,y+3,0,IRON_BARS);
			} else {
				p.put(x,y+2,0,LANTERN);
				p.put(4*s,y+1,0,BLACKSTONE_SLAB);
			}
		}
	}
}
