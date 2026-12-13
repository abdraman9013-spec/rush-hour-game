# Oral defence cheat sheet — QDYO46

If you cannot explain **your** program, the sheet says **0 points**.
Rehearse this out loud once.

## 30-second story

“Corridor Clash is two-player Rush Hour on a 6×12 board. I control Hero A leaving to the east; the machine controls Hero B leaving to the west. Either of us can slide any car, including the opponent’s. The machine lists every legal slide and picks one at random. Boards load from txt, xml or json and I can save an edited board into a local H2 SQL database.”

## How a move is legal

1. `MoveGenerator.allLegal` walks every vehicle.
2. Only directions on that vehicle’s **fixed axis**.
3. Each extra step needs the **next cell empty** and **on the board**.
4. Heroes get one extra “EXIT” move if the corridor to their portal is clear and the whole car leaves.

Show: `MoveGenerator.java`

## How the machine plays

`RandomLegalMoveStrategy` — `legal.get(random.nextInt(legal.size()))`.
Tests use a **seeded** `Random` so results repeat.

## How SQL works

`savedb name json` → `JdbcBoardRepository.save` inserts into table `boards`
(id, name, rows, cols, format, payload, created_at).
`loaddb` reads the payload with the matching codec.

## Patterns (pick three)

Strategy, Factory, Repository. See `DESIGN_PATTERNS.md`.

## Commands you must type live

```
mvn test
java -jar target/corridor-clash.jar
help
show
play
moves
move C down 1
machine
savedb demo json
listdb
```

## What not to say

Do not say “the AI wrote it and I never read it.”
Walk the lecturer from `App.main` → `CommandShell.dispatch` → `GameEngine.play`.
