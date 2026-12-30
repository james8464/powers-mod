package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BellAttachType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.RailShape;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;
import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** The gate swallowed the north end of a ceremonial street. Everything left
 * of the watch and its stores lies on either side of the old bell. */
public final class CinderYard {
	public static final BlockPos HORN=CinderBank.BASE.offset(5,2,40);

	static final Block PALE=Blocks.SMOOTH_QUARTZ;
	static final Block ASH=Blocks.COBBLED_DEEPSLATE;
	static final Block INK=Blocks.POLISHED_BLACKSTONE_BRICKS;
	static final Block SHOE=Blocks.CHISELED_POLISHED_BLACKSTONE;
	static final Block RUST=Blocks.CUT_COPPER.waxed().exposed();
	static final Block STUD=Blocks.CHISELED_COPPER.waxed().exposed();
	static final Block RUBY=Blocks.RED_NETHER_BRICKS;
	static final Block SLATE=Blocks.DEEPSLATE_TILES;
	static final Block POST=Blocks.DARK_OAK_LOG, LEAD=Blocks.POLISHED_BASALT;
	static final Block SPAR=Blocks.DARK_OAK_WOOD;
	static final Block BREAK=Blocks.STRIPPED_SPRUCE_WOOD;
	static final int[] BOTH={-1,1};

	private CinderYard() {}

	private record Hollow(int x,int z,int width,int length,int depth) {}
	private static final Hollow[] SCARS={
			new Hollow(23,24,10,7,5),new Hollow(10,28,5,4,2),
			new Hollow(-17,29,10,6,4),new Hollow(-45,34,7,4,3),
			new Hollow(43,49,9,7,4),new Hollow(-26,55,7,4,2),new Hollow(12,55,5,4,2)
	};

	static void paint(KingdomCanvas c) {
		if (!c.near(-55,16,55,61)) return;
		for (int x=Math.max(c.minX,-55);x<=Math.min(55,c.minX+15);x++)
			for (int z=Math.max(c.minZ,16);z<=Math.min(61,c.minZ+15);z++) paving(c,x,z);
		if (c.near(4,36,10,44)) bell(c);
		if (c.near(-21,36,-6,54)) wreck(c);
		if (c.near(-54,16,-9,31)) watch(c);
		CinderCamp.paint(c);
		embers(c);
	}

	private static int depth(int x,int z,double wear) {
		if (Math.abs(x)<=4) return 0;
		int h=0;
		for (var a:SCARS) {
			int u=x-a.x,v=z-a.z;
			if (Math.abs(u)>a.width || Math.abs(v)>a.length) continue;
			double across=(u+.26*v+wear)/a.width,along=(v-.9*wear)/a.length;
			double r=Math.sqrt(across*across+along*along);
			h=Math.max(h,(int)Math.round(a.depth*(1.18-1.28*r)));
		}
		return Math.min(6,h);
	}

	private static void paving(KingdomCanvas c,int x,int z) {
		int a=Math.abs(x),seed=hash(x,z);
		double wash=noise(x+7,z,8),scratch=noise(x,z-26,3);
		double wear=1.15*wash+.68*scratch;
		int drop=depth(x,z,wear);
		// Peel off the old pavement in three long tears. The thin branches
		// meet the old gold inlay without changing its collision surface.
		double tear=Math.min(Math.abs(x+.43*(z-16)-7+wear),
				Math.min(Math.abs(19+.69*x-z+2*wear),Math.abs(29-.42*x-z+wear)));
		if (z>39 && x<6) tear=Math.min(tear,Math.abs(z+.40*x-47+wear*.8));
		if (x>24) tear=Math.min(tear,Math.abs(z-.69*x-16+wear));
		if (drop>0) {
			c.box(x,-drop+1,z,x,0,z,Blocks.AIR);
			c.put(x,-drop-1,z,Blocks.DEEPSLATE);
			Block rubble=drop>3 || tear<1.2?Blocks.OBSIDIAN:drop==3?Blocks.BLACKSTONE:
					seed%7==0?Blocks.POLISHED_BASALT:scratch<.25?ASH:Blocks.TUFF;
			c.put(x,-drop,z,rubble);
			return;
		}
		Block top;
		if (tear<.7 || z<=17 && a==1) top=Blocks.OBSIDIAN;
		else if (tear<1.36 && z<52) top=seed%6==0?Blocks.BLACKSTONE:Blocks.SMOOTH_BASALT;
		else if (a<=5 || a<=9 && Math.abs(z-40)<=6 || Math.abs(x)+Math.abs(z-40)<16)
			top=course(a,z,seed,wear);
		else if (a<18+4*wash || z<23+2*wear || z<38 && x<0 || a>27 && z<54) {
			top=wash>.48?Blocks.COARSE_DIRT:scratch>.53?Blocks.TUFF:
					wash<-.19?ASH:z<34?Blocks.SMOOTH_BASALT:Blocks.GRAVEL;
		} else if (wear<-.25) top=Blocks.COARSE_DIRT;
		else return;
		c.put(x,0,z,top);
		if (a==4 && z<=21 && z!=19) c.put(x,1,z,Blocks.RED_NETHER_BRICK_SLAB);
	}

	private static Block course(int x,int z,int seed,double wear) {
		if (z<=18 || z<26+3*wear && seed%4!=0)
			return wear<-.45?Blocks.TUFF:seed%8==0?Blocks.POLISHED_BLACKSTONE:ASH;
		int b=Math.abs(z-40),d=x+b;
		if (d<=9) {
			if (d==0 || d==8 && x%4==0) return STUD;
			if (d==1 || d==6 || x==2 && b==2) return PALE;
			if (d==7 || d==3 && b*x!=0) return SHOE;
			if (d<6) return x==0 || b==0?Blocks.CUT_RED_SANDSTONE:RUBY;
			return wear<-.46?Blocks.ANDESITE:Blocks.POLISHED_DIORITE;
		}
		if (z>=59 && x>=3) return seed%5==0?Blocks.GRAVEL:Blocks.COARSE_DIRT;
		if (wear<-.73) return seed%4==0?Blocks.CRACKED_STONE_BRICKS:Blocks.TUFF;
		if (x==3) return z%7==0?RUST:PALE;
		if (x==4 || x==5) return x==4?RUBY:INK;
		if (x>5) return Blocks.COBBLESTONE;
		if (x==0 && z%6==1) return STUD;
		if (x==Math.abs(z%6-3)) return Blocks.POLISHED_DIORITE;
		return wear>.61?Blocks.DYED_TERRACOTTA.red():Blocks.CUT_RED_SANDSTONE;
	}

	private static void bell(KingdomCanvas c) {
		// A brass shoe on the unbroken west face. There is no step in
		// front of the bell, so a visitor can strike it from the procession.
		c.box(4,0,38,8,0,42,INK);
		for (int s:BOTH) {
			int z=40+s;
			c.put(4,0,z,PALE);
			c.put(5,0,z,RUST);
			c.stair(5,1,z,Blocks.POLISHED_BLACKSTONE_STAIRS,s>0?NORTH:SOUTH);
			c.put(6,1,z,Blocks.RED_NETHER_BRICKS);
			c.put(6,2,z,Blocks.POLISHED_BLACKSTONE_BRICK_WALL);
			c.put(7,1,40+2*s,ASH);
			c.put(7,2,40+2*s,Blocks.POLISHED_BLACKSTONE_SLAB);
		}
		c.put(4,0,40,STUD);
		c.put(5,0,40,Blocks.GOLD_BLOCK);
		c.put(5,1,40,SHOE);
		c.state(5,2,40,Blocks.BELL.defaultBlockState().setValue(BellBlock.ATTACHMENT,BellAttachType.FLOOR)
				.setValue(BellBlock.FACING,WEST));
		c.box(6,1,40,7,1,40,INK);
		c.box(7,2,39,8,3,41,RUBY);
		c.box(7,1,39,8,1,41,INK);
		c.box(7,4,39,8,4,41,PALE);
		c.box(7,5,40,8,7,40,SPAR);
		c.box(7,6,40,7,6,41,STUD);
		c.box(5,7,40,8,7,40,SPAR);
		c.put(5,8,40,Blocks.RED_NETHER_BRICK_SLAB);
		c.put(7,8,40,SHOE);
		c.put(7,9,40,Blocks.POLISHED_BLACKSTONE_WALL);
		c.put(5,6,40,Blocks.IRON_CHAIN);
		soul(c,5,5,40);
		c.put(7,5,39,Blocks.WOOL.cyan());
		c.put(7,5,38,Blocks.WOOL.cyan());
		c.put(7,4,38,Blocks.WOOL.lightGray());
		c.put(7,5,37,Blocks.WOOL.lightGray());
		c.put(9,1,39,Blocks.CRACKED_DEEPSLATE_BRICKS);
		c.put(9,1,40,Blocks.POLISHED_BLACKSTONE_SLAB);
		c.put(8,1,42,Blocks.COBBLESTONE_SLAB);
	}

	static void soul(KingdomCanvas c,int x,int y,int z) {
		c.state(x,y,z,Blocks.SOUL_LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING,true));
	}

	// A broken sequence of guide lights. At the intact cups the grate
	// surrounds the flame, at the others the whole brazier has sunk a course.
	private static void brazier(KingdomCanvas c,int x,int z,int h) {
		if (!c.near(x-1,z-1,x+1,z+1)) return;
		c.box(x-1,0,z-1,x+1,0,z+1,Blocks.BLACKSTONE);
		for (int s:BOTH) {
			c.put(x,0,z+s,Blocks.COPPER_GRATE.waxed().weathered());
			c.put(x+s,0,z,SHOE);
			if (h==1) c.put(x,1,z+s,Blocks.POLISHED_BLACKSTONE_BRICK_SLAB);
		}
		c.put(x,h-1,z,Blocks.SOUL_SOIL);
		c.put(x,h,z,Blocks.SOUL_FIRE);
	}

	private static void embers(KingdomCanvas c) {
		brazier(c,-7,18,1);
		brazier(c,7,20,1);
		brazier(c,-7,24,0);
		brazier(c,8,33,1);
		brazier(c,-7,36,1);
		brazier(c,7,45,0);
		brazier(c,-8,53,1);
		brazier(c,7,59,1);
		brazier(c,-52,25,1);
		brazier(c,52,36,1);
		brazier(c,-51,39,0);
		// Disconnected pockets of soul soil. No ordinary fire or exposed lava.
		for (int[] f:new int[][]{
				{-22,31},{-21,31},{-19,28},{-15,27},{-11,30},{-11,31},
				{19,23},{20,23},{20,24},{25,26},{28,24},{30,23},{16,25},
				{10,29},{12,28},{-9,21},{18,18},{19,18},{-32,34},
				{-46,33},{-45,34},{-43,32},{-43,33},{-30,56},{-28,54},
				{42,50},{43,50},{44,49},{48,48},{46,45},{44,54},{11,54},{13,55}
		}) {
			int x=f[0],z=f[1];
			if (!c.near(x,z,x,z)) continue;
			int y=-depth(x,z,1.15*noise(x+7,z,8)+.68*noise(x,z-26,3));
			c.put(x,y,z,Blocks.SOUL_SOIL);
			c.put(x,y+1,z,Blocks.SOUL_FIRE);
		}
	}

	// A tipped flatbed. One runner ends halfway up the load and the other
	// bends out towards the sheared wheel instead of following the slope.
	private static void wreck(KingdomCanvas c) {
		var p=new KingdomLot(c,-14,46,0);
		for (int i=-4;i<=4;i++) {
			int deck=i< -1?1:i<2?2:3;
			p.box(-2,deck,i,2,deck,i,i%3==0?SPAR:BREAK);
			if (i==-2 || i==1) p.box(-2,deck+1,i,2,deck+1,i,SPAR);
			if (i<0) p.shutter(-2,deck+1,i,Blocks.SPRUCE_TRAPDOOR);
		}
		p.box(-3,2,2,3,2,2,SPAR);
		p.box(-3,1,-3,2,1,-3,SPAR);
		p.box(-2,1,1,-2,1,3,Blocks.BLACKSTONE);
		p.box(-2,1,3,2,2,3,ASH);
		p.box(-1,3,0,2,4,2,Blocks.OBSIDIAN);
		p.box(-2,4,3,2,4,4,Blocks.BLACKSTONE);
		p.box(-1,5,3,1,5,4,Blocks.OBSIDIAN);
		for (int s:BOTH) {
			p.stair(-3,1,2+s,Blocks.DARK_OAK_STAIRS,s<0?SOUTH:NORTH);
			p.corbel(-3,3,2+s,Blocks.DARK_OAK_STAIRS,s<0?SOUTH:NORTH);
			p.put(-3,2,2+s,SPAR);
			p.put(-3,2*s+2,2,s<0?Blocks.STRIPPED_OAK_WOOD:SPAR);
			p.box(s,1,-8,s,1,-5,SPAR);
		}
		p.put(-3,2,2,STUD);
		p.put(-3,1,2,SPAR);
		p.put(-3,3,2,SPAR);
		p.put(2,1,2,RUST);
		p.put(2,2,2,STUD);
		p.put(-2,1,-9,BREAK);
		p.box(1,1,-9,1,1,-8,BREAK);
		p.put(2,1,-10,Blocks.DARK_OAK_SLAB);
		p.put(-2,1,-8,SPAR);

		// Full support behind each ascending rail, even across chunk edges.
		for (int u:new int[]{-1,1}) {
			int x=-14+u;
			for (int v=-4;v<=0;v++) {
				int floor=v< -2?1:v== -2?2:v== -1?3:4;
				p.box(u,1,v,u,floor,v,v<0?BREAK:Blocks.OBSIDIAN);
				rail(c,x,floor+1,46+v,v== -4 || v==0?RailShape.NORTH_SOUTH:RailShape.ASCENDING_SOUTH);
			}
			if (u<0) {
				rail(c,x,5,47,RailShape.NORTH_SOUTH);
				rail(c,x,5,48,RailShape.ASCENDING_SOUTH);
				rail(c,x,6,49,RailShape.NORTH_SOUTH);
				rail(c,x,6,50,RailShape.NORTH_SOUTH);
			} else {
				rail(c,x,5,47,RailShape.NORTH_EAST);
				rail(c,x+1,5,47,RailShape.EAST_WEST);
			}
		}
		p.put(3,1,-2,Blocks.OBSIDIAN);
		p.put(4,1,-2,Blocks.BLACKSTONE);
		p.put(3,2,-2,Blocks.SOUL_LANTERN);
		p.put(4,1,-1,Blocks.BARREL);
		p.put(3,1,-1,Blocks.CHEST);
		p.box(4,1,2,6,1,2,BREAK);
		p.box(5,1,1,5,1,3,BREAK);
		p.put(5,1,2,STUD);
		p.box(3,1,1,3,1,3,SPAR);
		p.box(7,1,1,7,1,3,SPAR);
		p.box(4,1,0,6,1,0,SPAR);
		p.box(4,1,4,6,1,4,SPAR);
		p.put(6,1,5,Blocks.DARK_OAK_SLAB);
		p.put(2,1,5,Blocks.COBBLED_DEEPSLATE_SLAB);
		p.put(-4,1,0,Blocks.BLACKSTONE);
		p.put(-5,1,-1,Blocks.CHIPPED_ANVIL);
	}

	private static void rail(KingdomCanvas c,int x,int y,int z,RailShape shape) {
		c.state(x,y,z,Blocks.RAIL.defaultBlockState().setValue(BlockStateProperties.RAIL_SHAPE,shape));
	}

	private static void watch(KingdomCanvas c) {
		for (int z=19;z<=29;z++) for (int x=-47;x<=-37;x++) {
			int a=Math.abs(x+42),b=Math.abs(z-24);
			if (a+b>8) continue;
			int ht=14-(int)Math.round(.39*(x+42)+.55*(z-24));
			if (a==5 || b==5) ht=3+(8-a-b);
			if (a==4 || b==4) ht+=2;
			if (a<3 && b<3) continue;
			c.box(x,1,z,x,ht,z,a==4||b==4?RUBY:INK);
			if (ht>=6) c.put(x,6,z,PALE);
			if (ht>=12) c.put(x,12,z,Blocks.CHISELED_QUARTZ_BLOCK);
			if (ht>=14 && a==3 && b==1) {
				c.box(x,9,z,x,11,z,Blocks.TINTED_GLASS);
				c.put(x,10,z,Blocks.OCHRE_FROGLIGHT);
			}
			if (a==4 && b==4) c.put(x,ht+1,z,SHOE);
		}
		c.box(-42,1,27,-41,4,29,Blocks.AIR);
		c.box(-43,4,27,-40,4,29,SPAR);
		c.box(-42,1,22,-42,13,22,POST);
		for (int y=1;y<=13;y++) c.state(-42,y,23,Blocks.LADDER.defaultBlockState()
				.setValue(BlockStateProperties.HORIZONTAL_FACING,SOUTH));
		c.box(-44,13,24,-40,13,26,BREAK);
		c.put(-44,14,25,Blocks.SOUL_LANTERN);
		c.put(-41,14,26,Blocks.CHEST);
		c.box(-45,8,20,-39,8,20,SPAR);
		c.box(-40,9,22,-37,14,26,LEAD);
		c.box(-39,10,21,-37,13,27,INK);
		c.box(-37,10,22,-36,13,26,RUST);
		c.box(-36,11,23,-35,12,25,STUD);
		// Alternate vertical and horizontal links. At the gate the fourth
		// shackle has split in two, leaving the ends hanging over the pit.
		link(c,-32,12,true,false);
		link(c,-25,11,false,false);
		link(c,-18,10,true,false);
		link(c,-11,9,false,true);
		c.box(-12,4,27,-12,8,27,Blocks.IRON_CHAIN);
		c.put(-12,3,27,STUD);
		c.box(-13,6,21,-13,8,21,Blocks.IRON_CHAIN);
		soul(c,-13,5,21);
	}

	private static void link(KingdomCanvas c,int x,int y,boolean upright,boolean torn) {
		for (int i=-5;i<=5;i++) for (int j=-3;j<=3;j++) {
			int a=Math.abs(i),b=Math.abs(j);
			if (a+b>6 || !(a>=4 || b>=2)) continue;
			if (torn && (i>1 || i==1 && j<0)) continue;
			Block steel=a==3 && b==3?RUST:a==5 || b==3?INK:
					(i+j)%3==1?Blocks.POLISHED_BASALT:Blocks.DEEPSLATE_BRICKS;
			if (upright) c.box(x+i,y+j,23,x+i,y+j,24,steel);
			else c.box(x+i,y,24+j,x+i,y+1,24+j,steel);
		}
	}
}
