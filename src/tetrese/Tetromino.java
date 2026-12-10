package tetrese;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Random;

public class Tetromino {
    public enum Type {
        I(Color.CYAN, new String[]{
            "....",
            "XXXX",
            "....",
            "...."
        }),
        J(Color.BLUE, new String[]{
            "X...",
            "XXX.",
            "....",
            "...."
        }),
        L(Color.ORANGE, new String[]{
            "..X.",
            "XXX.",
            "....",
            "...."
        }),
        O(Color.YELLOW, new String[]{
            ".XX.",
            ".XX.",
            "...."
        }),
        S(Color.GREEN, new String[]{
            ".XX.",
            "XX..",
            "...."
        }),
        T(new Color(160, 32, 240), new String[]{
            ".X..",
            "XXX.",
            "...."
        }),
        Z(Color.RED, new String[]{
            "XX..",
            ".XX.",
            "...."
        });

        public final Color color;
        public final int[][] baseGrid;

        Type(Color color, String[] rows) {
            this.color = color;
            this.baseGrid = new int[4][4];
            for (int r = 0; r < 4; r++) {
                String line = (r < rows.length) ? rows[r] : "....";
                for (int c = 0; c < 4; c++) {
                    this.baseGrid[r][c] = (c < line.length() && line.charAt(c) == 'X') ? 1 : 0;
                }
            }
        }
    }

    private static final Random RNG = new Random();

    private final Type type;
    private int[][] matrix;
    private int col;
    private int row;

    public Tetromino(Type type, int startCol, int startRow) {
        this.type = type;
        this.matrix = copyMatrix(type.baseGrid);
        this.col = startCol;
        this.row = startRow;
    }

    public static Tetromino randomPiece(int boardCols) {
        Type[] values = Type.values();
        Type chosen = values[RNG.nextInt(values.length)];
        return new Tetromino(chosen, boardCols / 2 - 2, 0);
    }

    public Tetromino copy() {
        Tetromino clone = new Tetromino(this.type, this.col, this.row);
        clone.matrix = copyMatrix(this.matrix);
        return clone;
    }

    public void rotateClockwise() {
        int[][] next = new int[4][4];
        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                next[c][3 - r] = matrix[r][c];
            }
        }
        matrix = next;
    }

    public void rotateCounterClockwise() {
        int[][] next = new int[4][4];
        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                next[3 - c][r] = matrix[r][c];
            }
        }
        matrix = next;
    }

    public void draw(Graphics2D g2, AssetLoader assets, int originX, int originY, int tileSize, float alpha) {
        Composite oldComposite = g2.getComposite();
        if (alpha < 1.0f) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        }

        BufferedImage tile = (assets != null) ? assets.getTile(type) : null;

        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                if (matrix[r][c] != 0 && row + r >= 0) {
                    int px = originX + (col + c) * tileSize;
                    int py = originY + (row + r) * tileSize;

                    if (tile != null) {
                        g2.drawImage(tile, px, py, tileSize, tileSize, null);
                    } else {
                        g2.setColor(type.color);
                        g2.fillRect(px + 1, py + 1, tileSize - 2, tileSize - 2);
                        g2.setColor(Color.WHITE);
                        g2.drawRect(px + 1, py + 1, tileSize - 2, tileSize - 2);
                    }
                }
            }
        }

        g2.setComposite(oldComposite);
    }

    private static int[][] copyMatrix(int[][] src) {
        int[][] dst = new int[4][4];
        for (int r = 0; r < 4; r++) {
            System.arraycopy(src[r], 0, dst[r], 0, 4);
        }
        return dst;
    }

    public Type getType() { return type; }
    public int[][] getMatrix() { return matrix; }
    public int getCol() { return col; }
    public int getRow() { return row; }
    public void setCol(int col) { this.col = col; }
    public void setRow(int row) { this.row = row; }
}