package rubrica.persistenza;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import rubrica.dominio.Utente;

/** Operazioni sulla tabella "utenti". */
public class UtenteDAO {

    private final Database database;

    public UtenteDAO(Database database) {
        this.database = database;
    }

    /** Restituisce l'utente con quello username, oppure null se non esiste. */
    public Utente cerca(String username) throws SQLException {
        String sql = "SELECT username, password FROM utenti WHERE username = ?";
        try (Connection c = database.apriConnessione();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new Utente(rs.getString("username"), rs.getString("password"));
            }
        }
    }
}
