# Decisions
## M8
### Castling:
I decided to let castling be handled by a specific game state. Codex created 4 variables to track if the castles have moved yet. Then MoveGenerator checks if the king is on its home square and if the rooks booleans are true, the player can castle.

For reference:
- MoveGenerator.java:139–153 generates castling moves.
- MoveGenerator.java:155–165 checks the rook and empty squares.
- MoveGenerator.java:167–173 temporarily tests whether the king’s intermediate square is safe.

### En Passant:
En passant also used a temporary game state, but also creates an optional 'target' square after a pawn has moved twice. MoveGenerator creates an en passant move if both pieces are pawns and the target square exists.

For reference:
- Move.java:24–25 & 53-67 stores en passant flag
- MoveGenerator.java:121–137 records both the captured pawn and the fact that it is en passant

## M9
### Single-player mode
I decided to develop the single-player bot mode as a game mode for playing by yourself. There are currently 4 levels of the bot to play against. I started with a random bot since it would be the easiest, that selects a random legal move.

I decided to keep each bot version as a seperate class for easy debugging. The next bot was greedy and goes for any possible attacking moves first.

The third bot I called tactical because it gives the different pieces rankings, looks 1 move ahead and prioritizes higher pieces. So it will make a defensive move to save it's bishop instead of risking it to get a pawn.

The last bot level I worked on was the strategic bot which searches ahead many moves. I have a lot of lag with this bot, so it does not search through all possible moves. In the future I would like to improve it.