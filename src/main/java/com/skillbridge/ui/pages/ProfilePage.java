package com.skillbridge.ui.pages;

import com.skillbridge.service.SkillService;
import com.skillbridge.ui.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class ProfilePage extends JPanel {
    private final AppContext ctx;

    public ProfilePage(AppContext ctx) throws Exception {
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

        var u = ctx.user();
        List<SkillService.Skill> mySkills = ctx.skillService().mySkills(u.id());
        List<SkillService.Skill> offered = mySkills.stream().filter(s -> "TEACH".equalsIgnoreCase(s.type())).toList();
        List<SkillService.Skill> interested = mySkills.stream().filter(s -> "LEARN".equalsIgnoreCase(s.type())).toList();

        // 1. Profile Header Card
        Components.RoundedPanel headerCard = new Components.RoundedPanel(14, 4, false);
        headerCard.setLayout(new BorderLayout(22, 0));
        headerCard.setBorder(new EmptyBorder(26, 28, 26, 28));
        headerCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 148));
        headerCard.setAlignmentX(LEFT_ALIGNMENT);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 4));
        left.setOpaque(false);
        left.add(new Components.AvatarView(u.name(), 74, true));

        JPanel identity = new JPanel();
        identity.setOpaque(false);
        identity.setLayout(new BoxLayout(identity, BoxLayout.Y_AXIS));

        JPanel nameRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        nameRow.setOpaque(false);
        nameRow.setAlignmentX(LEFT_ALIGNMENT);
        JLabel name = new JLabel(u.name());
        name.setFont(Theme.displayFont());
        name.setForeground(Theme.text());
        nameRow.add(name);
        nameRow.add(Components.BadgeLabel.neutral(u.department() + " Department"));
        nameRow.add(new Components.BadgeLabel(u.role(), Theme.indigoSoft(), Theme.indigoText()));

        JLabel email = new JLabel(u.email());
        email.setFont(Theme.bodyFont());
        email.setForeground(Theme.textMuted());
        email.setAlignmentX(LEFT_ALIGNMENT);

        identity.add(nameRow);
        identity.add(Box.createVerticalStrut(6));
        identity.add(email);
        left.add(identity);

        JPanel rightBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 22));
        rightBtns.setOpaque(false);
        Components.SaaSButton editBtn = new Components.SaaSButton("Edit Profile", Icons.get(Icons.Kind.EDIT, 15, Color.WHITE), Components.SaaSButton.Variant.PRIMARY);
        editBtn.addActionListener(e -> openEditProfileDialog());
        rightBtns.add(editBtn);

        headerCard.add(left, BorderLayout.CENTER);
        headerCard.add(rightBtns, BorderLayout.EAST);

        // 2. Bio Card
        Components.RoundedPanel bioCard = new Components.RoundedPanel(14, 4, false);
        bioCard.setLayout(new BorderLayout(0, 10));
        bioCard.setBorder(new EmptyBorder(20, 24, 20, 24));
        bioCard.setAlignmentX(LEFT_ALIGNMENT);
        bioCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));

        JLabel bioTitle = new JLabel("About Me");
        bioTitle.setFont(Theme.h2Font());
        bioTitle.setForeground(Theme.text());
        String bioText = (u.bio() == null || u.bio().isBlank())
                ? "You haven't added a bio yet. Click 'Edit Profile' to introduce yourself, your interests, and what you're excited to learn or teach."
                : u.bio();
        JLabel bioBody = new JLabel("<html><div style='width:800px;'>" + Components.escapeHtml(bioText) + "</div></html>");
        bioBody.setFont(Theme.bodyFont());
        bioBody.setForeground(Theme.textMuted());
        bioCard.add(bioTitle, BorderLayout.NORTH);
        bioCard.add(bioBody, BorderLayout.CENTER);

        // 3. Skills Offered & Interested In Grid
        JPanel skillsGrid = new JPanel(new GridLayout(1, 2, 18, 0));
        skillsGrid.setOpaque(false);
        skillsGrid.setAlignmentX(LEFT_ALIGNMENT);

        skillsGrid.add(buildSkillListCard("Skills Offered", "Topics you teach to classmates", offered, "TEACH"));
        skillsGrid.add(buildSkillListCard("Skills Interested In", "Topics you want to learn from peers", interested, "LEARN"));

        container.add(headerCard);
        container.add(Box.createVerticalStrut(18));
        container.add(bioCard);
        container.add(Box.createVerticalStrut(18));
        container.add(skillsGrid);

        add(Components.cleanScroll(container), BorderLayout.CENTER);
    }

    private JPanel buildSkillListCard(String title, String subtitle, List<SkillService.Skill> items, String type) {
        Components.RoundedPanel card = new Components.RoundedPanel(14, 4, false);
        card.setLayout(new BorderLayout(0, 14));
        card.setBorder(new EmptyBorder(20, 22, 20, 22));

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        JPanel txt = new JPanel();
        txt.setOpaque(false);
        txt.setLayout(new BoxLayout(txt, BoxLayout.Y_AXIS));
        JLabel t = new JLabel(title + " (" + items.size() + ")");
        t.setFont(Theme.h2Font());
        t.setForeground(Theme.text());
        JLabel s = new JLabel(subtitle);
        s.setFont(Theme.font(Font.PLAIN, 12));
        s.setForeground(Theme.textMuted());
        txt.add(t);
        txt.add(s);

        Components.SaaSButton addBtn = new Components.SaaSButton("Add", Icons.get(Icons.Kind.PLUS, 14, Theme.text()), Components.SaaSButton.Variant.SECONDARY);
        addBtn.setBorder(new EmptyBorder(6, 12, 6, 12));
        addBtn.addActionListener(e -> SkillModals.openSkillFormDialog(ctx, null, () -> ctx.navigate(MainFrame.PAGE_PROFILE)));
        head.add(txt, BorderLayout.WEST);
        head.add(addBtn, BorderLayout.EAST);

        JPanel list = new JPanel();
        list.setOpaque(false);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        if (items.isEmpty()) {
            JLabel empty = new JLabel("No " + ("TEACH".equals(type) ? "teaching" : "learning") + " skills added yet.");
            empty.setFont(Theme.smallFont());
            empty.setForeground(Theme.textMuted());
            empty.setBorder(new EmptyBorder(16, 4, 16, 4));
            list.add(empty);
        } else {
            for (int i = 0; i < items.size(); i++) {
                var sk = items.get(i);
                JPanel row = new JPanel(new BorderLayout(10, 0));
                row.setOpaque(true);
                row.setBackground(Theme.surfaceSubtle());
                row.setBorder(new EmptyBorder(10, 14, 10, 14));
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));

                JPanel l = new JPanel();
                l.setOpaque(false);
                l.setLayout(new BoxLayout(l, BoxLayout.Y_AXIS));
                JLabel st = new JLabel(sk.title());
                st.setFont(Theme.font(Font.BOLD, 13));
                st.setForeground(Theme.text());
                JLabel cat = new JLabel(sk.category());
                cat.setFont(Theme.font(Font.PLAIN, 11));
                cat.setForeground(Theme.textMuted());
                l.add(st);
                l.add(cat);

                row.add(l, BorderLayout.CENTER);
                row.add(Components.BadgeLabel.level(sk.level()), BorderLayout.EAST);
                list.add(row);
                if (i < items.size() - 1) list.add(Box.createVerticalStrut(8));
            }
        }

        card.add(head, BorderLayout.NORTH);
        card.add(list, BorderLayout.CENTER);
        return card;
    }

    private void openEditProfileDialog() {
        var u = ctx.user();
        JDialog dlg = new JDialog(ctx.window(), "Edit Profile", Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setSize(470, 420);
        dlg.setLocationRelativeTo(ctx.window());
        dlg.setResizable(false);

        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(Theme.bg());
        root.setBorder(new EmptyBorder(22, 24, 22, 24));

        JLabel head = new JLabel("Update your student profile");
        head.setFont(Theme.h2Font());
        head.setForeground(Theme.text());

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        Components.StyledTextField nameField = new Components.StyledTextField("Full name");
        nameField.setText(u.name());
        nameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        nameField.setAlignmentX(LEFT_ALIGNMENT);

        Components.StyledTextField deptField = new Components.StyledTextField("Department");
        deptField.setText(u.department());
        deptField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        deptField.setAlignmentX(LEFT_ALIGNMENT);

        JTextArea bioArea = new JTextArea(u.bio() == null ? "" : u.bio(), 4, 30);
        bioArea.setLineWrap(true);
        bioArea.setWrapStyleWord(true);
        bioArea.setFont(Theme.bodyFont());
        bioArea.setBackground(Theme.inputBg());
        bioArea.setForeground(Theme.text());
        bioArea.setCaretColor(Theme.text());
        bioArea.setBorder(new EmptyBorder(10, 12, 10, 12));
        JScrollPane bioScroll = new JScrollPane(bioArea);
        bioScroll.setBorder(BorderFactory.createLineBorder(Theme.border(), 1));
        bioScroll.setAlignmentX(LEFT_ALIGNMENT);

        form.add(label("Full Name"));
        form.add(Box.createVerticalStrut(5));
        form.add(nameField);
        form.add(Box.createVerticalStrut(12));
        form.add(label("Department"));
        form.add(Box.createVerticalStrut(5));
        form.add(deptField);
        form.add(Box.createVerticalStrut(12));
        form.add(label("Bio / About Me"));
        form.add(Box.createVerticalStrut(5));
        form.add(bioScroll);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        Components.SaaSButton cancel = new Components.SaaSButton("Cancel", Components.SaaSButton.Variant.SECONDARY);
        Components.SaaSButton save = new Components.SaaSButton("Save Changes", Icons.get(Icons.Kind.CHECK, 15, Color.WHITE), Components.SaaSButton.Variant.PRIMARY);
        cancel.addActionListener(e -> dlg.dispose());
        save.addActionListener(e -> {
            if (nameField.getText().isBlank()) {
                Components.showError(dlg, "Name cannot be empty.");
                return;
            }
            try {
                ctx.skillService().updateProfile(u.id(), nameField.getText(), deptField.getText(), bioArea.getText());
                ctx.refreshUser();
                dlg.dispose();
                ctx.navigate(MainFrame.PAGE_PROFILE);
                Components.showSuccess(ctx.window(), "Profile updated successfully!");
            } catch (Exception ex) {
                Components.showError(dlg, ex.getMessage());
            }
        });
        actions.add(cancel);
        actions.add(save);

        root.add(head, BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);
        root.add(actions, BorderLayout.SOUTH);
        dlg.setContentPane(root);
        dlg.setVisible(true);
    }

    private JLabel label(String s) {
        JLabel l = new JLabel(s);
        l.setFont(Theme.font(Font.BOLD, 12));
        l.setForeground(Theme.text());
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }
}
