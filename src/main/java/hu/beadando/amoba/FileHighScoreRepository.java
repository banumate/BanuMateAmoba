package hu.beadando.amoba;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FileHighScoreRepository {

    private static final String FILE_NAME = "highscore.txt";

    public void incrementWin(String playerName) {
        Map<String, Integer> scores = loadScores();
        int current = scores.getOrDefault(playerName, 0);
        scores.put(playerName, current + 1);
        saveScores(scores);
    }

    public List<HighScoreRow> getHighScores() {
        Map<String, Integer> scores = loadScores();
        List<HighScoreRow> result = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : scores.entrySet()) {
            result.add(new HighScoreRow(entry.getKey(), entry.getValue()));
        }
        result.sort(Comparator.comparingInt(HighScoreRow::getWins).reversed()
                .thenComparing(HighScoreRow::getPlayerName));
        return result;
    }

    private Map<String, Integer> loadScores() {
        Map<String, Integer> scores = new HashMap<>();
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            return scores;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(";", 2);
                if (parts.length == 2) {
                    String name = parts[0];
                    int wins = Integer.parseInt(parts[1]);
                    scores.put(name, wins);
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Nem sikerült beolvasni a highscore fájlt: " + e.getMessage());
        }
        return scores;
    }

    private void saveScores(Map<String, Integer> scores) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (Map.Entry<String, Integer> entry : scores.entrySet()) {
                writer.write(entry.getKey() + ";" + entry.getValue());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Nem sikerült menteni a highscore fájlt: " + e.getMessage());
        }
    }
}
