package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.WallSide;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** The porter cut into the lintel of the Great Library. The old ruby light to his right is broken. */
final class LibrarySentry {
	private static final Block HEART=Blocks.STRIPPED_OAK_WOOD, BARK=Blocks.OAK_WOOD;
	private static final Block AMBER=Blocks.STRIPPED_SPRUCE_WOOD, INK=Blocks.STRIPPED_DARK_OAK_WOOD;
	private static final Block SUN=Blocks.OAK_STAIRS, MID=Blocks.SPRUCE_STAIRS, SHADE=Blocks.DARK_OAK_STAIRS;
	private static final Block PEG=Blocks.CHISELED_COPPER.waxed().exposed();
	private static final Block CARVED=Blocks.CHISELED_STONE_BRICKS, ASH=Blocks.POLISHED_TUFF;
	private static final Block MOSS=Blocks.MOSSY_STONE_BRICKS, SPLIT=Blocks.CRACKED_STONE_BRICKS;
	private static final Block STEP=Blocks.STONE_BRICK_STAIRS;

	private LibrarySentry() {}

	static void paint(KingdomCanvas c) {
		var p=new KingdomLot(c,0,0,0);
		if (c.near(-20,34,-9,41)) breach(p);
		if (!c.near(-9,41,9,47)) return;
		for (int s:CrownLandmarks.SIDES) {
			rail(p,s);
			spring(p,s);
		}
		mask(p);
		weather(p);
	}

	// Two short stone rails leave the street across the top landing open.
	// The only verdigris seal sits beneath the lantern on the east leaf.
	private static void rail(KingdomLot p,int s) {
		int x=7*s;
		p.box(5*s,1,42,8*s,1,42,ASH);
		p.put(5*s,1,42,CARVED);
		if (s>0) {
			p.put(5,2,42,Blocks.CHISELED_COPPER.waxed().weathered());
			p.put(5,3,42,Blocks.LANTERN);
		} else {
			p.put(-5,2,42,MOSS);
			p.put(-5,3,42,Blocks.POTTED_FERN);
		}
		p.stair(6*s,2,42,STEP,s<0?WEST:EAST);
		p.box(x,1,43,x,1,46,Blocks.TUFF_BRICKS);
		p.box(x,2,42,x,2,43,s<0?SPLIT:CARVED);
		p.stair(x,3,43,Blocks.POLISHED_TUFF_STAIRS,NORTH);
		p.put(x,3,42,Blocks.POLISHED_TUFF_SLAB);
		for (int z=44;z<=45;z++) {
			var wall=s<0 && z==44?Blocks.MOSSY_STONE_BRICK_WALL:Blocks.STONE_BRICK_WALL;
			p.c.state(x,2,z,wall.defaultBlockState().setValue(BlockStateProperties.UP,false)
					.setValue(BlockStateProperties.NORTH_WALL,WallSide.LOW)
					.setValue(BlockStateProperties.SOUTH_WALL,WallSide.LOW));
		}
		p.put(x,2,46,CARVED);
		p.put(x,3,46,s<0?Blocks.MOSSY_STONE_BRICK_SLAB:Blocks.POLISHED_ANDESITE_SLAB);
		p.stair(8*s,1,43,s<0?Blocks.MOSSY_STONE_BRICK_STAIRS:STEP,NORTH);
	}

	private static void spring(KingdomLot p,int s) {
		Direction inward=s<0?EAST:WEST;
		int x=s*8;
		p.box(x,2,42,x,9,42,BARK);
		p.box(x,2,43,x,4,43,ASH);
		p.put(x,3,43,CARVED);
		p.stair(x,5,43,STEP,NORTH);
		p.put(x,6,42,PEG);
		p.corbel(x,8,43,STEP,NORTH);
		p.box(x,9,42,x,11,43,Blocks.STONE_BRICKS);
		p.put(x,10,43,Blocks.CHISELED_TUFF_BRICKS);
		p.corbel(x,10,44,Blocks.POLISHED_TUFF_STAIRS,NORTH);
		p.box(s*7,11,42,x,12,44,ASH);
		p.stair(x,13,44,STEP,NORTH);
		p.corbel(s*7,10,43,SHADE,inward.getOpposite());
		p.box(s*7,13,41,s*7,20,42,BARK);
		p.box(x,13,42,x,18,43,Blocks.TUFF_BRICKS);
		p.stair(x,19,43,STEP,NORTH);
		p.put(x,19,42,Blocks.STONE_BRICKS);
		p.stair(x,20,42,STEP,inward);
		p.put(x,16,44,CARVED);
		p.stair(x,17,44,STEP,NORTH);
		p.corbel(x,15,44,STEP,NORTH);
		p.corbel(s*9,11,42,STEP,inward);
		p.put(s*9,12,42,s<0?MOSS:CARVED);
		p.stair(s*9,13,42,STEP,inward);
	}

	// The upper courses lean out over the lower ones. From the stair the
	// reader sees the undersides of the eyes as well as the two pale slits.
	private static void mask(KingdomLot p) {
		p.box(-6,12,42,6,18,42,INK);
		p.box(-5,13,43,5,18,43,AMBER);
		p.box(-4,15,43,4,17,44,INK);
		p.box(-5,19,42,5,19,44,BARK);
		for (int s:CrownLandmarks.SIDES) {
			Direction out=s<0?WEST:EAST;
			int a=2*s,b=3*s,d=4*s;
			// The ringed ends of two tenons, with locks of sapwood curling under the sill.
			p.box(6*s,11,42,6*s,18,43,BARK);
			p.box(7*s,13,43,7*s,17,43,AMBER);
			p.put(7*s,15,44,PEG);
			p.box(6*s,12,44,6*s,16,44,AMBER);
			p.c.state(6*s,17,44,Blocks.OAK_LOG.defaultBlockState()
					.setValue(BlockStateProperties.AXIS,Direction.Axis.Z));
			p.corbel(6*s,11,44,MID,NORTH);
			p.corbel(5*s,10,42,SHADE,out);
			p.box(5*s,11,42,5*s,12,43,AMBER);
			p.box(5*s,13,44,5*s,17,44,HEART);
			p.corbel(5*s,12,44,SUN,NORTH);
			p.stair(5*s,18,44,SUN,out);
			p.corbel(d,10,43,MID,out);
			p.box(d,11,42,d,13,43,HEART);
			p.put(d,14,43,AMBER);
			p.corbel(d,14,44,MID,NORTH);
			p.stair(d,15,44,SUN,out);
			p.put(d,16,44,Blocks.DARK_OAK_WOOD);
			p.corbel(b,11,42,SHADE,out);
			p.put(b,12,43,INK);
			p.corbel(b,13,44,SUN,out.getOpposite());
			p.put(b,14,44,HEART);
			p.stair(b,15,44,MID,NORTH);

			// The inside ends of the brows drop half a tread over the sockets.
			p.box(a,16,44,b,16,44,Blocks.PEARLESCENT_FROGLIGHT);
			p.put(a,15,44,Blocks.DARK_OAK_SLAB);
			p.corbel(s,17,45,MID,NORTH);
			p.corbel(a,17,45,SHADE,out.getOpposite());
			p.box(s,18,44,b,18,45,HEART);
			p.stair(a,19,45,MID,NORTH);
			p.corbel(b,17,45,MID,NORTH);
			p.put(d,18,44,AMBER);
			p.stair(d,18,45,SUN,NORTH);
			p.stair(d,19,45,SHADE,out);

			// Split crest. Leave the seven coloured lights visible between the tips.
			p.box(5*s,19,42,7*s,19,43,BARK);
			p.box(d,20,42,6*s,20,43,AMBER);
			p.put(6*s,19,44,HEART);
			p.corbel(6*s,18,44,MID,NORTH);
			p.put(5*s,20,44,PEG);
			p.stair(5*s,21,43,SUN,out);
			p.put(6*s,21,43,BARK);
			p.stair(6*s,22,43,MID,out);
			p.stair(7*s,21,42,SHADE,out.getOpposite());

			// Split lower lip, whiskers and the hollow under the projecting nose.
			p.corbel(a,12,43,SHADE,NORTH);
			p.stair(a,13,44,MID,out.getOpposite());
			p.put(a,14,44,AMBER);
			p.put(s,12,43,HEART);
			p.corbel(s,11,42,MID,out);
			p.put(s,14,44,INK);
			p.corbel(s,14,45,SHADE,NORTH);
			p.put(s,15,45,AMBER);
			p.stair(s,16,45,SUN,out.getOpposite());
		}
		p.put(0,19,45,PEG);
		p.box(0,15,44,0,18,45,HEART);
		p.box(0,15,46,0,16,46,HEART);
		p.stair(0,17,46,SUN,NORTH);
		p.stair(0,16,47,SUN,NORTH);
		p.corbel(0,15,47,MID,NORTH);
		p.box(0,14,44,0,14,46,AMBER);
		p.put(0,13,43,Blocks.DARK_OAK_WOOD);
		p.put(0,12,43,AMBER);
		p.corbel(0,11,43,MID,NORTH);
	}

	private static void weather(KingdomLot p) {
		p.put(-8,2,43,MOSS);
		p.put(-8,4,43,SPLIT);
		p.put(-8,11,44,MOSS);
		p.put(-7,11,44,SPLIT);
		p.put(-8,12,44,Blocks.MOSS_BLOCK);
		p.put(-9,13,42,Blocks.AZALEA_LEAVES);
		p.put(-9,12,43,Blocks.OAK_LEAVES);
		trail(p,-9,11,43,6);
		p.put(-7,10,44,Blocks.COBWEB);
		p.put(8,14,43,SPLIT);
		p.put(8,17,43,MOSS);
		p.put(7,18,43,Blocks.OAK_LEAVES);
		p.put(7,18,44,Blocks.AZALEA_LEAVES);
		trail(p,7,17,44,2);
		p.put(5,11,44,Blocks.COBWEB);
	}

	// Down from the ledge, with a mature tip so no tendril can grow into a doorway.
	private static void trail(KingdomLot p,int x,int start,int z,int n) {
		for (int i=0;i<n-1;i++) p.put(x,start-i,z,Blocks.CAVE_VINES_PLANT);
		p.c.state(x,start-n+1,z,Blocks.CAVE_VINES.defaultBlockState().setValue(BlockStateProperties.AGE_25,25));
	}

	// Read up from the sill. The fracture runs out through the eastern jamb.
	// The short lengths of red pane are still set into one side of the lead.
	private static final String[] RUBY={
			"rcr<..>cr",
			"roor..>or",
			"rrc<..rrr",
			"orrr--ror",
			"rorc##-ro",
			"rrr#o#r-r",
			"ro#r#rrr-",
			"r#rc#cr#r",
			"r#r###r#r"
	};

	private static void breach(KingdomLot p) {
		p.box(-18,3,36,-10,11,38,Blocks.AIR);
		for (int row=0;row<RUBY.length;row++) for (int col=0;col<RUBY[row].length();col++) {
			int x=col-18,y=row+3;
			char mark=RUBY[row].charAt(col);
			if (mark=='.') continue;
			if (mark=='#') {
				p.box(x,y,36,x,y,37,INK);
				p.put(x,y,38,x==-14?AMBER:Blocks.CUT_COPPER.waxed().unaffected());
			} else if (mark=='<' || mark=='>' || mark=='-') {
				p.c.state(x,y,37,Blocks.STAINED_GLASS_PANE.red().defaultBlockState()
						.setValue(BlockStateProperties.WEST,mark!='>').setValue(BlockStateProperties.EAST,mark!='<'));
			} else {
				p.put(x,y,37,mark=='o'?Blocks.STAINED_GLASS.orange()
						:mark=='c'?Blocks.STAINED_GLASS.pink():Blocks.STAINED_GLASS.red());
				if (y==3 || mark=='c') p.put(x,y,36,Blocks.OCHRE_FROGLIGHT);
			}
		}

		// The old outside tread at Z 40 is still usable. The porters
		// have propped two oak steps against the back of the opening.
		for (int x=-14;x<=-13;x++) {
			p.box(x,3,39,x,5,39,Blocks.AIR);
			p.stair(x,2,39,x==-14?STEP:Blocks.MOSSY_STONE_BRICK_STAIRS,NORTH);
			p.put(x,2,38,x==-14?SPLIT:ASH);
			p.put(x,2,36,AMBER);
			p.put(x,1,35,INK);
			p.stair(x,2,35,SUN,SOUTH);
			p.stair(x,1,34,SUN,SOUTH);
		}
		p.put(-15,2,39,MOSS);
		p.stair(-15,3,39,Blocks.MOSSY_STONE_BRICK_STAIRS,WEST);
		p.put(-12,2,39,SPLIT);
		p.put(-12,3,39,Blocks.STONE_BRICK_SLAB);
		p.shutter(-14,7,39,Blocks.DARK_OAK_TRAPDOOR);
		p.put(-15,8,39,Blocks.COBWEB);

		// A split drip course holds a little soil above the missing panes.
		p.box(-19,10,39,-17,10,39,MOSS);
		p.box(-19,11,38,-16,11,39,Blocks.STONE_BRICKS);
		p.corbel(-19,9,39,STEP,NORTH);
		p.put(-18,10,40,Blocks.OAK_LEAVES);
		p.put(-17,10,40,Blocks.AZALEA_LEAVES);
		p.put(-18,11,40,Blocks.MOSS_BLOCK);
		p.put(-18,12,40,Blocks.FERN);
		p.put(-16,11,39,SPLIT);
		p.put(-16,12,39,Blocks.MOSS_CARPET);
		trail(p,-18,9,40,6);
		trail(p,-17,9,40,2);
		trail(p,-16,10,39,5);
		p.box(-10,9,38,-9,9,39,BARK);
		p.put(-10,10,39,Blocks.MOSS_CARPET);
		p.put(-10,9,40,Blocks.OAK_LEAVES);
		p.put(-11,9,40,Blocks.AZALEA_LEAVES);
		trail(p,-11,8,40,4);
	}
}
