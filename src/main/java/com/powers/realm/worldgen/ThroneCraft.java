package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

/** The guilds furnish each throne with their own trade. Leave the back open where
 * the apse itself is the ornament, as with the rose window and the pearl shell. */
final class ThroneCraft extends CrownWing {
	ThroneCraft(KingdomCanvas c) { super(c); }

	@Override void build() {
		if (!c.near(-12,-43,12,-26)) return;
		switch (c.index) {
			case 0 -> phoenix();
			case 1 -> loom();
			case 2 -> choir();
			case 3 -> sapling();
			case 4 -> tidePools();
			case 5 -> astrolabe();
			case 6 -> teaScreen();
		}
	}

	private void phoenix() {
		// Bronze flight feathers curve back towards the swords in the sockets.
		c.box(-1,4,-39,1,12,-39,BLACK);
		for (int x=-6;x<=6;x++) {
			int a=Math.abs(x),h=9+a;
			c.box(x,h-2,-39,x,h+1,-39,Blocks.RED_NETHER_BRICKS);
			c.box(x,h-1,-38,x,h,-38,BRASS);
			c.put(x,h+1,-38,GOLD);
			if (a>=2 && a%2==0) c.box(x,h-3,-38,x,h-2,-38,Blocks.CUT_COPPER.waxed().unaffected());
		}
		c.box(-1,10,-38,1,13,-38,GOLD);
		c.put(0,12,-37,Blocks.OCHRE_FROGLIGHT);
		c.put(1,12,-37,Blocks.POLISHED_BLACKSTONE_BRICKS);
		c.stair(0,11,-37,Blocks.SANDSTONE_STAIRS,Direction.NORTH);
		// Shielded brazier cups. No exposed fire near the timber trusses.
		for (int s:SIDES) {
			int x=5*s;
			c.box(x-1,3,-33,x+1,3,-31,BLACK);
			c.box(x,4,-32,x,5,-32,Blocks.POLISHED_BLACKSTONE_BRICKS);
			for (int i=-1;i<=1;i++) {
				c.box(x+i,6,-33,x+i,6,-31,BRASS);
				for (int z=-33;z<=-31;z++) if (i!=0 || z!=-32)
					c.put(x+i,7,z,Blocks.POLISHED_BLACKSTONE_BRICK_SLAB);
			}
			c.put(x,7,-32,Blocks.SHROOMLIGHT);
			c.put(x,8,-32,Blocks.STAINED_GLASS.orange());
		}
	}

	private void loom() {
		// The weft hangs in three folds around the seat. The top roller has
		// bronze bearings and an exposed wheel on its right-hand end.
		for (int s:SIDES) {
			int x=5*s;
			c.box(x,3,-40,x,16,-40,Blocks.STRIPPED_ACACIA_WOOD);
			c.put(x,16,-39,BRASS);
			c.put(x,17,-40,Blocks.CHISELED_RED_SANDSTONE);
			c.box(x,4,-31,x,5,-30,HONEY);
			c.put(x,6,-31,Blocks.LANTERN);
			c.put(x,6,-30,Blocks.POTTED_ORANGE_TULIP);
		}
		c.box(-5,16,-40,5,16,-40,OAK);
		for (int x=-4;x<=4;x++) {
			int a=Math.abs(x),z=-40+(a==2 ? 1 : 0);
			c.box(x,15,-40,x,15,z,BRASS);
			for (int y=5+a/2;y<=14;y++) {
				int chevron=Math.floorMod(y+a,6);
				c.put(x,y,z,chevron==0 ? Blocks.WOOL.white() : a==4 || chevron==1
						? Blocks.WOOL.yellow() : a==2 ? Blocks.WOOL.red() : Blocks.WOOL.orange());
			}
			c.put(x,4+a/2,z,Blocks.CUT_SANDSTONE_SLAB);
		}
		c.box(4,13,-39,6,15,-39,BRASS);
		c.put(5,14,-38,GOLD);
		c.put(5,13,-38,Blocks.IRON_CHAIN);
		c.box(5,9,-38,5,12,-38,Blocks.IRON_CHAIN);
		c.put(5,8,-38,Blocks.STRIPPED_ACACIA_WOOD);
	}

	private void choir() {
		// Pipes fan away from the central rose, leaving its sunburst visible.
		for (int s:SIDES) for (int j=0;j<5;j++) {
			int x=(5+j)*s,z=-31-j/2;
			int height=8+(j*j+3*j)/4;
			c.box(x,3,z-1,x,5,z,HONEY);
			c.put(x,5,z+1,Blocks.NOTE_BLOCK);
			c.box(x,6,z,x,height,z,Blocks.QUARTZ_PILLAR);
			c.put(x,7,z+1,Blocks.POLISHED_BLACKSTONE_BRICK_SLAB);
			c.put(x,height,z+1,BRASS);
			c.put(x,height+1,z,GOLD);
			c.put(x,height+2,z,Blocks.END_ROD);
		}
		for (int s:SIDES) {
			c.box(4*s,4,-34,4*s,5,-33,IVORY);
			c.put(4*s,6,-34,Blocks.LECTERN);
			c.put(4*s,6,-33,Blocks.LANTERN);
		}
		c.box(-2,3,-39,2,3,-34,Blocks.SMOOTH_QUARTZ);
		c.box(-1,3,-34,1,3,-31,Blocks.DYED_TERRACOTTA.yellow());
	}

	private void sapling() {
		// A fork of the living tree reaches the steps on one side. A seed
		// cabinet and potting shelf have been fitted into the other fork.
		taper(OAK,-7,3,-34,1,-6,10,-39,2);
		taper(OAK,-6,10,-39,2,-2,16,-41,1);
		taper(PINE,-2,16,-41,1,4,18,-37,1);
		taper(OAK,-6,6,-34,1,-9,1,-29,1);
		taper(OAK,-6,6,-34,1,-4,2,-27,1);
		oval(Blocks.AZALEA_LEAVES,-4,16,-38,4,2,3);
		oval(Blocks.FLOWERING_AZALEA_LEAVES,2,18,-37,4,2,3);
		for (int i=0;i<3;i++) {
			int x=4+i;
			c.box(x,4,-37,x,6+i,-37,Blocks.BOOKSHELF);
			c.put(x,7+i,-37,PINE);
			c.put(x,8+i,-37,i==2 ? Blocks.LANTERN : Blocks.POTTED_FERN);
			c.put(x,4,-32,Blocks.STRIPPED_SPRUCE_WOOD);
		}
		c.put(4,5,-32,Blocks.POTTED_OAK_SAPLING);
		c.put(5,5,-32,Blocks.FLOWER_POT);
		c.put(6,5,-32,Blocks.POTTED_AZALEA);
		for (int x=-4;x<=-2;x++) {
			c.box(x,11+x+4,-37,x,16,-37,Blocks.OAK_LEAVES);
			c.put(x,11+x+4,-37,c.lamp);
		}
	}

	private void tidePools() {
		// Two glazed tidal channels run into the ribbed shell. The closed sides
		// and lids keep water out of the nave if a neighbouring block updates.
		for (int s:SIDES) {
			for (int v=0;v<8;v++) {
				int z=-39+v;
				for (int u=3;u<=6;u++) {
					int x=s*u;
					boolean rim=u==3 || u==6 || v==0 || v==7;
					c.put(x,1,z,v%3==1 ? Blocks.SEA_LANTERN : DARK);
					c.put(x,2,z,rim ? DARK : Blocks.WATER);
					c.put(x,3,z,rim ? Blocks.PRISMARINE_BRICKS : Blocks.STAINED_GLASS.lightBlue());
				}
			}
			for (int i=0;i<3;i++) {
				int x=(4+i)*s;
				int z=-37+i;
				c.box(x,4,z,x,6+i,z,Blocks.QUARTZ_PILLAR);
				c.put(x,7+i,z,SEA);
				c.put(x,8+i,z,Blocks.SEA_LANTERN);
				c.put(x,9+i,z,Blocks.QUARTZ_SLAB);
			}
		}
		c.box(-2,3,-32,2,3,-31,IVORY);
		c.box(0,3,-32,0,3,-30,SEA);
	}

	private void astrolabe() {
		// Tilt the ecliptic in front of the star field. The axis and its opposed
		// bearings support the gilded rings from the stone feet.
		for (int s:SIDES) {
			int x=7*s;
			c.box(x-1,3,-39,x+1,5,-37,MORTAR);
			c.box(x,6,-38,x,14,-38,BLACK);
			c.box(x-s,13,-38,x+s,14,-38,BRASS);
			c.put(x,14,-37,GOLD);
			c.box(x,4,-32,x,5,-31,BLACK);
			c.put(x,6,-31,Blocks.LANTERN);
		}
		for (int x=-6;x<=6;x++) {
			int height=chord(6,x);
			int lip=Math.abs(x)==6 ? 0 : chord(6,Math.abs(x)+1);
			for (int s:SIDES) c.box(x,14+s*lip,-38,x,14+s*height,-38,GOLD);
			int h=14+x/2;
			c.box(x,h,-39,x,h+1,-39,SEA);
			if (Math.abs(x)==6) c.box(x,14,-39,x,h,-39,BRASS);
		}
		c.box(-1,13,-39,1,15,-39,Blocks.SEA_LANTERN);
		c.put(0,14,-38,Blocks.STAINED_GLASS.lightBlue());
	}

	private void teaScreen() {
		// Translucent paper partitions slide behind a single flowering branch.
		for (int x=-6;x<=6;x++) for (int h=4;h<=16;h++) {
			boolean joint=x%3==0 || h==4 || h==6 || h==15;
			c.put(x,h,-40,joint ? OAK : h<6 ? Blocks.CHERRY_PLANKS : Blocks.STAINED_GLASS.white());
			if (h==16) c.put(x,h,-39,Blocks.STRIPPED_CHERRY_WOOD);
		}
		taper(OAK,6,3,-38,1,5,11,-38,1);
		brace(5,10,-38,-1,13,-38,OAK);
		brace(1,12,-38,-3,11,-38,OAK);
		for (int x:new int[]{-3,-1,2,4}) {
			int y=x==-1 ? 14 : x==-3 ? 11 : 12;
			oval(Blocks.CHERRY_LEAVES,x,y,-38,1,1,1);
			c.put(x,y,-37,Blocks.STAINED_GLASS.pink());
		}
		c.box(-7,3,-33,-4,3,-31,Blocks.STRIPPED_CHERRY_WOOD);
		c.box(-7,4,-33,-4,4,-33,OAK);
		c.put(-7,5,-33,Blocks.LANTERN);
		c.put(-6,5,-33,Blocks.FLOWER_POT);
		c.put(-5,5,-33,Blocks.FLOWER_POT);
		c.put(-4,5,-33,Blocks.POTTED_PINK_TULIP);
		c.put(-6,4,-31,Blocks.CARPET.magenta());
		c.put(-5,4,-31,Blocks.CARPET.pink());
	}
}
