package com.powers.capture;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import net.minecraft.client.Minecraft;

import java.io.BufferedWriter;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * Standalone development-client recorder. Capture only the game's framebuffer, including its HUD.
 * Fenced GPU readbacks keep the render thread independent of the encoder and file system.
 */
public final class ReplayRecorder {
	private static final int FPS = 30;
	private static final int SLOTS = 5;
	private static final String FILE = System.getProperty("powers.video.output");
	private static final int START = Integer.getInteger("powers.video.startTick", 1);
	private static final int END = Integer.getInteger("powers.video.endTick", Integer.MAX_VALUE);
	private static ReplayRecorder active;
	private static Field ticks;
	private static boolean finished;

	private final int width;
	private final int height;
	private final ArrayBlockingQueue<byte[]> free = new ArrayBlockingQueue<>(SLOTS);
	private final ArrayBlockingQueue<Frame> ready = new ArrayBlockingQueue<>(SLOTS);
	private final ArrayDeque<GpuBuffer> buffers = new ArrayDeque<>();
	private long last = -1;
	private long startTime;
	private int pending;
	private volatile boolean done;
	private volatile boolean failed;
	private record Frame(byte[] pixels, int tick, long nanos, long index) {}

	public static void record(RenderTarget target) {
		if (FILE == null || finished) return;
		try {
			if (ticks == null) {
				if (Minecraft.getInstance().player == null) return;
				ticks = Class.forName("com.powers.client.acceptance.AcceptanceClientAgent")
						.getDeclaredField("connectedTicks");
				ticks.setAccessible(true);
			}
			int tick = ticks.getInt(null);
			if (active == null && tick >= START && tick < END) active = new ReplayRecorder(target);
			if (active == null) return;
			if (tick >= END || tick == 0 || active.failed) {
				stop();
				return;
			}
			active.capture(target, tick);
		} catch (ReflectiveOperationException | RuntimeException error) {
			error.printStackTrace();
			stop();
		}
	}

	private static void stop() {
		finished = true;
		if (active != null) {
			active.buffers.forEach(GpuBuffer::close);
			active.buffers.clear();
			active.done = true;
			active = null;
		}
	}

	private ReplayRecorder(RenderTarget target) {
		width = target.width;
		height = target.height;
		int size = Math.multiplyExact(width * height, 4);
		if (target.getColorTexture().getFormat().blockSize() != 4) {
			throw new IllegalStateException("Capture requires a four-byte RGBA render target");
		}
		for (int i = 0; i < SLOTS; i++) free.add(new byte[size]);
		Thread.ofPlatform().daemon(true).name("POWERS video encoder").start(this::encode);
		System.out.println("POWERS_VIDEO_START " + FILE + " " + width + "x" + height
				+ " epochMs=" + System.currentTimeMillis());
	}

	private void capture(RenderTarget target, int tick) {
		if (width != target.width || height != target.height) {
			throw new IllegalStateException("Recording stopped after a window resize");
		}
		long now = System.nanoTime();
		if (last < 0) startTime = now;
		long elapsed = now - startTime;
		long index = (elapsed * FPS + 500_000_000L) / 1_000_000_000L;
		if (index <= last || pending >= SLOTS) return;
		var pixels = free.poll();
		if (pixels == null) return;
		last = index;
		var gpu = RenderSystem.getDevice();
		var buffer = buffers.isEmpty() ? gpu.createBuffer(() -> "Replay readback",
				GpuBuffer.USAGE_MAP_READ | GpuBuffer.USAGE_COPY_DST, pixels.length) : buffers.remove();
		gpu.createCommandEncoder().copyTextureToBuffer(target.getColorTexture(), buffer, 0L, 0);
		pending++;
		RenderSystem.queueFencedTask(() -> {
			pending--;
			if (done || failed) {
				buffer.close();
				return;
			}
			try (var view = buffer.map(true, false)) {
				view.data().get(pixels);
				ready.add(new Frame(pixels, tick, elapsed, index));
			} catch (RuntimeException error) {
				failed = true;
				error.printStackTrace();
			} finally {
				buffers.add(buffer);
			}
		});
	}

	private void encode() {
		Process process = null;
		try {
			Path movie = Path.of(FILE).toAbsolutePath();
			Files.createDirectories(movie.getParent());
			process = new ProcessBuilder(System.getProperty("powers.video.ffmpeg", "ffmpeg"),
					"-nostdin", "-hide_banner", "-loglevel", "warning", "-n", "-f", "rawvideo",
					"-pixel_format", "rgba", "-video_size", width + "x" + height, "-framerate", String.valueOf(FPS),
					"-i", "pipe:0", "-an", "-vf", "vflip,pad=ceil(iw/2)*2:ceil(ih/2)*2",
					"-c:v", "libx264", "-pix_fmt", "yuv420p", "-threads", "3", "-preset", "veryfast",
					"-crf", "17", "-g", "60", "-movflags", "+faststart", movie.toString())
					.redirectError(ProcessBuilder.Redirect.INHERIT).start();
			long count = 0;
			long unique = 0;
			try (var pipe = process.getOutputStream();
					BufferedWriter timeline = Files.newBufferedWriter(Path.of(movie + ".csv"))) {
				timeline.write("frame,tick,nanos\n");
				Frame previous = null;
				while (!done || !ready.isEmpty()) {
					Frame frame = ready.poll(50, TimeUnit.MILLISECONDS);
					if (frame == null) continue;
					// Preserve real-time playback under render jitter. Cap catch-up during long pauses.
					long holds = previous == null ? 0 : Math.min(FPS * 10, frame.index - previous.index - 1);
					for (int i = 0; i < holds; i++) {
						pipe.write(previous.pixels);
						timeline.write(count++ + "," + previous.tick + "," + previous.nanos + "\n");
					}
					if (previous != null) free.add(previous.pixels);
					pipe.write(frame.pixels);
					timeline.write(count++ + "," + frame.tick + "," + frame.nanos + "\n");
					previous = frame;
					unique++;
				}
			}
			if (!process.waitFor(20, TimeUnit.SECONDS) || process.exitValue() != 0 || count == 0) {
				throw new IOException("FFmpeg did not finish a valid recording");
			}
			System.out.println("POWERS_VIDEO_DONE " + FILE + " frames=" + count + " unique=" + unique);
		} catch (IOException | InterruptedException | RuntimeException error) {
			failed = true;
			error.printStackTrace();
		} finally {
			if (process != null && process.isAlive()) process.destroyForcibly();
		}
	}
}
