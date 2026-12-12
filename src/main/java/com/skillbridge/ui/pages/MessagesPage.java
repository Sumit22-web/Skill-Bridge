package com.skillbridge.ui.pages;

import com.skillbridge.service.SkillService;
import com.skillbridge.ui.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.text.SimpleDateFormat;
import java.util.List;

public class MessagesPage extends JPanel {
    private final AppContext ctx;
    private final Components.SearchField peerSearch = new Components.SearchField("Search peers by name or department...");
    private final JPanel peersList = new JPanel();
    private final JPanel chatPane = new JPanel(new BorderLayout());
    private int selectedPeerId = -1;
    private List<SkillService.ConversationSummary> cachedPeers = List.of();

    public MessagesPage(AppContext ctx, int initialPeerId) {
        this.ctx = ctx;
        this.selectedPeerId = initialPeerId;
        setLayout(new BorderLayout(16, 0));
        setBackground(Theme.bg());
        setBorder(new EmptyBorder(24, 28, 28, 28));

        buildLeftPane();
        buildRightPane();
        loadConversations();
    }

    private void buildLeftPane() {
        Components.RoundedPanel leftCard = new Components.RoundedPanel(14, 4, false);
        leftCard.setPreferredSize(new Dimension(320, 0));
        leftCard.setLayout(new BorderLayout(0, 12));
        leftCard.setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Campus Messages");
        title.setFont(Theme.h2Font());
        title.setForeground(Theme.text());
        title.setAlignmentX(LEFT_ALIGNMENT);

        peerSearch.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        peerSearch.setAlignmentX(LEFT_ALIGNMENT);
        peerSearch.getField().getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { renderPeers(); }
            @Override public void removeUpdate(DocumentEvent e) { renderPeers(); }
            @Override public void changedUpdate(DocumentEvent e) { renderPeers(); }
        });

        top.add(title);
        top.add(Box.createVerticalStrut(10));
        top.add(peerSearch);

        peersList.setOpaque(false);
        peersList.setLayout(new BoxLayout(peersList, BoxLayout.Y_AXIS));

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(peersList, BorderLayout.NORTH);

        leftCard.add(top, BorderLayout.NORTH);
        leftCard.add(Components.cleanScroll(wrap), BorderLayout.CENTER);
        add(leftCard, BorderLayout.WEST);
    }

    private void buildRightPane() {
        chatPane.setOpaque(false);
        add(chatPane, BorderLayout.CENTER);
    }

    private void loadConversations() {
        try {
            cachedPeers = ctx.skillService().conversations(ctx.user().id());
            if (selectedPeerId < 0 && !cachedPeers.isEmpty()) {
                selectedPeerId = cachedPeers.get(0).peerId();
            }
            renderPeers();
            renderActiveChat();
        } catch (Exception ex) {
            Components.showError(this, ex.getMessage());
        }
    }

    private void renderPeers() {
        peersList.removeAll();
        String q = peerSearch.getText().trim().toLowerCase();
        List<SkillService.ConversationSummary> filtered = cachedPeers.stream()
                .filter(c -> q.isEmpty()
                        || c.peerName().toLowerCase().contains(q)
                        || (c.peerDepartment() != null && c.peerDepartment().toLowerCase().contains(q)))
                .toList();

        if (filtered.isEmpty()) {
            JLabel empty = new JLabel("No peers found.");
            empty.setFont(Theme.smallFont());
            empty.setForeground(Theme.textMuted());
            empty.setBorder(new EmptyBorder(20, 8, 20, 8));
            peersList.add(empty);
        } else {
            for (var c : filtered) {
                peersList.add(peerRow(c));
                peersList.add(Box.createVerticalStrut(4));
            }
        }
        peersList.revalidate();
        peersList.repaint();
    }

    private JPanel peerRow(SkillService.ConversationSummary c) {
        boolean active = c.peerId() == selectedPeerId;
        JPanel row = new JPanel(new BorderLayout(10, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(active ? Theme.indigoSoft() : Theme.card());
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                if (active) {
                    g2.setColor(Theme.INDIGO);
                    g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, 10, 10));
                }
                g2.dispose();
            }
        };
        row.setOpaque(false);
        row.setBorder(new EmptyBorder(10, 10, 10, 10));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        row.add(new Components.AvatarView(c.peerName(), 36, true), BorderLayout.WEST);

        JPanel mid = new JPanel();
        mid.setOpaque(false);
        mid.setLayout(new BoxLayout(mid, BoxLayout.Y_AXIS));

        JLabel name = new JLabel(c.peerName());
        name.setFont(Theme.font(Font.BOLD, 13));
        name.setForeground(active ? Theme.indigoText() : Theme.text());

        String preview = c.lastMessage() != null
                ? (c.lastMessage().length() > 30 ? c.lastMessage().substring(0, 30) + "..." : c.lastMessage())
                : (c.peerDepartment() + " Department");
        JLabel sub = new JLabel(preview);
        sub.setFont(Theme.font(Font.PLAIN, 11));
        sub.setForeground(Theme.textMuted());

        mid.add(name);
        mid.add(Box.createVerticalStrut(2));
        mid.add(sub);

        row.add(mid, BorderLayout.CENTER);
        if (c.unreadCount() > 0) {
            row.add(new Components.BadgeLabel(String.valueOf(c.unreadCount()), Theme.INDIGO, Color.WHITE), BorderLayout.EAST);
        }

        row.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                selectedPeerId = c.peerId();
                renderPeers();
                renderActiveChat();
            }
        });
        return row;
    }

    private void renderActiveChat() {
        chatPane.removeAll();
        SkillService.ConversationSummary peer = cachedPeers.stream()
                .filter(c -> c.peerId() == selectedPeerId)
                .findFirst()
                .orElse(null);

        if (peer == null) {
            chatPane.add(Components.emptyState(
                    Icons.Kind.MESSAGES,
                    "No conversation selected",
                    "Select a student from the left sidebar to coordinate your skill exchange sessions.",
                    null,
                    null
            ), BorderLayout.CENTER);
            chatPane.revalidate();
            chatPane.repaint();
            return;
        }

        try {
            ctx.skillService().markMessagesRead(ctx.user().id(), peer.peerId());
            ctx.refreshBadges();
        } catch (Exception ignored) {}

        Components.RoundedPanel card = new Components.RoundedPanel(14, 4, false);
        card.setLayout(new BorderLayout(0, 0));
        card.setBorder(new EmptyBorder(4, 4, 4, 4));

        // Header
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.border()),
                new EmptyBorder(14, 18, 14, 18)
        ));
        header.add(new Components.AvatarView(peer.peerName(), 40, true), BorderLayout.WEST);

        JPanel hInfo = new JPanel();
        hInfo.setOpaque(false);
        hInfo.setLayout(new BoxLayout(hInfo, BoxLayout.Y_AXIS));
        JLabel pName = new JLabel(peer.peerName());
        pName.setFont(Theme.h3Font());
        pName.setForeground(Theme.text());
        String bio = (peer.peerBio() == null || peer.peerBio().isBlank()) ? "Campus peer on SkillBridge" : peer.peerBio();
        JLabel pSub = new JLabel(peer.peerDepartment() + "  •  " + bio);
        pSub.setFont(Theme.font(Font.PLAIN, 12));
        pSub.setForeground(Theme.textMuted());
        hInfo.add(pName);
        hInfo.add(Box.createVerticalStrut(2));
        hInfo.add(pSub);
        header.add(hInfo, BorderLayout.CENTER);

        // Thread
        JPanel messagesBox = new JPanel();
        messagesBox.setOpaque(false);
        messagesBox.setLayout(new BoxLayout(messagesBox, BoxLayout.Y_AXIS));
        messagesBox.setBorder(new EmptyBorder(16, 18, 16, 18));

        JScrollPane scroll = Components.cleanScroll(messagesBox);

        Runnable reloadThread = () -> {
            messagesBox.removeAll();
            try {
                List<SkillService.MessageItem> msgs = ctx.skillService().messagesWith(ctx.user().id(), peer.peerId());
                if (msgs.isEmpty()) {
                    messagesBox.add(Components.emptyState(
                            Icons.Kind.MESSAGES,
                            "Start a conversation with " + peer.peerName(),
                            "Say hello and coordinate times or topics for your skill exchange.",
                            null,
                            null
                    ));
                } else {
                    SimpleDateFormat fmt = new SimpleDateFormat("MMM d, HH:mm");
                    for (var m : msgs) {
                        boolean mine = m.senderId() == ctx.user().id();
                        messagesBox.add(messageBubble(m.body(), m.created() == null ? "" : fmt.format(m.created()), mine));
                        messagesBox.add(Box.createVerticalStrut(10));
                    }
                }
            } catch (Exception ex) {
                messagesBox.add(new JLabel("Failed to load messages: " + ex.getMessage()));
            }
            messagesBox.revalidate();
            messagesBox.repaint();
            SwingUtilities.invokeLater(() -> {
                JScrollBar bar = scroll.getVerticalScrollBar();
                bar.setValue(bar.getMaximum());
            });
        };
        reloadThread.run();

        // Composer
        JPanel composer = new JPanel(new BorderLayout(10, 0));
        composer.setOpaque(false);
        composer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.border()),
                new EmptyBorder(14, 18, 14, 18)
        ));
        Components.StyledTextField input = new Components.StyledTextField("Write a message to " + peer.peerName() + "...");
        Components.SaaSButton send = new Components.SaaSButton("Send", Icons.get(Icons.Kind.SEND, 15, Color.WHITE), Components.SaaSButton.Variant.PRIMARY);

        Runnable doSend = () -> {
            String txt = input.getText().trim();
            if (txt.isEmpty()) return;
            try {
                ctx.skillService().sendMessage(ctx.user().id(), peer.peerId(), txt);
                input.setText("");
                cachedPeers = ctx.skillService().conversations(ctx.user().id());
                renderPeers();
                reloadThread.run();
            } catch (Exception ex) {
                Components.showError(this, ex.getMessage());
            }
        };
        send.addActionListener(e -> doSend.run());
        input.addActionListener(e -> doSend.run());

        composer.add(input, BorderLayout.CENTER);
        composer.add(send, BorderLayout.EAST);

        card.add(header, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        card.add(composer, BorderLayout.SOUTH);

        chatPane.add(card, BorderLayout.CENTER);
        chatPane.revalidate();
        chatPane.repaint();
    }

    private JPanel messageBubble(String body, String time, boolean mine) {
        JPanel row = new JPanel(new FlowLayout(mine ? FlowLayout.RIGHT : FlowLayout.LEFT, 0, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));

        JPanel bubble = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(mine ? Theme.INDIGO : Theme.surfaceSubtle());
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 14, 14));
                g2.dispose();
            }
        };
        bubble.setOpaque(false);
        bubble.setLayout(new BoxLayout(bubble, BoxLayout.Y_AXIS));
        bubble.setBorder(new EmptyBorder(10, 14, 10, 14));

        JLabel txt = new JLabel("<html><div style='max-width:380px;'>" + Components.escapeHtml(body) + "</div></html>");
        txt.setFont(Theme.bodyFont());
        txt.setForeground(mine ? Color.WHITE : Theme.text());

        JLabel ts = new JLabel(time);
        ts.setFont(Theme.font(Font.PLAIN, 10));
        ts.setForeground(mine ? new Color(0xE0, 0xE7, 0xFF) : Theme.textMuted());

        bubble.add(txt);
        bubble.add(Box.createVerticalStrut(4));
        bubble.add(ts);
        row.add(bubble);
        return row;
    }
}
