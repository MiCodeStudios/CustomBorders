# CustomBorder

> Custom square world borders for Paper 1.21.1 — fully independent of the vanilla Minecraft border.

---

## Features

- **Square borders** — defined by a center point and a radius (half side-length)
- **10,000-block height** — the border wall spans the entire playable build range
- **Red particle wall** — visible when approaching the border (configurable distance)
- **Pushback mechanic** — players are pushed back toward the center at close range (configurable)
- **Instant enforcement** — movement events block crossing in real-time, no rubberbanding
- **Admin bypass** — admins can toggle border bypass per-player with `/borderop`
- **Admin `/tp`** — command-sourced teleports always cross borders freely
- **Persistent storage** — borders are saved to `borders.yml` and loaded on restart
- **Multiple borders** — define as many named borders as needed
- **Fully independent** — does not touch or interact with the vanilla world border

---

## Commands

| Command | Description | Permission |
|---|---|---|
| `/border help` | Shows all commands and explanations | `customborder.use` |
| `/border create <name> <radius>` | Creates a square border around your position | `customborder.use` |
| `/border remove <name>` | Deletes a border permanently | `customborder.admin` |
| `/border list` | Lists all active borders | `customborder.use` |
| `/border info <name>` | Shows detailed info about a border | `customborder.use` |
| `/borderop <on\|off>` | Toggles border bypass for yourself | `customborder.admin` |

---

## Permissions

| Permission | Description | Default |
|---|---|---|
| `customborder.use` | Use basic border commands | `op` |
| `customborder.admin` | Bypass borders, remove borders, use `/borderop` | `op` |

---

## Configuration (`config.yml`)

```yaml
particle-visibility-distance: 10.0   # Distance (blocks) at which particles appear
pushback-distance: 3.0               # Distance (blocks) at which pushback starts
pushback-strength: 1.2               # Pushback velocity strength
check-interval: 5                    # Ticks between proximity checks (20 = 1s)
particle-count: 8                    # Particle points rendered per wall per check
border-height: 10000                 # Height of the border wall in blocks
```

---

## How It Works

1. Use `/border create <name> <radius>` while standing at the desired center point.
   - `radius` is the **half side-length**: a radius of `100` creates a 200×200 block area.
2. The border is a **square** (not circular), aligned to cardinal directions.
3. Players who approach within `particle-visibility-distance` will see a red particle wall.
4. Players within `pushback-distance` are continuously pushed back toward the center.
5. If a player somehow ends up outside (e.g. via teleport), they are instantly moved back in.
6. Admins can use `/borderop on` to bypass all borders, then `/borderop off` to re-enable them.
7. Admins can teleport players across borders freely using the standard `/tp` command.

---

## Installation

1. Download `CustomBorder-1.0.0.jar`
2. Place it in your server's `plugins/` folder
3. Restart the server
4. Configure `plugins/CustomBorder/config.yml` as needed

**Requirements:** Paper 1.21.1 · Java 21

---

## Building from Source

```bash
git clone <repo>
cd customborder
mvn package
# Output: target/customborder-1.0.0.jar
```
