package com.skillbridge.ui.pages;

import com.skillbridge.service.SkillService;
import com.skillbridge.ui.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.List;

public class ExploreSkillsPage extends JPanel {
    private final AppContext ctx;
    private final Components.SearchField searchField = new Components.SearchField("Search skills, categories, descriptions, or peers...");
    private final JPanel cardsGrid = new JPanel();
    private final JLabel countLabel = new JLabel();

    private String selectedCategory = "All";
    private String selectedLevel = "All";
    private String selectedType = "All";

    private JPanel categoryPills;
    private JPanel levelPills;
    private JPanel typePills;

    public ExploreSkillsPage(AppContext ctx, String initialQuery) throws Exception {
        this.ctx = ctx;
        setLayout(new BorderLayout(0, 18));
        setBackground(Theme.bg());
        setBorder(new EmptyBorder(24, 28, 28, 28));

        if (initialQuery != null && !initialQuery.isBlank()) {
            searchField.setText(initialQuery);
        }

        buildFilterHeader();
        buildResultsArea();
        loadSkills();
    }

    private void buildFilterHeader() throws Exception {
        Components.RoundedPanel filterCard = new Components.RoundedPanel(14, 4, false);
        filterCard.setLayout(new BoxLayout(filterCard, BoxLayout.Y_AXIS));
        filterCard.setBorder(new EmptyBorder(18, 20, 18, 20));

        // Top search + count row
        JPanel topRow = new JPanel(new BorderLayout(12, 0));
        topRow.setOpaque(false);
        topRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        topRow.setAlignmentX(LEFT_ALIGNMENT);

        searchField.getField().getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { loadSkills(); }
            @Override public void removeUpdate(DocumentEvent e) { loadSkills(); }
            @Override public void changedUpdate(DocumentEvent e) { loadSkills(); }
        });

        JPanel rightControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        rightControls.setOpaque(false);
        countLabel.setFont(Theme.font(Font.BOLD, 12));
        countLabel.setForeground(Theme.textMuted());

        Components.SaaSButton resetBtn = new Components.SaaSButton("Reset", Components.SaaSButton.Variant.SECONDARY);
        resetBtn.setBorder(new EmptyBorder(8, 12, 8, 12));
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            selectedCategory = "All";
            selectedLevel = "All";
            selectedType = "All";
            rebuildFilterPills();
            loadSkills();
        });

        rightControls.add(countLabel);
        rightControls.add(resetBtn);
        topRow.add(searchField, BorderLayout.CENTER);
        topRow.add(rightControls, BorderLayout.EAST);

        // Filter pills rows
        categoryPills = new JPanel(new Components.WrapLayout(FlowLayout.LEFT, 6, 6));
        categoryPills.setOpaque(false);
        categoryPills.setAlignmentX(LEFT_ALIGNMENT);

        JPanel subFilters = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 4));
        subFilters.setOpaque(false);
        subFilters.setAlignmentX(LEFT_ALIGNMENT);

        levelPills = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        levelPills.setOpaque(false);
        typePills = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        typePills.setOpaque(false);

        subFilters.add(Components.sectionLabel("LEVEL:"));
        subFilters.add(levelPills);
        subFilters.add(Box.createHorizontalStrut(8));
        subFilters.add(Components.sectionLabel("TYPE:"));
        subFilters.add(typePills);

        rebuildFilterPills();

        filterCard.add(topRow);
        filterCard.add(Box.createVerticalStrut(12));
        filterCard.add(categoryPills);
        filterCard.add(Box.createVerticalStrut(8));
        filterCard.add(subFilters);

        add(filterCard, BorderLayout.NORTH);
    }

    private void rebuildFilterPills() {
        categoryPills.removeAll();
        try {
            for (String cat : ctx.skillService().categories()) {
                categoryPills.add(pillButton(cat, cat.equals(selectedCategory), () -> {
                    selectedCategory = cat;
                    rebuildFilterPills();
                    loadSkills();
                }));
            }
        } catch (Exception ignored) {}

        levelPills.removeAll();
        for (String lvl : new String[]{"All", "Beginner", "Intermediate", "Advanced"}) {
            levelPills.add(pillButton(lvl, lvl.equals(selectedLevel), () -> {
                selectedLevel = lvl;
                rebuildFilterPills();
                loadSkills();
            }));
        }

        typePills.removeAll();
        for (String tp : new String[]{"All", "TEACH", "LEARN"}) {
            String display = switch (tp) {
                case "TEACH" -> "Offering";
                case "LEARN" -> "Seeking";
                default -> "All";
            };
            typePills.add(pillButton(display, tp.equals(selectedType), () -> {
                selectedType = tp;
                rebuildFilterPills();
                loadSkills();
            }));
        }

        categoryPills.revalidate();
        categoryPills.repaint();
        levelPills.revalidate();
        levelPills.repaint();
        typePills.revalidate();
        typePills.repaint();
    }

    private Components.SaaSButton pillButton(String text, boolean active, Runnable onClick) {
        Components.SaaSButton b = new Components.SaaSButton(
                text,
                active ? Components.SaaSButton.Variant.PRIMARY : Components.SaaSButton.Variant.SECONDARY
        );
        b.setRadius(999);
        b.setFont(Theme.font(Font.BOLD, 12));
        b.setBorder(new EmptyBorder(6, 14, 6, 14));
        b.addActionListener(e -> onClick.run());
        return b;
    }

    private void buildResultsArea() {
        cardsGrid.setOpaque(false);
        cardsGrid.setLayout(new GridLayout(0, 3, 16, 16));

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(cardsGrid, BorderLayout.NORTH);

        JScrollPane scroll = Components.cleanScroll(wrapper);
        scroll.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                int w = scroll.getViewport().getWidth();
                int cols = w >= 1020 ? 3 : (w >= 660 ? 2 : 1);
                if (((GridLayout) cardsGrid.getLayout()).getColumns() != cols) {
                    cardsGrid.setLayout(new GridLayout(0, cols, 16, 16));
                    cardsGrid.revalidate();
                }
            }
        });
        add(scroll, BorderLayout.CENTER);
    }

    private void loadSkills() {
        cardsGrid.removeAll();
        try {
            List<SkillService.SkillDetail> list = ctx.skillService().exploreSkills(
                    searchField.getText(), selectedCategory, selectedLevel, selectedType, ctx.user().id());
            countLabel.setText(list.size() + (list.size() == 1 ? " skill found" : " skills found"));

            if (list.isEmpty()) {
                cardsGrid.setLayout(new BorderLayout());
                cardsGrid.add(Components.emptyState(
                        Icons.Kind.EXPLORE,
                        "No matching skills found",
                        "Try adjusting your search keywords, category, or level filters to discover more peers.",
                        "Clear all filters",
                        () -> {
                            searchField.setText("");
                            selectedCategory = "All";
                            selectedLevel = "All";
                            selectedType = "All";
                            rebuildFilterPills();
                            loadSkills();
                        }
                ), BorderLayout.CENTER);
            } else {
                int w = getWidth();
                int cols = w >= 1020 || w == 0 ? 3 : (w >= 660 ? 2 : 1);
                cardsGrid.setLayout(new GridLayout(0, cols, 16, 16));
                for (var sk : list) {
                    cardsGrid.add(buildSkillCard(sk));
                }
            }
        } catch (Exception ex) {
            Components.showError(this, ex.getMessage());
        }
        cardsGrid.revalidate();
        cardsGrid.repaint();
    }

    private JPanel buildSkillCard(SkillService.SkillDetail sk) {
        Components.RoundedPanel card = new Components.RoundedPanel(14, 4, true);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));
        card.setPreferredSize(new Dimension(300, 248));

        // Top badges
        JPanel badges = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        badges.setOpaque(false);
        badges.add(Components.BadgeLabel.neutral(sk.category()));
        badges.add(Components.BadgeLabel.level(sk.level()));
        badges.add(Components.BadgeLabel.skillType(sk.type()));

        // Title + Description
        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("<html>" + Components.escapeHtml(sk.title()) + "</html>");
        title.setFont(Theme.h2Font());
        title.setForeground(Theme.text());
        title.setAlignmentX(LEFT_ALIGNMENT);

        String descText = (sk.description() == null || sk.description().isBlank())
                ? "Available for 1-on-1 campus skill exchange and peer collaboration."
                : sk.description();
        JLabel desc = new JLabel("<html><div style='width:240px;'>" + Components.escapeHtml(descText) + "</div></html>");
        desc.setFont(Theme.smallFont());
        desc.setForeground(Theme.textMuted());
        desc.setAlignmentX(LEFT_ALIGNMENT);

        body.add(badges);
        body.add(Box.createVerticalStrut(10));
        body.add(title);
        body.add(Box.createVerticalStrut(6));
        body.add(desc);

        // Footer: Student profile + Request CTA
        JPanel footer = new JPanel(new BorderLayout(0, 12));
        footer.setOpaque(false);

        JPanel author = new JPanel(new BorderLayout(10, 0));
        author.setOpaque(false);
        author.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.border()));
        JPanel authorInner = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        authorInner.setOpaque(false);
        authorInner.setBorder(new EmptyBorder(10, 0, 0, 0));
        authorInner.add(new Components.AvatarView(sk.owner(), 32));

        JPanel authorTxt = new JPanel();
        authorTxt.setOpaque(false);
        authorTxt.setLayout(new BoxLayout(authorTxt, BoxLayout.Y_AXIS));
        JLabel ownerName = new JLabel(sk.owner());
        ownerName.setFont(Theme.font(Font.BOLD, 13));
        ownerName.setForeground(Theme.text());
        JLabel ownerDept = new JLabel(sk.ownerDepartment() + " Department");
        ownerDept.setFont(Theme.font(Font.PLAIN, 11));
        ownerDept.setForeground(Theme.textMuted());
        authorTxt.add(ownerName);
        authorTxt.add(ownerDept);
        authorInner.add(authorTxt);
        author.add(authorInner, BorderLayout.CENTER);

        Components.SaaSButton requestBtn = new Components.SaaSButton(
                "Request Exchange",
                Icons.get(Icons.Kind.EXCHANGES, 15, Color.WHITE),
                Components.SaaSButton.Variant.PRIMARY
        );
        requestBtn.addActionListener(e -> SkillModals.openRequestExchangeDialog(ctx, sk, null));

        footer.add(author, BorderLayout.NORTH);
        footer.add(requestBtn, BorderLayout.SOUTH);

        card.add(body, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);
        return card;
    }
}
