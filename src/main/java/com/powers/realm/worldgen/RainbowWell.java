package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Walkable compass rose. The rays in the paving point at real doors.
 * Seven copper receipts can be read. The eighth stone points home. */
final class RainbowWell {
	private static final Block WOOD=Blocks.STRIPPED_DARK_OAK_WOOD;
	private static final Block BRASS=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block JADE=Blocks.CUT_COPPER.waxed().weathered();
	private static final Block TILE=Blocks.DARK_PRISMARINE;
	private static final Block[] DYE={Blocks.DYED_TERRACOTTA.red(),Blocks.DYED_TERRACOTTA.orange(),
			Blocks.DYED_TERRACOTTA.yellow(),Blocks.DYED_TERRACOTTA.lime(),Blocks.DYED_TERRACOTTA.lightBlue(),
			Blocks.DYED_TERRACOTTA.blue(),Blocks.DYED_TERRACOTTA.purple(),Blocks.CALCITE};
	private static final Block[] GLASS={Blocks.STAINED_GLASS.red(),Blocks.STAINED_GLASS.orange(),
			Blocks.STAINED_GLASS.yellow(),Blocks.STAINED_GLASS.lime(),Blocks.STAINED_GLASS.lightBlue(),
			Blocks.STAINED_GLASS.blue(),Blocks.STAINED_GLASS.magenta(),Blocks.GLASS};
	private RainbowWell() {}

	static void compass(KingdomCanvas c) {
		for (int x=c.minX;x<c.minX+16;x++) for (int z=c.minZ;z<c.minZ+16;z++) {
			double r=Math.hypot(x,z);
			if (r<9 || r>29) continue;
			int sector=(int)Math.round(Math.atan2(x,-z)*4/Math.PI);
			int hue=HearthVillage.hue(sector);
			double edge=(sector&1)==0?Math.min(Math.abs(x),Math.abs(z)):Math.abs(Math.abs(x)-Math.abs(z))*.7071;
			double ring=Math.abs(r-22);
			double leaf=Math.abs(r-14)+edge*1.6;
			Block ink=null;
			if (ring<1.5) ink=ring<.54?Blocks.POLISHED_TUFF:Blocks.STONE_BRICKS;
			if (ring<.64 && edge>5) ink=BRASS;
			if (edge<1.3 && r<24) ink=edge<.5?DYE[hue]:Blocks.POLISHED_ANDESITE;
			if (leaf<=4.4) ink=leaf>=3.55?Blocks.POLISHED_TUFF:leaf>2.7?BRASS:DYE[hue];
			if (r>=24 && r<28 && Math.abs(28-r-edge)<.57) ink=edge>=2.4?BRASS:DYE[hue];
			if (ink!=null) c.put(x,0,z,ink);
		}
		for (var k:ColourKingdom.ALL) c.put(k.markerX(),0,k.markerZ(),BRASS);
	}

	static void truss(KingdomLot p,int side) {
		// Break the straight eave with a lit gable. Its finial carries the colour of the road below.
		int cardinal=HearthVillage.hue(4+2*side);
		int diagonal=HearthVillage.hue(3+2*side);
		p.box(-4,9,4,4,9,4,WOOD);
		p.box(-5,9,5,5,9,5,Blocks.SPRUCE_SLAB);
		for (int i=-5;i<=5;i++) {
			int w=Math.abs(i);
			p.stair(i,10,5,Blocks.DARK_PRISMARINE_STAIRS,Direction.NORTH);
			if (w<=3) {
				p.box(i,10,4,i,13-w,4,WOOD);
				p.put(i,10,5,BRASS);
				if (w<2) {
					p.box(i,11,4,i,12-w,4,Blocks.OCHRE_FROGLIGHT);
					p.box(i,11,5,i,12-w,5,GLASS[cardinal]);
				}
				if (i==0) p.put(i,14,5,BRASS);
				else p.stair(i,14-w,5,Blocks.CUT_COPPER_STAIRS.waxed().weathered(),i>0?Direction.WEST:Direction.EAST);
			}
		}
		for (int r=4;r>=1;r--) for (int j=-r;j<=r;j++) {
			p.put(j,14-r,r,Blocks.SPRUCE_PLANKS);
			if (Math.abs(j)==r) p.put(j,15-r,r,JADE);
			else p.stair(j,15-r,r,Blocks.DARK_PRISMARINE_STAIRS,Direction.NORTH);
		}
		p.box(3,8,3,5,8,5,WOOD);
		p.put(5,9,5,BRASS);
		p.put(5,7,5,Blocks.IRON_CHAIN);
		p.put(5,6,5,Blocks.OCHRE_FROGLIGHT);
		p.put(5,6,6,GLASS[diagonal]);
		p.put(6,6,5,GLASS[diagonal]);
		p.put(5,5,5,Blocks.CHISELED_COPPER.waxed().exposed());
		p.put(3,6,3,Blocks.CHISELED_COPPER.waxed().exposed());
	}

	static void cupola(KingdomCanvas c) {
		c.box(-2,14,-2,2,14,2,WOOD);
		c.box(-2,15,-2,2,15,2,BRASS);
		c.box(-1,16,-1,1,18,1,Blocks.OCHRE_FROGLIGHT);
		for (int i=0;i<4;i++) {
			var p=new KingdomLot(c,0,0,i);
			p.box(1,16,1,1,18,1,WOOD);
			p.box(0,16,1,0,18,1,GLASS[HearthVillage.hue(4+2*i)]);
			for (int j=-2;j<=2;j++) p.stair(j,19,2,Blocks.DARK_PRISMARINE_STAIRS,Direction.NORTH);
		}
		c.box(-1,19,-1,1,19,1,TILE);
		c.box(-1,20,-1,1,20,1,JADE);
		c.put(0,21,0,BRASS);
		c.put(0,22,0,Blocks.END_ROD);
	}
}
