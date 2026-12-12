package com.skillbridge.ui.pages;

import com.skillbridge.service.SkillService;
import com.skillbridge.ui.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.text.SimpleDateFormat;
import java.util.List;

public class DashboardPage extends JPanel {
    private final AppContext ctx;

    public DashboardPage(AppContext ctx) throws Exception {
        this.ctx = ctx;
        setLayout(new BorderLayout());
        setBackground(Theme.bg());
        build();
    }

    private void build() throws Exception {
        JPanel container = new JPanel();
        container.setOpaque(false);
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
        container.setBorder(new EmptyBorder(24, 28, 28, 28));

        var stats = ctx.skillService().dashboardStats(ctx.user().id());

        // 1. Hero Welcome Banner
        JPanel hero = buildWelcomeBanner(stats);
        hero.setAlignmentX(LEFT_ALIGNMENT);
        container.add(hero);
        container.add(Box.createVerticalStrut(20));

        // 2. 4 KPI Stat Cards
        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 16, 16));
        kpiGrid.setOpaque(false);
        kpiGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 134));
        kpiGrid.setAlignmentX(LEFT_ALIGNMENT);

        kpiGrid.add(Components.statCard("Total Skills Available", stats.totalSkillsAvailable(), "Across campus peers", Icons.Kind.BOOK_OPEN, Theme.indigoSoft(), Theme.INDIGO));
        kpiGrid.add(Components.statCard("Active Exchanges", stats.activeExchanges(), "Currently in progress", Icons.Kind.EXCHANGES, Theme.successSoft(), Theme.SUCCESS));
        kpiGrid.add(Components.statCard("Completed Exchanges", stats.completedExchanges(), "Skills mastered & shared", Icons.Kind.CHECK_CIRCLE, Theme.isDark() ? new Color(0x08, 0x33, 0x44) : new Color(0xEC, 0xFE, 0xFF), Theme.CYAN));
        kpiGrid.add(Components.statCard("Pending Requests", stats.pendingRequests(), "Awaiting response", Icons.Kind.CLOCK, Theme.warningSoft(), Theme.WARNING));

        container.add(kpiGrid);
        container.add(Box.createVerticalStrut(22));

        // 3. Two-Column Dashboard Content
        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        grid.setAlignmentX(LEFT_ALIGNMENT);

        JPanel leftCol = new JPanel();
        leftCol.setOpaque(false);
        leftCol.setLayout(new BoxLayout(leftCol, BoxLayout.Y_AXIS));
        leftCol.add(buildSkillSection("Recommended for You", "Matched to your interests and department",
                ctx.skillService().recommendedSkills(ctx.user().id(), ctx.user().department(), 4)));
        leftCol.add(Box.createVerticalStrut(18));
        leftCol.add(buildSkillSection("Recently Added Skills", "Latest listings from students on SkillBridge",
                ctx.skillService().recentSkills(ctx.user().id(), 4)));

        JPanel rightCol = new JPanel();
        rightCol.setOpaque(false);
        rightCol.setLayout(new BoxLayout(rightCol, BoxLayout.Y_AXIS));
        rightCol.add(buildActivityCard());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.anchor = GridBagConstraints.NORTHWEST;

        gbc.gridx = 0;
        gbc.weightx = 0.62;
        gbc.insets = new Insets(0, 0, 0, 18);
        grid.add(leftCol, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.38;
        gbc.insets = new Insets(0, 0, 0, 0);
        grid.add(rightCol, gbc);

        container.add(grid);
        add(Components.cleanScroll(container), BorderLayout.CENTER);
    }

    private JPanel buildWelcomeBanner(SkillService.DashboardStats stats) {
        JPanel banner = new JPanel(new BorderLayout(20, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, Theme.NAVY, getWidth(), getHeight(), new Color(0x31, 0x2E, 0x81));
                g2.setPaint(gp);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 16, 16));
                g2.dispose();
            }
        };
        banner.setOpaque(false);
        banner.setBorder(new EmptyBorder(24, 28, 24, 28));
        banner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 138));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));

        JLabel hi = new JLabel("Welcome back, " + ctx.user().name() + "!");
        hi.setFont(Theme.font(Font.BOLD, 22));
        hi.setForeground(Color.WHITE);

        JLabel sub = new JLabel("You have " + stats.mySkillsCount() + " published skills and " + stats.totalStudents() + " peers in your campus network.");
        sub.setFont(Theme.bodyFont());
        sub.setForeground(new Color(0xCB, 0xD5, 0xE1));

        text.add(hi);
        text.add(Box.createVerticalStrut(6));
        text.add(sub);

        JPanel ctas = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        ctas.setOpaque(false);
        Components.SaaSButton offerBtn = new Components.SaaSButton("Offer a Skill", Icons.get(Icons.Kind.PLUS, 15, Color.WHITE), Components.SaaSButton.Variant.PRIMARY);
        offerBtn.addActionListener(e -> SkillModals.openSkillFormDialog(ctx, null, () -> ctx.navigate(MainFrame.PAGE_DASHBOARD)));

        Components.SaaSButton exploreBtn = new Components.SaaSButton("Explore Marketplace", Icons.get(Icons.Kind.ARROW_RIGHT, 15, Theme.text()), Components.SaaSButton.Variant.SECONDARY);
        exploreBtn.setHorizontalTextPosition(SwingConstants.LEADING);
        exploreBtn.addActionListener(e -> ctx.navigate(MainFrame.PAGE_EXPLORE));

        ctas.add(offerBtn);
        ctas.add(exploreBtn);

        banner.add(text, BorderLayout.CENTER);
        banner.add(ctas, BorderLayout.EAST);
        return banner;
    }

    private JPanel buildSkillSection(String title, String subtitle, List<SkillService.SkillDetail> items) {
        Components.RoundedPanel card = new Components.RoundedPanel(14, 4, false);
        card.setLayout(new BorderLayout(0, 14));
        card.setBorder(new EmptyBorder(20, 22, 20, 22));
        card.setAlignmentX(LEFT_ALIGNMENT);

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        JLabel t = new JLabel(title);
        t.setFont(Theme.h2Font());
        t.setForeground(Theme.text());
        JLabel s = new JLabel(subtitle);
        s.setFont(Theme.font(Font.PLAIN, 12));
        s.setForeground(Theme.textMuted());
        titles.add(t);
        titles.add(Box.createVerticalStrut(2));
        titles.add(s);

        Components.SaaSButton viewAll = new Components.SaaSButton("Explore all", Icons.get(Icons.Kind.ARROW_RIGHT, 14, Theme.indigoText()), Components.SaaSButton.Variant.GHOST);
        viewAll.setHorizontalTextPosition(SwingConstants.LEADING);
        viewAll.addActionListener(e -> ctx.navigate(MainFrame.PAGE_EXPLORE));

        head.add(titles, BorderLayout.WEST);
        head.add(viewAll, BorderLayout.EAST);

        JPanel list = new JPanel();
        list.setOpaque(false);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));

        if (items.isEmpty()) {
            JLabel empty = new JLabel("No peer skills listed yet. Check back soon or add your own!");
            empty.setFont(Theme.smallFont());
            empty.setForeground(Theme.textMuted());
            empty.setBorder(new EmptyBorder(16, 4, 16, 4));
            list.add(empty);
        } else {
            for (int i = 0; i < items.size(); i++) {
                var sk = items.get(i);
                JPanel row = new JPanel(new BorderLayout(12, 0));
                row.setOpaque(true);
                row.setBackground(Theme.surfaceSubtle());
                row.setBorder(new EmptyBorder(12, 14, 12, 14));
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));

                JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
                left.setOpaque(false);
                left.add(new Components.AvatarView(sk.owner(), 36));
                JPanel meta = new JPanel();
                meta.setOpaque(false);
                meta.setLayout(new BoxLayout(meta, BoxLayout.Y_AXIS));
                JLabel st = new JLabel(sk.title());
                st.setFont(Theme.font(Font.BOLD, 14));
                st.setForeground(Theme.text());
                JLabel owner = new JLabel(sk.owner() + "  •  " + sk.category() + "  •  " + sk.level());
                owner.setFont(Theme.font(Font.PLAIN, 12));
                owner.setForeground(Theme.textMuted());
                meta.add(st);
                meta.add(Box.createVerticalStrut(2));
                meta.add(owner);
                left.add(meta);

                Components.SaaSButton req = new Components.SaaSButton("Request", Components.SaaSButton.Variant.PRIMARY);
                req.setBorder(new EmptyBorder(7, 14, 7, 14));
                req.addActionListener(e -> SkillModals.openRequestExchangeDialog(ctx, sk, () -> ctx.navigate(MainFrame.PAGE_DASHBOARD)));

                row.add(left, BorderLayout.CENTER);
                row.add(req, BorderLayout.EAST);
                list.add(row);
                if (i < items.size() - 1) list.add(Box.createVerticalStrut(8));
            }
        }

        card.add(head, BorderLayout.NORTH);
        card.add(list, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildActivityCard() throws Exception {
        Components.RoundedPanel card = new Components.RoundedPanel(14, 4, false);
        card.setLayout(new BorderLayout(0, 14));
        card.setBorder(new EmptyBorder(20, 22, 20, 22));
        card.setAlignmentX(LEFT_ALIGNMENT);

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        JLabel t = new JLabel("Recent Activity");
        t.setFont(Theme.h2Font());
        t.setForeground(Theme.text());
        JLabel s = new JLabel("Latest exchanges & updates");
        s.setFont(Theme.font(Font.PLAIN, 12));
        s.setForeground(Theme.textMuted());
        titles.add(t);
        titles.add(Box.createVerticalStrut(2));
        titles.add(s);

        Components.SaaSButton manageBtn = new Components.SaaSButton("Manage", Components.SaaSButton.Variant.GHOST);
        manageBtn.addActionListener(e -> ctx.navigate(MainFrame.PAGE_EXCHANGES));
        head.add(titles, BorderLayout.WEST);
        head.add(manageBtn, BorderLayout.EAST);

        JPanel timeline = new JPanel();
        timeline.setOpaque(false);
        timeline.setLayout(new BoxLayout(timeline, BoxLayout.Y_AXIS));

        List<SkillService.ExchangeDetail> exchanges = ctx.skillService().exchangeDetails(ctx.user().id());
        List<SkillService.NotificationItem> notifs = ctx.skillService().notificationsDetailed(ctx.user().id());
        SimpleDateFormat fmt = new SimpleDateFormat("MMM d, HH:mm");

        int count = 0;
        for (int i = 0; i < Math.min(4, exchanges.size()); i++) {
            var ex = exchanges.get(i);
            boolean incoming = ex.ownerId() == ctx.user().id();
            String desc = incoming
                    ? ex.requesterName() + " requested \"" + ex.skillTitle() + "\""
                    : "You requested \"" + ex.skillTitle() + "\" from " + ex.ownerName();
            String when = ex.created() == null ? "" : fmt.format(ex.created());
            timeline.add(activityRow(desc, ex.status() + "  •  " + when, statusColor(ex.status())));
            timeline.add(Box.createVerticalStrut(10));
            count++;
        }
        for (int i = 0; i < Math.min(3, notifs.size()); i++) {
            var n = notifs.get(i);
            String when = n.created() == null ? "" : fmt.format(n.created());
            timeline.add(activityRow(n.body(), when, Theme.INDIGO));
            timeline.add(Box.createVerticalStrut(10));
            count++;
        }

        if (count == 0) {
            JLabel empty = new JLabel("<html>No activity yet. Request an exchange from Explore Skills to get started!</html>");
            empty.setFont(Theme.smallFont());
            empty.setForeground(Theme.textMuted());
            empty.setBorder(new EmptyBorder(20, 4, 20, 4));
            timeline.add(empty);
        }

        card.add(head, BorderLayout.NORTH);
        card.add(timeline, BorderLayout.CENTER);
        return card;
    }

    private Color statusColor(String status) {
        return switch (status == null ? "" : status.toUpperCase()) {
            case "COMPLETED", "ACCEPTED" -> Theme.SUCCESS;
            case "DECLINED" -> Theme.DANGER;
            default -> Theme.WARNING;
        };
    }

    private JPanel activityRow(String title, String sub, Color dotColor) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));

        JPanel dot = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(dotColor);
                g2.fillOval(4, 6, 8, 8);
                g2.dispose();
            }
        };
        dot.setOpaque(false);
        dot.setPreferredSize(new Dimension(16, 20));

        JPanel txt = new JPanel();
        txt.setOpaque(false);
        txt.setLayout(new BoxLayout(txt, BoxLayout.Y_AXIS));
        JLabel t = new JLabel("<html>" + Components.escapeHtml(title) + "</html>");
        t.setFont(Theme.font(Font.BOLD, 13));
        t.setForeground(Theme.text());
        JLabel s = new JLabel(sub);
        s.setFont(Theme.font(Font.PLAIN, 11));
        s.setForeground(Theme.textMuted());
        txt.add(t);
        txt.add(Box.createVerticalStrut(2));
        txt.add(s);

        row.add(dot, BorderLayout.WEST);
        row.add(txt, BorderLayout.CENTER);
        return row;
    }
}
