DEXILCS  (Fabric, Minecraft 1.21.11, client-only)

FEATURES
- Counts a crate ONLY when a server message says:
    "Dexitryy just found a loot crate! There are N remaining."
  (name must match the 'Name to track' box in the K menu; defaults to your own Minecraft name)
- Press K for the penguin menu: -10 / -1 / +1 / +10 and a box to type your own number.
- /lootcratestotal prints the same total.
- Saved in .minecraft/config/dexilcs.json  (change "username" there if needed)

BUILD
1. Install JDK 21 and Gradle 9.x (or use IntelliJ).
2. In this folder run once:   gradle wrapper --gradle-version 9.2.1
3. Then:                      ./gradlew build        (Windows: gradlew.bat build)
4. Your jar is in build/libs/  -> use  DexiLCS-1.0.0.jar  (NOT the -sources one)

If Gradle says a version does not exist, open gradle.properties and copy the current
1.21.11 numbers from https://fabricmc.net/develop

CUSTOM ICON
Replace src/main/resources/assets/dexilcs/icon.png with your own square PNG (128x128) and rebuild.
