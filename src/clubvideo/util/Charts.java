package clubvideo.util;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.util.List;

/**
 * Composants graphiques dessinés en Graphics2D — courbe (LineChart)
 * et anneau (DonutChart) — pour reproduire le dashboard de la maquette.
 */
public class Charts {

    // ════════════════════════════════════════════════════════════
    //  COURBE — locations par mois
    // ════════════════════════════════════════════════════════════
    public static class LineChartPanel extends JPanel {
        private final String[] labels;
        private final int[]    values;
        private final Color    lineColor;

        public LineChartPanel(String[] labels, int[] values, Color lineColor) {
            this.labels = labels;
            this.values = values;
            this.lineColor = lineColor;
            setOpaque(false);
            setPreferredSize(new Dimension(0, 200));
        }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int padL = 34, padR = 12, padT = 10, padB = 24;
            int w = getWidth()  - padL - padR;
            int h = getHeight() - padT - padB;
            if (w <= 0 || h <= 0 || values.length == 0) { g2.dispose(); return; }

            int max = 1;
            for (int v : values) max = Math.max(max, v);
            // arrondir max au multiple de 10 sup
            max = ((max / 10) + 1) * 10;

            // Grille horizontale + labels Y
            g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
            g2.setColor(Theme.TEXT_MUTED);
            int steps = 4;
            for (int i = 0; i <= steps; i++) {
                int y = padT + h - (h * i / steps);
                g2.setColor(new Color(226, 232, 240));
                g2.drawLine(padL, y, padL + w, y);
                g2.setColor(Theme.TEXT_MUTED);
                String lbl = String.valueOf(max * i / steps);
                g2.drawString(lbl, padL - 10 - g2.getFontMetrics().stringWidth(lbl), y + 4);
            }

            // Points
            int n = values.length;
            int[] xs = new int[n];
            int[] ys = new int[n];
            for (int i = 0; i < n; i++) {
                xs[i] = padL + (n == 1 ? 0 : w * i / (n - 1));
                ys[i] = padT + h - (int) ((double) values[i] / max * h);
            }

            // Zone remplie sous la courbe (dégradé léger)
            int[] fillX = new int[n + 2];
            int[] fillY = new int[n + 2];
            System.arraycopy(xs, 0, fillX, 0, n);
            System.arraycopy(ys, 0, fillY, 0, n);
            fillX[n] = xs[n-1]; fillY[n] = padT + h;
            fillX[n+1] = xs[0]; fillY[n+1] = padT + h;
            g2.setColor(new Color(lineColor.getRed(), lineColor.getGreen(), lineColor.getBlue(), 28));
            g2.fillPolygon(fillX, fillY, n + 2);

            // Courbe
            g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(lineColor);
            for (int i = 0; i < n - 1; i++) g2.drawLine(xs[i], ys[i], xs[i+1], ys[i+1]);

            // Points + halo
            for (int i = 0; i < n; i++) {
                g2.setColor(Color.WHITE);
                g2.fill(new Ellipse2D.Float(xs[i]-4, ys[i]-4, 8, 8));
                g2.setColor(lineColor);
                g2.fill(new Ellipse2D.Float(xs[i]-3, ys[i]-3, 6, 6));
            }

            // Labels X (mois) — affiche un sur deux si trop serré
            g2.setColor(Theme.TEXT_MUTED);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
            int skip = labels.length > 8 ? 2 : 1;
            for (int i = 0; i < n; i += skip) {
                String lbl = labels[i];
                int lw = g2.getFontMetrics().stringWidth(lbl);
                g2.drawString(lbl, xs[i] - lw/2, getHeight() - 6);
            }

            g2.dispose();
        }
    }

    // ════════════════════════════════════════════════════════════
    //  DONUT — répartition par catégorie
    // ════════════════════════════════════════════════════════════
    public static class DonutChartPanel extends JPanel {
        private final List<Segment> segments;
        private final int totalValue;
        private final String centerLabel;

        public static class Segment {
            public final String label; public final int value; public final Color color;
            public Segment(String label, int value, Color color) { this.label = label; this.value = value; this.color = color; }
        }

        public DonutChartPanel(List<Segment> segments, String centerLabel) {
            this.segments = segments;
            this.centerLabel = centerLabel;
            int t = 0; for (Segment s : segments) t += s.value;
            this.totalValue = Math.max(t, 1);
            setOpaque(false);
            setPreferredSize(new Dimension(160, 160));
        }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int size = Math.min(getWidth(), getHeight()) - 4;
            int x = (getWidth() - size) / 2;
            int y = (getHeight() - size) / 2;
            float thickness = size * 0.28f;

            double start = -90;
            for (Segment s : segments) {
                double angle = 360.0 * s.value / totalValue;
                g2.setStroke(new BasicStroke(thickness, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
                g2.setColor(s.color);
                g2.draw(new Arc2D.Double(x + thickness/2, y + thickness/2,
                        size - thickness, size - thickness, start, -angle, Arc2D.OPEN));
                start -= angle;
            }

            // Centre : texte
            g2.setColor(Theme.TEXT_PRIMARY);
            g2.setFont(new Font("SansSerif", Font.BOLD, 20));
            FontMetrics fm = g2.getFontMetrics();
            String num = centerLabel;
            g2.drawString(num, getWidth()/2 - fm.stringWidth(num)/2, getHeight()/2 - 2);

            g2.dispose();
        }
    }

    /** Légende compacte pour le donut : puce colorée + libellé. */
    public static JPanel donutLegend(List<DonutChartPanel.Segment> segments) {
        JPanel legend = new JPanel();
        legend.setLayout(new BoxLayout(legend, BoxLayout.Y_AXIS));
        legend.setOpaque(false);
        for (DonutChartPanel.Segment s : segments) {
            JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 3));
            row.setOpaque(false);
            JLabel dot = new JLabel("●");
            dot.setForeground(s.color);
            dot.setFont(new Font("SansSerif", Font.PLAIN, 12));
            JLabel txt = new JLabel(s.label);
            txt.setFont(Theme.FONT_SMALL);
            txt.setForeground(Theme.TEXT_SECONDARY);
            row.add(dot); row.add(txt);
            legend.add(row);
        }
        return legend;
    }
}
