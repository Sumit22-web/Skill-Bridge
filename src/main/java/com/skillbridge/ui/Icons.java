package com.skillbridge.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

public final class Icons {
    public enum Kind {
        LOGO,
        DASHBOARD,
        EXPLORE,
        MY_SKILLS,
        EXCHANGES,
        MESSAGES,
        PROFILE,
        SETTINGS,
        LOGOUT,
        SEARCH,
        BELL,
        SUN,
        MOON,
        PLUS,
        CHECK,
        CLOSE,
        ARROW_RIGHT,
        SPARKLES,
        USERS,
        CLOCK,
        CHECK_CIRCLE,
        BOOK_OPEN,
        EYE,
        EYE_OFF,
        EDIT,
        TRASH,
        SEND,
        DATABASE,
        SHIELD,
        REFRESH
    }

    private Icons() {}

    public static Icon get(Kind kind, int size, Color color) {
        return new VectorIcon(kind, size, color);
    }

    public static Icon logo(int size) {
        return new VectorIcon(Kind.LOGO, size, Theme.INDIGO);
    }

    private static final class VectorIcon implements Icon {
        private final Kind kind;
        private final int size;
        private final Color color;

        VectorIcon(Kind kind, int size, Color color) {
            this.kind = kind;
            this.size = size;
            this.color = color;
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.translate(x, y);

            float s = size / 24f;
            g2.scale(s, s);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.85f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            switch (kind) {
                case LOGO -> paintLogo(g2);
                case DASHBOARD -> {
                    g2.draw(new RoundRectangle2D.Float(3, 3, 7, 9, 2, 2));
                    g2.draw(new RoundRectangle2D.Float(14, 3, 7, 5, 2, 2));
                    g2.draw(new RoundRectangle2D.Float(14, 12, 7, 9, 2, 2));
                    g2.draw(new RoundRectangle2D.Float(3, 16, 7, 5, 2, 2));
                }
                case EXPLORE -> {
                    g2.draw(new Ellipse2D.Float(3, 3, 18, 18));
                    Polygon p = new Polygon(new int[]{16, 13, 8, 11}, new int[]{8, 13, 16, 11}, 4);
                    g2.fill(p);
                }
                case MY_SKILLS -> {
                    g2.draw(new RoundRectangle2D.Float(3, 4, 18, 15, 2.5f, 2.5f));
                    g2.draw(new Line2D.Float(8, 21, 16, 21));
                    g2.draw(new Line2D.Float(12, 19, 12, 21));
                    g2.draw(new Line2D.Float(7.5f, 10f, 10.5f, 13f));
                    g2.draw(new Line2D.Float(10.5f, 13f, 16.5f, 8f));
                }
                case EXCHANGES -> {
                    g2.draw(new Line2D.Float(4, 8, 19, 8));
                    g2.draw(new Line2D.Float(15, 4, 19, 8));
                    g2.draw(new Line2D.Float(15, 12, 19, 8));
                    g2.draw(new Line2D.Float(20, 16, 5, 16));
                    g2.draw(new Line2D.Float(9, 12, 5, 16));
                    g2.draw(new Line2D.Float(9, 20, 5, 16));
                }
                case MESSAGES -> {
                    Path2D p = new Path2D.Float();
                    p.moveTo(4, 6);
                    p.quadTo(4, 4, 6, 4);
                    p.lineTo(18, 4);
                    p.quadTo(20, 4, 20, 6);
                    p.lineTo(20, 15);
                    p.quadTo(20, 17, 18, 17);
                    p.lineTo(9, 17);
                    p.lineTo(5, 21);
                    p.lineTo(5, 17);
                    p.quadTo(4, 17, 4, 15);
                    p.closePath();
                    g2.draw(p);
                    g2.draw(new Line2D.Float(8, 9, 16, 9));
                    g2.draw(new Line2D.Float(8, 12.5f, 13, 12.5f));
                }
                case PROFILE -> {
                    g2.draw(new Ellipse2D.Float(8, 3.5f, 8, 8));
                    Path2D p = new Path2D.Float();
                    p.moveTo(4.5, 20.5);
                    p.quadTo(4.5, 14.5, 12, 14.5);
                    p.quadTo(19.5, 14.5, 19.5, 20.5);
                    g2.draw(p);
                }
                case SETTINGS -> {
                    g2.draw(new Ellipse2D.Float(9, 9, 6, 6));
                    for (int i = 0; i < 8; i++) {
                        double a = i * Math.PI / 4.0;
                        float x1 = 12f + (float) (Math.cos(a) * 6.5);
                        float y1 = 12f + (float) (Math.sin(a) * 6.5);
                        float x2 = 12f + (float) (Math.cos(a) * 9.5);
                        float y2 = 12f + (float) (Math.sin(a) * 9.5);
                        g2.draw(new Line2D.Float(x1, y1, x2, y2));
                    }
                }
                case LOGOUT -> {
                    g2.draw(new Line2D.Float(10, 4, 5, 4));
                    g2.draw(new Line2D.Float(5, 4, 5, 20));
                    g2.draw(new Line2D.Float(5, 20, 10, 20));
                    g2.draw(new Line2D.Float(10, 12, 20, 12));
                    g2.draw(new Line2D.Float(16, 8, 20, 12));
                    g2.draw(new Line2D.Float(16, 16, 20, 12));
                }
                case SEARCH -> {
                    g2.draw(new Ellipse2D.Float(4, 4, 13, 13));
                    g2.draw(new Line2D.Float(15.5f, 15.5f, 20, 20));
                }
                case BELL -> {
                    Path2D p = new Path2D.Float();
                    p.moveTo(6, 15);
                    p.lineTo(6, 10);
                    p.quadTo(6, 4.5, 12, 4.5);
                    p.quadTo(18, 4.5, 18, 10);
                    p.lineTo(18, 15);
                    p.lineTo(20, 17.5);
                    p.lineTo(4, 17.5);
                    p.closePath();
                    g2.draw(p);
                    g2.draw(new Line2D.Float(10, 20.5f, 14, 20.5f));
                }
                case SUN -> {
                    g2.draw(new Ellipse2D.Float(7.5f, 7.5f, 9, 9));
                    for (int i = 0; i < 8; i++) {
                        double a = i * Math.PI / 4.0;
                        float x1 = 12f + (float) (Math.cos(a) * 7.2);
                        float y1 = 12f + (float) (Math.sin(a) * 7.2);
                        float x2 = 12f + (float) (Math.cos(a) * 10.0);
                        float y2 = 12f + (float) (Math.sin(a) * 10.0);
                        g2.draw(new Line2D.Float(x1, y1, x2, y2));
                    }
                }
                case MOON -> {
                    Path2D p = new Path2D.Float();
                    p.moveTo(19, 14.5);
                    p.curveTo(16, 16, 11, 15, 9.5, 11);
                    p.curveTo(8.3, 8, 9.5, 5, 11.5, 3.5);
                    p.curveTo(6, 4, 3.5, 9, 4.5, 14);
                    p.curveTo(5.8, 19.5, 12.5, 22, 17.5, 18.5);
                    p.curveTo(18.5, 17.5, 19, 16, 19, 14.5);
                    g2.draw(p);
                }
                case PLUS -> {
                    g2.draw(new Line2D.Float(12, 5, 12, 19));
                    g2.draw(new Line2D.Float(5, 12, 19, 12));
                }
                case CHECK -> {
                    g2.draw(new Line2D.Float(5, 12.5f, 10, 17.5f));
                    g2.draw(new Line2D.Float(10, 17.5f, 19, 7));
                }
                case CLOSE -> {
                    g2.draw(new Line2D.Float(6, 6, 18, 18));
                    g2.draw(new Line2D.Float(18, 6, 6, 18));
                }
                case ARROW_RIGHT -> {
                    g2.draw(new Line2D.Float(5, 12, 19, 12));
                    g2.draw(new Line2D.Float(13, 6, 19, 12));
                    g2.draw(new Line2D.Float(13, 18, 19, 12));
                }
                case SPARKLES -> {
                    Path2D star = new Path2D.Float();
                    star.moveTo(12, 3);
                    star.quadTo(12.5, 11.5, 21, 12);
                    star.quadTo(12.5, 12.5, 12, 21);
                    star.quadTo(11.5, 12.5, 3, 12);
                    star.quadTo(11.5, 11.5, 12, 3);
                    g2.draw(star);
                }
                case USERS -> {
                    g2.draw(new Ellipse2D.Float(5.5f, 4.5f, 6, 6));
                    Path2D u1 = new Path2D.Float();
                    u1.moveTo(2.5, 19.5);
                    u1.quadTo(2.5, 14, 8.5, 14);
                    u1.quadTo(14.5, 14, 14.5, 19.5);
                    g2.draw(u1);
                    g2.draw(new Ellipse2D.Float(13.5f, 5.5f, 5, 5));
                    Path2D u2 = new Path2D.Float();
                    u2.moveTo(16, 14);
                    u2.quadTo(21.5, 14.2, 21.5, 19.5);
                    g2.draw(u2);
                }
                case CLOCK -> {
                    g2.draw(new Ellipse2D.Float(3, 3, 18, 18));
                    g2.draw(new Line2D.Float(12, 7, 12, 12));
                    g2.draw(new Line2D.Float(12, 12, 15.5f, 14.5f));
                }
                case CHECK_CIRCLE -> {
                    g2.draw(new Ellipse2D.Float(3, 3, 18, 18));
                    g2.draw(new Line2D.Float(8, 12.5f, 11, 15.5f));
                    g2.draw(new Line2D.Float(11, 15.5f, 16.5f, 9.5f));
                }
                case BOOK_OPEN -> {
                    Path2D p = new Path2D.Float();
                    p.moveTo(3, 5);
                    p.quadTo(8, 4, 12, 7);
                    p.quadTo(16, 4, 21, 5);
                    p.lineTo(21, 18.5);
                    p.quadTo(16, 17.5, 12, 20);
                    p.quadTo(8, 17.5, 3, 18.5);
                    p.closePath();
                    g2.draw(p);
                    g2.draw(new Line2D.Float(12, 7, 12, 20));
                }
                case EYE -> {
                    Path2D p = new Path2D.Float();
                    p.moveTo(2.5, 12);
                    p.quadTo(12, 4.5, 21.5, 12);
                    p.quadTo(12, 19.5, 2.5, 12);
                    g2.draw(p);
                    g2.draw(new Ellipse2D.Float(9.5f, 9.5f, 5, 5));
                }
                case EYE_OFF -> {
                    Path2D p = new Path2D.Float();
                    p.moveTo(2.5, 12);
                    p.quadTo(12, 4.5, 21.5, 12);
                    p.quadTo(12, 19.5, 2.5, 12);
                    g2.draw(p);
                    g2.draw(new Line2D.Float(4, 4, 20, 20));
                }
                case EDIT -> {
                    Path2D p = new Path2D.Float();
                    p.moveTo(14.5, 4.5);
                    p.lineTo(19.5, 9.5);
                    p.lineTo(9, 20);
                    p.lineTo(4, 20);
                    p.lineTo(4, 15);
                    p.closePath();
                    g2.draw(p);
                }
                case TRASH -> {
                    g2.draw(new Line2D.Float(4, 6, 20, 6));
                    g2.draw(new Line2D.Float(9, 6, 9, 3.5f));
                    g2.draw(new Line2D.Float(9, 3.5f, 15, 3.5f));
                    g2.draw(new Line2D.Float(15, 3.5f, 15, 6));
                    g2.draw(new RoundRectangle2D.Float(6, 6, 12, 14.5f, 2, 2));
                    g2.draw(new Line2D.Float(10, 10, 10, 16.5f));
                    g2.draw(new Line2D.Float(14, 10, 14, 16.5f));
                }
                case SEND -> {
                    Path2D p = new Path2D.Float();
                    p.moveTo(20, 4);
                    p.lineTo(11, 13);
                    p.moveTo(20, 4);
                    p.lineTo(14, 20);
                    p.lineTo(11, 13);
                    p.lineTo(4, 10);
                    p.closePath();
                    g2.draw(p);
                }
                case DATABASE -> {
                    g2.draw(new Ellipse2D.Float(4, 3.5f, 16, 5));
                    g2.draw(new Line2D.Float(4, 6, 4, 18));
                    g2.draw(new Line2D.Float(20, 6, 20, 18));
                    g2.draw(new Arc2D.Float(4, 9.5f, 16, 5, 180, 180, Arc2D.OPEN));
                    g2.draw(new Arc2D.Float(4, 15.5f, 16, 5, 180, 180, Arc2D.OPEN));
                }
                case SHIELD -> {
                    Path2D p = new Path2D.Float();
                    p.moveTo(12, 3);
                    p.lineTo(19.5, 6);
                    p.lineTo(19.5, 12);
                    p.quadTo(19.5, 18, 12, 21);
                    p.quadTo(4.5, 18, 4.5, 12);
                    p.lineTo(4.5, 6);
                    p.closePath();
                    g2.draw(p);
                    g2.draw(new Line2D.Float(9, 12, 11, 14));
                    g2.draw(new Line2D.Float(11, 14, 15.5f, 9.5f));
                }
                case REFRESH -> {
                    g2.draw(new Arc2D.Float(4, 4, 16, 16, 35, 290, Arc2D.OPEN));
                    g2.draw(new Line2D.Float(17, 3.5f, 19.5f, 8.5f));
                    g2.draw(new Line2D.Float(14.5f, 8.5f, 19.5f, 8.5f));
                }
            }
            g2.dispose();
        }

        private void paintLogo(Graphics2D g2) {
            GradientPaint gp = new GradientPaint(0, 0, Theme.INDIGO, 24, 24, Theme.VIOLET);
            g2.setPaint(gp);
            g2.fill(new RoundRectangle2D.Float(1, 1, 22, 22, 7, 7));

            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2.1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            Path2D bridge = new Path2D.Float();
            bridge.moveTo(5.5, 15.5);
            bridge.quadTo(12, 6.5, 18.5, 15.5);
            g2.draw(bridge);
            g2.fill(new Ellipse2D.Float(4.5f, 14.5f, 3.5f, 3.5f));
            g2.fill(new Ellipse2D.Float(16.0f, 14.5f, 3.5f, 3.5f));
            g2.fill(new Ellipse2D.Float(10.25f, 6.25f, 3.5f, 3.5f));
        }
    }
}
