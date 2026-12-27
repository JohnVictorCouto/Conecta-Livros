import org.junit.jupiter.api.Test;
import util.PasswordHasher;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordHasherTest {
    @Test
    void hashesAndVerifiesPasswordWithArgon2id() {
        char[] password = "senha-local-123".toCharArray();
        String encoded = PasswordHasher.hash(password);

        assertTrue(encoded.startsWith("$argon2id$"));
        assertTrue(PasswordHasher.verify("senha-local-123".toCharArray(), encoded));
        assertFalse(PasswordHasher.verify("senha-incorreta".toCharArray(), encoded));
    }

    @Test
    void rejectsMalformedHashes() {
        assertFalse(PasswordHasher.verify("senha".toCharArray(), "texto-invalido"));
        assertFalse(PasswordHasher.verify("senha".toCharArray(), "$argon2id$invalido"));
    }
}
