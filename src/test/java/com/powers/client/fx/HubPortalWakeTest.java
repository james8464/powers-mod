package com.powers.client.fx;

import com.powers.realm.ColourKingdom;
import org.junit.jupiter.api.Test;

import static com.powers.realm.ColourKingdom.HUB_X;
import static com.powers.realm.ColourKingdom.HUB_Z;
import static org.junit.jupiter.api.Assertions.*;

class HubPortalWakeTest {
	@Test
	void theEightRoadsWakeIndependentlyAndLeaveTheLandingQuiet() {
		assertEquals(-1,HubPortalWake.nearby(HUB_X+.5,68,HUB_Z+.5));
		for (var k:ColourKingdom.ALL) {
			int x=HUB_X+k.gateX(),z=HUB_Z+k.gateZ();
			assertEquals(k.ordinal(),HubPortalWake.nearby(x+.5,65,z+.5));
			assertEquals(k.ordinal(),HubPortalWake.nearby(x+12.5,66,z+.5));
			assertEquals(-1,HubPortalWake.nearby(x+12.51,65,z+.5));
			assertEquals(-1,HubPortalWake.nearby(x+.5,78,z+.5));
			assertFalse(HubPortalWake.panel(k.x(),65,k.z()+ColourKingdom.RETURN_Z+2,k.ordinal()));
		}
		assertEquals(7,HubPortalWake.nearby(HUB_X+.5,65,HUB_Z+52.5));
		assertFalse(HubPortalWake.panel(-1214,75,-2282,6));
	}

	@Test
	void everyGeneratedPortalCellIncludingDiagonalEdgesIsInItsOwnVeil() {
		for (int x=-55;x<=55;x++) for (int z=-55;z<=55;z++) {
			double radius=Math.hypot(x,z);
			if (radius<54 || radius>=56) continue;
			double spoke=Math.atan2(x,-z)*4/Math.PI;
			int offset=Math.abs((int)Math.round((spoke-Math.round(spoke))*41.6));
			if (offset>7) continue;
			int lane=Math.floorMod((int)Math.round(spoke),8);
			int hue=lane==4 ? 7 : lane<4 ? lane : lane-1;
			int wx=HUB_X+x,wz=HUB_Z+z;
			int top=22-Math.max(0,offset-1)/2-Math.max(0,offset-3)-Math.max(0,offset-6);
			for (int y=1;y<top;y++) assertTrue(HubPortalWake.panel(wx,64+y,wz,hue));
			assertFalse(HubPortalWake.panel(wx,65,wz,(hue+1)%8));
			assertFalse(HubPortalWake.panel(wx,64,wz,hue));
			assertFalse(HubPortalWake.panel(wx,86,wz,hue));
		}
	}
}
