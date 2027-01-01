package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.powers.realm.worldgen.RealmLandscape.hash;

/** Twin instruments on the rampart. The western bell counts the hours, the east lens measures the sky. */
final class LensWings {
	private static final Block STONE=Blocks.STONE_BRICKS, SHADE=Blocks.TUFF_BRICKS, DARK=Blocks.DEEPSLATE_TILES;
	private static final Block PALE=Blocks.SMOOTH_QUARTZ, FLUTE=Blocks.QUARTZ_PILLAR, SILVER=Blocks.POLISHED_DIORITE;
	private static final Block RUST=Blocks.CUT_COPPER.waxed().exposed(), BRASS=Blocks.GOLD_BLOCK;
	private static final Block GLASS=Blocks.STAINED_GLASS.red(), RED=Blocks.RED_NETHER_BRICKS, GLOW=Blocks.OCHRE_FROGLIGHT;
	private static final Block OAK=Blocks.DARK_OAK_WOOD, PIN=Blocks.CHISELED_STONE_BRICKS;
	private static final int[] SIGNS={-1,1};
	private LensWings() {}

	static void paint(KingdomLot p) {
		for(int s:SIGNS) {
			boolean bell=s<0;
			var wing=p.at(37*s,0,0);
			if (!wing.near(-13,-28,13,25)) continue;
			wing.box(-13,133,-28,13,133,25,Blocks.AIR);
			close(wing,s);
			int offset=bell?8:4, deck=bell?186:168;
			var shaft=wing.at(0,offset,0);
			shell(shaft,deck);
			for(int i=0;i<4;i++) {
				var bay=shaft.at(0,0,i);
				face(bay,deck,i%2==0);
				spur(bay,deck);
			}
			for(int y=132;y<deck;y+=18) room(shaft,y,bell);
			if(bell) belfry(shaft);
			else armillary(shaft);
			// A continuous maintenance spine behind the east jamb.
			shaft.box(8,133,2,8,deck+1,2,STONE);
			var ladder=Blocks.LADDER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.WEST);
			for(int y=133;y<=deck+1;y++) shaft.state(7,y,2,ladder);
			wing.box(-2,133,-14,2,138,25,Blocks.AIR);
			for(int x=-2;x<=2;x++) for(int z=-14;z<=25;z++)
				wing.put(x,132,z,Math.abs(x)==2?SILVER:x==0 && z%5==0?RUST:RED);
			wing.box(-13*s,132,-14,0,132,-10,SILVER);
			wing.box(-13*s,133,-14,0,138,-10,Blocks.AIR);
		}
	}

	// The rear cloister doubles as an open-air court of instruments.
	private static void close(KingdomLot p,int s) {
		p.box(-13,132,-28,13,132,-7,STONE);
		p.box(-13,133,-28,13,134,-28,SHADE);
		p.box(12*s,133,-28,12*s,134,-9,SHADE);
		for(int i=-12;i<=12;i+=6) {
			p.box(i,133,-27,i,144,-27,FLUTE);
			p.box(i,133,-27,i,135,-27,STONE);
			p.put(i,136,-27,PIN);
			p.put(i,143,-27,BRASS);
			p.box(i,144,-27,i,144,-24,OAK);
			p.hanging(i,143,-24);
			if(i<12) {
				for(int j=1;j<6;j++) {
					int y=145-Math.abs(j-3);
					p.box(i+j,y,-27,i+j,146,-27,STONE);
					p.put(i+j,y-1,-27,RUST);
				}
			}
			if(Math.abs(i)==12) continue;
			p.box(i-1,133,-24,i+1,133,-22,DARK);
			p.box(i,134,-23,i,135,-23,RUST);
			p.put(i,136,-23,PIN);
			p.put(i,137,-23,Blocks.LANTERN);
			p.box(i-2,133,-26,i+2,133,-25,Blocks.AZALEA_LEAVES);
			p.put(i+1,134,-26,Blocks.FLOWERING_AZALEA_LEAVES);
		}
		p.box(-13,146,-28,13,146,-23,DARK);
		p.box(-13,145,-27,13,145,-27,STONE);
		for(int z=-18;z<=-6;z+=12) {
			p.box(-13,141,z,13,141,z,STONE);
			for(int x=-12;x<=12;x+=6) {
				p.box(x,133,z,x,140,z,FLUTE);
				p.box(x,133,z,x,134,z,PIN);
				p.box(x-1,140,z,x+1,140,z,SILVER);
				p.put(x,142,z,PIN);
				p.put(x,143,z,Blocks.LANTERN);
			}
		}
		for(int x=-13;x<=13;x++) {
			p.box(x,142,-17,x,142,-7,x%6==0?OAK:Blocks.STONE_BRICK_SLAB);
			if(x%3==0) p.put(x,143,-17,SILVER);
		}
	}

	private static boolean oct(int x,int z,int r) {
		return Math.max(Math.abs(x),Math.abs(z))<=r && Math.abs(x)+Math.abs(z)<=r+r/2;
	}

	private static void shell(KingdomLot p,int deck) {
		for(int x=-12;x<=12;x++) for(int z=-12;z<=12;z++) {
			if(!p.near(x,z,x,z) || !oct(x,z,12)) continue;
			int n=hash(x,z);
			if(oct(x,z,10) && !oct(x,z,8)) {
				p.box(x,133,z,x,141+n%5,z,n%4==0?Blocks.POLISHED_TUFF:SHADE);
				p.box(x,142+n%5,z,x,deck-6,z,n%8==1?Blocks.ANDESITE:STONE);
				p.box(x,deck-5,z,x,deck,z,n%5==0?Blocks.CALCITE:SILVER);
			}
			if(oct(x,z,11) && !oct(x,z,8)) p.box(x,133,z,x,135,z,DARK);
			for(int y=132;y<=deck;y+=18) {
				if(oct(x,z,8)) {
					int d=x*x+z*z;
					p.put(x,y,z,d>=43?OAK:d==25?RUST:y==deck || y==132?SILVER:Blocks.SPRUCE_PLANKS);
				} else if(oct(x,z,11)) {
					p.put(x,y,z,PIN);
					p.put(x,y+1,z,y==deck?SILVER:SHADE);
					if(y>132) p.put(x,y-1,z,DARK);
				}
			}
			if(!oct(x,z,10)) {
				p.put(x,deck-1,z,SHADE);
				p.put(x,deck,z,PALE);
				if((Math.abs(x)+Math.abs(z))%3==0) {
					p.put(x,deck+1,z,STONE);
					p.put(x,deck+2,z,Blocks.STONE_BRICK_SLAB);
				}
			}
		}
	}

	private static void face(KingdomLot p,int deck,boolean aisle) {
		for(int s:SIGNS) {
			p.box(5*s,134,10,5*s,deck,11,SILVER);
			p.box(5*s,134,12,5*s,deck-5,12,FLUTE);
			p.box(4*s,135,11,4*s,deck-3,11,RUST);
			p.box(4*s,137,12,4*s,deck-6,12,BRASS);
			for(int y=132;y<deck;y+=18) {
				p.box(4*s,y+2,11,6*s,y+3,12,STONE);
				p.put(5*s,y+4,12,PIN);
				p.put(4*s,y+4,12,GLOW);
				p.box(5*s,y+16,11,6*s,y+17,12,SHADE);
			}
		}
		for(int y=132;y<deck;y+=18) {
			boolean door=aisle && y==132;
			for(int x=-3;x<=3;x++) {
				int k=Math.abs(x), apex=y+16-k-(k>1?1:0);
				int sill=y+(door?8:4);
				p.box(x,sill-1,8,x,sill-1,11,PALE);
				p.box(x,sill,9,x,apex,9,GLASS);
				p.box(x,sill,10,x,apex,10,Blocks.AIR);
				p.put(x,apex+1,10,PALE);
				p.put(x,apex+2,10,STONE);
				p.put(x,apex+1,11,k==0?BRASS:SILVER);
				if(k==3 || k==0 && !door) {
					p.box(x,sill,10,x,apex,10,FLUTE);
					p.put(x,sill,11,BRASS);
					p.put(x,sill+1,11,Blocks.LANTERN);
				}
				if(k<3) {
					p.put(x,sill,8,GLOW);
					p.put(x,apex,8,GLOW);
					p.put(x,apex,10,RUST);
				}
			}
			if (door) for(int s:SIGNS) {
				p.box(3*s,133,10,3*s,138,12,STONE);
				p.box(3*s,139,11,3*s,139,13,OAK);
				p.hanging(3*s,138,13);
				p.corbel(2*s,139,11,Blocks.QUARTZ_STAIRS,s>0?Direction.EAST:Direction.WEST);
			}
		}
	}

	private static void spur(KingdomLot p,int deck) {
		p.box(7,133,7,9,deck+2,9,STONE);
		p.box(8,133,8,9,deck,9,FLUTE);
		p.box(7,133,9,8,deck-7,10,SHADE);
		p.box(9,133,7,10,deck-7,8,SHADE);
		p.box(9,136,9,9,deck-3,9,RUST);
		for(int y=135;y<deck-3;y+=9) {
			p.box(7,y,7,10,y,10,SILVER);
			p.put(10,y+1,10,BRASS);
			p.put(10,y+2,10,Blocks.LANTERN);
			p.put(9,y+1,9,GLOW);
		}
		p.box(6,deck+1,6,10,deck+2,10,SHADE);
		p.box(7,deck+3,7,9,deck+6,9,PALE);
		p.box(8,deck+4,9,8,deck+5,9,RED);
		p.box(9,deck+4,8,9,deck+5,8,RED);
		p.box(7,deck+7,7,9,deck+7,9,DARK);
		p.box(8,deck+8,8,8,deck+10,8,Blocks.POLISHED_BLACKSTONE_WALL);
		p.put(8,deck+11,8,BRASS);
	}

	private static void room(KingdomLot p,int y,boolean library) {
		for(int s:SIGNS) {
			for(int z:new int[]{-5,5}) {
				p.box(6*s,y+1,z,6*s,y+16,z,OAK);
				p.put(6*s,y+2,z,PIN);
				p.box(5*s,y+14,z,6*s,y+14,z,BRASS);
				p.box(3*s,y+15,z,6*s,y+16,z,OAK);
				p.hanging(3*s,y+14,z);
				p.box(4*s,y+1,z-1,4*s,y+1,z+1,Blocks.DARK_OAK_PLANKS);
				p.put(4*s,y+2,z+1,Blocks.LANTERN);
				p.workstation(4*s,y+2,z,library?Blocks.LECTERN:Blocks.LOOM);
				p.stair(4*s,y+1,z-2,Blocks.SPRUCE_STAIRS,Direction.NORTH);
				if(library) {
					p.box(5*s,y+1,z-1,5*s,y+4,z+1,Blocks.BOOKSHELF);
					p.box(5*s,y+5,z-1,5*s,y+5,z+1,Blocks.SPRUCE_SLAB);
				} else {
					p.box(5*s,y+1,z,5*s,y+3,z,Blocks.WOOL.red());
					p.box(5*s,y+1,z+1,5*s,y+2,z+1,Blocks.WOOL.yellow());
					p.box(5*s,y+1,z-1,5*s,y+1,z-1,Blocks.WOOL.white());
				}
			}
			p.box(-6,y+17,5*s,6,y+17,5*s,OAK);
			p.box(5*s,y+17,-6,5*s,y+17,6,OAK);
			if(y>132) {
				p.box(-3,y+1,7*s,3,y+1,7*s,Blocks.SPRUCE_PLANKS);
				p.box(-3,y+2,7*s,3,y+2,7*s,Blocks.BOOKSHELF);
				p.put(0,y+3,7*s,Blocks.LANTERN);
			}
		}
		p.box(0,y+11,0,0,y+17,0,Blocks.IRON_CHAIN);
		p.put(0,y+10,0,BRASS);
		for(int i=0;i<4;i++) {
			var q=p.at(0,0,i);
			q.box(0,y+10,1,0,y+10,2,RUST);
			q.hanging(0,y+9,2);
			q.put(0,y+11,2,Blocks.LANTERN);
			if(y>132) {
				q.box(-1,y+1,1,1,y+1,1,Blocks.MANGROVE_PLANKS);
				q.put(0,y+2,1,Blocks.CANDLE);
				q.stair(0,y+1,3,Blocks.DARK_OAK_STAIRS,Direction.SOUTH);
			}
		}
	}

	private static void belfry(KingdomLot p) {
		for(int i=0;i<4;i++) {
			var q=p.at(0,0,i);
			q.box(4,187,4,6,201,6,STONE);
			q.box(5,188,6,5,199,6,FLUTE);
			q.box(4,188,4,4,199,4,OAK);
			q.box(4,199,-4,4,200,4,OAK);
			q.box(3,197,4,4,198,6,SILVER);
			q.box(1,199,4,4,200,6,SILVER);
			q.box(-4,201,4,4,201,6,BRASS);
			q.put(0,201,5,GLOW);
			q.box(-4,200,5,4,200,5,SILVER);
		}
		p.box(-5,198,0,5,199,0,OAK);
		p.box(0,196,0,0,198,0,BRASS);
		p.box(-5,200,-5,5,201,5,OAK);
		for(int x=-4;x<=4;x++) for(int z=-4;z<=4;z++) {
			int d=x*x+z*z;
			if(d>14) continue;
			p.put(x,190,z,d<=5?SHADE:BRASS);
			if(d<=9) p.box(x,191,z,x,192,z,RUST);
			if(d<=5) {
				p.box(x,193,z,x,195,z,BRASS);
				p.put(x,196,z,RUST);
			}
		}
		p.box(0,188,0,0,189,0,DARK);
		int[] slope={8,8,7,6,6,5,5,4,4,4,3,3,3,2,2,2,2,1,1};
		for(int i=0;i<slope.length;i++) {
			int r=slope[i];
			for(int x=-r;x<=r;x++) for(int z=-r;z<=r;z++) {
				if(!oct(x,z,r)) continue;
				if(i>0 && r>1 && oct(x,z,r-2)) continue;
				p.put(x,202+i,z,i==0 || i==13?DARK:x==0 || z==0?RUST:RED);
			}
		}
		p.box(0,221,0,0,225,0,Blocks.IRON_CHAIN);
		p.put(0,223,0,BRASS);
		p.put(0,226,0,GLOW);
		p.box(1,223,0,4,225,0,Blocks.WOOL.red());
		p.box(5,222,0,7,224,0,Blocks.WOOL.red());
		p.put(6,223,0,Blocks.WOOL.yellow());
	}

	private static void armillary(KingdomLot p) {
		for(int s:SIGNS) {
			p.box(8*s,169,-1,10*s,180,1,SILVER);
			p.box(9*s,169,1,9*s,179,1,BRASS);
			p.box(8*s,177,-2,10*s,179,2,RUST);
			p.put(9*s,178,2,GLOW);
		}
		p.box(-9,178,0,9,178,0,BRASS);
		for(int x=-5;x<=5;x++) for(int z=-5;z<=5;z++) for(int h=-5;h<=5;h++) {
			int d=x*x+z*z+h*h;
			if(d<=26) p.put(x,178+h,z,d<=11?GLOW:d<=19?GLASS:Math.abs(h)==4?RUST:GLASS);
		}
		// Two nested meridians, one inclined into the plane of the ecliptic.
		for(int i=0;i<144;i++) {
			double a=i*Math.PI/72;
			int u=(int)Math.round(10*Math.cos(a)), v=(int)Math.round(10*Math.sin(a));
			p.box(u,178+v,-1,u,178+v,1,i%18==0?GLOW:BRASS);
			int x=(int)Math.round(7*Math.cos(a)),z=(int)Math.round(7*Math.sin(a));
			p.box(x,178-x/2,z,x,179-x/2,z,i%12==0?GLOW:RUST);
		}
		p.box(0,189,0,0,193,0,Blocks.IRON_CHAIN);
		p.put(0,190,0,GLOW);
		p.put(0,194,0,BRASS);
	}
}
