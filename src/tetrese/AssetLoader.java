package tetrese;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.EnumMap;
import java.util.Map;
import javax.imageio.ImageIO;

public class AssetLoader {
    private BufferedImage background;
    private BufferedImage titleLogo;
    private BufferedImage backgroundStart;
    private final Map<Tetromino.Type, BufferedImage> blockTiles = new EnumMap<>(Tetromino.Type.class);

    public AssetLoader(int tileSize) {
        try {
            File bgFile = new File("resources/backdrop.jpg");            
            if (bgFile.exists()) {
                background = ImageIO.read(bgFile);
            }
            File bgStartFile = new File("resources/backdrop-start.png");
            if (bgStartFile.exists()) {
                backgroundStart = ImageIO.read(bgStartFile);
            }
            loadSingleTile(Tetromino.Type.I, "resources/tetrominoes/I-single.png", tileSize);
            loadSingleTile(Tetromino.Type.J, "resources/tetrominoes/J-single.png", tileSize);
            loadSingleTile(Tetromino.Type.L, "resources/tetrominoes/L-single.png", tileSize);
            loadSingleTile(Tetromino.Type.O, "resources/tetrominoes/O-single.png", tileSize);
            loadSingleTile(Tetromino.Type.S, "resources/tetrominoes/S-single.png", tileSize);
            loadSingleTile(Tetromino.Type.T, "resources/tetrominoes/T-single.png", tileSize);
            loadSingleTile(Tetromino.Type.Z, "resources/tetrominoes/Z-single.png", tileSize);

            File logoFile = new File("resources/tetrese-text.png"); ///////////////////////////[TODO]
            if (logoFile.exists()) {
                titleLogo = ImageIO.read(logoFile);
            }
        } catch (IOException e) {
            System.err.println("Error loading assets: " + e.getMessage());
        }
    }

    private void loadSingleTile(Tetromino.Type type, String path, int tileSize) throws IOException {
        File file = new File(path);
        if (!file.exists()) {
            return;
        }

        BufferedImage rawTile = ImageIO.read(file);
        blockTiles.put(type, scaleImage(rawTile, tileSize, tileSize));
    }

    private BufferedImage scaleImage(BufferedImage src, int width, int height) {
        BufferedImage scaled = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = scaled.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.drawImage(src, 0, 0, width, height, null);
        g2.dispose();
        return scaled;
    }

    public BufferedImage getBackground() {
        return background;
    }

    public BufferedImage getTile(Tetromino.Type type) {
        return blockTiles.get(type);
    }
    public BufferedImage getTitleLogo() {
    return titleLogo;
    }
    public BufferedImage getBackgroundStart() {
        return backgroundStart;
    }
}