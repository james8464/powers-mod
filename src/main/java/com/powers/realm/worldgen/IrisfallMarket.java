package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.FLOOR;

/** Four traders on the west quay of Irisfall's south bridge. The short
 * path to the avenue starts beyond the last stone of the bridge. */
public final class IrisfallMarket {
	private static final int X=-27,Z=259;
	/** Solid floor, with two adjacent landings and a view north to the glasshouses. */
	public static final BlockPos CENTRE=new BlockPos(ColourKingdom.VIOLET.x()+X,FLOOR,ColourKingdom.VIOLET.z()+Z);
	/** The dark buttons on the fronts of the five pale counter panels. */
	public static final BlockPos FLOWERS=CENTRE.offset(-7,1,-4);
	public static final BlockPos POTIONS=CENTRE.offset(7,1,-4);
	public static final BlockPos COOKIES=CENTRE.offset(-7,1,4);
	public static final BlockPos SALMON=CENTRE.offset(8,1,4);
	public static final BlockPos PUFFER=CENTRE.offset(6,1,4);

	private static final Block PIER=Blocks.DARK_OAK_WOOD;
	private static final Block STONE=Blocks.STONE_BRICKS;
	private static final Block KERB=Blocks.POLISHED_ANDESITE;
	private static final Block CHERRY=Blocks.STRIPPED_CHERRY_WOOD;
	private static final int[] SIDES={-1,1};

	private IrisfallMarket() {}

	public static void paint(KingdomCanvas site) {
		if (site.index!=6 || !site.near(-41,245,-6,285)) return;
		var c=new KingdomCanvas(6,site.minX-X,site.minZ-Z,(x,y,z,s)->site.state(X+x,y,Z+z,s));
		var p=new KingdomLot(c,0,0,0);
		if (c.near(-4,12,21,22)) approach(p);
		IrisfallClock.paint(p.at(8,19,0));
		if (!c.near(-14,-14,14,13)) return;
		deck(p);
		if (c.near(-13,-13,-2,-2)) IrisfallStalls.flowers(p.at(-7,-8,0));
		if (c.near(2,-13,13,-2)) IrisfallStalls.apothecary(p.at(7,-8,0));
		if (c.near(-13,2,-2,13)) IrisfallStalls.bakery(p.at(-7,8,2));
		if (c.near(2,2,13,13)) IrisfallStalls.fish(p.at(7,8,2));
	}

	// An L-shaped causeway. The first five blocks have the same elevation
	// as the avenue. The market stays level even above the deep moat.
	private static void approach(KingdomLot p) {
		p.box(-3,1,18,21,7,22,Blocks.AIR);
		p.box(-3,-3,18,21,-1,22,STONE);
		p.box(-3,0,18,21,0,22,Blocks.ANDESITE);
		p.box(-3,0,18,21,0,18,KERB);
		p.box(-3,0,22,21,0,22,KERB);
		p.box(-3,0,19,-3,0,21,KERB);
		for (int x=4;x<=20;x+=4) {
			p.box(x,0,19,x,0,21,STONE);
			p.put(x,0,20,Blocks.POLISHED_ANDESITE);
		}
		p.box(-3,0,13,3,0,18,Blocks.SPRUCE_PLANKS);
		p.box(-1,0,13,1,0,19,STONE);
		for (int s:SIDES) {
			p.box(3*s,-1,12,3*s,0,18,PIER);
			p.box(2*s,0,13,2*s,0,18,KERB);
			p.box(3*s,-9,16,3*s,1,16,PIER);
			p.box(3*s,1,17,3*s,1,18,Blocks.FLOWERING_AZALEA_LEAVES);
			for (int z=14;z<=15;z++) p.at(3*s,z,1).across(0,1,0,Blocks.DARK_OAK_FENCE);
			lamp(p.at(3*s,16,0));
		}
		p.box(-1,0,19,1,0,21,STONE);
		p.put(0,0,20,Blocks.CHISELED_STONE_BRICKS);
		p.box(-3,1,19,-3,1,21,Blocks.MOSS_BLOCK);
		p.put(-3,2,19,Blocks.WHITE_TULIP);
		p.put(-3,2,20,Blocks.PINK_TULIP);
		p.put(-3,2,21,Blocks.FLOWERING_AZALEA);
		p.box(4,1,18,9,1,18,Blocks.MOSS_BLOCK);
		p.put(4,2,18,Blocks.CHERRY_LEAVES);
		p.put(5,2,18,Blocks.PINK_TULIP);
		p.put(6,2,18,Blocks.PINK_TULIP);
		p.put(8,2,18,Blocks.WHITE_TULIP);
		p.put(9,2,18,Blocks.FLOWERING_AZALEA);
		for (int x=4;x<=9;x++) p.at(x,18,2).shutter(0,1,1,Blocks.SPRUCE_TRAPDOOR);
		arcade(p);
	}

	// The carriage turn is cut through the toe of a sixteen-block fold.
	// Leave the ridge intact above a stone vault. Two deep openings look
	// across the lower quay. The third arch opens onto the main passage.
	private static void arcade(KingdomLot p) {
		p.box(-3,1,22,16,6,22,STONE);
		p.box(-3,7,18,16,7,22,STONE);
		p.box(-3,5,18,16,6,18,STONE);
		p.box(-3,6,19,16,6,19,KERB);
		p.box(-3,6,21,16,6,21,KERB);
		p.box(-3,6,20,16,6,20,Blocks.PURPUR_BLOCK);
		p.box(9,1,18,15,1,18,KERB);
		for (int x=10;x<=14;x++) p.across(x,2,18,Blocks.DARK_OAK_FENCE);
		for (int x=-3;x<=15;x+=6) {
			p.box(x,1,18,x,6,18,Blocks.POLISHED_TUFF);
			p.box(x,1,22,x,6,22,Blocks.POLISHED_TUFF);
			p.box(x,5,19,x,5,22,KERB);
			p.box(x,4,18,x,5,18,Blocks.CHISELED_STONE_BRICKS);
			p.box(x,4,22,x,5,22,CHERRY);
			if (x==15) continue;
			for (int s:SIDES) {
				p.corbel(x+3+s*2,4,18,Blocks.STONE_BRICK_STAIRS,s<0?Direction.WEST:Direction.EAST);
				p.box(x+3+s*2,1,22,x+3+s*2,3,22,KERB);
			}
			p.box(x+2,1,22,x+4,1,22,Blocks.MOSSY_STONE_BRICKS);
			p.box(x+2,2,22,x+4,4,22,PIER);
			p.box(x+3,2,22,x+3,4,22,Blocks.PURPUR_PILLAR);
			p.put(x+3,3,22,Blocks.OCHRE_FROGLIGHT);
			p.put(x+3,5,20,Blocks.IRON_CHAIN);
			p.hanging(x+3,4,20);
		}
		p.box(-3,3,19,-3,6,21,STONE);
		p.box(16,5,18,16,6,22,PIER);
		p.box(16,1,18,16,4,18,PIER);
		p.box(16,1,22,16,4,22,PIER);
		p.hanging(16,4,19);
		p.hanging(16,4,21);
		for (int z=18;z<=22;z++) {
			p.stair(17,7,z,Blocks.PURPUR_STAIRS,Direction.WEST);
			p.corbel(17,6,z,Blocks.DARK_OAK_STAIRS,Direction.WEST);
			p.stair(-4,7,z,Blocks.PURPUR_STAIRS,Direction.EAST);
		}
		p.box(-3,8,18,2,8,22,Blocks.MOSS_BLOCK);
		p.box(13,8,18,16,8,22,Blocks.MOSS_BLOCK);
		p.box(-3,9,19,-2,9,21,Blocks.FLOWERING_AZALEA_LEAVES);
		p.box(15,9,20,16,9,22,Blocks.CHERRY_LEAVES);
		p.box(-3,7,17,16,7,17,Blocks.PURPUR_BLOCK);
		// Cap the exposed stone and let small planted pockets trail over
		// the cut, rather than slicing the natural rock above the arcade.
		for (int i=0;i<=12;i++) {
			int y=9+Math.min(Math.min(i,12-i)*2,6);
			p.box(i+2,8,17,i+2,y,17,i%4==1?Blocks.POLISHED_TUFF:STONE);
			p.put(i+2,y+1,17,Blocks.MOSS_BLOCK);
			if (i==3 || i==4 || i==8 || i==9) {
				p.box(i+2,y-1,16,i+2,y+1,16,Blocks.AZALEA_LEAVES);
				p.put(i+2,y+2,17,Blocks.FLOWERING_AZALEA);
			}
		}
		p.put(16,5,17,CHERRY);
		p.put(16,6,17,Blocks.PURPUR_SLAB);
	}

	private static void deck(KingdomLot p) {
		// A pair of beams beneath each stall carries the corner posts.
		for (int s:SIDES) for (int a:new int[]{3,11}) {
			p.box(a*s,-1,-12,a*s,-1,12,PIER);
			p.box(-12,-1,a*s,12,-1,a*s,PIER);
			for (int z:new int[]{-11,-5,5,11}) {
				p.box(a*s,-14,z,a*s,-5,z,Blocks.MOSSY_STONE_BRICKS);
				p.box(a*s,-4,z,a*s,-1,z,PIER);
			}
		}
		for (int z=-13;z<=13;z++) {
			int b=Math.abs(z),w=Math.min(13,24-b);
			if (!p.near(-w,z,w,z)) continue;
			p.box(-w,0,z,w,0,z,Blocks.SPRUCE_PLANKS);
			for (int x=-w;x<=w;x++) {
				int a=Math.abs(x),d=Math.min(a,b);
				if (a==w || b==13) p.put(x,0,z,PIER);
				else if (d==3) p.put(x,0,z,KERB);
				else if (d<=2) p.put(x,0,z,d==0 || (a+b)%5==1?Blocks.ANDESITE:STONE);
			}
		}
		for (int s:SIDES) {
			edge(p.at(0,0,s<0?1:3),false);
			edge(p.at(0,0,s<0?2:0),s>0);
			lamp(p.at(s*13,0,0));
			p.box(s*13,-13,0,s*13,0,0,PIER);
			p.box(s*13,-4,-1,s*13,-2,1,PIER);
			for (int t:SIDES) {
				p.put(12*s,1,12*t,PIER);
				p.put(12*s,2,12*t,Blocks.PURPUR_SLAB);
				p.put(11*s,1,12*t,Blocks.FLOWERING_AZALEA_LEAVES);
				p.put(12*s,1,11*t,Blocks.AZALEA_LEAVES);
				p.put(s,0,t,Blocks.POLISHED_ANDESITE);
				p.put(2*s,0,t,CHERRY);
				p.put(s,0,2*t,CHERRY);
			}
			p.put(s,0,0,KERB);
			p.put(0,0,s,KERB);
			p.put(2*s,0,0,Blocks.PURPUR_BLOCK);
			p.put(0,0,2*s,Blocks.PURPUR_BLOCK);
		}
		p.put(0,0,0,Blocks.PURPUR_PILLAR);
		// Cut the apron through the southern balustrade.
		p.box(-2,0,13,2,0,13,STONE);
		p.box(-1,0,-13,1,0,-13,CHERRY);
	}

	private static void edge(KingdomLot p,boolean entrance) {
		for (int x=-11;x<=11;x++) {
			int d=Math.abs(x);
			if (entrance && d<=2) continue;
			if (d==0 || d==3 || d==7 || d==11) {
				p.put(x,1,13,PIER);
				p.put(x,2,13,d==7?Blocks.LANTERN:Blocks.CHERRY_SLAB);
			} else p.across(x,1,13,Blocks.DARK_OAK_FENCE);
		}
	}

	private static void lamp(KingdomLot p) {
		p.put(0,1,0,Blocks.CHISELED_STONE_BRICKS);
		p.box(0,2,0,0,5,0,PIER);
		p.put(0,5,0,CHERRY);
		p.put(0,6,0,Blocks.WOOL.pink());
		p.put(0,7,0,Blocks.PURPUR_SLAB);
		for (int i=0;i<4;i++) {
			var arm=p.at(0,0,i);
			arm.put(0,5,1,Blocks.DARK_OAK_PLANKS);
			arm.stair(0,6,1,Blocks.WOOL_STAIRS.pink(),Direction.NORTH);
			arm.hanging(0,4,1);
		}
	}
}
