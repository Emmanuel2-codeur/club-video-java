package clubvideo.ui;

import clubvideo.dao.CategorieDAO;
import clubvideo.dao.ConfigDAO;
import clubvideo.dao.UtilisateurDAO;
import clubvideo.model.Categorie;
import clubvideo.util.Session;
import clubvideo.util.StyledTable;
import clubvideo.util.Theme;
import clubvideo.util.UI;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Panneau Administration — visible seulement par ADMIN.
 * Reproduit l'esprit du cadre 9 (Gestion des catégories) de la maquette,
 * complété par deux onglets : Utilisateurs et Paramètres système.
 */
public class AdminPanel extends JPanel {

    private final CategorieDAO   catDAO  = new CategorieDAO();
    private final UtilisateurDAO userDAO = new UtilisateurDAO();
    private final ConfigDAO      cfgDAO  = new ConfigDAO();

    // ── Table catégories ──────────────────────────────────────
    private final String[] COLS_CAT = {"ID","Libellé catégorie",""};
    private final DefaultTableModel catModel = new DefaultTableModel(COLS_CAT, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final StyledTable catTable = new StyledTable(catModel);

    // ── Table utilisateurs ────────────────────────────────────
    private final String[] COLS_USER = {"ID","Login","Rôle"};
    private final DefaultTableModel userModel = new DefaultTableModel(COLS_USER, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final StyledTable userTable = new StyledTable(userModel);

    private JSpinner spinLimite;
    private JLabel   lblLimiteActuelle;

    private final CardLayout tabCards = new CardLayout();
    private final JPanel     tabPanel = new JPanel(tabCards);
    private JButton tabCat, tabUsers, tabCfg;

    public AdminPanel() {
        super(new BorderLayout());
        setOpaque(false);
        buildUI();
        loadCategories();
        loadUsers();
        loadConfig();
        hideIdColumn();
    }

    private void hideIdColumn() {
        javax.swing.table.TableColumn col = catTable.getColumnModel().getColumn(COLS_CAT.length - 1);
        col.setMinWidth(0); col.setMaxWidth(0); col.setPreferredWidth(0);
    }

    private void buildUI() {
        JPanel header = UI.pageHeader("⚙", "Administration", "Accès réservé : Gestionnaire");
        add(header, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(0, 28, 28, 28));

        JPanel tabs = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        tabs.setOpaque(false);
        tabs.setBorder(new EmptyBorder(0,0,16,0));
        tabCat   = segBtn("🏷  Catégories");
        tabUsers = segBtn("👥  Utilisateurs");
        tabCfg   = segBtn("⚙  Paramètres");
        tabCat.addActionListener(e -> showTab("CAT"));
        tabUsers.addActionListener(e -> showTab("USR"));
        tabCfg.addActionListener(e -> showTab("CFG"));
        tabs.add(tabCat); tabs.add(tabUsers); tabs.add(tabCfg);
        body.add(tabs, BorderLayout.NORTH);

        tabPanel.setOpaque(false);
        tabPanel.add(buildCategoriesTab(), "CAT");
        tabPanel.add(buildUsersTab(), "USR");
        tabPanel.add(buildConfigTab(), "CFG");
        body.add(tabPanel, BorderLayout.CENTER);

        add(body, BorderLayout.CENTER);
        showTab("CAT");
    }

    private JButton segBtn(String text) {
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

    private void showTab(String which) {
        tabCards.show(tabPanel, which);
        setActive(tabCat, "CAT".equals(which));
        setActive(tabUsers, "USR".equals(which));
        setActive(tabCfg, "CFG".equals(which));
    }

    private void setActive(JButton b, boolean active) {
        b.putClientProperty("active", active);
        b.setForeground(active ? Color.WHITE : Theme.TEXT_PRIMARY);
        b.repaint();
    }

    // ════════════════════════════════════════════════════════════
    //  ONGLET CATÉGORIES — cadre 9
    // ════════════════════════════════════════════════════════════

    private JPanel buildCategoriesTab() {
        JPanel view = new JPanel(new BorderLayout());
        view.setOpaque(false);

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        topRow.setBorder(new EmptyBorder(0,0,12,0));
        JLabel sub = new JLabel("Catégories / Liste");
        sub.setFont(Theme.FONT_SMALL); sub.setForeground(Theme.TEXT_MUTED);
        topRow.add(sub, BorderLayout.WEST);
        JButton btnAjout = Theme.primaryButton("+  Ajouter", Theme.ACCENT);
        btnAjout.addActionListener(e -> ajouterCategorie());
        JPanel r = new JPanel(new FlowLayout(FlowLayout.RIGHT,0,0)); r.setOpaque(false); r.add(btnAjout);
        topRow.add(r, BorderLayout.EAST);
        view.add(topRow, BorderLayout.NORTH);

        JPanel tableCard = Theme.card();
        tableCard.setLayout(new BorderLayout());
        tableCard.add(catTable.getTableHeader(), BorderLayout.NORTH);
        tableCard.add(catTable.inScrollPane(), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.setBorder(new EmptyBorder(10, 14, 10, 14));
        JButton btnSuppr = Theme.secondaryButton("🗑  Supprimer");
        btnSuppr.addActionListener(e -> supprimerCategorie());
        actions.add(btnSuppr);
        tableCard.add(actions, BorderLayout.SOUTH);

        view.add(tableCard, BorderLayout.CENTER);
        return view;
    }

    private void loadCategories() {
        catModel.setRowCount(0);
        for (Categorie c : catDAO.findAll())
            catModel.addRow(new Object[]{ String.format("CAT%02d", c.getIdCategorie()), c.getLibelle(), c.getIdCategorie() });
    }

    private void ajouterCategorie() {
        JTextField tf = Theme.styledField(20);
        JPanel form = new JPanel(new BorderLayout(0,6));
        form.setBackground(Theme.BG_CARD);
        form.setBorder(new EmptyBorder(12,4,4,4));
        JLabel lbl = new JLabel("Libellé de la catégorie *");
        lbl.setFont(Theme.FONT_BODY); lbl.setForeground(Theme.TEXT_SECONDARY);
        form.add(lbl, BorderLayout.NORTH);
        form.add(tf, BorderLayout.CENTER);

        int res = JOptionPane.showConfirmDialog(this, form, "Nouvelle catégorie", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;
        String libelle = tf.getText().trim();
        if (libelle.isEmpty()) return;
        if (catDAO.insert(libelle)) loadCategories();
        else JOptionPane.showMessageDialog(this, "Erreur lors de l'ajout.", "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    private void supprimerCategorie() {
        int row = catTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Sélectionnez une catégorie."); return; }
        int id = (int) catModel.getValueAt(row, COLS_CAT.length - 1);
        String libelle = (String) catModel.getValueAt(row, 1);
        int ok = JOptionPane.showConfirmDialog(this, "Supprimer la catégorie « " + libelle + " » ?", "Confirmation", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            if (catDAO.delete(id)) loadCategories();
            else JOptionPane.showMessageDialog(this, "Suppression impossible (cassettes liées ?).", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ════════════════════════════════════════════════════════════
    //  ONGLET UTILISATEURS
    // ════════════════════════════════════════════════════════════

    private JPanel buildUsersTab() {
        JPanel view = new JPanel(new BorderLayout());
        view.setOpaque(false);

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        topRow.setBorder(new EmptyBorder(0,0,12,0));
        JLabel sub = new JLabel("Utilisateurs du système");
        sub.setFont(Theme.FONT_SMALL); sub.setForeground(Theme.TEXT_MUTED);
        topRow.add(sub, BorderLayout.WEST);
        JButton btnAjout = Theme.primaryButton("+  Ajouter", Theme.ACCENT);
        btnAjout.addActionListener(e -> ajouterUtilisateur());
        JPanel r = new JPanel(new FlowLayout(FlowLayout.RIGHT,0,0)); r.setOpaque(false); r.add(btnAjout);
        topRow.add(r, BorderLayout.EAST);
        view.add(topRow, BorderLayout.NORTH);

        JPanel tableCard = Theme.card();
        tableCard.setLayout(new BorderLayout());
        tableCard.add(userTable.getTableHeader(), BorderLayout.NORTH);
        tableCard.add(userTable.inScrollPane(), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.setBorder(new EmptyBorder(10, 14, 10, 14));
        JButton btnSuppr = Theme.secondaryButton("🗑  Supprimer");
        btnSuppr.addActionListener(e -> supprimerUtilisateur());
        actions.add(btnSuppr);
        tableCard.add(actions, BorderLayout.SOUTH);

        view.add(tableCard, BorderLayout.CENTER);
        return view;
    }

    private void loadUsers() {
        userModel.setRowCount(0);
        for (String[] u : userDAO.findAll()) userModel.addRow(u);
    }

    private void ajouterUtilisateur() {
        JTextField    tfLogin = Theme.styledField(18);
        JPasswordField tfPass = Theme.styledPassword(18);
        JComboBox<String> cbRole = new JComboBox<>(new String[]{"CLIENT","EMPLOYE","ADMIN"});
        cbRole.setBackground(Theme.BG_INPUT); cbRole.setForeground(Theme.TEXT_PRIMARY); cbRole.setFont(Theme.FONT_BODY);

        UI.FormCard form = new UI.FormCard("");
        form.addField(UI.labeledField("Login *", tfLogin));
        form.addField(UI.labeledField("Mot de passe *", tfPass));
        form.addField(UI.labeledField("Rôle *", cbRole));

        int res = JOptionPane.showConfirmDialog(this, form, "Créer un utilisateur", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        String login = tfLogin.getText().trim();
        String pass  = new String(tfPass.getPassword());
        String role  = (String) cbRole.getSelectedItem();

        if (login.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tous les champs sont obligatoires.", "Erreur", JOptionPane.ERROR_MESSAGE); return;
        }
        if (userDAO.creerUtilisateur(login, pass, role)) {
            JOptionPane.showMessageDialog(this, "✅ Utilisateur '" + login + "' créé avec le rôle " + role, "Succès", JOptionPane.INFORMATION_MESSAGE);
            loadUsers();
        } else {
            JOptionPane.showMessageDialog(this, "Login déjà utilisé.", "Erreur", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void supprimerUtilisateur() {
        int row = userTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Sélectionnez un utilisateur."); return; }
        int    id    = Integer.parseInt(userModel.getValueAt(row,0).toString());
        String login = userModel.getValueAt(row,1).toString();

        if (login.equals(Session.getLogin())) {
            JOptionPane.showMessageDialog(this, "Vous ne pouvez pas supprimer votre propre compte.", "Interdit", JOptionPane.WARNING_MESSAGE); return;
        }
        int ok = JOptionPane.showConfirmDialog(this, "Supprimer l'utilisateur '" + login + "' ?", "Confirmation", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            if (userDAO.supprimer(id)) loadUsers();
            else JOptionPane.showMessageDialog(this, "Suppression échouée.", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ════════════════════════════════════════════════════════════
    //  ONGLET PARAMÈTRES
    // ════════════════════════════════════════════════════════════

    private JPanel buildConfigTab() {
        JPanel view = new JPanel();
        view.setLayout(new BoxLayout(view, BoxLayout.Y_AXIS));
        view.setOpaque(false);

        UI.FormCard cardLimite = new UI.FormCard("📼  Limite de location");
        lblLimiteActuelle = new JLabel("Valeur actuelle : ...");
        lblLimiteActuelle.setFont(Theme.FONT_BODY); lblLimiteActuelle.setForeground(Theme.ACCENT_ORANGE);
        lblLimiteActuelle.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblLimiteActuelle.setBorder(new EmptyBorder(0,0,10,0));
        cardLimite.addField(lblLimiteActuelle);

        SpinnerNumberModel spinModel = new SpinnerNumberModel(3, 1, 10, 1);
        spinLimite = new JSpinner(spinModel);
        spinLimite.setFont(Theme.FONT_BODY);
        spinLimite.setMaximumSize(new Dimension(100,36));
        spinLimite.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnSaveLimite = Theme.primaryButton("Enregistrer", Theme.ACCENT);
        btnSaveLimite.addActionListener(e -> saveLimite());

        JPanel spinRow = new JPanel(new FlowLayout(FlowLayout.LEFT,10,0));
        spinRow.setOpaque(false); spinRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        spinRow.add(spinLimite);
        spinRow.add(btnSaveLimite);
        cardLimite.addField(spinRow);
        view.add(cardLimite);

        view.add(Box.createVerticalStrut(16));

        UI.FormCard cardRoles = new UI.FormCard("🔐  Règles d'accès par rôle");
        String[][] rules = {
            {"👑 ADMIN",    "Accès complet : CRUD cassettes, abonnés, locations, gestion des utilisateurs et paramètres"},
            {"🛠 EMPLOYÉ",  "Ajoute / modifie cassettes, abonnés, locations — ne peut pas supprimer ni accéder aux paramètres"},
            {"👤 CLIENT",   "Consulte le catalogue de cassettes et les locations en cours — lecture seule"},
        };
        for (String[] rule : rules) {
            JPanel row = new JPanel();
            row.setLayout(new BoxLayout(row, BoxLayout.Y_AXIS));
            row.setOpaque(false); row.setAlignmentX(Component.LEFT_ALIGNMENT);
            row.setBorder(new EmptyBorder(0,0,10,0));
            JLabel role = new JLabel(rule[0]);
            role.setFont(new Font("SansSerif",Font.BOLD,13));
            role.setAlignmentX(Component.LEFT_ALIGNMENT);
            Color c = rule[0].contains("ADMIN") ? Theme.ACCENT
                    : rule[0].contains("EMPLOYÉ") ? Theme.ACCENT_GREEN : Theme.ACCENT_PURPLE;
            role.setForeground(c);
            JLabel desc = new JLabel("<html><body style='width:380px'>" + rule[1] + "</body></html>");
            desc.setFont(Theme.FONT_SMALL); desc.setForeground(Theme.TEXT_SECONDARY);
            desc.setAlignmentX(Component.LEFT_ALIGNMENT);
            row.add(role); row.add(desc);
            cardRoles.addField(row);
        }
        view.add(cardRoles);

        JScrollPane sp = new JScrollPane(view);
        sp.setBorder(null); sp.getViewport().setOpaque(false); sp.setOpaque(false);
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(sp);
        return wrap;
    }

    private void loadConfig() {
        int limite = cfgDAO.getLimiteLocation();
        lblLimiteActuelle.setText("Valeur actuelle : " + limite + " cassette(s) max par abonné");
        spinLimite.setValue(limite);
    }

    private void saveLimite() {
        int nouvelle = (Integer) spinLimite.getValue();
        if (cfgDAO.setLimiteLocation(nouvelle)) {
            lblLimiteActuelle.setText("Valeur actuelle : " + nouvelle + " cassette(s) max par abonné");
            JOptionPane.showMessageDialog(this,
                "✅ Limite mise à jour : " + nouvelle + " cassette(s) max par abonné.",
                "Paramètre enregistré", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Erreur lors de la sauvegarde.", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
}
