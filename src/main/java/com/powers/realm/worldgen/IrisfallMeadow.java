package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.noise;

/** East of the orchard the old road turns north along the ridge, then breaks. */
final class IrisfallMeadow {
	private IrisfallMeadow() {}
	private static final int OFFSET=48;

	static boolean reserved(int x,int z) {
		return x>=84 && x<=210 && z>=278 && z<=378;
	}

	private static int centre(int z) {
		return 102+(int)Math.round(3*Math.sin((z-316)*.12));
	}

	private static int road(int x,int z) {
		int east=Math.max(Math.max(99-x,x-194),Math.abs(z-316));
		int bend=Math.max(Math.max(316-z,z-370),Math.abs(x-centre(z)));
		int west=Math.max(Math.max(71-x,x-104),Math.abs(z-370));
		return Math.min(east,Math.min(bend,west));
	}

	private static int height(int x,int z) {
		return 22+Math.clamp(4-(x-91)/2,0,4);
	}

	static boolean terrain(KingdomCanvas c,int x,int z,int wild,int seed) {
		if (!reserved(x,z) || x<=89 && z>=351 && z<=366) return false;
		int distance=road(x,z);
		double edge=Math.min(Math.min(x-84,210-x),Math.min(z-278,378-z));
		double blend=Math.clamp(edge/15,0,1);
		if (x>=88 && x<108 && z>=363) blend=Math.max(blend,Math.clamp((378-z)/6.,0,1));
		if (x<105 && z>354 && distance>4 && x<97) return false;
		double roll=noise(x,z,11)*3+noise(x,z,5)*1.25;
		int apron=Math.max(Math.max(113-x,x-185),Math.max(300-z,z-331));
		if (x>=131 && x<=157 && z<=349 && z>=332) apron=0;
		if (x==144 && z==294 || x>=106 && x<=141 && z>=319 && z<=340) apron=0;
		double lift=Math.clamp(Math.min(apron,distance-3)/6.,0,1);
		double bank=height(x,z)+lift*(roll+Math.max(0,300-z)*.6);
		int y=(int)Math.round(wild+(bank-wild)*blend*blend*(3-2*blend));
		KingdomLandscape.hillside(c,6,x,z,y,seed,false);
		c.put(x,y-1,z,Blocks.DIRT);
		c.put(x,y,z,roll< -1.7?Blocks.MOSS_BLOCK:Blocks.GRASS_BLOCK);
		if (distance>3 && seed%3==0) {
			double flowers=noise(x,z,8);
			c.put(x,y+1,z,flowers>.23?Blocks.ALLIUM:flowers<-.32?Blocks.CORNFLOWER:
					seed%7==0?Blocks.OXEYE_DAISY:Blocks.SHORT_GRASS);
		}
		return true;
	}

	static void paint(KingdomCanvas site) {
		if (!site.near(70,287,198,374)) return;
		for (int x=site.minX;x<site.minX+16;x++) for (int z=site.minZ;z<site.minZ+16;z++) {
			int dist=road(x,z);
			if (dist>2 || x<71 || z>372 || x>194) continue;
			int y=height(x,z);
			site.box(x,y-6,z,x,y-1,z,Blocks.STONE);
			site.box(x,y+1,z,x,y+6,z,Blocks.AIR);
			double wear=noise(x,z,4);
			site.put(x,y,z,dist==2?Blocks.SMOOTH_STONE:wear<-.32?Blocks.ANDESITE:
					wear>.38?Blocks.CRACKED_STONE_BRICKS:Blocks.STONE_BRICKS);
			if (x>=93 && x<=99 && z>=368 && height(x-1,z)>y)
				site.stair(x,y+1,z,Blocks.STONE_BRICK_STAIRS,Direction.WEST);
		}
		for (int z=363;z<=369;z++) for (int x=71;x<=73;x++) {
			site.box(x,21,z,x,25,z,Blocks.STONE);
			site.put(x,26,z,Blocks.ANDESITE);
			site.box(x,27,z,x,29,z,Blocks.AIR);
		}
		var c=new KingdomCanvas(6,site.minX,site.minZ+OFFSET,(x,y,z,s)->site.state(x,y,z-OFFSET,s));
		oak(site,119,323,7,1);
		oak(site,122,330,5,-1);
		oak(site,175,303,8,-1);
		oak(site,182,327,6,1);
		oak(site,115,306,6,-1);
		// The stretcher path skirts the south lip, with enough width for two.
		for (int z=319;z<=337;z++) {
			int turn=109+Math.min(12,(z-319)*2/3);
			for (int x=turn-1;x<=turn+1;x++) track(site,x,z);
		}
		for (int x=121;x<=138;x++) {
			int turn=337-(int)Math.round(2*Math.sin((x-121)*.18));
			for (int z=turn-1;z<=turn+1;z++) track(site,x,z);
		}
		IrisfallFault.paint(c);
		IrisfallRescue.paint(c);
		post(site,120,316);
		post(site,144,294);
	}

	private static void track(KingdomCanvas c,int x,int z) {
		c.box(x,19,z,x,21,z,Blocks.DIRT);
		c.put(x,22,z,noise(x,z,3)>.18?Blocks.COARSE_DIRT:Blocks.DIRT_PATH);
		c.box(x,23,z,x,26,z,Blocks.AIR);
	}

	private static void oak(KingdomCanvas c,int x,int z,int h,int s) {
		if (!c.near(x-7,z-6,x+7,z+6)) return;
		int top=22+h;
		c.box(x,21,z,x,top,z,Blocks.OAK_LOG);
		c.box(x+s,22,z,x+s,24,z,Blocks.OAK_WOOD);
		for (int n=0;n<4;n++) {
			int dx=n==0?3*s:n==1?-2*s:0,dz=n==2?-3:n==0?1:n==1?2:0;
			int y=top+(n==3?2:n-1);
			for (int j=0;j<=3;j++) c.put(x+dx*j/3,y-3+j,z+dz*j/3,Blocks.OAK_WOOD);
			for (int a=-3;a<=3;a++) for (int b=-3;b<=3;b++) for (int t=-1;t<=2;t++) {
				if (a*a+b*b+2*t*t>8+noise(x+a,z+b,2)*3 || a==0 && b==0 && t<=0) continue;
				c.put(x+dx+a,y+t,z+dz+b,Blocks.OAK_LEAVES);
			}
		}
	}

	private static void post(KingdomCanvas c,int x,int z) {
		c.put(x,21,z,Blocks.CUT_COPPER.waxed().exposed());
		c.put(x,22,z,Blocks.CHISELED_STONE_BRICKS);
		c.box(x,23,z,x,25,z,Blocks.AIR);
	}
}
