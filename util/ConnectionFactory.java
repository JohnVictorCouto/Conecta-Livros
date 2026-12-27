package util;

import  java.sql.Connection;
import  java.sql.DriverManager;
import  java.sql.PreparedStatement;
import  java.sql.ResultSet;
import  java.sql.SQLException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

/**
 * Centraliza a abertura de conexões JDBC e o fechamento dos recursos
 * associados, mantendo os detalhes de acesso ao banco fora das telas.
 */
public class ConnectionFactory {

    private static final String DEFAULT_URL =
        "jdbc:mysql://localhost:3306/conecta_livros?useUnicode=true&characterEncoding=UTF-8&serverTimezone=UTC";
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";
    private static volatile HikariDataSource dataSource;

    private static HikariDataSource dataSource() throws SQLException {
        HikariDataSource existing = dataSource;
        if (existing != null && !existing.isClosed()) return existing;
        synchronized (ConnectionFactory.class) {
            if (dataSource != null && !dataSource.isClosed()) return dataSource;
            String url = configuracao("DB_URL", "db.url", DEFAULT_URL);
            String user = configuracao("DB_USER", "db.user", null);
            String password = configuracao("DB_PASSWORD", "db.password", null);
            if (user == null || password == null) {
                throw new SQLException("Configure DB_USER e DB_PASSWORD no ambiente ou no config.properties do servidor.");
            }
            HikariConfig config = new HikariConfig();
            config.setJdbcUrl(url);
            config.setUsername(user);
            config.setPassword(password);
            config.setDriverClassName(DRIVER);
            config.setMaximumPoolSize(10);
            config.setMinimumIdle(2);
            config.setConnectionTimeout(10_000);
            config.setIdleTimeout(300_000);
            config.setMaxLifetime(1_800_000);
            config.setPoolName("conecta-livros");
            dataSource = new HikariDataSource(config);
            return dataSource;
        }
    }

    /**
     * Abre uma conexão JDBC usando configuração de sistema, ambiente ou padrão.
     * A conexão é devolvida com transações manuais para os DAOs confirmarem
     * operações compostas de forma explícita.
     * @return conexão pronta para uso
     * @throws SQLException se o driver, a conexão ou a configuração falhar
     */
    public static Connection getConnection() throws SQLException {
        HikariDataSource pool = dataSource();
        Connection conn = pool.getConnection();
        try {
            conn.setAutoCommit(false);
            return conn;
        } catch (SQLException e) {
            fecharSilenciosamente(conn);
            throw e;
        }
    }

    private static String configuracao(String variavel, String propriedade, String padrao) {
        String valor = System.getProperty(propriedade);
        if (valor == null || valor.isBlank()) {
            valor = System.getenv(variavel);
        }
        if (valor == null || valor.isBlank()) {
            valor = lerArquivoConfiguracao(variavel);
        }
        return valor == null || valor.isBlank() ? padrao : valor;
    }

    private static String lerArquivoConfiguracao(String chave) {
        Path arquivo = Paths.get("config.properties");
        if (!Files.isRegularFile(arquivo)) return null;
        Properties propriedades = new Properties();
        try (InputStream entrada = Files.newInputStream(arquivo)) {
            propriedades.load(entrada);
            return propriedades.getProperty(chave);
        } catch (IOException e) {
            throw new IllegalStateException("Não foi possível ler config.properties do servidor.", e);
        }
    }

    /** Fecha uma conexão, ignorando a referência nula.
     * @param conn conexão a encerrar
     */
    public static void closeConnection(Connection conn) {
        fecharSilenciosamente(conn);
    }

    public static void closePool() {
        HikariDataSource pool = dataSource;
        dataSource = null;
        if (pool != null) pool.close();
    }

    /** Fecha primeiro a instrução e depois a conexão.
     * @param conn conexão associada
     * @param stmt instrução preparada a encerrar
     */
    public static void closeConnection(Connection conn, PreparedStatement stmt) {
        fecharSilenciosamente(stmt);
        fecharSilenciosamente(conn);
    }

    /** Fecha o conjunto de resultados, a instrução e a conexão nessa ordem.
     * @param conn conexão associada
     * @param stmt instrução preparada associada
     * @param rs conjunto de resultados associado
     */
    public static void closeConnection(Connection conn, PreparedStatement stmt, ResultSet rs) {
        fecharSilenciosamente(rs);
        fecharSilenciosamente(stmt);
        fecharSilenciosamente(conn);
    }

    private static void fecharSilenciosamente(AutoCloseable recurso) {
        if (recurso == null) return;
        try {
            recurso.close();
        } catch (Exception e) {
            System.err.println("Erro ao fechar recurso do banco de dados: " + e.getMessage());
        }
    }
}