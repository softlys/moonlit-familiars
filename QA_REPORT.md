# Moonlit Familiars verification record

Version 1.1.0 targets Minecraft Java 1.20.1, Forge 47.4.20, Java 17 and Gradle 8.8. The automated checks use a disposable GameTest world.

| Check | Result |
| --- | --- |
| Java compilation against the mapped Forge classpath | Passed |
| Gradle build | Passed |
| Forge GameTest server | 3 of 3 required tests passed |
| Resource validation | Passed JSON parsing, badge size, sound registration metadata, subtitle and Vorbis decode |
| JAR contents | Passed ZIP integrity, version and byte comparison of all packaged assets |
| Client rendering, audio playback and survival balance | Unverified |
| Live multiplayer, persistence after restart and external mod combinations | Unverified |

## Automated scenarios

- `ownerAndCooldown`
- `catAura`
- `trailBoundaries`

Reproduce with `gradle build`, `gradle runGameTestServer` and `python tests/check_assets.py`. See [CONTRIBUTING.md](CONTRIBUTING.md) for the optional asset tools. These checks cover selected events and rule boundaries. They do not measure server throughput or validate a full playthrough.

## Manual test still required

Ride a trained horse out of the training area. Try to train it immediately with a second account, then retry with the owner. Check one trail reward per rank and no further payment at maximum rank.

Use a fresh world and record the actual client, server and mod versions. Repeat after reconnecting, and preserve a private backup before testing a save migration.
