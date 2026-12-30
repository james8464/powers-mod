package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** Three open sick bays around a glazed chart of the ferries. */
final class RefugeInfirmary {
	private static final int[] SIDES={-1,1};
	private static final Block ASH=Blocks.STRIPPED_PALE_OAK_WOOD, BONE=Blocks.PALE_OAK_PLANKS;
	private static final Block SILL=Blocks.STRIPPED_BIRCH_WOOD, TEAL=Blocks.CUT_COPPER.waxed().oxidized();
	private static final Block BUTTON=Blocks.CHISELED_COPPER.waxed().unaffected();
	private static final Block PLINTH=Blocks.POLISHED_DIORITE, RIB=Blocks.PALE_OAK_STAIRS;
	private static final int[] GABLE={16,15,14,13,12,11,10,9,9};
	private static final int[] TILES={11,10,9,9,8,8,7,7,6};

	private RefugeInfirmary() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-20,63,20,85)) return;
		var p=new KingdomLot(c,0,0,0);
		if (c.near(-18,63,18,83)) porch(p);
		if (c.near(-8,65,8,85)) nave(p);
		for (int s:SIDES) if (p.near(6*s,68,20*s,84)) wing(p,s);
		if (c.near(-17,74,-7,81)) {
			cot(p,-15,Blocks.BED.white(),Blocks.POTTED_CORNFLOWER);
			cot(p,-10,Blocks.BED.lightBlue(),Blocks.POTTED_AZURE_BLUET);
			p.stair(-17,2,77,RIB,WEST);
			p.put(-17,2,76,SILL);
			p.put(-17,3,76,Blocks.LANTERN);
			p.box(-9,2,76,-8,2,76,Blocks.CARPET.lightBlue());
		}
		if (c.near(7,74,17,81)) {
			cot(p,15,Blocks.BED.white(),Blocks.POTTED_LILY_OF_THE_VALLEY);
			pharmacy(p);
		}
		if (c.near(-5,82,5,84)) chart(c);
	}

	private static void porch(KingdomLot p) {
		p.box(-18,1,69,18,1,82,PLINTH);
		p.box(-17,1,70,17,1,81,Blocks.BIRCH_PLANKS);
		p.box(-6,1,81,6,1,83,PLINTH);
		p.box(-2,0,63,2,0,67,Blocks.ANDESITE);
		for (int x=-3;x<=3;x++) {
			p.stair(x,1,68,Blocks.POLISHED_DIORITE_STAIRS,SOUTH);
			p.box(x,1,69,x,1,81,Math.abs(x)==3?SILL:Blocks.SMOOTH_QUARTZ);
		}
		p.box(-1,0,63,1,0,67,Blocks.SMOOTH_STONE);
		for (int s:SIDES) {
			p.box(4*s,1,67,4*s,1,68,Blocks.DIORITE_SLAB);
			p.put(4*s,1,68,Blocks.CHISELED_TUFF);
			p.put(4*s,2,68,Blocks.LANTERN);
			p.box(7*s,1,68,16*s,1,68,Blocks.MOSS_BLOCK);
			p.box(7*s,1,67,16*s,1,67,Blocks.POLISHED_DIORITE_SLAB);
			p.put(7*s,2,68,Blocks.AZALEA);
			p.put(8*s,2,68,Blocks.WHITE_TULIP);
			p.put(10*s,2,68,Blocks.AZURE_BLUET);
			p.put(13*s,2,68,Blocks.FLOWERING_AZALEA);
			p.put(15*s,2,68,s<0?Blocks.PINK_TULIP:Blocks.WHITE_TULIP);
			p.put(16*s,2,68,Blocks.AZALEA_LEAVES);
			for (int x=7;x<=17;x++) {
				p.across(s*x,2,69,Blocks.PALE_OAK_FENCE);
				if (x==9 || x==15) p.put(x*s,3,69,Blocks.CARPET.white());
			}
			p.box(s*5,1,70,s*5,1,80,TEAL);
			p.box(s*6,1,74,s*17,1,74,SILL);
			for (int x:new int[]{6,12,18}) {
				int a=x*s;
				p.box(a,2,69,a,5,69,ASH);
				p.put(a,2,69,Blocks.CHISELED_QUARTZ_BLOCK);
				p.put(a,5,69,TEAL);
				p.corbel(a,5,68,RIB,SOUTH);
				if (x<18) p.corbel(a+s,5,69,RIB,s<0?EAST:WEST);
				if (x>6) p.corbel(a-s,5,69,RIB,s<0?WEST:EAST);
			}
			p.box(6*s,6,69,18*s,6,69,ASH);
			p.hanging(9*s,5,69);
			p.hanging(15*s,5,69);
		}
	}

	private static void nave(KingdomLot p) {
		// Lift the central roof above the wings so the seven lights can be read from the gate.
		for (int x=-8;x<=8;x++) {
			int a=Math.abs(x), y=GABLE[a];
			if (a<=6) {
				p.box(x,2,83,x,y-1,83,Blocks.STRIPPED_DARK_OAK_WOOD);
				p.box(x,2,84,x,y-1,84,BONE);
				if (y>10) p.box(x,10,67,x,y-1,67,ASH);
			}
			if (a==0) {
				p.box(0,y,65,0,y,85,TEAL);
				p.box(0,y+1,66,0,y+1,84,Blocks.DEEPSLATE_TILE_SLAB);
				continue;
			}
			for (int z=66;z<=85;z++) {
				Block tile=z==66||z==85?RIB:z==67||z==84?Blocks.DARK_PRISMARINE_STAIRS:Blocks.DEEPSLATE_TILE_STAIRS;
				p.stair(x,y,z,tile,x<0?EAST:WEST);
			}
		}
		p.box(-6,9,67,6,9,67,SILL);
		p.box(0,10,66,0,15,66,Blocks.STRIPPED_BIRCH_LOG);
		p.put(0,12,66,Blocks.SEA_LANTERN);
		p.put(0,12,65,Blocks.COPPER_GRATE.waxed().oxidized());
		for (int s:SIDES) {
			int x=s*6;
			p.box(x,6,67,x,9,84,BONE);
			p.box(x,6,69,x,9,69,ASH);
			p.box(x,2,81,x,9,82,ASH);
			p.put(x,3,81,BUTTON);
			p.corbel(x,8,68,RIB,SOUTH);
			p.box(x,9,66,x,9,67,TEAL);
			for (int i=1;i<=4;i++) p.put((5-i)*s,9+i,66,SILL);
			p.box(4*s,7,67,4*s,8,67,Blocks.IRON_CHAIN);
			p.hanging(4*s,6,67);
			p.box(s*4,2,81,s*5,2,81,Blocks.BIRCH_SLAB);
			p.box(s*4,2,77,s*4,2,79,Blocks.CARPET.cyan());
		}
	}

	private static void wing(KingdomLot p,int s) {
		int end=s*18;
		for (int z=68;z<=84;z++) {
			int y=TILES[Math.abs(z-76)];
			if (z>=69 && z<=82) p.box(end,2,z,end,y-1,z,ASH);
			for (int i=7;i<=20;i++) {
				if (i<=8 && y<GABLE[i]) p.box(i*s,y,z,i*s,GABLE[i]-1,z,ASH);
				if (z==76) p.put(i*s,y,z,i==20?BUTTON:TEAL);
				else p.stair(i*s,y,z,i==20?RIB:i==19?Blocks.DARK_PRISMARINE_STAIRS:
						Blocks.DEEPSLATE_TILE_STAIRS,z<76?SOUTH:NORTH);
			}
		}
		p.box(end,6,69,end,6,82,SILL);
		var side=p.at(end,75,s<0?1:3);
		for (int u=-4;u<=4;u++) if (u!=0)
			for (int y=3;y<=5;y++) side.across(u,y,0,Blocks.GLASS_PANE);
		side.put(0,8,0,Blocks.SEA_LANTERN);
		side.put(0,8,1,Blocks.COPPER_GRATE.waxed().oxidized());
		side.box(-2,7,1,2,7,1,Blocks.PALE_OAK_SLAB);
		for (int u:new int[]{-5,5}) side.corbel(u,5,1,RIB,NORTH);
		for (int u=-3;u<=3;u++) side.put(u,10-Math.abs(u),1,SILL);
		p.box(7*s,2,82,17*s,7,82,BONE);
		p.box(7*s,6,82,17*s,6,82,SILL);
		for (int x=7;x<=17;x++) {
			if (x==7 || x==12 || x==17) {
				p.box(x*s,2,82,x*s,5,82,ASH);
				continue;
			}
			for (int y=3;y<=5;y++) p.across(x*s,y,82,Blocks.STAINED_GLASS_PANE.lightBlue());
			p.shutter(x*s,2,83,Blocks.BIRCH_TRAPDOOR);
		}
		// The galleries face the centre aisle, with curtains separating patients.
		for (int z:new int[]{74,81}) {
			p.box(s*6,6,z,s*18,6,z,SILL);
			p.box(s*6,2,z,s*6,5,z,ASH);
			p.box(12*s,2,z,12*s,5,z,ASH);
			for (int x:new int[]{9,15}) p.hanging(x*s,5,z);
		}
		p.box(12*s,6,74,12*s,6,81,ASH);
		for (int x:new int[]{6,12,18}) {
			p.box(x*s,7,74,x*s,8,74,ASH);
			p.box(x*s,7,76,x*s,10,76,SILL);
			p.box(x*s,6,75,x*s,6,77,ASH);
			p.corbel(x*s,7,75,RIB,SOUTH);
			p.corbel(x*s,7,77,RIB,NORTH);
		}
		p.box(12*s,5,75,12*s,5,80,Blocks.WOOL.white());
		p.box(12*s,2,78,12*s,4,80,Blocks.WOOL.white());
		p.box(12*s,2,76,12*s,4,77,Blocks.STAINED_GLASS.white());
		p.box(12*s,2,75,12*s,4,75,Blocks.WOOL.lightBlue());
	}

	private static void cot(KingdomLot p,int x,Block bed,Block flower) {
		var linen=bed.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,SOUTH);
		p.c.state(x,2,79,linen.setValue(BlockStateProperties.BED_PART,BedPart.FOOT));
		p.c.state(x,2,80,linen.setValue(BlockStateProperties.BED_PART,BedPart.HEAD));
		p.box(x-1,2,81,x+1,2,81,SILL);
		p.put(x,3,81,Blocks.PALE_OAK_SLAB);
		p.corbel(x+1,2,80,RIB,SOUTH);
		p.put(x+1,3,80,flower);
		p.box(x-1,2,78,x+1,2,78,Blocks.CARPET.white());
		p.stair(x-1,2,76,Blocks.BIRCH_STAIRS,NORTH);
	}

	private static void pharmacy(KingdomLot p) {
		p.box(7,2,80,11,2,80,PLINTH);
		p.put(7,2,80,Blocks.WATER_CAULDRON);
		p.put(8,2,80,Blocks.CRAFTING_TABLE);
		p.put(9,3,80,Blocks.POTTED_FERN);
		p.put(10,3,80,Blocks.BREWING_STAND);
		p.at(11,80,2).workstation(0,2,0,Blocks.BARREL);
		p.box(7,4,81,11,4,81,Blocks.BIRCH_SLAB);
		p.box(7,2,76,7,3,77,Blocks.BOOKSHELF);
		p.put(7,4,76,Blocks.LANTERN);
		p.put(7,4,77,Blocks.POTTED_RED_MUSHROOM);
		p.stair(11,2,77,RIB,EAST);
	}

	// Read facing south. Each glass compass point is lit from behind, with the
	// white spoke marking the shelter beneath the southern gate.
	private static final String[] ROSE={
			"    +++    ",
			"  ++rRr++  ",
			" +Vv r oO+ ",
			" +vv.r.oo+ ",
			"+i.. r ..y+",
			"+Iiii@yyyY+",
			"+i.. w ..y+",
			" +bb.w.gg+ ",
			" +Bb w gG+ ",
			"  ++wWw++  ",
			"    +++    "
	};

	private static void chart(KingdomCanvas c) {
		var glass=Blocks.STAINED_GLASS;
		var ink=Blocks.WOOL;
		for (int j=0;j<11;j++) for (int i=0;i<11;i++) {
			int x=5-i,y=12-j;
			char ch=ROSE[j].charAt(i);
			if (ch==' ') continue;
			boolean lamp=Character.isUpperCase(ch);
			Block b=switch (Character.toLowerCase(ch)) {
				case 'r' -> lamp?glass.red():ink.red();
				case 'o' -> lamp?glass.orange():ink.orange();
				case 'y' -> lamp?glass.yellow():ink.yellow();
				case 'g' -> lamp?glass.green():ink.green();
				case 'b' -> lamp?glass.lightBlue():ink.lightBlue();
				case 'i' -> lamp?glass.blue():ink.blue();
				case 'v' -> lamp?glass.purple():ink.purple();
				case 'w' -> lamp?glass.white():ink.white();
				case '@' -> BUTTON;
				case '+' -> SILL;
				default -> Blocks.SMOOTH_SANDSTONE;
			};
			if (lamp) c.put(x,y,83,Blocks.SEA_LANTERN);
			c.put(x,y,82,b);
		}
	}
}
