package clubvideo.ui;

import clubvideo.dao.CassetteDAO;
import clubvideo.dao.CategorieDAO;
import clubvideo.model.Cassette;
import clubvideo.model.Categorie;
import clubvideo.util.Session;
import clubvideo.util.StyledTable;
import clubvideo.util.Theme;
import clubvideo.util.UI;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Gestion des cassettes — reproduit les cadres 3 (liste) et 4 (formulaire intégré)
 * de la maquette. CardLayout interne pour basculer Liste ↔ Formulaire sans popup.
 */
public class CassettePanel extends JPanel {

    private final CassetteDAO  dao    = new CassetteDAO();
    private final CategorieDAO catDAO = new CategorieDAO();
    private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final String[] COLS = {"N°","Titre","Auteur","Catégorie","Durée","Prix","Date achat","État",""};
    private final DefaultTableModel model = new DefaultTableModel(COLS, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final StyledTable table    = new StyledTable(model);
    private final JTextField  tfSearch = Theme.styledField(20);
    private JLabel count;

    private final CardLayout innerCards = new CardLayout();
    private final JPanel     innerPanel = new JPanel(innerCards);
    private final JLabel     formTitleLabel = new JLabel();

    // Champs du formulaire (réutilisés ajout/modif)
    private JTextField tfTitre, tfAuteur, tfDuree, tfPrix, tfDate;
    private JComboBox<Categorie> cbCat;
    private Cassette edition; // null = ajout, sinon modification
    private java.util.Set<Integer> loueeIds = java.util.Collections.emptySet();

    public CassettePanel() {
        super(new BorderLayout());
        setOpaque(false);
        buildUI();
        loadData();
        hideLastColumn();
    }

    private void hideLastColumn() {
        javax.swing.table.TableColumn idCol = table.getColumnModel().getColumn(COLS.length - 1);
        idCol.setMinWidth(0); idCol.setMaxWidth(0); idCol.setPreferredWidth(0);

        int etatIdx = java.util.Arrays.asList(COLS).indexOf("État");
        table.getColumnModel().getColumn(etatIdx).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                JLabel badge;
                boolean dispo = "Disponible".equals(v);
                badge = Theme.badge(String.valueOf(v),
                    dispo ? Theme.BADGE_GREEN_BG : Theme.BADGE_RED_BG,
                    dispo ? Theme.BADGE_GREEN_FG : Theme.BADGE_RED_FG);
                JPanel wrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
                wrap.setOpaque(sel);
                if (sel) wrap.setBackground(Theme.ROW_SELECTED);
                wrap.add(badge);
                return wrap;
            }
        });
    }

    private void buildUI() {
        innerPanel.setOpaque(false);
        innerPanel.add(buildListView(), "LISTE");
        innerPanel.add(buildFormView(), "FORM");
        add(innerPanel, BorderLayout.CENTER);
        innerCards.show(innerPanel, "LISTE");
    }

    // ════════════════════════════════════════════════════════════
    //  VUE LISTE — cadre 3
    // ════════════════════════════════════════════════════════════

    private JPanel buildListView() {
        JPanel view = new JPanel(new BorderLayout());
        view.setOpaque(false);

        JPanel header = UI.pageHeader("📼", "Liste des cassettes", "Cassettes / Liste");

        count = new JLabel("0 cassettes");
        count.setFont(Theme.FONT_BODY);
        count.setForeground(Theme.TEXT_MUTED);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        if (Session.isEmploye()) {
            JButton btnAjout = Theme.primaryButton("+  Ajouter", Theme.ACCENT);
            btnAjout.addActionListener(e -> openForm(null));
            right.add(btnAjout);
        }
        header.add(right, BorderLayout.EAST);
        view.add(header, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(0, 28, 28, 28));

        // Toolbar recherche
        JPanel searchRow = new JPanel(new BorderLayout());
        searchRow.setOpaque(false);
        searchRow.setBorder(new EmptyBorder(0,0,12,0));
        JPanel search = UI.searchBox(tfSearch, 260);
        searchRow.add(search, BorderLayout.WEST);
        searchRow.add(count, BorderLayout.EAST);
        body.add(searchRow, BorderLayout.NORTH);

        // Table dans une card
        JPanel tableCard = Theme.card();
        tableCard.setLayout(new BorderLayout());
        JScrollPane sp = table.inScrollPane();
        tableCard.add(table.getTableHeader(), BorderLayout.NORTH);
        tableCard.add(sp, BorderLayout.CENTER);

        // Barre d'actions sous la table (équivalent des icônes œil/crayon/poubelle de la maquette)
        if (Session.isEmploye()) {
            JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            actions.setOpaque(false);
            actions.setBorder(new EmptyBorder(10, 14, 10, 14));
            JButton btnModif = Theme.secondaryButton("✏  Modifier");
            btnModif.addActionListener(e -> { Cassette c = getSelected(); if (c != null) openForm(c); });
            actions.add(btnModif);
            if (Session.isAdmin()) {
                JButton btnSuppr = Theme.secondaryButton("🗑  Supprimer");
                btnSuppr.addActionListener(e -> deleteSelected());
                actions.add(btnSuppr);
            }
            tableCard.add(actions, BorderLayout.SOUTH);
        }

        body.add(tableCard, BorderLayout.CENTER);

        view.add(body, BorderLayout.CENTER);

        tfSearch.addActionListener(e -> search());
        tfSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { search(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { search(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { search(); }
        });

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && Session.isEmploye()) {
                    Cassette c = getSelected();
                    if (c != null) openForm(c);
                }
            }
        });

        return view;
    }

    private void loadData() {
        loueeIds = dao.findLoueeIds();
        model.setRowCount(0);
        for (Cassette c : dao.findAll()) addRow(c);
        if (count != null) count.setText(model.getRowCount() + " cassette(s)");
    }

    private void search() {
        loueeIds = dao.findLoueeIds();
        String q = tfSearch.getText().trim().toLowerCase();
        model.setRowCount(0);
        for (Cassette c : dao.findAll())
            if (q.isEmpty() || c.getTitre().toLowerCase().contains(q) ||
                (c.getAuteur() != null && c.getAuteur().toLowerCase().contains(q)))
                addRow(c);
        count.setText(model.getRowCount() + " cassette(s)");
    }

    private void addRow(Cassette c) {
        boolean louee = loueeIds.contains(c.getNumCassette());
        model.addRow(new Object[]{
            String.format("CAS%03d", c.getNumCassette()), c.getTitre(),
            c.getAuteur() != null ? c.getAuteur() : "—",
            c.getLibelleCategorie(),
            c.getDuree() + " min", c.getPrix() + " FCFA",
            c.getDateAchat().format(fmt),
            louee ? "Louée" : "Disponible",
            c.getNumCassette() // colonne cachée pour retrouver l'id réel
        });
    }

    private Cassette getSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Sélectionnez une cassette."); return null; }
        int id = (int) model.getValueAt(row, COLS.length - 1);
        return dao.findById(id);
    }

    private void deleteSelected() {
        if (!Session.isAdmin()) {
            JOptionPane.showMessageDialog(this, "Action réservée à l'administrateur.", "Accès refusé", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Cassette c = getSelected(); if (c == null) return;
        int ok = JOptionPane.showConfirmDialog(this,
            "Supprimer « " + c.getTitre() + " » ?", "Confirmation", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            if (dao.delete(c.getNumCassette())) loadData();
            else JOptionPane.showMessageDialog(this, "Suppression impossible (location en cours ?).", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ════════════════════════════════════════════════════════════
    //  VUE FORMULAIRE INTÉGRÉ — cadre 4
    // ════════════════════════════════════════════════════════════

    private JPanel buildFormView() {
        JPanel view = new JPanel(new BorderLayout());
        view.setOpaque(false);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(24, 28, 16, 28));
        formTitleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        formTitleLabel.setForeground(Theme.TEXT_PRIMARY);
        formTitleLabel.setText("📼  Ajouter une cassette");
        header.add(formTitleLabel, BorderLayout.WEST);
        view.add(header, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(0, 28, 28, 28));

        UI.FormCard form = new UI.FormCard("Détails de la cassette");
        tfTitre  = Theme.styledField(22);
        tfAuteur = Theme.styledField(22);
        tfDuree  = Theme.styledField(8);
        tfPrix   = Theme.styledField(12);
        tfDate   = Theme.styledField(14);
        cbCat    = new JComboBox<>();
        cbCat.setBackground(Theme.BG_INPUT);
        cbCat.setForeground(Theme.TEXT_PRIMARY);
        cbCat.setFont(Theme.FONT_BODY);
        cbCat.setBorder(BorderFactory.createLineBorder(Theme.BORDER_INPUT, 1, true));

        form.addField(UI.labeledField("Titre *", tfTitre));
        form.addRow(UI.labeledField("Auteur / Réalisateur", tfAuteur), UI.labeledField("Catégorie *", cbCat));
        form.addRow(UI.labeledField("Durée (min) *", tfDuree), UI.labeledField("Prix (FCFA) *", tfPrix));
        form.addField(UI.labeledField("Date d'achat * (AAAA-MM-JJ)", tfDate));

        JButton btnAnnuler  = Theme.secondaryButton("Annuler");
        JButton btnEnregist = Theme.primaryButton("Enregistrer", Theme.ACCENT);
        btnAnnuler.addActionListener(e -> innerCards.show(innerPanel, "LISTE"));
        btnEnregist.addActionListener(e -> saveForm());
        form.addActions(btnAnnuler, btnEnregist);

        body.add(form, BorderLayout.NORTH);
        view.add(body, BorderLayout.CENTER);

        return view;
    }

    private void openForm(Cassette existing) {
        if (!Session.isEmploye()) {
            JOptionPane.showMessageDialog(this, "Accès en lecture seule.", "Accès refusé", JOptionPane.WARNING_MESSAGE);
            return;
        }
        List<Categorie> cats = catDAO.findAll();
        if (cats.isEmpty()) { JOptionPane.showMessageDialog(this, "Aucune catégorie en base. Créez-en une d'abord."); return; }
        cbCat.removeAllItems();
        for (Categorie c : cats) cbCat.addItem(c);

        edition = existing;
        formTitleLabel.setText("📼  " + (existing == null ? "Ajouter une cassette" : "Modifier la cassette"));

        if (existing != null) {
            tfTitre.setText(existing.getTitre());
            tfAuteur.setText(existing.getAuteur() != null ? existing.getAuteur() : "");
            tfDuree.setText(String.valueOf(existing.getDuree()));
            tfPrix.setText(existing.getPrix().toPlainString());
            tfDate.setText(existing.getDateAchat().toString());
            for (int i = 0; i < cats.size(); i++)
                if (cats.get(i).getIdCategorie() == existing.getIdCategorie()) { cbCat.setSelectedIndex(i); break; }
        } else {
            tfTitre.setText(""); tfAuteur.setText(""); tfDuree.setText(""); tfPrix.setText("");
            tfDate.setText(LocalDate.now().toString());
        }
        innerCards.show(innerPanel, "FORM");
    }

    private void saveForm() {
        try {
            Cassette c = edition != null ? edition : new Cassette();
            c.setTitre(tfTitre.getText().trim());
            c.setAuteur(tfAuteur.getText().trim());
            c.setDuree(Integer.parseInt(tfDuree.getText().trim()));
            c.setPrix(new BigDecimal(tfPrix.getText().trim()));
            c.setDateAchat(LocalDate.parse(tfDate.getText().trim()));
            c.setIdCategorie(((Categorie) cbCat.getSelectedItem()).getIdCategorie());
            boolean ok = edition == null ? dao.insert(c) : dao.update(c);
            if (ok) {
                loadData();
                innerCards.show(innerPanel, "LISTE");
            } else {
                JOptionPane.showMessageDialog(this, "Opération échouée.", "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Données invalides : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
}
