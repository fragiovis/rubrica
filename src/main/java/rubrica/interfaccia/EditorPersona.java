package rubrica.interfaccia;

import java.awt.BorderLayout;
import java.awt.Frame;
import java.awt.GridLayout;
import java.sql.SQLException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import rubrica.dominio.Persona;
import rubrica.logica.Rubrica;

/** Finestra editor-persona: modulo per inserire o modificare i dati di una persona. */
class EditorPersona extends JDialog {

    private static final int ETA_MASSIMA = 150;

    private final Rubrica rubrica;
    /** Id della persona in modifica, 0 se se ne sta creando una nuova. */
    private final int id;
    private final JTextField campoNome = new JTextField(20);
    private final JTextField campoCognome = new JTextField(20);
    private final JTextField campoIndirizzo = new JTextField(20);
    private final JTextField campoTelefono = new JTextField(20);
    private final JTextField campoEta = new JTextField(20);

    /** @param persona la persona da modificare, oppure null per crearne una nuova */
    EditorPersona(Frame finestraPrincipale, Rubrica rubrica, Persona persona) {
        super(finestraPrincipale, "editor-persona", true);
        this.rubrica = rubrica;
        this.id = persona == null ? 0 : persona.getId();

        JPanel campi = new JPanel(new GridLayout(0, 2, 8, 8));
        aggiungiRiga(campi, "Nome", campoNome);
        aggiungiRiga(campi, "Cognome", campoCognome);
        aggiungiRiga(campi, "Indirizzo", campoIndirizzo);
        aggiungiRiga(campi, "Telefono", campoTelefono);
        aggiungiRiga(campi, "Età", campoEta);
        if (persona != null) {
            campoNome.setText(persona.getNome());
            campoCognome.setText(persona.getCognome());
            campoIndirizzo.setText(persona.getIndirizzo());
            campoTelefono.setText(persona.getTelefono());
            campoEta.setText(String.valueOf(persona.getEta()));
        }

        JButton bottoneSalva = new JButton("Salva");
        bottoneSalva.addActionListener(e -> salva());
        JButton bottoneAnnulla = new JButton("Annulla");
        bottoneAnnulla.addActionListener(e -> dispose());
        JPanel bottoni = new JPanel();
        bottoni.add(bottoneSalva);
        bottoni.add(bottoneAnnulla);

        JPanel contenuto = new JPanel(new BorderLayout(8, 8));
        contenuto.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        contenuto.add(campi, BorderLayout.CENTER);
        contenuto.add(bottoni, BorderLayout.SOUTH);
        setContentPane(contenuto);

        getRootPane().setDefaultButton(bottoneSalva);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        pack();
        setLocationRelativeTo(finestraPrincipale);
    }

    private static void aggiungiRiga(JPanel pannello, String nomeCampo, JTextField valoreCampo) {
        pannello.add(new JLabel(nomeCampo));
        pannello.add(valoreCampo);
    }

    private void salva() {
        String nome = campoNome.getText().trim();
        String cognome = campoCognome.getText().trim();
        String telefono = campoTelefono.getText().trim();
        if (nome.isEmpty() || cognome.isEmpty() || telefono.isEmpty()) {
            Messaggi.errore(this, "Nome, cognome e telefono sono obbligatori.");
            return;
        }

        int eta;
        try {
            eta = Integer.parseInt(campoEta.getText().trim());
        } catch (NumberFormatException e) {
            eta = -1;
        }
        if (eta < 0 || eta > ETA_MASSIMA) {
            Messaggi.errore(this, "L'età deve essere un numero intero tra 0 e " + ETA_MASSIMA + ".");
            return;
        }

        try {
            rubrica.salva(new Persona(id, nome, cognome, campoIndirizzo.getText().trim(), telefono, eta));
            dispose();
        } catch (SQLException e) {
            Messaggi.erroreDatabase(this, e);
        }
    }
}
