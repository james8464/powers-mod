package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;
import static com.powers.realm.worldgen.UnionCity.ease;

/** Terraces of the first red settlement, east of the lodge. Heights are surface blocks. */
public final class FirstHearth {
	public static final BlockPos LANDING=ScarletWood.CENTRE.offset(88,4,0);
	private FirstHearth() {}

	private static int outside(int x,int z) {
		return Math.max(0,Math.max(Math.abs(x-88)-27,Math.abs(z)-36));
	}

	static double contour(int x,int z,double wild) {
		int d=outside(x,z);
		if(d>=19 && (x<29 || x>60 || z< -10 || z>29)) return wild;
		// The kiln sits on a spur, the orchard in a hollow. Keep only the
		// building pads, the seal and the two worn approaches at fixed grade.
		double track=Math.abs(x-88-Math.clamp(z*.66,-6.,6.));
		double away=ease((track-2.4)/4.5);
		double bank=ease((10-Math.abs(z))/4.)*away;
		bank*=ease((Math.abs(z-street(x))-1.4)/3.2);
		double drift=bank*(3.6*Math.sin((x-70)*.33)+2.7*noise(x+34,z,6));
		double step=86+3*ease((-z-2+drift)/8.)-2*ease((z-2-drift)/8.);
		step+=bank*(1.55*noise(x,z,6)+.55*Math.cos(z*.6+x*.5));
		if(Math.abs(x-88)<=3 && Math.abs(z)<=3) step=86;
		double natural=step+(wild-step)*ease(d/19.);
		if(x>=29 && x<=60) {
			double road=83+3*ease((x-29)/31.);
			return road+(natural-road)*ease((Math.abs(z-lane(x))-2)/6.);
		}
		return natural;
	}

	static boolean clearing(int x,int z) {
		return outside(x,z)<5 || x>=12 && x<=60 && Math.abs(z-lane(x))<=6;
	}

	private static double street(int x) {
		return 1.6*Math.sin((x-88)*.24)*ease((x-61)/8.);
	}

	private static double lane(int x) {
		return 19-19*ease((x-19)/42.)+1.4*Math.sin((x-60)*.21);
	}

	static void build(KingdomCanvas c) {
		if(c.near(3,-4,60,24)) for(int x=Math.max(c.minX,3);x<=Math.min(60,c.minX+15);x++) {
			int middle=x<18?20:(int)Math.round(lane(x));
			for(int z=middle-2;z<=middle+2;z++) {
				if(z<c.minZ || z>=c.minZ+16 || x<19 && z<19) continue;
				int seed=hash(x,z);
				if(Math.abs(z-middle)==2 && seed%3!=0) continue;
				int y=ScarletWood.grade(x,z);
				c.put(x,y+1,z,Blocks.AIR);
				if(y>ScarletWood.grade(x-1,z)) c.stair(x,y,z,Blocks.MOSSY_STONE_BRICK_STAIRS,Direction.EAST);
				else c.put(x,y,z,seed%4==0?Blocks.PACKED_MUD:seed%5==0?Blocks.GRAVEL:Blocks.COARSE_DIRT);
			}
		}
		if(!c.near(60,-38,116,36)) return;
		for(int x=Math.max(c.minX,61);x<=Math.min(c.minX+15,115);x++)
			for(int z=Math.max(c.minZ,-36);z<=Math.min(c.minZ+15,36);z++) {
				int y=ScarletWood.grade(x,z);
				int seed=hash(x,z);
				double street=Math.abs(z-street(x));
				double path=Math.min(street,Math.abs(x-88-Math.clamp(z*.66,-6.,6.)));
				if(z< -10 || z>9) path=street;
				if(path<1.9+.8*noise(x,z,3)) {
					c.put(x,y,z,seed%9==0?Blocks.GRASS_BLOCK:seed%4==0?Blocks.GRAVEL:Blocks.COARSE_DIRT);
					c.put(x,y+1,z,Blocks.AIR);
					if(Math.abs(z)>=3 && Math.abs(z)<=9 && Math.abs(x-88-Math.clamp(z*.66,-6.,6.))<1.8
							&& y>ScarletWood.grade(x,z+1))
						c.stair(x,y,z,seed%3==0?Blocks.MOSSY_STONE_BRICK_STAIRS:Blocks.STONE_BRICK_STAIRS,Direction.NORTH);
				} else if(path<4 && seed%3==0) c.put(x,y+1,z,seed%7==0?Blocks.POPPY:Blocks.SHORT_GRASS);
			}
		verge(c);
		if(c.near(69,-33,95,-11)) OldKiln.build(NorthPass.local(c,82,89,-22));
		if(c.near(80,10,108,34)) OldOrchard.build(NorthPass.local(c,94,84,22));
		if(c.near(99,-31,115,-10)) lookout(NorthPass.local(c,106,89,-18));
		if(c.near(62,10,78,31)) well(NorthPass.local(c,70,84,19));
		// The landing retained just enough of the red and white floor to recognise from above.
		for(int x=-3;x<=3;x++) for(int z=-3;z<=3;z++) {
			int r=Math.abs(x)+Math.abs(z);
			if(r>4 || x==3 && z<0 || x==-2 && z==2) continue;
			c.put(88+x,86,z,r<=2?Blocks.DYED_TERRACOTTA.red():
					(x+2*z)%3==0?Blocks.MOSSY_STONE_BRICKS:Blocks.CALCITE);
			c.put(88+x,87,z,Blocks.AIR);
		}
		c.put(88,86,0,Blocks.CHISELED_COPPER.waxed().exposed());
	}

	private static void verge(KingdomCanvas c) {
		for(int x=Math.max(c.minX,62);x<=Math.min(c.minX+15,114);x++)
			for(int z=Math.max(c.minZ,-10);z<=Math.min(c.minZ+15,9);z++) {
				if(Math.abs(x-88-Math.clamp(z*.66,-6.,6.))<3 || Math.abs(z)<=3 || Math.abs(x-70)<=2 && z>0) continue;
				int y=ScarletWood.grade(x,z);
				if(noise(x,z,5)>.08 && hash(x,z)%4!=0) c.put(x,y+1,z,Blocks.SHORT_GRASS);
				if(noise(x-8,z+6,4)>.32 && hash(x,z)%5!=0)
					c.put(x,y+1,z,hash(x,z)%3==0?Blocks.AZALEA_LEAVES:Blocks.OAK_LEAVES);
				if(z<0 && y>ScarletWood.grade(x,z+1) && noise(x+40,z,4)>.05)
					c.put(x,y,z,hash(x,z)%3==0?Blocks.MOSSY_COBBLESTONE:Blocks.MOSSY_STONE_BRICKS);
			}
		for(int[] tree:new int[][]{{66,-12,10},{71,-6,9},{97,-15,12},{104,-5,8},{113,-9,10},
				{63,9,12},{77,13,10},{74,26,11},{68,29,8},{111,14,12},{109,8,8},{96,-35,12}}) {
			int x=tree[0],z=tree[1];
			if(!c.near(x-3,z-3,x+3,z+3)) continue;
			UnionRoad.tree(c,x,z,ScarletWood.grade(x,z),tree[2],x==77 || x==113);
			for(int a=-2;a<=2;a++) for(int b=-2;b<=2;b++) {
				if(a==0 && b==0 || a*a+b*b>5) continue;
				int y=ScarletWood.grade(x+a,z+b);
				int seed=hash(x+a,z+b);
				if(seed%3!=0) c.put(x+a,y,z+b,Blocks.MOSS_BLOCK);
				if(seed%4==0) c.put(x+a,y+1,z+b,Blocks.AZALEA_LEAVES);
				else if(seed%3==0) c.put(x+a,y+1,z+b,Blocks.FERN);
			}
		}
	}

	private static void lookout(KingdomLot p) {
		var wall=Blocks.MOSSY_STONE_BRICKS;
		var paint=Blocks.DYED_TERRACOTTA.red();
		var lip=Blocks.STONE_BRICK_SLAB;
		var stem=Blocks.MOSSY_COBBLESTONE;
		var leaf=Blocks.OAK_LEAVES;
		// The doorway faces the kiln. Only its rear arch still spans the window.
		p.box(-5,0,-8,5,0,5,Blocks.STONE_BRICKS);
		p.box(-3,0,-5,4,0,3,Blocks.MOSS_BLOCK);
		p.box(-5,0,-1,1,0,0,Blocks.COARSE_DIRT);
		p.box(-5,1,-8,5,1,-8,wall);
		p.box(-5,1,-8,-5,1,-3,stem);
		p.box(-5,1,2,-5,1,5,wall);
		p.box(5,1,-8,5,1,1,wall);
		p.box(-5,1,5,-1,1,5,stem);
		p.box(2,1,5,4,1,5,wall);
		for(int x:new int[]{-3,2}) {
			p.box(x,1,-8,x,6,-8,Blocks.STONE_BRICKS);
			p.put(x,2,-8,Blocks.CRACKED_STONE_BRICKS);
			p.put(x,6,-8,Blocks.CHISELED_STONE_BRICKS);
			p.put(x,7,-8,lip);
			p.box(x,1,-9,x,3,-9,stem);
			p.stair(x,4,-9,Blocks.MOSSY_STONE_BRICK_STAIRS,Direction.SOUTH);
		}
		p.box(-2,6,-8,1,6,-8,wall);
		p.corbel(-2,5,-8,Blocks.STONE_BRICK_STAIRS,Direction.WEST);
		p.corbel(1,5,-8,Blocks.STONE_BRICK_STAIRS,Direction.EAST);
		p.box(-1,7,-8,1,7,-8,paint);
		p.box(-2,7,-9,0,7,-9,leaf);
		p.box(2,5,-7,2,7,-7,Blocks.AZALEA_LEAVES);
		p.box(3,2,-8,5,4,-8,paint);
		p.box(5,2,-7,5,3,-5,paint);
		p.box(5,2,-4,5,2,-3,wall);
		p.box(-5,2,-8,-5,3,-6,paint);
		p.box(-5,2,-5,-5,2,-4,leaf);
		p.put(-4,1,-4,Blocks.FERN);
		p.put(-1,1,2,Blocks.POPPY);
		p.put(1,1,-6,lip);
		p.put(2,1,-6,stem);
		p.put(2,2,-6,leaf);
		p.put(3,1,-5,paint);
		p.put(3,1,1,Blocks.CHIPPED_ANVIL);
		p.box(-5,2,4,-5,2,5,paint);
		p.put(-4,2,5,leaf);
		p.put(-6,1,5,leaf);
		p.put(5,1,4,lip);
	}

	private static void well(KingdomLot p) {
		// A stone-lined village spring. The old wash trough still has its stepped end.
		p.box(-3,0,-2,3,0,2,Blocks.MOSSY_COBBLESTONE);
		p.box(-2,-1,-1,2,-1,1,Blocks.CLAY);
		p.box(-2,0,-1,2,0,1,Blocks.WATER);
		p.box(-2,1,-1,2,1,1,Blocks.AIR);
		p.put(1,1,1,Blocks.LILY_PAD);
		for(int x:new int[]{-3,3}) {
			p.box(x,1,-1,x,1,1,Blocks.MOSSY_STONE_BRICK_SLAB);
			p.box(x,1,2,x,2,2,Blocks.MOSSY_STONE_BRICKS);
			p.put(x,3,2,Blocks.CHISELED_STONE_BRICKS);
		}
		p.box(-2,1,2,2,1,2,Blocks.DYED_TERRACOTTA.red());
		p.box(-2,2,2,-1,2,2,Blocks.AZALEA_LEAVES);
		p.box(-6,1,4,-6,1,9,Blocks.MOSSY_COBBLESTONE);
		p.box(-5,1,9,3,1,9,Blocks.STONE_BRICKS);
		p.box(-6,2,8,-6,3,9,Blocks.DYED_TERRACOTTA.red());
		p.box(-5,2,9,-3,2,9,Blocks.DYED_TERRACOTTA.red());
		p.box(-2,2,9,0,2,9,Blocks.OAK_LEAVES);
		p.put(-5,1,6,Blocks.CAULDRON);
		p.put(-4,1,6,Blocks.MOSSY_COBBLESTONE_SLAB);
		p.put(2,1,8,Blocks.POPPY);
		p.put(3,1,7,Blocks.FERN);
	}
}
