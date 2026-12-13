# Corridor Clash — Two-Player Rush Hour

**BPI1116 Programming Technologies** — Abdramane Abakar Goudja — Neptun **QDYO46**

Java **command-line** board editor and human vs machine duel. Static **6×12** grid, **Rush Hour** rules per the course project work.

Repository: https://github.com/abdraman9013-spec/rush-hour-game

## Repository contents

| Path | Purpose |
|------|---------|
| `src/main/java/` | Application source |
| `src/test/java/` | JUnit 5 tests |
| `levels/default.txt`, `.json`, `.xml` | Same default puzzle (8 vehicles: heroes **A**, **B** + obstacles **C–H**) |
| `pom.xml` | Maven build |
| `README.md` | This file |
| `ASSIGNMENT.md` | Syllabus requirements mapped to my code |
| `DEFENSE.md` | Oral defense + code walkthrough |
| `DESIGN_PATTERNS.md` | Patterns |
| `RUN-TESTS.bat`, `PLAY-GAME.bat` | Windows helpers (local) |

Not in git: `target/`, `.tools/`, `data/` (H2), `logs/`.

## Default puzzle

- **6 rows × 12 columns** (`a`–`l`, rows `1`–`6`).
- **Hero A** (human) at `a3`, exit **EAST@3** (row 3).
- **Hero B** (machine) at `k4`, exit **WEST@4** (row 4) — different row, as in the syllabus.
- **Eight obstacles** (length 2–3): **C–J**.

JUnit checks that **at least one hero can exit** with some sequence of slides (`DefaultLayoutTest`).

Winning takes **many moves** (slide trucks, both heroes, random machine turns). That matches a real Rush Hour-style game.

## Run

```bash
mvn -q test
mvn -q package
java -jar target/corridor-clash.jar levels/default.json
```

Example session:

```
show
load levels/default.xml
savedb myboard json
listdb
play
moves
move C down 1
machine
```

## Defence

See `ASSIGNMENT.md` and `DEFENSE.md`.