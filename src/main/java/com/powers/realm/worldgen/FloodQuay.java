package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** A drowned river mouth. The western landing steps down into the old splash pool. */
final class FloodQuay {
	private FloodQuay() {}

	static boolean reserved(int x,int z) {
		return x>=369 && x<=510 && z>=316 && z<=478 || x>=350 && x<=368 && z>=397 && z<=437;
	}

	static boolean terrain(KingdomCanvas c,int x,int z,int wild,int seed) {
		if(x<350 || x>525 || z<302 || z>495) return false;
		double bend=noise(x,z,18)*5+noise(x,z,6)*1.7;
		double shore=Math.max(Math.abs(x-437)-64,Math.abs(z-396)-71)+bend;
		double mouth=Math.max(x-388,Math.abs(z-420)-11)+bend*.55;
		double edge=Math.min(shore,mouth);
		double blend=Math.clamp((18-edge)/15.,0,1);
		if(blend<=0) return false;
		int base=x<=438 && z<496?CanopyRiver.surface(x,z,wild):wild;
		double bed=Math.max(-10+noise(x,z,15)*1.6,2+edge*.72);
		double join=Math.clamp((x-349)/8.,0,1)*blend;
		int y=(int)Math.round(base+(bed-base)*join*join*(3-2*join));
		KingdomLandscape.hillside(c,3,x,z,y,seed,false);
		if(y<=2) {
			c.put(x,y,z,bend>2?Blocks.GRAVEL:bend< -2?Blocks.CLAY:Blocks.SAND);
			if(y<2) c.box(x,y+1,z,x,2,z,Blocks.WATER);
		} else if(y<=4) c.put(x,y,z,bend>0?Blocks.GRAVEL:Blocks.MOSS_BLOCK);
		return true;
	}

	static void paint(KingdomCanvas c) {
		if(!c.near(348,330,490,456)) return;
		HeldBreaker.paint(c);
		ReedQuay.paint(c);
		StiltCouncil.paint(c);
		if(!c.near(348,380,423,425)) return;
		for(int x=350;x<=422;x++) {
			int radius=x<375?2:4;
			for(int z=420-radius;z<=420+radius;z++) {
				c.box(x,6,z,x,10,z,Blocks.AIR);
				c.put(x,5,z,Math.abs(z-420)==radius?Blocks.SPRUCE_PLANKS:
						x%9==0?Blocks.STRIPPED_OAK_WOOD:Blocks.BIRCH_PLANKS);
			}
			if(x%9==0) {
				for(int s:new int[]{-1,1}) pile(c,x,420+s*radius);
			}
		}
		for(int z=381;z<=415;z++) {
			c.box(417,5,z,421,5,z,Blocks.BIRCH_PLANKS);
			for(int x:new int[]{417,421}) {
				c.put(x,5,z,Blocks.SPRUCE_PLANKS);
				if(z%8==0) pile(c,x,z);
			}
		}
		c.box(415,5,379,423,5,384,Blocks.SPRUCE_PLANKS);
		for(int x:new int[]{415,423}) pile(c,x,379);
		c.put(419,6,381,Blocks.LODESTONE);
		for(int x:new int[]{360,378,414}) lamp(c,x,420+(x==360?2:4));
		for(int x:new int[]{370,388,406}) lamp(c,x,420-(x<375?2:4));
		for(int x:new int[]{375,407}) {
			for(int z:new int[]{416,424}) {
				for(int i=0;i<5;i++) {
					c.put(x+i,6,z,Blocks.STRIPPED_SPRUCE_WOOD);
					c.put(x+i,7,z,i==2?Blocks.FLOWERING_AZALEA_LEAVES:Blocks.AZALEA_LEAVES);
				}
				c.put(x,8,z,Blocks.OAK_LEAVES);
				c.put(x+4,8,z,Blocks.OAK_LEAVES);
				for(int i=1;i<=3;i++) c.stair(x+i,6,z==416?417:423,Blocks.SPRUCE_STAIRS,z==416?Direction.NORTH:Direction.SOUTH);
			}
		}
		for(int z:new int[]{384,400}) lamp(c,421,z);
		for(int x:new int[]{417,421}) {
			c.put(x,6,380,Blocks.DARK_OAK_WOOD);
			c.put(x,7,380,Blocks.LANTERN);
		}
		for(int x=351;x<=371;x++) if(x!=360 && x!=370) {
			for(int z:new int[]{418,422}) {
				if(x%5==1) {
					c.put(x,6,z,Blocks.OAK_LOG);
					c.put(x,7,z,Blocks.SPRUCE_SLAB);
				} else c.put(x,6,z,Blocks.DARK_OAK_FENCE);
			}
		}
		for(int z=419;z<=421;z++) for(int i=0;i<3;i++) {
			c.box(348+i,-11,z,348+i,2+i,z,Blocks.DARK_OAK_WOOD);
			c.stair(348+i,3+i,z,Blocks.OAK_STAIRS,Direction.EAST);
		}
	}

	private static void pile(KingdomCanvas c,int x,int z) {
		c.box(x,-12,z,x,5,z,Blocks.OAK_LOG);
		c.put(x,2,z,Blocks.DARK_OAK_WOOD);
		c.put(x,4,z,Blocks.STRIPPED_SPRUCE_WOOD);
	}

	private static void lamp(KingdomCanvas c,int x,int z) {
		c.put(x,6,z,Blocks.OAK_LOG);
		c.put(x,7,z,Blocks.CHISELED_STONE_BRICKS);
		c.box(x,8,z,x,10,z,Blocks.MOSSY_COBBLESTONE_WALL);
		c.box(x,11,z-2,x,11,z,Blocks.SMOOTH_QUARTZ_SLAB);
		c.put(x,11,z-2,Blocks.SMOOTH_QUARTZ);
		c.state(x,10,z-2,Blocks.LANTERN.defaultBlockState()
				.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HANGING,true));
	}
}
