package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.SeaVault.BONE;
import static com.powers.realm.worldgen.SeaVault.COPPER;
import static com.powers.realm.worldgen.SeaVault.DARK;
import static com.powers.realm.worldgen.SeaVault.GOLD;
import static com.powers.realm.worldgen.SeaVault.IRIS;
import static com.powers.realm.worldgen.SeaVault.LIGHT;
import static com.powers.realm.worldgen.SeaVault.SEA;
import static com.powers.realm.worldgen.SeaVault.SEAL;
import static com.powers.realm.worldgen.SeaVault.SIDES;
import static com.powers.realm.worldgen.SeaVault.TIDE;
import static com.powers.realm.worldgen.SeaVault.WHITE;

/** The four porches have two orders of arches. Behind each is a bay with a much
 * higher pointed arch, so the full lantern comes into view a little at a time. */
final class SeaArcade {
	private SeaArcade() {}

	private static final int[] OUTER={55,54,53,51,49,46,42};
	private static final int[] INNER={64,63,62,61,60,59,57,55,52,48,45};
	private static final int[] SIDE={51,50,48,45,40};
	private static final int[] GROIN={58,57,56,54,52,49,46,42};
	private static final Block ICE=Blocks.STAINED_GLASS.lightBlue();
	private static final Block SILL=Blocks.POLISHED_TUFF;

	static void paint(KingdomLot p) {
		if (p.near(-23,45,23,58)) {
			gate(p);
			for (int s:SIDES) window(p,s);
		}
		if (p.near(-16,21,16,34)) {
			for (int s:SIDES) pier(p,s*12,27);
			crossing(p);
		}
		// One corner belongs to each face. The adjacent face meets it
		// at the far column, never repainting this side's stained glass.
		if (p.near(21,19,50,52)) transept(p);
		if (p.near(12,10,27,29)) groin(p);
	}

	// A black and turquoise line continues from foot to foot. At the
	// keystone the two mouldings part to cradle a small wheel of glass.
	private static void gate(KingdomLot p) {
		for (int s:SIDES) {
			for (int i=0;i<=9;i++) {
				int x=s*i, y=i<OUTER.length ? OUTER[i] : 27;
				if (i>=7) {
					p.box(x,27,49,x,66,52,i==7 ? DARK : Blocks.STONE_BRICKS);
					p.box(x,27,48,x,42,48,i==7 ? BONE : SEA);
					p.box(x,27,53,x,42,53,i==7 ? WHITE : DARK);
				} else {
					p.box(x,y,49,x,66,52,Blocks.TUFF_BRICKS);
					p.box(x,y,48,x,y+2,53,DARK);
					p.box(x,y+1,48,x,y+1,53,SEA);
					for (int z:new int[]{47,54}) {
						int to=i==0 ? y+1 : OUTER[i-1];
						p.box(x,y,z,x,to,z,WHITE);
						p.put(x,to+1,z,DARK);
						p.put(x,to+2,z,COPPER);
						p.put(x,to+3,z,DARK);
						if (i==0) p.put(x,y-1,z,SEAL);
						else p.corbel(x,y-1,z,Blocks.POLISHED_CALCITE_STAIRS,s>0 ? Direction.EAST : Direction.WEST);
					}
				}
			}
			for (int z:new int[]{47,54}) {
				int x=s*7;
				p.box(x,27,z,x,42,z,BONE);
				p.box(x+s,27,z,x+s,45,z,DARK);
				p.box(x+s*2,27,z,x+s*2,47,z,SEA);
				for (int y:new int[]{29,40}) {
					p.box(x,y,z,x+2*s,y,z,COPPER);
					p.put(x+s,y,z,SEAL);
				}
			}
			portalPier(p,s);
			p.box(7*s,63,49,7*s,68,51,SEA);
		}
		for (int x=-9;x<=9;x++) {
			for (int y=57;y<=67;y++) {
				int r=x*x+(y-62)*(y-62);
				if (r>25) continue;
				Block glass=r<=2 ? LIGHT : Math.abs(x)==Math.abs(y-62) ? IRIS : r<=9 ? TIDE : ICE;
				if (r<=12) p.box(x,y,49,x,y,52,glass);
				else p.box(x,y,48,x,y,53,r<=20 ? DARK : WHITE);
			}
			p.box(x,67,49,x,68,52,DARK);
			p.put(x,68,53,SEA);
			p.corbel(x,67,53,Blocks.DARK_PRISMARINE_STAIRS,Direction.NORTH);
		}
	}

	private static void portalPier(KingdomLot p,int s) {
		int a=8*s,b=10*s;
		p.box(a,27,51,b,42,55,Blocks.STONE_BRICKS);
		p.box(a,27,55,b,39,55,DARK);
		p.box(a,27,56,b,31,56,Blocks.TUFF_BRICKS);
		p.box(9*s,27,56,9*s,38,56,BONE);
		p.box(9*s,31,55,9*s,45,55,SEA);
		p.box(a,40,54,b,41,55,COPPER);
		p.box(a,42,54,b,43,54,DARK);
		p.put(9*s,42,55,SEAL);
		p.box(a,27,57,b,27,57,SILL);
		for (int i=27;i<=30;i++) p.put(9*s,i,57,Blocks.CHISELED_TUFF_BRICKS);
		p.put(9*s,31,57,LIGHT);
		p.stair(9*s,32,57,Blocks.PRISMARINE_BRICK_STAIRS,Direction.NORTH);
		p.box(a,27,46,b,29,48,SILL);
		p.box(9*s,30,46,9*s,40,47,BONE);
		p.put(9*s,37,46,LIGHT);
		p.corbel(9*s,40,45,Blocks.DARK_PRISMARINE_STAIRS,Direction.SOUTH);
		p.box(9*s,41,46,9*s,42,48,DARK);
		p.put(9*s,41,46,SEAL);
	}

	private static void window(KingdomLot p,int s) {
		int mid=15*s;
		for (int x=mid-4;x<=mid+4;x++) {
			int u=Math.abs(x-mid), y=SIDE[u];
			p.box(x,27,49,x,30,51,Blocks.STONE_BRICKS);
			p.put(x,30,48,WHITE);
			for (int j=31;j<y;j++) {
				boolean seam=u==0 || j==37 || j==43;
				Block glass=u==4 || j+1==y ? ICE : u==3 || j==31 ? TIDE : Blocks.GLASS;
				p.put(x,j,50,seam ? DARK : glass);
				if (u==0 && j>=34) p.put(x,j,49,j==37 || j==43 ? SEAL : SEA);
			}
			p.box(x,y,49,x,66,51,Blocks.STONE_BRICKS);
			p.box(x,y,49,x,u==0 ? y+1 : SIDE[u-1],51,WHITE);
			if (u!=4) p.box(x,56+u,49,x,62-u,51,u==0 ? ICE : u==1 ? TIDE : SEA);
			p.box(x,63,48,x,63,51,SEA);
			p.box(x,65,48,x,66,51,DARK);
		}
		for (int i:new int[]{10,20}) {
			int x=i*s;
			p.box(x,27,48,x,67,52,DARK);
			p.box(x,30,47,x,58,47,BONE);
			p.box(x,30,53,x,58,53,BONE);
			p.box(x,27,47,x,29,53,Blocks.TUFF_BRICKS);
			for (int y:new int[]{30,43,55,59,64}) {
				p.box(x,y,47,x,y,53,COPPER);
				p.put(x,y,47,SEAL);
				p.put(x,y,53,SEAL);
			}
			p.box(x,60,48,x,68,50,SEA);
			p.put(x,54,47,LIGHT);
		}
		// Four low, sheltered steps up to the sea side of the glass.
		p.box(mid-4,27,46,mid+4,28,49,SILL);
		p.box(mid-4,29,47,mid+4,29,49,SEA);
		for (int x=mid-4;x<=mid+4;x++) for (int i=0;i<4;i++)
			p.stair(x,27+i,45+i,Blocks.STONE_BRICK_STAIRS,Direction.SOUTH);
		for (int x:new int[]{mid-4,mid+4}) {
			p.box(x,28,46,x,30,47,DARK);
			p.put(x,31,47,LIGHT);
			p.put(x,32,47,Blocks.PRISMARINE_BRICK_SLAB);
		}
		p.box(mid-1,30,49,mid+1,30,49,LIGHT);
	}

	// A bundled pier has a cool, luminous heart visible only from the aisle,
	// and white rolls at the corners. The capital fans into the vault above.
	private static void pier(KingdomLot p,int x,int z) {
		var q=p.at(x,z,0);
		for (int i=-3;i<=3;i++) for (int j=-3;j<=3;j++) {
			int a=Math.abs(i),b=Math.abs(j), d=a+b;
			if (d>4) continue;
			boolean lip=a==3 || b==3 || d==4;
			q.box(i,27,j,i,28,j,d<3 ? DARK : SILL);
			if (lip) {
				q.stair(i,29,j,Blocks.TUFF_BRICK_STAIRS,inward(i,j));
				q.corbel(i,46,j,Blocks.DARK_PRISMARINE_STAIRS,inward(i,j));
				q.put(i,47,j,SEA);
				q.put(i,48,j,COPPER);
				q.put(i,49,j,DARK);
				continue;
			}
			q.box(i,29,j,i,65,j,Blocks.STONE_BRICKS);
			Block shaft=d==3 ? BONE : d==2 ? DARK : SEA;
			q.box(i,31,j,i,44,j,shaft);
			if (d==2 && (i==0 || j==0)) {
				q.put(i,36,j,SEAL);
				q.box(i,37,j,i,39,j,TIDE);
				q.put(i,40,j,SEAL);
				q.put(i/2,38,j/2,LIGHT);
			}
			q.put(i,30,j,SEA);
			q.put(i,45,j,SEA);
			q.box(i,46,j,i,50,j,COPPER);
			q.box(i,51,j,i,68,j,d==3 ? DARK : SEA);
			q.box(i,69,j,i,74,j,Blocks.PRISMARINE);
		}
		for (int i=0;i<4;i++) {
			var face=q.at(0,0,i);
			face.put(0,30,3,SEAL);
			face.put(0,46,3,GOLD);
			face.put(0,47,3,SEAL);
			face.put(0,48,3,LIGHT);
			face.corbel(0,49,4,Blocks.PRISMARINE_BRICK_STAIRS,Direction.NORTH);
			face.put(0,50,3,DARK);
			face.put(0,51,3,SEA);
		}
	}

	private static Direction inward(int x,int z) {
		if (Math.abs(x)>Math.abs(z)) return x>0 ? Direction.WEST : Direction.EAST;
		return z>0 ? Direction.NORTH : Direction.SOUTH;
	}

	private static void crossing(KingdomLot p) {
		for (int i=-10;i<=10;i++) {
			int u=Math.abs(i),y=INNER[u],end=u==0 ? y+1 : INNER[u-1];
			p.box(i,y,26,i,end+4,28,DARK);
			p.box(i,end+5,26,i,74,28,Blocks.PRISMARINE);
			for (int z:new int[]{25,29}) {
				p.box(i,y,z,i,end,z,WHITE);
				p.put(i,end+1,z,DARK);
				p.put(i,end+2,z,COPPER);
				p.put(i,end+3,z,DARK);
				if (i!=0) p.corbel(i,y-1,z,Blocks.POLISHED_CALCITE_STAIRS,i>0 ? Direction.EAST : Direction.WEST);
				if (u==6 || u==1) p.put(i,end+2,z,SEAL);
			}
			if (u>=3 && u<=8) {
				int top=69-Math.abs(6-u)*2;
				p.box(i,end+6,26,i,top,28,u==6 ? TIDE : ICE);
				p.put(i,top+1,26,SEA);
			}
			p.put(i,72,25,COPPER);
		}
		p.box(0,63,25,0,65,29,SEAL);
		p.put(0,62,27,LIGHT);
		p.put(0,61,27,TIDE);
	}

	// Chamfered arcade between two adjacent bundles, running on the diagonal.
	private static void groin(KingdomLot p) {
		for (int i=0;i<16;i++) {
			int x=12+i,z=27-i,k=Math.min(i,15-i),y=GROIN[7-k];
			int top=k==7 ? y+1 : GROIN[6-k];
			p.box(x,y,z-1,x,74,z+1,DARK);
			p.box(x,y,z-2,x,top,z+2,WHITE);
			for (int s:SIDES) {
				p.put(x,top+1,z+2*s,SEA);
				p.put(x,top+2,z+2*s,COPPER);
			}
			if (k>=3) p.box(x,top+4,z-1,x,70,z+1,k==7 ? SEA : TIDE);
		}
	}

	private static void transept(KingdomLot p) {
		// A fan of light on the diagonal. Narrow stone mullions divide
		// the shallow gallery from the open water beyond it.
		for (int x=21;x<=50;x++) {
			int z=71-x, edge=Math.min(x-21,50-x), k=edge%7;
			int y=57+Math.min(k,7-k)*2;
			p.box(x,27,z-1,x,29,z+2,Blocks.STONE_BRICKS);
			p.box(x,30,z-1,x,30,z+2,DARK);
			p.box(x,y,z-1,x,67,z+1,DARK);
			p.box(x,y,z-1,x,y+1,z+1,WHITE);
			if (k==0 || edge==14) {
				p.box(x,30,z-1,x,y,z+1,SEA);
				p.box(x,30,z-2,x,54,z-2,BONE);
				p.box(x,30,z+2,x,54,z+2,BONE);
				for (int j:new int[]{32,43,54}) p.box(x,j,z-2,x,j,z+2,COPPER);
			} else {
				for (int j=31;j<y;j++) {
					Block b=j==41 || j==52 ? SEA : Math.abs(j-45)==k ? TIDE : ICE;
					if (k==1 || k==6) b=TIDE;
					p.box(x,j,z,x,j,z+1,b);
				}
			}
			p.put(x,67,z+2,COPPER);
			p.box(x,66,z-2,x,67,z-2,Blocks.PRISMARINE);
		}
	}
}
