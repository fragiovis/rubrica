package rubrica.logica;

import java.sql.SQLException;

import rubrica.dominio.Utente;
import rubrica.persistenza.UtenteDAO;

/** Controlla le credenziali di chi accede al software. */
public class Autenticazione {

    private final UtenteDAO utenteDAO;

    public Autenticazione(UtenteDAO utenteDAO) {
        this.utenteDAO = utenteDAO;
    }

    public boolean login(String username, char[] password) throws SQLException {
        Utente utente = utenteDAO.cerca(username);
        return utente != null && Password.verifica(password, utente.getPassword());
    }
}
