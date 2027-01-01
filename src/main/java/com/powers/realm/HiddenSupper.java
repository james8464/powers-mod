package com.powers.realm;

import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.realm.worldgen.BuriedHub;
import com.powers.realm.worldgen.UnionCity;
import com.powers.realm.worldgen.ScarletWood;
import com.powers.realm.worldgen.FoldCellar;
import com.powers.realm.worldgen.Meridian;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.realm.worldgen.RefugeTable;
import com.powers.realm.worldgen.WatchmakerCottage;
import com.powers.testing.TestingOverrides;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.Foods;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import java.util.Map;

/** In the cellar the register still counts every mouth. The clock remembers where the village went. */
public final class HiddenSupper {
	static final String LEARNED="bellwake_last_loaf";
	static final BlockPos RETURN=new BlockPos(0,67,-3155);
	static final String CLOCK="Go upstairs at the clockmaker’s, west door at -6, 68, -3155. Crouch and touch the copper dial above the pendulum. Clock in your off hand, main hand empty.";
	static final String BACK="Touch the lodestone under the yellow beam at -8280, 67, -3064 with both hands empty for the workshop.";
	static final String KITCHEN="Behind the red gate, touch the smoker at -8292, 65, -3143 with bread to learn Last Loaf.";
	static final String ARRIVAL="Buried Hub · "+KITCHEN+" "+BACK;
	static final String USE="Lend Borrowed Seconds to a hungry friend with a clock in your main hand and bread in your off hand. Both crouch. One loaf feeds them.";
	private static Block seal() { return Blocks.CHISELED_COPPER.waxed().unaffected(); }

	static final String WOOD_BACK="Touch the stone at 2304, 83, 2166 with both hands empty to return to Union City.";

	private HiddenSupper() {}

	static void protect(Map<BlockPos,Block> blocks) {
		blocks.put(RETURN,Blocks.CHISELED_TUFF_BRICKS);
		blocks.put(WatchmakerCottage.DIAL,seal());
		blocks.put(WatchmakerCottage.DIAL.below(),Blocks.IRON_CHAIN);
		blocks.put(WatchmakerCottage.DIAL.below(2),Blocks.GOLD_BLOCK);
		blocks.put(FoldCellar.HATCH,Blocks.SPRUCE_TRAPDOOR);
		blocks.put(FoldCellar.LECTERN,Blocks.LECTERN);
		blocks.put(BuriedHub.LANDING,Blocks.LODESTONE);
		blocks.put(RefugeTable.SMOKER,Blocks.SMOKER);
	}

	public static String guide(List<String> log,boolean here,boolean exit,boolean bread) {
		if (exit && here) return BACK;
		if (bread && log.contains(LEARNED)) return USE;
		if (here) return KITCHEN+" "+BACK;
		return CLOCK+(bread?" "+KITCHEN:"");
	}

	static boolean touch(Player who,BlockPos pos) {
		boolean lectern=FoldCellar.LECTERN.equals(pos),stove=RefugeTable.SMOKER.equals(pos);
		boolean dial=WatchmakerCottage.DIAL.equals(pos);
		if ((!lectern && !stove && !dial && !BuriedHub.LANDING.equals(pos) && !Meridian.LANDING.equals(pos) && !UnionCity.LANDING.equals(pos) && !ScarletWood.LANDING.equals(pos)) || !who.isAlive() || who.isSpectator()
				|| !(stove?who.getMainHandItem().is(Items.BREAD):who.getMainHandItem().isEmpty())
				|| RealmAtlas.of(who.level())!=RealmAtlas.BETWEEN || !who.isWithinBlockInteractionRange(pos,0)
				|| !who.level().hasChunk(pos.getX()>>4,pos.getZ()>>4)
				|| !who.level().getBlockState(pos).is(stove?Blocks.SMOKER:lectern?Blocks.LECTERN:dial?seal():Blocks.LODESTONE)) return false;
		if (who instanceof ServerPlayer p) {
			if (lectern || stove) {
				if (p.onGround() && TideKeeper.ready(p,pos) && RealmTether.capture(p).matches(p)) lesson(p,lectern);
			} else {
				var path=ScarletWood.LANDING.equals(pos)?RosePassage.Path.GRAIN:
						UnionCity.LANDING.equals(pos) && p.getOffhandItem().is(Items.POPPY)?RosePassage.Path.SCARLET:
						!dial?RosePassage.Path.CLOCK:p.getOffhandItem().is(Items.PAPER)?RosePassage.Path.UNION:p.getOffhandItem().is(Items.FEATHER)
						?RosePassage.Path.MERIDIAN:RosePassage.Path.SHELTER;
				if (intact(p,pos,path)) RosePassage.start(p,pos,path);
				else RosePassage.hint(p,dial?CLOCK+" Feather for the House of Hours. Paper for Union City.":pos.equals(ScarletWood.LANDING)?WOOD_BACK:pos.equals(UnionCity.LANDING)?UnionWatch.LEAVE:pos.equals(Meridian.LANDING)?MeridianTrial.BACK:BACK);
			}
		}
		return true;
	}

	static boolean intact(ServerPlayer p,BlockPos pos,RosePassage.Path path) {
		if (path==RosePassage.Path.SCARLET)
			return pos.equals(UnionCity.LANDING) && p.isShiftKeyDown() && p.getOffhandItem().is(Items.POPPY) && p.level().getBlockState(pos).is(Blocks.LODESTONE);
		if (path==RosePassage.Path.GRAIN)
			return pos.equals(ScarletWood.LANDING) && p.getOffhandItem().isEmpty() && p.level().getBlockState(pos).is(Blocks.LODESTONE);
		if (path==RosePassage.Path.CLOCK)
			return (pos.equals(BuriedHub.LANDING) || pos.equals(Meridian.LANDING) || pos.equals(UnionCity.LANDING)) && p.getOffhandItem().isEmpty() && p.level().getBlockState(pos).is(Blocks.LODESTONE);
		return pos.equals(WatchmakerCottage.DIAL) && p.isShiftKeyDown()
				&& (path==RosePassage.Path.SHELTER && p.getOffhandItem().is(Items.CLOCK)
					|| path==RosePassage.Path.UNION && p.getOffhandItem().is(Items.PAPER)
					|| path==RosePassage.Path.MERIDIAN && p.getOffhandItem().is(Items.FEATHER))
				&& p.level().getBlockState(pos).is(seal()) && p.level().getBlockState(pos.below()).is(Blocks.IRON_CHAIN)
				&& p.level().getBlockState(pos.below(2)).is(Blocks.GOLD_BLOCK);
	}

	private static void lesson(ServerPlayer p,boolean lectern) {
		if (lectern) {
			say(p,"The last name on the list is a pig’s. Beneath it, a note in the clockmaker’s hand. "+CLOCK+" To find his study, bring a feather instead.");
			return;
		}
		var data=PlayerPowers.get(p);
		if (data.discoverRealmMemory(LEARNED)) {
			PowersPackets.syncTo(p);
			BeaconRescue.sound(p,p.position(),SoundEvents.SMOKER_SMOKE,1.05F);
			say(p,"The baker slowed the clock. Then she put a loaf in every outstretched hand.");
		}
		say(p,(data.realmMemories().contains(BorrowedSeconds.LEARNED)?"":BorrowedSeconds.guide(data.realmMemories())+" ")+USE);
	}

	// Called only on a successful lend. A repeated packet cannot spend a second loaf.
	static void share(ServerPlayer p,ServerPlayer ally) {
		if (p==ally || !ally.isShiftKeyDown() || !p.getOffhandItem().is(Items.BREAD) || !ally.getFoodData().needsFood()
				|| !PlayerPowers.get(p).realmMemories().contains(LEARNED) && !TestingOverrides.unrestricted(p.getUUID())) return;
		if (!p.hasInfiniteMaterials()) p.getOffhandItem().shrink(1);
		ally.getFoodData().eat(Foods.BREAD);
		BeaconRescue.sound(ally,ally.position(),SoundEvents.PLAYER_BURP,.92F);
		say(p,"You passed the loaf to "+ally.getName().getString()+".");
		say(ally,"Warm bread, just as the hands stopped.");
	}

	private static void say(ServerPlayer p,String words) {
		p.sendSystemMessage(Component.literal("Last Loaf · "+words).withColor(0xF9DA9C));
	}
}
