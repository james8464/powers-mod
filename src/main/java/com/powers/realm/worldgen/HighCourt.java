package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;

/** A ribbed stone nave flanked by working galleries, with timber lights and leaded windows. */
abstract class HighCourt extends CrownLandmarks {
	static final Block STONE = Blocks.STONE_BRICKS, BEAM = Blocks.DARK_OAK_WOOD;

	HighCourt(KingdomCanvas c) {
		super(c);
	}

	void hall(int w, Block roof) {
		if (!c.near(-w-4, -54, w+4, 26)) return;
		boolean library = c.index == 6;
		int eave = library ? 21 : 32;
		Block wall = c.index == 4 ? Blocks.SMOOTH_SANDSTONE : library ? Blocks.SPRUCE_PLANKS : STONE;
		paving(w, -50, 23, library ? Blocks.SPRUCE_PLANKS : Blocks.POLISHED_ANDESITE);
		for (int x = -w-2; x <= w+2; x++) {
			if (!c.near(x,-53,x,25)) continue;
			int y = eave + w - Math.abs(x);
			c.box(x,y,-53,x,y+1,25,roof);
			for (int rib=-50;rib<=22;rib+=12) c.box(x,y,rib,x,y+2,rib,c.base);
			for (int z : new int[]{-50,22}) {
				if (Math.abs(x) <= w) c.box(x,1,z,x,y,z,Math.abs(x)%10 == 0 ? BEAM : wall);
				int s = Integer.signum(z);
				c.box(x,y-1,z+s,x,y+2,z+2*s,BEAM);
			}
		}
		for (int s : SIDES) {
			c.box(w*s,1,-50,w*s,eave,22,wall);
			c.box((w+1)*s,1,-51,(w+1)*s,4,23,Blocks.COBBLESTONE);
			for (int z = -50; z <= 22; z += 12) {
				post((w+1)*s,z,0,eave-3,Blocks.COBBLESTONE);
				if (z < 22) window(w*s,z+6,9,eave-2,4,true);
			}
			for (int z : new int[]{-50,22}) {
				window(14*s,z,5,eave+5,4,false);
				window((w-6)*s,z,5,eave,3,false);
				post(8*s,z+Integer.signum(z),0,eave+6,STONE);
			}
			front(s,w,eave);
			gallery(s,w,library ? 6 : 8);
			councilSeat(s*13,-36);
		}
		window(0,-50,10,eave+12,6,false);
		window(0,22,19,eave+12,6,false);
		c.box(-6,1,22,6,11,22,Blocks.AIR);
		arch(0,10,22,7,false,Blocks.TUFF_BRICKS);
		for (int z = -44; z <= 16; z += 12) {
			for (int s : SIDES) {
				post(17*s,z,0,eave-3,Blocks.TUFF_BRICKS);
				for (int i=17;i<=w;i++) {
					int y=eave-3+3*(i-17)/(w-17);
					c.box(i*s,y-1,z,i*s,y,z,BEAM);
				}
				lantern(14*s,eave-2,z,8);
			}
			arch(0,eave-3,z,17,false,STONE);
			c.box(-17,eave-2,z,17,eave-2,z,BEAM);
			c.box(0,eave-1,z,0,eave+w,z,BEAM);
			// Keep the suspended brass rings above the sight line to the astrolabe.
			chandelier(0,eave-2,z,z < -29 ? 4 : c.index==5 && z==-20 ? 11 : eave-14);
		}
	}

	private void front(int s,int w,int eave) {
		int x=s*21;
		if (!c.near(s<0?-w:0,21,s<0?0:w,26)) return;
		for (int i=0;i<w;i++) {
			int peak=eave+w-i;
			if (i%5==0) c.box(i*s,peak-8,23,i*s,peak-1,23,BEAM);
			if (i<10) continue;
			for (int y=1;y<=3;y++) {
				int hash=RealmLandscape.hash(i*s,y);
				c.put(i*s,y,23,hash%5==0 ? Blocks.CRACKED_STONE_BRICKS : hash%3==1 ? Blocks.COBBLESTONE : STONE);
			}
			c.put(i*s,4,23,Blocks.POLISHED_TUFF);
		}
		c.box(x-1,1,23,x+1,eave+4,24,Blocks.TUFF_BRICKS);
		c.box(x-2,1,23,x+2,3,25,STONE);
		c.box(x-2,eave+3,23,x+2,eave+5,25,STONE);
		c.box(x-3,eave,25,x+3,eave,25,BEAM);
		lantern(x-3,eave,25,3);
		lantern(x+3,eave,25,3);
		Block cloth=c.index==6 ? Blocks.WOOL.purple() : c.index==4 ? Blocks.WOOL.lightBlue() : Blocks.WOOL.blue();
		for (int i=-2;i<=2;i++) {
			c.box(x+i,8+Math.abs(i),25,x+i,eave-1,25,cloth);
			c.put(x+i,eave-6+Math.abs(i),25,Blocks.WOOL.white());
			c.put(x+i,eave-2-Math.abs(i),25,Blocks.WOOL.white());
		}
	}

	private void gallery(int s, int w, int y) {
		c.box((w-11)*s,y,-49,(w-1)*s,y,21,Blocks.OAK_PLANKS);
		c.box((w-11)*s,y+1,-49,(w-11)*s,y+1,21,Blocks.DARK_OAK_FENCE);
		for (int z = -49; z <= 21; z++) {
			boolean beam = (z+50)%6==0;
			c.box((w-1)*s,1,z,(w-1)*s,y-1,z,beam ? BEAM : Blocks.BOOKSHELF);
			if ((z+50)%12<3 || (z+50)%12>9)
				c.box((w-1)*s,y+1,z,(w-1)*s,y+5,z,beam ? BEAM : Blocks.BOOKSHELF);
			if (!beam) continue;
			c.box((w-11)*s,1,z,(w-11)*s,y,z,BEAM);
			c.box((w-11)*s,y-1,z,(w-1)*s,y-1,z,BEAM);
			lantern((w-6)*s,y-1,z,2);
			c.put((w-11)*s,y+2,z,Blocks.LANTERN);
		}
		for (int z=-44;z<22;z+=12) galleryBay(s,w,y,z);
		for (int i = 1; i <= y; i++) {
			int z = 17-i;
			c.box((w-9)*s,1,z,(w-4)*s,y,z,Blocks.AIR);
			if (i>1) c.box((w-9)*s,1,z,(w-4)*s,i-1,z,STONE);
			for (int side : new int[]{w-10,w-3}) c.box(side*s,1,z,side*s,i, z,Blocks.TUFF_BRICKS);
			for (int x = w-9; x <= w-4; x++) c.stair(x*s,i,z,Blocks.STONE_BRICK_STAIRS,Direction.NORTH);
		}
	}

	// The coloured glass stays in the outer wall. Its hood and sill project
	// one block over the shelves, clear of the stairs and the inner railing.
	private void galleryBay(int s,int w,int deck,int z) {
		int x=(w-1)*s;
		if (!c.near(x,z-4,x,z+4)) return;
		Block dark=c.index==4 ? Blocks.DARK_PRISMARINE : c.index==5 ? Blocks.DEEPSLATE_BRICKS : BEAM;
		Block trim=c.index==4 ? Blocks.SMOOTH_QUARTZ : c.index==5 ? Blocks.POLISHED_ANDESITE : Blocks.CHERRY_PLANKS;
		Block lip=c.index==4 ? Blocks.QUARTZ_SLAB : c.index==5 ? Blocks.TUFF_BRICK_SLAB : Blocks.CHERRY_SLAB;
		int top=c.index==6 ? 19 : 30;
		for (int i=-4;i<=4;i++) {
			int d=Math.abs(i);
			int crown=top-2*d;
			c.box(x,crown,z+i,x,crown+1,z+i,d==0 ? c.trim : trim);
			c.put(x,crown+2,z+i,d==0 ? c.lamp : lip);
			if (d==4) c.box(x,deck+2,z+i,x,crown-1,z+i,dark);
			if (d<=3) c.put(x,deck+1,z+i,d==0 ? c.trim : lip);
			// A shallow cabinet below each light breaks the run of shelves.
			if (d>2) continue;
			c.put(x,1,z+i,dark);
			c.put(x,deck-2,z+i,trim);
			if (d==2) c.box(x,2,z+i,x,deck-3,z+i,dark);
			else if (d==1) c.box(x,2,z+i,x,deck-3,z+i,c.index==6 ? Blocks.STAINED_GLASS.pink() : c.glass);
			else c.put(x,3,z,c.lamp);
		}
	}

	private void councilSeat(int x, int z) {
		for (int h = 1; h <= 2; h++) {
			int r = 5-h;
			c.box(x-r,h,z-r,x+r,h,z+r,STONE);
			for (int i=-2; i<=2; i++) c.stair(x+i,h,z+r,Blocks.STONE_BRICK_STAIRS,Direction.NORTH);
		}
		for (int i = -2; i <= 2; i++) {
			c.box(x+i,3,z-1,x+i,9-Math.abs(i),z-1,Math.abs(i)==2 ? BEAM : c.roof);
			c.stair(x+i,3,z,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
			if (Math.abs(i)==2) {
				c.box(x+i,3,z,x+i,4,z+1,BEAM);
				c.put(x+i,5,z+1,Blocks.LANTERN);
			}
			c.put(x+i,9-Math.abs(i),z-1,c.trim);
			if (Math.abs(i)<=1) c.put(x+i,4,z-1,c.accent);
		}
	}

	void lantern(int x,int ceiling,int z,int drop) {
		c.box(x,ceiling-drop+1,z,x,ceiling-1,z,Blocks.IRON_CHAIN);
		c.state(x,ceiling-drop,z,Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING,true));
	}

	void window(int x,int z,int bottom,int peak,int radius,boolean side) {
		Block accent = c.index==6 ? Blocks.STAINED_GLASS.pink()
				: c.index==5 ? Blocks.STAINED_GLASS.lightBlue() : Blocks.STAINED_GLASS.blue();
		for (int i=-radius; i<=radius; i++) {
			int a=x+(side?0:i), b=z+(side?i:0);
			if (!c.near(a,b,a,b)) continue;
			int top=peak-2*Math.abs(i);
			c.box(a,bottom-1,b,a,top+1,b,BEAM);
			if (Math.abs(i)==radius) continue;
			for (int y=bottom; y<top; y++) {
				boolean lead = (y+i)%6==0 || (y-i)%6==0;
				c.put(a,y,b,lead ? Blocks.TINTED_GLASS : i==0 && y%6==3 ? c.lamp
						: ((y+Math.abs(i))/6)%2==0 ? c.glass : accent);
			}
		}
		HallGlass.gallery(c,x,bottom,z,side,radius,peak-bottom);
	}

	/** Alternating flights between occupied landings, with the local crown above. */
	void tower(int x,int z,int r,int h,Block roof) {
		// The stair tower finials project a further block beyond the eave.
		int e = r+4;
		if (!c.near(x-e,z-e,x+e,z+e)) return;
		c.box(x-r,0,z-r,x+r,0,z+r,STONE);
		for (int s : SIDES) {
			c.box(x-r,1,z+s*r,x+r,h,z+s*r,STONE);
			c.box(x+s*r,1,z-r,x+s*r,h,z+r,STONE);
			for (int y=0; y<=h-10; y+=10) {
				window(x,z+s*r,y+2,y+9,2,false);
				window(x+s*r,z,y+2,y+9,2,true);
			}
		}
		for (int y=0; y<=h; y+=10) {
			c.box(x-r-1,y,z-r-1,x+r+1,y,z+r+1,y==h ? c.trim : Blocks.TUFF_BRICKS);
			c.box(x-r+1,y,z-r+1,x+r-1,y,z+r-1,Blocks.SPRUCE_PLANKS);
			int s=(y/10)%2==0 ? 1 : -1;
			if (y>0) {
				c.box(x-2*s,y,z+s,x-4*s,y,z+4*s,Blocks.AIR);
				for (int j=2;j<=4;j++) c.stair(x-j*s,y,z+5*s,Blocks.SPRUCE_STAIRS,
						s==-1 ? Direction.NORTH : Direction.SOUTH);
			}
			if (y==h) break;
			for (int i=1; i<10; i++) {
				int b=z+s*(5-i);
				for (int j=2;j<=4;j++) {
					c.put(x+j*s,y+i-1,b,BEAM);
					c.stair(x+j*s,y+i,b,Blocks.SPRUCE_STAIRS,s==1?Direction.NORTH:Direction.SOUTH);
				}
			}
			lantern(x,y+10,z,3);
			landing(x,y,z,r);
		}
		c.box(x-2,1,z+r,x+2,5,z+r,Blocks.AIR);
		new CourtBelfry(this,x,z,r,h).finish(roof);
	}

	// Keep the central ten blocks and the four balcony doorways free.
	private void landing(int x,int y,int z,int r) {
		int s=(y/10)%2==1 ? -1 : 1;
		// On the harbour's rear ground floors the nave buttresses project
		// into the inner corners. Place the map desks against the sea wall.
		if (c.index==4 && r==8 && y==0) s=Integer.signum(x);
		int edge=x+s*(r-1);
		// The stair flights turn two blocks from the centre. Only decorate
		// the strip of continuous floor between the two openings.
		if (c.index==4 || c.index==6) {
			Block border=c.index==4 ? Blocks.DARK_PRISMARINE : Blocks.STRIPPED_DARK_OAK_WOOD;
			Block inlay=c.index==4 ? Blocks.SMOOTH_QUARTZ : Blocks.CHERRY_PLANKS;
			for (int v=1-r;v<r;v++) {
				c.put(x,y,z+v,v==0 ? c.lamp : Math.abs(v)==2 ? border : inlay);
				for (int t:SIDES) c.put(x+t,y,z+v,Math.abs(v)==1 ? inlay : border);
			}
		}
		switch (c.index) {
			case 4 -> {
				c.box(edge,y+1,z-r+1,edge,y+2,z-5,Blocks.BARREL);
				c.box(edge,y+1,z+3,edge,y+1,z+r-2,Blocks.BIRCH_PLANKS);
				c.put(edge,y+1,z+4,Blocks.CARTOGRAPHY_TABLE);
				c.put(edge,y+2,z+3,Blocks.LANTERN);
				c.put(edge-s,y+1,z-4,Blocks.BARREL);
				// Brass-tipped stanchions carry a shelf of charts above the desk.
				c.box(edge,y+3,z-r+1,edge,y+3,z-5,Blocks.DARK_PRISMARINE_SLAB);
				c.box(edge,y+1,z+r-1,edge,y+6,z+r-1,Blocks.DARK_PRISMARINE);
				c.box(edge,y+5,z+3,edge,y+5,z+r-2,Blocks.STRIPPED_BIRCH_WOOD);
				c.box(edge,y+6,z+3,edge,y+6,z+r-2,Blocks.BOOKSHELF);
				c.box(edge,y+7,z+3,edge,y+7,z+r-1,Blocks.DARK_PRISMARINE_SLAB);
				c.put(edge,y+6,z+4,Blocks.SEA_LANTERN);
				c.put(edge,y+5,z+3,Blocks.CUT_COPPER.waxed().weathered());
				c.box(edge-s,y+1,z+r-1,edge-2*s,y+1,z+r-1,Blocks.BIRCH_PLANKS);
				c.put(edge-2*s,y+2,z+r-1,Blocks.FLOWER_POT);
				if (r==8 && y==0) chartRoom(x,z,s);
			}
			case 5 -> {
				c.box(edge,y+1,z-r+1,edge,y+3,z-5,Blocks.SPRUCE_PLANKS);
				c.box(edge,y+1,z-5,edge,y+1,z-3,STONE);
				c.put(edge,y+1,z-4,y%20==0 ? Blocks.FLETCHING_TABLE : Blocks.SMITHING_TABLE);
				c.put(edge,y+2,z-3,Blocks.LANTERN);
				for (int i=4;i<r-1;i+=2) {
					c.box(edge,y+1,z+i,edge,y+2,z+i,Blocks.SPRUCE_FENCE);
					c.put(edge,y+3,z+i,Blocks.POLISHED_ANDESITE);
				}
			}
			default -> {
				c.box(edge,y+1,z-r+1,edge,y+5,z-3,Blocks.BOOKSHELF);
				c.box(edge,y+1,z+3,edge,y+5,z+r-1,Blocks.BOOKSHELF);
				c.box(edge-s,y+1,z+3,edge-s,y+1,z+r-3,Blocks.SPRUCE_PLANKS);
				c.put(edge-s,y+1,z+4,Blocks.LECTERN);
				c.put(edge-s,y+2,z+3,Blocks.LANTERN);
				c.stair(edge-2*s,y+1,z+4,Blocks.SPRUCE_STAIRS,s>0?Direction.WEST:Direction.EAST);
				// Turn the shelves around the back corner. Alternating landings
				// have a vase of poppies or orchids on the low writing desk.
				int north=z-r+1;
				c.box(edge,y+1,north,edge-4*s,y+5,north,Blocks.BOOKSHELF);
				c.box(edge,y+6,north,edge-4*s,y+6,north,Blocks.DARK_OAK_SLAB);
				c.box(edge-4*s,y+1,north,edge-4*s,y+5,north,Blocks.STRIPPED_CHERRY_WOOD);
				c.box(edge-s,y+1,north+1,edge-4*s,y+1,north+1,Blocks.CHERRY_PLANKS);
				c.put(edge-4*s,y+2,north+1,s>0 ? Blocks.POTTED_POPPY : Blocks.POTTED_BLUE_ORCHID);
				c.put(edge-s,y+2,north+1,Blocks.LANTERN);
				c.box(edge,y+6,z+3,edge,y+6,z+r-1,Blocks.CHERRY_SLAB);
			}
		}
	}

	// The western survey room has a raised chart table. On the eastern
	// side the staircase begins in the same footprint. Keep that route open.
	private void chartRoom(int x,int z,int s) {
		int wall=x+7*s;
		Block copper=Blocks.CUT_COPPER.waxed().exposed();
		// A compass rose set into the boards. Leave space between the
		// inlay and the strip marking the door into the stairwell.
		for (int i=-3;i<=3;i++) for (int j=-3;j<=3;j++) {
			int d=Math.abs(i)+Math.abs(j);
			if (d>4 || i==-3) continue;
			Block piece=d==0 ? Blocks.SEA_LANTERN : d==4 ? Blocks.DARK_PRISMARINE :
					i==0 || j==0 ? (j<0 ? copper : Blocks.SMOOTH_QUARTZ) :
					d==2 ? Blocks.PRISMARINE_BRICKS : Blocks.STRIPPED_BIRCH_WOOD;
			c.put(x+(4+i)*s,0,z+2+j,piece);
		}
		// The corner cabinet wraps beneath the existing brass-tipped shelf.
		// A shaded reading lamp hangs over the open side of the chart press.
		c.box(wall,1,z-2,wall,1,z+2,Blocks.BIRCH_SLAB);
		c.put(wall,1,z+2,Blocks.STRIPPED_SPRUCE_WOOD);
		c.put(wall,2,z+2,Blocks.POTTED_FERN);
		c.put(wall-2*s,2,z+7,Blocks.POTTED_AZURE_BLUET);
		c.box(wall,2,z+5,wall,4,z+5,Blocks.BOOKSHELF);
		c.box(wall,5,z+5,wall-s,5,z+5,Blocks.STRIPPED_DARK_OAK_WOOD);
		c.put(wall-s,6,z+5,copper);
		c.state(wall-s,4,z+5,Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING,true));
		c.put(wall,2,z+3,Blocks.FLOWER_POT);
		if (s>0) return;

		// Four dark legs and an underside you can see beneath the chart.
		var top=Blocks.SPRUCE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE,SlabType.TOP);
		for (int u=-5;u<=-3;u++) for (int v=0;v<=3;v++) {
			if (u!=-4 && (v==0 || v==3)) c.put(x+u,1,z+v,BEAM);
			else c.state(x+u,1,z+v,top);
		}
		c.box(x-5,2,z,x-3,2,z+3,Blocks.CARPET.white());
		c.box(x-5,2,z+1,x-4,2,z+2,Blocks.CARPET.lightBlue());
		c.put(x-3,2,z+2,Blocks.CARPET.lightBlue());
		c.put(x-4,2,z+2,Blocks.CARPET.green());
		c.put(x-5,2,z+3,Blocks.CARPET.yellow());
		c.state(x-5,2,z,Blocks.CANDLE.defaultBlockState().setValue(BlockStateProperties.CANDLES,3)
				.setValue(BlockStateProperties.LIT,true));
		c.stair(x-4,1,z+4,Blocks.DARK_OAK_STAIRS,Direction.SOUTH);
		c.stair(x-4,1,z-1,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
	}

	/** Short sprays of coloured blossom at the ends of each lateral bough. */
	void grove(int x,int z,int height) {
		if (!c.near(x-9,z-9,x+9,z+9)) return;
		boolean blue = c.index == 4;
		Block bark = blue ? Blocks.OAK_WOOD : BEAM;
		c.box(x,1,z,x+1,height,z+1,bark);
		for (int i=0;i<6;i++) {
			double a = i*2.4 + RealmLandscape.hash(x,z)%7;
			int u = x+(i==5?0:(int)Math.round(Math.cos(a)*5));
			int v = z+(i==5?0:(int)Math.round(Math.sin(a)*5));
			int y = height-5+i*2;
			c.line(x,y-4,z,u,y,v,bark);
			c.line(x,y-3,z,u,y+1,v,bark);
			for (int dx=-4;dx<=4;dx++) for (int dz=-4;dz<=4;dz++) {
				int seed = RealmLandscape.hash(u+dx,v+dz);
				int d=dx*dx+dz*dz+seed%4;
				if (d>18) continue;
				int low=y-(d<10?2:seed%3);
				Block leaf = blue ? (i%3==1 ? Blocks.OAK_LEAVES : Blocks.AZALEA_LEAVES) : Blocks.CHERRY_LEAVES;
				c.box(u+dx,low,v+dz,u+dx,y+(d<9?3:1),v+dz,leaf);
				if (seed%3==0) c.box(u+dx,low-1,v+dz,u+dx,low+1,v+dz,
						blue ? (seed%4==0 ? Blocks.WARPED_WART_BLOCK : Blocks.FLOWERING_AZALEA_LEAVES) : Blocks.CHERRY_LEAVES);
				if (seed%31==0) c.put(u+dx,low,v+dz,c.lamp);
			}
		}
	}
}
