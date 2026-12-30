package com.powers.realm.worldgen;

import net.minecraft.core.Direction.Axis;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.RedstoneSide;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;
import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.ANDESITE;
import static net.minecraft.world.level.block.Blocks.ANDESITE_SLAB;
import static net.minecraft.world.level.block.Blocks.ANDESITE_STAIRS;
import static net.minecraft.world.level.block.Blocks.BARREL;
import static net.minecraft.world.level.block.Blocks.BED;
import static net.minecraft.world.level.block.Blocks.BOOKSHELF;
import static net.minecraft.world.level.block.Blocks.BRICKS;
import static net.minecraft.world.level.block.Blocks.BRICK_WALL;
import static net.minecraft.world.level.block.Blocks.CAKE;
import static net.minecraft.world.level.block.Blocks.CALCITE;
import static net.minecraft.world.level.block.Blocks.CARPET;
import static net.minecraft.world.level.block.Blocks.CAULDRON;
import static net.minecraft.world.level.block.Blocks.CHISELED_BOOKSHELF;
import static net.minecraft.world.level.block.Blocks.CHISELED_COPPER;
import static net.minecraft.world.level.block.Blocks.COPPER_GRATE;
import static net.minecraft.world.level.block.Blocks.COPPER_ORE;
import static net.minecraft.world.level.block.Blocks.CRAFTING_TABLE;
import static net.minecraft.world.level.block.Blocks.CUT_COPPER;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_STAIRS;
import static net.minecraft.world.level.block.Blocks.DARK_PRISMARINE;
import static net.minecraft.world.level.block.Blocks.DIORITE;
import static net.minecraft.world.level.block.Blocks.DIRT;
import static net.minecraft.world.level.block.Blocks.DYED_TERRACOTTA;
import static net.minecraft.world.level.block.Blocks.FERN;
import static net.minecraft.world.level.block.Blocks.FLOWER_POT;
import static net.minecraft.world.level.block.Blocks.GLASS;
import static net.minecraft.world.level.block.Blocks.GRANITE;
import static net.minecraft.world.level.block.Blocks.GRANITE_SLAB;
import static net.minecraft.world.level.block.Blocks.GRASS_BLOCK;
import static net.minecraft.world.level.block.Blocks.HANGING_ROOTS;
import static net.minecraft.world.level.block.Blocks.HAY_BLOCK;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.LILY_PAD;
import static net.minecraft.world.level.block.Blocks.MOSSY_COBBLESTONE;
import static net.minecraft.world.level.block.Blocks.MOSSY_COBBLESTONE_SLAB;
import static net.minecraft.world.level.block.Blocks.MOSS_BLOCK;
import static net.minecraft.world.level.block.Blocks.MOSS_CARPET;
import static net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE;
import static net.minecraft.world.level.block.Blocks.POLISHED_DIORITE;
import static net.minecraft.world.level.block.Blocks.POTTED_FERN;
import static net.minecraft.world.level.block.Blocks.POTTED_WHITE_TULIP;
import static net.minecraft.world.level.block.Blocks.PRISMARINE;
import static net.minecraft.world.level.block.Blocks.PUMPKIN;
import static net.minecraft.world.level.block.Blocks.QUARTZ_BRICKS;
import static net.minecraft.world.level.block.Blocks.QUARTZ_PILLAR;
import static net.minecraft.world.level.block.Blocks.REDSTONE_LAMP;
import static net.minecraft.world.level.block.Blocks.REDSTONE_WIRE;
import static net.minecraft.world.level.block.Blocks.ROOTED_DIRT;
import static net.minecraft.world.level.block.Blocks.SEA_LANTERN;
import static net.minecraft.world.level.block.Blocks.SHORT_GRASS;
import static net.minecraft.world.level.block.Blocks.SMOKER;
import static net.minecraft.world.level.block.Blocks.SMOOTH_STONE;
import static net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_SLAB;
import static net.minecraft.world.level.block.Blocks.SPRUCE_STAIRS;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.STICKY_PISTON;
import static net.minecraft.world.level.block.Blocks.STONE;
import static net.minecraft.world.level.block.Blocks.STONE_PRESSURE_PLATE;
import static net.minecraft.world.level.block.Blocks.STRIPPED_DARK_OAK_LOG;
import static net.minecraft.world.level.block.Blocks.STRIPPED_SPRUCE_LOG;
import static net.minecraft.world.level.block.Blocks.STRIPPED_SPRUCE_WOOD;
import static net.minecraft.world.level.block.Blocks.TUFF;
import static net.minecraft.world.level.block.Blocks.WATER;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.AXIS;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.ATTACH_FACE;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.BED_PART;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.EAST_REDSTONE;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.NORTH_REDSTONE;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.SOUTH_REDSTONE;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.WEST_REDSTONE;

/** The rescue station was cut into the dry side of the river bluff. */
public final class BeaconShelter {
	public static final BlockPos PLATE = new BlockPos(1552,69,-441);
	public static final BlockPos LEVER = new BlockPos(1549,70,-437);
	public static final BlockPos EYE = new BlockPos(1540,71,-444);
	private static final Block RIB = STRIPPED_SPRUCE_WOOD;
	private static final Block STUD = CHISELED_COPPER.waxed().unaffected();
	private static final Block SKIN = CUT_COPPER.waxed().exposed();
	private static final Block GRATE = COPPER_GRATE.waxed().exposed();

	private BeaconShelter() {}

	static void paint(RealmLandscape land) {
		if (land.minX+15<1525 || land.minX>1559 || land.minZ+15<-449 || land.minZ>-421) return;
		var c = new KingdomCanvas(4,land.minX,land.minZ,land::state);
		var p = new KingdomLot(c,0,0,0);
		cavern(c);
		bluff(p);
		entry(p);
		salmon(p);
		quarters(p);
		shoring(p);
		machine(c);
	}

	// Each belt follows a fracture. The ribs left between the chambers
	// carry the roof over two short passages, a bench and a cold spring.
	private static int depth(int x,int z,int cx,int cz,int width,int length) {
		int u = Math.abs(x-cx), v = Math.abs(z-cz);
		return Math.min(Math.min(width-u,length-v),width+length-Math.min(width,length)/2-u-v);
	}

	private static int room(int x,int z) {
		int main = depth(x,z,1542,-437,5,6);
		int lab = depth(x,z,1552,-440,6,7);
		int beds = depth(x,z,1531,-439,5,5);
		int inn = depth(x,z,1532,-433,4,3);
		int passage = z>=-438 && z<=-435 && x>=1534 && x<=1549 ? 1 : -10;
		int door = z>=-432 && z<=-424 ? (z>=-429 ? 2 : 3)-Math.abs(x-1542) : -10;
		return Math.max(Math.max(main,lab),Math.max(Math.max(beds,inn),Math.max(passage,door)));
	}

	private static void cavern(KingdomCanvas c) {
		for (int z=Math.max(c.minZ,-448); z<=Math.min(c.minZ+15,-424); z++) {
			for (int x=Math.max(c.minX,1525); x<=Math.min(c.minX+15,1559); x++) {
				int d = room(x,z);
				int seam = 70 + Math.floorDiv(x-1533+2*(z+436),8);
				if (d<0) {
					if (room(x-1,z)<0 && room(x+1,z)<0 && room(x,z-1)<0 && room(x,z+1)<0) continue;
					c.box(x,69,z,x,76,z,x<1534 ? ANDESITE : STONE);
					c.box(x,Math.clamp(seam,69,75),z,x,Math.clamp(seam+2,69,76),z,GRANITE);
					if (x<1546) c.put(x,69,z,TUFF);
					continue;
				}
				int crown = 72 + Math.min(4,d);
				if (z>=-431 || x<=1536) crown = Math.min(crown,73);
				if (x>=1548 && x<=1556 && z>=-445 && z<=-436) crown = Math.max(crown,75);
				if (x>=1538 && x<=1546 && z<=-441 && z>=-443) crown = Math.max(crown,74);
				c.box(x,69,z,x,crown-1,z,AIR);
				c.put(x,crown,z,crown<=seam+2 ? GRANITE : x>1547 ? DIORITE : ANDESITE);
				Block floor = x<=1536 ? SPRUCE_PLANKS : x>=1547 ? POLISHED_DIORITE : ANDESITE;
				if (d==0) floor = x>=1540 ? GRANITE : TUFF;
				if (z>=-432 && Math.abs(x-1542)<=1) floor = z%4==0 ? POLISHED_ANDESITE : STONE;
				c.put(x,68,z,floor);
			}
		}
		c.box(1536,69,-441,1537,72,-439,ANDESITE);
		c.box(1538,69,-441,1538,70,-440,TUFF);
		c.stair(1538,69,-439,ANDESITE_STAIRS,NORTH);
		c.box(1547,69,-441,1547,72,-439,GRANITE);
		c.box(1546,69,-440,1546,70,-439,GRANITE);
		c.put(1546,69,-438,GRANITE_SLAB);
		c.box(1540,69,-431,1540,69,-430,MOSS_BLOCK);
		c.put(1540,70,-431,FERN);
		c.box(1544,69,-429,1544,70,-429,GRANITE);
		c.put(1544,69,-428,GRANITE_SLAB);
	}

	// A granite seam pitches down to the west and disappears into turf.
	// Each little ledge reaches back to the face of the hill at z=-424.
	private static void bluff(KingdomLot p) {
		int[] arch = {72,69,69,69,70,71,72,73,72,71,69,69,69,71,74,76,79};
		int[] crest = {80,80,79,77,76,76,75,75,75,76,76,78,79,81,81,83,83};
		for (int n=0;n<arch.length;n++) {
			int x=1535+n, cap=crest[n];
			p.box(x,arch[n],-423,x,cap-1,-423,STONE);
			p.box(x,Math.max(arch[n],cap-3),-423,x,cap-2,-423,GRANITE);
			p.put(x,cap,-423,n<6 || n>10 ? GRASS_BLOCK : MOSS_BLOCK);
		}
		p.box(1536,69,-422,1538,71,-422,TUFF);
		p.box(1537,72,-422,1539,72,-422,GRANITE);
		p.put(1538,73,-422,MOSS_BLOCK);
		p.put(1538,74,-422,FERN);
		p.put(1537,73,-422,MOSS_CARPET);
		p.put(1538,69,-421,MOSSY_COBBLESTONE_SLAB);
		p.box(1539,69,-422,1539,70,-422,ANDESITE);
		p.put(1539,71,-422,GRANITE_SLAB);
		p.box(1546,69,-422,1548,71,-422,ANDESITE);
		p.box(1545,72,-422,1548,73,-422,GRANITE);
		p.box(1546,74,-422,1547,74,-422,MOSS_BLOCK);
		p.put(1547,75,-422,SHORT_GRASS);
		p.put(1548,72,-421,MOSS_BLOCK);
		p.put(1548,73,-421,MOSS_CARPET);
		p.put(1547,69,-421,ANDESITE_SLAB);
		p.put(1540,71,-422,MOSSY_COBBLESTONE_SLAB);
		p.put(1541,72,-422,ANDESITE);
		p.put(1544,72,-422,GRANITE);
		p.put(1545,71,-422,GRANITE);
		p.put(1544,71,-422,GRANITE_SLAB);
		p.box(1537,81,-423,1541,82,-423,DIRT);
		p.box(1537,83,-423,1540,83,-423,GRASS_BLOCK);
		p.put(1539,84,-423,SHORT_GRASS);
		p.box(1540,80,-423,1542,81,-423,ROOTED_DIRT);
		p.put(1541,79,-423,HANGING_ROOTS);
		p.put(1542,79,-423,HANGING_ROOTS);
		p.box(1545,83,-423,1549,84,-423,DIRT);
		p.box(1547,82,-423,1549,82,-423,STONE);
		p.box(1545,85,-423,1549,85,-423,GRASS_BLOCK);
		p.put(1544,84,-423,GRASS_BLOCK);
		p.put(1546,86,-423,FERN);
		p.put(1547,81,-423,HANGING_ROOTS);
		for (int y=77;y<=81;y++) p.vine(1538,y,-422);
		for (int y=78;y<=84;y++) p.vine(1548,y,-422);
	}

	private static void entry(KingdomLot p) {
		// Low lintel under the roots. Daylight falls off before the hall,
		// but the copper eye can be seen from the threshold.
		for (int z : new int[]{-426,-432}) {
			for (int s : new int[]{-1,1}) {
				int x = 1542 + 2*s;
				p.box(x,69,z,x,71,z,RIB);
				p.put(x,69,z,MOSSY_COBBLESTONE);
				p.corbel(x-s,71,z,SPRUCE_STAIRS,s<0 ? WEST : EAST);
			}
			var log = STRIPPED_SPRUCE_LOG.defaultBlockState().setValue(AXIS,Axis.X);
			for (int x=1540; x<=1544; x++) p.c.state(x,72,z,log);
			p.put(1542,72,z,STUD);
		}
		p.put(1541,72,-425,RIB);
		p.hanging(1541,71,-425);
		p.put(1543,72,-433,RIB);
		p.hanging(1543,71,-433);
		p.box(1540,68,-436,1545,68,-436,POLISHED_ANDESITE);
		p.box(1542,68,-441,1542,68,-435,POLISHED_ANDESITE);
		p.put(1542,68,-436,STUD);
		p.put(1542,68,-441,GRATE);
	}

	// Little cuts of terracotta in the rock above the source. The fish
	// swims against the current, its folded tail just breaking the water.
	private static final String[] FISH = {
		"....oo...o",
		".rrroorr.o",
		"or*rorrror",
		".wwwoow..o",
		"...r......"
	};

	private static void salmon(KingdomLot p) {
		p.box(1538,69,-444,1547,74,-444,DARK_PRISMARINE);
		p.box(1538,69,-443,1547,73,-443,AIR);
		p.box(1538,74,-443,1547,74,-443,GRANITE);
		for (int row=0; row<FISH.length; row++) {
			for (int i=0; i<FISH[row].length(); i++) {
				Block chip = switch (FISH[row].charAt(i)) {
					case 'o' -> DYED_TERRACOTTA.orange();
					case 'r' -> DYED_TERRACOTTA.red();
					case 'w' -> CALCITE;
					case '*' -> STUD;
					default -> null;
				};
				if (chip!=null) p.put(EYE.getX()-2+i,EYE.getY()+2-row,EYE.getZ(),chip);
			}
		}
		p.box(1538,67,-443,1546,67,-443,PRISMARINE);
		p.put(1540,67,-443,SEA_LANTERN);
		p.put(1545,67,-443,SEA_LANTERN);
		p.box(1539,68,-443,1545,68,-443,WATER);
		p.box(1538,68,-442,1546,68,-442,CUT_COPPER.waxed().weathered());
		p.put(1539,69,-442,MOSS_CARPET);
		p.put(1545,69,-442,MOSS_CARPET);
		p.put(1541,69,-443,LILY_PAD);
	}

	private static void quarters(KingdomLot p) {
		// The rafters over the bunks are also shelves for the patients' personal effects.
		for (int z:new int[]{-443,-440,-437,-434}) {
			var rafter=STRIPPED_DARK_OAK_LOG.defaultBlockState().setValue(AXIS,Axis.X);
			for (int x=1527;x<=1536;x++) p.c.state(x,72,z,rafter);
			p.corbel(1528,71,z,SPRUCE_STAIRS,WEST);
			p.corbel(1534,71,z,DARK_OAK_STAIRS,EAST);
		}
		for (int z:new int[]{-443,-440,-437}) {
			p.box(1526,69,z,1526,72,z,RIB);
			p.box(1527,71,z,1527,72,z,STRIPPED_SPRUCE_WOOD);
		}
		p.box(1527,71,-443,1527,71,-437,SPRUCE_PLANKS);
		p.box(1527,69,-437,1530,69,-437,DARK_OAK_PLANKS);
		p.put(1528,70,-437,FLOWER_POT);
		p.put(1530,70,-437,Blocks.BOOKSHELF);
		p.put(1527,70,-437,Blocks.POTTED_ORANGE_TULIP);
		p.put(1527,70,-443,Blocks.CRAFTING_TABLE);
		p.box(1528,69,-443,1530,69,-443,SPRUCE_PLANKS);
		p.put(1529,70,-443,LANTERN);
		p.box(1530,69,-439,1531,69,-439,CARPET.orange());
		p.box(1531,69,-442,1531,69,-438,CARPET.orange());
		p.hanging(1532,71,-440);
		p.put(1533,72,-441,SPRUCE_SLAB);
		for (int z : new int[]{-442,-438}) {
			var bed = (z==-442 ? BED.orange() : BED.white()).defaultBlockState().setValue(HORIZONTAL_FACING,WEST);
			p.c.state(1528,69,z,bed.setValue(BED_PART,BedPart.HEAD));
			p.c.state(1529,69,z,bed.setValue(BED_PART,BedPart.FOOT));
			p.box(1527,69,z,1527,70,z,RIB);
			p.put(1529,71,z,SPRUCE_SLAB);
			p.corbel(1528,71,z,SPRUCE_STAIRS,WEST);
			p.box(1530,69,z-1,1530,69,z+1,CARPET.yellow());
		}
		p.box(1527,69,-441,1527,69,-439,SPRUCE_PLANKS);
		p.put(1527,70,-441,POTTED_FERN);
		p.put(1527,70,-440,LANTERN);
		p.box(1532,69,-443,1534,70,-443,BOOKSHELF);
		p.c.state(1533,70,-443,CHISELED_BOOKSHELF.defaultBlockState().setValue(HORIZONTAL_FACING,SOUTH));
		p.box(1533,69,-442,1534,69,-442,DARK_OAK_PLANKS);
		p.put(1533,70,-442,POTTED_WHITE_TULIP);
		p.stair(1533,69,-441,SPRUCE_STAIRS,SOUTH);
		p.box(1535,69,-441,1535,71,-441,RIB);
		p.put(1535,71,-440,RIB);
		p.hanging(1535,70,-440);
		p.box(1530,68,-435,1535,68,-435,STRIPPED_SPRUCE_WOOD);
		// First-aid stock on the dry ledge. A single open-fronted galley
		// shares the same hearth with both bunks.
		p.box(1529,69,-434,1529,69,-432,SPRUCE_PLANKS);
		p.put(1529,70,-433,PUMPKIN);
		p.put(1529,70,-432,LANTERN);
		p.put(1530,69,-431,CRAFTING_TABLE);
		p.c.state(1531,69,-431,SMOKER.defaultBlockState().setValue(HORIZONTAL_FACING,NORTH));
		p.box(1531,70,-431,1531,70,-430,BRICKS);
		p.box(1531,71,-431,1531,73,-431,BRICK_WALL);
		p.put(1532,69,-431,CAULDRON);
		p.c.state(1533,69,-431,BARREL.defaultBlockState().setValue(FACING,NORTH));
		p.put(1533,70,-431,CAKE);
		p.box(1534,69,-431,1534,70,-431,HAY_BLOCK);
		p.put(1534,69,-432,HAY_BLOCK);
		p.box(1533,69,-434,1534,69,-434,DARK_OAK_PLANKS);
		p.stair(1533,69,-433,SPRUCE_STAIRS,SOUTH);
		p.put(1534,70,-434,FLOWER_POT);
		p.stair(1535,69,-434,SPRUCE_STAIRS,EAST);
	}

	// The gallery props stop short of the ore-bearing wall. The remains
	// of a copper seam above the repair bench explain the spare fittings.
	private static void shoring(KingdomLot p) {
		for (int x : new int[]{1536,1547}) {
			for (int z : new int[]{-438,-434}) {
				p.box(x,69,z,x,72,z,RIB);
				p.put(x,69,z,ANDESITE);
				p.corbel(x,71,z==-438 ? -437 : -435,DARK_OAK_STAIRS,z==-438 ? NORTH : SOUTH);
			}
			var beam = STRIPPED_DARK_OAK_LOG.defaultBlockState().setValue(AXIS,Axis.Z);
			for (int z=-438; z<=-434; z++) p.c.state(x,72,z,beam);
			p.hanging(x,71,-436);
		}
		p.box(1554,69,-446,1556,69,-446,SMOOTH_STONE);
		p.box(1555,70,-446,1556,70,-446,COPPER_ORE);
		p.box(1556,71,-446,1557,72,-446,GRANITE);
		p.put(1556,71,-446,COPPER_ORE);
		p.box(1557,69,-445,1557,70,-443,ANDESITE);
		p.stair(1557,69,-442,ANDESITE_STAIRS,NORTH);
		p.box(1548,69,-446,1552,69,-446,POLISHED_DIORITE);
		p.put(1549,70,-446,LANTERN);
		p.put(1551,70,-446,GRATE);
		p.put(1552,70,-446,STAINED_GLASS.orange());
		p.stair(1550,69,-445,SPRUCE_STAIRS,SOUTH);
		p.box(1556,69,-437,1557,70,-436,GRANITE);
		p.box(1557,71,-437,1557,72,-436,COPPER_ORE);
		p.put(1556,71,-436,GRANITE_SLAB);
		p.put(1556,69,-435,GRANITE_SLAB);
	}

	private static void machine(KingdomCanvas c) {
		int x=PLATE.getX(), z=PLATE.getZ();
		for (int i=-4; i<=4; i++) for (int j=-4; j<=4; j++) {
			if (Math.abs(i)+Math.abs(j)>7) continue;
			Block tile = Math.abs(i)==4 || Math.abs(j)==4 ? POLISHED_DIORITE :
					Math.abs(i)==3 && Math.abs(j)==3 ? SKIN : QUARTZ_BRICKS;
			c.put(x+i,68,z+j,tile);
		}
		c.box(x-2,69,z-2,x+2,71,z-2,GLASS);
		c.box(x-2,72,z-2,x+2,72,z+2,GLASS);
		c.box(x-2,69,z+2,x+2,71,z+2,GLASS);
		c.box(x-1,69,z+2,x+1,71,z+2,AIR);
		for (int s : new int[]{-1,1}) {
			int side = x+3*s;
			c.box(x+2*s,69,z-1,x+2*s,71,z+1,GLASS);
			c.put(x+2*s,72,z,STAINED_GLASS.orange());
			c.box(side,69,z-1,side,71,z+1,QUARTZ_PILLAR);
			c.put(side,69,z,SKIN);
			c.put(side,70,z,GRATE);
			c.put(side,71,z,STUD);
			c.put(side,72,z-1,SEA_LANTERN);
			c.put(side,72,z+1,REDSTONE_LAMP);
			c.state(side,72,z,STICKY_PISTON.defaultBlockState().setValue(FACING,s<0?EAST:WEST));
			c.put(x+s,68,z-1,SEA_LANTERN);
			c.put(x+s,68,z+1,SEA_LANTERN);
			c.put(x+s,72,z,AIR);
		}
		c.put(x,68,z,REDSTONE_LAMP);
		c.put(x,69,z,STONE_PRESSURE_PLATE);
		c.put(x,71,z-2,SKIN);

		// The switch energises two orange shutters in the ceiling, well
		// above the plate. No moving part can reach or seal the doorway.
		c.put(x-3,69,z+3,QUARTZ_PILLAR);
		c.put(x-3,70,z+3,REDSTONE_LAMP);
		c.box(x-3,69,z+2,x-3,71,z+2,SKIN);
		c.state(LEVER.getX(),LEVER.getY(),LEVER.getZ(),Blocks.LEVER.defaultBlockState()
				.setValue(ATTACH_FACE,AttachFace.WALL).setValue(HORIZONTAL_FACING,SOUTH));
		var wire=REDSTONE_WIRE.defaultBlockState();
		var rise=wire.setValue(SOUTH_REDSTONE,RedstoneSide.SIDE).setValue(NORTH_REDSTONE,RedstoneSide.UP);
		c.state(x-3,71,z+3,rise);
		c.state(x-3,72,z+2,rise);
		c.state(x-3,73,z+1,wire.setValue(SOUTH_REDSTONE,RedstoneSide.SIDE).setValue(EAST_REDSTONE,RedstoneSide.SIDE));
		for (int i=-2;i<=3;i++) c.state(x+i,73,z+1,wire.setValue(EAST_REDSTONE,RedstoneSide.SIDE).setValue(WEST_REDSTONE,RedstoneSide.SIDE));
	}
}
