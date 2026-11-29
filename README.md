<p align="center">
  <img src="logo.png" alt="JCE logo" width="180">
</p>

# JCE

JCE is a Java chess engine by Andrei Yafremau. It speaks the Universal Chess Interface (UCI) protocol and can run from a terminal or as an engine in a UCI-compatible chess GUI.

## Build and run

Use JDK 21 or newer. From the project root, run:

```sh
sh compile.sh
java -jar out/JCE.jar
```

In a chess GUI, configure `java` as the executable and pass `-jar` followed by the absolute path to `out/JCE.jar`.

## Try it from the terminal

After starting the JAR, enter these commands:

```text
uci
isready
position startpos moves e2e4 e7e5
go depth 8
```

JCE reports search progress and ends the search with a `bestmove` line. Use `go movetime 10000` for a 10-second search budget, `position fen <FEN>` to load a custom position, and `quit` to exit.

## Inside the engine

- **Move generation** uses bitboards for all six piece types. Rooks, bishops, and queens use precomputed attack tables indexed by blocker patterns. The game state tracks castling rights and en passant.
- **Search** uses iterative deepening, alpha–beta pruning, principal variation search, aspiration windows, a transposition table, and quiescence search. It also uses late move reductions, null-move pruning, and futility pruning.
- **Move ordering and evaluation** use static exchange evaluation for captures, killer moves and history scores for quiet moves, and a handcrafted evaluation with piece-square tables and king safety.

The UCI entry point is in [`src/Engine/UciHandler.java`](src/Engine/UciHandler.java). The main search is in [`src/Engine/Search.java`](src/Engine/Search.java), and the bitboard attack tables are in [`src/Game/Board.java`](src/Game/Board.java).

## Match results

In a 20-game tournament against Stockfish configured with `UCI_Elo = 2500`, JCE scored **15/20 (75%)**.

| Wins | Draws | Losses |
| ---: | ---: | ---: |
| 11 | 8 | 1 |

The score describes this tournament against Stockfish at that setting. JCE's own Elo would need to be estimated across a larger test pool.
