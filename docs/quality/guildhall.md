# Guildhall playtest

Minecraft 26.4.1, Fabric, Java 25. Use a new world. Existing chunks retain their buildings.

## Walk the kingdoms

Start at the Rainbow Hub. Follow each colour through the gate. Turn back after crossing the clock road, explore both side rooms, then walk the shops to the palace. Check the profile of the roof from the outer wall and try the upper floors from inside.

| Capital | Clock crossing | Workshop detail |
| --- | --- | --- |
| Emberwatch | Paired watchtowers | Follow the ore rail under the crane |
| Coppercross | Silk awnings | Follow the thread from the loom to the drying frames |
| Sunspire | Sun arch | Compare the two pans of the weighing beam |
| Elderbough | Timber fans | Cross the mill bridge beside the wheel |
| Tidehaven | Harbour light | Follow the ropewalk to the sail loft |
| Nightglass | Hanging crescent | Find the optics bench under the dome |
| Irisfall | Swept eaves | Walk through the moon gate to the paper house |

### Authoring and checks

The [WorldEdit commands](guild-gates.worldedit.txt) are for an empty, disposable Creative staging world with WorldEdit 7.4.7 beta 01. Fly first. The commands edit seven volumes between X −24 and 468, Y 100 and 162, Z −9 and 9. Run each line as a player, waiting for each operation to finish. The projections use the full 49 × 63 × 19 selection. Save into an empty schematics directory. The shipped schematics have normalized palettes and omit editor metadata.

World generation places each shell, fits the dial, roof details, floors, furnishings and side rooms, and joins the roads. Players do not need WorldEdit. The palaces, workshops, walls and streets use block placements in the mod. The main avenues have assigned house sections. Smaller courts reuse floor plans and local materials. Major routes and foundations remain in place.

Automated geometry checks compare the seven gate silhouettes, test chunk boundaries and walkable clearances, and exercise 3,360 house configurations across footprint, height, colour, section and furnishing variants. These counts describe test cases, not distinct buildings.

## Combat and load

Run the optional profiles separately. Each run assumes a dedicated test server with no other players.

```sh
./gradlew runDeterministicGameTests
./gradlew -PpowersConnectedProfile -PgameTestFilter=powers-gametest:connected_bot_profile_game_tests_ordered_innate_pairs_survive_disconnect runGameTest
./gradlew -PpowersConnectedProfile -PgameTestFilter=powers-gametest:connected_bot_profile_game_tests_all_innates_share_one_server_tick runGameTest
./gradlew -PpowersConnectedProfile -PpowersProfilePopulation=300 -PpowersProfileTicks=400 -PpowersProfileBurst=10 -PpowersProfileBeamTicks=50 -PpowersProfileSaturation=true runGameTest
```

- All 556 regular GameTest IDs, including the vanilla sanity check, had a passing result during development. Shared batches interfered with world state. We reran 49 cases on separate servers and ran six registry reload cases in the writable Gradle fixture. This was a series of runs across builds. The first command above is the isolated reproduction path.
- One fresh embedded connection per ordered pair gave 484 first activations in each run. Repeats yielded 443–446 successful follow-ups. Target selection varied on three inputs after Time Shift or Fireball. Every innate succeeded in both positions. Possession blocked all 22 owner follow-ups. Other rejections include repeat actions and targets no longer in reach. The test checks activation, energy, motion and disconnect cleanup. It does not assert that each possible combat outcome is balanced.
- A second test fired all 22 powers from separate players in one tick. Living targets are acquired before area attacks. Time Freeze fires last, blocks a second owner and releases the clock before the fixture advances. The test keeps the players connected for 40 ticks, then checks cleanup. A separate regression holds the audio clock still for 65,568 events and checks the first resumed event for an ID collision.
- See [external combat](external-combat.md) for the pinned six-mod suite, the forcefield fix and the Boss Rifts startup failure.

### Embedded player profiles

The early 10, 50 and 100 player runs each attempted 300 actions. At 300 players, each run attempted 2,000 casts of lightning, beam and thunderclap in 400 ticks. The harness checks that a refused beam coincides with 64 active channels, and that disconnection clears owners, overrides, beams, magic cells and ray segments.

| Run order | Build | p95 ms per tick | Ticks over 50 ms | Accepted | Beam limit |
| --- | --- | ---: | ---: | ---: | ---: |
| 1 | Earlier | 28.37 | 5 | 1,843 | 157 |
| 2 | Revised | 37.38 | 8 | 1,842 | 158 |
| 3 | Revised | 28.19 | 4 | 1,843 | 157 |
| 4 | Earlier | 33.88 | 5 | 1,841 | 159 |

These interleaved samples followed initial runs of 82.98 and 37.35 ms on a shared development machine. The ranges overlap. They do not establish an overall speedup. The profiles measure short local combat bursts before the final frozen-clock fix. They exclude external network latency, remote client rendering and long-running public-server traffic.

### Final package check

The packaged client jar also ran the 300-player workload after the clock fix. It accepted 1,842 actions, limited 158 beams and left no players, overrides, beams, magic presences, cells or ray segments after disconnect. Over 400 ticks, median tick time was 8.77 ms, p95 was 19.05 ms and p99 was 41.78 ms. Three ticks exceeded 50 ms. This is a single additional sample.

The final Java suite passed 2,344 checks. The Python suite passed 289. The six-mod server passed all eleven compatibility checks. Temporal ownership, layered audio, Shadow and projectile timing passed again. The three boss clock tests need separate server runs because each acquires the same global clock. All three passed separately.
