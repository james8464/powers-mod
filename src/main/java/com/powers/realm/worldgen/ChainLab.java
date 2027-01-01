package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.ATTACH_FACE;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.AXIS;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.DOUBLE_BLOCK_HALF;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.EAST;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.WEST;

/** The counterweight below the winding bench. One hanging chain no longer reaches its socket. */
final class ChainLab {
	private ChainLab() {}

	static void build(KingdomLot p) {
		if (!p.near(28,-6,47,10)) return;
		var iron=Blocks.POLISHED_TUFF;
		var rust=Blocks.CUT_COPPER.waxed().exposed();
		var red=Blocks.RED_NETHER_BRICKS;
		var lamp=Blocks.OCHRE_FROGLIGHT;
		p.box(33,-20,-6,47,-3,10,Blocks.STONE_BRICKS);
		p.box(33,-19,-5,46,-4,9,Blocks.AIR);
		p.box(32,-20,-6,32,-13,10,Blocks.DEEPSLATE_BRICKS);
		p.box(33,-19,-6,33,-4,9,Blocks.STONE_BRICKS);
		p.box(34,-20,-5,46,-20,9,Blocks.SMOOTH_STONE);
		p.box(34,-20,3,45,-20,4,red);
		p.box(44,-20,5,45,-20,8,red);
		for(int z:new int[]{-5,4,9}) {
			p.box(34,-4,z,46,-4,z,Blocks.POLISHED_DEEPSLATE);
			for(int x:new int[]{34,46}) {
				int d=x==34?1:-1;
				p.box(x,-19,z,x,-5,z,Blocks.STRIPPED_PALE_OAK_WOOD);
				p.box(x,-19,z,x,-18,z,iron);
				p.put(x,-6,z,rust);
				for(int n=1;n<=3;n++) p.corbel(x+n*d,-4-n,z,Blocks.POLISHED_DEEPSLATE_STAIRS,
						d==1?Direction.WEST:Direction.EAST);
			}
		}
		// The three recessed gauges are visible over the stair rail.
		for(int x:new int[]{36,40,44}) {
			p.box(x,-18,-6,x,-7,-6,lamp);
			p.box(x,-18,-5,x,-7,-5,Blocks.STAINED_GLASS.orange());
			for(int y:new int[]{-17,-12,-7}) p.put(x,y,-5,Blocks.COPPER_GRATE.waxed().exposed());
			for(int dx:new int[]{-1,1}) {
				p.box(x+dx,-19,-5,x+dx,-5,-5,iron);
				p.put(x+dx,-12,-5,rust);
			}
		}
		instruments(p);
		stair(p);
		cradle(p);
		p.put(41,-20,4,Blocks.CHISELED_COPPER.waxed().exposed());
		hatch(p);
	}

	// A split dial above the door and a vertical fuse rack across from it.
	private static void instruments(KingdomLot p) {
		var brass=Blocks.CUT_COPPER.waxed().exposed();
		var grate=Blocks.COPPER_GRATE.waxed().exposed();
		var rim=Blocks.POLISHED_DEEPSLATE;
		var lamp=Blocks.OCHRE_FROGLIGHT;
		for(int z=-3;z<=3;z++) {
			int r=switch(Math.abs(z)) { case 3 -> 1; case 2 -> 2; default -> 3; };
			p.box(33,-10-r,z,33,-10+r,z,Blocks.RED_NETHER_BRICKS);
			for(int y=-r;y<=r;y++) {
				if(Math.abs(y)==r || Math.abs(z)==3) p.put(34,y-10,z,brass);
				else if(y==0 || z==0) p.put(34,y-10,z,rim);
				else p.put(33,y-10,z,lamp);
			}
			p.put(33,-15,z,brass);
			p.put(33,-14,z,rim);
		}
		for(int y=0;y<=2;y++) p.put(35,-10+y,-y,Blocks.SMOOTH_QUARTZ);
		p.put(35,-10,0,Blocks.CHISELED_COPPER.waxed().exposed());
		for(int z:new int[]{-3,1}) {
			p.box(34,-19,z,34,-15,z,rim);
			p.put(34,-16,z,brass);
			p.put(34,-19,z,Blocks.CHISELED_TUFF_BRICKS);
		}
		p.box(34,-15,-2,34,-15,0,grate);
		p.box(33,-16,-2,33,-16,0,lamp);
		p.box(33,-19,-1,33,-19,0,brass);
		p.box(47,-17,5,47,-6,8,rim);
		for(int z=6;z<=7;z++) {
			p.box(47,-16,z,47,-7,z,brass);
			p.box(47,-16,z,47,z==6?-8:-12,z,lamp);
			p.box(46,-16,z,46,-7,z,Blocks.STAINED_GLASS.red());
			for(int y:new int[]{-16,-11,-7}) p.put(46,y,z,grate);
		}
		for(int z:new int[]{5,8}) {
			p.box(46,-17,z,46,-6,z,Blocks.POLISHED_TUFF);
			p.put(46,-12,z,brass);
		}
		p.box(46,-18,5,46,-18,8,Blocks.POLISHED_DEEPSLATE_SLAB);
		p.box(46,-19,5,46,-19,8,rim);
		p.box(46,-10,-4,46,-10,3,brass);
		for(int z:new int[]{-3,0,3}) {
			p.box(46,-12,z,46,-11,z,Blocks.IRON_CHAIN);
			p.hanging(46,-13,z);
		}
	}

	private static void stair(KingdomLot p) {
		p.box(32,-11,6,33,-8,7,Blocks.AIR);
		p.box(34,-12,5,35,-12,8,Blocks.DARK_OAK_PLANKS);
		for(int z:new int[]{5,8}) for(int x=34;x<=35;x++)
			p.across(x,-11,z,Blocks.DARK_OAK_FENCE);
		for(int i=0;i<8;i++) {
			int x=36+i,y=-12-i;
			for(int z=6;z<=7;z++) p.stair(x,y,z,Blocks.DARK_OAK_STAIRS,Direction.WEST);
			for(int z:new int[]{5,8}) {
				p.put(x,y,z,Blocks.STRIPPED_DARK_OAK_WOOD);
				p.state(x,y+1,z,Blocks.DARK_OAK_FENCE.defaultBlockState().setValue(WEST,true)
						.setValue(EAST,i==0));
				if(i==0 || i==4 || i==7) {
					if(i<7) p.box(x,-19,z,x,y-1,z,Blocks.STRIPPED_SPRUCE_LOG);
					p.put(x,y+2,z,Blocks.LANTERN);
				}
			}
			p.box(x,y-1,6,x,y-1,7,Blocks.DARK_OAK_PLANKS);
		}
		p.box(35,-10,9,42,-9,9,Blocks.BOOKSHELF);
		p.box(35,-11,9,42,-11,9,Blocks.SPRUCE_PLANKS);
		p.box(37,-8,9,42,-8,9,Blocks.DARK_OAK_SLAB);
		p.box(34,-8,6,34,-8,7,Blocks.OCHRE_FROGLIGHT);
	}

	private static void cradle(KingdomLot p) {
		var brass=Blocks.CUT_COPPER.waxed().exposed();
		var band=Blocks.CHISELED_COPPER.waxed().exposed();
		var lamp=Blocks.OCHRE_FROGLIGHT;
		var arm=p.at(40,0,0);
		for(int i=0;i<4;i++) {
			var side=arm.at(0,0,i);
			side.box(-1,-20,2,1,-20,2,brass);
			side.put(0,-19,2,band);
			side.box(0,-4,0,0,-4,2,brass);
			side.put(0,-5,2,band);
			side.box(0,i==1?-12:-18,2,0,-6,2,Blocks.IRON_CHAIN);
			side.box(-1,-10,2,1,-10,2,brass);
			side.put(2,-10,2,band);
			side.put(1,-11,1,lamp);
			side.put(1,-12,1,Blocks.POLISHED_TUFF_SLAB);
			side.stair(1,-19,1,Blocks.POLISHED_TUFF_STAIRS,Direction.NORTH);
			side.put(0,-20,1,lamp);
		}
		arm.box(0,-9,0,0,-5,0,Blocks.IRON_CHAIN);
		arm.box(0,-12,0,0,-10,0,Blocks.REDSTONE_BLOCK);
		arm.put(0,-13,0,band);
		arm.box(0,-19,0,0,-18,0,Blocks.POLISHED_DEEPSLATE);
		arm.put(0,-17,0,Blocks.REDSTONE_BLOCK);
		arm.state(0,-16,0,Blocks.REDSTONE_LAMP.defaultBlockState().setValue(LIT,true));
		// The loose end and the service bench sit opposite the empty socket.
		p.state(37,-19,0,Blocks.IRON_CHAIN.defaultBlockState().setValue(AXIS,Direction.Axis.X));
		p.box(46,-19,-3,46,-19,2,Blocks.DARK_OAK_PLANKS);
		p.put(46,-18,-3,Blocks.POTTED_RED_MUSHROOM);
		p.put(46,-18,-2,Blocks.LANTERN);
		p.put(46,-18,1,Blocks.FLOWER_POT);
		p.put(46,-19,0,Blocks.SMITHING_TABLE);
		p.box(46,-16,-3,46,-16,2,Blocks.DARK_OAK_SLAB);
		p.box(46,-15,-2,46,-14,1,Blocks.BOOKSHELF);
		p.box(47,-13,-2,47,-13,1,lamp);
	}

	private static void hatch(KingdomLot p) {
		// A service shaft returns to the gallery, just west of the ten blue indicators.
		p.box(28,-20,-4,31,-13,0,Blocks.TUFF_BRICKS);
		p.box(29,-19,-2,31,-16,-1,Blocks.AIR);
		p.box(32,-19,-2,33,-18,-2,Blocks.AIR);
		p.put(29,-16,-2,Blocks.OCHRE_FROGLIGHT);
		p.state(30,-11,-2,Blocks.DARK_OAK_TRAPDOOR.defaultBlockState().setValue(HORIZONTAL_FACING,Direction.SOUTH));
		for(int y=-19;y<=-12;y++) p.state(30,y,-2,Blocks.LADDER.defaultBlockState()
				.setValue(HORIZONTAL_FACING,Direction.SOUTH));
		var door=Blocks.IRON_DOOR.defaultBlockState().setValue(HORIZONTAL_FACING,Direction.EAST);
		p.state(32,-19,-2,door);
		p.state(32,-18,-2,door.setValue(DOUBLE_BLOCK_HALF,DoubleBlockHalf.UPPER));
		p.put(32,-18,-1,Blocks.CUT_COPPER.waxed().exposed());
		p.put(32,-18,0,Blocks.REDSTONE_LAMP);
		p.put(33,-18,0,Blocks.STAINED_GLASS.red());
		for(Direction d:new Direction[]{Direction.WEST,Direction.EAST})
			p.state(32+d.getStepX(),-18,-1,Blocks.LEVER.defaultBlockState()
					.setValue(ATTACH_FACE,AttachFace.WALL).setValue(HORIZONTAL_FACING,d));
	}
}
