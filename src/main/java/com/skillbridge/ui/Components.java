package com.skillbridge.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.function.Supplier;

public final class Components {
    private Components() {}

    /**
     * Modern rounded card panel with subtle drop shadow and optional smooth hover lift.
     */
    public static class RoundedPanel extends JPanel {
        private int radius = 14;
        private int shadowSize = 4;
        private boolean hoverEnabled = false;
        private float hoverProgress = 0f;
        private Timer hoverTimer;
        private Supplier<Color> bgSupplier = Theme::card;
        private Supplier<Color> borderSupplier = Theme::border;

        public RoundedPanel() {
            this(14, 4, false);
        }

        public RoundedPanel(int radius, int shadowSize, boolean hoverEnabled) {
            this.radius = radius;
            this.shadowSize = shadowSize;
            this.hoverEnabled = hoverEnabled;
            setOpaque(false);
            if (hoverEnabled) {
                initHover();
            }
        }

        public void setColors(Supplier<Color> bgSupplier, Supplier<Color> borderSupplier) {
            this.bgSupplier = bgSupplier;
            this.borderSupplier = borderSupplier;
            repaint();
        }

        private void initHover() {
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    animateHover(true);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    Point p = e.getPoint();
                    if (!contains(p) || getComponentAt(p) == null) {
                        animateHover(false);
                    }
                }
            });
        }

        private void animateHover(boolean in) {
            if (hoverTimer != null && hoverTimer.isRunning()) hoverTimer.stop();
            hoverTimer = new Timer(16, e -> {
                hoverProgress += in ? 0.16f : -0.16f;
                if (hoverProgress >= 1f) {
                    hoverProgress = 1f;
                    ((Timer) e.getSource()).stop();
                } else if (hoverProgress <= 0f) {
                    hoverProgress = 0f;
                    ((Timer) e.getSource()).stop();
                }
                repaint();
            });
            hoverTimer.start();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int s = shadowSize;
            int w = getWidth() - s * 2;
            int h = getHeight() - s * 2;
            if (w <= 0 || h <= 0) {
                g2.dispose();
                return;
            }

            if (s > 0) {
                Color baseShadow = Theme.shadowColor();
                for (int i = s; i >= 1; i--) {
                    int alpha = Math.max(2, (int) (baseShadow.getAlpha() * (1f - (float) i / (s + 1)) * (1f + hoverProgress * 0.6f)));
                    g2.setColor(new Color(baseShadow.getRed(), baseShadow.getGreen(), baseShadow.getBlue(), Math.min(80, alpha)));
                    g2.fill(new RoundRectangle2D.Float(s - i + 0.5f, s - i + 1.5f, w + (i - 0.5f) * 2, h + (i - 0.5f) * 2, radius + i, radius + i));
                }
            }

            Color bg = bgSupplier.get();
            if (hoverEnabled && hoverProgress > 0f) {
                bg = Theme.blend(bg, Theme.cardHover(), hoverProgress);
            }
            g2.setColor(bg);
            g2.fill(new RoundRectangle2D.Float(s, s, w, h, radius, radius));

            Color border = borderSupplier.get();
            if (hoverEnabled && hoverProgress > 0f) {
                border = Theme.blend(border, Theme.borderHover(), hoverProgress);
            }
            g2.setColor(border);
            g2.setStroke(new BasicStroke(1f));
            g2.draw(new RoundRectangle2D.Float(s + 0.5f, s + 0.5f, w - 1f, h - 1f, radius, radius));
            g2.dispose();
        }
    }

    /**
     * Sleek SaaS button with variants and animated hover transition.
     */
    public static class SaaSButton extends JButton {
        public enum Variant { PRIMARY, NAVY, SECONDARY, SUCCESS, DANGER, GHOST }

        private Variant variant;
        private int radius = 10;
        private float hover = 0f;
        private Timer anim;

        public SaaSButton(String text, Variant variant) {
            this(text, null, variant);
        }

        public SaaSButton(String text, Icon icon, Variant variant) {
            super(text, icon);
            this.variant = variant;
            setFont(Theme.font(Font.BOLD, 13));
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(9, 16, 9, 16));
            setIconTextGap(8);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (isEnabled()) animate(true);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    animate(false);
                }
            });
        }

        public void setVariant(Variant variant) {
            this.variant = variant;
            repaint();
        }

        public void setRadius(int radius) {
            this.radius = radius;
            repaint();
        }

        private void animate(boolean in) {
            if (anim != null && anim.isRunning()) anim.stop();
            anim = new Timer(16, e -> {
                hover += in ? 0.2f : -0.2f;
                if (hover >= 1f) {
                    hover = 1f;
                    ((Timer) e.getSource()).stop();
                } else if (hover <= 0f) {
                    hover = 0f;
                    ((Timer) e.getSource()).stop();
                }
                repaint();
            });
            anim.start();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color bg;
            Color bgHover;
            Color fg;
            Color border = null;

            switch (variant) {
                case PRIMARY -> {
                    bg = Theme.INDIGO;
                    bgHover = Theme.INDIGO_HOVER;
                    fg = Color.WHITE;
                }
                case NAVY -> {
                    bg = Theme.NAVY;
                    bgHover = new Color(0x1F, 0x29, 0x37);
                    fg = Color.WHITE;
                }
                case SUCCESS -> {
                    bg = Theme.SUCCESS;
                    bgHover = new Color(0x05, 0x96, 0x69);
                    fg = Color.WHITE;
                }
                case DANGER -> {
                    bg = Theme.dangerSoft();
                    bgHover = Theme.DANGER;
                    fg = hover > 0.5f ? Color.WHITE : Theme.dangerText();
                    border = Theme.isDark() ? new Color(0x7F, 0x1D, 0x1D) : new Color(0xFE, 0xCA, 0xCA);
                }
                case GHOST -> {
                    bg = new Color(0, 0, 0, 0);
                    bgHover = Theme.surfaceSubtle();
                    fg = Theme.textMuted();
                }
                default -> { // SECONDARY
                    bg = Theme.card();
                    bgHover = Theme.surfaceSubtle();
                    fg = Theme.text();
                    border = Theme.border();
                }
            }

            if (!isEnabled()) {
                bg = Theme.surfaceSubtle();
                fg = Theme.textMuted();
                hover = 0f;
            }

            Color paintBg = Theme.blend(bg, bgHover, hover);
            if (getModel().isPressed()) {
                paintBg = Theme.blend(paintBg, Color.BLACK, 0.12f);
            }
            setForeground(fg);

            if (paintBg.getAlpha() > 0) {
                g2.setColor(paintBg);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), radius, radius));
            }
            if (border != null) {
                g2.setColor(border);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, radius, radius));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Pill-shaped status or tag badge.
     */
    public static class BadgeLabel extends JLabel {
        private Color pillBg;
        private Color pillFg;

        public BadgeLabel(String text, Color bg, Color fg) {
            super(text);
            this.pillBg = bg;
            this.pillFg = fg;
            setFont(Theme.font(Font.BOLD, 11));
            setForeground(fg);
            setBorder(new EmptyBorder(4, 10, 4, 10));
            setOpaque(false);
        }

        public static BadgeLabel level(String level) {
            String lv = level == null ? "Beginner" : level;
            return switch (lv.toLowerCase()) {
                case "advanced" -> new BadgeLabel(lv, Theme.isDark() ? new Color(0x3B, 0x07, 0x64) : new Color(0xF3, 0xE8, 0xFF), Theme.isDark() ? new Color(0xD8, 0xB4, 0xFE) : new Color(0x7E, 0x22, 0xCE));
                case "intermediate" -> new BadgeLabel(lv, Theme.indigoSoft(), Theme.indigoText());
                default -> new BadgeLabel(lv, Theme.successSoft(), Theme.successText());
            };
        }

        public static BadgeLabel skillType(String type) {
            boolean teach = "TEACH".equalsIgnoreCase(type);
            return teach
                    ? new BadgeLabel("OFFERING TO TEACH", Theme.indigoSoft(), Theme.indigoText())
                    : new BadgeLabel("WANTING TO LEARN", Theme.warningSoft(), Theme.warningText());
        }

        public static BadgeLabel status(String status) {
            String st = status == null ? "PENDING" : status.toUpperCase();
            return switch (st) {
                case "ACCEPTED" -> new BadgeLabel("ACTIVE / ACCEPTED", Theme.indigoSoft(), Theme.indigoText());
                case "COMPLETED" -> new BadgeLabel("COMPLETED", Theme.successSoft(), Theme.successText());
                case "DECLINED" -> new BadgeLabel("DECLINED", Theme.dangerSoft(), Theme.dangerText());
                default -> new BadgeLabel("PENDING", Theme.warningSoft(), Theme.warningText());
            };
        }

        public static BadgeLabel neutral(String text) {
            return new BadgeLabel(text, Theme.surfaceSubtle(), Theme.textMuted());
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(pillBg);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), getHeight(), getHeight()));
            g2.dispose();
            setForeground(pillFg);
            super.paintComponent(g);
        }
    }

    /**
     * Circular gradient avatar with initials.
     */
    public static class AvatarView extends JComponent {
        private final String initials;
        private final Color c1;
        private final Color c2;
        private final int size;
        private boolean onlineDot = false;

        private static final Color[][] PALETTES = {
            {new Color(0x63, 0x66, 0xF1), new Color(0x8B, 0x5C, 0xF6)},
            {new Color(0x0E, 0xA5, 0xE9), new Color(0x63, 0x66, 0xF1)},
            {new Color(0x10, 0xB9, 0x81), new Color(0x06, 0xB6, 0xD4)},
            {new Color(0xF5, 0x9E, 0x0B), new Color(0xEF, 0x44, 0x44)},
            {new Color(0xEC, 0x48, 0x99), new Color(0x8B, 0x5C, 0xF6)}
        };

        public AvatarView(String name, int size) {
            this(name, size, false);
        }

        public AvatarView(String name, int size, boolean onlineDot) {
            this.size = size;
            this.onlineDot = onlineDot;
            this.initials = extractInitials(name);
            int idx = Math.abs((name == null ? "" : name).hashCode()) % PALETTES.length;
            this.c1 = PALETTES[idx][0];
            this.c2 = PALETTES[idx][1];
            setPreferredSize(new Dimension(size, size));
            setMinimumSize(new Dimension(size, size));
            setMaximumSize(new Dimension(size, size));
        }

        private static String extractInitials(String name) {
            if (name == null || name.isBlank()) return "SB";
            String[] parts = name.trim().split("\\s+");
            if (parts.length == 1) return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
            return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            GradientPaint gp = new GradientPaint(0, 0, c1, size, size, c2);
            g2.setPaint(gp);
            g2.fill(new Ellipse2D.Float(0, 0, size, size));

            g2.setColor(Color.WHITE);
            g2.setFont(Theme.font(Font.BOLD, Math.max(11, Math.round(size * 0.36f))));
            FontMetrics fm = g2.getFontMetrics();
            int tx = (size - fm.stringWidth(initials)) / 2;
            int ty = (size - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(initials, tx, ty);

            if (onlineDot) {
                int dot = Math.max(8, size / 4);
                g2.setColor(Theme.card());
                g2.fillOval(size - dot - 1, size - dot - 1, dot + 2, dot + 2);
                g2.setColor(Theme.SUCCESS);
                g2.fillOval(size - dot, size - dot, dot, dot);
            }
            g2.dispose();
        }
    }

    /**
     * Rounded text input with placeholder and focus highlight.
     */
    public static class StyledTextField extends JTextField {
        private final String placeholder;
        private boolean focused = false;

        public StyledTextField(String placeholder) {
            this.placeholder = placeholder;
            setFont(Theme.bodyFont());
            setOpaque(false);
            setBorder(new EmptyBorder(10, 14, 10, 14));
            addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) { focused = true; repaint(); }
                @Override public void focusLost(FocusEvent e) { focused = false; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            setForeground(Theme.text());
            setCaretColor(Theme.text());
            g2.setColor(Theme.inputBg());
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
            g2.setColor(focused ? Theme.INDIGO : Theme.border());
            g2.setStroke(new BasicStroke(focused ? 1.5f : 1f));
            g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, 10, 10));
            g2.dispose();

            super.paintComponent(g);

            if (getText().isEmpty() && placeholder != null) {
                Graphics2D gp = (Graphics2D) g.create();
                gp.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                gp.setColor(Theme.textMuted());
                gp.setFont(getFont());
                FontMetrics fm = gp.getFontMetrics();
                Insets ins = getInsets();
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                gp.drawString(placeholder, ins.left, y);
                gp.dispose();
            }
        }
    }

    /**
     * Rounded password field with built-in show/hide eye toggle button.
     */
    public static class StyledPasswordField extends JPanel {
        private final JPasswordField field = new JPasswordField();
        private final JButton toggle = new JButton();
        private final String placeholder;
        private boolean visible = false;
        private boolean focused = false;
        private final char defaultEcho;

        public StyledPasswordField(String placeholder) {
            this.placeholder = placeholder;
            this.defaultEcho = field.getEchoChar();
            setLayout(new BorderLayout(4, 0));
            setOpaque(false);

            field.setFont(Theme.bodyFont());
            field.setOpaque(false);
            field.setBorder(new EmptyBorder(10, 14, 10, 4));
            field.addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) { focused = true; repaint(); }
                @Override public void focusLost(FocusEvent e) { focused = false; repaint(); }
            });

            toggle.setContentAreaFilled(false);
            toggle.setBorderPainted(false);
            toggle.setFocusPainted(false);
            toggle.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            toggle.setBorder(new EmptyBorder(0, 6, 0, 12));
            toggle.setToolTipText("Show or hide password");
            updateEyeIcon();
            toggle.addActionListener(e -> {
                visible = !visible;
                field.setEchoChar(visible ? (char) 0 : defaultEcho);
                updateEyeIcon();
            });

            add(field, BorderLayout.CENTER);
            add(toggle, BorderLayout.EAST);
        }

        private void updateEyeIcon() {
            toggle.setIcon(Icons.get(visible ? Icons.Kind.EYE_OFF : Icons.Kind.EYE, 18, Theme.textMuted()));
        }

        public char[] getPassword() {
            return field.getPassword();
        }

        public void setText(String text) {
            field.setText(text);
        }

        public JPasswordField getField() {
            return field;
        }

        public void addActionListener(ActionListener l) {
            field.addActionListener(l);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            field.setForeground(Theme.text());
            field.setCaretColor(Theme.text());
            updateEyeIcon();

            g2.setColor(Theme.inputBg());
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
            g2.setColor(focused ? Theme.INDIGO : Theme.border());
            g2.setStroke(new BasicStroke(focused ? 1.5f : 1f));
            g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, 10, 10));
            g2.dispose();

            super.paintComponent(g);

            if (field.getPassword().length == 0 && placeholder != null) {
                Graphics2D gp = (Graphics2D) g.create();
                gp.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                gp.setColor(Theme.textMuted());
                gp.setFont(field.getFont());
                FontMetrics fm = gp.getFontMetrics();
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                gp.drawString(placeholder, 14, y);
                gp.dispose();
            }
        }
    }

    /**
     * Rounded search bar with leading search icon.
     */
    public static class SearchField extends JPanel {
        private final JTextField field = new JTextField();
        private final String placeholder;
        private boolean focused = false;

        public SearchField(String placeholder) {
            this.placeholder = placeholder;
            setLayout(new BorderLayout(8, 0));
            setOpaque(false);
            setBorder(new EmptyBorder(0, 12, 0, 12));

            JLabel icon = new JLabel(Icons.get(Icons.Kind.SEARCH, 16, Theme.textMuted()));
            field.setFont(Theme.smallFont());
            field.setOpaque(false);
            field.setBorder(new EmptyBorder(9, 0, 9, 0));
            field.addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) { focused = true; repaint(); }
                @Override public void focusLost(FocusEvent e) { focused = false; repaint(); }
            });

            add(icon, BorderLayout.WEST);
            add(field, BorderLayout.CENTER);
        }

        public JTextField getField() {
            return field;
        }

        public String getText() {
            return field.getText();
        }

        public void setText(String t) {
            field.setText(t);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            field.setForeground(Theme.text());
            field.setCaretColor(Theme.text());

            g2.setColor(Theme.surfaceSubtle());
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
            g2.setColor(focused ? Theme.INDIGO : Theme.border());
            g2.setStroke(new BasicStroke(focused ? 1.4f : 1f));
            g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, 10, 10));
            g2.dispose();
            super.paintComponent(g);

            if (field.getText().isEmpty() && placeholder != null) {
                Graphics2D gp = (Graphics2D) g.create();
                gp.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                gp.setColor(Theme.textMuted());
                gp.setFont(field.getFont());
                FontMetrics fm = gp.getFontMetrics();
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                gp.drawString(placeholder, 36, y);
                gp.dispose();
            }
        }
    }

    /**
     * Dashboard KPI Stat Card.
     */
    public static RoundedPanel statCard(String title, int value, String subtitle, Icons.Kind iconKind, Color accentBg, Color accentFg) {
        RoundedPanel card = new RoundedPanel(14, 4, true);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(20, 22, 20, 22));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel lbl = new JLabel(title);
        lbl.setFont(Theme.font(Font.BOLD, 13));
        lbl.setForeground(Theme.textMuted());

        JPanel iconBox = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(accentBg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
            }
        };
        iconBox.setOpaque(false);
        iconBox.setPreferredSize(new Dimension(38, 38));
        iconBox.add(new JLabel(Icons.get(iconKind, 18, accentFg)));

        top.add(lbl, BorderLayout.WEST);
        top.add(iconBox, BorderLayout.EAST);

        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));

        JLabel num = new JLabel(String.valueOf(value));
        num.setFont(Theme.font(Font.BOLD, 30));
        num.setForeground(Theme.text());

        JLabel sub = new JLabel(subtitle);
        sub.setFont(Theme.font(Font.PLAIN, 12));
        sub.setForeground(Theme.textMuted());

        bottom.add(num);
        bottom.add(Box.createVerticalStrut(4));
        bottom.add(sub);

        card.add(top, BorderLayout.NORTH);
        card.add(bottom, BorderLayout.CENTER);
        return card;
    }

    /**
     * Clean empty-state component with icon, title, subtitle, and optional CTA.
     */
    public static JPanel emptyState(Icons.Kind iconKind, String title, String subtitle, String actionText, Runnable onAction) {
        RoundedPanel wrap = new RoundedPanel(14, 3, false);
        wrap.setLayout(new GridBagLayout());
        wrap.setBorder(new EmptyBorder(48, 32, 48, 32));

        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));

        JPanel circle = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.indigoSoft());
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        circle.setOpaque(false);
        circle.setPreferredSize(new Dimension(56, 56));
        circle.setMaximumSize(new Dimension(56, 56));
        circle.setAlignmentX(Component.CENTER_ALIGNMENT);
        circle.add(new JLabel(Icons.get(iconKind, 26, Theme.INDIGO)));

        JLabel h = new JLabel(title);
        h.setFont(Theme.h2Font());
        h.setForeground(Theme.text());
        h.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sub = new JLabel("<html><div style='text-align:center;width:340px;'>" + escapeHtml(subtitle) + "</div></html>");
        sub.setFont(Theme.smallFont());
        sub.setForeground(Theme.textMuted());
        sub.setHorizontalAlignment(SwingConstants.CENTER);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        box.add(circle);
        box.add(Box.createVerticalStrut(16));
        box.add(h);
        box.add(Box.createVerticalStrut(8));
        box.add(sub);

        if (actionText != null && onAction != null) {
            box.add(Box.createVerticalStrut(18));
            SaaSButton btn = new SaaSButton(actionText, SaaSButton.Variant.PRIMARY);
            btn.setAlignmentX(Component.CENTER_ALIGNMENT);
            btn.addActionListener(e -> onAction.run());
            box.add(btn);
        }

        wrap.add(box);
        return wrap;
    }

    /**
     * FlowLayout subclass that properly wraps inside JScrollPane viewports.
     */
    public static class WrapLayout extends FlowLayout {
        public WrapLayout(int align, int hgap, int vgap) {
            super(align, hgap, vgap);
        }

        @Override
        public Dimension preferredLayoutSize(Container target) {
            return layoutSize(target, true);
        }

        @Override
        public Dimension minimumLayoutSize(Container target) {
            Dimension min = layoutSize(target, false);
            min.width -= (getHgap() + 1);
            return min;
        }

        private Dimension layoutSize(Container target, boolean preferred) {
            synchronized (target.getTreeLock()) {
                int targetWidth = target.getSize().width;
                Container c = target;
                while (targetWidth == 0 && c.getParent() != null) {
                    c = c.getParent();
                    targetWidth = c.getWidth();
                }
                if (targetWidth <= 0) targetWidth = Integer.MAX_VALUE;

                int hgap = getHgap();
                int vgap = getVgap();
                Insets insets = target.getInsets();
                int maxWidth = targetWidth - (insets.left + insets.right + hgap * 2);

                Dimension dim = new Dimension(0, 0);
                int rowWidth = 0;
                int rowHeight = 0;

                for (int i = 0; i < target.getComponentCount(); i++) {
                    Component m = target.getComponent(i);
                    if (!m.isVisible()) continue;
                    Dimension d = preferred ? m.getPreferredSize() : m.getMinimumSize();
                    if (rowWidth + d.width > maxWidth && rowWidth > 0) {
                        addRow(dim, rowWidth, rowHeight);
                        rowWidth = 0;
                        rowHeight = 0;
                    }
                    if (rowWidth != 0) rowWidth += hgap;
                    rowWidth += d.width;
                    rowHeight = Math.max(rowHeight, d.height);
                }
                addRow(dim, rowWidth, rowHeight);

                dim.width += insets.left + insets.right + hgap * 2;
                dim.height += insets.top + insets.bottom + vgap * 2;
                return dim;
            }
        }

        private void addRow(Dimension dim, int rowWidth, int rowHeight) {
            dim.width = Math.max(dim.width, rowWidth);
            if (dim.height > 0) dim.height += getVgap();
            dim.height += rowHeight;
        }
    }

    public static String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }

    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "SkillBridge", JOptionPane.ERROR_MESSAGE);
    }

    public static void showSuccess(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "SkillBridge", JOptionPane.INFORMATION_MESSAGE);
    }

    public static JScrollPane cleanScroll(Component view) {
        JScrollPane sp = new JScrollPane(view);
        sp.setBorder(null);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        sp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        return sp;
    }

    public static JLabel sectionLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.font(Font.BOLD, 12));
        l.setForeground(Theme.textMuted());
        return l;
    }
}
