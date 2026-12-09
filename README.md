# FoxClient — Minecraft 1.21.4

Fabric client mod for Minecraft 1.21.4 (Java 21).

## Auto Invisibility Brewer

Open a brewing stand and press **K**. A toggle button appears in the upper-right corner of the screen. Click it to enable or disable the automation.

The helper only interacts with an already-open brewing stand. Place at least one water bottle in slots 0–2 and keep the following items in your inventory:

1. Nether Wart — Water Bottle → Awkward Potion
2. Golden Carrot — Awkward Potion → Night Vision (3:00)
3. Fermented Spider Eye — Night Vision → Invisibility (3:00)
4. Redstone — Invisibility (3:00) → Long Invisibility (8:00)
5. Blaze Powder — brewing-stand fuel (the helper can add it automatically)

The helper detects the current potion in the bottle slots and inserts the next required ingredient. It supports the regular potion bottle and stops when the bottle contains **Long Invisibility (8:00)**.

The client does not open containers or move items while another screen is active.

## Build

Run `gradle build` with JDK 21. The remapped Fabric mod JAR is written to `build/libs/`.
