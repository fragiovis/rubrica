package rubrica.logica;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import rubrica.DatabaseDiProva;
import rubrica.persistenza.UtenteDAO;

class AutenticazioneTest {

    private static Autenticazione autenticazione;

    @BeforeAll
    static void prepara() throws Exception {
        autenticazione = new Autenticazione(new UtenteDAO(DatabaseDiProva.crea()));
    }

    @AfterAll
    static void pulisci() throws Exception {
        DatabaseDiProva.elimina();
    }

    @Test
    void credenzialiCorrette() throws Exception {
        assertTrue(autenticazione.login("admin", "admin".toCharArray()));
    }

    @Test
    void passwordErrata() throws Exception {
        assertFalse(autenticazione.login("admin", "sbagliata".toCharArray()));
    }

    @Test
    void utenteInesistente() throws Exception {
        assertFalse(autenticazione.login("nessuno", "admin".toCharArray()));
    }

    @Test
    void sqlInjectionNonFunziona() throws Exception {
        assertFalse(autenticazione.login("' OR '1'='1", "admin".toCharArray()));
    }
}
