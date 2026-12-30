package com.powers.realm;

import com.powers.PowersMod;
import com.powers.gametest.RiteTestPilot;
import com.powers.player.PlayerPowers;
import com.powers.realm.worldgen.PinkGlen;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

import java.util.Set;
import java.util.function.Consumer;

import static net.minecraft.world.InteractionHand.MAIN_HAND;

public final class GlenOfferingsGameTests {
	// A generated chunk can still hide new entities until its tracking section becomes active.
	private static void whenTracked(GameTestHelper h,BlockPos pos,Consumer<ServerLevel> check) {
		var level=h.getLevel().getServer().getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		h.assertTrue(level!=null,"No Middleworld");
		int x=pos.getX()>>4,z=pos.getZ()>>4;
		if (level.setChunkForced(x,z,true)) h.runBeforeTestEnd(()->level.setChunkForced(x,z,false));
		for (int i=-2;i<=2;i++) for (int j=-2;j<=2;j++) level.getChunk(x+i,z+j);
		h.startSequence().thenWaitUntil(()->h.assertTrue(level.isPositionEntityTicking(pos),"Waiting for drops at "+pos))
				.thenExecute(()->check.accept(level)).thenSucceed();
	}

	private static ServerPlayer visit(GameTestHelper h,ServerLevel level,BlockPos feet) {
		var p=RiteTestPilot.survival(h);
		level.getChunkAt(feet);
		p.teleportTo(level,feet.getX()+.5,feet.getY(),feet.getZ()+.5,Set.of(),0,0,false);
		p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		p.setOnGround(true);
		return p;
	}

	// The actual Survival Q / Ctrl-Q path removes inventory and sets the thrower before spawn.
	private static ItemEntity toss(GameTestHelper h,ServerPlayer p,Item item,int count) {
		p.setItemInHand(MAIN_HAND,new ItemStack(item,count));
		p.drop(count>1);
		h.assertTrue(p.getMainHandItem().isEmpty(),"Survival drop left "+p.getMainHandItem()+" in hand");
		var nearby=p.level().getEntitiesOfClass(ItemEntity.class,p.getBoundingBox().inflate(.5));
		var drops=nearby.stream().filter(e->e.getOwner()==p && e.getItem().is(item) && e.getAge()==0).toList();
		h.assertTrue(drops.size()==1,"Expected one fresh "+item+" at "+p.position()+", saw "+nearby.stream()
				.map(e->e.getItem()+" age="+e.getAge()+" own="+(e.getOwner()==p)).toList());
		var dropped=drops.getFirst();
		h.assertTrue(dropped.getItem().getCount()==count,"Wrong amount dropped");
		h.runBeforeTestEnd(()->{ if (dropped.isAlive()) dropped.discard(); });
		return dropped;
	}

	// Remove the random spread, then exercise the vanilla merge on the very same patch of grass.
	private static void settle(ItemEntity a,ItemEntity b,BlockPos pos) {
		var grass=Vec3.atBottomCenterOf(pos);
		a.setPos(grass);
		b.setPos(grass.add(.08,0,0));
		a.setDeltaMovement(Vec3.ZERO);
		b.setDeltaMovement(Vec3.ZERO);
		for (int i=1;i<=40;i++) {
			if (a.isAlive()) { a.tickCount=i; a.tick(); }
			if (b.isAlive()) { b.tickCount=i; b.tick(); }
		}
	}

	@GameTest(maxTicks=300)
	public void neighbouringPlayersCanFeedTheSameSheepWithoutLosingEitherOffering(GameTestHelper h) {
		whenTracked(h,PinkGlen.SHEEP,l->feedTogether(h,l));
	}

	private static void feedTogether(GameTestHelper h,ServerLevel l) {
		var pen=PinkGlen.SHEEP;
		var a=visit(h,l,pen.south(4));
		var b=visit(h,l,pen.east(5));
		var sheep=EntityTypes.SHEEP.create(l,EntitySpawnReason.STRUCTURE);
		h.assertTrue(KingdomDefenderPosts.place(l,pen,sheep) && l.addFreshEntity(sheep),"No sheep");
		h.runBeforeTestEnd(sheep::discard);
		var left=toss(h,a,Items.DYE.pink(),2);
		var right=toss(h,b,Items.DYE.pink(),1);
		settle(left,right,pen.east());
		h.assertTrue(left.isAlive() && right.isAlive() && left.getItem().getCount()==2 && right.getItem().getCount()==1,
				"Vanilla merged the visitors' offerings");
		left.playerTouch(b);
		h.assertTrue(left.isAlive() && left.getItem().getCount()==2,"Another player picked up the offering");
		GlenFlock.offer(l,sheep);
		GlenFlock.offer(l,sheep);
		h.assertTrue(PlayerPowers.get(a).realmMemories().contains(GlenFlock.OFFERING)
				&& PlayerPowers.get(b).realmMemories().contains(GlenFlock.OFFERING),"A visitor lost credit");
		h.assertTrue(left.isAlive() && left.getItem().getCount()==1 && !right.isAlive(),"Expected one payment each");
		left.playerTouch(a);
		h.assertFalse(left.isAlive(),"Could not recover the spare dye");
		var red=toss(h,a,Items.DYE.red(),1);
		var other=toss(h,b,Items.DYE.red(),1);
		settle(red,other,pen.east());
		h.assertTrue(red.isAlive()!=other.isAlive() && (red.isAlive()?red:other).getItem().getCount()==2,
				"Control dyes must still merge inside the glen");
	}

	@GameTest(maxTicks=300)
	public void ordinaryPinkDyeRemainsShareableOnTheStillSea(GameTestHelper h) {
		whenTracked(h,PinkGlen.FLOWER,l->share(h,l));
	}

	private static void share(GameTestHelper h,ServerLevel l) {
		var a=visit(h,l,PinkGlen.FLOWER.above());
		var b=visit(h,l,PinkGlen.FLOWER.above().east());
		var dye=toss(h,a,Items.DYE.pink(),1);
		dye.setNoPickUpDelay();
		dye.playerTouch(b);
		h.assertFalse(dye.isAlive(),"Ordinary pink dye was reserved outside the glen");
	}
}
