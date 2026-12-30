package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;

/** The instrument maker's gallery under the public ferry court. Its sighting
 * rail faces south, with clear space above each cap for a private projection. */
public final class LensVault {
	public static final BlockPos DESK=new BlockPos(ColourKingdom.HUB_X+7,54,ColourKingdom.HUB_Z-44);
	public static final BlockPos CHEST=DESK.offset(-17,1,-2);
	public static final Block COUNTER=Blocks.CHISELED_COPPER.waxed().exposed();
	private static final Block COPPER=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block SMOKE=Blocks.POLISHED_TUFF;
	private static final Block BRICK=Blocks.STONE_BRICKS;
	private static final Block SILVER=Blocks.POLISHED_ANDESITE;
	private static final Block SEAL=Blocks.CHISELED_STONE_BRICKS;
	private static final Block BEAM=Blocks.STRIPPED_DARK_OAK_WOOD;
	private static final Block LAMP=Blocks.OCHRE_FROGLIGHT;
	private static final int[] SIDES={-1,1};

	private LensVault() {}

	public static BlockPos socket(ColourKingdom k) {
		return DESK.offset(3*(k.ordinal()-3),2,-4);
	}

	public static boolean intact(Level level,ColourKingdom k) {
		var p=socket(k);
		if (!level.hasChunk(p.getX()>>4,p.getZ()>>4)
				|| !level.getBlockState(p).is(FerryStand.wool(k))
				|| !level.getBlockState(p.below()).is(Blocks.COBBLESTONE_WALL)) return false;
		var cap=level.getBlockState(p.above());
		var rod=level.getBlockState(p.above(4));
		return cap.is(Blocks.SMOOTH_STONE_SLAB) && cap.getValue(BlockStateProperties.SLAB_TYPE)==SlabType.BOTTOM
				&& level.getBlockState(p.above(2)).isAir() && level.getBlockState(p.above(3)).isAir()
				&& rod.is(Blocks.END_ROD) && rod.getValue(BlockStateProperties.FACING)==Direction.DOWN;
	}

	public static boolean key(BlockPos pos) {
		return DESK.getY()==pos.getY() && DESK.distManhattan(pos)<=1;
	}

	public static boolean plate(Level level,BlockPos pos) {
		return key(pos) && level.getBlockState(pos).is(DESK.equals(pos)?COUNTER:COPPER);
	}

	static void paint(KingdomCanvas c) {
		if (!c.near(-11,-52,19,-30)) return;
		if (c.near(-5,-52,19,-40)) {
			room(c);
			for (var k:ColourKingdom.ALL) casework(c,k);
			rails(c);
		}
		if (c.near(-11,-50,-3,-42)) workshop(c);
		if (c.near(5,-41,12,-30)) descent(c);
	}

	private static void descent(KingdomCanvas c) {
		// The fence ends at -29. Leave the full cross lane on the next row.
		c.box(5,1,-30,12,2,-30,Blocks.AIR);
		for (int x=5;x<=12;x++) c.put(x,0,-30,x==8?SEAL:x==10?Blocks.MOSSY_STONE_BRICKS:BRICK);
		for (int i=0;i<10;i++) {
			int z=-31-i,y=-i;
			c.box(5,y-1,z,8,y-1,z,SMOKE);
			c.box(6,y+1,z,7,y+3,z,Blocks.AIR);
			for (int x=6;x<=7;x++) c.stair(x,y,z,Blocks.STONE_BRICK_STAIRS,Direction.SOUTH);
			if (i>=4 && i<9) c.box(6,y+4,z,7,y+4,z,i==4?COUNTER:SILVER);
			for (int x:new int[]{5,8}) {
				c.box(x,y,z,x,Math.min(0,y+4),z,BRICK);
				if (i==3 || i==7) {
					c.put(x,y+1,z,LAMP);
					c.put(x,y+2,z,SEAL);
				}
			}
		}
		// A stone lip prevents walking off the deep side. The tiny white rod
		// on the post echoes the lights over the seven working mounts.
		for (int x:new int[]{5,8}) {
			c.box(x,1,-34,x,2,-31,Blocks.AIR);
			c.put(x,0,-31,COPPER);
			c.box(x,1,-34,x,1,-32,Blocks.STONE_BRICK_SLAB);
			c.put(x,1,-34,SEAL);
		}
		c.box(6,0,-35,7,1,-35,BRICK);
		c.box(6,2,-35,7,2,-35,Blocks.AIR);
		c.box(6,1,-34,7,2,-33,Blocks.AIR);
		c.put(5,2,-34,Blocks.END_ROD);
		c.put(8,2,-34,Blocks.STONE_BRICK_SLAB);
		c.box(6,-9,-41,7,-6,-41,Blocks.AIR);
	}

	private static void room(KingdomCanvas c) {
		c.box(-5,-10,-52,19,-3,-40,BRICK);
		c.box(-4,-9,-51,18,-4,-41,Blocks.AIR);
		for (int x=Math.max(-4,c.minX);x<=Math.min(18,c.minX+15);x++) {
			for (int z=-51;z<=-41;z++) {
				int w=Math.abs(x-7),d=Math.abs(z+46);
				Block plate=d==5 || w==11 ? SMOKE : d==4 || w==10 ? SILVER
						: z==-46 || z==-43 ? Blocks.SMOOTH_STONE
						: w%3==0 || z==-48 ? Blocks.IRON_BLOCK : Blocks.SMOOTH_STONE;
				c.put(x,-10,z,plate);
			}
			for (int z:new int[]{-52,-40}) {
				c.put(x,-9,z,(x+5)%3==0 ? SEAL : LAMP);
				c.put(x,-8,z,SILVER);
			}
		}
		for (int wall:new int[]{-5,19}) {
			c.box(wall,-9,-51,wall,-9,-41,LAMP);
			c.box(wall,-8,-51,wall,-8,-41,SILVER);
			for (int z:new int[]{-51,-46,-41}) {
				c.box(wall,-9,z,wall,-4,z,SMOKE);
				c.put(wall,-7,z,SEAL);
			}
		}
		// The inset instrument sits on the centreline, low enough for two players
		// to pass while using it. The little notches point directly at the stands.
		for (int side:SIDES) {
			c.put(7+side,-10,-44,COPPER);
			c.put(7,-10,-44+side,COPPER);
		}
		c.put(7,-11,-44,Blocks.GOLD_BLOCK);
		c.put(7,-10,-44,COUNTER);
		c.box(5,-5,-40,8,-5,-40,SMOKE);
		c.box(6,-5,-40,7,-5,-40,COUNTER);
	}

	private static void casework(KingdomCanvas c,ColourKingdom k) {
		int x=socket(k).getX()-ColourKingdom.HUB_X;
		c.put(x,-10,-46,COUNTER);
		c.put(x,-10,-48,SEAL);
		c.put(x,-9,-48,Blocks.COBBLESTONE_WALL);
		c.put(x,-8,-48,FerryStand.wool(k));
		c.put(x,-7,-48,Blocks.SMOOTH_STONE_SLAB);
		c.put(x,-3,-48,COUNTER);
		c.state(x,-4,-48,Blocks.END_ROD.defaultBlockState().setValue(BlockStateProperties.FACING,Direction.DOWN));
		// Backlit samples, recessed two blocks behind the wool. Shoulder lights
		// pick out the matching colour at both ends of the aisle.
		c.put(x,-7,-52,LAMP);
		c.put(x,-7,-51,CrystalTreasury.lens(k));
		c.put(x,-8,-51,SEAL);
		c.put(x,-6,-51,SEAL);
		c.put(x,-9,-51,SMOKE);
		c.box(x,-5,-51,x,-4,-51,SILVER);
		for (int s:SIDES) {
			c.put(x+s,-7,-52,(k.ordinal()+s)%3==0?Blocks.CRACKED_STONE_BRICKS:BRICK);
			c.put(x+s,-6,-51,Blocks.STONE_BRICK_SLAB);
		}
	}

	private static void rails(KingdomCanvas c) {
		for (int z:new int[]{-50,-43}) c.box(-4,-4,z,18,-4,z,SMOKE);
		for (int x:new int[]{-4,2,12,18}) {
			c.box(x,-4,-51,x,-4,-41,BRICK);
			for (int s:SIDES) {
				int z=-46+5*s;
				c.box(x,-9,z,x,-6,z,SILVER);
				c.put(x,-8,z,SEAL);
				c.put(x,-5,z,COPPER);
				c.put(x,-4,z,SMOKE);
				c.put(x,-5,z-s,Blocks.STONE_BRICK_SLAB);
			}
		}
		// An instrument bench in the east bay, and two recessed chart lockers.
		var p=new KingdomLot(c,18,-46,1);
		p.box(-2,-9,0,2,-9,0,BEAM);
		p.workstation(0,-8,0,Blocks.GRINDSTONE);
		p.workstation(-2,-9,0,Blocks.BARREL);
		p.put(2,-8,0,Blocks.LANTERN);
		p.box(-2,-6,0,2,-6,0,Blocks.DARK_OAK_SLAB);
		for (int x:new int[]{-1,15}) {
			c.box(x-1,-9,-41,x+1,-7,-41,Blocks.BOOKSHELF);
			c.box(x-1,-6,-41,x+1,-6,-41,Blocks.DARK_OAK_SLAB);
			c.put(x,-9,-41,BEAM);
			c.put(x,-8,-41,Blocks.CARTOGRAPHY_TABLE);
		}
	}

	private static void workshop(KingdomCanvas c) {
		// The shelves stand one pace off the wall. The inlay bends behind them,
		// into a little oak-panelled room for fitting and storing the originals.
		c.box(-11,-10,-50,-6,-4,-42,BRICK);
		c.box(-10,-9,-49,-6,-5,-43,Blocks.AIR);
		c.box(-10,-10,-49,-6,-10,-43,BEAM);
		c.box(-9,-10,-48,-7,-10,-44,Blocks.SPRUCE_PLANKS);
		c.box(-5,-9,-46,-5,-7,-45,Blocks.AIR);
		c.box(-5,-6,-46,-5,-6,-45,BEAM);
		c.box(-3,-9,-47,-3,-7,-45,Blocks.BOOKSHELF);
		c.box(-3,-6,-47,-3,-6,-45,Blocks.DARK_OAK_SLAB);
		c.box(-4,-10,-44,-3,-10,-44,COPPER);
		c.box(-4,-10,-46,-4,-10,-45,COPPER);
		c.box(-5,-10,-46,-5,-10,-45,COUNTER);
		c.put(-3,-7,-45,Blocks.CHISELED_BOOKSHELF);
		for (int z:new int[]{-49,-43}) {
			c.box(-10,-9,z,-6,-9,z,Blocks.SPRUCE_PLANKS);
			c.box(-10,-6,z,-6,-6,z,BEAM);
			c.box(-10,-8,z,-10,-7,z,Blocks.BOOKSHELF);
		}
		var bench=new KingdomLot(c,-8,-49,0);
		bench.workstation(0,-9,0,Blocks.CRAFTING_TABLE);
		bench.workstation(-1,-9,0,Blocks.BARREL);
		bench.put(1,-8,0,Blocks.POTTED_FERN);
		bench.put(-1,-8,0,Blocks.LANTERN);
		bench.box(0,-7,0,1,-7,0,Blocks.BOOKSHELF);
		var seat=new KingdomLot(c,-8,-43,2);
		seat.workstation(1,-9,0,Blocks.LOOM);
		seat.put(0,-8,0,Blocks.LANTERN);
		seat.stair(-1,-9,1,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
		seat.put(-2,-8,0,Blocks.FLOWER_POT);
		// Leave a full block of air over the lid, with a direct route east.
		var safe=new KingdomLot(c,-10,-46,3);
		safe.workstation(0,-9,0,Blocks.ENDER_CHEST);
		safe.box(-2,-6,0,2,-6,0,BEAM);
		safe.box(-1,-7,0,1,-7,0,Blocks.BOOKSHELF);
		for (int s:SIDES) {
			safe.box(2*s,-9,0,2*s,-7,0,BEAM);
			safe.put(s,-9,0,Blocks.DARK_OAK_PLANKS);
			safe.put(s,-8,0,s>0?Blocks.POTTED_RED_TULIP:Blocks.LANTERN);
		}
	}
}
