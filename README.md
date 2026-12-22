# Moonlit Familiars

Bond with a tamed cat, wolf or horse to unlock a protective aura and stronger companion abilities.

[Download the Forge JAR](https://github.com/softlys/moonlit-familiars/releases/download/v1.1.0/moonlit_familiars-1.1.0.jar) · [Java source and tests](src/main/java/dev/softlys/moonlit_familiars/MoonlitFamiliars.java)

![Moonlit Familiars art](art/preview.png)

[Technical audit](docs/AUDIT.md) · [Design case](docs/CASE_STUDY.md) · [Test record](QA_REPORT.md) · [Release notes](CHANGELOG.md)

## What's new in 1.1

After training, travel at least 32 blocks from the training point with your companion in the same dimension. Stay within six blocks of the animal for the trail check. A chime signals an early end to the training cooldown. You still need a shard for the next rank.

## Play

Use **Minecraft Java 1.20.1**, **Forge 47.4.20** and Java 17. Copy the JAR into the mods directory of your Forge profile. For multiplayer install the same version on the server and clients. Try it in a new test world first. This mod runs independently and requires no other gameplay mods. Replace any previous version before launching.

Crouch and use an amethyst shard on your own tamed cat, wolf or horse. Each accepted shard adds a trust level, up to 10. Training has a one-minute cooldown per pet. The bond stays on the animal when it unloads. A visible particle pulse signals an active companion.

- Cat: clears Darkness and Nausea from the owner. At night, nearby undead targeting the owner are distracted and lose their current target. They may reacquire the owner.
- Wolf: grants Fire Resistance while fighting. At trust 5 the wolf also gains Strength I in combat.
- Horse: grants the ridden horse Speed and Jump Boost, both stronger at trust 5.

The owner must remain within six blocks, extended to ten at maximum trust. At rank 10 every familiar also grants its nearby owner Resistance I. Abilities refresh every two seconds. Use `/give @s amethyst_shard 10` to try the system. The horse uses vanilla ownership and the same riding controls.

## Build and verification

Install JDK 17 and Gradle 8.8. From the repository root run

```sh
gradle build
gradle runGameTestServer
```

The first build downloads Forge and the official mappings. The reobfuscated mod is in `build/libs/moonlit_familiars-1.1.0.jar`. The GameTest server uses the included 5 × 5 fixture. See the QA report for coverage and outstanding playtests.

## Art and sound

The preview above uses the shipped pixel artwork. The editable palette, layer coordinates and three-note score are in [art/source](art/source). The mod loads its finished resources from [src/main/resources](src/main/resources). See the [contribution guide](CONTRIBUTING.md) to regenerate them.
