package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** The weigh clerk keeps the western window. Wagons draw up opposite, clear of the grain road. */
final class UnionForegate {
	private static final Block POST=Blocks.DARK_OAK_LOG, BEAM=Blocks.SPRUCE_WOOD, OAK=Blocks.STRIPPED_OAK_WOOD;
	private static final Block CUT=Blocks.POLISHED_TUFF, STONE=Blocks.TUFF_BRICKS, WHITE=Blocks.POLISHED_CALCITE_BRICKS;
	private static final Block VERGE=Blocks.DARK_OAK_STAIRS, DECK=Blocks.SPRUCE_PLANKS;
	private static final Block STUD=Blocks.CHISELED_COPPER.waxed().exposed(), TILE=Blocks.CUT_COPPER.waxed().weathered();
	private static final Block PANE=Blocks.STAINED_GLASS.yellow(), LEAF=Blocks.AZALEA_LEAVES;
	private static final int[] SIDES={-1,1};

	private UnionForegate() {}

	static void paint(KingdomCanvas c) {
		if (c.near(-30,202,-17,221)) {
			yard(c,-1,202,221);
			office(new KingdomLot(c,-23,210,3));
		}
		if (c.near(17,208,30,233)) {
			yard(c,1,208,233);
			if (c.near(17,208,30,220)) stable(new KingdomLot(c,24,214,1));
			if (c.near(17,220,30,233)) wagon(new KingdomLot(c,22,225,0));
		}
	}

	private static void yard(KingdomCanvas c,int side,int start,int end) {
		for (int u=17;u<=30;u++) {
			int x=u*side;
			if (!c.near(x,start,x,end)) continue;
			for (int z=Math.max(start,c.minZ);z<=Math.min(end,c.minZ+15);z++) {
				int edge=Math.min(z-start,end-z);
				int seed=RealmLandscape.hash(x,z);
				boolean tread=side<0 ? Math.abs(z-210)<=1 || z>=211 && Math.abs(u-22)<=1
						: Math.abs(z-214)<=1 || u<20 && z<228 || z>=220 && (u==21 || u==23);
				if (!tread && (u==30 && edge<3 || edge==0 && (u<19 || u>27))) continue;
				int h=UnionCity.height(x,z,Math.hypot(x,z));
				if (h<0) c.box(x,h,z,x,-1,z,Blocks.DIRT);
				c.box(x,1,z,x,Math.max(h+1,1),z,Blocks.AIR);
				Block path=seed%4==0 ? Blocks.GRAVEL : seed%7==0 ? Blocks.ANDESITE : Blocks.PACKED_MUD;
				boolean turf=seed%3!=0 && (edge<=1 || u>=29 || u==17);
				c.put(x,0,z,tread ? path : turf ? Blocks.GRASS_BLOCK : Blocks.COARSE_DIRT);
				if (!tread && turf && (edge==0 || u==30) && seed%4==0)
					c.put(x,1,z,seed%12==0 ? Blocks.OXEYE_DAISY : Blocks.SHORT_GRASS);
			}
		}
	}

	private static void office(KingdomLot p) {
		p.box(-4,0,-4,4,0,4,CUT);
		p.box(-3,0,-3,3,0,3,DECK);
		p.box(-4,6,-4,4,6,4,DECK);
		for (int turn=0;turn<4;turn++) {
			var w=p.at(0,0,turn);
			w.box(-4,1,4,4,2,4,STONE);
			w.box(-4,3,4,4,5,4,WHITE);
			w.box(-4,6,4,4,6,4,BEAM);
			w.box(-4,7,4,4,9,4,WHITE);
			w.box(-4,10,4,4,10,4,BEAM);
			w.box(4,1,4,4,10,4,POST);
			w.put(4,2,4,CUT);
			w.put(4,7,4,STUD);
			w.box(-2,8,4,2,9,4,turn==0 || turn==1 ? Blocks.AIR : PANE);
			for (int s:SIDES) {
				w.box(s*3,7,4,s*3,9,4,POST);
				w.corbel(s*2,5,5,VERGE,s>0 ? Direction.EAST : Direction.WEST);
				w.put(s*2,6,5,OAK);
				w.put(s*2,7,5,Blocks.LANTERN);
			}
			if (turn<=1) {
				w.box(-1,1,4,1,4,4,Blocks.AIR);
				w.box(-2,5,5,2,5,5,POST);
				for (int s:SIDES) {
					w.box(2*s,1,5,2*s,4,5,POST);
					w.put(2*s,1,5,CUT);
					w.put(2*s,4,6,OAK);
					w.hanging(2*s,3,6);
				}
			} else {
				w.box(-1,3,4,1,4,4,PANE);
				w.box(-1,2,5,1,2,5,OAK);
				w.put(0,3,5,Blocks.POTTED_AZURE_BLUET);
			}
		}
		for (int s:SIDES) {
			p.box(-1,7,5*s,1,7,5*s,BEAM);
			for (int x=-1;x<=1;x++) p.across(x,8,5*s,Blocks.SPRUCE_FENCE);
			p.box(-2,10,5*s,2,10,5*s,BEAM);
			for (int x=-3;x<=3;x++) {
				int top=14-Math.abs(x);
				p.box(x,11,4*s,x,top,4*s,Math.abs(x)==2 ? POST : WHITE);
				p.put(x,top,5*s,BEAM);
			}
			p.put(0,12,4*s,PANE);
			p.put(0,11,5*s,STUD);
		}
		for (int z=-5;z<=5;z++) {
			for (int s:SIDES) for (int x=1;x<=5;x++) {
				int h=15-x;
				Block step=Math.abs(z)==5 ? VERGE : Blocks.CUT_COPPER_STAIRS.waxed().weathered();
				p.stair(s*x,h,z,step,s>0 ? Direction.WEST : Direction.EAST);
				if (x<5) p.put(s*x,h-1,z,Math.abs(z)==5 ? BEAM : TILE);
			}
			p.put(0,14,z,POST);
			p.put(0,15,z,Blocks.DEEPSLATE_TILE_SLAB);
		}
		p.box(0,15,-2,0,19,-2,Blocks.DARK_OAK_FENCE);
		p.put(0,20,-2,Blocks.LANTERN);
		p.box(1,17,-2,1,19,-2,Blocks.WOOL.white());
		p.box(2,17,-2,2,19,-2,Blocks.WOOL.cyan());
		p.box(3,17,-2,3,18,-2,Blocks.WOOL.blue());
		p.box(-2,1,-3,-2,6,-3,POST);
		var rung=Blocks.LADDER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.SOUTH);
		for (int y=1;y<=6;y++) p.state(-2,y,-2,rung);
		p.box(1,1,-2,1,1,2,OAK);
		p.put(1,1,1,Blocks.CARTOGRAPHY_TABLE);
		p.put(1,2,2,Blocks.LANTERN);
		p.workstation(1,1,-1,Blocks.LECTERN);
		p.stair(3,1,0,Blocks.SPRUCE_STAIRS,Direction.EAST);
		p.box(2,1,-3,3,2,-3,Blocks.BOOKSHELF);
		p.put(-3,1,2,Blocks.BARREL);
		p.put(-3,2,2,Blocks.FLOWER_POT);
		p.put(-3,1,1,Blocks.CRAFTING_TABLE);
		p.put(2,7,-2,Blocks.BARREL);
		p.workstation(2,8,-2,Blocks.BELL);
		p.box(1,7,2,2,7,2,OAK);
		p.put(2,8,2,Blocks.LANTERN);
		p.box(0,10,0,0,13,0,Blocks.IRON_CHAIN);
		p.hanging(0,9,0);
		p.box(-7,1,-4,-7,1,-2,LEAF);
		p.put(-7,2,-3,Blocks.FLOWERING_AZALEA_LEAVES);
		p.put(-8,1,-3,Blocks.BARREL);
		p.put(-8,2,-3,Blocks.LANTERN);
		p.box(-6,1,3,-6,1,5,Blocks.SPRUCE_SLAB);
		p.put(-6,1,2,Blocks.BARREL);
		p.put(-6,2,2,Blocks.POTTED_POPPY);
	}

	private static void stable(KingdomLot p) {
		p.box(-5,0,-4,5,0,3,Blocks.PACKED_MUD);
		p.box(-5,1,-4,5,2,-4,STONE);
		p.box(-5,3,-4,5,4,-4,DECK);
		for (int x:new int[]{-5,0,5}) {
			for (int z:new int[]{-4,3}) {
				p.box(x,1,z,x,5,z,POST);
				p.put(x,1,z,CUT);
				p.put(x,4,z,STUD);
			}
			p.box(x,5,-4,x,5,4,BEAM);
			p.corbel(x,4,2,VERGE,Direction.SOUTH);
			p.hanging(x,4,4);
		}
		for (int s:SIDES) {
			p.box(s*5,1,-3,s*5,1,2,CUT);
			for (int z=-3;z<=2;z++) p.at(s*5,z,1).across(0,2,0,Blocks.SPRUCE_FENCE);
			p.box(s*5,5,-3,s*5,5,2,BEAM);
			p.box(s*5,6,-2,s*5,6,1,OAK);
			p.box(s*5,7,-1,s*5,7,0,BEAM);
			p.box(s*5,8,-1,s*5,8,0,Blocks.SPRUCE_SLAB);
		}
		for (int x=-6;x<=6;x++) {
			p.box(x,5,3,x,5,3,BEAM);
			p.box(x,8,-1,x,8,0,POST);
			p.box(x,9,-1,x,9,0,Blocks.DARK_OAK_SLAB);
			for (int i=1;i<=4;i++) {
				Block roof=Math.abs(x)==6 ? VERGE : Blocks.SPRUCE_STAIRS;
				p.stair(x,9-i,i,roof,Direction.NORTH);
				p.stair(x,9-i,-1-i,roof,Direction.SOUTH);
				if (i<4) {
					p.put(x,8-i,i,DECK);
					p.put(x,8-i,-1-i,DECK);
				}
			}
		}
		p.box(-4,1,-3,-2,1,-2,Blocks.HAY_BLOCK);
		p.box(-4,2,-3,-3,2,-3,Blocks.HAY_BLOCK);
		p.put(-1,1,-3,Blocks.BARREL);
		p.put(-1,2,-3,Blocks.LANTERN);
		p.box(0,1,-3,0,1,0,OAK);
		p.put(0,2,0,Blocks.SPRUCE_FENCE);
		p.put(4,1,-2,Blocks.WATER_CAULDRON);
		p.put(3,1,-2,Blocks.WATER_CAULDRON);
		p.put(2,1,-2,Blocks.CRAFTING_TABLE);
		p.workstation(1,1,-2,Blocks.GRINDSTONE);
		p.box(2,4,-3,2,5,-3,Blocks.IRON_CHAIN);
		p.hanging(2,3,-3);
		p.put(-4,1,4,Blocks.BARREL);
		p.put(-4,2,4,Blocks.POTTED_FERN);
	}

	private static void wagon(KingdomLot p) {
		p.box(-1,2,-3,1,2,3,DECK);
		p.box(0,1,-3,0,1,5,POST);
		for (int s:SIDES) {
			p.box(s,3,-3,s,3,3,OAK);
			p.box(s,1,4,s,1,6,Blocks.SPRUCE_SLAB);
			for (int z:new int[]{-2,2}) {
				p.box(0,1,z,s*2,1,z,BEAM);
				p.state(s*2,2,z,Blocks.OAK_LOG.defaultBlockState()
						.setValue(BlockStateProperties.AXIS,Direction.Axis.X));
				p.put(s*2,3,z,Blocks.DARK_OAK_SLAB);
				p.stair(s*2,1,z+1,VERGE,Direction.NORTH);
				p.stair(s*2,1,z-1,VERGE,Direction.SOUTH);
				p.box(s,4,z,s,5,z,Blocks.OAK_FENCE);
			}
		}
		for (int z=-2;z<=2;z++) {
			var sail=Math.abs(z)==2 ? Blocks.WOOL.cyan() : Blocks.WOOL.white();
			p.put(0,6,z,sail);
			for (int s:SIDES) p.stair(s,6,z,Blocks.WOOL_STAIRS.white(),s>0 ? Direction.WEST : Direction.EAST);
		}
		p.box(0,3,-2,0,3,0,Blocks.HAY_BLOCK);
		p.put(0,4,-2,Blocks.HAY_BLOCK);
		p.put(0,3,1,Blocks.BARREL);
		p.put(0,3,2,Blocks.MELON);
		p.put(0,3,3,Blocks.PUMPKIN);
		p.put(-1,4,3,Blocks.LANTERN);
		p.put(4,1,-1,Blocks.COMPOSTER);
		p.box(5,1,-1,6,1,1,Blocks.HAY_BLOCK);
		p.put(6,2,0,Blocks.HAY_BLOCK);
		p.put(5,2,1,Blocks.BARREL);
		p.box(7,1,0,7,1,3,LEAF);
		p.put(7,2,1,Blocks.FLOWERING_AZALEA_LEAVES);
	}
}
