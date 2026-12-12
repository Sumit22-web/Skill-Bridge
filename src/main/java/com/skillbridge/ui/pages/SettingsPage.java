package com.skillbridge.ui.pages;

import com.skillbridge.db.Database;
import com.skillbridge.ui.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class SettingsPage extends JPanel {
    private final AppContext ctx;

    public SettingsPage(AppContext ctx) throws Exception {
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

        // 1. Appearance Card (Light / Dark Mode)
        container.add(buildAppearanceCard());
        container.add(Box.createVerticalStrut(18));

        // 2. Two-column Security & Database Status
        JPanel row = new JPanel(new GridLayout(1, 2, 18, 0));
        row.setOpaque(false);
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.add(buildSecurityCard());
        row.add(buildDatabaseCard());
        container.add(row);

        // 3. Admin Users Overview (if ADMIN)
        if ("ADMIN".equalsIgnoreCase(ctx.user().role())) {
            container.add(Box.createVerticalStrut(18));
            container.add(buildAdminUsersCard());
        }

        add(Components.cleanScroll(container), BorderLayout.CENTER);
    }

    private JPanel buildAppearanceCard() {
        Components.RoundedPanel card = new Components.RoundedPanel(14, 4, false);
        card.setLayout(new BorderLayout(0, 14));
        card.setBorder(new EmptyBorder(20, 24, 20, 24));
        card.setAlignmentX(LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 210));

        JPanel head = new JPanel();
        head.setOpaque(false);
        head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));
        JLabel t = new JLabel("Appearance");
        t.setFont(Theme.h2Font());
        t.setForeground(Theme.text());
        JLabel s = new JLabel("Choose how SkillBridge looks across your desktop workspace.");
        s.setFont(Theme.smallFont());
        s.setForeground(Theme.textMuted());
        head.add(t);
        head.add(Box.createVerticalStrut(2));
        head.add(s);

        JPanel choices = new JPanel(new GridLayout(1, 2, 16, 0));
        choices.setOpaque(false);
        choices.add(themeOptionCard("Light Mode", "Crisp SaaS daylight workspace (#F8FAFC)", false, Icons.Kind.SUN));
        choices.add(themeOptionCard("Dark Mode", "Focused obsidian slate palette (#0B1120)", true, Icons.Kind.MOON));

        card.add(head, BorderLayout.NORTH);
        card.add(choices, BorderLayout.CENTER);
        return card;
    }

    private JPanel themeOptionCard(String title, String desc, boolean dark, Icons.Kind icon) {
        boolean active = Theme.isDark() == dark;
        Components.RoundedPanel opt = new Components.RoundedPanel(12, 2, true);
        opt.setColors(
                () -> active ? Theme.indigoSoft() : Theme.surfaceSubtle(),
                () -> active ? Theme.INDIGO : Theme.border()
        );
        opt.setLayout(new BorderLayout(12, 0));
        opt.setBorder(new EmptyBorder(16, 18, 16, 18));
        opt.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        opt.add(new JLabel(Icons.get(icon, 22, active ? Theme.INDIGO : Theme.textMuted())), BorderLayout.WEST);

        JPanel txt = new JPanel();
        txt.setOpaque(false);
        txt.setLayout(new BoxLayout(txt, BoxLayout.Y_AXIS));
        JLabel t = new JLabel(title);
        t.setFont(Theme.h3Font());
        t.setForeground(Theme.text());
        JLabel d = new JLabel(desc);
        d.setFont(Theme.font(Font.PLAIN, 12));
        d.setForeground(Theme.textMuted());
        txt.add(t);
        txt.add(Box.createVerticalStrut(2));
        txt.add(d);
        opt.add(txt, BorderLayout.CENTER);

        if (active) {
            opt.add(new Components.BadgeLabel("ACTIVE", Theme.INDIGO, Color.WHITE), BorderLayout.EAST);
        }

        opt.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (Theme.isDark() != dark) {
                    Theme.applyTheme(dark);
                }
            }
        });
        return opt;
    }

    private JPanel buildSecurityCard() {
        Components.RoundedPanel card = new Components.RoundedPanel(14, 4, false);
        card.setLayout(new BorderLayout(0, 14));
        card.setBorder(new EmptyBorder(20, 24, 20, 24));

        JPanel head = new JPanel();
        head.setOpaque(false);
        head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));
        JLabel t = new JLabel("Account Security");
        t.setFont(Theme.h2Font());
        t.setForeground(Theme.text());
        JLabel s = new JLabel("Update your PBKDF2-protected password.");
        s.setFont(Theme.smallFont());
        s.setForeground(Theme.textMuted());
        head.add(t);
        head.add(Box.createVerticalStrut(2));
        head.add(s);

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        Components.StyledPasswordField currentPass = new Components.StyledPasswordField("Current password");
        Components.StyledPasswordField newPass = new Components.StyledPasswordField("New password (min 8 chars)");
        Components.StyledPasswordField confirmPass = new Components.StyledPasswordField("Confirm new password");

        currentPass.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        newPass.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        confirmPass.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        currentPass.setAlignmentX(LEFT_ALIGNMENT);
        newPass.setAlignmentX(LEFT_ALIGNMENT);
        confirmPass.setAlignmentX(LEFT_ALIGNMENT);

        Components.SaaSButton saveBtn = new Components.SaaSButton("Update Password", Icons.get(Icons.Kind.SHIELD, 15, Color.WHITE), Components.SaaSButton.Variant.PRIMARY);
        saveBtn.setAlignmentX(LEFT_ALIGNMENT);
        saveBtn.addActionListener(e -> {
            char[] cur = currentPass.getPassword();
            char[] nw = newPass.getPassword();
            char[] cf = confirmPass.getPassword();
            if (!java.util.Arrays.equals(nw, cf)) {
                Components.showError(this, "New passwords do not match.");
                return;
            }
            try {
                ctx.authService().changePassword(ctx.user().id(), cur, nw);
                currentPass.setText("");
                newPass.setText("");
                confirmPass.setText("");
                Components.showSuccess(this, "Password updated successfully.");
            } catch (Exception ex) {
                Components.showError(this, ex.getMessage());
            }
        });

        form.add(currentPass);
        form.add(Box.createVerticalStrut(10));
        form.add(newPass);
        form.add(Box.createVerticalStrut(10));
        form.add(confirmPass);
        form.add(Box.createVerticalStrut(14));
        form.add(saveBtn);

        card.add(head, BorderLayout.NORTH);
        card.add(form, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildDatabaseCard() {
        Components.RoundedPanel card = new Components.RoundedPanel(14, 4, false);
        card.setLayout(new BorderLayout(0, 14));
        card.setBorder(new EmptyBorder(20, 24, 20, 24));

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        JLabel t = new JLabel("MySQL Connection");
        t.setFont(Theme.h2Font());
        t.setForeground(Theme.text());
        boolean connected = Database.testConnection();
        Components.BadgeLabel status = new Components.BadgeLabel(
                connected ? "CONNECTED" : "DISCONNECTED",
                connected ? Theme.successSoft() : Theme.dangerSoft(),
                connected ? Theme.successText() : Theme.dangerText()
        );
        head.add(t, BorderLayout.WEST);
        head.add(status, BorderLayout.EAST);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        body.add(infoRow("JDBC Endpoint", Database.getUrl()));
        body.add(Box.createVerticalStrut(10));
        body.add(infoRow("Signed-in Account", ctx.user().email() + " (" + ctx.user().role() + ")"));
        body.add(Box.createVerticalStrut(10));
        body.add(infoRow("Managed Tables", "users, skills, exchange_requests, notifications, messages"));

        card.add(head, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private JPanel infoRow(String k, String v) {
        JPanel p = new JPanel();
        p.setOpaque(true);
        p.setBackground(Theme.surfaceSubtle());
        p.setBorder(new EmptyBorder(10, 12, 10, 12));
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        p.setAlignmentX(LEFT_ALIGNMENT);

        JLabel kl = new JLabel(k);
        kl.setFont(Theme.font(Font.BOLD, 11));
        kl.setForeground(Theme.textMuted());
        JLabel vl = new JLabel("<html><div style='width:340px;'>" + Components.escapeHtml(v) + "</div></html>");
        vl.setFont(Theme.smallFont());
        vl.setForeground(Theme.text());
        p.add(kl);
        p.add(Box.createVerticalStrut(2));
        p.add(vl);
        return p;
    }

    private JPanel buildAdminUsersCard() throws Exception {
        Components.RoundedPanel card = new Components.RoundedPanel(14, 4, false);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(20, 24, 20, 24));
        card.setAlignmentX(LEFT_ALIGNMENT);

        JLabel t = new JLabel("Admin Directory — Registered Users");
        t.setFont(Theme.h2Font());
        t.setForeground(Theme.text());

        DefaultTableModel model = new DefaultTableModel(new String[]{"ID", "Name", "Email", "Department", "Role", "Joined"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        for (var u : ctx.skillService().allUsersForAdmin()) {
            model.addRow(new Object[]{u.id(), u.name(), u.email(), u.department(), u.role(), u.created()});
        }
        JTable table = new JTable(model);
        table.setRowHeight(34);
        table.setFont(Theme.smallFont());
        table.getTableHeader().setFont(Theme.font(Font.BOLD, 12));
        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(0, 200));
        scroll.setBorder(BorderFactory.createLineBorder(Theme.border(), 1));

        card.add(t, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }
}
