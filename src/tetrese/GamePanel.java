package tetrese;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.image.BufferedImage;

public class GamePanel extends JPanel implements KeyListener {
    private static final int TILE_SIZE=28;
    private static final int BOARD_X=180;
    private static final int BOARD_Y=30;

    private final AssetLoader assets=new AssetLoader(TILE_SIZE);
    private final Board board=new Board();
    private final GameState state=new GameState();
    private final SolverTree solver=new SolverTree();
    private final Timer gameTimer;

    private Tetromino currentPiece;
    private Tetromino nextPiece;
    private Tetromino solverPreviewPiece;
    private String statusWarning="";

    public GamePanel(){
        setPreferredSize(new Dimension(640, 620));
        setFocusable(true);
        addKeyListener(this);

        nextPiece=Tetromino.randomPiece(Board.COLS);

        gameTimer=new Timer(state.getDropDelayMs(), e -> tick());
        gameTimer.start();
    }

    private void startNewGame(){
        board.clear();
        state.resetForNewGame();
        statusWarning="";
        currentPiece=Tetromino.randomPiece(Board.COLS);
        nextPiece=Tetromino.randomPiece(Board.COLS);
        solverPreviewPiece=null;
        gameTimer.setDelay(state.getDropDelayMs());
    }

    private void tick(){
        if(state.getPhase() != GameState.Phase.PLAYING || currentPiece == null){
            repaint();
            return;
        }

        if(board.isValidPosition(currentPiece, currentPiece.getCol(), currentPiece.getRow() + 1)){
            currentPiece.setRow(currentPiece.getRow() + 1);
        } else {
            lockAndSpawnNext();
        }
        repaint();
    }

    private void lockAndSpawnNext(){
        board.lockPiece(currentPiece);
        int cleared=board.clearFullLines();
        state.addLineClearScore(cleared);
        gameTimer.setDelay(state.getDropDelayMs());

        solverPreviewPiece=null;
        currentPiece=nextPiece;
        nextPiece=Tetromino.randomPiece(Board.COLS);

        if(!board.isValidPosition(currentPiece, currentPiece.getCol(), currentPiece.getRow())){
            state.setPhase(GameState.Phase.GAME_OVER);
        }
    }

    private void triggerSolverPreview(){
        if(currentPiece == null){
            return;
        }
        if(!state.consumeSolverUse()){
            statusWarning="No solver uses remaining!";
            return;
        }

        SolverTree.CandidateMove best=solver.findBestPlacement(board, currentPiece);
        if(best != null){
            Tetromino preview=currentPiece.copy();
            for (int i=0; i < best.rotationIndex; i++){
                preview.rotateClockwise();
            }
            preview.setCol(best.targetCol);
            preview.setRow(best.targetRow);
            solverPreviewPiece=preview;
            statusWarning="";
        }
    }

    @Override
    protected void paintComponent(Graphics g){
        super.paintComponent(g);
        Graphics2D g2=(Graphics2D) g;

        if(assets.getBackground() != null){
            g2.drawImage(assets.getBackground(), 0, 0, getWidth(), getHeight(), null);
        }

        board.draw(g2, assets, BOARD_X, BOARD_Y, TILE_SIZE);

        if(state.getPhase() == GameState.Phase.MENU){
            drawMenuOverlay(g2);
        } else {
            if(solverPreviewPiece != null){
                solverPreviewPiece.draw(g2, assets, BOARD_X, BOARD_Y, TILE_SIZE, 0.5f);
            }
            if(currentPiece != null){
                currentPiece.draw(g2, assets, BOARD_X, BOARD_Y, TILE_SIZE, 1.0f);
            }
            drawHud(g2);

            if(state.getPhase() == GameState.Phase.GAME_OVER){
                drawGameOverOverlay(g2);
            }
        }
    }

    private void drawMenuOverlay(Graphics2D g2){
        if(assets.getBackground() != null){
            g2.drawImage(assets.getBackgroundStart(), 0, 0, getWidth(), getHeight(), null);
        }

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 18));
        g2.drawString("Press SPACE to Start", BOARD_X + 52, BOARD_Y + 210);

        g2.setColor(Color.WHITE);
        g2.drawString("Arrows: Move/Rotate | Space: Drop | S: Solver", 130, BOARD_Y + 580);


        BufferedImage logo=assets.getTitleLogo(); 
                int logoWidth=Board.COLS * TILE_SIZE - 20;
                int logoHeight=(int) ((double) logo.getHeight() / logo.getWidth() * logoWidth);
                int logoX=BOARD_X + (Board.COLS * TILE_SIZE - logoWidth) / 2;
                int logoY=BOARD_Y + 30;
                g2.drawImage(logo, logoX, logoY, logoWidth, logoHeight, null);
    }
    private void drawHud(Graphics2D g2){
        int leftX=25;
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 16));
        g2.drawString("SCORE: " + state.getScore(), leftX, 70);
        g2.drawString("LEVEL: " + state.getLevel(), leftX, 105);
        g2.drawString("LINES: " + state.getLinesCleared(), leftX, 140);

        int rightX=BOARD_X + Board.COLS * TILE_SIZE + 25;
        g2.drawString("NEXT", rightX, 70);
        if(nextPiece != null){
            Tetromino previewNext=nextPiece.copy();
            previewNext.setCol(0);
            previewNext.setRow(0);
            previewNext.draw(g2, assets, rightX, 85, TILE_SIZE - 4, 1.0f);
        }

        g2.drawString("SOLVER (S)", rightX, 230);
        g2.drawString("Remaining: " + state.getSolverUsesRemaining(), rightX, 255);

        if (!statusWarning.isEmpty()) {
            g2.setFont(new Font("SansSerif", Font.BOLD, 14));
            g2.setColor(Color.WHITE);
            int boardCenterX=BOARD_X + (Board.COLS * TILE_SIZE) / 2;
            int textWidth=g2.getFontMetrics().stringWidth(statusWarning);
            int warningX=boardCenterX - (textWidth / 2);
            g2.drawString(statusWarning, warningX, BOARD_Y + 580);
        }
    }

    private void drawGameOverOverlay(Graphics2D g2){
        g2.setColor(new Color(0, 0, 0, 185)); //this is black
        g2.fillRect(BOARD_X + 15, BOARD_Y + 140, Board.COLS * TILE_SIZE - 30, 190);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 24));
        g2.drawString("GAME OVER!", BOARD_X + 60, BOARD_Y + 180);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 16));
        g2.drawString("Score: " + state.getScore(), BOARD_X + 85, BOARD_Y + 215);
        g2.drawString("Level: " + state.getLevel(), BOARD_X + 85, BOARD_Y + 240);
        g2.drawString("Lines: " + state.getLinesCleared(), BOARD_X + 85, BOARD_Y + 265);
        g2.drawString("Press SPACE to Play Again", BOARD_X + 45, BOARD_Y + 305);
    }

    @Override
    public void keyPressed(KeyEvent e){
        int code=e.getKeyCode();

        if(state.getPhase() == GameState.Phase.MENU || state.getPhase() == GameState.Phase.GAME_OVER){
            if(code == KeyEvent.VK_SPACE){
                startNewGame();
                repaint();
            }
            return;
        }

        if(currentPiece == null){
            return;
        }

        switch (code){
            case KeyEvent.VK_LEFT -> {
                if(board.isValidPosition(currentPiece, currentPiece.getCol() - 1, currentPiece.getRow())){
                    currentPiece.setCol(currentPiece.getCol() - 1);
                    statusWarning="";
                } else {
                    statusWarning="Invalid move: Left border/block";
                }
            }
            case KeyEvent.VK_RIGHT -> {
                if(board.isValidPosition(currentPiece, currentPiece.getCol() + 1, currentPiece.getRow())){
                    currentPiece.setCol(currentPiece.getCol() + 1);
                    statusWarning="";
                } else {
                    statusWarning="Invalid move: Right border/block";
                }
            }
            case KeyEvent.VK_DOWN -> {
                if(board.isValidPosition(currentPiece, currentPiece.getCol(), currentPiece.getRow() + 1)){
                    currentPiece.setRow(currentPiece.getRow() + 1);
                    statusWarning="";
                }
            }
            case KeyEvent.VK_UP -> {
                currentPiece.rotateClockwise();
                if(!board.isValidPosition(currentPiece, currentPiece.getCol(), currentPiece.getRow())){
                    currentPiece.rotateCounterClockwise();
                    statusWarning="Invalid rotation: Blocked";
                } else {
                    statusWarning="";
                }
            }
            case KeyEvent.VK_SPACE -> {
                while (board.isValidPosition(currentPiece, currentPiece.getCol(), currentPiece.getRow() + 1)){
                    currentPiece.setRow(currentPiece.getRow() + 1);
                }
                lockAndSpawnNext();
            }
            case KeyEvent.VK_S -> triggerSolverPreview();
        }
        repaint();
    }

    @Override
    public void keyReleased(KeyEvent e){}

    @Override
    public void keyTyped(KeyEvent e){}
}
