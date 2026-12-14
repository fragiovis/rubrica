package rubrica.interfaccia;

import java.awt.BorderLayout;
import java.sql.SQLException;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;

import rubrica.dominio.Persona;
import rubrica.logica.Rubrica;

/** Finestra principale: tabella delle persone e bottoni nuovo, modifica, elimina. */
public class FinestraPrincipale extends JFrame {

    private final Rubrica rubrica;
    private final ModelloTabellaPersone modello;
    private final JTable tabella;

    public FinestraPrincipale(Rubrica rubrica) {
        super("Rubrica");
        this.rubrica = rubrica;
        this.modello = new ModelloTabellaPersone(rubrica);
        this.tabella = new JTable(modello);
        tabella.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JButton bottoneNuovo = new JButton("Nuovo");
        bottoneNuovo.addActionListener(e -> apriEditor(null));
        JButton bottoneModifica = new JButton("Modifica");
        bottoneModifica.addActionListener(e -> modifica());
        JButton bottoneElimina = new JButton("Elimina");
        bottoneElimina.addActionListener(e -> elimina());

        JPanel bottoni = new JPanel();
        bottoni.add(bottoneNuovo);
        bottoni.add(bottoneModifica);
        bottoni.add(bottoneElimina);

        add(new JScrollPane(tabella), BorderLayout.CENTER);
        add(bottoni, BorderLayout.SOUTH);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(600, 400);
        setLocationRelativeTo(null);
    }

    private void modifica() {
        Persona selezionata = personaSelezionata();
        if (selezionata == null) {
            Messaggi.errore(this, "Per modificare è necessario prima selezionare una persona.");
            return;
        }
        apriEditor(selezionata);
    }

    private void elimina() {
        Persona selezionata = personaSelezionata();
        if (selezionata == null) {
            Messaggi.errore(this, "Per eliminare è necessario prima selezionare una persona.");
            return;
        }
        int risposta = JOptionPane.showConfirmDialog(this,
                "Eliminare la persona " + selezionata.getNome() + " " + selezionata.getCognome() + "?",
                "Conferma", JOptionPane.YES_NO_OPTION);
        if (risposta != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            rubrica.elimina(selezionata);
            modello.fireTableDataChanged();
        } catch (SQLException e) {
            Messaggi.erroreDatabase(this, e);
        }
    }

    /** Apre l'editor; essendo modale, il codice prosegue solo quando viene chiuso. */
    private void apriEditor(Persona persona) {
        new EditorPersona(this, rubrica, persona).setVisible(true);
        modello.fireTableDataChanged();
    }

    private Persona personaSelezionata() {
        int riga = tabella.getSelectedRow();
        return riga == -1 ? null : rubrica.getPersona(riga);
    }
}
