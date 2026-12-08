### Group:
Alone, compared with ChatGPT implementation

### Tools:

- OpenAI Codex CLI: implementation, testing, and debugging.
- ChatGPT: planning, understanding code, and reviewing design decisions.

### The Gap

Missing information before M8:
- Whether a king or rook had previously moved
- Whether a pawn had just moved two squares
- How to apply and undo moves affecting more than two squares

Expected classes to change:
- Game
- Board
- Move
- MoveGenerator

Actual changes:
- Game: stores castling rights and en passant eligibility
- Board: applies and undoes special moves
- Move: contains additional en passant metadata
- MoveGenerator: generates legal special moves
- Fen: loads board positions and historical state
- Perft: recursively counts legal move sequences
- PerftTest: checks published move counts

### Agent Requests:

#### Request 1: Initial Perft Tests and FEN

I'm completing M8 of my CSC 413 chess project. Read AGENTS.md and docs/milestones/m8.md.

Implement the required PerftTest.java under src/test/java/edu/sfsu/csc413/chess/engine/ with all eleven published perft counts from the milestone.

Use the exact required entry points:

public static Game Fen.load(String fen)
public static long Perft.count(Game game, int depth)

Add only the minimal baseline FEN-loading and recursive perft infrastructure necessary to run these tests against the existing chess rules, if those classes do not already exist.

Do not implement castling or en passant yet. Do not change existing chess movement rules or modify existing tests.

The starting position should pass depths 1–4. Kiwipete should fail because special moves are not implemented.

Run the tests and report the actual counts for each position and depth, including expected versus actual for failing cases.

Report which files changed. Do not commit, tag, push, or switch branches. Do not write my submission documentation.

**Result:**
- Created Fen.java, Perft.java, and PerftTest.java.
- Committed characterization tests before implementing special moves.
- Commit: ea2de7d

#### Request 2: Castling

Continue M8 by implementing castling only.

Read the current engine, AGENTS.md, and the M8 handout.

Before editing, explain the existing state-management gap, at least two possible designs for storing castling rights, and your recommended design.

Implement both kingside and queenside castling for both colors.

Requirements:
- Track castling rights independently of current piece positions.
- Remove rights when a king moves, when the relevant rook moves, or when a rook is captured on its home square.
- Load castling rights from FEN.
- Require empty squares between king and rook.
- Prevent castling out of, through, or into check.
- Include castles in legalMoves().
- Apply and undo both the king and rook movements correctly.
- Restore castling rights during undo.
- Preserve compatibility with existing console and Swing views.
- Preserve all existing tests and PerftTest without modifying their expected results.

Do not implement en passant yet.

Run the tests and report expected versus actual perft counts. Explain the changed files and relevant line numbers. Do not commit, tag, push, or write my documentation.

**Result:**
- Four boolean fields in Game for castling rights.
- Castling rights initialized from FEN.
- Board recognizes two-square king moves and moves the rook.
- Historical state restored during undo.
- Kiwipete depth 1 reached the expected count of 48.

#### Request 3: Perft Performance Debugging

Maven is taking an extremely long time when running PerftTest.

Inspect Perft.count() and determine whether the slowdown is caused by redundant legal move generation, excessive computation, or incorrect recursion.

Run the perft cases individually, starting with depth 1 and increasing gradually. Report the expected count, actual count, and execution time for each case.

Add progress output to the perft tests so I can see which position and depth are currently being tested.

If there is an obvious performance issue, fix it without changing chess rules, weakening tests, or hardcoding expected counts.

Preserve all existing tests and ensure perft restores the game state.

Do not commit or push anything.

**Result:**
- Identified redundant legal-move generation.
- Added package-private Game.playUnchecked().
- Public Game.play() retained normal validation.
- Added progress output to PerftTest.
- Starting-position depth 4 completed in 522 ms.
- Commit: 86c79bb

#### Request 4: En Passant

Continue M8 by implementing en passant.

Read the current implementation and M8 requirements.

Before editing, explain at least two possible designs for tracking en passant eligibility and your recommended design.

Requirements:

- En passant is available only immediately after an opponent's qualifying two-square pawn move.
- Load the en passant target square from FEN.
- Generate en passant through the existing legal-move system.
- Remove the captured pawn from its actual square, not the capturing pawn's destination.
- Prevent en passant if it exposes the moving side's king to check.
- Restore the captured pawn and previous en passant state when undoing.
- Preserve castling behavior and all existing tests.
- Do not modify expected perft counts.

Run the full Maven suite and verify all eleven published perft counts.

Verify that Perft.count leaves the board, turn, history, castling rights, and en passant state unchanged.

If any count differs, use perft divide to locate the discrepancy. Report the actual evidence, cause, and fix.

Report changed files and relevant line numbers. Do not commit, tag, push, or write my documentation.

**Result:**
- Added nullable Position enPassantTarget to Game.
- Added explicit en passant metadata to Move.
- Added special capture and undo behavior to Board.
- Loaded en passant eligibility from FEN.
- Commit: bdd0d1a

### The First Red

Initial red-test commit: ea2de7d
Intermediate results after castling but before en passant:

| Position | Depth | Expected | Actual |
|---|---:|---:|---:|
| Kiwipete | 1 | 48 | 48 |
| Kiwipete | 2 | 2039 | 2038 |
| Kiwipete | 3 | 97862 | 97766 |
| Position 3 | 3 | 2812 | 2810 |

All four starting-position counts passed at this checkpoint.

### A Bug Perft Found:

#### Performance Issue
I noticed when trying to run the test command that it was taking an unusually long amount of time to execute. So I tried to isolate and found that th ebottleneck was PerftTest. Codex found:

- Symptom: Maven appeared to freeze while running PerftTest.
- Cause: Perft generated legal moves, then Game.play() generated them again to validate each move.
- Fix: Added package-private Game.playUnchecked() for already-validated moves.
- Public Game.play() still performs validation.
- Starting-position depth 4 completed in 522 ms after the fix.

Relevant files:
- Game.java:128
- Perft.java:22
- PerftTest.java:16