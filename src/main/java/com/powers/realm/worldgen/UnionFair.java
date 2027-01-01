package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.UnionWardTimber.BEAM;
import static com.powers.realm.worldgen.UnionWardTimber.BOARD;
import static com.powers.realm.worldgen.UnionWardTimber.BOTH;
import static com.powers.realm.worldgen.UnionWardTimber.COPPER;
import static com.powers.realm.worldgen.UnionWardTimber.CUT;
import static com.powers.realm.worldgen.UnionWardTimber.POST;
import static com.powers.realm.worldgen.UnionWardTimber.SLAB;
import static com.powers.realm.worldgen.UnionWardTimber.STEP;
import static net.minecraft.core.Direction.NORTH;

/** The east fair. Two dry avenues meet at the stone rosette; the shooting
 * lane is fenced, turned away from the line of carts and the barn door. */
public final class UnionFair {
	public static final BlockPos GAME=new BlockPos(-2215,87,2149);
	public static final BlockPos LINE=new BlockPos(-2215,84,2168);
	private static final Block PALE=Blocks.POLISHED_DIORITE, TILE=Blocks.POLISHED_CALCITE_BRICKS;
	private static final Block[] RAYS={Blocks.DYED_TERRACOTTA.orange(),Blocks.DYED_TERRACOTTA.yellow(),
			Blocks.DYED_TERRACOTTA.lime(),Blocks.DYED_TERRACOTTA.cyan(),Blocks.DYED_TERRACOTTA.purple(),
			Blocks.DYED_TERRACOTTA.pink(),Blocks.DYED_TERRACOTTA.red()};

	private UnionFair() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(12,10,116,100)) return;
		paving(c);
		var p=new KingdomLot(c,0,0,0);
		if (c.near(14,16,32,39)) UnionFairHouse.chandler(p.at(23,33,0));
		if (c.near(34,12,54,38)) UnionFairHouse.player(p.at(44,32,0));
		if (c.near(67,13,83,35)) UnionFairHouse.ribbon(p.at(75,30,0));
		if (c.near(13,52,35,77)) UnionFairHouse.tea(p.at(24,58,2));
		if (c.near(37,55,55,81)) UnionFairHouse.charts(p.at(46,61,2));
		if (c.near(83,29,112,60)) UnionFairRange.paint(p);
		if (c.near(65,66,101,94)) UnionFairBarn.paint(p);
		if (c.near(14,79,58,99)) UnionFairBarn.grove(p);
		if (c.near(86,12,113,28)) UnionFairBarn.press(p.at(99,21,0));
		street(p);
	}

	private static void paving(KingdomCanvas c) {
		for (int x=Math.max(12,c.minX);x<=Math.min(114,c.minX+15);x++)
			for (int z=Math.max(10,c.minZ);z<=Math.min(100,c.minZ+15);z++) {
				if (x*x+z*z>=136*136) continue;
				int a=Math.abs(x-62),b=Math.abs(z-46);
				if (x==12 || z==10) {
					if (x==12 && b<=2 || z==10 && a<=2) c.put(x,0,z,CUT);
					continue;
				}
				int d=Math.min(x<=79?b:20,z<=92?a:20);
				if (z>=34 && z<=60) d=Math.min(d,Math.abs(x-79));
				if (x>=62 && x<=98) d=Math.min(d,Math.abs(z-61));
				if (x>=76 && x<=100) d=Math.min(d,Math.abs(z-65)+1);
				if (x>=32 && x<=62) d=Math.min(d,Math.abs(z-85)+1);
				if (z>=12 && z<=44) d=Math.min(d,Math.abs(x-34)+1);
				if (z>=50 && z<=87) d=Math.min(d,Math.abs(x-36)+1);
				if (z>=12 && z<=32) d=Math.min(d,Math.abs(x-85)+1);
				if (x>=85 && x<=111) d=Math.min(d,Math.abs(z-27)+1);
				if (x>=100 && z>=26 && z<=60) d=Math.min(d,Math.abs(x-110)+1);
				if (z>=30 && z<=46) for (int door:new int[]{23,44,75}) d=Math.min(d,Math.abs(x-door)+1);
				if (z>=46 && z<=62) for (int door:new int[]{24,46,89}) d=Math.min(d,Math.abs(x-door)+1);
				if (z>=64 && z<=74) d=Math.min(d,Math.abs(x-94)+1);
				if (z>=61 && z<=70) d=Math.min(d,Math.abs(x-76));
				if (z>=94 && Math.abs(x-80)<=2) d=Math.abs(x-80)+1;
				int r=a*a+b*b,key=Math.floorMod(3*x+z+7*x*z,29);
				if (r<=100) {
					Block stone=r>=85?CUT:r>=72?PALE:r>=65?COPPER:r<=5?PALE:TILE;
					double angle=Math.atan2(x-62,z-46)*7/(2*Math.PI);
					if (r<=48 && r>5 && Math.abs(angle-Math.rint(angle))<.115)
						stone=RAYS[Math.floorMod((int)Math.round(angle),7)];
					c.put(x,0,z,stone);
				} else if (d<=3) {
					c.put(x,0,z,d==3?key<6?Blocks.MOSSY_COBBLESTONE:CUT:
							key<3?Blocks.ANDESITE:key<11?PALE:key<21?TILE:Blocks.SMOOTH_STONE);
				} else if (d==4 && key<8) c.put(x,0,z,key<3?Blocks.PACKED_MUD:Blocks.GRAVEL);
			}
	}

	private static void street(KingdomLot p) {
		if (p.near(28,36,35,43)) stall(p.at(32,39,0),0);
		if (p.near(48,36,55,43)) stall(p.at(52,39,0),1);
		if (p.near(33,50,41,56)) stall(p.at(37,53,2),2);
		if (p.near(48,50,56,56)) stall(p.at(52,53,2),3);
		if (p.near(67,36,75,42)) stall(p.at(71,39,0),4);
		if (p.near(69,50,77,56)) stall(p.at(73,53,2),5);
		for (int x:new int[]{15,39,58,66,78}) {
			if (!p.near(x-1,40,x+1,52)) continue;
			streamer(p.at(x,41,0),x%3);
			streamer(p.at(x,51,2),(x+2)%3);
			for (int z=42;z<=50;z++) {
				int y=8+Math.abs(z-46)/2;
				var rope=p.at(x,z,1);
				rope.across(0,y,0,Blocks.DARK_OAK_FENCE);
				if ((z&1)!=0) rope.across(0,y+1,0,Blocks.DARK_OAK_FENCE);
				if ((z&1)==0) p.put(x,y-1,z,z==46?Blocks.DYED_TERRACOTTA.white():
						(x+z)%3==0?Blocks.WOOL.orange():Blocks.WOOL.magenta());
				if (z==46) p.hanging(x,y-2,z);
			}
		}
		for (int[] lamp:new int[][]{{57,14},{66,20},{58,31},{67,61},{58,70},{66,80},{56,88},{88,64},{101,60},{108,26}}) {
			int x=lamp[0],z=lamp[1];
			if (!p.near(x-2,z-2,x+2,z+2)) continue;
			var q=p.at(x,z,lamp[0]<62?3:1);
			q.put(0,1,0,CUT);
			q.box(0,2,0,0,4,0,POST);
			q.box(0,5,0,0,5,2,BEAM);
			q.corbel(0,4,1,STEP,NORTH);
			q.hanging(0,4,2);
			q.put(0,6,0,COPPER);
		}
	}

	private static void streamer(KingdomLot p,int dye) {
		p.put(0,1,0,Blocks.CHISELED_STONE_BRICKS);
		p.box(0,2,0,0,9,0,POST);
		p.box(0,10,0,0,10,1,BEAM);
		p.put(0,11,0,COPPER);
		p.hanging(0,5,1);
		p.put(0,6,1,BEAM);
		p.put(0,7,0,dye==0?Blocks.WOOL.lime():dye==1?Blocks.WOOL.orange():Blocks.WOOL.cyan());
	}

	private static void stall(KingdomLot p,int trade) {
		Block tint=(trade&1)==0?Blocks.WOOL.magenta():Blocks.WOOL.orange();
		p.box(-2,0,-1,2,0,1,BOARD);
		p.box(-2,1,1,2,1,1,BEAM);
		for (int s:BOTH) {
			p.box(s*2,1,-1,s*2,5,-1,POST);
			p.box(s*2,1,1,s*2,4,1,POST);
			p.corbel(s*2,4,0,STEP,NORTH);
			p.put(s*2,4,2,SLAB);
		}
		for (int x=-3;x<=3;x++) {
			Block cloth=(x&1)==0?tint:Blocks.WOOL.white();
			p.box(x,6,-2,x,6,-1,cloth);
			p.box(x,5,0,x,5,2,cloth);
			p.put(x,5,-1,cloth);
			if ((x&1)==0) p.put(x,4,2,cloth);
		}
		p.box(-1,1,-1,1,1,-1,BOARD);
		p.put(-1,2,-1,Blocks.LANTERN);
		p.put(0,2,1,switch (trade) {
			case 0 -> Blocks.POTTED_AZURE_BLUET;
			case 1 -> Blocks.POTTED_RED_MUSHROOM;
			case 2 -> Blocks.POTTED_BAMBOO;
			case 3 -> Blocks.CAKE;
			case 4 -> Blocks.POTTED_OXEYE_DAISY;
			default -> Blocks.POTTED_CACTUS;
		});
		p.put(1,1,-1,switch (trade) {
			case 0 -> Blocks.COMPOSTER;
			case 1 -> Blocks.SMOKER;
			case 2 -> Blocks.LOOM;
			case 3 -> Blocks.BARREL;
			case 4 -> Blocks.CARTOGRAPHY_TABLE;
			default -> Blocks.FLETCHING_TABLE;
		});
	}
}
