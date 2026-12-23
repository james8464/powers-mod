# Creation and realm architecture

## Casting a workshop

Select Creativity Manifestation on the Orange Crystal. Crouch and use it while looking straight up to cycle the saved design. Aim at a floor block and cast normally to build. The default **Amber Atelier** keeps the existing `powers:orange_chamber` save key. Its three-block entrance faces back toward the caster, and the crafting table sits directly across from it. Look down to build around yourself. Leave a seven-by-seven space including the eaves, five blocks high.

The workshop uses 107 placements. Its central lamp hangs above two clear blocks of headroom. Corrupted casts give the building black stained glass and blackstone trim. The approved Plains and Desert shelter choices remain available. A blocked cell, protected site, unloaded chunk, overlapping living body or saturated occupancy query rejects placement before any writes. There is no terrain clearing.

## Exploring the realms

| Site | What to look for |
| --- | --- |
| Archive | Climb the stairs to the reading galleries. Look up through the ribbed lantern. |
| Labyrinth | Pass beneath the solar wheel or eclipse gate. Follow the north, east and south openings to the three levers. |
| Shrine | Walk between the flying buttresses to the reliquary beneath the vaulted glass. |
| Settlement | Four furnished guild houses surround the clock tower. Look for loft ladders, market awnings and the covered bridge. |
| Font | Follow the raised paths to the illuminated tiers. A faceted jewel hangs above the watercourse. |
| Herald court | Four gates frame the open arena. Look for stained-glass roses, box seats and ladders up to the galleries. |

Each alignment has six sites of at least 4,000 blocks. Construction advances by at most 128 blocks per active realm per tick. Saves record the original floor and next piece so a restart can resume construction. Completed sites keep their original blocks. Visit a fresh test world to compare the new builds.

Middleworld has three dedicated libraries. Look for the archive lantern, prismarine pagoda and the observatory’s meridian rings. The walkways meet beneath a reading well with an open shaft for the Archivist. Guardians leave the librarians alone. Once recorded as complete, the outpost and road stop rebuilding.

## Regression checks

Run `python3 -B -m unittest scripts.tests.test_generate_realm_structures` after regenerating assets with `python3 -B scripts/generate_realm_structures.py`. The tests compare the 413 packaged NBT pieces to the generator, check lid clearance and flood the labyrinth from its entrance to every lever. Each piece has at most 128 blocks. The global Middleworld edit budget remains 64 per pulse.

Java coverage includes `CreationChamberBlueprintTest`, `CreationBlueprintGameTests`, `BossCreationGameTests`, `RealmLandmarkBlueprintTest`, `RealmTemplateGameTests` and `MiddleworldLibraryTest`.

## Standalone monuments

Run `python3 -B scripts/export_monuments.py` to create `POWERS-Monuments.zip` for Java 26.4.1. Keep the ZIP intact and copy it into a test world’s datapacks folder. Run `/reload` and follow the placement commands in the enclosed `READ-ME.txt`. Choose empty, flat terrain because placement overwrites blocks. These vanilla copies omit quest behaviour and chest loot.
