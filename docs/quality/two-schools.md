# Two schools

Bring a bow, arrows and paper. Both schools are in Middleworld. Use fresh chunks to see the new rooms. Already visited buildings keep their original blocks.

## Union City

[Enter through the south gate](union-city.md#the-watch). West of the council, the yellow ladder rises out of a pool. The four tents around it serve different trades.

![The training tower and pool at dusk](two-schools/late.jpg)

| Yellow · command | Green · infirmary |
| --- | --- |
| ![Runner leading to the map table](two-schools/table.jpg) | ![Two cots and the medicine counter](two-schools/beds.jpg) |
| Bring your signed paper to the map table at **−2370, 85, 2068**. Leave by the yellow runner to start the tower drill. | The brewing stand is beside the wash basin. The cots cannot set a spawn or skip the night in Middleworld. |
| **Cyan · forge** | **The herb bed** |
| ![Forge and water trough](two-schools/supply.jpg) | ![Flowers between the pool and the cots](two-schools/herb.jpg) |
| The blast furnace faces the aisle. Bring fuel and ore. The anvil is by the opening. | Follow the edge of the pool north to reach the firing line. |

### Red · archery

![The bowyer’s short range](two-schools/arrows.jpg)

Start with the target above the bowyer’s counter. Walk west to the hay wall and face north. The three copper markers are at X **−2397**, **−2392** and **−2387**, Z **2049**. The centre target is one block higher. Hit each white square in turn. Its lamp should light briefly, then go dark. Two archers can light different lanes together. There is no quest requirement.

![The three lanes](two-schools/range.jpg)

## Emberwatch

Take the Red gate from the Rainbow Hub. Follow the north road and turn east at Z **−4510**. Enter the Signal School at **61, 86, −4528**. Climb the west stairs three storeys to the white floor.

![Relay tower from the south](two-schools/ext.jpg)

Face north at **63, 111, −4534**. The three levers operate separate pairs of lamps. Try the middle one, walk around the right end of the bench and check the second lamp. Flip it back before leaving.

| Front | Rear |
| --- | --- |
| ![Three switches with the middle one on](two-schools/south.jpg) | ![The second lamp behind the switch](two-schools/wiring.jpg) |

### Signal Meadow

Before the school had a tower, two students ran a wire through the poppies. One kept moving the lamps farther apart. The other put a note block behind each one so they could test the line in fog.

Walk round the east end of the library and follow the worn path to **86, 87, −4547**. Face west, towards the oak. Flip the lever and watch the light travel towards the tree. The last lamp should come on in just under a second at normal tick speed.

| From the library path | Looking west from the bank |
| --- | --- |
| ![The oak beyond the lever](two-schools/meadow-path.jpg) | ![Three lit lamps and three note blocks](two-schools/meadow-glow.jpg) |

With a friend, take turns at the lever and on the bank. The first student clicks the middle repeater once to shorten its delay. The second listens for the first two knocks in quick succession. Click the same repeater three more times to restore the longer pause. Switch off and wait for all three lamps to go dark before trying again. The original delays, starting at the lever, are **1, 4, 4**. Leave the tops of the note blocks clear.

Ask Shadow “Where is the Signal Meadow?” or, beside the lever, “Why is it silent?”

### Containment test

![The red path to the glass chamber](two-schools/angle.jpg)

The dark red floor line leads to a pressure plate at **66, 111, −4530**. Warn other players before using it. Living mobs can trigger the plate too. If the lamps stay on, check behind the glass and lead any animal off the plate. Middleworld protects it from damage.

1. Start on the west stairs at **56, 111, −4533** with no amethyst in your inventory. Leave testing mode off. Have a second player wait here.
2. Approach the glass. The unpowered ward already suppresses powers within six blocks along each axis. The stairs are outside that area.
3. Walk east onto the black plate. Check the lamps beside your feet. The active ward reaches the stairs at the default radius of 20 blocks. Both players should lose access to powers.
4. Walk out through the same opening and return to the west stairs. Leave the plate empty. Allow a few seconds for the lamps and Amethyst Poisoning to clear. Check both players again.

For a multiplayer check, repeat step 3 and disconnect while standing on the plate. The player on the stairs should recover once the plate rises. Rejoining on the plate can activate it again.

For a direct visit with cheats enabled, use either command.

```mcfunction
/execute in powers:middleworld run tp @s -2391.5 85 2095.5 180 -3
/execute in powers:middleworld run tp @s 56.5 111 -4532.5 -90 0
```
