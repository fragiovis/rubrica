package rubrica.persistenza;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Legge le credenziali dal file .properties e apre le connessioni a MySQL. */
public class Database {

    private static final String FILE_CREDENZIALI = "credenziali_database.properties";
    private static final String NOME_DATABASE = "rubrica";

    private final String url;
    private final String username;
    private final String password;

    public Database() throws IOException {
        this(NOME_DATABASE);
    }

    /** Permette di usare un altro database sullo stesso server, per esempio quello dei test. */
    public Database(String nomeDatabase) throws IOException {
        Properties credenziali = new Properties();
        try (InputStream in = new FileInputStream(trovaFileCredenziali())) {
            credenziali.load(in);
        }
        username = leggi(credenziali, "username");
        password = leggi(credenziali, "password");
        url = "jdbc:mysql://" + leggi(credenziali, "ip-server-mysql")
                + ":" + leggi(credenziali, "porta")
                + "/" + nomeDatabase;
    }

    public Connection apriConnessione() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    private static String leggi(Properties credenziali, String chiave) throws IOException {
        String valore = credenziali.getProperty(chiave);
        if (valore == null) {
            throw new IOException("Nel file " + FILE_CREDENZIALI + " manca la voce \"" + chiave + "\".");
        }
        return valore.trim();
    }

    /**
     * Cerca il file accanto a Rubrica.jar e poi nella cartella corrente. Con il doppio clic
     * la cartella corrente dipende dal sistema operativo, quindi da sola non basta.
     */
    private static File trovaFileCredenziali() throws IOException {
        File accantoAlJar;
        try {
            File jar = new File(Database.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            accantoAlJar = new File(jar.getParentFile(), FILE_CREDENZIALI);
        } catch (URISyntaxException e) {
            throw new IOException("Percorso del programma non valido.", e);
        }
        if (accantoAlJar.isFile()) {
            return accantoAlJar;
        }
        File cartellaCorrente = new File(FILE_CREDENZIALI);
        if (cartellaCorrente.isFile()) {
            return cartellaCorrente;
        }
        throw new FileNotFoundException("File non trovato: " + accantoAlJar);
    }
}
