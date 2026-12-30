package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.noise;

/** A stair behind the south quay leads to the dry chambers under the tarn.
 * Coordinates share the Pine Ring's horizontal origin. Heights are absolute. */
public final class PineCatacombs {
	private static final BlockPos ORIGIN=new BlockPos(PineRing.CENTRE.getX(),0,PineRing.CENTRE.getZ());
	public static final BlockPos BENCH=ORIGIN.offset(11,80,64);
	public static final BlockPos ENTRY=ORIGIN.offset(0,77,105);
	public static final BlockPos ARRIVAL=ORIGIN.offset(27,49,104);
	public static final BlockPos TORCH=ORIGIN.offset(28,52,55);
	public static final BlockPos SEAL=ORIGIN.offset(27,50,42);
	public static final BlockPos SWITCH=ORIGIN.offset(23,50,48);

	static final Block STAMP=Blocks.CHISELED_COPPER.waxed().exposed();
	static final Block GREEN=Blocks.CUT_COPPER.waxed().weathered();
	static final Block CUT=Blocks.CHISELED_STONE_BRICKS;
	static final Block PALE=Blocks.CUT_SANDSTONE;
	static final Block DARK=Blocks.POLISHED_TUFF;
	static final Block BRICK=Blocks.STONE_BRICKS;
	static final Block BED=Blocks.MOSSY_COBBLESTONE;
	static final Block CHIP=Blocks.CRACKED_STONE_BRICKS;
	static final int[] SIDES={-1,1};

	private PineCatacombs() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-8,30,49,124)) return;
		if (c.near(2,50,48,108)) FerryMaze.paint(c);
		if (c.near(16,30,38,53)) FerryVault.paint(new KingdomLot(c,27,42,0));
		if (!c.near(-8,101,21,124)) return;
		if (c.near(-3,117,3,123)) landing(new KingdomLot(c,0,120,0),67,false);
		if (c.near(15,117,21,123)) landing(new KingdomLot(c,18,120,3),57,true);
		flight(new KingdomLot(c,0,104,0),77,10,13);
		flight(new KingdomLot(c,0,120,3),67,10,15);
		flight(new KingdomLot(c,18,120,2),57,8,14);
		if (c.near(-8,102,8,107)) gate(c);
	}

	static Block battered(int x,int y,int z) {
		double wet=noise(x+2*y,z+y,6)+.48*noise(z-y,x,3);
		return wet<-.67 ? BED : wet<-.34 ? Blocks.MOSSY_STONE_BRICKS :
				wet>.71 ? Blocks.COBBLESTONE : wet>.42 ? CHIP : BRICK;
	}

	// In the turns the jamb runs right through the outside leaf of the vault.
	// Keep the two flames off the walking surface even on a stair.
	static void arch(KingdomLot p,int y,boolean stair,boolean last) {
		int top=y+(stair?6:5),light=top-2;
		for (int s:SIDES) {
			p.box(2*s,y+1,0,2*s,top,0,DARK);
			p.put(2*s,y+1,0,BED);
			p.put(2*s,light,0,last && s<0?CHIP:CUT);
			p.put(2*s,top-1,0,PALE);
			p.corbel(s,top-1,0,Blocks.STONE_BRICK_STAIRS,s<0?Direction.WEST:Direction.EAST);
			if (!last || s>0) p.at(s,0,s>0?1:3).workstation(0,light,0,Blocks.REDSTONE_WALL_TORCH);
		}
		p.box(-1,top,0,1,top,0,BRICK);
		p.put(0,top,0,last?GREEN:CUT);
	}

	private static void flight(KingdomLot p,int high,int fall,int end) {
		if (!p.near(-2,3,2,end)) return;
		for (int z=3;z<=end;z++) {
			int y=high-Math.clamp(z-3,0,fall);
			boolean step=z>3 && z<=3+fall;
			for (int x=-2;x<=2;x++) {
				if (Math.abs(x)==2) {
					for (int h=1;h<=7;h++) p.put(x,y+h,z,battered(x+high,h,z));
					continue;
				}
				p.put(x,y,z,x==0?Blocks.SMOOTH_STONE:BRICK);
				int roof=y+(x==0?6:5)+(step?1:0);
				p.box(x,y+1,z,x,roof-1,z,Blocks.AIR);
				p.put(x,roof,z,x==0?BRICK:battered(z,y,x));
				if (step) p.stair(x,y+1,z,x==0?Blocks.STONE_BRICK_STAIRS:
						(x+z+high)%4==0?Blocks.MOSSY_COBBLESTONE_STAIRS:Blocks.COBBLESTONE_STAIRS,Direction.NORTH);
			}
			if (z==5 || z==fall+2) arch(p.at(0,z,0),y,true,false);
			if (z==7) p.put(high==67?1:-1,y+5,z,Blocks.COBWEB);
		}
	}

	private static void gate(KingdomCanvas c) {
		var p=new KingdomLot(c,0,105,2);
		c.box(-2,77,102,2,77,106,Blocks.POLISHED_ANDESITE);
		c.box(-1,78,102,1,84,106,Blocks.AIR);
		for (int s:SIDES) {
			for (int x=2;x<=7;x++) {
				int top=86-x+(x==6 && s<0?2:0);
				for (int y=77;y<=top;y++) c.box(s*x,y,104,s*x,y,106,battered(s*x,y,105));
				c.put(s*x,top+1,104,x==2?DARK:Blocks.MOSS_BLOCK);
			}
			c.box(3*s,77,103,5*s,78,104,DARK);
			c.box(3*s,79,103,3*s,82,104,BRICK);
			c.put(3*s,79,103,CUT);
			c.put(3*s,82,103,PALE);
			c.stair(4*s,79,103,Blocks.COBBLESTONE_STAIRS,s<0?Direction.EAST:Direction.WEST);
			c.box(2*s,78,104,2*s,81,104,BRICK);
			c.put(2*s,80,104,CUT);
			p.workstation(2*s,80,2,Blocks.REDSTONE_WALL_TORCH);
			c.box(2*s,82,103,2*s,83,104,DARK);
			c.stair(3*s,83,103,Blocks.MOSSY_STONE_BRICK_STAIRS,s<0?Direction.EAST:Direction.WEST);
			p.corbel(s,82,2,Blocks.STONE_BRICK_STAIRS,s<0?Direction.WEST:Direction.EAST);
			c.put(s,83,103,CUT);
			c.stair(2*s,84,103,Blocks.STONE_BRICK_STAIRS,s<0?Direction.EAST:Direction.WEST);
			c.put(5*s,79,103,s<0?Blocks.MOSSY_COBBLESTONE_SLAB:Blocks.MOSS_BLOCK);
			c.box(6*s,77,103,6*s,79,104,BED);
		}
		c.box(-1,84,103,1,85,106,DARK);
		c.box(-1,83,104,1,83,106,BRICK);
		c.box(-1,86,104,1,86,105,Blocks.MOSS_BLOCK);
		c.put(0,83,103,STAMP);
		c.put(0,84,103,Blocks.CHISELED_TUFF_BRICKS);
		c.put(0,85,103,Blocks.STONE_BRICK_SLAB);
		c.put(-2,82,102,Blocks.COBWEB);
		c.put(4,81,104,Blocks.FERN);
		c.put(4,80,104,Blocks.MOSS_BLOCK);
		c.put(0,77,105,CUT);
	}

	private static void landing(KingdomLot p,int y,boolean deep) {
		p.box(-3,y,-3,3,y+6,3,BRICK);
		p.box(-2,y+1,-2,2,y+5,2,Blocks.AIR);
		for (int x=-2;x<=2;x++) for (int z=-2;z<=2;z++) {
			int d=Math.abs(x)+Math.abs(z);
			p.put(x,y,z,d==0?CUT:d==2?DARK:d==4?BED:Blocks.ANDESITE);
			if (d>=3) p.put(x,y+5,z,d==4?BED:DARK);
		}
		for (int s:SIDES) {
			p.box(s*2,y+1,3,s*2,y+5,3,DARK);
			p.put(s*2,y+2,3,CUT);
			p.corbel(2*s,y+4,2,Blocks.COBBLESTONE_STAIRS,Direction.SOUTH);
			p.corbel(-2,y+4,s*2,Blocks.MOSSY_STONE_BRICK_STAIRS,Direction.WEST);
		}
		p.box(-1,y+1,3,1,y+4,3,CHIP);
		p.box(-1,y+2,3,-1,y+3,3,deep?GREEN:PALE);
		p.box(0,y+1,3,1,y+1,3,PALE);
		p.put(1,y+2,3,deep?PALE:GREEN);
		p.put(0,y+3,3,STAMP);
		if (!deep) {
			p.put(-2,y+3,-1,Blocks.COBWEB);
			p.put(-2,y+1,1,Blocks.MOSSY_COBBLESTONE_SLAB);
			p.box(-3,y+1,-1,-3,y+2,1,BED);
		} else {
			p.put(-2,y+1,0,Blocks.CHISELED_TUFF_BRICKS);
			p.put(-2,y+2,0,Blocks.LANTERN);
			p.put(2,y+4,1,Blocks.COBWEB);
		}
	}
}
