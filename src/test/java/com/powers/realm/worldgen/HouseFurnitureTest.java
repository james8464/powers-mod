package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.WoolCarpetBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.fail;

class HouseFurnitureTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	private static final int STRIDE=32, LAYER=STRIDE*STRIDE, MAX=40;
	private final BlockState[] plot=new BlockState[LAYER*MAX];

	@Test
	void smallFittingsRestOnSolidSupports() {
		for (int city=0;city<7;city++) {
			check(city,"shop",FirstStreet::shop);
			check(city,"east",HouseTrades::paint);
			for (int[] dim : new int[][]{{4,5},{5,5},{5,6},{6,6},{7,7},{8,5},{9,8},{10,6},{11,7},{11,10}}) {
				for(int floors=1;floors<=3;floors++) for(int pattern=0;pattern<12;pattern++) {
					int w=dim[0], d=dim[1], n=floors, seed=pattern;
					for(var plan : HousePlan.values()) {
						check(city,plan+" "+w+"x"+d+" floors="+n+" seed="+seed,p->plan.raise(p,w,d,n,seed));
					}
				}
			}
		}
	}

	private void check(int city,String scene,Consumer<KingdomLot> painter) {
		Arrays.fill(plot,null);
		RealmLandscape.Painter sink=(x,y,z,b)->plot[LAYER*y+STRIDE*(16+z)+x+16]=b;
		for (int x=-16;x<=0;x+=16) for (int z=-16;z<=0;z+=16)
			painter.accept(new KingdomLot(new KingdomCanvas(city,x,z,sink),0,0,0));
		verifySupport(city+" "+scene,plot,STRIDE,LAYER,-16,0,-16);
	}

	static void verifySupport(String scene,BlockState[] plot,int stride,int layer,int left,int bottom,int front) {
		for (int i=layer;i<plot.length;i++) {
			var state=plot[i];
			if (state==null || state.isAir()) continue;
			var block=state.getBlock();
			boolean lantern=block instanceof LanternBlock;
			if (!lantern && !(block instanceof FlowerPotBlock) && !(block instanceof WoolCarpetBlock)
					&& block!=Blocks.CAKE && block!=Blocks.SNOW) continue;
			boolean hanging=lantern && state.getValue(BlockStateProperties.HANGING);
			var contact=plot[i+(hanging ? layer : -layer)];
			if (contact!=null && !contact.isAir()) {
				if (lantern && contact.is(Blocks.IRON_CHAIN)) continue;
				if (block instanceof WoolCarpetBlock || block==Blocks.CAKE) continue;
				if (contact.isFaceSturdy(EmptyBlockGetter.INSTANCE,BlockPos.ZERO,hanging ? Direction.DOWN : Direction.UP))
					continue;
			}
			fail(scene+" at "+(left+i%stride)+","+(bottom+i/layer)+","+(front+i%layer/stride)
					+" has unsupported "+state+" against "+contact);
		}
	}
}
