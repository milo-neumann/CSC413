# M9 Submission

## Group

- Milo Neumann — milo-neumann — Computer opponent (bot)
- Oscar Madong — OscarTumushabeMadong — Chess clock

## What We Built

### Base Goal
Create a way to play 2 different game modes: single player (bot) and multiplayer (with a clock)
### Stretch Goal
Create a smart bot that could actually beat us

### How to Run
Compile:
.\mvnw.cmd -q compile

Launch:
java -cp target/classes edu.sfsu.csc413.chess.Main swing

## The Check

- Test command: .\mvnw.cmd test
- Manual testing: playing the swing mode, trying to break the rules

## What Doesn't Work

The strategic bot slows down the response especially in the swing view

## Individual Contribution — Milo

### Tools

- Agent: codex
- Learning about codex & safe prompting: ChatGPT


### Requests and Results

#### Request 1 — V1 RandomBot

Read AGENTS.md and inspect the existing engine before making changes.
For this step, implement only the computer opponent's move-selection logic and its tests.

Requirements:
- Create a ChessBot interface for choosing a move from a Game.
- Create a RandomBot implementation that randomly selects a move from game.legalMoves().
- Return an empty Optional when no legal moves exist.
- Do not calculate chess rules inside the bot.
- The bot must not modify the game when choosing a move.
- Allow a seeded random number generator for reproducible testing.
- Add JUnit tests verifying that the bot chooses only legal moves across many positions and games.
- Test that choosing a move does not modify the game.
- Test that the bot returns no move when the game is over.
- Preserve all existing tests, including the M8 perft tests.
- Use only the JDK and existing JUnit dependencies.

#### Request 2 — Controller Integration

Integrate RandomBot into the existing application so a human plays White and the computer automatically plays Black.

Requirements:
- Add an optional computer opponent to the existing GameController while preserving its existing behavior and constructor for two-human games.
- After a successful human move, request and play a Black bot move if the game is not over.
- Do not trigger a bot move after an illegal human move.
- Do not allow human players to play Black's turn in bot mode.
- Ensure the bot uses the existing legal-move and controller pathways.
- Handle checkmate and stalemate correctly.
- Keep the Swing interface responsive.
- Define sensible Undo behavior for a human-versus-computer game.
- Update Main.java to support a command-line option that launches Swing in bot mode.
- Preserve all existing view options.
- Add tests for the new controller behavior without changing existing tests.
- Preserve all M8 tests and perft counts.
- Keep the changes isolated from my teammate's chess clock implementation.

#### Request 3 — Debugging the Bot Freezing Issue

I found an intermittent bug while manually testing the M9 Swing computer opponent.
The game works normally for several moves before freezing.

I have observed two different cases:
- The display indicates White's turn, but I cannot move any pieces. Clicking Undo displays "The computer is thinking."
- The display indicates Black's turn, but the computer never makes its next move.

Initially, I suspected the issue was related to captures or available captures. However, further testing reproduced the bug without that condition, so captures are not a necessary trigger.

Investigate the root cause before modifying any code.

- Inspect how the bot-thinking state is set and cleared.
- Check for exceptions during bot move selection and execution.
- Investigate Swing event handling and background thread synchronization.
- Check whether concurrent calls to legalMoves() interfere with the board, since legal-move generation temporarily applies and undoes moves.
- Attempt to reproduce the bug using a seeded random generator.
- Identify the actual cause with file and line references.
- Add a regression test if possible.
- Make the smallest necessary fix.
- Verify that the bot continues playing and that human input and Undo remain functional.
- Preserve all existing tests, M8 perft counts, and normal two-human gameplay.
- Avoid unrelated changes that could interfere with my teammate's chess clock.

Report the debugging evidence, confirmed root cause, fix, changed files, and test results. Clearly distinguish confirmed findings from hypotheses.

#### Request 4 — V2 GreedyBot

Create a new class named GreedyBot that implements the existing ChessBot interface. Preserve RandomBot as Version 1.

Requirements:

- Obtain all possible moves through game.legalMoves().
- Prioritize capturing enemy pieces over making non-capturing moves.
- Assign captured pieces the following values: pawn = 1, knight = 3, bishop = 3, rook = 5, queen = 9.
- When multiple legal captures are available, choose the capture with the highest captured-piece value.
- When multiple captures share the highest value, randomly choose between them.
- If no legal captures exist, randomly choose any legal move.
- Use the existing Move.isCapture() and Move.captured() methods to identify and evaluate captures.
- Return an empty Optional if no legal moves exist.
- Never choose an illegal move or a move that leaves the bot's king in check.
- Do not implement additional chess rules inside the bot.
- Do not modify game state during move selection.
- Support seeded randomness for reproducible tests.
- Keep the implementation simple and readable. Do not implement minimax or evaluate future turns.
- Preserve the recently fixed synchronous bot execution and botThinking exception handling. Do not reintroduce background-thread access to the mutable board.
- Update Main.java so the existing bot mode launches Version 1 and a new command-line argument greedy launches Version 2 in Swing.
- Preserve all existing game modes.

Add new JUnit tests verifying that:

- The bot always captures when a legal capture is available.
- The bot prioritizes higher-value pieces over lower-value pieces.
- The bot chooses among equally valuable captures.
- The bot chooses a legal normal move when no captures are available.
- The bot does not attempt an illegal capture that would expose its king to check.
- En passant is recognized and valued as a pawn capture.
- Move selection does not modify game state.
- The bot returns no move when the game is over.


#### Request 5 — V3 TacticalBot

Create a new class named TacticalBot implementing the existing ChessBot interface. Preserve RandomBot as Version 1 and GreedyBot as Version 2.
Version 3 should introduce defensive awareness and risk-versus-reward decisions.

Requirements:

- Obtain all candidate moves through game.legalMoves().
- Use the existing piece values: pawn = 1, knight = 3, bishop = 3, rook = 5, queen = 9.
- Identify when the bot's pieces are vulnerable to legal enemy captures.
- Prioritize protecting threatened pieces when doing so is more valuable than making an available capture.
- Allow worthwhile sacrifices when the value of a captured enemy piece exceeds the potential loss of the bot's own piece.
- Evaluate each candidate move by temporarily applying it and examining the opponent's available legal captures.
- Score each candidate using the value of the piece captured minus the highest-value piece the opponent could immediately capture in response.
- Avoid moves that unnecessarily expose valuable pieces to capture.
- Randomly choose between equally scored moves.
- If all moves are equally safe and no captures are available, choose a random legal move.
- Return an empty Optional when no legal moves exist.
- Do not implement recursive searching, minimax, or multi-turn planning. Those will be reserved for Version 4.
- Reuse the existing chess rules and move-generation infrastructure.
- Ensure every simulated move is undone, including when an exception occurs.
- Preserve the board, turn, history, castling rights, and en passant state after move selection.
- Preserve the previous threading bug fix. Do not introduce concurrent access to the mutable Game or Board.
- Keep the implementation simple, readable, and efficient enough for Swing gameplay.

Before implementing, explain the proposed scoring algorithm.

Add JUnit tests verifying that:

- The bot protects a threatened valuable piece instead of making a lower-value capture.
- The bot accepts sacrificing a pawn to capture a knight when the resulting score is favorable.
- The bot avoids unnecessarily exposing its queen.
- The bot recognizes when capturing an attacking piece removes a threat.
- The bot only selects legal moves.
- Move selection leaves all game state unchanged.
- The bot handles positions with no legal moves.


#### Request 6 — V4 StrategicBot

Create a new class named StrategicBot implementing the existing ChessBot interface. Preserve RandomBot, GreedyBot, and TacticalBot as Versions 1–3.

StrategicBot should build on the existing TacticalBot's defensive awareness, piece valuation, and risk-versus-reward logic, but search three plies ahead instead of only evaluating immediate consequences.

Requirements:

- Read the existing TacticalBot implementation before writing code.
- Preserve its tactical priorities, including protecting valuable threatened pieces, prioritizing valuable captures, avoiding unnecessary losses, and allowing worthwhile sacrifices.
- Use the existing piece values: pawn = 1, knight = 3, bishop = 3, rook = 5, queen = 9.
- Implement minimax with a default search depth of three plies: the bot's move, the opponent's best response, and the bot's follow-up move.
- Use alpha-beta pruning to reduce unnecessary computation.
- Evaluate cumulative material gains and losses throughout the search, along with the tactical safety of the resulting position. Avoid double-counting captures.
- Consider the opponent's strongest legal response rather than assuming the opponent cooperates.
- Prioritize checkmate above material gains and recognize stalemate.
- Randomly choose between equally scored moves.
- Support seeded randomness for reproducible testing.
- Make the search depth configurable.
- Include a reasonable execution-time or node budget to prevent the Swing interface from freezing. Return the best fully evaluated result available if the budget is reached.
- Obtain all moves through the existing legal-move generation system.
- Reuse the existing apply/undo infrastructure.
- Ensure every simulated move is undone, including when an exception occurs or the search budget is exhausted.
- Preserve the board, turn, history, castling rights, and en passant state after move selection.
- Preserve the previous threading bug fix. Do not introduce concurrent access to the mutable Game or Board.
- Keep the implementation readable and simple enough for me to explain.