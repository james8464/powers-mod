# POWERS

POWERS is a server-authoritative Fabric mod for Minecraft Java Edition 26.4.1. It adds 22 innate powers, 16 Astrolabe rites, two branching rank mazes, 12 practical grimoire spells, ten usable crystals, Light/Dark mindscapes, three bosses, living Darkness and Pure Light, mythic artifacts, an Arcane Crucible, player-like test entities, and a conversational combat companion called Shadow.

Its atmosphere is inspired by FavreMySabre's *The Rainbow Quest*, ancient ritual magic, and supernatural horror. It is an independent fan project and is not affiliated with those creators or franchises.

This branch targets Minecraft 26.4.1. The 26.2 build remains on the finalise-stages branch. Keep separate mod folders for each version and back up your world before upgrading. Exact per-item, per-level, per-action, and per-interaction appendices are linked throughout; proposed work is kept separately in [the improvement backlog](docs/planning/IMPROVEMENT_BACKLOG.md).

## Bellwake and the missing name

The sky over Bellwake fell low enough to scrape the weathervane. By morning the town had gone and twenty-three stars had appeared. Mara recorded twenty-two names.

Use an innate power to see its constellation in first person. The first successful use adds a memory to your private journal. Hover over its Bellwake message to read it or click to open the full page. A kite, a ladder and a ferryman’s lantern each have a witness. Fireballs and lightning keep their familiar attacks.

- Open `/powers bellwake` for your progress. Pages 1–6 compare matching landmarks in the Light and Dark realms. For example, `/powers bellwake 4` shows the settlement. Missing entries give coordinates.
- Pages 7–10 collect the twenty-three stories. You can finish the mystery with any one innate power. Your existing realm discoveries count.
- Ask your companion “Shadow, tell me about Bellwake” and follow up with “go on” or “where is Iven?” His testimony is private. The story works without a model.
- Once all twelve memories are yours, read the journal before choosing how to answer. The first successful innate cast with a bell in your off hand in Middleworld records a permanent answer. You keep the bell. Listen during the First Vessel’s last phase and stay nearby until the fight ends.

### Read the ruins

The Unseen erased whole towns. At the Sunken Orrery the first bearer split daylight through seven crystals and cut their own shadow free. It remembered enough of a lost town to bring it back. Then the shadow started copying the living into one another.

Start with `/powers bellwake journey`. In each realm follow the avenue north from X 280, Z 8 to the compass rose at X 280, Y 65, Z -264. Walk onto it to begin. Use `/powers bellwake read` there to reopen the inscription. Bring paper, a torch and a bell. Use a fresh save if those chunks have already generated.

1. Examine the Sunken Orrery in Light and the House of Unwritten Names in Darkness in either order. Follow three clues in each district and return to the compass rose to choose. Each choice is permanent for your player. Each immediate gift lasts two minutes.
2. Collect the twelve landmark memories and travel to the Last Ferry in Middleworld. The clock changes the order of the clues. Decide whether the last ship should sail.
3. The clock and registry respond during the First Vessel’s Last Covenant. Stay within 128 blocks at victory and return to the Last Ferry to read the ending.

The campaign uses inscriptions throughout. Existing decisions carry over. Old campaign projections disappear when loaded. You can share the same streets with players who chose differently.

Read `/powers bellwake` with a crystal in either hand to inspect its history. Use an innate ability while infected to uncover a second account of its origin. The entry stays on pages 7–10 after cleansing. Ask Shadow “Who created the Darkness?” and follow with “Go on” twice.

## Requirements and launch

| Requirement | Version |
| --- | --- |
| Minecraft Java Edition | 26.4.1 |
| Fabric Loader | 0.20.1 or newer |
| Fabric API | 0.170.0+26.4.1 or newer |
| Java | 25 |
| Installation | Server and every connecting client |

### Testing this branch

For the optional compatibility run, fetch the four available Fabric builds into the isolated cache.

```bash
python3 -B scripts/compatibility_harness.py fetch --manifest config/compatibility/26.4.json --cache .compatibility-cache/26.4 --allowed-root .
./gradlew verifyCompatibilityArtifacts
./gradlew runCompatibilityGameTest -PgameTestFilter=powers-gametest:powers_game_tests_operator_testing_tree_exposes_coverage_and_arena_controls
```

The archived 26.4 server profile includes Lithium 0.27.0, Simple Voice Chat 2.6.28 beta and ClaimMod 1.1.0. Sodium 0.9.4 runs on the client. Inventory Extended has no pinned 26.4 build. The five-mod release check still requires the complete profile and will remain blocked until a compatible build passes the extra-slot tests. The older NET-011 manifest applies only to 26.2.

### Development commands

Run these commands from the repository root.

```bash
./test.sh client     # launch a development client
./test.sh server     # launch a development dedicated server
./test.sh check      # clean build, unit tests, audits, and resource validation
```

## Integration API

Server-side extensions may implement `com.powers.api.v1.PowersExtension` and expose it through the
Fabric entrypoint key `powers:v1`. API version `1.0` registers semantic actions into the canonical
collision catalogue, fixed physical presences into the live spatial runtime, unanimous fail-closed
protection services, authoritative cast contexts, and server lifecycle hooks. Registration is
deterministic and closes before `SERVER_STARTED`; all mutation is server-thread-only and every
extension registration is removed at server stop. Physical presences require one-shot live-player
cast authority and pass range, lifetime, safe-zone, protection, collision, energy, cooldown, and work
budgets before commit. See [API v1 integration](docs/development/integration-api-v1.md)
and the independently compiled `src/exampleExtension` compatibility mod.

## First awakening and controls

Each persistent player receives three distinct allegiance-compatible innate powers on first join and one non-duplicating vanilla written guide, **POWERS: First Awakening**. A full inventory drops the guide safely at the player instead of losing it.

| Input | Action |
| --- | --- |
| `V`, `X`, `C` | Cast the three innate slots; all keys are rebindable. |
| Crouch + power key | Open that power's selector when it has modes. |
| `B` | Open the alignment-specific Rank Maze. |
| `G` | Manifest or interact with an available Shadow. |
| Right-click artifact | Cast its selected invocation. |
| H / J | Choose an Astrolabe rite / cast or follow up. |
| Crouch-right-click artifact | Open the non-pausing eight-slot combat wheel. |
| Crouch-scroll artifact | Cycle favourites without opening a screen. |
| Crouch-use grimoire/crystal | Change the selected spell or supported crystal mode. |

The HUD places three rune medallions at the right edge and ten separate nine-pixel energy symbols directly above and aligned to vanilla hunger. Full, half, and empty symbols have normal, Darkness, amethyst-poisoned, and projected-body palettes. Vanilla extra hearts, armour, air, mount health, hunger, and GUI scale move the row rather than overlap it.

## The Astrolabe

Open the Astrolabe with H or hold Pick Block. Click an item or use the arrow keys and Enter. Tap J to cast and tap again for a free follow-up. Hold J for Hour Tide, Red Grip or Ember Eyes and release to finish. You can also assign individual keys under Controls. Either rank path unlocks rites. Use /powers rite for a list, /powers rite horizon to cast by name or /powers testing on for unrestricted testing.

| Rite | Command suffix | Rank | Energy | Recovery | Use |
| --- | --- | --- | --- | --- | --- |
| Hour Tide | quickening | 5 | 35 | 35s | Accelerate a full day into 12s. Release or recast to stop early. |
| Last Thread | rewind | 7 | 60 | 90s | Set a 60s anchor. Recast or take lethal damage to return in the same world. Nearby surviving mobs can return with you. Inventory and XP stay current. Void and /kill bypass the anchor. |
| Worldweave | rewrite | 6 | 55 | 45s | Create a Cherry Grove or, in Darkness, a Pale Garden. Sneak on cast for Snowy Plains or Desert respectively. Recast within 60s with the area loaded to undo. |
| Stillstride | stillstride | 5 | 36 | 25s | Run at high speed for 10s as nearby mobs and hostile projectiles slow almost to a stop. Other players stay mobile. Recast to end. |
| Stormheart | stormheart | 7 | 64 | 40s | Fly for 15s as lightning forks around you. Aim and recast to dive or sneak and recast to land. |
| Red Grip | grip | 2 | 24 | 8s | Hold on a mob, aim to move it and scroll to adjust distance. Left click to crush, right click to rend or release to throw. With tap casting, sneak or sprint on recast to crush or rend. |
| Ember Eyes | gaze | 3 | 28 | 10s | Sweep twin beams through enemies, logs and leaves. Release or recast to stop. |
| Unbinding | sunder | 4 | 40 | 18s | Turn a creature to drifting ash on a lethal hit. Sneak to sweep a group. |
| Hollow Print | effigy | 6 | 48 | 24s | Aim through an ordinary mob at a wall within 8 blocks behind it. A killing flash leaves its silhouette for 17s. Without a wall, look down at the ground behind its feet. Sneak to mark a group. |
| Event Horizon | horizon | 7 | 65 | 42s | Open a growing singularity. Aim repeated casts of Lightning Strike at the core to collapse it. Recasting cannot close it. |
| Sundering | sundering | 6 | 54 | 36s | Disrupt grounded foes and interrupt a drawn bow or raised shield. Crouch to send the shock without splitting the ground. Cast again to stop it. |
| Reclamation | reclaim | 4 | 32 | 16s | Mend recent magical damage to nearby soil and stone. Leave the hole clear of players and buildings. |
| Tremorsense | tremor | 2 | 12 | 6s | Stand on solid ground. Follow the sparks toward grounded monsters. A low click means the nearest is below you. |
| Magnetism | lodestone | 3 | 28 | 18s | Aim at a lodestone. For 16 seconds it turns flying arrows toward itself. Solid cover blocks attraction. |
| Last Sanctuary | refuge | 5 | 48 | 30s | Aim at a bell. For a minute it spends stored power to protect villagers and repair nearby matching wards. Charge it with Lightning Strike. |
| Great Silence | silence | 8 | 62 | 45s | Aim at an amethyst block from outside its natural range. For 20 seconds it suppresses exposed opponents. Break the block to end it. |

Use a spare world. Worldweave edits real biome data and persists unless reversed. Ember Eyes can cut wood in buildings. Red Grip, Ember Eyes and Stormheart replace each other. Event Horizon removes real blocks. It pulls the caster from the first stage, even in Creative with testing enabled. Other Survival players must allow forced movement. On a default PvP server use /powers consent teleport allow to opt in and /powers consent teleport deny to withdraw. A raised forcefield shields its wearer. The pull grows from 22 to 32 blocks as the core reaches a 10-block radius. A rank 10 caster reaches stages II, III and IV at 10, 25 and 45 seconds. Only the player power Lightning Strike counts. At rank 10 it takes 12, 24, 48 or 96 direct hits respectively. Stormheart and weather do nothing. Allies can contribute together. Resistance rises with each stage and keeps previous hits. Aim at the core, clear of walls. The spell sleeps when its caster leaves or the focus unloads. Growth and strike progress survive restarts. Operators can inspect /powers horizon list and use /powers horizon clear <cast-id> for emergencies.

Inspired by the mechanics of [Hand of God by ONIKOOX](https://www.curseforge.com/minecraft/mc-mods/hand-of-god) and its [gallery](https://www.curseforge.com/minecraft/mc-mods/hand-of-god/gallery). POWERS uses its own code, artwork, effects and progression.

### Using physical spell anchors

Focused rites require the same rank as their Astrolabe versions and use the book’s energy and cooldown. Keep a bell in your off hand and aim Hearth Sanctuary at a placed bell for Last Sanctuary. Aim Dimensional Anchor at a lodestone with a compass, or at amethyst with an echo shard. Keep the same focus and aim throughout the channel. Use Verdant Tending with moss in your off hand for Reclamation.

One travelling fault or bound block per player. Use its Astrolabe rite again to release it. Breaking the anchor, leaving its dimension or moving over 64 blocks away also ends it. Lightning Strike charges a bell by 24 points. Two to five hits break a magnetic or silence field. A broken field leaves the block intact.

Reclamation travels outwards from the caster and fills each column from the bottom up. New blocks and living creatures in its path are left alone. It remembers up to 8,192 recent cells per dimension for two minutes in the current session. It can mend Sundering, combat craters, beam scars and lifted natural blocks. It cannot rebuild entire Heavenfall craters, containers or ore veins. Datapacks can customise the powers:restorable_earth block tag.

### Working together

Crouch when starting your innate Energy Beam to mend a matching forcefield. Release crouch or look away safely. A crouching recipient opts out. Standing casts still burn through wards. Use Ice Manipulation before Thunderclap to shatter frost for 25% extra damage.

To give energy, both players crouch within 12 blocks. The recipient holds redstone dust. Aim Energy Drain at them and keep the signal for half a second. Releasing the signal cancels the gift. A failed gift cannot become an attack.

At rank 8 or higher, equip Lightning Strike and crouch within eight blocks of a visible lightning rod holding a copper ingot. A real storm strike gives the nearest eligible player 16, 20 or 24 energy, once a minute. Player bolts cannot charge the rod this way.

### Taking or losing Darkness

An infected guide can bring an uninfected guest through the Dark Crystal. Spend three Minecraft days there to become infected, or leave with `/powers return` to clear your exposure. Only time spent alive and present counts. A forced logout pauses the timer.

At ranks 8–10, choose **Darkness Infusion** on the Shadow Sword or **Purification** on the Heavenly Partisan. Click 30 times at a still player within 24 blocks. A step, a grounded bolt or a four-second lapse can break the rite. Shadow can stop Purification through a carried Shadow Sword at Darkness ranks 8–10. Without the blade, he warns his owner to move. See [the field guide](docs/gameplay/field-guide.md#infection-and-purification) for counterplay and the two paths’ progression.

### Following the infection

Darkness advances faster under cover. Light favours open sky. Place a powered amethyst ward to protect a boundary, break a branch close to its source, then watch for the disconnected growth to retreat. Use Purification Circle with blood dust or a dark runestone to restore ground taken by Darkness. Old realm matter and placed blocks remain.

Bring a brush to the Bellwake sites in each realm. Look for metal at ground level near (212, 64, -264), (348, 64, -264) and (280, 64, -332). Brush each plate for about a second and a half. Each set of three reveals a different account of the crossing.

Try telling Shadow “go to camp then scan for danger and guard there”, “track Finch and tell me when they move”, “report in” or “end your watch”. Guard duty lasts up to five minutes. Tracking requires consent and lasts up to 90 seconds. Shadow stops a sequence when travel fails.

## Authoritative casting rules

Every cast resolves its applicable targeting, protection, amethyst, safe-zone, realm, and workload policy before committing energy and cooldown. Ordinary hostile actions retain their consent and collision rules. Authored travel routes are the deliberate exception: they automatically carry a bounded nearby living cohort without consent, and entered coordinates are used exactly without searching for a collision-free or hazard-free landing. A rejected activation refunds its offered cost and leaves no magic residue.

| Cast source | Rank scaling |
| --- | --- |
| `INNATE` | Uses the caster's 0–10 rank profile and selected rank nodes. |
| `SPELL` | Uses fixed grimoire values. A focused Hearth Sanctuary gift borrows the caster’s Forcefield capacity. |
| `CRYSTAL` | Uses fixed crystal values; never inherits innate rank. |
| `ARTIFACT` | Uses only explicit artifact/apotheosis modifiers. |

Terrain effects are authored, capped transformations rather than unbounded vanilla explosions. They obey configuration, protected blocks, block entities, world borders, safe zones, and the `#powers:living_force_immune`/related tags unless a feature explicitly documents its catastrophic policy.

Energy Beam, Breezy Bash, Thunderclap, Ice Manipulation, and charged Fireballs also leave short-lived
presentation-only surface scars. Their five motifs adapt to stone, earth, wood, metal, sand, or cold
supports; they never replace blocks, load chunks, persist world state, create collision, or alter loot.

## Innate powers

[Field guide to power clashes and the First Vessel](docs/gameplay/reading-the-battle.md)

Random assignment guarantees one allegiance-exclusive option and never duplicates a slot. Radiant characters may uniquely receive Starfall and Plant & Healing Acceleration; Darkness characters may uniquely receive Void Beam and Energy Drain. Alignment changes preserve compatible powers and deterministically migrate forbidden or retired slots. Merely owning a power grants no passive potion effects or ambient particle cloud.

| Power | Implemented behavior |
| --- | --- |
| Size Morphing | Selectable player scale from `0.25×`–`2×` initially; `2.5×` at rank 4, `0.125×` at rank 6, `3×` at rank 7, and `4×` at rank 10. The server previews the current body and 1.5-block doorway path, uses a smaller collision-safe form while constrained, and restores the selected form in clear space. One-block passages use a volume-safe crawl pose; mounted activation is explicitly rejected and mounting ends an active morph without dismounting. Applied scale, capped block/entity reach, rank-adjusted upkeep, and cubic-mass knockback resistance stay server-owned and are shown beside the active HUD slot. |
| Teleport | Server-advertised dimension/coordinate or unique named-player/mob targeting with asynchronous destination tickets and a vulnerable five-second origin/destination storm. Entered coordinates are honoured exactly, even inside blocks, fluids, or hazardous terrain, while finite coordinates, world bounds, protections, anchors, and realm confinement remain authoritative. The caster automatically carries up to 15 living players, mobs, or a nearby Shadow within two blocks, preserving offsets and asking no consent. Middleworld is not an ordinary target. |
| Flight | Activate Flight in Survival. Double-tap jump to start or stop flying. Jump rises, crouch descends and sprint accelerates. Turning the power off releases the flight permission it granted. |
| Starfall | A finite warned Astral Convergence: deterministic strikes, roof/water/force reactions, repeat-hit caps, bounded scars, and rank branches for more strikes, moving focus, revelation, diversion, echoes, and dominion. |
| Void Beam | A telegraphed live-aim penetrating ray with diminishing later hits, rank bores, distinct force/ward/amethyst terminals, and a finite terrain-safe void scar. |
| Fireball | Cast to shoot a Minecraft fireball. Crouch-cast to suspend one instead. Cast while standing to charge it, then crouch-cast again to launch. Wards, reflection and freeze rules still apply. Where terrain damage is allowed, an ordinary hit chips a small hole into the struck face. Charging increases the crater and adds scorch. |
| Lightning Strike | Aim at a flying creature to strike it in midair. A roof catches the bolt. Blocks stay intact. Wet targets, copper and conductive armour can relay a chain. Lightning rods ground it. Wait for the current strike to finish before casting again. |
| Thunderclap | Aim at a charging group or a flier. The pressure wave deflects shots and shatters frost for 25% extra damage. It hits hardest at close range along the centre of the cone. Cover stops it. Listen for an echo in an enclosed cave. |
| Speed Burst | Collision-predicted physical dash with afterimages and an ending shockwave; Motion rank can pay for one Second Step while the original cooldown remains. |
| Telekinesis | Aim at one creature or consenting player to lift it. Look to steer, sneak to pull closer or sprint to extend your reach. Recast to throw or sneak and recast to drop. Players can be held for three seconds. A ward breaks the grip and major bosses resist it. Aim away from living targets to catch up to eight incoming shots over five seconds. Recast to return the volley. Your own shots, tridents, ender pearls and fishing hooks pass through. |
| Energy Beam | Cast once to focus twin eye beams. Track a moving target to build heat, thaw frost and ignite it. A hit on an exposed block face can start a fire. Water turns the beam to steam. After startup, the beam costs 18 energy per second until you recast or run out. Sneak on the first innate cast to mend a compatible ward instead. |
| Super Speed | Eight-second Chronal Overdrive using an owned movement modifier, path-aware wake LOD, vanilla-scaled bounded FOV comfort with distortion removed by reduced motion, 35% strength in water, collision branches, memory slips, projectile curvature, and exact cleanup. |
| Breezy Bash | Eighteen-tick two-stage Tempest Rite: bounded spherical capture, collision-safe lift/apex, independent slam revalidation, and safe Slow Falling release. |
| Invisibility | Infinite owned toggle with amplifier 255, no vanilla particles or effect icon, continuous energy drain, and counter-magic/revelation without removing unrelated invisibility. |
| Time Freeze | Owns Minecraft's true global tick freeze across loaded dimensions through a source-matched lease with no fixed deadline. Before activation it reports the exact per-second drain and safe whole seconds, with an advisory warning above 50 MSPT. Upkeep consumes at least 15% of full capacity each control-clock second; every external tick-state write supersedes POWERS without being undone. |
| Forcefield | Gives the caster and compatible entities within two blocks independent finite-integrity wards. A glass shell ripples outward from the hit and cracks amber as its pitch falls. Incoming arrows drop, fireballs burst harmlessly against the surface and lightning arcs down to the floor. Reflective Ward sends arrows back once. Use the same control again to lower your own ward for free. Matching magic spends 75% of the incoming amount, opposing magic spends 125%, crouching allies opt out, and the breaking ward sacrificially absorbs the complete overkill hit. It follows a mind traveller's vulnerable physical body. |
| Vessel Possession | Control a mob or consenting player for up to 30 seconds. Use a player's weapons and equipped powers at their expense. Higher ranks resist. Darkness harms your physical body and host death brings Divine Wrath. See [controls and risks](docs/gameplay/field-guide.md#borrow-a-body). |
| Astral Projection | Bounded 150-block soul-form scouting that begins clear of the vulnerable skin-matched body, with validated return and no invulnerability shortcut. An owner-only actionbar tether shows the body's realm plus compass direction and rounded horizontal distance; cross-realm state redacts direction and distance, and the cue never searches or loads chunks. |
| Energy Drain | Two-second visible soul tether. Players can break it by holding crouch through an eight-tick server-observed contest; releasing resets progress while the tether brightens toward escape. Players lose only real stored energy; mobs take hard-capped percentage-health pulses/completion damage and feed one health-scaled, absolute-capped conversion budget. |
| Ice Manipulation | Freeze a patch of exposed stone or earth, turn water into frosted ice or harden lava. A direct hit slows the target and makes its armour brittle. Vulnerable creatures also freeze. A ward catches the ray. Follow with Thunderclap to shatter the frost or Energy Beam to thaw and ignite the target. |
| Plant & Healing Acceleration | Normal use grows an aimed bonemealable plant. Crouching emits a zero-cooldown heal for the caster and injured players in an inclusive two-block radius. |
| Double Health | Owned maximum-health toggle with a real 2× baseline that grows to the authored 6× rank-10 capacity, continuous drain, proportional cleanup, a clear extra-heart-row pulse, heal-to-cap rules, anti-toggle healing lock, and no removal of unrelated attribute modifiers. |

Every innate has authored transformations at ranks 3, 6, 9, and 10 rather than only generic percentages. The exact 242 level profiles, capstone damage/range/duration, destruction tier, capacity, and transformation names are in [Innate power levels](docs/gameplay/innate-levels.md).

Two different players casting the same aligned innate within 12 blocks and 40 ticks create an **Umbral** or **Radiant Concord**: both regain the greater of 50 energy or 20% capacity, receive ten seconds of protection, and release a 48-damage aligned impact against nearby opposed beings. Each pair has a ten-second resonance cooldown.

## Energy, runestones, and Exhaustion

| System | Normal | Darkness |
| --- | ---: | ---: |
| Rank-0 capacity | 250 | 500 |
| Per-rank capacity | +52 | +135 |
| Rank-10 capacity | 770 | 1,850 |
| Baseline regeneration | 1/second | 2/second; 4/second at night or in the Dark Realm |

Sleeping fills the well unless Exhaustion blocks restoration. Every indefinite innate drains once per second. Exhausting a toggle removes it safely and inflicts a 70%-maximum-health magical backlash rather than leaving a free state active.

Runestones stack to 64, do not work through Exhaustion, restore 40–600 energy by tier, have no cooldown, and consume exactly one stone only after energy is successfully restored. A full reserve leaves the stack untouched. Inert and Dark tiny/small/medium/large/inscribed tiers have survival recipes and selected natural loot. Hidden helper-layer aliases remain save-safe but are not presented as gameplay items.

Soulstones and the Soul Matrix are auxiliary reservoirs of 200/400/800/1,600 energy. Use withdraws up to 100; crouch-use deposits up to 100. If the main well cannot fund a cast, carried reservoirs pay the exact shortfall atomically in inventory order; insufficient aggregate energy changes nothing.

## Rank Maze and progression

Hover over a locked title to see missing connections and both ways to reach your next rank. The totals are cumulative.

Light and Darkness each have 28-node persistent mazes spanning Might, Motion, Insight, Wardcraft, Veil, Communion, Dominion, and Darkness-only Abyss. `B` opens dedicated carved Light or blackstone Dark artwork; only the current alignment tree is visible. Players focus, unlock, or respec nodes without being forced into one mutually exclusive class. Respec costs 30 XP levels by default and retains earned numeric depth.

Each path has levels 0–10, canonical titles, alternate branch titles, visible chat prefixes, owned attribute perks, ceremonies, and power-specific transformations. Darkness players can hide their prefix with `/powers darkprefix`; alignment swaps retain the earned numeric floor while changing the visible maze and legal innate roster.

Light's canonical sequence is Dormant, Unawakened, Spark, Awakened, Adept, Weaver, Arcanist, Luminary, Voidcaller, Ascendant, Origin. Its branch titles are Ember-Blooded, Wind-Touched, Star-Listener, Sigil-Bearer, Veil-Stepper, Soul-Whisperer, Runeblade, Riftwalker, Pale Oracle, Confluence Weaver, Soulwarden, Crownless Magus, Ancient Hand, Sevenfold Paragon, Worldsinger, Voice of First Light, and Living Genesis. Darkness's canonical sequence is Unmarked, Murk, Shade, Umbra, Wraith, Revenant, Dread, Soulblight, Abyssal, Voidwight, Nightfall; its branches are Black-Fanged, Mist-Stalker, Grave-Echo, Dreadwright, Shroud-Born, Hollow Medium, Dusk Reaper, Nightstep, Bone Oracle, Eclipse Weaver, Gravewarden, Crownless Dreadlord, Elder Hunger, Sevenfold Harbinger, Voidsinger, The Last Shadow, and Living Extinction.

| Level | Light requirement: casts / power kills / memories / bosses | Darkness requirement: passive / villagers / wolves / baby villagers / golems |
| ---: | --- | --- |
| 1 | 100 / 10 / – / – | 25 / – / – / – / – |
| 2 | 300 / 50 / – / – | 100 / – / – / – / – |
| 3 | 750 / 150 / – / – | – / 60 / – / – / 8 |
| 4 | 1,500 / 300 / 1 / – | – / 70 / 40 / 10 / – |
| 5 | 2,500 / 500 / 2 / 1 | – / 85 / 60 / 12 / 11 |
| 6 | 4,000 / 800 / 3 / 2 | – / 125 / 100 / 20 / 15 |
| 7 | 6,000 / 1,200 / 4 / 4 | – / 200 / 175 / 35 / 20 |
| 8 | 8,500 / 1,800 / 5 / 7 | – / 300 / 250 / 50 / 30 |
| 9 | 12,000 / 2,500 / 6 / 12 | – / 400 / 375 / 75 / 40 |
| 10 | 18,000 / 4,000 / 6 / 25 | – / 500 / 500 / 100 / 50 |

Requirements are cumulative. A boss is an authored vanilla major boss or a living entity with at least 200 maximum health. Light memory sites supply explained progression memories. Exact node IDs, titles, parent links, perks, and unlock state are server-authored by the rank registries.

## Grimoires and practical spells

Crouch-use turns the selected page; normal use casts. A channel locks its item, source, target, position, and dimension, then revalidates life, range, line of sight, consent, amethyst, movement, damage, item loss, and realm policy at release. Interruption refunds half the activation cost. Spells use only the existing energy well, there is no essence or ritual-amplification resource.

| School and spell | Energy / cooldown / channel | Result |
| --- | --- | --- |
| Celestial · Soul Compass | 14 / 10s / instant | Remote view through one uniquely named loaded player or mob; player consent applies and the caster's body remains vulnerable. |
| Celestial · Augury of the Living Sky | 16 / 30s / 1s | Reports weather, moon, nearby force pressure, and time to the next realm event. |
| Celestial · Cartographer's Star | 24 / 60s / instant | Authenticated `biome <id>`, `structure <id>`, or `landmark <name>` search; bounded to 64 structure chunks or 4,096 biome blocks and never forces search chunks. |
| Celestial · Heavenfall: Celestial Ruin | 100 / 60m / 10s | Locks a point, then persists a one-minute catastrophe across logout/restart: a full-height, 100-block omen visible to distant observers and sustained through progressive 19×19 chunk preparation; real blocks pulled into the funnel during the final locked charge, 50,000 peak entity damage with a rank-scaled reach of 6,000 to 9,000 blocks, extreme knockback, a crater radius of 120 to 200 blocks (outer rim only in loaded chunks), a 360-block wave of branching ravines, fused rock and distant structural scars in loaded chunks, accelerating sky fractures, a six-second dive and an impact audible to distant observers, a displaced cloud cap and 30-second bounded ash fallout; a whiteout that holds for at least five seconds and waits for excavation to finish before a three-second fade, with a timeout if the final update is lost. A high ringing tone can last up to 34 seconds. Hide Lightning Flashes suppresses the flash. A scorched floor and persistent fire follow excavation. Test this spell in a disposable world only. |
| Deep · Dimensional Anchor | 22 / 60s / 2s | Anchors a consent-valid player-compatible target against teleport and dimension movement. Heralds and First Vessel are ineligible; a failed cast reports failure and refunds its energy/cooldown reservation. Renewals preserve the shared group circle, tether and authoritative remaining-duration feedback. For **Falling Orbit**, hold an ender pearl in your off hand throughout the channel and aim at the top of a solid block. A four-second vortex gathers hostile monsters and bends their ordinary arrows within six blocks. It throws nearby foes outward and drops captured arrows. Wards, shelter and amethyst offer counterplay. The pearl stays in your hand. For Event Horizon, keep a Nether Star in your off hand and aim at the floor. This destructive variant also shares the spell’s energy and cooldown. |
| Blight · Blood Reading | 12 / 10s / 1s | Reports health, armour, alignment, active effects, a bounded 30-second damage/healing trend, and categorical force/amethyst vulnerability; player consent applies. |
| Blight · Grave Recall | 10 / 10s / instant | Reports the dimension and block coordinates of the caster's last retained death; in the same dimension it also gives a private compass bearing. Death memories expire after seven in-game days; legacy untimed records remain readable. |
| Wild · Purification Circle | 20 / 30s / 2.5s | Heals allies in eight blocks. A retained offhand sacred/inert, soul/bound, or blood/dark catalyst selects ordinary cleanse, Soul Link severance, or Exhaustion/anchor relief; unknown or empty catalysts default to cleanse. Amethyst Poisoning is never cleansed. |
| Wild · Verdant Tending | 22 / 30s / 2s | Bounded plant growth, farmland hydration, and local fire extinguishing. |
| Wild · Hearth Sanctuary | 28 / 50s / 2s | Aim at another player within 32 blocks to give them your Light or Darkness ward (40–320 integrity). Otherwise protect up to 32 living beings within three blocks for 40 each. Crouching players decline. |
| Abyssal · Ward-Breaking Ritual | 26 / 60s / 4s | Suppresses the aimed powered Amethyst Ward for 45 seconds without destroying it. |
| Abyssal · Dispel | 18 / 25s / 1s | Inspection names the exact nearest currently removable field before channel commitment; release revalidates that snapshot, then removes it and/or removable non-amethyst effects and anchor from a valid target. |

Infernal grimoire IDs are hidden, inert compatibility aliases for old saves. Recolour/Unbound aliases resolve to their supported schools rather than creating extra spell systems. Insight True Sight can reveal concealed path/rank information during a consented Soul Compass ritual, but never bypasses consent.

## Crystals

There are ten usable crystal items exposing 11 distinct actions. Multi-mode crystals change mode without paying energy or cooldown; ordinary use activates the selected action. Rainbow modes begin as numbered silhouettes. A successful cast reveals the name. Testing mode reveals all seven immediately. Discovery persists per player, and legacy selections migrate as one known attunement without revealing the rest. Underlying convergence cooldowns are shared so item swapping cannot bypass recharge. Crystals are fireproof, single-stack, immune to despawn and mob pickup, and intentionally have no crafting recipes.

| Crystal | Actions |
| --- | --- |
| Red | **Inferno:** eight-second, 12-block firestorm with repeated permitted damage/ignition and no vanilla terrain explosion. |
| Orange | **Clone Swarm:** three unarmed, owner-skinned 80-health Echoes for 60 seconds. **Creativity Manifestation:** Sneak-use Orange to switch from clones to the building wheel. Click a design or press 1 to 8, then aim at clear ground and use. Sneak-use looking straight up to reopen the plans. Pick the Amber Atelier, Roseglass Library, Saffron Court, Astral Watchtower, Blossom Conservatory, Pilgrim Bridge, or one of two village shelters. For the bridge, target the near bank and face across the gap. The tower needs 16 blocks of headroom. Occupied or protected sites reject the whole build without charging energy. |
| Yellow | **Size Shift:** Sneak-use to choose 0.25×, 0.5×, 0.75×, 1.5×, 2×, 4×, 6× or 10×, then use to transform for 20 seconds. Your chosen form remains selected for the session. Check standing visibility in third person at 0.25×. A low roof should stop growth and preserve the current body. The innate Size Morphing control is separate. |
| Green | **Life Bloom:** heals nearby players within 20 blocks. It skips recent opponents and rival teams. Amethyst Poisoning and Exhaustion remain. |
| Blue | **Chrono Stop:** toggles true global tick freeze, shows owner/deadline state plus a temporal-fracture edge, and auto-releases after exactly 1,200 control ticks without upkeep, even while world time is parked. **Dreamwalking:** Sneak-use to switch from Chrono Stop. Aim at a nearby mob or consenting player and use. Turn the mouse, look up and down, then move forward to check the host follows your aim. Use again for a mob or sneak and use for a player to return early. Your body stays vulnerable for up to 30 seconds and suffers the same Darkness backlash as Vessel Possession. |
| Indigo | **Middleworld:** persisted vulnerable group mind travel to the muted Between; use again to return each traveller to its recorded origin. Ordinary mobs remain attached to their caster's journey and are recalled even when realm terrain or movement separates them beyond the entry radius. |
| Violet | **Soul Link:** binds two to eight nearby souls for ten seconds, renders its topology, and mirrors later wounds under an independently visible remaining-damage cap per target without recursive or forcefield double-counting. |
| Rainbow | Sneak-use opens the same wheel as the sword. The seven forces clockwise from the top are Inferno, Clone Swarm, Size Shift, Life Bloom, Chrono Stop, Soul Link and Middleworld. Release Shift over a glyph, click, or press 1 to 7. Size Shift opens the Yellow form wheel. A Darkness holder receives the same item's corrupted model; the legacy infected item is a hidden inert save alias. |
| Light | Vulnerable group travel to the Light Realm for the caster and up to 15 living players, mobs, or Shadow bodies within two blocks. No consent or special group mode is required; each player receives an independent vulnerable body session and ordinary mobs retain a bounded return origin. |
| Dark | A Darkness bearer can take nearby guests to the Dark Realm. A three-day stay infects an unmarked guest. |

Realm authority retires with each member's independent body or return lifecycle. Death, disconnect,
and owner-first return do not unlock surviving detached travellers; the bounded cohort authority
transfers deterministically until its final member leaves.

## Mythic artifacts and combat UI

Crouch and right-click the Shadow Sword or Heavenly Partisan to open its eight-slot wheel. Click Catalogue or press Enter at the centre. Releasing Shift there keeps the wheel open. Scan the columns of icons and names, or type to filter. Each weapon has one list with the strongest actions first. The Shadow Sword has 58 entries and the Heavenly Partisan has 61. Testing mode keeps the two lists distinct. Search by name, then double-click a result or choose Equip action. Use the sword normally to cast it. To change a favourite, click the result once and then its numbered slot. Choosing a power already on the wheel swaps the slots. Escape returns to the wheel.

On the wheel, click a power or press 1–8 to equip. Right-click an icon to cast the crouching variant. Recast a held rite to finish it. Crouch-scroll to cycle between unlocked favourites. Releasing Shift selects by default. Release-to-cast is optional. Each player saves separate wheels for the two weapons.

See the [field guide](docs/gameplay/field-guide.md) for each action, counters and combat controls.

### Shadow Sword

`powers:lycanbane` is retained as the compatibility ID, but the item is presented as the bold dark-grey **Shadow Sword**, made from Pure Darkness.

- A non-Darkness carrier cannot use it, receives hidden-particle Blindness II and Wither III, and periodically provokes lightning-marked Hollowed protectors.
- A Darkness wielder receives very fast rank-based energy restoration; rank 10 gains up to 900 energy/second through apotheosis.
- Starting an invocation requires the artifact in hand. A multi-tick or toggled invocation remains authorised while that artifact stays in a directly exposed top-level player-inventory slot, including Inventory Extended slots. POWERS never traverses shulkers, bundles, vanilla container components, or unknown mod container components; moving the artifact into any such nested container, dropping it, losing alignment, dying, or disconnecting ends the state safely.
- The sword routes 20 innate powers, 10 crystal actions, 15 rites and nine grimoire spells. Its four exclusive actions include Darkness Infusion. Starfall, Plant and Healing Acceleration, the Light Crystal, Reclamation, the Wild grimoire and Partisan arts belong on the other blade. Each Darkness rank adds 10% of the sword’s base melee damage, up to double at rank 10. Compare fully charged hits against the same target. The rites and spells share costs, cooldowns and target checks with their original forms. Keep the same spell equipped and the sword in hand for the whole channel. Offhand catalysts work as usual.
- Darkness level 10 waives artifact recovery. Spells and rites keep their own recovery timers. Energy, validation, safe zones, amethyst, and workload budgets remain.
- Its default wheel is Lightning, Fireball, Teleport, Forcefield, Flight, Call the Hollowed, Blight Ground, and Nightfall Dominion.

The Shadow Sword has four exclusive actions.

| Invocation | Rank | Effect |
| --- | ---: | --- |
| Call the Hollowed | 1 | Summons a capped owner-aligned squad of Darkness Creatures through lightning seals. |
| Blight Ground | 1 | Queues a protected six-block Darkness conversion beneath the wielder. |
| Darkness Infusion | 8 | Strike a stationary, uninfected player thirty times with this rite to transmit Darkness. |
| Nightfall Dominion | 1 | Toggleable Strength X, Resistance IV, Regeneration V, Fire Resistance, Speed IV, and a 24-block hostile Wither pressure aura. |

The Dark Herald drops Nocturne and a large inscribed runestone. The Shadow Sword is exclusive to Creative or /give @s powers:lycanbane. A rank-10 Darkness player can also crouch-use it on an Arcane Crucible surrounded by four cardinal Darkness blocks three spaces away and four diagonal Pure Light blocks two spaces away to awaken the First Vessel; anchors are consumed only after a successful spawn.

### Heavenly Partisan

The indestructible **Heavenly Partisan** is Pure Light's counterpart. Darkness carriers cannot use it, are revealed and damaged by radiant judgement, and call lightning-arriving Radiant Sentinels. It routes 20 innate powers, 10 crystal actions, 14 rites and eight grimoire spells alongside its nine exclusive actions. The Partisan includes the Wild grimoire and Reclamation. Void Beam, Energy Drain, the Dark Crystal, the Blight and Abyssal grimoires and the Shadow Sword’s exclusive actions stay off its list. Its multi-tick invocations use the same top-level-inventory ownership rule as the Shadow Sword. Rank 10 reduces cooldowns by 60% and strengthens support/regeneration; it never inherits innate scaling.

| Dominion | Rank | Effect |
| --- | ---: | --- |
| Call the Radiant | 1 | Summons capped Radiant Sentinels. |
| Consecrate Ground | 2 | Queues protected Pure Light conversion. |
| Covenant Chain | 4 | Thirty-second allied healing/absorption and bounded sharing, or hostile binding; eight allies/owner. |
| Daybreak Wave | 5 | Damages Darkness, heals others, purifies removable effects, and clears unprotected projectiles. |
| Heaven Gate | 6 | One temporary owner-only pair of radiant gates. |
| Solar Firmament | 8 | Eight-second projectile/hostile repulsion and Light-aligned healing field. |
| Second Dawn | 9 | One five-minute single-use radiant death ward. |
| Purification | 8 | Strike a stationary, infected player thirty times with this rite to remove Darkness. |
| Host of Heaven | 10 | Two elites, a dominion field, consecration, and a cosmic heaven-beam ceremony. |

The Light Herald drops Solstice and Sacred Arcane Energy Dust. Obtain the Heavenly Partisan in Creative or with /give @s powers:heavenly_partisan.

## The Eighth Shadow

The ferryman saved a bridge by remembering who crossed it. His enemies could erase a name, then the thing it belonged to. The seven stones let him stain the gaps they left behind. He infected himself so his children would always be able to find him. At dawn the stones rejected him. The court of Light sent hunters after the infection. The Hollow Court sent hunters after the man who had stolen its darkness. That is why both sides attack the First Vessel.

Follow the stained glass in Middleworld to the visitor’s copy of the ferryman’s journal at **8, 65, -108**. Its reverse carries a child’s field notes on the crystals. The villagers live inside a truce. Damage is suppressed here, though the body you left behind remains vulnerable. See the Light throne at **8, 79, -304** and the outer crown at **8, 65, -1024**. In Darkness, approach the eastern abbey from **8, 65, 110**, looking east. Explore fresh chunks for the new buildings. There is no automatic terrain replacement in existing saves.

Each save has a single Origin and a single Nightfall holder. The first player to qualify for the last rank of each path keeps that seat while offline. Other players can reach rank nine. Testing grants temporary access to every branch for free and never claims a seat.

The crystal conflict in [Rainbow Quest 207](https://www.youtube.com/watch?v=i_P8IV3_SVY) and the cost of gathering the stones in [Steve Legends 56](https://www.youtube.com/watch?v=nKu7ZjKz10Q) and [57](https://www.youtube.com/watch?v=dFlbkNnrFaE) inspired the opposing accounts. [Sound of Fear](https://www.curseforge.com/minecraft/mc-mods/sound-of-fear-horror-sounds) and [Haunted Sounds](https://www.curseforge.com/minecraft/mc-mods/haunted-sounds) informed the use of quiet gaps and distant cues. The story, architecture and audio implementation are original to this mod.

## Shadow companion

Reach Darkness rank 8, carry the Shadow Sword and say `shadow, come`. Shadow can interrupt hostile possession, Dreamwalking, realm binding, forced travel, scrying, chains and energy drain. He defends your mind while hidden. When revealed he needs to stay within 24 blocks. Each successful interception spends 600 of **his** energy and protects you for one second. He needs eight seconds from the first block before he can do it again. Amethyst and time locks can leave you exposed. To accept a deliberate demonstration from a friend, dismiss Shadow first or give consent and join the same team for that kind of link.

Try “Shadow, come back to me” or “Shadow take me to the Overworld and then watch my back”. A request can have up to four consecutive steps. Shadow waits for travel or a task to finish before starting the next. A new order replaces a pending plan. Ask “where are we?” or “how much energy do I have?” for live observations.

Operators and unrestricted testers can also ask “Shadow, give me thirty XP levels then heal me”, “Shadow, bring Finch to me” or “Shadow, use your darkness to teleport Finch and Alex to 4 100 4”. Give exact online names and a safe destination. Say “Shadow save this spot as old bridge” and later “Shadow take me back to waypoint old bridge”. Teleports check the group before moving it. Model text never runs arbitrary commands.

The host starts warming the bundled model in the background at server startup. His first reply can take longer on a cold start. Direct orders and urgent advice run independently of generation.

Try `shadow, watch my back`, then `shadow, could you hit Finch with lightning?` with a uniquely named target in range. Follow with `shadow, do that again` or `shadow, stand down`. Defending a named ally targets their attacker. If nobody has attacked them, use guard for a standing order.

Ask `shadow, what should I use?` for a recommendation based on your current slots, immediate danger and visible target. Ask `shadow, what did you just do?` about his recent combat casts. He remembers the last two distinct moves in the current fight for up to a minute. His emergency ward requires a visible owner within 16 blocks, a threat, no existing ward and at most 45% health. It has 60 integrity and a 30-second recovery.

At Darkness ranks 8, 9 and 10, a player carrying the Shadow Sword can press `G`, say `shadow, come`, or address any message beginning `shadow,`. Holding the sword alone never creates the old unwanted entity behind the player. Shadow continuously reads a bounded 60-second, 64-line, speaker-labelled view of public chat, even when several conversations overlap. Addressing it opens a 45-second owner-local dialogue focus: the owner's ordinary unprefixed follow-ups remain visible as normal public chat but can receive natural Shadow replies. For actions, address Shadow by name. A comma after his name is optional. A ten-tick reply cadence and 12-line answer snapshot bound work, while UUID-labelled speakers and owner-local persistent turns prevent equal names or simultaneous conversations from crossing.

Shadow's ulterior Darkness agenda advances through three owner-local saved phases, Whisper, Invitation, and Covenant, as conversations accumulate. The phase changes only a short persuasive suffix: verified mechanics, recorded failures, and safety limits remain unchanged at the front of every answer. Shadow’s name appears in bold black. His ambitions shape the conversation while you give the orders.

Shadow is one server-authoritative, owner-skinned player-model body with no copied armour, held items, or inventory rendering. Both forms darken the owner’s skin and outer clothing with branching black veins and silver glints. Only the owner sees hidden Shadow. While hidden he ignores Event Horizon, damage, collisions and mob targeting. Revealed, he has ten hearts, 20 armour, 12 toughness and 80% knockback resistance. He takes 40% less damage from hits that respect resistance. He recovers one heart every five ticks unless Pure Light or amethyst interferes. In chat only his black name is bold. Ask “Shadow, shield me” for a ward. After naming a target, try “freeze them” or “are they still alive?” `shadow, reveal yourself` exposes that same mortal body and its replies globally; `shadow, hide yourself` restores privacy. Killing a revealed Shadow clears combat, tasks, energy state, and manifestation but preserves owner-keyed memory and bounded learning; the sword may recall it after 100 ticks with 25% energy.

| Say in chat | What happens |
| --- | --- |
| `shadow, attack Ally` | Pursue a unique target, even a fellow Darkness player. Use `shadow, stop` to stand down. |
| `shadow, use lightning on Ally` | Issue one cast against that target. A missing or ambiguous name never redirects the strike to a bystander. |
| `shadow, scout ahead` | Send Shadow along your aim. He reports when he arrives or gets stuck. Use `shadow, follow` to recall him. |
| `shadow, sense players` or `shadow, sense diamond` | Search near Shadow. Entity scans reach 32 blocks. Ore searches stay within six blocks in loaded terrain. |
| `shadow, what are you looking at?` | Ask for the first visible target or block along his line of sight. |
| `shadow, show me what you see` | Borrow his view within 32 blocks. Your body remains vulnerable. Crouch or say `shadow, return my sight` to leave. |

Sight and scan results stay private even when Shadow is revealed. Direct orders can override shared Darkness allegiance. Server PvP rules, protected targets, energy, range and suppression still apply.

Recognized tasks include follow, stay, guard/protect, stop, attack/fight a uniquely named target, use/cast a named power, close/skirmish/ranged preference, retrieve dropped items, conjure approved items, scout, explain a failed cast, reveal, hide, summon, and dismiss. It retrieves at most 64 candidates within 32 blocks and bounds task duration. The owner may mark up to 16 local points with `shadow, remember this place as <name>`, inspect them with `shadow, list places`, send a manifested Shadow with `shadow, go to <name>`, and explicitly remove one with `shadow, forget place <name>`. Names and coordinates remain owner-local. Navigation is same-dimension, limited to 128 blocks, and begins only when the destination chunk is already loaded; it never requests or retains a chunk ticket.

Shadow has its own 1,850-point Darkness well, natural Darkness/Pure Light/amethyst reactions, safe-zone combat policy, and max-Darkness access to all 22 entity-safe innates plus the three sword invocations, never crystal abilities. As embodied Darkness, Shadow's own travel is exempt from consent, route, and mindscape-departure restrictions: when within a travel cohort it follows across dimensions, its authoritative body is rebound after Minecraft replaces the entity, and it may return from the Dark Realm without a vulnerable proxy. Its planner evaluates at most 64 targets and 25 legal actions every ten ticks, casts at most once per 20 ticks, and exposes its current peel, interrupt, rescue, suppress, execute, or disengage role in operator diagnostics. Owner distance preference shapes role movement without overriding emergency safety. Amethyst suppression prevents every planned cast; insufficient energy and exhausted per-class work budgets remove actions before selection; occupied firing lanes reject destructive choices; and autonomous choices spare Darkness allies. Owner-local contextual learning is capped at 64 contexts and 32 target profiles, adjusts choices by at most ±25%, explores safely at no more than 5%, and can be reset by an operator.

After a completed combat choice, the owner may say `shadow, good` or `shadow, don't do that`; this separately capped feedback changes only bounded action ranking and never overrides energy, amethyst, targeting, protection, or work-budget gates. `shadow, reset what you learned` clears both feedback and combat rewards without clearing conversation memory.

Shadow gives paired spoken and action-bar callouts for owner danger, nearby hostile intrusion, amethyst suppression, and combat engagement changes. These combat messages stay private while Shadow is hidden and become public when revealed. Shadow always warns the host privately about incoming teleports within 16 blocks, Dreamwalking attempts and unseen observers looking directly at the host within 24 blocks. The warning gives no name, location or outline. `shadow, callouts critical` suppresses routine combat chatter without suppressing critical warnings, while `normal` uses a ten-second chatter interval and `verbose` uses four seconds. Each critical kind retains its own five-second repeat limit, so routine chatter can never consume a critical-warning slot.

Conjuration permits ordinary approved materials and supplies, but forbids admin blocks, spawn eggs, the Shadow Sword, Partisan, and all crystals except the Dark Crystal. A Dark Crystal requires a full 1,850 energy, revealed stationary Shadow, a 60-second interruptible channel, and no duplicate in the player's inventory or ender chest.

The failure journal stores the latest 16 server-authoritative magic attempts for five minutes, only typed causes, never chat, coordinates, or entity IDs, so `shadow, why didn't that work?` can explain the real server rejection. Conversation memory is a bounded 24 redacted turns with 160-character lines. Fourteen authored lore entries plus 433 generated, source-linked entries cover every item, magic action, rank node, realm, and interaction-rule family; registry/recipe context remains available, and offline answers never invent recipes. The build enforces the generated [100% knowledge coverage report](docs/gameplay/knowledge-coverage.md). An optional OpenAI-compatible service may reword low-confidence non-recipe answers only; it receives bounded redacted context, is disabled by default, times out at 2.5 seconds, permits at most four global requests, and never replaces the authoritative cause.

## Relics, devices, weapons, food, and acquisition

The registry currently contains 260 gameplay/block rows. The exact ID, family, implemented purpose, acquisition route, recipe status, and hidden/save-alias state of every row is maintained in [the exhaustive item catalogue](docs/gameplay/item-catalogue.md). The [natural-acquisition audit](NATURALLY_UNOBTAINABLE_ITEMS.md) lists deliberate exceptions. All ten playable crystals have shapeless recipes.

| Family | Purpose |
| --- | --- |
| Rings and amulets | Visible Warding, Verdancy, Channeling, and Recovery attunements. Diamond and emerald rings grant Resistance II or Regeneration I only at half health; amulets restore two energy/second only while using an item; copper rings restore one or two energy/second only below 25% energy. Duplicate and weaker relics in one school do not stack, and all passive relic energy remains capped at six/second. |
| Soulstones / Soul Matrix | Persistent auxiliary energy reservoirs and atomic cast-shortfall payment. |
| Ritual Dagger | Its tooltip previews exact health cost, survival floor and energy gain. Use sacrifices four real health above that floor for 80 energy; armour, forcefields, and cancelled damage cannot make it free. |
| Five heart relics | Villagers drop exactly one Living Heart. Eating a Living Heart gives Darkness the benefits of a golden apple. Everyone else gets nausea and hunger. Light can eat Wildwood, Darkness can eat Ghoul and Bloodstone, and either path can eat Clockwork. Each has distinct model/audio and active effect. Only the highest-tier carried heart grants a passive (Living I < Ghoul II < Wildwood III < Clockwork IV < Bloodstone V), so hearts never stack hidden bonuses. |
| Philosopher's Stone | Protected 30-energy transmutation: stone/cobble to iron ore, deepslate variants, netherrack to quartz, end stone to amethyst. |
| Lodestone / Miniportal | Bind a named same-dimension anchor; charged/empty model and durability tooltip expose two-charge state. Async return uses the first valid inventory anchor exactly and automatically carries the bounded nearby living cohort without consent. Empty Miniportal plus a dropped amethyst shard restores both charges. |
| Flute | Recalls, heals, and rebinds nearby player-shaped guardians under owner/global caps. |
| Empyrean Jewel | Pays one 40-energy surcharge to override consent-gated hostile forced movement, locator viewing, Dreamwalking, or possession without bypassing protections or safe zones. Automatic group-travel routes no longer need or charge for an override. The target receives a conspicuous permanent chat notice and the attempt enters the bounded operator audit. |
| Malignember | Its registry-derived tooltip lists every eligible destructive action and each artifact snapshot reports the actual saved energy. It reduces only those costs by 20%, never below one and never through rank scaling. |
| Stars, dusts, salts, fossils, jewels, stones, vessels, pages | Bounded Crucible XP/catalyst tiers, archaeology, and contextual Shadow lore; no essence economy. |

The 82 ordinary fantasy weapons have no automatic spell or perk. Put a netherite sword alone in the left slot of an Arcane Crucible. Leave the catalyst slot empty, browse the models and confirm. After two seconds, take the same sword with its new appearance. Its enchantments, name, damage and attributes stay intact. Mythic blades cannot be used as designs.

The 68 provisions use real nutrition/saturation and additive mob/block/structure acquisition. Raw staples normally restore 4 hunger and cooked staples 6. Darkness affinity turns explicitly tagged ordinary cooked food into meagre nourishment plus hidden Hunger while tagged foul/raw food becomes more sustaining. Food-affinity tags are authoritative extension points; unknown third-party foods default neutral and cannot silently create a starvation penalty. Ten cooked/smoked variants have recipes.

## Arcane Crucible

The two-input server-owned forge commits one atomic 40-tick transaction and guards stale menus, automation, break recovery, full inventories, duplicate components, and invalid outputs.

1. A Darkness block converts an eligible ordinary weapon into Nocturne, Calamity Blade, or Revenant's Gravecleaver; Pure Light offers Solstice, Valhakyra, or Zenith. Each output has distinct three-dimensional geometry, complete item-view transforms, and a four-frame alignment pulse: Light crests brighter while Darkness recedes. Safe enchantments, name, lore, repair cost, components, and proportional durability are preserved.
2. An Animated Artifact Star binds zero-gameplay-cooldown aimed alignment lightning. Each cast still needs energy, line of sight, a valid target, and same-tick rate allowance.
3. A runestone adds 25/75/225/675 XP by tier; archaeology/school catalysts add 35–175. Overflow-safe exponential levels cap at 30; lightning caps at 120 damage to players and 1,200 to mobs.

Datapacks may add `#powers:arcane_crucible_base_weapons`; Java integrations can register eligibility/exclusions. Crystals, mythic identity, already-converted items, Shadow Sword, and Partisan are hard exclusions. The Crucible and Amethyst Ward have survival recipes.

## Blocks and living forces

POWERS registers Darkness, Pure Light, Amethyst Ward, and Arcane Crucible blocks.

Darkness and Pure Light are unbreakable living matter. Random ticks attempt two adjacent conversions by default, replacing only loaded, unprotected, vulnerable, fluid-free, non-block-entity terrain. Spread requires no kills. Mindscape palette, infrastructure, amethyst, unbreakable blocks, protection callbacks, and datapack immunity contain it.

Within the default eight-block aura, Darkness gives `darkness` players 24 energy/second before rank modifiers and inflicts hidden-particle Wither III on outsiders. Pure Light restores ordinary beings and harms Darkness. Dark Resurgence strengthens low-energy Darkness affinity. Finite Eclipse/Dawn Scars may manifest at most three temporary Hollowed/Sentinels each; the global invader cap is 64.

Contact between Darkness and Pure Light begins an extreme staged eclipse: up to 256 nearby living entities are damaged and thrown, then both forces, not unrelated blocks, are erased radially through a default 48-block sphere under a 4,096-check/tick global budget. A powered Amethyst Ward with solid amethyst exactly two blocks north, south, east, and west instead crystallizes loaded force through a six-block sphere under one 256-position/tick containment budget.

The powered Ward suppresses magic in a configurable default 20-block radius. Natural/tagged amethyst suppresses within six blocks; power use near it inflicts hidden-particle Amethyst Poisoning and 2.5 magic damage. Ward Breaking suppresses a powered Ward temporarily and excludes that ward from natural-amethyst poisoning for the same lease. Carried amethyst artifacts also suppress their own procs.

## Dimensions, mind travel, and confinement

POWERS adds `powers:light_realm`, `powers:dark_realm`, and `powers:middleworld`.

Light and Dark are mindscapes, not invulnerability dimensions. Crystal entry automatically captures the caster and up to 15 living entities within two blocks without consent. Each player leaves an independent vulnerable owner-skinned body at the exact physical origin while retaining normal game mode; ordinary mobs use a bounded caster-owned origin record and return with that journey even if separated inside the realm; Shadow travels as its real persistent body. Damage to a player's body mirrors to that player, and fatal body or avatar damage recalls and kills the physical player. Astral projection, possession, Dreamwalking, Soul Compass, Soul Link, Shadow participation, named-target travel, Middleworld, and mindscapes share one mutually exclusive session authority and lifecycle cleanup. A controlled host's death returns the controller with Divine Wrath instead of killing the controller; a lost Soul Link target leaves surviving links intact.

Each force realm progressively constructs six protected persistent sites, Archive, Labyrinth, Shrine, Settlement, Font, and Herald Court, at a fixed hex around the first thought. Construction spends at most 128 edits per five-tick pulse. Force Pressure grows at 24/48/72-block tiers from entry; alignment restores/resists while intrusion drains and applies Weakness, Slowness, or Wither. Every 12-minute cycle ends in a two-minute Whiteout or Dark Eclipse. Courts respawn their defeated Herald after 20 minutes. Each Herald now advances through Verdict, Ascendant, and Last Covenant phases, scales bounded combat pressure for up to eight nearby opponents, and calls no more than six finite guardians. Court hazards are short-lived status fields rather than terrain edits, loaded summons are removed on victory, and the encounter never locks a realm recovery exit.

The [realm atlas](docs/gameplay/waystep.md) adds ten districts with raised causeways, groves, floating gardens and spell-powered observatories. Use a fresh world to see the full routes. Existing chunks keep their terrain and older saves may retain the earlier generator.

Explore [the Gloaming](docs/gameplay/waystep.md#walk-the-gloaming) in new Dark Realm chunks. From the hub take the road east to X 241 or west to X −225 and head south. The two bridges lead to a 2,657 × 673 block walled city around the Black Basilica. The original gates and six memory sites remain in place.

The Light Realm glows under a white sky. In the Dark Realm, Darkness blocks cover the landscape and nearby sounds break the silence. Visit new chunks for the updated terrain. Aligned players and native guardians gain 20% attack damage, four armour points and 0.15 knockback resistance in their home realm. Leave the realm to check that the bonus clears. Middleworld keeps its muted Between biome. Golden shafts descend in the Light Realm, strands of soot curl through the Dark Realm and suspended glints trace the folds of Middleworld. Screen Effects at zero hides these layers. The [twelve landmarks](docs/quality/architecture.md) include furnished guild houses, vaulted archives, stained-glass galleries and fortified mazes. Each uses over 4,000 blocks and builds in stages. Completed sites keep their original blocks. The realms preserve the Luminous Concord, Hollow Court, Amethyst Covenant, and Archivists of the Between cosmology through sites, bosses, item clues, and Shadow knowledge.

Use the matching crystal normally to return to your recorded body. You can also sneak-use while looking down past 45 degrees. Level and allegiance requirements still govern ordinary portals and death. Players who arrived without a body can use their realm crystal to return near Overworld spawn. For an exact Overworld destination, select Time Shift on the Shadow Sword and target yourself. The original body remains until the crossing succeeds. `/powers recover` is a separate operator-only corruption recovery route. Confinement uses bounded retries and enters a diagnosed locked Spectator holding state only when every recovery attempt fails; it is never an ordinary travel shortcut.

## Entities, guardians, and bosses

| Entity | Role |
| --- | --- |
| Darkness Creature / Hollowed | Player-shaped black hostile; naturally spawns in Dark Realm, targets non-Darkness, and uses authored lightning/fireball. |
| Radiant Sentinel | Light-aligned counterpart targeting Darkness. |
| Power Test Actor | Persistent player-compatible target with username `Test_<id>` or an operator-supplied unique name; supports powers that normally require player-like identity. |
| Echo Clone | Owner-skinned, unarmed, 80-health Orange Crystal summon with finite life/follow/combat. |
| Shadow Companion | Owner-skinned conversational/tactical Darkness participant described above. |
| Dark Herald · The Veiled Regent | 1,024 health three-phase faction boss, 26 armour, 12 toughness, 38 attack, bounded pressure scaling, finite court summons, 2,500 XP, and guaranteed Nocturne. |
| Light Herald · The Aureate Witness | Mirrored three-phase Light boss with expiring court hazards and guaranteed Solstice. |
| First Vessel | Three-phase 5,000 virtual-vitality raid boss using all 22 entity-safe innate adapters, tactical range choice, Reconstitution, World-Suture, and Last Firmament. |

Common player-shaped guardians use 100 health, 12 armour, 16 attack, 0.32 movement, 48-block follow, and bounded ranged magic. Owner caps are four normal and two elite guardians; the server-wide guardian/invader cap is 64. Summons expire or clean up on owner/dimension failure.

The First Vessel scales virtual vitality by 55% per extra nearby participant up to 4×. Its phases are Awakening above 70%, Unbound at 70–35%, and Last Covenant below 35%. Once below 50% it may channel a five-second Reconstitution, interrupted by 8% maximum damage, amethyst, or a Light dominion; below 15% it invokes Last Firmament. Its planner runs every ten ticks with at most 24 candidates and 40/28/18-tick cast intervals. It always drops a Miniportal, drops a Nether Star, and has a one-in-three Animated Artifact Star chance.

Herald and First Vessel progression credit is shared once per encounter with at most 24 nearby Light-path contributors in stable UUID order. The finisher qualifies automatically; other players must contribute at least 8 damage, 6 actual healing to another active participant, or 20 ticks of applied control, remain alive and within 96 blocks at defeat, and have acted during the last 1,200 server ticks. Idle, stale, offline, spectator, out-of-range, Darkness-path, invalid-value, and duplicate-resolution entries receive no credit. Encounter and resolved-ID ledgers are hard-bounded and cleared on server stop.

Spawn eggs exist for Darkness Creature, Power Test Actor, Radiant Sentinel, First Vessel, Dark Herald, and Light Herald. Echoes and Shadow are lifecycle-owned and have no eggs.

## Protection, consent, bodies, and lifecycle

Consent remains authoritative for hostile forced movement, locator viewing, Dreamwalking, and possession. Deliberate travel routes, Teleport, realm crystals, Miniportal return, and artifact gates, never ask consent: they carry at most 16 living entities total from the caster's two-block cohort. The Empyrean Jewel may pay to override the remaining consent gates only; it cannot override safe zones, protected terrain, ordinary-player realm confinement, world borders, anchors, amethyst, or operator policy.

Safe zones are dimension/position/radius records and protect damage, hostile movement, terrain, fields, and destructive rituals. Forcefields sacrifice themselves before overkill. Dimensional Anchor stops travel. Powered wards suppress casts. Time Freeze has explicit owner/external state arbitration. All toggle and artifact-owned states terminate on death, logout, power loss, item loss, lost authorization, dimension/session failure, or server stop. This remains true while global ticks are frozen.

Temporal leases distinguish innate, Crystal, and Shadow sources, with token/body-matched release and conservative crash-journal recovery that never thaws an ambiguous external freeze. Innate and Shadow Time Freeze have no fixed deadline; upkeep, reconciliation, and release presentation use control time. Channels, fields, Celestial Ruin, realm cycles, and physical-presence expiry use authoritative world time and pause under both owned and external vanilla freezes. The repaired implementation has independent READY review; final recapture and integration remain pending in the [INT-008 verification report](docs/verification/task-int-008-report.md) and its evidence closure ledger.

Delayed magic and queued play packets retain stable UUID, dimension, deadline, cancellation-owner, and lifecycle-epoch data rather than player or level objects. They re-resolve the live subject at execution and cancel on logout, death/respawn, missing dimensions, replacement requests, and server shutdown/reload.

The live hostile-environment suite exercises those shared owners against external claim denial, an actual world border, solid low ceilings, exact void-floor travel, water and lava, nested mount/passenger graphs, physical Nether portals in ordinary and confined realms, and a real GameTest-only foreign dimension. Its [coverage and result matrix](docs/verification/evidence/2026-08-21-qa-010/README.md) records authoritative payment, mutation, and cleanup outcomes without changing direct-coordinate travel semantics.

The generated [lifecycle matrix](docs/interactions/lifecycle-matrix.csv) covers eleven forms, six cast sources, and 14 termination events (924 outcomes). [Interaction rules](docs/interactions/interaction-rules.md) explain targeting, protection, forcefield, amethyst, terrain, body, and cleanup precedence.

## Magic interactions and presentation

The canonical registry contains 65 actions across 22 innate powers, 12 spells, 11 crystal actions, 15 artifact actions, three amethyst actions and two living forces. The generated [action catalogue](docs/interactions/action-catalogue.md) documents every action; the [2,145-row matrix](docs/interactions/interaction-matrix.csv) covers every unordered pair including same-action resonance. The 4,225 ordered action combinations each have 1,608 resolver contexts, for 6,793,800 checks. The multiplayer collision suite separately covers 1,115 physical pairs.

Server datapacks may add bounded retired-key aliases under `data/<namespace>/powers_actions/*.json`. A reload validates the complete alias graph before atomically publishing one monotonic action revision; failed reloads retain the prior snapshot. Artifact, grimoire, and Rainbow menus carry that revision and canonical action keys, reject stale or mismatched submissions without payment or mutation, and return one current snapshot. Active casts retain their captured definition and revision. See the [reload and network contract](docs/development/action-registry-reload.md).

Notable physical interactions include Energy Beam × Void Beam creating a bounded no-grief pressure blast, visual lightning at both casters, and a short celestial ring; fire × frost producing steam; Pure Light × Darkness producing eclipse annihilation; Void scar × Light tearing a star rift; purification severing Soul Link; forcefields sacrificing against catastrophic damage; amethyst grounding/suppressing magic; and aligned same-innate Concords. Projectiles, beams, fields, impact points, bodies, wards, forces, and spell presences use dimension/chunk indexes rather than whole-world searches.

Successful casts use anticipation, release, impact, and aftermath ceremonies. Bounded collision sigils identify counters/resonance once without chat spam. Eight authored particle sprites, mote, shard, glyph, ribbon, spark, eclipse, root, fracture, and 16 original mono Vorbis sound events include separate short beam/boss ringing cues rather than reusing Celestial Ruin tinnitus. Common failures/cooldowns use concise action-bar text; chat is reserved for unusual outcomes. Reduced motion substitutes static bounded geometry, and both server and client stop spawning visuals when their budgets are exhausted.

## Commands

Player commands:

```text
/powers list
/powers slots
/powers consent <teleport|locator|companion|dreamwalk|possession> <allow|deny>
/powers return
/powers path list
/powers path unlock <node>
/powers path focus <node>
/powers path respec
/powers darkprefix [true|false]
/powers reroll                    # only when allowSelfReroll is enabled
```

Operator commands:

```text
/powers slots <player>
/powers assign <player> <power> <0|1|2>
/powers reroll [player]
/powers reload
/powers recover <player>
/powers boss spawn
/powers diagnose
/powers diagnose export
/powers shadow learning reset <player>
/powers travel <namespaced-dimension>  # for example minecraft:the_nether
```

Administrator travel resolves the registered dimension, loads only its fixed entry chunk through a bounded temporary ticket, and arrives at the terrain surface without retaining a body proxy. It is an audited recovery control rather than an ordinary player escape route.

Optional Fabric Permissions API providers may grant the independent nodes `powers.command.diagnose`, `powers.command.testing`, `powers.command.travel`, `powers.command.assign`, `powers.command.recover`, and `powers.command.boss`; without a provider, the configured vanilla operator tier remains authoritative.

Use /powers testing on for temporary rank 10 on both paths. All Rank Maze nodes are available, either allegiance can equip either artifact and any innate power, and Shadow can answer a Darkness player without the sword. Testing still requires the Darkness tag for Shadow. Use `/tag @s add darkness` in a test world. Personal energy costs, recovery timers and realm rank requirements are waived. Amethyst still suppresses magic in testing mode. Activate the items normally. Use /give for supplies. The individual energy and cooldown switches alone do not unlock ranks.

Use /powers testing off or /powers testing reset to restore earned ranks and reconcile incompatible powers. Disconnecting also clears the session. Real casts, inventory changes, discoveries and damage to the world remain. Operator permissions, other players’ consent, valid targets, shared world protections, safe landing checks, cast channels and exclusive control sessions still apply.

```text
/powers testing [status]
/powers testing on|off|reset
/powers testing energy on|off
/powers testing cooldowns on|off
/powers testing refill
/powers testing actor spawn [username]
/powers testing arena [spawn|clear]
/powers testing coverage
/powers testing quest-telemetry
/powers testing quest-campaign start light|dark
/powers testing quest-campaign status|clear
/powers testing profile [status]
/powers testing profile start <minutes> <expectedPlayers>
/powers testing packets status|off|reset
/powers testing packets profile <delay150|delay300|loss1|loss5|duplicate|reorder> <seed>
```

Packet fault profiles affect only POWERS custom play payloads and remain disabled by default. Delay uses server ticks (three for 150 ms and six for 300 ms); loss, duplication, and reordering are deterministic for the supplied seed. Per-connection and global queue/work/lifetime limits fail closed, while selection snapshots converge by logical owner and discrete casts remain exactly-once. Disconnect, death, dimension transfer, testing reset, and server stop cancel queued work. Diagnostics expose only the profile, seed, and aggregate counters, never identities, payload contents, or coordinates.

The arena creates seven named acceptance targets: neutral/radiant/dark test actors, zombie, iron golem, Hollowed, and Radiant Sentinel. Coverage is derived from live registries so a newly added action cannot silently disappear from the manual test inventory. `/powers diagnose` reports fields, forced chunks, body proxies, Celestial events, per-dimension spatial-index work and memory, scan/work budgets, packets, particles, testing flags, packet-fault aggregates, cleanup state, active delayed-task owner/subject/dimension/purpose/deadline records, config-validation counts, bounded privileged-action audit totals, the effective global/world/dimension policy value and source for every overridable rule, and the executor's last 32 authoritative energy transactions reconciled by source. Crash reports add only bounded aggregate POWERS session counts and the latest typed failure reason/tick, never names, chat, IDs, coordinates, or remote content. `/powers diagnose export` atomically writes aggregate-only schema-v1 JSON to the world's `powers/diagnostics/latest.json`; it excludes chat, names, UUIDs, precise player coordinates, credentials, and remote-provider content.

Quest telemetry stores bounded, anonymous Light/Dark completion durations and route names; completed samples contain no player identity. Publication remains locked until each alignment/level has at least ten independent samples. The operator-only quest campaign command is an evidence tool: it accepts exactly ten fresh, purpose-named connected clients and replays server-authoritative deeds at documented human-equivalent game-tick cadences; it never inserts telemetry rows directly. The opt-in profiler records full server ticks, connected-player counts, authoritative network-cast success, work-budget peaks, p95/p99 MSPT, and sampled allocations to `profiles/*.json` and `profiles/*.jfr`; a run closes only after both its exact tick-sample count and corresponding wall duration are complete, and it has no recording/allocation overhead while inactive.

The accepted PRG-001 campaign used 20 real Fabric clients on commit `751b3bc`. Median cumulative progression was 8.17 hours for Light and 7.50 hours for Darkness; p90 was 9.33 and 8.47 hours. Every live rank interval exceeded five minutes. The complete 20-row publication and balance rationale are in [the PRG-001 evidence bundle](docs/verification/evidence/2026-08-14-prg-001-751b3bc/README.md).

## Configuration

The server file uses schema version 4. Values are sanitized at load; `/powers reload` reapplies policy and reports each bounded original-to-sanitized delta, reason, and active revision. Credentials, free-form strings, and safe-zone coordinates are represented only by redacted summaries.

| Key | Default | Meaning |
| --- | ---: | --- |
| `allowTerrainDamage` | `true` | Ordinary authored magic may alter allowed terrain. |
| `allowBlockEntityDamage` | `false` | Ordinary magic may affect block entities. |
| `allowSelfReroll` | `false` | Non-operators may reroll their own innate loadout. |
| `hostileForcedMovement` | `false` | Hostile player displacement without consent. |
| `requireTeleportConsent` | `true` | Hostile forced-movement consent gate; authored group-travel routes ignore it. |
| `requireLocatorConsent` | `true` | Player remote-view/locator consent gate. |
| `requireCompanionConsent` | `true` | Save-compatible legacy companion-consent policy; bounded group travel is automatic. |
| `requireDreamwalkConsent` | `true` | Dreamwalking consent gate. |
| `requirePossessionConsent` | `true` | Possession consent gate. |
| `projectionBodiesVulnerable` | `true` | Detached physical bodies mirror damage. |
| `persistCooldowns` | `true` | Cooldowns survive logout/restart. |
| `celestialRuinTerrainDamage` | `true` | Heavenfall excavates its authored crater/scars. |
| `celestialRuinBlockEntityDamage` | `true` | Heavenfall may destroy block entities inside its explicit catastrophic policy. |
| `wardRadius` | `20` | Powered Amethyst Ward suppression radius (1–64). |
| `maxParticlesPerTick` | `512` | Server visual packet budget (32–16,384). |
| `teleportMaxChunkDistance` | `8` | Teleport ticket search limit (1–128 chunks). |
| `rankRespecExperienceLevels` | `30` | Rank-maze respec price (0–1,000). |
| `adminPermissionLevel` | `2` | Operator command permission (0–4). |
| `safeZones` | `[]` | Up to 256 sanitized dimension/x/y/z/radius records. |

`policyOverrides` can patch the eleven world-sensitive boolean rules above for at most 128 exact world names and 128 namespaced dimensions. Resolution is field-by-field and deterministic: the global value is the base, an exact `worlds` entry patches it, then a matching `dimensions` entry patches that result. Omitted fields inherit. Safe-zone and external protection-adapter denials remain absolute regardless of an override.

```json
"policyOverrides": {
  "worlds": {
    "Lore World": { "allowTerrainDamage": false }
  },
  "dimensions": {
    "powers:dark_realm": {
      "allowTerrainDamage": true,
      "requireLocatorConsent": true
    }
  }
}
```

`livingForces` defaults to spreading enabled, two attempts, radius 8, Wither amplifier 2 (Wither III), 24 energy/second, clash radius 48, and 4,096 checks/tick. Bounds are enforced at load.

### Give Shadow a local voice

**Single-player or dedicated host** · install the **-shadow.jar** edition in mods with Fabric API. It includes Qwen2.5 1.5B Instruct and a CPU inference worker. No Ollama, API key, account, external service or runtime download is needed. Install only one POWERS JAR. Players joining a server may use the much smaller standard JAR from the same build. Only the host runs the model.

On upgrade, an existing `config/powers-shadow-model.txt` still selects your previous local Ollama model. Rename that file to use the bundled worker. Set the file to `off` to disable this local generation path. Reopen the world or restart the server after changing it. Other knowledge-provider settings remain independent.

Reach Darkness rank 8 or above, carry the Shadow Sword and type `shadow, come`. Ask `shadow, mind status`. Ready means the provider is configured. The server warms the worker in the background. When the model is busy, Shadow falls back to local answers after a 1.8 second response budget. Responding confirms a generated answer. Try naming your blade and asking what you should do with the item in your off hand, then swap the item and ask again. Shadow can still misunderstand details. Named spells, sight checks and actions use game rules. Generated text cannot trigger actions.

Allow about 1.1 GB of extra disk for the verified cache under `.powers/shadow` and about 1.5–2 GB of extra host RAM while active. The worker uses the same Java installation as the game. A single worker serves the world, admits at most four owners at once and exits after twenty idle minutes. Each owner can queue three follow-ups. Further questions replace the last waiting turn. Equipment is observed when the question is asked. Busy or unsupported hosts keep offline dialogue. Process creation, writable storage and compatible native libraries are required. The runtime includes Linux x64/ARM64, macOS x64/ARM64 and Windows x64 binaries. Linux needs glibc and libgomp. Sandboxed hosts may block child processes.

Private prompts include the question, up to four recent turns, equipment changes, ward integrity, active tasks, recent damage, game facts and separate sight checks. Shadow can retrieve a blade nickname from the owner’s last 24 turns and use it after the original exchange has left the prompt. Shadow also tracks stated goals and constraints in that window. Try “Shadow, my goal is to defend the village”, then “Shadow, change of plan, rescue the prisoners instead” and “Shadow, what was our original plan?” These statements provide context for advice and do not start tasks. Revealed Shadow omits private observations and conversation history. Tell players when the server uses AI. Avoid sensitive information in chat.

**Build the host edition** · with Java 25, Python 3.11+ and the normal mod build, run `python3 scripts/package_shadow.py build/libs/powers-1.0.9.jar`. This downloads the pinned runtime and model into the build cache, verifies SHA-256 and produces the adjacent host JAR. To use a prefilled offline cache pass `--cache DIRECTORY` containing `llama.jar` and `shadow.gguf`. See `src/shadowWorker/licenses` for the third-party licenses.

`dialogueProvider` defaults to disabled with blank endpoint/model, credential environment variable `POWERS_DIALOGUE_API_KEY`, 2,500 ms timeout, four global requests, and 30-second owner cooldown. Only HTTPS or loopback HTTP endpoints pass runtime validation; hosted HTTPS requires the configured environment credential, while loopback Ollama may run without one and receives no `Authorization` header. The OpenAI-compatible Ollama URL is `http://127.0.0.1:11434/v1/chat/completions`. Provider output is prose-only and no network work runs on the server tick thread.

The inert-by-default SHD-016 evaluator can be explicitly run with `python3 scripts/shd016_ollama_benchmark.py --run --model qwen3.5:9b --output /tmp/shd016.json`. It accepts localhost only, sends curated fictional prompts rather than player/world state, and records latency, Ollama process CPU/RAM, moderation/redaction checks, memory-isolation behavior, and an unreachable-endpoint fallback probe.

The [ritual visual review](docs/quality/ritual-film-review.md) covers the original 19 playtest films. Major spells now have distinct effects at ground level and overhead. Turn down Screen Effects for less motion.

Heavenfall gives a minute of warning. Once cancellation closes, the server can lift real blocks from loaded terrain. A fragment appears only when its source block was removed. Terrain protection and server settings still apply. Reduced motion hides the flying debris. The rank-10 crater can reach 200 blocks from the centre, so choose a spare world and keep the respawn point outside the crater.

Back up a world before enabling or testing Celestial Ruin terrain/block-entity destruction or placing opposed living forces.

## Performance model

- Active living-force chunks use capped rotating queues around players/entities rather than whole-force scans.
- Wards, spell fields, magic presences, body proxies, guardians, and named entities are dimension/chunk indexed with bounded fallback scans.
- Fields pulse on staggered schedules with hard per-tick entity/projectile budgets.
- Rings, runes, spirals, beams, and afterglows expand client-side from compact semantic packets.
- Body proxies share the smallest safe temporary ticket footprint; all travel tickets have deadlines and cleanup.
- Celestial Ruin persists coordinates and cursors but progressively loads only its 19×19 detonation area shortly before impact.
- Realm landmarks persist completion per site and build incrementally.
- Shadow planning, retrieval, learning, dialogue, and remote requests have independent hard bounds.
- Shadow and both guardian alignments share immutable per-level/per-cell observations for each server tick. Narrow firing lanes reuse only semantically complete captures, saturated prefixes cannot answer different bounds, and every selected UUID is re-resolved before live mutation. `/powers diagnose` reports query, hit, inspection, and cached-cell totals.
- Finite guardians persist only owner, task, archetype, and absolute expiry beside Minecraft's entity UUID. Owner/tier caps are reconstructed on load, expired or malformed records fail closed, and no navigation, targets, attributes, or index caches are serialized.
- Powered force-containment ceremonies share one hard 256-slot block-work cap across active dimensions under the current unanimous protection-policy snapshot. Both ceremony validation and block inspection consume bounded round-robin slots; repeated ward heartbeats are O(1) de-duplicated requests, protection denial remains absolute, and task counts above the cap cannot create an all-task scan.
- Ephemeral summons and visual entities are excluded from ordinary saves where appropriate.

Run `python3 -B scripts/continuous_party.py --name party01` from the repository root to keep two graphical clients and one dedicated loopback server connected through a single campaign. Use a fresh run name each time. The process uses a disposable world, grants both test players operator access and turns off ability costs and cooldowns. Keep port 25565 free. Add `--short` for the first two minutes of combat and a one-minute profile. Full runs include Shadow, all 22 innate and 11 crystal actions, 12 spells, realm transitions and a player-to-player shield test. The development server records action results in `build/continuous/party01/campaign`. An input without a matching success cannot satisfy the action-count check. This verifies activation separately from effect-specific assertions.

The isolated server suite also exercises the collision lifecycle for all 4,225 ordered combinations with three embedded players. After `./gradlew orderedInteractions`, use `python3 scripts/verify_multiplayer_matrix.py build/ordered-interactions.csv SERVER_LOG build/multiplayer-orders.csv` with the isolated OrderedMultiplayerGameTests log. The first column identifies the incoming cast and the second identifies the existing effect. Physical projectile collisions, screen rendering and the effects of individual powers need separate tests.

The separately attributed CI soak exercises 10/50/100 simulated players and asserts packet, particle, scan, field, queue, forced-chunk, tactical-decision, and Java-25 per-thread allocation budgets. `./test.sh restart-soak` runs an isolated 24-hour repeated-restart harness by default and writes `build/restart-soak/restart-soak-report.json`; it never opens the ordinary `run/world`. The opt-in connected-bot GameTest profiles 10, 50, and 100 embedded connections for 30 minutes each and publishes JFR/JSON evidence. Pass `-PpowersProfilePopulation=10`, `50`, or `100` to run one population in an isolated exact-build archive; omitting it retains the sequential three-population run. The accepted exact-build embedded and ten-rendered-client results are recorded in [the PERF-001 evidence report](docs/verification/evidence/2026-08-14-perf-001/README.md).

Repeated semantic sustain visuals are coalesced once per tick by observer, dimension, chunk, action, and phase. Physical collisions and lifecycle transitions never use this path, and a saturated coalescer fails open instead of suppressing new effects. On exact commit `b2bff00`, a real Fabric client capture reduced a duplicate-heavy burst from 64 to 1 packet and from 3,776 to 59 encoded payload-body bytes (98.438% for both) while the dedicated collision proof and all 85 GameTests passed. The exact report and logs are in [the PERF-005 evidence bundle](docs/verification/evidence/2026-08-14-perf-005-b2bff00/README.md).

Semantic geometry now uses a reusable primitive transform buffer, and each visual event caches only its bounded observer variants. The exact 25,600-operation PERF-006 profile reduced allocation from 7,587.795 to 95.653 bytes per operation (98.739%) while p99 improved by 61.078%; retained caches remained bounded, both Java 25 JFRs lost no data, and all 86 Fabric GameTests passed. Exact recordings and results are in [the PERF-006 evidence bundle](docs/verification/evidence/2026-08-14-perf-006-9d2d31a/README.md).

The exact PERF-012 mixed-AI scene uses separated, moving Shadow/guardian/target positions over four independent planning cadences. Shared snapshots reduced identical legacy entity inspections from 540 to 348 (35.56%) while retaining the former ordinary scan caps; all 95 live GameTests passed. Exact results and boundary cases are in [the PERF-012 evidence bundle](docs/verification/evidence/2026-08-14-perf-012-3baa5da/README.md).

PERF-014 replaced legacy remaining-lifetime guardian saves with a compact absolute-deadline schema. Compact/legacy loading, unloaded expiry, duplicate lifecycle callbacks, loaded owner/tier changes, malformed records, authoritative attributes, and unowned cap isolation passed 1,431 JVM tests and all 100 live GameTests. Exact proof is in [the PERF-014 evidence bundle](docs/verification/evidence/2026-08-14-perf-014-836e691/README.md).

PERF-016 reproduced cross-dimension starvation after 102 ticks with 30 catastrophic Overworld ceremonies, then replaced global first-level scheduling with bounded fair lanes and task queues. The accepted scene advanced the ordinary Nether ceremony in one tick, retained claim denial, passed 1,438 JVM tests and all 100 ordinary live GameTests, and has exact proof in [the PERF-016 evidence bundle](docs/verification/evidence/2026-08-14-perf-016-4f85042/README.md).

PERF-015 measures actual Minecraft 26.2 framed and compression-aware Magic/Beam/Shape packets before choosing a transport. Ordered same-tick tails batch only when the measured wire shape is smaller, saving 55.524% at 256 B and 79.489% at 8 KiB under the normal 256-byte compression threshold while keeping lead cues immediate and collision state separate. Exact results and live-client ordering proof are in [the PERF-015 evidence bundle](docs/verification/evidence/2026-08-14-perf-015-65401e7/README.md).

PERF-013 gives semantic magic three server-authoritative distance tiers. Near observers retain full authored density, mid-range observers retain the complete geometry at reduced density, and far observers receive recognisable event silhouettes plus restrained layered audio. Beam diameter, rune/spiral extent, event colour, timing, and collision authority never change with LOD; authorised distant particles use Minecraft's always-visible path only after a per-observer range decision. Celestial Ruin keeps its 100-block column and 6,000-block event reach while using bounded density, tiered ringing gain, and independent overlapping-event audio state. Exact unit, live-server, and rendered-client proof is in [the PERF-013 evidence bundle](docs/verification/evidence/2026-08-14-perf-013-a88a039/README.md).

## Datapack and integration surfaces

Datapacks can extend recipes, loot, tags, `powers:knowledge_entries`, Crucible eligibility, living-force immunity, artifact conjuration policy, and authored data registries without replacing server validation. Java integrations may register Crucible predicates. Save migrations preserve legacy artifact keys, inactive grimoire IDs, hidden item aliases, rank/loadout state, cooldowns, body sessions, landmarks, Shadow memory/learning, and Celestial Ruin events where supported.

The exact generated appendices are:

- [Item catalogue](docs/gameplay/item-catalogue.md): all registered item/block rows, roles, and acquisition status.
- [Rank catalogue](docs/gameplay/rank-catalogue.md): all 56 Light/Dark maze nodes and exact costs, depths, branches, prerequisites, and titles.
- [Innate levels](docs/gameplay/innate-levels.md): every rank profile and transformation.
- [Action catalogue](docs/interactions/action-catalogue.md): all 65 canonical magic actions.
- [Interaction matrix](docs/interactions/interaction-matrix.csv): all 2,145 unordered action pairs.
- [Lifecycle matrix](docs/interactions/lifecycle-matrix.csv): all 924 form/source/termination outcomes.
- [System catalogue](docs/interactions/system-catalogue.md): collision and runtime systems.
- [Requirement matrix](docs/verification/final-requirement-matrix.md): prompt-to-evidence coverage without claiming hashes prove semantic review.

## Verification status

See the [26.4 candidate checks and outstanding release gates](docs/verification/2026-12-13-minecraft-26.4.md) for this branch. Earlier results are recorded in [the 2026-08-11 verification report](docs/verification/2026-08-11-release.md), [bounded P2 ledger](docs/verification/2026-08-11-bounded-p2-acceptance.md), [Queue 1 ledger](docs/verification/2026-08-11-queue-1-acceptance.md), [connected-player profile bundle](docs/verification/evidence/2026-08-14-perf-001/README.md), [quest telemetry bundle](docs/verification/evidence/2026-08-14-prg-001-751b3bc/README.md), [semantic-FX coalescing bundle](docs/verification/evidence/2026-08-14-perf-005-b2bff00/README.md), and [FX allocation bundle](docs/verification/evidence/2026-08-14-perf-006-9d2d31a/README.md), not inferred from documentation hashes. The 24-hour restart soak remains an explicit elapsed-time gate and is not represented as complete.

The accepted [VFX-011 exact visual-audit successor](docs/verification/evidence/2026-08-24-vfx-011/README.md) binds the exact implementation/JAR to the 970-asset audit, all 90 inspected pixel pages, a fresh 971-frame gallery with every raw PNG and original emitted metadata retained, 2,211 explicit digest-bound decisions, and passing literal aggregates. Contact sheets and non-opened raw captures remain explicitly limited rather than inferred PASS. The historical provisional bundle is preserved independently.

The accepted [VFX-009 Light Realm sky evidence](docs/verification/evidence/2026-08-25-vfx-009/README.md) binds full implementation/evidence commit `e78bf8f01fc79d6e05838c083685d348c214502c` and POWERS JAR SHA-256 `80147beb0793e37bc19d49133d11bde57b4c9c07dfff5b80c32bce25ce15d074` to Java 25 Fabric and pinned Sodium 0.9.1+mc26.2 nine-row normal/reduced/fallback galleries, raw PNG digests, and 18 full-resolution visual decisions. The deterministic upward camera makes the large warm-white/gold radial rune/halo visible in normal mode; reduced motion keeps two large static lower-contrast silhouettes; closing the enhancement leaves the pure-white `STATIC_WHITE` fallback with no enhanced silhouettes. The gallery covers distances 4/12/24, a resource reload, and a rain-command row. That command succeeded, but Light Realm has no skylight and the client observed `weather=clear`, so this is not a rendered-rain claim. The pinned Sodium JAR remains outside Git in the immutable compatibility cache; evidence retains its name, version, size, SHA-256, source URL, loaded-mod log, config, and options receipts. No third-party resource-pack live matrix was captured: the untextured built-in pipeline and source/architecture checks support resource-pack independence, but are not visual proof.

The [VFX-005 rank-ten silhouette evidence](docs/verification/evidence/2026-08-26-vfx-005/README.md) binds implementation commit `562f092a1393cb05485499fbbfc9b6782ae9b5cc` to all 23 unique normal and reduced-motion silhouettes, a fresh exact 56-frame real-client gallery, 253 pairwise monochrome distinctions, opaque-wall and near-body safety, lifecycle continuity, and the passing literal aggregate. The retained evidence is checksum-bound and privacy-sanitized. Its independent acceptance review returned `READY`; the closure head passed literal verification and VFX-005 is integrated into and pushed on `main`.

The [VFX-006 casting-pose evidence](docs/verification/evidence/2026-08-28-vfx-006/README.md) binds compact server-authoritative `INVOKE`, `PROJECT`, `CHANNEL`, and `RELEASE` poses for Shadow, both artifact guardians, both Heralds, and First Vessel. Current exact-dimension trackers receive bounded semantic state only after committed actions; late tracking retains authoritative age, while terminal packets and UUID/sequence/world-epoch checks clear replay, expiry, interruption, entity-ID reuse, and reconnect safely. POWERS-only model adapters preserve vanilla locomotion and held items without a global humanoid hook or animation dependency. The checksum-bound schema-2 real-client gallery covers 48 style/pose/motion frames plus seven lifecycle/compatibility scenarios, including actual delayed delivery and server-driven moving locomotion. Server intake is hard-bounded to 64 attempts per tick, with eight terminal slots reserved beyond the 56-attempt start lane so start-lane saturation cannot suppress up to eight clears. The literal Java 25 aggregate passes 153 GameTests, 1,773 JUnit tests, and 195 Python tests.

The accepted [VFX-007 layered-audio evidence](docs/verification/evidence/2026-08-28-vfx-007/README.md) binds implementation commit `1e04d2c2534120a234ebba2d04229a6f44a240d1` to 16 semantic cues and 51 deterministic near/mid/far plus reduced-tinnitus assets. A dedicated server and two real clients produced 77 privacy-safe audit rows covering all 48 open-distance combinations, every obstructed cue, capped bursts, ordinary/reduced Celestial playback, and reload/reconnect/dimension resets; all 16 localized subtitles have retained screenshots. Delivery, payload construction, admission, coalescing, obstruction, missing-resource fallback, and headroom are bounded without changing gameplay. Independent review returned `READY`; the literal Java 25 aggregate passes 155 GameTests, 1,810 JUnit tests, and 218 Python tests.

The [QA-001 release-envelope infrastructure](docs/verification/task-qa-001-report.md) is implemented but QA-001 remains open. A schema-checked catalogue owns literal no-shell gates; typed validators bind exact test counts, soak duration, real-client profiles, retained visual bytes, compatibility artifacts, and explicit limitations to one verified commit. The manual-only GitHub workflow attests the runtime JAR, sources JAR, JSON envelope, and Markdown envelope with `actions/attest@v4`; it cannot push, tag, or create a release. The committed final evidence index uses the exact `@HEAD` token, which is resolved only after proving clean single-branch `main` and equality with `origin/main`.

Final operators run the catalogue through `scripts/release_gate.py`, build the envelope with `scripts/release_envelope.py --mode final`, and dispatch `release-envelope.yml` with the full release SHA plus `config/release/qa-001-evidence.json`. After downloading the bundle, run all four generated `gh attestation verify <subject> --repo james8464/powers-mod` commands. A tag is permitted only after every subject verifies; infrastructure presence or workflow-artifact upload is not acceptance.

Source quality is executable rather than hash-inferred. The audit parses comments separately from literals and uses the JDK syntax tree for annotated public-type declarations, callable integration APIs, and externally visible behavioural owners. It rejects unfinished markers, mechanical narration, unsupported certainty, undocumented contracts, wildcard/debug shortcuts, oversized files, and near-limit source units with multiple real public owners. Package-private/private helpers remain internal, interface member types retain Java's implicit-public semantics, and only exact `Override`/`java.lang.Override` annotations inherit a callable contract. The exact [Java source manifest](docs/quality/code-audit.md) identifies the reviewed bytes and public type contract; focused behavior tests remain the proof of semantics.

Useful checks:

```bash
./test.sh doctor
./test.sh check
./test.sh gametest
./test.sh soak
./test.sh restart-soak
./test.sh client
./test.sh server
```

The server suite runs each registered case in a fresh Fabric process. CI partitions the same sorted inventory across twelve jobs and retains each transcript. Use `./test.sh gametest --list` to see the IDs or add `--test-id ID` to reproduce a single case. The separate `./test.sh gametest-shared` command exercises all fixtures together for diagnosing shared-state interference.

The generated [manual acceptance checklist](docs/verification/manual-acceptance-checklist.md) covers every registered action, item, entity, screen, and command. Earlier campaign results apply to the builds they identify. The 26.4 manual review remains open. Current P0/P1 closure evidence and deliberately pending duration gates are recorded in [the P0/P1 acceptance ledger](docs/verification/2026-08-11-p0-p1-acceptance.md).

## Lore and design boundary

The Luminous Concord seeks perfect order through healing or erasure. The Hollow Court dissolves identity into Darkness. The Amethyst Covenant contains both extremes. The Archivists of the Between preserve memories either force would overwrite. The First Vessel is their failed dual-force experiment; the Heralds are conscious verdicts; Shadow is a helpful reflection whose advice always carries a quiet self-serving pull toward Darkness.

This cosmology keeps the large-scale Light-versus-Darkness atmosphere that inspired the project while using original factions, places, artifacts, mechanics, and dialogue.

## Licence

Source code is available under the [MIT Licence](LICENSE). The [adapted community maps and author credits](src/main/resources/monuments/CREDITS.md) are distributed separately within the JAR under [CC BY-SA 4.0](src/main/resources/monuments/LICENSE.md).
