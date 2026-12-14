package rubrica;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import rubrica.persistenza.Database;

/**
 * Database "rubrica_test", separato da quello vero: i test non toccano mai i contatti dell'utente.
 * Viene costruito con lo stesso schema_database.sql che si consegna, così anche lo script è provato.
 */
public class DatabaseDiProva {

    private static final String NOME = "rubrica_test";

    private DatabaseDiProva() {
    }

    public static Database crea() throws IOException, SQLException {
        String script = new String(Files.readAllBytes(Paths.get("schema_database.sql")), StandardCharsets.UTF_8)
                .replace("CREATE DATABASE IF NOT EXISTS rubrica ", "CREATE DATABASE " + NOME + " ")
                .replace("USE rubrica;", "USE " + NOME + ";");
        elimina();
        try (Connection c = connessioneAlServer(); Statement s = c.createStatement()) {
            for (String istruzione : script.split(";")) {
                if (!istruzione.trim().isEmpty()) {
                    s.execute(istruzione);
                }
            }
        }
        return new Database(NOME);
    }

    public static void elimina() throws IOException, SQLException {
        try (Connection c = connessioneAlServer(); Statement s = c.createStatement()) {
            s.execute("DROP DATABASE IF EXISTS " + NOME);
        }
    }

    /** information_schema esiste in ogni server MySQL: serve per collegarsi prima che ci sia rubrica_test. */
    private static Connection connessioneAlServer() throws IOException, SQLException {
        return new Database("information_schema").apriConnessione();
    }
}
