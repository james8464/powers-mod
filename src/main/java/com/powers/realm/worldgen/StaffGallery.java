package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** The lower laboratory. The two return lines meet inside a hanging fork above the charging bay. */
final class StaffGallery {
	private static final Block FRAME=Blocks.POLISHED_BLACKSTONE;
	private static final Block STEEL=Blocks.POLISHED_ANDESITE;
	private static final Block DARK=Blocks.DEEPSLATE_TILES;
	private static final Block MILK=Blocks.SMOOTH_QUARTZ;
	private static final Block BONE=Blocks.QUARTZ_PILLAR;
	private static final Block PANEL=Blocks.IRON_BLOCK;
	private static final Block HEAT=Blocks.OCHRE_FROGLIGHT;
	private static final Block STRIPE=Blocks.CONCRETE.orange();
	private static final Block RED=Blocks.STAINED_GLASS.red();
	private static final Block ARC=Blocks.SEA_LANTERN;
	private static final Block PIPE=Blocks.CUT_COPPER.waxed().unaffected();
	private static final Block COLLAR=Blocks.CHISELED_COPPER.waxed().exposed();
	private static final Block GRILL=Blocks.COPPER_GRATE.waxed().exposed();
	private static final int[] SIDES={-1,1};

	private StaffGallery() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-24,-20,24,20)) return;
		c.box(-24,-40,-20,24,-22,20,FRAME);
		c.box(-23,-39,-19,23,-23,19,Blocks.AIR);
		c.box(-23,-40,-19,23,-40,19,MILK);
		for (int s:SIDES) {
			c.box(-23,-38,s*20,23,-27,s*20,MILK);
			c.box(s*24,-38,-19,s*24,-27,19,MILK);
			c.box(-23,-34,s*20,23,-34,s*20,STRIPE);
			c.box(s*24,-34,-19,s*24,-34,19,STRIPE);
			c.box(-23,-33,s*20,23,-33,s*20,HEAT);
			c.box(s*24,-33,-19,s*24,-33,19,HEAT);
			for (int x:new int[]{6,13,21}) {
				c.box(x*s,-39,-20,x*s,-23,-19,FRAME);
				c.box(x*s,-38,-18,x*s,-28,-18,STEEL);
				c.box(x*s,-32,-18,x*s,-31,-18,COLLAR);
			}
			for (int z:new int[]{-17,-9,9,17}) {
				c.box(23*s,-39,z,23*s,-23,z,FRAME);
				c.box(21*s,-27,z,22*s,-26,z,STEEL);
				c.box(10*s,-25,z,22*s,-24,z,FRAME);
			}
			c.box(s*11,-40,-19,s*11,-40,19,STEEL);
			c.box(s*9,-39,-19,s*9,-39,19,Blocks.AIR);
			c.box(s*5,-40,-17,s*5,-40,10,PIPE);
			c.box(s*4,-40,-17,s*4,-40,10,FRAME);
			c.box(s*6,-40,-17,s*6,-40,10,PANEL);
			for (int z:new int[]{-16,-7,6,16}) rib(c,s,z);
			c.box(s*9,-29,-19,s*10,-27,19,DARK);
			c.box(s*9,-28,-19,s*9,-28,19,STRIPE);
			c.box(s*8,-27,-19,s*8,-27,19,PIPE);
			c.box(s*16,-24,-18,s*18,-23,18,STEEL);
			c.box(s*17,-24,-17,s*17,-24,17,ARC);
			c.box(s*6,-39,-19,s*6,-23,-19,FRAME);
			c.box(s*3,-39,-19,s*3,-33,-19,PANEL);
			c.box(s*4,-39,-19,s*4,-33,-19,FRAME);
			c.box(s*3,-38,-19,s*3,-36,-19,HEAT);
		}
		c.box(-2,-39,-20,2,-35,-19,Blocks.AIR);
		c.box(-2,-34,-20,2,-34,-19,FRAME);
		c.box(-3,-33,-19,3,-33,-19,STRIPE);
		c.box(-2,-40,-20,2,-40,-19,STEEL);
		for (int z=-17;z<=10;z++) {
			c.box(-2,-40,z,2,-40,z,z%6==0?MILK:PANEL);
			if ((z+16)%4==0) {
				for (int s:SIDES) {
					c.put(s*4,-40,z,ARC);
					c.put(s*5,-40,z,COLLAR);
				}
			}
		}
		if (c.near(-9,-19,9,7)) rail(c);
		if (c.near(-24,-17,-11,18)) aquarium(c);
		if (c.near(11,-17,24,18)) drawings(c);
		if (c.near(-23,10,23,20)) coils(c);
		if (c.near(-9,8,9,20)) cradle(c);
	}

	private static void rib(KingdomCanvas c,int s,int z) {
		c.box(8*s,-39,z-1,10*s,-23,z+1,FRAME);
		c.box(7*s,-39,z-2,11*s,-38,z+2,DARK);
		c.box(7*s,-37,z,7*s,-33,z,STEEL);
		c.put(7*s,-36,z,COLLAR);
		c.put(7*s,-35,z,ARC);
		c.box(8*s,-32,z-1,10*s,-32,z+1,PIPE);
		c.box(8*s,-31,z,8*s,-24,z,BONE);
		c.box(7*s,-30,z-1,11*s,-29,z+1,FRAME);
		for (int i=1;i<=5;i++) {
			c.box((8-i)*s,-30+i,z-1,(9-i)*s,-29+i,z+1,FRAME);
			c.put((8-i)*s,-30+i,z,STEEL);
		}
		c.box(0,-25,z-1,s*4,-23,z+1,FRAME);
		c.box(0,-25,z,s*3,-25,z,HEAT);
	}

	private static void rail(KingdomCanvas c) {
		// Suspended inspection lights. The open space between them frames the fork from the stair.
		for (int s:SIDES) {
			c.box(3*s,-29,-18,3*s,-29,7,STEEL);
			c.box(3*s,-30,-18,3*s,-30,7,PIPE);
			for (int z:new int[]{-15,-6,5}) {
				c.box(s*3,-31,z-1,s*3,-26,z+1,Blocks.IRON_BARS);
				c.box(s*2,-32,z-2,s*4,-32,z+2,FRAME);
				c.box(s*3,-32,z-2,s*3,-32,z+2,HEAT);
				for (int j:SIDES) {
					c.put(s*3,-32,z+2*j,COLLAR);
					c.box(s*3,-31,z+2*j,s*3,-29,z+2*j,Blocks.IRON_CHAIN);
				}
			}
		}
	}

	private static void cradle(KingdomCanvas c) {
		c.box(-8,-39,16,8,-23,19,FRAME);
		c.box(-6,-39,15,6,-24,16,MILK);
		c.box(-5,-39,15,5,-25,15,PIPE);
		c.box(-4,-39,15,4,-26,15,Blocks.REDSTONE_BLOCK);
		for (int x=-4;x<=4;x++) for (int y=-38;y<=-26;y++) {
			if (Math.abs(x)+Math.abs(y+32)>8) {
				c.put(x,y,14,MILK);
				continue;
			}
			c.state(x,y,14,Blocks.REDSTONE_LAMP.defaultBlockState().setValue(BlockStateProperties.LIT,true));
			c.put(x,y,13,RED);
		}
		for (int s:SIDES) {
			c.box(s*5,-39,10,s*6,-25,15,FRAME);
			c.box(s*5,-38,10,s*5,-28,10,BONE);
			c.box(s*5,-37,10,s*5,-35,10,HEAT);
			c.box(s*6,-38,10,s*6,-27,10,PIPE);
			c.box(s*7,-39,11,s*8,-31,12,STEEL);
			for (int y:new int[]{-38,-33,-28}) {
				c.box(5*s,y,9,6*s,y,9,COLLAR);
				c.put(7*s,y,11,GRILL);
			}
			for (int i=0;i<4;i++) {
				c.box((5-i)*s,-28+i,10,(6-i)*s,-27+i,12,FRAME);
				c.put((5-i)*s,-28+i,10,PANEL);
			}
			c.box(s*3,-39,12,s*5,-39,15,PANEL);
			c.box(s*3,-39,11,s*5,-39,11,Blocks.SMOOTH_QUARTZ_SLAB);
			c.box(s*3,-39,12,s*3,-37,12,COLLAR);
			c.put(s*3,-36,12,Blocks.END_ROD);
			c.box(s*3,-40,10,s*3,-40,12,PIPE);
			c.box(s,-40,10,s*5,-40,10,PIPE);
		}
		c.box(-2,-25,10,2,-23,12,FRAME);
		c.box(-2,-25,10,2,-25,10,HEAT);
		c.box(-2,-39,12,2,-39,15,STEEL);
		c.box(-2,-39,12,2,-39,12,MILK);
		c.put(0,-39,12,Blocks.LODESTONE);
		// Fine white conductor with a red lens and two split prongs.
		c.box(0,-38,12,0,-37,12,Blocks.REDSTONE_BLOCK);
		c.box(0,-36,12,0,-31,12,Blocks.END_ROD);
		c.put(0,-37,12,COLLAR);
		c.put(0,-31,12,COLLAR);
		c.box(0,-30,12,0,-28,12,Blocks.REDSTONE_BLOCK);
		c.put(0,-29,12,HEAT);
		c.put(0,-29,11,RED);
		for (int s:SIDES) {
			c.box(s,-30,12,s,-28,12,FRAME);
			c.put(s,-27,12,PIPE);
			c.box(s,-26,12,s,-25,12,Blocks.IRON_CHAIN);
			c.put(s,-31,12,Blocks.POLISHED_BLACKSTONE_SLAB);
		}
	}

	private static void coils(KingdomCanvas c) {
		for (int s:SIDES) {
			c.box(s*9,-39,17,s*23,-37,19,STEEL);
			c.box(s*9,-28,17,s*23,-26,19,FRAME);
			c.box(s*9,-27,16,s*23,-27,17,PIPE);
			c.box(s*9,-38,16,s*23,-38,17,PIPE);
			for (int u:new int[]{13,17,21}) {
				int x=u*s;
				c.box(x,-36,18,x,-29,18,HEAT);
				c.box(x,-36,17,x,-29,17,RED);
				for (int y=-36;y<=-29;y+=2) {
					c.box(x-1,y,16,x+1,y,16,PIPE);
					c.box(x-1,y,17,x-1,y,18,COLLAR);
					c.box(x+1,y,17,x+1,y,18,COLLAR);
				}
				c.put(x,-37,16,COLLAR);
				c.put(x,-28,16,COLLAR);
			}
		}
	}

	private static void aquarium(KingdomCanvas c) {
		// A sealed wet bay and a dry examination bench. No entity spawns or flowing water.
		c.box(-23,-39,-10,-18,-29,8,FRAME);
		c.box(-22,-37,-9,-19,-30,7,Blocks.WATER);
		c.box(-23,-36,-9,-23,-30,7,Blocks.DARK_PRISMARINE);
		c.box(-22,-29,-9,-19,-29,7,ARC);
		c.box(-22,-38,-9,-19,-38,7,Blocks.SAND);
		c.box(-18,-37,-9,-18,-30,7,Blocks.GLASS);
		for (int z:new int[]{-10,-4,2,8}) {
			c.box(-18,-39,z,-18,-28,z,STEEL);
			c.put(-18,-38,z,COLLAR);
			c.put(-18,-29,z,COLLAR);
			c.box(-22,-28,z,-18,-28,z,PIPE);
			c.box(-22,-27,z,-22,-24,z,PIPE);
		}
		c.box(-17,-39,-10,-17,-39,8,DARK);
		c.box(-17,-38,-10,-17,-38,8,Blocks.POLISHED_ANDESITE_SLAB);
		for (int z:new int[]{-8,-7,-1,4,5,6}) {
			int top=z==-7 || z==5?-34:-36;
			c.box(-22,-37,z,-22,top,z,Blocks.PRISMARINE);
			c.put(-22,top+1,z,z<0?Blocks.BRAIN_CORAL_BLOCK:Blocks.TUBE_CORAL_BLOCK);
			c.put(-21,-37,z,Blocks.HORN_CORAL_BLOCK);
		}
		// The glowing fins mark the intake and return. Keep the viewing lane clear.
		for (int z:new int[]{-7,-2,5}) {
			int y=z==-2?-32:-34;
			c.box(-21,-37,z,-21,-37,z+1,ARC);
			c.box(-21,y,z-1,-21,y,z+1,z==-2?Blocks.PRISMARINE_BRICKS:Blocks.CUT_COPPER.waxed().unaffected());
			c.put(-21,y,z-1,HEAT);
			c.put(-21,y+1,z+1,Blocks.HORN_CORAL_BLOCK);
			c.put(-21,y-1,z+1,Blocks.HORN_CORAL_BLOCK);
			c.put(-20,-37,z,Blocks.SEAGRASS);
			c.box(-22,-36,z+1,-22,y-2,z+1,Blocks.KELP_PLANT);
			c.put(-22,y-1,z+1,Blocks.KELP);
		}
		c.put(-20,-37,0,Blocks.SEA_PICKLE);
		c.put(-21,-37,-5,Blocks.SEA_PICKLE);
		c.box(-22,-39,-17,-15,-39,-15,STEEL);
		c.box(-22,-38,-17,-15,-38,-15,PANEL);
		c.put(-22,-37,-16,Blocks.CAULDRON);
		c.put(-20,-37,-16,Blocks.BREWING_STAND);
		c.box(-18,-37,-17,-16,-37,-15,Blocks.SMOOTH_QUARTZ_SLAB);
		c.put(-15,-37,-16,Blocks.LANTERN);
		c.box(-18,-34,-16,-16,-34,-16,ARC);
		c.box(-17,-33,-16,-17,-25,-16,Blocks.IRON_CHAIN);
		c.box(-22,-39,11,-18,-38,12,Blocks.BARREL);
		c.put(-19,-37,12,Blocks.POTTED_FERN);
		c.put(-20,-37,12,Blocks.FLOWER_POT);
		c.put(-22,-37,11,Blocks.LANTERN);
		c.put(-17,-39,12,Blocks.CRAFTING_TABLE);
	}

	private static void drawings(KingdomCanvas c) {
		// The east slate shows the fork in section and two stepped return paths.
		c.box(23,-39,-12,23,-27,10,STEEL);
		c.box(22,-38,-11,22,-28,9,FRAME);
		c.box(22,-37,-10,22,-29,8,Blocks.CONCRETE.blue());
		for (int z=-9;z<=7;z++) {
			int v=Math.abs(z+1);
			if (v==0 || v==4 || v==8) c.box(22,-37,z,22,-29,z,Blocks.CONCRETE.lightBlue());
			for (int y:new int[]{-36,-33,-30}) c.put(22,y,z,Blocks.CONCRETE.lightBlue());
			int shell=v<=1?3:v==2?2:v==3?1:0;
			if (shell>0) {
				c.put(22,-33-shell,z,ARC);
				c.put(22,-33+shell,z,ARC);
			} else {
				int y=v>5?-35:-33;
				c.put(22,y,z,MILK);
				if (v==6) c.box(22,-35,z,22,-33,z,MILK);
				if (v==8) c.put(22,y,z,HEAT);
			}
		}
		c.put(22,-33,-1,HEAT);
		c.box(21,-38,-11,21,-38,9,Blocks.POLISHED_ANDESITE_SLAB);
		c.box(21,-28,-11,21,-28,9,GRILL);
		c.box(16,-39,-7,18,-39,5,FRAME);
		c.box(16,-38,-7,18,-38,5,MILK);
		c.put(17,-37,-7,Blocks.LANTERN);
		c.put(17,-37,-5,Blocks.CARTOGRAPHY_TABLE);
		c.box(17,-37,-2,17,-37,1,Blocks.CARPET.lightBlue());
		c.put(17,-37,3,Blocks.FLOWER_POT);
		c.put(17,-37,5,Blocks.LANTERN);
		for (int z:new int[]{-4,2}) {
			c.stair(14,-39,z,Blocks.SPRUCE_STAIRS,Direction.WEST);
			c.stair(20,-39,z,Blocks.SPRUCE_STAIRS,Direction.EAST);
		}
		c.box(17,-39,-19,21,-34,-18,Blocks.BOOKSHELF);
		for (int x:new int[]{16,19,22}) c.box(x,-39,-18,x,-33,-18,FRAME);
		c.box(16,-33,-18,22,-33,-18,STEEL);
		c.put(18,-39,-16,Blocks.LECTERN);
		c.box(18,-39,12,22,-39,13,STEEL);
		c.put(18,-38,12,Blocks.ANVIL);
		c.put(20,-38,12,Blocks.GRINDSTONE);
		c.put(22,-38,12,Blocks.LANTERN);
	}
}
