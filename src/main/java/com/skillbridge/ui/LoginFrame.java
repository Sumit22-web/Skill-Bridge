package com.skillbridge.ui;

import com.skillbridge.service.AuthService;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

public class LoginFrame extends JFrame {
    private final AuthService auth = new AuthService();
    private final CardLayout formCards = new CardLayout();
    private final JPanel cardHost = new JPanel(formCards);
    private final Components.StyledTextField loginEmail = new Components.StyledTextField("you@university.edu");
    private final Components.StyledPasswordField loginPass = new Components.StyledPasswordField("Enter your password");

    private final Components.StyledTextField regName = new Components.StyledTextField("Alex Rivera");
    private final Components.StyledTextField regEmail = new Components.StyledTextField("you@university.edu");
    private final JComboBox<String> regDept = new JComboBox<>(new String[]{"CSE", "IT", "ECE", "EEE", "ME", "Design", "Data Science", "Business", "Other"});
    private final Components.StyledPasswordField regPass = new Components.StyledPasswordField("Minimum 8 characters");
    private final Components.StyledPasswordField regConfirm = new Components.StyledPasswordField("Re-enter password");

    private JLabel loginBanner;
    private JLabel regBanner;
    private boolean isLoginBannerError = true;
    private Components.SaaSButton tabSignIn;
    private Components.SaaSButton tabSignUp;
    private JPanel rightPane;
    private final Runnable themeListener = this::refreshColors;

    public LoginFrame() {
        setTitle("SkillBridge — Peer Skill Exchange Platform");
        setSize(1080, 700);
        setMinimumSize(new Dimension(920, 620));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        Theme.addThemeListener(themeListener);
        buildUI();
        setVisible(true);
    }

    @Override
    public void dispose() {
        Theme.removeThemeListener(themeListener);
        super.dispose();
    }

    private void buildUI() {
        JPanel root = new JPanel(new GridLayout(1, 2));
        root.add(buildHeroPane());
        root.add(buildAuthPane());
        setContentPane(root);
        refreshColors();
    }

    private JPanel buildHeroPane() {
        JPanel hero = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();

                GradientPaint gp = new GradientPaint(0, 0, Theme.NAVY, w, h, new Color(0x1E, 0x1B, 0x4B));
                g2.setPaint(gp);
                g2.fillRect(0, 0, w, h);

                // Subtle grid lines
                g2.setColor(new Color(255, 255, 255, 10));
                g2.setStroke(new BasicStroke(1f));
                for (int x = 0; x < w; x += 44) g2.drawLine(x, 0, x, h);
                for (int y = 0; y < h; y += 44) g2.drawLine(0, y, w, y);

                // Decorative glowing orbs
                RadialGradientPaint orb1 = new RadialGradientPaint(
                        new Point(Math.round(w * 0.85f), Math.round(h * 0.18f)), 240f,
                        new float[]{0f, 1f}, new Color[]{new Color(99, 102, 241, 95), new Color(99, 102, 241, 0)});
                g2.setPaint(orb1);
                g2.fill(new Ellipse2D.Float(w * 0.85f - 240, h * 0.18f - 240, 480, 480));

                RadialGradientPaint orb2 = new RadialGradientPaint(
                        new Point(Math.round(w * 0.15f), Math.round(h * 0.85f)), 220f,
                        new float[]{0f, 1f}, new Color[]{new Color(6, 182, 212, 65), new Color(6, 182, 212, 0)});
                g2.setPaint(orb2);
                g2.fill(new Ellipse2D.Float(w * 0.15f - 220, h * 0.85f - 220, 440, 440));
                g2.dispose();
            }
        };
        hero.setBorder(new EmptyBorder(44, 48, 44, 48));

        // Top Brand
        JPanel brandRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        brandRow.setOpaque(false);
        JLabel logoIcon = new JLabel(Icons.logo(38));
        JPanel brandText = new JPanel();
        brandText.setOpaque(false);
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("SkillBridge");
        title.setFont(Theme.font(Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        JLabel subtitle = new JLabel("CAMPUS SKILL EXCHANGE");
        subtitle.setFont(Theme.font(Font.BOLD, 10));
        subtitle.setForeground(new Color(0xA5, 0xB4, 0xFC));
        brandText.add(title);
        brandText.add(subtitle);
        brandRow.add(logoIcon);
        brandRow.add(brandText);

        // Middle Hero Content
        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));

        JLabel pill = new JLabel("  Peer-to-Peer Learning Network  ") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(99, 102, 241, 55));
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), getHeight(), getHeight()));
                g2.setColor(new Color(165, 180, 252, 90));
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, getHeight(), getHeight()));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        pill.setFont(Theme.font(Font.BOLD, 12));
        pill.setForeground(new Color(0xC7, 0xD2, 0xFE));
        pill.setBorder(new EmptyBorder(6, 10, 6, 10));
        pill.setAlignmentX(LEFT_ALIGNMENT);

        JLabel headline = new JLabel("<html>Trade knowledge,<br>level up together.</html>");
        headline.setFont(Theme.font(Font.BOLD, 34));
        headline.setForeground(Color.WHITE);
        headline.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lead = new JLabel("<html><div style='width:360px;'>Connect with classmates across departments to teach what you master, learn new skills 1-on-1, and manage every exchange in one workspace.</div></html>");
        lead.setFont(Theme.font(Font.PLAIN, 15));
        lead.setForeground(new Color(0xCB, 0xD5, 0xE1));
        lead.setAlignmentX(LEFT_ALIGNMENT);

        center.add(Box.createVerticalGlue());
        center.add(pill);
        center.add(Box.createVerticalStrut(18));
        center.add(headline);
        center.add(Box.createVerticalStrut(14));
        center.add(lead);
        center.add(Box.createVerticalStrut(28));
        center.add(featureItem(Icons.Kind.SPARKLES, "Smart peer skill matching", "Find mentors aligned with your learning goals."));
        center.add(Box.createVerticalStrut(14));
        center.add(featureItem(Icons.Kind.EXCHANGES, "Structured exchange workflow", "Track pending, active, and completed exchanges."));
        center.add(Box.createVerticalStrut(14));
        center.add(featureItem(Icons.Kind.SHIELD, "Secure campus workspace", "Salted PBKDF2 authentication backed by MySQL."));
        center.add(Box.createVerticalGlue());

        // Footer
        JLabel footer = new JLabel("SkillBridge Desktop  •  Built for modern student collaboration");
        footer.setFont(Theme.font(Font.PLAIN, 12));
        footer.setForeground(new Color(0x94, 0xA3, 0xB8));

        hero.add(brandRow, BorderLayout.NORTH);
        hero.add(center, BorderLayout.CENTER);
        hero.add(footer, BorderLayout.SOUTH);
        return hero;
    }

    private JPanel featureItem(Icons.Kind kind, String title, String desc) {
        JPanel row = new JPanel(new BorderLayout(14, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(420, 48));
        row.setAlignmentX(LEFT_ALIGNMENT);

        JPanel iconWrap = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 22));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
            }
        };
        iconWrap.setOpaque(false);
        iconWrap.setPreferredSize(new Dimension(38, 38));
        iconWrap.add(new JLabel(Icons.get(kind, 18, new Color(0xA5, 0xB4, 0xFC))));

        JPanel txt = new JPanel();
        txt.setOpaque(false);
        txt.setLayout(new BoxLayout(txt, BoxLayout.Y_AXIS));
        JLabel t = new JLabel(title);
        t.setFont(Theme.font(Font.BOLD, 13));
        t.setForeground(Color.WHITE);
        JLabel d = new JLabel(desc);
        d.setFont(Theme.font(Font.PLAIN, 12));
        d.setForeground(new Color(0x94, 0xA3, 0xB8));
        txt.add(t);
        txt.add(d);

        row.add(iconWrap, BorderLayout.WEST);
        row.add(txt, BorderLayout.CENTER);
        return row;
    }

    private JPanel buildAuthPane() {
        rightPane = new JPanel(new BorderLayout());
        rightPane.setBorder(new EmptyBorder(24, 42, 32, 42));

        // Top bar with mode switcher + theme toggle
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JPanel switcher = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        switcher.setOpaque(false);
        tabSignIn = new Components.SaaSButton("Sign In", Components.SaaSButton.Variant.PRIMARY);
        tabSignUp = new Components.SaaSButton("Create Account", Components.SaaSButton.Variant.GHOST);
        tabSignIn.addActionListener(e -> switchMode(true));
        tabSignUp.addActionListener(e -> switchMode(false));
        switcher.add(tabSignIn);
        switcher.add(tabSignUp);

        Components.SaaSButton themeBtn = new Components.SaaSButton("", Icons.get(Theme.isDark() ? Icons.Kind.SUN : Icons.Kind.MOON, 16, Theme.textMuted()), Components.SaaSButton.Variant.SECONDARY);
        themeBtn.setToolTipText("Toggle light/dark appearance");
        themeBtn.setBorder(new EmptyBorder(8, 10, 8, 10));
        themeBtn.addActionListener(e -> {
            Theme.applyTheme(!Theme.isDark());
            themeBtn.setIcon(Icons.get(Theme.isDark() ? Icons.Kind.SUN : Icons.Kind.MOON, 16, Theme.textMuted()));
        });

        topBar.add(switcher, BorderLayout.WEST);
        topBar.add(themeBtn, BorderLayout.EAST);

        // Center card container
        JPanel centerWrap = new JPanel(new GridBagLayout());
        centerWrap.setOpaque(false);

        cardHost.setOpaque(false);
        cardHost.setPreferredSize(new Dimension(410, 520));
        cardHost.add(buildLoginCard(), "LOGIN");
        cardHost.add(buildRegisterCard(), "REGISTER");

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        centerWrap.add(cardHost, gbc);

        rightPane.add(topBar, BorderLayout.NORTH);
        rightPane.add(centerWrap, BorderLayout.CENTER);
        return rightPane;
    }

    private JPanel buildLoginCard() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Welcome back");
        title.setFont(Theme.displayFont());
        title.setForeground(Theme.text());
        title.setAlignmentX(LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Sign in to your SkillBridge workspace to continue.");
        sub.setFont(Theme.bodyFont());
        sub.setForeground(Theme.textMuted());
        sub.setAlignmentX(LEFT_ALIGNMENT);

        loginBanner = createBanner();

        loginEmail.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        loginEmail.setAlignmentX(LEFT_ALIGNMENT);
        loginPass.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        loginPass.setAlignmentX(LEFT_ALIGNMENT);

        Components.SaaSButton submit = new Components.SaaSButton("Sign in to SkillBridge", Icons.get(Icons.Kind.ARROW_RIGHT, 16, Color.WHITE), Components.SaaSButton.Variant.PRIMARY);
        submit.setHorizontalTextPosition(SwingConstants.LEADING);
        submit.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        submit.setAlignmentX(LEFT_ALIGNMENT);

        Components.SaaSButton toRegister = new Components.SaaSButton("New to SkillBridge? Create a student account", Components.SaaSButton.Variant.SECONDARY);
        toRegister.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        toRegister.setAlignmentX(LEFT_ALIGNMENT);

        Runnable doLogin = this::handleLogin;
        submit.addActionListener(e -> doLogin.run());
        loginEmail.addActionListener(e -> loginPass.getField().requestFocusInWindow());
        loginPass.addActionListener(e -> doLogin.run());
        toRegister.addActionListener(e -> switchMode(false));

        p.add(Box.createVerticalGlue());
        p.add(title);
        p.add(Box.createVerticalStrut(6));
        p.add(sub);
        p.add(Box.createVerticalStrut(20));
        p.add(loginBanner);
        p.add(Box.createVerticalStrut(12));
        p.add(fieldLabel("Email address"));
        p.add(Box.createVerticalStrut(6));
        p.add(loginEmail);
        p.add(Box.createVerticalStrut(16));
        p.add(fieldLabel("Password"));
        p.add(Box.createVerticalStrut(6));
        p.add(loginPass);
        p.add(Box.createVerticalStrut(24));
        p.add(submit);
        p.add(Box.createVerticalStrut(12));
        p.add(toRegister);
        p.add(Box.createVerticalGlue());
        return p;
    }

    private JPanel buildRegisterCard() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Create student account");
        title.setFont(Theme.displayFont());
        title.setForeground(Theme.text());
        title.setAlignmentX(LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Join peers on campus to share skills and collaborate.");
        sub.setFont(Theme.bodyFont());
        sub.setForeground(Theme.textMuted());
        sub.setAlignmentX(LEFT_ALIGNMENT);

        regBanner = createBanner();

        regName.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        regName.setAlignmentX(LEFT_ALIGNMENT);
        regEmail.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        regEmail.setAlignmentX(LEFT_ALIGNMENT);

        regDept.setEditable(true);
        regDept.setFont(Theme.bodyFont());
        regDept.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        regDept.setAlignmentX(LEFT_ALIGNMENT);

        regPass.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        regPass.setAlignmentX(LEFT_ALIGNMENT);
        regConfirm.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        regConfirm.setAlignmentX(LEFT_ALIGNMENT);

        Components.SaaSButton submit = new Components.SaaSButton("Create account", Icons.get(Icons.Kind.CHECK, 16, Color.WHITE), Components.SaaSButton.Variant.PRIMARY);
        submit.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        submit.setAlignmentX(LEFT_ALIGNMENT);

        Components.SaaSButton toLogin = new Components.SaaSButton("Already have an account? Sign in", Components.SaaSButton.Variant.GHOST);
        toLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        toLogin.setAlignmentX(LEFT_ALIGNMENT);

        submit.addActionListener(e -> handleRegister());
        regConfirm.addActionListener(e -> handleRegister());
        toLogin.addActionListener(e -> switchMode(true));

        p.add(Box.createVerticalGlue());
        p.add(title);
        p.add(Box.createVerticalStrut(4));
        p.add(sub);
        p.add(Box.createVerticalStrut(14));
        p.add(regBanner);
        p.add(Box.createVerticalStrut(8));
        p.add(fieldLabel("Full name"));
        p.add(Box.createVerticalStrut(4));
        p.add(regName);
        p.add(Box.createVerticalStrut(10));
        p.add(fieldLabel("University / Student email"));
        p.add(Box.createVerticalStrut(4));
        p.add(regEmail);
        p.add(Box.createVerticalStrut(10));
        p.add(fieldLabel("Department"));
        p.add(Box.createVerticalStrut(4));
        p.add(regDept);
        p.add(Box.createVerticalStrut(10));
        p.add(fieldLabel("Password"));
        p.add(Box.createVerticalStrut(4));
        p.add(regPass);
        p.add(Box.createVerticalStrut(10));
        p.add(fieldLabel("Confirm password"));
        p.add(Box.createVerticalStrut(4));
        p.add(regConfirm);
        p.add(Box.createVerticalStrut(18));
        p.add(submit);
        p.add(Box.createVerticalStrut(8));
        p.add(toLogin);
        p.add(Box.createVerticalGlue());
        return p;
    }

    private JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.font(Font.BOLD, 12));
        l.setForeground(Theme.text());
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private JLabel createBanner() {
        JLabel b = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean err = (this != loginBanner) || isLoginBannerError;
                g2.setColor(err ? Theme.dangerSoft() : Theme.successSoft());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(err ? Theme.DANGER : Theme.SUCCESS);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(Theme.smallFont());
        b.setBorder(new EmptyBorder(10, 12, 10, 12));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
        b.setAlignmentX(LEFT_ALIGNMENT);
        b.setVisible(false);
        return b;
    }

    private void showBanner(JLabel banner, String msg, boolean error) {
        if (banner == loginBanner) isLoginBannerError = error;
        banner.setForeground(error ? Theme.dangerText() : Theme.successText());
        banner.setText("<html>" + Components.escapeHtml(msg) + "</html>");
        banner.setVisible(true);
        banner.revalidate();
        banner.repaint();
    }

    private void switchMode(boolean signIn) {
        loginBanner.setVisible(false);
        regBanner.setVisible(false);
        formCards.show(cardHost, signIn ? "LOGIN" : "REGISTER");
        tabSignIn.setVariant(signIn ? Components.SaaSButton.Variant.PRIMARY : Components.SaaSButton.Variant.GHOST);
        tabSignUp.setVariant(signIn ? Components.SaaSButton.Variant.GHOST : Components.SaaSButton.Variant.PRIMARY);
    }

    private void handleLogin() {
        loginBanner.setVisible(false);
        String email = loginEmail.getText().trim();
        char[] pass = loginPass.getPassword();
        if (email.isEmpty() || !email.contains("@")) {
            showBanner(loginBanner, "Please enter a valid email address.", true);
            return;
        }
        if (pass.length == 0) {
            showBanner(loginBanner, "Please enter your password.", true);
            return;
        }
        try {
            var u = auth.login(email, pass);
            if (u == null) {
                showBanner(loginBanner, "Incorrect email or password. Please try again.", true);
            } else {
                dispose();
                new MainFrame(u);
            }
        } catch (Exception ex) {
            showBanner(loginBanner, ex.getMessage() == null ? "Unable to sign in." : ex.getMessage(), true);
        }
    }

    private void handleRegister() {
        regBanner.setVisible(false);
        String name = regName.getText().trim();
        String email = regEmail.getText().trim();
        Object deptObj = regDept.getEditor().getItem();
        String dept = deptObj == null ? "CSE" : deptObj.toString().trim();
        char[] pass = regPass.getPassword();
        char[] confirm = regConfirm.getPassword();

        if (name.length() < 2) {
            showBanner(regBanner, "Please enter your full name (at least 2 characters).", true);
            return;
        }
        if (!email.contains("@") || !email.contains(".")) {
            showBanner(regBanner, "Please enter a valid student email address.", true);
            return;
        }
        if (pass.length < 8) {
            showBanner(regBanner, "Password must be at least 8 characters long.", true);
            return;
        }
        if (!java.util.Arrays.equals(pass, confirm)) {
            showBanner(regBanner, "Passwords do not match. Please re-check.", true);
            return;
        }

        try {
            auth.register(name, email, dept.isEmpty() ? "CSE" : dept, pass);
            regPass.setText("");
            regConfirm.setText("");
            loginEmail.setText(email);
            switchMode(true);
            showBanner(loginBanner, "Account created! Sign in with your new credentials.", false);
            loginPass.getField().requestFocusInWindow();
        } catch (Exception ex) {
            String msg = ex.getMessage() != null && ex.getMessage().toLowerCase().contains("duplicate")
                    ? "An account with this email already exists."
                    : (ex.getMessage() == null ? "Could not register account." : ex.getMessage());
            showBanner(regBanner, msg, true);
        }
    }

    private void refreshColors() {
        if (rightPane != null) {
            rightPane.setBackground(Theme.bg());
        }
        getContentPane().setBackground(Theme.bg());
        repaint();
    }
}
