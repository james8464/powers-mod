package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Four processional walks converge on the last dry stair in the drowned city.
 * The suspended chest is at (0,32,0). The glazed deck and its two climbs belong to
 * this structure. Everything above that deck belongs to the crown. */
final class SeaVault {
	static final Block SEAL=Blocks.CHISELED_COPPER.waxed().weathered();
	static final Block COPPER=Blocks.CUT_COPPER.waxed().oxidized();
	static final Block GRATE=Blocks.COPPER_GRATE.waxed().weathered();
	static final Block DARK=Blocks.DARK_PRISMARINE;
	static final Block SEA=Blocks.PRISMARINE_BRICKS;
	static final Block WHITE=Blocks.POLISHED_CALCITE_BRICKS;
	static final Block BONE=Blocks.CALCITE_PILLAR;
	static final Block LIGHT=Blocks.SEA_LANTERN;
	static final Block GOLD=Blocks.RAW_GOLD_BLOCK;
	static final Block IRIS=Blocks.STAINED_GLASS.purple();
	static final Block TIDE=Blocks.STAINED_GLASS.cyan();
	static final int[] SIDES={-1,1};
	private static final int[] SOFFIT={535,700,900,1180,1520,1800,2150,2460,2690};

	private SeaVault() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-60,-60,60,60)) return;
		for (int x=c.minX;x<c.minX+16;x++) for (int z=c.minZ;z<c.minZ+16;z++) {
			int rr=x*x+z*z;
			if (rr>3600) continue;
			int a=Math.abs(x), b=Math.abs(z), u=Math.min(a,b), v=Math.max(a,b);
			boolean aisle=v<=52 && u+v<=74 || u<=10 || u<=21 && v<=55;
			if (aisle) {
				c.put(x,24,z,underside(u,v,rr));
				c.put(x,25,z,Blocks.TUFF_BRICKS);
				c.put(x,26,z,pavement(u,v,rr));
			}
			if (rr<=3025) deck(c,x,z,u,v,rr);
			if (rr<100) steps(c,x,z,u,v);
		}
		for (int turn=0;turn<4;turn++) {
			var p=new KingdomLot(c,0,0,turn);
			SeaUndercroft.paint(p,turn);
			SeaArcade.paint(p);
			SeaOratory.paint(p,turn);
		}
		if (c.near(-20,-20,20,20)) SeaLustre.paint(c);
		for (int sign:SIDES) climb(c,39*sign);
	}

	// The white dots run down a single band. Short ivory strokes on either
	// side close to the threshold and altar work like the head of a spear.
	private static Block pavement(int u,int v,int rr) {
		if (u<=2) {
			if (u==0 && (v&1)==0) return Blocks.SMOOTH_QUARTZ;
			if (u==2 && (v<=12 || v>=45 && v<=51)) return v==12 || v==45 ? SEAL : WHITE;
			return Blocks.POLISHED_BLACKSTONE;
		}
		if (u==3) return v==13 || v==35 || v==46 ? LIGHT : DARK;
		if (u==4 && v>=23) return v>=45 && v<=52 ? SEA : Blocks.POLISHED_BASALT;
		if (rr<123) return Blocks.DEEPSLATE_TILES;
		if (rr<141) return DARK;
		if (rr<460) {
			if (v-u==0 && v<12) return v==10 ? SEAL : Blocks.POLISHED_BASALT;
			return Blocks.POLISHED_DEEPSLATE;
		}
		if (rr<492) return DARK;
		if (rr<530) return u==v ? LIGHT : Blocks.CHISELED_POLISHED_BLACKSTONE;
		if (rr<580 || v>=51 || u+v>=71) return DARK;
		if (v==40 || v==41) return v==41 ? SEA : DARK;
		if (u>=15 && v-u<=2) return v-u==2 ? DARK : Blocks.POLISHED_TUFF;
		if (v>42 && u>9) return Blocks.TUFF_BRICKS;
		return Blocks.DEEPSLATE_TILES;
	}

	private static Block underside(int u,int v,int rr) {
		if (rr<=9) return rr<3 ? LIGHT : TIDE;
		if (rr<45) return DARK;
		if (v==55 || v==52 || v==59 || u+v==74) return WHITE;
		if (u==0) return v%8==0 ? LIGHT : SEA;
		if (u==4 || u==20 || v==31 || v==48) return Blocks.PRISMARINE;
		return Blocks.TUFF_BRICKS;
	}

	private static void steps(KingdomCanvas c,int x,int z,int u,int v) {
		if (v>7 || u+v>10) return;
		for (int i=0;i<=2;i++) {
			int edge=7-i, y=27+i;
			if (v>edge || u+v>10-i) break;
			boolean rim=v==edge || u+v==10-i;
			if (u<=1 && v==edge) {
				Direction d=x==v ? Direction.WEST : x==-v ? Direction.EAST : z==v ? Direction.NORTH : Direction.SOUTH;
				c.stair(x,y,z,i==1 ? Blocks.MOSSY_STONE_BRICK_STAIRS : Blocks.STONE_BRICK_STAIRS,d);
			} else if (rim && u==2 && v==edge) {
				c.put(x,y,z,i==1 ? SEA : Blocks.CHISELED_STONE_BRICKS);
			} else if (rim && u==v) {
				c.put(x,y,z,i==0 ? LIGHT : SEAL);
			} else {
				boolean moss=x<0 && z>0 || x>1 && z< -1 || i==1 && u>=2;
				Block top=v==2 ? DARK : v<=1 ? Blocks.POLISHED_TUFF : Blocks.STONE_BRICKS;
				c.put(x,y,z,moss && v>=3 ? Blocks.MOSSY_STONE_BRICKS : top);
			}
		}
		if (v==0) {
			c.put(0,30,0,Blocks.EMERALD_BLOCK);
			c.state(0,31,0,Blocks.END_ROD.defaultBlockState().setValue(BlockStateProperties.FACING,Direction.UP));
			c.state(0,32,0,Blocks.CHEST.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.SOUTH));
		} else if (u==0 && v==1) {
			Direction d=x>0 ? Direction.EAST : x<0 ? Direction.WEST : z>0 ? Direction.SOUTH : Direction.NORTH;
			c.state(x,32,z,Blocks.END_ROD.defaultBlockState().setValue(BlockStateProperties.FACING,d));
		}
	}

	// Diffuse light falls through the first twenty blocks. The second ring is
	// a deep overhanging eave under the upper piers, with no exposed flat lid.
	private static void deck(KingdomCanvas c,int x,int z,int u,int v,int rr) {
		if (Math.abs(Math.abs(x)-39)<=1 && Math.abs(z)<=1) return;
		if (rr<=400) {
			c.put(x,78,z,rr>360 ? TIDE : rr>320 ? Blocks.STAINED_GLASS.lightBlue() : Blocks.GLASS);
			return;
		}
		boolean frame=rr>2809 || rr<=484;
		c.put(x,78,z,frame ? DARK : rr>2704 || rr<525 ? Blocks.CALCITE : Blocks.STONE_BRICKS);
		Block soffit=rr<=450 ? WHITE : frame ? SEA : Blocks.PRISMARINE;
		c.put(x,77,z,soffit);
		if (rr>2916) return;
		if (rr<=484) {
			c.put(x,76,z,rr<=435 ? DARK : COPPER);
			return;
		}
		// A stepped soffit springs from the outside wall. The unlit coffers
		// between the pale ribs are hollow.
		int count=0;
		while (count<SOFFIT.length && rr>SOFFIT[count]) count++;
		int y=76-count;
		boolean rib=u<=1 || v-u<=1 || Math.abs(u*5-v*2)<=4;
		if (rib) {
			c.box(x,y-1,z,x,76,z,DARK);
			c.put(x,y-2,z,u==0 || u==v ? BONE : WHITE);
		} else {
			c.put(x,y,z,switch (count) {
				case 0,3,7 -> SEA;
				case 4,8 -> COPPER;
				default -> DARK;
			});
		}
	}

	// Rungs face south, one block back from the east-west walk. The open
	// shaft looks out through paired windows as the player ascends.
	private static void climb(KingdomCanvas c,int x) {
		if (!c.near(x-3,-3,x+3,3)) return;
		var rung=Blocks.LADDER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.SOUTH);
		for (int y=27;y<=78;y++) {
			if (y>30 && y<78) c.box(x-1,y,-1,x+1,y,1,Blocks.AIR);
			boolean band=y==28 || y==35 || y==50 || y==65 || y==76;
			c.put(x,y,-2,band ? SEAL : DARK);
			c.state(x,y,-1,rung);
			if (y==78) continue;
			for (int s:SIDES) {
				c.put(x+s,y,-2,y%15==8 ? LIGHT : band ? COPPER : SEA);
				c.put(x+2*s,y,-2,band ? WHITE : BONE);
				if (y<33) continue;
				c.put(x+2*s,y,2,band ? WHITE : BONE);
				if (band || y==34) {
					c.box(x+s*2,y,-1,x+s*2,y,1,DARK);
					c.box(x-1,y,2,x+1,y,2,y==34 ? WHITE : SEA);
				}
			}
		}
		for (int s:SIDES) {
			c.box(x+s*2,31,1,x+s*2,32,2,DARK);
			c.box(x+s*2,29,2,x+s*2,30,2,BONE);
			c.box(x+s*2,27,2,x+s*2,28,2,SEA);
			c.put(x+s*2,28,-3,Blocks.PRISMARINE_BRICK_SLAB);
			c.put(x+s*2,27,-3,DARK);
		}
		c.put(x,32,2,LIGHT);
		c.box(x-1,33,2,x+1,33,2,SEAL);
	}
}
