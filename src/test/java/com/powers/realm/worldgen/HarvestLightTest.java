package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HarvestLightTest {
	@BeforeAll static void boot() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	@Test void terracedFieldsHaveDryEdgesAndReceiveGrowthLight() {
		var base=UnionCity.CENTRE;
		var field=check(base.offset(-102,-2,176),base.offset(102,20,277),5200);
		var levels=new HashSet<Integer>();
		int wells=0;
		for (var e:field.entrySet()) if (e.getValue().is(Blocks.LIGHT)) {
			var well=e.getKey().below();
			var cap=field.get(well);
			assertTrue(cap.is(Blocks.SPRUCE_SLAB) && cap.getValue(BlockStateProperties.WATERLOGGED),well::toString);
			for (var dir:Direction.Plane.HORIZONTAL)
				assertTrue(field.get(well.relative(dir)).is(Blocks.FARMLAND),()->"Open spill at "+well);
			levels.add(well.getY());
			wells++;
		}
		assertTrue(wells>90 && wells<160 && levels.size()>=5,()->"Terraces at "+levels);
	}

	@Test void pressAndCommons() {
		var b=UnionCity.CENTRE;
		check(b.offset(-74,0,104),b.offset(68,3,133),400);
	}

	@Test void redMillMeadow() {
		var b=new BlockPos(ColourKingdom.RED.x()-353,96,ColourKingdom.RED.z()-254);
		check(b.offset(-49,0,7),b.offset(27,2,48),500);
	}

	@Test void orangeMillGardens() {
		for (var centre:new BlockPos[]{new BlockPos(45,79,-301),new BlockPos(79,93,-335)}) {
			var b=centre.offset(ColourKingdom.ORANGE.x(),0,ColourKingdom.ORANGE.z());
			check(b.offset(-4,0,-4),b.offset(4,2,4),60);
		}
	}

	@Test void yellowMarket() {
		check(Sunrefuge.MARKET.offset(20,0,18),Sunrefuge.MARKET.offset(27,2,20),21);
	}

	@Test void hubVegetableRows() {
		var b=new BlockPos(ColourKingdom.HUB_X,64,ColourKingdom.HUB_Z);
		check(b.offset(13,0,51),b.offset(27,3,62),65);
	}

	// Use final chunk writes, including later gate, road and tree passes. Count
	// only unobstructed paths from the crop lights, never the visual sky tint.
	private static Map<BlockPos,BlockState> check(BlockPos lo,BlockPos hi,int minimum) {
		var field=new HashMap<BlockPos,BlockState>();
		for (int x=lo.getX()&~15;x<=hi.getX();x+=16) for (int z=lo.getZ()&~15;z<=hi.getZ();z+=16) {
			new RealmLandscape(RealmAtlas.BETWEEN,x,z,(u,y,v,s)->{
				if (y>=lo.getY() && y<=hi.getY() && u>=lo.getX() && u<=hi.getX() && v>=lo.getZ() && v<=hi.getZ())
					field.put(new BlockPos(u,y,v),s);
			},Blocks.SEA_LANTERN).paint();
		}
		var lit=lit(field,lo.getY(),hi.getY());
		int ears=0;
		for (var e:field.entrySet()) if (e.getValue().getBlock() instanceof CropBlock) {
			var pos=e.getKey();
			assertTrue(lit.contains(pos),()->"Too dark to regrow at "+pos);
			var soil=field.get(pos.below());
			assertTrue(soil!=null && soil.is(Blocks.FARMLAND),pos::toString);
			assertEquals(7,soil.getValue(BlockStateProperties.MOISTURE));
			boolean wet=false;
			for (int i=-4;i<=4 && !wet;i++) for (int j=-4;j<=4 && !wet;j++) {
				var source=field.get(pos.offset(i,-1,j));
				wet=source!=null && source.getFluidState().isSource();
			}
			assertTrue(wet,()->"Dry soil under "+pos);
			ears++;
		}
		assertTrue(ears>=minimum,"Only "+ears+" crops near "+lo);
		return field;
	}

	private static Set<BlockPos> lit(Map<BlockPos,BlockState> field,int floor,int ceiling) {
		var queue=new ArrayDeque<BlockPos>();
		field.forEach((pos,state)->{
			if (state.is(Blocks.LIGHT) && state.getLightEmission()==15) queue.add(pos);
		});
		var reached=new HashSet<>(queue);
		for (int d=0;d<6;d++) for (int n=queue.size();n>0;n--) {
			var pos=queue.removeFirst();
			for (var side:Direction.values()) {
				var p=pos.relative(side);
				if (p.getY()<=floor || p.getY()>ceiling || reached.contains(p)) continue;
				var s=field.get(p);
				if (s==null || s.isAir() || s.getBlock() instanceof CropBlock || s.is(Blocks.SHORT_DRY_GRASS) || s.is(Blocks.SHORT_GRASS)) {
					reached.add(p);
					queue.addLast(p);
				}
			}
		}
		return reached;
	}
}
