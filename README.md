# Tetrese

**Tetrese** is a Java (Swing) Tetris implementation inspired by `@l3nna`'s console C++ Tetris (`tetris.cpp`), enhanced with a custom heuristic-based move suggestion system (`SolverTree`) and visual assets.

This project is a CMSC 122 Data Structures & Algorithm project requirement.

---

## Features

* **Classic Tetris Mechanics:** Standard 7-tetromino shapes (`I`, `O`, `T`, `S`, `Z`, `J`, `L`), piece rotation, collision detection, hard/soft drops, and line-clearing mechanics on a $20 \times 10$ board.
* **Heuristic Move Solver (`SolverTree`):** Press `S` during gameplay to analyze the current board state and receive an optimal placement suggestion (`rotationIndex`, `targetCol`, `targetRow`).
* **Limited Solver Uses:** Capped at **3 solver uses per game session** to keep gameplay balanced and strategic.
* **Custom Visuals:** Includes block sprites and custom title artwork.

---

## How the Solver Works (`SolverTree`)

When triggered, `SolverTree.findBestPlacement(Board, Tetromino)` builds a shallow search tree rooted at the current board and active piece state:

1. **Candidate Generation:** Iterates across all $R = 4$ clockwise rotations and candidate horizontal columns (`col` from `-2` to `9`, accounting for $4 \times 4$ piece matrix offsets along the left and right edges).
2. **Drop Simulation:** Simulates dropping each valid rotated copy to its lowest unobstructed row (`dropRow`), locks it onto a cloned $20 \times 10$ board (`board.copy()`), and clears any completed lines.
3. **Heuristic Board Evaluation:** Scores each resulting board state using weighted features adapted from Pierre Dellacherie's Tetris heuristic concepts:
   $$\text{Score} = (760.0 \times \text{linesCleared}) - (5.1 \times \text{aggregateHeight}) - (356.6 \times \text{holes}) - (18.4 \times \text{bumpiness})$$
4. **Move Selection:** Stores each valid candidate as a `TreeNode` under the root and returns the highest-scoring `CandidateMove`.

### Complexity per Solver Request
* **Time Complexity:** $O(R \cdot C \cdot H \cdot W)$, where $R = 4$, $C = 12$ (`-2` to `9`), $H = 20$, and $W = 10$ ($O(1)$ on a fixed $20 \times 10$ grid).
* **Auxiliary Space Complexity:** $O(H \cdot W + R \cdot C)$ for the temporary cloned simulation board and candidate tree nodes.

---

## Controls

| Key | Action |
| :--- | :--- |
| `Left` / `Right` Arrow | Move active tetromino horizontally |
| `Down` Arrow | Soft drop |
| `Up` Arrow / Rotate Key | Rotate tetromino |
| `Space` | Hard drop |
| `S` | Activate `SolverTree` move suggestion (max 3 per game) |

---

## Getting Started

### Prerequisites
* Java Development Kit (**JDK 11** or higher)

### Compile & Run
From the project root directory:

```bash
javac -d out src/tetrese/*.java
java -cp out tetrese.Main
```

*(Adjust the source/main class path if your entry point uses a different package or launcher class name.)*

---

## Credits & References

* **Original Gameplay Reference (`tetris.cpp`):** Core Tetris game-loop concepts, 7-tetromino shapes, collision checks, and row-clearing mechanics adapted from [Lenna (`@l3nna`)](https://github.com/l3nna/tetris).
* **Solver Heuristic Concepts:** Board evaluation features (lines cleared, aggregate height, holes, and bumpiness) adapted from Pierre Dellacherie's Tetris heuristic.
* **Tetromino Block Sprites:** *Essentials: Tetrominoes Asset Pack* by [ViNk Assets](https://vinkassets.itch.io/essentials-tetrominoes-asset-pack) on itch.io.
* **Backdrop & Logo Art:** Digitally drawn by **Llyra Topacio** (Catbalogan).

---

## Author

* **Mary Therese T. Pantaleon** — CMSC 122 Project Requirement 2
