# Command Key

Bind a Minecraft command to a stick and right-click to run it. Command Key is a client-side Fabric mod for Minecraft Java 26.4.

## Installation

Download the [latest Command Key JAR](https://github.com/kingdouglas117/command-key/releases/latest) and put it in your Minecraft mods folder. Use Java 25, Fabric Loader 0.20.1 or newer, and Fabric API for 26.4. Mod Menu is optional.

## Make a key

1. Name a stick `command_key:home` in an anvil, or run `/key home` if you have permission to use `/give`.
2. Sneak and right-click with the stick to edit its command. Enter a command you can run, then choose **Save**.
3. Right-click to run it. Normal server permissions apply.

The **Share** button uses `/give` to create a book. Review commands before running them.

## Optional SharedKeys data pack

The separate SharedKeys ZIP is for world or server administrators who want to issue keys backed by a server command registry. Ordinary client keys work without it. Only register commands you intend key holders to be able to run with function permissions.

## Build

Run `gradle -p command-key jar` from this repository with Gradle 9.8 and Java 25. The output is in `command-key/build/libs/`. The sibling `mod-options` folder and `mod-options.gradle` supply the settings integration.
