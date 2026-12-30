package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.Test;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.EXTENDED;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CinderApparatusTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private final BlockState[][][] room=new BlockState[29][13][22];

	private BlockState at(int x,int y,int z) {
		return room[x+14][y-36][z+75];
	}

	private void aisle(int x,int z) {
		assertTrue(at(x,36,z).isSolidRender());
		for (int y=37;y<=38;y++) assertTrue(at(x,y,z).isAir(),"Blocked at "+x+", "+y+", "+z);
	}

	@Test
	void finishedCellsFaceTheCourtWithClearAislesAndStationaryInwardJaws() {
		var k=ColourKingdom.YELLOW;
		var sink=StoneFinish.dress(RealmAtlas.BETWEEN,(x,y,z,state)->{
			int u=x-k.x(),v=z-k.z();
			if (Math.abs(u)<=14 && v>=-75 && v<=-54 && y>=36 && y<=48)
				room[u+14][y-36][v+75]=state;
		});
		for (int x=(k.x()-14)&~15;x<=k.x()+14;x+=16)
			for (int z=(k.z()-75)&~15;z<=k.z()-54;z+=16)
				new RealmLandscape(RealmAtlas.BETWEEN,x,z,sink,Blocks.SEA_LANTERN).paint();

		for (int s:CinderCourt.SIDES) {
			int x=10*s;
			var glass=s<0 ? Blocks.STAINED_GLASS.yellow() : Blocks.TINTED_GLASS;
			for (int y=37;y<=39;y++) {
				for (int i=-1;i<=1;i++) assertTrue(at(x+i,y,-64).is(glass));
				for (int z=-66;z<=-65;z++) assertTrue(at(x,y,z).isAir());
			}
			for (int d:CinderCourt.SIDES) {
				int jamb=x+2*d;
				boolean inner=d!=s;
				if (inner) {
					assertTrue(at(jamb,40,-64).is(Blocks.REDSTONE_LAMP));
					assertTrue(at(jamb,41,-64).is(CinderCourt.LIGHT));
				}
				assertTrue(at(jamb,39,-64).is(inner?glass:CinderCourt.LIGHT));
				for (int y=37;y<=38;y++) {
					assertTrue(at(jamb,y,-64).is(inner?glass:Blocks.REDSTONE_LAMP));
					var base=at(jamb,y,-65);
					var head=at(x+d,y,-65);
					assertTrue(base.is(Blocks.PISTON) && base.getValue(EXTENDED));
					assertTrue(head.is(Blocks.PISTON_HEAD));
					assertEquals(d<0 ? Direction.EAST : Direction.WEST,head.getValue(FACING));
					assertEquals(head.getValue(FACING),base.getValue(FACING));
				}
			}
			for (int i=8;i<=14;i++) {
				aisle(i*s,-63);
				aisle(i*s,-68);
			}
			for (int i=13;i<=14;i++) for (int z=-69;z<=-60;z++) aisle(i*s,z);
			for (int i=2;i<=6;i++) assertTrue(at(i*s,36,-61).is(CinderCourt.BRASS));
			for (int z=-71;z<=-68;z++) assertTrue(at(8*s,36,z).is(CinderCourt.BRASS));
		}
		for (int x=-1;x<=1;x++) for (int z=-62;z<=-60;z++)
			assertTrue(at(x,36,z).is(x==0 && z==-61 ? Blocks.NOTE_BLOCK : CinderCourt.GLASS));
		assertTrue(at(0,38,-66).isAir() && at(0,39,-66).isAir());
		assertTrue(at(0,48,-75).is(CinderCourt.LIGHT));
	}
}
