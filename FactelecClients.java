import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

public class FactelecClients extends JFrame {

    // ---------- Couleurs ----------
    private static final Color FOND = new Color(30, 30, 30);
    private static final Color CHAMP = new Color(18, 18, 18);
    private static final Color BORD = new Color(60, 60, 60);
    private static final Color TEXTE = new Color(240, 240, 235);
    private static final Color GRIS = new Color(110, 110, 105);
    private static final Color VERT = new Color(92, 170, 70);
    private static final Color VERT_CLIENT = new Color(70, 170, 110);
    private static final Color ORANGE = new Color(196, 140, 50);
    private static final Color ERREUR = new Color(255, 120, 120);

    // ---------- Modèle ----------
    static class Client {
        String code, nom, adresse, tel;
        boolean archive = false;

        Client(String code, String nom, String adresse, String tel) {
            this.code = code;
            this.nom = nom;
            this.adresse = adresse;
            this.tel = tel;
        }
    }

    // TODO : remplacer cette liste par la table Client de la base de données (JDBC)
    private final List<Client> clients = new ArrayList<>(Arrays.asList(
        new Client("0FABC", "Arthur", "Yaounde", "677000001"),
        new Client("0FABD", "Arielle", "Douala", "677000002"),
        new Client("0FAC1", "Brice", "Bafoussam", "677000003"),
        new Client("0FAC2", "Carine", "Yaounde", "677000004")
    ));

    // ---------- Composants ----------
    private static final String[] CRITERES = {"Nom", "Code", "Tel"};
    private int critere = 0; // 0 = Nom, 1 = Code, 2 = Tel
    private final JLabel[] filtres = new JLabel[CRITERES.length];
    private final JTextField txtRecherche = new JTextField();
    private final JPanel listePanel = new JPanel();

    public FactelecClients() {
        setTitle("FACTELEC - Gestion des clients");
        setSize(1100, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(FOND);
        root.setBorder(new EmptyBorder(0, 20, 20, 20));
        setContentPane(root);

        // ----- Titre -----
        JLabel titre = new JLabel("GESTION DES CLIENTS", SwingConstants.CENTER);
        titre.setFont(new Font("SansSerif", Font.BOLD, 36));
        titre.setForeground(TEXTE);
        titre.setBorder(new EmptyBorder(25, 0, 40, 0));
        root.add(titre, BorderLayout.NORTH);

        // ----- Barre de recherche + filtres (Nom / Code / Tel) -----
        styliserChamp(txtRecherche, 18);
        txtRecherche.setPreferredSize(new Dimension(300, 46));

        JPanel panneauFiltres = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        panneauFiltres.setOpaque(false);
        for (int i = 0; i < CRITERES.length; i++) {
            final int index = i;
            JLabel l = new JLabel(CRITERES[i]);
            l.setFont(new Font("SansSerif", Font.BOLD, 16));
            l.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            l.addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) {
                    critere = index;
                    majFiltres();
                    rafraichir();
                    txtRecherche.requestFocusInWindow();
                }
            });
            filtres[i] = l;
            panneauFiltres.add(l);
        }
        majFiltres();

        JPanel barre = new JPanel(new BorderLayout(14, 0));
        barre.setOpaque(false);
        barre.setBorder(new EmptyBorder(0, 0, 25, 0));
        barre.add(txtRecherche, BorderLayout.CENTER);
        barre.add(panneauFiltres, BorderLayout.EAST);

        // ----- Liste des résultats -----
        listePanel.setLayout(new BoxLayout(listePanel, BoxLayout.Y_AXIS));
        listePanel.setOpaque(false);
        JPanel conteneurListe = new JPanel(new BorderLayout());
        conteneurListe.setOpaque(false);
        conteneurListe.add(listePanel, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(conteneurListe);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        JPanel contenu = new JPanel(new BorderLayout());
        contenu.setOpaque(false);
        contenu.setPreferredSize(new Dimension(680, 400));
        contenu.add(barre, BorderLayout.NORTH);
        contenu.add(scroll, BorderLayout.CENTER);

        // Colonne centrée de largeur fixe
        JPanel centre = new JPanel(new GridBagLayout());
        centre.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.anchor = GridBagConstraints.NORTH;
        c.fill = GridBagConstraints.VERTICAL;
        c.weighty = 1;
        centre.add(contenu, c);
        root.add(centre, BorderLayout.CENTER);

        // ----- Bouton NOUVEAU CLIENT -----
        JButton btnNouveau = bouton("NOUVEAU CLIENT", VERT_CLIENT, 20);
        btnNouveau.addActionListener(e -> formulaire(null));
        JPanel bas = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bas.setOpaque(false);
        bas.add(btnNouveau);
        root.add(bas, BorderLayout.SOUTH);

        // ----- Recherche en direct -----
        txtRecherche.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { rafraichir(); }
            public void removeUpdate(DocumentEvent e) { rafraichir(); }
            public void changedUpdate(DocumentEvent e) { rafraichir(); }
        });

        rafraichir();
    }

    // =====================================================================
    //  Affichage de la liste
    // =====================================================================
    private void majFiltres() {
        for (int i = 0; i < filtres.length; i++) {
            filtres[i].setForeground(i == critere ? TEXTE : GRIS);
        }
    }

    private String valeur(Client c, int crit) {
        switch (crit) {
            case 1:  return c.code;
            case 2:  return c.tel;
            default: return c.nom;
        }
    }

    private void rafraichir() {
        String recherche = txtRecherche.getText().trim().toLowerCase();

        List<Client> resultats = new ArrayList<>();
        for (Client c : clients) {
            if (!c.archive && valeur(c, critere).toLowerCase().contains(recherche)) {
                resultats.add(c);
            }
        }
        resultats.sort(Comparator.comparing(c -> c.nom.toLowerCase()));

        listePanel.removeAll();
        if (resultats.isEmpty()) {
            JLabel vide = new JLabel("Aucun client trouve.");
            vide.setFont(new Font("SansSerif", Font.PLAIN, 15));
            vide.setForeground(GRIS);
            vide.setBorder(new EmptyBorder(10, 2, 0, 0));
            vide.setAlignmentX(Component.LEFT_ALIGNMENT);
            listePanel.add(vide);
        } else {
            for (Client c : resultats) listePanel.add(creerLigne(c));
        }
        listePanel.revalidate();
        listePanel.repaint();
    }

    private JPanel creerLigne(Client c) {
        JLabel nom = new JLabel(c.nom);
        nom.setFont(new Font("SansSerif", Font.PLAIN, 17));
        nom.setForeground(TEXTE);

        String info = c.code + (c.tel.isEmpty() ? "" : "  -  " + c.tel);
        JLabel details = new JLabel(info);
        details.setFont(new Font("SansSerif", Font.PLAIN, 13));
        details.setForeground(GRIS);

        JPanel gauche = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        gauche.setOpaque(false);
        gauche.add(nom);
        gauche.add(details);

        JButton btnModifier = bouton("Modifier", VERT, 16);
        btnModifier.addActionListener(e -> formulaire(c));
        JButton btnArchiver = bouton("Archiver", ORANGE, 16);
        btnArchiver.addActionListener(e -> archiver(c));

        JPanel droite = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        droite.setOpaque(false);
        droite.add(btnModifier);
        droite.add(btnArchiver);

        JPanel ligne = new JPanel(new BorderLayout());
        ligne.setOpaque(false);
        ligne.setBorder(new EmptyBorder(4, 2, 4, 2));
        ligne.add(gauche, BorderLayout.WEST);
        ligne.add(droite, BorderLayout.EAST);
        ligne.setAlignmentX(Component.LEFT_ALIGNMENT);
        ligne.setMaximumSize(new Dimension(Integer.MAX_VALUE, ligne.getPreferredSize().height));
        return ligne;
    }

    // =====================================================================
    //  Actions
    // =====================================================================
    private void archiver(Client c) {
        int rep = JOptionPane.showConfirmDialog(this,
                "Archiver le client " + c.nom + " (" + c.code + ") ?",
                "Archiver", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (rep == JOptionPane.YES_OPTION) {
            // TODO : UPDATE Client SET archive = 1 WHERE code = ? (JDBC)
            c.archive = true;
            rafraichir();
        }
    }

    // Fenêtre d'ajout (existant == null) ou de modification d'un client
    private void formulaire(Client existant) {
        boolean nouveau = (existant == null);

        JDialog d = new JDialog(this, nouveau ? "Nouveau client" : "Modifier le client", true);
        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(FOND);
        root.setBorder(new EmptyBorder(20, 25, 20, 25));
        d.setContentPane(root);

        JTextField tCode = new JTextField(16);
        JTextField tNom = new JTextField(16);
        JTextField tAdresse = new JTextField(16);
        JTextField tTel = new JTextField(16);
        for (JTextField t : new JTextField[]{tCode, tNom, tAdresse, tTel}) styliserChamp(t, 15);

        if (nouveau) {
            tCode.setText(genererCode());
        } else {
            tCode.setText(existant.code);
            tCode.setEditable(false); // le code identifie le client : non modifiable
            tCode.setForeground(GRIS);
            tNom.setText(existant.nom);
            tAdresse.setText(existant.adresse);
            tTel.setText(existant.tel);
        }

        JLabel lblErreur = new JLabel(" ");
        lblErreur.setForeground(ERREUR);
        lblErreur.setFont(new Font("SansSerif", Font.PLAIN, 13));

        String[] etiquettes = {"Code:", "Nom:", "Adresse:", "Telephone:"};
        JTextField[] champs = {tCode, tNom, tAdresse, tTel};
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(7, 6, 7, 6);
        c.fill = GridBagConstraints.HORIZONTAL;
        for (int i = 0; i < etiquettes.length; i++) {
            JLabel l = new JLabel(etiquettes[i]);
            l.setFont(new Font("SansSerif", Font.BOLD, 15));
            l.setForeground(TEXTE);
            c.gridx = 0; c.gridy = i; c.anchor = GridBagConstraints.EAST;
            root.add(l, c);
            c.gridx = 1; c.anchor = GridBagConstraints.WEST;
            root.add(champs[i], c);
        }

        c.gridx = 0; c.gridy = etiquettes.length; c.gridwidth = 2;
        root.add(lblErreur, c);

        JButton btnOk = bouton("Enregistrer", VERT, 16);
        JButton btnAnnuler = bouton("Annuler", new Color(90, 90, 90), 16);
        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        boutons.setOpaque(false);
        boutons.add(btnOk);
        boutons.add(btnAnnuler);
        c.gridy = etiquettes.length + 1;
        c.insets = new Insets(15, 6, 0, 6);
        root.add(boutons, c);

        btnAnnuler.addActionListener(e -> d.dispose());
        btnOk.addActionListener(e -> {
            String code = tCode.getText().trim().toUpperCase();
            String nom = tNom.getText().trim();
            String adresse = tAdresse.getText().trim();
            String tel = tTel.getText().trim();

            if (code.isEmpty() || nom.isEmpty()) {
                lblErreur.setText("Le code et le nom sont obligatoires.");
                return;
            }
            if (!tel.matches("[0-9+ ]*")) {
                lblErreur.setText("Telephone invalide (chiffres, espaces et + seulement).");
                return;
            }
            if (nouveau && codeExiste(code)) {
                lblErreur.setText("Ce code client existe deja.");
                return;
            }

            // TODO : INSERT / UPDATE dans la table Client (JDBC)
            if (nouveau) {
                clients.add(new Client(code, nom, adresse, tel));
            } else {
                existant.nom = nom;
                existant.adresse = adresse;
                existant.tel = tel;
            }
            d.dispose();
            rafraichir();
        });

        d.getRootPane().setDefaultButton(btnOk);
        d.pack();
        d.setLocationRelativeTo(this);
        d.setVisible(true);
    }

    private boolean codeExiste(String code) {
        for (Client c : clients) {
            if (c.code.equalsIgnoreCase(code)) return true;
        }
        return false;
    }

    // Code client du type 0FABC : "0" + 4 caractères hexadécimaux
    private String genererCode() {
        Random r = new Random();
        String code;
        do {
            code = String.format("0%04X", r.nextInt(0x10000));
        } while (codeExiste(code));
        return code;
    }

    // =====================================================================
    //  Outils de style
    // =====================================================================
    // Champ sombre : bordure blanche quand il a le focus
    private static void styliserChamp(JTextField f, int taille) {
        f.setBackground(CHAMP);
        f.setForeground(TEXTE);
        f.setCaretColor(TEXTE);
        f.setFont(new Font("SansSerif", Font.PLAIN, taille));
        Border interne = new EmptyBorder(4, 8, 4, 8);
        Border normal = new CompoundBorder(new LineBorder(BORD, 2), interne);
        Border focus = new CompoundBorder(new LineBorder(Color.WHITE, 2), interne);
        f.setBorder(normal);
        f.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { f.setBorder(focus); }
            @Override public void focusLost(FocusEvent e) { f.setBorder(normal); }
        });
    }

    private static JButton bouton(String texte, Color fond, int taille) {
        JButton b = new JButton(texte);
        b.setFont(new Font("SansSerif", Font.PLAIN, taille));
        b.setBackground(fond);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(6, 10, 6, 10));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) { }
        UIManager.put("OptionPane.yesButtonText", "Oui");
        UIManager.put("OptionPane.noButtonText", "Non");
        SwingUtilities.invokeLater(() -> {
            FactelecClients f = new FactelecClients();
            f.setVisible(true);
            f.txtRecherche.requestFocusInWindow();
        });
    }
}
