# Boss Rifts on Fabric 26.4.1

**Exclude [Boss Rifts 2.0.0](https://modrinth.com/mod/boss-rifts/version/kaO5jbRC) from the dedicated combat profile.** On 28 December 2026 the [Fabric release list](https://modrinth.com/mod/boss-rifts/versions?g=26.4.1&l=fabric) offered one build for Minecraft 26.4.1. [Boss Rifts](https://modrinth.com/mod/boss-rifts) requires installation on both sides of a multiplayer connection.

## Reproduction

Two disposable Minecraft 26.4.1 dedicated GameTest servers used Java 25, Fabric Loader 0.20.1 and Fabric API 0.170.0+26.4.1. Both used the unchanged Modrinth artifact `bossrifts-fabric-26.4.1-2.0.0.jar` after verifying its SHA-512.

| Server | Observed result |
| --- | --- |
| Boss Rifts with POWERS 1.0.9 and the [combat stack](external-combat.md) | Failed during Boss Rifts initialization. |
| Boss Rifts with only the Fabric runtime and API | Failed at the same location before tests started. |
| POWERS and the combat stack without Boss Rifts | All 13 combat tests passed. |

The error starts in `BossRifts.onInitialize`. Particle registration initializes the platform services, which try to construct `FabricClientHooksHelper`. That provider needs a class absent from the dedicated server.

```text
java.lang.NoClassDefFoundError: net/minecraft/client/resources/model/geometry/ItemQuads
    at io.github.jodlodi.bossrifts.platform.FabricClientHooksHelper.<init>(FabricClientHooksHelper.java:19)
```

## Integrated server

In a disposable singleplayer world with POWERS, a player held a Rift Pearl close to a Rift Aggregator. A player-attributed kill of a tagged Wither changed the held pearl's item data. The check required the same item type before and after the hit, a successful damage command and removal of the tagged Wither. This covers the kill hook only. The test did not attempt a return journey.

## Retest criteria

A replacement Fabric release must boot on the dedicated control before it enters the mixed profile. Keep loader constraints intact. Record the Modrinth version ID and checksum, then verify a matching client can join, link a Rift Pearl to a Rift Aggregator, charge the pearl by killing a tagged boss and return to that aggregator. Repeat while a POWERS ward is active.

Singleplayer has access to client classes. A successful integrated-server test cannot establish dedicated-server compatibility. Pearl state changes alone cannot establish a successful teleport.
