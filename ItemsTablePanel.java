import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Displays Lost Items or Found Items in a styled JTable with details viewing
 * and (for Found Items) direct claim capability.
 */
public class ItemsTablePanel extends JPanel {
    public enum Mode { LOST, FOUND }

    private final Mode mode;
    private final LostAndFoundService service;
    private final Runnable onDataChanged;
    private final Consumer<String> navigateTo;

    private DefaultTableModel tableModel;
    private JTable table;
    private JLabel countLabel;
    private List<? extends Item> currentItems = new ArrayList<>();

    public ItemsTablePanel(Mode mode, LostAndFoundService service,
                           Runnable onDataChanged, Consumer<String> navigateTo) {
        this.mode = mode;
        this.service = service;
        this.onDataChanged = onDataChanged;
        this.navigateTo = navigateTo;
        buildUI();
        refreshData();
    }

    private void buildUI() {
        setLayout(new BorderLayout(0, 18));
        setBackground(UITheme.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        boolean isLost = (mode == Mode.LOST);

        JPanel topButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        topButtons.setOpaque(false);

        UITheme.RoundedButton detailsBtn = new UITheme.RoundedButton("View Details", UITheme.RoundedButton.Style.SECONDARY);
        detailsBtn.addActionListener(e -> showSelectedDetails());
        topButtons.add(detailsBtn);

        if (!isLost) {
            UITheme.RoundedButton claimBtn = new UITheme.RoundedButton("Claim Selected", UITheme.RoundedButton.Style.SUCCESS);
            claimBtn.addActionListener(e -> claimSelectedFoundItem());
            topButtons.add(claimBtn);
        }

        UITheme.RoundedButton addNewBtn = new UITheme.RoundedButton(
                isLost ? "+ Report Lost Item" : "+ Report Found Item",
                UITheme.RoundedButton.Style.PRIMARY
        );
        addNewBtn.addActionListener(e -> navigateTo.accept(
                isLost ? SmartLostAndFoundFrame.CARD_REPORT_LOST : SmartLostAndFoundFrame.CARD_REPORT_FOUND
        ));
        topButtons.add(addNewBtn);

        add(UITheme.createPageHeader(
                isLost ? "Lost Items" : "Found Items",
                isLost
                        ? "All reported lost items stored in the system."
                        : "All reported found items. Select an OPEN item to mark it as claimed.",
                topButtons
        ), BorderLayout.NORTH);

        UITheme.RoundedPanel tableCard = new UITheme.RoundedPanel();
        tableCard.setLayout(new BorderLayout(0, 12));
        tableCard.setBorder(BorderFactory.createEmptyBorder(18, 20, 16, 20));

        String[] columns = {"ID", "Name", "Description", "Location", "Reported Date", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        JScrollPane scrollPane = UITheme.styleTable(table, 5, -1);
        table.getColumnModel().getColumn(0).setPreferredWidth(55);
        table.getColumnModel().getColumn(1).setPreferredWidth(160);
        table.getColumnModel().getColumn(2).setPreferredWidth(260);
        table.getColumnModel().getColumn(3).setPreferredWidth(160);
        table.getColumnModel().getColumn(4).setPreferredWidth(115);
        table.getColumnModel().getColumn(5).setPreferredWidth(95);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    showSelectedDetails();
                }
            }
        });

        tableCard.add(scrollPane, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        countLabel = new JLabel("Showing 0 items");
        countLabel.setFont(UITheme.FONT_SMALL);
        countLabel.setForeground(UITheme.TEXT_MUTED);

        JLabel tipLabel = new JLabel("Tip: Double-click a row to inspect the full description");
        tipLabel.setFont(UITheme.FONT_SMALL);
        tipLabel.setForeground(UITheme.TEXT_MUTED);

        footer.add(countLabel, BorderLayout.WEST);
        footer.add(tipLabel, BorderLayout.EAST);
        tableCard.add(footer, BorderLayout.SOUTH);

        add(tableCard, BorderLayout.CENTER);
    }

    public void refreshData() {
        currentItems = (mode == Mode.LOST) ? service.getLostItems() : service.getFoundItems();
        tableModel.setRowCount(0);
        for (Item item : currentItems) {
            tableModel.addRow(new Object[]{
                    item.getId(),
                    item.getName(),
                    item.getDescription(),
                    item.getLocation(),
                    item.getReportedDate(),
                    item.getStatus()
            });
        }
        int total = currentItems.size();
        countLabel.setText("Showing " + total + (mode == Mode.LOST ? " lost" : " found")
                + " record" + (total == 1 ? "" : "s"));
    }

    private Item getSelectedItem() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= currentItems.size()) {
            return null;
        }
        return currentItems.get(row);
    }

    private void showSelectedDetails() {
        Item selected = getSelectedItem();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Please select an item row first.", "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        UITheme.showItemDetailsDialog(this, selected);
    }

    private void claimSelectedFoundItem() {
        Item selected = getSelectedItem();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Please select an OPEN found item to claim.", "No Item Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!"OPEN".equalsIgnoreCase(selected.getStatus())) {
            JOptionPane.showMessageDialog(this, "Item #" + selected.getId() + " is already claimed.", "Already Claimed", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Mark Found Item #" + selected.getId() + " (" + selected.getName() + ") as CLAIMED?",
                "Confirm Claim",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        if (service.markFoundItemClaimed(selected.getId())) {
            onDataChanged.run();
            JOptionPane.showMessageDialog(
                    this,
                    "Item #" + selected.getId() + " marked as CLAIMED.",
                    "Claim Recorded",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Could not claim item #" + selected.getId() + ".",
                    "Claim Failed",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
