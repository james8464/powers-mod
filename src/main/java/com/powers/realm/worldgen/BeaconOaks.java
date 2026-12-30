package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.hash;

/** Old oaks turn towards the gaps in the wood. Coppice, windthrow and smaller
 * forks fill the ridges behind them. Every limb is cut to the owning chunk. */
final class BeaconOaks {
	// Trunk, rise, direction of the long limb. The open lane at the gate
	// grows darker towards the patrol, before opening into the flooded wood.
	private static final int[] OLD={
			1574,-147,10,0,   1602,-144,11,0,   1582,-132,13,0,   1607,-128,10,2,
			1583,-116,11,1,   1602,-111,13,1,   1579,-105,12,0,   1609,-93,11,0,
			1591,-87,14,0,   1616,-84,12,1,   1594,-71,12,2,   1622,-67,13,2,
			1598,-58,12,2,   1617,-55,11,0,   1628,74,10,0,   1641,84,11,1,
			1653,75,10,1,   1654,105,13,3,   1663,114,11,0,   1673,118,13,3,
			1684,121,11,2,   1697,119,14,3,   1709,117,11,3,   1719,94,16,1,
			1729,87,13,1,   1738,83,12,3,   1748,84,13,1,   1757,86,10,1,
			1750,108,13,0,   1758,113,11,3,   1766,109,12,3,   1767,91,12,1,
			1674,86,15,2,   1685,83,11,0,   1694,87,16,1,   1709,87,13,2,
			1731,118,11,3,   1741,114,12,2,   1780,24,11,0,   1778,41,13,0,
			1770,31,12,2,   1762,48,14,2,   1777,-10,12,1,   1474,21,15,1,
			1442,52,12,0,   1453,-42,12,2,   1527,101,13,2,   1560,149,12,0,
			1501,-90,12,1,   1710,-124,13,0
	};

	private static final int[] WOOD={
			// North ridge and the two arms of the cove
			1562,-140, 1551,-134, 1538,-123, 1548,-116, 1557,-123, 1567,-122, 1573,-135,
			1571,-113, 1561,-106, 1545,-101, 1537,-109, 1528,-117, 1511,-127, 1501,-121,
			1485,-100, 1496,-105, 1517,-106, 1524,-96, 1512,-87, 1486,-89, 1491,-82, 1498,-72,
			1516,-74, 1529,-81, 1536,-90, 1546,-85, 1554,-94, 1565,-99, 1572,-89, 1581,-95,
			1537,-74, 1551,-78, 1564,-80, 1576,-72, 1584,-76, 1590,-65, 1576,-61, 1561,-65,
			1544,-62, 1534,-53, 1551,-52, 1566,-54, 1587,-54,
			1610,-145, 1615,-155, 1627,-157, 1631,-146, 1647,-153, 1661,-145, 1653,-131, 1639,-131,
			1624,-136, 1621,-122, 1633,-111, 1640,-118, 1655,-114, 1672,-129, 1683,-137, 1692,-124,
			1609,-113, 1619,-103, 1611,-101, 1627,-92, 1639,-101, 1651,-95, 1664,-101, 1676,-110,
			1683,-106, 1698,-102, 1691,-90, 1674,-90, 1660,-82, 1646,-83, 1634,-80, 1628,-74,
			1638,-67, 1659,-69, 1671,-78, 1683,-73, 1697,-80, 1705,-67, 1689,-62, 1677,-54,
			1664,-56, 1650,-60, 1638,-54,
			// Western escarpment and sheltered glades
			1484,-75, 1471,-69, 1457,-60, 1468,-55, 1481,-54, 1493,-58, 1515,-67, 1525,-59,
			1520,-47, 1524,-34, 1536,-39, 1540,-24, 1534,-11, 1517,-20, 1511,-30, 1498,-36, 1471,-42,
			1463,-36, 1441,-31, 1439,-14, 1453,-19, 1459,-26, 1469,-17, 1477,-25, 1489,-17, 1496,-7,
			1458,-3, 1453,12, 1466,5, 1479,1, 1488,13, 1472,35, 1481,41, 1486,27, 1494,38, 1504,23,
			1520,0, 1532,5, 1528,20, 1539,17, 1534,29, 1518,32, 1507,45, 1522,50, 1535,43, 1538,58,
			1436,3, 1429,46, 1433,61, 1451,60, 1459,52, 1443,71, 1471,68, 1488,64, 1497,83, 1502,70,
			1511,64, 1527,62, 1516,76, 1532,74, 1524,89, 1510,96, 1520,109, 1511,116, 1533,113,
			1545,105, 1540,84, 1552,77, 1568,82, 1557,97, 1572,100, 1587,94, 1562,114, 1550,118,
			// Southern glades
			1578,72, 1590,78, 1601,72, 1616,74, 1610,88, 1623,88, 1631,100, 1644,105,
			1593,106, 1605,104, 1617,112, 1623,123, 1636,119, 1655,126, 1673,137, 1690,134,
			1706,128, 1719,123, 1726,134, 1698,141, 1657,139, 1646,132, 1636,142, 1617,139, 1607,127,
			1592,123, 1580,117, 1574,131, 1555,135, 1541,128, 1525,134, 1585,145, 1575,154,
			1603,142, 1616,158, 1636,155, 1646,166, 1664,156, 1691,158,
			// Eastern woods
			1722,-124, 1720,-115, 1734,-105, 1742,-99, 1738,-89, 1727,-87, 1712,-93, 1720,-75,
			1733,-72, 1748,-77, 1759,-67, 1746,-56, 1731,-62, 1722,-47, 1710,-53, 1698,-43, 1682,-42,
			1711,-37, 1690,-29, 1679,-18, 1693,-9, 1706,-20, 1718,-27, 1732,-39, 1745,-33,
			1755,-42, 1763,-27, 1743,-15, 1729,-9, 1718,-4, 1703,0, 1711,12, 1696,19, 1680,10,
			1689,5, 1683,28, 1691,41, 1702,34, 1714,25, 1727,27, 1737,13, 1749,11, 1764,-8,
			1751,-5, 1762,21, 1740,26, 1752,33, 1741,42, 1723,38, 1717,49, 1702,56, 1682,54,
			1669,72, 1659,66, 1683,68, 1698,75, 1712,72, 1724,79, 1735,69, 1744,58, 1728,57,
			1750,73, 1762,61, 1775,53, 1770,69, 1759,78, 1740,126, 1721,140,
	};

	// Crown sections. Digits give the thickness of foliage above each limb.
	private static final String[] FAN={
			"    111    ",
			"   122211  ",
			" 122333321 ",
			" 233444332 ",
			"12344444321",
			"12344444321",
			" 2334443221",
			"  22333221 ",
			"  112221   ",
			"    11     "
	};
	private static final String[] SAIL={
			"    11   ",
			"  122211 ",
			" 1234321 ",
			"123443321",
			"123444321",
			" 23343221",
			"  12321  ",
			"   11    "
	};
	private static final String[] TIP={
			"  112  ",
			" 12231 ",
			"1234321",
			" 23432 ",
			" 12322 ",
			"    1  "
	};

	private final KingdomCanvas c;
	private final int x,y,z,dx,dz;
	private final int key;

	private BeaconOaks(KingdomCanvas c,int x,int z,int turn) {
		this.c=c;
		this.x=x;
		this.z=z;
		y=BeaconIsland.surface(x,z);
		dx=turn==0?1:turn==2?-1:0;
		dz=turn==1?1:turn==3?-1:0;
		key=hash(x+75,z-22);
	}

	static void paint(RealmLandscape land) {
		var c=new KingdomCanvas(3,land.minX,land.minZ,land::state);
		for (int i=0;i<WOOD.length;i+=2) {
			int x=WOOD[i],z=WOOD[i+1];
			if (!c.near(x-10,z-10,x+10,z+10)) continue;
			int seed=hash(x-79,z);
			var oak=new BeaconOaks(c,x,z,seed%4);
			oak.grow(8+seed/7%5,false);
		}
		for (int i=0;i<OLD.length;i+=4) {
			int x=OLD[i],z=OLD[i+1];
			if (c.near(x-10,z-10,x+10,z+10)) new BeaconOaks(c,x,z,OLD[i+3]).grow(OLD[i+2],true);
		}
		BeaconCanopy.paint(land);
	}

	private void grow(int h,boolean old) {
		if (x==1442 && z==52) {
			// Salt-blasted snag on the high western shelf.
			for (int j=0;j<7;j++) set(0,j,0,Blocks.OAK_LOG);
			limb(4,"WUW",null);
			limb(5,"EEU",null);
			set(0,7,0,Blocks.STRIPPED_OAK_LOG);
			return;
		}
		int fork=h-3;
		for (int j=0;j<=fork;j++) set(0,j,0,Blocks.OAK_LOG);
		for (int j=fork;j<=h;j++) set(1,j,0,Blocks.OAK_WOOD);
		if (old) {
			buttress(1,0,4);
			buttress(-1,0,2);
			buttress(0,1,3);
			buttress(0,-1,1);
			limb(h-6,"EEUEENUE",FAN);
			limb(h-4,"WWUNWUWN",SAIL);
			limb(h-5,"SSUSWUS",SAIL);
			limb(h-4,"NNEUUN",TIP);
		} else if (key%5==0) {
			limb(h-5,"NWUWN",TIP);
			limb(h-4,"ESEU",SAIL);
		} else {
			limb(h-5,key%2==0?"EEUES":"NEUEN",SAIL);
			limb(h-4,key%3==0?"WWSUS":"WSUWN",SAIL);
			if (key%3!=0) limb(h-6,"NNUN",TIP);
		}
		crown(1,h+1,0,old || key%4!=0?FAN:SAIL);
		if (y>65 && key%3!=0) thicket((key&1)==0?-4:3,key%5-2);
	}

	private void buttress(int a,int b,int height) {
		if (!owns(a,b)) return;
		int root=BeaconIsland.surface(x+a*dx-b*dz,z+b*dx+a*dz);
		for (int j=root-y;j<=height;j++) set(a,j,b,Blocks.OAK_WOOD);
	}

	private void thicket(int a,int b) {
		for (int i=-2;i<=2;i++) for (int j=-1;j<=1;j++) {
			if (Math.abs(i)+Math.abs(j)>2 || !owns(a+i,b+j)) continue;
			int wx=x+(a+i)*dx-(b+j)*dz,wz=z+(b+j)*dx+(a+i)*dz;
			int ground=BeaconIsland.surface(wx,wz);
			if (ground<66) continue;
			set(a+i,ground-y+1,b+j,Blocks.AZALEA_LEAVES);
			if (i==0 || j==0 && i==1)
				set(a+i,ground-y+2,b+j,key%7==0?Blocks.FLOWERING_AZALEA_LEAVES:Blocks.OAK_LEAVES);
		}
	}

	private void limb(int h,String steps,String[] plate) {
		int a=0,b=0;
		for (int i=0;i<steps.length();i++) {
			switch (steps.charAt(i)) {
				case 'U' -> h++;
				case 'N' -> b--;
				case 'S' -> b++;
				case 'W' -> a--;
				case 'E' -> a++;
			}
			set(a,h,b,Blocks.OAK_WOOD);
		}
		if (plate!=null) crown(a,h+1,b,plate);
	}

	private void crown(int a,int h,int b,String[] plate) {
		Block leaves=plate==TIP && key%3!=0?Blocks.AZALEA_LEAVES:
				plate!=FAN && key%4==0?Blocks.DARK_OAK_LEAVES:Blocks.OAK_LEAVES;
		for (int j=0;j<plate.length;j++) for (int i=0;i<plate[j].length();i++) {
			int thickness=plate[j].charAt(i)-'0';
			if (thickness<=0) continue;
			int u=a+i-plate[j].length()/2,v=b+j-plate.length/2;
			if (!owns(u,v)) continue;
			for (int k=0;k<thickness;k++) set(u,h+k,v,leaves);
		}
	}

	private boolean owns(int a,int b) {
		return (x+a*dx-b*dz-c.minX | z+b*dx+a*dz-c.minZ) >>>4 == 0;
	}

	private void set(int a,int h,int b,Block block) {
		int wx=x+a*dx-b*dz,wz=z+b*dx+a*dz,wy=y+h;
		if (!owns(a,b) || BeaconIsland.yard(wx,wz)) return;
		if (BeaconPaths.clear(wx,wz)) {
			int floor=wz<0?BeaconIsland.trail(wz).getY()+7:BeaconIsland.patrol(wx).getY()+4;
			if (wy<=floor) return;
		}
		if (wx>=1660 && wx<=1776) {
			var p=BeaconIsland.bough(wx);
			if (Math.abs(p.getZ()-wz)<=2 && Math.abs(wy-p.getY())<=5) return;
		}
		c.put(wx,wy,wz,block);
	}
}
