package com.powers.realm.worldgen;

import com.powers.StillMirrorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import static com.powers.realm.worldgen.RealmLandscape.FLOOR;
import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** Here the memories have nearly touched the glass. Three furnace mouths face into the breach. */
public final class AshenGlass {
	private static final int X=-888,Z=936,EDGE=202;
	public static final BlockPos LANDING=new BlockPos(X,FLOOR,Z+64);
	public static final BlockPos WEST=new BlockPos(X-40,FLOOR+2,Z+10);
	public static final BlockPos EAST=new BlockPos(X+38,FLOOR+2,Z+18);
	public static final BlockPos NORTH=new BlockPos(X-4,FLOOR+2,Z-44);
	private static final Direction[] FACING={Direction.NORTH,Direction.EAST,Direction.SOUTH,Direction.WEST};
	private static final BlockPos[] SITES={LANDING,WEST,EAST,NORTH};

	// The first three embers burn just beyond the furnace mouths. The broken groups
	// at the extremes catch the eye of someone arriving on foot from the open sea.
	private static final int[][] EMBERS={
			{-45,10},{43,18},{-4,-49},
			{-10,58},{6,49},{-8,34},{8,21},{-7,1},{8,-16},{-9,-29},
			{-18,50},{-26,37},{-34,28},{-43,16},{20,49},{26,40},{36,32},
			{-34,-11},{-16,-39},{37,-1},{25,-22},{-24,4},{24,22},
			{-67,38},{-84,54},{-86,53},{-111,66},{-75,-43},{-76,-45},
			{2,-75},{19,-93},{22,-94},{61,-38},{81,-23},{97,-29},{98,-30},
			{116,-19},{115,-18},{131,-8},{71,61},{32,85},{17,103},{15,104}
	};

	private AshenGlass() {}

	public static double weight(double x,double z) {
		double u=x-X-.5,v=z-Z-.5;
		if (Math.abs(u)>=EDGE || Math.abs(v)>=EDGE) return 0;
		double t=Math.clamp((EDGE-Math.sqrt(u*u+v*v))/86,0,1);
		return t*t*(3-2*t);
	}

	static boolean column(RealmLandscape land,int x,int z) {
		int u=x-X,v=z-Z;
		if (Math.abs(u)>=EDGE || Math.abs(v)>=EDGE) return false;
		// Own a whole bed cell at the boundary with StillSea.fragment.
		int a=u&~1,b=v&~1;
		double r=Math.sqrt(a*a+b*b);
		if (r>=EDGE-2) return false;
		double coast=168-r+20*noise(a+31,b,39)+9*noise(a,b+7,13)+3*noise(a,b,5);
		if (coast<=0) return false;

		int heat=ashes(u,v);
		// A dark backing beneath the deepest echo keeps the remaining mirror readable.
		if (coast>4) land.put(x,-24,z,Blocks.CONCRETE.black());
		BlockState skin=surface(u,v,heat,coast);
		land.state(x,FLOOR,z,skin);
		if (heat==0) {
			land.put(x,FLOOR+1,z,Blocks.SOUL_FIRE);
			return true;
		}
		if (u==-40 && v==10) pair(land,x,FLOOR+2,z,StillMirrorBlock.furnace(Direction.EAST));
		else if (u==38 && v==18) pair(land,x,FLOOR+2,z,StillMirrorBlock.furnace(Direction.WEST));
		else if (u==-4 && v==-44) pair(land,x,FLOOR+2,z,StillMirrorBlock.furnace(Direction.SOUTH));
		else if (u==-46 && v==11 || u==44 && v==17 || u==-3 && v==-50)
			pair(land,x,FLOOR+3,z,StillMirrorBlock.fragment(Blocks.OAK_PLANKS));
		else drift(land,x,z,a,b);
		return true;
	}

	private static int ashes(int u,int v) {
		int nearest=49;
		for (var fire:EMBERS) {
			int dx=u-fire[0],dz=v-fire[1];
			nearest=Math.min(nearest,dx*dx+dz*dz);
		}
		return nearest;
	}

	private static BlockState surface(int u,int v,int heat,double coast) {
		if (u==0 && v==64) return Blocks.LODESTONE.defaultBlockState();
		int key=hash(u+391,v-87);
		if (heat==0) return Blocks.SOUL_SOIL.defaultBlockState();
		if (heat<=2+key%5) return (key%5==0?Blocks.BEDROCK:key%3==0?Blocks.SOUL_SOIL:Blocks.BLACKSTONE).defaultBlockState();
		// Reflections under the three pieces and a last unburnt pool at the landing.
		for (var site:SITES) {
			int dx=u+X-site.getX(),dz=v+Z-site.getZ();
			if (dx*dx+dz*dz<=7+key%4) return StillMirrorBlock.surface();
		}
		if (coast<5) return StillMirrorBlock.surface();
		int s=u+(int)Math.round(12*noise(u,v+17,40)+3*noise(u-73,v,9));
		int t=v+(int)Math.round(9*noise(u-28,v,32)+2*noise(u,v-38,7));
		double dust=noise(s+2,t,6);
		// Two washes curl around the long black tongue between the landing and the north fire.
		double inlet=(s-.37*t+16)/14.0, second=(t+.38*s-7)/15.0;
		double west=inlet*inlet+(t-8.)*(t-8.)/1700;
		double east=second*second+(s-31.)*(s-31.)/780;
		double pool=Math.min(west,east)+dust*.19;
		double soot=.71*noise(s+71,t+13,28)+.39*noise(s+14,t,12)+.18*dust;
		double split=Math.abs(noise(s-19,t,41)+.18*noise(s,t,11)+dust*.035);
		if (soot+(25-Math.min(coast,25))*.046>.57 || pool<.23) return StillMirrorBlock.surface();
		Block rock;
		if (split<.035 && pool>1) rock=key%3==0?Blocks.SOUL_SOIL:Blocks.DYED_TERRACOTTA.black();
		else if (pool<.68 || soot>.37) rock=Blocks.STAINED_GLASS.cyan();
		else if (pool<1 || soot>.25) rock=key%9==0?Blocks.DEEPSLATE:Blocks.DYED_TERRACOTTA.cyan();
		else if (soot>.06) rock=key%11==0?Blocks.SMOOTH_BASALT:Blocks.CONCRETE.gray();
		else if (soot>-.2) rock=key%19==0?Blocks.BEDROCK:key%4==0?Blocks.BLACKSTONE:Blocks.SMOOTH_BASALT;
		else if (soot>-.33) rock=key%7==0?Blocks.COAL_BLOCK:Blocks.BLACKSTONE;
		else rock=key%22==0?Blocks.COAL_BLOCK:Blocks.CONCRETE.black();
		return rock.defaultBlockState();
	}

	private static void drift(RealmLandscape land,int x,int z,int a,int b) {
		int mark=hash(a+142,b-33);
		if (mark%100>=52+25*noise(a,b,18)) return;
		boolean across=(mark&256)==0, bed=(mark>>>14)%8==0;
		int along=(across?x:z)&1;
		if (((across?z:x)&1)!=(mark>>9&1) || !bed && along!=(mark>>10&1)) return;
		// Match both halves of a bed before deciding whether the cell is free.
		for (var fire:EMBERS) if (Math.abs(a-fire[0])<=3 && Math.abs(b-fire[1])<=3) return;
		for (var site:SITES) if (Math.abs(a+X-site.getX())<=6 && Math.abs(b+Z-site.getZ())<=6) return;
		int key=hash(b-92,a-12),depth=key%100;
		int y=depth<69 ? 66+depth*depth/980 : depth<87 ? 72+(depth-69)*2/3 : 90+(key>>>8)%54;
		if (y<74 && passage(a,b)) return;
		BlockState state;
		if (bed) {
			boolean reverse=(mark&2048)!=0;
			var face=across?Direction.EAST:Direction.SOUTH;
			state=StillMirrorBlock.bed(reverse?face.getOpposite():face,(along!=0)^reverse);
		} else if ((key>>>9)%3==0 && (y>=76 || a*a+b*b>84*84)) {
			state=StillMirrorBlock.furnace(FACING[key>>>18&3]);
		} else state=StillMirrorBlock.fragment((key&4096)==0?Blocks.GRASS_BLOCK:Blocks.OAK_PLANKS);
		pair(land,x,y,z,state);
	}

	private static boolean passage(int a,int b) {
		if (Math.abs(a)>48 || b< -52 || b>72) return false;
		if (Math.abs(a)<=5) return true;
		// Leave a low casting lane between every pair. The sky stays broken above it.
		for (int i=0;i<SITES.length;i++) for (int j=0;j<i;j++) {
			int dx=SITES[i].getX()-SITES[j].getX(),dz=SITES[i].getZ()-SITES[j].getZ();
			int u=X+a-SITES[j].getX(),v=Z+b-SITES[j].getZ();
			int l2=dx*dx+dz*dz, projection=u*dx+v*dz,cross=u*dz-v*dx;
			if (projection>=0 && projection<=l2 && cross*cross<25*l2) return true;
		}
		return false;
	}

	private static void pair(RealmLandscape land,int x,int y,int z,BlockState state) {
		land.state(x,y,z,state);
		land.state(x,2*StillSea.PLANE-1-y,z,StillMirrorBlock.reflection(state));
	}
}
