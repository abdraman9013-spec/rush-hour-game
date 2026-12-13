# BPI1116 project work — my checklist against the syllabus

Source: course handout *Programming technologies* (project work + oral defense, 60 points).

## What I must deliver

| Syllabus requirement | My implementation |
|---------------------|-------------------|
| Java program with **command interface** | `cli.CommandShell` |
| **Board editor** + **2-person play** (human vs machine) | `editor.BoardEditor` + `engine.GameEngine` |
| Machine picks **randomly among all legal one-turn moves** | `ai.RandomLegalMoveStrategy` + `MoveGenerator.allLegal` |
| **Local SQL** for edited boards | H2 `JdbcBoardRepository` (`savedb`, `listdb`, `loaddb`) |
| **JavaDoc** on methods | `src/main/java` |
| **Tests** on business logic + **game logging** | JUnit 5 + `log.GameLogger` |
| Load level **txt / xml / json**; else **hardcoded default** | `persist.*Codec`, `levels/default.*`, `DefaultLayouts` |
| **2–3 design patterns** in source | `DESIGN_PATTERNS.md` |

## Game rules (syllabus → my engine)

| Rule | My code |
|------|---------|
| Static **N×M** grid (typically **6×12**) | `Board`, default `levels/default.*` |
| Columns **a,b,c…**, rows **1…N** | `Coordinate`, `AsciiBoardRenderer` |
| Vehicles length **2 or 3**, fixed **H/V** | `Vehicle`, `Orientation` |
| Layout: obstacles + **Hero A** (human) + **Hero B** (machine) | `VehicleRole`, default 6 obstacles + 2 heroes |
| Hero exits on **margin** (A east, B west in my default) | `ExitPortal`, `MoveGenerator.exitSteps` |
| **Human moves first** | `GameEngine` starts with `Player.HUMAN` |
| On a turn, slide **any** vehicle along its axis, any empty run length | `MoveGenerator` |
| No jump, overlap, rotate, or off-board (except hero **exit**) | `MoveGenerator.isLegal` |
| Machine: all successors in one turn, **uniform random** | `RandomLegalMoveStrategy` |
| **Win**: hero leaves through **assigned exit** | `WinChecker`, `GameState.FINISHED` |

My default uses **separate rows and exits** (syllabus example): **Hero A** row **3** → `EAST@3`, **Hero B** row **4** → `WEST@4`, plus **eight** obstacles (**C–J**).

## Grading (60p)

| Points | Topic |
|--------|--------|
| 5 | Git + Maven |
| 20 | OO quality |
| 10 | Correct gameplay |
| 15 | Tested correctness |
| 5 | Relational DB save |
| 5 | Design patterns |

Defense: if I cannot explain my program → **0** (sheet). I use `DEFENSE.md`.

## Oral demo (not a full puzzle solve)

I show **tests**, **editor/load/save/SQL**, **`play` + `moves` + `move` + `machine`**, and **explain code**. I do not have to finish a long game live. The default board is a **real** multi-vehicle puzzle (win possible over many turns, often with help from sliding blockers and sometimes moving B).