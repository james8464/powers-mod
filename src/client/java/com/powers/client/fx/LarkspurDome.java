package com.powers.client.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.powers.realm.LarkspurGuardhouse;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Arrays;

/** Amber glass around the three live cells. The server owns the shield and its charge. */
public final class LarkspurDome {
	private static final double X=946.5,Y=96,Z=-3512.5;
	private static final int R=56;
	private static final int[] GLASS={0xeab629,0xf5c332,0xe8ad19,0xf2be29,0xffdc56};

	private LarkspurDome() {}

	public static void submit(ClientLevel level,SubmitNodeCollector collector,Vec3 eye,double time,double scale) {
		double distance=eye.distanceToSqr(X,Y,Z);
		if (distance>=160*160 || !LarkspurGuardhouse.powered(level)) return;
		// Read the camera during extraction only. The immutable mesh has at most
		// 7*7 roof sections and 4*7*5 wall sections, so three words cover it.
		var frustum=Minecraft.getInstance().gameRenderer.mainCamera().getCullFrustum();
		long a=visible(frustum,0),b=visible(frustum,64),c=visible(frustum,128);
		if ((a|b|c)==0) return;
		float strength=(float)(Math.clamp((160-Math.sqrt(distance))/24,0.,1.)*(.45+.55*scale));
		int sweep=sweep(time,scale);
		collector.submitCustomGeometry(Mesh.IDENTITY,RenderTypes.debugQuads(),(pose,out)->{
			draw(out,eye,strength,sweep,0,a);
			draw(out,eye,strength,sweep,64,b);
			draw(out,eye,strength,sweep,128,c);
		});
	}

	static int sweep(double time,double scale) {
		return scale<.45 ? 0 : (int)(time%256);
	}

	private static long visible(Frustum camera,int start) {
		long mask=0;
		for (int i=start;i<Math.min(start+64,Mesh.SECTIONS.length);i++) {
			if (camera==null || camera.isVisible(Mesh.SECTIONS[i].bounds)) mask|=1L<<(i-start);
		}
		return mask;
	}

	private static void draw(VertexConsumer out,Vec3 eye,float strength,int sweep,int start,long mask) {
		float dx=(float)(X-eye.x),dy=(float)(Y-eye.y),dz=(float)(Z-eye.z);
		for (;mask!=0;mask&=mask-1) {
			var section=Mesh.SECTIONS[start+Long.numberOfTrailingZeros(mask)];
			for (var face:section.faces) face.draw(out,dx,dy,dz,strength,sweep);
		}
	}

	// debugQuads already draws both sides. A single winding keeps the glass transparent
	// from the battlements. Only isolated square panes catch the slowly moving light.
	record Face(float x,float y,float z,float endX,float endY,float endZ,int rgb,int low,int high,int phase) {
		void draw(VertexConsumer out,float dx,float dy,float dz,float strength,int sweep) {
			int light=phase<0 ? 0 : Math.max(0,42-Math.abs(((phase+sweep)&255)-128));
			int bottom=rgb | (int)((low+light)*strength)<<24;
			int top=rgb | (int)((high+light)*strength)<<24;
			// Pull the shell a few thousandths off coplanar masonry at the corners.
			float x0=dx+x*.99993f,y0=dy+y*.99993f,z0=dz+z*.99993f;
			float x1=dx+endX*.99993f,y1=dy+endY*.99993f,z1=dz+endZ*.99993f;
			boolean side=x==endX;
			out.addVertex(x0,y0,z0).setColor(bottom);
			out.addVertex(x1,y0,side?z1:z0).setColor(bottom);
			out.addVertex(x1,y1,z1).setColor(top);
			out.addVertex(x0,y1,side?z0:z1).setColor(top);
		}
	}

	record Section(AABB bounds,Face[] faces) {}

	static final class Mesh {
		private static final PoseStack IDENTITY=new PoseStack();
		static final Section[] SECTIONS=bake();

		private static Section[] bake() {
			var result=new ArrayList<Section>();
			int[] mask=new int[16*16];
			for (int face=0;face<5;face++) {
				for (int u=-R;u<R;u+=16) for (int v=face==4?-R:-16;v<R;v+=16) {
					for (int i=0;i<mask.length;i++) mask[i]=depth(face,u+(i&15),v+(i>>4));
					var faces=new ArrayList<Face>();
					AABB bounds=null;
					for (int i=0;i<mask.length;i++) {
						int key=mask[i];
						if (key==0) continue;
						int w=1,h=1;
						if (key>0) {
							while ((i&15)+w<16 && mask[i+w]==key) w++;
							rows: while (i+16*h<mask.length) {
								for (int j=0;j<w;j++) if (mask[i+16*h+j]!=key) break rows;
								h++;
							}
						}
						for (int row=0;row<h;row++) Arrays.fill(mask,i+16*row,i+16*row+w,0);
						var tile=panel(face,u+(i&15),v+(i>>4),w,h,key);
						faces.add(tile);
						var box=new AABB(X+tile.x,Y+tile.y,Z+tile.z,X+tile.endX,Y+tile.endY,Z+tile.endZ);
						bounds=bounds==null?box:bounds.minmax(box);
					}
					if (bounds!=null) result.add(new Section(bounds.inflate(.1),faces.toArray(Face[]::new)));
				}
			}
			return result.toArray(Section[]::new);
		}

		// Rasterise just the five exposed height fields. The wall continues vertically
		// for ten blocks below the equator. A negative key reserves a single glint.
		private static int depth(int face,int u,int v) {
			if (face!=4 && v< -10) return 0;
			double j=face==4 ? v : Math.max(0,v)+.5;
			double square=R*R-u*u-j*j;
			if (square<=0) return 0;
			int depth=1+(int)(Math.sqrt(square)+(face==4?.5:0));
			int hash=(u*81373 ^ v*357031 ^ face*43427);
			hash=(hash ^ hash>>>16)*0x7feb352d;
			return (hash&31)==0 ? -depth : depth;
		}

		private static Face panel(int face,int u,int v,int w,int h,int key) {
			int depth=Math.abs(key)-1;
			float fixed=(face%2==0?1:-1)*(depth+.5f);
			float x=face<2?fixed:u-.5f,y=face==4?depth:v,z=face==4?v-.5f:face<2?u-.5f:fixed;
			int base=(face==4?43:57)+(depth*13%11);
			int phase=-1,colour=GLASS[face];
			if (key<0) {
				base+=19;
				colour=0xffe690;
				phase=(int)(x*4+z*2+y*3)&255;
			}
			float endY=face==4?y:y+h;
			return new Face(x,y,z,face<2?x:x+w,endY,face==4?z+h:face<2?z+w:z,
					colour,base+rim(y),base+rim(endY),phase);
		}

		private static int rim(float y) {
			return Math.max(0,36-(int)Math.abs(y)*2);
		}
	}
}
