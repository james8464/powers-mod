package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Each wing takes its section from the site. A tree fork, a vaulted dry dock, a drum
 * let into a stone bank and a silk pavilion beneath the bent cherry limbs. */
final class GardenWings extends CrownWing {
	private static final Block LEAF=Blocks.AZALEA_LEAVES;
	private static final Block CHERRY=Blocks.STRIPPED_CHERRY_WOOD;
	private static final Block ROSE=Blocks.STRIPPED_MANGROVE_WOOD;
	private static final Block SKY=Blocks.STAINED_GLASS.lightBlue();
	private static final Block DEEP=Blocks.DYED_TERRACOTTA.blue();

	GardenWings(KingdomCanvas c) { super(c); }

	@Override void build() {
		switch (c.index) {
			case 3 -> seedLibrary();
			case 4 -> dryDock();
			case 5 -> moonTower();
			case 6 -> silkPavilion();
		}
	}

	private void seedLibrary() {
		if (!c.near(-83,25,-23,76)) return;
		int x=-57,z=52;
		// Two trunks share the weight of the western reading pod. The shorter root
		// twists into a sheltered stairwell right under its floor.
		taper(OAK,-79,4,45,3,-69,9,43,5);
		taper(OAK,-69,9,43,5,-68,24,43,5);
		taper(OAK,-68,24,43,5,-56,39,52,4);
		taper(OAK,-56,39,52,4,-46,48,59,3);
		taper(PINE,-46,4,48,3,-42,21,55,3);
		taper(PINE,-42,21,55,3,-46,43,61,2);
		taper(OAK,-55,36,53,3,-49,37,34,3);
		taper(OAK,-49,37,34,3,-52,34,27,2);
		for (int y=0;y<=18;y++) {
			int radius=y==0?14:y<=3?12:y<=11?11:y<=13?13:10;
			if (y==0 || y==12) course(x,y,z,0,radius,Blocks.SPRUCE_PLANKS);
			else {
				course(x,y,z,0,radius-1,AIR);
				course(x,y,z,radius-1,radius,y<=2?Blocks.MOSSY_STONE_BRICKS:y==3 || y==13?OAK:c.glass);
			}
		}
		for (int i=0;i<10;i++) {
			double a=(i+.5)*Math.PI/5;
			int dx=(int)Math.round(11*Math.sin(a)),dz=(int)Math.round(11*Math.cos(a));
			int u=x+dx,v=z+dz;
			c.box(u,1,v,u,20,v,OAK);
			c.box(u-1,1,v-1,u+1,3,v+1,Blocks.MOSSY_COBBLESTONE);
			c.box(u-1,10,v-1,u+1,11,v+1,PINE);
			c.put(u,12,v,ASH);
			c.box(u-1,17,v-1,u+1,18,v+1,ASH);
			if (i==0 || i==9) continue;
			c.box(u,14,v,u,15,v,c.lamp);
			c.box(u,16,v,u,17,v,Blocks.FLOWERING_AZALEA_LEAVES);
		}
		// A broad conical shingle roof sags over the east porch. Heavy moss breaks up the eaves.
		for (int i=0;i<=16;i++) {
			int r=4+(17-i)*(17-i)/24;
			course(x,19+i,z,r-3,r,i==0?OAK:i<6?DARK:i<10?Blocks.SPRUCE_PLANKS:PINE);
			if (i%4==0) course(x,19+i,z,r,r+1,i==0?LEAF:OAK);
		}
		for (int s:SIDES) {
			int u=x+12*s;
			oval(LEAF,u,21,54,5,3,6);
			oval(Blocks.FLOWERING_AZALEA_LEAVES,u-s,22,56,5,3,4);
			for (int j=0;j<4;j++) {
				int v=51+2*j,drop=(s*j+9)%5+3;
				c.box(u+s,20-drop,v,u+s,20,v,LEAF);
				if (j==2) c.put(u+s,20-drop,v,Blocks.SHROOMLIGHT);
			}
			c.box(x+7*s,1,z-3,x+7*s,5,z+3,Blocks.BOOKSHELF);
			c.box(x+6*s,4,z-3,x+6*s,4,z+3,Blocks.DARK_OAK_SLAB);
			c.put(x+6*s,1,z,Blocks.LECTERN);
			c.put(x+6*s,1,z+3,Blocks.COMPOSTER);
			counter(x+4*s,13,z+3,ASH,Blocks.CRAFTING_TABLE);
			c.box(x+3*s,1,64,x+3*s,8,64,OAK);
			c.box(x+3*s,7,64,x+3*s,8,67,ASH);
			lamp(x+3*s,6,67,3);
		}
		c.box(x-2,1,61,x+2,7,65,AIR);
		c.box(x-3,0,64,x+3,0,75,Blocks.MOSSY_STONE_BRICKS);
		c.box(x-2,0,64,x+2,0,75,Blocks.SPRUCE_PLANKS);
		c.box(x-2,1,66,x+2,5,75,AIR);
		for(int i=-5;i<=5;i++) {
			int h=12-Math.abs(i);
			c.box(x+i,h,62,x+i,h+1,68,DARK);
			c.box(x+i,h,68,x+i,h+1,68,ASH);
			if (i==0)c.box(x,h+2,62,x,h+2,68,Blocks.DARK_OAK_SLAB);
			else for (int j=62;j<=68;j++) c.stair(x+i,h+2,j,Blocks.DARK_PRISMARINE_STAIRS,i<0?Direction.EAST:Direction.WEST);
		}
		// The hollow stem is tall enough for a continuous ladder up to the reading pod.
		taper(OAK,-53,14,57,3,-50,39,57,4);
		taper(OAK,-50,39,57,4,-51,48,57,3);
		c.box(-52,13,56,-50,57,58,OAK);
		c.box(-56,13,56,-52,16,58,AIR);
		c.box(-51,13,58,-51,16,58,AIR);
		for(int s:SIDES) {
			c.box(x+4*s,10,z-9,x+4*s,11,z+9,OAK);
			c.box(x-9,10,z+4*s,x+9,11,z+4*s,PINE);
			lamp(x+4*s,9,z+4,4);
			counter(x+s*3,1,z-6,PINE,Blocks.COMPOSTER);
			c.put(x+s*3+1,2,z-6,s<0?Blocks.POTTED_DANDELION:Blocks.POTTED_ALLIUM);
		}
		ladder(-60,48,0,12,PINE);
		ladder(-51,57,12,57,PINE);
	}

	private void dryDock() {
		if (!c.near(-63,22,-16,74)) return;
		int x=-39;
		c.box(-54,0,32,-24,0,62,Blocks.QUARTZ_BRICKS);
		c.box(-51,1,32,-27,19,62,AIR);
		for (int s:SIDES) {
			int u=x+12*s;
			c.box(u,1,31,u,3,60,DARK);
			c.box(u,4,31,u,17,60,SKY);
			c.box(u,18,31,u,20,60,IVORY);
			for (int z:new int[]{31,40,51,60}) {
				c.box(u-1,1,z-1,u+1,4,z+1,Blocks.PRISMARINE_BRICKS);
				c.box(u,5,z,u,20,z,Blocks.QUARTZ_PILLAR);
				c.box(u-1,15,z-1,u+1,16,z+1,BRASS);
				c.box(u+s,2,z,u+3*s,7,z,DARK);
				c.box(u+s,8,z,u+2*s,13,z,IVORY);
				c.put(u+2*s,14,z,c.lamp);
				c.line(u,11,z,u-7*s,20,z,PINE);
				c.line(u,12,z,u-7*s,21,z,PINE);
				c.box(u,20,z,x,21,z,OAK);
			}
			for (int z:new int[]{34,44,54}) {
				counter(x+s*8,1,z,Blocks.SPRUCE_PLANKS,z==34?Blocks.CRAFTING_TABLE:Blocks.CARTOGRAPHY_TABLE);
				c.box(x+s*10,8,z,x+s*11,11,z,BRASS);
				c.put(x+s*10,9,z,c.lamp);
			}
		}
		// A steep curling wave leans to port. The overhanging lip shadows the strip of blue
		// glazing. Each roof length is indexed from the same keel so the ribs meet at the end.
		int[] wave={18,19,20,22,25,29,32,35,38,40,42,43,44,45,45,45,45,44,43,42,40,38,36,34,32,30,28,26,24,22,21,20,20};
		for (int i=0;i<wave.length;i++) {
			int u=x+i-16, h=wave[i], foot=i==0?h:Math.min(h,wave[i-1]);
			for (int z=26;z<=63;z++) {
				boolean rib=z==27 || z==40 || z==51 || z>=61;
				Block skin=i<6?DARK:i<13?SEA:i<18?PATINA:i<21?IVORY:i<27?SEA:DARK;
				c.box(u,foot-1,z,u,h,z,rib?(z==63?IVORY:DARK):i>=16 && i<=19?SKY:skin);
				if (rib)c.put(u,h+1,z,Blocks.PRISMARINE_BRICK_SLAB);
			}
			if (i>=4 && i<=28) {
				c.box(u,21,60,u,h-2,60,i%4==0?IVORY:c.glass);
				c.put(u,22,61,BRASS);
			}
		}
		// Whitecaps and the two strands of foam wrap the high end of the eave.
		taper(IVORY,-44,44,62,2,-52,44,62,3);
		taper(IVORY,-52,44,62,3,-57,39,62,2);
		taper(IVORY,-57,39,62,2,-54,35,62,2);
		taper(IVORY,-54,35,62,2,-51,37,62,1);
		taper(PATINA,-46,43,65,1,-53,42,65,1);
		taper(DARK,-53,42,65,1,-55,39,65,1);
		c.box(-47,18,60,-31,21,62,DARK);
		arch(x,8,61,10,false,IVORY);
		for(int s:SIDES) {
			int u=x+10*s;
			c.box(u-1,1,60,u+1,8,62,IVORY);
			c.box(u-2,7,59,u+2,8,63,BRASS);
			lamp(u,6,63,3);
		}
		// A real keel under repair. Frames rise above the planks at the unfinished stern.
		c.box(x-4,0,33,x+4,0,61,DARK);
		for(int z=34;z<=58;z++) {
			int d=Math.abs(z-46), beam=4-Math.max(0,d-7)*4/5;
			int rise=d*d/42;
			if(z%5==0) c.box(x-4,1,z,x+4,2+rise,z,OAK);
			c.box(x,3+rise,z,x,4+rise,z,PINE);
			for (int s:SIDES) {
				c.box(x,4+rise,z,x+s*beam,4+rise,z,Blocks.SPRUCE_PLANKS);
				c.box(x+beam*s,5+rise,z,x+beam*s,6+rise,z,z>40?Blocks.DARK_OAK_PLANKS:PINE);
				if (z%3==0 || z==58) c.box(x+beam*s,6+rise,z,x+beam*s,8+rise,z,OAK);
			}
		}
		for(int z:new int[]{40,51}) {
			c.box(x-4,12,z,x+4,13,z,PINE);
			for (int s:SIDES)c.box(x+s*4,14,z,x+s*4,19,z,Blocks.IRON_CHAIN);
			lamp(x,11,z,2);
		}
		c.box(x-4,1,63,x+4,4,70,AIR);
		c.box(x-6,0,63,x+6,0,70,Blocks.PRISMARINE_BRICKS);
		c.box(x-5,0,63,x+5,0,70,Blocks.QUARTZ_BRICKS);
	}

	private void moonTower() {
		if (!c.near(27,25,81,76)) return;
		int x=53,z=51;
		// A low observatory grows out of the east buttress. A stone inner drum carries
		// the slit dome. The wider outer gallery follows its curve in short chords.
		for (int y=0;y<=29;y++) {
			int r=y==0?19:y<5?16:y<14?15:y<17?17:14;
			if (y==0 || y==15) course(x,y,z,0,r,y==0?Blocks.TUFF_BRICKS:Blocks.SPRUCE_PLANKS);
			else {
				if(y<15)course(x,y,z,0,r-2,AIR);
				Block stone=y<3?BLACK:y<7?Blocks.DEEPSLATE_BRICKS:y<14?MORTAR:y<17?BLACK:y<27?Blocks.STAINED_GLASS.blue():MORTAR;
				course(x,y,z,r-1,r,stone);
			}
		}
		for(int j=0;j<12;j++) {
			double a=j*Math.PI/6;
			int u=x+(int)Math.round(15*Math.sin(a)),v=z+(int)Math.round(15*Math.cos(a));
			c.box(u-1,1,v-1,u+1,6,v+1,BLACK);
			c.box(u,7,v,u,27,v,Blocks.POLISHED_ANDESITE);
			c.box(u-1,12,v-1,u+1,14,v+1,Blocks.POLISHED_TUFF);
			c.box(u-1,23,v-1,u+1,24,v+1,BRASS);
			c.put(u,22,v,c.lamp);
			if (j%3!=0) {
				c.box(u,28,v,u,32,v,BLACK);
				c.put(u,33,v,Blocks.POLISHED_BLACKSTONE_WALL);
			}
		}
		for (int h=0;h<=17;h++) {
			int radius=chord(17,h);
			course(x,29+h,z,radius-2,radius,h<2?BLACK:h<6?DEEP:h<13?Blocks.DEEPSLATE_TILES:BRASS);
			for (int s:SIDES) {
				int v=z+radius*s;
				c.box(x-2,29+h,v,x+2,29+h,z+s*Math.max(0,radius-3),SKY);
				for (int t:SIDES)c.box(x+3*t,29+h,v,x+3*t,30+h,v-s*3,BRASS);
			}
		}
		c.box(x-4,46,z-4,x+4,46,z+4,BLACK);
		c.box(x-2,47,z-4,x+2,47,z+4,SKY);
		// A silver crescent turns on its axle above the ridge of the glazed slit.
		c.box(x-1,47,z-1,x+1,54,z+1,BRASS);
		for (int i=-10;i<=10;i++) for(int j=-10;j<10;j++) {
			int r=i*i+j*j;
			if(r>104 || (i-4)*(i-4)+(j-3)*(j-3)<=77)continue;
			c.box(x+i,63+j,z-1,x+i,63+j,z+1,r>82?Blocks.POLISHED_ANDESITE:IVORY);
			if (r<=82) c.put(x+i,63+j,z+2,c.lamp);
			if (r>82) c.put(x+i,63+j,z-2,BRASS);
		}
		for (int s:SIDES) {
			c.box(x-4,1,z+s*11,x+4,9,z+s*18,AIR);
			c.box(x+5*s,1,66,x+5*s,8,69,MORTAR);
			c.box(x+5*s,7,67,x+5*s,8,69,BRASS);
			lamp(x+5*s,6,69,3);
			counter(x+s*8,1,z+1,Blocks.BOOKSHELF,Blocks.CARTOGRAPHY_TABLE);
			c.box(x+10*s,1,z-6,x+10*s,6,z-1,Blocks.BOOKSHELF);
			c.box(x+9*s,4,z-6,x+9*s,4,z-1,Blocks.DARK_OAK_SLAB);
			c.put(x+9*s,1,z-2,Blocks.LECTERN);
		}
		arch(x,6,68,5,false,BRASS);
		c.box(x-3,1,69,x+3,5,76,AIR);
		c.box(x-4,0,69,x+4,0,76,Blocks.POLISHED_ANDESITE);
		c.box(x-3,0,69,x+3,0,76,BLACK);
		compassRoom(x,z);
		ladder(x-7,45,0,15,OAK);
		counter(x-5,16,z+7,PINE,Blocks.CARTOGRAPHY_TABLE);
		c.box(x-3,16,z-3,x+3,16,z+3,BRASS);
		c.box(x-1,17,z-1,x+1,21,z+1,BLACK);
		for (int i=-6;i<=8;i++) {
			int h=23+i/2;
			c.box(x-1,h-1,z+i,x+1,h+1,z+i,i%4==0?BRASS:DEEP);
		}
		c.box(x-1,26,z+9,x+1,28,z+9,SKY);
	}

	// The two observation floors sit on a ring of stone over radial timber ties.
	// A brass wind rose in the paving repeats the eight points of the pendant.
	private void compassRoom(int x,int z) {
		course(x,14,z,10,14,BLACK);
		course(x,13,z,11,13,MORTAR);
		course(x,12,z,12,13,BLACK);
		for(int s:SIDES) {
			c.box(x+4*s,13,z-12,x+4*s,14,z+12,OAK);
			c.box(x-12,13,z+4*s,x+12,14,z+4*s,OAK);
			c.box(x+4*s,9,z-11,x+4*s,12,z-11,Blocks.POLISHED_BASALT);
			c.box(x+4*s,9,z+11,x+4*s,12,z+11,Blocks.POLISHED_BASALT);
			for(int t:SIDES) {
				brace(x+4*s,9,z+t*11,x+4*s,13,z+t*7,PINE);
				brace(x+11*t,9,z+4*s,x+7*t,13,z+4*s,PINE);
				c.put(x+4*s,12,z+4*t,BRASS);
				lamp(x+4*s,11,z+4*t,4);
			}
			c.box(x+s*10,1,z+6,x+s*10,5,z+7,Blocks.BOOKSHELF);
			c.box(x+s*9,1,z+7,x+s*9,4,z+8,Blocks.BOOKSHELF);
			c.put(x+s*9,5,z+8,Blocks.LANTERN);
		}
		course(x,14,z,4,5,BRASS);
		c.box(x,9,z,x,14,z,Blocks.IRON_CHAIN);
		course(x,9,z,0,2,BRASS);
		course(x,8,z,0,1,Blocks.SEA_LANTERN);
		c.put(x,7,z,Blocks.END_ROD);
		course(x,0,z,0,7,BLACK);
		course(x,0,z,7,7,BRASS);
		for(int i=-6;i<=6;i++) for(int j=-6;j<=6;j++) {
			int a=Math.abs(i),b=Math.abs(j);
			if(a==b && a<=4) c.put(x+i,0,z+j,Blocks.POLISHED_ANDESITE);
			if(a==0 || b==0 || a+b<4) c.put(x+i,0,z+j,i+j<0?IVORY:BRASS);
		}
		c.put(x,0,z,c.lamp);
	}

	private void silkHall(int x,int z) {
		for (int off:new int[]{-6,-2,2,6}) {
			c.box(x-7,12,z+off,x+7,12,z+off,OAK);
			c.box(x+off,12,z-7,x+off,12,z+7,ROSE);
			for(int s:SIDES) {
				int u=x+6*s;
				brace(x+8*s,7,z+off,x+4*s,11,z+off,OAK);
				c.put(u,11,z+off,CHERRY);
				if(Math.abs(off)==2) {
					c.box(x+s*3,10,z+off,x+s*3,11,z+off,Blocks.IRON_CHAIN);
					c.box(x+s*3,8,z+off,x+s*3,9,z+off,Blocks.PEARLESCENT_FROGLIGHT);
					c.put(x+s*3,7,z+off,Blocks.CHERRY_SLAB);
				}
			}
		}
		// The rear screen carries a two-sided silk flower on hand-dyed fabric.
		c.box(x-7,1,z-7,x+7,11,z-7,OAK);
		for(int i=-6;i<=6;i++) for(int j=-4;j<=4;j++) {
			boolean petal=Math.abs(i)+Math.abs(j)==4 || Math.abs(i)==Math.abs(j) && Math.abs(i)<=2;
			c.put(x+i,6+j,z-6,petal?Blocks.WOOL.pink():Math.abs(i)>4?ROSE:Blocks.WOOL.purple());
		}
		c.put(x,6,z-6,c.lamp);
		c.box(x-2,0,z-4,x+2,0,z+10,ROSE);
		c.box(x-1,0,z-4,x+1,0,z+10,Blocks.WOOL.magenta());
		for(int j=-3;j<=9;j+=4) {
			c.put(x,0,z+j,Blocks.WOOL.white());
			for(int s:SIDES)c.put(x+s,0,z+j+1,Blocks.WOOL.pink());
		}
	}

	private void silkPavilion() {
		if (!c.near(30,34,79,76)) return;
		int x=51,z=55;
		// A stepped plinth terraces the roots under the flowering bough. Keep the trunk behind it.
		c.box(x-13,0,z-11,x+13,0,z+12,Blocks.DEEPSLATE_BRICKS);
		c.box(x-11,1,z-10,x+11,26,z+10,AIR);
		c.box(x-10,0,z-9,x+10,0,z+10,Blocks.CHERRY_PLANKS);
		for (int s:SIDES) {
			for (int t:SIDES) {
				int u=x+8*s,v=z+t*7;
				c.box(u-1,1,v-1,u+1,2,v+1,MORTAR);
				c.box(u,3,v,u,19,v,ROSE);
				c.box(u-1,9,v-1,u+1,10,v+1,OAK);
				c.box(u-3,11,v,u+3,12,v,CHERRY);
				c.box(u,11,v-3,u,12,v+3,CHERRY);
				c.box(u,16,v,u,17,v,CHERRY);
				lamp(u,10,v+t*3,4);
			}
			c.box(x+8*s,11,z-7,x+8*s,12,z+7,OAK);
			c.box(x-8,11,z+s*7,x+8,12,z+s*7,OAK);
			for(int j=-6;j<=6;j++) {
				c.put(x+8*s,1,z+j,OAK);
				c.box(x+8*s,2,z+j,x+8*s,8,z+j,j%3==0?ROSE:Blocks.STAINED_GLASS.pink());
				c.put(x+8*s,5,z+j,CHERRY);
				c.box(x+8*s,9,z+j,x+8*s,10,z+j,CHERRY);
			}
			for (int i=0;i<3;i++) {
				int u=x+4*s,v=z-4+i*4;
				c.box(u-1,1,v,u+1,1,v,Blocks.CHERRY_PLANKS);
				c.put(u,1,v,s==1?Blocks.LOOM:Blocks.CRAFTING_TABLE);
				c.put(u+s,2,v,i==1?Blocks.POTTED_PINK_TULIP:Blocks.FLOWER_POT);
				c.stair(u+s,1,v+1,Blocks.CHERRY_STAIRS,Direction.SOUTH);
			}
		}
		c.box(x-8,13,z-7,x+8,13,z+7,Blocks.MANGROVE_PLANKS);
		for(int layer=0;layer<3;layer++) {
			int w=15-layer*3,depth=w-2, floor=13+layer*10;
			for(int i=-w;i<=w;i++) for (int j=-depth;j<=depth;j++) {
				int d=Math.max(Math.abs(i)-2,Math.abs(j));
				if(d<depth-5)continue;
				int curl=Math.max(0,Math.abs(i)+Math.abs(j)-2*w+8);
				int h=floor+Math.max(0,depth-d-1)+curl*curl/10;
				Block skin=d==depth || Math.abs(i)-2==Math.abs(j)?OAK:layer==0?ROSE:layer==1?Blocks.DYED_TERRACOTTA.purple():Blocks.MANGROVE_PLANKS;
				c.box(x+i,h-1,z+j,x+i,h,z+j,skin);
				if (d==depth)c.put(x+i,h+1,z+j,Blocks.CHERRY_SLAB);
			}
			int r=w-7;
			c.box(x-r,floor+5,z-r+1,x+r,floor+10,z+r-1,Blocks.STAINED_GLASS.pink());
			c.box(x-r+1,floor+5,z-r+2,x+r-1,floor+9,z+r-2,AIR);
			for(int s:SIDES) for(int t:SIDES) {
				c.box(x+r*s,floor+4,z+(r-1)*t,x+r*s,floor+10,z+(r-1)*t,OAK);
				c.put(x+r*s,floor+7,z+(r-1)*t,CHERRY);
			}
			if(layer<2)c.box(x-r-1,floor+10,z-r,x+r+1,floor+10,z+r,Blocks.CHERRY_PLANKS);
		}
		c.box(x-4,43,z-3,x+4,44,z+3,OAK);
		c.box(x,44,z,x,50,z,ROSE);
		c.put(x,51,z,GOLD);
		// Two embroidered diamonds on alternating silk banners. The dark red frames carry the spreaders.
		for(int s:SIDES) {
			int u=x+s*11;
			c.box(u,1,66,u,17,66,OAK);
			c.box(u-2,11,66,u+2,11,66,CHERRY);
			for(int i=-2;i<=2;i++) for (int j=0;j<8;j++) {
				if(j==7 && i==0)continue;
				boolean crest=Math.abs(i)+Math.abs(j-3)==2 || i==0 && j==3;
				c.put(u+i,10-j,66,crest?Blocks.WOOL.white():s>0?Blocks.WOOL.pink():Blocks.WOOL.magenta());
			}
		}
		c.box(x-3,1,66,x+3,5,76,AIR);
		c.box(x-4,0,67,x+4,0,76,Blocks.DEEPSLATE_BRICKS);
		c.box(x-3,0,67,x+3,0,76,Blocks.CHERRY_PLANKS);
		silkHall(x,z);
		ladder(x-6,50,0,13,OAK);
		counter(x-3,14,z,CHERRY,Blocks.LOOM);
		// A second flight reaches the silk stores, then the tiny lookout under the ridge.
		ladder(x+4,57,13,23,ROSE);
		ladder(x-2,54,23,33,OAK);
		c.box(x+1,24,z-2,x+3,24,z,CHERRY);
		c.put(x+2,25,z-1,Blocks.WOOL.white());
		c.put(x+3,25,z-2,Blocks.LANTERN);
		c.put(x+1,24,z,Blocks.LOOM);
		c.put(x,34,z+1,Blocks.CARTOGRAPHY_TABLE);
		c.put(x+1,34,z+1,Blocks.LANTERN);
		for (int s:SIDES) {
			c.box(x-7,14,z+7*s,x+7,14,z+7*s,Blocks.CHERRY_FENCE);
			c.box(x-4,24,z+5*s,x+4,24,z+5*s,Blocks.CHERRY_FENCE);
			c.box(x+8*s,14,z-6,x+8*s,14,z+6,OAK);
			c.box(x+6*s,24,z-4,x+6*s,24,z+4,OAK);
			c.box(x-2,34,z+2*s,x+2,34,z+2*s,Blocks.CHERRY_FENCE);
		}
	}
}
