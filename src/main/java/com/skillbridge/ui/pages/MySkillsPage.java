package com.skillbridge.ui.pages;

import com.skillbridge.service.SkillService;
import com.skillbridge.ui.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class MySkillsPage extends JPanel {
    private final AppContext ctx;
    private final JPanel listHost = new JPanel();
    private String filterType = "ALL";
    private JPanel tabsPanel;

    public MySkillsPage(AppContext ctx) {
        this.ctx = ctx;
        setLayout(new BorderLayout(0, 18));
        setBackground(Theme.bg());
        setBorder(new EmptyBorder(24, 28, 28, 28));

        buildHeader();
        buildList();
        loadSkills();
    }

    private void buildHeader() {
        JPanel top = new JPanel(new BorderLayout(12, 0));
        top.setOpaque(false);

        tabsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        tabsPanel.setOpaque(false);
        rebuildTabs();

        Components.SaaSButton addBtn = new Components.SaaSButton(
                "Add a Skill",
                Icons.get(Icons.Kind.PLUS, 15, Color.WHITE),
                Components.SaaSButton.Variant.PRIMARY
        );
        addBtn.addActionListener(e -> SkillModals.openSkillFormDialog(ctx, null, this::loadSkills));

        top.add(tabsPanel, BorderLayout.WEST);
        top.add(addBtn, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);
    }

    private void rebuildTabs() {
        tabsPanel.removeAll();
        tabsPanel.add(tabBtn("All Skills", "ALL"));
        tabsPanel.add(tabBtn("I Teach", "TEACH"));
        tabsPanel.add(tabBtn("Want to Learn", "LEARN"));
        tabsPanel.revalidate();
        tabsPanel.repaint();
    }

    private Components.SaaSButton tabBtn(String label, String key) {
        boolean active = key.equals(filterType);
        Components.SaaSButton b = new Components.SaaSButton(
                label,
                active ? Components.SaaSButton.Variant.NAVY : Components.SaaSButton.Variant.SECONDARY
        );
        b.setRadius(999);
        b.setBorder(new EmptyBorder(8, 16, 8, 16));
        b.addActionListener(e -> {
            filterType = key;
            rebuildTabs();
            loadSkills();
        });
        return b;
    }

    private void buildList() {
        listHost.setOpaque(false);
        listHost.setLayout(new GridLayout(0, 2, 16, 16));

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(listHost, BorderLayout.NORTH);
        add(Components.cleanScroll(wrapper), BorderLayout.CENTER);
    }

    private void loadSkills() {
        listHost.removeAll();
        try {
            List<SkillService.Skill> all = ctx.skillService().mySkills(ctx.user().id());
            List<SkillService.Skill> filtered = all.stream()
                    .filter(s -> filterType.equals("ALL") || filterType.equalsIgnoreCase(s.type()))
                    .toList();

            if (filtered.isEmpty()) {
                listHost.setLayout(new BorderLayout());
                listHost.add(Components.emptyState(
                        Icons.Kind.MY_SKILLS,
                        all.isEmpty() ? "No skills published yet" : "No skills in this filter",
                        "List the skills you can teach or topics you want to learn so peers can match with you.",
                        "Publish your first skill",
                        () -> SkillModals.openSkillFormDialog(ctx, null, this::loadSkills)
                ), BorderLayout.CENTER);
            } else {
                listHost.setLayout(new GridLayout(0, 2, 16, 16));
                for (var sk : filtered) {
                    listHost.add(buildMySkillCard(sk));
                }
            }
        } catch (Exception ex) {
            Components.showError(this, ex.getMessage());
        }
        listHost.revalidate();
        listHost.repaint();
    }

    private JPanel buildMySkillCard(SkillService.Skill sk) {
        Components.RoundedPanel card = new Components.RoundedPanel(14, 4, true);
        card.setLayout(new BorderLayout(0, 14));
        card.setBorder(new EmptyBorder(20, 22, 20, 22));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JPanel badges = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        badges.setOpaque(false);
        badges.add(Components.BadgeLabel.skillType(sk.type()));
        badges.add(Components.BadgeLabel.level(sk.level()));
        badges.add(Components.BadgeLabel.neutral(sk.category()));
        top.add(badges, BorderLayout.WEST);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        JLabel title = new JLabel(sk.title());
        title.setFont(Theme.h2Font());
        title.setForeground(Theme.text());
        title.setAlignmentX(LEFT_ALIGNMENT);

        String d = (sk.description() == null || sk.description().isBlank()) ? "No description provided." : sk.description();
        JLabel desc = new JLabel("<html><div style='width:360px;'>" + Components.escapeHtml(d) + "</div></html>");
        desc.setFont(Theme.smallFont());
        desc.setForeground(Theme.textMuted());
        desc.setAlignmentX(LEFT_ALIGNMENT);

        body.add(title);
        body.add(Box.createVerticalStrut(6));
        body.add(desc);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.setBorder(new EmptyBorder(8, 0, 0, 0));

        Components.SaaSButton edit = new Components.SaaSButton("Edit", Icons.get(Icons.Kind.EDIT, 14, Theme.text()), Components.SaaSButton.Variant.SECONDARY);
        edit.setBorder(new EmptyBorder(7, 12, 7, 12));
        edit.addActionListener(e -> SkillModals.openSkillFormDialog(ctx, sk, this::loadSkills));

        Components.SaaSButton del = new Components.SaaSButton("Delete", Icons.get(Icons.Kind.TRASH, 14, Theme.dangerText()), Components.SaaSButton.Variant.DANGER);
        del.setBorder(new EmptyBorder(7, 12, 7, 12));
        del.addActionListener(e -> {
            int ok = JOptionPane.showConfirmDialog(ctx.window(),
                    "Delete \"" + sk.title() + "\"? Any linked exchange requests will also be removed.",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION) {
                try {
                    ctx.skillService().deleteSkill(sk.id(), ctx.user().id());
                    ctx.refreshBadges();
                    loadSkills();
                } catch (Exception ex) {
                    Components.showError(this, ex.getMessage());
                }
            }
        });

        actions.add(edit);
        actions.add(del);

        card.add(top, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        card.add(actions, BorderLayout.SOUTH);
        return card;
    }
}
