package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import com.powers.realm.TempleRite;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** The old west quarry. The wet forecourt leads under the broken lip to a dry, ribbed sanctuary. */
final class SevenTemple {
	private static final Block PALE=Blocks.SMOOTH_QUARTZ, CARVED=Blocks.CHISELED_QUARTZ_BLOCK;
	private static final Block ASH=Blocks.TUFF_BRICKS, STONE=Blocks.STONE_BRICKS;
	private static final Block LIT=Blocks.OCHRE_FROGLIGHT;
	private static final int[] SIDES={-1,1};

	private SevenTemple() {}

	static void paint(KingdomCanvas city) {
		if (!city.near(-210,-320,-140,-286)) return;
		// Keep the same axes as the city. The threshold, altar and rose share the centre line.
		var c=new KingdomCanvas(0,city.minX,city.minZ+303,(x,y,z,b)->city.state(x,y,z-303,b));
		for (int x=Math.max(-209,c.minX);x<=Math.min(-140,c.minX+15);x++)
			for (int z=Math.max(-16,c.minZ);z<=Math.min(16,c.minZ+15);z++) {
				if (x>=-155) court(c,x,z);
				else passage(c,x,z);
			}
		if (c.near(-157,-13,-140,13)) {
			for (int s : SIDES) {
				pier(c,-142,8*s,s);
				buttress(c,s);
			}
			door(c);
		}
		if (c.near(-208,-16,-160,16)) {
			for (int s : SIDES) {
				for (int x : new int[]{-161,-166}) lamp(c,x,5*s,32,s);
				for (int x : new int[]{-178,-186,-194,-202}) lamp(c,x,14*s,34,s);
				flame(c,-204,s*13);
			}
			chains(c);
			altar(c);
			SevenLights.paint(city);
		}
	}

	private static void court(KingdomCanvas c,int x,int z) {
		int w=Math.abs(z);
		double rough=noise(x,z,5);
		int edge=11+(int)Math.round(1.8*rough);
		if (w>edge+2) return;
		int rise=Math.max(0,w-8);
		int floor=26+rise+Math.max(0,(int)Math.round(rough*rise));
		int roof=52-Math.max(0,w-6)*2+(int)Math.round(2*rough);
		if (roof<=floor+2) return;
		c.box(x,floor+1,z,x,roof-1,z,Blocks.AIR);
		int salt=hash(x,z);
		c.put(x,floor,z,w>4 ? rough>.35 ? Blocks.MOSS_BLOCK : Blocks.GRASS_BLOCK
				: w<2 || (rough+w*.08<.32) ? salt%3==1 ? STONE : Blocks.MOSSY_STONE_BRICKS
				: salt%3==0 ? Blocks.GRAVEL : Blocks.GRASS_BLOCK);
		if (w>5 && salt%4==0) c.put(x,floor+1,z,Blocks.FERN);
		for (int y=roof;y<roof+3;y++) c.put(x,y,z,rough>0 ? Blocks.TUFF : Blocks.ANDESITE);
		if (w>=edge) c.box(x,floor,z,x,roof,z,rough<-.15 ? Blocks.MOSSY_COBBLESTONE : Blocks.TUFF);
		else if (w>6 && salt%4==0) c.put(x,roof-1,z,Blocks.HANGING_ROOTS);
	}

	private static void pier(KingdomCanvas c,int x,int z,int s) {
		// The north pier lost its collar. Moss has taken the exposed bed behind it.
		for (int h : new int[]{26,47}) {
			c.box(x-2,h,z-2,x+2,h,z+2,Blocks.QUARTZ_BRICKS);
			c.box(x-1,h+1,z-1,x+1,h+2,z+1,CARVED);
		}
		c.box(x-1,29,z-1,x+1,46,z+1,Blocks.QUARTZ_PILLAR);
		for (int t : SIDES) {
			c.box(x+t,29,z-1,x+t,46,z-1,Blocks.AIR);
			c.box(x+t,29,z+1,x+t,46,z+1,Blocks.AIR);
		}
		for(int y=29;y<=46;y++) {
			if (s<0 && y>=35 && y<=39) c.put(x+1,y,z,Blocks.MOSSY_COBBLESTONE);
			if (s>0 && (y==33 || y==41)) c.box(x-1,y,z-1,x+1,y,z+1,CARVED);
			if (y>=(s<0 ? 30 : 39))
				c.state(x+2,y,z,Blocks.VINE.defaultBlockState().setValue(BlockStateProperties.WEST,true));
			if (y>=34 && y<=45)
				c.state(x,y,z-2*s,Blocks.VINE.defaultBlockState()
						.setValue(s>0 ? BlockStateProperties.SOUTH : BlockStateProperties.NORTH,true));
		}
		c.box(x-2,48,z-2,x+2,50,z+2,STONE);
		c.box(x-2,51,z-2,x+2,54,z+2,Blocks.TUFF);
	}

	private static void buttress(KingdomCanvas c,int s) {
		c.box(-157,26,4*s,-155,44,8*s,Blocks.QUARTZ_BRICKS);
		c.box(-155,27,4*s,-155,42,4*s,Blocks.QUARTZ_PILLAR);
		c.box(-155,27,8*s,-155,42,8*s,Blocks.QUARTZ_PILLAR);
		c.box(-154,26,4*s,-154,27,8*s,PALE);
		for (int y : new int[]{29,33,37,41}) {
			c.box(-155,y,5*s,-155,y+1,7*s,Blocks.AIR);
			c.box(-156,y,5*s,-156,y+1,7*s,y==37 ? Blocks.RED_NETHER_BRICKS : Blocks.POLISHED_ANDESITE);
			c.put(-156,y,6*s,y==37 ? LIT : CARVED);
			c.box(-154,y-1,5*s,-154,y-1,7*s,Blocks.QUARTZ_SLAB);
		}
		c.box(-156,43,4*s,-154,44,8*s,Blocks.QUARTZ_BRICKS);
		c.box(-156,45,3*s,-155,48,8*s,ASH);
		c.box(-155,45,4*s,-155,47,4*s,CARVED);
	}

	private static void door(KingdomCanvas c) {
		c.box(-157,26,-4,-155,26,4,PALE);
		c.box(-155,26,-3,-155,26,3,LIT);
		c.box(-154,26,-1,-153,26,1,Blocks.QUARTZ_BRICKS);
		c.put(-154,26,0,Blocks.LODESTONE);
		c.box(-157,27,-3,-157,33,3,Blocks.SMOOTH_STONE);
		c.put(-157,30,0,CARVED);
		c.box(-157,34,-4,-155,34,4,PALE);
		c.put(-157,34,0,Blocks.REDSTONE_LAMP);
		c.box(-155,35,-4,-155,39,4,Blocks.QUARTZ_BRICKS);
		for (int z=-4;z<=4;z++) {
			int offset=Math.abs(z);
			c.box(-155,40,z,-155,45-offset,z,ASH);
			c.put(-154,45-offset,z,Blocks.QUARTZ_SLAB);
			c.put(-154,35,z,Blocks.QUARTZ_SLAB);
			if (offset<3) c.put(-155,38,z,offset==0 ? LIT : CARVED);
		}
		c.box(-155,39,0,-155,42,0,LIT);
		c.put(-154,38,0,Blocks.STAINED_GLASS.red());
	}

	private static void passage(KingdomCanvas c,int x,int z) {
		int w=Math.abs(z), u=-x;
		// The entry tunnel opens out in three paired splays, with a high arch over the wheel.
		int span=u<=167 ? 6 : Math.min(16,6+(u-167)*2);
		if(w>span) return;
		boolean rib=u<=167 ? u==161 || u==166 : u>=178 && (u-178)%8==0 && u<=202;
		int spring=span==6 ? 34 : 41;
		int top=spring+(span==6 ? 4 : 14)-Math.max(0,w-2)*Math.max(0,w-2)/(span==6 ? 5 : 18);
		if (rib) top--;
		if (w==span || u==209) {
			c.box(x,26,z,x,55,z,ASH);
			c.box(x,26,z,x,28,z,STONE);
			c.put(x,29,z,Blocks.POLISHED_ANDESITE);
			return;
		}
		c.box(x,27,z,x,top-1,z,Blocks.AIR);
		c.box(x,top,z,x,56,z,rib ? Blocks.DEEPSLATE_BRICKS : ASH);
		c.put(x,top,z,rib ? Blocks.POLISHED_TUFF : Blocks.TUFF_BRICKS);
		int salt=hash(x,z);
		// A low limestone course continues around each pier and into the passage.
		if (w==span-1 || rib && w==span-2) {
			if (rib) c.box(x,27,z,x,top,z,Blocks.POLISHED_TUFF);
			c.box(x,26,z,x,27,z,Blocks.POLISHED_ANDESITE);
			c.put(x,28,z,Blocks.STONE_BRICK_SLAB);
			if (rib) {
				c.put(x,28,z,STONE);
				c.put(x,29,z,Blocks.CHISELED_STONE_BRICKS);
				c.put(x,spring,z,Blocks.CHISELED_TUFF_BRICKS);
			}
		}
		if (u>167 && w==15 && !rib) {
			c.box(x,30,z,x,top,z,STONE);
			if (u<205 && (u-178)%4==0) c.box(x,32,z,x,top-2,z,Blocks.DEEPSLATE_BRICKS);
		}
		Block path=salt%9==0 ? Blocks.CRACKED_STONE_BRICKS : salt%3==0 ? Blocks.POLISHED_ANDESITE : STONE;
		if (w==3 || w==12) path=Blocks.POLISHED_TUFF;
		// A dark double file from the gate splits into an octagonal procession round the dais.
		int dx=Math.abs(u-189), rim=Math.max(Math.max(dx,w)*2,dx+w+5);
		if (u<=182 && w==2 || rim==16 || rim==24 && (w>3 || u>189)) path=Blocks.DEEPSLATE_TILES;
		if (u<181 && w==0 && u%4==0 || rim==16 && (w==0 || dx==0)) path=Blocks.CHISELED_STONE_BRICKS;
		if ((w==3 && (u-160)%6==0) || (w==12 && (u-178)%4==0)) path=LIT;
		c.put(x,26,z,path);
	}

	// The two ferry chains above the east arch. One still carries its lamp.
	private static void chains(KingdomCanvas c) {
		if (!c.near(-174,-10,-167,10)) return;
		for (int z=-7;z<=7;z++) {
			int w=Math.abs(z), crown=51-w, lintel=38-Math.max(0,w-2);
			c.box(-169,lintel,z,-168,crown,z,Blocks.DEEPSLATE_TILES);
			c.put(-170,crown,z,Blocks.QUARTZ_BRICKS);
			c.put(-170,lintel,z,Blocks.POLISHED_TUFF);
			if (w>5) continue;
			c.box(-169,39,z,-169,crown-1,z,Blocks.POLISHED_BLACKSTONE);
			if (w==3 || w==5 || w==0) c.box(-170,39,z,-170,crown-1,z,Blocks.QUARTZ_PILLAR);
			else {
				c.box(-169,40,z,-169,crown-2,z,LIT);
				c.box(-170,40,z,-170,crown-2,z,w==4 ? Blocks.STAINED_GLASS.orange() : Blocks.STAINED_GLASS.yellow());
			}
			c.put(-170,38,z,w==0 ? CARVED : Blocks.CUT_COPPER.waxed().exposed());
		}
		for (int s : SIDES) {
			int z=s*6;
			c.box(-171,32,z,-171,44,z,Blocks.POLISHED_TUFF);
			c.box(-173,41,z,-172,41,z,Blocks.CHISELED_TUFF_BRICKS);
			c.box(-173,s>0 ? 35 : 38,z,-173,40,z,Blocks.IRON_CHAIN);
			if (s>0) {
				c.put(-173,34,z,LIT);
				c.put(-173,33,z,Blocks.CHISELED_TUFF_BRICKS);
				for (int t : SIDES) c.put(-173,34,z+t,Blocks.COPPER_GRATE.waxed().exposed());
			}
		}
	}

	private static void lamp(KingdomCanvas c,int x,int z,int y,int s) {
		c.box(x,y-1,z,x,y+2,z,LIT);
		c.box(x,y-2,z,x,y-2,z,Blocks.CHISELED_TUFF_BRICKS);
		c.box(x,y+3,z,x,y+3,z,Blocks.CHISELED_TUFF_BRICKS);
		c.box(x,y-1,z-s,x,y+2,z-s,Blocks.COPPER_GRATE.waxed().exposed());
		if (y<34) return;
		c.box(x,y-3,z-2*s,x,y-3,z,Blocks.POLISHED_TUFF);
		c.put(x,y-2,z-2*s,Blocks.CAMPFIRE);
		c.stair(x,y-4,z-2*s,Blocks.TUFF_BRICK_STAIRS,s>0 ? Direction.SOUTH : Direction.NORTH);
	}

	private static void flame(KingdomCanvas c,int x,int z) {
		c.box(x,27,z,x,32,z,Blocks.POLISHED_BLACKSTONE_BRICKS);
		c.put(x,33,z,Blocks.CHISELED_TUFF_BRICKS);
		c.put(x,34,z,Blocks.CAMPFIRE);
	}

	private static void altar(KingdomCanvas c) {
		for (var k : ColourKingdom.ALL) {
			var feet=TempleRite.feet(k);
			int x=feet.getX()-ColourKingdom.RED.x(), z=feet.getZ()-TempleRite.DAIS.getZ();
			pedestal(c,x,z,TempleRite.colour(k));
		}
		pedestal(c,-189,0,Blocks.QUARTZ_BLOCK);
		for (int s : SIDES) {
			c.box(-191,27,2*s,-191,29,2*s,Blocks.QUARTZ_PILLAR);
			c.put(-191,30,2*s,CARVED);
			c.box(-190,28,2*s,-188,28,2*s,Blocks.QUARTZ_SLAB);
			c.box(-190,27,2*s,-188,27,2*s,Blocks.QUARTZ_BRICKS);
		}
	}

	private static void pedestal(KingdomCanvas c,int x,int z,Block inlay) {
		for (int i=-2;i<=2;i++) for (int j=-2;j<=2;j++) {
			int a=Math.abs(i), b=Math.abs(j);
			if (a+b>=4) continue;
			c.put(x+i,26,z+j,a+b==2 ? LIT : Blocks.QUARTZ_BRICKS);
			c.put(x+i,27,z+j,a==2 || b==2 ? Blocks.QUARTZ_SLAB : i==0 || j==0 ? inlay : PALE);
		}
		c.put(x,27,z,Blocks.SMOOTH_STONE);
	}
}
