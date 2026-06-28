package clubvideo.util;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Helpers de construction d'interface — reproduisent les éléments
 * récurrents de la maquette : en-tête de page, champ labellisé,
 * carte statistique, panneau formulaire intégré (au lieu de popups).
 */
public class UI {

    /** Champ texte avec son label au-dessus, empilés verticalement. */
    public static JPanel labeledField(String label, JComponent field) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        JLabel lbl = new JLabel(label);
        lbl.setFont(Theme.FONT_BODY);
        lbl.setForeground(Theme.TEXT_SECONDARY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        if (field.getPreferredSize() != null) field.setPreferredSize(new Dimension(field.getPreferredSize().width, 36));
        p.add(lbl);
        p.add(Box.createVerticalStrut(5));
        p.add(field);
        return p;
    }

    /** En-tête de page : titre + sous-titre optionnel, à gauche, fil d'ariane à droite. */
    public static JPanel pageHeader(String icon, String title, String breadcrumb) {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(24, 28, 16, 28));

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);
        JLabel t = new JLabel(icon + "  " + title);
        t.setFont(new Font("SansSerif", Font.BOLD, 22));
        t.setForeground(Theme.TEXT_PRIMARY);
        t.setAlignmentX(Component.LEFT_ALIGNMENT);
        left.add(t);
        if (breadcrumb != null) {
            JLabel b = new JLabel(breadcrumb);
            b.setFont(Theme.FONT_SMALL);
            b.setForeground(Theme.TEXT_MUTED);
            b.setAlignmentX(Component.LEFT_ALIGNMENT);
            b.setBorder(new EmptyBorder(3, 0, 0, 0));
            left.add(b);
        }
        header.add(left, BorderLayout.WEST);
        return header;
    }

    /** Carte stat du dashboard : icône + grand nombre + libellé + variation. */
    public static JPanel statCard(String icon, String number, String label, Color accent) {
        JPanel card = Theme.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(18, 20, 16, 20));
        card.setPreferredSize(new Dimension(0, 110));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

        JPanel iconBadge = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 30));
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 9, 9));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        iconBadge.setOpaque(false);
        iconBadge.setPreferredSize(new Dimension(36, 36));
        JLabel ic = new JLabel(icon);
        ic.setFont(new Font("SansSerif", Font.PLAIN, 16));
        iconBadge.add(ic);
        top.add(iconBadge, BorderLayout.WEST);
        card.add(top);

        card.add(Box.createVerticalStrut(12));
        JLabel num = new JLabel(number);
        num.setFont(new Font("SansSerif", Font.BOLD, 26));
        num.setForeground(Theme.TEXT_PRIMARY);
        num.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(num);

        card.add(Box.createVerticalStrut(2));
        JLabel lbl = new JLabel(label);
        lbl.setFont(Theme.FONT_SMALL);
        lbl.setForeground(Theme.TEXT_SECONDARY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lbl);

        return card;
    }

    /** Bandeau toolbar (boutons à gauche, recherche à droite) au-dessus d'une table. */
    public static JPanel toolbar(JComponent left, JComponent right) {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        bar.setBorder(new EmptyBorder(0, 28, 14, 28));
        if (left  != null) bar.add(left,  BorderLayout.WEST);
        if (right != null) bar.add(right, BorderLayout.EAST);
        return bar;
    }

    /** Champ de recherche avec icône loupe intégrée visuellement. */
    public static JPanel searchBox(JTextField field, int width) {
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        field.setPreferredSize(new Dimension(width, 36));
        JLabel icon = new JLabel("🔍  ");
        icon.setFont(Theme.FONT_BODY);
        icon.setForeground(Theme.TEXT_MUTED);
        JPanel inner = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                g2.setColor(Theme.BORDER_INPUT);
                g2.draw(new RoundRectangle2D.Float(0, 0, getWidth()-1, getHeight()-1, 8, 8));
                g2.dispose();
            }
        };
        inner.setOpaque(false);
        inner.setPreferredSize(new Dimension(width, 36));
        inner.setBorder(new EmptyBorder(0, 10, 0, 10));
        field.setBorder(BorderFactory.createEmptyBorder(0,0,0,0));
        field.setOpaque(false);
        inner.add(icon, BorderLayout.WEST);
        inner.add(field, BorderLayout.CENTER);
        wrap.add(inner, BorderLayout.CENTER);
        return wrap;
    }

    /** Panneau formulaire INTÉGRÉ dans la page (pas une popup) — style carte blanche maquette. */
    public static class FormCard extends JPanel {
        private final JPanel body;

        public FormCard(String title) {
            super();
            setLayout(new BorderLayout());
            setOpaque(false);

            JPanel card = Theme.card();
            card.setLayout(new BorderLayout());
            card.setBorder(new EmptyBorder(22, 26, 22, 26));

            JLabel t = new JLabel(title);
            t.setFont(new Font("SansSerif", Font.BOLD, 16));
            t.setForeground(Theme.TEXT_PRIMARY);
            t.setBorder(new EmptyBorder(0, 0, 16, 0));
            card.add(t, BorderLayout.NORTH);

            body = new JPanel();
            body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
            body.setOpaque(false);
            card.add(body, BorderLayout.CENTER);

            add(card, BorderLayout.CENTER);
        }

        public void addField(JComponent labeledField) {
            labeledField.setAlignmentX(Component.LEFT_ALIGNMENT);
            body.add(labeledField);
            body.add(Box.createVerticalStrut(14));
        }

        public void addRow(JComponent... labeledFields) {
            JPanel row = new JPanel(new GridLayout(1, labeledFields.length, 16, 0));
            row.setOpaque(false);
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
            for (JComponent f : labeledFields) row.add(f);
            body.add(row);
            body.add(Box.createVerticalStrut(14));
        }

        public void addActions(JComponent... buttons) {
            JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
            row.setOpaque(false);
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            row.setBorder(new EmptyBorder(6, 0, 0, 0));
            for (JComponent b : buttons) row.add(b);
            body.add(row);
        }
    }

    /** Avatar circulaire avec initiales (placeholder photo). */
    public static JPanel avatarCircle(String initials, int size, Color bg) {
        JPanel p = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        p.setOpaque(false);
        p.setPreferredSize(new Dimension(size, size));
        JLabel lbl = new JLabel(initials);
        lbl.setForeground(Color.WHITE);
        lbl.setFont(new Font("SansSerif", Font.BOLD, size/3));
        p.add(lbl);
        return p;
    }
}
