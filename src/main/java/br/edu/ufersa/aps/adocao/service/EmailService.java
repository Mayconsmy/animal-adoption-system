package br.edu.ufersa.aps.adocao.service;

import br.edu.ufersa.aps.adocao.domain.entity.Funcionario;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.stereotype.Service;

import java.util.Properties;

/**
 * Serviço responsável pelo envio de credenciais por e-mail via SMTP
 * (compatível com Gmail App Password, Amazon SES SMTP, Outlook, Mailtrap, etc.).
 * Caso as credenciais SMTP não estejam configuradas no ambiente, registra a
 * mensagem no log do servidor para permitir validação em ambiente local.
 */
@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final String smtpHost;
    private final int smtpPort;
    private final String smtpUsername;
    private final String smtpPassword;
    private final String remetente;
    private final boolean starttls;

    public EmailService(
            @Value("${app.mail.host:}") String smtpHost,
            @Value("${app.mail.port:587}") int smtpPort,
            @Value("${app.mail.username:}") String smtpUsername,
            @Value("${app.mail.password:}") String smtpPassword,
            @Value("${app.mail.from:}") String remetente,
            @Value("${app.mail.starttls:true}") boolean starttls) {
        this.smtpHost = smtpHost != null ? smtpHost.trim() : "";
        this.smtpPort = smtpPort;
        this.smtpUsername = smtpUsername != null ? smtpUsername.trim() : "";
        this.smtpPassword = smtpPassword != null ? smtpPassword : "";
        this.remetente = (remetente != null && !remetente.isBlank()) ? remetente.trim() : this.smtpUsername;
        this.starttls = starttls;
    }

    public record ResultadoEnvio(boolean enviadoPorSmtp, String detalhe) {
    }

    public boolean isSmtpConfigurado() {
        return !smtpHost.isEmpty() && !smtpUsername.isEmpty() && !smtpPassword.isEmpty();
    }

    public ResultadoEnvio enviarCredenciaisNovoFuncionario(Funcionario funcionario, String senhaGerada) {
        String assunto = "Sistema de Adoção de Animais (UFERSA) — Suas Credenciais de Acesso";
        String corpo = """
                Olá, %s!

                Seu cadastro como %s no Sistema de Adoção de Animais (UFERSA) foi realizado pelo Administrador.

                Dados de acesso:
                - E-mail (Login): %s
                - Senha gerada pelo sistema: %s
                - Matrícula: %s
                - Cargo: %s
                - Perfil: %s

                Por segurança, sua senha foi armazenada no banco de dados utilizando função hash criptográfica (PBKDF2-HMAC-SHA256 com salt aleatório).

                Atenciosamente,
                Equipe do Abrigo — Sistema de Adoção de Animais (UFERSA)
                """.formatted(
                funcionario.getNome(),
                funcionario.getPerfil(),
                funcionario.getEmail(),
                senhaGerada,
                funcionario.getMatricula(),
                funcionario.getCargo(),
                funcionario.getPerfil()
        );

        if (!isSmtpConfigurado()) {
            log.info("\n==================== [ENVIO DE E-MAIL SIMULADO (SMTP NÃO CONFIGURADO)] ====================\n" +
                    "Para: {}\nAssunto: {}\n{}\n===========================================================================================",
                    funcionario.getEmail(), assunto, corpo);
            return new ResultadoEnvio(
                    false,
                    "SMTP não configurado no ambiente (defina MAIL_HOST, MAIL_USERNAME e MAIL_PASSWORD para envio real). "
                            + "E-mail registrado no log do servidor. Senha temporária gerada: " + senhaGerada
            );
        }

        try {
            JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
            mailSender.setHost(smtpHost);
            mailSender.setPort(smtpPort);
            mailSender.setUsername(smtpUsername);
            mailSender.setPassword(smtpPassword);

            Properties props = mailSender.getJavaMailProperties();
            props.put("mail.transport.protocol", "smtp");
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", String.valueOf(starttls));
            props.put("mail.smtp.connectiontimeout", "8000");
            props.put("mail.smtp.timeout", "8000");
            props.put("mail.smtp.writetimeout", "8000");

            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(remetente);
            message.setTo(funcionario.getEmail());
            message.setSubject(assunto);
            message.setText(corpo);

            mailSender.send(message);
            log.info("E-mail de credenciais enviado com sucesso via SMTP ({}) para {}", smtpHost, funcionario.getEmail());
            return new ResultadoEnvio(true, "Senha gerada automaticamente e enviada com sucesso para " + funcionario.getEmail() + ".");
        } catch (Exception e) {
            log.error("Falha ao enviar e-mail via SMTP para {}: {}", funcionario.getEmail(), e.getMessage());
            return new ResultadoEnvio(
                    false,
                    "Funcionário cadastrado, mas houve falha ao conectar ao servidor SMTP (" + e.getMessage()
                            + "). Senha temporária gerada: " + senhaGerada
            );
        }
    }
}
