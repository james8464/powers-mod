package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The street ends here. Every gate has a low, occupied edge by the road
 * and a high face meant to be seen beyond the roofs of the market. */
final class PalaceThresholds extends CrownWing {
	private static final Block SILVER=Blocks.POLISHED_ANDESITE;
	private static final Block ALABASTER=Blocks.SMOOTH_SANDSTONE;
	private static final Block OCHRE=Blocks.DYED_TERRACOTTA.yellow();
	private static final Block CHERRY=Blocks.STRIPPED_CHERRY_WOOD;
	private static final Block ROSE=Blocks.STRIPPED_MANGROVE_WOOD;

	PalaceThresholds(KingdomCanvas c) { super(c); }

	@Override void build() {
		if(!c.near(-28,16,28,59))return;
		switch(c.index) {
			case 0 -> watch();
			case 1 -> shadeCourt();
			case 2 -> fanVault();
			case 3 -> bower();
			case 4 -> prow();
			case 5 -> winterGate();
			case 6 -> festival();
		}
	}

	private void watch() {
		// The timber watch projects through the stone parapet above the raised grille.
		// Access ladders on the returns leave the two windlass drums in the open.
		for(int i=-11;i<=11;i++) {
			int d=Math.abs(i),z=33-Math.max(0,d-6);
			int h=42-2*Math.abs(d-9);
			c.box(i,29,24,i,30,z,OAK);
			if(d<6) {
				// The open gallery keeps the rose window visible from the road.
				c.box(i,31,24,i,35,z-1,AIR);
				c.put(i,31,z,OAK);
				if(d%3==0) {
					c.box(i,28,24,i,29,z+1,PINE);
					c.put(i,32,z,PINE);
					c.put(i,33,z,Blocks.LANTERN);
					c.put(i,30,z+1,BRASS);
				} else c.put(i,32,z,Blocks.DARK_OAK_FENCE);
				continue;
			}
			c.box(i,31,24,i,h-1,z-2,AIR);
			c.box(i,31,z-1,i,h-1,z-1,d%3==0?OAK:Blocks.SMOOTH_QUARTZ);
			c.box(i,h,21,i,h+1,z+1,c.roof);
			c.box(i,h,z,i,h+1,z+1,OAK);
			c.put(i,h,z+1,d==0||d==6?GOLD:ASH);
			if(d<10&&d%3!=0) {
				c.box(i,32,z-1,i,36,z-1,Blocks.STAINED_GLASS.orange());
				c.put(i,34,z,PINE);
				c.stair(i,31,z,Blocks.RED_NETHER_BRICK_STAIRS,Direction.NORTH);
			}
			if(d%3==0) {
				c.box(i,28,24,i,29,z+1,PINE);
				c.box(i,30,z,i,h-1,z,OAK);
				c.put(i,35,z+1,BRASS);
				c.put(i,37,z+1,ASH);
				bracket(i,27,z,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
				if(d==6)lamp(i,27,z+1,5);
			}
			c.put(i,30,z+1,d%3==0?BLACK:OAK);
			c.put(i,h+2,z+1,Blocks.DARK_OAK_SLAB);
		}
		for(int s:SIDES) {
			c.box(11*s,30,23,11*s,35,27,OAK);
			c.box(s*9,31,26,s*9,31,28,PINE);
			c.put(s*9,32,26,Blocks.LANTERN);
			c.put(s*9,31,27,Blocks.FLETCHING_TABLE);
			ladder(10*s,26,0,30,PINE);
			c.box(10*s,0,30,13*s,2,34,MORTAR);
			c.box(12*s,3,31,12*s,14,32,OAK);
			c.box(11*s,9,30,13*s,10,33,PINE);
			c.box(11*s,4,30,13*s,4,33,BLACK);
			brace(12*s,11,32,10*s,29,28,OAK);
			brace(12*s,11,33,10*s,29,29,OAK);
			c.box(11*s,17,30,11*s,17,32,BRASS);
			brace(12*s,17,32,7*s,28,32,PINE);
			c.box(8*s,12,32,12*s,13,33,OAK);
			c.box(9*s,5,33,11*s,12,33,Blocks.WOOL.red());
			c.put(10*s,6,33,ASH);
			c.put(10*s,9,33,GOLD);
			c.put(10*s,9,34,BRASS);
			c.box(10*s,1,34,12*s,1,35,PINE);
			c.put(11*s,1,35,Blocks.BARREL);
			c.put(12*s,2,35,Blocks.LANTERN);
		}
		c.box(-1,29,34,1,30,34,Blocks.WOOL.red());
		c.put(0,30,35,GOLD);
	}

	private void shadeCourt() {
		// Two brackets carry a scalloped copper shell. Its soffit has alternating
		// yellow and red coffers, with light filtering through the inner row.
		for(int i=-17;i<=17;i++) {
			int d=Math.abs(i),v=37-d*d/26;
			int crown=18+Math.max(0,4-d/2);
			for(int j=23;j<=v;j++) {
				int h=crown+(v-j)/4;
				int step=(v-j)%4;
				c.box(i,h-1,j,i,h,j,step==0||d%4==0?BRASS:(d<9?SEA:PATINA));
				c.put(i,h-2,j,step==2&&d%4==2?c.lamp:step==0||d%4==0?HONEY:Blocks.CUT_RED_SANDSTONE);
			}
			c.put(i,crown-1,v+1,d%4==0?GOLD:IVORY);
			c.put(i,crown-2,v+1,d%4==0?BRASS:Blocks.QUARTZ_SLAB);
			if(d%4==0) {
				c.box(i,crown-4,v,i,crown-2,v,BRASS);
				c.put(i,crown-4,v+1,c.lamp);
				c.put(i,crown-5,v,Blocks.END_ROD);
			}
		}
		for(int s:SIDES) {
			int u=11*s;
			c.box(u-1,0,31,u+1,3,33,HONEY);
			c.box(u-1,4,31,u+1,13,33,IVORY);
			c.box(u,4,33,u,13,34,Blocks.QUARTZ_PILLAR);
			for(int y:new int[]{4,9,13}) {
				c.box(u-1,y,31,u+1,y,34,BRASS);
				c.put(u,y,35,GOLD);
			}
			c.box(u-2,14,30,u+2,15,34,ALABASTER);
			c.box(u-3,16,29,u+3,17,34,HONEY);
			brace(u,12,32,s*5,17,32,IVORY);
			brace(u,10,32,s*6,16,32,ALABASTER);
			c.box(u,2,34,u,3,36,HONEY);
			c.put(u,4,36,Blocks.POTTED_OAK_SAPLING);
			lamp(s*6,16,33,6);
			c.box(6*s,17,31,6*s,19,34,IVORY);
		}
	}

	private void fanVault() {
		// Two separate vaults share the front edge of the balcony. The ribs land on
		// paired slender shafts with a narrow gap for the shadow between them.
		for(int s:SIDES) {
			for(int z:new int[]{39,46}) {
				int u=s*10;
				c.box(u-1,0,z-1,u+1,3,z+1,c.base);
				c.box(u-1,4,z,u+1,16,z,ALABASTER);
				c.box(u,4,z+1,u,16,z+1,Blocks.QUARTZ_PILLAR);
				c.box(u-1,13,z-1,u+1,14,z+1,HONEY);
				c.put(u,14,z+2,BRASS);
				c.box(u-1,15,z-1,u+1,16,z+1,IVORY);
				for(int i=0;i<=10;i++) {
					int x=(10-i)*s;
					int h=16+2*i-i*i/12;
					c.box(x,h-1,z-1,x,h+2,z+1,IVORY);
					c.box(x,h,z+1,x,h+1,z+2,HONEY);
					c.put(x,h,z+3,i%3==1?GOLD:ALABASTER);
					c.put(x,h+2,z+2,Blocks.SANDSTONE_SLAB);
					int v=z+(z==39?1:-1)*i/3;
					c.box(x,h-2,v-1,x,h,v+1,BRASS);
					c.put(x,h-3,v,c.lamp);
				}
			}
			for(int i=0;i<=10;i++) {
				int x=(10-i)*s;
				int h=16+2*i-i*i/12;
				c.box(x,h+2,37,x,h+3,46,HONEY);
				c.box(x,h+4,37,x,h+4,47,OCHRE);
				if(i%2==0)c.box(x,h+5,37,x,h+5,47,Blocks.SANDSTONE_SLAB);
			}
			int x=9*s;
			c.box(x,1,43,x,1,45,ALABASTER);
			c.put(x,2,43,HONEY);
			c.put(x,2,45,HONEY);
			// The lists are read from the processional side of the pier.
			c.box(7*s,1,43,8*s,1,45,HONEY);
			c.put(7*s,2,44,Blocks.LECTERN);
			c.box(x,10,42,x,11,43,BRASS);
			c.box(x,11,39,x,11,46,IVORY);
			lamp(x,9,43,4);
		}
		c.box(-1,26,41,1,30,44,IVORY);
		c.box(0,22,43,0,26,43,BRASS);
		oval(GOLD,0,21,43,2,2,2);
		c.put(0,20,45,c.lamp);
	}

	private void bower() {
		Block moss=Blocks.AZALEA_LEAVES;
		// The arch grows out of the same roots as the first pair of reading rooms.
		// Gaps in the bark above the track show the second, younger arch behind.
		taper(OAK,-20,4,46,4,-16,13,42,3);
		taper(OAK,-16,13,42,3,-17,25,41,4);
		taper(OAK,-17,25,41,4,-8,33,38,2);
		taper(PINE,-17,17,43,2,-7,25,43,1);
		taper(OAK,21,4,43,4,15,11,41,4);
		taper(OAK,15,11,41,4,17,22,39,3);
		taper(PINE,17,22,39,2,5,29,41,2);
		taper(OAK,5,29,41,2,-8,33,38,2);
		taper(OAK,15,18,41,2,9,24,43,1);
		taper(OAK,9,24,43,1,-7,25,43,1);
		for(int s:SIDES) {
			taper(PINE,s*16,14,41,2,s*18,21,29,2);
			taper(OAK,s*16,23,40,2,s*21,31,29,2);
			for(int i=0;i<10;i++) {
				int y=34-i*i/10, u=s*(7+i);
				oval(i%4==0?Blocks.FLOWERING_AZALEA_LEAVES:moss,u,y,39,4,2,4);
				int drop=2+RealmLandscape.hash(u,34)%7;
				c.box(u,y-drop,43,u,y,43,moss);
				if(i%3==1) c.put(u,y-drop,43,c.lamp);
			}
			int x=12*s;
			c.box(x-1,0,40,x+1,1,43,Blocks.MOSSY_STONE_BRICKS);
			c.box(x-1,2,41,x+1,2,42,Blocks.MOSS_BLOCK);
			c.put(x,3,41,Blocks.FLOWERING_AZALEA);
			c.put(x+s,3,42,Blocks.FERN);
			c.put(x-s,3,42,Blocks.LILY_OF_THE_VALLEY);
			int a=s*6,h=s<0?18:13;
			c.box(a,h+3,43,a,25,43,Blocks.IRON_CHAIN);
			course(a,h+3,43,0,2,PINE);
			course(a,h,43,0,2,PINE);
			oval(Blocks.STAINED_GLASS.lime(),a,h+2,43,2,2,2);
			oval(Blocks.VERDANT_FROGLIGHT,a,h+2,43,1,2,1);
			c.put(a,h-1,43,GOLD);
		}
	}

	private void prow() {
		// Ship ribs project from the lighthouse over the entry. The narrowing deck
		// carries a short bowsprit, with pennants running back to the rails.
		for(int z=35;z<=51;z++) {
			int d=z-35,w=11-d*d/23;
			int y=18+d*d/40;
			for(int i=-w;i<=w;i++) {
				int u=Math.abs(i), foot=y-6+u*u/(w+3);
				c.box(i,foot,z,i,y,z,u==w?DARK:u==w-1?IVORY:z%4==1?OAK:Blocks.SPRUCE_PLANKS);
				if(i==0) {
					c.box(i,y-7,z,i,y-6,z,OAK);
					c.put(i,y-8,z,d%4==0?c.lamp:PINE);
				}
				if(u==w) {
					c.box(i,y-1,z,i,y+1,z,SEA);
					c.put(i,y+2,z,IVORY);
					c.put(i,y+3,z,d%4==0?BRASS:Blocks.QUARTZ_SLAB);
				}
			}
		}
		c.box(0,24,48,0,25,58,PINE);
		c.box(0,24,52,0,25,53,BRASS);
		c.put(0,25,59,GOLD);
		lamp(0,23,56,5);
		for(int s:SIDES) {
			c.box(s*10,1,40,s*11,17,41,DARK);
			c.box(s*9,1,41,s*12,4,42,Blocks.PRISMARINE_BRICKS);
			c.box(s*10,5,42,s*11,13,42,Blocks.QUARTZ_PILLAR);
			c.box(s*9,11,39,s*12,12,43,PATINA);
			c.put(s*10,13,43,c.lamp);
			taper(IVORY,s*11,8,41,1,s*8,15,46,1);
			taper(BRASS,s*8,15,46,1,s*2,21,50,1);
			taper(PINE,s*10,22,38,1,s*3,25,50,1);
			c.box(s*10,18,38,s*10,27,38,BRASS);
			c.put(s*10,28,38,c.lamp);
			int last=50;
			for(int i=2;i<=9;i++) {
				int z=51-i*4/3;
				int h=24+(i-5)*(i-5)/4;
				c.box(i*s,h,z,i*s,h+1,last,Blocks.IRON_CHAIN);
				if((i&1)==0)c.box(i*s,h-3,z,i*s,h-1,z,i==4?Blocks.WOOL.white():Blocks.WOOL.cyan());
				last=z;
			}
		}
	}

	private void winterGate() {
		// An asymmetrical pendulum case rests on stone corbels beside the spyglass.
		// A second, smaller weight hangs inside the east bay.
		for(int s:SIDES) {
			int u=15*s,z=46;
			int h=s<0?41:34;
			c.box(u-3,0,z-2,u+3,3,z+3,BLACK);
			c.box(u-2,4,z-1,u+2,7,z+2,MORTAR);
			c.box(u-2,8,z,u+2,h,z+1,Blocks.DYED_TERRACOTTA.blue());
			for(int t:SIDES) {
				int a=u+t*3;
				c.box(a,3,z-3,a,h,z+2,Blocks.POLISHED_BASALT);
				c.box(a,7,z+3,a,h-4,z+3,SILVER);
				for(int y:new int[]{6,12,h-5}) {
					c.box(a-1,y,z-2,a+1,y+1,z+3,BLACK);
					c.put(a,y+1,z+4,BRASS);
					c.put(a,y+2,z+4,Blocks.SNOW);
				}
			}
			c.box(u,h-4,z+3,u,h-2,z+3,BRASS);
			int weight=s<0?13:18;
			c.box(u,weight+1,z+3,u,h-3,z+3,Blocks.IRON_CHAIN);
			oval(BRASS,u,weight,z+3,2,3,1);
			oval(GOLD,u,weight,z+4,1,2,1);
			for(int i=-5;i<=5;i++) {
				int p=h+10-2*Math.abs(i);
				c.box(u+i,h-2,42,u+i,p,z+4,BLACK);
				c.box(u+i,p-1,43,u+i,p+1,z+5,Blocks.DEEPSLATE_BRICKS);
				c.box(u+i,p+2,43,u+i,p+2,z+5,Blocks.SNOW);
				if(Math.abs(i)<4) {
					c.box(u+i,h-1,z+4,u+i,p-1,z+4,MORTAR);
					c.put(u+i,p-1,z+5,BRASS);
				}
			}
			for(int i=-3;i<=3;i++) for(int j=-3;j<=3;j++) {
				int d=i*i+j*j;
				if(d>12)continue;
				Block b=d>=8?BRASS:Math.abs(i)==Math.abs(j)?c.lamp:Blocks.STAINED_GLASS.blue();
				c.box(u+i,h+j,z+3,u+i,h+j,z+5,b);
			}
			finial(u,h+11,z,5);
		}
	}

	private void festival() {
		// Covered bridge of cherry and rosewood. The low roof turns sharply upward
		// where the two fence rails meet the inner courtyards.
		for(int i=-16;i<=16;i++) {
			int d=Math.abs(i),h=13+Math.max(0,d-9)*Math.max(0,d-9)/6;
			if(d<=13)c.box(i,10,40,i,10,45,OAK);
			for(int z=38;z<=48;z++) {
				int y=h+5-Math.abs(43-z);
				c.box(i,y-1,z,i,y,z,d==16||z==43?OAK:ROSE);
				if(z==43)c.put(i,y+1,z,Blocks.CHERRY_SLAB);
				else c.stair(i,y+1,z,Blocks.MANGROVE_STAIRS,z>43?Direction.NORTH:Direction.SOUTH);
				if(z==48) {
					c.put(i,y-1,49,CHERRY);
					if(d%3==1)c.put(i,y-2,49,BRASS);
				}
			}
			if(d<13) {
				for(int z:new int[]{40,45}) {
					c.put(i,11,z,CHERRY);
					c.put(i,12,z,Blocks.CHERRY_FENCE);
				}
				if(i%4==0) {
					c.box(i,11,40,i,h+1,40,OAK);
					c.box(i,11,45,i,h+1,45,OAK);
					c.box(i,13,38,i,13,48,CHERRY);
				}
			}
			if(d<7)c.box(i,9,44,i,9,46,d%3==0?CHERRY:ROSE);
		}
		for(int s:SIDES) {
			int x=s*10;
			for(int z:new int[]{40,45}) {
				c.box(x-1,0,z-1,x+1,2,z+1,MORTAR);
				c.box(x,3,z,x,14,z,ROSE);
				c.box(x-1,7,z-1,x+1,8,z+1,CHERRY);
				brace(x,5,z,5*s,10,z,OAK);
				c.put(x,9,z+1,GOLD);
			}
			for(int i=0;i<=8;i++) {
				int a=(11-i)*s;
				int h=9-(8-i)*(8-i)/10;
				c.box(a,h,42,a,10,43,OAK);
				c.put(a,h,44,CHERRY);
			}
			for(int i=0;i<3;i++) {
				int a=(3+i*4)*s;
				int y=6+i;
				c.box(a,y+3,48,a,13,48,Blocks.IRON_CHAIN);
				c.box(a-1,y+2,47,a+1,y+2,49,CHERRY);
				oval(Blocks.STAINED_GLASS.pink(),a,y,48,1,2,1);
				c.box(a,y-1,48,a,y+1,48,c.lamp);
				c.put(a,y-2,48,BRASS);
			}
			c.box(12*s,10,39,14*s,10,45,OAK);
			c.box(12*s,11,40,14*s,14,44,AIR);
			c.box(12*s,11,45,14*s,11,45,CHERRY);
			ladder(13*s,43,0,10,ROSE);
		}
	}
}
