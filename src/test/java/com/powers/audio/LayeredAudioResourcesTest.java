package com.powers.audio;

import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LayeredAudioResourcesTest {
	@Test
	void positionalSourcesReachListenersAcrossTheEntireServerDeliveryRadius() throws Exception {
		var file = Path.of("src/main/resources/assets/powers/sounds.json");
		var events = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
		for (var cue : LayeredAudioCue.values()) {
			for (var layer : LayeredAudioLayer.values()) {
				for (boolean comfort : new boolean[]{false, true}) {
					String key = cue.eventPath(layer, comfort);
					var entry = events.getAsJsonObject(key).getAsJsonArray("sounds").get(0).getAsJsonObject();
					assertEquals((int) (cue.profile().maximumRadius() * 1.25),
							entry.get("attenuation_distance").getAsInt(), key);
				}
			}
		}
	}

	@Test
	void everyCueAndDistanceLayerProducesItsExactNamespacedEventPath() {
		for (LayeredAudioCue cue : LayeredAudioCue.values()) {
			for (LayeredAudioLayer layer : LayeredAudioLayer.values()) {
				assertEquals(cue.semanticName() + "." + layer.serializedName(),
						cue.eventPath(layer, false));
			}
		}
	}

	@Test
	void onlyCelestialComfortModeProducesDedicatedReducedPaths() {
		for (LayeredAudioLayer layer : LayeredAudioLayer.values()) {
			assertEquals("celestial_ring.reduced." + layer.serializedName(),
					LayeredAudioCue.CELESTIAL_RING.eventPath(layer, true));
			assertEquals("rune_hum." + layer.serializedName(),
					LayeredAudioCue.RUNE_HUM.eventPath(layer, true));
		}
	}
}
