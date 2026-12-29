package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.properties.Half;

import static net.minecraft.world.level.block.Blocks.CONCRETE;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;

/** Looking west from the nave. Each feather sweeps up to a single bright eye. */
final class SevenLights {
	private static final int Y = 41, Z = -303;

	// Full colour, lowercase illuminated edge, numbered eyes in clockwise order.
	// The lead between feathers is deliberately wider at the turn of each tip.
	private static final String[] ROSE = {
			"..........+++++..........",
			".......+++#####+++.......",
			".....++###rrrRR###++.....",
			"....++#V#rrR1RRR###++....",
			"...++#VV#rRRR##oooo#++...",
			"..++#VV#rRRR##ooOOOo#++..",
			"..+#vVV#rRR##oOOOO2OO#+..",
			".+#vVVV#rRR#oOOO###OOO#+.",
			".+#vV7V#rR#oOO##yyy##O#+.",
			".+#vVVV#RR#OO#yyYYYYy##+.",
			"+###vVVV#R##*##YYYYYYy##+",
			"+#I#vVVV#R#***###YYYYYy#+",
			"+#II#vVVV#*****#g##YYYY#+",
			"+#iII#vVVV#***#GGg##Y3Y#+",
			"+#iIII##vv##*#B#GGg#YYY#+",
			".+#iIIII##II##B#GGg#YY#+.",
			".+#i6IIIIII#BBB#GGg#YY#+.",
			".+#iiIIIII#BBBb#GGgg###+.",
			"..+##iiii#BBBBb#GGgg##+..",
			"..++#####BBBBbb#G4gg#++..",
			"...++#BBBB5Bbb#GGgg#++...",
			"....++#Bbbbb##GGgg#++....",
			".....++###b##GG###++.....",
			".......+++#####+++.......",
			"..........+++++.........."
	};
	private static final String COLOURS = "ROYGBIV";
	private static final Block[] GLASS = {STAINED_GLASS.red(), STAINED_GLASS.orange(), STAINED_GLASS.yellow(),
			STAINED_GLASS.lime(), STAINED_GLASS.lightBlue(), STAINED_GLASS.blue(), STAINED_GLASS.purple()};
	private static final Block[] BACK = {CONCRETE.red(), CONCRETE.orange(), CONCRETE.yellow(), CONCRETE.lime(),
			CONCRETE.lightBlue(), CONCRETE.blue(), CONCRETE.purple()};

	private SevenLights() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-208,Z-13,-205,Z+13)) return;
		for (int row=0; row<ROSE.length; row++) {
			int y=Y+12-row;
			for (int col=0; col<ROSE[row].length(); col++) {
				int z=Z+12-col;
				char mark=ROSE[row].charAt(col);
				switch (mark) {
					case '.' -> surround(c,y,z);
					case '+' -> {
						c.box(-208,y,z,-207,y,z,Blocks.SMOOTH_QUARTZ);
						c.put(-206,y,z,Blocks.PEARLESCENT_FROGLIGHT);
					}
					case '#' -> c.box(-208,y,z,-207,y,z,Blocks.POLISHED_BLACKSTONE);
					case '*' -> {
						c.box(-208,y,z,-206,y,z,Blocks.PEARLESCENT_FROGLIGHT);
						if (y==Y && z==Z) c.put(-205,y,z,Blocks.SEA_LANTERN);
						else if (y!=Y && z!=Z) c.put(-205,y,z,STAINED_GLASS.yellow());
					}
					default -> feather(c,y,z,mark);
				}
			}
		}
		for (int side : new int[]{-1,1}) {
			int z=Z+13*side;
			c.box(-208,Y-5,z,-207,Y+5,z,Blocks.QUARTZ_PILLAR);
			c.put(-206,Y,z,Blocks.CHISELED_QUARTZ_BLOCK);
		}
	}

	private static void feather(KingdomCanvas c,int y,int z,char mark) {
		boolean eye=mark>='1' && mark<='7';
		int i=eye ? mark-'1' : COLOURS.indexOf(Character.toUpperCase(mark));
		boolean edge=Character.isLowerCase(mark);
		// Two coloured layers over the luminous vein, one over the raised jewel.
		c.put(-208,y,z,edge ? Blocks.PEARLESCENT_FROGLIGHT : BACK[i]);
		c.put(-207,y,z,eye ? Blocks.PEARLESCENT_FROGLIGHT : GLASS[i]);
		if (edge || eye) c.put(-206,y,z,GLASS[i]);
	}

	private static void surround(KingdomCanvas c,int y,int z) {
		int u=Math.abs(z-Z), v=Math.abs(y-Y);
		// Fold the outer moulding back into the stone at the four corners.
		if (u+v>21) return;
		c.put(-208,y,z,Blocks.POLISHED_TUFF);
		if (u*u+v*v<=184) c.put(-207,y,z,Blocks.SMOOTH_QUARTZ);
		if (u==10 && v==10) {
			c.put(-207,y,z,Blocks.CHISELED_QUARTZ_BLOCK);
			c.put(-206,y,z,Blocks.GOLD_BLOCK);
			c.put(-205,y,z,STAINED_GLASS.yellow());
		} else if (Math.abs(u-10)+Math.abs(v-10)==1) {
			c.put(-207,y,z,Blocks.QUARTZ_BRICKS);
			c.state(-206,y,z,Blocks.QUARTZ_STAIRS.defaultBlockState()
					.setValue(StairBlock.FACING,Direction.WEST)
					.setValue(StairBlock.HALF,y<Y ? Half.BOTTOM : Half.TOP));
		}
	}
}
