# Rubrica

Rubrica telefonica in Java: interfaccia Swing, accesso con login e dati salvati su MySQL tramite JDBC.

## Installazione

Servono Java 8 o superiore e un server MySQL attivo.

1. Decomprimere `Rubrica.zip`.
2. Inserire le credenziali del proprio MySQL in `credenziali_database.properties`, che deve restare nella stessa cartella di `Rubrica.jar`.
3. Creare il database: `mysql -u root -p < schema_database.sql`
4. Avviare `Rubrica.jar` con un doppio clic, oppure con `java -jar Rubrica.jar`.

Utente di prova: `admin`, password `admin`.

## Aggiungere un utente

Nel database si salva solo l'hash della password, che si calcola così:

```
java -cp Rubrica.jar rubrica.logica.Password <password>
```

Il risultato va inserito nella tabella `utenti`:

```sql
INSERT INTO rubrica.utenti (username, password) VALUES ('mario', '<hash>');
```

## Sviluppo

Per lavorare sul codice serve un JDK da 17 in su. Alla prima esecuzione copiare `credenziali_database.properties.esempio` in `credenziali_database.properties` e inserire le proprie credenziali.

- `./gradlew run` avvia il programma
- `./gradlew test` esegue i test automatici. Serve MySQL attivo: usano il database `rubrica_test`, creato e cancellato da soli, e aprono per qualche secondo le finestre del programma
- `./gradlew pacchetto` crea `build/distributions/Rubrica.zip`, l'archivio da consegnare

## Struttura

| Package | Contenuto |
|---|---|
| `rubrica.dominio` | `Persona` e `Utente` |
| `rubrica.persistenza` | connessione a MySQL e accesso alle tabelle (DAO) |
| `rubrica.logica` | lista dei contatti, autenticazione, hash delle password |
| `rubrica.interfaccia` | finestre Swing: login, principale, editor-persona |
