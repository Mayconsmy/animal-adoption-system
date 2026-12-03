package br.edu.ufersa.aps.adocao;

import br.edu.ufersa.aps.adocao.domain.entity.Adotante;
import br.edu.ufersa.aps.adocao.domain.entity.Funcionario;
import br.edu.ufersa.aps.adocao.domain.enums.PerfilUsuario;
import br.edu.ufersa.aps.adocao.domain.security.SenhaHashUtil;
import br.edu.ufersa.aps.adocao.service.EmailService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class SenhaHashEEmailTest {

    @Test
    @DisplayName("Armazena senhas com função hash PBKDF2-HMAC-SHA256 e salt único por usuário")
    void deveArmazenarSenhasHasheadasComSaltUnico() {
        Adotante ad1 = new Adotante("Maria", "maria@email.com", "Senha123", "111.222.333-96",
                LocalDate.of(1998, 5, 14), "(84) 99911-2233", "Rua A, 10");
        Adotante ad2 = new Adotante("João", "joao@email.com", "Senha123", "555.666.777-20",
                LocalDate.of(1995, 3, 20), "(84) 99922-3344", "Rua B, 20");
        Funcionario fn = new Funcionario("Carlos", "carlos@ufersa.edu.br", "Senha123",
                "FUNC-02", "Veterinário", PerfilUsuario.FUNCIONARIO);

        assertTrue(SenhaHashUtil.estaHasheada(ad1.getSenhaHash()));
        assertTrue(SenhaHashUtil.estaHasheada(ad2.getSenhaHash()));
        assertTrue(SenhaHashUtil.estaHasheada(fn.getSenhaHash()));

        // Nunca armazena em texto plano
        assertNotEquals("Senha123", ad1.getSenhaHash());
        // Mesma senha gera hashes diferentes graças ao salt aleatório de 128 bits
        assertNotEquals(ad1.getSenhaHash(), ad2.getSenhaHash());

        // Autenticação valida corretamente e rejeita senha errada
        assertTrue(ad1.autenticar("maria@email.com", "Senha123"));
        assertFalse(ad1.autenticar("maria@email.com", "Errada99"));
        assertTrue(fn.autenticar("carlos@ufersa.edu.br", "Senha123"));
    }

    @Test
    @DisplayName("Gera senha temporária forte com maiúsculas, minúsculas e números")
    void deveGerarSenhaTemporariaForte() {
        String s1 = SenhaHashUtil.gerarSenhaTemporaria(10);
        String s2 = SenhaHashUtil.gerarSenhaTemporaria(10);

        assertEquals(10, s1.length());
        assertNotEquals(s1, s2);
        assertTrue(s1.chars().anyMatch(Character::isUpperCase));
        assertTrue(s1.chars().anyMatch(Character::isLowerCase));
        assertTrue(s1.chars().anyMatch(Character::isDigit));
    }

    @Test
    @DisplayName("EmailService registra e-mail em modo fallback quando SMTP não está configurado")
    void deveEnviarOuSimularEmailNovoFuncionario() {
        EmailService emailService = new EmailService("", 587, "", "", "", true);
        assertFalse(emailService.isSmtpConfigurado());

        String senhaGerada = SenhaHashUtil.gerarSenhaTemporaria(10);
        Funcionario novoFunc = new Funcionario("Joana", "joana@ufersa.edu.br", senhaGerada,
                "FUNC-03", "Assistente", PerfilUsuario.FUNCIONARIO);

        EmailService.ResultadoEnvio res = emailService.enviarCredenciaisNovoFuncionario(novoFunc, senhaGerada);
        assertFalse(res.enviadoPorSmtp());
        assertTrue(res.detalhe().contains(senhaGerada));
        assertTrue(novoFunc.autenticar("joana@ufersa.edu.br", senhaGerada));
    }
}
