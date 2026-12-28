package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** Remnants of the old watershed inside the walls. A path skirts the foot of a
 * folded ridge. The spring occupies only the continuous hollow below the lip. */
final class Headwaters {
	private Headwaters() {}

	static void grow(KingdomLot p,int seed) {
		for(int x=-23;x<=23;x++) for(int z=-23;z<=23;z++) {
			if(!p.near(x,z,x,z)) continue;
			int y=height(seed,x,z);
			int grain=hash(x+seed,z);
			int pitch=Math.max(Math.abs(y-height(seed,x-1,z)),Math.abs(y-height(seed,x,z-1)));
			Block rock=bed(p.c.index,x,y,z);
			if(y<0) {
				p.box(x,y,z,x,0,z,Blocks.AIR);
				p.put(x,y-1,z,rock);
				p.put(x,y,z,y<-2 ? Blocks.CLAY : grain%5==0 ? Blocks.GRAVEL : Blocks.MOSS_BLOCK);
				if(y< -1) {
					p.box(x,y+1,z,x,-1,z,Blocks.WATER);
					if(y==-2 && grain%7==0) p.put(x,0,z,Blocks.LILY_PAD);
				} else if(grain%3==0) p.put(x,0,z,Blocks.FERN);
				continue;
			}
			if(y>0) p.box(x,0,z,x,y-1,z,rock);
			if(y>1 && pitch>=2 && noise(x+seed,z,4)>.05) {
				p.put(x,y-1,z,Blocks.MOSSY_COBBLESTONE);
				if(grain%3==0) p.put(x,y-2,z,Blocks.TUFF);
			}
			double lane=Math.abs(z-15-2.6*noise(x,seed,9));
			if(lane<1.5) {
				p.put(x,y,z,grain%4==0 ? Blocks.COARSE_DIRT : Blocks.GRAVEL);
				continue;
			}
			if((pitch>=2 && y>=2) || y>=8 && noise(x,z,4)<.25) {
				p.put(x,y,z,rock);
				if(y>3 && grain%5==0) p.put(x,y+1,z,Blocks.MOSS_CARPET);
				continue;
			}
			p.put(x,y-1,z,Blocks.DIRT);
			boolean moss=noise(x-seed,z,6)>.12;
			p.put(x,y,z,moss ? Blocks.MOSS_BLOCK : Blocks.GRASS_BLOCK);
			if(moss && grain%9==0) p.put(x,y+1,z,Blocks.AZALEA_LEAVES);
			else if(grain%4==1) p.put(x,y+1,z,grain%13==0 ? KingdomGardens.flower(p.c.index) : Blocks.SHORT_GRASS);
		}
		tree(p,seed,-14,-7,5);
		tree(p,seed,7,-11,6);
		tree(p,seed,14,5,4);
		if(p.c.index==3 || p.c.index==6 || seed%3==0) tree(p,seed,-12,9,4);
	}

	static int height(int seed,int x,int z) {
		int edge=23-Math.max(Math.abs(x),Math.abs(z));
		if(edge<=0) return 0;
		double cut=Quarry.relief(seed,x+seed*3,z-seed*2);
		double west=x+6+noise(x,z+seed,9)*3, south=z-4+noise(seed+x,z,6)*2;
		double bend=(hash(seed,3)%9-4)*.10;
		double cross=south+bend*west;
		double width=.048+.006*(hash(seed,4)%6);
		double pool=5.6-width*west*west-(.18-width*.55)*cross*cross-cut*1.5;
		double lip=11-.026*(x-3)*(x-3)-.068*(z+9)*(z+9)+cut*8+noise(x,z,4);
		double path=Math.abs(z-15-2.6*noise(x,seed,9));
		// The sloping shore continues above the waterline until it meets the ridge.
		double land=pool>0 ? -pool : Math.min(-pool*.52,Math.max(2*cut,lip));
		return (int)Math.round(land*Math.clamp(Math.min(edge/8.,path/5.),0,1));
	}

	private static Block bed(int city,int x,int y,int z) {
		double seam=noise(x-y,z,6)+.25*noise(x,z+y,2);
		return switch(city) {
			case 1,2 -> seam>.13 ? Blocks.SANDSTONE : Blocks.SMOOTH_SANDSTONE;
			case 3,6 -> seam>.25 ? Blocks.MOSSY_COBBLESTONE : Blocks.TUFF;
			case 4 -> seam>.33 ? Blocks.CALCITE : Blocks.DIORITE;
			case 5 -> seam>.2 ? Blocks.DEEPSLATE : Blocks.TUFF;
			default -> seam>.25 ? Blocks.ANDESITE : Blocks.STONE;
		};
	}

	private static void tree(KingdomLot p,int seed,int x,int z,int radius) {
		if(!p.near(x-radius-2,z-radius-2,x+radius+2,z+radius+2)) return;
		int y=height(seed,x,z);
		if(y<0) return;
		int crown=y+radius+4+hash(x+seed,z)%5;
		Block leaf=switch(p.c.index) {
			case 1,2 -> Blocks.YELLOW_POPLAR_LEAVES;
			case 5 -> Blocks.SPRUCE_LEAVES;
			case 6 -> Blocks.CHERRY_LEAVES;
			default -> Blocks.OAK_LEAVES;
		};
		int lean=hash(x,z+seed)%2==0 ? -1 : 1;
		canopy(p,seed,x+lean,crown+1,z,radius-1,leaf);
		canopy(p,seed,x-lean*(radius-2),crown-2,z-1,radius-2,leaf);
		canopy(p,seed,x-1,crown-3,z+radius-2,3,leaf);
		if(radius>=5) canopy(p,seed,x+2,crown-1,z-radius+2,3,leaf);
		for(int i=-3;i<=3;i++) for(int j=-3;j<=3;j++) {
			int soil=height(seed,x+i,z+j);
			if(soil<0 || i*i+j*j>6+3*noise(x+i,z+j,3)) continue;
			p.put(x+i,soil,z+j,Math.abs(i)+Math.abs(j)<=1 ? Blocks.ROOTED_DIRT : Blocks.MOSS_BLOCK);
			if(radius>=5 && (i==lean && j==0 || i==0 && j==-1)) {
				int fork=i==lean ? crown-4 : y+2;
				if(fork>soil) p.box(x+i,soil+1,z+j,x+i,fork,z+j,Blocks.OAK_WOOD);
			}
		}
		p.box(x,y+1,z,x,crown,z,Blocks.OAK_LOG);
		for(int i:new int[]{-1,1}) {
			p.line(x,crown-5,z,x+i*(radius-2),crown+i-1,z+i,Blocks.OAK_WOOD);
			p.line(x,crown-4,z,x+i,crown-2,z-i*(radius-2),Blocks.OAK_WOOD);
		}
	}

	private static void canopy(KingdomLot p,int seed,int x,int y,int z,int radius,Block leaf) {
		for(int i=-radius;i<=radius;i++) for(int j=-radius;j<=radius;j++) {
			double r=i*i+j*j+4*noise(x+i,z+j+seed,3);
			if(r>radius*radius) continue;
			int rise=(int)Math.sqrt(radius*radius-r);
			int top=y+rise/2+(i+j)/4;
			int floor=Math.max(height(seed,x+i,z+j)+2,top-1-rise);
			if(floor<=top) p.box(x+i,floor,z+j,x+i,top,z+j,leaf);
		}
	}
}
