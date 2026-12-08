# Changelog

## 0.2.2 (2026-12-08)

Fixed:

- Saving a path under a name that only differs in upper and lower case from a path on the server made a second path there, and `/cam load` could then give the old one. The server now replaces that path and keeps its spelling, as the folder does, and loading ignores case there too
- A player could make the server send a path as often as they liked. The server now sends one path per player per second and tells the player to wait otherwise
- Path files and server paths with follow speeds that are not numbers are refused, they made the camera position invalid
- `/cam-server create` now has the same rules for names as everything else, and refuses a name only differing in case from an existing path
- Tab completion and `/cam list` no longer unpack every file in the `cmdcam-paths` folder. Names of files that cannot be read are listed too, so a new path or copy does not take their name

## 0.2.1 (2026-11-09)

Smooth start settings, a safer start of the game with paths in the folder, and paths for several accounts sharing one Minecraft instance.

- `/cam smooth_start_duration [auto|<duration>]` sets how long the smooth start takes. `auto` keeps the old timing from the distance. New scenes take it from `defaultSmoothStartDuration` in the config, smooth start itself can still be turned off with `/cam smooth_start false` or `defaultSmoothStart`
- A warning in chat and in the config about turning smooth start off, or making it shorter than 1 second, on servers: in default mode the player then jumps to the first point, which anti-cheat plugins may kick or ban for. It also shows once per server connection when such a scene is played
- `/cam info` shows the smooth start settings
- The game no longer touches the `cmdcam-paths` folder while it starts. The folder is created, and scenes of 0.1.0 are moved into it, the first time paths are used
- Files in the folder that are larger than 4 MB, or that would unpack to more than 16 MB, are skipped instead of read. Before, a damaged or foreign file could use up the memory and freeze the game
- If `cmdcam_scenes.dat.migrated` already existed, the scenes of 0.1.0 were copied into the folder again on every start
- Paths in the folder now also store the id of the account that saved or copied them. An account that was renamed keeps its own paths, before only the name counted
- Paths of another account in the folder still cannot be overwritten by `/cam save` or the save screen. Loading, copying, renaming and deleting them works as before

Not confirmed:

- A freeze while the game starts was reported with paths in the folder. The logs from it show a `ConcurrentModificationException` in Minecraft's language loading (`Locale`), with Better Loading Screen and Angelica reloading resources on two threads at the same time. That happens before CMDCam is loaded, and starting with paths in the folder, also of another account, worked in every test. The changes above remove every way CMDCam could be slowed down or stopped by the folder while the game starts. If it still happens, `logs/fml-client-latest.log` of that start helps

## 0.2.0 (2026-11-05)

Saved paths now work in all worlds and on all servers. See [Saved paths](README.md#saved-paths).

- Paths are stored as files in the `cmdcam-paths` folder of the instance. Scenes from `config/cmdcam_scenes.dat` move there on the first start
- `/cam save` also stores the path on the client if the server has the mod
- `/cam load` without a name opens a list with previews and statistics of all paths, to sort, filter, load, duplicate, rename and delete them, and with a button to open the folder
- Advanced load moves the whole path to given coordinates or to your position, with `~` offsets
- `/cam save` without a name opens a screen for the name and the start location. It can overwrite your own paths in the folder and, for operators, all paths on the server
- A duplicate belongs to whoever made it
- Operators of any level can now save, rename, delete and overwrite all paths on the server, this used to need level 4
- Saved paths remember their creator, when they were saved and when they were last loaded. Paths saved earlier show these as unknown
- `/cam list` and `/cam delete` now always work on the folder, also on servers with the mod
- Names on the server now have the same rules as file names

Fixed:

- A scene too large for Minecraft's packet format could not be sent to players, for example with `/cam-server start` on a long path
- A client could not send a large path without an error, it now gets a message and keeps the copy in the folder
- Typo in the message for a scene which could not be parsed

## 0.1.0 (2026-11-04)

First test release.

Initial port of modern CMDCam (`1.21` branch) to Minecraft 1.7.10. Tested in singleplayer in plain Forge and in GT New Horizons 2.8.4; the dedicated server and multiplayer are untested. See the [README](README.md) for features, fixed issues and known limitations.

Fixed during in-game testing:

- A very long camera jump in singleplayer could freeze the server for good
- `/cam-server` crashed with an invalid selector
- A following scene whose target was already gone sent the camera near the world origin
- The hand showed in outside mode
- Typo in the message for an existing scene name
