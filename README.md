# Corridor Clash — Two-Player Rush Hour

**BPI1116 Programming Technologies — project work (60 points)**  
**Student:** Abdramane Abakar Goudja  
**Neptun:** QDYO46

Command-line **board editor + two-player game** (human vs machine) on a static **N×M** grid.  
This year’s game: **Rush Hour** with two opposing hero cars.

There is **no website / localhost UI**. You demo it in a terminal with Maven.

## What the lecturer asked — where it lives

| Requirement | Implementation |
|-------------|----------------|
| Java command interface | `hu.unideb.inf.pt.corridorclash.cli.CommandShell` |
| Board editor | `editor.BoardEditor` (`add`, `remove`, `put`, `undo`) |
| Human vs machine | `engine.GameEngine` — **human always moves first** |
| Machine picks a **random legal** one-turn successor | `ai.RandomLegalMoveStrategy` |
| Load txt / xml / json (or built-in default) | `persist.*BoardCodec` + `levels/default.*` |
| Save edited board in **local SQL** | H2 JDBC `persist.JdbcBoardRepository` (`savedb`) |
| Exhaustive business-logic tests | `src/test/java` (JUnit 5) |
| Game logging | `log.GameLogger` → `logs/corridor-clash.log` and `logs/games-journal.txt` |
| JavaDoc on methods | every class in `src/main/java` |
| Git + Maven | this repository + `pom.xml` |
| 2–3 design patterns | Strategy, Factory, Repository (+ Command, Observer) — see `DESIGN_PATTERNS.md` |
| Defense warning | if you cannot explain the code, points are 0 — study `DEFENSE.md` |

## Rules of the game (engine, not the ASCII labels)

- Grid is **N rows × M columns** (default **6×12**).
- Columns are **a, b, c, …** and rows are **1, 2, 3, …** (row 1 is the **top** of the printout). Internal logic uses 0-based indices and does **not** depend on letters.
- Vehicles are **1-D**, length typically **2 or 3**, orientation **fixed** (no rotation).
- A slide is any number of **contiguous empty cells** along that axis. No jumping, no overlap, no leaving the rectangle — except a **hero fully exiting** through its portal.
- Either player may slide **any** vehicle (own hero, opponent hero, or obstacle).
- **Hero A (human)** leaves through **exit A** (default: rightmost edge of row 3 → `EAST@3`).
- **Hero B (machine)** leaves through **exit B** (default: leftmost edge of row 3 → `WEST@3`).
- If you push the opponent’s hero out, **they** win.
- Machine: list every legal successor, choose one with **uniform probability**.

## How to run (demo)

Requires **JDK 17+** and **Maven 3.9+**.

```bash
cd two-player-rush-hour
mvn -q test
mvn -q package
java -jar target/corridor-clash.jar
```

Optional: load a level file as the first argument:

```bash
java -jar target/corridor-clash.jar levels/default.json
```

Useful session:

```
editor> show
editor> load levels/default.xml
editor> savedb corridor json
editor> listdb
editor> play
human> moves
human> move C down 1
machine> machine
human> quit
```

H2 file database: `data/corridorclash.mv.db`.

## Project layout

```
src/main/java/hu/unideb/inf/pt/corridorclash/
  App.java                 main
  model/                   Board, Vehicle, Move, Coordinate, ExitPortal
  engine/                  MoveGenerator, GameEngine, AsciiBoardRenderer
  ai/                      MoveStrategy, RandomLegalMoveStrategy
  persist/                 txt/xml/json codecs, Factory, JDBC repository
  editor/                  BoardEditor + undo Command
  log/                     Observer logger
  cli/                     CommandShell
src/test/java/             JUnit 5
levels/                    default.txt / default.json / default.xml
```

## Author

Abdramane Abakar Goudja · Neptun **QDYO46** · BPI1116
