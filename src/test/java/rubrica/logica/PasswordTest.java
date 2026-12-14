package rubrica.logica;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PasswordTest {

    @Test
    void accettaSoloLaPasswordGiusta() {
        String hash = Password.calcolaHash("segreta".toCharArray());

        assertTrue(Password.verifica("segreta".toCharArray(), hash));
        assertFalse(Password.verifica("Segreta".toCharArray(), hash));
        assertFalse(Password.verifica("".toCharArray(), hash));
    }

    @Test
    void laStessaPasswordProduceHashDiversi() {
        assertNotEquals(
                Password.calcolaHash("segreta".toCharArray()),
                Password.calcolaHash("segreta".toCharArray()));
    }

    @Test
    void lHashNonContieneLaPassword() {
        assertFalse(Password.calcolaHash("segreta".toCharArray()).contains("segreta"));
    }
}
