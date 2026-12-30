package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.BasilicaCraft.BLACK;
import static com.powers.realm.worldgen.BasilicaCraft.BONE;
import static com.powers.realm.worldgen.BasilicaCraft.DUSK;
import static com.powers.realm.worldgen.BasilicaCraft.FLUTE;
import static com.powers.realm.worldgen.BasilicaCraft.KNOT;
import static com.powers.realm.worldgen.BasilicaCraft.LEAD;
import static com.powers.realm.worldgen.BasilicaCraft.RIM;
import static com.powers.realm.worldgen.BasilicaCraft.SPIKE;
import static com.powers.realm.worldgen.BasilicaCraft.STONE;
import static com.powers.realm.worldgen.BasilicaCraft.TILE;
import static com.powers.realm.worldgen.BasilicaCraft.TRIM;
import static com.powers.realm.worldgen.BasilicaCraft.VEIN;

/** South approach to the Hollow Court. The walk divides under the organ:
 * level passage to the witnesses, two red flights to the seat above. */
final class VeilWalk {
	private VeilWalk() {}

	private static final int[] SIDES={-1,1};
	private static final Block BRASS=Blocks.CUT_COPPER.waxed().unaffected();
	private static final Block STUD=Blocks.CHISELED_COPPER.waxed().unaffected();
	private static final Block BOOT=Blocks.POLISHED_BLACKSTONE;
	private static final Block RED=Blocks.RED_NETHER_BRICKS;
	private static final Block INK=Blocks.DYED_TERRACOTTA.blue();
	private static final Block BLUE=Blocks.LAPIS_BLOCK;
	private static final Block EMBER=Blocks.SHROOMLIGHT;
	private static final Block SHADE=Blocks.POLISHED_BLACKSTONE_BRICK_SLAB;
	private static final Block GRILLE=Blocks.COPPER_GRATE.waxed().exposed();

	static void paint(RealmLandscape land) {
		int x=land.minX-SovereignCourt.X,z=land.minZ-SovereignCourt.Z;
		if (x>17 || x+15< -17 || z>223 || z+15<135) return;
		var c=new KingdomCanvas(5,x,z,(u,h,v,state)->
				land.state(u+SovereignCourt.X,64+h,v+SovereignCourt.Z,state));
		paving(c);
		if (c.near(-11,135,11,147)) stair(c);
		if (c.near(-6,148,6,164)) vault(c,148,164,10);
		if (c.near(-6,181,6,185)) vault(c,181,185,14);
		for (int s:SIDES) {
			int hand=s>0?1:3;
			if (c.near(13*s-4,210,13*s+4,218)) pillar(new KingdomLot(c,13*s,214,0));
			for (int d:new int[]{174,188,196,204}) {
				var guard=new KingdomLot(c,9*s,d,hand);
				if (guard.near(-2,-2,2,2)) sentry(guard,s,d==188 || d==204);
			}
			for (int d:new int[]{167,219}) {
				var hood=new KingdomLot(c,8*s,d,hand);
				if (hood.near(-1,-1,1,1)) brazier(hood,d==219);
			}
		}
	}

	private static void paving(KingdomCanvas c) {
		for (int z=Math.max(137,c.minZ);z<=Math.min(223,c.minZ+15);z++) {
			boolean pools=z>=165 && z<=179 || z>=186 && z<=217;
			int extent=z<=141?2:pools?11:z>=218?Math.min(10,226-z):4;
			int fold=Math.min(Math.abs(z-174),Math.abs(z-200));
			for (int x=Math.max(-extent,c.minX);x<=Math.min(extent,c.minX+15);x++) {
				int a=Math.abs(x);
				Block b=switch(a) {
					case 0,1,2 -> fold+a==3 ? Blocks.NETHER_BRICKS : RED;
					case 3 -> fold==0 || z==147 || z==185 || z==218 ? VEIN : INK;
					case 4 -> fold<=1 ? DUSK : BOOT;
					case 5,6 -> pools ? channel(c,x,z,a==5) : LEAD;
					case 7 -> z==179 || z==218 ? STUD : DUSK;
					case 8,9 -> LEAD;
					default -> a==extent ? BLACK : STONE;
				};
				c.put(x,0,z,b);
			}
		}
	}

	// The strip of cobalt beneath each glazed channel picks up the nearest
	// brazier in amber. The glass stays flush with the surrounding paving.
	private static Block channel(KingdomCanvas c,int x,int z,boolean inner) {
		boolean light=!inner && (z==167 || z==191 || z==208 || z==217);
		c.put(x,-1,z,light?EMBER:inner?Blocks.DARK_PRISMARINE:BLUE);
		return light?Blocks.STAINED_GLASS.orange():inner?Blocks.STAINED_GLASS.black():Blocks.STAINED_GLASS.blue();
	}

	private static void stair(KingdomCanvas c) {
		// Lift the old blind-end lamp into the lintel of the undercroft.
		c.box(-2,1,137,2,3,141,Blocks.AIR);
		c.box(-2,4,137,2,4,141,BLACK);
		c.box(-2,5,137,2,5,141,RED);
		c.put(0,4,137,EMBER);
		for (int s:SIDES) {
			c.put(s,4,137,VEIN);
			c.box(3*s,1,137,3*s,4,141,Blocks.STRIPPED_DARK_OAK_WOOD);
			c.box(3*s,1,141,3*s,4,141,FLUTE);
			c.put(3*s,4,141,KNOT);
			c.box(3*s,5,137,3*s,5,141,DUSK);
			c.box(4*s,1,141,4*s,4,141,BLACK);
			c.put(4*s,5,141,STUD);
			// The original platform recedes in four steps below the pipes.
			c.box(4*s,1,135,10*s,5,140,BLACK);
			c.box(6*s,5,135,9*s,5,140,LEAD);
			c.box(5*s,5,135,5*s,5,140,VEIN);
			c.box(10*s,5,135,10*s,5,140,DUSK);
			for (int i=1;i<=5;i++) {
				int z=146-i;
				if (i>1) c.box(5*s,1,z,10*s,i-1,z,BLACK);
				for (int a=6;a<=9;a++) c.stair(a*s,i,z,a==6 || a==9?TRIM:Blocks.RED_NETHER_BRICK_STAIRS,Direction.NORTH);
				for (int a:new int[]{5,10}) {
					c.put(a*s,i,z,DUSK);
					c.stair(a*s,i+1,z,RIM,Direction.NORTH);
				}
			}
			c.put(5*s,2,145,STUD);
			c.put(5*s,3,145,EMBER);
			c.put(5*s,4,145,SHADE);
			c.put(10*s,6,141,VEIN);
			c.put(10*s,7,141,SPIKE);
			c.put(10*s,8,141,EMBER);
			c.put(10*s,9,141,SHADE);
		}
	}

	// The low organ chamber and the outer apse have separate pointed soffits.
	// Leave the pipes, the clerestory and the high gatehouse windows in place.
	private static void vault(KingdomCanvas c,int start,int end,int crown) {
		var p=new KingdomLot(c,0,0,0);
		for (int z=Math.max(start,c.minZ);z<=Math.min(end,c.minZ+15);z++) {
			boolean face=z==start || z==end;
			boolean rib=face || (z-start)%4==0;
			for (int x=-4;x<=4;x++) {
				int side=Math.abs(x);
				int spring=crown-side-(side==4?2:0)+(rib?0:1);
				c.box(x,1,z,x,spring-1,z,Blocks.AIR);
				c.box(x,spring,z,x,crown+1,z,rib?DUSK:BLACK);
				if (!rib) continue;
				if (side==0) c.put(x,spring,z,face?STUD:VEIN);
				else p.corbel(x,spring,z,side==4?TRIM:RIM,x<0?Direction.WEST:Direction.EAST);
				if (side==3) c.put(x,spring+1,z,INK);
			}
			for (int s:SIDES) {
				if (face || start==148) {
					c.box(5*s,1,z,5*s,crown+1,z,rib?FLUTE:BLACK);
					c.put(5*s,1,z,DUSK);
					c.put(5*s,3,z,rib?VEIN:INK);
					if (rib) c.put(5*s,crown-6,z,KNOT);
					else if ((z-start)%4==2) c.put(5*s,5,z,EMBER);
				}
				if (face) {
					c.box(s*6,1,z,s*6,crown-4,z,BLACK);
					c.put(s*6,crown-3,z,VEIN);
					c.stair(s*6,crown-2,z,TRIM,s<0?Direction.EAST:Direction.WEST);
				}
			}
		}
	}

	// The figures face across the walk. The outside ranks rest a hand on a
	// spear, the others hold a long shield over the folds of the cloak.
	private static void sentry(KingdomLot p,int hand,boolean spear) {
		p.box(-1,1,-1,1,1,1,DUSK);
		p.box(-1,2,-1,1,5,0,BLACK);
		p.box(0,2,0,0,5,0,spear?INK:RED);
		p.put(0,5,1,VEIN);
		for (int s:SIDES) {
			var inward=s<0?Direction.EAST:Direction.WEST;
			p.stair(s*2,1,0,TRIM,inward);
			p.stair(s,2,1,TILE,Direction.NORTH);
			p.stair(s,3,-2,TILE,Direction.SOUTH);
			p.put(s,2,-2,LEAD);
			p.put(s,3,-1,FLUTE);
			p.corbel(2*s,5,0,TRIM,inward);
			p.stair(2*s,6,0,TILE,inward);
			p.put(s,5,1,BOOT);
			p.put(s,6,0,DUSK);
			p.put(s,6,1,STONE);
			p.put(s,7,0,LEAD);
			p.stair(s,8,0,TILE,inward);
			p.stair(s,7,1,TRIM,inward);
		}
		p.box(0,6,-1,0,8,0,BOOT);
		p.put(0,6,0,Blocks.BLACKSTONE);
		p.put(0,7,0,Blocks.COAL_BLOCK);
		p.corbel(0,8,1,TRIM,Direction.NORTH);
		p.put(0,9,0,SHADE);
		p.stair(0,8,-1,TILE,Direction.SOUTH);
		if (spear) {
			p.put(2*hand,1,1,DUSK);
			p.box(2*hand,2,1,2*hand,8,1,SPIKE);
			p.put(2*hand,5,1,STUD);
			p.put(2*hand,9,1,Blocks.IRON_CHAIN);
			p.put(0,4,1,LEAD);
			p.put(-hand,4,1,FLUTE);
		} else {
			p.box(0,2,1,0,4,1,RED);
			p.put(0,3,2,STUD);
			p.put(0,2,2,Blocks.POLISHED_BLACKSTONE_WALL);
			p.put(0,4,2,Blocks.RED_NETHER_BRICK_SLAB);
			p.put(hand,4,1,FLUTE);
		}
	}

	private static void brazier(KingdomLot p,boolean fire) {
		p.box(-1,0,-1,1,0,1,DUSK);
		p.box(-1,1,-1,1,1,1,BLACK);
		p.box(-1,2,-1,1,2,1,DUSK);
		p.box(-1,3,-1,1,4,-1,RED);
		for (int s:SIDES) {
			p.box(s,3,0,s,4,0,BOOT);
			p.put(s,3,1,SPIKE);
			p.corbel(s,4,1,TRIM,Direction.NORTH);
			p.stair(s,5,1,TILE,s<0?Direction.EAST:Direction.WEST);
		}
		p.put(0,2,0,VEIN);
		p.put(0,3,0,fire?Blocks.CAMPFIRE:Blocks.SOUL_LANTERN);
		p.across(0,3,1,Blocks.IRON_BARS);
		p.box(-1,5,-1,1,5,0,BLACK);
		p.put(0,5,1,STUD);
		p.put(0,5,0,GRILLE);
		p.put(0,6,0,SHADE);
	}

	// Two freestanding needles just beyond the gate. A cut-back octagonal
	// foot, a hollow-looking enamel shaft, and four smaller caps round a spire.
	private static void pillar(KingdomLot p) {
		for (int x=-4;x<=4;x++) for (int z=-4;z<=4;z++) {
			int a=Math.abs(x),b=Math.abs(z),d=Math.max(a,b);
			if (a+b>6) continue;
			p.put(x,0,z,BLACK);
			if (d==4) {
				p.stair(x,1,z,TRIM,toward(x,z));
				continue;
			}
			p.box(x,1,z,x,2,z,LEAD);
			p.put(x,3,z,a+b==6?STUD:d==3?BONE:BLACK);
			if (d==3) p.stair(x,4,z,TILE,toward(x,z));
			else p.box(x,4,z,x,27,z,BLACK);
			if (d<3) {
				p.put(x,25,z,BRASS);
				p.put(x,26,z,DUSK);
				p.put(x,27,z,LEAD);
			}
		}
		for (int turn=0;turn<4;turn++) shaft(p.at(0,0,turn));
		for (int s:SIDES) for (int t:SIDES) {
			p.box(2*s,5,2*t,2*s,21,2*t,FLUTE);
			p.put(2*s,6,2*t,VEIN);
			p.put(2*s,20,2*t,STUD);
			p.put(2*s,28,2*t,VEIN);
			p.box(2*s,29,2*t,2*s,31,2*t,SPIKE);
			p.put(2*s,32,2*t,Blocks.IRON_CHAIN);
		}
		p.box(-1,28,-1,1,32,1,LEAD);
		p.put(0,30,0,EMBER);
		for (int i=0;i<4;i++) {
			var face=p.at(0,0,i);
			face.put(0,30,1,Blocks.STAINED_GLASS.blue());
			face.stair(0,33,1,TILE,Direction.NORTH);
		}
		p.box(0,33,0,0,35,0,BOOT);
		p.put(0,36,0,VEIN);
		p.box(0,37,0,0,39,0,SPIKE);
		p.put(0,40,0,Blocks.IRON_CHAIN);
	}

	private static Direction toward(int x,int z) {
		if (Math.abs(x)>Math.abs(z)) return x<0?Direction.EAST:Direction.WEST;
		return z<0?Direction.SOUTH:Direction.NORTH;
	}

	private static void shaft(KingdomLot p) {
		p.box(-1,5,2,1,22,2,INK);
		p.box(0,6,2,0,21,2,BLUE);
		p.box(-1,5,3,1,5,3,BLACK);
		p.put(0,6,3,STUD);
		p.stair(0,7,3,TRIM,Direction.NORTH);
		for (int s:SIDES) {
			p.box(s,6,3,s,9,3,DUSK);
			p.put(s,9,3,BRASS);
			p.stair(s,10,3,TILE,Direction.NORTH);
			p.put(s,14,2,BRASS);
			p.box(s,19,3,s,21,3,BLACK);
			p.corbel(s,18,3,TILE,Direction.NORTH);
		}
		p.put(0,13,2,BRASS);
		p.put(0,14,2,Blocks.STAINED_GLASS.red());
		p.put(0,14,1,EMBER);
		p.put(0,15,2,BRASS);
		p.put(0,20,2,STUD);
		for (int x=-2;x<=2;x++) {
			p.corbel(x,22,3,TRIM,Direction.NORTH);
			p.put(x,23,3,x==0?STUD:STONE);
			p.put(x,24,3,BLACK);
			p.put(x,25,3,BRASS);
			p.stair(x,26,3,TILE,Direction.NORTH);
			if (Math.abs(x)<2) {
				p.corbel(x,24,4,RIM,Direction.NORTH);
				p.stair(x,25,4,TRIM,Direction.NORTH);
			}
			if (Math.abs(x)<2) p.stair(x,28,2,TILE,Direction.NORTH);
		}
	}
}
