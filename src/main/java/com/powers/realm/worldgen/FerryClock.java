package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The pilot's suspended watch, stopped at ten past ten. */
final class FerryClock {
	private static final int Z=-15;
	private static final Block BRASS=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block JADE=Blocks.CUT_COPPER.waxed().oxidized();
	private static final Block RIVET=Blocks.CHISELED_COPPER.waxed().exposed();

	// Seen from below, facing north, south is up. Leave a strip of ivory
	// between the raised hands and the hour marks for the view from the court.
	private static final String[] DIAL={
			"..........III..........",
			".....I....III....I.....",
			".....II....I....II.....",
			".......................",
			".I...................I.",
			".II.................II.",
			"..................M....",
			"......HHH.......MMM....",
			".......HHH...MMMM......",
			".II.....HHH.MMM.....II.",
			"IIII......H*M......IIII",
			".II.................II.",
			".......................",
			".......................",
			"...........B...........",
			".II.......BGB.......II.",
			".I.........B.........I.",
			".......................",
			".....II....I....II.....",
			".....I....III....I.....",
			"..........III.........."
	};

	private FerryClock() {}

	private static int height(int z) {
		return 41+Math.floorDiv(z-Z,2);
	}

	static void suspend(KingdomCanvas c,int x,int belly,int z) {
		if (Math.abs(z-Z)!=8) return;
		int base=height(z)+3;
		c.put(x,base,z,RIVET);
		c.box(x,base+1,z,x,belly-2,z,Blocks.IRON_CHAIN);
		c.put(x,belly-1,z,RIVET);
	}

	static void paint(KingdomCanvas c) {
		if (!c.near(-16,Z-14,16,Z+14)) return;
		for (int z=Math.max(c.minZ,Z-14);z<=Math.min(c.minZ+15,Z+14);z++) {
			int v=z-Z, y=height(z);
			for (int x=Math.max(c.minX,-16);x<=Math.min(c.minX+15,16);x++) {
				// Four times the squared radius on the 1:2 incline. A circle in the
				// watch plane projects to an ellipse on the chunk grid.
				int r=4*x*x+5*v*v;
				if (r>1089) continue;
				int a=Math.abs(x), b=Math.abs(v);
				c.box(x,y+1,z,x,y+2,z,r>841 ? JADE : Blocks.STRIPPED_DARK_OAK_WOOD);
				if (r>625) {
					// Twelve lamps set into the bezel keep the ivory dial legible under the hull.
					Block rim=r>961 ? JADE : r>841 ? Blocks.DARK_PRISMARINE : r>729 ? BRASS : Blocks.POLISHED_BLACKSTONE;
					boolean lamp=a==0 && b==13 || a==14 && b==0 || a==7 && b==11 || a==12 && b==6;
					if (a==10 && b==8) rim=RIVET;
					c.box(x,y-(lamp || r>961 ? 2 : 1),z,x,y,z,lamp ? Blocks.OCHRE_FROGLIGHT : rim);
					continue;
				}
				char mark=a<=11 && b<=10 ? DIAL[10-v].charAt(x+11) : '.';
				switch (mark) {
					case '*' -> {
						c.box(x,y-1,z,x,y,z,Blocks.GOLD_BLOCK);
						c.put(x,y-2,z,Blocks.OCHRE_FROGLIGHT);
					}
					case 'H' -> c.box(x,y-1,z,x,y,z,Blocks.DEEPSLATE_TILES);
					case 'I','M' -> c.box(x,y-1,z,x,y,z,Blocks.POLISHED_BLACKSTONE);
					case 'B' -> c.put(x,y,z,BRASS);
					case 'G' -> c.put(x,y,z,Blocks.GOLD_BLOCK);
					default -> c.put(x,y,z,Blocks.CALCITE);
				}
			}
		}
	}
}
