import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import java.awt.*;
import java.awt.event.*;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.*;
import java.util.List;

public class FactelecDevis extends JFrame {

    // ---------- Couleurs ----------
    private static final Color FOND = new Color(30, 30, 30);
    private static final Color CHAMP = new Color(18, 18, 18);
    private static final Color BORD = new Color(55, 55, 55);
    private static final Color TEXTE = new Color(235, 235, 230);
    private static final Color VERT = new Color(92, 170, 70);
    private static final Color TURQUOISE = new Color(38, 180, 170);

    // Largeurs des colonnes : No., Designation, Famille, Unites, Prix Unitaire, Total
    private static final int[] LARGEURS = {50, 200, 130, 110, 130, 120};

    // ---------- Données de test (à remplacer par la base de données) ----------
    static class Article {
        final String designation, famille;
        final double prix;
        Article(String designation, String famille, double prix) {
            this.designation = designation;
            this.famille = famille;
            this.prix = prix;
        }
    }

    // TODO : charger depuis la BD (table Article)
    private static final List<Article> CATALOGUE = Arrays.asList(
        new Article("Rouleau de cuivre", "Electricite", 25000),
        new Article("Regle", "Outillage", 1500),
        new Article("Disjoncteur 16A", "Electricite", 4500),
        new Article("Prise murale", "Electricite", 1200)
    );

    // TODO : charger depuis la BD (table Client)
    private static final Map<String, String[]> CLIENTS = new HashMap<>();
    private static final DecimalFormat FMT;
    static {
        CLIENTS.put("0FABC", new String[]{"Arthur", "Yaounde"});
        DecimalFormatSymbols s = new DecimalFormatSymbols();
        s.setGroupingSeparator(' ');
        FMT = new DecimalFormat("#,##0", s);
    }

    // ---------- Composants ----------
    private final JTextField txtCode = new JTextField("0FABC", 6);
    private final JLabel lblNom = label("Nom: -");
    private final JLabel lblAdresse = label("Adresse: -");
    private final JPanel sectionsPanel = new JPanel();

    public FactelecDevis() {
        setTitle("FACTELEC - Creation de devis");
        setSize(1100, 760);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(FOND);
        root.setBorder(new EmptyBorder(10, 20, 10, 20));
        setContentPane(root);

        // ----- Titre + infos client -----
        JLabel titre = new JLabel("Creation de devis", SwingConstants.CENTER);
        titre.setFont(new Font("SansSerif", Font.BOLD, 24));
        titre.setForeground(TEXTE);

        styliserChamp(txtCode);
        txtCode.setPreferredSize(new Dimension(90, 32));

        JPanel client = new JPanel();
        client.setLayout(new BoxLayout(client, BoxLayout.Y_AXIS));
        client.setOpaque(false);
        client.add(ligneGauche(label("Code du Client:"), txtCode));
        client.add(ligneGauche(lblNom));
        client.add(ligneGauche(lblAdresse));

        JPanel header = new JPanel(new BorderLayout(0, 10));
        header.setOpaque(false);
        header.add(titre, BorderLayout.NORTH);
        header.add(client, BorderLayout.CENTER);
        root.add(header, BorderLayout.NORTH);

        txtCode.getDocument().addDocumentListener(doc(this::chargerClient));
        chargerClient();

        // ----- Sections (défilantes) -----
        sectionsPanel.setLayout(new BoxLayout(sectionsPanel, BoxLayout.Y_AXIS));
        sectionsPanel.setOpaque(false);
        sectionsPanel.add(new Section("I - ELECTRICITE"));
        sectionsPanel.add(new Section("MAIN D'OEUVRE"));

        JScrollPane scroll = new JScrollPane(sectionsPanel);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(FOND);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        root.add(scroll, BorderLayout.CENTER);

        // ----- Bouton VALIDER -----
        JButton btnValider = bouton("VALIDER", VERT, 22);
        btnValider.addActionListener(e -> valider());
        JPanel bas = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bas.setOpaque(false);
        bas.add(btnValider);
        root.add(bas, BorderLayout.SOUTH);
    }

    // =====================================================================
    //  Section : un tableau de lignes (ex. "I - ELECTRICITE")
    // =====================================================================
    private class Section extends JPanel {
        private final String nom;
        private final JPanel grille = new JPanel(new GridBagLayout());
        private final List<Ligne> lignes = new ArrayList<>();
        private final JLabel lblSousTotal = label("Sous total: /");
        private double sousTotal = 0;
        private int prochaineRangee = 1;

        Section(String nom) {
            this.nom = nom;
            setLayout(new BorderLayout(0, 6));
            setOpaque(false);
            setBorder(new EmptyBorder(10, 0, 10, 0));

            JLabel titre = new JLabel(nom, SwingConstants.CENTER);
            titre.setFont(new Font("SansSerif", Font.BOLD, 15));
            titre.setForeground(TEXTE);
            add(titre, BorderLayout.NORTH);

            // En-têtes de colonnes
            grille.setOpaque(false);
            String[] entetes = {"No.", "Designation", "Famille", "Unites", "Prix Unitaire", "Total"};
            for (int i = 0; i < entetes.length; i++) {
                JLabel l = centre(entetes[i]);
                l.setFont(new Font("SansSerif", Font.BOLD, 15));
                l.setPreferredSize(new Dimension(LARGEURS[i], 30));
                GridBagConstraints c = new GridBagConstraints();
                c.gridx = i;
                c.gridy = 0;
                c.insets = new Insets(4, 6, 4, 6);
                grille.add(l, c);
            }
            ajouterLigne();

            JPanel centreGrille = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
            centreGrille.setOpaque(false);
            centreGrille.add(grille);
            add(centreGrille, BorderLayout.CENTER);

            // Boutons + sous-total
            JButton btnLigne = bouton("Nouvelle Ligne", VERT, 15);
            btnLigne.addActionListener(e -> ajouterLigne().txtDesignation.requestFocusInWindow());

            JButton btnSection = bouton("Inserer section", TURQUOISE, 15);
            btnSection.addActionListener(e -> insererSectionApres(this));

            JPanel bas = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 5));
            bas.setOpaque(false);
            bas.add(btnLigne);
            bas.add(lblSousTotal);
            bas.add(btnSection);
            add(bas, BorderLayout.SOUTH);
        }

        // Empêche BoxLayout d'étirer la section en hauteur
        @Override
        public Dimension getMaximumSize() {
            return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
        }

        Ligne ajouterLigne() {
            Ligne l = new Ligne(lignes.size() + 1, prochaineRangee++);
            lignes.add(l);
            grille.revalidate();
            grille.repaint();
            revalidate();
            return l;
        }

        void recalculerSousTotal() {
            double s = 0;
            boolean une = false;
            for (Ligne l : lignes) {
                if (l.total > 0) {
                    s += l.total;
                    une = true;
                }
            }
            sousTotal = s;
            lblSousTotal.setText("Sous total: " + (une ? FMT.format(s) : "/"));
        }

        int nbLignesCompletes() {
            int n = 0;
            for (Ligne l : lignes) if (l.complete) n++;
            return n;
        }

        // -----------------------------------------------------------------
        //  Ligne : No. | Designation | Famille | Unites | Prix | Total
        // -----------------------------------------------------------------
        private class Ligne {
            final JTextField txtDesignation = new JTextField();
            final JLabel lblFamille = centre("/");
            final JSpinner spnUnites = new JSpinner(new SpinnerNumberModel(0, 0, 100000, 1));
            final JTextField txtPrix = new JTextField();
            final JLabel lblTotal = centre("/");
            final JPopupMenu suggestions = new JPopupMenu();
            boolean ajustement = false; // évite de relancer la recherche quand on remplit le champ
            boolean complete = false;
            double total = 0;

            Ligne(int numero, int rangee) {
                styliserChamp(txtDesignation);
                styliserChamp(txtPrix);

                // Spinner sombre
                JTextField tf = ((JSpinner.DefaultEditor) spnUnites.getEditor()).getTextField();
                tf.setBackground(CHAMP);
                tf.setForeground(TEXTE);
                tf.setCaretColor(TEXTE);
                tf.setBorder(new EmptyBorder(4, 8, 4, 8));
                spnUnites.getEditor().setBackground(CHAMP);
                spnUnites.setBorder(new LineBorder(BORD, 2));

                // Menu de suggestions (ne prend pas le focus : on peut continuer à taper)
                suggestions.setFocusable(false);
                suggestions.setBackground(CHAMP);
                suggestions.setBorder(new LineBorder(BORD));

                JComponent[] comps = {centre(String.valueOf(numero)), txtDesignation,
                                      lblFamille, spnUnites, txtPrix, lblTotal};
                for (int i = 0; i < comps.length; i++) {
                    comps[i].setPreferredSize(new Dimension(LARGEURS[i], 34));
                    GridBagConstraints c = new GridBagConstraints();
                    c.gridx = i;
                    c.gridy = rangee;
                    c.insets = new Insets(4, 6, 4, 6);
                    grille.add(comps[i], c);
                }

                txtDesignation.getDocument().addDocumentListener(doc(this::chercher));
                txtDesignation.addFocusListener(new FocusAdapter() {
                    @Override public void focusLost(FocusEvent e) { suggestions.setVisible(false); }
                });
                txtPrix.getDocument().addDocumentListener(doc(this::calculer));
                spnUnites.addChangeListener(e -> calculer());
            }

            // Affiche les articles dont la désignation commence par la saisie
            void chercher() {
                if (ajustement) return;
                lblFamille.setText("/");
                suggestions.setVisible(false);
                suggestions.removeAll();

                String saisie = txtDesignation.getText().trim().toLowerCase();
                if (saisie.isEmpty()) return;

                for (Article a : CATALOGUE) {
                    if (a.designation.toLowerCase().startsWith(saisie)) {
                        JMenuItem it = new JMenuItem(a.designation);
                        it.setOpaque(true);
                        it.setBackground(CHAMP);
                        it.setForeground(TEXTE);
                        it.setFont(new Font("SansSerif", Font.PLAIN, 14));
                        it.addActionListener(e -> choisir(a));
                        suggestions.add(it);
                    }
                }
                if (suggestions.getComponentCount() > 0) {
                    SwingUtilities.invokeLater(() -> {
                        if (txtDesignation.isShowing()) {
                            suggestions.show(txtDesignation, 0, txtDesignation.getHeight());
                        }
                    });
                }
            }

            // Remplit la ligne avec l'article choisi
            void choisir(Article a) {
                ajustement = true;
                txtDesignation.setText(a.designation);
                ajustement = false;
                lblFamille.setText(a.famille);
                txtPrix.setText(String.valueOf((long) a.prix));
                if (((Number) spnUnites.getValue()).intValue() == 0) spnUnites.setValue(1);
                suggestions.setVisible(false);
                calculer();
            }

            double lirePrix() {
                try {
                    return Double.parseDouble(txtPrix.getText().trim().replace(" ", "").replace(',', '.'));
                } catch (NumberFormatException ex) {
                    return 0;
                }
            }

            void calculer() {
                int unites = ((Number) spnUnites.getValue()).intValue();
                double prix = lirePrix();
                total = (unites > 0 && prix > 0) ? unites * prix : 0;
                complete = !txtDesignation.getText().trim().isEmpty() && total > 0;
                lblTotal.setText(total > 0 ? FMT.format(total) : "/");
                recalculerSousTotal();
            }
        }
    }

    // =====================================================================
    //  Actions
    // =====================================================================
    private void insererSectionApres(Section ref) {
        String nom = JOptionPane.showInputDialog(this, "Nom de la nouvelle section :",
                "Inserer section", JOptionPane.PLAIN_MESSAGE);
        if (nom == null || nom.trim().isEmpty()) return;
        int index = Arrays.asList(sectionsPanel.getComponents()).indexOf(ref) + 1;
        sectionsPanel.add(new Section(nom.trim().toUpperCase()), index);
        sectionsPanel.revalidate();
        sectionsPanel.repaint();
    }

    private void chargerClient() {
        String[] c = CLIENTS.get(txtCode.getText().trim().toUpperCase());
        lblNom.setText("Nom: " + (c != null ? c[0] : "-"));
        lblAdresse.setText("Adresse: " + (c != null ? c[1] : "-"));
    }

    private void valider() {
        String code = txtCode.getText().trim().toUpperCase();
        String[] c = CLIENTS.get(code);
        if (c == null) {
            erreur("Code client inconnu.");
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Client : ").append(c[0]).append(" (").append(code).append(")\n\n");
        double total = 0;
        int lignesOk = 0;
        for (Component comp : sectionsPanel.getComponents()) {
            if (comp instanceof Section) {
                Section s = (Section) comp;
                sb.append(s.nom).append(" : ").append(FMT.format(s.sousTotal)).append(" FCFA\n");
                total += s.sousTotal;
                lignesOk += s.nbLignesCompletes();
            }
        }
        if (lignesOk == 0) {
            erreur("Ajoutez au moins une ligne complete (designation, unites, prix).");
            return;
        }
        sb.append("\nTOTAL : ").append(FMT.format(total)).append(" FCFA");

        // TODO : enregistrer le devis en base de données (JDBC), puis générer le PDF
        JOptionPane.showMessageDialog(this, sb.toString(), "Devis valide",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void erreur(String message) {
        JOptionPane.showMessageDialog(this, message, "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    // =====================================================================
    //  Outils de style
    // =====================================================================
    private static JLabel label(String t) {
        JLabel l = new JLabel(t);
        l.setFont(new Font("SansSerif", Font.PLAIN, 15));
        l.setForeground(TEXTE);
        return l;
    }

    private static JLabel centre(String t) {
        JLabel l = label(t);
        l.setHorizontalAlignment(SwingConstants.CENTER);
        return l;
    }

    private static JPanel ligneGauche(JComponent... comps) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        p.setOpaque(false);
        for (JComponent c : comps) p.add(c);
        return p;
    }

    // Champ sombre : bordure blanche quand il a le focus
    private static void styliserChamp(JTextField f) {
        f.setBackground(CHAMP);
        f.setForeground(TEXTE);
        f.setCaretColor(TEXTE);
        f.setFont(new Font("SansSerif", Font.PLAIN, 14));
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
        b.setBorder(new EmptyBorder(8, 14, 8, 14));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private static DocumentListener doc(Runnable r) {
        return new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { r.run(); }
            public void removeUpdate(DocumentEvent e) { r.run(); }
            public void changedUpdate(DocumentEvent e) { r.run(); }
        };
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) { }
        SwingUtilities.invokeLater(() -> new FactelecDevis().setVisible(true));
    }
}
