# The two Heralds

The people of Bellwake agreed on the length of a stride. They disagreed on what to do when a king raised his hand. The Regent taught his guard to meet his eyes. The Witness made them turn their backs. Both lessons survived in the stones.

Enter either force realm with its crystal. From the landing at **8, 65, 8**, walk 14 blocks east and 24 north to **22, 65, −16**. The open end of each court faces south. Set the difficulty to Normal. Bring an opponent of the Herald’s alignment for a fight.

| Darkness | Light |
| --- | --- |
| ![The Veiled Regent before the split gate](herald-courts/darkwalk.jpg) | ![The Aureate Witness in the sun arch](herald-courts/lightwalk.jpg) |
| Face the Regent with the **Orange Crystal**. Hold it in either hand. | Turn away from the Witness with the **Dark Crystal** in either hand. |
| Cleanse Darkness to avoid the pull after a hit. | Clear Glowing to avoid the shove after a hit. |

## Read the floor

![Four pieces of cover around the court in Light](herald-courts/pale.jpg)

Stand on the centre stone and look along the lane. The two rows of carved stone are three blocks to either side. When the ground locks, get across either row within a second. If you started away from the centre, measure **more than two blocks from where you were marked**. The boss checks your position when the beam fires.

| Split gate | Sun arch |
| --- | --- |
| ![Glass over recessed lights in Darkness](herald-courts/edge.jpg) | ![Teal compass and gold distance markers in Light](herald-courts/sun.jpg) |

Try the same attack from behind one of the four stone ribs. Step out to draw the beam, then break sight before it fires. With a clear view, try the crystal instead. A successful catch puts your stone on cooldown for ten seconds. Staying behind cover saves the charge.

## Test with a friend

1. Approach together in Survival. Stay within seven blocks of the Herald during the first phase. Opponents should both see Slowness and the court’s mark. Allies should receive neither from the pulse.
2. Split up. Stay close to the Herald while your friend retreats. The mark should clear on the retreating player after the last pulse expires. Swap places.
3. Bring the Herald below two thirds and then one third of its health. Leave more room each time. The pulse reaches nine and then eleven blocks. All four exits stay open.

![A guardian on the far side of the compass](herald-courts/lightside.jpg)

## Older worlds

Some older worlds showed a boss bar above an empty plain. Minecraft placed the Herald on bedrock at Y −63 beneath the force blocks. On entering a loaded court, the mod can bring that Herald back to the surface with its health intact. Already generated chunks keep their blocks. Use a fresh world to see all the stonework.

| Darkness before the repair | Light before the repair |
| --- | --- |
| ![Empty Dark court](herald-courts/dark.jpg) | ![Empty Light court](herald-courts/light.jpg) |

With cheats, visit the south entrances and check the coordinates of each loaded Herald.

```mcfunction
/execute in powers:dark_realm run tp @s 22.5 65 0.5 180 0
/execute in powers:dark_realm as @e[type=powers:dark_herald] run data get entity @s Pos
/execute in powers:light_realm run tp @s 22.5 65 0.5 180 0
/execute in powers:light_realm as @e[type=powers:light_herald] run data get entity @s Pos
```

[Boss phases, rewards and counters](../../README.md#the-two-heralds)
