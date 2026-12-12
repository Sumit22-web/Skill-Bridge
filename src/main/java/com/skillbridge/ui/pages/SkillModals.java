package com.skillbridge.ui.pages;

import com.skillbridge.service.SkillService;
import com.skillbridge.ui.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public final class SkillModals {
    private static final String[] CATEGORIES = {
        "Programming", "Web Dev", "Data Science", "Design", "Languages", "Business", "Math", "Music", "Other"
    };
    private static final String[] LEVELS = {"Beginner", "Intermediate", "Advanced"};

    private SkillModals() {}

    public static void openRequestExchangeDialog(AppContext ctx, SkillService.SkillDetail skill, Runnable onSuccess) {
        JDialog dlg = new JDialog(ctx.window(), "Request Skill Exchange", Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setSize(480, 390);
        dlg.setLocationRelativeTo(ctx.window());
        dlg.setResizable(false);

        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(Theme.bg());
        root.setBorder(new EmptyBorder(22, 24, 22, 24));

        // Skill summary card
        Components.RoundedPanel summary = new Components.RoundedPanel(12, 2, false);
        summary.setLayout(new BorderLayout(12, 6));
        summary.setBorder(new EmptyBorder(14, 16, 14, 16));
        summary.add(new Components.AvatarView(skill.owner(), 40), BorderLayout.WEST);

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        JLabel t = new JLabel(skill.title());
        t.setFont(Theme.h3Font());
        t.setForeground(Theme.text());
        JLabel meta = new JLabel("Hosted by " + skill.owner() + "  •  " + skill.ownerDepartment() + "  •  " + skill.level());
        meta.setFont(Theme.smallFont());
        meta.setForeground(Theme.textMuted());
        info.add(t);
        info.add(Box.createVerticalStrut(3));
        info.add(meta);
        summary.add(info, BorderLayout.CENTER);

        // Message area
        JPanel form = new JPanel(new BorderLayout(0, 8));
        form.setOpaque(false);
        JLabel lbl = new JLabel("Introduce yourself & propose a schedule or skill swap");
        lbl.setFont(Theme.font(Font.BOLD, 12));
        lbl.setForeground(Theme.text());

        JTextArea msgArea = new JTextArea(4, 30);
        msgArea.setLineWrap(true);
        msgArea.setWrapStyleWord(true);
        msgArea.setFont(Theme.bodyFont());
        msgArea.setBackground(Theme.inputBg());
        msgArea.setForeground(Theme.text());
        msgArea.setCaretColor(Theme.text());
        msgArea.setBorder(new EmptyBorder(10, 12, 10, 12));
        JScrollPane scroll = new JScrollPane(msgArea);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.border(), 1));

        form.add(lbl, BorderLayout.NORTH);
        form.add(scroll, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        Components.SaaSButton cancel = new Components.SaaSButton("Cancel", Components.SaaSButton.Variant.SECONDARY);
        Components.SaaSButton send = new Components.SaaSButton("Send Request", Icons.get(Icons.Kind.SEND, 15, Color.WHITE), Components.SaaSButton.Variant.PRIMARY);
        cancel.addActionListener(e -> dlg.dispose());
        send.addActionListener(e -> {
            try {
                ctx.skillService().request(skill.id(), ctx.user().id(), skill.ownerId(), msgArea.getText());
                dlg.dispose();
                ctx.refreshBadges();
                Components.showSuccess(ctx.window(), "Exchange request sent to " + skill.owner() + "!");
                if (onSuccess != null) onSuccess.run();
            } catch (Exception ex) {
                Components.showError(dlg, ex.getMessage());
            }
        });
        actions.add(cancel);
        actions.add(send);

        root.add(summary, BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);
        root.add(actions, BorderLayout.SOUTH);
        dlg.setContentPane(root);
        dlg.setVisible(true);
    }

    public static void openSkillFormDialog(AppContext ctx, SkillService.Skill existing, Runnable onSuccess) {
        boolean isEdit = existing != null;
        JDialog dlg = new JDialog(ctx.window(), isEdit ? "Edit Skill" : "Publish a New Skill", Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setSize(500, 500);
        dlg.setLocationRelativeTo(ctx.window());
        dlg.setResizable(false);

        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(Theme.bg());
        root.setBorder(new EmptyBorder(22, 24, 22, 24));

        JLabel header = new JLabel(isEdit ? "Update skill details" : "Share what you can teach or want to learn");
        header.setFont(Theme.h2Font());
        header.setForeground(Theme.text());

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        Components.StyledTextField titleField = new Components.StyledTextField("e.g., React & TypeScript, UI/UX in Figma");
        if (isEdit) titleField.setText(existing.title());
        titleField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        titleField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JComboBox<String> catBox = new JComboBox<>(CATEGORIES);
        catBox.setEditable(true);
        catBox.setFont(Theme.bodyFont());
        if (isEdit) catBox.setSelectedItem(existing.category());
        catBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        catBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel row2 = new JPanel(new GridLayout(1, 2, 12, 0));
        row2.setOpaque(false);
        row2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        row2.setAlignmentX(Component.LEFT_ALIGNMENT);

        JComboBox<String> levelBox = new JComboBox<>(LEVELS);
        levelBox.setFont(Theme.bodyFont());
        if (isEdit) levelBox.setSelectedItem(existing.level());

        JComboBox<String> typeBox = new JComboBox<>(new String[]{"TEACH", "LEARN"});
        typeBox.setFont(Theme.bodyFont());
        if (isEdit) typeBox.setSelectedItem(existing.type());

        row2.add(labeled("Proficiency Level", levelBox));
        row2.add(labeled("Exchange Type", typeBox));

        JTextArea descArea = new JTextArea(4, 30);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setFont(Theme.bodyFont());
        descArea.setBackground(Theme.inputBg());
        descArea.setForeground(Theme.text());
        descArea.setCaretColor(Theme.text());
        descArea.setBorder(new EmptyBorder(10, 12, 10, 12));
        if (isEdit) descArea.setText(existing.description());
        JScrollPane descScroll = new JScrollPane(descArea);
        descScroll.setBorder(BorderFactory.createLineBorder(Theme.border(), 1));
        descScroll.setAlignmentX(Component.LEFT_ALIGNMENT);

        form.add(fieldLabel("Skill Title"));
        form.add(Box.createVerticalStrut(5));
        form.add(titleField);
        form.add(Box.createVerticalStrut(12));
        form.add(fieldLabel("Category"));
        form.add(Box.createVerticalStrut(5));
        form.add(catBox);
        form.add(Box.createVerticalStrut(12));
        form.add(row2);
        form.add(Box.createVerticalStrut(12));
        form.add(fieldLabel("Description"));
        form.add(Box.createVerticalStrut(5));
        form.add(descScroll);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        Components.SaaSButton cancel = new Components.SaaSButton("Cancel", Components.SaaSButton.Variant.SECONDARY);
        Components.SaaSButton save = new Components.SaaSButton(isEdit ? "Save Changes" : "Publish Skill", Icons.get(Icons.Kind.CHECK, 15, Color.WHITE), Components.SaaSButton.Variant.PRIMARY);
        cancel.addActionListener(e -> dlg.dispose());
        save.addActionListener(e -> {
            String title = titleField.getText().trim();
            Object catObj = catBox.getEditor().getItem();
            String cat = catObj == null ? "Other" : catObj.toString().trim();
            String lvl = (String) levelBox.getSelectedItem();
            String tp = (String) typeBox.getSelectedItem();
            String desc = descArea.getText().trim();

            if (title.isEmpty()) {
                Components.showError(dlg, "Skill title is required.");
                return;
            }
            try {
                if (isEdit) {
                    ctx.skillService().updateSkill(existing.id(), ctx.user().id(), title, cat, lvl, tp, desc);
                } else {
                    ctx.skillService().addSkill(ctx.user().id(), title, cat, lvl, tp, desc);
                }
                dlg.dispose();
                ctx.refreshBadges();
                if (onSuccess != null) onSuccess.run();
            } catch (Exception ex) {
                Components.showError(dlg, ex.getMessage());
            }
        });
        actions.add(cancel);
        actions.add(save);

        root.add(header, BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);
        root.add(actions, BorderLayout.SOUTH);
        dlg.setContentPane(root);
        dlg.setVisible(true);
    }

    private static JPanel labeled(String text, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout(0, 5));
        p.setOpaque(false);
        p.add(fieldLabel(text), BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private static JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.font(Font.BOLD, 12));
        l.setForeground(Theme.text());
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }
}
