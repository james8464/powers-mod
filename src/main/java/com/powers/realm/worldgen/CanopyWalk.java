package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.AZALEA_LEAVES;
import static net.minecraft.world.level.block.Blocks.BOOKSHELF;
import static net.minecraft.world.level.block.Blocks.CARTOGRAPHY_TABLE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_FENCE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.DARK_PRISMARINE;
import static net.minecraft.world.level.block.Blocks.FLOWERING_AZALEA_LEAVES;
import static net.minecraft.world.level.block.Blocks.IRON_CHAIN;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.OAK_LEAVES;
import static net.minecraft.world.level.block.Blocks.SHROOMLIGHT;
import static net.minecraft.world.level.block.Blocks.SPRUCE_FENCE;
import static net.minecraft.world.level.block.Blocks.SPRUCE_LEAVES;
import static net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_STAIRS;
import static net.minecraft.world.level.block.Blocks.STRIPPED_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_SPRUCE_WOOD;

/** Lookouts between the two low forks. A pair of slack bridges puts both rooms
 * on the balconies' walking route. Lanterns are grown into the tips of the boughs. */
final class CanopyWalk extends CrownSculpture {
	private static final Block BARK=DARK_OAK_WOOD, BONE=STRIPPED_SPRUCE_WOOD, SAP=STRIPPED_OAK_WOOD;

	CanopyWalk(KingdomCanvas c) { super(c); }

	@Override void build() {
		if (!c.near(-85,24,85,76)) return;
		taper(BARK,-65,73,38,4,-58,85,54,3);
		taper(BARK,-58,85,54,3,-41,86,64,2);
		taper(BARK,-41,86,64,2,-32,95,62,0);
		taper(BARK,61,77,29,5,72,64,51,3);
		taper(BARK,72,64,51,3,57,64,62,2);
		taper(BARK,57,64,62,2,43,78,62,1);
		pod(-44,57,60,13);
		pod(58,36,59,11);
		bridge(-51,-44,57,60);
		bridge(51,58,36,59);
		leaf(-39,90,62,11,6);
		leaf(-56,84,54,8,6);
		leaf(40,78,63,10,7);
		leaf(72,66,50,9,7);
		leaf(40,72,45,13,8);
		taper(BARK,42,78,61,2,44,70,33,2);
		pendant(-31,91,62,18);
		pendant(-53,85,55,11);
		pendant(40,79,63,21);
		pendant(71,66,51,16);
		pendant(44,71,41,12);
	}

	private void leaf(int x,int y,int z,int r,int h) {
		if (!c.near(x-r-2,z-r-2,x+r+2,z+r+2)) return;
		oval(SPRUCE_LEAVES,x,y,z,r,h,r-2);
		oval(OAK_LEAVES,x+2,y+2,z+1,r-2,h,r-3);
		oval(AZALEA_LEAVES,x+3,y+h,z+1,r-4,2,r-4);
		// Let the crown feather into uneven hanging sprays instead of ending at a smooth ellipse.
		for (int d=0;d<9;d++) {
			double angle=d*2.4+x;
			int u=x+(int)Math.round((r-2)*Math.cos(angle));
			int v=z+(int)Math.round((r-3)*Math.sin(angle));
			int drop=3+Math.floorMod(u+3*v,9);
			oval(d%3==0?FLOWERING_AZALEA_LEAVES:AZALEA_LEAVES,u,y+1,v,3,3,3);
			c.box(u,y-drop,v,u,y,v,OAK_LEAVES);
			c.box(u+1,y-drop+2,v,u+1,y,v,AZALEA_LEAVES);
			if(d%3==0) c.put(u,y-drop,v,SHROOMLIGHT);
		}
		for (int s:SIDES) {
			int i=x+s*(r-3);
			c.box(i,y-9,z,i,y,z,OAK_LEAVES);
			c.box(i+s,y-6,z,i+s,y-1,z,FLOWERING_AZALEA_LEAVES);
			c.put(i,y-9,z,SHROOMLIGHT);
		}
	}

	private void pendant(int x,int y,int z,int h) {
		int b=y-h;
		c.box(x,b+4,z,x,y,z,IRON_CHAIN);
		oval(BONE,x,b,z,3,4,3);
		oval(SHROOMLIGHT,x,b-2,z,2,3,2);
		course(x,b+1,z,2,4,DARK_PRISMARINE);
		for (int s:SIDES) {
			c.box(x+2*s,b-4,z,x+2*s,b+2,z,BARK);
			c.box(x,b-4,z+2*s,x,b+2,z+2*s,BARK);
		}
		c.put(x,b-6,z,DARK_OAK_FENCE);
	}

	private void pod(int x,int y,int z,int r) {
		if (!c.near(x-r-2,z-r-2,x+r+2,z+r+2)) return;
		for (int i=0;i<=r;i++) {
			int h=y-r+i;
			course(x,h,z,0,Math.min(r,i+2),i%4==0?BARK:BONE);
			if (i>2) for (int s:SIDES) {
				c.put(x+s*i,h,z,SAP);
				c.put(x,h,z+s*i,SAP);
			}
		}
		course(x,y,z,0,r,c.timber);
		course(x,y+1,z,r,r,BARK);
		for (int j=1;j<=12;j++) course(x,y+j,z,r-3,r-3,j<=2 || j==12?BARK:c.glass);
		for (int i=0;i<10;i++) {
			double a=i*Math.PI/5;
			int u=x+(int)Math.round((r-3)*Math.sin(a)),v=z+(int)Math.round((r-3)*Math.cos(a));
			c.box(u-1,y+1,v-1,u+1,y+12,v+1,BONE);
			for (int h:new int[]{y+2,y+10}) c.box(u-1,h,v-1,u+1,h,v+1,SAP);
			c.put(u,y+8,v+2,c.lamp);
		}
		for (int i=0;i<=r+2;i++) {
			int w=Math.max(1,r+1-(i*2-i*i/(r+2)));
			course(x,y+13+i,z,0,w,i==0 || i==r?BARK:i<3?DARK_PRISMARINE:c.roof);
			for (int s:SIDES) {
				c.put(x+s*w,y+13+i,z,BONE);
				c.put(x,y+13+i,z+s*w,BONE);
			}
		}
		c.box(x,y+13,z,x,y+29,z,BARK);
		// The basket's ribs are also the roots which gather beneath it.
		for(int i=0;i<8;i++) {
			double theta=i*Math.PI/4;
			int u=(int)Math.round(r*Math.cos(theta)),v=(int)Math.round(r*Math.sin(theta));
			taper(BARK,x,y-r-2,z,1,x+u,y,z+v,1);
			int h=y-r-2-(i%3)*2;
			c.box(x+u/5,h,z+v/5,x+u/5,y-r+2,z+v/5,AZALEA_LEAVES);
			if (i==1 || i==5) c.put(x+u/5,h-1,z+v/5,SHROOMLIGHT);
		}
		readingPod(x,y,z,r);
		for (int s:SIDES) {
			taper(BARK,x+3*s,y+26,z,1,x+5*s,y+12,z+3*s,1);
			taper(BARK,x+5*s,y+12,z+3*s,1,x+s*r,y,z,1);
		}
	}

	// The lower lookout keeps a survey desk. The larger upper pod houses
	// the seed register. Both have a single lamp over the reader's shoulder.
	private void readingPod(int x,int y,int z,int r) {
		int south=z+r-4;
		c.box(x-3,y+1,z+4,x+3,y+1,z+4,BARK);
		c.put(x,y+1,z+4,CARTOGRAPHY_TABLE);
		c.put(x+2,y+1,z+4,x>0 ? Blocks.BARREL : Blocks.LECTERN);
		c.put(x-3,y+2,z+4,x>0 ? Blocks.POTTED_OAK_SAPLING : Blocks.POTTED_FERN);
		c.put(x+3,y+2,z+4,LANTERN);
		c.box(x-3,y,z+1,x+3,y,z+5,SAP);
		c.box(x-2,y,z+1,x+2,y,z+3,Blocks.DYED_TERRACOTTA.green());
		c.put(x,y,z+1,Blocks.STRIPPED_BIRCH_WOOD);
		c.stair(x,y+1,z+2,SPRUCE_STAIRS,Direction.NORTH);
		c.box(x-2,y+1,south-1,x+2,y+1,south-1,Blocks.SPRUCE_SLAB);
		for (int s:SIDES) {
			int u=x+s*4;
			c.box(x+s*3,y,z+1,x+s*3,y,z+3,BARK);
			c.put(x+s*2,y,z+1,Blocks.STRIPPED_BIRCH_WOOD);
			c.put(x+s,y,z+2,Blocks.MOSS_BLOCK);
			// Two stepped bookcases with a deeper map press on the left.
			int height=s<0 ? 4 : 3;
			c.box(u,y+1,z+1,u,y+height,z+3,BOOKSHELF);
			c.box(u,y+1,z,u,y+height-1,z,BONE);
			c.put(u,y+height,z,Blocks.DARK_OAK_SLAB);
			c.box(u,y+1,z+4,u,y+height+1,z+4,BARK);
			c.box(u,y+height+1,z+1,u,y+height+1,z+3,SAP);
			c.put(u,y+height+2,z+2,s<0 ? Blocks.POTTED_FERN : Blocks.POTTED_AZALEA);
			if (s<0) {
				c.box(u,y+1,z+1,u,y+1,z+3,Blocks.BARREL);
				c.put(u,y+2,z+4,Blocks.CHISELED_BOOKSHELF);
			}
			// A pair of curved brackets carries the soffit between the windows.
			c.box(x+3*s,y+6,south-1,x+3*s,y+9,south-1,BARK);
			c.box(x+2*s,y+8,south-1,x+2*s,y+9,south-1,BONE);
			c.box(x+s,y+9,south-1,x+s,y+9,south,BARK);
			c.box(x+3*s,y+6,south-1,x+4*s,y+6,south-1,AZALEA_LEAVES);
			c.put(x+3*s,y+5,south-1,s>0 ? FLOWERING_AZALEA_LEAVES : AZALEA_LEAVES);
		}
		c.box(x,y+3,south,x,y+8,south,BARK);
		c.put(x,y+6,south-1,Blocks.VERDANT_FROGLIGHT);
		c.put(x,y+6,south-2,Blocks.STAINED_GLASS.lime());
		c.put(x,y+7,south-1,Blocks.SPRUCE_SLAB);
		c.put(x,y+5,south-1,SAP);

		// A cut branch suspended from the roof, with a slim chain and a real
		// hanging lantern. Keep the sight line beneath it open from the bridge.
		c.box(x+2,y+10,z+3,x+2,y+12,z+3,BARK);
		c.box(x-2,y+10,z+3,x-2,y+12,z+3,BARK);
		c.box(x-2,y+9,z+3,x+2,y+9,z+3,BONE);
		c.box(x,y+9,z+2,x,y+9,z+3,BARK);
		c.put(x-2,y+9,z+2,AZALEA_LEAVES);
		c.put(x-3,y+9,z+2,FLOWERING_AZALEA_LEAVES);
		c.put(x-3,y+8,z+2,AZALEA_LEAVES);
		c.put(x+2,y+9,z+2,AZALEA_LEAVES);
		c.put(x+2,y+8,z+2,FLOWERING_AZALEA_LEAVES);
		c.put(x,y+8,z+2,IRON_CHAIN);
		c.state(x,y+7,z+2,LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING,true));
	}

	private static int sag(int i) {
		return Math.max(0,(i-2)*(14-i)/11);
	}

	private void bridge(int start,int end,int y,int stop) {
		if (!c.near(Math.min(start,end)-4,36,Math.max(start,end)+4,stop)) return;
		for (int z=36;z<=stop;z++) {
			int i=z-36;
			int x=start+Math.clamp((end-start)*i/12,-7,7);
			int deck=y-sag(i);
			c.box(x-2,deck,z,x+2,deck,z,i%4==0?BARK:SPRUCE_PLANKS);
			c.box(x-2,deck+1,z,x+2,y+4,z,AIR);
			if (sag(i)>sag(i-1) || sag(i)>sag(i+1)) {
				Direction rise=sag(i)>sag(i-1)?Direction.NORTH:Direction.SOUTH;
				for (int a=x-2;a<=x+2;a++) c.stair(a,deck+1,z,SPRUCE_STAIRS,rise);
			}
			if (i<2 || i>14) continue;
			for (int s:SIDES) {
				int u=x+3*s;
				c.box(u,deck-1,z,u,deck+1,z,BARK);
				c.put(u,deck+2,z,SAP);
				if (i%4==2) {
					c.box(u,deck+3,z,u,deck+7,z,SPRUCE_FENCE);
					c.put(u,deck+8,z,LANTERN);
				}
				if (i>2) {
					int previous=start+Math.clamp((end-start)*(i-1)/12,-7,7)+3*s;
					c.box(previous,y-sag(i-1)+6,z,u,deck+7,z,DARK_OAK_WOOD);
				}
			}
		}
	}
}
