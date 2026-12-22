# Moonlit Familiars

**Companion training** · Independent portfolio project · [Repository](https://github.com/softlys/moonlit-familiars)

Bond with a tamed cat, wolf or horse to unlock a protective aura and stronger companion abilities.

![Asset preview](../art/preview.png)

*Preview of the mod artwork. A gameplay capture is still pending.*

## Role and design

Project scope covers gameplay design, server-side implementation, resource production and regression testing. This is a personal project with no employment or production deployment claim.

After training, travel at least 32 blocks from the training point with your companion in the same dimension. Stay within six blocks of the animal for the trail check. A chime signals an early end to the training cooldown. You still need a shard for the next rank.

## Engineering decision

Waiting between feeds was the only progression path. The trail check records the training location and dimension, measures displacement and grants one early refresh per accepted shard. The distance is straight-line displacement, so circling the same spot does not help.

The implementation targets Minecraft Java 1.20.1 with Java 17, Forge 47.4.20, Gradle 8.8 and the GameTest framework. See [the implementation and tests](../src/main/java/dev/softlys/moonlit_familiars/MoonlitFamiliars.java) for the exact rules.

## Evidence

The Forge GameTest server passed all three required tests. See [QA_REPORT.md](../QA_REPORT.md) for what was checked, and [the audit](AUDIT.md) for constraints and follow-up work.
