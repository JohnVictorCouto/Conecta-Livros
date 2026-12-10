package server;

import util.ConnectionFactory;
import util.CryptoAES;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Autentica contas ADMIN e de usuários e coordena as regras de cadastro.
 * A validação e a persistência das credenciais são executadas exclusivamente no Servidor.
 */
interface AccountAuthService {
    boolean authenticate(String username, String password) throws Exception;
    void registerAccount(String username, String email, String password) throws Exception;
    void validateRegistration(String username, String email, String password);
    void ensureAccountAvailable(String username, String email) throws Exception;
    boolean accountActive(String username) throws Exception;
    java.util.List<model.AdminAccount> listAccounts() throws Exception;
    void createAccount(String username, String email, String password) throws Exception;
    void setAccountActive(long id, boolean active) throws Exception;
    void changePassword(long id, String password) throws Exception;
    boolean accountExistsByEmail(String email) throws Exception;
    boolean resetPasswordByEmail(String email, String password) throws Exception;
}

final class AdminAuthService implements AccountAuthService {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private final File keyFile;

    AdminAuthService() throws Exception {
        keyFile = keyFilePath().toFile();
        ensureEncryptionKey();
    }

    @Override
    public boolean authenticate(String username, String password) throws Exception {
        if (username == null || password == null) return false;
        byte[] encrypted = null;
        boolean active = false;
        boolean adminAccountFound = false;
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                 "SELECT password_ciphertext, active FROM admin_account WHERE id = 1 AND username = ?")) {
            statement.setString(1, username.trim());
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    encrypted = result.getBytes("password_ciphertext");
                    active = result.getBoolean("active");
                    adminAccountFound = true;
                }
            }
            connection.commit();
        }
        if (adminAccountFound && active && encrypted != null && senhaIgual(encrypted, password)) return true;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                 "SELECT password_ciphertext, active FROM app_account WHERE username = ?")) {
            statement.setString(1, username.trim());
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    connection.commit();
                    return false;
                }
                encrypted = result.getBytes("password_ciphertext");
                active = result.getBoolean("active");
            }
            connection.commit();
        }
        return active && encrypted != null && senhaIgual(encrypted, password);
    }

    private boolean senhaIgual(byte[] encrypted, String password) throws Exception {
        CryptoAES crypto = new CryptoAES();
        crypto.geraDecifra(encrypted, keyFile);
        byte[] actual = crypto.getTextoDecifrado();
        byte[] supplied = password.getBytes(StandardCharsets.UTF_8);
        try {
            // A comparação não revela o prefixo coincidente; os buffers são apagados logo depois.
            return MessageDigest.isEqual(actual, supplied);
        } finally {
            java.util.Arrays.fill(actual, (byte) 0);
            java.util.Arrays.fill(supplied, (byte) 0);
        }
    }

    @Override
    public void registerAccount(String username, String email, String password) throws Exception {
        validateRegistration(username, email, password);
        String normalizedUsername = username == null ? "" : username.trim();
        String normalizedEmail = email == null ? "" : email.trim();
        byte[] plainPassword = password.getBytes(StandardCharsets.UTF_8);
        if (plainPassword.length > 479) {
            java.util.Arrays.fill(plainPassword, (byte) 0);
            throw new IllegalArgumentException("A senha excede o tamanho máximo permitido.");
        }
        CryptoAES crypto = new CryptoAES();
        try {
            crypto.geraCifra(plainPassword, keyFile);
        } finally {
            java.util.Arrays.fill(plainPassword, (byte) 0);
        }
        byte[] encrypted = crypto.getTextoCifrado();
        try (Connection connection = ConnectionFactory.getConnection()) {
            // Bloqueia a linha única da conta ADMIN durante a checagem para evitar conflito de identidade.
            try (PreparedStatement adminCheck = connection.prepareStatement(
                    "SELECT username FROM admin_account WHERE id = 1 FOR UPDATE");
                 ResultSet admin = adminCheck.executeQuery()) {
                if (admin.next() && normalizedUsername.equalsIgnoreCase(admin.getString("username"))) {
                    throw new IllegalArgumentException("Esse usuário já está cadastrado.");
                }
            }
            try (PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO app_account (username, email, password_ciphertext, active) VALUES (?, ?, ?, TRUE)")) {
                statement.setString(1, normalizedUsername);
                statement.setString(2, normalizedEmail);
                statement.setBytes(3, encrypted);
                statement.executeUpdate();
            }
            connection.commit();
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) {
                throw new IllegalArgumentException("Usuário ou e-mail já cadastrado.");
            }
            throw ex;
        } finally {
            java.util.Arrays.fill(encrypted, (byte) 0);
        }
    }

    @Override
    public void validateRegistration(String username, String email, String password) {
        String normalizedUsername = username == null ? "" : username.trim();
        String normalizedEmail = email == null ? "" : email.trim();
        if (normalizedUsername.isEmpty() || normalizedUsername.length() > 80) {
            throw new IllegalArgumentException("O usuário deve ter entre 1 e 80 caracteres.");
        }
        if (normalizedEmail.length() > 254 || !EMAIL_PATTERN.matcher(normalizedEmail).matches()) {
            throw new IllegalArgumentException("Informe um e-mail válido com até 254 caracteres.");
        }
        if (password == null || password.length() < 8 || password.length() > 256) {
            throw new IllegalArgumentException("A senha deve ter entre 8 e 256 caracteres.");
        }
        byte[] passwordBytes = password.getBytes(StandardCharsets.UTF_8);
        try {
            if (passwordBytes.length > 479) {
                throw new IllegalArgumentException("A senha excede o tamanho máximo permitido.");
            }
        } finally {
            java.util.Arrays.fill(passwordBytes, (byte) 0);
        }
    }

    @Override
    public void ensureAccountAvailable(String username, String email) throws SQLException {
        String normalizedUsername = username.trim();
        String normalizedEmail = email.trim();
        try (Connection connection = ConnectionFactory.getConnection()) {
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT username FROM admin_account WHERE id = 1");
                 ResultSet result = statement.executeQuery()) {
                if (result.next() && normalizedUsername.equalsIgnoreCase(result.getString("username"))) {
                    throw new IllegalArgumentException("Esse usuário já está cadastrado.");
                }
            }
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT 1 FROM app_account WHERE username = ? OR email = ? LIMIT 1")) {
                statement.setString(1, normalizedUsername);
                statement.setString(2, normalizedEmail);
                try (ResultSet result = statement.executeQuery()) {
                    if (result.next()) {
                        throw new IllegalArgumentException("Usuário ou e-mail já cadastrado.");
                    }
                }
            }
            connection.commit();
        }
    }

    @Override
    public boolean accountActive(String username) throws SQLException {
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                 "SELECT active FROM admin_account WHERE id = 1 AND username = ?")) {
            statement.setString(1, username);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    boolean active = result.getBoolean("active");
                    connection.commit();
                    return active;
                }
            }
        }
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                 "SELECT active FROM app_account WHERE username = ?")) {
            statement.setString(1, username);
            try (ResultSet result = statement.executeQuery()) {
                boolean active = result.next() && result.getBoolean("active");
                connection.commit();
                return active;
            }
        }
    }

    @Override
    public List<model.AdminAccount> listAccounts() throws SQLException {
        List<model.AdminAccount> accounts = new ArrayList<>();
        try (Connection connection = ConnectionFactory.getConnection()) {
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT id, username, active FROM admin_account");
                 ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    model.AdminAccount account = new model.AdminAccount();
                    account.setId(result.getLong("id"));
                    account.setUsername(result.getString("username"));
                    account.setActive(result.getBoolean("active"));
                    account.setPrimaryAdmin(true);
                    accounts.add(account);
                }
            }
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT id, username, email, active FROM app_account ORDER BY username");
                 ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    model.AdminAccount account = new model.AdminAccount();
                    account.setId(1_000_000_000L + result.getLong("id"));
                    account.setUsername(result.getString("username"));
                    account.setEmail(result.getString("email"));
                    account.setActive(result.getBoolean("active"));
                    account.setPrimaryAdmin(false);
                    accounts.add(account);
                }
            }
            connection.commit();
        }
        return accounts;
    }

    @Override
    public void createAccount(String username, String email, String password) throws Exception {
        registerAccount(username, email, password);
    }

    @Override
    public void setAccountActive(long id, boolean active) throws SQLException {
        if (id == 1) {
            if (!active) throw new IllegalArgumentException("A conta administrativa principal não pode ser desativada.");
            return;
        }
        long appId = id >= 1_000_000_000L ? id - 1_000_000_000L : id;
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                 "UPDATE app_account SET active = ? WHERE id = ?")) {
            statement.setBoolean(1, active);
            statement.setLong(2, appId);
            if (statement.executeUpdate() != 1) {
                throw new IllegalArgumentException("Conta administrativa não encontrada.");
            }
            connection.commit();
        }
    }

    @Override
    public void changePassword(long id, String password) throws Exception {
        if (password == null || password.length() < 8 || password.length() > 256) {
            throw new IllegalArgumentException("A senha deve ter entre 8 e 256 caracteres.");
        }
        byte[] plainPassword = password.getBytes(StandardCharsets.UTF_8);
        CryptoAES crypto = new CryptoAES();
        try {
            crypto.geraCifra(plainPassword, keyFile);
        } finally {
            java.util.Arrays.fill(plainPassword, (byte) 0);
        }
        byte[] encrypted = crypto.getTextoCifrado();
        try (Connection connection = ConnectionFactory.getConnection()) {
            PreparedStatement statement;
            if (id == 1) {
                statement = connection.prepareStatement(
                    "UPDATE admin_account SET password_ciphertext = ? WHERE id = 1");
                statement.setBytes(1, encrypted);
            } else {
                long appId = id >= 1_000_000_000L ? id - 1_000_000_000L : id;
                statement = connection.prepareStatement(
                    "UPDATE app_account SET password_ciphertext = ? WHERE id = ?");
                statement.setBytes(1, encrypted);
                statement.setLong(2, appId);
            }
            try (statement) {
                if (statement.executeUpdate() != 1) {
                    throw new IllegalArgumentException("Conta administrativa não encontrada.");
                }
            }
            connection.commit();
        } finally {
            java.util.Arrays.fill(encrypted, (byte) 0);
        }
    }

    @Override
    public boolean accountExistsByEmail(String email) throws SQLException {
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                 "SELECT 1 FROM app_account WHERE LOWER(email) = LOWER(?) AND active = TRUE LIMIT 1")) {
            statement.setString(1, email.trim());
            try (ResultSet result = statement.executeQuery()) {
                boolean exists = result.next();
                connection.commit();
                return exists;
            }
        }
    }

    @Override
    public boolean resetPasswordByEmail(String email, String password) throws Exception {
        if (password == null || password.length() < 8 || password.length() > 256) {
            throw new IllegalArgumentException("A senha deve ter entre 8 e 256 caracteres.");
        }
        byte[] plainPassword = password.getBytes(StandardCharsets.UTF_8);
        if (plainPassword.length > 479) {
            java.util.Arrays.fill(plainPassword, (byte) 0);
            throw new IllegalArgumentException("A senha excede o tamanho máximo permitido.");
        }
        CryptoAES crypto = new CryptoAES();
        try {
            crypto.geraCifra(plainPassword, keyFile);
        } finally {
            java.util.Arrays.fill(plainPassword, (byte) 0);
        }
        byte[] encrypted = crypto.getTextoCifrado();
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                 "UPDATE app_account SET password_ciphertext = ? "
                     + "WHERE LOWER(email) = LOWER(?) AND active = TRUE")) {
            statement.setBytes(1, encrypted);
            statement.setString(2, email.trim());
            boolean updated = statement.executeUpdate() == 1;
            connection.commit();
            return updated;
        } finally {
            java.util.Arrays.fill(encrypted, (byte) 0);
        }
    }

    private void ensureEncryptionKey() throws Exception {
        if (keyFile.isFile()) return;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                 "SELECT (SELECT COUNT(*) FROM admin_account) + (SELECT COUNT(*) FROM app_account)");
             ResultSet result = statement.executeQuery()) {
            result.next();
            if (result.getInt(1) > 0) {
                throw new IllegalStateException(
                    "A chave AES não foi encontrada em "
                        + keyFile.getAbsolutePath()
                        + ". Restaure o arquivo da chave para manter o acesso às contas existentes.");
            }
            connection.commit();
        }

        Path parent = keyFile.toPath().getParent();
        if (parent != null) Files.createDirectories(parent);
        new CryptoAES().geraChave(keyFile);
        System.out.println("Chave AES criada. Cadastre a primeira conta pelo Cliente.");
    }

    private static Path keyFilePath() {
        String configured = System.getenv("ADMIN_AES_KEY_FILE");
        if (configured == null || configured.isBlank()) {
            configured = System.getProperty("admin.aes.keyFile");
        }
        if (configured == null || configured.isBlank()) {
            configured = Paths.get(System.getProperty("user.home"), ".conecta-livros", "admin.key").toString();
        }
        return Paths.get(configured).toAbsolutePath().normalize();
    }
}
