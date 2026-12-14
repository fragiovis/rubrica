package rubrica;

import java.io.IOException;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import rubrica.interfaccia.FinestraLogin;
import rubrica.persistenza.Database;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::avvia);
    }

    private static void avvia() {
        try {
            new FinestraLogin(new Database()).setVisible(true);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null,
                    "Impossibile leggere le credenziali del database.\n" + e.getMessage(),
                    "Errore", JOptionPane.ERROR_MESSAGE);
        }
    }
}
