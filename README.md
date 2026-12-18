<div align="center">

<img src="src/main/resources/assets/blade/icon.png" width="112" alt="BLADE logo">

# BLADE Client

A client-side PvP utility mod for Minecraft Java.<br>
Movable HUD, combat stats, custom visuals and themes, all in one menu.

**Minecraft 1.21.11** · **Fabric** · **Java 21**

[Download](../../releases) · [Features](#features) · [Install](#install) · [Build from source](#build-from-source)

<img src="docs/images/menu.png" alt="The BLADE menu on the Combat page">

</div>

## Highlights

- **Put your HUD where you want it.** Drag, resize and snap 23 HUD elements in a live editor.
- **Find any setting fast.** Search covers every module and every setting.
- **Make it yours.** Nine theme presets, or pick your own colors, corner radius and scale.
- **Switch setups in one click.** Keep separate profiles for different servers and modes, and share them through the clipboard.
- **Nothing to save.** Every change is stored automatically.

| In combat | HUD editor |
| --- | --- |
| ![Target HUD, combo counter and damage numbers in a fight](docs/images/combat.png) | ![Editing the FPS counter in the HUD editor](docs/images/hud-editor.png) |
| **Theme presets** | **Crosshair settings** |
| ![Nine theme presets](docs/images/themes.png) | ![Crosshair settings page](docs/images/crosshair.png) |

## Features

| Category | Modules |
| --- | --- |
| **Combat** | CPS Counter, Hit Counter, Combo Counter, Target HUD, Armor Status, Potion Status, Custom Crosshair, Attack Indicator, Totem Counter, Combat Notifications, Projectile Information |
| **Movement** | Sprint Display, Speed Display, Jump Statistics, Movement Information, Direction HUD, Keybind Customization |
| **Visuals** | Hit Color, Damage Indicators, Player Nametags, Entity Highlight, Custom HUD Colors |
| **Render** | FPS Optimization, Custom Particles, View Bobbing, Weather Customization, Time Display, GUI Scale Options, Visual Performance |
| **HUD** | FPS Counter, Ping Display, Coordinates, Keystrokes, Clock, Biome Display, Server Information, Session Statistics |
| **Misc** | Module Configuration, Keybind Manager, Configuration Profiles, Notification Settings, GUI Animation Settings, Reset Settings |

<details>
<summary>Every HUD element at once</summary>

![Most BLADE HUD elements shown together in their default positions](docs/images/hud.png)

</details>

### Fair play

BLADE does not aim, click or move for you. Entity Highlight only outlines entities you can already see, nametags keep their normal visibility, and weather and time changes are visual only. Servers set their own rules, so check them before you join.

## Install

1. Install [Fabric Loader](https://fabricmc.net/use/installer/) 0.17 or newer for Minecraft 1.21.11.
2. Download [Fabric API](https://modrinth.com/mod/fabric-api) for 1.21.11 and the BLADE jar from [Releases](../../releases).
3. Put both files in your `.minecraft/mods` folder and start the game.

## Controls

| Key | Action |
| --- | --- |
| Right Shift | Open the menu |
| Ctrl + P | Open the HUD editor |

Change either one in Misc > Keybind Manager. You can also give every module its own toggle key.

In the HUD editor:

- Drag an element to move it. Hold Shift to skip snapping.
- Pull its corner or scroll to resize it.
- Right-click to turn it on or off.

Some elements only appear in game when they have something to show. Target HUD needs a target, for example, and Potion Status needs an active effect.

Settings are stored in `.minecraft/config/blade/`, with one file per profile.

## Build from source

Gradle must run on JDK 25, because Fabric Loom needs it. The mod itself is compiled for Java 21.

    ./gradlew build

The mod is written to `build/libs/blade-client-1.0.1.jar`.

### Tests

The tests start the real game and control it with key and mouse input.

    ./gradlew runClientGameTest -Ppart=ui
    ./gradlew runClientGameTest -Ppart=combat
    ./gradlew runClientGameTest -Ppart=world
    ./gradlew runClientGameTest -Ppart=persist

`runReleaseJar` takes the same parts but runs the finished jar like a launcher does. Add `-PwithMods=<folder>` to load other mods next to it.

The parts can run at the same time. Run `persist` twice: the second launch checks what the first one saved. Screenshots are saved in `build/run/clientGameTest-<part>/screenshots` or `build/run/release-<part>/screenshots`.

### Code layout

Everything is in `src/main/java/dev/blade`: `modules` (features and their settings), `hud` (HUD elements), `gui` (menu, HUD editor, components), `tracker` (combat, input and movement data), `config`, `mixin`, `notify` and `utils`. A new feature is a `Module` or `HudModule` subclass registered in `ModuleManager`; its settings page, search entry, keybind and saving come with it.

## Credits and license

BLADE Client is all rights reserved. It includes the [Inter](https://rsms.me/inter/) font (SIL Open Font License) and [Lucide](https://lucide.dev/) icons (ISC License); their license texts are in [src/main/resources/licenses](src/main/resources/licenses).

BLADE Client is not affiliated with or endorsed by Mojang or Microsoft.
