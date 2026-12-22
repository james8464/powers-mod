package com.powers.item;

import com.powers.item.artifact.ArtifactActionCatalogue;
import com.powers.item.artifact.ArtifactAlignment;
import com.powers.power.Ability;
import net.minecraft.resources.Identifier;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ArtifactToggleIndexTest {
	@Test
	void eachAlignmentPreservesLiveToggleKeysAndExecutionOrder() {
		for (var alignment : ArtifactAlignment.values()) {
			var actions = ArtifactActionCatalogue.forAlignment(alignment).stream()
					.map(definition -> new ArtifactWeaponManager.Action(definition,
							new Ability(Identifier.parse("powers:" + definition.abilityId()), null, 0, false) {
								@Override public boolean isToggle() {
									return List.of("flight", "double_health").contains(definition.abilityId());
								}
							})).toList();
			var toggles = ArtifactWeaponManager.indexToggles(actions);
			var prefix = "artifact/" + alignment.serializedName() + "/innate/";
			assertEquals(List.of(prefix + "flight", prefix + "double_health"),
					toggles.stream().map(ArtifactWeaponManager.Toggle::key).toList());
			assertSame(actions.stream().filter(a -> a.ability().isToggle()).findFirst().orElseThrow().ability(),
					toggles.getFirst().ability());
			assertThrows(UnsupportedOperationException.class, toggles::clear);
		}
	}
}
