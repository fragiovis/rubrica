package rubrica.interfaccia;

import javax.swing.table.AbstractTableModel;

import rubrica.dominio.Persona;
import rubrica.logica.Rubrica;

/** Collega la JTable alla rubrica: una riga per persona, con nome, cognome e telefono. */
class ModelloTabellaPersone extends AbstractTableModel {

    private static final String[] COLONNE = {"Nome", "Cognome", "Telefono"};

    private final Rubrica rubrica;

    ModelloTabellaPersone(Rubrica rubrica) {
        this.rubrica = rubrica;
    }

    @Override
    public int getRowCount() {
        return rubrica.numeroPersone();
    }

    @Override
    public int getColumnCount() {
        return COLONNE.length;
    }

    @Override
    public String getColumnName(int colonna) {
        return COLONNE[colonna];
    }

    @Override
    public Object getValueAt(int riga, int colonna) {
        Persona persona = rubrica.getPersona(riga);
        switch (colonna) {
            case 0:
                return persona.getNome();
            case 1:
                return persona.getCognome();
            default:
                return persona.getTelefono();
        }
    }
}
