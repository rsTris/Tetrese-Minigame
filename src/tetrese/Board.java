package tetrese;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

public class Board {
    public static final int COLS = 10;
    public static final int ROWS = 20;

    private final Tetromino.Type[][] grid = new Tetromino.Type[ROWS][COLS];

    public void clear() {
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                grid[r][c] = null;
            }
        }
    }

    public Board copy() {
        Board clone = new Board();
        for (int r = 0; r < ROWS; r++) {
            System.arraycopy(this.grid[r], 0, clone.grid[r], 0, COLS);
        }
        return clone;
    }

    public boolean isValidPosition(Tetromino piece, int targetCol, int targetRow) {
        int[][] m = piece.getMatrix();
        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                if (m[r][c] != 0) {
                    int newCol = targetCol + c;
                    int newRow = targetRow + r;

                    if (newCol < 0 || newCol >= COLS || newRow >= ROWS) {
                        return false;
                    }
                    if (newRow >= 0 && grid[newRow][newCol] != null) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    public void lockPiece(Tetromino piece) {
        int[][] m = piece.getMatrix();
        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                if (m[r][c] != 0) {
                    int gx = piece.getCol() + c;
                    int gy = piece.getRow() + r;
                    if (gy >= 0 && gy < ROWS && gx >= 0 && gx < COLS) {
                        grid[gy][gx] = piece.getType();
                    }
                }
            }
        }
    }

    public int clearFullLines() {
        int cleared = 0;
        for (int r = ROWS - 1; r >= 0; r--) {
            boolean full = true;
            for (int c = 0; c < COLS; c++) {
                if (grid[r][c] == null) {
                    full = false;
                    break;
                }
            }
            if (full) {
                cleared++;
                for (int rowAbove = r; rowAbove > 0; rowAbove--) {
                    System.arraycopy(grid[rowAbove - 1], 0, grid[rowAbove], 0, COLS);
                }
                for (int c = 0; c < COLS; c++) {
                    grid[0][c] = null;
                }
                r++;
            }
        }
        return cleared;
    }

    public Tetromino.Type[][] getGrid() {
        return grid;
    }

    public void draw(Graphics2D g2, AssetLoader assets, int originX, int originY, int tileSize) {
        g2.setColor(new Color(15, 18, 28, 190));
        g2.fillRect(originX, originY, COLS * tileSize, ROWS * tileSize);

        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                int px = originX + c * tileSize;
                int py = originY + r * tileSize;

                if (grid[r][c] != null) {
                    BufferedImage tile = (assets != null) ? assets.getTile(grid[r][c]) : null;
                    if (tile != null) {
                        g2.drawImage(tile, px, py, tileSize, tileSize, null);
                    } else {
                        g2.setColor(grid[r][c].color);
                        g2.fillRect(px + 1, py + 1, tileSize - 2, tileSize - 2);
                    }
                } else {
                    g2.setColor(new Color(255, 255, 255, 30));
                    g2.drawRect(px, py, tileSize, tileSize);
                }
            }
        }

        g2.setColor(Color.LIGHT_GRAY);
        g2.drawRect(originX, originY, COLS * tileSize, ROWS * tileSize);
    }
}