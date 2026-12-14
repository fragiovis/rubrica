package rubrica.persistenza;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Vector;

import rubrica.dominio.Persona;

/** Operazioni sulla tabella "persone". */
public class PersonaDAO {

    private final Database database;

    public PersonaDAO(Database database) {
        this.database = database;
    }

    public Vector<Persona> leggiTutte() throws SQLException {
        String sql = "SELECT id, nome, cognome, indirizzo, telefono, eta FROM persone ORDER BY id";
        Vector<Persona> persone = new Vector<>();
        try (Connection c = database.apriConnessione();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                persone.add(new Persona(
                        rs.getInt("id"),
                        rs.getString("nome"),
                        rs.getString("cognome"),
                        rs.getString("indirizzo"),
                        rs.getString("telefono"),
                        rs.getInt("eta")));
            }
        }
        return persone;
    }

    /** Inserisce la persona e le assegna l'id generato dal database. */
    public void inserisci(Persona persona) throws SQLException {
        String sql = "INSERT INTO persone (nome, cognome, indirizzo, telefono, eta) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = database.apriConnessione();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            impostaDati(ps, persona);
            ps.executeUpdate();
            try (ResultSet chiavi = ps.getGeneratedKeys()) {
                chiavi.next();
                persona.setId(chiavi.getInt(1));
            }
        }
    }

    public void aggiorna(Persona persona) throws SQLException {
        String sql = "UPDATE persone SET nome = ?, cognome = ?, indirizzo = ?, telefono = ?, eta = ? WHERE id = ?";
        try (Connection c = database.apriConnessione();
             PreparedStatement ps = c.prepareStatement(sql)) {
            impostaDati(ps, persona);
            ps.setInt(6, persona.getId());
            if (ps.executeUpdate() == 0) {
                throw new SQLException("La persona non esiste più nel database.");
            }
        }
    }

    public void elimina(Persona persona) throws SQLException {
        try (Connection c = database.apriConnessione();
             PreparedStatement ps = c.prepareStatement("DELETE FROM persone WHERE id = ?")) {
            ps.setInt(1, persona.getId());
            ps.executeUpdate();
        }
    }

    private static void impostaDati(PreparedStatement ps, Persona persona) throws SQLException {
        ps.setString(1, persona.getNome());
        ps.setString(2, persona.getCognome());
        ps.setString(3, persona.getIndirizzo());
        ps.setString(4, persona.getTelefono());
        ps.setInt(5, persona.getEta());
    }
}
