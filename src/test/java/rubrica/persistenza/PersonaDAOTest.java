package rubrica.persistenza;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.SQLException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import rubrica.DatabaseDiProva;
import rubrica.dominio.Persona;

class PersonaDAOTest {

    private PersonaDAO dao;

    @BeforeEach
    void prepara() throws Exception {
        dao = new PersonaDAO(DatabaseDiProva.crea());
    }

    @AfterEach
    void pulisci() throws Exception {
        DatabaseDiProva.elimina();
    }

    @Test
    void allInizioNonCiSonoPersone() throws Exception {
        assertTrue(dao.leggiTutte().isEmpty());
    }

    @Test
    void inserisceERileggeTuttiICampi() throws Exception {
        Persona persona = new Persona(0, "Niccolò", "D'Amico; jr", "via è 5", "0012", 99);

        dao.inserisci(persona);

        Persona letta = dao.leggiTutte().get(0);
        assertTrue(persona.getId() > 0, "l'id deve essere assegnato dal database");
        assertEquals(persona.getId(), letta.getId());
        assertEquals("Niccolò", letta.getNome());
        assertEquals("D'Amico; jr", letta.getCognome());
        assertEquals("via è 5", letta.getIndirizzo());
        assertEquals("0012", letta.getTelefono());
        assertEquals(99, letta.getEta());
    }

    @Test
    void aggiornaSoloLaPersonaIndicata() throws Exception {
        Persona steve = new Persona(0, "Steve", "Jobs", "via Cupertino 13", "0612344", 56);
        Persona bill = new Persona(0, "Bill", "Gates", "via Redmond 10", "06688989", 60);
        dao.inserisci(steve);
        dao.inserisci(bill);

        bill.setTelefono("999");
        dao.aggiorna(bill);

        assertEquals("0612344", dao.leggiTutte().get(0).getTelefono());
        assertEquals("999", dao.leggiTutte().get(1).getTelefono());
    }

    @Test
    void aggiornareUnaPersonaEliminataDaErrore() throws Exception {
        Persona persona = new Persona(0, "Steve", "Jobs", "via Cupertino 13", "0612344", 56);
        dao.inserisci(persona);
        dao.elimina(persona);

        assertThrows(SQLException.class, () -> dao.aggiorna(persona));
    }
}
