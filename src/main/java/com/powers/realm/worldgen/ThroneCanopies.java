package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The heraldic seat is visible down the whole aisle. Its backdrop has to read from
 * the nave, while candles, steps and the witness benches sit at the visitor's scale. */
final class ThroneCanopies extends CrownWing {
	private static final Block SILVER=Blocks.POLISHED_ANDESITE;
	private static final Block PINK=Blocks.STRIPPED_CHERRY_WOOD;
	private static final Block ROSE=Blocks.STRIPPED_MANGROVE_WOOD;

	ThroneCanopies(KingdomCanvas c) { super(c); }

	@Override void build() {
		if(!c.near(-12,-46,12,-26))return;
		switch(c.index) {
			case 0 -> ironHall();
			case 1 -> citrusCourt();
			case 2 -> radiance();
			case 3 -> heartwood();
			case 4 -> shell();
			case 5 -> stars();
			case 6 -> screens();
		}
	}

	private void ironHall() {
		for(int s:SIDES) {
			int u=s*8;
			c.box(u-1,4,-41,u+1,5,-39,BLACK);
			c.box(u,6,-40,u,23,-40,OAK);
			c.box(u,10,-40,u,11,-39,BRASS);
			brace(u,14,-40,s*3,19,-40,PINE);
			brace(u,12,-40,u,18,-32,OAK);
			c.box(u,17,-41,u,18,-31,PINE);
			c.box(u-1,18,-32,u+1,19,-31,OAK);
			lamp(u,17,-32,5);
			c.box(u-s,19,-40,u+s,21,-40,Blocks.RED_NETHER_BRICKS);
			c.put(u,22,-39,GOLD);
			// The two swords stand in stone sockets. Each centre flute catches the hearth light.
			c.box(u,4,-34,u,6,-34,MORTAR);
			c.box(u-1,7,-34,u+1,7,-34,BLACK);
			c.box(u,8,-34,u,13,-34,Blocks.IRON_BLOCK);
			c.box(u,9,-35,u,12,-35,SILVER);
			c.box(u-2,14,-34,u+2,14,-34,BRASS);
			c.put(u,14,-33,GOLD);
			c.box(u,15,-34,u,16,-34,BLACK);
			c.put(u,17,-34,BRASS);
		}
		c.box(-8,19,-41,8,20,-40,OAK);
		for(int x=-7;x<=7;x++) {
			int a=Math.abs(x),low=14+a/2;
			c.box(x,low,-40,x,19,-40,a==7?ASH:Blocks.WOOL.red());
			c.put(x,low,-39,a%3==0?GOLD:BRASS);
			c.put(x,21,-40,a%2==0?BLACK:PINE);
			if(a%3==0)c.put(x,22,-40,Blocks.LANTERN);
		}
	}

	private void citrusCourt() {
		for(int s:SIDES) {
			for(int v:new int[]{-41,-32}) {
				int u=s*6;
				c.box(u-1,4,v-1,u+1,5,v+1,HONEY);
				c.box(u,6,v,u,15,v,Blocks.QUARTZ_PILLAR);
				c.box(u-1,15,v-1,u+1,16,v+1,IVORY);
				c.put(u,7,v+1,BRASS);
				c.put(u,14,v+1,GOLD);
			}
			c.box(6*s,17,-41,6*s,18,-32,BRASS);
			for(int i=0;i<7;i++) {
				int x=(6-i)*s, h=17+i*(12-i)/8;
				c.box(x,h-1,-42,x,h,-31,SEA);
				c.put(x,h,-30,BRASS);
				c.put(x,h-1,-30,i%2==0?HONEY:IVORY);
				c.put(x,h+1,-30,Blocks.QUARTZ_SLAB);
				if(i%2==0)c.box(x,h-2,-40,x,h-2,-33,HONEY);
			}
			c.box(8*s,4,-35,8*s,5,-34,Blocks.CUT_RED_SANDSTONE);
			c.box(8*s,6,-35,8*s,9,-35,Blocks.ACACIA_LOG);
			oval(Blocks.AZALEA_LEAVES,8*s,10,-35,2,2,2);
			c.put(8*s,9,-33,Blocks.SHROOMLIGHT);
			c.put(9*s,9,-36,Blocks.PUMPKIN);
		}
		c.box(0,18,-31,0,21,-31,BRASS);
		oval(c.lamp,0,17,-31,1,1,1);
		c.put(0,15,-31,GOLD);
	}

	private void radiance() {
		for(int x=-10;x<=10;x++) {
			int d=Math.abs(x),y=11+chord(10,d);
			c.box(x,2,-43,x,y,-42,d%4==0?HONEY:Blocks.SMOOTH_SANDSTONE);
			c.box(x,y,-43,x,y+2,-41,IVORY);
			c.put(x,y+2,-40,BRASS);
			c.put(x,y+3,-41,Blocks.SANDSTONE_SLAB);
			for(int h=6;h<y;h++) {
				int k=h-12;
				int r=x*x+k*k;
				boolean ray=d==0||d==Math.abs(k)||d==Math.abs(k)*2||Math.abs(k)==2*d;
				c.put(x,h,-41,r<21||ray?c.lamp:r>=64?HONEY:Blocks.STAINED_GLASS.orange());
				if(ray && r>=49)c.put(x,h,-40,GOLD);
				// A leaded sun over the lyre. Glaze the bright core in front
				// so the rays and the carved spokes read against the light.
				if(r<24) {
					int ring=d+Math.abs(k);
					Block glaze=ring==0 ? GOLD : ring==2 ? BRASS :
							ray ? Blocks.STAINED_GLASS.yellow() : Blocks.STAINED_GLASS.orange();
					c.put(x,h,-40,glaze);
					if (ring==4 && (d==0 || k==0)) c.put(x,h,-39,Blocks.CHISELED_SANDSTONE);
				}
			}
		}
		for(int s:SIDES)for(int i=0;i<4;i++) {
			int x=(6+i)*s,h=8+i*3,z=-34-i;
			c.box(x,3,z,x,h,z,Blocks.QUARTZ_PILLAR);
			c.put(x,h-1,z,HONEY);
			c.put(x,h,z,GOLD);
			c.put(x,h+1,z,c.lamp);
			c.put(x,h+2,z,Blocks.END_ROD);
		}
	}

	private void heartwood() {
		taper(OAK,8,5,-40,2,9,13,-40,2);
		taper(OAK,9,13,-40,2,2,21,-38,1);
		taper(PINE,7,12,-40,1,6,18,-32,1);
		taper(OAK,-8,5,-41,2,-9,16,-39,2);
		taper(OAK,-9,16,-39,2,3,21,-39,1);
		taper(OAK,-9,16,-39,1,-6,22,-33,1);
		for(int s:SIDES) {
			int u=6*s,y=s>0?19:22;
			oval(Blocks.AZALEA_LEAVES,u,y,-35,5,3,4);
			oval(Blocks.FLOWERING_AZALEA_LEAVES,u-s*2,y+1,-37,5,2,4);
			for(int i=0;i<5;i++) {
				int h=y-4-RealmLandscape.hash(i,s)%4;
				c.box(u+i-2,h,-32,u+i-2,y,-32,Blocks.OAK_LEAVES);
				if(i==2||i==3)c.put(u+i-2,h,-32,c.lamp);
			}
			c.box(6*s,4,-35,6*s,5,-34,Blocks.MOSSY_STONE_BRICKS);
			c.put(6*s,6,-34,Blocks.MOSS_BLOCK);
			c.put(6*s,7,-34,Blocks.FLOWERING_AZALEA);
		}
	}

	private void shell() {
		// Staggered ribs converge on the shell's hinge behind the sovereign.
		for(int i=-9;i<=9;i++) {
			int d=Math.abs(i),h=22-d*d/9-(d%3==2?1:0),z=-41+d*d/12;
			Block rib=d%3==0?IVORY:d%3==1?SEA:DARK;
			c.box(i,3,z-1,i,h,z,rib);
			c.box(i,h-1,z,i,h+1,z+1,PATINA);
			c.put(i,h+2,z+1,Blocks.QUARTZ_SLAB);
			if(d%3==0)c.box(i,13,z+1,i,h,z+1,Blocks.QUARTZ_PILLAR);
			if(d%3==1)c.put(i,h-2,z+1,c.lamp);
			if(d>=6)c.box(i,4,z-2,i,6,z+2,DARK);
		}
		oval(IVORY,0,18,-39,3,3,2);
		oval(c.lamp,0,18,-38,2,2,2);
		for(int s:SIDES) {
			c.box(7*s,4,-34,7*s,6,-33,DARK);
			c.put(7*s,7,-33,c.lamp);
			c.put(7*s,8,-33,Blocks.DARK_PRISMARINE_SLAB);
		}
	}

	private void stars() {
		for(int s:SIDES) {
			c.box(9*s,3,-41,9*s,22,-40,MORTAR);
			c.box(9*s,6,-40,9*s,19,-40,Blocks.POLISHED_BASALT);
			c.box(8*s,19,-41,10*s,20,-40,SILVER);
			c.box(9*s,19,-39,9*s,20,-31,BLACK);
			brace(9*s,14,-40,9*s,19,-34,SILVER);
			c.box(9*s,16,-31,9*s,19,-31,Blocks.IRON_CHAIN);
			c.put(9*s,15,-31,c.lamp);
			c.put(9*s,14,-31,BRASS);
		}
		for(int x=-8;x<=8;x++) {
			int d=Math.abs(x), h=24-d/2;
			c.box(x,4,-41,x,h,-41,BLACK);
			c.box(x,h-1,-40,x,h,-39,SILVER);
			c.put(x,h,-38,BRASS);
			for(int j=8;j<h-2;j++) {
				int r=x*x+(j-15)*(j-15);
				if(r>=49&&r<65)c.put(x,j,-40,BRASS);
				else if(RealmLandscape.hash(x,j)%8==0)c.put(x,j,-41,c.lamp);
			}
		}
		for(int i=-3;i<=3;i++) {
			c.put(i,20,-40,c.lamp);
			c.put(0,20+i,-40,c.lamp);
		}
		c.put(0,20,-39,GOLD);
	}

	private void screens() {
		for(int s:SIDES) {
			for(int i=0;i<7;i++) {
				int x=(4+i)*s,v=-42+i;
				c.box(x,5,v,x,17,v+1,i%3==0?OAK:Blocks.STAINED_GLASS.pink());
				for(int y:new int[]{5,8,15,17})c.put(x,y,v+1,PINK);
				if(i%3==0) {
					c.box(x,2,v,x,20,v,ROSE);
					c.box(x,17,v+1,x,18,-32,OAK);
					lamp(x,16,-32,5+i/2);
				}
			}
			c.box(s*7,4,-35,s*7,5,-34,ROSE);
			c.put(s*7,6,-34,Blocks.POTTED_ALLIUM);
			c.stair(s*6,4,-34,Blocks.CHERRY_STAIRS,s>0?Direction.EAST:Direction.WEST);
		}
		for(int x=-11;x<=11;x++) {
			int d=Math.abs(x),h=18+Math.max(0,5-d)+Math.max(0,d-7)*(d-7)/4;
			c.box(x,h,-42,x,h+1,-31,ROSE);
			c.box(x,h,-31,x,h+1,-30,OAK);
			c.put(x,h,-29,PINK);
			c.put(x,h+2,-30,Blocks.CHERRY_SLAB);
			if(d<=4)c.box(x,17,-41,x,h,-41,d%2==0?PINK:ROSE);
		}
	}
}
