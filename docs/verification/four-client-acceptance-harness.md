# Four-client acceptance harness

The QA harness is disabled in production and ordinary development launches. It activates only
when Fabric reports a development environment and both `powers.qa.role` and `powers.qa.server`
are explicitly supplied. An optional `powers.qa.script` points to a UTF-8 scenario file.

Each non-comment row is `connectedTick<TAB>operation<TAB>argument`. Supported operations are:

| Operation | Argument | Behaviour |
| --- | --- | --- |
| `command` | command without `/` | Sends the command through the real client connection. |
| `chat` | message | Sends signed-chat-compatible player dialogue. |
| `activate` | slot `0`–`2` | Sends the normal serverbound innate activation packet. |
| `select` | `slot option` | Sends the normal serverbound ability-option packet. |
| `use` | `main` | Uses the main-hand item through vanilla client interaction handling, or sends the same authenticated emergency return as right-click while controlling a remote vessel. |
| `attack` | visible entity name | Attacks the matching rendered living entity through vanilla client interaction handling. |
| `grimoire` | `book-key spell-index` | Sends the normal held-grimoire selection packet; a later `use` performs the cast. |
| `crystal` | mode index | Sends the normal held-Rainbow selector packet; a later `use` performs the crystal action. |
| `artifact` | `alignment action-key option` | Sends the normal server-validated combat-wheel commit packet. |
| `artifact_teleport` | `alignment action-key option x y z dimension` | Sends the exact server-validated artifact-coordinate payload used by the destination screen. |
| `teleport` | `slot x y z dimension` | Sends the same validated destination payload as the rendered Time Shift menu. |
| `look` | `yaw pitch` | Sets the real client's camera and published player rotation; yaw is `-180..180` and pitch is `-90..90`. |
| `key` | supported key name plus `on` or `off` | Replays held input; click-style vanilla keys such as `advancements` also enqueue the click consumed by Minecraft's client loop. |
| `respawn` | `now` | Sends the vanilla perform-respawn client packet. |
| `close` | `screen` | Closes the current rendered screen through its normal close callback. |
| `locator` | target or world query | Fills the rendered celestial-locator field and submits through that screen's server-issued nonce. |
| `screenshot` | safe evidence label | Captures the rendered client and records the label in its log. |

Rows must be ordered by tick. Invalid operations, slot ranges, control characters, oversized
arguments, and unsafe screenshot labels reject the script. All gameplay remains subject to the
ordinary server packet limits, permission checks, energy, cooldown, amethyst, confinement, and
protection policy. Four separate working directories keep the caster, ally, enemy, and observer
logs and screenshots isolated.

## Repeatable four-role campaign

Run `python3 -B scripts/four_client_campaign.py` from a fresh Java 25 checkout with
a graphical display and loopback port 25565 available. The runner replays the archived
Caster, Ally, Enemy and Observer scripts on an isolated local server. It checks
concurrent attendance, assigned abilities, each logged operation and connected tick,
screenshots, visible Shadow dialogue, cleanup diagnostics, disconnects and a flushed
shutdown. It refuses to overwrite an existing campaign runtime.

Inspect the images and logs in `build/four-client` for the actual gameplay outcomes.
Recorded inputs alone cannot prove that a cast landed, an effect was visible, or
a player respawned correctly. The summary leaves visual review pending.
