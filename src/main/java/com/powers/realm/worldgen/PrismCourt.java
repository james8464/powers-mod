package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import com.powers.KingdomPortalBlock;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static net.minecraft.world.level.block.Blocks.CONCRETE;
import static net.minecraft.world.level.block.Blocks.END_ROD;
import static net.minecraft.world.level.block.Blocks.GLASS;
import static net.minecraft.world.level.block.Blocks.GOLD_BLOCK;
import static net.minecraft.world.level.block.Blocks.LODESTONE;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE;
import static net.minecraft.world.level.block.Blocks.QUARTZ_BRICKS;
import static net.minecraft.world.level.block.Blocks.PRISMARINE_BRICKS;
import static net.minecraft.world.level.block.Blocks.SEA_LANTERN;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;

/** The ferries meet around the covered well. The eighth gate leads back to Heartway. */
final class PrismCourt {
	private static final Block[] BAND = {CONCRETE.red(), CONCRETE.orange(), CONCRETE.yellow(),
			CONCRETE.lime(), CONCRETE.lightBlue(), CONCRETE.blue(), CONCRETE.purple(), QUARTZ_BRICKS};
	private static final Block[] LENS = {STAINED_GLASS.red(), STAINED_GLASS.orange(), STAINED_GLASS.yellow(),
			STAINED_GLASS.lime(), STAINED_GLASS.lightBlue(), STAINED_GLASS.blue(), STAINED_GLASS.purple(), GLASS};

	private PrismCourt() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-80,-80,80,80)) return;
		HearthVillage.paint(c, BAND);
		gallery(c);
		for (int n=0; n<4; n++) {
			var p=new KingdomLot(c,0,0,n);
			if (!p.near(-11,9,11,12)) continue;
			for (int s : new int[]{-1,1}) {
				for (int a=5;a<=9;a++) {
					int x=s*a;
					p.put(x,0,11,Blocks.MOSS_BLOCK);
					p.put(x,1,11,a==6 ? Blocks.DANDELION : a==8 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.AZALEA_LEAVES);
					p.put(x,2,10,Blocks.OAK_LEAVES);
				}
				p.put(10*s,2,10,Blocks.STONE_BRICKS);
				p.put(10*s,3,10,Blocks.LANTERN);
			}
		}
		if (c.near(-11,-11,11,11)) {
			for (int x=-10;x<=10;x++) for (int z=-10;z<=10;z++) {
				int r=Math.max(Math.abs(x),Math.abs(z));
				int h=Math.min(3,11-r);
				c.box(x,1,z,x,h,z,r<=7 ? Blocks.STONE_BRICKS : Blocks.COBBLESTONE);
				if (r<=8 || Math.min(Math.abs(x),Math.abs(z))>3) continue;
				var face = Math.abs(x)>Math.abs(z) ? x>0 ? net.minecraft.core.Direction.WEST : net.minecraft.core.Direction.EAST
						: z>0 ? net.minecraft.core.Direction.NORTH : net.minecraft.core.Direction.SOUTH;
				c.stair(x,h,z,Blocks.STONE_BRICK_STAIRS,face);
			}
			well(new KingdomCanvas(2,c.minX,c.minZ,(x,y,z,state) -> c.state(x,y+3,z,state)));
		}
		for (var k : ColourKingdom.ALL) landing(c,k.gateX(),k.gateZ(),BAND[k.ordinal()]);
		landing(c,0,52,BAND[7]);
		c.put(0,0,16,LODESTONE);
	}

	private static void landing(KingdomCanvas c,int x,int z,Block colour) {
		if (!c.near(x-5,z-5,x+5,z+5)) return;
		for (int i=-5;i<=5;i++) for (int j=-5;j<=5;j++) {
			int r=i*i+j*j;
			if (r>25) continue;
			int a=Math.max(Math.abs(i),Math.abs(j)), b=Math.min(Math.abs(i),Math.abs(j));
			Block inlay=r==0 ? LODESTONE : r<=2 ? SEA_LANTERN : a==b ? Blocks.CHISELED_STONE_BRICKS
					: b==0 ? METAL : r>=20 ? SHADE : r>=13 ? colour : Blocks.SMOOTH_STONE;
			c.put(x+i,0,z+j,inlay);
		}
	}

	private static final Block SHADE=Blocks.DEEPSLATE_BRICKS;
	private static final Block LEAD=Blocks.DEEPSLATE_TILES;
	private static final Block EDGE=Blocks.POLISHED_ANDESITE;
	private static final Block LIGHT=Blocks.SMOOTH_QUARTZ;
	private static final Block METAL=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block GUTTER=Blocks.CUT_COPPER.waxed().weathered();
	private static final Block PIER=Blocks.STONE_BRICKS;
	private static final Block[] VELVET={Blocks.DYED_TERRACOTTA.red(),Blocks.DYED_TERRACOTTA.orange(),
			Blocks.DYED_TERRACOTTA.yellow(),Blocks.DYED_TERRACOTTA.green(),Blocks.DYED_TERRACOTTA.cyan(),
			Blocks.DYED_TERRACOTTA.blue(),Blocks.DYED_TERRACOTTA.purple(),Blocks.POLISHED_ANDESITE};
	// The keep, bell, sun, leaf, anchor, compass, book and hearth read from across the court.
	private static final String[][] SIGNS={
			{"#...#...#","#.#.#.#.#","#########",".#######.",".#..#..#.",".#######.",".##...##.",".##...##.","###...###"},
			{"....#....","...###...","..#...#..","..#...#..","..#...#..",".#.....#.","#########",".........","...###..."},
			{"....#....",".#.....#.","...###...","..#...#..","#.#.#.#.#","..#...#..","...###...",".#.....#.","....#...."},
			{".....####","...##...#","..#...#.#",".#...#..#",".#..#..#.",".#.#...#.",".##..##..",".####....","#........"},
			{"...###...","...#.#...","...###...",".#######.","....#....","#...#...#","##..#..##",".#..#..#.","..#####.."},
			{"....#....","...##....","...###...","..##.####","###...###","####.##..","...###...","....##...","....#...."},
			{".........","###...###","#..#.#..#","#...#...#","#...#...#","#...#...#","#...#...#","####.####","....#...."},
			{"....#....","...###...", "..#...#..",".#.....#.","#########",".#.....#.",".#.###.#.",".#.#.#.#.",".###.###."}
	};

	// Each section is sampled in polar coordinates. The thin inner band, deep reveal and
	// backlit lens follow the same curve even where an oblique doorway crosses four chunks.
	private static void gallery(KingdomCanvas c) {
		for (int x=c.minX;x<c.minX+16;x++) for (int z=c.minZ;z<c.minZ+16;z++) {
			double r=Math.hypot(x,z);
			if (r<38 || r>=58) continue;
			double spoke=Math.atan2(x,-z)*4/Math.PI;
			int gate=(int)Math.round(spoke);
			int hue=HearthVillage.hue(gate);
			int offset=(int)Math.round((spoke-gate)*41.6);
			int u=Math.abs(offset), d=(int)Math.floor(r)-49;
			if (u<9) {
				if (d>=-5) crossing(c,x,z,hue,offset,d);
			} else if (u<=16) pier(c,x,z,hue,Math.abs(u-12),d);
			else if (d>=-2) wicket(c,x,z,u,d);
			PrismRelief.carve(c,x,z,u,d,vault(u),VELVET[hue],LENS[hue]);
		}
	}

	private static int vault(int u) {
		return 24-Math.max(0,u-1)/2-Math.max(0,u-3)-Math.max(0,u-6);
	}

	private static void crossing(KingdomCanvas c,int x,int z,int hue,int offset,int d) {
		int u=Math.abs(offset), spring=vault(u);
		if (d==5 || d==6) {
			// Two radial slices overlap even on the four oblique arches.
			portal(c,x,z,hue,Math.abs(x)>Math.abs(z)?Direction.Axis.Z:Direction.Axis.X,spring-2,u==8);
		}
		// The profile is carried through the whole reveal. Three shadow gaps separate
		// the pale archivolts, the hanging keystone and the copper drip at the crown.
		if (d<-4 || d>7) return;
		int underside=spring+(d<0 ? -d : 0);
		int parapet=34-Math.max(0,u-1)/2;
		if (d>=-1) {
			c.box(x,underside,z,x,parapet,z,ashlar(x,underside,z));
			c.put(x,underside,z,d==2 || d==5 ? EDGE : SHADE);
			if (d==2 || d==5) c.put(x,underside-1,z,u==0 ? SEA_LANTERN : EDGE);
		}
		if (d>=-3 && d<=0) {
			c.box(x,underside,z,x,underside+2,z,d==-2 ? SHADE : LIGHT);
			c.box(x,underside+3,z,x,underside+4,z,EDGE);
			c.put(x,underside+5,z,SHADE);
			if (d>=-1) c.box(x,underside+6,z,x,parapet-1,z,PIER);
		}
		if (d>=-2 && d<=7) {
			c.box(x,parapet-1,z,x,parapet,z,SHADE);
			c.put(x,parapet+1,z,GUTTER);
			int ridge=4-Math.abs(d-2);
			if (ridge>0) c.box(x,parapet+2,z,x,parapet+1+ridge,z,LEAD);
			if (d==2) c.put(x,parapet+6,z,METAL);
		}
		if (d>=-3 && d<=-2 && u<=2) {
			int base=25+u;
			c.box(x,base,z,x,32-u,z,Blocks.CHISELED_STONE_BRICKS);
			c.put(x,29,z,u==2 ? METAL : BAND[hue]);
		}
		// A luminous coat of arms sits over each opening, clear of the portal surface.
		if (d==-3 && u<=5) c.box(x,25,z,x,35,z,SHADE);
		if (d==-4 && u==5) c.box(x,26,z,x,34,z,METAL);
		if (d==-4 && u<=4) {
			c.put(x,25,z,u==0 ? SEA_LANTERN : METAL);
			c.put(x,35,z,GUTTER);
			for(int y=26;y<=34;y++) {
				boolean motif=SIGNS[hue][34-y].charAt(4-offset)=='#';
				c.put(x,y,z,motif?SEA_LANTERN:VELVET[hue]);
			}
		}
	}

	private static final Block PORTAL=BuiltInRegistries.BLOCK
			.getOptional(Identifier.fromNamespaceAndPath("powers","kingdom_portal")).orElse(Blocks.NETHER_PORTAL);

	private static void portal(KingdomCanvas c,int x,int z,int hue,Direction.Axis axis,int top,boolean edge) {
		var state=PORTAL.defaultBlockState().setValue(NetherPortalBlock.AXIS,axis);
		if (PORTAL instanceof KingdomPortalBlock) state=state.setValue(KingdomPortalBlock.HUE,hue);
		c.put(x,0,z,Blocks.OBSIDIAN);
		for (int y=1;y<=top;y++) {
			if (edge || y==top) c.put(x,y,z,Blocks.OBSIDIAN);
			else c.state(x,y,z,state);
		}
	}

	private static void pier(KingdomCanvas c,int x,int z,int hue,int side,int d) {
		int face=-7+Math.max(0,side-1)*2;
		if (d<face) {
			if (d>=face-2 && side<=2) {
				c.put(x,0,z,Blocks.MOSS_BLOCK);
				c.box(x,1,z,x,side==2 ? 2 : 1,z,Blocks.AZALEA_LEAVES);
			}
			return;
		}
		if (d<=7) {
			c.box(x,1,z,x,33,z,PIER);
			c.box(x,1,z,x,4,z,Blocks.TUFF_BRICKS);
			c.box(x,5,z,x,6,z,EDGE);
			if (d==face || d==7) {
				for (int y=7;y<=32;y++) {
					Block block=side==0 ? SHADE : side==1 ? EDGE : ashlar(x,y,z);
					if (y==7 || y==24 || y==31) block=LIGHT;
					if (side==0 && y>=10 && y<=22) block=y==10 || y==22 ? METAL : BAND[hue];
					c.put(x,y,z,block);
				}
			}
			c.put(x,25,z,EDGE);
			c.put(x,32,z,EDGE);
		}
		// Chamfered lanterns stand above the buttresses. The rear third of the
		// pier carries a lower roof over the village side of the gallery.
		int a=Math.abs(d+2);
		int ring=Math.max(side,a);
		if (ring<=4) {
			c.box(x,33,z,x,34,z,SHADE);
			c.put(x,35,z,GUTTER);
			c.put(x,36,z,EDGE);
			if (ring<=3) {
				boolean post=side>=2 && a>=2;
				if (post) c.box(x,37,z,x,43,z,LIGHT);
				else if (ring<=1) c.box(x,37,z,x,43,z,SEA_LANTERN);
				else if (ring==2) c.box(x,37,z,x,43,z,LENS[hue]);
			}
			if (ring<=3) c.put(x,43,z,EDGE);
			c.box(x,44,z,x,45,z,SHADE);
			c.put(x,46,z,GUTTER);
			int height=53-ring*2;
			if (height>=47) c.box(x,47,z,x,height,z,a==side ? SHADE : LEAD);
			if (ring==0) {
				c.put(x,54,z,METAL);
				c.put(x,55,z,END_ROD);
			}
		} else if (d>2 && d<=7) {
			int roof=40-(d-2);
			c.box(x,34,z,x,roof,z,EDGE);
			c.put(x,roof+1,z,LEAD);
		}
	}

	private static void wicket(KingdomCanvas c,int x,int z,int u,int d) {
		int rise=21-u, bottom=15-rise*rise/3;
		c.box(x,bottom,z,x,29,z,ashlar(x,20,z));
		c.box(x,bottom,z,x,bottom+1,z,d<=0 ? LIGHT : SHADE);
		c.put(x,bottom+2,z,EDGE);
		if (d==-2) {
			c.box(x,bottom+3,z,x,26,z,SHADE);
			c.box(x,18,z,x,24-rise,z,rise<3 ? Blocks.IRON_BARS : EDGE);
		}
		c.box(x,27,z,x,28,z,EDGE);
		c.put(x,29,z,SHADE);
		int y=35-Math.abs(3-d);
		c.box(x,30,z,x,y,z,LEAD);
		if (d==3) c.put(x,y+1,z,GUTTER);
	}

	private static Block ashlar(int x,int y,int z) {
		int seam=RealmLandscape.hash(x>>2,(z>>2)+y/4);
		return seam%7==0 ? Blocks.ANDESITE : seam%5==0 ? Blocks.STONE : PIER;
	}

	/** The communal well is open on four sides. The seven panes of the lantern are backlit at night. */
	private static void well(KingdomCanvas c) {
		for (int x=-6;x<=6;x++) for (int z=-6;z<=6;z++) {
			int r=x*x+z*z;
			if (r>35) continue;
			c.put(x,0,z,r<8?PRISMARINE_BRICKS:Blocks.MOSSY_STONE_BRICKS);
			if (r<=9) {
				c.put(x,-1,z,r==0?SEA_LANTERN:PRISMARINE_BRICKS);
				c.put(x,0,z,Blocks.WATER);
			} else if (r<18) {
				c.put(x,1,z,Math.min(Math.abs(x),Math.abs(z))<=1 ? Blocks.STONE_BRICK_SLAB : Blocks.STONE_BRICKS);
			}
		}
		for (int n=0;n<4;n++) {
			var p=new KingdomLot(c,0,0,n);
			p.box(4,1,4,4,7,4,Blocks.DARK_OAK_LOG);
			p.box(4,1,4,4,2,4,Blocks.CHISELED_STONE_BRICKS);
			p.box(-5,7,4,5,7,4,Blocks.STRIPPED_SPRUCE_WOOD);
			p.box(4,6,5,4,7,5,Blocks.DARK_OAK_WOOD);
			p.box(4,5,4,4,5,4,Blocks.SHROOMLIGHT);
			p.stair(-3,6,4,Blocks.SPRUCE_STAIRS,net.minecraft.core.Direction.WEST);
			p.stair(3,6,4,Blocks.SPRUCE_STAIRS,net.minecraft.core.Direction.EAST);
			for (int u=-3;u<=3;u++) {
				p.put(u,7,4,SEA_LANTERN);
				p.put(u,7,5,LENS[u+3]);
				p.put(u,6,5,Blocks.POLISHED_ANDESITE);
			}
			p.box(4,1,5,4,1,5,Blocks.BARREL);
			p.put(4,2,5,Blocks.LANTERN);
			p.put(-4,1,5,Blocks.WATER_CAULDRON);
			p.box(4,0,9,6,0,9,EDGE);
			p.box(4,1,9,5,1,9,Blocks.DARK_OAK_SLAB);
			p.put(6,1,9,Blocks.COBBLESTONE);
			p.put(6,2,9,Blocks.LANTERN);
			p.box(4,3,4,4,6,4,Blocks.STRIPPED_DARK_OAK_WOOD);
			p.box(3,5,4,4,5,4,Blocks.DARK_OAK_WOOD);
			p.box(4,5,3,4,5,4,Blocks.DARK_OAK_WOOD);
			p.box(3,6,4,4,6,5,Blocks.STRIPPED_SPRUCE_WOOD);
			p.box(4,6,3,5,6,4,Blocks.STRIPPED_SPRUCE_WOOD);
			p.put(4,6,5,METAL);
			p.put(4,7,5,SHADE);
			p.box(4,8,4,4,8,6,Blocks.DARK_OAK_WOOD);
			p.box(4,8,4,6,8,4,Blocks.DARK_OAK_WOOD);
			for (int u=-6;u<=6;u++) {
				p.put(u,8,6,LEAD);
				p.put(u,8,7,Blocks.DEEPSLATE_TILE_SLAB);
				p.put(u,9,6,GUTTER);
				if (Math.abs(u)==5) {
					p.put(u,7,6,Blocks.DARK_OAK_WOOD);
					p.put(u,8,5,Blocks.DARK_OAK_WOOD);
				}
			}
			for (int r=5;r>=2;r--) {
				int y=14-r;
				for (int i=-r;i<=r;i++) {
					p.put(i,y,r,LEAD);
					if (Math.abs(i)==r) p.put(i,y+1,r,GUTTER);
					else p.stair(i,y+1,r,Blocks.DEEPSLATE_TILE_STAIRS,net.minecraft.core.Direction.NORTH);
				}
			}
			p.box(-2,13,2,2,13,2,METAL);
			p.box(2,14,2,2,16,2,Blocks.DARK_OAK_WOOD);
			p.box(-1,14,2,1,16,2,LENS[(n*2+1)%7]);
			p.box(-2,17,2,2,17,2,SHADE);
		}
		c.box(-4,6,0,4,6,0,Blocks.DARK_OAK_WOOD);
		c.box(0,4,0,0,5,0,Blocks.IRON_CHAIN);
		c.put(0,3,0,Blocks.CAULDRON);
		c.box(-1,13,-1,1,16,1,SEA_LANTERN);
		c.box(-3,17,-3,3,17,3,GUTTER);
		c.box(-2,18,-2,2,18,2,LEAD);
		c.box(-1,19,-1,1,20,1,SHADE);
		c.box(0,21,0,0,22,0,METAL);
		c.put(0,23,0,END_ROD);
	}

	static void gate(KingdomCanvas c,int x,int z,int dx,int dz,Block colour,Block lens) {
		if (!c.near(x-13,z-13,x+13,z+13)) return;
		// Seven clear blocks across the threshold. Keep this plane open for passage and sight.
		for (int u=-9;u<=9;u++) {
			int a=Math.abs(u), px=x+u*dz, pz=z-u*dx;
			int top=16-Math.max(0,a-1) - Math.max(0,a-4);
			for (int v=-2;v<=2;v++) {
				int i=px+v*dx, j=pz+v*dz;
				int base=a<5 ? top-3 : 1;
				for (int y=base;y<=top;y++) {
					Block block = Math.abs(v)==2 ? (a==6 || y==top ? colour : QUARTZ_BRICKS)
							: a==5 || y==base ? GOLD_BLOCK : POLISHED_BLACKSTONE;
					if (a>=7 && a<9 && y>3 && y<top-1) block = v==0 ? SEA_LANTERN : lens;
					if (a>7 && y>2 && Math.abs(v)>1) continue;
					c.put(i,y,j,block);
					if (dx*dz!=0) c.put(i+dx,y,j,block);
				}
			}
			if (a==6) {
				c.box(px-1,top,pz-1,px+1,top+4,pz+1,colour);
				c.put(px,top+5,pz,SEA_LANTERN);
				c.put(px,top+6,pz,END_ROD);
			}
		}
		for (int i=-5;i<=5;i++) for (int j=-5;j<=5;j++) {
			int d=i*i+j*j;
			if (d<=25) c.put(x+i,0,z+j,d==0 ? LODESTONE : d>=16 ? colour : d<=4 ? SEA_LANTERN : QUARTZ_BRICKS);
		}
		for (int u=-5;u<=5;u++) {
			int a=Math.abs(u), top=13-Math.max(0,a-1)-Math.max(0,a-4);
			portal(c,x+u*dz+2*dx,z-u*dx+2*dz,c.index,dz!=0?Direction.Axis.X:Direction.Axis.Z,top,a==5);
		}
		for (int side : new int[]{-1,1}) {
			int i=x+side*7*dz-3*dx,j=z-side*7*dx-3*dz;
			c.box(i-1,1,j-1,i+1,2,j+1,POLISHED_BLACKSTONE);
			c.box(i,3,j,i,7,j,Blocks.QUARTZ_PILLAR);
			c.put(i,4,j,GOLD_BLOCK);
			c.put(i,8,j,SEA_LANTERN);
			c.put(i,9,j,colour);
			c.put(i,10,j,END_ROD);
			for (int u=2;u<5;u++) {
				int ax=x+side*u*dz-dx,az=z-side*u*dx-dz;
				c.box(ax,12-u,az,ax,14-u,az,lens);
			}
		}
		c.box(x-1,16,z-1,x+1,18,z+1,lens);
		c.put(x,17,z,SEA_LANTERN);
		c.put(x,19,z,GOLD_BLOCK);
	}
}
