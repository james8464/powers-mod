package com.powers.realm.worldgen;

import java.util.ArrayList;

/** Oak boughs in section. Digits give the depth of a spray and v
 * marks a low trailing tip along the underside of the crown. */
final class StillwaterOak {
	private static final String[] VAULT={
			"....11...",
			"..12221..",
			".12343211",
			"112444321",
			"12344432.",
			".2334321v",
			"v122321..",
			"..v11....",
			"...1....."
	};
	private static final String[] SWEEP={
			"....11.....",
			"..112221.1.",
			".1234432221",
			"1223344322v",
			"v.12333211.",
			"..v1121....",
			".....1....."
	};
	private static final String[] TAIL={
			"...11..",
			".112221",
			"1233321",
			".12322v",
			".v121..",
			"...1..."
	};
	private static final String[] TUFT={
			"..11.",
			".1221",
			"1222v",
			".211.",
			".v..."
	};

	static final StillwaterOak STORY=story(), SHELF=shelf(), SPLIT=split(), WIND=wind(),
			STOOL=stool(), SAPLING=sapling(), CROOK=crook();

	record Column(int x,int z,long timber,long leaves) {}
	final Column[] columns;
	final int radius;

	private StillwaterOak(Draft tree) {
		int width=0;
		var list=new ArrayList<Column>();
		for (int x=-21;x<=21;x++) for (int z=-21;z<=21;z++) {
			int i=Draft.index(x,z);
			long trunk=tree.bark[i],canopy=tree.crown[i]&~trunk;
			if ((canopy|trunk)==0) continue;
			list.add(new Column(x,z,trunk,canopy));
			width=Math.max(width,Math.max(Math.abs(x),Math.abs(z)));
		}
		radius=width;
		columns=list.toArray(Column[]::new);
	}

	private static StillwaterOak story() {
		var d=new Draft();
		// An old lightning split. Stand between the two surviving walls
		// of the trunk and look east through the arch to the open water.
		d.shaft(-2,1,-1,7);
		d.shaft(-1,1,-1,11);
		d.shaft(0,1,-1,10);
		d.shaft(1,1,-1,6);
		d.shaft(-1,1,-2,9);
		d.shaft(0,1,-2,8);
		d.shaft(1,1,-2,4);
		d.shaft(-1,1,2,8);
		d.shaft(0,1,2,10);
		d.shaft(1,1,2,7);
		d.shaft(2,1,2,4);
		d.shaft(0,1,3,8);
		d.shaft(1,1,3,6);
		d.shaft(-1,1,3,4);
		d.root(1,4,-1,"EENEEN");
		d.root(0,4,-2,"NNENNE");
		d.root(-1,5,-2,"NWNWWN");
		d.root(-2,4,-1,"WWWNW");
		d.root(-1,4,3,"WWSSWS");
		d.root(0,5,3,"SSESSS");
		d.root(1,3,3,"ESESE");
		d.root(2,3,2,"EEE");
		d.shaft(-1,5,0,11);
		d.shaft(0,6,0,14);
		d.shaft(1,6,0,9);
		d.shaft(0,6,1,13);
		d.shaft(1,5,1,10);
		d.shaft(-1,6,1,8);

		// The low water arm, with a dead stub underneath it, sweeps
		// north of the seat. Its lowest live twigs nearly touch the lake.
		var arm=d.grow(new Fork(0,6,-2),"EEUNENEENU");
		d.grow(new Fork(0,7,-2),"EENEEN");
		d.grow(new Fork(1,4,-2),"EENNE");
		var elbow=d.grow(arm,"EEENEU");
		d.spray(elbow,"EEDENEE",TAIL,2);
		d.spray(elbow,"ENUNNE",SWEEP,0);
		d.spray(elbow,"EEUS",VAULT,1);
		var bend=d.grow(elbow,"ENENNNENND");
		d.spray(bend,"ENEUN",SWEEP,3);
		d.spray(bend,"NENEDNE",TAIL,2);
		var curtain=d.grow(bend,"ENEEDNNDDEN");
		d.spray(curtain,"WN",TUFT,0);
		d.spray(curtain,"DD",TUFT,1);
		d.spray(arm,"NNWUNNNE",VAULT,3);
		d.spray(arm,"UEUEEUE",SWEEP,0);
		d.spray(arm,"UUNUUN",TAIL,1);

		// A low skirt over the landward root plate. Leave the old cut
		// just west of the trunk exposed between the two fans.
		var low=d.grow(new Fork(0,6,3),"SSWWUWSW");
		d.grow(new Fork(-1,5,3),"SSWWU");
		d.grow(new Fork(-2,6,-1),"WWUWW");
		d.spray(low,"WSWWW",TAIL,1);
		d.spray(low,"SSUSSE",SWEEP,0);
		d.spray(low,"SSUESUEE",VAULT,3);
		var south=d.grow(new Fork(0,9,2),"EUSSESSEU");
		d.spray(south,"SESESS",SWEEP,2);
		d.spray(south,"USSUSSW",VAULT,1);
		d.spray(south,"UUWUW",TAIL,3);

		var west=d.grow(new Fork(-1,9,-1),"WWUWUWUNUW");
		d.grow(new Fork(-1,9,0),"WWUWU");
		d.spray(west,"WWUWWNW",VAULT,1);
		d.spray(west,"WSSUWSU",SWEEP,1);
		d.spray(west,"UNNNNUW",VAULT,2);
		d.spray(west,"UUWUNUU",SWEEP,0);
		d.spray(west,"USESS",TAIL,0);
		var old=d.grow(new Fork(0,12,0),"UENUUUNUU");
		d.grow(new Fork(0,12,1),"UENUU");
		d.spray(old,"WUNUW",VAULT,0);
		d.spray(old,"EENUENE",VAULT,3);
		d.spray(old,"UUEUSU",SWEEP,2);
		d.spray(old,"WSUSWUS",VAULT,1);
		d.spray(old,"NNENNN",SWEEP,1);
		d.spray(old,"SUSSSE",TAIL,0);
		d.spray(new Fork(0,13,0),"ENNUNU",VAULT,2);
		d.spray(new Fork(0,11,1),"WSWSUW",SWEEP,3);
		d.spray(new Fork(1,9,1),"EEUSU",TUFT,0);
		return new StillwaterOak(d);
	}

	private static StillwaterOak shelf() {
		var d=new Draft();
		d.shaft(0,1,0,9);
		d.shaft(0,1,-1,6);
		d.root(0,3,0,"ESSE");
		d.root(0,2,-1,"NNW");
		d.root(0,2,0,"WW");
		d.spray(new Fork(0,5,0),"EEUSESE",SWEEP,2);
		d.spray(new Fork(0,6,0),"NNWNN",TAIL,0);
		d.spray(new Fork(0,7,0),"WSWWUSW",VAULT,3);
		d.spray(new Fork(0,8,0),"NENEEU",VAULT,1);
		d.spray(new Fork(0,9,0),"WUWUNU",SWEEP,0);
		d.spray(new Fork(0,8,0),"SSUSE",TAIL,1);
		return new StillwaterOak(d);
	}

	private static StillwaterOak split() {
		var d=new Draft();
		d.shaft(0,1,0,6);
		d.shaft(-1,1,0,4);
		d.root(0,2,0,"SSW");
		d.root(-1,3,0,"WNW");
		d.root(0,2,0,"ENE");
		var a=d.grow(new Fork(0,5,0),"EUEUSUU");
		var b=d.grow(new Fork(0,6,0),"WWUUNUWU");
		d.spray(a,"ESSSU",TAIL,0);
		d.spray(a,"EUUEN",VAULT,0);
		d.spray(a,"NNUNE",SWEEP,1);
		d.spray(b,"WUSWS",VAULT,3);
		d.spray(b,"UNNUN",SWEEP,2);
		d.spray(b,"UEEUUU",VAULT,1);
		return new StillwaterOak(d);
	}

	private static StillwaterOak wind() {
		var d=new Draft();
		d.shaft(0,1,0,5);
		d.root(0,3,0,"WWN");
		d.root(0,2,0,"NE");
		var f=d.grow(new Fork(0,4,0),"EUEENU");
		d.spray(f,"ENNEUE",TAIL,2);
		d.spray(f,"UUESE",VAULT,2);
		d.spray(f,"USESS",SWEEP,0);
		d.spray(f,"UWUNW",VAULT,0);
		d.spray(new Fork(0,3,0),"WUSW",TUFT,1);
		return new StillwaterOak(d);
	}

	private static StillwaterOak stool() {
		var d=new Draft();
		d.shaft(0,1,0,5);
		d.root(0,2,0,"SW");
		d.root(0,2,0,"NEE");
		d.spray(new Fork(0,3,0),"NNWU",TAIL,1);
		d.spray(new Fork(0,4,0),"WWUSS",TAIL,2);
		d.spray(new Fork(0,5,0),"EESS",TAIL,3);
		d.spray(new Fork(0,5,0),"UNE",VAULT,1);
		return new StillwaterOak(d);
	}

	private static StillwaterOak sapling() {
		var d=new Draft();
		d.shaft(0,1,0,6);
		d.spray(new Fork(0,4,0),"EE",TUFT,3);
		d.spray(new Fork(0,6,0),"WUN",TAIL,0);
		return new StillwaterOak(d);
	}

	private static StillwaterOak crook() {
		var d=new Draft();
		d.shaft(0,1,0,8);
		d.root(0,2,0,"WS");
		d.root(0,3,0,"ENNE");
		d.grow(new Fork(0,4,0),"EUE");
		d.spray(new Fork(0,6,0),"SSWUSW",SWEEP,2);
		d.spray(new Fork(0,7,0),"NNEUE",TAIL,3);
		d.spray(new Fork(0,8,0),"WUUNWW",VAULT,1);
		d.spray(new Fork(0,8,0),"USEUE",TAIL,0);
		return new StillwaterOak(d);
	}

	private record Fork(int x,int y,int z) {}

	private static final class Draft {
		private final long[] bark=new long[43*43],crown=new long[43*43];

		private static int index(int x,int z) {
			return (x+21)*43+z+21;
		}

		void shaft(int x,int from,int z,int through) {
			int k=index(x,z);
			for (int y=from;y<=through;y++) bark[k]|=1L<<y;
		}

		// Each letter is a whole step from a previous knot. Roots fan
		// down into the soil while the upper limbs share their elbows.
		void root(int x,int y,int z,String path) {
			for (int i=0;i<path.length();i++) {
				switch (path.charAt(i)) {
					case 'N' -> z--;
					case 'E' -> x++;
					case 'S' -> z++;
					case 'W' -> x--;
				}
				shaft(x,1,z,Math.max(1,y-i));
			}
		}

		Fork grow(Fork start,String path) {
			int x=start.x,y=start.y,z=start.z;
			for (int i=0;i<path.length();i++) {
				switch (path.charAt(i)) {
					case 'N' -> z--;
					case 'E' -> x++;
					case 'S' -> z++;
					case 'W' -> x--;
					case 'U' -> y++;
					case 'D' -> y--;
				}
				bark[index(x,z)]|=1L<<y;
			}
			return new Fork(x,y,z);
		}

		void spray(Fork start,String path,String[] plan,int turn) {
			var tip=grow(start,path);
			int east=turn==0?1:turn==2?-1:0;
			int south=turn==1?1:turn==3?-1:0;
			for (int row=0;row<plan.length;row++) {
				String line=plan[row];
				for (int col=0;col<line.length();col++) {
					char mark=line.charAt(col);
					if (mark=='.') continue;
					int u=col-line.length()/2,v=row-plan.length/2;
					int k=index(tip.x+u*east-v*south,tip.z+v*east+u*south);
					int low=mark=='v'?-2:mark=='1'?0:-1;
					int high=mark=='v'?0:mark-'1';
					for (int y=tip.y+low;y<=tip.y+high;y++) crown[k]|=1L<<y;
				}
			}
		}
	}
}
