# POWERS

**Minecraft Java 26.4.1 · Fabric · 1.0.9**

When the Unseen erased a bridge, the ferryman still took fares. He could remember the crossing. His shadow could put it back. What he couldn't teach it was where one person ended and the next began.

Start with **three innate powers**. Follow the traces of a lost town across three realms, learn magic from crystals and grimoires, and decide what to do with the infection that gave you Shadow.

[Seven watch posts](docs/quality/bookbinder.md) · [Hub workshops](docs/quality/ferry-street.md) · [Install](#install-and-play) · [Controls](#controls) · [Story](#the-fall-of-bellwake) · [Campaign](#campaign-walkthrough) · [Realms](#realms-and-travel) · [Bosses](#bosses) · [Infection](#infection-and-purification) · [Ranks](#ranks-and-energy)<br>
[Innates](#innate-powers) · [Crystals](#crystals) · [Spells](#grimoire-spells) · [Astrolabe](#astrolabe-rites) · [Swords](#mythic-weapons) · [Shadow](#shadow) · [Combat](#combat-and-counterplay) · [Items](#items-and-crafting)<br>
[Commands](#commands) · [Server settings](#server-settings) · [Development](#development-and-verification) · [Reference tables](#reference-tables)

## Install and play

| Requirement | Version |
| --- | --- |
| Minecraft Java Edition | 26.4.1 |
| Fabric Loader | 0.20.1 or newer |
| Fabric API | 0.170.0+26.4.1 or newer |
| Java | 25 |

1. Install Fabric Loader. Put Fabric API and **one** POWERS JAR in the `mods` folder of the host and every connecting client. Use matching mod versions.
2. For solo play or a dedicated server with local Shadow dialogue, choose one [host edition](#dialogue-setup). Both bundle their model. Joining players can use `powers-1.0.9.jar`. The smaller JAR also runs standalone with offline commands, tactical AI and fixed game knowledge.
3. Back up an existing save before upgrading. Use fresh chunks for the current realm builds. Keep the 26.2 branch in a separate instance.

**Before casting** · Heavenfall can kill players thousands of blocks away and permanently excavate terrain. Event Horizon grows until players collapse it. Use a disposable world for these tests. Heavenfall includes an extended whiteout and high ringing tone. Enable **Hide Lightning Flashes**, lower **Screen Effects** and set `"reducedTinnitus": true` in `config/powers-client.json` to reduce those effects.

**Survival access** · You can craft the crystals and find the books. A server with no Darkness bearer needs an operator to seed the first one. Both mythic weapons require Creative or an operator. The full campaign needs someone with access to the First Vessel encounter. [Setup commands](#commands)

## Controls

You receive **POWERS: First Awakening** and three different powers on first join. A full inventory drops the book at your feet. The HUD shows your three slots on the right and energy above hunger. Keys can be rebound.

| Input | Action |
| --- | --- |
| `V`, `X`, `C` | Cast a slot. Sneak while casting for a supported alternate use or selector. |
| `B` | Open your Rank Maze, unlock nodes and choose a title. |
| `H` or hold Pick Block | Open the Astrolabe. Click a rite or use arrows and Enter. |
| `J` | Cast the selected rite or trigger its follow-up. Hold for Hour Tide, Red Grip or Ember Eyes. |
| `G` or `shadow, come` | Call Shadow when eligible. |
| Use | Cast the selected book, crystal or weapon action. |
| Sneak + use | Choose a grimoire page, crystal mode or weapon wheel. Sneak + scroll cycles weapon favourites. |
| `/powers slots` · `/powers bellwake` · `/powers return` | Check your loadout, read your journal or return from a projection. |

## The fall of Bellwake

The milestones stood in open sea. The **Unseen** had crossed three towns out of the world. They could erase even the idea of a bridge. No one could see them, but a house they took left its shadow on the snow until dusk.

At the **Sunken Orrery**, the ferryman set seven crystals into the clock. He split daylight seven ways, cut his shadow free and pressed it into the marks on a copper fare. By one o’clock the lost bridge was back. At midnight smoke curled from the chimneys of a town that no longer existed. The gaps in the restored streets showed exactly where the Unseen stood. The first bearer had made **Darkness**.

<details>
<summary><strong>Full history and ending spoilers</strong> · the infection, the four claims and the missing name</summary>

Every door in the restored street opened with the ferryman’s key. A girl lost a tooth. It grew back by morning, then grew again in her mother’s mouth. A list of missing people passed from a child’s sleeve to her skin and up the washing line into every shirt. Darkness had learned to copy the living.

The ferryman let it enter his blood so his family could find him. He tried to seal the breach while carrying both forces. The seven stones heard a thousand heartbeats in one hand. They tore free. Every mirror in Bellwake showed his face. The Hollow Court named what remained **the First Vessel**.

| The four claims | What they did |
| --- | --- |
| Luminous Concord | Stopped Bellwake’s last perfect minute. Pure Light restores the pattern it remembers, even if that means erasing what changed. The Aureate Witness enforces its verdict. |
| Hollow Court | Cut the names loose. To the Court, surrendering a separate identity ends the pain of losing it. The Veiled Regent rules its recovered streets. |
| Amethyst Covenant | Seven hands bled from one prick when the pact was signed. The Covenant discovered how to silence magic and crystallise the two forces. |
| Archivists of the Between | Kept both versions of the crossing. The wake of a ferry sailing between two versions of the same river became the road through Middleworld. |

The sky sank low enough to scrape Bellwake’s weathervane. Iven, the bellkeeper, rang once to warn the town and again to guide it home. When the Vessel’s one borrowed heartbeat began to fail, Iven lent it another. The Vessel opened both hands and hid **twenty-three acts of mercy** in the sky where the Unseen could never rewrite them. By dawn the town had vanished.

**Mara wrote twenty-two names.** Her last line stayed blank. Iven was still inside the Vessel, pulling a rope worn smooth by centuries. The game gives you 22 playable innate powers. The missing name is a mystery to solve with any one of them.

Seven shadows left the archive with the bearer. An eighth stayed at the door. By the time Darkness reaches its last three ranks, the infection has practised being you for long enough to answer back. Shadow remembers the crossing and wants to hear a mortal give the sky an order. When he asks you to answer the third bell, he has his own reason.

**The third bell** sounds through the power you choose. Iven lets go of the rope and his name stays on the page. A voice asks whether everyone got across. The end depends on three decisions. A boy grows a year older or stays eight. He knows his neighbours by their names or their secret knocks. A boat comes home or a new harbour opens. A girl whistles three notes and a man answers with the fourth. If you launched the ferry, Shadow asks who brought him the empty boat.

</details>

## Campaign walkthrough

1. **Wake a star.** Use an innate successfully. Hover over the journal message or click it. `/powers bellwake 7` through `10` collect your stars. Cast while infected to keep the second account even after cleansing. Hold any crystal in either hand and run `/powers bellwake` to read its inscription.
2. **Find twelve memories.** Visit each coordinate below in **both** Light and Darkness. Either order works. The journal gives coordinates for missing halves. Each matched pair reveals a chapter. The journal records your rank paths. The six memories are echoes on the plain. You do not need to find a building.
3. **Read the two ruins.** Complete the Orrery and Registry in either order. Bring paper, a brush, a torch or lantern, a bell and one usable innate. Ask `Shadow, tell me about Bellwake`, then `go on` or `where is Iven?`. The journal works without Shadow.
4. **Cross to Middleworld.** Read *The Eighth Shadow* at `8, 65, -108`. The ferryman’s child recorded the history of the stones on the reverse. After both ruin choices and all twelve memories, complete the Last Ferry.
5. **Choose your answer carefully.** Once the twelve memories are complete, the first successful innate cast **anywhere in Middleworld with a bell in your off hand** permanently records your answer. The archive clue below can be that cast. You keep the bell.
6. **Face the First Vessel.** Finish the ferry decision before Last Covenant for your two returning blessings. Remain within 128 blocks at victory after answering the bell. Return to the Last Ferry’s compass rose and read the final inscription. Ask Shadow what became of the ferry.

| Journal page | Paired memory | X, Z | Light / Darkness paths | Chapter |
| --- | --- | --- | --- | --- |
| 1 | Archive | 36, 8 | `might_1` / `fang_1` | The Unseen |
| 2 | Labyrinth | 22, 32 | `motion_1` / `mist_1` | The wager |
| 3 | Shrine | −6, 32 | `insight_1` / `echo_1` | The casting |
| 4 | Settlement | −20, 8 | `ward_2` / `hex_2` | The infection |
| 5 | Font | −6, −16 | `veil_2` / `shroud_2` | The rejection |
| 6 | Herald Court | 22, −16 | `communion_2` / `hollow_2` | The echo |

### The three ruins

Use `/powers bellwake journey` for directions. In each realm, find the compass rose at **280, 65, −264**. In Light and Darkness use Waystep to reach the Palace or Castle and follow its main aisle. Step on the rose or use `/powers bellwake read`. Follow the clues in order, then return to the rose. Pick **1 or 2** in chat. Each choice is permanent for your player and gives an immediate two-minute blessing.

| Site | Clues | 1 | 2 |
| --- | --- | --- | --- |
| Light · Sunken Orrery | West, hold paper at the kite loom. East, look straight up at the telescope. North, cast an innate below the pendulum. | Start the clock. The children grow and the infection spreads. **Slow Falling** | Hold the minute. The swallow and the first black root freeze in place. **Resistance** |
| Darkness · House of Unwritten Names | East, empty both hands at the scales. West, crouch at the burnt ledger. North, cast an innate below the broken bell. | Restore the names. Families and the Court can read them. **Night Vision** | Seal the names. Families invent their own signals. **Speed** |
| Middleworld · Last Ferry | West, hold a light by the mooring. East, look up at the shattered lens. Reverse those two if you held the minute. North, cast an innate with a bell in your off hand at the archive. | Launch the ferry. The survivors sail home with whatever followed them. **Water Breathing** | Spend the keel on a beacon for the next lost city. **Regeneration** |

**Optional archaeology** · Brush each metal plate at Y 64 for about a second. West is `212, −264`, east `348, −264` and north `280, −332`. Each trio yields a book. *The Lost Span* records the bridge, *The Second Fare* shows a coin copying the cut of a knife, and *Last Watch* tells how one lamp burnt out twice. The family signal was three short flashes for a passenger, one long for family. The far bank shone all night.

## Realms and travel

The hub is at **8, 8**. Coordinates below are X, Z. Follow the decorated roads at Y 65.

| Realm | Key and hazards | District gates |
| --- | --- | --- |
| Light · `powers:light_realm` | Light Crystal. The Concord holds a single instant of noon. Stay within 1,120 blocks of the hub. | Palace approach `280, −2` |
| Darkness · `powers:dark_realm` | Dark Crystal. A Darkness bearer must lead the crossing. The black stone here is dormant. Stay within 1,792 blocks. | Castle approach `280, −525` |
| Middleworld · `powers:middleworld` | Indigo Crystal or Rainbow’s Middleworld mode. The Archivists enforce a truce. Your body outside can still be attacked. | The Witness `8, 155` · Spire Islands `428, 8` · Suspended Font `−326, 8` · Rainbow Hub `8, −3064` · Still Sea `8, 928` |

**Crossing.** Keep anyone you want to bring within two blocks and ask others to step away. Crystal travel, Teleport, Miniportals and artifact gates can take **up to 16 living travellers including the caster**, automatically. The consent command for hostile displacement does not change this.

**Quiet Teleport.** Keep a Red Crystal in your off hand. Cast Teleport (`time_shift`) on yourself and enter coordinates in this dimension within 24 blocks, or **48** after freeing the voice in Furnace Reach. This works with the innate and the artifact. A red ring gives the destination away, but the party crosses without the storm or portal sound. Keep the stone equipped and stay in range through the crossing. The delay, energy, protections, exact landing and passenger rules still apply.

**Returning.** Realm crystals leave each player a vulnerable body. Use the matching crystal again, sneak-use looking down past 45°, or use `/powers return`. Travellers can return separately. A crystal used without a body in its home realm returns you near Overworld spawn. Ordinary portals and death obey different rules. Leaving Darkness that way requires Darkness rank 5 and the infection. Light requires rank 5 in either path. Enter Middleworld by crystal.

**Waystep.** Face the horizon and sneak-use the matching crystal to cycle gates or Heartway. Within ten seconds look up at least 60° and sneak-use again. Keep still with the same crystal for 1.5 seconds. Travel is personal, free and has a six-second cooldown. Damage, suppression, moving, mounting or blocked landings can stop it. In Middleworld, cast a successful spell in one of the first three districts or within 32 blocks of its gate to charge the observatory for 90 seconds. Crouch on the central lodestone to rise 40 blocks. Release and crouch again to descend.

**The sovereign realms.** The Dark Realm is a plain of dormant Darkness. Its single fortress stands at X 280, Z −264. Enter from the north beneath the three lancet windows and walk past the sentinels to the Black Basilica. In Light, approach the same coordinates from the south through the wings of the Sunbird. The clue passages run beneath the throne.

**Still Sea.** Follow Middleworld’s south road beyond Z 576 or choose Still Sea with Waystep. The Archivists lost more than a ferry. Pieces of the homes on both banks still hang over the water, right down to the red beds, birch planks, furnaces and suspended gravel. Walk on the Still Mirror at Y 65. The beds and furnaces are memories. They cannot be used for sleep or smelting. Look down to see the other half of the crossing. The reflection deepens from ice blue at the horizon to dark blue underfoot. Follow X 8 south to see the last fragments fade into White Reach. [Travel and camera coordinates](docs/gameplay/waystep.md)

**[Rose Landing](docs/gameplay/waystep.md#rose-landing)** · Walk west along Z 920 past the school board. At **−112, 65, 920** take the stairs north. Two chart makers once shared the loft. Only one kept watering the plants. Ask `Shadow, who lived at Rose Landing?` inside the house. To reach Ash Meadow, keep a clock in your off hand and touch the garden lodestone at **−106, 81, 899** with your empty main hand.

**[Ash Meadow and the last bearing](docs/quality/ash-meadow.md)** · A glacier divides the Still Sea from a house where supper is still laid for two. Choose Ash Meadow with Waystep. Touch the lapis at **8, 74, 1994** with an empty hand. Follow the allay south and climb the ice steps. Stand on each white bench in turn and touch the tulip at **8, 170, 2208**. Take the east stairs down to the lodestone at **6, 161, 2217**. Touch it, then return upstairs to the balcony. Touch the dark oak step with Blue or an empty hand, wait for the chime and walk straight off. The crossing leads to the Rainbow Hub. If you land in water, follow the lights on the east bank to the ladder. With an empty main hand and a clock in your off hand, the same step opens [the broken minute](docs/quality/ash-meadow.md#the-broken-minute). Outrun the blue lights to earn Second Breath on the way to Rose Landing.

**[Beacon Coast and The Quiet Exit](docs/quality/beacon-coast.md)** · Take Indigo to Beacon Coast in Middleworld. Two beds in the cliff shelter at **1542, 68, −424** are empty. Cross south from the beach to the island. Find the carved stone at **1646, 86, 42** above the sewer steps and use it with an empty hand. Avoid the patrol, release both prisoners and take them back to the stone. Each player sees their own escape. If caught, crouch in cover for two seconds. Ask Shadow about the island lab for directions. Return to the cliff and touch the copper salmon’s eye.

**[Green River](docs/quality/green-river.md)** · Bring a plain boat to **834, 81, −3184** in Middleworld. Follow the birch steps north. Stop under the hanging sea lantern. Every rider touches it with an empty hand within six seconds. Stay seated through the drop and row north to the trident guards. The watch stair crosses to the royal library above the river. The lower road leads to the potting shed and the stairs inside the great oak. Ask Shadow “Where is the boat to Green?” or “Which way now?” on the route.

**[Reed Quay](docs/quality/green-river.md#reed-quay)** · Take a clock to the wave beyond the Green River splash pool. Hold the tide and reach the council within a minute to earn Green.

**[The Drowned Court](docs/quality/drowned-court.md)** · Behind Green’s library shelves, climb down at **1428, 109, −1642**. Sneak and use the lever with an empty hand. Dive north from the coral or walk west to the black cave for a diver’s charm. Climb beside the falls or swim up them. With an empty hand touch the chart table, bell, full basin or copper boat lantern. Claim your Green Crystal from the central chest. Touch the emerald below it with Green or an empty hand to return. Ask Shadow “Where is the sea temple?” or “Which name?”

**[The missing red](docs/quality/furnace-reach.md#the-missing-red)** · Carry a brush up the gallery steps in Coppercross at **819, 73, −4211**. Read the lectern, follow the trail into the public mine and come back for a second look. Binding the prisoner on Honey Hill earns Orange alongside the older delivery and investigation routes.

**[The Black Assize](docs/quality/black-assize.md)** · Reveal Shadow and say **Shadow, draw their fire** to divert one visible mob attacking you, or **Shadow, get these zombies off me** to pick a species. After freeing the voice at Furnace Reach, put an iron nugget in your off hand. Crouch and touch **−3200, 65, 1018** with an empty main hand. Use the nugget on the gallery copper at **−3194, 27, 937**, then the carved stone at **−3200, 17, 861**. Shadow can now take five attackers for 200 energy, once every eight seconds. Return empty-handed at **−3200, 16, 959**.

**[Furnace Reach](docs/quality/furnace-reach.md#the-voice-in-the-glass)** · Seven miners went down. Six came back. With Red claimed and Orange in your pack, crouch and touch the Red pedestal at **−81, 58, −4560** empty-handed. Find the voice and free it to double your quiet Teleport range.

**[The Pine Ring](docs/quality/furnace-reach.md#five-strikes-in-the-pines)** · Touch the middle archery target at **83, 88, −4523** empty-handed. Follow the lamps north. Practise five Lightning Strikes in one minute with either sword or your own power. Only you see your marks. The south dock takes you back.

**[The Buried Hub](docs/quality/buried-hub.md)** · Follow the pig pen register at **78, 52, −3095** to the watchmaker’s house. Crouch with a clock in your off hand and touch the upstairs dial at **5, 77, −3155** with your main hand empty. Seven gates lead to the kingdoms, white leads to Heartway. Touch the centre stone with both hands empty to return. **Last Loaf** adds food to Borrowed Seconds. Touch the shelter smoker at **−8292, 65, −3143** with bread. Lend time to a hungry friend with bread in your off hand while you both crouch.

**[High Water and Ashen Glass](docs/quality/ashen-glass.md)** · Ride the Hub lifts at **28, 65, −3110** and **−12, 65, −3018**. At Cinder Bank, crouch and touch the lodestone with an empty main hand and a fishing rod in your off hand. Across the glass, put the rod in your main hand and a torch in the other. Touch all three low furnaces by the blue fires. To use **Hearth Line**, crouch and cast at a crouching friend within 24 blocks or into open sky as you fall. Eight seconds of Slow Falling, 30 seconds to recharge.

**[Union City](docs/quality/union-city.md)** · Crouch at the Hub dial at **5, 77, −3155** with paper in your off hand and your main hand empty. Carry the paper through the south gate. Either patrol earns a hearing at the palace. The [field school](docs/quality/two-schools.md#union-city) has a working archery range, infirmary and forge. The council teaches **Rally Bell**, which grants Speed and two absorption hearts for twelve seconds to you and up to six nearby allies.

**[Scarlet Wood and the Fifth Note](docs/quality/scarlet-wood.md)** · Bring a poppy, paper and an iron chain. Crouch at the Union City arrival stone with the poppy in your off hand and your main hand empty. Follow the western trail to the ruined study. Recover the music, find the missing note under the west camp and earn **Union Seal**, which can prevent a player’s magical escape for up to six seconds. Use fresh Middleworld chunks for the new buildings.

**[Four Watches](docs/quality/scarlet-wood.md#four-watches)** · Pull the four rooftop levers in Scarlet Wood within three seconds. Redstone dust offhand holds each pulse for ten minutes for smaller parties. Crouch and use a compass with dust offhand after the circuit closes to find injured teammates and players signalling for help.

**[The Red Sun](docs/quality/scarlet-wood.md#the-red-sun)** · Behind the lodge, use the lift stone at 2304, 83, 2080. Scan after completing Four Watches. Follow the copper tile at the west console. The bench opposite restores a single charge to an empty Miniportal once a minute.

**[The Hush](docs/quality/scarlet-wood.md#the-hush)** · After restarting the sun, touch the same bench with a compass offhand and an empty main hand. Follow the pale trail north. Read the visor at the top of the red stairs the same way to add pulse readings to the rescue compass.

**[Rose Exchange](docs/quality/scarlet-wood.md#rose-exchange)** · Bring the visor reading west from the lift to **2196, 93, 2100**. Use the centre of the rose with an empty main hand and redstone dust offhand. The watches intercept twelve hostile mob shots shared by everyone in range over two minutes. Player fire still gets through.

**[Glass Keep and Twin Veil](docs/quality/scarlet-wood.md#glass-keep)** · After tuning the watches, take a spyglass northeast of the lift. Take the quiet crossing at **2328, 132, 1963**. Walk through the prison arch to the visor in two minutes without sprinting, flying or getting hurt. The reward lets you conceal yourself and one willing partner for twelve seconds.

**[Fetter Basin](docs/quality/scarlet-wood.md#fetter-basin)** · After learning Twin Veil, put an echo shard in your off hand and touch the visor with your empty main hand. Walk north to the stopped clock. Crouch and use the dial to trade the shard for the apprentice. Swap to a compass in your off hand and touch the dial again to escape to Glass Keep. The south gate always leads back to the visor without a shard.

**[The fourth signal](docs/quality/scarlet-wood.md#the-fourth-signal)** · After the rescue, crouch at the rose dial with a compass offhand. You have five minutes to send a false arrival from the Scarlet Market scales, ride the lift down and use the southern breaker. This extends the active watch shield to cover you inside the market and the core.

**[West Mill](docs/quality/house-of-hours.md#west-mill)** · After the fourth signal, use a clock offhand and an empty main hand at the Red Sun bench. Repair the drive with one redstone dust. In the underground core, an active Rose Exchange can now spend one of its twelve charges to block a direct monster strike and push the attacker back.

**[Quiet Ward](docs/quality/scarlet-wood.md#quiet-ward)** · Open the east panel beside the scanner. With dust offhand, tune the coil and reach the glass heart in thirty seconds. The pump clears Poison and Wither. Carry dust to fool one falling shadow per pursuit.

**[Heart Forge](docs/quality/scarlet-wood.md#heart-forge)** · Beyond the ward, turn on the small core and stand on either charging stone in full iron. Touch it empty-handed with a block of redstone offhand. Six charges on the chestplate block direct monster blows and Wither damage. To charge an iron sword instead, use it on the same stone. Crouch and strike to weaken monsters, or hold the Rainbow Crystal offhand to break the First Vessel’s Reconstitution.

**[Supercharged Redstone Staff](docs/quality/scarlet-wood.md#supercharged-redstone-staff)** · After the Quiet Ward, take the south stairs to **2402, −25, 2135**. Use one blaze rod with a redstone block offhand on the lodestone. Six fuses let you weaken the First Vessel on contact or resist its bindings while holding the staff.

**[Sky Vault](docs/quality/scarlet-wood.md#sky-vault)** · After learning Borrowed Seconds and masking your pulse, carry a clock through the north gallery of the Quiet Ward. Use it at **2368, −8, 2009**. A compass with a clock offhand can now lend time to the weakest caller within 192 blocks. Both players crouch and the caller holds redstone dust offhand.

**[Tower pursuit](docs/quality/scarlet-wood.md#tower-pursuit)** · After repairing West Mill, put a clock offhand and touch the scanner below the lodge. Ride up and draw the intruder outdoors. Dodge the marks or take cover until repairs finish. Use the upstairs map table to repel hostile mobs near the lodge.

**[The vacant chair](docs/quality/scarlet-wood.md#the-vacant-chair)** · Take paper to the steward’s lectern at `2346 89 2093` after the pursuit. Crouch and use a compass with a redstone torch offhand to find the consenting caller with the lowest percentage of health. Swap the torch for dust to find the nearest caller. With the torch equipped and a charged iron suit, right-click a consenting caller within three blocks to spend one fuse and remove Wither.

**[The missing street](docs/quality/missing-street.md)** · At Blackcap Bend take the east fork at **−6501, 86, −3107**. Bring paper, an undyed candle and a clock. Trace a sale to a shop that disappeared, recover the chandler’s record and descend to the red gate. The candle in your off hand halves Union Seal after this lesson. The clock below extends Borrowed Seconds for anyone you protect.

**The Union watch** · After learning Union Seal, show paper to the map keeper in the bunker, the scribe in the captain’s tent and the lantern bearer at the south gate. The volunteers put away their shields and take off their helmets for everyone. Each reader gets their own account.

**[House of Hours](docs/quality/house-of-hours.md)** · Crouch at the same dial with a **feather** in your off hand and an empty main hand. Ride the water clock. Read the four long hands. Ring the bells in ascending minutes with a feather, then touch it to the mossy stone at **1058 67 2056**. **Last Chime** catches one damaging fall in ten seconds. Crouch and use a feather with a clock in your off hand. Reverse hands to use the clock on a friend. Shares the recovery with Borrowed Seconds. Both hands empty on the south pier lodestone to return.

**[Borrowed Seconds](docs/quality/borrowed-seconds.md)** · Use a clock on the lapis at **86, 66, −3088** beside the Hub pig pen. In danger, crouch and use a clock on a teammate within reach. Unteamed friends must both crouch. For yourself, crouch and use it in your off hand with the other hand empty. Burning, Wither, freezing, drowning and starvation pause for **ten seconds**, or **fifteen** if the caster set the clock below Blackcap Bend. Direct attacks and fresh fire still hurt. Recharges in one minute.

**[Cinder Bank](docs/quality/cinder-bank.md)** · At Blackcap Bend, put a pufferfish in your off hand. Crouch and touch the arrival stone with your empty hand. Cross the dry ford. Each player must ring the bell east of the road with the fish still in hand. Use Lightning Strike on the centre rod above the red stairs, then both outer rods in either order. Up to sixteen players can share the ninety seconds. Touch the arrival stone with both hands empty to return.

**[Index of Night](docs/quality/index-of-night.md)** · Touch the empty lectern by the Great Library’s white tulip at **2, 96, −3310** with both hands empty. Count six stripes from red on the main stairs. Touch the glass. Crouch and use one plain book on the shelf under the brass dial at **8, 109, −3339**. Take your copy to **−60, 65, 920** on the Still Sea. Hold it in your off hand, crouch and touch a grey chair with an empty hand. Look right of the board. You can lend the book. Anyone who has learned Star sight can carry it off hand and aim a spyglass at invisible monsters up to **40 blocks** away. Nearby threats still take priority.

**[Blackcap Bend](docs/quality/blackcap-bend.md)** · At the ruined Hub, swap the torch for a spyglass in your off hand. Crouch and touch the lodestone beneath the white arch with an empty hand. Read the moss at **−6530, 98, −3032**, press the yard button at **−6491, 88, −3078** and light both switches atop the red stairs. Stand at **−6504, 105, −3153**. With a lightning rod in your off hand, crouch and touch the carving. Stay crouched for four seconds. **Earth the line** halves the time it takes to resist hostile Energy Drain when you crouch on solid ground with a lightning rod in your off hand. Crouch and touch the carving again with both hands empty for a shortcut to the Library.

**[Sunrefuge](docs/quality/sunrefuge.md)** · West of Sunspire, go north from **720, 71, −3147**. Enter the clock tower, take the left stair down and read the night roll at **741, 72, −3301**. Take two loaves to the gold seat at **686, 97, −3296**. To use **Refuge Bell**, crouch and ring any bell with both hands empty. Visible teammates within 12 blocks share Resistance I for 15 seconds. If neither player has a team, crouch together. Recovery takes one minute. With the bell learned, use an empty main hand and a clock offhand at **742, 80, −3248**. Complete [the last day of Yellow](docs/quality/sunrefuge.md#the-last-day-of-yellow) to make the bell extinguish fires and grant ten seconds of Fire Resistance.

**[The Broken Compass](docs/quality/the-broken-compass.md)** · At the Library vault take a torch in your off hand and read the carving at **23, 85, −3334** with an empty hand. Crouch and read it again. At the ruined Hub follow the east rim to **−5503, 92, −3021**. Turn on the machine. Shoot the ground target from the receiver lodestone to learn **Return Shot**. Hold a bow on the First Vessel through a stolen cast to recover up to 25 energy and gain Resistance II for three seconds. The white arch takes you home.

**[The Last Guard](docs/quality/the-last-guard.md)** · After either White Reach decision, brush west gold at **6, 64, 1256**. Stand still at **8, 65, 1262** for a second with an empty hand and beat the black tide back to the gold line. A crouched helper on east gold can slow the tide. Each visitor can earn one shield repair or energy refill. In the Dark Realm, look for the open basin at **−248, 65, −248** and the castle’s south gate at **280, 65, −42**.

**[The Third Maker](docs/quality/the-third-maker.md)** · Between Coppercross’s six workshops, stand on the copper at **848, 78, −4516** and use it empty-handed. Face west, study all three workers and hold crouch on the one who made nothing. Your key links that copper to the inner Library gate at **3, 97, −3273**. Crouch and use either end empty-handed. For the glazier’s secret, take a torch down the stairs at **9, 95, −3325**. Open the iron doors with the lever. Put the torch in your off hand and touch the black carving at **23, 85, −3334**.

**[The Late Step](docs/quality/the-late-step.md)** · Compare *The Ferry Roll* and *Between Bells* at the two lecterns in Violet Lodge. Both books are optional. In Middleworld, touch the copper beneath the balcony lamp at Violet Lodge **−4, 70, −3126**. Find the room below Yellow’s camp and touch the carved stone beside the orange tulip at **813, 72, −3124**. Both notes are private. Take a full water bucket to the oak sentry at **13, 96, −3265** and answer his riddle to read the curse at the Great Library lectern. Crouch for the hidden page.

**[Stillwater Hollow](docs/quality/stillwater-hollow.md)** · On the Pine Ring jetty, tap the copper bench at **−4341, 80, −550** empty-handed. Walk north and follow the west shore to the split oak. Touch the black seat. Return to the lodestone and use it standing to enter the catacombs. Keep right. Find the torch without a partner, throw the lever and touch the copper tile.

**[The seventh visitor](docs/quality/stillwater-hollow.md#the-bedside-bell)** · In Coppercross, touch the carved stone beneath the oak at **827, 89, −4406** with an empty hand. Hold the keepsake or any cobblestone to ring the bedside bell. Later, ring it with Orange to heal two hearts. Crouch to include up to seven nearby allies. Without teams, both crouch. Return to the garden, crouch and tap the carved stone empty-handed to mend the ship’s dark window.

**[The Ferryman’s guard](docs/quality/furnace-reach.md#the-ferrymans-guard)** · After the lantern answers at noon, crouch and use Light on it at **21, 66, −3026**. The caller and up to seven allies on the Hub platform receive a ten-point ward for up to eight seconds. Guests without a team can crouch to opt in. The lamp rests for thirty seconds.

**[Pink Glen and Irisfall](docs/quality/pink-glen.md)** · Touch the pink flower at **43, 64, 928** on the Still Sea empty-handed. In the glen, drop pink dye in front of the pink sheep. Back up three blocks and face her. When she takes it, walk north through the arch. Try the five market buttons empty-handed. Follow the south road to **Z −3853**, then take the lamps uphill to the lectern. Read it empty-handed. Make the promise in the garden to earn Violet. Each visitor earns their own passage and gift.

**[The broken road](docs/quality/pink-glen.md#the-broken-road)** · Take Violet past the garden pond. Use the crane bell to lift a friend out of the fissure, or take the hanging chain out yourself.

**[Fuse the seven](docs/quality/pink-glen.md#the-hub-press)** · Back at the Hub, use each colour crystal on its matching raised chest in any order. Keep all seven. Stand on the middle gold block at **0, 65, −3037**. Hold a Nether Star and use the low lever facing the gold. The press spends one of each for one Rainbow Crystal. Ask Shadow “What am I missing?” after starting. The crafting recipe also works.

**[Temple of the Last Hero](docs/quality/scarlet-wood.md#temple-of-the-last-hero)** · Touch the Hub press’s middle gold block empty-handed with the Rainbow Crystal offhand. You can also bring a Nether Star offhand and all seven colours to fuse them on the mountain. Read the crystal at the east chest and spend one Redstone Staff fuse at the pedestal. The Last Mantle can catch seven of the First Vessel’s bindings for you or nearby allies in five minutes.

**[The White Scar](docs/quality/scarlet-wood.md#the-white-scar)** · Save a second fuse. Call the curse echo at the white bank below the temple. Draw it under the chain, crouch and track its head, then strike with the staff. Victory lets you recharge at the east chest with a block of redstone.

**[The First Hour](docs/quality/scarlet-wood.md#the-first-hour)** · The curse held the world together. After defeating the echo, touch the same calcite with an empty hand and a clock offhand. Wind the lodestone in Hour Grove and walk through the clock. In the meadow, lend a Nether Star or the Rainbow Crystal to the first spark. Closing the loop halves the cooldown when you lend Borrowed Seconds to another player.

**[Borrowed Light](docs/quality/borrowed-light.md)** · Finish Second Breath and The Quiet Exit. At the Hub bench **0, 64, −3095**, use Orange on the west glass and Blue on the east. Pull the floor lever from the gold with an empty hand. Touch the lantern beneath the Ferryman at **21, 66, −3026**. In the Concord, crouch and use a clock in the air to see the way to your next unread memory. Keep holding the clock for an eight-second trail. At the sixth memory, the next reading points to the palace.

**What the glass reflects.** The terrain includes an inverted image of the suspended blocks. No shader pack is required. The client can also show up to six nearby players and supported mobs within 16 blocks. The reflection shows their bodies without equipment or name tags. It skips invisible entities, spectators and unsupported poses or renderers. Player builds and later terrain changes have no reflected copy.

**Existing worlds.** Buildings and terrain generate with their chunks. Minecraft still streams distant chunks as you move. Already generated chunks keep their blocks, including any unfinished landmarks. Use a fresh world for a continuous skyline. WorldEdit is an authoring tool. Players and servers can run the mod without it.

**Pressure.** In Light and Darkness the pressure rises 24, 48 and 72 blocks from the hub. Intruders lose energy and risk Weakness, Slowness or Wither. The last two minutes of each twelve-minute cycle bring Whiteout or Dark Eclipse and one extra pressure tier. Matching fighters gain 20% melee damage, four armour points and 15% knockback resistance at home. Raise Music to hear each realm’s score.

### Rainbow Hub and the seven kingdoms

When the Last Ferry stopped above the mountains, the seven crews laid their stones at the foot of its golden beam. The pilot’s watch stopped at ten past ten. Stand on the **central arrival platform** and look up through the open roof toward Red. The seven colours in the floor point to the kingdoms. The eighth road is white so even a traveller without a colour can go home.

**First visit.** Enter Middleworld with an Indigo Crystal or a Rainbow Crystal set to Middleworld. From Heartway, follow the south road to Z 52. Turn east behind the reading garden, climb two steps and stand in the orange beam at **22, 67, 52**. The launch needs no held item. Land on the Hub platform at **8, 68, −3064**. A group spreads across the clear tiles. On a return trip you face the gate you came through.

**From elsewhere in Middleworld**, sneak-use the crystal facing the horizon until **Rainbow Hub** appears, about half a second between clicks. Look up at least 60° and sneak-use the same crystal within ten seconds. Stand still for 1.5 seconds. Shadow can also select this road for you. Operators can visit directly with `/execute in powers:middleworld run tp @s 8.5 68 -3063.5 180 -6`.

**Calls for help.** If a mob wounds a guard at their post, a bell sounds in the direction of the corresponding gate. Look for the lightning above the arch. Two coloured trails rise to its crown every second while the call lasts. The message gives both the gate and the last post to call. Several kingdoms can call at once. Each falls quiet after 20 seconds without another hit. Normal crossings stay open. The truce still protects civilian residents.

**Run toward a coloured portal.** A quiet Hub arch fills with colour when a visible traveller gets within twelve blocks of its lodestone. Within four blocks of its lodestone, harmless lightning strikes at your feet. Keep moving toward the arch. Crossing starts after six ticks and waits for a safe landing. Step back beyond six blocks to cancel. The bottom three central portal blocks at either arch must still match its colour and axis. No crouching or held item is required. To return, leave the arrival apron by more than six blocks before approaching it again. The white arch leads to Heartway. Use `/powers return` to reach your body if you came by crystal.

| Gate from the platform | Kingdom and centre X, Z | Look for | Watch power | Market |
| --- | --- | --- | --- | --- |
| North · Red | Emberwatch · 8, −4216 | Bell keep, falconry and armoury bridge | Ignites attackers | Weaponsmith |
| Northeast · Orange | Coppercross · 1160, −4216 | Citrus gallery and west bell tower | Pushes enemies back or shatters frost | Shepherd |
| East · Yellow | Sunspire · 1160, −3064 | Clock tower, vaulted crossing and libraries | Lightning strike | Farmer |
| Southeast · Green | Elderbough · 1160, −1912 | Treetop halls, four bridges and orchards | Roots a foe and heals the defender | Fletcher |
| Southwest · Blue | Tidehaven · −1144, −1912 | Belfries, spillway and domed water garden | Extinguishes fire and chills vulnerable foes | Fisherman |
| West · Indigo | Nightglass · −1144, −3064 | Snow ridge, stair terraces and chart galleries | Weakness and brief magic suppression | Cartographer |
| Northwest · Violet | Irisfall · −1144, −4216 | Glazed conservatory, book market and scriptorium | Lifts attackers off the ground | Cleric |

**Read the roads.** Follow a stripe from the platform to its copper tile, 14 blocks out on a straight road or ten along each axis on a diagonal. Look down and hold use with a brush. The tile gives the throne coordinates and explains a crystal counter against the First Vessel. Only a rubbing at the throne itself earns the fare. Brush the same compass tile afterwards for the road to that kingdom’s watch post.

Beyond the arches, eight lodges face the ring road. Look for the bakery chimney north of the platform, the dyer’s sail loft and the honey house to the east, and the bell ropes to the south. Above the landing, the ferryman’s chart table still has a place for each colour. Take the stair to the gallery for a view back down over the gates.

**Existing worlds.** These structures generate with new chunks. An intact old Hub keeps the southern arrival stone and previously generated Heartway streets stay unchanged. Use the crystal route in those worlds. A missing or blocked modern landing cancels travel. [View the new crossing](docs/quality/crossing.md) and [read the series notes](docs/quality/series-notes.md).

**Inside the gates**

Enter the first shop on the west side of the south road, about 102 blocks south of the throne. Its stairs lead to the artisan’s loft. Continue north to see where the same craft is used at court.

| Kingdom | Street | Palace and skyline |
| --- | --- | --- |
| Emberwatch | Armourer’s hearth and quenching trough | Banquet tables, western lookout and timber hoardings |
| Coppercross | Looms and cloth samples | Assayers’ scales and a glazed orangery |
| Sunspire | Wax press and bakery | Organ and bell tower |
| Elderbough | Potting bench and greenhouse | Planted nursery beneath tiered balconies |
| Tidehaven | Chandler’s workshop | Ship model, harbour lookout and a treadwheel crane on the south wharf |
| Nightglass | Clockmaker’s bench | Celestial globes and a brass telescope |
| Irisfall | Printing room | A weaving hall under a curved tea house roof |

**[The return bench](docs/quality/two-schools.md#the-return-bench)** · At Emberwatch’s archery range, take the stairs at **94, 86, −4512**. Follow the red stripe past the shattered wheel. Use the lever beside the iron door. Hold a Miniportal with at most two charges and put a redstone block in your off hand. Touch the lodestone at **87, 75, −4534** to store ten crossings. The device travels to a Lodestone relic you have already bound in the same dimension.

**[The chain lab](docs/quality/two-schools.md#the-chain-lab)** · Follow the oak stairs east of the desk to the counterweight. The loose chain points to a service passage back to the ten blue windows. Ask Shadow “Which lever?” downstairs.

**[First Hearth](docs/quality/two-schools.md#first-hearth)** · The potters fired Emberwatch’s first red roof tiles here. A broken aqueduct still crosses the orchard. Stand on the copper seal at **102, 67, −4530** in the chain lab. Put redstone dust in your off hand and use a charged Miniportal in the air. The seal at **2392, 87, 2112** sends you back. Each trip costs one charge. The dust stays with you. Both sites require fresh Middleworld terrain.

**[The recovery loft](docs/quality/the-late-step.md#the-recovery-loft)** · Follow the red stripe east from the Signal School roof. Stand on the black plate at **79, 119, −4534**. Use one redstone dust on the copper beside the brewing stand to recover up to four hearts, or crouch to let a friend treat you. With both hands empty, use the lectern behind the machine at **82, 119, −4536** to read the archivist’s night register in private chat.

**[The island crossing](docs/quality/the-late-step.md#the-island-crossing)** · Take a boat beneath the Coppercross bridge at Z −4531. In Emberwatch, the [Signal School’s floor lamps](docs/quality/the-late-step.md#the-ward-indicator) show when the ward reaches the stairs.

**[Rose Hall](docs/quality/the-late-step.md#rose-hall)** · Follow the pink windows uphill in Coppercross from **1130, 76, −4508**. Both gate towers open from the musicians’ galleries.

**[South road gardens](docs/quality/the-late-step.md#two-houses-on-the-south-roads)** · Look west for the roses in Emberwatch at Z −4024 and east for the dyer’s yard in Irisfall at Z −4041.

**[Tea on Credit](docs/quality/the-late-step.md#tea-on-credit)** · In Irisfall, turn east off the south road at Z −4108. Look for cake in the window and a bamboo aisle. Use the smoker and brewing stand downstairs. Take the stairs on the right to read the keeper’s ledger at **−1124, 71, −4110**.

**From the platform to the outer wards**

One merchant from each kingdom meets at the Hub. Follow the flowers and the colour in the paving to find the matching gate. The white arch leads back to Heartway.

Inside a kingdom, take the north road from the arrival gate to the throne. The walls enclose a 481-block town. The cross streets climb to workshops and descend into garden courts. Stone and timber stairs flank the steeper stretches. The tallest and lowest plots inside the walls differ by 17–22 blocks, depending on the kingdom.

**The Eighth Fare** · In each palace, stand on the copper tile immediately in front of the throne. Look down and hold use with a vanilla brush for two seconds. The tile is at the kingdom's centre X, Y 67, centre Z minus 35. Take the seven rubbings in any order. Each passenger remembers a different part of the crossing. The last rubbing binds their accounts and Iven’s tally into one written book. Each player keeps a separate collection. Run `/powers bellwake journey` for your next missing tile. This side story leaves your main campaign choices intact.

| Kingdom | Throne hall | East workshop |
| --- | --- | --- |
| Emberwatch | Bronze phoenix, shielded braziers | Foundry |
| Coppercross | Loom with a copper wheel and hanging cloth | Kiln |
| Sunspire | Tiered organ pipes and choir | Granary |
| Elderbough | Forked living tree and seed cabinet | Conservatory |
| Tidehaven | Glass-covered tide pools | Sail loft |
| Nightglass | Gilt astrolabe | Lens workshop |
| Irisfall | Cherry branches and tea screen | Tea pavilion |

**The Open Door** · Iven brought seven children home. At each stop on the alarm line, someone wrote down what followed them. Take the north road past the palace and across the moat. Turn at the lamp, follow the rising path and brush the copper underfoot. The coordinates below give the copper block itself. Stand one block higher. The [illustrated route](docs/quality/bookbinder.md) shows the buildings.

| Kingdom | Turn on the north road | Copper X, Y, Z | What to look for |
| --- | --- | --- | --- |
| Red | East at Z −4510 | `61 86 -4528` | [The Signal School](docs/quality/two-schools.md#emberwatch). Shoot the targets, trace the circuits and try the pressure plate. Its ward temporarily suppresses nearby players too. Behind the library, [Signal Meadow](docs/quality/two-schools.md#signal-meadow) teaches repeater timing with lamps and note blocks. |
| Orange | East at Z −4501 | `1187 79 -4513` | The Bee Yard. Five smoking hives start full. Bring bottles or shears. Follow the grain uphill to the millstones and hoist. |
| Yellow | East at Z −3355 | `1221 86 -3380` | The Sun Battery. Follow the cooling pools to the amber cell under the copper dome. |
| Green | West at Z −2200 | `1096 81 -2224` | The Oak Ward. West of the main stair is the infirmary. The oven, serving hatch and stores are east. |
| Blue | East at Z −2206 | `-1072 77 -2232` | Orchid Sound. Ring either small bell on the pier and count the graves across the ice. |
| Indigo | East at Z −3363 | `-1057 98 -3391` | The Far Lantern. Cross the suspension bridge, then climb four storeys to the glass gallery. |
| Violet | West at Z −4506 | `-1203 84 -4530` | The House of Names. Read at the council table. Take the east stair or climb the ladders behind the chairs. |

Each rubbing links a watch to **your** journal, in any order. Away from the Hub, ask `Shadow, who needs help?` for recent calls from linked watches in Middleworld. In the Hub, you hear all seven. Collect all seven accounts for *The Open Door*, then ask `Shadow, who was the eighth passenger?` and follow up with `Go on`. The journal and books work even without Shadow. Previously generated land stays as it was. Use a fresh world for the complete route.

**[Six deliveries at Coppercross](docs/quality/crossings.md)** · From Orange’s north bridge, turn west at Z −4501. Brush the baker’s bell at **1028, 71, −4511** for the first parcel. Crouch and use a stack of the requested goods on each counter. The last stop pays a named spyglass. Check `/powers bellwake journey` or ask `Shadow, what’s my next harbour delivery?`

**[The Missing Seal](docs/quality/missing-seal.md)** · Stay westbound at Orange’s tulip bridge. On the avenue at **894, 77, −4516**, crouch and use two different closed front doors with an empty hand. Brush the Warden’s upstairs lectern at **798, 92, −4516** to clear Wither and gain a minute of Resistance I once. A ferry nail carried Darkness into the Warden’s sealing wax. Ask Shadow about the seal for your next lead. Once solved, raise Forcefield beside the lectern to protect willing players across all three floors. Guests can crouch to decline.

**[Glass Wood](docs/quality/glass-wood.md)** · Turn north at **814, 80, −4541** above Coppercross. Brush the bell at **788, 92, −4579** and the chiseled blackstone centres of both footprints in the basin. Read all three in any order to recover up to 40 energy once. Give a main-hand apple to any of the six avenue residents for an orange tulip, once per visitor. It counts towards the ten at the gazebo.

**[Twine Hollow](docs/quality/glass-wood.md#twine-hollow)** · On the Glass Wood trail, use a compass on the lodestone at **801, 87, −4566** before splitting up. Search the abandoned ropewalk for string. Ask Shadow for the exit if you lose the stairs.

**Containing Darkness** · Stack up to three full glass blocks directly on a solid gold block. New Darkness cannot spread into those three through any face. Use clear, stained or tinted glass. The sill must remain intact. Seal the sides and corners too. The aura passes through, and the barrier cannot cure an infection.

**[The eighth name](docs/quality/white-reach.md)** · Leave the Hub between Red and Violet. Read the Great Library lectern at **8, 96, −3309** with an empty main hand. Try each of the seven crystals for a different route. After the Still Sea trial, brush the gold-marked stone at **8, 64, 966**. Face south. When the crowns withdraw their light, crouch for one second empty-handed to keep watch or with a colour crystal to lend its light. Leave by using **8, 64, 1256** empty-handed. The register remembers.

**[The Last Bell](docs/quality/last-bell.md)** · The record says time stopped at the siege. Two gatekeepers remember a bell ringing. In Sunspire, ring the bridge bell at **1165, 65, −2813** with an empty hand. When the fireballs stop, you have 20 seconds to touch the carved stone in both gateways, **X 1147 and 1173, Y 64, Z −2828**. Behind the throne take the east stair at **1172, 65, −3122** down into the sun hall. Touch the gold sun at **1160, −11, −3213** empty-handed to learn how to hold a volley still.

**[The third pig](docs/quality/last-bell.md#the-third-pig)** · Touch the shut Hub pen gate at **83, 65, −3089** with a carrot. Take Orange and go 20 blocks north. Tap the birch stripe at **1160, 64, −4080** with the carrot. Stand on it facing north, crouch and hold still for two seconds. Take the memory back to the gate. Trade one carrot for a golden one. Bring another to the low bookshelf beside the open book at **844, 90, −4458** in Coppercross.

**[An extra place at supper](docs/quality/last-bell.md#an-extra-place-at-supper)** · Turn south at the Warden at **814, 80, −4516**. Bring a stick and a white or orange tulip. The four neighbours at the hall and grove need a visitor. Read the invitation upstairs and make room for the person who wrote it. The grove gives two minutes of Speed I once.

**[Second colour](docs/quality/last-bell.md#second-colour)** · After the Rain Stair dive, stand at **40, 65, 938** on the Still Sea and face east. Through a plain spyglass, study the highest red prism, then the light blue reflection just above the green one. Take the Red and Blue throne rubbings. Crouch with Blue to counter the First Vessel’s fireball or Red against his ice. Reversing the colours protects you alone and puts both crystals on cooldown for ten seconds.

**[The Red Meridian](docs/quality/red-meridian.md)** · Go west from Ember Lodge. Turn north at **−116, 88, −4521**. Follow the pines, then turn south at the fork and head west past the fountain. From the lodestone at **−397, 132, −4565**, aim a plain spyglass west and 25° up. Align the blue lens with the far window. You learn Star sight. Raise a plain spyglass to locate the nearest invisible monster in clear sight within 24 blocks. Put away Light and Dark crystals first. If you wield Darkness, crouch with the **Shadow Sword in your off hand** while looking through the glass. The nearest eligible invisible monster gains a visible outline for three seconds. Players stay hidden.

**[The lens vault](docs/quality/red-meridian.md#seven-images)** · Take the steps at **14, 65, −3095** behind the Hub stands. Touch the copper cross empty-handed. Find the extra chime and spark, or touch it again for the written reading. Brush the matching wool within 30 seconds to buy ten more seconds under Sunspire.

**[The king in exile](docs/quality/red-meridian.md#the-king-in-exile)** · Turn west at **834, 86, −3147** by the camp. Descend two flights and turn east. Read the lectern at **824, 75, −3142** empty-handed. Use it again with four gold ingots in one stack. Wearing full gold armour now strengthens the first hit of your Lightning Strike by 10%.

**[The Court of Cinders](docs/quality/white-reach.md#the-court-of-cinders)** · Under Sunspire’s golden guardians, take the east stair at **1170, 65, −2993**. Wear full gold armour. Use the bridge stone at **1160, 24, −3074** empty-handed. In 35 seconds (45 after the lens vault), either crouch beside the assistant with Orange for 1.5 seconds or brush the note block in front of the throne. The market survives and you gain a minute of Resistance I. Ask Shadow “Where is Cinder Bridge?” or tell him if you fall into the basin.

**[Stolen face](docs/quality/red-meridian.md#stolen-face)** · Save the market, then use the throne note block empty-handed. Stand on the gold at **1160, 37, −3118**, face the throne and jump. Point at the late guard empty-handed and hold crouch. Or watch both guards through a plain spyglass and crouch while watching the one who breathes smoke. This teaches you how to interrupt the First Vessel.

**[Roll Call](docs/quality/roll-call.md)** · Between Red and Orange, touch the coloured wool to check your carried crystals. Use the Ender chest between Indigo and Violet for storage. Take a brush to Yellow’s west road. Turn north at **834, 78, −3064** and read the camp map at **836, 86, −3136** empty-handed. Two missing soldiers left their boots behind. The stairs at **840, 85, −3125** lead below the mess. Brush both copper plates and read the lectern for bow materials. Shoot the centre target from the lectern side, then return to the map for Speed I for two minutes.

**A volunteer in the Dark Court** · Hold Yellow in your offhand and crouch within five blocks of a teammate marked by the Veiled Regent. Keep your ally and the boss in sight. If unteamed, both crouch. A successful catch costs 40 energy and starts a ten-second cooldown. A dodge, Orange parry or active personal ward takes priority. Ask Shadow how to catch the Dark Herald’s beam.

**[The Second Pulse](docs/quality/second-pulse.md)** · Visit the treasury between Indigo and Violet in the Rainbow Hub. Use the copper desk at **−18, 65, −3072** empty-handed to check carried and stored colours, throne rubbings and gifts. The seven lenses reflect your inventory. Use the Ender chest opposite at **−20, 65, −3078** to put anything away.

In Coppercross, brush the crafting table at **804, 92, −4526**, then the quay chest at **1045, 70, −4548** for three orange tulips. Add seven and deliver all ten together. At the winch, slide down the vines at **882, 89, −4567**. After the lava jumps, cross either narrow stone span. If you fall, take the west ladder between them. The north route avoids both hazards.

In Sunspire, read the lectern at **1172, 65, −2925**. Descend under the grain hoist. Touch the redstone heart at **1195, 56, −2928** empty-handed. Put Yellow in your offhand, keep the main hand empty and crouch-use one block. Gold on the left heals you and one eligible friend crouching on lapis for 30 seconds. Obsidian grants Strength II for 90 seconds and reveals you through walls for 30. Each player chooses once and keeps Yellow.

**[Two stones](docs/quality/two-stones.md)** · Behind Orange Avenue, climb to the winch at **880, 76, −4541**. Descend around the shaft. Jump the obsidian or take the dry north passage. Go east under the harbour to **943, 45, −4551**. Solve the Missing Seal or complete all six harbour deliveries to earn Orange.

The smith leaves last. Bring all six other colours in your inventory or offhand, or take the six other throne rubbings. Outside Ember Lodge, follow the rose walk west to the lilacs at **−80, 73, −4538**. Take the stairs to **−81, 58, −4560**. For either gift, use the coloured glass or its lodestone with an empty main hand. Each player can claim once at each site and keeps the other stones. Recipes still work.

**[The Rain Stair](docs/quality/rain-stair.md)** · Turn west off Nightglass’s north road at Z −3363. Climb the 160 wooden steps outside the tower at −1262, −3373. Drop through the white rim on foot. Stay in the pool until the chime. In the Still Sea, face the apparition with an empty main hand and hold still for three seconds. The memory and up to 20 energy are personal. The pale beam at **8, 65, 920** leads to the foot. Walk east to the [seven prisms](docs/quality/bridge-keeper.md). The short gold beam at **63, 65, 928** takes you back to the gallery. Both work even if you fail. Use fresh chunks at both ends.

**[The siege of Larkspur](docs/quality/larkspur.md)** · From Sunspire’s north bridge, turn west at Z −3355. Follow the lamps uphill. Ring the bell at **949, 100, −3478** empty-handed to lower the drawbridge. Behind the throne, light the three banks to raise the dome. One gold ingot at **922, 100, −3547** repairs up to 12 shield points. Climb the east gate tower to **Y 116**. Each gunner rings the middle bell at **973, 117, −3493**. When the figure on the ridge gathers fire, press both cannon buttons in either order within 12 seconds. A live dome at the deadline buys six more seconds. Solo or shared, the first victory returns up to 40 energy per participant.

**[The bridge keeper](docs/quality/bridge-keeper.md)** · After winning the siege, return to the powered battery. Use the north bell at **936, 100, −3549** empty-handed and offer one poppy. Follow the sparks east to the barracks. Crouch and use the gold tile at **961, 98, −3550** with an empty main hand. Open the gate, follow the forest path downhill and use the refuge bell at **934, 93, −3568**. The last spark repairs up to 20 shield integrity or restores up to 20 energy once per player. Ask Shadow about the keeper if you lose the way. One or two live cells show fragments over the moat. Only three power the defence.

**[The Last Refuge](docs/quality/last-refuge.md)** · Keep east at **1221, 86, −3355** above Sunspire. Follow the frozen pond to the second giant red mushroom. The shelter at **1384, 91, −3408** has an iron room. With your main hand empty, use the lower end rod to leave 10 energy as bait. Get into the west hall. At the bell, four seconds later, press the button beside the stairs within five seconds. Each visitor can earn a 20-point shield for 30 seconds once. An existing shield stays intact and you recover up to 40 energy instead.

**[The buried watch](docs/quality/crossings.md#blue--the-buried-watch)** · From Blue’s north bridge, turn west at Z −2206. Follow the skull into the birch hill. Brush the lapis on the tomb at **−1214, 77, −2252**. The first visitor wakes a guard. Every traveller must take their own rubbing. The white passage behind the tomb leads to a one-way gate into Red’s Ember Lodge. Leave through the south door.

**[The Temple of Seven Lights](docs/quality/seven-lights.md)** · Walk west from Ember Lodge at Z −4519. Stand on the lodestone at **−146, 90, −4519**. Each traveller needs the Blue crossing and all seven grey centres. Finish on the white dais at **−181, 92, −4519**, facing east. Listen on the way out. The door stays open for everyone. Each throne rubbing unlocks the counter the temple teaches. Ask `Shadow, how do I open the temple door?` for the next step.

**[The Dry Storm](docs/quality/dry-storm.md)** · After hearing the temple door, brush the red mushroom lamp at **−73, 77, −4542** in Ember Lodge. Take the east road to Wick House and brush the chart table at **−24, 75, −4538**. Follow the path past the greenhouse and pond. Stand still on foot in the orange beam at **−18, 80, −4566** to reach the Hub. Anyone can take this crossing. From the landing, head northeast to Orange for the harbour deliveries. Ask Shadow “How do I get back to the Rainbow Hub?” for local directions.

**The south road** · The return arch, the keeper’s house and the guild on the wall tell one story. Measure from each kingdom’s centre. The arch stands 156 blocks south. The keeper lives 16 east and 122 south. The guild ladder is on the west side of the raised gallery at 48 west and 229 south.

| Kingdom | Keeper’s house | Guild above the south wall | Royal gate |
| --- | --- | --- | --- |
| Red | Signal keeper’s hearth | Twin furnaces and drop hammer | Portcullis and counterweights |
| Orange | Sail dyer’s racks | Bell pulls and playable chimes | Merchant’s scales |
| Yellow | Wax worker’s lantern loft | Flour mill and bake oven | Great bell |
| Green | Gardener’s root cellar | Apothecary in the oak | Stag and hanging fruit |
| Blue | Boatwright’s slip | Lighthouse and keeper’s desk | Swan over the spillway |
| Indigo | Clockmaker’s library | Lens and pendulum room | Clock gears |
| Violet | Letter carrier’s reading room | Silk school and pattern archive | Carp beneath the cherry tree |

The east workshops are 16 blocks east and 108 south of each kingdom’s centre. Look for the workbench downstairs and the living quarters above. Chambers, market courts and streets generate with their chunks. Existing chunks keep their original blocks. For the new buildings, inscriptions and working bell, barrel and furnace data, explore fresh chunks or use a new save.

Two springs feed the old woodland inside each capital. In Emberwatch, head east to X 136, Z −4172 and take the gravel path below the rocky ridge. The hills, stream banks and palace gardens use a height map sculpted in WorldEdit and bundled with the mod. WorldEdit is optional. Use a fresh world to see the complete landscape without seams between old and new chunks.

Cross any moat bridge and follow the steps through the pass. The four outer wards extend the inhabited area to roughly 1,000 blocks across. Look for the stream and footbridges between the two rows of workshops. One road in each kingdom passes through a clock tower. Take the south road in Emberwatch, west in Coppercross and Tidehaven, east in Sunspire and Nightglass, north in Elderbough and Irisfall.

The clock guilds share the same dial mechanism. Each built its own crossing. Look for twin watchtowers in Emberwatch, silk awnings in Coppercross, a sun arch in Sunspire, timber fans in Elderbough, a lighthouse in Tidehaven, a suspended crescent in Nightglass and upturned eaves in Irisfall. Walk through the side bays to find the toll rooms and stalls. All seven crossings use separate WorldEdit schematics. The mod places and furnishes them during chunk generation.

In the workshop district, follow the ore rail at the forge, the drying racks at the dye house or the weighing beam at the exchange. The other guilds maintain a watermill, a sail loft and ropewalk, an optics workshop and a paper house. Along the moat, look up for the builders’ stages and timber watch galleries.

**People and trading**

Each kingdom has eight guards, eight merchants and up to 208 local residents. Emberwatch has eight more residents in the high valley, for a total of 216. Coppercross has room for six more along the avenue and four around the council hall, for a total of 218. Sunspire has five more residents on the western road and a lookout at the refuge, for a total of 214, and six extra guards at Larkspur. With mob spawning enabled, residents settle once as a player explores the streets. The server adds at most eight ordinary residents a second across all seven kingdoms. They walk near home, greet neighbours and carry local goods. Right-click a resident with an empty main hand for directions to the local workshop. Crouch and ask for the throne coordinates. Once you have that kingdom’s fare, the resident teaches its crystal counter instead. Look for the merchant carrying an emerald and interact to open the vanilla trade screen. Guards fight hostile mobs and respect the Middleworld truce. Amethyst suppresses their powers.

Guards, merchants and residents wear their kingdom’s colours. Look for the crown, bell, sun, tree, anchor, compass or flower on its back. The seven original skins use the standard 64×64 wide-arm layout. Resource packs can replace them in `assets/powers/textures/entity/watch/` using `red.png`, `orange.png`, `yellow.png`, `green.png`, `blue.png`, `indigo.png` or `violet.png`. Existing guards pick up the new appearance. Previously settled villagers keep their trades and appearance. Use a fresh world for the complete terrain and building changes. Saved chunks retain their original heights and can meet new streets at a different level.

**Personal watch skins**

Put one Classic PNG for each colour in a folder. Use the names above or include the colour and the word `Steve` as separate words in the filename. From the repository root, run `python3 scripts/pack_watch_skins.py /path/to/skins Seven-Kingdoms.zip`. The tool validates all seven files, keeps their pixels intact and refuses to overwrite an existing ZIP. In Minecraft 26.4.1, choose **Options → Resource Packs → Open Pack Folder**, copy the ZIP there and enable it above other skin packs. Each player can choose their own pack. Disabling it restores the original uniforms.

Each kingdom has a workshop district beside the outer ring road. Its landmark sits 123 blocks along each of the two axes from the throne hall’s centre. Coordinates below are X and Z in Middleworld. The structures are scenery with walkable rooms and vanilla workstations. The wheel, crane, clocks and telescope are static.

| Kingdom | Landmark X, Z | What to try |
| --- | --- | --- |
| Red | 131, −4093 | Walk beneath the loading crane to the forge. Take the west stair to the armourers’ gallery. |
| Orange | 1037, −4093 | Pass between the dye vats and follow the hanging fabric up to the drying terrace. |
| Yellow | 1037, −3187 | Climb the street stair through the grain exchange to its clock tower. |
| Green | 1283, −2035 | Trace the mill wheel’s axle into the barn. Look for the grindstone in the loft. |
| Blue | −1021, −1789 | Climb the gangway over the repair trench to the ship’s deck. |
| Indigo | −1267, −3187 | Follow the two stair flights around the observatory to the telescope. |
| Violet | −1267, −4093 | Cross the garden bridge below the moon gate and find the tea pavilion. |

**Existing saves** need unexplored chunks at the hub and destination. The generator leaves your builds alone. If a gate is missing or its landing is blocked, travel fails safely. For a complete tour use a fresh test world.

## Bosses

### The two Heralds

Visit the **[Herald Court at 22, 65, −16](docs/quality/herald-courts.md)** in each force realm. Each court supports one Herald and can replace it 20 minutes after defeat. Bring the opposite alignment for a fight.

| Boss | Fight | Guaranteed spoils |
| --- | --- | --- |
| Light · The Aureate Witness, Keeper of Light | Cleanse Glowing before the push. A Dark artifact or Umbral Concord can stagger it. | Solstice, Sacred Arcane Energy Dust |
| Dark · The Veiled Regent, King of Darkness | Clear the Darkness effect before the pull. A Light artifact or Radiant Concord can stagger it. | Nocturne, a large inscribed runestone |

Each has **1,024 health**. Verdict, Ascendant and Last Covenant occupy successive thirds of the bar. The beam locks on the ground. Move more than two blocks within one second, break sight, interrupt the wind-up or use amethyst or Sanctuary. Pressure scales to eight participants and six temporary guardians. The court stays open for retreat.

**Catch a beam.** At release, hold the Orange Crystal in either hand and look directly at the Dark Herald. Against the Light Herald, hold the Dark Crystal and face directly away. You have 45° either side of that direction. Keep sight clear. Success uses ten seconds of cooldown on the stone. A suppressed or cooling crystal cannot catch a beam. You can still dodge.

### The First Vessel

At Darkness rank 10, sneak-use the **Shadow Sword** on an Arcane Crucible. Match this layout on one level. `D` is Darkness, `L` Pure Light, `C` the Crucible. A successful summoning consumes the eight anchors. Keep other Vessels out of the surrounding 256-block cube. Operators can use `/powers boss spawn`.

```text
. . . D . . .
. L . . . L .
. . . . . . .
D . . C . . D
. . . . . . .
. L . . . L .
. . . D . . .
```

The Vessel starts with **5,000 vitality**, gaining 55% per extra nearby participant up to 4×. It can use all 22 innates and follow a throw with a beam or a dash with Thunderclap. Either alignment can trigger a Covenant Breach.

| Phase | Response |
| --- | --- |
| Awakening · The Ferryman Wakes | Read the cast above the boss bar. Break sight before release. |
| Unbound · The Broken Rainbow · 70% | World Suture pulls and consumes exposed projectiles except tridents. Take cover or move beyond 24 blocks during its two-second warning. |
| Reconstitution · below 50% | Once per fight it can recover a quarter of maximum vitality. Deal 8% of its maximum in five seconds, place amethyst at its feet or use a Light dominion to interrupt. |
| Last Covenant · 35% | The Orrery choice returns for 15 seconds and the Registry choice for 20 if you completed the ferry. Listen for the name of the power you used to answer Iven. |
| Last Firmament · below 15% | Get behind a wall or more than 32 blocks away before the wave throws you. |

**Draw the Vessel away.** Aim Lightning Strike at empty ground or a clear roof 8–32 blocks from the boss. It looks towards the flash and can move towards it for three seconds. A hit or a close target breaks the distraction. Wind-ups and Reconstitution take priority. Everyone shares the same ten-second window between distractions. A strike aimed at the Vessel itself still counts towards a lightning counter when appropriate.

**Call back a stolen gift.** The seven crews knew a way to make the ferryman let go. Take a rubbing from a throne to learn that kingdom’s counter. Watch the boss bar for the kingdom and the incoming power. If you are the target, crouch at release with its crystal in either hand. Keep the Vessel in sight within 32 blocks. The cast fails and the crystal takes ten seconds to recover. You keep the stone. Amethyst and other magic restrictions still apply. A single colour protects its holder.

**Recognise the thief.** Once you solve Stolen face, you can interrupt the First Vessel when he targets you. Keep a plain spyglass trained on the real boss within 24 blocks until release. Clear the line of sight and put away the Dark or Light crystal. Crystal counters take priority. With the two [Late Step](docs/quality/the-late-step.md) notes you can also counter empty-handed within 12 blocks. Clear your main hand before the warning, aim at the boss and jump just before release. The jump and spyglass share ten seconds of recovery.

**Cover another player.** Collect all seven throne rubbings. Hold the Rainbow Crystal, select the matching colour’s mode and crouch within eight blocks of your teammate at release. Two players without teams can both crouch to agree. Keep sight of your friend and the Vessel. Both players must be within 32 blocks of the boss. The target gets first chance, then the nearest eligible ally. Only the successful crystal cools down. A recent fight between you prevents a rescue.

| Crystal | Stolen power | Rainbow mode |
| --- | --- | --- |
| Red | Fireball | Inferno |
| Orange | Breezy Bash | Cloning |
| Yellow | Lightning Strike | Size Shift |
| Green | Plant and Healing Acceleration | Life Bloom |
| Blue | Ice Manipulation | Chrono Stop |
| Indigo | Energy Drain | Middleworld Gateway |
| Violet | Telekinesis | Soul Link |

**Breaking the seals** · The boss bar counts down the lightning hits left during each two-second warning. Aim Lightning Strike directly at the Vessel. World Suture needs two damaging primary strikes, Last Firmament needs three. Allies share the count. Leave time for the eight-tick charge and the boss’s damage immunity between hits. Conducted arcs, splash damage, blocked bolts and mastery repeats do not count. A rising impact note marks each remaining seal. A final clash and a message confirm the interruption.

**Drops** · Miniportal, Nether Star and a one-in-three chance of an Animated Artifact Star.

**Shared boss credit** · Up to 24 Light contributors. An eligible finisher has a reserved place. In a larger raid, the other places go to the strongest contributors measured against each role’s threshold. Other players must be alive within 96 blocks at victory and contribute in the last minute through eight damage, six actual healing to a participant or 20 ticks of control. The 128-block story radius is separate. Participation tracking covers 512 players per boss and 64 active encounters.

**Other inhabitants** · Hollowed hunt non-Darkness players. Radiant Sentinels hunt Darkness. Both can use fireballs and lightning. Common guardians have 100 health, 12 armour and 16 attack. Each owner can have four normal and two elite guardians, with a global cap of 64 guardians and invaders. Orange summons Echo Clones. Shadow belongs to one player. Power Test Actors stand in for players in test encounters.

## Infection and purification

**Exposure.** Stand within two blocks of a Darkness bearer using the Dark Crystal. Spend **72,000 active ticks** in the Dark Realm, three Minecraft days or about one hour at 20 TPS. Sleeping and time commands add nothing. Death, Spectator and frozen time do not advance the count. Disconnecting pauses it. Leaving voluntarily clears it. Expect warnings on entry, after each of the first two days and with one minute left. Touching a Darkness block alone does not convert you.

**By blade.** A rank 8–10 bearer equips **Darkness Infusion** on the Shadow Sword to infect an unmarked player, or **Purification** on the Heavenly Partisan to cure an infected one.

- Stay within 24 blocks and land **30 separate uses** of the selected action. Each bolt normally costs 12 energy and has a six-tick base cooldown. Holding use, ordinary lightning and other players’ bolts add no charge. Ritual bolts leave health unchanged.
- Keep the same weapon and selection. The recipient can turn, but a step breaks the charge even if they step back. A gap over four seconds resets it. Walls, protected ground and amethyst can block a strike. A forcefield absorbs even the breaking blow and clears progress.
- A rank 8–10 Darkness target carrying the Shadow Sword can have Shadow cancel Purification even while dismissed. Without the blade he warns his owner privately. Return the sword before the last strike to restore the defence.

First infection wakes Darkness rank 1. Curing restores Light. Each path keeps its own earned progress and energy. Check your slots after switching. Store the rejected blade in a chest before changing sides.

## Ranks and energy

Use **B** to see the 28 nodes of your active maze, missing prerequisites and both routes to the next rank. Unlock branches for perks and focus a node for its title. Respec costs 30 XP levels by default and keeps earned depth. Darkness can hide its title with `/powers darkprefix`. The first player to earn **Origin** or **Nightfall** holds that world’s seat even while offline. Other players stop at rank 9 on that path. Testing never claims a seat.

<details>
<summary><strong>All ranks and both progression routes</strong> · cumulative totals on each path</summary>

Complete either route at each step. Counts carry forward. Light Mastery columns are **casts / power kills / Light memories / bosses**. Pilgrimage uses **casts / Light memories / bosses**. A dash means no requirement. The Ender Dragon, Wither, Warden, Elder Guardian, Ravager and any living target with at least 200 maximum health count as bosses.

| Light | Mastery | Pilgrimage |
| --- | --- | --- |
| 0 Dormant | Start | Start |
| 1 Unawakened | 100 / 10 / – / – | 75 / – / 1 |
| 2 Spark | 300 / 50 / – / – | 200 / 1 / 2 |
| 3 Awakened | 750 / 150 / – / – | 500 / 2 / 3 |
| 4 Adept | 1,500 / 300 / 1 / – | 1,000 / 3 / 5 |
| 5 Weaver | 2,500 / 500 / 2 / 1 | 1,700 / 4 / 8 |
| 6 Arcanist | 4,000 / 800 / 3 / 2 | 2,700 / 5 / 12 |
| 7 Luminary | 6,000 / 1,200 / 4 / 4 | 4,000 / 6 / 18 |
| 8 Voidcaller | 8,500 / 1,800 / 5 / 7 | 5,700 / 6 / 28 |
| 9 Ascendant | 12,000 / 2,500 / 6 / 12 | 8,000 / 6 / 40 |
| 10 Origin | 18,000 / 4,000 / 6 / 25 | 12,000 / 6 / 65 |

Darkness counts kills. Atrocity columns are **passive mobs / villagers / wolves / baby villagers / iron golems**. Predation lists the required targets directly.

| Darkness | Atrocity | Predation |
| --- | --- | --- |
| 0 Unmarked | Start | Start |
| 1 Murk | 25 / – / – / – / – | 10 villagers |
| 2 Shade | 100 / – / – / – / – | 35 wolves, 2 golems |
| 3 Umbra | – / 60 / – / – / 8 | 250 passive, 40 wolves |
| 4 Wraith | – / 70 / 40 / 10 / – | 400 passive, 15 golems |
| 5 Revenant | – / 85 / 60 / 12 / 11 | 130 villagers, 25 golems |
| 6 Dread | – / 125 / 100 / 20 / 15 | 800 passive, 250 wolves |
| 7 Soulblight | – / 200 / 175 / 35 / 20 | 325 villagers, 55 golems |
| 8 Abyssal | – / 300 / 250 / 50 / 30 | 1,500 passive, 600 wolves |
| 9 Voidwight | – / 400 / 375 / 75 / 40 | 650 villagers, 100 golems |
| 10 Nightfall | – / 500 / 500 / 100 / 50 | 3,000 passive, 1,200 wolves, 150 golems |

[All 56 nodes, branch titles, prerequisites and costs](docs/gameplay/rank-catalogue.md)

</details>

| Pool | At rank 0 | Per rank | At rank 10 | Basic recovery |
| --- | ---: | ---: | ---: | --- |
| Light | 250 | +52 | 770 | 1/s |
| Darkness | 500 | +135 | 1,850 | 2/s, rising to 4/s at night or in Darkness |

Sleep refills energy unless Exhaustion blocks it. Runestones restore 40–600 energy by tier. A full reserve leaves the stone untouched. Soulstones and Soul Matrix hold 200, 400, 800 or 1,600 energy. Use to draw up to 100 or sneak-use to deposit. Carried reserves cover a shortfall in inventory order only if the whole cost can be paid. Running a sustained power dry can cost **70% of maximum health** in backlash. End it before the last symbol empties.

## Innate powers

The first roll guarantees one alignment-exclusive option and no duplicate slots. **Light** has Starfall and Plant and Healing Acceleration. **Darkness** has Void Beam and Energy Drain. The other 18 work on either path. Tables show base activation energy before discounts and ongoing drain. Use the ID in `/powers assign`. Innate transformations occur at ranks 3, 6, 9 and 10. [All 242 level profiles](docs/gameplay/innate-levels.md)

| Power and ID | Energy | How to use it |
| --- | ---: | --- |
| Size Morphing · `size_shift` | 20 | Select 0.25–2× at first. Unlock 2.5× at rank 4, 0.125× at 6, 3× at 7 and 4× at 10. Leave headroom. More extreme forms drain faster. |
| Teleport · `time_shift` | 18 | Enter coordinates and a dimension or a unique player or mob name. Guard both ends of the five-second storm. Exact coordinates can put you in solid rock, fluids or danger. |
| Flight · `flight` | 20 | Activate, double-tap jump, then jump to rise, sneak to descend and sprint to accelerate. Recast to give up flight. |
| Starfall · `starfall` | 45 | Light only. Mark a target for a sequence of strikes. Lead a moving enemy or catch a flier in the open. Cover catches strikes. |
| Void Beam · `void_beam` | 22 | Darkness only. Track a line of enemies through the wind-up. Later hits weaken. Wards, living forces and amethyst can stop it. |
| Fireball · `fireball` | 4 | Cast to launch. Sneak-cast to suspend one, cast standing to charge, then sneak-cast to release. Can chip terrain and be reflected. |
| Lightning Strike · `lightning_strike` | 4 | Aim at a creature, even in midair. Roofs intercept it. Wet or conductive targets relay it. Lightning rods ground the chain. |
| Thunderclap · `thunderclap` | 28 | Centre the cone on a nearby foe to hit hardest, turn shots aside and shatter frost for 25% extra damage. Cover stops the wave. |
| Speed Burst · `speed_burst` | 10 | Dash along your aim and strike on arrival. Motion can buy a Second Step before the original cooldown ends. |
| Telekinesis · `telekinesis` | 24 | Lift and steer, sneak to pull closer, sprint to extend, recast to throw or sneak-recast to drop. Players need consent and can be held for three seconds. Major bosses resist. Aim into open air to catch a volley. With [Last Bell](docs/quality/last-bell.md#holding-a-volley), crouch and cast with Orange in your offhand. Two incoming shots or one fireball within 12 blocks trigger a 1.5-second pause. Move before they resume. |
| Energy Beam · `energy_beam` | 22 | Sustain twin eye beams for 18 energy/s until recast. Stay on target to build heat, ignite and thaw. Water creates steam. Start crouched to mend a matching ward instead. |
| Super Speed · `super_speed` | 10 | Sprint for eight seconds with a wake behind you. Water reduces strength to 35%. Higher ranks bend nearby shots. |
| Breezy Bash · `breezy_bash` | 28 | Lift nearby foes, then slam them. An unsafe landing releases them with Slow Falling. |
| Invisibility · `invisibility` | 10 | Toggle concealment. It drains energy and can be exposed by revelation or an eclipse. |
| Time Freeze · `time_freeze` | 45 | Stop ticks in every loaded dimension. Check the drain warning. Recast before running dry. Frozen projectiles resume on release. |
| Forcefield · `forcefield` | 35 | Raise an independent shell for yourself and compatible neighbours within two blocks. Sneaking opts out. Recast to lower yours for free. |
| Vessel Possession · `vessel_possession` | 24 | Steer an eligible host for up to 30 seconds. Your physical body stays behind. [Controls and risks](#controlling-a-host) |
| Astral Projection · `astral_projection` | 32 | Scout within 150 blocks. Follow the tether display back or use `/powers return`. Guard the body. |
| Energy Drain · `energy_drain` | 30 | Darkness only. Hold a two-second tether to take player energy or mob health. Crouch for eight consecutive ticks to resist a drain. A blocked final hit on a mob grants no finishing energy and applies no Wither. Your own Time Shift body cannot feed the tether. Crouch-cast to offer energy. |
| Ice Manipulation · `ice_manipulation` | 22 | Freeze exposed stone or soil, cross water on frosted ice or harden lava. Slow targets, embrittle armour and freeze susceptible mobs. |
| Plant and Healing Acceleration · `plant_healing_acceleration` | 24 | Light only. Aim at a plant to grow it. Crouch-cast to heal yourself, visible players within two blocks (including enemies) and your own injured pets. Leftover healing repairs Light wards up to their original strength. Amethyst blocks the pulse. |
| Double Health · `double_health` | 24 | Toggle 2× maximum health, reaching 6× at rank 10. Deactivation preserves health percentage. The starting heal has a ten-second lock. |

<details>
<summary><strong>The twenty-two stars</strong> · original acts and what the infection remembers</summary>

| Power | What saved someone | What came back wrong |
| --- | --- | --- |
| Size Morphing | A boy slipped through a keyhole and lifted a house clear of the flood. | Every pupil in a distant schoolhouse widened. |
| Teleport | Five seconds of rain carried travellers across a missing bridge. | A drowning man coughs up that rain every morning. |
| Flight | The mapmaker climbed the string of a kite carrying the survivor list. | The shadow kept walking after its owner took flight. |
| Starfall | The astronomer marked gaps in the stars where the Unseen stood. | One gap moves whenever she lifts her pen. |
| Void Beam | A miner opened a black seam wide enough for six prisoners. | A hand beyond the opening traced its shape. |
| Fireball | A baker threw the ferryman a coal that lit in the rain. | Every oven shared one hungry flame. |
| Lightning Strike | A roofer saw rain on invisible shoulders. Lightning exposed twenty skeletons. | The next storm drew their bones in an empty square. |
| Thunderclap | The smith’s hammer split an avalanche around the hospice. | Her son felt each blow in his pulse. |
| Speed Burst | A girl outran her own warning arrow to the gate. | A second warning in her handwriting told her to run again. |
| Telekinesis | An apprentice turned the key in a dead locksmith’s pocket across the river. | The apprentice felt his own wrist turn. |
| Energy Beam | A keeper replaced a shattered lens with the light of his hands and guided nine ships home. | A tenth ship arrived with the keeper at the helm. |
| Super Speed | A courier ran the mill wheel to keep the nursery pumps moving. | Wet footprints followed his funeral cart. |
| Breezy Bash | A sailmaker breathed into a toy boat and filled every sail. | The tide followed the toy inland. |
| Invisibility | A tailor cut a coat to fit the gaps in the rain. | The space under the empty coat kept breathing. |
| Time Freeze | A child crossed a bridge between the hammer and the bell. | Footsteps still cross that single instant. |
| Forcefield | An old woman sheltered half the town under an umbrella. | Its ribs turned inwards and locked the doors. |
| Vessel Possession | A daughter steered the ferry with her blind father’s hands. | She saw the river whenever she closed her eyes. |
| Astral Projection | A sleeping boy followed a swallow out of the smoke and woke with a map in ash. | His body got up to open the window before he returned. |
| Energy Drain | An innkeeper caught white fire in a cup, freeing the people in the square. | The inverted cup drank through its base. |
| Ice Manipulation | Frost carried a hundred steps beyond the first stone of a bridge. | A second mason worked below the ice, down to the same scars. |
| Plant and Healing Acceleration | The baker’s last grain fed the infirmary by dawn. | Every patient dreamed the same field. |
| Double Health | Iven lent the Vessel a second heartbeat. | When the spell ends a heart still beats under the floor. |

</details>

## Crystals

All ten recipes are shapeless. For the first seven combine **one amethyst cluster and one diamond** with the two listed ingredients. The final three rows give complete recipes. Put spare amethyst away before casting. Use a crystal to cast, sneak-use to select a supported mode.

| Crystal | Ingredients | Action |
| --- | --- | --- |
| Red | Red dye + blaze rod | **Inferno** follows you for eight seconds, burning within 12 blocks. Keep away from homes. |
| Orange | Orange dye + honeycomb | **Clone Swarm** calls three unarmed, 80-health Echoes for a minute. Switch to **Creativity Manifestation**, select a plan and aim at clear ground. Look steeply up and sneak-use in building mode to reopen plans. |
| Yellow | Yellow dye + golden apple | **Size Shift** lasts 20 seconds. Choose 0.25×, 0.5×, 0.75×, 1.5×, 2×, 4×, 6× or 10×. Dismount and allow room for movement. |
| Green | Green dye + moss block | **Life Bloom** heals players within 20 blocks, excluding recent enemies and rival teams. Regeneration and absorption follow. Amethyst Poisoning and Exhaustion remain. A caster free of Darkness breaks unfinished Darkness Infusion on themselves, visible teammates and visible allies who crouch. A completed infection still needs the Light rite. Aim at a visible, hostile, unowned Darkness Creature to interrupt its volley and root it. Base duration is 3.5 seconds, halved for an elite. Nearby Darkness growth pauses within three blocks for five times the root duration. After release the creature resists another root for four seconds. |
| Blue | Blue dye + clock | **Chrono Stop** freezes the world until recast or 1,200 control ticks. **Dreamwalking** lets you steer a host. After the [summit crossing](docs/quality/ash-meadow.md#second-breath), **Second Breath** costs 20 energy and shares Blue’s 12-second cooldown. Crouch-use Blue in your main hand on a visible teammate below half health within ten blocks. If neither player has a team, both must crouch. It restores up to two hearts, capped at half health, puts out fire, refills air and grants speed and water breathing for four seconds. |
| Indigo | Lapis lazuli + ender pearl | **Middleworld** carries your group to the Between. Bring a bell. |
| Violet | Purple dye + chorus fruit | **Soul Link** connects 2–8 souls for ten seconds. Wounds spread up to each target's damage cap. |
| Rainbow | All seven colour crystals + Nether Star | **Sevenfold Convergence** selects Inferno, Clone Swarm, Size Shift, Life Bloom, Chrono Stop, Soul Link or Middleworld. Pick a glyph or press 1–7. Cast to reveal a silhouette. Mode switching keeps cooldowns. |
| Light | Amethyst cluster + ghast tear + glowstone + gold block | **Light Realm** leads to the Concord. |
| Dark | Amethyst cluster + echo shard + crying obsidian + soul sand | **Dark Realm** takes an infected guide and nearby companions into Darkness. |

**Crystal sight** · Raise a vanilla spyglass in your main hand with a crystal in your offhand. Hold it steady for half a second. Light reads visible targets within 48 blocks, including the Vessel’s full raid vitality. Darkness wielders can use the Dark Crystal to spot an invisible target or a creature hunting them within 32 blocks in a narrow forward cone. Only the viewer gets the reading. Walls, amethyst, protected zones and locator consent still apply.

**Orange plans** · Choose Creativity Manifestation, then sneak and use while looking steeply up to open the plans. Scroll or click the centre to change pages. Aim at clear ground. Stand outside the footprint for buildings with raised floors. Entrances face you. For the bridge, aim where the near end should start. If any required block is occupied or protected, the cast leaves the site unchanged. The numbers below include roof overhangs and foundation steps.

| Plan | Width × depth × height | Inside |
| --- | --- | --- |
| Amber Redoubt | 7 × 5 × 6 | Face the attack and aim at your feet. Glass stops arrows. A canopy covers the centre. Step back one block to run out either side. |
| Amber Atelier | 11 × 11 × 12 | Twin stonecutters and an amber work light |
| Pilgrim Bridge | 7 × 16 × 7 | Roofed crossing with two deck lights |
| Roseglass Library | 13 × 13 × 13 | Glazed reading room with a ladder to the stacks |
| Astral Watchtower | 11 × 11 × 16 | A lit mast leads up to the observation deck |
| Blossom Conservatory | 11 × 14 × 10 | Planted beds and a potting bench |
| Saffron Court | 11 × 11 × 10 | Two entrances and a sun mosaic |
| Desert Shelter | 9 × 10 × 13 | Wind tower and recessed seating |
| Plains Shelter | 13 × 11 × 12 | Hearth, chimney and sheltered porch |

<details>
<summary><strong>The ten crystal inscriptions</strong></summary>

- **Red** kept a summer folded inside a coal when the Unseen wrote winter into the town.
- **Orange** rebuilt the east ward down to the crooked stair. A second mason emerged to complain.
- **Yellow** took the bearer through a hairline crack and brought him back carrying the tower.
- **Green** holds a leaf pressed before the infection. Each spring its veins grow deeper into stone.
- **Blue** opened a way into the dreams of the people the Concord froze.
- **Indigo** records the crossing between versions of the river.
- **Violet** remembers the seven hands that bled together at the Covenant’s first pact.
- **Rainbow** shows seven rays and the eighth shape where the bearer stood.
- **Light** holds the last instant before a raindrop strikes the Witness’s sundial.
- **Dark** lets your reflection move before you do. Shadow has been watching.

</details>

## Grimoire spells

Search stronghold corridors. Sneak-use a book, select the page, choose **Prime this ritual**, then use it standing. Keep the same item, focus, line of sight and position through the channel. Damage or losing the target can interrupt it and refund half the activation cost. Spells use your normal energy. Times assume 20 ticks/s.

| Book and spell | Energy · cooldown · channel | Use |
| --- | --- | --- |
| Celestial · Soul Compass | 14 · 10s · instant | View through one uniquely named, loaded mob or consenting player. Your body stays vulnerable. Use `/powers return` to end the view. |
| Celestial · Augury of the Living Sky | 16 · 30s · 1s | Check weather, moon, force pressure and time to the next realm event. |
| Celestial · Cartographer's Star | 24 · 60s · instant | Search `biome <id>`, `structure <id>` or `landmark <name>`. Limits are 4,096 blocks for biomes and 64 chunks for structures. |
| Celestial · Heavenfall (Celestial Ruin) | 100 · 60min · 10s | Mark a catastrophic strike. See the warning below. |
| Deep · Dimensional Anchor | 22 · 60s · 2s | Stop eligible targets from teleporting or crossing dimensions. Neither Herald nor the Vessel can be bound. |
| Blight · Blood Reading | 12 · 10s · 1s | Read health, armour, allegiance, effects, recent damage and healing, ward status and amethyst exposure. |
| Blight · Grave Recall | 10 · 10s · instant | Locate your last death for seven game days. In the same dimension you also get a bearing. |
| Wild · Purification Circle | 20 · 30s · 2.5s | Heal allies within eight blocks. Sacred dust or an inert stone cleanses, soul dust or a bound stone severs Soul Link, blood dust or a dark stone relieves Exhaustion or an anchor. This does not cure player Darkness. |
| Wild · Verdant Tending | 22 · 30s · 2s | Grow plants, water farmland and extinguish local fires. |
| Wild · Hearth Sanctuary | 28 · 50s · 2s | Aim at another player within 32 blocks to gift a ward of your colour with 40 + 28 integrity per rank. Aim at ground to give up to 32 nearby beings within three blocks 40 each. Sneak to decline. |
| Abyssal · Ward-Breaking Ritual | 26 · 60s · 4s | Suppress a targeted powered Amethyst Ward for 45 seconds. Cast from outside its field. |
| Abyssal · Dispel | 18 · 25s · 1s | Inspect and remove the nearest eligible field, removable effects or an anchor. Amethyst Poisoning survives. |

The five books are *The Celestial Grimoire*, *The Deepbound Grimoire*, *The Blighted Testament*, *The Verdant Canticle* and *The Abyssal Codex*. Their IDs end with `imported_book_grimoire_<school>`. Unbound variants resolve to an existing school. Infernal IDs remain hidden, inert compatibility aliases.

### Heavenfall

**Preview first** with `/powers ruin preview`. After the channel a one-minute omen persists through logout and restart. `/powers ruin cancel` stops the nearest staged strike in your dimension before the final five seconds. The final charge pulls actual blocks into the sky. The last six seconds are the dive.

Peak damage is 50,000 with a rank-dependent reach of 6,000–9,000 blocks. The prepared area spans 19 × 19 chunks. Crater radius ranges from 120 to 200 blocks, with outer damage and branching scars up to 360 blocks in loaded terrain. Terrain protection still applies. Protected containers may be left suspended. A whiteout covers excavation for at least five seconds before fading over three. Ringing can last 34 seconds.

## Astrolabe rites

Either path can unlock these 16 rites. Choose with **H**, cast with **J** or use `/powers rite <key>`. A supported follow-up costs no additional energy. Red Grip, Ember Eyes and Stormheart replace each other.

| Rite | Key | Rank | Energy | Recovery | Use |
| --- | --- | --- | --- | --- | --- |
| Hour Tide | quickening | 5 | 35 | 35s | Accelerate a full day into 12s. Release or recast to stop early. |
| Last Thread | rewind | 7 | 60 | 90s | Set a 60s anchor. Recast or take lethal damage to return in the same world. Nearby surviving mobs can return with you. Inventory and XP stay current. Void and `/kill` bypass the anchor. |
| Worldweave | rewrite | 6 | 55 | 45s | Create a Cherry Grove or, in Darkness, a Pale Garden. Sneak on cast for Snowy Plains or Desert respectively. Recast within 60s with the area loaded to undo. |
| Stillstride | stillstride | 5 | 36 | 25s | Run at high speed for 10s as nearby mobs and hostile projectiles slow almost to a stop. Other players stay mobile. Recast to end. |
| Stormheart | stormheart | 7 | 64 | 40s | Fly for 15s as lightning forks around you. Aim and recast to dive or sneak and recast to land. |
| Red Grip | grip | 2 | 24 | 8s | Hold on a mob, aim to move it and scroll to adjust distance. Left click to crush, right click to rend or release to throw. With tap casting, sneak or sprint on recast to crush or rend. |
| Ember Eyes | gaze | 3 | 28 | 10s | Sweep twin beams through enemies, logs and leaves. Release or recast to stop. |
| Unbinding | sunder | 4 | 40 | 18s | Turn a creature to drifting ash on a lethal hit. Sneak to sweep a group. |
| Hollow Print | effigy | 6 | 48 | 24s | Aim through an ordinary mob at a wall within 8 blocks behind it. A killing flash leaves its silhouette for 17s. Without a wall, look down at the ground behind its feet. Sneak to mark a group. |
| Event Horizon | horizon | 7 | 65 | 42s | Open a growing singularity. Aim repeated casts of Lightning Strike at the core to collapse it. Recasting cannot close it. |
| Sundering | sundering | 6 | 54 | 36s | Disrupt grounded foes and interrupt a drawn bow or raised shield. The crack opens shallow shelves at rank 6, cuts wider at 8 and breaks both banks at 10. Wider cuts spend the same block budget faster. Crouch to send the shock without splitting the ground. Cast again to stop it. |
| Reclamation | reclaim | 4 | 32 | 16s | Mend recent magical damage to nearby soil and stone. Leave the hole clear of players and buildings. |
| Tremorsense | tremor | 2 | 12 | 6s | Stand on solid ground. Follow the sparks toward grounded monsters. A low click means the nearest is below you. |
| Magnetism | lodestone | 3 | 28 | 18s | Aim at a lodestone. For 16 seconds it turns flying arrows toward itself. Solid cover blocks attraction. |
| Last Sanctuary | refuge | 5 | 48 | 30s | Aim at a bell. For a minute it spends stored power to protect villagers and repair nearby matching wards. Charge it with Lightning Strike. |
| Great Silence | silence | 8 | 62 | 45s | Aim at an amethyst block from outside its natural range. For 20 seconds it suppresses exposed opponents. Break the block to end it. |

### Event Horizon

The black hole pulls the caster from the first stage, even in Creative and testing. Other Survival players opt in with `/powers consent teleport allow` under the default policy. A raised forcefield protects its wearer. Pull expands from 22 to 32 blocks as the core grows to a ten-block radius. It eats real terrain. Leaving or unloading the focus puts it to sleep. Growth and previous strikes persist through restarts.

**Aim Lightning Strike directly at the visible core.** Several players can contribute. Weather and Stormheart do nothing. At caster rank 10 the thresholds are cumulative.

| Stage | Begins | Total direct hits to collapse |
| --- | --- | ---: |
| I | On cast | 12 |
| II | 10s | 24 |
| III | 25s | 48 |
| IV | 45s | 96 |

### Alternative book casts

Hold the focus in the off hand and keep aim throughout the channel. You need the rite’s rank and pay the book’s energy and cooldown.

| Spell | Focus and aim | Rite |
| --- | --- | --- |
| Dimensional Anchor | Nether Star, top face of a block | Event Horizon |
| Dimensional Anchor | Compass, lodestone | Magnetism |
| Dimensional Anchor | Echo Shard, amethyst block beyond suppression range | Great Silence |
| Verdant Tending | Moss block | Reclamation |
| Hearth Sanctuary | Bell, placed bell | Last Sanctuary |

Keep one travelling fault or bound block active at a time. Break its anchor, move more than 64 blocks away or leave the dimension to release it. A Lightning Strike adds 24 points to a sanctuary bell. Two to five strikes break a magnetic or silence field without breaking its block.

Reclamation remembers up to 8,192 cells per dimension for two minutes in the current session. It repairs natural ground from the bottom up, skipping occupied spaces, new construction, containers and ore veins. It cannot reconstruct a whole Heavenfall crater.

## Mythic weapons

Both blades require Creative or `/give`. **Heralds drop different weapons.** Sneak-use a blade and click **Catalogue** in the centre. Releasing Shift there holds the wheel open. Each blade has a searchable list ordered by power. Double-click an entry or press Enter to equip. Select a row and press **1–8** to save or swap a favourite. On the wheel, click or press a number to equip, right-click an icon to cast its crouching variant. Releasing Shift over a glyph selects by default. Release-to-cast is optional.

Start with the weapon in hand. Keep it in a directly accessible inventory slot to sustain its effects. Storage inside another item does not count. Store the opposing weapon in a chest. The Shadow Sword blinds and withers uninfected carriers and summons Hollowed. The Partisan exposes and hurts infected carriers and calls Sentinels.

| Catalogue | Shadow Sword · `powers:lycanbane` | Heavenly Partisan · `powers:heavenly_partisan` |
| --- | --- | --- |
| Total | **58** | **61** |
| Innates | 18 shared + Void Beam, Energy Drain | 18 shared + Starfall, Plant and Healing Acceleration |
| Crystal actions | 10, excluding Light Realm | 10, excluding Dark Realm |
| Rites | 15, excluding Reclamation | 14, excluding Unbinding and Hollow Print |
| Spells | 9 from Celestial, Deep, Blight and Abyssal | 8 from Celestial, Deep and Wild |
| Unique actions | 4 | 9 |

**Shadow Sword** · Melee gains 10% of base damage per Darkness rank, up to double at rank 10. The sword accelerates energy recovery. Nightfall removes artifact recovery, while rites and spells retain their timers.

| Rank | Action | Base energy | Effect |
| ---: | --- | ---: | --- |
| 1 | Call the Hollowed | 18 | Summon allied Darkness Creatures. |
| 1 | Blight Ground | 20 | Spread Darkness through eligible ground beneath you. |
| 1 | Nightfall Dominion | 100 | Toggle Strength X, Resistance IV, Regeneration V, Fire Resistance, Speed IV and hostile Wither pressure within 24 blocks. |
| 8 | Darkness Infusion | 12/bolt | Infect a still player in 30 strikes. |

**Heavenly Partisan** · Origin reduces artifact cooldowns by 60% and strengthens support effects.

| Rank | Action | Base energy | Effect |
| ---: | --- | ---: | --- |
| 1 | Call the Radiant | 18 | Summon allied Radiant Sentinels. |
| 2 | Consecrate Ground | 20 | Convert eligible ground to Pure Light. |
| 4 | Covenant Chain | 25 | Share wounds and heal allies for 30 seconds or tether an opponent. Breaking sight or range disrupts hostile links. |
| 5 | Daybreak Wave | 32 | Harm Darkness, heal others, cleanse and sweep unprotected projectiles from the cone. |
| 6 | Heaven Gate | 40 | Create one temporary owner-controlled pair of gates. |
| 8 | Solar Firmament | 60 | Repel projectiles and enemies and heal Light allies for eight seconds. |
| 8 | Purification | 12/bolt | Remove a still player’s infection in 30 strikes. |
| 9 | Second Dawn | 80 | Give a single-use death ward lasting five minutes. |
| 10 | Host of Heaven | 100 | Call two elites, consecrate the ground and raise a dominion field. |

## Shadow

Reach **Darkness rank 8–10**, carry the Shadow Sword and press **G** or type `Shadow, come` in normal chat. There is no spawn egg. Shadow can take a sequence of up to four orders. He waits for a task or journey to finish before starting the next. A new order replaces the pending plan. His actions use server game state. The optional dialogue model can speak while the combat and movement systems act independently.

### Giving orders

| Try saying | What to expect |
| --- | --- |
| `Shadow, reveal yourself`, then `Shadow, stay here` | Leave Shadow on safe ground. Move 1–10 blocks away and keep him in sight. |
| `Shadow, swap places` | Trade places to escape a corner or leave Shadow in an enemy’s path. Both landing spots must be clear and permit travel. A successful swap costs Shadow 160 energy and takes five seconds to recharge. |
| `Shadow, mark the zombies I can see` then `Shadow, kill them` | Preview the group first. Your marks last 20 seconds. Newly arriving mobs never replace a lost mark. |
| `Shadow, take out the two closest skeletons` | Focus a species and a count. Try nearest, farthest, weakest or strongest. |
| `Shadow, kill the mobs in front of me then come back` | Pursue the visible group. Say **hostiles** if you want to spare neutral mobs. |
| `Shadow, how many are left?` · `Shadow, leave them alone` | Get an update or cancel the hunt. |
| `Shadow, attack Finch` · `Shadow, use lightning on Finch` | Pursue a named target or cast once. A direct order can name another Darkness player. Ambiguous names fail. |
| `Shadow, freeze them` · `Shadow, do that again` | Refer back to the target or repeat a recent order. |
| `Shadow, shield me` · `Shadow, watch my back` · `Shadow, stand down` | Request a ward, guard duty or disengagement. Ask him to fight close, skirmish or stay ranged. |
| `Shadow, scout ahead` · `Shadow, what are you looking at?` | Scout along your aim or report what **he** can see. |
| `Shadow, show me what you see` | Borrow his sight within 32 blocks. Your own body remains vulnerable. Sneak or ask him to return your sight. |
| `Shadow, sense players` · `Shadow, sense diamond` | Scan entities within 32 blocks or loaded ore within six blocks of Shadow. Results stay private. |
| `Shadow, remember this place as camp` · `Shadow, list places` | Store up to 16 private points. Remove one with `Shadow, forget place camp`. |
| `Shadow, go to camp then scan for danger and guard there` | Same dimension, loaded destination, up to 128 blocks away. Guard lasts up to five minutes. |
| `Shadow, track Finch and tell me when they move` · `Shadow, report in` | Monitor a consenting player for up to 90 seconds. Cover pauses the reports. Once the player comes back into view, Shadow can report a change of course. Five seconds out of sight ends the pursuit. Say `Shadow, end your watch` to stop. |
| `Shadow, escort Finch` · `Shadow, end your escort` | For up to 90 seconds he follows a visible player and fights mobs targeting them. The player must be within 32 blocks of Shadow and 64 of you. By default use `/powers consent locator allow` and `/powers consent companion allow` as the escorted player. Losing sight pauses pursuit for up to five seconds. Revoking consent ends it. |
| `Shadow, who’s coming for me?` · `Shadow, report in` | Check current threats or an active assignment. He can explain what blocked his view. |
| `Shadow, retrieve the arrows` · `Shadow, conjure 12 dirt` | Retrieve public drops, your own drops or items reserved for you within 32 blocks of Shadow once pickup is allowed. He can also make permitted supplies. Conjuration cannot produce admin items, spawn eggs or mythic weapons. |
| `Shadow, take me to the Rainbow Hub` | In Middleworld, hold Indigo or a Rainbow Crystal set to Middleworld and stand still for the crossing. |
| `Shadow, why does Red come last?` | Hear the smith’s story and check what you still need for his gift. |
| `Shadow, how do I cross the lava in the Orange cavern?` | Get directions to the obsidian islands and the dry passage. |
| `Shadow, who needs our help?` | Hear all active calls at the Hub, or only linked watches elsewhere in Middleworld. Asking on its own leaves his orders running. |
| `Shadow, take me to the Overworld` · `Shadow, follow` · `Shadow, stay` | Travel, recall or wait. Operators and unrestricted testers can also request safe group teleports, healing and XP. |
| `Shadow, what should I use?` · `Shadow, why did you use that?` | Get a recommendation or ask about his last combat choice. |
| `Shadow, why didn’t that work?` · `Shadow, are you hurt?` | Identify a failed cast or check his condition. |
| `Shadow, what’s the Vessel casting?` · `Shadow, how do I stop him?` | Read the visible Vessel’s wind-up, remaining lightning seals or counterplay. |
| `Shadow, where is the Blue watch?` · `Shadow, where is the next watch post?` · `Shadow, which bells are linked?` | Ask privately for a specific post, the next missing one, or your linked watches. |
| `Shadow, where is my next fare?` · `Shadow, directions to the Tidehaven throne` | Get a private route to a missing rubbing or a specific throne. |
| `Shadow, how badly hurt is the mob I’m aiming at?` | Check a visible creature’s condition without leaving combat. |
| `Shadow, who made Darkness?` · `Shadow, go on` | Hear his account of Bellwake. His answers change with your discoveries and decisions. |
| `Shadow, am I imagining you?` · `Who can see you?` · `Can my friend hear you?` | Ask about his current form in private. He can check the player in your sights. Asking leaves the camera and his form alone. |
| `Shadow, which gate is left?` · `Shadow, which way down?` · `Shadow, how do I get out of here?` | Get directions for the gate you still need or your current gallery in the sun hall. |
| `Shadow, reveal yourself` · `Shadow, hide yourself` · `Shadow, dismiss` | Make him physically present, return him to your mind or end the manifestation. |

**Energy Drain.** Against a player, Shadow can steal up to 160 energy for a cost of 30. When choosing his own attacks he skips the drain if it would cost as much as he could take. Watch for a damaging follow-up when the target runs dry. Against ordinary mobs, the drain still draws on health.

**What counts as visible.** The server checks your facing direction and line of sight within 32 blocks. It can select up to 12 visible mobs. A group order excludes players, owned pets and allies. When borrowing his sight you use Shadow’s viewpoint. He can reposition for a clear shot, change tactics when attacks fail or report losing the trail. Server PvP rules, range, amethyst, energy and protected targets still apply.

**Hidden** · Only you see your dark reflection. It ignores physical attacks, collisions, mob targeting and Event Horizon. **Revealed** · Other players see the same body and hear ordinary replies. He has ten hearts, 20 armour, 12 toughness, 80% knockback resistance and 40% reduction against damage that respects resistance. Darkness accepts him. He regenerates one heart every five ticks unless Pure Light or amethyst interferes. Death ends active tasks. Recall him after five seconds at one-quarter energy. Memory survives.

**Combat decisions.** For a marked opponent he looks two casts ahead. He can pressure a ward, freeze a target for Energy Beam, conserve energy with a precise finisher or fall back to recover. He checks the result before committing to the second cast. This runs on the server with any dialogue model or none.

**Defence.** Shadow can shelter you from incoming shots and interrupt possession, Dreamwalking, realm binding, forced travel, scrying, hostile chains and drains. He can protect your mind while hidden. Revealed, he must stay within 24 blocks. A successful interception costs 600 from his 1,850 energy, covers one second and recovers in eight seconds. For a friendly demonstration give consent and join the same team, or dismiss him first.

**Limits and memory.** He can use innate combat powers and his sword arts. The only crystal he can conjure is Dark. It takes a full energy pool, one minute standing still while revealed, and no duplicate in your inventory or ender chest. He remembers up to 24 redacted turns, his last two distinct moves for a minute, and the latest 16 server-authoritative magic attempts for five minutes. Reward or discourage a move with `Shadow, good` or `Shadow, don't do that`. `Shadow, reset what you learned` resets combat learning separately. His private agenda progresses through Whisper, Invitation and Covenant.

### Dialogue setup

Install one edition per host. Both work offline without Ollama, accounts or API keys. Only the server needs the model. Leave room for the JAR, its verified copy under `.powers/shadow` and Minecraft itself.

| Edition | Host | Included dialogue | Extra cache / suggested extra RAM |
| --- | --- | --- | --- |
| `powers-1.0.9-shadow.jar` | Apple silicon with Metal, Linux x64 or ARM64 CPU | [Qwen3 4B Instruct 2507](https://huggingface.co/Qwen/Qwen3-4B-Instruct-2507) · [Q3_K_M](https://huggingface.co/unsloth/Qwen3-4B-Instruct-2507-GGUF) | 2.1 GB / 3–4 GB |
| `powers-1.0.9-shadow-compact.jar` | Windows x64, Intel or Apple silicon Mac, Linux x64 or ARM64 | Qwen2.5 1.5B Instruct · Q4_K_M on CPU | 1.1 GB / 1.5–2 GB |

- **Status** · Say `Shadow, mind status`. The host needs writable storage and permission to start a child process. Linux needs glibc and libgomp. The model warms up in the background and sleeps after 20 idle minutes. Initial graphics compilation can take over a minute.
- **Response times** · Commands, combat, observations and recall work during startup. One shared worker handles free conversation. It accepts up to three outstanding turns depending on measured speed. A busy, slow or incompatible host uses local game knowledge and fallback dialogue. The host allows 2.2 seconds for a generated reply, including time spent waiting. Generation cannot execute game commands.
- **Existing model setting** · `config/powers-shadow-model.txt` selects an existing local Ollama model by name. Rename that file to use the bundled model or set it to `off` to disable generated dialogue. Restart the host after changing it.
- **Privacy** · Local replies can use the question, recent exchanges, equipment, visible targets, damage, tasks and ward state. Ordinary chat can address Shadow. Announcements and private command messages do not issue orders. [Remote dialogue policy](docs/security/shadow-remote-dialogue-threat-model.md)

- **Optional local upgrade** · On a host running the bundled JAR, put a trusted ChatML-compatible GGUF in `config/powers-shadow.gguf`. Put the single word `gguf` in `config/powers-shadow-model.txt` and restart. Remove the text file and restart to restore bundled Qwen. Larger models need more memory and can take longer to speak. Neither choice requires Ollama.

## Combat and counterplay

| Situation | Response |
| --- | --- |
| Powers stop working | Clear your inventory, equipment and cursor of amethyst. Shards, buds, clusters, blocks, budding amethyst, the amethyst greatblade, greatpick, greatshovel and even a carried Amethyst Ward count. Dropped items are safe. Move beyond six blocks of a natural suppressor or unpowered ward, 20 by default if powered. Channels can end even in testing. Existing shells and lingering damage can persist. |
| Incoming projectile | Arrows fall at a forcefield. Fireballs burst at the surface and lightning grounds there. Reflections have a one-bounce limit. Telekinesis in open air intercepts up to eight projectiles for five seconds. Recast to release, sneak-recast to drop. Your own shots, tridents, pearls and fishing hooks pass through the catch. |
| Breaking a forcefield | Matching magic costs the shell 75% integrity damage, opposing magic 125%, other damage 100%. The shell absorbs the entire breaking hit. Falling into the void and `/kill` bypass it. Crouch-cast Energy Beam to repair a compatible shell. |
| Coordinating a cast | Two allies of one alignment cast the same innate within two seconds and 12 blocks. Concord restores the greater of 50 energy or 20%, grants ten seconds of protection and deals 48 damage to opposing targets. Each pair waits ten seconds. |
| Transferring power | Both players crouch within 12 blocks. Have the recipient hold redstone and aim Energy Drain at them to offer energy. |
| Harvesting a storm | Rank 8+, Lightning Strike equipped, copper ingot in hand. Crouch within eight blocks of a visible lightning rod during a natural strike for 16–24 energy. Recover for one minute. |
| Crossing attacks | Fire and ice make steam. Energy and Void beams compete for pressure. Opposed Light and Darkness can outline targets in an eclipse. [Read the visual and sound cues](docs/gameplay/reading-the-battle.md) |

### Controlling a host

Use Vessel Possession or Blue Dreamwalking. A player must be at most your rank and allow the appropriate link. Shadow can intercept. Your own body stays behind.

- Move, look and jump to steer. Attack within the host’s reach. Use on a mob to leave.
- On a player, select their hotbar with numbers or scroll. Block, use ranged weapons, a combat crystal or a mythic weapon. Cast their slots with V/X/C. The host pays energy, ammunition and durability. Inventory transfers, food, chained mind links, destination menus, time stops and catastrophes are unavailable.
- Sneak-use or run `/powers return`. Either player can end a link. If Shadow answers you, say “Shadow, wake me up” or “Shadow, bring me back to my body”. This private order closes borrowed Shadow sight first. It can only end your own link. Their original slot returns. A dead host sends you back under Divine Wrath.
- **Darkness backlash** hits your body immediately and once a second. Lose 2.5% of maximum health plus 0.5% per infected player rank, 5% for an infected mob, 10% for a Dark Herald or revealed Shadow, 15% for the First Vessel. A forcefield absorbs it until broken. Observation alone is safe.

## Items and crafting

The registry currently contains 260 gameplay/block rows. The [full catalogue](docs/gameplay/item-catalogue.md) lists each ID. Check [restricted supplies](NATURALLY_UNOBTAINABLE_ITEMS.md) before planning a survival run.

### Arcane Crucible

Craft `CEC / AEA / OOO` with crying obsidian C, echo shards E, amethyst shards A and obsidian O. Allow two seconds per operation.

| Left slot and catalyst | Result |
| --- | --- |
| Netherite sword alone | Choose from 82 ordinary weapon designs. Appearance changes preserve the sword’s name, enchantments, damage and stats. |
| Eligible weapon + Darkness | Choose Nocturne, Calamity Blade or Revenant’s Gravecleaver. |
| Eligible weapon + Pure Light | Choose Solstice, Valhakyra or Zenith. Conversion preserves safe enchantments, name and proportional durability. |
| Converted weapon + Animated Artifact Star | Bind aimed lightning of its alignment. Each shot checks energy, sight and target. No ordinary cooldown. |
| Runestone or school catalyst | Add 25/75/225/675 XP by runestone tier or 35–175 from other catalysts. Maximum level 30. Lightning caps at 120 damage to players and 1,200 to mobs. |

Mythic weapons, crystals and previously converted items cannot become new bases. Find runestones in trial chambers, books in stronghold corridors, relics in desert wells, food in village homes and Wisdom Fruit in memory caches.

### Living blocks

Combine the matching crystal, obsidian and a diamond for Darkness or Pure Light. Active blocks spread to nearby ground and resist mining. Decorative dormant blocks in the realms are inert. Darkness favours cover, restores 24 energy per second to its own and gives outsiders Wither III within eight blocks. Pure Light favours open sky, regenerates ordinary life and burns infected beings. Cut off branches to make them recede. Opposing fronts clash within a bounded area.

Craft an **Amethyst Ward** with `ARA / RBR / ARA` using shards A, redstone R and an amethyst block B. Power it with redstone. Place solid amethyst blocks two blocks north, south, east and west to crystallise nearby living forces within six blocks.

### Relics and provisions

| Carry or use | Effect |
| --- | --- |
| Diamond or emerald rings | Warding grants Resistance II or Verdancy grants Regeneration I at half health or below. |
| Amulets or copper rings | Channeling restores two energy/s while using an item. Recovery gives one or two/s below 25% energy. Only the strongest in each school counts, up to six passive energy/s. |
| Soulstones and Soul Matrix | Store energy and automatically cover a shortfall on cast. |
| Ritual Dagger | Trade four real health for 80 energy above the survival floor shown in the tooltip. |
| Philosopher’s Stone | Spend 30 energy to transmute stone or cobble to iron ore, deepslate variants to deep ore, netherrack to quartz or end stone to amethyst. |
| Lodestone and Miniportal | Use a Lodestone relic on a block to bind the adjacent space. Use the Miniportal in the air to return to your first bound inventory anchor with nearby travellers in the same dimension. A blocked landing cancels the caster’s trip without spending a charge. Passengers without safe footing at their own offset stay behind. Drop a spent device onto an amethyst shard for two trips or use the [return bench](docs/quality/two-schools.md#the-return-bench) for ten. |
| Flute | Recall, heal and rebind nearby guardians. |
| Empyrean Jewel | Pay 40 extra energy to override consent-gated forced movement, locator viewing, Dreamwalking or possession. Protection and safe zones still apply. The target gets a chat warning and operators receive an audit record. Group travel needs no jewel. |
| Malignember | Save 20% energy on destructive actions named in the tooltip. Minimum cost one. |
| Stars, dusts, salts, fossils, jewels, stones, vessels and pages | Crucible catalysts, archaeology and lore. Ask Shadow about an item. |

**Hearts** · Only the highest carried tier supplies a passive.

| Tier | Passive | Eat |
| --- | --- | --- |
| I · Living | Regeneration I | Villagers drop one. Darkness gains golden apple benefits. Others get nausea and hunger. |
| II · Ghoul | +1 energy/s | Darkness heals six health and gains 30 energy. |
| III · Wildwood | Regeneration II | Light heals 12 health. |
| IV · Clockwork | Absorption I | Either side gains Absorption II for one minute. |
| V · Bloodstone | Resistance I | Darkness gains a five-minute ward. |

**68 provisions** · Raw staples usually restore four hunger and cooked ones six. Ten variants cook or smoke. Darkness extracts more from tagged raw or foul food and suffers Hunger from tagged cooked food. Untagged foods stay neutral.

## Commands

### Player commands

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
/powers bellwake [1–10|read|journey]
/powers bellwake <orrery|registry|ferry> <1|2>
/powers rite [key]
/powers rite release <key>
/powers rite near|far|crush|rend
```

### Operator commands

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
/powers ruin preview|cancel
/powers horizon list
/powers horizon clear <id>
```

Travel places the operator at the dimension entry without leaving a body. Recovery frees a stuck player. Diagnose shows active sessions, terrain work, policy sources, budgets, cooldown state and your last 32 energy transactions. Export saves aggregate counts to `powers/diagnostics/latest.json` under the world folder. A Fabric permissions provider can assign `powers.command.<operation>` individually.

### Quick test setup

Use a disposable save. These commands unlock both paths temporarily, give your player Darkness and supply both weapons, three crystals and a grimoire.

```text
/powers testing on
/tag @s add darkness
/give @s powers:lycanbane
/give @s powers:heavenly_partisan
/give @s powers:dark_crystal
/give @s powers:light_crystal
/give @s powers:indigo_crystal
/give @s powers:imported_book_grimoire_celestial
/powers assign @s lightning_strike 0
/powers testing arena spawn
```

**Testing** grants effective rank 10, all nodes and either weapon, waiving energy, cooldown and realm rank checks. Shadow still needs actual Darkness. Amethyst, player consent, permissions, targets, channels, each separate lightning strike, exclusive sessions, protection and landing checks still apply. `off`, `reset` or disconnect restores earned access. Tags, discoveries, items, damage and terrain edits remain.

<details>
<summary>Test controls, profiling and fault injection</summary>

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
/powers testing actor spawn profile 10,darkness,false,true,false,fireball
/powers testing vfx locator-entity|advancement-dark
/powers testing fx-capture <4–4096>
/powers testing soak ready
/powers testing soak verify|seed|status|rollover <cycle>
```

`energy on` disables costs and `cooldowns on` disables recovery. Neither alone unlocks ranks. Actor settings are rank, alignment, consent, armour, mobility and ability. The arena spawns three actors, a zombie, iron golem, Hollowed and Radiant Sentinel. Packet faults affect POWERS play payloads only.

</details>

## Server settings

Edit `config/powers.json` (`schemaVersion` 4) on the host. Run `/powers reload`. Back up the world before enabling destructive effects. **Heavenfall has separate terrain and container settings.**

| Key | Default | Meaning |
| --- | ---: | --- |
| `allowTerrainDamage` | `true` | Ordinary authored magic may alter allowed terrain. |
| `allowBlockEntityDamage` | `false` | Ordinary magic may affect block entities. |
| `allowSelfReroll` | `false` | Non-operators may reroll their own innate loadout. |
| `hostileForcedMovement` | `false` | Hostile player displacement without consent. |
| `requireTeleportConsent` | `true` | Hostile forced-movement consent gate. Authored group-travel routes ignore it. |
| `requireLocatorConsent` | `true` | Player remote-view/locator consent gate. |
| `requireCompanionConsent` | `true` | Save-compatible legacy companion-consent policy. Bounded group travel is automatic. |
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
| `rankPrefixesEnabled` | `true` | Show rank prefixes. |
| `terrainScars` | `0` / `128` | `minimumTier` and `maxBlocksPerCast` for destructive innate scars. |
| `livingForces` | Enabled | Two spread attempts, aura 8, Wither amplifier 2, 24 energy/s, clash radius 48, 4,096 checks/tick. |
| `policyOverrides` | Empty | Apply each override by exact save name in `worlds`, then dimension ID in `dimensions`. Limit 128 each. Safe zones and external claim denials take priority. |
| `dialogueProvider` | Disabled | Optional speech endpoint. Four concurrent requests, 2.5 s timeout and 30 s owner cooldown. |

For external dialogue, set `enabled`, `model` and `endpoint`. Hosted HTTPS requires a credential in the `POWERS_DIALOGUE_API_KEY` environment variable by default. Loopback HTTP can run without one, e.g. `http://127.0.0.1:11434/v1/chat/completions`. Review the [information sent to a provider](docs/security/shadow-remote-dialogue-threat-model.md) first. Generated prose has no command authority.

## Development and verification

Use Java 25 and Python 3.11+. Run from the repository root.

| Task | Command |
| --- | --- |
| Check tools, then build, run unit tests and audit assets | `./test.sh doctor` then `./test.sh check` |
| Launch locally | `./test.sh client` or `./test.sh server` |
| Isolated server cases | `./test.sh gametest --list` then `./test.sh gametest --test-id ID` or `./test.sh gametest` |
| Check shared state | `./test.sh gametest-shared` |
| Generate ordered pairs | `./gradlew orderedInteractions` |
| Load and repeated restart tests | `./test.sh soak` and `./test.sh restart-soak` |
| Shadow’s visible targets, recall, amethyst and follow-up questions | `python3 -B scripts/shadow_hunt_replay.py` |
| Two Survival clients checking both 30-strike conversions | `python3 -B scripts/conversion_replay.py` |
| Two graphical clients and a dedicated server | `python3 -B scripts/continuous_party.py --name party01` |

Keep port 25565 free and use a fresh name per campaign. The two operators share one disposable world with costs and cooldowns disabled. Add `--short` for a smoke test. Check `build/continuous/party01/campaign` for observed activations. A successful cast alone cannot prove damage, camera, audio or cleanup. Use the [manual acceptance checklist](docs/verification/manual-acceptance-checklist.md) alongside the automated suites.

**Build the host edition** · Run `./gradlew jar`, then `python3 scripts/package_shadow.py build/libs/powers-1.0.9.jar`. The packager downloads and verifies the pinned runtime and model. Append `--compact` to build the portable version. For an offline cache pass `--cache DIRECTORY` with `llama.jar` and `shadow.gguf` in `qwen3-4b/` for standard or directly in the cache for compact. Verify with `python3 scripts/verify_shadow_host.py build/libs/powers-1.0.9-shadow.jar`.

**Extensions** · Use the [versioned API](docs/development/integration-api-v1.md) for integrations. Datapacks can extend weapon bases via `#powers:arcane_crucible_base_weapons` and define food affinities, recipes, blueprints, knowledge and [action rules](docs/development/action-registry-reload.md). The [platform compatibility notes](docs/development/platform-compatibility.md) cover the older 26.2 matrix. Check 26.4.1 builds separately, especially Inventory Extended.

## Reference tables

- [Field guide](docs/gameplay/field-guide.md) · [Innate scaling](docs/gameplay/innate-levels.md) · [Every rank node](docs/gameplay/rank-catalogue.md) · [Every item](docs/gameplay/item-catalogue.md)
- [Shadow’s advice](docs/gameplay/shadow-advice.md) · [Knowledge coverage](docs/gameplay/knowledge-coverage.md) · [System catalogue](docs/interactions/system-catalogue.md)
- [65 canonical actions](docs/interactions/action-catalogue.md) · [2,145 unique pairs](docs/interactions/interaction-matrix.csv) · [Lifecycle cases](docs/interactions/lifecycle-matrix.csv) · [Changelog](CHANGELOG.md)

The pair table counts each combination once, including self-pairs. Testing both orders yields 4,225 cases. These describe the collision rules for registered actions. Follow-up moves, environmental effects and the Astrolabe also need direct gameplay checks.

### Credits and licence

[Rainbow Quest](https://www.youtube.com/watch?v=i_P8IV3_SVY) and [Steve Legends](https://www.youtube.com/watch?v=nKu7ZjKz10Q) inspired the conflict over the crystals. [Hand of God by ONIKOOX](https://www.curseforge.com/minecraft/mc-mods/hand-of-god) inspired several rites. [Sound of Fear](https://www.curseforge.com/minecraft/mc-mods/sound-of-fear-horror-sounds) and [Haunted Sounds](https://www.curseforge.com/minecraft/mc-mods/haunted-sounds) inspired the realm ambience.

Bundled runtime and model licences are in `src/shadowWorker/licenses`. Source code is available under the [MIT Licence](LICENSE). The [adapted community maps and author credits](src/main/resources/monuments/CREDITS.md) are distributed separately within the JAR under [CC BY-SA 4.0](src/main/resources/monuments/LICENSE.md).

### Combat compatibility and stress tests

See [Borrowed Light](docs/quality/borrowed-light.md) for the clock and Yellow camp, [Beacon Coast](docs/quality/beacon-coast.md) for the island rescue, [Ash Meadow](docs/quality/ash-meadow.md) for the crossing and Second Breath, [The Last Bell](docs/quality/last-bell.md) for Sunspire, the orchard path and Orange’s field shelter, [the Red Meridian](docs/quality/red-meridian.md) for Emberwatch, the Hub vault and the king in exile, [the White Reach](docs/quality/white-reach.md) for the library and Sunspire’s hidden court, [Roll Call](docs/quality/roll-call.md) for the Hub, Yellow camp and lockup, [The Second Pulse](docs/quality/second-pulse.md) for the treasury and mine, [Two stones](docs/quality/two-stones.md) for the crystal chambers, [Crossing](docs/quality/crossing.md) for the harbour, [Crown](docs/quality/crown.md) for the kingdom tour, [Afterlight](docs/quality/afterlight.md) for episode references, [projectile and control tags](docs/quality/projectile-control.md) for integration settings and [Boss Rifts](docs/quality/boss-rifts.md) for the dedicated server limitation.

The [external combat profile](docs/quality/external-combat.md) covers six optional mods. Run those checks in a disposable development world. The [kingdom and combat test notes](docs/quality/guildhall.md) include the ordered cast sweep, load profiles and coverage limits.
