# 2.3.0
- Snow and line colors now support opacity
- Added a live preview to the Snow tab
- Fixed snow not showing with Smooth GUI
- Fixed slot numbers turning solid at 0% opacity on 1.8.9 and 1.21.1
- Mark support for Minecraft 26.4.1

# 2.2.1
- Added support for Minecraft 26.4
- Updated to OneConfig 1.11.2
- Dropped support for Minecraft 1.21.4–1.21.10

# 2.2.0

### Blackbar
- The selection now slides between slots, with its own speed setting
- The bar and selection colors can use a top to bottom gradient
- Compat with other mods that draw inventory slots
- Added slot dividers with their own color, thickness and height, drawn over or under the bar
- Added Fit to Hotbar
- Added Slot Sized Selection, which makes selection exactly one slot wide
- Hide in Chat now works on 1.8.9
- Added Hide Items Too, which slides the items and everything else on the hotbar away with the bar
- Fixed items sitting a pixel off the bar on 1.8.9 at some window sizes

### Slot numbers
- Slot numbers are now independent of blackbar
- Slot numbers can show the bound button rather than a number
- Added color, scale, and positioning options, as well as the option to draw them behind the items

### Inventory snow
- Added speed, gravity, size variation and gradients
- Added parallax
- Added the ability to move particles via mouse inputs
- The snow can draw above after the dimming, and can glow thanks to menu blur (1.21.8+)
- The snow can fade or grow in when the screen is opened
- Lines have three modes, a circle or square range 
- Lines can use the colors of the flakes they connect
- More fine-grained line thickness
- Lines can fade and thin with distance
- Around Cursor lines fade in at the edge of the cursor's range instead of popping in
- Maxxed out settings should no longer lag thanks to a cap
- Fixed snow following the wrong cursor position on high-DPI screens

### Other
- Improved defaults
- Hand FOV now runs from 10 to 170
- The Rejoin Last Server now only saves while it's on, ignores realms addresses and such
- Fixed a wrong offset under the hand in 3D anaglyph mode on 1.8.9
- The settings menu has been re-organized
- The 1.8.9 build requires Java 25
- Removed the server preview in Direct Connect in favor of Better Screens

# 2.1.2
- Updated to OneConfig 1.8.0
- Added a mod icon

# 2.1.1
- Added a global mod toggle
- 1.8.9: Joining a server no longer re-enables the "Last Server Joined Button" option
