import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Allows searching across all lost and found items by keyword (name, description, or location)
 * and filtering by item type.
 */
public class SearchItemsPanel extends JPanel {
    private final LostAndFoundService service;

    private JTextField keywordField;
    private JComboBox<String> typeFilterCombo;
    private DefaultTableModel tableModel;
    private JTable table;
    private JLabel resultCountLabel;
    private List<Item> displayedItems = new ArrayList<>();
    private String activeKeyword = "";

    public SearchItemsPanel(LostAndFoundService service) {
        this.service = service;
        buildUI();
        refreshData();
    }

    private void buildUI() {
        setLayout(new BorderLayout(0, 18));
        setBackground(UITheme.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        add(UITheme.createPageHeader(
                "Search Items",
                "Search lost and found records by item name, description, or location.",
                null
        ), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setOpaque(false);

        // Search Controls Card
        UITheme.RoundedPanel searchCard = new UITheme.RoundedPanel();
        searchCard.setLayout(new BorderLayout(12, 0));
        searchCard.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JPanel leftControls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftControls.setOpaque(false);

        JLabel searchLabel = new JLabel("Keyword:");
        searchLabel.setFont(UITheme.FONT_LABEL);
        searchLabel.setForeground(UITheme.TEXT_PRIMARY);

        keywordField = UITheme.createTextField();
        keywordField.setPreferredSize(new Dimension(260, 38));
        keywordField.addActionListener(e -> performSearch(true));

        typeFilterCombo = new JComboBox<>(new String[]{"All Types", "Lost Only", "Found Only"});
        typeFilterCombo.setFont(UITheme.FONT_BODY);
        typeFilterCombo.setPreferredSize(new Dimension(130, 38));
        typeFilterCombo.addActionListener(e -> performSearch(false));

        UITheme.RoundedButton searchBtn = new UITheme.RoundedButton("Search", UITheme.RoundedButton.Style.PRIMARY);
        searchBtn.addActionListener(e -> performSearch(true));

        UITheme.RoundedButton resetBtn = new UITheme.RoundedButton("Show All", UITheme.RoundedButton.Style.SECONDARY);
        resetBtn.addActionListener(e -> resetSearch());

        leftControls.add(searchLabel);
        leftControls.add(keywordField);
        leftControls.add(typeFilterCombo);
        leftControls.add(searchBtn);
        leftControls.add(resetBtn);

        UITheme.RoundedButton detailsBtn = new UITheme.RoundedButton("View Details", UITheme.RoundedButton.Style.SECONDARY);
        detailsBtn.addActionListener(e -> showSelectedDetails());

        searchCard.add(leftControls, BorderLayout.CENTER);
        searchCard.add(detailsBtn, BorderLayout.EAST);
        content.add(searchCard, BorderLayout.NORTH);

        // Results Table Card
        UITheme.RoundedPanel tableCard = new UITheme.RoundedPanel();
        tableCard.setLayout(new BorderLayout(0, 10));
        tableCard.setBorder(BorderFactory.createEmptyBorder(18, 20, 16, 20));

        String[] cols = {"Type", "ID", "Name", "Description", "Location", "Reported Date", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        JScrollPane scrollPane = UITheme.styleTable(table, 6, 0);
        table.getColumnModel().getColumn(0).setPreferredWidth(75);
        table.getColumnModel().getColumn(1).setPreferredWidth(55);
        table.getColumnModel().getColumn(2).setPreferredWidth(150);
        table.getColumnModel().getColumn(3).setPreferredWidth(240);
        table.getColumnModel().getColumn(4).setPreferredWidth(150);
        table.getColumnModel().getColumn(5).setPreferredWidth(110);
        table.getColumnModel().getColumn(6).setPreferredWidth(90);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    showSelectedDetails();
                }
            }
        });

        tableCard.add(scrollPane, BorderLayout.CENTER);

        resultCountLabel = new JLabel("Showing 0 matching items");
        resultCountLabel.setFont(UITheme.FONT_SMALL);
        resultCountLabel.setForeground(UITheme.TEXT_MUTED);
        tableCard.add(resultCountLabel, BorderLayout.SOUTH);

        content.add(tableCard, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);
    }

    private void performSearch(boolean explicitTrigger) {
        String keyword = keywordField.getText().trim();
        if (explicitTrigger && keyword.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a keyword to search (or click 'Show All' to view every item).",
                    "Keyword Required",
                    JOptionPane.WARNING_MESSAGE
            );
            keywordField.requestFocusInWindow();
            return;
        }
        activeKeyword = keyword;
        refreshData();

        if (explicitTrigger && displayedItems.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "No items matched \"" + keyword + "\".",
                    "No Matches",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    private void resetSearch() {
        keywordField.setText("");
        typeFilterCombo.setSelectedIndex(0);
        activeKeyword = "";
        refreshData();
    }

    public void refreshData() {
        List<Item> source = activeKeyword.isEmpty()
                ? service.getAllItems()
                : service.searchMatchingItems(activeKeyword);

        String filter = (String) typeFilterCombo.getSelectedItem();
        displayedItems = new ArrayList<>();
        for (Item item : source) {
            if ("Lost Only".equals(filter) && !"LOST".equalsIgnoreCase(item.getType())) {
                continue;
            }
            if ("Found Only".equals(filter) && !"FOUND".equalsIgnoreCase(item.getType())) {
                continue;
            }
            displayedItems.add(item);
        }

        tableModel.setRowCount(0);
        for (Item item : displayedItems) {
            tableModel.addRow(new Object[]{
                    item.getType(),
                    item.getId(),
                    item.getName(),
                    item.getDescription(),
                    item.getLocation(),
                    item.getReportedDate(),
                    item.getStatus()
            });
        }

        String suffix = activeKeyword.isEmpty() ? " (all records)" : " for \"" + activeKeyword + "\"";
        resultCountLabel.setText("Showing " + displayedItems.size() + " result"
                + (displayedItems.size() == 1 ? "" : "s") + suffix);
    }

    private void showSelectedDetails() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= displayedItems.size()) {
            JOptionPane.showMessageDialog(this, "Please select an item row first.", "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        UITheme.showItemDetailsDialog(this, displayedItems.get(row));
    }
}
