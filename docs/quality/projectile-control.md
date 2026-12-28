# Modpack control rules

Server packs can extend the [bundled entity type tags](../../src/main/resources/data/powers/tags/entity_type). Use the singular folder name `entity_type`. Reload the pack before testing.

| Tag | Effect |
| --- | --- |
| `powers:projectile_control_immune` | POWERS leaves the projectile's movement, ownership and lifetime to its own mod. Useful for grappling hooks, returning weapons and projectiles carrying passengers. Damage can still be blocked. |
| `powers:control_immune` | Reject hostile control effects that use the resistance rules. Use for immovable targets and display entities. |
| `powers:control_resisted` | Apply the boss response. Telekinesis gives a single 30% impulse instead of a sustained hold. Includes Fabric's `c:bosses`, Icebound's Iceologer, Icy Foes' Frost Emperor and Mutant Monsters' mutants when present. |

To exclude an optional grappling hook, add `data/powers/tags/entity_type/projectile_control_immune.json` to a server data pack. Substitute the mod's registered entity ID.

```json
{
  "replace": false,
  "values": [
    { "id": "example:grappling_hook", "required": false }
  ]
}
```

Use `replace: false` to retain pearls, fishing bobbers, tridents, experience bottles and fireworks. For a single training dummy, the command tag `powers.control_immune` also works. Explicit reflection takes precedence over immunity, and immunity over resistance.

## Check a new integration

1. Fire the utility shot and a hostile arrow into an active Telekinesis catch. The utility shot should continue normally. The arrow should stop.
2. Cast a Kinetic Ward across the suspended arrow. Only the holder should be able to release it. Verify that a mob arrow stays uncollectible after a return.
3. Try a stationary dummy, a conventional boss and an ordinary hostile mob. Check for no movement, a brief push and sustained steering respectively. A mob that disables pushing cannot be steered.
4. Repeat after removing the optional mod. The pack should still load.

The built-in [Telekinesis GameTests](../../src/gametest/java/com/powers/gametest/TelekinesisGameTests.java) exercise the default tags, pickup rules and ownership handoff. Follow the [external combat guide](external-combat.md) for the pinned optional mods.
