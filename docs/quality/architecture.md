# Creation and realm architecture

## Casting a workshop

Select Creativity Manifestation on the Orange Crystal. Crouch and use it while looking straight up to cycle the saved design. Aim at a floor block and cast normally to build. The default **Amber Atelier** keeps the existing `powers:orange_chamber` save key. Its three-block entrance faces back toward the caster, and the crafting table sits directly across from it. Look down to build around yourself. Leave a seven-by-seven space including the eaves, five blocks high.

The workshop uses 107 placements. Its central lamp hangs above two clear blocks of headroom. Corrupted casts give the building black stained glass and blackstone trim. The approved Plains and Desert shelter choices remain available. A blocked cell, protected site, unloaded chunk, overlapping living body or saturated occupancy query rejects placement before any writes. There is no terrain clearing.

## Exploring the realms

| Site | What to look for |
| --- | --- |
| Archive | Follow the skylight through the reading hall. Book stacks flank two entrances. |
| Labyrinth | Follow the successive north, east and south gates. Three floor levers sit on illuminated tiles. |
| Shrine | Four raised terraces frame the central altar beneath a glass halo. |
| Settlement | Three gabled houses surround the bell and courtyard. Each has a workbench. |
| Font | Cross the hazard field along the four light paths to the concentric glass rings. |
| Herald court | Four lit gateways frame an open arena with stepped seating. The Herald arrives above the court floor. |

Both alignments use the same accessible floor plans. Dark sites have blackstone fins and pale lamps. Light sites have quartz caps and golden glass. Each site keeps its original ID, reward position and clue button. Completed sites in existing saves are left alone. Visit a fresh test world to compare all twelve.

Middleworld has three dedicated libraries. Look for stacked shelves at the archive, reading desks at the scriptorium and the broken meridian arch at the observatory. Each library has a clear arrival shaft for its Archivist. Once recorded as complete, the outpost and road stop rebuilding.

## Regression checks

Run `python3 -B -m unittest scripts.tests.test_generate_realm_structures` after regenerating assets with `python3 -B scripts/generate_realm_structures.py`. The tests compare the 116 packaged NBT pieces to the generator, check lid clearance and flood the labyrinth from its entrance to every lever. Each piece has at most 128 blocks. The global Middleworld edit budget remains 64 per pulse.

Java coverage includes `CreationChamberBlueprintTest`, `CreationBlueprintGameTests`, `BossCreationGameTests`, `RealmLandmarkBlueprintTest`, `RealmTemplateGameTests` and `MiddleworldLibraryTest`.
