package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** The cases are display only. A separate Ender chest serves the writing room. */
public final class CrystalTreasury {
	private static final int X=-26,Z=-10;
	public static final BlockPos DESK=new BlockPos(ColourKingdom.HUB_X+X,65,ColourKingdom.HUB_Z+Z+2);
	public static final BlockPos CHEST=DESK.offset(-2,0,-6);
	public static final Block COUNTER=Blocks.CHISELED_COPPER.waxed().exposed();
	private static final Block RIM=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block BEAM=Blocks.STRIPPED_DARK_OAK_WOOD;
	private static final Block PALE=Blocks.SMOOTH_QUARTZ;
	private static final Block[] LENSES={Blocks.STAINED_GLASS.red(),Blocks.STAINED_GLASS.orange(),
			Blocks.STAINED_GLASS.yellow(),Blocks.STAINED_GLASS.lime(),Blocks.STAINED_GLASS.lightBlue(),
			Blocks.STAINED_GLASS.blue(),Blocks.STAINED_GLASS.purple()};

	private CrystalTreasury() {}

	// Facing south from the lane, Red is on the reader's left.
	public static BlockPos socket(ColourKingdom k) {
		int x=3-k.ordinal();
		return DESK.offset(x,3-(Math.abs(x)+1)/2,2);
	}

	public static Block lens(ColourKingdom k) {
		return LENSES[k.ordinal()];
	}

	static void paint(KingdomCanvas c) {
		var p=new KingdomLot(c,X,Z,0);
		if (!p.near(-4,-6,4,6)) return;
		p.box(-3,1,-5,3,2,5,Blocks.AIR);
		p.box(-3,0,-5,3,0,5,Blocks.POLISHED_TUFF);
		p.box(-2,0,-4,2,0,4,Blocks.SPRUCE_PLANKS);
		// Follow the diagonal lane through the shop. Both thresholds are three blocks wide.
		for (int x=-3;x<=3;x++) {
			int z=x>=2?0:x<=-2?-2:-1;
			p.box(x,0,z-1,x,0,z+1,Blocks.POLISHED_ANDESITE);
			p.put(x,0,z,Blocks.SMOOTH_STONE);
		}
		arch(p.at(3,0,3));
		arch(p.at(-3,-2,1));
		writingRoom(p);
		cases(p);
		roof(p);
	}

	private static void arch(KingdomLot p) {
		// Carry the lane through the projecting feet. The west exit faces the bookstall.
		p.box(-1,1,1,1,3,1,Blocks.AIR);
		p.box(-1,0,1,1,0,1,Blocks.POLISHED_ANDESITE);
		p.put(0,0,1,Blocks.SMOOTH_STONE);
		for (int s:new int[]{-1,1}) {
			p.box(2*s,1,0,2*s,1,1,Blocks.CHISELED_TUFF_BRICKS);
			p.box(2*s,2,0,2*s,3,0,BEAM);
			p.put(2*s,4,0,RIM);
			p.corbel(s,4,0,Blocks.DARK_OAK_STAIRS,s<0?Direction.WEST:Direction.EAST);
			p.put(2*s,0,1,Blocks.POLISHED_TUFF);
			p.box(2*s,2,1,2*s,3,1,Blocks.DARK_OAK_FENCE);
			p.corbel(2*s,4,1,Blocks.SPRUCE_STAIRS,Direction.NORTH);
			p.put(2*s,5,1,Blocks.STRIPPED_OAK_WOOD);
		}
		p.box(-2,5,0,2,5,0,BEAM);
		p.put(0,5,0,COUNTER);
		p.hanging(0,4,0);
	}

	private static void writingRoom(KingdomLot p) {
		p.box(-3,1,-5,3,4,-5,PALE);
		p.box(-3,1,-5,3,1,-5,Blocks.TUFF_BRICKS);
		var front=p.at(0,-5,2);
		front.box(-2,1,1,2,2,1,Blocks.AIR);
		for (int s:new int[]{-1,1}) {
			front.shutter(2*s,2,1,Blocks.SPRUCE_TRAPDOOR);
			front.shutter(2*s,3,1,Blocks.SPRUCE_TRAPDOOR);
			front.corbel(2*s,4,1,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
			p.box(3*s,1,-5,3*s,5,-5,BEAM);
			p.put(s,1,-4,Blocks.OAK_PLANKS);
			p.across(s,2,-5,Blocks.GLASS_PANE);
			p.across(s,3,-5,Blocks.STAINED_GLASS_PANE.lightBlue());
			p.put(s,4,-4,Blocks.SPRUCE_SLAB);
		}
		front.box(-1,0,1,1,0,1,Blocks.TUFF_BRICKS);
		front.box(-1,4,1,1,4,1,Blocks.SPRUCE_SLAB);
		for (int u=-1;u<=1;u++) front.corbel(u,1,1,Blocks.SPRUCE_STAIRS,Direction.NORTH);
		var east=p.at(3,0,3);
		for (int u=3;u<=4;u++) {
			east.put(u,0,1,Blocks.POLISHED_TUFF);
			east.put(u,2,1,Blocks.AIR);
			east.put(u,1,0,Blocks.TUFF_BRICKS);
			east.corbel(u,1,1,Blocks.SPRUCE_STAIRS,Direction.NORTH);
			east.across(u,2,0,Blocks.GLASS_PANE);
			east.across(u,3,0,Blocks.STAINED_GLASS_PANE.lightBlue());
			east.put(u,4,0,Blocks.STRIPPED_OAK_WOOD);
		}
		p.workstation(-2,1,-4,Blocks.ENDER_CHEST);
		p.box(-2,3,-4,-2,4,-4,Blocks.BOOKSHELF);
		p.put(0,2,-5,Blocks.STRIPPED_OAK_LOG);
		p.put(0,3,-5,Blocks.STRIPPED_OAK_LOG);
		p.workstation(0,1,-4,Blocks.CARTOGRAPHY_TABLE);
		p.put(-1,2,-4,Blocks.POTTED_FERN);
		p.put(1,2,-4,Blocks.LANTERN);
		p.stair(1,1,-3,Blocks.DARK_OAK_STAIRS,Direction.SOUTH);
		p.box(2,1,-4,2,1,-2,Blocks.OAK_PLANKS);
		p.put(2,2,-4,Blocks.POTTED_RED_TULIP);
		p.c.state(X+2,2,Z-2,Blocks.CANDLE.defaultBlockState().setValue(BlockStateProperties.CANDLES,3)
				.setValue(BlockStateProperties.LIT,true));
		p.box(-3,1,1,-3,3,2,Blocks.BOOKSHELF);
		p.put(-2,1,1,Blocks.OAK_PLANKS);
		p.box(-3,4,1,-3,4,3,BEAM);
	}

	private static void cases(KingdomLot p) {
		p.box(-3,1,5,3,4,5,BEAM);
		p.box(-3,5,4,3,5,5,Blocks.DARK_OAK_PLANKS);
		p.box(-3,1,4,3,4,4,Blocks.POLISHED_BLACKSTONE);
		for (var k:ColourKingdom.ALL) {
			var pos=socket(k);
			int x=pos.getX()-DESK.getX(),y=pos.getY()-64;
			p.put(x,y-1,4,COUNTER);
			p.put(x,y,4,lens(k));
			p.put(x,y+1,4,RIM);
			p.put(x,y,5,Blocks.OCHRE_FROGLIGHT);
			p.put(x,1,3,Blocks.DARK_OAK_SLAB);
		}
		for (int s:new int[]{-1,1}) {
			var end=p.at(3*s,3,s>0?3:1);
			end.put(0,4,0,BEAM);
			// The projected items sit just in front of the lens. Recess both
			// jambs behind the edge of the red and violet silhouettes.
			p.box(3*s,2,2,3*s,3,2,Blocks.AIR);
			end.put(0,0,1,Blocks.POLISHED_TUFF);
			end.put(0,1,1,Blocks.TUFF_BRICKS);
			end.across(0,2,1,Blocks.GLASS_PANE);
			end.across(0,3,1,Blocks.STAINED_GLASS_PANE.orange());
			end.corbel(0,4,1,Blocks.SPRUCE_STAIRS,Direction.NORTH);
			end.put(-s,0,1,Blocks.POLISHED_TUFF);
			end.put(-s,1,1,Blocks.CHISELED_TUFF_BRICKS);
			end.box(-s,2,1,-s,4,1,BEAM);
			p.put(s,0,1,Blocks.CUT_COPPER.waxed().unaffected());
			p.corbel(s,1,2,Blocks.DARK_OAK_STAIRS,s<0?Direction.EAST:Direction.WEST);
			p.put(2*s,1,2,BEAM);
		}
		p.put(0,0,1,BEAM);
		p.put(0,0,2,Blocks.GOLD_BLOCK);
		p.put(0,1,2,COUNTER);
	}

	private static void roof(KingdomLot p) {
		// The Indigo and Violet sightlines cross both slopes at Y8. Keep a flat copper ridge below them.
		for (int x=-3;x<=3;x++) {
			int d=Math.abs(x),h=d<2?7:6;
			for (int z=-6;z<=6;z++) {
				boolean end=Math.abs(z)==6;
				if (Math.abs(z)==5) p.box(x,5,z,x,h-1,z,d==3 || d==0?BEAM:Blocks.STRIPPED_OAK_WOOD);
				else if (!end && d!=3) p.put(x,h-1,z,Blocks.SPRUCE_PLANKS);
				else if (!end && (x<0 ? z!=-2 : z!=0)) p.put(x,h-1,z,BEAM);
				if (x==0) p.put(x,h,z,end?COUNTER:Blocks.CUT_COPPER.waxed().weathered());
				else if (d==3) p.put(x,h,z,end?Blocks.DARK_OAK_SLAB:Blocks.CUT_COPPER_SLAB.waxed().weathered());
				else p.stair(x,h,z,end?Blocks.DARK_OAK_STAIRS:Blocks.DEEPSLATE_TILE_STAIRS,
						x<0?Direction.EAST:Direction.WEST);
			}
		}
		for (int s:new int[]{-1,1}) {
			int entry=s>0?0:-2;
			for (int z=-5;z<=5;z++) {
				if (Math.abs(z-entry)==2) continue; // Exposed ends of the arch timbers.
				p.corbel(4*s,5,z,Blocks.DEEPSLATE_TILE_STAIRS,s>0?Direction.WEST:Direction.EAST);
			}
		}
		for (int z:new int[]{-5,5}) {
			p.put(0,6,z,Blocks.STAINED_GLASS.yellow());
			p.put(0,5,z,RIM);
			for (int s:new int[]{-1,1}) p.put(s,6,z,Blocks.STAINED_GLASS.orange());
		}
		for (int z:new int[]{-3,2}) {
			p.box(-2,5,z,2,5,z,BEAM);
			p.corbel(-2,4,z,Blocks.SPRUCE_STAIRS,Direction.WEST);
			p.corbel(2,4,z,Blocks.SPRUCE_STAIRS,Direction.EAST);
		}
	}
}
