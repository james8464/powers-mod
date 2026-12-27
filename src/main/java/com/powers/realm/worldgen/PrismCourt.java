package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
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
import static net.minecraft.world.level.block.Blocks.QUARTZ_PILLAR;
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
		for (int n=0;n<4;n++) {
			var quarter = new KingdomLot(c,0,0,n);
			int axis = (4+n*2)%8;
			for (int side : new int[]{-1,1}) {
				int next = Math.floorMod(axis-side,8);
				rampart(quarter,side,axis,next);
			}
		}
		if (c.near(-10,-10,10,10)) well(c);
		for (var k : ColourKingdom.ALL) {
			crossing(c, k.gateX(), k.gateZ(), BAND[k.ordinal()], LENS[k.ordinal()]);
		}
		crossing(c, 0, 52, BAND[7], LENS[7]);
		c.put(0,0,16,LODESTONE);
	}

	/** A coloured arch set into the old stonework, with a clear passage beneath the keystone. */
	private static void crossing(KingdomCanvas c, int x, int z, Block colour, Block lens) {
		if (!c.near(x-11,z-11,x+11,z+11)) return;
		int dx = Integer.signum(x), dz = Integer.signum(z);
		boolean diagonal = dx*dz != 0;
		for (int i=-5;i<=5;i++) for (int j=-5;j<=5;j++) {
			int r = i*i+j*j;
			if (r > 25) continue;
			Block slab = r == 0 ? LODESTONE : r <= 2 ? SEA_LANTERN : r < 7 || r >= 20
					? colour : r < 12 ? Blocks.CHISELED_STONE_BRICKS : Blocks.STONE_BRICKS;
			c.put(x+i,0,z+j,slab);
		}
		for (int u=-7;u<=7;u++) {
			int a=Math.abs(u), arch=12-Math.max(0,a-1)-Math.max(0,a-3);
			int i=x+u*dz, j=z-u*dx;
			for (int v=-1;v<=1;v++) {
				int bx=i+v*dx, bz=j+v*dz;
				int start = a>=4 ? 1 : arch-3;
				for (int y=start;y<=arch;y++) {
					Block b = y==1 ? Blocks.DEEPSLATE_BRICKS : y<=2 ? Blocks.MOSSY_STONE_BRICKS
							: y==arch ? Blocks.DARK_OAK_WOOD : a==4 || y==start ? (v==0 ? SEA_LANTERN : lens)
							: a==5 || y==start+1 ? colour : Blocks.STONE_BRICKS;
					c.put(bx,y,bz,b);
					if (diagonal) c.put(bx+dx,y,bz,b);
				}
			}
			if (a==4) {
				c.box(i-1,1,j-1,i+1,2,j+1,Blocks.TUFF_BRICKS);
				c.box(i,arch+1,j,i,arch+4,j,Blocks.STRIPPED_SPRUCE_LOG);
				c.put(i,arch+5,j,Blocks.LANTERN);
			}
			if (a==5) {
				int px=i-dx*2, pz=j-dz*2;
				c.box(px,1,pz,px,3,pz,Blocks.COBBLESTONE);
				c.box(px,4,pz,px,8,pz,colour);
				c.box(px,5,pz,px,6,pz,lens);
				c.put(px,9,pz,Blocks.LANTERN);
			}
		}
		// The lit plane sits beyond the landing square. The centre and its eight neighbours stay open.
		for (int u=-4;u<=4;u++) {
			int top=10-Math.abs(u);
			for (int v=2;v<=3;v++) {
				int px=x+u*dz+v*dx, pz=z-u*dx+v*dz;
				for (int y=1;y<=top;y++) {
					int edge=Math.min(4-Math.abs(u),top-y);
					Block b = edge==0 ? colour : v==2 ? lens
							: (u+2*y)%5==0 ? colour : SEA_LANTERN;
					c.put(px,y,pz,b);
					if (diagonal) c.put(px+dx,y,pz,b);
				}
			}
		}
		for (int u=-3;u<=3;u++) {
			int y=8-Math.abs(u);
			int i=x+u*dz, j=z-u*dx;
			c.box(i,y,j,i,9-Math.max(0,Math.abs(u)-1),j,lens);
			if (diagonal) c.box(i+dx,y,j,i+dx,9-Math.max(0,Math.abs(u)-1),j,lens);
			for (int side : new int[]{-1,1}) {
				c.put(i+side*2*dx, y+2, j+side*2*dz, u==0 ? GOLD_BLOCK : colour);
			}
		}
		c.put(x,7,z,SEA_LANTERN);
		c.put(x,6,z,lens);
	}

	// The chord between a cardinal gate and a diagonal gate is 36 by 16 blocks.
	// Its gallery continues over the garden door, even where the foundation steps back.
	private static void rampart(KingdomLot q, int sign, int first, int last) {
		if (!q.near(5*sign,33,34*sign,55)) return;
		int a=HearthVillage.hue(first);
		int b=HearthVillage.hue(last);
		for (int u=6;u<=32;u++) {
			int x=sign*u, z=52-(u*16+18)/36;
			if (!q.near(x-2,z-6,x+2,z+3)) continue;
			int seed=RealmLandscape.hash(x,z);
			boolean door=Math.abs(u-19)<=1;
			int foot=door ? (u==19?6:5) : 1;
			if (door) {
				q.box(x,0,z-4,x,0,z+5,Blocks.COBBLESTONE);
				q.box(x,1,z-4,x,4,z+5,Blocks.AIR);
			}
			for (int y=foot;y<=9;y++) {
				Block stone = y==foot && door ? Blocks.CHISELED_STONE_BRICKS
						: y<=2 ? Blocks.MOSSY_COBBLESTONE
						: y==3 || y==9 ? Blocks.POLISHED_TUFF
						: switch ((seed/7+y*3)%11) {
							case 0 -> Blocks.CRACKED_STONE_BRICKS;
							case 1,2 -> Blocks.MOSSY_STONE_BRICKS;
							default -> Blocks.STONE_BRICKS;
						};
				q.box(x,y,z-1,x,y,z+2,stone);
			}
			q.box(x,9,z-2,x,9,z+3,Blocks.COBBLESTONE);
			for (int face : new int[]{-2,3}) {
				q.put(x,10,z+face,Blocks.STONE_BRICKS);
				if (u%4<=1) {
					q.put(x,11,z+face,Blocks.STONE_BRICKS);
					q.put(x,12,z+face,Blocks.STONE_BRICK_SLAB);
				}
			}
			int diamond=Math.min(Math.abs(u-12),Math.abs(u-26));
			int hue=u<19?a:b;
			for (int y=4;y<=8;y++) {
				int d=diamond+Math.abs(y-6);
				if (d<=2) {
					q.put(x,y,z-1,d==2?Blocks.DEEPSLATE_BRICKS:d==1?BAND[hue]:LENS[hue]);
					if (d==0) q.put(x,y,z,SEA_LANTERN);
				}
			}
			if (u==19) q.put(x,7,z-1,Blocks.SHROOMLIGHT);
			if (u==8 || u==16 || u==22 || u==30) {
				q.box(x-1,1,z-4,x+1,2,z+1,Blocks.MOSSY_STONE_BRICKS);
				q.box(x-1,3,z-3,x+1,7,z+1,Blocks.TUFF_BRICKS);
				q.box(x,3,z-4,x,6,z-3,Blocks.STONE_BRICKS);
				q.box(x-1,8,z-3,x+1,9,z,Blocks.STONE_BRICKS);
				q.box(x-1,10,z-3,x+1,10,z,Blocks.POLISHED_TUFF);
				q.box(x,10,z-2,x,12,z-2,Blocks.CHISELED_STONE_BRICKS);
				q.put(x,5,z-4,Blocks.SHROOMLIGHT);
				q.put(x,13,z-2,Blocks.LANTERN);
				int drape=2+seed%5;
				q.box(x+sign,10-drape,z-4,x+sign,10,z-4,Blocks.OAK_LEAVES);
				q.box(x,8,z-4,x,10,z-4,Blocks.AZALEA_LEAVES);
				q.put(x+sign,9,z-5,Blocks.FLOWERING_AZALEA_LEAVES);
			}
			if (!door && diamond>=2 && seed%4==0) {
				q.box(x,1,z-2,x,1+seed%3,z-2,Blocks.AZALEA_LEAVES);
				q.box(x,8-seed%3,z-3,x,10,z-3,Blocks.OAK_LEAVES);
			}
		}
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
				p.put(u,6,5,BAND[u+3]);
			}
			p.box(4,1,5,4,1,5,Blocks.BARREL);
			p.put(4,2,5,Blocks.LANTERN);
			p.put(-4,1,5,Blocks.WATER_CAULDRON);
			p.box(3,1,9,5,1,9,Blocks.DARK_OAK_SLAB);
			p.put(6,1,9,Blocks.COBBLESTONE);
			p.put(6,2,9,Blocks.LANTERN);
			for (int reach=6;reach>=1;reach--) {
				int y=14-reach;
				for (int i=-reach;i<=reach;i++) {
					if (Math.abs(i)==reach) p.put(i,y,reach,Blocks.DARK_OAK_WOOD);
					else p.stair(i,y,reach,reach==6?Blocks.DARK_OAK_STAIRS:Blocks.SPRUCE_STAIRS,
							net.minecraft.core.Direction.NORTH);
				}
			}
		}
		c.box(-4,6,0,4,6,0,Blocks.DARK_OAK_WOOD);
		c.box(0,4,0,0,5,0,Blocks.IRON_CHAIN);
		c.put(0,3,0,Blocks.CAULDRON);
		c.box(0,13,0,0,15,0,Blocks.DARK_OAK_LOG);
		c.put(0,16,0,Blocks.LANTERN);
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
		// Recess the crest above the walking plane. Even the diagonal gates have a full open doorway.
		for (int u=-4;u<=4;u++) {
			int i=x+u*dz, j=z-u*dx;
			for (int y=5;y<14;y++) {
				int d=Math.abs(u)+Math.abs(y-9);
				if (d==3 || d==2 || d==0) {
					Block b=d==0 ? SEA_LANTERN : d==3 ? colour : lens;
					c.put(i,y,j,b);
					if (dx*dz!=0) c.put(i+dx,y,j,b);
				}
			}
		}
		for (int side : new int[]{-1,1}) {
			int i=x+side*7*dz-3*dx,j=z-side*7*dx-3*dz;
			c.box(i-1,1,j-1,i+1,2,j+1,POLISHED_BLACKSTONE);
			c.box(i,3,j,i,7,j,QUARTZ_PILLAR);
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
