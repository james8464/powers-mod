package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** The last house below the dunes. Its west gable looks down the three steps to the library road. */
public final class WatchmakerCottage {
	private static final int X=-8, Z=-91, FLOOR=3;
	public static final BlockPos DIAL=new BlockPos(ColourKingdom.HUB_X+X+5,RealmLandscape.FLOOR+FLOOR+10,ColourKingdom.HUB_Z+Z);
	private static final Block BARK=Blocks.BIRCH_WOOD, OAK=Blocks.OAK_LOG, HONEY=Blocks.STRIPPED_OAK_WOOD;
	private static final Block BEAM=Blocks.STRIPPED_SPRUCE_WOOD, INK=Blocks.DARK_OAK_WOOD;
	private static final Block SLATE=Blocks.DARK_PRISMARINE, TILE=Blocks.DARK_PRISMARINE_STAIRS;
	private static final Block GREEN=Blocks.CUT_COPPER.waxed().oxidized();
	private static final Block TRIM=Blocks.CUT_COPPER_STAIRS.waxed().oxidized();
	private static final Block SEAL=Blocks.CHISELED_COPPER.waxed().unaffected();
	private static final Block BRASS=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block SMOKE=Blocks.STAINED_GLASS_PANE.lightGray();
	private static final int[] SIDES={-1,1};
	private static final int[] PITCH={19,18,16,14,12,11,10,10};

	private WatchmakerCottage() {}

	public static void paint(KingdomCanvas c) {
		if (!c.near(X-14,Z-7,X+8,Z+7)) return;
		var plot=new KingdomCanvas(c.index,c.minZ-Z,X-c.minX-15,
				(x,y,z,s)->c.state(X-z,FLOOR+y,Z+x,s.rotate(Rotation.CLOCKWISE_90)));
		var p=new KingdomLot(plot,0,0,0);
		bank(p);
		// Clear the bank and the overhanging orchard before setting the frame.
		p.box(-5,1,-6,5,11,6,Blocks.AIR);
		path(p);
		frame(p);
		porch(p);
		roof(p);
		shop(p);
		stair(p);
		loft(p);
		clock(p);
	}

	// The north wall cuts into the sand. On the sunnier side the same plinth
	// rises above the turf as a low terrace. Keep the two cactus crests intact.
	private static void bank(KingdomLot p) {
		for (int x=-7;x<=7;x++) for (int z=-8;z<=7;z++) {
			if (!p.near(x,z,x,z)) continue;
			int a=Math.abs(x),b=Math.abs(z);
			int old=LibraryHeath.surface(X-z,Z+x)-FLOOR;
			boolean base=a<=5 && b<=6;
			if (!base && (a==7 || z==-8)) continue;
			int cap=base?0:x==-6 && z<3?1:x==6? -1:z==-7 && x<0?1:0;
			if (old>=cap) p.box(x,cap+1,z,x,old+1,z,Blocks.AIR);
			for (int y=Math.min(old,cap)-1;y<cap;y++) {
				Block stone=y==cap-1?Blocks.TUFF_BRICKS:(x+z)%3==0?Blocks.ANDESITE:Blocks.COBBLESTONE;
				p.put(x,y,z,base?stone:Blocks.DIRT);
			}
			if (base) p.put(x,0,z,a==5 || b==6?Blocks.POLISHED_TUFF:Blocks.OAK_PLANKS);
			else p.put(x,cap,z,(x-z)%3==0?Blocks.MOSS_BLOCK:Blocks.GRASS_BLOCK);
		}
		var south=p.at(6,0,3);
		south.box(-4,-1,0,2,-1,0,Blocks.MOSSY_COBBLESTONE);
		south.box(-4,0,0,2,0,0,Blocks.GRASS_BLOCK);
		for (int n=-4;n<=2;n++) {
			south.shutter(n,0,1,Blocks.SPRUCE_TRAPDOOR);
			south.put(n,1,0,switch(n) {
				case -1,1 -> Blocks.AZURE_BLUET;
				case -4,-2 -> Blocks.BLUE_ORCHID;
				case 0 -> Blocks.FLOWERING_AZALEA_LEAVES;
				default -> Blocks.FERN;
			});
		}
		p.put(-6,2,-3,Blocks.AZALEA_LEAVES);
		p.put(-6,2,-2,Blocks.FERN);
		p.put(-6,2,0,Blocks.FLOWERING_AZALEA_LEAVES);
		p.put(-6,3,0,Blocks.AZALEA_LEAVES);
		p.put(-6,2,1,Blocks.OAK_LEAVES);
	}

	private static void path(KingdomLot p) {
		p.put(0,-3,14,Blocks.PACKED_MUD);
		p.put(1,-2,14,Blocks.AIR);
		for (int z=7;z<=13;z++) {
			int top=-(z-7)/2;
			boolean rise=z%2==0;
			for (int x=-1;x<=1;x++) {
				p.box(x,-4,z,x,top-1,z,Blocks.COBBLESTONE);
				p.box(x,top+1,z,x,3,z,Blocks.AIR);
				if (rise) p.stair(x,top,z,x==0?Blocks.POLISHED_ANDESITE_STAIRS:Blocks.STONE_BRICK_STAIRS,NORTH);
				else p.put(x,top,z,z==7?Blocks.SMOOTH_STONE:x==0?Blocks.PACKED_MUD:
						z-x==12?Blocks.GRAVEL:Blocks.COARSE_DIRT);
			}
			if (z>=12) continue;
			for (int s:SIDES) {
				p.box(s*2,-3,z,s*2,top,z,z==9?Blocks.POLISHED_TUFF:Blocks.MOSSY_COBBLESTONE);
				p.put(s*2,top+1,z,z==8 || z==11?Blocks.STONE_BRICK_SLAB:Blocks.AIR);
			}
		}
		p.put(2,0,9,Blocks.CHISELED_TUFF_BRICKS);
		p.box(2,1,9,2,2,9,Blocks.DARK_OAK_FENCE);
		p.put(2,3,9,Blocks.LANTERN);
		p.put(-2,0,9,Blocks.POTTED_FERN);
		p.put(-2,0,10,Blocks.POTTED_BLUE_ORCHID);
		p.put(0,0,6,BEAM);
	}

	private static void frame(KingdomLot p) {
		p.box(-4,6,-5,4,6,5,Blocks.SPRUCE_PLANKS);
		for (int v:new int[]{-4,0,4}) p.box(-4,6,v,4,6,v,HONEY);
		for (int turn=0;turn<4;turn++) {
			boolean end=(turn&1)==0;
			int w=end?5:6;
			var f=p.at(0,0,turn).at(0,end?6:5,0);
			f.box(-w,1,0,w,10,0,BARK);
			f.box(-w,1,0,w,1,0,Blocks.STONE_BRICKS);
			f.box(-w,6,0,w,6,0,BEAM);
			f.box(-w,11,0,w,11,0,BEAM);
			for (int s:SIDES) {
				f.box(w*s,1,0,w*s,10,0,OAK);
				f.put(w*s,1,0,Blocks.CHISELED_TUFF_BRICKS);
				f.box(w*s,6,1,w*s,6,1,HONEY);
				f.corbel(w*s,5,1,Blocks.SPRUCE_STAIRS,NORTH);
				if (!end) f.corbel(w*s,9,1,Blocks.DARK_OAK_STAIRS,NORTH);
				int u=3*s;
				for (int y=2;y<=10;y+=6) {
					if (turn==2 && y==2) continue;
					f.put(u,y-1,0,HONEY);
					f.across(u,y,0,SMOKE);
					f.across(u,y+1,0,Blocks.GLASS_PANE);
					f.put(u,y+2,0,HONEY);
					f.shutter(u+s,y,1,Blocks.SPRUCE_TRAPDOOR);
					f.shutter(u+s,y+1,1,Blocks.SPRUCE_TRAPDOOR);
					f.corbel(u,y-1,1,Blocks.SPRUCE_STAIRS,NORTH);
				}
			}
			if (end) gable(f);
			else {
				f.box(0,1,0,0,10,0,OAK);
				for (int i:new int[]{-3,0,3}) {
					f.put(i,6,1,BEAM);
					f.corbel(i,5,1,Blocks.OAK_STAIRS,NORTH);
					f.corbel(i,9,1,Blocks.DARK_OAK_STAIRS,NORTH);
				}
			}
		}
	}

	private static void gable(KingdomLot f) {
		for (int u=-3;u<=3;u++) {
			int h=PITCH[Math.abs(u)]-2;
			f.box(u,12,0,u,h,0,u==0?OAK:u%2==0?BEAM:BARK);
		}
		for (int s:SIDES) {
			f.put(s,13,0,Blocks.STAINED_GLASS.cyan());
			f.put(s,14,0,Blocks.STAINED_GLASS.lightBlue());
			f.put(s,15,0,Blocks.STAINED_GLASS.yellow());
			f.put(s,12,1,BRASS);
			f.corbel(2*s,12,1,Blocks.SPRUCE_STAIRS,s<0?WEST:EAST);
			f.put(s,13,1,Blocks.DARK_OAK_SLAB);
		}
		f.put(0,14,0,Blocks.OCHRE_FROGLIGHT);
		f.put(0,14,1,SEAL);
		f.put(0,15,1,Blocks.DARK_OAK_FENCE);
		f.put(0,16,1,BEAM);
	}

	// The upper window projects into the gable. Its joists carry a pair of
	// brass lamps and the porch drains to a water butt below the low end.
	private static void porch(KingdomLot p) {
		for (int s:SIDES) {
			p.box(s,1,6,s,4,6,HONEY);
			p.box(2*s,1,7,2*s,4,7,OAK);
			p.put(2*s,1,7,Blocks.POLISHED_TUFF);
			p.corbel(s,4,7,Blocks.SPRUCE_STAIRS,s<0?WEST:EAST);
			p.put(2*s,5,8,BEAM);
			p.hanging(2*s,4,8);
			p.box(s*2,6,7,s*2,10,7,BEAM);
			p.put(s*2,7,7,BRASS);
			p.put(2*s,11,7,SLATE);
			p.stair(2*s,11,8,TRIM,NORTH);
		}
		p.box(-2,5,7,2,5,7,INK);
		p.box(-1,5,8,1,5,8,Blocks.DARK_PRISMARINE_SLAB);
		p.box(-1,6,7,1,6,7,HONEY);
		p.box(-1,7,6,1,10,6,Blocks.AIR);
		p.box(-1,7,7,1,7,7,HONEY);
		for (int u=-1;u<=1;u++) {
			p.across(u,8,7,Blocks.GLASS_PANE);
			p.across(u,9,7,Blocks.GLASS_PANE);
			p.across(u,10,7,u==0?Blocks.STAINED_GLASS_PANE.yellow():SMOKE);
			p.put(u,11,7,BEAM);
			p.stair(u,11,8,TILE,NORTH);
		}
		p.put(0,5,7,SEAL);
		p.put(0,3,6,Blocks.STAINED_GLASS.yellow());
		p.put(0,4,6,BEAM);
		WardenHouse.door(p.c,0,1,6,Blocks.SPRUCE_DOOR,NORTH,DoorHingeSide.LEFT);
		p.put(4,1,7,Blocks.WATER_CAULDRON);
		p.put(3,1,7,Blocks.AZALEA_LEAVES);
		p.put(-4,1,7,Blocks.BARREL);
		p.put(-4,2,7,Blocks.POTTED_WHITE_TULIP);
		p.put(-3,1,7,Blocks.FLOWERING_AZALEA_LEAVES);
	}

	private static void roof(KingdomLot p) {
		for (int z=-7;z<=7;z++) {
			boolean end=Math.abs(z)==7;
			p.box(0,18,z,0,19,z,end?INK:SLATE);
			p.put(0,20,z,end?BRASS:Blocks.DARK_PRISMARINE_SLAB);
			for (int s:SIDES) for (int i=1;i<=7;i++) {
				int u=i*s,h=PITCH[i];
				boolean rib=z==-4 || z==1 || z==5;
				boolean trim=i==7 || end;
				if (i<7) p.put(u,h-1,z,end || rib?BEAM:Blocks.SPRUCE_PLANKS);
				if (i==7) p.put(u,h,z,end?GREEN:Blocks.DARK_PRISMARINE_SLAB);
				else p.stair(u,h,z,trim?TRIM:TILE,s<0?EAST:WEST);
				if (rib && i<=4) p.corbel(u,h-2,z,Blocks.SPRUCE_STAIRS,s<0?WEST:EAST);
			}
			if (end) {
				p.put(0,21,z,Blocks.DARK_OAK_FENCE);
				p.put(0,22,z,Blocks.CUT_COPPER_SLAB.waxed().exposed());
			}
		}
		for (int z:new int[]{-4,1,5}) {
			p.box(-4,11,z,4,11,z,BEAM);
			p.box(0,12,z,0,17,z,HONEY);
			for (int s:SIDES) {
				p.put(s*3,10,z,Blocks.OAK_FENCE);
				p.corbel(s*2,10,z,Blocks.SPRUCE_STAIRS,s<0?WEST:EAST);
			}
		}
		p.put(0,10,1,Blocks.IRON_CHAIN);
		p.hanging(0,9,1);
		// A stove flue with two broad sandstone courses and a copper hood.
		p.box(-4,2,-4,-4,13,-4,Blocks.BRICKS);
		p.box(-4,14,-4,-3,15,-4,Blocks.BRICKS);
		p.box(-3,16,-4,-3,18,-4,Blocks.BRICKS);
		for (int h:new int[]{13,16}) p.put(h==13?-4:-3,h,-4,Blocks.CUT_RED_SANDSTONE);
		p.put(-3,19,-4,Blocks.BRICK_WALL);
		p.put(-3,20,-4,Blocks.CUT_COPPER_SLAB.waxed().oxidized());
	}

	private static void shop(KingdomLot p) {
		// The hot work is one step higher against the uphill wall.
		p.box(-4,1,-5,1,1,-3,Blocks.POLISHED_ANDESITE);
		for (int u=-2;u<=1;u++) p.stair(u,1,-2,Blocks.SPRUCE_STAIRS,NORTH);
		p.box(-4,1,-2,-3,1,-2,Blocks.TUFF_BRICKS);
		p.workstation(-4,2,-4,Blocks.BLAST_FURNACE);
		p.put(-3,2,-5,Blocks.SMITHING_TABLE);
		p.put(-2,2,-5,Blocks.CRAFTING_TABLE);
		p.workstation(-1,2,-5,Blocks.BARREL);
		p.workstation(0,2,-5,Blocks.GRINDSTONE);
		p.put(1,2,-5,Blocks.WATER_CAULDRON);
		p.workstation(-3,2,-2,Blocks.ANVIL);
		p.box(-3,4,-5,0,4,-5,Blocks.BIRCH_SLAB);
		p.hanging(1,5,-4);
		p.put(-2,3,-5,Blocks.LANTERN);
		p.workstation(2,1,-5,Blocks.BARREL);
		p.put(3,1,-5,Blocks.BOOKSHELF);
		p.put(4,1,-5,Blocks.BOOKSHELF);
		p.put(4,2,-5,Blocks.POTTED_CACTUS);

		var desk=p.at(-4,1,3);
		desk.box(-3,1,0,2,1,0,Blocks.BIRCH_PLANKS);
		desk.box(1,2,0,2,3,0,Blocks.BOOKSHELF);
		desk.workstation(0,3,0,Blocks.BIRCH_SHELF);
		desk.put(0,2,0,Blocks.LANTERN);
		desk.workstation(-2,2,0,Blocks.GRINDSTONE);
		desk.put(-3,2,0,Blocks.POTTED_AZURE_BLUET);
		desk.stair(-1,1,2,Blocks.DARK_OAK_STAIRS,SOUTH);
		p.put(0,0,0,Blocks.CHISELED_TUFF_BRICKS);
		p.put(0,0,-1,Blocks.DARK_PRISMARINE);
		p.put(-1,0,0,Blocks.MOSS_BLOCK);
		p.put(1,0,0,Blocks.CHISELED_QUARTZ_BLOCK);
		p.put(0,0,1,Blocks.OCHRE_FROGLIGHT);
		p.box(-1,0,2,1,0,2,BEAM);
		p.put(0,0,3,BRASS);
	}

	private static void stair(KingdomLot p) {
		p.box(3,6,-2,4,6,1,Blocks.AIR);
		for (int h=1;h<=6;h++) {
			int z=4-h;
			for (int u=3;u<=4;u++) {
				if (h>1) p.box(u,1,z,u,h-1,z,u==3?BEAM:Blocks.SPRUCE_PLANKS);
				p.stair(u,h,z,Blocks.DARK_OAK_STAIRS,NORTH);
			}
		}
		p.workstation(3,1,-2,Blocks.BARREL);
		p.workstation(4,1,-2,Blocks.BARREL);
		for (int z=-2;z<=1;z++) p.at(2,z,1).across(0,7,0,Blocks.SPRUCE_FENCE);
		p.box(2,7,2,4,7,2,BEAM);
		p.put(2,8,2,Blocks.LANTERN);
		p.put(2,7,-2,HONEY);
		p.put(2,8,-2,Blocks.DARK_OAK_SLAB);
	}

	private static void loft(KingdomLot p) {
		var bed=Blocks.BED.cyan().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,NORTH);
		p.c.state(-4,7,-3,bed.setValue(BlockStateProperties.BED_PART,BedPart.HEAD));
		p.c.state(-4,7,-2,bed.setValue(BlockStateProperties.BED_PART,BedPart.FOOT));
		p.put(-4,7,-1,Blocks.BIRCH_PLANKS);
		p.put(-4,8,-1,Blocks.POTTED_LILY_OF_THE_VALLEY);
		p.box(-4,7,0,-4,9,0,Blocks.BOOKSHELF);
		p.box(-4,7,1,-4,7,4,Blocks.BIRCH_PLANKS);
		p.box(-4,8,1,-4,9,1,Blocks.BOOKSHELF);
		p.put(-4,8,2,Blocks.LANTERN);
		p.at(-4,4,3).workstation(0,8,0,Blocks.BIRCH_SHELF);
		p.stair(-2,7,4,Blocks.SPRUCE_STAIRS,EAST);
		p.box(-1,7,5,1,7,5,Blocks.BIRCH_SLAB);
		p.put(3,7,5,Blocks.CARTOGRAPHY_TABLE);
		p.put(4,7,5,Blocks.BOOKSHELF);
		p.put(4,8,5,Blocks.POTTED_BLUE_ORCHID);
		for (int z=-1;z<=3;z++) {
			p.put(-1,7,z,z%2==0?Blocks.CARPET.cyan():Blocks.CARPET.lightBlue());
			p.put(0,7,z,Blocks.CARPET.white());
		}
	}

	private static void clock(KingdomLot p) {
		p.box(-1,7,-5,1,7,-5,INK);
		for (int s:SIDES) {
			p.box(s,8,-5,s,10,-5,Blocks.STRIPPED_DARK_OAK_WOOD);
			p.shutter(s,8,-4,Blocks.DARK_OAK_TRAPDOOR);
			p.shutter(s,9,-4,Blocks.DARK_OAK_TRAPDOOR);
			p.put(s,10,-4,Blocks.DARK_OAK_SLAB);
			p.corbel(s,11,-5,Blocks.DARK_OAK_STAIRS,s<0?EAST:WEST);
			p.put(s*2,7,-5,Blocks.BOOKSHELF);
			p.put(s*2,8,-5,s<0?Blocks.LANTERN:Blocks.FLOWER_POT);
		}
		p.box(0,8,-6,0,10,-6,BEAM);
		p.put(0,8,-5,Blocks.GOLD_BLOCK);
		p.put(0,9,-5,Blocks.IRON_CHAIN);
		p.put(0,10,-5,SEAL);
		p.put(0,11,-5,INK);
		p.put(0,12,-5,Blocks.DARK_OAK_SLAB);
	}
}
