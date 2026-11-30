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
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;

/**
 * Displays potential matches between OPEN lost items and OPEN found items
 * with matching names, and allows claiming a matched found item directly.
 */
public class PossibleMatchesPanel extends JPanel {
    private final LostAndFoundService service;
    private final Runnable onDataChanged;

    private DefaultTableModel tableModel;
    private JTable table;
    private JLabel countLabel;
    private List<LostAndFoundService.MatchPair> matches = new ArrayList<>();

    public PossibleMatchesPanel(LostAndFoundService service, Runnable onDataChanged) {
        this.service = service;
        this.onDataChanged = onDataChanged;
        buildUI();
        refreshData();
    }

    private void buildUI() {
        setLayout(new BorderLayout(0, 18));
        setBackground(UITheme.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JPanel topButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        topButtons.setOpaque(false);

        UITheme.RoundedButton refreshBtn = new UITheme.RoundedButton("Refresh Matches", UITheme.RoundedButton.Style.SECONDARY);
        refreshBtn.addActionListener(e -> refreshData());

        UITheme.RoundedButton inspectBtn = new UITheme.RoundedButton("Inspect Match", UITheme.RoundedButton.Style.SECONDARY);
        inspectBtn.addActionListener(e -> inspectSelectedMatch());

        UITheme.RoundedButton claimBtn = new UITheme.RoundedButton("Claim Matched Found Item", UITheme.RoundedButton.Style.SUCCESS);
        claimBtn.addActionListener(e -> claimSelectedMatch());

        topButtons.add(refreshBtn);
        topButtons.add(inspectBtn);
        topButtons.add(claimBtn);

        add(UITheme.createPageHeader(
                "Possible Matches",
                "Automatically pairs OPEN lost and OPEN found items sharing the same item name.",
                topButtons
        ), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setOpaque(false);

        // Info Notice Card
        UITheme.RoundedPanel noticeCard = new UITheme.RoundedPanel(12, UITheme.FOUND_BADGE_BG, UITheme.BORDER_SUBTLE);
        noticeCard.setLayout(new BorderLayout());
        noticeCard.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        JLabel noticeLabel = new JLabel(
                "Manual Verification Required: Name-based matches are suggestions. Always verify descriptions and ownership before claiming."
        );
        noticeLabel.setFont(UITheme.FONT_BODY);
        noticeLabel.setForeground(UITheme.FOUND_BADGE_FG);
        noticeCard.add(noticeLabel, BorderLayout.CENTER);
        content.add(noticeCard, BorderLayout.NORTH);

        // Matches Table Card
        UITheme.RoundedPanel tableCard = new UITheme.RoundedPanel();
        tableCard.setLayout(new BorderLayout(0, 10));
        tableCard.setBorder(BorderFactory.createEmptyBorder(18, 20, 16, 20));

        String[] cols = {
                "Lost ID", "Item Name", "Lost Description", "Lost Location",
                "Found ID", "Found Description", "Found Location", "Found Date"
        };
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        JScrollPane scrollPane = UITheme.styleTable(table, -1, -1);
        table.getColumnModel().getColumn(0).setPreferredWidth(65);
        table.getColumnModel().getColumn(1).setPreferredWidth(120);
        table.getColumnModel().getColumn(2).setPreferredWidth(175);
        table.getColumnModel().getColumn(3).setPreferredWidth(125);
        table.getColumnModel().getColumn(4).setPreferredWidth(70);
        table.getColumnModel().getColumn(5).setPreferredWidth(175);
        table.getColumnModel().getColumn(6).setPreferredWidth(125);
        table.getColumnModel().getColumn(7).setPreferredWidth(95);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    inspectSelectedMatch();
                }
            }
        });

        tableCard.add(scrollPane, BorderLayout.CENTER);

        countLabel = new JLabel("0 possible matches found");
        countLabel.setFont(UITheme.FONT_SMALL);
        countLabel.setForeground(UITheme.TEXT_MUTED);
        tableCard.add(countLabel, BorderLayout.SOUTH);

        content.add(tableCard, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);
    }

    public void refreshData() {
        matches = service.getPossibleMatches();
        tableModel.setRowCount(0);

        for (LostAndFoundService.MatchPair pair : matches) {
            LostItem lost = pair.getLostItem();
            FoundItem found = pair.getFoundItem();
            tableModel.addRow(new Object[]{
                    lost.getId(),
                    lost.getName(),
                    lost.getDescription(),
                    lost.getLocation(),
                    found.getId(),
                    found.getDescription(),
                    found.getLocation(),
                    found.getReportedDate()
            });
        }

        int count = matches.size();
        countLabel.setText(count + " possible match" + (count == 1 ? "" : "es") + " found");
    }

    private LostAndFoundService.MatchPair getSelectedPair() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= matches.size()) {
            return null;
        }
        return matches.get(row);
    }

    private void inspectSelectedMatch() {
        LostAndFoundService.MatchPair pair = getSelectedPair();
        if (pair == null) {
            JOptionPane.showMessageDialog(this, "Please select a match row to inspect.", "No Match Selected", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        LostItem lost = pair.getLostItem();
        FoundItem found = pair.getFoundItem();

        String comparison = String.format(
                "LOST ITEM (#%d)%nName: %s%nLocation: %s%nDate: %s%nDescription: %s%n%n"
                        + "----------------------------------------%n%n"
                        + "FOUND ITEM (#%d)%nName: %s%nLocation: %s%nDate: %s%nDescription: %s",
                lost.getId(), lost.getName(), lost.getLocation(), lost.getReportedDate(), lost.getDescription(),
                found.getId(), found.getName(), found.getLocation(), found.getReportedDate(), found.getDescription()
        );
        JTextArea area = new JTextArea(comparison);
        area.setEditable(false);
        area.setFont(UITheme.FONT_BODY);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        area.setPreferredSize(new Dimension(430, 260));

        JOptionPane.showMessageDialog(
                this,
                new JScrollPane(area),
                "Match Comparison: " + lost.getName(),
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void claimSelectedMatch() {
        LostAndFoundService.MatchPair pair = getSelectedPair();
        if (pair == null) {
            JOptionPane.showMessageDialog(this, "Please select a match row first.", "No Match Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        FoundItem found = pair.getFoundItem();
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Mark Found Item #" + found.getId() + " (" + found.getName() + " at " + found.getLocation() + ") as CLAIMED?",
                "Confirm Claim",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        if (service.markFoundItemClaimed(found.getId())) {
            onDataChanged.run();
            JOptionPane.showMessageDialog(
                    this,
                    "Found Item #" + found.getId() + " has been marked as CLAIMED.",
                    "Claim Recorded",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Could not claim Found Item #" + found.getId() + ". It may already be claimed.",
                    "Claim Failed",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
