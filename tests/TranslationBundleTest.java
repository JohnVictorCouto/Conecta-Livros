package util;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

import static org.junit.jupiter.api.Assertions.assertFalse;

class TranslationBundleTest {
    private static final List<String> REQUIRED_KEYS = List.of(
        "nav.borrowers", "nav.reservations", "nav.admin_accounts",
        "borrowers.title", "borrowers.load_error", "reservations.title",
        "reservations.status.aguardando", "reservations.status.disponivel",
        "admin_accounts.title", "admin_accounts.load_error", "audit.title",
        "dashboard.reservations_waiting", "dashboard.upcoming_returns",
        "dashboard.pending_fines", "books_form.search_error_detail",
        "state.borrowed", "state.unavailable",
        "auth.login.subtitle", "auth.signup.subtitle", "auth.verification.subtitle",
        "auth.verify_code", "auth.forgot_password", "auth.reset.email_title",
        "auth.reset.email_subtitle", "auth.reset.generic_message", "auth.reset.send_code",
        "auth.reset.complete_title", "auth.reset.complete_subtitle", "auth.reset.code_label",
        "auth.reset.complete", "auth.reset.success"
    );

    @Test
    void allSupportedLocalesContainEveryAdministrativeAndApiTranslation() {
        for (Locale locale : List.of(
                new Locale("pt", "BR"), new Locale("en", "US"), new Locale("es", "ES"),
                new Locale("fr", "FR"), new Locale("ja", "JP"))) {
            ResourceBundle bundle = ResourceBundle.getBundle(
                "bundles.messages", locale,
                ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES));
            for (String key : REQUIRED_KEYS) {
                try {
                    assertFalse(bundle.getString(key).isBlank(), locale + " has an empty translation: " + key);
                } catch (MissingResourceException ex) {
                    throw new AssertionError(locale + " is missing translation: " + key, ex);
                }
            }
        }
    }
}
