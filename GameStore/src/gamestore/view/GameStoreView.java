package gamestore.view;

import gamestore.model.GameTitle;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionListener;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableCellRenderer;

/**
 * The View: the main Swing window of the Indie Game Digital Storefront and
 * Library. It only displays data and captures user input. It contains no SQL
 * and no business logic; the Controller registers listeners and reads the
 * form values through the getter methods.
 */
public class GameStoreView extends JFrame {

    private static final String[] GENRES = {"Action", "Adventure", "Platformer", "Puzzle",
        "Racing", "Roguelike", "RPG", "Simulation", "Strategy", "Horror", "Other"};
    private static final String[] PLATFORMS = {"PC", "Console"};
    private static final String[] CONSOLES = {"Nintendo Switch", "PlayStation 5",
        "PlayStation 4", "Xbox Series X|S", "Xbox One"};

    private static final Color HEADER_BG = new Color(36, 28, 61);
    private static final Color ACCENT = new Color(124, 92, 219);

    // Input components
    private final JTextField txtTitle = new JTextField(18);
    private final JTextField txtDeveloper = new JTextField(18);
    private final JComboBox<String> cmbGenre = new JComboBox<>(GENRES);
    private final JComboBox<String> cmbPlatform = new JComboBox<>(PLATFORMS);
    private final JTextField txtMinRam = new JTextField(6);
    private final JComboBox<String> cmbConsole = new JComboBox<>(CONSOLES);
    private final JTextField txtPrice = new JTextField(8);
    private final JCheckBox chkMultiplayer = new JCheckBox("Multiplayer supported");
    private final JCheckBox chkOwned = new JCheckBox("Owned (in my library)");

    // Action buttons
    private final JButton btnAdd = new JButton("Add");
    private final JButton btnUpdate = new JButton("Update");
    private final JButton btnDelete = new JButton("Delete");
    private final JButton btnClear = new JButton("Clear");
    private final JButton btnRefresh = new JButton("Refresh");

    // Display
    private final GameTableModel tableModel = new GameTableModel();
    private final JTable table = new JTable(tableModel);
    private final JLabel lblStatus = new JLabel(" ");

    /** Builds the window and lays out all components. */
    public GameStoreView() {
        super("Indie Game Digital Storefront & Library");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        add(buildHeader(), BorderLayout.NORTH);
        add(buildFormPanel(), BorderLayout.WEST);
        add(buildTablePanel(), BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);

        cmbPlatform.addActionListener(e -> updatePlatformFields());
        updatePlatformFields();

        setSize(1180, 560);
        setMinimumSize(new Dimension(980, 520));
        setLocationRelativeTo(null);
    }

    // ------------------------------------------------------------------
    // Layout helpers
    // ------------------------------------------------------------------

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(HEADER_BG);
        header.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        JLabel title = new JLabel("INDIE GAME STOREFRONT & LIBRARY");
        title.setForeground(Color.WHITE);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        JLabel sub = new JLabel("Browse, add, update and remove games");
        sub.setForeground(new Color(200, 190, 235));
        header.add(title, BorderLayout.NORTH);
        header.add(sub, BorderLayout.SOUTH);
        return header;
    }

    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 6),
                BorderFactory.createTitledBorder("Game Details")));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        addRow(panel, gbc, row++, "Title:", txtTitle);
        addRow(panel, gbc, row++, "Developer:", txtDeveloper);
        addRow(panel, gbc, row++, "Genre:", cmbGenre);
        addRow(panel, gbc, row++, "Platform:", cmbPlatform);
        addRow(panel, gbc, row++, "Min RAM (GB):", txtMinRam);
        addRow(panel, gbc, row++, "Console:", cmbConsole);
        addRow(panel, gbc, row++, "List Price ($):", txtPrice);

        gbc.gridx = 1; gbc.gridy = row++;
        panel.add(chkMultiplayer, gbc);
        gbc.gridy = row++;
        panel.add(chkOwned, gbc);

        JPanel buttons = new JPanel(new GridLayout(2, 3, 6, 6));
        for (JButton b : new JButton[] {btnAdd, btnUpdate, btnDelete, btnClear, btnRefresh}) {
            b.setFocusPainted(false);
            buttons.add(b);
        }
        btnAdd.setBackground(ACCENT);
        btnAdd.setForeground(Color.WHITE);
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        gbc.insets = new Insets(14, 8, 5, 8);
        panel.add(buttons, gbc);

        return panel;
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label,
                        java.awt.Component field) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0; gbc.gridwidth = 1;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        panel.add(field, gbc);
    }

    private JScrollPane buildTablePanel() {
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setRowHeight(22);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer money = new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                setText(value instanceof Double ? String.format("$%.2f", (Double) value) : "");
                setHorizontalAlignment(SwingConstants.RIGHT);
            }
        };
        table.setDefaultRenderer(Double.class, money);

        int[] widths = {40, 150, 70, 120, 90, 120, 75, 75, 85, 70};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(10, 6, 10, 10),
                BorderFactory.createTitledBorder("Store Catalog & Library")));
        return scroll;
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBorder(BorderFactory.createEmptyBorder(4, 14, 8, 14));
        bar.add(lblStatus, BorderLayout.WEST);
        return bar;
    }

    /** Enables the RAM field for PC games and the console box for console games. */
    private void updatePlatformFields() {
        boolean pc = "PC".equals(cmbPlatform.getSelectedItem());
        txtMinRam.setEnabled(pc);
        cmbConsole.setEnabled(!pc);
    }

    // ------------------------------------------------------------------
    // Listener registration (the Controller attaches its handlers here)
    // ------------------------------------------------------------------

    /** @param l listener for the Add button */
    public void addAddListener(ActionListener l) { btnAdd.addActionListener(l); }

    /** @param l listener for the Update button */
    public void addUpdateListener(ActionListener l) { btnUpdate.addActionListener(l); }

    /** @param l listener for the Delete button */
    public void addDeleteListener(ActionListener l) { btnDelete.addActionListener(l); }

    /** @param l listener for the Clear button */
    public void addClearListener(ActionListener l) { btnClear.addActionListener(l); }

    /** @param l listener for the Refresh button */
    public void addRefreshListener(ActionListener l) { btnRefresh.addActionListener(l); }

    /** @param l listener notified when the selected table row changes */
    public void addSelectionListener(ListSelectionListener l) {
        table.getSelectionModel().addListSelectionListener(l);
    }

    // ------------------------------------------------------------------
    // Getters that capture the user's input (raw text, no validation here)
    // ------------------------------------------------------------------

    /** @return the title text field contents */
    public String getTitleInput() { return txtTitle.getText(); }

    /** @return the developer text field contents */
    public String getDeveloperInput() { return txtDeveloper.getText(); }

    /** @return the selected genre */
    public String getGenreInput() { return (String) cmbGenre.getSelectedItem(); }

    /** @return the selected platform ("PC" or "Console") */
    public String getPlatformInput() { return (String) cmbPlatform.getSelectedItem(); }

    /** @return the minimum RAM text */
    public String getMinRamInput() { return txtMinRam.getText(); }

    /** @return the selected console name */
    public String getConsoleInput() { return (String) cmbConsole.getSelectedItem(); }

    /** @return the price text */
    public String getPriceInput() { return txtPrice.getText(); }

    /** @return true if the multiplayer box is ticked */
    public boolean isMultiplayerSelected() { return chkMultiplayer.isSelected(); }

    /** @return true if the owned box is ticked */
    public boolean isOwnedSelected() { return chkOwned.isSelected(); }

    /**
     * Returns the game in the selected table row.
     *
     * @return the selected game, or null if no row is selected
     */
    public GameTitle getSelectedGame() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        return tableModel.getGameAt(table.convertRowIndexToModel(viewRow));
    }

    // ------------------------------------------------------------------
    // Display updates requested by the Controller
    // ------------------------------------------------------------------

    /**
     * Shows a list of games in the table.
     *
     * @param games the games to display
     */
    public void setGames(List<GameTitle> games) { tableModel.setGames(games); }

    /**
     * Copies a game's values into the input form.
     *
     * @param g the game to show
     */
    public void showGame(GameTitle g) {
        txtTitle.setText(g.getTitle());
        txtDeveloper.setText(g.getDeveloper());
        cmbGenre.setSelectedItem(g.getGenre());
        cmbPlatform.setSelectedItem(g.getPlatformName());
        if ("PC".equals(g.getPlatformName())) {
            txtMinRam.setText(g.getPlatformDetailValue());
        } else {
            cmbConsole.setSelectedItem(g.getPlatformDetailValue());
        }
        txtPrice.setText(String.format("%.2f", g.getRetailPrice()));
        chkMultiplayer.setSelected(g.isMultiplayer());
        chkOwned.setSelected(g.isOwned());
    }

    /** Resets every input to its default and clears the table selection. */
    public void clearForm() {
        txtTitle.setText("");
        txtDeveloper.setText("");
        cmbGenre.setSelectedIndex(0);
        cmbPlatform.setSelectedIndex(0);
        txtMinRam.setText("");
        cmbConsole.setSelectedIndex(0);
        txtPrice.setText("");
        chkMultiplayer.setSelected(false);
        chkOwned.setSelected(false);
        table.clearSelection();
        txtTitle.requestFocusInWindow();
    }

    /**
     * Shows a message in the status bar.
     *
     * @param text the text to display
     */
    public void setStatus(String text) { lblStatus.setText(text); }
}
