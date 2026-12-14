package rubrica.interfaccia;

import java.awt.Component;
import java.sql.SQLException;

import javax.swing.JOptionPane;

/** Finestre di errore comuni a tutta l'interfaccia. */
class Messaggi {

    private Messaggi() {
    }

    static void errore(Component finestra, String testo) {
        JOptionPane.showMessageDialog(finestra, testo, "Errore", JOptionPane.ERROR_MESSAGE);
    }

    static void erroreDatabase(Component finestra, SQLException e) {
        errore(finestra, "Operazione sul database non riuscita.\n" + e.getMessage());
    }
}
