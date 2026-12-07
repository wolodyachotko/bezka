# Bezka DLC - Fabric 1.21.4 source port

This is an independently reconstructed **source project**, not a verified compiled mod.
It is based on the user's small precompiled Fabric 1.16.5 starter client.

## Features
- Right Shift ClickGUI
- AutoSprint / Fullbright
- Player ESP boxes
- KillAura (visible players, nearest target, attack cooldown), TriggerBot
- SwingAnimation with nine modes and a Swing Speed slider from 0.5 to 20.0
- Properties saved to `config/bezkadlc.properties`

## Building
Install **Java 21** and **Gradle**. From this directory run `gradle build`.
The remapped production JAR should be under `build/libs/`. Launch Minecraft 1.21.4 Fabric with a matching Fabric API.

## Limitations
- Build and in-game runtime have NOT been verified; Gradle and the Minecraft dependencies are unavailable locally.
- Only a rotation helper (`FTAngle`) was supplied for the old KillAura, not its dependent Aura/StrikeManager classes. Hence this project provides new simplified targeting rather than falsely claiming to port those unprovided dependencies.
- The Swing animation uses a HEAD mixin and therefore adds transformations on top of vanilla first-person animations rather than replacing every original transform.
- Fullbright currently sets gamma to 1.0 while active; turning it off will not restore the previous custom gamma value automatically.
- ESP may need render-layer tweaks depending on other renderer mods.
