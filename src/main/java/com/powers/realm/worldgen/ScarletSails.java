package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.AlpineMill.BEAM;
import static com.powers.realm.worldgen.AlpineMill.BLOOM;
import static com.powers.realm.worldgen.AlpineMill.BOARD;
import static com.powers.realm.worldgen.AlpineMill.BRACE;
import static com.powers.realm.worldgen.AlpineMill.COPPER;
import static com.powers.realm.worldgen.AlpineMill.CORAL;
import static com.powers.realm.worldgen.AlpineMill.CREAM;
import static com.powers.realm.worldgen.AlpineMill.DARK;
import static com.powers.realm.worldgen.AlpineMill.OAK;
import static com.powers.realm.worldgen.AlpineMill.PINK;
import static com.powers.realm.worldgen.AlpineMill.SIGNS;
import static com.powers.realm.worldgen.AlpineMill.STONE;
import static com.powers.realm.worldgen.AlpineMill.TRIM;
import static com.powers.realm.worldgen.AlpineMill.WHITE;
import static com.powers.realm.worldgen.AlpineMill.course;

/** Mill local zero is the centre of the bake room. The sails turn towards the wheat. */
final class ScarletSails {
	private ScarletSails() {}

	static void paint(KingdomCanvas c) {
		var p=new KingdomLot(c,0,0,0);
		course(c,10,0,0,BOARD,true);
		for (int n=0;n<4;n++) {
			int r=10-n,y=8*n;
			course(c,r,y+1,y+7,n==0?CREAM:n==3?BOARD:WHITE,false);
			course(c,r,y+1,y+1,n==0?STONE:DARK,false);
			course(c,r,y+7,y+7,BEAM,false);
			course(c,n==1?11:r,y+8,y+8,BOARD,true);
			for (int i=0;i<4;i++) facade(p.at(0,0,i),r,y,i);
		}
		AlpineMill.bonnet(c,33,9);
		for (int n=0;n<3;n++) stairs(c,p,n*8);
		kitchen(c,p);
		grind(c,p);
		drive(c);
	}

	private static void facade(KingdomLot p,int r,int y,int side) {
		int w=(r+1)/2;
		boolean door=y==0 && side==3 || y==16 && (side==1 || side==2);
		for (int sign:SIGNS) {
			int edge=sign*w;
			p.box(edge,y+1,r,edge,y+8,r,DARK);
			p.box(edge,y+1,r+1,edge,y+2,r+1,y==0?TRIM:BEAM);
			p.put(edge,y+6,r+1,COPPER);
			p.corbel(edge,y+7,r+1,BRACE,Direction.NORTH);
			p.box(3*sign,y+1,r,3*sign,y+6,r,OAK);
			for (int j=2;j<=5;j++) p.shutter(3*sign,y+j,r+1,Blocks.SPRUCE_TRAPDOOR);
			if (y==8) {
				p.put(edge,y+5,r+1,DARK);
				p.put(edge,y+6,r+2,DARK);
				p.put(edge,y+7,r+2,BEAM);
			}
		}
		p.box(-3,y+6,r+1,3,y+6,r+1,DARK);
		p.box(-2,y+2,r,2,y+5,r,PINK);
		p.box(-2,y+5,r,2,y+5,r,CORAL);
		p.box(-2,y+1,r+1,2,y+1,r+1,OAK);
		for (int u:SIGNS) p.box(u,y+2,r,u,y+5,r,OAK);
		if (door) {
			p.box(-2,y+1,r,2,y+5,r+1,Blocks.AIR);
			for (int s:SIGNS) p.corbel(s*2,y+5,r,BRACE,s<0?Direction.WEST:Direction.EAST);
			p.put(0,y+6,r+1,BLOOM);
		}
		if (y==16) {
			// The miller can get to the outside of the wheelhouse on two sides.
			for (int u=-5;u<=5;u++) p.across(u,y+1,11,Blocks.DARK_OAK_FENCE);
			p.box(5,y+1,11,5,y+2,11,DARK);
			p.put(5,y+3,11,Blocks.LANTERN);
			for (int i=1;i<=5;i++) p.put(5+i,y+1,11-i,BEAM);
			p.box(5,y+1,-11,5,y+2,-11,DARK);
			p.put(5,y+3,-11,Blocks.LANTERN);
		}
	}

	private static void stairs(KingdomCanvas c,KingdomLot p,int y) {
		c.box(-4,y+8,-4,3,y+8,-3,Blocks.AIR);
		for (int i=0;i<8;i++) {
			for (int z=-4;z<=-3;z++) {
				c.put(3-i,y+i,z,DARK);
				c.stair(3-i,y+1+i,z,Blocks.SPRUCE_STAIRS,Direction.WEST);
			}
			p.across(3-i,y+9,-2,Blocks.DARK_OAK_FENCE);
			p.across(3-i,y+9,-5,Blocks.DARK_OAK_FENCE);
		}
		if (y==16) c.box(4,y+9,-4,4,y+9,-3,DARK);
		c.put(-4,y+9,-2,BEAM);
		c.put(-4,y+10,-2,Blocks.LANTERN);
	}

	private static void kitchen(KingdomCanvas c,KingdomLot p) {
		// Follow the light through the cooling loaves to the red panes.
		c.box(-4,1,8,4,1,8,BOARD);
		c.box(-4,2,8,-4,2,8,Blocks.SPRUCE_SLAB);
		c.put(-3,2,8,Blocks.LANTERN);
		c.put(4,2,8,Blocks.POTTED_POPPY);
		c.put(2,2,8,Blocks.CAKE);
		p.at(0,8,2).workstation(0,1,0,Blocks.LECTERN);
		p.stair(-1,1,6,BRACE,Direction.NORTH);
		for (int s:SIGNS) {
			c.box(5*s,1,7,5*s,3,8,BEAM);
			c.box(5*s,4,7,5*s,4,8,Blocks.SPRUCE_SLAB);
			c.box(s*3,7,6,s*3,7,10,DARK);
			p.hanging(s*3,6,7);
		}
		c.box(-5,1,-9,5,1,-9,WHITE);
		c.box(-4,2,-10,4,5,-10,Blocks.POLISHED_ANDESITE);
		c.box(-4,6,-9,4,6,-9,BEAM);
		p.workstation(-1,1,-9,Blocks.FURNACE);
		p.workstation(0,1,-9,Blocks.SMOKER);
		c.put(3,1,-9,Blocks.WATER_CAULDRON);
		c.put(-3,2,-9,Blocks.FLOWER_POT);
		for (int i=-2;i<=2;i+=2) {
			p.workstation(i,4,-9,Blocks.BARREL);
			p.corbel(i,3,-9,Blocks.SPRUCE_STAIRS,Direction.NORTH);
		}
		c.box(-8,1,0,-8,1,4,BOARD);
		c.put(-8,2,3,Blocks.LANTERN);
		c.put(-8,1,0,Blocks.CRAFTING_TABLE);
		c.put(-8,1,-1,Blocks.CHEST);
		c.put(-8,1,-3,Blocks.COMPOSTER);
		c.box(-1,7,0,1,7,0,BEAM);
		p.hanging(0,6,0);
	}

	private static void grind(KingdomCanvas c,KingdomLot p) {
		for (int y:new int[]{8,16}) {
			c.box(-5,y+7,2,5,y+7,2,BEAM);
			for (int s:SIGNS) {
				p.hanging(4*s,y+6,2);
				c.box(s*5,y+1,3,s*5,y+7,3,BEAM);
			}
		}
		c.box(-6,9,2,-3,10,5,Blocks.HAY_BLOCK);
		c.box(-5,11,4,-4,11,5,Blocks.HAY_BLOCK);
		c.box(3,9,4,5,9,5,Blocks.BARREL);
		c.put(6,9,1,Blocks.CHEST);
		c.put(6,9,2,Blocks.CRAFTING_TABLE);
		c.box(-2,9,2,2,9,4,BOARD);
		c.put(0,10,2,Blocks.CAULDRON);
		c.box(0,11,2,0,14,2,Blocks.POLISHED_BASALT);
		c.put(0,15,2,Blocks.HOPPER);
		c.box(-2,17,1,2,17,3,TRIM);
		c.box(-1,17,0,1,17,4,TRIM);
		c.box(-1,18,1,1,18,3,Blocks.POLISHED_ANDESITE);
		c.box(0,19,2,0,30,2,OAK);
		for (int s:SIGNS) {
			c.put(s,19,2,Blocks.GRINDSTONE);
			c.put(5*s,17,2,Blocks.BARREL);
			c.put(4*s,17,4,Blocks.HAY_BLOCK);
		}
	}

	private static void drive(KingdomCanvas c) {
		// Interlocking wooden cogs and a brass axle sit above the upper landing.
		for (int i=-3;i<=3;i++) for (int j=-3;j<=3;j++) {
			int d=i*i+j*j;
			if (d<=10 && (i==0 || j==0 || d>=5)) {
				c.put(i,25,2+j,d==10?COPPER:BEAM);
				c.put(i,28+j,4,d==10?COPPER:DARK);
			}
		}
		c.box(0,28,2,0,28,13,DARK);
		for (int arm=0;arm<4;arm++) {
			int dx=arm==0?1:arm==2?-1:0,dy=arm==1?1:arm==3?-1:0;
			for (int i=1;i<=13;i++) {
				int lean=i/3;
				int x=i*dx-lean*dy,h=28+i*dy+lean*dx;
				c.box(x,h,12,x,h,14,DARK);
				if (i%3==0) c.box(x+dy,h-dx,12,x+dy,h-dx,14,DARK);
				if (i==4 || i==9 || i==13) c.put(x,h,14,COPPER);
				if (i<4) continue;
				// Reefed canvas catches the wind ahead of the spar and rolls
				// back under the trailing batten. Leave the leading edge exposed.
				for (int v=1;v<=5;v++) {
					int u=x+v*dy,y=h-v*dx;
					var cloth=i==5 && v<5?Blocks.WOOL.white():i==13 || v==5?Blocks.DYED_TERRACOTTA.red():Blocks.WOOL.red();
					c.put(u,y,13,cloth);
					if (i>=6 && i<=11 && v==2) c.put(u,y,14,cloth);
					if (i==4 || i==8 || i==13 || v==5) c.put(u,y,12,BEAM);
					if ((i==4 || i==13) && v<5) c.put(u,y,14,BEAM);
				}
			}
		}
		c.box(-1,27,13,1,29,14,COPPER);
		c.put(0,28,15,Blocks.CHISELED_COPPER.waxed().unaffected());
	}
}
