package clubvideo.ui;

import clubvideo.dao.AbonneDAO;
import clubvideo.dao.CassetteDAO;
import clubvideo.dao.LocationDAO;
import clubvideo.model.Abonne;
import clubvideo.model.Cassette;
import clubvideo.model.Location;
import clubvideo.util.Session;
import clubvideo.util.StyledTable;
import clubvideo.util.Theme;
import clubvideo.util.UI;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.time.format.DateTimeFormatter;

/**
 * Locations & Retours — reproduit les cadres 7 (Gestion des locations) et
 * 8 (Gestion des retours) de la maquette : formulaire intégré à gauche
 * (qui bascule via onglets segmentés Location/Retour), liste "en cours"
 * unique à droite, dans un layout deux colonnes.
 */
public class LocationPanel extends JPanel {

    private final LocationDAO locDAO = new LocationDAO();
    private final AbonneDAO   abDAO  = new AbonneDAO();
    private final CassetteDAO casDAO = new CassetteDAO();
    private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final String[] COLS = {"N° Abonné","Nom abonné","N° Cassette","Titre","Catégorie","Date location"};
    private final DefaultTableModel model = new DefaultTableModel(COLS, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final StyledTable table = new StyledTable(model);
    private JLabel listTitle;

    private final CardLayout formCards = new CardLayout();
    private final JPanel     formPanel = new JPanel(formCards);
    private JButton tabLocations, tabRetours;

    private JComboBox<Abonne>   cbAboLouer;
    private JComboBox<Cassette> cbCasLouer;
    private JComboBox<Abonne>   cbAboRetour;
    private JComboBox<Cassette> cbCasRetour;

    public LocationPanel() {
        super(new BorderLayout());
        setOpaque(false);
        buildUI();
        loadData();
    }

    private void buildUI() {
        JPanel header = UI.pageHeader("📋", "Locations & Retours", null);
        if (Session.isEmploye()) {
            JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            right.setOpaque(false);
            right.add(buildRuleBadge());
            header.add(right, BorderLayout.EAST);
        }
        add(header, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(0, 28, 28, 28));

        if (Session.isClient()) {
            body.add(buildReadOnlyList(), BorderLayout.CENTER);
            add(body, BorderLayout.CENTER);
            return;
        }

        // ── Onglets segmentés ────────────────────────────────────
        JPanel tabs = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        tabs.setOpaque(false);
        tabs.setBorder(new EmptyBorder(0,0,16,0));
        tabLocations = segmentButton("📼  Nouvelle location");
        tabRetours   = segmentButton("↩  Enregistrer un retour");
        tabLocations.addActionListener(e -> showSub(true));
        tabRetours.addActionListener(e -> showSub(false));
        tabs.add(tabLocations); tabs.add(tabRetours);
        body.add(tabs, BorderLayout.NORTH);

        // ── Deux colonnes : formulaire (CardLayout) | liste partagée ──
        JPanel split = new JPanel(new GridLayout(1, 2, 20, 0));
        split.setOpaque(false);

        formPanel.setOpaque(false);
        formPanel.add(buildLouerForm(), "LOC");
        formPanel.add(buildRetourForm(), "RET");
        split.add(formPanel);

        split.add(buildListCard());

        body.add(split, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        showSub(true);
    }

    private JButton segmentButton(String text) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean sel = Boolean.TRUE.equals(getClientProperty("active"));
                g2.setColor(sel ? Theme.ACCENT : Color.WHITE);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                if (!sel) { g2.setColor(Theme.BORDER_INPUT); g2.draw(new RoundRectangle2D.Float(0,0,getWidth()-1,getHeight()-1,8,8)); }
                g2.dispose(); super.paintComponent(g);
            }
        };
        b.putClientProperty("active", false);
        b.setForeground(Theme.TEXT_PRIMARY);
        b.setFont(Theme.FONT_NAV);
        b.setContentAreaFilled(false); b.setBorderPainted(false); b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));
        return b;
    }

    private void showSub(boolean louer) {
        formCards.show(formPanel, louer ? "LOC" : "RET");
        updateSegment(tabLocations, louer);
        updateSegment(tabRetours, !louer);
        listTitle.setText(louer ? "Locations en cours" : "Locations en cours (à retourner)");
        if (louer) refreshCombosLouer(); else refreshCombosRetour();
    }

    private void updateSegment(JButton b, boolean active) {
        b.putClientProperty("active", active);
        b.setForeground(active ? Color.WHITE : Theme.TEXT_PRIMARY);
        b.repaint();
    }

    private JPanel buildRuleBadge() {
        JPanel badge = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 6)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.BADGE_ORANGE_BG);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                g2.dispose();
            }
        };
        badge.setOpaque(false);
        JLabel lbl = new JLabel("⚠  Max 3 cassettes par abonné");
        lbl.setFont(Theme.FONT_SMALL); lbl.setForeground(Theme.BADGE_ORANGE_FG);
        badge.add(lbl);
        return badge;
    }

    // ════════════════════════════════════════════════════════════
    //  Formulaire "Nouvelle location" — cadre 7
    // ════════════════════════════════════════════════════════════

    private JPanel buildLouerForm() {
        UI.FormCard form = new UI.FormCard("Nouvelle location");
        cbAboLouer = new JComboBox<>();
        cbCasLouer = new JComboBox<>();
        styleCombo(cbAboLouer); styleCombo(cbCasLouer);

        form.addField(UI.labeledField("Abonné *", cbAboLouer));
        form.addField(UI.labeledField("Cassette *", cbCasLouer));

        JLabel info = new JLabel("<html>ℹ Max 3 cassettes par abonné.</html>");
        info.setFont(Theme.FONT_SMALL); info.setForeground(Theme.TEXT_MUTED);
        info.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.setBorder(new EmptyBorder(0,0,12,0));
        form.addField(info);

        JButton btnValider = Theme.primaryButton("Enregistrer la location", Theme.ACCENT);
        btnValider.addActionListener(e -> doLouer());
        form.addActions(btnValider);
        return form;
    }

    private void refreshCombosLouer() {
        if (cbAboLouer == null) return;
        cbAboLouer.removeAllItems();
        cbCasLouer.removeAllItems();
        for (Abonne a : abDAO.findAll()) cbAboLouer.addItem(a);
        for (Cassette c : casDAO.findAll()) cbCasLouer.addItem(c);
    }

    private void doLouer() {
        Abonne   ab  = (Abonne)   cbAboLouer.getSelectedItem();
        Cassette cas = (Cassette) cbCasLouer.getSelectedItem();
        if (ab == null || cas == null) {
            JOptionPane.showMessageDialog(this, "Sélectionnez un abonné et une cassette.", "Champs manquants", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            locDAO.louer(ab.getNumAbonne(), cas.getNumCassette());
            loadData();
            JOptionPane.showMessageDialog(this, "✅ Location enregistrée !", "Succès", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Limite atteinte", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ════════════════════════════════════════════════════════════
    //  Formulaire "Enregistrer un retour" — cadre 8
    // ════════════════════════════════════════════════════════════

    private JPanel buildRetourForm() {
        UI.FormCard form = new UI.FormCard("Enregistrer un retour");
        cbAboRetour = new JComboBox<>();
        cbCasRetour = new JComboBox<>();
        styleCombo(cbAboRetour); styleCombo(cbCasRetour);

        form.addField(UI.labeledField("Abonné *", cbAboRetour));
        form.addField(UI.labeledField("Cassette louée *", cbCasRetour));

        JButton btnValider = Theme.primaryButton("Valider le retour", Theme.ACCENT_GREEN);
        btnValider.addActionListener(e -> doRetour());
        form.addActions(btnValider);
        return form;
    }

    private void refreshCombosRetour() {
        if (cbAboRetour == null) return;
        cbAboRetour.removeAllItems();
        cbCasRetour.removeAllItems();
        for (Abonne a : abDAO.findAll()) cbAboRetour.addItem(a);
        for (Cassette c : casDAO.findAll()) cbCasRetour.addItem(c);
    }

    private void doRetour() {
        Abonne   ab  = (Abonne)   cbAboRetour.getSelectedItem();
        Cassette cas = (Cassette) cbCasRetour.getSelectedItem();
        if (ab == null || cas == null) {
            JOptionPane.showMessageDialog(this, "Sélectionnez un abonné et une cassette.", "Champs manquants", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this,
            "Confirmer le retour de « " + cas.getTitre() + " » par " + ab.getNomAbonne() + " ?",
            "Confirmer le retour", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;

        if (locDAO.retourner(ab.getNumAbonne(), cas.getNumCassette())) {
            loadData();
            JOptionPane.showMessageDialog(this, "✅ Retour enregistré.", "Succès", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Erreur lors du retour (location introuvable ?).", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ════════════════════════════════════════════════════════════
    //  Carte liste partagée (droite)
    // ════════════════════════════════════════════════════════════

    private JPanel buildListCard() {
        JPanel listCard = Theme.card();
        listCard.setLayout(new BorderLayout());
        listCard.setBorder(new EmptyBorder(20, 22, 16, 22));

        listTitle = new JLabel("Locations en cours");
        listTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
        listTitle.setForeground(Theme.TEXT_PRIMARY);
        listTitle.setBorder(new EmptyBorder(0,0,12,0));

        JPanel tableWrap = new JPanel(new BorderLayout());
        tableWrap.setOpaque(false);
        tableWrap.add(table.getTableHeader(), BorderLayout.NORTH);
        tableWrap.add(table.inScrollPane(), BorderLayout.CENTER);

        listCard.add(listTitle, BorderLayout.NORTH);
        listCard.add(tableWrap, BorderLayout.CENTER);
        return listCard;
    }

    // ════════════════════════════════════════════════════════════
    //  Vue lecture seule — rôle CLIENT
    // ════════════════════════════════════════════════════════════

    private JPanel buildReadOnlyList() {
        JPanel view = new JPanel(new BorderLayout());
        view.setOpaque(false);

        JPanel badgeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        badgeRow.setOpaque(false);
        badgeRow.setBorder(new EmptyBorder(0,0,12,0));
        badgeRow.add(Theme.badge("👁  Mode lecture seule", Theme.BADGE_PURPLE_BG, Theme.BADGE_PURPLE_FG));
        view.add(badgeRow, BorderLayout.NORTH);

        JPanel tableCard = Theme.card();
        tableCard.setLayout(new BorderLayout());
        tableCard.add(table.getTableHeader(), BorderLayout.NORTH);
        tableCard.add(table.inScrollPane(), BorderLayout.CENTER);
        view.add(tableCard, BorderLayout.CENTER);
        return view;
    }

    // ════════════════════════════════════════════════════════════

    private void styleCombo(JComboBox<?> cb) {
        cb.setBackground(Theme.BG_INPUT);
        cb.setForeground(Theme.TEXT_PRIMARY);
        cb.setFont(Theme.FONT_BODY);
        cb.setBorder(BorderFactory.createLineBorder(Theme.BORDER_INPUT, 1, true));
    }

    private void loadData() {
        model.setRowCount(0);
        for (Location l : locDAO.findAll())
            model.addRow(new Object[]{
                l.getNumAbonne(), l.getNomAbonne(), l.getNumCassette(),
                l.getTitreCassette(), l.getCategorie(), l.getDateLocation().format(fmt)
            });
        if (Session.isEmploye()) { refreshCombosLouer(); refreshCombosRetour(); }
    }
}
