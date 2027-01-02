package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** A small captive sun and two dressing frames. Follow the inlaid conductors out from the switch. */
final class HeartForge {
	private static final Block TILE=Blocks.DEEPSLATE_TILES, RIB=Blocks.POLISHED_BLACKSTONE;
	private static final Block STEEL=Blocks.POLISHED_ANDESITE, WHITE=Blocks.SMOOTH_QUARTZ;
	private static final Block COPPER=Blocks.CUT_COPPER.waxed().unaffected();
	private static final Block SEAL=Blocks.CHISELED_COPPER.waxed().exposed();
	private static final Block MESH=Blocks.COPPER_GRATE.waxed().exposed();
	private static final Block FILTER=Blocks.COPPER_GRATE.waxed().weathered();
	private static final Block RED=Blocks.STAINED_GLASS.red(), LIGHT=Blocks.SEA_LANTERN;
	private static final Block FIRE=Blocks.SHROOMLIGHT;
	private static final int[] SIDES={-1,1};

	private HeartForge() {}

	static void paint(KingdomCanvas c) {
		if(!c.near(78,-62,124,-26)) return;
		var p=new KingdomLot(c,104,-44,0);
		for(int x=Math.max(-20,c.minX-104);x<=Math.min(20,c.minX-89);x++)
			for(int z=Math.max(-18,c.minZ+44);z<=Math.min(18,c.minZ+59);z++) {
				int edge=Math.max(Math.max(Math.abs(x)-2,Math.abs(z)),Math.abs(x)+Math.abs(z)-13);
				if(edge>18) continue;
				int roof=5-Math.max(0,edge-11);
				p.box(x,-18,z,x,-17,z,TILE);
				if(edge==18) {
					p.box(x,-16,z,x,roof,z,TILE);
					p.box(x,-14,z,x,-9,z,WHITE);
					p.put(x,-8,z,COPPER);
					p.put(x,-7,z,LIGHT);
				} else {
					p.put(x,-16,z,edge>=16?RIB:edge>=14?MESH:STEEL);
					p.box(x,-15,z,x,roof-1,z,Blocks.AIR);
					p.box(x,roof,z,x,roof+1,z,edge==11?SEAL:TILE);
					if(edge==12) p.put(x,roof,z,FIRE);
				}
			}
		if(p.near(-26,-6,-6,6)) switchRoom(p);
		for(int s:SIDES) {
			if(p.near(-17,s*4,12,s*17)) {
				ducts(p,s);
				booth(p,s);
			}
			p.box(-6,-16,0,-6,-16,s*10,COPPER);
			p.box(-6,-16,s*10,-3,-16,s*10,COPPER);
			p.put(-6,-16,s*10,SEAL);
		}
		if(p.near(14,-11,19,11)) condenser(p);
		if(p.near(-1,-10,14,10)) sun(p);
	}

	private static void switchRoom(KingdomLot p) {
		p.box(-26,-16,-3,-19,-10,3,RIB);
		p.box(-26,-15,-2,-19,-11,2,Blocks.AIR);
		p.box(-26,-16,-2,-6,-16,2,WHITE);
		p.box(-26,-16,0,-6,-16,0,COPPER);
		for(int s:SIDES) {
			for(int x:new int[]{-25,-21,-17,-13}) {
				p.box(x,-15,3*s,x,-10,3*s,STEEL);
				p.put(x,-11,3*s,LIGHT);
				p.put(x,-15,3*s,SEAL);
				p.box(x,-10,0,x,-10,s*2,SEAL);
			}
			p.box(-24,-16,s*2,-8,-16,s*2,MESH);
			p.box(-24,-17,s*2,-8,-17,s*2,LIGHT);
			p.box(-17,-15,3*s,-13,-15,3*s,RIB);
		}
		// A real lamp behind the switch, visible just over the operator's hand.
		p.put(-13,-14,-3,Blocks.IRON_BLOCK);
		p.put(-13,-13,-3,Blocks.REDSTONE_LAMP);
		p.state(-13,-14,-2,Blocks.LEVER.defaultBlockState()
				.setValue(BlockStateProperties.ATTACH_FACE,AttachFace.WALL)
				.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.SOUTH));
		p.workstation(-16,-14,3,Blocks.SMITHING_TABLE);
		p.workstation(-14,-14,3,Blocks.GRINDSTONE);
	}

	private static void ducts(KingdomLot p,int s) {
		// Replaceable filters behind a bank of bowed intake ribs.
		for(int x:new int[]{-9,-4,1,6,11}) {
			p.box(x-2,-15,16*s,x+1,-6,17*s,RIB);
			p.box(x-1,-14,16*s,x,-8,16*s,FILTER);
			p.box(x-1,-13,17*s,x,-12,17*s,LIGHT);
			p.box(x+1,-15,15*s,x+1,-6,15*s,STEEL);
			p.put(x+1,-10,15*s,SEAL);
			for(int j=0;j<4;j++) {
				p.box(x,-6+j,(15-j)*s,x+1,-5+j,(15-j)*s,STEEL);
				p.put(x,-6+j,(15-j)*s,MESH);
			}
		}
		p.box(-10,-4,11*s,12,-3,12*s,RIB);
		p.box(-10,-4,11*s,12,-4,11*s,COPPER);
		for(int x:new int[]{-9,-4,1,6,11}) {
			p.box(x,-2,11*s,x,3,11*s,Blocks.IRON_CHAIN);
			p.put(x,-4,11*s,SEAL);
		}
		// Forge tools to the north, cooling and inspection bench to the south.
		p.box(-14,-15,8*s,-13,-15,13*s,STEEL);
		p.put(-13,-14,9*s,s<0?Blocks.ANVIL:Blocks.CAULDRON);
		p.put(-13,-14,11*s,s<0?Blocks.BLAST_FURNACE:Blocks.CARTOGRAPHY_TABLE);
		p.put(-13,-14,12*s,Blocks.LANTERN);
	}

	private static void booth(KingdomLot p,int s) {
		var b=p.at(0,s*10,0);
		b.box(-2,-16,-2,2,-16,2,WHITE);
		b.put(0,-16,0,Blocks.LODESTONE);
		b.box(2,-15,-2,2,-10,2,RIB);
		b.box(2,-14,-1,2,-11,1,LIGHT);
		b.box(1,-14,-1,1,-11,1,RED);
		for(int side:SIDES) {
			b.box(-2,-15,side*2,1,-15,side*2,STEEL);
			b.box(-1,-14,side*2,1,-11,side*2,Blocks.GLASS);
			b.box(-2,-14,side*2,-2,-10,side*2,COPPER);
			b.put(-2,-12,side*2,SEAL);
			b.put(-2,-14,side*2,LIGHT);
			b.corbel(-2,-11,side,Blocks.POLISHED_BLACKSTONE_STAIRS,side<0?Direction.NORTH:Direction.SOUTH);
			b.put(0,-16,side,MESH);
			b.put(0,-17,side,FIRE);
		}
		b.box(-2,-10,-2,2,-10,2,RIB);
		b.box(-1,-10,-1,1,-10,1,MESH);
		b.box(-1,-9,-1,1,-9,1,FIRE);
		b.box(-1,-8,-1,1,-7,1,COPPER);
		b.box(0,-6,0,0,-5,s,SEAL);
		b.box(2,-8,0,7,-7,0,COPPER);
		b.box(7,-8,0,7,-7,-4*s,COPPER);
		for(int x:new int[]{2,5,7}) b.put(x,-8,0,SEAL);
	}

	// Bent heat pipes return to an insulated manifold behind the crucible.
	private static void condenser(KingdomLot p) {
		p.box(18,-14,-10,19,-3,10,RIB);
		p.box(17,-13,-10,17,-12,10,COPPER);
		p.box(17,-5,-10,17,-4,10,STEEL);
		for(int z=-9;z<=9;z+=3) {
			p.box(18,-11,z,18,-6,z,z==0?LIGHT:FIRE);
			p.box(17,-11,z,17,-6,z,z==0?RED:MESH);
			p.put(17,-12,z,SEAL);
			p.put(17,-5,z,SEAL);
			for(int y:new int[]{-10,-7}) p.box(16,y,z-1,16,y,z+1,FILTER);
		}
		for(int s:SIDES) {
			p.box(15,-15,s*9,15,-4,s*9,Blocks.POLISHED_BASALT);
			p.box(14,-15,s*9,14,-13,s*9,SEAL);
			p.box(15,-4,s*9,17,-4,s*9,COPPER);
			p.box(15,-12,s*9,17,-12,s*9,COPPER);
			p.put(14,-12,s*9,LIGHT);
		}
	}

	private static void sun(KingdomLot p) {
		var q=p.at(7,0,0);
		// Split the field cage at eye level. The orange mantle shows through the garnet shell.
		for(int x=-7;x<=7;x++) for(int z=-7;z<=7;z++) {
			int r=x*x+z*z;
			if(r>49) continue;
			q.put(x,-16,z,r>=38?SEAL:r>=27?MESH:RIB);
			if(r>=27) q.put(x,-17,z,FIRE);
			if(r<14) {
				q.box(x,-15,z,x,-14,z,r<5?FIRE:COPPER);
				q.box(x,1,z,x,4,z,r<5?RED:SEAL);
				q.put(x,0,z,r<5?FIRE:RIB);
			}
			for(int y=-5;y<=5;y++) {
				int d=r+y*y;
				if(d>25) continue;
				if(d>=17 || d<=9) q.put(x,y-7,z,d>=17?RED:d>=5?FIRE:LIGHT);
			}
		}
		for(int i=0;i<4;i++) {
			var a=q.at(0,0,i);
			a.box(-1,-15,6,1,-12,6,RIB);
			a.box(-1,-2,6,1,3,6,RIB);
			// Leave an open sightline through the equator of the sun.
			a.box(0,-11,6,0,-10,6,RIB);
			a.box(0,-5,6,0,-3,6,RIB);
			for(int y:new int[]{-12,-2}) {
				a.put(0,y,6,SEAL);
				for(int side:SIDES) {
					a.box(side,y,6,side*3,y,6,RIB);
					a.box(side*3,y,5,side*4,y,5,SEAL);
					a.put(side*4,y,4,FIRE);
				}
			}
		}
	}
}
