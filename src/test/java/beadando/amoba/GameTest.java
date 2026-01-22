package hu.beadando.amoba;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameTest {

    @Test
    void boardIsClearedOnReset() {
        Board board = new Board(10, 10);
        Game game = new Game(board);

        // játék indítás után középen X van
        int centerRow = board.getRows() / 2;
        int centerCol = board.getColumns() / 2;
        assertEquals(CellState.X, board.getCell(centerRow, centerCol));

        // reset után is középen X legyen, máshol üres
        game.reset();
        assertEquals(CellState.X, board.getCell(centerRow, centerCol));
        assertEquals(CellState.EMPTY, board.getCell(0, 0));
    }

    @Test
    void moveOutsideBoardIsRejected() {
        Board board = new Board(10, 10);
        Game game = new Game(board);

        Position outside = new Position(-1, -1);
        assertFalse(game.playerMove(outside));
    }
}
