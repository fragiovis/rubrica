package rubrica.dominio;

/** Un utente che può accedere al software. */
public class Utente {

    private final String username;
    /** Hash della password (vedi {@link rubrica.logica.Password}), mai la password in chiaro. */
    private final String password;

    public Utente(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }
}
