package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.AlpineMarket.BEAM;
import static com.powers.realm.worldgen.AlpineMarket.BRACE;
import static com.powers.realm.worldgen.AlpineMarket.CHALK;
import static com.powers.realm.worldgen.AlpineMarket.COIN;
import static com.powers.realm.worldgen.AlpineMarket.DARK;
import static com.powers.realm.worldgen.AlpineMarket.GREY;
import static com.powers.realm.worldgen.AlpineMarket.HEM;
import static com.powers.realm.worldgen.AlpineMarket.LIGHT;
import static com.powers.realm.worldgen.AlpineMarket.LINEN;
import static com.powers.realm.worldgen.AlpineMarket.OAK;
import static com.powers.realm.worldgen.AlpineMarket.RED;
import static com.powers.realm.worldgen.AlpineMarket.SIGNS;
import static com.powers.realm.worldgen.AlpineMarket.SILVER;
import static com.powers.realm.worldgen.AlpineMarket.TIMBER;
import static com.powers.realm.worldgen.AlpineMarket.WHITE;

/** Two apprenticeships. The ironmonger's forge is built through the back
 * wall. Across the square, bolt after bolt hangs out under the dye loft. */
final class AlpineGuilds {
	private AlpineGuilds() {}

	static void smith(KingdomLot p) {
		shell(p,12,-9);
		for (int x:new int[]{-10,10}) {
			p.box(x,1,6,x,5,6,Blocks.POLISHED_BASALT);
			p.box(x,6,6,x,6,8,DARK);
			p.box(x,4,8,x,5,8,Blocks.IRON_CHAIN);
			p.hanging(x,3,8);
		}
		p.box(5,1,-5,9,5,-4,Blocks.TUFF_BRICKS);
		p.box(6,1,-5,8,3,-5,LIGHT);
		p.box(6,2,-4,8,3,-4,Blocks.COPPER_GRATE.waxed().unaffected());
		for (int x=6;x<=8;x++) p.workstation(x,1,-4,Blocks.BLAST_FURNACE);
		p.box(6,5,-5,8,20,-4,Blocks.TUFF_BRICKS);
		p.box(6,16,-5,8,16,-4,GREY);
		p.box(6,19,-5,8,19,-4,Blocks.POLISHED_BLACKSTONE_BRICKS);
		p.box(7,21,-5,8,22,-5,Blocks.TUFF_BRICK_WALL);
		p.box(5,1,1,8,1,1,BEAM);
		p.put(7,1,1,Blocks.SMITHING_TABLE);
		p.put(6,2,1,Blocks.GRINDSTONE);
		p.put(4,1,-1,Blocks.ANVIL);
		p.put(10,1,-2,Blocks.WATER_CAULDRON);
		p.box(10,1,2,11,2,3,Blocks.COAL_BLOCK);
		p.put(-4,1,-4,Blocks.CHEST);
		p.box(-3,1,-4,0,1,-4,Blocks.BARREL);
		p.box(-5,8,3,-2,8,4,Blocks.BOOKSHELF);
		p.box(1,8,-2,6,8,-2,BEAM);
		p.put(1,9,-2,Blocks.LANTERN);
		p.put(3,8,-2,Blocks.CARTOGRAPHY_TABLE);
		p.stair(3,8,-1,BRACE,Direction.SOUTH);
		p.put(9,8,3,Blocks.CHEST);
		p.put(9,8,2,Blocks.BARREL);
		p.put(10,8,2,Blocks.CRAFTING_TABLE);
		p.put(5,1,8,Blocks.STONECUTTER);
		p.put(-4,1,8,Blocks.ANVIL);
	}

	static void dyer(KingdomLot p) {
		shell(p,8,-6);
		for (int x:new int[]{-6,-5,-4,4,5,6}) {
			var wool=Math.abs(x)==6 ? RED : Math.abs(x)==5?HEM:LINEN;
			p.box(x,9,7,x,12,7,wool);
			p.put(x,8,7,Math.abs(x)==5?RED:HEM);
			p.box(x,13,6,x,13,7,BEAM);
		}
		for (int x=2;x<=6;x++) {
			var wool=x<4?RED:x<6?Blocks.WOOL.orange():HEM;
			p.box(x,8,4,x,10+x%2,4,wool);
			p.put(x,1,-4,x%2==0?Blocks.WATER_CAULDRON:Blocks.BARREL);
		}
		p.box(3,1,1,6,1,1,BEAM);
		p.workstation(4,1,1,Blocks.LOOM);
		p.put(5,2,1,Blocks.CARPET.orange());
		p.put(6,2,1,Blocks.CARPET.red());
		p.box(-2,1,-4,0,3,-4,LINEN);
		p.put(7,1,3,Blocks.CHEST);
		p.box(-2,8,0,3,8,0,OAK);
		p.put(-2,9,0,Blocks.POTTED_BLUE_ORCHID);
		p.put(2,9,0,Blocks.LANTERN);
		p.workstation(1,8,0,Blocks.LOOM);
		p.stair(1,8,1,BRACE,Direction.SOUTH);
		p.box(5,8,-4,6,9,-4,Blocks.BARREL);
		p.put(6,8,-2,Blocks.CHEST);
		p.put(-3,8,-2,Blocks.CRAFTING_TABLE);
		for (int s:SIGNS) {
			p.box(s*4,1,6,s*6,1,7,Blocks.OAK_LEAVES);
			p.put(s*5,2,6,Blocks.FLOWERING_AZALEA_LEAVES);
		}
	}

	private static void shell(KingdomLot p,int w,int stair) {
		p.box(-w,0,-5,w,0,5,TIMBER);
		p.box(-w,7,-5,w,7,5,TIMBER);
		for (int s:SIGNS) {
			var side=p.at(0,0,s<0 ? 2:0);
			side.box(-w,1,5,w,6,5,CHALK);
			side.box(-w,1,5,w,1,5,GREY);
			side.box(-w,7,6,w,7,6,DARK);
			side.box(-w,8,6,w,13,6,WHITE);
			side.box(-w,14,6,w,14,6,BEAM);
			side.box(-w,6,5,w,6,5,BEAM);
			for (int x=-w;x<=w;x++) {
				if (x%4==0 && x!=0) {
					side.box(x,1,5,x,6,5,BEAM);
					side.box(x,8,6,x,13,6,OAK);
					side.corbel(x,6,6,BRACE,Direction.NORTH);
					side.put(x,7,6,COIN);
				}
				if (Math.abs(x)>3 && Math.floorMod(x,4)==2) {
					side.box(x-1,2,5,x+1,4,5,Blocks.STAINED_GLASS.yellow());
					side.box(x,2,5,x,4,5,OAK);
					side.box(x-1,8,6,x+1,11,6,Blocks.STAINED_GLASS.orange());
					side.box(x,8,6,x,11,6,BEAM);
					side.box(x-1,12,6,x+1,12,6,BEAM);
				}
			}
			side.box(-2,9,6,2,12,6,Blocks.STAINED_GLASS.yellow());
			side.box(0,9,6,0,12,6,OAK);
			side.box(-2,11,6,2,11,6,OAK);
			side.box(-2,8,7,2,8,7,BEAM);
			side.put(0,9,7,Blocks.POTTED_DANDELION);
			p.box(s*w,1,-5,s*w,6,5,CHALK);
			p.box(s*w,8,-6,s*w,14,6,WHITE);
			p.box(s*w,2,-2,s*w,4,2,Blocks.STAINED_GLASS.orange());
			p.box(s*w,9,-2,s*w,12,2,Blocks.STAINED_GLASS.yellow());
			p.box(s*w,1,0,s*w,14,0,BEAM);
			for (int i=0;i<7;i++) p.box(s*w,14+i,i-6,s*w,14+i,6-i,CHALK);
		}
		p.box(-1,1,5,1,4,5,Blocks.AIR);
		for (int s:SIGNS) {
			p.box(2*s,1,6,2*s,4,6,BEAM);
			p.put(2*s,1,7,GREY);
			p.put(2*s,5,7,DARK);
			p.hanging(2*s,4,7);
		}
		p.box(-3,5,6,3,5,6,DARK);
		p.box(-3,6,6,3,6,7,TIMBER);
		p.put(0,5,6,LIGHT);
		p.box(-1,1,-5,1,5,-5,Blocks.BOOKSHELF);
		p.box(-1,3,-5,1,3,-5,BEAM);
		for (int y:new int[]{6,14}) {
			p.box(0,y,-5,0,y,5,BEAM);
			p.hanging(0,y-1,2);
			p.hanging(0,y-1,-2);
		}
		roof(p,w);
		p.box(stair,7,-3,stair+1,7,3,Blocks.AIR);
		for (int i=0;i<7;i++) {
			p.box(stair,i,3-i,stair+1,i,3-i,BEAM);
			p.stair(stair,i+1,3-i,Blocks.SPRUCE_STAIRS,Direction.NORTH);
			p.stair(stair+1,i+1,3-i,Blocks.SPRUCE_STAIRS,Direction.NORTH);
			p.at(stair+2,0,1).across(3-i,8,0,Blocks.DARK_OAK_FENCE);
			p.at(stair-1,0,1).across(3-i,8,0,Blocks.DARK_OAK_FENCE);
		}
		p.box(stair-1,8,4,stair+2,8,4,BEAM);
	}

	private static void roof(KingdomLot p,int w) {
		for (int s:SIGNS) for (int i=0;i<=7;i++) {
			int v=s*(7-i),y=14+i;
			for (int u=-w-2;u<=w+2;u++) {
				boolean window=Math.abs(Math.abs(u)-(w-4))<=1 && i>=2 && i<=4;
				if (window) p.put(u,y,v,Blocks.STAINED_GLASS.white());
				else {
					p.put(u,y-1,v,DARK);
					if (i==7 || Math.abs(u)>=w+1) p.put(u,y,v,Blocks.DARK_OAK_PLANKS);
					else p.stair(u,y,v,BRACE,s<0?Direction.SOUTH:Direction.NORTH);
				}
			}
		}
		p.box(-w-2,22,0,w+2,22,0,Blocks.DARK_OAK_SLAB);
	}
}
