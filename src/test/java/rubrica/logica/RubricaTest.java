package rubrica.logica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.sql.SQLException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import rubrica.DatabaseDiProva;
import rubrica.dominio.Persona;
import rubrica.persistenza.PersonaDAO;

class RubricaTest {

    /** Più lungo dei 100 caratteri ammessi dalla colonna: MySQL rifiuta la scrittura. */
    private static final String NOME_TROPPO_LUNGO = new String(new char[101]).replace('\0', 'x');

    private PersonaDAO personaDAO;
    private Rubrica rubrica;

    @BeforeEach
    void prepara() throws Exception {
        personaDAO = new PersonaDAO(DatabaseDiProva.crea());
        rubrica = new Rubrica(personaDAO);
    }

    @AfterEach
    void pulisci() throws Exception {
        DatabaseDiProva.elimina();
    }

    @Test
    void unaPersonaNuovaFinisceInListaENelDatabase() throws Exception {
        rubrica.salva(persona(0, "Steve"));

        assertEquals(1, rubrica.numeroPersone());
        assertEquals("Steve", personaDAO.leggiTutte().get(0).getNome());
    }

    @Test
    void unaModificaSostituisceSenzaDuplicare() throws Exception {
        rubrica.salva(persona(0, "Steve"));
        rubrica.salva(persona(0, "Bill"));

        rubrica.salva(persona(rubrica.getPersona(0).getId(), "Stefano"));

        assertEquals(2, rubrica.numeroPersone());
        assertEquals("Stefano", rubrica.getPersona(0).getNome());
        assertEquals("Bill", rubrica.getPersona(1).getNome());
        assertEquals(2, personaDAO.leggiTutte().size());
    }

    @Test
    void eliminaSoloLaPersonaIndicata() throws Exception {
        rubrica.salva(persona(0, "Steve"));
        rubrica.salva(persona(0, "Bill"));
        rubrica.salva(persona(0, "Babbo"));

        rubrica.elimina(rubrica.getPersona(1));

        assertEquals(2, rubrica.numeroPersone());
        assertEquals("Steve", rubrica.getPersona(0).getNome());
        assertEquals("Babbo", rubrica.getPersona(1).getNome());
        assertEquals(2, personaDAO.leggiTutte().size());
    }

    @Test
    void unaNuovaRubricaRicaricaIContattiSalvati() throws Exception {
        rubrica.salva(persona(0, "Steve"));

        Rubrica dopoIlRiavvio = new Rubrica(personaDAO);

        assertEquals(1, dopoIlRiavvio.numeroPersone());
        assertEquals("Steve", dopoIlRiavvio.getPersona(0).getNome());
    }

    @Test
    void seIlDatabaseRifiutaLaListaNonCambia() throws Exception {
        rubrica.salva(persona(0, "Steve"));
        Persona originale = rubrica.getPersona(0);

        assertThrows(SQLException.class, () -> rubrica.salva(persona(0, NOME_TROPPO_LUNGO)));
        assertThrows(SQLException.class, () -> rubrica.salva(persona(originale.getId(), NOME_TROPPO_LUNGO)));

        assertEquals(1, rubrica.numeroPersone());
        assertSame(originale, rubrica.getPersona(0));
    }

    private static Persona persona(int id, String nome) {
        return new Persona(id, nome, "Rossi", "via Roma 1", "0612344", 30);
    }
}
