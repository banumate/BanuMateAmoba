package hu.beadando.amoba;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Game {

    private final Board board;
    private final Random random = new Random();

    private boolean gameOver;
    private CellState winner = CellState.EMPTY;

    public Game(Board board) {
        this.board = board;
        reset();
    }

    public Board getBoard() {
        return board;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public CellState getWinner() {
        return winner;
    }

    public void reset() {
        board.clear();
        gameOver = false;
        winner = CellState.EMPTY;
        placeInitialX();
    }

    private void placeInitialX() {
        int centerRow = board.getRows() / 2;
        int centerCol = board.getColumns() / 2;
        board.setCell(centerRow, centerCol, CellState.X);
        checkWinFrom(centerRow, centerCol, CellState.X);
    }

    public boolean playerMove(Position pos) {
        if (gameOver) {
            return false;
        }
        int r = pos.getRow();
        int c = pos.getColumn();

        if (!board.isInside(r, c)) {
            return false;
        }
        if (!board.isEmpty(r, c)) {
            return false;
        }
        if (!hasNeighbor(r, c)) {
            return false;
        }

        board.setCell(r, c, CellState.X);
        checkWinFrom(r, c, CellState.X);
        return true;
    }

    public void computerMove() {
        if (gameOver) {
            return;
        }
        List<Position> candidates = new ArrayList<>();
        for (int r = 0; r < board.getRows(); r++) {
            for (int c = 0; c < board.getColumns(); c++) {
                if (board.isEmpty(r, c) && hasNeighbor(r, c)) {
                    candidates.add(new Position(r, c));
                }
            }
        }
        if (candidates.isEmpty()) {
            gameOver = true;
            return;
        }
        Position choice = candidates.get(random.nextInt(candidates.size()));
        board.setCell(choice.getRow(), choice.getColumn(), CellState.O);
        checkWinFrom(choice.getRow(), choice.getColumn(), CellState.O);
    }

    private boolean hasNeighbor(int row, int col) {
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                if (dr == 0 && dc == 0) {
                    continue;
                }
                int nr = row + dr;
                int nc = col + dc;
                if (board.isInside(nr, nc) && board.getCell(nr, nc) != CellState.EMPTY) {
                    return true;
                }
            }
        }
        return false;
    }

    private void checkWinFrom(int row, int col, CellState player) {
        if (hasFourInDirection(row, col, player, 1, 0)
                || hasFourInDirection(row, col, player, 0, 1)
                || hasFourInDirection(row, col, player, 1, 1)
                || hasFourInDirection(row, col, player, 1, -1)) {
            gameOver = true;
            winner = player;
        }
    }

    private boolean hasFourInDirection(int row, int col, CellState player, int dr, int dc) {
        int count = 1;

        count += countDirection(row, col, player, dr, dc);
        count += countDirection(row, col, player, -dr, -dc);

        return count >= 4;
    }

    private int countDirection(int row, int col, CellState player, int dr, int dc) {
        int count = 0;
        int r = row + dr;
        int c = col + dc;
        while (board.isInside(r, c) && board.getCell(r, c) == player) {
            count++;
            r += dr;
            c += dc;
        }
        return count;
    }
}
