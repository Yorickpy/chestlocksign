# Chest SignLock

Chest SignLock is a server-authoritative Fabric mod for Minecraft 26.4. It lets players lock containers and doors with signs, using a familiar `[Private]` / `[More Users]` format.

Install it on the host only. It works on dedicated servers as well as singleplayer worlds shared through LAN or e4mc. Joining players do not need Chest SignLock or Fabric API on their own clients.

## Minecraft versions

| Minecraft | Development branch | Java | Available loader |
| --- | --- | --- | --- |
| 26.4.1 | [mc/26.4.1](https://github.com/Yorickpy/chestlocksign/tree/mc/26.4.1) | 25 | Fabric |
| 26.4 | [main](https://github.com/Yorickpy/chestlocksign/tree/main) | 25 | Fabric, Forge |
| 26.3 | [mc/26.3](https://github.com/Yorickpy/chestlocksign/tree/mc/26.3) | 25 | Fabric, Forge |
| 26.2 | [mc/26.2](https://github.com/Yorickpy/chestlocksign/tree/mc/26.2) | 25 | Fabric, Forge |
| 1.21.11 | [mc/1.21.11](https://github.com/Yorickpy/chestlocksign/tree/mc/1.21.11) | 21 | Fabric, Forge |

NeoForge is planned. Each branch has its own features and mod version.
Open [Build](https://github.com/Yorickpy/chestlocksign/actions/workflows/build.yml) and select the correct branch to download a development build.
See the [development guide](CONTRIBUTING.md) to start a port or backport a fix.

### Forge

Install the **Forge** JAR for this exact Minecraft version on the host. Use one loader per installation. The Forge build has no Fabric API dependency. It covers vanilla protections. Fabric-specific Servux and Universal Shops integrations are outside this port. Back up your world before changing loaders.

The Forge project is in [loaders/forge](loaders/forge). From that directory, run `.\gradlew.bat -PgameTests clean build runGameTestServer`. The suite covers sign placement and removal, UUID ownership, guests, save/load, double chests, doors, containers, explosions, pistons, hoppers and droppers. Test classes and test data are excluded from the release JAR.

## Features

- Lockable blocks: chests, trapped chests, barrels, shulker boxes, dispensers, droppers, furnaces, blast furnaces, smokers, lecterns, beacons and all doors.
- Right-click a lockable block with a sign while not sneaking to create a protection sign automatically.
- First sign uses `[Private]` plus the owner name. Extra signs use `[More Users]` for additional allowed players.
- Double chests and doors are protected as a single linked object.
- Player UUIDs are stored in sign data when possible, while player names remain visible and usable.
- Unauthorized players cannot open protected blocks, edit protected signs or break protected blocks.
- Operators can bypass player-facing protections.
- Explosions cannot destroy protected blocks or their attached signs.
- Hoppers, hopper minecarts and copper golems cannot access protected inventories unless an attached sign contains `[Redstone]`. Droppers also respect this setting when inserting items.
- Redstone cannot open protected doors unless an attached sign contains `[Redstone]`.
- Optional debug mode logs who opened a protected block, how many signs are attached and which users are authorized.
- Built-in French and English messages.

## Commands

- `/chestlocklang fr`: switch messages to French. OP only.
- `/chestlocklang en`: switch messages to English. OP only.
- `/chestlockdebug`: toggle debug logs. OP only.

## Messages

Messages are generated in the server config folder:

```text
config/ChestLockSign/messages.yml
config/ChestLockSign/messages/fr.yml
config/ChestLockSign/messages/en.yml
```

Normal chat messages use the orange `[Chest SignLock]` prefix. Debug lines use `[Debug Signlock]`.

## Support

For help, questions or bug reports, you can join the support Discord:

https://discord.gg/9uWSkXJUfc

The mod is planned to receive updates over time. I will try to update and maintain it as often as possible.

## Build

Requirements:

- Java 25

Build the mod:

```powershell
.\gradlew.bat build
```

The installable JAR is generated in `build/libs/` using the name and version from `gradle.properties`.

For the local server workflow used during development:

```powershell
.\build-and-install.bat "C:\path\to\server\mods"
```

That script builds the mod and copies the jar to the server's `mods` folder supplied as an argument.

## Project Structure

- `src/main/java/fr/yorick/localservermod/SimpleServerMod.java`: main mod logic.
- `src/main/java/fr/yorick/localservermod/mixin/`: mixins for explosions, hoppers, copper golems and doors.
- `src/main/resources/fabric.mod.json`: Fabric metadata.
- `src/main/resources/local_server_mod.mixins.json`: mixin configuration.
- `build.gradle`: Gradle/Fabric Loom build.
- `gradle.properties`: Minecraft, Loom, Loader, Fabric API and mod versions.

## Notes

The mod id is still `local_server_mod` to keep existing stored sign attachments compatible with current worlds. The config folder is `ChestLockSign` for easier server administration.

For singleplayer, LAN and e4mc, install the mod and Fabric API in the host's client instance. Protection logic runs on the integrated server and remains authoritative for every connected player.

## License

This project is licensed under the MIT License.

## Credits

Sign Lock is inspired by BlockLocker, the classic Minecraft sign-based protection plugin by Rutger Kok and contributors.

This project is an independent mod implementation and is not affiliated with or endorsed by BlockLocker.
