package rubrica.interfaccia;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static rubrica.interfaccia.PilotaFinestre.aperta;
import static rubrica.interfaccia.PilotaFinestre.attendiChiusura;
import static rubrica.interfaccia.PilotaFinestre.chiudiTutte;
import static rubrica.interfaccia.PilotaFinestre.clic;
import static rubrica.interfaccia.PilotaFinestre.inSwing;
import static rubrica.interfaccia.PilotaFinestre.leggiCampi;
import static rubrica.interfaccia.PilotaFinestre.leggiMessaggio;
import static rubrica.interfaccia.PilotaFinestre.leggiTabella;
import static rubrica.interfaccia.PilotaFinestre.scrivi;
import static rubrica.interfaccia.PilotaFinestre.selezionaRiga;

import java.util.Arrays;
import java.util.Collections;

import javax.swing.UIManager;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledIf;

import rubrica.DatabaseDiProva;
import rubrica.persistenza.Database;

/** Prova il programma dalle finestre, seguendo i casi di test 1-4 del PDF. */
@DisabledIf("java.awt.GraphicsEnvironment#isHeadless")
class FinestreTest {

    private static final String LOGIN = "Login";
    private static final String PRINCIPALE = "Rubrica";
    private static final String EDITOR = "editor-persona";
    private static final String CONFERMA = "Conferma";
    private static final String ERRORE = "Errore";

    private Database database;

    @BeforeEach
    void prepara() throws Exception {
        database = DatabaseDiProva.crea();
        avviaProgramma();
    }

    @AfterEach
    void pulisci() throws Exception {
        chiudiTutte();
        DatabaseDiProva.elimina();
    }

    @Test
    void conLoginErratoNonSiEntra() throws Exception {
        scrivi(LOGIN, "admin", "sbagliata");
        clic(LOGIN, "LOGIN");

        chiudiErrore("Login errato");
        assertTrue(aperta(LOGIN));
        assertFalse(aperta(PRINCIPALE));
    }

    @Test
    void conLoginCorrettoSiApreLaFinestraPrincipale() throws Exception {
        assertFalse(aperta(PRINCIPALE));

        entra();

        assertEquals(Collections.emptyList(), leggiTabella(PRINCIPALE));
        assertFalse(aperta(LOGIN));
    }

    @Test
    void modificaEdEliminaRichiedonoUnaSelezione() throws Exception {
        entra();

        clic(PRINCIPALE, "Modifica");
        chiudiErrore("Per modificare è necessario prima selezionare una persona.");
        clic(PRINCIPALE, "Elimina");
        chiudiErrore("Per eliminare è necessario prima selezionare una persona.");
    }

    @Test
    void caso1e2_personaNuovaInTabellaEInEditor() throws Exception {
        entra();
        clic(PRINCIPALE, "Nuovo");
        assertEquals(Arrays.asList("", "", "", "", ""), leggiCampi(EDITOR));
        scrivi(EDITOR, "Steve", "Jobs", "via Cupertino 13", "0612344", "56");
        clic(EDITOR, "Salva");
        attendiChiusura(EDITOR);

        assertEquals(Arrays.asList("Steve,Jobs,0612344"), leggiTabella(PRINCIPALE));
        selezionaRiga(PRINCIPALE, 0);
        clic(PRINCIPALE, "Modifica");
        assertEquals(Arrays.asList("Steve", "Jobs", "via Cupertino 13", "0612344", "56"), leggiCampi(EDITOR));
    }

    @Test
    void caso3_eliminaInMezzoEModificaUltima() throws Exception {
        entra();
        aggiungi("Steve", "Jobs", "via Cupertino 13", "0612344", "56");
        aggiungi("Bill", "Gates", "via Redmond 10", "06688989", "60");
        aggiungi("Babbo", "Natale", "via del Polo Nord", "00000111", "99");

        selezionaRiga(PRINCIPALE, 1);
        clic(PRINCIPALE, "Elimina");
        assertEquals("Eliminare la persona Bill Gates?", leggiMessaggio(CONFERMA));
        clic(CONFERMA, UIManager.getString("OptionPane.yesButtonText"));
        attendiChiusura(CONFERMA);

        selezionaRiga(PRINCIPALE, 1);
        clic(PRINCIPALE, "Modifica");
        scrivi(EDITOR, "Babbo", "Natale", "via del Polo Nord", "00000222", "99");
        clic(EDITOR, "Salva");
        attendiChiusura(EDITOR);

        assertEquals(Arrays.asList("Steve,Jobs,0612344", "Babbo,Natale,00000222"), leggiTabella(PRINCIPALE));
    }

    @Test
    void caso4_iDatiRestanoDopoIlRiavvio() throws Exception {
        entra();
        aggiungi("Steve", "Jobs", "via Cupertino 13", "0612344", "56");

        chiudiTutte();
        avviaProgramma();
        entra();

        assertEquals(Arrays.asList("Steve,Jobs,0612344"), leggiTabella(PRINCIPALE));
        selezionaRiga(PRINCIPALE, 0);
        clic(PRINCIPALE, "Modifica");
        assertEquals(Arrays.asList("Steve", "Jobs", "via Cupertino 13", "0612344", "56"), leggiCampi(EDITOR));
    }

    @Test
    void rispondendoNoNonSiEliminaNulla() throws Exception {
        entra();
        aggiungi("Steve", "Jobs", "via Cupertino 13", "0612344", "56");

        selezionaRiga(PRINCIPALE, 0);
        clic(PRINCIPALE, "Elimina");
        clic(CONFERMA, UIManager.getString("OptionPane.noButtonText"));
        attendiChiusura(CONFERMA);

        assertEquals(Arrays.asList("Steve,Jobs,0612344"), leggiTabella(PRINCIPALE));
    }

    @Test
    void annullaNonSalva() throws Exception {
        entra();
        aggiungi("Steve", "Jobs", "via Cupertino 13", "0612344", "56");

        selezionaRiga(PRINCIPALE, 0);
        clic(PRINCIPALE, "Modifica");
        scrivi(EDITOR, "Cambiato");
        clic(EDITOR, "Annulla");
        attendiChiusura(EDITOR);

        assertEquals(Arrays.asList("Steve,Jobs,0612344"), leggiTabella(PRINCIPALE));
    }

    @Test
    void iDatiNonValidiVengonoRifiutati() throws Exception {
        String erroreObbligatori = "Nome, cognome e telefono sono obbligatori.";
        String erroreEta = "L'età deve essere un numero intero tra 0 e 150.";
        entra();
        clic(PRINCIPALE, "Nuovo");

        scrivi(EDITOR, "  ", "Jobs", "via Cupertino 13", "0612344", "56");
        clic(EDITOR, "Salva");
        chiudiErrore(erroreObbligatori);

        for (String eta : new String[] {"abc", "", "-1", "151"}) {
            scrivi(EDITOR, "Steve", "Jobs", "via Cupertino 13", "0612344", eta);
            clic(EDITOR, "Salva");
            chiudiErrore(erroreEta);
        }

        assertTrue(aperta(EDITOR));
        assertEquals(Collections.emptyList(), leggiTabella(PRINCIPALE));
    }

    private void avviaProgramma() throws Exception {
        inSwing(() -> {
            new FinestraLogin(database).setVisible(true);
            return null;
        });
    }

    private static void entra() throws Exception {
        scrivi(LOGIN, "admin", "admin");
        clic(LOGIN, "LOGIN");
        attendiChiusura(LOGIN);
    }

    private static void aggiungi(String... valori) throws Exception {
        clic(PRINCIPALE, "Nuovo");
        scrivi(EDITOR, valori);
        clic(EDITOR, "Salva");
        attendiChiusura(EDITOR);
    }

    private static void chiudiErrore(String messaggioAtteso) throws Exception {
        assertEquals(messaggioAtteso, leggiMessaggio(ERRORE));
        clic(ERRORE, UIManager.getString("OptionPane.okButtonText"));
        attendiChiusura(ERRORE);
    }
}
