
package navalstrike;

import java.awt.*;

public class GameBoard extends Panel {

    private final int SIZE = 10;

    private Button[][] cells = new Button[SIZE][SIZE];
    private boolean[][] ships = new boolean[SIZE][SIZE];
    private boolean[][] attacked = new boolean[SIZE][SIZE];

    // Interface for cell click events
    public interface CellClickListener {
        void onCellClick(int row, int col);
    }

    private CellClickListener cellClickListener;

    public GameBoard() {

        setLayout(new GridLayout(SIZE, SIZE, 2, 2));
        setBackground(Color.BLACK);

        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {

                final int r = row;
                final int c = col;

                Button cell = new Button("~");
                cell.setFont(new Font("Arial", Font.BOLD, 14));
                cell.setBackground(new Color(30, 100, 150));
                cell.setForeground(Color.WHITE);

                cell.setBackground(new Color(30, 100, 150));
                cell.setForeground(Color.WHITE);

                cells[row][col] = cell;

                cell.addActionListener(e -> {

                    if (cellClickListener != null) {
                        cellClickListener.onCellClick(r, c);
                    }
                });

                add(cell);
            }
        }
    }

    // Set cell click listener
    public void setCellClickListener(CellClickListener listener) {
        cellClickListener = listener;
    }

    // Place ship
    public boolean placeShip(int row, int col,
            int length, boolean horizontal) {

        for (int i = 0; i < length; i++) {

            int r = row + (horizontal ? 0 : i);
            int c = col + (horizontal ? i : 0);

            if (r < 0 || r >= SIZE || c < 0 || c >= SIZE) {
                return false;
            }

            if (ships[r][c]) {
                return false;
            }
        }

        for (int i = 0; i < length; i++) {

            int r = row + (horizontal ? 0 : i);
            int c = col + (horizontal ? i : 0);

            ships[r][c] = true;

            cells[r][c].setLabel("S");
            cells[r][c].setBackground(Color.GRAY);
        }

        return true;
    }

    // Check whether a ship exists
    public boolean isShipAt(int row, int col) {

        if (row < 0 || row >= SIZE ||
                col < 0 || col >= SIZE) {
            return false;
        }

        return ships[row][col];
    }

    // Check whether cell was already attacked
    public boolean isAlreadyAttacked(int row, int col) {

        if (row < 0 || row >= SIZE ||
                col < 0 || col >= SIZE) {
            return true;
        }

        return attacked[row][col];
    }

    // Mark cell as attacked
    public void markAttacked(int row, int col) {

        if (row >= 0 && row < SIZE &&
                col >= 0 && col < SIZE) {

            attacked[row][col] = true;
        }
    }

    // Update cell text
    public void setCell(int row, int col, String value) {

        if (row >= 0 && row < SIZE &&
                col >= 0 && col < SIZE) {

            cells[row][col].setLabel(value);
        }
    }

    // Update cell color
    public void setCellColor(int row, int col, Color color) {

        if (row >= 0 && row < SIZE &&
                col >= 0 && col < SIZE) {

            cells[row][col].setBackground(color);
        }
    }

    // Reset the complete board for a new game
    public void resetBoard() {

        for (int row = 0; row < SIZE; row++) {

            for (int col = 0; col < SIZE; col++) {

                // Remove all ships
                ships[row][col] = false;

                // Clear previous attacks
                attacked[row][col] = false;

                // Reset cell text
                cells[row][col].setLabel("~");

                // Restore original cell color
                cells[row][col].setBackground(
                        new Color(30, 100, 150));

                cells[row][col].setForeground(Color.WHITE);

                // Enable cell
                cells[row][col].setEnabled(true);
            }
        }

        repaint();
    }
}
