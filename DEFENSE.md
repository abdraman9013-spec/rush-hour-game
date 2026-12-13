# Oral defence — Abdramane Abakar Goudja (QDYO46)

If I cannot explain my program, I get **0 points**. This file is my rehearsal script.

## Short intro (about 30 seconds)

Corridor Clash is my BPI1116 project: a terminal two-player Rush Hour on a **6×12** grid. The default level has **two hero cars on different rows** and **eight** obstacle trucks/cars. I play Hero **A** (exit **east** on **row 3**); the machine owns Hero **B** (exit **west** on **row 4**). Either side may slide **any** vehicle. The machine lists every legal one-turn slide and picks one **uniformly at random**. I load levels from **txt, xml, or json**, edit the board in the CLI, and save boards in a local **H2** database.

## Demo I rehearse

1. `mvn test` or `RUN-TESTS.bat`
2. `java -jar target/corridor-clash.jar levels/default.json` or `PLAY-GAME.bat`
3. `show` — full grid with **A, B, C … J**
4. `play` → `moves` — many legal slides (real puzzle)
5. One move from the list, e.g. `move C down 1`, then `machine`
6. Optional: `savedb corridor json`, `listdb`
7. Open `MoveGenerator.java`, `GameEngine.java`, `ASSIGNMENT.md`, `DESIGN_PATTERNS.md`

I do **not** need to solve the whole puzzle in the defense. I show that **gameplay and win detection** work (tests + one or two live moves).

## How to play (rules I implemented)

Matches the syllabus project work:

- Grid **N×M** (default **6×12**). Columns **a–l**, rows **1–6**.
- Vehicles: length **2 or 3**, **horizontal** or **vertical** only (no rotation).
- Slide through empty cells on that axis; **long slides** allowed in one turn.
- **Human first** after `play`. Then human / machine alternate.
- **Any** vehicle may move, including the opponent’s hero.
- **Win**: my hero fully exits through **my** portal (`EAST@3` for A, `WEST@4` for B).
- If the opponent’s hero exits, that player wins.
- **Draw** if no legal moves remain.

## How I actually win (at home, many moves)

There is no single trick. Typical ideas:

1. `moves` — only use listed commands.
2. Move **vertical** trucks (**C, D, G, I**) to free rows 3 and 4.
3. Sometimes move **B** to unblock **A** (careful: B moving west can let the machine win).
4. When `moves` shows **`A RIGHT … EXIT`**, type `move A right <n>` with **EXIT** as in the list.

The random machine makes each game different.

## Code map — what each part does

### Entry

| File | Role |
|------|------|
| `App.java` | `main`: H2 path `data/corridorclash`; optional `load` from argv. |
| `cli/CommandShell.java` | Command loop: editor, duel, SQL, codecs. |

Flow: **App.main** → **CommandShell.run** → **dispatch** → **BoardEditor** or **GameEngine**.

### Domain model (`model/`)

| Type | Role |
|------|------|
| `Board` | N×M grid, vehicles, exits. |
| `Vehicle` | Id, length, orientation, position, role. |
| `Coordinate` | Square labels (`a3`); 0-based inside. |
| `Move` | Id, direction, steps, exit flag. |
| `ExitPortal` | e.g. `EAST@3`. |
| `Player` | `HUMAN` / `MACHINE`. |

### Rules engine (`engine/`)

| Class | Role |
|-------|------|
| `MoveGenerator` | All legal slides + hero **EXIT** moves; `apply`. |
| `WinChecker` | Winner after exit. |
| `GameEngine` | Turns, `play`, `playMachine`, draw if no moves. |
| `DefaultLayouts.corridorDuel()` | Hardcoded default = `levels/default.*`. |
| `AsciiBoardRenderer` | Text grid. |

### Machine (`ai/`)

`MoveStrategy` / `RandomLegalMoveStrategy` — uniform choice over `legalMoves()`.

### Persistence (`persist/`)

`BoardFormatFactory`, txt/xml/json codecs, `JdbcBoardRepository`.

### Editor / log

`BoardEditor` (undo/redo), `GameLogger` (Observer).

## Design patterns

See `DESIGN_PATTERNS.md`: **Strategy**, **Factory**, **Repository**, plus Command and Observer.

## Commands

```
mvn test
java -jar target/corridor-clash.jar levels/default.json
help | show | default | load | save | savedb | listdb | loaddb
play | moves | move <id> <dir> <steps> | machine | quit
```