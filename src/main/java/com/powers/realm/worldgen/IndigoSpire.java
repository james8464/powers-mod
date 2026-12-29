package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.ANDESITE;
import static net.minecraft.world.level.block.Blocks.AZALEA_LEAVES;
import static net.minecraft.world.level.block.Blocks.CHISELED_STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.CHISELED_TUFF;
import static net.minecraft.world.level.block.Blocks.COARSE_DIRT;
import static net.minecraft.world.level.block.Blocks.COBBLESTONE;
import static net.minecraft.world.level.block.Blocks.CRACKED_STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_STAIRS;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_TILES;
import static net.minecraft.world.level.block.Blocks.FERN;
import static net.minecraft.world.level.block.Blocks.FLOWERING_AZALEA;
import static net.minecraft.world.level.block.Blocks.GRAVEL;
import static net.minecraft.world.level.block.Blocks.IRON_BARS;
import static net.minecraft.world.level.block.Blocks.LODESTONE;
import static net.minecraft.world.level.block.Blocks.MOSSY_COBBLESTONE;
import static net.minecraft.world.level.block.Blocks.MOSSY_COBBLESTONE_STAIRS;
import static net.minecraft.world.level.block.Blocks.MOSSY_STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.MOSSY_STONE_BRICK_STAIRS;
import static net.minecraft.world.level.block.Blocks.MOSS_BLOCK;
import static net.minecraft.world.level.block.Blocks.OAK_LEAVES;
import static net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE;
import static net.minecraft.world.level.block.Blocks.POLISHED_TUFF;
import static net.minecraft.world.level.block.Blocks.POPPY;
import static net.minecraft.world.level.block.Blocks.PRISMARINE_BRICKS;
import static net.minecraft.world.level.block.Blocks.SEA_LANTERN;
import static net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_STAIRS;
import static net.minecraft.world.level.block.Blocks.STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.STONE_BRICK_STAIRS;
import static net.minecraft.world.level.block.Blocks.STRIPPED_DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.TINTED_GLASS;
import static net.minecraft.world.level.block.Blocks.TUFF;
import static net.minecraft.world.level.block.Blocks.TUFF_BRICKS;
import static net.minecraft.world.level.block.Blocks.TUFF_BRICK_STAIRS;
import static net.minecraft.world.level.block.Blocks.WATER;

/** The Rain Stair. Local floor zero is the forest path, sixteen above the kingdom datum. */
final class IndigoSpire {
	private IndigoSpire() {}

	static void paint(KingdomCanvas raw) {
		if (!raw.near(-135,-326,-101,-292)) return;
		var c=new KingdomCanvas(5,raw.minX+118,raw.minZ+309,
				(x,y,z,state)->raw.state(x-118,y+16,z-309,state));
		shell(c);
		IndigoCrown.paint(c);
		IndigoMasonry.dress(c);
		for (int face=0;face<4;face++) {
			var p=new KingdomLot(c,0,0,face);
			if (!p.near(-10,4,11,13)) continue;
			mullions(p,face);
			for (int y=(3-face)*10;y<160;y+=40) flight(p,y);
		}
		basin(c);
		glade(c);
		IndigoMasonry.orchard(c);
	}

	// Drenched lower courses. The drier shoulders show several generations of repair.
	private static Block ashlar(int u,int y,int side) {
		int damp=hash(u+side*37,y/6)&15;
		int vein=hash(u/3+y/14,side+y/19)&7;
		if (y<4 || damp+vein+(y/22)<9) return (damp&3)==1 ? MOSSY_COBBLESTONE : MOSSY_STONE_BRICKS;
		if (y<10 && vein<=4) return TUFF_BRICKS;
		if ((hash(u+13*side,y)&15)==3) return CRACKED_STONE_BRICKS;
		return damp==14 ? COBBLESTONE : STONE_BRICKS;
	}

	private static void shell(KingdomCanvas c) {
		for (int x=Math.max(-9,c.minX);x<=Math.min(9,c.minX+15);x++) {
			for (int z=Math.max(-9,c.minZ);z<=Math.min(9,c.minZ+15);z++) {
				int a=Math.abs(x),b=Math.abs(z),r=Math.max(a,b);
				if (a+b>15 || r<5) continue;
				int side=a>b ? (x>0 ? 3 : 1) : (z>0 ? 0 : 2);
				int u=a>b ? z : x;
				if (r==9 || a+b==15 || r==5) {
					for (int y=1;y<160;y++) {
						boolean rib=r==5 && (Math.abs(u)==3 || y==24 || y==63 || y==119 || y>=155);
						c.put(x,y,z,rib ? DEEPSLATE_TILES : r==5 && y>16 ? TUFF_BRICKS : ashlar(u,y,side));
					}
				} else c.box(x,1,z,x,159,z,TUFF);
			}
		}
	}

	private static void mullions(KingdomLot p,int side) {
		for (int u : new int[]{-6,-3,3,6}) {
			p.box(u,1,9,u,7,9,POLISHED_TUFF);
			p.box(u,8,9,u,153,9,STONE_BRICKS);
			for (int y=10;y<153;y+=20) {
				p.box(u,y-2,9,u,y,9,MOSSY_COBBLESTONE);
				p.put(u,y+1,9,CHISELED_STONE_BRICKS);
				p.box(u,y+2,9,u,y+3,9,POLISHED_ANDESITE);
			}
		}
		for (int bay=0;bay<8;bay++) {
			int y=bay*20+6;
			boolean blind=bay==0 || bay==6 && side==2;
			int width=bay==2 || bay==5 || bay==7 ? 2 : 1;
			for (int u=-width;u<=width;u++) {
				int h=9-2*Math.abs(u);
				p.box(u,y-1,9,u,y+h,9,AIR);
				p.stair(u,y-1,9,STONE_BRICK_STAIRS,Direction.NORTH);
				p.corbel(u,y+h,9,MOSSY_STONE_BRICK_STAIRS,Direction.NORTH);
				p.box(u,y,8,u,y+h-1,8,blind ? MOSSY_STONE_BRICKS : DEEPSLATE_TILES);
				if (!blind && (u&1)==0) {
					p.box(u,y+1,5,u,y+h-2,8,AIR);
					if (bay>3) p.box(u,y+1,6,u,y+h-2,6,TINTED_GLASS);
					for (int t=y+1;t<=y+h-2;t++) p.across(u,t,7,IRON_BARS);
				}
			}
			for (int u : new int[]{-5,4}) {
				int length=3+(hash(u+side*13,y)&7);
				p.box(u,y+1,9,u+1,y+length,9,MOSSY_COBBLESTONE);
				for (int k=0;k<length;k++) p.vine(u,y+length-k,10);
			}
		}
	}

	// Each flight is hung from its upper landing. Flat doglegs allow a second climber to pass.
	private static void flight(KingdomLot p,int start) {
		for (int i=0;i<10;i++) {
			int u=i-5,y=start+i+1;
			p.box(u,y,10,u,y+3,10,AIR);
			p.stair(u,y,10,SPRUCE_STAIRS,Direction.EAST);
			if (i==3 || i==8) p.corbel(u,y-1,10,DARK_OAK_STAIRS,Direction.NORTH);
		}
		int y=start+10;
		for (int u=5;u<=10;u++) for (int v=6;v<=10;v++) {
			if (u+v<16 || u+v>18) continue;
			p.box(u,y+1,v,u,y+3,v,AIR);
			p.put(u,y,v,SPRUCE_PLANKS);
			if (u+v==16) p.put(u,y-1,v,STRIPPED_DARK_OAK_WOOD);
		}
		p.put(5,y,10,SPRUCE_PLANKS);
		p.box(5,y+1,10,5,y+3,10,AIR);
		p.box(5,y+1,9,5,y+3,9,AIR);
		p.put(5,y,9,SPRUCE_PLANKS);
		p.corbel(7,y-1,10,DARK_OAK_STAIRS,Direction.NORTH);
		p.corbel(10,y-1,7,DARK_OAK_STAIRS,Direction.WEST);
		p.hanging(8,y-2,8);
	}

	private static void basin(KingdomCanvas c) {
		c.box(-4,0,-4,4,0,4,PRISMARINE_BRICKS);
		c.put(0,0,0,LODESTONE);
		c.box(-4,1,-4,4,1,4,WATER);
		c.box(-1,1,5,1,1,10,POLISHED_ANDESITE);
		c.box(-1,2,5,1,4,10,AIR);
		for (int s:new int[]{-1,1}) {
			c.put(4*s,0,4,SEA_LANTERN);
			c.put(4*s,0,-4,SEA_LANTERN);
			c.box(2*s,1,9,2*s,4,9,TUFF_BRICKS);
			c.stair(2*s,4,10,TUFF_BRICK_STAIRS,Direction.NORTH);
			c.stair(s,1,11,STONE_BRICK_STAIRS,Direction.NORTH);
		}
		new KingdomLot(c,0,0,0).hanging(0,4,8);
	}

	private static void glade(KingdomCanvas c) {
		for (int x=10;x<=17;x++) for (int z=-1;z<=8;z++) {
			int bend=Math.abs(x-11)+Math.abs(z-4);
			if (z>1 && bend>5) continue;
			int chip=hash(x,z)%11;
			c.put(x,0,z,chip<3 ? GRAVEL : chip<6 ? COARSE_DIRT : ANDESITE);
		}
		c.box(14,0,-1,16,0,1,POLISHED_ANDESITE);
		c.put(15,0,0,LODESTONE);
		c.box(10,0,5,10,0,7,SPRUCE_PLANKS);
		for (int turn=0;turn<4;turn++) {
			var p=new KingdomLot(c,0,0,turn);
			for (int u=-16;u<=16;u++) {
				int v=12+(hash(u/4,turn)&3);
				if (Math.abs(u)<3 || turn==3 && u<0) continue;
				p.put(u,0,v,MOSS_BLOCK);
				if (hash(turn,u)%7==1) p.put(u,1,v,POPPY);
				else if (Math.abs(u)<10) p.put(u,1,v,FERN);
			}
			if (turn==3) continue;
			buttress(p,5,turn==1 ? 14 : 8);
			buttress(p,-5,turn==0 ? 10 : 6);
		}
	}

	private static void buttress(KingdomLot p,int u,int height) {
		p.box(u-1,1,10,u+1,2,11,POLISHED_TUFF);
		p.box(u,1,12,u,2,12,MOSSY_COBBLESTONE);
		p.stair(u,3,12,MOSSY_COBBLESTONE_STAIRS,Direction.NORTH);
		p.box(u,3,11,u,4,11,MOSSY_STONE_BRICKS);
		p.stair(u,5,11,STONE_BRICK_STAIRS,Direction.NORTH);
		p.box(u,3,10,u,height,10,STONE_BRICKS);
		p.put(u,5,10,CHISELED_TUFF);
		p.stair(u,height+1,10,MOSSY_STONE_BRICK_STAIRS,Direction.NORTH);
		p.put(u+1,3,11,OAK_LEAVES);
		p.put(u+1,3,10,AZALEA_LEAVES);
		p.put(u+1,2,12,OAK_LEAVES);
		p.put(u+1,1,12,OAK_LEAVES);
		p.put(u+2,1,12,FLOWERING_AZALEA);
	}
}
