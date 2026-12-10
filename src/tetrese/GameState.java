package tetrese;

public class GameState {
    public enum Phase {
        MENU,
        PLAYING,
        GAME_OVER
    }

    private Phase phase = Phase.MENU;
    private int score = 0;
    private int level = 1;
    private int linesCleared = 0;
    private int solverUsesRemaining = 3;

    public void resetForNewGame() {
        score = 0;
        level = 1;
        linesCleared = 0;
        solverUsesRemaining = 3;
        phase = Phase.PLAYING;
    }

    public void addLineClearScore(int lines) {
        if (lines <= 0) return;
        linesCleared += lines;

        // Classic multiplier scaling with current level
        int basePoints;
        switch (lines) {
            case 1 -> basePoints = 100;
            case 2 -> basePoints = 300;
            case 3 -> basePoints = 500;
            default -> basePoints = 800;
        }
        score += basePoints * level;
        level = 1 + (linesCleared / 10);
    }

    public int getDropDelayMs() {
        return Math.max(120, 700 - (level - 1) * 55);
    }

    public Phase getPhase() { return phase; }
    public void setPhase(Phase phase) { this.phase = phase; }
    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }
    public int getLevel() { return level; }
    public int getLinesCleared() { return linesCleared; }
    public int getSolverUsesRemaining() { return solverUsesRemaining; }

    public boolean consumeSolverUse() {
        if (solverUsesRemaining <= 0)return false;
        solverUsesRemaining--;
        return true;
    }
}

