import javax.swing.table.AbstractTableModel;
import java.util.List;

public class KsiazkaTableModel extends AbstractTableModel {
    private List<Ksiazka> ksiazki;
    private String[] kolumny = {"ID", "Tytuł", "Autor", "Rok wydania"};

    public KsiazkaTableModel(List<Ksiazka> ksiazki) {
        this.ksiazki = ksiazki;
    }

    @Override
    public int getRowCount() {
        return ksiazki.size();
    }

    @Override
    public int getColumnCount() {
        return kolumny.length;
    }

    @Override
    public String getColumnName(int column) {
        return kolumny[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Ksiazka k = ksiazki.get(rowIndex);
        switch (columnIndex) {
            case 0: return k.getId();
            case 1: return k.getTytul();
            case 2: return k.getAutor();
            case 3: return k.getRokWydania();
            default: return null;
        }
    }
}
