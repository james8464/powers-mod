package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.hash;

/** A telegraph exchange. The paired switchboards feed a suspended coil under the aerial. */
final class ScarletExchange {
	private static final Block RED=Blocks.BRICKS, DARK=Blocks.RED_NETHER_BRICKS, PALE=Blocks.SMOOTH_SANDSTONE;
	private static final Block FOOT=Blocks.TUFF_BRICKS, RAIL=Blocks.POLISHED_DEEPSLATE, WOOD=Blocks.DARK_OAK_WOOD;
	private static final Block RIVET=Blocks.CHISELED_COPPER.waxed().exposed(), SHEET=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block LOUVRE=Blocks.COPPER_GRATE.waxed().exposed(), GREEN=Blocks.CUT_COPPER.waxed().weathered();
	private static final Block GLOW=Blocks.OCHRE_FROGLIGHT, RUBY=Blocks.STAINED_GLASS.red(), IRON=Blocks.IRON_CHAIN;
	private static final int[] SIDES={-1,1};
	private static final int[] SLOPE={123,122,120,118,116,115,114,113,112,111,111,110};

	private ScarletExchange() {}

	static void paint(KingdomLot p) {
		p.box(-23,94,-27,23,94,1,Blocks.AIR);
		p.box(-9,93,-25,9,93,1,FOOT);
		p.box(-8,93,-24,8,93,-1,Blocks.SPRUCE_PLANKS);
		for(int x=-3;x<=3;x++) for(int z=-24;z<=1;z++) {
			int k=Math.abs(x);
			p.put(x,93,z,k==3?(z%4==0?RIVET:RAIL):k==2?PALE:(z+x)%6==0?DARK:Blocks.MANGROVE_PLANKS);
		}
		for(int s:SIDES) {
			wing(p,s);
			p.box(9*s,94,-25,9*s,110,-1,RED);
			for(int z:new int[]{-19,-13,-7}) {
				p.box(9*s,94,z-2,9*s,101,z+2,Blocks.AIR);
				p.box(9*s,102,z-1,9*s,102,z+1,Blocks.AIR);
				p.box(9*s,103,z-2,9*s,103,z+2,PALE);
				window(p.at(9*s,z,s>0?3:1),105,4);
			}
			for(int z:new int[]{-23,-16,-10,-3}) truss(p,s,z);
			for(int z:new int[]{-20,-6}) {
				p.box(0,107,z,0,121,z,IRON);
				p.box(-2,106,z,2,106,z,WOOD);
				for(int x=-2;x<=2;x+=2) p.hanging(x,105,z);
			}
		}
		gable(p.at(0,-1,0),true);
		gable(p.at(0,-25,2),false);
		roof(p);
		receiver(p.at(0,-13,0));
		aerial(p.at(0,-13,0));
	}

	// The high windows continue round both returns of the lower train sheds.
	private static void wing(KingdomLot p,int s) {
		p.box(10*s,93,-22,22*s,93,-4,FOOT);
		p.box(10*s,93,-21,21*s,93,-5,Blocks.OAK_PLANKS);
		for(int z:new int[]{-22,-4}) {
			var face=p.at(16*s,z,z==-4?0:2);
			for(int u:new int[]{-3,3}) bay(face.at(u,0,0));
		}
		for(int z:new int[]{-19,-13,-7}) bay(p.at(22*s,z,s>0?3:1));
		for(int i=0;i<=13;i++) {
			int x=(10+i)*s,y=107-i/3;
			p.box(x,y,-23,x,y,-3,i%3==2?GREEN:Blocks.DARK_PRISMARINE);
			if(i%3==2) for(int z=-23;z<=-3;z++)
				p.stair(x,y+1,z,Blocks.DARK_PRISMARINE_STAIRS,s>0?Direction.WEST:Direction.EAST);
			for(int z:new int[]{-22,-4}) if(y>104) p.box(x,104,z,x,y-1,z,RED);
			for(int z:new int[]{-23,-16,-10,-3}) {
				p.put(x,y-1,z,WOOD);
				p.put(x,y,z,RAIL);
			}
		}
		for(int z:new int[]{-16,-10}) {
			p.box(16*s,94,z,16*s,104,z,Blocks.DARK_OAK_LOG);
			p.box(16*s,94,z,16*s,95,z,FOOT);
			p.put(16*s,96,z,RIVET);
			p.box(16*s,102,z-1,16*s,102,z+1,WOOD);
			p.hanging(16*s,101,z+1);
		}
		if(s<0) {
			for(int x:new int[]{-19,-13}) for(int z:new int[]{-19,-13,-7}) {
				p.box(x-1,94,z-1,x+1,94,z,Blocks.SPRUCE_PLANKS);
				p.workstation(x,95,z,Blocks.LECTERN);
				p.stair(x,94,z+1,Blocks.DARK_OAK_STAIRS,Direction.SOUTH);
				p.put(x-1,95,z,Blocks.LANTERN);
				p.box(x+1,95,z-1,x+1,96,z-1,Blocks.BOOKSHELF);
			}
		} else {
			for(int z:new int[]{-19,-13,-7}) {
				p.box(18,94,z-1,20,95,z+1,RAIL);
				for(int i=0;i<4;i++) {
					int y=96+i;
					p.box(18,y,z,20,y,z,i%2==0?SHEET:LOUVRE);
					p.box(19,y,z-1,19,y,z+1,i%2==0?SHEET:LOUVRE);
				}
				p.put(19,100,z,GLOW);
				p.box(19,101,z,19,103,z,IRON);
				p.box(12,94,z-1,13,94,z+1,WOOD);
				p.put(12,95,z,Blocks.STONECUTTER);
				p.workstation(12,95,z+1,Blocks.GRINDSTONE);
				p.put(13,95,z-1,Blocks.LANTERN);
			}
		}
	}

	private static void bay(KingdomLot p) {
		p.box(-3,94,0,3,103,0,RED);
		p.box(-3,94,0,3,95,0,FOOT);
		for(int s:SIDES) {
			p.box(3*s,94,1,3*s,96,1,FOOT);
			p.box(3*s,97,1,3*s,101,1,DARK);
			p.put(3*s,102,1,RIVET);
			p.corbel(3*s,103,1,Blocks.STONE_BRICK_STAIRS,Direction.NORTH);
		}
		p.box(-2,96,1,2,96,1,Blocks.SANDSTONE_SLAB);
		window(p,96,6);
		p.box(-2,102,1,2,102,1,PALE);
		p.put(0,102,1,RIVET);
	}

	private static void window(KingdomLot p,int y,int height) {
		for(int x=-1;x<=1;x++) {
			int top=y+height-1-Math.abs(x);
			for(int j=y;j<=top;j++) p.across(x,j,0,j==top || j==y?Blocks.STAINED_GLASS_PANE.red():Blocks.GLASS_PANE);
			p.put(x,top+1,0,PALE);
		}
	}

	private static void truss(KingdomLot p,int s,int z) {
		p.box(7*s,94,z,8*s,96,z,FOOT);
		p.box(7*s,97,z,7*s,112,z,Blocks.DARK_OAK_LOG);
		p.put(7*s,97,z,RIVET);
		p.box(7*s,103,z,9*s,103,z,WOOD);
		p.box(7*s,108,z,0,108,z,WOOD);
		for(int i=0;i<=7;i++) {
			int x=i*s;
			p.box(x,119-i,z,x,120-i,z,WOOD);
			if(i<=5) p.put(x,108+i,z,RAIL);
			if(i>=4) p.put(x,111-i,z,WOOD);
		}
		p.box(0,108,z,0,122,z,WOOD);
		p.put(7*s,101,z+1,Blocks.LANTERN);
		p.put(7*s,100,z+1,Blocks.CHISELED_STONE_BRICKS);
	}

	private static void gable(KingdomLot p,boolean entry) {
		for(int x=-9;x<=9;x++) {
			int d=Math.abs(x);
			for(int y=94;y<SLOPE[d];y++) {
				if(entry && d<=3 && y<=102-Math.max(0,d-1)) continue;
				int n=hash(x,y);
				p.put(x,y,0,y<=95?FOOT:y==104 || y==105?PALE:y>115 && n%3!=0?Blocks.MANGROVE_PLANKS:
						y<=99 && n%5==0 || y>115?DARK:RED);
			}
			if(entry && d<=4) {
				int h=103-Math.max(0,d-1);
				p.box(x,h,1,x,h+1,1,d==0?RIVET:PALE);
				if(d==4) p.box(x,94,1,x,h-1,1,FOOT);
			}
		}
		if(!entry) {
			window(p,96,6);
			for(int x=-4;x<=4;x++) {
				p.box(x,94,1,x,96,1,Blocks.BOOKSHELF);
				p.put(x,97,1,Blocks.DARK_OAK_SLAB);
			}
		}
		for(int s:SIDES) {
			window(p.at(7*s,0,0),96,7);
			for(int u:new int[]{5,9}) {
				int x=u*s,h=u==9?111:113;
				p.box(x,94,2,x,97,2,FOOT);
				p.box(x,94,1,x,h,1,DARK);
				p.box(x,98,2,x,h-2,2,RED);
				for(int j:new int[]{97,104,h-1}) p.box(x,j,1,x,j,2,j==104?RIVET:PALE);
				p.put(x,h,2,RAIL);
				if(u==9) {
					p.box(x,h+1,2,x,h+3,2,Blocks.DEEPSLATE_BRICK_WALL);
					p.put(x,h+4,2,Blocks.LANTERN);
				}
			}
			p.box(6*s,95,1,8*s,95,1,PALE);
			p.box(6*s,104,1,8*s,104,1,PALE);
			p.box(6*s,106,1,8*s,106,1,WOOD);
			p.box(7*s,107,1,7*s,110,1,WOOD);
			p.box(5*s,103,2,3*s,103,2,WOOD);
			p.hanging(3*s,102,2);
		}
		// Brass bezel with a rose-glass dial. A black minute hand stops on the fourth watch.
		for(int x=-5;x<=5;x++) for(int v=-5;v<=5;v++) {
			int q=x*x+v*v,y=110+v;
			if(q>28) continue;
			if(q>=20) {
				p.put(x,y,1,RAIL);
				p.put(x,y,2,q%5==0?RIVET:SHEET);
			} else {
				p.put(x,y,0,q==16 || q==18?GLOW:q>13?RUBY:Blocks.STAINED_GLASS.yellow());
				if(x==0 && v>=0 || x==-v && x>0) p.put(x,y,1,RAIL);
			}
		}
		p.put(0,110,2,RIVET);
		p.box(0,116,1,0,122,1,WOOD);
		for(int s:SIDES) for(int i=1;i<=4;i++) p.put(s*i,121-i,1,WOOD);
	}

	private static void roof(KingdomLot p) {
		for(int x=-11;x<=11;x++) {
			int i=Math.abs(x),y=SLOPE[i];
			for(int z=-27;z<=1;z++) {
				boolean frame=z==-27 || z==1 || z==-23 || z==-3 || z==-16 || z==-10;
				boolean skylight=i>=3 && i<=6 && (z>=-21 && z<=-18 || z>=-8 && z<=-5);
				p.box(x,y-1,z,x,y,z,frame?RAIL:skylight?Blocks.GLASS:Blocks.DEEPSLATE_TILES);
				if(i==0) p.put(x,y+1,z,frame?RIVET:GREEN);
				else if(frame) p.put(x,y+1,z,i==10?RIVET:Blocks.DEEPSLATE_TILE_SLAB);
				else if(!skylight && i<10) p.stair(x,y+1,z,Blocks.DEEPSLATE_TILE_STAIRS,x>0?Direction.WEST:Direction.EAST);
			}
		}
	}

	private static void receiver(KingdomLot p) {
		// The central aerial terminates in a glass cylinder. No redstone updates or ticking entities.
		for(int y=94;y<=106;y++) {
			int radius=y<=95 || y>=105?4:3;
			for(int x=-radius;x<=radius;x++) for(int z=-radius;z<=radius;z++) {
				int q=x*x+z*z;
				if(q>radius*radius+1) continue;
				if(y<=95 || y>=105) p.put(x,y,z,q<8?SHEET:RAIL);
				else if(q<=1) p.put(x,y,z,y%3==0?GLOW:RUBY);
				else if(q>=7) p.put(x,y,z,y%3==0?SHEET:Math.abs(x)==2 && Math.abs(z)==2?RIVET:Blocks.GLASS);
			}
		}
		p.box(-1,107,-1,1,123,1,LOUVRE);
		for(int s:SIDES) {
			p.box(2*s,107,0,2*s,118,0,IRON);
			p.box(0,107,2*s,0,119,2*s,IRON);
			for(int z:new int[]{-6,6}) {
				p.box(4*s,94,z-1,5*s,94,z+1,WOOD);
				p.workstation(4*s,95,z,Blocks.LECTERN);
				p.put(5*s,95,z+1,Blocks.LANTERN);
				p.workstation(5*s,95,z-1,Blocks.GRINDSTONE);
			}
		}
	}

	// Four tapering lattice legs meet a ribbed parabolic reflector. A suspended ring marks the focus.
	private static void aerial(KingdomLot p) {
		p.box(-2,123,-2,2,125,2,SHEET);
		p.box(-1,126,-1,1,143,1,DARK);
		for(int y=127;y<143;y+=3) {
			p.box(-1,y,-1,1,y,1,RIVET);
			p.box(-1,y,0,1,y,0,GLOW);
			p.box(0,y,-1,0,y,1,GLOW);
		}
		for(int s:SIDES) for(int t:SIDES) {
			for(int y=114;y<=143;y++) {
				int w=7-(y-114)/5;
				int i=(y-114)%5;
				p.box(s*w,y,t*w,s*(w-1),y,t*(w-1),i==0?RIVET:RAIL);
				if(i==0 && y>=124) {
					p.box(-w,y,t*w,w,y,t*w,SHEET);
					p.box(s*w,y,-w,s*w,y,w,SHEET);
				}
			}
			p.box(s*6,113,t*7,s*7,116,t*6,RAIL);
		}
		for(int i=0;i<4;i++) {
			var face=p.at(0,0,i);
			for(int base=124;base<=139;base+=5) {
				int width=7-(base-114)/5;
				for(int s:SIDES) for(int j=0;j<5;j++) {
					int start=s*(width-(2*width-1)*j/5);
					int end=s*(width-(2*width-1)*(j+1)/5);
					face.box(start,base+j,width,end,base+j,width,LOUVRE);
				}
			}
		}
		for(int x=-12;x<=12;x++) for(int z=-12;z<=12;z++) {
			int q=x*x+z*z;
			if(q>151) continue;
			int y=143+q/21;
			boolean rib=x==0 || z==0 || Math.abs(x)==Math.abs(z);
			p.box(x,y-1,z,x,y,z,rib?RAIL:q>=127?DARK:q<20?RIVET:q>=78?GREEN:SHEET);
			if(rib) p.put(x,y+1,z,q>=127?GLOW:RIVET);
			if(q>=127 && !rib) p.put(x,y+1,z,LOUVRE);
			if(q>=9 && q<=20) p.put(x,157,z,rib?GLOW:SHEET);
		}
		for(int s:SIDES) {
			p.line(11*s,149,0,s,157,0,RAIL);
			p.line(0,149,11*s,0,157,s,RAIL);
		}
		p.box(0,144,0,0,165,0,RAIL);
		for(int y:new int[]{153,157,161}) {
			p.box(-1,y,0,1,y,0,SHEET);
			p.box(0,y,-1,0,y,1,SHEET);
			p.put(0,y+1,0,GLOW);
		}
		p.put(0,166,0,Blocks.LIGHTNING_ROD.waxed().unaffected());
	}
}
