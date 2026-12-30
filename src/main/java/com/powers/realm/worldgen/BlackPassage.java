package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The old assay hall. An upper passage once let a clerk watch the procession unseen. */
final class BlackPassage {
	private static final Block BRICK=Blocks.POLISHED_BLACKSTONE_BRICKS, STONE=Blocks.POLISHED_BLACKSTONE;
	private static final Block RUNE=Blocks.CHISELED_POLISHED_BLACKSTONE, STEP=Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS;
	private static final Block RED=Blocks.NETHER_BRICKS, SLATE=Blocks.DEEPSLATE_TILES;
	private static final Block BAND=Blocks.CUT_COPPER.waxed().exposed(), GRATE=Blocks.COPPER_GRATE.waxed().exposed();
	private static final int[] VAULT={20,20,20,19,18,17,16,14,13,12,11};
	private static final int[] DOME={23,23,23,22,22,21,20,19,18,16,14,12,10,9};

	private BlackPassage() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-13,-15,21,48)) return;
		if (c.near(-11,-15,11,27)) hall(c);
		if (c.near(-13,22,13,48)) crypt(c);
		if (c.near(5,6,20,20)) stairwell(c);
	}

	private static void hall(KingdomCanvas c) {
		c.box(-11,1,-15,11,21,-15,BRICK);
		c.box(-11,1,27,11,21,27,RED);
		for (int x=-10;x<=10;x++) {
			int d=Math.abs(x), h=VAULT[d];
			c.box(x,1,-14,x,h,26,Blocks.AIR);
			c.box(x,h+1,-14,x,21,26,d==4 || d==9 ? STONE : RED);
			Block tile=d==3 ? STONE : d==4 ? RED : d<=2 ? BRICK : SLATE;
			c.box(x,0,-14,x,0,27,tile);
			for (int z=-10;z<=22;z+=8) {
				c.box(x,h-1,z,x,h,z,d==5 ? BAND : BRICK);
				c.put(x,h-2,z,d==0 ? RUNE : STONE);
				if (d==3 || d==4) c.put(x,0,z,d==3 ? RUNE : BAND);
			}
		}
		for (int sign=-1;sign<=1;sign+=2) {
			c.box(sign*11,1,-14,sign*11,12,26,RED);
			c.box(sign*11,1,-14,sign*11,1,26,STONE);
			c.box(sign*11,9,-14,sign*11,9,26,Blocks.CHISELED_NETHER_BRICKS);
			for (int z=-10;z<=22;z+=8) pier(c,sign,z);
			for (int z=-6;z<=18;z+=8) {
				c.box(sign*11,2,z-1,sign*11,7,z+1,Blocks.BLACKSTONE);
				c.box(sign*11,3,z,sign*11,6,z,Blocks.POLISHED_BASALT);
				c.box(sign*10,7,z-1,sign*10,7,z+1,STONE);
				c.put(sign*10,6,z,Blocks.IRON_CHAIN);
				new KingdomLot(c,0,0,0).hanging(sign*10,5,z);
				vent(c,sign*5,sign>0 && z==18 ? 19 : z);
			}
			panel(c,sign);
		}
		c.box(-3,0,-15,3,0,-15,BRICK);
		c.box(-3,1,-15,3,9,-15,Blocks.AIR);
		c.box(-4,10,-14,4,10,-14,STONE);
		c.box(-2,11,-14,2,11,-14,Blocks.GILDED_BLACKSTONE);
		c.put(0,10,-14,RUNE);
		c.put(0,12,-14,BAND);
		c.put(0,13,-14,Blocks.OCHRE_FROGLIGHT);
		c.put(0,14,-14,Blocks.POLISHED_BLACKSTONE_SLAB);
		pendant(c,-6,10);
		pendant(c,10,9);
	}

	private static void vent(KingdomCanvas c,int x,int z) {
		c.put(x,-1,z,Blocks.SHROOMLIGHT);
		c.put(x,0,z,GRATE);
	}

	private static void pier(KingdomCanvas c,int s,int z) {
		Direction wall=s>0 ? Direction.EAST : Direction.WEST;
		var p=new KingdomLot(c,0,0,0);
		c.box(7*s,1,z-1,10*s,1,z+1,STONE);
		c.box(8*s,2,z-1,10*s,10,z+1,BRICK);
		c.box(7*s,2,z,7*s,9,z,Blocks.POLISHED_BASALT);
		c.box(8*s,10,z-1,10*s,11,z+1,STONE);
		c.box(7*s,10,z,7*s,12,z,STONE);
		p.corbel(6*s,10,z,STEP,wall);
		c.put(7*s,9,z,RUNE);
		c.put(7*s,3,z,Blocks.GILDED_BLACKSTONE);
		for (int a=-1;a<=1;a+=2) {
			c.stair(7*s,2,z+a,STEP,wall);
			c.box(8*s,4,z+a,8*s,8,z+a,Blocks.SMOOTH_BASALT);
			p.corbel(7*s,10,z+a,STEP,wall);
		}
		int lean=((z<0)==(s>0) ? -1 : 1);
		c.box(7*s,1,z,7*s,2,z,Blocks.OBSIDIAN);
		c.put(6*s,0,z,Blocks.OBSIDIAN);
		c.put(6*s,0,z+lean,Blocks.BLACKSTONE);
		c.put(5*s,0,z+lean,Blocks.OBSIDIAN);
		c.put(5*s,0,z+lean*2,Blocks.SMOOTH_BASALT);
		c.put(6*s,0,z-lean,Blocks.STAINED_GLASS.cyan());
		c.put(6*s,-1,z-lean,Blocks.SEA_LANTERN);
	}

	// The embers sit behind coloured glass. There is no liquid or burning surface.
	private static void panel(KingdomCanvas c,int s) {
		c.box(4*s,1,-14,4*s,11,-14,Blocks.POLISHED_BASALT);
		c.put(4*s,2,-14,BAND);
		c.put(4*s,9,-14,RUNE);
		c.box(8*s,1,-14,8*s,13,-14,STONE);
		c.box(5*s,1,-14,7*s,1,-14,RUNE);
		for (int y=2;y<=14;y++) {
			boolean left=(y+s+3)%7<3;
			for (int i=5;i<=7;i++) {
				boolean tip=(y>=13 && i!=6) || (y==12 && i==5);
				boolean heart=left ? i==6 : i==7;
				c.put(i*s,y,-15,heart ? Blocks.OCHRE_FROGLIGHT : Blocks.SHROOMLIGHT);
				c.put(i*s,y,-14,tip ? STONE : heart && y%4==0 ? Blocks.STAINED_GLASS.yellow()
						: i==5 && left ? Blocks.STAINED_GLASS.red() : Blocks.STAINED_GLASS.orange());
			}
		}
		c.put(6*s,15,-14,BAND);
		for (int x=5;x<=7;x++) c.stair(s*x,1,-13,STEP,Direction.NORTH);
	}

	private static void pendant(KingdomCanvas c,int z,int h) {
		c.box(0,h+1,z,0,20,z,Blocks.IRON_CHAIN);
		c.put(0,h+4,z,BAND);
		c.put(0,h,z,Blocks.CHISELED_NETHER_BRICKS);
		c.put(0,h-1,z,Blocks.IRON_CHAIN);
		new KingdomLot(c,0,0,0).hanging(0,h-2,z);
		for (int i=0;i<4;i++) {
			var p=new KingdomLot(c,0,z,i);
			p.across(1,h,0,Blocks.NETHER_BRICK_FENCE);
			p.put(2,h,0,BAND);
			p.put(2,h+1,0,Blocks.IRON_CHAIN);
			p.put(2,h+2,0,GRATE);
			p.across(1,h+2,0,Blocks.IRON_BARS);
			p.put(0,h+2,0,STONE);
			p.put(3,h,0,GRATE);
			p.hanging(3,h-1,0);
			p.put(2,h,1,Blocks.NETHER_BRICK_SLAB);
			p.put(2,h,2,GRATE);
			p.put(1,h,2,Blocks.NETHER_BRICK_SLAB);
			p.hanging(2,h-1,2);
		}
	}

	private static void crypt(KingdomCanvas c) {
		int left=Math.max(-13,c.minX), right=Math.min(13,c.minX+15);
		int north=Math.max(22,c.minZ), south=Math.min(48,c.minZ+15);
		for (int x=left;x<=right;x++) for (int z=north;z<=south;z++) {
			int a=Math.abs(x), b=Math.abs(z-35);
			int r=(int)Math.round(Math.sqrt(a*a+b*b));
			if (r>13) continue;
			if (r==13) {
				if (z<=27 && a<=10) continue;
				c.box(x,1,z,x,12,z,RED);
				c.put(x,1,z,BRICK);
				c.put(x,8,z,STONE);
				c.put(x,9,z,Blocks.CHISELED_NETHER_BRICKS);
				continue;
			}
			boolean rib=x==0 || b==0 || a==b;
			int h=DOME[r]-(rib && r>=3 ? 1 : 0);
			if (z<27 && a<=10 && h<=VAULT[a]) continue;
			c.box(x,1,z,x,h,z,Blocks.AIR);
			Block arch=rib ? STONE : r==6 || r==10 ? BRICK : RED;
			c.box(x,h+1,z,x,24,z,arch);
			if (rib && (r==6 || r==10)) c.put(x,h+1,z,BAND);
			if (r<=2) {
				c.put(x,24,z,Blocks.OCHRE_FROGLIGHT);
				c.put(x,23,z,r==2 ? GRATE : Blocks.STAINED_GLASS.orange());
			}
			Block tile=r==9 || r==4 ? STONE : r>=10 ? BRICK : SLATE;
			if (rib && r>=3) tile=r==4 || r==9 ? BAND : RUNE;
			c.put(x,0,z,tile);
		}
		// Seven stations around the well. The north station was opened into the nave.
		for (int turn=0;turn<4;turn++) {
			var p=new KingdomLot(c,0,35,turn);
			if (turn!=2) station(p,0,11);
			station(p,8,8);
			vent(c,turn<2 ? 4 : -4,turn%2==0 ? 41 : 29);
			vent(c,turn<2 ? 6 : -6,turn%2==0 ? 38 : 32);
		}
		c.box(0,18,35,0,23,35,Blocks.IRON_CHAIN);
		c.put(0,17,35,GRATE);
		new KingdomLot(c,0,0,0).hanging(0,16,35);
		c.box(-2,0,37,2,0,41,BRICK);
		c.put(0,0,39,Blocks.LODESTONE);
	}

	private static void station(KingdomLot p,int x,int z) {
		p.box(x-1,1,z,x+1,1,z,STONE);
		p.box(x,2,z,x,12,z,Blocks.POLISHED_BASALT);
		p.put(x,2,z,RUNE);
		p.put(x,7,z,BAND);
		p.box(x-1,8,z,x+1,8,z,STONE);
		p.put(x,8,z-1,Blocks.GILDED_BLACKSTONE);
		p.put(x,7,z-1,Blocks.IRON_CHAIN);
		p.hanging(x,6,z-1);
		p.stair(x,1,z-1,STEP,Direction.SOUTH);
		for (int i=-1;i<=1;i+=2) {
			p.box(x+i,2,z,x+i,6,z,Blocks.NETHER_BRICK_FENCE);
			p.put(x+i,7,z,BRICK);
			p.corbel(x+i,8,z-1,STEP,Direction.SOUTH);
		}
	}

	private static void stairwell(KingdomCanvas c) {
		// Two wide flights wrap a solid spine. Its slotted bronze windows light both flights.
		c.box(12,1,7,20,16,7,RED);
		c.box(20,1,8,20,16,20,RED);
		c.box(11,1,7,11,16,20,BRICK);
		c.box(12,1,20,19,16,20,BRICK);
		c.box(12,16,8,19,16,19,SLATE);
		c.box(12,0,16,19,0,19,BRICK);
		c.box(12,1,16,19,15,19,Blocks.AIR);
		c.box(12,10,16,19,10,19,STONE);
		c.box(12,5,8,19,5,10,BRICK);
		c.box(12,6,8,19,15,10,Blocks.AIR);
		c.box(12,1,11,13,15,15,RED);
		c.box(16,1,11,17,15,15,Blocks.POLISHED_BASALT);
		for (int z=11;z<=15;z++) {
			int up=16-z, back=z-5;
			c.box(14,up+1,z,15,15,z,Blocks.AIR);
			c.box(18,back+1,z,19,15,z,Blocks.AIR);
			for (int x=14;x<=15;x++) {
				c.stair(x,up,z,STEP,Direction.NORTH);
				c.stair(x+4,back,z,STEP,Direction.SOUTH);
			}
			if (z%2==1) {
				c.put(16,up+2,z,Blocks.SHROOMLIGHT);
				c.put(17,back+2,z,Blocks.SHROOMLIGHT);
				c.put(16,up+1,z,BAND);
				c.put(17,back+1,z,BAND);
			}
		}
		c.box(16,6,11,17,6,11,RUNE);
		c.box(12,6,7,19,6,7,STONE);
		c.box(15,7,7,16,11,7,Blocks.GILDED_BLACKSTONE);
		c.box(15,8,7,16,9,7,Blocks.STAINED_GLASS.orange());
		c.box(15,8,6,16,9,6,Blocks.OCHRE_FROGLIGHT);
		c.box(14,8,7,14,10,7,BAND);
		c.box(17,8,7,17,10,7,BAND);
		c.box(13,11,16,17,11,16,BRICK);
		for (int x=14;x<=16;x++) new KingdomLot(c,0,0,0).across(x,12,16,Blocks.IRON_BARS);
		for (int x=13;x<=17;x+=4) c.put(x,12,16,RUNE);
		c.box(16,1,16,19,3,16,RED);
		c.box(16,4,16,19,9,16,BRICK);
		c.box(17,1,17,18,1,17,Blocks.SPRUCE_PLANKS);
		c.put(17,2,17,Blocks.LANTERN);
		c.put(18,2,17,Blocks.FLOWER_POT);
		c.put(19,1,17,Blocks.CRAFTING_TABLE);
		c.put(19,11,19,Blocks.CARTOGRAPHY_TABLE);
		c.put(19,12,19,Blocks.LANTERN);
		for (int y=0;y<=10;y+=10) {
			c.box(9,y,16,12,y,19,BRICK);
			c.box(9,y+1,16,12,y+4,19,Blocks.AIR);
			c.box(9,y+5,16,12,y+5,19,STONE);
			c.box(9,y+1,20,11,y+5,20,BRICK);
			c.box(9,y+1,15,11,y+5,15,BRICK);
			c.put(10,y+5,18,Blocks.OCHRE_FROGLIGHT);
			c.put(9,y+5,18,GRATE);
		}
		gallery(c);
	}

	private static void gallery(KingdomCanvas c) {
		var p=new KingdomLot(c,0,0,0);
		c.box(5,10,16,9,10,19,BRICK);
		c.box(5,10,16,5,10,19,BAND);
		for (int z=16;z<=19;z++) p.at(5,z,1).across(0,11,0,Blocks.IRON_BARS);
		for (int z=16;z<=19;z+=3) {
			c.put(5,11,z,RUNE);
			c.put(5,12,z,Blocks.LANTERN);
			p.corbel(5,9,z,STEP,Direction.EAST);
			p.corbel(6,8,z,STEP,Direction.EAST);
			c.box(6,9,z,9,9,z,STONE);
			c.box(7,8,z,10,8,z,BRICK);
			c.box(8,7,z,10,7,z,STONE);
			for (int x=6;x<=8;x++) p.across(x,11,z,Blocks.IRON_BARS);
		}
		c.put(6,11,17,Blocks.CHISELED_COPPER.waxed().unaffected());
		c.put(8,11,16,Blocks.POLISHED_BASALT);
		c.put(8,11,19,Blocks.POLISHED_BASALT);
	}
}
