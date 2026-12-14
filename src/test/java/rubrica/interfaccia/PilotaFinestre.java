package rubrica.interfaccia;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dialog;
import java.awt.Frame;
import java.awt.Window;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;

import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.text.JTextComponent;

/** Usa le finestre al posto dell'utente: le trova dal titolo, scrive nei campi e preme i bottoni. */
class PilotaFinestre {

    private static final int ATTESA_MASSIMA_MS = 10_000;

    private PilotaFinestre() {
    }

    /** Esegue il codice nel thread di Swing e ne restituisce il risultato. */
    static <T> T inSwing(Callable<T> codice) throws Exception {
        FutureTask<T> compito = new FutureTask<>(codice);
        SwingUtilities.invokeLater(compito);
        return compito.get();
    }

    static boolean aperta(String titolo) throws Exception {
        return inSwing(() -> cerca(titolo)) != null;
    }

    static void attendiChiusura(String titolo) throws Exception {
        long scadenza = System.currentTimeMillis() + ATTESA_MASSIMA_MS;
        while (aperta(titolo)) {
            controllaScadenza(scadenza, "La finestra non si è chiusa: " + titolo);
        }
    }

    /** Preme il bottone senza aspettare: se apre una finestra modale, il clic finisce solo alla sua chiusura. */
    static void clic(String titolo, String testoBottone) throws Exception {
        Window finestra = attendi(titolo);
        JButton bottone = inSwing(() -> {
            for (JButton b : componenti(finestra, JButton.class)) {
                if (testoBottone.equals(b.getText())) {
                    return b;
                }
            }
            throw new AssertionError("Bottone non trovato: " + testoBottone);
        });
        SwingUtilities.invokeLater(bottone::doClick);
    }

    /** Scrive i valori nei campi della finestra, nell'ordine in cui compaiono. */
    static void scrivi(String titolo, String... valori) throws Exception {
        Window finestra = attendi(titolo);
        inSwing(() -> {
            List<JTextComponent> campi = componenti(finestra, JTextComponent.class);
            for (int i = 0; i < valori.length; i++) {
                campi.get(i).setText(valori[i]);
            }
            return null;
        });
    }

    static List<String> leggiCampi(String titolo) throws Exception {
        Window finestra = attendi(titolo);
        return inSwing(() -> {
            List<String> valori = new ArrayList<>();
            for (JTextComponent campo : componenti(finestra, JTextComponent.class)) {
                valori.add(campo.getText());
            }
            return valori;
        });
    }

    static String leggiMessaggio(String titolo) throws Exception {
        Window finestra = attendi(titolo);
        return inSwing(() -> String.valueOf(componenti(finestra, JOptionPane.class).get(0).getMessage()));
    }

    /** Le righe della tabella, con le celle separate da virgola. */
    static List<String> leggiTabella(String titolo) throws Exception {
        Window finestra = attendi(titolo);
        return inSwing(() -> {
            JTable tabella = componenti(finestra, JTable.class).get(0);
            List<String> righe = new ArrayList<>();
            for (int r = 0; r < tabella.getRowCount(); r++) {
                List<String> celle = new ArrayList<>();
                for (int c = 0; c < tabella.getColumnCount(); c++) {
                    celle.add(String.valueOf(tabella.getValueAt(r, c)));
                }
                righe.add(String.join(",", celle));
            }
            return righe;
        });
    }

    static void selezionaRiga(String titolo, int riga) throws Exception {
        Window finestra = attendi(titolo);
        inSwing(() -> {
            componenti(finestra, JTable.class).get(0).setRowSelectionInterval(riga, riga);
            return null;
        });
    }

    static void chiudiTutte() throws Exception {
        inSwing(() -> {
            for (Window finestra : Window.getWindows()) {
                finestra.dispose();
            }
            return null;
        });
    }

    private static Window attendi(String titolo) throws Exception {
        long scadenza = System.currentTimeMillis() + ATTESA_MASSIMA_MS;
        while (true) {
            Window finestra = inSwing(() -> cerca(titolo));
            if (finestra != null) {
                return finestra;
            }
            controllaScadenza(scadenza, "La finestra non si è aperta: " + titolo);
        }
    }

    private static void controllaScadenza(long scadenza, String errore) throws InterruptedException {
        if (System.currentTimeMillis() > scadenza) {
            throw new AssertionError(errore);
        }
        Thread.sleep(20);
    }

    private static Window cerca(String titolo) {
        for (Window finestra : Window.getWindows()) {
            if (finestra.isShowing() && titolo.equals(titoloDi(finestra))) {
                return finestra;
            }
        }
        return null;
    }

    private static String titoloDi(Window finestra) {
        if (finestra instanceof Frame) {
            return ((Frame) finestra).getTitle();
        }
        return finestra instanceof Dialog ? ((Dialog) finestra).getTitle() : null;
    }

    private static <T> List<T> componenti(Container contenitore, Class<T> tipo) {
        List<T> trovati = new ArrayList<>();
        for (Component c : contenitore.getComponents()) {
            if (tipo.isInstance(c)) {
                trovati.add(tipo.cast(c));
            }
            if (c instanceof Container) {
                trovati.addAll(componenti((Container) c, tipo));
            }
        }
        return trovati;
    }
}
