package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Arrays;

/** Loose records from the Violet crossing. No quest requires the player to keep a book. */
final class LodgeBooks {
	private LodgeBooks() {}

	private static final BlockState DESK=Blocks.LECTERN.defaultBlockState()
			.setValue(LecternBlock.FACING,Direction.SOUTH).setValue(LecternBlock.HAS_BOOK,true);

	static void furnish(KingdomLot p) {
		// Retain both reading desks, the cherry counter, ink flower and
		// paper store of the ferry scribe. Leave the west chair by the fire.
		p.box(-4,1,-4,-4,3,1,Blocks.BOOKSHELF);
		p.box(-4,4,-4,-4,4,1,Blocks.STRIPPED_SPRUCE_WOOD);
		p.box(-3,1,1,-1,1,1,Blocks.CHERRY_PLANKS);
		p.put(-3,2,1,Blocks.LANTERN);
		p.box(-3,1,-4,1,1,-4,Blocks.STRIPPED_SPRUCE_WOOD);
		p.workstation(-2,1,-4,Blocks.CARTOGRAPHY_TABLE);
		p.put(-3,2,-4,Blocks.FLOWER_POT);
		p.put(-1,1,-4,Blocks.POLISHED_ANDESITE);
		p.put(-1,2,-4,Blocks.POTTED_ALLIUM);
		p.state(-1,1,1,DESK);
		p.state(0,1,-4,DESK);
		p.workstation(1,1,-4,Blocks.CHEST);
		p.stair(-2,1,-2,Blocks.OAK_STAIRS,Direction.SOUTH);
		// A single row of paper drawers below the sheet press. Recess the ink
		// tray so the warm shelf and the cool stone top read separately.
		p.box(2,1,-3,2,1,-2,Blocks.BARREL);
		p.box(2,1,-1,2,1,0,Blocks.POLISHED_ANDESITE);
		p.put(2,1,1,Blocks.WATER_CAULDRON);
		p.put(2,2,0,Blocks.FLOWER_POT);
		p.put(2,2,-1,Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE);
		p.box(3,1,-2,3,1,1,Blocks.BARREL);
		p.put(3,2,0,FerryTrades.good(6));
		p.put(2,2,-3,Blocks.LANTERN);
		p.box(2,3,-2,3,3,-2,Blocks.BOOKSHELF);
		p.workstation(2,3,-1,Blocks.CHERRY_SHELF);
		p.box(0,1,1,0,1,4,Blocks.CARPET.purple());
		p.box(-1,1,3,-1,1,4,Blocks.CARPET.white());
		p.put(-2,2,1,Blocks.FLOWER_POT);
		p.put(-4,2,-2,Blocks.STRIPPED_SPRUCE_WOOD);
		p.put(-4,2,0,Blocks.STRIPPED_SPRUCE_WOOD);
		p.stair(-3,1,4,Blocks.OAK_STAIRS,Direction.SOUTH);
		p.box(-3,4,-2,2,4,-2,Blocks.DARK_OAK_WOOD);
		p.box(-3,4,2,2,4,2,Blocks.DARK_OAK_WOOD);
		p.hanging(-1,3,-2);
		p.hanging(1,3,2);
		p.corbel(-3,3,2,Blocks.DARK_OAK_STAIRS,Direction.WEST);
	}

	static boolean inscribe(CompoundTag tag,BlockState state,int x,int y,int z) {
		if (!state.is(Blocks.LECTERN) || !state.getValue(LecternBlock.HAS_BOOK)) return false;
		WrittenBookContent book;
		if (x==-1124 && y==71 && z==-4110 && state.getValue(LecternBlock.FACING)==Direction.WEST) {
			book=statement("Tea on Credit","Irisfall keeper",
					"South road\n\nPrinter, two pots. Paid in paper.\n\nNight ferry, one pot. Paid in news.\n\nSurvey party, six cups. On account.",
					"The surveyors came down at noon with frost on their coats. They drew a narrow tower under a black sky on the back of my bill.",
					"Five took the west bench. One stood by the stove. I brought six cups.\n\nA voice behind me asked for a seventh.",
					"I charged the extra cup to the man by the stove. He smiled.\n\nThe fellow on the bench had the same smile. And the same wet boots.");
		} else if (y!=65 || state!=DESK) return false;
		else if (x==-7 && z==-3134) {
			book=statement("The Ferry Roll","Violet clerk",
					"Rain at dusk\n\nOne fare paid. Two men boarded. Both had ink on the same thumb. Both knew the name my sister gave her boat.",
					"I took the sword away. They traded places as I turned the key. The one in irons laughed. The one beside me did too.",
					"At the first bell I saw one pair of boots leave the boards. I struck a name from the roll.\n\nI struck the wrong one.",
					"Correction\n\nThe ferryman saw it from the water. I keep his account under the window, beside the map table.");
		} else if (x==-6 && z==-3139) {
			book=statement("Between Bells","Night ferryman",
					"To the clerk,\n\nYou asked which man jumped. I was below the balcony, tying up in the rain. All I saw was the soles of four boots.",
					"One pair went up. The other stood quite still. When the first came down, the second rose.\n\nYour bell rang in between.",
					"The First Vessel can steal a face. He still has to wait for its owner to move first.",
					"I marked the instant in the copper under the balcony lamp. Take the stairs by the barrels. Run an empty hand over the mark.");
		} else return false;
		tag.putString("id","minecraft:lectern");
		// Terrain can be painted before registry item components are bound.
		// Keep the stack serialized until vanilla promotes the chunk.
		var components=new CompoundTag();
		components.store("minecraft:written_book_content",WrittenBookContent.CODEC,book);
		var stack=new CompoundTag();
		stack.putString("id","minecraft:written_book");
		stack.putInt("count",1);
		stack.put("components",components);
		tag.put("Book",stack);
		tag.putInt("Page",0);
		return true;
	}

	private static WrittenBookContent statement(String title,String author,String... pages) {
		return new WrittenBookContent(Filterable.passThrough(title),author,0,
				Arrays.stream(pages).map(line->Filterable.<Component>passThrough(Component.literal(line))).toList(),true);
	}
}
