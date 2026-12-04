import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

public class FactelecLogin extends JFrame {

    private static final Color FOND = new Color(24, 24, 24);
    private static final Color CHAMP = new Color(10, 10, 10);
    private static final Color TEXTE = new Color(240, 240, 235);
    private static final Color GRIS = new Color(70, 70, 70);
    private static final Color ERREUR = new Color(255, 120, 120);

    private final JTextField txtUser = new JTextField(20);
    private final JPasswordField txtPass = new JPasswordField(20);
    private final JButton btnConnexion = new JButton("Se connecter");
    private final JLabel lblErreur = new JLabel(" ", SwingConstants.CENTER);

    public FactelecLogin() {
        setTitle("FACTELEC - Connexion");
        setSize(900, 560);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(FOND);
        setContentPane(root);

        // ---------- En-tête : logo + titre ----------
        JLabel logo = new JLabel("FACTELEC");
        logo.setFont(new Font("SansSerif", Font.BOLD, 16));
        logo.setForeground(TEXTE);
        logo.setBorder(new EmptyBorder(20, 25, 0, 0));

        JLabel titre = new JLabel("CONNEXION", SwingConstants.CENTER);
        titre.setFont(new Font("SansSerif", Font.BOLD, 40));
        titre.setForeground(TEXTE);
        titre.setBorder(new EmptyBorder(10, 0, 0, 0));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(logo, BorderLayout.NORTH);
        header.add(titre, BorderLayout.CENTER);
        root.add(header, BorderLayout.NORTH);

        // ---------- Formulaire centré ----------
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(10, 10, 10, 10);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0; c.anchor = GridBagConstraints.EAST;
        form.add(creerLabel("Nom d'utilisateur:"), c);
        c.gridx = 1; c.anchor = GridBagConstraints.WEST;
        form.add(txtUser, c);

        c.gridx = 0; c.gridy = 1; c.anchor = GridBagConstraints.EAST;
        form.add(creerLabel("Mot de passe:"), c);
        c.gridx = 1; c.anchor = GridBagConstraints.WEST;
        form.add(txtPass, c);

        c.gridx = 0; c.gridy = 2; c.gridwidth = 2;
        c.anchor = GridBagConstraints.CENTER;
        c.insets = new Insets(25, 10, 5, 10);
        c.fill = GridBagConstraints.NONE;
        styliserBouton(btnConnexion);
        form.add(btnConnexion, c);

        c.gridy = 3; c.insets = new Insets(5, 10, 10, 10);
        c.fill = GridBagConstraints.HORIZONTAL;
        lblErreur.setForeground(ERREUR);
        lblErreur.setFont(new Font("SansSerif", Font.PLAIN, 13));
        form.add(lblErreur, c);

        root.add(form, BorderLayout.CENTER);

        styliserChamp(txtUser);
        styliserChamp(txtPass);

        // ---------- Événements ----------
        getRootPane().setDefaultButton(btnConnexion); // Entrée = valider
        btnConnexion.addActionListener(e -> seConnecter());
    }

    private JLabel creerLabel(String texte) {
        JLabel l = new JLabel(texte);
        l.setFont(new Font("SansSerif", Font.BOLD, 14));
        l.setForeground(TEXTE);
        return l;
    }

    // Champ sombre : bordure blanche quand il a le focus, grise sinon
    private void styliserChamp(JTextField f) {
        f.setBackground(CHAMP);
        f.setForeground(TEXTE);
        f.setCaretColor(TEXTE);
        f.setFont(new Font("SansSerif", Font.PLAIN, 14));
        Border interne = new EmptyBorder(6, 8, 6, 8);
        Border normal = new CompoundBorder(new LineBorder(GRIS, 2), interne);
        Border focus = new CompoundBorder(new LineBorder(Color.WHITE, 2), interne);
        f.setBorder(normal);
        f.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { f.setBorder(focus); }
            @Override public void focusLost(FocusEvent e) { f.setBorder(normal); }
        });
    }

    private void styliserBouton(JButton b) {
        b.setFont(new Font("SansSerif", Font.BOLD, 14));
        b.setBackground(new Color(230, 230, 225));
        b.setForeground(Color.BLACK);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(10, 30, 10, 30));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private void seConnecter() {
        String user = txtUser.getText().trim();
        String mdp = new String(txtPass.getPassword());

        if (user.isEmpty() || mdp.isEmpty()) {
            lblErreur.setText("Veuillez remplir tous les champs.");
            return;
        }

        // TODO : remplacer par une vérification en base de données (JDBC)
        if (user.equals("admin") && mdp.equals("1234")) {
            dispose();
            // new GestionClients().setVisible(true);
            JOptionPane.showMessageDialog(null, "Connexion réussie !");
        } else {
            lblErreur.setText("Nom d'utilisateur ou mot de passe incorrect.");
            txtPass.setText("");
            txtPass.requestFocus();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FactelecLogin().setVisible(true));
    }
}
