package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

/** The coal stair turns under the archery lanes. Leave the firing line and target wiring above it intact. */
final class RelayStair {
	private RelayStair() {}

	static void build(KingdomLot p) {
		if (!p.near(17,11,36,23)) return;
		var trim=Blocks.POLISHED_TUFF;
		var stone=Blocks.DEEPSLATE_BRICKS;
		var red=Blocks.RED_NETHER_BRICKS;
		var brass=Blocks.CUT_COPPER.waxed().exposed();
		p.box(17,-12,11,35,-7,15,stone);
		p.box(18,-11,11,34,-8,14,Blocks.AIR);
		p.box(18,-12,11,20,-12,14,trim);
		p.box(19,-12,11,19,-12,13,brass);
		p.box(20,-12,13,24,-12,13,red);
		p.box(21,-11,11,24,-8,11,trim);
		p.box(17,-10,11,17,-10,15,brass);
		p.put(17,-10,13,Blocks.OCHRE_FROGLIGHT);
		p.hanging(22,-8,13);
		for(int i=0;i<6;i++) {
			int x=25+i,y=-11+i;
			p.box(x,y-1,11,x,y+4,15,stone);
			p.box(x,y+1,12,x,y+3,14,Blocks.AIR);
			p.box(x,y+1,11,x,y+1,11,red);
			p.box(x,y+1,15,x,y+1,15,red);
			for(int z=12;z<=14;z++) p.stair(x,y,z,Blocks.POLISHED_TUFF_STAIRS,Direction.EAST);
			if(i==1 || i==4) p.put(x,y+4,13,Blocks.OCHRE_FROGLIGHT);
		}
		p.box(31,-6,11,35,-1,15,stone);
		p.box(31,-5,12,34,-2,14,Blocks.AIR);
		p.box(31,-6,13,33,-6,13,brass);
		p.put(33,-3,11,Blocks.OCHRE_FROGLIGHT);
		for (int z=15;z<=20;z++) {
			int y=z-20;
			p.box(31,y-1,z,35,1,z,trim);
			p.box(32,y+1,z,34,3,z,Blocks.AIR);
			for(int x=32;x<=34;x++) p.stair(x,y,z,Blocks.POLISHED_TUFF_STAIRS,Direction.SOUTH);
			if(z<=16) p.box(32,y+4,z,34,0,z,stone);
		}
		// A low vent with a high copper hood above the head of the flight.
		p.box(31,1,11,35,1,11,stone);
		p.box(31,1,12,31,1,15,stone);
		p.box(35,1,12,35,1,15,stone);
		p.box(32,1,12,34,1,15,Blocks.COPPER_GRATE.waxed().exposed());
		for (int x:new int[]{31,35}) {
			p.box(x,1,19,x,4,20,Blocks.DARK_OAK_WOOD);
			p.put(x,2,20,brass);
			p.put(x,3,20,Blocks.OCHRE_FROGLIGHT);
			p.box(x,4,18,x,4,21,red);
		}
		p.box(32,4,19,34,4,20,Blocks.STRIPPED_DARK_OAK_WOOD);
		// The old lifting beam and pulley project past the two lamp posts.
		for(int side:new int[]{-1,1}) {
			var inward=side<0?Direction.EAST:Direction.WEST;
			for(int i=1;i<=3;i++) {
				int x=33+i*side,y=8-i;
				for(int z=17;z<=21;z++)
					p.stair(x,y,z,Blocks.DEEPSLATE_TILE_STAIRS,inward);
				p.box(x,y-1,18,x,y-1,20,i==3?Blocks.DARK_OAK_WOOD:red);
				p.corbel(x,y-1,21,Blocks.DARK_OAK_STAIRS,inward);
			}
			p.corbel(33+side,3,20,Blocks.DARK_OAK_STAIRS,inward.getOpposite());
			p.put(33+2*side,1,21,Blocks.CHISELED_TUFF_BRICKS);
			p.put(33+2*side,2,21,Blocks.POLISHED_TUFF_SLAB);
		}
		p.box(33,5,18,33,7,20,red);
		p.box(33,8,17,33,8,21,Blocks.DEEPSLATE_TILES);
		p.box(33,7,20,33,7,22,Blocks.DARK_OAK_WOOD);
		p.put(33,6,22,Blocks.IRON_CHAIN);
		p.hanging(33,5,22);
		p.put(33,5,21,Blocks.CHISELED_COPPER.waxed().exposed());
		p.box(32,0,21,34,0,23,trim);
		p.box(32,1,21,34,1,23,Blocks.AIR);
		p.box(33,0,21,33,0,23,brass);
	}
}
