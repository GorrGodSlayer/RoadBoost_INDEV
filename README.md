# RoadBoost

A Paper plugin for building roads and bridges by walking the route. Players
standing on a finished road or bridge get configurable potion effects, and
roads can be drawn on a BlueMap web map.

Status: in development. Road registration, terrain handling and bridge
building are still being reworked; see [Known limitations](#known-limitations).

## Requirements

- Paper 1.21.x (built against the 1.21.4 API, `api-version: 1.21`)
- Java 21
- WorldEdit 7.3 (required; used to read bridge schematics)
- BlueMap 2.x (optional; enables map markers)

## How it works

### Roads

1. `/road start <from>` begins recording.
2. Each time you step onto a new block, the block under your feet and
   `road-width` blocks to either side are replaced with a random material from
   `road-blocks`. Blocks above the road, up to `road-corridor-height`, are
   cleared, and vegetation within `road-forest-radius` is removed.
3. `/road stop <to>` saves the road as `<from>-<to> Road`.

Every replaced block's original state is stored in
`plugins/RoadBoost/roads.yml`, so roads can be removed later with the terrain
restored.

### Bridges

`/bridge start <schematic>` loads `<schematic>.schem` (or `.schematic`) from
`plugins/RoadBoost/schematics/`. The bridge's height is locked to your current
Y level and its direction to the nearest compass direction you are facing.
The schematic is pasted as a repeating module: its Z axis runs along the
direction of travel, it is centered on you along X, and its walkable surface
(the highest solid block in the middle column of the first slice) is aligned
with the block under your feet. A new module is pasted each time you walk one
module length forward.

The bridge ends on `/bridge stop`, or automatically when you step onto solid
ground that is not part of the bridge. If you start a bridge while recording a
road, the bridge's blocks are added to that road.

### Boost

Every `boost-check-interval` ticks, players standing on a road or bridge block
receive the effects listed under `effects`. When a player steps onto a named
road they are told its name once, until they leave it.

## Commands

| Command | Description | Permission |
| --- | --- | --- |
| `/road start <from>` | Start recording a road from a named point. | `roadboost.build` |
| `/road stop <to>` | Finish the road and name its destination. | `roadboost.build` |
| `/road delete <from-to>` | Delete a named road and restore the terrain. With no argument, lists roads. | `roadboost.build` |
| `/road undo [radius]` | Remove road and bridge blocks within `radius` (default `undo-radius`) and restore the originals. | `roadboost.build` |
| `/road reload` | Reload `config.yml` and the boost effects. | `roadboost.build` and `roadboost.admin` |
| `/bridge start <schematic>` | Start building a bridge from a schematic. | `roadboost.build` |
| `/bridge stop` | Finish the current bridge. | `roadboost.build` |
| `/bridge undo [radius]` | Same as `/road undo`, with `bridge-undo-radius` as the default. | `roadboost.build` |
| `/bridge list` | List the schematics in the schematics folder. | `roadboost.build` |

Both permissions default to operators.

## Configuration

`plugins/RoadBoost/config.yml` is created on first start. Each key is
documented in the file itself.

| Key | Default | Meaning |
| --- | --- | --- |
| `road-blocks` | cobblestone, stone, gravel, coarse dirt | `MATERIAL:WEIGHT` entries used to pave roads. |
| `road-width` | `1` | Blocks on each side of the center line (1 gives a 3-wide road). |
| `road-corridor-height` | `4` | Blocks above the road surface that are cleared. |
| `road-forest-radius` | `5` | Radius in which vegetation is cleared while recording. `0` disables. |
| `undo-radius` | `5` | Default radius for `/road undo`. |
| `record-particle`, `place-particle`, `place-sound` | `HAPPY_VILLAGER`, `HAPPY_VILLAGER`, `BLOCK_NOTE_BLOCK_PLING` | Feedback while recording and on `/road stop`. `NONE` disables. |
| `bridge-schematics-folder` | `schematics` | Folder inside the plugin data folder that holds schematics. |
| `bridge-undo-radius` | `5` | Default radius for `/bridge undo`. |
| `bridge-record-particle` | `END_ROD` | Particle shown as modules are placed. `NONE` disables. |
| `bridge-module-length` | `0` | Module length in blocks. `0` uses the schematic's Z size. |
| `bridge-clear-height` | `32` | Blocks above the bridge deck checked for vegetation to clear. |
| `effects` | Speed II, Jump Boost I | Potion effects (`type`, `amplifier`, `duration` in ticks). |
| `boost-check-interval` | `20` | Ticks between boost checks. |
| `bluemap-road-color`, `bluemap-bridge-color` | `#FF0000` | Marker colors (RRGGBB). |
| `bluemap-road-line-width`, `bluemap-bridge-line-width` | `3.0`, `2.0` | Marker line widths in pixels. |
| `bluemap-bridge-parallel-offset` | `2.5` | Distance of each bridge line from the center line, in blocks. |

## BlueMap

When BlueMap is installed, each road is drawn as a line in a marker set called
"Roads & Bridges". Bridge sections are drawn as two parallel lines. Markers
are refreshed whenever BlueMap starts or reloads.

## Known limitations

- Bridges built in the middle of a road do not appear on BlueMap:
  `BridgeSession.getCenterLineWaypoints()` is not implemented yet.
- Standalone bridges are stored as unnamed blocks. They give the boost and can
  be undone, but cannot be deleted by name or shown on the map.
- Running `/road stop` while a bridge is still being built ends the road
  recording without saving it, and the blocks already placed can no longer
  be undone. Run `/bridge stop` first.

## Building

```
mvn package
```

The plugin jar is written to `target/RoadBoost-1.0.0.jar`. Copy it into the
server's `plugins/` folder alongside WorldEdit.
