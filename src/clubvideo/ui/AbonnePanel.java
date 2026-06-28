package clubvideo.ui;

import clubvideo.dao.AbonneDAO;
import clubvideo.model.Abonne;
import clubvideo.util.Session;
import clubvideo.util.StyledTable;
import clubvideo.util.Theme;
import clubvideo.util.UI;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Gestion des abonnés — reproduit les cadres 5 (liste) et 6 (formulaire intégré)
 * de la maquette. Avatar avec initiales, formulaire intégré (pas de popup).
 */
public class AbonnePanel extends JPanel {

    private final AbonneDAO dao = new AbonneDAO();
    private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final String[] COLS = {"N°","Nom","Adresse","Date abonnement","Nb location",""};
    private final DefaultTableModel model = new DefaultTableModel(COLS, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final StyledTable table    = new StyledTable(model);
    private final JTextField  tfSearch = Theme.styledField(20);
    private JLabel count;

    private final CardLayout innerCards = new CardLayout();
    private final JPanel     innerPanel = new JPanel(innerCards);
    private final JLabel     formTitleLabel = new JLabel();

    private JTextField tfNom, tfAdresse, tfDateAbo, tfDateEnt;
    private Abonne edition;

    public AbonnePanel() {
        super(new BorderLayout());
        setOpaque(false);
        buildUI();
        loadData();
        hideLastColumn();
    }

    private void hideLastColumn() {
        javax.swing.table.TableColumn col = table.getColumnModel().getColumn(COLS.length - 1);
        col.setMinWidth(0); col.setMaxWidth(0); col.setPreferredWidth(0);
    }

    private void buildUI() {
        innerPanel.setOpaque(false);
        innerPanel.add(buildListView(), "LISTE");
        innerPanel.add(buildFormView(), "FORM");
        add(innerPanel, BorderLayout.CENTER);
        innerCards.show(innerPanel, "LISTE");
    }

    // ════════════════════════════════════════════════════════════
    //  VUE LISTE — cadre 5
    // ════════════════════════════════════════════════════════════

    private JPanel buildListView() {
        JPanel view = new JPanel(new BorderLayout());
        view.setOpaque(false);

        JPanel header = UI.pageHeader("👥", "Liste des abonnés", "Abonnés / Liste");
        count = new JLabel("0 abonnés");
        count.setFont(Theme.FONT_BODY); count.setForeground(Theme.TEXT_MUTED);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        JButton btnAjout = Theme.primaryButton("+  Ajouter", Theme.ACCENT);
        btnAjout.addActionListener(e -> openForm(null));
        right.add(btnAjout);
        header.add(right, BorderLayout.EAST);
        view.add(header, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(0, 28, 28, 28));

        JPanel searchRow = new JPanel(new BorderLayout());
        searchRow.setOpaque(false);
        searchRow.setBorder(new EmptyBorder(0,0,12,0));
        searchRow.add(UI.searchBox(tfSearch, 260), BorderLayout.WEST);
        searchRow.add(count, BorderLayout.EAST);
        body.add(searchRow, BorderLayout.NORTH);

        JPanel tableCard = Theme.card();
        tableCard.setLayout(new BorderLayout());
        tableCard.add(table.getTableHeader(), BorderLayout.NORTH);
        tableCard.add(table.inScrollPane(), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.setBorder(new EmptyBorder(10, 14, 10, 14));
        JButton btnModif = Theme.secondaryButton("✏  Modifier");
        btnModif.addActionListener(e -> { Abonne a = getSelected(); if (a != null) openForm(a); });
        actions.add(btnModif);
        if (Session.isAdmin()) {
            JButton btnSuppr = Theme.secondaryButton("🗑  Supprimer");
            btnSuppr.addActionListener(e -> deleteSelected());
            actions.add(btnSuppr);
        }
        tableCard.add(actions, BorderLayout.SOUTH);

        body.add(tableCard, BorderLayout.CENTER);
        view.add(body, BorderLayout.CENTER);

        tfSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { search(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { search(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { search(); }
        });

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    Abonne a = getSelected();
                    if (a != null) openForm(a);
                }
            }
        });

        return view;
    }

    private void loadData() {
        model.setRowCount(0);
        for (Abonne a : dao.findAll()) addRow(a);
        if (count != null) count.setText(model.getRowCount() + " abonné(s)");
    }

    private void search() {
        String q = tfSearch.getText().trim().toLowerCase();
        model.setRowCount(0);
        for (Abonne a : dao.findAll())
            if (q.isEmpty() || a.getNomAbonne().toLowerCase().contains(q)) addRow(a);
        count.setText(model.getRowCount() + " abonné(s)");
    }

    private void addRow(Abonne a) {
        model.addRow(new Object[]{
            String.format("AB%03d", a.getNumAbonne()), a.getNomAbonne(),
            a.getAdresseAbonne() != null ? a.getAdresseAbonne() : "—",
            a.getDateAbonnement().format(fmt),
            a.getNombreLocation(),
            a.getNumAbonne()
        });
    }

    private Abonne getSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Sélectionnez un abonné."); return null; }
        int id = (int) model.getValueAt(row, COLS.length - 1);
        return dao.findById(id);
    }

    private void deleteSelected() {
        if (!Session.isAdmin()) {
            JOptionPane.showMessageDialog(this, "Action réservée à l'administrateur.", "Accès refusé", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Abonne a = getSelected(); if (a == null) return;
        int ok = JOptionPane.showConfirmDialog(this,
            "Supprimer l'abonné « " + a.getNomAbonne() + " » ?", "Confirmation", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            if (dao.delete(a.getNumAbonne())) loadData();
            else JOptionPane.showMessageDialog(this, "Suppression impossible (locations actives ?).", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ════════════════════════════════════════════════════════════
    //  VUE FORMULAIRE INTÉGRÉ — cadre 6
    // ════════════════════════════════════════════════════════════

    private JPanel buildFormView() {
        JPanel view = new JPanel(new BorderLayout());
        view.setOpaque(false);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(24, 28, 16, 28));
        formTitleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        formTitleLabel.setForeground(Theme.TEXT_PRIMARY);
        formTitleLabel.setText("👥  Ajouter un abonné");
        header.add(formTitleLabel, BorderLayout.WEST);
        view.add(header, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(0, 28, 28, 28));

        UI.FormCard form = new UI.FormCard("Informations de l'abonné");

        // Avatar placeholder (esprit cadre 6 : zone photo)
        JPanel avatarRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        avatarRow.setOpaque(false);
        avatarRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        avatarRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        avatarRow.add(UI.avatarCircle("?", 56, Theme.ACCENT_PURPLE));
        form.addField(avatarRow);

        tfNom     = Theme.styledField(22);
        tfAdresse = Theme.styledField(22);
        tfDateAbo = Theme.styledField(14);
        tfDateEnt = Theme.styledField(14);

        form.addField(UI.labeledField("Nom complet *", tfNom));
        form.addField(UI.labeledField("Adresse", tfAdresse));
        form.addRow(UI.labeledField("Date abonnement * (AAAA-MM-JJ)", tfDateAbo),
                    UI.labeledField("Date entrée * (AAAA-MM-JJ)", tfDateEnt));

        JButton btnAnnuler  = Theme.secondaryButton("Annuler");
        JButton btnEnregist = Theme.primaryButton("Enregistrer", Theme.ACCENT);
        btnAnnuler.addActionListener(e -> innerCards.show(innerPanel, "LISTE"));
        btnEnregist.addActionListener(e -> saveForm());
        form.addActions(btnAnnuler, btnEnregist);

        body.add(form, BorderLayout.NORTH);
        view.add(body, BorderLayout.CENTER);
        return view;
    }

    private void openForm(Abonne existing) {
        edition = existing;
        formTitleLabel.setText("👥  " + (existing == null ? "Ajouter un abonné" : "Modifier l'abonné"));

        if (existing != null) {
            tfNom.setText(existing.getNomAbonne());
            tfAdresse.setText(existing.getAdresseAbonne() != null ? existing.getAdresseAbonne() : "");
            tfDateAbo.setText(existing.getDateAbonnement().toString());
            tfDateEnt.setText(existing.getDateEntree().toString());
        } else {
            tfNom.setText(""); tfAdresse.setText("");
            tfDateAbo.setText(LocalDate.now().toString());
            tfDateEnt.setText(LocalDate.now().toString());
        }
        innerCards.show(innerPanel, "FORM");
    }

    private void saveForm() {
        try {
            Abonne a = edition != null ? edition : new Abonne();
            a.setNomAbonne(tfNom.getText().trim());
            a.setAdresseAbonne(tfAdresse.getText().trim());
            a.setDateAbonnement(LocalDate.parse(tfDateAbo.getText().trim()));
            a.setDateEntree(LocalDate.parse(tfDateEnt.getText().trim()));
            if (edition == null) a.setNombreLocation(0);
            boolean ok = edition == null ? dao.insert(a) : dao.update(a);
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
