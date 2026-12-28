package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.Blocks;

/** Guard routes through the keep, its lookout towers and the armoury above the firing line. */
final class KeepGallery extends CastleStone {
	private static final Block TILE = Blocks.RED_NETHER_BRICKS;
	private static final Block BEAM = Blocks.STRIPPED_SPRUCE_WOOD;

	KeepGallery(KingdomCanvas c) { super(c); }

	@Override void build() {
		belfry();
		if (c.near(-64,19,-32,52)) passage();
		if (c.near(47,35,77,65)) falconry();
		if (c.near(-18,-78,18,-42)) bellStages();
	}

	/** The patrol path curves round the roots of the oak, then meets the stair on the level. */
	private static int path(int z) {
		return Math.clamp(45-z/2,47,54);
	}

	/** Reserve the sloping shoulders before the banks and their surface litter are laid. */
	static boolean footway(int x,int z) {
		return z>=-39 && z<=-5 && Math.abs(x-path(z))<=2 || Math.abs(z)<=4 && x<=58;
	}

	/** Tie the lintel and its bracketed roof to the curtain, leaving the turn beneath it clear. */
	void postern(int s) {
		if (!c.near(Math.min(45*s,65*s),-42,Math.max(45*s,65*s),35)) return;
		for (int z=-39;z<=-5;z++) {
			for (int d=-2;d<=2;d++) {
				int x=(path(z)+d)*s;
				int grain=RealmLandscape.hash(x,z);
				Block worn=grain%4==0?Blocks.ANDESITE:Blocks.POLISHED_ANDESITE;
				if (Math.abs(d)==2) worn=grain%3==0?Blocks.MOSSY_COBBLESTONE:Blocks.TUFF_BRICKS;
				c.put(x,0,z,worn);
				c.box(x,1,z,x,3,z,Blocks.AIR);
			}
		}
		for(int z=-4;z<=4;z++) {
			c.box(46*s,0,z,48*s,0,z,Math.abs(z)==4?Blocks.TUFF_BRICKS:Blocks.POLISHED_ANDESITE);
		}
		// The paving crosses the threshold and turns into the tower. A narrow red
		// course repeats the bend, with a lit grille on the outside of the elbow.
		c.box(54*s,0,-38,59*s,0,-36,Blocks.POLISHED_ANDESITE);
		c.box(57*s,0,-37,62*s,0,-37,TILE);
		c.box(62*s,0,-42,62*s,0,-37,TILE);
		c.put(62*s,0,-37,Blocks.CHISELED_STONE_BRICKS);
		var gate=new KingdomLot(c,59*s,-37,s==1?1:3);
		gate.box(-1,1,-5,1,5,-5,OAK);
		gate.box(0,2,-6,0,4,-6,c.lamp);
		for(int y=2;y<=4;y++) gate.across(0,y,-5,Blocks.IRON_BARS);
		for(int t:SIDES) {
			gate.box(2*t,1,0,3*t,2,2,Blocks.TUFF_BRICKS);
			gate.box(2*t,2,1,3*t,5,1,TILE);
			gate.box(3*t,2,2,3*t,6,2,BEAM);
			gate.put(3*t,1,3,Blocks.MOSSY_STONE_BRICKS);
			gate.stair(3*t,2,3,Blocks.TUFF_BRICK_STAIRS,Direction.NORTH);
			gate.put(2*t,4,2,Blocks.CHISELED_STONE_BRICKS);
			gate.corbel(2*t,5,2,Blocks.RED_NETHER_BRICK_STAIRS,Direction.NORTH);
			gate.box(3*t,7,1,3*t,7,3,OAK);
			gate.put(3*t,6,3,Blocks.IRON_CHAIN);
			gate.hanging(3*t,5,3);
			gate.box(2*t,7,2,2*t,8,2,OAK);
			gate.stair(2*t,9,2,Blocks.DARK_OAK_STAIRS,t<0?Direction.EAST:Direction.WEST);
			gate.box(2*t,1,0,2*t,4,t==s?-3:-1,BEAM);
		}
		// Cover the arch with a projecting, stepped drip course.
		for(int u=-4;u<=4;u++) {
			int y=10-Math.abs(u)/2;
			gate.box(u,y-1,1,u,y-1,2,OAK);
			gate.box(u,y,1,u,y,2,TILE);
			gate.stair(u,y,3,Blocks.RED_NETHER_BRICK_STAIRS,Direction.NORTH);
		}
		gate.box(0,7,2,0,8,2,c.trim);
		gate.put(0,7,2,c.lamp);
		guardWalk(s);
	}

	/** Splayed piers carry the walkway. Recesses underneath shelter the lamp niches. */
	private void guardWalk(int s) {
		var wall=new KingdomLot(c,59*s,0,s==1?1:3);
		for(int z=-34;z<=-6;z++) {
			int u=z*s;
			wall.put(u,1,0,z%3==0?Blocks.MOSSY_STONE_BRICKS:Blocks.TUFF_BRICKS);
			wall.put(u,2,0,Blocks.ANDESITE);
			wall.put(u,9,0,OAK);
			wall.put(u,10,1,BEAM);
			if ((z+34)%9==0) {
				wall.box(u-1,1,1,u+1,2,2,Blocks.TUFF_BRICKS);
				wall.box(u,3,1,u,8,1,Blocks.POLISHED_ANDESITE);
				wall.stair(u,3,2,Blocks.STONE_BRICK_STAIRS,Direction.NORTH);
				wall.box(u,7,1,u,9,2,OAK);
				wall.corbel(u,6,2,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
				wall.put(u,8,2,c.trim);
			} else if ((z+34)%9==4) {
				wall.box(u-1,3,0,u+1,7,0,TILE);
				wall.box(u,4,-1,u,6,-1,c.lamp);
				for (int y=4;y<=6;y++) wall.across(u,y,0,Blocks.IRON_BARS);
				wall.put(u,8,0,c.trim);
				for (int d=-1;d<=1;d++) {
					wall.stair(u+d,3,1,Blocks.STONE_BRICK_STAIRS,Direction.NORTH);
					wall.corbel(u+d,7-Math.abs(d),1,Blocks.RED_NETHER_BRICK_STAIRS,Direction.NORTH);
				}
			}
		}
		for(int z=-39;z<=35;z++) {
			if (Math.abs(z)<=3) continue;
			if (z%6==0 || Math.abs(z)==4) wall.put(z*s,11,1,OAK);
			else wall.across(z*s,11,1,Blocks.DARK_OAK_FENCE);
		}
		for(int t:SIDES) for(int i=1;i<=10;i++) {
			int x=(48+i)*s;
			c.box(x,1,4*t,x,i,4*t,i%3==1?Blocks.TUFF_BRICKS:STONE);
			c.put(x,i,4*t,TILE);
			c.stair(x,i+1,4*t,Blocks.DARK_OAK_STAIRS,s>0?Direction.EAST:Direction.WEST);
			if (i==1 || i==10) {
				c.put(x,i+1,4*t,OAK);
				c.put(x,i+2,4*t,Blocks.LANTERN);
			}
		}
	}

	/** Repeat the four structural bays around the ladder and the open lantern shaft.
	 * Lower the braces on the top floor so they sit under the parapet. */
	void lookout(int x,int y,int z,int h) {
		if (!c.near(x-11,z-11,x+11,z+11)) return;
		int tie=Math.min(y+10,h-1);
		course(x,y,z,6,6,BEAM);
		course(x,y,z,8,8,Blocks.SPRUCE_PLANKS);
		course(x,tie,z,9,10,OAK);
		for(int side=0;side<4;side++) {
			var p=new KingdomLot(c,x,z,side);
			// A brass-bound newel at each turn, with a low rail between them.
			for(int i=-2;i<=2;i++) p.across(i,y+1,-5,Blocks.DARK_OAK_FENCE);
			for(int t:SIDES) {
				p.put(3*t,y+1,-5,BEAM);
				p.put(3*t,y+1,-4,OAK);
				p.put(4*t,y,-6,c.trim);
				p.box(5*t,y+1,-9,5*t,tie,-9,OAK);
				p.box(5*t,y+2,-9,5*t,tie-2,-9,BEAM);
				p.box(5*t,tie-2,-9,5*t,tie-1,-8,OAK);
				p.put(5*t,tie-2,-8,c.trim);
				p.corbel(4*t,tie-1,-9,Blocks.DARK_OAK_STAIRS,t>0?Direction.EAST:Direction.WEST);
			}
			p.put(4,y+1,-4,Blocks.CUT_COPPER.waxed().exposed());
			p.put(4,y+2,-4,Blocks.DARK_OAK_SLAB);
			// Carry the stepped diagonal window on an oak sill. Red side lights
			// soften the exposed lamp without sealing the centre of the window.
			p.box(6,y+1,-8,8,y+1,-6,OAK);
			p.box(6,y+2,-8,8,y+2,-8,BEAM);
			p.box(8,y+2,-8,8,y+2,-6,BEAM);
			p.box(7,y+2,-8,7,tie-1,-8,c.glass);
			p.box(8,y+2,-7,8,tie-1,-7,c.glass);
			p.box(6,y+2,-8,6,tie,-8,OAK);
			p.box(8,y+2,-6,8,tie,-6,OAK);
			p.box(7,tie-1,-8,8,tie-1,-7,TILE);
			p.put(7,y+2,-7,Blocks.SPRUCE_SLAB);
			window(p,y,tie,(side&1)==1);
		}
	}

	/** A shuttered lower opening behind each workbench. The other bays have
	 * benches below the slit and a red and gold shield between the shutters. */
	private void window(KingdomLot p,int y,int tie,boolean rack) {
		if (!rack) {
			p.box(-4,y+1,-10,4,y+1,-10,OAK);
			p.box(-4,y+2,-10,4,y+4,-10,BEAM);
			for(int i=-2;i<=2;i++) {
				p.box(i,y+2+Math.abs(i)/2,-10,i,y+4,-10,i==0?c.trim:TILE);
				if (i!=0) p.stair(i,y+1,-9,Blocks.SPRUCE_STAIRS,Direction.NORTH);
			}
			p.put(0,y+3,-10,Blocks.CHISELED_STONE_BRICKS);
			p.box(-4,y+5,-10,4,y+5,-10,OAK);
		} else {
			p.box(-1,y+1,-10,1,y+3,-10,BEAM);
			p.box(0,y+2,-10,0,y+3,-10,c.glass);
			p.put(0,y+3,-11,c.lamp);
			p.put(0,y+4,-10,c.trim);
		}
		for(int t:SIDES) {
			p.shutter(t,y+2,-9,Blocks.SPRUCE_TRAPDOOR);
			p.shutter(t,y+3,-9,Blocks.SPRUCE_TRAPDOOR);
			p.corbel(3*t,y+5,-9,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
			if(tie<=y+5) continue;
			p.box(2*t,y+6,-10,2*t,tie,-10,BEAM);
			p.box(3*t,y+6,-10,4*t,tie,-10,TILE);
			p.put(3*t,y+6,-10,c.trim);
			if(tie>y+7) {
				p.stair(3*t,y+6,-9,Blocks.RED_NETHER_BRICK_STAIRS,Direction.NORTH);
				p.corbel(t,tie-1,-10,Blocks.DARK_OAK_STAIRS,t>0?Direction.EAST:Direction.WEST);
			}
		}
	}

	private void passage() {
		// Each slice overlaps its neighbour. Five unobstructed blocks between the parapets.
		for (int i=5;i<=25;i++) {
			int x=-33-i, z=20+i;
			c.box(x-3,28,z,x+3,28,z,Blocks.SPRUCE_PLANKS);
			c.box(x-3,29,z,x+3,34,z,Blocks.AIR);
			if (i<7 || i>23) continue;
			int spring=25-(i-15)*(i-15)/7;
			c.box(x-5,spring,z,x+5,27,z,STONE);
			c.box(x-4,27,z,x+4,27,z,TILE);
			for (int s : SIDES) {
				int u=x+5*s;
				c.box(u-s,28,z,u,29,z,BEAM);
				c.box(u,spring,z,u,spring+1,z,PALE);
				c.box(u,34,z,u,35,z,OAK);
				if ((i-7)%4==0) {
					c.box(u-s,29,z,u,34,z,OAK);
					c.put(u+s,28,z,OAK);
					c.put(u+s,29,z,Blocks.LANTERN);
					c.box(u,30,z,u,33,z,BEAM);
				} else c.put(u,30,z,Blocks.SPRUCE_SLAB);
			}
			for (int a=-6;a<=6;a++) {
				int roof=40-Math.abs(a);
				c.box(x+a,roof,z,x+a,roof+1,z,Math.abs(a)==6 || a==0 ? OAK : TILE);
			}
		}
		// Projecting box window and the hanging guild sign.
		c.box(-47,27,33,-40,28,38,BEAM);
		c.box(-45,29,34,-41,33,37,PALE);
		c.box(-44,30,35,-42,32,37,c.glass);
		c.box(-44,29,34,-42,33,35,Blocks.AIR);
		for (int y=0;y<=3;y++) c.box(-46+y,34+y,33,-40-y,34+y,38-y,TILE);
		c.box(-44,25,38,-42,27,38,OAK);
		c.box(-44,18,38,-42,24,38,Blocks.WOOL.red());
		c.put(-43,21,38,c.trim);
	}

	// The east tower was raised in timber after the last siege. The ladder comes out at the back.
	private void falconry() {
		int x=62,z=50;

		for (int s : SIDES) for (int t : SIDES) {
			c.box(x+6*s,37,z+6*t,x+6*s,50,z+6*t,OAK);
			c.box(x+8*s,37,z+3*t,x+8*s,49,z+3*t,BEAM);
			c.box(x+3*s,37,z+8*t,x+3*s,49,z+8*t,BEAM);
			brace(x+6*s,40,z+6*t,x+10*s,45,z+6*t,OAK);
			brace(x+6*s,40,z+6*t,x+6*s,45,z+10*t,OAK);
			c.put(x+6*s,38,z+5*t,OAK);
			c.put(x+6*s,39,z+5*t,Blocks.LANTERN);
		}
		course(x,45,z,0,11,BEAM);
		course(x,46,z,8,11,OAK);
		for (int y=47;y<=54;y++) {
			course(x,y,z,8,9,PALE);
			if (y==53) course(x,y,z,9,10,BEAM);
		}
		for (int s : SIDES) {
			for (int d=-3;d<=3;d+=3) {
				c.box(x+d,48,z+8*s,x+d,52,z+9*s,c.glass);
				c.box(x+8*s,48,z+d,x+9*s,52,z+d,c.glass);
				c.put(x+d,47,z+10*s,Blocks.SPRUCE_SLAB);
				c.put(x+10*s,47,z+d,Blocks.SPRUCE_SLAB);
			}
			c.box(x+5*s,47,z-5,x+5*s,54,z+5*s,OAK);
			c.box(x-5,47,z+5*s,x+5,54,z+5*s,OAK);
		}
		// The circular roof rises from a projecting timber eave.
		course(x,55,z,0,11,OAK);
		var ladder=Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING,Direction.SOUTH);
		c.box(x,37,z-5,x,53,z-5,OAK);
		for (int y=37;y<=45;y++) c.state(x,y,z-4,ladder);
		c.box(x-1,46,z-4,x+1,49,z-2,Blocks.AIR);
		c.box(x-4,46,z-4,x-4,46,z+4,BEAM);
		c.put(x-4,46,z+1,Blocks.FLETCHING_TABLE);
		c.put(x-4,47,z+3,Blocks.LANTERN);
		c.box(x+4,46,z-4,x+4,46,z+4,BEAM);
		for (int d=-3;d<=3;d+=3) {
			c.put(x+4,47,z+d,Blocks.SPRUCE_FENCE);
			c.box(x+4,48,z+d-1,x+4,48,z+d+1,Blocks.SPRUCE_SLAB);
		}
		spire(x,56,z,12,25,TILE);
		pennon(x,81,z,Blocks.WOOL.red());
	}

	/** The bell shaft precedes the projecting stages so their beams key into its masonry. */
	private void belfry() {
		if (!c.near(-19,-77,19,-43)) return;
		for (int s : SIDES) {
			c.box(-13,1,-60+13*s,13,83,-60+14*s,PALE);
			c.box(13*s,1,-74,14*s,83,-46,PALE);
			for (int h=14; h<=80; h+=16) {
				lancet(0,h,-60+13*s,false,3,12,c.glass,STONE);
				lancet(13*s,h,-60,true,3,12,c.glass,STONE);
			}
			for (int t : SIDES) {
				int x=13*s, z=-60+13*t;
				c.box(x-2,1,z-2,x+2,88,z+2,STONE);
				spire(x,88,z,4,14,BladeKeep.ROOF);
			}
		}
		c.box(-4,1,-54,4,10,-45,Blocks.AIR);
		arch(0,8,-46,5,false,STONE);
		for (int s : SIDES) {
			c.box(10*s,1,-69,11*s,6,-51,Blocks.BOOKSHELF);
			bench(s*7,-60,Blocks.CARTOGRAPHY_TABLE);
		}
		chandelier(0,82,-60,65);
		battlements(0,83,-60,15,PALE);
		for (int x=-10;x<=10;x+=5) for (int s : SIDES) {
			c.box(x-1,84,-60+s*10,x+1,95,-60+s*10,OAK);
			c.box(s*10,84,-60+x-1,s*10,95,-60+x+1,OAK);
		}
		c.box(-11,95,-71,11,96,-49,OAK);
		c.box(-3,87,-63,3,91,-57,c.trim);
		c.box(-4,86,-64,4,87,-56,Blocks.RAW_GOLD_BLOCK);
		c.box(0,91,-60,0,95,-60,Blocks.IRON_CHAIN);
		spire(0,97,-60,16,26,BladeKeep.ROOF);
		pennon(0,123,-60,Blocks.WOOL.red());
	}

	private void bellStages() {
		for (int side=0;side<4;side++) {
			var p=new KingdomLot(c,0,-60,side);
			for (int y=10;y<=74;y+=16) {
				p.box(-11,y,14,11,y,15,Blocks.STONE_BRICKS);
				p.box(-11,y+1,15,11,y+1,15,Blocks.POLISHED_ANDESITE_SLAB);
				for (int s : SIDES) {
					p.box(s*6,y+1,14,s*7,y+15,15,BEAM);
					p.box(s*8,y-3,15,s*10,y,16,Blocks.COBBLESTONE);
					p.box(s*5,y+6,16,s*7,y+11,16,TILE);
					p.put(s*6,y+7,16,c.trim);
					p.put(s*6,y+12,16,Blocks.LANTERN);
					p.line(s*6,y+6,15,s*2,y+13,15,OAK);
				}
			}
		}
	}
}
