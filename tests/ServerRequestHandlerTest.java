package server;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ServerRequestHandlerTest {

    @Test
    void healthCheckIsAvailableWithoutAnAuthenticatedSession() {
        ServerRequestHandler handler = new ServerRequestHandler(null);

        Map<String, Object> response = handler.handle(Map.of("operation", "server.health"));

        assertEquals(Boolean.TRUE, response.get("ok"));
        assertEquals("online", response.get("data"));
    }

    @Test
    void serverPortMatchesRemoteClientDefault() {
        assertEquals(3305, Server.PORT);
    }

    @Test
    void catalogOperationsRequireAnAuthenticatedSession() {
        ServerRequestHandler handler = new ServerRequestHandler(null);

        Map<String, Object> response = handler.handle(Map.of(
            "operation", "livro.obterTodos", "arguments", java.util.List.of()));

        assertEquals(Boolean.FALSE, response.get("ok"));
        assertTrue(String.valueOf(response.get("error")).contains("Autenticação"));
        assertFalse(Boolean.TRUE.equals(response.get("data")));
    }

    @Test
    void administrativePasswordChangesStillRequireAuthentication() {
        ServerRequestHandler handler = new ServerRequestHandler(null);

        Map<String, Object> response = handler.handle(Map.of(
            "operation", "auth.account.changePassword",
            "arguments", java.util.List.of(1, "new-password")));

        assertEquals(Boolean.FALSE, response.get("ok"));
        assertTrue(String.valueOf(response.get("error")).contains("Autenticação"));
    }

    @Test
    void registrationCanStartWithoutAnAuthenticatedSession() {
        ServerRequestHandler handler = new ServerRequestHandler(null);

        Map<String, Object> response = handler.handle(Map.of(
            "operation", "auth.registration.begin",
            "arguments", java.util.List.of("reader", "reader@example.com")));

        assertEquals(Boolean.FALSE, response.get("ok"));
        assertEquals("Informe usuário, e-mail e senha.", response.get("error"));
    }

    @Test
    void verificationCodeAlwaysContainsEightDigits() {
        for (int attempt = 0; attempt < 100; attempt++) {
            assertTrue(ServerRequestHandler.generateVerificationCode().matches("\\d{8}"));
        }
    }

    @Test
    void registrationChallengeRemainsActiveUntilItsTenMinuteExpiration() {
        assertTrue(ServerRequestHandler.isRegistrationActive(1_000, 999));
        assertTrue(ServerRequestHandler.isRegistrationActive(1_000, 1_000));
        assertFalse(ServerRequestHandler.isRegistrationActive(1_000, 1_001));
    }

    @Test
    void verificationCanBeRequestedWithoutAnAuthenticatedSession() {
        ServerRequestHandler handler = new ServerRequestHandler(null);

        Map<String, Object> response = handler.handle(Map.of(
            "operation", "auth.registration.verify",
            "arguments", java.util.List.of("unknown-challenge", "12345678")));

        assertEquals(Boolean.FALSE, response.get("ok"));
        assertEquals("Não há uma verificação de cadastro ativa.", response.get("error"));
    }

    @Test
    void registrationCanBeCancelledWithoutAnAuthenticatedSession() {
        ServerRequestHandler handler = new ServerRequestHandler(null);

        Map<String, Object> response = handler.handle(Map.of(
            "operation", "auth.registration.cancel",
            "arguments", java.util.List.of("unknown-challenge")));

        assertEquals(Boolean.TRUE, response.get("ok"));
        assertEquals(Boolean.TRUE, response.get("data"));
    }

    @Test
    void passwordResetCanStartWithoutAnAuthenticatedSession() {
        ServerRequestHandler handler = new ServerRequestHandler(authServiceWithoutAccounts());

        Map<String, Object> response = handler.handle(Map.of(
            "operation", "auth.passwordReset.begin",
            "arguments", java.util.List.of("reader@example.com")));

        assertEquals(Boolean.TRUE, response.get("ok"));
        assertTrue(response.get("data") instanceof String);
        assertTrue(handler.hasPendingRegistration());
    }

    @Test
    void passwordResetRejectsMalformedEmail() {
        ServerRequestHandler handler = new ServerRequestHandler(null);

        Map<String, Object> response = handler.handle(Map.of(
            "operation", "auth.passwordReset.begin",
            "arguments", java.util.List.of("not-an-email")));

        assertEquals(Boolean.FALSE, response.get("ok"));
        assertEquals("Informe um e-mail válido.", response.get("error"));
    }

    @Test
    void passwordResetCanBeCancelledWithoutAnAuthenticatedSession() {
        ServerRequestHandler handler = new ServerRequestHandler(authServiceWithoutAccounts());
        Map<String, Object> begin = handler.handle(Map.of(
            "operation", "auth.passwordReset.begin",
            "arguments", java.util.List.of("reader@example.com")));

        Map<String, Object> cancel = handler.handle(Map.of(
            "operation", "auth.passwordReset.cancel",
            "arguments", java.util.List.of(begin.get("data"))));

        assertEquals(Boolean.TRUE, cancel.get("ok"));
        assertFalse(handler.hasPendingRegistration());
    }

    @Test
    void multipleAccountsCanHoldIndependentSessions() {
        AccountAuthService authService = new AccountAuthService() {
            @Override
            public boolean authenticate(String username, String password) {
                return true;
            }

            @Override
            public void registerAccount(String username, String email, String password) {}

            @Override
            public void validateRegistration(String username, String email, String password) {}

            @Override
            public void ensureAccountAvailable(String username, String email) {}

            @Override
            public boolean accountActive(String username) {
                return true;
            }

            @Override
            public java.util.List<model.AdminAccount> listAccounts() {
                return java.util.List.of();
            }

            @Override
            public void createAccount(String username, String email, String password) {}

            @Override
            public void setAccountActive(long id, boolean active) {}

            @Override
            public void changePassword(long id, String password) {}

            @Override
            public boolean accountExistsByEmail(String email) {
                return false;
            }

            @Override
            public boolean resetPasswordByEmail(String email, String password) {
                return false;
            }
        };
        ServerRequestHandler first = new ServerRequestHandler(authService);
        ServerRequestHandler second = new ServerRequestHandler(authService);

        Map<String, Object> firstLogin = first.handle(Map.of(
            "operation", "auth.login", "arguments", java.util.List.of("reader1", "password")));
        Map<String, Object> secondLogin = second.handle(Map.of(
            "operation", "auth.login", "arguments", java.util.List.of("reader2", "password")));
        assertEquals(Boolean.TRUE, firstLogin.get("ok"));
        assertEquals(Boolean.TRUE, secondLogin.get("ok"));
        first.endSession();

        Map<String, Object> response = second.handle(Map.of("operation", "not.allowed"));
        assertEquals(Boolean.FALSE, response.get("ok"));
        assertEquals("Operação não permitida.", response.get("error"));
    }

    private static AccountAuthService authServiceWithoutAccounts() {
        return new AccountAuthService() {
            @Override
            public boolean authenticate(String username, String password) {
                return false;
            }

            @Override
            public void registerAccount(String username, String email, String password) {}

            @Override
            public void validateRegistration(String username, String email, String password) {}

            @Override
            public void ensureAccountAvailable(String username, String email) {}

            @Override
            public boolean accountActive(String username) {
                return false;
            }

            @Override
            public java.util.List<model.AdminAccount> listAccounts() {
                return java.util.List.of();
            }

            @Override
            public void createAccount(String username, String email, String password) {}

            @Override
            public void setAccountActive(long id, boolean active) {}

            @Override
            public void changePassword(long id, String password) {}

            @Override
            public boolean accountExistsByEmail(String email) {
                return false;
            }

            @Override
            public boolean resetPasswordByEmail(String email, String password) {
                return false;
            }
        };
    }
}
