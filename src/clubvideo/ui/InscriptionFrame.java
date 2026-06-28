package clubvideo.ui;

import clubvideo.dao.UtilisateurDAO;
import clubvideo.util.Theme;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

/**
 * InscriptionFrame — thème clair assorti à LoginFrame.
 * Topbar blanche avec logo + lien retour, carte blanche centrée,
 * champs Nom/Prénom côte à côte, Email, Identifiant, Mots de passe, Rôle.
 */
public class InscriptionFrame extends JFrame {

    private final JTextField     tfNom      = Theme.styledField(18);
    private final JTextField     tfPrenom   = Theme.styledField(18);
    private final JTextField     tfEmail    = Theme.styledField(18);
    private final JTextField     tfLogin    = Theme.styledField(18);
    private final JPasswordField tfPass     = Theme.styledPassword(18);
    private final JPasswordField tfConfirm  = Theme.styledPassword(18);
    private final JComboBox<String> cbRole  = new JComboBox<>(new String[]{"CLIENT", "EMPLOYE", "ADMIN"});
    private final JLabel         lblErreur  = new JLabel(" ");
    private final UtilisateurDAO dao        = new UtilisateurDAO();
    private final JFrame         loginFrame;

    public InscriptionFrame(JFrame loginFrame) {
        super("Club Vidéo - Inscription");
        this.loginFrame = loginFrame;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(480, 700);
        setMinimumSize(new Dimension(440, 620));
        setLocationRelativeTo(loginFrame);
        setResizable(false);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG_APP);

        // ── Topbar ──────────────────────────────────────────────
        JPanel topbar = new JPanel(new BorderLayout());
        topbar.setBackground(Color.WHITE);
        topbar.setPreferredSize(new Dimension(0, 56));
        topbar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0,0,1,0,Theme.BORDER_COLOR),
            new EmptyBorder(0, 22, 0, 22)));

        JLabel logoTop = new JLabel("🎬  CLUB VIDÉO");
        logoTop.setFont(new Font("SansSerif", Font.BOLD, 16));
        logoTop.setForeground(Theme.TEXT_PRIMARY);
        topbar.add(logoTop, BorderLayout.WEST);

        JLabel lnkBack = new JLabel("← Connexion");
        lnkBack.setFont(Theme.FONT_BODY);
        lnkBack.setForeground(Theme.ACCENT);
        lnkBack.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        lnkBack.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { dispose(); loginFrame.setVisible(true); }
        });
        topbar.add(lnkBack, BorderLayout.EAST);
        root.add(topbar, BorderLayout.NORTH);

        // ── Corps scrollable ────────────────────────────────────
        JPanel body = new JPanel(new GridBagLayout());
        body.setBackground(Theme.BG_APP);
        body.setBorder(new EmptyBorder(24, 0, 24, 0));

        JPanel card = Theme.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(30, 36, 30, 36));
        card.setPreferredSize(new Dimension(390, 600));

        JLabel titleLbl = new JLabel("Créer un compte");
        titleLbl.setFont(new Font("SansSerif", Font.BOLD, 21));
        titleLbl.setForeground(Theme.TEXT_PRIMARY);
        titleLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(titleLbl);
        card.add(Box.createVerticalStrut(4));

        JLabel subtitleLbl = new JLabel("Rejoignez le Club Vidéo");
        subtitleLbl.setFont(Theme.FONT_SMALL);
        subtitleLbl.setForeground(Theme.TEXT_MUTED);
        subtitleLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(subtitleLbl);
        card.add(Box.createVerticalStrut(22));

        JPanel nomRow = new JPanel(new GridLayout(1, 2, 12, 0));
        nomRow.setOpaque(false); nomRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        nomRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        nomRow.add(labeled("Nom", tfNom));
        nomRow.add(labeled("Prénom", tfPrenom));
        card.add(nomRow);
        card.add(Box.createVerticalStrut(12));

        card.add(labeledFull("Email", tfEmail));
        card.add(Box.createVerticalStrut(12));
        card.add(labeledFull("Identifiant *", tfLogin));
        card.add(Box.createVerticalStrut(12));
        card.add(labeledFull("Mot de passe *", tfPass));
        card.add(Box.createVerticalStrut(12));
        card.add(labeledFull("Confirmer le mot de passe *", tfConfirm));
        card.add(Box.createVerticalStrut(12));

        cbRole.setBackground(Theme.BG_INPUT);
        cbRole.setForeground(Theme.TEXT_PRIMARY);
        cbRole.setFont(Theme.FONT_BODY);
        cbRole.setBorder(BorderFactory.createLineBorder(Theme.BORDER_INPUT, 1, true));
        cbRole.setSelectedItem("EMPLOYE");
        card.add(labeledFull("Rôle", cbRole));
        card.add(Box.createVerticalStrut(20));

        JButton btnCreer = Theme.primaryButton("Créer mon compte", Theme.ACCENT);
        btnCreer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnCreer.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnCreer.addActionListener(e -> creerCompte());
        card.add(btnCreer);

        card.add(Box.createVerticalStrut(8));
        lblErreur.setFont(Theme.FONT_SMALL);
        lblErreur.setForeground(Theme.ACCENT_RED);
        lblErreur.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(lblErreur);

        body.add(card);

        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.BG_APP);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        root.add(scroll, BorderLayout.CENTER);

        setContentPane(root);
    }

    private void creerCompte() {
        String login   = tfLogin.getText().trim();
        String pass    = new String(tfPass.getPassword());
        String confirm = new String(tfConfirm.getPassword());
        String role    = (String) cbRole.getSelectedItem();

        if (login.isEmpty() || pass.isEmpty()) { showErreur("Identifiant et mot de passe sont obligatoires."); return; }
        if (!pass.equals(confirm))             { showErreur("Les mots de passe ne correspondent pas."); return; }
        if (pass.length() < 4)                 { showErreur("Le mot de passe doit faire au moins 4 caractères."); return; }

        boolean ok = "CLIENT".equals(role)
            ? dao.inscrire(login, pass)
            : dao.creerUtilisateur(login, pass, role);

        if (ok) {
            lblErreur.setForeground(Theme.ACCENT_GREEN);
            lblErreur.setText("✅ Compte créé ! Vous pouvez vous connecter.");
            Timer t = new Timer(1700, e -> { dispose(); loginFrame.setVisible(true); });
            t.setRepeats(false);
            t.start();
        } else {
            showErreur("Cet identifiant est déjà utilisé.");
        }
    }

    private void showErreur(String msg) {
        lblErreur.setForeground(Theme.ACCENT_RED);
        lblErreur.setText(msg);
    }

    private JPanel labeled(String label, JComponent field) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        JLabel lbl = new JLabel(label);
        lbl.setFont(Theme.FONT_BODY); lbl.setForeground(Theme.TEXT_SECONDARY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(lbl); p.add(Box.createVerticalStrut(4)); p.add(field);
        return p;
    }

    private JPanel labeledFull(String label, JComponent field) {
        JPanel p = labeled(label, field);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        return p;
    }
}
