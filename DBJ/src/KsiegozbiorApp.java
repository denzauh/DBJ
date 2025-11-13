import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class KsiegozbiorApp extends JFrame {
    private JTable tabela;
    private JTextField tytulField, autorField, rokField;
    private KsiazkaTableModel model;

    public KsiegozbiorApp() {
        super("📚 Księgozbiór — CRUD (Swing + JDBC)");

        tytulField = new JTextField(10);
        autorField = new JTextField(10);
        rokField = new JTextField(5);

        JButton dodajBtn = new JButton("Dodaj");
        JButton usunBtn = new JButton("Usuń");
        JButton aktualizujBtn = new JButton("Aktualizuj");

        JPanel panelInput = new JPanel();
        panelInput.add(new JLabel("Tytuł:"));
        panelInput.add(tytulField);
        panelInput.add(new JLabel("Autor:"));
        panelInput.add(autorField);
        panelInput.add(new JLabel("Rok:"));
        panelInput.add(rokField);
        panelInput.add(dodajBtn);
        panelInput.add(usunBtn);
        panelInput.add(aktualizujBtn);

        tabela = new JTable();
        odswiezTabele();

        add(panelInput, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        dodajBtn.addActionListener(e -> dodajKsiazke());
        usunBtn.addActionListener(e -> usunKsiazke());
        aktualizujBtn.addActionListener(e -> aktualizujKsiazke());

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(700, 400);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void dodajKsiazke() {
        String tytul = tytulField.getText();
        String autor = autorField.getText();
        String rokStr = rokField.getText();

        if (tytul.isEmpty() || autor.isEmpty() || rokStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Uzupełnij wszystkie pola!");
            return;
        }

        int rok = Integer.parseInt(rokStr);

        String sql = "INSERT INTO ksiazki (tytul, autor, rok_wydania) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, tytul);
            stmt.setString(2, autor);
            stmt.setInt(3, rok);
            stmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "Dodano książkę!");
            odswiezTabele();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Błąd: " + ex.getMessage());
        }
    }

    private void usunKsiazke() {
        int row = tabela.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Wybierz książkę do usunięcia!");
            return;
        }

        int id = (int) tabela.getValueAt(row, 0);

        String sql = "DELETE FROM ksiazki WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "Usunięto książkę!");
            odswiezTabele();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Błąd: " + ex.getMessage());
        }
    }

    private void aktualizujKsiazke() {
        int row = tabela.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Wybierz książkę do aktualizacji!");
            return;
        }

        int id = (int) tabela.getValueAt(row, 0);
        String tytul = tytulField.getText();
        String autor = autorField.getText();
        int rok = Integer.parseInt(rokField.getText());

        String sql = "UPDATE ksiazki SET tytul=?, autor=?, rok_wydania=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, tytul);
            stmt.setString(2, autor);
            stmt.setInt(3, rok);
            stmt.setInt(4, id);
            stmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "Zaktualizowano książkę!");
            odswiezTabele();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Błąd: " + ex.getMessage());
        }
    }

    private void odswiezTabele() {
        List<Ksiazka> lista = new ArrayList<>();
        String sql = "SELECT * FROM ksiazki";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                lista.add(new Ksiazka(
                        rs.getInt("id"),
                        rs.getString("tytul"),
                        rs.getString("autor"),
                        rs.getInt("rok_wydania")
                ));
            }

            model = new KsiazkaTableModel(lista);
            tabela.setModel(model);

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Błąd odczytu: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(KsiegozbiorApp::new);
    }
}
