# Field guide to powers and counterplay

## Penumbra checks

- Carry one amethyst shard or stand within six blocks of a cluster. Try a power key, sword and spell. Amethyst should stop them even in testing mode. Empty your cursor, equipment and inventory into a chest, then move clear. A powered ward reaches twenty blocks.
- Reveal Shadow near active Darkness. Watch him recover one heart per quarter second after a hit. Pure Light or amethyst interrupts healing. Ask **Shadow, are you hurt?** or **Shadow, why can’t I cast?**. With Shadow close and following, let a skeleton shoot at you. He can raise a ward before the first hit, with thirty seconds between rescues.
- Visit freshly generated areas of the two realms. Turn up Music for the separate scores. A native fighter gains 20% melee damage, four armour points and 15% knockback resistance in the matching realm.
- Test Heavenfall in a disposable world. Expect an extended whiteout and a high ringing note. Use the reduced flash and tinnitus controls before casting if you prefer less intense effects.

## Set up the Shadow Sword or Heavenly Partisan

Darkness players wield the **Shadow Sword**. Light players wield the **Heavenly Partisan**. Each weapon has its own wheel. Testing mode lets you try either weapon while keeping their catalogues distinct. In normal play, check rank, energy, cooldown, target and consent before casting.

1. **Sneak and use** to open the wheel. Click **Catalogue** or press Enter in the centre. Releasing Shift there keeps the wheel open. Innate powers, crystal powers, relics and spells share one list, strongest first. Read down each column or type a name to search.
2. **Equip one action** by double-clicking it, or select the row and click **Equip action**. Press Enter on a focused result to equip it. Use the sword normally to cast. Equipping leaves your eight saved slots alone.
3. **Change the wheel** by selecting a row and clicking a numbered slot below. With the row focused, the number keys work too. If the action already occupies another slot, the two swap. Press Escape to inspect the saved wheel.
4. **In combat**, left-click a wheel icon or press 1–8 to equip. Right-click an icon to cast its crouching version immediately. Recast a held rite to end it. By default, releasing Shift over a power selects it. The optional release-to-cast control changes this to an immediate cast.

In a disposable PvP world, have both players run `/powers consent teleport allow` to test forced movement. Use `/powers consent teleport deny` to opt out again.

For a first duel with either blade, try **Forcefield, Lightning Strike, Speed Burst, Ice Manipulation, Energy Beam, Red Grip, Time Freeze, Last Thread**. With the Partisan, swap Ice Manipulation and Energy Beam for **Hearth Sanctuary** and **Life Bloom** to rescue an ally. With the Shadow Sword, equip **Dispel** and **Unbinding** to break through defences.

For a stationary armoured target, stand where it should appear and run `/powers testing actor spawn profile 10,darkness,false,true,false,fireball`. The six fields are rank, alignment, consent, armour, mobility and action. Set mobility to `true` for an opponent that can fight back. Use `/powers testing actor spawn Sparring` for a named opponent with the default settings.

## Infection and purification

**Stay in the Dark Realm.** Stand within two blocks of a Darkness player when they use the Dark Crystal. Your body stays behind. After three lived Minecraft days in the mindscape (72,000 ticks, about an hour at 20 TPS), Darkness takes root. Listen for a second heartbeat after each day and a warning with one minute left. Sleeping, changing the time and logging out add no time. A disconnect preserves your progress until your next visit. Leave voluntarily with `/powers return` to clear it. You need no crystal to leave.

**Use the blades.** Each rite needs rank 8, 9 or 10 on the matching path. Sneak and use the weapon, open Catalogue, search for the name below and equip it.

| Weapon | Action | Target |
|---|---|---|
| Shadow Sword | Darkness Infusion | A player without Darkness |
| Heavenly Partisan | Purification | A player with Darkness |

1. Aim at the player from within 24 blocks. Use once per bolt. The wheel’s cast option counts as the first bolt. Holding use does not repeat. A pulse normally costs 12 energy with a six-tick base cooldown.
2. Land 30 bolts on the same player. Keep the same action and weapon ready. Each wielder builds their own charge. A gap longer than four seconds breaks the rite. The target can turn or look up. Stepping off the mark breaks it even if they step back.
3. A forcefield takes the hit and clears the charge. Even the strike that breaks a ward cannot count toward conversion. Walls, protected ground and amethyst can prevent a strike. Ordinary lightning, weather and other powers add no charge. Ritual lightning neither ignites nor damages the target.
4. At Darkness ranks 8–10 the target’s Shadow can cancel Purification through a carried Shadow Sword, even when dismissed. Without the sword he warns the player privately to move. Returning the sword before the last bolt can still save them.

A first infection wakes Darkness rank 1. Purification restores your Light path. Both paths keep their earned ranks and their own energy pools. Check your power slots again after a change. On a fresh test server, an operator can seed the first carrier with `/tag @s add darkness`. To test a rite without rank or energy limits use `/powers testing on`. Testing still requires 30 separate strikes.

## Borrow a body

Aim at a mob or a player of equal or lower rank. Cast **Vessel Possession** or use **Dreamwalking** on the Blue Crystal. A willing player can use `/powers consent possession allow` or `/powers consent dreamwalk allow`. A summoned Shadow can break a hostile link even when the server permits it.

| Control | What happens |
|---|---|
| Move, turn and jump | Steer the host. Your own body stays where you cast. |
| Left click | Strike a visible target within the host’s reach. |
| 1–9 or scroll | Select a slot on a player’s hotbar. Their previous slot returns when the link ends. |
| Use | Block, draw and release a bow, operate a crossbow, ready a spear or trident, use a combat crystal in its current mode, or cast the equipped sword or Partisan action. On a mob, this ends control. |
| V, X, C | Cast a player’s three equipped powers with your usual keybinds. Watch the host’s energy and cooldowns in the overlay. |
| Sneak + use | Return from a player. Either participant can also run `/powers return`. |

The host pays for casts, ammunition and durability. The link grants combat actions only. You cannot move inventory items, eat the host’s supplies, open another mind link, stop global time, start a catastrophe or fill in a destination menu. Returning cancels unfinished charges and switches off sustained powers you started when safe. If you leave a shrunken host under a low ceiling, they can restore their size in open space. A slain host sends you back under Divine Wrath.

**Darkness bites back.** Damage hits your abandoned body on the first occupied tick and once per second, even if you stand still. A player costs 2.5% of your maximum health plus 0.5% per Darkness rank. An infected mob costs 5%, the Dark Herald or a revealed Shadow 10%, and the First Vessel 15%. A forcefield can absorb this at the cost of integrity. A broken ward leaves the next pulse exposed. Looking through a view-only camera causes no backlash.

## Give Shadow a target

At Darkness ranks **8–10**, carry the Shadow Sword and call Shadow. Dropping below rank 8 dismisses him. A hidden Shadow can stop an attack on your mind. Keep a revealed Shadow within 24 blocks. After he spends 600 energy on a save, he can stop follow-up attempts for one second. Count eight seconds from the first save before trusting him to do it again. Listen for his warning if he is too weak or suppressed.

Say **shadow, come** and **shadow, reveal**. Aim at a mob and say **shadow, attack that mob**. Try **attack the closest zombie** while looking at a different one. Without a name or a sighted target, **attack a mob** favours a nearby hostile.

A revealed Shadow fights back against a melee attacker or the shooter behind a projectile. A direct order takes priority. To switch, say **shadow, hit what attacked you**. Say **shadow, stand down** to break off, or **shadow, hide** to withdraw him from physical combat. A new hit can restart a fight.

## Innate powers

Use **V**, **X** and **C** for your three innate slots. **B** opens progression. The same action can feel different through the sword. Rank and upgrades affect reach, capacity and duration.

| Power | When to use it | Counter or limit |
|---|---|---|
| Forcefield | Raise it before a volley. Nearby allies get separate shells. Watch the impact ripple and return fire. | Keep landing hits until it breaks. The breaking hit is absorbed. Crouch to decline a shared shield. |
| Lightning Strike | Aim at a flier’s body or the Wither’s outer heads. Hit a wet group or strike Event Horizon with teammates. | Shelter under a roof. A rod grounds a chain. Spread out. |
| Fireball | Chip a wall or floor with a quick shot, or crouch-cast to park a shot, cast standing to charge and crouch-cast again to launch. | Punch it back, raise a ward or move behind cover. |
| Thunderclap | Aim at a charging group or up at a flier. The pressure wave knocks enemies back, deflects shots and shatters frost. | Solid cover stops the wave. The centre hits hardest at close range. |
| Energy Beam | Cast once to fire twin eye beams. Track a target to build heat or ignite a block face. Recast to stop. Sneak on the first innate cast to mend a ward instead. | Firing costs 18 energy per second after startup. Break sight or raise a ward. Water turns the heat to steam. |
| Void Beam | Line up several targets in a passage and deny the route with the scar. | Step sideways while it charges. Avoid walking back across the scar. |
| Starfall | Aim at a creature to land the first star at its height. The rest fall across the area. | Leave the marked area while the constellation forms. A roof catches impacts. |
| Telekinesis | Aim at one creature or player to lift it. Look to steer, sneak to pull it closer or sprint to extend your reach. Recast to throw. Sneak and recast to drop it. | Players can be held for up to three seconds. A ward or loss of movement consent breaks the grip. Major bosses take a weaker shove. |
| Breezy Bash | Lift a group away from a teammate. Aim the follow-up where they come down. | Stay outside the initial capture and use movement protection. |
| Speed Burst | Dash across the line of a beam. Save an unlocked second step for the return. | Put a solid obstacle across the dash and aim at the exit. |
| Super Speed | Circle a slower opponent and cut off their retreat. | Force a narrow turn or draw the runner into water. |
| Flight | Scout a safe landing, rise above a melee or approach Starfall's target from the side. | Keep a roof between you and the flier. Land before losing the flight grant. |
| Teleport | Escape to safe coordinates or seek a uniquely named target. Guard the departure during the delay. | Dimensional Anchor can block travel. Unsafe destinations and ambiguous names fail. |
| Size Morphing | Shrink to scout or grow in an open arena. Return to normal to reduce upkeep. | Confined spaces restrict growth. Larger deviations cost more energy. |
| Invisibility | Slip past a lookout and approach from a second angle. | Watch movement and use area attacks. An eclipse can reveal hidden bodies. |
| Time Freeze | Stop time to reposition around a dangerous volley. Release it before exhausting your energy. | The freeze affects every dimension. Use cover before it starts and expect projectiles to resume. |
| Vessel Possession | Take control of an eligible host to cross hostile ground. Leave a guard beside your body. | Amethyst, consent rules and resistant hosts limit control. The body remains vulnerable. |
| Astral Projection | Scout a cave junction while a friend protects your return point. | Right-click to return, or use `/powers return`. Opponents can find the body you left behind. |
| Energy Drain | Siphon energy from players or vitality from mobs. With the innate power, crouch to offer energy to another player. | Hold crouch for eight consecutive ticks to resist a hostile drain. Break the tether. |
| Ice Manipulation | Freeze a patch of exposed stone or earth, cross water on frosted ice or harden lava. Freeze an enemy and follow with Thunderclap for extra damage. | A ward catches the hit. Heat breaks the frost and restores brittle armour. |
| Plant and Healing Acceleration | Grow a crop at your aim. Crouch-cast to heal yourself and nearby players after a fight. | Separate from enemies before healing. The close-range pulse can help them too. |
| Double Health | Turn it on before taking the front line. Heal into the extra capacity. | The initial heal has a ten-second lock. Turning it off preserves your health percentage. |

**Catch a volley with Telekinesis.** Aim away from living targets and cast. For five seconds you can catch up to eight approaching shots. Turn to aim and cast again to send them back together. Sneak and recast to let them fall. With a blade, right-click the wheel icon for the crouching cast. Your own shots, tridents, fishing hooks and ender pearls pass through.

## Crystals

Use the crystal in hand. Sneak-use Orange or Blue to change modes. Sneak-use Yellow to pick a size and Rainbow to open its wheel. Realm travel leaves a vulnerable body, so put the departure point somewhere defensible.

| Crystal and action | Practical use | Counter or limit |
|---|---|---|
| Red · Inferno | Move the burning area with you along a choke point. | Keep your distance or gain height. The fire can catch nearby companions. |
| Orange · Cloning | Send echoes into a crowded fight while you reposition. | Fight in tight quarters where fewer echoes can fit. They expire. |
| Orange · Creativity Manifestation | Raise a shelter, crossing or lookout on a clear site. Look up steeply and sneak-use in building mode to reopen the plans. | The building needs room and terrain permission. Scout the footprint first. |
| Yellow · Size Shift | Take a small form for speed and jumping or a giant form for strength and knockback resistance. | Dismount first. Leave enough room for the full body and its path. The change is temporary. |
| Green · Life Bloom | Rally wounded players for healing, regeneration and absorption. | Recent attackers and rival teams miss the blessing. Exhaustion and Amethyst Poisoning persist. |
| Blue · Chrono Stop | Halt the world to escape a swarm or regroup before a volley resumes. | Recast to release early. It lasts at most a minute and cannot stack with another time stop. |
| Blue · Dreamwalking | Steer a host and use its equipment. Sneak and use to leave a player, or use to leave a mob. | A guarded or amethyst-protected host can deny entry. Guard your own body too. |
| Indigo · Middleworld Gateway | Bring nearby companions to the realm between for exploration. | Agree on the meeting point before leaving. Use the crystal again to return. |
| Violet · Soul Link | Catch at least two foes together and hit the easiest one. The largest fresh wound spreads to the others. | Spread out before the link forms or use Soul Dust with Purification Circle to sever it. |
| Rainbow · Sevenfold Convergence | Carry Inferno, Cloning, Size Shift, Life Bloom, Chrono Stop, Soul Link and Middleworld in one item. | Orange's building plans and Blue's Dreamwalking need their own crystals. Changing modes cannot erase a cooldown. |
| Light · Light Realm | Explore luminous districts and prepare a route to the Light Herald. | Keep the return body safe. The matching crystal handles return. |
| Dark · Dark Realm | Explore corrupted districts and scout the Dark Herald's territory. | Travel with a lookout and keep a way home. See [realm navigation](waystep.md). |

## Grimoire spells

Sneak-use a book, select a ritual, then **Prime this ritual**. Use the book standing to cast. Hold special ingredients in the off hand throughout the channel. A successful hit, movement or loss of a required target can interrupt a channel.

| Book and spell | Practical use | Counter or limit |
|---|---|---|
| Celestial · Soul Compass | Look through a uniquely named target's eyes to scout a route. | Duplicate names, consent and amethyst can deny sight. Protect your stationary body. |
| Celestial · Augury of the Living Sky | Check weather and approaching magical hazards before committing to a long ritual. | The report only knows loaded surroundings. An uncertain reading doesn't guarantee safe travel. |
| Celestial · Cartographer's Star | Search with `biome <id>`, `structure <id>` or `landmark <name>`. Bring Teleport for a known, safe destination. | Unknown, ambiguous or inaccessible targets can fail. |
| Celestial · Heavenfall | Mark exposed ground to force a siege line to scatter. Clear your own team before the countdown. | Interrupt the initial channel. Once the strike locks, evacuate. |
| Deepbound · Dimensional Anchor | Bind a fleeing player before they teleport. With an Ender Pearl, aim at a floor for **Falling Orbit** to lift and scatter targets. | Break sight during the channel. Dispel can remove the anchor. Cover blocks the orbit's reach. |
| Blighted · Blood Reading | Check health, armour and ward strength before committing a costly strike. | Break sight or deny the reading through target protection. |
| Blighted · Grave Recall | Retrieve the location and dimension of your last death, then prepare a safe approach. | It needs a recorded death. Scout before teleporting back. |
| Verdant · Purification Circle | Cleanse allies. Use Soul Dust or a bound runestone for link removal, Blood Dust or a dark runestone for corruption relief. | Each cast applies one mode. Amethyst Poisoning survives ordinary cleansing. |
| Verdant · Verdant Tending | Regrow plants, hydrate farmland and extinguish fires after a raid. | Work in loaded, permitted terrain. Use the moss variation below for broken earth. |
| Verdant · Hearth Sanctuary | Aim at one player to give a ward, or aim down for separate wards on a nearby group. | Crouching declines the gift. Moving beyond reach breaks targeted delivery. |
| Abyssal · Ward-Breaking Ritual | Dismantle a powered amethyst ward before a magical push. | Obstruct the ward or interrupt the channel. Claims still protect it. |
| Abyssal · Dispel | Remove an eligible temporary field or strip effects from a target. | Inspect the field name before release. A targeted dispel can also remove beneficial effects. |

## Astrolabe rites

Choose with **H** and cast with **J**. Hold J for Hour Tide, Red Grip and Ember Eyes. Release to finish. Rank numbers below apply to the Astrolabe.

**With the sword**, recast those three rites to finish them. For Red Grip, recast to throw the mob, sprint and recast to rend it, or right-click the Red Grip wheel icon to crush it. Scrolling changes the distance only while holding the Astrolabe cast key.

| Rite and rank | Practical use | Counter or limit |
|---|---|---|
| Red Grip · 2 | Hold a target, scroll to change distance, left-click to crush, right-click to rend or release to throw. | Break sight, get beyond the tether or use a ward. |
| Tremorsense · 2 | Stand on solid ground to detect hostile footsteps below a mine or base. | It senses monsters. Don't rely on it to find another player. |
| Ember Eyes · 3 | Sweep a sustained gaze through enemies and cut a path through trees. | Block the line with cover or a ward. |
| Magnetism · 3 | Bind a lodestone to pull incoming arrows away from defenders. | Switch to melee or break the lodestone. Lightning can exhaust its charge. |
| Unbinding · 4 | Disintegrate an ordinary creature. Crouch to sweep a group. | Tough targets, players and shielded enemies resist the execution. |
| Reclamation · 4 | Repair recently scarred ground before rebuilding a road. | The memory lasts two minutes. Occupied cells and fresh construction are left alone. |
| Hour Tide · 5 | Advance the Overworld clock to bring sunrise. Release when the light is right. | A paused clock or another active time controller prevents the advance. |
| Stillstride · 5 | Slip through nearby mobs and moving shots. Recast to stop. | A blocked exit is still dangerous. Plan the route before starting. |
| Last Sanctuary · 5 | Anchor protection to a bell during a raid. It shelters villagers and mends matching wards. | The reserve runs down. Strike the bell with Lightning to recharge it, or break the bell to end it. |
| Worldweave · 6 | Change the local biome. Crouch for the seasonal alternative. Recast within a minute to reverse it. | This changes the biome, leaving existing buildings intact. Only permitted loaded ground changes. |
| Hollow Print · 6 | Catch an ordinary wild mob against a wall or floor to leave its imprint. Crouch to sweep several. | Named, tamed or mounted creatures and player-built golems resist the finishing effect. |
| Sundering · 6 | Split natural ground and disrupt a grounded foe's bow or block. Crouch to disrupt without digging. | Jump as the fault reaches you or raise Forcefield. Worked stone arrests the cut. |
| Last Thread · 7 | Mark a safe position before entering danger. Recast or take a qualifying lethal hit within a minute to retrace your steps. | Keep the return space clear. A blocked or invalid destination can spoil the return. |
| Stormheart · 7 | Take flight under storm power, recast to dive or crouch-recast to land. | Move under cover and separate from the dive target. |
| Event Horizon · 7 | The pull grows from 22 to 32 blocks and includes you. Raise a ward first. Keep friendly builds clear. | Several players can aim ordinary Lightning Strike at its visible core. Strike early and repeatedly. Mature wells take more hits. |
| Great Silence · 8 | Bind an amethyst block from a distance to suppress hostile magic nearby. | Leave the area, destroy the block or wear it down with Lightning. |

**Book alternatives.** Use Dimensional Anchor with a Nether Star aimed at the top of a block for Event Horizon, a compass aimed at a lodestone for Magnetism, or an Echo Shard aimed at an amethyst block for Great Silence. Verdant Tending with a moss block invokes Reclamation. Hearth Sanctuary with a bell in hand aimed at a placed bell invokes Last Sanctuary.

## Artifact arts

Both blades carry Celestial and Deepbound spells, including Heavenfall. Both carry Event Horizon, the shared innate powers and the coloured crystal powers. The two realm gateways belong to their matching blades.

| Weapon | Exclusive innate powers | Exclusive spells and rites |
|---|---|---|
| Shadow Sword | Void Beam, Energy Drain | Blighted and Abyssal spells, Hollow Print and Unbinding |
| Heavenly Partisan | Starfall, Plant and Healing Acceleration | Verdant spells and Reclamation |

A Shadow Sword melee hit gains **10% of its base damage per Darkness rank**, up to double at rank 10. Attack cooldown, critical hits and armour still apply. Darkness Infusion and Purification each require rank 8 on their own blade. See [infection and purification](#infection-and-purification).

### Shadow Sword arts

| Art | Practical use | Counter or limit |
|---|---|---|
| Call the Hollowed | Place a Darkness guard around an exposed caster. | Draw guards away from the objective. Summons have a cap. |
| Blight Ground | Seed living Darkness around your position to start a spreading front. | Cut spreading branches off from their roots or use corruption relief. |
| Nightfall Dominion | Sustain a close-range assault with strength, resistance and withering pressure. | Leave the aura and make the caster spend energy chasing you. |

### Heavenly Partisan arts

| Art | Practical use | Counter or limit |
|---|---|---|
| Call the Radiant | Bring sentinels into a fight before starting a vulnerable channel. | Separate the summoner from the guards or force the fight elsewhere. |
| Consecrate Ground | Seed Pure Light around a foothold to contest spreading Darkness. | Defend the roots while the front spreads. It needs valid exposed ground. |
| Covenant Chain | Target an ally to share incoming wounds or tether an enemy to restrict its escape. | Breaking sight or exceeding the tether range ends hostile control. The supporter takes real damage. |
| Daybreak Wave | Face a hostile group to clear projectiles and strike exposed threats while cleansing allies. | Use solid cover or flank the cone. Amethyst Poisoning and Exhaustion survive ordinary cleansing. |
| Heaven Gate | Open a temporary route between your position and a safe exit ahead. Step away after crossing to avoid a return trip. | Only the owner's proximity triggers travel. Guard the exit and watch for nearby passengers. |
| Solar Firmament | Hold a choke point for eight seconds with a field that repels threats and supports allies. | Break sight to the field centre or withdraw beyond its 24-block radius. |
| Second Dawn | Arm one lethal-hit rescue before a boss fight. | It expires after five minutes or one rescue. Falling into the void bypasses it. |
| Host of Heaven | Establish a foothold with two elite sentinels, a field and spreading ground cover. | Pull back from the field, then separate the guards. Summon limits still apply. |
