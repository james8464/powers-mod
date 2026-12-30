package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.powers.realm.worldgen.SeaVault.COPPER;
import static com.powers.realm.worldgen.SeaVault.DARK;
import static com.powers.realm.worldgen.SeaVault.GOLD;
import static com.powers.realm.worldgen.SeaVault.GRATE;
import static com.powers.realm.worldgen.SeaVault.IRIS;
import static com.powers.realm.worldgen.SeaVault.LIGHT;
import static com.powers.realm.worldgen.SeaVault.SEA;
import static com.powers.realm.worldgen.SeaVault.SEAL;
import static com.powers.realm.worldgen.SeaVault.SIDES;
import static com.powers.realm.worldgen.SeaVault.TIDE;
import static com.powers.realm.worldgen.SeaVault.WHITE;

/** A suspended lamp shaped like the bell of a jellyfish. Four long arms carry clear
 * drops and four shorter ones fold back across the glass. */
final class SeaLustre {
	private SeaLustre() {}

	private static final int[] PEARL={1,2,2,3,3,3,2,2,1};
	private static final int[] STEM={52,52,53,54,54,55,55,56,57,58,60,62,64};
	private static final Block FROST=Blocks.STAINED_GLASS.lightBlue();

	static void paint(KingdomCanvas c) {
		if (c.near(-4,-4,4,4)) lamp(c);
		for (int i=0;i<4;i++) {
			var p=new KingdomLot(c,0,0,i);
			if (p.near(-2,3,2,20)) arm(p);
			if (p.near(2,1,7,7)) fold(p);
		}
	}

	private static void lamp(KingdomCanvas c) {
		// The lantern is hollow. Light shows through long cuts in a skin of
		// opaline blue glass, then through the quatrefoil at the bottom.
		for (int i=0;i<PEARL.length;i++) {
			int r=PEARL[i],y=46+i;
			for (int x=-r;x<=r;x++) for (int z=-r;z<=r;z++) {
				int u=Math.abs(x),v=Math.abs(z);
				if (u+v>r+1) continue;
				Block b=u==0 || v==0 ? LIGHT : u==v ? TIDE : FROST;
				if (u+v==r+1 && u!=0 && v!=0) b=u==v ? COPPER : TIDE;
				if (u+v<=1 && i>0 && i<8) continue;
				c.put(x,y,z,b);
			}
		}
		c.box(-1,45,-1,1,45,1,DARK);
		c.put(0,45,0,LIGHT);
		c.put(0,44,0,SEAL);
		c.box(0,42,0,0,43,0,Blocks.IRON_CHAIN);
		c.put(0,41,0,LIGHT);
		c.put(0,40,0,TIDE);
		c.state(0,39,0,Blocks.END_ROD.defaultBlockState().setValue(BlockStateProperties.FACING,Direction.DOWN));
		c.box(-1,55,-1,1,55,1,COPPER);
		c.put(0,56,0,GOLD);
		c.box(0,57,0,0,60,0,Blocks.IRON_CHAIN);
		c.put(0,61,0,SEAL);
		c.box(0,62,0,0,76,0,Blocks.IRON_CHAIN);
		c.put(0,77,0,DARK);
	}

	private static void arm(KingdomLot p) {
		// Each pale curve has a copper spine and a dark outside edge. The
		// chain is picked up by an outrigger below the skylight rim.
		for (int i=0;i<STEM.length;i++) {
			int z=i+3,y=STEM[i],bottom=i==0 ? y : STEM[i-1];
			p.box(0,bottom,z,0,y,z,i==4 || i==8 ? SEAL : DARK);
			p.put(0,y+1,z,i==7 ? LIGHT : COPPER);
			if (i<2 || i>9) continue;
			for (int s:SIDES) {
				p.put(s,y,z,i>6 ? SEA : WHITE);
				p.stair(s,y+1,z,Blocks.PRISMARINE_BRICK_STAIRS,s>0 ? Direction.WEST : Direction.EAST);
			}
		}
		p.box(0,66,15,0,73,15,Blocks.IRON_CHAIN);
		p.box(0,74,15,0,74,19,DARK);
		p.box(0,75,16,0,75,20,SEA);
		p.box(0,76,18,0,76,20,COPPER);
		p.put(0,77,20,SEAL);
		p.put(0,74,15,SEAL);
		p.put(0,64,15,GOLD);

		p.box(0,51,11,0,56,11,Blocks.IRON_CHAIN);
		pendant(p.at(0,11,0),50);
		p.box(0,48,6,0,53,6,Blocks.IRON_CHAIN);
		p.put(0,47,6,COPPER);
		p.put(0,46,6,LIGHT);
		p.put(0,45,6,FROST);
	}

	private static void pendant(KingdomLot p,int y) {
		p.put(0,y,0,SEAL);
		p.box(0,y-3,0,0,y-1,0,LIGHT);
		for (int i=0;i<4;i++) {
			var q=p.at(0,0,i);
			q.corbel(0,y,1,Blocks.DARK_PRISMARINE_STAIRS,Direction.NORTH);
			q.put(0,y-1,1,GRATE);
			q.put(0,y-2,1,FROST);
			q.put(0,y-3,1,TIDE);
		}
		p.put(0,y-4,0,DARK);
		p.put(0,y-5,0,TIDE);
	}

	private static void fold(KingdomLot p) {
		for (int x=2;x<=7;x++) {
			int y=49+x;
			p.box(x,y,x-1,x,y+1,x,COPPER);
			p.put(x,y,x,x==6 ? SEAL : DARK);
			p.put(x,y+2,x,x==7 ? WHITE : TIDE);
		}
		p.box(7,53,7,7,55,7,Blocks.IRON_CHAIN);
		p.put(7,52,7,GOLD);
		p.put(7,51,7,LIGHT);
		p.put(7,50,7,IRIS);
	}
}
