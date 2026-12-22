package com.powers.client.fx.particle;

import com.powers.client.fx.FxAccessibility;
import com.powers.client.fx.SpellMotion;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SimpleAnimatedParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/** Lightweight full-bright particle shared by the eight authored shape sprites. */
public final class ArcaneParticle extends SimpleAnimatedParticle {
	private final boolean animate;
	private Orbit orbit;

	private record Orbit(double cx, double y, double cz, double xOffset, double zOffset) {}

	/** Bind a luminous sample to a stationary shell for one server update interval. */
	public void wardSample(double cx, double cz, int rgb, boolean idle, boolean glyph) {
		setColor(rgb);
		quadSize = glyph ? 0.097f : idle ? 0.043f : 0.066f;
		gravity = 0;
		lifetime = idle ? 15 : 12;
		if (idle && animate) orbit = new Orbit(cx, y, cz, x - cx, z - cz);
	}

	@Override
	public void tick() {
		super.tick();
		if (orbit == null || !isAlive()) return;
		double angle = age * 0.04;
		double c = Math.cos(angle), s = Math.sin(angle);
		setPos(orbit.cx + orbit.xOffset * c - orbit.zOffset * s, orbit.y,
				orbit.cz + orbit.xOffset * s + orbit.zOffset * c);
	}

	@Override
	public float getQuadSize(float partialTick) {
		float size = super.getQuadSize(partialTick);
		if (animate) size *= SpellMotion.size((age + partialTick) / lifetime);
		var camera = Minecraft.getInstance().gameRenderer.mainCamera().position();
		return SpellMotion.cameraSize(size, camera.distanceToSqr(
				Mth.lerp(partialTick, xo, x), Mth.lerp(partialTick, yo, y), Mth.lerp(partialTick, zo, z)));
	}

	private ArcaneParticle(ClientLevel level, double x, double y, double z,
			double velocityX, double velocityY, double velocityZ, SpriteSet sprites, float scale) {
		super(level, x, y, z, sprites, -0.006f);
		animate = !FxAccessibility.reducedMotion(Minecraft.getInstance());
		double speed = animate ? 1 : 0.25;
		this.xd = velocityX * speed;
		this.yd = velocityY * speed;
		this.zd = velocityZ * speed;
		this.quadSize *= scale;
		this.lifetime = animate ? 18 + random.nextInt(11) : 12 + random.nextInt(5);
		this.friction = 0.94f;
		this.hasPhysics = false;
		this.setSpriteFromAge(sprites);
	}

	/** Sprite-aware provider registered after the particle atlas is available. */
	public static final class Provider implements ParticleProvider<SimpleParticleType> {
		private final SpriteSet sprites;
		private final float scale;

		public Provider(SpriteSet sprites, float scale) {
			this.sprites = sprites;
			this.scale = scale;
		}

		@Override
		public Particle createParticle(SimpleParticleType options, ClientLevel level,
				double x, double y, double z, double velocityX, double velocityY,
				double velocityZ, RandomSource random) {
			return new ArcaneParticle(level, x, y, z, velocityX, velocityY, velocityZ, sprites, scale);
		}
	}
}
