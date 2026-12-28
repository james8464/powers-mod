package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The library's long reading wings surround a book market under the blossom trees. */
final class PetalCrown extends HighCourt {
	PetalCrown(KingdomCanvas c) {
		super(c);
	}

	@Override void build() {
		hall(35,Blocks.DARK_OAK_PLANKS);
		for (int s : SIDES) {
			tower(29*s,-61,10,s<0 ? 80 : 70,Blocks.DARK_OAK_PLANKS);
			c.box(27*s,1,-51,31*s,5,-49,Blocks.AIR);
			readingRoom(s);
			bench(20*s,-10,Blocks.CRAFTING_TABLE);
			bench(21*s,7,Blocks.CARTOGRAPHY_TABLE);
			grove(37*s,38,17);
			grove(49*s,57,13);
			// The west grove opens onto the tea garden.
			if (s>0) {
				grove(62,40,18);
				grove(76,24,13);
			}
			grove(50*s,-56,19);
			grove(68*s,-50,16);
		}
		IrisfallWings.paint(this);
		new IrisfallPorch(this).build();
		for (int s : SIDES) gardenWalk(s);
	}

	private void gardenWalk(int s) {
		for (int z=39;z<=56;z++) {
			c.box(32*s,0,z,36*s,0,z,z%4==0 ? BEAM : Blocks.CHERRY_PLANKS);
			if ((z-39)%5!=0) continue;
			for (int x : new int[]{31,37}) c.box(x*s,1,z,x*s,7,z,BEAM);
			c.box(30*s,7,z,38*s,7,z,BEAM);
			lantern(34*s,7,z,2);
		}
		for (int i=0;i<=6;i++) {
			int x=(31+i)*s;
			c.box(x,8,38,x,8,56,i%3==0 ? BEAM : Blocks.FLOWERING_AZALEA_LEAVES);
		}
	}

	private void readingRoom(int s) {
		if (!c.near(s<0?-76:30,-36,s<0?-30:76,12)) return;
		c.box(36*s,0,-32,72*s,0,8,Blocks.SPRUCE_PLANKS);
		c.box(36*s,6,-32,72*s,6,8,Blocks.DARK_OAK_PLANKS);
		for (int x=36;x<=72;x++) {
			int a=x*s;
			int peak=30-Math.abs(x-54);
			for (int z : new int[]{-32,8}) {
				c.box(a,1,z,a,peak,z,x%6==0?BEAM:Blocks.STRIPPED_BIRCH_LOG);
				c.box(a,1,z-Integer.signum(z),a,5,z-Integer.signum(z),x%6==0?BEAM:Blocks.BOOKSHELF);
			}
			c.box(a,peak,-34,a,peak+1,10,Blocks.DARK_OAK_PLANKS);
			if (x%6==0) c.box(a,5,-32,a,5,8,BEAM);
		}
		c.box(72*s,1,-32,72*s,12,8,BEAM);
		c.box(71*s,1,-31,71*s,5,7,Blocks.BOOKSHELF);
		for (int z : new int[]{-32,8}) {
			window(54*s,z,9,24,5,false);
			for (int x=42;x<=66;x+=12) readingLight(x*s,z,false);
		}
		for (int z=-24;z<=0;z+=12) readingLight(72*s,z,true);
		for (int z=-28;z<=4;z+=8) {
			c.box(36*s,5,z,71*s,5,z,BEAM);
			for (int x=42;x<=66;x+=6) lantern(x*s,5,z,2);
			for (int x : new int[]{45,63}) c.box(x*s,1,z,x*s,5,z,BEAM);
			if (z==-12) continue;
			for (int x : new int[]{39,57}) {
				c.box(x*s,1,z-2,x*s,4,z+2,Blocks.BOOKSHELF);
				c.box(x*s,5,z-2,x*s,5,z+2,BEAM);
			}
		}
		for (int z : new int[]{-22,-2}) {
			bench(50*s,z,Blocks.LECTERN);
			bench(65*s,z,Blocks.CARTOGRAPHY_TABLE);
		}
		c.box(30*s,0,-13,70*s,0,-11,Blocks.WOOL.purple());
		c.box(33*s,1,-14,38*s,4,-10,Blocks.AIR);
		c.box(34*s,7,-14,38*s,11,-10,Blocks.AIR);
		c.box(52*s,1,7,56*s,5,8,Blocks.AIR);
		c.box(52*s,0,-10,56*s,0,8,Blocks.WOOL.magenta());
	}

	private void readingLight(int x,int z,boolean side) {
		int s=side?Integer.signum(x):Integer.signum(z);
		for (int i=-2;i<=2;i++) {
			int a=x+(side?0:i), b=z+(side?i:0);
			for (int h=2;h<=4;h++) {
				Block glass = Math.abs(i)+Math.abs(h-3)==1 ? Blocks.STAINED_GLASS.pink() : c.glass;
				c.put(a,h,b,glass);
				c.put(a-(side?s:0),h,b-(side?0:s),Blocks.AIR);
			}
		}
	}

}
