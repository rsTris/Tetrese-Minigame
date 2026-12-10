package tetrese;

import java.util.ArrayList;
import java.util.List;

public class SolverTree {

    public static class CandidateMove {
        public final int rotationIndex;
        public final int targetCol;
        public final int targetRow;
        public final double score;

        public CandidateMove(int rotationIndex, int targetCol, int targetRow, double score) {
            this.rotationIndex = rotationIndex;
            this.targetCol = targetCol;
            this.targetRow = targetRow;
            this.score = score;
        }
    }

    private static class TreeNode {
        final int rotation;
        final int col;
        final int row;
        final double heuristicScore;
        final List<TreeNode> children = new ArrayList<>();

        TreeNode(int rotation, int col, int row, double heuristicScore) {
            this.rotation = rotation;
            this.col = col;
            this.row = row;
            this.heuristicScore = heuristicScore;
        }
    }

    public CandidateMove findBestPlacement(Board board, Tetromino activePiece) {
        TreeNode root = new TreeNode(-1, activePiece.getCol(), activePiece.getRow(), Double.NEGATIVE_INFINITY);
        CandidateMove best = null;

        for (int rot = 0; rot < 4; rot++) {
            Tetromino rotated = activePiece.copy();
            for (int i = 0; i < rot; i++) {
                rotated.rotateClockwise();
            }

            for (int col = -2; col < Board.COLS; col++) {
                if (!board.isValidPosition(rotated, col, rotated.getRow())) {
                    continue;
                }

                int dropRow = rotated.getRow();
                while (board.isValidPosition(rotated, col, dropRow + 1)) {
                    dropRow++;
                }

                Board simulated = board.copy();
                Tetromino placed = rotated.copy();
                placed.setCol(col);
                placed.setRow(dropRow);
                simulated.lockPiece(placed);
                int linesCleared = simulated.clearFullLines();

                double score = evaluateBoard(simulated, linesCleared);
                TreeNode child = new TreeNode(rot, col, dropRow, score);
                root.children.add(child);

                if (best == null || score > best.score) {
                    best = new CandidateMove(rot, col, dropRow, score);
                }
            }
        }

        return best;
    }

    private double evaluateBoard(Board board, int linesCleared) {
        Tetromino.Type[][] g = board.getGrid();
        int[] columnHeights = new int[Board.COLS];
        int holes = 0;

        for (int c = 0; c < Board.COLS; c++) {
            boolean blockSeen = false;
            for (int r = 0; r < Board.ROWS; r++) {
                if (g[r][c] != null) {
                    if (!blockSeen) {
                        columnHeights[c] = Board.ROWS - r;
                        blockSeen = true;
                    }
                } else if (blockSeen) {
                    holes++;
                }
            }
        }

        int aggregateHeight = 0;
        int bumpiness = 0;
            for (int c = 0; c < Board.COLS; c++) {
            aggregateHeight += columnHeights[c];
            if (c < Board.COLS - 1) {
                bumpiness += Math.abs(columnHeights[c] - columnHeights[c + 1]);
            }
        }

        return (linesCleared * 760.0)
                - (aggregateHeight * 5.1)
                - (holes * 356.6)
                - (bumpiness * 18.4);
    }
}