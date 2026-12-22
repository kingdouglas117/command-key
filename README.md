# Command Key

Bind a Minecraft command to a stick and right-click to run it. Command Key is a client-side Fabric mod for Minecraft Java 26.4.

## Installation

Download the [latest Command Key JAR](https://github.com/kingdouglas117/command-key/releases/latest) and put it in your Minecraft mods folder. Use Java 25, Fabric Loader 0.20.1 or newer, and Fabric API for 26.4. Mod Menu is optional.

## Make a key

1. Name a stick `command_key:home` in an anvil, or run `/key home` if you have permission to use `/give`.
2. Sneak and right-click with the stick to edit its command. Enter a command you can run, then choose **Save**.
3. Right-click to run it. Normal server permissions apply.

## Keyboard shortcuts

Type `/keybinds` in chat to manage saved commands for this world or server without holding a stick. Select a shortcut and press a key to save immediately. Delete or Backspace removes the shortcut and Esc cancels the change. Create your first command with a stick as described above.

Sneak and right-click a command stick, click **Shortcut**, press an unused key, then click **Save**. Press the key during gameplay to run the saved command, even with empty hands. Right-click still works. Minecraft controls also respond to their assigned keys.

To remove a shortcut, click **Shortcut**, press **Delete** or **Backspace**, and save. **Esc** cancels key selection. **Clear** removes both the command and its shortcut. Turn off **Command shortcuts** in Mod Menu to disable all shortcuts without erasing them.

Shortcuts are local to your player and world or server. Each key can run one command in that context. Chat and menus ignore shortcuts. Normal command permissions still apply.

## Sharing

The **Share** button uses `/give` to create a book. Review commands before running them.

## Optional SharedKeys data pack

The separate SharedKeys ZIP is for world or server administrators who want to issue keys backed by a server command registry. Ordinary client keys work without it. Only register commands you intend key holders to be able to run with function permissions.

## Build

Run `gradle -p command-key jar` from this repository with Gradle 9.8 and Java 25. The output is in `command-key/build/libs/`. The sibling `mod-options` folder and `mod-options.gradle` supply the settings integration.
