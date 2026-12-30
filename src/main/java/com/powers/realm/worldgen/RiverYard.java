package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.block.state.properties.RedstoneSide;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;
import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** The portal works. Carts follow the lamps, porters take either outside lane. */
public final class RiverYard {
	public static final BlockPos BUTTON=RiverWorks.YARD.offset(13,2,-6);

	static final Block STUD=Blocks.CHISELED_COPPER.waxed().exposed();
	static final Block BRASS=Blocks.CUT_COPPER.waxed().exposed();
	static final Block SHOE=Blocks.CHISELED_POLISHED_BLACKSTONE;
	static final Block INK=Blocks.POLISHED_BLACKSTONE_BRICKS;
	static final Block POST=Blocks.DARK_OAK_LOG, BEAM=Blocks.STRIPPED_SPRUCE_WOOD;
	static final Block FENCE=Blocks.NETHER_BRICK_FENCE, LEAD=Blocks.POLISHED_BASALT;
	static final int[] BOTH={-1,1};
	private RiverYard() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-60,-32,60,32)) return;
		ground(c);
		for (int s:BOTH) for (int z:new int[]{-28,-18,-9,5,17,28})
			if (c.near(s*5-2,z-1,s*5+2,z+1)) lamp(c,s,z);
		if (c.near(13,-10,24,-2)) signal(c);

		// Leave an aisle at x=±8 from one end of the yard to the other.
		bale(c,13,22,2,false,Blocks.OBSIDIAN);
		bale(c,21,22,4,false,Blocks.BLACKSTONE);
		bale(c,-14,17,3,true,Blocks.BLACKSTONE);
		bale(c,-21,24,2,false,Blocks.OBSIDIAN);
		bale(c,14,6,2,true,Blocks.BLACKSTONE);
		bale(c,-13,-15,3,false,Blocks.OBSIDIAN);
		bale(c,21,-20,2,true,Blocks.OBSIDIAN);
		bale(c,-29,-22,2,false,Blocks.BLACKSTONE);

		if (c.near(-29,-24,33,29)) cargo(c);
		if (c.near(25,-27,42,-11)) shelter(new KingdomLot(c,33,-19,1));
		RiverRig.paint(c);
	}

	// Two sets of wheel ruts, a broad turning circle beneath the crane and
	// a short branch where sleds have scuffed through to the northern bank.
	private static void ground(KingdomCanvas c) {
		for (int x=Math.max(c.minX,-60);x<=Math.min(60,c.minX+15);x++)
			for (int z=Math.max(c.minZ,-32);z<=Math.min(32,c.minZ+15);z++) {
				int a=Math.abs(x),seed=hash(x,z);
				double grit=noise(x+9,z-22,5),wash=noise(x-18,z,13),sway=wash*2+grit;
				double verge=Math.abs(x-.32*sway)-3.55-.6*grit;
				double turn=Math.hypot((x+16)*.83,z-1)-11;
				double detour=x< -8 || x>25?50:Math.abs(z+6-.25*sway)-2.6;
				double spur=x< -16?Math.abs(z-1+(x+16)*.65)-2.6:
						x>5?Math.abs(z-10+(x-10)*.20)-2.2:50;
				double surface=Math.min(verge,Math.min(turn+sway,Math.min(detour,spur+sway)));
				if (a==8 || a==9) surface=Math.min(surface,grit-.3);
				if (surface<0 || surface<1.65 && seed%9<3) {
					boolean rut=a==2 && Math.abs(z)>9 && seed%5!=1;
					Block b=rut?Blocks.DIRT_PATH:grit+.44*wash<-.4?Blocks.PACKED_MUD:
							seed%11==0?Blocks.DIORITE:seed%7==0?Blocks.GRAVEL:
							grit>.52?Blocks.TUFF:wash>0?Blocks.COARSE_DIRT:Blocks.DIRT;
					if (Math.abs(z)>=31 && a<=2) b=Blocks.COARSE_DIRT;
					c.put(x,0,z,b);
				}
				if (a>6 && scar(x,z,sway)) {
					c.put(x,0,z,seed%9==0?Blocks.BLACKSTONE:Blocks.OBSIDIAN);
					continue;
				}
				if (a<=48 || Math.abs(z)>29) continue;
				double edge=(a-48)*.25+1.4*wash+.78*grit;
				int high=(int)Math.min(3,Math.max(0,Math.min(edge,(60-a)*.7)));
				if (high>0) {
					c.box(x,1,z,x,high,z,grit<-.35?Blocks.TUFF:Blocks.DIRT);
					c.put(x,high,z,grit<-.26?Blocks.COARSE_DIRT:Blocks.MOSS_BLOCK);
					if (seed%4==0) c.put(x,high+1,z,grit<-.3?Blocks.BROWN_MUSHROOM:Blocks.FERN);
				}
			}
	}

	private static boolean scar(int x,int z,double sway) {
		if (x<0) return z< -9 && Math.abs(z+8-.57*(x+8)+sway)<.81
				|| z>10 && Math.abs(x+9+.79*(z-10)+sway)<.72
				|| x< -38 && z> -23 && Math.abs(z-3+.38*(x+40)+sway)<1.23;
		return z>16 && Math.abs(x-9-1.72*(z-16)+sway)<1.02
				|| x>27 && Math.abs(z-2+.55*(x-27)+sway)<.83
				|| z< -12 && Math.abs(x-11+.28*(z+12)-sway)<.64;
	}

	private static void lamp(KingdomCanvas c,int side,int z) {
		var p=new KingdomLot(c,5*side,z,side>0?1:3);
		boolean gate=Math.abs(z)==28;
		int h=gate?8:6;
		p.put(0,0,0,Blocks.SMOOTH_BASALT);
		p.put(0,1,0,LEAD);
		p.put(0,2,0,SHOE);
		p.box(0,3,0,0,h-1,0,FENCE);
		p.put(0,h,0,Blocks.RED_NETHER_BRICKS);
		p.put(0,h+1,0,Blocks.RED_NETHER_BRICK_SLAB);
		p.corbel(0,h-1,1,Blocks.NETHER_BRICK_STAIRS,NORTH);
		p.box(0,h,1,0,h,2,Blocks.NETHER_BRICKS);
		p.put(0,h+1,2,Blocks.NETHER_BRICK_SLAB);
		if (gate) {
			for (int s:BOTH) p.stair(s,1,0,Blocks.BLACKSTONE_STAIRS,s<0?EAST:WEST);
			p.put(0,h-1,2,Blocks.IRON_CHAIN);
		}
		soul(c,3*side,h-(gate?2:1),z);
	}

	// Vanilla dust climbs three cut-gold landings. The only load on this
	// line is a lamp, so triggering the signal cannot move the cargo.
	private static void signal(KingdomCanvas c) {
		c.box(14,0,-9,23,0,-3,Blocks.POLISHED_BLACKSTONE);
		for (int s:BOTH) {
			c.box(15,1,-6+s,22,1,-6+2*s,INK);
			c.box(17,2,-6+s,22,2,-6+2*s,LEAD);
			c.box(18,3,-6+s,21,3,-6+s,BRASS);
			c.box(19,4,-6+s,21,4,-6+s,Blocks.GOLD_BLOCK);
			c.put(14,1,-6+s,Blocks.GILDED_BLACKSTONE);
			c.put(14,2,-6+s,Blocks.POLISHED_BLACKSTONE_WALL);
			c.box(20,3,-6+2*s,20,5,-6+2*s,LEAD);
			c.put(20,6,-6+2*s,STUD);
			c.put(20,7,-6+2*s,Blocks.SOUL_LANTERN);
			c.stair(16,1,-6+3*s,Blocks.BLACKSTONE_STAIRS,s<0?SOUTH:NORTH);
			c.stair(17,1,-6+3*s,Blocks.BLACKSTONE_STAIRS,s<0?SOUTH:NORTH);
			c.stair(18,1,-6+3*s,Blocks.BLACKSTONE_STAIRS,s<0?SOUTH:NORTH);
			c.put(23,1,-6+s,Blocks.RED_NETHER_BRICKS);
		}
		for (int x=14;x<=21;x++) {
			int h=2+(x-14)/2;
			c.box(x,1,-6,x,h-1,-6,LEAD);
			c.put(x,h,-6,x==14?STUD:Blocks.GOLD_BLOCK);
			if (x<21) c.state(x,h+1,-6,Blocks.REDSTONE_WIRE.defaultBlockState()
					.setValue(BlockStateProperties.WEST_REDSTONE,RedstoneSide.SIDE)
					.setValue(BlockStateProperties.EAST_REDSTONE,x%2==1?RedstoneSide.UP:RedstoneSide.SIDE));
		}
		c.put(21,6,-6,Blocks.REDSTONE_LAMP);
		c.put(22,1,-6,INK);
		c.put(22,2,-6,STUD);
		c.box(22,3,-6,22,5,-6,Blocks.RED_NETHER_BRICKS);
		c.put(22,6,-6,SHOE);
		c.state(13,2,-6,Blocks.POLISHED_BLACKSTONE_BUTTON.defaultBlockState()
				.setValue(BlockStateProperties.ATTACH_FACE,AttachFace.WALL)
				.setValue(BlockStateProperties.HORIZONTAL_FACING,WEST));
	}

	// Each iron band has a foot on the ground and a full block behind every
	// rise. The straps are ordinary rails, including the level stretch on top.
	private static void bale(KingdomCanvas c,int x,int z,int height,boolean east,Block stone) {
		int reach=height+1;
		if (!c.near(x-reach,z-reach,x+reach,z+reach)) return;
		for (int v=-reach;v<=reach;v++) {
			int h=Math.min(height,reach-Math.abs(v));
			for (int u=-2;u<=2;u++) {
				int i=x+(east?v:u),j=z+(east?u:v);
				c.put(i,0,j,Math.abs(u)==1?BEAM:Blocks.POLISHED_ANDESITE);
				if (h>0) {
					c.box(i,1,j,i,h,j,stone);
					if (stone==Blocks.BLACKSTONE && hash(i,j)%4==0)
						c.put(i,h,j,Blocks.COBBLED_DEEPSLATE);
				}
				if (Math.abs(u)!=1) continue;
				RailShape shape=east?RailShape.EAST_WEST:RailShape.NORTH_SOUTH;
				if (v< -1) shape=east?RailShape.ASCENDING_EAST:RailShape.ASCENDING_SOUTH;
				if (v>1) shape=east?RailShape.ASCENDING_WEST:RailShape.ASCENDING_NORTH;
				c.state(i,h+1,j,Blocks.RAIL.defaultBlockState().setValue(BlockStateProperties.RAIL_SHAPE,shape));
			}
		}
	}

	private static void cargo(KingdomCanvas c) {
		// Unloading, south. The ink between the two skids leads round to the smith.
		casework(c,-23,15,2,1);
		casework(c,-26,15,3,2);
		casework(c,26,20,3,1);
		casework(c,26,24,1,1);
		casework(c,14,13,1,2);
		casework(c,-16,26,1,1);
		casework(c,-13,26,2,2);
		casework(c,12,-22,2,1);
		casework(c,15,-23,3,1);
		casework(c,-24,-14,2,1);
		casework(c,-25,-11,1,1);
		c.put(-10,1,26,Blocks.CRAFTING_TABLE);
		c.put(-11,1,26,Blocks.BARREL);
		c.put(-12,3,26,Blocks.LANTERN);
		c.put(-20,1,14,Blocks.CHEST);
		c.put(-21,1,14,Blocks.BARREL);
		c.put(-21,2,14,Blocks.BARREL);
		c.put(-21,3,14,Blocks.SOUL_LANTERN);
		c.box(20,1,12,22,1,13,Blocks.BARREL);
		c.box(20,2,13,21,2,13,Blocks.BARREL);
		c.put(19,1,12,Blocks.CRAFTING_TABLE);
		c.put(20,3,13,Blocks.LANTERN);
		c.put(22,2,13,Blocks.CHEST);
		c.put(20,2,12,Blocks.POTTED_RED_MUSHROOM);
		c.box(-14,1,-24,-12,1,-23,Blocks.BARREL);
		c.put(-12,2,-23,Blocks.CHEST);
		c.put(-14,2,-23,Blocks.SOUL_LANTERN);
		c.put(-15,1,-23,Blocks.CRAFTING_TABLE);
		c.put(-21,1,-11,Blocks.BARREL);
		c.put(-21,2,-11,Blocks.LANTERN);
		c.put(29,1,19,Blocks.CHEST);
		c.put(29,1,21,Blocks.CRAFTING_TABLE);
		c.put(29,2,21,Blocks.POTTED_BROWN_MUSHROOM);
	}

	static void casework(KingdomCanvas c,int x,int z,int high,int wide) {
		var p=new KingdomLot(c,x,z,0);
		p.box(0,1,0,wide-1,high,0,Blocks.STRIPPED_OAK_WOOD);
		for (int i=0;i<wide;i++) for (int h=1;h<=high;h++) {
			var clasp=h==high && high>1?Blocks.SPRUCE_TRAPDOOR:Blocks.OAK_TRAPDOOR;
			p.shutter(i,h,1,clasp);
			p.at(i,0,2).shutter(0,h,1,clasp);
		}
		for (int i=0;i<high;i++) {
			p.at(0,0,1).shutter(0,i+1,1,Blocks.SPRUCE_TRAPDOOR);
			p.at(wide-1,0,3).shutter(0,i+1,1,Blocks.SPRUCE_TRAPDOOR);
		}
		for (int i=0;i<wide;i++) c.put(x+i,high+1,z,Blocks.SPRUCE_TRAPDOOR);
	}

	static void soul(KingdomCanvas c,int x,int y,int z) {
		c.state(x,y,z,Blocks.SOUL_LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING,true));
	}

	private static void shelter(KingdomLot p) {
		// A patched flysheet, with one low skirt rolled up above the map table.
		p.box(-5,0,-6,5,0,6,Blocks.SPRUCE_PLANKS);
		for (int v=-6;v<=6;v++) {
			boolean edge=Math.abs(v)==6;
			for (int s:BOTH) {
				for (int i=1;i<=5;i++) {
					int h=8-i;
					Block b=edge?Blocks.WOOL.black():v< -2 && i==3?Blocks.WOOL.cyan():
							i>=4?Blocks.WOOL.gray():Blocks.WOOL.blue();
					p.box(s*i,h-1,v,s*i,h,v,b);
				}
				p.put(6*s,2,v,Blocks.WOOL.black());
				if (s>0 || v< -3 || v>1) p.put(6*s,1,v,Blocks.WOOL.gray());
				if (edge) {
					p.box(4*s,1,v,4*s,3,v,POST);
					p.box(2*s,1,v,2*s,5,v,Blocks.OAK_FENCE);
					p.box(2*s,6,v,2*s,6,v,BEAM);
				}
			}
			p.put(0,7,v,BEAM);
			p.put(0,8,v,Blocks.WOOL.black());
			if (v<1 && v> -4) p.put(6,3,v,Blocks.WOOL.blue());
		}
		for (int v:new int[]{-6,0,6}) {
			p.box(-2,6,v,2,6,v,BEAM);
			p.put(0,5,v,Blocks.IRON_CHAIN);
			soul(p.c,33-v,4,-19);
		}
		for (int s:BOTH) {
			p.box(3*s,1,-4,3*s,1,-2,Blocks.OAK_PLANKS);
			p.box(3*s,2,-4,3*s,2,-3,Blocks.CARPET.gray());
			p.put(3*s,2,-2,Blocks.CARPET.white());
			p.put(s*2,1,-5,Blocks.BARREL);
			p.put(s*2,2,-5,Blocks.LANTERN);
		}
		p.box(-1,1,-2,1,1,2,Blocks.CARPET.blue());
		p.workstation(-3,1,3,Blocks.CARTOGRAPHY_TABLE);
		p.put(-3,1,2,Blocks.CRAFTING_TABLE);
		p.workstation(-3,1,1,Blocks.BARREL);
		p.workstation(3,1,4,Blocks.CHEST);
		p.put(3,1,2,Blocks.CAULDRON);
		p.put(3,1,1,Blocks.BARREL);
		p.put(3,2,1,Blocks.LANTERN);
	}
}
