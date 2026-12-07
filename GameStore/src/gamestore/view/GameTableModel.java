package gamestore.view;

import gamestore.model.GameTitle;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;

/**
 * Supplies the game list to the JTable: columns, row count, cell values and
 * column types. Cells are read-only; editing happens through the form.
 */
public class GameTableModel extends AbstractTableModel {

    private final String[] columns = {"ID", "Title", "Platform", "Platform Detail", "Genre",
        "Developer", "List Price", "Final Price", "Multiplayer", "In Library"};
    private ArrayList<GameTitle> data = new ArrayList<>();

    /**
     * Replaces the rows and redraws the table.
     *
     * @param games the games to display
     */
    public void setGames(List<GameTitle> games) {
        data = new ArrayList<>(games);
        fireTableDataChanged();
    }

    /**
     * Returns the game shown in a model row.
     *
     * @param row the model row index
     * @return the game, or null if the index is out of range
     */
    public GameTitle getGameAt(int row) {
        return (row < 0 || row >= data.size()) ? null : data.get(row);
    }

    @Override
    public int getRowCount() { return data.size(); }

    @Override
    public int getColumnCount() { return columns.length; }

    @Override
    public String getColumnName(int column) { return columns[column]; }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        GameTitle g = data.get(rowIndex);
        switch (columnIndex) {
            case 0: return g.getId();
            case 1: return g.getTitle();
            case 2: return g.getPlatformName();
            case 3: return g.getPlatformDetail();
            case 4: return g.getGenre();
            case 5: return g.getDeveloper();
            case 6: return g.getRetailPrice();
            case 7: return g.calculateFinalPrice();   // polymorphic
            case 8: return g.isMultiplayer();
            case 9: return g.isOwned();
            default: return null;
        }
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        switch (columnIndex) {
            case 0: return Integer.class;
            case 6:
            case 7: return Double.class;
            case 8:
            case 9: return Boolean.class;
            default: return String.class;
        }
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) { return false; }
}
