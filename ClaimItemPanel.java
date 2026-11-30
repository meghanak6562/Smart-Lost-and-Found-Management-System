import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Dedicated screen for claiming an OPEN found item either by entering its ID
 * or by selecting it from the live table of unclaimed found items.
 */
public class ClaimItemPanel extends JPanel {
    private final LostAndFoundService service;
    private final Runnable onDataChanged;

    private JTextField itemIdField;
    private DefaultTableModel tableModel;
    private JTable openFoundTable;
    private JLabel countLabel;
    private List<FoundItem> openFoundItems = new ArrayList<>();

    public ClaimItemPanel(LostAndFoundService service, Runnable onDataChanged) {
        this.service = service;
        this.onDataChanged = onDataChanged;
        buildUI();
        refreshData();
    }

    private void buildUI() {
        setLayout(new BorderLayout(0, 18));
        setBackground(UITheme.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        add(UITheme.createPageHeader(
                "Claim Found Item",
                "Enter a Found Item ID or select an open found item below to mark it as claimed.",
                null
        ), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setOpaque(false);

        // Top Card: Claim by ID
        UITheme.RoundedPanel claimFormCard = new UITheme.RoundedPanel();
        claimFormCard.setTopAccentColor(UITheme.CLAIMED_ACCENT);
        claimFormCard.setLayout(new BorderLayout(12, 0));
        claimFormCard.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JPanel formRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        formRow.setOpaque(false);

        JLabel idLabel = new JLabel("Found Item ID:");
        idLabel.setFont(UITheme.FONT_LABEL);
        idLabel.setForeground(UITheme.TEXT_PRIMARY);

        itemIdField = UITheme.createTextField();
        itemIdField.setPreferredSize(new Dimension(160, 38));
        itemIdField.addActionListener(e -> claimByEnteredId());

        UITheme.RoundedButton claimBtn = new UITheme.RoundedButton("Claim Found Item", UITheme.RoundedButton.Style.SUCCESS);
        claimBtn.addActionListener(e -> claimByEnteredId());

        UITheme.RoundedButton clearBtn = new UITheme.RoundedButton("Clear", UITheme.RoundedButton.Style.SECONDARY);
        clearBtn.addActionListener(e -> itemIdField.setText(""));

        formRow.add(idLabel);
        formRow.add(itemIdField);
        formRow.add(claimBtn);
        formRow.add(clearBtn);

        claimFormCard.add(formRow, BorderLayout.CENTER);
        content.add(claimFormCard, BorderLayout.NORTH);

        // Bottom Card: Open Found Items Table
        UITheme.RoundedPanel tableCard = new UITheme.RoundedPanel();
        tableCard.setLayout(new BorderLayout(0, 12));
        tableCard.setBorder(BorderFactory.createEmptyBorder(18, 20, 16, 20));

        JPanel tableHeaderRow = new JPanel(new BorderLayout());
        tableHeaderRow.setOpaque(false);
        JLabel tableTitle = new JLabel("Open Found Items Awaiting Claim");
        tableTitle.setFont(UITheme.FONT_SECTION_TITLE);
        tableTitle.setForeground(UITheme.NAVY_DARK);

        JLabel hint = new JLabel("Click a row to populate its ID above, or double-click to claim immediately");
        hint.setFont(UITheme.FONT_SMALL);
        hint.setForeground(UITheme.TEXT_MUTED);

        tableHeaderRow.add(tableTitle, BorderLayout.WEST);
        tableHeaderRow.add(hint, BorderLayout.EAST);
        tableCard.add(tableHeaderRow, BorderLayout.NORTH);

        String[] cols = {"ID", "Name", "Description", "Found Location", "Reported Date", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        openFoundTable = new JTable(tableModel);
        JScrollPane scrollPane = UITheme.styleTable(openFoundTable, 5, -1);
        openFoundTable.getColumnModel().getColumn(0).setPreferredWidth(55);
        openFoundTable.getColumnModel().getColumn(1).setPreferredWidth(160);
        openFoundTable.getColumnModel().getColumn(2).setPreferredWidth(250);
        openFoundTable.getColumnModel().getColumn(3).setPreferredWidth(160);
        openFoundTable.getColumnModel().getColumn(4).setPreferredWidth(115);
        openFoundTable.getColumnModel().getColumn(5).setPreferredWidth(95);

        openFoundTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = openFoundTable.getSelectedRow();
                if (row >= 0 && row < openFoundItems.size()) {
                    itemIdField.setText(String.valueOf(openFoundItems.get(row).getId()));
                }
            }
        });

        openFoundTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && openFoundTable.getSelectedRow() >= 0) {
                    claimByEnteredId();
                }
            }
        });

        tableCard.add(scrollPane, BorderLayout.CENTER);

        countLabel = new JLabel("0 open found items available");
        countLabel.setFont(UITheme.FONT_SMALL);
        countLabel.setForeground(UITheme.TEXT_MUTED);
        tableCard.add(countLabel, BorderLayout.SOUTH);

        content.add(tableCard, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);
    }

    public void refreshData() {
        openFoundItems = service.getOpenFoundItems();
        tableModel.setRowCount(0);
        for (FoundItem item : openFoundItems) {
            tableModel.addRow(new Object[]{
                    item.getId(),
                    item.getName(),
                    item.getDescription(),
                    item.getLocation(),
                    item.getReportedDate(),
                    item.getStatus()
            });
        }
        int total = openFoundItems.size();
        countLabel.setText(total + " open found item" + (total == 1 ? "" : "s") + " available to claim");
    }

    private void claimByEnteredId() {
        String raw = itemIdField.getText().trim();
        if (raw.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a Found Item ID or select an item from the table.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE
            );
            itemIdField.requestFocusInWindow();
            return;
        }

        int id;
        try {
            id = Integer.parseInt(raw);
            if (id <= 0) {
                throw new NumberFormatException("ID must be positive");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid positive whole number for the Found Item ID.",
                    "Invalid ID",
                    JOptionPane.ERROR_MESSAGE
            );
            itemIdField.requestFocusInWindow();
            return;
        }

        FoundItem target = findOpenItemById(id);
        if (target == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "No OPEN found item exists with ID " + id + ".",
                    "Item Not Found or Already Claimed",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Confirm claiming Found Item #" + target.getId()
                        + " (" + target.getName() + " - " + target.getLocation() + ")?",
                "Confirm Claim",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        if (service.markFoundItemClaimed(id)) {
            itemIdField.setText("");
            onDataChanged.run();
            JOptionPane.showMessageDialog(
                    this,
                    "Item #" + id + " (" + target.getName() + ") marked as CLAIMED.",
                    "Claim Successful",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "No open found item exists with ID " + id + ".",
                    "Claim Failed",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private FoundItem findOpenItemById(int id) {
        for (FoundItem item : openFoundItems) {
            if (item.getId() == id) {
                return item;
            }
        }
        return null;
    }
}
