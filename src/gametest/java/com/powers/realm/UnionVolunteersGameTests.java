package com.powers.realm;

import com.powers.PowersMod;
import com.powers.entity.KingdomCitizen;
import com.powers.gametest.RiteTestPilot;
import com.powers.player.PlayerPowers;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Set;

import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

public final class UnionVolunteersGameTests {
	@GameTest(maxTicks=300)
	public void oneWatchTwoReaders(GameTestHelper h) {
		var level=h.getLevel().getServer().getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		h.assertTrue(level!=null,"No Middleworld");
		for (var post:UnionVolunteers.POSTS) {
			var pos=post.feet();
			int x=pos.getX()>>4,z=pos.getZ()>>4;
			if (level.setChunkForced(x,z,true)) h.runBeforeTestEnd(()->level.setChunkForced(x,z,false));
			level.getChunkAt(pos);
		}
		com.powers.gametest.GameTestClock.atNormalServerRate(h,1,120);
		h.startSequence().thenWaitUntil(()->h.assertTrue(UnionVolunteers.POSTS.stream().allMatch(
				post->level.isPositionEntityTicking(post.feet())),"Waiting for the watch"))
				.thenExecute(()->visit(h,level)).thenSucceed();
	}

	private static void visit(GameTestHelper h,ServerLevel level) {
		var history=level.getServer().overworld().getDataStorage().computeIfAbsent(RealmLandmarkSavedData.TYPE);
		var first=RiteTestPilot.survival(h);
		var second=RiteTestPilot.survival(h);
		var a=PlayerPowers.get(first);
		var b=PlayerPowers.get(second);
		UnionVolunteers.muster(level,history);
		UnionVolunteers.muster(level,history);
		a.discoverRealmMemory(UnionWatch.SEAL);
		for (var post:UnionVolunteers.POSTS) {
			var guard=resident(h,level,post);
			var helmet=guard.getItemBySlot(EquipmentSlot.HEAD);
			if (!history.isComplete(level.dimension().identifier().toString(),post.memory()))
				h.assertTrue(helmet.is(Items.IRON_HELMET) && guard.getOffhandItem().is(Items.SHIELD),"Armour missing at "+post.feet());
			stand(second,level,post);
			second.interactOn(guard,MAIN_HAND,Vec3.ZERO);
			h.assertFalse(b.realmMemories().contains(post.memory()),"Skipped the fifth note");
			h.assertTrue(guard.getItemBySlot(EquipmentSlot.HEAD)==helmet,"Removed helmet without seal");
			stand(first,level,post);
			first.setItemInHand(OFF_HAND,new ItemStack(Items.PAPER));
			first.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
			first.interactOn(guard,OFF_HAND,Vec3.ZERO);
			first.interactOn(guard,MAIN_HAND,Vec3.ZERO);
			h.assertFalse(a.realmMemories().contains(post.memory()),"Read from empty or wrong hand");
			first.setItemInHand(MAIN_HAND,new ItemStack(Items.PAPER));
			first.interactOn(guard,MAIN_HAND,Vec3.ZERO);
			first.interactOn(guard,MAIN_HAND,Vec3.ZERO);
			h.assertTrue(guard.getItemBySlot(EquipmentSlot.HEAD).isEmpty() && guard.getOffhandItem().isEmpty() && first.getMainHandItem().is(Items.PAPER)
					&& a.realmMemories().stream().filter(post.memory()::equals).count()==1,"Bad reading at "+post.feet());
			guard.discard();
			UnionVolunteers.muster(level,history);
			var relief=resident(h,level,post);
			h.assertTrue(relief!=guard && relief.getOffhandItem().isEmpty() && relief.getItemBySlot(EquipmentSlot.HEAD).isEmpty(),"Watch forgot its choice");
		}
		h.assertTrue(UnionVolunteers.complete(a.realmMemories()) && !UnionVolunteers.complete(b.realmMemories()),
				"Readers shared progress");
		b.discoverRealmMemory(UnionWatch.SEAL);
		for (var post:UnionVolunteers.POSTS.reversed()) {
			stand(second,level,post);
			second.interactOn(resident(h,level,post),MAIN_HAND,Vec3.ZERO);
		}
		h.assertTrue(UnionVolunteers.complete(b.realmMemories()),"Second reader locked out");
	}

	private static KingdomCitizen resident(GameTestHelper h,ServerLevel level,UnionVolunteers.Post post) {
		var found=level.getEntitiesOfClass(KingdomCitizen.class,new AABB(post.feet()),
				c->post.id().equals(c.getUUID()));
		h.assertTrue(found.size()==1,"Expected one volunteer at "+post.feet()+" got "+found.size());
		var guard=found.getFirst();
		h.assertTrue(guard.kingdom()==post.colour() && guard.isPersistenceRequired(),"Wrong volunteer");
		for (var slot:List.of(EquipmentSlot.MAINHAND,EquipmentSlot.OFFHAND,EquipmentSlot.HEAD,EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET))
			h.assertTrue(guard.getDropChances().byEquipment(slot)==0,"Equipment drop "+slot);
		return guard;
	}

	private static void stand(ServerPlayer p,ServerLevel level,UnionVolunteers.Post post) {
		var pos=post.feet().south(2);
		p.teleportTo(level,pos.getX()+.5,pos.getY(),pos.getZ()+.5,Set.of(),180,0,false);
		p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		p.setOnGround(true);
		p.setItemInHand(MAIN_HAND,new ItemStack(Items.PAPER));
	}
}
