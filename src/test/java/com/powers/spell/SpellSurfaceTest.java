package com.powers.spell;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SpellSurfaceTest {
	@Test
	void shallowRitualAimRechecksTheVisibleSurfaceInsteadOfTheBuriedCentre() {
		var eye = new Vec3(40.5, 102.62, 40.5);
		var floor = new BlockPos(40, 100, 43);
		var aim = new Vec3(40.5, 101, 43.97);
		var target = SpellTarget.surface(new BlockHitResult(aim, Direction.UP, floor, false));
		assertTrue(target.available());
		assertEquals(floor, target.blockPos());
		assertEquals(floor, BlockPos.containing(target.hitPoint()));
		assertTrue(target.hitPoint().distanceTo(aim) < 0.0001);
		assertTrue(eye.lerp(Vec3.atCenterOf(floor), 1.62 / 2.12).z < 43);
		assertTrue(eye.lerp(target.hitPoint(), 1.62 / (eye.y - target.hitPoint().y)).z > 43);
	}
}
