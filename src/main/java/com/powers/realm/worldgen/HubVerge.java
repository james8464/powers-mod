package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/** The ferrymen still mend the woodwork beside the landing. Out by the gates the meadow has won. */
final class HubVerge {
	private static final Block[] FLOWERS={Blocks.POPPY,Blocks.ORANGE_TULIP,Blocks.DANDELION,Blocks.LILY_OF_THE_VALLEY,
			Blocks.BLUE_ORCHID,Blocks.CORNFLOWER,Blocks.ALLIUM,Blocks.OXEYE_DAISY};

	private HubVerge() {}

	// In each eighth of the court, read outward along the straighter road, then
	// across from its shoulder. The sawn tips lie flush beside the sunken boards.
	// South-east, east-south, north-east, east-north, south-west, west-south, north-west, west-north.
	private static final String[][] BEDS={
			{"OO","OgO","OttO","OtpgO","Oppg+","Ogkktg","Ogtg-","OOm"},
			{"OO","OkO","OtkO","OgtO","Ogttf","Ofgpg","OppO","OOO"},
			{"OO","OtO","OgtO","Okgp+","Okppg","OgtgtO","OftO","OO"},
			{"OO","OfO","OttO","OtdO","OgddO","OkgO","Okk+","OgO"},
			{"OO","OgO","OtpO","OppgO","Ogtm","Ottfk-","Otgk+","OOO"},
			{"OO","OkO","Otk-","Ofkg+","Ottg","OtppO","OgpO","OO"},
			{"OO","OtO","OttO","OgktO","OkkfO","Ogttg-","OdgO","OOO"},
			{"OO","OgO","OgfO","OttpO","Otpp+","Ogkg","Okkg-","OOm"}
	};

	// From four blocks off the road. Short runs of oak follow the bend of
	// each verge. Short crosspieces (=) pin the sawn ends (+) into the turf.
	// Pale moss (~) creeps out from under the less travelled sides of the sills.
	// The gaps on the north side give onto the stand and the vault.
	private static final String[][] TRACKS={
			{"  mg"," +-tg"," -ttpp","-gtppg","-ggtg","+-tffg"," m-ttk"," +=kt"," +~~",
					" -~","-gt","-tt","+m~",""},
			{" -g","-tgg","-ppgt","-ppgtf"," +=tf"," =+f~"," -k~f","-kkg","-kgt",
					"m-tt","+-tg","=+~t","-ttfp","mgtpp"},
			{},
			{"  +g"," -f*"," -t@*","-tgpp","-gppgt","m-~~tt"," -t~","-tkk","m-gk",
					" ++~"," +=~","+-tg","-tgfd","-fdd"},
			{},
			{"  -f"," -gg","-dggt","-dttkf","-gtkkt"," +-*f"," +=L*g"," -fL"," -t@",
					"-ggp","-tpp","m-pt"," +=~t","  m~"},
			{" -g","-kgf","-kkgt","m-ttgp"," -tppg","m","","","","",""," m~","+-~~t","-ttfg"},
			{"","","","","","","","+gtg","-ttg","-fgt"," ++~"," +=f"," -tg","-ppt","-gppg"}
	};

	// On the diagonal paths a row advances one block along each axis.
	// Start six blocks back from the centre line and read towards the woodland.
	private static final String[][] FORKS={
			{"m","-g","-ttg"," ++gt","  -gkk"," -tkkg","-ttgf","mtgf","-gddt"," ++gtg","  -gt","   g"},
			{""," +"," -gt","-gppg","-tppgt"," +-gft"," +=ttg"," -gtt","-kk~f","-tk~~f"," ++tfg","  -t"},
			{"","","+"," +g"," -gt","-gttg","-gppgg","m-tpp","  ++tf","   -ggtt","  -gttf","  +f"},
			{"","-g","-gt","m-tt","  +fk"," -kkgt","-f~~tt","-~tppg"," -gppft","  -ttgg","   +tg","    m"},
			{"m","+g"," -gt"," -gtf","-ttfp","-gfppg"," +-tp*","  -t*@"," -tkkt","-ggktfg","-gttf","  m"},
			{"","+g","-tff","-tkk"," +-kg"," +=ft"," -~~td","-ttddg","m-tggt","  -fgg","  -tppg","   g"},
			{""," -"," -gg","-ttgp","-gtppg","m-~~t"," +=tff"," -gtt","-gktgf","-tkkgg"," ++gtt","  mg"},
			{"","-g","-gt"," ++tg","  -gt"," -kkt","-gkgt","-gtpp","m-tppgt"," -ggtt","  -tfg","   g"}
	};

	static boolean paint(KingdomCanvas c,int x,int z,int a,int b,double radius,int hue) {
		if (a<12 || b<4) return false;
		boolean alongX=Math.abs(x)==a;
		int plot=(x<0?4:0)+(z<0?2:0)+(alongX?1:0);
		char mark;
		if (a<=19) {
			mark=at(BEDS[plot],a-12,b-5);
		} else {
			if (radius<24 || a-b<6 || reserved(x,z,a,b)) return false;
			// A mown footway still runs from the brass circle to each smaller arch.
			double across=a*.38268343-b*.92387953;
			if (Math.abs(across)<2.3) return false;
			mark=across>0?at(TRACKS[plot],a-24,b-4):at(FORKS[plot],a-20,a-b-6);
		}
		if (mark==' ') return false;
		Direction.Axis grain=alongX?Direction.Axis.X:Direction.Axis.Z;
		switch (mark) {
			case 'O' -> {
				if (a==12 || a==19) timber(c,x,z,alongX?Direction.Axis.Z:Direction.Axis.X);
				else c.put(x,0,z,Blocks.OAK_PLANKS);
				c.put(x,1,z,a==12?Blocks.AIR:Blocks.OAK_SLAB);
				c.put(x,2,z,Blocks.AIR);
			}
			case '-', '=', '+', 'm' -> {
				if (mark=='-') timber(c,x,z,grain);
				else if (mark=='=') timber(c,x,z,alongX?Direction.Axis.Z:Direction.Axis.X);
				else c.put(x,0,z,mark=='+'?Blocks.OAK_PLANKS:Blocks.MOSSY_COBBLESTONE);
				c.put(x,1,z,Blocks.AIR);
			}
			default -> meadow(c,x,z,hue,mark,grain);
		}
		return true;
	}

	private static char at(String[] plan,int row,int col) {
		if (row<0 || row>=plan.length || col<0 || col>=plan[row].length()) return ' ';
		return plan[row].charAt(col);
	}

	private static void timber(KingdomCanvas c,int x,int z,Direction.Axis grain) {
		c.state(x,0,z,Blocks.STRIPPED_OAK_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS,grain));
	}

	private static void meadow(KingdomCanvas c,int x,int z,int hue,char mark,Direction.Axis grain) {
		if (mark=='@' || mark=='L') {
			c.put(x,0,z,Blocks.ROOTED_DIRT);
			var trunk=Blocks.OAK_LOG.defaultBlockState();
			c.state(x,1,z,mark=='@'?trunk:trunk.setValue(BlockStateProperties.AXIS,grain));
			c.put(x,2,z,mark=='@'?Blocks.AIR:Blocks.MOSS_CARPET);
			return;
		}
		Block plant=switch (mark) {
			case '~' -> Blocks.PALE_MOSS_CARPET;
			case 'f' -> Blocks.FERN;
			case 't' -> Blocks.TALL_GRASS;
			case 'p' -> Blocks.POPPY;
			case 'd' -> Blocks.DANDELION;
			case 'k' -> FLOWERS[hue];
			case 'g' -> Blocks.SHORT_GRASS;
			case '*' -> Blocks.AZALEA_LEAVES;
			default -> throw new IllegalArgumentException("Unknown meadow mark "+mark);
		};
		Block soil=mark=='~'?Blocks.PALE_MOSS_BLOCK:mark=='f' || mark=='*'?Blocks.MOSS_BLOCK:Blocks.GRASS_BLOCK;
		c.put(x,0,z,soil);
		c.put(x,1,z,plant);
		if (plant==Blocks.TALL_GRASS) c.state(x,2,z,plant.defaultBlockState()
				.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.UPPER));
	}

	// Work yards, the two benches and the envoy pitches have their own paving.
	private static boolean reserved(int x,int z,int a,int b) {
		return a>=31 && a<=35 && b>=9 && b<=18
				|| x>=4 && x<=17 && z>=-29 && z<=-23
				|| x>=5 && x<=12 && z<=-30
				|| x>=-14 && x<=-5 && z>=-34 && z<=-29
				|| x>=-10 && x<=-5 && z>=23
				|| x>=-30 && x<=-22 && z>=-16 && z<=-4
				|| x>=7 && x<=23 && z>=33
				|| z==-23 && (x==-5 || x==-14) || z==23 && (x==14 || x==-13)
				|| x==24 && z==-15 || x==-24 && z==14;
	}
}
