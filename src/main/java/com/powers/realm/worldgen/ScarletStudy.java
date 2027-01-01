package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;
import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** The beech broke the southern aisle. The upper catalogue still runs around the north and west walls. */
public final class ScarletStudy {
	public static final BlockPos RECORD=ScarletWood.CENTRE.offset(-100,11,54);
	public static final BlockPos BENCH=ScarletWood.CENTRE.offset(-68,11,62);
	private static final Block RED=Blocks.STAINED_GLASS.red(), RUBY=Blocks.STAINED_GLASS.orange();
	private static final Block LIME=Blocks.CALCITE, BRICK=Blocks.STONE_BRICKS, CHIPPED=Blocks.CRACKED_STONE_BRICKS;
	private static final Block MOSS=Blocks.MOSSY_STONE_BRICKS, TOE=Blocks.TUFF_BRICKS, CUT=Blocks.POLISHED_TUFF;
	private static final Block LIP=Blocks.STONE_BRICK_SLAB, KNEE=Blocks.STONE_BRICK_STAIRS, SEAL=Blocks.CHISELED_STONE_BRICKS;
	private static final Block POST=Blocks.DARK_OAK_LOG, TRUSS=Blocks.DARK_OAK_WOOD, DECK=Blocks.SPRUCE_PLANKS;
	private static final Block RAIL=Blocks.DARK_OAK_FENCE, OAK=Blocks.OAK_PLANKS, DESK=Blocks.DARK_OAK_SLAB;
	private static final Block CHAIR=Blocks.SPRUCE_STAIRS, CAP=Blocks.DARK_OAK_STAIRS, SHELF=Blocks.BOOKSHELF;
	private static final Block COPPER=Blocks.CUT_COPPER.waxed().weathered(), NAIL=Blocks.CHISELED_COPPER.waxed().exposed();
	private static final Block LAMP=Blocks.OCHRE_FROGLIGHT, LEAF=Blocks.AZALEA_LEAVES, BARK=Blocks.OAK_WOOD;
	private static final int[] SIDES={-1,1};
	private static final int[] SILLS={106,106,105,104,102,99,95,94,95,98,96,94,93,93,94,96,97,94,93,94,96,98,101,104,105,104,105};

	private ScarletStudy() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-119,25,-58,82)) return;
		// Local south is the lakeside. The record stands four blocks behind the crossing.
		var p=new KingdomLot(c,-96,54,3);
		if (p.near(-25,12,19,38)) court(p);
		if (p.near(-24,-20,17,16)) {
			hall(p);
			if (p.near(-16,9,16,16)) gate(p.at(0,11,0));
			if (p.near(-16,-19,16,-13)) window(p.at(0,-15,2));
			if (p.near(-13,-14,12,10)) stacks(p);
			if (p.near(-23,-17,-1,11)) breach(p);
		}
	}

	private static Block ashlar(int x,int y,int z) {
		double wash=noise(x+y*2,z-y,7)+noise(z+y,x,3)*.23;
		if (wash>.6 || y<97 && wash>0) return y>97?MOSS:Blocks.MOSSY_COBBLESTONE;
		if (y<=95) return TOE;
		if (wash<-.63) return Blocks.COBBLESTONE;
		return hash(x-y,z+y)%8==0?CHIPPED:BRICK;
	}

	private static void hall(KingdomLot p) {
		for (int x=-13;x<=13;x++) {
			if (!p.near(x,-15,x,11)) continue;
			for (int z=-15;z<=11;z++) {
				double gap=noise(x,z,5)+noise(z+6,x,2)*.46;
				int n=hash(x,z);
				boolean scar=x< -4 && gap>-.55+(x+11)*.18 || x>3 && gap>.72;
				p.put(x,93,z,scar ? n%4==0?Blocks.MOSS_BLOCK:Blocks.GRASS_BLOCK
						:Math.abs(x)==3 || z%7==0?DECK:n%17==0?Blocks.STRIPPED_OAK_WOOD:OAK);
				if (scar && n%3==0) p.put(x,94,z,n%8==0?Blocks.POPPY:Blocks.SHORT_GRASS);
				if (Math.abs(x)!=13 && z!=11 && z!=-15) continue;
				int top=x==-13?SILLS[z+15]:x==13?109:z==11?
						(x< -7?111+x+7:117-Math.abs(x)):121-Math.abs(x);
				for (int y=94;y<=top;y++) p.put(x,y,z,ashlar(x,y,z));
				if (top>=94) p.put(x,top+1,z,top<104?Blocks.MOSS_BLOCK:LIP);
			}
		}
		for (int z:new int[]{-15,-8,-1,6,11}) {
			p.box(13,94,z,14,109,z,BRICK);
			p.box(14,94,z,15,97,z,TOE);
			p.stair(15,98,z,KNEE,WEST);
			for (int h:new int[]{100,107}) p.put(14,h,z,SEAL);
			p.stair(14,110,z,KNEE,WEST);
		}
		for (int z:new int[]{-12,-5,2,8}) {
			for (int u=-1;u<=1;u++) {
				p.box(13,103,z+u,13,u==0?107:106,z+u,u==0?RED:Blocks.STAINED_GLASS.yellow());
				p.put(14,102,z+u,LIP);
			}
			p.put(13,102,z,LAMP);
		}
		// The roof still bears on three northern king posts. Ragged ends point down into the breach.
		for (int z=-16;z<=12;z++) {
			int edge=2+(int)Math.round(3*noise(z,6,5));
			if (z<-10 || z>8) edge= -4;
			for (int x=edge;x<=14;x++) {
				int h=123-Math.abs(x);
				if (x!=0) p.stair(x,h,z,z==-16 || z==12?CAP:CHAIR,x<0?EAST:WEST);
				else p.put(x,h,z,COPPER);
				p.put(x,h-1,z,TRUSS);
			}
		}
		for (int z:new int[]{-12,-5,2,9}) {
			int end=z==-12?-12:z==-5?-2:z==2?4:-5;
			p.box(end,108,z,13,108,z,TRUSS);
			p.box(7,109,z,7,115,z,POST);
			p.line(8,109,z,12,113,z,TRUSS);
			p.line(6,109,z,2,113,z,TRUSS);
			p.line(13,109,z,0,122,z,TRUSS);
			if (end<0) p.box(0,109,z,0,122,z,POST);
			if (z==-12) p.line(-12,110,z,0,122,z,TRUSS);
			p.box(end,106,z,end,107,z,Blocks.IRON_CHAIN);
			p.hanging(end,105,z);
		}
	}

	private static void gate(KingdomLot p) {
		int[] rise={11,10,10,9,7};
		for (int x=-4;x<=4;x++) {
			int y=93+rise[Math.abs(x)];
			p.box(x,94,0,x,y,0,Blocks.AIR);
			p.put(x,y+1,0,LIME);
			p.put(x,y+1,1,Math.abs(x)==4?SEAL:LIME);
			p.put(x,y+2,1,BRICK);
			p.put(x,y+2,2,x==0?NAIL:LIP);
			if (x!=0) p.corbel(x,y,1,KNEE,x<0?WEST:EAST);
		}
		for (int s:SIDES) {
			for (int a:new int[]{5,7,12}) {
				int h=a==12?(s<0?104:109):a==5?108:112;
				p.box(s*a,94,1,s*a,h,1,BRICK);
				p.box(s*a,94,2,s*a,97,2,TOE);
				p.stair(s*a,98,2,KNEE,NORTH);
				p.put(s*a,96,2,SEAL);
				p.put(s*a,h,1,NAIL);
				p.put(s*a,h+1,1,LIP);
				p.put(s*a,99,1,MOSS);
			}
			p.box(s*6,95,0,s*6,102,0,RED);
			p.put(s*6,96,1,LAMP);
			p.shutter(s*6,96,2,Blocks.OAK_TRAPDOOR);
			for (int y=104;y<=110;y++) p.vine(7*s,y,2);
			if (s>0) {
				p.box(9,98,0,10,105,0,Blocks.STAINED_GLASS.orange());
				p.box(8,97,1,11,97,1,CUT);
				p.box(8,106,1,11,106,1,BRICK);
				for (int u=8;u<=11;u++) p.put(u,107,1,LIP);
			} else {
				p.box(-11,97,0,-9,100,0,Blocks.AIR);
				p.box(-10,101,0,-10,103,0,Blocks.AIR);
				p.box(-11,96,1,-9,96,1,LEAF);
			}
		}
		for (int x=-4;x<=4;x++) for (int y=-4;y<=4;y++) {
			int q=x*x+y*y;
			if (q>18) continue;
			int h=111+y;
			p.put(x,h,0,q>=12?SEAL:q<=2?LAMP:Math.abs(x)==Math.abs(y)?RUBY:RED);
			if (q>=12) p.put(x,h,1,BRICK);
		}
		for (int x=-6;x<=6;x++) {
			int y=118-Math.abs(x);
			p.put(x,y,1,TRUSS);
			if (x==0) p.put(x,y+1,1,COPPER);
			else p.stair(x,y+1,1,CAP,x<0?EAST:WEST);
		}
	}

	private static void window(KingdomLot p) {
		for (int i=-2;i<=2;i++) {
			int u=i*4, top=114-2*Math.abs(i);
			for (int b=-1;b<=1;b++) {
				int h=top-Math.abs(b);
				for (int y=103;y<=h;y++)
					p.put(u+b,y,0,y==h || y==104?RUBY:b==0?RED:Blocks.STAINED_GLASS.white());
				p.put(u+b,h+1,1,LIME);
				p.put(u+b,102,1,LIP);
			}
			p.box(u,101,0,u,102,0,NAIL);
			p.put(u,103,0,LAMP);
			p.put(u,103,1,RED);
		}
		for (int u=-10;u<=10;u+=4) {
			p.box(u,94,1,u,108,1,BRICK);
			p.box(u,94,2,u,99,2,TOE);
			p.stair(u,100,2,KNEE,NORTH);
			p.put(u,109,1,SEAL);
		}
	}

	private static void stacks(KingdomLot p) {
		// A continuous mezzanine turns the corner beneath the five lancets.
		p.box(-12,101,-14,12,101,-9,DECK);
		p.box(8,101,-9,12,101,0,DECK);
		for (int x=-12;x<=8;x++) {
			p.put(x,100,-9,TRUSS);
			p.across(x,102,-9,RAIL);
		}
		var edge=p.at(8,0,1);
		for (int z=-8;z<=0;z++) {
			edge.across(z,102,0,RAIL);
			p.put(8,100,z,TRUSS);
		}
		for (int x:new int[]{-12,-7,-2,3,8}) {
			p.box(x,94,-9,x,101,-9,POST);
			p.put(x,102,-9,TRUSS);
			p.put(x,103,-9,Blocks.LANTERN);
			for (int side:SIDES) p.corbel(x+side,99,-9,CAP,side<0?EAST:WEST);
		}
		for (int i=0;i<8;i++) {
			for (int x=9;x<=10;x++) {
				if (i>0) p.box(x,94,8-i,x,93+i,8-i,i<4?DECK:SHELF);
				p.stair(x,94+i,8-i,CHAIR,NORTH);
			}
			p.box(8,94,8-i,8,94+i,8-i,i%3==0?POST:DECK);
			p.put(8,95+i,8-i,RAIL);
		}
		for (int x=-12;x<=12;x++) {
			boolean frame=(x+12)%4==0;
			p.box(x,94,-14,x,99,-14,frame?POST:SHELF);
			p.put(x,100,-14,TRUSS);
			if (frame) p.put(x,97,-13,Blocks.LANTERN);
			else p.put(x,97,-13,DESK);
			if (frame) p.put(x,96,-13,TRUSS);
		}
		for (int z=-13;z<=9;z++) {
			boolean frame=(z+13)%5==0;
			p.box(12,94,z,12,99,z,frame?POST:SHELF);
			p.put(12,100,z,TRUSS);
			if (z>=-9 && z<0) {
				int h=z==-8 || z==-2?104:102;
				p.box(12,102,z,12,h,z,SHELF);
				p.put(12,h+1,z,DESK);
			}
		}
		int[] broken={6,6,5,5,3,2,1,0,0,1,0,2};
		for (int i=0;i<broken.length;i++) {
			int h=broken[i];
			if (h==0) continue;
			p.box(-11,94,i-8,-11,93+h,i-8,h==6 && i==0?POST:SHELF);
			p.put(-11,94+h,i-8,i==4?Blocks.LANTERN:DESK);
		}
		for (int x:new int[]{-6,5}) {
			p.box(x,94,-7,x,96,-3,SHELF);
			p.box(x,97,-7,x,97,-3,DESK);
			p.box(x,94,-2,x,95,-2,SHELF);
			p.put(x,96,-2,DESK);
		}
		for (int s:SIDES) {
			p.box(s,94,-4,s*2,94,-4,TRUSS);
			p.put(s*2,95,-4,s<0?Blocks.LANTERN:Blocks.POTTED_FERN);
			p.stair(s*2,94,-6,CHAIR,NORTH);
		}
		p.workstation(0,94,-4,Blocks.LECTERN);
		p.box(-4,102,-13,0,102,-13,OAK);
		p.put(-4,103,-13,Blocks.LANTERN);
		p.put(-1,103,-13,Blocks.POTTED_POPPY);
		p.stair(-2,102,-11,CHAIR,SOUTH);
	}

	private static void breach(KingdomLot p) {
		for (int z=-13;z<=8;z++) {
			int n=hash(z,32);
			int top=93+Math.max(0,(Math.abs(z+2)-5)/2)+n%3;
			for (int y=94;y<=top;y++) p.put(-21,y,z,ashlar(-21,y,z));
			if (n%4==0) p.put(-21,top+1,z,Blocks.MOSS_BLOCK);
		}
		p.box(-21,94,-13,-14,96,-13,MOSS);
		p.box(-21,97,-13,-19,98,-13,CHIPPED);
		p.box(-17,94,-12,-17,94,-7,TRUSS);
		p.box(-18,94,-8,-18,94,-6,LEAF);
		p.box(-16,94,6,-13,94,6,Blocks.COBBLESTONE);
		p.stair(-15,95,6,KNEE,EAST);
		p.box(-10,94,2,-9,100,3,BARK);
		p.box(-11,100,3,-10,107,4,BARK);
		p.box(-10,107,4,-9,113,4,BARK);
		p.box(-10,113,4,-7,113,4,BARK);
		p.box(-7,114,4,-7,118,4,BARK);
		p.box(-17,104,3,-11,104,3,BARK);
		p.box(-17,105,3,-17,108,3,BARK);
		p.box(-10,109,-1,-10,109,3,BARK);
		p.box(-10,110,-1,-10,112,-1,BARK);
		p.box(-14,94,3,-10,95,3,BARK);
		p.box(-9,94,3,-6,94,3,BARK);
		p.box(-10,94,4,-10,94,7,BARK);
		crown(p,-17,110,3,6);
		crown(p,-10,114,-1,5);
		crown(p,-7,119,4,6);
		crown(p,-13,116,5,4);
		for (int x:new int[]{-11,-9,-6,-3}) {
			for (int y=108;y>=102+hash(x,9)%5;y--) p.vine(x,y,-11);
		}
		for (int x:new int[]{-5,-3,-2,1}) {
			for (int y=108;y>=104+hash(x,13)%4;y--) p.vine(x,y,10);
		}
	}

	private static void crown(KingdomLot p,int x,int y,int z,int r) {
		if (!p.near(x-r,z-r,x+r,z+r)) return;
		for (int a=-r;a<=r;a++) for (int b=-r;b<=r;b++) {
			double q=r*r-a*a-b*b+noise(x+a,z+b,3)*7;
			if (q<1) continue;
			int h=(int)(Math.sqrt(q)*.54);
			for (int dy=-h;dy<=h;dy++) {
				if (a==0 && b==0 && dy<0) continue;
				p.put(x+a,y+dy,z+b,hash(a+dy,b-y)%19==0?Blocks.FLOWERING_AZALEA_LEAVES:LEAF);
			}
		}
	}

	private static void court(KingdomLot p) {
		for (int z=12;z<=38;z++) {
			int width=(z<21?5:3)+(int)Math.round(noise(13,z,4));
			for (int x=-width;x<=width;x++) {
				int n=hash(x,z);
				p.put(x,93,z,Math.abs(x)==width?Blocks.COARSE_DIRT:z<19?
						n%3==0?CHIPPED:BRICK:n%4==0?Blocks.GRAVEL:Blocks.DIRT_PATH);
			}
		}
		for (int x=-10;x<0;x++) {
			for (int z=30;z<=32;z++) p.put(x,93,z,hash(x,z)%3==0?Blocks.COARSE_DIRT:Blocks.DIRT_PATH);
		}
		for (int x=-11;x<=-5;x++) {
			p.box(x,93,27,x,93,29,CUT);
			if (x==-11 || x==-5) {
				p.put(x,94,28,POST);
				p.put(x,95,28,x==-11?Blocks.LANTERN:DESK);
			} else p.stair(x,94,28,Blocks.OAK_STAIRS,NORTH);
		}
		for (int s:SIDES) {
			int x=s*7;
			p.box(x,94,19,x,95,19,TOE);
			p.box(x,96,19,x,97,19,POST);
			p.put(x,98,19,SEAL);
			p.put(x,99,19,LAMP);
			p.put(x,100,19,LIP);
			for (int t=0;t<4;t++) p.at(x,19,t).shutter(0,99,1,Blocks.OAK_TRAPDOOR);
			for (int a=8;a<=16;a++) {
				int h=a<12?95:94;
				p.box(s*a,94,19,s*a,h,19,a%3==0?Blocks.MOSSY_COBBLESTONE:MOSS);
				p.put(s*a,h+1,19,a<13?LIP:LEAF);
				if (a%3==0) rose(p,s*a,20);
			}
		}
		for (int x=-15;x<=-6;x++) {
			p.put(x,94,26,LEAF);
			if (x< -11) p.put(x,95,26,LEAF);
		}
		rose(p,-13,27);
		rose(p,-12,28);
		rose(p,-15,25);
		rose(p,-5,27);
		rose(p,9,14);
		rose(p,8,15);
	}

	private static void rose(KingdomLot p,int x,int z) {
		p.put(x,93,z,Blocks.GRASS_BLOCK);
		p.state(x,94,z,Blocks.ROSE_BUSH.defaultBlockState().setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.LOWER));
		p.state(x,95,z,Blocks.ROSE_BUSH.defaultBlockState().setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.UPPER));
	}
}
