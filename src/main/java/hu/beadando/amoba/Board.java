package hu.beadando.amoba;

public class Board {

    private final int rows;
    private final int columns;
    private final CellState[][] cells;

    public Board(int rows, int columns) {
        if (rows < 5 || columns < 5 || columns > rows || rows > 25) {
            throw new IllegalArgumentException("Érvénytelen tábla méret");
        }
        this.rows = rows;
        this.columns = columns;
        this.cells = new CellState[rows][columns];
        clear();
    }

    public int getRows() {
        return rows;
    }

    public int getColumns() {
        return columns;
    }

    public CellState getCell(int row, int column) {
        return cells[row][column];
    }

    public void setCell(int row, int column, CellState state) {
        cells[row][column] = state;
    }

    public boolean isInside(int row, int column) {
        return row >= 0 && row < rows && column >= 0 && column < columns;
    }

    public boolean isEmpty(int row, int column) {
        return getCell(row, column) == CellState.EMPTY;
    }

    public void clear() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < columns; c++) {
                cells[r][c] = CellState.EMPTY;
            }
        }
    }
}
