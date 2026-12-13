# Underpromotion

A tiny text adventure where the whole world is a chessboard. Every square (a1 to h8) is a room, so there are 64 of them.

There's a real chess puzzle set up on the board:

- White: King on c6, Bishop on b6, Pawn on b7
- Black: King on a6

White to move and win. The catch: if you promote the pawn to a queen, it's stalemate (a draw). Only promoting to a **knight** gives checkmate.
<img width="721" height="734" alt="image" src="https://github.com/user-attachments/assets/c3e50140-9184-44f8-a14c-4dc51b04a19c" />

## Running it

From the `adventure` folder:

```
clojure -M:run
```

Type commands in lowercase.

## Commands

- `n`, `s`, `e`, `w` (or `north`, `go north`, etc.) to move
- `look` to see the room description again
- `examine pawn` to look at an item
- `i` or `inventory` to see what you're carrying
- `take pawn` / `drop pawn`
- `promote pawn to knight` (or queen, rook, bishop)
- `quit`

## Walkthrough

You start on e1, where a sign describes the puzzle.

1. Walk to the pawn: `w`, `w`, `w`, then `n` six times. You'll pass the bishop on b6 and end up on b7.
2. `take pawn`
3. `n` to step onto b8
4. `promote pawn to queen` if you want to see the trap. It's stalemate, so nothing happens and you can try again.
5. `promote pawn to knight` for checkmate. You win!

## Why the knight wins

From a6 the Black King could only go to a5, a7, b5, b6 or b7. The bishop covers a5 and a7, the White King covers b5 and b7, and the bishop on b6 is protected by the king. So he can't move at all.

- A queen on b8 doesn't attack a6, so he's not in check but can't move. That's stalemate.
- A knight on b8 jumps to a6 (an L shape), so he's in check and can't escape. That's checkmate.

