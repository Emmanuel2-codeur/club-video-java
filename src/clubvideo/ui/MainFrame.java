package clubvideo.ui;

import clubvideo.util.Charts;
import clubvideo.util.Session;
import clubvideo.util.Theme;
import clubvideo.util.UI;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

/**
 * MainFrame — reproduit les cadres 2 (Dashboard) et 11 (Contact) de la maquette.
 * Sidebar bleu marine fixe à gauche avec logo + navigation + déconnexion.
 * Topbar blanche avec recherche, cloche, profil admin.
 * Contenu central : dashboard avec cartes stats, courbe locations/mois, donut catégories.
 */
public class MainFrame extends JFrame {

    private final CardLayout cards       = new CardLayout();
    private final JPanel     contentArea = new JPanel(cards);
    private       JPanel     activeBtn   = null;
    private final JLabel     topTitle    = new JLabel("Tableau de bord");

    public MainFrame() {
        super("Club Vidéo - Gestion");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(1100, 700));
        getContentPane().setBackground(Theme.BG_APP);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG_APP);

        root.add(buildSidebar(), BorderLayout.WEST);

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(Theme.BG_APP);
        main.add(buildTopbar(), BorderLayout.NORTH);

        contentArea.setBackground(Theme.BG_APP);
        contentArea.add(buildDashboard(), "ACCUEIL");
        contentArea.add(new CassettePanel(), "CASSETTES");
        if (Session.isEmploye()) contentArea.add(new AbonnePanel(), "ABONNES");
        contentArea.add(new LocationPanel(), "LOCATIONS");
        if (Session.isAdmin()) contentArea.add(new AdminPanel(), "ADMIN");
        contentArea.add(buildContact(), "CONTACT");
        main.add(contentArea, BorderLayout.CENTER);

        root.add(main, BorderLayout.CENTER);
        setContentPane(root);
    }

    // ════════════════════════════════════════════════════════════
    //  SIDEBAR — bleu marine
    // ════════════════════════════════════════════════════════════

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(Theme.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(232, 0));

        // Logo
        JPanel logo = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        logo.setOpaque(false);
        logo.setPreferredSize(new Dimension(232, 64));
        JLabel li = new JLabel("🎬");
        li.setFont(new Font("SansSerif", Font.PLAIN, 22));
        JLabel l1 = new JLabel("Club Vidéo");
        l1.setFont(new Font("SansSerif", Font.BOLD, 15));
        l1.setForeground(Color.WHITE);
        logo.add(li); logo.add(l1);
        sidebar.add(logo, BorderLayout.NORTH);

        // Nav
        JPanel nav = new JPanel();
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setOpaque(false);
        nav.setBorder(new EmptyBorder(8, 10, 0, 10));

        JPanel btnAccueil = navBtn("📊", "Dashboard", "ACCUEIL");
        nav.add(btnAccueil); nav.add(gap());
        activeBtn = btnAccueil;

        nav.add(navBtn("📼", "Cassettes", "CASSETTES")); nav.add(gap());
        if (Session.isEmploye()) { nav.add(navBtn("👥", "Abonnés", "ABONNES")); nav.add(gap()); }
        nav.add(navBtn("📋", "Locations", "LOCATIONS")); nav.add(gap());
        nav.add(navBtn("↩", "Retours", "LOCATIONS")); nav.add(gap());

        if (Session.isAdmin()) {
            nav.add(navBtn("🏷", "Catégories", "ADMIN")); nav.add(gap());
            nav.add(navBtn("📈", "Rapports", "ACCUEIL")); nav.add(gap());
        }
        nav.add(navBtn("✉", "Contact", "CONTACT")); nav.add(gap());

        JScrollPane navScroll = new JScrollPane(nav);
        navScroll.setBorder(null);
        navScroll.getViewport().setOpaque(false);
        navScroll.setOpaque(false);
        sidebar.add(navScroll, BorderLayout.CENTER);

        // Bas : déconnexion
        JPanel bottom = new JPanel();
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.setOpaque(false);
        bottom.setBorder(new EmptyBorder(8, 10, 16, 10));
        JPanel sep = new JPanel();
        sep.setMaximumSize(new Dimension(212, 1));
        sep.setBackground(new Color(255,255,255,30));
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);
        bottom.add(sep);
        bottom.add(Box.createVerticalStrut(8));
        bottom.add(navBtn("🚪", "Déconnexion", "__LOGOUT__"));
        sidebar.add(bottom, BorderLayout.SOUTH);

        return sidebar;
    }

    private JPanel navBtn(String icon, String label, String card) {
        final JLabel lbRef = new JLabel(label);
        lbRef.setFont(Theme.FONT_NAV);
        lbRef.setForeground("__LOGOUT__".equals(card) ? new Color(252,165,165) : Theme.SIDEBAR_TEXT);

        JPanel btn = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0)) {
            boolean hov = false;
            {
                setOpaque(false);
                setMaximumSize(new Dimension(212, 42));
                setPreferredSize(new Dimension(212, 42));
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                putClientProperty("card", card);
                putClientProperty("lbRef", lbRef);
                addMouseListener(new MouseAdapter() {
                    @Override public void mouseEntered(MouseEvent e) { hov = true; repaint(); }
                    @Override public void mouseExited(MouseEvent e)  { hov = false; repaint(); }
                    @Override public void mouseClicked(MouseEvent e) { navigate(card, label); }
                });
            }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean active = (this == activeBtn);
                if (active) {
                    g2.setColor(Theme.SIDEBAR_ACTIVE);
                    g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                } else if (hov) {
                    g2.setColor(new Color(255,255,255,18));
                    g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        JLabel ic = new JLabel(icon);
        ic.setFont(new Font("SansSerif", Font.PLAIN, 16));
        btn.add(ic); btn.add(lbRef);
        return btn;
    }

    private Component gap() { return Box.createRigidArea(new Dimension(0, 3)); }

    private void navigate(String card, String label) {
        if ("__LOGOUT__".equals(card)) {
            int ok = JOptionPane.showConfirmDialog(this,
                "Se déconnecter ?", "Déconnexion", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (ok == JOptionPane.YES_OPTION) {
                Session.fermer(); new LoginFrame().setVisible(true); dispose();
            }
            return;
        }
        cards.show(contentArea, card);
        topTitle.setText(label);

        if (activeBtn != null) {
            JLabel old = (JLabel) activeBtn.getClientProperty("lbRef");
            if (old != null) old.setForeground(Theme.SIDEBAR_TEXT);
            activeBtn.repaint();
        }
        findAndActivate(card);
    }

    private void findAndActivate(String card) {
        JPanel sidebar = (JPanel) ((BorderLayout) getContentPane().getLayout()).getLayoutComponent(BorderLayout.WEST);
        findInContainer(sidebar, card);
    }

    private boolean findInContainer(Container c, String card) {
        for (Component comp : c.getComponents()) {
            if (comp instanceof JPanel) {
                JPanel p = (JPanel) comp;
                Object cp = p.getClientProperty("card");
                if (card.equals(cp) && p.getClientProperty("lbRef") != null) {
                    activeBtn = p;
                    JLabel lb = (JLabel) p.getClientProperty("lbRef");
                    lb.setForeground(Color.WHITE);
                    p.repaint();
                    return true;
                }
                if (findInContainer(p, card)) return true;
            } else if (comp instanceof Container) {
                if (findInContainer((Container) comp, card)) return true;
            }
        }
        return false;
    }

    // ════════════════════════════════════════════════════════════
    //  TOPBAR
    // ════════════════════════════════════════════════════════════

    private JPanel buildTopbar() {
        JPanel topbar = new JPanel(new BorderLayout());
        topbar.setBackground(Color.WHITE);
        topbar.setPreferredSize(new Dimension(0, 60));
        topbar.setBorder(BorderFactory.createMatteBorder(0,0,1,0, Theme.BORDER_COLOR));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        left.setOpaque(false);
        left.setBorder(new EmptyBorder(0, 24, 0, 0));
        JLabel searchIcon = new JLabel("🔍  ");
        searchIcon.setForeground(Theme.TEXT_MUTED);
        JTextField search = new JTextField("Rechercher...", 22);
        search.setForeground(Theme.TEXT_MUTED);
        search.setBorder(null);
        search.setOpaque(false);
        left.add(searchIcon); left.add(search);
        topbar.add(left, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 18, 0));
        right.setOpaque(false);
        right.setBorder(new EmptyBorder(0, 0, 0, 24));
        JLabel bell = new JLabel("🔔");
        bell.setFont(new Font("SansSerif", Font.PLAIN, 16));
        right.add(bell);

        JPanel avatar = UI.avatarCircle(initials(), 34, roleColor());
        JPanel userBox = new JPanel();
        userBox.setLayout(new BoxLayout(userBox, BoxLayout.Y_AXIS));
        userBox.setOpaque(false);
        JLabel name = new JLabel(Session.getLogin());
        name.setFont(new Font("SansSerif", Font.BOLD, 12));
        name.setForeground(Theme.TEXT_PRIMARY);
        JLabel role = new JLabel(roleLabel());
        role.setFont(Theme.FONT_SMALL);
        role.setForeground(Theme.TEXT_MUTED);
        userBox.add(name); userBox.add(role);

        JPanel userRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        userRow.setOpaque(false);
        userRow.add(avatar); userRow.add(userBox);
        right.add(userRow);

        topbar.add(right, BorderLayout.EAST);
        return topbar;
    }

    private String initials() {
        String login = Session.getLogin();
        return login != null && !login.isEmpty() ? login.substring(0,1).toUpperCase() : "U";
    }
    private String roleLabel() {
        if (Session.isAdmin()) return "Gestionnaire";
        if (Session.isEmploye()) return "Employé";
        return "Client";
    }
    private Color roleColor() {
        if (Session.isAdmin())   return Theme.ACCENT;
        if (Session.isEmploye()) return Theme.ACCENT_GREEN;
        return Theme.ACCENT_PURPLE;
    }

    // ════════════════════════════════════════════════════════════
    //  DASHBOARD — cadre 2 de la maquette
    // ════════════════════════════════════════════════════════════

    private JPanel buildDashboard() {
        JPanel page = new JPanel();
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        page.setOpaque(false);
        page.setBorder(new EmptyBorder(24, 28, 28, 28));

        JLabel hello = new JLabel("Bonjour, " + capitalize(Session.getLogin()) + " 👋");
        hello.setFont(new Font("SansSerif", Font.BOLD, 20));
        hello.setForeground(Theme.TEXT_PRIMARY);
        hello.setAlignmentX(Component.LEFT_ALIGNMENT);
        page.add(hello);

        JLabel sub = new JLabel("Voici un aperçu de votre activité aujourd'hui.");
        sub.setFont(Theme.FONT_BODY);
        sub.setForeground(Theme.TEXT_SECONDARY);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setBorder(new EmptyBorder(2, 0, 20, 0));
        page.add(sub);

        // ── Cartes stats ────────────────────────────────────────
        int nbCassettes = getCassetteCount();
        int nbAbonnes   = getAbonneCount();
        int nbLocations = getLocationCount();
        int nbRetours   = getRetourAujourdhui();

        JPanel statsGrid = new JPanel(new GridLayout(1, 4, 16, 0));
        statsGrid.setOpaque(false);
        statsGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        statsGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        statsGrid.add(UI.statCard("📼", String.valueOf(nbCassettes), "Total cassettes", Theme.ACCENT));
        statsGrid.add(UI.statCard("👥", String.valueOf(nbAbonnes),   "Total abonnés",   Theme.ACCENT_GREEN));
        statsGrid.add(UI.statCard("⏳", String.valueOf(nbLocations), "Locations en cours", Theme.ACCENT_ORANGE));
        statsGrid.add(UI.statCard("✅", String.valueOf(nbRetours),   "Retours aujourd'hui", Theme.ACCENT_PURPLE));
        page.add(statsGrid);

        page.add(Box.createVerticalStrut(20));

        // ── Graphiques : courbe + donut ──────────────────────────
        JPanel chartsRow = new JPanel(new GridLayout(1, 2, 16, 0));
        chartsRow.setOpaque(false);
        chartsRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        chartsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 280));
        chartsRow.setPreferredSize(new Dimension(0, 280));
        chartsRow.add(buildLineChartCard());
        chartsRow.add(buildDonutCard());
        page.add(chartsRow);

        page.add(Box.createVerticalStrut(20));

        // ── Accès rapide ──────────────────────────────────────────
        JLabel quickTitle = new JLabel("Accès rapide");
        quickTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
        quickTitle.setForeground(Theme.TEXT_PRIMARY);
        quickTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        quickTitle.setBorder(new EmptyBorder(0,0,10,0));
        page.add(quickTitle);

        JPanel quickGrid = new JPanel(new GridLayout(1, 4, 14, 0));
        quickGrid.setOpaque(false);
        quickGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        quickGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 86));
        quickGrid.setPreferredSize(new Dimension(0, 86));
        quickGrid.add(quickCard("📼", "Gérer les cassettes", "CASSETTES", "Cassettes"));
        if (Session.isEmploye())
            quickGrid.add(quickCard("👥", "Gérer les abonnés", "ABONNES", "Abonnés"));
        else
            quickGrid.add(quickCard("📋", "Voir les locations", "LOCATIONS", "Locations"));
        quickGrid.add(quickCard("📋", "Nouvelle location", "LOCATIONS", "Locations"));
        quickGrid.add(quickCard("✉", "Nous contacter", "CONTACT", "Contact"));
        page.add(quickGrid);

        JScrollPane scroll = new JScrollPane(page);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.BG_APP);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(Theme.BG_APP);
        wrapper.add(scroll);
        return wrapper;
    }

    private JPanel buildLineChartCard() {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout());
        card.setBorder(new EmptyBorder(18, 22, 14, 22));

        JLabel title = new JLabel("Locations par mois");
        title.setFont(new Font("SansSerif", Font.BOLD, 14));
        title.setForeground(Theme.TEXT_PRIMARY);
        card.add(title, BorderLayout.NORTH);

        int[] data = getLocationsByMonth();
        String[] labels = {"Jan","Fév","Mar","Avr","Mai","Jun","Jul","Aoû","Sep","Oct","Nov","Déc"};
        Charts.LineChartPanel chart = new Charts.LineChartPanel(labels, data, Theme.ACCENT);
        card.add(chart, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildDonutCard() {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout());
        card.setBorder(new EmptyBorder(18, 22, 14, 22));

        JLabel title = new JLabel("Répartition par catégorie");
        title.setFont(new Font("SansSerif", Font.BOLD, 14));
        title.setForeground(Theme.TEXT_PRIMARY);
        card.add(title, BorderLayout.NORTH);

        List<Charts.DonutChartPanel.Segment> segs = getCategorieSegments();
        int total = 0; for (Charts.DonutChartPanel.Segment s : segs) total += s.value;

        JPanel center = new JPanel(new FlowLayout(FlowLayout.CENTER, 24, 0));
        center.setOpaque(false);
        center.add(new Charts.DonutChartPanel(segs, String.valueOf(total)));
        center.add(Charts.donutLegend(segs));
        card.add(center, BorderLayout.CENTER);
        return card;
    }

    private JPanel quickCard(String icon, String title, String cardTarget, String label) {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout());
        card.setBorder(new EmptyBorder(16, 16, 16, 16));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { navigate(cardTarget, label); }
        });

        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        row.setOpaque(false);
        JLabel ic = new JLabel(icon);
        ic.setFont(new Font("SansSerif", Font.PLAIN, 20));
        JLabel t = new JLabel("<html><body style='width:100px'>" + title + "</body></html>");
        t.setFont(new Font("SansSerif", Font.BOLD, 12));
        t.setForeground(Theme.TEXT_PRIMARY);
        row.add(ic); row.add(t);
        card.add(row, BorderLayout.CENTER);
        return card;
    }

    // ── Données dashboard (silencieux si BDD indisponible) ──────────

    private int getCassetteCount() {
        try { return new clubvideo.dao.CassetteDAO().findAll().size(); } catch (Exception e) { return 0; }
    }
    private int getAbonneCount() {
        try { return new clubvideo.dao.AbonneDAO().findAll().size(); } catch (Exception e) { return 0; }
    }
    private int getLocationCount() {
        try { return new clubvideo.dao.LocationDAO().findAll().size(); } catch (Exception e) { return 0; }
    }
    private int getRetourAujourdhui() {
        try {
            java.sql.ResultSet rs = clubvideo.util.DatabaseConnection.getConnection().createStatement()
                .executeQuery("SELECT COUNT(*) FROM location WHERE date_location = CURDATE()");
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) { /* ignore */ }
        return 0;
    }

    private int[] getLocationsByMonth() {
        int[] counts = new int[12];
        try {
            java.sql.ResultSet rs = clubvideo.util.DatabaseConnection.getConnection().createStatement()
                .executeQuery("SELECT MONTH(date_location) m, COUNT(*) c FROM location " +
                              "WHERE YEAR(date_location) = YEAR(CURDATE()) GROUP BY MONTH(date_location)");
            while (rs.next()) {
                int m = rs.getInt("m");
                if (m >= 1 && m <= 12) counts[m-1] = rs.getInt("c");
            }
        } catch (Exception e) { /* BDD indisponible → graphique vide */ }
        return counts;
    }

    private List<Charts.DonutChartPanel.Segment> getCategorieSegments() {
        List<Charts.DonutChartPanel.Segment> list = new ArrayList<>();
        Color[] palette = { Theme.ACCENT, Theme.ACCENT_GREEN, Theme.ACCENT_ORANGE,
                             Theme.ACCENT_RED, Theme.ACCENT_PURPLE, new Color(6,182,212) };
        try {
            java.sql.ResultSet rs = clubvideo.util.DatabaseConnection.getConnection().createStatement()
                .executeQuery("SELECT cat.libelle, COUNT(*) n FROM cassette c " +
                              "JOIN categorie cat ON c.id_categorie = cat.id_categorie " +
                              "GROUP BY cat.libelle ORDER BY n DESC");
            int i = 0;
            while (rs.next()) {
                list.add(new Charts.DonutChartPanel.Segment(
                    rs.getString("libelle"), rs.getInt("n"), palette[i % palette.length]));
                i++;
            }
        } catch (Exception e) { /* BDD indisponible */ }
        if (list.isEmpty()) list.add(new Charts.DonutChartPanel.Segment("Aucune donnée", 1, Theme.BORDER_COLOR));
        return list;
    }

    private String capitalize(String s) {
        if (s == null || s.isEmpty()) return "Admin";
        return s.substring(0,1).toUpperCase() + s.substring(1);
    }

    // ════════════════════════════════════════════════════════════
    //  CONTACT — cadre 11 de la maquette
    // ════════════════════════════════════════════════════════════

    private JPanel buildContact() {
        JPanel page = new JPanel();
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        page.setOpaque(false);
        page.setBorder(new EmptyBorder(24, 28, 28, 28));

        JLabel titre = new JLabel("✉  Page Contact");
        titre.setFont(new Font("SansSerif", Font.BOLD, 20));
        titre.setForeground(Theme.TEXT_PRIMARY);
        titre.setAlignmentX(Component.LEFT_ALIGNMENT);
        page.add(titre);
        page.add(Box.createVerticalStrut(18));

        JPanel row = new JPanel(new GridLayout(1, 2, 20, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 440));
        row.add(buildContactFormCard());
        row.add(buildContactInfoCard());
        page.add(row);

        JScrollPane scroll = new JScrollPane(page);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.BG_APP);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(Theme.BG_APP);
        wrapper.add(scroll);
        return wrapper;
    }

    private JPanel buildContactFormCard() {
        UI.FormCard form = new UI.FormCard("Envoyez-nous un message");

        JTextField tfNom   = Theme.styledField(20);
        JTextField tfEmail = Theme.styledField(20);
        JTextField tfSujet = Theme.styledField(20);
        JTextArea  taMsg   = new JTextArea(5, 20);
        taMsg.setLineWrap(true); taMsg.setWrapStyleWord(true);
        taMsg.setFont(Theme.FONT_BODY);
        taMsg.setBackground(Theme.BG_INPUT);
        taMsg.setForeground(Theme.TEXT_PRIMARY);
        taMsg.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER_INPUT, 1, true),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        JScrollPane taScroll = new JScrollPane(taMsg);
        taScroll.setBorder(null);
        taScroll.setPreferredSize(new Dimension(0, 110));

        form.addField(UI.labeledField("Nom complet *", tfNom));
        form.addField(UI.labeledField("Email *", tfEmail));
        form.addField(UI.labeledField("Sujet *", tfSujet));

        JPanel msgWrap = new JPanel(new BorderLayout());
        msgWrap.setOpaque(false);
        msgWrap.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel msgLbl = new JLabel("Message *");
        msgLbl.setFont(Theme.FONT_BODY); msgLbl.setForeground(Theme.TEXT_SECONDARY);
        msgLbl.setBorder(new EmptyBorder(0,0,5,0));
        msgWrap.add(msgLbl, BorderLayout.NORTH);
        msgWrap.add(taScroll, BorderLayout.CENTER);
        form.addField(msgWrap);

        JButton btnEnvoyer = Theme.primaryButton("✉  Envoyer le message", Theme.ACCENT);
        btnEnvoyer.addActionListener(e -> {
            if (tfNom.getText().isBlank() || tfEmail.getText().isBlank() || taMsg.getText().isBlank()) {
                JOptionPane.showMessageDialog(this, "Veuillez remplir les champs obligatoires.",
                    "Champs manquants", JOptionPane.WARNING_MESSAGE);
                return;
            }
            JOptionPane.showMessageDialog(this,
                "✅ Message envoyé !\nNous vous répondrons à formationfacile.hitt.tg@gmail.com",
                "Message envoyé", JOptionPane.INFORMATION_MESSAGE);
            tfNom.setText(""); tfEmail.setText(""); tfSujet.setText(""); taMsg.setText("");
        });
        form.addActions(btnEnvoyer);

        return form;
    }

    private JPanel buildContactInfoCard() {
        JPanel card = Theme.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(22, 26, 22, 26));

        JLabel t = new JLabel("Informations de contact");
        t.setFont(new Font("SansSerif", Font.BOLD, 16));
        t.setForeground(Theme.TEXT_PRIMARY);
        t.setAlignmentX(Component.LEFT_ALIGNMENT);
        t.setBorder(new EmptyBorder(0,0,18,0));
        card.add(t);

        String[][] infos = {
            {"📍", "Adresse",   "Lomé, Togo"},
            {"📞", "Téléphone", "96 47 07 52"},
            {"✉",  "Email",     "eadande2@gmail.com"},
            {"🕐", "Horaires",  "Lun - Sam : 08h00 - 20h00"},
        };
        for (String[] row : infos) {
            JPanel line = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
            line.setOpaque(false);
            line.setAlignmentX(Component.LEFT_ALIGNMENT);

            JPanel iconBadge = new JPanel(new GridBagLayout()) {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(37, 99, 235, 25));
                    g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                    g2.dispose(); super.paintComponent(g);
                }
            };
            iconBadge.setOpaque(false);
            iconBadge.setPreferredSize(new Dimension(32, 32));
            JLabel ic = new JLabel(row[0]);
            iconBadge.add(ic);
            line.add(iconBadge);

            JPanel textCol = new JPanel();
            textCol.setLayout(new BoxLayout(textCol, BoxLayout.Y_AXIS));
            textCol.setOpaque(false);
            JLabel key = new JLabel(row[1]);
            key.setFont(Theme.FONT_SMALL); key.setForeground(Theme.TEXT_MUTED);
            JLabel val = new JLabel(row[2]);
            val.setFont(new Font("SansSerif", Font.BOLD, 13)); val.setForeground(Theme.TEXT_PRIMARY);
            textCol.add(key); textCol.add(val);
            line.add(textCol);

            card.add(line);
            card.add(Box.createVerticalStrut(6));
        }
        return card;
    }
}
