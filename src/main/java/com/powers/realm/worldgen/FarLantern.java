package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** A pass over a split in the snow, with switchback stairs to the light that guides the dead. */
final class FarLantern {
	private FarLantern() {}
	private static final Block OAK=Blocks.STRIPPED_DARK_OAK_WOOD;
	private static final Block RIB=Blocks.POLISHED_BLACKSTONE_BRICKS;
	private static final Block LENS=Blocks.STAINED_GLASS.lightBlue();

	static void paint(KingdomCanvas c) {
		bridge(c);
		if(!c.near(-16,-16,16,16)) return;
		for(int x=c.minX;x<=c.minX+15;x++) for(int z=c.minZ;z<=c.minZ+15;z++) {
			int a=Math.abs(x),b=Math.abs(z);
			int r=Math.max(Math.max(a,b),(5*(a+b)+3)/7);
			if(r>14) continue;
			int w=Math.min(a,b);
			if(r<=11) c.put(x,0,z,r<8?Blocks.SPRUCE_PLANKS:Blocks.POLISHED_ANDESITE);
			if(r==9) {
				for(int y=1;y<=29;y++) {
					if(z>0 && a<=2 && y<=6-a) continue;
					int course=y%8;
					boolean slit=w<=1 && course>=2 && course<=5 && y>7;
					Block wall=slit ? LENS : w==3 || course==0 ? RIB :
							y<=5 ? Blocks.DEEPSLATE_BRICKS : y<=13 ? Blocks.TUFF_BRICKS : Blocks.STONE_BRICKS;
					c.put(x,y,z,wall);
				}
			}
			if(r==10 && w==3) {
				c.box(x,1,z,x,31,z,RIB);
				for(int y=3;y<30;y+=8) c.put(x,y,z,Blocks.CHISELED_STONE_BRICKS);
			}
			for(int y=8;y<32;y+=8) if(r<=8) c.put(x,y,z,w==3 ? OAK : Blocks.SPRUCE_PLANKS);
			if(r==10) for(int y:new int[]{7,16,24}) c.put(x,y,z,Blocks.DEEPSLATE_TILE_SLAB);
			if(r<=12) {
				c.put(x,31,z,Blocks.DEEPSLATE_TILES);
				c.put(x,32,z,r==12?RIB:Blocks.SPRUCE_PLANKS);
				if(r==12) {
					c.put(x,33,z,RIB);
					c.put(x,34,z,w%3==0 ? Blocks.CHISELED_STONE_BRICKS : Blocks.DEEPSLATE_BRICK_SLAB);
				}
			}
			if(r==8 && !(w==0)) {
				c.box(x,33,z,x,40,z,w==3 ? OAK : w==2 ? Blocks.STAINED_GLASS.blue() : LENS);
				c.put(x,34,z,w==3 ? OAK : Blocks.LAPIS_BLOCK);
			}
			if(r<=11) {
				int roof=41+Math.max(0,10-r)+Math.max(0,7-r)+Math.max(0,5-r)*2;
				boolean seam=w==0||a==b;
				c.box(x,roof-3,z,x,roof,z,seam ? RIB : r>7 ? Blocks.DEEPSLATE_TILES :
						r>4 ? Blocks.DYED_TERRACOTTA.blue() : Blocks.PRISMARINE_BRICKS);
				if(seam) c.put(x,roof+1,z,Blocks.DEEPSLATE_TILE_SLAB);
			}
		}
		for(int k=0;k<4;k++) {
			var p=new KingdomLot(c,0,0,k);
			for(int s:new int[]{-1,1}) {
				p.box(s*3,28,9,s*3,32,11,OAK);
				p.line(s*3,25,9,s*3,29,13,OAK);
				p.box(s*3,30,12,s*3,33,12,Blocks.DEEPSLATE_BRICKS);
				p.put(s*3,34,12,Blocks.SEA_LANTERN);
				p.put(s*3,35,12,Blocks.DEEPSLATE_TILE_SLAB);
				p.box(s*3,1,10,s*3,4,12,RIB);
				p.stair(s*3,5,12,Blocks.DEEPSLATE_BRICK_STAIRS,Direction.NORTH);
				p.put(s*3,5,11,Blocks.CHISELED_STONE_BRICKS);
				p.put(s*3,6,11,Blocks.SOUL_LANTERN);
				// The lower desk overlooks a different side of the pass on each floor.
				if(k==0 || s<0) continue;
				int floor=k*8;
				p.box(-2,floor+1,7,2,floor+1,7,Blocks.SPRUCE_PLANKS);
				p.put(2,floor+2,7,Blocks.LANTERN);
				p.box(-4,floor+1,6,-3,floor+4,6,Blocks.BOOKSHELF);
				p.workstation(-3,floor+1,5,k==1 ? Blocks.CARTOGRAPHY_TABLE : k==2 ? Blocks.LOOM : Blocks.BARREL);
			}
			p.box(-3,40,8,3,40,8,OAK);
			p.line(-3,39,8,-1,37,8,OAK);
			p.line(3,39,8,1,37,8,OAK);
			p.put(0,38,8,Blocks.SEA_LANTERN);
			p.box(0,39,8,0,40,8,OAK);
			p.box(-2,40,9,2,40,11,Blocks.DEEPSLATE_TILES);
			// Four tiny turrets frame the gallery, with a slit of light between roof and timber.
			p.box(7,28,7,9,36,9,OAK);
			p.box(7,35,7,9,36,9,LENS);
			p.box(8,35,8,8,36,8,Blocks.SEA_LANTERN);
			p.box(6,37,6,10,37,10,RIB);
			p.box(7,38,7,9,40,9,Blocks.DEEPSLATE_TILES);
			p.box(8,41,8,8,44,8,RIB);
		}
		keepersRoom(c);
		NorthPass.flights(new KingdomLot(c,-2,0,0),4,OAK,Blocks.DARK_OAK_STAIRS);
		// The lens hangs over the stairwell. Both paths off the top landing stay clear.
		c.box(-1,36,-1,1,36,1,RIB);
		c.box(0,37,0,0,40,0,Blocks.SEA_LANTERN);
		for(int s:new int[]{-1,1}) {
			c.box(s,37,0,s,40,0,LENS);
			c.box(0,37,s,0,40,s,LENS);
		}
		c.box(0,66,0,0,70,0,Blocks.IRON_BARS);
		c.put(0,71,0,Blocks.LIGHTNING_ROD.waxed().unaffected());
	}

	private static void keepersRoom(KingdomCanvas c) {
		var p=new KingdomLot(c,0,0,0);
		// Two bays, one for repairing lamps, the other for travellers waiting out the weather.
		for(int s:new int[]{-1,1}) {
			for(int z:new int[]{-3,3}) {
				c.box(6*s,1,z,6*s,7,z,OAK);
				c.line(6*s,5,z,4*s,7,z,OAK);
				c.box(6*s,2,z,6*s,2,z,Blocks.CUT_COPPER.waxed().exposed());
				c.box(4*s,6,z,4*s,7,z,Blocks.IRON_CHAIN);
				p.hanging(4*s,5,z);
			}
			c.box(3*s,0,-3,3*s,0,7,OAK);
			c.box(6*s,7,-3,6*s,7,3,OAK);
			c.box(7*s,1,-4,7*s,3,-3,Blocks.BOOKSHELF);
			c.box(4*s,1,-7,4*s,2,-6,Blocks.BARREL);
			c.put(4*s,3,-7,Blocks.SOUL_LANTERN);
			// Retaining straps across the glass at the lamp chamber.
			c.box(s,39,-1,s,39,1,Blocks.CUT_COPPER.waxed().exposed());
			c.box(-1,39,s,1,39,s,Blocks.CUT_COPPER.waxed().exposed());
			c.put(s,37,s,Blocks.COPPER_GRATE.waxed().exposed());
			c.box(3*s,33,-5,5*s,33,-4,OAK);
			c.put(4*s,34,-5,s>0?Blocks.DAYLIGHT_DETECTOR:Blocks.LANTERN);
		}
		c.box(7,1,-2,7,1,3,Blocks.POLISHED_ANDESITE);
		p.workstation(7,2,-1,Blocks.GRINDSTONE);
		c.put(7,2,2,Blocks.LANTERN);
		p.workstation(7,1,0,Blocks.SMITHING_TABLE);
		p.workstation(7,1,1,Blocks.BLAST_FURNACE);
		c.box(-8,1,-2,-8,4,2,Blocks.BOOKSHELF);
		c.box(-6,1,-1,-6,1,2,Blocks.SPRUCE_PLANKS);
		p.workstation(-6,2,1,Blocks.LECTERN);
		c.put(-6,2,-1,Blocks.LANTERN);
		for(int z:new int[]{-1,1}) p.stair(-5,1,z,Blocks.SPRUCE_STAIRS,Direction.EAST);
	}

	private static void bridge(KingdomCanvas c) {
		if(!c.near(-43,28,-16,38)) return;
		for(int x=-41;x<=-18;x++) {
			int h=3+(int)Math.round((x+29.5)*(x+29.5)*.069);
			c.box(x,0,31,x,0,35,x%5==0?OAK:Blocks.SPRUCE_PLANKS);
			c.box(x,1,32,x,4,34,Blocks.AIR);
			for(int s:new int[]{-1,1}) {
				int z=33+s*2;
				c.put(x,1,z,Blocks.SPRUCE_PLANKS);
				c.put(x,2,z,Blocks.SPRUCE_SLAB);
				c.box(x,h,33+3*s,x,h+1,33+3*s,OAK);
				c.put(x,0,33+3*s,Blocks.STRIPPED_SPRUCE_WOOD);
				if((x&1)==0) {
					c.box(x,0,33+3*s,x,h-1,33+3*s,Blocks.IRON_CHAIN);
					c.box(x,-1,33,x,-1,33+3*s,OAK);
				}
				if(x==-41 || x==-18) {
					c.box(x,-4,z,x,11,z,OAK);
					c.box(x,8,33,x,9,z,OAK);
					c.put(x,12,z,Blocks.SOUL_LANTERN);
				}
			}
		}
	}
}
