package server;

/**
 * Envia códigos de cadastro e redefinição usando a conta configurada no Servidor,
 * sem expor as credenciais SMTP ao Cliente.
 */
final class EmailVerificationService {
    private EmailVerificationService() {}

    static void sendCode(String recipient, String code) throws Exception {
        EmailNotificationService.send(recipient, "Código de verificação - Conecta Livros",
            "Seu código de verificação para criar uma conta no Conecta Livros é: "
                + code + "\n\nO código expira em 10 minutos.");
    }

    static void sendPasswordResetCode(String recipient, String code) throws Exception {
        EmailNotificationService.send(recipient, "Redefinição de senha - Conecta Livros",
            "Seu código para redefinir a senha do Conecta Livros é: "
                + code + "\n\nO código expira em 10 minutos. Se você não solicitou esta alteração, "
                + "ignore esta mensagem.");
    }
}
