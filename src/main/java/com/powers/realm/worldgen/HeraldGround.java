package com.powers.realm.worldgen;

import com.powers.realm.RealmKind;
import com.powers.realm.RealmLandmarkType;
import com.powers.realm.RealmLayout;
import net.minecraft.world.level.block.state.BlockState;

import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.world.level.block.Blocks.CHISELED_DEEPSLATE;
import static net.minecraft.world.level.block.Blocks.CHISELED_POLISHED_BLACKSTONE;
import static net.minecraft.world.level.block.Blocks.CHISELED_QUARTZ_BLOCK;
import static net.minecraft.world.level.block.Blocks.CUT_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_BRICKS;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_TILES;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_TILE_STAIRS;
import static net.minecraft.world.level.block.Blocks.END_ROD;
import static net.minecraft.world.level.block.Blocks.GILDED_BLACKSTONE;
import static net.minecraft.world.level.block.Blocks.GOLD_BLOCK;
import static net.minecraft.world.level.block.Blocks.IRON_BARS;
import static net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE_WALL;
import static net.minecraft.world.level.block.Blocks.PRISMARINE_BRICKS;
import static net.minecraft.world.level.block.Blocks.QUARTZ_BRICKS;
import static net.minecraft.world.level.block.Blocks.QUARTZ_PILLAR;
import static net.minecraft.world.level.block.Blocks.QUARTZ_SLAB;
import static net.minecraft.world.level.block.Blocks.QUARTZ_STAIRS;
import static net.minecraft.world.level.block.Blocks.SHROOMLIGHT;
import static net.minecraft.world.level.block.Blocks.SMOOTH_QUARTZ;
import static net.minecraft.world.level.block.Blocks.SMOOTH_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.SOUL_LANTERN;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;

/** The six memory stones share their bearings. Keep the arrival side open and the
 * five-block summoning circle level. The ribs beyond it break a Herald's sight. */
final class HeraldGround {
	private static final com.powers.realm.MemorySite SITE = RealmLayout.sites(RealmKind.DARK).stream()
			.filter(s -> s.landmarkType() == RealmLandmarkType.HERALD_COURT).findFirst().orElseThrow();

	private HeraldGround() {}

	static void paint(RealmLandscape land, BlockState ground) {
		int x = land.minX - SITE.x(), z = land.minZ - SITE.z();
		if (x > 22 || x + 15 < -22 || z > 15 || z + 15 < -24) return;
		boolean dark = land.realm == RealmAtlas.DARK;
		var c = new KingdomCanvas(0,x,z,(u,y,v,state) ->
				land.state(u+SITE.x(), RealmLandscape.FLOOR+y, v+SITE.z(), state));
		for (int u=x;u<x+16;u++) for (int v=z;v<z+16;v++) {
			int a=Math.abs(u), b=Math.abs(v);
			// A compass cut into the walking surface. Preserve the central
			// force block so existing court bearings remain valid.
			int longAxis=Math.max(a,b), shortAxis=Math.min(a,b);
			if (longAxis>0 && longAxis<=12 && a+b<=18) {
				if (!dark) c.put(u,0,v,SMOOTH_SANDSTONE);
				if (shortAxis==0 && longAxis<=10) {
					c.put(u,0,v,longAxis==6 || longAxis==10
							? (dark ? GILDED_BLACKSTONE : GOLD_BLOCK)
							: (dark ? POLISHED_BLACKSTONE : CUT_SANDSTONE));
				} else if ((shortAxis==1 && longAxis<=5) || a+b==6 || (a==b && a<5)) {
					c.put(u,0,v,dark ? DEEPSLATE_TILES : PRISMARINE_BRICKS);
				} else if (longAxis==12 || a+b==18) {
					c.put(u,0,v,dark ? POLISHED_BLACKSTONE_BRICKS : CUT_SANDSTONE);
				} else if ((shortAxis==longAxis && a>=6) || (shortAxis==7 && longAxis==8)) {
					c.put(u,0,v,dark ? CHISELED_DEEPSLATE : CHISELED_QUARTZ_BLOCK);
				}
			}
			// Two courses flank a broad processional strip. The studs measure
			// a two-block dodge. Glass covers the light so nobody falls in.
			if (a==3 && v>=-17 && v<=14) {
				c.put(u,0,v,b%2==0 ? (dark ? CHISELED_POLISHED_BLACKSTONE : CHISELED_QUARTZ_BLOCK)
						: (dark ? POLISHED_BLACKSTONE : CUT_SANDSTONE));
			}
			int rim=Math.max(Math.max(a,b)*2,a+b+5);
			if (rim>=26 && rim<=27 && a>=4 && b>=2) {
				c.put(u,0,v,dark ? DEEPSLATE_TILES : QUARTZ_BRICKS);
			}
			if ((a==4 && b>=3 && b<=10) || (b==2 && a>=5 && a<=11)) {
				c.put(u,-1,v,dark ? SOUL_LANTERN : OCHRE_FROGLIGHT);
				c.put(u,0,v,dark ? STAINED_GLASS.cyan() : STAINED_GLASS.orange());
			}
		}
		var p=new KingdomLot(c,0,0,0);
		// The two pairs are offset so one diagonal always looks through.
		fin(p.at(-13,-5,1),dark,ground,7);
		fin(p.at(13,5,3),dark,ground,5);
		fin(p.at(11,-10,0),dark,ground,9);
		fin(p.at(-10,10,2),dark,ground,4);
		if (dark) {
			// A split crest. The cleft runs all the way out behind the seat.
			for (int i=-13;i<=13;i++) {
				int a=Math.abs(i);
				if (a<3) continue;
				int h=(i<0 ? 17 : 12)-Math.abs(a-6)*2;
				if (h<1) continue;
				int front=-20+Math.max(0,a-7);
				for (int y=1;y<=h;y++) {
					int shift=y/5;
					for (int j=0;j<4;j++) p.state(i,y,front-j+shift,ground);
					if (a==5 || a==8) p.put(i,y,front+shift+1,POLISHED_BLACKSTONE_BRICKS);
					if (a==6 && y<h-2) p.put(i,y,front+shift,STAINED_GLASS.red());
					if (a==6 && y<h-2 && y%4==1) p.put(i,y,front+shift-1,SHROOMLIGHT);
				}
				int foot = front+1;
				p.put(i,1,foot,DEEPSLATE_BRICKS);
				p.stair(i,1,foot+1,POLISHED_BLACKSTONE_BRICK_STAIRS,NORTH);
				if (a==4 || a==9) {
					p.box(i,1,foot,i,h+2,foot,POLISHED_BLACKSTONE_BRICKS);
					p.box(i,2,foot+1,i,4,foot+1,DEEPSLATE_TILES);
					p.stair(i,5,foot+1,DEEPSLATE_TILE_STAIRS,NORTH);
					p.put(i,h+3,foot,POLISHED_BLACKSTONE_WALL);
					p.put(i,h+4,foot,IRON_BARS);
					p.put(i,3,foot+2,SOUL_LANTERN);
					p.put(i,2,foot+2,CHISELED_DEEPSLATE);
					p.stair(i,1,foot+3,POLISHED_BLACKSTONE_BRICK_STAIRS,NORTH);
				}
				if (a==6) {
					p.put(i,1,foot,CHISELED_POLISHED_BLACKSTONE);
					p.put(i,h-1,front+(h-1)/5+1,GILDED_BLACKSTONE);
				}
			}
		} else {
			// An open sunrise on the northern horizon, stepped in three planes.
			for (int i=-14;i<=14;i++) {
				int a=Math.abs(i), rise=(int)Math.round(Math.sqrt(196-i*i));
				int z0=-20+Math.max(0,a-10);
				p.box(i,rise+2,z0-2,i,rise+4,z0,SMOOTH_QUARTZ);
				p.put(i,rise+3,z0+1,CUT_SANDSTONE);
				p.put(i,rise+2,z0+1,a%3==0 ? GOLD_BLOCK : CHISELED_QUARTZ_BLOCK);
				p.put(i,rise+4,z0+1,PRISMARINE_BRICKS);
				p.put(i,rise+5,z0,QUARTZ_SLAB);
				if (a%3==0) {
					int ray = a==0 ? 7 : a==3 ? 4 : 2;
					p.box(i,rise+5,z0-1,i,rise+4+ray,z0-1,QUARTZ_PILLAR);
					p.box(i,rise+5,z0,i,rise+3+ray,z0,CUT_SANDSTONE);
					p.put(i,rise+5+ray,z0-1,GOLD_BLOCK);
					p.put(i,rise+6+ray,z0-1,END_ROD);
					p.box(i,rise,z0-1,i,rise+1,z0-1,STAINED_GLASS.yellow());
					p.put(i,rise+2,z0+2,CHISELED_QUARTZ_BLOCK);
					p.corbel(i,rise+1,z0+1,QUARTZ_STAIRS,NORTH);
				}
				if (a>=12) {
					p.box(i,1,z0-2,i,rise+2,z0,QUARTZ_BRICKS);
					p.box(i,1,z0+1,i,rise+1,z0+1,a==13 ? CUT_SANDSTONE : QUARTZ_PILLAR);
					p.box(i,1,z0+2,i,2,z0+2,SMOOTH_QUARTZ);
					p.stair(i,1,z0+3,QUARTZ_STAIRS,NORTH);
					p.stair(i,3,z0+2,QUARTZ_STAIRS,NORTH);
					p.put(i,2,z0+2,a==13 ? GOLD_BLOCK : PRISMARINE_BRICKS);
					if (a==13) p.box(i,4,z0+1,i,7,z0+1,STAINED_GLASS.cyan());
				}
			}
		}
	}

	private static void fin(KingdomLot p, boolean dark, BlockState ground, int height) {
		if (!p.near(-3,-4,3,2)) return;
		var stone=dark ? POLISHED_BLACKSTONE_BRICKS : QUARTZ_BRICKS;
		var stair=dark ? POLISHED_BLACKSTONE_BRICK_STAIRS : QUARTZ_STAIRS;
		for (int i=-2;i<=2;i++) {
			int h=height-Math.abs(i)*2;
			if (h<1) continue;
			for (int y=1;y<=h;y++) {
				p.state(i,y,-2,ground);
				p.state(i,y,-1,ground);
				p.put(i,y,0,i==0 ? (dark ? GILDED_BLACKSTONE : CUT_SANDSTONE) : stone);
			}
			p.stair(i,h+1,0,stair,NORTH);
			p.box(i,1,-3,i,h,-3,i==0 ? (dark ? DEEPSLATE_TILES : QUARTZ_PILLAR) : stone);
			p.stair(i,1,-4,stair,SOUTH);
			p.stair(i,h+1,-3,stair,SOUTH);
			p.box(i,h+1,-2,i,h+1,-1,stone);
			if (i==0) {
				p.put(i,2,-3,dark ? CHISELED_DEEPSLATE : CHISELED_QUARTZ_BLOCK);
				p.put(i,3,-3,dark ? GILDED_BLACKSTONE : GOLD_BLOCK);
				p.put(i,h+2,-2,dark ? POLISHED_BLACKSTONE_WALL : QUARTZ_SLAB);
			}
			if (!dark && h>=2) {
				p.put(i,1,0,PRISMARINE_BRICKS);
				p.put(i,1,-3,PRISMARINE_BRICKS);
			}
			p.stair(i,1,1,stair,NORTH);
		}
		p.put(0,2,0,dark ? SOUL_LANTERN : OCHRE_FROGLIGHT);
		p.corbel(0,3,1,stair,NORTH);
	}
}
