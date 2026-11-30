import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Main application window using a navy sidebar navigation and CardLayout content switcher.
 */
public class SmartLostAndFoundFrame extends JFrame {
    public static final String CARD_DASHBOARD = "DASHBOARD";
    public static final String CARD_REPORT_LOST = "REPORT_LOST";
    public static final String CARD_REPORT_FOUND = "REPORT_FOUND";
    public static final String CARD_LOST_ITEMS = "LOST_ITEMS";
    public static final String CARD_FOUND_ITEMS = "FOUND_ITEMS";
    public static final String CARD_SEARCH = "SEARCH";
    public static final String CARD_MATCHES = "MATCHES";
    public static final String CARD_CLAIM = "CLAIM";

    private final LostAndFoundService service;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardContainer = new JPanel(cardLayout);
    private final Map<String, SidebarNavButton> navButtons = new LinkedHashMap<>();

    private DashboardPanel dashboardPanel;
    private ItemsTablePanel lostItemsPanel;
    private ItemsTablePanel foundItemsPanel;
    private SearchItemsPanel searchItemsPanel;
    private PossibleMatchesPanel possibleMatchesPanel;
    private ClaimItemPanel claimItemPanel;
    private JLabel topStatsLabel;

    public SmartLostAndFoundFrame(LostAndFoundService service) {
        this.service = service;
        initializeFrame();
        buildLayout();
        refreshAllPanels();
        navigateTo(CARD_DASHBOARD);
    }

    private void initializeFrame() {
        setTitle("Smart Lost and Found Management System");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1200, 760);
        setMinimumSize(new Dimension(980, 650));
        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                confirmAndExit();
            }
        });
    }

    private void buildLayout() {
        setLayout(new BorderLayout());

        // Left Sidebar Navigation
        JPanel sidebar = buildSidebar();
        add(sidebar, BorderLayout.WEST);

        // Right Main Area: Top Bar + CardLayout Screens
        JPanel rightArea = new JPanel(new BorderLayout());
        rightArea.setBackground(UITheme.BG_LIGHT);

        rightArea.add(buildTopBar(), BorderLayout.NORTH);
        buildCards();
        rightArea.add(cardContainer, BorderLayout.CENTER);

        add(rightArea, BorderLayout.CENTER);
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(UITheme.NAVY_DARK);
        sidebar.setPreferredSize(new Dimension(250, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(22, 14, 18, 14));

        // Brand Header
        JPanel brandPanel = new JPanel(new BorderLayout(12, 0));
        brandPanel.setOpaque(false);
        brandPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        brandPanel.setBorder(BorderFactory.createEmptyBorder(0, 6, 12, 6));

        JLabel logoIcon = new JLabel(new UITheme.NavIcon(UITheme.NavIcon.Type.LOGO, 32, Color.WHITE));
        JPanel brandText = new JPanel();
        brandText.setOpaque(false);
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));

        JLabel appTitle = new JLabel("Lost & Found");
        appTitle.setFont(UITheme.FONT_APP_TITLE);
        appTitle.setForeground(Color.WHITE);

        JLabel appSub = new JLabel("Management System");
        appSub.setFont(UITheme.FONT_SMALL);
        appSub.setForeground(UITheme.TEXT_NAV_MUTED);

        brandText.add(appTitle);
        brandText.add(appSub);
        brandPanel.add(logoIcon, BorderLayout.WEST);
        brandPanel.add(brandText, BorderLayout.CENTER);
        sidebar.add(brandPanel);

        // Subtle divider
        JPanel divider = new JPanel();
        divider.setBackground(new Color(38, 68, 108));
        divider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        divider.setPreferredSize(new Dimension(0, 1));
        sidebar.add(divider);
        sidebar.add(Box.createVerticalStrut(14));

        // Navigation Items
        addNavItem(sidebar, CARD_DASHBOARD, "Dashboard", UITheme.NavIcon.Type.DASHBOARD);
        addNavItem(sidebar, CARD_REPORT_LOST, "Report Lost Item", UITheme.NavIcon.Type.REPORT_LOST);
        addNavItem(sidebar, CARD_REPORT_FOUND, "Report Found Item", UITheme.NavIcon.Type.REPORT_FOUND);
        addNavItem(sidebar, CARD_LOST_ITEMS, "Lost Items", UITheme.NavIcon.Type.LOST_LIST);
        addNavItem(sidebar, CARD_FOUND_ITEMS, "Found Items", UITheme.NavIcon.Type.FOUND_LIST);
        addNavItem(sidebar, CARD_SEARCH, "Search Items", UITheme.NavIcon.Type.SEARCH);
        addNavItem(sidebar, CARD_MATCHES, "Possible Matches", UITheme.NavIcon.Type.MATCHES);
        addNavItem(sidebar, CARD_CLAIM, "Claim Found Item", UITheme.NavIcon.Type.CLAIM);

        sidebar.add(Box.createVerticalGlue());

        // Bottom Exit Button
        SidebarNavButton exitBtn = new SidebarNavButton("Exit Application", UITheme.NavIcon.Type.EXIT, true);
        exitBtn.addActionListener(e -> confirmAndExit());
        sidebar.add(exitBtn);

        return sidebar;
    }

    private void addNavItem(JPanel sidebar, String cardKey, String label, UITheme.NavIcon.Type iconType) {
        SidebarNavButton btn = new SidebarNavButton(label, iconType, false);
        btn.addActionListener(e -> navigateTo(cardKey));
        navButtons.put(cardKey, btn);
        sidebar.add(btn);
        sidebar.add(Box.createVerticalStrut(5));
    }

    private JPanel buildTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(UITheme.CARD_WHITE);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER_SUBTLE),
                BorderFactory.createEmptyBorder(12, 28, 12, 28)
        ));

        JLabel systemTitle = new JLabel("Smart Lost and Found Management System");
        systemTitle.setFont(UITheme.FONT_LABEL);
        systemTitle.setForeground(UITheme.NAVY_PRIMARY);

        topStatsLabel = new JLabel();
        topStatsLabel.setFont(UITheme.FONT_SMALL);
        topStatsLabel.setForeground(UITheme.TEXT_MUTED);

        topBar.add(systemTitle, BorderLayout.WEST);
        topBar.add(topStatsLabel, BorderLayout.EAST);
        return topBar;
    }

    private void buildCards() {
        cardContainer.setBackground(UITheme.BG_LIGHT);

        dashboardPanel = new DashboardPanel(service, this::navigateTo);
        ReportItemPanel reportLostPanel = new ReportItemPanel(
                ReportItemPanel.Mode.LOST, service, this::refreshAllPanels);
        ReportItemPanel reportFoundPanel = new ReportItemPanel(
                ReportItemPanel.Mode.FOUND, service, this::refreshAllPanels);
        lostItemsPanel = new ItemsTablePanel(
                ItemsTablePanel.Mode.LOST, service, this::refreshAllPanels, this::navigateTo);
        foundItemsPanel = new ItemsTablePanel(
                ItemsTablePanel.Mode.FOUND, service, this::refreshAllPanels, this::navigateTo);
        searchItemsPanel = new SearchItemsPanel(service);
        possibleMatchesPanel = new PossibleMatchesPanel(service, this::refreshAllPanels);
        claimItemPanel = new ClaimItemPanel(service, this::refreshAllPanels);

        cardContainer.add(dashboardPanel, CARD_DASHBOARD);
        cardContainer.add(reportLostPanel, CARD_REPORT_LOST);
        cardContainer.add(reportFoundPanel, CARD_REPORT_FOUND);
        cardContainer.add(lostItemsPanel, CARD_LOST_ITEMS);
        cardContainer.add(foundItemsPanel, CARD_FOUND_ITEMS);
        cardContainer.add(searchItemsPanel, CARD_SEARCH);
        cardContainer.add(possibleMatchesPanel, CARD_MATCHES);
        cardContainer.add(claimItemPanel, CARD_CLAIM);
    }

    /**
     * Switches the visible screen in the CardLayout and updates active sidebar state.
     */
    public void navigateTo(String cardKey) {
        refreshAllPanels();
        cardLayout.show(cardContainer, cardKey);
        for (Map.Entry<String, SidebarNavButton> entry : navButtons.entrySet()) {
            entry.getValue().setActive(entry.getKey().equals(cardKey));
        }
    }

    /**
     * Synchronizes dashboard statistics, top bar counters, and all data tables.
     */
    public void refreshAllPanels() {
        dashboardPanel.refreshData();
        lostItemsPanel.refreshData();
        foundItemsPanel.refreshData();
        searchItemsPanel.refreshData();
        possibleMatchesPanel.refreshData();
        claimItemPanel.refreshData();

        topStatsLabel.setText(String.format(
                "Lost: %d   |   Found: %d   |   Claimed: %d",
                service.getTotalLostCount(),
                service.getTotalFoundCount(),
                service.getClaimedItemsCount()
        ));
    }

    private void confirmAndExit() {
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to exit?\nAll reported and claimed records are saved automatically.",
                "Confirm Exit",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (choice == JOptionPane.YES_OPTION) {
            dispose();
            System.exit(0);
        }
    }

    /**
     * Custom rounded sidebar navigation button with active indicator and vector icon.
     */
    private static class SidebarNavButton extends JButton {
        private final UITheme.NavIcon navIcon;
        private final boolean isExitButton;
        private boolean active = false;
        private boolean hovered = false;

        public SidebarNavButton(String text, UITheme.NavIcon.Type iconType, boolean isExitButton) {
            super(text);
            this.isExitButton = isExitButton;
            this.navIcon = new UITheme.NavIcon(iconType, 18, UITheme.TEXT_NAV_MUTED);

            setIcon(navIcon);
            setIconTextGap(12);
            setHorizontalAlignment(SwingConstants.LEFT);
            setFont(UITheme.FONT_NAV);
            setForeground(UITheme.TEXT_NAV_MUTED);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 14));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            setPreferredSize(new Dimension(222, 44));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        public void setActive(boolean active) {
            this.active = active;
            Color fg = active ? Color.WHITE : UITheme.TEXT_NAV_MUTED;
            setForeground(fg);
            navIcon.setColor(fg);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            if (active) {
                g2.setColor(UITheme.NAVY_ACTIVE);
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h, 10, 10));
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 8, 4, h - 16, 4, 4);
            } else if (hovered) {
                g2.setColor(isExitButton ? UITheme.DANGER_RED : UITheme.NAVY_HOVER);
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h, 10, 10));
                navIcon.setColor(Color.WHITE);
                setForeground(Color.WHITE);
            } else {
                navIcon.setColor(UITheme.TEXT_NAV_MUTED);
                setForeground(UITheme.TEXT_NAV_MUTED);
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }
}
