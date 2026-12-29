package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** The tide room under Coppercross. A new copper patch covers the fracture
 * in an older riveted caisson. All water belongs to the existing inlet. */
final class AmberVault {
	private static final Block SALT = Blocks.CUT_COPPER.waxed().oxidized();
	private static final Block COPPER = Blocks.CUT_COPPER.waxed().unaffected();
	private static final Block GOLD = Blocks.STAINED_GLASS.orange();
	private static final Block LENS = Blocks.STAINED_GLASS.lightBlue();

	private AmberVault() {}

	static void paint(KingdomCanvas c) {
		if (c.near(47,11,66,30)) {
			skylight(c);
			for (int x:new int[]{50,56,62}) brace(c,x);
			for (int s:new int[]{-1,1}) {
				int z=21+s*5;
				// Inspection windows and copper anchor plates between the piers.
				for (int x=50;x<=62;x++) {
					int b=z+s*3, bay=(x-50)%6;
					c.box(x,45,b,x,51,b,Blocks.DARK_PRISMARINE);
					c.put(x,46,b-s,Blocks.DEEPSLATE_BRICKS);
					c.put(x,50,b-s,SALT);
					if (bay==0) c.box(x,46,b-s,x,51,b-s,Blocks.POLISHED_BASALT);
					else if (bay==3) {
						c.put(x,48,b,Blocks.SEA_LANTERN);
						c.box(x,47,b-s,x,49,b-s,Blocks.COPPER_GRATE.waxed().weathered());
					} else if (bay==1 || bay==5) c.put(x,49,b-s,Blocks.CUT_SANDSTONE);
				}
				for (int x=51;x<=62;x++) {
					c.put(x,45,z,Blocks.CUT_SANDSTONE);
					c.put(x,45,z-s,Blocks.DARK_PRISMARINE);
					if (x%6==2) continue;
					if (x%3==2) {
						c.put(x,46,z,Blocks.CUT_SANDSTONE);
						c.put(x,47,z,Blocks.LANTERN);
					} else c.put(x,46,z,Blocks.SANDSTONE_SLAB);
				}
				// Clamps and a spare grate lie beside the replacement seal.
				if (s==1) {
					c.put(59,46,z-1,Blocks.COPPER_GRATE.waxed().unaffected());
					c.put(60,46,z-1,Blocks.ANVIL);
					c.put(61,46,z-1,Blocks.BARREL);
				}
			}
		}
		if (c.near(63,14,77,28)) altar(c);
	}

	private static void skylight(KingdomCanvas c) {
		// Every chosen column ends in solid seabed at Y60, with the inlet at 61..68.
		// Both new layers are full cubes, including around the stepped patch.
		int[] crack={-3,-3,-4,-4,-3,-2,-3,-1,0,0,1,1};
		for (int x=51;x<=61;x++) for (int z=15;z<=26;z++) {
			int corner=Math.min(61-x,x-51)+Math.min(z-15,26-z);
			boolean pane=corner>=2;
			int fault=x-56-crack[z-15];
			boolean patch=(z>=19 && z<=23 && fault>=-1 && fault<=1)
					|| z==22 && x==57;
			boolean seam=fault==0 && (z<19 || z>23);
			c.box(x,46,z,x,58,z,Blocks.AIR);
			c.put(x,60,z,pane ? Blocks.GLASS : Blocks.DARK_PRISMARINE);
			c.put(x,59,z,patch ? COPPER : !pane ? SALT : seam ? LENS : Blocks.GLASS);
			if (patch && (z==20 || z==22) && Math.abs(fault)==1) c.put(x,58,z,Blocks.CHISELED_COPPER.waxed().exposed());
		}
		for (int z:new int[]{14,27}) {
			c.box(50,58,z,62,59,z,Blocks.DARK_PRISMARINE);
			c.box(50,57,z,62,57,z,SALT);
			for (int x=51;x<=61;x+=2) c.put(x,57,z,Blocks.PRISMARINE_BRICKS);
		}
	}

	private static void brace(KingdomCanvas c,int x) {
		for (int s:new int[]{-1,1}) {
			int z=21+6*s;
			c.box(x-1,44,z-1,x+1,46,z+1,Blocks.DEEPSLATE_BRICKS);
			c.box(x,47,z,x,53,z,Blocks.POLISHED_BASALT);
			c.box(x,48,z-s,x,51,z-s,Blocks.CUT_SANDSTONE);
			for (int y:new int[]{47,52}) c.box(x-1,y,z,x+1,y,z,SALT);
			c.put(x,52,z-s,Blocks.SEA_LANTERN);
			c.box(x,53,z-s,x,54,z,SALT);
			c.line(x,54,z-s,x,57,z-4*s,Blocks.DARK_PRISMARINE);
			c.line(x,54,z,x,57,z-3*s,SALT);
			c.stair(x,47,z-s,Blocks.DEEPSLATE_BRICK_STAIRS,s<0 ? Direction.NORTH : Direction.SOUTH);
		}
		if (x!=56) c.box(x,58,15,x,58,27,SALT);
		else {
			// The centre crossbeam broke with the pane. Chains retain the loose arms.
			for (int z:new int[]{17,25}) {
				c.box(x,54,z,x,58,z,Blocks.IRON_CHAIN);
				c.state(x,53,z,Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING,true));
			}
		}
	}

	private static void altar(KingdomCanvas c) {
		// Low saffron inlay leads to the original stone, flush with the walking floor.
		for (int x=63;x<=76;x++) for (int z=15;z<=27;z++) {
			int side=Math.abs(z-21);
			int reach=Math.abs(x-71);
			if (reach+side>8 || side>5 || x>74 && side>2) continue;
			int top=55-side/2;
			c.box(x,46,z,x,top,z,Blocks.AIR);
			c.put(x,top+1,z,Blocks.TUFF_BRICKS);
			Block floor=reach+side==5 ? Blocks.CHISELED_RED_SANDSTONE :
					reach+side==3 ? COPPER : side==1 && reach>=5 ? Blocks.CUT_SANDSTONE :
					reach+side<=2 ? Blocks.POLISHED_BLACKSTONE : Blocks.TUFF_BRICKS;
			c.put(x,45,z,floor);
		}
		// The last bay has a raised inner arch and a low gilded ridge.
		for (int s:new int[]{-1,1}) {
			int z=21+5*s;
			c.box(65,45,z,73,46,z,Blocks.DEEPSLATE_TILES);
			c.box(65,47,z,73,50,z,Blocks.TUFF_BRICKS);
			c.box(65,50,z,73,50,z,SALT);
			for (int x:new int[]{66,71}) {
				c.put(x,48,z,Blocks.SEA_LANTERN);
				c.put(x,48,z-s,Blocks.COPPER_GRATE.waxed().exposed());
				c.put(x,47,z-s,Blocks.CUT_SANDSTONE);
			}
			c.box(65,54,z-2*s,73,54,z-2*s,Blocks.DARK_PRISMARINE);
			c.line(70,53,z-s,70,55,z-3*s,SALT);
			c.line(70,53,z-2*s,70,55,z-4*s,Blocks.CUT_SANDSTONE);
		}
		c.box(65,55,21,73,55,21,Blocks.CUT_SANDSTONE);
		c.put(70,55,21,COPPER);
		c.put(70,54,21,Blocks.CHISELED_RED_SANDSTONE);
		// A half sun inset into the cliff. Keep the stone around the gem
		// dark so its edges read separately from the three lit panels.
		for (int b=-5;b<=5;b++) {
			int side=Math.abs(b), z=21+b;
			for (int y=46;y<=54;y++) {
				double arc=Math.hypot(b,(y-47)*.85);
				if (arc>5.8) continue;
				Block shell=arc<2.15 ? Blocks.DEEPSLATE_TILES : arc<2.92 ? COPPER :
						arc<3.95 ? Blocks.CUT_RED_SANDSTONE : arc<4.92 ? Blocks.SMOOTH_SANDSTONE : SALT;
				c.put(74,y,z,shell);
				if (arc>=3 && arc<4.15 && (side==0 || side==3 || y==47)) {
					c.put(74,y,z,Blocks.OCHRE_FROGLIGHT);
					c.put(73,y,z,GOLD);
				}
			}
		}
		for (int s:new int[]{-1,1}) {
			int z=21+4*s;
			c.box(69,45,z,71,46,z,Blocks.POLISHED_BLACKSTONE_BRICKS);
			c.box(70,47,z,70,50,z,Blocks.CHISELED_SANDSTONE);
			c.put(70,51,z,COPPER);
			c.put(70,52,z,Blocks.OCHRE_FROGLIGHT);
			c.put(70,53,z,Blocks.CUT_SANDSTONE_SLAB);
			c.stair(71,46,21+s,Blocks.POLISHED_BLACKSTONE_STAIRS,s<0 ? Direction.SOUTH : Direction.NORTH);
		}
		c.put(74,48,21,Blocks.CHISELED_RED_SANDSTONE);
		c.put(74,49,21,Blocks.CHISELED_COPPER.waxed().unaffected());
		c.put(72,46,21,Blocks.SHROOMLIGHT);
		c.put(72,47,21,Blocks.CUT_COPPER_SLAB.waxed().exposed());
		c.put(71,45,21,Blocks.LODESTONE);
		c.put(71,46,21,GOLD);
	}
}
