# Design patterns in Corridor Clash

BPI1116 asks for 2–3 patterns in the source. I prepared three main ones and two extras.

## 1. Strategy — machine move choice

- Interface: `ai.MoveStrategy`
- Implementation: `ai.RandomLegalMoveStrategy`
- Used in: `engine.GameEngine` — field `machineStrategy`, method `playMachine()` calls `choose(board, legal)`

The assignment requires a **random legal** successor. Strategy lets me replace random play with another algorithm without touching `MoveGenerator`.

## 2. Factory — board file formats

- `persist.BoardFormatFactory#codec(Path or extension)`
- Products: `TxtBoardCodec`, `XmlBoardCodec`, `JsonBoardCodec` (`BoardCodec`)

The CLI calls `formats.codec(path)` so I never hard-code which parser to construct.

## 3. Repository — H2 persistence

- Interface: `persist.BoardRepository`
- Implementation: `persist.JdbcBoardRepository` (table `boards`)

`savedb` / `listdb` / `loaddb` go through the repository. Tests use `JdbcBoardRepository.inMemory(...)`.

## Extra

- **Command** — `command.GameCommand` + undo/redo in `editor.BoardEditor`
- **Observer** — `log.GameEventListener` / `GameLogger` registered on `GameEngine`