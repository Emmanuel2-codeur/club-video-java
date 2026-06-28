package clubvideo.ui;

import clubvideo.dao.UtilisateurDAO;
import clubvideo.util.DatabaseConnection;
import clubvideo.util.Session;
import clubvideo.util.Theme;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.sql.Connection;

/**
 * LoginFrame — reproduit le cadre 1 de la maquette :
 * fond gris clair, carte blanche centrée avec ombre, logo "🎬 CLUB VIDÉO",
 * sous-titre, champs blancs à bordure grise, case "se souvenir de moi",
 * bouton bleu plein largeur "Se connecter".
 */
public class LoginFrame extends JFrame {

    private final JTextField     tfLogin    = Theme.styledField(20);
    private final JPasswordField tfPassword = Theme.styledPassword(20);
    private final JCheckBox      cbRemember = new JCheckBox("Se souvenir de moi");
    private final JLabel         lblErreur  = new JLabel(" ");
    private final UtilisateurDAO dao        = new UtilisateurDAO();

    public LoginFrame() {
        super("Club Vidéo - Connexion");
        Theme.applyGlobal();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(460, 600);
        setMinimumSize(new Dimension(420, 560));
        setLocationRelativeTo(null);
        setResizable(false);
        buildUI();
        checkDbAsync();
    }

    private void buildUI() {
        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(Theme.BG_APP);

        JPanel card = Theme.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(40, 44, 32, 44));
        card.setPreferredSize(new Dimension(380, 520));

        // Logo + nom
        JPanel logoRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        logoRow.setOpaque(false);
        logoRow.setAlignmentX(Component.CENTER_ALIGNMENT);
        JPanel logoBadge = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.SIDEBAR_BG);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        logoBadge.setOpaque(false);
        logoBadge.setPreferredSize(new Dimension(40, 40));
        JLabel logoIcon = new JLabel("🎬");
        logoIcon.setFont(new Font("SansSerif", Font.PLAIN, 18));
        logoBadge.add(logoIcon);
        logoRow.add(logoBadge);

        JPanel logoText = new JPanel();
        logoText.setLayout(new BoxLayout(logoText, BoxLayout.Y_AXIS));
        logoText.setOpaque(false);
        JLabel logoTitle = new JLabel("CLUB VIDÉO");
        logoTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        logoTitle.setForeground(Theme.TEXT_PRIMARY);
        JLabel logoSub = new JLabel("Location de cassettes vidéo");
        logoSub.setFont(Theme.FONT_SMALL);
        logoSub.setForeground(Theme.TEXT_MUTED);
        logoText.add(logoTitle);
        logoText.add(logoSub);
        logoRow.add(logoText);
        card.add(logoRow);

        card.add(Box.createVerticalStrut(28));

        JLabel welcome = new JLabel("Bienvenue !");
        welcome.setFont(new Font("SansSerif", Font.BOLD, 20));
        welcome.setForeground(Theme.TEXT_PRIMARY);
        welcome.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(welcome);

        JLabel welcomeSub = new JLabel("Connectez-vous pour continuer");
        welcomeSub.setFont(Theme.FONT_BODY);
        welcomeSub.setForeground(Theme.TEXT_SECONDARY);
        welcomeSub.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(welcomeSub);
        card.add(Box.createVerticalStrut(24));

        // Champ identifiant
        JPanel fLogin = labeled("Nom d'utilisateur", tfLogin);
        card.add(fLogin);
        card.add(Box.createVerticalStrut(14));

        // Champ mot de passe
        JPanel fPass = labeled("Mot de passe", tfPassword);
        card.add(fPass);
        card.add(Box.createVerticalStrut(10));

        // Ligne "Se souvenir" + lien mdp oublié
        JPanel optRow = new JPanel(new BorderLayout());
        optRow.setOpaque(false);
        optRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        optRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        cbRemember.setOpaque(false);
        cbRemember.setFont(Theme.FONT_SMALL);
        cbRemember.setForeground(Theme.TEXT_SECONDARY);
        cbRemember.setFocusPainted(false);
        optRow.add(cbRemember, BorderLayout.WEST);
        JLabel lblForgot = new JLabel("Mot de passe oublié ?");
        lblForgot.setFont(Theme.FONT_SMALL);
        lblForgot.setForeground(Theme.ACCENT);
        lblForgot.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        optRow.add(lblForgot, BorderLayout.EAST);
        card.add(optRow);
        card.add(Box.createVerticalStrut(18));

        // Bouton "Se connecter" bleu plein largeur
        JButton btnLogin = Theme.primaryButton("Se connecter", Theme.ACCENT);
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogin.addActionListener(e -> doLogin());
        getRootPane().setDefaultButton(btnLogin);
        card.add(btnLogin);

        card.add(Box.createVerticalStrut(8));
        lblErreur.setFont(Theme.FONT_SMALL);
        lblErreur.setForeground(Theme.ACCENT_RED);
        lblErreur.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(lblErreur);

        card.add(Box.createVerticalStrut(16));
        JPanel sep = new JPanel();
        sep.setBackground(Theme.BORDER_COLOR);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(sep);
        card.add(Box.createVerticalStrut(14));

        JPanel linkRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        linkRow.setOpaque(false);
        linkRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lblNew = new JLabel("Nouveau membre ?");
        lblNew.setFont(Theme.FONT_BODY);
        lblNew.setForeground(Theme.TEXT_SECONDARY);
        JLabel lnk = new JLabel("S'inscrire");
        lnk.setFont(new Font("SansSerif", Font.BOLD, 13));
        lnk.setForeground(Theme.ACCENT);
        lnk.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        lnk.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { new InscriptionFrame(LoginFrame.this).setVisible(true); }
        });
        linkRow.add(lblNew);
        linkRow.add(lnk);
        card.add(linkRow);

        card.add(Box.createVerticalStrut(8));
        JLabel demo = new JLabel("admin ou employe ");
        demo.setFont(Theme.FONT_SMALL);
        demo.setForeground(Theme.TEXT_MUTED);
        demo.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(demo);

        root.add(card);
        setContentPane(root);
    }

    private JPanel labeled(String label, JComponent field) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lbl = new JLabel(label);
        lbl.setFont(Theme.FONT_BODY);
        lbl.setForeground(Theme.TEXT_SECONDARY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        p.add(lbl);
        p.add(Box.createVerticalStrut(5));
        p.add(field);
        return p;
    }

    private void doLogin() {
        String login = tfLogin.getText().trim();
        String pass  = new String(tfPassword.getPassword());
        if (login.isEmpty() || pass.isEmpty()) {
            lblErreur.setText("Veuillez remplir tous les champs.");
            return;
        }
        lblErreur.setText(" ");
        String role = dao.getRole(login, pass);
        if (role != null) {
            Session.ouvrir(login, role);
            new MainFrame().setVisible(true);
            dispose();
        } else {
            lblErreur.setText("Identifiant ou mot de passe incorrect.");
            tfPassword.setText("");
        }
    }

    private void checkDbAsync() {
        new Thread(() -> {
            try {
                Connection c = DatabaseConnection.getConnection();
                if (c == null || c.isClosed())
                    SwingUtilities.invokeLater(() -> lblErreur.setText("⚠ MySQL non connecté"));
            } catch (Exception ex) {
                String msg = ex.getMessage();
                String txt = (msg != null && msg.contains("refused")) ? "MySQL non démarré"
                           : (msg != null && msg.contains("Access denied")) ? "Accès BDD refusé"
                           : "Erreur BDD";
                SwingUtilities.invokeLater(() -> lblErreur.setText("⚠ " + txt));
            }
        }).start();
    }
}
