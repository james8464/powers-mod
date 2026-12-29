package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/** A family bakery by the quay. The late boat can ring for a parcel even when
 * the shop is shut. The stair and oven share a wall with the rooms upstairs. */
final class QuayBakehouse {
	private QuayBakehouse() {}

	private static final int[] SIDES={-1,1};
	private static final Block OAK=Blocks.STRIPPED_DARK_OAK_WOOD;
	private static final Block POST=Blocks.STRIPPED_ACACIA_WOOD;
	private static final Block BEAM=Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block PALE=Blocks.SMOOTH_SANDSTONE;
	private static final Block TRIM=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block HEARTH=Blocks.BRICKS;

	static void paint(KingdomCanvas c) {
		if(!c.near(-10,-9,10,9)) return;
		var p=new KingdomLot(c,0,0,0);
		p.box(-8,1,-6,8,1,9,Blocks.AIR);
		p.box(-8,0,-6,8,0,5,Blocks.SPRUCE_PLANKS);
		p.box(-8,6,-6,8,6,5,Blocks.OAK_PLANKS);
		p.box(-1,0,-5,1,0,4,Blocks.POLISHED_ANDESITE);
		p.box(0,0,-5,0,0,5,Blocks.SMOOTH_STONE);
		for(int side:SIDES) {
			int turn=side>0?0:2;
			var end=p.at(0,side>0?5:-6,turn);
			wall(end,8);
			gable(end,side>0);
			wall(p.at(8*side,0,side>0?3:1),5);
		}
		roof(p);
		// The wide lantern faces the harbour. Its smaller neighbour dries the flour loft.
		flourLoft(p.at(0,2,3));
		dryingVent(p.at(0,-4,3));
		dryingVent(p.at(0,1,1));
		porch(p);
		counter(p);
		hearth(p);
		loft(p);
	}

	private static void wall(KingdomLot f,int half) {
		for(int x=-half;x<=half;x++) {
			f.box(x,1,0,x,5,0,Blocks.STONE_BRICKS);
			f.put(x,1,0,Math.abs(x)%3==1?Blocks.TUFF_BRICKS:Blocks.POLISHED_TUFF);
			if(x%3==0) f.put(x,2,0,Blocks.CRACKED_STONE_BRICKS);
			f.put(x,6,0,OAK);
			f.box(x,7,0,x,10,0,PALE);
			f.put(x,11,0,BEAM);
		}
		// The lower stonework stays inset behind the first floor joists.
		f.box(-half,6,1,half,6,1,BEAM);
		for(int side:SIDES) {
			for(int post:new int[]{2,half}) {
				int x=side*post;
				f.box(x,1,0,x,11,0,OAK);
				f.put(x,1,0,Blocks.CHISELED_STONE_BRICKS);
				f.put(x,6,1,TRIM);
				f.corbel(x,5,1,Blocks.SPRUCE_STAIRS,Direction.NORTH);
			}
		}
		if(half==5) {
			window(f,0,2);
			window(f,0,8);
		}
	}

	private static void window(KingdomLot f,int centre,int y) {
		for(int u=centre-1;u<=centre+1;u++) {
			f.across(u,y,0,Blocks.GLASS_PANE);
			f.across(u,y+1,0,Blocks.STAINED_GLASS_PANE.yellow());
			f.put(u,y-1,1,Blocks.SPRUCE_SLAB);
			f.put(u,y+2,1,Blocks.DARK_OAK_SLAB);
		}
		for(int s:SIDES) for(int h=y;h<=y+1;h++)
			f.shutter(centre+s*2,h,1,Blocks.ACACIA_TRAPDOOR);
	}

	private static void gable(KingdomLot f,boolean street) {
		window(f,-5,2);
		if(!street) window(f,0,2);
		for (int s:SIDES) {
			window(f,s*5,8);
			f.line(s*2,10,1,s*4,12,1,BEAM);
		}
		for(int x=-7;x<=7;x++) {
			int d=Math.abs(x);
			f.box(x,11,0,x,18-d,0,d%3==0?POST:PALE);
			f.put(x,18-d,1,OAK);
		}
		f.box(-6,11,1,6,11,1,OAK);
		f.box(0,7,0,0,18,0,POST);
		for (int s:SIDES) {
			f.box(s,8,0,s,10,0,Blocks.STAINED_GLASS.orange());
			f.box(s,12,0,s,14,0,Blocks.DARK_OAK_PLANKS);
			f.box(s*2,12,0,s*2,13,0,Blocks.DARK_OAK_PLANKS);
			f.line(s*5,12,1,s*3,14,1,BEAM);
		}
		// A sheaf under the ridge. The light in the knot is visible from the jetty.
		f.put(0,12,1,TRIM);
		f.put(0,13,1,Blocks.OCHRE_FROGLIGHT);
		for(int s:SIDES) f.line(s,13,1,2*s,14,1,Blocks.BAMBOO_MOSAIC);
		f.box(0,14,1,0,15,1,Blocks.BAMBOO_MOSAIC);
	}

	private static void roof(KingdomLot p) {
		for(int x=-10;x<=10;x++) {
			int a=Math.abs(x);
			int y=20-a;
			for(int z=-8;z<=7;z++) {
				boolean edge=z==-8 || z==7;
				p.put(x,y-1,z,edge || a>=9?OAK:BEAM);
				if (a==0) {
					p.put(x,y,z,OAK);
					p.put(x,y+1,z,edge?TRIM:Blocks.DARK_OAK_SLAB);
				} else {
					Block tile=edge || a==10 ? Blocks.DARK_OAK_STAIRS :
							a<=2 || a==8 || z==-6 ? Blocks.ACACIA_STAIRS : Blocks.BRICK_STAIRS;
					p.stair(x,y,z,tile,x<0 ? Direction.EAST:Direction.WEST);
				}
			}
		}
		for(int z:new int[]{-5,0,4}) {
			p.box(-7,11,z,7,11,z,OAK);
			for(int s:SIDES) p.line(s*6,12,z,0,18,z,POST);
			p.box(0,12,z,0,18,z,BEAM);
			p.box(-1,10,z,1,10,z,BEAM);
			p.hanging(0,9,z);
		}
		for (int s : SIDES) {
			p.box(s*9,10,-7,s*9,10,6,OAK);
			for (int z : new int[]{-5,-3,4}) {
				p.corbel(s*9,9,z,Blocks.SPRUCE_STAIRS,s<0 ? Direction.EAST : Direction.WEST);
				p.put(s*10,9,z,TRIM);
			}
		}
	}

	// A short cross-ridge meets the main roof over the last two trusses.
	// A lantern behind the recessed glass lights the flour stair.
	private static void flourLoft(KingdomLot f) {
		if (!f.near(-3,2,3,9)) return;
		f.box(-2,12,8,2,12,8,BEAM);
		for (int u=-3;u<=3;u++) {
			int a=Math.abs(u),y=18-a;
			for (int v=20-y;v<=9;v++) {
				if (v>20-y && v<8) {
					if (a<2) f.box(u,12,v,u,y-2,v,Blocks.AIR);
					if (a==2) f.box(u,12,v,u,y-2,v,BEAM);
				}
				f.put(u,y-1,v,v==9 ? OAK : BEAM);
				if (u==0) f.put(u,y,v,TRIM);
				else f.stair(u,y,v,v==9 ? Blocks.DARK_OAK_STAIRS : Blocks.BRICK_STAIRS,
						u<0 ? Direction.EAST : Direction.WEST);
			}
			if (a>=2) continue;
			f.across(u,13,8,Blocks.GLASS_PANE);
			f.across(u,14,8,Blocks.STAINED_GLASS_PANE.yellow());
			f.put(u,15,8,PALE);
			f.put(u,12,9,Blocks.SPRUCE_SLAB);
		}
		for (int s : SIDES) {
			f.box(s*2,11,8,s*2,15,8,POST);
			f.box(s*2,11,9,s*2,12,9,OAK);
			f.corbel(s*2,10,9,Blocks.SPRUCE_STAIRS,Direction.NORTH);
			f.put(s*2,13,9,Blocks.POTTED_ORANGE_TULIP);
			f.shutter(s*2,14,9,Blocks.SPRUCE_TRAPDOOR);
		}
		f.put(0,16,8,Blocks.BAMBOO_MOSAIC);
		f.box(0,15,5,0,15,7,OAK);
		f.put(0,14,5,Blocks.IRON_CHAIN);
		f.hanging(0,13,5);
	}

	private static void dryingVent(KingdomLot f) {
		if (!f.near(-2,4,2,9)) return;
		f.box(-1,12,8,1,12,8,OAK);
		for (int u=-2;u<=2;u++) {
			int y=16-Math.abs(u);
			for (int v=20-y;v<=9;v++) {
				if (v>=6 && v<=8 && Math.abs(u)==1) f.box(u,12,v,u,13,v,BEAM);
				if (v>=5 && v<8 && u==0) f.box(0,12,v,0,14,v,Blocks.AIR);
				f.put(u,y-1,v,v==9 ? OAK : BEAM);
				if (u==0) f.put(u,y,v,Blocks.BRICK_SLAB);
				else f.stair(u,y,v,v==9 ? Blocks.SPRUCE_STAIRS : Blocks.ACACIA_STAIRS,
						u<0 ? Direction.EAST : Direction.WEST);
			}
		}
		f.put(0,13,8,Blocks.COPPER_GRATE.waxed().exposed());
		f.put(0,14,8,Blocks.BAMBOO_MOSAIC);
		f.put(0,12,9,TRIM);
		f.put(0,13,9,Blocks.SPRUCE_SLAB);
	}

	private static void canopy(KingdomLot p) {
		// The posts set the bay widths. The clay lean-to shades the flower boxes.
		// A lighter striped awning over the counter leaves the bell in view.
		for (int x=-9;x<=9;x++) {
			int a=Math.abs(x);
			boolean edge=a==9 || a==8 || a==2;
			for (int z=6;z<=9;z++) {
				int y=13-z;
				if (a<2) continue;
				Block tile=edge ? Blocks.DARK_OAK_STAIRS : x<0 ? Blocks.BRICK_STAIRS
						: x==3 || x==7 ? Blocks.ACACIA_STAIRS : Blocks.SMOOTH_SANDSTONE_STAIRS;
				p.stair(x,y,z,tile,Direction.NORTH);
				if (z<9) p.put(x,y-1,z,edge ? OAK : x<0 ? BEAM : PALE);
				if (edge && z==9) p.put(x,y,z,BEAM);
			}
		}
		p.box(-7,4,8,-3,4,8,OAK);
		p.box(3,4,8,7,4,8,BEAM);
		for (int x=3;x<=7;x++) {
			boolean stripe=x==3 || x==7;
			p.put(x,4,9,stripe ? Blocks.WOOL.orange() : Blocks.WOOL.white());
			p.put(x,5,9,stripe ? Blocks.ACACIA_SLAB : Blocks.SMOOTH_SANDSTONE_SLAB);
		}
		// The ridge of the door hood is carried by the two inner porch posts.
		p.box(-2,5,8,2,5,8,OAK);
		p.box(-1,6,8,1,6,8,PALE);
		p.put(0,6,8,Blocks.OCHRE_FROGLIGHT);
		for (int x=-2;x<=2;x++) {
			int y=8-Math.abs(x);
			for (int z=6;z<=9;z++) {
				p.put(x,y-1,z,z==9 ? OAK : BEAM);
				if (x==0) p.put(0,y,z,TRIM);
				else p.stair(x,y,z,z==9 ? Blocks.DARK_OAK_STAIRS : Blocks.BRICK_STAIRS,
						x<0 ? Direction.EAST : Direction.WEST);
			}
		}
		for (int s : SIDES) {
			p.corbel(s,4,8,Blocks.DARK_OAK_STAIRS,s<0 ? Direction.WEST : Direction.EAST);
			p.put(2*s,5,9,TRIM);
			p.put(8*s,4,9,OAK);
			p.put(8*s,5,9,Blocks.SPRUCE_SLAB);
		}
		p.put(-5,4,9,BEAM);
		p.hanging(-5,3,9);
	}

	private static void porch(KingdomLot p) {
		p.box(-8,0,6,8,0,8,Blocks.SPRUCE_PLANKS);
		p.box(-8,0,9,8,0,9,Blocks.COBBLESTONE);
		p.box(-1,0,5,1,0,9,Blocks.STONE_BRICKS);
		canopy(p);
		for(int s:SIDES) {
			for(int post:new int[]{2,8}) {
				int x=s*post;
				p.box(x,1,8,x,4,8,POST);
				p.put(x,1,8,Blocks.TUFF_BRICKS);
				p.put(x,4,8,TRIM);
				p.corbel(x+s*(post==2?1:-1),3,8,Blocks.ACACIA_STAIRS,
						(x>0)==(post==8)?Direction.EAST:Direction.WEST);
			}
			p.box(s,1,5,s,4,5,OAK);
			p.put(s,3,6,Blocks.IRON_CHAIN);
			p.box(s,4,6,s,5,6,BEAM);
			p.hanging(s,2,6);
		}
		p.box(-1,3,5,1,3,5,POST);
		p.put(0,4,5,Blocks.STAINED_GLASS.yellow());
		var lower=Blocks.SPRUCE_DOOR.defaultBlockState().setValue(DoorBlock.FACING,Direction.SOUTH);
		p.c.state(0,1,5,lower);
		p.c.state(0,2,5,lower.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER));
		p.box(-7,1,6,-3,1,6,Blocks.DIRT);
		for(int x=-7;x<=-3;x++) {
			p.shutter(x,1,7,Blocks.SPRUCE_TRAPDOOR);
			if(x>-7 && x< -3) p.put(x,2,6,x%2==0?Blocks.ORANGE_TULIP:Blocks.OXEYE_DAISY);
		}
		p.put(-7,1,8,Blocks.BARREL);
		p.put(-7,2,8,Blocks.POTTED_FERN);
	}

	private static void counter(KingdomLot p) {
		// One counter crosses the wall. A visitor can collect a parcel from
		// the bell without opening the door or reaching across a cake.
		p.box(3,1,3,6,1,7,Blocks.OAK_PLANKS);
		p.box(3,2,5,6,4,5,Blocks.AIR);
		p.box(3,4,5,6,4,5,POST);
		p.box(7,1,5,7,5,5,OAK);
		p.workstation(4,2,7,Blocks.BELL);
		p.put(3,2,6,Blocks.CAKE);
		p.put(5,2,6,Blocks.OAK_SLAB);
		p.put(6,2,6,Blocks.BAMBOO_SLAB);
		p.put(6,2,7,Blocks.POTTED_DANDELION);
		// Proofing boards, a stack of flour sacks and a book of orders.
		p.box(3,1,3,6,1,3,BEAM);
		p.workstation(3,2,3,Blocks.LECTERN);
		p.put(5,2,3,Blocks.BAMBOO_SLAB);
		p.put(6,2,3,Blocks.OAK_SLAB);
		p.box(7,1,1,7,2,3,Blocks.HAY_BLOCK);
		p.put(7,3,3,Blocks.CANDLE);
		p.put(7,1,4,Blocks.BARREL);
		p.put(2,1,4,Blocks.CRAFTING_TABLE);
	}

	private static void hearth(KingdomLot p) {
		p.box(-7,0,-5,-2,0,0,Blocks.POLISHED_TUFF);
		p.box(-7,1,-5,-3,5,-4,Blocks.STONE_BRICKS);
		p.box(-7,1,-3,-3,5,-3,HEARTH);
		for (int x:new int[]{-7,-3}) {
			p.box(x,1,-2,x,4,-1,HEARTH);
			p.put(x,1,-1,Blocks.TUFF_BRICKS);
			p.put(x,4,-1,Blocks.CHISELED_STONE_BRICKS);
		}
		p.box(-6,4,-2,-4,4,-1,HEARTH);
		p.box(-7,5,-2,-3,5,-1,Blocks.TUFF_BRICKS);
		p.corbel(-6,3,-1,Blocks.BRICK_STAIRS,Direction.WEST);
		p.corbel(-4,3,-1,Blocks.BRICK_STAIRS,Direction.EAST);
		p.workstation(-5,1,-3,Blocks.SMOKER);
		p.workstation(-4,1,-3,Blocks.FURNACE);
		p.put(-6,1,-3,Blocks.OCHRE_FROGLIGHT);
		p.put(-6,1,-2,Blocks.COPPER_GRATE.waxed().exposed());
		p.put(-5,2,-3,Blocks.CHISELED_STONE_BRICKS);
		p.box(-6,6,-5,-5,18,-4,HEARTH);
		for(int y:new int[]{7,12,17}) p.box(-6,y,-5,-5,y,-4,Blocks.STONE_BRICKS);
		p.box(-6,19,-5,-5,19,-4,Blocks.BRICK_SLAB);
		p.put(-5,19,-5,Blocks.CAMPFIRE);
		p.box(1,1,-5,3,1,-5,BEAM);
		p.put(1,2,-5,Blocks.POTTED_ORANGE_TULIP);
		p.put(2,1,-5,Blocks.WATER_CAULDRON);
		p.put(3,1,-5,Blocks.BARREL);
		p.put(3,2,-5,Blocks.LANTERN);
		// Window table. Leave the centre of the shop free all the way to the basin.
		p.box(-5,1,2,-4,1,3,Blocks.OAK_PLANKS);
		p.put(-5,2,3,Blocks.CANDLE);
		p.put(-4,2,2,Blocks.CAKE);
		for (int z=2;z<=3;z++) {
			p.stair(-6,1,z,Blocks.SPRUCE_STAIRS,Direction.WEST);
			p.stair(-3,1,z,Blocks.SPRUCE_STAIRS,Direction.EAST);
		}
		p.box(-7,1,1,-7,2,3,Blocks.BOOKSHELF);
		p.put(-7,3,1,Blocks.LANTERN);
	}

	private static void loft(KingdomLot p) {
		p.box(5,6,-4,6,6,1,Blocks.AIR);
		for(int h=1;h<=6;h++) {
			int z=2-h;
			if(h>1) p.box(5,1,z,6,h-1,z,BEAM);
			for(int x=5;x<=6;x++) p.stair(x,h,z,Blocks.SPRUCE_STAIRS,Direction.NORTH);
			p.box(4,1,z,4,h,z,POST);
			p.stair(4,h+1,z,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
		}
		for(int z=-4;z<=1;z++) p.at(4,z,1).across(0,7,0,Blocks.SPRUCE_FENCE);
		p.box(4,7,2,6,7,2,BEAM);
		p.put(4,8,2,Blocks.LANTERN);
		p.workstation(6,7,3,Blocks.CHEST);
		p.box(7,7,-3,7,8,3,Blocks.BOOKSHELF);
		p.box(-4,7,-5,-2,7,-5,BEAM);
		p.put(-3,8,-5,Blocks.FLOWER_POT);
		p.put(-4,8,-5,Blocks.LANTERN);
		p.box(-6,7,1,-5,7,3,Blocks.SPRUCE_PLANKS);
		p.box(-6,8,1,-5,8,2,Blocks.CARPET.orange());
		p.box(-6,8,3,-5,8,3,Blocks.CARPET.white());
		p.put(-4,7,3,Blocks.BARREL);
		p.put(-4,8,3,Blocks.CANDLE);
		p.box(-7,7,-3,-7,8,-2,Blocks.BOOKSHELF);
		p.box(-2,7,0,1,7,2,Blocks.CARPET.white());
		p.box(-1,7,1,0,7,1,Blocks.CARPET.orange());
		p.box(1,7,4,3,7,4,BEAM);
		p.workstation(2,8,4,Blocks.CARTOGRAPHY_TABLE);
		p.stair(2,7,3,Blocks.SPRUCE_STAIRS,Direction.NORTH);
		p.put(3,8,4,Blocks.POTTED_CORNFLOWER);
	}
}
