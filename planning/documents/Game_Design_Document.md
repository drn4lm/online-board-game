# Game Design Document
## Chess:

## 1. Game Overview
Chess is a two player board game played on a 8x8 board of alternating black and white squares. Each player has 16 pieces: one king, one queen, two rooks, two knights, two bishops, and eight pawns, each which have different ways to move. The objective of the game is to checkmate the opponent's king.

### 2. Game Initialization:
- Players are assigned either white or black.
- The board is set up with pieces in their starting positions.
- The player with the white moves first. The players then take turns making moves.

### 2. Game  Flow:
- A player selects a piece to move. There is a timer implemented to move a piece. A player must move a piece within that span of time.
- The system checks whether the move is valid according to chess rules.
- If it's valid, the move is executed. Otherwise, the piece will not move to the selected square.
- If the move results in checkmate or a stalemate, the system notifies the players.
- The turn switches to the opponent after.

### 3. Special Moves:
**Castling:** The only move where two pieces, the king and rook, move at the same time.The king moves two squares towards the rook, and the rook moves to the other side of the king, landing in the adjacent square. Castling is only legal if all the following conditions are met:
- The king and the rook involved have not moved previously in the game.
- There are no pieces between the king and the rook.
- The king is not in check.
- The king does not pass over a square that is threatened by an enemy piece (the rook may pass over a threatened square).
- The king does not land on a square that is threatened by an enemy piece.

**En Passant:** This special capture applies only to pawns. If a pawn moves two squares forward from its starting position and lands adjacent to an enemy pawn in the same row, the enemy pawn may capture it as if it had moved only one square forward. This capture is only legal on the opponent’s very next move; if not taken immediately, the opportunity is lost.

**Pawn Promotion:** When a pawn reaches the last rank (the eighth rank for White, the first rank for Black), it must be promoted to another piece of the player’s choice, except a king.

### 4. Game End Conditions:
- **Checkmate:** The opposing king is in checkmate and has no legal moves.
- **Stalemate:** The player to move has no legal moves and the king is not in checkmate.
- **Draw:** The game ends in a draw due to threefold repetition, or 50-move rule.
  - **Threefold repetition:** If the same position occurs three times with the same possible moves for both players, a draw can occur.
  - **50-move rule:** If 50 consecutive moves occur without a pawn move or a capture, the player may call for a draw.
- **Player forfeits:** A player loses if they resign from the match.


## Tic-Tac-Toe:

## 1. Game Overview
Tic-Tac-Toe is a two player game played on a 3x3 grid. Each player takes turns placing their symbol (**X** or **O**) in an empty cell. The objective is to form a row, column, or diagonal of three matching symbols (either X or O) before the opponent. If all spaces are filled without a winner, the game ends in a draw.

### 1. Game Initialization:
- Players are assigned either **X** or **O**.
- The 3x3 grid is displayed with all spaces empty.
- The player assigned X moves first, followed by O. The players then take turns making moves.

### 2. Game Flow:
- A player selects an empty cell on the board to place their symbol.
- The system checks whether the move is valid, by checking if the cell is empty.
- If valid, the symbol is placed in the selected cell. Otherwise, the player must choose another cell.
- The system checks for a win or a draw after each move.
- The turn switches to the other player after a valid move.

### 3. Win Conditions:
- **Row Win:** A player wins if they place three of their symbols in a single row.
- **Column Win:** A player wins if they place three of their symbols in a single column.
- **Diagonal Win:** A player wins if they place three of their symbols diagonally from top left to bottom right or top right to bottom left.

### 4. Game End Conditions:
- **Win:** A player wins if they satisfy one of the three win conditions.
- **Draw:** If all cells are filled and no player has won, the game ends in a draw.
- **Player Forfeits:** A player loses if they choose to quit before the game ends.  

## Connect 4:

## 1. Game Overview
Connect 4 is a two player  game played on a 7x6 grid. Players take turns dropping their colored checkers (red and yellow) into one of the seven columns. The checkers stack on top of each other, filling the lowest available space in the chosen column. The objective is to connect four of one’s players checker in a row, column, or diagonal before the opponent does.

### 1. Game Initialization:
- Players are assigned a color of either **Red** or **Yellow**.
- The empty 7x6 grid is displayed.
- The Red player always moves first, followed by the Yellow player. The turns then alternate.

### 2. Game Flow:
- A player selects a column to drop their checker.
- The system checks if the column to drop in is valid, in other words not full.
- If valid, the checker falls into the lowest available row in that column.
- The system checks for a win or a draw after each move.
- The turn switches to the other player after a valid move.

### 3. Win Conditions:
- **Horizontal Win:** A player wins if four of their checkers are in a row together.
- **Vertical Win:** A player wins if four of their checkers are in a column together.
- **Diagonal Win:** A player wins if four of their checkers are in a diagonal. So either from top left to bottom right or top right to bottom left.

### 4. Game End Conditions:
- **Win:** The game ends when a player accomplishes one of the three win conditions.
- **Draw:** If all columns are filled and no player has won, the game ends in a draw.
- **Player Forfeits:** A player loses if they choose to quit before the game ends.  