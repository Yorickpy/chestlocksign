# Developing Chest SignLock

## Choose a Minecraft version

Start from the [branch table](README.md#minecraft-versions). Each Minecraft version owns its Gradle wrapper, dependencies and loader projects. Keep Fabric at the repository root so existing builds continue to work.

For example, to start a NeoForge port for 26.3 in a separate working directory, run these commands from a clone of the repository.

```powershell
git fetch origin
git worktree add ../chestlocksign-26.3-neoforge -b port/26.3/neoforge origin/mc/26.3
cd ../chestlocksign-26.3-neoforge
```

Open the pull request against `mc/26.3`. Use `main` for 26.4. For a fix that applies to several versions, cherry-pick the relevant commit onto a topic branch for each target, resolve API differences and test each one independently. Keep changes to Gradle and mappings specific to each version.

## Build and download

Run `.\gradlew.bat clean build` from the loader project with the JDK listed in the branch table. The installable JAR appears in `build/libs/` next to any sources JAR.

GitHub Actions builds each enabled loader on branch pushes and pull requests. To run it manually, open [Actions → Build](https://github.com/Yorickpy/chestlocksign/actions/workflows/build.yml), choose **Run workflow**, then select the Minecraft branch. Download the corresponding artifact from the run summary. The filename includes the mod version, loader and Minecraft version, for example `chest-locksign-0.2.4-fabric-mc26.4.jar`. These are development builds. Publishing releases is a separate step.

## Add a loader

1. Check that the loader supports the target Minecraft version. Create a self-contained Gradle project such as `loaders/neoforge/` with its own wrapper, build files, metadata and source tree. Leave the root Fabric build independent.
2. Set `minecraft_version`, `mod_version` and `archives_base_name` in the project's `gradle.properties`. Match the root Minecraft version. The build must produce `build/libs/<archives_base_name>-<mod_version>.jar`.
3. Once the project builds, add its build step and append a row under `jobs.build.strategy.matrix.include` in [build.yml](.github/workflows/build.yml). For example, a NeoForge project using Java 25 would add the following row.

   ```yaml
   - loader: neoforge
     project: loaders/neoforge
     java: 25
   ```

4. Verify that every enabled loader builds. Test the JAR in a disposable world with an owner, an allowed player and a stranger. Check sign editing, double chests, hoppers, doors and persistence after restart. Update the branch table when support is ready.

## Add a Minecraft version

When moving `main` to a new Minecraft version, first preserve its previous tip as `mc/<old-version>`. Update the target dependencies, wrapper, Java matrix and README together. Enable only the loaders that build for the new version. Keep the mod ID and saved sign data compatible with existing worlds.
