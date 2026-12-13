package com.powers.quality;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Proves the checked-in launcher can find Java 25 without machine-specific setup. */
class LauncherContractTest {
	private static final Path LAUNCHER = Path.of("test.sh");

	@Test
	void explicitJavaHomeWorksFromOutsideTheRepository() throws Exception {
		Path project = Path.of(System.getProperty("user.dir"));
		ProcessBuilder builder = new ProcessBuilder(project.resolve(LAUNCHER).toString(), "doctor")
				.directory(project.getParent().toFile()).redirectErrorStream(true);
		builder.environment().put("POWERS_JAVA_HOME", System.getProperty("java.home"));
		// The JVM prints a notice before its version when headless CI options are set.
		builder.environment().put("JAVA_TOOL_OPTIONS", "-Djava.awt.headless=true");
		Process process = builder.start();
		assertTrue(process.waitFor(15, TimeUnit.SECONDS), "launcher doctor timed out");
		String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
		assertEquals(0, process.exitValue(), output);
		assertTrue(output.contains("Java 25"), output);
		assertTrue(output.contains(project.toString()), output);
	}

	@Test
	void launcherExposesEverySupportedVerificationMode() throws IOException {
		String source = Files.readString(Path.of(System.getProperty("user.dir")).resolve(LAUNCHER));
		for (String mode : java.util.List.of("client", "server", "check", "gametest", "soak", "doctor")) {
			assertTrue(source.contains(mode + ")"), () -> "missing launcher mode: " + mode);
		}
		assertTrue(source.contains("POWERS_JAVA_HOME"), "explicit Java override is missing");
		assertFalse(source.contains("JAVA_HOME:-/opt/homebrew"),
				"launcher still depends on one Homebrew installation");
	}

	@Test
	void gameTestTaskSeedsItsOwnRuntimeFiles() throws IOException {
		String build = Files.readString(Path.of(System.getProperty("user.dir")).resolve("build.gradle"));
		assertTrue(build.contains("tasks.named(\"runGameTest\")"),
				"runGameTest does not configure its isolated working directory");
		assertTrue(build.contains("server.properties") && build.contains("eula.txt"),
				"GameTest runtime files are not seeded before server bootstrap");
	}

	@Test
	void compatibilityGameTestOwnsVerifiedIsolatedRuntime() throws IOException {
		String build = Files.readString(Path.of(System.getProperty("user.dir")).resolve("build.gradle"));
		assertTrue(build.contains("tasks.register(\"prepareCompatibilityGameTest\", Exec)"),
				"compatibility GameTests do not own an artifact-staging task");
		assertTrue(build.contains("tasks.register(\"runCompatibilityGameTest\")"),
				"compatibility GameTests do not expose an owned launch task");
		assertTrue(build.contains("compatibility-runs/complete-gametest"),
				"compatibility GameTests are not isolated from ordinary runGameTest");
		String prepare = build.substring(build.indexOf("tasks.register(\"prepareCompatibilityGameTest\""),
				build.indexOf("tasks.register(\"runCompatibilityGameTest\""));
		assertTrue(prepare.contains("\"--allowed-root\", compatibilityGameTestRoot")
				&& prepare.contains("\"--profile\", compatibilityProfile.get(), \"--side\", \"server\"")
				&& prepare.contains("\"--manifest\", compatibilityManifest")
				&& build.contains("gradleProperty(\"powersCompatibilityProfile\").orElse(\"available\")")
				&& build.contains("config/compatibility/26.4.json"),
				"compatibility GameTests must stage the selected pinned server profile inside the isolated root");
		assertTrue(build.contains("if (!compatibilityGameTestsEnabled)"),
				"ordinary runGameTest does not keep its mods directory unpolluted");
	}

	@Test
	void dedicatedServerTaskSeedsItsOwnRuntimeFiles() throws IOException {
		String build = Files.readString(Path.of(System.getProperty("user.dir")).resolve("build.gradle"));
		int runServer = build.indexOf("tasks.named(\"runServer\")");
		assertTrue(runServer >= 0, "runServer task is not configured");
		String taskBody = build.substring(runServer, Math.min(build.length(), runServer + 700));
		assertTrue(taskBody.contains("server.properties") && taskBody.contains("eula.txt"),
				"Dedicated server runtime files are not seeded before bootstrap");
	}
}
