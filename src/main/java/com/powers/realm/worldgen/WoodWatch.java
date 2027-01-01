package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Four stations overlooking Scarlet Wood. Each lever drives its own lamp. */
public enum WoodWatch {
	ROOK(-55,94,-68,26), SURVEY(60,95,-66,30),
	TARN(57,82,79,22), MILL(-39,89,88,24);

	final int x,y,z,deck;
	public final BlockPos lever;

	WoodWatch(int x,int y,int z,int height) {
		this.x=x;
		this.y=y;
		this.z=z;
		this.deck=y+height;
		lever=ScarletWood.CENTRE.offset(x,deck+2-ScarletWood.CENTRE.getY(),z);
	}

	private static final WoodWatch[] POSTS=values();

	static double contour(int x,int z,double ground) {
		if (z> -26 && z<40 || x< -80 || x>85) return ground;
		for(var post:POSTS) {
			int d=Math.max(Math.abs(x-post.x),Math.abs(z-post.z));
			int along=post.approach(z);
			if(d<24) ground=post.y+(ground-post.y)*UnionCity.ease((d-10)/14.);
			if(along>=10 && along<=38 && Math.abs(x-post.x)<12) {
				double delta=(post==MILL?0:post==TARN?1:post==SURVEY?-9:-8);
				double path=post.y+delta*UnionCity.ease((along-10)/22.);
				double weight=UnionCity.ease((10-Math.abs(x-post.track(along)))/7.)
						*UnionCity.ease((34-along)/7.);
				return ground+(path-ground)*weight;
			}
			if (d<24) return ground;
		}
		return ground;
	}

	private int approach(int v) {
		return (v-z)*(z<0?1:-1);
	}

	private int track(int distance) {
		return x+(int)Math.round(2*Math.sin(Math.max(0,distance-12)*.21));
	}

	static boolean clearing(int x,int z) {
		for(var post:POSTS)
			if(Math.abs(x-post.x)<=16 && Math.abs(z-post.z)<=16 || Math.abs(x-post.x)<=8 && post.approach(z)>0 && post.approach(z)<40) return true;
		return false;
	}

	static void build(KingdomCanvas c) {
		for(var post:POSTS) post.paint(c);
	}

	// Moss and field walls collect on the down-slope edge. The red flowers
	// break at the path so the entrance is legible from below the canopy.
	private void verge(KingdomCanvas c) {
		int sign=z<0?1:-1;
		for(int a=-14;a<=14;a++) for(int b=-14;b<=15;b++) {
			int u=x+a,v=z+b*sign;
			if(!c.near(u,v,u,v) || Math.abs(a)<5 && b>0) continue;
			double radius=Math.hypot(a,b);
			if(radius<9 || radius>15) continue;
			int h=ScarletWood.grade(u,v);
			if(h<79) continue;
			double patch=RealmLandscape.noise(u-67,v,4);
			int seed=RealmLandscape.hash(u,v);
			if(b>6 && b<12 && Math.abs(a)==6 || b==11 && Math.abs(a)>6 && Math.abs(a)<=10) {
				c.put(u,h,v,Blocks.TUFF_BRICKS);
				c.put(u,h+1,v,seed%4==0?Blocks.MOSSY_STONE_BRICKS:Blocks.STONE_BRICKS);
				if(b==11 && Math.abs(a)==6) {
					c.put(u,h+2,v,Blocks.CHISELED_STONE_BRICKS);
					c.put(u,h+3,v,Blocks.LANTERN);
				} else c.put(u,h+2,v,Blocks.STONE_BRICK_SLAB);
			} else if(patch>.22) {
				c.put(u,h,v,Blocks.MOSS_BLOCK);
				c.put(u,h+1,v,seed%5==0?Blocks.POPPY:Blocks.OAK_LEAVES);
				if(patch>.52 && seed%4!=1) c.put(u,h+2,v,Blocks.OAK_LEAVES);
			} else if(patch<-.28 && seed%3!=1) {
				c.put(u,h+1,v,seed%6==0?Blocks.FERN:Blocks.POPPY);
			}
		}
	}

	private void paint(KingdomCanvas c) {
		if(c.near(x-9,z-36,x+9,z+36)) {
			for(int i=11;i<=32;i++) {
				int v=z+(z<0?i:-i);
				for(int a=-6;a<=6;a++) {
					int u=track(i)+a;
					if(!c.near(u,v,u,v)) continue;
					int h=ScarletWood.grade(u,v),seed=RealmLandscape.hash(u,v);
					if(h<79) continue;
					if(Math.abs(a)<=1 || Math.abs(a)==2 && seed%3!=0) {
						c.put(u,h+1,v,Blocks.AIR);
						c.put(u,h,v,i<16?Blocks.POLISHED_ANDESITE:seed%5==0?Blocks.GRAVEL:Blocks.PACKED_MUD);
						if(i>12 && h<ScarletWood.grade(u,v+(z<0?-1:1)))
							c.stair(u,h,v,Blocks.STONE_BRICK_STAIRS,z<0?Direction.NORTH:Direction.SOUTH);
					} else if(i<20 && Math.abs(a)>=4 && z<0) {
						c.put(u,h,v,seed%5==0?Blocks.REDSTONE_ORE:Blocks.ANDESITE);
						c.put(u,h+1,v,Blocks.AIR);
					} else if(seed%4==0) c.put(u,h+1,v,Blocks.POPPY);
				}
			}
		}
		if(c.near(x-15,z-16,x+15,z+16)) verge(c);
		if(!c.near(x-12,z-12,x+12,z+12)) return;
		switch(this) {
			case ROOK -> RookWatch.build(c,x,y,z);
			case SURVEY -> SurveyWatch.build(c,x,y,z);
			case TARN -> TarnWatch.build(c,x,y,z);
			case MILL -> MillWatch.build(c,x,y,z);
		}
		// The far edge carries the receiver. Keep the two aisles open.
		int back=z+(z<0?-2:2);
		for(int i=-1;i<=1;i++) {
			c.put(x+i,deck+1,back,Blocks.POLISHED_ANDESITE);
			c.put(x+i,deck+2,back,i==0?Blocks.LODESTONE:Blocks.CHISELED_COPPER.waxed().exposed());
			c.put(x+i,deck+3,back,Blocks.SMOOTH_STONE_SLAB);
		}
		c.box(x,deck+3,back,x,deck+5,back,Blocks.IRON_BARS);
		c.put(x,deck+6,back,Blocks.REDSTONE_BLOCK);
		c.put(x,deck+7,back,Blocks.LIGHTNING_ROD.waxed().unaffected());
		for(int i:new int[]{-1,1}) {
			c.state(x+i,deck+6,back,Blocks.REDSTONE_LAMP.defaultBlockState().setValue(BlockStateProperties.LIT,true));
			c.put(x+i,deck+7,back,Blocks.STAINED_GLASS.red());
		}
		c.put(x,deck,z,Blocks.CHISELED_COPPER.waxed().exposed());
		c.put(x,deck+1,z,Blocks.REDSTONE_LAMP);
		c.state(x,deck+2,z,Blocks.LEVER.defaultBlockState()
				.setValue(BlockStateProperties.ATTACH_FACE,AttachFace.FLOOR)
				.setValue(BlockStateProperties.HORIZONTAL_FACING,z<0?Direction.SOUTH:Direction.NORTH));
	}
}
