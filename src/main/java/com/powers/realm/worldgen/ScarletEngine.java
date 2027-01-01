package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** The first red sun, suspended between two gear trains below the tree line. */
final class ScarletEngine {
	private static final int[] SIGNS={-1,1};
	private static final Block CASING=Blocks.POLISHED_BLACKSTONE, RIB=Blocks.DEEPSLATE_TILES;
	private static final Block RUBY=Blocks.STAINED_GLASS.red(), HOT=Blocks.OCHRE_FROGLIGHT;
	private static final Block PLATE=Blocks.POLISHED_ANDESITE, PALE=Blocks.IRON_BLOCK;

	private ScarletEngine() {}

	static void paint(KingdomCanvas c) {
		if(!c.near(-55,-185,55,-40)) return;
		FurnaceLock.paint(c);
		c.state(3,16,-47,Blocks.POLISHED_BLACKSTONE_BUTTON.defaultBlockState()
				.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.SOUTH));
		if(!c.near(-55,-185,55,-75)) return;
		var p=new KingdomLot(c,0,-130,0);
		drum(c,p);
		SunGears.paint(c);
		if(p.near(-24,-24,24,24)) sun(c,p);
		if(p.near(-17,30,17,55)) gallery(p);
	}

	private static void drum(KingdomCanvas c,KingdomLot p) {
		// The roof iris and the drain below share a spindle but different radii.
		for(int x=Math.max(c.minX,-55);x<=Math.min(c.minX+15,55);x++)
			for(int z=Math.max(c.minZ+130,-55);z<=Math.min(c.minZ+145,55);z++) {
				int r=(int)Math.round(Math.hypot(x,z));
				int rim=Math.max(Math.max(Math.abs(x),Math.abs(z)),Math.abs(x)+Math.abs(z)-36);
				if(rim>55) continue;
				if(rim>=54) {
					p.box(x,-29,z,x,57,z,CASING);
					p.box(x,32,z,x,46,z,Blocks.QUARTZ_BRICKS);
					for(int y:new int[]{-15,0,28,47}) {
						p.put(x,y,z,Blocks.RED_NETHER_BRICKS);
						p.put(x,y+1,z,Blocks.REDSTONE_BLOCK);
					}
				} else {
					int base=-29+Math.max(0,(r-21)/3);
					int top=57-Math.min(8,Math.abs(r-17)/3);
					p.put(x,base,z,r==17||r==20?HOT:r<16?Blocks.BLACKSTONE:RIB);
					p.box(x,top,z,x,58,z,r==18||r==19?HOT:r==15||r==22?PALE:RIB);
					if(r>=25 && r<=30 && (Math.abs(x)<2 || Math.abs(z)<2))
						p.put(x,top-1,z,Blocks.OCHRE_FROGLIGHT);
				}
			}
		for(int turn=0;turn<4;turn++) {
			var side=p.at(0,0,turn);
			if(!side.near(-39,46,39,55)) continue;
			for(int u=-32;u<=32;u+=16) {
				if(u==0 && turn==0) continue;
				side.box(u-2,-23,51,u+2,49,54,Blocks.DEEPSLATE_BRICKS);
				side.box(u-1,-17,50,u+1,46,51,CASING);
				side.box(u,-16,50,u,46,50,Blocks.POLISHED_BASALT);
				for(int h=-12;h<=44;h+=14) {
					side.box(u-2,h,49,u+2,h+1,52,PLATE);
					side.put(u,h,49,HOT);
					side.put(u,h+1,49,RUBY);
					side.line(u,h+2,51,u,h+6,47,RIB);
				}
			}
			for(int y:new int[]{-10,26}) {
				side.box(-36,y,50,36,y+1,53,RIB);
				side.box(-36,y+2,50,36,y+2,50,Blocks.COPPER_GRATE.waxed().exposed());
			}
		}
	}

	private static void sun(KingdomCanvas c,KingdomLot p) {
		for(int x=Math.max(-18,c.minX);x<=Math.min(18,c.minX+15);x++)
			for(int z=Math.max(-18,c.minZ+130);z<=Math.min(18,c.minZ+145);z++) {
				int span=18*18-x*x-z*z;
				if(span<0) continue;
				int high=(int)Math.sqrt(span);
				for(int dy=-high;dy<=high;dy++) {
					int r=x*x+dy*dy+z*z;
					if(r>=286) p.put(x,17+dy,z,RUBY);
					else if(r<=46) p.put(x,17+dy,z,Math.abs(x)+Math.abs(dy)+Math.abs(z)<9?Blocks.SEA_LANTERN:Blocks.SHROOMLIGHT);
					else if(r>=177 && r<=205 && (x==0||z==0||dy==0))
						p.put(x,17+dy,z,Blocks.STAINED_GLASS.orange());
				}
			}
		for(int turn=0;turn<4;turn++) {
			var face=p.at(0,0,turn);
			face.box(-1,16,13,1,18,14,HOT);
			for(int s:SIGNS) {
				face.box(s*9-1,16,10,s*9+1,18,11,HOT);
				face.box(-1,16+s*9,10,1,18+s*9,11,HOT);
				face.box(0,17,7,0,17,13,Blocks.REDSTONE_BLOCK);
				face.put(s,17,15,HOT);
				face.put(0,17+s,15,HOT);
			}
			face.put(0,17,15,Blocks.SEA_LANTERN);
		}
		for(int s:SIGNS) {
			// A broken hoop leaves room for the two shafts and a view of the fire.
			for(int h=-16;h<=16;h++) {
				int u=(int)Math.round(Math.sqrt(441-h*h));
				p.box(s*u-1,h+17,-4,s*u+1,h+17,5,CASING);
				p.put(s*u,h+17,6,HOT);
				p.put(s*u-s,h+17,5,PALE);
				if(h%4==0) p.box(s*u-1,h+17,-3,s*u+1,h+17,3,Blocks.POLISHED_BASALT);
			}
			p.box(18*s,15,-2,24*s,19,2,Blocks.IRON_BLOCK);
			p.box(19*s,16,-3,24*s,18,3,Blocks.CHISELED_DEEPSLATE);
		}
		for(int dy=18;dy<=44;dy++) for(int sign:SIGNS) {
			int h=17+dy*sign;
			if(h>53) continue;
			int size=dy>=31?6:dy%7==0?5:3;
			p.box(-size,h,-size,size,h,size,RIB);
			p.put(0,h,size,dy%7==0?HOT:Blocks.REDSTONE_BLOCK);
			for(int side:SIGNS) {
				p.put(side*size,h,size,PLATE);
				p.put(side*size,h,0,Blocks.REDSTONE_BLOCK);
			}
		}
	}

	private static void gallery(KingdomLot p) {
		p.box(-4,13,51,4,21,55,CASING);
		p.box(-2,14,50,2,19,55,PALE);
		p.box(-1,15,49,1,18,55,Blocks.AIR);
		p.box(-4,14,45,4,14,54,PLATE);
		p.box(-13,12,33,13,13,50,RIB);
		p.box(-13,14,33,13,14,50,CASING);
		p.box(-12,14,34,12,14,34,Blocks.REDSTONE_BLOCK);
		p.box(-13,15,33,13,15,33,Blocks.TINTED_GLASS);
		for(int s:SIGNS) {
			p.box(13*s,15,34,13*s,15,50,Blocks.TINTED_GLASS);
			p.box(12*s,14,35,12*s,14,49,Blocks.REDSTONE_BLOCK);
			p.box(5*s,15,50,13*s,15,50,Blocks.TINTED_GLASS);
			p.box(3*s,15,51,3*s,15,53,Blocks.IRON_BARS);
			for(int z:new int[]{34,47}) {
				p.box(10*s,-22,z-1,12*s,11,z+1,Blocks.DEEPSLATE_BRICKS);
				p.box(10*s,-22,z-2,12*s,10,z-2,PLATE);
				p.box(11*s,-22,z-2,11*s,10,z-2,HOT);
			}
			for(int i=0;i<5;i++) {
				p.box(s*(3+i),14,51,s*(3+i),20-i,51,PALE);
				p.put(s*(3+i),21-i,51,PLATE);
			}
		}
		// From the bridge the observer sees the full sun. Turn left for the switches.
		p.box(-13,14,37,-11,19,47,PLATE);
		p.box(-12,15,38,-11,18,46,CASING);
		p.box(-10,15,38,-10,15,46,PLATE);
		p.box(-10,19,38,-10,19,46,Blocks.SMOOTH_STONE_SLAB);
		for(int s:SIGNS) {
			int z=42+s*2;
			p.put(-11,16,z,Blocks.CHISELED_COPPER.waxed().exposed());
			p.put(-11,17,z,Blocks.REDSTONE_LAMP);
			p.state(-10,16,z,Blocks.POLISHED_BLACKSTONE_BUTTON.defaultBlockState()
					.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.EAST));
			p.box(-10,16,z+s*2,-10,18,z+s*2,Blocks.SMOOTH_STONE);
			p.put(-9,14,z,s<0?Blocks.CHISELED_COPPER.waxed().exposed():Blocks.CRACKED_DEEPSLATE_TILES);
		}
		p.put(-11,17,42,Blocks.COPPER_GRATE.waxed().exposed());
		p.put(-12,17,42,HOT);
		// The inspection bench receives spare charge from the eastern bus.
		p.box(9,15,39,12,15,45,PLATE);
		p.box(11,16,40,11,17,44,RIB);
		p.put(10,16,42,Blocks.LODESTONE);
		for(int s:SIGNS) {
			p.put(10,16,42+2*s,Blocks.IRON_BLOCK);
			p.put(10,17,42+2*s,Blocks.LIGHTNING_ROD.waxed().unaffected());
			p.put(11,17,42+s,HOT);
		}
	}
}
