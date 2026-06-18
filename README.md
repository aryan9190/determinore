# DeterminOre

**DeterminOre** is a lightweight, purely client-side Fabric mod for Minecraft 1.21.11 that reveals the locations of hidden ores around you without using any server-side dependencies, network pings, or traditional "X-Ray" block scanning. 

Instead of searching loaded chunks, **DeterminOre** relies purely on math! By feeding the world seed into the vanilla Minecraft terrain generation algorithm, DeterminOre locally computes and predicts exactly where ores (like Diamonds, Ancient Debris, Iron, Gold, and more) will generate, allowing it to render precise, colored 3D markers straight through terrain.

## ✨ Features
- **100% Client-Side:** No server plugin or mod required. As long as you know the world seed, the mod can predict ores in your singleplayer world or any server where the seed is known.
- **Zero Server Pings:** Uses deterministic prediction rather than checking blocks on the server, making it extremely lightweight and un-detectable by anti-xray plugins (because it doesn't query the server for blocks at all!).
- **Customizable Overlay:** Hit **`G`** to toggle the 3D colored markers on or off. Hit **`O`** to bring up the interactive GUI to select exactly which ores you want to search for.
- **Mined Block Tracking:** Hit **`R`** to reload/refresh the data if you suspect you've already mined out an area. The mod will remember where you break blocks and stop tracking ores that have already been collected.
- **Nether & Overworld Support:** Perfectly pinpoints Ancient Debris in the Nether, as well as all your standard valuable ores in the Overworld.

## ⚙️ How it Works
When you load into the world, DeterminOre hooks into your `WorldRenderEvents` and intercepts the world seed. Using the exact same `ChunkRandom` mathematical distribution as the Minecraft 1.21.11 engine, it runs a localized, headless placement calculation for the chunks in your render distance, mathematically plotting every ore without actually generating the chunk itself. 

## 🛠 Requirements
- **Minecraft:** 1.21.11
- **Mod Loader:** Fabric
- **Dependencies:** Fabric API

## 📝 Usage
1. Make sure you are in a world where you either have access to the `/seed` command, or the seed is already known to the client.
2. Press **`O`** to select the ores you want to find.
3. Press **`G`** to toggle the overlay.
4. Go mining!

*Note: This mod is intended as a fun, mathematical proof-of-concept for singleplayer and private servers. Please do not use it to cheat on public multiplayer servers.*
