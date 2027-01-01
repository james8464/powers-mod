package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** An old catchwater drain with a night watch lodge above the intake and a walled well in town. */
public final class UnionSluice {
	public static final BlockPos SWITCH=new BlockPos(-2224,74,2216);

	private static final Block MOSS=Blocks.MOSSY_STONE_BRICKS, STONE=Blocks.STONE_BRICKS;
	private static final Block ROUGH=Blocks.MOSSY_COBBLESTONE, BAND=Blocks.POLISHED_TUFF;
	private static final Block KEY=Blocks.CHISELED_STONE_BRICKS, OAK=Blocks.STRIPPED_OAK_WOOD;
	private static final Block COPPER=Blocks.CUT_COPPER.waxed().weathered(), NAIL=Blocks.CHISELED_COPPER.waxed().weathered();
	private static final Block GRATE=Blocks.COPPER_GRATE.waxed().weathered(), POST=Blocks.DARK_OAK_LOG;
	private static final int[] SIDES={-1,1};

	private UnionSluice() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(19,102,88,194)) return;
		var p=new KingdomLot(c,80,107,0);
		if (p.near(-3,5,3,75)) run(p,75,0);
		if (p.near(-48,-3,-5,3)) run(p.at(0,0,1),48,23);
		if (p.near(-5,-5,5,5)) crossing(p);
		if (c.near(72,178,88,194)) {
			var south=new KingdomLot(c,80,186,0);
			landing(south);
			lodge(south);
		}
		if (c.near(19,102,36,117)) {
			var west=new KingdomLot(c,28,107,0);
			landing(west.at(0,0,1));
			well(west);
		}
	}

	private static void run(KingdomLot p,int end,int offset) {
		for (int v=5;v<=end;v++) {
			if (!p.near(-3,v,3,v)) continue;
			int n=v+offset;
			boolean arch=v%7==5, lamp=v%14==9;
			for (int x=-3;x<=3;x++) {
				int a=Math.abs(x);
				double damp=RealmLandscape.noise(n,5*x,4)+RealmLandscape.noise(n,8*x,11)*.4;
				Block brick=damp>.24 ? MOSS : STONE;
				Block low=damp>-.15 ? ROUGH : Blocks.COBBLESTONE;
				p.put(x,-13,v,BAND);
				if (a==3) {
					p.box(x,-12,v,x,-10,v,arch ? BAND : low);
					p.box(x,-9,v,x,-6,v,arch ? STONE : brick);
					if (arch) p.put(x,-9,v,KEY);
					if ((n+x)%23==0) {
						p.put(x,-11,v,GRATE);
						p.put(x,-10,v,COPPER);
					}
					continue;
				}
				p.put(x,-12,v,a==0 ? Blocks.WATER : arch ? BAND : a==1 ? brick : low);
				p.box(x,-11,v,x,-9,v,Blocks.AIR);
				int roof=a==2 ? -8 : a==1 || arch ? -7 : -6;
				if (roof> -8) p.box(x,-8,v,x,roof-1,v,Blocks.AIR);
				p.box(x,roof,v,x,-6,v,arch ? BAND : brick);
				if (arch && a==1) p.corbel(x,-8,v,Blocks.STONE_BRICK_STAIRS,
						x<0 ? Direction.WEST : Direction.EAST);
				if (!arch && a==2 && damp>.55) p.put(x,-8,v,ROUGH);
			}
			if (lamp) {
				p.put(0,-6,v,NAIL);
				p.put(0,-7,v,Blocks.IRON_CHAIN);
				p.hanging(0,-8,v);
			} else if (arch) p.put(0,-7,v,v%14==5 ? COPPER : KEY);
			if (v%21==13) {
				int x=v%2==0 ? 2 : -2;
				p.box(x,-11,v,x,-9,v,Blocks.POLISHED_TUFF_WALL);
				p.put(x,-10,v,COPPER);
			}
		}
	}

	private static void landing(KingdomLot p) {
		p.box(-3,-13,-3,3,-6,3,MOSS);
		p.box(-2,-11,-3,2,-8,2,Blocks.AIR);
		p.box(-2,-12,-3,2,-12,2,STONE);
		p.box(-1,-7,-2,1,-7,1,BAND);
		p.box(-1,-6,-1,1,0,1,STONE);
		p.box(0,-11,1,0,-1,1,POST);
		p.put(0,-12,-3,Blocks.WATER);
		p.put(0,-12,-2,COPPER);
		p.put(0,-12,-1,KEY);
		p.put(0,0,1,BAND);
		ladder(p,0,0,0,Direction.NORTH);
		for (int s:SIDES) {
			p.box(s,-11,1,s,-8,1,BAND);
			p.put(s,-9,1,NAIL);
			p.put(s,-7,-2,OAK);
			p.hanging(s,-8,-2);
			p.put(2*s,-11,2,Blocks.BARREL);
		}
		p.put(2,-10,2,Blocks.FLOWER_POT);
		p.workstation(-2,-11,1,Blocks.CRAFTING_TABLE);
	}

	private static void ladder(KingdomLot p,int x,int z,int top,Direction facing) {
		var state=Blocks.LADDER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,facing);
		for (int y=-11;y<=top;y++) p.state(x,y,z,state);
	}

	private static void crossing(KingdomLot p) {
		p.box(-4,-13,-4,4,-6,4,MOSS);
		p.box(-3,-12,-3,3,-12,3,STONE);
		p.box(-3,-11,-3,3,-7,3,Blocks.AIR);
		for (int i=0;i<=1;i++) {
			var q=p.at(0,0,i);
			q.box(-2,-11,4,2,-8,4,Blocks.AIR);
			q.box(-2,-12,4,2,-12,4,BAND);
			q.box(0,-14,0,0,-14,4,BAND);
			q.box(0,-13,0,0,-13,4,Blocks.WATER);
			q.box(0,-12,2,0,-12,4,Blocks.WATER);
			q.put(0,-12,1,COPPER);
		}
		p.put(0,-12,0,KEY);
		for (int s:SIDES) {
			p.put(s,-10,-4,Blocks.REDSTONE_LAMP);
			p.box(s*2,-11,-3,s*2,-7,-3,BAND);
			p.put(s*2,-9,-3,NAIL);
			p.put(s*2,-7,-2,POST);
			p.hanging(s*2,-8,-2);
			p.put(s*3,-8,3,POST);
			p.put(s*3,-7,3,POST);
			p.hanging(s*3,-9,3);
		}
		p.put(0,-10,-4,NAIL);
		p.put(0,-9,-4,KEY);
		p.state(0,-10,-3,Blocks.LEVER.defaultBlockState().setValue(BlockStateProperties.ATTACH_FACE,AttachFace.WALL)
				.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.SOUTH));
		p.workstation(3,-11,-3,Blocks.BARREL);
		p.put(3,-10,-3,Blocks.LANTERN);
		p.workstation(3,-11,-2,Blocks.CRAFTING_TABLE);
		// A service ladder reaches the underside of the locked street grating.
		p.box(-1,-6,-2,4,0,2,STONE);
		p.box(0,-6,-1,3,-1,1,Blocks.AIR);
		p.box(0,0,-1,3,0,1,GRATE);
		ladder(p,3,0,-2,Direction.WEST);
		culvert(p);
	}

	private static void culvert(KingdomLot p) {
		for (int s:SIDES) {
			p.box(-1,0,2*s,4,0,2*s,ROUGH);
			p.box(-1,1,s*2,4,1,s*2,Blocks.MOSSY_STONE_BRICK_SLAB);
			p.put(0,1,s*2,KEY);
			p.put(3,1,s*2,BAND);
			p.put(3,2,s*2,Blocks.LANTERN);
			p.put(-2,1,s*2,Blocks.AZALEA_LEAVES);
			p.put(-3,1,s*2,Blocks.FLOWERING_AZALEA_LEAVES);
		}
		p.box(4,1,-1,4,2,1,ROUGH);
		p.box(4,3,-1,4,3,1,Blocks.MOSSY_COBBLESTONE_SLAB);
		p.put(4,2,0,GRATE);
		p.put(4,1,0,GRATE);
		p.put(4,3,0,NAIL);
		p.box(5,1,-1,5,1,1,Blocks.AZALEA_LEAVES);
		p.put(-2,0,0,COPPER);
		p.box(-4,0,0,-3,0,0,Blocks.GRAVEL);
	}

	private static void lodge(KingdomLot p) {
		p.box(-4,0,-4,4,0,-1,Blocks.SPRUCE_PLANKS);
		p.box(-4,0,2,4,0,4,STONE);
		for (int s:SIDES) {
			p.box(4*s,0,-4,4*s,1,4,ROUGH);
			p.box(4*s,2,-4,4*s,4,4,Blocks.STRIPPED_SPRUCE_WOOD);
			p.box(s,0,0,3*s,0,1,Blocks.SPRUCE_PLANKS);
			for (int sign:SIDES) {
				int z=sign*4;
				p.box(s*2,1,z,s*4,3,z,MOSS);
				p.box(s*2,4,z,s*4,4,z,POST);
				p.box(s*4,1,z,s*4,5,z,POST);
				p.box(s*4,2,2*sign,s*4,3,2*sign,Blocks.STAINED_GLASS.yellow());
				p.box(s*2,1,z,s*2,4,z,POST);
				p.corbel(s,4,z,Blocks.DARK_OAK_STAIRS,s>0 ? Direction.EAST : Direction.WEST);
				p.put(s*2,4,5*sign,OAK);
				p.hanging(s*2,3,5*sign);
			}
			p.box(4*s,1,0,4*s,5,0,POST);
			p.box(s,1,0,s,1,1,Blocks.SPRUCE_TRAPDOOR);
			p.put(5*s,1,4,Blocks.AZALEA_LEAVES);
			p.put(5*s,1,3,Blocks.FLOWERING_AZALEA_LEAVES);
			p.put(s*4,1,5,Blocks.BARREL);
		}
		for (int x=-5;x<=5;x++) {
			int h=9-Math.abs(x);
			if (Math.abs(x)<=3) {
				p.box(x,5,-4,x,h-1,-4,OAK);
				p.box(x,5,4,x,h-1,4,OAK);
			}
			for (int z=-5;z<=5;z++) {
				if (x==0) p.put(x,h,z,POST);
				else p.stair(x,h,z,Math.abs(z)==5 ? Blocks.DARK_OAK_STAIRS : Blocks.SPRUCE_STAIRS,
						x>0 ? Direction.WEST : Direction.EAST);
				if (Math.abs(x)<5 && h>=6) p.put(x,h-1,z,Blocks.SPRUCE_PLANKS);
			}
		}
		p.box(0,8,-6,0,8,6,POST);
		for (int s:SIDES) {
			p.box(-2,4,s*4,2,4,s*4,POST);
			p.put(0,5,s*4,NAIL);
			p.put(0,6,s*4,Blocks.STAINED_GLASS.yellow());
			p.box(0,5,s*6,0,7,s*6,Blocks.IRON_CHAIN);
			p.hanging(0,4,s*6);
		}
		p.box(-3,1,-3,-3,1,2,Blocks.SPRUCE_PLANKS);
		p.put(-3,2,-2,Blocks.LANTERN);
		p.put(-3,2,2,Blocks.POTTED_FERN);
		p.workstation(-3,1,-1,Blocks.CRAFTING_TABLE);
		p.stair(-2,1,-1,Blocks.SPRUCE_STAIRS,Direction.EAST);
		p.workstation(3,1,-3,Blocks.BARREL);
		p.workstation(3,1,-2,Blocks.BARREL);
		p.workstation(3,2,-3,Blocks.BARREL);
		p.put(3,1,1,Blocks.WATER_CAULDRON);
		p.workstation(3,1,2,Blocks.GRINDSTONE);
		p.box(0,0,5,0,0,8,Blocks.COARSE_DIRT);
		p.box(0,0,-8,0,0,-5,Blocks.GRAVEL);
		p.put(-1,0,6,Blocks.MOSSY_COBBLESTONE);
		p.put(1,0,5,Blocks.GRAVEL);
	}

	private static void well(KingdomLot p) {
		p.box(-2,0,2,2,0,3,MOSS);
		p.box(-1,0,4,1,0,7,Blocks.GRAVEL);
		p.box(-2,0,8,0,0,9,Blocks.COARSE_DIRT);
		p.box(-1,0,-1,1,0,-1,BAND);
		p.box(-1,0,1,1,0,1,BAND);
		p.box(-2,1,-2,2,1,-2,ROUGH);
		p.box(-1,1,-1,1,1,-1,Blocks.MOSSY_STONE_BRICK_SLAB);
		p.put(2,1,0,STONE);
		p.put(1,1,0,Blocks.MOSSY_STONE_BRICK_SLAB);
		p.put(2,1,1,KEY);
		p.put(2,2,1,Blocks.LANTERN);
		for (int s:SIDES) {
			p.box(2*s,1,-1,2*s,5,-1,POST);
			p.put(2*s,1,-1,BAND);
			p.put(2*s,4,-1,NAIL);
			p.corbel(s,5,-1,Blocks.SPRUCE_STAIRS,s>0 ? Direction.EAST : Direction.WEST);
			p.box(s*3,6,-2,s*3,6,0,OAK);
			p.box(s*3,1,-2,s*4,1,-1,Blocks.AZALEA_LEAVES);
			p.put(s*4,1,0,Blocks.FLOWERING_AZALEA_LEAVES);
			p.put(s*3,2,-1,Blocks.FLOWERING_AZALEA_LEAVES);
		}
		p.box(-3,6,-1,3,6,-1,POST);
		p.box(-1,4,-1,1,4,-1,OAK);
		p.put(0,4,-1,COPPER);
		p.box(0,2,-1,0,3,-1,Blocks.IRON_CHAIN);
		p.hanging(0,1,-1);
		for (int x=-3;x<=3;x++) {
			p.stair(x,6,-2,Blocks.DARK_OAK_STAIRS,Direction.SOUTH);
			p.stair(x,6,0,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
			p.put(x,7,-1,Blocks.SPRUCE_SLAB);
		}
		p.put(-3,1,2,Blocks.WATER_CAULDRON);
		p.put(-4,1,2,Blocks.BARREL);
		p.put(-4,2,2,Blocks.POTTED_AZURE_BLUET);
		p.box(3,1,3,6,1,3,Blocks.AZALEA_LEAVES);
		p.put(5,2,3,Blocks.FLOWERING_AZALEA_LEAVES);
		p.put(6,1,2,Blocks.AZALEA_LEAVES);
		p.put(4,1,2,Blocks.CORNFLOWER);
	}
}
