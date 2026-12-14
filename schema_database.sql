-- Crea il database della rubrica. Si può rilanciare senza perdere i dati già presenti.

CREATE DATABASE IF NOT EXISTS rubrica CHARACTER SET utf8mb4;

USE rubrica;

CREATE TABLE IF NOT EXISTS persone (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    nome      VARCHAR(100) NOT NULL,
    cognome   VARCHAR(100) NOT NULL,
    indirizzo VARCHAR(255) NOT NULL,
    telefono  VARCHAR(30)  NOT NULL,
    eta       INT          NOT NULL
);

-- password contiene un hash (iterazioni:salt:hash), non la password in chiaro.
CREATE TABLE IF NOT EXISTS utenti (
    username VARCHAR(50)  PRIMARY KEY,
    password VARCHAR(255) NOT NULL
);

-- Utente di prova: username "admin", password "admin".
INSERT IGNORE INTO utenti (username, password)
VALUES ('admin', '600000:eJOUbGUn6W0KmHr5KVywoQ==:5LP8Cpd97tvdw9LIIAJ34EY7JFe/iFmnHYAW6TFNjNo=');
