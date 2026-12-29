package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.powers.realm.worldgen.RealmLandscape.noise;

/** A thawed lane between ice shelves. The seven low markers look towards an eighth, empty berth. */
final class OrchidSound {
	private OrchidSound() {}

	static void paint(KingdomCanvas c) {
		if(!c.near(-32,-20,32,20)) return;
		for(int x=c.minX;x<c.minX+16;x++) for(int z=c.minZ;z<c.minZ+16;z++) {
			if(Math.abs(x)>30 || Math.abs(z)>19 || Math.abs(x)+Math.abs(z)>43) continue;
			double bay=Math.hypot(x*.76,z+1);
			double shelf=bay+noise(x,z,7)*3+noise(x,z,3)*.8;
			if(shelf<15) {
				int deep=2+(int)((15-shelf)*.29);
				c.put(x,-deep,z,Blocks.BLUE_ICE);
				c.box(x,1-deep,z,x,-1,z,Blocks.WATER);
				double floe=noise(x+13,z,5)+.1*noise(x,z,2);
				c.put(x,0,z,floe>.21 ? Blocks.PACKED_ICE : Blocks.WATER);
				if(floe>.46) c.put(x,1,z,Blocks.SNOW_BLOCK);
			} else if (z<=13 || Math.abs(x)>6) {
				double margin=Math.min(Math.min(30-Math.abs(x),19-Math.abs(z)),43-Math.abs(x)-Math.abs(z));
				double fade=Math.clamp((margin+noise(x,z,4)*2)/6.,0,1);
				int h=(int)Math.clamp(fade*((shelf-15)*.48+noise(x,z,5)*2.3),0,5);
				if (fade<.19 && shelf>18) continue;
				c.box(x,0,z,x,h,z,Blocks.SNOW_BLOCK);
				if(h>=2) c.put(x,h-1,z,Blocks.PACKED_ICE);
				c.state(x,h+1,z,Blocks.SNOW.defaultBlockState().setValue(BlockStateProperties.LAYERS,
						1+(int)(fade*(RealmLandscape.hash(x,z)%5))));
			}
		}
		// A high split spine of old ice, deeply blue where the snow has sheared off.
		ice(c,-22,-6,6,21);
		ice(c,-17,-12,4,14);
		ice(c,-24,1,3,12);
		ice(c,17,-14,5,18);
		ice(c,22,-10,4,10);
		ice(c,25,-6,3,8);
		for(int z=1;z<=20;z++) {
			int w=z<7?5:z<11?3:2;
			c.box(-w,0,z,w,0,z,z%5==2 ? Blocks.STRIPPED_SPRUCE_WOOD : Blocks.SPRUCE_PLANKS);
			c.box(-w,1,z,w,5,z,Blocks.AIR);
			if(z%5==2 || z==10 || z==6) for(int s:new int[]{-1,1}) {
				int x=(w+1)*s;
				c.box(x,-6,z,x,1,z,Blocks.SPRUCE_LOG);
				c.put(x,2,z,z==7 || z==17 ? Blocks.LANTERN : Blocks.SPRUCE_SLAB);
			}
		}
		for(int x=-10;x<=10;x++) for(int z=-9;z<=1;z++) {
			int edge=Math.max(Math.abs(x)-7,0)+Math.max(Math.abs(z+4)-3,0);
			if(edge>3) continue;
			c.box(x,-6,z,x,-1,z,Blocks.DARK_PRISMARINE);
			c.put(x,0,z,edge==3 ? Blocks.PRISMARINE_BRICKS : Blocks.SNOW_BLOCK);
			c.box(x,1,z,x,3,z,Blocks.AIR);
		}
		for(int x:new int[]{-8,-6,-4,4,6,8}) marker(c,x,-3);
		marker(c,-2,-6);
		c.box(1,0,-7,3,0,-5,Blocks.BLUE_ICE);
		c.put(2,0,-6,Blocks.SEA_LANTERN);
		c.put(2,1,-6,Blocks.STAINED_GLASS.lightBlue());
		// The thaw leaves just enough ground for real flowers.
		for(int x:new int[]{-7,-3,3,7}) {
			c.put(x,0,0,Blocks.GRASS_BLOCK);
			c.put(x,1,0,Blocks.BLUE_ORCHID);
		}
		arch(c);
	}

	private static void marker(KingdomCanvas c,int x,int z) {
		c.put(x,0,z,Blocks.GRASS_BLOCK);
		c.put(x,1,z,Blocks.BLUE_ORCHID);
		c.put(x,1,z-1,Blocks.CHISELED_QUARTZ_BLOCK);
		c.put(x,2,z-1,Blocks.QUARTZ_SLAB);
	}

	private static void ice(KingdomCanvas c,int x,int z,int base,int height) {
		if(!c.near(x-base-3,z-base,x+base+3,z+base)) return;
		for(int y=1;y<=height;y++) {
			int radius=(int)Math.floor(base*Math.sqrt(1-y/(double)height));
			for(int u=-radius;u<=radius;u++) for(int v=-radius;v<=radius;v++) {
				if(Math.abs(u)+Math.abs(v)>radius*1.4) continue;
				int dx=x+u+(x>0?1:-1)*(y/8);
				boolean cut=(u==1 || u==-2) && y<height-4;
				c.put(dx,y,z+v,cut ? Blocks.BLUE_ICE : Blocks.PACKED_ICE);
				c.put(dx,y+1,z+v,Blocks.SNOW_BLOCK);
			}
		}
	}

	private static void arch(KingdomCanvas c) {
		// Open belfry, dark ribs and a swept copper roof. Keep the water visible on both sides.
		var roof=Blocks.CUT_COPPER_STAIRS.waxed().weathered();
		for(int s:new int[]{-1,1}) {
			for(int z:new int[]{1,6}) {
				c.box(4*s,1,z-1,6*s,2,z+1,Blocks.PRISMARINE_BRICKS);
				c.box(5*s,3,z,5*s,12,z,Blocks.STRIPPED_DARK_OAK_LOG);
				c.box(4*s,3,z,4*s,8,z,Blocks.QUARTZ_PILLAR);
				c.line(4*s,8,z,s,11,z,Blocks.DARK_PRISMARINE);
				c.line(5*s,8,z,7*s,10,z,Blocks.STRIPPED_DARK_OAK_WOOD);
				c.put(5*s,3,z+1,Blocks.LANTERN);
			}
			c.box(5*s,10,-1,5*s,10,8,Blocks.DARK_OAK_WOOD);
			for(int u=1;u<=8;u++) {
				int y=11+Math.max(0,7-u)+Math.max(0,4-u);
				for(int z=-1;z<=8;z++) {
					int lift=z==-1 || z==8 ? 1:0;
					c.box(u*s,y-1,z,u*s,y+lift,z,lift>0 ? Blocks.DARK_PRISMARINE : Blocks.CUT_COPPER.waxed().oxidized());
					c.stair(u*s,y+lift+1,z,roof,s>0?Direction.WEST:Direction.EAST);
				}
			}
		}
		for(int z:new int[]{1,6}) {
			c.box(-5,11,z,5,11,z,Blocks.STRIPPED_DARK_OAK_WOOD);
			c.box(0,12,z,0,19,z,Blocks.DARK_PRISMARINE);
			c.line(-4,12,z,0,16,z,Blocks.QUARTZ_BRICKS);
			c.line(4,12,z,0,16,z,Blocks.QUARTZ_BRICKS);
			c.put(0,15,z+1,Blocks.SEA_LANTERN);
		}
		c.box(0,19,-1,0,21,8,Blocks.DARK_PRISMARINE);
		c.box(0,20,-2,0,20,9,Blocks.QUARTZ_BRICKS);
		c.box(0,11,1,0,11,6,Blocks.DARK_OAK_WOOD);
		c.box(0,8,3,0,10,3,Blocks.IRON_CHAIN);
		c.box(-1,6,2,1,7,4,Blocks.GOLD_BLOCK);
		c.box(0,6,1,0,7,1,Blocks.COPPER_GRATE.waxed().exposed());
		for(int side:new int[]{-1,1}) {
			c.box(2*side,6,2,2*side,6,4,Blocks.CUT_COPPER.waxed().exposed());
			c.put(side,8,3,Blocks.CUT_COPPER_SLAB.waxed().exposed());
			// Two small working bells let the keeper answer from either side of the pier.
			c.put(4*side,1,9,Blocks.DARK_OAK_LOG);
			c.put(4*side,2,9,Blocks.BELL);
			c.put(4*side,0,9,Blocks.DARK_OAK_LOG);
			c.box(4*side,-5,9,4*side,-1,9,Blocks.DARK_OAK_LOG);
		}
		for(int x=-2;x<=2;x++) for(int z=1;z<=5;z++) {
			int r=x*x+(z-3)*(z-3);
			if(r<8) c.put(x,5,z,r<=2 ? Blocks.GOLD_BLOCK:Blocks.CUT_COPPER.waxed().exposed());
			if(r>2 && r<8) c.state(x,4,z,Blocks.CUT_COPPER_SLAB.waxed().exposed().defaultBlockState()
					.setValue(BlockStateProperties.SLAB_TYPE,net.minecraft.world.level.block.state.properties.SlabType.TOP));
		}
		c.put(0,4,3,Blocks.GOLD_BLOCK);
	}
}
