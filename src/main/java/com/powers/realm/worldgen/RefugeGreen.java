package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** The gardener's square. A fork of the old oak shades the seat opposite the nursery. */
final class RefugeGreen {
	private static final Block BRANCH=Blocks.OAK_WOOD, OAK=Blocks.OAK_LOG, BEAM=Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block VELVET=Blocks.DYED_TERRACOTTA.green(), JADE=Blocks.CUT_COPPER.waxed().oxidized();
	private static final Block SHUTTER=Blocks.COPPER_TRAPDOOR.waxed().oxidized();
	private static final Block LEAF=Blocks.OAK_LEAVES, LIGHT=Blocks.AZALEA_LEAVES;
	private static final Block PALE=Blocks.SMOOTH_QUARTZ, KERB=Blocks.SMOOTH_QUARTZ_SLAB;
	private static final int[] SIDES={-1,1};
	private static final int[] PITCH={13,12,11,10,8,7,6,6,5};

	private RefugeGreen() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(62,-26,87,25)) return;
		var p=new KingdomLot(c,0,0,0);
		if (c.near(62,-8,87,8)) square(p);
		if (c.near(62,2,87,25)) {
			bank(c);
			oak(p);
			seat(p.at(76,6,2));
		}
		if (c.near(63,-26,87,-5)) {
			var home=p.at(76,-14,0);
			cottage(home);
			pentice(home);
			rooms(home);
			nursery(p);
		}
	}

	private static void square(KingdomLot p) {
		int[] north={-1,-1,-2,-2,-1,-2,-1,-1,-1,-2,-2,-3,-4,-6,-6,-4,-3,-3,-2,-1,-1,-1,0,0,1,1};
		int[] south={ 1, 2, 2, 1, 2, 2, 2, 2, 1, 1, 2, 1,  3, 5, 5, 5, 2, 2, 2, 2, 2, 1,1,2,2,1};
		for (int x=62;x<=87;x++) {
			int n=north[x-62],s=south[x-62];
			for (int z=n;z<=s;z++) {
				int seed=RealmLandscape.hash(x+8,z-3)%17;
				boolean margin=z==n || z==s;
				Block b=margin && seed<7?Blocks.COARSE_DIRT:seed<5?Blocks.GRAVEL:
						seed<9?Blocks.STONE:seed<13?Blocks.ANDESITE:seed<16?Blocks.COBBLESTONE:Blocks.MOSSY_COBBLESTONE;
				p.put(x,0,z,b);
			}
		}
		p.box(75,0,-7,77,0,-5,Blocks.POLISHED_ANDESITE);
		p.box(74,0,5,78,0,5,Blocks.STONE_BRICKS);
		p.put(76,0,0,Blocks.CHISELED_STONE_BRICKS);
		for (int s:SIDES) {
			var wing=p.at(76,0,s<0?0:2);
			for (int side:SIDES) {
				int x=6*side;
				wing.box(x,1,3,3*side,1,3,KERB);
				wing.put(x,1,3,Blocks.CHISELED_QUARTZ_BLOCK);
				wing.put(x,2,3,Blocks.LANTERN);
				wing.put(x,1,4,KERB);
				wing.put(x,1,5,PALE);
				wing.put(x-side,1,5,LIGHT);
				wing.put(4*side,1,4,side==s?Blocks.POPPY:Blocks.AZURE_BLUET);
				wing.put(3*side,1,4,Blocks.SHORT_GRASS);
				rose(p.c,76+side*s*5,-s*4);
			}
		}
		for (int side:SIDES) {
			rose(p.c,66,side*4);
			p.put(65,1,side*4,LEAF);
			p.put(64,1,side*3,Blocks.RED_TULIP);
			p.put(67,1,side*3,Blocks.SHORT_GRASS);
			p.put(69,1,side*4,Blocks.OXEYE_DAISY);
		}
	}

	private static void rose(KingdomCanvas c,int x,int z) {
		c.put(x,0,z,Blocks.GRASS_BLOCK);
		c.put(x,1,z,Blocks.ROSE_BUSH);
		c.state(x,2,z,Blocks.ROSE_BUSH.defaultBlockState()
				.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.UPPER));
	}

	// Two shaded hollows meet at the little spring behind the seat.
	private static void bank(KingdomCanvas c) {
		for (int x=Math.max(c.minX,62);x<=Math.min(c.minX+15,87);x++)
			for (int z=Math.max(c.minZ,9);z<=Math.min(c.minZ+15,25);z++) {
				double wave=RealmLandscape.noise(x,z+10,5);
				double swell=Math.max(3.6-Math.hypot(x-81,(z-19)*1.2)*.55,
						2.4-Math.hypot(x-67,(z-16)*.8)*.45);
				int h=Math.max(0,(int)Math.round(swell+wave));
				int seed=RealmLandscape.hash(x+37,z);
				if (h>0) {
					c.box(x,0,z,x,h-1,z,h>=3?Blocks.TUFF:Blocks.DIRT);
					c.put(x,h,z,wave<.14?Blocks.GRASS_BLOCK:Blocks.MOSS_BLOCK);
				}
				if (z<=13 || x>=70 && x<=74 && z<=21) continue;
				if (h>1 && wave>.4) c.put(x,h+1,z,seed%3==0?Blocks.FLOWERING_AZALEA_LEAVES:LIGHT);
				else if (seed%7==0) c.put(x,h+1,z,Blocks.FERN);
				else if (seed%17==0) c.put(x,h+1,z,Blocks.LILY_OF_THE_VALLEY);
			}
		c.put(72,1,15,Blocks.WATER_CAULDRON);
		c.put(73,1,15,Blocks.MOSSY_COBBLESTONE);
		c.put(73,2,15,Blocks.LANTERN);
		c.put(71,1,15,Blocks.ANDESITE_SLAB);
		c.put(72,1,16,LEAF);
		c.put(73,1,16,LIGHT);
		c.put(71,1,16,Blocks.FERN);
	}

	private static void oak(KingdomLot p) {
		// The canopy parts over the gravel to leave the kerb lamps clear.
		crown(p,70,8,10,5,4,LEAF);
		crown(p,73,6,6,4,3,LIGHT);
		crown(p,78,7,7,4,4,LEAF);
		crown(p,81,10,11,6,6,LEAF);
		crown(p,76,12,11,5,4,LIGHT);
		crown(p,78,14,13,4,4,LEAF);
		crown(p,82,12,16,4,4,LEAF);
		crown(p,67,11,13,4,4,LIGHT);
		p.box(80,1,11,81,6,12,BRANCH);
		p.box(80,1,10,80,3,10,OAK);
		p.box(79,1,11,79,4,11,OAK);
		limb(p,80,3,11,77,1,9);
		limb(p,81,4,12,83,1,14);
		limb(p,81,6,12,79,11,12);
		limb(p,79,11,12,78,14,13);
		limb(p,80,6,11,76,10,11);
		p.box(76,10,11,76,12,11,BRANCH);
		limb(p,81,7,12,82,12,16);
		limb(p,81,6,11,82,10,10);
		limb(p,80,4,10,78,6,8);
		limb(p,78,6,8,76,6,6);
		limb(p,76,6,6,73,6,6);
		limb(p,73,6,6,70,8,10);
		p.box(68,1,10,68,6,10,OAK);
		limb(p,68,6,10,70,8,10);
		limb(p,68,6,10,67,11,13);
		p.put(68,1,9,BRANCH);
		p.put(67,1,10,BRANCH);
		p.put(67,2,10,LIGHT);
		p.put(81,1,10,Blocks.FERN);
		p.put(76,5,6,Blocks.IRON_CHAIN);
		p.hanging(76,4,6);
	}

	private static void limb(KingdomLot p,int x,int y,int z,int a,int b,int d) {
		int n=Math.max(Math.abs(y-b),Math.max(Math.abs(a-x),Math.abs(z-d)));
		int u=x,h=y,v=z;
		for (int i=1;i<=n;i++) {
			double t=(double)i/n;
			int tx=x+(int)Math.round((a-x)*t),ty=y+(int)Math.round((b-y)*t),tz=z+(int)Math.round((d-z)*t);
			p.box(u,h,v,tx,h,tz,BRANCH);
			p.put(tx,ty,tz,BRANCH);
			u=tx;
			v=tz;
			h=ty;
		}
	}

	private static void crown(KingdomLot p,int x,int y,int z,int w,int d,Block leaves) {
		if (!p.near(x-w,z-d,x+w,z+d)) return;
		for (int u=-w;u<=w;u++) for (int v=-d;v<=d;v++) {
			double l=1-(double)u*u/(w*w)-(double)v*v/(d*d);
			int seed=RealmLandscape.hash(x+u+y,z+v);
			if (l<.024*(seed%7-3)) continue;
			int h=l>.61?2:l>.23?1:0;
			int low=Math.max(4,y-h-(seed%4==0?1:0));
			p.box(x+u,low,z+v,x+u,y+h+(seed%6==0?1:0),z+v,leaves);
			if (seed%17==0) p.put(x+u,low,z+v,Blocks.FLOWERING_AZALEA_LEAVES);
		}
	}

	private static void seat(KingdomLot p) {
		for (int x=-2;x<=2;x++) {
			p.stair(x,1,0,Blocks.OAK_STAIRS,NORTH);
			p.put(x,1,-1,BEAM);
			p.put(x,2,-1,Blocks.OAK_SLAB);
		}
		for (int s:SIDES) {
			p.put(s*3,1,0,Blocks.STRIPPED_OAK_LOG);
			p.put(s*3,2,0,Blocks.SPRUCE_TRAPDOOR);
			p.put(s*3,1,-1,LIGHT);
			p.put(s*4,1,-1,LEAF);
			p.put(s*4,1,-2,LEAF);
			rose(p.c,76+4*s,6);
		}
	}

	private static void cottage(KingdomLot p) {
		p.box(-6,0,-6,6,0,6,Blocks.MOSSY_COBBLESTONE);
		p.box(-5,0,-5,5,0,5,Blocks.OAK_PLANKS);
		p.box(-1,0,-1,1,0,6,Blocks.SPRUCE_PLANKS);
		p.box(-5,0,0,-2,0,2,Blocks.COBBLESTONE);
		for (int turn=0;turn<4;turn++) {
			var f=p.at(0,0,turn).at(0,6,0);
			f.box(-6,1,0,6,1,0,Blocks.TUFF_BRICKS);
			f.box(-6,2,0,6,5,0,VELVET);
			f.box(-6,6,0,6,6,0,BEAM);
			for (int s:SIDES) {
				f.box(6*s,1,0,6*s,6,0,OAK);
				f.box(2*s,1,0,2*s,5,0,OAK);
				f.put(6*s,1,0,Blocks.MOSSY_COBBLESTONE);
				f.corbel(6*s,5,1,Blocks.SPRUCE_STAIRS,NORTH);
				f.put(6*s,6,1,BEAM);
				if (turn==1 && s<0) continue;
				// Only the top row is glazed. The shutters open flat either side.
				f.box(3*s,2,0,4*s,3,0,Blocks.AIR);
				f.box(3*s,1,0,4*s,1,0,BEAM);
				for (int u:new int[]{3*s,4*s}) {
					f.across(u,4,0,Blocks.STAINED_GLASS_PANE.lime());
					f.corbel(u,1,1,Blocks.OAK_STAIRS,NORTH);
				}
				f.shutter(5*s,2,1,SHUTTER);
				f.shutter(5*s,3,1,SHUTTER);
			}
			if ((turn&1)==0) {
				for (int i=-4;i<=4;i++) {
					int h=PITCH[Math.abs(i)]-1;
					f.box(i,7,0,i,h,0,i==0 || Math.abs(i)==3?OAK:Blocks.DYED_TERRACOTTA.lime());
				}
				for (int u:SIDES) {
					for (int y=8;y<=10;y++) f.across(u,y,0,Blocks.STAINED_GLASS_PANE.green());
				}
				f.box(-2,7,1,2,7,1,BEAM);
				f.put(0,8,1,Blocks.FLOWERING_AZALEA_LEAVES);
				f.put(0,11,0,JADE);
			}
		}
		var door=Blocks.OAK_DOOR.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,NORTH)
				.setValue(BlockStateProperties.DOOR_HINGE,DoorHingeSide.LEFT);
		p.state(0,1,6,door);
		p.state(0,2,6,door.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.UPPER));
		p.put(0,0,6,BEAM);
		p.put(0,3,6,Blocks.STAINED_GLASS.lime());
		p.box(-6,1,0,-6,3,1,Blocks.AIR);
		p.box(-6,0,0,-6,0,1,BEAM);
		p.box(-6,4,-1,-6,4,1,BEAM);
	}

	// Low, swept eaves. Split the rafters over the end trusses and let
	// the nursery glass tuck into the west slope under a copper flashing.
	private static void pentice(KingdomLot p) {
		for (int z=-7;z<=7;z++) {
			boolean verge=Math.abs(z)==7;
			p.put(0,13,z,BEAM);
			p.put(0,14,z,verge?JADE:Blocks.DARK_OAK_SLAB);
			for (int s:SIDES) for (int u=1;u<=8;u++) {
				int h=PITCH[u];
				boolean joint=s<0 && u>=7 && z>=-4 && z<=3;
				if (u<7) p.put(s*u,h-1,z,verge?BEAM:Blocks.SPRUCE_PLANKS);
				if (u==8 && !verge) p.put(s*u,h,z,joint?JADE:Blocks.DARK_OAK_SLAB);
				else p.stair(s*u,h,z,verge || u==7?Blocks.DARK_OAK_STAIRS:Blocks.SPRUCE_STAIRS,s<0?EAST:WEST);
			}
			if (verge) p.put(0,12,z,Blocks.STRIPPED_OAK_WOOD);
		}
		for (int z:new int[]{-4,0,4}) {
			p.box(-5,6,z,5,6,z,BEAM);
			p.box(0,7,z,0,12,z,OAK);
			for (int s:SIDES) {
				p.corbel(5*s,5,z,Blocks.OAK_STAIRS,s<0?WEST:EAST);
				p.line(s,7,z,3*s,9,z,BRANCH);
			}
		}
		for (int s:SIDES) {
			p.box(2*s,1,7,2*s,5,7,OAK);
			p.box(2*s,5,7,2*s,5,8,BEAM);
			p.hanging(2*s,4,8);
			p.hanging(6*s,4,7);
			p.put(3*s,1,8,LIGHT);
			p.put(4*s,1,8,Blocks.FLOWERING_AZALEA_LEAVES);
			p.put(5*s,1,7,Blocks.MOSS_BLOCK);
		}
		p.box(-2,5,7,2,5,7,BEAM);
		p.box(-1,5,8,1,5,8,Blocks.SPRUCE_SLAB);
		p.box(-1,6,7,1,6,7,JADE);
		p.box(4,2,-5,4,10,-5,Blocks.BRICKS);
		p.put(4,10,-5,Blocks.CHISELED_TUFF_BRICKS);
		p.put(4,11,-5,Blocks.BRICK_WALL);
		p.put(4,12,-5,Blocks.STONE_BRICK_SLAB);
	}

	private static void rooms(KingdomLot p) {
		p.put(4,1,-5,Blocks.SMOKER);
		p.workstation(4,2,-5,Blocks.FURNACE);
		p.put(3,1,-5,Blocks.WATER_CAULDRON);
		p.workstation(2,1,-5,Blocks.BARREL);
		p.put(1,1,-5,Blocks.CRAFTING_TABLE);
		p.box(1,3,-5,3,3,-5,Blocks.SPRUCE_SLAB);
		p.put(2,2,-5,Blocks.POTTED_FERN);
		p.at(5,-3,1).workstation(0,1,0,Blocks.BARREL);
		p.put(5,2,-3,Blocks.LANTERN);
		p.box(-5,1,-5,-5,3,-5,Blocks.BOOKSHELF);
		p.put(-4,1,-5,Blocks.BIRCH_PLANKS);
		p.put(-4,2,-5,Blocks.POTTED_RED_TULIP);
		var bed=Blocks.BED.green().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,NORTH);
		p.state(-3,1,-5,bed.setValue(BlockStateProperties.BED_PART,BedPart.HEAD));
		p.state(-3,1,-4,bed.setValue(BlockStateProperties.BED_PART,BedPart.FOOT));
		p.put(-2,1,-5,Blocks.BOOKSHELF);
		p.put(-2,2,-5,Blocks.LANTERN);
		p.box(-4,1,-2,-3,1,-2,Blocks.SPRUCE_SLAB);
		p.box(0,4,0,0,5,0,Blocks.IRON_CHAIN);
		p.hanging(0,3,0);
		p.box(-2,1,4,-2,1,5,Blocks.BOOKSHELF);
		p.put(-3,1,5,Blocks.BIRCH_PLANKS);
		p.put(-3,2,5,Blocks.POTTED_OXEYE_DAISY);
		p.workstation(-4,1,5,Blocks.BARREL);
		p.box(3,1,1,3,1,3,Blocks.OAK_PLANKS);
		p.put(3,2,1,Blocks.FLOWER_POT);
		p.put(3,2,2,Blocks.CARPET.lime());
		p.put(3,2,3,Blocks.LANTERN);
		p.stair(3,1,0,Blocks.SPRUCE_STAIRS,NORTH);
		p.stair(3,1,4,Blocks.SPRUCE_STAIRS,SOUTH);
	}

	private static void nursery(KingdomLot p) {
		// A glazed cold frame against the garden door. The open side faces
		// the track and the oak posts rest on the two ends of the workbench.
		p.box(65,0,-18,69,0,-11,Blocks.PACKED_MUD);
		for (int x=65;x<=69;x++) for (int z=-18;z<=-11;z++) {
			boolean bar=x==65 || z==-18 || z==-11 || z==-15;
			p.put(x,x<67?4:5,z,bar?BEAM:Blocks.STAINED_GLASS.lime());
			if (x==67) p.put(x,4,z,bar?BRANCH:Blocks.GLASS);
		}
		for (int z:new int[]{-18,-15,-11}) {
			p.box(65,1,z,65,3,z,OAK);
			p.put(65,1,z,Blocks.TUFF_BRICKS);
			p.corbel(66,3,z,Blocks.SPRUCE_STAIRS,WEST);
		}
		p.box(66,1,-18,69,1,-18,Blocks.OAK_PLANKS);
		p.put(66,2,-18,Blocks.POTTED_OAK_SAPLING);
		p.put(67,2,-18,Blocks.POTTED_FERN);
		p.put(68,2,-18,Blocks.FLOWER_POT);
		p.put(69,2,-18,Blocks.LANTERN);
		p.put(65,1,-17,Blocks.COMPOSTER);
		p.put(65,1,-16,Blocks.WATER_CAULDRON);
		p.put(65,1,-12,Blocks.BARREL);
		p.put(65,2,-12,Blocks.POTTED_RED_TULIP);
		for (int z=-10;z<=-5;z++) {
			p.put(67,0,z,z%3==0?Blocks.STONE:Blocks.PACKED_MUD);
			p.put(68,0,z,z%2==0?Blocks.COARSE_DIRT:Blocks.GRAVEL);
		}
		for (int x=67;x<=84;x++) {
			int z=x<71? -21:x<78? -23:x<82? -24: -22;
			p.put(x,1,z,LEAF);
			if (x%3==0) p.put(x,2,z,x<75?LIGHT:Blocks.FLOWERING_AZALEA_LEAVES);
			if (x>70 && x%5==0) rose(p.c,x,z+1);
		}
		rose(p.c,68,-20);
		p.put(85,1,-19,Blocks.COMPOSTER);
		p.put(85,1,-18,Blocks.BARREL);
		p.put(85,2,-18,Blocks.LANTERN);
		rose(p.c,85,-11);
		rose(p.c,84,-9);
	}
}
