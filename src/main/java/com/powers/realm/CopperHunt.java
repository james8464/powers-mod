package com.powers.realm;

import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.realm.worldgen.HoneyHill;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.testing.TestingOverrides;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.phys.Vec3;

import java.util.List;

import static com.powers.realm.worldgen.CoppercrossMine.GRAVEL;
import static com.powers.realm.worldgen.OrangeGallery.BOOKSHELF;
import static com.powers.realm.worldgen.OrangeGallery.LECTERN;
import static com.powers.realm.worldgen.OrangeGallery.ROSE;

/** The thief used a public dig to smuggle the watch order out of the gallery.
 * Each visitor can read the clues without excavating a later visitor's copy. */
public final class CopperHunt {
	private static final String NOTE="copper_ransom",ROOT="copper_under_rose",MINE="copper_drift",TRACE="copper_stamp";
	private static final String TOP="honey_crown",WAIST="honey_waist";
	static final String COMPLETE="honey_lock";
	private static final BlockPos LOW=HoneyHill.switchAt(0), MID=HoneyHill.switchAt(1), HIGH=HoneyHill.switchAt(2);
	private static final String CODE="Follow the east gallery to the top of the prison. Count copper studs at your feet. Three, then two, then one.";
	private static final String SEALS="The beast is bound. The amber chamber under the north harbour will give you Orange at 943, 45, -4551.";

	private CopperHunt() {}

	public static String guide(List<String> log) {
		if (log.contains(COMPLETE)) return SEALS;
		if (log.contains(WAIST)) return "Last catch. One stud. Use the lowest switch at "+LOW.toShortString()+".";
		if (log.contains(TOP)) return "Take the steps down one floor. Two studs. Throw the lever at "+MID.toShortString()+".";
		if (log.contains(TRACE)) return CODE+" First switch at "+HIGH.toShortString()+".";
		if (log.contains(MINE)) return "Back to the gallery. Crouch and brush the rose a second time. There's a seam under the roots.";
		if (log.contains(ROOT)) return "Take the west fork after the south bridge at 1155, 73, -3902. Down the mine, past the wheel, north and west. Brush the loose gravel at "+GRAVEL.toShortString()+".";
		if (log.contains(NOTE)) return "Brush the rose by the gallery steps at "+ROSE.toShortString()+".";
		return "Turn south at 819, 73, -4211 in Coppercross. Read the lectern in the art hall at "+LECTERN.toShortString()+" empty-handed. Bring a brush.";
	}

	static boolean use(Player player,BlockPos pos) {
		boolean book=pos.equals(LECTERN), rose=pos.equals(ROSE) || pos.equals(ROSE.above());
		boolean mine=pos.equals(GRAVEL), lock=pos.equals(HIGH) || pos.equals(MID) || pos.equals(LOW);
		if (!book && !rose && !mine && !lock || player.isSpectator() || RealmAtlas.of(player.level())!=RealmAtlas.BETWEEN)
			return false;
		boolean brush=player.getMainHandItem().is(Items.BRUSH);
		if (!player.getMainHandItem().isEmpty() && !(brush && (mine || rose))) return false;
		if (!(player instanceof ServerPlayer p) || !p.isAlive() || !p.isWithinBlockInteractionRange(pos,0)
				|| !LoadedChunks.contains(p.level(),pos) || !TideKeeper.ready(p,pos) || !RealmTether.capture(p).matches(p)
				|| !OrangeInquiry.siteAllowed(p,p.blockPosition())) return true;
		var data=PlayerPowers.get(p);
		var log=data.realmMemories();
		boolean testing=TestingOverrides.unrestricted(p.getUUID());
		if (log.contains(COMPLETE)) {
			tell(p,log.contains(ChamberGifts.key(ColourKingdom.ORANGE)) ? "The three locks hold. Your orange stone is safe." : SEALS);
			return true;
		}
		if (book) {
			if (!intact(p,pos,Blocks.LECTERN) || !intact(p,BOOKSHELF,Blocks.BOOKSHELF)) return true;
			hear(p,NOTE,"My red paint is missing. The thief left this in its place.\n‘One picture still grows. Follow the red down to its roots.’");
		} else if (rose) {
			if (!intact(p,ROSE,Blocks.ROSE_BUSH) || !intact(p,ROSE.above(),Blocks.ROSE_BUSH)
					|| !intact(p,ROSE.below(),Blocks.GRASS_BLOCK)) return true;
			if (log.contains(MINE) && brush && p.isShiftKeyDown()) {
				var seal=ROSE.below(2);
				if (!intact(p,seal,Blocks.CHISELED_COPPER.waxed().weathered())) return true;
				if (hear(p,TRACE,"A copper plate. ‘You’ve been digging for red paint. I used it to mark the locks. Here’s lunch.’")) {
					var supper=Items.COOKED_PORKCHOP.getDefaultInstance();
					supper.set(DataComponents.CUSTOM_NAME,Component.literal("The Painter’s Lunch").withColor(0xFFB347));
					if (!p.addItem(supper)) p.drop(supper,false,Prediction.SERVER_ONLY);
				}
			} else if (brush && (testing || log.contains(NOTE))) {
				hear(p,ROOT,"A torn pay slip. ‘Seven men went down. Six came back. Ask the gravel where I left my brush.’");
			}
		} else if (mine) {
			if (!intact(p,pos,Blocks.GRAVEL) || !intact(p,pos.below(),Blocks.CHISELED_COPPER.waxed().weathered())) return true;
			if (brush && (testing || log.contains(ROOT)))
				hear(p,MINE,"Under the gravel you find a copper rubbing. The stamp is a rose. Someone has scratched an arrow beneath it.");
		} else if ((testing || log.contains(TRACE)) && turn(p,pos,log,testing)) {
			BeaconRescue.sound(p,Vec3.atCenterOf(pos),SoundEvents.IRON_TRAPDOOR_CLOSE,pos.equals(HIGH)?.76F:pos.equals(MID)?.94F:1.17F);
		}
		tell(p,guide(data.realmMemories()));
		return true;
	}

	private static boolean turn(ServerPlayer p,BlockPos pos,List<String> log,boolean testing) {
		var level=p.level();
		var next=log.contains(WAIST)?LOW:log.contains(TOP)?MID:HIGH;
		if (!testing && !pos.equals(next) || !intact(p,pos,Blocks.LEVER) || !intact(p,pos.west(),Blocks.POLISHED_BLACKSTONE)) return false;
		var state=level.getBlockState(pos);
		String memory=pos.equals(HIGH)?TOP:pos.equals(MID)?WAIST:COMPLETE;
		if (!hear(p,memory,pos.equals(HIGH)?"The upper panes stop rattling.":pos.equals(MID)?
				"The middle latch catches. Something below you begins to pound.":"The third bolt drops. Silence.")) return false;
		// The catch rocks either way. An earlier party's lever position cannot lock anyone out.
		((LeverBlock)state.getBlock()).pull(state,level,pos,p);
		return true;
	}

	private static boolean intact(ServerPlayer p,BlockPos pos,Block block) {
		return LoadedChunks.contains(p.level(),pos) && p.level().getBlockState(pos).is(block) && OrangeInquiry.siteAllowed(p,pos);
	}

	private static boolean hear(ServerPlayer p,String key,String line) {
		if (!PlayerPowers.get(p).discoverRealmMemory(key)) return false;
		PowersPackets.syncTo(p);
		tell(p,line);
		if (key.equals(ROOT) || key.equals(MINE) || key.equals(TRACE))
			BeaconRescue.sound(p,p.position(),SoundEvents.BRUSH_GRAVEL,.96F);
		return true;
	}

	private static void tell(ServerPlayer p,String text) {
		p.sendSystemMessage(Component.literal(text).withColor(0xFFBF80));
	}
}
