import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Dashboard screen displaying live statistics, quick navigation actions,
 * and a recent items summary table.
 */
public class DashboardPanel extends JPanel {
    private final LostAndFoundService service;
    private final Consumer<String> navigateTo;

    private JLabel lostCountLabel;
    private JLabel lostSubLabel;
    private JLabel foundCountLabel;
    private JLabel foundSubLabel;
    private JLabel claimedCountLabel;
    private JLabel claimedSubLabel;

    private DefaultTableModel recentTableModel;
    private JTable recentTable;
    private List<Item> displayedItems = new ArrayList<>();

    public DashboardPanel(LostAndFoundService service, Consumer<String> navigateTo) {
        this.service = service;
        this.navigateTo = navigateTo;
        buildUI();
        refreshData();
    }

    private void buildUI() {
        setLayout(new BorderLayout(0, 18));
        setBackground(UITheme.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JLabel storageNote = new JLabel("Auto-saved locally");
        storageNote.setFont(UITheme.FONT_SMALL);
        storageNote.setForeground(UITheme.CLAIMED_BADGE_FG);
        storageNote.setOpaque(true);
        storageNote.setBackground(UITheme.CLAIMED_BADGE_BG);
        storageNote.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));

        add(UITheme.createPageHeader(
                "Dashboard Overview",
                "Monitor lost reports, found inventory, potential matches, and claimed items.",
                storageNote
        ), BorderLayout.NORTH);

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));

        // 1. Statistics Cards Row
        JPanel statsRow = new JPanel(new GridLayout(1, 3, 18, 0));
        statsRow.setOpaque(false);
        statsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 138));

        lostCountLabel = new JLabel("0");
        lostSubLabel = new JLabel("0 open reports");
        statsRow.add(createStatCard("Total Lost Items", lostCountLabel, lostSubLabel, UITheme.LOST_ACCENT));

        foundCountLabel = new JLabel("0");
        foundSubLabel = new JLabel("0 open reports");
        statsRow.add(createStatCard("Total Found Items", foundCountLabel, foundSubLabel, UITheme.FOUND_ACCENT));

        claimedCountLabel = new JLabel("0");
        claimedSubLabel = new JLabel("0% of found items claimed");
        statsRow.add(createStatCard("Claimed Items", claimedCountLabel, claimedSubLabel, UITheme.CLAIMED_ACCENT));

        center.add(statsRow);
        center.add(Box.createVerticalStrut(18));

        // 2. Quick Actions Card
        UITheme.RoundedPanel actionsCard = new UITheme.RoundedPanel();
        actionsCard.setLayout(new BorderLayout(0, 10));
        actionsCard.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        actionsCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 105));

        JLabel actionsTitle = new JLabel("Quick Actions");
        actionsTitle.setFont(UITheme.FONT_SECTION_TITLE);
        actionsTitle.setForeground(UITheme.NAVY_DARK);
        actionsCard.add(actionsTitle, BorderLayout.NORTH);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnRow.setOpaque(false);

        UITheme.RoundedButton reportLostBtn = new UITheme.RoundedButton("Report Lost Item", UITheme.RoundedButton.Style.PRIMARY);
        reportLostBtn.addActionListener(e -> navigateTo.accept(SmartLostAndFoundFrame.CARD_REPORT_LOST));

        UITheme.RoundedButton reportFoundBtn = new UITheme.RoundedButton("Report Found Item", UITheme.RoundedButton.Style.PRIMARY);
        reportFoundBtn.addActionListener(e -> navigateTo.accept(SmartLostAndFoundFrame.CARD_REPORT_FOUND));

        UITheme.RoundedButton matchesBtn = new UITheme.RoundedButton("Find Possible Matches", UITheme.RoundedButton.Style.SECONDARY);
        matchesBtn.addActionListener(e -> navigateTo.accept(SmartLostAndFoundFrame.CARD_MATCHES));

        UITheme.RoundedButton claimBtn = new UITheme.RoundedButton("Claim Found Item", UITheme.RoundedButton.Style.SUCCESS);
        claimBtn.addActionListener(e -> navigateTo.accept(SmartLostAndFoundFrame.CARD_CLAIM));

        btnRow.add(reportLostBtn);
        btnRow.add(reportFoundBtn);
        btnRow.add(matchesBtn);
        btnRow.add(claimBtn);
        actionsCard.add(btnRow, BorderLayout.CENTER);

        center.add(actionsCard);
        center.add(Box.createVerticalStrut(18));

        // 3. Recent Items Table Card
        UITheme.RoundedPanel recentCard = new UITheme.RoundedPanel();
        recentCard.setLayout(new BorderLayout(0, 12));
        recentCard.setBorder(BorderFactory.createEmptyBorder(16, 20, 18, 20));

        JPanel recentHeader = new JPanel(new BorderLayout());
        recentHeader.setOpaque(false);
        JLabel recentTitle = new JLabel("Recent Reports");
        recentTitle.setFont(UITheme.FONT_SECTION_TITLE);
        recentTitle.setForeground(UITheme.NAVY_DARK);

        JLabel hintLabel = new JLabel("Double-click any row to view full item details");
        hintLabel.setFont(UITheme.FONT_SMALL);
        hintLabel.setForeground(UITheme.TEXT_MUTED);

        recentHeader.add(recentTitle, BorderLayout.WEST);
        recentHeader.add(hintLabel, BorderLayout.EAST);
        recentCard.add(recentHeader, BorderLayout.NORTH);

        String[] cols = {"Type", "ID", "Item Name", "Location", "Reported Date", "Status"};
        recentTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        recentTable = new JTable(recentTableModel);
        JScrollPane scrollPane = UITheme.styleTable(recentTable, 5, 0);
        recentTable.getColumnModel().getColumn(0).setPreferredWidth(80);
        recentTable.getColumnModel().getColumn(1).setPreferredWidth(60);
        recentTable.getColumnModel().getColumn(2).setPreferredWidth(200);
        recentTable.getColumnModel().getColumn(3).setPreferredWidth(180);
        recentTable.getColumnModel().getColumn(4).setPreferredWidth(120);
        recentTable.getColumnModel().getColumn(5).setPreferredWidth(95);

        recentTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && recentTable.getSelectedRow() >= 0) {
                    int row = recentTable.getSelectedRow();
                    if (row < displayedItems.size()) {
                        UITheme.showItemDetailsDialog(DashboardPanel.this, displayedItems.get(row));
                    }
                }
            }
        });

        recentCard.add(scrollPane, BorderLayout.CENTER);
        center.add(recentCard);

        add(center, BorderLayout.CENTER);
    }

    private UITheme.RoundedPanel createStatCard(String titleText, JLabel valueLabel, JLabel subLabel, Color accent) {
        UITheme.RoundedPanel card = new UITheme.RoundedPanel();
        card.setTopAccentColor(accent);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JLabel title = new JLabel(titleText);
        title.setFont(UITheme.FONT_LABEL);
        title.setForeground(UITheme.TEXT_MUTED);

        valueLabel.setFont(UITheme.FONT_STAT_VALUE);
        valueLabel.setForeground(UITheme.NAVY_DARK);

        subLabel.setFont(UITheme.FONT_SMALL);
        subLabel.setForeground(UITheme.TEXT_MUTED);

        card.add(title);
        card.add(Box.createVerticalStrut(8));
        card.add(valueLabel);
        card.add(Box.createVerticalStrut(6));
        card.add(subLabel);
        return card;
    }

    /**
     * Reloads statistics and recent records from LostAndFoundService.
     */
    public void refreshData() {
        int totalLost = service.getTotalLostCount();
        int openLost = service.getOpenLostCount();
        int totalFound = service.getTotalFoundCount();
        int openFound = service.getOpenFoundCount();
        int claimed = service.getClaimedItemsCount();

        lostCountLabel.setText(String.valueOf(totalLost));
        lostSubLabel.setText(openLost + " open report" + (openLost == 1 ? "" : "s"));

        foundCountLabel.setText(String.valueOf(totalFound));
        foundSubLabel.setText(openFound + " awaiting claim");

        claimedCountLabel.setText(String.valueOf(claimed));
        int claimPct = totalFound == 0 ? 0 : (int) Math.round((claimed * 100.0) / totalFound);
        claimedSubLabel.setText(claimPct + "% of found items claimed");

        displayedItems = new ArrayList<>(service.getAllItems());
        displayedItems.sort(Comparator.comparingInt(Item::getId).reversed());

        recentTableModel.setRowCount(0);
        int limit = Math.min(displayedItems.size(), 12);
        for (int i = 0; i < limit; i++) {
            Item item = displayedItems.get(i);
            recentTableModel.addRow(new Object[]{
                    item.getType(),
                    item.getId(),
                    item.getName(),
                    item.getLocation(),
                    item.getReportedDate(),
                    item.getStatus()
            });
        }
    }
}
