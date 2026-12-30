package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static net.minecraft.core.Direction.NORTH;

/** The open lantern above the drowned vault. The stair and the back of
 * each carved face share the same pier, so both walks can see the light. */
public final class CrownOfGlass {
	public static final BlockPos SOUTH_STAIR=new BlockPos(3169,143,48);
	public static final BlockPos HIGH_WALK=new BlockPos(3174,189,51);
	private static final int[] SIDES={-1,1};
	private static final Block PALE=Blocks.SMOOTH_QUARTZ;
	private static final Block ASH=Blocks.POLISHED_DIORITE;
	private static final Block MILK=Blocks.POLISHED_CALCITE;
	private static final Block CUT=Blocks.CHISELED_QUARTZ_BLOCK;
	private static final Block VIOLET=Blocks.PURPUR_BLOCK;
	private static final Block FLUTE=Blocks.PURPUR_PILLAR;
	private static final Block INK=Blocks.DYED_TERRACOTTA.purple();
	private static final Block DARK=Blocks.DARK_PRISMARINE;
	private static final Block BRIGHT=Blocks.SEA_LANTERN;
	private static final Block LENS=Blocks.STAINED_GLASS.cyan();
	private static final Block FOAM=Blocks.CUT_COPPER.waxed().oxidized();
	private static final Block SEAL=Blocks.CHISELED_COPPER.waxed().oxidized();
	private static final Block RISE=Blocks.SMOOTH_QUARTZ_STAIRS;
	private static final Block STEP=Blocks.POLISHED_DIORITE_STAIRS;

	private CrownOfGlass() {}

	public static void paint(KingdomCanvas c) {
		if (!c.near(-60,-60,60,60)) return;
		var p=new KingdomLot(c,0,0,0);
		arcade(c);
		for (int s:SIDES) {
			if (c.near(s*39-2,-2,s*39+2,2)) hatch(p.at(s*39,0,0));
		}
		for (int i=0;i<4;i++) {
			var pair=p.at(0,0,i);
			for (int side:SIDES) {
				var t=pair.at(side*17,40,0);
				if (t.near(-9,-9,9,9)) pier(t);
			}
		}
		gallery(c);
		for (int turn:new int[]{0,2}) {
			var t=p.at(0,0,turn).at(17,40,0);
			if (t.near(-9,-9,9,9)) stair(t);
		}
		CrownLantern.paint(c);
		SeaObservatory.paint(c);
	}

	// Only the north side of the opening is unguarded. Holding forwards
	// against the last rung carries the player straight onto the vault roof.
	private static void hatch(KingdomLot p) {
		for (int x=-1;x<=1;x++) {
			p.put(x,79,2,LENS);
			p.put(x,80,2,Blocks.DARK_PRISMARINE_SLAB);
		}
		for (int s:SIDES) {
			p.box(2*s,79,-1,2*s,79,1,LENS);
			p.box(2*s,80,-1,2*s,80,1,Blocks.DARK_PRISMARINE_SLAB);
			for (int end:SIDES) {
				p.put(2*s,79,2*end,DARK);
				p.put(2*s,80,2*end,end<0?BRIGHT:SEAL);
				p.put(2*s,81,2*end,Blocks.POLISHED_DIORITE_SLAB);
			}
			p.put(s,79,-2,MILK);
			p.put(s,80,-2,Blocks.POLISHED_CALCITE_SLAB);
		}
	}

	// A pointed span between two adjacent piers. Fold the diagonal spans
	// onto the same cross section, keeping the full depth of the archivolt.
	private static final int[] ARCH={118,118,117,116,115,114,113,112,110,108,106,104,102};
	private static void arcade(KingdomCanvas c) {
		for (int x=c.minX;x<c.minX+16;x++) for (int z=c.minZ;z<c.minZ+16;z++) {
			int rr=x*x+z*z;
			if (rr>55*55 || rr<33*33) continue;
			int r=(int)Math.round(Math.sqrt(rr));
			int a=Math.max(Math.abs(x),Math.abs(z)),b=Math.min(Math.abs(x),Math.abs(z));
			int u=Math.min(b,(int)Math.round((a-b)*.70710678));
			int d=u==b?a:(int)Math.round((a+b)*.70710678);
			if (r==54) {
				int post=Math.min(Math.abs(u-10),Math.min(u,Math.abs(u-20)));
				c.put(x,79,z,post==0?SEAL:LENS);
				c.put(x,80,z,post==0?MILK:Blocks.DARK_PRISMARINE_SLAB);
				if (post==0) c.put(x,81,z,Blocks.POLISHED_CALCITE_SLAB);
			}
			if (d<34 || d>48 || u>=ARCH.length) continue;
			int edge=Math.abs(d-41);
			int base=ARCH[u]+switch(edge) {case 7->2; case 6->0; case 4->-1; default->1;};
			if (edge==7) {
				c.put(x,base,z,PALE);
				c.put(x,base+1,z,ASH);
				if (u>=6 && u<=12) {
					int half=3-Math.abs(u-9);
					c.box(x,118-half,z,x,118+half,z,MILK);
					if (half>=1) c.box(x,119-half,z,x,117+half,z,DARK);
					if (half==3) c.put(x,118,z,BRIGHT);
				}
				continue;
			}
			c.box(x,base,z,x,121,z,edge==6?VIOLET:ASH);
			c.put(x,base,z,edge==4?PALE:edge<=1?DARK:MILK);
			if (edge==6) {
				c.put(x,base+1,z,CUT);
				c.put(x,base+2,z,INK);
				if (base<=116) c.put(x,base+3,z,FLUTE);
			}
			// A pendant keystone directly over each of the eight openings.
			if (u<=1 && edge<=1) {
				c.box(x,116,z,x,119,z,DARK);
				c.put(x,115,z,u==0 || edge==0?BRIGHT:FOAM);
				if (u==0 && edge==0) {
					c.put(x,114,z,SEAL);
					c.put(x,113,z,LENS);
				}
			}
		}
	}

	private static void pier(KingdomLot p) {
		// The cloth-coloured recess runs behind the pale mouldings. Four
		// smaller half-columns carry the corners of the upper gallery.
		p.box(-5,79,-5,5,121,5,VIOLET);
		p.box(-6,79,-6,6,80,6,ASH);
		p.box(-6,81,-5,6,81,5,DARK);
		p.box(-5,81,-6,5,81,6,DARK);
		for (int turn=0;turn<4;turn++) {
			var f=p.at(0,0,turn);
			f.box(-4,82,6,4,83,6,MILK);
			f.box(-3,84,6,3,84,6,INK);
			f.box(-2,85,5,2,113,5,INK);
			f.box(0,85,5,0,112,5,FLUTE);
			for (int u=-3;u<=3;u++) {
				f.stair(u,79,7,STEP,NORTH);
				f.stair(u,80,6,RISE,NORTH);
			}
			for (int s:SIDES) {
				f.box(3*s,84,5,3*s,112,5,FLUTE);
				f.box(4*s,84,6,4*s,112,6,FLUTE);
				f.put(4*s,84,6,CUT);
				f.put(4*s,110,6,MILK);
				f.put(4*s,111,6,SEAL);
				// The foot of each flute splays into the broad lower moulding.
				f.box(4*s,79,7,4*s,87,7,ASH);
				f.put(4*s,85,7,CUT);
				f.stair(4*s,88,7,RISE,NORTH);
				f.put(3*s,84,7,MILK);
				f.stair(3*s,85,7,STEP,NORTH);
			}
			f.box(5,82,5,5,114,5,Blocks.CALCITE_PILLAR);
			f.box(5,85,5,5,107,5,FLUTE);
			f.box(5,82,6,5,85,6,ASH);
			f.box(6,82,5,6,85,5,ASH);
			f.put(5,84,5,BRIGHT);
			f.put(5,108,5,BRIGHT);
			f.corbel(4,109,7,RISE,NORTH);
			f.corbel(-4,109,7,RISE,NORTH);
			carving(f);
			capital(f);
		}
	}

	private static void carving(KingdomLot f) {
		// Two separate diamond mouldings embrace a stepped, backlit jewel.
		// Keep the dark inner bevel visible between the pearl and the glass.
		for (int u=-5;u<=5;u++) {
			int rise=2*(5-Math.abs(u));
			for (int s:SIDES) {
				int y=97+s*rise;
				f.box(u,y,6,u,y+s,6,ASH);
				f.box(u,y,7,u,y+s,7,PALE);
				f.put(u,y,8,Math.abs(u)==5?CUT:MILK);
				if (s>0) f.stair(u,y+1,8,RISE,NORTH);
				else f.corbel(u,y-1,8,RISE,NORTH);
			}
			if (Math.abs(u)>3) continue;
			int depth=2*(3-Math.abs(u));
			f.box(u,97-depth,6,u,97+depth,6,DARK);
			f.put(u,97-depth,7,FOAM);
			f.put(u,97+depth,7,FOAM);
			if (depth==0) continue;
			f.box(u,98-depth,6,u,96+depth,6,BRIGHT);
			f.box(u,98-depth,7,u,96+depth,7,LENS);
			if (Math.abs(u)<=1) f.box(u,96+Math.abs(u),8,u,98-Math.abs(u),8,FOAM);
		}
		f.put(0,97,8,BRIGHT);
		f.put(0,97,9,Blocks.STAINED_GLASS.lightBlue());
		for (int y:new int[]{85,109}) {
			f.put(0,y,6,SEAL);
			f.put(0,y,7,BRIGHT);
			f.put(0,y,8,LENS);
			for (int s:SIDES) {
				f.put(s,y,6,ASH);
				f.put(s,y,7,CUT);
			}
		}
	}

	private static void capital(KingdomLot f) {
		f.box(-5,112,6,5,112,6,MILK);
		f.box(-6,113,5,6,114,6,ASH);
		f.box(-6,115,5,6,115,6,DARK);
		f.box(-6,116,5,6,120,6,VIOLET);
		f.box(-6,121,5,6,121,6,PALE);
		for (int u=-6;u<=6;u++) {
			int h=116+Math.min(3,Math.abs(u));
			f.corbel(u,114,7,RISE,NORTH);
			f.box(u,h,7,u,121,7,FLUTE);
			f.put(u,h,7,ASH);
			f.put(u,h+1,7,PALE);
			if (Math.abs(u)<=4) {
				f.corbel(u,h+1,8,STEP,NORTH);
				f.box(u,h+2,8,u,121,8,MILK);
				f.put(u,121,8,SEAL);
			}
		}
		f.put(0,119,8,BRIGHT);
		f.put(0,119,9,LENS);
	}

	private static void gallery(KingdomCanvas c) {
		for (int x=c.minX;x<c.minX+16;x++) for (int z=c.minZ;z<c.minZ+16;z++) {
			int r=(int)Math.round(Math.sqrt(x*x+z*z));
			if (r<33 || r>52) continue;
			int a=Math.abs(x),b=Math.abs(z);
			int spoke=Math.min(Math.min(a,b),Math.abs(a-b));
			boolean edge=r==33 || r==52;
			if (r>=35 && r<=50) c.put(x,122,z,r==35 || r==50?MILK:ASH);
			c.put(x,123,z,edge?ASH:DARK);
			Block inlay=switch (r) {
				case 34,51 -> DARK;
				case 36,49 -> FOAM;
				case 41,44 -> ASH;
				default -> MILK;
			};
			if (!edge && spoke==0) inlay=r==38 || r==47?BRIGHT:DARK;
			if (spoke==1 && (r==38 || r==47)) inlay=SEAL;
			c.put(x,124,z,SeaObservatory.paving(a,b,r,inlay));
			if (edge) {
				c.put(x,125,z,spoke==0?BRIGHT:LENS);
				c.put(x,126,z,spoke==0?SEAL:Blocks.DARK_PRISMARINE_SLAB);
			}
		}
	}

	private static void stair(KingdomLot p) {
		// Enter on the left side of the pier. Two short first steps and
		// eleven four-step flights reach the upper rim without a ladder.
		p.box(-8,79,0,-3,81,1,Blocks.AIR);
		var gate=p.at(-6,0,1);
		gate.box(0,82,1,1,82,1,PALE);
		gate.box(0,83,1,1,83,1,DARK);
		for (int i:new int[]{-1,2}) {
			gate.box(i,79,1,i,82,1,Blocks.CALCITE_PILLAR);
			gate.put(i,82,1,BRIGHT);
			gate.put(i,83,1,CUT);
		}
		gate.put(0,84,1,SEAL);
		gate.put(1,84,1,SEAL);
		int y=78;
		for (int turn=0;turn<12;turn++) {
			var f=p.at(0,0,turn);
			for (int d=turn==0?-1:1;d>=-2;d--) {
				y++;
				f.box(-4,y+1,d,-3,y+3,d,Blocks.AIR);
				for (int x=-4;x<=-3;x++) f.stair(x,y,d,x==-4?STEP:RISE,NORTH);
			}
			f.box(-4,y,-4,-2,y,-3,MILK);
			f.box(-4,y+1,-4,-2,y+3,-3,Blocks.AIR);
			if (y==124) break;
			f.box(-3,y+1,-8,-3,y+3,-6,Blocks.AIR);
			f.box(-3,y+1,-5,-3,y+3,-5,LENS);
			f.put(-2,y+2,-2,BRIGHT);
			f.put(-2,y+1,-2,SEAL);
		}
		p.box(-2,125,2,2,125,2,LENS);
		p.box(-2,125,5,2,125,5,LENS);
		p.box(2,125,3,2,125,4,LENS);
		p.box(-2,126,2,2,126,2,Blocks.DARK_PRISMARINE_SLAB);
		p.box(-2,126,5,2,126,5,Blocks.DARK_PRISMARINE_SLAB);
		p.box(2,126,3,2,126,4,Blocks.DARK_PRISMARINE_SLAB);
		for (int z:new int[]{2,5}) {
			p.put(-2,125,z,BRIGHT);
			p.put(-2,126,z,SEAL);
		}
	}
}
