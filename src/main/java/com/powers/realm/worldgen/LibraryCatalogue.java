package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.GreatStacks.DARK;
import static com.powers.realm.worldgen.GreatStacks.GOLD;
import static com.powers.realm.worldgen.GreatStacks.HONEY;
import static com.powers.realm.worldgen.GreatStacks.PALE;
import static com.powers.realm.worldgen.GreatStacks.SIDES;
import static com.powers.realm.worldgen.GreatStacks.WALNUT;

/** The clerk's desk overlooks the two flights. Its match sits under the northern rose. */
public final class LibraryCatalogue {
	private static final BlockPos FLOOR=new BlockPos(ColourKingdom.HUB_X,RealmLandscape.FLOOR+GreatLibraryBank.RISE,
			ColourKingdom.HUB_Z-GreatLibraryBank.NORTH);
	public static final BlockPos DESK=FLOOR.offset(-6,2,-3);
	public static final BlockPos CABINET=FLOOR.offset(0,15,-32);

	private LibraryCatalogue() {}

	static void paint(KingdomCanvas c) {
		if (c.near(-7,-4,7,-2)) clerk(new KingdomLot(c,0,0,0));
		if (c.near(-4,-16,4,-16)) sill(c);
		if (c.near(-10,-34,10,-26)) gallery(new KingdomLot(c,0,-32,0));
	}

	private static void clerk(KingdomLot p) {
		p.put(-6,1,-3,Blocks.CUT_COPPER.waxed().oxidized());
		p.workstation(-6,2,-3,Blocks.LECTERN);
		p.put(-7,2,-3,Blocks.POTTED_WHITE_TULIP);
		p.put(-7,2,-4,Blocks.BARREL);
		p.put(-7,3,-4,Blocks.FLOWER_POT);
		p.put(-5,2,-3,Blocks.CARPET.white());
		// The other half of the lesson is a chart, folded back at the corner.
		p.put(6,2,-3,Blocks.CARTOGRAPHY_TABLE);
		p.put(5,2,-3,Blocks.STRIPPED_OAK_WOOD);
		p.put(5,3,-3,Blocks.CARPET.lightBlue());
		p.put(6,2,-4,Blocks.BOOKSHELF);
		p.put(7,2,-4,Blocks.BOOKSHELF);
		p.put(7,3,-4,Blocks.LANTERN);
	}

	private static Block hue(int index) {
		return switch (index) {
			case 0 -> Blocks.STAINED_GLASS.red();
			case 1 -> Blocks.STAINED_GLASS.orange();
			case 2 -> Blocks.STAINED_GLASS.yellow();
			case 3 -> Blocks.STAINED_GLASS.lime();
			case 4 -> Blocks.STAINED_GLASS.lightBlue();
			case 5 -> Blocks.STAINED_GLASS.blue();
			case 6 -> Blocks.STAINED_GLASS.purple();
			default -> throw new IllegalArgumentException();
		};
	}

	private static void sill(KingdomCanvas c) {
		// A skylight for the store doubles as the coloured threshold on the landing.
		for (int x=-3;x<=3;x++) {
			c.put(x,5,-16,Blocks.PEARLESCENT_FROGLIGHT);
			c.put(x,6,-16,hue(x+3));
		}
		for (int s:SIDES) c.put(4*s,6,-16,Blocks.CHISELED_COPPER.waxed().unaffected());
	}

	private static void gallery(KingdomLot p) {
		// The brass sightline ends at the handles. Keep a return behind the cabinet
		// and leave the full width of both upper gallery circuits for passing.
		for (int z=1;z<=6;z++) for (int s:SIDES)
			p.put(s*2,13,z,z==1 || z==6?Blocks.CUT_COPPER.waxed().exposed():Blocks.BIRCH_PLANKS);
		p.box(-3,14,0,3,16,0,WALNUT);
		p.box(-2,14,0,2,14,0,Blocks.STRIPPED_BIRCH_WOOD);
		p.box(-2,15,0,2,15,0,Blocks.BOOKSHELF);
		p.box(-2,16,0,2,16,0,PALE);
		p.workstation(0,15,0,Blocks.CHISELED_BOOKSHELF);
		p.put(0,17,0,GOLD);
		p.put(0,18,0,Blocks.DARK_OAK_SLAB);
		for (int s:SIDES) {
			int x=s*3;
			p.workstation(x,14,0,Blocks.BARREL);
			p.put(x,15,0,HONEY);
			p.shutter(x,15,1,Blocks.OAK_TRAPDOOR);
			p.put(x,16,0,Blocks.CHISELED_COPPER.waxed().oxidized());
			p.put(x,17,0,Blocks.DARK_OAK_SLAB);
			p.corbel(2*s,16,1,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
			p.put(s,17,0,Blocks.BIRCH_SLAB);
			p.stair(s*2,17,0,Blocks.DARK_OAK_STAIRS,s<0?Direction.EAST:Direction.WEST);
			panel(p.at(s*7,-1,0),s<0);
		}
	}

	private static void panel(KingdomLot p,boolean colour) {
		p.box(-3,15,0,3,23,0,WALNUT);
		p.box(-2,16,-1,2,22,-1,Blocks.PEARLESCENT_FROGLIGHT);
		for (int row=0;row<7;row++) {
			Block stripe=colour?hue(row):row%2==0?Blocks.STAINED_GLASS.black():Blocks.STAINED_GLASS.white();
			p.box(-2,22-row,0,2,22-row,0,stripe);
		}
		for (int s:SIDES) {
			p.box(3*s,14,0,3*s,24,0,DARK);
			p.box(3*s,16,1,3*s,22,1,Blocks.STRIPPED_OAK_WOOD);
			p.stair(3*s,15,1,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
			p.corbel(3*s,23,1,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
			p.put(3*s,19,1,Blocks.CHISELED_COPPER.waxed().exposed());
			p.put(3*s,14,1,WALNUT);
			p.put(s*2,23,1,HONEY);
		}
		p.box(-2,15,1,2,15,1,Blocks.DARK_OAK_SLAB);
		p.box(-1,23,1,1,23,1,PALE);
		p.put(0,23,1,Blocks.STRIPPED_BIRCH_WOOD);
	}
}
