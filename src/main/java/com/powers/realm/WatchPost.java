package com.powers.realm;

import net.minecraft.core.BlockPos;

/** Survey of the places that kept the old alarm line alive. Offsets are from each kingdom's survey stone. */
public enum WatchPost {
	ACADEMY(ColourKingdom.RED, "The Signal School", 53,22,-318,6,294,
			"I took the powder out of the tower and gave the children chalk. Show me where you lived, I said. Seven small hands drew the same bridge."),
	MILL(ColourKingdom.ORANGE, "The Bee Yard", 27,15,-299,2,285,
			"The mill stopped at dusk. The bees came back after dark with pollen from the far bank. We marked five hives and left their gates open."),
	BATTERY(ColourKingdom.YELLOW, "The Sun Battery", 61,22,-323,7,291,
			"I ran the shield off the last cell so the watch could sleep. At dawn there was a knock on the inside of the glass. "
			+"Follow the east fork from the cooling pools. The last refuge is under the red mushroom beyond the ice."),
	HOSPICE(ColourKingdom.GREEN, "The Oak Ward", -64,17,-318,6,288,
			"They carried her in from the docks. The dark had reached her eyes. I asked her to squeeze my hand. Something beneath the floor squeezed back."),
	ORCHID(ColourKingdom.BLUE, "Orchid Sound", 72,13,-324,4,294,
			"I put a blue orchid on the empty grave. In the morning the ice had thawed in the shape of a footprint. Bare, small, walking home."),
	BEACON(ColourKingdom.INDIGO, "The Far Lantern", 87,34,-332,5,299,
			"I kept the lamp lit for a soul too frightened to cross. When she finally did, the thing walking behind her waited for an invitation."),
	COUNCIL(ColourKingdom.VIOLET, "The House of Names", -59,20,-319,5,290,
			"We counted the children. All seven were safe. Then the bell asked if the one who had brought them home could come in too.");

	private final ColourKingdom kingdom;
	public final String place;
	public final int x, height, z, turn;
	public final BlockPos plate;
	final String note;

	WatchPost(ColourKingdom kingdom, String place, int x, int height, int z, int offset, int turn, String note) {
		this.kingdom=kingdom;
		this.place=place;
		this.x=x;
		this.height=height;
		this.z=z;
		this.turn=turn;
		this.plate=new BlockPos(kingdom.x()+x,64+height,kingdom.z()+z+offset);
		this.note=note;
	}

	private static final WatchPost[] SITES=values();

	public static WatchPost at(int index) { return SITES[index]; }
	public ColourKingdom kingdom() { return kingdom; }
	public String key() { return "bellwake_watch_"+kingdom.id(); }
	public String directions() {
		return place+" · Take the north bridge. Turn "+(x<0?"west":"east")+" at Z "+(kingdom.z()-turn)
				+". Brush the copper at "+plate.toShortString()+".";
	}
}
