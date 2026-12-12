package com.skillbridge.ui;

import com.skillbridge.db.Database;
import com.skillbridge.service.AuthService;
import com.skillbridge.service.SkillService;
import com.skillbridge.ui.pages.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.text.SimpleDateFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MainFrame extends JFrame implements AppContext {
    public static final String PAGE_DASHBOARD = "Dashboard";
    public static final String PAGE_EXPLORE = "Explore Skills";
    public static final String PAGE_MY_SKILLS = "My Skills";
    public static final String PAGE_EXCHANGES = "Skill Exchanges";
    public static final String PAGE_MESSAGES = "Messages";
    public static final String PAGE_PROFILE = "My Profile";
    public static final String PAGE_SETTINGS = "Settings";

    private final AuthService auth = new AuthService();
    private final SkillService service = new SkillService();
    private AuthService.User user;

    private final JPanel contentHost = new JPanel(new BorderLayout());
    private JPanel sidebarPanel;
    private JPanel topbarPanel;
    private JLabel topTitleLabel;
    private JLabel topWelcomeLabel;
    private JPanel userChipPanel;
    private Components.SearchField globalSearch;
    private JButton bellButton;
    private JButton themeButton;
    private int unreadNotifications = 0;

    private final Map<String, NavItem> navItems = new LinkedHashMap<>();
    private String currentPage = PAGE_DASHBOARD;
    private String pendingExploreQuery = "";
    private int pendingMessagePeerId = -1;

    private final Runnable themeListener = this::onThemeChanged;

    public MainFrame(AuthService.User u) {
        this.user = u;
        setTitle("SkillBridge — Skill Exchange Platform");
        setSize(1340, 840);
        setMinimumSize(new Dimension(1040, 680));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        Theme.addThemeListener(themeListener);
        buildShell();
        navigate(PAGE_DASHBOARD);
        setVisible(true);
    }

    @Override
    public void dispose() {
        Theme.removeThemeListener(themeListener);
        super.dispose();
    }

    private void buildShell() {
        JPanel root = new JPanel(new BorderLayout());
        sidebarPanel = buildSidebar();
        JPanel rightColumn = new JPanel(new BorderLayout());
        topbarPanel = buildTopbar();

        contentHost.setOpaque(true);
        contentHost.setBackground(Theme.bg());

        rightColumn.add(topbarPanel, BorderLayout.NORTH);
        rightColumn.add(contentHost, BorderLayout.CENTER);

        root.add(sidebarPanel, BorderLayout.WEST);
        root.add(rightColumn, BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel buildSidebar() {
        JPanel side = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(Theme.sidebar());
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(Theme.border());
                g2.drawLine(getWidth() - 1, 0, getWidth() - 1, getHeight());
                g2.dispose();
            }
        };
        side.setPreferredSize(new Dimension(252, 0));
        side.setBorder(new EmptyBorder(22, 16, 18, 16));

        // Brand Header
        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brand.setOpaque(false);
        brand.setBorder(new EmptyBorder(0, 4, 22, 4));
        JLabel logo = new JLabel(Icons.logo(32));
        JPanel brandTxt = new JPanel();
        brandTxt.setOpaque(false);
        brandTxt.setLayout(new BoxLayout(brandTxt, BoxLayout.Y_AXIS));
        JLabel name = new JLabel("SkillBridge");
        name.setFont(Theme.font(Font.BOLD, 18));
        name.setForeground(Theme.text());
        JLabel tag = new JLabel("Skill Exchange");
        tag.setFont(Theme.font(Font.PLAIN, 11));
        tag.setForeground(Theme.textMuted());
        brandTxt.add(name);
        brandTxt.add(tag);
        brand.add(logo);
        brand.add(brandTxt);

        // Navigation List
        JPanel navList = new JPanel();
        navList.setOpaque(false);
        navList.setLayout(new BoxLayout(navList, BoxLayout.Y_AXIS));

        JLabel workspaceLbl = Components.sectionLabel("WORKSPACE");
        workspaceLbl.setBorder(new EmptyBorder(0, 10, 8, 0));
        workspaceLbl.setAlignmentX(LEFT_ALIGNMENT);
        navList.add(workspaceLbl);

        addNavItem(navList, PAGE_DASHBOARD, Icons.Kind.DASHBOARD);
        addNavItem(navList, PAGE_EXPLORE, Icons.Kind.EXPLORE);
        addNavItem(navList, PAGE_MY_SKILLS, Icons.Kind.MY_SKILLS);
        addNavItem(navList, PAGE_EXCHANGES, Icons.Kind.EXCHANGES);
        addNavItem(navList, PAGE_MESSAGES, Icons.Kind.MESSAGES);

        navList.add(Box.createVerticalStrut(18));
        JLabel accountLbl = Components.sectionLabel("ACCOUNT");
        accountLbl.setBorder(new EmptyBorder(0, 10, 8, 0));
        accountLbl.setAlignmentX(LEFT_ALIGNMENT);
        navList.add(accountLbl);

        addNavItem(navList, PAGE_PROFILE, Icons.Kind.PROFILE);
        addNavItem(navList, PAGE_SETTINGS, Icons.Kind.SETTINGS);
        navList.add(Box.createVerticalGlue());

        // Bottom Footer (Logout)
        JPanel footer = new JPanel();
        footer.setOpaque(false);
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        footer.setBorder(new EmptyBorder(12, 0, 0, 0));

        Components.SaaSButton logout = new Components.SaaSButton("Logout", Icons.get(Icons.Kind.LOGOUT, 16, Theme.dangerText()), Components.SaaSButton.Variant.DANGER);
        logout.setHorizontalAlignment(SwingConstants.LEFT);
        logout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        logout.setAlignmentX(LEFT_ALIGNMENT);
        logout.addActionListener(e -> {
            dispose();
            new LoginFrame();
        });
        footer.add(logout);

        side.add(brand, BorderLayout.NORTH);
        side.add(navList, BorderLayout.CENTER);
        side.add(footer, BorderLayout.SOUTH);
        return side;
    }

    private void addNavItem(JPanel container, String title, Icons.Kind icon) {
        NavItem item = new NavItem(title, icon);
        item.setAlignmentX(LEFT_ALIGNMENT);
        item.addActionListener(e -> navigate(title));
        navItems.put(title, item);
        container.add(item);
        container.add(Box.createVerticalStrut(4));
    }

    private JPanel buildTopbar() {
        JPanel top = new JPanel(new BorderLayout(18, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(Theme.topbar());
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(Theme.border());
                g2.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);
                g2.dispose();
            }
        };
        top.setPreferredSize(new Dimension(0, 72));
        top.setBorder(new EmptyBorder(12, 28, 12, 28));

        // Left: Page title + welcome subtitle
        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        topTitleLabel = new JLabel(PAGE_DASHBOARD);
        topTitleLabel.setFont(Theme.h1Font());
        topTitleLabel.setForeground(Theme.text());
        topWelcomeLabel = new JLabel("Welcome back, " + user.name() + "  •  " + user.department());
        topWelcomeLabel.setFont(Theme.smallFont());
        topWelcomeLabel.setForeground(Theme.textMuted());
        left.add(topTitleLabel);
        left.add(topWelcomeLabel);

        // Right: Search, Theme Toggle, Bell, Profile Chip
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 2));
        right.setOpaque(false);

        globalSearch = new Components.SearchField("Search skills, topics, or peers...");
        globalSearch.setPreferredSize(new Dimension(260, 40));
        globalSearch.getField().addActionListener(e -> {
            String q = globalSearch.getText().trim();
            navigateToExplore(q);
        });

        themeButton = new Components.SaaSButton("", Icons.get(Theme.isDark() ? Icons.Kind.SUN : Icons.Kind.MOON, 17, Theme.text()), Components.SaaSButton.Variant.SECONDARY);
        themeButton.setPreferredSize(new Dimension(40, 40));
        themeButton.setBorder(new EmptyBorder(0, 0, 0, 0));
        themeButton.setToolTipText("Toggle light / dark mode");
        themeButton.addActionListener(e -> Theme.applyTheme(!Theme.isDark()));

        bellButton = new Components.SaaSButton("", Icons.get(Icons.Kind.BELL, 17, Theme.text()), Components.SaaSButton.Variant.SECONDARY) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (unreadNotifications > 0) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(Theme.DANGER);
                    g2.fillOval(getWidth() - 13, 6, 8, 8);
                    g2.setColor(Theme.card());
                    g2.drawOval(getWidth() - 13, 6, 8, 8);
                    g2.dispose();
                }
            }
        };
        bellButton.setPreferredSize(new Dimension(40, 40));
        bellButton.setBorder(new EmptyBorder(0, 0, 0, 0));
        bellButton.setToolTipText("Notifications");
        bellButton.addActionListener(e -> showNotificationsPopover());

        userChipPanel = buildUserChip();

        right.add(globalSearch);
        right.add(themeButton);
        right.add(bellButton);
        right.add(userChipPanel);

        top.add(left, BorderLayout.WEST);
        top.add(right, BorderLayout.EAST);
        return top;
    }

    private JPanel buildUserChip() {
        JPanel chip = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.surfaceSubtle());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(Theme.border());
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.dispose();
            }
        };
        chip.setOpaque(false);
        chip.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        chip.setBorder(new EmptyBorder(2, 6, 2, 10));
        chip.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                navigate(PAGE_PROFILE);
            }
        });

        refreshUserChipContent(chip);
        return chip;
    }

    private void refreshUserChipContent(JPanel chip) {
        chip.removeAll();
        chip.add(new Components.AvatarView(user.name(), 30, true));
        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        JLabel nm = new JLabel(user.name());
        nm.setFont(Theme.font(Font.BOLD, 12));
        nm.setForeground(Theme.text());
        JLabel rl = new JLabel(user.department() + " • " + user.role());
        rl.setFont(Theme.font(Font.PLAIN, 10));
        rl.setForeground(Theme.textMuted());
        info.add(nm);
        info.add(rl);
        chip.add(info);
        chip.revalidate();
        chip.repaint();
    }

    private void showNotificationsPopover() {
        JPopupMenu popup = new JPopupMenu();
        popup.setBorder(BorderFactory.createLineBorder(Theme.border(), 1));
        popup.setBackground(Theme.card());

        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(Theme.card());
        panel.setBorder(new EmptyBorder(14, 16, 14, 16));
        panel.setPreferredSize(new Dimension(360, 340));

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        JLabel title = new JLabel("Notifications");
        title.setFont(Theme.h3Font());
        title.setForeground(Theme.text());
        Components.SaaSButton markAll = new Components.SaaSButton("Mark all read", Components.SaaSButton.Variant.GHOST);
        markAll.setFont(Theme.font(Font.BOLD, 12));
        markAll.setBorder(new EmptyBorder(4, 8, 4, 8));
        head.add(title, BorderLayout.WEST);
        head.add(markAll, BorderLayout.EAST);

        JPanel list = new JPanel();
        list.setOpaque(false);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));

        Runnable loadItems = () -> {
            list.removeAll();
            try {
                List<SkillService.NotificationItem> items = service.notificationsDetailed(user.id());
                if (items.isEmpty()) {
                    JLabel empty = new JLabel("You're all caught up! No notifications yet.");
                    empty.setFont(Theme.smallFont());
                    empty.setForeground(Theme.textMuted());
                    empty.setBorder(new EmptyBorder(32, 8, 32, 8));
                    list.add(empty);
                } else {
                    SimpleDateFormat fmt = new SimpleDateFormat("MMM d, HH:mm");
                    for (var n : items) {
                        JPanel row = new JPanel(new BorderLayout(10, 4));
                        row.setOpaque(true);
                        row.setBackground(n.read() ? Theme.card() : Theme.indigoSoft());
                        row.setBorder(new EmptyBorder(10, 10, 10, 10));
                        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
                        row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

                        JLabel body = new JLabel("<html><div style='width:270px;'>" + Components.escapeHtml(n.body()) + "</div></html>");
                        body.setFont(Theme.font(n.read() ? Font.PLAIN : Font.BOLD, 12));
                        body.setForeground(Theme.text());
                        JLabel time = new JLabel(n.created() == null ? "" : fmt.format(n.created()));
                        time.setFont(Theme.font(Font.PLAIN, 10));
                        time.setForeground(Theme.textMuted());

                        row.add(body, BorderLayout.CENTER);
                        row.add(time, BorderLayout.SOUTH);
                        row.addMouseListener(new MouseAdapter() {
                            @Override
                            public void mouseClicked(MouseEvent e) {
                                try {
                                    if (!n.read()) {
                                        service.markRead(n.id(), user.id());
                                        refreshBadges();
                                        row.setBackground(Theme.card());
                                        body.setFont(Theme.font(Font.PLAIN, 12));
                                    }
                                } catch (Exception ignored) {}
                            }
                        });
                        list.add(row);
                        list.add(Box.createVerticalStrut(4));
                    }
                }
            } catch (Exception ex) {
                list.add(new JLabel("Failed to load: " + ex.getMessage()));
            }
            list.revalidate();
            list.repaint();
        };

        markAll.addActionListener(e -> {
            try {
                service.markAllRead(user.id());
                refreshBadges();
                loadItems.run();
            } catch (Exception ex) {
                Components.showError(this, ex.getMessage());
            }
        });

        loadItems.run();
        panel.add(head, BorderLayout.NORTH);
        panel.add(Components.cleanScroll(list), BorderLayout.CENTER);
        popup.add(panel);
        popup.show(bellButton, -320 + bellButton.getWidth(), bellButton.getHeight() + 8);
    }

    @Override
    public void navigate(String page) {
        this.currentPage = page;
        navItems.forEach((k, item) -> item.setActive(k.equals(page)));
        topTitleLabel.setText(page);
        topWelcomeLabel.setText("Welcome back, " + user.name() + "  •  " + user.department());

        contentHost.removeAll();
        try {
            JPanel view = switch (page) {
                case PAGE_DASHBOARD -> new DashboardPage(this);
                case PAGE_EXPLORE -> {
                    String q = pendingExploreQuery;
                    pendingExploreQuery = "";
                    yield new ExploreSkillsPage(this, q);
                }
                case PAGE_MY_SKILLS -> new MySkillsPage(this);
                case PAGE_EXCHANGES -> new ExchangesPage(this);
                case PAGE_MESSAGES -> {
                    int peer = pendingMessagePeerId;
                    pendingMessagePeerId = -1;
                    yield new MessagesPage(this, peer);
                }
                case PAGE_PROFILE -> new ProfilePage(this);
                case PAGE_SETTINGS -> new SettingsPage(this);
                default -> new DashboardPage(this);
            };
            contentHost.add(view, BorderLayout.CENTER);
        } catch (Exception e) {
            contentHost.add(Components.emptyState(Icons.Kind.CLOSE, "Could not load " + page, e.getMessage(), "Retry", () -> navigate(page)), BorderLayout.CENTER);
        }
        contentHost.revalidate();
        contentHost.repaint();
        refreshBadges();
    }

    @Override
    public void navigateToExplore(String searchQuery) {
        this.pendingExploreQuery = searchQuery == null ? "" : searchQuery;
        navigate(PAGE_EXPLORE);
    }

    @Override
    public void navigateToMessages(int peerId) {
        this.pendingMessagePeerId = peerId;
        navigate(PAGE_MESSAGES);
    }

    @Override
    public AuthService.User user() {
        return user;
    }

    @Override
    public AuthService authService() {
        return auth;
    }

    @Override
    public SkillService skillService() {
        return service;
    }

    @Override
    public void refreshUser() {
        try (var c = Database.get();
             var p = c.prepareStatement("SELECT name, email, department, bio, role FROM users WHERE id=?")) {
            p.setInt(1, user.id());
            try (var r = p.executeQuery()) {
                if (r.next()) {
                    user = new AuthService.User(user.id(), r.getString(1), r.getString(2), r.getString(3), r.getString(4), r.getString(5));
                }
            }
        } catch (Exception e) {
            Components.showError(this, e.getMessage());
        }
        topWelcomeLabel.setText("Welcome back, " + user.name() + "  •  " + user.department());
        refreshUserChipContent(userChipPanel);
    }

    @Override
    public void refreshBadges() {
        try {
            var stats = service.dashboardStats(user.id());
            unreadNotifications = stats.unreadNotifications();
            NavItem ex = navItems.get(PAGE_EXCHANGES);
            if (ex != null) ex.setBadgeCount(stats.pendingRequests());
            NavItem msg = navItems.get(PAGE_MESSAGES);
            if (msg != null) msg.setBadgeCount(stats.unreadMessages());
            bellButton.repaint();
        } catch (Exception ignored) {}
    }

    @Override
    public Window window() {
        return this;
    }

    private void onThemeChanged() {
        contentHost.setBackground(Theme.bg());
        topTitleLabel.setForeground(Theme.text());
        topWelcomeLabel.setForeground(Theme.textMuted());
        themeButton.setIcon(Icons.get(Theme.isDark() ? Icons.Kind.SUN : Icons.Kind.MOON, 17, Theme.text()));
        bellButton.setIcon(Icons.get(Icons.Kind.BELL, 17, Theme.text()));
        refreshUserChipContent(userChipPanel);
        navigate(currentPage);
        repaint();
    }

    /**
     * Sidebar navigation item with left active bar, icon, label, and optional count badge.
     */
    private static class NavItem extends JButton {
        private final String label;
        private final Icons.Kind iconKind;
        private boolean active = false;
        private boolean hovered = false;
        private int badgeCount = 0;

        NavItem(String label, Icons.Kind iconKind) {
            this.label = label;
            this.iconKind = iconKind;
            setLayout(new BorderLayout(10, 0));
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            setPreferredSize(new Dimension(220, 42));
            setBorder(new EmptyBorder(0, 14, 0, 12));

            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
            });
        }

        void setActive(boolean active) {
            this.active = active;
            repaint();
        }

        void setBadgeCount(int count) {
            this.badgeCount = count;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth(), h = getHeight();
            if (active) {
                g2.setColor(Theme.indigoSoft());
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h, 10, 10));
                g2.setColor(Theme.INDIGO);
                g2.fill(new RoundRectangle2D.Float(0, 8, 3.5f, h - 16, 4, 4));
            } else if (hovered) {
                g2.setColor(Theme.surfaceSubtle());
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h, 10, 10));
            }

            Color fg = active ? Theme.indigoText() : (hovered ? Theme.text() : Theme.textMuted());
            Icon ic = Icons.get(iconKind, 18, active ? Theme.INDIGO : fg);
            ic.paintIcon(this, g2, 14, (h - 18) / 2);

            g2.setColor(fg);
            g2.setFont(Theme.font(active ? Font.BOLD : Font.PLAIN, 13));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(label, 42, (h - fm.getHeight()) / 2 + fm.getAscent());

            if (badgeCount > 0) {
                String bText = badgeCount > 99 ? "99+" : String.valueOf(badgeCount);
                g2.setFont(Theme.font(Font.BOLD, 10));
                FontMetrics bfm = g2.getFontMetrics();
                int bw = Math.max(20, bfm.stringWidth(bText) + 12);
                int bh = 18;
                int bx = w - bw - 10;
                int by = (h - bh) / 2;
                g2.setColor(active ? Theme.INDIGO : Theme.indigoSoft());
                g2.fillRoundRect(bx, by, bw, bh, bh, bh);
                g2.setColor(active ? Color.WHITE : Theme.indigoText());
                g2.drawString(bText, bx + (bw - bfm.stringWidth(bText)) / 2, by + (bh - bfm.getHeight()) / 2 + bfm.getAscent());
            }
            g2.dispose();
        }
    }
}
