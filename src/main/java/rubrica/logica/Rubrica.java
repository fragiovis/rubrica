package rubrica.logica;

import java.sql.SQLException;
import java.util.Vector;

import rubrica.dominio.Persona;
import rubrica.persistenza.PersonaDAO;

/**
 * La lista dei contatti in memoria, tenuta allineata al database.
 * Ogni operazione scrive prima sul database: se fallisce, la lista resta com'era.
 */
public class Rubrica {

    private final PersonaDAO personaDAO;
    private final Vector<Persona> persone;

    public Rubrica(PersonaDAO personaDAO) throws SQLException {
        this.personaDAO = personaDAO;
        this.persone = personaDAO.leggiTutte();
    }

    public int numeroPersone() {
        return persone.size();
    }

    public Persona getPersona(int indice) {
        return persone.get(indice);
    }

    /** Aggiunge la persona se è nuova (id 0), altrimenti sostituisce quella con lo stesso id. */
    public void salva(Persona persona) throws SQLException {
        if (persona.getId() == 0) {
            personaDAO.inserisci(persona);
            persone.add(persona);
            return;
        }
        personaDAO.aggiorna(persona);
        for (int i = 0; i < persone.size(); i++) {
            if (persone.get(i).getId() == persona.getId()) {
                persone.set(i, persona);
                return;
            }
        }
    }

    public void elimina(Persona persona) throws SQLException {
        personaDAO.elimina(persona);
        persone.remove(persona);
    }
}
