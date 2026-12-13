package com.powers.gametest.mixin;

import com.google.common.collect.ImmutableList;
import com.powers.gametest.FixtureBoundary;
import net.minecraft.gametest.framework.GameTestBatch;
import net.minecraft.gametest.framework.GameTestRunner;
import net.minecraft.gametest.framework.GameTestServer;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/** Keep the original test infos, environment, order and assertions in one dedicated test world. */
@Mixin(GameTestRunner.class)
abstract class GameTestRunnerMixin {
	@Shadow @Final private MinecraftServer server;
	@Shadow private ImmutableList<GameTestBatch> batches;

	@Inject(method = "start", at = @At("HEAD"))
	private void powers$separateFixtures(CallbackInfo ci) {
		if (!(server instanceof GameTestServer) || batches.size() < 2) return;
		var split = ImmutableList.<GameTestBatch>builder();
		int index = 0;
		for (var batch : batches) {
			for (var info : batch.gameTestInfos()) {
				split.add(new GameTestBatch(index++, List.of(info), batch.environment(), batch.dimension()));
			}
		}
		batches = split.build();
		((GameTestRunner) (Object) this).addListener(new FixtureBoundary(server));
	}
}
