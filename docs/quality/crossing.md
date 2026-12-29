# Crossing · The Rainbow Hub

| Walk east from Heartway | Arrive under the Last Ferry |
| --- | --- |
| ![Heartway’s amber launch and two stairs beside the reading garden](crossing/launch.jpg) | ![Arrivals spread out around the golden beam on a solid platform](crossing/deck.jpg) |
| **From the white road** | **From the centre, looking up toward Red** |
| ![Looking north from the foot of the stairs](crossing/stair.jpg) | ![The twelve hour markers seen from the landing](crossing/clock.jpg) |
| **North** | **Southeast** |
| ![Red between Violet and Orange](crossing/north.jpg) | ![Green between Yellow and the white home road](crossing/green.jpg) |
| **From above** | **The way back** |
| ![Eight stripes lead out to the portal ring](crossing/compass.jpg) | ![Looking south along the road home at night](crossing/dusk.jpg) |

These are Minecraft client captures on a local dedicated server, using a fresh Middleworld. The test client had screen effects turned down to zero and used the local Seven Kingdoms skin pack.

## Follow one crossing

1. In Middleworld, travel south from Heartway to Z 52. Turn east. Stand on the orange launch stone at X 22, Z 52. Stepping beside the stone leaves you in the garden. If you step off the platform during the flash, move clear before trying again.
2. The golden beam receives you at X 8, Y 68, Z −3064. When several people arrive together, each needs safe footing and space to stand. A completely blocked deck stops a crossing. Break the lodestone and the beam disappears.
3. Face north. Above Red, look up about 67° through the open roof. The pilot’s watch reads ten past ten. It is a fixed relief. The hand and the markers are visible from the middle tile. A step south puts the beam between you and the clock.
4. Walk down any road. A brush on the copper plate reveals the seat of that kingdom and a way to counter the First Vessel. For example, take Green to Elderbough. Step off its arrival apron before returning. You should come back facing Green. From the landing, the white road takes you south to the Heartway portal.
5. With a second player at a capital, let a monster hit a guard at their post. The Hub hears a bell towards that gate. A flash marks the arch if its chunk is loaded. Read both coordinates in the call. One points to the portal, the other to the reporting post. Players who arrive later can hear active calls. A second kingdom can call while the first is still fighting.
6. At the Hub, ask Shadow **Who needs our help?** Check the named gates and posts. After twenty seconds without another hit, check again. He can also select the Hub while you hold Indigo or Rainbow set to Middleworld.

For a direct visit use `/execute in powers:middleworld run tp @s 8.5 68 -3063.5 180 -6`. [Waystep](../gameplay/waystep.md) includes the launch viewpoint and controls. Previously explored terrain stays intact. [Crown](crown.md) shows the older courtyard and the seven kingdom interiors.

## What the source material changed

| Evidence | Design decision |
| --- | --- |
| [Episode 5, the garden steps and beam](https://www.youtube.com/watch?v=lvtAt6hb4mQ&t=325s) | The garden is the departure point. The centre of the Hub is where people arrive. Moving through the light matters more than carrying a menu item. |
| [Episode 108, the clock and central court](https://www.youtube.com/watch?v=ze7IucRgVLE&t=828s) and [episode 121, from a neighbouring gate](https://www.youtube.com/watch?v=ltoWEqLZNOI&t=175s) | Broad stone steps, flowers, open sides, a pale eave and a bright vertical line make the landing easy to pick out. The suspended pilot’s watch and its time belong to the mod. |
| [Episode 110, people regrouping](https://www.youtube.com/watch?v=ub8qFvv-tFQ&t=715s) and [episode 124, defending the centre](https://www.youtube.com/watch?v=LUqyxfEh7m0&t=258s) | Nine by nine clear tiles, with routes to every gate. A party can rendezvous without stacking or immediately triggering a second trip. |
| [Episode 15, warning at Yellow](https://www.youtube.com/watch?v=PscGuqF_XUo&t=154s), [65, the warnings subside](https://www.youtube.com/watch?v=7K5TFL6DXLA&t=1051s) and [108, two simultaneous calls](https://www.youtube.com/watch?v=ze7IucRgVLE&t=889s) | Calls follow real attacks, time out separately and leave the other routes usable. All gates remain available, even when quiet. |
| [Episode 124, the bunker](https://www.youtube.com/watch?v=LUqyxfEh7m0&t=517s) and [136, the overgrown Hub](https://www.youtube.com/watch?v=vrp7_Wq9moE&t=625s) | The underground refuge, decoy and overgrowth belong to later states of the Hub. The playtest uses the working arrival court. |
| [Episode 238, the original Hub revisited](https://www.youtube.com/watch?v=GDjk1XeeJA8&t=382s) | The damaged paving and empty arches belong to a later visit. New worlds start with an intact court. |
| [Episode 151, rescuing the infected](https://www.youtube.com/watch?v=v-fjd_BO-eM&t=784s) | Life Bloom gives a rescuer a chance to break an unfinished Darkness Infusion. A completed infection still needs the existing purification rite. |

The stonework, ferry, skylight, signal rules and power interactions are original to this mod. The [series notes](series-notes.md) separate caption evidence from future ideas. The [research index](series-index.csv) lists the available evidence for each playlist entry.

## What was tested

The client tour used Minecraft Java 26.4.1. A second launch with WorldEdit loaded checked the packaged save, including clear air at the player’s feet and the lodestone under the starting position. The captures show terrain and sightlines. They do not demonstrate audio.

The [kingdoms workflow](../../.github/workflows/kingdoms.yml) selects 14 dedicated server checks. These cover travel and interrupted crossings, landing space for simultaneous parties, the eight outbound arches and seven returns, help calls and the truce, Life Bloom, throne records, the First Vessel’s gift and Shadow’s hunt. The three-player launch case also checks the neighbouring tile, stepping off during a crossing, the white gate while travel is pending, a missing crystal and a request to Shadow.

The wider checks ran 2,385 Java tests and 293 Python tests. The [interaction matrix](../interactions/interaction-matrix.csv) covered 4,225 ordered pairs across 6,793,800 resolver contexts. Those checks evaluate the rules for combining powers. They do not simulate every fight in a live world.
