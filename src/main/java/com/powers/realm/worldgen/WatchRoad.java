package com.powers.realm.worldgen;

import com.powers.realm.WatchPost;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.noise;

/** The watch paths start beyond the drawbridges. Shape the actual hill before planting or building. */
final class WatchRoad {
	private WatchRoad() {}

	static boolean reserved(int city,int x,int z) {
		if(city<2) return NorthPass.reserved(city,x,z);
		var s=WatchPost.at(city);
		int walk=x*Integer.signum(s.x);
		return walk>=6 && walk<=Math.abs(s.x)+50 && z>=s.z-42 && z<=-277;
	}

	private static int climb(WatchPost s,int x) {
		int city=s.kingdom().ordinal();
		int start=OuterWards.streetHeight(city,2,s.turn);
		int run=Math.abs(s.x)-(city==5 ? 50 : 16);
		return start+(int)Math.round((s.height-start)*Math.clamp((Math.abs(x)-7.0)/run,0,1));
	}

	private static double edge(WatchPost s,int x,int z) {
		int u=Math.abs(x-s.x),v=z-s.z;
		int radius=s==WatchPost.BEACON ? 16 : s==WatchPost.ORCHID ? 32 : 26;
		double court=Math.max(Math.max(u-radius,Math.abs(v)-20),u+Math.abs(v)-radius-13);
		int past=(x-s.x)*Integer.signum(s.x);
		int lane=Math.max(past,Math.abs(z+s.turn))-3;
		int fork=Math.max(u,z+s.turn)-3;
		return Math.min(court, Math.min(lane, v>=0 ? fork : 100));
	}

	private static boolean ravine(WatchPost s,int x,int z) {
		return s==WatchPost.BEACON && x>=48 && x<=67 && Math.abs(z+s.turn)<13;
	}

	static int grade(int city,int x,int z,int wild) {
		if(city<2) return NorthPass.grade(city,x,z,wild);
		if(!reserved(city,x,z)) return wild;
		var s=WatchPost.at(city);
		int target=climb(s,x);
		if(Math.abs(z+s.turn)>5 && Math.abs(x-s.x)<=36) target=s.height;
		if(ravine(s,x,z)) {
			double cut=Math.min(1,Math.min(x-47,68-x)/5.0);
			double lip=Math.min(1,(13-Math.abs(z+s.turn))/6.);
			return (int)Math.round(target-cut*lip*(24+4*noise(x,z,5)));
		}
		double d=edge(s,x,z);
		if(d<=0) return target;
		int blend=Math.min(17,Math.min(-276-z,Math.abs(x)-5));
		if(d>=blend) return wild;
		double t=d/blend;
		t=t*t*(3-2*t);
		return (int)Math.round(target+(wild-target)*t+noise(x,z,8)*18*t*(1-t));
	}

	static void paint(KingdomCanvas c) {
		int city=c.index;
		if(city<2) { NorthPass.paint(c); return; }
		var s=WatchPost.at(city);
		if(!c.near(Math.min(s.x-36,-5),s.z-37,Math.max(s.x+36,5),-277)) return;
		for(int x=c.minX;x<c.minX+16;x++) for(int z=c.minZ;z<c.minZ+16;z++) {
			if(!reserved(city,x,z) || edge(s,x,z)>0) continue;
			int sign=Integer.signum(s.x), v=z-s.z, u=x-s.x;
			int across=Math.abs(z+s.turn);
			boolean east=u*sign<=1 && across<=1;
			boolean north=Math.abs(u)<=1 && v>=0 && z<=1-s.turn;
			int h=grade(city,x,z,0);
			if(ravine(s,x,z)) continue;
			c.put(x,h+1,z,Blocks.AIR);
			double wear=noise(x,z,4);
			if(east || north) {
				boolean shoulder=(east && across==1 || north && Math.abs(u)==1);
				Block edge=city==2 ? Blocks.CUT_SANDSTONE : city==4 ? Blocks.ANDESITE : Blocks.STONE_BRICKS;
				c.put(x,h,z,shoulder && wear<.25 ? edge :
						wear<-.25 ? Blocks.COBBLESTONE : wear>.25 ? Blocks.STONE : Blocks.ANDESITE);
				if(east && climb(s,x+sign)>h)
					c.stair(x,h+1,z,city==2 ? Blocks.SANDSTONE_STAIRS : Blocks.STONE_BRICK_STAIRS,
							sign>0 ? Direction.EAST : Direction.WEST);
			} else if (city==4 || city==5) {
				// The cut for the road extends well beyond the snow line. Let the hillside
				// show between drifts instead of painting the full engineering footprint white.
				double radius=city==4 ? Math.hypot(u*.69,v+1) : Math.hypot(u,v);
				double snow=(city==4 ? 19 : 15)-radius+noise(x,z,8)*4+wear*2;
				if(snow>=0) c.put(x,h,z,wear<-.41 ? Blocks.CALCITE : Blocks.SNOW_BLOCK);
				else if(snow>-2 || wear>.38 && Math.min(across,Math.abs(u))<3)
					c.put(x,h+1,z,Blocks.SNOW);
			} else if(city==2) {
				double apron=Math.hypot(u*.80,v)-19+wear*4;
				if(apron<0 || wear<-.40) c.put(x,h,z,wear<-.35 ? Blocks.SANDSTONE : Blocks.SMOOTH_SANDSTONE);
			} else {
				c.put(x,h,z,wear<-.25 ? Blocks.MOSS_BLOCK : Blocks.GRASS_BLOCK);
				if(RealmLandscape.hash(x,z)%9==0) c.put(x,h+1,z,wear>.35 ? Blocks.AZURE_BLUET : Blocks.SHORT_GRASS);
			}
		}
		milestone(c,s);
		var p=new KingdomCanvas(city,c.minX-s.x,c.minZ-s.z,
				(x,y,z,b)->c.state(x+s.x,y+s.height,z+s.z,b));
		switch(s) {
			case BATTERY -> SunBattery.paint(p);
			case HOSPICE -> OakWard.paint(p);
			case ORCHID -> OrchidSound.paint(p);
			case BEACON -> FarLantern.paint(p);
			case COUNCIL -> HouseOfNames.paint(p);
			default -> throw new IllegalStateException();
		}
		int v=s.plate.getZ()-s.kingdom().z()-s.z;
		p.put(0,0,v,Blocks.CUT_COPPER.waxed().exposed());
	}

	private static void milestone(KingdomCanvas c,WatchPost s) {
		int x=Integer.signum(s.x)*7,z=-s.turn-2,h=climb(s,x);
		c.box(x,h,z,x,h+1,z,Blocks.STONE_BRICKS);
		c.box(x,h+2,z,x,h+3,z,Blocks.CHISELED_STONE_BRICKS);
		c.put(x,h+4,z,c.lamp);
		c.put(x,h+5,z,Blocks.STONE_BRICK_SLAB);
		c.put(x,h+2,z+1,c.accent);
	}
}
