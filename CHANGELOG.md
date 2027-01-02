# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added

- Added an option to render the held item and hand at full brightness (#44)

### Changed

- Updated to OneConfig 1.12.1
- Fabric Loader 0.19.5 or newer is now required (0.20.1 on 26.4)
- Line Color is now grayed out while Use Flake Colors replaces it

### Fixed

- Fixed the menu background blur going missing while a blurred OneConfig element is on screen
- Fixed snow disappearing during lag and staying invisible below 4 FPS on 1.8.9 and in the settings preview

## [2.3.0] - 2026-12-20

### Added

- Added a live preview to the Snow tab
- Added support for Minecraft 26.4.1

### Changed

- Snow and line colors now support opacity

### Fixed

- Fixed snow not showing with Smooth GUI
- Fixed slot numbers turning solid at 0% opacity on 1.8.9 and 1.21.1

## [2.2.1] - 2026-12-09

### Added

- Added support for Minecraft 26.4

### Changed

- Updated to OneConfig 1.11.2

### Removed

- Dropped support for Minecraft 1.21.4–1.21.10

## [2.2.0] - 2026-11-29

### Added

- Blackbar: The bar and selection colors can use a top to bottom gradient
- Blackbar: Compat with other mods that draw inventory slots
- Blackbar: Added slot dividers with their own color, thickness and height, drawn over or under the bar
- Blackbar: Added Fit to Hotbar
- Blackbar: Added Slot Sized Selection, which makes selection exactly one slot wide
- Blackbar: Added Hide Items Too, which slides the items and everything else on the hotbar away with the bar
- Slot numbers: Slot numbers can show the bound button rather than a number
- Slot numbers: Added color, scale, and positioning options, as well as the option to draw them behind the items
- Inventory snow: Added speed, gravity, size variation and gradients
- Inventory snow: Added parallax
- Inventory snow: Added the ability to move particles via mouse inputs
- Inventory snow: The snow can draw above the dimming, and can glow thanks to menu blur (1.21.8+)
- Inventory snow: The snow can fade or grow in when the screen is opened
- Inventory snow: Lines have three modes, a circle or square range
- Inventory snow: Lines can use the colors of the flakes they connect
- Inventory snow: Lines can fade and thin with distance

### Changed

- Blackbar: The selection now slides between slots, with its own speed setting
- Blackbar: Hide in Chat now works on 1.8.9
- Slot numbers: Slot numbers are now independent of blackbar
- Inventory snow: More fine-grained line thickness
- Inventory snow: Around Cursor lines fade in at the edge of the cursor's range instead of popping in
- Improved defaults
- Hand FOV now runs from 10 to 170
- The Rejoin Last Server button now only saves while it's on, and ignores Realms addresses and such
- The settings menu has been re-organized
- The 1.8.9 build requires Java 25

### Removed

- Removed the server preview in Direct Connect in favor of Better Screens

### Fixed

- Blackbar: Fixed items sitting a pixel off the bar on 1.8.9 at some window sizes
- Inventory snow: Maxed out settings should no longer lag thanks to a cap
- Inventory snow: Fixed snow following the wrong cursor position on high-DPI screens
- Fixed a wrong offset under the hand in 3D anaglyph mode on 1.8.9

## [2.1.2] - 2026-11-17

### Added

- Added a mod icon

### Changed

- Updated to OneConfig 1.8.0

## [2.1.1] - 2026-10-11

### Added

- Added a global mod toggle

### Fixed

- 1.8.9: Joining a server no longer re-enables the "Last Server Joined Button" option
- The Direct Connect server preview now fetches server names when it or the mod is turned on after launch

## [2.1.0] - 2026-09-24

### Added

- Added support for Minecraft 26.3
- Ported to 1.8.9

## [2.0.1] - 2026-07-23

### Fixed

- Fixed Blackbar Item Highlight Color, Snow Color, and Line Color all changing to the same color if you change one of them (#34)

## [2.0.0] - 2026-07-17

### Added

- Initial stable release for 1.21.1–26.2

### Changed

- Ported to OneConfig v1

### Removed

- Dropped support for Forge 1.8.9

## [1.3.9] - 2024-06-27

### Added

- Line option for the inventory snow

### Changed

- Optimized snow rendering
- Updated the Gradle wrapper

## [1.3.8] - 2024-06-24

### Changed

- Fully integrated OneConfig

### Removed

- Removed the Hitboxes feature (replaced by [PolyHitbox](https://modrinth.com/mod/hitbox))
- Removed the name highlight feature

### Fixed

- Fixed conflicts with OptiFine

## [1.3.7] - 2023-12-04

### Fixed

- Fixed Blackbar not applying and access transformers breaking

## [1.3.6] - 2023-11-24

### Removed

- Removed OneCore

## [1.3.5] - 2022-06-04

### Changed

- Rewrote Disable Hand Item Lighting

## [1.3.4] - 2022-05-29

### Fixed

- Fixed compatibility with Overflow Animations

## [1.3.3] - 2022-05-29

### Fixed

- Fixed the version not being updated

## [1.3.2] - 2022-05-29

### Fixed

- Fixed Hand Item FOV and Disable Hand Item Lighting
- Errors while setting up hitboxes are now caught

## [1.3.1] - 2022-05-17

### Fixed

- Fixed the version being outdated

## [1.3.0] - 2022-05-15

### Added

- Slot numbers
- Disable Hand Item Lighting
- Hand Item FOV
- Bold Name Highlight
- Italic Name Highlight
- RGB customization of the text color
- Compatibility with Overflow Animations

### Changed

- Changed the wording of Color in Range / Crosshair Color

## [1.2.1] - 2022-03-05

### Added

- Dashed hitboxes

### Changed

- Replaced W-Core with OneCore

### Fixed

- Fixed a crash with Skytils and name highlight
- Fixed Blackbar not adjusting to changes to the resolution

## [1.1.0] - 2022-02-10

### Added

- Hitboxes
- Name highlight
- Snow color

### Changed

- Direct Connect uses Lunar's server mappings to get the name of the server
- The minimum Blackbar update speed is 1 instead of 10

### Fixed

- Fixed the width and height of Blackbar not changing when resizing the Minecraft window

## [1.0.0] - 2022-01-02

### Added

- Initial release

## [0.5.0] - 2021-12-19

### Added

- Last Server Joined button

### Changed

- Reorganized the code

### Fixed

- The Blackbar animation is now actually FPS independent, which also fixes Blackbar with Patcher's HUD caching

## [0.4.1] - 2021-12-15

### Added

- The speed of the Blackbar animation can be changed

### Fixed

- Fixed the updater

## [0.4.0] - 2021-12-15

### Added

- Server preview in Direct Connect

### Changed

- The Blackbar animation is no longer FPS dependent

### Fixed

- Fixed the Blackbar item selection being off-center

## [0.3.0] - 2021-12-13

### Added

- Fix Skin Rendering
- Snow in inventory (thanks Filip and Sean0806)

### Changed

- Moved from Qalcyo to W-OVERFLOW

### Removed

- Removed Force Text Shadow

### Fixed

- Fixed a crash with Blackbar

## [0.2.0] - 2021-09-27

### Added

- Force Text Shadow option

### Changed

- Rebranded to Qalcyo

## [0.1.1] - 2021-08-27

### Changed

- Rewrote the mod's code
- Decreased the file size

## [0.1.0] - 2021-08-25

### Added

- Initial release
- Blackbar, which replaces the boring hotbar with a clean black bar
