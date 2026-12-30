package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.List;

/** The sailmaker's little fold. The stained clock key is on the road side of the east post. */
public final class FerryFold {
	public static final BlockPos DIAL=new BlockPos(ColourKingdom.HUB_X+78,66,ColourKingdom.HUB_Z-24);
	static final BlockPos SIGN=DIAL.west(5);
	private static final Block BEAM=Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block COPPER=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block[] FLAGS={Blocks.WALL_BANNER.red(),Blocks.WALL_BANNER.orange(),
			Blocks.WALL_BANNER.yellow(),Blocks.WALL_BANNER.lime(),Blocks.WALL_BANNER.lightBlue(),
			Blocks.WALL_BANNER.blue(),Blocks.WALL_BANNER.purple()};

	private FerryFold() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(65,-30,79,-21)) return;
		var p=new KingdomLot(c,0,0,0);
		approach(c);
		rails(c);
		byre(c,p);
		stores(c,p);
		clock(c,p);
	}

	// Two worn tracks bend apart at the feed chest. The piglet runs west along the inside one.
	private static void approach(KingdomCanvas c) {
		String[] road={
				"         cmm   ",
				"    .g..mcmmccb",
				"gmmccmmmbmmmbmm",
				"cmmmmbmmmgcgg.c"
		};
		for (int i=0;i<road.length;i++) for (int j=0;j<road[i].length();j++) {
			int x=65+j,z=i-24;
			var paving=switch (road[i].charAt(j)) {
				case 'm' -> Blocks.PACKED_MUD;
				case 'b' -> Blocks.MUD_BRICKS;
				case 'c' -> Blocks.COARSE_DIRT;
				case 'g' -> Blocks.COBBLESTONE;
				case '.' -> Blocks.GRASS_BLOCK;
				default -> null;
			};
			if (paving==null) continue;
			c.put(x,0,z,paving);
			c.box(x,1,z,x,3,z,Blocks.AIR);
		}
		c.put(68,0,-23,Blocks.MOSS_BLOCK);
		c.put(68,1,-23,Blocks.FERN);
		c.put(69,1,-23,Blocks.DANDELION);
		c.put(67,0,-24,Blocks.GRASS_BLOCK);
		c.put(67,1,-24,Blocks.OXEYE_DAISY);
		c.put(68,0,-24,Blocks.ROOTED_DIRT);
		c.put(68,1,-24,Blocks.FLOWERING_AZALEA);
	}

	// Sink the bedding and the trough. A full bale inside the fence would let a pig jump the rails.
	private static void rails(KingdomCanvas c) {
		c.box(72,1,-30,78,2,-25,Blocks.AIR);
		for (int x=72;x<=78;x++) for (int z=-30;z<=-25;z++) {
			boolean end=x==72 || x==78,rail=z==-30 || z==-25;
			c.put(x,0,z,end || rail ? Blocks.GRASS_BLOCK
					: RealmLandscape.hash(x,z)%4==0 ? Blocks.COARSE_DIRT : Blocks.ROOTED_DIRT);
			if (end || rail) c.state(x,1,z,Blocks.BIRCH_FENCE.defaultBlockState()
					.setValue(BlockStateProperties.NORTH,end && z>-30)
					.setValue(BlockStateProperties.SOUTH,end && z<-25)
					.setValue(BlockStateProperties.WEST,rail && x>72)
					.setValue(BlockStateProperties.EAST,rail && x<78));
		}
		c.state(75,1,-25,Blocks.BIRCH_FENCE_GATE.defaultBlockState()
				.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.SOUTH));
		c.box(73,0,-29,74,0,-29,Blocks.HAY_BLOCK);
		c.put(75,0,-29,Blocks.WATER_CAULDRON);
		c.put(76,0,-27,Blocks.PACKED_MUD);
		c.put(77,0,-27,Blocks.MUD);
		c.put(74,2,-25,Blocks.LANTERN);
	}

	private static void byre(KingdomCanvas c,KingdomLot p) {
		for (int x:new int[]{72,78}) {
			p.box(x,2,-30,x,5,-30,Blocks.SPRUCE_LOG);
			p.box(x,2,-28,x,3,-28,Blocks.BIRCH_FENCE);
			p.box(x,4,-30,x,4,-28,BEAM);
			p.corbel(x,3,-29,Blocks.SPRUCE_STAIRS,Direction.NORTH);
		}
		// The north wall has an open vent between the oak sill and the straw loft.
		p.box(73,2,-30,77,2,-30,Blocks.STRIPPED_OAK_WOOD);
		for (int x=73;x<=77;x++) p.across(x,3,-30,Blocks.SPRUCE_FENCE);
		p.box(72,4,-30,78,4,-30,Blocks.SPRUCE_PLANKS);
		p.box(73,5,-30,77,5,-30,Blocks.HAY_BLOCK);
		p.put(76,5,-30,Blocks.BARREL);
		p.box(71,4,-28,79,4,-28,BEAM);
		p.box(74,4,-28,76,4,-28,Blocks.WOOL.orange());
		for (int x=71;x<=79;x++) {
			boolean trim=x==71 || x==79;
			p.put(x,6,-30,trim?Blocks.DARK_OAK_SLAB:Blocks.SPRUCE_SLAB);
			p.stair(x,5,-29,trim?Blocks.DARK_OAK_STAIRS:Blocks.SPRUCE_STAIRS,Direction.NORTH);
			p.put(x,5,-28,trim?Blocks.DARK_OAK_SLAB:Blocks.SPRUCE_SLAB);
			if (trim) {
				p.box(x,4,-30,x,4,-29,BEAM);
				p.put(x,5,-30,Blocks.DARK_OAK_PLANKS);
				p.hanging(x,3,-28);
			} else p.workstation(x,4,-27,FLAGS[x-72]);
		}
		p.put(71,5,-28,Blocks.AZALEA_LEAVES);
		p.put(71,5,-29,Blocks.FLOWERING_AZALEA_LEAVES);
		p.put(70,4,-29,Blocks.AZALEA_LEAVES);
		p.put(70,3,-29,Blocks.PALE_HANGING_MOSS);
	}

	private static void stores(KingdomCanvas c,KingdomLot p) {
		p.box(70,0,-26,71,0,-24,Blocks.COARSE_DIRT);
		p.box(70,1,-26,71,1,-25,Blocks.HAY_BLOCK);
		c.state(71,2,-26,Blocks.HAY_BLOCK.defaultBlockState().setValue(BlockStateProperties.AXIS,Direction.Axis.X));
		p.shutter(70,1,-24,Blocks.SPRUCE_TRAPDOOR);
		p.put(71,0,-24,Blocks.BRICKS);
		p.workstation(71,1,-24,Blocks.CHEST);
		p.put(71,2,-24,Blocks.AIR);
		p.put(72,0,-24,Blocks.PACKED_MUD);
		p.put(72,1,-24,Blocks.BARREL);
		p.put(72,2,-24,Blocks.POTTED_ORANGE_TULIP);
		p.put(73,2,-25,Blocks.OAK_PLANKS);
		p.put(73,3,-25,Blocks.SPRUCE_SLAB);
		p.workstation(73,2,-24,Blocks.BIRCH_WALL_SIGN);
		p.put(73,1,-24,Blocks.AIR);
		p.box(69,0,-29,71,0,-27,Blocks.GRASS_BLOCK);
		p.put(69,1,-27,Blocks.POPPY);
		p.put(70,1,-27,Blocks.FERN);
		p.put(70,1,-29,Blocks.AZALEA_LEAVES);
		p.put(71,1,-29,Blocks.FLOWERING_AZALEA_LEAVES);
		p.put(71,2,-29,Blocks.AZALEA_LEAVES);
		p.put(71,1,-28,Blocks.COMPOSTER);
		p.put(69,1,-25,Blocks.MOSS_BLOCK);
		p.put(69,2,-25,Blocks.ORANGE_TULIP);
	}

	static boolean inscribe(CompoundTag tag,BlockState state,int x,int y,int z) {
		if (!state.is(Blocks.BIRCH_WALL_SIGN) || x!=SIGN.getX() || y!=SIGN.getY() || z!=SIGN.getZ()
				|| state.getValue(BlockStateProperties.HORIZONTAL_FACING)!=Direction.SOUTH) return false;
		List<Component> lines=List.of(Component.literal("The third pig"),Component.literal("still breathes."),
				Component.literal("Wind a clock"),Component.literal("on the lapis."));
		tag.putString("id","minecraft:sign");
		tag.putBoolean("is_waxed",true);
		tag.store("front_text",SignText.CODEC,new SignText(lines,lines,DyeColor.BLACK,false));
		return true;
	}

	private static void clock(KingdomCanvas c,KingdomLot p) {
		p.box(77,0,-24,79,0,-24,Blocks.POLISHED_TUFF);
		p.put(79,0,-25,Blocks.GRASS_BLOCK);
		p.box(79,1,-25,79,6,-25,Blocks.SPRUCE_LOG);
		p.box(77,2,-25,78,6,-25,BEAM);
		p.put(78,1,-24,Blocks.CHISELED_TUFF_BRICKS);
		p.put(78,2,-24,Blocks.LAPIS_BLOCK);
		p.put(78,3,-24,Blocks.CHISELED_COPPER.waxed().exposed());
		for (int side:new int[]{-1,1}) {
			int x=78+side;
			var facing=side<0?Direction.EAST:Direction.WEST;
			p.stair(x,1,-24,Blocks.TUFF_BRICK_STAIRS,facing);
			p.put(x,2,-24,Blocks.STRIPPED_DARK_OAK_WOOD);
			p.corbel(x,3,-24,Blocks.DARK_OAK_STAIRS,facing);
			p.put(x,4,-24,COPPER);
			p.put(x,5,-24,Blocks.CALCITE);
			p.put(x,6,-24,COPPER);
			for (int z=-25;z<=-23;z++)
				p.stair(x,7,z,Blocks.CUT_COPPER_STAIRS.waxed().weathered(),facing);
		}
		p.put(78,4,-24,Blocks.CALCITE);
		p.put(78,5,-24,Blocks.OCHRE_FROGLIGHT);
		p.put(78,6,-24,Blocks.CALCITE);
		p.box(78,7,-25,78,7,-23,Blocks.CUT_COPPER.waxed().weathered());
		p.box(78,8,-25,78,8,-23,Blocks.DARK_OAK_SLAB);
		// A dark raised minute hand and a short westward hand read nine o'clock.
		var hand=Blocks.NETHER_BRICK_FENCE.defaultBlockState().setValue(BlockStateProperties.NORTH,true);
		c.state(78,6,-23,hand);
		c.state(78,5,-23,hand.setValue(BlockStateProperties.WEST,true));
		c.state(77,5,-23,hand.setValue(BlockStateProperties.EAST,true));
	}
}
