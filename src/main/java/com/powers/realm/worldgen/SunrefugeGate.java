package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** The old flagstones and signals remain below a pair of raised guard galleries. */
final class SunrefugeGate {
	private SunrefugeGate() {}
	private static final Block STONE=Blocks.STONE_BRICKS, ROUND=Blocks.COBBLESTONE, MOSS=Blocks.MOSSY_COBBLESTONE;
	private static final Block CHALK=Blocks.POLISHED_DIORITE, EDGE=Blocks.POLISHED_ANDESITE, GOLD=Blocks.CUT_SANDSTONE;
	private static final Block IVORY=Blocks.POLISHED_CALCITE_BRICKS, RIB=Blocks.CALCITE_PILLAR;
	private static final Block TRIM=Blocks.CHISELED_COPPER.waxed().unaffected(), BEAM=Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block LOG=Blocks.DARK_OAK_WOOD, TILE=Blocks.DEEPSLATE_TILE_STAIRS;
	private static final Block LIGHT=Blocks.OCHRE_FROGLIGHT, GLASS=Blocks.STAINED_GLASS.yellow();
	private static final Block CAP=Blocks.CHISELED_QUARTZ_BLOCK, KNEE=Blocks.POLISHED_CALCITE_STAIRS;
	private static final int[] SIDES={-1,1}, ARC={16,16,15,13,11};

	static void paint(KingdomCanvas c) {
		if (!c.near(-16,28,16,43)) return;
		var p=new KingdomLot(c,0,34,0);
		for (int s:SIDES) {
			if (!p.near(s*4,-6,s*16,9)) continue;
			tower(p.at(s*8,0,0),s);
			turret(p.at(s*14,-1,0),s);
			standard(p,s);
			approach(p,s);
			leaf(p,s);
		}
		if (p.near(-4,-4,4,4)) arch(p);
		// The watch walk passes through all four towers. The ladders meet the
		// landing beside the walk, never in its floor.
		p.box(-15,18,-1,15,18,0,Blocks.SPRUCE_PLANKS);
		p.box(-15,19,-1,15,21,0,Blocks.AIR);
	}

	private static void arch(KingdomLot p) {
		for (int i=-4;i<=4;i++) {
			int u=Math.abs(i),h=ARC[u];
			p.box(i,h,-2,i,17,2,STONE);
			p.box(i,h,-1,i,h,1,BEAM);
			p.put(i,h,0,u==0?TRIM:LOG);
			for (int t:SIDES) {
				p.put(i,h,t*2,EDGE);
				p.box(i,h,3*t,i,17,3*t,IVORY);
				p.put(i,h,3*t,u==0?CAP:CHALK);
				p.put(i,h+1,3*t,u==0?GOLD:Blocks.SMOOTH_QUARTZ);
				if (u>1) p.corbel(i,h-1,t*3,KNEE,i<0?WEST:EAST);
				p.box(i,18,t,i,18,3*t,CHALK);
				p.put(i,18,t*3,u==0?TRIM:GOLD);
				p.put(i,19,t*2,IVORY);
				if (u%2==0) {
					p.put(i,20,t*2,CAP);
					p.put(i,21,t*2,Blocks.POLISHED_CALCITE_SLAB);
				} else p.across(i,20,t*2,Blocks.DARK_OAK_FENCE);
				if (u==3) {
					p.corbel(i,17,t*4,Blocks.SPRUCE_STAIRS,t>0?NORTH:SOUTH);
					p.put(i,18,t*4,LOG);
				}
			}
			if (u==2) {
				p.box(i,h-2,0,i,h-1,0,Blocks.IRON_CHAIN);
				p.hanging(i,h-3,0);
			}
		}
		for (int t:SIDES) {
			p.put(0,16,t*4,GOLD);
			p.put(0,17,t*4,Blocks.GOLD_BLOCK);
			p.put(0,18,t*4,CAP);
			for (int s:SIDES) p.put(s,17,t*4,Blocks.CHISELED_SANDSTONE);
			p.box(-3,0,t,3,0,t,EDGE);
		}
		p.put(0,0,0,TRIM);
	}

	// Folded open against the inner cheeks. Longitudinal boards, transverse
	// ties and crossing braces end in six exposed oak dowels on each leaf.
	private static void leaf(KingdomLot p,int s) {
		int x=4*s;
		var tie=Blocks.STRIPPED_OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS,Direction.Axis.Z);
		var bolt=Blocks.OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS,Direction.Axis.X);
		for (int z=-3;z<=3;z++) {
			p.box(x,1,z,x,10,z,Math.abs(z)==3?LOG:Blocks.STRIPPED_OAK_LOG);
			for (int y:new int[]{1,5,10}) p.state(x,y,z,tie);
			if (Math.abs(z)<3) {
				p.put(x,6+z,z,BEAM);
				p.put(x,6-z,z,BEAM);
			}
			if (Math.abs(z)==2) for (int y:new int[]{1,5,10}) p.state(x,y,z,bolt);
		}
		p.put(x,6,0,TRIM);
	}

	private static void tower(KingdomLot p,int s) {
		p.box(-3,-1,-3,3,0,3,STONE);
		p.box(-2,1,-2,2,28,2,Blocks.AIR);
		for (int y:new int[]{0,7,13,18,24}) p.box(-2,y,-2,2,y,2,Blocks.SPRUCE_PLANKS);
		for (int i=0;i<4;i++) {
			var f=p.at(0,0,i);
			f.box(-3,1,3,3,4,3,STONE);
			f.box(-3,5,3,3,23,3,IVORY);
			f.box(-3,24,3,3,24,3,BEAM);
			f.box(-3,25,3,3,25,3,CHALK);
			if ((i&1)==0) for (int x:new int[]{-2,0,2}) {
				for (int y:new int[]{4,9,15,21}) {
					if (x==0) {
						f.put(x,y,3,GLASS);
						f.put(x,y+1,3,LIGHT);
					} else {
						f.put(x,y-1,3,Blocks.POLISHED_TUFF);
						f.across(x,y,3,Blocks.STAINED_GLASS_PANE.gray());
						f.across(x,y+1,3,Blocks.STAINED_GLASS_PANE.gray());
						f.put(x,y+2,3,Blocks.POLISHED_TUFF);
					}
				}
			}
			// The narrow stone ribs stand a full block proud of the arrow lights.
			for (int x:new int[]{-3,-1,1,3}) {
				f.box(x,1,4,x,3,4,x<0?ROUND:STONE);
				f.put(x,4,4,EDGE);
				f.box(x,5,4,x,22,4,RIB);
				f.put(x,7,4,GOLD);
				f.put(x,18,4,CAP);
				f.put(x,23,4,CHALK);
				f.put(x,24,4,BEAM);
			}
			for (int x:new int[]{-2,0,2}) {
				f.corbel(x,23,4,KNEE,NORTH);
				f.put(x,24,4,x==0?TRIM:LOG);
				f.across(x,26,3,Blocks.DARK_OAK_FENCE);
			}
			for (int x:SIDES) f.across(x,26,3,Blocks.DARK_OAK_FENCE);
			f.box(3,25,3,3,29,3,LOG);
			f.box(-3,29,3,3,29,3,BEAM);
			f.put(3,26,3,TRIM);
			f.corbel(3,28,4,Blocks.SPRUCE_STAIRS,NORTH);
			f.put(3,29,4,LOG);
			f.hanging(0,28,3);
		}
		// A full-height inner spine supports the ladder beside each landing.
		p.box(0,1,3,0,24,3,BEAM);
		ladder(p,2,24,NORTH);
		for (int y:new int[]{0,7,13,24}) p.put(0,y,1,BEAM);
		p.put(0,0,-3,EDGE);
		p.put(0,3,-3,TRIM);
		p.box(0,1,-4,0,3,-4,Blocks.AIR);
		WardenHouse.door(p.c,8*s,1,31,Blocks.OAK_DOOR,NORTH,s<0?DoorHingeSide.LEFT:DoorHingeSide.RIGHT);
		fittings(p,s);
		crown(p,s);
	}

	private static void ladder(KingdomLot p,int z,int top,Direction face) {
		var rung=Blocks.LADDER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,face);
		for (int y=1;y<=top;y++) p.state(0,y,z,rung);
	}

	private static void fittings(KingdomLot p,int s) {
		// The western watch tends the gear. Its opposite registers arrivals.
		p.box(-2,1,-1,-2,1,1,BEAM);
		p.put(-2,2,1,Blocks.LANTERN);
		p.put(-2,1,-1,s<0?Blocks.SMITHING_TABLE:Blocks.CARTOGRAPHY_TABLE);
		p.stair(-1,1,1,Blocks.SPRUCE_STAIRS,SOUTH);
		if (s<0) {
			p.at(2,-1,1).workstation(0,1,0,Blocks.GRINDSTONE);
			p.put(2,1,0,Blocks.CRAFTING_TABLE);
			p.put(2,1,1,Blocks.FLETCHING_TABLE);
		} else {
			p.box(2,1,-1,2,2,1,Blocks.BOOKSHELF);
			p.at(2,0,1).workstation(0,1,0,Blocks.LECTERN);
			p.put(2,2,0,Blocks.AIR);
			p.put(2,3,1,Blocks.POTTED_DANDELION);
		}
		p.box(-2,8,-2,-2,8,-1,Blocks.HAY_BLOCK);
		p.put(-2,9,-2,Blocks.HAY_BLOCK);
		p.put(-1,8,-2,Blocks.BARREL);
		p.put(2,8,1,Blocks.SPRUCE_PLANKS);
		p.put(2,9,1,Blocks.LANTERN);
		p.box(-2,14,-2,-2,14,1,Blocks.SPRUCE_SLAB);
		p.put(-2,14,-1,BEAM);
		p.put(-2,15,-1,Blocks.LANTERN);
		p.box(2,14,-2,2,14,0,Blocks.WOOL.yellow());
		p.put(2,15,-2,Blocks.WOOL.white());
		p.box(1,19,2,2,19,2,LOG);
		p.put(2,20,2,Blocks.LANTERN);
		p.stair(-2,19,-2,Blocks.SPRUCE_STAIRS,NORTH);
		p.put(-2,25,0,Blocks.FLETCHING_TABLE);
		p.stair(-2,25,-1,Blocks.SPRUCE_STAIRS,NORTH);
	}

	private static void crown(KingdomLot p,int s) {
		// Slightly flared slate hips with a gold seam and a forked pennant.
		int[] pitch={38,36,34,32,31};
		p.box(-3,30,-3,3,30,3,Blocks.SPRUCE_PLANKS);
		for (int x=-4;x<=4;x++) for (int z=-4;z<=4;z++) {
			int d=Math.max(Math.abs(x),Math.abs(z)),y=pitch[d];
			boolean ridge=Math.abs(x)==Math.abs(z);
			p.box(x,y-2,z,x,y-1,z,d==4?LOG:ridge?Blocks.POLISHED_BLACKSTONE:Blocks.DEEPSLATE_TILES);
			if (ridge) p.put(x,y,z,d==0?TRIM:Blocks.POLISHED_BLACKSTONE);
			else p.stair(x,y,z,TILE,Math.abs(x)==d?(x<0?EAST:WEST):(z<0?SOUTH:NORTH));
		}
		for (int i=0;i<4;i++) {
			var f=p.at(0,0,i);
			f.put(0,30,4,TRIM);
			f.put(0,31,3,LIGHT);
			f.put(0,32,3,GOLD);
			f.stair(0,33,3,TILE,NORTH);
		}
		p.box(0,39,0,0,42,0,Blocks.DARK_OAK_FENCE);
		p.put(0,43,0,Blocks.GOLD_BLOCK);
		p.box(s,40,0,s,42,0,Blocks.WOOL.white());
		p.box(2*s,40,0,3*s,42,0,Blocks.WOOL.yellow());
		p.put(4*s,40,0,Blocks.WOOL.yellow());
		p.put(4*s,42,0,Blocks.WOOL.yellow());
	}

	private static void turret(KingdomLot p,int s) {
		// The outer two towers have thinner backs against the wooded bank.
		// Their enclosed wells are reached from above, off the crosswalk.
		p.box(-2,-1,-2,2,0,2,STONE);
		p.box(-2,1,-2,2,4,2,STONE);
		p.box(-2,5,-2,2,17,2,IVORY);
		p.box(-1,1,-1,1,23,1,Blocks.AIR);
		for (int y:new int[]{6,12,18}) p.box(-2,y,-2,2,y,2,BEAM);
		for (int x=-1;x<=1;x++) {
			p.box(x,1,3,x,3,3,x==0?ROUND:MOSS);
			p.box(x,4,3,x,16,3,x==0?EDGE:RIB);
			p.put(x,6,3,x==0?LIGHT:GOLD);
			p.put(x,12,3,x==0?LIGHT:CAP);
			p.put(x,17,3,CHALK);
			p.put(x,18,3,GOLD);
		}
		for (int y:new int[]{2,8,14}) {
			p.box(0,y,2,0,y+2,2,GLASS);
			p.box(0,y,3,0,y+2,3,Blocks.IRON_BARS);
			p.box(2*s,y,0,2*s,y+2,0,GLASS);
			p.put(-s,y-1,1,y==2?Blocks.FLETCHING_TABLE:BEAM);
			p.put(-s,y,1,Blocks.LANTERN);
		}
		ladder(p,-1,18,SOUTH);
		for (int i=0;i<4;i++) {
			var f=p.at(0,0,i);
			f.box(-2,19,2,2,20,2,IVORY);
			for (int x=-2;x<=2;x+=2) {
				f.put(x,20,2,GOLD);
				f.put(x,21,2,x==0?CAP:RIB);
				f.put(x,22,2,Blocks.POLISHED_CALCITE_SLAB);
			}
			f.across(-1,21,2,Blocks.DARK_OAK_FENCE);
			f.across(1,21,2,Blocks.DARK_OAK_FENCE);
		}
		p.put(0,19,3,LOG);
		p.put(0,20,3,Blocks.LANTERN);
	}

	private static void standard(KingdomLot p,int s) {
		int x=s*7;
		p.box(x,11,3,x,11,5,LOG);
		p.box(x-2,11,5,x+2,11,5,BEAM);
		p.put(x,11,5,TRIM);
		p.corbel(x,10,4,Blocks.SPRUCE_STAIRS,NORTH);
		for (int u=-1;u<=1;u++) {
			int bottom=u==0?4:5;
			for (int y=bottom;y<=10;y++) {
				boolean hem=y==10 || Math.abs(u)+Math.abs(y-7)==1 || y==bottom;
				p.put(x+u,y,5,hem?Blocks.WOOL.white():Blocks.WOOL.yellow());
			}
		}
		p.put(x,7,5,Blocks.GOLD_BLOCK);
		p.put(x,3,5,Blocks.IRON_CHAIN);
		p.hanging(x,2,5);
	}

	private static void approach(KingdomLot p,int s) {
		// The rear doors open onto a short link to the town side of the road.
		p.box(4*s,0,-6,9*s,0,-5,Blocks.ANDESITE);
		p.box(7*s,0,-4,9*s,0,-4,STONE);
		p.box(4*s,1,-6,9*s,3,-5,Blocks.AIR);
		p.box(5*s,0,-5,8*s,0,-5,Blocks.COBBLESTONE);
		p.put(8*s,0,-4,EDGE);
		p.put(8*s,3,-4,LOG);
		p.put(8*s,4,-4,Blocks.LANTERN);
		p.box(10*s,1,5,12*s,1,5,Blocks.MOSS_BLOCK);
		p.box(10*s,2,5,12*s,2,5,Blocks.OAK_LEAVES);
		p.put(11*s,3,5,Blocks.FLOWERING_AZALEA_LEAVES);
		p.stair(10*s,1,6,Blocks.MOSSY_COBBLESTONE_STAIRS,NORTH);
		int x=6*s;
		p.box(x,0,8,x,1,8,ROUND);
		p.put(x,2,8,TRIM);
		p.box(x,3,8,x,5,8,Blocks.OAK_FENCE);
		p.box(x,6,8,4*s,6,8,BEAM);
		p.put(x,7,8,Blocks.GOLD_BLOCK);
		p.stair(x,8,8,Blocks.POLISHED_CALCITE_STAIRS,s<0?WEST:EAST);
		p.corbel(5*s,5,8,Blocks.SPRUCE_STAIRS,s<0?WEST:EAST);
		p.put(4*s,5,8,Blocks.IRON_CHAIN);
		p.hanging(4*s,4,8);
		p.put(x,1,9,Blocks.MOSSY_COBBLESTONE_SLAB);
	}
}
