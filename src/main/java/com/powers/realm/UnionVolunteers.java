package com.powers.realm;

import com.powers.PowersEntities;
import com.powers.entity.KingdomCitizen;
import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.protection.PowerProtection;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.realm.worldgen.UnionBunker;
import com.powers.realm.worldgen.UnionCamp;
import com.powers.realm.worldgen.UnionWall;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

/** The watch takes off its helmets once. Every reader collects their own three accounts. */
public final class UnionVolunteers {
	record Post(ColourKingdom colour,BlockPos feet,KingdomPopulation.Station station,String title,
			String words,String memory,UUID id) {
		Post(ColourKingdom colour,BlockPos feet,KingdomPopulation.Station station,String title,String words) {
			this(colour,feet,station,title,words,"watch_voice_"+colour.id(),
					UUID.nameUUIDFromBytes(("powers:union_watch/"+colour.id()).getBytes(StandardCharsets.UTF_8)));
		}
	}

	static final List<Post> POSTS=List.of(
			new Post(ColourKingdom.RED,UnionBunker.TABLE.offset(4,0,-2),
					new KingdomPopulation.Station(UnionBunker.TABLE,Blocks.CARTOGRAPHY_TABLE,Items.MAP),
					"map keeper in the bunker",
					"Red watch. I drew the sector lines. By dawn somebody had rubbed a hole through the paper where the three roads meet. I left it there."),
			new Post(ColourKingdom.INDIGO,UnionCamp.BOOK.offset(-2,0,2),
					new KingdomPopulation.Station(UnionCamp.BOOK,Blocks.CARTOGRAPHY_TABLE,Items.FEATHER),
					"scribe in the captain’s tent",
					"Indigo here. I wrote the orders sending each leader back to their sector. The last line was mine. Leave a bed for whoever comes down the road."),
			new Post(ColourKingdom.BLUE,UnionWall.MARKER.offset(-3,-1,0),
					new KingdomPopulation.Station(UnionWall.MARKER,Blocks.CHISELED_COPPER.waxed().exposed(),Items.LANTERN),
					"lantern bearer at the south gate",
					"Blue. My sister slept outside this gate. She’d walked right past me twice in that helmet. This morning she saw me from the bend."));

	private UnionVolunteers() {}

	public static boolean complete(List<String> log) {
		return POSTS.stream().allMatch(post->log.contains(post.memory()));
	}

	public static String guide(List<String> log) {
		if (!log.contains(UnionWatch.SEAL)) {
			if (!log.contains(UnionWatch.TUNE)) return "Follow the poppy trail into Scarlet Wood first. "+UnionWatch.LEAVE;
			return UnionWatch.trail(log,false,true,false);
		}
		for (var post:POSTS) if (!log.contains(post.memory()))
			return "Show paper to the "+post.title()+" at "+post.feet().toShortString()+".";
		return "The leaders are back in their sectors. All three signed the same watch sheet. The south gate stays open.";
	}

	// Once per second, only inside entity-ticking chunks. A removed volunteer can be
	// replaced under the same UUID without losing the world's decision or a reader's place.
	static void muster(ServerLevel level,RealmLandmarkSavedData history) {
		for (var post:POSTS) {
			var feet=post.feet();
			if (!level.isPositionEntityTicking(feet)) continue;
			var current=level.getEntity(post.id());
			if (current instanceof KingdomCitizen citizen && citizen.isAlive()) {
				if (citizen.isPassenger()) citizen.stopRiding();
				if (!citizen.blockPosition().equals(feet) && level.isEmptyBlock(feet) && level.isEmptyBlock(feet.above())) {
					citizen.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
					citizen.teleportTo(feet.getX()+.5,feet.getY(),feet.getZ()+.5);
				}
			} else if (current==null) enlist(level,history,post);
		}
	}

	private static void enlist(ServerLevel level,RealmLandmarkSavedData history,Post post) {
		var feet=post.feet();
		var marker=post.station().marker();
		if (!level.getBlockState(marker).is(post.station().fixture()) || !level.getBlockState(feet.below()).isSolidRender()
				|| !level.isEmptyBlock(feet) || !level.isEmptyBlock(feet.above())) return;
		var guard=PowersEntities.KINGDOM_CITIZEN.create(level,EntitySpawnReason.STRUCTURE);
		if (!KingdomDefenderPosts.place(level,feet,guard)) return;
		guard.setUUID(post.id());
		guard.settle(post.colour(),feet,false);
		guard.setNoAi(true);
		guard.setPermanentlyInvulnerable(true);
		guard.setYRot(post.colour()==ColourKingdom.RED?65:post.colour()==ColourKingdom.BLUE?90:-35);
		guard.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(post.station().goods()));
		guard.setItemSlot(EquipmentSlot.CHEST,new ItemStack(Items.IRON_CHESTPLATE));
		guard.setItemSlot(EquipmentSlot.LEGS,new ItemStack(Items.IRON_LEGGINGS));
		guard.setItemSlot(EquipmentSlot.FEET,new ItemStack(Items.IRON_BOOTS));
		for (var slot:List.of(EquipmentSlot.HEAD,EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET,EquipmentSlot.MAINHAND,EquipmentSlot.OFFHAND))
			guard.setDropChance(slot,0);
		if (history.isComplete(level.dimension().identifier().toString(),post.memory())) uncover(guard);
		else {
			guard.setItemSlot(EquipmentSlot.HEAD,new ItemStack(Items.IRON_HELMET));
			guard.setItemSlot(EquipmentSlot.OFFHAND,new ItemStack(Items.SHIELD));
			guard.setCustomName(Component.literal("Union watch"));
		}
		level.addFreshEntity(guard);
	}

	private static void uncover(KingdomCitizen guard) {
		guard.setItemSlot(EquipmentSlot.HEAD,ItemStack.EMPTY);
		if (guard.getOffhandItem().is(Items.SHIELD)) guard.setItemSlot(EquipmentSlot.OFFHAND,ItemStack.EMPTY);
		guard.setCustomName(Component.literal(switch (guard.kingdom()) {
			case RED -> "Red map keeper";
			case INDIGO -> "Indigo scribe";
			default -> "Blue lantern bearer";
		}));
	}

	public static boolean visit(Player visitor,KingdomCitizen guard,InteractionHand hand) {
		if (hand!=InteractionHand.MAIN_HAND || visitor.isSpectator() || !visitor.isAlive() || !guard.isAlive()
				|| visitor.level()!=guard.level() || RealmAtlas.of(visitor.level())!=RealmAtlas.BETWEEN) return false;
		for (var post:POSTS) if (post.id().equals(guard.getUUID())) {
			if (!(visitor instanceof ServerPlayer p)) return true;
			if (!guard.blockPosition().equals(post.feet()) || guard.kingdom()!=post.colour()
					|| !p.isWithinEntityInteractionRange(guard.getBoundingBox(),0) || !p.hasLineOfSight(guard)) return true;
			var data=PlayerPowers.get(p);
			var log=data.realmMemories();
			if (!log.contains(UnionWatch.SEAL)) {
				UnionWatch.say(p,"I’ll take this off when I hear the fifth note. "+guide(log));
			} else if (!p.getMainHandItem().is(Items.PAPER)) {
				UnionWatch.say(p,"Let me see your paper. There’s room under the seal for my name.");
			} else if (!p.hasDisconnected() && OrangeInquiry.allowed(p,post.feet())
					&& PowerProtection.mayRitual(p,p.level(),p.blockPosition()) && RealmTether.capture(p).matches(p)) {
				boolean first=!guard.getItemBySlot(EquipmentSlot.HEAD).isEmpty();
				if (first) {
					uncover(guard);
					p.level().getServer().overworld().getDataStorage().computeIfAbsent(RealmLandmarkSavedData.TYPE)
							.complete(p.level().dimension().identifier().toString(),post.memory());
				}
				if (data.discoverRealmMemory(post.memory())) {
					PowersPackets.syncTo(p);
					p.connection.send(new ClientboundSoundPacket(first?SoundEvents.ARMOR_EQUIP_IRON:SoundEvents.BOOK_PAGE_TURN,
							SoundSource.PLAYERS,
							guard.getX(),guard.getEyeY(),guard.getZ(),.65F,.91F,p.getRandom().nextLong()));
				}
				UnionWatch.say(p,post.words()+" "+guide(data.realmMemories()));
			}
			return true;
		}
		return false;
	}
}
