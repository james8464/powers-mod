package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The eight ferry gates after the floor between them gave way. All bearings
 * match the living Hub. Only the southern bow still carries a keystone. */
public final class FallenCourt {
	public static final BlockPos RETURN=ScarBasin.CENTRE.offset(0,0,78);
	public static final BlockPos PLATFORM=ScarBasin.CENTRE.above(3);

	private FallenCourt() {}

	private static final Block[] BAND={Blocks.CONCRETE.red(),Blocks.CONCRETE.orange(),Blocks.CONCRETE.yellow(),
			Blocks.CONCRETE.lime(),Blocks.CONCRETE.lightBlue(),Blocks.CONCRETE.blue(),Blocks.CONCRETE.purple(),Blocks.QUARTZ_BRICKS};
	private static final Block[] GLASS={Blocks.STAINED_GLASS.red(),Blocks.STAINED_GLASS.orange(),Blocks.STAINED_GLASS.yellow(),
			Blocks.STAINED_GLASS.lime(),Blocks.STAINED_GLASS.lightBlue(),Blocks.STAINED_GLASS.blue(),Blocks.STAINED_GLASS.purple(),Blocks.GLASS};
	private static final Block BRASS=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block STUD=Blocks.CHISELED_COPPER.waxed().exposed();
	private static final Block ROUGH=Blocks.TUFF_BRICKS;
	private static final Block INK=Blocks.POLISHED_BLACKSTONE;
	private static final Block CHIP=Blocks.CRACKED_STONE_BRICKS;
	private static final Block SILL=Blocks.POLISHED_ANDESITE;
	private static final Block BEAM=Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block OLD=Blocks.MOSSY_COBBLESTONE;
	private static final Block LAMP=Blocks.OCHRE_FROGLIGHT;

	// Surveyed from the crown towards each heel. Each number is the highest
	// course left in that slice, including the spring, rib and broken buttress.
	private record Arch(int x,int z,int[] left,int[] right) {}
	private static final int[] SPRING={22,22,21,20,19,18,16,14};
	private static final int[] WHITE={27,26,25,24,23,21,19,18,21,23,18,12,5};
	private static final Arch[] ARCHES={
			new Arch(0,-84,   new int[]{0,0,0,0,0,0,0,5,8,10,6,3,1},
					new int[]{0,22,25,24,23,21,19,18,20,22,16,10,4}),
			new Arch(60,-60,  new int[]{0,0,0,21,22,21,19,18,18,15,13,7,3},
					new int[]{0,0,0,0,0,0,0,11,13,10,7,4,1}),
			new Arch(84,0,    new int[]{0,0,0,0,0,0,0,3,4,6,5,4,1},
					new int[]{0,0,0,0,0,0,15,16,19,15,12,5,2}),
			new Arch(60,60,   new int[]{0,0,0,0,0,17,18,17,14,15,10,5,4},
					new int[]{0,0,23,24,23,21,19,18,20,23,16,12,5}),
			new Arch(-60,60,  new int[]{0,0,0,0,0,0,0,8,12,17,16,13,6},
					new int[]{0,0,0,0,19,21,19,18,17,14,8,4,2}),
			new Arch(-84,0,   new int[]{0,0,0,0,0,0,14,18,20,23,18,7,3},
					new int[]{0,0,0,0,0,0,0,2,3,4,2,1,0}),
			new Arch(-60,-60, new int[]{23,26,25,24,23,21,19,18,20,22,17,11,4},
					new int[]{0,0,0,0,0,0,0,7,11,14,8,7,3}),
			new Arch(0,84,WHITE,WHITE)
	};

	static void paint(RealmLandscape land) {
		int x=land.minX-ScarBasin.CENTRE.getX(),z=land.minZ-ScarBasin.CENTRE.getZ();
		if (land.realm!=RealmAtlas.BETWEEN || x>98 || x+15< -98 || z>98 || z+15< -98) return;
		var c=new KingdomCanvas(5,x,z,(u,h,v,state)->land.state(u+ScarBasin.CENTRE.getX(),
				h+ScarBasin.CENTRE.getY(),v+ScarBasin.CENTRE.getZ(),state));
		FallenApron.paint(c);
		if (c.near(-5,-5,5,5)) dais(c);
		for (int hue=0;hue<ARCHES.length;hue++) {
			var a=ARCHES[hue];
			if (c.near(a.x-14,a.z-14,a.x+14,a.z+14)) {
				arch(c,a,hue);
				remains(c,hue);
			}
		}
		if (c.near(-12,76,12,89)) exit(c);
		BrokenCauseway.paint(c);
		FallenWatch.paint(c);
	}

	private static void dais(KingdomCanvas c) {
		for (int x=-5;x<=5;x++) for (int z=-5;z<=5;z++) {
			int r=Math.max(Math.abs(x),Math.abs(z));
			if (Math.abs(x)+Math.abs(z)>7 || r==5 && (z<0 || x>0)) continue;
			c.box(x,r<2?-2:r<4?-1:0,z,x,Math.max(0,4-Math.max(1,r)),z,Blocks.OBSIDIAN);
		}
	}

	private static void arch(KingdomCanvas c,Arch a,int hue) {
		// Sample in world columns so even the oblique arches have continuous
		// masonry. Positive depth faces the crater, negative depth the woods.
		int fx=-Integer.signum(a.x),fz=-Integer.signum(a.z);
		double scale=fx*fz==0?1:Math.sqrt(.5);
		for (int x=c.minX;x<=c.minX+15;x++) for (int z=c.minZ;z<=c.minZ+15;z++) {
			int dx=x-a.x,dz=z-a.z;
			if (dx*dx+dz*dz>196 || x==70 && Math.abs(z)<=1) continue;
			int u=(int)Math.round((dx*fz-dz*fx)*scale);
			int d=(int)Math.round((dx*fx+dz*fz)*scale);
			int b=Math.abs(u),r=Math.abs(d);
			if (b>13) continue;
			if (b<=3 || r<=5 && b<=12) {
				Block ground=b==3?BRASS:r<2 && b<8?INK:FallenApron.paver(x,z);
				if (hue!=7 && b<4 && d>=3 && d<=13)
					ground=inlay(ground,hue,u,d);
				c.put(x,0,z,ground);
			}
			if (b>=4 && r>=4 && x*x+z*z>=78*78 && rubble(c,x,z,u,d,hue)) continue;
			if (r>6) continue;
			int high=b==0?hue==7?28:0:(u<0?a.left:a.right)[b-1];
			if (b>=8) pier(c,x,z,b,d,hue,high);
			else {
				if (b>=5 && r<=3) {
					int h=Math.max(1,(b-5)*2+2-r);
					c.box(x,1,z,x,h,z,b==7?ROUGH:Blocks.STONE_BRICKS);
					c.put(x,h,z,r==2?BAND[hue]:r==3?Blocks.STONE_BRICK_SLAB:SILL);
				}
				if (high>0 && r<=2) bow(c,x,z,b,r,hue,high);
			}
		}
	}

	// The point of each compass is aimed into the crater. A different fault
	// cuts through each one, exposing the old bedding below its coloured rim.
	private static Block inlay(Block paving,int hue,int u,int d) {
		int k=Math.abs(u)+Math.abs(d-8);
		if (k>5 || k==5 && Math.abs(u)>1) return paving;
		boolean lost=switch(hue) {
			case 0 -> d-u>10;
			case 1 -> u>0 && d>=7;
			case 2 -> u+d<8;
			case 3 -> u<0 && d>=10;
			case 4 -> u-d< -11;
			case 5 -> u<0 && d<9;
			default -> u+2*d>21;
		};
		if (lost) return k<3?CHIP:paving;
		return switch(k) {
			case 0 -> STUD;
			case 1,4 -> INK;
			case 2 -> BAND[hue];
			case 3 -> u==0?BAND[hue]:Blocks.POLISHED_DIORITE;
			default -> BRASS;
		};
	}

	private static void bow(KingdomCanvas c,int x,int z,int b,int r,int hue,int high) {
		int first=SPRING[b];
		if (r==0) {
			c.box(x,first,z,x,high,z,ROUGH);
			c.put(x,first,z,INK);
			c.put(x,high,z,hue==7?SILL:CHIP);
		} else if (r==1) {
			c.box(x,first,z,x,high,z,BAND[hue]);
			c.put(x,high,z,hue==7?Blocks.SMOOTH_QUARTZ:Blocks.COBBLESTONE);
			if (high-first>=3) c.put(x,first+2,z,GLASS[hue]);
		} else if (high>first) {
			c.box(x,first+1,z,x,high,z,BAND[hue]);
			if (high-first>2) {
				c.put(x,high,z,SILL);
				c.put(x,first+2,z,b==5?STUD:GLASS[hue]);
			}
		}
	}

	private static void pier(KingdomCanvas c,int x,int z,int b,int d,int hue,int high) {
		int r=Math.abs(d);
		if (r>=3) {
			int foot=9-2*(r-3)-2*Math.abs(b-10);
			if (foot<1 || high<1) return;
			high=Math.min(foot,high);
			c.box(x,1,z,x,high,z,Math.abs(b-10)==1?Blocks.STONE_BRICKS:ROUGH);
			if (b==10 && high>3) c.put(x,3,z,BAND[hue]);
			c.put(x,high,z,r==3?SILL:Blocks.STONE_BRICK_SLAB);
			return;
		}
		if (b>=12) high-=r;
		if (high<1) return;
		Block rib=b==8?BAND[hue]:b==9?Blocks.STONE_BRICKS:b==10?SILL:ROUGH;
		c.box(x,1,z,x,high,z,rib);
		if (b==8 && r==0) c.box(x,1,z,x,Math.min(13,high),z,INK);
		if (b==9 && r==2 && high>=10) {
			c.box(x,4,z,x,high-3,z,BAND[hue]);
			c.put(x,5,z,BRASS);
			c.put(x,high-4,z,STUD);
		}
		if (b==10 && high>=12) {
			c.put(x,10,z,r==0 && (hue==7 || hue==5)?LAMP:r==2?STUD:GLASS[hue]);
			c.put(x,11,z,BRASS);
			if (high>=17) c.box(x,12,z,x,high-2,z,r==0?ROUGH:GLASS[hue]);
			if (high>=20) c.put(x,high-1,z,BAND[hue]);
		}
		if (b==11 && high>=9) c.put(x,7,z,Blocks.CHISELED_STONE_BRICKS);
		if (high>4 && b!=8) c.put(x,2,z,Blocks.POLISHED_TUFF);
		if (hue!=7) c.put(x,high,z,r==1?CHIP:b>10?OLD:Blocks.COBBLESTONE_SLAB);
	}

	// Pieces of the lens and its coloured binding lie in different places at
	// each ferry. Leave the central path open even beside a fallen lintel.
	private static boolean rubble(KingdomCanvas c,int x,int z,int u,int d,int hue) {
		int a=Math.abs(u);
		boolean fallen=switch (hue) {
			case 0 -> u<0 && d>=4 && a+d>=10 && a+d<=14;
			case 1 -> u>=4 && u<=11 && d<=-4 && d>=-6;
			case 2 -> u<0 && d<=-5 && d>=-10 && a>=5 && a<=8;
			case 3 -> u<0 && d<=-4 && a-d<=17;
			case 4 -> u<0 && d>3 && a<=10;
			case 5 -> u>0 && d<=-4 && a-d>=12 && a-d<=15;
			case 6 -> u>0 && d>3 && a>=5 && a<=8;
			default -> false;
		};
		if (!fallen) return false;
		int k=a+2*Math.abs(d);
		c.put(x,0,z,hue==3?Blocks.MOSS_BLOCK:OLD);
		c.put(x,1,z,switch (hue) {
			case 0,4 -> k%4==1?BAND[hue]:k%3==0?SILL:Blocks.COBBLESTONE_SLAB;
			case 1 -> d==-5?BEAM:a==8?BRASS:CHIP;
			case 2,5 -> k%3==1?GLASS[hue]:a==6?BAND[hue]:CHIP;
			case 3 -> k%5==0?BAND[hue]:Blocks.MOSS_BLOCK;
			default -> k%3==0?BRASS:Blocks.MOSSY_STONE_BRICK_SLAB;
		});
		if (hue==3 && a>=7 && d>=-7) {
			c.put(x,2,z,a==9?BEAM:Blocks.AZALEA_LEAVES);
			if (a==9 || a==10) c.put(x,3,z,Blocks.FLOWERING_AZALEA_LEAVES);
		}
		if (hue==1 && a==8) c.put(x,2,z,BRASS);
		if (hue==2 && d==-7) c.put(x,2,z,STUD);
		return true;
	}

	// Loose chains still hang from the sockets where the suspended lenses were
	// bolted in. Only one chain still carries a light.
	private static void remains(KingdomCanvas c,int hue) {
		switch (hue) {
			case 0 -> {
				c.box(3,14,-84,3,19,-84,Blocks.IRON_CHAIN);
				new KingdomLot(c,0,0,0).hanging(3,13,-84);
				c.box(6,14,-84,6,15,-84,Blocks.IRON_CHAIN);
			}
			case 1 -> {
				c.box(56,13,-64,56,15,-64,Blocks.IRON_CHAIN);
				c.put(56,12,-64,STUD);
			}
			case 3 -> {
				// The blown-out crown caught a clump of roots. The longest
				// runner has begun to trail back down the empty dial.
				c.box(56,15,64,56,16,64,Blocks.MOSS_BLOCK);
				c.box(56,15,63,57,15,64,Blocks.AZALEA_LEAVES);
				c.box(57,13,63,57,14,63,Blocks.AZALEA_LEAVES);
				c.put(57,12,63,Blocks.ROOTED_DIRT);
				c.put(57,14,62,Blocks.FLOWERING_AZALEA_LEAVES);
				c.put(57,11,63,Blocks.HANGING_ROOTS);
			}
			case 4 -> {
				c.box(-64,13,56,-64,15,56,Blocks.IRON_CHAIN);
				c.put(-64,12,56,BRASS);
				c.put(-64,11,56,GLASS[4]);
			}
			case 6 -> {
				c.box(-61,15,-59,-61,21,-59,Blocks.IRON_CHAIN);
				c.box(-63,16,-57,-63,18,-57,Blocks.IRON_CHAIN);
				c.put(-63,15,-57,STUD);
			}
		}
	}

	private static void exit(KingdomCanvas c) {
		c.box(-2,0,76,2,0,80,Blocks.SMOOTH_STONE);
		for (int s:new int[]{-1,1}) {
			c.put(s*2,0,76,BRASS);
			c.put(s*2,0,80,BRASS);
			c.put(s,0,78,Blocks.POLISHED_DIORITE);
			c.put(0,0,78+s,Blocks.POLISHED_DIORITE);
			var p=new KingdomLot(c,s*10,84,0);
			p.put(0,23,0,BRASS);
			p.box(0,24,0,0,25,0,Blocks.QUARTZ_PILLAR);
			p.put(0,26,0,Blocks.SMOOTH_QUARTZ_SLAB);
			for (int t:new int[]{-1,1}) {
				p.corbel(0,22,t,Blocks.QUARTZ_STAIRS,t<0?Direction.NORTH:Direction.SOUTH);
				p.put(0,23,t,Blocks.CHISELED_QUARTZ_BLOCK);
			}
		}
		// Double diamond set in the centre of the white archivolt.
		for (int x=-2;x<=2;x++) {
			int span=2-Math.abs(x);
			for (int h=26-span;h<=26+span;h++) {
				boolean rim=Math.abs(x)+Math.abs(h-26)==2;
				c.box(x,h,81,x,h,87,rim?BRASS:Blocks.SMOOTH_QUARTZ);
			}
		}
		c.put(0,26,81,Blocks.SEA_LANTERN);
		c.put(0,26,87,Blocks.SEA_LANTERN);
		c.put(0,0,78,Blocks.LODESTONE);
	}
}
