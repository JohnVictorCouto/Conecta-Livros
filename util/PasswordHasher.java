package util;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import org.bouncycastle.crypto.generators.Argon2BytesGenerator;
import org.bouncycastle.crypto.params.Argon2Parameters;

public final class PasswordHasher {
    private static final int SALT_LENGTH = 16;
    private static final int HASH_LENGTH = 32;
    private static final int MEMORY_KIB = 65_536;
    private static final int ITERATIONS = 3;
    private static final int PARALLELISM = 1;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordHasher() {}

    public static String hash(char[] password) {
        if (password == null || password.length == 0) {
            throw new IllegalArgumentException("A senha não pode estar vazia.");
        }
        byte[] bytes = utf8(password);
        byte[] salt = new byte[SALT_LENGTH];
        RANDOM.nextBytes(salt);
        try {
            byte[] hash = derive(bytes, salt);
            return "$argon2id$v=19$m=" + MEMORY_KIB + ",t=" + ITERATIONS + ",p=" + PARALLELISM + "$"
                + Base64.getEncoder().withoutPadding().encodeToString(salt) + "$"
                + Base64.getEncoder().withoutPadding().encodeToString(hash);
        } finally {
            java.util.Arrays.fill(bytes, (byte) 0);
        }
    }

    public static boolean verify(char[] password, String encoded) {
        if (password == null || encoded == null) return false;
        if (!encoded.startsWith("$argon2id$")) return false;
        try {
            String[] parts = encoded.split("\\$");
            if (parts.length != 6) return false;
            String version = parts[2];
            String[] parameters = parts[3].split(",");
            int memory = 0;
            int iterations = 0;
            int parallelism = 0;
            for (String parameter : parameters) {
                String[] keyValue = parameter.split("=", 2);
                if (keyValue.length != 2) return false;
                switch (keyValue[0]) {
                    case "m" -> memory = Integer.parseInt(keyValue[1]);
                    case "t" -> iterations = Integer.parseInt(keyValue[1]);
                    case "p" -> parallelism = Integer.parseInt(keyValue[1]);
                    default -> { }
                }
            }
            if (!"v=19".equals(version) || memory < 8_192 || memory > 262_144
                || iterations < 1 || iterations > 10 || parallelism < 1 || parallelism > 8) {
                return false;
            }
            byte[] salt = Base64.getDecoder().decode(parts[4]);
            byte[] expected = Base64.getDecoder().decode(parts[5]);
            byte[] suppliedBytes = utf8(password);
            try {
                byte[] actual = derive(suppliedBytes, salt, memory, iterations, parallelism, expected.length);
                return MessageDigest.isEqual(actual, expected);
            } finally {
                java.util.Arrays.fill(suppliedBytes, (byte) 0);
            }
        } catch (RuntimeException ex) {
            return false;
        }
    }

    private static byte[] derive(byte[] password, byte[] salt) {
        return derive(password, salt, MEMORY_KIB, ITERATIONS, PARALLELISM, HASH_LENGTH);
    }

    private static byte[] derive(byte[] password, byte[] salt, int memory, int iterations,
                                 int parallelism, int hashLength) {
        Argon2Parameters parameters = new Argon2Parameters.Builder(Argon2Parameters.ARGON2_id)
            .withVersion(Argon2Parameters.ARGON2_VERSION_13)
            .withMemoryAsKB(memory)
            .withIterations(iterations)
            .withParallelism(parallelism)
            .withSalt(salt)
            .build();
        byte[] hash = new byte[hashLength];
        Argon2BytesGenerator generator = new Argon2BytesGenerator();
        generator.init(parameters);
        generator.generateBytes(password, hash);
        return hash;
    }

    private static byte[] utf8(char[] password) {
        CharBuffer charBuffer = CharBuffer.wrap(password);
        ByteBuffer byteBuffer = StandardCharsets.UTF_8.encode(charBuffer);
        byte[] bytes = new byte[byteBuffer.remaining()];
        byteBuffer.get(bytes);
        return bytes;
    }
}
