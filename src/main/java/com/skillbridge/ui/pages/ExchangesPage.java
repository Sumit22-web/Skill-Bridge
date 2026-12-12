package com.skillbridge.ui.pages;

import com.skillbridge.service.SkillService;
import com.skillbridge.ui.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.List;

public class ExchangesPage extends JPanel {
    private final AppContext ctx;
    private final JPanel tabsHost = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
    private final JPanel listHost = new JPanel();
    private String activeTab = "INCOMING";

    public ExchangesPage(AppContext ctx) {
        this.ctx = ctx;
        setLayout(new BorderLayout(0, 18));
        setBackground(Theme.bg());
        setBorder(new EmptyBorder(24, 28, 28, 28));

        buildHeader();
        buildList();
        loadExchanges();
    }

    private void buildHeader() {
        JPanel top = new JPanel(new BorderLayout(12, 0));
        top.setOpaque(false);
        tabsHost.setOpaque(false);

        Components.SaaSButton refreshBtn = new Components.SaaSButton(
                "Refresh",
                Icons.get(Icons.Kind.REFRESH, 15, Theme.text()),
                Components.SaaSButton.Variant.SECONDARY
        );
        refreshBtn.addActionListener(e -> loadExchanges());

        top.add(tabsHost, BorderLayout.WEST);
        top.add(refreshBtn, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);
    }

    private void buildList() {
        listHost.setOpaque(false);
        listHost.setLayout(new BoxLayout(listHost, BoxLayout.Y_AXIS));
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(listHost, BorderLayout.NORTH);
        add(Components.cleanScroll(wrapper), BorderLayout.CENTER);
    }

    private void loadExchanges() {
        tabsHost.removeAll();
        listHost.removeAll();
        try {
            int me = ctx.user().id();
            List<SkillService.ExchangeDetail> all = ctx.skillService().exchangeDetails(me);

            long incomingCnt = all.stream().filter(e -> e.ownerId() == me).count();
            long outgoingCnt = all.stream().filter(e -> e.requesterId() == me).count();
            long pendingCnt = all.stream().filter(e -> "PENDING".equalsIgnoreCase(e.status())).count();
            long acceptedCnt = all.stream().filter(e -> "ACCEPTED".equalsIgnoreCase(e.status())).count();
            long completedCnt = all.stream().filter(e -> "COMPLETED".equalsIgnoreCase(e.status())).count();

            tabsHost.add(tabPill("Incoming", "INCOMING", incomingCnt));
            tabsHost.add(tabPill("Outgoing", "OUTGOING", outgoingCnt));
            tabsHost.add(tabPill("Pending", "PENDING", pendingCnt));
            tabsHost.add(tabPill("Accepted", "ACCEPTED", acceptedCnt));
            tabsHost.add(tabPill("Completed", "COMPLETED", completedCnt));
            tabsHost.add(tabPill("All", "ALL", all.size()));

            List<SkillService.ExchangeDetail> filtered = switch (activeTab) {
                case "INCOMING" -> all.stream().filter(e -> e.ownerId() == me).toList();
                case "OUTGOING" -> all.stream().filter(e -> e.requesterId() == me).toList();
                case "PENDING" -> all.stream().filter(e -> "PENDING".equalsIgnoreCase(e.status())).toList();
                case "ACCEPTED" -> all.stream().filter(e -> "ACCEPTED".equalsIgnoreCase(e.status())).toList();
                case "COMPLETED" -> all.stream().filter(e -> "COMPLETED".equalsIgnoreCase(e.status())).toList();
                default -> all;
            };

            if (filtered.isEmpty()) {
                listHost.add(Components.emptyState(
                        Icons.Kind.EXCHANGES,
                        emptyTitle(),
                        emptyCopy(),
                        "Explore Skills",
                        () -> ctx.navigate(MainFrame.PAGE_EXPLORE)
                ));
            } else {
                SimpleDateFormat fmt = new SimpleDateFormat("MMM d, yyyy  •  HH:mm");
                for (int i = 0; i < filtered.size(); i++) {
                    listHost.add(buildExchangeCard(filtered.get(i), me, fmt));
                    if (i < filtered.size() - 1) listHost.add(Box.createVerticalStrut(12));
                }
            }
        } catch (Exception ex) {
            Components.showError(this, ex.getMessage());
        }
        tabsHost.revalidate();
        tabsHost.repaint();
        listHost.revalidate();
        listHost.repaint();
        ctx.refreshBadges();
    }

    private Components.SaaSButton tabPill(String label, String key, long count) {
        boolean active = key.equals(activeTab);
        Components.SaaSButton btn = new Components.SaaSButton(
                label + " (" + count + ")",
                active ? Components.SaaSButton.Variant.PRIMARY : Components.SaaSButton.Variant.SECONDARY
        );
        btn.setRadius(999);
        btn.setFont(Theme.font(Font.BOLD, 12));
        btn.setBorder(new EmptyBorder(7, 14, 7, 14));
        btn.addActionListener(e -> {
            activeTab = key;
            loadExchanges();
        });
        return btn;
    }

    private String emptyTitle() {
        return switch (activeTab) {
            case "INCOMING" -> "No incoming exchange requests";
            case "OUTGOING" -> "No outgoing requests yet";
            case "PENDING" -> "No pending requests";
            case "ACCEPTED" -> "No active exchanges right now";
            case "COMPLETED" -> "No completed exchanges yet";
            default -> "No skill exchanges yet";
        };
    }

    private String emptyCopy() {
        return switch (activeTab) {
            case "INCOMING" -> "When classmates request to learn one of your published skills, their requests will appear here.";
            case "OUTGOING" -> "Browse the Skill Marketplace and send a request to connect with a peer mentor.";
            case "ACCEPTED" -> "Accept an incoming request or wait for a peer to accept yours to start collaborating.";
            case "COMPLETED" -> "Once you finish an active skill exchange session, mark it completed to track your progress.";
            default -> "Start by exploring campus skills or publishing something you can teach.";
        };
    }

    private JPanel buildExchangeCard(SkillService.ExchangeDetail ex, int me, SimpleDateFormat fmt) {
        boolean isIncoming = ex.ownerId() == me;
        int peerId = isIncoming ? ex.requesterId() : ex.ownerId();
        String peerName = isIncoming ? ex.requesterName() : ex.ownerName();
        String peerDept = isIncoming ? ex.requesterDepartment() : ex.ownerDepartment();

        Components.RoundedPanel card = new Components.RoundedPanel(14, 4, true);
        card.setLayout(new BorderLayout(16, 12));
        card.setBorder(new EmptyBorder(18, 22, 18, 22));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));

        // Left: Avatar + Main details
        JPanel left = new JPanel(new BorderLayout(14, 0));
        left.setOpaque(false);
        left.add(new Components.AvatarView(peerName, 44), BorderLayout.WEST);

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        titleRow.setOpaque(false);
        titleRow.setAlignmentX(LEFT_ALIGNMENT);
        JLabel skillTitle = new JLabel(ex.skillTitle());
        skillTitle.setFont(Theme.h2Font());
        skillTitle.setForeground(Theme.text());
        titleRow.add(skillTitle);
        titleRow.add(Components.BadgeLabel.neutral(ex.category()));
        titleRow.add(Components.BadgeLabel.level(ex.level()));
        titleRow.add(Components.BadgeLabel.status(ex.status()));

        String roleLine = isIncoming
                ? "Incoming request from " + peerName + " (" + peerDept + ")"
                : "Outgoing request to " + peerName + " (" + peerDept + ")";
        String timeLine = ex.created() == null ? "" : "  •  " + fmt.format(ex.created());
        JLabel meta = new JLabel(roleLine + timeLine);
        meta.setFont(Theme.smallFont());
        meta.setForeground(Theme.textMuted());
        meta.setAlignmentX(LEFT_ALIGNMENT);

        info.add(titleRow);
        info.add(Box.createVerticalStrut(4));
        info.add(meta);

        if (ex.message() != null && !ex.message().isBlank()) {
            info.add(Box.createVerticalStrut(10));
            JLabel msg = new JLabel("<html><div style='width:520px;'>\"" + Components.escapeHtml(ex.message()) + "\"</div></html>");
            msg.setFont(Theme.smallFont());
            msg.setForeground(Theme.text());
            msg.setOpaque(true);
            msg.setBackground(Theme.surfaceSubtle());
            msg.setBorder(new EmptyBorder(8, 12, 8, 12));
            msg.setAlignmentX(LEFT_ALIGNMENT);
            info.add(msg);
        }

        left.add(info, BorderLayout.CENTER);

        // Right: Contextual Actions
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        actions.setOpaque(false);

        String st = ex.status() == null ? "PENDING" : ex.status().toUpperCase();
        if ("PENDING".equals(st)) {
            if (isIncoming) {
                Components.SaaSButton accept = new Components.SaaSButton("Accept", Icons.get(Icons.Kind.CHECK, 14, Color.WHITE), Components.SaaSButton.Variant.SUCCESS);
                Components.SaaSButton decline = new Components.SaaSButton("Reject", Icons.get(Icons.Kind.CLOSE, 14, Theme.dangerText()), Components.SaaSButton.Variant.DANGER);
                accept.addActionListener(e -> updateStatus(ex.id(), "ACCEPTED"));
                decline.addActionListener(e -> updateStatus(ex.id(), "DECLINED"));
                actions.add(accept);
                actions.add(decline);
            } else {
                Components.SaaSButton cancel = new Components.SaaSButton("Cancel Request", Components.SaaSButton.Variant.SECONDARY);
                cancel.addActionListener(e -> {
                    try {
                        ctx.skillService().cancelRequest(ex.id(), me);
                        loadExchanges();
                    } catch (Exception err) {
                        Components.showError(this, err.getMessage());
                    }
                });
                actions.add(cancel);
            }
        } else if ("ACCEPTED".equals(st)) {
            Components.SaaSButton msgBtn = new Components.SaaSButton("Message Peer", Icons.get(Icons.Kind.MESSAGES, 14, Theme.text()), Components.SaaSButton.Variant.SECONDARY);
            msgBtn.addActionListener(e -> ctx.navigateToMessages(peerId));

            Components.SaaSButton complete = new Components.SaaSButton("Mark Completed", Icons.get(Icons.Kind.CHECK_CIRCLE, 14, Color.WHITE), Components.SaaSButton.Variant.SUCCESS);
            complete.addActionListener(e -> {
                try {
                    ctx.skillService().completeExchange(ex.id(), me);
                    loadExchanges();
                } catch (Exception err) {
                    Components.showError(this, err.getMessage());
                }
            });
            actions.add(msgBtn);
            actions.add(complete);
        } else {
            Components.SaaSButton msgBtn = new Components.SaaSButton("Message Peer", Icons.get(Icons.Kind.MESSAGES, 14, Theme.text()), Components.SaaSButton.Variant.SECONDARY);
            msgBtn.addActionListener(e -> ctx.navigateToMessages(peerId));
            actions.add(msgBtn);
        }

        card.add(left, BorderLayout.CENTER);
        card.add(actions, BorderLayout.EAST);
        return card;
    }

    private void updateStatus(int exchangeId, String newStatus) {
        try {
            ctx.skillService().updateRequest(exchangeId, ctx.user().id(), newStatus);
            loadExchanges();
        } catch (Exception ex) {
            Components.showError(this, ex.getMessage());
        }
    }
}
