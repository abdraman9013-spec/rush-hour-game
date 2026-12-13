# Design patterns in Corridor Clash

The rubric asks you to **show 2–3 patterns in the source** at the defence.
Name the class, open it, and say one sentence about *why*.

## 1. Strategy — machine player

- Interface: `ai.MoveStrategy`
- Implementation: `ai.RandomLegalMoveStrategy`
- Context: `engine.GameEngine` holds a `MoveStrategy` and calls `choose(board, legal)`

Why: the lecturer required a **random legal move**. Tomorrow you could plug in a smarter strategy without touching the rules engine.

## 2. Factory — file formats

- `persist.BoardFormatFactory#codec`
- Products: `TxtBoardCodec`, `XmlBoardCodec`, `JsonBoardCodec` (all implement `BoardCodec`)

Why: the assignment requires **txt, xml and json**. The CLI never `new`s a parser by hand; it asks the factory from the file extension.

## 3. Repository — relational save

- Interface: `persist.BoardRepository`
- Implementation: `persist.JdbcBoardRepository` (H2, JDBC, table `boards`)

Why: the editor talks to a **port**, not to SQL strings. Tests use `JdbcBoardRepository.inMemory(...)`.

## Extra (if they ask for a fourth)

- **Command** — `command.GameCommand` + `editor.BoardEditor` undo/redo
- **Observer** — `log.GameEventListener` / `GameLogger` subscribed by `GameEngine`
