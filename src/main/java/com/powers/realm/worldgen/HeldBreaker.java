package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** The sea hanging over Elderbough. The falling lip leaves a hollow behind the foam. */
final class HeldBreaker {
	private static final Block DEEP=Blocks.STAINED_GLASS.blue(), SURF=Blocks.STAINED_GLASS.lightBlue();
	private static final Block VEIL=Blocks.STAINED_GLASS.cyan(), MIST=Blocks.STAINED_GLASS.white();
	private static final Block FROST=Blocks.PACKED_ICE, FOAM=Blocks.CALCITE;

	private HeldBreaker() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(383,335,486,376)) return;
		for (int x=Math.max(383,c.minX);x<=Math.min(486,c.minX+15);x++) {
			double width=(x-421)/(x<421?38.:65.);
			double swell=Math.max(0,1-width*width);
			double shoulder=1-.26*Math.exp(-Math.pow((x-452)/8.,2));
			int height=(int)Math.round(swell*(45+4*noise(x,31,9)+2*noise(x,2,4))*shoulder);
			if (height<1) continue;
			int axis=350+(int)Math.round(4*noise(x,9,22)-5*width*width);
			double reach=Math.min(1,height/31.);
			int turn=axis+(int)Math.round(6*reach);
			int tip=turn+(int)Math.round(reach*(10+3*noise(x,54,6)));
			for (int z=Math.max(c.minZ-5,335);z<=Math.min(c.minZ+15,tip);z++) {
				int d=z-axis;
				double rough=noise(x,z,4);
				// The back rises gradually. The seaward face retreats as the crest breaks.
				double rear=Math.clamp(1+d/(14*reach+2),0.,1.);
				double face=d<=0?rear:.64*Math.pow(Math.max(0,1-d/(16*reach+1)),2);
				int top=2+(int)Math.round(height*face+rough*reach);
				if (top>2) {
					c.box(x,3,z,x,top,z,Blocks.BLUE_ICE);
					c.put(x,top,z,d>0 && rough>.42?FROST:VEIL);
					if (top>4) c.put(x,top-1,z,rough>.1?SURF:DEEP);
				}
				if (d<0) continue;
				// The underside of the barrel lifts off the trough before rolling down again.
				double u=(z-turn)/(double)Math.max(1,tip-turn);
				double curl=Math.max(0,u);
				double drop=curl*curl*(.20+.16*noise(x,48,7));
				double arc=d/(double)Math.max(1,turn-axis);
				double under=d==0?.43:.46+.33*Math.sqrt(Math.min(1,arc));
				int low=2+(int)Math.round(height*(under-drop)+rough);
				int high=2+(int)Math.round(height*(1-.09*Math.min(1,Math.abs(u))-drop)+rough);
				for (int y=Math.max(3,low);y<=high;y++) {
					int skin=Math.min(high-y,y-low);
					int salt=hash(x+y*13,z);
					boolean breaking=z>=tip-1 || skin==0 && rough>.18;
					Block material=breaking?(salt%4==0?MIST:salt%3==0?FOAM:FROST):
							skin==0?SURF:skin==1?VEIL:skin==2?Blocks.BLUE_ICE:DEEP;
					c.put(x,y,z,material);
				}
				if (z==tip && reach>.4) {
					int length=1+(int)Math.round((noise(x,29,3)+1)*3*reach);
					c.box(x,low-length,z,x,low-1,z,SURF);
					if (hash(x,2)%3==0) c.put(x,low-length-2,z,MIST);
					for (int i=1;i<=5 && z+i<=376;i++) {
						int seed=hash(x,i);
						if (seed%7<i) continue;
						int y=high+seed%4-i*i/3;
						c.put(x,y,z+i,seed%3==0?FROST:MIST);
					}
				}
			}
		}
	}
}
