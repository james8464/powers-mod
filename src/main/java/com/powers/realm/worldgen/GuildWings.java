package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** An inhabited spur off the armoury, a copper exchange and a chapel. */
final class GuildWings extends CrownWing {
	private static final Block CRIMSON=Blocks.RED_NETHER_BRICKS;
	private static final Block PARCHMENT=Blocks.SMOOTH_SANDSTONE;

	GuildWings(KingdomCanvas c) { super(c); }

	@Override void build() {
		switch (c.index) {
			case 0 -> smithy();
			case 1 -> exchange();
			case 2 -> new MinstrelChapel(c).build();
		}
	}

	// Between the east tower and the old market stall. A much taller west gable carries
	// the smiths' mark. A pair of tall brick flues break the ridge.
	private void smithy() {
		if (!c.near(22,25,55,57)) return;
		c.box(36,0,33,48,0,52,Blocks.POLISHED_ANDESITE);
		c.box(37,1,34,47,23,51,AIR);
		c.box(37,11,34,47,11,51,Blocks.SPRUCE_PLANKS);
		c.box(36,1,33,48,23,33,Blocks.STONE_BRICKS);
		for (int x : new int[]{36,48}) {
			for (int z=33;z<=52;z++) {
				boolean timber=z==33 || z==39 || z==46 || z==52;
				c.box(x,1,z,x,10,z,timber?OAK:MORTAR);
				c.box(x,12,z,x,23,z,timber?OAK:ASH);
				if (!timber) {
					c.box(x,4,z,x,7,z,Blocks.IRON_BARS);
					c.box(x,15,z,x,20,z,Blocks.STAINED_GLASS.orange());
				}
				c.put(x,21,z,OAK);
			}
		}
		for (int i=-7;i<=7;i++) {
			int x=42+i, d=Math.abs(i);
			if (d<=6) {
				c.box(x,1,52,x,11,52,d<3?AIR:MORTAR);
				c.box(x,9-d/3,52,x,11,53,OAK);
				if (d>=3) {
					c.box(x,1,52,x,2,53,Blocks.POLISHED_TUFF);
					c.box(x,3,53,x,7,53,d==3 || d==6?PINE:Blocks.IRON_BARS);
				}
			}
			c.box(x,11,53,x,11,54,OAK);
			if (d%3==0) bracket(x,10,54,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
			c.box(x,12,53,x,22,54,d==7 || d==3 || d==0?OAK:IVORY);
			if (d!=0 && d!=3 && d!=7) {
				c.box(x,14,53,x,19,53,Blocks.STAINED_GLASS.orange());
				c.box(x,14,54,x,19,54,AIR);
				c.put(x,16,54,PINE);
				c.stair(x,13,55,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
			}
			c.box(x,21,54,x,22,55,OAK);
			if (d==3 || d==7) lamp(x,20,55,4);
		}
		gable(42,29,55,9,24,17);
		gable(30,30,48,7,23,11);
		// The loft sits above the existing stall. Keep the counter and lanes at street level.
		c.box(24,14,33,36,14,47,OAK);
		c.box(24,15,34,36,22,47,AIR);
		for (int x : new int[]{24,36}) {
			for (int z : new int[]{34,41,47}) {
				c.box(x,z==34?1:10,z,x,23,z,OAK);
				c.box(x,13,z-1,x,14,z+1,PINE);
			}
			c.box(x,22,33,x,23,47,OAK);
		}
		c.box(24,15,47,36,15,47,PINE);
		c.box(24,16,47,36,16,47,Blocks.DARK_OAK_FENCE);
		c.box(25,14,48,35,14,48,Blocks.SPRUCE_SLAB);
		for (int z : new int[]{37,44}) c.box(24,21,z,36,22,z,PINE);
		for (int x:new int[]{39,45}) {
			int top=x==39?50:45;
			c.box(x-1,6,34,x+1,top,36,Blocks.BRICKS);
			for (int h:new int[]{9,27,top-5,top-1}) c.box(x-2,h,33,x+2,h,37,CRIMSON);
			c.put(x,top,35,BLACK);
			c.box(x-1,top+1,34,x+1,top+1,36,Blocks.POLISHED_BLACKSTONE_SLAB);
		}
		for (int x : new int[]{39,45}) {
			c.box(x-1,1,42,x+1,1,44,Blocks.POLISHED_TUFF);
			c.box(x-1,1,44,x+1,1,44,PINE);
			c.put(x,1,43,OAK);
			c.put(x,2,43,Blocks.ANVIL);
			c.put(x,1,48,x==39?Blocks.SMITHING_TABLE:Blocks.CRAFTING_TABLE);
			c.put(x,1,49,PINE);
			c.put(x,2,49,Blocks.LANTERN);
		}
		smithingHearth();
		forgeFrame();
		counter(41,12,39,PINE,Blocks.FLETCHING_TABLE);
		for (int i=0;i<3;i++) for (int z=43;z<=45;z++) {
			if(i>0)c.box(39-i,12,z,39-i,11+i,z,PINE);
			c.stair(39-i,12+i,z,Blocks.SPRUCE_STAIRS,Direction.WEST);
		}
		c.box(36,14,43,36,14,45,Blocks.SPRUCE_PLANKS);
		c.box(37,15,43,37,17,45,AIR);
		counter(29,15,36,OAK,Blocks.CRAFTING_TABLE);
		c.box(40,28,56,44,29,56,Blocks.IRON_BLOCK);
		c.box(41,29,56,43,32,56,Blocks.IRON_BLOCK);
		c.box(38,32,56,46,33,56,Blocks.IRON_BLOCK);
		c.put(42,31,57,GOLD);
	}

	// The loft rests on three pegged frames. The two shorter braces leave space
	// for the ladder to turn behind the rack of stock at the right of the hearth.
	private void forgeFrame() {
		for (int z=34;z<52;z++) {
			for(int s:SIDES) {
				int x=42+s*4;
				c.put(x,10,z,PINE);
				c.put(x-s*2,10,z,OAK);
				c.put(x+s,10,z,Blocks.SPRUCE_SLAB);
				c.put(x,0,z,MORTAR);
				c.put(x+s,0,z,Blocks.POLISHED_TUFF);
				c.put(x-s,0,z,Blocks.STONE_BRICKS);
				c.put(x-s*3,0,z,Blocks.ANDESITE);
			}
			if(z<40 || z%4==0) c.put(42,0,z,z<40 ? Blocks.TUFF : MORTAR);
		}
		for (int z:new int[]{38,45,51}) {
			c.box(37,9,z,47,10,z,OAK);
			c.put(42,9,z,PINE);
			for (int s:SIDES) {
				int x=42+s*5;
				c.box(x,1,z,x,8,z,PINE);
				c.box(x,1,z,x,2,z,Blocks.POLISHED_TUFF);
				c.put(x,5,z,BLACK);
				c.put(x,8,z,OAK);
				brace(x,5,z,x-3*s,8,z,OAK);
				c.put(x-s*2,8,z,BRASS);
				bracket(x-s*3,7,z,Blocks.DARK_OAK_STAIRS,s>0?Direction.EAST:Direction.WEST);
			}
		}
		// A short travelling beam carries the pulley and a block hanging off-centre over
		// the west bench. The hooks stop above a player's head even beside the anvil.
		c.box(39,8,39,39,8,47,PINE);
		c.box(38,7,42,40,7,42,BLACK);
		c.box(39,6,42,39,7,42,BRASS);
		for (int x:new int[]{38,40}) c.box(x,5,42,x,6,42,Blocks.IRON_CHAIN);
		c.box(38,4,42,40,4,42,Blocks.POLISHED_BLACKSTONE_BRICKS);
		c.put(39,4,42,Blocks.RAW_IRON_BLOCK);
		lamp(44,8,45,3);
		lamp(41,8,51,2);
		c.box(46,1,41,47,8,41,OAK);
		c.box(46,1,41,47,2,41,MORTAR);
		for(int y:new int[]{3,6}) {
			c.box(46,y,42,47,y,42,Blocks.DARK_OAK_SLAB);
			c.box(46,y+1,41,47,y+1,41,BRASS);
		}
		ladder(46,40,0,11,OAK);
	}

	private void smithingHearth() {
		// Two recessed fireboxes, tied into the two chimneys. One deep bed of coals
		// is being worked, the second has cooled. The hot floor is behind the grate.
		c.box(38,1,34,46,4,36,Blocks.BRICKS);
		c.box(38,1,37,46,1,37,Blocks.POLISHED_BLACKSTONE_BRICKS);
		for (int x:new int[]{40,44}) {
			c.box(x-1,2,35,x+1,3,36,Blocks.BLACKSTONE);
			c.box(x-1,2,36,x+1,3,36,AIR);
			c.box(x-1,2,35,x+1,2,35,x==40?Blocks.SHROOMLIGHT:Blocks.COAL_BLOCK);
			c.box(x-1,1,36,x+1,1,36,x==40?Blocks.MAGMA_BLOCK:Blocks.BLACKSTONE);
			c.put(x,3,35,x==40?CRIMSON:Blocks.DEEPSLATE_BRICKS);
			c.put(x,2,36,x==40?Blocks.STAINED_GLASS.orange():Blocks.COAL_BLOCK);
			c.put(x,2,37,Blocks.IRON_BARS);
			c.box(x-1,4,36,x+1,4,37,Blocks.DEEPSLATE_BRICKS);
			c.put(x,4,37,BRASS);
			for (int s:SIDES) {
				bracket(x+s,3,37,Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS,s<0?Direction.WEST:Direction.EAST);
				c.put(x+s,2,37,Blocks.IRON_BARS);
			}
			c.box(x-1,5,34,x+1,6,36,BLACK);
			c.box(x-1,5,37,x+1,5,37,Blocks.POLISHED_BLACKSTONE_BRICK_SLAB);
			c.put(x,6,37,Blocks.CHISELED_POLISHED_BLACKSTONE);
		}
		for(int x:new int[]{38,42,46}) {
			c.box(x,1,37,x,6,37,CRIMSON);
			c.put(x,3,37,Blocks.POLISHED_BLACKSTONE_BRICKS);
			c.put(x,5,37,BRASS);
		}
		c.put(42,1,38,Blocks.WATER_CAULDRON);
		c.box(38,1,39,39,1,39,Blocks.COAL_BLOCK);
		c.put(38,2,39,Blocks.RAW_IRON_BLOCK);
		c.box(38,1,40,39,1,40,Blocks.SPRUCE_SLAB);
		c.put(45,1,44,Blocks.WATER_CAULDRON);
		c.put(44,1,43,Blocks.RAW_COPPER_BLOCK);
		new KingdomLot(c,42,43,0).workstation(4,2,1,Blocks.GRINDSTONE);
	}

	private void gable(int x,int back,int front,int span,int eave,int rise) {
		for (int i=-span;i<=span;i++) {
			int d=Math.abs(i), u=x+i;
			int h=eave+rise*(span-d)/span;
			int next=eave+rise*Math.max(0,span-d-1)/span;
			c.box(u,eave,back,u,h,back+1,OAK);
			c.box(u,eave-1,front-1,u,h,front,d%4==0?OAK:CRIMSON);
			c.box(u,next,back,u,h+1,front+1,d==span || d==0?OAK:d>span/2?CRIMSON:Blocks.DYED_TERRACOTTA.red());
			c.box(u,next,front,u,h+1,front+1,PINE);
			c.box(u,next,front+1,u,h,front+1,OAK);
			for (int z=back;z<=front+1;z++) {
				if (d==0) c.put(u,h+2,z,Blocks.DARK_OAK_SLAB);
				else c.stair(u,h+2,z,Blocks.RED_NETHER_BRICK_STAIRS,i<0?Direction.EAST:Direction.WEST);
			}
		}
	}

	private void exchange() {
		if (!c.near(-57,15,-14,64)) return;
		int x=-35,z=38;
		// A copper dome on a glazed drum. The gilded seams spiral apart toward the eaves.
		c.box(-46,1,24,-24,22,51,AIR);
		for (int y=0;y<=26;y++) {
			int r=y==0?17:y<4?15:y<14?14:y<=16?16:13;
			if (y==0) course(x,y,z,0,r,Blocks.QUARTZ_BRICKS);
			else if (y<4 || y>=14) course(x,y,z,r-1,r,y<3?MORTAR:y<14?BRASS:y<=16?IVORY:Blocks.STAINED_GLASS.orange());
		}
		for (int j=0;j<12;j++) {
			double angle=Math.PI*j/6;
			int u=x+(int)Math.round(14*Math.sin(angle)),v=z+(int)Math.round(14*Math.cos(angle));
			c.box(u-1,1,v-1,u+1,3,v+1,HONEY);
			c.box(u,4,v,u,12,v,Blocks.QUARTZ_PILLAR);
			c.box(u-1,12,v-1,u+1,14,v+1,PARCHMENT);
			c.box(u,15,v,u,26,v,BRASS);
			c.box(u,19,v,u,22,v,IVORY);
			c.put(u,21,v,c.lamp);
		}
		for (int y=0;y<=17;y++) {
			int r=5+(int)Math.round(11*Math.cos(y*Math.PI/34));
			course(x,26+y,z,r-3,r,y==0?DARK:y<5?SEA:y<10?PATINA:BRASS);
			for (int j=0;j<12;j++) {
				double a=j*Math.PI/6+y*.017;
				int u=x+(int)Math.round(r*Math.cos(a)),v=z+(int)Math.round(r*Math.sin(a));
				c.box(u,26+y,v,u,27+y,v,y%7==2?GOLD:HONEY);
			}
		}
		course(x,44,z,0,6,IVORY);
		for (int s:SIDES) for (int t:SIDES) c.box(x+s*3,45,z+t*3,x+s*3,51,z+t*3,BRASS);
		c.box(x,45,z,x,49,z,Blocks.IRON_CHAIN);
		oval(GOLD,x,47,z,2,2,2);
		course(x,51,z,0,5,DARK);
		ridge(x,52,z,5,9,SEA,BRASS);
		// A winding brass ribbon inlaid into the exchange floor.
		for (int n=0;n<=150;n++) {
			double a=.082*n, radius=1+n*.057;
			c.put(x+(int)Math.round(radius*Math.cos(a)),0,z+(int)Math.round(radius*Math.sin(a)),BRASS);
		}
		balance(x,z);
		for (int s:SIDES) merchant(x+7*s,z,s);
		for(int s:SIDES) {
			c.box(x-3,1,z+s*11,x+3,10,z+s*17,AIR);
			for (int i=0;i<=5;i++) {
				int h=12-i*i/6;
				for (int t:SIDES) {
					c.box(x+t*i,h,z+16*s,x+t*i,h+2,z+17*s,HONEY);
					if (i==5)c.box(x+t*i,1,z+16*s,x+t*i,h,z+17*s,IVORY);
				}
			}
		}
		for (int side:SIDES) {
			int v=z+side*15;
			c.box(x-2,11,v-side,x+2,11,v+side,BRASS);
			c.put(x,11,v+side,GOLD);
			for(int s:SIDES) {
				int u=x+s*5;
				c.box(u,1,v,u,8,v,Blocks.QUARTZ_PILLAR);
				c.box(u-1,1,v-side,u+1,2,v+side,HONEY);
				c.box(u-1,7,v-side,u+1,8,v+side,BRASS);
				c.put(u,6,v,BRASS);
				c.box(u,9,v,u-2*s,10,v+side,HONEY);
				lamp(u-s,6,v+side,3);
				bracket(u-s*2,10,v,Blocks.QUARTZ_STAIRS,s==1?Direction.EAST:Direction.WEST);
			}
		}
		c.box(x-4,0,55,x+4,0,63,HONEY);
		c.box(x-2,0,55,x+2,0,63,IVORY);
		c.box(x-5,0,18,x+5,0,21,IVORY);
	}

	// Hung from the oculus, the assayers' balance is visible from both gates.
	// A fixed chain carries the weight. Two unequal lengths hold the bowls.
	private void balance(int x,int z) {
		c.box(x,16,z,x,43,z,Blocks.IRON_CHAIN);
		for (int h : new int[]{16,22,31,39}) {
			c.box(x-1,h,z,x+1,h,z,BRASS);
			c.box(x,h,z-1,x,h,z+1,BRASS);
			c.put(x,h,z+1,c.lamp);
		}
		c.box(x-6,14,z,x+6,14,z,OAK);
		c.box(x-1,13,z-1,x+1,15,z+1,BRASS);
		c.put(x,14,z+2,GOLD);
		c.put(x,12,z,c.lamp);
		c.put(x,11,z,Blocks.QUARTZ_SLAB);
		for (int s:SIDES) {
			int u=x+6*s,h=s<0?6:8;
			brace(x,19,z,x+5*s,15,z,BRASS);
			c.box(u-1,14,z,u+1,14,z,GOLD);
			c.box(u,14,z-1,u,14,z+1,BRASS);
			c.put(u,15,z,c.lamp);
			for (int d:SIDES) {
				c.box(u+d,h+1,z,u+d,13,z,Blocks.IRON_CHAIN);
				c.box(u,h+1,z+d,u,13,z+d,Blocks.IRON_CHAIN);
			}
			course(u,h,z,0,2,BRASS);
			c.put(u,h-1,z,Blocks.CHISELED_SANDSTONE);
			c.put(u,h+1,z,s<0?Blocks.RAW_GOLD_BLOCK:Blocks.RAW_COPPER_BLOCK);
		}
	}

	private void merchant(int x,int z,int side) {
		counter(x,1,z-5,ASH,Blocks.SMITHING_TABLE);
		counter(x,1,z+2,PINE,Blocks.CRAFTING_TABLE);
		// Woven canopy over the assay tools. The other desk is kept open under the scale.
		for (int i=-3;i<=3;i++) {
			int h=9-Math.abs(i)/2;
			Block cloth=i%3==0?Blocks.WOOL.orange():side<0?Blocks.WOOL.white():Blocks.WOOL.yellow();
			c.box(x+i,h,z-7,x+i,h,z-3,cloth);
			c.put(x+i,h-1,z-3,cloth);
			if (i%2==0)c.put(x+i,h-2,z-3,Blocks.RED_SANDSTONE_SLAB);
		}
		for (int i:SIDES) {
			c.box(x+3*i,1,z-6,x+3*i,8,z-6,OAK);
			c.box(x+3*i,7,z-7,x+3*i,7,z-3,PINE);
			c.put(x+3*i,4,z-6,BRASS);
			c.put(x+3*i,2,z-5,Blocks.LANTERN);
			c.put(x+3*i,1,z-5,HONEY);
		}
		c.box(x-2,8,z-6,x+2,8,z-6,PINE);
		c.box(x-2,1,z+3,x+2,1,z+3,Blocks.SMOOTH_SANDSTONE_SLAB);
		c.put(x-1,2,z+2,side<0?Blocks.RAW_COPPER_BLOCK:Blocks.MELON);
		c.put(x+1,2,z+2,side<0?Blocks.RAW_IRON_BLOCK:Blocks.PUMPKIN);
		c.box(x+3*side,1,z+2,x+3*side,1,z+4,PINE);
		c.put(x+3*side,2,z+3,side<0?Blocks.RAW_GOLD_BLOCK:Blocks.HAY_BLOCK);
		c.put(x+3*side,2,z+4,Blocks.LANTERN);
		c.box(x-1,0,z+5,x+1,0,z+7,side<0?Blocks.WOOL.orange():Blocks.WOOL.yellow());
	}
}
