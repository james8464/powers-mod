# External combat tests

The optional combat profile runs a dedicated Fabric 26.4.1 server with the six content mods below, Cyclops Core, Puzzles Lib and Forge Config API Port. The [manifest](../../config/compatibility/combat.json) pins each file by version, size and SHA-256. The jars stay in a local cache. They are excluded from the POWERS distribution.

## Run

From the repository root with Java 25 and Python 3, use a dedicated cache and disposable GameTest world.

```sh
mkdir -p .compatibility-cache
python3 scripts/compatibility_harness.py fetch --manifest config/compatibility/combat.json --cache .compatibility-cache/26.4
./gradlew -PpowersCompatibilityGameTests -PpowersCompatibilityProfile=combat runCompatibilityGameTest
```

The thirteen [tests](../../src/gametest/java/com/powers/gametest/ExternalCombatGameTests.java) create Survival players through embedded server connections. Read the test count and failures in `build/compatibility-runs/combat-gametest/logs/latest.log`. Ordinary builds skip this profile.

| Mod | What the server checks |
| --- | --- |
| [SVM Powers 1.86.1](https://modrinth.com/datapack/svm-powers/version/tShHPbSo) | Acquire fire, smelt raw iron with fire, then cast POWERS frost on an Icebound Iceologer and retain the SVM power. Each of six SVM damage types must debit a ward exactly once. |
| [Everlasting Abilities 2.5.10-436 beta](https://modrinth.com/mod/everlasting-abilities/version/Sx9AMvtO) | Grant flight, toggle POWERS flight on and off, then verify the original grant remains. Acquire flight in midair and test removal via the public ability API. Check that both speed modifiers survive POWERS movement changes. |
| [Four Elemental Swords 2.10.4](https://modrinth.com/mod/four-elemental-swords/version/pLIpELDx) | Activate each sword behind a ward. Its own status effect must remain after the ward ends. |
| [Mutant Monsters 26.4.2](https://modrinth.com/mod/mutant-monsters/version/Q8YEp3WI) | Frost and beam must each damage a mutant zombie, skeleton and creeper. |
| [Icebound 1.0.1](https://modrinth.com/mod/icebound/version/nnNf5MLK) | Cast frost and beam on an Iceologer. Summon its overhead ice attack above protected and unprotected players. |
| [Icy Foes 1.0.1](https://modrinth.com/mod/icy-foes/version/sJ2uDgui) | Test Frost Emperor melee and shards, ward depletion, reflection, frost, beam damage and crystal sight. |

The volley test fires 128 shards per wave at four adjacent Survival players. After three waves each ward must hold exactly 20 of its original 500 integrity. Each player must retain 20 health and zero frozen ticks.

## Compatibility limits

Icy Foes applies freezing directly after its shard deals damage, even when the target blocked the hit. A field now intercepts the shard before that callback. The [ward_shards entity type tag](../../src/main/resources/data/powers/tags/entity_type/ward_shards.json) opts in only disposable five-damage projectiles. Leave utility items, healing shots and recoverable ammunition out of this tag.

SVM Powers logs five invalid resource paths for uppercase text notes in the projectile folder. Minecraft skips the notes and loads the tested functions.

[Boss Rifts 2.0.0](https://modrinth.com/mod/boss-rifts/version/kaO5jbRC) failed to start on a dedicated server. A separate run with only Fabric API and Boss Rifts reproduced the client-only `ItemQuads` class error. This profile excludes it.

The checks cover the named server behaviours. Client rendering, entire boss encounters, other releases and unrelated mod combinations remain unverified.


The profile also checks resistance to forced movement on the five external mobs. [Entity-type tags](projectile-control.md) let a modpack protect its own entities and projectiles. In the tested Everlasting Abilities beta the removal command left a flight grant in place. The removal test exercises its public API with change notifications enabled. The command remains a separate limitation.
