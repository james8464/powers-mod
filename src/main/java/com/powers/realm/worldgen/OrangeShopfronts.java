package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Timberwork overlooking the south bank of the white road. */
final class OrangeShopfronts {
	private OrangeShopfronts() {}

	private static final int[] SIDES={-1,1};
	private static final Block PLASTER=Blocks.SMOOTH_QUARTZ;
	private static final Block OAK=Blocks.STRIPPED_DARK_OAK_WOOD;
	private static final Block RED=Blocks.STRIPPED_ACACIA_WOOD;
	private static final Block CAP=Blocks.CUT_COPPER.waxed().unaffected();
	private static final Block STONE=Blocks.POLISHED_ANDESITE;
	private static final Block VERDIGRIS=Blocks.CUT_COPPER_STAIRS.waxed().weathered();

	// Projecting brick verge, copper ridge ends and a lighter band of fired tile toward the crown.
	static void gable(KingdomLot p,int centre,int radius,int front,int eaves) {
		for (int u=-radius-1;u<=radius+1;u++) {
			int x=centre+u,top=eaves+radius+2-Math.abs(u);
			if (Math.abs(u)<=radius) for (int z:new int[]{-11,front}) {
				p.box(x,eaves+1,z,x,top-1,z,PLASTER);
				p.put(x,top-1,z,RED);
			}
			for (int z=-12;z<=front+1;z++) {
				boolean rim=z==-12 || z==front+1;
				p.put(x,top-1,z,rim?OAK:RED);
				if (rim && u!=0 && Math.abs(u)<=radius)
					p.corbel(x,top-2,z,Blocks.DARK_OAK_STAIRS,u<0?Direction.WEST:Direction.EAST);
				if (u==0) {
					p.put(x,top,z,rim?CAP:Blocks.BRICKS);
					p.put(x,top+1,z,Blocks.BRICK_SLAB);
				} else {
					Block tile=rim || Math.abs(u)>radius ? Blocks.BRICK_STAIRS :
							Math.abs(u)==radius ? Blocks.ACACIA_STAIRS : Blocks.SMOOTH_RED_SANDSTONE_STAIRS;
					p.stair(x,top,z,tile,u<0?Direction.EAST:Direction.WEST);
				}
			}
		}
	}

	// Deep sill, paired narrow lights and orange eyebrow, seen from both sides of the glass.
	static void bay(KingdomLot p,int centre,int face,Block transom) {
		p.box(centre-1,1,face+1,centre+1,1,face+1,Blocks.POLISHED_ANDESITE_SLAB);
		p.box(centre,2,face,centre,4,face,OAK);
		for (int s:SIDES) {
			int x=centre+s,post=centre+2*s;
			p.box(post,2,face,post,4,face,OAK);
			for (int y=2;y<=4;y++) p.across(x,y,face,y==4?transom:Blocks.GLASS_PANE);
			p.put(post,1,face+1,STONE);
			p.shutter(post,2,face+1,Blocks.SPRUCE_TRAPDOOR);
			p.shutter(post,3,face+1,Blocks.SPRUCE_TRAPDOOR);
			p.corbel(post,4,face+1,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
			p.corbel(x,5,face+1,Blocks.ACACIA_STAIRS,Direction.NORTH);
		}
		p.put(centre,5,face+1,RED);
	}

	static void citrus(KingdomLot p) {
		p.box(-5,5,0,5,5,0,OAK);
		for (int s:SIDES) {
			bay(p,3*s,-1,Blocks.STAINED_GLASS_PANE.yellow());
			p.put(3*s,1,0,Blocks.CUT_RED_SANDSTONE);
			p.put(3*s,2,0,s<0?Blocks.POTTED_ORANGE_TULIP:Blocks.POTTED_OXEYE_DAISY);
			p.put(s,1,0,STONE);
			p.box(s,2,0,s,4,0,OAK);
			p.corbel(2*s,6,0,Blocks.SPRUCE_STAIRS,s<0?Direction.WEST:Direction.EAST);
			p.put(4*s,6,0,RED);
			// The two low roofs meet a small outside potting deck below the amber fanlight.
			p.box(6*s,0,-1,9*s,0,0,Blocks.SPRUCE_PLANKS);
			p.box(6*s,1,-1,8*s,1,-1,Blocks.DARK_OAK_PLANKS);
			p.put(6*s,2,-1,s<0?Blocks.POTTED_FERN:Blocks.POTTED_ORANGE_TULIP);
			p.put(8*s,2,-1,s<0?Blocks.POTTED_DANDELION:Blocks.POTTED_AZALEA);
			p.put(9*s,1,-1,STONE);
			p.box(9*s,2,-1,9*s,3,-1,OAK);
			p.corbel(8*s,4,-1,Blocks.DARK_OAK_STAIRS,s<0?Direction.WEST:Direction.EAST);
			p.put(9*s,1,0,Blocks.AZALEA_LEAVES);
			p.put(9*s,2,0,Blocks.FLOWERING_AZALEA_LEAVES);
			p.box(9*s,2,-10,9*s,4,-10,OAK);
		}
		p.put(0,4,0,Blocks.OCHRE_FROGLIGHT);
		p.put(0,5,0,CAP);
		p.put(0,9,0,Blocks.CHISELED_COPPER.waxed().exposed());
		p.put(0,10,0,OAK);

		// Cut an actual opening through the ridge. The roof lantern lights the kitchen by day.
		p.box(-1,10,-7,1,13,-5,Blocks.AIR);
		for (int i=-2;i<=2;i++) {
			for (int s:SIDES) {
				Block edge=Math.abs(i)==2?OAK:Blocks.STAINED_GLASS.yellow();
				p.box(2*s,10,i-6,2*s,12,i-6,edge);
				p.box(i,11,2*s-6,i,12,2*s-6,edge);
				p.stair(i,13,2*s-6,VERDIGRIS,s<0?Direction.SOUTH:Direction.NORTH);
				if (Math.abs(i)<2) p.stair(2*s,13,i-6,VERDIGRIS,s<0?Direction.EAST:Direction.WEST);
			}
		}
		p.box(-1,13,-7,1,13,-5,Blocks.GLASS);
		for (int s:SIDES) {
			p.stair(s,14,-6,VERDIGRIS,s<0?Direction.EAST:Direction.WEST);
			p.stair(0,14,s-6,VERDIGRIS,s<0?Direction.SOUTH:Direction.NORTH);
			p.put(1,14,s-6,Blocks.CUT_COPPER_SLAB.waxed().weathered());
			p.put(-1,14,s-6,Blocks.CUT_COPPER_SLAB.waxed().weathered());
		}
		p.put(0,14,-6,CAP);
		p.put(0,15,-6,Blocks.CUT_COPPER_SLAB.waxed().unaffected());
	}

	static void dispensary(KingdomLot p) {
		Block mint=Blocks.STAINED_GLASS_PANE.lime();
		bay(p,5,-1,mint);
		for (int h:new int[]{2,8}) {
			for (int x=-7;x<=-3;x++) {
				if (x==-5) p.box(x,h,-1,x,h+2,-1,OAK);
				else for (int y=h;y<h+3;y++) p.across(x,y,-1,y==h?Blocks.GLASS_PANE:mint);
				p.put(x,h-1,0,Blocks.POLISHED_ANDESITE_SLAB);
				p.corbel(x,h+3,0,Blocks.ACACIA_STAIRS,Direction.NORTH);
			}
			for (int x:new int[]{-8,-2}) {
				p.put(x,h-1,0,h==2?STONE:CAP);
				p.box(x,h,0,x,h+2,0,RED);
				p.corbel(x,h+3,0,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
				p.box(x,h,-1,x,h+2,-1,OAK);
			}
			p.put(-5,h-1,0,OAK);
			p.put(-5,h,0,h==2?Blocks.POTTED_FERN:Blocks.POTTED_FLOWERING_AZALEA);
			p.put(-5,h+3,0,OAK);
		}
		p.box(-6,12,-1,-4,13,-1,Blocks.STAINED_GLASS.lime());
		p.put(-5,13,-1,Blocks.VERDANT_FROGLIGHT);
		p.put(-5,14,-1,Blocks.STAINED_GLASS.lime());
		for (int x:new int[]{-7,-3}) {
			p.box(x,12,0,x,13,0,OAK);
			p.put(x,12,0,Blocks.CHISELED_COPPER.waxed().weathered());
		}
		p.put(-5,12,0,Blocks.CUT_COPPER_SLAB.waxed().weathered());
		p.put(-5,15,0,RED);
		// A small cross-gable above the reading desk throws daylight across the stair rail.
		p.box(3,11,-5,5,13,-4,Blocks.AIR);
		p.box(4,14,-5,4,14,-4,OAK);
		for (int x=2;x<=6;x++) {
			int y=16-Math.abs(x-4);
			p.box(x,12,-3,x,y-1,-3,OAK);
			if (x>2 && x<6) p.box(x,13,-3,x,y-2,-3,Blocks.STAINED_GLASS.lime());
			for (int z=-5;z<=-2;z++) {
				if (x==4) {
					p.put(x,y-1,z,RED);
					p.put(x,y,z,Blocks.CUT_COPPER_SLAB.waxed().weathered());
				} else {
					p.put(x,y-1,z,z==-2?OAK:RED);
					p.stair(x,y,z,VERDIGRIS,x<4?Direction.EAST:Direction.WEST);
				}
			}
		}
		p.put(4,13,-3,Blocks.GLASS);
		p.box(-1,2,0,-1,5,0,OAK);
		p.put(-1,1,0,STONE);
		p.put(0,5,0,RED);
		p.hanging(0,4,0);
		p.box(2,5,0,3,5,0,OAK);
		p.box(7,5,0,8,5,0,OAK);
		p.corbel(2,4,0,Blocks.SPRUCE_STAIRS,Direction.WEST);
		p.corbel(8,4,0,Blocks.SPRUCE_STAIRS,Direction.EAST);
	}

	static void canopy(KingdomLot p) {
		// The roof of the reading porch is glazed between the front and back beams.
		for (int x=1;x<=9;x++) {
			boolean end=x==1 || x==9;
			p.put(x,10,0,end?OAK:RED);
			p.put(x,11,-1,end?OAK:Blocks.GLASS);
			p.put(x,11,-2,OAK);
			p.stair(x,11,0,Blocks.ACACIA_STAIRS,Direction.NORTH);
			p.stair(x,12,-2,Blocks.SMOOTH_RED_SANDSTONE_STAIRS,Direction.NORTH);
		}
		p.put(4,12,-2,CAP);
		for (int x:new int[]{1,9}) {
			p.box(x,8,0,x,9,0,OAK);
			p.box(x,10,-2,x,10,-1,Blocks.SPRUCE_PLANKS);
			p.put(x,1,0,STONE);
			p.put(x,5,0,OAK);
		}
		p.hanging(2,9,0);
		p.box(7,9,0,8,9,0,Blocks.AZALEA_LEAVES);
		p.put(8,8,0,Blocks.FLOWERING_AZALEA_LEAVES);
		p.put(7,7,0,CAP);
		p.put(7,8,0,Blocks.POTTED_ALLIUM);
		p.put(3,7,0,Blocks.MOSS_BLOCK);
		p.put(3,8,0,Blocks.LILY_OF_THE_VALLEY);
	}

	static void bakery(KingdomLot p) {
		// An open shelf below the dining windows, with orange tiles over the flower trough.
		p.box(4,0,0,8,0,0,Blocks.SPRUCE_PLANKS);
		p.box(4,1,0,8,1,0,Blocks.MOSS_BLOCK);
		for (int x:new int[]{4,6,8}) p.put(x,2,0,x==6?Blocks.ORANGE_TULIP:Blocks.AZURE_BLUET);
		for (int x:new int[]{3,9}) {
			p.put(x,1,0,STONE);
			p.box(x,2,0,x,3,0,OAK);
			p.box(x,4,-1,x,4,0,RED);
			p.corbel(x==3?4:8,3,0,Blocks.SPRUCE_STAIRS,x==3?Direction.WEST:Direction.EAST);
		}
		for (int x=3;x<=9;x++) {
			p.stair(x,5,0,Blocks.ACACIA_STAIRS,Direction.NORTH);
			if (x>3 && x<9) p.corbel(x,4,0,Blocks.SPRUCE_STAIRS,Direction.NORTH);
		}
		p.box(5,6,-1,7,6,-1,Blocks.CUT_COPPER_SLAB.waxed().unaffected());
		p.put(6,8,-1,OAK);
		p.box(-8,5,0,-4,5,0,RED);
		p.put(-6,6,0,Blocks.HAY_BLOCK);
		p.shutter(-6,7,0,Blocks.ACACIA_TRAPDOOR);
		p.put(-6,8,0,OAK);
		p.put(-6,1,0,Blocks.CUT_RED_SANDSTONE);
		p.put(-6,2,0,Blocks.POTTED_RED_TULIP);
		for (int x:new int[]{-9,-3}) {
			p.put(x,1,0,STONE);
			p.box(x,2,0,x,4,0,OAK);
			p.corbel(x,5,0,Blocks.SPRUCE_STAIRS,Direction.NORTH);
		}
		p.box(-1,4,0,1,4,0,RED);
		p.put(0,5,0,Blocks.OCHRE_FROGLIGHT);
		p.put(0,6,0,CAP);
		// Two old beehive chimney pots with broad collars and slim, open tops.
		for (int x:new int[]{-8,-5}) {
			int lip=x==-8?11:13;
			p.put(x,lip-1,-10,Blocks.MUD_BRICKS);
			p.put(x,lip,-10,Blocks.BRICKS);
			for (Direction d:Direction.Plane.HORIZONTAL) {
				p.corbel(x+d.getStepX(),lip,-10+d.getStepZ(),Blocks.BRICK_STAIRS,d.getOpposite());
			}
			p.put(x,lip+1,-10,Blocks.MUD_BRICKS);
			p.put(x,lip+2,-10,Blocks.FLOWER_POT);
		}
	}
}
