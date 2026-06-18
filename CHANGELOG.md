# Changelog

## [1.0.0] - Initial Release

### Added
- **Mathematical Ore Prediction:** Deterministically predicts the locations of 9 different ore types (Diamond, Redstone, Gold, Iron, Emerald, Lapis, Coal, Copper, Ancient Debris) using the world seed.
- **Visual Overlay:** Added a lightweight 3D colored bounding box renderer (`WorldRenderEvents`) that highlights predicted ores through blocks.
- **Interactive Configuration GUI:** Press **`O`** to open the DeterminOre selection screen, allowing you to selectively enable or disable markers for specific ore types.
- **Global Toggle:** Press **`G`** to instantly toggle the entire ESP overlay on or off.
- **Mined Block Tracking:** Implemented a local block state tracker (`MinedMarkerStore`) that remembers when you break an ore block, automatically removing its marker so you don't chase empty veins.
- **Refresh Keybind:** Press **`R`** to forcefully reload and re-calculate the chunk data around the player.
- **Full Fabric 1.21.11 Support:** Built against the latest Fabric API and Fabric Loader for Minecraft 1.21.11.

### Technical details
- Headless chunk calculation intercepts the standard `ChunkRandom` logic to precisely mirror vanilla Minecraft world generation without generating chunk data on the server.
- Zero network packets are sent to or from the server regarding ore locations.
