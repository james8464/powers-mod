package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.BASALT;
import static net.minecraft.world.level.block.Blocks.CHISELED_DEEPSLATE;
import static net.minecraft.world.level.block.Blocks.CHISELED_POLISHED_BLACKSTONE;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_BRICKS;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_TILES;
import static net.minecraft.world.level.block.Blocks.GILDED_BLACKSTONE;
import static net.minecraft.world.level.block.Blocks.GLASS;
import static net.minecraft.world.level.block.Blocks.GOLD_BLOCK;
import static net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.PEARLESCENT_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE_BRICK_SLAB;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE_SLAB;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE_WALL;
import static net.minecraft.world.level.block.Blocks.POLISHED_DEEPSLATE;
import static net.minecraft.world.level.block.Blocks.QUARTZ_BRICKS;
import static net.minecraft.world.level.block.Blocks.RED_NETHER_BRICKS;
import static net.minecraft.world.level.block.Blocks.SHROOMLIGHT;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;

/** A single seat on the plain. Its crossing is the original Bellwake survey point.
 * The three inscriptions now lie flush in the transepts instead of occupying separate ruins. */
final class SovereignCourt {
	static final int X=BellwakeRoad.X, Z=BellwakeRoad.Z;

	private SovereignCourt() {}

	private static final Block[] GLASS = {AIR,POLISHED_BLACKSTONE_BRICKS,GILDED_BLACKSTONE,CHISELED_DEEPSLATE,
			POLISHED_BLACKSTONE,SHROOMLIGHT,STAINED_GLASS.red(),STAINED_GLASS.black(),
			STAINED_GLASS.orange(),DEEPSLATE_TILES,SHROOMLIGHT};

	// The five WorldEdit layers read outwards from the light well on either side of the wall.
	private static void rosette(CourtStone c, int u, int edge) {
		for (int y=-20;y<=20;y++) {
			if (u*u+y*y>416) continue;
			int id=StoneAtlas.window(u+20,y+20,Math.min(4,edge));
			c.set(23+y,edge>4 ? AIR : GLASS[id]);
		}
	}

	static void paint(RealmLandscape l, net.minecraft.world.level.block.state.BlockState floor) {
		boolean dark=l.realm==RealmAtlas.DARK;
		boolean basin=dark && DarkBasin.intersects(l);
		for (int x=l.minX;x<l.minX+16;x++) for (int z=l.minZ;z<l.minZ+16;z++) {
			int top=basin ? DarkBasin.surface(x,z) : RealmLandscape.FLOOR;
			for(int y=53;y<=top;y++) l.state(x,y,z,floor);
			int dx=x-X, dz=z-Z, u=Math.abs(dx), v=Math.abs(dz);
			if(u>224 || v>264) continue;
			if(dark) fortress(new CourtStone(l,x,z),dx,dz,u,v);
			else if(dz>=-165 && dz<=240 && u<=135)
				DawnPalace.place(l,x,z,u,312-dz);
			if (u<=135 && v<=150) {
				CourtFittings.paint(new CourtStone(l,x,z),dx,dz,dark);
			}
			CourtInscriptions.paint(l,dx,dz);
			// Keep the three clue routes at street level, including a vaulted passage below the dais.
			if (u<=2 && dz>=-68 && dz<=136 || v<=2 && u<=68) {
				int lateral = v>=u ? u : v;
				int height = (u<=4 && v<=4 ? 7 : 6-lateral);
				for(int y=1;y<=height;y++) l.put(x,64+y,z,AIR);
				if(!dark && (u<=13 && v<=13 || dz>=-38 && dz<=-37 && u<=2)) {
					l.put(x,65+height,z,lateral==2 ? GOLD_BLOCK : QUARTZ_BRICKS);
					if (lateral==0 && (u+v)%6==0) l.put(x,65+height,z,OCHRE_FROGLIGHT);
				}
			}
			if ((u==68 && dz==0) || (u==0 && dz==-68)) {
				l.put(x,64,z,BellwakeRoad.plate(l.realm));
				for(int y=65;y<=68;y++) l.put(x,y,z,AIR);
			}
		}
		HeraldGround.paint(l,floor);
		CourtSeats.place(l,dark);
		if (dark) VeilWalk.paint(l);
		if (!dark && l.minX<=X+145 && l.minX+15>=X-145 && l.minZ<=Z+260 && l.minZ+15>=Z+100) {
			new Sunbird(new KingdomCanvas(2,l.minX-X,l.minZ-Z-194,
					(x,y,z,b)->l.state(x+X,64+y,z+Z+194,b))).build();
		}
	}

	private static void fortress(CourtStone c,int dx,int dz,int u,int v) {
		// Two flanking octagonal keeps, a cut-back southern court, and the old nave as the great hall.
		int depth = dz<0 ? 229 : 200;
		int wall = Math.max(Math.max(u-179,v-depth),u+v-depth-135);
		if (wall>30) return;
		int seed=RealmLandscape.hash(c.x(),c.z());
		if (wall<=4) {
			Block pavement=Math.min(u,v)<9 ? BASALT : DEEPSLATE_TILES;
			if(Math.min(u,v)==9 || wall==-6) pavement=CHISELED_POLISHED_BLACKSTONE;
			c.set(0,pavement);
		}
		if (u<=162 && dz>=-190 && dz<=185) BlackBasilica.paint(c,dx,dz);
		if(Math.abs(u-53)<=25 && Math.abs(dz+201)<=22)
			VeilSentinels.carve(c,dx<0?dx+53:dx-53,dz+201);

		int flank=u-158, back=v-depth+24;
		int r=CourtStone.radius(flank,back);
		if(r<=27) {
			GloamingWalls.keep(c,flank,back,r,25,dz<0?141:117,seed);
			return;
		}
		int along=u-179 >= v-depth ? v : u;
		if (along<=40 && wall>=-19 && wall<=16) {
			int d=CourtStone.radius(along-29,wall);
			if (d<=15) {
				GloamingWalls.keep(c,along-29,wall,d,14,dz>0?83:94,seed);
				return;
			}
		}
		if(wall < -9 || wall>8) return;
		int bay=CourtStone.repeat(along-4,19);
		int edge=Math.abs(wall);
		int rise=along<=16?29-Math.max(0,along-1)/2-Math.max(0,along-8):0;
		int peak=44+Math.max(0,14-along);
		if (along<=14 && edge>=4 && edge<=7) {
			// Split the gatehouse into three lancets beneath the stepped gable.
			int centre=along<=4 ? 0 : 9;
			int dxWindow=Math.abs(along-centre);
			int foot=centre==0 ? 32 : 25;
			int sill=foot+dxWindow/2;
			int crown=foot+17-2*dxWindow;
			if (dxWindow<=4 && edge<=5) {
				c.shaft(sill-1,crown+1,edge==4?RED_NETHER_BRICKS:CHISELED_DEEPSLATE);
				if(dxWindow<=2) {
					c.shaft(sill,crown,edge==4?SHROOMLIGHT:STAINED_GLASS.red());
					if (dxWindow==0) c.shaft(sill,crown-5,POLISHED_BLACKSTONE_WALL);
					c.set(sill+5,CHISELED_POLISHED_BLACKSTONE);
				}
			}
			if (edge==6 && dxWindow<=4) {
				c.set(crown+2,CHISELED_POLISHED_BLACKSTONE);
				c.set(sill-2,POLISHED_BLACKSTONE_BRICK_SLAB);
				if(dxWindow==4) c.shaft(sill-2,crown+2,DEEPSLATE_TILES);
			}
			if(edge==7 && dxWindow==4)c.shaft(crown+2,crown+7,POLISHED_BLACKSTONE_WALL);
			if (edge>4) return;
			if (dxWindow<=4) {
				c.shaft(Math.max(1,rise),sill-2,POLISHED_BLACKSTONE_BRICKS);
				c.shaft(crown+2,peak,DEEPSLATE_BRICKS);
				c.set(peak+1,POLISHED_BLACKSTONE);
				return;
			}
		}
		if (Math.abs(along-87)<=20) {
			if(edge<=4) c.shaft(1,44,POLISHED_BLACKSTONE_BRICKS);
			rosette(c,along-87,edge);
			if(edge==4) {
				c.set(45,POLISHED_BLACKSTONE);
				if(bay%4<2)c.shaft(46,47,DEEPSLATE_TILES);
			}
			return;
		}
		int lancet=along-(along<87 ? 57 : 117);
		if (Math.abs(lancet)<=9) {
			// Reserve the whole bay. At depths 8 and 9 an older buttress
			// otherwise stands clear of the wall and covers one light.
			if (edge<=7) CourtFittings.window(c,lancet,edge,true);
			return;
		}
		if(edge>4 && bay>2) return;
		if (edge>4) {
			if(rise>0) return;
			int h=48-5*(edge-5);
			c.shaft(1,h,edge==5?POLISHED_BLACKSTONE_BRICKS:DEEPSLATE_BRICKS);
			c.set(h+1,POLISHED_BLACKSTONE_BRICK_SLAB);
			if(bay==0 && edge==5) {
				c.shaft(49,55,POLISHED_BLACKSTONE_WALL);
				c.set(56,PEARLESCENT_FROGLIGHT);
				c.set(57,POLISHED_BLACKSTONE_SLAB);
			}
			return;
		}
		if(edge>1 || bay==0) {
			c.shaft(Math.max(1,rise),peak-4,POLISHED_BLACKSTONE_BRICKS);
			if (rise>0) {
				c.set(rise,CHISELED_DEEPSLATE);
				c.set(rise+1,RED_NETHER_BRICKS);
				if(along==0) c.set(rise+2,PEARLESCENT_FROGLIGHT);
			} else if(bay>=5 && bay<=8) {
				int high=34-Math.abs(13-2*bay);
				c.shaft(13,high,edge==4?AIR:edge==3?STAINED_GLASS.red():PEARLESCENT_FROGLIGHT);
				c.set(12,POLISHED_DEEPSLATE);
				c.set(high+1,CHISELED_POLISHED_BLACKSTONE);
			}
		}
		c.shaft(peak-4,peak,DEEPSLATE_BRICKS);
		if(edge==4) {
			c.set(peak-2,CHISELED_DEEPSLATE);
			c.set(peak+1,POLISHED_BLACKSTONE);
			if(bay%4<2)c.shaft(peak+2,peak+3,DEEPSLATE_TILES);
		}
	}
}
