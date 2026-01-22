package hu.beadando.amoba;

public class HighScoreRow {

    private final String playerName;
    private final int wins;

    public HighScoreRow(String playerName, int wins) {
        this.playerName = playerName;
        this.wins = wins;
    }

    public String getPlayerName() {
        return playerName;
    }

    public int getWins() {
        return wins;
    }
}
