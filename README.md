# ReXmember (Remember-X)

Client-side Fabric mod for Minecraft 1.20.1. Remembers what's in the chests, trapped chests,
barrels and shulker boxes you open. Hover an item and press **Y** to highlight the nearest ones.

Requires Fabric API. JEI and EMI are optional.

## Build
Needs JDK 17 and Gradle 8.8. The wrapper isn't included, so generate it once:

    gradle wrapper --gradle-version 8.8
    ./gradlew build        # jar in build/libs/
    ./gradlew runClient

If `gradle wrapper` fails because your system Gradle is too new for Loom 1.7, copy `gradlew`,
`gradlew.bat` and `gradle/` from any Gradle 8.8 project.

## Config: `config/rexmember/config.json`
`persist`, `highlightSeconds`, `fadeSeconds`, `maxHighlights`, `color`, `pauseTimerInScreens`.
Memory files live in `config/rexmember/memory/`.

## Limitations
- Memory is a last-seen snapshot. Changes by other players or hoppers show on reopen.
- Matches by item type, ignoring NBT. Items inside stored shulker boxes aren't indexed.
- Proxy networks sharing one address and dimension names share memory.
- Random-port LAN worlds get new memory each session.
