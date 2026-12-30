package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.powers.realm.worldgen.RealmLandscape.hash;

/** A level floor on a battered stone drum. Water leaves by the copper
 * scuppers. The clear vault meets the second course of the white curb. */
final class PineCourt {
	private static final Block BRONZE=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block GRATE=Blocks.COPPER_GRATE.waxed().weathered();
	private static final Block CAP=Blocks.CHISELED_COPPER.waxed().weathered();

	private PineCourt() {}

	static void paint(KingdomCanvas c) {
		for (int x=Math.max(c.minX,-25);x<=Math.min(c.minX+15,25);x++)
			for (int z=Math.max(c.minZ,-25);z<=Math.min(c.minZ+15,25);z++) {
				int d=x*x+z*z;
				if (d>25*25) continue;
				drum(c,x,z,d);
				if (d<=400) paving(c,x,z,d);
				else curb(c,x,z,d);
				if (d<507) glass(c,x,z,d);
			}
		for (int rot=0;rot<4;rot++) {
			var side=new KingdomLot(c,0,0,rot);
			if (side.near(-14,18,15,26)) {
				if (rot!=0) pier(side.at(0,24,0));
				drain(side.at(-10,22,0));
				drain(side.at(10,22,0));
			}
		}
		for (int i=0;i<5;i++) {
			var at=PineRing.station(i);
			mark(c,at.getX()-PineRing.CENTRE.getX(),at.getZ()-PineRing.CENTRE.getZ());
		}
		c.put(0,87,17,Blocks.CHISELED_STONE_BRICKS);
		c.state(0,88,17,Blocks.STONE_BUTTON.defaultBlockState()
				.setValue(BlockStateProperties.ATTACH_FACE,AttachFace.FLOOR)
				.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.NORTH));
	}

	private static void drum(KingdomCanvas c,int x,int z,int d) {
		int ground=PineRing.ground(x,z);
		if (d<=20*20) {
			c.box(x,85,z,x,86,z,Blocks.STONE);
			return;
		}
		int h=d>24*24 ? 80 : d>23*23 ? 84 : 86;
		if (ground>h) c.box(x,h+1,z,x,ground,z,Blocks.AIR);
		int foot=Math.min(ground,78);
		boolean damp=hash(x,z)%7<3;
		c.box(x,foot,z,x,78,z,damp ? Blocks.MOSSY_COBBLESTONE : Blocks.COBBLESTONE);
		c.box(x,79,z,x,80,z,Blocks.TUFF_BRICKS);
		if (h>=84) {
			c.box(x,81,z,x,83,z,damp ? Blocks.MOSSY_STONE_BRICKS : Blocks.STONE_BRICKS);
			c.put(x,84,z,Blocks.POLISHED_ANDESITE);
		}
		if (h==86) {
			c.put(x,85,z,Blocks.STONE_BRICKS);
			c.put(x,86,z,Blocks.SMOOTH_STONE);
		}
	}

	private static void paving(KingdomCanvas c,int x,int z,int d) {
		int a=Math.max(Math.abs(x),Math.abs(z)),b=Math.min(Math.abs(x),Math.abs(z));
		Block tile=Blocks.STONE_BRICKS;
		if (d>320 && d<=358) tile=Blocks.POLISHED_ANDESITE;
		if (d>358 && (b==0 || a-b==1)) tile=BRONZE;
		if (d>378 && b>=7 && hash(x,z)%5==0) tile=Blocks.CRACKED_STONE_BRICKS;
		if (d>=104 && d<122 && b>1) tile=Blocks.SMOOTH_STONE;
		// The four compass points meet in a small, flush, backlit boss.
		if (a+b<=4) {
			tile=a==0 || b==1 && a==1 ? Blocks.POLISHED_ANDESITE : b==0 ? BRONZE : Blocks.SMOOTH_STONE;
			if (a==2 && b==0) {
				c.put(x,86,z,Blocks.SEA_LANTERN);
				tile=Blocks.STAINED_GLASS.white();
			}
		}
		c.put(x,87,z,tile);
	}

	private static void mark(KingdomCanvas c,int x,int z) {
		if (!c.near(x-1,z-1,x+1,z+1)) return;
		for (int u=-1;u<=1;u++) for (int v=-1;v<=1;v++) {
			int r=Math.abs(u)+Math.abs(v);
			c.put(x+u,87,z+v,r==0 ? Blocks.CHISELED_STONE_BRICKS :
					r==1 ? Blocks.SMOOTH_STONE : Blocks.POLISHED_ANDESITE);
		}
	}

	private static void curb(KingdomCanvas c,int x,int z,int d) {
		if (d>24*24 || z>=18 && Math.abs(x)<=3) return;
		boolean bond=(Math.abs(x)==0 || Math.abs(z)==0 || Math.abs(x)==Math.abs(z));
		if (d>23*23) {
			c.put(x,85,z,bond ? CAP : Blocks.ANDESITE);
			c.put(x,86,z,Blocks.QUARTZ_SLAB);
			return;
		}
		c.put(x,87,z,Blocks.QUARTZ_BLOCK);
		c.put(x,88,z,d<=21*21 ? Blocks.SMOOTH_QUARTZ_SLAB : Blocks.SMOOTH_QUARTZ);
		if (d>21*21) c.put(x,89,z,bond ? Blocks.CHISELED_QUARTZ_BLOCK : Blocks.QUARTZ_BLOCK);
	}

	private static int crown(int d) {
		return 88+(int)Math.sqrt(Math.max(0,506.25-d));
	}

	private static void glass(KingdomCanvas c,int x,int z,int d) {
		int top=crown(d);
		if (top<90) return;
		// Two adjacent glass columns share one course even at the steepest pitch.
		int neighbour=d+2*Math.max(Math.abs(x),Math.abs(z))+1;
		int start=Math.max(90,crown(neighbour));
		if (z>=18 && Math.abs(x)<=3) start=Math.max(start,96);
		if (start<=top) c.box(x,start,z,x,top,z,Blocks.GLASS);
	}

	private static void pier(KingdomLot p) {
		p.box(-1,78,0,1,84,1,Blocks.TUFF_BRICKS);
		p.box(0,78,2,0,81,2,Blocks.MOSSY_STONE_BRICKS);
		p.stair(0,82,2,Blocks.STONE_BRICK_STAIRS,Direction.NORTH);
		p.box(-1,84,0,1,85,1,Blocks.POLISHED_ANDESITE);
		p.box(-1,86,0,1,86,1,Blocks.SMOOTH_QUARTZ_SLAB);
		p.box(0,85,0,0,86,1,Blocks.QUARTZ_PILLAR);
		p.put(0,87,0,Blocks.CHISELED_QUARTZ_BLOCK);
		p.put(0,86,1,CAP);
		p.put(0,87,1,Blocks.QUARTZ_SLAB);
	}

	private static void drain(KingdomLot p) {
		// A dry stone throat, with a grating set well back from the parapet.
		p.box(-2,78,-2,2,84,0,Blocks.STONE_BRICKS);
		p.box(-1,79,0,1,82,0,Blocks.AIR);
		p.box(-1,79,-1,1,82,-1,GRATE);
		p.box(-1,79,-2,1,81,-2,Blocks.DEEPSLATE_BRICKS);
		p.put(0,82,-2,Blocks.OCHRE_FROGLIGHT);
		p.put(0,83,0,Blocks.CHISELED_STONE_BRICKS);
		p.put(0,84,0,CAP);
		for (int s:new int[]{-1,1}) {
			p.box(2*s,76,0,2*s,79,1,Blocks.MOSSY_COBBLESTONE);
			p.stair(2*s,80,1,Blocks.COBBLESTONE_STAIRS,Direction.NORTH);
			p.corbel(s,82,0,Blocks.STONE_BRICK_STAIRS,s<0 ? Direction.WEST : Direction.EAST);
			p.stair(2*s,85,0,Blocks.STONE_BRICK_STAIRS,Direction.NORTH);
		}
		p.box(-1,78,1,1,78,1,Blocks.MOSSY_STONE_BRICK_SLAB);
	}
}
