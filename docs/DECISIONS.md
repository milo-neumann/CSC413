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