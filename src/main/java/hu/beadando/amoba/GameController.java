package hu.beadando.amoba;

import java.util.Scanner;

public class GameController {

    private static final int DEFAULT_ROWS = 10;
    private static final int DEFAULT_COLUMNS = 10;

    private final Scanner scanner = new Scanner(System.in);
    private final Game game;
    private final FileHighScoreRepository highScoreRepository = new FileHighScoreRepository();
    private final BoardFileService boardFileService = new BoardFileService();
    private String playerName;

    public GameController() {
        Board board = new Board(DEFAULT_ROWS, DEFAULT_COLUMNS);
        game = new Game(board);
    }

    public void start() {
        System.out.println("Üdv a BanuMateAmoba játékban!");

        System.out.print("Add meg a neved: ");
        playerName = scanner.nextLine().trim();
        if (playerName.isEmpty()) {
            playerName = "Játékos";
        }

        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("1 - Új játék indítása");
            System.out.println("2 - High score tábla megjelenítése");
            System.out.println("3 - Jelenlegi tábla mentése fájlba");
            System.out.println("4 - Tábla betöltése fájlból");
            System.out.println("q - Kilépés");
            System.out.print("Választás: ");
            String choice = scanner.nextLine().trim().toLowerCase();

            switch (choice) {
                case "1" -> playSingleGame();
                case "2" -> printHighScoreTable();
                case "3" -> saveBoardToFile();
                case "4" -> loadBoardFromFile();
                case "q" -> {
                    System.out.println("Viszlát!");
                    running = false;
                }
                default -> System.out.println("Érvénytelen választás.");
            }
        }
    }

    private void playSingleGame() {
        game.reset();
        System.out.println("Szia, " + playerName + "! Te vagy az X, a gép az O.");
        System.out.println("A játék akkor ér véget, ha valaki 4-et kirak vízszintesen, függőlegesen vagy átlósan.");
        System.out.println("Lépés formátuma: oszlop betű + sor szám (pl. b3).");

        while (!game.isGameOver()) {
            printBoard();

            System.out.print("Add meg a lépésed (vagy 'q' kilépéshez): ");
            String input = scanner.nextLine().trim().toLowerCase();
            if ("q".equals(input)) {
                System.out.println("Kiléptél a játékból.");
                return;
            }

            try {
                Position pos = parseInput(input);
                if (!game.playerMove(pos)) {
                    System.out.println("Érvénytelen lépés, próbáld újra!");
                    continue;
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Hibás formátum, használd pl.: b3");
                continue;
            }

            if (game.isGameOver()) {
                break;
            }

            System.out.println("Gép (O) lép...");
            game.computerMove();
        }

        printBoard();
        if (game.getWinner() == CellState.X) {
            System.out.println("Gratulálok, nyertél!");
            highScoreRepository.incrementWin(playerName);
        } else if (game.getWinner() == CellState.O) {
            System.out.println("A gép nyert.");
        } else {
            System.out.println("Döntetlen.");
        }
    }

    private void printHighScoreTable() {
        System.out.println("High score tábla:");
        var rows = highScoreRepository.getHighScores();
        if (rows.isEmpty()) {
            System.out.println("Még nincs egyetlen győzelem sem.");
            return;
        }
        int rank = 1;
        for (HighScoreRow row : rows) {
            System.out.println(rank + ". " + row.getPlayerName() + " - " + row.getWins() + " győzelem");
            rank++;
        }
    }

    private void saveBoardToFile() {
        System.out.print("Add meg a fájl nevét (pl. board.txt): ");
        String fileName = scanner.nextLine().trim();
        if (fileName.isEmpty()) {
            System.out.println("Nem adtál meg fájlnevet.");
            return;
        }
        boardFileService.saveBoard(game.getBoard(), fileName);
        System.out.println("Tábla elmentve: " + fileName);
    }

    private void loadBoardFromFile() {
        System.out.print("Add meg a fájl nevét (pl. board.txt): ");
        String fileName = scanner.nextLine().trim();
        if (fileName.isEmpty()) {
            System.out.println("Nem adtál meg fájlnevet.");
            return;
        }
        boardFileService.loadBoard(game.getBoard(), fileName);
        System.out.println("Tábla betöltve (ha a fájl létezett és megfelelő volt).");
    }

    private void printBoard() {
        Board board = game.getBoard();
        int rows = board.getRows();
        int cols = board.getColumns();

        System.out.print("   ");
        for (int c = 0; c < cols; c++) {
            char colChar = (char) ('a' + c);
            System.out.print(colChar + " ");
        }
        System.out.println();

        for (int r = 0; r < rows; r++) {
            if (r + 1 < 10) {
                System.out.print(" " + (r + 1) + " ");
            } else {
                System.out.print((r + 1) + " ");
            }
            for (int c = 0; c < cols; c++) {
                CellState state = board.getCell(r, c);
                char ch = switch (state) {
                    case X -> 'X';
                    case O -> 'O';
                    case EMPTY -> '.';
                };
                System.out.print(ch + " ");
            }
            System.out.println();
        }
    }

    private Position parseInput(String input) {
        if (input.length() < 2) {
            throw new IllegalArgumentException("Túl rövid input");
        }
        char colChar = input.charAt(0);
        if (colChar < 'a' || colChar > 'z') {
            throw new IllegalArgumentException("Oszlopnak betűnek kell lennie");
        }
        int col = colChar - 'a';

        String rowPart = input.substring(1);
        int row = Integer.parseInt(rowPart) - 1;

        return new Position(row, col);
    }
}
