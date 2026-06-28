package clubvideo.util;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Thème visuel "Club Vidéo" — version claire / moderne (style SaaS dashboard).
 * Reproduit la maquette : sidebar bleu marine, fond gris très clair,
 * cartes blanches avec ombre légère, badges colorés (vert/rouge/orange),
 * boutons bleus arrondis, champs avec bordure grise fine.
 */
public class Theme {

    // ── Fond général ──────────────────────────────────────────
    public static final Color BG_APP          = new Color(244, 246, 249); // fond gris très clair
    public static final Color BG_PANEL        = new Color(244, 246, 249);
    public static final Color BG_CARD         = Color.WHITE;
    public static final Color BG_DARK         = BG_APP; // alias rétro-compat (ancien nom)

    // ── Sidebar bleu marine ───────────────────────────────────
    public static final Color SIDEBAR_BG      = new Color(30, 41, 59);   // bleu marine (#1E293B)
    public static final Color SIDEBAR_BG_HOVER= new Color(40, 53, 74);
    public static final Color SIDEBAR_ACTIVE  = new Color(59, 130, 246); // bleu accent
    public static final Color SIDEBAR_TEXT    = new Color(203, 213, 225);
    public static final Color SIDEBAR_TEXT_DIM= new Color(148, 163, 184);

    // ── Couleurs d'accent ─────────────────────────────────────
    public static final Color ACCENT          = new Color(37, 99, 235);  // bleu principal
    public static final Color ACCENT_HOVER    = new Color(29, 78, 216);
    public static final Color ACCENT_GREEN    = new Color(22, 163, 74);
    public static final Color ACCENT_RED      = new Color(220, 38, 38);
    public static final Color ACCENT_ORANGE   = new Color(217, 119, 6);
    public static final Color ACCENT_PURPLE   = new Color(147, 51, 234);

    // ── Texte ─────────────────────────────────────────────────
    public static final Color TEXT_PRIMARY    = new Color(15, 23, 42);   // quasi noir
    public static final Color TEXT_SECONDARY  = new Color(100, 116, 139);
    public static final Color TEXT_MUTED      = new Color(148, 163, 184);

    // ── Bordures / lignes ─────────────────────────────────────
    public static final Color BORDER_COLOR    = new Color(226, 232, 240);
    public static final Color BORDER_INPUT    = new Color(203, 213, 225);

    // ── Champs de saisie ──────────────────────────────────────
    public static final Color BG_INPUT        = Color.WHITE;

    // ── Tableau ───────────────────────────────────────────────
    public static final Color ROW_EVEN        = Color.WHITE;
    public static final Color ROW_ODD         = new Color(249, 250, 252);
    public static final Color ROW_SELECTED    = new Color(219, 234, 254);
    public static final Color TABLE_HEADER    = new Color(248, 250, 252);

    // ── Badges statut ─────────────────────────────────────────
    public static final Color BADGE_GREEN_BG  = new Color(220, 252, 231);
    public static final Color BADGE_GREEN_FG  = new Color(22, 163, 74);
    public static final Color BADGE_RED_BG    = new Color(254, 226, 226);
    public static final Color BADGE_RED_FG    = new Color(220, 38, 38);
    public static final Color BADGE_ORANGE_BG = new Color(254, 243, 199);
    public static final Color BADGE_ORANGE_FG = new Color(180, 83, 9);
    public static final Color BADGE_BLUE_BG   = new Color(219, 234, 254);
    public static final Color BADGE_BLUE_FG   = new Color(37, 99, 235);
    public static final Color BADGE_PURPLE_BG = new Color(243, 232, 255);
    public static final Color BADGE_PURPLE_FG = new Color(147, 51, 234);

    // ── Polices ───────────────────────────────────────────────
    public static final Font FONT_TITLE    = new Font("SansSerif", Font.BOLD, 22);
    public static final Font FONT_SUBTITLE = new Font("SansSerif", Font.BOLD, 15);
    public static final Font FONT_BODY     = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_SMALL    = new Font("SansSerif", Font.PLAIN, 11);
    public static final Font FONT_NAV      = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONT_TABLE_H  = new Font("SansSerif", Font.BOLD, 12);
    public static final Font FONT_TABLE_B  = new Font("SansSerif", Font.PLAIN, 13);

    // ════════════════════════════════════════════════════════════
    //  COMPOSANTS RÉUTILISABLES
    // ════════════════════════════════════════════════════════════

    /** Bouton principal arrondi, couleur pleine, texte blanc, hover assombri. */
    public static JButton primaryButton(String text, Color bg) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color c = getModel().isPressed() ? bg.darker().darker()
                        : getModel().isRollover() ? bg.darker() : bg;
                g2.setColor(c);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                g2.dispose();
                super.paintComponent(g);
            }
            @Override public void updateUI() {
                super.updateUI();
                setForeground(Color.WHITE);
                setContentAreaFilled(false);
                setBorderPainted(false);
            }
        };
        btn.setForeground(Color.WHITE);
        btn.setFont(FONT_NAV);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        return btn;
    }

    /** Bouton secondaire — fond blanc, bordure grise, texte sombre. */
    public static JButton secondaryButton(String text) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? new Color(241, 245, 249) : Color.WHITE);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                g2.setColor(BORDER_INPUT);
                g2.draw(new RoundRectangle2D.Float(0, 0, getWidth()-1, getHeight()-1, 8, 8));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setForeground(TEXT_PRIMARY);
        btn.setFont(FONT_NAV);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        return btn;
    }

    public static JTextField styledField(int cols) {
        JTextField tf = new JTextField(cols);
        tf.setBackground(BG_INPUT);
        tf.setForeground(TEXT_PRIMARY);
        tf.setCaretColor(TEXT_PRIMARY);
        tf.setFont(FONT_BODY);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_INPUT, 1, true),
            BorderFactory.createEmptyBorder(7, 11, 7, 11)));
        return tf;
    }

    public static JPasswordField styledPassword(int cols) {
        JPasswordField tf = new JPasswordField(cols);
        tf.setBackground(BG_INPUT);
        tf.setForeground(TEXT_PRIMARY);
        tf.setCaretColor(TEXT_PRIMARY);
        tf.setFont(FONT_BODY);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_INPUT, 1, true),
            BorderFactory.createEmptyBorder(7, 11, 7, 11)));
        return tf;
    }

    public static JComboBox<?> styledCombo(Object[] items) {
        JComboBox<Object> cb = new JComboBox<>(items);
        cb.setBackground(BG_INPUT);
        cb.setForeground(TEXT_PRIMARY);
        cb.setFont(FONT_BODY);
        cb.setBorder(BorderFactory.createLineBorder(BORDER_INPUT, 1, true));
        return cb;
    }

    /** Carte blanche avec coins arrondis + ombre légère (style maquette). */
    public static JPanel card() {
        JPanel card = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // ombre légère
                g2.setColor(new Color(15, 23, 42, 14));
                g2.fill(new RoundRectangle2D.Float(0, 3, getWidth()-2, getHeight()-3, 12, 12));
                // carte blanche
                g2.setColor(BG_CARD);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth()-2, getHeight()-5, 12, 12));
                g2.setColor(BORDER_COLOR);
                g2.draw(new RoundRectangle2D.Float(0, 0, getWidth()-3, getHeight()-6, 12, 12));
                g2.dispose();
            }
        };
        card.setOpaque(false);
        return card;
    }

    /** Badge coloré arrondi (ex: "Disponible", "Louée"). */
    public static JLabel badge(String text, Color bg, Color fg) {
        JLabel lbl = new JLabel(text, SwingConstants.CENTER) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), getHeight(), getHeight()));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        lbl.setForeground(fg);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 11));
        lbl.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        lbl.setOpaque(false);
        return lbl;
    }

    public static void applyGlobal() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {}

        UIManager.put("Panel.background",            BG_APP);
        UIManager.put("OptionPane.background",        BG_CARD);
        UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);
        UIManager.put("Button.background",            BG_INPUT);
        UIManager.put("Button.foreground",            TEXT_PRIMARY);
        UIManager.put("TextField.background",         BG_INPUT);
        UIManager.put("TextField.foreground",         TEXT_PRIMARY);
        UIManager.put("TextField.caretForeground",    TEXT_PRIMARY);
        UIManager.put("PasswordField.background",     BG_INPUT);
        UIManager.put("PasswordField.foreground",     TEXT_PRIMARY);
        UIManager.put("ComboBox.background",          BG_INPUT);
        UIManager.put("ComboBox.foreground",          TEXT_PRIMARY);
        UIManager.put("ComboBox.selectionBackground", ACCENT);
        UIManager.put("ComboBox.selectionForeground", Color.WHITE);
        UIManager.put("Label.foreground",             TEXT_PRIMARY);
        UIManager.put("ScrollPane.background",        BG_APP);
        UIManager.put("Viewport.background",          BG_APP);
        UIManager.put("PopupMenu.background",         BG_CARD);
        UIManager.put("MenuItem.background",          BG_CARD);
        UIManager.put("MenuItem.foreground",          TEXT_PRIMARY);
    }
}
