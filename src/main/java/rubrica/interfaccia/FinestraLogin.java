package rubrica.interfaccia;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.Arrays;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import rubrica.logica.Autenticazione;
import rubrica.logica.Rubrica;
import rubrica.persistenza.Database;
import rubrica.persistenza.PersonaDAO;
import rubrica.persistenza.UtenteDAO;

/** Prima finestra mostrata: dà accesso alla finestra principale solo con credenziali corrette. */
public class FinestraLogin extends JFrame {

    private final Database database;
    private final Autenticazione autenticazione;
    private final JTextField campoUtente = new JTextField(15);
    private final JPasswordField campoPassword = new JPasswordField(15);

    public FinestraLogin(Database database) {
        super("Login");
        this.database = database;
        this.autenticazione = new Autenticazione(new UtenteDAO(database));

        JPanel campi = new JPanel(new GridLayout(0, 2, 8, 8));
        campi.add(new JLabel("Utente"));
        campi.add(campoUtente);
        campi.add(new JLabel("Password"));
        campi.add(campoPassword);

        JButton bottoneLogin = new JButton("LOGIN");
        bottoneLogin.addActionListener(e -> login());
        JPanel bottoni = new JPanel();
        bottoni.add(bottoneLogin);

        JPanel contenuto = new JPanel(new BorderLayout(8, 8));
        contenuto.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        contenuto.add(campi, BorderLayout.CENTER);
        contenuto.add(bottoni, BorderLayout.SOUTH);
        setContentPane(contenuto);

        getRootPane().setDefaultButton(bottoneLogin);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        pack();
        setLocationRelativeTo(null);
    }

    private void login() {
        char[] password = campoPassword.getPassword();
        try {
            if (!autenticazione.login(campoUtente.getText().trim(), password)) {
                campoPassword.setText("");
                Messaggi.errore(this, "Login errato");
                return;
            }
            Rubrica rubrica = new Rubrica(new PersonaDAO(database));
            dispose();
            new FinestraPrincipale(rubrica).setVisible(true);
        } catch (SQLException e) {
            Messaggi.erroreDatabase(this, e);
        } finally {
            Arrays.fill(password, '\0');
        }
    }
}
