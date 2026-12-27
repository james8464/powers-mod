package com.powers.client.fx;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.powers.fx.AstralSign;
import net.minecraft.world.phys.Vec3;

/** Grounded silhouettes. Each stroke has a folded, illuminated spine and a darker return face. */
final class RitualForeground {
	private final VertexConsumer out;
	private final Vec3 origin;
	private final int rim, core, shade;
	private final double radius, age, lift, polarity;
	private final boolean detail;
	private double x, z;

	RitualForeground(VertexConsumer out, Vec3 origin, int rim, int core, int shade, double radius,
			double age, boolean channel, boolean dark, boolean detail, boolean reduced) {
		this.out = out;
		this.origin = origin;
		this.rim = rim;
		this.core = core;
		this.shade = shade;
		this.radius = radius;
		this.age = reduced ? 18 : age;
		this.detail = detail;
		this.polarity = dark ? -1 : 1;
		this.lift = channel ? .28 : .24 + .76 * RitualSky.smooth(this.age / 18);
	}

	void draw(AstralSign sign) {
		switch (sign) {
			case SUN, DAWN -> petals(sign == AstralSign.DAWN);
			case SPROUT -> branches();
			case HEARTH, DOME, SEAL -> vault(sign);
			case EYE, HOURGLASS, STAR -> threads(sign);
			case UNBIND, BREACH, COMET -> shards(sign);
			case HOST, PHOENIX, HERALD -> pinions(sign);
			default -> throw new IllegalArgumentException("No ritual for " + sign);
		}
	}

	// Local axes are radial, vertical, tangent. Only the orientation changes between strokes.
	private void turn(double angle) {
		x = Math.cos(angle);
		z = Math.sin(angle);
	}

	private void vertex(double r, double h, double side, int color) {
		out.addVertex((float) (origin.x + x * r - z * side), (float) (origin.y + .08 + h),
				(float) (origin.z + z * r + x * side)).setColor(color);
	}

	private void facet(double a, double b, double c, double d, double e, double f, double width) {
		double r = a * .6 + d * .4;
		double y = b * .6 + e * .4;
		double s = c * .6 + f * .4;
		vertex(a,b,c,shade);
		vertex(r,y,s-width,rim);
		vertex(d,e,f,core);
		vertex(r+width*.5,y+.4*width,s,core);
		vertex(a,b,c,shade);
		vertex(r+width*.5,y+.4*width,s,core);
		vertex(d,e,f,core);
		vertex(r,y,s+width,shade);
	}

	private void petals(boolean dawn) {
		int count = dawn ? (detail ? 13 : 7) : (detail ? 7 : 4);
		for (int i = 0; i < count; i++) {
			turn(i * 2.39996 + .17);
			double opening = RitualSky.smooth((age - i * .63) / 14);
			double reach = radius * (.53 + opening * .66 + .15 * Math.cos(i * 4.7));
			double height = lift * (dawn ? 2.7 + .94 * x : .36 + .19 * Math.sin(i * 3.6));
			double curl = polarity * (.24 + .21 * opening);
			facet(.33 * radius,0,0, reach,height,curl,.31);
			facet(reach,height,curl, reach + .32,height + (dawn ? .78 : .24),-.13,.14);
			if (detail) facet(reach*.86,height*.4,curl,reach+.64,height*.45,curl*1.4,.093);
		}
	}

	private void branches() {
		int count = detail ? 7 : 4;
		for (int i = 0; i < count; i++) {
			turn(i * 2.39996);
			double a = radius * (.63 + .13 * Math.sin(i*4));
			double h = lift * (.62 + .26 * Math.cos(i*2.8));
			double v = polarity * (.22 + .12 * Math.sin(i*7));
			facet(.28,0,0,a,.28,v,.16);
			facet(a,.28,v,a+.43,h,v*2,.11);
			facet(a+.43,h,v*2,a+.21,h*1.72,-v,.08);
			for (int b = 0; b < (detail ? 4 : 2); b++) {
				double k = (b%2==0 ? 1 : -1) * polarity;
				double tip = h * (.76 + b * .23);
				double sway = .11 * Math.sin(.19*age + i + b);
				facet(a+.32,tip,v, a+.77,tip+.51,k*(.81+sway),.15);
				facet(a+.77,tip+.51,k*(.81+sway), a+1.08,tip+.88,k*.59,.106);
			}
		}
	}

	private void vault(AstralSign sign) {
		int count = sign == AstralSign.HEARTH ? 4 : sign == AstralSign.DOME ? 8 : 6;
		double half = radius * Math.tan(Math.PI / count);
		for (int i=0; i<count; i++) {
			turn((i+.5)*Math.TAU/count);
			double h = lift * (sign == AstralSign.SEAL ? 3.4 : 2.3);
			for (int side : SIDES) {
				double s = half * side;
				facet(radius,0,s,radius,h,s,.115);
				facet(radius,h,s,radius,h*1.35,s*.75,.16);
				facet(radius,h*1.35,s*.75,radius,h*1.66,0,.13);
				if (detail) facet(radius,h*1.66,0,.28,h*(sign == AstralSign.DOME ? 2.24 : 1.88),s*.09,.052);
			}
			facet(radius,h*1.31,0,radius,h*1.84,0,.145);
		}
	}

	private static final int[] SIDES = {-1,1};

	private void threads(AstralSign sign) {
		int n = sign == AstralSign.EYE ? (detail ? 4 : 2) : (detail ? 9 : 5);
		for (int i=0; i<n; i++) {
			turn(i * 2.39996 + .09 * polarity);
			double r = radius * (.77+.21*Math.sin(i*7.2));
			double h = (2.6 + .52 * Math.cos(i*2.6))*lift;
			if (sign == AstralSign.HOURGLASS) {
				facet(r,0,-.25,.67,h*.62,.1,.076);
				facet(.67,h*.62,.1,r,h*1.3,.43,.076);
				double t = (age*.034 + i*.39)%1;
				double a = .67 + Math.abs(2*t-1)*(r-.67);
				facet(a,h*1.28*(1-t),.1,a,h*1.28*(1-t)+.16,.1,.064);
			} else if (sign == AstralSign.STAR) {
				double w = i%3==0 ? .18 : .07;
				facet(.24,.14,0,r*1.51,.16,0,w);
				facet(r*1.51,.16,0,r*1.51,h*.72,0,w*.34);
				facet(r*1.51,h*.72-.25,0,r*1.51,h*.72+.25,0,w);
			} else {
				double blink = .24+.76*Math.abs(Math.cos(.095*age));
				facet(r,h,-.62,r,h+.29*blink,0,.07);
				facet(r,h+.29*blink,0,r,h,.62,.07);
				facet(r,h,.62,r,h-.29*blink,0,.07);
				facet(r,h-.29*blink,0,r,h,-.62,.07);
				facet(r,h-.23*blink,0,r,h+.23*blink,0,.092);
			}
		}
	}

	private void shards(AstralSign sign) {
		int count = sign == AstralSign.UNBIND ? (detail ? 8 : 4) : (detail ? 21 : 10);
		for (int i=0; i<count; i++) {
			double t = RitualSky.smooth((age - (i*13%11))/23);
			boolean inward = sign == AstralSign.COMET;
			turn(i*2.39996 + polarity*t*(inward ? 1.9 : .41));
			double r = radius * (.47+(inward ? 1-t : t)*(.88+.23*Math.sin(i*6.7)));
			double h = .26+(i*19%23)*.082 + (inward ? t*t*4 : Math.sin(t*Math.PI)*1.55);
			if (sign == AstralSign.UNBIND) h *= .47;
			double tilt = polarity * (.25+.4*Math.cos(i*7.7+age*.11));
			double len = sign == AstralSign.BREACH ? 1.42 : .67;
			facet(r,h,0,r+tilt,h+len,tilt,.16);
			if (detail) facet(r,h,0,r-.29,h-.24,tilt*.6,.09);
		}
	}

	private void pinions(AstralSign sign) {
		int n = sign == AstralSign.HOST ? 3 : sign == AstralSign.PHOENIX ? 1 : 2;
		for (int j=0; j<n; j++) {
			turn(.37+j*Math.TAU/n);
			double h = (.88+j*.61)*lift;
			double r = radius*.72;
			for (int side : SIDES) {
				double sweep = .52 + .36 * Math.sin(age*.19+j);
				facet(r,h,0,r-.18,h+1.34,side*.79,.18);
				for (int i=0; i<(detail ? 9 : 5); i++) {
					double f = i / (detail ? 8.0 : 4.0);
					double reach = (1.08-f*.61)*(sign == AstralSign.PHOENIX ? 2.7 : 1.5);
					facet(r-.18,h+1.34-.84*f,side*.72,r+polarity*f*.68,
							h+1.41+sweep*reach-f*1.88,side*(.7+reach),.143);
				}
			}
		}
	}
}
