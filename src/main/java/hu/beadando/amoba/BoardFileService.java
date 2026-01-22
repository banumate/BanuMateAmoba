package hu.beadando.amoba;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class BoardFileService {

    public void saveBoard(Board board, String fileName) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            writer.write(board.getRows() + ";" + board.getColumns());
            writer.newLine();

            for (int r = 0; r < board.getRows(); r++) {
                StringBuilder line = new StringBuilder();
                for (int c = 0; c < board.getColumns(); c++) {
                    CellState state = board.getCell(r, c);
                    char ch = switch (state) {
                        case X -> 'X';
                        case O -> 'O';
                        case EMPTY -> '.';
                    };
                    line.append(ch);
                }
                writer.write(line.toString());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Nem sikerült menteni a táblát: " + e.getMessage());
        }
    }

    public void loadBoard(Board board, String fileName) {
        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String header = reader.readLine();
            if (header == null) {
                return;
            }
            String[] parts = header.split(";");
            int rows = Integer.parseInt(parts[0]);
            int cols = Integer.parseInt(parts[1]);

            if (rows != board.getRows() || cols != board.getColumns()) {
                System.err.println("A fájl mérete nem egyezik a jelenlegi táblával.");
                return;
            }

            for (int r = 0; r < rows; r++) {
                String line = reader.readLine();
                if (line == null || line.length() < cols) {
                    break;
                }
                for (int c = 0; c < cols; c++) {
                    char ch = line.charAt(c);
                    CellState state = switch (ch) {
                        case 'X' -> CellState.X;
                        case 'O' -> CellState.O;
                        default -> CellState.EMPTY;
                    };
                    board.setCell(r, c, state);
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Nem sikerült beolvasni a táblát: " + e.getMessage());
        }
    }
}
