package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Merchant hall west of the exchange. A dogleg stair links both upper walks. */
final class ScarletMarket {
	private static final Block RED=Blocks.BRICKS, PALE=Blocks.SMOOTH_SANDSTONE, RUBY=Blocks.STAINED_GLASS.red();
	private static final Block POST=Blocks.DARK_OAK_WOOD, WOOD=Blocks.SPRUCE_PLANKS, DARK=Blocks.POLISHED_DEEPSLATE;
	private static final Block TILE=Blocks.DYED_TERRACOTTA.red(), BRASS=Blocks.CHISELED_COPPER.waxed().exposed();
	private static final Block GLOW=Blocks.OCHRE_FROGLIGHT, CLOTH=Blocks.WOOL.red();
	private static final int[] SIDES={-1,1};
	private static final int[] VAULT={121,120,119,117,116,114,113,112,112};

	private ScarletMarket() {}

	static void paint(KingdomLot p) {
		if(!p.near(-24,-22,24,22)) return;
		p.box(-24,94,-22,24,94,22,Blocks.AIR);
		p.box(-24,93,-22,24,93,22,Blocks.TUFF_BRICKS);
		p.box(-21,93,-18,21,93,18,WOOD);
		for(int z=-6;z<=6;z++) {
			int a=Math.abs(z);
			p.box(-21,93,z,24,93,z,a==5?DARK:a==3?RED:PALE);
			for(int x=-20;x<=24;x+=4) {
				p.put(x,93,z,a==3?BRASS:a==5?GLOW:Blocks.CUT_SANDSTONE);
			}
		}
		for(int s:SIDES) {
			aisle(p.at(0,-16*s,s==1?0:2),s);
			front(p.at(20*s,0,s==1?3:1),s==1);
		}
		vault(p);
		stair(p);
		balance(p);
	}

	// One loggia faces the other. Each side has a book end and four bays of its own.
	private static void aisle(KingdomLot p,int side) {
		if(!p.near(-22,-6,22,11)) return;
		p.box(-20,94,0,20,106,0,TILE);
		p.box(-20,101,0,20,101,8,WOOD);
		for(int z=-2;z<=8;z++) {
			int h=105+(z+2)/2;
			p.box(-21,h,z,21,h,z,z==-2?PALE:TILE);
			if(z%2==0) p.box(-21,h+1,z,21,h+1,z,Blocks.BRICK_SLAB);
			for(int s:SIDES) p.box(20*s,94,z,20*s,h,z,RED);
		}
		p.box(-19,102,8,19,102,8,Blocks.DARK_OAK_SLAB);
		for(int x=-20;x<=20;x+=8) {
			p.box(x,94,-1,x,106,0,POST);
			p.box(x,94,8,x,111,8,POST);
			p.box(x,94,7,x,94,9,DARK);
			p.put(x,95,8,BRASS);
			p.box(x,100,0,x,100,9,POST);
			p.put(x,102,8,BRASS);
			p.put(x,103,9,BRASS);
			p.hanging(x,102,9);
			for(int z=0;z<=8;z++) {
				int y=105+(z+2)/2;
				p.box(x,105,z,x,y,z,POST);
				p.put(x,y,z,DARK);
			}
			for(int s:SIDES) {
				if(Math.abs(x+s)>20) continue;
				p.box(x+s,99,8,x+2*s,100,8,PALE);
				p.put(x+s,98,8,PALE);
			}
		}
		for(int i=0;i<5;i++) {
			int x=i*8-16;
			var bay=p.at(x,0,0);
			if(!bay.near(-3,-6,3,10)) continue;
			bay.box(-2,96,0,2,99,0,Blocks.GLASS);
			bay.box(-2,103,0,2,104,0,RUBY);
			for(int s:SIDES) for(int y=96;y<=99;y++)
				bay.shutter(s*3,y,1,Blocks.DARK_OAK_TRAPDOOR);
			bay.box(0,96,0,0,99,0,PALE);
			bay.box(-3,95,-1,3,95,-1,PALE);
			bay.box(-2,94,-2,2,94,-2,Blocks.AZALEA_LEAVES);
			bay.put(0,95,-2,Blocks.POTTED_POPPY);
			bay.box(-2,100,8,2,100,8,PALE);
			bay.put(0,100,8,BRASS);
			bay.hanging(0,99,8);
			bay.box(-2,102,1,2,102,1,Blocks.BOOKSHELF);
			bay.workstation(0,103,1,Blocks.LECTERN);
			bay.stair(-2,102,5,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
			bay.put(-1,102,5,Blocks.DARK_OAK_SLAB);
			shop(bay,side==1?i:9-i);
		}
	}

	private static void shop(KingdomLot p,int trade) {
		// Each concession has a two-block entry beside the counter.
		Block cloth=switch(trade) {
			case 0,6 -> Blocks.WOOL.orange();
			case 1,8 -> Blocks.WOOL.cyan();
			case 3,5 -> Blocks.WOOL.brown();
			default -> CLOTH;
		};
		for(int x=-3;x<=3;x++) {
			Block stripe=x%2==0?cloth:Blocks.WOOL.white();
			p.box(x,98,5,x,98,6,stripe);
			p.box(x,97,7,x,97,8,stripe);
			p.put(x,97,9,x%2==0?Blocks.WOOL_SLAB.red():Blocks.WOOL_SLAB.white());
		}
		p.box(-3,94,7,1,94,7,Blocks.OAK_PLANKS);
		p.box(-3,94,1,-3,96,5,POST);
		p.box(-2,94,1,2,94,1,WOOD);
		p.put(-2,95,7,Blocks.LANTERN);
		Block tool=switch(trade) {
			case 0 -> Blocks.SMOKER;
			case 1 -> Blocks.LOOM;
			case 2 -> Blocks.CARTOGRAPHY_TABLE;
			case 3 -> Blocks.GRINDSTONE;
			case 4 -> Blocks.LECTERN;
			case 5 -> Blocks.FLETCHING_TABLE;
			case 6 -> Blocks.MELON;
			case 7 -> Blocks.STONECUTTER;
			case 8 -> Blocks.CRAFTING_TABLE;
			default -> Blocks.COMPOSTER;
		};
		p.workstation(1,94,5,tool);
		Block wares=switch(trade) {
			case 0 -> Blocks.HAY_BLOCK;
			case 1 -> cloth;
			case 2,4 -> Blocks.BOOKSHELF;
			case 3 -> Blocks.IRON_BLOCK;
			case 5 -> Blocks.TARGET;
			case 6 -> Blocks.PUMPKIN;
			case 7 -> Blocks.CHISELED_STONE_BRICKS;
			case 8 -> Blocks.NOTE_BLOCK;
			default -> Blocks.FLOWERING_AZALEA_LEAVES;
		};
		p.box(-2,95,1,-1,96,1,wares);
		p.put(-2,94,4,wares);
		p.put(0,95,7,trade==9?Blocks.POTTED_POPPY:wares);
		p.put(2,95,1,Blocks.LANTERN);
	}

	private static void front(KingdomLot p,boolean entry) {
		if(!p.near(-18,-1,18,4)) return;
		for(int x=-8;x<=8;x++) {
			int a=Math.abs(x), y=VAULT[a];
			p.box(x,94,0,x,y,0,RED);
			if(a<=5) {
				p.box(x,94,0,x,104-Math.max(0,a-2),0,entry?Blocks.AIR:RUBY);
				p.box(x,105-Math.max(0,a-2),1,x,106-Math.max(0,a-2),1,PALE);
			}
			for(int h=-5;h<=5;h++) {
				int r=x*x+h*h;
				if(r>27) continue;
				boolean spoke=x==0 || h==0 || a==Math.abs(h);
				p.put(x,112+h,0,r>20?PALE:r<=1?GLOW:spoke?BRASS:RUBY);
				if(r>20) p.put(x,112+h,1,BRASS);
			}
			p.put(x,y-1,2,PALE);
		}
		for(int s:SIDES) {
			p.box(6*s,94,1,8*s,112,1,PALE);
			p.box(6*s,94,2,8*s,95,3,DARK);
			p.box(7*s,96,2,7*s,110,2,POST);
			p.box(6*s,108,3,8*s,108,3,BRASS);
			p.box(6*s,99,3,8*s,107,3,CLOTH);
			p.put(7*s,98,3,CLOTH);
			p.put(7*s,103,3,Blocks.WOOL.yellow());
			p.put(7*s,96,3,Blocks.LANTERN);
			p.box(10*s,94,2,14*s,94,3,Blocks.TUFF_BRICKS);
			p.box(11*s,95,2,13*s,95,2,Blocks.FLOWERING_AZALEA_LEAVES);
			p.put(14*s,95,3,Blocks.LANTERN);
			p.box(16*s,94,1,16*s,105,1,PALE);
			p.box(16*s,94,2,16*s,98,2,DARK);
			p.put(16*s,99,2,BRASS);
			for(int v=0;v<=3;v++) {
				p.put(9*s,102,v,POST);
				p.put(15*s,102,v,POST);
				p.box(9*s,103,v,15*s,103,v,v==3?PALE:RED);
			}
			p.hanging(9*s,101,3);
			p.hanging(15*s,101,3);
			for(int a=10;a<=14;a++) {
				p.box(a*s,96,0,a*s,99,0,a==12?PALE:RUBY);
				p.put(a*s,95,1,PALE);
				p.put(a*s,100,1,POST);
			}
		}
	}

	private static void vault(KingdomLot p) {
		for(int z=-8;z<=8;z++) {
			int a=Math.abs(z),y=VAULT[a];
			p.box(-22,y-1,z,22,y,z,a==8?PALE:TILE);
			if(a>=2 && a<=5) for(int x=-16;x<=16;x+=8)
				p.box(x-2,y-1,z,x+2,y,z,Blocks.GLASS);
			for(int x=-20;x<=20;x+=8) {
				p.put(x,y+1,z,DARK);
				p.put(x,y-2,z,POST);
			}
			for(int s:SIDES) p.put(s*22,y,z,PALE);
			if(a==8) p.box(-20,111,z,20,111,z,RUBY);
		}
		p.box(-22,122,0,22,122,0,BRASS);
		for(int x=-12;x<=12;x+=8) {
			p.box(x,109,0,x,119,0,Blocks.IRON_CHAIN);
			p.box(x,108,-3,x,108,3,BRASS);
			for(int z=-3;z<=3;z+=3) p.hanging(x,107,z);
		}
	}

	// A trader on the upper walk can see both pans. The heavy pan hangs
	// one link lower, right over the north mark in the floor.
	private static void balance(KingdomLot p) {
		if(!p.near(-6,-7,6,7)) return;
		for(int x=-5;x<=5;x++) for(int z=-5;z<=5;z++) {
			int r=Math.abs(x)+Math.abs(z);
			if(r==5) p.put(x,93,z,x==0 || z==0?GLOW:DARK);
			if(r==4) p.put(x,93,z,BRASS);
			if(r<=3) p.put(x,93,z,x==0 || z==0?Blocks.CHISELED_SANDSTONE:TILE);
			if(r==1) p.put(x,93,z,Blocks.GOLD_BLOCK);
		}
		p.box(0,109,0,0,119,0,Blocks.IRON_CHAIN);
		p.box(0,104,0,0,108,0,BRASS);
		p.put(0,103,0,GLOW);
		p.state(0,102,0,Blocks.LIGHTNING_ROD.waxed().unaffected().defaultBlockState()
				.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING,Direction.DOWN));
		for(int s:SIDES) {
			int h=s<0?98:99;
			p.box(0,105,s,0,105,s*5,POST);
			p.put(0,105,s*5,BRASS);
			p.box(0,h+4,s*5,0,104,s*5,Blocks.IRON_CHAIN);
			p.box(-1,h+3,s*5,1,h+3,s*5,BRASS);
			for(int i:SIDES) {
				p.box(i,h+1,s*5,i,h+2,s*5,Blocks.IRON_CHAIN);
				p.put(i,h,s*5,BRASS);
				p.put(0,h,s*5+i,BRASS);
			}
			p.put(0,h,s*5,GLOW);
			p.put(0,h+1,s*5,s<0?Blocks.GOLD_BLOCK:Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE);
		}
	}

	private static void stair(KingdomLot p) {
		if(!p.near(-19,-8,-8,8)) return;
		p.box(-19,101,-8,-17,101,8,WOOD);
		p.box(-16,101,-8,-14,101,-4,WOOD);
		p.box(-16,98,0,-13,98,2,WOOD);
		for(int x=-12;x<=-8;x++) {
			int y=86-x;
			if(y>94) p.box(x,94,0,x,y-1,2,POST);
			for(int z=0;z<=2;z++) p.stair(x,y,z,Blocks.SPRUCE_STAIRS,Direction.WEST);
		}
		for(int z=-1;z>=-3;z--) {
			int y=98-z;
			p.box(-16,94,z,-14,y-1,z,POST);
			for(int x=-16;x<=-14;x++) p.stair(x,y,z,Blocks.SPRUCE_STAIRS,Direction.NORTH);
		}
		for(int z=-6;z<=6;z+=6) p.box(-18,94,z,-18,100,z,POST);
	}
}
