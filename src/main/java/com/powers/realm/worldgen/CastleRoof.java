package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Roofs laid out from the truss heights. Each valley ends where the two roof planes meet. */
final class CastleRoof extends CastleStone {
	private final int ridge, pitch;
	private final Block tiles, trim, frame, infill;

	private CastleRoof(KingdomCanvas c,int ridge,int pitch,Block tiles,Block trim,Block frame,Block infill) {
		super(c);
		this.ridge=ridge;
		this.pitch=pitch;
		this.tiles=tiles;
		this.trim=trim;
		this.frame=frame;
		this.infill=infill;
	}

	static void fit(KingdomCanvas c) {
		if (!c.near(-46,-65,46,26)) return;
		switch (c.index) {
			case 0 -> new CastleRoof(c,62,2,Blocks.DYED_TERRACOTTA.red(),Blocks.RED_NETHER_BRICKS,OAK,PALE).build();
			case 2 -> new CastleRoof(c,82,3,Blocks.DYED_TERRACOTTA.yellow(),Blocks.CUT_SANDSTONE,
					Blocks.POLISHED_ANDESITE,STONE).build();
			case 5 -> new CastleRoof(c,72,2,Blocks.DEEPSLATE_TILES,Blocks.POLISHED_BLACKSTONE_BRICKS,
					Blocks.TUFF_BRICKS,STONE).build();
			case 6 -> new CastleRoof(c,56,2,Blocks.DARK_OAK_PLANKS,Blocks.CHERRY_PLANKS,
					OAK,Blocks.STRIPPED_SPRUCE_WOOD).build();
		}
	}

	@Override void build() {
		switch (c.index) {
			case 0 -> {
				gable(-32,-25,10,54);
				gable(31,-34,5,45);
				gable(31,-11,5,45);
				stack(10,-22,17);
				stack(13,-19,17);
				stack(-16,3,14);
			}
			case 2 -> {
				gable(-34,-24,14,77);
				gable(34,-24,14,77);
				gable(26,-48,5,59);
				gable(-26,-48,5,59);
				lantern(-24,6,21);
				for (int z : new int[]{-54,-43,-5,8}) pin(0,z);
			}
			case 5 -> {
				gable(35,-32,9,63);
				gable(-35,-36,6,55);
				gable(-35,-12,6,55);
				for (int z=-46;z<19;z+=13) pin(0,z);
				lantern(-8,4,16);
				stack(22,3,16);
				drifts();
			}
			case 6 -> {
				gable(-32,-24,10,51);
				gable(30,-35,5,41);
				gable(30,-14,5,41);
				gable(-26,7,4,44);
				lantern(-24,5,13);
				stack(14,6,16);
				stack(17,7,17);
				stack(-12,-40,11);
			}
		}
	}

	private int height(int x) { return ridge - Math.abs(x)*pitch/2; }

	private void gable(int end,int z,int w,int apex) {
		int s=Integer.signum(end), base=height(end);
		if (!c.near(Math.min(0,end)-3,z-w-1,Math.max(0,end)+3,z+w+1)) return;
		for (int j=-w;j<=w;j++) {
			int a=Math.abs(j), v=z+j;
			int top=apex-a*pitch/2;
			int meet=(ridge-top)*2/pitch;
			if (top<=base || meet>=Math.abs(end)) continue;
			// A timber flashing along each valley, a thick bargeboard and a narrow projecting drip edge.
			c.box(s*meet,top,v,end+s,top+1,v,tiles);
			c.box(s*meet,top+1,v,s*(meet+1),top+2,v,frame);
			c.box(end,top-1,v,end+s,top+1,v,frame);
			c.box(end+2*s,top,v,end+2*s,top+1,v,trim);
			if (a%4==0) c.state(end+s,top-2,v,Blocks.LANTERN.defaultBlockState()
					.setValue(BlockStateProperties.HANGING,true));
			if (a>=w-1) {
				for (int u=meet;u<=Math.abs(end);u++) c.box(s*u,height(u),v,s*u,top,v,frame);
			} else {
				c.box(end,base,v,end,top-2,v,a%5==0 ? frame : infill);
				int bottom=base+4;
				int tip=top-5;
				if (tip>=bottom && a>0 && a<w-2 && a%5!=0) {
					c.box(end,bottom,v,end,tip,v,c.glass);
					c.put(end-s,bottom+1,v,c.lamp);
					if (c.index==2) c.put(end,tip-2,v,Blocks.STAINED_GLASS.orange());
				}
			}
		}
		for (int k : SIDES) {
			c.box(end,base+2,z+k*(w-2),end+2*s,base+2,z,frame);
			c.box(end+s,base+3,z+k*(w-2),end+s,base+3,z,trim);
			c.box(end+s,base+1,z+k*(w-3),end+s,base+1,z+k*(w-3),frame);
		}
		c.box(end+s,base+1,z,end+s,apex+3,z,frame);
		c.put(end+s,apex+4,z,c.lamp);
		c.put(end+s,apex+5,z,Blocks.END_ROD);
	}

	private void lantern(int z,int r,int rise) {
		int deck=ridge+3;
		course(0,deck,z,0,r+2,frame);
		for (int j=-r;j<=r;j++) for (int i=-r;i<=r;i++) {
			int a=i*i+j*j;
			if (a>r*r+r || a<r*r-r) continue;
			Block mullion=i==0 || j==0 || Math.abs(Math.abs(i)-Math.abs(j))<2 ? frame : c.glass;
			c.box(i,height(i),z+j,i,deck,z+j,infill);
			c.box(i,deck+1,z+j,i,deck+9,z+j,mullion);
		}
		c.box(0,deck+4,z,0,deck+9,z,Blocks.IRON_CHAIN);
		course(0,deck+3,z,0,2,c.lamp);
		course(0,deck+9,z,0,r+1,frame);
		course(0,deck+10,z,0,r+2,trim);
		spire(0,deck+11,z,r+1,rise,tiles);
		finial(0,deck+11+rise,z,5);
	}

	private void stack(int x,int z,int h) {
		int top=height(x)+h;
		Block masonry=c.index==5 ? Blocks.TUFF_BRICKS : Blocks.BRICKS;
		c.box(x-1,height(x)-3,z-1,x+1,top,z+1,masonry);
		for (int y=top-4;y<=top;y+=4) c.box(x-1,y,z-1,x+1,y,z+1,frame);
		c.put(x,top,z,Blocks.BLACKSTONE);
		for (int s : SIDES) {
			c.stair(x+s,top+1,z,Blocks.BRICK_STAIRS,s>0 ? Direction.WEST : Direction.EAST);
			c.put(x,top+1,z+s,Blocks.BRICK_SLAB);
		}
	}

	private void pin(int x,int z) {
		c.box(x,ridge+1,z,x,ridge+7,z,frame);
		c.box(x-1,ridge+5,z,x+1,ridge+5,z,trim);
		c.put(x,ridge+7,z,c.lamp);
		c.put(x,ridge+8,z,Blocks.END_ROD);
	}

	private void drifts() {
		// Snow catches on the windward eaves. Keep it off the windows and out of the valleys.
		for (int z=Math.max(-49,c.minZ);z<=Math.min(19,c.minZ+15);z++) {
			for (int x=Math.max(-40,c.minX);x<=Math.min(40,c.minX+15);x++) {
				if (x<0 && (Math.abs(z+36)<8 || Math.abs(z+12)<8) || x>=0 && Math.abs(z+32)<11) continue;
				if (Math.floorMod(z+50,12)==0 || Math.abs(x)<9 || Math.abs(z-3)<3 && x>0) continue;
				if (RealmLandscape.noise(x,z,7)>.15 || Math.abs(x)>37) c.put(x,height(x)+2,z,Blocks.SNOW);
			}
		}
	}
}
