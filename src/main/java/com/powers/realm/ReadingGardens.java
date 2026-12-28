package com.powers.realm;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The open-air collection around the three reading rooms. Offsets are relative to Heartway.
 * The two north gardens sit between the buildings. The southern pair flank the road to the sea. */
final class ReadingGardens {
	private static final Block BEAM=Blocks.STRIPPED_DARK_OAK_WOOD;
	private static final Block COPPER=Blocks.CUT_COPPER.waxed().oxidized();
	private static final Block BRASS=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block EDGE=Blocks.POLISHED_CALCITE_BRICKS;
	private static final int[] SIDES={-1,1};
	private final Map<BlockPos,Block> plan=new LinkedHashMap<>();

	private ReadingGardens() {}

	private void set(int x,int y,int z,Block block) {
		plan.put(new BlockPos(x,y,z),block);
	}

	private void post(int x,int bottom,int top,int z,Block block) {
		for(int y=bottom;y<=top;y++) set(x,y,z,block);
	}

	static List<MiddleworldLibrary.Tile> layout() {
		var c=new ReadingGardens();
		c.pool(26,27,9,7);
		c.pool(-26,-26,6,6);
		c.pergola(-26,27,8,5);
		c.pergola(26,-26,5,4);
		c.cart(-12,20,Blocks.SPRUCE_PLANKS,Blocks.CARPET.red());
		c.cart(12,27,Blocks.DARK_PRISMARINE,Blocks.CARPET.blue());
		c.cart(14,-17,Blocks.CHERRY_PLANKS,Blocks.CARPET.pink());
		for (int s:SIDES) {
			c.hedge(28*s,16,7);
			c.hedge(27*s,39,9);
			c.hedge(26*s,-38,10);
			c.hedge(29*s,-15,6);
		}
		return c.plan.entrySet().stream().map(e->new MiddleworldLibrary.Tile(e.getKey(),e.getValue())).toList();
	}

	private void hedge(int x,int z,int width) {
		for(int u=-width;u<=width;u++) {
			int edge=width-Math.abs(u);
			if (edge==2 || edge==3) continue;
			set(x+u,0,z,Blocks.MOSS_BLOCK);
			if(edge==0) {
				set(x+u,1,z,EDGE);
				set(x+u,2,z,Blocks.LANTERN);
			} else set(x+u,1,z,edge%4==1?Blocks.FLOWERING_AZALEA:Blocks.AZALEA);
			if(edge>=5) set(x+u,1,z+1,Blocks.SPRUCE_SLAB);
		}
	}

	private void cart(int x,int z,Block rail,Block ribbon) {
		for (int u=-2;u<=2;u++) {
			set(x+u,0,z,Blocks.SMOOTH_QUARTZ);
			set(x+u,2,z,rail);
			set(x+u,3,z,u==2?Blocks.LANTERN:u==-1?Blocks.CARTOGRAPHY_TABLE:Blocks.BOOKSHELF);
			if(u!=2) set(x+u,4,z,u==0?ribbon:Blocks.CARPET.white());
		}
		for (int s:SIDES) {
			set(x+2*s,1,z,BEAM);
			for (int v:SIDES) {
				set(x+2*s,1,z+v,Blocks.POLISHED_BLACKSTONE);
				set(x+2*s,2,z+v,Blocks.DARK_OAK_SLAB);
			}
			set(x+3,2,z+s,Blocks.SPRUCE_SLAB);
		}
	}

	private void pool(int x,int z,int w,int d) {
		// A lamp well under glass. Four breaks in the raised coping are seats.
		for(int i=-w-1;i<=w+1;i++) for(int j=-d-1;j<=d+1;j++) {
			int a=Math.abs(i),b=Math.abs(j);
			int ring=Math.max(Math.max(a-w,b-d),a+b-w-d+4);
			if (ring>1) continue;
			int u=x+i,v=z+j;
			if (ring>=0) {
				set(u,0,v,ring==0 ? Blocks.DARK_PRISMARINE:EDGE);
				if(ring==0) set(u,1,v,Math.min(a,b)<3 ? Blocks.SPRUCE_SLAB : Blocks.SMOOTH_QUARTZ_SLAB);
			} else {
				set(u,-1,v,a+b==3 || ring==-2 && (i==0 || j==0) ? Blocks.SEA_LANTERN : Blocks.PACKED_ICE);
				set(u,0,v,ring==-1?Blocks.STAINED_GLASS.cyan():Blocks.STAINED_GLASS.lightBlue());
				if(a+b<3) {
					set(u,1,v,a+b==2?Blocks.PRISMARINE_BRICK_SLAB:COPPER);
					if(a+b==1) set(u,2,v,Blocks.SEA_LANTERN);
					if(a+b==0) {
						post(u,2,5,v,Blocks.QUARTZ_PILLAR);
						set(u,6,v,BRASS);
						set(u,7,v,Blocks.PEARLESCENT_FROGLIGHT);
						set(u,8,v,Blocks.DARK_PRISMARINE_SLAB);
					}
				}
			}
		}
		for(int s:SIDES) for (int t:SIDES) {
			int u=x+s*(w-1), v=z+t*(d-1);
			set(u,0,v,Blocks.MOSS_BLOCK);
			set(u,1,v,Blocks.FLOWERING_AZALEA);
			set(u+s,0,v,Blocks.MOSS_BLOCK);
			set(u+s,1,v,Blocks.AZURE_BLUET);
		}
	}

	private void pergola(int x,int z,int w,int d) {
		// Recessed stacks leave two open aisles under a shallow, alternating glass roof.
		for(int i=-w-1;i<=w+1;i++) for(int j=-d-1;j<=d+1;j++) {
			int u=x+i,v=z+j,a=Math.abs(i),b=Math.abs(j);
			int h=9-b/2;
			boolean rib=i==0 || a==w || a==w/2;
			if (a<=w && b<=d) {
				set(u,0,v,a==w || b==d ? EDGE : b==0 || a==0 ? Blocks.DARK_PRISMARINE : Blocks.PALE_OAK_PLANKS);
				if (b==d && rib) {
					post(u,1,h,v,BEAM);
					set(u,1,v,Blocks.TUFF_BRICKS);
					set(u,5,v,BRASS);
				} else if (b==d && a>w/2) {
					post(u,1,3,v,Blocks.BOOKSHELF);
					set(u,4,v,Blocks.DARK_OAK_SLAB);
					set(u,5,v,Blocks.STAINED_GLASS.orange());
				}
				if (b==d) set(u,6,v,BEAM);
				if (a==w && b<=1) {
					set(u,1,v,b==0?Blocks.CARTOGRAPHY_TABLE:Blocks.SPRUCE_PLANKS);
					if(j==1) set(u,2,v,Blocks.LANTERN);
					if(j==-1) set(u,2,v,Blocks.CARPET.white());
				}
				if (a==w-1 && b==0) set(u,1,v,Blocks.SPRUCE_SLAB);
			}
			if (rib) set(u,h-1,v,BEAM);
			set(u,h,v,rib || b==d+1 ? COPPER:b==1?Blocks.STAINED_GLASS.cyan():Blocks.SPRUCE_PLANKS);
			if (b%2==1 && (rib || b==d+1)) set(u,h+1,v,Blocks.PRISMARINE_BRICK_SLAB);
			if (b==0 && a==w/2) {
				post(u,6,7,v,Blocks.IRON_CHAIN);
				set(u,5,v,Blocks.OCHRE_FROGLIGHT);
			}
		}
	}
}
