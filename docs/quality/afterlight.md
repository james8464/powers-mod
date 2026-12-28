# Afterlight field notes

These are original additions to POWERS. Fresh chunks show the rebuilt palaces, trading streets and glasswork. Keep an existing world for the mechanical changes. Use a new world to see all seven complete districts together. Crossing from a previously saved street into new terrain can leave a visible join.

## A short route through the changes

1. Start at the Rainbow Hub. Enter a coloured gate, follow the main street and take the eastern turn. Each workshop has a walkable staircase, a trade floor and a loft. Look for recessed doors, rain covers, lantern supports and a way for customers to collect goods. The palaces carry their kingdom's trade into the seating, overhead light and side rooms.
2. Bring a brush to the copper block just before a throne. Hold use for two seconds. After seven different rubbings, in any order, read *The Eighth Fare*. Ask Shadow about the next fare or a throne by name.
3. Take a spyglass in your main hand and a Light or Darkness crystal in the other. Compare an exposed creature, a hidden threat, a foe behind stone and a nonconsenting player. Try the same sequence with amethyst. Test the Light healing pulse with an injured pet and a damaged Light ward.
4. Switch the Orange Crystal to Creation. Choose a design and click a solid surface with enough room above it. Test all four directions, occupied plots, interrupted sight lines and both sword alignments. Listen for the foundations and the last high chime. Existing saves keep the stable plan identifiers.
5. At the First Vessel, watch the warning on the boss bar. Aim two Lightning Strikes at World Suture or three at Last Firmament before release. Allies can split the work. The ward must be down and the **primary** hit must reach the boss. Ask Shadow what the Vessel is casting.
6. Test a held laser around cover, slam into a wall with Overdrive, then dash past a shielded target and an ally. Test the same fight near protected terrain. Compare individual ward impacts with a barrage and check the sustained sound ends after release or changing worlds.

## Details to look for

| Kingdom | Walk from the palace to the workshop |
|---|---|
| Emberwatch | Follow the red runner under the stepped brick arch. Look over the railing in the watchtower and check the street forge. |
| Coppercross | Compare the kiln mouth and the amber roof. The work stands step back to leave a clear aisle. |
| Sunspire | Follow the choir gallery into the library. In the malt house, the quern and loading bench face the twin smokers. |
| Elderbough | In the reading pod, the branch holds a lantern over the seed drawers. Visit the glass roof above the apothecary. |
| Tidehaven | Sight along the compass inlay to the chart table. In the signal house look for the lodestone between the brass grilles. |
| Nightglass | Follow the floor inlay to the grinding wheel. Look through the glass cutter's coloured sample panels. |
| Irisfall | The western tower binds the books. The eastern one sews their jackets. Look for the different tools at the end of each woven runner. |

## What informed the design

The [Rainbow Quest playlist](https://www.youtube.com/playlist?list=PLy2VHMFFokKEiyjpcfoOpoHEmtwfCDl2J) was used for visual and story research. The review combines caption searches and selected playback. These links identify moments that informed individual design choices. No footage, dialogue, skins or music from the videos is bundled with these additions.

| Reference | Design choice |
|---|---|
| [Warm stone and threshold lighting](https://www.youtube.com/watch?v=dlrwaOh5pbY&t=517s), [deep windows](https://www.youtube.com/watch?v=39xn95S9kbc) and [an interior passage](https://www.youtube.com/watch?v=d1MHj8mzY8A) | Carry a restrained colour up the piers. Set light behind the windows. Vary the height and shape of the roof over each kind of work. |
| [Portal court at 2m 45s](https://www.youtube.com/watch?v=ltoWEqLZNOI&t=165s) | Keep the coloured openings clear. Frame them with climbing foliage and a different high window for each gate, from the forge lily to the Heartway oars. |
| [The mirror landscape](https://www.youtube.com/watch?v=bRMq5YYSjXg&t=3s) and [wooded streets](https://www.youtube.com/watch?v=76_pvTJ3xFk&t=315s) | Keep the Still Sea open. Frame inhabited streets with offset eaves, small clearings and a few sight lines up to the palace. |
| [A vine-covered approach](https://www.youtube.com/watch?v=4y1wdXcRF2Y&t=328s) and [a reading desk](https://www.youtube.com/watch?v=XphS9A3fZUE&t=429s) | Build entrances with a purpose, then furnish from the user's side of the counter. The Scriptorium has reading space below the shelves. |
| [Finding a moving adversary](https://www.youtube.com/watch?v=1k4JFPFMXU8&t=508s), [tracing an origin](https://www.youtube.com/watch?v=h-5tPMtNMTs&t=563s) and [a concealed threat](https://www.youtube.com/watch?v=CBQV3hnCLy0&t=317s) | Crystal sight is a private, deliberate observation. Darkness reveals threats and Light informs triage. Both respect cover and permission. |
| [The cost of holding a shield](https://www.youtube.com/watch?v=vbLGzGGQ4L8&t=781s) | Give the support player something useful to do while the front line still has full hearts. Surplus Light healing can mend a damaged shell. |
| [A broken landscape](https://www.youtube.com/watch?v=FYV-wyrR5fg&t=144s) and [lit fissures](https://www.youtube.com/watch?v=WXCqjZQhksM&t=652s) | The boss gives a warning the party can act on. Breaking a seal changes both the sound and the count before the terrain attack lands. |
| [Fragments](https://www.youtube.com/watch?v=sGwQDqICBrE&t=229s) and [trust](https://www.youtube.com/watch?v=UlvpgX9q7_M&t=427s) | Each throne gives the reader a different piece of the ferry's history. The collected testimony belongs to the player who found it. |

The [stone passage at 1m 35s](https://www.youtube.com/watch?v=NzXg5Bb6MqA&t=95s) and the [change of floor beside a threshold](https://www.youtube.com/watch?v=kLFA6e3aTPo&t=119s) are good tests of how much can be communicated at walking height. Check where the runner ends, which doors have room for two players and whether the light shows the next turn.

## Integration notes

See [movement and projectile tags](projectile-control.md), [combat pack](external-combat.md) and [Boss Rifts](boss-rifts.md). All extra mods are test inputs. They are not required for normal play.

## Reproduce the checks

Use Java 25, the repository's Python test dependencies and disposable worlds. The standard server task isolates cases. Some tests edit the same portal, exhaust a shared per-tick budget, advance ongoing spells or claim the world's only rank-ten seat. Running the whole inventory simultaneously changes what those tests measure.

```sh
./gradlew build -x runDeterministicGameTests
./gradlew runDeterministicGameTests
for case in ordered_innate_pairs_survive_disconnect durable_target_pairs_survive_disconnect all_innates_share_one_server_tick
do
    ./gradlew -PpowersConnectedProfile -PgameTestFilter="powers-gametest:connected_bot_profile_game_tests_${case}" runGameTest
done
./gradlew -PpowersConnectedProfile -PpowersProfilePopulation=300 -PpowersProfileTicks=6000 -PpowersProfileBurst=10 -PpowersProfileBeamTicks=50 -PpowersProfileSaturation=true runGameTest
```

The paired tests activate both powers on one tick and disconnect the caster. The first uses a normal Husk. The second gives the Husk 500 health and an extra block of headroom. Both use the normal dispatcher with testing mode enabled. A refused second action can be correct. For instance, a player inside a host loses control of the owner's abilities. The separate simultaneous case keeps 22 casters in play for 40 ticks before it checks cleanup.

### Results on 28 December 2026

| Check | Result |
|---|---|
| Gradle build with deterministic servers run separately | 2,370 Java tests and 293 Python tests passed, including source, resource and documentation checks |
| Registered server inventory | 569 POWERS cases and one vanilla bootstrap control each passed during development. These results span successive builds and isolated reruns. |
| Latest pair sweeps | 484 first actions in each arena. 444 follow-ups accepted against the normal target, 451 against the tougher target. All 22 powers succeeded as follow-ups. |
| Concurrent startup | All 22 innates fired on the same tick. The disconnect checks passed after 40 ticks. |
| [Optional combat stack](external-combat.md) | 13 tests passed, including the 384-shard barrage. See the [dedicated-server incompatibility](boss-rifts.md) before adding Boss Rifts. |

The second arena allowed Bash, Possession and Drain after both Ice and Thunderclap. The ordinary Husk could die on the first hit. The extra ceiling height also allowed Bash after Telekinesis. The tougher arena gave the same total in three runs of the final test build. The remaining 33 refusals included 22 casts from inside a possession, five repeated starts and six actions following Time Shift or Astral Projection. A cast accepted by the dispatcher proves admission only. This sweep does not evaluate every visual, hit and delayed consequence.

### Load and timing

Two local runs used 300 embedded player connections, alternating bursts of Lightning Strike, Energy Beam and Thunderclap. Each scheduled burst makes ten requests. Beam holds last 50 ticks. The fixture drains outbound packets, as a real connection would, and checks that active casts disappear on disconnect. Timing includes the server simulation. Remote connections, client frame rates and a crowded public world with other mods need separate measurement.

| Run | Requests | Accepted | At beam cap | Median tick | p95 | p99 | Ticks over 50 ms |
|---|---:|---:|---:|---:|---:|---:|---:|
| Ten minutes with concurrent work | 60,000 | 54,946 | 5,054 | 11.79 ms | 57.40 ms | 143.92 ms | 726 / 12,000 |
| Five minutes with other test clients and builds stopped | 30,000 | 27,472 | 2,528 | 10.53 ms | 20.17 ms | 31.65 ms | 18 / 6,000 |

Every rejection in both load runs was the concurrent beam limit. These are separate development builds on a shared machine. The timing difference cannot be attributed to a single optimization. The five-minute run preceded the final Energy Drain fix and last shop edits.

## Further ideas from the later episodes

These are proposals for a future playtest. The research combined searches of captions from 239 distinct episodes with selected playback. Some caption lines are unreliable. The timestamps below point to visual references.

| Scene | Prototype and playtest question |
|---|---|
| [Green landing, 3m 02s](https://www.youtube.com/watch?v=59XhPx_jnh4&t=182s) and [the violet reading table, 3m 01s](https://www.youtube.com/watch?v=ngW18lTJa2o&t=181s) | Add a dry berth beneath Elderbough and a return ledger among Irisfall's reading lamps. Put the same chipped oar on both pages. Can two visitors piece together where the ferryman went before they read the ending? |
| [The dark path, 1m 21s](https://www.youtube.com/watch?v=cjiR6x0Xtxk&t=81s) and [the blue line through a dark hall, 1m 40s](https://www.youtube.com/watch?v=t5YAlq8qxVo&t=100s) | Let a Darkness bearer inspect the last direction a hostile spell crossed their ward. Show the owner three fading footprints and play a footfall from the direction of the hit. Keep this to a witnessed attack, with no persistent tracking or hidden player names. Can a defender pick the correct doorway with the HUD off? |
| [Orange towers, 3m 25s](https://www.youtube.com/watch?v=Z1anaMLkTm8&t=205s) and [the building beside the water, 1m 01s](https://www.youtube.com/watch?v=UlvpgX9q7_M&t=61s) | Try an Orange Crystal sluice house with a working gate and a maintenance stair. Keep source water enclosed in the plan, preview both banks and reject an occupied or protected bank before placement. Can a party cross and use the mechanism from either end? |
| [Clock room, 1m 48s](https://www.youtube.com/watch?v=BFX-AwG3zCQ&t=108s) and [the broken street, 4m 45s](https://www.youtube.com/watch?v=SoX82wNRJG8&t=285s) | Give the First Vessel one optional siege phase. Strike a bell four times before a marked street collapses. Players could either break the cast with Lightning or shelter the evacuation with overlapping wards. Can someone who missed the boss bar still hear the danger, and can someone playing muted count the lit windows? |
| [Indigo passage, 3m 58s](https://www.youtube.com/watch?v=E11lTAFyK1I&t=238s) and [the flooded ruins, 7m 56s](https://www.youtube.com/watch?v=E11lTAFyK1I&t=476s) | Test a small Middleworld ruin where the reflection completes the missing half of a stair pattern. The same answer should be readable in the masonry on reduced graphics. Can the player solve the crossing without flight or a shader? |
