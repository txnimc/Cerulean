# Changelog

## 2.0.0

- Now for Minecraft 26.3, 26.1.2, 1.21.1 (Fabric, NeoForge) and 1.20.1 (Fabric, Forge).
- The item counts that advancements ask for are now read from the loaded advancements. On 1.21 and newer they
  were never found before, which made advancements that ask for several of an item (in one stack) unreachable.
- A data pack reload (`/reload`) is picked up.
- No longer needs Fabric API.

## 1.0.0

- Initial release
