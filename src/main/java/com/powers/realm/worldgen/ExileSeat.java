package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.RailShape;

import static com.powers.realm.worldgen.RealmLandscape.hash;

/** Follow the woodcutters' track west out of the north cross lane in Yellow's camp.
 * The camp stands on a thin roof here. Stay west of the old cistern in the east. */
public final class ExileSeat {
	public static final BlockPos CHAIR=new BlockPos(821,74,-3143);
	public static final BlockPos LECTERN=CHAIR.offset(3,1,1);

	private static final Block OAK=Blocks.STRIPPED_OAK_WOOD, FIR=Blocks.SPRUCE_LOG;
	private static final Block BARK=Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block STONE=Blocks.STONE, ASH=Blocks.ANDESITE;
	private static final Block COBBLE=Blocks.COBBLESTONE, SCREE=Blocks.GRAVEL;
	private static final Block HAZEL=Blocks.GRANITE, CHALK=Blocks.DIORITE;
	private static final int FLOOR=-12;
	private ExileSeat() {}

	/** On the lower camp canvas, one block west of the usual patrol circuit. */
	static void paint(KingdomCanvas c) {
		if (!c.near(-32,-17,-7,15)) return;
		if (c.near(-32,-17,-20,2)) {
			talus(c);
			shoulders(c);
			woodcutters(c);
			passage(c);
			airshaft(c);
		}
		if (c.near(-22,-11,-7,5)) {
			chamber(c);
			boards(c);
			seat(new KingdomLot(c,-13,-7,0));
			supplies(new KingdomLot(c,-18,-4,3));
		}
		ExileRest.paint(c);
	}

	// Each column starts just beyond the western palisade. Two old rock ribs
	// prop up the crown of the opening, with a little heather on the soil above.
	private static final String[] BANK={
			"    1     ",
			" 11121    ",
			"1222211   ",
			"23243221  ",
			"345543221 ",
			"554443211 ",
			"65433321  ",
			"544332111 ",
			"2332211   ",
			"2222111   ",
			" 11221    ",
			"  111     ",
			"   1      "
	};

	private static void talus(KingdomCanvas c) {
		for (int j=0;j<BANK.length;j++) for (int i=0;i<BANK[j].length();i++) {
			char digit=BANK[j].charAt(i);
			if (digit==' ') continue;
			int x=-23-i,z=-17+j,h=digit-'0',seed=hash(x,z);
			for (int y=-3;y<h;y++) c.put(x,y,z,rock(x,y,z));
			boolean edge=h==1 || i>=4;
			Block stone=edge && seed%3==0?Blocks.GRASS_BLOCK:seed%7==1?SCREE:
					h>=5?STONE:seed%3==0?Blocks.MOSS_BLOCK:seed%5==0?Blocks.COARSE_DIRT:ASH;
			c.put(x,h,z,stone);
			if (stone==Blocks.GRASS_BLOCK && seed%5<3) c.put(x,h+1,z,Blocks.FERN);
			if (stone==ASH && seed%5==1) c.put(x,h+1,z,Blocks.ANDESITE_SLAB);
		}
	}

	// The camp enclosure is already in place. Bury the ends of the iron
	// palisade in the bank and bring the turf forward to the gravel edge.
	// The outer patrol track starts at -20, one pace clear of this rock.
	private static void shoulders(KingdomCanvas c) {
		shelf(c,-22,-16,3,Blocks.GRASS_BLOCK);
		shelf(c,-22,-15,4,Blocks.MOSS_BLOCK);
		shelf(c,-22,-14,4,Blocks.GRASS_BLOCK);
		shelf(c,-22,-13,5,Blocks.MOSS_BLOCK);
		shelf(c,-22,-12,5,Blocks.GRASS_BLOCK);
		shelf(c,-22,-11,5,Blocks.GRASS_BLOCK);
		shelf(c,-22,-10,4,Blocks.MOSS_BLOCK);
		shelf(c,-22,-9,4,Blocks.GRASS_BLOCK);
		shelf(c,-22,-8,4,Blocks.MOSS_BLOCK);
		shelf(c,-22,-7,4,Blocks.GRASS_BLOCK);
		shelf(c,-22,-6,3,Blocks.GRASS_BLOCK);
		shelf(c,-22,-5,3,Blocks.MOSS_BLOCK);
		shelf(c,-22,-4,3,Blocks.MOSSY_COBBLESTONE);

		shelf(c,-21,-16,2,Blocks.MOSSY_COBBLESTONE);
		shelf(c,-21,-15,2,Blocks.GRASS_BLOCK);
		shelf(c,-21,-14,3,Blocks.GRASS_BLOCK);
		shelf(c,-21,-13,2,SCREE);
		shelf(c,-21,-12,1,ASH);
		c.put(-21,3,-13,Blocks.MOSSY_COBBLESTONE_SLAB);
		c.put(-21,2,-12,Blocks.ANDESITE_SLAB);
		c.put(-21,4,-14,Blocks.FERN);
		c.put(-21,3,-15,Blocks.SHORT_GRASS);
		c.put(-22,6,-12,Blocks.FERN);
		c.put(-22,5,-14,Blocks.AZALEA_LEAVES);
		c.put(-22,5,-15,Blocks.OAK_LEAVES);
		c.put(-22,4,-16,Blocks.OAK_LEAVES);
		c.put(-21,4,-15,Blocks.OAK_LEAVES);
		c.put(-21,4,-13,Blocks.AZALEA_LEAVES);
		c.put(-21,4,-12,Blocks.ROOTED_DIRT);
		c.put(-21,5,-12,Blocks.OAK_LEAVES);
		c.put(-21,3,-12,Blocks.HANGING_ROOTS);
		c.put(-22,4,-6,Blocks.FERN);
		c.put(-22,5,-8,Blocks.OAK_LEAVES);
		c.put(-22,5,-9,Blocks.AZALEA_LEAVES);
		c.put(-22,5,-10,Blocks.OAK_LEAVES);
		c.put(-21,4,-9,Blocks.ROOTED_DIRT);
		c.put(-21,5,-9,Blocks.AZALEA_LEAVES);
		c.put(-21,3,-9,Blocks.HANGING_ROOTS);
		c.put(-23,6,-10,Blocks.OAK_LEAVES);
		c.put(-23,6,-12,Blocks.AZALEA_LEAVES);
		c.put(-23,7,-11,Blocks.OAK_LEAVES);
	}

	private static void shelf(KingdomCanvas c,int x,int z,int h,Block cap) {
		c.box(x,1,z,x,5,z,Blocks.AIR);
		for (int y=1;y<h;y++) c.put(x,y,z,rock(x,y,z));
		c.put(x,h,z,cap);
	}

	private static void woodcutters(KingdomCanvas c) {
		// Supported inclines over the cut logs serve as the two lifting skids.
		for (int z=-8;z<=-4;z++) {
			c.state(-22,1,z,FIR.defaultBlockState().setValue(BlockStateProperties.AXIS,Direction.Axis.Z));
			if (z==-4) {
				c.put(-22,2,z,COBBLE);
				continue;
			}
			c.state(-21,1,z,Blocks.OAK_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS,Direction.Axis.Z));
			c.state(-22,2,z,FIR.defaultBlockState().setValue(BlockStateProperties.AXIS,Direction.Axis.Z));
			if (z==-7 || z==-5)
				c.state(-21,2,z,Blocks.RAIL.defaultBlockState().setValue(BlockStateProperties.RAIL_SHAPE,RailShape.ASCENDING_WEST));
		}
		// Two crosspieces keep the lower logs from rolling into the lane.
		// Their sawn ends face the soldiers coming from the command tent.
		var cut=FIR.defaultBlockState().setValue(BlockStateProperties.AXIS,Direction.Axis.X);
		c.box(-23,1,-7,-23,2,-7,FIR);
		for (int x=-23;x<=-22;x++) {
			c.state(x,3,-8,cut);
			c.state(x,3,-7,Blocks.STRIPPED_OAK_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS,Direction.Axis.X));
		}
		c.state(-21,2,-8,cut);
		c.state(-21,1,-9,cut);
		c.put(-21,2,-9,Blocks.CARPET.red());
		c.put(-21,2,-6,Blocks.WOOL_SLAB.white());
		c.put(-21,1,-4,Blocks.OAK_SLAB);

		// Offset the lintel and leave the rock bed visible at the lip.
		c.box(-22,1,-11,-22,3,-10,Blocks.AIR);
		c.put(-22,3,-10,ASH);
		c.put(-22,2,-9,Blocks.MOSSY_COBBLESTONE);
		c.put(-22,3,-12,Blocks.MOSSY_COBBLESTONE);
		c.put(-22,2,-12,COBBLE);
		c.put(-22,4,-11,ASH);
		for (int x=-22;x<=-20;x++) {
			c.put(x,0,-11,x==-21?ASH:SCREE);
			c.put(x,0,-10,x==-20?Blocks.COARSE_DIRT:STONE);
		}
	}

	// A thin pale seam dips into the passage, well above the red intrusion
	// visible under the chair. The beds continue through the bends.
	private static Block rock(int x,int y,int z) {
		int course=3*y+x-z+Math.floorDiv(x+z,4);
		int n=hash(x+2*y,z-y);
		if (Math.abs(course+41)<=2) return n%5==0?STONE:HAZEL;
		if (Math.abs(course+29)<=1 || course==-31 && n%4==0) return n%3==0?ASH:CHALK;
		if (course<=-49 && n%4>0) return Blocks.TUFF;
		return Math.floorMod(course,13)<4?ASH:n%9==0?ASH:STONE;
	}

	private static void slot(KingdomCanvas c,int x,int y,int z,int height,Block base) {
		c.put(x,y,z,base);
		c.box(x,y+1,z,x,y+height,z,Blocks.AIR);
		c.put(x,y+height+1,z,rock(x,y+height+1,z));
	}

	private static void passage(KingdomCanvas c) {
		// The turf falls away just beyond the elbow. Continue the seam round
		// its western cheek so a soil face cannot protrude beside the torch.
		for (int x=-31;x<=-27;x++) for (int z=-12;z<=-8;z++)
			for (int y=-6;y<=0;y++) c.put(x,y,z,rock(x,y,z));
		// The narrow first cleft opens under a diagonal ledge on the left.
		for (int i=0;i<5;i++) {
			int x=-23-i;
			for (int z=-11;z<=-10;z++) {
				slot(c,x,-i,z,3+(i==3 || z==-11 && i==2?1:0),STONE);
				c.stair(x,-i,z,i==1 || z==-10 && i==3?Blocks.ANDESITE_STAIRS:
						i==4?Blocks.COBBLESTONE_STAIRS:Blocks.STONE_STAIRS,Direction.EAST);
			}
			if (i>0) slot(c,x,1-i,-12,i==2?3:2,i==3?SCREE:ASH);
			if (i>=2) slot(c,x,1-i,-9,i==4?3:1,i==3?Blocks.TUFF:STONE);
		}
		for (int x=-29;x<=-28;x++) for (int z=-11;z<=-9;z++)
			slot(c,x,-5,z,z==-10?5:4,z==-9?ASH:x==-28?STONE:SCREE);
		slot(c,-29,-4,-12,3,ASH);
		slot(c,-28,-4,-12,2,STONE);
		slot(c,-30,-4,-10,3,COBBLE);
		c.put(-30,-3,-10,Blocks.TORCH);

		// Another seven risers south. The left shoulder pinches in below an
		// old pit prop. Keep the two central tracks clear in both directions.
		for (int i=0;i<7;i++) {
			int z=-8+i,y=-5-i;
			for (int x=-29;x<=-28;x++) {
				slot(c,x,y,z,i==2 || x==-29 && i>3?4:3,STONE);
				c.stair(x,y,z,i==0 || i==4?Blocks.COBBLESTONE_STAIRS:
						i==1 || i==5 && x==-28?Blocks.STONE_STAIRS:Blocks.ANDESITE_STAIRS,Direction.NORTH);
			}
			if (i>0 && i<5) slot(c,-30,y+1,z,i==2?3:2,i==1?SCREE:STONE);
			if (i==1 || i>3) slot(c,-27,y+1,z,i==6?3:2,i==5?HAZEL:ASH);
		}
		c.box(-30,-10,-5,-30,-5,-5,BARK);
		c.box(-27,-10,-5,-27,-5,-5,BARK);
		c.box(-30,-4,-5,-27,-4,-5,BARK);
		c.put(-30,-3,-6,Blocks.HANGING_ROOTS);

		// The final turn lies outside the lantern's pool of light.
		for (int x=-29;x<=-23;x++) {
			slot(c,x,FLOOR,-1,x<-26?4:3,x%3==0?SCREE:STONE);
			if (x>=-27) slot(c,x,FLOOR,-2,x==-24?3:4,x<-25?ASH:STONE);
			if (x<=-26) slot(c,x,FLOOR,0,x==-27?4:3,ASH);
			if (x==-24 || x==-25) slot(c,x,FLOOR+1,0,2,HAZEL);
		}
		slot(c,-30,FLOOR+1,-1,3,ASH);
		slot(c,-29,FLOOR+1,1,2,STONE);
		c.put(-29,FLOOR+2,1,Blocks.TORCH);
		// The last granite step breaks up against the floorboards. A sliver
		// of the pale seam here and in the chamber links the two spaces.
		c.put(-25,FLOOR+1,0,Blocks.GRANITE_SLAB);
		c.put(-24,FLOOR+1,0,HAZEL);
		c.put(-26,FLOOR+2,-3,CHALK);
		slot(c,-25,FLOOR+1,-3,2,ASH);
		c.put(-24,FLOOR+2,-3,ASH);
		c.put(-23,FLOOR+3,-3,CHALK);
		c.put(-23,FLOOR+1,0,Blocks.ANDESITE_SLAB);
		c.put(-23,FLOOR+2,0,Blocks.AIR);
		c.put(-23,FLOOR+3,0,Blocks.AIR);
	}

	// A flush grating just outside the palisade. Middleworld has no skylight
	// propagation, so two cool lamps shine through milk glass in the north reveal.
	private static void airshaft(KingdomCanvas c) {
		for (int x=-26;x<=-23;x++) for (int z=-3;z<=0;z++) {
			boolean vent=x>=-25 && x<=-24 && z>=-2 && z<=-1;
			if (vent) {
				c.box(x,FLOOR+4,z,x,-2,z,Blocks.AIR);
				c.put(x,-1,z,Blocks.GLASS);
				c.put(x,0,z,Blocks.COPPER_GRATE.waxed().exposed());
			} else {
				c.box(x,-7,z,x,-3,z,ASH);
				c.put(x,-2,z,Blocks.MOSSY_COBBLESTONE);
				c.put(x,-1,z,Blocks.TUFF_BRICKS);
				c.put(x,0,z,x==-26 || z==-3?Blocks.MOSSY_COBBLESTONE:Blocks.POLISHED_TUFF);
			}
			c.put(x,1,z,Blocks.AIR);
		}
		for (int x=-25;x<=-24;x++) {
			c.put(x,-6,-4,Blocks.SEA_LANTERN);
			c.put(x,-6,-3,Blocks.STAINED_GLASS.white());
		}
		c.box(-23,FLOOR+4,-2,-23,FLOOR+4,-1,BARK);
	}

	// West edge, east edge and vault height of successive sections, from the
	// low seam behind the chair to the broken alcove near the far end.
	private static final int[][] CUT={
			{-14,-12,3},{-17,-11,4},{-17,-9,5},{-19,-9,6},{-20,-8,6},
			{-20,-8,7},{-19,-8,7},{-21,-8,7},{-21,-9,6},{-22,-8,6},
			{-22,-8,5},{-21,-8,5},{-19,-10,4},{-19,-10,4},{-18,-11,3},{-15,-13,2}
	};

	private static void chamber(KingdomCanvas c) {
		for (int j=0;j<CUT.length;j++) {
			int z=j-11,left=CUT[j][0],right=CUT[j][1],height=CUT[j][2];
			for (int x=Math.max(-22,c.minX);x<=Math.min(-7,c.minX+15);x++) {
				if (z<c.minZ || z>c.minZ+15) continue;
				int edge=Math.min(x-left,right-x);
				// The stone vein carries round the flanks and over the roof.
				if (edge<0) {
					if (edge>=-2) for (int y=FLOOR;y<=FLOOR+height;y++) c.put(x,y,z,rock(x,y,z));
					continue;
				}
				boolean aisle=z>=-2 && z<=-1 && x<=-15;
				int n=hash(x,z);
				int rise=!aisle && edge==0?1+n%2:0;
				int h=height-Math.max(0,3-edge)-rise;
				if (edge>=3 && x!=-13 && n%6==1) h--;
				h=Math.max(aisle?3:1,h);
				Block stone=rise>0?rock(x,rise+FLOOR,z):n%4==1?SCREE:n%7==0?Blocks.COARSE_DIRT:ASH;
				slot(c,x,FLOOR+rise,z,h,stone);
				if (rise!=0 && n%3==0) c.put(x,FLOOR+rise+1,z,Blocks.ANDESITE_SLAB);
			}
		}
		c.put(-11,-8,-9,Blocks.COBWEB);
		c.put(-20,-9,0,Blocks.COBWEB);
		c.put(-14,-11,3,Blocks.ANDESITE);
		c.put(-14,-10,3,Blocks.ANDESITE_SLAB);
		c.put(-18,-11,1,Blocks.COBBLESTONE_SLAB);
		c.put(-17,-11,1,Blocks.MOSSY_COBBLESTONE);
		c.put(-16,-11,2,Blocks.ANDESITE_SLAB);
	}

	private static void boards(KingdomCanvas c) {
		// Scavenged joists and three patches of lighter boards. Let the rock
		// break the floor line, especially where the rain has reached the door.
		for (int z=-8;z<=0;z++) {
			int left=z==-8?-17:z<=-3?-18:z==0?-16:-17;
			int right=z<-6?-10:z==-2?-10:-9;
			for (int x=left;x<=right;x++) {
				Block plank=x==left || x==right?BARK:z==-8 || z==-1 && x<-14?Blocks.OAK_PLANKS:
						x==-11 && z>-4 || z==-5 && x<-15?Blocks.OAK_PLANKS:Blocks.SPRUCE_PLANKS;
				c.put(x,FLOOR,z,plank);
				if (z==-7 || z==-3) c.put(x,FLOOR-1,z,FIR);
			}
		}
		c.put(-18,FLOOR,-1,Blocks.OAK_PLANKS);
		c.put(-12,FLOOR,1,BARK);
		c.put(-13,FLOOR,1,BARK);
		c.put(-14,FLOOR,1,BARK);
	}

	// The west watch brought its rolls down in three cases. Their ends step
	// up over the chair. The inner arch projects one full block past the books.
	private static void archive(KingdomLot p,int y) {
		var dark=Blocks.STRIPPED_DARK_OAK_WOOD;
		var brass=Blocks.CHISELED_COPPER.waxed().exposed();
		p.box(-1,y,-3,1,y+2,-3,ASH);
		p.box(-3,y,-2,3,y+5,-2,Blocks.DARK_OAK_PLANKS);
		p.put(0,y+3,-2,Blocks.WOOL.red());
		p.put(0,y+4,-2,Blocks.WOOL.yellow());
		p.put(0,y+4,-1,Blocks.COPPER_GRATE.waxed().exposed());
		p.put(0,y+5,-1,Blocks.BOOKSHELF);
		p.box(-1,y+4,0,1,y+5,0,Blocks.AIR);
		p.box(-2,y+6,-1,2,y+6,-1,dark);
		p.put(0,y+6,0,brass);
		p.box(-1,y+7,0,1,y+7,0,Blocks.TUFF_BRICKS);
		for (int s:new int[]{-1,1}) {
			var out=s<0?Direction.WEST:Direction.EAST;
			p.box(4*s,y,-1,4*s,y+4,-1,dark);
			p.put(4*s,y,0,Blocks.POLISHED_TUFF);
			p.box(4*s,y+1,0,4*s,y+3,0,dark);
			p.put(4*s,y+4,0,Blocks.CHISELED_TUFF_BRICKS);
			p.box(2*s,y,-1,3*s,y,-1,BARK);
			p.box(3*s,y+1,-1,3*s,y+3,-1,Blocks.BOOKSHELF);
			p.box(2*s,y+1,-1,2*s,y+4,-1,Blocks.BOOKSHELF);
			p.corbel(s,y+3,-1,Blocks.DARK_OAK_STAIRS,out);
			p.box(s,y+4,-1,s,y+5,-1,Blocks.BOOKSHELF);
			p.put(3*s,y+4,-1,dark);
			p.put(2*s,y+5,-1,dark);
			p.corbel(3*s,y+4,0,Blocks.DARK_OAK_STAIRS,out);
			p.put(3*s,y+5,0,dark);
			p.corbel(2*s,y+5,0,Blocks.DARK_OAK_STAIRS,out);
			p.put(2*s,y+6,0,dark);
			p.corbel(s,y+6,0,Blocks.DARK_OAK_STAIRS,out);

			// Carry the hewn rib across to the old chain. The lower of the
			// two side lamps falls directly over the reader's right shoulder.
			p.box(4*s,y+4,1,4*s,y+4,2,BARK);
			if (s>0) p.put(4*s,y+3,1,Blocks.IRON_CHAIN);
			p.hanging(4*s,y+(s>0?2:3),1);
			p.put(4*s,y+5,2,Blocks.TUFF_BRICKS);
			p.corbel(3*s,y+5,2,Blocks.TUFF_BRICK_STAIRS,out);
			p.put(3*s,y+6,2,s<0?ASH:Blocks.POLISHED_TUFF);
			p.corbel(2*s,y+6,2,Blocks.POLISHED_ANDESITE_STAIRS,out);
			p.box(2*s,y+7,2,0,y+7,2,Blocks.TUFF_BRICKS);
			p.box(2*s,y-1,1,2*s,y-1,4,dark);
			p.put(2*s,y-1,5,brass);
		}
		p.put(0,y+7,2,Blocks.CHISELED_TUFF_BRICKS);
		p.put(-3,y,0,BARK);
		p.put(-3,y+1,0,Blocks.POTTED_FERN);
	}

	private static void seat(KingdomLot p) {
		int y=FLOOR+1;
		archive(p,y);
		// Cut ends stand proud of the back. The same red binding used for
		// the stacked timber here holds two strips of salvaged tent cloth.
		for (int s:new int[]{-1,1}) {
			p.box(s,y,-1,s,y+2,-1,FIR);
			p.put(s,y,0,OAK);
			p.put(s,y+1,0,Blocks.SPRUCE_SLAB);
			p.shutter(s,y,1,Blocks.SPRUCE_TRAPDOOR);
			p.put(s,y,2,Blocks.CARPET.red());
			p.put(s,y,3,Blocks.CARPET.white());
			p.put(s,y,4,Blocks.CARPET.red());
			p.put(s,y,5,Blocks.CARPET.red());
		}
		p.box(0,y,-1,0,y+2,-1,BARK);
		p.put(0,y+3,-1,Blocks.OAK_SLAB);
		p.stair(0,y,0,Blocks.SPRUCE_STAIRS,Direction.NORTH);
		p.corbel(0,y+2,-1,Blocks.OAK_STAIRS,Direction.NORTH);
		p.box(0,y,1,0,y,5,Blocks.CARPET.red());
		p.put(0,y,3,Blocks.CARPET.white());
		p.workstation(3,y,1,Blocks.BARREL);
		p.workstation(3,y+1,1,Blocks.LECTERN);
		p.put(2,y,0,Blocks.SPRUCE_SLAB);
		p.put(3,y,0,BARK);
		p.put(3,y+1,0,Blocks.FLOWER_POT);
		p.box(0,y+5,2,0,y+6,2,Blocks.IRON_CHAIN);
		p.hanging(0,y+4,2);
	}

	private static void supplies(KingdomLot p) {
		// Against the west wall a few upright casks and a second tier set on
		// their sides. Leave the first one clear to open from the short aisle.
		int y=FLOOR+1;
		p.put(2,y,0,BARK);
		for (int i=-1;i<=1;i++) p.c.state(-18,y,-4-i,Blocks.BARREL.defaultBlockState()
				.setValue(BlockStateProperties.FACING,Direction.UP));
		p.workstation(0,y+1,0,Blocks.BARREL);
		p.workstation(1,y+1,0,Blocks.BARREL);
		p.workstation(-1,y,1,Blocks.BARREL);
		p.put(1,y,1,Blocks.SPRUCE_PLANKS);
		p.put(1,y+1,1,Blocks.SPRUCE_SLAB);
		p.put(2,y,1,Blocks.CRAFTING_TABLE);
		p.put(3,y,1,Blocks.OAK_SLAB);
		p.put(2,y+1,0,Blocks.HAY_BLOCK);
		p.put(3,y,0,Blocks.HAY_BLOCK);
		p.put(4,y,0,Blocks.OAK_SLAB);
	}
}
