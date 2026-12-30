package com.powers.realm;

import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** Plan of the sundial's shadow in world space. Each arrow and its diamond fit within one block. */
public final class LampTrack {
	public static final int DURATION = 160;
	private LampTrack() {}

	public record Mark(double x, double z, double alongX, double alongZ, int hour) {
		public boolean arrow() { return hour < 0; }
	}

	public static List<Mark> lay(double x,double z,double endX,double endZ) {
		double dx=endX-x, dz=endZ-z, length=Math.hypot(dx,dz);
		if (!Double.isFinite(length) || length<.5) return List.of();
		double ux=dx/length, uz=dz/length;
		var marks=new ArrayList<Mark>(34);
		for (double d=2;d<Math.min(44,length-3);d+=2) {
			marks.add(new Mark(x+d*ux,z+d*uz,ux,uz,-1));
		}
		if (length<=44) {
			for (int i=0;i<12;i++) {
				double a=Math.TAU*i/12, vx=Math.sin(a), vz=-Math.cos(a);
				marks.add(new Mark(endX+2.55*vx,endZ+2.55*vz,vx,vz,i));
			}
			marks.add(new Mark(endX,endZ,ux,uz,12));
		}
		return List.copyOf(marks);
	}

	public static Vec3 point(Mark m,double forward,double left) {
		return new Vec3(m.x()+forward*m.alongX()+left*m.alongZ(),65.016,
				m.z()+forward*m.alongZ()-left*m.alongX());
	}
}
