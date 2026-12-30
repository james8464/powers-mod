package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** The Violet ferryman's scriptorium. The street goes under the porch.
 * A flight above the paper store leads to the lookout. */
public final class VioletLodge {
	public static final BlockPos POST=com.powers.realm.WitnessLesson.POST;

	private static final Block LOG=Blocks.OAK_LOG,OAK=Blocks.OAK_PLANKS,RAIL=Blocks.BIRCH_FENCE;
	private static final Block PEG=Blocks.STRIPPED_BIRCH_WOOD,PALE=Blocks.BIRCH_PLANKS;
	private static final Block BEAM=Blocks.DARK_OAK_WOOD,TIE=Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block SILK=Blocks.STAINED_GLASS_PANE.purple(),TRIM=Blocks.BIRCH_STAIRS;
	private static final Block BOLT=Blocks.CHISELED_COPPER.waxed().exposed();
	private static final Block ROSE=Blocks.CHERRY_PLANKS,BRACE=Blocks.DARK_OAK_STAIRS;
	private static final Block COBBLE=Blocks.COBBLESTONE,ASH=Blocks.POLISHED_ANDESITE;
	private static final int[] SIDES={-1,1};

	private VioletLodge() {}

	static void paint(KingdomCanvas hub,int x,int z) {
		var plot=new KingdomCanvas(hub.index,hub.minX-x,hub.minZ-z,(u,y,v,s)->hub.state(x+u,y,z+v,s));
		var p=new KingdomLot(plot,0,0,0);
		if (p.near(-7,-7,6,7)) {
			frame(p);
			gardenSide(p);
			stair(p);
			scriptRoom(p);
			loft(p);
			roof(p);
			hearth(p);
		}
		if (p.near(-7,4,5,10)) balcony(p);
	}

	private static void frame(KingdomLot p) {
		p.box(-6,1,-6,5,1,5,Blocks.AIR);
		p.box(-5,0,-5,3,0,5,Blocks.POLISHED_TUFF);
		p.box(-4,0,-4,2,0,4,Blocks.SPRUCE_PLANKS);
		p.box(-5,5,-5,3,5,5,BEAM);
		p.box(-4,5,-4,2,5,4,OAK);
		for (int s:SIDES) {
			int z=s*5;
			p.box(-5,1,z,3,4,z,OAK);
			p.box(-5,6,z,3,9,z,Blocks.STRIPPED_OAK_WOOD);
			p.box(-5,1,z,3,1,z,Blocks.STONE_BRICKS);
			p.box(-5,10,z,3,10,z,BEAM);
			int x=s<0?-5:3;
			p.box(x,1,-5,x,1,5,COBBLE);
			p.box(x,2,-5,x,4,5,OAK);
			p.box(x,6,-5,x,9,5,OAK);
			p.box(x,10,-5,x,10,5,BEAM);
		}
		for (int z:new int[]{-5,5}) for (int x:new int[]{-5,3}) {
			p.box(x,1,z,x,10,z,LOG);
			p.put(x,1,z,Blocks.CHISELED_STONE_BRICKS);
			p.put(x,5,z,BEAM);
		}
		p.box(-1,1,5,1,3,5,Blocks.AIR);
		p.box(-2,4,5,2,4,5,TIE);
		p.box(-1,6,5,1,8,5,Blocks.AIR);
		p.box(-2,9,5,2,9,5,BEAM);
		for (int s:SIDES) {
			p.box(2*s,1,5,2*s,4,5,BEAM);
			p.box(2*s,6,5,2*s,9,5,LOG);
			p.put(2*s,4,5,BOLT);
			p.corbel(s,8,5,TRIM,s<0?WEST:EAST);
		}
		for (int x=-4;x<=-3;x++) {
			p.across(x,2,5,Blocks.GLASS_PANE);
			p.across(x,3,5,SILK);
			p.across(x,7,5,Blocks.GLASS_PANE);
			p.across(x,8,5,Blocks.GLASS_PANE);
		}
		// Both the ground-floor chart desk and the bed face the grove.
		for (int x=-4;x<=2;x++) {
			p.across(x,7,-5,Blocks.GLASS_PANE);
			p.across(x,8,-5,Blocks.GLASS_PANE);
			p.across(x,9,-5,x==-4 || x==2 ? SILK : Blocks.GLASS_PANE);
			p.corbel(x,6,-6,Blocks.OAK_STAIRS,SOUTH);
			if (x>=-3 && x<=1) {
				p.across(x,2,-5,Blocks.GLASS_PANE);
				p.across(x,3,-5,SILK);
			}
		}
		for (int s:SIDES) {
			int x=-1+s*4;
			p.box(x,1,-6,x,9,-6,TIE);
			p.put(x,1,-6,ASH);
			p.put(x,5,-6,BOLT);
			p.corbel(x-s,9,-6,BRACE,s<0?WEST:EAST);
		}
		var side=p.at(-5,-2,1);
		for (int i=-1;i<=1;i++) {
			side.across(i,7,0,Blocks.GLASS_PANE);
			side.across(i,8,0,SILK);
			side.corbel(i,6,1,TRIM,NORTH);
		}
	}

	// Keep the shutters folded against the jambs to preserve the view from bed.
	private static void gardenSide(KingdomLot p) {
		var back=p.at(-1,-5,2);
		for (int s:SIDES) {
			int u=3*s;
			for (int h=2;h<=3;h++) back.shutter(u,h,1,Blocks.SPRUCE_TRAPDOOR);
			var fold=back.at(4*s,1,s<0?3:1);
			for (int h=7;h<=8;h++) fold.shutter(0,h,1,Blocks.OAK_TRAPDOOR);
			back.corbel(u,4,1,BRACE,s<0?WEST:EAST);
			back.put(u,1,1,Blocks.MOSSY_STONE_BRICKS);
			back.put(2*s,5,1,TIE);
			back.corbel(2*s,4,1,Blocks.OAK_STAIRS,s<0?WEST:EAST);
		}
		back.box(-2,1,1,2,1,1,Blocks.ROOTED_DIRT);
		for (int u=-2;u<=2;u++) back.shutter(u,1,2,Blocks.SPRUCE_TRAPDOOR);
		back.put(-2,2,1,Blocks.WHITE_TULIP);
		back.put(-1,2,1,Blocks.FERN);
		back.put(1,2,1,Blocks.ALLIUM);
		back.put(2,2,1,Blocks.AZURE_BLUET);
		back.box(-1,5,1,1,5,1,BEAM);
		back.hanging(0,4,1);

		// Split oak tucked under a lean-to beside the flue.
		var side=p.at(-5,-2,1);
		for (int z:new int[]{-2,2}) {
			side.box(z,1,1,z,5,1,LOG);
			side.put(z,1,1,Blocks.POLISHED_TUFF);
			side.corbel(z,5,2,BRACE,NORTH);
			side.corbel(z,8,1,BRACE,z<0?WEST:EAST);
		}
		side.box(-2,6,2,2,6,2,Blocks.SPRUCE_SLAB);
		side.box(-1,5,1,1,5,1,BEAM);
		side.hanging(0,4,1);
		for (int u:new int[]{-1,1}) {
			side.shutter(u,3,1,Blocks.SPRUCE_TRAPDOOR);
			side.corbel(u,4,1,Blocks.OAK_STAIRS,u<0?WEST:EAST);
		}
		for (int y=1;y<=3;y++) {
			var log=y==2 ? Blocks.STRIPPED_OAK_LOG:LOG;
			p.c.state(-6,y,1,log.defaultBlockState().setValue(BlockStateProperties.AXIS,Direction.Axis.X));
		}
		side.stair(3,4,1,Blocks.SPRUCE_STAIRS,NORTH);
	}

	private static void scriptRoom(KingdomLot p) {
		// Retain both reading desks, the cherry counter, ink flower and
		// paper store of the ferry scribe. Leave the west chair by the fire.
		p.box(-4,1,-4,-4,3,1,Blocks.BOOKSHELF);
		p.box(-4,4,-4,-4,4,1,TIE);
		p.box(-3,1,1,-1,1,1,ROSE);
		p.put(-3,2,1,Blocks.LANTERN);
		p.workstation(-1,1,1,FerryTrades.bench(6));
		p.box(-3,1,-4,1,1,-4,TIE);
		p.workstation(-2,1,-4,Blocks.CARTOGRAPHY_TABLE);
		p.put(-3,2,-4,Blocks.FLOWER_POT);
		p.workstation(0,1,-4,FerryTrades.bench(6));
		p.workstation(1,1,-4,Blocks.CHEST);
		p.stair(-2,1,-2,Blocks.OAK_STAIRS,SOUTH);
		p.box(2,1,-3,2,1,1,Blocks.BARREL);
		p.box(3,1,-2,3,1,1,Blocks.BARREL);
		p.put(3,2,0,FerryTrades.good(6));
		p.put(2,2,-3,Blocks.LANTERN);
		p.box(2,3,-2,3,3,-2,Blocks.BOOKSHELF);
		p.workstation(2,3,-1,Blocks.CHERRY_SHELF);
		p.box(0,1,1,0,1,4,Blocks.CARPET.purple());
		p.box(-1,1,3,-1,1,4,Blocks.CARPET.white());
		p.stair(-3,1,4,Blocks.OAK_STAIRS,SOUTH);
		p.box(-3,4,-2,2,4,-2,BEAM);
		p.box(-3,4,2,2,4,2,BEAM);
		p.hanging(-1,3,-2);
		p.hanging(1,3,2);
		p.corbel(-3,3,2,BRACE,WEST);
	}

	private static void loft(KingdomLot p) {
		var blanket=Blocks.BED.orange().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,NORTH);
		p.c.state(-1,6,-4,blanket.setValue(BlockStateProperties.BED_PART,BedPart.HEAD));
		p.c.state(-1,6,-3,blanket.setValue(BlockStateProperties.BED_PART,BedPart.FOOT));
		for (int s:SIDES) {
			int x=s-1;
			p.put(x,6,-4,TIE);
			p.put(x,7,-4,Blocks.POTTED_ORANGE_TULIP);
			p.put(-1+3*s,6,-4,PEG);
			p.put(-1+3*s,7,-4,Blocks.LANTERN);
		}
		p.box(-4,6,-1,-4,7,0,Blocks.BOOKSHELF);
		p.box(-4,8,-1,-4,8,0,Blocks.SPRUCE_SLAB);
		p.box(-2,6,0,-1,6,2,Blocks.CARPET.purple());
		p.put(-2,6,2,Blocks.CARPET.white());
		p.put(-3,6,4,OAK);
		p.put(-3,7,4,Blocks.POTTED_AZALEA);
		p.stair(2,6,2,Blocks.OAK_STAIRS,EAST);
		p.box(-4,10,-4,2,10,4,Blocks.SPRUCE_PLANKS);
		p.box(-3,10,-3,1,10,3,PALE);
		for (int z:new int[]{-3,1,4}) {
			p.box(-4,9,z,2,9,z,BEAM);
			p.corbel(-4,8,z,BRACE,WEST);
			p.corbel(2,8,z,BRACE,EAST);
		}
		p.put(-1,9,1,BOLT);
		p.hanging(-1,8,1);
	}

	// The stair wing sits under the low east pitch, against the old oak.
	private static void stair(KingdomLot p) {
		p.box(3,0,-3,5,0,5,Blocks.POLISHED_TUFF);
		p.box(3,0,2,4,0,4,OAK);
		p.box(3,1,-2,3,4,4,Blocks.AIR);
		p.box(3,6,-2,3,8,-2,Blocks.AIR);
		p.box(3,6,-1,3,9,4,Blocks.AIR);
		p.box(3,5,-2,4,5,-2,TIE);
		p.box(5,1,-3,5,8,5,OAK);
		p.box(4,1,-3,4,8,-3,TIE);
		p.box(4,1,5,4,8,5,BEAM);
		p.box(5,1,-3,5,1,5,COBBLE);
		for (int z:new int[]{-3,1,5}) p.box(5,1,z,5,8,z,LOG);
		var side=p.at(5,0,3);
		for (int z:new int[]{-1,0,2,3}) {
			for (int y=4;y<=7;y++) side.across(-z,y,0,y==7?SILK:Blocks.GLASS_PANE);
			p.corbel(6,3,z,TRIM,WEST);
		}
		for (int i=0;i<5;i++) {
			int z=3-i;
			if (i>0) p.box(4,1,z,4,i,z,i<3?TIE:Blocks.BOOKSHELF);
			p.stair(4,i+1,z,Blocks.OAK_STAIRS,NORTH);
		}
		p.put(4,5,4,BEAM);
		var rail=p.at(3,0,1);
		rail.put(-1,6,0,PEG);
		rail.put(4,6,0,PEG);
		for (int z=0;z<=3;z++) rail.across(z,6,0,RAIL);
		p.put(3,7,4,Blocks.LANTERN);
	}

	// A steep cobbled crown, one heavy verge and a low fold over the
	// eastern stair. Cut the last two courses back where the oak leans in.
	private static final int[] PITCH={18,17,15,13,11,10,9};

	private static void roof(KingdomLot p) {
		for (int z=-6;z<=6;z++) {
			boolean end=Math.abs(z)==6;
			for (int u=-6;u<=6;u++) {
				if (u==6 && z<=-3) continue;
				int x=u-1,d=Math.abs(u),y=u==5 && z<=-3?9:PITCH[d];
				int low=d==6 || y==9 ? y-1:PITCH[d+1];
				if (Math.abs(z)==5 && d<=3) p.box(x,11,z,x,y-1,z,d==0?BEAM:PALE);
				p.box(x,low,z,x,y-1,z,end || d==6 ? BEAM:COBBLE);
				if (u==0) {
					p.put(x,y,z,end?BOLT:Blocks.DEEPSLATE_BRICKS);
					p.put(x,y+1,z,end?Blocks.DARK_OAK_SLAB:Blocks.DEEPSLATE_BRICK_SLAB);
					continue;
				}
				boolean lichen=u<0 && d>=4 && z>0 && z<=3 || u==5 && z>=-2 && z<=1;
				boolean repair=u>0 && d>=2 && d<=4 && z>=3 && z+d<=8;
				Block tile=end?BRACE:lichen?Blocks.MOSSY_COBBLESTONE_STAIRS
						:repair?Blocks.STONE_BRICK_STAIRS:Blocks.COBBLESTONE_STAIRS;
				p.stair(x,y,z,tile,u>0?WEST:EAST);
			}
		}
		for (int z=-3;z<=5;z++) {
			p.stair(6,8,z,z==5 || z==-3 ? BRACE:Blocks.COBBLESTONE_STAIRS,WEST);
			if (z==5 || z==1 || z==-3) p.corbel(6,7,z,BRACE,WEST);
		}
		p.put(4,8,-3,BEAM);
		gable(p.at(-1,5,0),true);
		gable(p.at(-1,-5,2),false);
		inkWindow(p.at(-6,-2,1));
		// Glazed lights in two treads of the east pitch.
		for (int x=1;x<=2;x++) {
			int y=PITCH[x+1];
			for (int z=-1;z<=2;z++) {
				boolean edge=z==-1 || z==2;
				p.stair(x,y,z,edge?BRACE:Blocks.CUT_COPPER_STAIRS.waxed().exposed(),WEST);
				p.put(x,y-1,z,edge?TIE:Blocks.STAINED_GLASS.purple());
				if (!edge) p.put(x-1,y-1,z,Blocks.PEARLESCENT_FROGLIGHT);
			}
		}
	}

	private static void gable(KingdomLot p,boolean front) {
		p.box(-4,10,1,4,10,1,BEAM);
		p.box(-2,11,0,2,14,0,TIE);
		p.box(-1,12,-1,1,14,-1,Blocks.PEARLESCENT_FROGLIGHT);
		for (int s:SIDES) {
			p.box(s,12,0,s,14,0,Blocks.STAINED_GLASS.purple());
			p.box(s*2,11,1,s*2,13,1,LOG);
			p.put(s*2,10,1,BOLT);
			p.put(s*3,11,1,BEAM);
			p.corbel(s,14,1,TRIM,s<0?WEST:EAST);
			p.stair(s*2,11,2,Blocks.OAK_STAIRS,NORTH);
			p.corbel(s*4,9,1,BRACE,NORTH);
		}
		p.box(-1,11,1,1,11,1,front?ROSE:OAK);
		p.box(0,12,1,0,16,1,BEAM);
		p.put(0,15,1,BOLT);
		p.put(0,17,2,Blocks.STRIPPED_OAK_WOOD);
		p.put(0,18,2,Blocks.OAK_SLAB);
	}

	private static void inkWindow(KingdomLot p) {
		p.box(-2,11,-1,2,12,0,BEAM);
		p.box(-1,13,-1,1,14,0,Blocks.STRIPPED_OAK_WOOD);
		p.box(-1,11,-1,1,12,-1,Blocks.OCHRE_FROGLIGHT);
		for (int x=-1;x<=1;x++) {
			p.across(x,11,0,Blocks.GLASS_PANE);
			p.across(x,12,0,SILK);
			p.corbel(x,10,1,Blocks.OAK_STAIRS,NORTH);
		}
		for (int s:SIDES) {
			p.put(2*s,11,1,TIE);
			p.put(s,13,1,LOG);
			for (int v=-1;v<=1;v++) {
				p.stair(s,14,v,v==1?BRACE:Blocks.COBBLESTONE_STAIRS,s<0?EAST:WEST);
				p.stair(s*2,12,v,v==1?BRACE:Blocks.COBBLESTONE_STAIRS,s<0?EAST:WEST);
			}
		}
		p.box(0,13,1,0,14,1,BEAM);
		p.box(0,15,-2,0,15,1,Blocks.DEEPSLATE_BRICKS);
		p.box(0,16,-2,0,16,1,Blocks.DEEPSLATE_BRICK_SLAB);
		p.put(0,13,1,BOLT);
	}

	private static void hearth(KingdomLot p) {
		p.box(-6,1,2,-4,15,4,COBBLE);
		p.box(-6,1,2,-4,1,4,Blocks.POLISHED_TUFF);
		p.box(-6,5,2,-4,5,4,Blocks.POLISHED_TUFF);
		p.box(-6,10,2,-4,10,4,Blocks.MOSSY_COBBLESTONE);
		p.box(-6,14,2,-4,14,4,Blocks.DEEPSLATE_BRICKS);
		for (int z=2;z<=4;z++) {
			p.stair(-7,1,z,z==2?Blocks.MOSSY_COBBLESTONE_STAIRS:Blocks.COBBLESTONE_STAIRS,EAST);
			p.put(-6,2,z,z==4?Blocks.ANDESITE:Blocks.MOSSY_COBBLESTONE);
			p.put(-6,3,z,z==3?Blocks.CHISELED_STONE_BRICKS:Blocks.ANDESITE);
			p.put(-6,6,z,z==3?ASH:Blocks.ANDESITE);
			p.corbel(-7,5,z,Blocks.COBBLESTONE_STAIRS,EAST);
		}
		for (int z:new int[]{2,4}) {
			p.put(-6,12,z,Blocks.ANDESITE);
			p.put(-6,13,z,Blocks.COBBLESTONE_WALL);
			p.put(-4,13,z,Blocks.COBBLESTONE_WALL);
		}
		p.put(-6,7,2,Blocks.MOSSY_COBBLESTONE);
		p.put(-6,11,4,Blocks.MOSSY_COBBLESTONE);
		p.put(-5,0,3,Blocks.HAY_BLOCK);
		p.c.state(-5,1,3,Blocks.CAMPFIRE.defaultBlockState()
				.setValue(BlockStateProperties.LIT,true).setValue(BlockStateProperties.SIGNAL_FIRE,true));
		p.at(-4,3,1).across(0,1,0,Blocks.IRON_BARS);
		p.put(-4,2,3,Blocks.AIR);
		p.put(-4,3,3,Blocks.CHISELED_STONE_BRICKS);
		p.box(-3,3,2,-3,3,4,Blocks.POLISHED_ANDESITE_SLAB);
		p.box(-4,7,2,-4,7,4,Blocks.ANDESITE);
		p.put(-4,7,3,BOLT);
		p.box(-5,2,3,-5,15,3,Blocks.AIR);
		for (int x:new int[]{-6,-4}) for (int z:new int[]{2,4}) p.put(x,16,z,Blocks.COBBLESTONE_WALL);
		p.box(-6,17,2,-4,17,4,Blocks.DEEPSLATE_BRICK_SLAB);
		p.put(-5,17,3,Blocks.AIR);

		// A narrow herb bed sits below the scribe's western casement.
		p.box(-6,1,-3,-6,1,-1,Blocks.ROOTED_DIRT);
		p.put(-6,2,-3,Blocks.ALLIUM);
		p.put(-6,2,-2,Blocks.FERN);
		p.put(-6,2,-1,Blocks.WHITE_TULIP);
		for (int z=-3;z<=-1;z++) p.at(-6,z,1).shutter(0,1,1,Blocks.SPRUCE_TRAPDOOR);
	}

	private static void balcony(KingdomLot p) {
		p.box(-1,0,5,1,0,9,Blocks.PACKED_MUD);
		// The two full-length joists have their feet on the cottage side
		// of the road. Leave three clear blocks over both wheel tracks.
		p.box(-6,1,7,5,3,9,Blocks.AIR);
		p.box(-6,1,10,5,1,10,Blocks.AIR);
		p.box(-4,5,6,4,5,9,BEAM);
		p.box(-3,5,6,3,5,8,OAK);
		p.box(-1,5,6,1,5,8,ROSE);
		var joist=Blocks.DARK_OAK_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS,Direction.Axis.Z);
		for (int s:SIDES) {
			int x=s*3;
			p.put(x,0,6,Blocks.POLISHED_TUFF);
			p.put(x,1,6,Blocks.CHISELED_STONE_BRICKS);
			p.box(x,2,6,x,3,6,LOG);
			p.stair(x-s,1,6,Blocks.STONE_BRICK_STAIRS,s<0?WEST:EAST);
			p.corbel(x-s,3,6,BRACE,s<0?WEST:EAST);
			p.put(x,4,6,BOLT);
			for (int z=7;z<=9;z++) p.c.state(x,4,z,joist);
			p.corbel(x,4,10,BRACE,NORTH);
			p.corbel(x+s,4,9,BRACE,s<0?EAST:WEST);
			p.corbel(x-s,4,9,BRACE,s<0?WEST:EAST);
			p.hanging(s,4,8);
			p.put(4*s,6,6,PEG);
			p.put(4*s,7,6,Blocks.BIRCH_SLAB);
			p.put(4*s,6,9,PEG);
			p.put(4*s,7,9,Blocks.BIRCH_SLAB);
			var side=p.at(4*s,7,1);
			for (int i=0;i<=1;i++) side.across(i,6,0,RAIL);
			p.corbel(x+s,5,10,TRIM,NORTH);
			p.put(x,5,10,TIE);
			p.corbel(x-s,5,10,TRIM,NORTH);
			p.put(2*s,6,9,s<0?PEG:BOLT);
			p.put(2*s,7,9,Blocks.LANTERN);
			p.across(3*s,6,9,RAIL);
		}
		for (int x=-1;x<=1;x++) p.across(x,6,9,RAIL);
		p.box(-2,4,6,2,4,6,BEAM);
		for (int x=-1;x<=1;x++) p.shutter(x,5,10,Blocks.BIRCH_TRAPDOOR);
		// Overhanging orchard boxes balance the balcony's open centre.
		p.box(-5,5,6,-5,5,8,TIE);
		p.box(-5,6,6,-5,6,8,Blocks.ROOTED_DIRT);
		p.box(-5,7,6,-5,8,6,Blocks.CHERRY_LOG);
		p.box(-6,9,6,-4,9,6,Blocks.CHERRY_LEAVES);
		p.box(-5,9,7,-4,9,7,Blocks.CHERRY_LEAVES);
		p.put(-6,8,6,Blocks.CHERRY_LEAVES);
		p.put(-5,8,7,Blocks.CHERRY_LEAVES);
		p.put(-5,7,8,Blocks.ALLIUM);
		p.put(-5,7,7,Blocks.FERN);
		for (int z=6;z<=8;z++) p.at(-5,z,1).shutter(0,6,1,Blocks.BIRCH_TRAPDOOR);
		p.put(-5,1,6,Blocks.AZALEA_LEAVES);
		p.put(-5,2,6,Blocks.FLOWERING_AZALEA_LEAVES);
		p.put(-4,1,6,Blocks.MOSS_BLOCK);
		p.put(-4,2,6,Blocks.ALLIUM);
		p.put(4,1,6,Blocks.OAK_LEAVES);
		p.put(5,0,6,Blocks.MOSS_BLOCK);
		p.put(5,1,6,Blocks.FLOWERING_AZALEA);
	}
}
