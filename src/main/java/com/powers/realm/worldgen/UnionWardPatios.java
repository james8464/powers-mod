package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.UnionWardTimber.BEAM;
import static com.powers.realm.worldgen.UnionWardTimber.BOTH;
import static com.powers.realm.worldgen.UnionWardTimber.COPPER;
import static com.powers.realm.worldgen.UnionWardTimber.CUT;
import static com.powers.realm.worldgen.UnionWardTimber.OAK;
import static com.powers.realm.worldgen.UnionWardTimber.POST;
import static com.powers.realm.worldgen.UnionWardTimber.SILL;
import static com.powers.realm.worldgen.UnionWardTimber.SLAB;
import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;

final class UnionWardPatios {
	private UnionWardPatios() {}

	static void paint(KingdomCanvas c) {
		var p=new KingdomLot(c,0,0,0);
		if (c.near(-56,56,-20,85)) {
			washday(p);
			cider(p);
		}
		if (c.near(-57,30,-13,41)) inn(p);
		if (c.near(-116,12,-65,41)) shops(p);
		if (c.near(-110,45,-62,82)) trades(p);
		if (c.near(-99,78,-13,103)) gardens(p);
	}

	private static void gate(KingdomLot p,int left,int right) {
		for (int i=-left;i<=right;i++) {
			p.put(i,0,0,i==0?CUT:SILL);
			if (i==0) p.workstation(0,1,0,Blocks.SPRUCE_FENCE_GATE);
			else if (i==-left || i==right || Math.abs(i)==1) p.put(i,1,0,POST);
			else p.across(i,1,0,Blocks.SPRUCE_FENCE);
		}
		p.put(-left,2,0,Blocks.LANTERN);
		p.put(right,2,0,Blocks.POTTED_POPPY);
	}

	private static void flags(KingdomLot p,int x0,int z0,int x1,int z1,Block stone) {
		for (int x=x0;x<=x1;x++) for (int z=z0;z<=z1;z++) {
			boolean end=x==x0 || x==x1;
			if (end && (z==z0 || z==z1)) continue;
			int h=hash(x,z);
			p.put(x,0,z,h%9==0?Blocks.ANDESITE:h%6==0?SILL:h%7==0?Blocks.CRACKED_STONE_BRICKS:stone);
		}
	}

	private static void border(KingdomLot p,int width,Block flower) {
		for (int x=0;x<width;x++) {
			p.put(x,0,0,Blocks.MOSS_BLOCK);
			p.put(x,1,0,x==0 || x==width-1?Blocks.FLOWERING_AZALEA_LEAVES:x%4==1?Blocks.FERN:flower);
			p.put(x,0,1,x%3==0?Blocks.COARSE_DIRT:Blocks.PACKED_MUD);
		}
	}

	private static void washday(KingdomLot p) {
		flags(p,-28,64,-21,75,Blocks.PACKED_MUD);
		gate(p.at(-21,70,3),5,6);
		border(p.at(-27,63,0),7,Blocks.AZURE_BLUET);
		border(p.at(-26,75,2),3,Blocks.POPPY);
		border(p.at(-22,75,1),7,Blocks.OXEYE_DAISY);
		for (int z=65;z<=72;z++) p.put(-28,0,z,Blocks.POLISHED_ANDESITE);
		// A pair of shirts air over the old back step.
		p.box(-26,1,65,-26,4,65,POST);
		p.box(-22,1,65,-22,4,65,POST);
		for (int x=-25;x<=-23;x++) {
			p.across(x,4,65,Blocks.DARK_OAK_FENCE);
			if (x!=-24) p.put(x,3,65,x==-25?Blocks.WOOL.white():Blocks.WOOL.yellow());
		}
		p.put(-26,1,66,Blocks.WATER_CAULDRON);
		p.put(-25,1,66,Blocks.BARREL);
		p.put(-25,2,66,Blocks.CARPET.white());
		p.box(-27,1,69,-27,1,71,BEAM);
		p.put(-27,2,69,Blocks.POTTED_DANDELION);
		p.put(-27,2,71,Blocks.LANTERN);
		p.stair(-26,1,70,Blocks.OAK_STAIRS,EAST);
		for (int z:new int[]{67,72}) {
			p.put(-23,1,z,Blocks.OAK_LEAVES);
			p.put(-23,2,z,Blocks.FLOWERING_AZALEA_LEAVES);
		}
		border(p.at(-27,58,0),6,Blocks.DANDELION);
		p.box(-27,1,60,-25,1,60,Blocks.MOSSY_COBBLESTONE);
		p.box(-27,2,60,-25,2,60,Blocks.AZALEA_LEAVES);
		p.put(-25,3,60,Blocks.FLOWERING_AZALEA_LEAVES);
		// An arbor beside the lower path. One side has lost most of its leaves.
		var arch=p.at(-27,78,0);
		flags(p,-30,76,-22,80,Blocks.MOSSY_STONE_BRICKS);
		for (int s:BOTH) {
			for (int z=-1;z<=1;z+=2) {
				arch.box(s*3,1,z,s*3,4,z,POST);
				arch.put(s*3,1,z,CUT);
				arch.put(s*3,4,z,COPPER);
			}
			arch.box(3*s,5,-2,3*s,5,2,BEAM);
			arch.hanging(s*3,4,2);
			arch.box(-4,5,s,4,5,s,BEAM);
			arch.box(-4,6,s,s>0?2:0,6,s,Blocks.OAK_LEAVES);
			arch.stair(s,1,-1,Blocks.SPRUCE_STAIRS,NORTH);
		}
		arch.put(0,1,-1,Blocks.STRIPPED_OAK_LOG);
		arch.put(0,2,-1,Blocks.POTTED_POPPY);
		arch.box(-3,6,0,0,7,0,Blocks.AZALEA_LEAVES);
		arch.box(-4,6,0,-3,6,2,Blocks.FLOWERING_AZALEA_LEAVES);
		arch.put(3,6,1,Blocks.AZALEA_LEAVES);
		arch.vine(-4,6,3);
		arch.vine(-4,5,3);
	}

	private static void cider(KingdomLot p) {
		flags(p,-49,72,-37,80,Blocks.PACKED_MUD);
		flags(p,-52,72,-48,76,Blocks.COARSE_DIRT);
		flags(p,-35,76,-32,84,Blocks.POLISHED_ANDESITE);
		gate(p.at(-34,81,0),5,3);
		p.box(-39,1,78,-39,1,80,Blocks.OAK_LEAVES);
		p.box(-39,2,79,-39,2,80,Blocks.FLOWERING_AZALEA_LEAVES);
		for (int x:new int[]{-38,-37,-36}) {
			p.box(x,0,76,x,0,79,Blocks.MOSS_BLOCK);
			p.put(x,1,76,x==-37?Blocks.DANDELION:Blocks.PUMPKIN);
			p.put(x,1,78,x==-37?Blocks.MELON:Blocks.SHORT_GRASS);
		}
		p.put(-37,1,80,Blocks.COMPOSTER);
		p.put(-36,1,80,Blocks.BARREL);
		p.put(-36,2,80,Blocks.POTTED_FERN);
		p.box(-32,1,74,-30,1,74,Blocks.BARREL);
		p.put(-32,2,74,Blocks.LANTERN);
		p.put(-31,2,74,Blocks.PUMPKIN);
		border(p.at(-29,75,0),5,Blocks.POPPY);
		border(p.at(-48,80,0),7,Blocks.OXEYE_DAISY);
		// A lean-to keeps the barrels cool. The short spout is directly over a tub.
		var shed=p.at(-46,74,0);
		for (int x:new int[]{-3,3}) for (int z:new int[]{-2,1}) {
			shed.box(x,1,z,x,z<0?5:4,z,POST);
			shed.put(x,1,z,SILL);
		}
		shed.box(-3,4,1,3,4,1,BEAM);
		shed.box(-3,5,-2,3,5,-2,BEAM);
		for (int x=-4;x<=4;x++) {
			shed.box(x,5,-1,x,5,0,Blocks.SPRUCE_PLANKS);
			shed.put(x,6,-1,SLAB);
			shed.put(x,5,1,SLAB);
			shed.stair(x,6,-2,Blocks.DARK_OAK_STAIRS,NORTH);
			shed.stair(x,4,2,Blocks.DARK_OAK_STAIRS,NORTH);
		}
		shed.box(-2,1,-2,2,1,-1,OAK);
		shed.box(-2,2,-2,0,3,-1,Blocks.BARREL);
		shed.box(1,2,-2,2,2,-1,Blocks.BARREL);
		shed.shutter(-1,2,0,Blocks.OAK_TRAPDOOR);
		shed.put(-1,1,0,Blocks.CAULDRON);
		shed.hanging(2,3,1);
		p.box(-53,0,64,-51,0,71,Blocks.COARSE_DIRT);
		p.put(-53,1,66,Blocks.HAY_BLOCK);
		p.put(-53,1,65,Blocks.COMPOSTER);
		p.box(-51,1,71,-51,1,72,Blocks.BARREL);
		p.put(-51,2,71,Blocks.LANTERN);
	}

	private static void inn(KingdomLot p) {
		for (int x:new int[]{-54,-38}) {
			flags(p,x-2,30,x+2,38,Blocks.BRICKS);
			p.box(x-1,1,38,x+1,1,38,Blocks.POLISHED_TUFF_SLAB);
			p.put(x-2,1,37,Blocks.STONE_BRICKS);
			p.put(x-2,2,37,Blocks.POTTED_POPPY);
			p.box(x+2,1,31,x+2,1,36,Blocks.OAK_LEAVES);
			p.put(x+2,2,33,Blocks.FLOWERING_AZALEA_LEAVES);
			p.put(x,2,33,Blocks.CAKE);
			p.put(x,2,35,Blocks.FLOWER_POT);
		}
		for (int x=-56;x<=-52;x++) {
			Block cloth=x%2==0?Blocks.WOOL.red():Blocks.WOOL.white();
			p.box(x,5,30,x,5,32,cloth);
			p.box(x,4,33,x,4,36,cloth);
			p.put(x,5,33,cloth);
		}
		for (int x:new int[]{-56,-52}) {
			p.box(x,1,36,x,3,36,POST);
			p.box(x,5,30,x,5,36,BEAM);
			p.put(x,4,36,COPPER);
		}
		p.box(-56,4,37,-52,4,37,BEAM);
		p.hanging(-54,3,37);
		gate(p.at(-26,39,0),3,3);
		border(p.at(-29,40,0),3,Blocks.ALLIUM);
		p.box(-23,1,33,-23,1,38,Blocks.OAK_LEAVES);
		p.put(-23,2,35,Blocks.FLOWERING_AZALEA_LEAVES);
		p.put(-28,1,37,Blocks.PUMPKIN);
		p.put(-27,1,37,Blocks.COMPOSTER);
		p.put(-28,1,33,Blocks.MELON);
		p.box(-17,0,35,-14,0,37,Blocks.COARSE_DIRT);
		p.box(-16,1,36,-14,1,36,Blocks.STRIPPED_OAK_WOOD);
		p.put(-16,2,36,Blocks.POTTED_RED_MUSHROOM);
		p.put(-14,2,36,Blocks.POTTED_FERN);
	}

	private static void shops(KingdomLot p) {
		flags(p,-115,24,-108,34,Blocks.PACKED_MUD);
		flags(p,-108,35,-103,38,SILL);
		border(p.at(-108,25,1),9,Blocks.POPPY);
		border(p.at(-106,15,0),9,Blocks.AZURE_BLUET);
		p.box(-114,1,19,-108,1,19,Blocks.AZALEA_LEAVES);
		p.put(-112,2,19,Blocks.FLOWERING_AZALEA_LEAVES);
		p.put(-96,1,36,Blocks.BARREL);
		p.put(-96,2,36,Blocks.FLOWER_POT);
		flags(p,-98,36,-92,39,Blocks.PACKED_MUD);
		flags(p,-75,34,-68,39,Blocks.COARSE_DIRT);
		// The draper hangs a strip of each dye outside to check in sunlight.
		for (int x:new int[]{-74,-68}) {
			p.box(x,1,39,x,4,39,POST);
			p.put(x,4,39,COPPER);
			p.put(x,1,39,SILL);
		}
		p.box(-74,5,39,-68,5,39,BEAM);
		for (int i=0;i<3;i++) {
			Block dye=i==0?Blocks.WOOL.red():i==1?Blocks.WOOL.orange():Blocks.WOOL.yellow();
			p.box(-73+i*2,3-i%2,39,-73+i*2,4,39,dye);
		}
		p.box(-68,1,34,-68,1,38,Blocks.AZALEA_LEAVES);
		p.put(-68,2,37,Blocks.FLOWERING_AZALEA_LEAVES);
		border(p.at(-74,40,0),6,Blocks.POPPY);
		border(p.at(-80,12,0),9,Blocks.ALLIUM);
		flags(p,-82,15,-81,31,Blocks.PACKED_MUD);
	}

	private static void trades(KingdomLot p) {
		flags(p,-105,47,-97,52,Blocks.PACKED_MUD);
		p.box(-103,1,47,-102,1,47,Blocks.POLISHED_ANDESITE);
		p.put(-102,2,47,Blocks.LANTERN);
		p.put(-104,1,50,Blocks.COAL_BLOCK);
		p.put(-103,1,50,Blocks.COBBLESTONE_SLAB);
		border(p.at(-91,69,0),5,Blocks.DANDELION);
		flags(p,-80,54,-75,58,Blocks.COARSE_DIRT);
		flags(p,-69,53,-65,58,Blocks.PACKED_MUD);
		gate(p.at(-77,56,3),2,2);
		p.box(-80,1,57,-78,1,57,Blocks.OAK_LOG);
		p.put(-79,2,57,Blocks.OAK_LOG);
		p.put(-79,3,57,Blocks.LANTERN);
		p.put(-68,1,55,Blocks.BARREL);
		p.put(-68,2,55,Blocks.LANTERN);
		p.put(-68,1,56,Blocks.HAY_BLOCK);
		for (int i=0;i<4;i++) p.at(-65,54,1).across(i,1,0,Blocks.SPRUCE_FENCE);
		p.box(-67,1,54,-66,1,54,POST);
		p.box(-76,0,78,-68,0,80,Blocks.COARSE_DIRT);
		p.box(-79,1,80,-76,1,80,Blocks.OAK_LEAVES);
		border(p.at(-69,80,0),5,Blocks.DANDELION);
	}

	private static void gardens(KingdomLot p) {
		p.put(-65,1,88,POST);
		p.put(-65,1,98,POST);
		for (int x:new int[]{-64,-63}) {
			p.workstation(x,1,98,Blocks.SPRUCE_FENCE_GATE);
			p.workstation(x,1,88,Blocks.SPRUCE_FENCE_GATE);
		}
		for (int[] bed:new int[][]{{-94,85},{-88,91},{-58,101},{-49,100},{-35,95},{-25,101},{-22,86}})
			border(p.at(bed[0],bed[1],0),5,bed[0]%2==0?Blocks.AZURE_BLUET:Blocks.OXEYE_DAISY);
	}
}
