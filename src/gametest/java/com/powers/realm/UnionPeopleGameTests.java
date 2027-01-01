package com.powers.realm;

import com.powers.PowersMod;
import com.powers.entity.KingdomCitizen;
import com.powers.realm.worldgen.UnionCity;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

import java.util.List;

public final class UnionPeopleGameTests {
	@GameTest(maxTicks=300)
	public void aStallCanHaveBothASellerAndACustomer(GameTestHelper h) {
		var level=h.getLevel().getServer().getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		h.assertTrue(level!=null,"Middleworld absent");
		var homes=List.of(home(32,39),home(32,42),home(4,40),home(-8,152));
		for (var home:homes) {
			var pos=home.feet();
			int x=pos.getX()>>4, z=pos.getZ()>>4;
			if (level.setChunkForced(x,z,true)) h.runBeforeTestEnd(()->level.setChunkForced(x,z,false));
			level.getChunkAt(pos);
		}
		com.powers.gametest.GameTestClock.atNormalServerRate(h,1,120);
		h.startSequence().thenWaitUntil(()->h.assertTrue(homes.stream().allMatch(home->
				level.isPositionEntityTicking(home.feet())),"Waiting for the gate, stall and road"))
				.thenExecute(()->{
					var progress=new RealmLandmarkSavedData();
					for (var home:homes) visit(h,level,home,progress);
					h.assertTrue(progress.completedCount()==homes.size(),"Unexpected population records");
				}).thenSucceed();
	}

	private static KingdomPopulation.Home home(int x,int z) {
		var feet=UnionCity.CENTRE.offset(x,1,z);
		return KingdomPopulation.UNION.stream().filter(site->site.feet().equals(feet)).findFirst().orElseThrow();
	}

	private static void visit(GameTestHelper h,ServerLevel level,KingdomPopulation.Home home,RealmLandmarkSavedData progress) {
		var job=(KingdomPopulation.Station)home.job();
		var broken=new KingdomPopulation.Home(home.kingdom(),home.feet(),home.eastWest(),false,home.id(),
				home.cargo(),new KingdomPopulation.Station(job.marker(),Blocks.BEDROCK,job.goods()));
		h.assertFalse(KingdomPopulation.settle(level,broken,progress),"Founded a missing station");
		var box=new AABB(home.feet());
		var before=level.getEntitiesOfClass(KingdomCitizen.class,box);
		h.assertTrue(KingdomPopulation.settle(level,home,progress),"Could not settle "+home.id());
		var resident=level.getEntitiesOfClass(KingdomCitizen.class,box).stream()
				.filter(c->!before.contains(c)).findFirst().orElseThrow();
		h.runBeforeTestEnd(resident::discard);
		h.assertTrue(resident.kingdom()==home.kingdom() && resident.getHomePosition().equals(home.feet())
				&& resident.isPersistenceRequired() && !resident.isPushable() && resident.getHomeRadius()==5
				&& resident.getMainHandItem().is(job.goods()) && resident.getDropChances().byEquipment(EquipmentSlot.MAINHAND)==0,
				"Wrong appearance, delivery or home for "+home.id());
		h.assertFalse(KingdomPopulation.settle(level,home,progress),"Duplicate visitor");
		resident.discard();
		h.assertFalse(KingdomPopulation.settle(level,home,progress),"Missing resident was recreated");
	}
}
